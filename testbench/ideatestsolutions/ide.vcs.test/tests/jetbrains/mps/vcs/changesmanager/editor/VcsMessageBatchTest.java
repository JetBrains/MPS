/*
 * Copyright 2000-2026 JetBrains s.r.o. Use of this source code is governed by the Apache 2.0 license.
 */
package jetbrains.mps.vcs.changesmanager.editor;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.application.ModalityState;
import jetbrains.mps.errors.messageTargets.DeletedNodeMessageTarget;
import jetbrains.mps.errors.messageTargets.MessageTarget;
import jetbrains.mps.errors.messageTargets.MessageTargetEnum;
import jetbrains.mps.errors.messageTargets.NodeMessageTarget;
import jetbrains.mps.errors.messageTargets.PropertyMessageTarget;
import jetbrains.mps.errors.messageTargets.ReferenceMessageTarget;
import jetbrains.mps.ide.ModuleInProjectTest;
import jetbrains.mps.nodeEditor.NodeEditorComponent;
import jetbrains.mps.openapi.editor.message.EditorMessageOwner;
import jetbrains.mps.openapi.editor.message.SimpleEditorMessage;
import jetbrains.mps.smodel.RepositoryFacade;
import jetbrains.mps.smodel.SNode;
import jetbrains.mps.smodel.SNodeUtil;
import jetbrains.mps.smodel.tempmodel.TempModuleOptions;
import jetbrains.mps.smodel.tempmodel.TemporaryModels;
import jetbrains.mps.testsuites.PlatformTestSuite;
import jetbrains.mps.vcs.changesmanager.CurrentDifferenceRegistry;
import jetbrains.mps.vcs.diff.ChangeSetBuilder;
import jetbrains.mps.vcs.diff.changes.ModelChange;
import jetbrains.mps.vcs.diff.merge.ModelLot;
import jetbrains.mps.vcs.diff.ui.common.ChangeEditorMessage;
import org.jetbrains.mps.openapi.model.SModel;
import org.junit.AfterClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Suite;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

@RunWith(PlatformTestSuite.class)
@Suite.SuiteClasses(VcsMessageBatchTest.Checks.class)
public class VcsMessageBatchTest {
  @AfterClass
  public static void tearDown() {
    PlatformTestSuite.tearDown();
  }

  public static class Checks extends ModuleInProjectTest {
    private static List<MessageTarget> targets() {
      return List.of(
          new NodeMessageTarget(),
          new PropertyMessageTarget(SNodeUtil.property_BaseConcept_virtualPackage),
          new PropertyMessageTarget(SNodeUtil.property_INamedConcept_name),
          new ReferenceMessageTarget(SNodeUtil.link_BaseConcept_smodelAttribute),
          new DeletedNodeMessageTarget(SNodeUtil.link_BaseConcept_smodelAttribute, 0),
          new DeletedNodeMessageTarget(SNodeUtil.link_BaseConcept_smodelAttribute, 1),
          new DeletedNodeMessageTarget(SNodeUtil.link_BaseConcept_smodelAttribute, -1));
    }

    @Test
    public void keysMatchMessageEquivalenceForEveryTargetKind() {
      myProject.getModelAccess().runReadAction(() -> {
        EditorMessageOwner owner = new EditorMessageOwner() { };
        EditorMessageOwner otherOwner = new EditorMessageOwner() { };
        SNode node = new SNode(SNodeUtil.concept_BaseConcept);
        List<MessageTarget> targets = new ArrayList<>(targets());
        targets.addAll(targets());
        targets.addAll(List.of(new LegacyTarget(1), new LegacyTarget(1), new LegacyTarget(2)));
        List<Message> messages = new ArrayList<>();
        for (MessageTarget target : targets) {
          messages.add(new Message(node, owner, target));
          messages.add(new Message(node, owner, target));
        }
        messages.add(new Message(new SNode(SNodeUtil.concept_BaseConcept), owner));
        messages.add(new Message(node, otherOwner));
        for (Message first : messages) {
          for (Message second : messages) {
            assertEquals(first.sameAs(second), first.getDeduplicationKey().equals(second.getDeduplicationKey()));
            if (first.sameAs(second)) {
              assertEquals(first.getDeduplicationKey().hashCode(), second.getDeduplicationKey().hashCode());
            }
          }
        }
      });
    }

