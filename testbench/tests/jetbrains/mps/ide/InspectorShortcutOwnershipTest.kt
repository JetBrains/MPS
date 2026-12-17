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

import com.intellij.openapi.actionSystem.ActionStub
import com.intellij.openapi.actionSystem.EmptyAction
import com.intellij.openapi.actionSystem.KeyboardShortcut
import com.intellij.openapi.actionSystem.Presentation
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.extensions.DefaultPluginDescriptor
import com.intellij.openapi.keymap.Keymap
import com.intellij.openapi.keymap.KeymapManager
import com.intellij.openapi.project.DumbService
import jetbrains.mps.ide.tools.ToolShortcutClaims
import jetbrains.mps.project.MPSProject
import jetbrains.mps.tool.environment.Environment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import javax.swing.KeyStroke

/**
 * MPS-40483: the Inspector owns Alt+2 / Cmd+2. Another plugin's tool window bound to the same keystroke (Air's Agent
 * Sessions, which takes the key only from Bookmarks) used to compete with it, and so did the platform's Bookmarks tool
 * window. The Inspector now claims its keystroke from other tool-window activation actions while it is registered
 * (see `BaseTool.claimsShortcutsExclusively()` and [ToolShortcutClaims]).
 */
class InspectorShortcutOwnershipTest : ModuleInProjectTest() {
  private lateinit var env: Environment

  override fun setEnvironment(env: Environment) {
    super.setEnvironment(env)
    this.env = env
  }

  @Test
  fun inspectorOwnsItsKeystroke() {
    awaitInspectorShortcut()
    assertInspectorOwnsItsKeystroke()
  }

  /**
   * The tools of a closing project unregister while the platform still lists that project as open, so a check of the
   * open projects cannot tell that other projects remain. Closing one of two projects used to strip the Inspector's
   * keystroke from the one left open.
   */
  @Test
  fun closingAnotherProjectKeepsTheKeystroke() {
    awaitInspectorShortcut()
    val registrations = onEdt { ToolShortcutClaims.getInstance().getRegistrationCount(INSPECTOR_ID) }
    assertTrue("The Inspector of the test project is not counted as registered", registrations >= 1)

    val second = env.createEmptyProject() as MPSProject
    try {
      // Without this, the second project could close before its Inspector registered, and the test would prove nothing.
      awaitCondition("the Inspector of a second project registers") {
        ToolShortcutClaims.getInstance().getRegistrationCount(INSPECTOR_ID) == registrations + 1
      }
    } finally {
      DumbService.getInstance(second.project).waitForSmartMode()
      env.closeProject(second)
      env.flushAllEvents()
    }

    assertEquals(registrations, onEdt { ToolShortcutClaims.getInstance().getRegistrationCount(INSPECTOR_ID) })
    assertInspectorOwnsItsKeystroke()
  }

  @Test
  fun claimTakesKeystrokeFromToolWindowsOnlyAndReleaseRestoresIt() = onEdt {
    val keymaps = bundledKeymaps()
    val stroke = freeKeystroke(keymaps.values)
    val shortcut = KeyboardShortcut(stroke, null)
    val default = keymaps.getValue(KeymapManager.DEFAULT_IDEA_KEYMAP)
    // A keymap derived from $default: it inherits the $default probe and gets one of its own.
    val mac = keymaps[KeymapManager.MAC_OS_X_KEYMAP]
    val probeIds = listOf(INHERITED_PROBE_ID, OWN_PROBE_ID, NOT_A_TOOL_WINDOW_ID)
    val claims = ToolShortcutClaims(ToolShortcutClaims::isToolWindowActivation)
    try {
      default.addShortcut(INHERITED_PROBE_ID, shortcut)
      default.addShortcut(NOT_A_TOOL_WINDOW_ID, shortcut)
      mac?.addShortcut(OWN_PROBE_ID, shortcut)
      val before = snapshot(keymaps.values, probeIds)

      claims.claim(PROBE_TOOL_ID, OWNER_ID, keymaps.values.associateWith { stroke })

      for (keymap in keymaps.values) {
        val holders = keymap.getActionIdList(shortcut)
        assertFalse("${keymap.name}: the tool window probe kept $stroke", INHERITED_PROBE_ID in holders)
        assertFalse("${keymap.name}: the own tool window probe kept $stroke", OWN_PROBE_ID in holders)
        assertTrue("${keymap.name}: an action that is no tool window lost $stroke", NOT_A_TOOL_WINDOW_ID in holders)
      }

      // claiming again, as another project's instance does, takes nothing more and does not break the release
      claims.claim(PROBE_TOOL_ID, OWNER_ID, keymaps.values.associateWith { stroke })
      claims.release(PROBE_TOOL_ID)

      assertEquals(before, snapshot(keymaps.values, probeIds))
    } finally {
      claims.release(PROBE_TOOL_ID)
      // parents first, so that the derived keymaps have nothing left to inherit and keep no entries of their own
      for (keymap in keymaps.values) {
        probeIds.forEach { keymap.removeAllActionShortcuts(it) }
      }
    }
  }

