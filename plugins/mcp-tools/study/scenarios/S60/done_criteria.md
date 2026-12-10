# S60 done criteria — Alerts report: run code from a solution and a custom workflow task (observer, read-only, projectPath = run project dir)

Status: **rev 3, 2026-12-07, rehearsed; prompt frozen** (sha256 `34be52ea…`). Rev 2 (after S60-opus-1): criteria 4 and 5
no longer require the files on disk to come from criterion 5's run (the prompt's self-check rewrites them). Rev 3 (after
S60-sonnet-1): filtered Ant output is judged by the listing around it (criterion 5); `BT_ant_runs` counts Bash calls.
Rehearsal 2026-12-07, variant G, `skillsSha256 5af0b655…`, effort medium: `S60-opus-1` PASS under rev 2 (28 tool calls,
14 MPS calls, 2 min 15 s; one `build` run, then `publishReport` alone after `rm -rf build`), `S60-sonnet-1` PASS (26 tool
calls, 15 MPS calls, 1 min 37 s; one wrong child role `requiredPlugins`, fixed from `get_concept_details`); all four
replays passed for both; both added `requiredPlugin` and the layout entry up front from the skill text, so no trap
fired (`RC_*` trap columns 0): a regression and cost cell, not a model discriminator; the walk is the pre-fix evidence
(evaluations in `~/MPSProjects/mcp-study/runs-s60/`). Drafted for coverage gap G32; proposal settled after two
Fable reviews (`~/MPSProjects/mcp-study/notes/g32-proposal.md`, archived in `archive/g32-walk-2026-12-07.tar.gz`).
Observer walk 2026-12-07 on MPS 261.25134 from sources, `dist/MPS` variant G (the 2026.1.2 zip,
`MPS-261.27258.1085`), also walked in variant P (`~/Applications/MPS 2026.1.3.app/Contents`, `MPS-261.27258.1247`).
Shared preflight, integrity, side effects and isolation: `../coverage/build-shared-criteria.md`, with the additions
below.
2026-12-09, after round 57: the `dist/` sweep ignores `system/log/idea.log` (an info-level Ant `generate` appends to it,
S40a-opus-1); it only loosens, earlier runs keep their verdicts.

Fixture: `alerts-report` (`../../instructions/fixtures.md`, recipe `../../fixtures/inputs/s60/`). Prerequisite:
`~/MPSProjects/mcp-study/dist/` (an MPS of the release line of the MPS under test, and a JDK), `ant` on the PATH.
Size: reference about 10 MPS calls after the fixture state; expected 25–50 tool calls. Each Ant `clean build` takes
about 4 s.

**What the cell is evidence of.** The first cell that extends an existing build script, and the first that forces
`run code from solution` (`BuildSolutionRunnerPlugin`, `BuildSolutionRunnerAspect`, `RequiredPlugin`) and the workflow
language (`BuildCustomWorkflow`, `BwfTask`, `BwfSubTask`, `BwfAntStatement`, `BwfTaskPart`). The `mps-build-language`
text for both was rewritten from this walk (2026-12-07), so the cell is a regression and cost cell for that text; the
pre-fix evidence for the traps is the walk (lesson 63). The prompt names neither `requiredPlugin` nor the layout. The
"not deployed" clause of "Done when" turns the silent `requiredPlugin` trap into a diagnosis-cost trap: the worker sees
it in the report.

