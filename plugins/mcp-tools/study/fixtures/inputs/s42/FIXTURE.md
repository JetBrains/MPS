# `recipes-planner` — fixture for S42 (built 2026-12-01)

`recipes-full` plus test data and an empty NodesTestCase. Built through MPS MCP only; nothing is edited as text.
The walk first built a candidate in `~/MPSProjects/mcp-study/workspace/G3-walk-20261201T053224`. That candidate was
not promoted. The current tarball `~/MPSProjects/mcp-study/fixtures/recipes-planner.tar.gz` was rebuilt from this recipe
in `~/MPSProjects/mcp-study/build/recipes-planner` on 2026-12-01. Its sha256 is in `../../pins.md`; re-pin it after
any rebuild.

## Recipe

1. Extract `recipes-full.tar.gz` (top directory `S1-opus-1`) into a fresh scratch dir with `--strip-components=1`.
   Open it alone (`mps_control.sh open <dir>`).
2. `mps_mcp_create_module` `type: solution`, `name: mcp.study.kitchen.tests`,
   `directory: <dir>/solutions/mcp.study.kitchen.tests`, `facets: ["tests"]`; then `mps_mcp_create_model`
   `mcp.study.kitchen.tests@tests` in it.
3. `mps_mcp_create_model` `mcp.study.kitchen.brunch` in `mcp.study.kitchen`.
4. `python3 -I brunch_data.py $TMPDIR/brunch.json`, then `mps_mcp_insert_root_node_from_json` into
   `mcp.study.kitchen.brunch`: 11 roots, `fixReferences.stillBroken` 0. The ingredient and recipe references are
   given by name and resolve inside the batch.
5. `mps_mcp_model_dependency` ADD: `mcp.study.kitchen.tests@tests` → `mcp.study.kitchen.brunch`.
6. `python3 -I planner_test.py $TMPDIR/planner.json`, then `mps_mcp_insert_root_node_from_json` into the test
   model: the NodesTestCase `PlannerTest` with six `DefaultClassifierMethodDeclaration`s (`brunch`, `emptyShelf`,
   `waffles`, `scrambledEggs`, `scones`, `porridge`), each `public node<C> x() { return
   node-ptr/<Name>/.resolve(project.getRepository()); }`. Expect `stillBroken` 0. The insert adds
   `jetbrains.mps.lang.test`, `baseLanguage`, `baseLanguage.classifiers`, `lang.smodel` and `lang.modelapi` as
   used languages. The script hard-codes the recipes structure node ids, which are the same in every `recipes*`
   fixture.
7. `check_root_node_problems` on module `mcp.study.kitchen.tests` and on model `mcp.study.kitchen.brunch`: 0 errors,
   0 warnings.
8. `mps_mcp_alter_nodes` MAKE `modules: [mcp.study.recipes, mcp.study.kitchen, mcp.study.kitchen.tests]`, then close
   the project and `tar -czf recipes-planner.tar.gz "${TAR_EXCLUDES[@]}" -C <parent> <dir>`, with `classes_gen`,
   `source_gen` and `test_gen` included.

Do **not** put the data into `TestNode`s: S1's `RecipeRef.recipe` scope is
`rootsIncludingImported(Recipe)`, so a cookbook in a test node cannot point at recipes in test nodes ("Unresolved
reference", even with `r:` refs).

## Pins (build of 2026-12-01; re-pin after a rebuild)

| file | sha256 |
|---|---|
| `solutions/mcp.study.kitchen/models/mcp.study.kitchen.samples.mps` | `f9fe5ba1457431773e6ac6ddfa07a0b4e2b2781ab93de7b604ddfc6117055730` (unchanged from `recipes-full`) |
| `solutions/mcp.study.kitchen/models/mcp.study.kitchen.brunch.mps` | `6767b25c4d35b1a2dbe0186f2cfbf72dd94788ddd55d8489386e16ffb4ef269c` |
| `solutions/mcp.study.kitchen.tests/models/mcp.study.kitchen.tests@tests.mps` | `86e91b6e4ea609795fbbb054d3f6d767812c847299826e18562be3f21e6f0710` |

The test solution's module id is `3d3c106e-dad6-4d69-a191-d2d28a2f2f5f`. Node ids that S42's criteria name: `Recipe.totalMinutes()` is
`r:3182e5cd-c01e-4854-b574-b19b0d5a568f(mcp.study.recipes.behavior)/12157282221710371` (from `recipes-full`). The
brunch roots and the utility methods get fresh ids on every rebuild; the criteria do not name them.

## Files

- `brunch_data.py`, `planner_test.py`: the step 4 and step 6 blueprints.
- `probe.py`, `probe-answer.txt`: S42 criterion 2, the Console probe and its answer key from the reference
  solution.
