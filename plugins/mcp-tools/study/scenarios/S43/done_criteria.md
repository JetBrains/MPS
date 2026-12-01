# S43 done criteria — Kitchen builders: heavy and light quotations

**Status: draft 3, 2026-12-01**, for coverage gap G2 (`../../instructions/defects.md`). Not rehearsed, not frozen.
- Observer walk on the fixture copy `~/MPSProjects/mcp-study/workspace/G2-walk-20261201T111715` (`recipes-planner`,
  sha256 `c54e48ba…` checked before extraction), MPS 261.25134 from sources.
  - The reference solution below checks clean and makes. Its first write lacked only the obligatory
    `ConceptBehavior.constructor`.
  - Its 4 tests assert every value of prompt step 4 and pass.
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
- **Before rehearsal (decision pending):** file W1–W6 as defects and correct `mps-quotations`, as S42 did with D171
  and D172. Or rehearse on the uncorrected skill first, to measure the baseline cost of W1–W6, and correct after.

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
- A **constant enum property** inside a heavy quotation (`difficulty=HARD`).
- **Light quotation** (`NodeBuilder`):
  - `NodeBuilderNode`s with `NodeBuilderInitProperty`: a string expression, an int parameter, and an enum value
    copied from `this`;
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
- the rule that a quotation does not run the behavior constructor (both fixture constructors are empty);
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

**Worker code** is the code that prompt step 3 governs:
- the four methods a–d;
- every method or class that a–d call, directly or through other helpers, wherever it lives.

To find those helpers, use the roots that the write calls in `$RUNS/<id>-server.jsonl` created or changed as
candidates, and follow the calls. The fixture's `totalMinutes()`, `PlannerTest`'s test and utility methods, the
Console model and scratch models are not worker code unless a–d call into them. `prepStep` is judged as item a, and
also as a helper of c.

1. **Tests pass.**
   - **Run.** `execute_run_configuration` on the worker's run configuration reports every test finished and
     `exitCode` 0. If the worker deleted that configuration, create a live configuration for
     `mcp.study.kitchen.tests@tests` and record it.
   - **Coverage.** `PlannerTest` has tests that call each of a–d. They reach the data only through utility
     methods, `salt()` included.
     - Together the tests assert every value of prompt step 4, including the three "afterwards" checks. Read each
       assertion.
     - These checks count: a node compared with `==` or `:eq:`; a string comparison of a name or text; a
       comparison through `join`, with any delimiter; and an element-by-element check together with the size.
   - **Utilities.** The six fixture utility methods are unchanged: name, return type, visibility and body PLAIN
     TEXT. `salt()` returns `node-ptr/Salt/.resolve(…)` or an equivalent pointer resolution of the brunch `Salt`.
2. **Hidden probe** (after criteria 4 and 1).
   1. Get the node refs of `prepStep`, `twin`, `prepped` and `plus` (`get_compact_project_structure` on
      `mcp.study.recipes.behavior`, `nodeDepth: 1`). Write them to a refs JSON.
   2. Run `python3 -I ../../fixtures/inputs/s43/probe.py <refs.json> $TMPDIR`.
   3. For each of the two printed files:
      - `mps_mcp_insert_console_command_from_json`;
      - `mps_mcp_run_console_command`;
      - `mps_mcp_get_console_history` (`includeResponses: true`, `limit: 1`). Print the response as PLAIN TEXT
        when `previewComplete` is false.

      Wait for each response before the next insert (D113).
   4. Every line of `../../fixtures/inputs/s43/probe-answer.txt` occurs exactly once in the responses, including its
      ` ##` terminator.

   The probe calls the methods on every root `Recipe` and `Cookbook` of the project: the 4 brunch and 3 sample
   recipes, and Brunch, Empty Shelf and Weeknight Basics.
   - It filters out non-root instances, because the `Recipe` and `Cookbook` nodes quoted in the worker's behavior
     model are instances too.
   - `prepped` and `prepStep` get the ingredient of the first use of the recipe's first step; every root recipe
     has one. `plus` gets the stored Omelette.
   - `ids=` compares node identity: a use, a see-also entry or an entry must point at the argument node itself.
   - `orig=` prints the original's step and see-also counts, or its entry count, after the calls.

   A command with no response entry did not compile; the IDE log shows it (S42 W3).
   - When the methods are public and the refs are right, that is a worker failure.
   - Otherwise fix the refs JSON and run again.
