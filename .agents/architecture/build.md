# Build, distribution and tooling

[Architecture index](README.md) · [Make](generation.md) · [Plugins](services.md) · [Tests](testing.md)

## Pick the build that owns the result

| Result | Entry point | What defines it |
| --- | --- | --- |
| JVM classes for running MPS from source | IntelliJ IDEA build and the [MPS configuration](../../.idea/runConfigurations/MPS.xml) | IDEA modules, source roots, project libraries and artifacts, including checked-in generated sources. |
| Regenerated language or solution | MPS [Make](generation.md) | MPS module facets, dependencies, generation plans, templates and text generation. |
| MPS generation inside an IntelliJ build | [JPS plugin](../../jps/jps-plugin/) | JPS module targets, MPS facet configuration, Make service and generated file reporting. |
| Reusable Ant script or plugin layout | [Build Language](../../plugins/mps-build/languages/) | A `BuildProject` root defines dependencies, content, layout and output script. A build module and the module it packages have distinct identities. |
| MPS product, archives and Maven artifacts | [build/build.xml](../../build/build.xml) | Dependency acquisition, generated project scripts, assembly and release targets. The top-level `build.xml` in this checkout belongs to `buildOfSampleJavaExtensions`. |

## How the distribution is assembled

MPS builds much of itself. Bootstrapping makes enough of the platform and languages available to generate and compile the rest. Tracked generated sources let IDEA compile code whose authoritative definitions are models.

1. **Inputs.** [run_build.sh](../../build/run_build.sh) invokes the Ant orchestrator. Its `platform` target calls [getDependencies.xml](../../build/getDependencies.xml). Ivy definitions under [build](../../build/) describe external dependencies. [getResources.xml](../../build/getResources.xml) downloads platform-specific OpenJDK bundles for Windows, macOS and Linux. The [bundled Ant](../../tools/ant/) is build tooling.
2. **Definitions.** [mps-build](../../plugins/mps-build/) implements `jetbrains.mps.build`, MPS-specific extensions, workflows, startup, test manifests and runner support. The product's actual build definitions live in [the mpsBuild solution](../../plugins/mps-build/solutions/mpsBuild/), model `jetbrains.mps.ide.build`. Select by root concept as well as name. Both a `BuildProject` and a startup script are named `mps`.
3. **Generated scripts.** The `fileName` on a build project connects it to its generated script. `getResourcesAndBuildAll` invokes `mpsDistribution.xml` with `buildDependents`. The chain includes `mpsTrueBootstrap`, `mpsBootstrapCore`, workbench and plugin projects. A per-project `assemble` target produces a layout under `build/artifacts/<project>`. Change the model and regenerate when the script derives from MPS.
4. **Product.** `mpsStandalone` assembles shared standalone files. `mps` combines them with product content and plugins. `mpsDistribution` packages the combined layout. `mpsMaven` has separate assembly and publication targets. [Build resources](../../build/resources/) and the DMG and EXE scripts handle platform-specific packaging. This is the release engineering (RelEng) boundary.

For example, a missing Projectional Agent Toolkit plugin can be isolated by following the `mpsMcpTools` root in `jetbrains.mps.ide.build` to [mpsMcpTools.xml](../../build/mpsMcpTools.xml), its assembled plugin, the [mps aggregate](../../build/mps.xml) and [distribution](../../build/mpsDistribution.xml). `mpsMcpToolsDistribution` is a separate project. If the files are present, return to the [plugin descriptor and activation](services.md).

## Standalone app

A language team can ship a custom IDE with its own branding, launcher and plugin set. Start with that application's `BuildProject`. The MPS product's `mpsStandalone` project is a useful example of shared files, while the custom build determines what its users receive.

* **Branding and startup.** Inspect the `BuildMps_Branding` declaration for product and company information, version and artwork. Follow the branding reference from the [startup script](../../plugins/mps-build/languages/build.startup/) and check the main class, classpath and VM options. In `jetbrains.mps.ide.build`, the `MpsStartupScript` named `mps` points to the MPS branding and launches `jetbrains.mps.Launcher`.
* **Bundled plugins.** Compare the assembled product with its declared plugin set and each plugin's required platform modules. A plugin that works in the full IDE may depend on a facility omitted from a smaller product, such as version control.
* **Initialization.** [lang.plugin.standalone](../../languages/languageDesign/plugin-standalone/) defines `StandalonePluginDescriptor`, `ApplicationPluginDeclaration` and `ProjectPluginDeclaration`. If the launcher succeeds but a tool is missing, follow the [plugin lifecycle](services.md#which-extension-mechanism) and check application and project initialization separately.

## Build clients and hosts

* **Ant tasks.** [core/tool](../../core/tool/) separates `ant` task declarations and entry points (`GenerateTask`, `MakeTask`, `MigrationTask`, `LaunchTestTask`), `common` shared parameters, `builder` workers and `environment` project and library setup. [mps-ant-make](../../plugins/mps-ant-make/) supplies `MakeExecutor` in `jetbrains.mps.tool.make`. Check `ScriptSerializationTest` for a parameter transfer failure. For generation output compare the same input in the IDE.
* **JPS** is IntelliJ's external project build system. [common](../../jps/common/) carries shared settings and messages. `MPSModuleLevelBuilder` schedules work. `MPSMakeMediator` loads a `MakeServiceProvider`, configures output paths and delegates to Make. `MPSMakeFilesAfterProcessor` reports affected files to JPS. [java-jps-plugin](../../jps/java-jps-plugin/) contributes Java source stub roots. For duplicate compilation or missing generated roots check redirected paths and facet selection. Use `JpsMakeTestSuite` and [testData](../../jps/testData/).
* **IntelliJ Platform distribution.** [mps-platform](../../mps-platform/) contains `MPSBuilder` and `MPSProperties` for building the customized platform. [Staging patches](../../build/mps-platform/staging.patches/README.md) document platform adjustments. [workbench/mps-platform](../../workbench/mps-platform/) integrates MPS into the running IDE. [platform](../../platform/) contains PSI and disk conflict adapters. Follow the [platform source rules](../tools.md) for external platform code.
* **IDEA source roots.** [tools/tools](../../tools/tools/) contains `GeneratorsRunner`, `GensourcesModuleFile` and `CompilerXml`. The [Update gensources configuration](../../.idea/runConfigurations/Update_gensources_iml_and_compiler_xml.xml) maintains project metadata. Check `GenSourcesAndCompilerXmlGenerationTest` if new generated roots are absent from IDEA.

See the [Build Language guide](../skills/mps-build-language/SKILL.md), [distribution pipeline](../skills/mps-distribution-build/SKILL.md) and [quality gates](../quality-gates.md) for operational details.
