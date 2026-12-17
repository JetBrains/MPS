package jetbrains.mps.agents.mcp.tools.common

import jetbrains.mps.agents.mcp.tools.languages.StructureDeclarations
import jetbrains.mps.agents.mcp.tools.languages.StructureLanguageMeta
import jetbrains.mps.agents.mcp.tools.logging.*
import jetbrains.mps.agents.mcp.tools.migration.HeadlessMigrations
import jetbrains.mps.agents.mcp.tools.migration.MigrationAssistantGuard

import com.google.gson.*
import com.intellij.mcpserver.McpCallAdditionalDataElement
import com.intellij.mcpserver.McpToolset
import com.intellij.mcpserver.annotations.McpTool
import com.intellij.mcpserver.project
import com.intellij.mcpserver.reportToolActivity
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.EDT
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.application.asContextElement
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.fileTypes.FileTypeManager
import com.intellij.openapi.progress.ProcessCanceledException
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.util.SystemInfo
import com.intellij.openapi.util.io.FileUtil
import jetbrains.mps.checkers.ConstraintsChecker
import jetbrains.mps.checkers.ErrorReportHelper
import jetbrains.mps.compiler.JavaCompilerOptionsComponent
import jetbrains.mps.smodel.adapter.structure.types.SEnumerationAdapter
import jetbrains.mps.smodel.adapter.structure.types.SPrimitiveTypes
import jetbrains.mps.smodel.SModelStereotype
import jetbrains.mps.checkers.RefScopeChecker
import jetbrains.mps.checkers.TargetConceptChecker2
import jetbrains.mps.classloading.ClassLoaderManager
import jetbrains.mps.editor.runtime.HeadlessEditorComponent
import jetbrains.mps.errors.MessageStatus
import jetbrains.mps.errors.QuickFix_Runtime
import jetbrains.mps.errors.item.EditorQuickFix
import jetbrains.mps.errors.item.IssueKindReportItem
import jetbrains.mps.errors.item.ModelReportItem
import jetbrains.mps.errors.item.NodeReportItem
import jetbrains.mps.errors.item.NodeReportItemBase
import jetbrains.mps.errors.item.QuickFixBase
import jetbrains.mps.errors.item.QuickFixReportItem
import jetbrains.mps.errors.item.QuickFixRuntimeAdapter
import jetbrains.mps.errors.item.RuleIdFlavouredItem
import jetbrains.mps.errors.messageTargets.PropertyMessageTarget
import jetbrains.mps.errors.messageTargets.ReferenceMessageTarget
import jetbrains.mps.extapi.model.GeneratableSModel
import jetbrains.mps.extapi.model.SModelBase
import jetbrains.mps.extapi.module.TransientSModule
import jetbrains.mps.generator.GenerationFacade
import jetbrains.mps.generator.GenerationSettingsProvider
import jetbrains.mps.generator.ModelGenerationStatusManager
import jetbrains.mps.generator.TransientModelsProvider
import jetbrains.mps.ide.MPSCoreComponents
import jetbrains.mps.ide.platform.watching.ReloadManager
import jetbrains.mps.ide.project.ProjectHelper
import jetbrains.mps.lang.smodel.generator.smodelAdapter.IAttributeDescriptor
import jetbrains.mps.make.IMakeNotificationListener
import jetbrains.mps.make.MPSCompilationResult
import jetbrains.mps.make.MakeNotification
import jetbrains.mps.make.MakeServiceComponent
import jetbrains.mps.make.MakeSession
import jetbrains.mps.make.ModuleMaker
import jetbrains.mps.make.kotlin.KotlinCompilerOptions
import jetbrains.mps.make.kotlin.cache.JvmKotlinCompileCacheHandler
import jetbrains.mps.make.resources.IResource
import jetbrains.mps.messages.IMessage
import jetbrains.mps.messages.IMessageHandler
import jetbrains.mps.messages.MessageKind
import jetbrains.mps.openapi.editor.EditorContext
import jetbrains.mps.progress.EmptyProgressMonitor
import jetbrains.mps.project.AbstractModule
import jetbrains.mps.project.DevKit
import jetbrains.mps.project.MPSProject
import jetbrains.mps.project.ModuleId
import jetbrains.mps.project.ProjectRepository
import jetbrains.mps.project.dependency.GlobalModuleDependenciesManager
import jetbrains.mps.project.dependency.GlobalModuleDependenciesManager.Deptype
import jetbrains.mps.project.facets.JavaModuleFacet
import jetbrains.mps.project.structure.modules.DevkitDescriptor
import jetbrains.mps.project.structure.modules.LanguageDescriptor
import jetbrains.mps.project.structure.modules.ModuleDescriptor
import jetbrains.mps.project.validation.StructureChecker
import jetbrains.mps.smodel.Language
import jetbrains.mps.smodel.ModelDependencyResolver
import jetbrains.mps.smodel.SLanguageHierarchy
import jetbrains.mps.smodel.SNodeUtil
import jetbrains.mps.smodel.adapter.MetaAdapterByDeclaration
import jetbrains.mps.smodel.adapter.ids.MetaIdByDeclaration
import jetbrains.mps.smodel.adapter.ids.MetaIdHelper
import jetbrains.mps.smodel.adapter.ids.SConceptId
import jetbrains.mps.smodel.adapter.ids.SLanguageId
import jetbrains.mps.smodel.adapter.ids.SPropertyId
import jetbrains.mps.smodel.adapter.ids.SReferenceLinkId
import jetbrains.mps.smodel.adapter.structure.MetaAdapterFactory
import jetbrains.mps.smodel.language.LanguageRegistry
import jetbrains.mps.smodel.language.LanguageRegistryListener
import jetbrains.mps.smodel.language.LanguageRuntime
import jetbrains.mps.smodel.resources.MResource
import jetbrains.mps.smodel.resources.MakeKeys
import jetbrains.mps.smodel.resources.ModelsToResources
import jetbrains.mps.typesystemEngine.checker.NonTypesystemChecker
import jetbrains.mps.typesystemEngine.checker.TypesystemChecker
import kotlinx.coroutines.*
import kotlin.reflect.full.findAnnotation
import kotlin.reflect.full.memberFunctions
import kotlin.reflect.full.valueParameters
import org.jetbrains.mps.openapi.language.*
import org.jetbrains.mps.openapi.model.*
import org.jetbrains.mps.openapi.module.SModule
import org.jetbrains.mps.openapi.module.SModuleReference
import org.jetbrains.mps.openapi.module.SRepository
import org.jetbrains.mps.openapi.persistence.PersistenceFacade
import org.jetbrains.mps.openapi.util.Consumer
import org.jetbrains.mps.openapi.util.ProgressMonitor
import jetbrains.mps.util.Computable
import jetbrains.mps.util.SNodeOperations
import jetbrains.mps.vfs.IFile
import jetbrains.mps.vfs.VFSManager
import java.io.File
import java.io.IOException
import java.nio.file.Paths
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

abstract class AbstractOps : McpToolset {
    protected val logger = Logger.getInstance(AbstractOps::class.java)

    enum class McpErrorCode {
        INVALID_JSON,
        INVALID_REFERENCE,
        INVALID_REQUEST,
        NOT_FOUND,
        NOT_EDITABLE,
        MAKE_INPUT_INVALID,
        MODAL_BLOCKED,
        /** The concept's language has no usable runtime for it (see [LanguageReadiness]); the response carries `details.languageBuild`. */
        LANGUAGE_NOT_BUILT,
        INTERNAL_ERROR
    }

    /**
     * User-facing exceptions carrying a stable [McpErrorCode]. Throwing one of these from
     * inside a tool boundary produces a non-logged, classified error response rather than
     * an `INTERNAL_ERROR`. Use these instead of bare `IllegalArgumentException` whenever
     * the failure category is known at the throw site.
     */
    open class McpUserException(
        val errorCode: McpErrorCode,
        message: String,
        val errorDetails: Map<String, Any?> = emptyMap(),
    ) : RuntimeException(message)

    class McpInvalidReferenceException(message: String, details: Map<String, Any?> = emptyMap()) :
        McpUserException(McpErrorCode.INVALID_REFERENCE, message, details)

    class McpNotFoundException(message: String, details: Map<String, Any?> = emptyMap()) :
        McpUserException(McpErrorCode.NOT_FOUND, message, details)

    class McpNotEditableException(message: String, details: Map<String, Any?> = emptyMap()) :
        McpUserException(McpErrorCode.NOT_EDITABLE, message, details)

    class McpInvalidRequestException(message: String, details: Map<String, Any?> = emptyMap()) :
        McpUserException(McpErrorCode.INVALID_REQUEST, message, details)

    class McpModalBlockedException(message: String, details: Map<String, Any?> = emptyMap()) :
        McpUserException(McpErrorCode.MODAL_BLOCKED, message, details)

    /** Built by [LanguageReadiness.notBuilt]; `details` always holds the `languageBuild` block. */
    class McpLanguageNotBuiltException(message: String, details: Map<String, Any?>) :
        McpUserException(McpErrorCode.LANGUAGE_NOT_BUILT, message, details)

    companion object {
        private const val TEMP_JSON_PREFIX = "mps-node-"
        private const val TEMP_JSON_SUFFIX = ".json"
        private const val MAX_INPUT_FILE_SIZE_BYTES = 10L * 1024 * 1024

        // Candidates a "concept not found" rejection names (D116): a nudge, kept to one line.
        private const val MAX_REJECTION_SUGGESTIONS = 3
        // `c:<language>/<id>:<qualified name>` and `c:<language>/<id>(<qualified name>)`.
        private val NAMED_CONCEPT_REFERENCE = Regex("""c:[0-9a-fA-F-]+/-?\d+(?::(.+)|\((.+)\))""")
        // The same two forms split into kind (`c` concept, `i` interface concept), language, id and name (D115).
        private val NAMED_CONCEPT_REFERENCE_PARTS = Regex("""([ci]):([0-9a-fA-F-]+)/(-?\d+)(?::(.+)|\((.+)\))""")
        // Stereotypes of models MPS generates; a near-miss hint does not offer them for a bare name.
        private val GENERATED_STEREOTYPES = setOf("descriptor", "java_stub")
        // `r:<uuid>` or `r:<uuid>/<node-id>` without the `(model name)` part (D271).
        private val NAMELESS_MODEL_REFERENCE = Regex("""(r:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12})(?:/([^/()\s]+))?""")

        /**
         * Default inline/temp-file cut-off for read tools that expose a `maxInlineBytes`
         * parameter: a serialized payload up to this length is returned inline in `data`,
         * anything larger is written to a temp file whose path becomes `data`. Public so the
         * tool signatures can use it as their documented default.
         */
        const val DEFAULT_MAX_INLINE_BYTES: Int = 20_000

        /**
         * Number of top-level nodes at which a creating tool switches to the compact `summary`
         * response unless the caller passes an explicit `responseDetail`. Public so the tool
         * signatures and descriptions can state the same number the code uses.
         */
        const val SUMMARY_RESPONSE_THRESHOLD: Int = 10
        protected const val MAX_PROBLEM_MESSAGES_PER_ROW: Int = 5
        protected const val MAX_PROBLEM_NODES_PER_MESSAGE: Int = 5
        protected const val MAX_INFO_QUICK_FIX_IDS: Int = 3
        protected const val MAX_PROBLEM_MESSAGE_CHARS: Int = 300
        protected const val MAX_PROBLEM_NODE_NAME_CHARS: Int = 80
        protected const val MAX_INTERNAL_ERROR_DETAIL_CHARS: Int = 500

        /**
         * Timeout for model operations; acts as a safety net for unexpected blocking (e.g. a
         * modal dialog). Protected, not private: every EDT-dispatching tool entry point should
         * route through [withModalTimeoutOnEdt] (or [withModalTimeout] directly for a non-EDT
         * dispatch) with this budget, not just the helpers below — see [withModalTimeout]'s doc
         * for the failure mode this guards against.
         */
        protected const val MODEL_OPERATION_TIMEOUT_MS: Long = 30_000

        /**
         * True when [a] and [b] denote the same open project. Lives in the companion so the nested
         * [ProjectMembershipCache] shares one definition of project identity with the
         * foreign-project markers.
         */
        internal fun sameOpenProject(a: MPSProject, b: MPSProject): Boolean {
            if (a === b || a.project === b.project) return true
            val aBase = a.project.basePath?.let { Paths.get(it).toAbsolutePath().normalize() }
            val bBase = b.project.basePath?.let { Paths.get(it).toAbsolutePath().normalize() }
            return aBase != null && aBase == bBase
        }

        /**
         * Maximum time `performMake` waits, after the build completes, for the
         * `afterLanguagesLoaded` listener to fire for one of the target languages. On timeout
         * the runtime is declared stale (`MakeResult.runtimeReady = false`) and the warning
         * appended to `MakeResult.details` quotes the same number.
         *
         * IMPORTANT: when changing this value, also update the documented number in
         * `implement-mps-language-structure-concepts.md` so the skill doc stays in sync.
         */
        internal const val LANGUAGE_RELOAD_TIMEOUT_SECONDS: Long = 10L

        /**
         * Maximum time `performMake` waits, after the build completes, for the make service to close
         * its session. On timeout the make still returns, with a warning in `MakeResult.details`.
         */
        internal const val SESSION_CLOSE_TIMEOUT_SECONDS: Long = 10L

        /**
         * Recovery hint for the dirty-source-model branch of [checkScaffoldingStaleness] —
         * the structure model has unbuilt edits, so a plain `MAKE` regenerates the descriptors.
         * `rebuild=true` is the heavier hammer reserved for the on-disk corruption case
         * (see [DESCRIPTOR_REBUILD_INSTRUCTION_HOLLOW]).
         */
        internal const val DESCRIPTOR_REBUILD_INSTRUCTION: String =
            "Run `mps_mcp_alter_nodes` with operation=MAKE on the language's structure model, then retry."

        /**
         * Recovery hint for the not-built branches of [checkScaffoldingStaleness]: the language has
         * no runtime, or its runtime does not know the concept. `mps_mcp_reload_all` alone is not
         * sufficient because the descriptor classes on disk are what is missing or stale.
         */
        internal const val DESCRIPTOR_REBUILD_INSTRUCTION_HOLLOW: String =
            "Run `mps_mcp_alter_nodes` with operation=MAKE and rebuild=true targeting the " +
                "language module (a model-scoped make does not materialise a never-built language's " +
                "runtime), then retry. (`mps_mcp_reload_all` alone is not sufficient — " +
                "the language-aspect descriptor classes on disk are still stale until a clean " +
                "rebuild.) " + LanguageReadiness.MAKE_CHANGES_NO_MODEL_NOTE
        private val GSON = Gson()
        // serializeNulls: the inline form keeps `"type": null`, so the temp-file form must too.
        private val PRETTY_GSON = GsonBuilder().setPrettyPrinting().serializeNulls().create()

        // Shared by all MCP toolset instances: a file created by one toolset may be consumed by another.
        private val createdTempJsonFiles = ConcurrentHashMap.newKeySet<String>()

        // Cached @McpTool parameter allow-lists derived from Kotlin reflection so parameter changes
        // cannot drift from rejectUnknownTopLevelParameters (D158).
        private val toolParameterNamesCache = ConcurrentHashMap<Class<out AbstractOps>, Map<String, Set<String>>>()

        internal fun declaredToolParameterNames(toolsetClass: Class<out AbstractOps>): Map<String, Set<String>> =
            toolParameterNamesCache.computeIfAbsent(toolsetClass) { cls ->
                cls.kotlin.memberFunctions
                    .filter { it.findAnnotation<McpTool>() != null }
                    .associate { fn ->
                        fn.name to fn.valueParameters.mapNotNull { it.name }.toSet()
                    }
            }

        // Structure-language meta descriptors used by smart-reference detection. Hoisted from per-call
        // MetaAdapterFactory lookups so the IDs are grep-able from a single location and the lookups
        // are not repeated on every getSmartReferenceLink invocation.
        private val STRUCTURE_LANG_HI = 0xc72da2b97cce4447uL.toLong()
        private val STRUCTURE_LANG_LO = 0x8389f407dc1158b7uL.toLong()
        private val SMART_REFERENCE_ATTRIBUTE_CONCEPT = MetaAdapterFactory.getConcept(
            STRUCTURE_LANG_HI, STRUCTURE_LANG_LO, 0x7ab7b29c4d6297e8L,
            "jetbrains.mps.lang.structure.structure.SmartReferenceAttribute"
        )
        private val SMART_REFERENCE_ATTRIBUTE_CHARACTERISTIC_REF = MetaAdapterFactory.getReferenceLink(
            STRUCTURE_LANG_HI, STRUCTURE_LANG_LO, 0x7ab7b29c4d6297e8L, 0x7ab7b29c4d6297edL,
            "charactersticReference"
        )
        private val LINK_DECLARATION_SPECIALIZED_LINK_REF = MetaAdapterFactory.getReferenceLink(
            STRUCTURE_LANG_HI, STRUCTURE_LANG_LO, 0xf979bd086aL, 0xf98051c244L,
            "specializedLink"
        )

        // jetbrains.mps.lang.core meta descriptors for the attribute concepts whose encoded feature
        // ids ([PropertyAttribute.propertyId] / [LinkAttribute.linkId]) are validated by
        // [checkAttributeFeatureIds]. `PropertyMacro`/`ReferenceMacro` (and the structure-level
        // property/link annotations) are subconcepts of these, so an `isSubConceptOf` test covers them
        // all. Ids mirror `PropertyAttribute__BehaviorDescriptor` / `LinkAttribute__BehaviorDescriptor`.
        private val CORE_LANG_HI = 0xceab519525ea4f22uL.toLong()
        private val CORE_LANG_LO = 0x9b92103b95ca8c0cuL.toLong()
        private val PROPERTY_ATTRIBUTE_CONCEPT = MetaAdapterFactory.getConcept(
            CORE_LANG_HI, CORE_LANG_LO, 0x2eb1ad060897da56L,
            "jetbrains.mps.lang.core.structure.PropertyAttribute"
        )
        private val PROPERTY_ATTRIBUTE_PROPERTY_ID = MetaAdapterFactory.getProperty(
            CORE_LANG_HI, CORE_LANG_LO, 0x2eb1ad060897da56L, 0x129f3f61278d556dL, "propertyId"
        )
        private val LINK_ATTRIBUTE_CONCEPT = MetaAdapterFactory.getConcept(
            CORE_LANG_HI, CORE_LANG_LO, 0x2eb1ad060897da51L,
            "jetbrains.mps.lang.core.structure.LinkAttribute"
        )
        private val LINK_ATTRIBUTE_LINK_ID = MetaAdapterFactory.getProperty(
            CORE_LANG_HI, CORE_LANG_LO, 0x2eb1ad060897da51L, 0x129f3f612792fc5cL, "linkId"
        )

        // lang.test's test annotations (`has error`, …) are ISuppressErrors; like lang.test's TestsErrorsChecker,
        // the problem check does not let them hide the errors a test asserts.
        private val ABSTRACT_TEST_NODE_ANNOTATION = MetaAdapterFactory.getConcept(
            0x8585453e6bfb4d80uL.toLong(), 0x98deb16074f1d86cuL.toLong(), 0x11e0d52da47L,
            "jetbrains.mps.lang.test.structure.AbstractTestNodeAnnotation"
        )

        // Specialization label for the synthetic structure-level problems reported by
        // [checkAttributeFeatureIds]; surfaces as the issue kind in check results.
        private const val ATTRIBUTE_FEATURE_ID_ISSUE = "invalid attribute feature id"

        internal fun getCardinality(link: SContainmentLink): String {
            return if (link.isMultiple) {
                if (link.isOptional) "0..n" else "1..n"
            } else {
                if (link.isOptional) "0..1" else "1"
            }
        }

        internal fun getCardinality(link: SReferenceLink): String {
            return if (link.isOptional) "0..1" else "1"
        }

        internal fun structureQualifiedName(concept: SAbstractConcept): String {
            return concept.language.qualifiedName + ".structure." + concept.name
        }

        /**
         * Suffixes for an unknown-feature rejection that name the features [concept] does have,
         * inherited ones included, so the retry needs no mps_mcp_get_concept_details call (D128).
         */
        internal fun knownPropertiesSuffix(concept: SAbstractConcept): String =
            knownFeaturesSuffix("properties", concept.properties.map { it.name })

        internal fun knownChildRolesSuffix(concept: SAbstractConcept): String =
            knownFeaturesSuffix("child roles", concept.containmentLinks.map { it.name })

        internal fun knownReferenceRolesSuffix(concept: SAbstractConcept): String =
            knownFeaturesSuffix("reference roles", concept.referenceLinks.map { it.name })

        private fun knownFeaturesSuffix(kind: String, names: List<String>): String =
            if (names.isEmpty()) "; it has no $kind" else "; its $kind are: " + names.distinct().joinToString(", ") { "'$it'" }
    }

    // ---- helpers ----
    // CONTRACT: `payload` must already be valid JSON. Use okJson(JsonElement) when the value is
    // not pre-validated — this overload performs no escaping or syntax check.
    fun okJson(payload: String): String = "{" + "\"ok\":true,\"data\":" + payload + "}"
    fun okJson(
        payload: JsonElement,
        warnings: List<String> = emptyList(),
        details: Map<String, Any?> = emptyMap()
    ): String {
        return jsonObject {
            addProperty("ok", true)
            add("data", payload)
            if (details.isNotEmpty()) {
                add("details", GSON.toJsonTree(details))
            }
            if (warnings.isNotEmpty()) {
                add("warnings", GSON.toJsonTree(collapseRepeatedWarnings(warnings)))
            }
        }.toString()
    }

    protected fun okJsonString(payload: String): String = okJson(JsonPrimitive(payload))

    protected fun jsonObject(configure: JsonObject.() -> Unit): JsonObject =
        JsonObject().apply(configure)

    fun errJson(
        message: String?,
        code: McpErrorCode? = null,
        details: Map<String, Any?> = emptyMap(),
        warnings: List<String> = emptyList()
    ): String {
        val obj = JsonObject()
        obj.addProperty("ok", false)
        obj.addProperty("error", userVisibleMessage(message))
        if (code != null) {
            obj.addProperty("code", code.name)
        }
        if (details.isNotEmpty()) {
            obj.add("details", GSON.toJsonTree(details))
        }
        if (warnings.isNotEmpty()) {
            obj.add("warnings", GSON.toJsonTree(collapseRepeatedWarnings(warnings)))
        }
        return obj.toString()
    }

    /**
     * Appends [warnings] to the `warnings` of an already built [envelope], success or failure, for a
     * warning the dispatcher knows before the operation runs (a collapsed plural key, see
     * [collapsePluralParameterKeys]). Returns [envelope] untouched when there is nothing to add.
     */
    protected fun withWarnings(envelope: String, warnings: List<String>): String {
        if (warnings.isEmpty()) return envelope
        val obj = JsonParser.parseString(envelope).asJsonObject
        val all = obj.getAsJsonArray("warnings") ?: JsonArray().also { obj.add("warnings", it) }
        warnings.forEach(all::add)
        return obj.toString()
    }

    /**
     * Adds [details] to the `details` of an already built [envelope], success or failure, keeping the
     * entries it has. Returns [envelope] untouched when there is nothing to add.
     */
    protected fun withDetails(envelope: String, details: Map<String, Any?>): String {
        if (details.isEmpty()) return envelope
        val obj = JsonParser.parseString(envelope).asJsonObject
        val all = obj.getAsJsonObject("details") ?: JsonObject().also { obj.add("details", it) }
        details.forEach { (key, value) -> all.add(key, GSON.toJsonTree(value)) }
        return obj.toString()
    }

    /**
     * The `INVALID_REQUEST` envelope for every blank [parameters] entry of [tool], or `null` when
     * none is blank. Call it before anything else in the `@McpTool` function: as
     * `rejectMissingParameters(...)?.let { return it }` in a block body, or as
     * `rejectMissingParameters(...) ?: withMpsProject(...) { ... }` in an expression body. See
     * [RequiredParameter] for why a required parameter is Kotlin-optional and which ones to list.
     * `details.missingParameters` lists the names, which the study's `analyze_runs.py` counts as
     * `arg_validation_errors`.
     *
     * Records its own envelope: it returns before `withMpsProject`, which would otherwise record
     * it, and an unrecorded rejection would be logged as ok:true (D26).
     *
     * [operation] names the operation that requires [parameters], for a tool whose required
     * parameters differ by operation (`mps_mcp_update_node`).
     */
    protected suspend fun rejectMissingParameters(
        tool: String,
        vararg parameters: RequiredParameter,
        operation: String? = null,
    ): String? {
        val missing = parameters.filter { it.supplied.isBlank() }
        if (missing.isEmpty()) return null
        return missingParametersResponse(tool, missing, operation)
    }

    /**
     * The recorded [rejectMissingParameters] envelope for parameters the caller already knows are
     * absent — one that is not a `String`, such as a triplet list, has no blank value to test.
     */
    protected suspend fun missingParametersResponse(
        tool: String,
        missing: List<RequiredParameter>,
        operation: String? = null,
    ): String = McpCallOutcomes.record(
        errJson(
            missingParametersMessage(tool, missing, operation),
            McpErrorCode.INVALID_REQUEST,
            mapOf("missingParameters" to missing.map { it.name }),
        )
    )

    /**
     * Rejects unrecognized top-level arguments recorded in the MCP call's `rawArguments` (study defects D138, D158),
     * deriving the allowed parameter names from this toolset's `@McpTool` method signature so the allow-list cannot
     * drift when parameters are added or renamed.
     *
     * Must be called **after** [rejectMissingParameters] and any upfront required-selector checks so that a caller
     * who misspelled a required key still receives the D43/D56/D63 `missingParameters` retry guidance.
     */
    protected suspend fun rejectUnknownTopLevelParameters(tool: String): String? {
        val allowed = declaredToolParameterNames(this::class.java)[tool]
            ?: error("No @McpTool method named '$tool' declared on ${this::class.java.simpleName}")
        return rejectUnknownTopLevelParameters(tool, allowed)
    }

    /**
     * Rejects unrecognized top-level arguments recorded in the MCP call's `rawArguments` (study defects D138, D158).
     * The platform's parameter binder silently ignores keys that do not match a `@McpTool` method's Kotlin
     * parameters, which otherwise turns a mistyped filter or action key into an unfiltered default run.
     *
     * A call dispatched by the platform router (`execute_tool`, see [RoutedToolCall]) still carries the router's
     * `rawArguments`, so its arguments are taken from the router's `command` instead (MPS-40628). The router's other
     * arguments never reach the tool: each of them except `projectPath` and JSON-null values is reported, even one
     * that matches a parameter name. So is a `--projectPath` inside `command` when the router has no `projectPath`
     * or a different one, because the platform resolves the project from the router's arguments only.
     */
    protected suspend fun rejectUnknownTopLevelParameters(
        tool: String,
        allowed: Set<String>,
    ): String? {
        val callInfo = currentCoroutineContext()[McpCallAdditionalDataElement.Key]?.additionalData
            ?: return null
        val raw = callInfo.rawArguments
        val sortedAllowed = allowed.sorted()
        val routed = routedToolCall(callInfo)?.takeIf { it.toolName == tool }
        // router arguments other than `command`: reported with a routing-specific hint
        val notForwarded: Set<String>
        val misplacedProjectPath: Boolean
        var outerProjectPath: String? = null
        val unknown: List<String>
        if (routed == null) {
            notForwarded = emptySet()
            misplacedProjectPath = false
            unknown = raw.entries
                .filterNot { (key, value) ->
                    key in allowed || key in TOLERATED_PARAMETER_KEYS || value is kotlinx.serialization.json.JsonNull
                }
                .map { it.key }
                .sorted()
        } else {
            val innerProjectPath = routed.arguments[PROJECT_PATH_PARAMETER]
            outerProjectPath = (raw[PROJECT_PATH_PARAMETER] as? kotlinx.serialization.json.JsonPrimitive)
                ?.takeIf { it.isString }
                ?.content
            misplacedProjectPath = innerProjectPath != null && innerProjectPath != outerProjectPath
            val routedUnknown = routed.argumentKeys.filter { key ->
                if (key == PROJECT_PATH_PARAMETER) misplacedProjectPath else key !in allowed
            }
            val outerUnknown = raw.entries
                .filterNot { (key, value) ->
                    key == ROUTER_COMMAND_PARAMETER || key in TOLERATED_PARAMETER_KEYS ||
                        value is kotlinx.serialization.json.JsonNull
                }
                .map { it.key }
            notForwarded = outerUnknown.toSet() - routedUnknown.toSet()
            unknown = (routedUnknown + outerUnknown).distinct().sorted()
        }
        if (unknown.isEmpty()) return null
        val nearMissTargets = buildMap<String, String> {
            for (param in sortedAllowed) {
                for (alias in RequiredParameterNearMisses.of(tool, param)) {
                    putIfAbsent(alias.lowercase(), param)
                }
            }
        }
        val named = unknown.joinToString(", ") { key ->
            when {
                key == PROJECT_PATH_PARAMETER && misplacedProjectPath && outerProjectPath == null ->
                    "'$key' (inside '$ROUTER_COMMAND_PARAMETER' it is not applied; pass it to " +
                        "'$ROUTER_TOOL_NAME' next to '$ROUTER_COMMAND_PARAMETER', where an MCP session reads it even when " +
                        "the schema does not list it, or omit it to use the session's project)"
                key == PROJECT_PATH_PARAMETER && misplacedProjectPath ->
                    "'$key' (inside '$ROUTER_COMMAND_PARAMETER' it is not applied; the project comes from " +
                        "'$outerProjectPath' next to '$ROUTER_COMMAND_PARAMETER': remove '--$key' or pass the same value)"
                key in notForwarded && routed?.arguments?.containsKey(key) == true ->
                    "'$key' (already passed inside '$ROUTER_COMMAND_PARAMETER'; remove the '$ROUTER_TOOL_NAME' argument)"
                key in notForwarded && key in allowed ->
                    "'$key' (not forwarded by '$ROUTER_TOOL_NAME'; pass it inside '$ROUTER_COMMAND_PARAMETER' " +
                        "as '--$key <value>')"
                else -> {
                    val suggestion = nearMissTargets[key.lowercase()] ?: suggestParameterName(key, sortedAllowed)
                    when {
                        suggestion == null -> "'$key'"
                        key in notForwarded ->
                            "'$key' (not forwarded by '$ROUTER_TOOL_NAME'; did you mean '--$suggestion' inside " +
                                "'$ROUTER_COMMAND_PARAMETER'?)"
                        routed != null -> "'$key' (did you mean '--$suggestion'?)"
                        else -> "'$key' (did you mean '$suggestion'?)"
                    }
                }
            }
        }
        val allowedClause = if (sortedAllowed.isEmpty()) {
            "This tool takes no parameters (other than 'projectPath')."
        } else {
            "Allowed: ${sortedAllowed.joinToString(", ") { "'$it'" }}."
        }
        return McpCallOutcomes.record(
            errJson(
                "Unknown ${if (unknown.size == 1) "parameter" else "parameters"} in '$tool': " +
                    "$named. $allowedClause",
                McpErrorCode.INVALID_REQUEST,
                mapOf("unknownParameters" to unknown),
            )
        )
    }

    protected fun invalidJson(message: String?, details: Map<String, Any?> = emptyMap()): String =
        errJson(message, McpErrorCode.INVALID_JSON, details)

    protected fun invalidReference(message: String?, details: Map<String, Any?> = emptyMap()): String =
        errJson(message, McpErrorCode.INVALID_REFERENCE, details)

    protected fun makeInputInvalid(message: String?, details: Map<String, Any?> = emptyMap()): String =
        errJson(message, McpErrorCode.MAKE_INPUT_INVALID, details)

    /**
     * Resolves [raw] — a tool `operation` selector received as a plain `String` — to the
     * matching constant of enum [E], case-insensitively and ignoring surrounding whitespace.
     * Returns `null` when no constant matches.
     *
     * Tool `operation` parameters are intentionally declared as `String` rather than the enum
     * type, with the enum resolved here. The MCP framework decodes typed parameters (see the
     * platform `CallableBridge`) *before* the tool body runs, so an unknown enum name there is
     * raised as a raw `kotlinx.serialization.SerializationException` during argument binding —
     * it never reaches [withMpsProject]/[toolFailure], so the caller gets an opaque stack trace
     * and the failure is logged as if it were an internal error. Decoding the value in the tool
     * body instead turns an unrecognised operation into an ordinary [unknownOperation] response
     * that names the valid values.
     *
     * Case-insensitive matching mirrors the framework's own `decodeEnumsCaseInsensitive`, so the
     * behaviour for *valid* values is identical to declaring the parameter as the enum.
     */
    protected inline fun <reified E : Enum<E>> resolveOperationOrNull(raw: String): E? {
        val needle = raw.trim()
        return enumValues<E>().firstOrNull { it.name.equals(needle, ignoreCase = true) }
    }

    /**
     * Builds the [McpErrorCode.INVALID_REQUEST] [errJson] for an `operation` value that
     * [resolveOperationOrNull] could not match, quoting the offending value and listing every
     * valid constant of [E] so the caller can correct the call.
     */
    protected inline fun <reified E : Enum<E>> unknownOperation(raw: String): String =
        errJson(
            "Unknown operation '$raw'. Valid operations: " +
                enumValues<E>().joinToString(", ") { it.name } + ".",
            McpErrorCode.INVALID_REQUEST,
        )

    /**
     * Maps a thrown exception to a stable MCP error response.
     *
     * Mapping policy — only the listed types receive a domain-specific code. Anything
     * else falls through to [McpErrorCode.INTERNAL_ERROR] and is logged with the full
     * stack trace. There is no automatic mapping from arbitrary exception classes to
     * [McpErrorCode.INVALID_REQUEST] / [McpErrorCode.NOT_FOUND] etc.: when a tool
     * implementation discovers a domain-specific failure, it must either throw the
     * matching [McpUserException] subclass or build the response by calling
     * [errJson]/[invalidJson]/[invalidReference]/[makeInputInvalid] directly.
     */
    protected fun toolFailure(activity: String, e: Throwable): String {
        rethrowIfCancellation(e)
        if (e is Error) {
            throw e
        }
        return when (e) {
            is McpUserException -> errJson(e.message, e.errorCode, e.errorDetails)
            is JsonSyntaxException -> invalidJson(e.message)
            // The two input-schema exceptions are raised only by this plugin's own parsers in
            // McpToolInputSchemas.kt, always with a message naming the offending key. They are
            // client mistakes, so they must not be logged as server failures — and classifying
            // them here is what lets a tool read a `parameters` value through a throwing typed
            // reader without wrapping every read in its own try/catch.
            is ToolInputSchemaException -> errJson(e.message, McpErrorCode.INVALID_REQUEST, e.details)
            // Reached only by a `parameters` reader; every blueprint parser that can raise this
            // one already catches it locally and produces the same envelope. Kept as the matching
            // half of the pair, so a future blob reader that parses nested JSON classifies itself
            // correctly instead of regressing to INTERNAL_ERROR.
            is ToolInputJsonException -> invalidJson(e.message)
            else -> {
                logger.warn("Unexpected failure in MCP tool: $activity", e)
                errJson(
                    internalErrorMessage(activity, e),
                    McpErrorCode.INTERNAL_ERROR,
                    internalErrorDetails(e),
                )
            }
        }
    }

