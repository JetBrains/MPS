package jetbrains.mps.agents.mcp.tools.common

import com.intellij.mcpserver.McpTool
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * Text descriptions of MPS tools for sessions that do not show their schemas: in router mode the IDE's MCP server lists
 * only `execute_tool`, so `mps_mcp_list_tools` hands out the tool list and each tool's parameters (MPS-40632).
 */
internal object RoutedToolReferences {
    const val TOOL_PREFIX: String = "mps_mcp_"

    /** The platform resolves the project from the arguments of `execute_tool`, so the references leave it out. */
    private const val PROJECT_PATH = "projectPath"

    /**
     * MPS tools declare every parameter with a Kotlin default, so their schema marks none as required; the
     * description says so instead (see `RequiredParameters.kt`).
     */
    private const val REQUIRED_DESCRIPTION_PREFIX = "Required."

    /** Tool descriptions contain "e.g." and dotted names, so a summary is cut by length, not at the first sentence. */
    private const val SUMMARY_LIMIT = 200

    /** The parameters and the description of [tool], as a direct session reads them from the tool schema. */
    fun render(tool: McpTool): String = buildString {
        val descriptor = tool.descriptor
        val schema = descriptor.inputSchema
        append("# `").append(descriptor.name).append("`\n\n")
        append("Call it directly when the session lists it, otherwise through `execute_tool` of the same MCP server as `execute_tool(command=\"")
            .append(descriptor.name).append(" --<parameter> <value> …\")`.\n\n")
        append("## Parameters\n\n")
        val parameters = schema.propertiesSchema.filterKeys { it != PROJECT_PATH }
        if (parameters.isEmpty()) {
            append("None.\n")
        }
        for ((name, property) in parameters) {
            val fields = property as? JsonObject
            // a nullable parameter has a type array such as ["boolean", "null"]
            val type = fields?.get("type").stringOrNull()
                ?: (fields?.get("type") as? JsonArray)?.mapNotNull { it.stringOrNull() }?.firstOrNull { it != "null" }
                ?: "string"
            val description = fields?.get("description").stringOrNull()?.trim()?.replace(Regex("\\s*\n\\s*"), " ")
            val isRequired = name in schema.requiredProperties ||
                description?.startsWith(REQUIRED_DESCRIPTION_PREFIX) == true
            append("- `--").append(name).append("` (").append(type).append(", ")
                .append(if (isRequired) "required" else "optional").append(")")
            val enumValues = (fields?.get("enum") as? JsonArray)?.mapNotNull { it.stringOrNull() }
            if (!enumValues.isNullOrEmpty()) {
                append(", one of ").append(enumValues.joinToString(", ") { "`$it`" })
            }
            if (!description.isNullOrBlank()) {
                append(": ").append(description)
            }
            append('\n')
        }
        append("\n## Description\n\n").append(descriptor.description.trimIndent().trim()).append('\n')
    }

    /** The first paragraph of the tool's description on one line, cut at a word boundary within [SUMMARY_LIMIT]. */
    fun summary(tool: McpTool): String {
        val paragraph = tool.descriptor.description.trimIndent().trim().split(Regex("\n\\s*\n")).first()
            .replace(Regex("\\s+"), " ").trim()
        if (paragraph.length <= SUMMARY_LIMIT) return paragraph
        val cut = paragraph.lastIndexOf(' ', SUMMARY_LIMIT).takeIf { it > 0 } ?: SUMMARY_LIMIT
        return paragraph.substring(0, cut) + " …"
    }

    private fun JsonElement?.stringOrNull(): String? =
        (this as? JsonPrimitive)?.takeIf { it.isString }?.content
}
