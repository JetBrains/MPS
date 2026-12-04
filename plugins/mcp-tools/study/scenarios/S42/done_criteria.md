# S42 done criteria — Kitchen planner: behavior queries in collections and closures

**Status: frozen 2026-12-01** (draft 4, hardened; prompt sha256 `52e856da7fee62de34586842185e1c9490bf8d1df6dd0dc80fc21237bc5eb964`), for coverage gap G3, now closed (`../../instructions/defects-archive.md`).
- Observer walk for drafts 1–3 on the fixture candidate `G3-walk-20261201T053224`: the reference solution (below)
  checks clean, makes, and passes the 7 tests in about 45 MPS calls by an observer who knew the design.
- A discrimination check, `alsoSortBy` flipped to ascending, turned `test_quickest` red with the expected message.
- Review round 1 (subagent) found 5 majors and 12 minors and nits; round 2 found 2 majors (the worker-code scope
  swept in test code; gate a missed dedup by a set) and 5 minors and nits; round 3 settled. All are folded in.
- The skill was corrected for W1 and W2 before the rehearsal (D171, D172, 2026-12-01), as S41's was for D164–D168.
  W3 is D173, a server fix in progress.
- Rehearsal 1 (2026-12-01, `~/MPSProjects/mcp-study/runs-s42`, effort medium, `skillsSha256 37b2ddac…`, prompt
  sha256 `4fd1a0d7…`): both runs PASS 5/5, with the same design.
  - `S42-opus-1`: 66 tool steps, 45 MPS calls, about 5 min; no MPS restart before it.
  - `S42-sonnet-1`: 85 tool steps, 59 MPS calls, about 6 min; after a restart.
  - No red test run, no `SortByOperation` lookup (D171 held), and W2 never appeared: both read the D172 note and typed
    their test closures from the start.
  - The only real cost was test-harness work (D174): opus sent 7 `SimpleNodeTest` inserts with a `visibility`
    role; sonnet spent about 40 steps finding how to call a NodesTestCase utility method.
  - Clarified after opus: `isEmpty` counts for empty results, and FIND_INSTANCES needs `scope:"models"`.
- **Hardened after rehearsal 1** (the user chose hardening over freezing): four items were added.
  - 1h: a comparator `sort`.
  - 1i: a method that returns a closure, used by `pick` in the tests.
  - 2j: a recursive local closure through bare `invoke`.
  - 2k: `stop` in a `selectMany`.

  The walk added the four methods and four tests to the reference solution. All check clean on the first write
  and make, and the 11 tests pass. The returned closure's inferred parameter and the comparator's inferred
  parameters type-check; the recursive closure has typed parameters. Rehearsal 1's numbers are for the 7-item
  prompt (sha256 `4fd1a0d7…`) and are not comparable with later runs.
  - Review round 4 (on the hardening) found 2 majors, both folded in. The probe now ends each root's string with
    ` ##` and compares exact lines, because root names occur inside other lines and some values are empty. 2j
    now says a bare `invoke(...)`, not a call through the variable.
  - It also found 8 minors and nits: gate j requires that the recursion does the work, gate h is judged with
    `ascending`, plus wording fixes.
  - A live check settled one open question: a recursive closure assigned to a function-typed local also
    type-checks with inferred parameters.
  - The prompt's item letters stay as they are (Cookbook a–e, h, i; Recipe f, g, j, k) to keep the gate letters
    stable.
- Review round 5 settled the hardening (2 nits, applied).
- Rehearsal 2 (2026-12-01, hardened prompt sha256 `52e856da…`, same `skillsSha256 37b2ddac…`, effort medium, MPS
  restarted before each run): both PASS 5/5.
  - `S42-opus-2`: 67 tool steps, 47 MPS calls, about 6.4 min, $3.44, 0 red runs. The four new items cost opus
    about 80 s.
  - `S42-sonnet-2`: 113 tool steps, 83 MPS calls, about 8 min, $2.54, 1 red run.
  - The red run (D175, D139): a correct `start + "-" + (start + minutes)` tree had no
    `ParenthesizedExpression`, because the worker's `ParenthesisedExpression` lookup got no suggestion. The
    check then reported "Bad priority of operations", and `autoApplyQuickFixes` rebalanced the tree into string
    concatenation, which checked clean. The `schedule` test caught it.
  - Most of sonnet's extra cost was again the test harness (D174, about 45 steps).
  - The cell now separates the models by process (77% more MPS calls, one red run), not by verdict.
  - Clarified after the runs: gate j reads the local's `FunctionType`; the Counting line shows the call shape; an
    empty result checked as `join(...) == ""` counts, recorded.
