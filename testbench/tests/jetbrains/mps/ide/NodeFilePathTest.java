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
package jetbrains.mps.ide;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.startup.StartupManager;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileManager;
import jetbrains.mps.nodefs.MPSNodeVirtualFile;
import jetbrains.mps.nodefs.NodeVirtualFileSystem;
import jetbrains.mps.project.MPSProject;
import jetbrains.mps.project.modules.SolutionProducer;
import jetbrains.mps.smodel.MPSModuleRepository;
import jetbrains.mps.smodel.ModelImports;
import jetbrains.mps.smodel.SNodePointer;
import jetbrains.mps.smodel.adapter.structure.MetaAdapterFactory;
import jetbrains.mps.tool.environment.Environment;
import kotlinx.coroutines.future.FutureKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.mps.openapi.language.SConcept;
import org.jetbrains.mps.openapi.language.SProperty;
import org.jetbrains.mps.openapi.model.EditableSModel;
import org.jetbrains.mps.openapi.model.SModel;
import org.jetbrains.mps.openapi.model.SModelName;
import org.jetbrains.mps.openapi.model.SNode;
import org.jetbrains.mps.openapi.model.SNodeReference;
import org.jetbrains.mps.openapi.module.SRepository;
import org.jetbrains.mps.openapi.persistence.PersistenceFacade;
import org.junit.Assert;
import org.junit.Test;

import java.io.File;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * MPS-40430: paths of node files are made of persistent references and the key of the repository the file comes from,
 * {@code node-ptr/<node reference>?project=<key>#<name>}. The platform gets the file for a path it has persisted (restored editors,
 * editor history) right away, even if the node is not known yet, and the file stays the same instance once the node is there.
 */
public class NodeFilePathTest extends ModuleInProjectTest {
  private static final SConcept ENUMERATION_DECLARATION =
      MetaAdapterFactory.getConcept(0xc72da2b97cce4447L, 0x8389f407dc1158b7L, 0x2e770ca32c607c5fL, "jetbrains.mps.lang.structure.structure.EnumerationDeclaration");
  private static final SProperty NAME_PROPERTY =
      MetaAdapterFactory.getProperty(0xceab519525ea4f22L, 0x9b92103b95ca8c0cL, 0x110396eaaa4L, 0x110396ec041L, "name");

  private Environment myEnvironment;

  @Override
  public void setEnvironment(@NotNull Environment env) {
    super.setEnvironment(env);
    myEnvironment = env;
  }

  @Test
  public void pathOfProjectFileLeadsToTheSameFile() {
    awaitProjectStartup();
    final SModel model = createModel();
    final SNodeReference root = addRoot(model, "a b#c?d%e", null);
    final MPSNodeVirtualFile file = read(() -> NodeVirtualFileSystem.getInstance().getFileFor(myProject.getRepository(), root));

    final String path = file.getPath();
    Assert.assertTrue(path, path.startsWith("node-ptr/"));
    Assert.assertTrue("file of a project node carries the project key: " + path, path.contains("?project="));
    Assert.assertEquals("special characters of the name are encoded, only the fragment separator is left: " + path, path.indexOf('#'), path.lastIndexOf('#'));
    Assert.assertEquals(path.indexOf('?'), path.lastIndexOf('?'));
    Assert.assertTrue(path, path.endsWith("#a%20b%23c%3Fd%25e"));

    Assert.assertSame(file, NodeVirtualFileSystem.getInstance().findFileByPath(path));
    Assert.assertSame(file, VirtualFileManager.getInstance().findFileByUrl(file.getUrl()));
    Assert.assertSame("the name is not part of the identity", file,
                      NodeVirtualFileSystem.getInstance().findFileByPath(path.substring(0, path.indexOf('#')) + "#Renamed"));
    Assert.assertSame(file, NodeVirtualFileSystem.getInstance().findFileByPath(path.substring(0, path.indexOf('#'))));
    Assert.assertFalse(file.getPresentableUrl(), file.getPresentableUrl().contains("node-ptr"));
    Assert.assertTrue(file.getReadablePath(), file.getReadablePath().endsWith("/a b#c?d%e"));
  }

