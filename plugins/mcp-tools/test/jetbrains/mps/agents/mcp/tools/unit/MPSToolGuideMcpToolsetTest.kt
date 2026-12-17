package jetbrains.mps.agents.mcp.tools.unit

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.intellij.mcpserver.McpTool
import com.intellij.mcpserver.McpToolCallResult
import com.intellij.mcpserver.McpToolCategory
import com.intellij.mcpserver.McpSessionInvocationMode
import com.intellij.mcpserver.McpToolDescriptor
import com.intellij.mcpserver.McpToolFilter
import com.intellij.mcpserver.McpToolInvocationMode
import com.intellij.mcpserver.McpToolSchema
import com.intellij.mcpserver.annotations.McpDescription
import com.intellij.mcpserver.impl.McpServerService
import com.intellij.util.execution.ParametersListUtil
import jetbrains.mps.agents.mcp.tools.MPSInitMcpToolset
import jetbrains.mps.agents.mcp.tools.MPSToolGuideMcpToolset
import jetbrains.mps.agents.mcp.tools.MPSToolGuideMcpToolset.ToolPasses
import jetbrains.mps.agents.mcp.tools.common.RoutedToolReferences
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.isRegularFile
import kotlin.io.path.readText
import kotlinx.serialization.json.JsonObject as KJsonObject

/**
 * `mps_mcp_list_tools` is the entry point for agents in router-mode sessions such as JetBrains Air, which list only
 * `execute_tool` and the tools of always-included toolsets (MPS-40632).
 */
class MPSToolGuideMcpToolsetTest {

    @get:Rule
    val temp = TemporaryFolder()

    private val guide = MPSToolGuideMcpToolset::class.java.getMethod(
        MPSToolGuideMcpToolset.TOOL_NAME, String::class.java, kotlin.coroutines.Continuation::class.java,
    )

    @Test
    fun `the toolset is always included and holds the one entry tool`() {
        assertTrue(MPSToolGuideMcpToolset().alwaysIncluded())
        val tools = MPSToolGuideMcpToolset::class.java.declaredMethods
            .filter { it.isAnnotationPresent(com.intellij.mcpserver.annotations.McpTool::class.java) }.map { it.name }
        assertEquals(listOf(MPSToolGuideMcpToolset.TOOL_NAME), tools)
    }

    /** Junie's capability filter sees only about the first 225 characters of a tool description. */
    @Test
    fun `the description starts with the selection cue`() {
        val description = guide.getAnnotation(McpDescription::class.java).description.trimIndent().replace(Regex("\\s+"), " ").trim()
        val cue = description.take(225)
        assertTrue(cue, cue.contains("JetBrains MPS") && cue.contains("MPS is connected") && cue.contains("`execute_tool`"))
    }

    @Test
    fun `a router session gets the call form, the rules and a summary of every other MPS tool`() {
        val data = listTools(
            ToolPasses(
                direct = listOf(tool(MPSToolGuideMcpToolset.TOOL_NAME, "Entry."), tool("execute_tool", "Router.")),
                routed = listOf(printNodeTool(), tool("mps_mcp_list_open_projects", "Lists open projects.\n\nMore."), tool("get_file_problems", "IDEA.")),
                all = emptyList(),
            ).withAll(),
        )
        assertEquals("router", data.get("access").asString)
        assertTrue(data.get("howToCall").asString.contains("execute_tool(command=\"mps_mcp_<name>"))
        assertTrue(data.get("projectPath").asString.contains("When no schema offers it"))
        assertTrue(data.has("quoting"))
        assertTrue(data.getAsJsonArray("rules").any { it.asString.contains(".mps") })
        val tools = data.getAsJsonArray("tools").map { it.asJsonObject }
        assertEquals(listOf("mps_mcp_list_open_projects", "mps_mcp_print_node"), tools.map { it.get("name").asString })
        assertEquals("Lists open projects.", tools.first().get("summary").asString)
    }

    @Test
    fun `a direct session gets the tool names only`() {
        val all = listOf(tool(MPSToolGuideMcpToolset.TOOL_NAME, "Entry."), printNodeTool())
        val data = listTools(ToolPasses(direct = all, routed = emptyList(), all = all))
        assertEquals("direct", data.get("access").asString)
        assertFalse(data.has("quoting"))
        assertEquals(listOf("mps_mcp_print_node"), data.getAsJsonArray("tools").map { it.asString })
    }

    @Test
    fun `a session that reaches no other MPS tool is told so`() {
        val only = listOf(tool(MPSToolGuideMcpToolset.TOOL_NAME, "Entry."), tool("execute_tool", "Router."))
        val data = listTools(ToolPasses(direct = only, routed = emptyList(), all = only))
        assertEquals("none", data.get("access").asString)
        assertTrue(data.get("howToCall").asString.contains("Exposed Tools"))
    }

