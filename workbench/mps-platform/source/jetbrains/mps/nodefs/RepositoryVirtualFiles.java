/*
 * Copyright 2003-2022 JetBrains s.r.o.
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

import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import jetbrains.mps.ide.vfs.FileSystemBridge;
import jetbrains.mps.logging.Logger;
import jetbrains.mps.project.MPSProject;
import jetbrains.mps.vfs.IFile;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.mps.openapi.model.SModel;
import org.jetbrains.mps.openapi.model.SModelReference;
import org.jetbrains.mps.openapi.model.SNode;
import org.jetbrains.mps.openapi.model.SNodeReference;
import org.jetbrains.mps.openapi.module.SRepository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicMarkableReference;

/**
 * Manages {@linkplain com.intellij.openapi.vfs.VirtualFile virtual files} for nodes of given repository
 *
 * @author Artem Tikhomirov
 * @since 3.4
 */
final class RepositoryVirtualFiles {
  private static final Logger LOG = Logger.getLogger(RepositoryVirtualFiles.class);
  private final NodeVirtualFileSystem myFileSystem;
  private final SRepository myRepository;
  private final Map<SNodeReference, MPSNodeVirtualFile> myVirtualFiles = new ConcurrentHashMap<>();
  private final Map<SModelReference, MPSModelVirtualFile> myModelVirtualFiles = new ConcurrentHashMap<>();
  private final NiceReferenceSerializer myPathFacility;
  private final FileSystemBridge myFileBridge;
  private final boolean myForUnknownFiles;
  private final boolean myForProject;
  // key of the repository in file paths, null for the global one, see NodeFilePaths
  @Nullable
  private final String myKey;
  // project's startup is over, its modules are in the repository. A path with a node not found here is not a file any longer.
  private volatile boolean myStartupPassed;
  private static final AtomicInteger ourIsolatedCounter = new AtomicInteger();

  /**
   * Container for the global repository
   */
  /*package*/ RepositoryVirtualFiles(@NotNull NodeVirtualFileSystem mpsFileSystem, @NotNull SRepository repository) {
    this(mpsFileSystem, repository, false, null);
  }

  /*package*/ RepositoryVirtualFiles(@NotNull NodeVirtualFileSystem mpsFileSystem, @NotNull SRepository repository, boolean forUnknownFiles, @Nullable String key) {
    myFileSystem = mpsFileSystem;
    myRepository = repository;
    myPathFacility = new NiceReferenceSerializer(repository);
    myFileBridge = new LocalFSOnly();
    myForUnknownFiles = forUnknownFiles;
    myForProject = false;
    myKey = key;
  }

  /*package*/ RepositoryVirtualFiles(@NotNull NodeVirtualFileSystem mpsFileSystem, @NotNull MPSProject mpsProject) {
    myFileSystem = mpsFileSystem;
    myRepository = mpsProject.getRepository();
    myPathFacility = new NiceReferenceSerializer(myRepository);
    myFileBridge = mpsProject.getFileSystem();
    myForUnknownFiles = false;
    myForProject = true;
    myKey = mpsProject.getProject().getLocationHash();
  }

  /**
   * Container for a repository with own nodes (e.g. VCS diff), its files are never found by a persisted path
   */
  /*package*/ static RepositoryVirtualFiles isolated(@NotNull NodeVirtualFileSystem mpsFileSystem, @NotNull SRepository repository) {
    return new RepositoryVirtualFiles(mpsFileSystem, repository, false, NodeFilePaths.isolatedKey(ourIsolatedCounter.incrementAndGet()));
  }

  /**
   * make this virtual file provider known in the {@linkplain NodeVirtualFileSystem file system}
   */
  public void register() {
    myFileSystem.register(this);
  }

  /**
   * Tell {@linkplain NodeVirtualFileSystem node file system} not to use files of this repository
   */
  public void unregister() {
    myFileSystem.unregister(this);
  }

  public void clear() {
    myVirtualFiles.clear();
    myModelVirtualFiles.clear();
    myAwaitingByKey.clear();
  }

