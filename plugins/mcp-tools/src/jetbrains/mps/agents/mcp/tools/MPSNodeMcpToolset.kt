package jetbrains.mps.agents.mcp.tools

import jetbrains.mps.agents.mcp.tools.common.*

import com.google.gson.Gson
import com.google.gson.JsonArray
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive
import com.intellij.mcpserver.annotations.McpDescription
import com.intellij.mcpserver.annotations.McpTool
import jetbrains.mps.agents.mcp.tools.languages.StructureDeclarations
import jetbrains.mps.agents.mcp.tools.logging.McpCallOutcomes
import jetbrains.mps.editor.runtime.HeadlessEditorComponent
import jetbrains.mps.nodeEditor.EditorCell_WithComponent
import jetbrains.mps.nodeEditor.EditorComponent
import jetbrains.mps.nodeEditor.cells.EditorCell_ContextAssistantComponent
import jetbrains.mps.nodeEditor.cells.EditorCell_Label
import jetbrains.mps.nodeEditor.hintsSettings.ConceptEditorHintSettingsComponent
import jetbrains.mps.openapi.editor.cells.EditorCell
import jetbrains.mps.errors.MessageStatus
import jetbrains.mps.errors.item.ModelReportItem
import jetbrains.mps.errors.item.NodeReportItem
import jetbrains.mps.progress.EmptyProgressMonitor
import jetbrains.mps.project.DevKit
import jetbrains.mps.project.MPSProject
import jetbrains.mps.project.Solution
import jetbrains.mps.smodel.CopyUtil
import jetbrains.mps.smodel.Generator
import jetbrains.mps.smodel.Language
import jetbrains.mps.smodel.SModelStereotype
import jetbrains.mps.project.validation.ModelValidator
import jetbrains.mps.project.validation.ValidationUtil
import jetbrains.mps.smodel.adapter.structure.MetaAdapterFactory
import org.jetbrains.mps.openapi.language.SAbstractConcept
import org.jetbrains.mps.openapi.language.SContainmentLink
import org.jetbrains.mps.openapi.model.EditableSModel
import org.jetbrains.mps.openapi.model.SModel
import org.jetbrains.mps.openapi.model.SNode
import org.jetbrains.mps.openapi.module.SModule
import org.jetbrains.mps.openapi.module.SRepository
import org.jetbrains.mps.openapi.persistence.PersistenceFacade
import java.awt.image.BufferedImage
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.util.concurrent.TimeUnit
import javax.imageio.ImageIO

/** See [MPSNodeMcpToolset.moduleCheckBudgetMs]. */
private const val MODULE_CHECK_BUDGET_MS: Long = 20_000

// Diagram cells (matched by name: mcp-tools does not depend on the diagram runtime), and the preferred size in both
// dimensions from which any other Swing cell counts as graphical rather than as a button or icon.
private val GRAPHICAL_CELL_CLASSES = setOf("DiagramCell", "AbstractJetpadCell")
private const val GRAPHICAL_CELL_MIN_SIZE = 64

private val WHITESPACE = Regex("\\s+")

// lang.core markers whose subtrees the typesystem checkers (TypeSystemUtil.shouldApplyTypeSystemRules) and
// the constraints, reference-scope and target-concept checkers (AbstractNodeCheckerInEditor.SKIP_CONSTRAINTS_CONDITION)
// skip; the structure checker skips nothing.
private val I_DONT_APPLY_TYPESYSTEM_RULES = MetaAdapterFactory.getInterfaceConcept(
    0xceab519525ea4f22uL.toLong(), 0x9b92103b95ca8c0cuL.toLong(), 0x1ec383e5b4bdca56L,
    "jetbrains.mps.lang.core.structure.IDontApplyTypesystemRules"
)
private val I_SKIP_CONSTRAINTS_CHECKING = MetaAdapterFactory.getInterfaceConcept(
    0xceab519525ea4f22uL.toLong(), 0x9b92103b95ca8c0cuL.toLong(), 0x50ef06e32fec9043L,
    "jetbrains.mps.lang.core.structure.ISkipConstraintsChecking"
)

enum class MPSQueryOperation {
    GET_PARENT,
    GET_ROOT,
    GET_MODEL_FOR_NODE,
    NODE_INDEX,
    SIBLINGS,
    GET_CHILD_ROLE,
    GET_TYPE,
    GET_EXPECTED_TYPE,
    FIND_USAGES,
    FIND_INSTANCES,
}

enum class MPSAlterOperation {
    MOVE_CHILD,
    MOVE_NODE_TO_PARENT,
    COPY_NODE,
    MAKE,
    FIX_REFERENCES,
}

enum class NodeUpdateOperation {
    ADD,
    SET
}

enum class NodeUpdateKind {
    CHILD,
    PROPERTY,
    REFERENCE
}

enum class DependencyOperation {
    ADD,
    DELETE
}

private val MAKE_PARAMETER_SCHEMA: Map<String, String> = linkedMapOf(
    "models" to "Optional: array of persistent model references",
    "modules" to "Optional: array of persistent module references",
    "rebuild" to "Optional: boolean, default false",
    "wholeProject" to "Optional: boolean, default false. If true, 'models' and 'modules' must be absent.",
    "saveTransientModels" to "Optional: boolean. Keep the transient models and generation trace of this make; omitted = the IDE's current setting.",
)

private val MAKE_PARAMETER_KEYS: Set<String> = MAKE_PARAMETER_SCHEMA.keys

private const val TRANSIENT_MODELS_KEPT_WARNING =
    "Transient models were kept. The next make, from any tool, the console, a run configuration or the user, " +
        "discards them and their trace. List them with mps_mcp_generation TRANSIENT_MODELS; they are read-only and " +
        "addressed by reference: bare-name lookups skip transient copies."

private val FIND_USAGES_KEYS =
    ParameterKeys.of(required(PARAM_NODE_REFERENCE, "the reference of the node whose usages to find")) + SEARCH_SCOPE_KEYS

private val NODE_INFO_KEYS = ParameterKeys.of(required(PARAM_NODE_REFERENCE, "the reference of the node to inspect"))

private val GET_TYPE_KEYS = ParameterKeys.of(required(PARAM_NODE_REFERENCE, "the reference of the node to type"), "maxRootNodes")

private val GET_EXPECTED_TYPE_KEYS =
    ParameterKeys.of(required(PARAM_NODE_REFERENCE, "the reference of the node whose slot to ask about"), "maxRootNodes")

private val COPY_NODE_KEYS = ParameterKeys.of(required(PARAM_NODE_REFERENCE, "the reference of the node to copy"))

private val FIX_REFERENCES_KEYS =
    ParameterKeys.of(required(PARAM_NODE_REFERENCE, "the reference of the node whose subtree's references to fix"))

private val MOVE_CHILD_KEYS = ParameterKeys.of(
    PARAM_NODE_REFERENCE, "childRole", PARAM_CHILD_NODE_REF,
    requiredOneOf(
        PARAM_NODE_REFERENCE, PARAM_CHILD_NODE_REF,
        expected = "the reference of the child to move (childNodeRef, or nodeReference when childNodeRef is omitted; " +
            "when both are passed, nodeReference is the parent node's reference)",
    ),
    required("position", "the 0-based target index, or -1 to move to the end"),
)

private val MOVE_NODE_TO_PARENT_KEYS = ParameterKeys.of(
    required(PARAM_NODE_REFERENCE, "the reference of the node to move"),
    PARAM_NEW_PARENT_REF,
    required("role", "the containment role under newParentRef", onlyWith = PARAM_NEW_PARENT_REF),
    "position", PARAM_MODEL_REFERENCE,
    requiredOneOf(
        PARAM_NEW_PARENT_REF, PARAM_MODEL_REFERENCE,
        expected = "the new parent's reference (with role) to reparent the node, or a model reference to make it " +
            "a root there (an explicit newParentRef:null is rejected)",
    ),
)

/** The accepted `parameters` keys of each [MPSQueryOperation]. */
private fun queryNodesParameterKeys(operation: MPSQueryOperation): ParameterKeys = when (operation) {
    MPSQueryOperation.FIND_INSTANCES -> FIND_INSTANCES_KEYS
    MPSQueryOperation.FIND_USAGES -> FIND_USAGES_KEYS
    MPSQueryOperation.GET_PARENT, MPSQueryOperation.GET_ROOT, MPSQueryOperation.GET_MODEL_FOR_NODE,
    MPSQueryOperation.NODE_INDEX, MPSQueryOperation.SIBLINGS, MPSQueryOperation.GET_CHILD_ROLE -> NODE_INFO_KEYS
    MPSQueryOperation.GET_TYPE -> GET_TYPE_KEYS
    MPSQueryOperation.GET_EXPECTED_TYPE -> GET_EXPECTED_TYPE_KEYS
}

/**
 * The accepted `parameters` keys of each [MPSAlterOperation]. MAKE answers `null`: it keeps its
 * own richer rejection, which additionally carries the `MAKE_INPUT_INVALID` code and the
 * `expectedParameters` schema map its callers read.
 */
private fun alterNodesParameterKeys(operation: MPSAlterOperation): ParameterKeys? = when (operation) {
    MPSAlterOperation.MOVE_CHILD -> MOVE_CHILD_KEYS
    MPSAlterOperation.MOVE_NODE_TO_PARENT -> MOVE_NODE_TO_PARENT_KEYS
    MPSAlterOperation.COPY_NODE -> COPY_NODE_KEYS
    MPSAlterOperation.FIX_REFERENCES -> FIX_REFERENCES_KEYS
    MPSAlterOperation.MAKE -> null
}

// MCP tool methods use snake_case names because they are part of the public MCP protocol
// surface, and they are invoked via reflection by the MCP server framework, so static
// analysis flags them as "never used".
@Suppress("FunctionName", "unused")
class MPSNodeMcpToolset : AbstractNodeOps() {

    @McpTool
    @McpDescription("""
        Read-only node queries. FIND_INSTANCES: find nodes that are instances of a concept (`conceptRef`, or `conceptRefs`
        for several concepts in one scan — a single reference or a JSON array; passing both is rejected; optional `scope`
        all|editable|models|modules|roots with matching `models`/`modules`/`roots` (each a single reference or a JSON array;
        scope `roots` searches within the subtrees of those specified roots), optional `rootsOnly`:true to match only root nodes
        (parent == null), `propertyFilter` {"name","value"}, `exact`, `sampleOnly`:true for one example node). `detail`:"count"
        answers with `[{concept, conceptReference, count}]`, one row per requested concept in input order (count 0 included),
        and builds no node records — use it to count instances instead of one call per concept, each serializing every node it found;
        it cannot be combined with `sampleOnly`. Rows overlap by design: with `exact`:false an instance of a subconcept
        counts for every requested superconcept too, so the rows do not sum to a distinct-node total. `all` and `editable`
        are rooted at the project selected by `projectPath`; explicit `models`/`modules`/`roots` may point to models,
        modules, or roots from another open MPS project and are queried read-only. An explicit selector must be a nonblank
        string or nonempty string array, and every reference must resolve or the whole query returns INVALID_REQUEST. FIND_USAGES: find nodes
        whose references point at the given node — incoming references, not instances (`nodeReference`; optional `scope` as above,
        optional `rootsOnly`:true to match only root source nodes). GET_PARENT, GET_ROOT,
        GET_MODEL_FOR_NODE, NODE_INDEX, SIBLINGS, GET_CHILD_ROLE, GET_TYPE, GET_EXPECTED_TYPE take `nodeReference`. GET_TYPE answers the type
        the typesystem assigns to the node as `{concept, conceptReference, presentation, hasTypeVariables?, blueprint}`:
        the one a check of the node's whole root decides, so constraints other statements put on it count. `details.scope`
        is "root", or "node" with a warning when a one-node computation (the node's own slice) answered instead — for
        commented-out code, a root of more than `maxRootNodes` nodes (default 10000), or a node the root check leaves
        untyped. No reference to the type is offered (it is usually a computed copy), `hasTypeVariables`:true marks a type
        that is not fully instantiated, and `data` is null when the node has no type or it could not be inferred. GET_EXPECTED_TYPE answers,
        in the same shape, the type the node's context requires of it: the least common supertype of the upper (`:<=:`) or
        else comparable bounds a check of the whole root puts on the node's slot, with `details.scope` and the same
        `maxRootNodes` fallbacks as GET_TYPE; scope "node" is the parent's slice, which `has expected type` checks
        (`maxRootNodes`:1 gives it). `data` is null when there is no bound (a root, a slot bounded only by `:==:` or `:>=:`).
        The answer can depend on the node already in the slot, though not on what the node itself adds (a value that widens
        a variable can be wider than the answer); for an empty slot, ask via the node you are about to replace. To compare or widen
        types (IS_SUBTYPE, SUPERTYPES, COMMON_SUPERTYPE, COERCE, OPERATION_TYPE), or to see why a node has its type
        (EXPLAIN_TYPE, the type-system trace), use `mps_mcp_query_types`. Node references of transient models a make kept
        (`mps_mcp_generation` TRANSIENT_MODELS) are accepted as `nodeReference`; `mps_mcp_generation`
        TRACE tells which input node and rule produced such a node. Returns `{"ok":true,"data":{...}}`
        on success or `{"ok":false,"error":"..."}` on failure. For the list-producing operations (FIND_INSTANCES,
        FIND_USAGES, SIBLINGS) `data` is inline when the serialized result is <= `maxInlineBytes` (default 20000),
        otherwise a temp-file path. See `mps-node-editing` and `mps-mcp-workflow` skills.
    """)
    suspend fun mps_mcp_query_nodes(
        @McpDescription("Required. The operation to perform (FIND_INSTANCES, FIND_USAGES, GET_PARENT, GET_ROOT, GET_MODEL_FOR_NODE, NODE_INDEX, SIBLINGS, GET_CHILD_ROLE, GET_TYPE, GET_EXPECTED_TYPE)") operation: String = "",
        @McpDescription("Required. Parameters for the operation, as a JSON object — sent as real JSON or as its string form.") parameters: JsonOrText = JsonOrText.EMPTY,
        @McpDescription("Inline results up to this many characters in `data`; larger ones are saved to a temp file whose path is returned instead (default 20000).") maxInlineBytes: Int = DEFAULT_MAX_INLINE_BYTES
    ): String {
        // D43: both are Kotlin-optional so an omitted one is answered here, naming the key. A blank
        // operation reports a blank blob alongside it; a supplied but unknown operation wins over
        // a blank blob, as in update_node (D36), so the caller fixes the selector first.
        if (operation.isBlank()) {
            rejectMissingParameters(
                "mps_mcp_query_nodes",
                requiredOperation<MPSQueryOperation>(operation),
                requiredParametersBlob(parameters.text),
            )?.let { return it }
        }
        val op = resolveOperationOrNull<MPSQueryOperation>(operation)
            ?: return McpCallOutcomes.record(unknownOperation<MPSQueryOperation>(operation))
        rejectMissingParameters(
            "mps_mcp_query_nodes",
            requiredParametersBlob(parameters.text, op.name, queryNodesParameterKeys(op)),
        )?.let { return it }
        rejectUnknownTopLevelParameters("mps_mcp_query_nodes")?.let { return it }
        return mps_mcp_query_nodes(op, parameters.text, maxInlineBytes)
    }

    /**
     * Internal enum-typed entry point for [mps_mcp_query_nodes]; the String overload above is the
     * registered `@McpTool`, so an unrecognised `operation` is an INVALID_REQUEST error instead of
     * a crash in the framework's pre-call enum decode (see [resolveOperationOrNull]).
     */
    suspend fun mps_mcp_query_nodes(
        operation: MPSQueryOperation,
        parameters: String,
        maxInlineBytes: Int = DEFAULT_MAX_INLINE_BYTES
    ): String {
        return withMpsProject("Querying MPS nodes: $operation") { mpsProject ->
            val params = try {
                parseParametersBlob(parameters)
            } catch (e: Exception) {
                rethrowIfCancellation(e)
                return@withMpsProject invalidJson("Invalid JSON parameters: ${e.message}")
            }
            params.rejectUnknownParameterKeys(operation.name, queryNodesParameterKeys(operation))
            params.rejectMissingParameterKeys(operation.name, queryNodesParameterKeys(operation))

            when (operation) {
                MPSQueryOperation.GET_PARENT, MPSQueryOperation.GET_ROOT, MPSQueryOperation.GET_MODEL_FOR_NODE,
                MPSQueryOperation.NODE_INDEX, MPSQueryOperation.SIBLINGS, MPSQueryOperation.GET_CHILD_ROLE,
                MPSQueryOperation.GET_TYPE, MPSQueryOperation.GET_EXPECTED_TYPE ->
                    opNodeInfoRead(mpsProject, operation, params, maxInlineBytes)

                MPSQueryOperation.FIND_USAGES -> opFindUsages(mpsProject, params, maxInlineBytes)
                MPSQueryOperation.FIND_INSTANCES -> opFindInstances(mpsProject, params, maxInlineBytes)
            }
        }
    }

