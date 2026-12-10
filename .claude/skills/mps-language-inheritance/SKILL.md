---
name: mps-language-inheritance
description: Investigate inheritance between MPS languages and between concepts — extended languages, superconcepts, implemented interfaces, sub-/assignable concepts, and cross-language specialization. Use when tracing language hierarchies, finding extension points, or checking concept assignability.
type: reference
---

# MPS Language and Concept Inheritance

## Loading companion skills

Companion names in this skill are lazy dependencies: load only those relevant to the current task. If this skill came from an MCP server, use the host's skill loader to resolve the companion's unique discovered entry URI on the same host-assigned originating server. If the host has no server-backed skill loader, stop and report that limitation; do not silently fall back to a filesystem copy. If this skill came from a filesystem catalog, load the named sibling from that same catalog at `<skills-root>/<skill-name>/SKILL.md`, even if remote skill loaders are also available. Do not invent a tool name or server endpoint.

Two layers of inheritance matter in MPS: module-level (one language `extends` another) and concept-level (concepts inherit superconcepts and implement interface concepts).

## Critical Directives

- **A concept that inherits from another language's concept needs its language to extend that language, directly or through languages it extends.** The rule, as MPS checks it:
    * A super-concept (`extends` of a concept) from a language that is not extended is an **error** on the concept: `language <L> of concept <C> is not extended by <this language>` (quick fix `AddExtendedLanguage_QuickFix`).
    * An interface concept's `extends` (an interface it extends) from a language that is not extended is the same error, on the interface.
    * An interface a concept implements (`implements`) from a language that is not extended is only a **module warning**: `Subconcepts for language <L> found, missing extends dependency`. Each error case above adds the same warning. Marker interfaces are exempt from all of it.
    * An extension reached through another extended language counts: if language `L3` extends `L2` and `L2` extends `L1`, a concept of `L3` may extend a concept of `L1`.
    * `jetbrains.mps.lang.core` is extended implicitly and never needs declaring.
    * A child or reference target from another language needs only a dependency, not an extension.
- **The module warning is not in a clean verdict.** `mps_mcp_check_root_node_problems` on a language module with no other problem answers `no problems found` and lists the missing extension under `details.moduleProblems` (also there with `perRoot: true`); in a plain (not `perRoot`) check of a module that has errors, the warning is in the module object's `problems` instead. A check of the structure model shows only the super-concept error. To audit a language's extensions, check the module and read both places.
- **`GET_ALL_SUPERCONCEPTS`** gives the full transitive closure in a single call — prefer it over recursive walking of `superConcept` / `superInterfaces`.
- **`IS_SUBCONCEPT_OF`** is the fastest way to verify a single assignability question; do not enumerate `GET_SUB_CONCEPTS` and search by hand.

## Module-Level Inheritance (Language Extension)

One language can inherit the structure and functionality of another via an "extends" relationship.

1. **Tool**: `mps_mcp_get_project_structure` with `includeDependencies: true`; without it the module record has no `extendedLanguages`.
2. **Workflow**: check the `extendedLanguages` field in the response for the target language. It lists the direct parents the language declares; the implicit `jetbrains.mps.lang.core` is not listed.
3. **Hierarchy tracing**: the closure is the declared parents, their parents, and so on. For the languages of one project, one call with `moduleKind: "Language"` and `includeDependencies: true` returns every language's `extendedLanguages` at once (above about 20 KB the result is a temp file: raise `maxInlineBytes` or read the file); otherwise call the tool again for each parent.
4. **Not extension**: an entry in `dependencies` or `usedLanguages` is not an extended language (an `Extends` dependency is listed only under `extendedLanguages`), even when the language's concepts implement that language's interfaces.

## Concept-Level Inheritance

### Upward Hierarchy (Ancestors)

* **Direct ancestors**: use `mps_mcp_get_concept_details`. The response includes:
    * `superConcept`: immediate parent concept.
    * `superInterfaces`: immediate implemented interface concepts.
    * `superConceptContainingProject` and `superInterfaceDetails[*].containingProject` when an ancestor comes from another open MPS project and is read-only from the selected project.
* **Full closure**: use `mps_mcp_query_structure` with `GET_ALL_SUPERCONCEPTS`. It returns one flat list of the concept's super-concepts and interfaces at every level, the concept itself excluded (`BaseConcept` included for a concept), in no particular order and with no depth. Each record carries its own `superConcept` and `superInterfaces`, so every step of the path through which an ancestor is inherited (`Shape implements IColored` for a `Circle` that extends `Shape`) can be read off this result except the first: the queried concept's own `superConcept` and `superInterfaces` come from `mps_mcp_get_concept_details`.
* **Where an inherited feature is declared**: `mps_mcp_get_concept_details` lists inherited properties, children and references with the concept's own. The middle part of a feature's `featureId` (`<langUUID>/<conceptId>/<featureId>`) is the id of the concept or interface that declares it, and its `sourceNode` is in that declaration's structure model (`mps_mcp_query_nodes` `GET_PARENT` on the `sourceNode` gives the declaration itself).

### Downward Hierarchy (Descendants)

* **Specializations**: use `mps_mcp_query_structure` with `GET_SUB_CONCEPTS` to find all concepts (direct and indirect) inheriting from a base — abstract ones and the queried concept itself included. On an interface it returns the interfaces extending it and the concepts implementing it.
* **Implementations**: use `GET_ASSIGNABLE_CONCEPTS` to retrieve only the non-abstract, non-interface concepts that can be instantiated: the queried concept itself when it is concrete, and every concrete sub-concept or implementor, also those that inherit an interface through a super-concept.
* **Which concepts can fill a role**: read the role's target concept from `mps_mcp_get_concept_details` (an inherited role is listed with its target), then ask `GET_ASSIGNABLE_CONCEPTS` for that target. Without `languageRefs` both operations search every language in the repository; pass `languageRefs` to restrict them. The answer is structural: it also lists a concept whose language misses the extension its super-concept needs.

## Strategic Analysis

* **Verification**: use `mps_mcp_query_structure` with `IS_SUBCONCEPT_OF` to check if concept A inherits from concept B (or implements interface B, directly or through any ancestor). It answers `true` for A = B.
* **Cross-language extension**: compare the `languageReference` of a concept with that of its `superConcept`. Different references indicate a language boundary specialization; foreign-project ancestors are marked explicitly with the containing-project fields. Then check the extension rule in the Critical Directives.
* **Discovery**: use `mps_mcp_search_concepts` to find base concepts (e.g. "Statement") for extension (`scope:"all"` also finds a base language in another open project, marked).
* **Implicit imports**: a model that uses a language also sees the accessory models of that language and of the languages it extends, without importing them.

## Best Practice

Identify extension points by first checking high-level `extendedLanguages` via `mps_mcp_get_project_structure`, then use `mps_mcp_get_concept_details` to pinpoint cross-language concept specializations.

## Related Skills

- **`mps-language-analysis`** — start here when you need general language inspection, not just inheritance.
- **`mps-aspect-structure-concepts`** — when you intend to define new concepts (with their own super/interface lists).
- **`mps-aspect-accessories`** — for `extendedLanguages` vs `usedLanguages` semantics at module level.
