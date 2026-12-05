/*
 * Copyright 2000-2026 JetBrains s.r.o. Use of this source code is governed by the Apache 2.0 license.
 */
package jetbrains.mps.nodeEditor;

import jetbrains.mps.ide.ThreadUtils;
import jetbrains.mps.openapi.editor.message.EditorMessageOwner;
import jetbrains.mps.openapi.editor.message.SimpleEditorMessage;
import jetbrains.mps.smodel.SNode;
import jetbrains.mps.smodel.SNodeUtil;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class NodeHighlightManagerTest extends BaseEditorTest {
  private RecordingHighlightManager myManager;

  @Before
  public void createHighlightManager() {
    myManager = new RecordingHighlightManager((EditorComponent) getEditorComponent());
  }

  @After
  public void disposeHighlightManager() throws Exception {
    Exception failure = ThreadUtils.runInUIThreadAndWait(() -> myManager.dispose());
    if (failure != null) {
      throw failure;
    }
  }

  @Test
  public void replacementPreservesOtherOwnersAndUpdatesNodeIndexes() {
    EditorMessageOwner owner = new EditorMessageOwner() { };
    EditorMessageOwner otherOwner = new EditorMessageOwner() { };
    SNode oldNode = node();
    SNode sharedNode = node();
    SNode newNode = node();
    SimpleEditorMessage oldMessage = message(oldNode, owner);
    SimpleEditorMessage retained = message(sharedNode, otherOwner);
    SimpleEditorMessage replacement = message(sharedNode, owner);
    SimpleEditorMessage added = message(newNode, owner);
    myManager.replaceMessages(owner, List.of(oldMessage));
    myManager.replaceMessages(otherOwner, List.of(retained));
    myManager.resetCounts();

    myManager.replaceMessages(owner, List.of(replacement, added));

    assertEquals(Set.of(retained, replacement, added), myManager.snapshot());
    assertTrue(myManager.getMessagesFor(oldNode).isEmpty());
    assertEquals(Set.of(retained, replacement), new HashSet<>(myManager.getMessagesFor(sharedNode)));
    assertEquals(List.of(replacement), myManager.getMessagesFor(sharedNode, owner));
    assertEquals(List.of(retained), myManager.getMessagesFor(sharedNode, otherOwner));
    assertEquals(List.of(added), myManager.getMessagesFor(newNode));
    assertEquals(1, myManager.myRebuilds);
    assertEquals(0, myManager.myGlobalSnapshots);
    assertTrue(myManager.hasMessages(owner));
    assertTrue(myManager.hasMessages(otherOwner));

    myManager.unmark(replacement);
    assertEquals(List.of(retained), myManager.getMessagesFor(sharedNode));
    assertEquals(Set.of(retained, added), myManager.snapshot());
    myManager.resetCounts();

    myManager.replaceMessages(owner, List.of());

    assertFalse(myManager.hasMessages(owner));
    assertTrue(myManager.hasMessages(otherOwner));
    assertTrue(myManager.getMessagesFor(sharedNode, owner).isEmpty());
    assertTrue(myManager.getMessagesFor(newNode).isEmpty());
    assertEquals(List.of(retained), myManager.getMessagesFor(sharedNode));
    assertEquals(Set.of(retained), myManager.snapshot());
    assertEquals(1, myManager.myRebuilds);
    assertEquals(0, myManager.myGlobalSnapshots);
  }

  @Test
  public void invalidOwnerIsRejectedBeforeReplacingAnyMessages() {
    EditorMessageOwner owner = new EditorMessageOwner() { };
    EditorMessageOwner otherOwner = new EditorMessageOwner() { };
    SNode node = node();
    SimpleEditorMessage existing = message(node, owner);
    myManager.replaceMessages(owner, List.of(existing));
    myManager.resetCounts();

    assertThrows(IllegalArgumentException.class,
                 () -> myManager.replaceMessages(owner, List.of(message(node, owner), message(node, otherOwner))));

    assertEquals(Set.of(existing), myManager.snapshot());
    assertEquals(List.of(existing), myManager.getMessagesFor(node, owner));
    assertEquals(0, myManager.myRebuilds);
  }

  @Test
  public void ordinaryMarkRetainsArbitraryCrossNodeSameAs() {
    EditorMessageOwner owner = new EditorMessageOwner() { };
    DefaultEditorMessage first = new DefaultEditorMessage(node(), null, "first", owner) {
      @Override
      public boolean sameAs(SimpleEditorMessage message) {
        return true;
      }
    };
    DefaultEditorMessage second = new DefaultEditorMessage(node(), null, "second", owner);
    myManager.mark(first);

    myManager.mark(second);

    assertEquals(Set.of(first), myManager.snapshot());
  }

  private static SNode node() {
    return new SNode(SNodeUtil.concept_BaseConcept);
  }

  private static SimpleEditorMessage message(SNode node, EditorMessageOwner owner) {
    return new DefaultEditorMessage(node, null, "message", owner) {
      @Override
      public boolean sameAs(SimpleEditorMessage message) {
        throw new AssertionError("Bulk replacement called sameAs");
      }
    };
  }

  private static class RecordingHighlightManager extends NodeHighlightManager {
    private int myRebuilds;
    private int myGlobalSnapshots;

    RecordingHighlightManager(EditorComponent editor) {
      super(editor);
    }

    @Override
    public void repaintAndRebuildEditorMessages() {
      try {
        Field field = NodeHighlightManager.class.getDeclaredField("myMessagesLock");
        field.setAccessible(true);
        assertFalse("Editor refresh ran under the message lock", Thread.holdsLock(field.get(this)));
      }
      catch (ReflectiveOperationException e) {
        throw new AssertionError(e);
      }
      myRebuilds++;
    }

    @Override
    public Set<SimpleEditorMessage> getMessages() {
      myGlobalSnapshots++;
      return super.getMessages();
    }

    Set<SimpleEditorMessage> snapshot() {
      return super.getMessages();
    }

    void resetCounts() {
      myRebuilds = 0;
      myGlobalSnapshots = 0;
    }
  }
}