    @McpTool
    @McpDescription("""        
        Structural node mutations and code generation: move a child within its role, move a node to a new parent or make it a root, create a deep copy of a node, make/rebuild models/modules/whole project, fix broken references. Parameters are a JSON object (real JSON or its string form). For MOVE_CHILD, supply `childNodeRef` (or `nodeReference`) for the child to move and `position`; `nodeReference` (the parent, when `childNodeRef` is also passed) and `childRole` are inferred from the child when omitted and validated when supplied; whatever was inferred is reported in `details` (`movedNode`, `parentReference`, `childRole`, `inferredParameters`), a lone `nodeReference` read as the child adds a `warnings` entry, and a lone `nodeReference` plus a `childRole` that the node's own concept also declares is rejected as ambiguous. For MOVE_NODE_TO_PARENT, supply a non-null `newParentRef` plus `role` to reparent; omit `newParentRef` and supply `modelReference` to intentionally promote the node to a root (its concept must be rootable; `role`/`position` are then ignored with a warning). Explicit `newParentRef:null`, and `newParentRef` together with `modelReference`, are rejected. Every MOVE_NODE_TO_PARENT check runs before the model changes: a new parent that is the node or its descendant, a concept the role does not accept, and a single-valued role that already holds another node are rejected (unlike update_node ADD CHILD, a move never replaces an occupant; the rejection names it in `details.occupant` and gives the update_node SET CHILD call that deletes it in `details.recovery`, after which the same move succeeds; when the moved node lies inside the occupant, `details.movedNodeInsideOccupant` is true and there is no `details.recovery`, since deleting the occupant would delete the node); an unknown `role` lists the roles that fit in `details.candidateRoles`. The response's `details` reports `movedNode`, `previousParentReference` (or `previousModelReference`), and `parentReference` plus `role`, or `modelReference`. A move to another model keeps the references within and out of the moved subtree resolvable (`data.fixReferences`), adding the model imports, module dependencies and used languages the subtree needs (languages added are listed in `details.addedUsedLanguages`, and `details.addedUsedLanguageDetails` has one object per language: `qualifiedName`, `languageReference`, plus `containingProject` / `editableFromCurrentProject:false` when another open project owns it), but does not update incoming references from elsewhere: a `warnings` entry says any such references stop resolving; use MPS's Move refactoring for a full move. For MOVE_CHILD and MOVE_NODE_TO_PARENT, `position` is 0-based and `-1` moves to the end; a `position` at or beyond the role's child count is clamped to the end (not rejected) and a negative value other than -1 is rejected — the response's `data.index` reports the moved (clamped) node's actual resulting index.
         MAKE parameters: {"modules":[<moduleRef>,...]} | {"models":[<modelRef>,...]} | {"wholeProject":true}, plus optional "rebuild":bool and "saveTransientModels":bool; node references are not accepted — resolve the node's module or model first. Module and wholeProject MAKE with rebuild=false (the default) is incremental: it generates only models where generationRequired is true, compiles any dirty source_gen/ into classes_gen/ (so retrying MAKE after a post-TextGen timeout compiles and reloads without regenerating), and returns "Nothing to make" when models and classes are already up to date. MAKE targets must belong to the project selected by projectPath, so a language of another open project is built with that project's `projectPath`. `saveTransientModels` keeps (true) or drops (false) this make's transient models and generation trace, overriding the IDE setting for this make only (omitted = the IDE setting); keep them to read each step's output and trace nodes with `mps_mcp_generation`, which is cheap on a small sample model. Every make starts by discarding all earlier transient models except the shared `checkpoints` module: a make that ran reports `transientModels` {`saved`, `droppedPrevious` (earlier transient models existed and are now gone), `modules` [{`module`, `reference`, `models`}], `traceAvailableFor` (input models with a generation trace)}; "Nothing to make" reports no block unless `saveTransientModels=false` discarded earlier transient models. A successful make that built a language and reloaded its runtime adds `migrationsPending` (pending migrations of the project; apply them with `mps_mcp_run_migrations`). Returns `{"ok":true,"data":{...}}` on success or `{"ok":false,"error":"..."}` on failure. See `mps-node-editing` and `mps-mcp-workflow` skills.
         For COPY_NODE, a root node is copied and added as a new root in the same model; a node inside a multi-child collection role (`[0..*]` or `[1..*]`) is copied and inserted as the next sibling; a node in a single-child role (`[0..1]` or `[1]`) returns an error because copying a singleton child makes no structural sense.
         Prefer COPY_NODE over hand-authoring a JSON blueprint when a new node should closely resemble one that already exists — it's fewer calls and guarantees a structurally valid clone; adjust the copy afterward with mps_mcp_update_node.
    """)
    suspend fun mps_mcp_alter_nodes(
        @McpDescription("Required. The operation to perform (MOVE_CHILD, MOVE_NODE_TO_PARENT, COPY_NODE, MAKE, FIX_REFERENCES)") operation: String = "",
        // Study D29: Kotlin-optional so that MAKE called with its arguments at the top level
        // reaches the body, instead of the platform rejecting the call for the missing required
        // argument without ever saying the arguments belong inside this object. It stays
        // semantically required — the default exists only to buy the body a chance to say so — so
        // the description carries "Required.": dropping out of the published `required` array
        // removes the client's only structural signal, and the rejection itself says
        // "'parameters' is required". See missingAlterNodesParameters.
        @McpDescription("Required. Parameters for the operation, as a JSON object — sent as real JSON or as its string form.") parameters: JsonOrText = JsonOrText.EMPTY
    ): String {
        // D43: only a blank *operation* is answered here. Once the operation is known, a blank
        // `parameters` is handled right below via D29's per-operation missingAlterNodesParameters
        // (MAKE_INPUT_INVALID plus `expectedParameters` for MAKE) before rejectUnknownTopLevelParameters
        // so callers who put MAKE keys at the top level keep D29's guidance; it cannot be chosen
        // without an operation, so a blank blob beside a blank operation is reported here instead.
        if (operation.isBlank()) {
            rejectMissingParameters(
                "mps_mcp_alter_nodes",
                requiredOperation<MPSAlterOperation>(operation),
                requiredParametersBlob(parameters.text),
            )?.let { return it }
        }
        val op = resolveOperationOrNull<MPSAlterOperation>(operation)
            ?: return McpCallOutcomes.record(unknownOperation<MPSAlterOperation>(operation))
        if (parameters.text.isBlank()) return McpCallOutcomes.record(missingAlterNodesParameters(op))
        rejectUnknownTopLevelParameters("mps_mcp_alter_nodes")?.let { return it }
        return mps_mcp_alter_nodes(op, parameters.text)
    }

    /**
     * Internal enum-typed entry point for [mps_mcp_alter_nodes]; the String overload above is the
     * registered `@McpTool` (see [resolveOperationOrNull] for the rationale).
     */
    suspend fun mps_mcp_alter_nodes(operation: MPSAlterOperation, parameters: String): String {
        // Also guarded here (in addition to the String wrapper above) so direct in-process callers
        // cannot reach the Gson parse with no object to parse: blank text decodes to a null
        // JsonObject (a bare `null` fails the parse). `rejectUnknownParameterKeys` already answers
        // that for the four operations with a key list, but MAKE has none and dereferenced it into
        // an opaque INTERNAL_ERROR. Recorded explicitly because this returns before `withMpsProject`,
        // the only other call site that reports the envelope to the call log (see McpCallOutcomes).
        if (parameters.isBlank()) return McpCallOutcomes.record(missingAlterNodesParameters(operation))
        return withMpsProject("Altering MPS nodes: $operation") { mpsProject ->
            val params = try {
                parseParametersBlob(parameters)
            } catch (e: Exception) {
                rethrowIfCancellation(e)
                return@withMpsProject invalidJson("Invalid JSON parameters: ${e.message}")
            } ?: return@withMpsProject missingAlterNodesParameters(operation)
            alterNodesParameterKeys(operation)?.let {
                params.rejectUnknownParameterKeys(operation.name, it)
                params.rejectMissingParameterKeys(operation.name, it)
            }

            when (operation) {
                MPSAlterOperation.MOVE_CHILD -> opMoveChild(params)
                MPSAlterOperation.MOVE_NODE_TO_PARENT -> opMoveNodeToParent(params)
                MPSAlterOperation.COPY_NODE -> opCopyNode(params)
                MPSAlterOperation.MAKE -> opMake(mpsProject, params)
                MPSAlterOperation.FIX_REFERENCES -> opFixReferences(mpsProject, params)
            }
        }
    }

    /**
     * Handles the read-only "node info" cases (GET_PARENT, GET_ROOT, GET_MODEL_FOR_NODE,
     * NODE_INDEX, SIBLINGS, GET_CHILD_ROLE, GET_TYPE, GET_EXPECTED_TYPE) — they all share the same boilerplate of
     * resolving a node from the 'nodeReference' parameter under a read action and then dispatching
     * to a small per-case body.
     */
    private suspend fun opNodeInfoRead(
        mpsProject: MPSProject,
        operation: MPSQueryOperation,
        params: JsonObject,
        maxInlineBytes: Int = DEFAULT_MAX_INLINE_BYTES
    ): String {
        val nodeReference = params.requiredParamString(PARAM_NODE_REFERENCE)
        // Read before the node is looked up, as EXPLAIN_TYPE does, so a bad value is rejected first.
        val maxRootNodes = when (operation) {
            MPSQueryOperation.GET_TYPE, MPSQueryOperation.GET_EXPECTED_TYPE -> params.maxRootNodesParameter()
            else -> DEFAULT_MAX_ROOT_NODES
        }
        return executeShortReadOnEdt(mpsProject) {
            val repo = mpsProject.repository
            val sNodeRef = resolveNodeReferencePreferringProject(mpsProject, nodeReference)
            val node = sNodeRef?.resolve(repo)
                ?: return@executeShortReadOnEdt errJson("Node '$nodeReference' not found", McpErrorCode.NOT_FOUND)

            when (operation) {
                MPSQueryOperation.GET_PARENT -> {
                    val parent = node.parent
                    if (parent != null) okJson(nodeInfoJson(parent, mpsProject)) else okJson("null")
                }
                MPSQueryOperation.GET_ROOT -> okJson(nodeInfoJson(node.containingRoot, mpsProject))
                MPSQueryOperation.GET_MODEL_FOR_NODE -> {
                    val model = node.model
                    if (model != null) okJson(modelReferenceJsonObject(model.reference, mpsProject))
                    else errJson("Node '$nodeReference' is not in a model")
                }
                MPSQueryOperation.NODE_INDEX -> opNodeIndex(node)
                MPSQueryOperation.SIBLINGS -> opSiblings(node, mpsProject, maxInlineBytes)
                MPSQueryOperation.GET_CHILD_ROLE -> opGetChildRole(node, mpsProject)
                MPSQueryOperation.GET_TYPE -> opGetType(node, maxRootNodes, mpsProject)
                MPSQueryOperation.GET_EXPECTED_TYPE -> opGetExpectedType(node, maxRootNodes, mpsProject)
                MPSQueryOperation.FIND_USAGES,
                MPSQueryOperation.FIND_INSTANCES -> errJson("Unsupported operation: $operation")
            }
        }
    }

    private fun opNodeIndex(node: SNode): String {
        val parent = node.parent ?: return errJson("Node is a root node")
        val link = node.containmentLink ?: return errJson("Node does not have a containment role")
        if (!link.isMultiple) return errJson("Node is not in a multiple role")
        return okJson(parent.getChildren(link).indexOf(node).toString())
    }

    private fun opSiblings(node: SNode, mpsProject: MPSProject, maxInlineBytes: Int): String {
        val parent = node.parent ?: return errJson("Node is a root node")
        val link = node.containmentLink ?: return errJson("Node does not have a containment role")
        if (!link.isMultiple) return errJson("Node is not in a multiple role")
        val siblings = parent.getChildren(link)
        val cache = ProjectMembershipCache(mpsProject)
        return finalizeResult("[" + siblings.joinToString(",") { nodeInfoJson(it, mpsProject, cache) } + "]", maxInlineBytes)
    }

    private fun opGetChildRole(node: SNode, mpsProject: MPSProject): String {
        val link = node.containmentLink ?: return errJson("Node is a root node or not in a containment role")
        return okJson(containmentLinkInfoJsonObject(link, mpsProject.repository, currentProject = mpsProject))
    }

    /**
     * The type the typesystem assigns to [node] as [rootScopedTypeOf] finds it, printed by [typeJsonObject];
     * `details.scope` says whether the root check or the one-node computation answered.
     */
    private fun opGetType(node: SNode, maxRootNodes: Int, mpsProject: MPSProject): String {
        val type = rootScopedTypeOf(node, maxRootNodes) { typeJsonObject(it, mpsProject) }
        return okJson(type.value ?: JsonNull.INSTANCE, warnings = listOfNotNull(type.warning), details = mapOf("scope" to type.scope))
    }

    /**
     * The type [node]'s context requires of it as [rootScopedExpectedTypeOf] finds it, printed by
     * [typeJsonObject]; `details.scope` says whether the root check or the parent's slice answered.
     */
    private fun opGetExpectedType(node: SNode, maxRootNodes: Int, mpsProject: MPSProject): String {
        val type = rootScopedExpectedTypeOf(node, maxRootNodes) { typeJsonObject(it, mpsProject) }
        return okJson(type.value ?: JsonNull.INSTANCE, warnings = listOfNotNull(type.warning), details = mapOf("scope" to type.scope))
    }

    private suspend fun opFindUsages(mpsProject: MPSProject, params: JsonObject, maxInlineBytes: Int): String {
        val nodeReference = params.requiredParamString(PARAM_NODE_REFERENCE)
        val scopeParam = params.paramString("scope") ?: "editable"
        val rootsOnly = params.paramBoolean("rootsOnly", default = false)
        val monitor = coroutineProgressMonitor()
        return executeBackgroundRead(mpsProject) {
            val repo = mpsProject.repository
            val sNodeRef = resolveNodeReferencePreferringProject(mpsProject, nodeReference)
            val node = sNodeRef?.resolve(repo)
                ?: return@executeBackgroundRead errJson("Node '$nodeReference' not found", McpErrorCode.NOT_FOUND)

            val (searchScope, rootFilter) = when (val r = buildSearchScope(mpsProject, scopeParam, params)) {
                is SearchScopeResolution.Ok -> r.scope to r.rootFilter
                is SearchScopeResolution.Err -> return@executeBackgroundRead r.errJson
            }

            val results = mutableSetOf<SNode>()
            findUsagesWithFallback(searchScope, setOf(node), monitor) { ref ->
                if (!monitor.isCanceled &&
                    (!rootsOnly || ref.sourceNode.parent == null) &&
                    (rootFilter == null || ref.sourceNode.containingRoot.reference in rootFilter)
                ) {
                    synchronized(results) {
                        results.add(ref.sourceNode)
                    }
                }
            }
            if (monitor.isCanceled) {
                errJson("Operation canceled")
            } else {
                val cache = ProjectMembershipCache(mpsProject)
                finalizeResult("[" + results.joinToString(",") { nodeInfoJson(it, mpsProject, cache) } + "]", maxInlineBytes)
            }
        }
    }

    private suspend fun opMoveChild(params: JsonObject): String {
        val nodeReference = params.paramString(PARAM_NODE_REFERENCE)
        val childRole = params.paramString("childRole")
        val childNodeRef = params.paramString(PARAM_CHILD_NODE_REF)
        val position = params.requiredParamInt("position")
        return moveNodeChild(nodeReference, childRole, childNodeRef, position)
    }

    private suspend fun opMoveNodeToParent(params: JsonObject): String {
        val nodeReference = params.requiredParamString(PARAM_NODE_REFERENCE)
        if (params.paramIsExplicitNull(PARAM_NEW_PARENT_REF)) {
            return errJson("Parameter 'newParentRef' must not be null", McpErrorCode.INVALID_REQUEST)
        }
        val newParentRef = params.paramString(PARAM_NEW_PARENT_REF)
        val role = params.paramString("role")
        val position = params.paramInt("position")
        val modelReference = params.paramString(PARAM_MODEL_REFERENCE)
        if (newParentRef != null && modelReference != null) {
            return errJson(
                "Pass either 'newParentRef' (with 'role') to move the node under another node, or 'modelReference' " +
                    "to make it a root of that model, not both",
                McpErrorCode.INVALID_REQUEST
            )
        }
        return moveNodeToParent(nodeReference, newParentRef, role, position, modelReference)
    }

    private suspend fun opCopyNode(params: JsonObject): String {
        val nodeReference = params.requiredParamString(PARAM_NODE_REFERENCE)
        return withMpsProject("Copying MPS node") { mpsProject ->
            executeShortCommandOnEdt(mpsProject) {
                val repo = mpsProject.repository
                val sNodeRef = resolveNodeReference(mpsProject, nodeReference) ?: resolveNodeReference(repo, nodeReference)
                val node = sNodeRef?.resolve(repo)
                    ?: return@executeShortCommandOnEdt errJson("Node '$nodeReference' not found", McpErrorCode.NOT_FOUND)

                // Refuse console nodes: the console model is throwaway, copying doesn't make sense.
                val sourceModel = node.model
                // The copy lands in the source's own model, so a transient source is a write to a read-only model.
                sourceModel?.let { transientModelRefusal(repo, it, "Node '$nodeReference'") }?.let { return@executeShortCommandOnEdt it }
                if (sourceModel != null && sourceModel !is EditableSModel) {
                    val module = sourceModel.module
                    val isConsole = module != null && !isModuleInProject(repo, sourceModel)
                    return@executeShortCommandOnEdt errJson(
                        if (isConsole) "Cannot copy a node from the MPS Console — console models are transient and do not support copy operations"
                        else "Source model is not editable",
                        McpErrorCode.NOT_EDITABLE
                    )
                }
                if (sourceModel != null && !isModelInSelectedProject(mpsProject, sourceModel)) {
                    return@executeShortCommandOnEdt crossProjectErr("Node '$nodeReference'")
                }

                // Create deep copy
                val copiedNode = CopyUtil.copy(node)

                val parentNode = node.parent
                if (parentNode == null) {
                    // Root node: add copy as a new root in the same model
                    val model = sourceModel
                        ?: return@executeShortCommandOnEdt errJson("Root node is not in an editable model", McpErrorCode.NOT_EDITABLE)
                    model.addRootNode(copiedNode)
                    saveModelAndModule(model)
                    okJson(nodeInfoJson(copiedNode, mpsProject))
                } else {
                    // Child node: check cardinality
                    val link = node.containmentLink
                    if (link == null || !link.isMultiple) {
                        return@executeShortCommandOnEdt errJson(
                            "Cannot copy a node in a single-child role '${link?.name ?: "unknown"}' — " +
                                "COPY_NODE is only supported for nodes in a multi-child collection role (cardinality 0..* or 1..*)",
                            McpErrorCode.INVALID_REQUEST
                        )
                    }
                    // Insert copy immediately after the original
                    parentNode.insertChildAfter(link, copiedNode, node)
                    val model = sourceModel
                        ?: return@executeShortCommandOnEdt errJson("Parent node is not in an editable model", McpErrorCode.NOT_EDITABLE)
                    saveModelAndModule(model)
                    okJson(nodeInfoJsonObjectWithIndex(copiedNode, mpsProject))
                }
            }
        }
    }

    internal sealed class MakeTargetResolution<M, U> {
        data class Ok<M, U>(
            val modelsToMake: Set<M>,
            val modulesToMake: Set<U>,
            val unresolvedModels: List<String>,
            val unresolvedModules: List<String>,
            val explicitModels: Set<M> = emptySet(),
            val explicitModules: Set<U> = emptySet(),
        ) : MakeTargetResolution<M, U>() {
            fun warnings(): List<String> = buildList {
                unresolvedModels.forEach { add("Unresolved model reference: $it") }
                unresolvedModules.forEach { add("Unresolved module reference: $it") }
            }
        }

        data class Invalid<M, U>(
            val message: String,
            val details: Map<String, Any?> = emptyMap(),
        ) : MakeTargetResolution<M, U>()
    }