  @Test
  public void fileForNodeNotThereYetWaitsForIt() {
    final SModel model = createModel();
    final SNodeReference ref = new SNodePointer(read(model::getReference), jetbrains.mps.smodel.SModel.generateUniqueId());
    final String path = "node-ptr/" + PersistenceFacade.getInstance().asString(ref) + "#Later";

    final VirtualFile found = NodeVirtualFileSystem.getInstance().findFileByPath(path);
    Assert.assertTrue("expected a node file for a node that is not there yet, got " + found, found instanceof MPSNodeVirtualFile);
    final MPSNodeVirtualFile file = (MPSNodeVirtualFile) found;
    Assert.assertTrue("the platform drops editors of invalid files", file.isValid());
    Assert.assertNull(read(file::getNode));
    Assert.assertEquals("Later", file.getName());
    Assert.assertSame(file, NodeVirtualFileSystem.getInstance().findFileByPath(path));
    final AtomicInteger ready = new AtomicInteger();
    Assert.assertTrue("the file waits for its node", file.internalAddReadyCallbackIfPending(ready::incrementAndGet));

    addRoot(model, "Later", ref.getNodeId());
    NodeVirtualFileSystem.getInstance().internalHandleUnresolvedFiles(myProject.getRepository());

    Assert.assertEquals(1, ready.get());
    Assert.assertNotNull(read(file::getNode));
    Assert.assertTrue(file.isPersistedInEditorHistory());
    Assert.assertSame("MPSEditorOpener gets files of the repository of the node's model", file,
                      read(() -> NodeVirtualFileSystem.getInstance().getFileFor(globalRepository(), ref)));
  }

  @Test
  public void projectPathOfMissingNodeAfterStartupIsNoFile() {
    awaitProjectStartup();
    final SModel model = createModel();
    final SNodeReference existing = addRoot(model, "Existing", null);
    final String existingPath = read(() -> NodeVirtualFileSystem.getInstance().getFileFor(myProject.getRepository(), existing)).getPath();
    final SNodeReference missing = new SNodePointer(read(model::getReference), jetbrains.mps.smodel.SModel.generateUniqueId());
    final String path = existingPath.replace(PersistenceFacade.getInstance().asString(existing), PersistenceFacade.getInstance().asString(missing));
    Assert.assertNotEquals("Precondition: path of the missing node", existingPath, path);
    Assert.assertNull(NodeVirtualFileSystem.getInstance().findFileByPath(path));
  }

  @Test
  public void unknownIsolatedKeyIsNoFile() {
    final SModel model = createModel();
    final SNodeReference ref = new SNodePointer(read(model::getReference), jetbrains.mps.smodel.SModel.generateUniqueId());
    Assert.assertNull(NodeVirtualFileSystem.getInstance().findFileByPath("node-ptr/" + PersistenceFacade.getInstance().asString(ref) + "?project=isolated:999999"));
  }

  @Test
  public void malformedPathIsNoFile() {
    Assert.assertNull(NodeVirtualFileSystem.getInstance().findFileByPath("node-ptr/%zz"));
    Assert.assertNull(NodeVirtualFileSystem.getInstance().findFileByPath("node-ptr/"));
    Assert.assertNull(NodeVirtualFileSystem.getInstance().findFileByPath("unknown-ptr/r:00000000-0000-0000-0000-000000000000(x)/1"));
  }

  /**
   * As on restart: the platform asks for the file of an editor of a project that is not open yet. Once the project is there, the file becomes
   * the project's file for the node, before anything else (e.g. the Project View) could get another file for it.
   */
  @Test
  public void fileOfProjectNotOpenYetBecomesItsFile() {
    awaitProjectStartup();
    final SModel model = createModel();
    final SNodeReference root = addRoot(model, "Restored", null);
    final String path = read(() -> NodeVirtualFileSystem.getInstance().getFileFor(myProject.getRepository(), root)).getPath();
    inWrite(() -> ((EditableSModel) model).save());
    saveProjectInTest();
    final File projectFile = myProject.getProjectFile();
    myEnvironment.closeProject(myProject);
    myEnvironment.flushAllEvents();

    final VirtualFile found = NodeVirtualFileSystem.getInstance().findFileByPath(path);
    Assert.assertTrue("expected a node file for the editor of a closed project, got " + found, found instanceof MPSNodeVirtualFile);
    final MPSNodeVirtualFile file = (MPSNodeVirtualFile) found;
    Assert.assertTrue(file.isValid());
    final AtomicInteger ready = new AtomicInteger();
    Assert.assertTrue(file.internalAddReadyCallbackIfPending(ready::incrementAndGet));

    myProject = (MPSProject) myEnvironment.openProject(projectFile);
    Assert.assertSame("the project's file for the node is the one the platform got", file,
                      read(() -> NodeVirtualFileSystem.getInstance().getFileFor(myProject.getRepository(), root)));
    awaitProjectStartup();
    Assert.assertTrue("the file gets its node once the project startup is over", waitFor(() -> ready.get() == 1));
    Assert.assertNotNull(read(file::getNode));
    Assert.assertSame(file, NodeVirtualFileSystem.getInstance().findFileByPath(path));
  }