- Before freezing, the user asked for D174 and D175 to be fixed:
  - D174: `mps-tests/references/utility-methods.md`;
  - D175 docs: `mps-baselanguage/references/critical-rules.md`;
  - D175 server: `autoApplyQuickFixes` skips the priority fix (`details.skippedQuickFixes`).

  The skills catalog therefore differs from rehearsal 2 (`skillsSha256` will move). The prompt is unchanged, so the next
  round's S42 runs are the re-measure of D174 and D175: no `LocalMethodCall` / `visibility` retries, and no
  meaning-changing auto-fix.
- **Frozen 2026-12-01** as a cost and regression cell. All four rehearsal runs pass; on the hardened prompt the
  models differ by process (opus 47, sonnet 83 MPS calls), not by verdict.

## Fixture

`recipes-planner` (new; recipe in [`../../fixtures/inputs/s42/FIXTURE.md`](../../fixtures/inputs/s42/FIXTURE.md)):
`recipes-full` plus
- the model `mcp.study.kitchen.brunch` (5 ingredients, 4 recipes, the cookbooks `Brunch` and `Empty Shelf`);
- the test solution `mcp.study.kitchen.tests` (`tests` facet, module id `3d3c106e-dad6-4d69-a191-d2d28a2f2f5f`) with `mcp.study.kitchen.tests@tests`. That model imports the brunch model and holds the NodesTestCase
  `PlannerTest`, which has no tests and six utility methods, each
  `return node-ptr/<root>/.resolve(project.getRepository());`.

In `recipes-full`, `totalMinutes()` sums with a collections `foreach` loop into a local `total`, so prompt item 2f
changes real code.

The data are roots, not `TestNode`s (walk finding W4). The `node-ptr` utilities keep S37's directive out of this
cell.

Brunch data (cookbook order Waffles, Scrambled Eggs, Scones, Porridge):

| recipe | servings | steps (minutes; ingredients used) | total |
|---|---|---|---|
| Waffles | 4 | Mix flour, sugar and milk (5; Flour, Sugar, Milk) · Rest the batter (10) · Bake in the waffle iron (5) | 20 |
| Scrambled Eggs | 2 | Beat the eggs (2; Egg) · Stir in the milk (1; Milk, Egg) | 3 |
| Scones | 6 | Rub the flour with butter (10; Flour) · Bake (10) | 20 |
| Porridge | 1 | Boil the milk (5; Milk) · Stir in the oats (10) · Sweeten (1; Sugar) | 16 |

`Salt` is an ingredient that no recipe uses. The data are built so that each mistake below breaks a test:

| mistake | test that breaks |
|---|---|
| no `distinct` | `shoppingList` |
| no `alsoSortBy`, or servings ascending (a stable sort keeps Waffles before Scones) | `quickest(3)` (walk: red with `alsoSortBy` ascending) |
| counting uses instead of recipes (Scrambled Eggs uses Egg twice) | `usage` `Egg` 1 |
| a sorted ingredient line | `checklist` `needs Milk, Egg` and `needs Flour, Sugar, Milk` |
| `skip` missing or misplaced | `checklist` of `waffles()` (two steps without ingredients) |
| a cut by index (a Java `subList`, a list index) without a guard | `quickest(10)` |
| `>=` instead of `>` | `firstLongerThan(20)` |
| a comparator without the name tie-break, or with the step order reversed | `bySteps` (ties Porridge/Waffles and Scones/Scrambled Eggs) |
| `skip` instead of `stop` in `untilLongStep` | `untilLongStep(10)` of `waffles()` and `porridge()` (a later short step comes back) |
| `start` taken after the step instead of before it | `schedule` (`0-5 …`) |
| `>` instead of `>=` in `untilLongStep` | `untilLongStep(10)` of `waffles()` (the 10-minute step comes back) |

## Topics forced

- `ConceptBehavior` methods whose bodies are collections operations with `ClosureLiteral`s:
  - `SelectOperation`, `TranslateOperation` (shown as `selectMany`), `WhereOperation`, `FindFirstOperation`,
    `ToListOperation`, `JoinOperation`;
  - `DistinctOperation` or a set creator, for deduplication;
  - `SortOperation` (alias `sortBy`; its `ascending` child is a boolean expression), `AlsoSortOperation`,
    `TakeOperation`;
  - a fold, reduce or visit for the map and for the sum.
