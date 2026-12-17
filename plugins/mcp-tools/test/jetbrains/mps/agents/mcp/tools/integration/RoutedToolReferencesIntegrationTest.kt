package jetbrains.mps.agents.mcp.tools.integration

import com.intellij.mcpserver.McpTool
import com.intellij.mcpserver.McpToolFilterProvider
import com.intellij.mcpserver.McpToolset
import com.intellij.mcpserver.settings.McpToolDisallowListSettings
import com.intellij.util.execution.ParametersListUtil
import jetbrains.mps.agents.mcp.tools.MPSToolGuideMcpToolset
import jetbrains.mps.agents.mcp.tools.common.RoutedToolReferences
import jetbrains.mps.agents.mcp.tools.unit.RouterModeExamples
import jetbrains.mps.agents.mcp.tools.unit.SkillCatalogCheckout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.io.path.readText

/**
 * Router-mode guidance against the descriptors the MCP host publishes for the MPS tools (MPS-40632): which MPS tool is
 * listed directly, the references `mps_mcp_list_tools` hands out, and the flags of the worked examples in `router-mode.md`.
 *
 * The test application does not load the MCP server plugin, so `McpServerService` is unavailable here: the listing is
 * checked through the platform's own filter context, and only a live Air session proves it end to end.
 */
class RoutedToolReferencesIntegrationTest : McpIntegrationTestBase() {

    /** Every toolset `META-INF/plugin.xml` registers, by tool name. */
    private val mpsTools: Map<String, McpTool> by lazy {
        val descriptor = SkillCatalogCheckout.root().resolve("plugins/mcp-tools/META-INF/plugin.xml").readText()
        Regex("""<mcpServer\.mcpToolset implementation="([^"]+)"""").findAll(descriptor)
            .flatMap { publishedTools(Class.forName(it.groupValues[1]).getDeclaredConstructor().newInstance() as McpToolset) }
            .associateBy { it.descriptor.name }
    }

    @Test
    fun `a reference file marks the parameters an MPS tool requires in its description`() {
        val text = RoutedToolReferences.render(mpsTools.getValue("mps_mcp_print_node"))
        assertTrue(text, Regex("- `--nodeReference` \\(string, required\\): Required\\.").containsMatchIn(text))
        assertTrue(text, text.contains("- `--deep` (boolean, optional)"))
        assertFalse(text, text.contains("--projectPath"))
    }

    @Test
    fun `only mps_mcp_list_tools is listed directly, every other MPS tool stays behind the router`() {
        val context = McpToolFilterProvider.McpToolFilterContext(mpsTools.values)
        assertEquals(setOf(MPSToolGuideMcpToolset.TOOL_NAME), context.onTools.map { it.descriptor.name }.toSet())
        assertEquals(mpsTools.keys - MPSToolGuideMcpToolset.TOOL_NAME, context.routerOnlyTools.map { it.descriptor.name }.toSet())
        val listTools = mpsTools.getValue(MPSToolGuideMcpToolset.TOOL_NAME)
        assertFalse(
            "without a saved state the tool must default to direct exposure",
            McpToolDisallowListSettings.ToolState.defaultFor(listTools).routerOnly,
        )
    }

    @Test
    fun `every MPS tool has a one-line summary that starts its description`() {
        for (tool in mpsTools.values) {
            val summary = RoutedToolReferences.summary(tool)
            assertTrue("${tool.descriptor.name} has no one-line summary: '$summary'", summary.isNotBlank() && !summary.contains('\n'))
        }
        val summary = RoutedToolReferences.summary(mpsTools.getValue("mps_mcp_print_node"))
        val firstParagraph = mpsTools.getValue("mps_mcp_print_node").descriptor.description.trimIndent().trim()
            .split(Regex("\n\\s*\n")).first().replace(Regex("\\s+"), " ").trim()
        assertTrue("$summary is not the start of: $firstParagraph", summary.length <= 202 && summary.isNotBlank() &&
            firstParagraph.startsWith(summary.removeSuffix(" …")))
    }

    @Test
    fun `every flag of a router mode example is a parameter of its tool`() {
        val commands = RouterModeExamples.commands(RouterModeExamples.reference())
        assertTrue("expected worked examples in router-mode.md", commands.isNotEmpty())
        for (command in commands) {
            val parts = ParametersListUtil.parse(command, false, true)
            val tool = mpsTools[parts.first()]
            assertNotNull("no such MPS tool: $command", tool)
            val parameters = tool!!.descriptor.inputSchema.propertiesSchema.keys - "projectPath"
            for (flag in parts.drop(1).chunked(2).map { it.first() }) {
                assertTrue("$flag is not a parameter of ${parts.first()}: $parameters", flag.removePrefix("--") in parameters)
            }
        }
    }
}
