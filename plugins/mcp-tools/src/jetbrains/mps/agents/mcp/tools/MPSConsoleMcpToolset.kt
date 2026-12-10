package jetbrains.mps.agents.mcp.tools

import jetbrains.mps.agents.mcp.tools.common.*
import jetbrains.mps.agents.mcp.tools.logging.*

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.intellij.mcpserver.annotations.McpDescription
import com.intellij.mcpserver.annotations.McpTool
import com.intellij.mcpserver.project
import com.intellij.mcpserver.reportToolActivity
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.project.DumbService
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectCloseListener
import com.intellij.util.concurrency.AppExecutorUtil
import jetbrains.mps.editor.runtime.HeadlessEditorComponent
import jetbrains.mps.ide.project.ProjectHelper
import jetbrains.mps.make.IMakeNotificationListener
import jetbrains.mps.make.MakeNotification
import jetbrains.mps.make.MakeServiceComponent
import jetbrains.mps.project.MPSProject
import jetbrains.mps.smodel.CopyUtil
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import org.jetbrains.mps.openapi.event.SNodeAddEvent
import org.jetbrains.mps.openapi.language.SConcept
import org.jetbrains.mps.openapi.language.SReferenceLink
import org.jetbrains.mps.openapi.model.SModel
import org.jetbrains.mps.openapi.model.SNode
import org.jetbrains.mps.openapi.model.SNodeChangeListener
import org.jetbrains.mps.openapi.module.SRepository
import org.jetbrains.mps.openapi.persistence.PersistenceFacade
import java.util.concurrent.CancellationException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.ScheduledFuture
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.logging.Handler
import java.util.logging.Level
import java.util.logging.LogRecord
import java.util.logging.Logger
import kotlin.time.Duration.Companion.milliseconds

// MCP tool methods use snake_case names because they are part of the public MCP protocol
// surface, and they are invoked via reflection by the MCP server framework, so static
// analysis flags them as "never used".
@Suppress("FunctionName", "unused")
class MPSConsoleMcpToolset : AbstractNodeOps() {

    private companion object {
        // The console command that renders as a `{ ... }` block (alias "{", shortDesc
        // "baseLanguage statements"): its `body` is a baseLanguage StatementList. Wrapping one or
        // more statements in a BLCommand is how multiple statements become a single console command.
        // BLCommand extends GeneratedCommand which implements the console `Command` interface.
        private const val BL_COMMAND_CONCEPT = "jetbrains.mps.console.base.structure.BLCommand"
        private const val STATEMENT_CONCEPT = "jetbrains.mps.baseLanguage.structure.Statement"
        private const val STATEMENT_LIST_CONCEPT = "jetbrains.mps.baseLanguage.structure.StatementList"
        private const val DIALOG_CONSOLE_TAB_FQN = "jetbrains.mps.console.tool.DialogConsoleTab"

        private val CLEAR_CONSOLE_WARNINGS = listOf(
            "The console module's module dependencies stay, so names that resolved through them still resolve.",
            "After a clear, references into the console history are invalid; only a kept input command keeps its reference.",
            "A plugin reload (mps_mcp_reload_all) preserves the current console history rather than restoring the history from when the project opened.",
        )

        // A response preview lays out the whole Response in a headless editor only to keep 200 chars, so
        // a response with more printed items than this (e.g. a `forEach` that `#print`s every node) gets
        // no preview; the full text stays available via mps_mcp_print_node on the response reference.
        private const val MAX_PREVIEW_RESPONSE_ITEMS = 100

        /**
         * After the console's make has finished (session closed, script finished), the time its thread needs to
         * queue the command's EDT run, including the make listeners that run before that thread is released.
         */
        private const val RUN_MAKE_GRACE_MS = 2_000L
        /** How long `run` waits, once the command is in the history, for its execution to return. */
        private const val RUN_FINISH_WAIT_MS = 5_000L
        private const val RUN_POLL_MS = 100L
        /**
         * A run that never reached the history stops blocking the console tools after this, unless the make session
         * that opened with the run is still open.
         */
        private const val RUN_IN_FLIGHT_MAX_MS = 120_000L
        private const val RUN_REAPER_PERIOD_MS = 500L

        /** The console runs that may still reach their history or reset their input; see [consoleRunInFlightError]. */
        private val consoleRuns = ConsoleRunRegistry()
    }

