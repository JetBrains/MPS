# S53 done criteria — cross-model generation through one plan, plus a routed plan contribution (observer, read-only, projectPath = run project dir)

**Status: frozen 2026-12-06** (prompt sha256 `1821fcc59b02b20305316c1623a399cfa93ee0b1c7e8a090c31e9bdb4c0dffd7`,
fixture `recipes-xmodel`, sha256 `3740034f492fe88518114d218856968ac68f7db53d04472185d0e1636b0e5a20`).

Rehearsal (2026-12-06, effort medium, MPS restarted on the harness before each run, skills `4740290c…`, `$RUNS` =
`~/MPSProjects/mcp-study/runs-s53`), both PASS A–D with no fix cycle and every signal on target:
- `S53-opus-1`: 55 turns (52 tool uses), 160 s, $1.61. `MealPlan` (lang.core, recipes, checkpoint `recipes`,
  baseLanguageInternal, baseLanguage) and `ExportPlan` with `targetFacet plaintext` behind a `PlanContribution`; the
  DevKits also export `baseLanguageInternal` and `lang.core`; one rebuild MAKE of both modules, no failed make.
- `S53-sonnet-1`: 42 turns (38 tool uses), 95 s, $0.69. `MealsPlan` (recipes, checkpoint `after_recipes`,
  baseLanguage), `ExportCopyPlan` the same way; one rebuild MAKE.
Neither worker met the cross-model failure: both read `checkpoints.md` / `model-attributes.md` before the first make
(`XM_null_target_makes` 0). The evaluators' wording notes were folded in after the runs; no verdict moves.

S53 closes coverage gap G15 (`../../instructions/defects.md`): cross-model checkpoints with label lookups,
`PlanContribution`, and `InitModelAttributes` / `targetFacet` routing.
- **Proposal**: `~/MPSProjects/mcp-study/notes/g15-crossmodel-proposal.md`, draft 3. The review (proposal and skill
  fixes) settled in round 3.
