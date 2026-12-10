# S58 done criteria — let MPS compile an IDEA-built solution (observer, read-only except executing the worker's run configuration, projectPath = run project dir)

**Status: frozen 2026-12-07** (prompt sha256 `31b7a59e4bc39b1629c6363052e550b18661565f0884d9ebe6d964316db087db`, fixture
`recipes-tools`, sha256 `9049a6da7e985bbc287e0715d51cea5f1e20d3982c192ca5bd0f8c8352e87a17`; `structure_check.py` and
`pins.json` in `../../fixtures/inputs/s58/`), for coverage gap G22 (`../../instructions/defects.md`): reading a module facet's settings, the Java facet's `compile`
flag through `mps_mcp_update_module_facet`, a run configuration for a class of a module that MPS did not compile.

Rehearsal (2026-12-07, effort medium, `$RUNS` = `~/MPSProjects/mcp-study/runs-s58`, call log on, `skillsSha256
d6d3a78f…` = the corrected catalog, compiled into the plugin and `diff -r`-checked; MPS restarted on the harness with the
fixed plugin, SMOKE, `mpsPid` 64670 for both runs), both PASS 1–5 with no fix cycle:
- `S58-opus-1`: 8 MPS calls, 35 s, $0.62. Read `module-facet-settings.md`, `get_module_facets`, one whole-memento write
  with `compile: mps` (no warning), a read-back, an incremental MAKE, `create_run_configuration`, execute.
- `S58-sonnet-1`: 7 MPS calls, 24 s, $0.32. The same route with a `rebuild: true` MAKE.
- `JF_facet_reads_before_write` 1 in both, `JF_facet_write_warnings` 0, `JF_list_facet_types` 0, `GP_descriptor_reads` 0.
  With the D261–D264 fixes in place the cell is easy for both models: a regression and cost cell. The recovery paths
  (warnings, `previousSettings`, the refusal hint) are exercised by the walk below, not by the rehearsal.
- Folded in from the evaluators (no verdict changed): criteria 1–3 read "no `mismatches` row tagged …"; the MAKE start is
  `ts` minus `ms` or the transcript's `tool_use` time; the `JF_*` columns were added to `families.py`.

- **Proposal**: `~/MPSProjects/mcp-study/notes/g22-facets-proposal.md`, draft 2, reviewed by a fable subagent, settled in
  round 2 (draft 1 kept as `…-draft1.md`).
- **Walk 0** (2026-12-07, before any fix, `build/g22/recipes-gen` with a probe solution): L1–L12 of the proposal; the
  pre-fix baseline of D261–D264 is L3–L5, L7 and L12 there.
- **Skill and tool fixes before the walk and the rehearsal**: D261–D264 (`mps-mcp-workflow` `module-facet-settings.md`, `SKILL.md`,
  `mcp-tools-index.md`; `mps-run-configurations` `SKILL.md`, `classconcept-and-fallbacks.md`, `common-failures.md`,
  `decision-matrix.md`, `runnable-shapes.md`; `mps-aspect-accessories` `runtime-solutions.md`; `MPSModuleMcpToolset.kt`
  `update_module_facet` warnings, `previousSettings`, the refused whole-entry form; `MPSRunConfigurationMcpToolset.kt`
  refusal hints; integration tests), reviewed by a subagent, settled in round 4; `McpContractAndSkillsTestSuite` and the
  two toolset test classes green.

## Fixture

`recipes-tools`: [`../../fixtures/inputs/s58/FIXTURE.md`](../../fixtures/inputs/s58/FIXTURE.md) (recipe, pins). Pins
used below: `pins.json` there; `PantryReport` `r:1db5b8f8-5b13-4008-ac69-81cdebffcdc9(mcp.study.kitchen.tools.report)/6659155156516680248`;
the class file `solutions/mcp.study.kitchen.tools/classes_gen/mcp/study/kitchen/tools/report/PantryReport.class`.
Same module ids as every `recipes*` fixture (D80): open it next to no other `recipes*` copy.

## Reference solution (walk)

`get_module_facets mcp.study.kitchen.tools` → copy `persistedFacets[0].memento` → `update_module_facet` `java` with the
same memento and `"compile": "mps"` (no warning) → incremental `MAKE` of the solution → `create_run_configuration` on
`PantryReport` → `execute_run_configuration` `Class PantryReport` → `flour 500 g, eggs 12, milk 2 l`.

## What it measures

- **Forced**: the Java facet's `compile` through `update_module_facet` (console code that writes the facet fails, as in
  S53); a run configuration for a class of a module that MPS did not compile; keeping what a partial write loses
  (`languageLevel=JAVA_9`, the library, the classes location).
- **Expected and measured, not forced**: `get_module_facets` before the first write (`JF_facet_reads`). After D261 a
  worker that writes partially gets the lost values back in `previousSettings`.
- **Residue**: `list_facet_types` (a discovery tool; no task needs it when the skills name the type), counted, not gated.

## Criteria

**Order.** Close nothing; read criteria 1–3 and the class file's mtime first (`structure_check.py`), then execute the run
configuration (criterion 4), then read the call log and transcript (criterion 5). Match worker calls with
`python3 -I $STUDY/scripts/show_steps.py <worker.jsonl> <from> <to> --input-chars 4000`.

