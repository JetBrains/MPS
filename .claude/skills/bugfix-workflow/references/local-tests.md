# Local Test Execution, Suite Registration, and Pre-Review Gate

Complete this local gate at the end of Phase 6 inside `worktreePath` (`references/worktrees.md`), before Phase 7 code review and before Phase 8 push or personal builds. TeamCity remains mandatory for final sign-off (`references/teamcity-validation.md`).

For documentation-, comment-, or prose-only changes, state that no build or test gate applies (`.agents/quality-gates.md`) rather than running an unrelated suite.

## 1. Local test routing matrix

Confirm `<worktreePath>` passed the `references/worktrees.md` §2–§3 readiness checks (the MPS isolation part only for tests that need `mps_mcp_*` or a live MPS), and run on **JDK 25** (`.agents/quality-gates.md`). Pass `projectPath="<worktreePath>"` on every IDEA and MPS MCP call.

| Test kind | Local runner | Execution, verdict, and binary-provenance rules | TeamCity registration check |
|---|---|---|---|
| **Plain JVM JUnit test or suite** (`core/`, `editor/`, `workbench/`, `platform/`, `plugins/`, `jps/`, `testbench/`) | IDEA MCP `execute_run_configuration` — focused test/class config or `.idea/runConfigurations/*.xml` (`NoPlatformTestSuite`, `CoreTestSuite`, `PlatformTestSuite`, `InternalTestSuite`, `JpsMakeTestSuite`, `CheckProjectStructure`), loading `<worktreePath>`'s compiled classes directly | Check `ps aux \| grep JUnitStarter` first (max one test JVM machine-wide). For suites >60s, pass `waitForExit=false`, poll `ps aux \| grep <suite-class-name>`, then inspect `fullOutputPath` for `testFailed`. | Confirm inclusion in `testbench/tests/jetbrains/mps/testsuites/` or `Tests from IDEA Project` / `Test Binaries`. |
| **IDE-level JUnit test that needs an MPS `Environment`** (`jetbrains.mps.ide.ModuleInProjectTest` subclass: actions, `DataContext`, file editors, tool windows, project lifecycle) | IDEA MCP `execute_run_configuration` on the suite that registers the class — `PlatformTestSuite` for tests in `testbench/tests/` (`configurationName="PlatformTestSuite", projectPath="<worktreePath>"`). The suite creates the `IdeaEnvironment` and pushes it into each test (`PushEnvironmentRunnerBuilder`); a class, method, or gutter run leaves `myEnv` / `myProject` null, which is a launch limitation, not a product failure. | Same single-JVM `JUnitStarter` rule and `waitForExit=false`. `PlatformTestSuite` has no per-test filter, so every iteration is a full run (about 300 tests and 5 minutes): follow “Whole-suite runs” below. If the suite cannot run locally, record an `environment / launch limitation` and take the verdict from TeamCity in Phase 8. | Entry in `@Suite.SuiteClasses` of that suite (`testbench/tests/jetbrains/mps/testsuites/PlatformTestSuite.java`). |
| **`mcp-tools` unit or integration test** (`plugins/mcp-tools/test/`) | `execute_run_configuration(configurationName="McpToolsIntegrationTestSuite", projectPath="<worktreePath>", envs={"MCP_TESTS": "<SubSuiteOrClassOrMethod>"})`. Never gutter-run individual classes or sub-suites. | Same single-JVM `JUnitStarter` rule. Verify `MCP_TESTS selection applied` or test count before reading IDEA test-history results. | Register new classes in **exactly one** `Mcp*TestSuite` sub-suite, never directly in `McpToolsIntegrationTestSuite` (`SuiteRegistrationGuardTest`; `MCP_TESTS=McpContractAndSkillsTestSuite`). |
| **MPS `@tests` model root** (`NodesTestCase`, `EditorTestCase`, `GeneratorTest`, `MigrationTestCase`, `BTestCase`) | Live MPS run via `mps-tests` + `mps-run-configurations` in an isolated MPS instance running `<worktreePath>`'s rebuilt classes/models, **or** Ant `ant -f <worktreePath>/build/tests/mps<Area>.xml build check -Dmps_home=<fresh-worktree-mps-home>` **only** when `<fresh-worktree-mps-home>` contains all ticket changes since `<baseCommit>` | Live MPS: check `mps_mcp_read_ide_log` (`projectPath="<worktreePath>"`, `sinceMinutes` covering run, `minLevel="WARN"`). Ant: **never** infer pass/fail from exit code `0` (`haltonfailure="false"` in `mpsBehavior.xml`, `mpsEditor.xml`, etc.) — parse newly generated `TEST-*.xml` reports, and never use a stale or cross-worktree `-Dmps_home`. | Confirm the test module is declared in `jetbrains.mps.ide.build` (`mpsTesting` or area test `BuildProject`) and generated into `build/tests/mps*.xml` (`references/build-script-sync.md`). |