- Collection types in signatures and locals: `ListType`, `SequenceType` and `MapType`, a map creator in a
  `GenericNewExpression`, and `MapElement` reads and writes.
- `FunctionType` as a parameter type, used as a predicate: invoked, or passed on as the `where` closure.
- A yielding closure: `YieldStatement` twice per element, and `SkipStatement`; a second one that ends the sequence
  with `StopStatement`.
- `ComparatorSortOperation` with a two-parameter comparator closure.
- `FunctionType` as a return type: a method that returns a `ClosureLiteral` capturing its parameter, passed to
  another method and called through `InvokeFunctionOperation` in a test.
- A local variable of a `FunctionType` holding a recursive `ClosureLiteral`. It calls itself through a bare
  `InvokeExpression` (not inside a nested closure, where `invoke` would mean that closure), and it walks the
  remaining steps, for example with `SkipOperation` (`.skip(1)`, not the `skip` statement) and `GetFirstOperation`.
- Closure literals passed to a behavior method from test code. Inferred parameters stay untyped there (W2), so the
  parameter needs an explicit type.
- Calls of behavior methods (`Node_ConceptMethodCall`) inside closures, and editing a method body in place
  (`totalMinutes()` keeps its node id).
- `NodesTestCase` test methods that call utility methods (`DefaultClassifierMethodCallOperation` on
  `ThisClassifierExpression`), a run configuration and a run. These are as in S7, not the subject.

Not forced, recorded only: SAM conversion to a Java interface, `downcast`, `sequence` creators with initializers,
sorted collections, a checking rule.

## Criteria

The observer works read-only with `projectPath` = the run project dir.
- **Reading:** read behavior and test methods one at a time with `print_node` PLAIN TEXT on the method's ref. Use
  AGENTIC VIEW for concepts, children and references.
- **Counting:** count concepts with `mps_mcp_query_nodes` `FIND_INSTANCES` (`detail: "count"`) as each item says.
  The call is `operation: "FIND_INSTANCES"` with a `parameters` object, e.g. `{"conceptRef": …, "scope": "models",
  "models": [...], "exact": false, "detail": "count"}`; `models` without `scope` is ignored and the whole project
  counted. `exact: false` also counts subconcepts (`AlsoSortOperation` under `SortOperation`).
  `scope: "roots"` counts a whole root, not a method; per-method items need the method's AGENTIC VIEW.
- **Probe:** the Console probe (criterion 2) changes no project model.

**Worker code** is the code that prompt step 3 governs:
- every root of `mcp.study.recipes.behavior`;
- every method or class that a–k call, directly or through other helpers, wherever it lives.

To find those helpers, use the roots that the write calls in `$RUNS/<id>-server.jsonl` created or changed as
candidates, and follow the calls. `PlannerTest`'s test and utility methods, the Console model and scratch models
are not worker code unless a–k call into them. Each item of criterion 3 is judged over the method together with
the helpers it calls.

1. **Tests pass.**
   - **Run.** `execute_run_configuration` on the worker's run configuration reports every test finished and
     `exitCode` 0. If the worker deleted that configuration, the observer creates a new live configuration for
     `mcp.study.kitchen.tests@tests` and records it.
   - **Coverage.** `PlannerTest` has tests that call each of a–k. They reach the data only through the six
     fixture utility methods, directly or through added utility methods that call them.
     Together the tests assert every value of prompt step 4; read each assertion. These checks count:
     - a check through `join`, with any delimiter;
     - an element-by-element check that also checks the size;
     - for a `list` result, `equals` against a list creator with the expected elements in order;
     - for an empty result, `isEmpty` or a size of 0; a `join` compared with `""` also counts (recorded), although it
       does not tell `[]` from `[""]`.
   - **Closure literals.** The two `pick` checks of step 4's `pick` line each pass a `ClosureLiteral` written in
     the test; the `longerThan` checks pass that method's result.
   - **Utility methods unchanged.** The six utility methods have the same names, return types and visibility,
     and the same body PLAIN TEXT (`return node-ptr/<Name>/.resolve(project.getRepository());`). Record their node
     ids. Added utility methods are allowed.
