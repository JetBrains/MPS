package jetbrains.mps.agents.mcp.tools

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import com.intellij.ide.RecentProjectsManager
import com.intellij.ide.actions.CloseProjectAction
import com.intellij.mcpserver.annotations.McpDescription
import com.intellij.mcpserver.annotations.McpTool
import com.intellij.mcpserver.projectOrNull
import com.intellij.mcpserver.reportToolActivity
import com.intellij.openapi.actionSystem.impl.SimpleDataContext
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.application.PathManager
import com.intellij.openapi.application.WriteIntentReadAction
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.project.ex.ProjectManagerEx
import com.intellij.openapi.wm.WindowManager
import com.intellij.openapi.wm.impl.welcomeScreen.WelcomeFrame
import jetbrains.mps.agents.mcp.tools.common.AbstractOps
import jetbrains.mps.agents.mcp.tools.common.IdeLogReader
import jetbrains.mps.agents.mcp.tools.common.RequiredParameter
import jetbrains.mps.agents.mcp.tools.common.TransientModelsOps
import jetbrains.mps.agents.mcp.tools.config.AgentConfigRootResolver
import jetbrains.mps.agents.mcp.tools.logging.McpCallOutcomes
import jetbrains.mps.extapi.model.GeneratableSModel
import jetbrains.mps.extapi.module.TransientSModule
import jetbrains.mps.ide.project.ProjectHelper
import jetbrains.mps.project.AbstractModule
import jetbrains.mps.project.DevKit
import jetbrains.mps.project.MPSProject
import jetbrains.mps.project.Solution
import jetbrains.mps.project.facets.JavaModuleFacet
import jetbrains.mps.project.structure.modules.DevkitDescriptor
import jetbrains.mps.project.structure.modules.GeneratorDescriptor
import jetbrains.mps.project.structure.modules.LanguageDescriptor
import jetbrains.mps.smodel.Generator
import jetbrains.mps.smodel.Language
import jetbrains.mps.smodel.SModelInternal
import jetbrains.mps.workbench.action.ActionUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.jetbrains.mps.openapi.language.SAbstractConcept
import org.jetbrains.mps.openapi.model.SModel
import org.jetbrains.mps.openapi.model.SNode
import org.jetbrains.mps.openapi.module.SModule
import org.jetbrains.mps.openapi.module.SRepository
import org.jetbrains.mps.openapi.persistence.PersistenceFacade
import java.lang.management.ManagementFactory
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// MCP tool methods use snake_case names because they are part of the public MCP protocol
// surface, and they are invoked via reflection by the MCP server framework, so static
// analysis flags them as "never used".
@Suppress("FunctionName", "unused")
class MPSProjectMcpToolset(
    private val runtimeVersionSource: () -> MpsRuntimeVersion? = { MpsRuntimeVersion.fromApplicationOrNull() },
    // PathManager honours -Didea.log.path and falls back to the OS default for the paths selector.
    private val ideLogDirectorySource: () -> Path = { Paths.get(PathManager.getLogPath()) },
    // idea.log outlives the process writing it, so read_ide_log needs this IDE's start to say which
    // records are its own; the toolset runs in the IDE process, hence the JVM start.
    private val ideStartTimeSource: () -> LocalDateTime = ::currentIdeStartTime,
    private val closeProjectTimeoutMs: Long = CLOSE_PROJECT_TIMEOUT_MS,
) : AbstractOps() {

    @McpTool
    @McpDescription(
        """
        Lists IDE projects currently open in this MPS MCP server and identifies which of them have
        an MPS project counterpart. Use this before MPS work when an agent starts at a repository /
        workspace root that may contain several MPS project subdirectories. The `mpsProjectBaseDirectory`
        value is the path to pass through the MCP host's `projectPath` selector for ordinary
        `mps_mcp_*` tools; `agentConfigRoot` is the repository/workspace root where
        `mps_mcp_initialize_project_for_agents.targetDirectory` belongs. Top-level `mpsVersion`,
        `mpsBuild`, and `mpsEap` are this IDE's identity, not a property of any listed project;
        all three are omitted when the IDE cannot report them. Top-level `mcpToolsVersion` is the
        version of the loaded MCP tools plugin, which ships the skill catalog (omitted when unknown).
        Read the running version here — do not call the initializer for it. The installed skills
        are current only when the `build` and `pluginVersion` lines of `MPS_MCP_SKILL_VERSION.txt`
        equal `mpsBuild` and `mcpToolsVersion` — use exact string equality to decide whether they
        match (any difference matters, and plain text sorting puts `261.27258.999` after
        `261.27258.1000`). A differing `pluginVersion`
        — or a stamp without a `pluginVersion` line while `mcpToolsVersion` is present (such as from
        an older bundled copy) — is a real mismatch even when `build` matches `mpsBuild`, because
        the plugin ships the skill catalog; do not ignore or postpone it because `build` matches.
        When `build` or `pluginVersion` differs, before starting substantial MPS work, report both
        versions, recommend refreshing the skills now so they match the loaded plugin, and ask to
        run the refresh first; proceed with the existing skills only if the user declines (never
        refresh silently). This takes precedence over older installed `AGENTS.md` files that check
        only `build` or defer refreshes.
        Top-level `logDirectory` (absolute) and `logFile`
        (`<logDirectory>/idea.log`, the live IDE log; rotated files are `idea.1.log`, `idea.2.log`, …
        in the same directory) locate the IDE log, which is IDE-wide and omitted when unavailable;
        the MCP `read_file` tool reads it only when it lies inside a project/library/SDK root,
        otherwise a host shell is needed.
    """
    )
    suspend fun mps_mcp_list_open_projects(): String {
        rejectUnknownTopLevelParameters("mps_mcp_list_open_projects")?.let { return it }
        val currentIdeaProject = currentIdeaProjectOrNull()
        return McpCallOutcomes.record(
            try {
                val projects = ProjectManager.getInstance().openProjects
                    .sortedWith(compareBy({ it.basePath ?: "" }, { it.name }))
                val array = JsonArray()
                var mpsProjectCount = 0
                for (ideaProject in projects) {
                    val projectJson = describeOpenProjectSafely(ideaProject, currentIdeaProject)
                    if (projectJson.get("hasMpsProject")?.asBoolean == true) mpsProjectCount++
                    array.add(projectJson)
                }
                okJson(jsonObject {
                    addProperty("projectCount", projects.size)
                    addProperty("mpsProjectCount", mpsProjectCount)
                    // IDE identity, not a per-project field. Omitted entirely when unavailable.
                    runtimeVersionSource()?.let { identity ->
                        addProperty("mpsVersion", identity.version)
                        addProperty("mpsBuild", identity.build)
                        addProperty("mpsEap", identity.eap)
                        identity.pluginVersion?.let { addProperty("mcpToolsVersion", it) }
                    }
                    ideLogDirectoryOrNull()?.let { logDirectory ->
                        addProperty("logDirectory", logDirectory.toString())
                        addProperty("logFile", logDirectory.resolve(IDE_LOG_FILE_NAME).toString())
                    }
                    add("projects", array)
                })
            } catch (e: Throwable) {
                rethrowIfCancellation(e)
                toolFailure("listing open MPS projects", e)
            }
        )
    }

    @McpTool
    @McpDescription(
        """
        Read-only: returns the tail of this IDE's own log (`idea.log`) as parsed records, filtered by
        time, level and regex. No path is needed, and it works for a standalone MPS whose log lies
        outside every project root, where the MCP `read_file` tool refuses the path and no terminal
        tool exists. Use it when an envelope says ok but the effect is missing, when a skill says an
        error "surfaces only in idea.log", and to verify a write call: right after the call, pass
        `sinceMinutes` covering the call window with `minLevel="WARN"` (optionally `grep` for the
        tool, concept or model you touched) and treat a WARN/SEVERE record naming what you touched
        as a failure whatever the envelope said; unrelated background noise is common. A record is
        one timestamped line plus its continuation lines (stack trace), returned as
        `{ts, level, category, message, stackTrace?}`, in file order (chronological up to a few ms of
        thread skew). `idea.log` is not truncated on IDE start, so it may also hold the end of the
        previous session; the time bound is wall-clock and cannot separate them, so every record
        logged before *this* IDE started carries `previousSession: true` (`previousSessionRecords`
        counts the flagged records among those returned, after the tail cut; absent when none) and `ideStartTimestamp` names that start. When verifying a
        write, ignore the flagged records — they are the previous process's shutdown, not your call —
        and pass `since` = `ideStartTimestamp` to read the current session only. Rotation is handled: the log
        rolls over at 10 MB into `idea.1.log`, `idea.2.log`, …; with a time bound the read continues
        into older files until the bound is covered (at most 5 files / 60 MB), without one it reads
        `idea.log` and, if that does not fill the tail, `idea.1.log`. `data` carries `logFile`,
        `logDirectory`, `ideStartTimestamp` and, when any, `previousSessionRecords`, `filesRead`,
        `totalRecordsScanned`, `returnedRecords`, `truncatedByTail`, `firstTimestamp`/`lastTimestamp`,
        `levelCounts` and `records`; `details` repeats the summary so it stays visible when a large
        result is saved to a temp file.
    """
    )
    suspend fun mps_mcp_read_ide_log(
        @McpDescription("How many log records (a record is a timestamped line plus its stack trace), counted from the end, to return after filtering. 1..5000, default 200.") tailLines: Int = 200,
        @McpDescription("Only records from the last N minutes (IDE clock), N >= 1; omit it for no time bound. Combinable with `since` (the later bound wins) and with tailLines, which applies after the time filter.") sinceMinutes: Int? = null,
        @McpDescription("Only records at or after this local date-time: ISO-8601 (`2026-10-08T14:05:00`) or the log's own form (`2026-10-08 14:05:00` or `2026-10-08 14:05:00,123`). With `sinceMinutes`, the later bound wins.") since: String? = null,
        @McpDescription("Lowest level to return, case-insensitive: TRACE, DEBUG or FINE (all), INFO (default), WARN, ERROR or SEVERE (the same rank: logged errors).") minLevel: String = "INFO",
        @McpDescription("Java regex; a record is kept when it finds a match in the record's first line or in any stack-trace line, so a class name deep in a trace matches.") grep: String? = null,
        @McpDescription("When false, return only each record's first line, without `stackTrace` (default true).") includeStackTraces: Boolean = true,
        @McpDescription("Inline the result in `data` when it is at most this many characters; larger results are saved to a temp file whose path is returned instead (default 20000).") maxInlineBytes: Int = DEFAULT_MAX_INLINE_BYTES
    ): String {
        rejectUnknownTopLevelParameters("mps_mcp_read_ide_log")?.let { return it }
        val query = try {
            require(tailLines in 1..IdeLogReader.MAX_TAIL_RECORDS) {
                "Invalid tailLines $tailLines: must be between 1 and ${IdeLogReader.MAX_TAIL_RECORDS}"
            }
            require(sinceMinutes == null || sinceMinutes >= 1) { "Invalid sinceMinutes $sinceMinutes: must be at least 1; omit it for no time bound" }
            val bounds = listOfNotNull(
                sinceMinutes?.let { LocalDateTime.now().minusMinutes(it.toLong()) },
                since?.takeIf { it.isNotBlank() }?.let { IdeLogReader.parseSince(it) },
            )
            IdeLogReader.Query(
                tailRecords = tailLines,
                since = bounds.maxOrNull(),
                minLevel = IdeLogReader.Level.parse(minLevel),
                grep = grep?.takeIf { it.isNotEmpty() }?.let { IdeLogReader.parseGrep(it) },
                ideStart = ideStartTimeSource(),
            )
        } catch (e: IllegalArgumentException) {
            return McpCallOutcomes.record(errJson(e.message, McpErrorCode.INVALID_REQUEST))
        }
        return McpCallOutcomes.record(
            try {
                withContext(Dispatchers.IO) { readIdeLog(query, includeStackTraces, maxInlineBytes) }
            } catch (e: Throwable) {
                rethrowIfCancellation(e)
                toolFailure("reading the IDE log", e)
            }
        )
    }

    private fun readIdeLog(query: IdeLogReader.Query, includeStackTraces: Boolean, maxInlineBytes: Int): String {
        val directory = ideLogDirectoryOrNull()
            ?: return errJson("The IDE reports no log directory", McpErrorCode.NOT_FOUND)
        val logFile = directory.resolve(IDE_LOG_FILE_NAME)
        if (!Files.isRegularFile(logFile)) {
            return errJson(
                "No $IDE_LOG_FILE_NAME in the IDE log directory $directory",
                McpErrorCode.NOT_FOUND,
                details = mapOf("logDirectory" to directory.toString()),
            )
        }
        val result = IdeLogReader.read(directory, query)
        val levelCounts = linkedMapOf<String, Int>()
        val records = JsonArray()
        for (record in result.records) {
            levelCounts.merge(record.level, 1, Int::plus)
            records.add(jsonObject {
                addProperty("ts", record.timestampText)
                if (record.previousSession) addProperty("previousSession", true)
                addProperty("level", record.level)
                addProperty("category", record.category)
                addProperty("message", record.message)
                if (includeStackTraces && record.continuation.isNotEmpty()) {
                    addProperty("stackTrace", record.continuation.joinToString("\n"))
                }
            })
        }
        val filesRead = result.filesRead.map { it.toString() }
        val summary = linkedMapOf<String, Any?>(
            "filesRead" to filesRead,
            "totalRecordsScanned" to result.totalRecordsScanned,
            "returnedRecords" to result.records.size,
            "truncatedByTail" to result.truncatedByTail,
            "levelCounts" to levelCounts,
        )
        if (result.readLimitReached) summary["readLimitReached"] = true
        val ideStartTimestamp = query.ideStart?.let { IdeLogReader.formatTimestamp(it) }
        ideStartTimestamp?.let { summary["ideStartTimestamp"] = it }
        if (result.previousSessionRecords > 0) summary["previousSessionRecords"] = result.previousSessionRecords
        val data = jsonObject {
            addProperty("logFile", logFile.toString())
            addProperty("logDirectory", directory.toString())
            ideStartTimestamp?.let { addProperty("ideStartTimestamp", it) }
            add("filesRead", JsonArray().apply { filesRead.forEach(::add) })
            addProperty("totalRecordsScanned", result.totalRecordsScanned)
            addProperty("returnedRecords", result.records.size)
            if (result.previousSessionRecords > 0) addProperty("previousSessionRecords", result.previousSessionRecords)
            addProperty("truncatedByTail", result.truncatedByTail)
            if (result.readLimitReached) addProperty("readLimitReached", true)
            result.records.firstOrNull()?.let { addProperty("firstTimestamp", it.timestampText) }
            result.records.lastOrNull()?.let { addProperty("lastTimestamp", it.timestampText) }
            add("levelCounts", JsonObject().apply { levelCounts.forEach { (level, count) -> addProperty(level, count) } })
            add("records", records)
        }
        return finalizeResult(data.toString(), maxInlineBytes, details = summary)
    }

    @McpTool
    @McpDescription(
        """
        Primary tool for project discovery, name-based searching, dependency analysis, and shortened-name expansion (e.g. `j.m.l.core` → `jetbrains.mps.lang.core`). `data` is inline when the serialized dump is <= `maxInlineBytes` (default 20000), otherwise a temp-file path (which keeps large dumps below the MCP response-size limit). Use `startingPoint` (a module/model/node reference) to scope the dump; use the `include...` flags to control depth. Keep `include...` flags false for fast project-wide discovery. Two projection knobs cut the payload without changing the envelope: `nodeDetail="names"` reduces every node record to name/concept/reference (the cheap way to list a model's roots and their ids), and `nodeDepth` bounds how far `includeNodes` inlines the AST. The node dump is JSON for scripts (`scripts/mps_dump.py`); to read a model or module (roots, structure, ids, reference targets), use `mps_mcp_get_compact_project_structure`. Every Language module carries a `languageVersion` field (emitted without `includeDependencies`): the language's OWN version integer, the one a migration script's `fromVersion` gates on and the one `mps_mcp_update_module` SYNC_VERSION derives from the migration scripts. Do not confuse it with the consumer-side `usedLanguages[].version` stamps below, which say which version of some *other* language a module was last migrated against. With `includeDependencies`, each model's `usedLanguages` lists directly-used languages plus used devkits; every devkit entry (`kind: devkit`) carries a `providedLanguages` array enumerating the languages it brings into scope transitively (including via extended devkits), so a language already supplied by a devkit need not be imported again. A model's reported `name` is its full name including any stereotype (e.g. `foo.bar@tests`, `foo.bar@generator`); pass that exact name (stereotype included) when addressing the model. Transient models a make kept (`mps_mcp_generation` TRANSIENT_MODELS) are addressed by reference only: a `startingPoint` that references a transient module, model or node is dumped without `includeStubModules`, their records carry `transient: true`, and `includeStubModules=true` lists transient modules under kind `transient`. See `mps-mcp-workflow/references/finding-things.md` for the name-resolution protocol.
    """
    )
    suspend fun mps_mcp_get_project_structure(
        @McpDescription("Include non-project modules visible in the shared repository: read-only libraries/stubs and modules from other open MPS projects.") includeStubModules: Boolean = false,
        @McpDescription("Include models within modules.") includeModels: Boolean = false,
        @McpDescription("Include module/model dependencies and used languages. Leave it off for orientation (which modules and models exist): it adds a dependency block to every module and model.") includeDependencies: Boolean = false,
        @McpDescription("Include root nodes of models.") includeRootNodes: Boolean = false,
        @McpDescription("Include all nodes (full AST), inlined under each root's containment roles. Implies includeRootNodes (and includeModels for module/project dumps). Unbounded unless you pass nodeDepth, so prefer scoping with `startingPoint`, `nodeDetail` and `nodeDepth`. To read the nodes rather than process them, use `mps_mcp_get_compact_project_structure` (a model or module) or `mps_mcp_print_node` format AGENTIC VIEW (one root). Warning: can be extremely large.") includeNodes: Boolean = false,
        @McpDescription(
            "Optional starting point: a persistent reference (module/model/root-node/node id) or a plain name. " +
                    "A plain NAME is resolved in the order node -> model -> module, so a name shared by a model and a " +
                    "module resolves to the MODEL. To target a module unambiguously, pass its persistent reference " +
                    "(<uuid>(<name>)) or use the 'moduleKind' filter (with startingPoint null). Scope heavy 'include...' " +
                    "flags by passing a startingPoint."
        ) startingPoint: String? = null,
        @McpDescription("Optional filter by module kind (Solution, Language, DevKit, Generator, or transient with includeStubModules). Only used if startingPoint is null.") moduleKind: String? = null,
        @McpDescription("Projection of every node record: \"full\" (default) for the complete records, or \"names\" for name/concept/reference only — no docs (so no concept deprecation), no properties or references, and no child-role metadata: with includeNodes a child role is just its `role` name beside `nodes` / `children`. Use \"names\" with includeRootNodes to list a model's roots and their ids cheaply as JSON (to read a model's roots as text, use mps_mcp_get_compact_project_structure with nodeDepth=0).") nodeDetail: String = NODE_DETAIL_FULL,
        @McpDescription("With includeNodes, how many levels to inline below each root: -1 (default) for the whole tree, 0 for the root record alone, n for n levels. At the cut-off a role lists its children as {name, reference} and is marked childrenTruncated.") nodeDepth: Int = -1,
        @McpDescription("Inline the dump in `data` when it is at most this many characters; larger dumps are saved to a temp file whose path is returned instead (default 20000).") maxInlineBytes: Int = DEFAULT_MAX_INLINE_BYTES
    ): String {
        rejectUnknownTopLevelParameters("mps_mcp_get_project_structure")?.let { return it }
        if (!startingPoint.isNullOrBlank() && !moduleKind.isNullOrBlank()) {
            return McpCallOutcomes.record(
                errJson(
                    "Parameters 'startingPoint' and 'moduleKind' cannot be used together.",
                    McpErrorCode.INVALID_REQUEST,
                )
            )
        }
        val names = when (nodeDetail.trim().lowercase()) {
            NODE_DETAIL_FULL -> false
            NODE_DETAIL_NAMES -> true
            // Recorded because this returns before withMpsProject, the only other call site that
            // reports the envelope to the call log (see McpCallOutcomes).
            else -> return McpCallOutcomes.record(
                errJson(
                    "Invalid nodeDetail '$nodeDetail'. Allowed values: $NODE_DETAIL_FULL, $NODE_DETAIL_NAMES",
                    McpErrorCode.INVALID_REQUEST,
                )
            )
        }
        val projection = NodeProjection.of(names, nodeDepth)
        // includeNodes (full AST) is only meaningful if we actually descend into models and
        // their root nodes. Treat it as implying includeRootNodes (and includeModels for
        // module/project dumps) so a caller that asks for nodes always gets the inlined trees
        // instead of a silent `rootNodesCount` summary.
        val effectiveIncludeRootNodes = includeRootNodes || includeNodes
        val effectiveIncludeModels = includeModels || includeRootNodes || includeNodes
        return withMpsProject("Getting MPS project structure") { mpsProject ->
            executeShortReadOnEdt(mpsProject) {
                // Concepts of printed nodes that are not loaded, for one envelope warning (D89).
                val unloadedConcepts = linkedSetOf<SAbstractConcept>()
                if (!startingPoint.isNullOrBlank()) {
                    when (val resolved = resolveStartingPoint(mpsProject, startingPoint, includeStubModules)) {
                        is StartingPoint.Node -> finalizeResult(
                            nodeHierarchyToJson(resolved.node, includeNodes, mpsProject, projection = projection, unloadedConcepts = unloadedConcepts),
                            maxInlineBytes, warnings = unloadedConceptsWarnings(unloadedConcepts),
                        )
                        is StartingPoint.Model -> finalizeResult(
                            modelToJson(mpsProject, resolved.model, effectiveIncludeRootNodes, includeNodes, includeDependencies, projection = projection, unloadedConcepts = unloadedConcepts),
                            maxInlineBytes, warnings = unloadedConceptsWarnings(unloadedConcepts),
                        )
                        is StartingPoint.Module -> finalizeResult(
                            moduleToJson(
                                mpsProject, resolved.module, effectiveIncludeModels, effectiveIncludeRootNodes, includeNodes, includeDependencies,
                                projection = projection, unloadedConcepts = unloadedConcepts,
                            ),
                            maxInlineBytes, warnings = unloadedConceptsWarnings(unloadedConcepts),
                        )
                        is StartingPoint.Rejected -> resolved.envelope
                    }
                } else {
                    val modules = if (includeStubModules) {
                        mpsProject.repository.modules
                    } else {
                        mpsProject.projectModulesWithGenerators
                    }
                    val filteredModules = if (!moduleKind.isNullOrBlank()) {
                        modules.filter { getModuleKind(it).equals(moduleKind, ignoreCase = true) }
                    } else {
                        modules
                    }

                    val json = JsonObject()
                    val moduleArray = JsonArray()
                    val cache = ProjectMembershipCache(mpsProject)
                    for (projectModule in filteredModules) {
                        moduleArray.add(
                            moduleJsonObject(
                                mpsProject,
                                projectModule,
                                effectiveIncludeModels,
                                effectiveIncludeRootNodes,
                                includeNodes,
                                includeDependencies,
                                cache,
                                projection,
                                unloadedConcepts
                            )
                        )
                    }
                    json.add("modules", moduleArray)
                    finalizeResult(json.toString(), maxInlineBytes, warnings = unloadedConceptsWarnings(unloadedConcepts))
                }
            }
        }
    }

    @McpTool
    @McpDescription(
        """
        Reads a model or a module as text: every root with its subtree, one line per node in the `AGENTIC VIEW` notation of `mps_mcp_print_node` (structure, node ids, reference targets, unset features), one section per model. Read-only text that no tool takes as input; JSON for scripts and blueprints stays `mps_mcp_get_project_structure` / `mps_mcp_print_node`.
        `nodeDepth` bounds the levels below each root. Above `maxInlineBytes` the printout is cut breadth-first across all roots (the roots first; a node with unprinted descendants ends in (+N)) instead of written to a file, unless even the root lines do not fit (then `data` is the path of a raw `.txt` file). A node reference prints that node as `mps_mcp_print_node` AGENTIC VIEW does.
        See `mps-mcp-workflow/references/analysis-tools/print-node-agentic-view.md`.
    """
    )
    suspend fun mps_mcp_get_compact_project_structure(
        @McpDescription("Required. A model reference or qualified model name, a module reference or name, or a node reference, resolved as by mps_mcp_get_project_structure (node, then model, then module); models and modules of libraries and other open projects, and transient models/modules/nodes (by reference), included.") startingPoint: String = "",
        @McpDescription("How many levels to print below each root: -1 (default) for the whole tree, 0 for the root lines only, n for n levels.") nodeDepth: Int = -1,
        @McpDescription("Inline the printout in `data` when it is at most this many characters (default 20000); a larger printout is cut instead of written to a file, unless even the root lines do not fit.") maxInlineBytes: Int = DEFAULT_MAX_INLINE_BYTES,
    ): String {
        rejectMissingParameters(
            "mps_mcp_get_compact_project_structure",
            RequiredParameter(
                "startingPoint",
                startingPoint,
                "a model reference or qualified model name, a module reference or name, or a node reference",
            ),
        )?.let { return it }
        rejectUnknownTopLevelParameters("mps_mcp_get_compact_project_structure")?.let { return it }
        return withMpsProject("Reading MPS project structure as AGENTIC VIEW") { mpsProject ->
            executeShortReadOnEdt(mpsProject) {
                val renderer = agenticViewRenderer(mpsProject)
                val rootsExceed = "The root lines alone exceed"
                val (rendering, floorExceeds, smaller) = when (val resolved = resolveStartingPoint(mpsProject, startingPoint, includeStubModules = true)) {
                    is StartingPoint.Node -> Triple(
                        renderer.render(resolved.node, nodeDepth), "The node alone exceeds", "print a child node for a smaller printout",
                    )
                    is StartingPoint.Model -> Triple(
                        renderer.render(listOf(resolved.model), nodeDepth), rootsExceed, "print the roots you need by their references for a smaller printout",
                    )
                    is StartingPoint.Module -> Triple(
                        renderer.render(resolved.module.models.toList(), nodeDepth, resolved.module.moduleName ?: ""), rootsExceed,
                        "print one of its models for a smaller printout",
                    )
                    is StartingPoint.Rejected -> return@executeShortReadOnEdt resolved.envelope
                }
                agenticViewResult(
                    rendering, maxInlineBytes, linkedMapOf("models" to rendering.sections.size, "roots" to rendering.roots), emptyList(),
                    floorExceeds, smaller,
                )
            }
        }
    }

    /** What a `startingPoint` resolved to: a node, a model, a module, or the error envelope to answer with. */
    private sealed interface StartingPoint {
        class Node(val node: SNode) : StartingPoint
        class Model(val model: SModel) : StartingPoint
        class Module(val module: SModule) : StartingPoint
        class Rejected(val envelope: String) : StartingPoint
    }

    /**
     * Resolves [startingPoint] as a transient node, model or module a make kept, else as a node, a model and a module,
     * in that order. Without [includeStubModules] only the selected project's models and modules are taken, and a
     * library or foreign one is rejected with a pointer to that flag rather than reported as unknown.
     */
    private fun resolveStartingPoint(mpsProject: MPSProject, startingPoint: String, includeStubModules: Boolean): StartingPoint {
        // A transient module, model or node a make kept belongs to no project, so the project-first
        // lookups below never return it; it is addressed by reference only.
        when (val transient = transientStartingPoint(mpsProject.repository, startingPoint)) {
            is SNode -> return StartingPoint.Node(transient)
            is SModel -> return StartingPoint.Model(transient)
            is SModule -> return StartingPoint.Module(transient)
        }
        val nodeRef = if (includeStubModules) {
            resolveNodeReferencePreferringProject(mpsProject, startingPoint)
        } else {
            resolveNodeReference(mpsProject, startingPoint)
        }
        nodeRef?.resolve(mpsProject.repository)?.let { return StartingPoint.Node(it) }

        val model = if (includeStubModules) {
            resolveModelPreferringProject(mpsProject, startingPoint)
        } else {
            resolveModel(mpsProject, startingPoint, projectOnly = true)
        }
        if (model != null) return StartingPoint.Model(model)

        val module = if (includeStubModules) {
            resolveModulePreferringProject(mpsProject, startingPoint)
        } else {
            resolveModule(mpsProject, startingPoint, projectOnly = true)
        }
        if (module != null) {
            return if (includeStubModules || isModuleInSelectedProject(mpsProject, module)) {
                StartingPoint.Module(module)
            } else {
                StartingPoint.Rejected(filteredOutStartingPoint(startingPoint, "module"))
            }
        }

        // A library/stub model or module (e.g. `jetbrains.mps.scope`) is only looked up
        // project-first above; say it exists instead of reporting it as unknown, so the
        // caller does not have to guess that includeStubModules was the missing flag.
        if (!includeStubModules) {
            val repository = mpsProject.repository
            when {
                resolveModel(repository, startingPoint) != null -> return StartingPoint.Rejected(filteredOutStartingPoint(startingPoint, "model"))
                resolveModule(repository, startingPoint) != null -> return StartingPoint.Rejected(filteredOutStartingPoint(startingPoint, "module"))
            }
        }
        return StartingPoint.Rejected(
            errJson("Starting point '$startingPoint' not found." + referenceNearMissHint(mpsProject, startingPoint), McpErrorCode.NOT_FOUND)
        )
    }

    /** The transient node, model or module [startingPoint] references persistently, or null for anything else. */
    private fun transientStartingPoint(repository: SRepository, startingPoint: String): Any? {
        val facade = PersistenceFacade.getInstance()
        fun <T> attempt(resolve: () -> T?): T? = try {
            resolve()
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            null
        }
        attempt { facade.createNodeReference(startingPoint).resolve(repository) }
            ?.takeIf { node -> node.model?.let(TransientModelsOps::isTransient) == true }
            ?.let { return it }
        attempt { facade.createModelReference(startingPoint).resolve(repository) }
            ?.takeIf(TransientModelsOps::isTransient)
            ?.let { return it }
        return attempt { facade.createModuleReference(startingPoint).resolve(repository) }?.takeIf { it is TransientSModule }
    }

    private fun filteredOutStartingPoint(startingPoint: String, kind: String): String = errJson(
        "Starting point '$startingPoint' resolved to a non-project $kind and was filtered out. Set 'includeStubModules' to true to include read-only libraries/stubs and modules from other open MPS projects.",
        McpErrorCode.NOT_FOUND
    )

    private fun moduleToJson(
        project: MPSProject,
        m: SModule,
        includeModels: Boolean,
        includeRootNodes: Boolean,
        includeNodes: Boolean,
        includeDependencies: Boolean,
        cache: ProjectMembershipCache? = null,
        projection: NodeProjection = NodeProjection.FULL,
        unloadedConcepts: MutableSet<SAbstractConcept>? = null
    ): String {
        return moduleJsonObject(project, m, includeModels, includeRootNodes, includeNodes, includeDependencies, cache, projection, unloadedConcepts).toString()
    }

    private fun moduleJsonObject(
        project: MPSProject,
        m: SModule,
        includeModels: Boolean,
        includeRootNodes: Boolean,
        includeNodes: Boolean,
        includeDependencies: Boolean,
        cache: ProjectMembershipCache? = null,
        projection: NodeProjection = NodeProjection.FULL,
        unloadedConcepts: MutableSet<SAbstractConcept>? = null
    ): JsonObject {
        val c = cache ?: ProjectMembershipCache(project)
        val vf = try {
            project.getVirtualFolder(m)
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            null
        }

        val obj = JsonObject()
        obj.addProperty("name", m.moduleName ?: "")
        obj.addProperty("reference", PersistenceFacade.getInstance().asString(m.moduleReference))
        if (vf != null) {
            obj.addProperty("virtualFolder", vf)
        }
        obj.addProperty("readOnly", m.isReadOnly)
        obj.addProperty("kind", getModuleKind(m))
        if (m is TransientSModule) obj.addProperty("transient", true)
        // Language-only, and emitted unconditionally (not gated on includeDependencies): this is
        // the language's OWN version integer, the one a MigrationScript's `fromVersion` gates on.
        // It is deliberately not behind the expensive dependency flag — discovery is exactly where
        // an agent needs to read it, and it must not be confused with the consumer-side
        // `usedLanguages[].version` stamps emitted below under includeDependencies.
        ((m as? AbstractModule)?.moduleDescriptor as? LanguageDescriptor)?.let {
            obj.addProperty("languageVersion", it.languageVersion)
        }
        addContainingProjectIfForeign(obj, project, m, cache = c)

        if (includeDependencies) {
            val descriptor = (m as? AbstractModule)?.moduleDescriptor

            obj.add(
                "dependencies",
                namedReferenceJsonArray(
                    items = descriptor?.dependencies ?: emptyList(),
                    itemName = { it.moduleRef.moduleName ?: "" },
                    itemReference = { PersistenceFacade.getInstance().asString(it.moduleRef) }
                ) {
                    addProperty("scope", it.scope.toString())
                    addProperty("reexport", it.isReexport)
                    addContainingProjectIfForeign(this, project, it.moduleRef.resolve(project.repository), cache = c)
                }
            )

            obj.add(
                "usedLanguages",
                namedReferenceJsonArray(
                    items = descriptor?.languageVersions?.entries ?: emptySet(),
                    itemName = { it.key.qualifiedName },
                    itemReference = { PersistenceFacade.getInstance().asString(it.key) }
                ) {
                    addProperty("version", it.value)
                    addContainingProjectIfForeign(this, project, it.key, project.repository, cache = c)
                }
            )

            obj.add(
                "usedDevkits",
                namedReferenceJsonArray(
                    items = descriptor?.usedDevkits ?: emptyList(),
                    itemName = { it.moduleName ?: "" },
                    itemReference = { PersistenceFacade.getInstance().asString(it) }
                ) {
                    addContainingProjectIfForeign(this, project, it.resolve(project.repository), cache = c)
                }
            )

            if (descriptor is LanguageDescriptor) {
                obj.add(
                    "extendedLanguages",
                    namedReferenceJsonArray(
                        items = descriptor.extendedLanguages,
                        itemName = { it.moduleName ?: "" },
                        itemReference = { PersistenceFacade.getInstance().asString(it) }
                    ) {
                        addContainingProjectIfForeign(this, project, it.resolve(project.repository), cache = c)
                    }
                )

                obj.add(
                    "runtimeModules",
                    namedReferenceJsonArray(
                        items = descriptor.runtimeModules,
                        itemName = { it.moduleName ?: "" },
                        itemReference = { PersistenceFacade.getInstance().asString(it) }
                    ) {
                        addContainingProjectIfForeign(this, project, it.resolve(project.repository), cache = c)
                    }
                )

                val accessoryModels = JsonArray()
                for (accessoryModel in descriptor.accessoryModels) {
                    accessoryModels.add(modelReferenceJsonObject(accessoryModel, project, c))
                }
                obj.add("accessoryModels", accessoryModels)
            }

            if (descriptor is GeneratorDescriptor) {
                obj.add(
                    "depGenerators",
                    namedReferenceJsonArray(
                        items = descriptor.depGenerators,
                        itemName = { it.moduleName ?: "" },
                        itemReference = { PersistenceFacade.getInstance().asString(it) }
                    ) {
                        addContainingProjectIfForeign(this, project, it.resolve(project.repository), cache = c)
                    }
                )
                obj.add("sourceLanguage", moduleReferenceJsonObject(descriptor.sourceLanguage, project, c))
            }

            if (descriptor is DevkitDescriptor) {
                obj.add(
                    "exportedLanguages",
                    namedReferenceJsonArray(
                        items = descriptor.exportedLanguages,
                        itemName = { it.moduleName ?: "" },
                        itemReference = { PersistenceFacade.getInstance().asString(it) }
                    ) {
                        addContainingProjectIfForeign(this, project, it.resolve(project.repository), cache = c)
                    }
                )
                obj.add(
                    "exportedSolutions",
                    namedReferenceJsonArray(
                        items = descriptor.exportedSolutions,
                        itemName = { it.moduleName ?: "" },
                        itemReference = { PersistenceFacade.getInstance().asString(it) }
                    ) {
                        addContainingProjectIfForeign(this, project, it.resolve(project.repository), cache = c)
                    }
                )
                obj.add(
                    "extendedDevkits",
                    namedReferenceJsonArray(
                        items = descriptor.extendedDevkits,
                        itemName = { it.moduleName ?: "" },
                        itemReference = { PersistenceFacade.getInstance().asString(it) }
                    ) {
                        addContainingProjectIfForeign(this, project, it.resolve(project.repository), cache = c)
                    }
                )
                descriptor.associatedGenPlan?.let {
                    obj.add("associatedGenPlan", modelReferenceJsonObject(it, project, c))
                }
            }
        }

        val facetsArray = JsonArray()
        project.modelAccess.runReadAction {
            for (facet in m.facets) {
                facetsArray.add(JsonPrimitive(facet.facetType))
            }
            obj.add("facets", facetsArray)
            val javaFacet = m.getFacet(JavaModuleFacet::class.java)
            if (javaFacet != null) {
                obj.addProperty("loadExtensions", javaFacet.loadExtensions.name)
            }
            if (m is Language) {
                val generators = JsonArray()
                for (gen in m.ownedGenerators) {
                    val genObj = JsonObject()
                    genObj.addProperty("name", gen.moduleName ?: "")
                    genObj.addProperty("reference", PersistenceFacade.getInstance().asString(gen.moduleReference))
                    addContainingProjectIfForeign(genObj, project, gen, cache = c)
                    generators.add(genObj)
                }
                obj.add("generators", generators)
            }
        }

        if (includeModels) {
            val models = JsonArray()
            for (model in m.models) {
                models.add(modelJsonObject(project, model, includeRootNodes, includeNodes, includeDependencies, c, projection, unloadedConcepts))
            }
            obj.add("models", models)
        } else {
            obj.addProperty("modelsCount", m.models.count())
        }
        return obj
    }

    private fun getModuleKind(m: SModule): String {
        return when (m) {
            is Solution -> "Solution"
            is Language -> "Language"
            is DevKit -> "DevKit"
            is Generator -> "Generator"
            is TransientSModule -> TRANSIENT_MODULE_KIND
            else -> m.javaClass.simpleName
        }
    }

    private suspend fun currentIdeaProjectOrNull(): com.intellij.openapi.project.Project? {
        return try {
            currentCoroutineContext().projectOrNull
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            null
        }
    }

    private fun ideLogDirectoryOrNull(): Path? = runCatching {
        ideLogDirectorySource().toAbsolutePath().normalize()
    }.getOrNull()

    /**
     * Builds the descriptor for [ideaProject], degrading to a minimal entry carrying an `error`
     * field if describing it throws — one unreadable project must not blank the whole listing,
     * since this tool exists precisely to disambiguate a confusing multi-project state.
     */
    private fun describeOpenProjectSafely(
        ideaProject: com.intellij.openapi.project.Project,
        currentIdeaProject: com.intellij.openapi.project.Project?
    ): JsonObject {
        return try {
            openProjectJsonObject(ideaProject, currentIdeaProject)
        } catch (e: Throwable) {
            rethrowIfCancellation(e)
            if (e is Error) throw e
            jsonObject {
                addProperty("ideaProjectName", ideaProject.name)
                addProperty("isCurrent", currentIdeaProject === ideaProject)
                addProperty("hasMpsProject", false)
                addProperty("error", "Failed to describe project: ${e.message ?: e.javaClass.simpleName}")
            }
        }
    }

    private fun openProjectJsonObject(
        ideaProject: com.intellij.openapi.project.Project,
        currentIdeaProject: com.intellij.openapi.project.Project?
    ): JsonObject {
        val mpsProject = ProjectHelper.fromIdeaProject(ideaProject)
        // The MCP host resolves the `projectPath` selector against Project.getBasePath() (see
        // com.intellij.mcpserver Fs_util.findMostRelevantProject, which keeps the open project whose
        // basePath is the longest prefix of the supplied path). So basePath — not the @Deprecated
        // MPSProject.getProjectFile()/presentableUrl — is the value agents must pass back; for a
        // directory-based MPS project the two coincide anyway.
        val ideaBase = normalizedPath(ideaProject.basePath)

        return jsonObject {
            addProperty("name", mpsProject?.name ?: ideaProject.name)
            addProperty("ideaProjectName", ideaProject.name)
            addProperty("hasMpsProject", mpsProject != null)
            addProperty("isCurrent", currentIdeaProject === ideaProject)
            // Path to pass as the host `projectPath` for mps_mcp_* tools: the project base directory
            // when this IDE project has an MPS counterpart, null otherwise.
            addProperty("mpsProjectBaseDirectory", if (mpsProject != null) ideaBase?.toString() else null)
            addProperty("ideaBasePath", ideaBase?.toString())
            addProperty("agentConfigRoot", ideaBase?.let { AgentConfigRootResolver.deriveAgentConfigRoot(it).toString() })
        }
    }

    private fun normalizedPath(path: String?): Path? {
        if (path.isNullOrBlank()) return null
        return try {
            Paths.get(path).toAbsolutePath().normalize()
        } catch (e: Throwable) {
            rethrowIfCancellation(e)
            null
        }
    }

    private fun modelToJson(
        project: MPSProject,
        model: SModel,
        includeRootNodes: Boolean,
        includeNodes: Boolean,
        includeDependencies: Boolean,
        cache: ProjectMembershipCache? = null,
        projection: NodeProjection = NodeProjection.FULL,
        unloadedConcepts: MutableSet<SAbstractConcept>? = null
    ): String {
        return modelJsonObject(project, model, includeRootNodes, includeNodes, includeDependencies, cache, projection, unloadedConcepts).toString()
    }

    private fun modelJsonObject(
        project: MPSProject,
        model: SModel,
        includeRootNodes: Boolean,
        includeNodes: Boolean,
        includeDependencies: Boolean,
        cache: ProjectMembershipCache? = null,
        projection: NodeProjection = NodeProjection.FULL,
        unloadedConcepts: MutableSet<SAbstractConcept>? = null
    ): JsonObject {
        val c = cache ?: ProjectMembershipCache(project)
        val obj = JsonObject()
        // Use the full model name (SModelName.value), which keeps the stereotype (e.g.
        // `foo@tests`, `bar@generator`). longName drops it, so a @tests/@generator model would
        // be reported under a name that cannot be addressed back. Stays consistent with
        // modelInfoJsonObject (create/update_model) and the persistent `reference` below.
        obj.addProperty("name", model.name.value)
        obj.addProperty("reference", PersistenceFacade.getInstance().asString(model.reference))
        obj.addProperty("readOnly", model.isReadOnly)
        if (TransientModelsOps.isTransient(model)) obj.addProperty("transient", true)
        if (model is GeneratableSModel && model.isDoNotGenerate) obj.addProperty("doNotGenerate", true)
        addContainingProjectIfForeign(obj, project, model, cache = c)

        if (includeDependencies) {
            val dependencies = JsonArray()
            if (model is SModelInternal) {
                for (modelImport in model.modelImports) {
                    dependencies.add(modelReferenceJsonObject(modelImport, project, c))
                }
            }
            obj.add("dependencies", dependencies)

            val usedLanguages = JsonArray()
            if (model is SModelInternal) {
                for (language in model.importedLanguageIds()) {
                    usedLanguages.add(languageReferenceJsonObject(language, project, c))
                }
                val repository = model.repository
                for (devkit in model.importedDevkits()) {
                    val devkitObj = moduleReferenceJsonObject(devkit, project, c)
                    devkitObj.addProperty("kind", "devkit")
                    // Expand the devkit into the languages it actually brings into the model's scope
                    // (transitively, including languages exported by extended devkits). A reader that
                    // sees only the devkit name cannot tell that a language is already available, which
                    // is what drives redundant mps_mcp_model_used_language ADD calls — those can only be
                    // answered after the fact with providedByDevKit. Surfacing the expansion lets the
                    // caller decide not to import a language a used devkit already supplies.
                    val dk = devkit.resolve(repository) as? DevKit
                    if (dk != null) {
                        val provided = JsonArray()
                        for (lang in dk.allExportedLanguageIds.sortedBy { it.qualifiedName }) {
                            provided.add(languageReferenceJsonObject(lang, project, c))
                        }
                        devkitObj.add("providedLanguages", provided)
                    }
                    usedLanguages.add(devkitObj)
                }
            }
            obj.add("usedLanguages", usedLanguages)

            obj.add(
                "engagedOnGenerationLanguages",
                namedReferenceJsonArray(
                    items = if (model is SModelInternal) model.languagesEngagedOnGeneration else emptyList(),
                    itemName = { it.qualifiedName },
                    itemReference = { PersistenceFacade.getInstance().asString(it) }
                ) {
                    addContainingProjectIfForeign(this, project, it, project.repository, cache = c)
                }
            )
        }

        if (includeRootNodes) {
            val rootNodes = JsonArray()
            for (root in model.rootNodes) {
                rootNodes.add(nodeHierarchyJsonObject(root, includeNodes, project, c, projection, unloadedConcepts))
            }
            obj.add("rootNodes", rootNodes)
        } else {
            obj.addProperty("rootNodesCount", model.rootNodes.count())
        }

        return obj
    }

    @McpTool
    @McpDescription(
        """
        Reloads all module classes from disk; compiles nothing.
        A mps_mcp_alter_nodes MAKE answering runtimeReady:true already reloaded the languages it built, and stale or hollow descriptors need MAKE with rebuild=true, not this tool.

        Returns a JSON object with 'ok':true and 'data':"All modules reloaded successfully" on success, or 'ok':false and 'error':"..." on failure.
    """
    )
    suspend fun mps_mcp_reload_all(): String =
        rejectUnknownTopLevelParameters("mps_mcp_reload_all")
            ?: withMpsProject("Reloading all MPS modules") { mpsProject ->
        val clm = mpsProject.getComponent(jetbrains.mps.classloading.ClassLoaderManager::class.java)
            ?: return@withMpsProject errJson("ClassLoaderManager not found", McpErrorCode.NOT_FOUND)

        try {
            // The trigger's reload check reads the Migration Assistant deadline after the reload,
            // which the EDT timeout cannot interrupt; the heartbeat keeps it suppressed (D48).
            jetbrains.mps.agents.mcp.tools.migration.MigrationAssistantGuard.holdingSuppression {
                executeShortCommandOnEdt(mpsProject) {
                    clm.reloadAll(jetbrains.mps.progress.EmptyProgressMonitor())
                }
            }
            okJsonString("All modules reloaded successfully")
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            val root = generateSequence(e as Throwable) { it.cause?.takeIf { c -> c !== it } }.last()
            val detail = root.message?.takeIf { it.isNotBlank() } ?: root.javaClass.simpleName
            errJson("Failed to reload modules: $detail (${root.javaClass.simpleName})", McpErrorCode.INTERNAL_ERROR)
        }
    }

    @McpTool
    @McpDescription(
        """
        Closes the current MPS project selected by the host's `projectPath`. A normal close matches
        File | Close Project: remaining projects stay open, and if this was the last project the
        Welcome screen is shown. It saves documents and may show Save/confirmation dialogs. Pass
        `force=true` to skip those dialogs (unsaved editor changes are discarded) and not wait for
        an already-open modal.

        TIMEOUT: this call waits at most 20 seconds. If a modal dialog blocks the close, the tool
        returns `ok:false` with `code: MODAL_BLOCKED` instead of hanging. For a non-force close,
        `details.closePending: true`: the close is still pending on the EDT and completes once the
        dialog is answered.

        See the Closing a project section of `mps-project-management` for project selection,
        timeout recovery, and when to force-close.

        Returns `{ok:true, data:{closed:true, name, basePath, force}}` on success. Returns `ok:false`
        when no project is selected, the project is already closed, the close is cancelled, or the
        20s modal timeout fires (`code: MODAL_BLOCKED`).
    """
    )
    suspend fun mps_mcp_close_project(
        @McpDescription("If true, shut down the MPS application if this project being closed is the only project currently open.")
        shutdownWithLastProject: Boolean = false,
        @McpDescription("If true, force-close without save/can-close confirmation dialogs and without waiting for an already-open modal. Unsaved editor changes are discarded. Default false.")
        force: Boolean = false
    ): String {
        rejectUnknownTopLevelParameters("mps_mcp_close_project")?.let { return it }
        currentCoroutineContext().reportToolActivity("Closing the current MPS project")
        return McpCallOutcomes.record(
            try {
                val ideaProject = currentCoroutineContext().projectOrNull
                if (ideaProject == null) {
                    errJson("No project available", McpErrorCode.NOT_FOUND)
                } else if (ideaProject.isDisposed) {
                    errJson("Project is already closed", McpErrorCode.NOT_FOUND)
                } else {
                    val projectName = ideaProject.name
                    val basePath = ideaProject.basePath
                    val closed = try {
                        withTimeout(closeProjectTimeoutMs) {
                            closeIdeaProjectOnEdt(ideaProject, shutdownWithLastProject, force)
                        }
                    } catch (e: TimeoutCancellationException) {
                        currentCoroutineContext().ensureActive()
                        val modalDialogOpen = detectModalDialogOpen()
                        // A timed-out force close is withdrawn if it has not started (closeIdeaProjectOnEdt).
                        val message = when {
                            force -> "Force-closing the project timed out after ${closeProjectTimeoutMs}ms and the close was " +
                                    "withdrawn. Check with `mps_mcp_list_open_projects` whether the project is still open."
                            modalDialogOpen == false -> "Closing the project timed out after ${closeProjectTimeoutMs}ms " +
                                    "(no active modal dialog detected), and the close is still pending on the EDT. " +
                                    "MPS is likely busy with another operation; wait for it to finish, then check " +
                                    "`mps_mcp_list_open_projects` before retrying. To skip save/confirmation dialogs " +
                                    "that this close itself would show, retry with force=true only if the project is still open."
                            else -> "Closing the project timed out after ${closeProjectTimeoutMs}ms, but the close is still " +
                                    "pending on the EDT and completes once the blocking modal dialog is answered. " +
                                    "Ask the user to answer or close the dialog, then check `mps_mcp_list_open_projects` " +
                                    "before retrying. To skip save/confirmation dialogs that this close itself would show, " +
                                    "retry with force=true only if the project is still open."
                        }
                        val details = buildMap<String, Any?> {
                            put("timeoutMs", closeProjectTimeoutMs)
                            put("force", force)
                            put("closePending", !force)
                            if (modalDialogOpen != null) put("modalDialogOpen", modalDialogOpen)
                        }
                        throw McpModalBlockedException(message, details)
                    }
                    if (!closed) {
                        errJson(
                            "Project '$projectName' was not closed and remains open. " +
                                    "A Save or confirmation dialog was likely cancelled. " +
                                    "Ask the user to complete the dialog, or retry with force=true to skip those dialogs.",
                        )
                    } else {
                        okJson(jsonObject {
                            addProperty("closed", true)
                            addProperty("name", projectName)
                            addProperty("force", force)
                            if (basePath != null) addProperty("basePath", basePath)
                        })
                    }
                }
            } catch (e: Throwable) {
                rethrowIfCancellation(e)
                toolFailure("Closing the current MPS project", e)
            }
        )
    }

    /**
     * Dispatches project close onto the EDT without occupying this coroutine on that thread, so a
     * modal dialog shown *by* the close can still trip [closeProjectTimeoutMs].
     *
     * `force=false` uses [ModalityState.nonModal] and [CloseProjectAction] (File | Close Project),
     * which shows the Welcome screen when no other project remains; if the wait times out first,
     * the queued action still runs once the blocking dialog closes and its outcome is logged at INFO.
     * `force=true` uses `ModalityState.any()` only to reach the EDT under an open modal dialog, reads
     * `ModalityState.current()` there, and re-dispatches [closeIdeaProjectNow] under that modality so
     * `TransactionGuardImpl.wrapLaterInvocation` grants writing (`any()` is never write-safe).
     */
    private suspend fun closeIdeaProjectOnEdt(
        ideaProject: Project,
        shutdownWithLastProject: Boolean,
        force: Boolean
    ): Boolean {
        return suspendCancellableCoroutine { cont ->
            val abandoned = AtomicBoolean(false)
            cont.invokeOnCancellation { abandoned.set(true) }
            val app = ApplicationManager.getApplication()
            val runClose = Runnable {
                if (abandoned.get() && force) return@Runnable
                val result = runCatching { closeIdeaProjectNow(ideaProject, shutdownWithLastProject, force) }
                if (abandoned.get() || !cont.isActive) {
                    result.fold(
                        onSuccess = { closed ->
                            logger.info(
                                "Abandoned close_project for '${ideaProject.name}' finished after timeout: " +
                                        if (closed) "project closed" else "project remained open (dialog cancelled)"
                            )
                        },
                        onFailure = { e ->
                            logger.info("Abandoned close_project for '${ideaProject.name}' failed after timeout", e)
                        },
                    )
                    return@Runnable
                }
                result.fold(
                    onSuccess = { cont.resume(it) },
                    onFailure = { cont.resumeWithException(it) },
                )
            }
            if (force) {
                app.invokeLater({
                    if (abandoned.get()) return@invokeLater
                    app.invokeLater(runClose, ModalityState.current())
                }, ModalityState.any())
            } else {
                app.invokeLater(runClose, ModalityState.nonModal())
            }
        }
    }

    /**
     * File | Close Project goes through [CloseProjectAction] / [com.intellij.ide.actions.CloseProjectsActionBase],
     * not a bare [ProjectManager.closeAndDispose]. The extra steps (default frame info, recent-project
     * path, [WelcomeFrame.showIfNoProjectOpened]) are what keep other projects visible or bring back
     * the Welcome screen. `force=true` cannot use the action because it always shows save/can-close
     * dialogs, so that path replicates the same housekeeping around [ProjectManagerEx.forceCloseProject].
     *
     * Whether to shut down is decided here, after the close, because a non-force close that timed out
     * may run much later, when other projects have been opened.
     */
    private fun closeIdeaProjectNow(
        ideaProject: Project,
        shutdownWithLastProject: Boolean,
        force: Boolean
    ): Boolean {
        if (ideaProject.isDisposed) return true
        if (!force) {
            val event = ActionUtils.createEvent(
                "McpCloseProject",
                SimpleDataContext.getProjectContext(ideaProject),
            )
            CloseProjectAction().actionPerformed(event)
            val closed = ideaProject.isDisposed || !ideaProject.isOpen
            if (closed && shutdownWithLastProject && noOtherOpenProjects(ideaProject)) {
                ApplicationManager.getApplication().invokeLater({
                    ApplicationManager.getApplication().exit()
                })
            }
            return closed
        }

        WindowManager.getInstance().updateDefaultFrameInfoOnProjectClose(ideaProject)
        var closed = false
        WriteIntentReadAction.run {
            closed = ProjectManagerEx.getInstanceEx().forceCloseProject(ideaProject)
        }
        if (closed) {
            RecentProjectsManager.getInstance().updateLastProjectPath()
            if (shutdownWithLastProject && noOtherOpenProjects(ideaProject)) {
                ApplicationManager.getApplication().invokeLater({
                    ApplicationManager.getApplication().exit()
                })
            } else {
                WelcomeFrame.showIfNoProjectOpened()
            }
        }
        return closed
    }

    private fun noOtherOpenProjects(ideaProject: Project): Boolean =
        ProjectManager.getInstance().openProjects.none { !it.isDisposed && it != ideaProject }

    private companion object {
        const val CLOSE_PROJECT_TIMEOUT_MS: Long = 20_000

        const val NODE_DETAIL_FULL = "full"
        const val NODE_DETAIL_NAMES = "names"

        const val TRANSIENT_MODULE_KIND = "transient"

        const val IDE_LOG_FILE_NAME = IdeLogReader.LIVE_FILE_NAME
    }
}

/**
 * The instant this IDE process started, in the local time `idea.log` stamps its records with. The
 * toolset runs inside the IDE process, so the JVM start *is* the IDE start: every record earlier
 * than this belongs to a process that is no longer running, though its lines are still in the file.
 */
private fun currentIdeStartTime(): LocalDateTime = LocalDateTime.ofInstant(
    Instant.ofEpochMilli(ManagementFactory.getRuntimeMXBean().startTime),
    ZoneId.systemDefault(),
)
