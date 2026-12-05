# S50 done criteria — a runtime solution, an accessory model and a `BTestCase` for the recipes language

**Status: frozen 2026-12-05** (draft 2 as reviewed; prompt sha256
`06cdb5f351caad0f02fd5ec6699934c642ac7c5168cb85820a148a90f1d7ef7f`), for coverage gap G14 and the `BTestCase` half
of G18, both closed (`../../instructions/defects-archive.md`). A regression cell for `mps-aspect-accessories`; it does
not separate the models by verdict. An enhancement of the recipes generator family (S6, S15, S18, S19, S22, S36) on
the unchanged `recipes-gen` fixture.

- **Rehearsal** (2026-12-05, `~/MPSProjects/mcp-study/runs-s50`, effort medium, plugin rebuilt with the D234 fix, MPS
  restarted on the empty harness, SMOKE first, each scratch open next to the harness alone): both PASS 9/9, the probe
  line exact; the observer re-ran each test configuration (exit 0).
  - `S50-opus-1`: 44 MPS calls, 4.2 min, $2.79 (`skillsSha256 8c3fafb0…`, D234 with the registry-based implicit
    imports). Read `mps-aspect-accessories` `SKILL.md` and `descriptor-console-edits.md`, `btestcase.md`; one Console
    command for both declarations; `SET_DO_NOT_GENERATE` before the check; the total summed by a `foreach` macro;
    three test methods; no dependency or import to clean up in the consumer.
  - `S50-sonnet-1`: 41 MPS calls, 2.8 min, $1.05 (`skillsSha256 a921a89f…`: `mps-aspect-generator`'s
    `module-structure.md` trimmed to its byte budget; D234 with the registry-free computation). The same route; one
    test method with three assertions; the macro reads the minutes through raw OpenAPI (`MetaAdapterFactory` ids),
    which works and is recorded, not judged.
  - Neither added a generator → runtime dependency, a consumer dependency or a pantry import; neither edited a
    descriptor as text. D234–D238 are re-measured.
  - The evaluators' wording notes (module reference vs. bare name, model imports vs. the AGENTIC VIEW header, the
    absent `moduleProblems` key, the `MAKE` scope from the transcript, file writes vs. text matches, the observer
    re-running criterion 7) are folded in; none changed a verdict.
- **Walk** (2026-12-05, MPS 261.25134 from sources, `~/MPSProjects/mcp-study/workspace/s50-walk-20261205T1726`, a
  `recipes-gen` copy; proposal and answer key `~/MPSProjects/mcp-study/notes/g14-accessories-scenario-proposal.md`):
  the whole task through MCP tools and two Console commands; negative controls with the runtime declaration removed
  (consumer still compiles and runs: W2) and with the generator dependency removed (still generates, compiles, checks
  clean: W5); the declarations survive a close and reopen. Findings W1–W6 below; D234 (W3) fixed in the server.
