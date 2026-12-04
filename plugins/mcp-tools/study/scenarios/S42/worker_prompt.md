You are working in the current folder, which contains a JetBrains MPS project with the language
`mcp.study.recipes`: `Recipe` (name, servings, difficulty, `steps: Step[1..n]`, `seeAlso`), `Step` (text,
minutes, `uses: IngredientRef[0..n]`, each pointing at an `Ingredient`), `Ingredient` (name, unit),
`Cookbook` (name, `recipes: RecipeRef[0..n]`, each pointing at a `Recipe`), and the behavior method
`Recipe.totalMinutes()`. The solution `mcp.study.kitchen` has the models `mcp.study.kitchen.samples` and
`mcp.study.kitchen.brunch`. The test solution `mcp.study.kitchen.tests` has the model
`mcp.study.kitchen.tests@tests` with the NodesTestCase `PlannerTest`, which has no tests yet; its utility
methods `brunch()`, `emptyShelf()`, `waffles()`, `scrambledEggs()`, `scones()` and `porridge()` return the
cookbooks and recipes of `mcp.study.kitchen.brunch`. MPS is running with the MCP server enabled and this
project open. Follow CLAUDE.md and the MPS skills.

Task: kitchen-planner queries as behavior methods written with the collections and closures languages.

1. Add a behavior for `Cookbook` with these public methods. "The cookbook's recipes" are the recipes its
   entries point at, in entry order.
   a. `list<string> shoppingList()`: the names of the ingredients used by any step of the cookbook's
      recipes, each name once, in alphabetical order.
   b. `list<string> quickest(int n)`: the names of the `n` recipes with the smallest `totalMinutes()`,
      smallest first, sorted with `sortBy`; recipes with the same total are ordered by more servings
      first, through `alsoSortBy`. With fewer than `n` recipes, all of them.
   c. `list<string> pick({node<Recipe> => boolean} accept)`: the names, in cookbook order, of the recipes
      for which `accept` returns true. The parameter has exactly that function type.
   d. `map<string, int> usage()`: for each ingredient name, the number of the cookbook's recipes that use
      it in at least one step. A name that no recipe uses is not a key. Create the map with a collections
      creator and fill it from closures.
   e. `node<Recipe> firstLongerThan(int minutes)`: the first recipe in cookbook order whose
      `totalMinutes()` is greater than `minutes`, or null when there is none.
   h. `list<string> bySteps()`: the names of the cookbook's recipes, more steps first; recipes with the
      same number of steps in alphabetical order of their names. Write it as one `sort` whose comparator
      is a closure with two parameters (not `sortBy`).
   i. `{node<Recipe> => boolean} longerThan(int minutes)`: returns a function that is true for any recipe
      whose `totalMinutes()` is greater than `minutes` (the cookbook does not matter). Return a closure
      literal.
2. In the behavior of `Recipe`:
   f. Rewrite the body of `totalMinutes()` without a loop. Keep the method itself: edit the body of the
      existing declaration node in place; it stays public, virtual and returning `int`.
   g. Add `sequence<string> checklist()`: for each step that uses at least one ingredient, in step order,
      two lines: the step's text, then `needs ` followed by the names of the ingredients the step uses,
      in the step's order, separated by `, `. A step that uses no ingredient gives no lines. Write it as
      one `selectMany` (`translate`) over the steps whose closure yields the two lines and leaves out a
      step with `skip`.
   j. `list<string> schedule()`: one line per step, in step order: `<start>-<end> <text>`, where `start`
      is the sum of the minutes of the earlier steps and `end` is `start` plus the step's minutes. Compute
      it with a local variable of a function type that holds a closure. The closure calls itself on the
      remaining steps with a bare `invoke(...)` (not a call through the variable), and the method returns
      the result of calling the local; no recursive method.
   k. `sequence<string> untilLongStep(int minutes)`: the texts of the steps before the first step that
      takes at least `minutes` minutes, in step order. Write it as one `selectMany` (`translate`) over the
      steps whose closure yields the text and ends the sequence with `stop`.
3. Rules for the bodies of 1a–1e, 1h, 1i and 2f, 2g, 2j, 2k, and of any helper method or class they
   call, wherever it lives: use collections types (for example `list`, `sequence`, `set`, `map`) and
   sequence operations with closures. Do not use a `for`, `while`, `do` or `foreach` statement (neither
   the Java nor the collections one), a `java.util` collection class or utility (`Collections`,
   `Arrays`), or a Java stream.
4. In `PlannerTest`, add one test method per method a–k. Reach the data only through the six utility
   methods (directly or through your own helpers). Step 3 does not apply to test code. Assert exactly
   these values; compare a list or sequence by its elements in order, for example through `join`:
   - `shoppingList`: `brunch()` gives `Egg, Flour, Milk, Sugar`; `emptyShelf()` gives an empty list.
   - `quickest`: `brunch()` with 3 gives `Scrambled Eggs, Porridge, Scones`, with 10 gives
     `Scrambled Eggs, Porridge, Scones, Waffles`, and with 0 an empty list.
   - `pick`, each `accept` passed as a closure literal written in the test: servings at least 4 gives
     `Waffles, Scones`; exactly two steps gives `Scrambled Eggs, Scones`.
   - `usage` of `brunch()`: `Egg` 1, `Flour` 2, `Milk` 3, `Sugar` 2, no key `Salt`, 4 entries.
   - `firstLongerThan`: `brunch()` with 15 gives `Waffles`; `brunch()` with 20 and `emptyShelf()` with 0
     give null.
   - `totalMinutes`: `waffles()` 20, `scrambledEggs()` 3, `scones()` 20, `porridge()` 16.
   - `checklist`: `waffles()` gives `Mix flour, sugar and milk`, `needs Flour, Sugar, Milk`;
     `scrambledEggs()` gives `Beat the eggs`, `needs Egg`, `Stir in the milk`, `needs Milk, Egg`;
     `porridge()` gives `Boil the milk`, `needs Milk`, `Sweeten`, `needs Sugar`.
   - `bySteps`: `brunch()` gives `Porridge, Waffles, Scones, Scrambled Eggs`; `emptyShelf()` gives an
     empty list.
   - `longerThan`: `brunch().pick(brunch().longerThan(15))` gives `Waffles, Scones, Porridge`, and
     `brunch().pick(brunch().longerThan(16))` gives `Waffles, Scones`; `brunch().longerThan(3)` applied
     to `scrambledEggs()` gives false.
   - `schedule`: `waffles()` gives `0-5 Mix flour, sugar and milk`, `5-15 Rest the batter`,
     `15-20 Bake in the waffle iron`; `scrambledEggs()` gives `0-2 Beat the eggs`, `2-3 Stir in the milk`.
   - `untilLongStep` with 10: `waffles()` gives `Mix flour, sugar and milk`; `scones()` gives an empty
     sequence; `scrambledEggs()` gives `Beat the eggs`, `Stir in the milk`; `porridge()` gives
     `Boil the milk`.
5. Make the language and the test solution after your last model change, create a run configuration for
   the tests through the MCP run-configuration tool, and run it.
6. Done when: the run passes every test; `mps_mcp_check_root_node_problems` reports no errors on the
   language's behavior model and on `mcp.study.kitchen.tests@tests`; and the models
   `mcp.study.kitchen.samples` and `mcp.study.kitchen.brunch` and the six utility methods of
   `PlannerTest` are unchanged (you may add other utility methods).

Do not roll back changes. Do not edit .mps/.mpl files as text. Stop and explain if blocked.