  @NotNull
  /*package*/ SRepository getRepository() {
    return myRepository;
  }

  @NotNull
  /*package*/ NodeVirtualFileSystem getFileSystem() {
    return myFileSystem;
  }

  /*package*/ NiceReferenceSerializer getPathFacility() {
    return myPathFacility;
  }

  /*package*/ boolean forUnknownFiles() {
    return myForUnknownFiles;
  }

  /**
   * @return {@code true} for the files of a project's repository; only these adopt files of editors restored before the project was up
   */
  /*package*/ boolean forProject() {
    return myForProject;
  }

  /**
   * @return key of the repository in paths of its files, {@code null} for the global repository
   */
  @Nullable
  /*package*/ String getKey() {
    return myKey;
  }

  /*package*/ boolean isStartupPassed() {
    return myStartupPassed;
  }

  /*package*/ void setStartupPassed() {
    myStartupPassed = true;
  }

  public Optional<MPSNodeVirtualFile> lookupFileFor(@NotNull final SNodeReference nodePointer) {
    return Optional.ofNullable(getVirtualFile(nodePointer));
  }

  public MPSNodeVirtualFile getFileFor(@NotNull final SNodeReference nodePointer) {
    MPSNodeVirtualFile existing = getVirtualFile(nodePointer);
    if (existing != null) {
      return existing;
    }
    // Not computeIfAbsent(): the constructor takes model read, which shall not happen inside the map's lock.
    // Another thread may map a file meanwhile (e.g. an adoption, see #findFileByPath(String, VirtualFile, Adoption)), and the file in the map wins.
    MPSNodeVirtualFile vf = new MPSNodeVirtualFile(nodePointer, this);
    MPSNodeVirtualFile mapped = myVirtualFiles.putIfAbsent(nodePointer, vf);
    return mapped != null ? mapped : vf;
  }

  public MPSModelVirtualFile getFileFor(@NotNull final SModelReference modelReference) {
    MPSModelVirtualFile existing = myModelVirtualFiles.get(modelReference);
    if (existing != null) {
      return existing;
    }
    // see getFileFor(SNodeReference) for why not computeIfAbsent()
    final MPSModelVirtualFile vf = new MPSModelVirtualFile(modelReference, this);
    MPSModelVirtualFile mapped = myModelVirtualFiles.putIfAbsent(modelReference, vf);
    return mapped != null ? mapped : vf;
  }

  /**
   * @return file for the node that is not found in the repository (yet), it {@linkplain MPSNodeVirtualFile#isAwaitingNode() waits} for the node.
   * Existing file of the node, if any. Needs no model access.
   */
  @NotNull
  /*package*/ MPSNodeVirtualFile getOrCreateAwaiting(@NotNull SNodeReference nodePointer, @Nullable String name) {
    // the constructor needs no model access, fine to run inside the map's lock
    return myVirtualFiles.computeIfAbsent(nodePointer, ref -> new MPSNodeVirtualFile(ref, name, this));
  }

  /**
   * Files {@linkplain #getOrCreateAwaiting(SNodeReference, String) created} in the container of unknown files for paths with the given key,
   * for a repository with this key to {@linkplain #takeOver(Collection) take over}. They leave this container.
   */
  @NotNull
  /*package*/ List<MPSNodeVirtualFile> releaseAwaiting(@NotNull String key) {
    assert myForUnknownFiles : "method intended solely for specific scenario";
    final Map<SNodeReference, MPSNodeVirtualFile> files = myAwaitingByKey.remove(key);
    return files == null ? List.of() : new ArrayList<>(files.values());
  }

  /**
   * Container of unknown files only: file waiting for the repository with the key to show up, one per key and node.
   */
  @NotNull
  /*package*/ MPSNodeVirtualFile getOrCreateAwaiting(@NotNull String key, @NotNull SNodeReference nodePointer, @Nullable String name) {
    assert myForUnknownFiles : "method intended solely for specific scenario";
    return myAwaitingByKey.computeIfAbsent(key, k -> new ConcurrentHashMap<>()).computeIfAbsent(nodePointer, ref -> new MPSNodeVirtualFile(ref, name, this));
  }