    @McpTool
    @McpDescription(
        """
        Inserts code built from a JSON blueprint into the MPS Console tool window's current input editor as an editable command. This puts the code into the console **without executing it** — the user can review, edit, and run it manually (Ctrl+Enter). The blueprint uses the same node format as `mps_mcp_insert_root_node_from_json` (see the `mps-node-editing` skill). The console input holds exactly one command, and the tool accepts two shapes: (1) a single console `Command` node (e.g. a `BLExpression` wrapping a baseLanguage expression, or a query / `ideCommands` command) is inserted as-is; (2) one or more baseLanguage `Statement` nodes — a single statement object, or a JSON array of statements — are wrapped into a single `BLCommand` (a `{ … }` block whose body is a baseLanguage `StatementList`) so that multiple statements run together as one command. The command's languages and model imports are added to the console model automatically. By default (`runConstraintHandlers=true`), the constraints aspect runs as in the editor once the command is attached to the console model and by-name references resolve: referent set handlers first, then property values are checked against their data type and validator and written through their setters, so a value or child the blueprint sets wins over a handler's change; a rejected value or target is not written and is reported in `warnings`. Pass `runConstraintHandlers=false` to store everything as given. After a successful insert the Console tool window is focused and the inserted node selected. Requires the MPS Console plugin to be enabled. On success returns the inserted command's node-info envelope with `fixReferences` (`fixed`, `repointed`, `stillBroken`): a reference target given by name is resolved in its role's scope after the insert, and `stillBroken` > 0 (also named in `warnings`) means the console cannot compile the command, so fix those references before you run it. Refused with `INVALID_REQUEST` while a command started by `mps_mcp_run_console_command` is still running, since the Console would lose the new input; on `dryRun` returns a validation-only envelope (no insertion). The `json` argument follows the same large-input rule: inline JSON up to 4 KB, or an absolute path to a TEMPORARY file (inside the system temp directory) containing it.
    """
    )
    suspend fun mps_mcp_insert_console_command_from_json(
        @McpDescription("Required. JSON blueprint (max 4KB), sent either as real JSON or as its string form, OR an absolute path to a TEMPORARY file (inside the system temp directory) containing it. Either a single object — a console `Command`, or a baseLanguage `Statement` to wrap — or a JSON array of baseLanguage `Statement`s to wrap together in a `{ … }` block command. See `mps-node-editing` for the format and file-input semantics. If you write a blueprint as JSON rather than through `mps_mcp_parse_java_and_insert`, and it holds a BaseLanguage body or nests more than ~5 node levels, generate it with mps-node-editing's `scripts/blueprint.py` and pass the printed temp-file path.") json: JsonOrText = JsonOrText.EMPTY,
        @McpDescription("Optional: if true, only validate the JSON, the console availability, and the command-concept assignability without inserting anything into the console. Default: false.") dryRun: Boolean = false,
        @McpDescription("Optional, default true: run referent set handlers, property validators and property setters after the command is attached to the console model and by-name references resolve (a rejected `validate`/`keepsReference` leaves the link unset and skips `onReferenceSet`; a value that fails its data type or validator is not written; both are reported in `warnings`; a target that does not resolve is stored without `onReferenceSet`, with a warning). Pass false to store properties and references as given. Ignored on `dryRun`.") runConstraintHandlers: Boolean = true,
    ): String {
        rejectMissingParameters(
            "mps_mcp_insert_console_command_from_json",
            RequiredParameter("json", json.text, "the JSON blueprint (a console Command, a baseLanguage Statement, or a JSON array of Statements), or an absolute path to a temporary file holding it"),
        )?.let { return it }
        rejectUnknownTopLevelParameters("mps_mcp_insert_console_command_from_json")?.let { return it }
        return withMpsProject("Inserting MPS console command from JSON") { mpsProject ->
            val actualJson = readNodeJsonOrFile(json.text, dryRun)
                ?: return@withMpsProject invalidJson("JSON input is null or empty")

            val jsonElement = try {
                parseJsonElement(actualJson)
            } catch (e: Exception) {
                rethrowIfCancellation(e)
                return@withMpsProject invalidJson("Failed to parse JSON: ${e.message}")
            }
            val blueprints: List<JsonObject> = when {
                jsonElement.isJsonObject -> listOf(jsonElement.asJsonObject)
                jsonElement.isJsonArray -> {
                    val arr = jsonElement.asJsonArray
                    if (arr.size() == 0) {
                        return@withMpsProject errJson("JSON array is empty; provide at least one node.", McpErrorCode.INVALID_JSON)
                    }
                    arr.mapIndexed { i, elem ->
                        if (!elem.isJsonObject) return@withMpsProject errJson("Array element [$i] is not a JSON object", McpErrorCode.INVALID_JSON)
                        elem.asJsonObject
                    }
                }
                else -> return@withMpsProject errJson(
                    "Expected a JSON object or array, got ${jsonElement.javaClass.simpleName}",
                    McpErrorCode.INVALID_JSON
                )
            }

            val ideaProject = mpsProject.project
            // Create the Console's lazy content outside the model lock (MPS-40309, see resolveConsoleEditableTab).
            ensureConsoleContentCreated(ideaProject)?.let { return@withMpsProject it }
            executeShortCommandOnEdt(mpsProject) {
                val console = when (val r = resolveConsoleEditableTab(ideaProject)) {
                    is ConsoleResolution.Ok -> r
                    is ConsoleResolution.Err -> return@executeShortCommandOnEdt r.errJson
                }

                if (!dryRun) {
                    consoleRunInFlightError(mpsProject, "inserting a command")?.let { return@executeShortCommandOnEdt it }
                }
                insertConsoleCommandFromBlueprints(
                    mpsProject, console.consoleModel, blueprints, dryRun, runConstraintHandlers,
                    // DialogConsoleTab.insertCommand adds the command's imports to the console model
                    // and attaches it to the command holder. Reflective call: a failure here is a real
                    // problem, so it is surfaced as INTERNAL_ERROR rather than escaping the command.
                    attach = { command ->
                        console.tab.javaClass.getMethod("insertCommand", SNode::class.java).invoke(console.tab, command)
                    },
                    // Open and focus the Console tool window so the inserted command is immediately
                    // visible. This is a deliberate, synchronous-on-EDT step (BaseConsoleTab.activate ->
                    // ToolWindow.activate + selectTab) so the window reliably opens even if the node
                    // selection below fails: selectNode does its own activation inside a deferred
                    // invokeLater whose failures are otherwise invisible. Both are best-effort — a UI
                    // failure must not fail an already-successful insert, so each surfaces as a warning.
                    reveal = { command ->
                        listOfNotNull(
                            warningMessageOrRethrow { console.tab.javaClass.getMethod("activate").invoke(console.tab) },
                            // Select the inserted node within the (now open) console editor.
                            warningMessageOrRethrow {
                                console.tab.javaClass.getMethod("selectNode", SNode::class.java).invoke(console.tab, command)
                            },
                        )
                    },
                )
            }
        }
    }

    /**
     * The body of [mps_mcp_insert_console_command_from_json] once the console is resolved: instantiates
     * [blueprints] against [consoleModel] (with a [DeferredConstraintWrites] when [runConstraintHandlers] and
     * not [dryRun]), lets [attach] put the command into the console, resolves its by-name references and runs
     * the deferred constraint handlers, then lets [reveal] show it (its warnings are added). Returns the
     * envelope. Runs in a command; the tool attaches through the console tab, tests through a scratch model.
     * An [attach] that throws a [ReflectiveOperationException] undoes the auto-imports and gives an
     * `INTERNAL_ERROR` envelope; any other exception escapes.
     */
    internal fun insertConsoleCommandFromBlueprints(
        mpsProject: MPSProject,
        consoleModel: SModel,
        blueprints: List<JsonObject>,
        dryRun: Boolean,
        runConstraintHandlers: Boolean,
        commandConcept: org.jetbrains.mps.openapi.language.SAbstractConcept = consoleCommandConcept(),
        attach: (SNode) -> Unit,
        reveal: (SNode) -> List<String> = { emptyList() },
    ): String {
        val warnings = mutableListOf<String>()
        val deferredWrites = if (runConstraintHandlers && !dryRun) DeferredConstraintWrites() else null
        val explicitTargets = HashSet<Pair<SNode, SReferenceLink>>()
        val instantiated = instantiateConsoleCommand(
            blueprints, consoleModel, mpsProject, dryRun, warnings, commandConcept = commandConcept, deferredWrites = deferredWrites,
            explicitTargets = explicitTargets,
        )
        val command = when (instantiated) {
            is ConsoleCommandInstantiation.Ok -> instantiated.command
            is ConsoleCommandInstantiation.Err -> return instantiated.errJson
        }

        if (dryRun) {
            return okJson(jsonObject {
                addProperty("dryRun", true)
                addProperty("message", "Dry run successful for console command insertion")
            }, warnings = withDryRunReferenceRule(warnings))
        }

        try {
            attach(command)
        } catch (e: ReflectiveOperationException) {
            instantiated.undoImports()
            return errJson(
                "Failed to insert the command into the MPS Console: ${reflectionFailureDetail(e)}",
                McpErrorCode.INTERNAL_ERROR
            )
        }
        // As the other blueprint inserts: resolve name-given targets in their role's scope now that
        // the command is in the console model, then run the deferred constraint handlers. A reference
        // left unresolved fails the console's compile.
        val (commandInfo, unresolvedWarning) = insertedConsoleCommandInfo(mpsProject, command, deferredWrites, warnings, explicitTargets)
        val revealWarnings = reveal(command)
        return okJson(commandInfo, warnings = warnings + listOfNotNull(unresolvedWarning) + revealWarnings)
    }

