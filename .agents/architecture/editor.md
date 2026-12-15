# Projectional editor and workbench

[Architecture index](README.md) · [Semantics](semantics.md) · [IDE services](services.md)

## From a node to a screen

1. **Open a node.** The workbench represents nodes with `MPSNodeVirtualFile` in [mps-platform](../../workbench/mps-platform/). [mps-editor](../../workbench/mps-editor/) connects `MPSEditorOpener`, `MPSFileNodeEditorProvider` and `MPSFileNodeEditor` to IntelliJ's file editors. This virtual file represents a navigable element. Model storage may hold many roots together.
2. **Choose a projection.** A `ConceptEditorDeclaration` in the language's `.editor` model describes how to render a concept. Editor components factor out reusable pieces. Concept inheritance, editor hints and context can select different presentations. The inspector can display another view of the selected node. Inspect [multipleProjections](../../samples/multipleProjections/) for an example.
3. **Create cells.** [Editor Language](../../languages/languageDesign/editor/) defines the cell models authors use. [editor-api](../../editor/editor-api/) defines the runtime contracts. [editor-runtime](../../editor/editor-runtime/source/jetbrains/mps/nodeEditor/) implements `EditorComponent`, `EditorManager`, cells, layout, selection and input. [editorlang-runtime](../../editor/editorlang-runtime/) supports generated editors. A collection cell lays out nested cells. A label can show a constant, a property or the presentation of a reference.
4. **Update after an edit.** An editor action changes the tree under a [command](storage.md). [UpdaterImpl](../../editor/editor-runtime/source/jetbrains/mps/nodeEditor/updater/UpdaterImpl.java) tracks related nodes, reference targets and property reads. The editor can update only affected cells. Selection and caret restoration, layout and highlighting each have separate responsibilities.

For a single malformed projection, inspect the concept editor and styles. If unrelated languages wrap lines incorrectly, check the shared layout such as `CellLayout_Indent`. For a cursor bug, record which node owns the cell, the cell ID, text offset, selection and whether the inspector was active. A referenced node supplying the visible text can differ from the node being edited.

## What handles an input?

| User operation | Definition and runtime | Focused check |
| --- | --- | --- |
| Complete a child or replace a node | A substitute menu offers candidates. A transformation menu supplies operations by location, including completion. Check the owning cell's menu, inherited contributions and [scope](semantics.md). | [Substitute menu tests](../../testbench/testsolutions/editor.menus.substitute.tests/) |
| Type at the edge of a cell | A left or right side transform can wrap or replace a node. The edge cell may belong to a child. A unique strict match can execute immediately. | [Side transform tests](../../testbench/testsolutions/editor.menus.sideTransform.tests/) |
| Press Delete or a shortcut | The editor's action map handles semantic operations such as deletion. A keymap binds keystrokes. Named maps need an attachment or an applicable global declaration. | Check the resulting tree and selection in an `EditorTestCase`. |
| Initialize a replacement or paste content | [Actions Language](../../languages/languageDesign/actions/) defines `NodeFactories`, `PasteWrappers` and `CopyPasteHandlers` in `.actions`. [NodeFactoryManager](../../editor/actions-runtime/) runs setup for factory-aware creation. [editing-runtime](../../editor/editing-runtime/) contains data transfer support. | Compare new, replace and paste. Raw node allocation can skip factory setup. See [actions tests](../../testbench/testsolutions/actions.test/). |
| Invoke an intention or quick fix | [Intentions](../../languages/languageDesign/intentions/) describe applicable transformations in `.intentions`. [IntentionsManager](../../editor/intentions-runtime/) collects available actions. Quick fixes are associated with diagnostics. | Compare Alt+Enter on the node and its parent. Check the rule producing a required diagnostic. |
| Use context actions | The context assistant uses menu contributions. [mps-context-actions](../../plugins/mps-context-actions/) supplies a sidebar and its own menu language. | [Assistant tests](../../testbench/testsolutions/editor.menus.contextAssistant.tests/) and the plugin's `testModules` |

## Workbench UI and saved state

For a window that disappears or loses its contents after restart, separate registration, saved state and restoration. [BaseTool](../../workbench/mps-platform/source/jetbrains/mps/ide/tools/BaseTool.java) handles tool window registration with IntelliJ. [BaseTabbedProjectTool](../../workbench/mps-platform/source/jetbrains/mps/ide/tools/BaseTabbedProjectTool.java) manages tabs. A visible window does not guarantee that its contents were saved.