  /**
   * Files that waited for this repository to show up become its files, before anyone else could get a file of the node from this container.
   * Needs no model access, the files keep waiting for their nodes.
   */
  /*package*/ void takeOver(@NotNull Collection<MPSNodeVirtualFile> awaiting) {
    for (MPSNodeVirtualFile vf : awaiting) {
      final MPSNodeVirtualFile existing = myVirtualFiles.putIfAbsent(vf.getSNodePointer(), vf);
      if (existing == null) {
        vf.takenOver(this);
      } else {
        // not expected, the container is taking over files the moment it gets known
        LOG.warning("There's a file for the node already, can't take over another one: " + vf.getSNodePointer());
      }
    }
  }

  /**
   * @return files that {@linkplain MPSNodeVirtualFile#isAwaitingNode() wait} for their nodes
   */
  @NotNull
  /*package*/ List<MPSNodeVirtualFile> getAwaitingFiles() {
    ArrayList<MPSNodeVirtualFile> rv = new ArrayList<>();
    for (MPSNodeVirtualFile vf : myVirtualFiles.values()) {
      if (vf.isAwaitingNode()) {
        rv.add(vf);
      }
    }
    return rv;
  }

  /*package*/ boolean hasVirtualFileFor(SNodeReference nodePointer) {
    return myVirtualFiles.containsKey(nodePointer);
  }

  /**
   * @return existing VF, if any.
   */
  @Nullable
  /*package*/ MPSNodeVirtualFile getVirtualFile(SNodeReference nodeRef) {
    return myVirtualFiles.get(nodeRef);
  }

  // XXX likely, RVF shall be responsible to collect deleted/renamed files, rather than give access to known vf
  /*package*/ Collection<MPSNodeVirtualFile> getKnownVirtualFilesIn(SModelReference modelRef) {
    ArrayList<MPSNodeVirtualFile> rv = new ArrayList<>();
    for (MPSNodeVirtualFile vf : myVirtualFiles.values()) {
      if (modelRef.equals(vf.getSNodePointer().getModelReference())) {
        rv.add(vf);
      }
    }
    return rv;
  }

  /*package*/ void forgetVirtualFile(SNodeReference nodeRef, MPSNodeVirtualFile vf) {
    // vf may be no longer the file of the node, e.g. if an adopted file took its place
    myVirtualFiles.remove(nodeRef, vf);
  }

  /*package*/ void remindVirtualFile(SNodeReference nodePointer, MPSNodeVirtualFile vf) {
    assert !hasVirtualFileFor(nodePointer);
    myVirtualFiles.put(nodePointer, vf);
  }

  // not sure has to be concurrent, doesn't hurt for now, shall revisit
  private final Map<String, VirtualFile> myUnresolvedFiles = new ConcurrentHashMap<>();
  // files for paths with a key of a repository that is not there yet, by key
  private final Map<String, Map<SNodeReference, MPSNodeVirtualFile>> myAwaitingByKey = new ConcurrentHashMap<>();
  /*package*/ VirtualFile findFileByPath(final @NotNull String path, boolean createIfAbsent) {
    assert myForUnknownFiles : "method intended solely for specific scenario";
    if (createIfAbsent) {
      if (path.startsWith(MPSNodeVirtualFile.LEGACY_NODE_PREFIX)) {
        return myUnresolvedFiles.computeIfAbsent(path, p -> new MPSNodeVirtualFile(p, this));
      } else if (path.startsWith(MPSModelVirtualFile.LEGACY_MODEL_PREFIX)) {
        return myUnresolvedFiles.computeIfAbsent(path, p -> new MPSModelVirtualFile(p, this));
      }
    }
    return myUnresolvedFiles.get(path);
  }

