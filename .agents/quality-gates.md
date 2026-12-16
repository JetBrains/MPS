# Quality gates

Leave the code in a state you would be glad to maintain for years. The scope of a change still follows the [editing strategy](workflow.md#editing-strategy): keep it minimal and add no abstraction that the task does not need.

## General

- Prefer focused validation first: inspect the affected file or model, then run the smallest relevant build, test, or run configuration.
- Prose-only changes (documentation, comments) have no build or test gate. Say that explicitly instead of running a suite to have something to report. The one exception is the skill catalog: after any change under a skill folder in either catalog or in the blueprints, run `McpContractAndSkillsTestSuite` (see [MCP tools tests](#mcp-tools-tests)).
- For cross-cutting changes, validate both the MPS side and the JVM side.
- If validation cannot be run because the required IDE, MPS, authentication, or external service is unavailable, say exactly what was skipped and why.
- These local gates always apply. A green local build is not evidence about TeamCity; when a workflow requires remote CI, that is a separate gate (see [TeamCity](tools.md#teamcity)).

## Java and Kotlin

- Builds and tests for this project run on JDK 25. IDEA run configurations use the project SDK `JB JDK 25` (`.idea/misc.xml`). A run started from a shell or another tool can pick a different JDK. Before trusting a build or test failure, confirm the JDK: the command line of the test JVM (`ps -o command= -p <pid>`) starts with the `java` binary that ran it. Run that binary with `-version` and expect 25.
- Use IDEA diagnostics such as `get_file_problems` and then run the nearest relevant test, run configuration, or `build_project`.
- Use `get_run_configurations` to find existing focused test suites or application configurations before inventing a new way to run code.

## Running test suites

- Most run configurations execute locally and headlessly via `execute_run_configuration`, including large MPS-environment JUnit suites that bootstrap their own environment (e.g. `CoreTestSuite`, `CheckProjectStructure`).
- Never run multiple test suites concurrently — they share MPS environments, project locks, and state, and will fail with contention errors. Before starting a suite, check that no other test JVM is already running: `pgrep -fl JUnitStarter` prints nothing.
- A long-running suite outlasts the `timeout` of `execute_run_configuration`. A "Timed out" result is **not** a test failure — the JVM process keeps running. Start the suite with `waitForExit=false` and wait for it as follows.
  1. Resolve the PID of the test JVM once, with `pgrep -f 'JUnitStarter.*<suite fully qualified name>'`. If it prints nothing yet, retry for up to a minute. An empty result after that means the launch failed, so read the tool output. Check that PID afterwards. Do not run `pgrep` or `ps | grep` with the suite name again later: the name also matches other suites and other sessions' log watchers.
  2. Poll the `fullOutputPath` log. It holds TeamCity service messages and never gets a `Process finished` line. The run is complete when the log contains `##teamcity[testSuiteFinished name='<name>'`, where `<name>` is the name in the log's first `testSuiteStarted` line, or when the PID is gone. A filtered run can start several top-level suites; then wait for the last one or for the PID to go. Poll with `grep -qF` in a loop that has a timeout. Do not wait with `tail -F`, which never exits.
  3. Read the log for `testFailed` entries and compare the `testStarted` count with what you expected to run.
- Tests based on `jetbrains.mps.ide.ModuleInProjectTest` fail at startup with `myEnv`/`myProject` null when launched through `execute_run_configuration` — they need an MPS `Environment` provided by a different runner. Treat that signature as a launch limitation, not a code defect: report it and have the user run those in a full MPS context.

## MCP tools tests

- The same `myEnv`/`myProject` null signature appears for individual `*McpToolset*IntegrationTest` classes: their environment is created once by the `McpToolsIntegrationTestSuite` run configuration. Never launch an mcp-tools test, class or sub-suite from the editor gutter; the generated configuration lacks the VM parameters and the environment.
- `McpToolsIntegrationTestSuite` is the union of five `Mcp*TestSuite` sub-suites and stays the full gate (and the only TeamCity entry). Register a new test class in exactly one sub-suite, never in the umbrella; `SuiteRegistrationGuardTest` fails otherwise.
- Run a subset in the same environment with `execute_run_configuration(configurationName="McpToolsIntegrationTestSuite", envs={"MCP_TESTS": "..."})`. The value is a comma-separated list of sub-suite simple names, test class simple names, or `ClassSimpleName#methodName` (Kotlin backtick name verbatim, spaces allowed). An unknown name or an empty match fails initialization; TeamCity ignores the variable.

  | Changed | Run |
  |---|---|
  | one toolset class | its test class (`MCP_TESTS=<TestClass>`), then its sub-suite |
  | `common/`, `McpIntegrationTestBase`, the umbrella, `testbench` | umbrella (no `MCP_TESTS`) |
  | a tool name, parameter, or `@McpDescription` | the toolset's sub-suite + `McpContractAndSkillsTestSuite` |
  | skill catalog (blueprints, copies, scripts, `references/`) | `McpContractAndSkillsTestSuite` |
  | types / `query_nodes` GET_TYPE | `McpNodeToolsTestSuite` + `SkillTypeQueryRoutingTest` |

- A filtered run prints `McpToolsIntegrationTestSuite: MCP_TESTS selection applied, running only: ...` and writes its IDEA test-history entry under the umbrella's name with fewer tests; a verdict lookup in those files must check the test count or that line before treating a run as the full gate.
- A sub-suite run is a suite run: one at a time, machine-wide, gated on no running `JUnitStarter` JVM like the umbrella.

## MPS models and generators

- For MPS model changes, run `mps_mcp_check_root_node_problems` on every root you touched (it also accepts a model or module reference), then rebuild or regenerate only when the downstream generated code may change ([conventions](conventions.md#generated-code) cover committing the regenerated sources).
- For generator changes, validate both the MPS generator result and the affected generated Java/Kotlin compilation path.
- If the MPS MCP tools appear to be missing, check the names you were actually given before concluding anything (see [MPS tools](tools.md#jetbrains-mps-mps_mcp_)). If they are genuinely unavailable, stop and say so; never fall back to editing a serialized model as text.

## Live MPS verification

- Live MPS verification (a change exercised through a running MPS, e.g. over MCP) must include grepping the IDE log for `WARN` / `ERROR` / `SEVERE` lines in the run window; a clean tool envelope can hide a logged stack trace. Read it with `mps_mcp_read_ide_log` (`sinceMinutes` covering the run, `minLevel="WARN"`); `.agents/skills/mps-mcp-workflow/references/ide-log.md` covers the fallbacks (`mps_mcp_list_open_projects` `logFile`, rotation by hand).
- Ask the user to start MPS when MPS is not running or its MCP server is disconnected. Start it yourself only when the user asks. MPS is started from source with the `MPS` or `MPS (2nd inst.)` run configuration; that call may time out after launching the long-running GUI, which is expected. Confirm MPS is up with `mps_mcp_list_open_projects`, with `pgrep -fl jetbrains.mps.Launcher`, or by recent activity in `log/idea.log` (repository saving, exiting dumb mode).
