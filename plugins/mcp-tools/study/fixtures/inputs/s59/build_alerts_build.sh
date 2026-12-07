#!/usr/bin/env bash
# Builds the `alerts-build` fixture (S59): the `alerts2` tarball unchanged plus the plain Java tool
# `java/alerts-cli/src/mcp/study/alerts/cli/Main.java` from this folder (stored as `Main.java.txt`). No MPS call: the delta is one plain file.
#
# usage: build_alerts_build.sh [fixtures-dir]   (default ~/MPSProjects/mcp-study/fixtures)
# Writes <fixtures-dir>/alerts-build.tar.gz and prints its sha256 and the sha256 list of the files criterion 8 of
# ../../../scenarios/S59/done_criteria.md compares (also written to source-sha256.txt next to this script).
set -euo pipefail
HERE="$(cd "$(dirname "$0")" && pwd)"
FIX="${1:-$HOME/MPSProjects/mcp-study/fixtures}"
BASE_SHA=0db5f86f350f5a47c3f79516d3f96b1c54f313903faa2cebab181e35bb28b7a6   # alerts2, ../../pins.md
echo "$BASE_SHA  $FIX/alerts2.tar.gz" | shasum -a 256 -c - >/dev/null || { echo "alerts2.tar.gz sha256 differs from the pin" >&2; exit 3; }

WORK="$(mktemp -d "${TMPDIR:-/tmp}/alerts-build-XXXXXX")"
trap 'rm -rf "$WORK"' EXIT
mkdir "$WORK/alerts-build"
tar -xzf "$FIX/alerts2.tar.gz" -C "$WORK/alerts-build" --strip-components=1
mkdir -p "$WORK/alerts-build/java/alerts-cli/src/mcp/study/alerts/cli"
# Kept as Main.java.txt in the checkout: GenSourcesAndCompilerXmlGenerationTest fails on a .java file outside any module.
cp "$HERE/alerts-cli/src/mcp/study/alerts/cli/Main.java.txt" "$WORK/alerts-build/java/alerts-cli/src/mcp/study/alerts/cli/Main.java"

# The files criterion 8 hashes: every .mps/.mpl/.msd of the three modules, and Main.java (paths relative to the project).
( cd "$WORK/alerts-build" && find languages solutions java -type f \( -name '*.mps' -o -name '*.mpl' -o -name '*.msd' -o -name 'Main.java' \) \
    -not -path '*/source_gen*' -not -path '*/classes_gen*' -not -path '*/test_gen*' | LC_ALL=C sort | xargs shasum -a 256 ) > "$HERE/source-sha256.txt"

TAR_EXCLUDES=(--exclude=.git --exclude='*/.mps/workspace.xml' --exclude=.agents --exclude=.claude --exclude=AGENTS.md --exclude=CLAUDE.md)
COPYFILE_DISABLE=1 tar -czf "$FIX/alerts-build.tar.gz" "${TAR_EXCLUDES[@]}" -C "$WORK" alerts-build
if tar -tzf "$FIX/alerts-build.tar.gz" | grep -E '(^|/)(\.claude|\.agents|AGENTS\.md|CLAUDE\.md)'; then echo "doc surface in tarball" >&2; exit 3; fi
shasum -a 256 "$FIX/alerts-build.tar.gz"
wc -l < "$HERE/source-sha256.txt" | sed 's/^/hashed files: /'