  @Test
  fun registrationsAreCountedPerTool() {
    val claims = ToolShortcutClaims { false }
    claims.registered(PROBE_TOOL_ID)
    claims.registered(PROBE_TOOL_ID)
    claims.registered(OWNER_ID)
    assertFalse("The first of two registrations was taken for the last", claims.unregistered(PROBE_TOOL_ID))
    assertEquals(1, claims.getRegistrationCount(PROBE_TOOL_ID))
    assertTrue("The last registration was not recognized", claims.unregistered(PROBE_TOOL_ID))
    assertEquals(0, claims.getRegistrationCount(PROBE_TOOL_ID))
    assertTrue("An unbalanced unregistration must not count below zero", claims.unregistered(PROBE_TOOL_ID))
    assertEquals(0, claims.getRegistrationCount(PROBE_TOOL_ID))
    assertEquals(1, claims.getRegistrationCount(OWNER_ID))
  }

  @Test
  fun toolWindowActivationIsRecognizedBeforeTheActionLoads() {
    val plugin = DefaultPluginDescriptor("MPS-40483.test")
    fun stub(id: String) = ActionStub("some.Action", id, plugin, null, null) { Presentation() }

    // Air's action is an ActionStub until its tool window registers, and its tool window id contains a dot.
    assertTrue(ToolShortcutClaims.isToolWindowActivation(AIR_ACTION_ID, stub(AIR_ACTION_ID)))
    assertTrue(ToolShortcutClaims.isToolWindowActivation(BOOKMARKS_ACTION_ID, null))
    assertFalse(ToolShortcutClaims.isToolWindowActivation("FileChooser.GotoProject", null))
    assertFalse(ToolShortcutClaims.isToolWindowActivation("FileChooser.GotoProject", stub("FileChooser.GotoProject")))
    assertFalse("A loaded action decides by its class, not by its id",
                ToolShortcutClaims.isToolWindowActivation(AIR_ACTION_ID, EmptyAction()))
  }

  private fun awaitInspectorShortcut() {
    awaitCondition("the Inspector registers its activation shortcut") {
      val keymap = KeymapManager.getInstance().getKeymap(KeymapManager.DEFAULT_IDEA_KEYMAP)
      keymap != null && KeyboardShortcut(KeyStroke.getKeyStroke("alt 2"), null) in keymap.getShortcuts(INSPECTOR_ACTION_ID)
    }
  }

  private fun assertInspectorOwnsItsKeystroke() = onEdt {
    val checked = mutableListOf<String>()
    val competing = mutableListOf<String>()
    for ((keymapName, keystroke) in INSPECTOR_KEYSTROKES) {
      // A bundled macOS keymap is not loaded on a non-macOS host unless the application runs headless.
      val keymap = KeymapManager.getInstance().getKeymap(keymapName) ?: continue
      checked.add(keymapName)
      val shortcut = KeyboardShortcut(KeyStroke.getKeyStroke(keystroke), null)
      assertTrue("$keymapName: the Inspector does not hold $keystroke", shortcut in keymap.getShortcuts(INSPECTOR_ACTION_ID))
      keymap.getActionIdList(shortcut)
        .filter { it != INSPECTOR_ACTION_ID }
        // getActionIdList() also lists chords starting with the keystroke
        .filter { id -> keymap.getShortcuts(id).any { it == shortcut } }
        .filter { ToolShortcutClaims.isToolWindowActivation(it) }
        .forEach { competing.add("$keymapName / $keystroke: $it") }
    }
    assertTrue("No keymap was available to check, the test asserted nothing", checked.isNotEmpty())
    assertEquals("Tool windows compete for the Inspector's keystroke (MPS-40483)", emptyList<String>(), competing)
  }

