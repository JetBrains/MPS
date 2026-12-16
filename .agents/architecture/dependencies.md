# Dependency guidelines for JetBrains MPS

[Architecture index](README.md) · [Module visibility and class loading](platform.md#from-a-dependency-to-a-loaded-language) · [Build and distribution](build.md)

Read this before adding, removing or changing a dependency and when reviewing a change that does. Identify the consumer and the provider, check the sections that apply, then [review the change](#review-the-change). Arrows point from consumer to provider. The examples come from a [2026.1 survey](#evidence-and-limits). Confirm the current declarations in the owning project.

## Start with the smallest environment that runs the consumer

**Every required runtime dependency must be available when its consumer loads.** MPS checks this in [ProjectMPSDependenciesTest.depsAreValid](../../testbench/tests/jetbrains/mps/classloading/ProjectMPSDependenciesTest.java#L69), part of `CoreTestSuite`. It loads bootstrap modules and `languages/`, adds `workbench/`, then adds preinstalled plugins. It checks for invalid modules after each step. A full IDE session can hide an earlier failure.

1. Identify the lowest layer that needs the dependency. Prefer an existing API over a new dependency on an implementation module.
2. Keep shared code usable in its smallest environment. Put UI actions, plugin registrations and optional integrations in the layer that supplies them. If core needs a callback, let the higher layer implement an existing core interface or extension point.
3. Check each affected declaration separately. A declaration in one place establishes none of the others.
   - IDEA module dependencies in `.iml` files control compilation in the IDE.
   - IntelliJ plugin and content-module dependencies control platform class loading.
   - MPS module and model relationships govern visibility, language use, generation and runtime.
   - Build scripts in the `jetbrains.mps.ide.build` model control the product build and packaging. They repeat each declared MPS module's dependencies and each Java module's classpath. See [the product build](build.md#how-the-distribution-is-assembled).

For example, IDEA module `mcp-tools` depends on `mps-java-core` and `migration-platform`. Its plugin `jetbrains.mps.agents.mcp.tools` declares `jetbrains.mps.ide.java` and `jetbrains.mps.ide.migration.workbench`. Resolve the provider in each system before proposing a change.

In the IDE, IDEA compiles the generated sources of MPS modules. The compiling module is the `.iml` whose `sourceFolder` covers the MPS module's `source_gen`. For most languages and solutions this is IDEA module `gensources` (`tools/gensources/gensources.iml`). Some MPS modules have their own IDEA module, such as solution `jetbrains.mps.findUsages.runtime` and IDEA module `findUsages-runtime`. A class that the models use must be reachable from both sides: the MPS module needs a dependency, often on a [stub solution](#mps-modules), and the compiling IDEA module needs a matching module or library dependency. The `Update gensources.iml and compiler.xml` run configuration regenerates only the source roots of `gensources`. Its dependencies are maintained by hand.

## Make the change in the owning declaration

| Declaration | How to change it |
| --- | --- |
| IDEA module | Edit the `orderEntry` elements of the module's `.iml` with IDEA MCP file tools. Validate with `get_file_problems` and `build_project`. Then update the build script. |
| Project library | Edit `.idea/libraries/*.xml`. See [third-party libraries](#third-party-libraries) before adding one. |
| Plugin descriptor | Edit the source `plugin.xml` or the descriptor it includes. If the descriptor is generated, such as one under `source_gen/`, change the owning MPS model and regenerate. |
| MPS module or model | Load [mps-aspect-accessories](../skills/mps-aspect-accessories/SKILL.md) and use `mps_mcp_module_dependency`, `mps_mcp_model_dependency`, `mps_mcp_model_used_language` or `mps_mcp_update_module`. Never edit a descriptor as text. |
| Build script | After an MPS module dependency change, including a new, moved or deleted module, follow [build-script synchronization](../skills/bugfix-workflow/references/build-script-sync.md). After an `.iml` or project-library change, update the classpath of the [matching Java module](#find-the-build-script-java-module) in `jetbrains.mps.ide.build` and regenerate as in step 4 of that guide. No automated local check detects a mismatch, and the product build on TeamCity can fail on it. Load [mps-build-language](../skills/mps-build-language/SKILL.md) to edit a build script and [mps-distribution-build](../skills/mps-distribution-build/SKILL.md) when a plugin, module or jar enters or leaves the distribution. |

### Find the build-script Java module

The build script's Java module often has a different name from the IDEA module. Search `build/*.xml` for the IDEA module's source root. The enclosing `java.compile.<name>` target gives the name and build project, and its `<classpath>` lists the declared entries. For example, IDEA module `editor-api` is `mps-editor-api` in `build/mpsBootstrapCore.xml`.

## IDEA modules

To check a production boundary, follow every non-`TEST` dependency transitively, exported or not, including library `orderEntry` elements. This overestimates the real classpath on purpose. Treat a path found this way as a reason to look closer, not as proof of a classpath entry.

| Boundary to preserve | Evidence and practical consequence |
| --- | --- |
| Keep the public API small | `openapi` depends only on `mps-annotations`. Keep implementation types such as those from `kernel` out of API signatures. |
| Keep core headless | From the modules under `core/`, the only reachable modules outside it are `baseLanguage-runtime`, `closures-runtime`, `collections-runtime` and `tuples-runtime`. No `core/` module uses project library `Idea-platform` outside `TEST` scope. Use narrow libraries such as `com.intellij.openapi`, `gnu.trove` and `org.jdom`. Review any expansion, including through a shared helper. |
| Keep feature plugins downstream | No non-test path from `core/`, `languages/`, `editor/`, `platform/` or `workbench/` reaches `plugins/`. Put an integration that needs a feature plugin on the plugin side. |
| Keep build tools usable without the workbench | JPS reaches just one module under `plugins/`, `mps-java-core`. Keep IDE services in `mps-java-platform`. The analogous VCS direction is `vcs-platform → vcs-core`. |
| Preserve narrower APIs inside the IDE | `editor-api` depends only on `kernel` and `components`. Use it when possible. `editor-runtime` already reaches `mps-workbench`. Check actual paths before assuming a module called “API” or “runtime” is headless. |

Use `TEST` for test-only access. Production modules use `testbench` only at `TEST` scope. IDEA module `gensources` is the one exception. Keep production code independent of fixtures, samples and test infrastructure.

Use `COMPILE` for production compilation and execution, `RUNTIME` for execution alone and `PROVIDED` only when the host supplies the dependency at runtime. Leave exports off unless consumers intentionally need the provider through this module. Exports are rare and all use `COMPILE` scope. Check downstream consumers before changing an export.

## Third-party libraries

- Prefer a library that is already available. The IntelliJ Platform ships many libraries. For example, project library `google.gson` points to the platform's `lib/util-8.jar`. `license/third-party-libraries.json` lists the platform's libraries. Use the platform's copy instead of adding a second version. `.idea/libraries/` lists the project libraries, and stub solutions under `languages/core/stub/`, such as `org.jdom` and `gnu.trove`, expose some of them to MPS models.
- Ask the user before adding a library that is not yet available. A library that MPS adds itself needs an entry in the `update-licence-info` target of `build/getDependencies.xml`, an Ivy definition under `build/` fetched by `getDependencies.xml`, an IDEA project library, a stub or library entry for MPS models that use it, and a place in the plugin layout.

## IntelliJ Platform plugins

- Keep the base independent of features. The [MPS Core plugin](../../plugins/mps-core/META-INF/plugin.xml#L18) has the ID `jetbrains.mps.core` and depends only on `com.intellij.modules.lang`. The [workbench descriptor](../../workbench/mps-workbench/source/META-INF/MPSPlugin.template.xml#L7) declares `com.intellij.modules.mps` as the MPS IDE host module. Every other named source descriptor under `plugins/` directly requires the Core plugin, the host module or both. Preserve the requirements of the plugin you change.
- Keep API providers independent of their clients. For example, `jetbrains.mps.execution.configurations → jetbrains.mps.execution.languages → jetbrains.mps.debugger.api → jetbrains.mps.execution.api`. Put code needing both sides in a downstream integration.
- **A dependency across plugins needs a plugin dependency.** If an IDEA module or MPS module packaged in plugin P gains a dependency on a module packaged in plugin Q, P's descriptor must declare Q, as required or optional. Find the owning plugin in the layout of the generated scripts `build/mps*.xml`, not from the directory alone. For example, `build/mpsCore.xml` packages `jetbrains.mps.execution.util` into the MPS Core plugin as `mps-core/languages/util/`, although its virtual folder is `plugins.execution`. [mps-distribution-build](../skills/mps-distribution-build/SKILL.md) explains the layout.
- Declare required providers explicitly. Isolate optional provider classes and registrations so the plugin loads with the provider absent. Preserve any `config-file`, such as `MPSVcsGit.xml` for optional `Git4Idea`. Exercise the plugin with and without the optional provider. If you cannot do that locally, say so.
- Distinguish legacy `depends`, `dependencies/plugin`, `dependencies/module` and descriptor includes. Resolve the owning source or generating model before changing a repeated ID. For example, [plugins/mps-make/META-INF/plugin.xml](../../plugins/mps-make/META-INF/plugin.xml) depends on `com.intellij.java`, but the descriptor generated into `plugins/mps-make/source_gen/jetbrains/mps/ide/make/actions/plugin.xml` does not. Check the product build before reconciling them. The locally generated, untracked platform descriptor `workbench/mps-workbench/source/META-INF/MPSPlugin.xml` reflects the platform available on that machine.
- Resolve a content-module dependency by module name and a plugin dependency by plugin ID. For example, the DevKit plugin `jetbrains.mps.ide.devkit` declares `intellij.spellchecker` as a module.

## MPS modules

Use MPS MCP to check module references, kinds and declarations with `mps_mcp_get_project_structure` and `includeDependencies=true`. Choose the [relationship](ontology.md#which-dependency-is-missing) by the consumer’s need. A virtual folder or name suffix is insufficient to identify a deployment layer. For example, `jetbrains.mps.kotlin` in `core.languages.kotlin` extends `jetbrains.mps.execution.util` in `plugins.execution`.

| Need | Relationship to check | Practical consequence |
| --- | --- | --- |
| Write nodes in a language | Model language use, directly or through a DevKit | `usedLanguages` records the language. Check that the model also imports any models it references. |
| Reference another model's declarations | Model import, module visibility and reference scope | Use an ordinary `Default` dependency when visibility is missing. Check existing re-exports first. |
| Extend a language | Language → Language via `extendedLanguages` | Add a companion `Default` dependency only when the extending language's own models import the parent's models or classes. Most extending languages have none. This refines the companion advice in `mps-aspect-accessories`. |
| Emit nodes of another language | Source Language → output Language via `Generation Target` | Keep this direction. Exclude languages used only in template queries. |
| Supply helpers called by generated code | Language → Solution via `runtimeModules` | The target is always a solution. Add a parallel ordinary dependency only when the language implementation also needs access. Most have none. |
| Reuse generator facilities | Generator → Generator via `depGenerators`, `Design` or `Default` | Load [mps-aspect-generator](../skills/mps-aspect-generator/SKILL.md) to choose the kind. Many generator-to-generator dependencies use `Default`. Verify generation order separately. |
| Bundle languages or solutions | DevKit exports languages or solutions and extends other DevKits | DevKits have no ordinary dependencies. |

Keep re-export off unless downstream consumers need the provider through this module. Re-exports are rare and all use `Default` scope.

Keep generator-only helpers in the generator. No ordinary dependency from a solution or language targets a generator. For generated runtime calls, verify a consuming solution can compile and execute with its declared runtimes.

Stub solutions under `languages/core/stub/`, such as `MPS.Core`, `MPS.Editor` and `MPS.Workbench`, expose compiled Java classes to MPS models. For headless MPS modules, prefer the narrowest stub that supplies the required classes. The `Default` paths from `MPS.Core`, `MPS.Generator` and `MPS.TextGen` stay clear of `MPS.IDEA`, `MPS.Editor`, `MPS.Platform` and `MPS.Workbench`. Despite the name, the IDEA module `platform` under `core/` and the stub solution `MPS.Platform` are unrelated. Don't infer one's dependencies from the other.

Keep production modules independent of samples and test fixtures. The only ordinary dependency into the `samples` virtual-folder subtree from outside it is `jetbrains.mps.testbench.make → jetbrains.mps.baseLanguage.math.tests`. Distinguish a shipped testing language from its own tests.

## Review the change

Authors apply every step. Reviewers apply steps 1 to 5 and check in step 6 that the author reported the results.

1. **Find every changed declaration.** Run `git diff --name-only` and look for:
   - `.iml` files, `.idea/modules.xml`, `.idea/libraries/` and `.idea/artifacts/`, which maps IDEA modules to jars;
   - `plugin.xml` files and the descriptors they include or name in `config-file`;
   - MPS descriptors (`.mpl`, `.msd`, `.devkit`) and models, including `jetbrains.mps.ide.build`;
   - `build/ivy*.xml`, `build/getDependencies.xml` and the generated `build/*.xml` scripts.

   Read the diffs of all of them, including the MPS files, as [AGENTS.md](../../AGENTS.md) allows. Confirm the resulting MPS declarations with `mps_mcp_get_project_structure`, because a diff often identifies modules and models by ID and omits the unchanged context:
   - pass the module's persistent reference as `startingPoint`, because a plain name shared with a model resolves to the model;
   - set `includeDependencies=true`;
   - add `includeModels=true` for model imports and used languages.

   MPS MCP shows the project open in MPS. If that is not the reviewed revision, say that the MPS declarations could not be confirmed. If your role forbids reading MPS diffs, compare the current declarations with the change the author describes. If the intent of a change is unclear, ask.
2. **Avoid creating or enlarging a cycle.** For each proposed `A → B`, trace whether `B` already reaches `A`, and check the full change together. For MPS, dump `mps_mcp_get_project_structure` with `includeDependencies=true`; a large dump goes to a file. Compute reachability from that dump with a short script. For IDEA, follow the `orderEntry type="module"` elements of the `.iml` files. A user can explain a single MPS path or cycle with the dependency analyzer of the DevKit plugin. The named source plugin graph is acyclic even with optional links. Language extension, DevKit extension, `depGenerators`, generator `Design` dependencies and `Generation Target` are each acyclic when checked separately.
3. **Compare with the baseline.** Some IDEA modules already have mutual non-test paths, such as `kernel`, `project` and `constraints-runtime`. Some MPS modules already have mutual `Default` paths, such as `MPS.Editor ↔ MPS.Platform`. Treat a new reverse path as a finding. Avoid unrelated cleanup of existing cycles.
4. **Inspect which providers consumers gain or lose, including through re-exports.** Before removing or narrowing a dependency, check callers, generated code and runtime registrations. For MPS, check [visibility, compilation and execution](platform.md#from-a-dependency-to-a-loaded-language) separately. For an exception, record the new path, why the consumer needs it and which environment supplies it, in the commit message or the review report.
5. **Check that the systems agree.**
   - A dependency across plugins has a matching [plugin dependency](#intellij-platform-plugins).
   - An MPS module and the IDEA module that compiles its `source_gen`, often `gensources`, declare matching dependencies.
   - A changed `.iml` or library dependency has a matching classpath entry in the Java module's build script declaration. No automated local check detects a mismatch. Confirm the entry in the generated `<classpath>`, or report it as needing the remote build.
   - `mps_mcp_check_root_node_problems` on `jetbrains.mps.ide.build` reports no new `dependencies should be extracted into build script` error, and changed build scripts are regenerated.
   - A new third-party library has the user's approval and an entry in `update-licence-info`.
6. **Validate.** Follow the [quality gates](../quality-gates.md) for the affected scope. Build the JVM consumer, check changed MPS modules and regenerate affected consumers. Run `CoreTestSuite` when a dependency of an MPS module under `core/`, `editor/`, `languages/`, `workbench/` or `plugins/` changes. Exercise headless or plugin-absent operation when relevant. Reviewers list unreported or skipped checks as residual risk.

## Evidence and limits

The examples come from a dependency survey of commit `10186e7c3e4d` (MPS 2026.1, 15 December 2026). It covered the module dependencies of the open IDEA project, the plugin descriptors and embedded platform content modules, and the modules of the open MPS project. It omitted libraries, model imports, generation order, included descriptors and separately opened projects. Re-check a statement against the current declarations before relying on it. The survey cannot prove a dependency is unused, missing from a build or available at runtime.
