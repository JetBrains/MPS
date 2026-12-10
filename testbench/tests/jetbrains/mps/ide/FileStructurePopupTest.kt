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

import com.intellij.ide.structureView.StructureViewBuilder
import com.intellij.ide.structureView.StructureViewModel
import com.intellij.ide.structureView.TreeBasedStructureViewBuilder
import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.DataContext
import com.intellij.openapi.actionSystem.PlatformCoreDataKeys
import com.intellij.openapi.actionSystem.ex.ActionUtil
import com.intellij.openapi.actionSystem.impl.DynamicActionConfigurationCustomizer
import com.intellij.openapi.actionSystem.impl.SimpleDataContext
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.extensions.ExtensionPointName
import com.intellij.openapi.util.Disposer
import com.intellij.openapi.util.registry.Registry
import com.intellij.platform.structureView.impl.actions.ViewStructureAction
import com.intellij.testFramework.ExtensionTestUtil
import com.intellij.testFramework.TestActionEvent
import jetbrains.mps.ide.editor.MPSFileNodeEditor
import jetbrains.mps.ide.editor.NodeStructureViewProvider
import jetbrains.mps.nodefs.MPSNodeVirtualFile
import jetbrains.mps.nodefs.NodeVirtualFileSystem
import jetbrains.mps.project.modules.SolutionProducer
import jetbrains.mps.smodel.ModelImports
import jetbrains.mps.smodel.action.SNodeFactoryOperations
import jetbrains.mps.smodel.adapter.structure.MetaAdapterFactory
import jetbrains.mps.workbench.structureview.FileStructurePopupCustomizer
import jetbrains.mps.workbench.structureview.FileStructurePopupCustomizer.RequireStructureViewBuilderAction
import org.jetbrains.mps.openapi.model.EditableSModel
import org.jetbrains.mps.openapi.model.SModelName
import org.jetbrains.mps.openapi.model.SNode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The platform *File Structure* action (`FileStructurePopup`, Cmd+F12 on macOS) must not be offered for an MPS editor
 * that has no structure to show: the user then gets an empty popup saying "No structure" (MPS-40595, reported for an
 * `EnumerationDeclaration`). MPS wraps the registered platform action with
 * [FileStructurePopupCustomizer.RequireStructureViewBuilderAction], which keeps it enabled only for editors with a
 * structure-view builder.
 *
 * The Structure View plugin that registers the action (and its registry keys) cannot be loaded in this environment:
 * only intellij.platform.structureView.jar of its modules is on the test classpath. Its action class is, so the tests
 * wrap that class directly, with the registry key at the default the plugin declares.
 */
class FileStructurePopupTest : ModuleInProjectTest() {

  @Test
  fun fileStructureIsNotOfferedWithoutStructureForEnumerationDeclaration() {
    val action = RequireStructureViewBuilderAction(ViewStructureAction())
    withEnumerationEditor { fileEditor ->
      val offered = isEnabled(action, editorContext(fileEditor))
      val hasStructure = fileEditor.structureViewBuilder != null

      assertFalse(
        "The File Structure action is offered for an EnumerationDeclaration editor that provides no structure view," +
          " so it opens an empty 'No structure' popup (MPS-40595)",
        offered && !hasStructure
      )
    }
  }

  @Test
  fun fileStructureIsOfferedForEditorWithStructure() {
    val action = RequireStructureViewBuilderAction(ViewStructureAction())
    val disposable = Disposer.newDisposable()
    try {
      ExtensionTestUtil.maskExtensions(
        NodeStructureViewProvider.EP_NODE_STRUCTURE_VIEW_PROVIDER,
        listOf(NodeStructureViewProvider { _, _ -> UNUSED_BUILDER }),
        disposable
      )
      withEnumerationEditor { fileEditor ->
        assertSame(UNUSED_BUILDER, fileEditor.structureViewBuilder)
        assertTrue(
          "The File Structure action must stay available for an editor that provides a structure view",
          isEnabled(action, editorContext(fileEditor))
        )
      }
    }
    finally {
      Disposer.dispose(disposable)
    }
  }

  @Test
  fun fileStructureIsNotOfferedWithoutFileEditor() {
    // the platform action already disables itself without a file editor; an always-enabled delegate shows that the
    // wrapper does not rely on that
    val dataContext = SimpleDataContext.getProjectContext(myProject.project)
    assertFalse(isEnabled(RequireStructureViewBuilderAction(ViewStructureAction()), dataContext))
    assertFalse(isEnabled(RequireStructureViewBuilderAction(AlwaysEnabledAction()), dataContext))
  }

  @Test
  fun wrapperKeepsTemplatePresentationAndModalContext() {
    val delegate = ViewStructureAction()
    delegate.templatePresentation.text = "Sentinel Text"
    delegate.templatePresentation.description = "Sentinel description"
    val wrapper = RequireStructureViewBuilderAction(delegate)

    // the platform action is enabled in modal context; losing that would make Cmd+F12 dead in modal dialogs
    assertTrue(delegate.isEnabledInModalContext)
    assertEquals(delegate.isEnabledInModalContext, wrapper.isEnabledInModalContext)
    assertEquals("Sentinel Text", wrapper.templatePresentation.text)
    assertEquals("Sentinel description", wrapper.templatePresentation.description)
    assertSame(delegate, wrapper.delegate)
  }

