package jetbrains.mps.agents.mcp.tools.unit

import jetbrains.mps.agents.mcp.tools.*

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for [MPSIntentionsMcpToolset.intentionFailureMessage], the error of an intention whose
 * `execute` threw (D251). No bundled intention throws on demand in a fixture, so the message is
 * checked here on built exceptions with built stack traces.
 */
class IntentionFailureMessageTest {

    private val toolset = MPSIntentionsMcpToolset()

    private val editorHint = "open editor UI"

    private fun frame(className: String, method: String, line: Int = 42) = StackTraceElement(className, method, "X.java", line)

    /** [exception] with the given frames, top first. */
    private fun <T : Throwable> T.at(vararg frames: StackTraceElement): T = apply { stackTrace = arrayOf(*frames) }

    private fun message(e: Throwable, kind: String? = "NORMAL", declaration: String? = null, classes: List<String> = emptyList()) =
        toolset.intentionFailureMessage("my.Intention", kind, declaration, classes, e)

    @Test
    fun `an Enhancement Script updater failure names the throwing frame and gets no editor hint`() {
        val script = "my.lang.scripts.UpperCaseSerial_MigrationScript\$1"
        val npe = NullPointerException("Cannot invoke \"String.toUpperCase()\" because the return value is null")
            .at(frame(script, "execute"))
        val text = toolset.intentionFailureMessage(script, "MIGRATION", "r:abc(my.lang.scripts)/1", listOf("x.Adapter", script), npe)
        assertFalse("a MIGRATION intention needs no editor: $text", text.contains(editorHint))
        assertTrue("the cause stays first: $text", text.contains("Cannot invoke \"String.toUpperCase()\""))
        assertTrue("names where it was thrown: $text", text.contains("Thrown at $script.execute:42."))
        assertFalse("the throwing frame is the intention's own, not repeated: $text", text.contains("called from"))
        assertTrue("points at the declaration: $text", text.contains("r:abc(my.lang.scripts)/1"))
        assertTrue("keeps the partial-write note: $text", text.contains("partially modified"))
    }

    @Test
    fun `a MIGRATION intention gets no editor hint even when the message names the editor API`() {
        val npe = NullPointerException("EditorContext.getSelectedCell() is null").at(frame("my.Intention", "execute"))
        assertFalse(message(npe, kind = "MIGRATION").contains(editorHint))
    }

    @Test
    fun `a NotNull check skips the reporting frame and names the intention frame that passed null`() {
        // The walk's MakeUndirect failure: IntelliJ's @NotNull instrumentation in a runtime utility.
        val util = "jetbrains.mps.lang.migration.runtime.base.NodeReferenceUtil"
        val intention = "jetbrains.mps.lang.migration.intentions.MakeUndirect_Intention"
        val iae = IllegalArgumentException("Argument for @NotNull parameter 'targetNode' must not be null").at(
            frame(util, "\$\$\$reportNull\$\$\$0", -1),
            frame(util, "makeReflection", 57),
            frame("$intention\$IntentionImplementation", "execute", 88),
        )
        val text = message(iae, classes = listOf("$intention\$IntentionImplementation", intention))
        assertFalse(text, text.contains(editorHint))
        assertTrue("the null-check frame is skipped: $text", text.contains("Thrown at $util.makeReflection:57"))
        assertFalse(text, text.contains("reportNull"))
        assertTrue("the intention's own frame is named: $text", text.contains("called from the intention at $intention\$IntentionImplementation.execute:88"))
        assertFalse("no declaration, no pointer to one: $text", text.contains("mps_mcp_print_node"))
    }

    @Test
    fun `a NotNull check inside the intention class is skipped for the intention frame too`() {
        val impl = "x.My_Intention\$IntentionImplementation"
        val iae = IllegalArgumentException("Argument for @NotNull parameter 'n' must not be null").at(
            frame(impl, "\$\$\$reportNull\$\$\$0", -1),
            frame(impl, "helper", 30),
            frame(impl, "execute", 20),
        )
        val text = message(iae, classes = listOf(impl))
        assertTrue(text, text.contains("Thrown at $impl.helper:30. "))
        assertFalse(text, text.contains("reportNull"))
        assertFalse("the throwing frame is the intention's own: $text", text.contains("called from"))
    }

