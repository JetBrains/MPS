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
package jetbrains.mps.ide.tools;

import com.intellij.ide.actions.ActivateToolWindowAction;
import com.intellij.openapi.actionSystem.ActionManager;
import com.intellij.openapi.actionSystem.ActionStub;
import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.KeyboardShortcut;
import com.intellij.openapi.actionSystem.Shortcut;
import com.intellij.openapi.keymap.Keymap;
import jetbrains.mps.logging.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.VisibleForTesting;

import javax.swing.KeyStroke;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Predicate;
import java.util.regex.Pattern;

/**
 * Book-keeping behind {@link BaseTool}'s tool-window activation shortcuts: how many instances of a tool (one per open
 * project) are registered, and which foreign shortcuts a tool that {@linkplain BaseTool#claimsShortcutsExclusively()
 * claims its shortcuts exclusively} has taken away from other tool-window activation actions.
 * <p>
 * Shortcuts live in application-wide keymaps while tools are registered per project, so the shortcuts of a tool are
 * owned by all its registered instances together: they are installed and claimed with every registration and given
 * up only when the last instance unregisters. A plain count (rather than a set of instances) is kept so that a tool
 * that never unregisters (e.g. the usages view) does not keep its project reachable.
 * <p>
 * Only tool-window activation actions are evicted (see {@link #isToolWindowActivation(String, AnAction)}): another
 * plugin's tool window taking Alt/Cmd+&lt;number&gt; (MPS-40483) competes for the same slot, whereas context-local
 * actions that happen to share the keystroke (e.g. the file chooser's Cmd+2 on macOS) do not.
 * <p>
 * Not thread-safe, all methods are expected to run in EDT, as {@link BaseTool#register()} and
 * {@link BaseTool#unregister()} do.
 * <p>
 * Not an API: an implementation detail of {@link BaseTool}, public only for its tests.
 */
@VisibleForTesting
public final class ToolShortcutClaims {
  private static final Logger LOG = Logger.getLogger(ToolShortcutClaims.class);
  private static final ToolShortcutClaims INSTANCE = new ToolShortcutClaims(ToolShortcutClaims::isToolWindowActivation);

  /**
   * The id pattern of {@link ActivateToolWindowAction.Manager#getActionIdForToolWindow(String)}; tool window ids may
   * contain any characters but spaces, e.g. {@code Activateair.threadsToolWindow}.
   */
  private static final Pattern TOOL_WINDOW_ACTIVATION_ID = Pattern.compile("^Activate.+ToolWindow$");

  private final Predicate<String> myEvictable;
  private final Map<String, Integer> myRegistrations = new HashMap<>();
  private final Map<String, List<Removal>> myRemovals = new HashMap<>();

  /**
   * @param evictable tells which action ids a claim may take a keystroke away from
   */
  public ToolShortcutClaims(@NotNull Predicate<String> evictable) {
    myEvictable = evictable;
  }

  /**
   * The instance {@link BaseTool} uses.
   */
  @NotNull
  public static ToolShortcutClaims getInstance() {
    return INSTANCE;
  }

  /**
   * Whether {@code actionId} activates a tool window, as resolved by {@link ActionManager#getActionOrStub(String)}.
   */
  public static boolean isToolWindowActivation(@NotNull String actionId) {
    return isToolWindowActivation(actionId, ActionManager.getInstance().getActionOrStub(actionId));
  }

  /**
   * Whether {@code actionId} with its registered {@code action} activates a tool window. A loaded action has to be an
   * {@link ActivateToolWindowAction}. An action declared in a {@code plugin.xml} stays an {@link ActionStub} until
   * something loads it, which for another plugin's tool window happens only once its tool window is registered, and
   * an id may be bound in a keymap without any registered action at all (the platform registers activation actions
   * for tool windows lazily). In those two cases only the id can tell, so it is matched against the id pattern of
   * {@link ActivateToolWindowAction.Manager#getActionIdForToolWindow(String)}.
   */
  public static boolean isToolWindowActivation(@NotNull String actionId, @Nullable AnAction action) {
    return action instanceof ActivateToolWindowAction
           || (action == null || action instanceof ActionStub) && TOOL_WINDOW_ACTIVATION_ID.matcher(actionId).matches();
  }

  /**
   * Counts one more registered instance of the tool.
   */
  public void registered(@NotNull String toolId) {
    myRegistrations.merge(toolId, 1, Integer::sum);
  }

  /**
   * Counts one registered instance of the tool less.
   *
   * @return {@code true} when that was the last registered instance, so that the tool's shortcuts are to be given up
   */
  public boolean unregistered(@NotNull String toolId) {
    int count = getRegistrationCount(toolId);
    if (count <= 1) {
      myRegistrations.remove(toolId);
      return true;
    }
    myRegistrations.put(toolId, count - 1);
    return false;
  }

  public int getRegistrationCount(@NotNull String toolId) {
    return myRegistrations.getOrDefault(toolId, 0);
  }

  /**
   * Takes the keystroke given for each keymap away from every other evictable action bound to exactly that keystroke
   * in that keymap, and remembers what was taken for {@link #release(String)}. Bindings that merely start with the
   * keystroke are left alone. Repeated claims are fine, they only add whatever was bound since.
   *
   * @param ownActionId the action the keystrokes belong to, never evicted
   * @param strokes     keymaps with the keystroke to claim in each; parents must come before the keymaps derived from
   *                    them, so that a keymap that only inherits a binding is not given an own copy of it
   */
  public void claim(@NotNull String toolId, @NotNull String ownActionId, @NotNull Map<Keymap, KeyStroke> strokes) {
    List<Removal> removals = myRemovals.computeIfAbsent(toolId, id -> new ArrayList<>());
    for (Entry<Keymap, KeyStroke> entry : strokes.entrySet()) {
      Keymap keymap = entry.getKey();
      KeyboardShortcut claimed = new KeyboardShortcut(entry.getValue(), null);
      for (String actionId : new ArrayList<>(keymap.getActionIdList(claimed))) {
        if (actionId.equals(ownActionId) || !myEvictable.test(actionId)) {
          continue;
        }
        for (Shortcut shortcut : keymap.getShortcuts(actionId)) {
          if (claimed.equals(shortcut)) {
            keymap.removeShortcut(actionId, shortcut);
            removals.add(new Removal(keymap, actionId, shortcut));
            LOG.debug(String.format("%s took %s away from %s in keymap %s", toolId, shortcut, actionId, keymap.getName()));
          }
        }
      }
    }
    if (removals.isEmpty()) {
      myRemovals.remove(toolId);
    }
  }

  /**
   * Gives back everything {@link #claim(String, String, Map)} took for the tool, in reverse order, which restores each
   * keymap's bindings, including those it inherits. An action with several shortcuts may get the given back one
   * appended at another position.
   */
  public void release(@NotNull String toolId) {
    List<Removal> removals = myRemovals.remove(toolId);
    if (removals == null) {
      return;
    }
    for (int i = removals.size() - 1; i >= 0; i--) {
      Removal removal = removals.get(i);
      removal.keymap().addShortcut(removal.actionId(), removal.shortcut());
      LOG.debug(String.format("%s gave %s back to %s in keymap %s", toolId, removal.shortcut(), removal.actionId(), removal.keymap().getName()));
    }
  }

  private record Removal(@NotNull Keymap keymap, @NotNull String actionId, @NotNull Shortcut shortcut) {
  }
}
