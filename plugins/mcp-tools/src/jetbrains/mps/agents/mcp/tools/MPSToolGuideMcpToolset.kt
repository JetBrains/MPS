package jetbrains.mps.agents.mcp.tools

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.intellij.mcpserver.McpSessionInvocationMode
import com.intellij.mcpserver.McpTool
import com.intellij.mcpserver.McpToolFilter
import com.intellij.mcpserver.McpToolInvocationMode
import com.intellij.mcpserver.annotations.McpDescription
import com.intellij.mcpserver.annotations.McpTool as McpToolAnnotation
import com.intellij.mcpserver.impl.McpServerService
import com.intellij.mcpserver.mcpCallInfoOrNull
import com.intellij.mcpserver.projectOrNull
import com.intellij.mcpserver.settings.McpToolFilterSettings
import jetbrains.mps.agents.mcp.tools.common.AbstractOps
import jetbrains.mps.agents.mcp.tools.common.RoutedToolReferences
import jetbrains.mps.agents.mcp.tools.config.AgentConfigRootResolver
import jetbrains.mps.agents.mcp.tools.logging.McpCallOutcomes
import kotlinx.coroutines.currentCoroutineContext
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.coroutines.cancellation.CancellationException
import kotlin.io.path.isDirectory
import kotlin.io.path.name

/**
 * The entry point for agents in sessions that do not list the MPS tools (MPS-40632).
 *
 * JetBrains Air opens IDE MCP sessions in router mode: the session lists `execute_tool`, and every MPS tool is reachable
 * only through it. This toolset is [alwaysIncluded], so its one tool is listed directly in such sessions too. Its name
 * tells the agent that MPS is connected, and its result says how to call the other tools, lists them and gives each
 * tool's parameters, which a router session shows nowhere else.
 */
