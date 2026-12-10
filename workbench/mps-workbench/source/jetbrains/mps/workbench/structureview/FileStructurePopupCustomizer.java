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
package jetbrains.mps.workbench.structureview;

import com.intellij.openapi.actionSystem.ActionManager;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.AnActionWrapper;
import com.intellij.openapi.actionSystem.IdeActions;
import com.intellij.openapi.actionSystem.PlatformCoreDataKeys;
import com.intellij.openapi.actionSystem.Presentation;
import com.intellij.openapi.actionSystem.impl.DynamicActionConfigurationCustomizer;
import com.intellij.openapi.fileEditor.FileEditor;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jetbrains.annotations.NotNull;

/**
 * Keeps the platform <em>File Structure</em> action ({@value #FILE_STRUCTURE_ACTION_ID}, Cmd+F12 on macOS) from being
 * offered for an editor that has no structure to show (MPS-40595).
 * <p>
 * Since platform commit 31dd8e7cacaa (IJPL-203325, registry {@code frontend.structure.popup} defaults to {@code true})
 * the action no longer asks the editor for a {@link com.intellij.ide.structureView.StructureViewBuilder} before it
 * enables itself, and opens an empty "No structure" popup for every editor without one. Most MPS editors have none
 * (any node without a {@code jetbrains.mps.nodeStructureViewProvider} answer, the console, diff and language editors).
 * This customizer wraps the registered action so that it is enabled only when the editor provides a builder, which
 * is what the platform did before that change and what it still checks in {@code ViewStructureCompletionCommandProvider}.
 * The wrapper can be removed once the platform action checks the builder itself.
 * <p>
 * Customizers run after all plugin actions are registered, so the action of the Structure View plugin exists by
 * then. When the plugin is absent nothing happens. A Structure View plugin enabled at runtime without a restart
 * keeps its unwrapped action until the next start.
 */
@Internal
public final class FileStructurePopupCustomizer implements DynamicActionConfigurationCustomizer {
  public static final String FILE_STRUCTURE_ACTION_ID = IdeActions.ACTION_FILE_STRUCTURE_POPUP;

  @Override
  public void registerActions(@NotNull ActionManager actionManager) {
    AnAction action = actionManager.getAction(FILE_STRUCTURE_ACTION_ID);
    if (action != null && !(action instanceof RequireStructureViewBuilderAction)) {
      actionManager.replaceAction(FILE_STRUCTURE_ACTION_ID, new RequireStructureViewBuilderAction(action));
    }
  }

  @Override
  public void unregisterActions(@NotNull ActionManager actionManager) {
    // restore the original action only if nobody has replaced our wrapper in the meantime
    if (actionManager.getAction(FILE_STRUCTURE_ACTION_ID) instanceof RequireStructureViewBuilderAction wrapper) {
      actionManager.replaceAction(FILE_STRUCTURE_ACTION_ID, wrapper.getDelegate());
    }
  }

  /**
   * Delegates to the wrapped action and additionally disables it unless the editor in context provides a structure-view
   * builder.
   */
  @Internal
  public static final class RequireStructureViewBuilderAction extends AnActionWrapper {
    public RequireStructureViewBuilderAction(@NotNull AnAction delegate) {
      super(delegate);
      // AnAction.copyFrom copies only enabled/visible flags of the template presentation; without this the shortcut
      // would stop working in modal contexts the platform action is enabled in
      setEnabledInModalContext(delegate.isEnabledInModalContext());
    }

    @Override
    public void update(@NotNull AnActionEvent e) {
      super.update(e);
      Presentation presentation = e.getPresentation();
      if (!presentation.isEnabled()) {
        return;
      }
      FileEditor fileEditor = e.getData(PlatformCoreDataKeys.FILE_EDITOR);
      if (fileEditor == null || fileEditor.getStructureViewBuilder() == null) {
        presentation.setEnabled(false);
      }
    }
  }
}
