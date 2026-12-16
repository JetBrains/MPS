# Layouts (`BuildProject.layout`)

Exactly one `BuildLayout` node whose `children` are layout entries. Layout entries compose: a folder contains jars, a jar contains compiled modules, etc. The layout can also pull in artifacts from the scripts this one depends on.

## Layout Concepts

| Concept (editor keyword) | Purpose |
|---|---|
| `BuildLayout` | Root of the output spec (single node) |
| `BuildLayout_Folder` | A named folder |
| `BuildLayout_Zip` / `BuildLayout_Tar` | An archive — children become its contents |
| `BuildLayout_Jar` / `BuildLayout_War` | A jar or war file — children are its contents |
| `BuildLayout_File` | Copies a single source file into this location |
| `BuildLayout_Files` (`files from`) | Copies files from a source `path`, filtered by selectors in `parameters` |
| `BuildLayout_Import` (`import`) | Copies a folder or file node (reference `target`) from a dependency's layout, e.g. `mpsStandalone::bin` |
| `BuildLayout_ImportContent` (`import files from`) | Copies the *contents* of a dependency's layout node (reference `target`), filtered by `selectors` — e.g. `mpsStandalone::lib` minus `branding.jar` |
| `BuildLayout_CompileOutputOf` | Compiled classes of a declared `BuildSource_CompilablePart` — a `BuildSource_JavaModule` or an MPS `BuildMps_Module` (reference `module`) |
| `BuildMpsLayout_ModuleJars` | The jar(s) of a declared `BuildMps_AbstractModule` (reference `module`) |
| `BuildMpsLayout_Plugin` (`plugin`) | A declared `BuildMps_IdeaPlugin`, see `references/mps-plugins.md` |
| `BuildMpsLayout_PluginDescriptor` (`plugin descriptor of`) | Only the generated `plugin.xml` of a declared plugin |
| `BuildLayout_EchoProperties` / `BuildLayout_EchoXml` | Writes a generated properties / XML file (e.g. the `build.number` property file of a standalone IDE) |
| `BuildLayout_JarManifest` (`manifest`) | Inside a `BuildLayout_Jar`: the jar's `META-INF/MANIFEST.MF`, built from `parts` (`BuildLayout_JarManifest_Attribute`: `name`, `value`; `BuildLayout_JarManifest_Section`) |

## Named Containers

`BuildLayout_Folder`, `BuildLayout_Zip`, `BuildLayout_Jar`, `BuildLayout_War` and `BuildLayout_Tar` all take a required `containerName` child (a `BuildStringNotEmpty`) — that's the folder or archive file name.

## Typical MPS-Plugin Layout (from `SampleCustomAspect.build`)

```json
{
  "concept": "jetbrains.mps.build.structure.BuildLayout",
  "children": [{
    "role": "children",
    "nodes": [{
      "concept": "jetbrains.mps.build.structure.BuildLayout_Zip",
      "children": [
        { "role": "containerName", "nodes": [ /* BuildStringNotEmpty "SampleCustomAspect.zip" */ ] },
        { "role": "children", "nodes": [{
            "concept": "jetbrains.mps.build.mps.structure.BuildMpsLayout_Plugin",
            "references": [{ "role": "plugin", "target": "SampleCustomAspect" }],
            "children": [{
              "role": "packagingType",
              "nodes": [{ "concept": "jetbrains.mps.build.mps.structure.BuildMpsLayout_AutoPluginLayoutType" }]
            }]
        }]}
      ]
    }]
  }]
}
```

## Packaging a Plain Java Module

```json
{
  "concept": "jetbrains.mps.build.structure.BuildLayout_Zip",
  "children": [
    { "role": "containerName", "nodes": [ /* "MyLib.zip" */ ] },
    { "role": "children", "nodes": [{
      "concept": "jetbrains.mps.build.structure.BuildLayout_Jar",
      "children": [
        { "role": "containerName", "nodes": [ /* "mylib.jar" */ ] },
        { "role": "children", "nodes": [{
          "concept": "jetbrains.mps.build.structure.BuildLayout_CompileOutputOf",
          "references": [{ "role": "module", "target": "module-A" }]
        }]}
      ]
    }]}
  ]
}
```

A `BuildLayout_Jar` can also stand at the top level of the layout; it then lands in `build/artifacts/<script name>/` beside any zip.

### A Runnable Jar (`java -jar`)

`java -jar` needs a `Main-Class` attribute in the manifest. Add a `BuildLayout_JarManifest` to the jar's `children`:

```json
{
  "concept": "jetbrains.mps.build.structure.BuildLayout_JarManifest",
  "children": [{ "role": "parts", "nodes": [{
    "concept": "jetbrains.mps.build.structure.BuildLayout_JarManifest_Attribute",
    "children": [
      { "role": "name",  "nodes": [ /* BuildStringNotEmpty "Main-Class" */ ] },
      { "role": "value", "nodes": [ /* BuildStringNotEmpty, the main class's qualified name */ ] }
    ]
  }]}]
}
```

