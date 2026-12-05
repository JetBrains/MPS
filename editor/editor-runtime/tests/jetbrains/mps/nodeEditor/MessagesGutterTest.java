/*
 * Copyright 2000-2026 JetBrains s.r.o. Use of this source code is governed by the Apache 2.0 license.
 */
package jetbrains.mps.nodeEditor;

import jetbrains.mps.openapi.editor.message.EditorMessageOwner;
import jetbrains.mps.openapi.editor.message.SimpleEditorMessage;
import jetbrains.mps.smodel.SNode;
import jetbrains.mps.smodel.SNodeUtil;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Requires the IDEA application provided by PlatformTestSuite because MessagesGutter creates Alarms.
 */
public class MessagesGutterTest extends BaseEditorTest {
  @Test
  public void gutterReplacementPreservesOtherOwnersAndMessageOrder() throws ReflectiveOperationException {
    EditorMessageOwner owner = new EditorMessageOwner() { };
    EditorMessageOwner otherOwner = new EditorMessageOwner() { };
    MessagesGutter gutter = new MessagesGutter((EditorComponent) getEditorComponent(), false);
    SimpleEditorMessage old = message(owner);
    SimpleEditorMessage retained = message(otherOwner);
    SimpleEditorMessage first = message(owner);
    SimpleEditorMessage second = message(owner);
    try {
      gutter.add(old);
      gutter.add(retained);

      gutter.replaceMessages(owner, List.of(first, second));

      assertEquals(List.of(retained, first, second), gutterMessages(gutter));
      gutter.replaceMessages(owner, List.of());
      assertEquals(List.of(retained), gutterMessages(gutter));
    }
    finally {
      gutter.dispose();
    }
  }

  private static SimpleEditorMessage message(EditorMessageOwner owner) {
    return new DefaultEditorMessage(new SNode(SNodeUtil.concept_BaseConcept), null, "message", owner) {
      @Override
      public boolean sameAs(SimpleEditorMessage message) {
        throw new AssertionError("Bulk replacement called sameAs");
      }
    };
  }

  @SuppressWarnings("unchecked")
  private static List<SimpleEditorMessage> gutterMessages(MessagesGutter gutter) throws ReflectiveOperationException {
    Field field = MessagesGutter.class.getDeclaredField("myMessages");
    field.setAccessible(true);
    return new ArrayList<>((List<SimpleEditorMessage>) field.get(gutter));
  }
}
