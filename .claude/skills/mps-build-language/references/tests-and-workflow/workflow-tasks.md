## Workflow-Style Custom Tasks (`jetbrains.mps.build.workflow`)

Custom Ant targets and additions to the generated ones. Add one `BuildCustomWorkflow` (keyword `workflow`, concept `jetbrains.mps.build.structure.BuildCustomWorkflow`) to `BuildProject.aspects`; its `parts` hold the tasks and task parts. Every `BwfTask` becomes a `<target>`: its `dependencies` (`BwfTaskDependency`, reference `target`) become the target's `depends`, and its `subTasks` (`BwfSubTask`, each with `statements` and optional `before` / `after` ordering among subtasks) hold the Ant statements. A `BwfAntStatement` wraps one `jetbrains.mps.core.xml` element (`XmlElement`, `tagName`, `attributes` of `XmlAttribute` with an `XmlTextValue`); the script's Ant properties (`${basedir}`, `${build.layout}` = `build/artifacts/<script name>`, `${build.tmp}`, macros) can be used in the text.

```json
{
  "concept": "jetbrains.mps.build.structure.BuildCustomWorkflow",
  "children": [{ "role": "parts", "nodes": [
    {
      "concept": "jetbrains.mps.build.workflow.structure.BwfTask",
      "properties": [{ "name": "name", "value": "checksums" }],
      "children": [
        { "role": "dependencies", "nodes": [{
          "concept": "jetbrains.mps.build.workflow.structure.BwfTaskDependency",
          "references": [{ "role": "target", "target": "assemble" }]
        }]},
        { "role": "subTasks", "nodes": [{
          "concept": "jetbrains.mps.build.workflow.structure.BwfSubTask",
          "properties": [{ "name": "name", "value": "sha256" }],
          "children": [{ "role": "statements", "nodes": [{
            "concept": "jetbrains.mps.build.workflow.structure.BwfAntStatement",
            "children": [{ "role": "element", "nodes": [{
              "concept": "jetbrains.mps.core.xml.structure.XmlElement",
              "properties": [{ "name": "tagName", "value": "checksum" }, { "name": "shortEmptyNotation", "value": "true" }],
              "children": [{ "role": "attributes", "nodes": [
                { "concept": "jetbrains.mps.core.xml.structure.XmlAttribute", "properties": [{ "name": "attrName", "value": "file" }],
                  "children": [{ "role": "value", "nodes": [{ "concept": "jetbrains.mps.core.xml.structure.XmlTextValue", "properties": [{ "name": "text", "value": "${build.layout}/MyPlugin.zip" }] }] }] },
                { "concept": "jetbrains.mps.core.xml.structure.XmlAttribute", "properties": [{ "name": "attrName", "value": "algorithm" }],
                  "children": [{ "role": "value", "nodes": [{ "concept": "jetbrains.mps.core.xml.structure.XmlTextValue", "properties": [{ "name": "text", "value": "SHA-256" }] }] }] }
              ]}]
            }]}]
          }]}]
        }]}
      ]
    },
    {
      "concept": "jetbrains.mps.build.workflow.structure.BwfTaskPart",
      "references": [{ "role": "task", "target": "clean" }],
      "children": [{ "role": "subTasks", "nodes": [ /* BwfSubTask with a <delete dir="..."/> */ ] }]
    }
  ]}]
}
```

After a MAKE this gives (walked) a target `<target name="checksums" depends="assemble">` holding `<checksum file="${build.layout}/MyPlugin.zip" algorithm="SHA-256" />`, and the subtask's `<delete>` at the end of `clean`.

- **Depending on generated targets.** A `BwfTaskDependency` or a `BwfTaskPart.task` names any task in scope, resolved by name: the tasks of this workflow and the library tasks of the plugins in use (`build`, `clean`, `assemble`, `fetchDependencies`, … in `jetbrains.mps.build.workflow.preset.general`; `run-mps-code` of the `mps-runner` plugin in `jetbrains.mps.build.mps.runner.accessories`). The per-module targets (`run.<solution>`, `java.compile.<module>`, `test.<aspect name>`) are not tasks and cannot be named.
- **Hooking a task into an existing target.** A `BwfTaskPart` (keyword `task part for`) extends the task it names: its `subTasks` are appended to that target, and its `additionalDependencies` (`BwfTaskDependency`) are added to that target's `depends`. A task part's subtasks run inside the extended target, after all its dependencies.
- **Check the result in the generated file** after the MAKE: each `BwfTask` is a `<target>`, and its `depends` lists the dependencies in their order.
