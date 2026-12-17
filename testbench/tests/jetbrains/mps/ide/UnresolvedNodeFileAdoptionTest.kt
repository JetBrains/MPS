/*
 * Copyright 2003-2026 JetBrains s.r.o.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package jetbrains.mps.ide

import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.fileEditor.FileEditorProvider
import com.intellij.openapi.fileEditor.ex.FileEditorProviderManager
import com.intellij.openapi.startup.StartupManager
import com.intellij.openapi.util.Disposer
import jetbrains.mps.ide.editor.MPSFileNodeEditor
import jetbrains.mps.nodefs.FileSystemRepoBridge
import jetbrains.mps.nodefs.MPSNodeVirtualFile
import jetbrains.mps.nodefs.NodeVirtualFileSystem
import jetbrains.mps.project.modules.SolutionProducer
import jetbrains.mps.smodel.MPSModuleRepository
import jetbrains.mps.smodel.ModelImports
import jetbrains.mps.smodel.action.SNodeFactoryOperations
import jetbrains.mps.smodel.adapter.structure.MetaAdapterFactory
import kotlinx.coroutines.future.asCompletableFuture
import org.jetbrains.mps.openapi.model.EditableSModel
import org.jetbrains.mps.openapi.model.SModelName
import org.jetbrains.mps.openapi.model.SNodeReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.concurrent.CompletableFuture
import java.util.concurrent.ForkJoinPool
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * An editor restored on IDE start for a root of a project module must show that root once the project is up (MPS-40600).
 *
 * On start, the editor manager asks [NodeVirtualFileSystem.findFileByPath] for the files of the restored editors before the
 * project modules are loaded. For a root that does not resolve yet, the file system hands out a placeholder
 * [MPSNodeVirtualFile]; [MPSFileNodeEditor] shows "Loading..." and waits for the placeholder to become ready. Once all
 * startup activities have passed, the project calls [NodeVirtualFileSystem.internalHandleUnresolvedFiles] on a pooled
 * thread (`StandaloneMPSProject.projectOpened`) to adopt the placeholders whose roots now resolve.
 *
 * The tests recreate that state within a running test project: a placeholder is requested for a root of a module that does
 * not exist yet, an editor is opened for it, the module and the root are created, and the unresolved files are handled the
 * way the project does it. The reported conditions are reproduced with the Project View, which creates the file of an
 * expanded model's roots in the project's file container (`SimpleNodeProjectViewNode.getFileStatus`), and with the
 * Structure tool window, which builds its view from a temporary editor that it creates for the file of the selected editor
 * and disposes right away (`StructureViewWrapperImpl.createStructureViewBuilder`, platform 263.8311). The Structure tool
 * window itself cannot run here (the Structure View plugin is not loaded), so its symptom (an empty view) is not checked.
 */
class UnresolvedNodeFileAdoptionTest : ModuleInProjectTest() {

  /** Without either reported condition, the restored editor is initialized. */
  @Test
  fun restoredEditorShowsRootOnceProjectIsUp() {
    val placeholder = restoredPlaceholder()
    try {
      val editor = openRestoredEditor(placeholder.file)
      val root = createRoot(placeholder)
      val failure = handleUnresolvedFilesAsProjectDoes()
      assertShowsRoot(root, editor, failure)
    }
    finally {
      closeAllEditors()
    }
  }

  /** The Project View has created the file of the restored root in the project's file container before the adoption. */
  @Test
  fun restoredEditorShowsRootWhenProjectViewKnowsTheRoot() {
    val placeholder = restoredPlaceholder()
    try {
      val editor = openRestoredEditor(placeholder.file)
      val root = createRoot(placeholder)
      // as SimpleNodeProjectViewNode.getFileStatus() does for the roots of an expanded model
      val projectFile = myProject.modelAccess.computeReadAction {
        NodeVirtualFileSystem.getInstance().getFileFor(myProject.repository, root)
      }
      assertNotNull(projectFile)
      val failure = handleUnresolvedFilesAsProjectDoes()
      assertShowsRoot(root, editor, failure)
    }
    finally {
      closeAllEditors()
    }
  }