    /**
     * Client-visible text for an unexpected failure: the exception's simple class name plus its
     * message folded onto one line and capped at [MAX_INTERNAL_ERROR_DETAIL_CHARS]. A wrapper with
     * no message of its own (e.g. `InvocationTargetException`) names its root cause instead, so the
     * client still learns what failed. The raw message goes to the MCP client and may carry node ids
     * or file paths; the full stack trace is only logged.
     */
    private fun internalErrorMessage(activity: String, e: Throwable): String {
        val type = exceptionTypeName(e)
        val own = normalizedExceptionMessage(e)
        if (own != null) {
            return "Internal error while $activity ($type: ${truncateProblemMessage(own, MAX_INTERNAL_ERROR_DETAIL_CHARS)})"
        }
        val cause = rootCause(e) ?: return "Internal error while $activity ($type)"
        val causeType = exceptionTypeName(cause)
        val causeMessage = normalizedExceptionMessage(cause)
            ?: return "Internal error while $activity ($type, caused by $causeType)"
        val detail = truncateProblemMessage(causeMessage, MAX_INTERNAL_ERROR_DETAIL_CHARS)
        return "Internal error while $activity ($type, caused by $causeType: $detail)"
    }

    /** `details` for an INTERNAL_ERROR: the exception's FQN and, when it has one, its root cause's FQN. */
    private fun internalErrorDetails(e: Throwable): Map<String, Any?> {
        val cause = rootCause(e) ?: return mapOf("exception" to e.javaClass.name)
        return mapOf("exception" to e.javaClass.name, "rootCause" to cause.javaClass.name)
    }

    private fun exceptionTypeName(e: Throwable): String = e.javaClass.simpleName.ifBlank { e.javaClass.name }

    private fun normalizedExceptionMessage(e: Throwable): String? = e.message
        ?.lineSequence()
        ?.map { it.trim() }
        ?.filter { it.isNotEmpty() }
        ?.joinToString(" ")
        ?.takeIf { it.isNotEmpty() }

    /**
     * The deepest distinct cause of [e], or null when it has none. Stops on a cause cycle as a cheap
     * guard; the platform logger called first in [toolFailure] does not, so a cycle is not testable here.
     */
    private fun rootCause(e: Throwable): Throwable? {
        val seen = java.util.Collections.newSetFromMap(java.util.IdentityHashMap<Throwable, Boolean>())
        seen.add(e)
        var current = e.cause ?: return null
        if (!seen.add(current)) return null
        while (true) {
            val next = current.cause ?: return current
            if (!seen.add(next)) return current
            current = next
        }
    }

    protected fun rethrowIfCancellation(e: Throwable) {
        if (e is CancellationException) {
            throw e
        }
    }

    /**
     * Parses a string parameter that may be a JSON array, a JSON-encoded primitive string, or a
     * bare string into the list of string values it represents. A JSON array maps each element
     * to its string value; a JSON-encoded string (e.g. "\"Foo\"") unwraps to "Foo"; anything
     * else, including invalid JSON (common for persistent module/model references), is treated
     * as a single bare value. A blank value maps to an empty list. Lets list-typed MCP parameters
     * accept either a single value or an array without the framework rejecting a scalar during
     * JSON→Kotlin decode.
     */
    protected fun parseStringOrJsonArray(raw: String): List<String> {
        if (raw.isBlank()) return emptyList()
        return try {
            val elem = JsonParser.parseString(raw)
            when {
                elem.isJsonArray -> elem.asJsonArray.map { it.asString }
                elem.isJsonPrimitive && elem.asJsonPrimitive.isString -> listOf(elem.asString)
                else -> listOf(raw)
            }
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            listOf(raw)
        }
    }

    /**
     * Nullable variant of [parseStringOrJsonArray] for optional list parameters whose absence
     * is semantically distinct from an empty list. Returns null when [raw] is null or blank,
     * otherwise the parsed values (which may be an empty list for an explicit "[]").
     */
    protected fun parseNullableStringOrJsonArray(raw: String?): List<String>? {
        if (raw.isNullOrBlank()) return null
        return parseStringOrJsonArray(raw)
    }

    /**
     * [JsonOrText] overload of [parseStringOrJsonArray]. Registered `@McpTool` parameters that
     * document a JSON array are declared [JsonOrText] rather than `String` so the platform's
     * argument binding can decode both wire shapes; see [JsonOrText] for why.
     */
    protected fun parseStringOrJsonArray(raw: JsonOrText): List<String> = parseStringOrJsonArray(raw.text)

    /** [JsonOrText] overload of [parseNullableStringOrJsonArray]. */
    protected fun parseNullableStringOrJsonArray(raw: JsonOrText?): List<String>? =
        parseNullableStringOrJsonArray(raw?.text)

    /**
     * Runs [block]; on a non-cancellation, non-Error throwable returns the exception's message
     * (or `toString()`) as a warning string. Cancellation and [Error] propagate. Used by tool
     * methods that want to surface a secondary failure as a `warnings` payload entry rather than
     * abort the whole tool invocation.
     */
    protected inline fun warningMessageOrRethrow(block: () -> Unit): String? {
        return try {
            block()
            null
        } catch (e: Throwable) {
            rethrowIfCancellation(e)
            if (e is Error) throw e
            e.message ?: e.toString()
        }
    }

    protected inline fun <T : Any> tryCreateReference(block: () -> T?): T? {
        return try {
            block()
        } catch (e: Throwable) {
            rethrowIfCancellation(e)
            if (e is Error) throw e
            null
        }
    }

    protected fun reflectionFailureDetail(e: ReflectiveOperationException): String {
        val cause = if (e is java.lang.reflect.InvocationTargetException) e.cause ?: e else e
        rethrowIfCancellation(cause)
        val message = cause.message?.takeIf { it.isNotBlank() } ?: cause.javaClass.simpleName
        return "$message (${cause.javaClass.simpleName})"
    }

    /**
     * Deletes the given nodes, swallowing non-cancellation throwables. Intended for the rollback
     * arm of a save-failure branch: a delete that throws would propagate past
     * `executeShortCommandOnEdt` and bypass the structured `errJson` the caller is building.
     * Cancellation/Error propagate; ordinary throwables are logged.
     */
    protected fun safelyRollbackNodes(nodes: List<SNode>) {
        for (node in nodes) {
            // Capture the reference BEFORE delete(): a partial delete may detach the node, and
            // reading `.reference` on a detached SNode is not uniformly safe across SModel
            // implementations — it can itself throw and mask the original exception.
            val refForLog = try {
                node.reference.toString()
            } catch (e: Throwable) {
                rethrowIfCancellation(e)
                "<unknown>"
            }
            try {
                node.delete()
            } catch (e: Throwable) {
                rethrowIfCancellation(e)
                if (e is Error) throw e
                logger.warn("Rollback delete failed for node '$refForLog'", e)
            }
        }
    }

    /**
     * Saves [model] and marks the owning module as changed, then flushes the module descriptor.
     * Call this instead of bare [EditableSModel.save] from every node-mutation tool so that the
     * module-level dirty flag and descriptor stay consistent with the saved model content.
     *
     * The save also refreshes the text of every resolved reference in the model, as Save All does:
     * a tool save leaves the model clean, so the IDE would never repair a null or stale `resolve`
     * attribute the tool wrote (MPS-40267). It is forced because, unlike `save()`, `save(options)`
     * skips a model that is clean or not fully loaded; the early return is the one `save()` has.
     */
    protected fun saveModelAndModule(model: EditableSModel) {
        val module = model.module as? AbstractModule
        module?.setChanged()
        if (model.isChanged || model.isLoaded) {
            model.save(SaveOptions.FORCE_SAVE_WITH_RESOLVE_INFO)
        }
        module?.save()
    }

    /**
     * Persists [model] under the write command that created [createdNodes], rolling back the
     * in-memory state via [safelyRollbackNodes] if `save()` throws. Returns a pre-formatted
     * [errJson] on failure, or `null` on success.
     *
     * Save must stay inside the command boundary so the on-disk file matches the write lock
     * that created the nodes; a background save would race against further mutations.
     *
     * `EditableSModel.save()` is not guaranteed atomic across persistence implementations: a
     * mid-write I/O failure may leave the on-disk file partially written. The in-memory
     * rollback is best-effort and the returned error message tells the caller that on-disk
     * state may need a manual VCS reset.
     */
    protected fun saveOrRollback(
        model: EditableSModel,
        createdNodes: List<SNode>,
        modelReference: String,
    ): String? {
        return try {
            saveModelAndModule(model)
            null
        } catch (e: Throwable) {
            rethrowIfCancellation(e)
            if (e is Error) throw e
            // Log before rollback: the stack trace is the only diagnostic surface for a real
            // I/O failure (the returned errJson only carries the message).
            logger.warn("save() failed for model '$modelReference'", e)
            safelyRollbackNodes(createdNodes)
            errJson(
                "Failed to save model '$modelReference': ${e.message ?: e.javaClass.name}. " +
                        "On-disk state may be partially written; check VCS to restore a known-good baseline.",
                McpErrorCode.INTERNAL_ERROR,
            )
        }
    }

    private fun userVisibleMessage(message: String?): String =
        message?.takeIf { it.isNotBlank() } ?: "Unknown error"

    /**
     * Boilerplate for MCP tools: reports activity, resolves the active MPS project,
     * and invokes the block with it. Returns errJson("No MPS project available") if
     * the active IDEA project doesn't have a corresponding MPS project.
     */
    protected suspend inline fun withMpsProject(activity: String, block: (MPSProject) -> String): String {
        currentCoroutineContext().reportToolActivity(activity)
        val mpsProject = ProjectHelper.fromIdeaProject(currentCoroutineContext().project)
            ?: return McpCallOutcomes.record(errJson("No MPS project available", McpErrorCode.NOT_FOUND))
        return try {
            McpCallOutcomes.record(block(mpsProject))
        } catch (e: Throwable) {
            McpCallOutcomes.record(toolFailure(activity, e))
        }
    }

    /**
     * Result of resolving a module to a writable AbstractModule with a non-null descriptor.
     */
    protected sealed class AbstractModuleResolution {
        data class Ok(val module: AbstractModule, val descriptor: ModuleDescriptor) : AbstractModuleResolution()
        data class Err(
            val message: String,
            val code: McpErrorCode,
            val details: Map<String, Any?> = emptyMap(),
        ) : AbstractModuleResolution()
    }

    /**
     * Result of resolving a model reference to an [EditableSModel].
     */
    protected sealed class EditableModelResolution {
        data class Ok(val model: EditableSModel) : EditableModelResolution()
        data class Err(val errJson: String) : EditableModelResolution()
    }

    /**
     * Resolves the given model reference and validates that the resolved model is an
     * [EditableSModel] **belonging to the project that owns [repository]**. Accepts the persistent
     * form of an `SModelReference` (preferred) or the model's long/short name as a fallback —
     * mirrors [resolveModel]. Returns [EditableModelResolution.Ok] on success or
     * [EditableModelResolution.Err] (with a pre-formatted errJson) on any failure.
     *
     * The project-membership check is what keeps a write tool selected for one project from
     * mutating a model owned by a different open project: the shared module repository would
     * otherwise resolve the reference regardless of which project it lives in (see [isModuleInProject]).
     *
     * Use this from inside a model-access action (e.g. executeShortCommandOnEdt { ... }) so the
     * resolution and the subsequent mutations happen under the same lock.
     */
    protected fun resolveEditableModel(repository: SRepository, modelReference: String): EditableModelResolution {
        val model = resolveModel(repository, modelReference)
            ?: return EditableModelResolution.Err(errJson("Model '$modelReference' not found", McpErrorCode.NOT_FOUND))
        transientModelRefusal(repository, model, "Model '$modelReference'")?.let { return EditableModelResolution.Err(it) }
        if (model !is EditableSModel) {
            return EditableModelResolution.Err(errJson("Model '$modelReference' is not editable", McpErrorCode.NOT_EDITABLE))
        }
        if (!isModuleInProject(repository, model)) {
            return EditableModelResolution.Err(crossProjectErr("Model '$modelReference'"))
        }
        return EditableModelResolution.Ok(model)
    }

    protected fun resolveEditableModel(mpsProject: MPSProject, modelReference: String): EditableModelResolution {
        val projectModel = resolveModel(mpsProject, modelReference)
        if (projectModel != null) {
            if (projectModel !is EditableSModel) {
                return EditableModelResolution.Err(errJson("Model '$modelReference' is not editable", McpErrorCode.NOT_EDITABLE))
            }
            return EditableModelResolution.Ok(projectModel)
        }

        val model = resolveModel(mpsProject.repository, modelReference)
            ?: return EditableModelResolution.Err(
                errJson("Model '$modelReference' not found." + referenceNearMissHint(mpsProject, modelReference), McpErrorCode.NOT_FOUND)
            )
        transientModelRefusal(mpsProject.repository, model, "Model '$modelReference'")?.let { return EditableModelResolution.Err(it) }
        if (model !is EditableSModel) {
            return EditableModelResolution.Err(errJson("Model '$modelReference' is not editable", McpErrorCode.NOT_EDITABLE))
        }
        if (!isModelInSelectedProject(mpsProject, model)) {
            return EditableModelResolution.Err(crossProjectErr("Model '$modelReference'"))
        }
        return EditableModelResolution.Ok(model)
    }

    /**
     * Result of resolving a node reference plus checking its containing model is editable.
     */
    protected sealed class EditableNodeResolution {
        data class Ok(val node: SNode, val model: EditableSModel) : EditableNodeResolution()
        data class Err(val errJson: String) : EditableNodeResolution()
    }

    /**
     * Resolves the given node reference and validates that the resolved node is in an
     * [EditableSModel]. The error message used when the node is missing is parameterized
     * via [missingMessageBuilder] so callers can describe the role of the node ("Parent
     * node ... not found", "Child node ... not found", etc.) without re-implementing the
     * whole resolve sequence.
     *
     * Use this from inside a model-access action (e.g. executeShortCommandOnEdt { ... }) so the
     * resolution and the subsequent mutations happen under the same lock.
     */
    protected fun resolveEditableNodeAndModel(
        repository: SRepository,
        nodeReference: String,
        missingMessageBuilder: (String) -> String = { "Node '$it' not found" },
        nonEditableMessage: String = "Model containing the node is not editable"
    ): EditableNodeResolution {
        val sNodeRef = resolveNodeReference(repository, nodeReference)
        val node = sNodeRef?.resolve(repository)
            ?: return EditableNodeResolution.Err(errJson(missingMessageBuilder(nodeReference), McpErrorCode.NOT_FOUND))
        val model = node.model
        model?.let { transientModelRefusal(repository, it, "Node '$nodeReference'") }?.let { return EditableNodeResolution.Err(it) }
        if (model !is EditableSModel) {
            return EditableNodeResolution.Err(errJson(nonEditableMessage, McpErrorCode.NOT_EDITABLE))
        }
        if (!isModuleInProject(repository, model)) {
            return EditableNodeResolution.Err(crossProjectErr("Node '$nodeReference'"))
        }
        return EditableNodeResolution.Ok(node, model)
    }

    protected fun resolveEditableNodeAndModel(
        mpsProject: MPSProject,
        nodeReference: String,
        missingMessageBuilder: (String) -> String = { "Node '$it' not found" },
        nonEditableMessage: String = "Model containing the node is not editable"
    ): EditableNodeResolution {
        val repository = mpsProject.repository
        val projectNode = resolveNodeReference(mpsProject, nodeReference)?.resolve(repository)
        if (projectNode != null) {
            val model = projectNode.model
            if (model !is EditableSModel) {
                return EditableNodeResolution.Err(errJson(nonEditableMessage, McpErrorCode.NOT_EDITABLE))
            }
            return EditableNodeResolution.Ok(projectNode, model)
        }

        val sNodeRef = resolveNodeReference(repository, nodeReference)
        val node = sNodeRef?.resolve(repository)
            ?: return EditableNodeResolution.Err(errJson(missingMessageBuilder(nodeReference), McpErrorCode.NOT_FOUND))
        val model = node.model
        model?.let { transientModelRefusal(repository, it, "Node '$nodeReference'") }?.let { return EditableNodeResolution.Err(it) }
        if (model !is EditableSModel) {
            return EditableNodeResolution.Err(errJson(nonEditableMessage, McpErrorCode.NOT_EDITABLE))
        }
        if (!isModelInSelectedProject(mpsProject, model)) {
            return EditableNodeResolution.Err(crossProjectErr("Node '$nodeReference'"))
        }
        return EditableNodeResolution.Ok(node, model)
    }

    protected fun resolveEditableConceptNode(mpsProject: MPSProject, conceptRef: String): EditableNodeResolution {
        val projectNode = resolveConceptNode(mpsProject, conceptRef)
        if (projectNode != null) {
            val model = projectNode.model
            if (model !is EditableSModel) {
                return EditableNodeResolution.Err(errJson("Model containing concept '$conceptRef' is not editable", McpErrorCode.NOT_EDITABLE))
            }
            return EditableNodeResolution.Ok(projectNode, model)
        }

        val node = resolveConceptNode(mpsProject.repository, conceptRef)
            ?: return EditableNodeResolution.Err(errJson("Concept '$conceptRef' not found", McpErrorCode.NOT_FOUND))
        val model = node.model
        model?.let { transientModelRefusal(mpsProject.repository, it, "Concept '$conceptRef'") }?.let { return EditableNodeResolution.Err(it) }
        if (model !is EditableSModel) {
            return EditableNodeResolution.Err(errJson("Model containing concept '$conceptRef' is not editable", McpErrorCode.NOT_EDITABLE))
        }
        if (!isModelInSelectedProject(mpsProject, model)) {
            return EditableNodeResolution.Err(crossProjectErr("Concept '$conceptRef'"))
        }
        return EditableNodeResolution.Ok(node, model)
    }

    /**
     * NOT_EDITABLE for a write aimed at a transient model a make kept, naming its original model, or null for any other
     * model. Checked ahead of the project-membership check, which would answer a misleading cross-project error: a
     * transient model is an [EditableSModel] that belongs to no project.
     */
    protected fun transientModelRefusal(repository: SRepository, model: SModel, subject: String): String? =
        if (TransientModelsOps.isTransient(model)) errJson(TransientModelsOps.notEditableMessage(subject, model, repository), McpErrorCode.NOT_EDITABLE)
        else null

    /**
     * True if [model]'s owning module is part of the project that owns [repository]. A single MPS
     * instance shares one module repository across every open project, so the editable resolvers
     * must verify project membership explicitly: without it, a write tool selected for one project
     * (via `projectPath`) could resolve and mutate a node owned by a different open project.
     * Read-only/inspection tools deliberately do not apply this check — they may legitimately reach
     * into depended-upon libraries. When [repository] has no owning MPSProject (not a
     * [ProjectRepository]), the project cannot be identified and the check is skipped (returns true).
     */
    protected fun isModuleInProject(repository: SRepository, model: SModel): Boolean {
        val mpsProject = projectOf(repository) ?: return true
        val module = model.module ?: return false
        return isModuleInSelectedProject(mpsProject, module)
    }

    /** The [MPSProject] that owns [repository], or null when it is not a project repository. */
    private fun projectOf(repository: SRepository): MPSProject? =
        (repository as? ProjectRepository)?.project as? MPSProject

    protected fun isModuleInSelectedProject(mpsProject: MPSProject, module: SModule): Boolean =
        mpsProject.projectModulesWithGenerators.any { it.moduleReference == module.moduleReference }

    protected fun isModelInSelectedProject(mpsProject: MPSProject, model: SModel): Boolean =
        model.module?.let { isModuleInSelectedProject(mpsProject, it) } ?: false

    protected fun isModuleInAnotherOpenProject(mpsProject: MPSProject, module: SModule): Boolean {
        if (isModuleInSelectedProject(mpsProject, module)) return false
        val moduleReference = module.moduleReference
        return ProjectManager.getInstance().openProjects
            .asSequence()
            .mapNotNull { ProjectHelper.fromIdeaProject(it) }
            .filter { it !== mpsProject }
            .any { openProject ->
                openProject.projectModulesWithGenerators.any { it.moduleReference == moduleReference }
            }
    }

    protected fun isModelInAnotherOpenProject(mpsProject: MPSProject, model: SModel): Boolean =
        model.module?.let { isModuleInAnotherOpenProject(mpsProject, it) } ?: false

    protected fun isNodeInAnotherOpenProject(mpsProject: MPSProject, node: SNode): Boolean =
        node.model?.let { isModelInAnotherOpenProject(mpsProject, it) } ?: false

    protected fun isConceptFromAnotherOpenProject(mpsProject: MPSProject, concept: SAbstractConcept): Boolean =
        concept.sourceNode?.resolve(mpsProject.repository)?.let { isNodeInAnotherOpenProject(mpsProject, it) } ?: false

    /**
     * Per-call cache of "which open MPS project owns this element", used to add the foreign-project
     * markers (`containingProject` / `editableFromCurrentProject`) to returned JSON, and of each
     * language's [originTier] for ranking free-form lookups. Resolving
     * ownership rebuilds [MPSProject.getProjectModulesWithGenerators] (a read action that allocates a
     * fresh list and expands language-owned generators), so resolving it per node/concept/reference
     * would be O(elements x project-modules). This cache resolves the current project's module set
     * once and memoizes each module/concept lookup.
     *
     * LIFETIME — create one at the start of a single serialization and discard it when that
     * serialization returns; NEVER store it in a field, companion, or anything that outlives the call.
     * Every serialization runs inside a single model-access action held for the whole call:
     * [executeShortReadOnEdt] / [executeBackgroundRead] take a read lock, [executeShortCommandOnEdt]
     * takes a command/write lock. Registering or unregistering a module in the repository requires the
     * model-access WRITE lock, so while our read/command action is held no project's module set can
     * change, and a project cannot finish opening or closing (its modules cannot be (un)registered).
     * The memoized snapshot is therefore consistent for the call's lifetime — on the EDT or on a
     * background read thread alike; the guarantee comes from the lock, not from running on the EDT. A
     * later project open/close is observed by the next tool call, which builds a fresh cache — there is
     * nothing to invalidate because the cache never outlives the locked window.
     */
    protected class ProjectMembershipCache(override val currentProject: MPSProject?) : ConceptSuggestions.Membership {
        // Current project's own modules (+ owned generators), resolved once: membership is then a set
        // lookup instead of rebuilding projectModulesWithGenerators for every element.
        private val currentModuleRefs: Set<SModuleReference>? =
            currentProject?.projectModulesWithGenerators?.mapTo(HashSet()) { it.moduleReference }

        // Both maps store null values ("computed, owned by no open project"), so probe with containsKey
        // to distinguish "not yet computed" from "computed as none" (getOrPut would recompute on null).
        private val moduleOwner = HashMap<SModuleReference, MPSProject?>()
        private val conceptOwner = HashMap<SAbstractConcept, MPSProject?>()

        fun ownerOf(module: SModule): MPSProject? {
            val ref = module.moduleReference
            if (currentModuleRefs != null && ref in currentModuleRefs) return currentProject
            if (moduleOwner.containsKey(ref)) return moduleOwner[ref]
            // Sorted by base directory so a module two other open projects both register names the
            // same one on every call, not whichever project the IDE happens to list first.
            val owner = ProjectManager.getInstance().openProjects
                .asSequence()
                .mapNotNull { ProjectHelper.fromIdeaProject(it) }
                .sortedBy { it.project.basePath ?: "" }
                .firstOrNull { openProject -> openProject.projectModulesWithGenerators.any { it.moduleReference == ref } }
            moduleOwner[ref] = owner
            return owner
        }

        fun ownerOf(model: SModel): MPSProject? = model.module?.let { ownerOf(it) }

        fun ownerOf(node: SNode): MPSProject? = node.model?.let { ownerOf(it) }

        fun ownerOfLanguage(repository: SRepository, language: SLanguage): MPSProject? =
            language.sourceModuleReference.resolve(repository)?.let { ownerOf(it) }

        fun ownerOfConcept(repository: SRepository, concept: SAbstractConcept): MPSProject? {
            if (conceptOwner.containsKey(concept)) return conceptOwner[concept]
            val owner = concept.sourceNode?.resolve(repository)?.let { ownerOf(it) }
                ?: ownerOfLanguage(repository, concept.language)
            conceptOwner[concept] = owner
            return owner
        }

        private val originTiers = HashMap<SLanguage, Int>()

        /**
         * The languages [currentProject] uses: for every module of the project, the descriptor's
         * `languageVersions` (the extended-language closure of what the module uses, maintained by
         * `ModuleDependencyVersions`) and the languages its used devkits export; plus, for each of
         * its models that is already fully loaded, the languages and devkit-exported languages it
         * imports. The models make an import added this session count at once, before any save
         * writes it through to the descriptor; an unloaded model is never loaded for this, since
         * reading a model's imports goes through its full data. Descriptor stamps can over-approximate
         * — a language removed from every model but still stamped stays "used" — which only ranks it
         * one origin tier earlier.
         */
        private val usedLanguages: Set<SLanguage> by lazy {
            val project = currentProject ?: return@lazy emptySet()
            val repository = project.repository
            val used = HashSet<SLanguage>()
            val addDevkit = { ref: SModuleReference -> (ref.resolve(repository) as? DevKit)?.let { used.addAll(it.allExportedLanguageIds) } }
            for (module in project.projectModulesWithGenerators) {
                val descriptor = (module as? AbstractModule)?.moduleDescriptor
                if (descriptor != null) {
                    used.addAll(descriptor.languageVersions.keys)
                    descriptor.usedDevkits.forEach { addDevkit(it) }
                }
                for (model in module.models) {
                    if (model !is SModelBase || !model.isLoaded) continue
                    used.addAll(model.importedLanguageIds())
                    model.importedDevkits().forEach { addDevkit(it) }
                }
            }
            used
        }

        /**
         * [ConceptSuggestions.Membership.originTier]: defined when the `Language` module with
         * [language]'s id is one of [currentProject]'s own modules (a module registered by two
         * projects is the current one's), used when [usedLanguages] holds it. Owner lookup over
         * other open projects is not needed for the tier, so it stays lazy, for the markers only.
         */
        override fun originTier(language: SLanguage): Int {
            val project = currentProject ?: return ConceptSuggestions.ORIGIN_OTHER
            return originTiers.getOrPut(language) {
                val module = project.repository.getModule(ModuleId.regular(MetaIdHelper.getLanguage(language).idValue))
                when {
                    module != null && currentModuleRefs?.contains(module.moduleReference) == true -> ConceptSuggestions.ORIGIN_DEFINED
                    language in usedLanguages -> ConceptSuggestions.ORIGIN_USED
                    else -> ConceptSuggestions.ORIGIN_OTHER
                }
            }
        }

        /** True when [owner] is an open project other than [currentProject]: the element gets the foreign-project markers. */
        fun isForeign(owner: MPSProject?): Boolean {
            val current = currentProject ?: return false
            return owner != null && !sameOpenProject(owner, current)
        }
    }

    /** The concept scan and "did you mean" ranker for one tool call, sharing [cache]'s ownership lookups. */
    protected fun conceptSuggestions(repository: SRepository, cache: ProjectMembershipCache): ConceptSuggestions =
        ConceptSuggestions(repository, cache, ::getDoc, ::getDeprecationInfo)

    /**
     * The part of a "concept not found" rejection that names the concepts the caller probably meant:
     * [messageSuffix] (`. Closest concepts: A, B, C`) to append to the site's own message, and
     * [details] (`suggestions`, one `{qualifiedName, conceptReference, alias?, isAbstract?,
     * containingProject?, editableFromCurrentProject?}` each; the last two mark another open
     * project's concept, D130). Both are empty when nothing is close (study defect D116).
     */
    protected class ConceptHint(val messageSuffix: String, val details: Map<String, Any?>) {
        companion object {
            val NONE = ConceptHint("", emptyMap())
        }
    }

    /**
     * [ConceptHint] for a `concept` / `conceptReference` pair that resolved to no concept a node can
     * have. A candidate owned by another open project carries the foreign-project markers in
     * `details.suggestions` and ` (project <name>)` in the message; it is only a name to retry with,
     * never a write target (the writer still resolves the target model in the selected project).
     * Interface concepts are offered only with [includeInterfaces], since no node-creating site
     * accepts one, and the concepts [accept] refuses never are (a root needs a rootable one). When [concreteRequired], an abstract
     * candidate is kept but marked, so `Type` tells the caller to name a concrete subconcept rather
     * than vanishing from the list.
     *
     * The name comes from [concept], else from a `c:<language>/<id>:<qualified name>` or
     * `c:<language>/<id>(<qualified name>)` reference, else from a [conceptReference] that is not a
     * `c:` reference at all; a bare `c:<language>/<id>` has no name worth matching. A failure while
     * ranking yields [ConceptHint.NONE]: the hint must never replace the rejection it decorates.
     *
     * A named `c:` reference whose id names another concept than its name was refused for that
     * conflict, not because nothing matched (D115): the message then names the id's concept first
     * (`; its id names <qualified name> (<reference>), not <name>`), and `details.idNames` carries it
     * as `{qualifiedName, conceptReference}`. [includeInterfaces] lets a site that accepts an
     * interface concept (FIND_INSTANCES) be offered one.
     */
    protected fun conceptHint(
        repository: SRepository,
        currentProject: MPSProject?,
        concept: String?,
        conceptReference: String?,
        concreteRequired: Boolean = false,
        includeInterfaces: Boolean = false,
        accept: (SAbstractConcept) -> Boolean = { true }
    ): ConceptHint {
        val name = concept?.takeIf { it.isNotBlank() } ?: conceptReference?.let { nameInConceptReference(it) } ?: return ConceptHint.NONE
        val facade = PersistenceFacade.getInstance()
        val idConflict = conceptReference?.let { conceptNamedOnlyById(repository, it) }
        val conflictSuffix = idConflict?.let { "; its id names ${structureQualifiedName(it)} (${facade.asString(it)}), not $name" } ?: ""
        val conflictDetails: Map<String, Any?> = idConflict?.let {
            mapOf("idNames" to JsonObject().apply {
                addProperty("qualifiedName", structureQualifiedName(it))
                addProperty("conceptReference", facade.asString(it))
            })
        } ?: emptyMap()
        val cache = ProjectMembershipCache(currentProject)
        val candidates = try {
            conceptSuggestions(repository, cache)
                .suggest(name, MAX_REJECTION_SUGGESTIONS, ConceptSuggestions.Mode.REJECTION) {
                    (includeInterfaces || it !is SInterfaceConcept) && accept(it)
                }
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            logger.warn("Could not rank concept suggestions for '$name'", e)
            return ConceptHint(conflictSuffix, conflictDetails)
        }
        if (candidates.isEmpty()) return ConceptHint(conflictSuffix, conflictDetails)
        val markedAbstract = { c: SAbstractConcept -> concreteRequired && c is SConcept && c.isAbstract }
        val suggestions = JsonArray()
        val foreignOwner = { c: SAbstractConcept -> cache.ownerOfConcept(repository, c)?.takeIf { cache.isForeign(it) } }
        for (c in candidates) {
            suggestions.add(JsonObject().apply {
                addProperty("qualifiedName", structureQualifiedName(c))
                addProperty("conceptReference", facade.asString(c))
                c.conceptAlias?.takeIf { it.isNotEmpty() }?.let { addProperty("alias", it) }
                if (markedAbstract(c)) addProperty("isAbstract", true)
                addContainingProjectIfForeign(this, currentProject, c, repository, cache = cache)
            })
        }
        // The message carries the provenance too: a reader of the text alone must not take another
        // open project's concept for one of its own (D130).
        val names = candidates.joinToString(", ") { c ->
            structureQualifiedName(c) + (if (markedAbstract(c)) " (abstract)" else "") +
                (foreignOwner(c)?.let { " (project ${it.name})" } ?: "")
        }
        return ConceptHint("$conflictSuffix. Closest concepts: $names", conflictDetails + ("suggestions" to suggestions))
    }

    private fun nameInConceptReference(ref: String): String? {
        if (!ref.startsWith("c:")) return ref.takeIf { it.isNotBlank() && !it.contains('/') }
        val match = NAMED_CONCEPT_REFERENCE.matchEntire(ref) ?: return null
        return (match.groups[1] ?: match.groups[2])?.value
    }

    private fun projectReferenceJsonObject(project: MPSProject): JsonObject {
        val obj = JsonObject()
        obj.addProperty("name", project.name)
        normalizedBasePath(project)?.let { obj.addProperty("mpsProjectBaseDirectory", it) }
        return obj
    }

    /**
     * Absolute, normalized project base directory as a string, or null when unavailable or malformed.
     * Matches the derivation used by `mps_mcp_list_open_projects` so the value can be passed straight
     * back as the host `projectPath` selector for the foreign project.
     */
    private fun normalizedBasePath(project: MPSProject): String? {
        val base = project.project.basePath ?: return null
        return try {
            Paths.get(base).toAbsolutePath().normalize().toString()
        } catch (e: Throwable) {
            rethrowIfCancellation(e)
            null
        }
    }

    private fun foreignProjectField(prefix: String, name: String): String =
        if (prefix.isEmpty()) name else prefix + name.replaceFirstChar { it.uppercaseChar() }

    /**
     * Adds the foreign-project markers to [obj] when [containingProject] is a *different* open project
     * than [currentProject]: emits `<prefix>ContainingProject` plus `<prefix>EditableFromCurrentProject`
     * (always `false`). No-op when there is no current project, no containing project, or both denote
     * the same open project — so for a same-project or read-only-library element no marker is added and
     * absence of `editableFromCurrentProject` does NOT imply editable (use the element's `readOnly`).
     *
     * The typed overloads below resolve [containingProject] from a module/model/node/language/concept
     * and dispatch by that element parameter's static type, so always pass a typed value, never a bare
     * `null` literal. Pass a [ProjectMembershipCache] to share ownership lookups across one serialization
     * (see [ProjectMembershipCache] for the mandatory per-call lifetime); omit it and each call resolves
     * against a fresh single-use cache.
     */
    protected fun addContainingProjectIfForeign(
        obj: JsonObject,
        currentProject: MPSProject?,
        containingProject: MPSProject?,
        prefix: String = ""
    ) {
        if (currentProject == null || containingProject == null || sameOpenProject(containingProject, currentProject)) return
        obj.add(foreignProjectField(prefix, "containingProject"), projectReferenceJsonObject(containingProject))
        obj.addProperty(foreignProjectField(prefix, "editableFromCurrentProject"), false)
    }


    protected fun addContainingProjectIfForeign(
        obj: JsonObject,
        currentProject: MPSProject?,
        module: SModule?,
        prefix: String = "",
        cache: ProjectMembershipCache? = null
    ) {
        if (currentProject == null || module == null) return
        val c = cache ?: ProjectMembershipCache(currentProject)
        addContainingProjectIfForeign(obj, c.currentProject, c.ownerOf(module), prefix)
    }

    protected fun addContainingProjectIfForeign(
        obj: JsonObject,
        currentProject: MPSProject?,
        model: SModel?,
        prefix: String = "",
        cache: ProjectMembershipCache? = null
    ) {
        if (currentProject == null || model == null) return
        val c = cache ?: ProjectMembershipCache(currentProject)
        addContainingProjectIfForeign(obj, c.currentProject, c.ownerOf(model), prefix)
    }

    protected fun addContainingProjectIfForeign(
        obj: JsonObject,
        currentProject: MPSProject?,
        node: SNode?,
        prefix: String = "",
        cache: ProjectMembershipCache? = null
    ) {
        if (currentProject == null || node == null) return
        val c = cache ?: ProjectMembershipCache(currentProject)
        addContainingProjectIfForeign(obj, c.currentProject, c.ownerOf(node), prefix)
    }

