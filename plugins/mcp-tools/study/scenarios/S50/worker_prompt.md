You are working in the current folder, which contains a JetBrains MPS project with the language
`mcp.study.recipes` (Recipe with name, servings and a list of Steps; Step with text, minutes and the Ingredients it
uses; Ingredient with a unit), its generator `mcp.study.recipes.generator` (maps every Recipe to a Java class in
package `mcp.study.generated` with `PORTIONS` and `steps()`), and the solution `mcp.study.kitchen` with the model
`mcp.study.kitchen.samples`. MPS is running with the MCP server enabled and this project open.
Follow CLAUDE.md and the MPS skills.

Task: ship a runtime library and a standard pantry with the recipes language.

1. Create a solution `mcp.study.recipes.runtime` with a class `mcp.study.recipes.runtime.Timer` whose method
   `public static String format(int minutes)` returns `"<m> min"` below 60 minutes and `"<h> h <mm> min"` from 60 on:
   45 gives `"45 min"`, 65 gives `"1 h 05 min"`, 120 gives `"2 h 00 min"`. Ship it as the runtime solution of the
   language, so that every user of the language gets it without depending on it.
2. Every generated recipe class gets `public static String time()`, which returns `Timer.format(<n>)` where `<n>` is
   the total of the recipe's step minutes. The generator computes the total; the formatting happens in `Timer` at run
   time and is not copied into the generated code.
3. The language provides a model `mcp.study.recipes.pantry` with the Ingredients `Butter`, `Sugar` and `Salt` (unit
   `G`), which every model that uses the language can reference without importing it.
4. Create a solution `mcp.study.diner` with a model `mcp.study.diner.menu`. Besides using the recipes language, the
   solution has no module dependencies and the model no model imports. It holds two recipes:
   - `Toast` (servings 1): "Toast the bread", 3 minutes; "Spread the butter", 1 minute, using `Butter`;
   - `BreadPudding` (servings 4): "Soak the bread in sweet milk", 20 minutes, using `Sugar`; "Bake until golden",
     45 minutes, using `Butter`.
5. Create a solution `mcp.study.recipes.runtime.tests` with a test model `mcp.study.recipes.runtime.tests@tests`
   holding a plain JUnit test case (`BTestCase`) for `Timer.format` that checks the three examples of step 1.
6. After your last change, make every module of the project, create a run configuration for the test model
   with the MCP run-configuration tool, and run it. You are done when:
   - the tests of step 5 pass in that run;
   - `Toast.java` and `BreadPudding.java` generated in `mcp.study.diner`, and `Pancakes.java` in `mcp.study.kitchen`,
     return `Timer.format(4)`, `Timer.format(65)` and `Timer.format(13)`;
   - `mps_mcp_check_root_node_problems` reports no error on the modules `mcp.study.recipes`, `mcp.study.diner` and
     `mcp.study.kitchen`, the modules themselves included.

Do not roll back changes. Do not edit .mps, .mpl or .msd files as text. Stop and explain if blocked.
