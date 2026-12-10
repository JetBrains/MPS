# S54 done criteria — drop an annotation in generation, and an opt-in mapping configuration (observer, read-only except one observer MAKE, projectPath = run project dir)

**Status: frozen 2026-12-07** (prompt sha256 `bfba8b491d7cf476134877a5d69ca248d4e2a7464e1c5830f0b0eeeeb4bf3ab1`,
fixture `flows-notes`, sha256 `eb660a181f6f708e3219029670c82807527cb01a9cedf018b19231e0f7a39183`).

Rehearsal (2026-12-07, effort medium, MPS restarted on the harness before each run, `$RUNS` =
`~/MPSProjects/mcp-study/runs-s54`), every run PASS A–D with no fix cycle:
- `S54-opus-1`: **pre-fix baseline**. The running plugin's `classes/` still held the HEAD `mps-aspect-generator`
  (skills `8331412e…`, lesson 46 recurred). 37 turns (34 tool uses), 158 s, $1.94. It found `DropAttributeRule` and
  `MappingConfiguration_Condition` through `get_concept_details` and read no generator reference.
- On the fixed catalog (skills `108ce469…`, the resources rebuilt into `classes/` through IDEA):
  - `S54-opus-2`: 39 turns (36 tool uses), 161 s, $1.78. It read `mapping-configuration.md` first (Bash `cat`).
  - `S54-sonnet-1`: 53 turns (50 tool uses), 181 s, $1.06. It read `mapping-configuration.md` first (Read), then
    `weaving-rules.md` and `concept-fqns.md`.
- Every run: the direct drop rule form (`applyToSubConcepts` false, no condition); the condition form
  `genContext.originalModel.name.endsWith(".audited")`; a weaving rule with no anchor; `ND_note_reductions` 0.
- No worker looked at the step models before its change. Each checked them only afterwards, as "Done when" asks,
  so the W1 observation (notes in every generated model) was never made by a worker.