    protected fun addContainingProjectIfForeign(
        obj: JsonObject,
        currentProject: MPSProject?,
        language: SLanguage?,
        repository: SRepository,
        prefix: String = "",
        cache: ProjectMembershipCache? = null
    ) {
        if (currentProject == null || language == null) return
        val c = cache ?: ProjectMembershipCache(currentProject)
        addContainingProjectIfForeign(obj, c.currentProject, c.ownerOfLanguage(repository, language), prefix)
    }

    protected fun addContainingProjectIfForeign(
        obj: JsonObject,
        currentProject: MPSProject?,
        concept: SAbstractConcept?,
        repository: SRepository,
        prefix: String = "",
        cache: ProjectMembershipCache? = null
    ) {
        if (currentProject == null || concept == null) return
        val c = cache ?: ProjectMembershipCache(currentProject)
        addContainingProjectIfForeign(obj, c.currentProject, c.ownerOfConcept(repository, concept), prefix)
    }

    /**
     * The response details naming the languages a write imported into a model ([added], in import
     * order): `addedUsedLanguages`, their qualified names (the shape MOVE_NODE_TO_PARENT has always
     * reported), and `addedUsedLanguageDetails`, one `{qualifiedName, languageReference}` object per
     * language with the foreign-project markers when another open project owns it. Importing and
     * instantiating such a language is allowed; the marker only says its definition is read-only
     * here. Empty when nothing was imported, so the keys are absent rather than empty.
     */
    protected fun addedUsedLanguagesDetails(added: Collection<SLanguage>, mpsProject: MPSProject?): Map<String, Any?> {
        if (added.isEmpty()) return emptyMap()
        val facade = PersistenceFacade.getInstance()
        val cache = ProjectMembershipCache(mpsProject)
        val details = JsonArray()
        for (language in added) {
            details.add(JsonObject().apply {
                addProperty("qualifiedName", language.qualifiedName)
                addProperty("languageReference", facade.asString(language))
                if (mpsProject != null) addContainingProjectIfForeign(this, mpsProject, language, mpsProject.repository, cache = cache)
            })
        }
        return linkedMapOf("addedUsedLanguages" to added.map { it.qualifiedName }, "addedUsedLanguageDetails" to details)
    }

    /**
     * Error for a write target that resolved to a module outside the selected project. Bare-name
     * lookups go through the shared (global) repository, so a name that collides with another open
     * project's model can resolve there; the message steers the caller to the persistent reference,
     * which carries the module id and is unambiguous.
     */
    protected fun crossProjectErr(what: String): String =
        errJson(
            "$what resolves to a module that is not part of the project selected by projectPath. " +
                "The MCP write tools refuse to modify a different open project. If the target really is " +
                "in this project, pass its persistent reference (r:.../i:... form) rather than a bare name.",
            McpErrorCode.INVALID_REQUEST,
        )

    /**
     * Result of resolving a concept reference and validating it is a rootable [SConcept].
     */
    protected sealed class RootableConceptResolution {
        data class Ok(
            val concept: SConcept,
            val warnings: List<String> = emptyList(),
            val resolvedFromShortName: Boolean = false
        ) : RootableConceptResolution()
        data class Err(val errJson: String) : RootableConceptResolution()
    }

    /** Result of resolving an unqualified short concept name within a model's in-scope languages. */
    protected sealed class ShortConceptResolution {
        data class Resolved(val concept: SAbstractConcept, val warning: String) : ShortConceptResolution()
        object NotFoundInScope : ShortConceptResolution()
        data class Ambiguous(val candidates: List<SAbstractConcept>) : ShortConceptResolution()
        data class NoneAssignable(val candidates: List<SAbstractConcept>) : ShortConceptResolution()
    }

    protected fun isUnqualifiedConceptName(name: String): Boolean =
        name.isNotBlank() && !name.contains('.') && !name.contains('/') && !name.contains(':')

    /**
     * Languages in scope of [model] for short concept-name resolution: direct used languages and
     * used-devkit exports ([ModelDependencyResolver.usedLanguages]), [extraLanguages] (e.g.
     * `ConceptGate.addedLanguages` so dry-run and real writes agree), and their extended languages
     * ([SLanguageHierarchy.getExtendedLangs] plus declared extended languages of language modules).
     */
    protected fun inScopeLanguages(
        model: SModel,
        extraLanguages: Collection<SLanguage> = emptyList()
    ): Set<SLanguage> {
        val scope = LinkedHashSet<SLanguage>(extraLanguages)
        val repository = model.repository ?: return scope
        val registry = LanguageRegistry.getInstance(repository)
        scope.addAll(ModelDependencyResolver(registry, repository).usedLanguages(model))
        val queue = ArrayDeque(scope)
        val visited = HashSet(scope)
        while (queue.isNotEmpty()) {
            val lang = queue.removeFirst()
            val module = languageModuleOf(repository, lang)
            if (module != null) {
                for (extRef in module.extendedLanguageRefs) {
                    if (extRef.moduleId !is ModuleId.Regular) continue
                    val extLang = languageForId(repository, MetaIdByDeclaration.ref2LangId(extRef)) ?: continue
                    if (visited.add(extLang)) {
                        scope.add(extLang)
                        queue.add(extLang)
                    }
                }
            }
            for (extLang in SLanguageHierarchy(registry, listOf(lang)).getExtendedLangs { }) {
                if (visited.add(extLang)) {
                    scope.add(extLang)
                    queue.add(extLang)
                }
            }
        }
        return scope
    }

    protected fun allRepositoryLanguages(repository: SRepository): Set<SLanguage> {
        val languages = LinkedHashSet<SLanguage>()
        languages.addAll(LanguageRegistry.getInstance(repository).allLanguages)
        for (module in repository.modules) {
            if (module is Language) languages.add(MetaAdapterByDeclaration.getLanguage(module))
        }
        return languages
    }

    protected fun conceptsNamedInLanguages(
        repository: SRepository,
        languages: Collection<SLanguage>,
        simpleName: String
    ): List<SAbstractConcept> {
        val registry = LanguageRegistry.getInstance(repository)
        val result = LinkedHashMap<SAbstractConcept, Unit>()
        for (lang in languages) {
            val runtime = registry.getLanguage(lang)
            runtime?.concepts?.forEach { concept ->
                if (concept.name == simpleName) result[concept] = Unit
            }
            val langModule = languageModuleOf(repository, lang)
            val structure = langModule?.structureModelDescriptor
                ?.takeIf { runtime == null || it.isLoaded || !langModule.isReadOnly }
            structure?.rootNodes?.forEach { root ->
                if (root.name == simpleName && root.concept.isSubConceptOf(SNodeUtil.concept_AbstractConceptDeclaration)) {
                    val concept = StructureDeclarations.conceptOf(root) ?: return@forEach
                    result.putIfAbsent(concept, Unit)
                }
            }
        }
        return result.keys.toList()
    }

    protected fun isConcreteConcept(concept: SAbstractConcept, repository: SRepository): Boolean {
        if (concept !is SConcept) return false
        if (concept.isValid) return !concept.isAbstract
        val decl = concept.sourceNode?.resolve(repository)
            ?: resolveConceptNode(repository, PersistenceFacade.getInstance().asString(concept))
            ?: return false
        return decl.getProperty(StructureLanguageMeta.abstractConceptDeclarationAbstractProperty) != "true"
    }

    protected fun resolveShortConceptInScope(
        repository: SRepository,
        model: SModel,
        simpleName: String,
        extraLanguages: Collection<SLanguage> = emptyList(),
        pathSuffix: String = "",
        narrowPredicate: (SAbstractConcept) -> Boolean
    ): ShortConceptResolution {
        val scope = inScopeLanguages(model, extraLanguages)
        val matches = conceptsNamedInLanguages(repository, scope, simpleName)
            .sortedBy { structureQualifiedName(it) }
        return when (matches.size) {
            0 -> ShortConceptResolution.NotFoundInScope
            1 -> {
                val single = matches.single()
                ShortConceptResolution.Resolved(
                    single,
                    "Short concept name '$simpleName'$pathSuffix resolved to '${structureQualifiedName(single)}'; prefer the fully qualified name."
                )
            }
            else -> {
                val narrowed = matches.filter(narrowPredicate)
                when (narrowed.size) {
                    1 -> {
                        val single = narrowed.single()
                        ShortConceptResolution.Resolved(
                            single,
                            "Short concept name '$simpleName'$pathSuffix resolved to '${structureQualifiedName(single)}'; prefer the fully qualified name."
                        )
                    }
                    0 -> ShortConceptResolution.NoneAssignable(matches)
                    else -> ShortConceptResolution.Ambiguous(narrowed)
                }
            }
        }
    }

    /**
     * Resolves an unqualified short concept name across the repository for model-less callers
     * (such as `query_types`), rejecting colliding names with [McpInvalidRequestException] and
     * `details.candidates`. Returns `null` when no concept has that name.
     */
    protected fun resolveShortConceptInRepository(
        repository: SRepository,
        simpleName: String,
        path: String,
        requireConcrete: Boolean
    ): SAbstractConcept? {
        val allMatches = conceptsNamedInLanguages(repository, allRepositoryLanguages(repository), simpleName)
            .sortedBy { structureQualifiedName(it) }
        return when (allMatches.size) {
            0 -> null
            1 -> allMatches.single()
            else -> {
                val matching = if (requireConcrete) {
                    allMatches.filter { isConcreteConcept(it, repository) }
                } else {
                    allMatches.filterIsInstance<SConcept>()
                }
                when (matching.size) {
                    1 -> matching.single()
                    0 -> {
                        val fqns = allMatches.map { structureQualifiedName(it) }
                        val requirement = if (requireConcrete) "concrete" else "a non-interface concept"
                        throw McpInvalidRequestException(
                            "Short concept name '$simpleName' at $path matches ${fqns.size} concepts (${fqns.joinToString(", ")}), none of which is $requirement. Use a fully qualified concept name.",
                            mapOf("candidates" to fqns)
                        )
                    }
                    else -> {
                        val fqns = matching.map { structureQualifiedName(it) }
                        val kind = if (requireConcrete) "concrete concepts" else "concepts"
                        throw McpInvalidRequestException(
                            "Ambiguous short concept name '$simpleName' at $path: matches ${fqns.size} $kind (${fqns.joinToString(", ")}). Use a fully qualified concept name.",
                            mapOf("candidates" to fqns)
                        )
                    }
                }
            }
        }
    }

    /**
     * Resolves a concept reference (or concept name) and validates that the result is
     * a rootable [SConcept]. Either [conceptName] or [conceptReference] (or both) must
     * be non-blank; [conceptReference] is tried first. Unqualified short names in
     * [conceptName] are resolved only within [model]'s in-scope languages (plus
     * [extraLanguages]). [label] is appended to error and warning messages so batch
     * callers can identify which entry failed (e.g. " [3]").
     */
    protected fun resolveRootableConcept(
        mpsProject: MPSProject,
        conceptName: String?,
        conceptReference: String?,
        label: String = "",
        model: SModel? = null,
        extraLanguages: Collection<SLanguage> = emptyList()
    ): RootableConceptResolution {
        if (conceptName.isNullOrBlank() && conceptReference.isNullOrBlank()) {
            return RootableConceptResolution.Err(
                errJson("Either 'concept' (qualifiedName) or 'conceptReference' must be provided$label", McpErrorCode.INVALID_REQUEST)
            )
        }
        val repository = mpsProject.repository
        val rawByRef = if (!conceptReference.isNullOrBlank() && !isUnqualifiedConceptName(conceptReference)) {
            resolveConceptPreferringProject(mpsProject, conceptReference)
        } else {
            null
        }
        val byRef = rawByRef as? SConcept
        var shortNameWarning: String? = null
        var resolvedFromShortName = false
        val sConcept: SAbstractConcept = byRef ?: when {
            conceptName.isNullOrBlank() ->
                rawByRef ?: return RootableConceptResolution.Err(rootableConceptNotFound(mpsProject, conceptName, conceptReference, label))
            model != null && isUnqualifiedConceptName(conceptName) -> {
                val pathSuffix = if (label.isEmpty()) "" else " at$label"
                when (val resolved = resolveShortConceptInScope(repository, model, conceptName, extraLanguages, pathSuffix) {
                    isConcreteConcept(it, repository) && isRootable(it, repository)
                }) {
                    is ShortConceptResolution.Resolved -> {
                        shortNameWarning = resolved.warning
                        resolvedFromShortName = true
                        resolved.concept
                    }
                    is ShortConceptResolution.NotFoundInScope -> {
                        if (rawByRef != null) {
                            rawByRef
                        } else {
                            val hint = conceptHint(repository, mpsProject, conceptName, conceptReference) {
                                it is SConcept && isRootable(it, repository)
                            }
                            return RootableConceptResolution.Err(
                                errJson(
                                    "Concept '$conceptName' not found in languages used by model '${model.name.value}'$label " +
                                        "(use a fully qualified concept name to auto-import a language)" + hint.messageSuffix,
                                    McpErrorCode.NOT_FOUND,
                                    hint.details
                                )
                            )
                        }
                    }
                    is ShortConceptResolution.Ambiguous -> {
                        val fqns = resolved.candidates.map { structureQualifiedName(it) }
                        return RootableConceptResolution.Err(
                            errJson(
                                "Ambiguous short concept name '$conceptName'$label: matches ${fqns.size} in-scope rootable concepts (${fqns.joinToString(", ")}). Use a fully qualified concept name.",
                                McpErrorCode.INVALID_REQUEST,
                                mapOf("candidates" to fqns)
                            )
                        )
                    }
                    is ShortConceptResolution.NoneAssignable -> {
                        val fqns = resolved.candidates.map { structureQualifiedName(it) }
                        return RootableConceptResolution.Err(
                            errJson(
                                "Short concept name '$conceptName'$label matches ${fqns.size} in-scope concepts (${fqns.joinToString(", ")}), none of which is a concrete rootable concept. Use a fully qualified concept name.",
                                McpErrorCode.INVALID_REQUEST,
                                mapOf("candidates" to fqns)
                            )
                        )
                    }
                }
            }
            else -> resolveConceptPreferringProject(mpsProject, conceptName)
                ?: rawByRef
                ?: return RootableConceptResolution.Err(rootableConceptNotFound(mpsProject, conceptName, conceptReference, label))
        }
        if (sConcept !is SConcept || !isRootable(sConcept, repository)) {
            return RootableConceptResolution.Err(
                errJson("Concept '${sConcept.name}' is not a rootable concept$label", McpErrorCode.INVALID_REQUEST)
            )
        }
        val warnings = buildList {
            if (!conceptReference.isNullOrBlank() && byRef == null) {
                add(
                    "conceptReference '$conceptReference'$label does not resolve to a loaded concrete concept and was ignored; " +
                        "the node was created from concept '$conceptName'"
                )
            }
            if (shortNameWarning != null) add(shortNameWarning)
        }
        return RootableConceptResolution.Ok(sConcept, warnings, resolvedFromShortName)
    }

    private fun rootableConceptNotFound(
        mpsProject: MPSProject,
        conceptName: String?,
        conceptReference: String?,
        label: String
    ): String {
        val foreignConcept = (if (!conceptReference.isNullOrBlank() && !isUnqualifiedConceptName(conceptReference)) resolveConcept(mpsProject.repository, conceptReference) else null)
            ?: (if (!conceptName.isNullOrBlank() && !isUnqualifiedConceptName(conceptName)) resolveConcept(mpsProject.repository, conceptName) else null)
        return if (foreignConcept != null && isConceptFromAnotherOpenProject(mpsProject, foreignConcept)) {
            val displayConcept = conceptReference?.takeIf { it.isNotBlank() } ?: conceptName?.takeIf { it.isNotBlank() }
            crossProjectErr("Concept '$displayConcept'")
        }
        else {
            val repository = mpsProject.repository
            val hint = conceptHint(repository, mpsProject, conceptName, conceptReference) { it is SConcept && isRootable(it, repository) }
            errJson(
                "Concept not found$label: concept='$conceptName', conceptReference='$conceptReference'" + hint.messageSuffix,
                McpErrorCode.NOT_FOUND,
                hint.details
            )
        }
    }

    /**
     * Returns true if any of the given used-DevKit references resolves to a [DevKit]
     * for which [predicate] holds. Skips refs that don't resolve or aren't DevKits.
     */
    protected fun isProvidedByUsedDevkit(
        devkitRefs: Iterable<SModuleReference>,
        repository: SRepository,
        predicate: (DevKit) -> Boolean
    ): Boolean = devkitRefs.asSequence()
        .mapNotNull { it.resolve(repository) as? DevKit }
        .any(predicate)

    /**
     * Resolves the given module name/reference and validates that it is an [AbstractModule]
     * with a non-null descriptor. Optionally also enforces that the module is writable.
     */
    protected fun resolveAbstractModuleWithDescriptor(
        mpsProject: MPSProject,
        moduleName: String,
        projectOnly: Boolean = true,
        requireWritable: Boolean = false
    ): AbstractModuleResolution {
        val module = resolveModule(mpsProject, moduleName, projectOnly)
            ?: return AbstractModuleResolution.Err("Module $moduleName not found", McpErrorCode.NOT_FOUND)
        val abstractModule = module as? AbstractModule
            ?: return AbstractModuleResolution.Err(
                "Module $moduleName is not an AbstractModule",
                McpErrorCode.INVALID_REQUEST,
            )
        if (requireWritable && abstractModule.isReadOnly) {
            return AbstractModuleResolution.Err("Module $moduleName is read-only", McpErrorCode.NOT_EDITABLE)
        }
        val descriptor = abstractModule.moduleDescriptor
            ?: return AbstractModuleResolution.Err(
                "Module $moduleName has no descriptor",
                McpErrorCode.INVALID_REQUEST,
            )
        return AbstractModuleResolution.Ok(abstractModule, descriptor)
    }

    /**
     * Reads the set of registered languages under the LanguageRegistry's read lock.
     * This serves as a lightweight synchronization point: it ensures the caller
     * observes the same registry state that was established by a preceding
     * afterLanguagesLoaded notification (which holds the write lock while updating).
     */
    protected fun refreshRegistries(repository: SRepository) {
        LanguageRegistry.getInstance(repository).allLanguages
    }

    /**
     * Returns [json] inline inside the ok envelope when it is at most [maxInlineBytes] long, and
     * saves it to a temp file (path in `data`) otherwise. Inlining small payloads is what spares
     * the caller a second round trip just to read a few identifiers back from disk; the temp-file
     * fallback keeps large results below the MCP response-size limit.
     */
    protected fun finalizeResult(
        json: String,
        maxInlineBytes: Int = DEFAULT_MAX_INLINE_BYTES,
        details: Map<String, Any?> = emptyMap(),
        warnings: List<String> = emptyList()
    ): String {
        if (json.length > maxInlineBytes) return saveToTempFileResult(json, details, warnings)
        if (details.isEmpty() && warnings.isEmpty()) return okJson(json)
        return okJson(JsonParser.parseString(json), warnings = warnings, details = details)
    }

    /**
     * [finalizeResult] for a plain-text printout: [text] inline as a JSON string when that string is at most
     * [maxInlineBytes] long, else written as raw text to a `.txt` temp file whose path is `data`. The file is
     * not an envelope and no mutation tool consumes it, so it is not registered in [createdTempJsonFiles].
     */
    protected fun finalizeTextResult(
        text: String,
        maxInlineBytes: Int,
        details: Map<String, Any?> = emptyMap(),
        warnings: List<String> = emptyList()
    ): String {
        val payload = JsonPrimitive(text)
        if (payload.toString().length <= maxInlineBytes) return okJson(payload, warnings = warnings, details = details)
        return try {
            val file = File.createTempFile(TEMP_JSON_PREFIX, ".txt")
            file.deleteOnExit()
            file.writeText(text, Charsets.UTF_8)
            okJson(JsonPrimitive(file.absolutePath), warnings = warnings, details = details)
        } catch (e: IOException) {
            logger.warn("Failed to save MCP tool result to a temporary file", e)
            errJson("Failed to save result to a temporary file: ${e.message}")
        }
    }

    /**
     * The envelope warning for a printout that contains records whose concept is not loaded (the
     * `unloadedConcepts` sink of [nodeHierarchyJsonObject]); empty when there are none. Without it a
     * reader took such a printout as the whole node and reported the content as missing (D89).
     */
    protected fun unloadedConceptsWarnings(concepts: Collection<SAbstractConcept>, agenticView: Boolean = false): List<String> {
        if (concepts.isEmpty()) return emptyList()
        val names = concepts.map { structureQualifiedName(it) }.distinct().sorted()
        val listed = names.take(5).joinToString(", ") + if (names.size > 5) ", … (+${names.size - 5} more)" else ""
        val markers = if (agenticView) {
            "marked !undeclared, with no empty: line (!conceptNotLoaded on each such node)"
        } else {
            "marked declared:false, with types, cardinalities and docs only for features of loaded languages (conceptLoaded:false on each such node)"
        }
        return listOf(
            "Printed nodes use ${names.size} concept(s) that are not loaded, because their language is not loaded or " +
                "no longer declares them ($listed): " +
                "what they store is printed from the stored node, $markers. Run mps_mcp_alter_nodes MAKE with rebuild=true on the " +
                "language module for the full record, or read the editor projection with format \"PLAIN TEXT\"."
        )
    }

    /** An [AgenticViewRenderer] for one render under a read action; a model of another open project is `!foreign`. */
    protected fun agenticViewRenderer(mpsProject: MPSProject): AgenticViewRenderer {
        val membership = ProjectMembershipCache(mpsProject)
        return AgenticViewRenderer(mpsProject.repository, ::propertyDisplayValue, ::defaultEnumLiteralName, ::getDeprecationInfo) { model ->
            membership.ownerOf(model)?.let { !sameOpenProject(it, mpsProject) } ?: false
        }
    }

    /**
     * The envelope of an `AGENTIC VIEW` [rendering] cut to fit [maxInlineBytes]: `details.agenticView` is [counts]
     * followed by `nodes`, `printedNodes`, with [codeAsText] `collapsed` (the printed code lines) and, for a cut, `cut`
     * and `wholeChars`. When not even the roots fit, the
     * warning starts with [floorExceeds] ("The node alone exceeds") and ends with [smaller], how to print less.
     */
    protected fun agenticViewResult(
        rendering: AgenticViewRenderer.Rendering,
        maxInlineBytes: Int,
        counts: Map<String, Any?>,
        warnings: List<String>,
        floorExceeds: String,
        smaller: String,
        codeAsText: Boolean = false,
    ): String {
        val fit = rendering.fit(maxInlineBytes)
        val allWarnings = ArrayList(warnings)
        allWarnings += unloadedConceptsWarnings(fit.unloadedConcepts, agenticView = true)
        val agenticView = LinkedHashMap(counts)
        agenticView["nodes"] = rendering.totalNodes
        agenticView["printedNodes"] = fit.printedNodes
        if (codeAsText) agenticView["collapsed"] = fit.collapsed
        if (fit.cut) {
            agenticView["cut"] = true
            val wholeChars = rendering.wholeChars
            agenticView["wholeChars"] = wholeChars
            allWarnings += "The printout was cut to fit maxInlineBytes=$maxInlineBytes: ${fit.printedNodes} of ${rendering.totalNodes} nodes printed " +
                "(the whole printout is $wholeChars chars); a node marked (+N) has N descendants that are not printed; " +
                "print the (+N) nodes you need by their ids rather than raising maxInlineBytes"
        }
        if (!fit.inline) {
            allWarnings += "$floorExceeds maxInlineBytes=$maxInlineBytes, so `data` is the path of a .txt file holding " +
                "the whole printout as raw text (not a JSON envelope); $smaller"
        }
        return finalizeTextResult(fit.text, if (fit.inline) Int.MAX_VALUE else maxInlineBytes, mapOf("agenticView" to agenticView), allWarnings)
    }

    protected fun saveToTempFileResult(json: String): String {
        return try {
            val tempFile = saveToTempFile(json)
            okJsonString(tempFile.absolutePath)
        } catch (e: Exception) {
            logger.warn("Failed to save MCP tool result to a temporary file", e)
            errJson("Failed to save result to a temporary file: ${e.message}")
        }
    }

    /**
     * Like [saveToTempFileResult] but attaches [details] to the ok envelope, sharing the same
     * temp-file IO error handling so a write failure degrades to a clean errJson on both paths
     * (a caller that inlined `saveToTempFile` for the details case would leak the raw IO exception
     * as an INTERNAL_ERROR and lose the details). Falls back to the plain form when [details] is empty.
     */
    protected fun saveToTempFileResult(
        json: String,
        details: Map<String, Any?>,
        warnings: List<String> = emptyList()
    ): String {
        if (details.isEmpty() && warnings.isEmpty()) return saveToTempFileResult(json)
        return try {
            val tempFile = saveToTempFile(json)
            okJson(JsonPrimitive(tempFile.absolutePath), warnings = warnings, details = details)
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            logger.warn("Failed to save MCP tool result to a temporary file", e)
            errJson("Failed to save result to a temporary file: ${e.message}")
        }
    }

    /**
     * What would fit where an [AssignabilityException] was raised: [lines] are appended to its message
     * verbatim, [details] become the envelope's `details`.
     */
    class AssignabilityHint(val lines: List<String>, val details: Map<String, Any?>)

    class AssignabilityException(
        val jsonPath: String,
        val actualConcept: String,
        val expectedConcepts: List<String>,
        val parentConcept: String,
        val role: String,
        val hint: AssignabilityHint? = null
    ) : McpUserException(
        McpErrorCode.INVALID_REFERENCE,
        "Concept assignability error at JSON path '$jsonPath':\n" +
                " - Actual concept: '$actualConcept'\n" +
                " - Expected concept(s): ${expectedConcepts.joinToString(", ") { "'$it'" }}\n" +
                " - Parent concept: '$parentConcept'\n" +
                " - Role: '$role'" +
                hint?.lines.orEmpty().joinToString("") { "\n$it" },
        hint?.details.orEmpty()
    )

    fun parseJson(jsonString: String): JsonObject {
        return parseJson(jsonString, JsonObject::class.java)
    }

    fun parseJsonElement(jsonString: String): JsonElement {
        return parseJson(jsonString, JsonElement::class.java)
    }

    fun <T> parseJson(jsonString: String, type: java.lang.reflect.Type, guidance: JsonInputGuidance = JsonInputGuidance.FILE): T {
        if (jsonString.isBlank()) {
            throw McpInvalidRequestException("JSON string is empty or blank")
        }
        try {
            return GSON.fromJson(jsonString, type)
                ?: throw McpInvalidRequestException("JSON value is null")
        } catch (e: JsonSyntaxException) {
            throw McpInvalidRequestException(JsonSyntaxErrors.describe(jsonString, e.message ?: "Invalid JSON syntax", guidance))
        }
    }

    /** Parses an operation tool's `parameters` object; a blank blob stays null for the key checks to answer (a literal `null` is a syntax error). */
    protected fun parseParametersBlob(parameters: String, nestedFileKeys: List<String> = emptyList()): JsonObject? =
        try {
            GSON.fromJson(parameters, JsonObject::class.java)
        } catch (e: JsonSyntaxException) {
            throw McpInvalidRequestException(JsonSyntaxErrors.describe(parameters, e.message ?: "Invalid JSON syntax", JsonInputGuidance.inlineOnly(nestedFileKeys)))
        }

    protected fun namedReferenceJsonObject(name: String, reference: String): JsonObject {
        val obj = JsonObject()
        obj.addProperty("name", name)
        obj.addProperty("reference", reference)
        return obj
    }

    protected fun moduleReferenceJsonObject(ref: SModuleReference): JsonObject =
        namedReferenceJsonObject(ref.moduleName ?: "", PersistenceFacade.getInstance().asString(ref))

    protected fun moduleReferenceJsonObject(ref: SModuleReference, currentProject: MPSProject?, cache: ProjectMembershipCache? = null): JsonObject =
        moduleReferenceJsonObject(ref).also {
            addContainingProjectIfForeign(it, currentProject, currentProject?.let { project -> ref.resolve(project.repository) }, cache = cache)
        }

    protected fun modelReferenceJsonObject(ref: SModelReference): JsonObject =
        namedReferenceJsonObject(ref.modelName, PersistenceFacade.getInstance().asString(ref))

    protected fun modelReferenceJsonObject(ref: SModelReference, currentProject: MPSProject?, cache: ProjectMembershipCache? = null): JsonObject =
        modelReferenceJsonObject(ref).also {
            addContainingProjectIfForeign(it, currentProject, currentProject?.let { project -> ref.resolve(project.repository) }, cache = cache)
        }

    protected fun languageReferenceJsonObject(language: SLanguage, currentProject: MPSProject?, cache: ProjectMembershipCache? = null): JsonObject =
        namedReferenceJsonObject(language.qualifiedName, PersistenceFacade.getInstance().asString(language)).also {
            currentProject?.let { project -> addContainingProjectIfForeign(it, project, language, project.repository, cache = cache) }
        }

    protected fun <T> namedReferenceJsonArray(
        items: Iterable<T>,
        itemName: (T) -> String,
        itemReference: (T) -> String,
        configure: (JsonObject.(T) -> Unit)? = null
    ): JsonArray {
        val result = JsonArray()
        for (item in items) {
            val obj = namedReferenceJsonObject(itemName(item), itemReference(item))
            configure?.invoke(obj, item)
            result.add(obj)
        }
        return result
    }

    private fun devkitExtendedDevkitsJsonArray(descriptor: DevkitDescriptor, currentProject: MPSProject): JsonArray =
        namedReferenceJsonArray(
            items = descriptor.extendedDevkits,
            itemName = { it.moduleName ?: "" },
            itemReference = { PersistenceFacade.getInstance().asString(it) }
        ) {
            addContainingProjectIfForeign(this, currentProject, it.resolve(currentProject.repository))
        }

    private fun devkitExportedLanguagesJsonArray(descriptor: DevkitDescriptor, currentProject: MPSProject): JsonArray =
        namedReferenceJsonArray(
            items = descriptor.exportedLanguages,
            itemName = { it.moduleName ?: "" },
            itemReference = { PersistenceFacade.getInstance().asString(it) }
        ) {
            addContainingProjectIfForeign(this, currentProject, it.resolve(currentProject.repository) as? Language)
        }

    private fun devkitExportedSolutionsJsonArray(descriptor: DevkitDescriptor, currentProject: MPSProject): JsonArray =
        namedReferenceJsonArray(
            items = descriptor.exportedSolutions,
            itemName = { it.moduleName ?: "" },
            itemReference = { PersistenceFacade.getInstance().asString(it) }
        ) {
            addContainingProjectIfForeign(this, currentProject, it.resolve(currentProject.repository))
        }

    private fun associatedGenPlanJsonObject(plan: SModelReference, currentProject: MPSProject): JsonObject =
        modelReferenceJsonObject(plan, currentProject)

    protected fun nodeInfoJsonObject(n: SNode, currentProject: MPSProject? = null, cache: ProjectMembershipCache? = null): JsonObject {
        // A node of an unbuilt concept has no descriptor; its presentation is the fail-safe
        // "<Concept> (concept is not found)", which must not pose as a name (D112).
        val conceptLoaded = n.concept.isValid
        val name = if (conceptLoaded) n.name ?: n.presentation
        else n.getProperty(SNodeUtil.property_INamedConcept_name) ?: n.concept.name
        val concept = n.concept.name
        val conceptReference = PersistenceFacade.getInstance().asString(n.concept)
        val declarationNode = n.concept.sourceNode?.resolve(n.model?.repository)
        val conceptDoc = getDoc(declarationNode)
        val conceptDeprecated = getDeprecationInfo(declarationNode)
        val reference = PersistenceFacade.getInstance().asString(n.reference)
        val modelReference = n.model?.let { PersistenceFacade.getInstance().asString(it.reference) } ?: ""
        val moduleReference = n.model?.module?.let { PersistenceFacade.getInstance().asString(it.moduleReference) } ?: ""
        val virtualFolder = n.getProperty(SNodeUtil.property_BaseConcept_virtualPackage) ?: ""
        val parentReference = n.parent?.let { PersistenceFacade.getInstance().asString(it.reference) } ?: ""
        val rootReference = PersistenceFacade.getInstance().asString(n.containingRoot.reference)
        val isRoot = n.parent == null

        val obj = JsonObject()
        obj.addProperty("name", name)
        obj.addProperty("concept", concept)
        if (!conceptLoaded) obj.addProperty("conceptLoaded", false)
        obj.addProperty("conceptDoc", conceptDoc)
        obj.addProperty("conceptDeprecated", conceptDeprecated)
        obj.addProperty("conceptReference", conceptReference)
        obj.addProperty("reference", reference)
        obj.addProperty("parentReference", parentReference)
        obj.addProperty("rootReference", rootReference)
        if (!isRoot) {
            // Spares search callers (FIND_INSTANCES/FIND_USAGES) a follow-up GET_ROOT call just
            // to learn which root a hit lives in. Omitted for roots, where it would equal "name".
            obj.addProperty("rootName", n.containingRoot.let { it.name ?: it.presentation })
        }
        obj.addProperty("modelReference", modelReference)
        obj.addProperty("moduleReference", moduleReference)
        obj.addProperty("virtualFolder", virtualFolder)
        obj.addProperty("isRoot", isRoot)
        obj.addProperty("present", true)
        val c = cache ?: ProjectMembershipCache(currentProject)
        addContainingProjectIfForeign(obj, currentProject, n, cache = c)
        n.model?.repository?.let { addContainingProjectIfForeign(obj, currentProject, n.concept, it, "concept", c) }
        return obj
    }

    protected fun nodeInfoJson(n: SNode, currentProject: MPSProject? = null, cache: ProjectMembershipCache? = null): String {
        return nodeInfoJsonObject(n, currentProject, cache).toString()
    }

    /**
     * [nodeInfoJsonObject] plus an `index` property giving the node's 0-based position within its
     * containment role. Lets callers see where a node actually landed after an insert or move —
     * in particular when an out-of-range `position` was clamped to an append. The `index` is
     * omitted for nodes with no parent/containment (e.g. roots).
     */
    protected fun nodeInfoJsonObjectWithIndex(n: SNode, currentProject: MPSProject? = null, cache: ProjectMembershipCache? = null): JsonObject =
        nodeInfoJsonObject(n, currentProject, cache).also { info ->
            val containment = n.containmentLink
            val parentNode = n.parent
            if (containment != null && parentNode != null) {
                info.addProperty("index", parentNode.getChildren(containment).toList().indexOf(n))
            }
        }

    /**
     * How much of each node record [nodeHierarchyJsonObject] writes, and how far it descends.
     *
     * [FULL] reproduces the only shape this serializer had before projection existed, so every
     * caller that does not opt in keeps its output byte for byte. A [names] projection keeps just
     * enough to identify a node and address it again — the question "what roots does this model
     * have, and what are their names and ids", which used to cost the whole AST (study defect
     * D38). Concept-level documentation and deprecation are not reported at that level.
     *
     * [depth] bounds the descent below the node the dump starts at, and is only consulted when
     * the caller asked for the inlined tree at all (`deep`). `-1` descends without a bound; at a
     * bound, the role object falls back to the same `{name, reference}` child summary the
     * non-deep path writes, marked with `childrenTruncated`.
     */
    protected class NodeProjection private constructor(val names: Boolean, val depth: Int) {
        /** The projection for the children of a node rendered at this level. */
        fun descend(): NodeProjection = if (depth < 0) this else NodeProjection(names, depth - 1)