    @McpTool
    @McpDescription(
        """
        Lists the MPS Console's command history — the commands previously executed in the Console tool window's current tab — in execution order (oldest first). Each entry is a node-info envelope plus `index`, `kind` (`command`), `reference` (the history `CommandHolder` to recall), `effectiveCommandReference` (the command node that would be recalled, for printing/inspection), and a best-effort one-line `preview`. Feed `reference` to `mps_mcp_recall_console_command` to copy a command back into the input. Feed `effectiveCommandReference` to `mps_mcp_print_node` for its structure with node ids (AGENTIC VIEW), the full JSON blueprint or the notational (PLAIN TEXT / HTML) printout. Set `includeResponses=true` to also include the printed responses (`kind`:`response`) interleaved in order, each with a `preview` of its printed text (whitespace and line breaks collapsed to single spaces, cut at 200 chars, omitted when empty, unrenderable, or over 100 items, where each printed value and each line break counts). Every `preview` comes with `previewComplete`: when true, the preview is the exact printed text (only the Console's leading and trailing padding removed), so do not print the node again; when false (cut, or collapsed from several lines), print the response's `reference` with `mps_mcp_print_node` (`PLAIN TEXT`) for the exact full text. The printed text is what the Console shows, so a non-empty sequence of nodes, references, models, or modules reads only as a count (e.g. `3 nodes`, `12 models`) and an empty one as `empty sequence`; select a property first (`.select({~it => it.name; })`) to get the values. A command that printed nothing has no response entry. Pass `limit` to keep only the most recent N entries. Requires the MPS Console plugin. The returned references are only valid until the next console interaction (execute / clear / history navigation), so use them promptly. Returns the list inline, or a temp-file path when large.
    """
    )
    suspend fun mps_mcp_get_console_history(
        @McpDescription("Optional: also include the printed responses (output) interleaved with commands, as `kind`:`response` entries, each with a one-line `preview` of the printed text when it is short enough to render, and `previewComplete` saying whether that preview is already the exact text. Default: false (commands only).") includeResponses: Boolean = false,
        @McpDescription("Optional: keep only the most recent N entries (after the response filter). Default: all.") limit: Int? = null
    ): String {
        rejectUnknownTopLevelParameters("mps_mcp_get_console_history")?.let { return it }
        return withMpsProject("Getting MPS console history") { mpsProject ->
            // Create the Console's lazy content outside the model lock (MPS-40309, see resolveConsoleEditableTab).
            ensureConsoleContentCreated(mpsProject.project)?.let { return@withMpsProject it }
            executeShortReadOnEdt(mpsProject) {
                val console = when (val r = resolveConsoleEditableTab(mpsProject.project)) {
                    is ConsoleResolution.Ok -> r
                    is ConsoleResolution.Err -> return@executeShortReadOnEdt r.errJson
                }
                val facade = PersistenceFacade.getInstance()
                val filtered = consoleHistoryItems(console.consoleModel)
                    .withIndex()
                    .filter { (_, item) -> includeResponses || isConsoleCommandHolder(item) }
                val selected = if (limit != null && limit >= 0) filtered.takeLast(limit) else filtered
                val array = JsonArray()
                for ((index, item) in selected) {
                    val obj = nodeInfoJsonObject(item, mpsProject)
                    obj.addProperty("index", index)
                    if (isConsoleCommandHolder(item)) {
                        obj.addProperty("kind", "command")
                        effectiveConsoleCommand(item)?.let { cmd ->
                            obj.addProperty("effectiveCommandReference", facade.asString(cmd.reference))
                            consoleNodePreview(mpsProject.repository, cmd)?.addTo(obj)
                        }
                    } else {
                        obj.addProperty("kind", "response")
                        if (item.children.count() <= MAX_PREVIEW_RESPONSE_ITEMS) {
                            consoleNodePreview(mpsProject.repository, item)?.addTo(obj)
                        }
                    }
                    array.add(obj)
                }
                finalizeResult(array.toString())
            }
        }
    }

    @McpTool
    @McpDescription(
        """
        Copies a command from the MPS Console history back into the Console input editor as the current (unexecuted) command — the agent's equivalent of recalling a previous command. `historyNodeReference` is an entry returned by `mps_mcp_get_console_history` (a `CommandHolder` in the console history). The command is deep-copied (the history entry is left unchanged) and inserted **without executing it** (the user runs it with Ctrl+Enter); its languages/imports are added and the Console is focused with the node selected. On `dryRun` it only validates that the reference resolves to a recallable history entry of the current console, without changing the input. Refused with `INVALID_REQUEST` while a command started by `mps_mcp_run_console_command` is still running. Requires the MPS Console plugin. On success returns the new input command's node-info envelope.
    """
    )
    suspend fun mps_mcp_recall_console_command(
        @McpDescription("Required. Reference of a console history entry to recall, as returned by `mps_mcp_get_console_history` (its node `reference`). Must be a `CommandHolder` in the current console's history.") historyNodeReference: String = "",
        @McpDescription("Optional: if true, only validate that the reference resolves to a recallable history entry, without changing the console input. Default: false.") dryRun: Boolean = false
    ): String {
        rejectMissingParameters(
            "mps_mcp_recall_console_command",
            RequiredParameter("historyNodeReference", historyNodeReference, "the persistent reference of a CommandHolder entry from mps_mcp_get_console_history"),
        )?.let { return it }
        rejectUnknownTopLevelParameters("mps_mcp_recall_console_command")?.let { return it }
        return withMpsProject("Recalling MPS console command from history") { mpsProject ->
            // Create the Console's lazy content outside the model lock (MPS-40309, see resolveConsoleEditableTab).
            ensureConsoleContentCreated(mpsProject.project)?.let { return@withMpsProject it }
            executeShortCommandOnEdt(mpsProject) {
                val console = when (val r = resolveConsoleEditableTab(mpsProject.project)) {
                    is ConsoleResolution.Ok -> r
                    is ConsoleResolution.Err -> return@executeShortCommandOnEdt r.errJson
                }
                val ref = resolveNodeReference(mpsProject.repository, historyNodeReference)
                    ?: return@executeShortCommandOnEdt invalidReference("Invalid or unresolvable node reference: '$historyNodeReference'")
                val entry = ref.resolve(mpsProject.repository)
                    ?: return@executeShortCommandOnEdt errJson("History entry '$historyNodeReference' not found", McpErrorCode.NOT_FOUND)

                // The console model is a temporary module (not a project module), so the cross-project
                // editable guard does not apply here; confine the recall to the current console's own
                // history instead. Both checks keep recall from touching arbitrary nodes.
                if (entry.model?.reference != console.consoleModel.reference) {
                    return@executeShortCommandOnEdt errJson(
                        "Node '$historyNodeReference' is not part of the current MPS Console; pass a reference returned by mps_mcp_get_console_history.",
                        McpErrorCode.INVALID_REQUEST
                    )
                }
                if (!isConsoleHistoryEntry(entry)) {
                    return@executeShortCommandOnEdt errJson(
                        "Node '$historyNodeReference' is not a console history command entry (expected a CommandHolder in the console history).",
                        McpErrorCode.INVALID_REQUEST
                    )
                }
                val effectiveCommand = effectiveConsoleCommand(entry)
                    ?: return@executeShortCommandOnEdt errJson(
                        "The history entry has no command to recall.",
                        McpErrorCode.INVALID_REQUEST
                    )

                if (dryRun) {
                    return@executeShortCommandOnEdt okJson(jsonObject {
                        addProperty("dryRun", true)
                        addProperty("message", "Dry run successful for console command recall")
                    })
                }
                consoleRunInFlightError(mpsProject, "recalling a command")?.let { return@executeShortCommandOnEdt it }

                // No addressable "recall entry" API exists (previousCommand/nextCommand are relative
                // cursor steppers that also rewrite history), so mirror their primitive: deep-copy the
                // effective command and set it as the current input via the same insertCommand path.
                val copy = CopyUtil.copy(effectiveCommand)
                try {
                    console.tab.javaClass.getMethod("insertCommand", SNode::class.java)
                        .invoke(console.tab, copy)
                } catch (e: ReflectiveOperationException) {
                    return@executeShortCommandOnEdt errJson(
                        "Failed to recall the command into the MPS Console: ${reflectionFailureDetail(e)}",
                        McpErrorCode.INTERNAL_ERROR
                    )
                }

                // Best-effort: bring the Console forward and select the recalled node (mirrors the insert tool).
                val activateWarning = warningMessageOrRethrow {
                    console.tab.javaClass.getMethod("activate").invoke(console.tab)
                }
                val selectWarning = warningMessageOrRethrow {
                    console.tab.javaClass.getMethod("selectNode", SNode::class.java)
                        .invoke(console.tab, copy)
                }

                okJson(nodeInfoJsonObject(copy, mpsProject), warnings = listOfNotNull(activateWarning, selectWarning))
            }
        }
    }