  /**
   * The platform asks for files under its own locks; a lookup for a project that is not open shall not wait for model access.
   */
  @Test
  public void lookupForProjectNotOpenDoesNotWaitForModelLock() throws Exception {
    final SModel model = createModel();
    final SNodeReference ref = new SNodePointer(read(model::getReference), jetbrains.mps.smodel.SModel.generateUniqueId());
    final String path = "node-ptr/" + PersistenceFacade.getInstance().asString(ref) + "?project=not-open-" + System.nanoTime();
    final CountDownLatch inWrite = new CountDownLatch(1);
    final CountDownLatch release = new CountDownLatch(1);
    ApplicationManager.getApplication().invokeLater(() -> myProject.getModelAccess().runWriteAction(() -> {
      inWrite.countDown();
      try {
        release.await(20, TimeUnit.SECONDS);
      } catch (InterruptedException ignored) {
      }
    }));
    try {
      Assert.assertTrue(inWrite.await(20, TimeUnit.SECONDS));
      Future<VirtualFile> lookup = ApplicationManager.getApplication().executeOnPooledThread(() -> NodeVirtualFileSystem.getInstance().findFileByPath(path));
      Assert.assertTrue(lookup.get(5, TimeUnit.SECONDS) instanceof MPSNodeVirtualFile);
    } finally {
      release.countDown();
    }
  }

  private SModel createModel() {
    final String moduleName = getNewModuleName();
    final SModel[] rv = new SModel[1];
    inWrite(() -> {
      SModel model = new SolutionProducer(myProject).create(moduleName, createNewDirInProject()).getModelRoots().iterator().next()
                                                    .createModel(new SModelName(moduleName + ".nodefs"));
      new ModelImports(model).addUsedLanguage(ENUMERATION_DECLARATION.getLanguage());
      rv[0] = model;
    });
    return rv[0];
  }

  private SNodeReference addRoot(SModel model, String name, org.jetbrains.mps.openapi.model.SNodeId id) {
    final SNodeReference[] rv = new SNodeReference[1];
    inWrite(() -> {
      SNode root = model.createNode(ENUMERATION_DECLARATION, id);
      root.setProperty(NAME_PROPERTY, name);
      model.addRootNode(root);
      rv[0] = root.getReference();
    });
    return rv[0];
  }

  private void inWrite(Runnable r) {
    ApplicationManager.getApplication().invokeAndWait(() -> myProject.getModelAccess().runWriteAction(r));
  }

  private <T> T read(Supplier<T> s) {
    final Object[] rv = new Object[1];
    myProject.getModelAccess().runReadAction(() -> rv[0] = s.get());
    //noinspection unchecked
    return (T) rv[0];
  }

  private SRepository globalRepository() {
    return myEnvironment.getPlatform().findComponent(MPSModuleRepository.class);
  }

  /**
   * The project handles files obtained by path once its startup activities have passed (StandaloneMPSProject.projectOpened)
   */
  private void awaitProjectStartup() {
    try {
      FutureKt.asCompletableFuture(StartupManager.getInstance(myProject.getProject()).getAllActivitiesPassedFuture()).get(30, TimeUnit.SECONDS);
    } catch (Exception e) {
      throw new AssertionError(e);
    }
    ForkJoinPool.commonPool().awaitQuiescence(10, TimeUnit.SECONDS);
    myEnvironment.flushAllEvents();
  }

  private static boolean waitFor(BooleanSupplier condition) {
    final long deadline = System.currentTimeMillis() + 10_000;
    while (System.currentTimeMillis() < deadline) {
      if (condition.getAsBoolean()) {
        return true;
      }
      try {
        Thread.sleep(50);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        return false;
      }
    }
    return condition.getAsBoolean();
  }
}