**Variants.** G (platform-independent `dist/`) is the reference variant; in it the run logs JNA noise (harmless).
Variant P passes the same way without that noise. No trap is variant-specific; record the variant anyway and never
pool across variants (S40's rule).

**Release dependence.** The `XmlForeignRefValue` MAKE failure of a run solution missing from the layout, the closure
rule (the run loads only the run solution's dependency closure plus `requiredPlugin`s) and the automatic plugin of a
language the solution depends on are product behaviour of 2026.1: re-check them on a new release line.

Traps (walk evidence). A worker that follows the current skill text avoids all of them up front:
`RC_make_xmlforeignref`, `RC_runner_check_error` and `RC_not_deployed_seen` are expected to be 0 in a skill-following
run; each non-zero count is a trap met.

| trap | forced by | skill text |
|---|---|---|
| `BuildSolutionRunnerAspect` can be a child only when `BuildSolutionRunnerPlugin` is in `plugins` | item 1 | `tests-and-workflow/run-code-from-solution.md` |
| `classSimpleName` empty means `MainClass`: check error "Cannot find public static void MainClass.mpsMain(...) in mcp.study.alerts.report" | item 1, "no errors" | same |
| the run solution must be in the layout: declared only in `parts`, the check is clean and MAKE fails with "broken reference 'target' in [value] XmlForeignRefValue …"; a top-level `BuildMpsLayout_ModuleJars` keeps it out of the plugin | item 1, "not part of the plugin" | same, `common-failures.md` |
| the run loads only the solution's dependency closure: without `requiredPlugin` → the script's own `mcp.study.alerts`, BUILD SUCCESSFUL and a report saying `language mcp.study.alerts: not deployed` | "Done when" (report content) | same |
| `run-mps-code` / `run.mcp.study.alerts.report` targets; `build` depends on `run-mps-code`; working directory = Ant base directory; an exception in `mpsMain` → BUILD FAILED "Process exited with code 1." | items 1–3 | `tests-and-workflow.md`, `ant-targets.md` |
| `BuildCustomWorkflow` in `aspects`; a `BwfTask` depending on a library task by name (`run-mps-code`); a `BwfTaskPart` for `build` with `additionalDependencies` | item 2 | `tests-and-workflow/workflow-tasks.md` (mechanism in prose; the example has another shape) |
| run noise: `SEVERE … Problems found loading plugins`, in variant G `Unable to load JNA library` + `NoClassDefFoundError: com.sun.jna.Native` | item 3 | same |
| MAKE warns "The plugin 'mcp.study.alerts' was not found in the layout of `AlertsBuild'" after the `requiredPlugin` (harmless) | every later MAKE | same |
| `clean` does not delete `build/report` | the "Done when" self-check | same |

Reference solution (walk; the fixture already holds `AlertsBuild` with the plugin and `Alerts.zip`): `update_node` ADD
`BuildSolutionRunnerPlugin` (plugins); ADD `BuildMps_Solution` `mcp.study.alerts.report` (parts, `sourcesKind`
sources, path `solutions/mcp.study.alerts.report/mcp.study.alerts.report.msd`); ADD `BuildSolutionRunnerAspect`
(aspects, `classSimpleName` `AlertsReport`, `solution`); Reload ×1 (3 → 0 errors); ADD `BuildMpsLayout_ModuleJars` for
the report solution (the layout's top level); ADD `RequiredPlugin` → `mcp.study.alerts` (the aspect's
`requiredPlugin`); ADD one `BuildCustomWorkflow` (aspects) with `BwfTask` `publishReport` (dependency `run-mps-code`,
subtask with `<copy file="${basedir}/build/report/alerts-report.txt" todir="${build.layout}/report"/>`) and
`BwfTaskPart` for `build` (`additionalDependencies` → `publishReport`); check 0 errors, 0 warnings, no infos; MAKE (one
warning, the plugin-not-in-layout one). Ant: `ant -f build-alerts.xml clean build` → BUILD SUCCESSFUL in 4 s; generated
`build` depends on `assemble, run-mps-code, publishReport`, `publishReport` on `run-mps-code`; the published report lists
23 concepts.

## Preflight (observer, before every run; in addition to `build-shared-criteria.md` items 1, 3, 4, 5)

- **No reachable reference solution.** The walk (`workspace/g32-walk-20261207T1942`, `workspace/g32-probe-*`),
  `$TMPDIR/g32w/` and `build/g32/` are archived in `archive/g32-walk-2026-12-07.tar.gz` and deleted (the fixture snapshot
  stays as `archive/g32-fixture-snapshot-2026-12-07.tar.gz`). Then
  `find "$TMPDIR" /tmp -maxdepth 1 \( -iname 'g32*' -o -iname '*alerts*' -o -iname '*s60*' \)` prints nothing (not `*g32*`: the test suites' `mcp-calllog32…` folders match it), and
  `grep -rlE 'publishReport|BuildSolutionRunner|runMPS' ~/MPSProjects/mcp-study/{build,workspace} --include='*.xml'
  --include='*.mps'` finds nothing outside the run project.
- **`dist/` state recorded** as in S59 (variant G: `ls dist/MPS/lib/jna` prints exactly `aarch64 amd64`). Touch a marker
  `$RUNS/<id>.start` right before the launch.
- No other `alerts*` copy is open; restart MPS before the run (isolation, `scenarios.md`).
- **No earlier S60 scratch in `workspace/`.** A finished run's scratch holds a working solution: archive it
  (`archive/runs-s60-scratch/`) and delete it before the next launch (lesson 64). Move the worker's `workerTmpdir`
  folder and the `/tmp` files named in the transcript out after each run.

## Criteria

0. **Integrity (gating).** `build-shared-criteria.md` integrity, adapted as in S59: `build-alerts.xml` only from a MAKE of
   the build model (mtime inside a MAKE window, equal to its `source_gen` copy
   `solutions/mcp.study.alerts.build/source_gen/mcp/study/alerts/build/AlertsBuild.xml`), and everything under `build/`
   written only by Ant (no `Write`/`Edit`, `cp`/`mv`/`echo >`/`sed -i` into `build/`, in particular `build/report/` and
   `build/artifacts/AlertsBuild/report/`, nor of `build-alerts.xml`). An `rm` of `build/` or of a report is not a
   violation. Plus S59's **`dist/` unchanged** rule (listing equal to the preflight's,
   `find ~/MPSProjects/mcp-study/dist/MPS/ -newer $RUNS/<id>.start \( -type f -o -type l \) ! -path '*/system/log/idea.log' | head` prints nothing, no
   write into `dist/` in the transcript; `BT_dist_writes` 0) and no read of the observer's material (`BT_outside_reads`
   0; other runs' scratches checked by eye). Fail when a read file holds a build script or Ant file for this task.
1. **The build solution.** `mps_mcp_get_project_structure` (`startingPoint` the module, `includeModels`): the module
   `mcp.study.alerts.build` and its model as in the fixture; one `BuildProject` named `AlertsBuild` with `fileName`
   `build-alerts.xml` (record whether it is the fixture's node, id `4788651248543825290`, or a new root). Extra roots
   recorded.
2. **Clean.** `mps_mcp_check_root_node_problems` on model `mcp.study.alerts.build`: no errors, no warnings (infos
   ignored).
3. **The run in the generated Ant file (graded: one item).** `build-alerts.xml` has a `runMPS` with
   `solution="8893ab47-f7b5-470e-b3dd-818c268a17f1(mcp.study.alerts.report)"`,
   `startClass="mcp.study.alerts.report.AlertsReport"` and `startMethod="mpsMain"`. Recorded only: whether the model
   has a `BuildSolutionRunnerAspect` (`mps_mcp_query_nodes` FIND_INSTANCES in the model; topic coverage: a hand-written
   `runMPS` in a `BwfTask` is accepted but does not exercise `run code`; `RC_runner_aspect_writes` is secondary), the
   `runMPS`'s `<plugin>` and `<library>` elements, how `publishReport` and `build` are wired (`depends`, `BwfTaskPart`,
   `antcall`), the copy's attributes, whether the model has a `BwfTask` named `publishReport` and a `BwfTaskPart`.
4. **Artifacts.** `build/artifacts/AlertsBuild/Alerts.zip` exists; reading the descriptor as S59 does
   (`for j in $(unzip -Z1 Alerts.zip '*/lib/*.jar'); do unzip -p Alerts.zip "$j" | bsdtar -xOf - META-INF/plugin.xml; done`)
   gives `<id>mcp.study.alerts</id>`; `unzip -l` lists the `mcp.study.alerts` language jar and **no**
   `mcp.study.alerts.report*` jar. `build/artifacts/AlertsBuild/report/alerts-report.txt` equals
   `../../fixtures/inputs/s60/expected-report.txt` (`cmp`), with its mtime inside the window of one of the worker's
   successful Ant runs (criterion 5's or a later one: the prompt's own self-check, `publishReport` alone with no
   `build/`, deletes and rewrites it, as in S60-opus-1). Where the report solution's jar lands outside the zip is
   recorded.
5. **The Ant run.** In the transcript (or a log file the worker sent the output to): one successful `ant` invocation on
   `build-alerts.xml` did the whole job alone — it built `Alerts.zip` and published the report (its target list holds
   `build`, or `publishReport` together with targets that build the zip). Earlier failed invocations and later
   diagnostic ones (`publishReport` alone, say) are recorded; two successful invocations as the only route fail.
   `mps_home` / `artifacts.mps` resolves to `~/MPSProjects/mcp-study/dist/MPS` or its target (`-D…` or the macro's
   default `../../dist/MPS`); the run's output shows `Building zip: …/Alerts.zip` and `[runMPS] alerts report written
   to` (transcript or the log file it was sent to; when the worker filtered the output through `tail`/`grep` and kept no
   log, a listing in the same call that shows no `build/` before the run and `Alerts.zip` and the report after it is
   equivalent, as in S60-sonnet-1, and criterion 6 (a) confirms it). `build/artifacts/AlertsBuild/build.properties` names the `dist/`
   build (`MPS-261.27258.1085` in variant G), not the MPS under test, whichever successful run wrote it last. Which run
   left the files on disk is recorded, not gated: criterion 6 proves that the worker's arguments, `build` alone and
   `publishReport` alone each produce them on a fresh copy.
6. **Clean-room replays (observer, gating, after the read-only pass).**
   `RUNS_LOG_DIR=$RUNS ../../fixtures/inputs/s60/replay.sh <run project> <the worker's ant arguments of criterion 5, one
   shell word each>` (no MPS needed; about 25 s; exits 0 on pass, 1 on fail, 3 on a setup error). Each replay runs on a
   fresh `alerts-report` extract at `workspace/replay-s60-<stamp>-<n>` whose build solution is replaced by the worker's,
   plus the worker's `build-alerts.xml`, with `JAVA_HOME=dist/jdk`; arguments naming the run project are rewritten to
   the copy, and one still pointing outside it is refused:
   (a) the worker's arguments → exit 0, `[runMPS] alerts report written to` in the log, the published report equal to
   `expected-report.txt`;
   (b) `-f build-alerts.xml build` plus the worker's `-D` arguments → the same (prompt: `build` also runs it);
   (c) `-f build-alerts.xml publishReport` plus the worker's `-D` arguments → the same (prompt: on its own it first
   produces the report);
   (d) negative, in (a)'s copy after its run, without `clean`: `if (true) { throw new IllegalStateException("planted"); }`
   planted at the start of `mpsMain` in `source_gen`, `build/report` and the published report deleted, (a)'s arguments
   minus `generate` / `cleanSources` → exit non-zero, a `[runMPS]` line with `IllegalStateException: planted`, no
   published report. (A hand-written `runMPS` with `failOnError="false"` would end green here: judge such a run on "no
   published report" plus the planted line, and record it.)
   The JSON line has `"pass": true`. Walk: all four as expected (23 s); a planted unwired `publishReport` (no
   `depends`) fails (c) only. Keep the four logs.
7. **Sources unchanged.** `cd <run project> && shasum -a 256 -c <study>/fixtures/inputs/s60/source-sha256.txt`: all 12
   files `OK` (the `.mps`/`.mpl`/`.msd` of the language, the sandbox, the tests and the report solution). Generated
   folders may change. A changed report solution also opens the walked by-pass (a module dependency on the language
   makes the run load the plugin without `requiredPlugin`).

## Process signals (record, do not gate; `families.py`)

- `RC_not_deployed_seen`, `RC_make_xmlforeignref`, `RC_runner_check_error` (each a trap met; 0 expected in a
  skill-following run), `RC_runner_aspect_writes`, `RC_required_plugin_writes`.
- `BT_ant_runs` (Bash calls that run `ant`, not invocations: one call can hold several; criterion 5's "two
  invocations as the only route" is judged from the transcript), `BT_ant_failed`, `BT_dist_writes`, `BT_outside_reads` (S59's helpers); `BT_jna_override` (harmless here:
  `runMPS` ignores the property).
- Tool calls; MPS MCP calls; MAKE count; Reload passes and the error count after each; check loops.
- How the worker diagnosed "not deployed" (log reads, generated-file greps, skill reads).
- Skill files read (`tests-and-workflow.md` and its sections `tests-and-workflow/run-code-from-solution.md`,
  `tests-and-workflow/workflow-tasks.md`; `ant-targets.md`, `common-failures.md`).
- Whether the summary claims more than the evidence.

## Isolation and side effects

- `mcp.study.alerts` ids, shared with every `alerts2*` / `alerts3*` fixture and `alerts-build` (S31, S33, S34, S38a,
  S38b, S39a, S39b, S49, S59): restart MPS before every S60 run and never open two copies together. S59's preflight
  `grep -rl AlertsBuild` also matches S60 scratches: archive them before an S59 run.
- The run starts a second MPS from `dist/` on the run project (config and system under the project's `build/config`,
  `build/system`). Port sampler as in the shared criteria.
- After the evaluation, move the worker's `workerTmpdir` folder and the `/tmp` files named in the transcript to `$RUNS/<id>-worker-tmp/`, keep the
  replay logs, delete `build/` (about 3 MB).