    @McpTool
    @McpDescription(
        """
        Runs the command currently in the MPS Console input editor against the live project — exactly as if the user pressed Ctrl+Enter in the Console tool window. Runs only when a command is present; if the input is empty it returns an error and runs nothing (it does not build or insert a command — use `mps_mcp_insert_console_command_from_json` to put one in first, or `mps_mcp_recall_console_command` to recall one). **This executes code with side effects:** a console command can mutate models, run make/clean, reload classes, etc. The executed command moves into the console history and its response is rendered in the Console; the response is NOT returned here — read it via `mps_mcp_get_console_history` with `includeResponses=true`. The tool waits up to 30 s for the command to reach the history (the Console first generates and compiles a BaseLanguage command such as a `BLExpression`, a `{ … }` block or a query), then up to 5 s for it to return, so one call can take about 35 s. `executed:true` with `finished:true` and `historyIndex`: it ran, and its response, if it printed one, follows that history index. `finished:false` (with a warning): it is still running or waits for a dialog. If the Console's make for the command fails, nothing runs and the command stays in the input: the tool answers `ok:false`, with the compiler messages in `details.compilerMessages` when compiling failed. For such a generated command it also refuses up front, without running and without `compilerMessages`, while a make session, an MCP make or a `run_migrations` APPLY is running. `executed:false` with `pending:true` (with a warning): the command has not run yet and may still run. Until a started command has returned, or its make has failed, this tool, `mps_mcp_insert_console_command_from_json`, `mps_mcp_recall_console_command` and `mps_mcp_clear_console` refuse with `INVALID_REQUEST`, because the Console would lose or misfile their change; a command that never starts releases them after 2 minutes, or later while the make session that opened with it stays open. A command that starts background work (make/generate) can add output later. Requires the MPS Console plugin. On `dryRun` it only checks that a command is present and no started command is still running, without running anything.
    """
    )
    suspend fun mps_mcp_run_console_command(
        @McpDescription("Optional: if true, only check that a command is present in the console input without running it. Default: false.") dryRun: Boolean = false
    ): String {
        rejectUnknownTopLevelParameters("mps_mcp_run_console_command")?.let { return it }
        currentCoroutineContext().reportToolActivity("Running the current MPS console command")
        val project = currentCoroutineContext().project
        return McpCallOutcomes.record(try {
            var reply: String = errJson(
                "Running the current MPS console command did not complete",
                McpErrorCode.INTERNAL_ERROR
            )
            // withModalTimeoutOnEdt: this is a write/execute path (runs an arbitrary console command
            // with side effects), so a modal-blocked dispatch must surface as a clear
            // McpModalBlockedException instead of silently hanging until the outer MCP transport
            // timeout fires with a generic, unhelpful message.
            val started: ConsoleRunWatch? = withModalTimeoutOnEdt {
                val console = when (val r = resolveConsoleEditableTab(project)) {
                    is ConsoleResolution.Ok -> r
                    is ConsoleResolution.Err -> {
                        reply = r.errJson
                        return@withModalTimeoutOnEdt null
                    }
                }
                val mpsProject = ProjectHelper.fromIdeaProject(project) ?: run {
                    reply = errJson("No MPS project available", McpErrorCode.NOT_FOUND)
                    return@withModalTimeoutOnEdt null
                }
                // executeCurrentCommand silently no-ops on empty input, so check first to give the agent
                // a clear error instead of a misleading success. The presence check takes a read action;
                // execution below uses command access matching the Console action after this read ends.
                val input = mpsProject.modelAccess.computeReadAction {
                    currentConsoleCommand(console.consoleModel)?.concept
                }
                if (input == null) {
                    reply = errJson(
                        "The MPS Console input editor is empty (no current command to run).",
                        McpErrorCode.NOT_FOUND
                    )
                    return@withModalTimeoutOnEdt null
                }
                consoleRunInFlightError(mpsProject, "running another command")?.let {
                    reply = it
                    return@withModalTimeoutOnEdt null
                }
                if (dryRun) {
                    reply = okJson(jsonObject {
                        addProperty("dryRun", true)
                        addProperty("message", "Dry run successful: a console command is present and ready to run.")
                    })
                    return@withModalTimeoutOnEdt null
                }
                val makeComponent = mpsProject.getComponent(MakeServiceComponent::class.java)
                // The console's make cannot open its session while another one is active, and then drops the
                // command without a trace; refuse instead, the command stays in the input.
                if (isConsoleGeneratedCommand(input)) {
                    makeBusyReason(makeComponent)?.let { reason ->
                        reply = errJson(
                            "$reason, so the MPS Console cannot generate and compile this command now; nothing was run " +
                                "and the command stays in the input. Run it again once that has finished.",
                            McpErrorCode.INVALID_REQUEST
                        )
                        return@withModalTimeoutOnEdt null
                    }
                }
                // Attached before the command starts, so neither the make session nor the history entry is missed.
                val watch = ConsoleRunWatch(
                    mpsProject, console.consoleModel, makeComponent, ::isConsoleHistoryEntry,
                    isDumb = { DumbService.isDumb(project) },
                    onRelease = consoleRuns::remove,
                )
                // Mirror ConsoleExecute_Action's UNDO_PROJECT access: executeCurrentCommand reads the
                // current command while scheduling execution, and relies on its caller to provide
                // model access for that outer read.
                try {
                    watch.attach()
                    consoleRuns.register(watch)
                    watch.startReaper(RUN_MAKE_GRACE_MS, RUN_IN_FLIGHT_MAX_MS, RUN_REAPER_PERIOD_MS)
                    mpsProject.modelAccess.executeCommand {
                        console.tab.javaClass.getMethod("executeCurrentCommand").invoke(console.tab)
                    }
                } catch (e: ReflectiveOperationException) {
                    watch.release()
                    reply = errJson(
                        "Failed to run the command in the MPS Console: ${reflectionFailureDetail(e)}",
                        McpErrorCode.INTERNAL_ERROR
                    )
                    return@withModalTimeoutOnEdt null
                } catch (t: Throwable) {
                    watch.release()
                    throw t
                }
                watch
            }
            if (started != null) {
                reply = consoleRunReply(started)
            }
            reply
        } catch (e: Exception) {
            toolFailure("Running the current MPS console command", e)
        })
    }