    @Test
    fun `an unknown session gets both call forms`() {
        val data = listTools(ToolPasses(direct = null, routed = null, all = listOf(printNodeTool())))
        assertEquals("unknown", data.get("access").asString)
        assertTrue(data.has("quoting"))
        assertEquals("mps_mcp_print_node", data.getAsJsonArray("tools").single().asJsonObject.get("name").asString)
    }

    /** Swapping the direct pass mode would make a router session answer `direct`, so the pass selection is pinned. */
    @Test
    fun `the session passes follow the session mode, the settings fallback and the platform's in-process listing`() {
        val asked = mutableListOf<McpToolInvocationMode>()
        val lister = MPSToolGuideMcpToolset.ToolLister { _, _, mode ->
            asked += mode
            listOf(tool(if (mode == McpToolInvocationMode.VIA_ROUTER) "mps_mcp_routed" else "mps_mcp_direct", "x"))
        }
        fun options(mode: McpSessionInvocationMode?) =
            McpServerService.McpSessionOptions(McpServerService.AskCommandExecutionMode.DONT_ASK, McpToolFilter.AllowAll, invocationMode = mode)

        val router = runBlocking { MPSToolGuideMcpToolset.sessionPasses(options(McpSessionInvocationMode.VIA_ROUTER), { McpSessionInvocationMode.DIRECT }, lister) }
        assertEquals(listOf(McpToolInvocationMode.DIRECT_WITH_ROUTER_ENABLED, McpToolInvocationMode.VIA_ROUTER), asked)
        assertEquals("router", MPSToolGuideMcpToolset.ToolAccess.of(router).name.lowercase())

        asked.clear()
        val direct = runBlocking { MPSToolGuideMcpToolset.sessionPasses(options(McpSessionInvocationMode.DIRECT), { McpSessionInvocationMode.VIA_ROUTER }, lister) }
        assertEquals(listOf(McpToolInvocationMode.DIRECT), asked)
        assertEquals("direct", MPSToolGuideMcpToolset.ToolAccess.of(direct).name.lowercase())

        asked.clear()
        runBlocking { MPSToolGuideMcpToolset.sessionPasses(options(null), { McpSessionInvocationMode.VIA_ROUTER }, lister) }
        assertEquals("a session without a mode uses the settings", listOf(McpToolInvocationMode.DIRECT_WITH_ROUTER_ENABLED, McpToolInvocationMode.VIA_ROUTER), asked)

        asked.clear()
        val outside = runBlocking { MPSToolGuideMcpToolset.sessionPasses(null, { McpSessionInvocationMode.VIA_ROUTER }, lister) }
        assertEquals(listOf(McpToolInvocationMode.DIRECT), asked)
        assertNull(outside.direct)

        var calls = 0
        val failing = MPSToolGuideMcpToolset.ToolLister { _, _, _ -> if (calls++ == 0) throw IllegalStateException("session gone") else listOf(printNodeTool()) }
        val fallback = runBlocking { MPSToolGuideMcpToolset.sessionPasses(options(McpSessionInvocationMode.VIA_ROUTER), { McpSessionInvocationMode.DIRECT }, failing) }
        assertNull("a failing pass falls back to an unknown session", fallback.direct)
        assertEquals(listOf("mps_mcp_print_node"), fallback.all.map { it.descriptor.name })
    }

    @Test
    fun `a failing tool source is an error, not a crash`() {
        val toolset = MPSToolGuideMcpToolset(passesSource = { error("no server") }, projectBaseSource = { null })
        val answer = JsonParser.parseString(runBlocking { toolset.mps_mcp_list_tools() }).asJsonObject
        assertFalse(answer.get("ok").asBoolean)
    }

    @Test
    fun `one tool's reference, also for a client-prefixed name, and an unknown name lists the others`() {
        val passes = ToolPasses(direct = null, routed = null, all = listOf(printNodeTool()))
        for (name in listOf("mps_mcp_print_node", "mcp__jetbrains_air_ide__mps_mcp_print_node")) {
            val answer = call(passes, name)
            assertTrue(answer.toString(), answer.get("ok").asBoolean)
            assertTrue(answer.getAsJsonObject("data").get("reference").asString.contains("- `--nodeReference` (string, required)"))
        }
        val unknown = call(passes, "mps_mcp_no_such_tool")
        assertFalse(unknown.get("ok").asBoolean)
        assertEquals("mps_mcp_print_node", unknown.getAsJsonObject("details").getAsJsonArray("enabledTools").single().asString)
    }