  @Test
  fun customizerWrapsAndRestoresRegisteredAction() {
    val actionManager = ActionManager.getInstance()
    val actionId = FileStructurePopupCustomizer.FILE_STRUCTURE_ACTION_ID
    val registered = actionManager.getAction(actionId)
    if (registered != null) {
      // the Structure View plugin is loaded here: the customizer must already have wrapped its action
      assertTrue(
        "'$actionId' is registered but not wrapped: ${registered.javaClass.name}",
        registered is RequireStructureViewBuilderAction
      )
      return
    }
    val customizer = FileStructurePopupCustomizer()

    // without the Structure View plugin there is nothing to wrap
    customizer.registerActions(actionManager)
    assertNull(actionManager.getAction(actionId))

    val original = ViewStructureAction()
    actionManager.registerAction(actionId, original)
    try {
      customizer.registerActions(actionManager)
      val wrapper = actionManager.getAction(actionId)
      assertTrue(wrapper is RequireStructureViewBuilderAction)
      assertSame(original, (wrapper as RequireStructureViewBuilderAction).delegate)

      customizer.registerActions(actionManager)
      assertSame("The action must not be wrapped twice", wrapper, actionManager.getAction(actionId))

      customizer.unregisterActions(actionManager)
      assertSame(original, actionManager.getAction(actionId))
    }
    finally {
      actionManager.unregisterAction(actionId)
    }
  }

  @Test
  fun customizerIsRegistered() {
    val customizers = ExtensionPointName.create<DynamicActionConfigurationCustomizer>(
      "com.intellij.dynamicActionConfigurationCustomizer"
    ).extensionList
    assertTrue(
      "FileStructurePopupCustomizer is not registered (MPSPlugin.xml is generated from MPSPlugin.template.xml)",
      customizers.any { it is FileStructurePopupCustomizer }
    )
  }

  private fun withEnumerationEditor(check: (MPSFileNodeEditor) -> Unit) {
    lateinit var enumeration: SNode
    invokeInCommand {
      val solutionName = getNewModuleName()
      val solution = SolutionProducer(myProject).create(solutionName, createNewDirInProject())
      val model = solution.modelRoots.single().createModel(SModelName("$solutionName.enums")) as EditableSModel
      ModelImports(model).addUsedLanguage(ENUMERATION_DECLARATION.language)
      enumeration = SNodeFactoryOperations.createNewRootNode(model, ENUMERATION_DECLARATION, null).also {
        it.setProperty(NAME_PROPERTY, ENUMERATION_NAME)
      }
    }

    val splitPopupKey = Registry.get(SPLIT_POPUP_REGISTRY_KEY)
    splitPopupKey.setValue(true.toString())
    val fileEditor = openFileEditor(enumeration)
    try {
      check(fileEditor)
    }
    finally {
      disposeFileEditor(fileEditor)
      splitPopupKey.resetToDefault()
    }
  }

  private fun editorContext(fileEditor: MPSFileNodeEditor): DataContext =
    SimpleDataContext.builder()
      .add(CommonDataKeys.PROJECT, myProject.project)
      .add(PlatformCoreDataKeys.FILE_EDITOR, fileEditor)
      .build()

  private fun isEnabled(action: AnAction, dataContext: DataContext): Boolean {
    val event = TestActionEvent.createTestEvent(action, dataContext)
    ActionUtil.updateAction(action, event)
    return event.presentation.isEnabled
  }

  private fun openFileEditor(node: SNode): MPSFileNodeEditor {
    lateinit var file: MPSNodeVirtualFile
    myProject.modelAccess.runReadAction {
      file = NodeVirtualFileSystem.getInstance().getFileFor(myProject.repository, node)
    }
    lateinit var editor: MPSFileNodeEditor
    inEDT { editor = MPSFileNodeEditor(myProject, file) }
    return editor
  }

  private fun disposeFileEditor(editor: MPSFileNodeEditor) {
    inEDT { myProject.modelAccess.runWriteAction { editor.dispose() } }
  }

  private fun inEDT(r: () -> Unit) {
    ThreadUtils.runInUIThreadAndWait(r)?.let { throw RuntimeException(it) }
  }

  private class AlwaysEnabledAction : AnAction() {
    override fun update(e: AnActionEvent) {
      e.presentation.isEnabled = true
    }

    override fun actionPerformed(e: AnActionEvent) = Unit

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT
  }

  companion object {
    /** `FileStructureUtil.SPLIT_POPUP_REGISTRY_KEY`, declared with default `true` in `intellij.platform.structureView.xml`. */
    private const val SPLIT_POPUP_REGISTRY_KEY = "frontend.structure.popup"
    private const val ENUMERATION_NAME = "SampleEnumeration"

    /** Only its presence matters: the action update never builds the structure view. */
    private val UNUSED_BUILDER: StructureViewBuilder = object : TreeBasedStructureViewBuilder() {
      override fun createStructureViewModel(editor: Editor?): StructureViewModel =
        throw UnsupportedOperationException("not used by the action update")
    }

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
