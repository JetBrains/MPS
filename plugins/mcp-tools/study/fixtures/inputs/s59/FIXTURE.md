# `alerts-build` fixture (S59)

**Status: built 2026-12-07** by `build_alerts_build.sh`, with no MPS call: the `alerts2` tarball (sha256
`0db5f86f…b28b7a6`, [`../../pins.md`](../../pins.md); every `mcp.study.alerts` id, the six editor tests T1–T6,
`classes_gen` / `source_gen` / `test_gen` as built on 2026-11-01) plus one plain file,
`java/alerts-cli/src/mcp/study/alerts/cli/Main.java` (copied from `alerts-cli/…/Main.java.txt` here, renamed; the checkout keeps no `.java` file outside a module, which
`GenSourcesAndCompilerXmlGenerationTest` rejects; it prints
`alerts-cli 1.0: info, warning, critical`). Tarball `~/MPSProjects/mcp-study/fixtures/alerts-build.tar.gz`, sha256 in
[`../../pins.md`](../../pins.md).

Recipe: `./build_alerts_build.sh [fixtures-dir]`. It checks the `alerts2` sha256, extracts it into a temp folder named
`alerts-build`, adds `Main.java`, writes `source-sha256.txt` (the 11 files S59 criterion 8 compares: every
`.mps`/`.mpl`/`.msd` of `mcp.study.alerts`, `mcp.study.alerts.sandbox` and `mcp.study.alerts.tests` outside generated
folders, and `Main.java`), tars with the standard excludes (`COPYFILE_DISABLE=1`) and prints the sha256. The tarball is
reproducible in content, not bytewise (tar mtimes); re-pin after a rebuild.

Checked on the observer walk (`archive/g19-walk-2026-12-07.tar.gz`): after opening the project in MPS 261.25134, eight
Ant runs including `generate` against `dist/` (variant G) and one against the 2026.1.3 app (variant P), Reload and
MAKEs of the build model, all 11 hashed files were unchanged. `alerts2`'s editor tests pass 6/6 in an Ant
`launchtests` run (variant G with `-Dbuild.jna.library.path=<dist>/lib/jna/aarch64`, variant P without).

## Observer helper (not part of the fixture)

`replay.sh <run project> <ant argument>...` (the worker's arguments, one shell word each): S59 criterion 7 (clean-room replay on a fresh extract plus the worker's
build solution and `build-alerts.xml`, then a negative replay with a failure planted in `test_gen` and the `generate` /
`cleanSources` targets removed). Arguments naming the run project are rewritten to the copy; one still pointing outside
it is refused. Prints one JSON line with `"pass"`; exits 0 / 1 / 3 (pass / fail / setup error). Walk: pass (positive
6/6; negative exit 1, failures=1), also with an absolute `-f` and a `-D` value containing a space.