    internal fun <M, U> resolveMakeTargets(
        requestedModels: List<String>,
        requestedModules: List<String>,
        wholeProject: Boolean,
        allProjectModels: () -> Iterable<M>,
        allProjectModules: () -> Iterable<U>,
        resolveModel: (String) -> M?,
        resolveModule: (String) -> U?,
        moduleOfModel: (M) -> U?,
        modelsOfModule: (U) -> Iterable<M>,
    ): MakeTargetResolution<M, U> {
        if (!wholeProject && requestedModels.isEmpty() && requestedModules.isEmpty()) {
            return MakeTargetResolution.Invalid(
                "No model or module references were provided. " +
                    "Expected one of: 'models' (array of persistent model references), " +
                    "'modules' (array of persistent module references), or 'wholeProject': true.",
                mapOf("expectedParameters" to MAKE_PARAMETER_SCHEMA),
            )
        }

        val modelsToMake = linkedSetOf<M>()
        val modulesToMake = linkedSetOf<U>()
        val explicitModels = linkedSetOf<M>()
        val explicitModules = linkedSetOf<U>()
        val unresolvedModels = mutableListOf<String>()
        val unresolvedModules = mutableListOf<String>()

        if (wholeProject) {
            val projectModules = allProjectModules().toList()
            modulesToMake.addAll(projectModules)
            explicitModules.addAll(projectModules)
            modelsToMake.addAll(allProjectModels())
        } else {
            requestedModels.forEach { requestedModel ->
                val model = try {
                    resolveModel(requestedModel)
                } catch (e: Exception) {
                    rethrowIfCancellation(e)
                    null
                }
                if (model == null) {
                    unresolvedModels.add(requestedModel)
                } else {
                    modelsToMake.add(model)
                    explicitModels.add(model)
                    moduleOfModel(model)?.let { modulesToMake.add(it) }
                }
            }
            requestedModules.forEach { requestedModule ->
                val module = try {
                    resolveModule(requestedModule)
                } catch (e: Exception) {
                    rethrowIfCancellation(e)
                    null
                }
                if (module == null) {
                    unresolvedModules.add(requestedModule)
                } else {
                    modulesToMake.add(module)
                    explicitModules.add(module)
                    modelsToMake.addAll(modelsOfModule(module))
                }
            }
        }

        if (!wholeProject && modelsToMake.isEmpty() && modulesToMake.isEmpty()) {
            return MakeTargetResolution.Invalid(
                "None of the requested models or modules could be resolved",
                mapOf(
                    "unresolvedModels" to unresolvedModels,
                    "unresolvedModules" to unresolvedModules,
                ),
            )
        }

        return MakeTargetResolution.Ok(
            modelsToMake = modelsToMake,
            modulesToMake = modulesToMake,
            unresolvedModels = unresolvedModels,
            unresolvedModules = unresolvedModules,
            explicitModels = explicitModels,
            explicitModules = explicitModules,
        )
    }

    /**
     * Omitted-`parameters` rejection for [mps_mcp_alter_nodes] (study D29). The observed call put
     * MAKE's own arguments at the top level, where the binder drops them, so the message says the
     * arguments belong inside the object and lists that operation's keys. The near-miss spellings
     * are phrased conditionally: the binder cannot report which keys it dropped, so this must stay
     * true for the caller who sent nothing at all.
     */
    private fun missingAlterNodesParameters(operation: MPSAlterOperation): String {
        if (operation == MPSAlterOperation.MAKE) {
            // MAKE_INPUT_INVALID, not INVALID_REQUEST: MAKE input rejections are classified
            // under that code (the contract D14b records), and an `expectedParameters` map rides
            // along as it does on opMake's unknown-key rejection. Using INVALID_REQUEST here would
            // put the most common MAKE input error in a different class from the rest.
            return makeInputInvalid(
                "'parameters' is required for MAKE, and MAKE's own arguments belong inside that " +
                    "object (keys: ${MAKE_PARAMETER_KEYS.joinToString(", ")}). Anything sent at " +
                    "the top level instead is dropped before the call reaches this tool, so a " +
                    "'rebuild' put there never arrives — and 'moduleName' is not a key here at " +
                    "all: a module list is 'modules', inside the object.",
                mapOf("expectedParameters" to MAKE_PARAMETER_SCHEMA, "missingParameters" to listOf("parameters")),
            )
        }
        // Every non-MAKE operation requires at least 'nodeReference', so the key list is never
        // empty; alterNodesParameterKeys returns null for MAKE alone, handled above.
        val keys = alterNodesParameterKeys(operation)?.canonical.orEmpty()
        return errJson(
            "'parameters' is required for ${operation.name}, and its arguments belong inside that " +
                "object (keys: ${keys.joinToString(", ")}).",
            McpErrorCode.INVALID_REQUEST,
            // Same key as rejectMissingParameters, so the study counts this case alike (D43).
            mapOf("missingParameters" to listOf("parameters")),
        )
    }

    private suspend fun opMake(mpsProject: MPSProject, params: JsonObject): String {
        val unknownKeys = params.keySet().filter { it !in MAKE_PARAMETER_KEYS && it !in TOLERATED_PARAMETER_KEYS }
        if (unknownKeys.isNotEmpty()) {
            val suggestions = unknownKeys.associateWith { suggestParameterName(it, MAKE_PARAMETER_KEYS) }
            val parts = unknownKeys.map { key ->
                val suggestion = suggestions[key]
                if (suggestion != null) "'$key' (did you mean '$suggestion'?)" else "'$key'"
            }
            return makeInputInvalid(
                "Unknown parameter${if (unknownKeys.size > 1) "s" else ""}: ${parts.joinToString(", ")}. " +
                    "Expected keys: ${MAKE_PARAMETER_KEYS.joinToString(", ") { "'$it'" }}.",
                mapOf(
                    "unknownParameters" to unknownKeys,
                    "suggestions" to suggestions.filterValues { it != null },
                    "expectedParameters" to MAKE_PARAMETER_SCHEMA,
                ),
            )
        }

        // getAsJsonArray casts the member unchecked, so a non-array value (e.g. "models": "foo"
        // instead of ["foo"], or "models": null) throws ClassCastException — surfacing as an opaque
        // internal failure instead of a clean MAKE_INPUT_INVALID. Validate the type explicitly.
        val modelsElem = params.get("models")?.takeIf { !it.isJsonNull }
        val modulesElem = params.get("modules")?.takeIf { !it.isJsonNull }
        if (modelsElem != null && !modelsElem.isJsonArray) {
            return makeInputInvalid("Parameter 'models' must be a JSON array of model references, e.g. {\"models\": [\"<modelRef>\"]}")
        }
        if (modulesElem != null && !modulesElem.isJsonArray) {
            return makeInputInvalid("Parameter 'modules' must be a JSON array of module references, e.g. {\"modules\": [\"<moduleRef>\"]}")
        }
        val modelsArray = modelsElem?.asJsonArray
        val modulesArray = modulesElem?.asJsonArray
        val rebuild = params.paramBoolean("rebuild", default = false)
        val wholeProject = params.paramBoolean("wholeProject", default = false)
        val saveTransientModels = params.get("saveTransientModels")?.takeUnless { it.isJsonNull }
            ?.let { params.paramBoolean("saveTransientModels", default = false) }

        if (wholeProject && (modelsArray != null || modulesArray != null)) {
            return errJson("Parameters 'models' and 'modules' must not be provided when 'wholeProject' is true")
        }
        // The empty-scope case (no wholeProject, no models, no modules) is reported by
        // resolveMakeTargets below as MAKE_INPUT_INVALID — keep the check in one place.

        val requestedModels = modelsArray?.map {
            if (!it.isJsonPrimitive || !it.asJsonPrimitive.isString) {
                return makeInputInvalid("All 'models' entries must be strings")
            }
            it.asString
        } ?: emptyList()
        val requestedModules = modulesArray?.map {
            if (!it.isJsonPrimitive || !it.asJsonPrimitive.isString) {
                return makeInputInvalid("All 'modules' entries must be strings")
            }
            it.asString
        } ?: emptyList()

        val targetResolution = executeBackgroundRead(mpsProject) {
            resolveMakeTargets(
                requestedModels = requestedModels,
                requestedModules = requestedModules,
                wholeProject = wholeProject,
                allProjectModels = { mpsProject.scope.models },
                allProjectModules = { mpsProject.projectModulesWithGenerators },
                resolveModel = { resolveModel(mpsProject, it, projectOnly = true) },
                resolveModule = { resolveModule(mpsProject, it, projectOnly = true) },
                moduleOfModel = { it.module },
                modelsOfModule = { it.models },
            )
        }
        val resolvedTargets = when (targetResolution) {
            is MakeTargetResolution.Invalid -> return makeInputInvalid(targetResolution.message, targetResolution.details)
            is MakeTargetResolution.Ok -> targetResolution
        }

        // Pass explicit models separately from module/wholeProject targets so pure `models: [...]`
        // requests do not sweep sibling or owned-generator models into MResource, and module/project
        // requests with rebuild=false can filter module models by generationRequired (D155).
        val makeResult = performMake(
            mpsProject,
            resolvedTargets.explicitModels.toList(),
            resolvedTargets.explicitModules.toList(),
            rebuild,
            saveTransientModels,
        )
        val result = mutableMapOf<String, Any>()
        result["success"] = makeResult.success
        result["message"] = makeResult.message
        // Distinguishes "build succeeded but language runtime is still stale" from full success
        // so chained calls (scaffold_editor, get_concept_details) can decide to rebuild
        // (`rebuild=true`) instead of hitting a hollow descriptor downstream.
        result["runtimeReady"] = makeResult.runtimeReady
        // A rebuilt language is what makes its new migration scripts visible; tell the caller here,
        // since the Migration Assistant no longer opens on its own while an agent drives the IDE.
        makeResult.migrationsPending?.let { pending ->
            result["migrationsPending"] = pending
            if (pending > 0) {
                result["migrationsHint"] = "$pending migration(s) are pending in this project. List them with " +
                    "mps_mcp_run_migrations (operation CHECK), then apply them with operation APPLY."
            }
        }
        if (makeResult.details.isNotEmpty()) {
            result["details"] = makeResult.details
        }
        makeResult.transientModels?.let { result["transientModels"] = it }
        val warnings = resolvedTargets.warnings() + listOfNotNull(TRANSIENT_MODELS_KEPT_WARNING.takeIf { makeResult.transientModels?.saved == true })
        if (warnings.isNotEmpty()) {
            result["warnings"] = warnings
        }
        return finalizeResult(Gson().toJson(result))
    }

    private suspend fun opFixReferences(mpsProject: MPSProject, params: JsonObject): String {
        val nodeReference = params.requiredParamString(PARAM_NODE_REFERENCE)
        return executeShortCommandOnEdt(mpsProject) {
            val (node, model, console) = when (
                val r = resolveEditableNodeAllowingConsole(mpsProject, nodeReference)
            ) {
                is ConsoleAwareResolution.Ok -> Triple(r.node, r.model, r.console)
                is ConsoleAwareResolution.Err -> return@executeShortCommandOnEdt r.errJson
            }
            val result = performFixReferences(mpsProject, node)
            val warn = if (result.fixed > 0 || result.repointed > 0) {
                persistOrRefreshConsole(model, console)
            } else null
            okJson(jsonObject {
                addProperty("fixed", result.fixed)
                addProperty("repointed", result.repointed)
                addProperty("stillBroken", result.stillBroken)
                addProperty("message", result.message)
            }, warnings = listOfNotNull(warn))
        }
    }

    private enum class Projection(val label: String) { TEXT("text"), HTML("HTML"), IMAGE("an image") }

    /** An image painted on the EDT, encoded and written to a file after the read action. */
    private class PaintedImage(val image: BufferedImage, val details: Map<String, Any?>, val warnings: List<String>)

    /** An HTML page and the painted editor it cuts images from, written to a temp directory after the read action. */
    private class HtmlBundle(val html: String, val image: BufferedImage, val details: MutableMap<String, Any?>, val warnings: List<String>)

