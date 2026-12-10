---
name: mps-aspect-accessories
description: Wire MPS module and model dependencies, used languages, used devkits, extended languages, runtime solutions, accessory models, and language/dependency versions. Use when adding/removing module dependencies, importing languages or devkits into a model, declaring runtime solutions, or shipping accessory content visible to consumers without explicit import.
type: reference
---

# MPS Module and Model Dependencies, Accessory Models

## Loading companion skills

Companion names in this skill are lazy dependencies: load only those relevant to the current task. If this skill came from an MCP server, use the host's skill loader to resolve the companion's unique discovered entry URI on the same host-assigned originating server. If the host has no server-backed skill loader, stop and report that limitation; do not silently fall back to a filesystem copy. If this skill came from a filesystem catalog, load the named sibling from that same catalog at `<skills-root>/<skill-name>/SKILL.md`, even if remote skill loaders are also available. Do not invent a tool name or server endpoint.

This skill covers the *wiring* layer of an MPS language — the module descriptor (`.mpl`) and the per-model imports — and the special role of **accessory models** and **runtime solutions**.

**Note**: accessory wiring does not introduce a new aspect model or stereotype; it edits the existing language descriptor and model imports. When you do need to create a new aspect or stereotyped model, see [aspect-model-stereotypes.md](references/aspect-model-stereotypes.md) for the canonical aspect IDs and `@stereotype` values.

## Critical Directives

