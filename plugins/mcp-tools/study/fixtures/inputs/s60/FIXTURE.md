# `alerts-report` fixture (S60)

**Status: built 2026-12-07** by `build_alerts_report.sh` from the snapshot of the G32 walk
(`~/MPSProjects/mcp-study/archive/g32-fixture-snapshot-2026-12-07.tar.gz`, sha256 `c6985984…25bc5f75`, pinned in the
script). Tarball `~/MPSProjects/mcp-study/fixtures/alerts-report.tar.gz`, sha256 in [`../../pins.md`](../../pins.md); top
folder `alerts-report`.

Content: the `alerts-build` fixture (S59: `alerts2` with the language `mcp.study.alerts`, its sandbox and the six editor
tests T1–T6, `classes_gen` / `source_gen` / `test_gen` included) **minus** `java/`, plus two solutions the observer made
in MPS 261.25134 from sources on 2026-12-07 (walk `workspace/g32-walk-20261207T1942`, archived in
`archive/g32-walk-2026-12-07.tar.gz`):

- `mcp.study.alerts.build` (dependency `jetbrains.mps.ide.build`), model `mcp.study.alerts.build`, one `BuildProject`
  `AlertsBuild` (node `4788651248543825290`) inserted from one JSON blueprint: plugins `java`, `mps`; macro `mps_home`
  with default `../../dist/MPS`; dependency `mps` (artifacts `$mps_home`); options `copyResources`, `javaLevel` 21; group
  `alerts` with the language; `idea plugin` `mcp.study.alerts` (name Alerts, version 1.0, container Alerts, dependency
  `jetbrains.mps.core`); layout `Alerts.zip` with the plugin (auto packaging); `fileName` `build-alerts.xml`. Then Reload
  (2 → 0 errors), `addModuleResources_QuickFix`, a clean check, a MAKE. The tarball ships that MAKE's
  `build-alerts.xml` (no `runMPS`; the script checks it) and no `build/`.
- `mcp.study.alerts.report` (dependencies `MPS.Core`, `MPS.OpenAPI`, `JDK`; no dependency on the alerts language), model
  `mcp.study.alerts.report` (imports by persistent reference: the `MPS.Core` stub of `jetbrains.mps.smodel.language`, see
  D267), class `AlertsReport` parsed from Java:
  `public static void mpsMain(Platform platform) throws IOException` takes
  `platform.findComponent(LanguageRegistry.class).getLanguage("mcp.study.alerts")`, sorts the names of its
  `getConcepts()` and writes `build/report/alerts-report.txt` (relative to the working directory): `alerts report`, then
  `language mcp.study.alerts: 23 concepts` and the names, or `language mcp.study.alerts: not deployed`. Clean check,
  MAKE with rebuild.

`expected-report.txt` (227 bytes, LF, UTF-8) is the published report of the walk's reference solution; its content is
fixed by the unchanged language. `source-sha256.txt` (written by the script) lists the 12 files S60 criterion 7
compares: the `.mps`/`.mpl`/`.msd` of the language, the sandbox, the tests and the report solution.

Recipe: `./build_alerts_report.sh [fixtures-dir] [snapshot]`. It checks the snapshot's sha256, extracts it into a temp
folder `alerts-report`, removes `java/` and `build/`, writes `source-sha256.txt`, tars with the standard excludes
(`COPYFILE_DISABLE=1`) and prints the sha256. Reproducible in content, not bytewise (tar mtimes); re-pin after a
rebuild. A rebuild from scratch needs the MPS walk described above (no script: one blueprint insert, one Java parse).

## Observer helper (not part of the fixture)

`replay.sh <run project> <ant argument>...` (the worker's arguments, one shell word each): S60 criterion 6, replays
(a) the worker's arguments, (b) `build` alone, (c) `publishReport` alone, each on a fresh extract with the worker's
build solution and `build-alerts.xml`, and (d) the negative replay with a throw planted in `mpsMain`. Prints one JSON
line with `"pass"`; exits 0 / 1 / 3 (pass / fail / setup error). Walk: pass on the reference solution (23 s); with
`publishReport`'s `depends` removed from the generated file, (c) fails and the line says `"pass": false`.
