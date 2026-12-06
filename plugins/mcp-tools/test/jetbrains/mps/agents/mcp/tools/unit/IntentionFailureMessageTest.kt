package jetbrains.mps.agents.mcp.tools.unit

import jetbrains.mps.agents.mcp.tools.*

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for [MPSIntentionsMcpToolset.intentionFailureMessage], the error of an intention whose
 * `execute` threw (D251). No bundled intention throws on demand in a fixture, so the message is
 * checked here on built exceptions.
 */
class IntentionFailureMessageTest {

    private val toolset = MPSIntentionsMcpToolset()

    private val editorHint = "open editor UI"

    /** An exception whose top frame is [className].[method]. */
    private fun thrownIn(className: String, method: String, exception: Exception): Exception =
        exception.apply { stackTrace = arrayOf(StackTraceElement(className, method, "X.java", 42)) }

    @Test
    fun `an Enhancement Script updater failure names the throwing frame and gets no editor hint`() {
        val npe = thrownIn(
            "my.lang.scripts.UpperCaseSerial_MigrationScript\$1", "execute",
            NullPointerException("Cannot invoke \"String.toUpperCase()\" because the return value is null"),
        )
        val message = toolset.intentionFailureMessage(
            "my.lang.scripts.UpperCaseSerial_MigrationScript\$1", "MIGRATION", "r:abc(my.lang.scripts)/1", npe,
        )
        assertFalse("a MIGRATION intention needs no editor: $message", message.contains(editorHint))
        assertTrue("the cause stays first: $message", message.contains("Cannot invoke \"String.toUpperCase()\""))
        assertTrue("names where it was thrown: $message", message.contains("UpperCaseSerial_MigrationScript\$1.execute:42"))
        assertTrue("points at the declaration: $message", message.contains("r:abc(my.lang.scripts)/1"))
        assertTrue("keeps the partial-write note: $message", message.contains("partially modified"))
    }

    @Test
    fun `a MIGRATION intention gets no editor hint even when the message names the editor API`() {
        val npe = thrownIn("my.Intention", "execute", NullPointerException("EditorContext.getSelectedCell() is null"))
        assertFalse(toolset.intentionFailureMessage("id", "MIGRATION", null, npe).contains(editorHint))
    }

    @Test
    fun `a failure in code the intention calls gets no editor hint`() {
        // The walk's MakeUndirect failure: a @NotNull check in a runtime utility.
        val iae = thrownIn(
            "jetbrains.mps.lang.migration.runtime.base.NodeReferenceUtil", "makeReflection",
            IllegalArgumentException("Argument for @NotNull parameter 'targetNode' must not be null"),
        )
        val message = toolset.intentionFailureMessage("MakeUndirect_Intention", "NORMAL", null, iae)
        assertFalse(message, message.contains(editorHint))
        assertTrue(message, message.contains("NodeReferenceUtil.makeReflection:42"))
        assertFalse("no declaration, no pointer to one: $message", message.contains("mps_mcp_print_node"))
    }

    @Test
    fun `a failure thrown in editor code keeps the editor hint`() {
        val npe = thrownIn("jetbrains.mps.nodeEditor.EditorComponent", "getSelectedCell", NullPointerException())
        val message = toolset.intentionFailureMessage("id", "NORMAL", null, npe)
        assertTrue(message, message.contains(editorHint))
        assertTrue("falls back to the class name without a message: $message", message.contains("NullPointerException"))
    }

    @Test
    fun `a message naming the editor API keeps the editor hint`() {
        val npe = thrownIn(
            "my.Intention", "execute",
            NullPointerException("Cannot invoke \"EditorCell.getX()\" because the return value of \"EditorContext.getSelectedCell()\" is null"),
        )
        assertTrue(toolset.intentionFailureMessage("id", "NORMAL", null, npe).contains(editorHint))
    }

    @Test
    fun `a HeadlessException anywhere in the cause chain keeps the editor hint`() {
        val wrapped = thrownIn("my.Intention", "execute", RuntimeException("wrapped", java.awt.HeadlessException()))
        assertTrue(toolset.intentionFailureMessage("id", "NORMAL", null, wrapped).contains(editorHint))
    }

    @Test
    fun `a cause chain that loops back terminates`() {
        val a = RuntimeException("a")
        val b = RuntimeException("b", a)
        a.initCause(b)
        assertTrue(toolset.intentionFailureMessage("id", "NORMAL", null, a).startsWith("Failed to execute intention 'id': a."))
    }
}