    @Test
    fun `the catalog state follows the discovery rule of the initializer`() {
        assertNull(MPSToolGuideMcpToolset.catalogState(null))

        val bare = temp.newFolder("bare").toPath()
        assertEquals("absent", MPSToolGuideMcpToolset.catalogState(bare)!!.get("status").asString)

        val repo = temp.newFolder("repo").toPath()
        Files.createDirectories(repo.resolve(".git"))
        val project = Files.createDirectories(repo.resolve("tools/BigProject"))
        Files.createDirectories(repo.resolve(".claude/skills/mps-tests"))
        val atRoot = MPSToolGuideMcpToolset.catalogState(project)!!
        assertEquals("present", atRoot.get("status").asString)
        assertFalse("an old catalog without router-mode.md predates router mode", atRoot.get("routerAware").asBoolean)
        assertTrue(atRoot.get("advice").asString.contains("recommend refreshing"))

        val subproject = temp.newFolder("withVcs").toPath()
        Files.createDirectories(subproject.resolve(".git"))
        val nested = Files.createDirectories(subproject.resolve("mps/project"))
        Files.createDirectories(nested.resolve(".agents/skills/mps-mcp-workflow"))
        val atProject = MPSToolGuideMcpToolset.catalogState(nested)!!
        assertEquals("a catalog only at the project base counts too", "present", atProject.get("status").asString)
        assertEquals(nested.resolve(".agents/skills").toString(), atProject.getAsJsonArray("skillsDirectories").single().asString)

        val local = temp.newFolder("local").toPath()
        Files.createDirectories(local.resolve(".agents/skills/mps-mcp-workflow/references"))
        Files.writeString(local.resolve(".agents/skills/mps-mcp-workflow/references/router-mode.md"), "# Router mode")
        val current = MPSToolGuideMcpToolset.catalogState(local)!!
        assertEquals("present", current.get("status").asString)
        assertTrue(current.get("routerAware").asBoolean)
        assertEquals(local.resolve(".agents/skills").toString(), current.getAsJsonArray("skillsDirectories").single().asString)
    }

    @Test
    fun `a reference marks required, enum and nullable parameters and leaves projectPath out`() {
        val text = RoutedToolReferences.render(printNodeTool())
        assertTrue(text, text.contains("- `--nodeReference` (string, required): Required. Persistent form of SNodeReference."))
        assertTrue(text, text.contains("- `--format` (string, optional), one of `JSON`, `AGENTIC VIEW`: Output format."))
        assertTrue(text, text.contains("- `--deep` (boolean, optional): Deep printout."))
        assertTrue(text, text.contains("- `--nodeDepth` (integer, optional)\n"))
        assertFalse(text, text.contains("--projectPath"))
        assertTrue(text, text.endsWith("## Description\n\nPrints a node.\n"))
    }

    @Test
    fun `a summary keeps the first paragraph and cuts it at a word boundary`() {
        val long = "Installs the bundled MPS skill catalog, e.g. into `.agents/skills`, " + "and more words ".repeat(20) +
            "\n\nSecond paragraph."
        val summary = RoutedToolReferences.summary(tool("mps_mcp_long", long))
        assertTrue(summary, summary.startsWith("Installs the bundled MPS skill catalog, e.g. into `.agents/skills`, and more"))
        assertTrue(summary, summary.endsWith(" …") && summary.length <= 202 && !summary.contains("Second"))
    }

    /**
     * Every `mps_mcp_*` command in the router guide goes through the router's own parser (`UniversalToolset.parseCommand`
     * uses `ParametersListUtil.parse(command, false, true)`): one tool name, then `--flag value` pairs, and every
     * value that looks like JSON is valid JSON after unquoting.
     */
    @Test
    fun `router mode examples parse with the router's quoting rules`() {
        val text = RouterModeExamples.reference()
        val commands = RouterModeExamples.commands(text)
        assertTrue("expected worked examples in router-mode.md", commands.size >= 4)
        for (command in commands) {
            val parts = ParametersListUtil.parse(command, false, true)
            assertTrue(command, parts.first().startsWith("mps_mcp_"))
            val flags = parts.drop(1)
            assertEquals("flags and values must pair up: $command -> $parts", 0, flags.size % 2)
            for ((flag, value) in flags.chunked(2).map { it[0] to it[1] }) {
                assertTrue("$flag in $command", flag.startsWith("--") && flag != "--projectPath")
                if (value.startsWith("{") || value.startsWith("[")) {
                    JsonParser.parseString(value)
                }
            }
        }
        // Quoting rule 3: an escaped single quote inside a single-quoted JSON value.
        val inline = Regex("`(--properties '[^`]*\\\\'[^`]*')`").find(text)?.groupValues?.get(1)
        assertNotNull("quoting rule 3 example is missing", inline)
        assertEquals("""[["r:…/123","name","Bob's rule"]]""", ParametersListUtil.parse(inline!!, false, true)[1])
    }