    /**
     * Waits for the outcome of the console run [watch] observes and words it. Execution itself is asynchronous in
     * the console: an interpreted command runs in the next EDT event; a generated one is first made on a pooled
     * thread, and its EDT run (history entry, execution, response, input reset) is queued only when that make
     * succeeded. [watch] is released here when the outcome is final; otherwise its reaper releases it.
     */
    private suspend fun consoleRunReply(watch: ConsoleRunWatch): String =
        when (awaitConsoleRun(watch, MODEL_OPERATION_TIMEOUT_MS, RUN_MAKE_GRACE_MS, RUN_POLL_MS, ::edtTurn)) {
            ConsoleRunOutcome.IN_HISTORY -> {
                // The entry, the execution and the response are one EDT event, so once the EDT takes our turn the
                // command has returned; a refactor confirmation dialog or a long command keeps the EDT busy.
                val historyIndex = try {
                    withModalTimeoutOnEdt(RUN_FINISH_WAIT_MS) {
                        watch.project.modelAccess.computeReadAction {
                            consoleHistoryItems(watch.consoleModel).indexOfLast { isConsoleCommandHolder(it) }
                        }
                    }
                } catch (_: McpModalBlockedException) {
                    null
                }
                if (historyIndex != null) {
                    watch.release()
                    okJson(jsonObject {
                        addProperty("executed", true)
                        addProperty("finished", true)
                        addProperty("historyIndex", historyIndex)
                        addProperty(
                            "message",
                            "The command ran and is in the console history at index $historyIndex; its response, if it printed " +
                                "one, follows it. Read it with mps_mcp_get_console_history(includeResponses=true, limit=2). A command " +
                                "that starts background work (make, generate) can add output later."
                        )
                    })
                } else {
                    okJson(jsonObject {
                        addProperty("executed", true)
                        addProperty("finished", false)
                        addProperty("message", "The command started and is in the console history, but it has not returned yet.")
                    }, warnings = listOf(
                        "The command did not return within ${RUN_FINISH_WAIT_MS / 1000} s: it is still running, or it waits for a " +
                            "dialog (refactor asks for confirmation). Until it returns, the Console tools that change the input " +
                            "(insert, recall, clear, run) refuse. Read its output with mps_mcp_get_console_history afterwards; a " +
                            "command that prints nothing has no response entry."
                    ))
                }
            }
            ConsoleRunOutcome.MAKE_FAILED -> {
                watch.release()
                val cause = if (watch.compilerErrorSeen) {
                    "compiling it failed, and the compiler messages are in details.compilerMessages"
                } else {
                    "the make session that started with this run did not succeed (it failed or was cancelled, a generation " +
                        "error stopped it, or another make took the Console's turn; see the Messages tool window, Console Make)"
                }
                errJson(
                    "The MPS Console did not run the command: $cause. The command never reached the history and is still in " +
                        "the input. An unresolved reference is a common cause: check the input command with " +
                        "mps_mcp_check_root_node_problems, fix it, and run again.",
                    McpErrorCode.INVALID_REQUEST,
                    details = mapOf("executed" to false, "compilerMessages" to watch.compilerMessages)
                )
            }
            ConsoleRunOutcome.PENDING -> okJson(jsonObject {
                addProperty("executed", false)
                addProperty("pending", true)
                addProperty("message", "Execution was triggered, but the command has not run yet.")
            }, warnings = listOf(
                "The command has not run yet: it did not reach the console history within " +
                    "${MODEL_OPERATION_TIMEOUT_MS / 1000} s, and it may still run. The Console may still be generating and " +
                    "compiling it or waiting for indexing, or a dialog blocks MPS. Do not insert, recall or run a command now; " +
                    "those tools refuse while it is pending. Before you run it again, check mps_mcp_get_console_history, and " +
                    "run it again only when it is not listed there and the tools no longer refuse."
            ))
        }

    /** One EDT turn under the non-modal state the console queues its runs with; false when it did not come within [timeoutMs]. */
    private suspend fun edtTurn(timeoutMs: Long): Boolean = try {
        withModalTimeoutOnEdt(timeoutMs) { }
        true
    } catch (_: McpModalBlockedException) {
        false
    }

    /**
     * The refusal while a command started by `mps_mcp_run_console_command` in [mpsProject] may still reach the
     * console's history or reset its input, or null. [action] names what the caller would do. Runs on the EDT.
     */
    private fun consoleRunInFlightError(mpsProject: MPSProject, action: String): String? {
        consoleRuns.inFlight(mpsProject) ?: return null
        return errJson(
            "A console command started by mps_mcp_run_console_command is still running, or is still being generated and " +
                "compiled, so $action now would be lost or misfiled in the console history. Wait, then check " +
                "mps_mcp_get_console_history, and retry when this refusal stops. A command that never starts releases the " +
                "Console after ${RUN_IN_FLIGHT_MAX_MS / 1000} s, or later while the make that started with it stays open.",
            McpErrorCode.INVALID_REQUEST
        )
    }

    /**
     * The console run of each project that may still reach its history or reset its input. A watch leaves it when
     * it is released (pass [remove] as its `onRelease`).
     */
    internal class ConsoleRunRegistry {
        private val runs = ConcurrentHashMap<MPSProject, ConsoleRunWatch>()

        /** Makes [watch] its project's run in flight; an earlier one of that project is released. */
        fun register(watch: ConsoleRunWatch) {
            runs.put(watch.project, watch)?.release()
        }

        fun remove(watch: ConsoleRunWatch) {
            runs.remove(watch.project, watch)
        }

        /**
         * The run of [project] that may still change the console, or null. Call it on the EDT: the history entry,
         * the execution and the input reset are one EDT event of the console, so once the entry is there, that event
         * has returned and the run is released.
         */
        fun inFlight(project: MPSProject): ConsoleRunWatch? {
            val watch = runs[project] ?: return null
            if (watch.historyEntryAdded) watch.release()
            if (!watch.isReleased) return watch
            remove(watch)
            return null
        }
    }

    internal enum class ConsoleRunOutcome { IN_HISTORY, MAKE_FAILED, PENDING }

    /**
     * Polls [watch] until the command reached the history ([ConsoleRunOutcome.IN_HISTORY]), the make session the
     * watch saw open has finished without it ([ConsoleRunOutcome.MAKE_FAILED]), or [waitMs] passed
     * ([ConsoleRunOutcome.PENDING]). After that make, [graceMs] lets the console's make thread queue the command's
     * EDT run; [edtTurn] then lets that queued run go first. When the EDT does not come, the outcome is unknown, so
     * PENDING; when the project was in dumb mode, the session seen may be another caller's, so no MAKE_FAILED.
     * A project that closes ends the wait with PENDING.
     */
    internal suspend fun awaitConsoleRun(
        watch: ConsoleRunWatch,
        waitMs: Long,
        graceMs: Long,
        pollMs: Long,
        edtTurn: suspend (timeoutMs: Long) -> Boolean,
    ): ConsoleRunOutcome {
        val start = System.nanoTime()
        while (true) {
            if (watch.project.isDisposed || watch.project.project.isDisposed) return ConsoleRunOutcome.PENDING
            if (watch.historyEntryAdded) return ConsoleRunOutcome.IN_HISTORY
            watch.sampleDumbMode()
            val settled = watch.makeSettledAt
            if (settled != null && !watch.dumbSeen && msSince(settled) >= graceMs) {
                val edtCame = edtTurn(maxOf(pollMs, waitMs - msSince(start)))
                when {
                    watch.historyEntryAdded -> return ConsoleRunOutcome.IN_HISTORY
                    !edtCame -> return ConsoleRunOutcome.PENDING
                    watch.makeSettledAt == settled -> return ConsoleRunOutcome.MAKE_FAILED
                }
            }
            if (msSince(start) >= waitMs) return ConsoleRunOutcome.PENDING
            delay(pollMs.milliseconds)
        }
    }

