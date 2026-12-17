---
name: mps-mcp-workflow
description: Complete JetBrains MPS workflow guide for DSL projects — models, languages, generators, node JSON blueprints, type queries, validation, MPS MCP tool usage, and the index of companion skills. Use whenever working in an MPS project, when AGENTS.md says to load the MPS workflow skill, or when you need to pick the right MPS aspect-specific skill.
type: reference
---

# Projectional Agent Toolkit – JetBrains MPS for Agents

## Loading companion skills

Companion names in this skill are lazy dependencies: load only those relevant to the current task. If this skill came from an MCP server, use the host's skill loader to resolve the companion's unique discovered entry URI on the same host-assigned originating server. If the host has no server-backed skill loader, stop and report that limitation; do not silently fall back to a filesystem copy. If this skill came from a filesystem catalog, load the named sibling from that same catalog at `<skills-root>/<skill-name>/SKILL.md`, even if remote skill loaders are also available. Do not invent a tool name or server endpoint.

Entry point for working with JetBrains MPS (Meta Programming System) models, languages, generators, and the MPS MCP tools.

Read this together with `AGENTS.md` whenever the task involves MPS artifacts or MPS MCP tooling.

## Critical Directives

> **⚠️ STOP — If you are reading raw `.mps` or `.mpl` XML files, you are way off track.**
> MPS model files are opaque serialized XML: you cannot safely understand or edit them as plain text, and doing so will corrupt the model.
> Use `mps_mcp_*` tools instead. If the session lists `execute_tool` and no `mps_mcp_*` tool other than `mps_mcp_list_tools` (in JetBrains Air: the `jetbrains_air_ide` server), MPS is connected and its tools are behind that router — call `mps_mcp_list_tools` first (directly, or as `execute_tool(command="mps_mcp_list_tools")`), then call the tools through `execute_tool` as `references/router-mode.md` describes; if `mps_mcp_list_tools` is not found (an older MPS plugin), use `references/mcp-tools-index.md`. Only if neither `mps_mcp_*` tools nor `execute_tool` are available, ask the user to start MPS and enable the MPS MCP server before continuing.

