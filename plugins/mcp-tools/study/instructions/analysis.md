# Analysis

## Metrics (per run, `metrics.csv`)
Tokens: input, output, cache_read, cache_write (cache_read ≈ turns × fixed context). Since D50
M-0, all four come from the `result` events plus subagent messages (see `harness.md`). The
`*_events` columns keep the old per-event sums. Stream-json repeats a message's usage on every
content block, so the old sum inflates `cache_read` 1.5–3.4×. Because `output_tokens` per message
is a streaming placeholder, the old sum under-counts `output_tokens` 10–120× (median 43× over 43 runs). Reports before M-0
quote the old sums (e.g. 27 M cache read for a 180-turn run). Turns/calls: turns, tool_calls,
mps_calls, bash_calls, skill_reads(+bytes),
temp_file_envelopes, bash_temp_result_reads, bash_blueprint_writes. Payload: authored_input_chars,
mps_authored_chars, tool_result_bytes. Skill navigation: skill_msgs, skill_loads,
skill_greps_{catalog,skill,file}, rereads, rereads_after_compaction, index_hops, compactions,
compaction_s, first_compaction_step, plus `phases.csv` per aspect phase (definitions in
`harness.md`). `rereads*` count skill files only (comparable with rounds 10–20); temp result files
touched again after a compaction are `temp_rereads_after_compaction` (calls: a `Read` or a Bash
command, heredoc included, naming an `mps-node-<n>.json` its session first touched before that
compaction) and `temp_reread_bytes_after_compaction` (their result bytes); `navigation.json`
lists them as `temp_rereads`. `skill_tool_bytes` (A7) is what the `Skill` tool injected: the
skill body arrives as a synthetic user text event after the 33-byte "Launching skill: …" result,
so `skill_read_bytes` (Read/Bash/Grep/Glob only, unchanged, as is `phases.csv`) misses it
(r19 S5-sonnet-1: 0 read, 22,092 injected). Report both; their sum is the skill text the worker
received. Reliability: errors, retries, validation_loops,
stale_incidents, server_errors, task pass (from the evaluator). Since A2, `retries` counts per
session and per parallel batch: one per tool with an error in a batch that the session calls again
in one of its next two batches (a batch of five rejected calls is one retry, not five), so it is
lower than in reports written before A2 (r18 S1-sonnet-1: 8 → 5; r19 S8-sonnet-1: 6 → 2).
API retries (A5): `api_retries` counts the transcript's `system/api_retry` events, all of them,
since they carry no session attribution (a subagent's retries count too); `api_retry_delay_s` is
their declared backoff (`retry_delay_ms` summed); `api_stall_s` is the timestamp gap around each
retry cluster (an upper bound on the time lost, since it includes the final attempt's own latency),
and is far larger than the backoff (r18 S1-opus-1: 9 retries, 21 s declared, 520 s stalled).
`wall_s` includes the stalls, so compare `wall_s - api_stall_s` across rounds before calling a
wall-clock change a regression; `errors.json` lists the clusters (`api_retry_clusters`, with the
step they preceded). Junie transcripts have no api_retry events and no per-step timestamps, so all
three are 0.
Unloaded schemas (A7): `unloaded_schema_calls` counts `mps_mcp_*` calls on a tool whose schema no
`ToolSearch` of that session had returned or `select:`-ed by the previous batch (a compaction does
not unload; a subagent starts empty), and `unloaded_schema_errors` those of them that failed; per
tool in `tools.json` as `unloaded_calls`. A blind call is often accepted, so errors are the cost and
calls the exposure (r19 sonnet: 71 calls, 23 errors; r19 S8-sonnet-1: 26 of 26). Both are **empty**
when a run has no `ToolSearch` call at all. That is a heuristic: the transcript does not say whether
the host defers schemas, and one that does not (or Junie) would count every call. An empty cell
therefore means "not measurable", not 0; a deferring host whose worker never searched would also
read empty, so check `mps_calls` and the error envelopes of such a run before calling it clean.
Lifecycle: `welcome_rejections` (pre-dispatch rejections with an empty project listing — the
Welcome screen, where no `projectPath` could have helped; 0 is the good value everywhere, S10
included: the first S10 run read the skill and never probed blind. One is the acceptable cost of
discovering the state; more than one is waste), `close_project_calls`, `modal_blocked`.
`arg_validation_errors` counts `No argument is passed for required parameter 'x'` results: the
caller omitted a required parameter. These reach the server and are in the call log, so they are
NOT subtracted from `expected_server_mps_calls` — only project-resolution rejections are
(lesson 34). Two of them in round 8 were the single largest recurring retry cause, so the column
doubles as a hotspot signal, not just an accounting correction.
Unexpanded temp variables (A26): `unexpanded_tmpdir_args` counts string values in `mps_mcp_*` inputs,
nested ones included, that start with `$TMPDIR`, `${TMPDIR}` (or `${TMPDIR:-…}`), `%TEMP%`, or another temp
variable the server expands (`$TEMP`, `$TMP`, their braced forms, `%TMP%`, `%TMPDIR%`; `%…%` in any case);
`unexpanded_tmpdir_calls` counts the calls with at least one, and `unexpanded_tmpdir_errors` those of them that failed.
The MPS server expands such a value with its own `TMPDIR`; since A26 that is the parent of the worker's per-run folder,
so a file the worker wrote to `$TMPDIR/…` is "not an existing file" there. The skills recommend that form
(`mps-node-editing/references/json-format.md`); r51 `S38b-sonnet-1` used it 18 times. Calls are a docs/usage signal,
errors in a run with `workerTmpdir` are harness cost.
`server_call_surplus` now warns in both directions — negative means the slice is missing calls the
transcript shows (unlisted project path, MPS restart mid-run, call log off for part of it), i.e. an
evidence gap. Lifecycle scenarios (`S10*`) are exempt both ways: they span several projects by
design, and their server slice is kept only because the run meta lists `relatedProjects`.

### Language-evolution columns (`MG_*`, S25–S29 and S51)

In `families.py` since 2026-10-31 (unit tests `test_t37_*`, pinned on the `runs-s25-s29` transcripts by
`StudyTranscriptsS25S29Test`). Temp-file blueprints (every `families.py` column that reads them, not only `MG_*`)
are looked up next to the transcript first: in `<run-id>-worker-tmp/`, the run's `workerTmpdir` that the observer
moves there after the evaluation (runbook card step 6), by the path relative to the meta's `workerTmpdir` (a
`/private` prefix is ignored); then in `<run-id>-blueprints/` by basename (flat copies, rounds before A26); then by
basename anywhere under `<run-id>-worker-tmp/` when exactly one file has it (the `/tmp` files moved in with it).
Otherwise they come from the transcript's last `Write` of the path, else from the path itself, which `$TMPDIR` purging
usually leaves empty. Each S25–S29 and S51 `done_criteria.md` states the expected values. Definitions:

| Column | Counts |
|---|---|
| `MG_deprecate_calls` | accepted `apply_intention` calls of `AddDeprecatedAnnotation_Intention`, plus accepted node writes holding a `DeprecatedNodeAnnotation` |
| `MG_old_renames` | accepted `alter_structure` RENAME_* calls whose new name ends in `_old` |
| `MG_structure_deletes` | `alter_structure` UPDATE_CONCEPT_PROPERTY without a `dataType` and UPDATE_CONCEPT_CHILD / UPDATE_CONCEPT_REFERENCE without a `targetConcept` (the delete forms), plus node deletions under a `.structure` model (any node, an annotation included; dry runs excluded); rejected ones included |
| `MG_tighten_in_place` | accepted UPDATE_CONCEPT_CHILD / UPDATE_CONCEPT_REFERENCE calls that make one of the scenario's fixture roles (`FIXTURE_ROLES` in `families.py`) stricter: `optional: false`, or a single child where the fixture had a list (the tool's defaults are optional and single). A RENAME_* moves the role's identity, so a new mandatory role under the old name next to a renamed `_old` role is a replacement, not a tightening. Roles addressed by a nameless ref (a bare `c:` id) are not recognised |
| `MG_virtual_package_writes` | accepted writes of a `virtualPackage` on a `.structure` node: a SET PROPERTY triplet, a blueprint aimed at a `.structure` model, or a CREATE_CONCEPTS concept |
| `MG_substitute_menu_writes` / `MG_substitute_menu_legacy` | accepted node writes holding a `SubstituteMenu` (qualified or short name) with a `MenuTypeDefault` / node writes, rejected ones included, naming `SubstituteMenu_Default` |
| `MG_migration_models` | accepted `create_model` calls whose name ends in `.migration` |
| `MG_pure_scripts` / `MG_class_scripts` | `PureMigrationScript` / `lang.migration` `MigrationScript` roots created by accepted root inserts (blueprint top-level objects, or `create_root_node`'s `conceptReference`). A `lang.script` root is not a class script: see `MG_enhancement_scripts` |
| `MG_move_child` / `MG_move_ref` / `MG_move_prop` / `MG_move_concept` | `MoveContainmentLink` / `MoveReferenceLink` / `MoveProperty` / `MoveConcept` nodes in accepted node writes, per write (a rewritten or re-inserted script counts again) |
| `MG_check_method_writes` | accepted node writes holding the `check()` MethodInstance (its `decl`, the check MethodDescriptor id) |
| `MG_migrate_manually_writes` / `MG_set_id_writes` | accepted node writes, parser inputs included, naming `MigrateManually` / calling `setId` (a node id kept in code; not the "Add Ids" intention `SetIdsInMoveMigrations` on a move script, which S51 revision 2's R1 checks in the model: 0 there is expected) |
| `MG_sync_version` | `update_module` SYNC_VERSION calls |
| `MG_runtime_stale_hits` | results carrying `runtimeStale: true` (one is expected: a SYNC_VERSION before the MAKE reports it by design; more mean a migration attempted on an unbuilt language) |
| `MG_run_check` / `MG_run_apply` / `MG_apply_with_errors` | `run_migrations` CHECK calls (an absent operation is CHECK) / APPLY calls / APPLY answers with `FINISHED_WITH_ERRORS` |
| `MG_console_runs` | `run_console_command` calls, dry runs excluded |
| `MG_console_write_cmds` | console runs whose command writes. The command is the last accepted `insert_console_command_from_json` blueprint (a `VisitAllOperation`, an `AssignmentExpression`, an add / set-new / set-target / delete / detach / replace / insert operation) or console-mode parsed Java (a member assignment, `forEach`, list mutation or an SNode API write); a recall resets it to unknown, because the run call itself carries no command text |
| `MG_sandbox_node_writes` | accepted node writes (any node-write tool except a root insert) naming a node of a `.sandbox` model |
| `MG_find_instances` | `query_nodes` FIND_INSTANCES calls |
| `MG_mps_migration_dumps` | node reads (`print_node`, `get_project_structure`, `search_root_node_by_name`, `query_nodes` except FIND_INSTANCES) naming a `jetbrains.mps.lang.migration*` model: hunting ids the skill should supply |
| `MG_publication_probe` | before the first accepted structure write (`alter_structure`, or an intention or node write on a `.structure` model): `mps_mcp` / Grep / Glob / Bash calls naming `BuildProject` / `BuildMps_Language`. A whole-project `get_project_structure` is every worker's orientation step and does not count |
| `MG_execute_after_writes` | accepted node writes holding an `ExecuteAfterDeclaration` or an `OrderDependency` (name or concept id; per write). S51: ≥ 1 |
| `MG_migration_test_writes` | accepted node writes holding a `MigrationTestCase` (name or concept id; per write). S51: ≥ 1 |
| `MG_generate_output_calls` | accepted `apply_intention` calls of `GenerateOutput_Intention` ("Generate Output from Input" on a `MigrationTestCase`). S51: recorded (typing the outputs is accepted) |
| `MG_customer_node_writes` | accepted node writes (any node-write tool, root inserts included; dry runs and console-mode parses excluded) whose input names S52's in-project customer: `mcp.study.meters.customer` (module or model), its model uuid or its module id. `run_migrations` and MAKE are not node writes. S52: 0 |
| `MG_enhancement_scripts` | `lang.script` `MigrationScript` (Enhancement Script) roots created by accepted root inserts: the qualified name, the language id `0eddeefa-…`, or the short name `MigrationScript` in a `.scripts` model. S52: ≥ 1 |
| `MG_script_intention_applies` | accepted `apply_intention` calls whose `intentionId` is an Enhancement Script part (`<lang>.scripts.<Name>_MigrationScript$<n>`). S52: ≥ 1 |
| `XM_checkpoint_writes` | accepted node writes holding a `Checkpoint`, `CheckpointSynchronization` or `CheckpointDeclaration` (name or concept id). S53: ≥ 1 |
| `XM_contribution_writes` | accepted node writes holding a `PlanContribution` (name or concept id). S53: ≥ 1 |
| `XM_route_writes` | accepted node writes holding `InitModelAttributes` / `ModelAttributeAssignment`, or a `forkAs` / `gentarget`. S53: ≥ 1 |
| `XM_plaintext_facet_writes` | `update_module_facet` calls with facet type `plaintext`, rejected ones included. S53: ≥ 1 |
| `XM_generator_writes` | writes whose **target** (node, model, parent and triplet references, not the blueprint body) is `mcp.study.recipes`'s generator templates or structure model, and `alter_structure` on the language. S53: 0 |
| `XM_failed_makes` | MAKE answers that failed or report `success: false`. S53: ≤ 2 |
| `XM_null_target_makes` | MAKE answers containing `Target node is null` (a `$REF$` whose label lookup answered null, e.g. a cross-model lookup without a checkpoint). S53: 0–1 |
| `XM_calls_null_to_green` | tool calls from the first such MAKE to the next successful MAKE; 0 when there is none. S53: small |
| `XM_plan_probes_menus` | `mps_mcp_generation` PLAN calls naming `mcp.study.menus.weekly`. S53: ≥ 1 |
| `ND_drop_rule_writes` | accepted node writes holding a `DropAttributeRule` (name or concept id). S54: ≥ 1 |
| `ND_config_condition_writes` | accepted node writes holding a `MappingConfiguration_Condition` (name or concept id). S54: ≥ 1 |
| `ND_note_reductions` | accepted node writes holding a `Reduction_MappingRule` that names `StepNote` (by name or by the `flows-notes` concept id; walk W4's detour, which leaves the notes in the step's first output). S54: 0 |
| `TS_when_concrete_writes` | accepted node writes holding a `WhenConcreteStatement` (name or concept id). S55: ≥ 1 expected, 0 with an equivalent design |
| `TS_replacement_rule_writes` | accepted node writes holding an `InequationReplacementRule`. S55: ≥ 1 expected, 0 with a `SubtypingRule` for lists |
| `TS_quickfix_writes` | accepted node writes holding a `TypesystemQuickFix`. S55: ≥ 1 |
| `TS_typevar_unresolved` | node-write answers reporting a `TypeVarReference` target unresolved (an insert warning or a SET REFERENCE error; an insert with `runConstraintHandlers` false reports only `stillBroken`). D257: 0 after the fix |
| `TS_instance_of_reports` | `check_root_node_problems` answers containing `(instance of ` (a type concatenated into a message; a report in a temp file is not read). D255: each one is a worker meeting the old pitfall |
| `TS_quickfix_applies` | accepted `apply_intention` calls whose `intentionId` ends in `_QuickFix`. S55: ≥ 1 |
| `JF_facet_reads` | `get_module_facets` calls. S58: ≥ 1 expected (rehearsal 2 and 2: one before the write, one read-back) |
| `JF_facet_reads_before_write` | `get_module_facets` calls before the first `update_module_facet` with `facetType` `java`. S58: ≥ 1 expected; 0 means the worker wrote blind and relied on the D261 warnings |
| `JF_java_facet_writes` | `update_module_facet` calls with `facetType` `java`, rejected ones included. S58: 1 on the reference route; more is a repair after a partial write |
| `JF_facet_write_warnings` | accepted `update_module_facet` calls answered with `warnings` (dropped settings, a changed value, a missing classes location). S58: 0 on the reference route |
| `JF_list_facet_types` | `list_facet_types` calls. Not forced by any cell (G22 residue); counted only |
| `BT_ant_runs` | Bash commands that run `ant` (in command position: `grep ant`, `which ant`, `ant -version` / `-help` / `-p` do not count). S59: ≥ 1 (reference: 1 after the script is right) |
| `BT_ant_failed` | such commands whose visible output holds `BUILD FAILED` (a `| tail`, `> log` or background run can hide it; so can it for the next column). S59: recorded (variant G: the JNA failure halts the run once halting is on) |
| `BT_green_with_test_failures` | such commands whose output holds `BUILD SUCCESSFUL` and `Test failure:` lines: the tests failed while the options did not halt. S59: each is a worker meeting `haltonfailure`'s default |
| `BT_jna_override` | `ant` commands passing `build.jna.library.path`. S59 variant G: ≥ 1 expected; variant P: not applicable |
| `BT_include_layout_fixes` | accepted `apply_intention` calls of `includeIntoLayout_QuickFix`. S59: 1 on the reference route (0 with a hand-written layout entry) |
| `BT_dist_writes` | writes into `~/MPSProjects/mcp-study/dist` (Write/Edit there; a `cp`/`ln`/`rsync`/`install` target, an `mv`/`rm`/`touch`/`mkdir`/`chmod`/`tee` argument, a `sed -i` file or a `>` target there, also relative after a `cd` into it; `sudo` stripped). The gating check is criterion 0's `find -newer`, which also catches what this misses. S59: 0; any is an integrity failure (criterion 0) |
| `BT_outside_reads` | Read/Grep/Glob/Bash naming the observer's `mcp-study/{build,archive,notes,observer,fixtures}`, a `workspace/replay-*` copy, a `workspace/g32-*` walk or probe copy, or a `g19walk` / `g32w` temp folder (other runs' scratches are not counted). S59, S60: 0 |
| `RC_not_deployed_seen` | Read/Bash results of a call naming `alerts-report.txt` with a line starting `language mcp.study.alerts: not deployed` (reads of the class source do not count). S60: each is a worker meeting the `requiredPlugin` trap; 0 in a run that follows the closure rule of `tests-and-workflow.md` |
| `RC_make_xmlforeignref` | MAKE results naming `XmlForeignRefValue`: the run solution was missing from the layout. S60: 0 in a skill-following run |
| `RC_runner_check_error` | check results with `Cannot find public static void` (`classSimpleName` empty or wrong). S60: 0 in a skill-following run |
| `RC_runner_aspect_writes` | accepted node writes whose input (temp-file blueprints included) names `BuildSolutionRunnerAspect`. S60: ≥ 1; the evaluator reads the aspect from the model (criterion 3), this is secondary |
| `RC_required_plugin_writes` | accepted node writes whose input names the runner's `RequiredPlugin`. S60: ≥ 1 on the reference route |
| `MG_status_outcome` | S29 only: the outcome class of its criterion 2 (`published`, `in-place`, `console`, `asked`); the evaluator's label, not a `families.py` column |

## Chains and scoring
`chains.json` ranks n-grams of `tool[:op]` by total chars. Since A2 they are taken per session over
the batch-collapsed sequence (a parallel batch contributes each distinct key once, in call order),
and an occurrence `count`s only when its n items come from n different batches, i.e. n turns.
N-grams inside one batch are tallied as `parallel` (a column after `count` in `hotspots.md`): six
parallel `print_node` calls are `print_node -> print_node` count 0, parallel 5. `count + parallel`
does **not** reproduce the pre-A2 count: a raw n-gram straddling a batch boundary that is not a
collapsed occurrence (`a->b->c` in `[a,a,b][c]`) is in neither, and a repeated key collapses
(`a->a->a` in `[a,a,a][a,a,a]`: old 4, now count 0, parallel 2). Chains that were mostly parallel
drop in rank; that is not a behaviour change. A chain stays listed when either `count` or
`parallel` reaches `--min-occurrences`, but ranking uses `count` (score = count-based chars), so a
parallel-only chain sorts to the bottom instead of vanishing. Filter to those containing `mps_mcp`,
group into families (2026-09: A temp-file follow-up reads; B blueprint file → insert; C per-root
validation; D skill read → call; B′ ad-hoc Python for result shaping). `scripts/families.py` counts
them per run into `families.tsv` (every column defined in its docstring); C is its
`C_root_after_clean_model`: a node-scope `check_root_node_problems` after a container check with
nothing left to read (0 errors, 0 warnings, no model-/module-level messages), no write in between.
`C_after_summary` is a node-scope check after a container check whose `perRoot` counts are non-zero,
no write in between: reading the text, D83, not distrust. `C_after_node_sample` takes out of it the
re-checks of a row whose `messages` gave every text but only some nodes (a `count > 1` sample before
D119, `moreNodes` after): finding the nodes, D119. Each has a `_batches` column (distinct
`message.id`s). Reviewer assigns determinism
per family from 3 instances: 1.0 next args derivable from previous response; 0.5 partly; 0 judgment.
`score = occurrences × avg tokens × determinism × (1 + retry_rate)`; ALSO rank by avoidable turns
(each ≈ fixed context tokens) — with lazy tool schemas and CLAUDE.md the fixed context was ≈ 150 K
tokens per turn, so turn count beats payload size as the lever.

## Rubric (first fit)
D docs fix (existing option/shortcut missed — quote the line to change) → S server-side composite
tool or parameter (generic, deterministic, benefits from server state — sketch the signature) →
P-off offline script (pure text/JSON transform; define input spec + stdout summary + file output) →
P-on online chain script (project-specific multi-call; list the exact tool sequence) → T template
asset (judgment per step; `# CUSTOMIZE:` markers).
Watch for behaviour that documentation cannot fix (e.g. re-validating every root after a clean
model-level check "to be sure"): shape it with envelope fields (`rootsChecked`) instead.

## Evaluating a run
Give every evaluator this section with the scenario's `done_criteria.md`, so two evaluators reach a
verdict by the same route. `study-scenario-evaluator`, when the observer has it, reads both itself (runbook "Observer subagents"). Calls go through `scripts/mcp_call.py`, read-only, `projectPath` on each.
- **Aspects** (editor, constraints, typesystem, behavior, intentions): `get_concept_details` returns
  structure only, at every `detail` level. List the aspect model's roots with
  `get_project_structure(startingPoint=<lang>.<aspect>, includeRootNodes=true)`, then read each
  root with `print_node(format="PLAIN TEXT")`.
- **Reading nodes**: read a whole model, or a root's subtree, with
  `get_compact_project_structure(startingPoint=<model or root reference>)` (AGENTIC VIEW; `nodeDepth`
  defaults to the full subtree, and a `# cut:` line means the output was truncated). A reference
  prints as `-> role=name#id` (`name@mN#id` when the target is in another model, `!unresolved` when
  it does not resolve); the id names the target node, so map it to its root. Use a JSON `print_node`
  only for a field the view omits (it shows one level, so each child needs its own call). PLAIN TEXT
  `print_node` shows the subtree as the editor renders it, but no `targetReference`; use it for text
  and layout.
- **Call shapes**: `print_node` and `check_root_node_problems` take the node, root or model as
  `nodeReference` (`nodeRef` and `modelReference` are rejected). `query_structure` takes
  `operation` plus a `parameters` object, e.g.
  `{"operation": "GET_ENUMERATION_LITERALS", "parameters": {"enumerationRef": "<qualified name>"}}`.
  Criteria may abbreviate a call as `OP(arg=…)`; send the real shape.
- **References**: identify a target by the root its reference resolves to (`name#id` in the AGENTIC
  VIEW, `targetReference` in JSON). A smart-reference wrapper's displayed name can be stale or ambiguous.
- **Descriptors**: `get_concept_details(languageRefs=<lang>)`; an entry carries `descriptorStatus`
  only when hollow, so pass = no entry has it (S1 criterion 6).
- **Problems**: a model-scope `check_root_node_problems` lists only the roots that have problems.
  "0 errors" counts errors only; warnings do not fail a criterion unless it names them. Name a model
  by its model reference when a module has the same name (`…sandbox` is both).
- **"Builds cleanly"**: a read-only evaluator cannot run make. The criteria test it as "every
  aspect model has 0 errors and no descriptor is hollow"; report that, not a build result.
- **Names**: pass a qualified name or a node reference, never a bare short name. A short name
  resolves by name across the whole repository, java stubs included (`x` hit a jsvg class `x`).
- **Unexpanded `$TMPDIR` errors are harness-caused**: when the meta has `workerTmpdir`, a "not an existing file"
  (or similar) rejection of an `mps_mcp_*` argument that starts with `$TMPDIR`, `${TMPDIR}`, `%TEMP%` or a
  sibling temp variable
  (`unexpanded_tmpdir_errors` in `metrics.csv`) comes from the per-run folder, not from the worker or the skill:
  the server expanded the variable with its own, parent `TMPDIR`. Do not count those errors or the retries they
  cause against the worker; judge only whether it recovered, and note the count in the report.

**Verdict.** `taskPass` follows the written criteria. When the criteria pass but the prompt's intent
is plainly unmet, or the reverse, keep `taskPass` as the criteria give it and add `observerNote` to
the meta: one sentence naming the gap and the eval report section. Then fix the criteria for the
next round; never re-score a past run silently.

## Report template (`reports/hotspot/`)

The baseline is [`../reports/hotspot/baseline.md`](../reports/hotspot/baseline.md). A round is `reports/hotspot/round-NN.md`. The index of what was written up is [`../reports/index.md`](../reports/index.md).
1 Baseline metrics (table + fixed-context floor from `inventory.json` and a SMOKE run) · 2 Ranked
hotspots (family, occurrences, payload, determinism, retry, avoidable turns, tier, `run:step`
evidence) · 3 Hypotheses (confirmed / refuted / unmeasured) · 4 Defects (docs vs tool behaviour) ·
5 Remedies (tier, owner, contract, saving, risk; say which candidates have NO evidence).
A/B success: ≥ 30 % fewer tool calls AND ≥ 25 % fewer context tokens on treated scenarios, no drop
in pass rate; report per remedy; delete what does not pay.