  /** The Structure tool window has built its view from a temporary editor for the restored file before the adoption. */
  @Test
  fun restoredEditorShowsRootWhenStructureViewLookedAtTheFile() {
    val placeholder = restoredPlaceholder()
    try {
      val editor = openRestoredEditor(placeholder.file)
      // as StructureViewWrapperImpl.createStructureViewBuilder() does for a provider that is no StructureViewFileEditorProvider
      inEDT {
        val provider = mpsEditorProvider()
        val temporary = provider.createEditor(myProject.project, placeholder.file)
        try {
          temporary.structureViewBuilder
        }
        finally {
          Disposer.dispose(temporary)
        }
      }
      val root = createRoot(placeholder)
      val failure = handleUnresolvedFilesAsProjectDoes()
      assertShowsRoot(root, editor, failure)
    }
    finally {
      closeAllEditors()
    }
  }

  /**
   * The restored file takes the place of the file the Project View got for the root, so that there's one file for the root:
   * the one of the restored editor. The replaced file is retired.
   */
  @Test
  fun restoredFileReplacesFileOfProjectView() {
    val placeholder = restoredPlaceholder()
    try {
      val editor = openRestoredEditor(placeholder.file)
      val root = createRoot(placeholder)
      val projectFile = myProject.modelAccess.computeReadAction {
        NodeVirtualFileSystem.getInstance().getFileFor(myProject.repository, root)
      }
      assertNotSame("Precondition: the Project View gets a file of its own while the restored one waits", placeholder.file, projectFile)
      val failure = handleUnresolvedFilesAsProjectDoes()
      assertShowsRoot(root, editor, failure)
      assertSame(placeholder.file, myProject.modelAccess.computeReadAction { NodeVirtualFileSystem.getInstance().getFileFor(myProject.repository, root) })
      // invalidated with the 'deleted' notification, on EDT
      assertTrue("The file the restored one replaced must become invalid", waitFor(10_000) { !projectFile.isValid })
      assertTrue(placeholder.file.isValid)
    }
    finally {
      closeAllEditors()
    }
  }

  /** The editor manager may look the restored file up by its path again; it must get the same instance once adopted. */
  @Test
  fun pathOfAdoptedFileGivesSameFile() {
    val placeholder = restoredPlaceholder()
    val root = createRoot(placeholder)
    assertSame(
      "Before the project handles unresolved files, the path lookup adopts the waiting file",
      placeholder.file, NodeVirtualFileSystem.getInstance().findFileByPath(placeholder.file.path)
    )
    val failure = handleUnresolvedFilesAsProjectDoes()
    assertNull("internalHandleUnresolvedFiles() failed: $failure", failure)
    assertSame(placeholder.file, NodeVirtualFileSystem.getInstance().findFileByPath(placeholder.file.path))
    assertSame(placeholder.file, myProject.modelAccess.computeReadAction { NodeVirtualFileSystem.getInstance().getFileFor(myProject.repository, root) })
  }

  /** Each editor still waiting for the restored file gets initialized, e.g. one of a split window; a disposed one does not prevent it. */
  @Test
  fun allEditorsOfRestoredFileShowRoot() {
    val placeholder = restoredPlaceholder()
    var second: MPSFileNodeEditor? = null
    try {
      val editor = openRestoredEditor(placeholder.file)
      inEDT {
        second = mpsEditorProvider().createEditor(myProject.project, placeholder.file) as MPSFileNodeEditor
        Disposer.dispose(mpsEditorProvider().createEditor(myProject.project, placeholder.file))
      }
      val root = createRoot(placeholder)
      val failure = handleUnresolvedFilesAsProjectDoes()
      assertShowsRoot(root, editor, failure)
      assertTrue("The second editor of the restored file must show the root", waitFor(10_000) { second!!.nodeEditor?.currentlyEditedNode == root })
    }
    finally {
      second?.let { inEDT { Disposer.dispose(it) } }
      closeAllEditors()
    }
  }