- **Pass `projectPath` whenever the tool you call offers it in its schema, starting with the first call.** The platform then routes the call by resolving `projectPath` to an open project, so a call without it is rejected *before dispatch* (`"Unable to determine the target project…"`) and costs a turn. Pass the open MPS project's **base directory** — a path at or inside it, never an ancestor such as the repository root. If you are not yet aware of that path, pass the session's current working directory (the one you already have — do not spend a turn discovering it); if that is rejected, take the path from the rejection message, which lists the open projects (`Currently open projects: {...}`). `mps_mcp_list_open_projects` reports the same value as `mpsProjectBaseDirectory` when it can run. Reuse that one path for every later call in the session. When no schema offers `projectPath` (a session bound to its project, such as one JetBrains Air starts), the session supplies a default project: omit it, unless a tool result names another open project or the user targets one; then pass that path as `projectPath` anyway (an MCP session reads it even when the schema hides it). In router mode, pass it to `execute_tool` next to `command`, never as `--projectPath` inside `command` (`references/router-mode.md`).
- **Empty `Currently open projects: {"projects":[]}` is the welcome screen, not a bad path.** Retrying `mps_mcp_*` cannot succeed until some project is open. Load the `mps-project-management` companion skill from the same origin and open the project via CLI.
- **Always prefer MPS MCP tools over hand-editing `.mps` / `.mpl` XML.** Hand-edits silently corrupt model files.
- **Before editing a language aspect, load its aspect skill.** Changing typesystem rules → `mps-aspect-typesystem` (follow its Common-Path step 9: live-check the rules on a scratch sandbox); constraints → `mps-aspect-constraints`; behavior → `mps-aspect-behavior`; editor → `mps-aspect-editor`; generator → `mps-aspect-generator`; structure → `mps-aspect-structure-concepts`; any other aspect → `mps-language-aspects-overview`. The directives below do not replace the aspect skill.
- **Preserve node IDs.** Prefer `mps_mcp_update_root_node_from_json` or surgical edits (`mps_mcp_update_node`, …) over delete-and-reinsert. Deleting destroys persistent IDs and breaks incoming references.
- **Copy-then-modify beats reconstruct-from-JSON.** To create a node that closely resembles an existing one, duplicate it with `mps_mcp_alter_nodes` `COPY_NODE` and adjust the copy with `mps_mcp_update_node`, instead of printing the original and re-authoring it as a JSON blueprint. The copy is guaranteed structurally valid and needs no blueprint authoring at all.
- **Generate deep blueprints, do not hand-nest them.** If you write a blueprint as JSON rather than through `mps_mcp_parse_java_and_insert`, and it holds a BaseLanguage body or nests more than ~5 node levels, generate it with mps-node-editing's `scripts/blueprint.py` and pass the printed temp-file path. Load the `mps-node-editing` companion skill from the same origin to run it; its "Scripts" section is the contract. Hand-counted `]}` runs are the usual cause of `INVALID_JSON … unbalanced`. Helper scripts and generated JSON go under `$TMPDIR`, never into the project or another directory of the user.
- **Rebuild after compiled-aspect changes.** After modifying **typesystem**, **constraints**, **behavior**, **editor**, or any other compiled aspect, rebuild the language module with `mps_mcp_alter_nodes MAKE` before validating with `mps_mcp_check_root_node_problems` on a consumer model. A MAKE answering `runtimeReady: true` is the reload; `mps_mcp_reload_all` compiles nothing (it reloads the classes already on disk) and adds nothing after it. Without a rebuild, cached compiled rules continue to fire — checking will report stale errors or miss new ones.
- **The Structure-to-Aspect/Scaffold Prerequisite Chain (Ordering & Recovery).** When editing a language's **structure aspect** (e.g., creating concepts/enums or modifying properties, children, or references via `mps_mcp_alter_structure`), you MUST adhere to the following strict sequence of cross-tool steps before invoking dependent tools (such as `mps_mcp_get_concept_details` or `mps_mcp_scaffold_editor`):
    1. **Structure Edit**: Modify the structure aspect (using `mps_mcp_alter_structure`).
    2. **Clean Make/Rebuild**: Run `mps_mcp_alter_nodes` with `MAKE` and `rebuild=true` targeting the **language module** (a model-scoped make can leave a never-before-deployed language's runtime hollow). Note: a plain `mps_mcp_reload_all` alone is **not** sufficient because the generated structure aspect descriptor classes on disk must be regenerated before the ClassLoader reloads them.
    3. **Verify Descriptors**: Retrieve the compiled concept details using `mps_mcp_get_concept_details` and verify that the `descriptorStatus` is not `"hollow"` and no warnings exist.
    4. **Scaffold / Aspect Editing**: Once the descriptors are verified as compiled and active, proceed to scaffold the editor (`mps_mcp_scaffold_editor`) or define other aspects (behavior, constraints, typesystem, generator, etc.).
    *Failing to follow this ordering results in stale or hollow descriptors where dependent tools silently see empty properties, children, or references.* A MAKE writes only generated output (source_gen/classes_gen), changes no model, and is allowed in a task that forbids model edits. Tools that need the runtime now answer `LANGUAGE_NOT_BUILT` for a concept of an unbuilt language, with `details.languageBuild.recovery` naming the exact MAKE call to run.
    **Shortcut:** `mps_mcp_alter_structure CREATE_CONCEPTS` with `make: true` already does steps 2–3 — it clean-rebuilds, verifies every created descriptor against the runtime, and auto-recovers a never-deployed language (one module-scoped rebuild, `recoveryStage: "module-rebuild"`). Trust its `makeStatus`; run the manual chain only for structure edits made through tools that do not make (`UPDATE_*`/`RENAME_*` operations, `mps_mcp_update_node`).
- **Surgical edits over full-root rewrites.** When a single child changes, prefer `mps_mcp_update_node` over re-running `mps_mcp_update_root_node_from_json` on the whole root.
- **Never simulate the typesystem.** To decide whether a type fits, what a slot requires, what an operator returns, or why a node has a type, call `mps_mcp_query_types` (`IS_SUBTYPE`, `SUPERTYPES`, `COMMON_SUPERTYPE`, `COERCE`, `OPERATION_TYPE`, `EXPLAIN_TYPE`) or `mps_mcp_query_nodes` (`GET_TYPE`, `GET_EXPECTED_TYPE`). Print a `SubtypingRule` / `InferenceRule` root only to change it, or to pick the sibling you `COPY_NODE` — not to predict what the engine will answer: even while authoring, ask the engine for the rest, including what your change does to operators and joins (`OPERATION_TYPE`, `COMMON_SUPERTYPE`). If an engine answer surprises you (`null`, `false`), ask `EXPLAIN_TYPE`; do not open the rule. See `references/analysis-tools/type-queries.md` for the operation table and caveats.
- **Never simulate the dataflow engine.** To see the program a dataflow builder emits, which builder emitted an instruction, why a node is unreachable, which writes reach a read or which reads a write feeds, call `mps_mcp_query_dataflow` (`PRINT_PROGRAM`, `REACHING_WRITES`, `REACHING_READS`); do not print builder roots to predict the program, and do not hand-write a console probe of `jetbrains.mps.lang.dataFlow`. See `references/analysis-tools/dataflow-queries.md`.
- **Check the IDE log when the envelope and the effect disagree.** When a tool reports success but the effect is missing, or a skill says an error "surfaces only in `idea.log`", call `mps_mcp_read_ide_log` with `sinceMinutes` covering the call window and `minLevel="WARN"` (no path needed, works for standalone MPS); `references/ide-log.md` has the recipe and the fallback for older servers.
- **Read nodes as `AGENTIC VIEW`.** Structure, ids, references → `mps_mcp_print_node` `format: "AGENTIC VIEW"`; code → `PLAIN TEXT`; a blueprint → JSON `deep=true` of the subtree you change; script input → JSON; looks → `HTML`/`IMAGE`; a whole model or module → `mps_mcp_get_compact_project_structure`; counts over a model → `mps_mcp_get_project_structure` JSON + `scripts/mps_dump.py`. See `references/analysis-tools/print-node-agentic-view.md`.
- **Validate frequently.** A successful insertion (`"ok": true`) does not mean the AST is semantically valid — always follow with `mps_mcp_check_root_node_problems`. Read `warnings` and `details.uncheckedSubtrees`, not just the `data` verdict: commented-out code and other `IDontApplyTypesystemRules` / `ISkipConstraintsChecking` subtrees are not checked, so a clean verdict over them proves nothing — ask `IS_SUBTYPE`. A problem may carry `rules: [{rule, ruleReference, statement}]`: `rules[0].rule` names the reporting rule — cite it instead of guessing; print `ruleReference` only to change that rule.
- **Stop at the done criteria.** A clean `mps_mcp_check_root_node_problems` and a green `@tests` run, together with any MAKE, generation or run the task asks for, are the proof that a change works. Beyond them, a negative control is allowed when you need extra confidence that a rule or test fires: break a sample, production or test node (or write a scratch model; an invalid property value needs `runConstraintHandlers: false`, or the write is refused and the check stays clean), check or run it, then revert every change — restore the original values with surgical edits that keep the node ids, delete the scratch model and `git rm --cached` what VCS staged for it (`mps-aspect-typesystem`), MAKE again after reverting a compiled aspect — and confirm with one clean check (one green run for a broken test) that the original state is back. When tests are part of the task (asked for, or chosen under an aspect skill's test-first directive), a negative case that should stay is a test in its `@tests` model (`mps-tests`); otherwise no negative case is kept. The red runs a skill requires are a test written before its change and the single vacuity check of a `GeneratorTest` written after it (`mps-tests`, *Proving a test is not vacuous*). Do not re-print or re-count what a clean check already covered. Dry-run (`dryRun: true`) only a hand-built blueprint whose concepts, roles or assignability you are unsure of (a batch whose references are given by name: skip it, `references/bulk-creation.md`); after a clean dry run, send that write once.

> **Tool name note**: MPS MCP tools are named with a `mps_mcp_` prefix (e.g. `mps_mcp_query_nodes`, `mps_mcp_alter_nodes`, `mps_mcp_get_concept_details`). Your MCP client wraps these with a server-specific prefix (e.g. `mcp__mps-mcp-server__<env>___`), which varies by environment. Match tools by the stable `mps_mcp_*` suffix. A session in router mode lists `execute_tool` and, of the MPS tools, only `mps_mcp_list_tools`; the tool names in the skills stay valid as the first word of its `command` (`references/router-mode.md`).
>
> **Load each tool's schema before its first call** (`ToolSearch select:` when the host defers schemas; in router mode, call `mps_mcp_list_tools` with `--tool <name>` for its parameters, or read `references/mcp-tools-index.md`, because `ToolSearch` finds no other `mps_mcp_*` tool there). The keys are not guessable: `nodeReference`, `conceptRefs`/`languageRefs`, `searchTexts`, `parameters.code` / `insert.modelRef`.

> **Which project the tools act on (subdirectory & multi-project checkouts).** The `mps_mcp_*` tools operate on the MPS project currently open in the running MPS instance. That project often lives in a **subdirectory** of your repository (e.g. `<repo>/tools/BigProject`, as in mbeddr or MPS-extensions), and one checkout may even hold **several** MPS projects. Supply that project's `mpsProjectBaseDirectory` — the folder MPS actually opened, i.e. a path *at or inside* it, **not** the repository root — as `projectPath` whenever a tool offers it, per the Critical Directive above. The first-call CWD probe in that directive still applies when the path is unknown, even if CWD is the repository root. This is the opposite of `mps_mcp_initialize_project_for_agents`, whose `targetDirectory` is the *repository / workspace root* (where `.agents/`, `.claude/`, `AGENTS.md`, and `CLAUDE.md` belong), which may be an *ancestor* of the MPS project directory.
>
> **Multi-project repository rules.** All open MPS projects share the same module repository. Write targets — models, modules, root nodes, and nodes being mutated — must belong to the project selected by `projectPath`; tools refuse writes to another open project's elements. Read/reference/dependency targets — model/module dependencies, model used languages/devkits, node concepts, reference targets — may come from another open MPS project when explicitly named or imported, and are treated like read-only library/stub elements; discovery (`mps_mcp_search_concepts`, name suggestions) also returns such languages and concepts, marked. Returned JSON for an element from another open project includes `containingProject: { name, mpsProjectBaseDirectory }` and `editableFromCurrentProject: false`; nested references use prefixes such as `conceptContainingProject`, `targetContainingProject`, or `typeContainingProject`. These markers appear *only* for elements owned by another open project — their absence does not imply an element is editable (a read-only library/stub in the current project carries `readOnly: true` but no `containingProject`), so decide editability from `readOnly` together with these markers. A marker means "defined in another open project, read-only here", **not** "do not use": importing and instantiating that language is allowed.
>
> **When in doubt, ask which project.** When several MPS projects are open under one repository / VCS root, the `mps_mcp_*` tools accept *any* valid project path and act relative to that project. Same-name resolution prefers the selected project's own elements before falling back to the shared repository, but an explicit reference may still resolve to another open project. If the intended project is not obvious from the user's request or the current editor focus (`mps_mcp_get_current_editor_root_node`), do **not** guess — show the `mps_mcp_list_open_projects` entries and ask the user which project the query or change should run against.

## Companion Skills

The MPS catalog contains companion skills for focused task families. Load whichever ones apply to your current task, following the origin rules above.

Installing, version-checking, or refreshing this catalog: `references/catalog-install-and-refresh.md`. Not relevant when working on the MPS sources themselves.

| Skill | What it covers |
|-------|---------------|
| `mps-language-aspects-overview`     | Entry point for defining an MPS language — lists the aspects, what each owns, and the typical authoring order. Start here. |
| `mps-language-modularity`           | Design tier for multi-language work — choose between referencing, extension, reuse, and embedding *before* authoring aspects, then route into the aspect skills. Use when one language must see, extend, embed, or adapt another. |
| `mps-aspect-structure-concepts`            | Define concepts, interface concepts, enumerations, and constrained data types. Includes the full `mps_mcp_alter_structure` / `mps_mcp_query_structure` reference. |
| `mps-baselanguage`                  | Author and edit `jetbrains.mps.baseLanguage` (Java) nodes — parser vs. JSON AST, concept mapping, reference harvesting, validation. Load when writing any Java/BaseLanguage code in MPS. |
| `mps-model-manipulation`                    | Write and edit MPS BaseLanguage code that uses smodel — querying, navigating, creating and mutating nodes. Use when editing checking rules, behavior methods, typesystem rules, or any model code that manipulates nodes. |
| `mps-collections-and-closures`              | Write and edit MPS BaseLanguage code that uses collections and closures — `sequence`/`list`/`set`/`map`, `.where`/`.select`/`.translate`, `foreach`, closure literals, `yield`. Load alongside `mps-model-manipulation` for most model-code bodies. |
| `mps-aspect-accessories`            | Module/model dependencies, used languages, runtime solutions, accessory models. |
| `mps-aspect-actions`                | Node factories (the "actions" aspect) — concept-specific setup functions for newly created nodes. |
| `mps-aspect-behavior`               | ConceptBehavior — per-concept methods, constructors, virtual dispatch, calling behavior from other aspects. |
| `mps-aspect-constraints`            | Property validators/setters, referent scopes, `canBe*` rules (canBeChild/Parent/Ancestor/Root). |
| `mps-aspect-dataflow`               | Dataflow builders — control and data flow declarations for concept nodes, reachability analysis, variable-use checking. |
| `mps-aspect-editor-menus-and-keymaps` | Non-layout parts of the MPS editor aspect — action maps, cell keymaps, transformation/substitute menus, side transforms, paste handlers, completion styling. |
| `mps-aspect-generator`              | Generator templates — root mapping rules, reduction rules, macros, mapping labels. |
| `mps-aspect-generation-plan`        | Generation plans — explicit ordering of generation steps, checkpoints, forks, plan contributions. |
| `mps-aspect-intentions`             | Intentions — Alt+Enter context actions, parameterized/surround/quick-fix variants. |
| `mps-aspect-migrations`             | Changing a language that is already in use (deprecate and replace instead of delete), and migration scripts that upgrade user models when language definitions change. |
| `mps-aspect-textgen`                | TextGen — concept-to-plain-text serialization rules. |
| `mps-aspect-typesystem`             | Typesystem — authoring inference, subtyping, replacement, comparison, and checking rules; use `references/analysis-tools/type-queries.md` to ask the compiled typesystem questions. |
| `mps-aspect-editor`                 | Overall workflow for creating and changing MPS editor definitions — scaffolding, componentizing, cell models, layouts, styles, validation. |
| `mps-language-analysis`             | Analyze MPS language definitions — discover concepts, metadata, aspects, sample nodes, and type questions via `mps_mcp_query_types`. |
| `mps-language-inheritance`          | Investigate inheritance between MPS languages and concepts — extends, super, sub, assignable. |
| `mps-node-editing`                  | Modify MPS nodes using JSON blueprints — the canonical workflow for any node mutation. |
| `mps-dsl-memory`                    | Explore a live MPS DSL project and create or refresh generated project-local DSL skills under `.agents/skills/<dsl-name>-dsl/`. |
| `mps-lang-core-xml`                 | `jetbrains.mps.core.xml` language for authoring XML documents and XML-generating generator templates. |
| `mps-quotations`                    | MPS quotations and anti-quotations — node literals creating SNode trees inline in behavior/generator/model code. |
| `mps-build-language`                | MPS Build Language — declarative DSL generating Ant `build.xml` files for packaging plugins, Java modules, standalone IDEs. |
| `mps-ide-plugin`                    | MPS IDE plugins — actions, action groups, tool windows, keymaps, preference components. |
| `mps-project-management`            | Open an MPS project when MCP is stuck on the welcome screen — CLI activation for MPS from sources and standalone, macOS/Linux/Windows. |
| `bugfix-workflow`                  | MPS bugfixing workflow. |

## Key Concepts

MPS is a projectional editor and a language workbench. Unlike text-based IDEs, MPS works with an Abstract Syntax Tree (AST) directly. JSON is used to represent MPS nodes and their properties in a structured format for the MPS tools.

- **Modules**: The top-level containers in an MPS project.
    - **Solution**: contains user code (models).
    - **Language**: defines a new language - structure (concepts and interface concepts), editor, etc.
    - **Generator**: defines how to transform one language to another (usually to Java/BaseLanguage). May belong to a language or be independent.
    - **DevKit**: a bundle of languages and other devkits. DevKits can also export solutions and languages. Importing a DevKit into a module or model automatically makes all its exported languages and solutions available. This is the preferred way to manage common sets of languages and dependencies.
- **Models**: contained within modules. They hold a collection of **Root Nodes**.
- **Nodes**: the basic building blocks of the AST. Nodes are organized hierarchically.
    - **Root Nodes**: the top-level nodes in a model.
- **Concepts**: define the "type" of a node (like a class in OOP). They define properties, children, and references. Concepts are defined in the **structure** aspect of a language. Like in OOP, a concept can extend another concept and implement multiple interface concepts, which leads to subconcept-superconcept relationships and affects assignability of nodes into child or reference roles.
- **Aspects**: different parts of a language definition (Structure, Editor, Typesystem, Constraints, etc.). Technically, each aspect is a dedicated model inside a language's module.
- Some MPS modules and models can be read-only.
- MPS modules and models define dependencies between each other. DevKits can re-export dependencies on solutions and other devkits. If a module depends on a DevKit, it implicitly depends on all solutions exported by that DevKit.
- MPS models specify 'used languages'. If model A uses language L, nodes in model A can be instances of concepts from language L. Using a DevKit in a model automatically includes all languages exported by that DevKit (and any devkits it extends).

## Common Workflow — Initialize a Session

1. **Check skill freshness** (unless `AGENTS.md` exempts this checkout, as in the MPS sources repository): compare `build` and `pluginVersion` in `.agents/skills/MPS_MCP_SKILL_VERSION.txt` and `.claude/skills/MPS_MCP_SKILL_VERSION.txt` with top-level `mpsBuild` and `mcpToolsVersion` from `mps_mcp_list_open_projects`. If either differs or `pluginVersion` is absent on one side — including when `build` matches `mpsBuild` — pause before substantial MPS work, recommend refreshing now (`references/catalog-install-and-refresh.md`), and proceed with the existing skills only if the user declines.
2. **Check generated DSL skills** under `.agents/skills/*-dsl/` before starting unfamiliar DSL work. Use the relevant project-local DSL skill when it exists; if it is missing or stale, load `mps-dsl-memory` to create or refresh it.
3. **Anchor on the user's focus** — call `mps_mcp_get_current_editor_root_node` so you know which root the user is looking at.
4. **Identify the task family**: defining a language → load `mps-language-aspects-overview`. Editing user code → load `mps-node-editing` and (often) `mps-baselanguage`. Creating many roots from a table (CSV or JSON rows) → load `mps-node-editing` and run its `scripts/table_to_bulk_insert.py`; do not write your own converter. Investigating an unfamiliar language → load `mps-language-analysis`. Asking a type question (fit, expected type, or why a node has its type) → open `references/analysis-tools/type-queries.md`; no aspect skill is needed. Authoring or changing typesystem rules (inference, subtyping, replacement, checking) → load `mps-aspect-typesystem`; its Common-Path step 9 live-checks the rules on a scratch sandbox model.
5. **Follow the matching aspect skill** for the specific aspect you're touching.
6. **Validate frequently** with `mps_mcp_check_root_node_problems`. Rebuild (`MAKE`) after compiled-aspect changes.

## Essential Skills (Detail)

Open `references/finding-things.md` for the protocol on finding models, modules, and languages (including shortened-name resolution like `j.m.l.core` → `jetbrains.mps.lang.core`).

Open `references/node-editing-rules.md` for the full rulebook on adding/updating nodes (concept selection, role types, cardinality, assignability, persistent IDs, surgical edits, rebuild after compiled-aspect changes).

Open `references/reference-formats.md` for the reference-format protocol: node refs (`r:`/`i:`), concept refs (`c:`), the critical "never use a concept ref where a node ref is expected" rule, and how to pass a list to a top-level parameter (a real JSON array and the array written as a string are equivalent).

Open `references/bulk-creation.md` for bulk inserts: roots from a table (CSV or JSON rows) through `mps-node-editing`'s `scripts/table_to_bulk_insert.py`, name-based references inside one batch, and the print-then-add-children staged construction workflow used when subtrees exceed the JSON size limit.

Open `references/analysis-tools.md` for the inventory of analysis operations: `mps_mcp_query_types`, `mps_mcp_query_nodes` `GET_TYPE` / `GET_EXPECTED_TYPE`, `mps_mcp_query_dataflow`, `mps_mcp_print_node`, `mps_mcp_get_compact_project_structure`, and `mps_mcp_check_root_node_problems` with its `rules`, `uncheckedSubtrees`, `quickFixes` / `autoApplyQuickFixes`, plus `mps_mcp_list_node_intentions` / `mps_mcp_apply_intention` and `mps_mcp_alter_nodes FIX_REFERENCES`.

Open `references/editor-workflow.md` for the MPS Concept Editor workflow (scaffold → componentize → refine → validate) and the editor procedural guidelines.

Open `references/ide-log.md` to read the IDE log (`idea.log`): `mps_mcp_read_ide_log` first, `logDirectory` / `logFile` from `mps_mcp_list_open_projects` and fallbacks for older servers, rotation into `idea.N.log`, and the recipe for verifying a write tool call against the log.

Open `references/mcp-server-troubleshooting.md` when MCP calls fail session-wide (e.g. `URISyntaxException: Illegal character in path` from a project path that contains a space).

Open `references/module-facet-settings.md` before changing a module facet (`mps_mcp_update_module_facet`): the settings replace the facet's whole saved state, so read them with `mps_mcp_get_module_facets` and send them back with only your change; it also lists the Java facet's settings (`compile`, the classes location, libraries) and the `plaintext` / `documentation` / `generator` keys.

Open `references/mcp-tools-index.md` for the complete inventory of MPS MCP tools grouped by Project/Structure, Modules and Models, Root Nodes and Nodes, Console, and Language Definition.

## Boundaries

- **Do not** edit serialized `.mps` model files as plain text unless the user explicitly asks for it.
- **Do not** edit `.mpl` module descriptors manually if an MCP wiring tool (`mps_mcp_module_dependency`, `mps_mcp_update_module`, …) covers the change.
- **Do not** delete-and-reinsert a node to "change" it when surgical tools exist.

## Scripts

`scripts/mps_dump.py` — projects an MPS MCP **JSON** result file (`mps_mcp_get_project_structure`,
`mps_mcp_print_node` `JSON`, `mps_mcp_get_concept_details`) down to the lines you need, instead of
reading the whole 10–40 KB file: `roots`, `models`, `node`, `tree`, `shape`, `count`. To simply
read a model or module (or list its roots), call `mps_mcp_get_compact_project_structure` (`nodeDepth: 0`
for roots, `nodeDepth: n` for depth-bounded trees), and for one node call `mps_mcp_print_node`
`format: "AGENTIC VIEW"` — neither writes a JSON dump or needs this script; reach for `mps_dump.py`
when you need `models`, `count`, `shape`, `--concept` filtering, or Python library helpers (`load`,
`roots`, `props`, `refs`, `children`, `find`, `shape`, imported by other skills' scripts such as
`table_to_bulk_insert.py --verify`). `props` marks enum properties that sit at their enumeration's
default value (the printer flags them with `isDefault`; an older dump that omits them is filled
from the concept details' `enumerationDefault`). Lower `maxInlineBytes` only to get a JSON file for
this script: for any other result a smaller value moves the answer into a file you must then read,
so keep the default and narrow the call (`references/analysis-tools/overview.md`).

```
python3 scripts/mps_dump.py roots /var/folders/.../mps-node-123.json --concept Course
python3 scripts/mps_dump.py node /var/folders/.../mps-node-123.json "Score Reading" \
    --concept-details /var/folders/.../mps-node-456.json
python3 scripts/mps_dump.py models /var/folders/.../mps-node-789.json   # modules, models, root counts
python3 scripts/mps_dump.py tree /var/folders/.../mps-node-321.json --depth 3   # indented subtree
```

`tree` marks a property at its default (`isDefault`) with a trailing `*` and a reference target in another
model than its node with `@<model name>`.

`roots`, `count`, `node` and `tree` need a dump made with `includeRootNodes` (or `includeNodes`,
or a `print_node` result); on a structure-only dump they exit 3 and name `models`. For
orientation (which modules and models exist, and how many roots each has), call
`mps_mcp_get_project_structure` with `includeModels=true` only and read it with `models`: leave
`includeDependencies` off, since it adds every module's and model's dependency and
used-language lists.

Run `--help` for every subcommand and `--list-tools` for the MPS MCP tools and parameters it
depends on. Bundled dumps to try it on, and to read when you need a shape reminder, are in
`scripts/examples/`. Stdout is the table plus a one-line JSON summary; the full table is
always written to a file under the system temp directory and named in that summary.

No `python3` (typically Windows): ask the server for the reduction instead —
`mps_mcp_get_compact_project_structure` (`nodeDepth: 0` for root lines, `nodeDepth: n` for trees) reads a
model or module inline as text, and `mps_mcp_get_project_structure` with `nodeDetail: "names"` returns
the `name` / `concept` / `reference` of each root as inline JSON with no file at all. An enum
property holding its enumeration's default is printed with that literal and `"isDefault": true`
(`mps_mcp_get_concept_details` names it in `enumerationDefault`); in a dump taken before that,
the property is absent or printed as `""` — either way it is the default, not missing data.
A non-default enum value is the declared literal name, never the persistence encoding (`<id>/<name>`).
