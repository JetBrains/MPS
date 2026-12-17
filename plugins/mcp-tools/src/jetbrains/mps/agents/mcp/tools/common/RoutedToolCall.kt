package jetbrains.mps.agents.mcp.tools.common

import com.intellij.mcpserver.McpCallInfo
import com.intellij.util.execution.ParametersListUtil
import kotlinx.serialization.json.JsonPrimitive

/** Name of the platform's router tool (`UniversalToolset.execute_tool`), which dispatches router-only tools. */
internal const val ROUTER_TOOL_NAME: String = "execute_tool"

/** The router tool's only own parameter: the command line naming the dispatched tool and its `--name value` flags. */
internal const val ROUTER_COMMAND_PARAMETER: String = "command"

/** The platform's implicit top-level parameter that selects the target project (see [TOLERATED_PARAMETER_KEYS]). */
internal const val PROJECT_PATH_PARAMETER: String = "projectPath"

private const val ROUTER_FLAG_PREFIX = "--"

/**
 * A tool call dispatched by the platform router (MPS-40628).
 *
 * The router (`UniversalToolset.execute_tool`) parses its `command` argument and calls the dispatched tool inside the
 * router's own call context, so [McpCallInfo.rawArguments] still holds the router's arguments (`command`, `projectPath`)
 * and [McpCallInfo.mcpToolDescriptor] still names the router. Only the parsed `command` reaches the dispatched tool;
 * every other router argument is either consumed by the platform (`projectPath`, to resolve the project) or dropped.
 * This class recovers the dispatched tool's name and arguments from `command`.
 *
 * @property toolName the dispatched tool, the first token of `command`
 * @property arguments the dispatched `--name value` flags without the prefix; a repeated flag keeps its last value, as
 *   in the router
 */
internal class RoutedToolCall(val toolName: String, val arguments: Map<String, String>) {
    /** The dispatched argument names, sorted. */
    val argumentKeys: List<String> get() = arguments.keys.sorted()
}

/**
 * Returns the call the router dispatches when [callInfo] is a router call with a string `command`, otherwise `null`.
 * Never throws.
 */
internal fun routedToolCall(callInfo: McpCallInfo): RoutedToolCall? {
    if (callInfo.mcpToolDescriptor.name != ROUTER_TOOL_NAME) return null
    val command = (callInfo.rawArguments[ROUTER_COMMAND_PARAMETER] as? JsonPrimitive)
        ?.takeIf { it.isString }
        ?.content
        ?: return null
    return parseRoutedCommand(command)
}

/**
 * Splits a router `command` the way `UniversalToolset` does: [ParametersListUtil.parse] with the same flags, the first
 * token as the tool name, then `--name value` pairs. The router rejects a malformed command before it dispatches
 * anything, so a dispatched tool never sees one; here parsing simply stops at the first token that is not a flag or a
 * flag without a value, which keeps this usable before the router has run (in a [com.intellij.mcpserver.ToolCallListener]).
 * Returns `null` for an empty command.
 */
internal fun parseRoutedCommand(command: String): RoutedToolCall? {
    val parts = ParametersListUtil.parse(command, false, true)
    if (parts.isEmpty()) return null
    val arguments = LinkedHashMap<String, String>()
    var i = 1
    while (i + 1 < parts.size && parts[i].startsWith(ROUTER_FLAG_PREFIX)) {
        arguments[parts[i].substring(ROUTER_FLAG_PREFIX.length)] = parts[i + 1]
        i += 2
    }
    return RoutedToolCall(parts[0], arguments)
}
