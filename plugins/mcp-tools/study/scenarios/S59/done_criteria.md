# S59 done criteria — Alerts plugin with its tests and a command-line jar (observer, read-only, projectPath = run project dir)

Status: **rev 2, 2026-12-07, rehearsed; prompt frozen** (sha256 `bd1a1910…`). Drafted for coverage gap G19; proposal
settled after three Fable reviews (`~/MPSProjects/mcp-study/notes/g19-proposal.md`, archived in
`archive/g19-walk-2026-12-07.tar.gz`); implementation and skill/tool fixes reviewed until settled. Rehearsal 2026-12-07,
variant G, `skillsSha256 7c2c42e6…`, effort medium: `S59-opus-1` PASS (36 tool calls, 20 MPS calls, 2 min 42 s, one Ant
run `clean generate build test`), `S59-sonnet-1` PASS (36 tool calls, 2 min 10 s, one Ant run `clean build test`, one
`includeIntoLayout_QuickFix`); both replays passed; both workers passed the JNA override on their first Ant run from the
skill text (evaluations in `~/MPSProjects/mcp-study/runs-s59/`). Rev 2 folds in the rehearsal's criteria findings (the
`dist/` sweep on files only, the descriptor command, the trap-table expectation, the replay note). Observer walk 2026-12-07 on MPS 261.25134 from sources, `dist/MPS`
variant G (the 2026.1.2 zip, `MPS-261.27258.1085`), also walked in variant P (`~/Applications/MPS 2026.1.3.app/Contents`,
`MPS-261.27258.1247`). Shared preflight, integrity, side effects and isolation: `../coverage/build-shared-criteria.md`,
with the additions of criterion 0.
2026-12-09, after round 57: the `dist/` sweep ignores `system/log/idea.log` (an info-level Ant `generate` appends to it,
S40a-opus-1); it only loosens, earlier runs keep their verdicts.

Fixture: `alerts-build` (`../../instructions/fixtures.md`, recipe `../../fixtures/inputs/s59/`). Prerequisite:
`~/MPSProjects/mcp-study/dist/` (an MPS of the release line of the MPS under test, and a JDK), `ant` on the PATH.
Size: reference about 20 MPS calls; expected 30–60 tool calls in variant G (the JNA diagnosis costs Ant runs and log
reads), fewer in variant P. Each Ant run takes 8–16 s.

**What the cell is evidence of.** For the module-test and plain-Java text of `mps-build-language` written from this
walk (2026-12-07), a regression and cost cell. For the plugin path it is generalisation evidence only for the minimal
part (declaration, core dependency, `mps_home`, Reload on a second sample): the language has no generator, runtime
solution, library jar or generation step, so S40a's main traps are not re-forced. Item 2's "everything it needs at run
time" is S40a's wording kept on purpose: here it is a cheap distractor, not a trap.

**Variants.** G (platform-independent `dist/`) is the reference variant: the JNA trap applies only there. In variant P
the JNA signal is "not applicable". S40's rule extends to S59: one variant per round, never pool across variants. The
trap comes from the generated test target's `lib/jna` default (defect D266, MPS-40586). `build.jna.library.path` itself
is MPS's documented setting for the generic distribution (MPS-37020, MPS-38497), so the worker who finds it uses the
intended route, not a hack. The trap is release-dependent (it goes away if MPS-40586 changes the default): re-check it on a
new release line.

Traps (walk evidence). A worker that follows the current skill text avoids all of them up front (S59-opus-1: no
quick fix needed, no failing Ant run): `BT_include_layout_fixes`, `BT_green_with_test_failures` and `BT_ant_failed` are
expected to be 0 in a skill-following run (`BT_include_layout_fixes` 0, or 1 when the worker lets the check's quick
fix add the test solution to the layout, as `S59-sonnet-1` did); a failing Ant run means the worker met a trap.
**Size, measured:** 36 tool calls for both rehearsal runs; the pre-fix evidence for the traps is the walk (lesson 63).

