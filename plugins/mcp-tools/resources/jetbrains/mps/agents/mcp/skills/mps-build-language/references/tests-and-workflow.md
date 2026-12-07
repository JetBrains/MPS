# Test Configurations and Workflow Tasks

## Module Tests (`BuildModuleTestsPlugin`)

Runs `NodesTestCase`s and `EditorTestCase`s in an MPS-like environment. The actual concepts in `jetbrains.mps.build.mps.tests.structure` are `BuildAspect_MpsTestModules` (an aspect added to `BuildProject.aspects`), its optional `options` child `BuildMps_TestModules_Options`, `BuildMps_TestModules_Content`, `BuildMps_TestModuleGroup`, and `BuildMps_TestModule`. The run settings live on the options node, each as a child rather than a property: `haltonfailure`, `compressArgs`, `openTestReport` and `jvmArgs` (each a `BuildString`), `reportsDir` and `projectPath` (`BuildSourcePath`), and `requiredPlugins` (`RequiredPlugin`, reference `plugin` → a `BuildMps_IdeaPlugin`, for plugins auto-detection misses).

```json
{
  "concept": "jetbrains.mps.build.mps.tests.structure.BuildAspect_MpsTestModules",
  "properties": [
    { "name": "name", "value": "MyLangTests" }
  ],
  "children": [
    { "role": "options", "nodes": [{
      "concept": "jetbrains.mps.build.mps.tests.structure.BuildMps_TestModules_Options",
      "children": [
        { "role": "haltonfailure", "nodes": [{
          "concept": "jetbrains.mps.build.structure.BuildString",
          "children": [{ "role": "parts", "nodes": [{
            "concept": "jetbrains.mps.build.structure.BuildTextStringPart",
            "properties": [{ "name": "text", "value": "true" }]
          }]}]
        }]},
        { "role": "requiredPlugins", "nodes": [ /* RequiredPlugin, only if auto-detection fails */ ] },
        { "role": "jvmArgs",         "nodes": [ /* BuildString */ ] }
      ]
    }]},
    { "role": "modules", "nodes": [{
      "concept": "jetbrains.mps.build.mps.tests.structure.BuildMps_TestModuleGroup",
      "references": [{ "role": "group", "target": "MyLang" }]
    }]}
  ]
}
```

> Models with the `@tests` stereotype are generated into `test_gen`, which is not compiled by default. Set `sourcesKind` on the `BuildMps_Solution` to `tests` or `sources_and_tests` (Inspector: "with tests" / "with sources and tests"; default `sources` = "with sources") — otherwise the tests are never compiled or run. Every test module group needs at least one such solution.

### What the generated test target does

