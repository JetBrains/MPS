# Models, persistence and version control

[Architecture index](README.md) · [Identity and references](ontology.md) · [Project lifecycle](platform.md)

## Model access and the SModel implementation

The [model API](../../core/openapi/source/org/jetbrains/mps/openapi/model/) describes the tree. The [kernel implementation](../../core/kernel/source/jetbrains/mps/smodel/) stores nodes, properties, children and references. `SModelBase` and `EditableSModelBase` in [extapi](../../core/kernel/source/jetbrains/mps/extapi/model/) manage the model exposed to clients. Model data can load lazily. Finding a model by name and materializing all of its roots are separate operations.

* **Read.** Use the repository's [ModelAccess](../../core/openapi/source/org/jetbrains/mps/openapi/module/ModelAccess.java). A read action protects access to attached nodes. Do not upgrade a read lock to a write lock. Resolve saved references again when moving between actions.
* **Change.** A write action permits mutation. An undoable IDE edit belongs in a command. `executeCommand` runs synchronously on the event dispatch thread (EDT), while `executeCommandInEDT` schedules a command. A UI callback alone does not guarantee model access.
* **Observe.** Read listeners can record dependencies, change listeners report modifications and command listeners delimit a group of edits. If the node changes but the screen stays stale, follow the [editor updater](editor.md). If undo fails, check command boundaries and the [kernel's model tests](../../core/kernel/tests/).
* **Resolve.** A static reference typically stores a target model and node ID. A dynamic reference uses resolve information and context to find a target. For a broken link, distinguish missing target identity, unavailable model and a [scope](semantics.md) that excludes an existing target.

“SModel” also names `jetbrains.mps.lang.smodel`, a [language for writing model operations](languages.md). A problem generating an operation and a problem in the operation's JVM implementation start in different places.

## From disk to an editable tree

| Stage | Contract and owner | First question |
| --- | --- | --- |
| Locate files | [core/vfs](../../core/vfs/) provides `IFile`, `IFileSystem` and `VFSManager` with local, archive and JRT support. `FileSystemBridge` in [mps-platform](../../workbench/mps-platform/) connects to IntelliJ's virtual file system (VFS). | Does the same path resolve and receive refresh events in the affected environment? |
| Discover models | A module's `ModelRoot` discovers models. `DefaultModelRoot` and `ModelRootBase` live in [core/kernel](../../core/kernel/). A `DataSource` represents the actual backing storage. | Does the source belong to the configured root? Can that source yield a model? |
| Load and save | [core/persistence](../../core/persistence/) installs factories through `MPSPersistence`. `DefaultModelPersistence`, `FilePerRootModelFactory` and `BinaryModelFactory` handle distinct representations. | Which factory handles the source? Does a save and reload preserve node identities, references and metadata? |
| Track external changes | `SModelFileTracker` associates files with models. [platform/vfs-tracking](../../platform/vfs-tracking/) handles conflicting disk and memory content through `ConflictResolverImpl`, backups and a choice of versions. | Was the model dirty when the file changed? Reproduce with `DiskMemoryConflictTest`. |
| Inspect memory | [mps-memtool](../../plugins/mps-memtool/) reports loaded models and supports unloading. | Is data still materialized, or did a later read reload it? |

The [persistence API](../../core/openapi/source/org/jetbrains/mps/openapi/persistence/) is the extension boundary for custom storage. [xmlPersistence](../../samples/xmlPersistence/) and [propertyPersistence](../../samples/propertyPersistence/) are examples. [PerRootPersistence](../../testbench/projects/PerRootPersistence/) and [testPersistence](../../testbench/modules/testPersistence/) are test fixtures. Use model-aware tools for all of them.

## Foreign declarations and stubs

A **stub model** exposes declarations from a library as model elements so that code can reference them. [Java stubs](../../core/java-stub/) read JVM classes. [Kotlin stubs](../../core/kotlin-stub/) also deal with Kotlin metadata and platform variants. `MPSPersistence` installs both. The [Kotlin plugin](../../plugins/mps-kotlin/ide/) contributes root configuration and fast search. A missing library declaration suggests a root, classpath, signature or identity problem. Check `MethodSignatureTest`, `GenericArrayParametersTest` or `StubModelLazyLoadStressTest`. Creating editable BaseLanguage source from Java follows the [converter](languages.md) instead.

## Version control and merge

A disk conflict involves a loaded model and its storage. A VCS merge compares revisions with a common base. Keep these cases separate even if the user encounters both after an update.

| Part of [mps-vcs](../../plugins/mps-vcs/) | Responsibility |
| --- | --- |
| [vcs-core](../../plugins/mps-vcs/vcs-core/) | Solution `jetbrains.mps.ide.vcs.core` owns `jetbrains.mps.vcs.diff` and its `changes` and `merge` models. `ChangeSetBuilder` computes differences. `MergeSession` and `MergeConflictsBuilder` reconcile edits. The standalone merge driver enters through `MergeDriverMain`. |
| [languages](../../plugins/mps-vcs/languages/) | `jetbrains.mps.vcs.mergehints` expresses language-specific merge guidance. Check the owning language when only its structures merge incorrectly. |
| [vcs-platform](../../plugins/mps-vcs/vcs-platform/) | Tracks current differences and supplies model, root and three-way viewers. Check `CurrentDifferenceRegistry` or `ModelDifferenceViewer` when the changes are correct but their display is stale. |
| [solutions](../../plugins/mps-vcs/solutions/) | IDE actions, change trees, revision integration and plugin registration. [mps-git4idea](../../plugins/mps-git4idea/) supplies stubs for Git integration. |

For incorrect change calculation start with `ChangesCalculationTest` and `StructuredChangesCalculationTest` in the [platform suite](testing.md). For per-root status or incremental updates use `RootStatusTest` and the `jetbrains.mps.ide.vcs.test.merge@tests` model. Compare semantic changes before inspecting the viewer.