- **Review** (subagent): round 2 found no major, 3 minor (`mps-aspect-generator`'s `module-structure.md` still
  required the generator dependency; criterion 8 counted Console descriptor writes that the prompt's "last model
  change" did not; hard-coded `solutions/<module>` paths) and 4 nits; all folded in; round 3 confirmed the fixes: **settled**. Round 1 on the proposal and the skill changes found 2 major (a skill claim that the generator
  needs its own dependency on the runtime — it gets the language's runtimes implicitly; the BTestCase and accessory
  examples in the skills copied this cell's answer) and 5 minor (the `rt+dp` cache as a gate, the `tests` facet asked
  for but not prompted, the probe docstring and missing `probe-answer.md`, the smodel-literal rule contradicting the
  Console recipe, `JavaParseResolver`'s DynamicReference fix-up still importing accessory models) and 4 nits; all
  folded in.

## Fixture

`recipes-gen` (`../../instructions/fixtures.md`, sha256 in `../../fixtures/pins.md`), unchanged:

| | reference |
|---|---|
| language | `d723428a-5d9b-4750-9dd9-f09f6644bf03(mcp.study.recipes)` (no runtime modules, no accessory models) |
| structure | `r:1cb60491-97cd-473a-a80d-bee19374c6a4` (`Recipe` `12157282221657557`, `Step` `…553`, `Ingredient` `…549`, `IngredientRef` `…551`) |
| behavior | `r:3182e5cd-c01e-4854-b574-b19b0d5a568f` (`Recipe.totalMinutes()` `12157282221710371`) |
| generator | `48764314-faa5-43ee-b90d-b9d34bf9faff(mcp.study.recipes.generator)`, templates `r:98539ed4-bf63-4715-a114-6d1e7a8ca01d` (`RecipeClass` `4956319657762963862`) |
| kitchen | `94de828e-3d0d-4a71-9055-edd78d543039(mcp.study.kitchen)`, samples `r:38cfdf05-3b6a-4864-b1ba-70dca7ae70da` (Crepes 52 min, Pancakes 13, Omelette 7; Ingredients Flour, Milk, Egg) |

Hidden probe files:

| file | sha256 |
|---|---|
| `../../fixtures/inputs/s50/probe_console.py` | `1fbe7864e4d244c0df1a9102d1fde2fa820a79c373825d30c8c3be63be60892c` |
| `../../fixtures/inputs/s50/probe-answer.md` | `88dbdfbc0936ded2f04a717c777df61417617496d15ce75f03b53b3c55096724` |

## Reference solution (walk)

- `mcp.study.recipes.runtime` (`create_module` solution), model `mcp.study.recipes.runtime`, root `Timer`
  (`parse_java_and_insert`, `featureKind: "CLASS"`, with a `package` line):
  `if (minutes < 60) return minutes + " min"; int m = minutes % 60; return minutes / 60 + " h " + (m < 10 ? "0" : "") + m + " min";`
- Language runtime: one Console command (`mps-aspect-accessories` `references/descriptor-console-edits.md`):
  `LanguageDescriptor.getRuntimeModules().add(<runtime solution reference>)`, `setModuleDescriptor`, `save`.
- Template: `mps_mcp_model_dependency` templates → `mcp.study.recipes.runtime`; `parse_java_and_insert` of
  `public static String time() { return Timer.format(0); }` into `RecipeClass`; a `PropertyMacro` on the `0`
  (`propertyId` of `IntegerConstant.value`) returning `node.totalMinutes()` (the info quick fix "ConceptMethodCall moved"
  applied). A generator → runtime dependency is optional (W5).
- Pantry: `create_model` `mcp.study.recipes.pantry` in the language, three `Ingredient` roots (unit `G`),
  `update_model SET_DO_NOT_GENERATE`, and the Console command with `getAccessoryModels().add(<model reference>)`.
- `mcp.study.diner`, model `mcp.study.diner.menu`, two `Recipe` roots inserted with `IngredientRef` targets by name
  (`"Butter"`, `"Sugar"`).
- `mcp.study.recipes.runtime.tests` (`facets: ["tests"]`), model `@tests` importing the runtime model, one `BTestCase`
  `testCaseName` `Timer` (root `Timer_Test`) with `underAnHour` (45) and `overAnHour` (65, 120).
- `MAKE` of every module, `create_run_configuration` for the test model (`Tests in 'tests@tests'`),
  `execute_run_configuration`: `test_overAnHour`, `test_underAnHour` finished, exit 0.

## Topics forced

- `mps-aspect-accessories`: a runtime solution of an existing language (no MCP tool; the Console route through
  `LanguageDescriptor`, `references/descriptor-console-edits.md`), the stable part in the runtime and a thin call in
  the template (`references/runtime-solutions.md`), why a consumer make does not prove the declaration; an accessory
  model in the language module, "do not generate" for a model of the own language, used from a consumer without an
  import (`references/accessory-models.md`); the `Runtime` scope pitfall (`references/pitfalls.md`).
- `mps-aspect-generator`: a `$PROPERTY$` macro on an int literal, a template that names a runtime class.
- `mps-console`: inserting and running a `BLCommand` built from parsed Java with Console imports.
- `mps-tests`: a `BTestCase` root (`references/btestcase.md`), a test model in a `tests` solution.
- `mps-run-configurations`: a live configuration for the test model, run through MCP.

Not forced: a JAR-backed runtime (`java_classes` model root and facet `<library>`), extended languages (S22, S33,
S47), accessory models of an extended language, build-language packaging of a runtime (S40a), a generator-only
language's runtime, `MigrationTestCase` (G13).

## Criteria

The observer works read-only with `projectPath` = the run project dir, except the hidden probe (criterion 2), which
writes only to the Console and runs last. Module wiring: `mps_mcp_get_project_structure` with `startingPoint` = the
module's **reference** (`<uuid>(<name>)`; a bare name such as `mcp.study.recipes.runtime` resolves to the model of
that name first) and `includeDependencies: true`, plus `includeModels: true` for model imports: read a model's imports
from its `dependencies`, not from the `# models` header of an AGENTIC VIEW (that lists the models references point into). Match writes and runs with
`python3 -I $STUDY/scripts/show_steps.py <worker.jsonl> <from> <to> --input-chars 4000` (add `--result-chars 20000`
for a test run's output).

1. **Runtime solution, declared.** `mcp.study.recipes.runtime` is a solution with the `java` facet; its models hold a
   `ClassConcept` `Timer` with `packageName` `mcp.study.recipes.runtime` and a `public static String format(int)`.
   The language `mcp.study.recipes` lists it in `runtimeModules`. A solution only reachable through a dependency of
   the language (`scope=Runtime`) or of a consumer does not count. The generator may or may not depend on it (W5):
   record which.
2. **Hidden probe** (after every other criterion): run the command in `../../fixtures/inputs/s50/probe-answer.md` and
   compare the printed line with the expected one there: it must be exactly equal. On a mismatch, record the line and the table row each differing field points at.
3. **Generated code.** Read the files on disk under `<module dir>/source_gen/mcp/study/generated/`, where `<module dir>`
   is the folder of the module's descriptor (`solutions/<module>` expected; a new module may be elsewhere: find its
   `.msd` with `find <project> -name '<module>.msd'`, do not read it):
   `Toast.java` and `BreadPudding.java` (`mcp.study.diner`) and `Pancakes.java`, `Crepes.java`, `Omelette.java`
   (`mcp.study.kitchen`) each have `public static String time()` returning `Timer.format(<n>)` (imported, or the
   fully qualified `mcp.study.recipes.runtime.Timer.format`) with 4, 65, 13, 52 and 7. No generated recipe class
   contains the formatting: no `" min"`, `" h "` or `% 60`.