    /** Air never delivers a host skill to sessions, so no catalog text may send agents to one. */
    @Test
    fun `no catalog or template text names a host-delivered skill`() {
        val root = SkillCatalogCheckout.root()
        val files = Files.walk(SkillCatalogCheckout.blueprint()).use { stream -> stream.filter { it.isRegularFile() }.toList() } +
            listOf(root.resolve("plugins/mcp-tools/resources/jetbrains/mps/agents/mcp/templates/AGENTS_template.md"))
        val offending = files.filter { file ->
            val text = file.readText()
            text.contains("mps-mcp-router-mode") || text.contains("host-delivered")
        }
        assertTrue("these files still name a host-delivered skill: $offending", offending.isEmpty())
    }

    @Test
    fun `the plugin descriptor registers the toolset and no skill provider`() {
        val descriptor = SkillCatalogCheckout.root().resolve("plugins/mcp-tools/META-INF/plugin.xml").readText()
        assertTrue(descriptor.contains("""<mcpServer.mcpToolset implementation="${MPSToolGuideMcpToolset::class.java.name}""""))
        for (removed in listOf("bundledSkillsProvider", "intellij.mcpserver.skills", "mps.agents.mcp.router.skill.enabled")) {
            assertFalse("plugin.xml still declares $removed", descriptor.contains(removed))
        }
    }

    private fun listTools(passes: ToolPasses): JsonObject {
        val answer = call(passes, null)
        assertTrue(answer.toString(), answer.get("ok").asBoolean)
        return answer.getAsJsonObject("data")
    }

    private fun call(passes: ToolPasses, tool: String?): JsonObject {
        val toolset = MPSToolGuideMcpToolset(passesSource = { passes }, projectBaseSource = { null })
        return JsonParser.parseString(runBlocking { toolset.mps_mcp_list_tools(tool) }).asJsonObject
    }

    private fun ToolPasses.withAll(): ToolPasses =
        ToolPasses(direct, routed, (direct.orEmpty() + routed.orEmpty()).distinctBy { it.descriptor.name })

    private fun printNodeTool(): McpTool = tool(
        "mps_mcp_print_node",
        "\n        Prints a node.\n    ",
        buildJsonObject {
            putJsonObject("nodeReference") { put("type", "string"); put("description", "Required. Persistent form\n  of SNodeReference.") }
            putJsonObject("format") {
                put("type", "string")
                put("enum", JsonArray(listOf(JsonPrimitive("JSON"), JsonPrimitive("AGENTIC VIEW"))))
                put("description", "Output format.")
            }
            putJsonObject("deep") { put("type", "boolean"); put("description", "Deep printout.") }
            putJsonObject("nodeDepth") { put("type", JsonArray(listOf(JsonPrimitive("integer"), JsonPrimitive("null")))) }
            putJsonObject("projectPath") { put("type", "string") }
        },
    )

    private fun tool(name: String, description: String, properties: KJsonObject = KJsonObject(emptyMap())): McpTool =
        object : McpTool {
            override val descriptor = McpToolDescriptor(
                name = name,
                description = description,
                category = McpToolCategory("TestToolset", "test.TestToolset"),
                fullyQualifiedName = "test.TestToolset.$name",
                inputSchema = McpToolSchema(properties, emptySet(), emptyMap()),
            )

            override suspend fun call(args: KJsonObject): McpToolCallResult = error("not called")
        }
}

/** The `mps_mcp_*` commands of the worked examples in `mps-mcp-workflow/references/router-mode.md`. */
internal object RouterModeExamples {
    private const val RESOURCE = "${MPSInitMcpToolset.SKILLS_RESOURCE_PATH}/mps-mcp-workflow/references/router-mode.md"

    fun reference(): String {
        val url = checkNotNull(RouterModeExamples::class.java.classLoader.getResource(RESOURCE)) { "missing on the class path: $RESOURCE" }
        return url.readText()
    }

    /** Every line of a `text` block that is a command, also when it is wrapped as `execute_tool(command="…")`. */
    fun commands(reference: String): List<String> =
        Regex("```text\\n(.*?)\\n```", RegexOption.DOT_MATCHES_ALL).findAll(reference)
            .flatMap { it.groupValues[1].lines() }
            .map { line -> Regex("""^execute_tool\(command="(.*)"(?:, projectPath=.*)?\)$""").find(line)?.groupValues?.get(1) ?: line }
            .filter { it.startsWith("mps_mcp_") }
            .toList()
}