    @Test
    public void bulkHighlighterRetainsDistinctDeletionsOnOneNodeWithoutQuadraticComparisons() throws Exception {
      withHighlighter((editor, highlighter) -> myProject.getModelAccess().runReadAction(() -> {
        SNode node = new SNode(SNodeUtil.concept_BaseConcept);
        AtomicInteger comparisons = new AtomicInteger();
        List<ChangeEditorMessage> original = messages(node, highlighter, comparisons);
        List<ChangeEditorMessage> combined = new ArrayList<>(original);
        combined.addAll(messages(node, highlighter, comparisons));
        replacePrepared(highlighter, combined);
        assertEquals(new HashSet<>(original), new HashSet<>(editor.getHighlightManager().getMessagesFor(node, highlighter)));
        assertTrue("Deduplication compared messages quadratically: " + comparisons.get(), comparisons.get() < 64000);
        replacePrepared(highlighter, List.of(original.getFirst()));
        assertEquals(List.of(original.getFirst()), editor.getHighlightManager().getMessagesFor(node, highlighter));
        replacePrepared(highlighter, List.of());
        assertTrue(editor.getHighlightManager().getMessagesFor(node, highlighter).isEmpty());
      }));
    }

    private static List<ChangeEditorMessage> messages(SNode node, EditorMessageOwner owner, AtomicInteger comparisons) {
      List<ChangeEditorMessage> messages = new ArrayList<>();
      for (int i = 0; i < 16000; i++) {
        messages.add(new Message(node, owner, new DeletedNodeMessageTarget(SNodeUtil.link_BaseConcept_smodelAttribute, i)) {
          @Override
          public boolean sameAs(SimpleEditorMessage message) {
            comparisons.incrementAndGet();
            return super.sameAs(message);
          }
        });
      }
      return messages;
    }

    @Test
    public void incrementalRemovalRetainsAnEquivalentMessageFromAnotherChange() throws Exception {
      withHighlighter((editor, highlighter) -> {
        var historicalRepository = RepositoryFacade.createPlainRegistrationRepo(myProject.getRepository());
        ModelLot historicalModels = new ModelLot(historicalRepository);
        SModel[] workingModel = new SModel[1];
        try {
          onEdt(() -> {
            myProject.getModelAccess().executeCommand(() -> {
              var model = TemporaryModels.getInstance().createEditable(
                  true, TempModuleOptions.nonReloadableModule(myProject.getRepository()));
              workingModel[0] = model;
              SNode node = new SNode(SNodeUtil.concept_BaseConcept);
              model.addRootNode(node);
              SModel historical = historicalModels.addCloneOf(model, "base", true);
              node.setProperty(SNodeUtil.property_BaseConcept_virtualPackage, "changed");
              editor.editNode(node);
              var firstChanges = ChangeSetBuilder.buildChangeSet(historical, model).getModelChanges();
              var secondChanges = ChangeSetBuilder.buildChangeSet(historical, model).getModelChanges();
              assertEquals(1, firstChanges.size());
              assertEquals(1, secondChanges.size());
              ModelChange first = firstChanges.iterator().next();
              ModelChange second = secondChanges.iterator().next();
              var listener = highlighter.new MyCurrentDifferenceListener();
              listener.changeAdded(first);
              listener.changeAdded(second);
              listener.changeUpdateFinished();
              assertEquals(1, editor.getHighlightManager().getMessagesFor(node, highlighter).size());

              listener.changeRemoved(first);
              listener.changeUpdateFinished();
              assertSame(second, onlyMessage(editor, highlighter, node).getChange());

              // Mixed removal/addition in the same notification batch.
              listener.changeRemoved(second);
              listener.changeAdded(first);
              listener.changeUpdateFinished();
              assertSame(first, onlyMessage(editor, highlighter, node).getChange());
              listener.changeRemoved(first);
              listener.changeUpdateFinished();
              assertTrue(editor.getHighlightManager().getMessagesFor(node, highlighter).isEmpty());

              listener.changeAdded(first);
              listener.changeRemoved(first);
              listener.changeUpdateFinished();
              assertTrue(editor.getHighlightManager().getMessagesFor(node, highlighter).isEmpty());
            });
            return null;
          });
        }
        finally {
          onEdt(() -> {
            historicalModels.discard();
            historicalRepository.dispose();
            if (workingModel[0] != null) {
              myProject.getModelAccess().executeCommand(() -> TemporaryModels.getInstance().dispose(workingModel[0]));
            }
            return null;
          });
        }
      });
    }