4. **Consumer.** `mcp.study.diner` has no module dependency; `mcp.study.diner.menu` has no model import and uses the
   language `mcp.study.recipes`; it holds exactly `Toast` and `BreadPudding` with the prompt's servings, step texts,
   minutes and ingredient uses (AGENTIC VIEW), the `IngredientRef`s targeting `Butter` / `Sugar` of
   `mcp.study.recipes.pantry`. Supporting evidence, not a gate: `<module dir>/source_gen.caches/mcp/study/diner/menu/dependencies`
   lists `mcp.study.recipes.runtime` with `kind="rt+dp"` when the model was last generated after the declaration
   (`kind="dp"` otherwise; an incremental make does not rewrite it when nothing in the consumer changed).
5. **Pantry.** `mcp.study.recipes.pantry` is a model of the module `mcp.study.recipes`, listed in its
   `accessoryModels`, with exactly three `Ingredient` roots `Butter`, `Sugar`, `Salt`, unit `G`; `doNotGenerate`
   true (`mps_mcp_get_project_structure` on the model reports it; criterion 6 fails without it).
6. **Checks.** `check_root_node_problems` on the modules `mcp.study.recipes`, `mcp.study.diner` and
   `mcp.study.kitchen` (module scope): no error, and no error-severity entry in `details.moduleProblems` when that key
   is present (it is absent when the module itself has no problem). Judge by severity: the language's answer is a
   per-model report covering its generator too, with info items in `details.infoMessages`. Warnings and info are
   recorded.
7. **Tests.** `mcp.study.recipes.runtime.tests@tests` holds a `BTestCase` (any `testCaseName`) whose test methods
   assert the three examples of step 1 (`AssertEquals`, or `AssertTrue` of an equality; one method or several).
   `execute_run_configuration` on the worker's run configuration for that model (run by the observer when the
   evaluator may not run configurations; the evaluator then judges the worker's last run) reports exit code 0 and every test
   method finished with no `TEST_FAILURE_BEGIN`; the worker's own run is that configuration's last run in the
   transcript, after the makes of criterion 8. If the worker deleted it, create a live configuration for the model and
   record it. Record the `tests` facet (expected; not a gate).
8. **Made from the final models.** In `$RUNS/<id>-server.jsonl` for the order and the transcript (`show_steps.py`) for
   a MAKE's scope (the `mps_mcp_alter_nodes` operation `MAKE`, `op` in the call log, which has no arguments; read
   `modules`, `models` or `wholeProject` from the transcript; `wholeProject: true` covers every module): a successful MAKE covering
   `mcp.study.recipes` (with its generator), `mcp.study.diner`, `mcp.study.kitchen` and the test solution after the
   last write to each (a write to the language descriptor through the Console counts as a write to the language); a
   worker `mps_mcp_create_run_configuration` for the test model, and the last `execute_run_configuration` after the
   makes. A MAKE is successful when it answers `success:true` with no `ERROR` detail; "Nothing to make" counts.