| Symptom | First place to inspect |
| --- | --- |
| A tool window loses settings | Find the component that owns the setting and check what its `getState` saves and when `loadState` applies it. Start with [TODO](../../plugins/mps-ide/modules/tools.todo/), [Model Checker](semantics.md#how-an-error-reaches-the-user) or [Dependency Viewer](../../plugins/mps-devkit/languages/depanalyzer/). For Structure content, check [NodeStructureViewProviderImpl](../../workbench/mps-workbench/source/jetbrains/mps/workbench/structureview/NodeStructureViewProviderImpl.java) for the active file. |
| Find Usages restores a tab but loses results, grouping or rerun behavior | [UsagesViewTool](../../workbench/mps-ui/source/jetbrains/mps/ide/findusages/view/UsagesViewTool.java) persists tabs and default options. Follow `UsageViewData` into `SearchTaskImpl` for the search to rerun and `UsagesView` for the result tree. Compare reopening the project with rerunning the search. |
| Project pane order changes | Follow `ProjectTree.reorder` and [TreeNodeSortService](../../workbench/mps-workbench/source/jetbrains/mps/ide/projectPane/TreeNodeSortService.java) for the active pane and parent. Check whether children are out of order or filtered out by view options. |
| A restored editor tab stays at “Loading...” | `MPSFileNodeEditorProvider` reads and writes editor state. `MPSFileNodeEditor` can receive that state before the model loads. Check when the placeholder file resolves to a node and when `initEditor` applies pending state. |

For a freeze, identify the work blocking the event dispatch thread (EDT). See [IntelliJ Platform compatibility](platform.md#idea-integration) for slow operations and action updates.

## Specialized views and UI

* **Diagrams and graph layout.** [mps-diagram-editor](../../plugins/mps-diagram-editor/) defines `CellModel_Diagram`, nodes, ports, connectors and palettes in `jetbrains.mps.lang.editor.diagram.structure`. The figures language describes shapes. Runtime views and palette models live in `jetbrains.mps.lang.editor.diagram.runtime`. [Jetpad](../../plugins/jetpad/) supplies libraries. For graph layout, check `DiagramCell` in `jetbrains.mps.nodeEditor.cells.jetpad` and the runtime's `DiagramDecoratorView` before following layout into the Jetpad library. See the plugin's [hybrid and diagram tests](../../plugins/mps-diagram-editor/test/).
* **Tables and forms.** [mps-core/languages/languageDesign](../../plugins/mps-core/languages/languageDesign/) contains table and form languages and runtimes. [Table tests](../../testbench/testsolutions/editor.table.test/) and [form tests](../../testbench/testsolutions/editor.forms.test/) exercise projections over ordinary model nodes.
* **Annotations on screen.** [mps-tooltips](../../plugins/mps-tooltips/) adds `CellModel_Tooltip`. [mps-spellcheck](../../plugins/mps-spellcheck/) connects editor content to the platform spell checker. The runtime highlighter also displays [checker reports](semantics.md).
* **Navigation and presentation.** [mps-workbench](../../workbench/mps-workbench/) contains `ProjectPane`, logical `ProjectTree`, file views, tabs and bookmarks. [mps-ui](../../workbench/mps-ui/) contains reusable dialogs, property editors, messages and usage trees. [mps-navbar](../../plugins/mps-navbar/) exposes model hierarchy in the navigation bar. [platform/psi](../../platform/psi/) supplies IntelliJ Program Structure Interface representations for MPS elements.
* **Icons and help.** Check the concept's icon and applicable presentation rules for a language-specific image. [mps-icons](../../workbench/mps-icons/) contains shared `MPSIcons`. [mps-tips](../../workbench/mps-tips/) supplies product tips. [Workbench resources](../../workbench/resources/) register productivity features. UI text can come from [resource bundles](../../core/resources_en/).

[Editor instrumentation](../../editor/instrumentation/) provides a Java agent that exposes JVM instrumentation through `Agent.getInstrumentation()`. It is separate from the [Projectional Agent Toolkit](services.md#projectional-agent-toolkit).

For runtime regressions see [EditorTestSuite](../../editor/editor-runtime/tests/jetbrains/mps/nodeEditor/EditorTestSuite.java). For language-level changes see the [editor](../skills/mps-aspect-editor/SKILL.md) and [menus and keymaps](../skills/mps-aspect-editor-menus-and-keymaps/SKILL.md) guides.