        /** True when the children of a node rendered at this level must not be inlined. */
        fun atDepthLimit(): Boolean = depth == 0

        companion object {
            val FULL: NodeProjection = NodeProjection(names = false, depth = -1)

            fun of(names: Boolean, depth: Int): NodeProjection =
                NodeProjection(names, if (depth < 0) -1 else depth)
        }
    }

    protected fun nodeHierarchyToJson(
        node: SNode,
        deep: Boolean,
        currentProject: MPSProject? = null,
        cache: ProjectMembershipCache? = null,
        projection: NodeProjection = NodeProjection.FULL,
        unloadedConcepts: MutableSet<SAbstractConcept>? = null
    ): String {
        return nodeHierarchyJsonObject(node, deep, currentProject, cache, projection, unloadedConcepts).toString()
    }

    /**
     * One node record, and with [deep] its inlined subtree.
     *
     * The record lists what the node *stores*, not only what its concept declares. A stored
     * property, child role or reference that the concept does not declare is appended after the
     * declared ones with `declared:false` — a node whose concept is not loaded declares nothing,
     * and printing only the declared features made its whole content vanish (study defect D89).
     * Descriptor-only keys (type, cardinality, doc) are written for such a feature only when the
     * feature itself is valid; an invalid adapter answers `BaseConcept` / `0..n`, which is wrong
     * rather than unknown. A record whose concept is not loaded carries `conceptLoaded:false`, and
     * its concept is added to [unloadedConcepts] so the tool can warn once per envelope.
     */
    protected fun nodeHierarchyJsonObject(
        node: SNode,
        deep: Boolean,
        currentProject: MPSProject? = null,
        cache: ProjectMembershipCache? = null,
        projection: NodeProjection = NodeProjection.FULL,
        unloadedConcepts: MutableSet<SAbstractConcept>? = null
    ): JsonObject {
        val repository = node.model?.repository
        val c = cache ?: ProjectMembershipCache(currentProject)
        val names = projection.names
        val obj = JsonObject()
        val storedName = node.name
        val fallbackPresentation = if (storedName == null) node.presentation else null
        obj.addProperty("name", storedName ?: fallbackPresentation)
        if (!names && storedName == null && fallbackPresentation != null &&
            SNodeUtil.property_INamedConcept_name in node.concept.properties
        ) {
            obj.addProperty("presentation", fallbackPresentation)
        }
        obj.addProperty("concept", node.concept.name)
        if (!names) {
            val declarationNode = node.concept.sourceNode?.resolve(repository)
            addDocAndDeprecated(obj, getDoc(declarationNode), getDeprecationInfo(declarationNode))
            obj.addProperty("conceptReference", PersistenceFacade.getInstance().asString(node.concept))
        }
        if (!node.concept.isValid) {
            obj.addProperty("conceptLoaded", false)
            unloadedConcepts?.add(node.concept)
        }
        obj.addProperty("reference", PersistenceFacade.getInstance().asString(node.reference))
        addContainingProjectIfForeign(obj, currentProject, node, cache = c)
        if (!names) {
            repository?.let { addContainingProjectIfForeign(obj, currentProject, node.concept, it, "concept", c) }
        }
        if (names && !deep) {
            // `names` answers "what is here and how do I address it". Without `deep` the caller
            // did not ask for the tree at all, so the per-role child summaries are dropped too —
            // that is what makes a roots listing cheap. mps_mcp_print_node reads the children.
            return obj
        }
        if (!names) {
            addNodeFeatures(obj, node, repository, currentProject, c)
        }
        addNodeChildren(obj, node, deep, repository, currentProject, c, projection, unloadedConcepts)
        return obj
    }

    /** The `properties` and `references` arrays of a full node record. */
    private fun addNodeFeatures(
        obj: JsonObject,
        node: SNode,
        repository: SRepository?,
        currentProject: MPSProject?,
        c: ProjectMembershipCache
    ) {
        val properties = JsonArray()
        for (prop in node.concept.properties) {
            // Print the display value (enum → declared literal name). SEnumerationAdapter.toString
            // of a non-default member is the persistence encoding `<id>/<name>` (e.g. `WtZI0zlAtJ/ML`);
            // leaking that broke comparisons against declared identifiers (study defect D37).
            //
            // An enum property left at its enumeration's default literal stores nothing, so it used
            // to vanish from the printout (or print as ""), and readers counted it as missing data
            // (study defects D5/D12). Emit the default literal's name with `isDefault:true` instead:
            // the value is what the editor shows, and it round-trips through the blueprint-insert
            // tools, which resolve an enum property value by literal name.
            //
            // "Holds the default" is decided by `hasProperty` — whether the node stores anything for
            // the property — and not by the rendered string alone: getPropertyValue on an unset enum
            // answers with the enumeration's own default literal, and a stored value whose data type
            // cannot render it (stale / unresolved) must stay unflagged.
            val stored = SNodeAccessUtil.hasProperty(node, prop)
            val displayValue = propertyDisplayValue(node, prop)
            val defaultLiteral = if (!stored) defaultEnumLiteralName(prop) else null
            val isDefaultBoolean = !stored && prop.type == SPrimitiveTypes.BOOLEAN && (displayValue == null || displayValue == "false")
            val value = when {
                defaultLiteral != null -> defaultLiteral
                isDefaultBoolean -> "false"
                else -> displayValue
            }
            if (value.isNullOrEmpty()) continue
            val propDeclarationNode = prop.sourceNode?.resolve(repository)
            val deprecationInfo = getDeprecationInfo(propDeclarationNode)
            if (isDefaultBoolean && deprecationInfo.startsWith("true")) continue
            val propObj = JsonObject()
            propObj.addProperty("name", prop.name)
            propObj.addProperty("type", getPropertyType(prop))
            addDocAndDeprecated(propObj, getDoc(propDeclarationNode), deprecationInfo)
            propObj.addProperty("value", value)
            if (defaultLiteral != null || isDefaultBoolean) propObj.addProperty("isDefault", true)
            properties.add(propObj)
        }
        // Stored values the concept does not declare (D89). Read raw: there may be no descriptor
        // whose getter could run, and an enum keeps its persisted `<id>/<name>` form, because its
        // literal names are unknown without the language. No `isDefault` either, for the same reason.
        val declaredProperties = node.concept.properties.toSet()
        for (prop in node.properties) {
            if (prop in declaredProperties) continue
            val value = node.getProperty(prop)
            if (value.isNullOrEmpty()) continue
            val propObj = JsonObject()
            propObj.addProperty("name", prop.name)
            if (prop.isValid) {
                val propDeclarationNode = prop.sourceNode?.resolve(repository)
                propObj.addProperty("type", getPropertyType(prop))
                addDocAndDeprecated(propObj, getDoc(propDeclarationNode), getDeprecationInfo(propDeclarationNode))
            }
            propObj.addProperty("value", value)
            propObj.addProperty("declared", false)
            properties.add(propObj)
        }
        obj.add("properties", properties)

        val declaredReferenceLinks = node.concept.referenceLinks.toSet()
        val references = JsonArray()
        for (ref in node.references) {
            val link = ref.link
            val refObj = if (link.isValid) {
                referenceLinkJsonObject(link, repository, includeDeprecated = true, currentProject = currentProject, cache = c)
            } else {
                JsonObject().apply { addProperty("role", link.name) }
            }
            if (link !in declaredReferenceLinks) refObj.addProperty("declared", false)
            // Silently: a broken reference is reported here as `target: null`, not in idea.log.
            val targetNode = SNodeOperations.getTargetNodeSilently(ref)
            if (targetNode != null) {
                refObj.addProperty("target", targetNode.name ?: targetNode.presentation)
                refObj.addProperty("targetReference", PersistenceFacade.getInstance().asString(targetNode.reference))
                addContainingProjectIfForeign(refObj, currentProject, targetNode, "target", c)
            }
            else {
                refObj.add("target", JsonNull.INSTANCE)
                refObj.addProperty("targetReference", PersistenceFacade.getInstance().asString(ref.targetNodeReference))
            }
            references.add(refObj)
        }
        obj.add("references", references)
    }

    /**
     * The `children` array of a node record: one entry per containment role, holding either the
     * inlined child records ([deep]) or the `{name, reference}` summaries. A [projection] that has
     * run out of depth falls back to the summaries and marks the role `childrenTruncated`, so the
     * caller can see the tree continues and drill in with `mps_mcp_print_node`.
     */
    private fun addNodeChildren(
        obj: JsonObject,
        node: SNode,
        deep: Boolean,
        repository: SRepository?,
        currentProject: MPSProject?,
        c: ProjectMembershipCache,
        projection: NodeProjection,
        unloadedConcepts: MutableSet<SAbstractConcept>?
    ) {
        val truncated = deep && projection.atDepthLimit()
        val inline = deep && !truncated
        val children = JsonArray()
        val childrenByRole = node.children.groupBy { it.containmentLink }
        val declaredLinks = node.concept.containmentLinks.toList()
        // Declared roles first, then the roles the node stores children in but its concept does not
        // declare (D89), in stored order.
        val undeclaredLinks = childrenByRole.keys.filterNotNull().filter { it !in declaredLinks }
        for (link in declaredLinks + undeclaredLinks) {
            val childrenInRole = childrenByRole[link] ?: emptyList()
            if (childrenInRole.isEmpty() && link.isOptional) continue

            // A `names` projection keeps only the role's name: the link's target type, cardinality
            // and doc repeat for every role of every node and dominated the payload (study defect D131).
            val childRole = if (link.isValid && !projection.names) {
                containmentLinkInfoJsonObject(link, repository, includeDeprecated = true, currentProject = currentProject, cache = c)
            } else {
                JsonObject().apply { addProperty("role", link.name) }
            }
            if (link in undeclaredLinks) childRole.addProperty("declared", false)
            if (inline) {
                val nodes = JsonArray()
                for (child in childrenInRole) {
                    nodes.add(nodeHierarchyJsonObject(child, deep, currentProject, c, projection.descend(), unloadedConcepts))
                }
                childRole.add("nodes", nodes)
            }
            else {
                if (truncated) childRole.addProperty("childrenTruncated", true)
                val childSummaries = JsonArray()
                for (child in childrenInRole) {
                    val childObj = JsonObject()
                    childObj.addProperty("name", child.name ?: child.presentation)
                    childObj.addProperty("reference", PersistenceFacade.getInstance().asString(child.reference))
                    addContainingProjectIfForeign(childObj, currentProject, child, cache = c)
                    childSummaries.add(childObj)
                }
                childRole.add("children", childSummaries)
            }
            children.add(childRole)
        }
        obj.add("children", children)
    }

    private fun getPropertyType(prop: SProperty): String {
        val type = prop.type
        return when (type) {
            is SEnumeration -> "enum:${type.name}"
            is SNamedElement -> type.name
            else -> type.toString()
        }
    }

    /**
     * Name of the default literal of [prop]'s enumeration, or null when [prop] is not enum-typed or
     * its enumeration declares no default member. MPS stores nothing for a property that holds the
     * default, which is why printouts have to reconstruct it from the declaration.
     */
    protected fun defaultEnumLiteralName(prop: SProperty): String? {
        val type = prop.type as? SEnumeration ?: return null
        val default = type.default ?: return null
        return default.name ?: default.presentation
    }

    private data class PropertyState(
        val value: String?,
        val isEmptyEnum: Boolean,
        val isInvalid: Boolean,
    )

    /**
     * The display value of [prop] on [node] — the same string `print_node` shows — with an enum-typed
     * property resolved to its literal *name* (not the stored literal id). Returns `null` when the
     * property has no value. Shared so callers (e.g. the editor caret's feature value) report property
     * values consistently with the node-hierarchy printout.
     */
    protected fun propertyDisplayValue(node: SNode, prop: SProperty): String? {
        val rawValue = SNodeAccessUtil.getPropertyValue(node, prop)
        return when {
            // SPrimitiveTypes.BOOLEAN.toString(false) returns null; preserve "true"/"false" for display and JSON round-trip (D70).
            prop.type == SPrimitiveTypes.BOOLEAN && rawValue is Boolean -> rawValue.toString()
            prop.type !is SEnumeration -> rawValue?.let { prop.type.toString(it) }
            // A stored value that is no literal of an enumeration without a raw member type: the invalid
            // literal's name is only the raw value's string form, so report no display value and let
            // callers show it as raw (AGENTIC VIEW `!raw`).
            rawValue is SEnumerationLiteral ->
                if (rawValue.ordinal < 0 && (prop.type as? SEnumerationAdapter)?.rawMemberType == null) null
                else rawValue.getName() ?: rawValue.presentation
            else -> null
        }
    }

    private fun getPropertyState(node: SNode, prop: SProperty): PropertyState {
        val rawValue = SNodeAccessUtil.getPropertyValue(node, prop)
        val enumType = prop.type as? SEnumeration
        val value = propertyDisplayValue(node, prop)
        val hasValue = !value.isNullOrEmpty()
        val stored = SNodeAccessUtil.hasProperty(node, prop)
        val isEmptyEnum = enumType != null && rawValue !is SEnumerationLiteral && (stored || enumType.default != null)
        val isInvalid = hasValue && !prop.isValid(value)
        return PropertyState(value, isEmptyEnum, isInvalid)
    }

    /**
     * Classifies a concept feature into `"property"` / `"reference"` / `"child"`, or `""` for anything
     * else. Shared so every feature-kind dispatch (e.g. the editor caret's feature) uses one mapping.
     */
    protected fun featureKind(feature: SConceptFeature): String = when (feature) {
        is SProperty -> "property"
        is SReferenceLink -> "reference"
        is SContainmentLink -> "child"
        else -> ""
    }

    protected fun addDocAndDeprecated(obj: JsonObject, doc: String, deprecated: String) {
        obj.addProperty("doc", doc)
        obj.addProperty("deprecated", deprecated)
    }

    private fun problemJsonObject(severity: MessageStatus, message: String): JsonObject {
        val obj = JsonObject()
        obj.addProperty("severity", problemSeverity(severity))
        obj.addProperty("message", message)
        return obj
    }

    /**
     * Enriched variant of [problemJsonObject] that appends a `quickFixes` array when [item] carries
     * attached quick-fixes and [repo] is available (the model branch and synthetic MCP problems keep
     * the plain form). The key is omitted when empty, to keep reports compact. Each entry mirrors a
     * listing from `mps_mcp_list_node_intentions` — `id` (quick-fix runtime-class FQN, always present),
     * `description`, `autoApplicable` — and is applied via `mps_mcp_apply_intention`.
     *
     * A typesystem, constraints or scope problem also gets `rules`: one [ruleJsonObject] per rule id of
     * the item that resolves, in the item's order — the reporting rule first, then for a typesystem
     * inequality the rules it was nested in. Omitted when empty, like `quickFixes`.
     */
    private fun problemJsonObject(item: NodeReportItem, repo: SRepository?): JsonObject {
        val obj = problemJsonObject(item.severity, item.message)
        if (repo != null) {
            val fixes = quickFixesJsonArray(item, repo)
            if (fixes.size() > 0) {
                obj.add("quickFixes", fixes)
            }
            if (item is RuleIdFlavouredItem) {
                val rules = JsonArray()
                for (statement in item.ruleId.orEmpty().mapNotNull { it.sourceNode }.distinct()) {
                    val node = statement.resolve(repo) ?: continue
                    rules.add(ruleJsonObject(statement, node.containingRoot))
                }
                if (rules.size() > 0) {
                    obj.add("rules", rules)
                }
            }
        }
        return obj
    }

    /**
     * `{rule, ruleReference, statement}` for [statement], a node inside a typesystem, constraints or behavior
     * root (the reporting statement, not the rule root): `rule` and `ruleReference` are [root]'s name — or
     * presentation, since constraints and behavior roots store none — and reference, `null` when [root] is
     * `null`.
     */
    protected fun ruleJsonObject(statement: SNodeReference, root: SNode?): JsonObject {
        val result = JsonObject()
        result.addProperty("rule", root?.let { it.name ?: it.presentation })
        result.addProperty("ruleReference", root?.let { PersistenceFacade.getInstance().asString(it.reference) })
        result.addProperty("statement", PersistenceFacade.getInstance().asString(statement))
        return result
    }

    /**
     * [ruleJsonObject] for [statement], whose root is resolved in [repository]; when the rule's ids did not parse
     * into a [statement], `{rule: null, ruleReference: null, statement: unparsed}` keeps them as given.
     */
    protected fun ruleJsonObject(statement: SNodeReference?, unparsed: String, repository: SRepository): JsonObject =
        statement?.let { ruleJsonObject(it, it.resolve(repository)?.containingRoot) } ?: JsonObject().apply {
            addProperty("rule", null as String?)
            addProperty("ruleReference", null as String?)
            addProperty("statement", unparsed)
        }

    private fun quickFixesJsonArray(item: NodeReportItem, repo: SRepository): JsonArray {
        val arr = JsonArray()
        for (qf in quickFixInfos(item, repo)) {
            val o = JsonObject()
            o.addProperty("id", qf.id)
            o.addProperty("description", qf.description)
            o.addProperty("autoApplicable", qf.autoApplicable)
            arr.add(o)
        }
        return arr
    }

    private fun errorProblemJsonObject(message: String): JsonObject {
        val obj = JsonObject()
        obj.addProperty("severity", "error")
        obj.addProperty("message", message)
        return obj
    }

    private fun nodeProblemsJsonArray(problems: Iterable<NodeReportItem>, repo: SRepository?): JsonArray {
        val result = JsonArray()
        for (problem in problems) {
            result.add(problemJsonObject(problem, repo))
        }
        return result
    }

    private fun referenceLinkJsonObject(
        link: SReferenceLink,
        repository: SRepository?,
        includeDeprecated: Boolean,
        currentProject: MPSProject? = null,
        cache: ProjectMembershipCache? = null
    ): JsonObject {
        val obj = JsonObject()
        obj.addProperty("role", link.name)
        obj.addProperty("type", link.targetConcept.name)
        obj.addProperty("typeReference", PersistenceFacade.getInstance().asString(link.targetConcept))
        obj.addProperty("cardinality", getCardinality(link))
        val declarationNode = link.sourceNode?.resolve(repository)
        obj.addProperty("doc", getDoc(declarationNode))
        if (repository != null) {
            addContainingProjectIfForeign(obj, currentProject, link.targetConcept, repository, "type", cache)
        }
        if (includeDeprecated) {
            obj.addProperty("deprecated", getDeprecationInfo(declarationNode))
        }
        return obj
    }

    protected fun problemSeverity(severity: MessageStatus): String {
        return when (severity) {
            MessageStatus.ERROR -> "error"
            MessageStatus.WARNING -> "warning"
            else -> "info"
        }
    }

    protected fun nodeWithProblemsToJson(
        node: SNode,
        problems: Map<SNode, List<NodeReportItem>>,
        deep: Boolean = true,
        currentProject: MPSProject? = null,
        cache: ProjectMembershipCache? = null
    ): String {
        return nodeWithProblemsJsonObject(node, problems, deep, currentProject, cache).toString()
    }

    protected fun nodeWithProblemsJsonObject(
        node: SNode,
        problems: Map<SNode, List<NodeReportItem>>,
        deep: Boolean = true,
        currentProject: MPSProject? = null,
        cache: ProjectMembershipCache? = null
    ): JsonObject {
        val nodeProblems = problems[node] ?: emptyList()
        val problemsByTarget = nodeProblems.groupBy { it.messageTarget }
        val repository = node.model?.repository
        val c = cache ?: ProjectMembershipCache(currentProject)

        val obj = JsonObject()
        obj.addProperty("name", node.name ?: node.presentation)
        obj.addProperty("reference", PersistenceFacade.getInstance().asString(node.reference))
        obj.addProperty("concept", node.concept.name)
        obj.addProperty("doc", getDoc(node.concept.sourceNode?.resolve(repository)))
        obj.addProperty("conceptReference", PersistenceFacade.getInstance().asString(node.concept))
        addContainingProjectIfForeign(obj, currentProject, node, cache = c)
        repository?.let { addContainingProjectIfForeign(obj, currentProject, node.concept, it, "concept", c) }
        // A concept that is not loaded declares nothing: its stored references and child roles are listed
        // without `declared`, since they may well be declared once the language is built.
        val conceptLoaded = node.concept.isValid
        if (!conceptLoaded) obj.addProperty("conceptLoaded", false)

        // Stored values of properties the concept does not declare (deleted from the structure), listed
        // below with declared:false. Not for a node whose concept is not loaded: it declares nothing.
        val declaredPropertyNames = node.concept.properties.mapTo(HashSet()) { it.name }
        val undeclaredStored = if (!conceptLoaded) emptyList() else node.properties.filter {
            it.name !in declaredPropertyNames && !node.getProperty(it).isNullOrEmpty()
        }
        val listedPropertyNames = declaredPropertyNames + undeclaredStored.map { it.name }
        // References and child roles the node stores but its concept does not declare, listed after the
        // declared ones with declared:false (print_node marks them the same way, D89); their children
        // are visited too, so a tree report does not drop a subtree in a deleted role (D294).
        val declaredReferenceLinks = node.concept.referenceLinks.toList()
        val undeclaredReferences = node.references.filter { it.link !in declaredReferenceLinks }
        val childrenByRole = node.children.groupBy { it.containmentLink }
        val declaredContainmentLinks = node.concept.containmentLinks.toList()
        val undeclaredContainmentLinks = childrenByRole.keys.filterNotNull().filter { it !in declaredContainmentLinks }
        val listedLinkTargets = (declaredReferenceLinks + undeclaredReferences.map { it.link } +
            declaredContainmentLinks + undeclaredContainmentLinks).map { ReferenceMessageTarget(it) }
        // A problem on a feature no entry below shows goes to the node level, so a counted error always
        // has its message (D275).
        val nodeLevelProblems = problemsByTarget
            .filter { (target, _) ->
                when (target) {
                    is PropertyMessageTarget -> target.role !in listedPropertyNames
                    is ReferenceMessageTarget -> listedLinkTargets.none { target.sameAs(it) }
                    else -> true
                }
            }
            .values
            .flatten()
        obj.add("problems", nodeProblemsJsonArray(nodeLevelProblems, repository))

        val properties = JsonArray()
        for (prop in node.concept.properties) {
            val propertyState = getPropertyState(node, prop)
            val value = propertyState.value
            val propProblems = problemsByTarget.filter { (it.key as? PropertyMessageTarget)?.role == prop.name }.values.flatten()

            if (value.isNullOrEmpty() && propProblems.isEmpty() && !propertyState.isEmptyEnum) continue

            val propObj = JsonObject()
            propObj.addProperty("name", prop.name)
            propObj.addProperty("type", getPropertyType(prop))
            propObj.addProperty("doc", getDoc(prop.sourceNode?.resolve(repository)))
            propObj.addProperty("value", value ?: "")
            val problemArray = nodeProblemsJsonArray(propProblems, repository)
            if (propertyState.isEmptyEnum) {
                problemArray.add(errorProblemJsonObject("Empty enumeration property"))
            }
            if (propertyState.isInvalid && propProblems.none { it.message.contains("invalid", ignoreCase = true) }) {
                problemArray.add(errorProblemJsonObject("Property value is invalid"))
            }
            propObj.add("problems", problemArray)
            properties.add(propObj)
        }
        // The structure checker reports an undeclared stored property on a PropertyMessageTarget of
        // its name, which the loop above never reaches, so the error was counted with no message (D275).
        for (prop in undeclaredStored) {
            val propProblems = problemsByTarget.filter { (it.key as? PropertyMessageTarget)?.role == prop.name }.values.flatten()
            val propObj = JsonObject()
            propObj.addProperty("name", prop.name)
            propObj.addProperty("declared", false)
            propObj.addProperty("value", node.getProperty(prop) ?: "")
            propObj.add("problems", nodeProblemsJsonArray(propProblems, repository))
            properties.add(propObj)
        }
        obj.add("properties", properties)

        val references = JsonArray()
        val referencesByRole = node.references.associateBy { it.link }
        for (link in node.concept.referenceLinks) {
            val ref = referencesByRole[link]
            // ReferenceMessageTarget wraps an SAbstractLink, so use sameAs to compare by the underlying
            // link rather than by name — a containment link and a reference link can share a name.
            val refTarget = ReferenceMessageTarget(link)
            val refProblems = problemsByTarget.filter { it.key.sameAs(refTarget) }.values.flatten()
            if (ref == null && link.isOptional && refProblems.isEmpty()) continue

            val refObj = referenceLinkJsonObject(link, repository, includeDeprecated = false, currentProject = currentProject, cache = c)
            if (ref != null) {
                val targetNode = ref.targetNode
                if (targetNode != null) {
                    refObj.addProperty("target", targetNode.name ?: targetNode.presentation)
                    refObj.addProperty("targetReference", PersistenceFacade.getInstance().asString(targetNode.reference))
                    addContainingProjectIfForeign(refObj, currentProject, targetNode, "target", c)
                }
                else {
                    refObj.add("target", JsonNull.INSTANCE)
                    refObj.addProperty("targetReference", PersistenceFacade.getInstance().asString(ref.targetNodeReference))
                }
            }
            else {
                refObj.add("target", JsonNull.INSTANCE)
                refObj.add("targetReference", JsonNull.INSTANCE)
            }
            refObj.add("problems", nodeProblemsJsonArray(refProblems, repository))
            references.add(refObj)
        }
        for (ref in undeclaredReferences) {
            val link = ref.link
            val refObj = if (link.isValid) {
                referenceLinkJsonObject(link, repository, includeDeprecated = false, currentProject = currentProject, cache = c)
            } else {
                JsonObject().apply { addProperty("role", link.name) }
            }
            if (conceptLoaded) refObj.addProperty("declared", false)
            val targetNode = SNodeOperations.getTargetNodeSilently(ref)
            if (targetNode != null) {
                refObj.addProperty("target", targetNode.name ?: targetNode.presentation)
                refObj.addProperty("targetReference", PersistenceFacade.getInstance().asString(targetNode.reference))
                addContainingProjectIfForeign(refObj, currentProject, targetNode, "target", c)
            }
            else {
                refObj.add("target", JsonNull.INSTANCE)
                refObj.addProperty("targetReference", PersistenceFacade.getInstance().asString(ref.targetNodeReference))
            }
            val refTarget = ReferenceMessageTarget(link)
            refObj.add("problems", nodeProblemsJsonArray(problemsByTarget.filter { it.key.sameAs(refTarget) }.values.flatten(), repository))
            references.add(refObj)
        }
        obj.add("references", references)

        val children = JsonArray()
        for (link in declaredContainmentLinks + undeclaredContainmentLinks) {
            val childrenInRole = childrenByRole[link] ?: emptyList()
            // ReferenceMessageTarget wraps an SAbstractLink, so use sameAs to compare by the underlying
            // link rather than by name — a containment link and a reference link can share a name.
            val roleTarget = ReferenceMessageTarget(link)
            val roleProblems = problemsByTarget.filter { it.key.sameAs(roleTarget) }.values.flatten()
            if (childrenInRole.isEmpty() && link.isOptional && roleProblems.isEmpty()) continue

            val roleObj = if (link.isValid) {
                containmentLinkInfoJsonObject(link, repository, includeDeprecated = false, currentProject = currentProject, cache = c)
            } else {
                JsonObject().apply { addProperty("role", link.name) }
            }
            if (conceptLoaded && link in undeclaredContainmentLinks) roleObj.addProperty("declared", false)
            roleObj.add("problems", nodeProblemsJsonArray(roleProblems, repository))
            if (deep) {
                val nodes = JsonArray()
                for (child in childrenInRole) {
                    nodes.add(nodeWithProblemsJsonObject(child, problems, true, currentProject, c))
                }
                roleObj.add("nodes", nodes)
            }
            children.add(roleObj)
        }
        obj.add("children", children)
        return obj
    }

    /**
     * True for the severities that make a check unclean (`ERROR`, `WARNING`). `info` items
     * ([MessageStatus.OK]) are advice: they are summarized by [infoSummary] instead (D118).
     */
    protected fun isProblemSeverity(severity: MessageStatus): Boolean =
        severity == MessageStatus.ERROR || severity == MessageStatus.WARNING

    /**
     * Returns true if [node] itself has either a checker-reported error or warning or a "soft" problem
     * detected directly here (empty enum / property value rejected by [SProperty.isValid]).
     * `info` items are not problems; they are summarized by [infoSummary] (D118).
     * Does NOT recurse into children — use [hasAnyProblems] for the subtree check.
     *
     * Shared between the list formatter and the green/red fast-path in mps_mcp_check_root_node_problems
     * so the two cannot drift: if the fast-path says "no problems found" the list formatter must
     * agree it has nothing to print.
     */
    protected fun hasLocalProblems(node: SNode, problems: Map<SNode, List<NodeReportItem>>): Boolean {
        if (problems[node]?.any { isProblemSeverity(it.severity) } == true) return true

        for (prop in node.concept.properties) {
            val propertyState = getPropertyState(node, prop)
            if (propertyState.isEmptyEnum || propertyState.isInvalid) return true
        }
        return false
    }

    /**
     * Returns true if [node] or any descendant has a problem according to [hasLocalProblems].
     */
    protected fun hasAnyProblems(node: SNode, problems: Map<SNode, List<NodeReportItem>>): Boolean {
        if (hasLocalProblems(node, problems)) return true
        for (child in node.children) {
            if (hasAnyProblems(child, problems)) return true
        }
        return false
    }

    /** Error/warning tallies of one subtree, as reported by [problemCounts]. */
    protected data class ProblemCounts(val errors: Int, val warnings: Int)

    /**
     * Concept short name and name (stored name, else presentation, cut at [MAX_PROBLEM_NODE_NAME_CHARS];
     * null when blank) of a node a [ProblemTally] lists (D126).
     */
    protected class ProblemNodeLabel(val concept: String, val name: String?)

    /**
     * One distinct `(severity, message)` group in a [ProblemSummary], in first-occurrence order.
     * [count] counts report items; [nodes] holds the distinct reporting nodes in first-occurrence
     * order, so it can be shorter than [count] (a node reporting the text twice, or model-level
     * items without a node). [node] is the first of them (D119). [quickFixIds] is filled only by
     * [infoSummary]: the quick-fix ids found on [node] (D118). [labels] holds a [ProblemNodeLabel]
     * for each node of [nodes] that was at hand when it was tallied (D126); a node without one is
     * rendered by reference only.
     */
    protected class ProblemTally(
        val severity: MessageStatus,
        val message: String,
        var count: Int,
        val nodes: LinkedHashSet<SNodeReference>,
        var hasQuickFix: Boolean,
        val quickFixIds: LinkedHashSet<String> = LinkedHashSet(),
        val labels: HashMap<SNodeReference, ProblemNodeLabel> = HashMap(),
    ) {
        constructor(severity: MessageStatus, message: String, count: Int, node: SNodeReference?, hasQuickFix: Boolean) :
            this(severity, message, count, LinkedHashSet<SNodeReference>().also { if (node != null) it.add(node) }, hasQuickFix)

        val node: SNodeReference?
            get() = nodes.firstOrNull()
    }

    /** The [ProblemNodeLabel] of [node]; a presentation that throws yields no name, never a failed check (D126). */
    protected fun problemNodeLabel(node: SNode): ProblemNodeLabel {
        val name = node.name ?: try {
            node.presentation
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            null
        }
        return ProblemNodeLabel(node.concept.name, name?.takeIf { it.isNotBlank() }?.let { truncateProblemMessage(it, MAX_PROBLEM_NODE_NAME_CHARS) })
    }

    /** Error/warning counts plus distinct-message [tallies] (in first-occurrence order) for [problemSummary]. */
    protected class ProblemSummary(
        val errors: Int,
        val warnings: Int,
        val tallies: LinkedHashMap<Pair<MessageStatus, String>, ProblemTally>,
    )

    /**
     * Counts and tallies the problems [nodeWithProblemsListJsonArray] would print for [node]'s subtree,
     * split by severity: the checker-reported `ERROR`/`WARNING` items plus the two "soft" problems the
     * formatter synthesizes (empty enumeration property / invalid property value). Counting and listing
     * in one visitor keeps the per-root counts and `messages` of a model-scope check consistent with
     * the report the same call would produce for that root. `info` items are ignored. The invalid-value
     * soft error is suppressed only when a problem on that property mentions `"invalid"`, matching
     * [nodeWithProblemsJsonObject] (D83 / F5). With [collectMessages] false only the counts are computed
     * and [ProblemSummary.tallies] stays empty.
     */
    protected fun problemSummary(
        node: SNode,
        problems: Map<SNode, List<NodeReportItem>>,
        collectMessages: Boolean = true,
    ): ProblemSummary {
        var errors = 0
        var warnings = 0
        val tallies = LinkedHashMap<Pair<MessageStatus, String>, ProblemTally>()

        fun record(severity: MessageStatus, message: String, n: SNode, hasQuickFix: Boolean) {
            val nodeRef = n.reference
            when (severity) {
                MessageStatus.ERROR -> errors++
                MessageStatus.WARNING -> warnings++
                else -> return
            }
            if (!collectMessages) return
            val key = severity to message
            val existing = tallies[key]
            if (existing != null) {
                existing.count++
                existing.nodes.add(nodeRef)
                existing.labels.getOrPut(nodeRef) { problemNodeLabel(n) }
                if (hasQuickFix) existing.hasQuickFix = true
            } else {
                val created = ProblemTally(severity, message, 1, nodeRef, hasQuickFix)
                created.labels[nodeRef] = problemNodeLabel(n)
                tallies[key] = created
            }
        }

        fun visit(n: SNode) {
            val nodeProblems = problems[n] ?: emptyList()
            for (item in nodeProblems) {
                if (isProblemSeverity(item.severity)) {
                    val hasFix = QuickFixReportItem.FLAVOUR_QUICKFIX.getCollection(item).isNotEmpty()
                    record(item.severity, item.message, n, hasFix)
                }
            }
            for (prop in n.concept.properties) {
                val propertyState = getPropertyState(n, prop)
                if (propertyState.isEmptyEnum) {
                    record(MessageStatus.ERROR, "Empty enumeration property: '${prop.name}'", n, false)
                }
                val propProblems = nodeProblems.filter { (it.messageTarget as? PropertyMessageTarget)?.role == prop.name }
                if (propertyState.isInvalid && propProblems.none { it.message.contains("invalid", ignoreCase = true) }) {
                    record(MessageStatus.ERROR, "Property value is invalid: '${prop.name}'", n, false)
                }
            }
            for (child in n.children) visit(child)
        }

        visit(node)
        return ProblemSummary(errors, warnings, tallies)
    }

    /** Counts-only thin wrapper over [problemSummary], kept for tests. */
    protected fun problemCounts(node: SNode, problems: Map<SNode, List<NodeReportItem>>): ProblemCounts {
        val summary = problemSummary(node, problems, collectMessages = false)
        return ProblemCounts(summary.errors, summary.warnings)
    }