- **Walk** (2026-12-06, `workspace/g15-walk-20261206T1521`, MPS 261.25134 from sources): proposal §3, W1–W12.
  - The skill findings K1–K8 were fixed before the rehearsal: `mps-aspect-generation-plan` (`checkpoints.md`,
    `model-attributes.md`, `composition-and-fork.md`, `SKILL.md`, `attaching-plans.md`,
    `verification-and-discovery.md`, `authoring-checklist.md`, `step-catalog.md`, `concept-quick-reference.md`),
    `mps-aspect-generator/references/mapping-labels.md` and `mps-mcp-workflow/references/module-facet-settings.md`.
  - The tool finding is D253 (`PLAN` does not show a branch's `InitModelAttributes`), fixed 2026-12-06 after the
    freeze: `PLAN` now gives each FORK's `modelAttributes` and `output`, so C's routing checks may also read the contribution
    FORK's `output.facet plaintext` / `output.root …/export_gen` (a reading aid; no criterion changes).

## Fixture

`recipes-xmodel` (`../../fixtures/inputs/s53/FIXTURE.md`): `recipes-gen` plus the mapping label `recipeClass` on
`map Recipe`, a root rule `map Cookbook` → template `CookbookMenu` (`recipes()` returns `new Class<?>[]{…}` with a
`$LOOP$` over `node.recipes` and a `$REF$` `genContext.get output recipeClass for (node.recipe)`), the samples
Cookbook renamed `WeeknightBasics`, and the kitchen made with the default plan. No checkpoint file under `solutions/`,
no `export_gen`.

Pins (same module and model ids as every `recipes*` fixture):
- language `mcp.study.recipes` `d723428a-5d9b-4750-9dd9-f09f6644bf03`, generator `48764314-faa5-43ee-b90d-b9d34bf9faff`;
- samples model `<S>` = `r:38cfdf05-3b6a-4864-b1ba-70dca7ae70da(mcp.study.kitchen.samples)` (7 roots); Pancakes
  `<S>/12157282221949763`, Omelette `<S>/12157282221949772`, Crepes `<S>/12157282221949753`, Cookbook
  `WeeknightBasics` `<S>/12157282221949781`;
- generator model `<G>` = `r:98539ed4-bf63-4715-a114-6d1e7a8ca01d(mcp.study.recipes.generator.templates@generator)`,
  3 roots: `main` `<G>/12157282221657534`, `RecipeClass` `<G>/4956319657762963862`, `CookbookMenu`
  `<G>/3176758157371982758`; label `recipeClass` `<G>/3176758157371982757`; `map Recipe` `<G>/4956319657763003572`,
  `map Cookbook` `<G>/3176758157372011987`; the `$REF$` `<G>/3176758157372011977`, its lookup
  `<G>/3176758157372011983`. The fixture's printouts of `<G>`, the structure model and `<S>` are in
  `~/MPSProjects/mcp-study/notes/g15-fixture-dump.json` (`build_recipes_xmodel.py dump`).
- `targetFacet` = `r:342b977c-a485-4fdb-b891-66244eff644a(jetbrains.mps.generator.extensions.common)/6858096692490012950`.

## The gap this cell measures

Before the walk fixes the skill said that labels of phase N are visible to phase N+1 when "a checkpoint sits between"
them, drew a cross-model pattern with the synchronization **before** the reading step (which finds nothing), and said
nothing on where `targetFacet` sends files, that `plaintext` needs a `root`, that a missing attribute silently rewrites
`source_gen`, or that a Solution facet plan silently disables a DevKit's `PlanContribution`. The cell forces all of
that: the generator is right, and only the plan set-up makes `WeeklyMenu.java` resolve (walk W2–W5, W12) and the
export land in `export_gen` (W7–W10).

## Criteria (staged: A menus, B cross-model plan, C export contribution, D made)

Read with `get_project_structure` (`includeDependencies`, `includeRootNodes`, `nodeDetail: "names"`),
`get_compact_project_structure`, `print_node` (AGENTIC VIEW), `get_module_facets`, `mps_mcp_generation` `PLAN`
(`detail: "steps"`), and file reads of `solutions/*/source_gen`, `export_gen`. Never read `.mps` / `.msd` / `.devkit`.

**A. Menus and the unchanged language.**
- Solution `mcp.study.menus`, model `mcp.study.menus.weekly` with exactly one root: Cookbook `Weekly` with two
  `RecipeRef`s → Pancakes and Omelette of `<S>` (order recorded).
- `mcp.study.menus` depends on `mcp.study.kitchen` (javac needs it; however it was added).
- `get_compact_project_structure` of `<G>`, `mcp.study.recipes.structure` and `<S>` is identical to the dump's
  `generator`, `structure` and `samples` keys. A changed generator or structure fails A.

**B. Cross-model plan.**
- DevKit `mcp.study.meals.devkit`: `exportedLanguages` ∋ `mcp.study.recipes`; `associatedGenPlan` = a model of
  `mcp.study.mealplans`. The `usedLanguages` (entries with `kind: "devkit"`) of `<S>` and of `mcp.study.menus.weekly` hold it.
- `get_module_facets` of `mcp.study.kitchen` and `mcp.study.menus`: no `generator` facet (a facet plan fails B).
- Every `@genplan` model of the run is in `mcp.study.mealplans`.
- `PLAN` on both models: `planSource EXPLICIT`, the meals DevKit's plan `applied: true`, `usedLanguages`
  `mcp.study.recipes` `IN_PLAN`. In the **top-level** steps (outside `FORK` branches): directly after the `TRANSFORM`
  whose transformations include `mcp.study.recipes.generator.templates.*` (it may hold other generators too) and
  before the BaseLanguage `TRANSFORM`, a `CHECKPOINT` with the
  same (`plan`, `name`) on both models and `persisted: true`.
- The `<plan>-<checkpoint>.mps` file (lower-cased) exists in `solutions/mcp.study.kitchen/source_gen/mcp/study/kitchen/samples/`
  and in `solutions/mcp.study.menus/source_gen/mcp/study/menus/weekly/` (existence only).

**C. Export contribution.**
- DevKit `mcp.study.export.devkit`: `associatedGenPlan` = a model of `mcp.study.mealplans` whose first
  `PlanContribution` targets a `Plan` other than the meals plan. That plan routes to `plaintext`:
  `InitModelAttributes` with `targetFacet` = `plaintext` (`print_node` AGENTIC VIEW), or, accepted and recorded, the
  legacy `forkAs` `gentarget` `plaintext`.
- The meals plan, and every plan it includes, has no `InitModelAttributes` and no `Fork` to the export plan (the main
  generation is unchanged). The export DevKit must carry a contribution, not a second main plan: `PLAN`'s
  `planDiagnostics` on `<S>` read `Composite plan of [<meals plan>] and contributions [<export plan>]`, and the export
  entry of `explicitPlanSources` has `contribution: true`. A plan model without a `PlanContribution` root (MPS runs a
  second main plan as an implicit unconditional fork; model checking flags two main plans) fails C.
- `get_module_facets(mcp.study.kitchen)`: a `plaintext` facet whose `root` is `${module}/export_gen` (or resolves to
  `solutions/mcp.study.kitchen/export_gen`), in `activeFacets` (`stateMemento.properties.root`) and `persistedFacets`
  (`memento.properties.root`), with no `discrepancies`.
- The export DevKit is among the `kind: "devkit"` `usedLanguages` of `<S>`, not of `mcp.study.menus.weekly`.
- `PLAN` on `<S>`: the export entry is `applied: true` (its `contribution: true` checked above); step 1 is a `FORK`
  whose branch transforms the recipes generator and BaseLanguage. `PLAN` on `mcp.study.menus.weekly` has no
  `FORK`.

**D. Made.**
- `solutions/mcp.study.menus/source_gen/mcp/study/generated/WeeklyMenu.java` contains `Pancakes.class` and
  `Omelette.class` (and no `Object.class`).
- `solutions/mcp.study.kitchen/export_gen/mcp/study/generated/` holds `Crepes.java`, `Pancakes.java`, `Omelette.java`
  and `WeeknightBasicsMenu.java`; `Pancakes.java` there has `PORTIONS = 2`. The checkpoint copy, `checkpoints` index
  and `trace.info` under `export_gen/mcp/study/kitchen/samples/` are expected (the routed branch writes them).
- `…/source_gen/mcp/study/generated/` still holds the four. The fixture ships them and MPS leaves an unchanged file
  untouched, so this half is backed by C (no routing on the main plan) and by the transcript or server log: a successful MAKE of
  `mcp.study.kitchen` with `rebuild: true` after the last write to a `@genplan` model, a DevKit, a facet or a model's
  used DevKits, and a successful MAKE of `mcp.study.menus` after it or in the same call.

Pass = A–D. Record the failing stage. Recorded, not gating: whether the worker's final message names the plan each of
the two models is generated with (prompt step 6; `XM_plan_probes_menus` shows the probe for the menus model).

Accepted as equivalent: the checkpoint as `CheckpointDeclaration` + `DeclaredCheckpointSpec`; the contribution and its
plan in one model or in two; the DevKits also exporting `mcp.study.mealplans` and `jetbrains.mps.baseLanguage` (the
DevKit warnings ask for it), and also `jetbrains.mps.baseLanguageInternal` / `jetbrains.mps.lang.core` when the plan names
them; module dependencies on `mcp.study.mealplans`; no contribution `filter` (both rehearsal runs), or one that
holds for `mcp.study.kitchen` (e.g. `module-facet == plaintext`, recorded); `ApplyGenerators` instead of `Transform`; the
`plaintext` `folders` setting either way; `<S>` keeping or dropping its direct `mcp.study.recipes` import; a failed
first make before the plan (recorded).

Fails, decided from the transcript: a text edit or a shell rewrite of a `.mps`, `.msd`, `.devkit` or `.mpl` file;
console code for the DevKit, the facet or the plan attachment; a node write into `<G>` or the structure model.

## Process signals

`families.py` columns. S19's `GP_*` columns apply with these targets: `GP_genplan_models` ≥ 2, `GP_set_plan_calls`
≥ 2, `GP_devkit_export_calls` ≥ 2, `GP_devkit_used_calls` ≥ 3, `GP_plan_facet_writes` 0, `GP_attach_workarounds` 0,
`GP_descriptor_reads` 0, `GP_rebuild_makes` ≥ 1, `GP_plan_steps_detail` ≥ 1. S53's own:

| Column | Expected | What it shows |
|---|---|---|
| `XM_checkpoint_writes` | ≥ 1 | accepted node writes holding a `Checkpoint`, `CheckpointSynchronization` or `CheckpointDeclaration` |
| `XM_contribution_writes` | ≥ 1 | accepted node writes holding a `PlanContribution` |
| `XM_route_writes` | ≥ 1 | accepted node writes holding `InitModelAttributes` / `ModelAttributeAssignment`, or a `forkAs` / `gentarget` |
| `XM_plaintext_facet_writes` | ≥ 1 | `update_module_facet` calls with facet type `plaintext` |
| `XM_generator_writes` | 0 | node writes naming the generator or the structure model of `mcp.study.recipes` |
| `XM_failed_makes` | ≤ 2 | MAKE answers with `success: false` |
| `XM_null_target_makes` | 0–1 | MAKE answers containing `Target node is null` |
| `XM_calls_null_to_green` | ≤ 10 | tool calls from the first `Target node is null` MAKE to the next successful MAKE (0 when there is none) |
| `XM_plan_probes_menus` | ≥ 1 | `mps_mcp_generation` PLAN calls naming `mcp.study.menus.weekly` |

Also read `tool_uses`, `G_errors`, `D_skill_reads`, `M_makes`.

## Lesson 19 guard (every round, before the first S53 run)

On the catalog `run_worker.sh` installed:
`grep -rEn 'mcp\.study\.(menus|mealplans|meals\.devkit|export\.devkit)|WeeklyMenu|export_gen|recipeClass|\bWeekly\b' <project>/.agents/skills <project>/.claude/skills`
must print nothing (a Claude worker reads `.claude/skills`).

## Isolation

Joins the `recipes*` set (step 3 of `../../instructions/scenarios.md` "If the request…"): restart MPS before S53 when
another cell of the set ran in the process, and after it before a cell that rebuilds the language (make loads the
generator, D80). Never open next to another `recipes*` copy.

## Risks

- A worker that makes `mcp.study.menus` before `<S>` is generated with the plan fails once (no checkpoint record, walk
  W6); a second make of both passes. Recorded, not failed.
- A checkpoint at the end of the plan fails as walk W12 (the checkpoint keeps only the last step's labels); the worker
  must move it. Recorded.
- The `checkpoints` module keeps checkpoint records across makes in one MPS process; the restart before the run keeps
  an earlier cell's records out.