- `test` depends on `module-tests`, which depends on `assemble` and on one `test.<aspect name>` target per `BuildAspect_MpsTestModules`, so `ant -f <fileName> test` alone compiles, packages and runs the tests. It does not regenerate; add `generate` for that.
- The test target starts a headless MPS from `${artifacts.mps}` (`launchtests`, with its config and system folders under `build/config` and `build/system`), loads the plugins it detects (`mps-core`, `mps-testing`, `mps-junit5`, …) and the plugins of this script from their staging folder under `build/tmp/<script name>/`, opens the base directory as the project (the option `projectPath` overrides it), and runs the tests found in the test solutions' jars in the layout (`<testmodules>` points at `${build.layout}/<solution>.jar`, i.e. `build/artifacts/<script name>/`).
- **Every test solution must also be in the layout.** Otherwise the check warns "The module <name> is not contained in the layout of the build script" (rule `check_BuildMpsLayout_TestModules`). Its quick fix `jetbrains.mps.build.mps.tests.typesystem.includeIntoLayout_QuickFix` (apply it with `mps_mcp_apply_intention` on the `BuildMps_TestModuleGroup` or `BuildMps_TestModule`; it is not auto-applicable) adds a `BuildMpsLayout_ModuleJars` at the top level of the layout, outside any plugin, so the tests are not shipped with the plugin.
- **`haltonfailure` is false unless the option sets it.** A run whose tests fail then still ends `BUILD SUCCESSFUL`; only the reports and the `Test failure:` lines show the failures. Set it to `true` when failing tests must fail the build; a failing run then stops at the `launchtests` line with `Process exited with code …`.
- **Reports.** With `reportsDir` empty they are written into the base directory. A run writes `TEST-junit-jupiter.xml` and `TEST-junit-vintage.xml` and then renames them to `TEST-junit-jupiter-<script name>.xml` and `…vintage-<script name>.xml`; with `haltonfailure` true, a failing run stops before the rename. `clean` deletes only `build/tmp/<script name>`, `build/artifacts/<script name>` and the test MPS's config and system folders, so a reports folder outside those keeps an earlier run's files next to the new ones: compare the mtimes, or empty the folder before the run.
- **`jvmArgs` replaces the default test JVM arguments** (`-Xss2048k -Xmx1024m`) instead of adding to them; the generated `-Didea.*` and `-Djna.boot.library.path` arguments still follow it. Repeat the defaults in `jvmArgs` when you set it.
- **Platform-independent MPS on macOS (seen with MPS 2026.1 on Apple silicon, with editor tests).** The test target passes `-Djna.boot.library.path=${artifacts.mps}/lib/jna`, but the platform-independent distribution keeps the JNA library in per-architecture folders (`lib/jna/aarch64`, `lib/jna/amd64`). The test output then shows `Unable to load JNA library`, and every editor test fails with `Failure during test disposal` (a `NullPointerException` on `myFileNodeEditor`). `build.jna.library.path` is the property MPS provides for this case (MPS-37020; the MPS documentation's *Testing languages* topic mentions it for the generic distribution, MPS-38497); only its default (`${artifacts.mps}/lib/jna`, fitting an installed MPS) is wrong here (MPS-40586). Pass the host's folder on the Ant command line: `ant -f <fileName> test -Dbuild.jna.library.path=<MPS>/lib/jna/aarch64`. An Ant property cannot be redefined, so the command line wins over the script's value. `jvmArgs` cannot fix it, because its arguments come before the generated one and the last `-D` wins. An installed MPS for macOS (`<MPS>.app/Contents`) has the library directly in `lib/jna` and needs no override. Not checked: runs with only `NodesTestCase`s, and Linux.
- **A harmless MAKE warning.** A MAKE of a script that declares module tests and packages its own plugin in its own layout warns ``The plugin '<plugin>' was not found in the layout of `<script>'``. While it generates the test target, the generator looks for every plugin the tests need among the artifacts of dependency scripts, warns for this script's own plugin, and then adds that plugin from this script's layout. If the generated `launchtests` has `<plugin id="<id>" path="${build.tmp}/…"/>` for it, ignore the warning. Otherwise (the plugin belongs to another script), check that script's dependency and artifacts location.

## `run code from solution` (mps-runner plugin)

Executes code from a solution inside an MPS environment during the build. Import `jetbrains.mps.build.mps.runner`, add `BuildSolutionRunnerPlugin` to `plugins`, then add a `BuildSolutionRunnerAspect` (keyword `run code`, reference `solution`, property `classSimpleName`) to `BuildProject.aspects`. Its `requiredPlugin` children (`RequiredPlugin` → a `BuildMps_IdeaPlugin`) enable plugins, with their dependencies, in that MPS instance.

## Workflow-Style Custom Tasks (`jetbrains.mps.build.workflow`)

For one-off Ant commands or named targets, use the workflow language. Typically used for pre/post-processing steps outside the normal DSL.

```json
{
  "concept": "jetbrains.mps.build.workflow.structure.BwfTask",
  "properties": [{ "name": "name", "value": "customCopy" }],
  "children": [{
    "role": "subTasks",
    "nodes": [{
      "concept": "jetbrains.mps.build.workflow.structure.BwfSubTask",
      "properties": [{ "name": "name", "value": "copyFiles" }],
      "children": [{
        "role": "statements",
        "nodes": [{
          "concept": "jetbrains.mps.build.workflow.structure.BwfAntStatement",
          "children": [{
            "role": "element",
            "nodes": [{
              "concept": "jetbrains.mps.core.xml.structure.XmlElement",
              "properties": [{ "name": "tagName", "value": "copy" }]
              /* ... XML attributes and children ... */
            }]
          }]
        }]
      }]
    }]
  }]
}
```

A `BwfTask` holds no statements itself: its `subTasks` (`BwfSubTask`, each with `statements` and optional `before` / `after` ordering) carry them. `BwfTaskPart` (in the `parts` of a `BuildCustomWorkflow` aspect in `BuildProject.aspects`, reference `task`) registers a task to be inserted into the generated build, optionally contributing more `subTasks`.
