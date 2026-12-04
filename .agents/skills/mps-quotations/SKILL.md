---
name: mps-quotations
description: >-
  Use when writing or debugging MPS quotations and anti-quotations — "node literals" that create SNode trees inline in behavior, typesystem, intentions, generator, and other model code. Covers heavy quotations (`Quotation`, `<...>`), light quotations (`NodeBuilder`, constructor-style for bootstrapping), and the four anti-quotation varieties: child (`%(...)%`), list (`*(...)*`), reference (`^(...)^`), property (`$(...)$`). Reach for this skill whenever the task involves splicing runtime values into quoted node trees or choosing between heavy and light quotations.
type: reference
---

# MPS Quotations and Anti-quotations

## Loading companion skills

Companion names in this skill are lazy dependencies: load only those relevant to the current task. If this skill came from an MCP server, use the host's skill loader to resolve the companion's unique discovered entry URI on the same host-assigned originating server. If the host has no server-backed skill loader, stop and report that limitation; do not silently fall back to a filesystem copy. If this skill came from a filesystem catalog, load the named sibling from that same catalog at `<skills-root>/<skill-name>/SKILL.md`, even if remote skill loaders are also available. Do not invent a tool name or server endpoint.

A **quotation** is a node literal — a concise expression that evaluates to an `SNode` (or tree of `SNode`s) at runtime. Instead of building nodes manually via the smodel API, you write the desired structure in the target language syntax and let MPS wrap it. Anti-quotations ("antiquotations") are escape holes inside a quotation where a runtime expression is spliced in.

**Required used language:** `jetbrains.mps.lang.quotation` (UUID `3a13115c-633c-4c5c-bbcc-75c4219e9555`)

## Critical Directives