  private fun bundledKeymaps(): Map<String, Keymap> {
    // parents first: $default is the parent of both macOS keymaps
    val keymaps = linkedMapOf<String, Keymap>()
    for (name in listOf(KeymapManager.DEFAULT_IDEA_KEYMAP, KeymapManager.MAC_OS_X_KEYMAP, KeymapManager.MAC_OS_X_10_5_PLUS_KEYMAP)) {
      KeymapManager.getInstance().getKeymap(name)?.let { keymaps[name] = it }
    }
    assertNotNull("The ${KeymapManager.DEFAULT_IDEA_KEYMAP} keymap is not available", keymaps[KeymapManager.DEFAULT_IDEA_KEYMAP])
    return keymaps
  }

  /**
   * A keystroke nothing is bound to. Without ctrl or meta, it reads the same in the macOS keymaps, which swap those two
   * in what they inherit from `$default`.
   */
  private fun freeKeystroke(keymaps: Collection<Keymap>): KeyStroke {
    for (key in 13..24) {
      val stroke = KeyStroke.getKeyStroke("shift alt F$key")
      if (keymaps.all { it.getActionIdList(KeyboardShortcut(stroke, null)).isEmpty() }) {
        return stroke
      }
    }
    fail("No free keystroke among shift alt F13..F24 to probe with")
    throw IllegalStateException()
  }

  private fun snapshot(keymaps: Collection<Keymap>, actionIds: List<String>): Map<String, List<String>> =
    keymaps.flatMap { keymap -> actionIds.map { id -> "${keymap.name} / $id" to keymap.getShortcuts(id).map { it.toString() } } }.toMap()

  private fun awaitCondition(what: String, condition: () -> Boolean) {
    val deadline = System.currentTimeMillis() + TIMEOUT_MS
    while (!onEdt(condition)) {
      if (System.currentTimeMillis() > deadline) {
        fail("Timed out waiting until $what")
      }
      Thread.sleep(50)
    }
  }

  private fun <T> onEdt(action: () -> T): T {
    var result: Result<T>? = null
    ApplicationManager.getApplication().invokeAndWait { result = runCatching(action) }
    return result!!.getOrThrow()
  }

  companion object {
    private const val TIMEOUT_MS = 60_000L
    private const val INSPECTOR_ID = "Inspector"
    /** `ActivateToolWindowAction.Manager.getActionIdForToolWindow` of the Inspector and Bookmarks tool windows. */
    private const val INSPECTOR_ACTION_ID = "ActivateInspectorToolWindow"
    private const val BOOKMARKS_ACTION_ID = "ActivateBookmarksToolWindow"
    private const val AIR_ACTION_ID = "Activateair.threadsToolWindow"

    private const val PROBE_TOOL_ID = "MPS-40483 probe tool"
    private const val OWNER_ID = "ActivateMps40483OwnerToolWindow"
    private const val INHERITED_PROBE_ID = "ActivateMps40483InheritedProbeToolWindow"
    private const val OWN_PROBE_ID = "ActivateMps40483OwnProbeToolWindow"
    private const val NOT_A_TOOL_WINDOW_ID = "Mps40483.NotAToolWindow"

    private val INSPECTOR_KEYSTROKES = listOf(
      KeymapManager.DEFAULT_IDEA_KEYMAP to "alt 2",
      KeymapManager.MAC_OS_X_KEYMAP to "meta 2",
      KeymapManager.MAC_OS_X_10_5_PLUS_KEYMAP to "meta 2",
    )
  }
}