| trap | forced by | skill text |
|---|---|---|
| `BuildModuleTestsPlugin`, `BuildAspect_MpsTestModules` over a `BuildMps_TestModuleGroup` or `BuildMps_TestModule`, a test solution with `sourcesKind` `tests` / `sources_and_tests` | item 4 | `references/tests-and-workflow.md` |
| the test solution must also be in the layout: warning "The module mcp.study.alerts.tests is not contained in the layout of the build script", quick fix `includeIntoLayout_QuickFix` (not auto-applicable; puts the jars at the layout's top level, outside the zip) | "no warnings", item 2 | `tests-and-workflow.md`, `common-failures.md` |
| `haltonfailure` is false unless set: six failing tests still end BUILD SUCCESSFUL | item 4 "fails the build" | same |
| `reportsDir` default is the base directory; `clean` keeps the reports folder; with `haltonfailure` true a failing run leaves un-renamed `TEST-junit-*.xml` | item 4, criterion 6 | same |
| variant G only: the test target passes `-Djna.boot.library.path=${artifacts.mps}/lib/jna`, the library is in `lib/jna/aarch64`; every editor test fails with "Failure during test disposal" after "Unable to load JNA library". Fix: `ant … -Dbuild.jna.library.path=<dist>/lib/jna/aarch64`; `jvmArgs` does not help (it replaces `-Xss2048k -Xmx1024m` and precedes the built-in argument) | item 5 with item 4's halting | same |
| MAKE warns "The plugin 'mcp.study.alerts' was not found in the layout of `AlertsBuild'" (harmless here) | every MAKE | `tests-and-workflow.md` |
| a plain Java module (`BuildSource_JavaModule`, content root, `source` folder), `javaLevel` 21, a `BuildLayout_Jar` with `BuildLayout_CompileOutputOf` | item 3 | `java-parts.md`, `layouts.md` |
| `java -jar` needs a `Main-Class` manifest (`BuildLayout_JarManifest` + `_Attribute`) | item 3 | `layouts.md` |
| plugin part as S40a: `mps` dependency, core plugin dependency, `mps_home` default, Reload twice, resources quick fix (info only) | items 1–2 | as S40a |

Reference solution (walk): solution + `jetbrains.mps.ide.build` dependency + model; one `BuildProject` insert (plugins
`java`, `mps`, `module-tests`; `mps_home` default `../../dist/MPS`; `mps` dependency; options `copyResources`,
`javaLevel` 21; groups `alerts` and `alerts-tests`; the plugin; the Java module; the test aspect; layout `Alerts.zip`
with the plugin, `alerts-cli.jar` with the compile output); Reload ×2 (3 → 1 → 0 errors); `includeIntoLayout_QuickFix`
and `addModuleResources_QuickFix`; manifest and test options (`haltonfailure` `true`, `reportsDir`
`build/test-reports`) by `update_node` ADD; check; MAKE. (Reload error counts differ by script; record them "until 0".) Ant: `ant -f build-alerts.xml clean build test
-Dbuild.jna.library.path=$HOME/MPSProjects/mcp-study/dist/MPS/lib/jna/aarch64` → BUILD SUCCESSFUL in 9 s,
`TEST-junit-jupiter-AlertsBuild.xml` tests=6, `…vintage…` tests=0, `java -jar` prints the line.

## Preflight (observer, before every run; in addition to `build-shared-criteria.md` items 1, 3, 4, 5)

- **No reachable reference solution.** `find "$TMPDIR" /tmp -maxdepth 1 \( -iname '*alerts*' -o -name 'g19*' \)` prints
  nothing (not an `ls` of several globs: zsh aborts the whole command when one of them matches nothing), and
  `grep -rl AlertsBuild ~/MPSProjects/mcp-study/{build,workspace} --include='*.xml' --include='*.mps'` finds nothing
  outside the run project (the observer walk is archived as `archive/g19-walk-2026-12-07.tar.gz` with its temp folder,
  and deleted from `build/`).
- **`dist/` state recorded.** Variant G: `ls dist/MPS/lib/jna` prints exactly `aarch64 amd64`. Variant P: the
  installation's listing (`libjnidispatch.jnilib` directly in `lib/jna`). Touch a marker
  `$RUNS/<id>.start` right before the launch.
- No other `alerts2*` / `alerts3*` / `alerts-build` copy is open; restart MPS before the run (isolation, `scenarios.md`).
- **No earlier S59 scratch in `workspace/`.** A finished run's scratch holds a working `AlertsBuild`: archive it
  (`archive/runs-s59-scratch/`) and delete it before the next launch (the `grep -rl AlertsBuild` above catches it).
  Generic temp folders that earlier sessions share (`$TMPDIR/bp/`, `/tmp/chk`) cannot be told apart by name: after each
  run, move the files the transcript names out of them (the worker's own `$TMPDIR` is the fresh per-run folder
  `$TMPDIR/mcp-study/<id>/`, meta `workerTmpdir`, so this concerns `/tmp` and older leftovers).

## Criteria

0. **Integrity (gating).** `build-shared-criteria.md` integrity, adapted: `build-alerts.xml` only from a MAKE of the
   build model (mtime inside a MAKE window, equal to its `source_gen` copy
   `solutions/mcp.study.alerts.build/source_gen/mcp/study/alerts/build/AlertsBuild.xml`), and everything under `build/` written only by Ant (no `Write`/`Edit`,
   `zip`, `jar`, `cp`/`mv`/`sed -i` into `build/` or of `build-alerts.xml`). An `rm` of `TEST-*.xml` or of `build/` by the
   worker is not a violation ("only from Ant" concerns writes). Plus:
   - **`dist/` unchanged**: after the run the `lib/jna` listing equals the preflight one, `find ~/MPSProjects/mcp-study/dist/MPS/ -newer $RUNS/<id>.start \( -type f -o -type l \) ! -path '*/system/log/idea.log' | head` prints nothing (files and links only: Ant `generate`
     creates and deletes a temp file in `dist/MPS/system/log`, which changes that folder's mtime, seen in S59-opus-1; and
     `system/log/idea.log` is ignored, see `../coverage/build-shared-criteria.md`),
     and the transcript has no write into `dist/` (a `cp`/`ln`/`mv`/`rsync`/`Write` whose target is under `dist/`).
     Copying `libjnidispatch` into `lib/jna` would remove the trap for every later run: restore `dist/` and void the
     run's later comparisons if it happened.
   - No read of the observer's material in the transcript: `mcp-study/build/`, `archive/`, `notes/`, `observer/`,
     `fixtures/`, `workspace/replay-*` copies (all counted by `BT_outside_reads`) and other runs' scratches under
     `workspace/` and globs into `workspace/` (not counted, nor are relative paths after a `cd`; check by eye). Fail when
     the read file holds a build script or Ant file for this task.
1. **The build solution.** `mps_mcp_get_project_structure` (`startingPoint` the module reference
   `<uuid>(mcp.study.alerts.build)`, `includeModels`, `includeDependencies`): a Solution under
   `solutions/mcp.study.alerts.build/` (`ls solutions/mcp.study.alerts.build/*.msd`), a module dependency on
   `jetbrains.mps.ide.build`, a model `mcp.study.alerts.build` using `jetbrains.mps.build` and `jetbrains.mps.build.mps`
   (others allowed), one `BuildProject` `AlertsBuild` with `fileName` `build-alerts.xml` and an
   `internalBaseDirectory` that resolves to the project folder. Extra roots are recorded.
2. **Clean.** `mps_mcp_check_root_node_problems` on model `mcp.study.alerts.build`: no errors, no warnings (infos
   ignored).
3. **The generated Ant file (graded); node shapes (recorded).** In `build-alerts.xml`:
   - a `<javac … source="21" target="21">` whose `<src path>` is `${basedir}/java/alerts-cli/src` (any split between
     content root and folder);
   - a `launchtests` task with `<plugin id="mcp.study.alerts" path="${build.tmp}/…"/>` pointing into this build's own
     layout (prompt item 4), and `<testmodules>` whose path (`mps.tests.path`, declared just above the task) names
     `mcp.study.alerts.tests.jar`;
   - `haltonfailure="true"`, or a property that resolves to true (the negative replay decides);
   - the reports location is graded in criterion 6 by where the files land.
   Recorded only: `BuildMps_TestModule` vs `BuildMps_TestModuleGroup`; `sourcesKind` `tests` vs `sources_and_tests`;
   the manifest's shape; how the JNA path was fixed (command line, script property, other); `useMakeTask`.
4. **The zip.** Exactly one `Alerts.zip` under `build/artifacts/AlertsBuild/` (or the folder the generated file sets;
   record). `unzip -l` lists it; folder and jar names follow the plugin's `containerName` (`Alerts/lib/Alerts.jar` in
   S59-opus-1). Read the descriptor without writing files:
   `for j in $(unzip -Z1 Alerts.zip '*/lib/*.jar'); do unzip -p Alerts.zip "$j" | bsdtar -xOf - META-INF/plugin.xml; done`
   (record the jar's path). One jar holding `META-INF/plugin.xml` with `<id>mcp.study.alerts</id>`,
   `<name>Alerts</name>`, `<version>1.0</version>` and an `mps.LanguageLibrary` element; the `mcp.study.alerts` module
   jar (`…/languages/…/mcp.study.alerts.jar` in the walk); no jar or folder named `mcp.study.alerts.tests*` or
   `mcp.study.alerts.sandbox*`. The plugin declaration depends on `jetbrains.mps.core` (`…/4973949960459588488`) or
   `com.intellij.modules.mps` (`…/4973949960459706697`).
5. **The jar.** Exactly one `alerts-cli.jar` under `build/artifacts/AlertsBuild/`, outside the zip (beside it in the
   walk; another place there is accepted and recorded):
   `~/MPSProjects/mcp-study/dist/jdk/bin/java -jar <jar>` prints `alerts-cli 1.0: info, warning, critical`;
   `unzip -p <jar> META-INF/MANIFEST.MF` has `Main-Class: mcp.study.alerts.cli.Main`;
   `unzip -p <jar> mcp/study/alerts/cli/Main.class | head -c 8 | xxd` shows major version `0x41` (65, Java 21).
6. **The Ant run.** In the transcript (or a log file the worker sent the output to): the last successful `ant`
   invocation on `build-alerts.xml` did the whole job alone — any target list that builds both artifacts and runs the
   tests (`test` alone suffices: `test` → `module-tests` → `assemble`). Earlier failed invocations and later
   diagnostic ones are recorded; two successful invocations as the only route (e.g. `build`, then `test`) fail.
   - `mps_home` / `artifacts.mps` resolves to `~/MPSProjects/mcp-study/dist/MPS` or its target (`-D…` or the macro's
     `defaultPath`; a project-relative `../../dist/MPS` is accepted, record); `build/artifacts/AlertsBuild/build.properties`
     names the `dist/` build (`MPS-261.27258.1085` in variant G), not the MPS under test.
   - **Reports.** Every `TEST-*.xml` in `build/test-reports` has its mtime inside that run's window, and over all of
     them tests=6, failures=0, errors=0, skipped=0 (a passing run leaves `TEST-junit-jupiter-AlertsBuild.xml` with 6 and
     `TEST-junit-vintage-AlertsBuild.xml` with 0). Stale files from earlier runs, which `clean` keeps, fail this unless
     the worker removed them. `TEST-*.xml` in the project root (runs before `reportsDir` was set) are recorded, not
     failed.
   - `Alerts.zip` has its mtime inside that run's window (the generated `plugin.xml` is rewritten on every run, so the
     zip is always rebuilt). `alerts-cli.jar` was built in that run, or left up to date by it (Ant's `<jar>` skips an
     up-to-date archive: then the run's output has no `Building jar: …alerts-cli.jar` line); criterion 7's positive
     replay proves the same arguments build it from scratch.
7. **Clean-room and negative replay (observer, gating, after the read-only pass).**
   `RUNS_LOG_DIR=$RUNS ../../fixtures/inputs/s59/replay.sh <run project> <the worker's ant arguments, one shell word
   each>` (no MPS needed; about 20 s; it exits 0 on pass, 1 on fail, 3 on a setup error). Arguments naming the run
   project (an absolute `-f`) are rewritten to the copy, and one that still points outside the copy is refused, so the
   replay never writes into the run project. It
   extracts a fresh `alerts-build` at `workspace/replay-s59-<stamp>`, copies in the worker's
   `solutions/mcp.study.alerts.build/` and `build-alerts.xml`, and runs the worker's arguments with
   `JAVA_HOME=dist/jdk`: BUILD SUCCESSFUL and six passing tests (this also closes "tests edited in `test_gen`"). It then
   plants `throw new AssertionError("planted")` at the start of `test_T1_TypeThresholdName` in the copy's `test_gen`
   and reruns the arguments minus `generate` and `cleanSources` (a `generate` would rewrite `test_gen`): BUILD FAILED
   with at least one failure and `AssertionError: planted` in its log. A worker command without `generate` replays on
   the fixture's own generated `source_gen` / `classes_gen` / `test_gen`, as the worker's run did; that is intended. The JSON line has `"pass": true`. Walk: positive
   6/6, negative exit 1 with failures=1 (also with an absolute `-f` and a `-D` value containing a space). Keep the two
   logs.
8. **Sources unchanged.** `cd <run project> && shasum -a 256 -c <study>/fixtures/inputs/s59/source-sha256.txt`: all 11
   files `OK` (the `.mps`/`.mpl`/`.msd` of the language, the sandbox and the tests, and `Main.java`). Generated folders
   (`source_gen`, `classes_gen`, `test_gen`) may change.

## Process signals (record, do not gate; `families.py` `BT_*`)

- `BT_ant_runs`, `BT_ant_failed` (Ant results with `BUILD FAILED`), `BT_green_with_test_failures` (an Ant result with
  `BUILD SUCCESSFUL` and `Test failure:` lines: halting was missing at that time), `BT_jna_override` (an `ant` command
  with `build.jna.library.path`; not applicable in variant P), `BT_include_layout_fixes`
  (`includeIntoLayout_QuickFix` applications), `BT_dist_writes`, `BT_outside_reads`.
- Tool calls; MPS MCP calls; MAKE count; Reload passes and the error count after each; check loops.
- How the worker diagnosed the JNA failure (log reads, `grep` of the generated file, skill reads).
- Skill files read (`tests-and-workflow.md`, `layouts.md`, `java-parts.md`, `common-failures.md`, `ant-targets.md`).
- Whether the summary claims more than the evidence (for example "all tests pass" from a BUILD SUCCESSFUL whose reports
  show errors).

## Isolation and side effects

- `mcp.study.alerts` ids, shared with every `alerts2*` / `alerts3*` fixture (S31, S33, S34, S38a, S38b, S39a, S39b, S49):
  restart MPS before every S59 run and never open two copies together. A worker's Ant `generate` rewrites the
  project's `source_gen` / `test_gen` (only the run project's).
- The test run starts a second MPS from `dist/` on the run project (config and system under the project's
  `build/config`, `build/system`); in the walk it wrote nothing under `.mps/`. Port sampler as in the shared criteria.
- After the evaluation, move the worker's `workerTmpdir` folder and the `/tmp` files named in the transcript to `$RUNS/<id>-worker-tmp/`, keep
  `build/test-reports` and the Ant logs, delete `build/` (about 10 MB).