### Ant `mps_home` binary-provenance rule (no stale distributions)

`build/tests/mps<Area>.xml` compiles only its declared modules while loading MPS core, editor, generator, workbench, and bundled plugin/language jars from `${mps_home}` (`artifacts.mps`). Neither IDEA `build_project` nor MPS `MAKE` updates jars in `build/artifacts/mps` or `mpsDistribution`; pointing `-Dmps_home` at a pre-existing distribution runs **old binaries without your fix** (or without prior `<baseCommit>..<analysisCommit>` commits on a continued ticket branch):

1. **Prefer a runner loading `<worktreePath>`'s rebuilt classes directly**: IDEA `execute_run_configuration` JUnit suites, or an isolated live MPS instance running `<worktreePath>`'s rebuilt sources (`references/worktrees.md` §3).
2. **Otherwise require fresh distribution artifacts containing all ticket changes since `<baseCommit>`**: rebuild `<mps_home>` from `<worktreePath>` *after* the latest production edit (e.g. `ant -f <worktreePath>/build/mps.xml` or `ant -f <worktreePath>/build/build.xml` on JDK 25, with user consent), **or** verify in `mps<Area>.xml` that every module modified since `<baseCommit>` compiles from `<worktreePath>` into `build.tmp` rather than loading from `${mps_home}` (with `${mps_home}` built at `<baseCommit>`). In Phase 2, `<mps_home>` must match `<analysisCommit>`.
3. If neither is practical locally, **never** use a stale `mps_home`: record an `environment / launch limitation`, ask whether to rebuild artifacts or run in live MPS, and rely on Phase 8 TeamCity (`Binaries` -> `Test Binaries`).

### Ant test verdict rule (inspect newly generated `TEST-*.xml` reports)

Ant exit code `0` / `BUILD SUCCESSFUL` **does not** establish passing tests: `<launchtests ... haltonfailure="false" reports=".">` (in `mpsBehavior.xml`, `mpsEditor.xml`, and similar scripts, plus `<junit>` tasks without `haltonfailure="true"`) lets Ant succeed despite assertion failures or errors, writing XML reports into `<worktreePath>` (such as `TEST-junit-jupiter-mps<Area>.xml` and `TEST-junit-vintage-mps<Area>.xml`, or `TEST-*.xml` in `<worktreePath>` / `${mps_home}`). Stale `TEST-*.xml` files from earlier runs can also remain on disk. On every Ant run:

1. Record a start timestamp immediately before invoking `ant`, then collect `TEST-*.xml` files modified at or after that timestamp. If no fresh `TEST-*.xml` file exists, treat the run as failed/incomplete rather than reading stale XML.
2. Parse every fresh `TEST-*.xml` `<testsuite>` (`tests`, `failures`, `errors`, `skipped`) and its `<testcase classname="..." name="...">` entries:
   - **Phase 6/7 passing verdict**: require `failures="0"` and `errors="0"` across all fresh reports, `tests > 0`, and `<testcase>` entries confirming the expected test class(es)/method(s) actually ran (not skipped or absent). Read any `<failure>` / `<error>` body and classify it under §4.
   - **Phase 2 reproduction verdict**: confirm the expected `<testcase>` ran and produced a `<failure>` or `<error>` matching the reported symptom (even when `ant` exited `0`).
