# Phase 2 — Reproduction Tests

Reproduction tests show the reported problem before anyone explains it. They are written only when the user asked for them in Phase 0.5, and they are the only project files written before the Phase 4 implementation authorization.

## Proposing the location (Phase 0.5) and re-verifying in Phase 2

The proposal attached to the up-front Phase 0.5 question is **preliminary** because Phase 0 runs against the starting checkout before Phase 1 resolves the target release and `worktreePath`. It names:

- the module and the test model or source root, as a path the user can open;
- the kind of test: a JUnit class in a Java/Kotlin test module, an IDE-level test in `PlatformTestSuite` (a `ModuleInProjectTest` subclass, or an `EnvironmentAware` class outside `testbench/tests`), or a `NodesTestCase`, `EditorTestCase`, `GeneratorTest`, or `MigrationTestCase` in an MPS `@tests` model;
- whether an existing test class or root is extended or a new one is created, and its proposed name;
- the suite or run configuration that executes it locally, and whether TeamCity will pick it up without further registration.

Prefer the test module that already covers the subsystem over a new one. Find it with a handful of read-only lookups (the tests next to the classes or language named in the issue, the suite that registers them — `grep -n '<package or class>' testbench/tests/jetbrains/mps/testsuites/*.java` — and `get_run_configurations`); `.agents/quality-gates.md` and `references/local-tests.md` describe the suites, runners, and launch limits. A new test module is a last resort: it needs build-script registration (`references/build-script-sync.md`) and usually a TeamCity suite entry, so say that in the proposal.

Check the kind against what its harness can reach before proposing it; a kind that the harness rules out costs the user a second and third confirmation later:

- **`@tests` roots** run in a test JVM where `UndoManager`, `FileEditor`, and `DataManager.getInstance()` must not be reached (`mps-tests`, Critical Directives). Read those directives before proposing any `@tests` kind. An `EditorTestCase` covers editor cells, intentions, and editor actions; it does not cover what sits above the editor component.
- **IDE-level behavior** — an MPS or platform action resolved through a `DataContext`, a file editor such as `MPSFileNodeEditor`, a tool window, project open/close — goes into a Java or Kotlin JUnit class extending `jetbrains.mps.ide.ModuleInProjectTest`, placed next to the precedents in `testbench/tests/jetbrains/mps/ide/` (`GoToRootNodeShortcutTest`, `PasteNodeActionTest`; the base class's helpers are package-private) and registered in `PlatformTestSuite`. It runs only as part of the suite that registers it, about five minutes per run (`references/local-tests.md` §1); say so in the proposal.
- **IDE-level test outside `testbench/tests`.** `testbench/tests` depends on the workbench modules, not the reverse, so a test in, say, `workbench/mps-workbench/tests` cannot extend `ModuleInProjectTest`. Implement `jetbrains.mps.tool.environment.EnvironmentAware` instead, keep the pushed `Environment`, and build what the test needs from it (`env.createEmptyProject()` in `@Before`, `env.closeProject(…)` in `@After`; precedent: `UsagesTreeVirtualPackageOrderTest`). Register the class in `PlatformTestSuite` too: launched alone it gets no environment, the same launch limitation.
- **Test-mode guards.** Some UI code returns early under `RuntimeFlags.isTestMode()` or in a headless application: `MPSTree.rebuildNow()` rebuilds nothing there, so a tree test calls the tree's `rebuild()` itself (protected, so from a test in the tree's package, as `UsagesTreeVirtualPackageOrderTest` does). When a UI call has no effect in a test, look for such a guard before reporting “not reproduced”.

