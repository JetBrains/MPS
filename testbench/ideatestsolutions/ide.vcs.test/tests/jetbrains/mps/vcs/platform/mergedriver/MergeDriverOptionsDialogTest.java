/*
 * Copyright 2000-2026 JetBrains s.r.o. Use of this source code is governed by the Apache 2.0 license.
 */
package jetbrains.mps.vcs.platform.mergedriver;

import com.intellij.openapi.Disposable;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.ProgressManagerListener;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.DialogWrapper;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.vcs.ProjectLevelVcsManager;
import com.intellij.openapi.vcs.VcsDirectoryMapping;
import com.intellij.openapi.vcs.impl.BackgroundableActionLock;
import com.intellij.openapi.vfs.LocalFileSystem;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.testFramework.PlatformTestUtil;
import com.intellij.ui.UiInterceptors;
import com.intellij.ui.awt.RelativePoint;
import com.intellij.util.SlowOperations;
import jetbrains.mps.ide.ModuleInProjectTest;
import jetbrains.mps.testsuites.PlatformTestSuite;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.junit.AfterClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(PlatformTestSuite.class)
@Suite.SuiteClasses(MergeDriverOptionsDialogTest.Checks.class)
public class MergeDriverOptionsDialogTest {
  @AfterClass
  public static void tearDown() {
    PlatformTestSuite.tearDown();
  }

  public static class Checks extends ModuleInProjectTest {
    @Test
    public void openingDialogDoesNotPerformSlowOperationsOnEdt() throws Exception {
      Project project = myProject.getProject();
      Path rootPath = myProject.getProjectFile().toPath();
      Files.createDirectories(rootPath.resolve(".git/objects"));
      Files.createDirectories(rootPath.resolve(".git/refs/heads"));
      Files.writeString(rootPath.resolve(".git/HEAD"), "ref: refs/heads/main\n");
      Files.writeString(rootPath.resolve(".git/config"), "[core]\n\trepositoryformatversion = 0\n\tbare = false\n");
      Files.writeString(rootPath.resolve(".gitattributes"), "*.mps text merge=mps\n");
      VirtualFile root = LocalFileSystem.getInstance().refreshAndFindFileByNioFile(rootPath);
      assertNotNull(root);
      root.refresh(false, true);
      ProjectLevelVcsManager manager = ProjectLevelVcsManager.getInstance(project);
      onEdt(() -> manager.setDirectoryMappings(List.of(new VcsDirectoryMapping(root.getPath(), "Git"))));
      assertTrue("The fixture must expose a Git root",
                 Arrays.stream(manager.getAllVcsRoots()).anyMatch(vcsRoot -> vcsRoot.getPath().equals(root)));

      AtomicBoolean shown = new AtomicBoolean();
      Disposable disposable = Disposer.newDisposable();
      try {
        // FORBID_SLOW_OPS_PROPERTY and FORCE_ASSERT enable SlowOperations checks normally disabled in tests.
        // Reading .gitattributes through VFS triggers the check; ignoreHeadless keeps Task.Backgroundable off EDT in headless tests.
        PlatformTestUtil.withSystemProperty(SlowOperations.FORBID_SLOW_OPS_PROPERTY, "true", () -> {
          PlatformTestUtil.withSystemProperty("intellij.progress.task.ignoreHeadless", "true", () -> onEdt(() -> {
            UiInterceptors.registerPossible(
                disposable,
                new UiInterceptors.UiInterceptor<>(MergeDriverOptionsDialog.class) {
                  @Override
                  public void doIntercept(@NotNull MergeDriverOptionsDialog component) {
                    component.close(DialogWrapper.CANCEL_EXIT_CODE);
                    shown.set(true);
                  }
                });
            try (var ignored = SlowOperations.startSection(SlowOperations.FORCE_ASSERT)) {
              MergeDriverInstaller.installWhereNeeded(project);
              PlatformTestUtil.waitWithEventsDispatching("VCS add-ons dialog was not prepared", shown::get, 30);
            }
          }));
        });
      }
      finally {
        onEdt(() -> Disposer.dispose(disposable));
      }
    }

    @Test
    public void repeatedRequestsAreIgnoredUntilDialogCloses() throws Exception {
      Project project = myProject.getProject();
      AtomicInteger shown = new AtomicInteger();
      AtomicInteger started = new AtomicInteger();
      AtomicInteger finished = new AtomicInteger();
      BackgroundableActionLock dialogLock = BackgroundableActionLock.getLock(project, MergeDriverInstaller.DIALOG_LOCK_KEY);
      Disposable disposable = Disposer.newDisposable();
      try {
        ApplicationManager.getApplication().getMessageBus().connect(disposable).subscribe(
            ProgressManagerListener.TOPIC, new ProgressManagerListener() {
              @Override
              public void beforeTaskStart(@NotNull Task task, @NotNull ProgressIndicator indicator) {
                if (isDialogTask(task)) started.incrementAndGet();
              }

              @Override
              public void afterTaskFinished(@NotNull Task task) {
                if (isDialogTask(task)) finished.incrementAndGet();
              }

              private boolean isDialogTask(Task task) {
                return task.getProject() == project && MergeDriverInstaller.CHECKING_TASK_TITLE.equals(task.getTitle());
              }
            });
        PlatformTestUtil.withSystemProperty("intellij.progress.task.ignoreHeadless", "true", () -> onEdt(() -> {
          UiInterceptors.registerPersistent(disposable, new UiInterceptors.PersistentUiInterceptor<>(MergeDriverOptionsDialog.class) {
            @Override
            protected void doIntercept(@NotNull MergeDriverOptionsDialog dialog, @Nullable RelativePoint owner) {
              if (shown.incrementAndGet() == 1) {
                assertTrue("The dialog must retain the project lock", dialogLock.isLocked());
                MergeDriverInstaller.installWhereNeeded(project);
              }
              dialog.close(DialogWrapper.CANCEL_EXIT_CODE);
            }

            @Override
            public boolean shouldIntercept(@NotNull MergeDriverOptionsDialog dialog) {
              return true;
            }
          });
          MergeDriverInstaller.installWhereNeeded(project);
          assertTrue("Preparation must acquire the project lock", dialogLock.isLocked());
          MergeDriverInstaller.installWhereNeeded(project);
          PlatformTestUtil.waitWithEventsDispatching("VCS add-ons task did not finish", () -> finished.get() >= 1, 30);
          assertEquals("Repeated requests must not open additional dialogs", 1, shown.get());
          assertEquals("Repeated requests must not start additional tasks", 1, started.get());
          assertFalse("Closing the dialog must release the project lock", dialogLock.isLocked());
          MergeDriverInstaller.installWhereNeeded(project);
          PlatformTestUtil.waitWithEventsDispatching("VCS add-ons dialog could not be reopened",
                                                   () -> finished.get() >= 2, 30);
          assertEquals(2, shown.get());
          assertEquals(2, started.get());
          assertFalse(dialogLock.isLocked());
        }));
      }
      finally {
        onEdt(() -> Disposer.dispose(disposable));
      }
    }

    private static void onEdt(Runnable action) throws Exception {
      FutureTask<Void> task = new FutureTask<>(action, null);
      ApplicationManager.getApplication().invokeAndWait(task, ModalityState.any());
      task.get(60, TimeUnit.SECONDS);
    }
  }
}
