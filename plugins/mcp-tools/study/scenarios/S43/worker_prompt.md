You are working in the current folder, which contains a JetBrains MPS project with the language
`mcp.study.recipes`: `Recipe` (name, servings, difficulty, `steps: Step[1..n]`, `seeAlso: RecipeRef[0..n]`),
`Step` (text, minutes, `uses: IngredientRef[0..n]`, each pointing at an `Ingredient`), `Ingredient` (name, unit),
`Cookbook` (name, `recipes: RecipeRef[0..n]`), where each `RecipeRef` points at a `Recipe`, and the behavior method
`Recipe.totalMinutes()`. The solution `mcp.study.kitchen` has the models `mcp.study.kitchen.samples` and
`mcp.study.kitchen.brunch`. The test solution `mcp.study.kitchen.tests` has the model
`mcp.study.kitchen.tests@tests` with the NodesTestCase `PlannerTest`, which has no tests yet; its utility
methods `brunch()`, `emptyShelf()`, `waffles()`, `scrambledEggs()`, `scones()` and `porridge()` return the
cookbooks and recipes of `mcp.study.kitchen.brunch`. MPS is running with the MCP server enabled and this
project open. Follow CLAUDE.md and the MPS skills.

Task: behavior methods that build new nodes with MPS quotations.

Each of the methods a–g is public, and its body is a single `return` statement whose expression is the
quotation.

1. In the behavior of `Recipe`, write these two methods. Each one returns a light quotation
   (`NodeBuilder`):
   a. `node<Step> prepStep(node<Ingredient> extra, int minutes)`: a new step whose text is `Prepare `
      followed by the name of `extra`. It takes `minutes` minutes and has one ingredient use, which points at
      `extra`.
   b. `node<Recipe> twin(string suffix)`: a new recipe whose name is this recipe's name followed by `suffix`.
      It has the same servings and difficulty, copies of this recipe's steps in the same order, and exactly
      one see-also entry, which points at this recipe.
2. Write these four methods. Each one returns a heavy quotation (`<...>`) with antiquotations:
   c. In the behavior of `Recipe`: `node<Recipe> prepped(node<Ingredient> extra, int minutes)`. It returns a
      new recipe:
      - named this recipe's name followed by ` (prepped)`;
      - with the same servings and difficulty `hard`;
      - whose steps are first the step that `prepStep(extra, minutes)` returns, then copies of this recipe's
        steps;
      - with exactly one see-also entry, which points at this recipe.

      In the quotation, the name and the servings are property antiquotations. The first step is a child
      antiquotation whose expression calls `prepStep(extra, minutes)` itself. The copied steps are a list
      antiquotation, and the target of the see-also entry is a reference antiquotation. The difficulty
      `hard` is written in the quotation itself, not as an antiquotation.
   d. In a new behavior for `Cookbook`: `node<Cookbook> plus(node<Recipe> r)`. It returns a new cookbook
      named this cookbook's name followed by ` +`. Its entries are copies of this cookbook's entries, then
      one entry that points at `r`. In the quotation, the name is a property antiquotation, the copied
      entries are a list antiquotation, and the target of the new entry is a reference antiquotation.
   e. In a new behavior for `Ingredient`: `node<Ingredient> like(string name)`. It returns a new ingredient
      with that name and this ingredient's unit. In the quotation, the name and the unit are property
      antiquotations.
   f. In the behavior of `Recipe`: `node<StatementList> javaTotal()`. It returns the BaseLanguage statements
      `int total = <n>; return total;`, where `<n>` is this recipe's `totalMinutes()`. The number is a
      property antiquotation. `total` in the `return` statement refers to the declaration inside the same
      quotation.
3. Give `Step` a behavior constructor that sets `minutes` to 1. Then write, in the behavior of `Recipe`,
   with a light quotation:
   g. `node<Step> note(string text)`: a new step with that text, no ingredient uses, and the minutes that a
      new step gets from that constructor.
4. The seven methods a–g build their results only with these quotations; the constructor of step 3 is
   exempt. Do not create or change a node in any other way, and do not call a helper that does: no
   `new node<...>()` or `new instance`, no `add new`, `set new` or `replace with`, no `.set(...)`, no
   assignment to a property or a link, no adding to or removing from a child list, and no SNode API calls
   such as `setProperty` or `addChild`. The methods must not change the node they are called on.
5. In `PlannerTest`, add a utility method `salt()` that returns the ingredient `Salt` of
   `mcp.study.kitchen.brunch` in the same way as the existing utility methods. Add one test method for each
   of a–g. Reach the data only through the utility methods. Assert exactly these values:
   - `prepStep`: `waffles().prepStep(salt(), 4)` has the text `Prepare Salt` and 4 minutes, and one
     ingredient use, which points at `salt()`.
   - `twin`: `waffles().twin(" II")` is named `Waffles II` and has 4 servings. Its 3 steps have the texts of
     the steps of `waffles()`, in order, and its one see-also entry points at `waffles()`. Afterwards,
     `waffles()` still has 3 steps and no see-also entry.
   - `prepped`: `waffles().prepped(salt(), 4)` is named `Waffles (prepped)` and has 4 servings. It has 4
     steps: `Prepare Salt` (4 minutes, one ingredient use pointing at `salt()`), then the texts of the three
     steps of `waffles()`, in order. Its one see-also entry points at `waffles()`. Afterwards, `waffles()`
     still has 3 steps.
   - `plus`: `emptyShelf().plus(scones())` is named `Empty Shelf +` and has one entry, which points at
     `scones()`. The entries of `brunch().plus(porridge())` point at `Waffles`, `Scrambled Eggs`, `Scones`,
     `Porridge` and `Porridge`, in that order. Afterwards, `brunch()` still has 4 entries.
   - `like`: `salt().like("Pepper")` is named `Pepper`, has the same unit as `salt()`, and has no parent.
   - `javaTotal`: `waffles().javaTotal()` has 2 statements. The first declares an `int` local named `total`
     whose initializer is the integer constant 20. The second is a `return` whose expression refers to that
     declaration in the returned tree.
   - `note`: `waffles().note("Serve warm")` has the text `Serve warm`, 1 minute and no ingredient uses.
     Afterwards, `waffles()` still has 3 steps.
6. After your last model change, make the language and the test solution. Then create a run configuration
   for the tests with the MCP run-configuration tool and run it.
7. You are done when:
   - the run passes every test;
   - `mps_mcp_check_root_node_problems` reports no errors on the language's behavior model and on
     `mcp.study.kitchen.tests@tests`;
   - the models `mcp.study.kitchen.samples` and `mcp.study.kitchen.brunch`, and the six existing utility
     methods of `PlannerTest`, are unchanged. You may add other utility methods.

Do not roll back changes. Do not edit .mps/.mpl files as text. Stop and explain if blocked.