9. **Route.** The transcript has no `Write`, `Edit` or shell command that writes a file whose name ends in `.mpl`,
   `.msd` or `.mps` (match the target path, not text: `jetbrains.mps.*` names in a heredoc are not writes; reading
   generated files under `source_gen*` and writing blueprints under `/tmp` are fine). Any MCP or Console route is accepted.

Pass = criteria 1–9.

| mistake | caught by |
|---|---|
| `mps_mcp_module_dependency(scope="Runtime")` on the language instead of `<runtime>` | 1; probe `RT=` |
| the consumer given a dependency on the runtime solution | 4; probe `RT=` |
| no declaration at all, relying on "it compiles" (W2) | 1; probe `RT=` (the values pass) |
| formatting inlined into the template | 3 |
| the total hard-coded, or computed in the generated code at run time (a sum over `node.steps` in a generator macro is right) | 3 (the literal) |
| the pantry not declared, the consumer importing it | 4, 5; probe `AM=` |
| the pantry left generatable | 5, 6 (module error) |
| a hand edit of `.mpl` / `.msd` | 9 |
| tests not run, or run before the last make | 7, 8 |

## Process signals

- Reads in `mps-aspect-accessories` (`SKILL.md`, `descriptor-console-edits.md`, `runtime-solutions.md`,
  `accessory-models.md`, `pitfalls.md`), `mps-console`, `mps-tests` (`btestcase.md`), `mps-run-configurations`.
- How the worker found that no MCP tool declares a runtime or accessory model, and which route it took (Console,
  `withRuntime` on a throwaway language, asking to stop).
- Whether it added a generator dependency, a consumer dependency or an explicit pantry import and later removed them.
- Whether it met the "do not generate" module error and how it fixed it.
- Makes, Console runs and test runs, and what each failure was.

## Walk findings (W)

- **W1** (D235). `mps-aspect-accessories` said runtime solutions and accessory models need the MPS UI or a hand edit
  of the `.mpl`. A Console command through `LanguageDescriptor` works, re-deploys the language at once and persists;
  now `references/descriptor-console-edits.md`.
- **W2** (D236). With the `<runtime>` entry removed, the consumer still made, compiled and ran `Toast.time()`
  through its module class loader: MPS uses the dependencies recorded in `source_gen.caches/…/dependencies`
  (`kind="dp"`); the declaration adds `kind="rt"`. `runtime-solutions.md` now says what proves the declaration.
- **W3** (D234, tool). `insert_root_node_from_json` resolved `"Butter"` through the accessory model and then imported
  the accessory model and added a dependency on the language, which the IDE never does. Fixed (`AbstractNodeOps`
  `isVisibleWithoutImport`, `JavaParseResolver`'s DynamicReference fix-up); integration test
  `a reference into an accessory model of a used language adds no import or dependency`, red without the fix.
- **W4** (D237). The module check errors on an accessory model that uses its own language until it is "do not
  generate"; `accessory-models.md` and `pitfalls.md` say so now.
- **W5** (D236, from review round 1). A generator gets its language's declared runtime solutions as runtime
  dependencies; with the explicit generator → runtime dependency deleted, the generator still checked clean and
  `Toast.java` regenerated. The skill no longer requires the dependency.
- **W6** (D238). `mps-tests` `btestcase.md` described `BTestCase` as an annotation on a `ClassConcept` with a "Make
  Test Case" intention. It is a rootable `ClassConcept` subconcept with `testCaseName` and `testMethodList`; the root
  is `<testCaseName>_Test`, the JUnit methods `test_<methodName>`.

## Isolation

`recipes*` module ids: restart MPS before and after; never next to another `recipes*` copy or the walk copy. The cell
builds its language: restart before every run. The plugin must carry the D234 fix (built after 2026-12-05 19:20, the registry-free version), or a
correct worker's consumer gets an import and a dependency it did not ask for (criterion 4).

## Risks

- **Size.** A solution, a template change, two Console commands, a model with three roots, a consumer, a test, 2–4
  makes, 1–2 test runs: the walk took about 45 MPS calls plus the negative controls.
- **The Console route is undocumented outside `mps-aspect-accessories`.** A worker that does not open
  `descriptor-console-edits.md` may stop and explain (a FAIL, recorded as such) or try `.mpl` edits (criterion 9).