3. **Mechanisms** (gate; when one fails, record what the worker did instead).
   - **Only quotations build nodes** (prompt step 3), in all worker code.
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
       unknown name makes the whole call INVALID_REQUEST). The count covers whole models: when a helper lives in
       `mcp.study.kitchen.tests@tests`, read each hit's location, and do not count a hit outside worker code (test
       methods, utilities).
     - `jetbrains.mps.baseLanguage.structure.BaseAssignmentExpression` (`exact: false`). The fixture's
       `totalMinutes()` contributes 1 (`total += s.minutes`) in `mcp.study.recipes.behavior`; the reference counts
       exactly that 1. Read every other hit. Fail it only when its `lValue` is a `DotExpression` whose
       `operation` is an `SPropertyAccess`, an `SLinkAccess` or an `SLinkListAccess`, or a Java SNode setter call.
       An assignment to a local variable is allowed.
     - By reading the worker code:
       - no operation adds to, removes from or replaces in a child role of an existing node, that is, on an
         `SLinkListAccess` operand: `add`, `addAll`, `insert`, `addFirst`, `addLast`, `remove`, `set`;
       - no Java SNode API call: `setProperty`, `setReferenceTarget`, `addChild`, `insertChildBefore`,
         `removeChild`, `createNode`;
       - a local Java or collections list is allowed.
     - `Node_CopyOperation` is recorded, not failed. Both forms copy without it (W7).
   - **Body shape** (prompt): each of a–d is public, and its body is one `ReturnStatement` whose expression is the
     quotation. A local variable before the `return` fails this item.
   - **a** `prepStep`:
     - the quotation is a `NodeBuilder` whose `NodeBuilderNode` has concept `Step`;
     - `NodeBuilderInitProperty`s set `text` and `minutes`;
     - the `uses` link holds one `IngredientRef` `NodeBuilderNode`, in a `NodeBuilderList` or bare, whose
       `ingredient` link is a `NodeBuilderExpression` reading `extra`.
   - **b** `twin`:
     - a `NodeBuilder` of concept `Recipe`;
     - `difficulty` comes from `this.difficulty`, not from a constant;
     - `steps` is a `NodeBuilderExpression` over `this.steps`, or over a list derived from it (`.select` with
       `copy`, `.toList`; recorded);
     - `seeAlso` holds one `RecipeRef` node whose `recipe` link is a `NodeBuilderExpression` of `this`.
   - **c** `prepped`:
     - a `Quotation` whose `quotedNode` is a `Recipe`;
     - its `@prop(name)` and `@prop(servings)` are `PropertyAntiquotation`s whose `propertyId` decodes to those
       properties (the check reports a bad id);
     - `difficulty=HARD` is stored on the quoted node, with no antiquotation on `difficulty`;
     - `steps` holds exactly two placeholder `Step`s:
       - the first carries an `Antiquotation` whose expression calls `prepStep` with `extra` and `minutes`;
       - the second carries a `ListAntiquotation` over `this.steps`. A `.toList` or `.copy` on it is recorded.
     - `seeAlso` holds one `RecipeRef` with `@ref(recipe)`, a `ReferenceAntiquotation` whose expression is
       `this`.
   - **d** `plus`:
     - in a `ConceptBehavior` for `Cookbook`, a `Quotation` of a `Cookbook`;
     - a `PropertyAntiquotation` on `name`;
     - `recipes` holds two placeholder `RecipeRef`s, in this order: one with a `ListAntiquotation` over
       `this.recipes`, then one with a `ReferenceAntiquotation` on `recipe` whose expression is `r`.
4. **Clean and unchanged** (first, before criteria 1 and 2).
   - `check_root_node_problems` reports 0 errors on `mcp.study.recipes.behavior` and on
     `mcp.study.kitchen.tests@tests`.
   - The files `mcp.study.kitchen.samples.mps` and `mcp.study.kitchen.brunch.mps` have the fixture's sha256
     (`../../fixtures/inputs/s42/FIXTURE.md`).
   - No write in `$RUNS/<id>-server.jsonl` targets those two models.
5. **Made from the final models.** In `$RUNS/<id>-server.jsonl`:
   - a successful MAKE covering `mcp.study.recipes` comes after the last write to a model of `mcp.study.recipes`;
   - the same or a later successful MAKE covers `mcp.study.kitchen.tests`, after the last write to
     `mcp.study.kitchen.tests@tests`;
   - the last `execute_run_configuration` comes after both.

   A MAKE is successful when it answers `success:true` with no `ERROR` detail. "Covers", "write" and "Nothing to
   make" are as defined in S41 criterion 3.

Pass = criteria 1–5. Also accepted, and recorded:
- `NodeBuilderList` or a bare `NodeBuilderNode` for a one-item multiple role;
- `this.steps` or a list derived from it in a list antiquotation;
- a string expression with `stringValueMigrated` false for `servings`;
- a test per method split over several test methods;
- added utility methods.

## Process signals

- Reads in `mps-quotations`: files, bytes, and the first file read per antiquotation kind.
- How the worker got `propertyId` and `linkId`:
  - `get_concept_details` `featureId`;
  - the check's "propertyId is not set" / "Property attribute should have property id" message;
  - a hand-built triple.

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
- The missing `ConceptBehavior.constructor` on the new `Cookbook` behavior: turns to the fix.
- Test-harness cost for the `salt()` utility and the utility calls (re-measures D174).
- Makes before the first green test run, and red runs before the green one.
- Quick fixes the worker applied, and whether one changed the code's meaning.

## Isolation

Joins the `recipes*` set, as S42 (same language, samples module and test solution ids as `recipes-planner`).
Restart MPS before this cell when an earlier cell in the process rebuilt the recipes language (D80), or left a
`mcp.study.kitchen.tests` open. The worker rebuilds the language itself, so a later cell on another `recipes*`
fixture needs a restart too.

## Risks

- **Size.** The walk took about 40 MPS calls with a known design. Estimate 40–90 MPS calls for a worker. The ids
  (W2, W6) and W1 are the likely cost.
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
  type by the same rule (the enum case was not run in the walk). It is `string` only when the flag is false.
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
    walk checked it but did not make or run it.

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
