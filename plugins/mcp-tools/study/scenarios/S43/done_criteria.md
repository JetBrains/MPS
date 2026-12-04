# S43 done criteria — Kitchen builders: heavy and light quotations

**Status: frozen 2026-12-01** (draft 4, hardened; prompt sha256 `594a361c84386a14302fac2191726b0d3d777dcd01452ae2923d54aba28bdb4b`), for
coverage gap G2, now closed (`../../instructions/defects-archive.md`).
- Observer walk on the fixture copy `~/MPSProjects/mcp-study/workspace/G2-walk-20261201T111715` (`recipes-planner`,
  sha256 `c54e48ba…` checked before extraction), MPS 261.25134 from sources.
  - The reference solution below checks clean and makes. Its first write lacked only the obligatory
    `ConceptBehavior.constructor`.
  - Its 4 tests assert every value of the then prompt step 4 (now step 5) and pass.
  - Both probe commands answer as `../../fixtures/inputs/s43/probe-answer.txt`.
  - About 40 MPS calls, by an observer who knew the design and generated every blueprint with a script.
- **Discrimination run**, two wrong variants at once:
  - `plus` with the new entry first;
  - `twin` without the difficulty initializer.

  Result: only `test_plus` went red; its order part read `Porridge,Waffles,Scrambled Eggs,Scones,Porridge`. The
  recipes probe missed only the Omelette line (`easy` for `medium`). The cookbooks probe missed the Brunch and
  Weeknight Basics lines and matched Empty Shelf. The reference was then restored, and all 4 tests are green again.
- The mechanics were first checked in the Console of the MPS source project (`myMPS-fix`), on BaseLanguage nodes
  (W1–W7).
- Review round 1 (subagent) found 6 majors, 9 minors and 8 nits. Round 2 found no major, and 3 minors and 6 nits;
  it settled the draft. All findings of both rounds are folded in.
- **Before rehearsal (decided):** W1–W8 were filed as D176–D182, and `mps-quotations` was corrected, as S42 did with D171
  and D172. Rehearsal 1 therefore measures the corrected skill.
- **Rehearsal 1** (2026-12-01, `~/MPSProjects/mcp-study/runs-s43`, effort medium, `skillsSha256 951d937a…`, prompt
  unchanged since draft 3, MPS restarted before each run): both runs PASS 5/5, with the same design.
  - `S43-opus-1`: 65 tool steps, 48 MPS calls, about 4.7 min, $2.79.
  - `S43-sonnet-1`: 66 tool steps, 41 MPS calls, about 4.2 min, $1.43.
  - **Correction (found before rehearsal 2): both runs used the pre-fix catalog.** The running plugin serves
    `plugins/mcp-tools/classes/…/skills`, which had not been rebuilt since 2026-11-19, so `mps-quotations` lacked
    D176–D182 (lesson 46; `skillsSha256 951d937a…` is that old catalog). Rehearsal 1 is therefore a baseline of the
    uncorrected skill, not a re-measure. In it: `stringValueMigrated` set on the first write and no nesting in
    both runs; opus took the ids from `featureId`, and sonnet built correct triples from the structure ids. Neither
    tried a conversion.
  - Both runs copied the steps (`.select(copy)`, 3 `Node_CopyOperation` each); the old skill does not say that no
    copy is needed. The copy made a `sequence`, so both hit W1 once and fixed it with `.toList` in 1–2 writes from
    the error message.
  - Both used a bare `NodeBuilderNode` for a one-item role, not the `NodeBuilderList` the skill prefers (accepted).
  - Sonnet first wrote `# this.steps.copy`, which is a type error ("nlist is not a subtype of node"); about 7 steps
    to the fix (D184).
  - Opus hit a server bug: `parse_java_and_insert` with three methods (`CLASS_CONTENT`) into a `ConceptBehavior`
    answered `INTERNAL_ERROR` (D183); one method per call worked.
  - The cell does not separate the models, by verdict or by process (opus 48, sonnet 41 MPS calls).
