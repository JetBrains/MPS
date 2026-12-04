---
name: mps-lang-core-xml
description: Use when authoring XML documents as MPS root nodes or building XML-generating generator templates with jetbrains.mps.core.xml — covers XmlFile, XmlDocument, prolog (XML declaration, DOCTYPE, processing instructions, comments), elements, attributes, CDATA, entity references, and macro attachment via the smodelAttribute role for templates that emit XML output.
type: reference
---

# jetbrains.mps.core.xml Language

## Loading companion skills

Companion names in this skill are lazy dependencies: load only those relevant to the current task. If this skill came from an MCP server, use the host's skill loader to resolve the companion's unique discovered entry URI on the same host-assigned originating server. If the host has no server-backed skill loader, stop and report that limitation; do not silently fall back to a filesystem copy. If this skill came from a filesystem catalog, load the named sibling from that same catalog at `<skills-root>/<skill-name>/SKILL.md`, even if remote skill loaders are also available. Do not invent a tool name or server endpoint.

`jetbrains.mps.core.xml` is an MPS language for authoring and generating XML documents inside MPS models. It is used either for **direct XML authoring** (an `XmlFile` root holds a complete document) or for **generator templates** (an `XmlFile` carries `RootTemplateAnnotation` and macros via `smodelAttribute` child roles).

**Language reference:** `l:479c7a8c-02f9-43b5-9139-d910cb22f298:jetbrains.mps.core.xml`

## Critical Directives

- **Wrap everything in `XmlFile → XmlDocument`.** `XmlFile` is the only rootable concept. `XmlDocument.rootElement` has cardinality 1 — put the root there, not in `content`.
- **`XmlProlog` is optional (`0..1`).** Omit it entirely when no prolog is needed.
- **The output file is `<XmlFile.name>.<fileExtension>`** (`fileExtension` empty = `xml`), in the model's `source_gen` folder. A root template's output keeps the template's `name` unless a `$PROPERTY$` on `name` computes it (`node.name`); without one, every input root writes the same file, and the make only warns (`Duplicate unit name … output likely corrupt`) while answering `success:true`. See [references/text-output.md](references/text-output.md).
- **Attribute values are lists of `XmlValuePart`; use one `XmlTextValue` per value.** A plain string is a single `XmlTextValue`. Two adjacent `XmlTextValue`s are a line break inside the value (newline plus tabs), so in a template compute the whole value in one `$PROPERTY$`. An attribute with no `value` children is written `name=""`; there is no valueless (boolean) attribute.
- **Do not escape text yourself.** The text gen escapes `&` and `<` in text, and `&`, `"` and `<` in attribute values. It leaves an `&` that already starts a reference (`&amp;`, `&#38;`, `&name;`) alone. `XmlCDATA` and comments are written raw. See the escaping table in [references/text-output.md](references/text-output.md).
- **Layout is the text gen's. Two switches and one habit:**
  - Prolog items go on one line unless an empty `XmlWhitespace` sits between them.
  - An empty element is `<x></x>` unless `XmlElement.shortEmptyNotation` is `true` (`<x />`).
  - `XmlComment` joins its lines with nothing in between, so put the spaces into the line texts.
- **Property name asymmetry:** `XmlText` / `XmlSingleLineText` use the property `value`. `XmlTextValue` (attribute value part) uses the property `text`. Do not swap them.
- **In generators, macros go in the `smodelAttribute` child role** of the node they annotate — not as siblings in `content` or `attributes`.
- **Subclass the base types.** Extend `XmlBaseAttribute` (not `XmlAttribute`) and `XmlBaseElement` (not `XmlElement`) when defining custom concepts for derived languages.
- **Do not hand-edit serialized `.mps` files.** Use MPS MCP node tools for all changes.

## Common-Path Workflow

1. Add `jetbrains.mps.core.xml` as a used language on the target model. For generator templates, also add `jetbrains.mps.lang.generator`.
2. Create an `XmlFile` root node with a `name`. The `name` is the output file name without its extension; set `fileExtension` for anything other than `.xml`. In a generator template, give `name` a `$PROPERTY$` that computes it from the input node.
3. Add an `XmlDocument` child in role `document`. Optionally add an `XmlProlog` for declarations/comments/PIs.
4. Build the document tree under `XmlDocument.rootElement` and the inner `content` lists.
5. For generator templates:
   - attach `RootTemplateAnnotation` to the `XmlFile` via `smodelAttribute`, plus a `Root_MappingRule` that names the template;
   - attach macros (`PropertyMacro`, `IfMacro`, `LoopMacro`, `CopySrcListMacro`, …) to inner nodes via their `smodelAttribute` role (Patterns 9 and 10 in [references/generator-templates.md](references/generator-templates.md));
   - give reduction templates an `XmlElement` with a `TemplateFragment`.

   `jetbrains.mps.core.xml` has no runtime modules, so the language needs no Generation Target for it.
6. Validate with `mps_mcp_check_root_node_problems`.
7. MAKE, then read the file (`read_file` on `source_gen/<model path>/<name>.<ext>`), and parse it if it matters. After a change to a template, MAKE the language, then the consumer with `rebuild: true`: an incremental make of the consumer answers "Nothing to make" and keeps the old file, because only a change to the consumer's own model marks it for generation.

## Related Skills

- `mps-aspect-generator` — for generator-side macro design that produces these XML templates.
- `mps-aspect-textgen` — for the text-serialization layer that turns these XML trees into output files.
- `mps-node-editing` — generic JSON-blueprint node creation/replacement workflow.

## Reference Index

- Concept catalog — open when you need exact concept names, properties, cardinalities, or aliases for any document, prolog, element, attribute, or content node. See [references/concept-catalog.md](references/concept-catalog.md).
- JSON blueprint patterns — open when constructing or editing concrete XML trees as JSON for `mps_mcp_insert_root_node_from_json`, `mps_mcp_update_node`. Includes minimal files, prolog with declarations, DOCTYPE, comments, attributes, mixed values, CDATA and processing instructions. See [references/json-blueprints.md](references/json-blueprints.md).
- Generator templates — open when a generator should emit XML: a root `XmlFile` template with its name macro (Pattern 9) and a reduction template producing an `XmlElement` (Pattern 10), as `blueprint.py` programs. See [references/generator-templates.md](references/generator-templates.md).
- Text output — open before deciding a file's name, folder or layout, or when the written file differs from the model: file naming in templates, prolog line breaks, `shortEmptyNotation`, attribute-value parts, comment lines, the escaping table. See [references/text-output.md](references/text-output.md).
- Rules and pitfalls — open when a node validates but the rendered XML is wrong, when attribute/value naming feels inconsistent, or before subclassing element/attribute concepts. See [references/rules-and-pitfalls.md](references/rules-and-pitfalls.md).
- Language dependencies — open when setting up a new model that uses XML concepts, or when wiring generator templates that mix XML with generator macros. See [references/language-dependencies.md](references/language-dependencies.md).
