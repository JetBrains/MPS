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

import com.intellij.ide.structureView.StructureViewModel
import com.intellij.ide.structureView.StructureViewTreeElement
import com.intellij.ide.structureView.TreeBasedStructureViewBuilder
import com.intellij.ide.util.treeView.AbstractTreeNode
import com.intellij.ide.util.treeView.smartTree.SmartTreeStructure
import com.intellij.openapi.util.Disposer
import com.intellij.testFramework.ExtensionTestUtil
import jetbrains.mps.ide.editor.MPSFileNodeEditor
import jetbrains.mps.ide.editor.NodeStructureViewProvider
import jetbrains.mps.java.platform.actions.MemberContainerStructureViewProvider
import jetbrains.mps.nodefs.MPSNodeVirtualFile
import jetbrains.mps.nodefs.NodeVirtualFileSystem
import jetbrains.mps.project.modules.SolutionProducer
import jetbrains.mps.smodel.ModelImports
import jetbrains.mps.smodel.action.SNodeFactoryOperations
import jetbrains.mps.smodel.adapter.structure.MetaAdapterFactory
import org.jetbrains.mps.openapi.model.EditableSModel
import org.jetbrains.mps.openapi.model.SModelName
import org.jetbrains.mps.openapi.model.SNode
import org.jetbrains.mps.openapi.model.SNodeReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The Structure tool window must show each member of a BaseLanguage `Annotation` once (MPS-40602: with an `Annotation`
 * open in the editor, every member was listed twice).
 *
 * The tool window asks the selected file editor for its structure-view builder ([MPSFileNodeEditor.getStructureViewBuilder],
 * which consults the [NodeStructureViewProvider] extensions) and shows the tree of the builder's model through a
 * [SmartTreeStructure]. The provider for Java-like nodes, [MemberContainerStructureViewProvider], is registered by the
 * mps-java plugin, which this environment does not load, so the test registers it alone for its duration (the generic
 * `NodeStructureViewProviderImpl` of the IDE returns no builder for an `Annotation`, which has no applicable tab descriptors). The
 * tool window itself cannot run here (the Structure View plugin is not loaded); the test walks the tree structure the tool
 * window is built on.
 *
 * The sample mirrors the annotation of the report (`AdapterClass` of `closures.runtime`): its method lives in the `method`
 * role of the annotation.
 */
class AnnotationStructureViewTest : ModuleInProjectTest() {

  @Test
  fun structureViewShowsEachAnnotationMemberOnce() {
    lateinit var annotation: SNode
    lateinit var method: SNode
    invokeInCommand {
      val solutionName = getNewModuleName()
      val solution = SolutionProducer(myProject).create(solutionName, createNewDirInProject())
      val model = solution.modelRoots.single().createModel(SModelName("$solutionName.annotations")) as EditableSModel
      ModelImports(model).addUsedLanguage(ANNOTATION.language)
      annotation = SNodeFactoryOperations.createNewRootNode(model, ANNOTATION, null)
      annotation.setProperty(NAME_PROPERTY, ANNOTATION_NAME)
      method = SNodeFactoryOperations.addNewChild(annotation, CLASSIFIER_METHOD, ANNOTATION_METHOD_DECLARATION)
      method.setProperty(NAME_PROPERTY, METHOD_NAME)
      SNodeFactoryOperations.setNewChild(method, BASE_METHOD_RETURN_TYPE, STRING_TYPE)
    }
    val methodReference = myProject.modelAccess.computeReadAction { method.reference }

    val disposable = Disposer.newDisposable()
    try {
      ExtensionTestUtil.maskExtensions(
        NodeStructureViewProvider.EP_NODE_STRUCTURE_VIEW_PROVIDER,
        listOf(MemberContainerStructureViewProvider()),
        disposable
      )
      val fileEditor = openFileEditor(annotation)
      try {
        val builder = fileEditor.structureViewBuilder
        assertNotNull("The editor of an Annotation provides no structure view", builder)
        assertTrue(builder is TreeBasedStructureViewBuilder)
        val structureViewModel = (builder as TreeBasedStructureViewBuilder).createStructureViewModel(null)
        try {
          val shown = shownTree(structureViewModel)
          assertEquals("The Structure tool window shows one element for the Annotation", 1, shown.size)
          val members = shown.single().children
          assertEquals(
            "The Structure tool window lists the members of the Annotation $ANNOTATION_NAME as " +
              members.map { it.text } + " (MPS-40602)",
            listOf(methodReference),
            members.map { it.node }
          )
        }
        finally {
          structureViewModel.dispose()
        }
      }
      finally {
        disposeFileEditor(fileEditor)
      }
    }
    finally {
      Disposer.dispose(disposable)
    }
  }

  private class Shown(val node: SNodeReference?, val text: String?, val children: List<Shown>)

  /** The elements below the hidden root of the tool window, as its [SmartTreeStructure] hands them out. */
  private fun shownTree(model: StructureViewModel): List<Shown> = myProject.modelAccess.computeReadAction {
    val structure = SmartTreeStructure(myProject.project, model)
    fun shown(element: Any): Shown {
      val treeElement = (element as AbstractTreeNode<*>).value as StructureViewTreeElement
      return Shown(
        treeElement.value as? SNodeReference,
        treeElement.presentation.presentableText,
        structure.getChildElements(element).map(::shown)
      )
    }
    structure.getChildElements(structure.rootElement).map(::shown)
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

  companion object {
    private const val ANNOTATION_NAME = "SampleAnnotation"
    private const val METHOD_NAME = "value"

    private const val BASE_LANGUAGE_HIGH = 0xf3061a5392264cc5uL
    private const val BASE_LANGUAGE_LOW = 0xa443f952ceaf5816uL

    private val ANNOTATION = MetaAdapterFactory.getConcept(
      BASE_LANGUAGE_HIGH.toLong(), BASE_LANGUAGE_LOW.toLong(), 0x114a69dc80cL,
      "jetbrains.mps.baseLanguage.structure.Annotation",
    )
    private val ANNOTATION_METHOD_DECLARATION = MetaAdapterFactory.getConcept(
      BASE_LANGUAGE_HIGH.toLong(), BASE_LANGUAGE_LOW.toLong(), 0x114a6a17a27L,
      "jetbrains.mps.baseLanguage.structure.AnnotationMethodDeclaration",
    )
    private val STRING_TYPE = MetaAdapterFactory.getConcept(
      BASE_LANGUAGE_HIGH.toLong(), BASE_LANGUAGE_LOW.toLong(), 0x11d47da71ecL,
      "jetbrains.mps.baseLanguage.structure.StringType",
    )
    /** `Classifier.method`, the role the reported annotation keeps its method in. */
    private val CLASSIFIER_METHOD = MetaAdapterFactory.getContainmentLink(
      BASE_LANGUAGE_HIGH.toLong(), BASE_LANGUAGE_LOW.toLong(), 0x101d9d3ca30L, 0x101f2cc410bL, "method",
    )
    private val BASE_METHOD_RETURN_TYPE = MetaAdapterFactory.getContainmentLink(
      BASE_LANGUAGE_HIGH.toLong(), BASE_LANGUAGE_LOW.toLong(), 0xf8cc56b1fcL, 0xf8cc56b1fdL, "returnType",
    )
    private val NAME_PROPERTY = MetaAdapterFactory.getProperty(
      0xceab519525ea4f22uL.toLong(), 0x9b92103b95ca8c0cuL.toLong(), 0x110396eaaa4L, 0x110396ec041L, "name",
    )
  }
}