    /**
     * Counts and tallies `ERROR`/`WARNING` model-level problems for a module `perRoot` row (D83 §2).
     * For a [NodeReportItem], `node` is its node; otherwise `node` is null. `hasQuickFix` is always
     * false because [modelWithProblemsJsonObject] never lists quick fixes on model-level items (§1).
     * With [repository], a node item's node is resolved for its [ProblemNodeLabel] (D126).
     */
    protected fun modelProblemSummary(modelProblems: List<ModelReportItem>, repository: SRepository? = null): ProblemSummary {
        var errors = 0
        var warnings = 0
        val tallies = LinkedHashMap<Pair<MessageStatus, String>, ProblemTally>()
        for (problem in modelProblems) {
            when (problem.severity) {
                MessageStatus.ERROR -> errors++
                MessageStatus.WARNING -> warnings++
                else -> continue
            }
            val key = problem.severity to problem.message
            val ref = (problem as? NodeReportItem)?.node
            val tally = tallies[key]?.also {
                it.count++
                ref?.let { r -> it.nodes.add(r) }
            } ?: ProblemTally(problem.severity, problem.message, 1, ref, false).also { tallies[key] = it }
            if (ref != null && repository != null && ref !in tally.labels) {
                val resolved = try {
                    ref.resolve(repository)
                } catch (e: Exception) {
                    rethrowIfCancellation(e)
                    null
                }
                if (resolved != null) tally.labels[ref] = problemNodeLabel(resolved)
            }
        }
        return ProblemSummary(errors, warnings, tallies)
    }

    protected fun mergeTallies(
        into: LinkedHashMap<Pair<MessageStatus, String>, ProblemTally>,
        from: Iterable<ProblemTally>,
    ) {
        for (t in from) {
            val key = t.severity to t.message
            val existing = into[key]
            if (existing != null) {
                existing.count += t.count
                existing.nodes.addAll(t.nodes)
                t.labels.forEach { (ref, label) -> existing.labels.putIfAbsent(ref, label) }
                if (t.hasQuickFix) existing.hasQuickFix = true
                // An existing key keeps its own quickFixIds: they are its first node's (D118).
            } else {
                into[key] = ProblemTally(
                    severity = t.severity,
                    message = t.message,
                    count = t.count,
                    nodes = LinkedHashSet(t.nodes),
                    hasQuickFix = t.hasQuickFix,
                    quickFixIds = LinkedHashSet(t.quickFixIds),
                    labels = HashMap(t.labels),
                )
            }
        }
    }

    /**
     * Tallies the `info` items ([MessageStatus.OK]) of [node]'s subtree, grouped by text in subtree
     * order, as [problemSummary] does for errors and warnings — kept separate so the D83 counts and
     * `messages` cannot pick up info. A group's [ProblemTally.quickFixIds] are the fix ids on its first
     * node, so `mps_mcp_apply_intention(node, id)` cannot miss; [ProblemTally.hasQuickFix] stays false
     * (D118).
     */
    protected fun infoSummary(
        node: SNode,
        problems: Map<SNode, List<NodeReportItem>>,
    ): LinkedHashMap<Pair<MessageStatus, String>, ProblemTally> {
        val tallies = LinkedHashMap<Pair<MessageStatus, String>, ProblemTally>()
        fun visit(n: SNode) {
            val nodeRef = n.reference
            problems[n]?.forEach { item ->
                if (item.severity != MessageStatus.OK) return@forEach
                val key = item.severity to item.message
                val tally = tallies[key]?.also {
                    it.count++
                    it.nodes.add(nodeRef)
                } ?: ProblemTally(item.severity, item.message, 1, nodeRef, false).also { tallies[key] = it }
                if (tally.node == nodeRef) {
                    // infoMessages write only `node` (D126): label just that one.
                    tally.labels.getOrPut(nodeRef) { problemNodeLabel(n) }
                    QuickFixReportItem.FLAVOUR_QUICKFIX.getCollection(item).mapTo(tally.quickFixIds) { quickFixId(it) }
                }
            }
            for (child in n.children) visit(child)
        }
        visit(node)
        return tallies
    }

    /**
     * Adds `infoMessages` (at most [MAX_PROBLEM_MESSAGES_PER_ROW] groups, `node` (with `nodeConcept` /
     * `nodeName`) and `moreNodes` only, up to [MAX_INFO_QUICK_FIX_IDS] `quickFixIds` each) and `moreInfoMessages` to [details]. No-op
     * when [tallies] is empty (D118).
     */
    protected fun addInfoMessages(details: MutableMap<String, Any?>, tallies: Collection<ProblemTally>) {
        if (tallies.isEmpty()) return
        details["infoMessages"] = messagesJsonArray(
            tallies,
            perRow = MAX_PROBLEM_MESSAGES_PER_ROW,
            nodesPerMessage = 1,
            quickFixIdsPerMessage = MAX_INFO_QUICK_FIX_IDS,
        )
        if (tallies.size > MAX_PROBLEM_MESSAGES_PER_ROW) {
            details["moreInfoMessages"] = tallies.size - MAX_PROBLEM_MESSAGES_PER_ROW
        }
    }

    protected fun truncateProblemMessage(message: String, maxChars: Int = MAX_PROBLEM_MESSAGE_CHARS): String {
        if (message.length <= maxChars) return message
        var cut = maxChars - 1
        if (cut > 0 && message[cut - 1].isHighSurrogate()) {
            cut--
        }
        return message.substring(0, cut) + "…"
    }

    /**
     * Sorts [tallies] (errors before warnings, higher `count` first, then first occurrence), takes at
     * most [perRow] entries, and truncates each message at a code-point boundary to 300 characters.
     * A tally with more than one distinct node lists up to [nodesPerMessage] of them in `nodes`
     * (omitted at 1, where it would only repeat `node`) and the distinct nodes not listed in
     * `node`/`nodes` in `moreNodes` (D119). With [quickFixIdsPerMessage] > 0, a tally's non-empty
     * [ProblemTally.quickFixIds] are listed (first [quickFixIdsPerMessage]) in `quickFixIds` (D118).
     * Beside `node` it writes `nodeConcept` and `nodeName` (when known); each `nodes` entry is
     * `{reference, concept?, name?}` (D126).
     */
    protected fun messagesJsonArray(
        tallies: Collection<ProblemTally>,
        perRow: Int = MAX_PROBLEM_MESSAGES_PER_ROW,
        nodesPerMessage: Int = MAX_PROBLEM_NODES_PER_MESSAGE,
        quickFixIdsPerMessage: Int = 0,
    ): JsonArray {
        val sorted = tallies.sortedWith(
            compareBy<ProblemTally> { if (it.severity == MessageStatus.ERROR) 0 else 1 }
                .thenByDescending { it.count }
        )
        val arr = JsonArray()
        for (tally in sorted.take(perRow)) {
            arr.add(jsonObject {
                addProperty("severity", problemSeverity(tally.severity))
                addProperty("message", truncateProblemMessage(tally.message))
                addProperty("count", tally.count)
                tally.node?.let { addProperty("node", PersistenceFacade.getInstance().asString(it)) }
                tally.node?.let { tally.labels[it] }?.let { label ->
                    addProperty("nodeConcept", label.concept)
                    if (label.name != null) addProperty("nodeName", label.name)
                }
                if (tally.nodes.size > 1) {
                    if (nodesPerMessage > 1) {
                        add("nodes", JsonArray().also { nodes ->
                            tally.nodes.take(nodesPerMessage).forEach { ref ->
                                nodes.add(jsonObject {
                                    addProperty("reference", PersistenceFacade.getInstance().asString(ref))
                                    tally.labels[ref]?.let { label ->
                                        addProperty("concept", label.concept)
                                        if (label.name != null) addProperty("name", label.name)
                                    }
                                })
                            }
                        })
                    }
                    if (tally.nodes.size > nodesPerMessage) addProperty("moreNodes", tally.nodes.size - nodesPerMessage)
                }
                if (tally.hasQuickFix) addProperty("hasQuickFixes", true)
                if (quickFixIdsPerMessage > 0 && tally.quickFixIds.isNotEmpty()) {
                    add("quickFixIds", JsonArray().also { ids -> tally.quickFixIds.take(quickFixIdsPerMessage).forEach(ids::add) })
                }
            })
        }
        return arr
    }

    /** Attaches `messages` and, when [tallies] exceed [perRow], `moreMessages` to [row]. No-op when [tallies] is empty. */
    protected fun addMessagesToRow(
        row: JsonObject,
        tallies: Collection<ProblemTally>,
        perRow: Int = MAX_PROBLEM_MESSAGES_PER_ROW,
        nodesPerMessage: Int = MAX_PROBLEM_NODES_PER_MESSAGE,
    ) {
        if (tallies.isEmpty()) return
        row.add("messages", messagesJsonArray(tallies, perRow, nodesPerMessage))
        if (tallies.size > perRow) {
            row.addProperty("moreMessages", tallies.size - perRow)
        }
    }

    /**
     * Chosen `perRoot` payload string and the `details.messagesPerRow` / `details.nodesPerMessage`
     * values (both null when every row is clean).
     */
    protected data class PerRootFormChoice(val dataJson: String, val messagesPerRow: Int?, val nodesPerMessage: Int? = null)

    /**
     * Picks the inline `perRoot` form that fits [maxInlineBytes] (D83 §3, D119):
     * 1. Up to [MAX_PROBLEM_MESSAGES_PER_ROW] (5) distinct messages per row, each with up to
     *    [MAX_PROBLEM_NODES_PER_MESSAGE] (5) distinct nodes.
     * 2. 5 messages per row with 1 node each (no `nodes`, only `moreNodes`; `node` keeps `nodeConcept` /
     *    `nodeName`) if form 1 exceeds [maxInlineBytes] and some message has more than one node — nodes are cut before messages.
     * 3. Up to 1 message per row (plus `moreMessages`) with 1 node each.
     * 4. Form 1 again when form 3 also exceeds [maxInlineBytes], so [finalizeResult] writes the full
     *    payload to the temp file.
     *
     * When no row has any messages, `messagesPerRow` and `nodesPerMessage` are `null` (omitted from `details`).
     */
    protected fun choosePerRootForm(
        rows: List<Pair<JsonObject, Collection<ProblemTally>>>,
        maxInlineBytes: Int,
    ): PerRootFormChoice {
        val anyMessages = rows.any { it.second.isNotEmpty() }
        val form1 = renderPerRootRows(rows, MAX_PROBLEM_MESSAGES_PER_ROW, MAX_PROBLEM_NODES_PER_MESSAGE)
        if (!anyMessages) {
            return PerRootFormChoice(form1, null)
        }
        if (form1.length <= maxInlineBytes) {
            return PerRootFormChoice(form1, MAX_PROBLEM_MESSAGES_PER_ROW, MAX_PROBLEM_NODES_PER_MESSAGE)
        }
        // Without a multi-node message the one-node form equals form 1, which did not fit.
        if (rows.any { (_, tallies) -> tallies.any { it.nodes.size > 1 } }) {
            val oneNode = renderPerRootRows(rows, MAX_PROBLEM_MESSAGES_PER_ROW, 1)
            if (oneNode.length <= maxInlineBytes) {
                return PerRootFormChoice(oneNode, MAX_PROBLEM_MESSAGES_PER_ROW, 1)
            }
        }
        val form2 = renderPerRootRows(rows, 1, 1)
        return if (form2.length <= maxInlineBytes) {
            PerRootFormChoice(form2, 1, 1)
        } else {
            PerRootFormChoice(form1, MAX_PROBLEM_MESSAGES_PER_ROW, MAX_PROBLEM_NODES_PER_MESSAGE)
        }
    }

    private fun renderPerRootRows(
        rows: List<Pair<JsonObject, Collection<ProblemTally>>>,
        perRow: Int,
        nodesPerMessage: Int,
    ): String {
        val array = JsonArray()
        for ((base, tallies) in rows) {
            val row = base.deepCopy()
            addMessagesToRow(row, tallies, perRow, nodesPerMessage)
            array.add(row)
        }
        return array.toString()
    }

    protected fun nodeWithProblemsListToJson(
        rootNode: SNode,
        problems: Map<SNode, List<NodeReportItem>>,
        currentProject: MPSProject? = null,
        cache: ProjectMembershipCache? = null
    ): String {
        return nodeWithProblemsListJsonArray(rootNode, problems, currentProject, cache).toString()
    }

    protected fun nodeWithProblemsListJsonArray(
        rootNode: SNode,
        problems: Map<SNode, List<NodeReportItem>>,
        currentProject: MPSProject? = null,
        cache: ProjectMembershipCache? = null
    ): JsonArray {
        val resultList = JsonArray()
        val c = cache ?: ProjectMembershipCache(currentProject)

        fun traverse(node: SNode) {
            if (hasLocalProblems(node, problems)) {
                resultList.add(nodeWithProblemsJsonObject(node, problems, false, currentProject, c))
            }
            for (child in node.children) {
                traverse(child)
            }
        }

        traverse(rootNode)
        return resultList
    }

    /**
     * Runs the standard node checkers (structure, constraints, target-concept, reference-scope,
     * typesystem, non-typesystem) on [root] and returns the problems they report, keyed by node.
     *
     * Shared by `mps_mcp_check_root_node_problems` and the post-insert reporting of
     * `mps_mcp_parse_java_and_insert`, so an insertion surfaces exactly the same problems an explicit
     * check would. The two typesystem checkers are best-effort: a failure in either is logged and
     * swallowed instead of aborting the whole check.
     *
     * A problem that an `ISuppressErrors` node suppresses is dropped, as the MPS editor and model
     * checker do (`SuppressErrorsChecker`'s post-processor): the suppressor is the problem node, an
     * ancestor, or an attribute of either (e.g. a `SuppressErrorsAnnotation`, or the `before` / `result`
     * trees of an `EditorTestCase`, which suppress cardinality errors of an unfinished expected tree).
     * As there, problems on detached nodes and in stub models are kept, and — as lang.test's own
     * `TestsErrorsChecker` does — suppressors that are test annotations (`has error`, …) are ignored, so
     * the errors a `NodesTestCase` asserts stay visible.
     */
    protected fun runRootCheckers(
        mpsProject: MPSProject,
        root: SNode,
        repo: SRepository
    ): MutableMap<SNode, MutableList<NodeReportItem>> {
        val host = mpsProject.platform
        val monitor = EmptyProgressMonitor()
        val problems = mutableMapOf<SNode, MutableList<NodeReportItem>>()
        val suppressors = ErrorReportHelper()
        val collector = Consumer<NodeReportItem> { item ->
            val problemNode = item.node.resolve(repo)
            if (problemNode != null && !isSuppressed(suppressors, problemNode, item)) {
                problems.getOrPut(problemNode) { mutableListOf() }.add(item)
            }
        }

        StructureChecker(host).asRootChecker().check(root, repo, collector, monitor)
        ConstraintsChecker(host).asRootChecker().check(root, repo, collector, monitor)
        TargetConceptChecker2(host).asRootChecker().check(root, repo, collector, monitor)
        RefScopeChecker(host).asRootChecker().check(root, repo, collector, monitor)

        // Optional checkers if available
        val checkers = arrayOf(TypesystemChecker(), NonTypesystemChecker())
        for (checker in checkers) {
            try {
                checker.check(root, repo, collector, monitor)
            } catch (e: Exception) {
                rethrowIfCancellation(e)
                logger.warn("Optional checker ${checker::class.simpleName} failed on ${root.reference}", e)
            }
        }

        // Extra MCP-only checker: validate the encoded feature ids on attribute nodes. None of the
        // six standard checkers above decode `PropertyAttribute.propertyId` / `LinkAttribute.linkId`,
        // so a malformed or non-resolving id is otherwise accepted silently and only fails at
        // generation time as an opaque error (see mcp_usability_report 1.2).
        checkAttributeFeatureIds(root, collector)

        return problems
    }

    /** See [runRootCheckers]: mirrors `SuppressErrorsChecker`'s post-processor minus lang.test's own annotations. */
    private fun isSuppressed(helper: ErrorReportHelper, node: SNode, item: NodeReportItem): Boolean {
        val model = node.model ?: return false
        if (SModelStereotype.isStubModel(model)) return false
        return helper.getActiveSuppressors(node, item).any { !it.concept.isSubConceptOf(ABSTRACT_TEST_NODE_ANNOTATION) }
    }

    /**
     * Validates the encoded feature ids stored on attribute nodes — `PropertyAttribute.propertyId`
     * and `LinkAttribute.linkId` — across [root] and its descendants. These are the ids generators
     * embed in `PropertyMacro` / `ReferenceMacro` (and that the structure language uses for
     * property/link annotations).
     *
     * The MCP write path checks only that a *property name* exists, never that the *value* of
     * `propertyId`/`linkId` decodes to a real feature, and none of the standard root checkers decode
     * it either. So a wrong value — a node ref (`r:...`), a truncated id, or a bare property name —
     * is stored silently; `mps_mcp_check_root_node_problems` reports nothing and it only blows up at
     * generation time as a generic "an error occurred" with no pointer back to the offending macro.
     *
     * This decodes the id exactly as `PropertyAttribute.getProperty` / `LinkAttribute.getLink` do at
     * runtime (`SPropertyId.deserialize` / `SReferenceLinkId.deserialize`, then `MetaAdapterFactory`)
     * and reports a precise structure-level error instead. It deliberately does not check that the
     * feature belongs to the *attributed* node's concept: in a generator template the attributed node
     * may legitimately be reduced to a different concept, so that check would produce false positives.
     */
    private fun checkAttributeFeatureIds(root: SNode, collector: Consumer<NodeReportItem>) {
        fun visit(node: SNode) {
            val concept = node.concept
            when {
                concept.isSubConceptOf(PROPERTY_ATTRIBUTE_CONCEPT) ->
                    validateFeatureId(
                        node, node.getProperty(PROPERTY_ATTRIBUTE_PROPERTY_ID), "propertyId", "property"
                    ) { MetaAdapterFactory.getProperty(SPropertyId.deserialize(it), "") }
                        ?.let { collector.consume(it) }

                concept.isSubConceptOf(LINK_ATTRIBUTE_CONCEPT) ->
                    validateFeatureId(
                        node, node.getProperty(LINK_ATTRIBUTE_LINK_ID), "linkId", "link"
                    ) { MetaAdapterFactory.getReferenceLink(SReferenceLinkId.deserialize(it), "") }
                        ?.let { collector.consume(it) }
            }
            for (child in node.children) {
                visit(child)
            }
        }
        visit(root)
    }

    /**
     * Shared body of the [checkAttributeFeatureIds] property/link branches. [rawId] is the stored
     * `propertyId`/`linkId` string, [propertyName] names the property holding it (for the message),
     * [featureKind] is `"property"` or `"link"`, and [deserialize] decodes the id to its
     * `SConceptFeature` (or throws on a malformed string, exactly as the runtime behavior does).
     * Returns a structure-level error item, or `null` when the id is well-formed and resolves.
     */
    protected fun validateFeatureId(
        node: SNode,
        rawId: String?,
        propertyName: String,
        featureKind: String,
        deserialize: (String) -> SConceptFeature
    ): NodeReportItem? {
        val itemKind = IssueKindReportItem.STRUCTURE.deriveItemKind(ATTRIBUTE_FEATURE_ID_ISSUE)
        if (rawId.isNullOrBlank()) {
            return NodeReportItemBase.error(
                "${node.concept.name}: $propertyName is not set; it must be the encoded " +
                    "<langUUID>/<conceptId>/<featureId> id of the target $featureKind " +
                    "(see the `featureId` field from mps_mcp_get_concept_details).",
                node.reference, itemKind
            )
        }
        val feature = try {
            deserialize(rawId)
        } catch (e: RuntimeException) {
            return NodeReportItemBase.error(
                "${node.concept.name}: $propertyName \"$rawId\" is not a valid encoded $featureKind id. " +
                    "Expected the <langUUID>/<conceptId>/<featureId> triple (e.g. " +
                    "ceab5195-25ea-4f22-9b92-103b95ca8c0c/1169194658468/1169194664001), not a node ref, " +
                    "a bare id, or a name. Use the `featureId` field from mps_mcp_get_concept_details.",
                node.reference, itemKind
            )
        }
        if (!feature.isValid) {
            return NodeReportItemBase.error(
                "${node.concept.name}: $propertyName \"$rawId\" does not resolve to any known $featureKind. " +
                    "Verify the id against the `featureId` field from mps_mcp_get_concept_details for the " +
                    "target concept.",
                node.reference, itemKind
            )
        }
        return null
    }

    /**
     * Flat list of error/warning problems found in [node] and its descendants, as concise
     * `{reference, concept, severity, message}` entries. Used by `mps_mcp_parse_java_and_insert` to
     * surface the type/structure problems an insertion leaves behind — e.g. a Java 8 lambda mapped to
     * a `baseLanguage.closures` closure whose type does not fit the destination slot — without
     * dumping the full node tree.
     */
    protected fun subtreeProblemsJsonArray(node: SNode, problems: Map<SNode, List<NodeReportItem>>): JsonArray {
        val arr = JsonArray()
        fun traverse(n: SNode) {
            problems[n]?.forEach { item ->
                if (isProblemSeverity(item.severity)) {
                    val o = JsonObject()
                    o.addProperty("reference", PersistenceFacade.getInstance().asString(n.reference))
                    o.addProperty("concept", n.concept.name)
                    o.addProperty("severity", problemSeverity(item.severity))
                    o.addProperty("message", item.message)
                    arr.add(o)
                }
            }
            for (c in n.children) {
                traverse(c)
            }
        }
        traverse(node)
        return arr
    }

    /**
     * Creates a [HeadlessEditorComponent] editing [node], hands its [EditorContext] to [block],
     * and disposes the component afterwards — the create/`editNode`/`dispose` lifecycle already
     * proven by `mps_mcp_print_node`'s `showNodeAppearance`.
     *
     * Must be called from inside a model-access action on the EDT (`executeShortReadOnEdt` /
     * `executeShortCommandOnEdt`): `editNode` takes its own read lock and requests the typechecking
     * session synchronously, so on return `getTypecheckingSession()` is non-null. This asserts that
     * (a missing session would otherwise NPE inside `IntentionsManager.computeWithSession`) and
     * fails as a clean [McpUserException] instead. For intention listing/apply, pass the containing
     * root so ancestor intentions and full-root typechecking are available.
     *
     * Non-null [editorHints] replace the project's hint settings for this editor (an empty array: no hints).
     */
    protected fun <T> withHeadlessEditor(
        repo: SRepository,
        node: SNode,
        editorHints: Array<String>? = null,
        block: (EditorContext) -> T,
    ): T {
        val component = HeadlessEditorComponent(repo)
        try {
            if (editorHints != null) component.updater.setInitialEditorHints(editorHints)
            component.editNode(node)
            if (component.typecheckingSession == null) {
                throw McpUserException(
                    McpErrorCode.INTERNAL_ERROR,
                    "Could not obtain a typechecking session for a headless editor on " +
                        "'${PersistenceFacade.getInstance().asString(node.reference)}'.",
                )
            }
            return block(component.editorContext)
        } finally {
            component.dispose()
        }
    }

    /**
     * A quick-fix attached to a checker [NodeReportItem], normalised into the fields the MCP tools
     * expose. [fix] is the live, executable object from the current checker snapshot (executing it
     * is exactly how the Model Checker consumes its own snapshot); [id] is a stable class FQN used to
     * match the fix on apply — the underlying [jetbrains.mps.errors.QuickFix_Runtime] class for a
     * [QuickFixRuntimeAdapter], else the fix's own class — so every listed fix is always addressable;
     * [description] is the human-legible Alt+Enter text, sanitized to null for the `"<ERROR>: <class>"`
     * placeholder a fix with no description block produces; [autoApplicable] is
     * `isExecutedImmediately()`; [declarationNode] points at the `QuickFixDeclaration` so an agent can
     * inspect its `execute` body.
     */
    protected data class QuickFixInfo(
        val fix: QuickFixBase,
        val id: String,
        val description: String?,
        val autoApplicable: Boolean,
        val declarationNode: SNodeReference?,
    )

    private fun quickFixRuntime(fix: QuickFixBase): QuickFix_Runtime? = (fix as? QuickFixRuntimeAdapter)?.let {
        try {
            it.fixRuntime
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            null
        }
    }

    /**
     * The id under which [fix] is listed and applied: the runtime QuickFix_Runtime class (the
     * *_QuickFix FQN a checking rule names) so the id matches what the editor menu / declaration
     * reveals; the fix's own class for non-adapter fixes so every listed fix stays addressable by
     * mps_mcp_apply_intention. Degenerate case, kept deliberately: an adapter whose getFixRuntime()
     * threw (broken language runtime) falls back to the non-unique QuickFixRuntimeAdapter FQN — the
     * id stays always-present as documented, apply matches the same fallback, and execute then fails
     * with a contained error.
     */
    protected fun quickFixId(fix: QuickFixBase): String = quickFixIdOf(fix, quickFixRuntime(fix))

    private fun quickFixIdOf(fix: QuickFixBase, runtime: QuickFix_Runtime?): String =
        runtime?.javaClass?.name ?: fix.javaClass.name

    /**
     * Extracts the quick-fixes attached to [item] via [QuickFixReportItem.FLAVOUR_QUICKFIX]
     * (empty for items carrying none — safe on any [NodeReportItem]). Fix identity and description
     * come from the underlying [jetbrains.mps.errors.QuickFix_Runtime] when the fix is a
     * [QuickFixRuntimeAdapter] (the shape produced by typesystem / checking-rule fixes); other
     * [QuickFixBase] implementations are still listed, with best-effort fields.
     */
    protected fun quickFixInfos(item: NodeReportItem, repo: SRepository): List<QuickFixInfo> {
        val fixes = QuickFixReportItem.FLAVOUR_QUICKFIX.getCollection(item)
        val result = ArrayList<QuickFixInfo>(fixes.size)
        for (fix in fixes) {
            val runtime = quickFixRuntime(fix)
            val id = quickFixIdOf(fix, runtime)
            val declarationNode = runtime?.declarationNode
            val rawDescription = (fix as? EditorQuickFix)?.let {
                try {
                    it.getDescription(repo)
                } catch (e: Exception) {
                    rethrowIfCancellation(e)
                    null
                }
            }
            result.add(QuickFixInfo(fix, id, sanitizeQuickFixDescription(rawDescription), fix.isExecutedImmediately, declarationNode))
        }
        return result
    }

    /**
     * Guards [EditorQuickFix.isApplicable] (language-author code) with a try/catch so a throwing
     * implementation cannot abort a listing or apply. Non-[EditorQuickFix] fixes always return true
     * (they have no applicability gate beyond [safeIsAlive]).
     */
    protected fun safeIsApplicable(fix: QuickFixBase, repo: SRepository): Boolean =
        (fix as? EditorQuickFix)?.let {
            try {
                it.isApplicable(repo)
            } catch (e: Exception) {
                rethrowIfCancellation(e)
                true
            }
        } ?: true

    /**
     * Guards [QuickFixBase.isAlive] (language-author code) with a try/catch so a throwing
     * implementation cannot abort a listing or apply. Returns false on throw (treat as not alive).
     */
    protected fun safeIsAlive(fix: QuickFixBase, repo: SRepository): Boolean =
        try {
            fix.isAlive(repo)
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            false
        }

    /**
     * A [jetbrains.mps.errors.QuickFix_Runtime] with no description block returns the placeholder
     * `"<ERROR>: <fully.qualified.ClassName>"` (see `QuickFix_Runtime.getDescription`); surface that
     * as `null` rather than leaking the sentinel to clients.
     */
    private fun sanitizeQuickFixDescription(description: String?): String? =
        description?.takeUnless { it.isBlank() || it.startsWith("<ERROR>: ") }

    /** Error/warning counts over a checker result map, for the before/after summary of an apply. */
    protected data class SeverityCounts(val errors: Int, val warnings: Int)

    protected fun countSeverities(problems: Map<SNode, List<NodeReportItem>>): SeverityCounts {
        var errors = 0
        var warnings = 0
        for (list in problems.values) {
            for (item in list) {
                when (item.severity) {
                    MessageStatus.ERROR -> errors++
                    MessageStatus.WARNING -> warnings++
                    else -> {}
                }
            }
        }
        return SeverityCounts(errors, warnings)
    }

    protected fun severityCountsJson(counts: SeverityCounts): JsonObject =
        jsonObject {
            addProperty("errors", counts.errors)
            addProperty("warnings", counts.warnings)
        }

    /**
     * Result of [autoApplyQuickFixes]: fixes applied, fixes that threw on execution, and auto-applicable fixes
     * that were deliberately not applied (see [NEVER_AUTO_APPLY_QUICK_FIXES]), each with the reason.
     */
    protected data class AutoApplyResult(val applied: List<String>, val failed: List<String>, val skipped: List<String> = emptyList())

    /**
     * Applies every auto-applicable quick-fix in [problems], adapted from
     * `ModelCheckerViewer.performQuickFixes`, with the following deliberate differences from that
     * precedent:
     *  (a) Per-item guard against [QuickFixReportItem.FLAVOUR_QUICKFIX.getAutoApplicable]'s
     *      `>1` [IllegalStateException] (the precedent would throw there).
     *  (b) Per-fix throw containment (see below) — a throwing fix lands in [AutoApplyResult.failed]
     *      rather than aborting the whole tool call.
     *  (c) Liveness check on the problem node itself before [safeIsAlive]: each worklist entry
     *      carries its source [NodeReportItem] so the node can be re-resolved each pass, restoring
     *      the `PATH_OBJECT.get(issue).resolve(repo) != null` guard from the precedent.
     *
     * Snapshot semantics guarantee termination:
     *  - The worklist is built **once**: items with exactly one auto-applicable fix.
     *  - Each pass iterates a **copy** of the worklist. A fix whose problem-node resolves and which
     *    [safeIsAlive] is executed and removed; one not yet alive stays for a later pass. A pass with
     *    no progress ends the loop.
     *  - The worklist never grows, so at most `n` productive passes for `n` initial items.
     *
     * **Note:** partial mutations made by a fix that then threw are still saved with the rest; the
     * final re-check reports the resulting state (MPS write commands do not roll back).
     *
     * Must be called from inside a command (`executeShortCommandOnEdt`) — the fixes write the model.
     * There is deliberately no per-fix verification that the problem disappeared; auto-applicability
     * is the language author's contract and a follow-up re-check reports ground truth.
     */
    /** Quick-fix id → reason for fixes [autoApplyQuickFixes] never applies; overridable for tests. */
    protected open val neverAutoApplyQuickFixes: Map<String, String>
        get() = NEVER_AUTO_APPLY_QUICK_FIXES

    protected fun autoApplyQuickFixes(problems: Collection<NodeReportItem>, repo: SRepository): AutoApplyResult {
        // Each worklist entry: (source item for liveness check, fix, display description).
        val worklist = ArrayList<Triple<NodeReportItem, QuickFixBase, String>>()
        val skipped = ArrayList<String>()
        for (item in problems) {
            val auto = try {
                QuickFixReportItem.FLAVOUR_QUICKFIX.getAutoApplicable(item)
            } catch (e: IllegalStateException) {
                null // more than one auto-applicable fix ⇒ not auto-fixable, guard like the precedent
            } ?: continue
            val rawDesc = (auto as? EditorQuickFix)?.let {
                try {
                    it.getDescription(repo)
                } catch (e: Exception) {
                    rethrowIfCancellation(e)
                    null
                }
            }
            // Route through the same sanitizer as the listing/report path so the
            // "<ERROR>: <FQN>" placeholder a description-less fix returns never leaks into
            // details.appliedQuickFixes; fall back to the fix class name when it sanitizes to null.
            val desc = sanitizeQuickFixDescription(rawDesc) ?: auto.javaClass.simpleName
            val neverReason = neverAutoApplyQuickFixes[quickFixId(auto)]
            if (neverReason != null) {
                skipped.add("${desc.removeSuffix(".")}: $neverReason")
                continue
            }
            worklist.add(Triple(item, auto, desc))
        }

        val applied = ArrayList<String>()
        val failed = ArrayList<String>()
        while (true) {
            val appliedBefore = applied.size
            for (entry in ArrayList(worklist)) {
                val (item, fix, desc) = entry
                // Restore the precedent's problem-node liveness guard before isAlive.
                if (item.node.resolve(repo) == null) continue
                try {
                    if (safeIsAlive(fix, repo)) {
                        fix.execute(repo)
                        applied.add(desc)
                        worklist.remove(entry)
                    }
                } catch (e: Exception) {
                    rethrowIfCancellation(e)
                    logger.warn("autoApplyQuickFixes: fix '$desc' threw during execution", e)
                    failed.add("$desc: ${e.message ?: e.javaClass.name}")
                    worklist.remove(entry) // never retry a throwing fix
                }
            }
            if (applied.size == appliedBefore) {
                break
            }
        }
        return AutoApplyResult(applied, failed, skipped)
    }

    protected fun modelWithProblemsToJson(model: SModel, problems: List<ModelReportItem>, currentProject: MPSProject? = null): String {
        return modelWithProblemsJsonObject(model, problems, currentProject).toString()
    }

    protected fun modelProblemsJsonArray(problems: List<ModelReportItem>): JsonArray {
        val problemArray = JsonArray()
        for (problem in problems) {
            val problemObj = problemJsonObject(problem.severity, problem.message)
            if (problem is NodeReportItem) {
                problemObj.addProperty("node", PersistenceFacade.getInstance().asString(problem.node))
            }
            problemArray.add(problemObj)
        }
        return problemArray
    }

    protected fun modelWithProblemsJsonObject(
        model: SModel,
        problems: List<ModelReportItem>,
        currentProject: MPSProject? = null
    ): JsonObject {
        val obj = JsonObject()
        obj.addProperty("name", model.name.value)
        obj.addProperty("reference", PersistenceFacade.getInstance().asString(model.reference))
        obj.addProperty("module", model.module?.moduleName ?: "")
        addContainingProjectIfForeign(obj, currentProject, model)
        obj.add("problems", modelProblemsJsonArray(problems))
        return obj
    }

    protected val LANG_STRUCTURE: SLanguage by lazy { SNodeUtil.concept_AbstractConceptDeclaration.language }
    protected val CONCEPT_DocumentedNodeAnnotation: SConcept by lazy {
        val registry = MPSCoreComponents.getInstance()?.platform?.findComponent(LanguageRegistry::class.java)
        registry?.getLanguage(LANG_STRUCTURE)?.concepts?.filterIsInstance<SConcept>()?.find { it.name == "DocumentedNodeAnnotation" }
            ?: MetaAdapterFactory.getConcept(
                0xc72da2b97cce4447uL.toLong(),
                0x8389f407dc1158b7uL.toLong(),
                0x6d1df6c2700b0ea9L,
                "jetbrains.mps.lang.structure.structure.DocumentedNodeAnnotation"
            )
    }
    protected val CONCEPT_DeprecatedNodeAnnotation: SConcept by lazy {
        val registry = MPSCoreComponents.getInstance()?.platform?.findComponent(LanguageRegistry::class.java)
        registry?.getLanguage(LANG_STRUCTURE)?.concepts?.filterIsInstance<SConcept>()?.find { it.name == "DeprecatedNodeAnnotation" }
            ?: MetaAdapterFactory.getConcept(
                0xc72da2b97cce4447uL.toLong(),
                0x8389f407dc1158b7uL.toLong(),
                0x11d0a70ae54L,
                "jetbrains.mps.lang.structure.structure.DeprecatedNodeAnnotation"
            )
    }
    protected val CONCEPT_EnumerationDeclaration: SConcept by lazy {
        val registry = MPSCoreComponents.getInstance()?.platform?.findComponent(LanguageRegistry::class.java)
        registry?.getLanguage(LANG_STRUCTURE)?.concepts?.filterIsInstance<SConcept>()?.find { it.name == "EnumerationDeclaration" }
            ?: MetaAdapterFactory.getConcept(
                0xc72da2b97cce4447uL.toLong(),
                0x8389f407dc1158b7uL.toLong(),
                0x2e770ca32c607c5fuL.toLong(),
                "jetbrains.mps.lang.structure.structure.EnumerationDeclaration"
            )
    }
    protected val PROP_DeprecatedNodeAnnotation_Comment: SProperty by lazy {
        CONCEPT_DeprecatedNodeAnnotation.properties.find { it.name == "comment" }
            ?: MetaAdapterFactory.getProperty(0xc72da2b97cce4447uL.toLong(), 0x8389f407dc1158b7uL.toLong(), 0x11d0a70ae54L, 0x11d3ec760e8L, "comment")
    }
    protected val PROP_DeprecatedNodeAnnotation_Build: SProperty by lazy {
        CONCEPT_DeprecatedNodeAnnotation.properties.find { it.name == "build" }
            ?: MetaAdapterFactory.getProperty(0xc72da2b97cce4447uL.toLong(), 0x8389f407dc1158b7uL.toLong(), 0x11d0a70ae54L, 0x11d3ec15123L, "build")
    }
    protected val PROP_DocumentedNodeAnnotation_Text: SProperty by lazy {
        CONCEPT_DocumentedNodeAnnotation.properties.find { it.name == "text" }
            ?: MetaAdapterFactory.getProperty(0xc72da2b97cce4447uL.toLong(), 0x8389f407dc1158b7uL.toLong(), 0x6d1df6c2700b0ea9L, 0x6d1df6c2700b0eb1L, "text")
    }