    private static ChangeEditorMessage onlyMessage(NodeEditorComponent editor, EditorHighlighter highlighter, SNode node) {
      List<SimpleEditorMessage> messages = editor.getHighlightManager().getMessagesFor(node, highlighter);
      assertEquals(1, messages.size());
      return (ChangeEditorMessage) messages.getFirst();
    }

    private void withHighlighter(HighlighterAction action) throws Exception {
      NodeEditorComponent editor = onEdt(() -> new NodeEditorComponent(myProject.getRepository()));
      EditorHighlighter highlighter = onEdt(() -> new EditorHighlighter(myProject.getProject(), editor));
      CountDownLatch initialized = new CountDownLatch(1);
      CurrentDifferenceRegistry.getInstance(myProject.getProject()).getCommandQueue().runTask(initialized::countDown);
      assertTrue("Highlighter initialization did not finish", initialized.await(10, TimeUnit.SECONDS));
      try {
        action.run(editor, highlighter);
      }
      finally {
        onEdt(() -> {
          highlighter.dispose();
          editor.dispose();
          return null;
        });
      }
    }

    @SuppressWarnings("unchecked")
    private static void replacePrepared(EditorHighlighter highlighter, List<ChangeEditorMessage> messages) {
      try {
        Field field = EditorHighlighter.class.getDeclaredField("myChangesMessages");
        field.setAccessible(true);
        Map<ModelChange, List<ChangeEditorMessage>> changes = (Map<ModelChange, List<ChangeEditorMessage>>) field.get(highlighter);
        synchronized (changes) {
          changes.clear();
          changes.put(null, messages);
        }
        Method update = EditorHighlighter.class.getDeclaredMethod("updateMessages");
        update.setAccessible(true);
        update.invoke(highlighter);
      }
      catch (ReflectiveOperationException e) {
        throw new AssertionError(e);
      }
    }
  }

  @FunctionalInterface
  private interface HighlighterAction {
    void run(NodeEditorComponent editor, EditorHighlighter highlighter) throws Exception;
  }

  @SuppressWarnings({"deprecation", "removal"})
  private static final class LegacyTarget implements MessageTarget {
    private final int myKey;

    LegacyTarget(int key) {
      myKey = key;
    }

    @Deprecated
    @Override
    public MessageTargetEnum getTarget() {
      return MessageTargetEnum.NODE;
    }

    @Deprecated
    @Override
    public String getRole() {
      return Integer.toString(myKey);
    }

    @Override
    public boolean sameAs(MessageTarget messageTarget) {
      return messageTarget instanceof LegacyTarget other && myKey == other.myKey;
    }
  }

  private static class Message extends ChangeEditorMessage {
    Message(SNode node, EditorMessageOwner owner) {
      this(node, owner, new NodeMessageTarget());
    }

    Message(SNode node, EditorMessageOwner owner, MessageTarget target) {
      super(node, target, owner, null, null, false);
    }
  }

  private static <T> T onEdt(Callable<T> action) throws Exception {
    FutureTask<T> task = new FutureTask<>(action);
    ApplicationManager.getApplication().invokeAndWait(task, ModalityState.any());
    return task.get(60, TimeUnit.SECONDS);
  }
}