- **Quotations do not call behavior constructors**, heavy or light: `<Car()>` produces an `SNode` of concept `Car` without running its constructor (light checked live: a property the constructor sets stays at its default; heavy by the generated code, which uses the same `SNodeBuilder.init`). Set those values in the quotation, or use `new node<Car>()` (smodel API) when you need the constructor to run.
- Use the **concept identifier inside a quotation, not an alias.** Write `<IntegerType>`, not `<int>`.
- All four anti-quotation kinds attach via the inherited `smodelAttribute` role on any `BaseConcept`. The anti-quotation node is a *sibling attribute* of the host node, **not** a replacement child. The runtime substitution happens during materialisation. See `references/antiquotations.md`.
- **Placeholder values are validated.** The write tools run the quoted concept's validators and setters on quoted nodes, as the editor does: a refused value is left unset, with a warning. Give a placeholder a value its constraints accept; a property antiquotation replaces it at run time. Details: "Constraints" in `references/json-format.md` in the `mps-node-editing` skill root after loading that companion skill from the same origin.
- **`ListAntiquotation` constraint:** the list role must contain at least one placeholder child before you can activate a list antiquotation. The placeholder is replaced at runtime with zero-or-more nodes.
- **A list antiquotation's expression must be a `list<? extends node<>>`.** An `nlist` from a link access passes; a `sequence` (`.where`, `.select`, `.concat`) is a type error until you append `.toList`.
- **A property antiquotation's expression has the property's type** (`int` for an `integer`) when `stringValueMigrated` is `true`; set that flag in every blueprint. With the flag false the expression must be a `string`.
- **No nesting of heavy quotations.** A `Quotation` may not lie anywhere under another `Quotation`, and an antiquotation may not lie inside another antiquotation's expression ("cannot be child"). Build the inner node in a helper method or a local and splice that in. Light quotations (`NodeBuilder`) may nest.
- **A reference between two nodes of the same quotation needs no antiquotation**: the built copy refers to the built target (`references/heavy-quotation.md`).
- **Spliced nodes are copied** when they have a parent or belong to a model (both forms use `copyIfNecessary`), so `*(this.steps)*` or `# this.steps` leaves the original intact. Write the link access as is. Do not add `.copy`: it copies one node, so `this.steps.copy` fails ("type nlist<…> is not a subtype of node<…>"). Do not add `.select({it => it.copy})` either: it only makes a `sequence`, which a heavy list antiquotation rejects until you append `.toList`.
- `PropertyAntiquotation.propertyId` and `ReferenceAntiquotation.linkId` are filled by the editor when you type `$` / `^`. **Headless (MCP), copy the feature's `featureId` from `mps_mcp_get_concept_details`**; the property/reference antiquotation intentions need an editor cell and are not offered. `mps_mcp_check_root_node_problems` names a missing id. See `references/property-and-reference-ids.md`.
- Prefer **heavy quotation** (`<...>`) for readability; switch to **light quotation** (`NodeBuilder`) for bootstrapping (the target language can't be a `used language`), for generators-of-generators, or when nesting depth makes embedded syntax unreadable. In the IDE a language's own behavior model can heavy-quote its own concepts (checked live). See `references/heavy-vs-light.md`.
- `NodeBuilderInitLink.expression` (cardinality 0..1) is deprecated since 2019.2; it is still in the structure, but do not use it. Use `initValue` with a `NodeBuilderExpression` instead.
- Edit quotation-bearing models through MPS MCP tools (`mps_mcp_insert_root_node_from_json`, `mps_mcp_update_node`). Do not hand-edit `.mps` files.
- Validate with `mps_mcp_check_root_node_problems`; quotations frequently expose missing used-languages on the host model (the quoted concept's language must be a *used language*, not just a dependency).

## Common-Path Workflow

1. Add `jetbrains.mps.lang.quotation` to the host model's **used languages**, plus the language whose concepts will be quoted.
2. In the editor, type `<` in an expression position to insert a `Quotation`, then type the desired surface syntax of the quoted node. The quoted concept must be available as a used language; otherwise switch to `NodeBuilder`.
3. To inject runtime values, place the caret inside the appropriate cell and type:
   - `%` — child antiquotation (replaces the child node)
   - `*` — list antiquotation (replaces a list-position node; requires a placeholder child first)
   - `^` — reference antiquotation (replaces a reference target)
   - `$` — property antiquotation (replaces a property value)
4. For bootstrapping or deep nesting, use the *Convert to Light Quotation* intention (`ConvertToNodeBuilder`; apply it through `mps_mcp_apply_intention` with the `Quotation` node itself as `nodeReference`), or insert a `NodeBuilder` directly. The conversion is one-way.
5. Validate with `mps_mcp_check_root_node_problems`; rebuild the host language if needed.

Through MCP, insert the whole quotation as a JSON blueprint: `references/antiquotation-blueprint.md` (heavy, all four kinds) and `references/light-quotation-values.md` (light, multiple roles and references) hold checked shapes.

## When To Use Which Form

| Situation | Recommended form |
|---|---|
| Short, readable node literal in behavior / typesystem / intentions code | Heavy quotation |
| One or more children computed at runtime | Heavy quotation + child/list antiquotation |
| A property computed at runtime | Heavy quotation + property antiquotation |
| A reference target resolved at runtime | Heavy quotation + reference antiquotation |
| Bootstrapping (generating language infrastructure) or concept not importable | Light quotation (`NodeBuilder`) |
| More than 3 levels of nesting where embedded syntax is confusing | Light quotation (`NodeBuilder`) |

## Related Skills

- `mps-aspect-behavior` — behavior bodies frequently use quotations to build sub-trees; remember constructors do not fire when materialising a quotation.
- `mps-aspect-typesystem` — `<TypeConcept>` literals inside rule bodies are heavy quotations; the typesystem model typically imports `jetbrains.mps.lang.quotation` as a used language. The `:==:`/`:<=:` body shapes are in `references/json-blueprints/operator-mapping-and-examples.md` in the `mps-aspect-typesystem` skill root after loading that companion skill from the same origin.
- `mps-aspect-generator` — template macros are a different mechanism for building target trees; quotations are used in non-template code (filters, mapping scripts, conditions) within the generator model.
- `mps-aspect-migrations` — `<NewConcept>` plus `^(oldNode.target)^` is the canonical shape inside migration rewrite scripts (`references/antiquotation-reference.md` includes the verbatim example).
- `mps-aspect-intentions` — the `replace_invokeOperation_with_compactInvoke` example shipping with the closures language uses `<%(...)%>` + `*(...)*` to rebuild an expression tree.
- `mps-aspect-structure-concepts` — when the quoted concept's link/property metadata is needed; `propertyId` / `linkId` encode the persistent form of those declarations.
- `mps-model-manipulation` — the smodel operations and BaseLanguage expressions used inside antiquotation `expression` slots; for the spliced expression open only `references/dot-expression-basics.md` in the `mps-model-manipulation` skill root after loading that companion skill from the same origin.

## Reference Index

- Open `references/heavy-vs-light.md` when deciding between `Quotation` and `NodeBuilder` — the surface trade-offs, the bootstrapping rationale, and the recommendation table for typical situations.
- Open `references/heavy-quotation.md` when authoring a basic `Quotation` (`<...>`) — concept structure, the `quotedNode`/`smodelAttribute`/`modelToCreate` roles, JSON blueprint, and the verbatim `MoneyType` example from the baseLanguage.money generator.
- Open `references/antiquotations.md` for the full antiquotation catalog — the four kinds at a glance, attachment mechanism via `smodelAttribute`, syntax (`%`/`*`/`^`/`$`), the `AbstractAntiquotation` interface, the `Antiquotation` (child) shape, the rules across the kinds (no nesting, copies, ids), and the closures-intention worked example combining child + list antiquotations.
- Open `references/antiquotation-blueprint.md` for a checked JSON blueprint of a heavy quotation with all four antiquotation kinds (placeholders, ids, fixed siblings).
- Open `references/antiquotation-list.md` when working with `ListAntiquotation` (`*(...)*`) — placeholder requirement, expression type (`list<? extends node<>>`; `.toList` for a sequence), copies, and how it cooperates with fixed siblings in multi-cardinality roles.
- Open `references/antiquotation-property.md` when writing or debugging a `PropertyAntiquotation` (`$(...)$`) — the expression typing rule (`stringValueMigrated`), concept structure, `propertyId` / `name_DebugInfo` properties, and the full JSON printout from the quotation editor test.
- Open `references/antiquotation-reference.md` when a runtime reference target must be spliced — `ReferenceAntiquotation` (`^(...)^`) shape, `linkId` / `role_DebugInfo` properties, and the migration-script example creating a `NewComponentRef` whose target is computed at runtime.
- Open `references/property-and-reference-ids.md` for the encoded id formats used by `PropertyAntiquotation.propertyId` and `ReferenceAntiquotation.linkId` — `language-uuid/concept-id/property-or-link-id` — where the id comes from (the editor, or `featureId` from `mps_mcp_get_concept_details` headless), and how `mps_mcp_check_root_node_problems` reports a wrong id.
- Open `references/light-quotation-values.md` for light-quotation values: a `NodeBuilderList` or one `# expr` for a multiple role, a reference link, typed property values, required links, and a checked blueprint.
- Open `references/light-quotation.md` when using `NodeBuilder` — the constructor-style notation, `NodeBuilderNode` / `NodeBuilderInitLink` / `NodeBuilderInitProperty` / `NodeBuilderExpression` (`#`) concept structure, deprecation note on `NodeBuilderInitLink.expression`, JSON blueprint, and the verbatim nested-NodeBuilder example from `jetbrains.mps.kotlin.smodel.behavior`.
- Open `references/model-and-node-id.md` when the quotation needs to land in a specific model or with a specific node id — `ModelNodeInitializer` shape and JSON blueprint.
- Open `references/concept-catalog.md` for the quick lookup table — FQNs and aliases of every `jetbrains.mps.lang.quotation.structure.*` concept, plus the key role names and cardinalities used in JSON blueprints.
- Open `references/source-locations.md` for paths inside the MPS repository — where to find structure/behavior/typesystem/editor of the quotation language, generation+editor test cases, and the source models behind every example used in this skill.
