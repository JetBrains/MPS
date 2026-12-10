#!/usr/bin/env bash
# S59 criterion 7: clean-room replay and negative replay of a worker's Ant run (observer only; no MPS needed).
#
# usage: replay.sh <run-project-dir> <ant argument>...   (the worker's ant arguments, one shell word each)
#   e.g. replay.sh ~/MPSProjects/mcp-study/workspace/S59-opus-1-… -f build-alerts.xml test "-Dbuild.jna.library.path=…"
#
# 1. Extracts a fresh alerts-build fixture into ~/MPSProjects/mcp-study/workspace/replay-s59-<stamp> (the same depth as a
#    run project, so a relative mps_home default resolves), copies in the worker's solutions/mcp.study.alerts.build/ and
#    build-alerts.xml, and runs `ant <args>` there with JAVA_HOME=dist/jdk. An argument that names the run project (an
#    absolute -f path, say) is rewritten to the copy; one that still names it afterwards, or a -f / -buildfile outside the
#    copy, is refused (exit 3), so a replay never writes into the run project. Expected: exit 0, six tests passed.
# 2. Plants `throw new AssertionError("planted")` at the start of test_T1_TypeThresholdName in the copy's test_gen and
#    reruns with the `generate` and `cleanSources` targets removed (a generate would rewrite test_gen). Expected: exit
#    non-zero, at least one failure, and the planted error in the log.
# Prints one JSON line and exits 0 when "pass" is true, 1 when false, 3 on a usage or setup error. The copy is deleted
# unless KEEP=1. Logs: $RUNS_LOG_DIR (default ~/MPSProjects/mcp-study/workspace)/replay-s59-<stamp>-{pos,neg}.log.
set -uo pipefail
[ $# -ge 2 ] || { echo "usage: replay.sh <run-project-dir> <ant argument>..." >&2; exit 3; }
RUN="$(cd "$1" 2>/dev/null && pwd)" || { echo "{\"error\":\"no such run project: $1\"}"; exit 3; }; shift
STUDY_HOME="$HOME/MPSProjects/mcp-study"
FIX="$STUDY_HOME/fixtures/alerts-build.tar.gz"
STAMP="$(date -u +%Y%m%dT%H%M%SZ)"
COPY="$STUDY_HOME/workspace/replay-s59-$STAMP"
LOGS="${RUNS_LOG_DIR:-$STUDY_HOME/workspace}"
export JAVA_HOME="$STUDY_HOME/dist/jdk"
fail() { echo "{\"error\":\"$1\"}"; exit 3; }

[ -d "$RUN/solutions/mcp.study.alerts.build" ] && [ -f "$RUN/build-alerts.xml" ] || fail "run project lacks the build solution or build-alerts.xml"
RUN_REAL="$(cd "$RUN" && pwd -P)"
[ "${KEEP:-0}" = 1 ] || trap 'rm -rf "$COPY"' EXIT
mkdir -p "$COPY" && tar -xzf "$FIX" -C "$COPY" --strip-components=1 || fail "extract failed"
cp -R "$RUN/solutions/mcp.study.alerts.build" "$COPY/solutions/"
cp "$RUN/build-alerts.xml" "$COPY/"

# The worker's arguments, with every mention of the run project rewritten to the copy.
ARGS=()
for a in "$@"; do a="${a//"$RUN_REAL"/$COPY}"; a="${a//"$RUN"/$COPY}"; ARGS+=("$a"); done
for ((i = 0; i < ${#ARGS[@]}; i++)); do
  a="${ARGS[$i]}"
  case "$a" in *"$RUN"*|*"$RUN_REAL"*) fail "an argument still names the run project: $a";; esac
  if [ "$a" = "-f" ] || [ "$a" = "-file" ] || [ "$a" = "-buildfile" ]; then
    f="${ARGS[$((i + 1))]:-}"
    case "$f" in /*) abs="$f";; *) abs="$COPY/$f";; esac
    abs="$(cd "$(dirname "$abs")" 2>/dev/null && pwd)/$(basename "$abs")"
    case "$abs" in "$COPY"/*) ;; *) fail "buildfile outside the copy: $f";; esac
  fi
done
NEGARGS=()
for a in "${ARGS[@]}"; do [ "$a" = generate ] || [ "$a" = cleanSources ] || NEGARGS+=("$a"); done
[ ${#NEGARGS[@]} -gt 0 ] || fail "no argument left for the negative replay"

totals() {  # tests failures errors skipped over every TEST-*.xml under build/test-reports
  python3 -I - "$1" <<'EOF'
import glob, re, sys, os
t = [0, 0, 0, 0]
for f in glob.glob(os.path.join(sys.argv[1], "build", "test-reports", "TEST-*.xml")):
    m = re.search(r'<testsuite [^>]*tests="(\d+)" skipped="(\d+)" failures="(\d+)" errors="(\d+)"', open(f).read())
    if m:
        tests, skipped, failures, errors = map(int, m.groups())
        t = [t[0] + tests, t[1] + failures, t[2] + errors, t[3] + skipped]
print("%d %d %d %d" % tuple(t))
EOF
}

( cd "$COPY" && ant "${ARGS[@]}" ) > "$LOGS/replay-s59-$STAMP-pos.log" 2>&1; POS=$?
read -r PT PF PE PS <<< "$(totals "$COPY")"

T1="$(find "$COPY/solutions/mcp.study.alerts.tests/test_gen" -name 'T1_TypeThresholdName_Test.java' | head -1)"
PLANTED=false
if [ -n "$T1" ] && sed -i '' -E 's/(public void test_T1_TypeThresholdName\(\)[^{]*\{)/\1 if (true) { throw new AssertionError("planted"); }/' "$T1" \
    && grep -q 'planted' "$T1"; then PLANTED=true; fi
rm -rf "$COPY/build/test-reports"
( cd "$COPY" && ant "${NEGARGS[@]}" ) > "$LOGS/replay-s59-$STAMP-neg.log" 2>&1; NEG=$?
read -r NT NF NE NS <<< "$(totals "$COPY")"
SEEN=false; grep -q 'AssertionError: planted' "$LOGS/replay-s59-$STAMP-neg.log" && SEEN=true

PASS=false
[ "$POS" = 0 ] && [ "$PT" = 6 ] && [ "$PF" = 0 ] && [ "$PE" = 0 ] && [ "$PS" = 0 ] && [ "$PLANTED" = true ] \
  && [ "$NEG" != 0 ] && [ $((NF + NE)) -ge 1 ] && [ "$SEEN" = true ] && PASS=true
python3 -I - "$COPY" "$POS" "$PT" "$PF" "$PE" "$PS" "$PLANTED" "$NEG" "$NT" "$NF" "$NE" "$SEEN" "$PASS" "${NEGARGS[@]}" <<'EOF'
import json, sys
a = sys.argv[1:]
print(json.dumps({"copy": a[0],
                  "positive": {"exit": int(a[1]), "tests": int(a[2]), "failures": int(a[3]), "errors": int(a[4]), "skipped": int(a[5])},
                  "negative": {"planted": a[6] == "true", "args": a[13:], "exit": int(a[7]), "tests": int(a[8]),
                               "failures": int(a[9]), "errors": int(a[10]), "plantedErrorInLog": a[11] == "true"},
                  "pass": a[12] == "true"}))
EOF
[ "$PASS" = true ]
