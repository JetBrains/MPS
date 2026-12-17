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
package jetbrains.mps.nodefs;

import com.intellij.openapi.fileEditor.impl.EditorHistoryManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileSystem;
import com.intellij.openapi.vfs.VirtualFileWithoutContent;
import com.intellij.psi.search.ProjectAwareVirtualFile;
import com.intellij.util.LocalTimeCounter;
import jetbrains.mps.extapi.model.TransientSModel;
import jetbrains.mps.extapi.module.TransientSModule;
import jetbrains.mps.ide.project.ProjectHelper;
import jetbrains.mps.logging.Logger;
import jetbrains.mps.project.MPSProject;
import jetbrains.mps.smodel.ModelAccessHelper;
import jetbrains.mps.smodel.SNodePointer;
import jetbrains.mps.smodel.tempmodel.TemporaryModels;
import jetbrains.mps.util.annotation.Hack;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.mps.annotations.Internal;
import org.jetbrains.mps.openapi.model.SModel;
import org.jetbrains.mps.openapi.model.SModelReference;
import org.jetbrains.mps.openapi.model.SNode;
import org.jetbrains.mps.openapi.model.SNodeReference;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;


// FWIW, seems there's no reason to implement IdeDocumentHistoryImpl.OptionallyIncluded, as it seems to affect editor navigation b/w commands
@SuppressWarnings("UnstableApiUsage")
public final class MPSNodeVirtualFile extends VirtualFile implements ProjectAwareVirtualFile, VirtualFileWithoutContent,
                                                                     EditorHistoryManager.OptionallyIncluded {
  private static final byte[] CONTENTS = new byte[0];
  private static final Logger LOG = Logger.getLogger(MPSNodeVirtualFile.class);
  /**
   * Prefix of node file paths persisted by MPS prior to 2026.3, followed by names of module, model and root node.
   * Nowadays, paths are made of persistent references, see {@link NodeFilePaths}.
   */
  public static final String LEGACY_NODE_PREFIX = "node://";

  @NotNull
  private SNodeReference myNode;
  @NotNull
  private RepositoryVirtualFiles myRepoFiles;
  private String myPath;
  private String myName;
  private String myPresentationName;
  // module/model/node, to tell apart files with the same name
  private String myReadablePath;
  private long myModificationStamp = LocalTimeCounter.currentTime();
  private long myTimeStamp = -1;
  private boolean myValid = true;
  // true if this file is for a node from a transient model or module
  private boolean myForTransientNode = true;
  // true for a file obtained by path, which node is not known yet, see #nodeResolved()
  private volatile boolean myAwaitingNode;
  // guarded by this, together with the switch of myRepoFiles from the container of unknown files in adopted()
  private final List<Runnable> myWhenReady = new ArrayList<>();

  MPSNodeVirtualFile(@NotNull SNodeReference nodePointer, @NotNull RepositoryVirtualFiles vfs) {
    myNode = nodePointer;
    myRepoFiles = vfs;
    updateFields();
  }

  /**
   * File for a path with node reference, which node is not known yet (e.g. an editor restored before project modules are loaded). Needs no model access.
   * The file waits for its node, see {@link #isPending()} and {@link #nodeResolved()}.
   *
   * @param name name from the path, to present the file until the node is known
   */
  MPSNodeVirtualFile(@NotNull SNodeReference nodePointer, @Nullable String name, @NotNull RepositoryVirtualFiles vfs) {
    myNode = nodePointer;
    myRepoFiles = vfs;
    myName = myPresentationName = name == null ? String.valueOf(nodePointer.getNodeId()) : name;
    myReadablePath = NodeFilePaths.readablePath(nodePointer, name);
    // we've got the reference from a persisted path, i.e. the file is not transient. If the node never shows up, the file gets reported deleted.
    myForTransientNode = false;
    myAwaitingNode = true;
    myPath = NodeFilePaths.nodePath(nodePointer, vfs.getKey(), name);
  }

  /**
   * Placeholder for a legacy name-based path, see {@link #LEGACY_NODE_PREFIX}
   */
  MPSNodeVirtualFile(@NotNull String path, @NotNull RepositoryVirtualFiles vfs) {
    myNode = new SNodePointer(null);
    myRepoFiles = vfs;
    myPath = path;
    myName = myPresentationName = myRepoFiles.getPathFacility().tail(path);
    myReadablePath = path.substring(LEGACY_NODE_PREFIX.length());
    // despite the fact this isn't a real file, we can't answer isValid() == false as IDEA doesn't re-open editors for such files.
    myValid = true;
    myForTransientNode = true;
  }

  // FIXME: check, perhaps is invoked with proper model access already.
  // for exposed files, this shall happen in exclusive read (so that different threads from readAction do not get different
  // result e.g. for getName().
  /*package*/ void updateFields() {
    // FWIW, updateFields is never invoked for unknown files (created using path:String, as we don't invoke updateFields() on construction
    //       nor these files ever get reported as changed (see NVFS.VFSNotifier)
    myRepoFiles.getRepository().getModelAccess().runReadAction(() -> {
      SNode node = myNode.resolve(myRepoFiles.getRepository());
      if (node == null) {
        if (myAwaitingNode) {
          // keep presentation from the path until the node shows up
          return;
        }
        LOG.warning("Cannot find node for passed SNodeReference: " + myNode);
        myName = myPresentationName = "";
        myReadablePath = NodeFilePaths.readablePath(myNode, null);
        myPath = NodeFilePaths.nodePath(myNode, myRepoFiles.getKey(), null);
        myForTransientNode = true;
      } else {
        applyNode(node);
      }
    });
  }

  // with model read
  private void applyNode(@NotNull SNode node) {
    myName = myPresentationName = String.valueOf(node.getPresentation());
    final SModel model = node.getModel();
    if (model != null && model.getModule() instanceof TransientSModule) {
      // it's common to open same node from different generation steps (transient models)
      // and to tell nodes from different steps we append model's identification
      final String s = model.getName().getStereotype();
      if (!s.isEmpty()) {
        myPresentationName = myName + '@' + s;
      }
    }
    myReadablePath = model == null ? myName : myRepoFiles.getPathFacility().serializeNode(node);
    myPath = NodeFilePaths.nodePath(myNode, myRepoFiles.getKey(), myName);
    myTimeStamp = model == null ? -1 : model.getSource().getTimestamp();
    myForTransientNode = model == null || TemporaryModels.isTemporary(model) || model instanceof TransientSModel || model.getModule() instanceof TransientSModule;
  }

  /**
   * Attempt to find the node of a file {@linkplain #MPSNodeVirtualFile(SNodeReference, String, RepositoryVirtualFiles) waiting} for it. Requires model read.
   *
   * @return {@code null} if the file doesn't wait for its node or the node is not there (yet), otherwise {@linkplain #internalAddReadyCallbackIfPending(Runnable)
   * callbacks} to run after releasing model access and locks
   */
  @Nullable
  /*package*/ List<Runnable> nodeResolved() {
    if (!myAwaitingNode) {
      return null;
    }
    final SNode node = myNode.resolve(myRepoFiles.getRepository());
    if (node == null) {
      return null;
    }
    synchronized (this) {
      applyNode(node);
      myAwaitingNode = false;
      List<Runnable> callbacks = new ArrayList<>(myWhenReady);
      myWhenReady.clear();
      return callbacks;
    }
  }

  /**
   * @return {@code true} if the file waits for its node, see {@link #nodeResolved()}
   */
  /*package*/ boolean isAwaitingNode() {
    return myAwaitingNode;
  }

  /**
   * A file waiting for its node in the container of unknown files moves to the container of the repository it's been asked for, once it's there.
   * Needs no model access, the file keeps waiting for its node.
   */
  /*package*/ void takenOver(@NotNull RepositoryVirtualFiles properOwner) {
    synchronized (this) {
      assert myAwaitingNode;
      myRepoFiles = properOwner;
    }
  }

  /**
   * Registers a callback to run on adoption, in the adopting thread after it releases its model read and file system lock.
   * Lets MPSFileNodeEditor learn the file is ready independent of regular node or VF change notifications, which get tricky
   * for files that change state internally. Several editors may wait for the same file (MPS-40600), e.g. a temporary one
   * of the Structure tool window.
   *
   * @return {@code true} if the file is pending and the callback was registered, {@code false} if the file is already ready
   */
  @Hack
  @Internal
  public boolean internalAddReadyCallbackIfPending(@NotNull Runnable runnable) {
    synchronized (this) {
      if (isPending()) {
        myWhenReady.add(runnable);
        return true;
      }
      return false;
    }
  }

  /**
   * Removes a callback that is still waiting for adoption.
   */
  @Internal
  public void internalRemoveReadyCallback(@NotNull Runnable runnable) {
    synchronized (this) {
      myWhenReady.remove(runnable);
    }
  }

  /**
   * @return {@code true} if this file was created for a path that did not resolve and no repository adopted it yet, or waits for its node
   */
  /*package*/ boolean isPending() {
    return myRepoFiles.forUnknownFiles() || myAwaitingNode;
  }

  /**
   * @return {@linkplain #internalAddReadyCallbackIfPending(Runnable) callbacks} to run after releasing model access and locks
   */
  /*package*/ List<Runnable> adopted(@NotNull SNode node, @NotNull RepositoryVirtualFiles properOwner) {
    assert myRepoFiles != properOwner;
    // evaluate first what may fail, not to leave the file half-adopted
    final SNodeReference nodeRef = node.getReference();
    final String name = String.valueOf(node.getPresentation());
    final long timeStamp = node.getModel().getSource().getTimestamp();
    final String readablePath = properOwner.getPathFacility().serializeNode(node);
    synchronized (this) {
      myRepoFiles.forgetMe(this);
      myRepoFiles = properOwner;
      myNode = nodeRef;
      // here I assume we never adopt a node from transient module, and don't care to update presentation name
      myForTransientNode = false;
      myName = myPresentationName = name;
      myReadablePath = readablePath;
      myPath = NodeFilePaths.nodePath(nodeRef, properOwner.getKey(), name);
      myTimeStamp = timeStamp;
      myValid = true;
      List<Runnable> callbacks = new ArrayList<>(myWhenReady);
      myWhenReady.clear();
      return callbacks;
    }
  }

  @Override
  public boolean isIncludedInEditorHistory(@NotNull Project project) {
    return true;
  }

  @Override
  public boolean isPersistedInEditorHistory() {
    return !myForTransientNode;
  }

  @Nullable
  public SNode getNode() {
    return myNode.resolve(myRepoFiles.getRepository());
  }

  @NotNull
  public SNodeReference getSNodePointer() {
    return myNode;
  }

  @NotNull
  @Override
  public String getPath() {
    return myPath;
  }

  /**
   * Human-readable {@code module/model/node} path, to tell apart files with the same name. Unlike {@link #getPath()}, not an identity of the file.
   * Doesn't require model access.
   */
  @NotNull
  public String getReadablePath() {
    return myReadablePath;
  }

  @Override
  @NotNull
  public VirtualFileSystem getFileSystem() {
    return myRepoFiles.getFileSystem();
  }

  /**
   * Pre-evaluated name of the file. This method doesn't require model access.
   */
  @Override
  @NotNull
  @NonNls
  public String getName() {
    return myName;
  }

  /**
   * Pre-evaluated user-presentable name of the file, may include extra information to distinguish nodes with the same {@linkplain #getName() name}.
   * This method doesn't require model access.
   */
  @NotNull
  @Override
  public String getPresentableName() {
    return myPresentationName;
  }

  @Override
  public boolean isDirectory() {
    return false;
  }

  @Override
  public long getLength() {
    return 0;
  }

  @NotNull
  @Override
  public InputStream getInputStream() {
    throw new UnsupportedOperationException();
  }

  @Override
  @NotNull
  public OutputStream getOutputStream(Object requestor, long newModificationStamp, long newTimeStamp) {
    throw new UnsupportedOperationException();
  }

  @Override
  public byte @NotNull [] contentsToByteArray() {
    return CONTENTS;
  }

  @Override
  public @NotNull Charset getCharset() {
    return StandardCharsets.US_ASCII;
  }

  @Override
  @Nullable
  public VirtualFile getParent() {
    // Returning the parent of this node's model virtual file
    // i.e. a real directory wherein the model file lives
    // Needed for idea scope to work (see PsiSearchScopeUtil.isInScope)
    // but why it's not MPSModelVirtualFile that serves as parent for node VF?
    if (!myValid || myNode.getModelReference() == null) {
      return null;
    }
    return new ModelAccessHelper(myRepoFiles.getRepository()).runReadAction(() -> {
      if (!myValid) {
        // wow! this double check is needed even with the fact, that read action is run in the same thread
        // i.e. getParent() and this runnable are in the same thread
        // But! idea waits for the current write action to complete before proceeding to the read action
        // (see ApplicationalImpl.startRead())
        // And it happens so that invalidate() which sets myNode to null reproducibly happens exactly
        // in the write action we're waiting for, hence NPE
        return null;
      }
      org.jetbrains.mps.openapi.model.SModelReference modelRef = myNode.getModelReference();
      if (modelRef.resolve(myRepoFiles.getRepository()) == null) {
        return null;
      }
      MPSModelVirtualFile modelVFile = myRepoFiles.getFileFor(modelRef);
      if (modelVFile != null) {
        return modelVFile.getParent();
      }
      return null;
    });
  }

  @Override
  public VirtualFile[] getChildren() {
    return null;
  }

  @Override
  public void refresh(boolean asynchronous, boolean recursive, Runnable postRunnable) {
    if (postRunnable != null) {
      postRunnable.run();
    }
  }

  @Override
  public boolean isWritable() {
    return true;
  }

  @Override
  public boolean isValid() {
    return myValid;
  }

  /*package*/ void invalidate() {
    if (!myValid) {
      // With proper fix of https://youtrack.jetbrains.com/issue/MPS-24244 (shared VFS notifier instance), shall not happen,
      // nevertheless, doesn't hurt to be alert.
      if (LOG.isTraceLevel()) {
        LOG.trace("Attempt to invalidate already disposed file", new Throwable());
      }
      return;
    }
    myRepoFiles.forgetVirtualFile(myNode, this);
    myValid = false;
  }

  public void revalidate() {
    assert !myValid;
    myRepoFiles.remindVirtualFile(myNode, this);
    myValid = true;
  }

  // XXX what's the contract of the method???
  public boolean hasValidMPSNode() {
    return isValid() && myRepoFiles.hasVirtualFileFor(myNode);
  }

  @Override
  public long getTimeStamp() {
    return myTimeStamp;
  }

  public void setTimeStamp(long newTimeStamp) {
    myTimeStamp = newTimeStamp;
  }

  @Override
  public long getModificationStamp() {
    return myModificationStamp;
  }

  public void setModificationStamp(long newValue) {
    myModificationStamp = newValue;
  }

  @Override
  public boolean isInProject(@NotNull Project project) {
    final MPSProject mpsProject = ProjectHelper.fromIdeaProject(project);
    SModelReference modelReference = myNode.getModelReference(); // could be null for a provisional file we didn't resolve yet
    if (modelReference != null && mpsProject != null && mpsProject.getRepository() != null) {
      final boolean[] result = new boolean[]{false};
      mpsProject.getRepository().getModelAccess().runReadAction(() -> {
        final SModel model = modelReference.resolve(mpsProject.getRepository());
        result[0] = model != null && !model.isReadOnly();
      });
      return result[0];
    }
    return false;
  }
}