    /**
     * Observes one console run of [project]: a history entry added to [consoleModel] ([isHistoryEntry]), the make
     * sessions of [project] (the console makes a generated command in one), and what `ModuleMaker` logs while a
     * session the watch saw open is open (the console's make reports compiler errors only to the Messages view and
     * to that logger). [release] detaches it and calls [onRelease]; it is idempotent.
     */
    internal class ConsoleRunWatch(
        val project: MPSProject,
        val consoleModel: SModel,
        private val makeComponent: MakeServiceComponent?,
        private val isHistoryEntry: (SNode) -> Boolean,
        private val isDumb: () -> Boolean = { false },
        private val onRelease: (ConsoleRunWatch) -> Unit = {},
    ) : SNodeChangeListener, IMakeNotificationListener {
        val startedAt: Long = System.nanoTime()

        @Volatile
        var historyEntryAdded = false
            private set

        /** True once a make session of [project] opened after [attach]. */
        @Volatile
        var makeSessionSeen = false
            private set

        @Volatile
        var makeSessionOpen = false
            private set

        @Volatile
        var dumbSeen = false
            private set

        /** True when a SEVERE `ModuleMaker` record was logged during the last make session seen. */
        @Volatile
        var compilerErrorSeen = false
            private set

        @Volatile
        private var scriptRunning = false

        @Volatile
        private var settledAt: Long? = null

        /** [System.nanoTime] of the first make session seen open, and whether the open session is that one. */
        @Volatile
        private var firstSessionOpenedAt: Long? = null

        @Volatile
        private var openSessionIsFirst = false

        /** Releases the watch when [project] closes; disconnected on release. */
        private val projectCloseConnection = ApplicationManager.getApplication().messageBus.connect()

        private val messages = ConcurrentLinkedQueue<String>()
        private val messageCount = AtomicInteger()
        private val released = AtomicBoolean(false)
        private val edtCheckQueued = AtomicBoolean(false)

        @Volatile
        private var reaper: ScheduledFuture<*>? = null

        private val makerLogger: Logger = Logger.getLogger(MODULE_MAKER_LOGGER)
        private val logHandler = object : Handler() {
            override fun publish(record: LogRecord) {
                if (!makeSessionOpen || record.level.intValue() < Level.WARNING.intValue()) return
                if (record.level.intValue() >= Level.SEVERE.intValue()) compilerErrorSeen = true
                if (messageCount.incrementAndGet() > MAX_COMPILER_MESSAGES) return
                val thrown = record.thrown?.let { " ($it)" }.orEmpty()
                messages.add("${record.level.name}: ${record.message}$thrown")
            }

            override fun flush() {}
            override fun close() {}
        }

        val isReleased: Boolean get() = released.get()

        /** The WARNING and SEVERE `ModuleMaker` records of the last make session seen, at most 20. */
        val compilerMessages: List<String> get() = messages.toList()

        /**
         * [System.nanoTime] when the last make session seen open has closed and its script, if one started, has
         * finished, whichever came later; null while that session is open or before one opened.
         */
        val makeSettledAt: Long?
            get() = settledAt.takeIf { makeSessionSeen && !makeSessionOpen && !scriptRunning }

        /** Dumb mode before the first make session counts: the console's own make then waits for indexing, and another caller's may come first. */
        fun sampleDumbMode() {
            if (!makeSessionSeen && isDumb()) dumbSeen = true
        }

        // MPS has no frontend/backend split for this plugin: the toolsets run in the IDE process that owns the models.
        @Suppress("SplitModeApiUsage")
        fun attach() {
            makerLogger.addHandler(logHandler)
            consoleModel.addChangeListener(this)
            makeComponent?.addListener(this)
            projectCloseConnection.subscribe(ProjectCloseListener.TOPIC, object : ProjectCloseListener {
                override fun projectClosing(project: Project) {
                    if (project == this@ConsoleRunWatch.project.project) release()
                }
            })
            if (project.isDisposed || project.project.isDisposed) release()
        }

        /** True while the make session that opened within [graceMs] of the start, so most likely the console's own, is open. */
        private fun sessionOfRunOpen(graceMs: Long): Boolean {
            val firstOpened = firstSessionOpenedAt ?: return false
            return makeSessionOpen && openSessionIsFirst && (firstOpened - startedAt) / 1_000_000 <= graceMs
        }

        /**
         * Releases the watch once the run can no longer touch the console: after the console's EDT event that added
         * the history entry, after the make seen finished without one (and [graceMs] passed), or [maxMs] after the
         * start when no entry came, unless the make session that opened with the run is still open. The first two
         * release in an EDT event queued after the console's, so the console's own queued run goes first. A closed
         * project, or any failure of a check, releases it too.
         */
        fun startReaper(graceMs: Long, maxMs: Long, periodMs: Long) {
            reaper = AppExecutorUtil.getAppScheduledExecutorService()
                .scheduleWithFixedDelay({ reap(graceMs, maxMs) }, periodMs, periodMs, TimeUnit.MILLISECONDS)
            if (released.get()) reaper?.cancel(false)
        }

        private fun reap(graceMs: Long, maxMs: Long) {
            try {
                if (released.get()) return
                if (project.isDisposed || project.project.isDisposed) {
                    release()
                    return
                }
                sampleDumbMode()
                val settled = makeSettledAt
                when {
                    historyEntryAdded -> releaseOnEdt { true }
                    settled != null && !dumbSeen && msSince(settled) >= graceMs ->
                        releaseOnEdt { historyEntryAdded || makeSettledAt == settled }
                    msSince(startedAt) >= maxMs && !sessionOfRunOpen(graceMs) -> release()
                }
            } catch (t: Throwable) {
                // A throw would stop the scheduled reaper for good, and nothing else would release the watch.
                release()
                if (t is CancellationException) throw t
                com.intellij.openapi.diagnostic.Logger.getInstance(ConsoleRunWatch::class.java)
                    .warn("Console run watch released after a failed check", t)
            }
        }

        private fun releaseOnEdt(stillDone: () -> Boolean) {
            if (!edtCheckQueued.compareAndSet(false, true)) return
            ApplicationManager.getApplication().invokeLater({
                edtCheckQueued.set(false)
                if (stillDone()) release()
            }, ModalityState.nonModal())
        }

        fun release() {
            if (!released.compareAndSet(false, true)) return
            reaper?.cancel(false)
            makerLogger.removeHandler(logHandler)
            consoleModel.removeChangeListener(this)
            makeComponent?.removeListener(this)
            projectCloseConnection.disconnect()
            onRelease(this)
        }

        override fun nodeAdded(event: SNodeAddEvent) {
            if (!event.isRoot && isHistoryEntry(event.child)) historyEntryAdded = true
        }

        override fun sessionOpened(notification: MakeNotification) {
            if (notification.project != project) return
            openSessionIsFirst = firstSessionOpenedAt == null
            if (openSessionIsFirst) firstSessionOpenedAt = System.nanoTime()
            messages.clear()
            messageCount.set(0)
            compilerErrorSeen = false
            scriptRunning = false
            settledAt = null
            makeSessionSeen = true
            makeSessionOpen = true
        }

        override fun scriptAboutToStart(notification: MakeNotification) {
            if (notification.project == project && makeSessionOpen) scriptRunning = true
        }

        override fun sessionClosed(notification: MakeNotification) {
            if (notification.project != project) return
            settledAt = System.nanoTime()
            makeSessionOpen = false
        }

        override fun scriptFinished(notification: MakeNotification) {
            if (notification.project != project) return
            settledAt = System.nanoTime()
            scriptRunning = false
        }

        private companion object {
            const val MODULE_MAKER_LOGGER = "jetbrains.mps.make.ModuleMaker"
            const val MAX_COMPILER_MESSAGES = 20
        }
    }