  /**
   * The restored editor gets its node editor once, whoever comes first: the initialization queued to EDT by an adoption on a pooled
   * thread, or a request to initialize it right away (as `MPSEditorOpener.openFile` makes for an editor it gets from the editor manager).
   * The editor created first stays; the queued initialization must not replace (and dispose) it.
   * The opener itself can not be used here: the test editor manager creates a new editor on each open (`TestEditorManagerImpl.openFileImpl3`).
   */
  @Test
  fun restoredEditorIsInitializedOnce() {
    val placeholder = restoredPlaceholder()
    try {
      val editor = openRestoredEditor(placeholder.file)
      val root = createRoot(placeholder)
      var failure: Throwable? = null
      var first: jetbrains.mps.openapi.editor.Editor? = null
      val queuedTasksRan = AtomicBoolean()
      inEDT {
        failure = handleUnresolvedFilesAsProjectDoes()
        assertNull("Precondition: the initialization of the restored editor is queued to EDT", editor.nodeEditor)
        editor.internalInitIfWaiting()
        first = editor.nodeEditor
        // queued after the initialization, through the same model access
        myProject.modelAccess.runReadInEDT { queuedTasksRan.set(true) }
      }
      assertNull("internalHandleUnresolvedFiles() failed: $failure", failure)
      assertNotNull("The restored editor must get its node editor on request once its file got adopted", first)
      assertEquals(root, first!!.currentlyEditedNode)
      assertTrue("The queued initialization did not run", waitFor(10_000) { queuedTasksRan.get() })
      assertSame("The queued initialization must keep the node editor created meanwhile", first, editor.nodeEditor)
      assertShowsRoot(root, editor, failure)
    }
    finally {
      closeAllEditors()
    }
  }

  /** A repository that is not a project's (e.g. of a VCS diff dialog) must not adopt the restored file, even if its nodes resolve there. */
  @Test
  fun otherRepositoryDoesNotAdoptRestoredFile() {
    val placeholder = restoredPlaceholder()
    try {
      val editor = openRestoredEditor(placeholder.file)
      val root = createRoot(placeholder)
      val failure = otherRepositoryFiles().use {
        // registered after the project's, it comes first
        handleUnresolvedFilesAsProjectDoes()
      }
      assertSame(
        "The restored file must belong to the project", placeholder.file,
        myProject.modelAccess.computeReadAction { NodeVirtualFileSystem.getInstance().getFileFor(myProject.repository, root) }
      )
      assertShowsRoot(root, editor, failure)
    }
    finally {
      closeAllEditors()
    }
  }

  /** Neither does a path lookup let such a repository adopt the restored file; it is the project's to adopt. */
  @Test
  fun pathLookupDoesNotAdoptIntoOtherRepository() {
    val placeholder = restoredPlaceholder()
    val root = createRoot(placeholder)
    otherRepositoryFiles().use {
      // registered after the project's, it comes first
      assertSame(placeholder.file, NodeVirtualFileSystem.getInstance().findFileByPath(placeholder.file.path))
    }
    assertSame(
      "The restored file must belong to the project", placeholder.file,
      myProject.modelAccess.computeReadAction { NodeVirtualFileSystem.getInstance().getFileFor(myProject.repository, root) }
    )
  }

  /** Files of a repository that is not a project's but resolves the project's nodes, too: the global one. */
  private fun otherRepositoryFiles() = FileSystemRepoBridge(MPSCoreComponents.getInstance().platform.findComponent(MPSModuleRepository::class.java)!!)

  private class Placeholder(val file: MPSNodeVirtualFile, val moduleName: String, val modelName: String, val rootName: String)