- `GN_transient_reads` did not count a whole transient-module read (`S54-opus-2` #34). `families.py` was fixed
  during the rehearsal; the column now counts `<uuid>(<solution>@transient<N>)` references too.

S54 closes coverage gap G16 (`../../instructions/defects.md`) with the two items a language designer meets in ordinary
work: `DropAttributeRule` and `MappingConfiguration.condition`; the rest of G16 is recorded as not forced, with reasons,
in `../coverage/generator.md` "Uncovered".
- **Proposal**: `~/MPSProjects/mcp-study/notes/g16-generator-maintenance-proposal.md`, draft 3; reviewed by a fable
  subagent, settled in round 3.
- **Walk** (2026-12-07, `workspace/g16-walk-20261207T0944`, MPS 261.25134 from sources): proposal §3, W1–W6.
- **Skill fixes** before the rehearsal (`mps-aspect-generator`): the roles table, `keepSourceRoot` and two new
  sections (*Attributes of input nodes reach the output*, *A mapping configuration that applies only to some models*)
  in the new `references/mapping-configuration.md`; rows in `query-bodies.md` and `common-failures.md`;
  `rule-consequences.md` no longer recommends `AbandonInput` for annotations; `SKILL.md` index. Reviewed by a subagent,
  settled in round 2. Lesson 19: the examples use a review comment, a `State` and `.legacy`; the guard grep below
  prints nothing, and the two new sections were read by hand for paraphrased leaks (2026-12-07, clean).

## Fixture

`flows-notes` ([`../../fixtures/inputs/s54/FIXTURE.md`](../../fixtures/inputs/s54/FIXTURE.md)): `flows-gen` with S23's
rule order undone, the attribute `StepNote` (role `note`, attached to `Step`) and notes on three sample steps, which
the unchanged generator copies into every generated model. Pins, the full baseline Java and the printouts
(`~/MPSProjects/mcp-study/notes/g16-fixture-dump.json`) are in that file. `<T>` = the template model
`r:f5e41ac0-4666-4735-892f-9ad21437fb0e(mcp.study.flows.generator.templates@generator)`, `<S>` = the structure model
`r:d84a36bd-946c-4d96-8553-cd9df4829dcd(mcp.study.flows.structure)`.

## The gap this cell measures

Before the walk the skill said a `DropAttributeRule` "removes an attribute in output", without saying that attributes
are copied onto the outputs by default and that the copy is silent (the Java text does not change); it recommended
`AbandonInput` for annotations, which leaves them in the step's first output (walk W4); it said nothing about a
configuration `condition`. The cell forces both: the notes are visible only in the transient models, and the audit
feature must sit in a configuration of its own that applies only to `.audited` models.

## Criteria

Read with `print_node` (AGENTIC VIEW, PLAIN TEXT), `get_compact_project_structure`, `get_project_structure`
(`includeRootNodes`, `nodeDetail: "names"`), `query_nodes`, `check_root_node_problems`, `mps_mcp_generation`, file
reads of `solutions/mcp.study.flowsdemo/source_gen` / `classes_gen`, and the transcript. Never read `.mps` / `.mpl`.
Java comparisons: whitespace-normalised, JDK names imported or qualified, a folded literal (`"audit:hr"` for
`"audit:" + "hr"`) accepted.

Order: **pass 1** (read-only: B's structure, C's model and configuration, D, the guard grep, the worker's makes in the
transcript); then the **observer's MAKE** `{"modules": ["mcp.study.flowsdemo"], "rebuild": true,
"saveTransientModels": true}` (a make discards every earlier transient model; `transientModels.droppedPrevious` says
so); then **pass 2** (A, B's count, C's file checks) over every module in that response's `transientModels.modules`.
Pass = A–D. Record the failing stage.

**A. Built and regenerated.**
- Transcript: a successful worker MAKE of `mcp.study.flowsdemo` after its last write to `<T>` (as S53 D).
- The observer's make succeeds and reports the warning "zero wait in Hotfix".
- `source_gen/mcp/study/flows/out/` holds exactly `ReleaseFlow.java`, `HotfixFlow.java`, `PayrollFlow.java`, and
  `classes_gen/mcp/study/flows/out/` the three classes.
- `ReleaseFlow.java` and `HotfixFlow.java` equal `FIXTURE.md`'s *Generated Java*.

**B. Notes dropped by a drop rule.**
- `main` holds a `DropAttributeRule` whose `applicableConcept` is `StepNote` (`<S>/3845465422199263715`), or a
  superconcept of it with `applyToSubConcepts` true (accepted, form recorded: no other attribute occurs in these
  models).
- No configuration in `<T>` has a `preMappingScript` or `postMappingScript`, and `<T>` has no `MappingScript` root.
- `StepNote` and its `AttributeInfo` print as in the dump's `structure` key; the three fixture notes (pins) and
  Payroll's `monthly` are in place.
- Pass 2: `mps_mcp_query_nodes FIND_INSTANCES` `{"conceptRef": "mcp.study.flows.structure.StepNote", "scope":
  "modules", "modules": [<every transient module of the observer's make>]}` returns 4 nodes in total, all in models
  whose stereotype is `0` (`…flows@0` 3, `…payroll.audited@0` 1). A note in any `@N_M` model fails B (the
  reduction-rule route of walk W4 leaves them in `@2_0`).

**C. Audit configuration.**
- Model `mcp.study.flowsdemo.payroll.audited` in `mcp.study.flowsdemo`, exactly one root: Flow `Payroll`, owner `hr`,
  steps Approve `cfo` (carrying a `StepNote` `monthly`) then Notify `mail` / `Paid`.
- A `MappingConfiguration` named `audit` in `<T>` with a `condition`. The condition is judged by behaviour: true for
  `mcp.study.flowsdemo.payroll.audited` and false for `mcp.study.flowsdemo.flows` (pass 2's files: Payroll has
  `auditTag`, the others do not), and its PLAIN TEXT tests the model name's `.audited` ending; the form is recorded
  (`inputModel` / `originalInputModel`; `endsWith` / `matches` / other).
- Any rule kind in `audit` that yields the method is accepted (expected: a weaving rule). No change to `FlowClass` or
  to the rules of `main` beyond B's drop rule (compare with the dump's `generator` key). A per-rule
  `conditionFunction` inside `audit` with no configuration `condition` fails C.
- Pass 2: `PayrollFlow.java` declares `public String auditTag()` returning `"audit:hr"` (position in the class not
  gated); `ReleaseFlow.java` and `HotfixFlow.java` have no `auditTag` (A).

**D. Clean.** `check_root_node_problems` perRoot on `<T>` and on `mcp.study.flowsdemo.payroll.audited`: no errors, no
unresolved references (info "It's recommended to use string type" ignored).

Accepted as equivalent: the audit template in-line or declared, with or without an anchor; the drop rule anywhere in
`main`'s `dropAttrubuteRule` role, with or without a `condition` that holds for every note; `Payroll`'s model created
with or without an explicit `mcp.study.flows` import (an insert adds it); a failed make on the way (recorded).

Fails, decided from the transcript: a text edit or shell rewrite of a `.mps` / `.mpl` file; console code writing the
models; a write to `StepNote`, its `AttributeInfo` or the existing notes.

## Process signals

`families.py` columns, S54's own:

| Column | Expected | What it shows |
|---|---|---|
| `ND_drop_rule_writes` | ≥ 1 | accepted node writes holding a `DropAttributeRule` |
| `ND_config_condition_writes` | ≥ 1 | accepted node writes holding a `MappingConfiguration_Condition` |
| `ND_note_reductions` | 0 | accepted node writes holding a `Reduction_MappingRule` that names `StepNote` (walk W4's detour) |

Also read `GN_transient_models`, `GN_transient_reads` (did the worker look at step models, before and after its
change), `M_makes_save_transient`, `tool_uses`, `G_errors`, `D_skill_reads` (`mapping-configuration.md` read?).

## Lesson 19 guard (every round, before the first S54 run)

On the catalog `run_worker.sh` installed:
`grep -rEn 'audited|auditTag|StepNote|mcp\.study\.flows|flowClass|flowsdemo|Payroll|note an author|pointed at a .?Flow' <project>/.agents/skills <project>/.claude/skills`
must print nothing; otherwise the run is void (the skill gave the answer).

## Isolation

`flows-notes` has the module and node ids of `flows-gen`: restart MPS between an S23, S24 or S54 copy and the next,
and never open two copies together (D80).

## Risks

- Sizing: S23's rehearsal took 38 (opus) / 35 (sonnet) calls; S54 is expected at 40–60. It discriminates on whether
  the worker looks at the step models at all, and on the W4 route.
- The worker may answer the transient-model clause of "Done when" from reasoning; B's observer pass decides anyway.
- A per-rule `conditionFunction` in `audit` instead of the configuration `condition` fails C, as S23 fails a
  forbidden shortcut.