    @Test
    fun `a root cause without a stack trace still names the intention frame cleanly`() {
        val root = NullPointerException("fast throw").at()
        val wrapper = RuntimeException("wrapped", root).at(frame("x.My_Intention", "execute", 5))
        val text = message(wrapper, classes = listOf("x.My_Intention"))
        assertTrue(text, text.contains("(caused by NullPointerException: fast throw). Called from the intention at x.My_Intention.execute:5. The intention's own code"))
        assertFalse(text, text.contains(". ,"))
    }

    @Test
    fun `a wrapper whose message is the cause does not repeat it`() {
        val root = IllegalStateException("boom").at(frame("my.Intention", "execute"))
        val wrapper = RuntimeException(root).at(frame("my.Caller", "run"))
        val text = message(wrapper)
        assertFalse(text, text.contains("caused by"))
        assertTrue(text, text.contains("java.lang.IllegalStateException: boom"))
    }

    @Test
    fun `a frame without a line number prints no line`() {
        val npe = NullPointerException("x").at(frame("my.Native", "call", -2))
        val text = message(npe)
        assertTrue(text, text.contains("Thrown at my.Native.call."))
    }

    @Test
    fun `a wrapped exception names its root cause`() {
        val root = NullPointerException("Cannot read field \"x\"").at(frame("my.Intention", "execute"))
        val wrapper = java.lang.reflect.InvocationTargetException(root).at(frame("java.lang.reflect.Method", "invoke"))
        val text = message(wrapper)
        assertTrue("the wrapper has no message, the root cause's text is kept: $text", text.contains("(caused by NullPointerException: Cannot read field \"x\")"))
        assertTrue("the frame is the root cause's: $text", text.contains("Thrown at my.Intention.execute:42"))
    }

    @Test
    fun `a failure thrown in editor code keeps the editor hint and still names the frame and declaration`() {
        val npe = NullPointerException().at(frame("jetbrains.mps.nodeEditor.EditorComponent", "getSelectedCell"))
        val text = message(npe, declaration = "r:d(x.intentions)/2")
        assertTrue(text, text.contains(editorHint))
        assertTrue("falls back to the class name without a message: $text", text.contains("NullPointerException"))
        assertTrue(text, text.contains("Thrown at jetbrains.mps.nodeEditor.EditorComponent.getSelectedCell:42"))
        assertTrue(text, text.contains("r:d(x.intentions)/2"))
    }

    @Test
    fun `a helpful NPE naming the editor API keeps the editor hint`() {
        val npe = NullPointerException(
            "Cannot invoke \"jetbrains.mps.openapi.editor.cells.EditorCell.getX()\" because the return value of " +
                "\"jetbrains.mps.openapi.editor.EditorContext.getSelectedCell()\" is null",
        ).at(frame("my.Intention", "execute"))
        assertTrue(message(npe).contains(editorHint))
    }

    @Test
    fun `lang editor concept names in a message do not count as the editor API`() {
        val e = IllegalStateException("no EditorCellModel_Constant in EditorComponentDeclaration of ConceptEditorContextHints")
            .at(frame("my.Intention", "execute"))
        assertFalse(message(e).contains(editorHint))
    }

    @Test
    fun `intention runtime code in jetbrains_mps_editor is not editor code`() {
        val e = IllegalStateException("x").at(frame("jetbrains.mps.editor.intentions.NodeTransformerBasedIntentionFactory", "execute"))
        assertFalse(message(e).contains(editorHint))
    }

    @Test
    fun `a HeadlessException anywhere in the cause chain keeps the editor hint`() {
        val wrapped = RuntimeException("wrapped", java.awt.HeadlessException()).at(frame("my.Intention", "execute"))
        assertTrue(message(wrapped).contains(editorHint))
    }

    @Test
    fun `a cause chain that loops back terminates`() {
        val a = RuntimeException("a")
        val b = RuntimeException("b", a)
        a.initCause(b)
        val text = message(a)
        assertTrue(text, text.startsWith("Failed to execute intention 'my.Intention': a"))
        assertTrue("the loop is cut at the first repeat, so b is the root cause: $text", text.contains("(caused by RuntimeException: b)"))
    }

    @Test
    fun `an unknown kind is treated like a normal intention`() {
        val npe = NullPointerException().at(frame("javax.swing.JComponent", "paint"))
        assertTrue(message(npe, kind = null).contains(editorHint))
    }
}
