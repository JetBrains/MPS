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

import com.intellij.ide.DataManager
import com.intellij.ide.impl.HeadlessDataManager
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.DataContext
import com.intellij.openapi.actionSystem.LangDataKeys
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.vfs.VirtualFile
import jetbrains.mps.ide.editor.MPSFileNodeEditor
import jetbrains.mps.nodefs.MPSNodeVirtualFile
import jetbrains.mps.openapi.navigation.EditorNavigator
import jetbrains.mps.project.modules.SolutionProducer
import jetbrains.mps.smodel.ModelImports
import jetbrains.mps.smodel.action.SNodeFactoryOperations
import jetbrains.mps.smodel.adapter.structure.MetaAdapterFactory
import org.jetbrains.mps.openapi.model.EditableSModel
import org.jetbrains.mps.openapi.model.SModelName
import org.jetbrains.mps.openapi.model.SNodeReference
import org.jetbrains.mps.openapi.persistence.PersistenceFacade
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import java.util.concurrent.TimeUnit
import javax.swing.JComponent

/**
 * The Structure tool window must stay bound to the MPS editor it shows the structure of (MPS-40598).
 *
 * When focus is in an editor, the tool window takes its target file from the editor's data context
 * (`StructureViewWrapperImpl.getTargetVirtualFile`: `STRUCTURE_VIEW_TARGET_FILE_KEY`, otherwise a single
 * `VIRTUAL_FILE_ARRAY`) and rebuilds the structure view for the editor that `FileEditorManager.getSelectedEditor(file)`
 * returns. Without an editor the view drops every click. The `NodeEditorComponent` inside an MPS editor publishes a
 * `VIRTUAL_FILE_ARRAY` that can be another file instance than the one the editor was opened for: the shown aspect in a
 * tabbed editor, or, for a node of a module that MPS registers before the project (as the closures language holding
 * `WrappersUtils`), the file of the project's file container rather than of the global one the editor opener uses.
 *
 * The tests check the invariant the tool window relies on: the target file taken from the editor's data context
 * resolves to that editor. The tool window itself cannot run here (the Structure View plugin is not loaded), nor can a
 * tabbed `ConceptDeclaration` editor (its tab descriptors come from the mps-devkit plugin).
 */
class StructureViewTargetFileTest : ModuleInProjectTest() {
  private val myDisposable = Disposer.newDisposable()

  @Before
  fun useProductionDataManager() {
    // in test mode, HeadlessDataManager does not collect data from the Swing component hierarchy
    (DataManager.getInstance() as? HeadlessDataManager)?.let { HeadlessDataManager.fallbackToProductionDataManager(myDisposable) }
  }

  @After
  fun restoreDataManager() {
    Disposer.dispose(myDisposable)
  }

  @Test
  fun structureViewTargetsEditorOfLibraryNode() {
    val fileEditor = open(PersistenceFacade.getInstance().createNodeReference(WRAPPERS_UTILS))
    try {
      inEDT {
        val context = editorComponentContext(fileEditor)
        val innerFiles = CommonDataKeys.VIRTUAL_FILE_ARRAY.getData(context)
        assertNotNull("The MPS editor component publishes no VIRTUAL_FILE_ARRAY", innerFiles)
        assertEquals(1, innerFiles!!.size)
        val inner = innerFiles.single() as MPSNodeVirtualFile
        val opened = fileEditor.file as MPSNodeVirtualFile
        assertEquals(opened.sNodePointer, inner.sNodePointer)
        assertNotSame(
          "Precondition of this test no longer holds: the editor component of a library node publishes the very file" +
            " instance its editor was opened for, so the test cannot tell whether the structure view targets the editor",
          opened, inner
        )

        assertSame(
          "The Structure tool window takes ${structureViewTarget(context)} as the file of the focused editor of" +
            " ${opened.name}, but that file is not open in this editor; the tool window then shows a structure view" +
            " without an editor, which ignores clicks (MPS-40598)",
          fileEditor, FileEditorManager.getInstance(myProject.project).getSelectedEditor(structureViewTarget(context)!!)
        )
      }
    }
    finally {
      closeAllEditors()
    }
  }

  @Test
  fun structureViewTargetsEditorOfProjectNode() {
    lateinit var enumeration: SNodeReference
    invokeInCommand {
      val solutionName = getNewModuleName()
      val solution = SolutionProducer(myProject).create(solutionName, createNewDirInProject())
      val model = solution.modelRoots.single().createModel(SModelName("$solutionName.enums")) as EditableSModel
      ModelImports(model).addUsedLanguage(ENUMERATION_DECLARATION.language)
      enumeration = SNodeFactoryOperations.createNewRootNode(model, ENUMERATION_DECLARATION, null).also {
        it.setProperty(NAME_PROPERTY, "SampleEnumeration")
      }.reference
    }
    val fileEditor = open(enumeration)
    try {
      inEDT {
        val context = editorComponentContext(fileEditor)
        assertSame(fileEditor, FileEditorManager.getInstance(myProject.project).getSelectedEditor(structureViewTarget(context)!!))
        assertSame(fileEditor.file, LangDataKeys.STRUCTURE_VIEW_TARGET_FILE_KEY.getData(context)?.orElse(null))
      }
    }
    finally {
      closeAllEditors()
    }
  }

  /**
   * As `StructureViewWrapperImpl.getTargetVirtualFile` (platform 263.8311) picks the file whose structure to show,
   * without its remote-development branch. Revisit when the platform changes that lookup.
   */
  private fun structureViewTarget(context: DataContext): VirtualFile? {
    LangDataKeys.STRUCTURE_VIEW_TARGET_FILE_KEY.getData(context)?.let { return it.orElse(null) }
    return CommonDataKeys.VIRTUAL_FILE_ARRAY.getData(context)?.singleOrNull()
  }

  /** The data context of the MPS editor component, as when it has focus. */
  private fun editorComponentContext(fileEditor: MPSFileNodeEditor): DataContext {
    val editorComponent = fileEditor.nodeEditor.currentEditorComponent as JComponent
    return DataManager.getInstance().getDataContext(editorComponent)
  }

  /** Opens the node the way the IDE does (no focus, as the editor component's context is taken explicitly). */
  private fun open(node: SNodeReference): MPSFileNodeEditor {
    val editor = EditorNavigator(myProject).navigate(node).toCompletableFuture().get(10, TimeUnit.SECONDS)
    assertNotNull("No editor opened for $node; is the node accessible in this environment?", editor)
    var fileEditor: MPSFileNodeEditor? = null
    inEDT { fileEditor = FileEditorManager.getInstance(myProject.project).selectedEditor as? MPSFileNodeEditor }
    assertNotNull("The selected editor is not an MPS editor", fileEditor)
    return fileEditor!!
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
    /** `jetbrains.mps.baseLanguage.closures.helper.WrappersUtils`, a root of a language that MPS registers before the project. */
    private const val WRAPPERS_UTILS = "r:00000000-0000-4000-0000-011c89590339(jetbrains.mps.baseLanguage.closures.helper)/1207078435086"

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