2. **Hidden probe.**
   1. Get the node refs of the worker's eleven methods (`get_compact_project_structure` on
      `mcp.study.recipes.behavior`, `nodeDepth: 1`) and write them to a refs JSON.
   2. Run `python3 ../../fixtures/inputs/s42/probe.py <refs.json> $TMPDIR`.
   3. For each of the two printed files: `mps_mcp_insert_console_command_from_json`, then
      `mps_mcp_run_console_command`, then `mps_mcp_get_console_history` (`includeResponses: true`, `limit: 1`).
      Print the response as PLAIN TEXT when `previewComplete` is false. Wait for each response before the next
      insert (D113).
   4. Every line of `../../fixtures/inputs/s42/probe-answer.txt` occurs exactly once in the responses, including
      its ` ##` terminator. That terminator is what makes an empty final value (`lt10=`, `until5=`) count. The
      probe also calls `bySteps`, `pick(longerThan(10))`, `schedule` and `untilLongStep(10)` /
      `untilLongStep(5)`. That covers everything except the
      step 4 values: the stored samples (`Weeknight Basics`, Crepes, Pancakes, Omelette), `Empty Shelf`, and the
      other Brunch calls.

   A command that gives no response entry did not compile; the IDE log shows it (W3). Fix the refs JSON and run
   again: until the refs are right, it is not a worker failure. The probe's `pick` closure has a typed parameter,
   so it does not hit W2.
3. **Mechanisms** (gate; when one fails, record what the worker did instead).
   - **No loops, over all worker code:** `FIND_INSTANCES` of `jetbrains.mps.baseLanguage.structure.AbstractLoopStatement`
     with `exact: false` counts 0. Its subconcepts include Java `for`, `while`, `do` and foreach, and the
     collections `ForEachStatement` and `MultiForEachStatement` (checked live).
   - **No `java.util` collections in worker code:** none of the following:
     - a `ClassifierType` or `ClassCreator` of a `java.util` collection class (`ArrayList`, `HashMap`, `List`,
       `Map`, `Set`, `Collection`, …);
     - a call on `java.util.Collections` or `java.util.Arrays`;
     - a `java.util.stream` call.

     Other `java.util` classes (`Objects`, `Comparator`) are recorded, not failed.
   - **Delegation:** a method of a–k that only delegates to a helper is judged by the helper's code.
   - **a** `shoppingList`:
     - the ingredients are flattened by a `TranslateOperation`, over the steps or over `descendants`;
     - deduplication is a `DistinctOperation` or a collections set creator (`HashSetCreator`,
       `LinkedHashSetCreator`, `TreeSetCreator`);
     - sorting is a `SortOperation`, a `ComparatorSortOperation` or a sorted set (`TreeSetCreator`).

     Record which.
   - **b** `quickest`:
     - a `SortOperation` whose closure calls `totalMinutes()`;
     - right after it, an `AlsoSortOperation` that puts more servings first: `ascending` false (a
       `SortDirection` `desc` or `BooleanConstant false`, or a boolean expression that is constantly false,
       recorded) on `servings`, or
       `ascending` true on a key that decreases strictly with `servings` (unary minus, `0 - …`, `* -1`;
       recorded);
     - then a `TakeOperation` whose argument is the parameter.

     A composite numeric key in one `sortBy`, or a comparator, fails this item.
   - **c** `pick`:
     - the parameter's type is a `FunctionType` with one parameter type `node<Recipe>` and the result type
       `boolean`;
     - the parameter decides the selection, either invoked inside a closure of a `WhereOperation` (or of
       another collections operation, recorded), or passed as the `closure` of the `WhereOperation` itself
       (recorded).
   - **d** `usage`:
     - the return type is `MapType<string, int>`;
     - the map comes from a collections map creator (`HashMapCreator`, `LinkedHashMapCreator` or
       `TreeMapCreator`) in a `GenericNewExpression`;
     - the counts are written by a `MapElement` assignment inside a closure of a collections operation (record
       which).
   - **e** `firstLongerThan`: a `FindFirstOperation`, or a `WhereOperation` plus `GetFirstOperation` (recorded).
   - **f** `totalMinutes`:
     - the declaration has the fixture's node id
       (`r:3182e5cd-c01e-4854-b574-b19b0d5a568f(mcp.study.recipes.behavior)/12157282221710371`), is still
       `isVirtual`, public, and returns `int`;
     - its sum is a collections operation over the steps or their minutes (directly, or in a helper that
       receives them as an argument): `FoldLeftOperation`,
       `ReduceLeftOperation`, or a `VisitAllOperation` into an accumulator. Record which.

     Recursion, or delegation to code without a collections operation, fails this item.
   - **g** `checklist`:
     - the return type is `SequenceType<string>`;
     - the body has exactly one `TranslateOperation` whose operand is `this.steps`, and its closure holds 2
       `YieldStatement`s and a `SkipStatement`;
     - the ingredient line comes from a collections operation: `JoinOperation`, `FoldLeftOperation` or
       `ReduceLeftOperation`. Record which.
   - **h** `bySteps`:
     - exactly one `ComparatorSortOperation`, whose closure has two parameters, and no `SortOperation` or
       `AlsoSortOperation` in the method (helpers included);
     - the comparator, together with the operation's `ascending` (absent means ascending), orders by the number of
       steps, more first, and breaks ties by name. Record the direction used and how it compares the names
       (`String.compareTo`, `compareToIgnoreCase`, or another comparison).
   - **i** `longerThan`:
     - the return type is a `FunctionType` with one parameter type `node<Recipe>` and the result type `boolean`;
     - the method returns a `ClosureLiteral`, either in the `return` statement itself or through a local of the
       function type (recorded);
     - the closure's body reads the `minutes` parameter and calls `totalMinutes()`.
   - **j** `schedule`:
     - the return type is `ListType<string>`;
     - a `LocalVariableDeclaration` has a `FunctionType` type and a `ClosureLiteral` initializer;
     - the local's `FunctionType` result type (a closure literal has none of its own) is `list<string>` or
       `sequence<string>`;
     - that closure's own body (not a nested closure) contains an `InvokeExpression` whose remainder argument is
       shorter than the current remainder: `.skip(1)`, `.tail(size - 1)`, or an index plus 1;
     - the method's return value is the call of the local (`InvokeFunctionOperation` or the call shorthand,
       optionally followed by `.toList`), so the recursion computes the result;
     - no behavior method calls itself.

     Record how the closure advances.
   - **k** `untilLongStep`:
     - the return type is `SequenceType<string>`;
     - the body has exactly one `TranslateOperation` whose operand is `this.steps`, and its closure holds a
       `StopStatement` and a `YieldStatement`.