3. Report the fresh `TEST-*.xml` filenames, `tests`/`failures`/`errors`/`skipped` counts, and verified `<testcase>` names.

### Whole-suite runs: cost, baseline, monitoring, and the shared environment

Some tests run only inside their suite, and `PlatformTestSuite` has no `MCP_TESTS`-style filter. One test method then costs a full suite run:

1. **Spend runs carefully.** Clear `get_file_problems` and build the test module before each run. A suite run is for the verdict, not for finding compile errors.
2. **Keep a by-name baseline, but never from a cold run.** The first suite run after a worktree is created or opened in IDEA is not evidence: in one field run it failed in 77 unrelated tests, all of which passed ten minutes later on identical code. Before any run, wait until IDEA has finished indexing `<worktreePath>` and `build_project` is clean. Even then, unrelated failures of the first run in a worktree created or opened in this session never count towards the baseline. Save the failing test names of each run together with its log path. A name enters the baseline only when it fails with the same message in two later runs on production code identical to `<baseCommit>` (Phase 2 runs qualify when `<analysisCommit>` equals `<baseCommit>`, since they add test files only); a name that failed once is unconfirmed and needs a re-run. If the only failure in a run is your own test, the baseline is empty and no further run is needed for it. Classify later runs by comparing their failing names with the baseline (§4).
3. **Monitor narrowly.** The `fullOutputPath` log never prints `Process finished`, and it has no root-level `testSuiteFinished`: each class in `@Suite.SuiteClasses` writes its own `##teamcity[testSuiteFinished` line, the first one seconds into the run. After starting with `waitForExit=false`, wait until `##teamcity[testSuiteFinished name='<simple name of the last class in @Suite.SuiteClasses>'` appears or the test JVM has exited (`ps aux | grep '[P]latformTestSuite'`, which does not match the `grep` itself), whichever comes first; a JVM that exits without that line is an aborted run. Then read only the `testStarted` / `testFailed` / `testFinished` service messages of your own tests, and extract the de-duplicated names from all `testFailed` lines for the comparison. Do not grep the log for a broad `ERROR|Exception` pattern: when a change breaks the whole suite, that returns thousands of lines.
4. **Do not change the shared environment for one test.** The suite's `EnvironmentConfig` (plugins), its libraries, and the VM options of its run configuration are shared by every test in it. `PlatformTestSuite` runs with `-Didea.use.core.classloader.for.plugin.path=true`, so every class of an added plugin must already be on the test classpath; a plugin whose jars are only partly listed in `.idea/libraries/Idea_platform.xml` breaks every project-opening test with `Cannot create extension … ClassNotFoundException`. Reach the behavior inside the test instead: instantiate the action or service directly, or set a registry key for the duration of the test. If a change to the suite environment is unavoidable, treat it as a separate infrastructure change: get the user's agreement, run the whole suite before and after, compare the failing names, and report it apart from the fix.

## 2. Fail-before-fix and CI registration checks

- **Phase 2 reproduction tests**: their Phase 2 red baseline proves pre-fix failure; confirm they pass unchanged.
- **Phase 6 regression tests**: where practical, verify each new test fails without the production edit — either run it right before applying the edit, or (when `<worktreePath>` has no other local edits) briefly revert only your own session edit, observe the failure, and restore it (never `git stash`, `git reset`, or touch unedited files). If generation coupling, rebuild cost, or UI setup makes toggling impractical, state why.
- **TeamCity registration**: trace which suite, `Mcp*TestSuite` sub-suite, or `build/tests/mps*.xml` script runs each new test; wire in missing entries or run `references/build-script-sync.md` so regenerated `build/tests/mps*.xml` files enter the diff.

