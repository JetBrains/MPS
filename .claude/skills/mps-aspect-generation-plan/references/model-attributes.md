# Model Attributes (`InitModelAttributes`, `targetFacet`)

`InitModelAttributes` is optionally attached to a `Plan` via the `modelAttributes` child role. Every model the plan generates gets the key/value attributes: the models of a branch when the plan runs as a `Fork` target or a `PlanContribution`'s plan, and the main models when it is the main plan. The built-in key is `targetFacet` (declared in `jetbrains.mps.generator.extensions.common`): it tells make which **module facet's output folder** receives the generated files.

Put it on the **branch** plan. On a main plan it moves the main output too (to a folder that is not compiled, for `plaintext`). An included plan's attributes replace those of the plan that includes it, and on a fork branch `InitModelAttributes` overrides the attribute value of the legacy `Fork.gentarget` / `forkAs` (the facet-present condition `gentarget` adds when the fork has no filter stays).

## Where `targetFacet` sends the files

The value is a facet **type** of the generated model's module (`mps_mcp_list_facet_types`, `mps_mcp_get_module_facets`). Make writes the branch's text output under that facet's output root:

| Value | Output root | Notes |
|---|---|---|
| `plaintext` | the facet's `root` setting | Add the facet with `mps_mcp_update_module_facet(facetType: "plaintext", settingsJson: {"root": "${module}/<folder>"})`. Without `root` the facet uses the module's output path, i.e. the same `source_gen` as the main branch. Files are not compiled. |
| `java` | the module's `source_gen` | the main branch's folder: no separation |
| `tests` | `test_gen`, but only for `@tests` models | for any other model there is no output location: make warns `no output location for <model>@<n>, skipped` and the branch writes nothing |
| `documentation` | the documentation facet's `doc_src` (default `${module}/doc_gen`) | only on modules that can take that facet (`mps_mcp_list_facet_types` `applicableToModule`) |
| a type the module lacks, or no attribute | the module's default (`source_gen` for a Java module) | |

A branch without an attribute, or with one that falls back to `source_gen`, writes the same file names as the main branch into the same folder. Make reports no error: the last writer wins. Route every branch that generates the same roots, or condition it so it does not run there (`references/fork-selectors.md`).

Checkpoints are written with each branch's output: the main branch's into its folder (normally `source_gen`), a routed branch's copy into the routed folder. Cross-model lookups read persisted checkpoints only from the folder of the module's first generation-target facet (normally the Java facet's `source_gen`), so routing the **main** plan also breaks lookups from other modules into this one. `mps_mcp_generation` `PLAN` shows them: the top-level `modelAttributes` / `output` for the main plan, and on each `FORK` the branch's own `modelAttributes` and its `output` (`facet`, `root`, `modelFolder`: files land under `root` by their package, and only roots of the model's own package in `modelFolder`; `targetFacetApplied: false` with `targetFacetIgnoredBecause` `TESTS_MODEL` / `NO_SUCH_FACET` / `NOT_A_GENERATION_TARGET` when make writes elsewhere; `sharesMainOutput: true` when it writes into the main branch's root). A branch inherits no attributes: its input is a fresh copy, so neither the main plan's nor a parent branch's `targetFacet` reaches it. The files a `rebuild` MAKE leaves in the target folder are the final proof. The legacy `Fork.gentarget` sets the same attribute (`references/fork-selectors.md`).

## Blueprint (`InitModelAttributes` on the branch plan)

```json
{
  "concept": "jetbrains.mps.lang.generator.plan.structure.InitModelAttributes",
  "children": [
    {
      "role": "entries",
      "nodes": [
        {
          "concept": "jetbrains.mps.lang.generator.plan.structure.ModelAttributeAssignment",
          "references": [
            {
              "role": "attribute",
              "target": "r:342b977c-a485-4fdb-b891-66244eff644a(jetbrains.mps.generator.extensions.common)/6858096692490012950"
            }
          ],
          "children": [
            {
              "role": "value",
              "nodes": [
                {
                  "concept": "jetbrains.mps.lang.generator.plan.structure.StringAttributeValue",
                  "properties": [{ "name": "value", "value": "plaintext" }]
                }
              ]
            }
          ]
        }
      ]
    }
  ]
}
```

Insert it with `mps_mcp_update_node` ADD CHILD, `childRole: "modelAttributes"`, on the branch's `Plan`, or nest it in the `Plan` blueprint. The `r:` target adds the model import of `jetbrains.mps.generator.extensions.common`.

## Related root concepts

- `ModelAttributeDeclaration` — rootable, declares an attribute key (its `name` is the key).
- `ModelAttributes` — rootable, groups `ModelAttributeDeclaration`s.
- `StringAttributeValue` — string value for a `ModelAttributeAssignment`.
