# JetBrains MPS architecture

MPS is a language workbench. A language author defines what programs can contain, how people edit them, what they mean and how they become output. A program author edits a tree of nodes directly through a **projection**. The same infrastructure defines MPS itself. For example, the editor for the language used to define editors is an MPS model.

Use this guide to find **which definition or implementation owns a change**. Ownership here means the responsible model, API, implementation or integration point. Paths are relative to the checkout. Model names are for lookup through MPS MCP. Use IntelliJ IDEA for hand-written JVM source. Read [AGENTS.md](../../AGENTS.md) for local operating rules.

## Find a starting point

If you have an issue, look up its [YouTrack subsystem](#youtrack-terminology). Otherwise, start with the question below that best describes the problem.

| Question or symptom | Read |
| --- | --- |
| What is a role, root, reference, aspect, module, facet or DevKit? | [Domain vocabulary and relationships](ontology.md) |
| What should I check before changing or reviewing dependencies of an IDEA module, project library, IntelliJ Platform plugin, MPS module or build script? | [Dependency guidelines](dependencies.md) |
| How does the application start? Which repository sees my module? Why is a runtime stale? | [Platform, projects and class loading](platform.md) |
| Where do nodes live? What handles files, stubs, conflicts and merges? | [Models, persistence and version control](storage.md) |
| Which language defines a feature? Where do BaseLanguage, Kotlin and other DSLs live? | [Language definitions and composition](languages.md) |
| Why is a target missing, an error reported or a type wrong? | [Semantics, checks and diagnostics](semantics.md) |
| What supplies a cell, completion, key binding, intention, diagram or tool window? | [Editor and workbench](editor.md) |
| How do search, refactoring, migrations, execution, debugging, the console and agent tools work? | [IDE services and plugins](services.md) |
| How does a model become another model, a file and compiled classes? | [Generation, TextGen and Make](generation.md) |
| Where is a plugin assembled? What runs in Ant, JPS or a standalone product? | [Build, distribution and tooling](build.md) |
| Where is the nearest test? Which fixture and runner does it use? | [Tests and examples](testing.md) |

## How the pieces fit

The arrows show what each stage supplies. Several stages also run without an IDE, for example during an Ant build.

```text
Language author
  aspect models + generator templates
    -> generation and compilation -> deployed language runtime
                                       | supplies descriptors and rules
Program author                         v
  workbench <-> editor cells <-> model nodes <-> constraints and analysis
                                    |
                  +-----------------+-------------------+
                  |                                     |
           save and reload                       Make request
                  |                                     |
           model data sources                 model transformations
                                                        |
                                             target models -> TextGen
                                                        |
                                              files -> compilers
```

The left branch preserves the editable program. The right branch derives products from it. A program may have several projections, participate in several transformations or need no generated files at all. The distribution build packages selected modules, libraries, plugins and platform binaries into an application.

## Follow one real program

In [financialCalculations](../../samples/financialCalculations/), use `jetbrains.mps.samples.fincalculator` as the prefix for the following names. These are model lookups, including the repeated `sandbox` and the generator stereotype.

1. **Program.** In `.sandbox.sandbox`, the root `Salary` is an instance of `Calculator`. It owns a description and a list of commands. The input field “Design Hours” is a child in that list. A change to that particular field belongs in this program.
2. **Vocabulary.** In `.structure`, the rootable `Calculator` declaration implements `INamedConcept`, `IMainClass` and `ScopeProvider`. It declares an optional `description` of type `Text` and zero or more `commands` of type `Command`. Changing the allowed contents affects every calculator.
3. **Interaction and meaning.** In `.editor`, a `ConceptEditorDeclaration` targets `Calculator`. In `.typesystem`, `check_CalculatorDataflow` is a non-typesystem rule. A missing visual row and a missing data flow diagnostic have different owners even when both appear in the same editor.
4. **Output.** The generator module `jetbrains.mps.samples.fincalculator.generator01` contains `.generator.template.main@generator`. Its `main` mapping configuration maps `Calculator` roots to the BaseLanguage class template `CalculatorImpl`. To follow the “Design Hours” field into the generated class, trace the `InputField` reduction rule to the `reduce_InputField` template. Inspect the transformed class before investigating Java text generation.

## Find the source of truth

* If one instance is wrong, inspect its node, context and references. If many instances of one concept are wrong, inspect the relevant aspect, including inherited definitions. If unrelated languages fail alike, follow the shared runtime or IDE integration.
* For a file under `source_gen` or `tests_gen`, work back from the package, class and enclosing module to the model. Generated code is useful evidence. Change the definition and regenerate affected output. Some directories contain both hand-written JVM code and generated implementations.
* For an IDE feature, distinguish the model that declares it, the runtime that executes it, the plugin descriptor that registers it and the build project that ships it. A checkout can contain downloaded plugins alongside tracked sources.
* Use `mps_mcp_get_project_structure` to confirm the module, model and stereotype. `mps_mcp_get_compact_project_structure` with `nodeDepth=0` lists roots. For concept-specific definitions use `mps_mcp_query_structure` with `LIST_CONCEPT_ASPECTS`. Never read serialized MPS files as text to learn their current content.

This map describes the 2026.1 source tree. If your change moves a boundary or you find a stale entry, report the entry and propose new wording as [AGENTS.md](../../AGENTS.md#request-changes-to-agent-guidance) describes. Edit the map only when the user asks. Confirm model names in the live project and registrations against the tracked source. For authoring procedures use the [MPS workflow](../skills/mps-mcp-workflow/SKILL.md), and for local verification use the [quality gates](../quality-gates.md).

## YouTrack terminology

Use the subsystem on an MPS issue to find a starting point. The labels describe reported symptoms and can overlap. For example, an editor tab that fails to reopen can involve both workbench state and IntelliJ project initialization.

| YouTrack subsystem | Where to look |
| --- | --- |
| UI | [Tool windows, saved state, project pane ordering and restored tabs](editor.md#workbench-ui-and-saved-state) |
| IDEA integration | [IntelliJ Platform compatibility, slow operations, action clashes and startup](platform.md#idea-integration) |
| Extensions | [Exceptions in third-party MPS plugins](services.md#third-party-mps-extensions) |
| Plugin System | [Extension mechanisms and lifecycle](services.md#which-extension-mechanism) |
| IDEA Plugin | [Historical MPS support inside IntelliJ IDEA](services.md#run-inspect-and-connect) |
| Standalone app | [Custom product branding, startup scripts and bundled plugins](build.md#standalone-app) |
| Documentation | [User guide, website, web help and sample instructions](languages.md#user-documentation-and-web-help) |
| Documentation Language | [Structured text, documentation annotations and generation](languages.md#languages-used-inside-definitions) |
| open API | [Public contracts](platform.md#api-boundaries) |
| Dependency analyzer | [Module dependencies and cycles](platform.md#from-a-dependency-to-a-loaded-language) |
| SModel | [Model access and node implementation](storage.md#model-access-and-the-smodel-implementation) |
| Model Persistence, VFS | [Model discovery, storage and file changes](storage.md#from-disk-to-an-editable-tree) |
| Version Control | [Revision differences and merge](storage.md#version-control-and-merge) |
| java stubs | [Declarations from compiled libraries](storage.md#foreign-declarations-and-stubs) |
| java to BL converter, Kotlin | [Source conversion and JVM language interoperability](languages.md#java-and-kotlin-integration) |
| Structure Language | [Concept declarations and structural features](languages.md#three-levels-of-language-definition) |
| BaseLanguage, BaseLanguage extensions | [Java-style program definitions and extensions](languages.md#languages-used-inside-definitions) |
| Collection Language, Closures Language, Tuples language | [Collections, anonymous functions and tuples](languages.md#languages-used-inside-definitions) |
| ClassLike Language, Logging Language, RegExp | [Lightweight DSLs, logging and regular expressions](languages.md#languages-used-inside-definitions) |
| Date Language, Math Language | [Domain extensions in samples](languages.md#languages-used-inside-definitions) |
| SModel Language, Quotation Language, XML Language | [Model operations, tree literals and XML](languages.md#languages-used-inside-definitions) |
| scopes | [Reference scopes and scope providers](semantics.md#reference-scopes) |
| Constraints Language, Behavior Language | [Placement rules and concept methods](semantics.md#diagnose-one-node) |
| Typesystem, Data flow | [Inference, type compatibility and control flow](semantics.md#diagnose-one-node) |
| Model Checker | [Audit commands, tool window and checker implementations](semantics.md#how-an-error-reaches-the-user) |
| Editor, Editor Language | [Cell models, projection and runtime updates](editor.md#from-a-node-to-a-screen) |
| Actions Language, Intentions | [Node factories, paste handlers and intentions](editor.md#what-handles-an-input) |
| Graph Layout, Icons | [Diagram layout and UI presentation](editor.md#specialized-views-and-ui) |
| Find Usages, Refactoring, Migration | [Search, coordinated edits and upgrades](services.md#search-and-coordinated-edits) |
| Run configurations, Debugger, Console | [Launch, debug and interactive commands](services.md#run-inspect-and-connect) |
| Projectional Agent Toolkit | [MCP tools and skills](services.md#projectional-agent-toolkit) |
| Generator | [Model transformations](generation.md#model-to-model) |
| Text Generation | [TextGen and file output](generation.md#model-to-files) |
| Make | [Build targets and sessions](generation.md#make-orchestration) |
| Build Language, RelEng | [Build definitions, assembly and release artifacts](build.md#how-the-distribution-is-assembled) |
| UnitTest Language | [Model test concepts and JUnit support](testing.md#mps-model-tests) |
| Unknown, To Be Discussed | [Start with the symptom](#find-a-starting-point) |