At the start of Phase 2 — once Phase 1 has resolved `worktreePath` and pinned `analysisCommit` — re-verify that the proposed module, test root, test kind, local runner, and TeamCity suite registration exist and apply at `<analysisCommit>`. When the worktree is not on disk yet, read them with `git show <analysisCommit>:<path>` / `git ls-tree <analysisCommit> <dir>`. The `references/worktrees.md` §2–§3 readiness checks follow once the worktree exists (Phase 2 step 2); the MPS isolation part of §3 is needed only when the tests are `@tests` roots or otherwise need a live MPS. If nothing changed, state the location and proceed: the Phase 0.5 “yes” and the Phase 1 confirmation of checkout and branch already cover it. If the location or kind had to change (for example, a test helper or suite was added only in a newer release, or the harness limits above rule the proposed kind out), present the adjusted proposal and confirm it in one question before writing test files.

## Writing the tests

- Encode the report, not a theory: the steps, input, and expected versus actual behavior from the issue, its comments, and its attachments. Use attached models or samples as fixtures where possible, reduced to what the problem needs.
- Keep the set small: one test per distinct reported symptom. Variations and edge cases belong to the test cases of Phase 6.
- Name the tests after the behavior and mention the issue ID where the surrounding tests do so.
- Follow the conventions of the surrounding tests. For `@tests` models load `mps-tests`; edit them with `mps_mcp_*` tools only.
- Touch no production code. If the problem cannot be reached without a production change (for example, a missing test hook), stop and report that instead of making the change.
- Leave the suite's shared environment alone: no plugin, library, or VM option added to a suite or its run configuration for this test (“Whole-suite runs” in `references/local-tests.md`). Reach the behavior from inside the test, or report the obstacle.

## Running and classifying

Run the new tests inside `worktreePath` using the narrowest runner from `references/local-tests.md` (observing its JDK 25, single-JVM `JUnitStarter`, >60s `waitForExit=false`, live MPS IDE log, and Ant fresh `TEST-*.xml` verdict rules — never Ant's exit code, since `haltonfailure="false"` exits `0` even when assertions fail) and classify each:

| Outcome | Meaning | Next |
|---|---|---|
| Fails as reported | Reproduced: the failure matches the issue (same exception, same wrong result). | Keep the output as the baseline; continue with Phase 3. |
| Fails for another reason | The test is wrong or hits a different problem. | Correct the test. If it reveals a separate defect, tell the user; do not fold it into this fix without agreement. |
| Passes | Not reproduced on this base. | Check the target version and base, the environment in the report, and whether the issue is already fixed (prior art). Report and ask whether to refine, continue without reproduction, or stop. |
| Cannot be written or run | Not feasible: needs UI or timing that cannot be made deterministic, an external environment, or a harness that does not exist. | Stop after a reasonable attempt, explain the concrete obstacle, and ask how to proceed. |

A launch limitation described in `.agents/quality-gates.md` and `references/local-tests.md` (for example the `ModuleInProjectTest` null `myEnv`/`myProject` signature of a single-class launch) is not a reproduction. Run a `ModuleInProjectTest` subclass through the run configuration of the suite that registers it. Run an `@tests` root in an isolated live MPS instance loaded from `<worktreePath>`, through the area's `build/tests/mps*.xml` script using a `-Dmps_home` built from `<worktreePath>` at `<analysisCommit>` and inspecting newly generated `TEST-*.xml` reports (`references/local-tests.md` §1), or ask the user to run it in MPS.

## Report

```text
Reproduction tests: <N> created in <location> | declined | not feasible
- Tests: <class or root names and what each asserts>
- Run: <suite / run configuration / command>; for a whole-suite run, the log path and baseline evidence under references/local-tests.md §1 and §4
- Outcome: <reproduced | not reproduced | not feasible>, with the failure excerpt or the reason
- Open points: <uncertainties, separate defects noticed, or none>
```

## Afterwards

- The tests stay as written, failing, until the fix. Do not disable, ignore, or weaken them to get a green run, and do not commit or push them on their own.
- Phase 3 uses the failure output as evidence. Change a reproduction test during analysis only if it asserts the wrong thing, and say what changed and why.
- In Phase 6 the same tests must pass with the fix; they are reviewed together with it in Phase 7.