// MCP tool methods use snake_case names because they are part of the public MCP protocol surface, and they are invoked
// via reflection by the MCP server framework, so static analysis flags them as "never used".
@Suppress("FunctionName", "unused")
class MPSToolGuideMcpToolset(
    private val passesSource: suspend () -> ToolPasses = ::currentSessionPasses,
    private val projectBaseSource: suspend () -> Path? = ::currentProjectBase,
) : AbstractOps() {

    override fun alwaysIncluded(): Boolean = true

    @McpToolAnnotation
    @McpDescription(
        """
        Entry point for JetBrains MPS work when no other `mps_mcp_*` tool is listed (e.g. JetBrains Air): MPS is
        connected, and this lists every MPS tool and how to call it through `execute_tool`. File and shell tools cannot
        read MPS models.
        Call it before concluding that MPS is not connected or asking the user to start MPS. Keep the `execute_tool`
        tool of this same MCP server: in such a session every other MPS tool is called as
        `execute_tool(command="mps_mcp_<name> --<parameter> <value>")`. Returns `access` (`router`, `direct`, `none` or
        `unknown`), `howToCall`, the `projectPath` rule, `quoting`, whether this project holds the MPS skill catalog
        (`catalog`), `rules`, and `tools` with a one-line summary each. Pass `tool` to get one tool's parameters and
        full description instead.
    """
    )
    suspend fun mps_mcp_list_tools(
        @McpDescription("Optional. The name of one MPS tool, e.g. `mps_mcp_print_node`, to get its parameters and description. A client prefix before `mps_mcp_` is ignored.")
        tool: String? = null,
    ): String {
        rejectUnknownTopLevelParameters("mps_mcp_list_tools")?.let { return it }
        return McpCallOutcomes.record(listTools(tool))
    }

    private suspend fun listTools(tool: String?): String {
        val passes = try {
            passesSource()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return errJson("Could not list the MPS tools: ${e.message}", McpErrorCode.INTERNAL_ERROR)
        } catch (e: LinkageError) {
            // an older 263 platform whose MCP server lacks an API this tool uses
            return errJson("Could not list the MPS tools on this platform: $e", McpErrorCode.INTERNAL_ERROR)
        }
        val mpsTools = passes.all.filter { it.descriptor.name.startsWith(RoutedToolReferences.TOOL_PREFIX) }
            .sortedBy { it.descriptor.name }
        if (!tool.isNullOrBlank()) {
            val name = tool.trim().let { it.substring(it.indexOf(RoutedToolReferences.TOOL_PREFIX).coerceAtLeast(0)) }
            val found = mpsTools.firstOrNull { it.descriptor.name == name }
                ?: return errJson(
                    "Unknown MPS tool '$tool'.",
                    McpErrorCode.NOT_FOUND,
                    details = mapOf("enabledTools" to mpsTools.map { it.descriptor.name }),
                )
            return okJson(jsonObject {
                addProperty("tool", found.descriptor.name)
                addProperty("reference", RoutedToolReferences.render(found))
            })
        }
        val access = ToolAccess.of(passes)
        val catalog = catalogState(projectBaseSource())
        return okJson(jsonObject {
            addProperty("access", access.name.lowercase())
            addProperty("howToCall", access.howToCall)
            addProperty("projectPath", PROJECT_PATH_RULE)
            if (access == ToolAccess.ROUTER || access == ToolAccess.UNKNOWN) {
                addProperty("quoting", QUOTING_RULE)
            }
            catalog?.let { add("catalog", it) }
            add("rules", JsonArray().apply {
                add(NO_MODEL_FILES_RULE)
                if (access == ToolAccess.ROUTER || access == ToolAccess.UNKNOWN) add(RESTORE_ROUTER_RULE)
            })
            add("tools", JsonArray().apply {
                for (mpsTool in mpsTools.filter { it.descriptor.name != TOOL_NAME }) {
                    if (access == ToolAccess.DIRECT) {
                        add(mpsTool.descriptor.name)
                    } else {
                        add(JsonObject().apply {
                            addProperty("name", mpsTool.descriptor.name)
                            addProperty("summary", RoutedToolReferences.summary(mpsTool))
                        })
                    }
                }
            })
        })
    }

    /**
     * The tools of the calling session: [direct] as the session lists them, [routed] as its router reaches them, both
     * `null` when the session is unknown, and [all] the tools to describe.
     */
    class ToolPasses(val direct: List<McpTool>?, val routed: List<McpTool>?, val all: List<McpTool>)

    /** Lists the tools for a tool filter, session options and invocation mode, as `McpServerService` does. */
    fun interface ToolLister {
        suspend fun list(filter: McpToolFilter?, sessionOptions: McpServerService.McpSessionOptions?, mode: McpToolInvocationMode): List<McpTool>
    }

    /** How the calling session reaches the MPS tools, derived from what it lists and what its router reaches. */
    enum class ToolAccess(val howToCall: String) {
        ROUTER(
            "Call every MPS tool other than mps_mcp_list_tools through the execute_tool tool of this same MCP server: " +
                "execute_tool(command=\"mps_mcp_<name> --<parameter> <value>\")."
        ),
        DIRECT("The session lists the MPS tools; call them directly."),
        NONE(
            "This session reaches no other MPS tool. Ask the user to enable the MPS tools in Settings | AI | MCP Server | " +
                "Exposed Tools, or, in JetBrains Air, to give this agent the IDE's tools."
        ),
        UNKNOWN(
            "Call an MPS tool directly when the session lists it, otherwise through the execute_tool tool of this same " +
                "MCP server: execute_tool(command=\"mps_mcp_<name> --<parameter> <value>\")."
        );

        companion object {
            fun of(passes: ToolPasses): ToolAccess {
                val direct = passes.direct ?: return UNKNOWN
                val routed = passes.routed.orEmpty()
                val directNames = direct.mpsNamesExceptGuide()
                val routedOnly = routed.mpsNamesExceptGuide() - directNames
                return when {
                    routedOnly.isNotEmpty() -> ROUTER
                    directNames.isNotEmpty() -> DIRECT
                    else -> NONE
                }
            }

            private fun List<McpTool>.mpsNamesExceptGuide(): Set<String> =
                map { it.descriptor.name }
                    .filter { it.startsWith(RoutedToolReferences.TOOL_PREFIX) && it != TOOL_NAME }
                    .toSet()
        }
    }

    companion object {
        const val TOOL_NAME: String = "mps_mcp_list_tools"

        const val PROJECT_PATH_RULE: String =
            "Pass projectPath when the tool you call offers it in its schema (in router mode: as an argument of " +
                "execute_tool next to command, never inside command). When no schema offers it, the session supplies a " +
                "default project: omit it, unless a tool result names another open project or the user targets one; " +
                "then pass that path as projectPath (in router mode next to command)."

        const val QUOTING_RULE: String =
            "Put values with spaces and JSON values in single quotes; write a single quote inside them as \\'. " +
                "Details: references/router-mode.md of the mps-mcp-workflow skill."

        const val NO_MODEL_FILES_RULE: String =
            "Never open, parse or edit .mps, .mpl or other MPS XML files as text; use the MPS tools."

        const val RESTORE_ROUTER_RULE: String =
            "If the execute_tool tool of this server is not listed, the host filtered it: restore the whole server " +
                "(Junie: enable_mcp on jetbrains_air_ide) or ask the user."

        private val SKILLS_DIRECTORIES = listOf(".agents/skills", ".claude/skills")

        /**
         * Whether the project at [projectBase] holds the MPS skill catalog: any `mps-*` folder under `.agents/skills`
         * or `.claude/skills` at its agent configuration root or at the project itself, as the discovery rule of
         * `mps_mcp_initialize_project_for_agents` says. `null` without a project.
         */
        fun catalogState(projectBase: Path?): JsonObject? {
            if (projectBase == null) return null
            val roots = linkedSetOf(AgentConfigRootResolver.deriveAgentConfigRoot(projectBase), projectBase)
            val directories = roots.flatMap { root -> SKILLS_DIRECTORIES.map { root.resolve(it) } }
                .filter { directory -> hasCatalogFolder(directory) }
            return JsonObject().apply {
                if (directories.isEmpty()) {
                    addProperty("status", "absent")
                    addProperty(
                        "advice",
                        "This project is not initialized for agents. Before substantial MPS work, tell the user once and " +
                            "offer to run mps_mcp_initialize_project_for_agents (only with approval, targetDirectory " +
                            "omitted). If the catalog was installed elsewhere, ask the user."
                    )
                } else {
                    addProperty("status", "present")
                    add("skillsDirectories", JsonArray().apply { directories.forEach { add(it.toString()) } })
                    val routerAware = directories.any {
                        Files.isRegularFile(it.resolve("mps-mcp-workflow/references/router-mode.md"))
                    }
                    addProperty("routerAware", routerAware)
                    addProperty(
                        "advice",
                        "Load mps-mcp-workflow from one of skillsDirectories and follow its freshness step." +
                            if (routerAware) "" else " This catalog predates router mode: where it says MPS is not " +
                                "connected or to ask the user to start MPS, it does not apply while this tool answers; " +
                                "recommend refreshing the catalog."
                    )
                }
            }
        }

        private fun hasCatalogFolder(directory: Path): Boolean = try {
            directory.isDirectory() && Files.list(directory).use { entries ->
                entries.anyMatch { it.isDirectory() && it.name.startsWith("mps-") }
            }
        } catch (_: Exception) {
            false
        }

        /**
         * The tools of a session with [sessionOptions], as `McpInProcessToolCall` reads them: the direct pass in the
         * session's mode ([settingsMode] when the session sets none) and, unless the session is `DIRECT`, the routed
         * pass. Without session options, or when a pass fails, one default listing and an unknown session.
         */
        internal suspend fun sessionPasses(
            sessionOptions: McpServerService.McpSessionOptions?,
            settingsMode: () -> McpSessionInvocationMode,
            lister: ToolLister,
        ): ToolPasses {
            val options = sessionOptions ?: return ToolPasses(null, null, lister.list(null, null, McpToolInvocationMode.DIRECT))
            return try {
                val mode = options.invocationMode ?: settingsMode()
                val directMode = if (mode == McpSessionInvocationMode.DIRECT) McpToolInvocationMode.DIRECT
                else McpToolInvocationMode.DIRECT_WITH_ROUTER_ENABLED
                val direct = lister.list(options.toolFilter, options, directMode)
                val routed = if (mode == McpSessionInvocationMode.DIRECT) emptyList()
                else lister.list(options.toolFilter, options, McpToolInvocationMode.VIA_ROUTER)
                ToolPasses(direct, routed, (direct + routed).distinctBy { it.descriptor.name })
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                ToolPasses(null, null, lister.list(null, null, McpToolInvocationMode.DIRECT))
            } catch (_: LinkageError) {
                // an older 263 platform without one of the session APIs
                ToolPasses(null, null, lister.list(null, null, McpToolInvocationMode.DIRECT))
            }
        }

        private suspend fun currentSessionPasses(): ToolPasses {
            val service = McpServerService.getInstance()
            return sessionPasses(
                currentCoroutineContext().mcpCallInfoOrNull?.mcpSessionOptions,
                { McpToolFilterSettings.getInstance().invocationMode },
            ) { filter, options, mode -> service.getMcpToolsAsync(filter = filter, sessionOptions = options, invocationMode = mode) }
        }

        private suspend fun currentProjectBase(): Path? = try {
            currentCoroutineContext().projectOrNull?.basePath?.let { Paths.get(it).toAbsolutePath().normalize() }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // several projects open and none singled out, or no MCP call
            null
        }
    }
}
