package jetbrains.mps.agents.mcp.tools.unit

import jetbrains.mps.agents.mcp.tools.common.collapseRepeatedWarnings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

/** Unit tests for [collapseRepeatedWarnings] (study D273). */
class CollapseRepeatedWarningsTest {

    private fun shortName(name: String, path: String, fqn: String = "a.structure.$name") =
        "Short concept name '$name' at $path resolved to '$fqn'; prefer the fully qualified name."

    @Test
    fun `a list without a repeated short name is returned as it is`() {
        val warnings = listOf(shortName("A", "$"), shortName("B", "$.children[0].nodes[0]"), "other")
        assertSame(warnings, collapseRepeatedWarnings(warnings))
    }

    @Test
    fun `repeats of one short name fold into the first with a count, other warnings keep their place`() {
        val warnings = listOf(
            shortName("Root", "$"),
            shortName("Item", "$.children[0].nodes[0]"),
            "Reference 'X.y' did not resolve; stored it unresolved",
            shortName("Item", "$.children[0].nodes[1]"),
            shortName("Opt", "$.children[1].nodes[0]"),
            shortName("Item", "$.children[0].nodes[2]"),
            shortName("Opt", "$.children[1].nodes[1]"),
        )
        assertEquals(
            listOf(
                shortName("Root", "$"),
                "Short concept name 'Item' at $.children[0].nodes[0] and 2 more places resolved to 'a.structure.Item'; prefer the fully qualified name.",
                "Reference 'X.y' did not resolve; stored it unresolved",
                "Short concept name 'Opt' at $.children[1].nodes[0] and 1 more place resolved to 'a.structure.Opt'; prefer the fully qualified name.",
            ),
            collapseRepeatedWarnings(warnings),
        )
    }

    @Test
    fun `one short name resolved to two concepts stays two lines`() {
        val warnings = listOf(shortName("Item", "$", "a.structure.Item"), shortName("Item", "$.x", "b.structure.Item"))
        assertSame(warnings, collapseRepeatedWarnings(warnings))
    }

    @Test
    fun `identical warnings that are not short-name warnings are kept`() {
        val warnings = listOf("same", "same")
        assertSame(warnings, collapseRepeatedWarnings(warnings))
    }

    @Test
    fun `a short-name warning without a path is kept even when repeated`() {
        val pathless = "Short concept name 'Item' resolved to 'a.structure.Item'; prefer the fully qualified name."
        val warnings = listOf(pathless, pathless)
        assertSame(warnings, collapseRepeatedWarnings(warnings))
    }
}