    /**
     * The node info of an inserted console [command], attached to the console model, after the name-given
     * reference targets were resolved in their role's scope and the [deferredWrites] constraint handlers ran
     * (their warnings go to [warnings]), plus the warning for the references still unresolved.
     * Runs in a command.
     */
    internal fun insertedConsoleCommandInfo(
        mpsProject: MPSProject,
        command: SNode,
        deferredWrites: DeferredConstraintWrites? = null,
        warnings: MutableList<String>? = null,
        explicitTargets: Set<Pair<SNode, SReferenceLink>> = emptySet(),
    ): Pair<JsonObject, String?> {
        val fixResult = performFixReferencesAndDeferredHandlers(mpsProject, command, deferredWrites, warnings, explicitTargets)
        return withFixReferencesInfo(nodeInfoJsonObject(command, mpsProject), fixResult) to
            unresolvedConsoleReferencesWarning(fixResult.stillBroken)
    }

    private fun unresolvedConsoleReferencesWarning(stillBroken: Int): String? =
        if (stillBroken == 0) null else
            "$stillBroken reference(s) in the inserted command do not resolve (fixReferences.stillBroken). The console cannot " +
                "compile the command like this, so mps_mcp_run_console_command would fail. Check it with " +
                "mps_mcp_check_root_node_problems on the returned reference, and give each target as an r: node reference " +
                "or fix it with mps_mcp_update_node."

    @McpTool
    @McpDescription(
        """
        Clears the MPS Console — exactly as the Console toolbar's Clear button. **This deletes the user's console history** (every executed command and its response), and Ctrl+Z in the Console does not bring it back. Look at it first with `mps_mcp_get_console_history`, and check what would go with `dryRun`. The current input command survives, as with the button, unless `clearInput=true` removes it too. The console model then keeps only the built-in devkits plus the imports and used languages the remaining input references; the console module's module dependencies stay, so names that resolved through them still resolve. Use `clearInput=true` before a clean check of which imports a command needs. Every reference into the console except the kept input command is invalid afterwards. A plugin reload (`mps_mcp_reload_all`) restores the history as it was loaded when the project opened. Refused with `INVALID_REQUEST` (except on `dryRun`) while a command started by `mps_mcp_run_console_command` is still running. Requires the MPS Console plugin. Returns `historyEntriesRemoved` (executed commands), `responsesRemoved`, and `inputKept`.
    """
    )
    suspend fun mps_mcp_clear_console(
        @McpDescription("Optional: if true, also remove the current input command, so the console keeps no imports beyond the built-in ones. Default: false (the input stays, as with the Clear button).") clearInput: Boolean = false,
        @McpDescription("Optional: if true, only report what would be removed, without changing the console. Default: false.") dryRun: Boolean = false
    ): String {
        rejectUnknownTopLevelParameters("mps_mcp_clear_console")?.let { return it }
        currentCoroutineContext().reportToolActivity("Clearing the MPS console")
        val project = currentCoroutineContext().project
        return McpCallOutcomes.record(try {
            var reply: String = errJson("Clearing the MPS console did not complete", McpErrorCode.INTERNAL_ERROR)
            withModalTimeoutOnEdt {
                val console = when (val r = resolveConsoleEditableTab(project)) {
                    is ConsoleResolution.Ok -> r
                    is ConsoleResolution.Err -> {
                        reply = r.errJson
                        return@withModalTimeoutOnEdt
                    }
                }
                if (!isDialogConsoleTab(console.tab)) {
                    reply = errJson(
                        "The current MPS Console tab (${console.tab.javaClass.simpleName}) cannot be cleared; only a dialog tab has a history to clear.",
                        McpErrorCode.INVALID_REQUEST
                    )
                    return@withModalTimeoutOnEdt
                }
                val mpsProject = ProjectHelper.fromIdeaProject(project) ?: run {
                    reply = errJson("No MPS project available", McpErrorCode.NOT_FOUND)
                    return@withModalTimeoutOnEdt
                }
                if (!dryRun) {
                    consoleRunInFlightError(mpsProject, "clearing the Console")?.let {
                        reply = it
                        return@withModalTimeoutOnEdt
                    }
                }
                val clearCommand = {
                    val items = consoleHistoryItems(console.consoleModel)
                    val commands = items.count { isConsoleCommandHolder(it) }
                    val input = currentConsoleCommand(console.consoleModel)
                    if (!dryRun) {
                        val clear = console.tab.javaClass.getMethod("clear")
                        if (clearInput) input?.delete()
                        clear.invoke(console.tab)
                    }
                    jsonObject {
                        addProperty("historyEntriesRemoved", commands)
                        addProperty("responsesRemoved", items.size - commands)
                        addProperty("inputKept", input != null && !clearInput)
                        if (dryRun) addProperty("dryRun", true)
                    }
                }
                // Mirror ConsoleClear_Action's UNDO_PROJECT access; a dry run only reads.
                val data = try {
                    if (dryRun) {
                        mpsProject.modelAccess.computeReadAction(clearCommand)
                    } else {
                        var result: JsonObject? = null
                        mpsProject.modelAccess.executeCommand { result = clearCommand() }
                        result!!
                    }
                } catch (e: ReflectiveOperationException) {
                    reply = errJson(
                        "Failed to clear the MPS Console: ${reflectionFailureDetail(e)}",
                        McpErrorCode.INTERNAL_ERROR
                    )
                    return@withModalTimeoutOnEdt
                }
                reply = okJson(data, warnings = CLEAR_CONSOLE_WARNINGS)
            }
            reply
        } catch (e: Exception) {
            toolFailure("Clearing the MPS console", e)
        })
    }

    /** True when [tab] is a `DialogConsoleTab`, the only console tab `clear()` exists on. Checked by name: the console plugin is optional. */
    private fun isDialogConsoleTab(tab: Any): Boolean =
        generateSequence<Class<*>>(tab.javaClass) { it.superclass }.any { it.name == DIALOG_CONSOLE_TAB_FQN }

    /**
     * A console node preview. [complete] is true when [text] equals the trimmed `mps_mcp_print_node` PLAIN TEXT,
     * i.e. nothing was cut and the rendering had no line breaks or whitespace runs to collapse.
     */
    private class ConsolePreview(val text: String, val complete: Boolean) {
        fun addTo(obj: JsonObject) {
            obj.addProperty("preview", text)
            obj.addProperty("previewComplete", complete)
        }
    }

    /**
     * Best-effort one-line notational preview of a console command or response node (truncated to 200 chars), rendered
     * via the same headless editor projection as `mps_mcp_print_node`'s PLAIN TEXT format. Returns null on
     * any rendering failure — a preview is a convenience and must never fail the listing. Must run on the
     * EDT under a read action.
     */
    private fun consoleNodePreview(repository: SRepository, node: SNode): ConsolePreview? {
        return try {
            val component = HeadlessEditorComponent(repository)
            try {
                component.editNode(node)
                val raw = component.rootCell.renderText().getText().trim()
                val text = raw.replace(Regex("\\s+"), " ")
                when {
                    text.isEmpty() -> null
                    text.length > 200 -> ConsolePreview(text.take(200) + "…", complete = false)
                    else -> ConsolePreview(text, complete = text == raw)
                }
            } finally {
                component.dispose()
            }
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            null
        }
    }

