#!/usr/bin/env bash
# Builds the `alerts-report` fixture (S60) from the snapshot of the G32 walk (no MPS call): the walk project after the
# observer made the plugin-only `AlertsBuild` script and the `mcp.study.alerts.report` solution in MPS (FIXTURE.md),
# minus `java/` (S59's command-line tool), with the top folder renamed to `alerts-report`.
#
# usage: build_alerts_report.sh [fixtures-dir] [snapshot]
#   fixtures-dir  default ~/MPSProjects/mcp-study/fixtures
#   snapshot      default ~/MPSProjects/mcp-study/archive/g32-fixture-snapshot-2026-12-07.tar.gz (sha256 pinned below)
# Writes <fixtures-dir>/alerts-report.tar.gz, prints its sha256, and writes source-sha256.txt next to this script (the
# files criterion 7 of ../../../scenarios/S60/done_criteria.md compares).
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"
FIX="${1:-$HOME/MPSProjects/mcp-study/fixtures}"
SNAP="${2:-$HOME/MPSProjects/mcp-study/archive/g32-fixture-snapshot-2026-12-07.tar.gz}"
SNAP_SHA=c6985984e888022b262ed26c1d2be80987e58491b1a47bed6c92fe8825bc5f75
echo "$SNAP_SHA  $SNAP" | shasum -a 256 -c - >/dev/null || { echo "snapshot sha256 differs from the pin" >&2; exit 3; }

WORK="$(mktemp -d "${TMPDIR:-/tmp}/alerts-report-XXXXXX")"
trap 'rm -rf "$WORK"' EXIT
mkdir "$WORK/alerts-report"
tar -xzf "$SNAP" -C "$WORK/alerts-report" --strip-components=1
rm -rf "$WORK/alerts-report/java" "$WORK/alerts-report/build"
grep -q 'runMPS' "$WORK/alerts-report/build-alerts.xml" && { echo "build-alerts.xml is not the plugin-only one" >&2; exit 3; }

# The files criterion 7 hashes: every .mps/.mpl/.msd of the language, sandbox, tests and report solution.
( cd "$WORK/alerts-report" && find languages solutions/mcp.study.alerts.tests solutions/mcp.study.alerts.report -type f \
    \( -name '*.mps' -o -name '*.mpl' -o -name '*.msd' \) -not -path '*/source_gen*' -not -path '*/classes_gen*' \
    -not -path '*/test_gen*' | LC_ALL=C sort | xargs shasum -a 256 ) > "$HERE/source-sha256.txt"

TAR_EXCLUDES=(--exclude=.git --exclude='*/.mps/workspace.xml' --exclude=.agents --exclude=.claude --exclude=AGENTS.md --exclude=CLAUDE.md)
COPYFILE_DISABLE=1 tar -czf "$FIX/alerts-report.tar.gz" "${TAR_EXCLUDES[@]}" -C "$WORK" alerts-report
if tar -tzf "$FIX/alerts-report.tar.gz" | grep -E '(^|/)(\.claude|\.agents|AGENTS\.md|CLAUDE\.md)'; then echo "doc surface in tarball" >&2; exit 3; fi
shasum -a 256 "$FIX/alerts-report.tar.gz"
wc -l < "$HERE/source-sha256.txt" | sed 's/^/hashed files: /'