    suspend private fun showNodeAppearance(
        nodeReference: String,
        projection: Projection,
        maxInlineBytes: Int = DEFAULT_MAX_INLINE_BYTES,
        editorHints: List<String>? = null,
    ): String {
        return withMpsProject("Getting MPS node ${projection.label} representation") { mpsProject ->
            val result: Any = executeShortReadOnEdt(mpsProject) {
                val repo = mpsProject.repository
                val sNodeRef = resolveNodeReferencePreferringProject(mpsProject, nodeReference)
                val node = sNodeRef?.resolve(repo)
                    ?: return@executeShortReadOnEdt unresolvedPrintNode(mpsProject, nodeReference, parsedAsNode = sNodeRef != null)

                val catalog = EditorHintCatalog.forNode(node, repo)
                val warnings = mutableListOf<String>()
                val hintsBlock = linkedMapOf<String, Any?>()
                var compactHints = true
                val applied = if (editorHints == null) {
                    hintsBlock["source"] = "projectSettings"
                    hintsBlock["applied"] = projectEditorHints(mpsProject)
                    null
                } else {
                    resolveRequestedEditorHints(editorHints, catalog, repo, warnings).also {
                        compactHints = warnings.isEmpty()
                        hintsBlock["source"] = "request"
                        hintsBlock["applied"] = it
                    }
                }
                if (compactHints) {
                    val (shown, hidden) = catalog.compactListing()
                    hintsBlock["available"] = shown
                    if (hidden > 0) hintsBlock["hiddenCount"] = hidden
                } else {
                    hintsBlock["available"] = catalog.fullListing()
                }
                if (catalog.unloadedLanguages.isNotEmpty()) hintsBlock["unloadedLanguages"] = catalog.unloadedLanguages

                withHeadlessEditor(repo, node, applied?.toTypedArray()) { ctx ->
                    val component = ctx.editorComponent as HeadlessEditorComponent
                    val details = linkedMapOf<String, Any?>("editorHints" to hintsBlock)
                    val omitted = if (projection == Projection.TEXT) NonTextCells.collect(component.rootCell) else emptyList()
                    val shownAs = LinkedHashMap<EditorCell, String>()
                    val text = try {
                        when (projection) {
                            Projection.HTML -> {
                                // Paint first: painting moves some cells (a fraction bar takes its parent's width).
                                val painted = EditorImageRenderer.paint(component, paintableComponentCells(component))
                                val afterPaint = NonTextCells.collect(component.rootCell)
                                val page = EditorHtmlRenderer.render(component.rootCell, node, afterPaint, component.background, component.foreground)
                                details["image"] = painted.details
                                reportNonTextCells(afterPaint, page.shownAs, details, warnings)
                                if (page.missing.isNotEmpty()) {
                                    val texts = page.missing.take(5).joinToString(", ") { (it as? EditorCell_Label)?.renderedText?.let { t -> "'$t'" } ?: it.javaClass.simpleName }
                                    logger.warn("HTML page of $nodeReference misses ${page.missing.size} cell(s): $texts")
                                    warnings += "${page.missing.size} cell(s) of the projection are missing from the page ($texts); " +
                                        "read editor.png or PLAIN TEXT for them"
                                }
                                return@withHeadlessEditor HtmlBundle(page.html, painted.image, details, warnings + painted.warnings)
                            }
                            Projection.TEXT -> trimTrailingWhitespace(renderPlainText(component, omitted, shownAs, details, warnings))
                            Projection.IMAGE -> {
                                val painted = EditorImageRenderer.paint(component, paintableComponentCells(component))
                                details["image"] = painted.details
                                return@withHeadlessEditor PaintedImage(painted.image, details, warnings + painted.warnings)
                            }
                        }
                    } catch (e: RuntimeException) {
                        rethrowIfCancellation(e)
                        logger.warn("Rendering ${projection.label} of $nodeReference failed", e)
                        return@withHeadlessEditor errJson(
                            "The editor of this node cannot be rendered as ${projection.label} ($e). " +
                                "Retry with format ${if (projection == Projection.TEXT) "JSON" else "\"PLAIN TEXT\""}.",
                            McpErrorCode.INTERNAL_ERROR,
                        )
                    }
                    graphicalCellsWarning(component)?.let(warnings::add)
                    reportNonTextCells(omitted, shownAs, details, warnings)
                    finalizeResult(JsonPrimitive(text).toString(), maxInlineBytes, details, warnings)
                }
            }
            when (result) {
                is PaintedImage -> writePngResult(result)
                is HtmlBundle -> writeHtmlBundle(result)
                else -> result as String
            }
        }
    }

    /** `index.html` and `editor.png` in a fresh temp directory; `data` is the page's path. */
    private fun writeHtmlBundle(bundle: HtmlBundle): String {
        var dir: File? = null
        return try {
            dir = Files.createTempDirectory("mps-node-html-").toFile()
            // Registered before the files: deleteOnExit runs in reverse order, so the files go first, then the directory.
            dir.deleteOnExit()
            val page = File(dir, EditorHtmlRenderer.PAGE).also { it.deleteOnExit() }
            val image = File(dir, EditorHtmlRenderer.IMAGE).also { it.deleteOnExit() }
            page.writeText(bundle.html, Charsets.UTF_8)
            if (!ImageIO.write(bundle.image, "png", image)) throw IOException("no PNG writer")
            val details = linkedMapOf<String, Any?>()
            details["html"] = linkedMapOf(
                "directory" to dir.absolutePath,
                "files" to linkedMapOf(EditorHtmlRenderer.PAGE to page.length(), EditorHtmlRenderer.IMAGE to image.length()),
            )
            details.putAll(bundle.details)
            okJson(JsonPrimitive(page.absolutePath), warnings = bundle.warnings, details = details)
        } catch (e: IOException) {
            logger.warn("Failed to save the HTML bundle to a temporary directory", e)
            dir?.deleteRecursively()
            errJson("Failed to save the HTML page to a temporary directory: ${e.message}")
        }
    }

    private fun writePngResult(painted: PaintedImage): String {
        return try {
            val file = File.createTempFile("mps-node-", ".png")
            file.deleteOnExit()
            ImageIO.write(painted.image, "png", file)
            okJson(JsonPrimitive(file.absolutePath), warnings = painted.warnings, details = painted.details)
        } catch (e: IOException) {
            logger.warn("Failed to save the node image to a temporary file", e)
            errJson("Failed to save the image to a temporary file: ${e.message}")
        }
    }

    /**
     * `renderText()` of the root cell ([CellPlainText], which keeps the rows of a vertical block inside an indent
     * line), unless the projection is two-dimensional (a table, a superscript layout, a cell without text): then the
     * cell geometry is laid out as a character grid ([CellGridText]), which keeps the columns and rows `renderText()`
     * collapses and draws brackets, rules and `⟦n⟧` placeholders. [shownAs] receives how each of the [omitted] cells
     * appears in the grid. The caller trims trailing whitespace from the result.
     */
    private fun renderPlainText(
        component: EditorComponent,
        omitted: List<NonTextCells.Omitted>,
        shownAs: MutableMap<EditorCell, String>,
        details: MutableMap<String, Any?>,
        warnings: MutableList<String>,
    ): String {
        val root = component.rootCell
        val reason = CellGridText.gridReason(root, omitted) ?: return CellPlainText.render(root)
        val grid = try {
            CellGridText.render(root, omitted)
        } catch (e: RuntimeException) {
            rethrowIfCancellation(e)
            logger.warn("Grid text rendering failed", e)
            null
        }
        if (grid == null) {
            warnings += "Because $reason, the text should be a character grid, but it could not be built; fell back to the plain " +
                "text rendering, which may collapse table columns and stacked cells (use format IMAGE)"
            return CellPlainText.render(root)
        }
        details["textRenderer"] = "grid"
        shownAs += grid.shownAs
        warnings += "Rendered as a character grid from the cell geometry because $reason" +
            if (grid.brackets > 0) "; ⎡⎢⎣ ⎤⎥⎦ (⁅ ⁆ on one row) are brackets the editor draws around ${grid.brackets} box(es)" else ""
        return grid.text
    }

    /**
     * `details.omittedCells` and a warning for the cells the text or HTML leaves out because they have no textual form
     * (a fraction bar, an image, a Swing component), so a reader does not take the text for the whole projection. The
     * large graphical Swing cells [graphicalCellsWarning] already names are listed but not counted again in the warning.
     */
    private fun reportNonTextCells(
        omitted: List<NonTextCells.Omitted>,
        shownAs: Map<EditorCell, String>,
        details: MutableMap<String, Any?>,
        warnings: MutableList<String>,
    ) {
        if (omitted.isEmpty()) return
        details["omittedCells"] = NonTextCells.details(omitted, shownAs)
        val (shown, missing) = omitted.partition { it.cell in shownAs }
        if (shown.isNotEmpty()) warnings += NonTextCells.shownWarning(shown, shownAs)
        val unwarned = missing.filterNot { val cell = it.cell; cell is EditorCell_WithComponent && isGraphicalCell(cell) }
        if (unwarned.isNotEmpty()) warnings += NonTextCells.warning(unwarned)
    }

    private fun paintableComponentCells(component: EditorComponent): List<EditorCell_WithComponent> =
        component.cellTracker.componentCells.filter { it !is EditorCell_ContextAssistantComponent }

    /** The hints the project-wide setting enables, which a headless editor applies when given none. */
    private fun projectEditorHints(mpsProject: MPSProject): List<String> =
        ConceptEditorHintSettingsComponent.getInstance(mpsProject.project)?.state?.enabledHints.orEmpty().sorted()

    /**
     * The FQ names of [values] (FQ names or short ids), looked up in [catalog] and, for a value it does not know, in every
     * deployed language (with a warning). An unknown or ambiguous value fails the call with the node's catalog.
     */
    private fun resolveRequestedEditorHints(
        values: List<String>,
        catalog: EditorHintCatalog,
        repo: SRepository,
        warnings: MutableList<String>,
    ): List<String> {
        var global: EditorHintCatalog? = null
        val resolved = linkedSetOf<String>()
        val problems = mutableListOf<String>()
        for (value in values.map { it.trim() }.filter { it.isNotEmpty() }) {
            var match = catalog.find(value)
            var outside = false
            if (match is EditorHintCatalog.Match.Missing) {
                val all = global ?: EditorHintCatalog.global(repo).also { global = it }
                match = all.find(value)
                outside = true
            }
            when (match) {
                is EditorHintCatalog.Match.Found -> {
                    resolved += match.entry.fqName
                    if (outside) warnings += "Editor hint '${match.entry.fqName}' is declared by ${match.entry.language}, " +
                        "which this node's model does not use; applied anyway"
                }
                is EditorHintCatalog.Match.Ambiguous ->
                    problems += "'$value' is ambiguous (${match.candidates.joinToString(", ")}); pass the FQ name"
                EditorHintCatalog.Match.Missing ->
                    problems += "'$value' is not declared by any loaded language"
            }
        }
        if (problems.isNotEmpty()) {
            throw McpUserException(
                McpErrorCode.INVALID_REQUEST,
                "Unknown editorHints: ${problems.joinToString("; ")}. details.editorHints.available lists the hints of this node's model.",
                mapOf("editorHints" to mapOf("available" to catalog.fullListing())),
            )
        }
        return resolved.toList()
    }

    /**
     * A warning naming the Swing or diagram cells of [component] that neither text nor HTML can show; the context-assistant
     * cell and small widgets (buttons, icons) are not counted.
     */
    private fun graphicalCellsWarning(component: EditorComponent): String? {
        val classes = paintableComponentCells(component).filter(::isGraphicalCell).map { it.javaClass.simpleName }
        if (classes.isEmpty()) return null
        return "${classes.size} graphical cell(s) (${classes.distinct().sorted().joinToString(", ")}) have no textual form; use format IMAGE"
    }

    private fun isGraphicalCell(cell: EditorCell_WithComponent): Boolean {
        if (generateSequence<Class<*>>(cell.javaClass) { it.superclass }.any { it.simpleName in GRAPHICAL_CELL_CLASSES }) return true
        val size = cell.component?.preferredSize ?: return false
        return size.width >= GRAPHICAL_CELL_MIN_SIZE && size.height >= GRAPHICAL_CELL_MIN_SIZE
    }

    /**
     * Wall-clock budget for a module-scope check, measured from tool entry and tested between models:
     * well inside [MODEL_OPERATION_TIMEOUT_MS], so a long sweep answers with what it checked instead
     * of losing the finished read to MODAL_BLOCKED (D63). A test sets it to 0.
     */
    internal var moduleCheckBudgetMs: Long = MODULE_CHECK_BUDGET_MS

    @McpTool
    @McpDescription(
        """
        Validates an MPS node (and its descendants), an MPS model, or an MPS module. Accepts an SNodeReference, an SModelReference or a qualified model name (the same form `mps_mcp_get_project_structure` `startingPoint` accepts), or a module reference (`<uuid>(name)`) or module name. Pass any of these in `nodeReference` — there is no `modelReference` or `moduleReference` parameter. Returns `data:"no problems found"` when all relevant checks ran and no problems were found; if unchecked subtrees exist, `data` instead says `no problems found in checked nodes (N subtree(s) unchecked: one or more typesystem, constraints, scope or target-concept checks were skipped)`. Otherwise the problem tree: `data` is inline when the serialized report is <= `maxInlineBytes` (default 20000), and a temp-file path above that.
        `info` items (advice such as `It's recommended to use string type`) never make an answer unclean: every verdict and report groups those of the checked scope in `details.infoMessages` (`[{severity, message, count, node, nodeConcept?, nodeName?, moreNodes?, quickFixIds?}]`, at most 5, `moreInfoMessages` when cut; not counted toward `maxInlineBytes`), including those a report also prints on the nodes it lists. `quickFixIds` (up to 3) are the fixes on `node`: apply one with `mps_mcp_apply_intention(nodeReference=node, intentionId=<id>)`.
        A **model reference is exhaustive and is the preferred scope**: it validates the model itself (imports, used languages, devkits) AND runs the full checker stack on every root, so there is no need to follow up with a per-root check. Both the clean and the problem answer carry `details.scope:"model"` and `details.rootsChecked:<N>` stating the coverage; the problem report is the model object plus a `roots` array, one entry per root with problems (`root`, `name`, `concept`, `errors`, `warnings`, and `nodes`/`tree` per `onlyNodesWithProblems`). Pass `perRoot=true` to get `data` as one line per root instead — `[{root, name, concept, errors, warnings}]` for every root, clean ones included — which replaces N single-root calls with one. A row with problems adds `messages`, its distinct problem texts `[{severity, message, count, node, nodeConcept?, nodeName?, nodes?, moreNodes?, hasQuickFixes?}]` (capped at `details.messagesPerRow`, with `moreMessages` when cut); `nodeConcept` / `nodeName` say which node `node` is, `nodes` lists the distinct nodes of a message reported on more than one as `{reference, concept?, name?}` (capped at `details.nodesPerMessage`) and `moreNodes` counts the distinct nodes not listed in `node`/`nodes`, so there is no need to re-check a root to read the texts or find the nodes. Re-check one only to list its quick fixes; model-level problems are in `details.modelProblems`.
        A **module reference or module name** checks the module itself and every model it owns (a language's generators included, stub and `@descriptor` models excluded) in one call, with `details.scope:"module"`, `modulesChecked`, `modelsChecked` and `rootsChecked` — do not follow a clean module with per-model checks. Module-level warnings are listed in `details.moduleProblems` but do not make the module unclean. Problems come back as the module object with a `models` array of model reports; `perRoot=true` gives `[{model, name, rootsChecked, errors, warnings}]` per model. A row with problems adds `messages`, its distinct problem texts `[{severity, message, count, node?, nodeConcept?, nodeName?, nodes?, moreNodes?, hasQuickFixes?}]` (`nodes` and `moreNodes` as for a model), so there is no need to re-check a model or root to read them or find their nodes; model-level error/warning problems are merged into their model's row, whereas at model scope they go to `details.modelProblems`. A sweep that would run too long stops early with `details.truncated` and `details.modelsNotChecked`.
        `onlyNodesWithProblems=true` (default) yields a flat list of nodes with problems; `onlyNodesWithProblems=false` returns the full subtree with `problems` arrays attached to every level. Each problem may carry a `quickFixes` array (`id`, `description`, `autoApplicable`); apply one with `mps_mcp_apply_intention(nodeReference=<the node's reference>, intentionId=<id>)`. A typesystem, constraints or scope problem may also carry `rules: [{rule, ruleReference, statement}]` — the rule root that reported it (and the reporting node inside it) first, then the rules a type inequality was nested in. Subtrees the typesystem checkers skip (marked `IDontApplyTypesystemRules`) or the constraints, scope and target-concept checkers skip (`ISkipConstraintsChecking`) — e.g. commented-out code — are counted as `uncheckedSubtrees` in `details` and in each root or model summary; a clean verdict then says so in `warnings`. Set `autoApplyQuickFixes=true` to run every problem (`info` items included) carrying exactly one auto-applicable fix within the given node's subtree (node/root branch only) before returning the final report; applied fixes' descriptions appear in `details.appliedQuickFixes`; fixes that threw during execution appear in `details.failedQuickFixes`; an auto-applicable fix that can change the code's meaning (BaseLanguage's "Fix syntax tree operation priorities", which rotates an expression tree) is not applied and appears with its reason in `details.skippedQuickFixes`. Note: applied fixes may write outside the target model; only the target model is saved automatically. As in the MPS editor, a problem that an `ISuppressErrors` node suppresses (the problem node, an ancestor, or an attribute of either: a `SuppressErrorsAnnotation`, the `before`/`result` trees of an `EditorTestCase`, template macros) is not reported; by default that covers constraints, typesystem and cardinality problems, not unresolved references, and lang.test's `has error`/`has warning` annotations never hide the problems they expect. Besides the standard structure/constraints/typesystem checkers, this also decodes the encoded feature ids on attribute nodes — `PropertyAttribute.propertyId` (used by `PropertyMacro`) and `LinkAttribute.linkId` (used by `ReferenceMacro`) — and flags a malformed, blank, or non-resolving id here instead of letting it surface only as an opaque generation-time error. See `mps-mcp-workflow/references/analysis-tools.md` for the output schema.
    """
    )
    suspend fun mps_mcp_check_root_node_problems(
        @McpDescription("Required. Persistent form of SNodeReference or SModelReference, a qualified model name (the same form mps_mcp_get_project_structure startingPoint accepts), or a module reference (<uuid>(name)) or module name. Pass any of these here — there is no modelReference or moduleReference parameter.") nodeReference: String = "",
        @McpDescription("If true, returns only nodes with problems in a list instead of a full tree (default = true)") onlyNodesWithProblems: Boolean = true,
        @McpDescription("If true, apply every problem carrying exactly one auto-applicable fix within the node's subtree (node/root branch only) before returning the final report (default = false)") autoApplyQuickFixes: Boolean = false,
        @McpDescription("Inline the problem report in `data` when it is at most this many characters; larger reports are saved to a temp file whose path is returned instead (default 20000).") maxInlineBytes: Int = DEFAULT_MAX_INLINE_BYTES,
        @McpDescription("Model and module references only: if true, `data` is one compact entry per root of a model — `[{root, name, concept, errors, warnings, messages?}]` — or per model of a module — `[{model, name, rootsChecked, errors, warnings, messages?}]` — clean ones included, with distinct problem `messages` (`[{severity, message, count, node?, nodeConcept?, nodeName?, nodes?, moreNodes?, hasQuickFixes?}]`; `nodeConcept` / `nodeName` say which node `node` is; `nodes` lists the distinct nodes of a message reported on more than one as `{reference, concept?, name?}`, `moreNodes` counts those not listed) on rows that have problems, instead of the problem tree (default = false). Ignored for a node reference.") perRoot: Boolean = false
    ): String {
        rejectMissingParameters(
            "mps_mcp_check_root_node_problems",
            RequiredParameter(
                "nodeReference",
                nodeReference,
                "a node reference, a model reference or qualified model name, or a module reference or module name — " +
                    "all of them go under nodeReference, since this tool has no modelReference or moduleReference parameter",
            ),
        )?.let { return it }
        rejectUnknownTopLevelParameters("mps_mcp_check_root_node_problems")?.let { return it }
        // Taken before the dispatch: the modal timeout also covers the wait for the EDT (auto-apply)
        // and the read lock, so a budget that started in the body could still overrun it.
        val deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(moduleCheckBudgetMs)
        return withMpsProject("Checking MPS problems") { mpsProject ->
            // Auto-apply mutates the model, so it needs a write command; the default (report-only)
            // mode only reads, and runs in a background read action like the editor highlighter does:
            // checkers may call into the platform in ways that are forbidden on the EDT (e.g. the
            // naming-policy check calls Grazie's language detector, whose lazy initialisation uses
            // runBlockingCancellable; MPS-40556).
            if (autoApplyQuickFixes) {
                executeShortCommandOnEdt(mpsProject) { checkRootNodeProblemsBody(mpsProject, nodeReference, onlyNodesWithProblems, applyFixes = true, maxInlineBytes = maxInlineBytes, perRoot = perRoot, deadline = deadline) }
            } else {
                executeBackgroundRead(mpsProject) { checkRootNodeProblemsBody(mpsProject, nodeReference, onlyNodesWithProblems, applyFixes = false, maxInlineBytes = maxInlineBytes, perRoot = perRoot, deadline = deadline) }
            }
        }
    }

    private fun checkRootNodeProblemsBody(
        mpsProject: MPSProject,
        nodeReference: String,
        onlyNodesWithProblems: Boolean,
        applyFixes: Boolean,
        maxInlineBytes: Int = DEFAULT_MAX_INLINE_BYTES,
        perRoot: Boolean = false,
        deadline: Long,
    ): String {
        val repo = mpsProject.repository

        // Try resolving as node reference; `r:<uuid>/<node-id>` without the model name is completed by its uuid (D271).
        val sNodeRef = try {
            withoutInvalidModule(PersistenceFacade.getInstance().createNodeReference(completeNamelessModelReference(repo, nodeReference)?.text ?: nodeReference))
        } catch (e: Exception) {
            rethrowIfCancellation(e)
            null
        }
        val node = sNodeRef?.resolve(repo)

        if (node != null) {
            val nodeScopeWarnings = listOfNotNull(
                if (perRoot) "perRoot applies only to model and module references; ignored for node reference '$nodeReference'" else null,
            ) + deprecatedRoleContentWarnings(listOf(node), repo) + staleLanguageWarnings(listOf(node.containingRoot), mpsProject)
            val nodeRef = node.reference
            val root = node.containingRoot
            val rootRef = root.reference
            var problems: Map<SNode, List<NodeReportItem>> = runRootCheckers(mpsProject, root, repo)

            // Auto-apply the auto-applicable fixes, then re-check once so the returned report is the
            // final ground truth. The agent is the outer loop: if the fresh report still exposes
            // auto-applicable fixes, it calls again.
            val details: MutableMap<String, Any?> = if (applyFixes) {
                // Auto-apply writes the model, so guard editability + project membership like the
                // other write tools before mutating anything.
                val model = root.model
                model?.let { transientModelRefusal(repo, it, "Cannot auto-apply quick fixes: node '$nodeReference'") }?.let { return it }
                if (model !is EditableSModel) {
                    return errJson(
                        "Cannot auto-apply quick fixes: the model containing '$nodeReference' is not editable",
                        McpErrorCode.NOT_EDITABLE,
                    )
                }
                // Detect the console case before the cross-project guard: the console temp model
                // belongs to no project, so isModelInSelectedProject would yield a misleading
                // "belongs to a different project" error. Under this command the resolve never creates
                // the Console's lazy content (MPS-40309): without content there is no console model,
                // so the node cannot be console content.
                val isConsole = when (val r = resolveConsoleEditableTab(mpsProject.project)) {
                    is ConsoleResolution.Ok -> r.consoleModel.reference == model.reference
                    is ConsoleResolution.Err -> false
                }
                if (isConsole) {
                    return errJson(
                        "Auto-apply is not supported for MPS Console content; apply fixes individually with mps_mcp_apply_intention",
                        McpErrorCode.INVALID_REQUEST,
                    )
                }
                if (!isModelInSelectedProject(mpsProject, model)) {
                    return crossProjectErr("Node '$nodeReference'")
                }
                // Scope auto-apply to the requested node's subtree: the checkers run root-wide, but
                // the returned report is scoped to `node`, so applying fixes on sibling/ancestor
                // nodes outside the subtree would mutate and save changes the report never shows.
                val scopedProblems = problems.filterKeys { isSameOrDescendantOf(it, node) }
                val result = autoApplyQuickFixes(scopedProblems.values.flatten(), repo)
                // Flush the applied fixes to the .mps file so the on-disk state matches the report
                // below — executeShortCommandOnEdt only makes the writes undoable, it does not save.
                if (result.applied.isNotEmpty()) {
                    saveModelAndModule(model)
                }
                // Re-resolve node and root after the fixes ran; a fix may have deleted/replaced them.
                val freshNode = nodeRef.resolve(repo)
                val freshRoot = rootRef.resolve(repo)
                if (freshNode == null || freshRoot == null) {
                    val detailsMap = mutableMapOf<String, Any?>("appliedQuickFixes" to result.applied)
                    if (result.failed.isNotEmpty()) detailsMap["failedQuickFixes"] = result.failed
                    if (result.skipped.isNotEmpty()) detailsMap["skippedQuickFixes"] = result.skipped
                    return okJson(
                        JsonPrimitive("node no longer exists after applied quick fixes — re-run the check on the containing root"),
                        warnings = nodeScopeWarnings,
                        details = detailsMap,
                    )
                }
                problems = runRootCheckers(mpsProject, freshRoot, repo)
                val detailsMap = mutableMapOf<String, Any?>("appliedQuickFixes" to result.applied)
                if (result.failed.isNotEmpty()) detailsMap["failedQuickFixes"] = result.failed
                if (result.skipped.isNotEmpty()) detailsMap["skippedQuickFixes"] = result.skipped
                detailsMap
            } else {
                mutableMapOf()
            }

            // Re-resolve node in case fixes ran (when applyFixes=false the original instance is fine).
            val reportNode = if (applyFixes) nodeRef.resolve(repo) ?: node else node

            // hasAnyProblems / hasLocalProblems live in AbstractOps so this fast-path
            // and nodeWithProblemsListToJson share the exact same definition of
            // "node has a problem" — preventing drift where one says green and the
            // other still finds something to print.
            val unchecked = uncheckedSubtrees(reportNode)
            if (unchecked > 0) details["uncheckedSubtrees"] = unchecked
            addInfoMessages(details, infoSummary(reportNode, problems).values)
            return if (!hasAnyProblems(reportNode, problems)) {
                val warnings = nodeScopeWarnings + listOfNotNull(uncheckedSubtreesWarning(unchecked))
                if (details.isEmpty() && warnings.isEmpty()) okJson("\"no problems found\"")
                else okJson(JsonPrimitive(cleanVerdict(unchecked)), warnings = warnings, details = details)
            } else {
                val json = if (onlyNodesWithProblems) {
                    nodeWithProblemsListToJson(reportNode, problems, mpsProject)
                } else {
                    nodeWithProblemsToJson(reportNode, problems, currentProject = mpsProject)
                }
                finalizeResult(json, maxInlineBytes, details, nodeScopeWarnings)
            }
        }

        // Accept a persistent model reference OR a qualified model name — the same
        // forms get_project_structure startingPoint accepts (study defect D33).
        // createModelReference on a bare name succeeds but yields a name-only
        // SModelReference that does not resolve, so name lookup has to go through
        // resolveModelPreferringProject rather than PersistenceFacade alone.
        val model = resolveModelPreferringProject(mpsProject, nodeReference)
        if (model != null) {
            val warnings = mutableListOf<String>()
            if (applyFixes) {
                warnings.add("autoApplyQuickFixes applies only to node references; ignored for a model reference")
            }
            // Node → model → module: a bare name shared by a model and a module (the sandbox
            // pattern) checks the model, so say which module the caller may have meant (D63).
            if (model.name.value == nodeReference || model.name.longName == nodeReference) {
                resolveModulePreferringProject(mpsProject, nodeReference)?.let { module ->
                    warnings.add(
                        "'$nodeReference' also names module ${module.moduleName}; this checked the model. " +
                            "Pass the module reference '${PersistenceFacade.getInstance().asString(module.moduleReference)}' to check the whole module."
                    )
                }
            }
            val check = checkModel(mpsProject, model)
            warnings += deprecatedRoleContentWarnings(check.roots, mpsProject.repository)
            warnings += staleLanguageWarnings(check.roots, mpsProject)
            val details = mutableMapOf<String, Any?>("scope" to "model", "rootsChecked" to check.roots.size)
            val unchecked = check.uncheckedSubtrees.sum()
            if (unchecked > 0) details["uncheckedSubtrees"] = unchecked
            addInfoMessages(details, infoTallies(listOf(check)).values)

            return if (perRoot) {
                val rows = check.roots.mapIndexed { index, root ->
                    val summary = problemSummary(root, check.rootProblems[index])
                    rootProblemSummary(root, summary, check.uncheckedSubtrees[index]) to summary.tallies.values
                }
                if (check.modelProblems.isNotEmpty()) {
                    details["modelProblems"] = modelProblemsJsonArray(check.modelProblems)
                    val modelProblemCount = check.modelProblems.count { isProblemSeverity(it.severity) }
                    if (modelProblemCount > 0) {
                        warnings.add(
                            "The model itself has $modelProblemCount problem(s) (imports / used languages / devkits); " +
                                "see details.modelProblems"
                        )
                    }
                }
                finalizePerRootResult(rows, maxInlineBytes, details, warnings)
            } else if (isClean(check)) {
                uncheckedSubtreesWarning(unchecked)?.let { warnings.add(it) }
                okJson(JsonPrimitive(cleanVerdict(unchecked)), warnings = warnings, details = details)
            } else {
                finalizeResult(modelReport(check, onlyNodesWithProblems, mpsProject).toString(), maxInlineBytes, details, warnings)
            }
        }

        val module = resolveModulePreferringProject(mpsProject, nodeReference)
        if (module != null) {
            return checkModuleProblems(mpsProject, module, onlyNodesWithProblems, applyFixes, maxInlineBytes, perRoot, deadline)
        }

        return errJson(
            "Reference '$nodeReference' resolved to neither a node, a model, nor a module. " +
                "Pass a node reference (r:<uuid>(model)/<node-id>), a model reference (r:<uuid>(model)) or qualified model name, " +
                "or a module reference (<uuid>(module)) or module name in nodeReference." + referenceNearMissHint(mpsProject, nodeReference),
            McpErrorCode.NOT_FOUND,
        )
    }

    /** What the model scope checks for one model: the model itself, and every root through the root checkers. */
    private class ModelCheck(
        val model: SModel,
        val modelProblems: List<ModelReportItem>,
        val roots: List<SNode>,
        val rootProblems: List<Map<SNode, List<NodeReportItem>>>,
        val uncheckedSubtrees: List<Int>,
    )

    private fun checkModel(mpsProject: MPSProject, model: SModel): ModelCheck {
        val modelProblems = mutableListOf<ModelReportItem>()
        ModelValidator(mpsProject.platform, model).validate({ modelProblems.add(it) }, EmptyProgressMonitor())

        // ModelValidator only inspects model-level metadata (imports, used languages, devkits,
        // aspect/generator sanity) — it never looks at the roots. Sweeping every root through
        // the same checkers the node branch runs is what makes the model-scope answer
        // exhaustive, which is what `details.rootsChecked` states and what spares agents the
        // per-root re-check they were doing out of distrust (study hotspot 2, defect D7).
        val roots = model.rootNodes.toList()
        return ModelCheck(
            model, modelProblems, roots,
            roots.map { runRootCheckers(mpsProject, it, mpsProject.repository) },
            roots.map { uncheckedSubtrees(it) },
        )
    }

    private fun isClean(check: ModelCheck): Boolean =
        check.modelProblems.none { isProblemSeverity(it.severity) } &&
            check.roots.indices.none { hasAnyProblems(check.roots[it], check.rootProblems[it]) }

    /** The `info` tallies of every root of [checks], merged in model and root order (D118). */
    private fun infoTallies(checks: List<ModelCheck>): LinkedHashMap<Pair<MessageStatus, String>, ProblemTally> {
        val tallies = LinkedHashMap<Pair<MessageStatus, String>, ProblemTally>()
        for (check in checks) {
            for ((index, root) in check.roots.withIndex()) {
                mergeTallies(tallies, infoSummary(root, check.rootProblems[index]).values)
            }
        }
        return tallies
    }

    /** The model-scope problem report: the model object plus a `roots` entry per root with problems. */
    private fun modelReport(check: ModelCheck, onlyNodesWithProblems: Boolean, mpsProject: MPSProject): JsonObject {
        val problemRoots = JsonArray()
        for ((index, root) in check.roots.withIndex()) {
            val problems = check.rootProblems[index]
            if (!hasAnyProblems(root, problems)) continue
            problemRoots.add(rootProblemSummary(root, problems, check.uncheckedSubtrees[index]).apply {
                if (onlyNodesWithProblems) {
                    add("nodes", nodeWithProblemsListJsonArray(root, problems, mpsProject))
                } else {
                    add("tree", nodeWithProblemsJsonObject(root, problems, true, mpsProject))
                }
            })
        }
        return modelWithProblemsJsonObject(check.model, check.modelProblems, mpsProject).apply { add("roots", problemRoots) }
    }

    /**
     * The module scope (D63): [module] itself, plus a language's owned generators, through
     * `ValidationUtil.validateModule`, and every model they own through [checkModel] — what MPS's own
     * module check covers, minus stub models and the `@descriptor` model nobody can edit. Module-level
     * warnings are listed but do not make the module unclean: `LanguageValidator` warns about routine
     * states of healthy languages (a missing `extends` for `IValidIdentifier` subconcepts, say), and
     * counting them would keep a normal module from ever answering "no problems found".
     */
    private fun checkModuleProblems(
        mpsProject: MPSProject,
        module: SModule,
        onlyNodesWithProblems: Boolean,
        applyFixes: Boolean,
        maxInlineBytes: Int,
        perRoot: Boolean,
        deadline: Long,
    ): String {
        val warnings = mutableListOf<String>()
        if (applyFixes) {
            warnings.add("autoApplyQuickFixes applies only to node references; ignored for a module reference")
        }
        val modules = expandModules(listOf(module)).toList()
        if (module is DevKit) {
            warnings.add("A DevKit owns no models; only the module itself was validated")
        }

        val moduleProblems = JsonArray()
        var moduleErrors = 0
        for (m in modules) {
            // validateModule throws for any other module kind.
            if (m !is Language && m !is Generator && m !is Solution && m !is DevKit) continue
            ValidationUtil.validateModule(m) { problem ->
                if (problem.severity == MessageStatus.ERROR) moduleErrors++
                moduleProblems.add(jsonObject {
                    addProperty("module", m.moduleName)
                    addProperty("severity", problemSeverity(problem.severity))
                    addProperty("message", problem.message)
                })
                true
            }
        }

        val models = modules.flatMap { m ->
            m.models.filter { !SModelStereotype.isStubModel(it) && !SModelStereotype.isDescriptorModel(it) }
                .sortedBy { it.name.value }
        }
        // The first model is always checked, so every call makes progress; after that, stop when
        // the slowest model so far would no longer fit before the deadline.
        val checks = mutableListOf<ModelCheck>()
        var slowest = 0L
        for (model in models) {
            val start = System.nanoTime()
            if (checks.isNotEmpty() && start + slowest - deadline > 0) break
            checks.add(checkModel(mpsProject, model))
            slowest = maxOf(slowest, System.nanoTime() - start)
        }
        val notChecked = models.drop(checks.size)
        warnings += deprecatedRoleContentWarnings(checks.flatMap { it.roots }, mpsProject.repository)
        warnings += staleLanguageWarnings(checks.flatMap { it.roots }, mpsProject)

        val details = mutableMapOf<String, Any?>(
            "scope" to "module",
            "modulesChecked" to modules.map { it.moduleName },
            "modelsChecked" to checks.size,
            "rootsChecked" to checks.sumOf { it.roots.size },
        )
        val unchecked = checks.sumOf { it.uncheckedSubtrees.sum() }
        if (unchecked > 0) details["uncheckedSubtrees"] = unchecked
        addInfoMessages(details, infoTallies(checks).values)
        if (notChecked.isNotEmpty()) {
            details["truncated"] = true
            details["modelsNotChecked"] = notChecked.map { PersistenceFacade.getInstance().asString(it.reference) }
            warnings.add(
                "Stopped after ${checks.size} of ${models.size} models (${moduleCheckBudgetMs / 1000} s budget); " +
                    "check the rest by model reference"
            )
        }

        if (perRoot) {
            val rows = checks.map { check ->
                val modelSummary = modelProblemSummary(check.modelProblems, mpsProject.repository)
                var errors = modelSummary.errors
                var warningCount = modelSummary.warnings
                val tallies = modelSummary.tallies
                for ((index, root) in check.roots.withIndex()) {
                    val rootSummary = problemSummary(root, check.rootProblems[index])
                    errors += rootSummary.errors
                    warningCount += rootSummary.warnings
                    mergeTallies(tallies, rootSummary.tallies.values)
                }
                val base = jsonObject {
                    addProperty("model", PersistenceFacade.getInstance().asString(check.model.reference))
                    addProperty("name", check.model.name.value)
                    addProperty("rootsChecked", check.roots.size)
                    addProperty("errors", errors)
                    addProperty("warnings", warningCount)
                    check.uncheckedSubtrees.sum().takeIf { it > 0 }?.let { addProperty("uncheckedSubtrees", it) }
                }
                base to tallies.values
            }
            if (!moduleProblems.isEmpty) details["moduleProblems"] = moduleProblems
            if (moduleErrors > 0) {
                warnings.add("The module itself has $moduleErrors error(s); see details.moduleProblems")
            }
            return finalizePerRootResult(rows, maxInlineBytes, details, warnings)
        }

        if (moduleErrors == 0 && checks.all { isClean(it) }) {
            if (!moduleProblems.isEmpty) details["moduleProblems"] = moduleProblems
            val verdict = if (notChecked.isEmpty()) "no problems found" else "no problems found in ${checks.size} of ${models.size} models"
            uncheckedSubtreesWarning(unchecked)?.let { warnings.add(it) }
            return okJson(JsonPrimitive(cleanVerdict(unchecked, verdict)), warnings = warnings, details = details)
        }
        val report = jsonObject {
            addProperty("name", module.moduleName)
            addProperty("reference", PersistenceFacade.getInstance().asString(module.moduleReference))
            add("problems", moduleProblems)
            add("models", JsonArray().apply {
                for (check in checks) if (!isClean(check)) add(modelReport(check, onlyNodesWithProblems, mpsProject))
            })
        }
        return finalizeResult(report.toString(), maxInlineBytes, details, warnings)
    }

    /**
     * [nodeReference] did not resolve as a node. If it is a model (persistent ref or
     * qualified name), say so with a retry line rather than a generic NOT_FOUND — study
     * defect D33: agents reused a model-scope string from the checker against print_node.
     */
    private fun unresolvedPrintNode(mpsProject: MPSProject, nodeReference: String, parsedAsNode: Boolean): String {
        val model = resolveModelPreferringProject(mpsProject, nodeReference)
        if (model != null) {
            val name = model.name.value
            val modelRef = PersistenceFacade.getInstance().asString(model.reference)
            return errJson(
                "'$nodeReference' is a model ($name), not a node. " +
                    "mps_mcp_print_node requires a node reference (r:<uuid>(model)/<node-id>). " +
                    "Retry with mps_mcp_get_compact_project_structure, startingPoint set to '$modelRef' " +
                    "(or mps_mcp_get_project_structure with includeNodes=true for JSON). " +
                    "mps_mcp_check_root_node_problems accepts this value in nodeReference as a model-scope check.",
                McpErrorCode.INVALID_REQUEST,
            )
        }
        return if (parsedAsNode) {
            errJson("Node '$nodeReference' not found", McpErrorCode.NOT_FOUND)
        } else {
            invalidReference("Invalid or unresolvable node reference: '$nodeReference'." + referenceNearMissHint(mpsProject, nodeReference))
        }
    }

    /** `{root, name, concept, errors, warnings, uncheckedSubtrees?}` for one root of a model-scope problem check. */
    private fun rootProblemSummary(
        root: SNode,
        problems: Map<SNode, List<NodeReportItem>>,
        uncheckedSubtrees: Int,
    ): JsonObject = rootProblemSummary(root, problemSummary(root, problems, collectMessages = false), uncheckedSubtrees)

    private fun rootProblemSummary(
        root: SNode,
        summary: ProblemSummary,
        uncheckedSubtrees: Int,
    ): JsonObject = jsonObject {
        addProperty("root", PersistenceFacade.getInstance().asString(root.reference))
        addProperty("name", root.name ?: root.presentation)
        addProperty("concept", root.concept.name)
        addProperty("errors", summary.errors)
        addProperty("warnings", summary.warnings)
        if (uncheckedSubtrees > 0) addProperty("uncheckedSubtrees", uncheckedSubtrees)
    }

    private fun finalizePerRootResult(
        rows: List<Pair<JsonObject, Collection<ProblemTally>>>,
        maxInlineBytes: Int,
        details: MutableMap<String, Any?>,
        warnings: List<String>,
    ): String {
        val choice = choosePerRootForm(rows, maxInlineBytes)
        if (choice.messagesPerRow != null) {
            details["messagesPerRow"] = choice.messagesPerRow
            details["nodesPerMessage"] = choice.nodesPerMessage
        }
        return finalizeResult(choice.dataJson, maxInlineBytes, details, warnings)
    }

    /**
     * The subtrees of [node] the typesystem, constraints, scope and target-concept checkers skip: the outermost nodes whose concept
     * is marked `IDontApplyTypesystemRules` or `ISkipConstraintsChecking` (a `BaseCommentAttribute`, a
     * `lang.text` `NodeWrapperElement`, …), attribute children included. A comment nested in a
     * commented-out subtree is part of that one subtree. When [node] itself lies in such a subtree, the
     * whole of it is unchecked: one.
     */
    private fun uncheckedSubtrees(node: SNode): Int {
        if (generateSequence(node) { it.parent }.any { isUncheckedMarker(it) }) return 1
        var count = 0
        fun visit(n: SNode) {
            for (child in n.children) {
                if (isUncheckedMarker(child)) count++ else visit(child)
            }
        }
        visit(node)
        return count
    }

    private fun isUncheckedMarker(node: SNode): Boolean =
        node.concept.isSubConceptOf(I_DONT_APPLY_TYPESYSTEM_RULES) || node.concept.isSubConceptOf(I_SKIP_CONSTRAINTS_CHECKING)

    private fun uncheckedSubtreesWarning(count: Int): String? = if (count == 0) null else
        "$count subtree(s) marked IDontApplyTypesystemRules/ISkipConstraintsChecking (e.g. commented out) " +
            "were not type- or constraint-checked"

    private fun cleanVerdict(unchecked: Int, checkedVerdict: String = "no problems found"): String {
        if (unchecked == 0) return checkedVerdict
        val note = "$unchecked subtree(s) unchecked: one or more typesystem, constraints, scope or target-concept checks were skipped"
        return if (checkedVerdict == "no problems found") "$checkedVerdict in checked nodes ($note)"
        else "$checkedVerdict ($note)"
    }

    @McpTool
    @McpDescription(
        """
        Prints the specified node in one of five formats. Pick the format by task (see `mps-mcp-workflow/references/analysis-tools/print-node-agentic-view.md`):
        `JSON` (default) is the node record that mutation tools consume: the result (inline `data` or the saved envelope) is accepted by every node-mutation tool (`mps_mcp_update_node`, `mps_mcp_update_root_node_from_json`, etc.); print it only for the subtree such a tool will take. `deep=true` inlines all descendants; `deep=false` (default) lists direct children's refs only. `data` is inline when the printout is <= `maxInlineBytes` (default 20000), otherwise a temp-file path. Schema: `mps-mcp-workflow/references/analysis-tools/print-node-output.md`; blueprint shape: `mps-node-editing/references/json-format.md`.
        `AGENTIC VIEW` is for reading a node: structure, node ids, reference targets (name, model alias, id) and unset features, one line per node for the whole subtree. It is read-only text that no tool takes as input; `nodeDepth` bounds it, and above `maxInlineBytes` it is cut (level by level, as many nodes as fit) instead of written to a file, unless even the node alone does not fit (then `data` is the path of a raw `.txt` file); print a `(+N)` node by its reference `<model>/<id>` to continue. `codeAsText=true` prints each outermost BaseLanguage statement or expression as one line with its editor text, for roots that mix structure and code. For a whole model or module, use `mps_mcp_get_compact_project_structure`.
        `PLAIN TEXT` is for reading code or a notation as the editor shows it: the editor-projected text, inline or as a temp-file path under the `maxInlineBytes` rule; a two-dimensional projection (table, fraction, matrix) is drawn as a character grid.
        `HTML` is for an editor's text styles and for mapping text to nodes: it writes a standalone page `index.html` and the painted editor `editor.png` into a fresh temp directory and returns the page's path as `data` (`details.html` gives the directory and each file's size; `maxInlineBytes` does not apply): the projection's text in reading order, every node's part tagged with its node id, concept and role, tables, fractions and brackets as CSS boxes, cells without text as cut-outs of the image.
        `IMAGE` is for diagrams, tables and other graphical cells: it paints the editor projection to a PNG temp file whose path is `data` (size in `details.image`), exactly as drawn.
        `editorHints` selects an alternative projection (editor hints) for HTML, PLAIN TEXT and IMAGE; `details.editorHints` reports the hints applied and those `available` for the node's model.
        A stored property, child role or reference that the node's concept does not declare is printed with `declared:false` (`!undeclared` in AGENTIC VIEW); a node whose concept is not loaded (its language is not loaded or no longer declares it) prints `conceptLoaded:false` with only such entries (types and docs only for features of loaded languages), and the envelope `warnings` say so — build the language or use `PLAIN TEXT`, never read that printout as an empty node.
        `nodeReference` must be a node reference (`r:<uuid>(model)/<node-id>`). A model reference or qualified model name is rejected with INVALID_REQUEST that names the model and a retry line for `mps_mcp_get_compact_project_structure` (`startingPoint`; or `mps_mcp_get_project_structure` with `includeNodes=true` for JSON); `mps_mcp_check_root_node_problems` accepts those model forms in `nodeReference`.
        A node of a transient model a make kept (references from `mps_mcp_generation` TRANSIENT_MODELS, `i:` model ids) prints like any other; `mps_mcp_generation` TRACE tells which input node and rule produced it.
        If the goal is to duplicate this node rather than merely inspect it, prefer `mps_mcp_alter_nodes` `COPY_NODE` over printing it deep and re-inserting the JSON — it's fewer calls and produces a structurally guaranteed-valid clone.
    """
    )
    suspend fun mps_mcp_print_node(
        @McpDescription("Required. Persistent form of SNodeReference (r:<uuid>(model)/<node-id>). A model reference or qualified model name is rejected with a retry line pointing at mps_mcp_get_compact_project_structure.") nodeReference: String = "",
        @McpDescription("One of exactly five literals: JSON (default), AGENTIC VIEW, PLAIN TEXT, HTML, IMAGE.") format: String = "JSON",
        @McpDescription("JSON only: a deep (true) or shallow (false) printout. Defaults to false; AGENTIC VIEW always prints the whole subtree (bound it with nodeDepth).") deep: Boolean = false,
        @McpDescription("Inline the printout in `data` when it is at most this many characters; larger printouts are saved to a temp file whose path is returned instead (default 20000). AGENTIC VIEW: the limit cuts the printout instead of writing a file, unless even the node alone does not fit.") maxInlineBytes: Int = DEFAULT_MAX_INLINE_BYTES,
        @McpDescription("HTML, PLAIN TEXT and IMAGE only: an editor hint FQ name or short id, or a JSON array of them (a real array or the array written as a string). Omit to use the project's hint settings; [] for no hints.") editorHints: JsonOrText? = null,
        @McpDescription("AGENTIC VIEW only: how many levels to print below the node: -1 (default) for the whole subtree, 0 for the node alone, n for n levels; a node with unprinted descendants ends in (+N).") nodeDepth: Int = -1,
        @McpDescription("AGENTIC VIEW only: print each outermost statement or expression as its node line plus `= \"<editor text>\"`, its inner nodes counted in (+N) and its attributes still listed. Default false.") codeAsText: Boolean = false,
    ): String {
        rejectMissingParameters(
            "mps_mcp_print_node",
            RequiredParameter(
                "nodeReference",
                nodeReference,
                "the node's persistent reference, `r:<uuid>(model)/<node-id>` (a model is not accepted here; " +
                    "read a model with mps_mcp_get_compact_project_structure instead)",
            ),
        )?.let { return it }
        rejectUnknownTopLevelParameters("mps_mcp_print_node")?.let { return it }
        val normalizedFormat = format.uppercase().trim()
        val hints = parseNullableStringOrJsonArray(editorHints)
        val projection = when (normalizedFormat) {
            "HTML" -> Projection.HTML
            "PLAIN TEXT" -> Projection.TEXT
            "IMAGE" -> Projection.IMAGE
            else -> null
        }
        if (projection != null) return showNodeAppearance(nodeReference, projection, maxInlineBytes = maxInlineBytes, editorHints = hints)
        if (normalizedFormat == "AGENTIC VIEW" || normalizedFormat == "AGENTIC_VIEW") {
            return printAgenticView(nodeReference, nodeDepth, maxInlineBytes, editorHintsGiven = hints != null, codeAsText)
        }
        if (normalizedFormat != "JSON") return McpCallOutcomes.record(
            errJson("Invalid format '$format'. Allowed values: JSON, HTML, PLAIN TEXT, IMAGE, AGENTIC VIEW", McpErrorCode.INVALID_REQUEST)
        )
        val hintsWarnings = if (hints == null) emptyList() else listOf("editorHints applies to the HTML, PLAIN TEXT and IMAGE formats only; ignored for JSON")
        return withMpsProject(if (deep) "Deep printing MPS node" else "Shallow printing MPS node") { mpsProject ->
            executeShortReadOnEdt(mpsProject) {
                val repo = mpsProject.repository
                val sNodeRef = resolveNodeReferencePreferringProject(mpsProject, nodeReference)
                val node = sNodeRef?.resolve(repo)
                    ?: return@executeShortReadOnEdt unresolvedPrintNode(mpsProject, nodeReference, parsedAsNode = sNodeRef != null)
                val unloadedConcepts = linkedSetOf<SAbstractConcept>()
                val json = nodeHierarchyToJson(node, deep, mpsProject, unloadedConcepts = unloadedConcepts)
                finalizeResult(json, maxInlineBytes, warnings = hintsWarnings + unloadedConceptsWarnings(unloadedConcepts))
            }
        }
    }

    /** `format = AGENTIC VIEW`: [AgenticViewRenderer] under the JSON branch's resolution, cut to fit [maxInlineBytes]. */
    private suspend fun printAgenticView(nodeReference: String, nodeDepth: Int, maxInlineBytes: Int, editorHintsGiven: Boolean, codeAsText: Boolean): String =
        withMpsProject("Printing MPS node as AGENTIC VIEW") { mpsProject ->
            executeShortReadOnEdt(mpsProject) {
                val repo = mpsProject.repository
                val sNodeRef = resolveNodeReferencePreferringProject(mpsProject, nodeReference)
                val node = sNodeRef?.resolve(repo)
                    ?: return@executeShortReadOnEdt unresolvedPrintNode(mpsProject, nodeReference, parsedAsNode = sNodeRef != null)
                val warnings = mutableListOf<String>()
                if (editorHintsGiven) warnings += "editorHints applies to the HTML, PLAIN TEXT and IMAGE formats only; ignored for AGENTIC VIEW"
                val rendering = if (codeAsText) renderCodeAsText(mpsProject, node, nodeDepth, warnings) else agenticViewRenderer(mpsProject).render(node, nodeDepth)
                agenticViewResult(
                    rendering, maxInlineBytes, emptyMap(), warnings,
                    floorExceeds = "The node alone exceeds", smaller = "print a child node for a smaller printout", codeAsText = codeAsText,
                )
            }
        }

    /**
     * AGENTIC VIEW with `codeAsText`: the code texts come from one headless editor of [node] under the project's hint
     * settings, each the rendered text of the code node's cell (also under a folded cell) with its whitespace collapsed;
     * without an editor, or for code without a cell, the tree is printed and [warnings] say so.
     */
    private fun renderCodeAsText(mpsProject: MPSProject, node: SNode, nodeDepth: Int, warnings: MutableList<String>): AgenticViewRenderer.Rendering {
        val renderer = agenticViewRenderer(mpsProject)
        val rendering = try {
            withHeadlessEditor(mpsProject.repository, node) { ctx ->
                val component = ctx.editorComponent
                renderer.render(node, nodeDepth) { code -> component.findNodeCell(code, true)?.let { WHITESPACE.replace(CellPlainText.render(it), " ").trim() } }
            }
        } catch (e: RuntimeException) {
            rethrowIfCancellation(e)
            logger.warn("codeAsText: editor failed for ${PersistenceFacade.getInstance().asString(node.reference)}", e)
            warnings += "codeAsText: the editor of this node could not be built or rendered ($e), so all code is printed as node lines"
            return agenticViewRenderer(mpsProject).render(node, nodeDepth)
        }
        if (renderer.textless > 0) {
            warnings += "codeAsText: ${renderer.textless} statement(s) or expression(s) have no cell in this node's editor (code the " +
                "inspector shows, or that the editor does not project), so they are printed as node lines"
        }
        return rendering
    }

    @McpTool
    @McpDescription(
        """
        Unified node-mutation tool. Use this for all child, property, and reference operations on MPS nodes.
        operation × kind combinations and required parameters:
        ADD × CHILD — Add a new child node.
          nodeReference: persistent ref of the parent node.
          childRole: containment role name.
          childJson: JSON blueprint (max 4 KB), sent as real JSON or as its string form, OR an absolute path to a TEMPORARY file (inside the system temp directory) containing the JSON. Over 4 KB, use the file form to avoid MCP transport truncation. Multi-cardinality roles append by default; pass `position` (0-based) to insert at a specific index. `dryRun=true` validates without mutating.
          position: Multi-cardinality roles append by default; pass `position` (0-based) to insert at a specific index. A `position` at or beyond the current child count is clamped to an append (not rejected); a negative value other than -1 is rejected. Single-cardinality roles accept only null/-1/0.
          Returns the inserted node's info envelope (`data.parentReference` carries the parent ref, `data.index` the actual landing index — useful when an over-range `position` was clamped). `responseDetail="summary"` answers with `{added, nodes:[{name, reference, concept}], fixReferences}` instead (no conceptDoc, no index); `full` is the default because one call adds one child.

        SET × CHILD — Replace an existing child node with a new node described by a JSON blueprint. Deletes the child if `childJson = null`.
          childNodeRef: persistent ref of the child to replace.
          childJson: `null` deletes the child — express that null by OMITTING the parameter (or sending an unquoted JSON null); the 4-character string `"null"` is rejected. Otherwise a JSON blueprint (max 4 KB), sent as real JSON or as its string form, OR an absolute path to a TEMPORARY file (inside the system temp directory) containing the JSON. Over 4 KB, use the file form. The original child's position in its role is preserved. `dryRun=true` validates without mutating.
          Returns the parent's info envelope for both a replacement and a deletion (`childJson` omitted or null), with `fixReferences` on a replacement. `data.reference` is the parent, not the new child; the replaced child's reference is stale.

        SET × PROPERTY — Set or delete properties on a batch of nodes. The value `propertyValue = null` DELETES the property.
          properties: list of triplets [nodeReference, propertyName, propertyValue]. Returns a JSON array with one result per triplet. By default (`runConstraintHandlers=true`), a value is checked like editor input (the property's data type, then its constraint validator) and written through its constraint setter; a value that fails is not written: the row stays ok, the previous value is kept, and a warning says why. A deletion (`null`) is validated as an emptied editor cell, so a property whose validator refuses an empty value keeps it. Pass `runConstraintHandlers=false` to store the value raw (enum literals still go through the setter). Encoded ids carried inside a property value (e.g. a `PropertyMacro.propertyId`) are NOT validated when set — a malformed, blank, or non-resolving id is accepted silently and surfaces only via `mps_mcp_check_root_node_problems`.

        SET × REFERENCE — Set or delete references on a batch of nodes. The value `targetNodeRefOrName = null` DELETES the reference.
          references: list of triplets [nodeReference, referenceRole, targetNodeRefOrName]. `targetNodeRefOrName` accepts a persistent node reference (`r:...`) or a plain name. A plain name is resolved within the reference role's search scope (the same resolution the blueprint-insert tools perform); for a role that declares no custom scope this spans the whole model plus its imports, so a name that matches **no** in-scope node — or **more than one** (an ambiguous name, e.g. two same-named nodes in different roots of one model) — fails with `NOT_FOUND` (the error states which) and the previous reference value is preserved, so it never leaves a dangling reference. Pass a persistent `r:` reference to bind a specific or ambiguous target. When a name required scope resolution, the per-item envelope carries a `fixReferences` summary. By default (`runConstraintHandlers=true`), the link's referent set handler runs as in the editor (`validate`/`keepsReference`, the write, `onReferenceSet`); if `validate` returns false, the previous target is kept, `onReferenceSet` is skipped, and the rejection is reported in `warnings`. Pass `runConstraintHandlers=false` to store the target directly without the handler (a field the handler copies must then be written explicitly). Do NOT use MPS XML short IDs copied from `.mps` files. A reference role does not accept a `c:` concept ref; pass the concept declaration's persistent node reference (`r:...`) or plain name instead. Returns a JSON array with one result per triplet. See `mps-mcp-workflow/references/reference-formats.md`.

        ADD × PROPERTY and ADD × REFERENCE are not valid combinations and return an error.

        The child's concept must be assignable to the role's concept; model dependencies and used languages are updated automatically on child operations. A blueprint whose concept's language the target model does not yet import gets the import automatically; the response lists it in `details.addedUsedLanguages` / `details.addedUsedLanguageDetails` (also on a dry run, as would-be imports); undo with `mps_mcp_model_used_language` DELETE. A language owned by another open project is marked there, and importing it is allowed. For `childJson` larger than ~4 KB pass an absolute path to a file inside the system temp directory instead of an inline string. See `mps-node-editing` for blueprint format, file-path semantics, and staged-construction patterns. See `mps-mcp-workflow/references/reference-formats.md` for reference formats.

        On success returns `{"ok":true,"data":{...}}`. On failure returns `{"ok":false,"error":"..."}` with optional `code`, `details`, and `warnings` fields.
    """
    )
    suspend fun mps_mcp_update_node(
        @McpDescription("Required. The operation to perform (ADD or SET)") operation: String = "",
        @McpDescription("Required. The kind of element to operate on (CHILD, PROPERTY, REFERENCE)") kind: String = "",
        @McpDescription("Parent node ref for ADD CHILD") nodeReference: String? = null,
        @McpDescription("Containment role name for ADD CHILD") childRole: String? = null,
        @McpDescription("0-based insert index for ADD CHILD multi-cardinality roles; null/-1 = append. A value at or beyond the current child count is clamped to an append; a negative value other than -1 is rejected. Single-cardinality roles accept only null/-1/0.") position: Int? = null,
        @McpDescription("For ADD CHILD or SET CHILD: JSON blueprint (max 4 KB), sent as real JSON or as its string form, OR an absolute path to a TEMPORARY file (inside the system temp directory) containing the JSON. Prefer the file form for blueprints larger than ~4 KB to avoid MCP transport truncation. For SET CHILD, a null deletes the child — omit this parameter (or send an unquoted JSON null); the string \"null\" is rejected. Fields are arrays, not maps: `properties:[{name,value}]`, `references:[{role,target}]`, `children:[{role,nodes:[…]}]`. If you write a blueprint as JSON rather than through `mps_mcp_parse_java_and_insert`, and it holds a BaseLanguage body or nests more than ~5 node levels, generate it with mps-node-editing's `scripts/blueprint.py` and pass the printed temp-file path.") childJson: JsonOrText? = null,
        @McpDescription("Ref of the child to replace or delete (SET CHILD)") childNodeRef: String? = null,
        @McpDescription("If true, validate without mutating (ADD CHILD, SET CHILD only). A dry run does not look up reference targets given by name, so its warnings list every one, including names that exist; check `fixReferences.stillBroken` of the real write. Default: false.") dryRun: Boolean = false,
        @McpDescription("Batch triplets [nodeRef, propertyName, value] for SET PROPERTY. For a name the concept no longer declares (a deleted property), null removes the stored value; any other value is refused.") properties: List<List<String?>>? = null,
        @McpDescription("Batch triplets [nodeRef, referenceRole, targetNodeRefOrName] for SET REFERENCE") references: List<List<String?>>? = null,
        @McpDescription("ADD CHILD only: `summary` for `{added, nodes:[{name, reference, concept}], fixReferences}`, `full` (the default for a single child) for the complete node-info envelope with `index`.") responseDetail: String? = null,
        @McpDescription("Optional, default true: on SET PROPERTY, SET REFERENCE and ADD/SET CHILD blueprints, run property validators, property setters and referent set handlers as the editor does (a value that fails its data type or validator is not written; a rejected `validate`/`keepsReference` keeps the previous target and skips `onReferenceSet`; both are reported in `warnings`; on blueprints the handlers run first, so a value or child the blueprint sets wins over a handler's change, and a target that does not resolve is stored without `onReferenceSet`, with a warning). Scopes and placement rules are still checked only by `mps_mcp_check_root_node_problems`. Pass false to store values and targets as given. Ignored on child deletion; on an ADD/SET CHILD `dryRun`, only the data type and validator checks run on the blueprint's property values (would-be refusals are listed in `warnings`, no setter or handler runs).") runConstraintHandlers: Boolean = true,
    ): String {
        // Study D28: both selectors default to blank so a call that omits one still reaches this
        // body. As required parameters they were rejected by the platform with "No argument is
        // passed for required parameter 'kind'", which names one wrong key and none of the right
        // ones. Both stay semantically required and say so in their descriptions — leaving the
        // published `required` array costs the client its only structural signal, which the
        // wording has to replace. `operation` is resolved before `kind` is checked so that operation=DELETE gets the
        // deletion recipe (D36) rather than a "kind is required" that is a dead end for it.
        // Every selector rejection is recorded: these return before `withMpsProject`, the only
        // other call site that reports the envelope to the call log, and a rejection that reaches
        // the log as ok:true is exactly the mis-measurement D26 was fixed to remove.
        if (operation.isBlank()) return McpCallOutcomes.record(missingUpdateNodeSelector(operation, kind))
        val op = resolveOperationOrNull<NodeUpdateOperation>(operation)
            ?: return McpCallOutcomes.record(unknownNodeUpdateOperation(operation, kind))
        if (kind.isBlank()) return McpCallOutcomes.record(missingUpdateNodeSelector(operation, kind))
        val k = resolveOperationOrNull<NodeUpdateKind>(kind)
            ?: return McpCallOutcomes.record(unknownOperation<NodeUpdateKind>(kind))
        return mps_mcp_update_node(op, k, nodeReference, childRole, position, childJson?.text, childNodeRef, dryRun, properties, references, responseDetail, runConstraintHandlers)
    }

    /**
     * Internal enum-typed entry point for [mps_mcp_update_node]; the String overload above is the
     * registered `@McpTool`. Keep this parameter list in sync with the wrapper. See
     * [resolveOperationOrNull] for why the tool boundary takes String selectors.
     */
    suspend fun mps_mcp_update_node(
        operation: NodeUpdateOperation,
        kind: NodeUpdateKind,
        nodeReference: String? = null,
        childRole: String? = null,
        position: Int? = null,
        childJson: String? = null,
        childNodeRef: String? = null,
        dryRun: Boolean = false,
        properties: List<List<String?>>? = null,
        references: List<List<String?>>? = null,
        responseDetail: String? = null,
        runConstraintHandlers: Boolean = true,
    ): String {
        return when (kind) {
            NodeUpdateKind.CHILD -> when (operation) {
                NodeUpdateOperation.ADD -> {
                    // Reported together rather than one per round trip: study D28's incident sent
                    // parentRef/role/target, so all three keys were wrong at once.
                    rejectMissingParameters(
                        "mps_mcp_update_node",
                        RequiredParameter("nodeReference", nodeReference.orEmpty(), "the parent node's reference"),
                        RequiredParameter("childRole", childRole.orEmpty(), "the containment role name"),
                        RequiredParameter(
                            "childJson", childJson.orEmpty(),
                            "the child's JSON blueprint, or an absolute path to a temporary file holding it",
                        ),
                        operation = "ADD CHILD",
                    )?.let { return it }
                    rejectUnknownTopLevelParameters("mps_mcp_update_node")?.let { return it }
                    update_node_child(nodeReference, childRole, childJson, null, position, dryRun, responseDetail, runConstraintHandlers)
                }
                NodeUpdateOperation.SET -> {
                    rejectMissingParameters(
                        "mps_mcp_update_node",
                        RequiredParameter(
                            "childNodeRef", childNodeRef.orEmpty(),
                            "the reference of the child to replace or delete (SET CHILD ignores nodeReference)",
                        ),
                        operation = "SET CHILD",
                    )?.let { return it }
                    rejectUnknownTopLevelParameters("mps_mcp_update_node")?.let { return it }
                    update_node_child(null, null, childJson, childNodeRef, null, dryRun, runConstraintHandlers = runConstraintHandlers)
                }
            }
            NodeUpdateKind.PROPERTY -> when (operation) {
                NodeUpdateOperation.ADD -> McpCallOutcomes.record(
                    errJson("ADD is not a valid operation for PROPERTY", McpErrorCode.INVALID_REQUEST)
                )
                NodeUpdateOperation.SET -> {
                    val triplets = properties ?: return missingParametersResponse(
                        "mps_mcp_update_node",
                        listOf(RequiredParameter("properties", "", "the triplet array [[nodeRef, propertyName, value], ...]")),
                        "SET PROPERTY",
                    )
                    rejectUnknownTopLevelParameters("mps_mcp_update_node")?.let { return it }
                    val results = mutableListOf<String>()
                    var allSucceeded = true
                    for (triplet in triplets) {
                        val itemResult = if (triplet.size >= 3) {
                            val nodeRef = triplet[0]
                            val propName = triplet[1]
                            when {
                                nodeRef.isNullOrEmpty() -> errJson("nodeReference (triplet[0]) must not be null or empty")
                                propName.isNullOrEmpty() -> errJson("propertyName (triplet[1]) must not be null or empty")
                                else -> update_node_property(nodeRef, propName, triplet[2], runConstraintHandlers)
                            }
                        } else {
                            errJson("Invalid property triplet: expected at least 3 elements", McpErrorCode.INVALID_REQUEST)
                        }
                        results.add(itemResult)
                        if (!itemResult.startsWith("{\"ok\":true")) allSucceeded = false
                    }
                    val array = "[" + results.joinToString(",") + "]"
                    // Recorded because the per-item helpers each recorded their own envelope and
                    // McpCallOutcomes is last-write-wins: without this the call log reports the
                    // batch as whatever its final row happened to be, not as the aggregate.
                    McpCallOutcomes.record("{" + "\"ok\":$allSucceeded,\"data\":" + array + "}")
                }
            }
            NodeUpdateKind.REFERENCE -> when (operation) {
                NodeUpdateOperation.ADD -> McpCallOutcomes.record(
                    errJson("ADD is not a valid operation for REFERENCE", McpErrorCode.INVALID_REQUEST)
                )
                NodeUpdateOperation.SET -> {
                    val triplets = references ?: return missingParametersResponse(
                        "mps_mcp_update_node",
                        listOf(
                            RequiredParameter(
                                "references", "", "the triplet array [[nodeRef, referenceRole, targetNodeRefOrName], ...]",
                            ),
                        ),
                        "SET REFERENCE",
                    )
                    rejectUnknownTopLevelParameters("mps_mcp_update_node")?.let { return it }
                    val results = mutableListOf<String>()
                    var allSucceeded = true
                    for (triplet in triplets) {
                        val itemResult = if (triplet.size >= 3) {
                            val nodeRef = triplet[0]
                            val refRole = triplet[1]
                            when {
                                nodeRef.isNullOrEmpty() -> errJson("nodeReference (triplet[0]) must not be null or empty")
                                refRole.isNullOrEmpty() -> errJson("referenceRole (triplet[1]) must not be null or empty")
                                else -> update_node_reference(nodeRef, refRole, triplet[2], runConstraintHandlers)
                            }
                        } else {
                            errJson("Invalid reference triplet: expected at least 3 elements", McpErrorCode.INVALID_REQUEST)
                        }
                        results.add(itemResult)
                        if (!itemResult.startsWith("{\"ok\":true")) allSucceeded = false
                    }
                    val array = "[" + results.joinToString(",") + "]"
                    McpCallOutcomes.record("{" + "\"ok\":$allSucceeded,\"data\":" + array + "}")
                }
            }
        }
    }

    /**
     * [NodeUpdateOperation] has no DELETE, and study D36 recorded the same DELETE guess three
     * times across two runs because the generic rejection lists the valid operations but never
     * says *how* to delete. Kept local so the operation enums that really do carry a DELETE
     * (root nodes, [DependencyOperation]) keep the generic [unknownOperation] wording.
     */
    private fun unknownNodeUpdateOperation(raw: String, kind: String): String = errJson(
        "Unknown operation '$raw'. Valid operations: " +
            NodeUpdateOperation.entries.joinToString(", ") { it.name } + ". " +
            deletionRecipeFor(kind) + " There is no DELETE operation.",
        McpErrorCode.INVALID_REQUEST,
    )

    /**
     * How to delete, for the `kind` the caller asked about. Deletion is a `SET`, but *which* SET
     * differs: a child is deleted by omitting `childJson`, whereas a property or reference needs
     * an explicit null as the third element of its triplet — a shortened triplet is rejected. A
     * recipe naming only the child form would be wrong advice for two of the three kinds.
     */
    private fun deletionRecipeFor(kind: String): String =
        when (resolveOperationOrNull<NodeUpdateKind>(kind)) {
            NodeUpdateKind.PROPERTY ->
                "Deletion is SET PROPERTY with an explicit null as the triplet's third element."
            NodeUpdateKind.REFERENCE ->
                "Deletion is SET REFERENCE with an explicit null as the triplet's third element."
            NodeUpdateKind.CHILD -> "Deletion is SET CHILD with childJson omitted (or a JSON null)."
            // kind blank or unresolvable: name both forms rather than guess one.
            null -> "Deletion is a SET — SET CHILD with childJson omitted for a child, " +
                "SET PROPERTY / SET REFERENCE with an explicit null triplet value for a property or reference."
        }

    /**
     * Blank-selector rejection for [mps_mcp_update_node] (study D28). Names whichever selector is
     * actually blank — the caller who supplied `operation` must not be told it is missing — then
     * the valid pairs and the ADD CHILD keys, since omitting `kind` went with guessed key names
     * in every observed incident.
     */
    private fun missingUpdateNodeSelector(operation: String, kind: String): String {
        val subject = when {
            operation.isBlank() && kind.isBlank() -> "operation and kind are"
            operation.isBlank() -> "operation is"
            else -> "kind is"
        }
        return errJson(
            "$subject required. Received operation='$operation', kind='$kind'. " +
                "Valid pairs: ADD CHILD, SET CHILD, SET PROPERTY, SET REFERENCE — ADD is not " +
                "valid for PROPERTY or REFERENCE. " +
                "For ADD CHILD also supply nodeReference, childRole and childJson; " +
                "this tool does not accept parentRef/nodeRef/role/target.",
            McpErrorCode.INVALID_REQUEST,
        )
    }

    private suspend fun update_node_child(
        nodeReference: String?,
        childRole: String?,
        childJson: String?,
        childToReplaceOrDeleteRef: String?,
        position: Int?,
        dryRun: Boolean = false,
        responseDetail: String? = null,
        runConstraintHandlers: Boolean = true,
    ): String = withMpsProject("Updating MPS node child") { mpsProject ->
        val actualJson = readNodeJsonOrFile(childJson, dryRun)
        update_node_child(mpsProject, nodeReference, childRole, actualJson, childToReplaceOrDeleteRef, position, dryRun, responseDetail, runConstraintHandlers)
    }

    private suspend fun update_node_reference(
        nodeReference: String,
        referenceRole: String,
        targetNodeRefStr: String?,
        runConstraintHandlers: Boolean = true,
    ): String = withMpsProject("Updating MPS node reference '$referenceRole'") { mpsProject ->
        update_node_reference(mpsProject, nodeReference, referenceRole, targetNodeRefStr, runConstraintHandlers)
    }

    private suspend fun update_node_property(
        nodeReference: String,
        propertyName: String,
        propertyValue: String?,
        runConstraintHandlers: Boolean = true,
    ): String {
        return withMpsProject("Updating MPS node property '$propertyName'") { mpsProject ->
            executeShortCommandOnEdt(mpsProject) {
                val (node, model, console) = when (val r = resolveEditableNodeAllowingConsole(mpsProject, nodeReference)) {
                    is ConsoleAwareResolution.Ok -> Triple(r.node, r.model, r.console)
                    is ConsoleAwareResolution.Err -> return@executeShortCommandOnEdt r.errJson
                }

                val gate = ConceptGate(mpsProject)
                gate.require(node.concept, "Concept '${structureQualifiedName(node.concept)}' of node '$nodeReference'", NODE_EDIT_NOT_BUILT)
                val sProperty = node.concept.properties.find { it.name == propertyName }
                    ?: gate.staleFeature(node.concept, StructureDeclarations.FeatureKind.PROPERTY, propertyName, "parameter propertyName", NODE_EDIT_NOT_BUILT)?.let { throw it }
                    ?: return@executeShortCommandOnEdt setUndeclaredProperty(node, model, console, propertyName, propertyValue, mpsProject)

                val warnings = mutableListOf<String>()
                setProperty(node, sProperty, propertyValue, runConstraintHandlers = runConstraintHandlers, warnings = warnings, validateDeletion = true)
                val warn = persistOrRefreshConsole(model, console)
                okJson(nodeInfoJsonObject(node, mpsProject), warnings = warnings + listOfNotNull(warn))
            }
        }
    }

    /**
     * SET PROPERTY of a name [node]'s concept does not declare (D275). A value stored under that
     * name (the property was deleted from the structure) is removed by a null [propertyValue], with
     * a warning; any other value is refused, as is a name with no stored value.
     */
    private fun setUndeclaredProperty(
        node: SNode,
        model: EditableSModel,
        console: ConsoleTarget?,
        propertyName: String,
        propertyValue: String?,
        mpsProject: MPSProject,
    ): String {
        val conceptName = node.concept.name
        val stored = node.properties.find { it.name == propertyName }
            ?: return errJson("Property '$propertyName' not found in concept '$conceptName'" + knownPropertiesSuffix(node.concept), McpErrorCode.NOT_FOUND)
        val value = node.getProperty(stored)
        if (propertyValue != null) {
            return errJson(
                "Property '$propertyName' is not declared by concept '$conceptName'; the node stores '$value' under it. " +
                    "Only its removal is accepted: pass null as the value.",
                McpErrorCode.INVALID_REQUEST,
            )
        }
        node.setProperty(stored, null)
        val warn = persistOrRefreshConsole(model, console)
        return okJson(
            nodeInfoJsonObject(node, mpsProject),
            warnings = listOf("Property '$propertyName' is not declared by concept '$conceptName'; removed its stored value '$value'") +
                listOfNotNull(warn),
        )
    }

    private suspend fun moveNodeChild(
        nodeReference: String?,
        childRole: String?,
        childNodeRef: String?,
        position: Int
    ): String {
        return withMpsProject("Moving MPS node child") { mpsProject ->
            executeShortCommandOnEdt(mpsProject) {
                val repo = mpsProject.repository
                val effectiveChildRef: String
                val parent: SNode
                val childNode: SNode
                val model: EditableSModel
                val console: ConsoleTarget?
                // Without childNodeRef a lone nodeReference names the node to move, not its parent
                // (D99), so the response must say how it was read (see `warnings` below).
                val loneNodeReference = childNodeRef == null
                val parentGiven = nodeReference != null && childNodeRef != null
                if (parentGiven) {
                    effectiveChildRef = checkNotNull(childNodeRef)
                    val resolvedParent = when (
                        val r = resolveEditableNodeAllowingConsole(mpsProject, checkNotNull(nodeReference), { "Parent node '$it' not found" })
                    ) {
                        is ConsoleAwareResolution.Ok -> r
                        is ConsoleAwareResolution.Err -> return@executeShortCommandOnEdt r.errJson
                    }
                    parent = resolvedParent.node
                    model = resolvedParent.model
                    console = resolvedParent.console
                    childNode = resolveNodeReferencePreferringProject(mpsProject, effectiveChildRef)?.resolve(repo)
                        ?: return@executeShortCommandOnEdt errJson("Child node '$childNodeRef' not found", McpErrorCode.NOT_FOUND)
                    if (childNode.model?.reference != parent.model?.reference) {
                        return@executeShortCommandOnEdt errJson("Child node '$childNodeRef' is not in the same model as parent '$nodeReference'", McpErrorCode.INVALID_REQUEST)
                    }
                    // Compare by reference: resolve() and the parent walk need not hand back the same
                    // SNode wrapper for one logical node (see isSameOrDescendantOf).
                    if (childNode.parent?.reference != parent.reference) {
                        return@executeShortCommandOnEdt errJson("Node '$childNodeRef' is not a child of '$nodeReference'", McpErrorCode.INVALID_REQUEST)
                    }
                } else {
                    // MOVE_CHILD_KEYS requires one of nodeReference/childNodeRef, and the dispatcher
                    // rejects the call through rejectMissingParameterKeys before it gets here.
                    effectiveChildRef = childNodeRef ?: checkNotNull(nodeReference)
                    val resolvedChild = when (
                        val r = resolveEditableNodeAllowingConsole(mpsProject, effectiveChildRef, { "Child node '$it' not found" })
                    ) {
                        is ConsoleAwareResolution.Ok -> r
                        is ConsoleAwareResolution.Err -> return@executeShortCommandOnEdt r.errJson
                    }
                    childNode = resolvedChild.node
                    model = resolvedChild.model
                    console = resolvedChild.console
                    // A lone nodeReference in the old {nodeReference:<parent>, childRole, position}
                    // shape, with childNodeRef forgotten, would otherwise move the parent itself
                    // whenever that parent sits in a role of the same name (nested blocks, XML
                    // elements, trees), and answer ok.
                    if (loneNodeReference && childRole != null && childNode.concept.containmentLinks.any { it.name == childRole }) {
                        return@executeShortCommandOnEdt errJson(
                            "Ambiguous MOVE_CHILD request: without childNodeRef, nodeReference '$effectiveChildRef' is the node " +
                                "to move, but its concept '${childNode.concept.name}' also has a child role '$childRole', so it " +
                                "may be meant as the parent. To move one of its children, pass nodeReference='$effectiveChildRef' " +
                                "and childNodeRef=<child>; to move '$effectiveChildRef' itself, pass it as childNodeRef instead.",
                            McpErrorCode.INVALID_REQUEST
                        )
                    }
                    parent = childNode.parent ?: return@executeShortCommandOnEdt errJson(
                        "Node '$effectiveChildRef' is a root node and cannot be reordered with MOVE_CHILD; to move one of " +
                            "its children, pass nodeReference='$effectiveChildRef' and childNodeRef=<child>",
                        McpErrorCode.INVALID_REQUEST
                    )
                    if (console != null) {
                        moveChildConsoleError(effectiveChildRef, parent, currentConsoleCommand(console.consoleModel))
                            ?.let { return@executeShortCommandOnEdt errJson(it, McpErrorCode.INVALID_REQUEST) }
                    }
                }

                val role = if (childRole != null) {
                    val gate = ConceptGate(mpsProject)
                    gate.require(parent.concept, "Concept '${structureQualifiedName(parent.concept)}' of parent node '${PersistenceFacade.getInstance().asString(parent.reference)}'", NODE_EDIT_NOT_BUILT)
                    val found = parent.concept.containmentLinks.find { it.name == childRole }
                        ?: gate.staleFeature(parent.concept, StructureDeclarations.FeatureKind.CHILD, childRole, "parameter childRole", NODE_EDIT_NOT_BUILT)?.let { throw it }
                        ?: return@executeShortCommandOnEdt errJson(
                            "Child role '$childRole' not found in concept '${parent.concept.name}'" +
                                (if (parentGiven) "" else " (the parent inferred from '$effectiveChildRef')") +
                                knownChildRolesSuffix(parent.concept),
                            McpErrorCode.NOT_FOUND
                        )
                    if (childNode.containmentLink != found) {
                        return@executeShortCommandOnEdt errJson("Node '$effectiveChildRef' is not in role '$childRole'", McpErrorCode.INVALID_REQUEST)
                    }
                    found
                } else {
                    // A node with a parent always has a containment link.
                    checkNotNull(childNode.containmentLink)
                }
                val roleName = role.name

                val inferred = listOfNotNull(
                    "parent".takeIf { !parentGiven },
                    "childRole".takeIf { childRole == null },
                )
                val details: Map<String, Any?> = if (inferred.isEmpty()) emptyMap() else mapOf(
                    "movedNode" to PersistenceFacade.getInstance().asString(childNode.reference),
                    "parentReference" to PersistenceFacade.getInstance().asString(parent.reference),
                    "childRole" to roleName,
                    "inferredParameters" to inferred,
                )
                val interpretation = if (loneNodeReference) {
                    "nodeReference '$effectiveChildRef' was read as the node to move, because childNodeRef was omitted; " +
                        "its parent is '${PersistenceFacade.getInstance().asString(parent.reference)}' and its role " +
                        "'$roleName'. To move a child of '$effectiveChildRef' instead, pass childNodeRef as well."
                } else null

                if (!role.isMultiple) {
                    return@executeShortCommandOnEdt errJson("Role '$roleName' is not a collection (cardinality 0..1 or 1)", McpErrorCode.INVALID_REQUEST)
                }

                val childrenInRole = parent.getChildren(role).toList()
                val count = childrenInRole.size
                val currentIndex = childrenInRole.indexOf(childNode)

                // -1 means "move to the end"; any value at or beyond the last index also clamps to
                // the end, mirroring the append-clamp used by the insert tools
                // (mps_mcp_update_node ADD CHILD, mps_mcp_parse_java_and_insert). A value below -1
                // is meaningless as an index, so reject it. NB: this repositions a node already in
                // the role, so it clamps to `count - 1` and intentionally does NOT use the shared
                // resolveInsertIndex (which inserts a NEW child and clamps to `count`).
                if (position < -1) {
                    return@executeShortCommandOnEdt errJson(
                        "position $position is invalid for role '$roleName'; use -1 to move to the " +
                            "end, or supply a value >= 0",
                        McpErrorCode.INVALID_REQUEST
                    )
                }
                val targetIndex = if (position == -1 || position >= count) count - 1 else position

                if (targetIndex == currentIndex) {
                    // Already at the correct position
                    return@executeShortCommandOnEdt okJson(
                        nodeInfoJsonObjectWithIndex(childNode, mpsProject),
                        warnings = listOfNotNull(interpretation),
                        details = details,
                    )
                }

                // Repositioning
                if (targetIndex == count - 1) {
                    // Move to last position
                    parent.removeChild(childNode)
                    parent.addChild(role, childNode)
                } else {
                    // Move before the child currently at targetIndex
                    // If targetIndex > currentIndex, we need to skip one child because childNode is already in the list
                    val anchorIndex = if (targetIndex > currentIndex) targetIndex + 1 else targetIndex
                    val anchor = if (anchorIndex < count) childrenInRole[anchorIndex] else null
                    parent.removeChild(childNode)
                    parent.insertChildBefore(role, childNode, anchor)
                }

                val warn = persistOrRefreshConsole(model, console)
                // Return the moved node with its actual resulting index (consistent with
                // MOVE_NODE_TO_PARENT), so a caller that overshot `position` sees where it landed.
                okJson(
                    nodeInfoJsonObjectWithIndex(childNode, mpsProject),
                    warnings = listOfNotNull(interpretation, warn),
                    details = details,
                )
            }
        }
    }

    /**
     * The MOVE_CHILD rejection for a console node [childRef] given without its parent, or null when
     * the move stays inside the current console input command: its inferred [parent] must be the
     * [currentCommand] or lie inside it, so the command node itself (whose parent is the console's
     * command holder) is never reordered. Must be called under a read action.
     */
    internal fun moveChildConsoleError(childRef: String, parent: SNode, currentCommand: SNode?): String? = when {
        // Unreachable in practice: a node admitted as a console node lies inside the current command.
        currentCommand == null -> "The MPS Console has no current input command, so '$childRef' cannot be moved."
        isSameOrDescendantOf(parent, currentCommand) -> null
        else -> "Node '$childRef' is the top-level MPS Console input command and has no parent inside the command."
    }

    private suspend fun moveNodeToParent(
        nodeReference: String,
        newParentRef: String?,
        role: String?,
        position: Int?,
        modelReference: String?
    ): String {
        return withMpsProject("Moving MPS node to parent") { mpsProject ->
            executeShortCommandOnEdt(mpsProject) {
                val repo = mpsProject.repository
                // Every rejection below must come before detachNode: MPS commands do not roll back, so a
                // failure after the detach would leave the subtree removed from the model (D110).
                val (node, sourceModel, sourceConsole) = when (
                    val r = resolveEditableNodeAllowingConsole(mpsProject, nodeReference, nonEditableMessage = "Source model is not editable")
                ) {
                    is ConsoleAwareResolution.Ok -> Triple(r.node, r.model, r.console)
                    is ConsoleAwareResolution.Err -> return@executeShortCommandOnEdt r.errJson
                }
                val facade = PersistenceFacade.getInstance()
                val previousParent = node.parent
                val previousLink = node.containmentLink
                val previous = if (previousParent != null) "previousParentReference" to facade.asString(previousParent.reference)
                    else "previousModelReference" to facade.asString(sourceModel.reference)

                if (newParentRef != null) {
                    val (newParent, targetModel, targetConsole) = when (
                        val r = resolveEditableNodeAllowingConsole(mpsProject, newParentRef,
                            { "New parent node '$it' not found" },
                            "Target model is not editable")
                    ) {
                        is ConsoleAwareResolution.Ok -> Triple(r.node, r.model, r.console)
                        is ConsoleAwareResolution.Err -> return@executeShortCommandOnEdt r.errJson
                    }

                    // Console-boundary guard: a node may be relocated WITHIN the current console command,
                    // or BETWEEN project models, but never across the console boundary. The console model
                    // is a throwaway temp model, so moving project nodes into it (or console nodes out of
                    // it) is meaningless and would try to persist the temp model. Both resolutions admit a
                    // console node only from the current command of this project's console.
                    if (targetConsole != null && sourceConsole?.consoleModel?.reference != targetConsole.consoleModel.reference) {
                        return@executeShortCommandOnEdt errJson(
                            "MOVE_NODE_TO_PARENT cannot move a node from outside the MPS Console into the " +
                                "console input. Build the console command with mps_mcp_parse_java_and_insert " +
                                "(insert.mode \"console\") or mps_mcp_insert_console_command_from_json.",
                            McpErrorCode.INVALID_REQUEST
                        )
                    }
                    if (targetConsole == null && sourceConsole != null) {
                        return@executeShortCommandOnEdt errJson(
                            "MOVE_NODE_TO_PARENT cannot move a node out of the MPS Console input into a project " +
                                "model: the console model is temporary. Recreate the node in the project model instead.",
                            McpErrorCode.INVALID_REQUEST
                        )
                    }
                    if (sourceConsole != null && previousParent != null) {
                        moveChildConsoleError(nodeReference, previousParent, currentConsoleCommand(sourceConsole.consoleModel))
                            ?.let { return@executeShortCommandOnEdt errJson(it, McpErrorCode.INVALID_REQUEST) }
                    }
                    if (isSameOrDescendantOf(newParent, node)) {
                        return@executeShortCommandOnEdt errJson(
                            "Cannot move '$nodeReference' under '$newParentRef': the new parent is the node itself " +
                                "or one of its descendants.",
                            McpErrorCode.INVALID_REQUEST
                        )
                    }

                    // role is required together with newParentRef (MOVE_NODE_TO_PARENT_KEYS).
                    val roleName = checkNotNull(role)
                    val gate = ConceptGate(mpsProject)
                    gate.require(newParent.concept, "Concept '${structureQualifiedName(newParent.concept)}' of new parent '$newParentRef'", NODE_EDIT_NOT_BUILT)
                    gate.require(node.concept, "Concept '${structureQualifiedName(node.concept)}' of moved node '$nodeReference'", NODE_EDIT_NOT_BUILT)
                    val containmentLink = newParent.concept.containmentLinks.find { it.name == roleName }
                        ?: gate.staleFeature(newParent.concept, StructureDeclarations.FeatureKind.CHILD, roleName, "parameter role", NODE_EDIT_NOT_BUILT)?.let { throw it }
                        ?: return@executeShortCommandOnEdt roleNotFoundErr(roleName, newParent, node, repo)
                    if (!node.concept.isSubConceptOf(containmentLink.targetConcept)) {
                        throw childAssignabilityFailure("nodeReference", node.concept, containmentLink, newParent.concept, targetModel)
                    }

                    val details = mapOf(
                        "movedNode" to facade.asString(node.reference),
                        previous,
                        "parentReference" to facade.asString(newParent.reference),
                        "role" to containmentLink.name,
                    )
                    if (containmentLink.isMultiple) {
                        // Reject an out-of-range index BEFORE detaching so an invalid request leaves the
                        // model untouched. A position past the child count is NOT rejected — the
                        // append/clamp decision is made post-detach by resolveInsertIndex (below),
                        // against the destination role's then-current count, so it never sees an invalid
                        // value here and never returns Invalid. Matches the other insert tools.
                        if (position != null && position < -1) {
                            return@executeShortCommandOnEdt errJson(
                                "position $position is invalid for role '${containmentLink.name}'; use -1 " +
                                    "or omit position to append, or supply a value >= 0",
                                McpErrorCode.INVALID_REQUEST
                            )
                        }
                    } else {
                        singleRolePositionError(containmentLink.name, position)
                            ?.let { return@executeShortCommandOnEdt errJson(it, McpErrorCode.INVALID_REQUEST) }
                        // Unlike update_node ADD CHILD, which replaces the occupant of a single role, a move
                        // never deletes a node the caller did not name. The rejection names the exact
                        // deletion instead (study D142: the occupant is often a node-factory placeholder,
                        // e.g. a fresh TemplateDeclaration's contentNode), so the caller needs no lookup.
                        val occupant = newParent.getChildren(containmentLink).firstOrNull()
                        if (occupant != null) {
                            if (occupant.reference == node.reference) {
                                return@executeShortCommandOnEdt okJson(nodeInfoJsonObjectWithIndex(node, mpsProject), details = details)
                            }
                            val occupantRef = facade.asString(occupant.reference)
                            val occupied = "Role '${containmentLink.name}' of '$newParentRef' is single-valued " +
                                "(${getCardinality(containmentLink)}) and already holds " +
                                "'$occupantRef' (${occupant.concept.name}). MOVE_NODE_TO_PARENT does not replace it: "
                            val occupantDetails = linkedMapOf<String, Any?>(
                                "occupant" to linkedMapOf("reference" to occupantRef, "concept" to occupant.concept.name),
                            )
                            // The moved node inside the occupant (an unwrap): deleting the occupant would
                            // delete the node too, so there is no one-call recovery to offer.
                            if (isSameOrDescendantOf(node, occupant)) {
                                return@executeShortCommandOnEdt errJson(
                                    occupied + "the moved node lies inside that node, so deleting it would delete " +
                                        "the moved node too. Move it out first, then delete the occupant " +
                                        "and retry this move; or replace the occupant in one step with " +
                                        "mps_mcp_update_node SET CHILD and a blueprint.",
                                    McpErrorCode.INVALID_REQUEST,
                                    details = occupantDetails + ("movedNodeInsideOccupant" to true),
                                )
                            }
                            return@executeShortCommandOnEdt errJson(
                                occupied + "move that node elsewhere, or delete it with mps_mcp_update_node " +
                                    "operation=SET kind=CHILD childNodeRef='$occupantRef' (omit childJson), then " +
                                    "retry this move unchanged (details.recovery).",
                                McpErrorCode.INVALID_REQUEST,
                                details = occupantDetails + ("recovery" to linkedMapOf(
                                    "tool" to "mps_mcp_update_node",
                                    "operation" to "SET",
                                    "kind" to "CHILD",
                                    "childNodeRef" to occupantRef,
                                )),
                            )
                        }
                    }

                    detachNode(node, sourceModel)

                    // Add to new parent at the resolved index (childrenInRole snapshot is post-detach).
                    val childrenInRole = newParent.getChildren(containmentLink).toList()
                    when (val ix = resolveInsertIndex(containmentLink.name, position, childrenInRole.size)) {
                        is InsertIndex.At -> newParent.insertChildBefore(containmentLink, node, childrenInRole[ix.index])
                        else -> newParent.addChild(containmentLink, node)
                    }
                    val crossModel = sourceModel.reference != targetModel.reference
                    // A cross-model move is always between project models: the console guards above
                    // keep a console move inside the one console model.
                    val addedLanguages = if (crossModel) UsedLanguages.addMissingFor(targetModel, repo, listOf(node)) else emptyList()
                    val fixResult = if (crossModel) performFixReferences(mpsProject, node) else null
                    // Persist the project target, or refresh imports for a console target (the console
                    // temp model is never saved to disk). For a cross-model project move also persist the
                    // source model; a within-console move keeps source and target in the same model.
                    val warn = persistOrRefreshConsole(targetModel, targetConsole)
                    if (crossModel) {
                        saveModelAndModule(sourceModel)
                    }
                    // Report the moved node's actual index so a caller that overshot `position`
                    // (now clamped to an append) can see where it landed.
                    val nodeInfo = nodeInfoJsonObjectWithIndex(node, mpsProject)
                    okJson(
                        if (fixResult != null) withFixReferencesInfo(nodeInfo, fixResult) else nodeInfo,
                        warnings = listOfNotNull(
                            emptiedRequiredRoleWarning(previousParent, previousLink),
                            incomingUsagesWarning(node).takeIf { crossModel },
                            deprecatedChildRoleWarning(newParent.concept, containmentLink, repo),
                            warn,
                        ),
                        details = details + addedUsedLanguagesDetails(addedLanguages, mpsProject),
                    )

                } else {
                    val targetModel = when (val r = resolveEditableModel(mpsProject, checkNotNull(modelReference))) {
                        is EditableModelResolution.Ok -> r.model
                        is EditableModelResolution.Err -> return@executeShortCommandOnEdt r.errJson
                    }
                    // Make-root is a project-model operation: resolveEditableModel already refuses a
                    // non-project (incl. console) target model.
                    if (sourceConsole != null) {
                        return@executeShortCommandOnEdt errJson(
                            "MOVE_NODE_TO_PARENT cannot make a node of the MPS Console input a root: the console " +
                                "model is temporary and holds a single command. Recreate the node as a root of the " +
                                "project model instead.",
                            McpErrorCode.INVALID_REQUEST
                        )
                    }
                    if (!isRootable(node.concept, repo)) {
                        return@executeShortCommandOnEdt errJson(
                            "Concept '${node.concept.name}' is not a rootable concept, so '$nodeReference' cannot " +
                                "be made a root; pass newParentRef and role to move it under another node instead.",
                            McpErrorCode.INVALID_REQUEST
                        )
                    }

                    detachNode(node, sourceModel)

                    // Add as root
                    targetModel.addRootNode(node)
                    val crossModel = sourceModel.reference != targetModel.reference
                    val addedLanguages = if (crossModel) UsedLanguages.addMissingFor(targetModel, repo, listOf(node)) else emptyList()
                    val fixResult = if (crossModel) performFixReferences(mpsProject, node) else null
                    saveModelAndModule(targetModel)
                    if (crossModel) {
                        saveModelAndModule(sourceModel)
                    }
                    val nodeInfo = nodeInfoJsonObject(node, mpsProject)
                    okJson(
                        if (fixResult != null) withFixReferencesInfo(nodeInfo, fixResult) else nodeInfo,
                        warnings = listOfNotNull(
                            listOfNotNull("role".takeIf { role != null }, "position".takeIf { position != null })
                                .takeIf { it.isNotEmpty() }
                                ?.let { ignored ->
                                    "${ignored.joinToString(" and ") { "'$it'" }} " +
                                        "${if (ignored.size == 1) "applies" else "apply"} only with newParentRef; " +
                                        "ignored when making the node a root"
                                },
                            emptiedRequiredRoleWarning(previousParent, previousLink),
                            incomingUsagesWarning(node).takeIf { crossModel },
                        ),
                        details = mapOf(
                            "movedNode" to facade.asString(node.reference),
                            previous,
                            "modelReference" to facade.asString(targetModel.reference),
                        ) + addedUsedLanguagesDetails(addedLanguages, mpsProject),
                    )
                }
            }
        }
    }

    /**
     * The NOT_FOUND rejection of an unknown [roleName] under [newParent], listing the roles of its
     * concept that accept [node] so the retry takes one call.
     */
    private fun roleNotFoundErr(roleName: String, newParent: SNode, node: SNode, repo: SRepository): String {
        val candidates = AssignabilityHints.acceptingLinks(newParent.concept, node.concept)
        val fitting = if (candidates.isEmpty()) "; none of its child roles accepts a '${node.concept.name}'"
            else "; child roles that accept a '${node.concept.name}': " +
                candidates.joinToString(", ") { "'${it.name}' (${getCardinality(it)})" }
        return errJson(
            "Child role '$roleName' not found in concept '${newParent.concept.name}'$fitting",
            McpErrorCode.NOT_FOUND,
            mapOf("candidateRoles" to candidates.map { containmentLinkInfoJsonObject(it, repo) }),
        )
    }


    /** A warning when the move emptied the mandatory single role [link] of [previousParent], or null. */
    private fun emptiedRequiredRoleWarning(previousParent: SNode?, link: SContainmentLink?): String? {
        if (previousParent == null || link == null || link.isMultiple || link.isOptional) return null
        if (previousParent.getChildren(link).any()) return null
        return "The required role '${link.name}' (1) of the previous parent " +
            "'${PersistenceFacade.getInstance().asString(previousParent.reference)}' is now empty; a model check " +
            "reports it until the role gets a child."
    }

    private fun incomingUsagesWarning(node: SNode): String =
        "'${PersistenceFacade.getInstance().asString(node.reference)}' moved to another model. References within " +
            "and out of the moved subtree were kept resolvable (see data.fixReferences), but MOVE_NODE_TO_PARENT does " +
            "not update incoming usages: any references to its nodes from elsewhere, including its previous model, " +
            "still name that model and no longer resolve. For a full move, use MPS's Move refactoring in the IDE."

    private fun detachNode(node: SNode, sourceModel: EditableSModel) {
        val currentParent = node.parent
        if (currentParent != null) {
            currentParent.removeChild(node)
        } else {
            sourceModel.removeRootNode(node)
        }
    }


}

/** No line ends with whitespace and the text ends with no blank line; blank lines inside stay. */
internal fun trimTrailingWhitespace(text: String): String =
    text.lines().joinToString("\n") { it.trimEnd() }.trimEnd('\n')