  /** The file the editor manager gets for a restored editor of a root that does not resolve yet. */
  private fun restoredPlaceholder(): Placeholder {
    awaitProjectStartup()
    val moduleName = getNewModuleName()
    val modelName = "$moduleName.restored"
    val rootName = "RestoredRoot"
    val file = NodeVirtualFileSystem.getInstance().findFileByPath("${MPSNodeVirtualFile.LEGACY_NODE_PREFIX}$moduleName/$modelName/$rootName")
    assertTrue("Expected a node file for a root that does not exist yet, got $file", file is MPSNodeVirtualFile)
    file as MPSNodeVirtualFile
    assertNull("Precondition: the placeholder must not resolve to a node yet", file.sNodePointer.modelReference)
    return Placeholder(file, moduleName, modelName, rootName)
  }

  /**
   * The test project, once open, handles unresolved files on its own (`StandaloneMPSProject.projectOpened`), which would report the
   * placeholders of these tests deleted if it ran in between. Let it pass first.
   */
  private fun awaitProjectStartup() {
    StartupManager.getInstance(myProject.project).allActivitiesPassedFuture.asCompletableFuture().get(30, TimeUnit.SECONDS)
    ForkJoinPool.commonPool().awaitQuiescence(10, TimeUnit.SECONDS)
  }

  private fun openRestoredEditor(file: MPSNodeVirtualFile): MPSFileNodeEditor {
    assertTrue("Precondition: the placeholder must be valid, nothing reported it deleted", file.isValid)
    // as MPSEditorOpener does in unit test mode, where the editor manager does not look the provider up by itself
    file.putUserData(FileEditorProvider.KEY, mpsEditorProvider())
    var editor: MPSFileNodeEditor? = null
    inEDT {
      editor = FileEditorManager.getInstance(myProject.project).openFile(file, false, true).filterIsInstance<MPSFileNodeEditor>().singleOrNull()
    }
    assertNotNull("No MPS editor opened for the placeholder $file", editor)
    inEDT {
      assertSame(
        "Precondition: the editor manager keeps the editor it opened for the placeholder", editor,
        FileEditorManager.getInstance(myProject.project).getAllEditors(file).filterIsInstance<MPSFileNodeEditor>().singleOrNull()
      )
    }
    assertNull("Precondition: the editor of the placeholder must wait for the node (\"Loading...\")", editor!!.nodeEditor)
    return editor!!
  }

  /**
   * Creates the module, the model, and the root the placeholder points to, as the project load would make them available.
   * In a write action rather than a command: undo recording of a command creates the root's file in the project's file
   * container (`UndoActionsCollector.addAction`), which a project load does not do.
   */
  private fun createRoot(placeholder: Placeholder): SNodeReference {
    lateinit var root: SNodeReference
    inEDT {
      myProject.modelAccess.runWriteAction {
        val solution = SolutionProducer(myProject).create(placeholder.moduleName, createNewDirInProject())
        val model = solution.modelRoots.single().createModel(SModelName(placeholder.modelName)) as EditableSModel
        ModelImports(model).addUsedLanguage(ENUMERATION_DECLARATION.language)
        val node = SNodeFactoryOperations.createNewRootNode(model, ENUMERATION_DECLARATION, null)
        node.setProperty(NAME_PROPERTY, placeholder.rootName)
        root = node.reference
        assertEquals("Precondition: the placeholder path must name the new root", placeholder.rootName, node.presentation)
      }
    }
    assertTrue(
      "Precondition: creating the root must not create its file in the project's file container, as a project load does not",
      NodeVirtualFileSystem.getInstance().lookupVirtualFile(myProject.repository, root).isEmpty
    )
    return root
  }