  /*package*/ void forgetMe(MPSNodeVirtualFile vf) {
    assert myForUnknownFiles : "method intended solely for specific scenario";
    myUnresolvedFiles.remove(vf.getPath(), vf);
  }

  /*package*/ void forgetMe(MPSModelVirtualFile vf) {
    assert myForUnknownFiles : "method intended solely for specific scenario";
    myUnresolvedFiles.remove(vf.getPath(), vf);
  }

  /**
   * @return snapshot of files {@linkplain #findFileByPath(String, boolean) created} for paths that did not resolve, which no repository adopted yet
   */
  /*package*/ List<VirtualFile> getUnresolvedFiles() {
    assert myForUnknownFiles : "method intended solely for specific scenario";
    return new ArrayList<>(myUnresolvedFiles.values());
  }

  /**
   * Finds the file for the path, if it resolves in this repository.
   * <p>
   * With {@code instanceToAdopt}, a file still waiting for its path to resolve (see {@link #findFileByPath(String, boolean)}), the found node or model
   * gets that very file instance, even if this container has handed out another file for it meanwhile (e.g. to the Project View, MPS-40600). The other
   * file is replaced and reported in {@code adoption} for the caller to {@linkplain MPSNodeVirtualFile#invalidate() retire} it. Callers adopt under
   * model read and the file system lock, so that a file is adopted only once.
   *
   * @return {@code instanceToAdopt} if adopted or already the file of the node/model, the existing or a new file of the node/model if no instance to adopt
   * was supplied, or {@code null} if the path does not resolve or {@code instanceToAdopt} has been adopted by another repository.
   */
  @Nullable
  /*package*/ VirtualFile findFileByPath(final @NotNull String path, final @Nullable VirtualFile instanceToAdopt, @NotNull Adoption adoption) {
    assert !forUnknownFiles();
    try {
      if (path.startsWith(MPSNodeVirtualFile.LEGACY_NODE_PREFIX)) {
        SNode node = getPathFacility().deserializeNode(path.substring(MPSNodeVirtualFile.LEGACY_NODE_PREFIX.length()));
        if (node == null) {
          return null;
        }
        final SNodeReference nodeRef = node.getReference();
        if (instanceToAdopt instanceof MPSNodeVirtualFile nvf) {
          if (getVirtualFile(nodeRef) == nvf) {
            return nvf;
          }
          if (!nvf.isPending()) {
            return null;
          }
          // adopted() first: if it fails, the file stays pending and the map intact
          adoption.myCallbacks.addAll(nvf.adopted(node, this));
          MPSNodeVirtualFile replaced = myVirtualFiles.put(nodeRef, nvf);
          if (replaced != null && replaced != nvf) {
            adoption.myRetired.add(replaced);
          }
          adoption.myAdopted.add(nvf);
          return nvf;
        }
        return getFileFor(nodeRef);
      } else if (path.startsWith(MPSModelVirtualFile.LEGACY_MODEL_PREFIX)) {
        SModel model = getPathFacility().deserializeModel(path.substring(MPSModelVirtualFile.LEGACY_MODEL_PREFIX.length()));
        if (model == null) {
          return null;
        }
        final SModelReference modelRef = model.getReference();
        if (instanceToAdopt instanceof MPSModelVirtualFile mvf) {
          if (myModelVirtualFiles.get(modelRef) == mvf) {
            return mvf;
          }
          if (!mvf.isPending()) {
            return null;
          }
          mvf.adopted(model, this);
          // a model file handed out meanwhile is simply replaced, there are no editors for model files
          myModelVirtualFiles.put(modelRef, mvf);
          return mvf;
        }
        return getFileFor(modelRef);
      }
    } catch (IllegalArgumentException e) {
      // ignore, parse model ref exception
    }
    return null;
  }