    protected fun getDoc(n: SNode?): String {
        if (n == null) return ""
        val docAnnotation = n.getChildren(SNodeUtil.link_BaseConcept_smodelAttribute).find { it.concept == CONCEPT_DocumentedNodeAnnotation }
        return docAnnotation?.getProperty(PROP_DocumentedNodeAnnotation_Text) ?: ""
    }

    protected fun getDeprecationInfo(n: SNode?): String {
        if (n == null) return "false"
        val depAnnotation = n.getChildren(SNodeUtil.link_BaseConcept_smodelAttribute).find { it.concept == CONCEPT_DeprecatedNodeAnnotation }
            ?: return "false"
        val comment = depAnnotation.getProperty(PROP_DeprecatedNodeAnnotation_Comment) ?: ""
        val build = depAnnotation.getProperty(PROP_DeprecatedNodeAnnotation_Build) ?: ""
        val msg = if (build.isNotEmpty() && comment.isNotEmpty()) "since $build: $comment" else if (build.isNotEmpty()) "since $build" else comment
        return if (msg.isNotEmpty()) "true: $msg" else "true"
    }

    protected fun modelReferenceJson(ref: SModelReference): String {
        return modelReferenceJsonObject(ref).toString()
    }

    protected fun modelInfoJson(m: SModel, currentProject: MPSProject? = null): String {
        return modelInfoJsonObject(m, currentProject).toString()
    }

    protected fun modelInfoJsonObject(m: SModel, currentProject: MPSProject? = null): JsonObject {
        val obj = JsonObject()
        obj.addProperty("name", m.name.value)
        obj.addProperty("module", m.module?.moduleName ?: "")
        obj.addProperty("reference", PersistenceFacade.getInstance().asString(m.reference))
        obj.addProperty("readOnly", m.isReadOnly)
        obj.addProperty("present", true)
        addContainingProjectIfForeign(obj, currentProject, m)
        return obj
    }

    protected fun moduleInfoJson(project: MPSProject, m: SModule): String {
        return moduleInfoJsonObject(project, m).toString()
    }

    protected fun moduleInfoJsonObject(project: MPSProject, m: SModule): JsonObject {
        val name = m.moduleName ?: ""
        val reference = PersistenceFacade.getInstance().asString(m.moduleReference)
        val vf = try {
            project.getVirtualFolder(m)
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            logger.warn("Failed to get virtual folder for module '$name'", e)
            null
        }

        val obj = JsonObject()
        obj.addProperty("name", name)
        obj.addProperty("reference", reference)
        obj.addProperty("readOnly", m.isReadOnly)
        addContainingProjectIfForeign(obj, project, m)
        if (vf != null) {
            obj.addProperty("virtualFolder", vf)
        }

        // Always report a high-level kind for every module - the combination of attached facets (e.g. `tests`)
        // and JavaModuleFacet.LoadExtensions. Surfacing kind + facets + loadExtensions here
        // lets callers verify "this is a test solution" without a follow-up tool call.
        val descriptor = (m as? AbstractModule)?.moduleDescriptor
        obj.addProperty("kind", moduleKindLabel(m, descriptor))

        // Language-only: the module's OWN version integer, i.e. the number a MigrationScript's
        // `fromVersion` gates on. Distinct from the consumer-side `languageVersions` stamps that
        // `get_project_structure` reports under `usedLanguages` (those say which version of some
        // OTHER language this module was last migrated against). Nothing else exposed this value,
        // so agents had no way to read it before writing a migration.
        if (descriptor is LanguageDescriptor) {
            obj.addProperty("languageVersion", descriptor.languageVersion)
        }

        if (descriptor is DevkitDescriptor) {
            obj.add("extendedDevkits", devkitExtendedDevkitsJsonArray(descriptor, project))
            obj.add("exportedLanguages", devkitExportedLanguagesJsonArray(descriptor, project))
            obj.add("exportedSolutions", devkitExportedSolutionsJsonArray(descriptor, project))
            descriptor.associatedGenPlan?.let {
                obj.add("associatedGenPlan", associatedGenPlanJsonObject(it, project))
            }
        }

        val facetsArray = JsonArray()
        // Defensive read action around the facets traversal: all current callers happen to
        // already hold one (executeCommand / executeShortReadOnEdt), but `m.facets` is a
        // model-accessed collection on most module impls, so a future caller invoking
        // moduleInfoJsonObject from a bare thread would otherwise race. `runReadAction` is
        // re-entrant, so wrapping here is safe even when a caller is already inside one.
        project.modelAccess.runReadAction {
            for (facet in m.facets) {
                facetsArray.add(JsonPrimitive(facet.facetType))
            }
            obj.add("facets", facetsArray)

            val javaFacet = m.getFacet(JavaModuleFacet::class.java)
            if (javaFacet != null) {
                obj.addProperty("loadExtensions", javaFacet.loadExtensions.name)
            }
        }
        obj.addProperty("present", true)
        return obj
    }

    /**
     * Maps an MPS module to a short, stable label used by `moduleInfoJsonObject`'s `kind`
     * field. Returns one of the four documented values, or the sentinel `"Unknown"` for
     * third-party `SModule` implementations that don't extend any of `Solution`, `Language`,
     * `Generator`, or `DevKit` (custom modules from external plugins or test scaffolding).
     * The four standard subclasses cover every module produced through the MCP create tool
     * and every module typical projects contain, so "Unknown" is a signal to investigate
     * rather than a normal value; callers that switch on the documented set won't silently
     * mis-classify a standard module.
     */
    protected fun moduleKindLabel(m: SModule, descriptor: ModuleDescriptor?): String {
        return when {
            descriptor is DevkitDescriptor -> "DevKit"
            m is jetbrains.mps.smodel.Generator -> "Generator"
            m is jetbrains.mps.smodel.Language -> "Language"
            m is jetbrains.mps.project.Solution -> "Solution"
            else -> "Unknown"
        }
    }

    /**
     * Probes whether a modal dialog is currently open on the EDT without letting a saturated EDT
     * block indefinitely. Returns `null` when the probe itself times out or fails with a non-fatal
     * exception (indeterminate), and propagates coroutine cancellation and JVM [Error]s.
     */
    protected suspend fun detectModalDialogOpen(): Boolean? = try {
        val app = ApplicationManager.getApplication()
        when {
            app == null -> false
            app.isDispatchThread -> !ModalityState.current().accepts(ModalityState.nonModal())
            else -> withTimeoutOrNull(250L) {
                withContext(Dispatchers.EDT + ModalityState.any().asContextElement()) {
                    !ModalityState.current().accepts(ModalityState.nonModal())
                }
            }
        }
    } catch (t: Throwable) {
        rethrowIfCancellation(t)
        if (t is Error) throw t
        null
    }

    /**
     * Wraps a suspending block with a timeout.  On timeout, throws [McpModalBlockedException]
     * with a user-friendly message instead of the raw [TimeoutCancellationException].
     *
     * Protected, not private: any tool entry point that dispatches to the EDT (whether or not
     * it goes through [withModalTimeoutOnEdt] / [executeShortReadOnEdt] / [executeBackgroundRead] /
     * [executeShortCommandOnEdt]) must wrap that dispatch with this helper. Without it, a blocked
     * EDT (e.g. behind a modal dialog) hangs until some unrelated outer timeout (the MCP
     * transport's) fires with a generic, unhelpful message instead of this method's actionable
     * one. For a plain EDT dispatch (no separate read/write action of its own), prefer
     * [withModalTimeoutOnEdt] over calling this directly — it already combines the timeout with
     * the correct [ModalityState].
     */
    protected suspend fun <T> withModalTimeout(timeoutMs: Long, block: suspend () -> T): T {
        return try {
            withTimeout(timeoutMs) { block() }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            val modalDialogOpen = detectModalDialogOpen()
            val message = when (modalDialogOpen) {
                true -> "Operation timed out after ${timeoutMs}ms because a modal dialog is open and blocking the MPS UI thread. " +
                    "Please close any open dialogs (Find Usages, Search, confirmation prompts, etc.) and try again."
                false -> "Operation timed out after ${timeoutMs}ms (no active modal dialog detected). " +
                    "If a modal dialog is open, please close any open dialogs and try again; otherwise MPS is busy with " +
                    "a slow operation (such as a model check, a concurrent MAKE, or an active test run) — wait for active " +
                    "builds/tests to finish or retry on a smaller scope."
                null -> "Operation timed out after ${timeoutMs}ms (could not confirm whether a modal dialog is open because " +
                    "the MPS UI thread did not respond to the probe). If a modal dialog is open, please close any open " +
                    "dialogs and try again; otherwise MPS is busy with a slow operation — wait for active work to finish " +
                    "or retry on a smaller scope."
            }
            val details = buildMap<String, Any?> {
                put("timeoutMs", timeoutMs)
                if (modalDialogOpen != null) {
                    put("modalDialogOpen", modalDialogOpen)
                }
            }
            throw McpModalBlockedException(message, details)
        }
    }

    /**
     * Combines [withModalTimeout] with the EDT dispatch itself: runs [block] on the EDT under
     * [ModalityState.nonModal()] and the [MODEL_OPERATION_TIMEOUT_MS] budget. This is the raw
     * building block for entry points whose body manages its own model access — a mix of
     * `executeCommand`, `WriteAction.runAndWait`, `mpsProject.save()`, or similar calls — rather
     * than a single read/write action, so it can't reuse [executeShortReadOnEdt] /
     * [executeShortCommandOnEdt] below.
     *
     * NON_MODAL modality (never ModalityState.any()): dispatching to the EDT under an arbitrary
     * modal dialog risks reentrancy/deadlock or unsafe model access — the platform contract
     * forbids it. With NON_MODAL, if a modal dialog is open the continuation is deferred until it
     * closes, and withModalTimeout turns any resulting wait into a clear McpModalBlockedException
     * instead of a silent hang until the outer MCP transport timeout fires with a generic message.
     *
     * Any EDT-dispatching tool entry point must go through this helper (or one of the other three
     * below) instead of a bare `withContext(Dispatchers.EDT)`.
     *
     * [timeoutMs] defaults to [MODEL_OPERATION_TIMEOUT_MS] for every production call site (all of
     * which call this with the trailing-lambda form and never pass it explicitly). It exists so
     * tests can shrink the budget and deterministically simulate a blocked EDT (e.g. via
     * `LaterInvocator.enterModal`/`leaveModal`) without waiting out the real 30s production
     * timeout; see `AbstractOpsModalTimeoutTest`.
     */
    protected suspend fun <T> withModalTimeoutOnEdt(timeoutMs: Long = MODEL_OPERATION_TIMEOUT_MS, block: suspend () -> T): T {
        return withModalTimeout(timeoutMs) {
            withContext(Dispatchers.EDT + ModalityState.nonModal().asContextElement()) {
                block()
            }
        }
    }

    protected suspend fun <T> executeShortReadOnEdt(mpsProject: MPSProject, action: () -> T): T {
        return withModalTimeoutOnEdt {
            // Same capture as executeShortCommandOnEdt: a McpUserException escaping the read action
            // on the EDT is logged by ActionDispatcher as "Action dispatch failed" before it reaches
            // the caller's errJson boundary. Rethrow it outside the read action instead.
            var userException: McpUserException? = null
            val result = mpsProject.modelAccess.computeReadAction {
                try {
                    action()
                } catch (e: McpUserException) {
                    userException = e
                    null
                }
            }
            userException?.let { throw it }
            @Suppress("UNCHECKED_CAST")
            result as T
        }
    }

    protected suspend fun <T> executeBackgroundRead(mpsProject: MPSProject, action: () -> T): T {
        return withModalTimeout(MODEL_OPERATION_TIMEOUT_MS) {
            withContext(Dispatchers.Default) {
                mpsProject.modelAccess.computeReadAction {
                    action()
                }
            }
        }
    }

    protected suspend fun <T> executeShortCommandOnEdt(mpsProject: MPSProject, action: () -> T): T {
        return withModalTimeoutOnEdt {
            var result: T? = null
            var ran = false
            // A McpUserException raised inside the command is expected control flow for bad client
            // input (e.g. AssignabilityException, NOT_FOUND), not an MPS defect. If it escapes the
            // command, ActionDispatcher logs it via LOG.error("Action dispatch failed") before
            // rethrowing — flooding the IDE log with spurious error reports for ordinary validation
            // failures. Capture it here so the command finishes normally, then rethrow OUTSIDE the
            // command boundary: the caller's withMpsProject/toolFailure boundary still maps it to the
            // proper errJson response, identically to today, but ActionDispatcher no longer sees an
            // exception escape the command. Any other Throwable still propagates from inside the
            // command, so genuine internal failures are still logged as errors.
            var userException: McpUserException? = null
            mpsProject.modelAccess.executeCommand {
                try {
                    result = action()
                } catch (e: McpUserException) {
                    userException = e
                }
                ran = true
            }
            check(ran) {
                "modelAccess.executeCommand did not invoke the action; another write may be in progress"
            }
            userException?.let { throw it }
            @Suppress("UNCHECKED_CAST")
            result as T
        }
    }

    protected suspend fun coroutineProgressMonitor(): EmptyProgressMonitor {
        return CoroutineProgressMonitor(currentCoroutineContext()[Job])
    }

    private class CoroutineProgressMonitor(private val job: Job?) : EmptyProgressMonitor() {
        private val canceled = AtomicBoolean(false)

        override fun isCanceled(): Boolean = canceled.get() || job?.isCancelled == true || super.isCanceled()

        override fun cancel() {
            canceled.set(true)
            super.cancel()
        }
    }

    /**
     * Returns the characteristic SReferenceLink if the concept is a smart reference, or null otherwise.
     * Checks for explicit SmartReferenceAttribute annotation first, then falls back to an implicit
     * heuristic.
     *
     * The implicit heuristic adds two project-specific guards that MPS itself does not apply:
     * the concept must not be abstract and must not carry an explicit conceptAlias (an alias
     * usually signals that the concept renders itself, not a bare reference).
     *
     * The remaining structural checks are aligned with jetbrains.mps.lang.editor's
     * DefaultEditorBuilder.isSmartReference: no non-BaseConcept properties, no non-BaseConcept
     * containment links, and exactly one mandatory non-BaseConcept reference link that does
     * not specialize an inherited reference.
     */
    protected fun getSmartReferenceLink(sConcept: SAbstractConcept, repo: SRepository): SReferenceLink? {
        val conceptNode = sConcept.sourceNode?.resolve(repo)
        if (conceptNode != null) {
            val smartRefAttr = IAttributeDescriptor.NodeAttribute(SMART_REFERENCE_ATTRIBUTE_CONCEPT).get(conceptNode)
            if (smartRefAttr != null) {
                val linkDeclarationNode = smartRefAttr.getReferenceTarget(SMART_REFERENCE_ATTRIBUTE_CHARACTERISTIC_REF) ?: return null
                return MetaAdapterByDeclaration.getReferenceLink(linkDeclarationNode)
            }
        }
        // Project-specific guards (not in DefaultEditorBuilder.isSmartReference).
        if (sConcept.isAbstract) return null
        if (sConcept.conceptAlias.isNotEmpty()) return null
        // Structural checks aligned with DefaultEditorBuilder.isSmartReference.
        fun nonBaseConceptMember(ownerConcept: SAbstractConcept): Boolean =
            structureQualifiedName(ownerConcept) != "jetbrains.mps.lang.core.structure.BaseConcept"
        if (sConcept.properties.any { nonBaseConceptMember(it.owner) }) return null
        if (sConcept.containmentLinks.any { nonBaseConceptMember(it.owner) }) return null
        val ownReferences = sConcept.referenceLinks.filter { nonBaseConceptMember(it.owner) }
        if (ownReferences.size != 1) return null
        val ref = ownReferences[0]
        if (ref.isOptional) return null
        // Reject references that specialize an inherited link — DefaultEditorBuilder only treats
        // a link as smart when specializedLink is null. This check is best-effort: for compiled
        // or stub languages the link declaration has no resolvable source node, so we cannot
        // verify specialization. In that case we preserve the prior behavior of this heuristic
        // (treat as smart) — both the explicit SmartReferenceAttribute branch above and the
        // structural checks already degrade gracefully for stub languages, and failing closed
        // here would silently strip smart-reference support from every compiled language.
        val refDeclarationNode = ref.sourceNode?.resolve(repo) ?: return ref
        if (refDeclarationNode.getReferenceTarget(LINK_DECLARATION_SPECIALIZED_LINK_REF) != null) return null
        return ref
    }

    /**
     * A `c:<language>/<id>` reference (`i:` for an interface concept) that also names its concept, in
     * the serialized `:<qualified name>` form or the node-reference-style `(<qualified name>)` form.
     * [canonical] is the serialized form whatever the input form was.
     */
    private class NamedConceptReference(val canonical: String, val language: String, val name: String) {
        /** Whether [name] is [concept]'s structure-qualified, language-qualified or short name. */
        fun names(concept: SAbstractConcept): Boolean =
            name == structureQualifiedName(concept) ||
                name == concept.language.qualifiedName + "." + concept.name || name == concept.name

        /** Whether [concept] belongs to the language this reference's id part names. */
        fun inLanguageOf(concept: SAbstractConcept): Boolean =
            PersistenceFacade.getInstance().asString(concept).substringAfter(':').substringBefore('/').equals(language, ignoreCase = true)

        companion object {
            fun parse(ref: String): NamedConceptReference? {
                val match = NAMED_CONCEPT_REFERENCE_PARTS.matchEntire(ref) ?: return null
                val (kind, language, id) = match.destructured
                val name = (match.groups[4] ?: match.groups[5])?.value ?: return null
                return NamedConceptReference("$kind:$language/$id:$name", language, name)
            }
        }
    }

    /**
     * Resolves a concept reference through [resolve], holding a [NamedConceptReference]'s id and name
     * to the same concept (study defect D115). The id decides, as it does for MPS itself, but a hit is
     * kept only when the name agrees: a mis-copied id that happens to name another concept must not
     * answer for that concept, so the conflict resolves to nothing and the caller's "not found"
     * rejection explains it ([conceptHint]). An id that names no concept of a real language falls
     * back to a qualified name of a concept in that same language: a mistyped concept id is what the
     * caller got wrong. A short name is too weak to stand in for the id, and a name whose concept
     * lies in another language than the reference's language part stays unresolved, so a reference
     * with an invented language is never answered (or imported) by the name it carries. Any other
     * reference goes to [resolve] unchanged.
     */
    private inline fun <T : Any> resolveAgreeingWithName(
        conceptRef: String,
        conceptOf: (T) -> SAbstractConcept?,
        resolve: (String) -> T?
    ): T? {
        val named = NamedConceptReference.parse(conceptRef) ?: return resolve(conceptRef)
        val byId = resolve(named.canonical)
            ?: return if (named.name.contains('.')) {
                resolve(named.name)?.takeIf { hit -> conceptOf(hit)?.let { named.inLanguageOf(it) } == true }
            } else {
                null
            }
        val concept = conceptOf(byId) ?: return byId
        return byId.takeIf { named.names(concept) }
    }

    /**
     * The concept a [NamedConceptReference]'s id names when its name names another one (D115), for the
     * rejection of a reference [resolveAgreeingWithName] refused; null for any other reference.
     */
    private fun conceptNamedOnlyById(repository: SRepository, conceptRef: String): SAbstractConcept? {
        val named = NamedConceptReference.parse(conceptRef) ?: return null
        val byId = try {
            resolveConceptNodeInModulesUnchecked(repository, named.canonical, nameLookupModules(repository)) { true }
                ?.let { MetaAdapterByDeclaration.getConcept(it) }
                ?: resolveConceptUnchecked(repository, named.canonical)
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            null
        }
        return byId?.takeIf { !named.names(it) }
    }

    protected fun resolveConcept(repository: SRepository, conceptRef: String): SAbstractConcept? =
        resolveAgreeingWithName(conceptRef, { it }) { resolveConceptUnchecked(repository, it) }

    private fun resolveConceptUnchecked(repository: SRepository, conceptRef: String): SAbstractConcept? {
        refreshRegistries(repository)
        val facade = PersistenceFacade.getInstance()
        var registeredConcept: SAbstractConcept? = null

        // 1. Try as a runtime concept reference
        try {
            val concept = facade.createConcept(conceptRef)
            // If the language is registered, we can return the runtime concept
            if (LanguageRegistry.getInstance(repository).getLanguage(concept.language) != null) {
                // Check if the concept has a source node.
                // If not, it might be a newly created concept that isn't fully indexed yet.
                // Falling back to resolveConceptNode ensures we get the concept declaration node from the model.
                if (concept.sourceNode != null) {
                    return concept
                }
                // Language is registered but sourceNode is missing; save as last-resort fallback, but only
                // when a descriptor exists — a real language id with an invented concept id has none.
                if (concept.isValid) registeredConcept = concept
            }
        } catch (e: Exception) {
            rethrowIfCancellation(e)
        }

        // 2. Try as a node reference or by searching in structure models
        val declarationNode = resolveConceptNode(repository, conceptRef)
        if (declarationNode != null) {
            return MetaAdapterByDeclaration.getConcept(declarationNode)
        }

        // 3. Best-effort fallback: reuse the registered concept (may have null sourceNode).
        if (registeredConcept != null) return registeredConcept

        // 4. Search registered languages by name. A parseable `c:` string whose language is unknown or
        //    whose concept id is invalid does not resolve: returning its bare parse would let the caller
        //    import an invented language.
        val registry = LanguageRegistry.getInstance(repository)
        for (lang in registry.allLanguages) {
            val runtime = registry.getLanguage(lang) ?: continue
            val concept = runtime.concepts.find { it.name == conceptRef || facade.asString(it) == conceptRef }
            if (concept != null) return concept
        }
        return null
    }

    /**
     * [LanguageReadiness.of] for a concept whose declaration the caller has not resolved: the runtime
     * `sourceNode` when the descriptor is present, otherwise the structure-model lookup by reference.
     */
    protected fun readinessOf(concept: SAbstractConcept, mpsProject: MPSProject): ConceptReadiness {
        val repository = mpsProject.repository
        val declaration = concept.sourceNode?.resolve(repository)
            ?: if (concept.isValid) null else resolveConceptNodePreferringProject(mpsProject, PersistenceFacade.getInstance().asString(concept))
        return LanguageReadiness.of(concept, declaration, mpsProject)
    }

    protected fun resolveConceptPreferringProject(mpsProject: MPSProject, conceptRef: String): SAbstractConcept? {
        refreshRegistries(mpsProject.repository)
        resolveConceptNodePreferringProject(mpsProject, conceptRef)?.let {
            return MetaAdapterByDeclaration.getConcept(it)
        }
        return resolveConcept(mpsProject.repository, conceptRef)
    }

    protected fun resolveConceptNode(repository: SRepository, conceptRef: String): SNode? =
        resolveConceptNodeInModules(repository, conceptRef, nameLookupModules(repository)) { true }

    protected fun resolveConceptNode(mpsProject: MPSProject, conceptRef: String): SNode? =
        resolveConceptNodeInModules(mpsProject.repository, conceptRef, mpsProject.projectModulesWithGenerators) {
            it.model?.let { model -> isModelInSelectedProject(mpsProject, model) } == true
        }

    protected fun resolveConceptNodePreferringProject(mpsProject: MPSProject, conceptRef: String): SNode? =
        resolveConceptNode(mpsProject, conceptRef)
            ?: resolveConceptNode(mpsProject.repository, conceptRef)

