# Platform, projects and class loading

[Architecture index](README.md) · [Domain vocabulary](ontology.md) · [Storage](storage.md)

MPS bundles the IntelliJ Platform as JAR files. In a stack trace, `com.intellij.*` usually identifies IntelliJ Platform code and `jetbrains.mps.*` identifies MPS code.

## From launch to an open project

1. The source launcher in [startup](../../startup/src/) prepares paths and plugin settings, then delegates to IntelliJ's `Main`. The IntelliJ Platform provides the application, project lifecycle, services, actions, file editors and UI event loop. The MPS platform supplies modeling services. The [platform build](build.md) is a third use of the word “platform”.
2. [MPSCoreComponents](../../workbench/mps-platform/source/jetbrains/mps/ide/MPSCoreComponents.java) creates the full MPS platform through `PlatformFactory.initPlatform(PlatformOptionsBuilder.ALL)`. [PlatformBase](../../core/platform/) initializes component plugins according to the requested options. A headless client can use fewer services. Check the selected options before assuming a generator, checker or UI exists.
3. [MPSCore](../../core/kernel/source/jetbrains/mps/core/platform/MPSCore.java) initializes shared facilities including the virtual file system, persistence registry, facets, repository, class loading and language services. `ComponentHost` provides service lookup. [core/components](../../core/components/) defines lifecycle contracts. Component plugins group services and are disposed in reverse initialization order.
4. [RepositoryInitializer](../../plugins/mps-repository/source/) loads libraries through contributors for bootstrap modules, workbench sources, installed plugins and additional libraries. These supply languages and solutions before a project contributes its own modules.
5. [MPSProject](../../workbench/mps-platform/source/jetbrains/mps/project/MPSProject.java) connects an IntelliJ project to MPS. It creates a `ProjectRepository` with project model access and installs conflict resolution. `ProjectModuleLoader` in [core/project](../../core/project/) handles project modules. `ProjectRepository` delegates module and model lookup to the shared root repository.

**Visible in the repository** and **owned by this project** are different tests. A dependency, library or another open project can explain why lookup succeeds. For MCP requests select the owning project with `projectPath` and check editability. For JVM work obtain the project's repository and use its model access. A path to the checkout alone does not confer ownership.

## IDEA integration

The YouTrack **IDEA integration** subsystem covers how MPS runs on the IntelliJ Platform. Record the MPS build, bundled platform version and affected plugin versions. Compare the failure with the [project startup sequence](#from-launch-to-an-open-project) and the [workbench UI](editor.md#workbench-ui-and-saved-state).

* **Plugin compatibility.** For a platform plugin such as GitHub Copilot or Subversion, check required platform modules, service registrations and the plugins included in the [product layout](build.md#how-the-distribution-is-assembled). For an MPS-specific add-on, follow [third-party extensions](services.md#third-party-mps-extensions).
* **Action clashes.** Identify both action IDs, their groups, active keymap and editor context. Compare the platform shortcut with the MPS action's registration and the [cell keymap](editor.md#what-handles-an-input).
* **Slow operations.** A `SlowOperations` report identifies work in a context where the platform prohibits blocking. Find the initiating action or callback in the stack. Keep disk access, index queries that may block and expensive model traversal off the EDT. For [BaseAction](../../workbench/mps-platform/source/jetbrains/mps/workbench/action/BaseAction.java), check `getActionUpdateThread()` before accessing UI or model data. Use the appropriate [read access](storage.md#model-access-and-the-smodel-implementation) for background model work and return to the EDT for UI changes.
* **Project initialization.** If a failure occurs only at startup or after reopening, check whether the callback requires project services, loaded models or ready indexes. The platform can request editor state before MPS finishes loading the project.

To trace a `com.intellij.*` call beyond the bundled platform JARs, [check whether IDEA MCP can access a separate platform checkout](../tools.md#jetbrains-intellij-idea). Before relying on those sources, [verify that the revision matches the target MPS build](../skills/bugfix-workflow/references/platform-sources.md#check-version-alignment). Outside the bugfix workflow, take the base branch of the change as the target.

The [IDEA–MPS bridge](services.md#run-inspect-and-connect) connects two running applications. Its similar name can lead searches away from platform compatibility issues.

## API boundaries

| Area | What belongs here |
| --- | --- |
| [core/openapi](../../core/openapi/) | Public `org.jetbrains.mps.openapi` interfaces for modules, language metadata, nodes, persistence and events. Start at the interface for a consumer or compatibility question. |
| [core/kernel](../../core/kernel/) | Implementations under `jetbrains.mps`, reusable bases in `extapi`, module repository, class loading, language registry and model infrastructure. The implementation and interface can share a simple class name. |
| [core/project](../../core/project/) | Project membership, dependency traversal, facets, module operations, macros and descriptor models. [core/model](../../core/model/) and [core/module](../../core/module/) contain deletion helpers. |
| [core/smodel](../../core/smodel/) | Model support types, IDs, pointers, events, metadata and access infrastructure. The main concrete `SNode` and `SModel` are in the kernel. |
| [core/util](../../core/util/), [logging](../../core/logging/), [messaging](../../core/mps-messaging/) | Shared utilities, diagnostic logging and messages routed to handlers. A reported model problem has a separate [checking](semantics.md) lifecycle. |
| [Annotations](../../core/mps-annotations/), [resources](../../core/resources/), [English resources](../../core/resources_en/) | API markers, model resources and localized bundles. Check these before adding a dependency on UI classes for a shared message. |

## From a dependency to a loaded language

[GlobalModuleDependenciesManager](../../core/project/source/jetbrains/mps/project/dependency/GlobalModuleDependenciesManager.java) computes different sets according to the consumer. A re-export makes a dependency visible through the exporting module.

| Query | What it follows |
| --- | --- |
| `VISIBLE` | Direct dependencies and visible re-exports. |
| `COMPILE` | Adds runtimes of used languages while respecting re-exports. |
| `EXECUTE` | Includes runtime dependencies transitively, including dependencies hidden from downstream source code. |

The [DevKit plugin](../../plugins/mps-devkit/languages/depanalyzer/) provides the **dependency analyzer**. Model `jetbrains.mps.ide.depanalyzer` contains `DependencyPathTree` and `CycleBuilder`. Use it to explain a path or cycle. Compare the dependency kind before interpreting two different answers.

[ClassLoaderManager](../../core/kernel/source/jetbrains/mps/classloading/) tracks loadable modules and their class loaders. [LanguageRegistry](../../core/kernel/source/jetbrains/mps/smodel/language/LanguageRegistry.java) tracks deployed module and language runtimes. A **language runtime** gives consumers access to compiled aspects. A **runtime solution** is a dependency supplying classes to generated code. A language can have both.

For an aspect change that appears to have no effect, check these boundaries in order.

1. Does the model contain the intended declaration, and does the consumer use that language?
2. Did [Make](generation.md) regenerate and compile the defining module? Reloading classes alone cannot compile edited definitions.
3. Did deployment succeed with the expected dependencies and plugin class loader? Is the affected editor or checker using the new descriptor?
4. Does the failure require the IDE? Compare `ModuleClassLoaderTest` and `ModulesReloadTest` in [testbench](../../testbench/tests/) with `DeploymentConcurrencyTest` and the [platform test suite](testing.md). For access and undo issues start with `ModelAccessTest` or `ModelUndoTest` in [kernel tests](../../core/kernel/tests/).
