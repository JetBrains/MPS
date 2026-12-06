# Module Facet Settings

`mps_mcp_update_module_facet` accepts `settingsJson` in the two MPS `Memento` forms below. Parsing completes into a temporary memento before the module descriptor is replaced. Invalid JSON or an invalid shape returns `INVALID_REQUEST` with the full failing path and leaves the existing facet settings unchanged.

## Flat form

A JSON object without a structured discriminator is a flat string-to-string store. Primitive values are stringified, so `{"port": 8080, "debug": true}` stores `"8080"` and `"true"`. This includes primitive fields named `properties` or `children`; `{"properties": "value"}` remains a valid flat memento. Existing leniency for other non-primitive flat values is unchanged: they are ignored. `text` is the exception because it selects format, so a present non-primitive `text` is always rejected.

## Structured form

A `properties` object, a `children` array, or a present primitive `text` selects structured form:

```json
{
  "properties": { "port": 8080, "debug": true },
  "text": "optional text",
  "children": [
    { "type": "childType", "properties": { "key": "value" } }
  ]
}
```

- `text`, when present at any depth, must be a JSON primitive. Strings, numbers, and booleans are stringified; null, objects, and arrays are rejected. Omission is valid, and an empty string is preserved.
- In structured form, a present `properties` must be an object and a present `children` must be an array. Primitive entries inside `properties` are stringified as in flat form.
- Every child must be an object with a present, non-null primitive `type`. Numeric, boolean, and empty-string types retain their existing stringification. Children follow the same rules recursively.
- `enabled=false` ignores `settingsJson`, including malformed input, and disables the facet.

## What the facet keeps

Before the descriptor changes, the settings are loaded into a scratch instance of the facet and saved back. Settings it cannot load are refused (`INVALID_REQUEST`, nothing changes). A supplied property or child type the facet does not save back is one it ignores: the call succeeds with a `warnings` entry naming the ignored and the kept settings (a facet may still add defaults or normalize values, which is not reported). A facet type that is not applicable to the module kind is kept with a warning. DevKits save no facets and are refused.

The Custom Generation facet (`generator`) keeps only `planModel`, a generation plan model reference; prefer `mps_mcp_update_module` `SET_GENERATION_PLAN`, which writes it with validation.

The Plain text output facet (`plaintext`) keeps `root`, the output folder for files generated into it (a path; `${module}` stands for the module's folder, e.g. `{"root": "${module}/text_gen"}`), and `folders` (`true` by default: files go into a sub-folder per model name; Java files still follow their package). Without `root` it uses the module's output path, `source_gen`. The Documentation facet (`documentation`) keeps `doc_src`, its output folder (default `${module}/doc_gen`). A generation plan branch sends its files to either with the `targetFacet` model attribute `plaintext` / `documentation` (see `references/model-attributes.md` in the `mps-aspect-generation-plan` skill root after loading that companion skill from the same origin).