    /** The [SConceptId] a `c:<langUuid>/<conceptId>` reference names, or null when either part is malformed. */
    private fun parseConceptId(langId: String, conceptId: String): SConceptId? {
        val idValue = conceptId.toLongOrNull() ?: return null
        return try {
            SConceptId(SLanguageId.deserialize(langId), idValue)
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    /**
     * The id [declaration] gives its concept, or null when its id properties are unreadable. The id
     * fallback asserts a regular node id, so an [AssertionError] is a miss here, not a failure.
     */
    private fun declaredConceptId(declaration: SNode): SConceptId? =
        try {
            MetaIdByDeclaration.getConceptId(declaration)
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            null
        } catch (e: AssertionError) {
            null
        }

    private fun resolveConceptNodeInModules(
        repository: SRepository,
        conceptRef: String,
        modules: Iterable<SModule>,
        acceptResolvedNode: (SNode) -> Boolean
    ): SNode? = resolveAgreeingWithName(conceptRef, { declaration ->
        if (declaration.concept.isSubConceptOf(SNodeUtil.concept_AbstractConceptDeclaration)) MetaAdapterByDeclaration.getConcept(declaration) else null
    }) { resolveConceptNodeInModulesUnchecked(repository, it, modules, acceptResolvedNode) }

    private fun resolveConceptNodeInModulesUnchecked(
        repository: SRepository,
        conceptRef: String,
        modules: Iterable<SModule>,
        acceptResolvedNode: (SNode) -> Boolean
    ): SNode? {
        // 1. Try as a node reference
        try {
            val nodeReference = PersistenceFacade.getInstance().createNodeReference(conceptRef)
            nodeReference.resolve(repository)?.let { if (acceptResolvedNode(it)) return it }
        } catch (e: Exception) {
            rethrowIfCancellation(e)
        }

        // 2. Try as a concept reference (runtime ID string languageId/conceptId) or languageName/conceptName
        if (conceptRef.contains("/")) {
            val parts = conceptRef.split("/")
            if (parts.size == 2) {
                val langRef = parts[0]
                val conceptRefOrName = parts[1]
                // Normalize: strip 'c:' or 'l:' prefix from the language part of the concept-reference
                // string (format: 'c:langId/conceptId:qualifiedName' or 'l:langId/conceptId:qualifiedName').
                // Strip ':qualifiedName' suffix from the concept part.
                val langId = langRef.removePrefix("c:").removePrefix("l:")
                val conceptId = conceptRefOrName.substringBefore(":")
                // A concept's identity is its declared SConceptId: the `conceptId` / `languageId`
                // properties, which fall back to the node id and the module id only when unset
                // (MetaIdByDeclaration). Matching the node id instead misses a declaration whose
                // properties were kept across a copy or a move between languages.
                val wanted = parseConceptId(langId, conceptId)
                val structureRoots = { module: Language ->
                    module.models.asSequence()
                        .filter { it.name.longName.endsWith(".structure") }
                        .flatMap { it.rootNodes.asSequence() }
                        .filter { it.concept.isSubConceptOf(SNodeUtil.concept_AbstractConceptDeclaration) }
                }
                val languages = modules.filterIsInstance<Language>()
                for (module in languages) {
                    val moduleId = module.moduleReference.moduleId.toString().removePrefix("l:")
                    if (moduleId == langId || module.moduleName == langId) {
                        structureRoots(module)
                            .find { root -> root.name == conceptId || (wanted != null && declaredConceptId(root) == wanted) }
                            ?.let { return it }
                    }
                }
                // A moved concept keeps its old `languageId`, so its declaration lives in a module
                // whose id differs from the reference's language part.
                if (wanted != null) {
                    for (module in languages) {
                        structureRoots(module).find { declaredConceptId(it) == wanted }?.let { return it }
                    }
                }
            }
        }

        // 3. Try as format: ModelName.ConceptName or LanguageName.ConceptName
        if (conceptRef.contains(".")) {
            val lastDot = conceptRef.lastIndexOf(".")
            val possibleModelName = conceptRef.substring(0, lastDot)
            val conceptName = conceptRef.substring(lastDot + 1)

            for (module in modules) {
                for (model in module.models) {
                    if (model.name.longName == possibleModelName ||
                        model.name.longName == "$possibleModelName.structure"
                    ) {
                        for (root in model.rootNodes) {
                            if (root.name == conceptName && root.concept.isSubConceptOf(SNodeUtil.concept_AbstractConceptDeclaration)) {
                                return root
                            }
                        }
                    }
                }
            }
        }

        // 4. Scan all structure models: match by numeric node ID (if input is a plain long) or by
        //    concept name. A single pass over structure models covers both cases.
        val isNumericId = conceptRef.toLongOrNull() != null
        for (module in modules) {
            if (module !is Language) continue
            for (model in module.models) {
                if (!model.name.longName.endsWith(".structure")) continue
                for (root in model.rootNodes) {
                    if (isNumericId && root.nodeId.toString() == conceptRef) return root
                    if (root.name == conceptRef && root.concept.isSubConceptOf(SNodeUtil.concept_AbstractConceptDeclaration)) return root
                }
            }
        }

        return null
    }

    /**
     * Resolves a **structure-aspect root declaration** by name, accepting the same two name forms
     * as concept resolution — `<model>.<RootName>` / `<language>.<RootName>` (the `qualifiedName`
     * every tool prints) and a bare root name — but *without* the
     * `AbstractConceptDeclaration` filter [resolveConceptNodeInModules] applies, so an
     * `EnumerationDeclaration` or a data-type declaration resolves too.
     *
     * Exists because a qualified enumeration name had no working lookup anywhere in the tool
     * surface (study defect D22): `get_concept_details` can never return one, since
     * `MetaAdapterByDeclaration.getConcept` only accepts a concept declaration, and the route that
     * *can* read it, `query_structure GET_ENUMERATION_LITERALS`, took a node reference only. Pass
     * [accept] to narrow the result (e.g. to declarations that are *not* concepts, for telling a
     * caller what a name actually names).
     *
     * Project modules are searched before the rest of the shared repository, mirroring
     * [resolveConceptNodePreferringProject], so an open sibling project cannot answer first.
     */
    protected fun resolveStructureDeclarationPreferringProject(
        mpsProject: MPSProject,
        ref: String,
        accept: (SNode) -> Boolean = { true },
    ): SNode? =
        findStructureDeclarationInModules(ref, mpsProject.projectModulesWithGenerators) { root ->
            accept(root) && root.model?.let { isModelInSelectedProject(mpsProject, it) } == true
        } ?: findStructureDeclarationInModules(ref, nameLookupModules(mpsProject.repository), accept)

    private fun findStructureDeclarationInModules(
        ref: String,
        modules: Iterable<SModule>,
        accept: (SNode) -> Boolean,
    ): SNode? {
        if (ref.contains(".")) {
            val lastDot = ref.lastIndexOf(".")
            val possibleModelName = ref.substring(0, lastDot)
            val rootName = ref.substring(lastDot + 1)
            for (module in modules) {
                for (model in module.models) {
                    if (model.name.longName != possibleModelName &&
                        model.name.longName != "$possibleModelName.structure"
                    ) continue
                    model.rootNodes.firstOrNull { it.name == rootName && accept(it) }?.let { return it }
                }
            }
        }

        for (module in modules) {
            if (module !is Language) continue
            for (model in module.models) {
                if (!model.name.longName.endsWith(".structure")) continue
                model.rootNodes.firstOrNull { it.name == ref && accept(it) }?.let { return it }
            }
        }

        return null
    }

    protected fun isConceptDeclaration(node: SNode): Boolean =
        node.concept.isSubConceptOf(SNodeUtil.concept_AbstractConceptDeclaration)

    /**
     * [repository]'s modules for a lookup by name. Transient modules are skipped: a make that kept its transient models
     * publishes copies under the original long names (`foo.structure@1_0`), and a bare name must never bind to a copy the
     * next make discards. Transient models are addressed by reference only.
     */
    protected fun nameLookupModules(repository: SRepository): List<SModule> =
        repository.modules.filterNot { it is TransientSModule }

    protected fun resolveModel(repository: SRepository, modelReference: String): SModel? {
        completeNamelessModelReference(repository, modelReference)?.let { completed ->
            return if (completed.isNode) null else resolveModel(repository, completed.text)
        }
        // 1. Try as a model reference
        try {
            val ref = withoutInvalidModule(PersistenceFacade.getInstance().createModelReference(modelReference))
            ref.resolve(repository)?.let { return it }
        } catch (e: Exception) {
            rethrowIfCancellation(e)
        }

        // 2. Try searching by name. A bare name matches a model only by its full value (stereotype
        // included) or when the model has no stereotype. The loose longName match is intentionally
        // not applied to stereotyped models: a deployed language ships a generated `<lang>@descriptor`
        // model whose longName equals the language name, which would otherwise shadow the same-named
        // Language module whenever a name is resolved (e.g. get_project_structure startingPoint).
        for (module in nameLookupModules(repository)) {
            for (model in module.models) {
                if (modelNameMatches(model, modelReference)) {
                    return model
                }
            }
        }
        return null
    }

    /**
     * Whether [modelReference] addresses [model] by name. Matches the model's full value (which
     * includes any stereotype, e.g. `foo.bar@tests`) or its bare longName, but the bare longName
     * only matches a model with no stereotype — a stereotyped model must be addressed by full value.
     */
    private fun modelNameMatches(model: SModel, modelReference: String): Boolean =
        model.name.value == modelReference ||
            (model.name.longName == modelReference && model.name.stereotype.isEmpty())

    protected fun resolveModel(mpsProject: MPSProject, modelReference: String, projectOnly: Boolean = true): SModel? {
        completeNamelessModelReference(mpsProject.repository, modelReference)?.let { completed ->
            return if (completed.isNode) null else resolveModel(mpsProject, completed.text, projectOnly)
        }
        // 1. Try as a model reference
        try {
            val ref = withoutInvalidModule(PersistenceFacade.getInstance().createModelReference(modelReference))
            val resolved = ref.resolve(mpsProject.repository)
            if (resolved != null && (!projectOnly || isModelInSelectedProject(mpsProject, resolved))) {
                return resolved
            }
        } catch (e: Exception) {
            rethrowIfCancellation(e)
        }

        // 2. Try searching by name, project first by default. See modelNameMatches: a stereotyped
        // model (e.g. a deployed language's `<lang>@descriptor`) is only matched by its full value,
        // so a bare language name falls through to the same-named Language module instead.
        val modulesToSearch = if (projectOnly) mpsProject.projectModulesWithGenerators else nameLookupModules(mpsProject.repository)
        for (module in modulesToSearch) {
            for (model in module.models) {
                if (modelNameMatches(model, modelReference)) {
                    return model
                }
            }
        }
        return null
    }

    protected fun resolveModelPreferringProject(mpsProject: MPSProject, modelReference: String): SModel? =
        resolveModel(mpsProject, modelReference, projectOnly = true)
            ?: resolveModel(mpsProject.repository, modelReference)

    /** The model a persistent [modelReference] resolves to in the project's repository; null for a bare name. */
    protected fun resolveModelByReference(mpsProject: MPSProject, modelReference: String): SModel? =
        try {
            withoutInvalidModule(PersistenceFacade.getInstance().createModelReference(modelReference)).resolve(mpsProject.repository)
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            null
        }

    /**
     * Every model of the repository a bare [name] addresses (by the rules of [modelNameMatches]), the project's included.
     * Unlike [resolveModelPreferringProject], which returns the first match, this lets a caller notice that a name is
     * ambiguous: a Java stub package such as `jetbrains.mps.smodel.language@java_stub` is a model of every module whose
     * jars contain that package.
     */
    protected fun modelsNamed(mpsProject: MPSProject, name: String): List<SModel> =
        nameLookupModules(mpsProject.repository).flatMap { module -> module.models.filter { modelNameMatches(it, name) } }
            .distinctBy { it.reference }

    /** Whether a bare [name] addresses the model [ref] points to, by the rules of [modelNameMatches]. */
    protected fun modelReferenceNamed(ref: SModelReference, name: String): Boolean =
        ref.name.value == name || (ref.name.longName == name && ref.name.stereotype.isEmpty())

    /**
     * [text] as `r:<uuid>` or `r:<uuid>/<node-id>` without the `(model name)` part that
     * `PersistenceFacade` requires ("Incomplete model reference"), completed with the reference of
     * the model that has that globally unique id: `r:<uuid>(<model>)` or `r:<uuid>(<model>)/<node-id>`,
     * without a module part (an `r:` id is globally unique, see [withoutInvalidModule]). The uuid
     * alone names the model, so the completed form addresses what the caller meant (D271). Null for
     * any other shape and when no model of [repository] has that id. Run in a read action.
     */
    protected fun completeNamelessModelReference(repository: SRepository, text: String): NamelessCompletion? {
        val match = NAMELESS_MODEL_REFERENCE.matchEntire(text.trim()) ?: return null
        val modelId = try {
            PersistenceFacade.getInstance().createModelId(match.groupValues[1])
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            return null
        }
        val model = repository.getModel(modelId) ?: return null
        val facade = PersistenceFacade.getInstance()
        val modelRef = facade.asString(facade.createModelReference(null, model.reference.modelId, model.name))
        val nodePart = match.groups[2]?.value
        return NamelessCompletion(if (nodePart != null) "$modelRef/$nodePart" else modelRef, isNode = nodePart != null)
    }

    /** [completeNamelessModelReference]'s result: the completed [text], a node reference when [isNode], else a model reference. */
    protected class NamelessCompletion(val text: String, val isNode: Boolean)

    /**
     * For a model name or node reference that resolved to nothing, a sentence naming what the
     * caller most likely meant, or "" (D271). A bare name without its stereotype gets the
     * stereotyped models it could mean: `a.b.generator.templates` is `a.b.generator.templates@generator`,
     * and `a.b.tests` (the stereotype written as a name segment) is `a.b@tests`. Not resolved
     * silently: a deployed language's `<lang>@descriptor` model would then shadow the language
     * module of that name (see [modelNameMatches]). Project models are offered before the rest.
     */
    protected fun referenceNearMissHint(mpsProject: MPSProject, text: String): String {
        val name = text.trim()
        if (name.isEmpty() || name.startsWith("r:") || name.startsWith("i:") || name.contains('(') || name.contains('@')) return ""
        fun candidatesIn(modules: Iterable<SModule>): List<String> = modules.flatMap { it.models }.filter { model ->
            val modelName = model.name
            modelName.stereotype.isNotEmpty() && (
                (modelName.longName == name && modelName.stereotype !in GENERATED_STEREOTYPES) ||
                    (name.contains('.') && modelName.value == name.substringBeforeLast('.') + "@" + name.substringAfterLast('.'))
                )
        }.map { it.name.value }.distinct()
        val candidates = candidatesIn(mpsProject.projectModulesWithGenerators)
            .ifEmpty { candidatesIn(nameLookupModules(mpsProject.repository)) }
        if (candidates.isEmpty()) return ""
        val shown = candidates.take(5).joinToString(", ") { "'$it'" }
        return " A stereotyped model is addressed by its full name, stereotype included: did you mean $shown?"
    }

    protected fun resolveModule(repository: SRepository, moduleRef: String): SModule? {
        // 1. Try as a module reference
        try {
            val ref = PersistenceFacade.getInstance().createModuleReference(moduleRef)
            ref.resolve(repository)?.let { return it }
        } catch (e: Exception) {
            rethrowIfCancellation(e)
        }

        // 2. Try searching by name
        for (module in nameLookupModules(repository)) {
            if (module.moduleName == moduleRef) {
                return module
            }
        }
        return null
    }

    protected fun resolveModule(mpsProject: MPSProject, moduleRef: String, projectOnly: Boolean = true): SModule? {
        // 1. Try as a module reference
        try {
            val ref = PersistenceFacade.getInstance().createModuleReference(moduleRef)
            val resolved = ref.resolve(mpsProject.repository)
            if (resolved != null) {
                if (!projectOnly || isModuleInSelectedProject(mpsProject, resolved)) {
                    return resolved
                }
            }
        } catch (e: Exception) {
            rethrowIfCancellation(e)
        }

        // 2. Try searching by name
        val modulesToSearch = if (projectOnly) mpsProject.projectModulesWithGenerators else nameLookupModules(mpsProject.repository)
        for (module in modulesToSearch) {
            if (module.moduleName == moduleRef) {
                return module
            }
        }
        return null
    }

    protected fun resolveModulePreferringProject(mpsProject: MPSProject, moduleRef: String): SModule? =
        resolveModule(mpsProject, moduleRef, projectOnly = true)
            ?: resolveModule(mpsProject.repository, moduleRef)

    // Expands each Language module by also including its owned generators. DevKit and Solution
    // modules are passed through unchanged because they do not own generators.
    protected fun expandModules(modules: Collection<SModule>): Set<SModule> {
        val result = mutableSetOf<SModule>()
        for (module in modules) {
            result.add(module)
            if (module is Language) {
                result.addAll(module.ownedGenerators)
            }
        }
        return result
    }

    protected fun isRootable(concept: SAbstractConcept, repository: SRepository): Boolean {
        if (concept is SConcept && concept.isRootable) return true

        // Fallback for uncompiled concepts
        val conceptRef = PersistenceFacade.getInstance().asString(concept)
        val declarationNode = resolveConceptNode(repository, conceptRef)
        if (declarationNode != null) {
            val rootableProp =
                MetaAdapterFactory.getProperty(0xc72da2b97cce4447uL.toLong(), 0x8389f407dc1158b7uL.toLong(), 0xf979ba0450L, 0xff49c1d648L, "rootable")
            return "true" == declarationNode.getProperty(rootableProp)
        }
        return false
    }

    protected fun resolveLanguage(repository: SRepository, languageRef: String): SLanguage? {
        // A well-formed `l:` string is only a parse, not proof the language exists: accept it only when
        // its id is owned by a deployed runtime or a loaded Language module, and return that language.
        if (languageRef.startsWith("l:")) {
            return parseLanguageId(languageRef)?.let { languageForId(repository, it) }
        }
        val allLanguages = LanguageRegistry.getInstance(repository).allLanguages
        return allLanguages.find { it.qualifiedName == languageRef }
    }

    /**
     * Returns the language that owns [id]: the deployed runtime's identity, or, for a language that was
     * never built, the adapter of its loaded `Language` module. Null when neither exists.
     */
    protected fun languageForId(repository: SRepository, id: SLanguageId): SLanguage? {
        LanguageRegistry.getInstance(repository).getLanguage(id)?.let { return it.identity }
        val module = repository.getModule(ModuleId.regular(id.idValue)) as? Language ?: return null
        return MetaAdapterByDeclaration.getLanguage(module)
    }

    /**
     * Reads the uuid out of an `l:<uuid>:<name>` string without deserializing it:
     * [PersistenceFacade.createLanguage] would cache an adapter under the caller's name.
     */
    private fun parseLanguageId(languageRef: String): SLanguageId? {
        val parts = languageRef.removePrefix("l:").split(':')
        if (parts.size != 2 || parts[1].isEmpty()) return null
        return try {
            SLanguageId.deserialize(parts[0])
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    /**
     * [languageRef] as a language: an `l:` reference by its id ([resolveLanguage]); a plain name
     * first as a `Language` module of the selected project, then as a registered language, then as
     * any `Language` module in the repository — so another open project's language resolves even
     * when it was never built (D130), the selected project's preferred when names collide. Read-only:
     * callers that mutate a module resolve it with the project-only module helpers.
     */
    protected fun resolveLanguagePreferringProject(mpsProject: MPSProject, languageRef: String): SLanguage? {
        if (languageRef.startsWith("l:")) {
            return resolveLanguage(mpsProject.repository, languageRef)
        }
        (resolveModule(mpsProject, languageRef, projectOnly = true) as? Language)?.let {
            return MetaAdapterByDeclaration.getLanguage(it)
        }
        resolveLanguage(mpsProject.repository, languageRef)?.let { return it }
        return nameLookupModules(mpsProject.repository)
            .filterIsInstance<Language>()
            .filter { it.moduleName == languageRef }
            .minByOrNull { it.moduleReference.moduleId.toString() }
            ?.let { MetaAdapterByDeclaration.getLanguage(it) }
    }

    /**
     * The `Language` module that defines [language], wherever it is registered (the selected
     * project, another open project or a library); null for a runtime-only language. Read-only.
     */
    protected fun languageModuleOf(repository: SRepository, language: SLanguage): Language? =
        repository.getModule(ModuleId.regular(MetaIdHelper.getLanguage(language).idValue)) as? Language

    protected fun resolveNodeReference(repository: SRepository, nodeRefStr: String): SNodeReference? {
        if (nodeRefStr.startsWith("c:")) {
            throw McpInvalidReferenceException("Expected a node reference (r:... or i:...), but a concept reference was provided: $nodeRefStr")
        }
        completeNamelessModelReference(repository, nodeRefStr)?.let { completed ->
            return if (completed.isNode) resolveNodeReference(repository, completed.text) else null
        }
        val facade = PersistenceFacade.getInstance()
        try {
            return withoutInvalidModule(facade.createNodeReference(nodeRefStr))
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            // Try searching by name (root nodes)
            // Support "ModelName.RootName" format
            if (nodeRefStr.contains(".")) {
                val lastDot = nodeRefStr.lastIndexOf(".")
                val modelName = nodeRefStr.substring(0, lastDot)
                val rootName = nodeRefStr.substring(lastDot + 1)
                for (module in nameLookupModules(repository)) {
                    for (model in module.models) {
                        if (model.name.longName == modelName || model.name.value == modelName) {
                            for (root in model.rootNodes) {
                                if (root.name == rootName) return root.reference
                            }
                        }
                    }
                }
            }

            for (module in nameLookupModules(repository)) {
                for (model in module.models) {
                    for (root in model.rootNodes) {
                        if (root.name == nodeRefStr) {
                            return root.reference
                        }
                    }
                }
            }
        }
        return null
    }

    protected fun resolveNodeReference(mpsProject: MPSProject, nodeRefStr: String): SNodeReference? {
        if (nodeRefStr.startsWith("c:")) {
            throw McpInvalidReferenceException("Expected a node reference (r:... or i:...), but a concept reference was provided: $nodeRefStr")
        }
        val repository = mpsProject.repository
        completeNamelessModelReference(repository, nodeRefStr)?.let { completed ->
            return if (completed.isNode) resolveNodeReference(mpsProject, completed.text) else null
        }
        val facade = PersistenceFacade.getInstance()
        try {
            val ref = withoutInvalidModule(facade.createNodeReference(nodeRefStr))
            val node = ref.resolve(repository)
            if (node != null && node.model?.let { isModelInSelectedProject(mpsProject, it) } == true) {
                return node.reference
            }
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            // Try searching by name (root nodes)
            // Support "ModelName.RootName" format
            if (nodeRefStr.contains(".")) {
                val lastDot = nodeRefStr.lastIndexOf(".")
                val modelName = nodeRefStr.substring(0, lastDot)
                val rootName = nodeRefStr.substring(lastDot + 1)
                for (module in mpsProject.projectModulesWithGenerators) {
                    for (model in module.models) {
                        if (model.name.longName == modelName || model.name.value == modelName) {
                            for (root in model.rootNodes) {
                                if (root.name == rootName) return root.reference
                            }
                        }
                    }
                }
            }

            for (module in mpsProject.projectModulesWithGenerators) {
                for (model in module.models) {
                    for (root in model.rootNodes) {
                        if (root.name == nodeRefStr) {
                            return root.reference
                        }
                    }
                }
            }
        }
        return null
    }

    protected fun resolveNodeReferencePreferringProject(mpsProject: MPSProject, nodeRefStr: String): SNodeReference? =
        resolveNodeReference(mpsProject, nodeRefStr)
            ?: resolveNodeReference(mpsProject.repository, nodeRefStr)

    protected fun containmentLinkInfoJson(link: SContainmentLink, repository: SRepository?): String {
        return containmentLinkInfoJsonObject(link, repository, includeDeprecated = true).toString()
    }

    protected fun containmentLinkInfoJsonObject(
        link: SContainmentLink,
        repository: SRepository?,
        includeDeprecated: Boolean = true,
        currentProject: MPSProject? = null,
        cache: ProjectMembershipCache? = null
    ): JsonObject {
        val declarationNode = if (repository != null) link.sourceNode?.resolve(repository) else null
        val obj = JsonObject()
        obj.addProperty("role", link.name)
        obj.addProperty("type", link.targetConcept.name)
        obj.addProperty("typeReference", PersistenceFacade.getInstance().asString(link.targetConcept))
        obj.addProperty("cardinality", getCardinality(link))
        obj.addProperty("doc", getDoc(declarationNode))
        if (repository != null) {
            addContainingProjectIfForeign(obj, currentProject, link.targetConcept, repository, "type", cache)
        }
        if (includeDeprecated) {
            obj.addProperty("deprecated", getDeprecationInfo(declarationNode))
        }
        return obj
    }

    protected fun conceptInfoJson(concept: SAbstractConcept, repository: SRepository, currentProject: MPSProject? = null, cache: ProjectMembershipCache? = null): String {
        return conceptInfoJsonObject(concept, repository, currentProject, cache).toString()
    }

    protected fun conceptInfoJsonObject(
        concept: SAbstractConcept,
        repository: SRepository,
        currentProject: MPSProject? = null,
        cache: ProjectMembershipCache? = null,
        markReadiness: Boolean = true
    ): JsonObject {
        val facade = PersistenceFacade.getInstance()
        val c = cache ?: ProjectMembershipCache(currentProject)
        val name = concept.name
        val qualifiedName = structureQualifiedName(concept)
        val conceptAlias = concept.conceptAlias
        val conceptReference = facade.asString(concept)
        val languageReference = facade.asString(concept.language)
        val superConcept = concept.superConcept?.let { facade.asString(it) } ?: ""
        val sourceNode = concept.sourceNode?.let { facade.asString(it) } ?: ""
        val isAbstract = concept.isAbstract
        val isInterfaceConcept = concept is SInterfaceConcept
        val isRootable = isRootable(concept, repository)
        val declarationNode = concept.sourceNode?.resolve(repository)
        val virtualFolder = declarationNode?.getProperty(SNodeUtil.property_BaseConcept_virtualPackage) ?: ""
        val shortDescription = concept.shortDescription
        val doc = getDoc(declarationNode)
        val deprecated = getDeprecationInfo(declarationNode)
        val superInterfaces = JsonArray()
        val superInterfaceDetails = JsonArray()
        for (superInterface in concept.superInterfaces) {
            val superInterfaceRef = facade.asString(superInterface)
            superInterfaces.add(superInterfaceRef)
            val superInterfaceObj = namedReferenceJsonObject(superInterface.name, superInterfaceRef)
            addContainingProjectIfForeign(superInterfaceObj, currentProject, superInterface, repository, cache = c)
            superInterfaceDetails.add(superInterfaceObj)
        }

        val obj = JsonObject()
        obj.addProperty("name", name)
        obj.addProperty("qualifiedName", qualifiedName)
        obj.addProperty("conceptAlias", conceptAlias)
        obj.addProperty("shortDescription", shortDescription)
        addDocAndDeprecated(obj, doc, deprecated)
        obj.addProperty("conceptReference", conceptReference)
        obj.addProperty("languageReference", languageReference)
        obj.addProperty("superConcept", superConcept)
        concept.superConcept?.let { addContainingProjectIfForeign(obj, currentProject, it, repository, "superConcept", c) }
        obj.add("superInterfaces", superInterfaces)
        obj.add("superInterfaceDetails", superInterfaceDetails)
        obj.addProperty("sourceNode", sourceNode)
        obj.addProperty("isAbstract", isAbstract)
        obj.addProperty("isInterfaceConcept", isInterfaceConcept)
        obj.addProperty("isRootable", isRootable)
        obj.addProperty("virtualFolder", virtualFolder)
        obj.addProperty("present", true)
        addContainingProjectIfForeign(obj, currentProject, concept, repository, cache = c)
        // A concept the runtime cannot serve must not pose as a healthy one (D112); callers that
        // classified the concept already pass markReadiness = false.
        if (markReadiness && currentProject != null) addHollowDescriptorMarker(obj, concept, currentProject)
        return obj
    }

    /** Marks [obj] when the runtime cannot serve [concept] (see [LanguageReadiness.recordMarkers]). */
    protected fun addHollowDescriptorMarker(obj: JsonObject, concept: SAbstractConcept, currentProject: MPSProject) {
        val readiness = readinessOf(concept, currentProject)
        if (readiness is ConceptReadiness.NotBuilt && readiness !is ConceptReadiness.NotBuilt.Stale) {
            for ((key, value) in LanguageReadiness.recordMarkers(readiness, fromDeclaration = false)) obj.addProperty(key, value as String)
        }
    }

    /**
     * Ground-truth post-make verification for freshly created concepts.
     *
     * The event-level reload latch in [performMake] only proves that *a* language reload
     * fired. For a brand-new, never-before-deployed language that latch is vacuous: the
     * explicit `ClassLoaderManager.reload` produces an empty module-watcher diff, so
     * `LanguageRegistry.onLoaded` never re-creates the runtime (it skips an already-present
     * `SLanguageId`), yet `performMake` still counts the latch down and reports
     * `runtimeReady = true`. The descriptor read back is then hollow.
     *
     * Rather than trust the latch, this reads each created concept's runtime descriptor
     * straight out of [LanguageRegistry] and asks whether it actually materialized. This is
     * the authoritative readiness signal for `CREATE_CONCEPTS make:true`.
     *
     * @param conceptDeclRefs node references (`r:...`) of the created concept *declaration*
     *   nodes, as collected in `createdReferences`.
     * @return the names (or, when a name is unavailable, the refs) of concepts the runtime still
     *   cannot serve ([LanguageReadiness]: no runtime, or the concept is not in it). An empty list
     *   means every created concept is consistently readable. Must be called inside a read action.
     */
    protected fun hollowRuntimeConcepts(mpsProject: MPSProject, conceptDeclRefs: Collection<String>): List<String> {
        if (conceptDeclRefs.isEmpty()) return emptyList()
        val repository = mpsProject.repository
        refreshRegistries(repository)
        val facade = PersistenceFacade.getInstance()
        val notServed = mutableListOf<String>()
        for (ref in conceptDeclRefs) {
            val declNode = try {
                facade.createNodeReference(ref)?.resolve(repository)
            } catch (e: Exception) {
                rethrowIfCancellation(e)
                null
            }
            if (declNode == null) {
                // The declaration node we just created no longer resolves — treat as not-ready.
                notServed.add(ref)
                continue
            }
            val concept = MetaAdapterByDeclaration.getConcept(declNode)
            if (concept == null || LanguageReadiness.ofIgnoringStaleness(concept, declNode, mpsProject) !is ConceptReadiness.Ready) {
                notServed.add(declNode.name ?: ref)
            }
        }
        return notServed
    }

    /**
     * Sealed result so the caller can distinguish "no usable runtime at all" from
     * "runtime loaded but source model has unbuilt changes" — different recovery
     * stories deserve different error wording.
     */
    internal sealed class ScaffoldingStaleness {
        data object Fresh : ScaffoldingStaleness()
        data class Stale(val reason: String, val recoveryHint: String) : ScaffoldingStaleness()
    }

    /**
     * Coarser-but-canonical staleness gate for scaffold-editor.
     *
     * Tradeoff vs. per-concept structural comparison: when the structure model is
     * dirty for *any* reason, every concept in it is flagged. The false positive
     * costs at most one extra rebuild of the structure aspect, which is idempotent
     * and what the user would have to do anyway. In return we delegate to MPS's
     * own `ModelGenerationStatusManager.generationRequired`, the same predicate the
     * project view's "outdated" indicator uses, and we automatically cover every
     * concept-declaration change kind (cardinality, target concept, abstract,
     * alias, ConceptKind, behavior/constraints/...) without metamodel-specific code.
     *
     * Known limitation: cross-model dependencies are not tracked. Editing language Y's
     * concept does not dirty language X's structure model even when X references Y.
     */
    internal fun checkScaffoldingStaleness(
        concept: SAbstractConcept,
        project: MPSProject,
    ): ScaffoldingStaleness = when (val readiness = readinessOf(concept, project)) {
        ConceptReadiness.Ready -> ScaffoldingStaleness.Fresh
        ConceptReadiness.Undeclared -> ScaffoldingStaleness.Stale(
            reason = "concept '${structureQualifiedName(concept)}' is unknown to the runtime and not declared in any structure model",
            recoveryHint = "Check the concept reference. For a concept of an unbuilt language: $DESCRIPTOR_REBUILD_INSTRUCTION_HOLLOW",
        )
        is ConceptReadiness.NotBuilt.Stale -> ScaffoldingStaleness.Stale(
            reason = LanguageReadiness.describe(readiness),
            recoveryHint = DESCRIPTOR_REBUILD_INSTRUCTION,
        )
        is ConceptReadiness.NotBuilt -> ScaffoldingStaleness.Stale(
            reason = LanguageReadiness.describe(readiness),
            recoveryHint = DESCRIPTOR_REBUILD_INSTRUCTION_HOLLOW,
        )
    }

    protected fun saveToTempFile(json: String): File {
        val response = okJson(json)
        val prettyResponse = try {
            val jsonElement = JsonParser.parseString(response)
            PRETTY_GSON.toJson(jsonElement)
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            response
        }
        val tempFile = File.createTempFile(TEMP_JSON_PREFIX, TEMP_JSON_SUFFIX)
        tempFile.deleteOnExit()
        try {
            tempFile.writeText(prettyResponse, Charsets.UTF_8)
        } catch (e: Throwable) {
            try {
                tempFile.delete()
            } catch (suppressed: Throwable) {
                e.addSuppressed(suppressed)
            }
            throw e
        }
        createdTempJsonFiles.add(tempFile.canonicalPath)
        return tempFile
    }

    /**
     * Reads a parameter that conventionally holds a string (a stringified JSON blob, or a path
     * to a JSON file consumed by [readJsonOrFile]). Some callers send the value as an inline
     * `JsonObject`/`JsonArray` instead of a string; accept both shapes by serializing inline
     * structures back to a JSON string. Returns `null` for missing or `null` values, and
     * throws [McpInvalidRequestException] for unsupported shapes (e.g., a non-string primitive).
     */
    protected fun readStringOrInlineJsonParam(params: JsonObject, name: String): String? {
        val element = params.get(name) ?: return null
        if (element.isJsonNull) return null
        if (element.isJsonPrimitive) {
            val prim = element.asJsonPrimitive
            if (prim.isString) return prim.asString
            throw McpInvalidRequestException(
                "Parameter '$name' must be a string (file path or stringified JSON) or an inline JSON object/array; got ${prim}"
            )
        }
        if (element.isJsonObject || element.isJsonArray) return element.toString()
        throw McpInvalidRequestException("Parameter '$name' has unsupported JSON shape")
    }

    protected fun readJsonOrFile(jsonOrPath: String?, dryRun: Boolean = false): String? {
        if (jsonOrPath == null) return null
        val trimmed = jsonOrPath.trim()
        // Agents that read "childJson = null deletes the child" in the docs tend to send the
        // 4-character string instead of an absent argument; say how to express the null here.
        // Kept generic: this helper also serves required parameters (conceptsJson, valuesJson),
        // where a null means nothing and omitting it is reported as a missing parameter instead.
        if (trimmed.equals("null", ignoreCase = true)) {
            throw McpInvalidRequestException(
                "Input is the string '$jsonOrPath', not a JSON object/array or a file path. " +
                        "Where a null is meaningful for this parameter, express it by omitting the " +
                        "parameter entirely or sending an unquoted JSON null."
            )
        }
        if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            if (jsonOrPath.length > MAX_INLINE_JSON_CHARS) {
                throw McpInvalidRequestException(
                    "Direct JSON input is too large (${jsonOrPath.length} chars). " +
                            "To prevent MCP truncation errors, please save the JSON to a temporary file and pass the absolute path instead. " +
                            "The limit for direct JSON is $MAX_INLINE_JSON_CHARS characters."
                )
            }
            return jsonOrPath
        }
        val resolvedPath = expandLeadingTempEnv(trimmed)
        val file = File(resolvedPath)
        if (!file.exists()) {
            forgetCreatedTempFile(file)
            val resolvedNote = if (resolvedPath != trimmed) " (resolved to '$resolvedPath')" else ""
            throw McpInvalidRequestException(
                "Input is neither a valid JSON object/array nor an existing file path: '$jsonOrPath'$resolvedNote"
            )
        }
        if (!file.isFile) {
            throw McpInvalidRequestException("Input path is not a regular file: '$jsonOrPath'")
        }
        // Path-traversal guard: only allow files inside the system temp directory
        // (java.io.tmpdir, $TMPDIR/%TEMP%/%TMP%, and on macOS the /tmp alias).
        // Callers are expected to write JSON to a temp file and pass the absolute path; accepting
        // arbitrary paths would let the AI read any file the MPS process can access (e.g. SSH keys).
        // TODO: also allow paths inside the project root once the project root is threaded through here.
        val canonicalFile = try { file.canonicalFile } catch (e: Exception) {
            throw McpInvalidRequestException("Cannot resolve file path '$jsonOrPath': ${e.message}")
        }
        val allowedTempDirs = allowedTempDirectories()
        if (allowedTempDirs.isNotEmpty() && allowedTempDirs.none { FileUtil.isAncestor(it, canonicalFile, false) }) {
            val accepted = allowedTempDirs.joinToString(", or ") { it.path }
                .ifBlank { System.getProperty("java.io.tmpdir") ?: "." }
            throw McpInvalidRequestException(
                "Input file path '$jsonOrPath' is not inside the system temp directory. " +
                        "It must be inside the system temp directory $accepted " +
                        "(\$TMPDIR on macOS/Linux, %TEMP% on Windows). " +
                        "Or send the JSON inline (up to $MAX_INLINE_JSON_CHARS characters)."
            )
        }
        val sizeBytes = file.length()
        if (sizeBytes > MAX_INPUT_FILE_SIZE_BYTES) {
            throw McpInvalidRequestException(
                "Input file is too large ($sizeBytes bytes); the limit is $MAX_INPUT_FILE_SIZE_BYTES bytes (10 MB)."
            )
        }
        val content = file.readText(Charsets.UTF_8)
        if (!dryRun) {
            deleteCreatedTempFile(file)
        }
        return content
    }

    private fun deleteCreatedTempFile(file: File) {
        val canonicalFile = try {
            file.canonicalFile
        } catch (e: Exception) {
            logger.warn("Failed to resolve JSON input file path for cleanup", e)
            return
        }
        val canonicalPath = canonicalFile.path
        if (!createdTempJsonFiles.contains(canonicalPath)) return
        if (!isDefaultTempJsonFile(canonicalFile)) return

        try {
            if (!canonicalFile.delete() && canonicalFile.exists()) {
                logger.warn("Failed to delete temporary JSON file: $canonicalPath")
            }
        } catch (e: Exception) {
            logger.warn("Failed to delete temporary JSON file: $canonicalPath", e)
        } finally {
            createdTempJsonFiles.remove(canonicalPath)
        }
    }

    private fun isDefaultTempJsonFile(file: File): Boolean {
        val tempDir = try {
            File(System.getProperty("java.io.tmpdir")).canonicalFile
        } catch (e: Exception) {
            logger.warn("Failed to resolve default temporary directory", e)
            return false
        }
        // canonicalFile.parentFile is canonical too, so this comparison does not depend on path spelling.
        return FileUtil.filesEqual(file.parentFile, tempDir) &&
                file.name.startsWith(TEMP_JSON_PREFIX) &&
                file.name.endsWith(TEMP_JSON_SUFFIX)
    }

    private fun forgetCreatedTempFile(file: File) {
        try {
            createdTempJsonFiles.remove(file.canonicalPath)
        } catch (e: Exception) {
            logger.warn("Failed to resolve JSON input file path for cleanup", e)
        }
    }

    /**
     * Expands a leading `$TMPDIR` / `${TMPDIR}` / `$TEMP` / `$TMP` or `%TEMP%` / `%TMP%` / `%TMPDIR%`
     * (the `%…%` form is matched case-insensitively). Unknown or non-leading variables are left
     * untouched so `$HOME` cannot escape the temp-dir guard.
     */
    private fun expandLeadingTempEnv(path: String): String {
        val unixNames = arrayOf("TMPDIR", "TEMP", "TMP")
        if (path.startsWith("$")) {
            for (name in unixNames) {
                val braced = "\${$name}"
                if (isLeadingTempToken(path, braced)) {
                    return joinTempPath(resolveTempEnv(name), path.substring(braced.length))
                }
            }
            for (name in unixNames) {
                val plain = "\$$name"
                if (isLeadingTempToken(path, plain)) {
                    return joinTempPath(resolveTempEnv(name), path.substring(plain.length))
                }
            }
        }
        if (path.startsWith("%")) {
            val end = path.indexOf('%', 1)
            if (end > 1) {
                val name = path.substring(1, end)
                val canonical = unixNames.firstOrNull { it.equals(name, ignoreCase = true) }
                if (canonical != null) {
                    val token = path.substring(0, end + 1)
                    if (isLeadingTempToken(path, token)) {
                        return joinTempPath(resolveTempEnv(canonical), path.substring(token.length))
                    }
                }
            }
        }
        return path
    }

    private fun joinTempPath(base: String, rest: String): String {
        if (rest.isEmpty()) return base
        val baseEnds = base.endsWith('/') || base.endsWith('\\')
        val restStarts = rest.startsWith('/') || rest.startsWith('\\')
        return if (baseEnds && restStarts) base + rest.substring(1) else base + rest
    }

    private fun isLeadingTempToken(path: String, token: String): Boolean {
        if (path.length < token.length || !path.startsWith(token)) return false
        if (path.length == token.length) return true
        val next = path[token.length]
        return next == '/' || next == '\\'
    }

    private fun resolveTempEnv(name: String): String {
        val env = System.getenv(name)
        return if (!env.isNullOrBlank()) env else System.getProperty("java.io.tmpdir", "")
    }

    private fun allowedTempDirectories(): List<File> {
        val dirs = linkedSetOf<File>()
        fun addDir(path: String?) {
            if (path.isNullOrBlank()) return
            try {
                val canonical = File(path).canonicalFile
                if (canonical.isDirectory) {
                    dirs.add(canonical)
                }
            } catch (_: Exception) {
            }
        }
        addDir(System.getProperty("java.io.tmpdir"))
        addDir(System.getenv("TMPDIR"))
        addDir(System.getenv("TEMP"))
        addDir(System.getenv("TMP"))
        if (SystemInfo.isMac) {
            addDir("/tmp")
            addDir("/private/tmp")
        }
        return dirs.toList()
    }

    /**
     * Detailed message from the make operation.
     */
    data class MakeMessage(val kind: String, val text: String)

    /**
     * Result of a make operation.
     *
     * `runtimeReady` answers: "can the caller trust the language runtime descriptors for the
     * targets it asked us to build?". True only when the post-make `ClassLoaderManager.reload`
     * was confirmed (listener latch fired, or no language modules to track). False on every
     * path where that confirmation did not happen — build failures, unhandled exceptions, and
     * latch timeout. Callers consuming freshly built concepts should branch on `runtimeReady`.
     *
     * Exception: the "Nothing to make" path returns `success=true, runtimeReady=true` — nothing
     * changed, so the runtime is unchanged-therefore-ready. Callers distinguishing no-op from
     * successful build should also inspect [message].
     *
     * `migrationsPending` is the number of pending module and project migrations of the project
     * (descriptor version updates are not counted), set only after a successful make that built a
     * language and reloaded its runtime (a rebuilt language is what makes a new migration script
     * visible). Null otherwise, or when the count could not be computed.
     */
    data class MakeResult(
        val success: Boolean,
        val message: String,
        val details: List<MakeMessage> = emptyList(),
        val runtimeReady: Boolean = true,
        val migrationsPending: Int? = null,
        val transientModels: TransientModelsReport? = null,
    )

    /**
     * Transient models around a make that ran. `droppedPrevious` is sampled before the make (the
     * `checkpoints` module, which a make keeps, is not counted), so a make failing before the facet's
     * `configure` step may overstate it.
     */
    data class TransientModelsReport(
        val saved: Boolean,
        val droppedPrevious: Boolean,
        val modules: List<TransientModuleInfo>,
        val traceAvailableFor: List<String>,
    )

    data class TransientModuleInfo(val module: String, val reference: String, val models: Int)

    /**
     * Snapshot of state collected inside the model read action and consumed by [performMake] after
     * the suspending call returns. Bundling all values in a `val` payload avoids `var` capture
     * across coroutine context boundaries.
     */
    private data class MakePreparation(
        val resourcesList: List<IResource>,
        val session: MakeSession,
        val targetLanguageIds: Set<SLanguageId>,
        val targetLanguageModuleRefs: Set<SModuleReference>,
        val targetLanguageNamespaces: Set<String>,
        val inputModels: List<SModelReference>,
        val transientsPresent: Boolean,
        /** Generator modules in this make (requested, or owned by a requested language); reloaded with the languages. */
        val generatorModuleRefs: Set<SModuleReference>,
        /** True when at least one generatable model or `Compile.MPS` module was supplied. */
        val hasAnyCandidates: Boolean,
        /** Editable `Compile.MPS` modules in `expandedModules` that have no models in [resourcesList] (`rebuild == false`). */
        val cleanModelCompileCandidates: Set<SModuleReference>,
        /** Subset of [cleanModelCompileCandidates] with no transitive dependency/used-language edge into [resourcesList] modules. */
        val preMakeCompileCandidates: Set<SModuleReference>,
        /** Disjoint complement `[cleanModelCompileCandidates] - [preMakeCompileCandidates]`, compiled after `MakeSession`. */
        val postMakeCompileCandidates: Set<SModuleReference>,
        /** Languages/generators in [preMakeCompileCandidates] whose on-disk classes must be reloaded before `MakeSession` runs. */
        val preMakeReloadCandidates: Set<SModuleReference>,
        /** Maps each generator in [preMakeCompileCandidates] to its source language when that language is also in [preMakeCompileCandidates]. */
        val preMakeGeneratorSourceLanguages: Map<SModuleReference, SModuleReference>,
        /** True when `rebuild == false` and compiled classes exist on disk for a language/generator not yet live in [LanguageRegistry]. */
        val needsRuntimeReload: Boolean,
    )

    /** Outcome of [ensureLanguageRuntime]: every make that ran (last one is decisive), the extra stage if any, and what is still not served. */
    data class LanguageRuntimeEnsured(val makes: List<MakeResult>, val recoveryStage: String?, val stillNotBuilt: List<String>) {
        val make: MakeResult get() = makes.last()
    }

    /**
     * The one staged recovery for a language whose runtime cannot serve its concepts (D112 §4.4).
     * With no runtime at all, a module-scoped clean rebuild at once: a model-scoped make does not
     * materialise a runtime (`LanguageRegistry.onLoaded` skips an already-present language id).
     * Otherwise a clean make of the structure model, verified by [verify] (the names still not
     * served; empty means success), with the module rebuild as the fallback.
     */
    protected suspend fun ensureLanguageRuntime(
        mpsProject: MPSProject,
        module: Language,
        structureModel: SModel,
        readiness: ConceptReadiness,
        verify: suspend () -> List<String>,
    ): LanguageRuntimeEnsured {
        val makes = mutableListOf<MakeResult>()
        if (readiness !is ConceptReadiness.NotBuilt.NoRuntime) {
            val modelMake = performMake(mpsProject, listOf(structureModel), emptyList(), true)
            makes.add(modelMake)
            val remaining = if (modelMake.success) verify() else emptyList()
            if (!modelMake.success || remaining.isEmpty()) return LanguageRuntimeEnsured(makes, null, remaining)
        }
        val moduleMake = performMake(mpsProject, emptyList(), listOf(module), true)
        makes.add(moduleMake)
        return LanguageRuntimeEnsured(makes, "module-rebuild", if (moduleMake.success) verify() else emptyList())
    }

    /**
     * Why a new make cannot start now, or null: a make session is open (anyone's), an MCP make holds
     * [HeadlessMigrations.mcpMakeRunning] (also before and after its session), or a `run_migrations`
     * APPLY runs. Shared by [performMake] and the console run, whose make the console starts itself.
     */
    internal fun makeBusyReason(makeServiceComponent: MakeServiceComponent?): String? = when {
        makeServiceComponent?.isSessionActive == true || HeadlessMigrations.mcpMakeRunning.get() ->
            "Another make session is already active"
        HeadlessMigrations.applyRunning.get() -> "a run_migrations APPLY is running"
        else -> null
    }

    /**
     * Performs a make operation on the given models.
     * This is a shared utility used by multiple MCP tools.
     */
    protected suspend fun performMake(
        mpsProject: MPSProject,
        models: List<SModel>,
        modules: List<SModule> = emptyList(),
        rebuild: Boolean,
        saveTransientModels: Boolean? = null,
    ): MakeResult {
        return try {
            // Every `success = false` branch reports `runtimeReady = false`; see MakeResult KDoc.
            val makeServiceComponent = mpsProject.getComponent(MakeServiceComponent::class.java)
                ?: return MakeResult(false, "Make service component not found", runtimeReady = false)

            val makeService = makeServiceComponent.get()
                ?: return MakeResult(false, "No active make service", runtimeReady = false)

            makeBusyReason(makeServiceComponent)?.let { return MakeResult(false, it, runtimeReady = false) }

            val messages = Collections.synchronizedList(mutableListOf<MakeMessage>())
            val makeMonitor = coroutineProgressMonitor()
            val handler = IMessageHandler { msg: IMessage ->
                if (msg.kind == MessageKind.ERROR || msg.kind == MessageKind.WARNING) {
                    messages.add(MakeMessage(msg.kind.name, msg.text))
                }
            }

            // Collect the language IDs we expect to see reloaded after the build, so
            // the afterLanguagesLoaded latch can be made language-specific and not
            // triggered prematurely by an unrelated background language reload.
            // Also collect the corresponding module references so we can drive
            // ClassLoaderManager.reload synchronously after the make completes.
            val preparation = executeBackgroundRead(mpsProject) {
                // Expand modules to include generators for languages
                val expandedModules = expandModules(modules)
                val isGeneratable: (SModel) -> Boolean = { md ->
                    GenerationFacade.canGenerate(md) && md.module?.isPackaged != true
                }
                val statusManager = mpsProject.getComponent(ModelGenerationStatusManager::class.java)
                val explicitGeneratableModels = models.filter(isGeneratable)
                val allModuleGeneratableModels = expandedModules.asSequence()
                    .flatMap { it.models.asSequence() }
                    .filter(isGeneratable)
                    .toList()
                // Explicit `models: [...]` targets (and `rebuild == true` or `saveTransientModels == true`)
                // always enter ModelsToResources; module / wholeProject targets with `rebuild == false`
                // filter by `generationRequired` like MPS's UI MakeActionParameters.collectInput (D155).
                val moduleModelsToGenerate = if (rebuild || saveTransientModels == true || statusManager == null) {
                    allModuleGeneratableModels
                } else {
                    allModuleGeneratableModels.filter { statusManager.generationRequired(it) }
                }
                val selectedModels = (explicitGeneratableModels.asSequence() + moduleModelsToGenerate.asSequence())
                    .distinct()
                    .toList()

                // Derive the Language modules from both the provided models and the
                // explicit/expanded modules list.
                val ids = mutableSetOf<SLanguageId>()
                val refs = mutableSetOf<SModuleReference>()
                val namespaces = mutableSetOf<String>()
                for (model in models) {
                    val m = model.module
                    if (m is Language) {
                        ids.add(MetaIdByDeclaration.getLanguageId(m))
                        refs.add(m.moduleReference)
                        // Module name (aka namespace) is stable across runtime ID shape changes
                        m.moduleName?.let { namespaces.add(it) }
                    }
                }
                for (m in expandedModules) {
                    if (m is Language) {
                        ids.add(MetaIdByDeclaration.getLanguageId(m))
                        refs.add(m.moduleReference)
                        m.moduleName?.let { namespaces.add(it) }
                    }
                }

                // Compose resources from selected models and (for clean rebuilds only) explicit modules
                val list = mutableListOf<IResource>()
                val seenModuleRefs = HashSet<SModuleReference>()

                // 1) Resources for selected models (grouped by module, clean/rebuild propagated)
                val modelResources = ModelsToResources(selectedModels, rebuild)
                    .canGenerateCondition(isGeneratable)
                    .resources()
                for (r in modelResources) {
                    list.add(r)
                    if (r is MResource) {
                        seenModuleRefs.add(r.module().moduleReference)
                    }
                }

                // 2) Only on `rebuild == true`, ensure every requested editable module is present as a
                // clean-make resource even if it has no generatable models; when `rebuild == false`,
                // feeding MResource(m, m.models) would force Generate_Facet / TextGen_Facet on clean models.
                if (rebuild) {
                    for (m in expandedModules) {
                        if (!m.isReadOnly && !m.isPackaged && seenModuleRefs.add(m.moduleReference)) {
                            val mr = MResource(m, m.models)
                            mr.setValue(MakeKeys.CLEAN_MAKE, true)
                            list.add(mr)
                        }
                    }
                }

                val compileCandidateModules = if (!rebuild) {
                    expandedModules.filter(::isCompileInMpsCandidate)
                } else {
                    emptyList()
                }
                val cleanModelCompileModules = compileCandidateModules.filter { it.moduleReference !in seenModuleRefs }
                val cleanModelCompileRefs = cleanModelCompileModules.mapTo(LinkedHashSet()) { it.moduleReference }
                val preMakeCompileModules = if (seenModuleRefs.isEmpty()) {
                    emptyList()
                } else {
                    cleanModelCompileModules.filter { m ->
                        val dependsOnDirty = GlobalModuleDependenciesManager(m).getModules(Deptype.EXECUTE)
                            .any { dep -> dep.moduleReference in seenModuleRefs }
                        val usesDirtyLanguage = m.usedLanguages.any { lang -> lang.sourceModuleReference in seenModuleRefs } ||
                            (m is jetbrains.mps.smodel.Generator && m.sourceLanguage().sourceModuleReference in seenModuleRefs)
                        !dependsOnDirty && !usesDirtyLanguage
                    }
                }
                val preMakeCompileRefs = preMakeCompileModules.mapTo(LinkedHashSet()) { it.moduleReference }
                val postMakeCompileRefs = cleanModelCompileRefs.filterTo(LinkedHashSet()) { it !in preMakeCompileRefs }

                val registry = LanguageRegistry.getInstance(mpsProject.repository)
                fun languageNeedsReload(lang: Language): Boolean {
                    if (!hasCompiledClassesOnDisk(lang)) return false
                    val langId = MetaIdByDeclaration.getLanguageId(lang)
                    if (registry.getLanguage(langId) == null) return true
                    val struct = lang.structureModelDescriptor ?: return false
                    return struct.rootNodes
                        .filter { it.isInstanceOfConcept(StructureLanguageMeta.abstractConceptDeclarationConcept) }
                        .any { MetaAdapterByDeclaration.getConcept(it)?.isValid == false }
                }
                fun generatorNeedsReload(gen: jetbrains.mps.smodel.Generator): Boolean =
                    hasCompiledClassesOnDisk(gen) &&
                        gen.models.any(isGeneratable) &&
                        registry.getLanguage(gen.sourceLanguage())?.generators
                            ?.none { it.moduleReference == gen.moduleReference } == true

                val preMakeReloadRefs = LinkedHashSet<SModuleReference>()
                val preMakeGenSourceLangs = LinkedHashMap<SModuleReference, SModuleReference>()
                if (!rebuild && preMakeCompileModules.isNotEmpty()) {
                    for (m in preMakeCompileModules) {
                        when {
                            m is Language && languageNeedsReload(m) -> preMakeReloadRefs.add(m.moduleReference)
                            m is jetbrains.mps.smodel.Generator -> {
                                val srcRef = m.sourceLanguage().sourceModuleReference
                                if (srcRef in preMakeCompileRefs) {
                                    preMakeGenSourceLangs[m.moduleReference] = srcRef
                                }
                                if (generatorNeedsReload(m)) {
                                    preMakeReloadRefs.add(m.moduleReference)
                                    if (srcRef in preMakeCompileRefs) preMakeReloadRefs.add(srcRef)
                                }
                            }
                        }
                    }
                }
                val needsRuntimeReload = if (!rebuild) {
                    expandedModules.filterIsInstance<Language>().any(::languageNeedsReload) ||
                        expandedModules.filterIsInstance<jetbrains.mps.smodel.Generator>().any(::generatorNeedsReload)
                } else {
                    false
                }

                val hasAnyCandidates = explicitGeneratableModels.isNotEmpty() ||
                    allModuleGeneratableModels.isNotEmpty() ||
                    compileCandidateModules.isNotEmpty()

                val s = MakeSession(mpsProject, handler, rebuild)
                // A non-generatable model shares its trace key, the long name, with a generated `foo` when it is `foo@<stereotype>`.
                val inputModels = (models.asSequence() + expandedModules.asSequence().flatMap { it.models.asSequence() })
                    .filter { (it as? GeneratableSModel)?.isGeneratable == true }
                    .map { it.reference }.distinct().toList()
                val generatorRefs = (expandedModules.asSequence() + models.asSequence().mapNotNull { it.module })
                    .filterIsInstance<jetbrains.mps.smodel.Generator>().map { it.moduleReference }.toSet()
                MakePreparation(
                    resourcesList = list,
                    session = s,
                    targetLanguageIds = ids,
                    targetLanguageModuleRefs = refs,
                    targetLanguageNamespaces = namespaces,
                    inputModels = inputModels,
                    transientsPresent = nonCheckpointTransientModules(mpsProject).isNotEmpty(),
                    generatorModuleRefs = generatorRefs,
                    hasAnyCandidates = hasAnyCandidates,
                    cleanModelCompileCandidates = cleanModelCompileRefs,
                    preMakeCompileCandidates = preMakeCompileRefs,
                    postMakeCompileCandidates = postMakeCompileRefs,
                    preMakeReloadCandidates = preMakeReloadRefs,
                    preMakeGeneratorSourceLanguages = preMakeGenSourceLangs,
                    needsRuntimeReload = needsRuntimeReload,
                )
            }
            val resourcesList = preparation.resourcesList
            val session = preparation.session
            val targetLanguageIds = preparation.targetLanguageIds
            val targetLanguageModuleRefs = preparation.targetLanguageModuleRefs
            val targetLanguageNamespaces = preparation.targetLanguageNamespaces

            // Do not open a session or acquire mcpMakeRunning for an empty-input no-op make.
            if (resourcesList.isEmpty() && !preparation.hasAnyCandidates) {
                return MakeResult(true, "Nothing to make (no inputs resolved)")
            }

            // Serialize all MCP-initiated makes (including empty-resourcesList ModuleMaker passes,
            // post-MakeSession compilation, and ClassLoaderManager.reload) and form Dekker exclusion
            // with HeadlessMigrations.APPLY: we publish mcpMakeRunning before checking applyRunning,
            // and APPLY publishes applyRunning before checking HeadlessMigrations.isMakeSessionActive.
            if (!HeadlessMigrations.mcpMakeRunning.compareAndSet(false, true)) {
                return MakeResult(false, "Another make session is already active", runtimeReady = false)
            }
            try {
                if (makeService.isSessionActive) {
                    return MakeResult(false, "Another make session is already active", runtimeReady = false)
                }
                if (HeadlessMigrations.applyRunning.get()) {
                    return MakeResult(false, "a run_migrations APPLY is running", runtimeReady = false)
                }

                if (resourcesList.isEmpty()) {
                    val transientModels = if (saveTransientModels == false && preparation.transientsPresent) {
                        withModalTimeoutOnEdt {
                            mpsProject.getComponent(TransientModelsProvider::class.java)?.removeAllTransients(false)
                        }
                        transientModelsReport(
                            mpsProject,
                            saved = false,
                            droppedPrevious = true,
                            inputModels = emptyList(),
                        )
                    } else {
                        null
                    }
                    return MigrationAssistantGuard.holdingSuppression {
                        val languageReloadLatch = CountDownLatch(1)
                        val reloadListener = createLanguageReloadListener(targetLanguageIds, targetLanguageNamespaces, languageReloadLatch)
                        val languageRegistry = LanguageRegistry.getInstance(mpsProject.repository)
                        languageRegistry.addRegistryListener(reloadListener)
                        try {
                            val cr = compileModulesIncrementally(
                                mpsProject = mpsProject,
                                moduleRefs = preparation.cleanModelCompileCandidates,
                                handler = handler,
                                monitor = makeMonitor,
                            )
                            if (!cr.isOk) {
                                MakeResult(false, "Make failed: $cr", messages.toList(), runtimeReady = false, transientModels = transientModels)
                            } else if (!cr.isCompiledAnything && !preparation.needsRuntimeReload) {
                                MakeResult(
                                    true,
                                    "Nothing to make (all models and classes up to date)",
                                    messages.toList(),
                                    runtimeReady = true,
                                    transientModels = transientModels,
                                )
                            } else {
                                val modulesToReload = buildSet {
                                    addAll(targetLanguageModuleRefs)
                                    addAll(preparation.generatorModuleRefs)
                                    addAll(cr.affectedModules)
                                }
                                val runtimeReady = reloadAndAwaitLanguages(
                                    mpsProject = mpsProject,
                                    modulesToReload = modulesToReload,
                                    targetLanguageIds = targetLanguageIds,
                                    languageReloadLatch = languageReloadLatch,
                                    messages = messages,
                                )
                                val migrationsPending = if (targetLanguageModuleRefs.isEmpty() || !runtimeReady) null else pendingMigrationCount(mpsProject)
                                MakeResult(
                                    true,
                                    "Make successful",
                                    messages.toList(),
                                    runtimeReady = runtimeReady,
                                    migrationsPending = migrationsPending,
                                    transientModels = transientModels,
                                )
                            }
                        } finally {
                            languageRegistry.removeRegistryListener(reloadListener)
                        }
                    }
                }

                val generationSettings = mpsProject.getComponent(GenerationSettingsProvider::class.java).generationSettings
                val savedTransients = saveTransientModels ?: generationSettings.isSaveTransientModels

                // The trigger checks for pending migrations inside this call (make sessionClosed,
                // afterLanguagesLoaded); the heartbeat keeps the Migration Assistant suppressed for a
                // make longer than the suppression window (D48).
                MigrationAssistantGuard.holdingSuppression {
                    // Register the listener BEFORE pre-make compilation/reload and MakeSession so no
                    // afterLanguagesLoaded notification is missed.
                    val languageReloadLatch = CountDownLatch(1)
                    val reloadListener = createLanguageReloadListener(targetLanguageIds, targetLanguageNamespaces, languageReloadLatch)
                    val languageRegistry = LanguageRegistry.getInstance(mpsProject.repository)
                    languageRegistry.addRegistryListener(reloadListener)

                    val sessionClosedLatch = CountDownLatch(1)
                    val sessionListener = object : IMakeNotificationListener {
                        override fun sessionClosed(notification: MakeNotification) {
                            sessionClosedLatch.countDown()
                        }
                    }
                    makeServiceComponent.addListener(sessionListener)

                    var runtimeReady = true
                    var preReloadFailed = false
                    val affectedCompileModules = LinkedHashSet<SModuleReference>()
                    var directCompileFailure: MPSCompilationResult? = null
                    var sessionOwnedByUs = false
                    val result = try {
                        // Compile and reload upstream clean-model modules BEFORE opening MakeSession
                        // (whose SESSION_OPENED notification suspends ReloadManagerComponent) so
                        // Generate_Facet runs against live upstream languages/generators and a preCr
                        // failure never opens or leaks a MakeSession.
                        if (preparation.preMakeCompileCandidates.isNotEmpty()) {
                            val preCr = compileModulesIncrementally(
                                mpsProject = mpsProject,
                                moduleRefs = preparation.preMakeCompileCandidates,
                                handler = handler,
                                monitor = makeMonitor,
                            )
                            affectedCompileModules.addAll(preCr.affectedModules)
                            if (!preCr.isOk) {
                                directCompileFailure = preCr
                            } else {
                                val preReloadTargets = buildSet {
                                    addAll(preCr.affectedModules)
                                    addAll(preparation.preMakeReloadCandidates)
                                    for (affected in preCr.affectedModules) {
                                        preparation.preMakeGeneratorSourceLanguages[affected]?.let(::add)
                                    }
                                }
                                if (preReloadTargets.isNotEmpty()) {
                                    preReloadFailed = !reloadModulesOnIo(mpsProject, preReloadTargets, messages)
                                }
                            }
                        }
                        if (directCompileFailure != null) {
                            null
                        } else {
                            // Open the make session OUTSIDE any model read action.
                            val openNewSessionFlag = withContext(Dispatchers.Default) {
                                makeService.openNewSession(session)
                            }
                            if (!openNewSessionFlag) {
                                return@holdingSuppression MakeResult(false, "Opening the make session failed", runtimeReady = false)
                            }
                            sessionOwnedByUs = true
                            if (HeadlessMigrations.applyRunning.get()) {
                                sessionOwnedByUs = false
                                makeService.closeSession(session)
                                return@holdingSuppression MakeResult(false, "a run_migrations APPLY is running", runtimeReady = false)
                            }
                            // The facet reads the setting on the make's background task, after make()
                            // returned, so the flip spans future.get(); our session ownership keeps other
                            // makes from reading it. Restored before the class reload below.
                            val r = withSaveTransientModels(generationSettings, saveTransientModels) {
                                val future = makeService.make(session, resourcesList, null, null, makeMonitor)
                                sessionOwnedByUs = false
                                val makeResult = try {
                                    // runInterruptible bridges Thread.interrupt() to coroutine cancellation so a
                                    // structured-cancel actually unblocks future.get() instead of waiting for the
                                    // build to finish.
                                    runInterruptible(Dispatchers.IO) {
                                        future.get()
                                    }
                                } catch (e: CancellationException) {
                                    makeMonitor.cancel()
                                    future.cancel(true)
                                    withContext(NonCancellable + Dispatchers.IO) {
                                        val sessionClosed = sessionClosedLatch.await(SESSION_CLOSE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                                        if (!sessionClosed) {
                                            logger.warn("The make session was still open $SESSION_CLOSE_TIMEOUT_SECONDS s after the make was cancelled")
                                        }
                                    }
                                    throw e
                                }
                                val sessionClosed = runInterruptible(Dispatchers.IO) {
                                    sessionClosedLatch.await(SESSION_CLOSE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                                }
                                if (!sessionClosed) {
                                    logger.warn("The make session was still open $SESSION_CLOSE_TIMEOUT_SECONDS s after the make finished")
                                    messages.add(
                                        MakeMessage(
                                            "WARNING",
                                            "The make session was still open $SESSION_CLOSE_TIMEOUT_SECONDS s after the make finished; " +
                                                "tools refused while a make session is active may need a retry."
                                        )
                                    )
                                }
                                makeResult
                            }
                            if (r.isSucessful) {
                                if (preparation.postMakeCompileCandidates.isNotEmpty()) {
                                    val postCr = compileModulesIncrementally(
                                        mpsProject = mpsProject,
                                        moduleRefs = preparation.postMakeCompileCandidates,
                                        handler = handler,
                                        monitor = makeMonitor,
                                    )
                                    affectedCompileModules.addAll(postCr.affectedModules)
                                    if (!postCr.isOk) {
                                        directCompileFailure = postCr
                                    }
                                }
                                if (directCompileFailure == null) {
                                    // Drive the reload synchronously, mirroring DefaultMakeTask after a UI make.
                                    // Reloads both target languages and their generators (D134) plus any clean-model
                                    // modules recompiled by the incremental ModuleMaker pass (D155).
                                    val modulesToReload = buildSet {
                                        addAll(targetLanguageModuleRefs)
                                        addAll(preparation.generatorModuleRefs)
                                        addAll(affectedCompileModules)
                                    }
                                    val postReloaded = reloadAndAwaitLanguages(
                                        mpsProject = mpsProject,
                                        modulesToReload = modulesToReload,
                                        targetLanguageIds = targetLanguageIds,
                                        languageReloadLatch = languageReloadLatch,
                                        messages = messages,
                                    )
                                    runtimeReady = !preReloadFailed && postReloaded
                                }
                            }
                            r
                        }
                    } catch (t: Throwable) {
                        if (sessionOwnedByUs) {
                            makeService.closeSession(session)
                        }
                        throw t
                    } finally {
                        languageRegistry.removeRegistryListener(reloadListener)
                        makeServiceComponent.removeListener(sessionListener)
                    }

                    if (result == null) {
                        MakeResult(false, "Make failed: $directCompileFailure", messages.toList(), runtimeReady = false)
                    } else {
                        val transientModels = transientModelsReport(
                            mpsProject,
                            saved = savedTransients,
                            droppedPrevious = preparation.transientsPresent,
                            inputModels = preparation.inputModels,
                        )
                        if (directCompileFailure != null) {
                            MakeResult(false, "Make failed: $directCompileFailure", messages.toList(), runtimeReady = false, transientModels = transientModels)
                        } else if (result.isSucessful) { // isSucessful: MPS IResult API typo
                            // Only a reloaded runtime offers the new scripts, so a stale one would undercount.
                            val migrationsPending = if (targetLanguageModuleRefs.isEmpty() || !runtimeReady) null else pendingMigrationCount(mpsProject)
                            MakeResult(true, "Make successful", messages.toList(), runtimeReady = runtimeReady, migrationsPending = migrationsPending, transientModels = transientModels)
                        } else {
                            MakeResult(false, "Make failed: ${result.message()}", messages.toList(), runtimeReady = false, transientModels = transientModels)
                        }
                    }
                }
            } finally {
                HeadlessMigrations.mcpMakeRunning.set(false)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: ProcessCanceledException) {
            throw e
        } catch (e: Exception) {
            MakeResult(false, "Make error: ${e.message?.takeIf { it.isNotBlank() } ?: e.toString()}", runtimeReady = false)
        }
    }

    /** Matches `ModuleMaker.isExcluded` (`!isReadOnly && !isPackaged && classesGen != null && compile == Compile.MPS`). Needs read access. */
    private fun isCompileInMpsCandidate(module: SModule): Boolean {
        if (module.isReadOnly || module.isPackaged) return false
        val facet = module.getFacet(JavaModuleFacet::class.java) ?: return false
        return facet.classesGen != null && facet.compile == JavaModuleFacet.Compile.MPS
    }

    /** True when [module]'s `classes_gen` directory exists and contains at least one `.class` file. Needs read access. */
    private fun hasCompiledClassesOnDisk(module: SModule): Boolean {
        val classesGen = module.getFacet(JavaModuleFacet::class.java)?.classesGen ?: return false
        return classesGen.exists() && containsClassFile(classesGen)
    }

    private fun containsClassFile(dir: IFile): Boolean {
        val children = dir.children ?: return false
        return children.any { child ->
            if (child.isDirectory) containsClassFile(child) else child.name.endsWith(".class")
        }
    }

    /**
     * Incremental `ModuleMaker` pass (`forceCompile = false`) mirroring `JavaCompile_Facet` and
     * `StartupModuleMakerImpl`. Returns [MPSCompilationResult.ZERO_COMPILATION_RESULT] in milliseconds
     * when `classes_gen/` is already up to date, and compiles dirty/missing `.class` files otherwise.
     */
    private suspend fun compileModulesIncrementally(
        mpsProject: MPSProject,
        moduleRefs: Set<SModuleReference>,
        handler: IMessageHandler,
        monitor: ProgressMonitor,
    ): MPSCompilationResult {
        if (moduleRefs.isEmpty()) return MPSCompilationResult.ZERO_COMPILATION_RESULT
        val result = runInterruptible(Dispatchers.IO) {
            val localFs = mpsProject.getComponent(VFSManager::class.java)?.getFileSystem(VFSManager.FILE_FS)
            val fileTypeManager = ApplicationManager.getApplication()?.getService(FileTypeManager::class.java)
            val maker = ModuleMaker(handler).ignoreFiles { f ->
                (localFs != null && localFs.isFileIgnored(f.name)) ||
                    (fileTypeManager != null && fileTypeManager.isFileIgnored(f.name))
            }
            val jcOptions = mpsProject.getComponent(JavaCompilerOptionsComponent::class.java)
                ?.getJavaCompilerOptions(mpsProject)
            if (jcOptions != null) {
                maker.options(jcOptions)
            }
            val clientFile = KotlinCompilerOptions.createClientFile()
            try {
                maker.kotlinCompileCache(JvmKotlinCompileCacheHandler(handler))
                    .kotlinOptions(KotlinCompilerOptions(clientFile))
                val compileBlock = Computable {
                    var targetCount = 0
                    mpsProject.modelAccess.runReadAction {
                        val targetModules = moduleRefs.mapNotNull { it.resolve(mpsProject.repository) }
                        targetCount = targetModules.size
                        if (targetModules.isNotEmpty()) {
                            maker.prepare(targetModules, false, monitor)
                        }
                    }
                    if (targetCount == 0) {
                        MPSCompilationResult.ZERO_COMPILATION_RESULT
                    } else {
                        maker.make(monitor)
                    }
                }
                val reloadManager = ReloadManager.getInstance()
                if (reloadManager != null) {
                    reloadManager.computeNoReload(compileBlock)
                } else {
                    compileBlock.compute()
                }
            } finally {
                clientFile.delete()
            }
        }
        currentCoroutineContext().ensureActive()
        return result
    }

    private fun createLanguageReloadListener(
        targetLanguageIds: Set<SLanguageId>,
        targetLanguageNamespaces: Set<String>,
        languageReloadLatch: CountDownLatch,
    ): LanguageRegistryListener = object : LanguageRegistryListener {
        override fun afterLanguagesLoaded(languages: Iterable<LanguageRuntime>) {
            // Only count down when a language we're actually building is reloaded.
            // Ignoring unrelated background reloads prevents premature latch release
            // that would let concept-detail tools read a stale StructureAspectDescriptor.
            // When targetLanguageIds is empty (e.g. solution modules with no language
            // runtime) we fall back to accepting any reload to avoid an unnecessary wait.
            val noTargets = targetLanguageIds.isEmpty() && targetLanguageNamespaces.isEmpty()
            if (noTargets || languages.any { lr ->
                    val idMatch = try {
                        val id = lr.id
                        (id is SLanguageId) && targetLanguageIds.contains(id)
                    } catch (e: Throwable) {
                        rethrowIfCancellation(e)
                        false
                    }
                    val nsMatch = try {
                        targetLanguageNamespaces.contains(lr.namespace)
                    } catch (e: Throwable) {
                        rethrowIfCancellation(e)
                        false
                    }
                    idMatch || nsMatch
                }) {
                languageReloadLatch.countDown()
            }
        }
    }

    private suspend fun reloadModulesOnIo(
        mpsProject: MPSProject,
        modulesToReload: Set<SModuleReference>,
        messages: MutableList<MakeMessage>,
    ): Boolean = withContext(Dispatchers.IO) {
        if (modulesToReload.isEmpty()) return@withContext true
        try {
            val classLoaderManager = mpsProject.getComponent(ClassLoaderManager::class.java)
            classLoaderManager?.reload(modulesToReload, EmptyProgressMonitor())
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: ProcessCanceledException) {
            throw e
        } catch (e: Exception) {
            messages.add(
                MakeMessage(
                    "WARNING",
                    "Explicit ClassLoaderManager.reload failed: ${e.message}. " +
                        "Concept descriptors may be stale; retry the build with " +
                        "`rebuild = true` (mps_mcp_reload_all alone reloads from " +
                        "disk and cannot fix stale aspect descriptor classes)."
                )
            )
            false
        }
    }

    private suspend fun reloadAndAwaitLanguages(
        mpsProject: MPSProject,
        modulesToReload: Set<SModuleReference>,
        targetLanguageIds: Set<SLanguageId>,
        languageReloadLatch: CountDownLatch,
        messages: MutableList<MakeMessage>,
    ): Boolean = withContext(Dispatchers.IO) {
        var runtimeReady = true
        if (modulesToReload.isNotEmpty()) {
            val reloaded = reloadModulesOnIo(mpsProject, modulesToReload, messages)
            if (reloaded) {
                languageReloadLatch.countDown() // Treat explicit reload completion as definitive
            } else {
                runtimeReady = false
            }
        }
        if (targetLanguageIds.isNotEmpty()) {
            // Short safety-net await: the listener should already have fired synchronously inside
            // CLM.reload above. We still wait briefly to cover natural reloads and absorb any tail
            // latency of LanguageRegistry notifications.
            val latchFired = runInterruptible {
                languageReloadLatch.await(LANGUAGE_RELOAD_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            }
            if (!latchFired) {
                runtimeReady = false
                messages.add(
                    MakeMessage(
                        "WARNING",
                        "Language runtime did not reload within $LANGUAGE_RELOAD_TIMEOUT_SECONDS s after the build " +
                            "(languages: ${targetLanguageIds.joinToString()}). " +
                            "Concept descriptors (properties, references, children) may " +
                            "be stale. Retry the build with `rebuild = true` " +
                            "(`mps_mcp_reload_all` alone reloads from disk and cannot fix " +
                            "stale aspect descriptor classes); restart MPS as a last resort."
                    )
                )
            }
        }
        runtimeReady
    }

    /** [TransientModelsOps.nonCheckpointModules] of the project, none without a provider. Needs a read action. */
    private fun nonCheckpointTransientModules(mpsProject: MPSProject): List<jetbrains.mps.generator.TransientModelsModule> =
        mpsProject.getComponent(TransientModelsProvider::class.java)?.let(TransientModelsOps::nonCheckpointModules).orEmpty()

    /** [MakeResult.transientModels] after a make. A failure only drops the details, never the make. */
    private suspend fun transientModelsReport(
        mpsProject: MPSProject,
        saved: Boolean,
        droppedPrevious: Boolean,
        inputModels: List<SModelReference>,
    ): TransientModelsReport =
        try {
            executeBackgroundRead(mpsProject) {
                val provider = mpsProject.getComponent(TransientModelsProvider::class.java)
                val modules = nonCheckpointTransientModules(mpsProject).map { m ->
                    TransientModuleInfo(
                        module = m.moduleName!!,
                        reference = PersistenceFacade.getInstance().asString(m.moduleReference),
                        models = m.models.count(),
                    )
                }
                val traced = if (provider == null) emptyList() else TransientModelsOps.tracedModels(provider, inputModels, mpsProject.repository).map { it.name.value }
                TransientModelsReport(saved, droppedPrevious, modules, traced)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.warn("Could not list the transient models after a make", e)
            TransientModelsReport(saved, droppedPrevious, emptyList(), emptyList())
        }

    /**
     * [MakeResult.migrationsPending] after a language make: one read action over the project's
     * `MigrationSetup`. A failure only drops the hint, it must never fail the make.
     */
    private suspend fun pendingMigrationCount(mpsProject: MPSProject): Int? =
        try {
            executeBackgroundRead(mpsProject) { HeadlessMigrations.pendingCount(mpsProject) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.warn("Could not count the pending migrations after a language make", e)
            null
        }
}

private val SHORT_CONCEPT_NAME_WARNING =
    Regex("""Short concept name '([^']+)' at (\S+) resolved to '([^']+)'; prefer the fully qualified name\.""")

/**
 * [warnings] with the per-node "Short concept name 'X' at <path> resolved to '…'" warnings of one
 * name and resolved concept folded into one line that gives the first path and how many more there are, at the place
 * of the first. A blueprint copied from a template names its concepts by short name throughout:
 * 447 such lines made a 453-node insert answer 72 KB of warnings around 762 B of data (D273).
 * Every other warning is kept as it is.
 */
internal fun collapseRepeatedWarnings(warnings: List<String>): List<String> {
    val matches = warnings.map { SHORT_CONCEPT_NAME_WARNING.matchEntire(it) }
    val counts = matches.filterNotNull().groupingBy { it.groupValues[1] to it.groupValues[3] }.eachCount()
    if (counts.values.none { it > 1 }) return warnings
    val emitted = HashSet<Pair<String, String>>()
    return warnings.indices.mapNotNull { i ->
        val match = matches[i] ?: return@mapNotNull warnings[i]
        val key = match.groupValues[1] to match.groupValues[3]
        if (!emitted.add(key)) return@mapNotNull null
        val more = counts.getValue(key) - 1
        if (more == 0) warnings[i]
        else "Short concept name '${key.first}' at ${match.groupValues[2]} and $more more place${if (more == 1) "" else "s"} " +
            "resolved to '${key.second}'; prefer the fully qualified name."
    }
}

/**
 * Quick fixes that `autoApplyQuickFixes` never applies, by quick-fix id ([AbstractOps.quickFixId]), with the reason
 * reported in `details.skippedQuickFixes`. They are marked auto-applicable by their language, but they can change what
 * the code means when the tree was written on purpose, as an agent's blueprint is (study defect D175). They stay
 * listed and can still be applied explicitly with `mps_mcp_apply_intention`.
 */
internal val NEVER_AUTO_APPLY_QUICK_FIXES: Map<String, String> = mapOf(
    "jetbrains.mps.baseLanguage.typesystem.BinaryExpressionPriority_QuickFix" to
        "not applied: it rotates the expression tree to match the printed text and can change its meaning " +
        "(a + (b + c) on strings becomes concatenation); wrap the nested operand in a ParenthesizedExpression instead",
)