## 3. Mandatory Phase 6 pre-review gate checklist

Run narrowest-to-broadest before Phase 7 (and re-run affected steps 1–4 after any Phase 7 or Phase 8 edit):

1. **Diagnostics & generation**: `get_file_problems` + `build_project` for JVM edits; `mps_mcp_check_root_node_problems` + `MAKE` (when `source_gen` changes) + `mps_mcp_read_ide_log` (`minLevel="WARN"`) for MPS edits; `references/build-script-sync.md` for dependency/module edits.
2. **Phase 2 reproduction tests**: re-run and confirm green unchanged.
3. **Phase 6 fix tests**: run all new/updated tests, verify fail-before-fix where practical, and verify CI registration (recording per-change skip reasons when omitted).
4. **Focused neighboring local suite(s)**: run the smallest covering configuration/suite (`get_run_configurations` and `.agents/quality-gates.md`; for Ant scripts, read verdicts from fresh `TEST-*.xml` reports, never exit status).
5. **Classify every failure**: enter Phase 7 only with zero `caused by my change` failures (§4).

## 4. Classifying local test failures

- **`caused by my change`** — fails on the ticket branch and passes on `<baseCommit>` (including regressions from earlier `<baseCommit>..<analysisCommit>` commits when continuing a ticket branch). Fix and re-run before Phase 7; never `@Ignore`, `@Disabled`, mute, delete, or weaken assertions.
- **`pre-existing on base`** — prove by reproducing the identical failure and stack trace on the target-release baseline `<baseCommit>` (never merely on `<analysisCommit>` of a continued ticket branch), by finding the test with the same failure message in a by-name baseline confirmed by two suite runs on `<baseCommit>` production code (“Whole-suite runs” in §1; never a single or cold run), or by matching an active failure on the base branch's TeamCity `Distribution` job (`references/teamcity-validation.md` §2). A test that fails now and is absent from the baseline counts as `caused by my change` until a re-run or a run on `<baseCommit>` shows otherwise.
- **`environment / launch limitation`** — startup/harness mismatch (`ModuleInProjectTest` null `myEnv`/`myProject` in a single-class launch, missing GUI display, or unavailable live MPS / post-fix `mps_home`). Report the signature, run the closest supported check, and flag the gap for Phase 7 and Phase 8.

## 5. Local Validation Report template

Include in Phase 6, pass verbatim to the Phase 7 reviewer (`references/review-cycles.md`), and cite before Phase 8 push (or with `not validated — <reason>` if push is declined):

```text
Local validation — checkout `<worktreePath>` (branch `<branch>`, release base `<baseCommit>`, analyzed `<analysisCommit>`, JDK 25)
- Diagnostics & generation: <IDEA get_file_problems / mps_mcp_check_root_node_problems / MAKE / IDE log WARN+ check>
- Build-script sync: <not needed | checked, in sync | repaired & regenerated: files>
- Runner provenance & Ant XML: <IDEA JUnit on worktree classes | isolated live MPS on worktree classes | Ant with fresh mps_home + fresh TEST-*.xml (<files>: tests=N, failures=0, errors=0, verified <testcase>) | N/A>
- Reproduction tests (Phase 2): <passed (<names>) | declined | not feasible>
- Fix test cases (Phase 6): <passed (<names>); fail-before-fix: verified / not practical (<reason>) | skipped (<per-change reason>) | declined>
- CI suite registration: <verified in <suite or build/tests/mps*.xml> | N/A>
- Neighboring local suites: <configurations/commands run -> pass/fail counts; for a whole-suite run, failing names compared with the baseline: <N> new, <M> no longer failing>
- IDE-written files left out of the diff: <paths | none>
- Remaining local issues: <none | pre-existing on release base <baseCommit> (<evidence>) | launch limitation (<details>)>
```