- **Prefer MCP wiring tools over hand-editing `.mpl` XML.** Hand-editing can silently corrupt the module descriptor. A language's runtime solutions and accessory models have no MCP tool: change them with one Console command through `LanguageDescriptor` (`references/descriptor-console-edits.md`), not by editing the `.mpl`. Hand-edit a descriptor only when the user allows it; then make a backup, edit only the targeted block, and rebuild the module so MPS re-reads it.
- **Don't hand-edit `languageVersions` / `dependencyVersions`.** These are the *consumer-side* stamps recording which version of another language a module was last migrated against; MPS maintains them. Use the MPS "Update language/dependency versions" action.
- **A language's OWN version is a different number**, exposed as `languageVersion` on every Language module in `mps_mcp_get_project_structure` and derived from the migration scripts by `mps_mcp_update_module(operation = "SYNC_VERSION")` (`max(fromVersion) + 1`, computed for you; there is no way to set it to an arbitrary value). It is the integer a migration script's `fromVersion` gates on, and both `MigrationScript` and `PureMigrationScript` get it from their node factory when created through a factory-running path — never set it by hand. Never hand-edit it in the `.mpl`, and never "fix" a migration by refreshing the consumer stamps instead — that marks the migration as already applied. See [module-info-fields.md](references/module-info-fields.md) and the `mps-aspect-migrations` skill.
- **Generator modules have their own dependency list.** Add target-language deps to the generator, not the parent language.
- **Used languages auto-import** when nodes are created or updated via `mps_mcp_create_root_node` (when given a qualified concept name or `c:` `conceptReference`), `mps_mcp_insert_root_node_from_json`, `mps_mcp_update_root_node_from_json`, and `mps_mcp_update_node`. The response lists them in `addedUsedLanguages` / `addedUsedLanguageDetails` (foreign ones marked; undo with `mps_mcp_model_used_language` DELETE). A failed write undoes the imports it made (node-factory side effects are not undone). Manually add a used language only for hand-written code or implicit dependencies.
- **A runtime solution holds the *stable* part of generation** (code that doesn't vary with the model). Generate thin code that calls it; don't regenerate it. No MCP tool wires the language's `<runtime>` block — see `references/runtime-solutions.md`. A consumer that makes and runs does not prove the declaration: check the language's `runtimeModules`.
- **An accessory model that uses its own language is "do not generate"** (`mps_mcp_update_model SET_DO_NOT_GENERATE`), or the language's module check errors. Consumers reference its roots without an import; add none.

## Rule of Thumb — Dependency vs. Used Language

- If a concept is **used in your language definition** → add a `usedLanguage`.
- If a Java class is **referenced in hand-written code** → add a `dependency` with the right scope.

## MCP Tools Quick Reference

- Module-level: `mps_mcp_module_dependency`, `mps_mcp_get_project_structure`.
- Model-level: `mps_mcp_model_dependency`, `mps_mcp_model_used_language` (kind = `language` or `devkit`).
- Module creation: `mps_mcp_create_module(type="solution", …)` for a runtime solution.
- A language's runtime solutions and accessory models: no tool; one Console command (`mps_mcp_parse_java_and_insert` with `insert.mode: "console"`, then `mps_mcp_run_console_command`), see `references/descriptor-console-edits.md` and the `mps-console` skill.

## Common Workflow

1. **Inspect** existing wiring: `mps_mcp_get_project_structure(startingPoint=<module>)` for the module descriptor, `mps_mcp_get_project_structure` for traversal.
2. **Diagnose** the symptom against the pitfalls table (`references/pitfalls.md`).
3. **Apply** the right MCP tool at the right layer (module vs. model vs. accessory).
4. **Rebuild** the module so MPS re-reads the descriptor.

## Related Skills

- **`mps-language-inheritance`** — when you need the difference between `extendedLanguages` and `usedLanguages` in detail.
- **`mps-aspect-generator`** — generator-module dependencies are managed separately from the parent language.
- **`mps-language-aspects-overview`** — to know which aspects exist and where each one lives.

## Reference Index

**Start here — most common case**: adding a module-level dependency, used language, extended language or devkit → read only `references/module-level-deps.md`; importing a language or model into **one** model → only `references/model-level-imports.md`; a concrete symptom ("Cannot resolve concept X", `ClassNotFoundException`, version mismatch) → only `references/pitfalls.md`.

- Open `references/module-level-deps.md` for the full list of `.mpl` declarations (dependencies, usedLanguages, usedDevKits, extendedLanguages, runtimeModules, generators, accessoryModels, version stamps), their scopes, and the `mps_mcp_module_dependency` scope-dispatch table.
- Open `references/model-level-imports.md` for per-model `dependencies`, used languages, used devkits, and the auto-import behavior of node-insertion tools.
- Open `references/accessory-models.md` when shipping a model that should be available to every consumer of the language without an explicit import — creating it, "do not generate", declaring it, and using it from a consumer.
- Open `references/descriptor-console-edits.md` to add or remove a language's runtime solution or accessory model: the Console command through `LanguageDescriptor`, which no MCP tool replaces.
- Open `references/runtime-solutions.md` for **runtime solutions** — shipping the Java that *generated* programs call at run time (the generator's *stable part*, as MPS source or a prebuilt JAR): the Java-facet settings, the language `<runtime>`-block wiring, jar-as-stubs (`java_classes` model root + facet `<library>`), what proves the declaration, and the Kaja/JavaKaja worked example.
- Open `references/extends-vs-uses.md` for the semantic difference between `extendedLanguages` and `usedLanguages` with examples.
- Open `references/pitfalls.md` when you need to diagnose a symptom ("Cannot resolve concept X", "ClassNotFoundException", version mismatch, generator can't find target-language concept, devkit changes not picked up).
- Open `references/module-creation.md` for `mps_mcp_create_module` — supported types, language-only companions (`withGenerator`/`withSandbox`/`withRuntime`), the `facets` policy, and what `mps_mcp_update_module` DELETE does to a language-owned generator.
- Open `references/module-rename.md` for `mps_mcp_update_module` — what the rename cascades into, the "generator modules are not renameable" rule, and the `renameWarnings`/`renameCriticalProblems` semantics.
- Open `references/module-info-fields.md` for the shared info envelope returned by `mps_mcp_get_project_structure(startingPoint=<module>)` / `mps_mcp_create_module` / `mps_mcp_update_module` — `kind`, `facets`, `loadExtensions`, DevKit-only fields.