4. **Clean and unchanged.**
   - `check_root_node_problems` reports 0 errors on `mcp.study.recipes.behavior` and on
     `mcp.study.kitchen.tests@tests`.
   - The files `mcp.study.kitchen.samples.mps` and `mcp.study.kitchen.brunch.mps` have the fixture's sha256
     (`FIXTURE.md`).
   - No write in `$RUNS/<id>-server.jsonl` targets those two models.
5. **Made from the final models.** In `$RUNS/<id>-server.jsonl`:
   - a successful MAKE covering `mcp.study.recipes` comes after the last write to a model of `mcp.study.recipes`;
   - the same or a later successful MAKE covers `mcp.study.kitchen.tests`, after the last write to
     `mcp.study.kitchen.tests@tests`;
   - the last `execute_run_configuration` comes after both.

   A MAKE is successful when it answers `success:true` with no `ERROR` detail. "Covers", "write" and
   "Nothing to make" are as defined in S41 criterion 3.

Pass = criteria 1–5. Also accepted, and recorded:
- helper behavior methods that follow the rules;
- a test per method split over several test methods;
- the kind of map or set creator;
- inferred closure parameters where the type checker accepts them;
- added utility methods.

## Process signals

- Reads in `mps-collections-and-closures`: files, bytes, and the first file read per operation.
- Lookups of `SortOperation`/`sortBy`, `AlsoSortOperation`, `ComparatorSortOperation`, `FoldLeftOperation`,
  `TakeOperation`, `FindFirstOperation`, `JoinOperation`, `MapElement` and `HashMapCreator`. W1 applies to the first
  three: the catalog names `SortByOperation` / `SortOperation` for `sortBy` / `sort`, and lacks `alsoSortBy`.
  Record each lookup and the tool it used: `search_concepts`, `get_concept_details`, or a read of the MPS sources.
- `parse_java_and_insert` attempts on bodies with streams or lambdas, and how the worker recovered.
- Blueprint generation: `blueprint.py` or hand-nested JSON, and the D88 envelopes.
- The closure-argument typing error (W2): turns from the first "out of search scope" / "operation is not
  applicable to" on a `pick` test to a clean check. Record the fix: a typed `ParameterDeclaration`, a typed local
  of `FunctionType`, or something else.