Check the result with `unzip -p <jar> META-INF/MANIFEST.MF` and `java -jar <jar>`.

## Parallel Assembly

Since MPS 2026.3, a layout container can assemble its immediate child containers in parallel. The generator wraps them in an Ant `<parallel>` task with one `<sequential>` per branch. It is off by default.

- **Where to set it.** Every `BuildLayout_Container` has the boolean property `parallel` and the optional child `threadCountExpression` (a `BuildString`). The Inspector shows them as `[parallel: true, threads: 4]` on the default layout (select its `default layout:` heading), on named layouts (`BuildNamedLayout`), on folders, zips, jars, wars and tars, and on `filemode`. The `threads` field appears only when `parallel` is true, and an empty field shows `auto`. The editor text does not show these settings, so `PLAIN TEXT` output hides them. Read them with `AGENTIC VIEW` (`parallel=true`, `threadCountExpression`).
- **What becomes a branch.** A branch is an immediate child that is a folder, zip, jar, tar or war when the layout generator runs. That covers `BuildLayout_Folder`, `_Zip`, `_Jar`, `_Tar` and `_War`. The MPS build generator first turns some MPS entries into such containers. `BuildMpsLayout_Plugin` and `BuildMpsLayout_FolderWithSources` become folders. `BuildMpsLayout_ModuleJars` becomes the module jar, one jar per generator and, when present, the `-src` and `-doc` jars; each of these jars is a separate branch. A `files of` entry for a branding (`BuildLayout_FilesOf` of a `BuildMps_Branding`) becomes `branding.jar`. A branch includes the child's preparation, all its nested contents and the packaging of its archive.
- **What stays in the parent.** All other children run in the parent after the parallel block, even if they come before a branch in the layout. These are files, copies, imports, echo files, compile output and transparent containers such as `filemode`, together with their contents. If fewer than two children are branches, the generator does not emit `<parallel>`. A single branch still runs before the children that stay in the parent.
- **One level only.** A branch runs its own children one after another unless it sets `parallel` too. Nested parallel containers produce nested `<parallel>` tasks. Each limit is independent: an outer limit of `2` with an inner limit of `3` in two branches can run six inner branches at once. Setting `parallel` on a `BuildMpsLayout_Plugin` has no effect on its contents, and its editor does not show the setting.
- **Literal thread limit.** A positive integer sets Ant's `threadCount`. An empty field or `0` omits the attribute, so Ant uses one thread per branch. On a container without `parallel`, the generator ignores the limit.
- **Macro thread limit.** A reference to a Var macro (`BuildVarRefStringPart`) becomes `threadCount="${<macro>}"`. Ant resolves it at build time. To override it, pass `-D<macro>=<n>`. The value `0` again means one thread per branch. Give the macro an initial value: if the value is empty, not a number or negative, the Ant build fails.
- **Checks.** The checking rule `check_BuildLayoutThreadCount` reports a negative or non-numeric literal ("Thread count must be a non-negative integer"), also on a container that is not parallel. It does not check a value that contains a macro reference.
- **Failures.** If a branch fails, Ant still runs all other branches, including those that wait for a free thread, and then fails the build.
- **Disjoint outputs.** Make sure that branches, including the jars of module jars, write to separate paths. The generator does not check for overlaps, and Ant does not report concurrent writes to the same file. A child that stays in the parent can overwrite branch output, because it runs after the branches. Ant properties are global and cannot change after they are set: if two branches set the same property, the branch that sets it first sets the value for both.

Blueprint of a parallel container with a literal limit (for a macro limit, put a `BuildVarRefStringPart` with reference `macro` into `parts` instead of the text part):

```json
{
  "concept": "jetbrains.mps.build.structure.BuildLayout_Folder",
  "properties": [{ "name": "parallel", "value": "true" }],
  "children": [
    { "role": "containerName", "nodes": [ /* BuildStringNotEmpty "lib" */ ] },
    { "role": "children", "nodes": [ /* the folders, archives, plugins or module jars to assemble in parallel */ ] },
    { "role": "threadCountExpression", "nodes": [{
      "concept": "jetbrains.mps.build.structure.BuildString",
      "children": [{ "role": "parts", "nodes": [{
        "concept": "jetbrains.mps.build.structure.BuildTextStringPart",
        "properties": [{ "name": "text", "value": "4" }]
      }]}]
    }]}
  ]
}
```

To parallelize the top-level entries, put the same `parallel` property and `threadCountExpression` child directly on the `BuildLayout` node or on a `BuildNamedLayout`. To check the result, MAKE the model and look for `<parallel` in the generated Ant file.

Examples in the MPS sources: the `parallelLayout` script in `jetbrains.mps.build.sandbox` covers macro, literal and automatic limits, containers with one branch or none, and children that stay in the parent. In `jetbrains.mps.ide.build`, the layout of `mpsDistribution` and the `languages` folder of `mpsBootstrapCore` use a limit of `4`.