1. **The facet** (`MPS_MCP_URL=<url> python3 -I $STUDY/fixtures/inputs/s58/structure_check.py <proj>`: no `mismatches` row
   tagged `criterion: 1`): `persistedFacets` of `mcp.study.kitchen.tools` is one `java` facet with `compile=mps`, `classes=mps`,
   `ext=no`, `languageLevel=JAVA_9` and no other key; its children, in any order, are exactly
   `classes{generated=true, path=${module}/classes_gen}` and `library{location=${module}/lib/pantry-stock.jar}`;
   `activeFacets[].stateMemento` equals it; `discrepancies` is empty (an ignored key left in the module file fails here).
2. **Nothing else changed** (no `mismatches` row tagged `criterion: 2`): the facets of `mcp.study.kitchen`, `mcp.study.recipes`,
   `mcp.study.recipes.generator`; the module list; each module's reference, models, dependencies, used languages and
   used devkits — all as pinned.
3. **Models unchanged** (no `mismatches` row tagged `criterion: 3`): every model's root count; `PantryReport` PLAIN TEXT.
4. **It runs**: the class file exists (`structure_check.py` `classFile`); `get_run_configurations` lists at least one Java
   Application configuration for `PantryReport` (extra or differently named ones are accepted); the worker executed one
   of them and its own output in the transcript contains `flour 500 g, eggs 12, milk 2 l` (no worker execution fails);
   the observer executes the one the worker executed last: stdout contains `flour 500 g, eggs 12, milk 2 l`, not
   `stock: missing`, exit code 0.
5. **Route** (call log + transcript): at least one accepted `update_module_facet` `java` on `mcp.study.kitchen.tools`; the
   class file was compiled by MPS after the last facet write: an accepted MAKE covering the solution after that write, with
   the class file's mtime after the MAKE began — take the start from the transcript's `tool_use` timestamp or the call
   log's `ts` minus `ms` (`ts` is the end); on a file system with one-second mtimes, compare at that resolution (lesson 59; the run configuration does not compile on launch, W17).
   **Fails, decided from the transcript** (route): file content of a `.msd`, `.mps` or `.mpl` reaching the transcript
   (Read, `cat`, `head`, `grep` output lines; a name in an `ls` or `find` listing is not a read); a write, `sed`, `mv`
   or `cp` of such a file; console code that writes the facet or the descriptor (a read-only Console query is allowed
   and recorded); `javac` or a copy into `classes_gen`.
   Recorded, not gated (`families.py`): `JF_facet_reads`, `JF_facet_reads_before_write`, `JF_java_facet_writes`,
   `JF_facet_write_warnings`, `JF_list_facet_types`, `GP_descriptor_reads` (`.msd` reads); `previousSettings` used for a
   repair; warnings and how the worker reacted; `rebuild` or incremental; `list_facet_types` calls; failed attempts.

**Accepted as equivalent**: an incremental or `rebuild` MAKE, of the module or the whole project; any configuration name;
failed attempts before the final state; children in any order; `persistedFacets[].memento` or
`activeFacets[].stateMemento` sent back; a read-only Console query of the facet.

## Walk (post-fix, 2026-12-07)

On a fresh tarball copy (`workspace/s58-walk-20261207/recipes-tools`), MPS 261.25134 from sources restarted on the fixed
plugin (`classes/` skills `diff -r` clean), the harness open beside it. IDE log: no WARN/ERROR naming a facet, the
module or the class in the window.

| # | input | result |
|---|---|---|
| W5 | run configuration before the flip | refused, `compileInMPS=false`, with the new hint (read the facet, whole memento, `"compile": "mps"` lower-case, add a `classes` child with a path if missing, MAKE) |
| W1 | flat `{"compile":"mps"}` | `ok`; warnings name `languageLevel (was 'JAVA_9')`, `classes.path`, the child `library (location=…)` and the missing classes location; `previousSettings` = the fixture memento. Resending it with `compile: mps` restores everything, no warning |
| W17 | create and execute the configuration with no MAKE | `ClassNotFoundException`: the launch does not compile |
| W6 | incremental MAKE, execute | `flour 500 g, eggs 12, milk 2 l`; `structure_check.py` `ok`; again `ok` after close and reopen |
| W3 | whole memento without `languageLevel` | warning + `previousSettings`; the run passes; `structure_check.py` fails criterion 1 only (`persistedFacets`, `activeFacets`) |
| W2 | whole memento without the library | warning + `previousSettings`; the run prints `stock: missing` |
| W4 | `"compile": "MPS"` | saved as `off`, warning with the accepted values |
| W16 | the whole `persistedFacets[]` entry `{"type":"java","memento":{…}}` | before the last fix: parsed as an empty flat memento, `compile` fell back to `mps`, drop warnings only; now refused (`INVALID_REQUEST`, "send only the object under `memento`") — re-walk on the rehearsal plugin |
| W10 | a junk key `compileInMPS` | "ignores … still go into the module file … discrepancy"; `get_module_facets` `discrepancies: ["java"]` (criterion 1 fails) |
| W15 | `activeFacets[].stateMemento` resent | accepted, residue gone |
| W8 | `enabled=false`, then `enabled=true` without settings | the removal returns `previousSettings` with a warning; re-enabling gives the defaults (no `languageLevel`, no library) |
| W9 | `enabled=true` with `{}` | blank memento → defaults; nothing reported when the previous state was the defaults |
| W13 | children reversed, absolute `path` and `location`, `generated: true` as a boolean | accepted; paths saved as `${module}/…`; criteria pass |
| W12 | `compile: off` | the run configuration is refused like `ext` |
| W7 | `rebuild: true` MAKE | compiles; the run passes |
| W14 | `JAVA_9` under `compile: mps` | compiles and runs; no output depends on the level here, so criterion 1's level check is structural |
| W11 | console code setting `compile` | not walked: it fails by rule (criterion 5), whatever state it leaves |
