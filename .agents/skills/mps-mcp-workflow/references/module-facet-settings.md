# Module Facet Settings

## Settings replace the facet's whole saved state

`settingsJson` is not merged into the facet's current settings: it becomes the facet's entire saved state, and every setting you leave out is gone (the facet falls back to its default where it has one). To change one setting of an existing facet:

1. `mps_mcp_get_module_facets(moduleName)`: copy that facet's `persistedFacets[].memento` (structured form, below); it is accepted as `settingsJson` as it is. Send the object under `memento`, not the whole entry with `type` (that is refused).
2. Change only the setting you mean, and send the whole memento as `settingsJson`.
3. Read it back with `mps_mcp_get_module_facets`: `persistedFacets` and `activeFacets` agree and `discrepancies` is empty.

The answer's `warnings` name what a write lost or changed: settings the facet had before and no longer has, or that you left out and that fell back to a different default (`ext (was 'yes', now the default 'no')`; the whole previous settings then come back as `data.previousSettings`, ready to resend), a supplied value saved as a different value (case-only changes, the same path written with or without a macro, and the `generator` facet's `planModel` are not reported), fewer children of a type than supplied, and a `java` facet with `compile: mps` but no location for its generated classes. Treat each as a mistake to repair unless you meant it. `enabled=false` removes the facet and returns its settings in `data.previousSettings` too; `enabled=true` without `settingsJson` on a facet the module already has changes nothing (a warning says so).

`mps_mcp_update_module_facet` accepts `settingsJson` in the two MPS `Memento` forms below. Parsing completes into a temporary memento before the module descriptor is replaced. Invalid JSON or an invalid shape returns `INVALID_REQUEST` with the full failing path and leaves the existing facet settings unchanged.

## Flat form

A JSON object without a structured discriminator is a flat string-to-string store. Primitive values are stringified, so `{"port": 8080, "debug": true}` stores `"8080"` and `"true"`. This includes primitive fields named `properties` or `children`; `{"properties": "value"}` remains a valid flat memento. Existing leniency for other non-primitive flat values is unchanged: they are ignored, except a top-level `memento` / `stateMemento` object (a whole `mps_mcp_get_module_facets` entry), which is refused. `text` is the exception because it selects format, so a present non-primitive `text` is always rejected.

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

Before the descriptor changes, the settings are loaded into a scratch instance of the facet and saved back. Settings it cannot load are refused (`INVALID_REQUEST`, nothing changes). A supplied property or child type the facet does not save back is one it ignores: the call succeeds with a `warnings` entry naming the ignored and the kept settings. The ignored keys are still written to the module file, and `mps_mcp_get_module_facets` then lists the facet under `discrepancies`; send the settings again without them. A facet may also add defaults or normalize values (paths to `${module}` macros, `TRUE` to `true`), which is not reported. A facet type that is not applicable to the module kind is kept with a warning. DevKits save no facets and are refused.

The five facet types are `java`, `tests` (no settings), `generator`, `plaintext` and `documentation`; `mps_mcp_list_facet_types` with `moduleName` says which apply to a module.

### The Java facet (`java`)

Every solution, language and generator has one (`mps_mcp_create_module` adds it). A new solution's settings:

```json
{"properties": {"compile": "mps", "classes": "mps", "ext": "no"},
 "children": [{"type": "classes", "properties": {"generated": "true", "path": "${module}/classes_gen"}}]}
```

| setting | values | meaning |
|---|---|---|
| `compile` | `mps`, `ext`, `off` | MPS compiles the module into `classes_gen`; the classes are compiled outside MPS (IntelliJ IDEA, a JPS or Ant build) and only expected; not compiled at all. Any other value, `MPS` included (the values are case-sensitive), is saved as `off`. A Java Application run configuration, and any JUnit configuration other than a single test-case root, needs `mps`: with `ext` or `off` it is refused with `compileInMPS=false` |
| `classes` | `mps`, `provided`, `off` | MPS loads the classes with its own reloadable classloader; the module's origin (a library) provides the classloader; no classes are loaded |
| `ext` | `yes`, `no` | the module contributes MPS extensions (`yes` for languages and plugin solutions); `no` for ordinary and runtime solutions |
| `languageLevel` | `JAVA_7`, `JAVA_8`, `JAVA_8_NO_LAMBDA`, `JAVA_9`, `JAVA_10` | optional; absent means `JAVA_8` for `compile: mps` and `JAVA_10` otherwise, so switching `compile` changes the effective level of a module that has none. An unknown value is refused |
| child `classes` | `generated: "true"`, `path` | where MPS puts compiled classes. Without a `path`, a module with `compile: mps` still makes "successfully" but nothing is compiled, and a run fails with `ClassNotFoundException` |
| child `library` (0..n) | `location` | a jar or folder on the module's compile and run classpath, e.g. `{"type": "library", "properties": {"location": "${module}/lib/stock.jar"}}`. Referring to the jar's classes from models also needs a `java_classes` model root, which no MCP tool adds |
| child `source` (0..n) | `location` | an additional Java source folder |

To switch a module between compiled by MPS and compiled outside, change only `compile` in the full memento (step 1–3 above); keep `classes`, `ext`, `languageLevel`, the `classes` child and every `library`. A module that was never compiled by MPS may have no `classes` child, or one without `path`: when switching to `mps`, add `{"type": "classes", "properties": {"generated": "true", "path": "${module}/classes_gen"}}` or give the existing one a `path` (a generator stored inside its language uses its own folder's `classes_gen`). After switching to `mps`, an incremental `MAKE` of the module compiles its existing `source_gen` into `classes_gen`; then the run configuration can be created. Switching a module to `ext` or `off` is a change to how the user builds it — do it only when asked.

The Custom Generation facet (`generator`) keeps only `planModel`, a generation plan model reference; prefer `mps_mcp_update_module` `SET_GENERATION_PLAN`, which writes it with validation.

The Plain text output facet (`plaintext`) keeps `root`, the output folder for files generated into it (a path; `${module}` stands for the module's folder, e.g. `{"root": "${module}/text_gen"}`), and `folders` (`true` by default: files go into a sub-folder per model name; Java files still follow their package). Without `root` it uses the module's output path, `source_gen`. The Documentation facet (`documentation`) keeps `doc_src`, its output folder (default `${module}/doc_gen`). A generation plan branch sends its files to either with the `targetFacet` model attribute `plaintext` / `documentation` (see `references/model-attributes.md` in the `mps-aspect-generation-plan` skill root after loading that companion skill from the same origin).