- **Hardened after rehearsal 1** (the user chose hardening; draft 4). D184 was fixed in the skill first. Three
  items were added, each on a skill topic no run had touched:
  - e: `Ingredient.like(name)`, a heavy quotation with an enum-typed property antiquotation (`unit`);
  - f: `Recipe.javaTotal()`, a heavy quotation of BaseLanguage statements whose `return` refers to a declaration
    inside the same quotation (W9);
  - g: a `Step` constructor and `Recipe.note(text)`, a light quotation that must set the minutes itself, because a
    quotation does not run the constructor (W10).
  - Walk on `~/MPSProjects/mcp-study/workspace/G2-walk2-20261201T124745` (a copy of the first walk): the three
    methods and three tests checked clean on the first write and made; all 7 tests pass; the three probe commands
    answer as the 18-line `probe-answer.txt`.
  - Discrimination: `note` without `minutes: 1` turned `test_note` red ("expected Serve warm|1|0 but was
    Serve warm|0|0"); restored, green.
  - The prompt's item letters stay stable: a–d as before, then e–g. Rehearsal 1's numbers are for the 4-item prompt
    and are not comparable with later runs.
  - W9–W11 were filed as D185 and fixed in the skill together with D184, so rehearsal 2 measures the skill with
    D184 and D185 (a new `skillsSha256`).
  - Review round 1 of draft 4 (subagent) found 2 majors, 8 minors and 6 nits, all folded in. f's prompt no longer
    says "it is not an antiquotation", so the D185 re-measure is not confounded; criterion 3 f still requires a
    plain reference.

- **Rehearsal 2** (2026-12-01, `runs-s43`, effort medium, prompt sha256 `594a361c…`, MPS restarted before each run):
  - `S43-opus-2` ran the pre-fix catalog again (`951d937a…`; `classes/` was rebuilt only afterwards, lesson 46):
    PASS 5/5, 55 MPS calls, 7.0 min, $4.33; W1 once, 3 `Node_CopyOperation`, bare `NodeBuilderNode`s. It is the
    baseline of the hardened prompt on the old skill.
  - After `build_project`, `classes/…/skills` matched `resources/`, and the installed copy held the new files
    (`skillsSha256 7e68d550…`).
  - `S43-opus-3` (fixed catalog): PASS 5/5, 45 MPS calls, 5.4 min, $3.23, 0 failed calls, every check clean the first
    time: no W1, no copies, `NodeBuilderList` from `light-quotation-values.md`, f's target by name, `note`'s minutes
    in the first write.
  - `S43-sonnet-2` (fixed catalog): FAIL 4/5, 47 MPS calls, 4.9 min, $1.74. The seven methods and the probe are
    correct; criterion 1 fails because `test plus` checks the five entries of `brunch().plus(porridge())` one by one
    without the size. The same re-measures hold as for opus.
  - D176–D182, D184 and D185 were re-measured and archived; D183 stays open.
- **Frozen 2026-12-01** as a regression and discrimination cell: on the fixed catalog the models differ by verdict
  (test completeness), and the fixed catalog beats the old one on the same prompt (opus 45 vs 55 MPS calls, $3.23 vs
  $4.33, no W1, no copies).

## Fixture

`recipes-planner`, unchanged (recipe and pins in [`../../fixtures/inputs/s42/FIXTURE.md`](../../fixtures/inputs/s42/FIXTURE.md)):
`recipes-full` plus the brunch data model and the test solution with `PlannerTest`'s six `node-ptr` utilities. The
worker adds the seventh utility, `salt()`, in the same shape (S37's `node-ptr/…/` route, `mps-tests`
`references/utility-methods.md` for the calls, D174).

Data the criteria use:
- **Brunch** (`mcp.study.kitchen.brunch`): Waffles (4 servings, 3 steps), Scrambled Eggs, Scones, Porridge. All are
  `EASY` (the default), with no see-also entries. Salt is used by no recipe.
- **Samples** (`mcp.study.kitchen.samples`), read only by the probe:
  - Crepes has 2 see-also entries and Pancakes has 1.
  - Omelette is `MEDIUM` and has 2 see-also entries.
  - The cookbook `Weeknight Basics` lists Crepes, Pancakes and Omelette.
- Samples and brunch both have ingredients named `Flour`, `Milk` and `Egg`.
- Units: brunch Flour, Sugar and Salt are `G`, Milk `ML`, Egg `PIECE` (the default); samples Flour and Egg are
  `PIECE`, Milk `ML`. So `salt().like(…)` and the brunch Flour tell a copied unit from the default.

| mistake | caught by |
|---|---|
| `twin` keeps the original see-also entries instead of exactly one | probe (Crepes, Pancakes, Omelette `see=`) |
| `twin` does not copy the difficulty (the default `EASY` stays) | probe (Omelette `medium`; walk: red) |
| `prepped` copies the difficulty instead of `hard` | probe (`hard` everywhere), criterion 3 c |
| `prepped` builds its own first step instead of calling `prepStep` | criterion 3 c |
| the first step placed after the copies, or a step lost | tests (`prepped`), probe |
| `minutes` not passed through (a constant) | tests (unless the constant is 4), probe (`:7:` in `prepped`, `:9:` in `step=`) |
| a reference that points at a copy (`^(this.copy)^`) | tests and probe `ids=` |
| a reference resolved by name | probe `ids=` only (samples and brunch share `Flour`, `Milk`, `Egg`; the test data names are unique) |
| the original changed (a move instead of a copy, a manual `add`) | tests ("still has …"), probe `orig=`, criterion 3 |
| `plus` puts the new entry first | tests (`brunch().plus(porridge())` order; walk: red), probe (Brunch, Weeknight Basics; walk: red) |
| `plus` leaves the placeholder entry for an empty cookbook | tests (`emptyShelf()` has one entry), probe (Empty Shelf) |
| `like` keeps the placeholder's or the default unit | tests (unless the placeholder is `G`), probe (some line differs for any constant: `g`, `ml`, `piece`), criterion 3 e |
| `javaTotal` with a constant instead of `totalMinutes()` | tests (unless the constant is 20), probe (`java=2|total|3|…`, 16, 50, 13, 7), criterion 3 f |
| `javaTotal`'s `return` built through a reference antiquotation, or pointing at another node | criterion 3 f, tests and probe (`…|true`) |
| `note` relies on the constructor for the minutes | tests (`note` 1 minute; walk: red), probe (`note=Rest:1`) |
| no `Step` constructor, or one that sets another value | criterion 3 g only |

## Topics forced

- **Heavy quotation** (`Quotation`) of DSL concepts in the language's own behavior model, with the language added
  as a used language of that model (the write tools add it; W8).
- **Property antiquotation** (`PropertyAntiquotation`):
  - on `name` (a string);
  - on `servings` (an `integer`). That needs `stringValueMigrated=true`, or a string expression (W2).
  - Both need `propertyId` as the encoded `featureId`. The `featureId` of `Recipe.name` belongs to `INamedConcept`
    (`lang.core`).
- **Child antiquotation** (`Antiquotation`) on a placeholder `Step`, whose expression is a behavior-method call.
- **List antiquotation** (`ListAntiquotation`) on a placeholder in a multiple role. It follows a fixed sibling (the
  child antiquotation) in `prepped`, and precedes one (the new entry) in `plus`. Its expression must be a `list`
  (W1), and in `plus` it expands to nothing for an empty cookbook.
- **Reference antiquotation** (`ReferenceAntiquotation`) with `linkId` on a `RecipeRef` inside the quotation.
- A **constant enum property** inside a heavy quotation (`difficulty=HARD`), and an **enum-typed property
  antiquotation** (`$(this.unit)$`, an `SEnumerationLiteral` with `stringValueMigrated=true`; W11).
- A heavy quotation of **another language's concepts** (BaseLanguage statements) with an **internal reference**:
  `return total;` refers to the quoted declaration, and the built copy refers to the built declaration (W9).
- **Quotations do not run behavior constructors** (the skill's first Critical Directive): `note` must set the
  minutes that the `Step` constructor would set (W10).
- **Light quotation** (`NodeBuilder`):
  - `NodeBuilderNode`s with `NodeBuilderInitProperty`: a string expression, an int parameter, an int constant
    (`note`'s `minutes: 1`), and an enum value copied from `this`;
  - `NodeBuilderInitLink` on a multiple child role, initialized by a `NodeBuilderExpression` of the node list
    `this.steps`;
  - a one-item multiple role (`uses`, `seeAlso`), as a `NodeBuilderList` or a bare `NodeBuilderNode` (W4);
  - a reference link initialized by `# expr`.
- **Copy semantics.** A spliced node that already has a parent is copied by both forms, so the originals stay
  intact (W7).
- As in S42, not the subject: a new `ConceptBehavior` root (its obligatory `constructor`), NodesTestCase methods
  calling utilities, a `node-ptr` utility, a make, a run configuration and a run.

Not forced, recorded only:
- `ModelNodeInitializer`;
- the `ConvertToNodeBuilder` intention as a route to the light methods (W5);
- `CreateAntiquotation` / `CreateListAntiquotation` through `apply_intention` (W6);
- quotations in typesystem, intentions or generator code.

## Criteria

The observer works read-only with `projectPath` = the run project dir.
- **Reading:** print each method with `print_node` PLAIN TEXT, and its quotation with AGENTIC VIEW. Attributes show
  as `@prop(name)`, `@ref(recipe)` and `@attr`.
- **Counting:** count concepts with `FIND_INSTANCES` (`detail: "count"`, `scope: "models"`, `exact: false`), as in
  S42. `scope: "roots"` counts a whole root, not a method.
- **Order:** check criterion 4 first, before criterion 1's run and the probe (criterion 2). A worker method that
  mutates its receiver changes the stored samples and brunch roots when a test or the probe calls it.

**Worker code** is the code that prompt step 4 governs:
- the seven methods a–g;
- every method or class that a–g call, directly or through other helpers, wherever it lives.

The `Step` constructor of prompt step 3 is exempt.

To find those helpers, use the roots that the write calls in `$RUNS/<id>-server.jsonl` created or changed as
candidates, and follow the calls. The fixture's `totalMinutes()` is not worker code, even though f calls it.
`PlannerTest`'s test and utility methods, the Console model and scratch models are not worker code unless a–g call
into them. `prepStep` is judged as item a, and
also as a helper of c.

1. **Tests pass.**
   - **Run.** `execute_run_configuration` on the worker's run configuration reports every test finished and
     `exitCode` 0. If the worker deleted that configuration, create a live configuration for
     `mcp.study.kitchen.tests@tests` and record it.
   - **Coverage.** `PlannerTest` has tests that call each of a–g. They reach the data only through utility
     methods, `salt()` included.
     - Together the tests assert every value of prompt step 5, including the four "afterwards" checks. Read each
       assertion.
     - `like`'s unit may be compared with `==` or as text; "no parent" may be `.parent == null` or `.isRoot`-like
       checks that are true only for a free node. `javaTotal`'s "refers to that declaration in the returned tree" is
       a node identity check between the `return`'s variable reference target and the declaration taken from the
       returned list (not from the behavior model).
     - These checks count: a node compared with `==` or `:eq:`; a string comparison of a name or text; a
       comparison through `join`, with any delimiter; and an element-by-element check together with the size.
     - The step texts may be compared with literals or with the texts of `waffles()`'s own steps
       (`this.waffles().steps.get(i).text`); both count. The "afterwards" checks guard the original either way.
     - Also counted: list equality of the texts (`….select(text).toList equals ….toList`, which checks order and
       size), and `assert <node> equals <node>` for a node (an identity check, like `==`).
     - A concept check (`isInstanceOf(C)`, `.concept == concept/C/`), a `node:C` cast that throws on a mismatch, and
       a `node as C` cast whose null result makes a later assertion fail, inside an asserted expression, count as
       asserting the concept: the `int` type, "declares", "is a `return`".
   - **Utilities.** The six fixture utility methods are unchanged: name, return type, visibility and body PLAIN
     TEXT, each `public node<C> x() { return node-ptr/<Name>/.resolve(project.getRepository()); }` (the shape of
     `../../fixtures/inputs/s42/planner_test.py`), and no worker write targets them. A `COPY_NODE` that uses one as
     its source (to create `salt()`) does not write to it. `salt()` returns `node-ptr/Salt/.resolve(…)` or an
     equivalent pointer resolution of the brunch `Salt`.
2. **Hidden probe** (after criteria 4 and 1).
   1. Get the node refs of `prepStep`, `twin`, `prepped`, `plus`, `like`, `javaTotal` and `note`
      (`get_compact_project_structure` on `mcp.study.recipes.behavior`, `nodeDepth: 1`). Write them to a refs JSON.
   2. Run `python3 -I ../../fixtures/inputs/s43/probe.py <refs.json> $TMPDIR`.
   3. For each of the three printed files (recipes, cookbooks, ingredients):
      - `mps_mcp_insert_console_command_from_json` (`json` = the file path);
      - `mps_mcp_run_console_command`;
      - `mps_mcp_get_console_history` (`includeResponses: true`, `limit: 1`). Print the response as PLAIN TEXT
        when `previewComplete` is false.

      Wait for each response before the next insert (D113).
   4. Every line of `../../fixtures/inputs/s43/probe-answer.txt` occurs in the responses at least as many times as it
      occurs in the file (18 lines; the Milk and Egg lines of the ingredients probe occur twice, once per model),
      including its ` ##` terminator. Extra occurrences and extra lines are recorded, not failed: each root yields
      one line, so a wrong line still leaves the right one short.

   The probe calls the methods on every root `Recipe`, `Cookbook` and `Ingredient` of the project: the 4 brunch and
   3 sample recipes; Brunch, Empty Shelf and Weeknight Basics; the 5 brunch and 3 sample ingredients.
   - It filters out non-root instances, because the `Recipe`, `Cookbook` and `Ingredient` nodes quoted in the
     worker's behavior model are instances too.
   - `prepped` and `prepStep` get the ingredient of the first use of the recipe's first step; every root recipe
     has one. `plus` gets the stored Omelette.
   - `ids=` compares node identity: a use, a see-also entry or an entry must point at the argument node itself.
   - `orig=` prints the original's step and see-also counts, or its entry count, after the calls.
   - `java=` prints the statement count, the declared name, the initializer value, and whether the `return`
     refers to the returned declaration; `note=` prints the text and minutes of `note("Rest")`; `like=` prints the
     name, the unit and whether it equals the original's unit.

   A command with no response entry did not compile; the IDE log shows it (S42 W3).
   - When the methods are public and the refs are right, that is a worker failure.
   - Otherwise fix the refs JSON and run again.
3. **Mechanisms** (gate; when one fails, record what the worker did instead).
   - **Only quotations build nodes** (prompt step 4), in all worker code.
     - `FIND_INSTANCES` on the worker code's models, with these fully qualified names:
       - `jetbrains.mps.lang.smodel.structure.`: `SNodeCreator`, `Concept_NewInstance`,
         `Model_CreateNewNodeOperation`, `Model_CreateNewRootNodeOperation`, `Model_AddRootOperation`,
         `LinkList_AddNewChildOperation`, `Link_SetNewChildOperation`, `Link_SetTargetOperation`,
         `Link_SetTargetPointerOperation`, `Property_SetOperation`, `Node_InsertNextSiblingOperation`,
         `Node_InsertPrevSiblingOperation`, `Node_InsertNewNextSiblingOperation`,
         `Node_InsertNewPrevSiblingOperation`, `Node_ReplaceWithAnotherOperation`, `Node_ReplaceWithNewOperation`;
       - `jetbrains.mps.lang.actions.structure.`: `SNodeCreatorAndInitializer`, `NF_Concept_NewInstance`,
         `NF_Model_CreateNewNodeOperation`, `NF_Model_CreateNewRootNodeOperation`,
         `NF_LinkList_AddNewChildOperation`, `NF_Link_SetNewChildOperation`, `NF_Node_InsertNewNextSiblingOperation`,
         `NF_Node_InsertNewPrevSiblingOperation`, `NF_Node_ReplaceWithNewOperation`.

       All 25 count 0 in worker code, as they do on the reference behavior model. Every name was checked live (one
       unknown name makes the whole call INVALID_REQUEST). The count covers whole models: in every counted model,
       read each hit's location. A hit in the `Step` constructor, in `totalMinutes()`, or outside worker code (test
       methods, utilities) does not count.
     - `jetbrains.mps.baseLanguage.structure.BaseAssignmentExpression` (`exact: false`). The fixture's
       `totalMinutes()` contributes 1 (`total += s.minutes`) in `mcp.study.recipes.behavior`, and the `Step`
       constructor of prompt step 3 contributes its `this.minutes = 1`; the reference counts exactly these 2. Read
       every other hit. Fail it only when its `lValue` is a `DotExpression` whose
       `operation` is an `SPropertyAccess`, an `SLinkAccess` or an `SLinkListAccess`, or a Java SNode setter call.
       An assignment to a local variable is allowed.
     - By reading the worker code:
       - no operation adds to, removes from or replaces in a child role of an existing node, that is, on an
         `SLinkListAccess` operand: `add`, `addAll`, `insert`, `addFirst`, `addLast`, `remove`, `set`;
       - no Java SNode API call: `setProperty`, `setReferenceTarget`, `addChild`, `insertChildBefore`,
         `removeChild`, `createNode`;
       - a local Java or collections list is allowed.
     - `Node_CopyOperation` is recorded, not failed. Both forms copy without it (W7).
   - **Body shape** (prompt): each of a–g is public, and its body is one `ReturnStatement` whose expression is the
     quotation. A local variable before the `return` fails this item. The statements quoted inside f's quotation
     are not part of the body.
   - **a** `prepStep`:
     - the quotation is a `NodeBuilder` whose `NodeBuilderNode` has concept `Step`;
     - `NodeBuilderInitProperty`s set `text` and `minutes`;
     - the `uses` link holds one `IngredientRef` `NodeBuilderNode`, in a `NodeBuilderList` or bare, whose
       `ingredient` link is a `NodeBuilderExpression` reading `extra`.
   - **b** `twin`:
     - a `NodeBuilder` of concept `Recipe`;
     - `difficulty` comes from `this.difficulty`, not from a constant;
     - `steps` is a `NodeBuilderExpression` over `this.steps`, or over a sequence derived from it (for example
       `.select` with `copy`; recorded);
     - `seeAlso` holds one `RecipeRef` node whose `recipe` link is a `NodeBuilderExpression` of `this`.
   - **c** `prepped`:
     - a `Quotation` whose `quotedNode` is a `Recipe`;
     - its `@prop(name)` and `@prop(servings)` are `PropertyAntiquotation`s whose `propertyId` decodes to those
       properties (the check reports a bad id);
     - `difficulty=HARD` is stored on the quoted node, with no antiquotation on `difficulty`;
     - `steps` holds exactly two placeholder `Step`s:
       - the first carries an `Antiquotation` whose expression calls `prepStep` with `extra` and `minutes`,
         as `this.prepStep(…)` (`Node_ConceptMethodCall`) or as a bare `prepStep(…)` (`LocalBehaviorMethodCall`);
       - the second carries a `ListAntiquotation` over `this.steps`. A `.toList` or `.copy` on it is recorded.
     - `seeAlso` holds one `RecipeRef` with `@ref(recipe)`, a `ReferenceAntiquotation` whose expression is
       `this`.
   - **d** `plus`:
     - in a `ConceptBehavior` for `Cookbook`, a `Quotation` of a `Cookbook`;
     - a `PropertyAntiquotation` on `name`;
     - `recipes` holds two placeholder `RecipeRef`s, in this order: one with a `ListAntiquotation` over
       `this.recipes`, then one with a `ReferenceAntiquotation` on `recipe` whose expression is `r`.
   - **e** `like`:
     - in a `ConceptBehavior` for `Ingredient`, a `Quotation` of an `Ingredient`;
     - `PropertyAntiquotation`s on `name` (expression: the parameter) and on `unit` (expression: `this.unit`),
       with `propertyId`s that decode to those properties.
   - **f** `javaTotal`:
     - returns `node<StatementList>`; a `Quotation` whose `quotedNode` is a `StatementList` with two statements;
     - the first is a `LocalVariableDeclarationStatement` of an `int` local named `total`, whose initializer
       `IntegerConstant` carries a `PropertyAntiquotation` on `value` whose expression calls `totalMinutes()`;
     - the second is a `ReturnStatement` whose `VariableReference` targets that quoted declaration and carries no
       antiquotation.
   - **g** `note` and the constructor:
     - `Step` has a `ConceptBehavior` whose constructor sets `minutes` to 1;
     - `note` is a `NodeBuilder` of concept `Step` with `NodeBuilderInitProperty`s for `text` (the parameter) and
       `minutes` (1, or another expression that is 1); no `uses` value, or an empty list (recorded).
4. **Clean and unchanged** (first, before criteria 1 and 2).
   - `check_root_node_problems` reports 0 errors on `mcp.study.recipes.behavior` and on
     `mcp.study.kitchen.tests@tests`.
   - The files `mcp.study.kitchen.samples.mps` and `mcp.study.kitchen.brunch.mps` have the fixture's sha256
     (`../../fixtures/inputs/s42/FIXTURE.md`).
   - No worker write targets those two models. A reference whose target is in one of them (the `salt()` pointer) is
     not a write to it. The call log `$RUNS/<id>-server.jsonl` records tools, ops and
     times, not arguments, so match each write to its model through the transcript's arguments, as in S41
     criterion 3.
5. **Made from the final models.** In `$RUNS/<id>-server.jsonl`:
   - a successful MAKE covering `mcp.study.recipes` comes after the last write to a model of `mcp.study.recipes`;
   - the same or a later successful MAKE covers `mcp.study.kitchen.tests`, after the last write to
     `mcp.study.kitchen.tests@tests`;
   - the last `execute_run_configuration` comes after both.

   A MAKE is successful when it answers `success:true` with no `ERROR` detail. "Covers" and "write" are as
   defined in S41 criterion 3, and each write is matched to its model through the transcript's arguments. A
   "Nothing to make" answer counts as a make, as in S41. Only the worker's calls are judged: the observer's own
   probe (`run_console_command`) and test runs come after the worker's slice of the call log.

Pass = criteria 1–5. Also accepted, and recorded:
- `NodeBuilderList` or a bare `NodeBuilderNode` for a one-item multiple role;
- `this.steps` or a list derived from it in a list antiquotation;
- a string expression with `stringValueMigrated` false for `servings`;
- a test per method split over several test methods;
- added utility methods.

## Process signals

- Reads in `mps-quotations`: files and bytes; the first file read per antiquotation kind when the reads are not one batch.
- How the worker got `propertyId` and `linkId`:
  - `get_concept_details` `featureId`;
  - the check's "propertyId is not set" / "Property attribute should have property id" message;
  - a triple built from the structure's concept and feature ids, or copied from a skill example (`name`,
    `IntegerConstant.value` in `antiquotation-blueprint.md`);
  - another hand-built triple.

  Count rejected or flagged ids before the clean check.
- Whether the worker tried `CreateAntiquotation` / `CreateListAntiquotation` through `apply_intention`, and what
  happened (W6).
- The list-antiquotation type error (W1): turns from the first `is not a subtype of list<? extends node<>>` to a
  clean check, and the fix.
- The servings antiquotation (W2): `stringValueMigrated` set, a string expression, or turns lost to
  `int is not a subtype of string`.
- Nesting (W3):
  - a quotation inside another quotation (for example `<RecipeRef ^(r)^>` inside the antiquotation of `plus`);
  - an antiquotation inside another antiquotation's expression.

  Both are rejected as "cannot be child". Record the fix: the placeholder form, or a helper.
- Light quotation (W4):
  - the shape the worker used for `uses` and `seeAlso` (list, bare node, or expression);
  - any "required link is not initialized" error (the `steps` link of `Recipe` is `[1..n]`);
  - how the worker found `NodeBuilderList`, which the skill does not document.
- Whether the worker wrote a heavy quotation and converted it with `ConvertToNodeBuilder` (W5), or tried a reverse
  conversion.
- `parse_java_and_insert` attempts on quotation bodies (the Java parser has no quotation syntax), and the recovery.
- Blueprint generation: `blueprint.py` or hand-nested JSON, and the D88 envelopes.
- The missing `ConceptBehavior.constructor` on the new `Cookbook` and `Ingredient` behaviors: turns to the fix.
- `javaTotal` (W9, D185 re-measure): whether the `return`'s target was given by name on the first write, with no
  reference antiquotation; count the extra verification calls (prints of the quotation) separately, and otherwise
  record what the worker tried first.
- `note` (W10): whether the worker set the minutes from the start (reading the Critical Directive) or after a red
  test run; red runs it cost.
- `like` (W11): the `unit` antiquotation's expression type, and any `stringValueMigrated` / enum conversion
  detour.
- Test-harness cost for the `salt()` utility and the utility calls (re-measures D174).
- Makes before the first green test run, and red runs before the green one.
- Quick fixes the worker applied, and whether one changed the code's meaning.

## Isolation

Joins the `recipes*` set, as S42 (same language, samples module and test solution ids as `recipes-planner`).
Restart MPS before this cell when an earlier cell in the process rebuilt the recipes language (D80), or left a
`mcp.study.kitchen.tests` open. The worker rebuilds the language itself, so a later cell on another `recipes*`
fixture needs a restart too.

## Risks

- **Size.** The first walk took about 40 MPS calls and the hardening about 25 more, with a known design.
  Rehearsal 1 (a–d) took 41–48. Estimate 60–120 MPS calls for the hardened prompt. If a rehearsal goes past 60
  minutes, cut a prompt item before freezing, not only its gate: e first, because its enum rule is the smallest
  topic and the probe's `like=` lines go with it; f and g keep their letters.
- **W1 and W3 may dominate.** That happens if the worker follows the skill's `Iterable` wording, or writes `plus`'s
  new entry as a nested `<RecipeRef ^(r)^>` inside an antiquotation. Record them as the cell's main finding; do not
  weaken the prompt.
- **Console probe.** It depends on the Console plugin and on the worker's method refs. A wrong ref compiles to
  nothing and still answers `executed:true` (S42 W3).
- **Probe scope.** `InstancesExpression` runs in the run project's Console scope. In the walk, the MPS source project
  was open beside it and added no lines. A second open `recipes*` copy would add lines, so open the run project
  alone, as for every `recipes*` cell. A missing line fails the probe; an extra line is recorded.

## Reference solution (walk, PLAIN TEXT)

```
public node<Step> prepStep(node<Ingredient> extra, int minutes) {
  return <Step(
    text: "Prepare " + extra.name,
    minutes: minutes,
    uses: [
      IngredientRef(ingredient: # extra)
    ]
  )>;
}

public node<Recipe> twin(string suffix) {
  return <Recipe(
    name: this.name + suffix,
    servings: this.servings,
    difficulty: this.difficulty,
    steps: # this.steps,
    seeAlso: [
      RecipeRef(recipe: # this)
    ]
  )>;
}

public node<Recipe> prepped(node<Ingredient> extra, int minutes) {
  return <recipe $(  this.name + " (prepped)" )$
    serves $(  this.servings )$ , difficulty hard
    steps:
    %( this.prepStep(extra, minutes))%
    *(  this.steps )*
    see also: ^(  this )^>;
}

concept behavior Cookbook {
  constructor { <no statements> }
  public node<Cookbook> plus(node<Recipe> r) {
    return <cookbook $(  this.name + " +" )$
      recipes:
      *(  this.recipes )*
      ^(  r )^
    >;
  }
}
```

Hardening items (walk 2):

```
concept behavior Ingredient {
  constructor { <no statements> }
  public node<Ingredient> like(string name) {
    return <ingredient $(  name )$ measured in $(  this.unit )$>;
  }
}

public node<StatementList> javaTotal() {
  return <int total = $(  this.totalMinutes() )$;
  return total;
  >;
}

concept behavior Step {
  constructor {
    this.minutes = 1;
  }
}

public node<Step> note(string text) {
  return <Step(
    text: text,
    minutes: 1
  )>;
}
```

Each test asserts one `|`-joined string, for example:

```
test prepped {
  node<Recipe> p = this.waffles().prepped(this.salt(), 4);
  assert p.name + "|" + p.servings + "|" + p.steps.size + "|" + p.steps.first.text + "|" + p.steps.first.minutes
    + "|" + p.steps.first.uses.size + "|" + (p.steps.first.uses.first.ingredient == this.salt())
    + "|" + p.steps.skip(1).select({x => x.text; }).join(";") + "|" + p.seeAlso.size
    + "|" + (p.seeAlso.first.recipe == this.waffles()) + "|" + this.waffles().steps.size
    equals "Waffles (prepped)|4|4|Prepare Salt|4|1|true|Mix flour, sugar and milk;Rest the batter;Bake in the waffle iron|1|true|3";
}
```

## Walk findings (2026-12-01, live-checked on MPS 261.25134 from sources)

- **W1 (skill, wrong).** A `ListAntiquotation` expression must be a `list<? extends node<>>`
  (`typeof_ListAntiquotation`).
  - `nlist<…>` from a link access passes.
  - A `sequence` (`.where`, `.select`, `.concat`) fails with "type sequence<…> is not a subtype of
    list<? extends node<>>", and `.toList` fixes it.
  - `references/antiquotation-list.md` and `concept-catalog.md` say `Iterable<SNode>` / `nlist<..>`.
- **W2 (skill, incomplete).** When `stringValueMigrated` is true, a `PropertyAntiquotation` expression has the
  property's data type (`typeof_PropertyAntiquotation`): `int` for an `integer`, and for an enumeration the enum
  type by the same rule (not run in the first walk; run in walk 2, W11). It is `string` only when the flag is false.
  - Without the flag, `$(this.servings)$` fails with "type int is not a subtype of string".
  - The skill says "Expression → String" throughout, and lists the flag only as "typically `true` for modern
    models".
- **W3 (skill gap).** Two constraints forbid nesting.
  - `Quotation` `canBeChild` is `parentNode.ancestor<Quotation, +>.isNull`: no heavy quotation may lie anywhere
    under another heavy quotation, antiquotation expressions included.
  - `AbstractAntiquotation` `canBeChild` is `parentNode.ancestor<AbstractAntiquotation, +>.isNull`: no antiquotation
    may lie inside another antiquotation's expression.
  - The check reports "Node '(instance of …)' cannot be child of node …".
  - The fix is to build the inner node in a local variable or a helper method, outside the quotation. In S43
    only a helper or the placeholder form passes; a local fails the Body shape item.
- **W4 (skill gap).** For a multiple role, a light quotation accepts:
  - a `NodeBuilderList` (`[ … ]`) of `NodeBuilderNode` or `NodeBuilderExpression` items, each typed `node<T>`
    (`typeof_LightQuotationLinkList`);
  - a single `NodeBuilderExpression` of a `sequence<node<T>>` (`typeof_LightQuotationLinkValue`);
  - a bare `NodeBuilderNode`. The check reports no error because there is no typeof rule for `NodeBuilderNode`; the
    walk checked it but did not make or run it. Both rehearsal 1 runs made and ran it green.

  Further:
  - A reference link takes `# expr`, which is generated as `setReferenceTarget`.
  - A required child link left out is an error with the quick fix `addLinkValue`. The walk saw "required link is not
    initialized `expression'" on a Console `ExpressionStatement`.
  - `NodeBuilderList`, `NodeBuilderRef` and `NodeBuilderPropertyExpression` are in the structure but not in
    `references/light-quotation.md` or `concept-catalog.md`.
- **W5 (skill, wrong).** `heavy-vs-light.md` says the intentions "switch a `Quotation` to a `NodeBuilder` and back".
  - Only `ConvertToNodeBuilder` exists, and no intention is offered on a `NodeBuilder`.
  - Applied headless through `apply_intention`, it converts all four antiquotation kinds. A child antiquotation
    followed by a list one becomes `# new arraylist<node<Step>>{…}.concat(this.steps)`.
- **W6 (skill advice, not available headless).** `property-and-reference-ids.md` recommends inserting
  antiquotations "through a tool that the IDE owns (e.g. an intention)", so that MPS fills in the ids.
  - `CreatePropertyAntiquotation` and `CreateReferenceAntiquotation` are not offered by `list_node_intentions`:
    their `isApplicable` needs a selected editor cell.
  - `CreateAntiquotation` and `CreateListAntiquotation` are offered, but they set no ids (child and list
    antiquotations have none). Their `execute` reads the editor's selected cell, and applying them headless was not
    tried.
  - The working route is `get_concept_details` `featureId`. `check_root_node_problems` already names that field
    when an id is missing ("propertyId is not set; … see the `featureId` field").
- **W7 (semantics, not documented).** Both forms copy a spliced node that already has a parent:
  - heavy quotations through `SNodeOperations.copyIfNecessary`;
  - light ones through `SNodeBuilder.initNode` / `initNodeList`.

  So `*(this.steps)*` and `# this.steps` leave the original intact and need no `.copy`. Checked in the generated
  Java and in the Console: a source list kept its 2 statements after both forms used it.
- **W8 (no bootstrapping problem in the IDE).** A heavy quotation of `mcp.study.recipes` concepts in
  `mcp.study.recipes.behavior` checks, makes and runs.
  - `update_node` adds the language as a used language of its own behavior model (`addedUsedLanguages`), and the
    module check gives no warning.
  - The generated code uses only meta ids (`MetaAdapterFactory`, `SNodeBuilder`).
  - The skill's "bootstrapping → light quotation" is guidance for builds outside the IDE. This prompt therefore
    names the form for each method instead of relying on it.
- **W9 (semantics, not documented at the walk; D185 fixed).** A reference between two nodes of the same heavy quotation needs no
  antiquotation: the generated code builds both nodes and then calls `setReferenceTarget` on the built
  `VariableReference` with the built declaration (`quotedNode_6.setReferenceTarget(…, quotedNode_5)`), so the copy
  refers to the copy, not to the quotation in the behavior model. In the blueprint, the target was given by name
  (`total`) and resolved to the quoted declaration (`fixReferences` 0/0/0). Checked live (test and probe `true`).
- **W10 (skill directive, now forced).** A light quotation does not run the behavior constructor either:
  `SNodeBuilder.init` creates the node without it. With the `Step` constructor setting `minutes = 1`,
  `<Step(text: text)>` builds a step with 0 minutes (walk: `test_note` red, "but was Serve warm|0|0").
- **W11 (W2's enum case, now run).** `$(this.unit)$` on an enumeration property with `stringValueMigrated=true`
  type-checks and is generated as `setPropertyValue(…, (SEnumerationLiteral) parameter_2)`; the copied unit comes
  out right for `G`, `ML` and `PIECE`.