    internal sealed class ConsoleCommandInstantiation {
        class Ok(val command: SNode, val undoImports: () -> Unit) : ConsoleCommandInstantiation()
        class Err(val errJson: String) : ConsoleCommandInstantiation()
    }

    /**
     * Classifies [blueprints] into a console `Command` (directly or wrapped in a `BLCommand` block)
     * and instantiates the detached command node against [consoleModel], rolling back any
     * auto-imported languages via [ConceptGate.undoImports] if instantiation or `Command` validation
     * fails. With [deferredWrites], the blueprint's property and reference writes are recorded there for
     * [insertedConsoleCommandInfo] to run their constraint handlers once the command is attached.
     */
    internal fun instantiateConsoleCommand(
        blueprints: List<JsonObject>,
        consoleModel: SModel,
        mpsProject: MPSProject,
        dryRun: Boolean,
        warnings: MutableList<String>,
        commandConcept: org.jetbrains.mps.openapi.language.SAbstractConcept = consoleCommandConcept(),
        wrapStatements: (List<JsonObject>) -> JsonObject = ::wrapStatementsInBlockCommand,
        deferredWrites: DeferredConstraintWrites? = null,
        explicitTargets: MutableSet<Pair<SNode, SReferenceLink>>? = null,
    ): ConsoleCommandInstantiation {
        // The command holder accepts one Command. A single blueprint that already is a
        // Command (e.g. BLExpression) is inserted as-is; anything else — a single non-Command
        // node or several nodes — is treated as baseLanguage statement(s) and wrapped in a
        // BLCommand ({ … } block), which is how multiple statements form one console command.
        val blueprint: JsonObject = if (blueprints.size == 1) {
            val only = blueprints[0]
            val onlyConcept = resolveBlueprintConcept(consoleModel, only, commandConcept)
            when {
                // Unresolved concept: instantiate the user blueprint directly so the error
                // names their concept, not the synthesized wrapper.
                onlyConcept == null -> only
                onlyConcept.isSubConceptOf(commandConcept) -> only
                else -> wrapStatements(blueprints)
            }
        } else {
            wrapStatements(blueprints)
        }

        // Mirror mps_mcp_insert_root_node_from_json: catch every instantiation failure here
        // (including McpUserException) so nothing escapes the command and trips
        // ActionDispatcher's "Action dispatch failed" log; the message still carries the
        // specific cause. Cancellation is rethrown so coroutine cancellation is honoured.
        // Collected on both paths so a node-factory failure is reported for a real insert too.
        val gate = ConceptGate(mpsProject)
        val command = try {
            instantiateNode(
                blueprint,
                consoleModel,
                dryRun,
                jsonPath = "$",
                warnings = warnings,
                mpsProject = null,
                gate = gate,
                deferredWrites = deferredWrites,
                explicitTargets = explicitTargets,
            )
        } catch (t: Throwable) {
            gate.undoImports()
            if (t !is Exception) throw t
            return ConsoleCommandInstantiation.Err(
                instantiationFailed("Failed to instantiate console command from JSON", t, warnings)
            )
        }

        // Defensive: the wrap path always yields a Command (BLCommand), and the direct path
        // only runs when the concept is already a Command — but guard the insert anyway so a
        // surprising concept produces a clear message instead of an opaque insertCommand failure.
        if (!command.concept.isSubConceptOf(commandConcept)) {
            gate.undoImports()
            return ConsoleCommandInstantiation.Err(
                errJson(
                    "Concept '${command.concept.name}' cannot be used as a console command; provide a " +
                        "console Command (subconcept of '${commandConcept.name}') or one or more " +
                        "baseLanguage statements to wrap in a block.",
                    McpErrorCode.INVALID_REQUEST
                )
            )
        }
        return ConsoleCommandInstantiation.Ok(command) { gate.undoImports() }
    }

    /**
     * Resolves the concept named by a blueprint's `conceptReference` (preferred) / `concept` field,
     * without instantiating it — used only to decide whether a single blueprint is already a console
     * Command (insert as-is) or a statement to wrap. Mirrors [instantiateNode]'s resolution order, so
     * the classification matches what instantiation would produce. Returns null if neither resolves.
     */
    internal fun resolveBlueprintConcept(
        model: SModel,
        blueprint: JsonObject,
        commandConcept: org.jetbrains.mps.openapi.language.SAbstractConcept = consoleCommandConcept()
    ): SConcept? {
        val repository = model.repository
        val conceptRef = blueprintStringField(blueprint, "conceptReference")
        val conceptName = blueprintStringField(blueprint, "concept")
        val byRef = if (!conceptRef.isNullOrBlank() && !isUnqualifiedConceptName(conceptRef)) {
            resolveConcept(repository, conceptRef) as? SConcept
        } else {
            null
        }
        if (byRef != null) return byRef
        if (conceptName.isNullOrBlank()) return null
        if (isUnqualifiedConceptName(conceptName)) {
            return when (val resolved = resolveShortConceptInScope(repository, model, conceptName) { isConcreteConcept(it, repository) }) {
                is ShortConceptResolution.Resolved -> resolved.concept as? SConcept
                is ShortConceptResolution.Ambiguous -> {
                    val statementConcept = resolveConcept(repository, STATEMENT_CONCEPT)
                    if (statementConcept != null && resolved.candidates.none { it.isSubConceptOf(commandConcept) }) {
                        resolved.candidates.singleOrNull { it.isSubConceptOf(statementConcept) } as? SConcept
                    } else {
                        null
                    }
                }
                else -> null
            }
        }
        return resolveConcept(repository, conceptName) as? SConcept
    }

    private fun blueprintStringField(blueprint: JsonObject, field: String): String? {
        val element = blueprint.get(field) ?: return null
        return if (element.isJsonPrimitive && element.asJsonPrimitive.isString) element.asString else null
    }

    /**
     * Builds a `BLCommand` blueprint (`{ … }` block) whose baseLanguage `StatementList` body holds the
     * given statement blueprints, so several statements become one console command. The wrapper is
     * itself a node blueprint, so [instantiateNode] handles language imports and the per-statement
     * assignability check (each must be a baseLanguage `Statement`) — link roles resolve by name, so
     * no console/baseLanguage meta-ids are hard-coded here.
     */
    private fun wrapStatementsInBlockCommand(statements: List<JsonObject>): JsonObject {
        val statementNodes = JsonArray().apply { statements.forEach { add(it) } }
        val statementList = jsonObject {
            addProperty("concept", STATEMENT_LIST_CONCEPT)
            add("children", JsonArray().apply {
                add(jsonObject {
                    addProperty("role", "statement")
                    add("nodes", statementNodes)
                })
            })
        }
        return jsonObject {
            addProperty("concept", BL_COMMAND_CONCEPT)
            add("children", JsonArray().apply {
                add(jsonObject {
                    addProperty("role", "body")
                    add("nodes", JsonArray().apply { add(statementList) })
                })
            })
        }
    }
}

private fun msSince(nanos: Long): Long = (System.nanoTime() - nanos) / 1_000_000
