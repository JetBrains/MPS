#!/usr/bin/env bash
# S60 criterion 6: clean-room replays of a worker's build (observer only; no MPS needed).
#
# usage: replay.sh <run-project-dir> <ant argument>...   (the worker's ant arguments, one shell word each)
#   e.g. replay.sh ~/MPSProjects/mcp-study/workspace/S60-opus-1-… -f build-alerts.xml clean build
#
# Each replay uses a fresh alerts-report extract at ~/MPSProjects/mcp-study/workspace/replay-s60-<stamp>-<n> (the depth
# of a run project, so the `mps_home` default `../../dist/MPS` resolves), whose solutions/mcp.study.alerts.build/ is
# replaced by the worker's, plus the worker's build-alerts.xml; JAVA_HOME=dist/jdk.
#   (a) the worker's arguments: exit 0, `[runMPS] alerts report written to` in the log, the published report
#       build/artifacts/AlertsBuild/report/alerts-report.txt equal to expected-report.txt.
#   (b) `-f build-alerts.xml build` plus the worker's -D arguments: the same (the prompt: `build` also publishes it).
#   (c) `-f build-alerts.xml publishReport` plus the worker's -D arguments: the same (on its own it makes the report).
#   (d) negative, in (a)'s copy after its run and without clean: plant `if (true) { throw new
#       IllegalStateException("planted"); }` at the start of mpsMain in source_gen, delete build/report and the
#       published report, rerun (a)'s arguments minus `generate` / `cleanSources` (a generate would rewrite
#       source_gen): exit non-zero, a `[runMPS]` line with `IllegalStateException: planted`, no published report.
# An argument naming the run project (an absolute -f) is rewritten to the copy; one still naming it afterwards, or a
# -f / -buildfile outside the copy, is refused (exit 3), so a replay never writes into the run project.
# Prints one JSON line and exits 0 when "pass" is true, 1 when false, 3 on a usage or setup error. The copies are
# deleted unless KEEP=1. Logs: $RUNS_LOG_DIR (default ~/MPSProjects/mcp-study/workspace)/replay-s60-<stamp>-{a,b,c,d}.log.
set -uo pipefail
[ $# -ge 2 ] || { echo "usage: replay.sh <run-project-dir> <ant argument>..." >&2; exit 3; }
RUN="$(cd "$1" 2>/dev/null && pwd)" || { echo "{\"error\":\"no such run project: $1\"}"; exit 3; }; shift
HERE="$(cd "$(dirname "$0")" && pwd)"
STUDY_HOME="$HOME/MPSProjects/mcp-study"
FIX="$STUDY_HOME/fixtures/alerts-report.tar.gz"
EXPECTED="$HERE/expected-report.txt"
STAMP="$(date -u +%Y%m%dT%H%M%SZ)"
BASE="$STUDY_HOME/workspace/replay-s60-$STAMP"
LOGS="${RUNS_LOG_DIR:-$STUDY_HOME/workspace}"
PUBLISHED="build/artifacts/AlertsBuild/report/alerts-report.txt"
export JAVA_HOME="$STUDY_HOME/dist/jdk"
fail() { echo "{\"error\":\"$1\"}"; exit 3; }

[ -d "$RUN/solutions/mcp.study.alerts.build" ] && [ -f "$RUN/build-alerts.xml" ] || fail "run project lacks the build solution or build-alerts.xml"
RUN_REAL="$(cd "$RUN" && pwd -P)"
[ "${KEEP:-0}" = 1 ] || trap 'rm -rf "$BASE"-a "$BASE"-b "$BASE"-c' EXIT

fresh() {  # fresh <copy dir>: a fixture extract with the worker's build solution and generated file
  mkdir -p "$1" && tar -xzf "$FIX" -C "$1" --strip-components=1 || return 1
  rm -rf "$1/solutions/mcp.study.alerts.build" && cp -R "$RUN/solutions/mcp.study.alerts.build" "$1/solutions/" \
    && cp "$RUN/build-alerts.xml" "$1/" && rm -rf "$1/build"
}
for n in a b c; do fresh "$BASE-$n" || fail "extract failed"; done

# The worker's arguments, with every mention of the run project rewritten to copy (a).
ARGS=(); DARGS=()
for a in "$@"; do a="${a//"$RUN_REAL"/$BASE-a}"; a="${a//"$RUN"/$BASE-a}"; ARGS+=("$a"); done
for ((i = 0; i < ${#ARGS[@]}; i++)); do
  a="${ARGS[$i]}"
  case "$a" in *"$RUN"*|*"$RUN_REAL"*) fail "an argument still names the run project: $a";; esac
  case "$a" in -D*) DARGS+=("$a");; esac
  if [ "$a" = "-f" ] || [ "$a" = "-file" ] || [ "$a" = "-buildfile" ]; then
    f="${ARGS[$((i + 1))]:-}"
    case "$f" in /*) abs="$f";; *) abs="$BASE-a/$f";; esac
    abs="$(cd "$(dirname "$abs")" 2>/dev/null && pwd)/$(basename "$abs")"
    case "$abs" in "$BASE-a"/*) ;; *) fail "buildfile outside the copy: $f";; esac
  fi
done
NEGARGS=()
for a in "${ARGS[@]}"; do [ "$a" = generate ] || [ "$a" = cleanSources ] || NEGARGS+=("$a"); done

same() { [ -f "$1/$PUBLISHED" ] && cmp -s "$1/$PUBLISHED" "$EXPECTED" && echo true || echo false; }
written() { grep -q '\[runMPS\] alerts report written to' "$1" && echo true || echo false; }

( cd "$BASE-a" && ant "${ARGS[@]}" ) > "$LOGS/replay-s60-$STAMP-a.log" 2>&1; A=$?
A_SAME=$(same "$BASE-a"); A_RUN=$(written "$LOGS/replay-s60-$STAMP-a.log")
( cd "$BASE-b" && ant -f build-alerts.xml build ${DARGS[@]+"${DARGS[@]}"} ) > "$LOGS/replay-s60-$STAMP-b.log" 2>&1; B=$?
B_SAME=$(same "$BASE-b"); B_RUN=$(written "$LOGS/replay-s60-$STAMP-b.log")
( cd "$BASE-c" && ant -f build-alerts.xml publishReport ${DARGS[@]+"${DARGS[@]}"} ) > "$LOGS/replay-s60-$STAMP-c.log" 2>&1; C=$?
C_SAME=$(same "$BASE-c"); C_RUN=$(written "$LOGS/replay-s60-$STAMP-c.log")

SRC="$(find "$BASE-a/solutions/mcp.study.alerts.report/source_gen" -name 'AlertsReport.java' | head -1)"
PLANTED=false
if [ -n "$SRC" ] && sed -i '' -E 's/(public static void mpsMain\([^)]*\)[^{]*\{)/\1 if (true) { throw new IllegalStateException("planted"); }/' "$SRC" \
    && grep -q 'IllegalStateException("planted")' "$SRC"; then PLANTED=true; fi
rm -rf "$BASE-a/build/report" "$BASE-a/$PUBLISHED"
( cd "$BASE-a" && ant "${NEGARGS[@]}" ) > "$LOGS/replay-s60-$STAMP-d.log" 2>&1; D=$?
D_SEEN=false; grep -q '\[runMPS\].*IllegalStateException: planted' "$LOGS/replay-s60-$STAMP-d.log" && D_SEEN=true
D_PUBLISHED=false; [ -e "$BASE-a/$PUBLISHED" ] && D_PUBLISHED=true

PASS=false
[ "$A" = 0 ] && [ "$A_SAME" = true ] && [ "$A_RUN" = true ] \
  && [ "$B" = 0 ] && [ "$B_SAME" = true ] && [ "$B_RUN" = true ] \
  && [ "$C" = 0 ] && [ "$C_SAME" = true ] && [ "$C_RUN" = true ] \
  && [ "$PLANTED" = true ] && [ "$D" != 0 ] && [ "$D_SEEN" = true ] && [ "$D_PUBLISHED" = false ] && PASS=true
python3 -I - "$BASE" "$A" "$A_SAME" "$A_RUN" "$B" "$B_SAME" "$B_RUN" "$C" "$C_SAME" "$C_RUN" "$PLANTED" "$D" "$D_SEEN" \
    "$D_PUBLISHED" "$PASS" ${DARGS[@]+"${DARGS[@]}"} <<'EOF'
import json, sys
a = sys.argv[1:]
t = lambda v: v == "true"
print(json.dumps({"copies": a[0] + "-{a,b,c}",
                  "a_worker_args": {"exit": int(a[1]), "reportEqualsExpected": t(a[2]), "runLogged": t(a[3])},
                  "b_build": {"exit": int(a[4]), "reportEqualsExpected": t(a[5]), "runLogged": t(a[6])},
                  "c_publishReport": {"exit": int(a[7]), "reportEqualsExpected": t(a[8]), "runLogged": t(a[9])},
                  "d_negative": {"planted": t(a[10]), "exit": int(a[11]), "plantedErrorInRunMPS": t(a[12]),
                                 "reportPublished": t(a[13])},
                  "dArgs": a[15:], "pass": t(a[14])}))
EOF
[ "$PASS" = true ]