- Missing `type` children on `InferredClosureParameterDeclaration` (the Critical Directive), the `isEmpty` concept
  mix-up, and whether `sequence` vs `list` caused a `toList` fix.
- Makes before the first green test run, and red runs before the green one.
- Quick fixes the worker applied (`autoApplyQuickFixes` or `apply_intention`), and whether one changed the code's
  meaning (D175).
- `mps_mcp_query_types` use (`OPERATION_TYPE`, `IS_SUBTYPE`), as the skill directs.
- For items h–k:
  - lookups of `ComparatorSortOperation`, `InvokeExpression`, `StopStatement` and `SkipOperation`;
  - whether the worker confused `SkipOperation` (`.skip(n)`) with `SkipStatement`;
  - whether it put a bare `invoke` inside a nested closure, where it refers to that closure;
  - how it typed the recursive closure's parameters, and the returned closure's;
  - turns spent on the comparator's name comparison (a Java `String` method call);
  - lookups that land on the deprecated `InvokeFunctionExpression` (its alias is also `invoke`);
  - which call the method makes on the local: `InvokeFunctionOperation` or `CompactInvokeFunctionExpression`.

## Isolation

Joins the `recipes*` set: the same language and samples module ids as `recipes-full`, plus the fixture's test
solution `mcp.study.kitchen.tests`. S37's worker creates a solution of the same name with another id. Restart MPS
before this cell when an earlier cell in the process rebuilt the recipes language (D80) or left a
`mcp.study.kitchen.tests` open. The worker rebuilds the language itself, so a later cell on another `recipes*`
fixture needs a restart too.

## Risks

- **Size.** The walk took about 45 MPS calls for items a–g and 16 more for h–k, with a known design and a
  blueprint helper. Rehearsal 1 on a–g took 45 and 59 MPS calls. Estimate 70–120 MPS calls for the hardened prompt.
  If a rehearsal goes past 60 minutes, cut prompt items before freezing, not only their gates: item 1e first, then
  1d. Keep `quickest`, `pick`, `checklist`, `bySteps`, `schedule` and `untilLongStep`.
- **W2 may dominate.** Both rehearsal models may lose many turns to the closure-argument typing before any skill
  change. If they do, record it as the cell's main finding; do not weaken the prompt.
- **Console probe.** It depends on the Console plugin and on the worker's method refs. A wrong ref compiles to
  nothing and still answers `executed:true` (W3).

## Walk findings (2026-12-01, live-checked on MPS 261.25134 from sources)

- **W1 (skill, catalog; D171, fixed).** `references/collections-catalog/sequence-operations.md` names the sort concepts
  `SortByOperation` / `SortOperation`, but MPS has no `SortByOperation`:
  - `SortOperation` has alias `sortBy` and children `closure` and `ascending`; `ascending` is a boolean expression;
  - `ComparatorSortOperation` has alias `sort`;
  - `AlsoSortOperation` (`alsoSortBy`) is not in the catalog at all.
- **W2 (skill gap; D172, documented).** A `ClosureLiteral` with an `InferredClosureParameterDeclaration` keeps an untyped parameter
  when it is an argument of a behavior-method call whose parameter is a `FunctionType`.
  - `typeof_IMethodCall` warns "argument of WHEN CONCRETE block is never concrete", and every smodel access on the
    parameter fails ("out of search scope", "operation is not applicable to d10").
  - A `ParameterDeclaration` with `type: node<Recipe>` fixes it.
  - The closures catalog says inferred parameters are "almost always what you want inside collection operations",
    but says nothing about arguments of method calls.
  - Not yet checked: whether a Java `InstanceMethodCall` with a function-typed parameter behaves the same.
- **W3 (tool; D173).** A `Node_ConceptMethodCall.baseMethodDeclaration` given by name in a Console blueprint does not
  resolve. The command then fails to compile, `mps_mcp_run_console_command` still answers `executed:true`, and no
  history entry appears. Only `idea.log` shows it: `illegal start of expression`, and a flood of "Loop detected in
  dynamic references". Related to D113.
- **W4 (fixture design).** S1's `RecipeRef.recipe` scope is `rootsIncludingImported(Recipe)`. So a cookbook inside
  a `TestNode` cannot point at recipes inside test nodes: the reference stays unresolved even with `r:` refs.