  /**
   * Adopts the files of this container whose paths resolve in {@code repoFiles}. Expects model read of {@code repoFiles} and the file system lock.
   */
  /*package*/ void adoptFilesIfResolve(@NotNull final RepositoryVirtualFiles repoFiles, @NotNull Adoption adoption) {
    assert forUnknownFiles();
    repoFiles.getRepository().getModelAccess().checkReadAccess();
    // need a copy as findFileByPath() -> adopted() may change myUnresolvedFiles
    for (VirtualFile vf : getUnresolvedFiles()) {
      try {
        repoFiles.findFileByPath(vf.getPath(), vf, adoption);
      } catch (VirtualMachineError e) {
        throw e;
      } catch (Throwable t) {
        // one file shall not keep the other ones from adoption (MPS-40600)
        LOG.error("Failed to adopt file " + vf.getPath(), t);
      }
    }
  }

  /**
   * What {@link #findFileByPath(String, VirtualFile, Adoption)} did with files to adopt, for the caller to notify about.
   */
  /*package*/ static final class Adoption {
    private final List<MPSNodeVirtualFile> myAdopted = new ArrayList<>();
    private final List<MPSNodeVirtualFile> myRetired = new ArrayList<>();
    private final List<Runnable> myCallbacks = new ArrayList<>();

    /**
     * @return adopted node files, to report as changed
     */
    /*package*/ List<MPSNodeVirtualFile> getAdopted() {
      return myAdopted;
    }

    /**
     * @return node files replaced by adopted ones, to report as deleted
     */
    /*package*/ List<MPSNodeVirtualFile> getRetired() {
      return myRetired;
    }

    /**
     * @return callbacks of adopted files, to run outside of model access and the file system lock
     */
    /*package*/ List<Runnable> getCallbacks() {
      return myCallbacks;
    }
  }

  /*
   * There are 3 valid states:
   *   (null, false) initial and the moment notifier is processed, so any requestors would receive new instance
   *   (notifier, false) notifier is registered but not yet scheduled
   *   (notifier, true) notifier was scheduled, but not yet processed.
   */
  private final AtomicMarkableReference<Runnable> myNotifier = new AtomicMarkableReference<>(null, false);

  /*package*/ <T extends Runnable> T getNotifier(T notifier) {
    assert notifier != null;
    if (myNotifier.compareAndSet(null, notifier, false, false)) {
      return notifier;
    } else {
      @SuppressWarnings("unchecked")
      T existing = (T) myNotifier.getReference();
      // generally, existing shall not be null, just in case getNotifier is invoked in parallel with
      // model write right after myNotifier has been cleared. Later, else in the scheduleNotifier would yield another write for notifier.
      return existing == null ? notifier : existing;
    }
  }

  /*package*/ <T extends Runnable> void scheduleNotifier(T notifier) {
    assert notifier != null;
    if (myNotifier.compareAndSet(notifier, notifier, false, true)) {
      myRepository.getModelAccess().runWriteInEDT(() -> {
        if (myNotifier.compareAndSet(notifier, null, true, false)) {
          notifier.run();
        }
      });
    } else if (notifier != myNotifier.getReference()) {
      // fallback, just in case there's untracked notifier, run it anyway not to loose any notification.
      // Notifier asserts write access, hence write.
      myRepository.getModelAccess().runWriteInEDT(notifier);
    }
  }

  @Nullable
  /*package*/ VirtualFile asVirtualFile(@Nullable IFile file) {
    if (file == null) {
      return null;
    }
    return myFileBridge.asVirtualFile(file);
  }

  private static class LocalFSOnly implements FileSystemBridge {
    @Override
    public boolean canConvert(@NotNull VirtualFile virtualFile) {
      return false;
    }

    @NotNull
    @Override
    public IFile fromVirtualFile(@NotNull VirtualFile virtualFile) {
      throw new IllegalStateException();
    }

    @Nullable
    @Override
    public VirtualFile asVirtualFile(@NotNull IFile file) {
      // XXX perhaps, shall resort to VirtualFileManager.findFileByNioPath(Path.of(file.getPath()))?
      return LocalFileSystem.getInstance().findFileByPath(file.getPath());
    }
  }
}