  /**
   * As `StandaloneMPSProject.projectOpened()`: on a pooled thread once startup activities have passed, with no error handling.
   * @return what the call threw, if anything
   */
  private fun handleUnresolvedFilesAsProjectDoes(): Throwable? {
    var failure: Throwable? = null
    CompletableFuture.runAsync { NodeVirtualFileSystem.getInstance().internalHandleUnresolvedFiles(myProject.repository) }
      .handle { _, t -> failure = t?.cause ?: t }
      .get(10, TimeUnit.SECONDS)
    return failure
  }

  /**
   * The editor tab of the restored root must end up showing that root: either the restored editor is initialized, or its tab
   * was replaced by an editor that shows the root. No editor may stay at "Loading...".
   */
  private fun assertShowsRoot(root: SNodeReference, restored: MPSFileNodeEditor, failure: Throwable?) {
    val shown = waitFor(10_000) { mpsEditors().any { it.nodeEditor?.currentlyEditedNode == root } }
    val detail = buildString {
      append("restored editor: ").append(if (restored.isDisposed) "disposed" else if (restored.nodeEditor == null) "still \"Loading...\"" else "initialized")
      append(", file ").append(restored.file).append(" valid=").append(restored.file?.isValid)
      append("; open MPS editors: ").append(mpsEditors().map { "${it.name}[${if (it.nodeEditor == null) "Loading..." else "shows ${it.nodeEditor.currentlyEditedNode}"}]" })
      if (failure != null) append("; internalHandleUnresolvedFiles() threw ").append(failure)
    }
    if (!shown) {
      // with the failure of internalHandleUnresolvedFiles() as the cause, so that its stack trace shows where it failed
      throw AssertionError("No editor shows the restored root $root after the project handled unresolved files (MPS-40600): $detail", failure)
    }
    if (mpsEditors().any { it.nodeEditor == null }) {
      throw AssertionError("An editor stays at \"Loading...\" after the project handled unresolved files (MPS-40600): $detail", failure)
    }
  }

  /** `MPSFileNodeEditorProvider`, by its editor type id. */
  private fun mpsEditorProvider(): FileEditorProvider =
    FileEditorProviderManager.getInstance().getProvider("MPSFileEditor") ?: error("MPSFileNodeEditorProvider is not registered")

  private fun mpsEditors(): List<MPSFileNodeEditor> {
    var result = emptyList<MPSFileNodeEditor>()
    inEDT { result = FileEditorManager.getInstance(myProject.project).allEditors.filterIsInstance<MPSFileNodeEditor>().filter { !it.isDisposed } }
    return result
  }

  /**
   * Waits until [condition] holds or [timeoutMs] passes; adoption and notifications reach the editor through tasks the EDT runs meanwhile
   * (the condition itself may check on EDT).
   */
  private fun waitFor(timeoutMs: Long, condition: () -> Boolean): Boolean {
    val deadline = System.currentTimeMillis() + timeoutMs
    while (System.currentTimeMillis() < deadline) {
      if (condition()) {
        return true
      }
      Thread.sleep(50)
    }
    return condition()
  }

  private fun closeAllEditors() {
    inEDT {
      val fileEditorManager = FileEditorManager.getInstance(myProject.project)
      myProject.modelAccess.runWriteAction {
        fileEditorManager.openFiles.forEach { fileEditorManager.closeFile(it) }
      }
    }
  }

  private fun inEDT(r: () -> Unit) {
    ThreadUtils.runInUIThreadAndWait(r)?.let { throw RuntimeException(it) }
  }

  companion object {
    private val ENUMERATION_DECLARATION = MetaAdapterFactory.getConcept(
      0xc72da2b97cce4447uL.toLong(),
      0x8389f407dc1158b7uL.toLong(),
      0x2e770ca32c607c5fL,
      "jetbrains.mps.lang.structure.structure.EnumerationDeclaration",
    )
    private val NAME_PROPERTY = MetaAdapterFactory.getProperty(
      0xceab519525ea4f22uL.toLong(),
      0x9b92103b95ca8c0cuL.toLong(),
      0x110396eaaa4L,
      0x110396ec041L,
      "name",
    )
  }
}
