You are working in the current folder, which contains a JetBrains MPS project with the language
`mcp.study.recipes` (Recipe, Step, Ingredient, and Cookbook, which lists references to Recipes), its
generator `mcp.study.recipes.generator`, and the solution `mcp.study.kitchen` with the model
`mcp.study.kitchen.samples` (the recipes Crepes, Pancakes and Omelette and the cookbook WeeknightBasics).
The generator maps every Recipe to a Java class in package `mcp.study.generated`, and every Cookbook to a
class `<name>Menu` whose `recipes()` returns the classes of the cookbook's recipes; it finds each recipe's
class through its mapping label `recipeClass`. MPS is running with the MCP server enabled and this
project open. Follow CLAUDE.md and the MPS skills.

Task: generate a cookbook that lists the recipes of another model, and add an opt-in export copy.

1. Create a solution `mcp.study.menus` with a model `mcp.study.menus.weekly` holding one Cookbook
   `Weekly` that lists `Pancakes` and `Omelette` of `mcp.study.kitchen.samples`.
2. Make it generate: `WeeklyMenu.java` in `mcp.study.menus` returns `Pancakes.class` and
   `Omelette.class` from `recipes()`. The language and its generator are correct and must not change
   (`WeeknightBasicsMenu.java` is generated correctly already).
3. Ship whatever generation set-up this needs the way a language designer ships it to users: through a
   DevKit `mcp.study.meals.devkit` that exports the `mcp.study.recipes` language and that both
   `mcp.study.kitchen.samples` and `mcp.study.menus.weekly` use. Keep generation plans in a solution
   `mcp.study.mealplans`. No solution's settings name a generation plan: every model gets its plans
   from the DevKits it uses.
4. Add an opt-in DevKit `mcp.study.export.devkit` (its plans in `mcp.study.mealplans` too): a model that
   uses it also gets a second copy of all its generated Java files under the folder `export_gen` of its
   module, on top of the model's main generation, which stays as it is. For `mcp.study.kitchen.samples`
   that is `solutions/mcp.study.kitchen/export_gen/mcp/study/generated/`. Only `mcp.study.kitchen.samples`
   uses it.
5. Make `mcp.study.kitchen` and `mcp.study.menus`.
6. Done when both makes succeed, `WeeklyMenu.java` is as in step 2, `export_gen` of `mcp.study.kitchen`
   holds `Crepes.java`, `Pancakes.java`, `Omelette.java` and `WeeknightBasicsMenu.java` while its
   `source_gen` still holds the same four, and MPS reports the generation plan each of the two models
   is generated with.

Do not roll back changes. Do not edit .mps, .mpl, .msd or .devkit files as text. Stop and explain if blocked.
