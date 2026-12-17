package jetbrains.mps.agents.mcp.tools.unit

import jetbrains.mps.agents.mcp.tools.*
import jetbrains.mps.agents.mcp.tools.common.*
import jetbrains.mps.agents.mcp.tools.java.JavaSyntaxProblems

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSyntaxException
import jetbrains.mps.errors.MessageStatus
import jetbrains.mps.errors.item.EditorQuickFix
import jetbrains.mps.errors.item.FlavouredItem
import jetbrains.mps.errors.item.IssueKindReportItem
import jetbrains.mps.errors.item.ModelReportItem
import jetbrains.mps.errors.item.NodeReportItem
import jetbrains.mps.errors.item.QuickFixBase
import jetbrains.mps.errors.item.QuickFixReportItem
import jetbrains.mps.errors.messageTargets.MessageTarget
import jetbrains.mps.errors.messageTargets.NodeMessageTarget
import jetbrains.mps.errors.messageTargets.PropertyMessageTarget
import jetbrains.mps.java.core.newparser.FeatureKind
import jetbrains.mps.persistence.PersistenceRegistry
import jetbrains.mps.project.ModuleId
import jetbrains.mps.project.structure.modules.ModuleReference
import jetbrains.mps.smodel.SNodeId
import jetbrains.mps.smodel.adapter.ids.MetaIdFactory
import jetbrains.mps.smodel.adapter.ids.SConceptId
import jetbrains.mps.smodel.adapter.structure.MetaAdapterFactory
import jetbrains.mps.smodel.adapter.structure.concept.SConceptAdapter
import jetbrains.mps.smodel.runtime.ConceptDescriptor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.AfterClass
import org.junit.Assume
import org.junit.BeforeClass
import org.junit.Test
import org.jetbrains.mps.openapi.language.SAbstractConcept
import org.jetbrains.mps.openapi.language.SConcept
import org.jetbrains.mps.openapi.language.SConceptFeature
import org.jetbrains.mps.openapi.language.SContainmentLink
import org.jetbrains.mps.openapi.language.SDataType
import org.jetbrains.mps.openapi.language.SEnumeration
import org.jetbrains.mps.openapi.language.SEnumerationLiteral
import org.jetbrains.mps.openapi.language.SInterfaceConcept
import org.jetbrains.mps.openapi.language.SLanguage
import org.jetbrains.mps.openapi.language.SProperty
import org.jetbrains.mps.openapi.language.SReferenceLink
import org.jetbrains.mps.openapi.language.SType
import org.jetbrains.mps.openapi.model.SModel
import org.jetbrains.mps.openapi.model.SModelReference
import org.jetbrains.mps.openapi.model.SNode
import org.jetbrains.mps.openapi.model.SNodeAccessUtil
import org.jetbrains.mps.openapi.model.SReference
import org.jetbrains.mps.openapi.model.SNodeReference
import org.jetbrains.mps.openapi.module.SModuleReference
import org.jetbrains.mps.openapi.persistence.PersistenceFacade
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.io.File
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Proxy
import java.nio.file.Files
import java.util.UUID
import java.util.WeakHashMap

class AbstractOpsPropertyProblemsTest {

    companion object {
        private val TEST_ACCESS_UTIL = TestSNodeAccessUtil()
        private var previousAccessUtil: SNodeAccessUtil? = null

        @JvmStatic
        @BeforeClass
        fun setUpSNodeAccessUtil() {
            previousAccessUtil = TEST_ACCESS_UTIL.globalInstance()
            try {
                SNodeAccessUtil.setInstance(TEST_ACCESS_UTIL)
                if (PersistenceFacade.getInstance() == null) {
                    PersistenceRegistry(null, null).init()
                }
            } catch (t: Throwable) {
                SNodeAccessUtil.setInstance(previousAccessUtil)
                throw t
            }
        }

        @JvmStatic
        @AfterClass
        fun restoreSNodeAccessUtil() {
            SNodeAccessUtil.setInstance(previousAccessUtil)
        }
    }

    private object TestLanguage : SLanguage {
        override fun getQualifiedName(): String = "test.lang"

        override fun getSourceModuleReference(): SModuleReference =
            ModuleReference("test.lang", ModuleId.regular(UUID(0L, 4L)))
    }

    private val ops = object : AbstractOps() {
        fun hasLocalProblemsForTest(node: SNode, problems: Map<SNode, List<NodeReportItem>>) = hasLocalProblems(node, problems)
        fun hasAnyProblemsForTest(node: SNode, problems: Map<SNode, List<NodeReportItem>>) = hasAnyProblems(node, problems)
        fun nodeWithProblemsListForTest(node: SNode, problems: Map<SNode, List<NodeReportItem>>) =
            nodeWithProblemsListJsonArray(node, problems)

        /** The `details` that [addInfoMessages] builds from the [infoSummary] of each root, merged via [mergeTallies] in order. */
        fun infoDetailsForTest(vararg roots: Pair<SNode, Map<SNode, List<NodeReportItem>>>): Map<String, Any?> {
            val tallies = LinkedHashMap<Pair<MessageStatus, String>, ProblemTally>()
            for ((root, problems) in roots) mergeTallies(tallies, infoSummary(root, problems).values)
            return mutableMapOf<String, Any?>().also { addInfoMessages(it, tallies.values) }
        }

        fun quickFixIdForTest(fix: QuickFixBase) = quickFixId(fix)

        /** `(concept, name)` of [problemNodeLabel] for [node]. */
        fun problemNodeLabelForTest(node: SNode): Pair<String, String?> = problemNodeLabel(node).let { it.concept to it.name }
        fun nodeWithProblemsToJsonForTest(node: SNode, problems: Map<SNode, List<NodeReportItem>>) =
            nodeWithProblemsToJson(node, problems, deep = false)

        fun readJsonOrFileForTest(jsonOrPath: String?, dryRun: Boolean = false) = readJsonOrFile(jsonOrPath, dryRun)

        fun nodeHierarchyToJsonForTest(node: SNode, deep: Boolean = false) = nodeHierarchyToJson(node, deep)

        /** `(errors, warnings)` — unwrapped because [AbstractOps.ProblemCounts] is protected. */
        fun problemCountsForTest(node: SNode, problems: Map<SNode, List<NodeReportItem>>): Pair<Int, Int> {
            val counts = problemCounts(node, problems)
            return counts.errors to counts.warnings
        }

        /**
         * `(errors, warnings, rowJson)` for [node]'s subtree with `messages` and `moreMessages`
         * rendered onto `rowJson` at [perRow] — exercises [problemSummary] and [addMessagesToRow].
         */
        fun problemSummaryForTest(
            node: SNode,
            problems: Map<SNode, List<NodeReportItem>>,
            perRow: Int = MAX_PROBLEM_MESSAGES_PER_ROW,
            nodesPerMessage: Int = MAX_PROBLEM_NODES_PER_MESSAGE,
        ): Triple<Int, Int, JsonObject> {
            val summary = problemSummary(node, problems)
            val row = JsonObject()
            addMessagesToRow(row, summary.tallies.values, perRow, nodesPerMessage)
            return Triple(summary.errors, summary.warnings, row)
        }

        /**
         * Merges [root]'s tallies into [modelProblems]' via [mergeTallies], renders the merged row, then adds
         * [extraNode] to every merged tally and re-renders [root]'s own tallies: the second row shows whether
         * the merge copied the node sets or shared them.
         */
        fun mergedAndSourceRowsForTest(
            modelProblems: List<ModelReportItem>,
            root: SNode,
            problems: Map<SNode, List<NodeReportItem>>,
            extraNode: SNodeReference,
        ): Pair<JsonObject, JsonObject> {
            val tallies = modelProblemSummary(modelProblems).tallies
            val rootTallies = problemSummary(root, problems).tallies
            mergeTallies(tallies, rootTallies.values)
            val merged = JsonObject().also { addMessagesToRow(it, tallies.values) }
            tallies.values.forEach { it.nodes.add(extraNode) }
            return merged to JsonObject().also { addMessagesToRow(it, rootTallies.values) }
        }

        /** A module `perRoot` row's `messages`: [modelProblems] tallies with [root]'s merged in via [mergeTallies]. */
        fun moduleRowMessagesForTest(
            modelProblems: List<ModelReportItem>,
            root: SNode,
            problems: Map<SNode, List<NodeReportItem>>,
        ): JsonObject {
            val tallies = modelProblemSummary(modelProblems).tallies
            mergeTallies(tallies, problemSummary(root, problems).tallies.values)
            return JsonObject().also { addMessagesToRow(it, tallies.values) }
        }

        /** `(dataJson, messagesPerRow, nodesPerMessage)` from [choosePerRootForm] for synthetic `(baseRow, (node, problems))` inputs. */
        fun choosePerRootFormForTest(
            rows: List<Pair<JsonObject, Pair<SNode, Map<SNode, List<NodeReportItem>>>>>,
            maxInlineBytes: Int,
        ): Triple<String, Int?, Int?> {
            val built = rows.map { (base, pair) ->
                val summary = problemSummary(pair.first, pair.second)
                base to summary.tallies.values
            }
            val choice = choosePerRootForm(built, maxInlineBytes)
            return Triple(choice.dataJson, choice.messagesPerRow, choice.nodesPerMessage)
        }

        fun resolveNodeReferenceForTest(repository: org.jetbrains.mps.openapi.module.SRepository, nodeRefStr: String) =
            resolveNodeReference(repository, nodeRefStr)

        fun saveToTempFileForTest(json: String) = saveToTempFile(json)

        fun finalizeResultForTest(json: String, maxInlineBytes: Int) = finalizeResult(json, maxInlineBytes)

        fun errJsonForTest(
            message: String?,
            code: AbstractOps.McpErrorCode? = null,
            details: Map<String, Any?> = emptyMap(),
            warnings: List<String> = emptyList()
        ) = errJson(message, code, details, warnings)

        fun okJsonRawForTest(payload: String) = okJson(payload)

        fun okJsonStringForTest(payload: String) = okJsonString(payload)

        fun okJsonElementForTest(payload: com.google.gson.JsonElement) = okJson(payload)

        fun toolFailureForTest(activity: String, e: Throwable) = toolFailure(activity, e)

        suspend fun coroutineProgressMonitorForTest() = coroutineProgressMonitor()

        fun validateFeatureIdForTest(
            node: SNode,
            rawId: String?,
            propertyName: String,
            featureKind: String,
            deserialize: (String) -> SConceptFeature
        ) = validateFeatureId(node, rawId, propertyName, featureKind, deserialize)
    }

    private val nodeOps = object : AbstractNodeOps() {
        fun readNodeJsonOrFileForTest(jsonOrPath: String?, dryRun: Boolean = false) = readNodeJsonOrFile(jsonOrPath, dryRun)

        fun instantiateNodeForTest(jsonObject: com.google.gson.JsonObject, model: SModel, jsonPath: String = "$") =
            instantiateNode(jsonObject, model, dryRun = true, jsonPath = jsonPath)

        fun setPropertyForTest(node: SNode, sProperty: SProperty, propertyValue: String?) =
            setProperty(node, sProperty, propertyValue)

        fun instantiationFailedForTest(prefix: String, e: Exception, warnings: List<String>) =
            instantiationFailed(prefix, e, warnings)

        suspend fun rejectUnknownTopLevelParametersForTest(tool: String, allowed: Set<String>) =
            rejectUnknownTopLevelParameters(tool, allowed)
    }

    private val nodeToolset = MPSNodeMcpToolset()

    @Test
    fun enumDefaultLiteralIsNotReportedAsProblem() {
        val property = TestEnumProperty()
        val node = jetbrains.mps.smodel.SNode(TestConcept(listOf(property)))
        node.setId(SNodeId.Regular(1L))
        TEST_ACCESS_UTIL.setRawProperty(node, property, TestEnumLiteral("DEFAULT"))

        val problems = emptyMap<SNode, List<NodeReportItem>>()

        assertFalse(ops.hasLocalProblemsForTest(node, problems))

        val json = ops.nodeWithProblemsToJsonForTest(node, problems)
        assertTrue(json.contains("\"properties\":[{\"name\":\"enumProp\""))
        assertFalse(json.contains("Empty enumeration property"))
        assertFalse(json.contains("invalid property value"))
    }

    @Test
    fun missingEnumLiteralIsStillReportedAsProblem() {
        val property = TestEnumProperty()
        val node = jetbrains.mps.smodel.SNode(TestConcept(listOf(property)))
        node.setId(SNodeId.Regular(2L))

        val problems = emptyMap<SNode, List<NodeReportItem>>()

        assertTrue(ops.hasLocalProblemsForTest(node, problems))

        val json = ops.nodeWithProblemsToJsonForTest(node, problems)
        assertTrue(json.contains("Empty enumeration property"))
    }

    @Test
    fun nullableUnsetEnumIsNotReportedAsProblemWhileCorruptStoredValueIs_D151() {
        val property = TestNullableEnumProperty()
        val unsetNode = jetbrains.mps.smodel.SNode(TestConcept(listOf(property))).also { it.setId(SNodeId.Regular(201L)) }
        val problems = emptyMap<SNode, List<NodeReportItem>>()

        assertFalse("unset nullable enum must not report a local problem", ops.hasLocalProblemsForTest(unsetNode, problems))
        val cleanJson = ops.nodeWithProblemsToJsonForTest(unsetNode, problems)
        assertFalse("unset nullable enum must not synthesize Empty enumeration property: $cleanJson", cleanJson.contains("Empty enumeration property"))
        val (cleanErrors, cleanWarnings, cleanRow) = ops.problemSummaryForTest(unsetNode, problems)
        assertEquals(0, cleanErrors)
        assertEquals(0, cleanWarnings)
        assertFalse(cleanRow.has("messages"))

        val corruptNode = jetbrains.mps.smodel.SNode(TestConcept(listOf(property))).also { it.setId(SNodeId.Regular(202L)) }
        TEST_ACCESS_UTIL.setRawProperty(corruptNode, property, SType.NOT_A_VALUE)
        assertTrue("corrupt stored nullable enum must still report a local problem", ops.hasLocalProblemsForTest(corruptNode, problems))
        val corruptJson = ops.nodeWithProblemsToJsonForTest(corruptNode, problems)
        assertTrue("corrupt stored nullable enum must report Empty enumeration property: $corruptJson", corruptJson.contains("Empty enumeration property"))
        val (corruptErrors, _, _) = ops.problemSummaryForTest(corruptNode, problems)
        assertEquals(1, corruptErrors)
    }

    @Test
    fun printedUnnamedNodeOmitsNameFromPropertiesWhileRecordingFallbackPresentation_D149() {
        val namedConceptNameProp = object : jetbrains.mps.smodel.adapter.structure.property.SPropertyAdapterById(
            (jetbrains.mps.smodel.SNodeUtil.property_INamedConcept_name as jetbrains.mps.smodel.adapter.structure.property.SPropertyAdapterById).id,
            "name",
        ) {
            override fun getPropertyDescriptor(): jetbrains.mps.smodel.runtime.PropertyDescriptor? = null
            override fun getType(): SDataType = jetbrains.mps.smodel.adapter.structure.types.SPrimitiveTypes.STRING
        }
        val namedConcept = TestConcept(listOf(namedConceptNameProp))
        val unnamed = jetbrains.mps.smodel.SNode(namedConcept).also { it.setId(SNodeId.Regular(203L)) }
        val unnamedJson = JsonParser.parseString(ops.nodeHierarchyToJsonForTest(unnamed)).asJsonObject
        assertTrue("printed node carries reference + empty properties when name is unset: $unnamedJson", unnamedJson.has("reference"))
        assertEquals(unnamedJson.get("name").asString, unnamedJson.get("presentation").asString)
        assertEquals(0, unnamedJson.getAsJsonArray("properties").size())

        val customNameProperty = TestStringProperty("name")
        val nonNamedConceptNode = jetbrains.mps.smodel.SNode(TestConcept(listOf(customNameProperty))).also { it.setId(SNodeId.Regular(204L)) }
        val nonNamedJson = JsonParser.parseString(ops.nodeHierarchyToJsonForTest(nonNamedConceptNode)).asJsonObject
        assertFalse(
            "non-INamedConcept concept with custom 'name' property must not emit fallback presentation: $nonNamedJson",
            nonNamedJson.has("presentation"),
        )
    }

    @Test
    fun isDefaultTrueOnNonEnumOrNullableEnumPreservesValue() {
        val aliasProp = TestStringProperty("alias")
        val nullableEnumProp = TestNullableEnumProperty()
        val concept = TestConcept(listOf(aliasProp, nullableEnumProp))
        val dummyModelRef = jetbrains.mps.smodel.SModelReference(null, jetbrains.mps.smodel.SModelId.regular(UUID(0L, 100L)), "diag.isDefault")
        val dummyModel = Proxy.newProxyInstance(
            SModel::class.java.classLoader,
            arrayOf(SModel::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "getReference" -> dummyModelRef
                "getRepository" -> null
                "isReadOnly" -> false
                else -> null
            }
        } as SModel
        val node = object : jetbrains.mps.smodel.SNode(concept) {
            override fun getModel(): SModel = dummyModel
        }.also { it.setId(SNodeId.Regular(206L)) }

        val blueprint = JsonParser.parseString(
            """
            {
              "concept": "test.lang.structure.TestConcept",
              "properties": [
                { "name": "alias", "value": "keptAlias", "isDefault": true },
                { "name": "nullableEnumProp", "value": "OPT_A", "isDefault": true }
              ]
            }
            """.trimIndent()
        ).asJsonObject

        nodeOps.updateNodeFromBlueprint(node, blueprint, dryRun = false)
        assertEquals("non-enum property with isDefault:true must not be dropped", "keptAlias", node.getProperty(aliasProp))
        assertEquals(
            "nullable enum property with isDefault:true and explicit value must not be dropped",
            "OPT_A",
            (SNodeAccessUtil.getPropertyValue(node, nullableEnumProp) as TestEnumLiteral).name,
        )
    }

    @Test
    fun updateNodeFromBlueprintAcceptsExplicitJsonNullInPropertiesAndReferences() {
        val aliasProp = TestStringProperty("alias")
        val concept = TestConcept(listOf(aliasProp))
        val dummyModelRef = jetbrains.mps.smodel.SModelReference(null, jetbrains.mps.smodel.SModelId.regular(UUID(0L, 99L)), "diag.model")
        val dummyModel = Proxy.newProxyInstance(
            SModel::class.java.classLoader,
            arrayOf(SModel::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "getReference" -> dummyModelRef
                "getRepository" -> null
                "isReadOnly" -> false
                else -> null
            }
        } as SModel
        val node = object : jetbrains.mps.smodel.SNode(concept) {
            override fun getModel(): SModel = dummyModel
        }.also { it.setId(SNodeId.Regular(205L)) }
        node.setProperty(aliasProp, "oldAlias")

        val blueprint = JsonParser.parseString(
            """
            {
              "concept": "test.lang.structure.TestConcept",
              "properties": [
                { "name": null, "value": "ignored" },
                { "name": "alias", "value": null }
              ],
              "references": [
                { "role": null, "target": null }
              ]
            }
            """.trimIndent()
        ).asJsonObject

        nodeOps.updateNodeFromBlueprint(node, blueprint, dryRun = true)
        assertEquals("dryRun must preserve existing property", "oldAlias", node.getProperty(aliasProp))

        nodeOps.updateNodeFromBlueprint(node, blueprint, dryRun = false)
        assertNull("non-dryRun value:null must clear property without crashing", node.getProperty(aliasProp))
    }

    @Test
    fun rejectUnknownTopLevelParametersSkipsExplicitJsonNullAndSuggestsNearMiss_D138() {
        val dummyProject = Proxy.newProxyInstance(
            com.intellij.openapi.project.Project::class.java.classLoader,
            arrayOf(com.intellij.openapi.project.Project::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "getName" -> "dummy"
                "isDisposed" -> false
                "hashCode" -> 0
                "equals" -> false
                "toString" -> "dummyProject"
                else -> null
            }
        } as com.intellij.openapi.project.Project
        val emptySchema = com.intellij.mcpserver.McpToolSchema(
            kotlinx.serialization.json.JsonObject(emptyMap()),
            emptySet(),
            emptyMap(),
            com.intellij.mcpserver.McpToolSchema.DEFAULT_DEFINITIONS_PATH,
        )
        val descriptor = com.intellij.mcpserver.McpToolDescriptor(
            name = "mps_mcp_run_migrations",
            description = "",
            category = com.intellij.mcpserver.McpToolCategory("test", "test"),
            fullyQualifiedName = "mps_mcp_run_migrations",
            inputSchema = emptySchema,
            outputSchema = emptySchema,
        )
        fun callWithRawArgs(rawArgs: Map<String, kotlinx.serialization.json.JsonElement>): String? {
            val callInfo = com.intellij.mcpserver.McpCallInfo(
                0,
                com.intellij.mcpserver.ClientInfo("diag", "0"),
                dummyProject,
                descriptor,
                kotlinx.serialization.json.JsonObject(rawArgs),
                kotlinx.serialization.json.JsonObject(emptyMap()),
                com.intellij.mcpserver.impl.McpServerService.McpSessionOptions(
                    com.intellij.mcpserver.impl.McpServerService.AskCommandExecutionMode.DONT_ASK,
                    com.intellij.mcpserver.McpToolFilter.AllowAll,
                ),
            )
            return runBlocking(com.intellij.mcpserver.McpCallAdditionalDataElement(callInfo)) {
                nodeOps.rejectUnknownTopLevelParametersForTest(
                    "mps_mcp_run_migrations",
                    setOf("operation", "modules", "haltOnPrecheckFailure", "haltOnDependencyError"),
                )
            }
        }

        assertNull(
            "explicit JsonNull and projectPath must be tolerated",
            callWithRawArgs(
                mapOf(
                    "operation" to kotlinx.serialization.json.JsonPrimitive("CHECK"),
                    "echoedUnsetKey" to kotlinx.serialization.json.JsonNull,
                    "projectPath" to kotlinx.serialization.json.JsonPrimitive("/tmp/p"),
                )
            ),
        )

        val rejection = callWithRawArgs(
            mapOf(
                "action" to kotlinx.serialization.json.JsonPrimitive("CHECK"),
                "Action" to kotlinx.serialization.json.JsonPrimitive("CHECK"),
                "module" to kotlinx.serialization.json.JsonPrimitive("my.mod"),
            )
        )
        assertTrue("expected rejection for non-null unknown keys", rejection != null)
        val envelope = JsonParser.parseString(rejection!!).asJsonObject
        val error = envelope.get("error").asString
        assertTrue("expected near-miss hint for 'module': $error", error.contains("'module' (did you mean 'modules'?)"))
        assertTrue("expected RequiredParameterNearMisses hint for 'action': $error", error.contains("'action' (did you mean 'operation'?)"))
        assertTrue("expected case-insensitive RequiredParameterNearMisses hint for 'Action': $error", error.contains("'Action' (did you mean 'operation'?)"))

        val zeroParamCallInfo = com.intellij.mcpserver.McpCallInfo(
            0,
            com.intellij.mcpserver.ClientInfo("diag", "0"),
            dummyProject,
            descriptor,
            kotlinx.serialization.json.JsonObject(mapOf("extra" to kotlinx.serialization.json.JsonPrimitive("x"))),
            kotlinx.serialization.json.JsonObject(emptyMap()),
            com.intellij.mcpserver.impl.McpServerService.McpSessionOptions(
                com.intellij.mcpserver.impl.McpServerService.AskCommandExecutionMode.DONT_ASK,
                com.intellij.mcpserver.McpToolFilter.AllowAll,
            ),
        )
        val zeroParamRejection = runBlocking(com.intellij.mcpserver.McpCallAdditionalDataElement(zeroParamCallInfo)) {
            nodeOps.rejectUnknownTopLevelParametersForTest("mps_mcp_list_open_projects", emptySet())
        }
        assertTrue("zero-parameter tool must reject unknown keys", zeroParamRejection != null)
        val zeroParamError = JsonParser.parseString(zeroParamRejection!!).asJsonObject.get("error").asString
        assertTrue(
            "zero-parameter tool must say it takes no parameters instead of empty Allowed: $zeroParamError",
            zeroParamError.contains("This tool takes no parameters (other than 'projectPath').") && !zeroParamError.contains("Allowed:"),
        )
    }

    private fun mcpCallInfo(
        toolName: String,
        rawArgs: Map<String, kotlinx.serialization.json.JsonElement>,
    ): com.intellij.mcpserver.McpCallInfo {
        val dummyProject = Proxy.newProxyInstance(
            com.intellij.openapi.project.Project::class.java.classLoader,
            arrayOf(com.intellij.openapi.project.Project::class.java),
        ) { _, method, _ ->
            when (method.name) {
                "getName" -> "dummy"
                "isDisposed" -> false
                "hashCode" -> 0
                "equals" -> false
                "toString" -> "dummyProject"
                else -> null
            }
        } as com.intellij.openapi.project.Project
        val emptySchema = com.intellij.mcpserver.McpToolSchema(
            kotlinx.serialization.json.JsonObject(emptyMap()),
            emptySet(),
            emptyMap(),
            com.intellij.mcpserver.McpToolSchema.DEFAULT_DEFINITIONS_PATH,
        )
        val descriptor = com.intellij.mcpserver.McpToolDescriptor(
            name = toolName,
            description = "",
            category = com.intellij.mcpserver.McpToolCategory("test", "test"),
            fullyQualifiedName = toolName,
            inputSchema = emptySchema,
            outputSchema = emptySchema,
        )
        return com.intellij.mcpserver.McpCallInfo(
            0,
            com.intellij.mcpserver.ClientInfo("diag", "0"),
            dummyProject,
            descriptor,
            kotlinx.serialization.json.JsonObject(rawArgs),
            kotlinx.serialization.json.JsonObject(emptyMap()),
            com.intellij.mcpserver.impl.McpServerService.McpSessionOptions(
                com.intellij.mcpserver.impl.McpServerService.AskCommandExecutionMode.DONT_ASK,
                com.intellij.mcpserver.McpToolFilter.AllowAll,
            ),
        )
    }

    private fun jsonString(value: String) = kotlinx.serialization.json.JsonPrimitive(value)

    private fun unknownParametersOf(rejection: String?): List<String> {
        assertNotNull("expected a rejection", rejection)
        return JsonParser.parseString(rejection!!).asJsonObject
            .getAsJsonObject("details").getAsJsonArray("unknownParameters").map { it.asString }
    }

    @Test
    fun rejectUnknownTopLevelParametersChecksTheRoutedCommand_MPS40628() {
        val runMigrationsAllowed = setOf("operation", "modules", "haltOnPrecheckFailure", "haltOnDependencyError")
        // a call that the platform router dispatches: the context still holds the router's own call
        fun routed(
            tool: String,
            allowed: Set<String>,
            rawArgs: Map<String, kotlinx.serialization.json.JsonElement>,
        ): String? = runBlocking(com.intellij.mcpserver.McpCallAdditionalDataElement(mcpCallInfo("execute_tool", rawArgs))) {
            nodeOps.rejectUnknownTopLevelParametersForTest(tool, allowed)
        }

        assertNull(
            "the reported case: a routed zero-parameter tool must not see the router's 'command' as its argument",
            routed(
                "mps_mcp_list_open_projects",
                emptySet(),
                mapOf("command" to jsonString("mps_mcp_list_open_projects"), "projectPath" to jsonString("/tmp/p")),
            ),
        )
        assertNull(
            "routed known flags must be accepted",
            routed(
                "mps_mcp_run_migrations",
                runMigrationsAllowed,
                mapOf("command" to jsonString("mps_mcp_run_migrations --operation CHECK"), "projectPath" to jsonString("/tmp/p")),
            ),
        )
        assertEquals(
            "an unknown routed flag must still be rejected, once even when repeated",
            listOf("bogus"),
            unknownParametersOf(
                routed(
                    "mps_mcp_run_migrations",
                    runMigrationsAllowed,
                    mapOf("command" to jsonString("mps_mcp_run_migrations --operation CHECK --bogus x --bogus y")),
                )
            ),
        )

        val notForwarded = routed(
            "mps_mcp_run_migrations",
            runMigrationsAllowed,
            mapOf("command" to jsonString("mps_mcp_run_migrations --operation CHECK"), "modules" to jsonString("my.mod")),
        )
        assertEquals(
            "a router argument matching a parameter name never reaches the tool and must be reported",
            listOf("modules"),
            unknownParametersOf(notForwarded),
        )
        val notForwardedError = JsonParser.parseString(notForwarded!!).asJsonObject.get("error").asString
        assertTrue(
            "expected the hint to move the argument into 'command': $notForwardedError",
            notForwardedError.contains("'modules' (not forwarded by 'execute_tool'; pass it inside 'command' as '--modules <value>')"),
        )
        assertFalse(
            "an allowed name must not be suggested as a near miss of itself: $notForwardedError",
            notForwardedError.contains("did you mean 'modules'"),
        )

        val nearMissError = JsonParser.parseString(
            routed(
                "mps_mcp_run_migrations",
                runMigrationsAllowed,
                mapOf("command" to jsonString("mps_mcp_run_migrations --operation CHECK"), "module" to jsonString("my.mod")),
            )!!
        ).asJsonObject.get("error").asString
        assertTrue(
            "expected the near miss of a router argument to point inside 'command': $nearMissError",
            nearMissError.contains("'module' (not forwarded by 'execute_tool'; did you mean '--modules' inside 'command'?)"),
        )

        val duplicatedError = JsonParser.parseString(
            routed(
                "mps_mcp_run_migrations",
                runMigrationsAllowed,
                mapOf("command" to jsonString("mps_mcp_run_migrations --operation CHECK"), "operation" to jsonString("CHECK")),
            )!!
        ).asJsonObject.get("error").asString
        assertTrue(
            "a router argument that is also inside 'command' must be named as redundant: $duplicatedError",
            duplicatedError.contains("'operation' (already passed inside 'command'; remove the 'execute_tool' argument)"),
        )

        val routedNearMissError = JsonParser.parseString(
            routed(
                "mps_mcp_run_migrations",
                runMigrationsAllowed,
                mapOf("command" to jsonString("mps_mcp_run_migrations --operation CHECK --module my.mod")),
            )!!
        ).asJsonObject.get("error").asString
        assertTrue(
            "the near miss of a routed flag must be suggested as a flag: $routedNearMissError",
            routedNearMissError.contains("'module' (did you mean '--modules'?)"),
        )

        assertEquals(
            "routed and router-argument problems must be reported together",
            listOf("bogus", "modules"),
            unknownParametersOf(
                routed(
                    "mps_mcp_run_migrations",
                    runMigrationsAllowed,
                    mapOf(
                        "command" to jsonString("mps_mcp_run_migrations --operation CHECK --bogus x"),
                        "modules" to jsonString("my.mod"),
                        "bogus" to jsonString("y"),
                        "echoedUnsetKey" to kotlinx.serialization.json.JsonNull,
                    ),
                )
            ),
        )

        val withInnerProjectPath = "mps_mcp_run_migrations --operation CHECK --projectPath /a"
        assertNull(
            "the same project path inside and next to 'command' must be accepted",
            routed(
                "mps_mcp_run_migrations",
                runMigrationsAllowed,
                mapOf("command" to jsonString(withInnerProjectPath), "projectPath" to jsonString("/a")),
            ),
        )
        val otherProject = routed(
            "mps_mcp_run_migrations",
            runMigrationsAllowed,
            mapOf("command" to jsonString(withInnerProjectPath), "projectPath" to jsonString("/b")),
        )
        assertEquals("an inner project path that is not applied must be reported", listOf("projectPath"), unknownParametersOf(otherProject))
        assertTrue(
            "expected the hint to name the applied project path",
            JsonParser.parseString(otherProject!!).asJsonObject.get("error").asString
                .contains(
                    "'projectPath' (inside 'command' it is not applied; the project comes from '/b' next to 'command': " +
                        "remove '--projectPath' or pass the same value)"
                ),
        )
        val innerOnly = routed("mps_mcp_run_migrations", runMigrationsAllowed, mapOf("command" to jsonString(withInnerProjectPath)))
        assertEquals("an inner project path without an outer one is not applied either", listOf("projectPath"), unknownParametersOf(innerOnly))
        assertTrue(
            "expected the hint to pass projectPath next to 'command'",
            JsonParser.parseString(innerOnly!!).asJsonObject.get("error").asString
                .contains(
                    "'projectPath' (inside 'command' it is not applied; pass it to 'execute_tool' next to 'command', " +
                        "where an MCP session reads it even when the schema does not list it, or omit it to use the session's project)"
                ),
        )

        val direct = runBlocking(
            com.intellij.mcpserver.McpCallAdditionalDataElement(
                mcpCallInfo("mps_mcp_list_open_projects", mapOf("command" to jsonString("mps_mcp_list_open_projects")))
            )
        ) {
            nodeOps.rejectUnknownTopLevelParametersForTest("mps_mcp_list_open_projects", emptySet())
        }
        assertEquals("a direct call is still checked against its own arguments", listOf("command"), unknownParametersOf(direct))
    }

    @Test
    fun parseRoutedCommandMirrorsTheRouter_MPS40628() {
        val quoted = parseRoutedCommand("mps_mcp_print_node --nodeReference 'r:abc(x)/123' --format \"AGENTIC VIEW\"")
        assertNotNull(quoted)
        assertEquals("mps_mcp_print_node", quoted!!.toolName)
        assertEquals(mapOf("nodeReference" to "r:abc(x)/123", "format" to "AGENTIC VIEW"), quoted.arguments)
        assertEquals(listOf("format", "nodeReference"), quoted.argumentKeys)

        assertEquals(
            "a value that starts with '--' is a value, not a flag",
            mapOf("text" to "--foo"),
            parseRoutedCommand("tool --text --foo")!!.arguments,
        )
        assertEquals(
            "a JSON value is kept verbatim",
            mapOf("findings" to "[{\"a\":1}]"),
            parseRoutedCommand("tool --findings '[{\"a\":1}]'")!!.arguments,
        )
        assertEquals("a repeated flag keeps its last value", mapOf("a" to "2"), parseRoutedCommand("tool --a 1 --a 2")!!.arguments)
        assertEquals("parsing stops at a stray token", emptyMap<String, String>(), parseRoutedCommand("tool stray --a 1")!!.arguments)
        assertEquals("a flag without a value is not an argument", emptyMap<String, String>(), parseRoutedCommand("tool --a")!!.arguments)
        assertNull(parseRoutedCommand(""))
        assertNull(parseRoutedCommand("   "))

        assertEquals(
            "mps_mcp_list_open_projects",
            routedToolCall(mcpCallInfo("execute_tool", mapOf("command" to jsonString("mps_mcp_list_open_projects"))))?.toolName,
        )
        assertNull(
            "only the router's call is a routed call",
            routedToolCall(mcpCallInfo("mps_mcp_list_open_projects", mapOf("command" to jsonString("mps_mcp_list_open_projects")))),
        )
        assertNull("a router call without 'command'", routedToolCall(mcpCallInfo("execute_tool", emptyMap())))
        assertNull(
            "a router call whose 'command' is not a string",
            routedToolCall(mcpCallInfo("execute_tool", mapOf("command" to kotlinx.serialization.json.JsonPrimitive(5)))),
        )
    }

    @Test
    fun printoutReportsAnEnumDefaultWithAFlag() {
        // D5/D12: a property holding its enumeration's default stores nothing, so the printout used
        // to omit it (or show ""), and readers counted it as missing data.
        val property = TestEnumProperty()
        val node = jetbrains.mps.smodel.SNode(TestConcept(listOf(property)))
        node.setId(SNodeId.Regular(20L))

        val json = ops.nodeHierarchyToJsonForTest(node)

        assertTrue("the default literal must be printed as the value: $json", json.contains("\"value\":\"DEFAULT\""))
        assertTrue("the printed default must carry the flag: $json", json.contains("\"isDefault\":true"))
    }

    @Test
    fun printedEnumDefaultIsAcceptedBackByThePropertyWriter() {
        // Blueprint round-trip: whatever the printer puts in `value` must be writable again.
        val property = TestEnumProperty()
        val printed = jetbrains.mps.smodel.SNode(TestConcept(listOf(property))).also { it.setId(SNodeId.Regular(21L)) }
        val json = JsonParser.parseString(ops.nodeHierarchyToJsonForTest(printed)).asJsonObject
        val value = json.getAsJsonArray("properties").single().asJsonObject.get("value").asString

        val target = jetbrains.mps.smodel.SNode(TestConcept(listOf(property)))
        target.setId(SNodeId.Regular(22L))
        nodeOps.setPropertyForTest(target, property, value)

        val stored = SNodeAccessUtil.getPropertyValue(target, property)
        assertTrue("printed default must be stored back as a literal, got: $stored", stored is TestEnumLiteral)
        assertEquals("DEFAULT", (stored as TestEnumLiteral).name)
    }

    @Test
    fun printoutKeepsASetEnumValueUnflagged() {
        // The flag must follow the *stored* value. A set non-default member is printed as its
        // declared name with no isDefault flag, even when the data type's toString cannot render it.
        val property = TestEnumProperty()
        val node = jetbrains.mps.smodel.SNode(TestConcept(listOf(property)))
        node.setId(SNodeId.Regular(23L))
        TEST_ACCESS_UTIL.setRawProperty(node, property, TestEnumLiteral("OTHER"))

        val json = ops.nodeHierarchyToJsonForTest(node)

        assertTrue("the stored literal name must be printed: $json", json.contains("\"value\":\"OTHER\""))
        assertFalse("an explicitly set value must not be flagged as a default: $json", json.contains("\"isDefault\""))
        assertFalse("the stored value must not be replaced by the default literal: $json", json.contains("DEFAULT"))
    }

    @Test
    fun printoutKeepsARenderableSetEnumValueUnflagged() {
        // Same rule for a property whose data type renders a presentation string: the printout still
        // emits the declared literal identifier (the name the property writer accepts), not the
        // presentation, and carries no default flag.
        val property = TestPresentationEnumProperty()
        val node = jetbrains.mps.smodel.SNode(TestConcept(listOf(property)))
        node.setId(SNodeId.Regular(25L))
        TEST_ACCESS_UTIL.setRawProperty(node, property, TestPresentationLiteral("GREEN_PEAR", "Green Pear"))

        val json = ops.nodeHierarchyToJsonForTest(node)

        assertTrue("the declared literal identifier must be printed: $json", json.contains("\"value\":\"GREEN_PEAR\""))
        assertFalse("an explicitly set value must not be flagged as a default: $json", json.contains("\"isDefault\""))
    }

    @Test
    fun printoutStripsEncodedIdFromNonDefaultEnum() {
        // D37: SEnumerationAdapter.toString of a non-default member is "<encodedId>/<name>".
        // Default members already print as the declared identifier (D5); non-default ones must too.
        val property = TestEncodedEnumProperty()
        val node = jetbrains.mps.smodel.SNode(TestConcept(listOf(property)))
        node.setId(SNodeId.Regular(26L))
        TEST_ACCESS_UTIL.setRawProperty(node, property, TestEncodedEnumLiteral("ML"))

        val json = ops.nodeHierarchyToJsonForTest(node)

        assertTrue("the declared literal must be printed: $json", json.contains("\"value\":\"ML\""))
        assertFalse("the persistence encoding must not leak: $json", json.contains("WtZI0zlAtJ"))
        assertFalse("an explicitly set value must not be flagged as a default: $json", json.contains("\"isDefault\""))
    }

    @Test
    fun problemCountsTalliesCheckerItemsAndSoftProblemsBySeverity() {
        // The per-root tallies of a model-scope check (details.rootsChecked / perRoot) must count
        // exactly what the report for that root would print: checker items by severity, plus the
        // synthesized "empty enumeration property" error.
        val property = TestEnumProperty()
        val node = jetbrains.mps.smodel.SNode(TestConcept(listOf(property)))
        node.setId(SNodeId.Regular(24L))

        val (errors, warnings) = ops.problemCountsForTest(
            node,
            mapOf(node to listOf(
                stubNodeReportItem(node, MessageStatus.ERROR),
                stubNodeReportItem(node, MessageStatus.WARNING),
                stubNodeReportItem(node, MessageStatus.OK),
            )),
        )

        assertEquals("one checker error + the empty-enum soft error", 2, errors)
        assertEquals(1, warnings)
    }

    @Test
    fun problemSummaryCollapsesIdenticalTextsAcrossNodesAndKeepsFirstNode() {
        val parent = jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also { it.setId(SNodeId.Regular(100L)) }
        val child = jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also { it.setId(SNodeId.Regular(101L)) }
        parent.addChild(MetaAdapterFactory.getContainmentLink(0L, 1L, 1L, 1L, "child"), child)

        val (errors, warnings, row) = ops.problemSummaryForTest(
            parent,
            mapOf(
                parent to listOf(stubNodeReportItem(parent, MessageStatus.WARNING, "Step takes no time")),
                child to listOf(stubNodeReportItem(child, MessageStatus.WARNING, "Step takes no time")),
            ),
        )

        assertEquals(0, errors)
        assertEquals(2, warnings)
        val messages = row.getAsJsonArray("messages")
        assertEquals(1, messages.size())
        val entry = messages[0].asJsonObject
        assertEquals("warning", entry.get("severity").asString)
        assertEquals("Step takes no time", entry.get("message").asString)
        assertEquals(2, entry.get("count").asInt)
        assertEquals(PersistenceFacade.getInstance().asString(parent.reference), entry.get("node").asString)
        assertFalse(row.has("moreMessages"))
    }

    @Test
    fun problemSummaryListsEveryDistinctNodeOfARepeatedMessage() {
        val (root, children) = nodeWithChildren(120L, 3)
        val (_, _, row) = ops.problemSummaryForTest(
            root,
            children.associateWith { listOf(stubNodeReportItem(it, MessageStatus.ERROR, "Unreachable command")) },
        )

        val entry = row.getAsJsonArray("messages").single().asJsonObject
        assertEquals(3, entry.get("count").asInt)
        val refs = children.map { PersistenceFacade.getInstance().asString(it.reference) }
        assertEquals(refs, entry.getAsJsonArray("nodes").map { it.asJsonObject.get("reference").asString })
        assertEquals(refs[0], entry.get("node").asString)
        assertFalse(entry.has("moreNodes"))
        entry.getAsJsonArray("nodes").forEach { assertEquals("TestConcept", it.asJsonObject.get("concept").asString) }
        assertEquals("TestConcept", entry.get("nodeConcept").asString)
    }

    @Test
    fun problemSummaryDeduplicatesNodesReportingTheSameMessageTwice() {
        // The round-44 S16 shape: count 3 on two nodes.
        val (root, children) = nodeWithChildren(124L, 2)
        val (a, b) = children
        val (_, _, row) = ops.problemSummaryForTest(
            root,
            mapOf(
                a to listOf(
                    stubNodeReportItem(a, MessageStatus.ERROR, "Unreachable command"),
                    stubNodeReportItem(a, MessageStatus.ERROR, "Unreachable command"),
                ),
                b to listOf(stubNodeReportItem(b, MessageStatus.ERROR, "Unreachable command")),
            ),
        )

        val entry = row.getAsJsonArray("messages").single().asJsonObject
        assertEquals(3, entry.get("count").asInt)
        assertEquals(
            listOf(a, b).map { PersistenceFacade.getInstance().asString(it.reference) },
            entry.getAsJsonArray("nodes").map { it.asJsonObject.get("reference").asString },
        )
    }

    @Test
    fun problemSummaryOmitsNodesForASingleDistinctNode() {
        val (root, children) = nodeWithChildren(127L, 1)
        val child = children.single()
        val (_, _, row) = ops.problemSummaryForTest(
            root,
            mapOf(
                root to listOf(stubNodeReportItem(root, MessageStatus.ERROR, "once")),
                child to listOf(
                    stubNodeReportItem(child, MessageStatus.WARNING, "twice on one node"),
                    stubNodeReportItem(child, MessageStatus.WARNING, "twice on one node"),
                ),
            ),
        )

        val messages = row.getAsJsonArray("messages").map { it.asJsonObject }
        assertEquals(listOf(1, 2), messages.map { it.get("count").asInt })
        for (entry in messages) {
            assertTrue(entry.has("node"))
            assertFalse("one distinct node needs no nodes list: $entry", entry.has("nodes"))
            assertFalse(entry.has("moreNodes"))
        }
    }

    @Test
    fun problemSummaryCapsNodesAndReportsMoreNodes() {
        val (root, children) = nodeWithChildren(140L, 7)
        val problems = children.associateWith { listOf(stubNodeReportItem(it, MessageStatus.WARNING, "Step takes no time")) }
        val refs = children.map { PersistenceFacade.getInstance().asString(it.reference) }

        val capped = ops.problemSummaryForTest(root, problems).third.getAsJsonArray("messages").single().asJsonObject
        assertEquals(refs.take(5), capped.getAsJsonArray("nodes").map { it.asJsonObject.get("reference").asString })
        assertEquals(2, capped.get("moreNodes").asInt)

        val oneNode = ops.problemSummaryForTest(root, problems, nodesPerMessage = 1).third
            .getAsJsonArray("messages").single().asJsonObject
        assertFalse("nodes would only repeat node: $oneNode", oneNode.has("nodes"))
        assertEquals(refs[0], oneNode.get("node").asString)
        assertEquals("TestConcept", oneNode.get("nodeConcept").asString)
        assertEquals(6, oneNode.get("moreNodes").asInt)
    }

    @Test
    fun problemNodeLabelUsesStoredNameAndCutsItAt80Chars_D126() {
        val namedConceptNameProp = object : jetbrains.mps.smodel.adapter.structure.property.SPropertyAdapterById(
            (jetbrains.mps.smodel.SNodeUtil.property_INamedConcept_name as jetbrains.mps.smodel.adapter.structure.property.SPropertyAdapterById).id,
            "name",
        ) {
            override fun getPropertyDescriptor(): jetbrains.mps.smodel.runtime.PropertyDescriptor? = null
            override fun getType(): SDataType = jetbrains.mps.smodel.adapter.structure.types.SPrimitiveTypes.STRING
        }
        val namedConcept = TestConcept(listOf(namedConceptNameProp), named = true)
        val longNamed = jetbrains.mps.smodel.SNode(namedConcept).also { it.setId(SNodeId.Regular(210L)) }
        longNamed.setProperty(namedConceptNameProp, "x".repeat(100))
        val (conceptName, longName) = ops.problemNodeLabelForTest(longNamed)
        assertEquals("TestConcept", conceptName)
        assertEquals(80, longName!!.length)
        assertTrue("the cut name ends with an ellipsis: $longName", longName.endsWith("…"))

        val shortNamed = jetbrains.mps.smodel.SNode(namedConcept).also { it.setId(SNodeId.Regular(211L)) }
        shortNamed.setProperty(namedConceptNameProp, "Short")
        assertEquals("Short", ops.problemNodeLabelForTest(shortNamed).second)
    }

    @Test
    fun problemNodeLabelFallsBackToPresentationForAnUnnamedNode_D126() {
        val namedConceptNameProp = object : jetbrains.mps.smodel.adapter.structure.property.SPropertyAdapterById(
            (jetbrains.mps.smodel.SNodeUtil.property_INamedConcept_name as jetbrains.mps.smodel.adapter.structure.property.SPropertyAdapterById).id,
            "name",
        ) {
            override fun getPropertyDescriptor(): jetbrains.mps.smodel.runtime.PropertyDescriptor? = null
            override fun getType(): SDataType = jetbrains.mps.smodel.adapter.structure.types.SPrimitiveTypes.STRING
        }
        val namedConcept = TestConcept(listOf(namedConceptNameProp), named = true)
        val unnamed = jetbrains.mps.smodel.SNode(namedConcept).also { it.setId(SNodeId.Regular(212L)) }
        assertNull("precondition: no stored name", unnamed.name)
        val (conceptName, name) = ops.problemNodeLabelForTest(unnamed)
        assertEquals("TestConcept", conceptName)
        assertNotNull("an unnamed node is labelled by its presentation", name)
        assertEquals(unnamed.presentation, name)
    }

    @Test
    fun infoMessagesCarryNodeConcept_D126() {
        val (root, children) = nodeWithChildren(213L, 1)
        val child = children.single()
        val details = ops.infoDetailsForTest(
            root to mapOf(child to listOf(stubNodeReportItem(child, MessageStatus.OK, "Info: advice"))),
        )
        val entry = (details.getValue("infoMessages") as JsonArray).first().asJsonObject
        assertEquals("TestConcept", entry.get("nodeConcept").asString)
        assertFalse("infoMessages write no nodes: $entry", entry.has("nodes"))
    }

    @Test
    fun problemSummaryKeepsSameTextWithDifferentSeveritiesSeparateAndOrdersErrorsFirst() {
        val node = jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also { it.setId(SNodeId.Regular(102L)) }
        val (errors, warnings, row) = ops.problemSummaryForTest(
            node,
            mapOf(
                node to listOf(
                    stubNodeReportItem(node, MessageStatus.WARNING, "same text"),
                    stubNodeReportItem(node, MessageStatus.WARNING, "same text"),
                    stubNodeReportItem(node, MessageStatus.ERROR, "same text"),
                ),
            ),
        )

        assertEquals(1, errors)
        assertEquals(2, warnings)
        val messages = row.getAsJsonArray("messages").map { it.asJsonObject }
        assertEquals(2, messages.size)
        assertEquals("error", messages[0].get("severity").asString)
        assertEquals(1, messages[0].get("count").asInt)
        assertEquals("warning", messages[1].get("severity").asString)
        assertEquals(2, messages[1].get("count").asInt)
    }

    @Test
    fun problemSummaryIgnoresInfoAndOkItems() {
        val node = jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also { it.setId(SNodeId.Regular(103L)) }
        val (errors, warnings, row) = ops.problemSummaryForTest(
            node,
            mapOf(node to listOf(stubNodeReportItem(node, MessageStatus.OK, "info item"))),
        )

        assertEquals(0, errors)
        assertEquals(0, warnings)
        assertFalse("clean row must omit messages: $row", row.has("messages"))
    }

    @Test
    fun problemSummaryFormatsSoftEmptyEnumErrorWithPropertyName() {
        val property = TestEnumProperty()
        val node = jetbrains.mps.smodel.SNode(TestConcept(listOf(property))).also { it.setId(SNodeId.Regular(104L)) }
        val (errors, warnings, row) = ops.problemSummaryForTest(node, emptyMap())

        assertEquals(1, errors)
        assertEquals(0, warnings)
        val entry = row.getAsJsonArray("messages").single().asJsonObject
        assertEquals("error", entry.get("severity").asString)
        assertEquals("Empty enumeration property: 'enumProp'", entry.get("message").asString)
        assertTrue(entry.get("message").asString.contains("Empty enumeration property"))
        assertEquals(1, entry.get("count").asInt)
        assertEquals(PersistenceFacade.getInstance().asString(node.reference), entry.get("node").asString)
    }

    @Test
    fun problemSummaryCapsAtFiveMessagesAndReportsMoreMessagesInDeterministicOrder() {
        val node = jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also { it.setId(SNodeId.Regular(105L)) }
        val items = listOf(
            stubNodeReportItem(node, MessageStatus.WARNING, "w-once-first"),
            stubNodeReportItem(node, MessageStatus.WARNING, "w-twice"),
            stubNodeReportItem(node, MessageStatus.WARNING, "w-twice"),
            stubNodeReportItem(node, MessageStatus.ERROR, "e-once-first"),
            stubNodeReportItem(node, MessageStatus.ERROR, "e-thrice"),
            stubNodeReportItem(node, MessageStatus.ERROR, "e-thrice"),
            stubNodeReportItem(node, MessageStatus.ERROR, "e-thrice"),
            stubNodeReportItem(node, MessageStatus.ERROR, "e-once-second"),
            stubNodeReportItem(node, MessageStatus.WARNING, "w-once-second"),
            stubNodeReportItem(node, MessageStatus.WARNING, "w-once-third"),
        )
        val (errors, warnings, row) = ops.problemSummaryForTest(node, mapOf(node to items))

        assertEquals(5, errors)
        assertEquals(5, warnings)
        val messages = row.getAsJsonArray("messages").map { it.asJsonObject }
        assertEquals(5, messages.size)
        assertEquals(
            listOf("e-thrice", "e-once-first", "e-once-second", "w-twice", "w-once-first"),
            messages.map { it.get("message").asString },
        )
        assertEquals(2, row.get("moreMessages").asInt)
    }

    @Test
    fun problemSummaryTruncatesLongMessagesAtCodePointBoundaryWithoutSplittingSurrogatePairs() {
        val node = jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also { it.setId(SNodeId.Regular(106L)) }
        val plain400 = "a".repeat(400)
        // Surrogate pair U+1F600 (\uD83D\uDE00) spanning indices 298..299 (right at the 299-char cut before '…').
        val surrogateAtCut = "b".repeat(298) + "\uD83D\uDE00" + "c".repeat(100)
        val (_, _, row) = ops.problemSummaryForTest(
            node,
            mapOf(
                node to listOf(
                    stubNodeReportItem(node, MessageStatus.ERROR, plain400),
                    stubNodeReportItem(node, MessageStatus.WARNING, surrogateAtCut),
                ),
            ),
        )

        val messages = row.getAsJsonArray("messages").map { it.asJsonObject.get("message").asString }
        assertEquals(300, messages[0].length)
        assertEquals("a".repeat(299) + "…", messages[0])
        assertEquals("b".repeat(298) + "…", messages[1])
        assertFalse("surrogate pair must not leave an unpaired surrogate", messages[1].any { it.isSurrogate() })
    }

    @Test
    fun problemSummaryGroupsOnFullTextBeforeTruncating() {
        val node = jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also { it.setId(SNodeId.Regular(107L)) }
        val prefix = "p".repeat(350)
        val first = prefix + "A".repeat(50)
        val second = prefix + "B".repeat(50)
        val (errors, _, row) = ops.problemSummaryForTest(
            node,
            mapOf(
                node to listOf(
                    stubNodeReportItem(node, MessageStatus.ERROR, first),
                    stubNodeReportItem(node, MessageStatus.ERROR, second),
                ),
            ),
        )

        assertEquals(2, errors)
        val messages = row.getAsJsonArray("messages").map { it.asJsonObject }
        assertEquals("distinct suffixes past 300 chars must stay two entries", 2, messages.size)
        assertEquals(1, messages[0].get("count").asInt)
        assertEquals(1, messages[1].get("count").asInt)
    }

    @Test
    fun problemSummarySuppressesInvalidPropertySoftErrorOnlyForSamePropertyProblem() {
        // F5: a node-level message mentioning "invalid" must NOT hide an invalid-property soft error
        // that nodeWithProblemsJsonObject still prints under that property.
        val prop = TestInvalidProperty("minutes")
        val node = jetbrains.mps.smodel.SNode(TestConcept(listOf(prop))).also { it.setId(SNodeId.Regular(108L)) }
        TEST_ACCESS_UTIL.setRawProperty(node, prop, "not-a-number")

        val nodeLevelProblems = mapOf<SNode, List<NodeReportItem>>(
            node to listOf(stubNodeReportItem(node, MessageStatus.WARNING, "Node name is invalid")),
        )
        val (errors, warnings, row) = ops.problemSummaryForTest(node, nodeLevelProblems)
        val reportJson = ops.nodeWithProblemsToJsonForTest(node, nodeLevelProblems)

        assertTrue("the full report prints the soft property error: $reportJson", reportJson.contains("Property value is invalid"))
        assertEquals("soft property error must be counted despite unrelated 'invalid' message", 1, errors)
        assertEquals(1, warnings)
        assertEquals(1 to 1, ops.problemCountsForTest(node, nodeLevelProblems))
        val messages = row.getAsJsonArray("messages").map { it.asJsonObject }
        assertEquals(2, messages.size)
        assertEquals("Property value is invalid: 'minutes'", messages[0].get("message").asString)

        // When the "invalid" message targets that exact property, both the report and the summary suppress the soft error.
        val propLevelProblems = mapOf<SNode, List<NodeReportItem>>(
            node to listOf(stubNodeReportItem(node, MessageStatus.ERROR, "minutes value is invalid", target = PropertyMessageTarget(prop))),
        )
        val (propErrors, _, propRow) = ops.problemSummaryForTest(node, propLevelProblems)
        val propReportJson = ops.nodeWithProblemsToJsonForTest(node, propLevelProblems)
        assertFalse("report suppresses the duplicate soft error: $propReportJson", propReportJson.contains("Property value is invalid"))
        assertEquals(1, propErrors)
        assertEquals(1, propRow.getAsJsonArray("messages").size())
    }

    @Test
    fun problemSummaryUncappedCountsMatchProblemCounts() {
        val prop = TestEnumProperty()
        val parent = jetbrains.mps.smodel.SNode(TestConcept(listOf(prop))).also { it.setId(SNodeId.Regular(109L)) }
        val child = jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also { it.setId(SNodeId.Regular(110L)) }
        parent.addChild(MetaAdapterFactory.getContainmentLink(0L, 1L, 1L, 1L, "child"), child)
        val problems = mapOf<SNode, List<NodeReportItem>>(
            parent to listOf(
                stubNodeReportItem(parent, MessageStatus.ERROR, "e1"),
                stubNodeReportItem(parent, MessageStatus.WARNING, "w1"),
            ),
            child to listOf(
                stubNodeReportItem(child, MessageStatus.ERROR, "e1"),
                stubNodeReportItem(child, MessageStatus.WARNING, "w2"),
                stubNodeReportItem(child, MessageStatus.OK, "ignored"),
            ),
        )

        val (countErrors, countWarnings) = ops.problemCountsForTest(parent, problems)
        val (summaryErrors, summaryWarnings, row) = ops.problemSummaryForTest(parent, problems)
        val messages = row.getAsJsonArray("messages").map { it.asJsonObject }

        assertEquals(countErrors, summaryErrors)
        assertEquals(countWarnings, summaryWarnings)
        assertEquals(countErrors, messages.filter { it.get("severity").asString == "error" }.sumOf { it.get("count").asInt })
        assertEquals(countWarnings, messages.filter { it.get("severity").asString == "warning" }.sumOf { it.get("count").asInt })
    }

    @Test
    fun problemSummarySetsHasQuickFixesOnlyWhenAnyItemInGroupCarriesAFix() {
        val node = jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also { it.setId(SNodeId.Regular(111L)) }
        val fix = object : EditorQuickFix {
            override fun isExecutedImmediately(): Boolean = false
            override fun isAlive(repository: org.jetbrains.mps.openapi.module.SRepository): Boolean = true
            override fun execute(repository: org.jetbrains.mps.openapi.module.SRepository) {}
            override fun getDescription(repository: org.jetbrains.mps.openapi.module.SRepository): String = "fix"
            override fun getIdFlavours(): Set<FlavouredItem.ReportItemFlavour<*, *>> = emptySet()
        }
        val (_, _, row) = ops.problemSummaryForTest(
            node,
            mapOf(
                node to listOf(
                    stubNodeReportItem(node, MessageStatus.ERROR, "with fix"),
                    stubNodeReportItem(node, MessageStatus.ERROR, "with fix", quickFixes = listOf(fix)),
                    stubNodeReportItem(node, MessageStatus.WARNING, "without fix"),
                ),
            ),
        )

        val messages = row.getAsJsonArray("messages").map { it.asJsonObject }
        val withFix = messages.single { it.get("message").asString == "with fix" }
        val withoutFix = messages.single { it.get("message").asString == "without fix" }
        assertTrue(withFix.get("hasQuickFixes").asBoolean)
        assertFalse("hasQuickFixes must be omitted when no item has a fix: $withoutFix", withoutFix.has("hasQuickFixes"))
    }

    // D118: `info` items never make a node unclean; they are summarized in details.infoMessages.

    @Test
    fun infoOnlyNodeHasNoLocalProblems() {
        val node = jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also { it.setId(SNodeId.Regular(170L)) }
        assertFalse(ops.hasLocalProblemsForTest(node, mapOf(node to listOf(stubNodeReportItem(node, MessageStatus.OK)))))
        assertTrue(
            ops.hasLocalProblemsForTest(
                node,
                mapOf(node to listOf(stubNodeReportItem(node, MessageStatus.OK), stubNodeReportItem(node, MessageStatus.WARNING))),
            )
        )
    }

    @Test
    fun infoOnlyChildKeepsItsParentClean() {
        val (parent, children) = nodeWithChildren(171L, 1)
        assertFalse(ops.hasAnyProblemsForTest(parent, mapOf(children[0] to listOf(stubNodeReportItem(children[0], MessageStatus.OK)))))
    }

    @Test
    fun problemListOmitsInfoOnlyNodesButKeepsInfoOnListedNodes() {
        val (root, children) = nodeWithChildren(174L, 2)
        val (infoOnly, withError) = children
        val list = ops.nodeWithProblemsListForTest(
            root,
            mapOf(
                infoOnly to listOf(stubNodeReportItem(infoOnly, MessageStatus.OK, "hint on the clean node")),
                withError to listOf(
                    stubNodeReportItem(withError, MessageStatus.ERROR, "broken"),
                    stubNodeReportItem(withError, MessageStatus.OK, "hint on the broken node"),
                ),
            ),
        ).map { it.asJsonObject }

        assertEquals(listOf(PersistenceFacade.getInstance().asString(withError.reference)), list.map { it.get("reference").asString })
        val severities = list.single().getAsJsonArray("problems").map { it.asJsonObject.get("severity").asString }
        assertEquals(listOf("error", "info"), severities)
    }

    @Test
    fun infoSummaryGroupsInfoTextsAndIgnoresErrorsAndWarnings() {
        val (root, children) = nodeWithChildren(178L, 3)
        val ref = { n: SNode -> PersistenceFacade.getInstance().asString(n.reference) }
        val problems = mapOf(
            root to listOf(stubNodeReportItem(root, MessageStatus.ERROR, "use string"), stubNodeReportItem(root, MessageStatus.WARNING, "other")),
            children[0] to listOf(stubNodeReportItem(children[0], MessageStatus.OK, "use string", quickFixes = listOf(FIX_A))),
            children[1] to listOf(stubNodeReportItem(children[1], MessageStatus.OK, "use string")),
            children[2] to listOf(
                stubNodeReportItem(children[2], MessageStatus.OK, "use string"),
                stubNodeReportItem(children[2], MessageStatus.OK, "superfluous cast"),
            ),
        )
        val infos = ops.infoDetailsForTest(root to problems).getValue("infoMessages") as JsonArray

        assertEquals(listOf("use string", "superfluous cast"), infos.map { it.asJsonObject.get("message").asString })
        val useString = infos[0].asJsonObject
        assertEquals("info", useString.get("severity").asString)
        assertEquals(3, useString.get("count").asInt)
        assertEquals(ref(children[0]), useString.get("node").asString)
        assertEquals(2, useString.get("moreNodes").asInt)
        assertFalse("infoMessages render node + moreNodes only: $useString", useString.has("nodes"))
        assertFalse("quickFixIds supersede hasQuickFixes: $useString", useString.has("hasQuickFixes"))
        assertEquals(listOf(ops.quickFixIdForTest(FIX_A)), useString.getAsJsonArray("quickFixIds").map { it.asString })
        assertFalse("an entry without fixes has no quickFixIds: ${infos[1]}", infos[1].asJsonObject.has("quickFixIds"))

        val (errors, warnings, row) = ops.problemSummaryForTest(root, problems)
        assertEquals("the info items with the error's text must not leak into the tally", 1 to 1, errors to warnings)
        assertEquals(
            listOf("error" to "use string", "warning" to "other"),
            row.getAsJsonArray("messages").map { it.asJsonObject.get("severity").asString to it.asJsonObject.get("message").asString },
        )
        assertEquals(1, row.getAsJsonArray("messages")[0].asJsonObject.get("count").asInt)
    }

    @Test
    fun infoSummaryOfAChildExcludesItsSiblings() {
        val (_, children) = nodeWithChildren(183L, 2)
        val details = ops.infoDetailsForTest(
            children[0] to mapOf(
                children[0] to listOf(stubNodeReportItem(children[0], MessageStatus.OK, "mine")),
                children[1] to listOf(stubNodeReportItem(children[1], MessageStatus.OK, "sibling's")),
            ),
        )
        assertEquals(listOf("mine"), (details.getValue("infoMessages") as JsonArray).map { it.asJsonObject.get("message").asString })
    }

    @Test
    fun infoMessagesCapAtFiveTextsAndThreeFixIds() {
        assertEquals("the four stub fixes need distinct ids", 4, listOf(FIX_A, FIX_B, FIX_C, FIX_D).map { ops.quickFixIdForTest(it) }.toSet().size)
        val node = jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also { it.setId(SNodeId.Regular(186L)) }
        val items = listOf(stubNodeReportItem(node, MessageStatus.OK, "hint 0", quickFixes = listOf(FIX_A, FIX_B, FIX_C, FIX_D))) +
            (1..6).map { stubNodeReportItem(node, MessageStatus.OK, "hint $it") }
        val details = ops.infoDetailsForTest(node to mapOf(node to items))

        val infos = details.getValue("infoMessages") as JsonArray
        assertEquals(5, infos.size())
        assertEquals(2, details["moreInfoMessages"])
        assertEquals(
            listOf(FIX_A, FIX_B, FIX_C).map { ops.quickFixIdForTest(it) },
            infos[0].asJsonObject.getAsJsonArray("quickFixIds").map { it.asString },
        )
    }

    @Test
    fun noInfoItemsLeaveDetailsUntouched() {
        val node = jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also { it.setId(SNodeId.Regular(187L)) }
        assertTrue(ops.infoDetailsForTest(node to mapOf(node to listOf(stubNodeReportItem(node, MessageStatus.ERROR)))).isEmpty())
    }

    @Test
    fun infoQuickFixIdsComeFromTheFirstNodeOnlyAcrossNodesAndMerges() {
        val (root, children) = nodeWithChildren(188L, 2)
        val (otherRoot, otherChildren) = nodeWithChildren(191L, 1)
        val firstRootProblems = mapOf(
            children[0] to listOf(stubNodeReportItem(children[0], MessageStatus.OK, "shared", quickFixes = listOf(FIX_A))),
            children[1] to listOf(stubNodeReportItem(children[1], MessageStatus.OK, "shared", quickFixes = listOf(FIX_B))),
        )
        val secondRootProblems = mapOf(
            otherChildren[0] to listOf(
                stubNodeReportItem(otherChildren[0], MessageStatus.OK, "shared", quickFixes = listOf(FIX_C)),
                stubNodeReportItem(otherChildren[0], MessageStatus.OK, "second root only", quickFixes = listOf(FIX_D)),
            ),
        )
        val ids = { details: Map<String, Any?>, text: String ->
            (details.getValue("infoMessages") as JsonArray).map { it.asJsonObject }
                .single { it.get("message").asString == text }.getAsJsonArray("quickFixIds").map { it.asString }
        }

        val merged = ops.infoDetailsForTest(root to firstRootProblems, otherRoot to secondRootProblems)
        assertEquals("an existing key keeps its first node's ids", listOf(ops.quickFixIdForTest(FIX_A)), ids(merged, "shared"))
        assertEquals("a new key copies the source's ids", listOf(ops.quickFixIdForTest(FIX_D)), ids(merged, "second root only"))
        assertEquals(3, (merged.getValue("infoMessages") as JsonArray).map { it.asJsonObject }.single { it.get("message").asString == "shared" }.get("count").asInt)
    }

    @Test
    fun infoQuickFixIdsUniteEveryItemOfTheFirstNode() {
        val (root, children) = nodeWithChildren(193L, 2)
        val details = ops.infoDetailsForTest(
            root to mapOf(
                children[0] to listOf(
                    stubNodeReportItem(children[0], MessageStatus.OK, "twice", quickFixes = listOf(FIX_A)),
                    stubNodeReportItem(children[0], MessageStatus.OK, "twice", quickFixes = listOf(FIX_B)),
                ),
                children[1] to listOf(stubNodeReportItem(children[1], MessageStatus.OK, "twice", quickFixes = listOf(FIX_C))),
            ),
        )
        val entry = (details.getValue("infoMessages") as JsonArray).single().asJsonObject
        assertEquals(3, entry.get("count").asInt)
        assertEquals(listOf(FIX_A, FIX_B).map { ops.quickFixIdForTest(it) }, entry.getAsJsonArray("quickFixIds").map { it.asString })
    }

    @Test
    fun quickFixIdOfANonAdapterFixIsItsClassName() {
        assertEquals(FIX_A.javaClass.name, ops.quickFixIdForTest(FIX_A))
    }

    @Test
    fun mergeTalliesKeepsRootSampleNodeWhenModelLevelEntryHasNone() {
        val root = jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also { it.setId(SNodeId.Regular(114L)) }
        val fix = object : EditorQuickFix {
            override fun isExecutedImmediately(): Boolean = false
            override fun isAlive(repository: org.jetbrains.mps.openapi.module.SRepository): Boolean = true
            override fun execute(repository: org.jetbrains.mps.openapi.module.SRepository) {}
            override fun getDescription(repository: org.jetbrains.mps.openapi.module.SRepository): String = "fix"
            override fun getIdFlavours(): Set<FlavouredItem.ReportItemFlavour<*, *>> = emptySet()
        }
        val row = ops.moduleRowMessagesForTest(
            listOf(
                StubModelProblemItem(MessageStatus.ERROR, "model only"),
                StubModelProblemItem(MessageStatus.ERROR, "shared"),
            ),
            root,
            mapOf(
                root to listOf(
                    stubNodeReportItem(root, MessageStatus.ERROR, "root only"),
                    stubNodeReportItem(root, MessageStatus.ERROR, "shared", quickFixes = listOf(fix)),
                ),
            ),
        )

        val messages = row.getAsJsonArray("messages").map { it.asJsonObject }
        assertEquals(listOf("shared", "model only", "root only"), messages.map { it.get("message").asString })
        val shared = messages[0]
        assertEquals(2, shared.get("count").asInt)
        assertEquals(PersistenceFacade.getInstance().asString(root.reference), shared.get("node").asString)
        assertTrue(shared.get("hasQuickFixes").asBoolean)
        assertFalse("a model-level-only entry has no node: ${messages[1]}", messages[1].has("node"))
    }

    @Test
    fun mergeTalliesUnitesNodeSetsInOrderWithoutSharingThem() {
        val (root, children) = nodeWithChildren(150L, 2)
        val (first, second) = children
        val modelNode = jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also { it.setId(SNodeId.Regular(160L)) }
        val extra = jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also { it.setId(SNodeId.Regular(161L)) }
        val (merged, source) = ops.mergedAndSourceRowsForTest(
            listOf(StubNodeModelProblemItem(modelNode, MessageStatus.ERROR, "shared"), StubNodeModelProblemItem(first, MessageStatus.ERROR, "root text")),
            root,
            mapOf(
                first to listOf(stubNodeReportItem(first, MessageStatus.ERROR, "shared"), stubNodeReportItem(first, MessageStatus.ERROR, "root text")),
                second to listOf(stubNodeReportItem(second, MessageStatus.ERROR, "root only")),
            ),
            extra.reference,
        )

        val byText = merged.getAsJsonArray("messages").associate { it.asJsonObject.get("message").asString to it.asJsonObject }
        val ref = { n: SNode -> PersistenceFacade.getInstance().asString(n.reference) }
        assertEquals("model node first, then the root's", listOf(ref(modelNode), ref(first)),
            byText.getValue("shared").getAsJsonArray("nodes").map { it.asJsonObject.get("reference").asString })
        val sharedNodes = byText.getValue("shared").getAsJsonArray("nodes").map { it.asJsonObject }
        assertEquals("the model node has no repository, so no label: ${sharedNodes[0]}", setOf("reference"), sharedNodes[0].keySet())
        assertEquals("TestConcept", sharedNodes[1].get("concept").asString)
        assertEquals(ref(modelNode), byText.getValue("shared").get("node").asString)
        assertFalse("its node is the unlabeled model node: ${byText.getValue("shared")}", byText.getValue("shared").has("nodeConcept"))
        assertFalse("a node on both sides counts once: ${byText["root text"]}", byText.getValue("root text").has("nodes"))
        assertEquals(2, byText.getValue("root text").get("count").asInt)
        assertEquals("the merge fills the label from the root side", "TestConcept", byText.getValue("root text").get("nodeConcept").asString)

        val rootOnly = source.getAsJsonArray("messages").map { it.asJsonObject }.single { it.get("message").asString == "root only" }
        assertFalse("the merge must copy the root tally's node set: $rootOnly", rootOnly.has("nodes"))
    }

    @Test
    fun choosePerRootFormSelectsForm1Form2OrTempFileFallbackByExactLength() {
        // G4: synthetic rows, one of them with 3 distinct texts, tested at and 1 below each form's length.
        val cleanNode: SNode = jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also { it.setId(SNodeId.Regular(112L)) }
        val problemNode: SNode = jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also { it.setId(SNodeId.Regular(113L)) }
        val cleanBase = JsonObject().apply {
            addProperty("root", "r:test/112")
            addProperty("name", "Clean")
            addProperty("concept", "TestConcept")
            addProperty("errors", 0)
            addProperty("warnings", 0)
        }
        val problemBase = JsonObject().apply {
            addProperty("root", "r:test/113")
            addProperty("name", "Broken")
            addProperty("concept", "TestConcept")
            addProperty("errors", 3)
            addProperty("warnings", 0)
        }
        val problemMap = mapOf<SNode, List<NodeReportItem>>(
            problemNode to listOf(
                stubNodeReportItem(problemNode, MessageStatus.ERROR, "first distinct error message"),
                stubNodeReportItem(problemNode, MessageStatus.ERROR, "second distinct error message"),
                stubNodeReportItem(problemNode, MessageStatus.ERROR, "third distinct error message"),
            ),
        )
        val rows = listOf(
            cleanBase to (cleanNode to emptyMap<SNode, List<NodeReportItem>>()),
            problemBase to (problemNode to problemMap),
        )

        val (form1Json, form1PerRow, form1NodesPerMessage) = ops.choosePerRootFormForTest(rows, Int.MAX_VALUE)
        assertEquals(5, form1PerRow)
        assertEquals(5, form1NodesPerMessage)

        val atForm1 = ops.choosePerRootFormForTest(rows, form1Json.length)
        assertEquals(form1Json, atForm1.first)
        assertEquals(5, atForm1.second)

        val belowForm1 = ops.choosePerRootFormForTest(rows, form1Json.length - 1)
        val form2Json = belowForm1.first
        assertEquals("without a multi-node message the one-node form is skipped", 1, belowForm1.second)
        assertEquals(1, belowForm1.third)
        assertTrue("form 2 must be shorter than form 1", form2Json.length < form1Json.length)
        val form2Broken = JsonParser.parseString(form2Json).asJsonArray[1].asJsonObject
        assertEquals(1, form2Broken.getAsJsonArray("messages").size())
        assertEquals(2, form2Broken.get("moreMessages").asInt)

        val atForm2 = ops.choosePerRootFormForTest(rows, form2Json.length)
        assertEquals(form2Json, atForm2.first)
        assertEquals(1, atForm2.second)

        val belowForm2 = ops.choosePerRootFormForTest(rows, form2Json.length - 1)
        assertEquals("below form 2's length, form 1 is handed to finalizeResult for the temp file", form1Json, belowForm2.first)
        assertEquals(5, belowForm2.second)
        assertEquals(5, belowForm2.third)

        val allClean = ops.choosePerRootFormForTest(listOf(cleanBase to (cleanNode to emptyMap())), Int.MAX_VALUE)
        assertNull("all-clean rows must omit messagesPerRow", allClean.second)
        assertNull("all-clean rows must omit nodesPerMessage", allClean.third)
    }

    @Test
    fun choosePerRootFormCutsNodesBeforeMessages() {
        // D119: a row with a text on three nodes and a second text; the one-node form sits between form 1 and form 2.
        val (root, children) = nodeWithChildren(130L, 3)
        val base = JsonObject().apply {
            addProperty("root", "r:test/130")
            addProperty("name", "Broken")
            addProperty("concept", "TestConcept")
            addProperty("errors", 4)
            addProperty("warnings", 0)
        }
        val problems = children.associateWith { listOf(stubNodeReportItem(it, MessageStatus.ERROR, "Unreachable command")) } +
            (root to listOf(stubNodeReportItem(root, MessageStatus.ERROR, "second distinct error message")))
        val rows = listOf(base to (root to problems))

        val (form1Json, _, form1NodesPerMessage) = ops.choosePerRootFormForTest(rows, Int.MAX_VALUE)
        assertEquals(5, form1NodesPerMessage)
        val form1Repeated = JsonParser.parseString(form1Json).asJsonArray[0].asJsonObject.getAsJsonArray("messages")[0].asJsonObject
        assertEquals(3, form1Repeated.getAsJsonArray("nodes").size())

        val belowForm1 = ops.choosePerRootFormForTest(rows, form1Json.length - 1)
        assertEquals(5, belowForm1.second)
        assertEquals(1, belowForm1.third)
        val oneNodeRow = JsonParser.parseString(belowForm1.first).asJsonArray[0].asJsonObject
        assertEquals("the one-node form keeps every message", 2, oneNodeRow.getAsJsonArray("messages").size())
        val oneNodeRepeated = oneNodeRow.getAsJsonArray("messages")[0].asJsonObject
        assertFalse("nodes would only repeat node: $oneNodeRepeated", oneNodeRepeated.has("nodes"))
        assertEquals(2, oneNodeRepeated.get("moreNodes").asInt)
        assertEquals(form1Repeated.get("node"), oneNodeRepeated.get("node"))

        val belowOneNode = ops.choosePerRootFormForTest(rows, belowForm1.first.length - 1)
        assertEquals(1, belowOneNode.second)
        assertEquals(1, belowOneNode.third)
        val form2Row = JsonParser.parseString(belowOneNode.first).asJsonArray[0].asJsonObject
        assertEquals(1, form2Row.getAsJsonArray("messages").size())
        assertEquals(1, form2Row.get("moreMessages").asInt)
        assertEquals(2, form2Row.getAsJsonArray("messages")[0].asJsonObject.get("moreNodes").asInt)

        val spill = ops.choosePerRootFormForTest(rows, belowOneNode.first.length - 1)
        assertEquals(form1Json, spill.first)
        assertEquals(5, spill.second)
        assertEquals(5, spill.third)
    }

    @Test
    fun fileInputOutsideTheSystemTempDirectoryNamesTheAcceptedDirectory() {
        // D11: the old message hinted at `File.createTempFile`, a Java hint given to a shell agent.
        val tempDir = File(System.getProperty("java.io.tmpdir")).canonicalFile
        val outside = File(System.getProperty("user.dir")).canonicalFile.listFiles()?.firstOrNull { it.isFile }
        Assume.assumeTrue(
            "needs an existing regular file outside the system temp directory",
            outside != null && !outside.canonicalPath.startsWith(tempDir.path + File.separator),
        )

        try {
            ops.readJsonOrFileForTest(outside!!.absolutePath)
            fail("Expected a path outside the system temp directory to be rejected")
        } catch (e: AbstractOps.McpInvalidRequestException) {
            val message = e.message.orEmpty()
            assertTrue("message must name the accepted directory: $message", message.contains(tempDir.path))
            assertTrue("message must name the shell variables: $message", message.contains("\$TMPDIR") && message.contains("%TEMP%"))
            assertFalse("the Java-API hint must be gone: $message", message.contains("File.createTempFile"))
            // D94: agents following a generated DSL skill pass project files; the inline route needs no copy.
            assertTrue("message must offer the inline route: $message", message.contains("send the JSON inline (up to 4096 characters)"))
        }
    }

    @Test
    fun fileInputExpandsLeadingTmpdirEnvVar() {
        val json = """{"concept":"test.lang.structure.TestConcept"}"""
        val javaTmp = File(System.getProperty("java.io.tmpdir")).canonicalFile
        val envTmp = File(System.getenv("TMPDIR") ?: System.getProperty("java.io.tmpdir")).canonicalFile
        Assume.assumeTrue(
            "\$TMPDIR must resolve to java.io.tmpdir so the auto-delete prefix check applies",
            javaTmp == envTmp,
        )
        val file = File.createTempFile("mps-node-", ".json", javaTmp)
        try {
            file.writeText(json)
            assertEquals(json, ops.readJsonOrFileForTest("\$TMPDIR/${file.name}"))
            assertTrue("expansion must not auto-delete an unregistered tool-prefix file", file.exists())
        } finally {
            file.delete()
        }
    }

    @Test
    fun fileInputExpandsBracedTmpdirEnvVar() {
        val json = """{"concept":"test.lang.structure.TestConcept"}"""
        val tmpdir = File(System.getenv("TMPDIR") ?: System.getProperty("java.io.tmpdir"))
        val file = File.createTempFile("mcp-tools-json-", ".json", tmpdir)
        try {
            file.writeText(json)
            assertEquals(json, ops.readJsonOrFileForTest("\${TMPDIR}/${file.name}"))
        } finally {
            file.delete()
        }
    }

    @Test
    fun fileInputExpandsPercentTempEnvVar() {
        val json = """{"concept":"test.lang.structure.TestConcept"}"""
        val tempDir = File(System.getenv("TEMP") ?: System.getProperty("java.io.tmpdir"))
        val file = File.createTempFile("mcp-tools-json-", ".json", tempDir)
        try {
            file.writeText(json)
            assertEquals(json, ops.readJsonOrFileForTest("%TEMP%/${file.name}"))
            assertEquals(json, ops.readJsonOrFileForTest("%Temp%/${file.name}"))
        } finally {
            file.delete()
        }
    }

    @Test
    fun fileInputDoesNotExpandTmpdirPrefixOfLongerVar() {
        try {
            ops.readJsonOrFileForTest("\$TMPDIRECTORY/blueprint.json")
            fail("Expected a missing non-temp env path to be rejected")
        } catch (e: AbstractOps.McpInvalidRequestException) {
            val message = e.message.orEmpty()
            assertTrue("unexpanded var must stay in the message: $message", message.contains("\$TMPDIRECTORY"))
            assertFalse("a longer name must not resolve as TMPDIR: $message", message.contains("resolved to"))
        }
    }

    @Test
    fun fileInputDoesNotExpandHomeEnvVar() {
        try {
            ops.readJsonOrFileForTest("\$HOME/mcp-tools-should-not-read.json")
            fail("Expected \$HOME not to be expanded into a readable path")
        } catch (e: AbstractOps.McpInvalidRequestException) {
            val message = e.message.orEmpty()
            assertTrue("unexpanded \$HOME must stay in the message: $message", message.contains("\$HOME"))
            assertFalse("\$HOME must not be expanded: $message", message.contains("resolved to"))
        }
    }

    @Test
    fun fileInputRejectsTraversalAfterTempEnvExpansion() {
        val tmpdir = File(System.getenv("TMPDIR") ?: System.getProperty("java.io.tmpdir")).canonicalFile
        val outside = firstRegularFileOutside(tmpdir, File("/tmp"))
        Assume.assumeTrue("needs an existing regular file outside the allowed temp directories", outside != null)
        val relative = try {
            tmpdir.toPath().relativize(outside!!.toPath()).toString().replace(File.separatorChar, '/')
        } catch (_: IllegalArgumentException) {
            Assume.assumeTrue("tmpdir and outside file must share a filesystem root", false)
            return
        }
        Assume.assumeTrue("needs a '..' traversal from \$TMPDIR to the outside file", relative.contains(".."))

        try {
            ops.readJsonOrFileForTest("\$TMPDIR/$relative")
            fail("Expected a post-expansion path traversal to be rejected")
        } catch (e: AbstractOps.McpInvalidRequestException) {
            val message = e.message.orEmpty()
            assertTrue(
                "traversal must be rejected by the temp-dir guard: $message",
                message.contains("is not inside the system temp directory"),
            )
        }
    }

    @Test
    fun fileInputRejectsTmpSymlinkPointingOutside() {
        val tmp = File("/tmp")
        Assume.assumeTrue("needs a writable /tmp", tmp.isDirectory && tmp.canWrite())
        val tmpdir = File(System.getProperty("java.io.tmpdir")).canonicalFile
        val outside = firstRegularFileOutside(tmpdir, tmp)
        Assume.assumeTrue("needs an existing regular file outside /tmp and java.io.tmpdir", outside != null)

        val link = File(tmp, "mcp-tools-outside-link-${System.nanoTime()}.json")
        try {
            try {
                Files.createSymbolicLink(link.toPath(), outside!!.toPath())
            } catch (e: Exception) {
                Assume.assumeTrue("needs permission to create a symlink in /tmp: ${e.message}", false)
            }
            try {
                ops.readJsonOrFileForTest(link.absolutePath)
                fail("Expected a /tmp symlink pointing outside to be rejected")
            } catch (e: AbstractOps.McpInvalidRequestException) {
                val message = e.message.orEmpty()
                assertTrue(
                    "symlink escape must be rejected by the temp-dir guard: $message",
                    message.contains("is not inside the system temp directory"),
                )
            }
        } finally {
            link.delete()
        }
    }

    @Test
    fun fileInputAcceptsMacTmpAlias() {
        val tmp = File("/tmp")
        Assume.assumeTrue("needs a writable /tmp", tmp.isDirectory && tmp.canWrite())
        val os = System.getProperty("os.name").orEmpty().lowercase()
        val tmpdir = File(System.getProperty("java.io.tmpdir")).canonicalFile
        val tmpCanonical = tmp.canonicalFile
        val alreadyInside = tmpCanonical.path == tmpdir.path ||
                tmpCanonical.path.startsWith(tmpdir.path + File.separator)
        Assume.assumeTrue(
            "macOS /tmp alias, or /tmp already inside java.io.tmpdir",
            os.contains("mac") || os.contains("darwin") || alreadyInside,
        )
        val json = """{"concept":"test.lang.structure.TestConcept"}"""
        val file = File.createTempFile("mcp-tools-json-", ".json", tmp)
        try {
            file.writeText(json)
            assertEquals(json, ops.readJsonOrFileForTest("/tmp/${file.name}"))
            val privateTmp = File("/private/tmp")
            if (privateTmp.isDirectory) {
                assertEquals(json, ops.readJsonOrFileForTest("/private/tmp/${file.name}"))
            }
        } finally {
            file.delete()
        }
    }

    @Test
    fun featureIdValidationAcceptsResolvingId() {
        val node = stubAttributeNode("PropertyMacro")
        val valid = stubFeature(valid = true)

        val problem = ops.validateFeatureIdForTest(
            node,
            "ceab5195-25ea-4f22-9b92-103b95ca8c0c/1169194658468/1169194664001",
            "propertyId",
            "property",
        ) { valid }

        assertEquals(null, problem)
    }

    @Test
    fun featureIdValidationRejectsBlankId() {
        val node = stubAttributeNode("PropertyMacro")

        val problem = checkNotNull(
            ops.validateFeatureIdForTest(node, "  ", "propertyId", "property") {
                fail("Blank id must not be decoded")
                stubFeature(valid = true)
            }
        )

        assertEquals(MessageStatus.ERROR, problem.severity)
        assertTrue(problem.message.contains("PropertyMacro: propertyId is not set"))
        assertTrue(problem.message.contains("target property"))
    }

    @Test
    fun featureIdValidationRejectsMalformedId() {
        val node = stubAttributeNode("PropertyMacro")

        val problem = checkNotNull(
            ops.validateFeatureIdForTest(node, "name", "propertyId", "property") {
                throw IllegalArgumentException("not an id")
            }
        )

        assertEquals(MessageStatus.ERROR, problem.severity)
        assertTrue(problem.message.contains("propertyId \"name\" is not a valid encoded property id"))
        assertTrue(problem.message.contains("<langUUID>/<conceptId>/<featureId>"))
    }

    @Test
    fun featureIdValidationRejectsNonResolvingId() {
        val node = stubAttributeNode("PropertyMacro")
        val stale = stubFeature(valid = false)

        val problem = checkNotNull(
            ops.validateFeatureIdForTest(
                node,
                "ceab5195-25ea-4f22-9b92-103b95ca8c0c/1169194658468/9999999999999",
                "propertyId",
                "property",
            ) { stale }
        )

        assertEquals(MessageStatus.ERROR, problem.severity)
        assertTrue(problem.message.contains("does not resolve to any known property"))
    }

    @Test
    fun featureIdValidationReportsLinkKindForLinkAttribute() {
        val node = stubAttributeNode("ReferenceMacro")

        val problem = checkNotNull(
            ops.validateFeatureIdForTest(node, "r:not-a-link-id", "linkId", "link") {
                throw IllegalArgumentException("not an id")
            }
        )

        assertTrue(problem.message.contains("ReferenceMacro: linkId \"r:not-a-link-id\" is not a valid encoded link id"))
    }

    @Test
    fun inlineJsonInputIsReturnedUnchanged() {
        val json = """{"concept":"test.lang.structure.TestConcept"}"""

        assertEquals(json, ops.readJsonOrFileForTest(json))
    }

    @Test
    fun ordinaryFileInputIsNotDeletedAfterRead() {
        val file = Files.createTempFile("mcp-tools-json-", ".json").toFile()
        try {
            val json = """{"concept":"test.lang.structure.TestConcept"}"""
            file.writeText(json)

            assertEquals(json, ops.readJsonOrFileForTest(file.absolutePath))
            assertTrue(file.exists())
        } finally {
            file.delete()
        }
    }

    @Test
    fun unregisteredTempFileWithToolPrefixIsNotDeletedAfterRead() {
        val file = File.createTempFile("mps-node-", ".json")
        try {
            val json = """{"concept":"test.lang.structure.TestConcept"}"""
            file.writeText(json)

            assertEquals(json, ops.readJsonOrFileForTest(file.absolutePath))
            assertTrue(file.exists())
        } finally {
            file.delete()
        }
    }

    @Test
    fun toolCreatedTempFileIsDeletedAfterRead() {
        val file = ops.saveToTempFileForTest("""{"concept":"test.lang.structure.TestConcept"}""")

        val json = ops.readJsonOrFileForTest(file.absolutePath)

        assertTrue(json.orEmpty().contains("\"ok\""))
        assertFalse(file.exists())
    }

    @Test
    fun tempFileResultKeepsTheNullMembersOfTheInlineForm() {
        val payload = """{"type":null,"trace":[{"rule":null,"statement":"m/1"}],"coerced":{"target":null}}"""
        val inline = JsonParser.parseString(ops.finalizeResultForTest(payload, maxInlineBytes = payload.length))
        val spilled = JsonParser.parseString(ops.finalizeResultForTest(payload, maxInlineBytes = payload.length - 1)).asJsonObject
        assertTrue("the payload must spill to a temp file: $spilled", spilled.get("data").isJsonPrimitive)

        val saved = JsonParser.parseString(ops.readJsonOrFileForTest(spilled.get("data").asString))

        assertTrue("a null member must keep its key: $saved", saved.asJsonObject.getAsJsonObject("data").has("type"))
        assertEquals(inline, saved)
    }

    @Test
    fun nodeJsonFileProducedByToolResultUnwrapsEnvelopeData() {
        val file = ops.saveToTempFileForTest("""{"concept":"test.lang.structure.TestConcept"}""")

        val json = nodeOps.readNodeJsonOrFileForTest(file.absolutePath)

        assertEquals("""{"concept":"test.lang.structure.TestConcept"}""", json)
        assertFalse(file.exists())
    }

    @Test
    fun nodeJsonFileProducedByToolResultCanUnwrapArrayEnvelopeData() {
        val file = ops.saveToTempFileForTest("""[{"concept":"test.lang.structure.TestConcept"}]""")

        val json = nodeOps.readNodeJsonOrFileForTest(file.absolutePath)

        assertEquals("""[{"concept":"test.lang.structure.TestConcept"}]""", json)
        assertFalse(file.exists())
    }

    @Test
    fun nodeJsonEnvelopeWithPrimitiveDataIsRejected() {
        try {
            nodeOps.readNodeJsonOrFileForTest("""{"ok":true,"data":"/tmp/node.json"}""")
            fail("Expected primitive envelope data to fail")
        } catch (e: AbstractOps.McpInvalidRequestException) {
            assertEquals("MCP response envelope data is not a node JSON blueprint object or array", e.message)
        }
    }

    @Test
    fun nodeJsonEnvelopeWithErrorIsRejected() {
        try {
            nodeOps.readNodeJsonOrFileForTest("""{"ok":false,"error":"print failed"}""")
            fail("Expected error envelope to fail")
        } catch (e: AbstractOps.McpInvalidRequestException) {
            assertEquals("MCP response envelope contains an error instead of node JSON data: print failed", e.message)
        }
    }

    private fun parseFailure(json: String): String {
        try {
            ops.parseJsonElement(json)
        } catch (e: AbstractOps.McpInvalidRequestException) {
            return e.message.orEmpty()
        }
        fail("Expected malformed JSON to fail: $json")
        return ""
    }

    private fun bigBlueprint(nodes: Int = 45): String =
        (0 until nodes).joinToString(",", prefix = """{"concept":"test.C","children":[{"role":"child","nodes":[""", postfix = "]}]}") {
            """{"concept":"test.D","properties":[{"name":"name","value":"node$it"}]}"""
        }

    @Test
    fun parseJsonOnMissingCloserReportsUnbalancedWithGsonLocation() {
        val json = """{"a":1"""
        val message = parseFailure(json)
        assertTrue("Expected the closer diagnosis, got: $message", message.contains("unbalanced: 1 closer(s) missing at the end of input: '}'"))
        assertTrue(message.contains("cannot be inferred from counts"))
        assertTrue("Expected real Gson location: $message", message.contains("at line 1 column ${json.length + 1} path \$.a"))
        assertFalse("Gson's EOF text must be replaced: $message", message.contains("End of input"))
        assertTrue(message.contains("received ${json.length} chars (inline limit 4096)"))
        assertTrue(message.contains("absolute temp-file path"))
        assertTrue(message.contains("mps-node-editing/references/troubleshooting.md"))
    }

    @Test
    fun parseJsonListsMissingClosersInnermostFirst() {
        val message = parseFailure("""{"a":[{"b":1""")
        assertTrue(message, message.contains("3 closer(s) missing at the end of input: '}' then ']' then '}'"))
    }

    @Test
    fun parseJsonOnUnterminatedStringDoesNotClaimUnbalanced() {
        val json = "{\"a\":1,\n \"b\": \"cut off"
        val message = parseFailure(json)
        assertTrue(message, message.contains("unterminated string opened at line 2 column 7"))
        assertTrue(message.contains("unescaped"))
        assertFalse(message, message.contains("unbalanced"))
        assertTrue(message.contains("received ${json.length} chars (inline limit 4096)"))
        assertTrue(message.contains("absolute temp-file path"))
        val caretLine = message.lines().first { it.trim() == "^" }
        assertEquals("caret must sit under the opening quote", 10 + 6, caretLine.indexOf('^'))
    }

    @Test
    fun parseJsonOnMismatchedCloserNamesTheOpener() {
        val message = parseFailure("""{"a":[1,2},"b":3}""")
        assertTrue(message, message.contains("unbalanced: '}' at line 1 column 10 closes the '[' opened at line 1 column 6: a ']' is missing before it"))
        assertTrue(message.contains("absolute temp-file path"))
        val caretLine = message.lines().first { it.trim() == "^" }
        assertEquals("caret must sit under the offending closer", 10 + 9, caretLine.indexOf('^'))
    }

    @Test
    fun parseJsonOnExtraClosersAfterTopLevelValue() {
        val message = parseFailure("""{"a":[1]}]}""")
        assertTrue(message, message.contains("unbalanced: 2 extra closer(s) after the top-level value ended, the first at line 1 column 10"))
        assertFalse("Gson's lenient-mode text must be dropped: $message", message.contains("setStrictness"))
        assertFalse(message.contains("Troubleshooting.md"))
        assertTrue(message.contains("absolute temp-file path"))
    }

    @Test
    fun parseJsonOnTrailingContentAfterTopLevelValue() {
        val json = """{"a":1} x"""
        val message = parseFailure(json)
        assertTrue(message, message.contains("unexpected content after the top-level value at line 1 column 9"))
        assertFalse(message.contains("unbalanced"))
        assertFalse(message.contains("received ${json.length} chars"))
        assertFalse(message.contains("absolute temp-file path"))
        assertFalse(message.contains("setStrictness"))
        val caretLine = message.lines().first { it.trim() == "^" }
        assertEquals(10 + 8, caretLine.indexOf('^'))
    }

    @Test
    fun parseJsonIgnoresBracketsAndEscapedQuotesInsideStrings() {
        // Balanced apart from the missing final '}': the ']' '}' '{' and the escaped quote sit inside strings.
        val message = parseFailure("""{"a":"x]}{ \" [","b":2""")
        assertTrue(message, message.contains("unbalanced: 1 closer(s) missing at the end of input: '}'"))
        assertFalse(message.contains("closes the"))
        assertFalse(message.contains("extra closer"))
    }

    @Test
    fun parseJsonReportsScanLineWhenItDiffersFromGsonLine() {
        // Gson reports the end of input on line 4; the scan points at the line where the string was opened.
        val message = parseFailure("{\"a\":1,\n \"b\": \"cut\noff\nmore")
        assertTrue(message, message.contains("unterminated string opened at line 2 column 7"))
        assertTrue(message, message.contains("at line 4 column"))
        assertTrue(message.lines().any { it.startsWith("->    2 | ") })
        assertFalse(message.lines().any { it.startsWith("->    4 | ") })
    }

    @Test
    fun parseJsonOmitsTempFileSentenceForInputLongerThanInlineLimit() {
        val json = """{"a":"""" + "x".repeat(4200)
        val message = parseFailure(json)
        assertTrue(message, message.contains("unterminated string"))
        assertTrue(message.contains("received ${json.length} chars (inline limit 4096)"))
        assertFalse(message, message.contains("absolute temp-file path"))
        assertTrue(message.contains("mps-node-editing/references/troubleshooting.md"))
    }

    @Test
    fun parseJsonExcerptIsWindowedAndClampedAtEndOfInput() {
        val json = bigBlueprint()
        assertTrue(json.length > 3000)
        val message = parseFailure(json.dropLast(2))
        val excerptLine = message.lines().first { it.startsWith("->") }
        assertTrue("excerpt must be windowed: ${excerptLine.length}", excerptLine.length < 200)
        assertTrue(excerptLine.contains("| ..."))
        assertFalse("window ends at EOF, no trailing ellipsis", excerptLine.endsWith("..."))
        val caretLine = message.lines().first { it.trim() == "^" }
        assertEquals("caret clamped just past the last character", excerptLine.length, caretLine.indexOf('^'))
    }

    @Test
    fun parseJsonErrorForLargeSingleLineBlueprintStaysUnderOneKilobyte() {
        val json = bigBlueprint()
        assertTrue(json.length in 3000..4096)
        val withExtraCloser = parseFailure(json + "}")
        assertTrue(withExtraCloser, withExtraCloser.contains("1 extra closer(s)"))
        assertTrue("extra closer: ${withExtraCloser.length} chars", withExtraCloser.length < 1024)
        val withMissingCloser = parseFailure(json.dropLast(1))
        assertTrue(withMissingCloser, withMissingCloser.contains("1 closer(s) missing"))
        assertTrue("missing closer: ${withMissingCloser.length} chars", withMissingCloser.length < 1024)
    }

    @Test
    fun parseJsonElementDiagnosesMalformedNestedChildAndArrayInput() {
        val inputs = listOf(
            """{"children":[{"role":"child","nodes":[{"concept":"test.C","name":"unfinished"""",
            """[{"concept":"test.C"},{"concept":"test.D","properties":[{"name":"x","value":"unfinished"""",
        )

        for (json in inputs) {
            try {
                ops.parseJsonElement(json)
                fail("Expected malformed JSON to fail: $json")
            } catch (e: AbstractOps.McpInvalidRequestException) {
                val message = e.message.orEmpty()
                assertTrue("Expected real Gson location: $message", message.contains("at line 1 column"))
                assertTrue(message.contains("received ${json.length} chars (inline limit 4096)"))
                assertTrue(message.contains("unbalanced"))
                assertTrue(message.contains("absolute temp-file path"))
            }
        }
    }

    @Test
    fun parseJsonElementDoesNotAddEofHintToOtherSyntaxErrors() {
        val json = """{"value":"\q"}"""
        try {
            ops.parseJsonElement(json)
            fail("Expected malformed JSON to fail")
        } catch (e: AbstractOps.McpInvalidRequestException) {
            val message = e.message.orEmpty()
            assertTrue("Expected real Gson location: $message", message.contains("at line 1 column"))
            assertFalse(message.contains("received ${json.length} chars"))
            assertFalse(message.contains("unbalanced"))
            assertFalse(message.contains("absolute temp-file path"))
            assertFalse(message.contains("Troubleshooting.md"))
            assertFalse(message.contains("setStrictness"))
            assertFalse(message.contains("mps-node-editing/references/troubleshooting.md"))
        }
    }

    @Test
    fun parseJsonKeepsGsonReasonWhenItStoppedBeforeTheBracketFinding() {
        // Gson stops at the missing ':' (column 7); the scan only finds the mismatched '}' at column 14.
        val message = parseFailure("""{"a" 1, "b":[}""")
        assertTrue(message, message.contains("Parser: Expected ':' at line 1 column 7 path \$.a"))
        assertTrue(message, message.contains("Further on: unbalanced: '}' at line 1 column 14 closes the '[' opened at line 1 column 13"))
        assertFalse("the class name prefix must be stripped: $message", message.contains("MalformedJsonException"))
        assertFalse(message.contains("setStrictness"))
        val caretLine = message.lines().first { it.trim() == "^" }
        assertEquals("caret must follow the parser's position, not the later finding", 10 + 6, caretLine.indexOf('^'))
    }

    @Test
    fun parseJsonLeadsWithTheMismatchWhenGsonStoppedAtTheSamePosition() {
        for (json in listOf("""{"n":[{"a":1},}""", """[1,[2,}]]""", "{\"n\":[\n{\"a\":1},}")) {
            val message = parseFailure(json)
            assertTrue(json + " -> " + message, message.startsWith("unbalanced: '}'"))
            assertFalse(json + " -> " + message, message.contains("Further on"))
            assertFalse(json + " -> " + message, message.contains("Parser: Expected"))
        }
    }

    @Test
    fun parseJsonKeepsGsonReasonWhenItStoppedBeforeTheEndOfInput() {
        val message = parseFailure("""{"a" 1, "b":[""")
        assertTrue(message, message.contains("Parser: Expected ':' at line 1 column 7"))
        assertTrue(message, message.contains("Further on: unbalanced: 2 closer(s) missing at the end of input"))
    }

    @Test
    fun parseJsonSummarisesMoreThanEightMissingClosers() {
        val message = parseFailure("[".repeat(11))
        assertTrue(message, message.contains("11 closer(s) missing at the end of input: ']' then ']' then ']' then ']' then ']' then ']' then ']' then ']' and 3 more."))
        assertFalse(message, message.contains(".."))
        assertFalse("the example path must not read as the actual one: $message", message.contains("children[3]"))
    }

    @Test
    fun parseJsonExcerptDropsCarriageReturnsAndKeepsCaretAligned() {
        val message = parseFailure("{\"a\":1,\r\n\"b\":[1}")
        assertTrue(message, message.contains("closes the '[' opened at line 2 column 5"))
        assertFalse("CR must not leak into the excerpt: $message", message.contains('\r'))
        assertEquals(" ".repeat(10 + 6) + "^", message.lines().first { it.trim() == "^" })
    }

    @Test
    fun parseJsonExcerptPreservesTabsInCaretPadding() {
        val message = parseFailure("{\"a\":1,\n\t\"b\":[1}")
        assertTrue(message, message.contains("closes the '[' opened at line 2 column 6"))
        assertEquals(" ".repeat(10) + "\t" + " ".repeat(6) + "^", message.lines().first { it.trim() == "^" })
    }

    private fun gsonFailure(json: String): String =
        try {
            JsonParser.parseString(json)
            fail("Expected malformed JSON to fail: $json")
            ""
        } catch (e: JsonSyntaxException) {
            e.message.orEmpty()
        }

    @Test
    fun parseJsonFileGuidanceNamesNoSkill() {
        val message = parseFailure("""{"a":1""")
        assertTrue(message, message.contains("Pass an absolute temp-file path instead of inline JSON. See mps-node-editing/references/troubleshooting.md."))
        assertFalse(message, message.contains("(see the mps-node-editing skill)"))
        // Study D120: the recovery points at the script that builds a deep blueprint without hand-typed closers.
        assertTrue(message, message.endsWith("troubleshooting.md. To build a deep blueprint, run mps-node-editing's scripts/blueprint.py."))
    }

    @Test
    fun parseJsonFileGuidanceOverTheInlineLimitStillNamesTheBlueprintScript() {
        val message = parseFailure("{\"a\":\"" + "x".repeat(5000) + "\"")
        assertFalse(message, message.contains("Pass an absolute temp-file path instead of inline JSON"))
        assertTrue(message, message.contains("See mps-node-editing/references/troubleshooting.md. To build a deep blueprint, run mps-node-editing's scripts/blueprint.py."))
    }

    @Test
    fun inlineGuidanceGivesOnlyTheTroubleshootingPointer() {
        val json = """{"a":1"""
        val message = JsonSyntaxErrors.describe(json, gsonFailure(json), JsonInputGuidance.INLINE)
        assertTrue(message, message.contains("unbalanced: 1 closer(s) missing at the end of input: '}'"))
        assertTrue(message, message.endsWith("\n\nSee mps-node-editing/references/troubleshooting.md."))
        assertFalse(message, message.contains("temp-file"))
        assertFalse(message, message.contains("temp file"))
        assertFalse(message, message.contains("inline limit"))
        assertEquals("an empty key list is plain INLINE", message, JsonSyntaxErrors.describe(json, gsonFailure(json), JsonInputGuidance.inlineOnly(emptyList())))
    }

    @Test
    fun inlineOnlyGuidanceNamesExactlyTheNestedFileKeys() {
        val json = """{"conceptsJson":[{"name":"Foo"}"""
        val concepts = JsonSyntaxErrors.describe(json, gsonFailure(json), JsonInputGuidance.inlineOnly(listOf("conceptsJson")))
        assertTrue(concepts, concepts.contains("`parameters` itself must be inline; move conceptsJson into a temp file and pass its absolute path instead."))
        assertTrue(concepts, concepts.contains("mps-node-editing/references/troubleshooting.md"))
        assertFalse(concepts, concepts.contains("inline limit"))
        val values = JsonSyntaxErrors.describe(json, gsonFailure(json), JsonInputGuidance.inlineOnly(listOf("valuesJson")))
        assertTrue(values, values.contains("move valuesJson into a temp file"))
        assertFalse(values, values.contains("conceptsJson into"))
    }

    @Test
    fun dryRunKeepsToolCreatedTempFileAfterRead() {
        val file = ops.saveToTempFileForTest("""{"concept":"test.lang.structure.TestConcept"}""")
        try {
            val json = ops.readJsonOrFileForTest(file.absolutePath, dryRun = true)

            assertTrue(json.orEmpty().contains("\"ok\""))
            assertTrue(file.exists())

            ops.readJsonOrFileForTest(file.absolutePath)
            assertFalse(file.exists())
        } finally {
            file.delete()
        }
    }

    @Test
    fun missingTrackedTempFileIsForgotten() {
        val file = ops.saveToTempFileForTest("""{"concept":"test.lang.structure.TestConcept"}""")
        assertTrue(file.delete())
        try {
            ops.readJsonOrFileForTest(file.absolutePath)
            fail("Expected missing temp file read to fail")
        } catch (e: AbstractOps.McpInvalidRequestException) {
            assertTrue(e.message.orEmpty().contains("neither a valid JSON object/array nor an existing file path"))
        }

        try {
            val json = """{"concept":"test.lang.structure.TestConcept"}"""
            file.writeText(json)

            assertEquals(json, ops.readJsonOrFileForTest(file.absolutePath))
            assertTrue(file.exists())
        } finally {
            file.delete()
        }
    }

    @Test
    fun expressionParseSourceTrimsTrailingSemicolonsAndWhitespace() {
        val source = MPSJavaMcpToolset.effectiveJavaParseSource("left - right;; \n", FeatureKind.STATEMENTS, isExpression = true)

        assertEquals("Object __mcp_expr__ = left - right;", source.code)
        assertEquals(FeatureKind.STATEMENTS, source.featureKind)
    }

    @Test
    fun memberParseSourceUsesClassContentWithoutChangingCode() {
        val source = MPSJavaMcpToolset.effectiveJavaParseSource("void run() {}", FeatureKind.METHOD, isExpression = false)

        assertEquals("void run() {}", source.code)
        assertEquals(FeatureKind.CLASS_CONTENT, source.featureKind)
    }

    // ── D117: a leading import/package header in non-CLASS Java ──────────────────────────────

    @Test
    fun leadingHeaderFindsTheTranscriptsImportsOnOneLine() {
        val code = "import org.jetbrains.mps.openapi.model.SNode; import java.util.List; " +
            "import java.util.ArrayList; import jetbrains.mps.scope.ListScope;\nSNode self = null;"
        val header = JavaSyntaxProblems.leadingHeader(code)!!

        assertEquals(
            listOf(
                "import org.jetbrains.mps.openapi.model.SNode;", "import java.util.List;",
                "import java.util.ArrayList;", "import jetbrains.mps.scope.ListScope;",
            ),
            header.declarations,
        )
        assertEquals(code.indexOf("ListScope;") + "ListScope;".length, header.end)
    }

    @Test
    fun leadingHeaderSkipsCommentsAndAcceptsEveryDeclarationForm() {
        val code = "\n  // lead\n/* c */ package p.q;\nimport static a.B.c; /* between */ import a.b.*;\nimport/*c*/a.B; x();"
        val header = JavaSyntaxProblems.leadingHeader(code)!!

        assertEquals(
            listOf("package p.q;", "import static a.B.c;", "import a.b.*;", "import/*c*/a.B;"),
            header.declarations,
        )
        assertEquals(code.indexOf(" x();"), header.end)
    }

    @Test
    fun leadingHeaderIgnoresCodeThatDoesNotStartWithADeclaration() {
        assertNull(JavaSyntaxProblems.leadingHeader("int x = 1;"))
        assertNull(JavaSyntaxProblems.leadingHeader("important = 1;"))
        assertNull(JavaSyntaxProblems.leadingHeader("imports.add(x);"))
        assertNull(JavaSyntaxProblems.leadingHeader("int x; import a.B;"))
        assertNull(JavaSyntaxProblems.leadingHeader("  // only a comment\n"))
        // An import missing its `;` must not swallow the statement after it.
        assertNull(JavaSyntaxProblems.leadingHeader("import java.util.List\nList<String> xs = null;"))
        assertNull(JavaSyntaxProblems.leadingHeader("@Deprecated package p;"))
    }

    @Test
    fun headerHintNamesTheKindTheFirstDeclarationAndAQualifiedName() {
        val hint = JavaSyntaxProblems.headerHint(
            listOf("import java.util.List;", "import java.util.ArrayList;", "import a.B;", "import c.D;"), "STATEMENTS"
        )!!

        assertTrue(hint, hint.startsWith("The code starts with `import java.util.List;` (and 3 more declarations), "))
        assertTrue(hint, hint.contains("featureKind \"STATEMENTS\" accepts no `import` or `package` declarations"))
        assertTrue(hint, hint.contains("fully qualified (`java.util.List`)"))
        assertTrue(hint, hint.contains("mps_mcp_model_dependency(modelReference: \"console\""))
        assertFalse(hint, hint.contains("featureKind \"CLASS\""))
    }

    @Test
    fun headerHintDerivesTheExampleFromStaticAndWildcardImports() {
        fun example(declaration: String) = JavaSyntaxProblems.headerHint(listOf(declaration), "METHOD")!!
            .substringAfter("fully qualified (`").substringBefore("`)")

        assertEquals("a.B", example("import a.B;"))
        assertEquals("a.B", example("import static a.B.c;"))
        assertEquals("a.B", example("import static a.B.*;"))
        assertEquals("a.b.<Class>", example("import a.b.*;"))
        assertEquals("a.B", example("import/*c*/a.B;"))
        assertFalse(JavaSyntaxProblems.headerHint(listOf("import a.B;"), "METHOD")!!.contains("(and"))
        assertTrue(
            JavaSyntaxProblems.headerHint(listOf("import a.B;", "import c.D;"), "FIELD")!!
                .contains("`import a.B;` (and 1 more declaration),")
        )
    }

    @Test
    fun headerHintForAPackageOnlyHeaderGivesNoQualifiedNameAdvice() {
        val hint = JavaSyntaxProblems.headerHint(listOf("package p.q;"), "EXPRESSION")!!

        assertTrue(hint, hint.contains("featureKind \"EXPRESSION\""))
        assertTrue(hint, hint.endsWith("Remove the `package` declaration."))
        assertFalse(hint, hint.contains("fully qualified"))
        assertNull(JavaSyntaxProblems.headerHint(emptyList(), "STATEMENTS"))
    }

    @Test
    fun headerHintUsesTheFirstImportAfterAPackageForTheExample() {
        val hint = JavaSyntaxProblems.headerHint(listOf("package p;", "import java.util.Map;"), "STATEMENTS")!!

        assertTrue(hint, hint.contains("`package p;` (and 1 more declaration)"))
        assertTrue(hint, hint.contains("fully qualified (`java.util.Map`)"))
    }

    @Test
    fun problemsAfterHeaderDropsHeaderErrorsAndKeepsUnlocatedOnes() {
        val header = JavaSyntaxProblems.Problem(1, "Syntax error on token \"import\", assert expected", 0)
        val body = JavaSyntaxProblems.Problem(1, "Syntax error on token \"!=\", invalid AssignmentOperator", 25)
        val unknown = JavaSyntaxProblems.Problem(1, "no offset", null)
        val negative = JavaSyntaxProblems.Problem(1, "negative offset", -1)

        assertEquals(
            listOf(body, unknown, negative),
            JavaSyntaxProblems.problemsAfterHeader(listOf(header, body, unknown, negative), headerEnd = 22, offsetShift = 0),
        )
        // EXPRESSION: ecj's offsets include the wrapper prefix, so a body error at caller offset 25 reads 47.
        val shiftedHeader = header.copy(sourceStart = 22)
        val shiftedBody = body.copy(sourceStart = 47)
        assertEquals(
            listOf(shiftedBody),
            JavaSyntaxProblems.problemsAfterHeader(listOf(shiftedHeader, shiftedBody), headerEnd = 22, offsetShift = 22),
        )
    }

    @Test
    fun conceptSchemaRejectsWrongPropertiesType() {
        assertSchemaFailure("'conceptsJson[0].properties' must be an array") {
            parseStructureConceptSpecsForTest("""[{"name":"Foo","properties":{}}]""", "conceptsJson")
        }
    }

    @Test
    fun conceptSchemaRejectsChildMissingRole() {
        assertSchemaFailure("Missing 'conceptsJson[0].children[0].role'") {
            parseStructureConceptSpecsForTest("""[{"name":"Foo","children":[{"target":"Bar"}]}]""", "conceptsJson")
        }
    }

    @Test
    fun conceptSchemaRejectsChildMissingTarget() {
        assertSchemaFailure("Missing 'conceptsJson[0].children[0].target'") {
            parseStructureConceptSpecsForTest("""[{"name":"Foo","children":[{"role":"bar"}]}]""", "conceptsJson")
        }
    }

    @Test
    fun conceptSchemaRejectsReferenceMissingTarget() {
        assertSchemaFailure("Missing 'conceptsJson[0].references[0].target'") {
            parseStructureConceptSpecsForTest("""[{"name":"Foo","references":[{"role":"bar"}]}]""", "conceptsJson")
        }
    }

    @Test
    fun javaInsertSchemaRejectsWrongPositionType() {
        assertSchemaFailure("'parameters.insert.position' must be an integer") {
            parseJavaParseInsertRequestForTest(
                """
                {
                  "code": "int x = 1;",
                  "featureKind": "STATEMENTS",
                  "insert": {
                    "mode": "child",
                    "parentRef": "r:model#parent",
                    "role": "statement",
                    "position": "first"
                  }
                }
                """.trimIndent()
            )
        }
    }

    @Test
    fun coroutineProgressMonitorReflectsCoroutineCancellation() = runBlocking {
        var monitor: jetbrains.mps.progress.EmptyProgressMonitor? = null
        val job = launch(start = CoroutineStart.UNDISPATCHED) {
            monitor = ops.coroutineProgressMonitorForTest()
            awaitCancellation()
        }
        val createdMonitor = checkNotNull(monitor)

        assertFalse(createdMonitor.isCanceled)

        job.cancel()

        assertTrue(createdMonitor.isCanceled)
        job.cancelAndJoin()
    }

    @Test
    fun errorJsonUsesMeaningfulFallbackForNullMessage() {
        val obj = JsonParser.parseString(ops.errJsonForTest(null)).asJsonObject

        assertFalse(obj.get("ok").asBoolean)
        assertEquals("Unknown error", obj.get("error").asString)
        assertFalse(obj.has("code"))
    }

    @Test
    fun errorJsonCanIncludeStableMetadata() {
        val obj = JsonParser.parseString(
            ops.errJsonForTest(
                "Invalid JSON parameters",
                AbstractOps.McpErrorCode.INVALID_JSON,
                mapOf("field" to "parameters"),
                listOf("Ignored trailing input")
            )
        ).asJsonObject

        assertFalse(obj.get("ok").asBoolean)
        assertEquals("Invalid JSON parameters", obj.get("error").asString)
        assertEquals("INVALID_JSON", obj.get("code").asString)
        assertEquals("parameters", obj.getAsJsonObject("details").get("field").asString)
        assertEquals("Ignored trailing input", obj.getAsJsonArray("warnings")[0].asString)
    }

    @Test
    fun rawSuccessJsonKeepsCompatibilityPayload() {
        val obj = JsonParser.parseString(ops.okJsonRawForTest("""{"answer":42}""")).asJsonObject

        assertTrue(obj.get("ok").asBoolean)
        assertEquals(42, obj.getAsJsonObject("data").get("answer").asInt)
    }

    @Test
    fun structuredSuccessJsonWrapsJsonElementPayload() {
        val obj = JsonParser.parseString(ops.okJsonElementForTest(JsonPrimitive(42))).asJsonObject

        assertTrue(obj.get("ok").asBoolean)
        assertEquals(42, obj.get("data").asInt)
    }

    @Test
    fun structuredStringSuccessJsonEscapesThroughGson() {
        val value = "quoted \"text\" with \\ backslash\nand newline"
        val obj = JsonParser.parseString(ops.okJsonStringForTest(value)).asJsonObject

        assertTrue(obj.get("ok").asBoolean)
        assertEquals(value, obj.get("data").asString)
    }

    @Test
    fun typedNotFoundExceptionIsClassifiedWithoutInternalErrorCode() {
        val obj = JsonParser.parseString(
            ops.toolFailureForTest(
                "running test tool",
                AbstractOps.McpNotFoundException("Model 'missing' not found")
            )
        ).asJsonObject

        assertFalse(obj.get("ok").asBoolean)
        assertEquals("Model 'missing' not found", obj.get("error").asString)
        assertEquals("NOT_FOUND", obj.get("code").asString)
    }

    @Test
    fun typedExceptionDetailsArePropagatedToErrorEnvelope() {
        val obj = JsonParser.parseString(
            ops.toolFailureForTest(
                "running test tool",
                AbstractOps.McpInvalidReferenceException(
                    "Reference 'foo' could not be resolved",
                    mapOf("ref" to "foo")
                )
            )
        ).asJsonObject

        assertEquals("INVALID_REFERENCE", obj.get("code").asString)
        assertEquals("foo", obj.getAsJsonObject("details").get("ref").asString)
    }

    @Test
    fun typedInvalidRequestExceptionMapsToInvalidRequest() {
        val obj = JsonParser.parseString(
            ops.toolFailureForTest(
                "running test tool",
                AbstractOps.McpInvalidRequestException("Some validation message mentioning json and not found")
            )
        ).asJsonObject

        assertEquals("INVALID_REQUEST", obj.get("code").asString)
    }

    @Test
    fun inputSchemaExceptionMapsToInvalidRequestAndKeepsTheKeyName() {
        // Classifying these at the boundary is what lets a tool read a `parameters` value through
        // a throwing typed reader without its own try/catch. The message must survive: it is the
        // only thing that names the offending key.
        val obj = JsonParser.parseString(
            ops.toolFailureForTest("running test tool", ToolInputSchemaException("'parameters.dryRun' must be a boolean"))
        ).asJsonObject

        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertEquals("'parameters.dryRun' must be a boolean", obj.get("error").asString)
    }

    @Test
    fun inputJsonExceptionMapsToInvalidJson() {
        val obj = JsonParser.parseString(
            ops.toolFailureForTest("running test tool", ToolInputJsonException("conceptsJson is not valid JSON"))
        ).asJsonObject

        assertEquals("INVALID_JSON", obj.get("code").asString)
        assertEquals("conceptsJson is not valid JSON", obj.get("error").asString)
    }

    @Test
    fun bareIllegalArgumentExceptionMapsToInternalError() {
        val obj = JsonParser.parseString(
            ops.toolFailureForTest(
                "running test tool",
                IllegalArgumentException("Some validation message mentioning json and not found")
            )
        ).asJsonObject

        assertEquals("INTERNAL_ERROR", obj.get("code").asString)
        assertEquals(
            "Internal error while running test tool (IllegalArgumentException: Some validation message mentioning json and not found)",
            obj.get("error").asString,
        )
        assertEquals("java.lang.IllegalArgumentException", obj.getAsJsonObject("details").get("exception").asString)
    }

    @Test
    fun makeTargetResolutionRejectsEmptyScopedRequest() {
        val result = nodeToolset.resolveMakeTargets<String, String>(
            requestedModels = emptyList(),
            requestedModules = emptyList(),
            wholeProject = false,
            allProjectModels = { emptyList() },
            allProjectModules = { emptyList() },
            resolveModel = { null },
            resolveModule = { null },
            moduleOfModel = { null },
            modelsOfModule = { emptyList() },
        )

        when (result) {
            is MPSNodeMcpToolset.MakeTargetResolution.Invalid -> {
                assertTrue(
                    "Message should explain the expected parameters, was: '${result.message}'",
                    result.message.startsWith("No model or module references were provided") &&
                        result.message.contains("'models'") &&
                        result.message.contains("'modules'") &&
                        result.message.contains("'wholeProject'"),
                )
                assertTrue(
                    "Details should carry the parameter schema, was: ${result.details}",
                    result.details["expectedParameters"] is Map<*, *>,
                )
            }

            else -> fail("Expected invalid result for empty scoped request")
        }
    }

    @Test
    fun makeTargetResolutionReportsFullyInvalidInputDetails() {
        val result = nodeToolset.resolveMakeTargets<String, String>(
            requestedModels = listOf("missing.model"),
            requestedModules = listOf("missing.module"),
            wholeProject = false,
            allProjectModels = { emptyList() },
            allProjectModules = { emptyList() },
            resolveModel = { null },
            resolveModule = { null },
            moduleOfModel = { null },
            modelsOfModule = { emptyList() },
        )

        when (result) {
            is MPSNodeMcpToolset.MakeTargetResolution.Invalid -> {
                assertEquals("None of the requested models or modules could be resolved", result.message)
                assertEquals(listOf("missing.model"), result.details["unresolvedModels"])
                assertEquals(listOf("missing.module"), result.details["unresolvedModules"])
            }

            else -> fail("Expected invalid result for fully unresolved input")
        }
    }

    @Test
    fun makeTargetResolutionKeepsValidTargetsAndBuildsWarningsForMixedInput() {
        val result = nodeToolset.resolveMakeTargets(
            requestedModels = listOf("valid.model", "missing.model"),
            requestedModules = listOf("valid.module", "missing.module"),
            wholeProject = false,
            allProjectModels = { emptyList<String>() },
            allProjectModules = { emptyList<String>() },
            resolveModel = { requested -> if (requested == "valid.model") requested else null },
            resolveModule = { requested -> if (requested == "valid.module") requested else null },
            moduleOfModel = { model -> "module-for:$model" },
            modelsOfModule = { module -> listOf("model-for:$module") },
        )

        when (result) {
            is MPSNodeMcpToolset.MakeTargetResolution.Ok -> {
                assertEquals(
                    linkedSetOf("valid.model", "model-for:valid.module"),
                    result.modelsToMake,
                )
                assertEquals(
                    linkedSetOf("module-for:valid.model", "valid.module"),
                    result.modulesToMake,
                )
                assertEquals(linkedSetOf("valid.model"), result.explicitModels)
                assertEquals(linkedSetOf("valid.module"), result.explicitModules)
                assertEquals(
                    listOf(
                        "Unresolved model reference: missing.model",
                        "Unresolved module reference: missing.module",
                    ),
                    result.warnings(),
                )
            }

            else -> fail("Expected successful resolution for mixed valid/invalid input")
        }
    }

    @Test
    fun makeTargetResolutionSeparatesExplicitModelsFromModuleAndWholeProjectTargets() {
        val modelsOnly = nodeToolset.resolveMakeTargets(
            requestedModels = listOf("m1"),
            requestedModules = emptyList(),
            wholeProject = false,
            allProjectModels = { listOf("m1", "m2") },
            allProjectModules = { listOf("modA", "modB") },
            resolveModel = { it },
            resolveModule = { it },
            moduleOfModel = { "modA" },
            modelsOfModule = { listOf("m1", "m2") },
        ) as MPSNodeMcpToolset.MakeTargetResolution.Ok
        assertEquals(linkedSetOf("m1"), modelsOnly.explicitModels)
        assertEquals(emptySet<String>(), modelsOnly.explicitModules)
        assertEquals(linkedSetOf("modA"), modelsOnly.modulesToMake)

        val wholeProj = nodeToolset.resolveMakeTargets(
            requestedModels = emptyList(),
            requestedModules = emptyList(),
            wholeProject = true,
            allProjectModels = { listOf("m1", "m2") },
            allProjectModules = { listOf("modA", "modB") },
            resolveModel = { null },
            resolveModule = { null },
            moduleOfModel = { null },
            modelsOfModule = { emptyList() },
        ) as MPSNodeMcpToolset.MakeTargetResolution.Ok
        assertEquals(emptySet<String>(), wholeProj.explicitModels)
        assertEquals(linkedSetOf("modA", "modB"), wholeProj.explicitModules)
        assertEquals(linkedSetOf("m1", "m2"), wholeProj.modelsToMake)
    }

    @Test
    fun jsonSyntaxExceptionIsClassifiedAsInvalidJson() {
        val obj = JsonParser.parseString(
            ops.toolFailureForTest("running test tool", JsonSyntaxException("Unexpected token at position 4"))
        ).asJsonObject

        assertEquals("INVALID_JSON", obj.get("code").asString)
        assertEquals("Unexpected token at position 4", obj.get("error").asString)
    }

    @Test
    fun assignabilityExceptionMessageEnumeratesExpectedConcepts() {
        val ex = AbstractOps.AssignabilityException(
            jsonPath = "$.children[0]",
            actualConcept = "test.lang.structure.Wrong",
            expectedConcepts = listOf("test.lang.structure.A", "test.lang.structure.B"),
            parentConcept = "test.lang.structure.Container",
            role = "items"
        )

        val message = checkNotNull(ex.message)
        assertTrue(message.contains("$.children[0]"))
        assertTrue(message.contains("'test.lang.structure.Wrong'"))
        assertTrue(message.contains("'test.lang.structure.A', 'test.lang.structure.B'"))
        assertTrue(message.contains("'test.lang.structure.Container'"))
        assertTrue(message.contains("'items'"))
    }

    private fun hintedAssignabilityException(hint: AbstractOps.AssignabilityHint?) = AbstractOps.AssignabilityException(
        jsonPath = "$.children[0].nodes[0]",
        actualConcept = "ArrayCreatorWithInitializer",
        expectedConcepts = listOf("Expression"),
        parentConcept = "ReturnStatement",
        role = "expression",
        hint = hint
    )

    private val wrapperHint = AbstractOps.AssignabilityHint(
        listOf(" - Wrap it: 'GenericNewExpression' is an 'Expression' …", "   {\"concept\":\"…GenericNewExpression\"}"),
        mapOf("wrapperCandidates" to listOf(mapOf("role" to "creator")), "wrapperCandidatesTotal" to 1)
    )

    @Test
    fun assignabilityHintLinesFollowTheUnchangedMessageBody() {
        val plain = hintedAssignabilityException(null)
        val hinted = hintedAssignabilityException(wrapperHint)

        assertEquals(plain.message + "\n" + wrapperHint.lines.joinToString("\n"), hinted.message)
        assertTrue("no hint, no details: ${plain.errorDetails}", plain.errorDetails.isEmpty())
        assertEquals(wrapperHint.details, hinted.errorDetails)
    }

    @Test
    fun toolFailureCarriesTheAssignabilityHintDetails() {
        val obj = JsonParser.parseString(
            ops.toolFailureForTest("running test tool", hintedAssignabilityException(wrapperHint))
        ).asJsonObject

        assertEquals("INVALID_REFERENCE", obj.get("code").asString)
        val details = obj.getAsJsonObject("details")
        assertEquals(1, details.get("wrapperCandidatesTotal").asInt)
        assertEquals("creator", details.getAsJsonArray("wrapperCandidates")[0].asJsonObject.get("role").asString)
    }

    @Test
    fun instantiationFailedForwardsDetailsAndWarnings() {
        // The rewrap sites (insert_root_node_from_json, update_node ADD/SET CHILD, the console insert) used to
        // keep only e.message; the console insert also dropped its warnings.
        val hinted = JsonParser.parseString(
            nodeOps.instantiationFailedForTest(
                "Failed to instantiate node from JSON", hintedAssignabilityException(wrapperHint), listOf("factory warning")
            )
        ).asJsonObject

        assertEquals("INVALID_REQUEST", hinted.get("code").asString)
        assertTrue(hinted.get("error").asString.startsWith("Failed to instantiate node from JSON: Concept assignability error"))
        assertTrue(hinted.get("error").asString.contains(" - Wrap it: 'GenericNewExpression'"))
        assertEquals(1, hinted.getAsJsonObject("details").get("wrapperCandidatesTotal").asInt)
        assertEquals("factory warning", hinted.getAsJsonArray("warnings").single().asString)

        val plain = JsonParser.parseString(
            nodeOps.instantiationFailedForTest("Failed to instantiate node from JSON", IllegalStateException("boom"), emptyList())
        ).asJsonObject
        assertEquals("Failed to instantiate node from JSON: boom", plain.get("error").asString)
        assertNull("a non-MCP exception carries no details: $plain", plain.get("details"))
        assertNull("no warnings, no warnings key: $plain", plain.get("warnings"))
    }

    @Test
    fun setPropertyCoercesEnumLiteralByName() {
        val property = TestEnumProperty()
        val node = jetbrains.mps.smodel.SNode(TestConcept(listOf(property)))
        node.setId(SNodeId.Regular(10L))

        nodeOps.setPropertyForTest(node, property, "OTHER")

        val stored = SNodeAccessUtil.getPropertyValue(node, property)
        assertTrue("Expected literal stored, got: $stored", stored is TestEnumLiteral)
        assertEquals("OTHER", (stored as TestEnumLiteral).name)
        assertEquals(null, node.getProperty(property))
    }

    @Test
    fun setPropertyCoercesEnumLiteralByPresentation() {
        val property = TestPresentationEnumProperty()
        val node = jetbrains.mps.smodel.SNode(TestConcept(listOf(property)))
        node.setId(SNodeId.Regular(11L))

        nodeOps.setPropertyForTest(node, property, "Red Apple")

        val stored = SNodeAccessUtil.getPropertyValue(node, property)
        assertTrue("Expected literal stored, got: $stored", stored is TestPresentationLiteral)
        assertEquals("RED_APPLE", (stored as TestPresentationLiteral).name)
        assertEquals("Red Apple", stored.presentation)
    }

    @Test
    fun setPropertyPassesNonEnumValueThroughToNodeSetProperty() {
        val property = TestStringProperty()
        val node = jetbrains.mps.smodel.SNode(TestConcept(listOf(property)))
        node.setId(SNodeId.Regular(12L))

        nodeOps.setPropertyForTest(node, property, "hello world")

        assertEquals("hello world", node.getProperty(property))
        // Non-enum path doesn't go through SNodeAccessUtil.setPropertyValue, so the
        // test instance's WeakHashMap should not have captured this value.
        assertEquals(null, SNodeAccessUtil.getPropertyValue(node, property))
    }

    @Test
    fun resolveNodeReferenceFindsRootByModelDotName() {
        val rootRef = stubNodeReference("root-1")
        val rootNode = stubRootNode("MyRoot", rootRef)
        val model = modelWithRoots("my.lang.structure", listOf(rootNode))
        val module = moduleWithModels(listOf(model))
        val repository = repositoryWithModules(listOf(module))

        val resolved = ops.resolveNodeReferenceForTest(repository, "my.lang.structure.MyRoot")

        assertEquals(rootRef, resolved)
    }

    @Test
    fun resolveNodeReferenceFallsBackToBareRootName() {
        val rootRef = stubNodeReference("root-2")
        val rootNode = stubRootNode("LonelyRoot", rootRef)
        val model = modelWithRoots("my.lang.structure", listOf(rootNode))
        val module = moduleWithModels(listOf(model))
        val repository = repositoryWithModules(listOf(module))

        val resolved = ops.resolveNodeReferenceForTest(repository, "LonelyRoot")

        assertEquals(rootRef, resolved)
    }

    @Test
    fun resolveNodeReferenceReturnsNullWhenRootNotFound() {
        val rootRef = stubNodeReference("root-3")
        val rootNode = stubRootNode("Existing", rootRef)
        val model = modelWithRoots("my.lang.structure", listOf(rootNode))
        val module = moduleWithModels(listOf(model))
        val repository = repositoryWithModules(listOf(module))

        val resolved = ops.resolveNodeReferenceForTest(repository, "my.lang.structure.NoSuchRoot")

        assertEquals(null, resolved)
    }

    @Test
    fun missingBlueprintConceptIsClassifiedAsInvalidRequest() {
        val exception = try {
            nodeOps.instantiateNodeForTest(JsonParser.parseString("{}").asJsonObject, modelWithRepository(emptyRepository()))
            fail("Expected missing concept validation failure")
            return
        } catch (e: AbstractOps.McpInvalidRequestException) {
            e
        }

        val obj = JsonParser.parseString(ops.toolFailureForTest("running test tool", exception)).asJsonObject
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertEquals("Missing 'concept' or 'conceptReference' property in JSON at path '$'", obj.get("error").asString)
    }

    @Test
    fun conceptReferencePassedAsNodeReferenceIsClassifiedAsInvalidReference() {
        val exception = try {
            ops.resolveNodeReferenceForTest(emptyRepository(), "c:test.lang/TestConcept")
            fail("Expected concept reference validation failure")
            return
        } catch (e: AbstractOps.McpInvalidReferenceException) {
            e
        }

        val obj = JsonParser.parseString(ops.toolFailureForTest("running test tool", exception)).asJsonObject
        assertEquals("INVALID_REFERENCE", obj.get("code").asString)
        assertEquals(
            "Expected a node reference (r:... or i:...), but a concept reference was provided: c:test.lang/TestConcept",
            obj.get("error").asString
        )
    }

    @Test
    fun oversizedDirectJsonInputIsClassifiedAsInvalidRequest() {
        val directJson = "{\"payload\":\"${"x".repeat(5000)}\"}"

        val exception = try {
            ops.readJsonOrFileForTest(directJson)
            fail("Expected oversized JSON validation failure")
            return
        } catch (e: AbstractOps.McpInvalidRequestException) {
            e
        }

        val obj = JsonParser.parseString(ops.toolFailureForTest("running test tool", exception)).asJsonObject
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertTrue(obj.get("error").asString.startsWith("Direct JSON input is too large ("))
    }

    @Test
    fun errorIsRethrownByToolFailurePolicy() {
        val error = OutOfMemoryError("simulated OOM")
        try {
            ops.toolFailureForTest("running test tool", error)
            fail("Expected Error to be rethrown")
        } catch (e: OutOfMemoryError) {
            assertEquals("simulated OOM", e.message)
        }
    }

    @Test
    fun unexpectedFailureWithBlankMessageGetsInternalErrorResponse() {
        val obj = JsonParser.parseString(
            ops.toolFailureForTest("running test tool", RuntimeException(""))
        ).asJsonObject

        assertFalse(obj.get("ok").asBoolean)
        assertEquals("Internal error while running test tool (RuntimeException)", obj.get("error").asString)
        assertEquals("INTERNAL_ERROR", obj.get("code").asString)
        assertEquals("java.lang.RuntimeException", obj.getAsJsonObject("details").get("exception").asString)
    }

    @Test
    fun unexpectedFailureWithNullMessageGetsInternalErrorResponse() {
        val obj = JsonParser.parseString(
            ops.toolFailureForTest("running test tool", RuntimeException(null as String?))
        ).asJsonObject

        assertFalse(obj.get("ok").asBoolean)
        assertEquals("Internal error while running test tool (RuntimeException)", obj.get("error").asString)
        assertEquals("INTERNAL_ERROR", obj.get("code").asString)
        assertEquals("java.lang.RuntimeException", obj.getAsJsonObject("details").get("exception").asString)
        assertFalse("no cause, so no rootCause detail", obj.getAsJsonObject("details").has("rootCause"))
    }

    @Test
    fun unexpectedFailureWithoutOwnMessageNamesTheRootCause() {
        val root = IllegalStateException("Can't cast node\n  to ClassifierMember")
        val wrapped = java.lang.reflect.InvocationTargetException(RuntimeException(null, root))
        val obj = JsonParser.parseString(ops.toolFailureForTest("parsing Java", wrapped)).asJsonObject

        assertEquals("INTERNAL_ERROR", obj.get("code").asString)
        assertEquals(
            "Internal error while parsing Java (InvocationTargetException, caused by IllegalStateException: Can't cast node to ClassifierMember)",
            obj.get("error").asString,
        )
        val details = obj.getAsJsonObject("details")
        assertEquals("java.lang.reflect.InvocationTargetException", details.get("exception").asString)
        assertEquals("java.lang.IllegalStateException", details.get("rootCause").asString)
    }

    @Test
    fun unexpectedFailureNamesRootCauseClassWhenNoMessageAnywhere() {
        val wrapped = java.lang.reflect.InvocationTargetException(UnsupportedOperationException())
        val obj = JsonParser.parseString(ops.toolFailureForTest("parsing Java", wrapped)).asJsonObject

        assertEquals(
            "Internal error while parsing Java (InvocationTargetException, caused by UnsupportedOperationException)",
            obj.get("error").asString,
        )
        assertEquals("java.lang.UnsupportedOperationException", obj.getAsJsonObject("details").get("rootCause").asString)
    }

    @Test
    fun unexpectedFailureKeepsOwnMessageWhenItHasOne() {
        // No cause-cycle case here: the platform logger in toolFailure loops forever on a cycle
        // (ExceptionUtil.causeAndSuppressed) before the message is built.
        val own = JsonParser.parseString(
            ops.toolFailureForTest("parsing Java", IllegalStateException("outer", IllegalArgumentException("inner")))
        ).asJsonObject
        assertEquals("Internal error while parsing Java (IllegalStateException: outer)", own.get("error").asString)
        assertEquals("java.lang.IllegalArgumentException", own.getAsJsonObject("details").get("rootCause").asString)
    }

    @Test
    fun unexpectedFailureNormalizesMultilineMessageAndFallsBackForAnonymousExceptionClass() {
        val multiline = JsonParser.parseString(
            ops.toolFailureForTest(
                "parsing Java",
                IllegalStateException("  Can't cast node\n\n\tto ClassifierMember  \n"),
            )
        ).asJsonObject

        assertEquals("INTERNAL_ERROR", multiline.get("code").asString)
        assertEquals(
            "Internal error while parsing Java (IllegalStateException: Can't cast node to ClassifierMember)",
            multiline.get("error").asString,
        )
        assertEquals("java.lang.IllegalStateException", multiline.getAsJsonObject("details").get("exception").asString)

        val anonymous = object : RuntimeException("   \n\t  ") {}
        val anonObj = JsonParser.parseString(
            ops.toolFailureForTest("parsing Java", anonymous)
        ).asJsonObject

        assertEquals("INTERNAL_ERROR", anonObj.get("code").asString)
        assertEquals("Internal error while parsing Java (${anonymous.javaClass.name})", anonObj.get("error").asString)
        assertEquals(anonymous.javaClass.name, anonObj.getAsJsonObject("details").get("exception").asString)
    }

    @Test
    fun unexpectedFailureTruncatesOverlongExceptionMessage() {
        val longMessage = "x".repeat(700)
        val obj = JsonParser.parseString(
            ops.toolFailureForTest("parsing Java", IllegalStateException(longMessage))
        ).asJsonObject

        assertEquals("INTERNAL_ERROR", obj.get("code").asString)
        val errorText = obj.get("error").asString
        val prefix = "Internal error while parsing Java (IllegalStateException: "
        assertTrue("expected prefix '$prefix', got: $errorText", errorText.startsWith(prefix))
        assertTrue("expected closing paren, got: $errorText", errorText.endsWith(")"))
        val detail = errorText.removePrefix(prefix).removeSuffix(")")
        assertEquals(500, detail.length)
        assertTrue("truncated detail must end with ellipsis: $detail", detail.endsWith("…"))
        assertEquals("java.lang.IllegalStateException", obj.getAsJsonObject("details").get("exception").asString)
    }

    @Test
    fun cancellationIsRethrownByToolFailurePolicy() {
        try {
            ops.toolFailureForTest("running test tool", CancellationException("cancelled"))
            fail("Expected cancellation to be rethrown")
        } catch (_: CancellationException) {
        }
    }

    /** Minimal [NodeReportItem]: [problemSummary] keys problems by node, never reading `item.node`. */
    private class StubProblemItem(
        private val status: MessageStatus,
        private val text: String,
        private val target: MessageTarget = NodeMessageTarget(),
        private val fixes: Collection<QuickFixBase> = emptyList(),
    ) : NodeReportItem, QuickFixReportItem {
        override fun getNode(): SNodeReference =
            throw UnsupportedOperationException("problemCounts must key problems by node, not read item.node")
        override fun getMessage(): String = text
        override fun getSeverity(): MessageStatus = status
        override fun getMessageTarget(): MessageTarget = target
        override fun getIssueKind(): IssueKindReportItem.ItemKind? = null
        override fun getQuickFix(): Collection<QuickFixBase> = fixes
        override fun getIdFlavours(): Set<FlavouredItem.ReportItemFlavour<*, *>> =
            if (fixes.isEmpty()) emptySet() else setOf(QuickFixReportItem.FLAVOUR_QUICKFIX)
    }

    /** Minimal model-level [ModelReportItem] that is not a [NodeReportItem]. */
    private class StubModelProblemItem(
        private val status: MessageStatus,
        private val text: String,
    ) : ModelReportItem {
        override fun getModel(): SModelReference = throw UnsupportedOperationException("modelProblemSummary must not read item.model")
        override fun getMessage(): String = text
        override fun getSeverity(): MessageStatus = status
        override fun getIssueKind(): IssueKindReportItem.ItemKind? = null
        override fun getIdFlavours(): Set<FlavouredItem.ReportItemFlavour<*, *>> = emptySet()
    }

    /** A model-level item that is also a [NodeReportItem], as a model check reports for a node of the model. */
    private class StubNodeModelProblemItem(
        private val node: SNode,
        private val status: MessageStatus,
        private val text: String,
    ) : ModelReportItem, NodeReportItem {
        override fun getModel(): SModelReference = throw UnsupportedOperationException("modelProblemSummary must not read item.model")
        override fun getNode(): SNodeReference = node.reference
        override fun getMessage(): String = text
        override fun getSeverity(): MessageStatus = status
        override fun getIssueKind(): IssueKindReportItem.ItemKind? = null
        override fun getIdFlavours(): Set<FlavouredItem.ReportItemFlavour<*, *>> = emptySet()
    }

    /** A detached parent with id [parentId] and [count] children with the following ids, in child order. */
    private fun nodeWithChildren(parentId: Long, count: Int): Pair<SNode, List<SNode>> {
        val parent = jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also { it.setId(SNodeId.Regular(parentId)) }
        val children = (1..count).map { i ->
            jetbrains.mps.smodel.SNode(TestConcept(emptyList())).also {
                it.setId(SNodeId.Regular(parentId + i))
                parent.addChild(MetaAdapterFactory.getContainmentLink(0L, 1L, 1L, 1L, "child"), it)
            }
        }
        return parent to children
    }

    // Four separate object expressions, not one factory: a non-adapter fix's id is its class name,
    // so the D118 cap and first-node tests need four distinct classes.
    private val FIX_A: QuickFixBase = object : QuickFixBase {
        override fun isExecutedImmediately(): Boolean = false
        override fun isAlive(repository: org.jetbrains.mps.openapi.module.SRepository): Boolean = true
        override fun execute(repository: org.jetbrains.mps.openapi.module.SRepository) {}
    }
    private val FIX_B: QuickFixBase = object : QuickFixBase {
        override fun isExecutedImmediately(): Boolean = false
        override fun isAlive(repository: org.jetbrains.mps.openapi.module.SRepository): Boolean = true
        override fun execute(repository: org.jetbrains.mps.openapi.module.SRepository) {}
    }
    private val FIX_C: QuickFixBase = object : QuickFixBase {
        override fun isExecutedImmediately(): Boolean = false
        override fun isAlive(repository: org.jetbrains.mps.openapi.module.SRepository): Boolean = true
        override fun execute(repository: org.jetbrains.mps.openapi.module.SRepository) {}
    }
    private val FIX_D: QuickFixBase = object : QuickFixBase {
        override fun isExecutedImmediately(): Boolean = false
        override fun isAlive(repository: org.jetbrains.mps.openapi.module.SRepository): Boolean = true
        override fun execute(repository: org.jetbrains.mps.openapi.module.SRepository) {}
    }

    private fun stubNodeReportItem(
        @Suppress("UNUSED_PARAMETER") node: SNode,
        severity: MessageStatus,
        message: String = "stub problem",
        target: MessageTarget = NodeMessageTarget(),
        quickFixes: Collection<QuickFixBase> = emptyList(),
    ): NodeReportItem = StubProblemItem(severity, message, target, quickFixes)

    private class TestConcept(
        private val properties: Collection<SProperty>,
        /** Counts as a subconcept of `INamedConcept`, so `SNode.getName()` reads the stored name (D126). */
        private val named: Boolean = false,
    ) : SConceptAdapter("test.lang.structure.TestConcept") {
        private val conceptId = SConceptId(MetaIdFactory.langId(UUID(0L, 1L)), 1L)

        override fun getConceptDescriptor() = null

        override fun getLanguage(): SLanguage = TestLanguage

        override fun getQualifiedName(): String = "test.lang.structure.TestConcept"

        override fun findInModel(structureModel: SModel?) = null

        override fun getProperties(): Collection<SProperty> = properties

        override fun getReferenceLinks(): Collection<SReferenceLink> = emptyList()

        override fun getContainmentLinks(): Collection<SContainmentLink> = emptyList()

        override fun getSuperConcept() = null

        override fun getSuperInterfaces(): Iterable<SInterfaceConcept> = emptyList()

        override fun isRootable() = true

        override fun isSubConceptOf(anotherConcept: SAbstractConcept?) =
            anotherConcept === this || (named && anotherConcept == jetbrains.mps.smodel.SNodeUtil.concept_INamedConcept)

        override fun isSubConceptOfSpecial(
            thisDescriptor: ConceptDescriptor,
            anotherDescriptor: ConceptDescriptor,
            anotherConcept: SAbstractConcept,
        ) = false

        override fun serialize(): String = "c:${conceptId.serialize()}(test.lang.structure.TestConcept)"
    }

    private class TestEnumProperty : SProperty {
        private val enumType = TestEnumeration()

        override fun getName(): String = "enumProp"

        override fun getOwner(): SAbstractConcept = TestConcept(emptyList())

        override fun isValid(): Boolean = true

        override fun getType(): SDataType = enumType

        override fun isValid(string: String?): Boolean = string == "DEFAULT" || string == "OTHER"

        override fun getSourceNode(): SNodeReference? = null

        override fun isTransient(): Boolean = false
    }

    private class TestEnumeration : SEnumeration {
        override fun getName(): String = "TestEnum"

        override fun getLiteral(name: String?): SEnumerationLiteral? = getLiterals().firstOrNull { it.name == name }

        override fun fromString(string: String?): Any? = when (string) {
            "DEFAULT" -> TestEnumLiteral("DEFAULT")
            "OTHER" -> TestEnumLiteral("OTHER")
            else -> SType.NOT_A_VALUE
        }

        override fun toString(value: Any?): String? = null

        override fun isInstanceOf(value: Any?): Boolean = value is TestEnumLiteral

        override fun getLiterals(): MutableList<out SEnumerationLiteral> = mutableListOf(TestEnumLiteral("DEFAULT"), TestEnumLiteral("OTHER"))

        override fun getDefault(): SEnumerationLiteral = TestEnumLiteral("DEFAULT")

        override fun getSourceNode(): SNodeReference? = null
    }

    private class TestNullableEnumProperty : SProperty {
        private val enumType = TestNullableEnumeration()

        override fun getName(): String = "nullableEnumProp"

        override fun getOwner(): SAbstractConcept = TestConcept(emptyList())

        override fun isValid(): Boolean = true

        override fun getType(): SDataType = enumType

        override fun isValid(string: String?): Boolean = string == "OPT_A" || string == "OPT_B"

        override fun getSourceNode(): SNodeReference? = null

        override fun isTransient(): Boolean = false
    }

    private class TestNullableEnumeration : SEnumeration {
        override fun getName(): String = "TestNullableEnum"

        override fun getLiteral(name: String?): SEnumerationLiteral? = getLiterals().firstOrNull { it.name == name }

        override fun fromString(string: String?): Any? = when (string) {
            "OPT_A" -> TestEnumLiteral("OPT_A")
            "OPT_B" -> TestEnumLiteral("OPT_B")
            else -> SType.NOT_A_VALUE
        }

        override fun toString(value: Any?): String? = null

        override fun isInstanceOf(value: Any?): Boolean = value is TestEnumLiteral

        override fun getLiterals(): MutableList<out SEnumerationLiteral> =
            mutableListOf(TestEnumLiteral("OPT_A"), TestEnumLiteral("OPT_B"))

        override fun getDefault(): SEnumerationLiteral? = null

        override fun getSourceNode(): SNodeReference? = null
    }

    private class TestPresentationEnumProperty : SProperty {
        private val enumType = TestPresentationEnumeration()

        override fun getName(): String = "presEnumProp"

        override fun getOwner(): SAbstractConcept = TestConcept(emptyList())

        override fun isValid(): Boolean = true

        override fun getType(): SDataType = enumType

        override fun isValid(string: String?): Boolean = true

        override fun getSourceNode(): SNodeReference? = null

        override fun isTransient(): Boolean = false
    }

    private class TestPresentationEnumeration : SEnumeration {
        override fun getName(): String = "TestPresEnum"

        override fun getLiteral(name: String?): SEnumerationLiteral? = getLiterals().firstOrNull { it.name == name }

        override fun fromString(string: String?): Any? = SType.NOT_A_VALUE

        override fun toString(value: Any?): String? = (value as? TestPresentationLiteral)?.presentation

        override fun isInstanceOf(value: Any?): Boolean = value is TestPresentationLiteral

        override fun getLiterals(): MutableList<out SEnumerationLiteral> = mutableListOf(
            TestPresentationLiteral("RED_APPLE", "Red Apple"),
            TestPresentationLiteral("GREEN_PEAR", "Green Pear")
        )

        override fun getDefault(): SEnumerationLiteral = TestPresentationLiteral("RED_APPLE", "Red Apple")

        override fun getSourceNode(): SNodeReference? = null
    }

    private data class TestPresentationLiteral(
        private val literalName: String,
        private val literalPresentation: String,
    ) : SEnumerationLiteral {
        override fun getName(): String = literalName

        override fun getPresentation(): String = literalPresentation

        override fun getOrdinal(): Int = if (literalName == "RED_APPLE") 0 else 1

        override fun getSourceNode(): SNodeReference? = null

        override fun getEnumeration(): SEnumeration = TestPresentationEnumeration()
    }

    /**
     * Mimics [jetbrains.mps.smodel.adapter.structure.types.SEnumerationAdapter.toString]:
     * default members serialize as null; non-default members as `<encodedId>/<name>`.
     */
    private class TestEncodedEnumProperty : SProperty {
        private val enumType = TestEncodedEnumeration()

        override fun getName(): String = "unit"

        override fun getOwner(): SAbstractConcept = TestConcept(emptyList())

        override fun isValid(): Boolean = true

        override fun getType(): SDataType = enumType

        override fun isValid(string: String?): Boolean = string == "PIECE" || string == "ML"

        override fun getSourceNode(): SNodeReference? = null

        override fun isTransient(): Boolean = false
    }

    private class TestEncodedEnumeration : SEnumeration {
        override fun getName(): String = "Unit"

        override fun getLiteral(name: String?): SEnumerationLiteral? = getLiterals().firstOrNull { it.name == name }

        override fun fromString(string: String?): Any? = when (string) {
            "PIECE" -> TestEncodedEnumLiteral("PIECE")
            "ML" -> TestEncodedEnumLiteral("ML")
            else -> SType.NOT_A_VALUE
        }

        override fun toString(value: Any?): String? {
            val literal = value as? TestEncodedEnumLiteral ?: return null
            if (literal.name == "PIECE") return null
            return "WtZI0zlAtJ/${literal.name}"
        }

        override fun isInstanceOf(value: Any?): Boolean = value is TestEncodedEnumLiteral

        override fun getLiterals(): MutableList<out SEnumerationLiteral> =
            mutableListOf(TestEncodedEnumLiteral("PIECE"), TestEncodedEnumLiteral("ML"))

        override fun getDefault(): SEnumerationLiteral = TestEncodedEnumLiteral("PIECE")

        override fun getSourceNode(): SNodeReference? = null
    }

    private data class TestEncodedEnumLiteral(private val literalName: String) : SEnumerationLiteral {
        override fun getName(): String = literalName

        override fun getPresentation(): String = literalName

        override fun getOrdinal(): Int = if (literalName == "PIECE") 0 else 1

        override fun getSourceNode(): SNodeReference? = null

        override fun getEnumeration(): SEnumeration = TestEncodedEnumeration()
    }

    private class TestStringProperty(private val propName: String = "stringProp") : SProperty {
        override fun getName(): String = propName

        override fun getOwner(): SAbstractConcept = TestConcept(emptyList())

        override fun isValid(): Boolean = true

        override fun getType(): SDataType = jetbrains.mps.smodel.adapter.structure.types.SPrimitiveTypes.STRING

        override fun isValid(string: String?): Boolean = true

        override fun getSourceNode(): SNodeReference? = null

        override fun isTransient(): Boolean = false
    }

    private class TestInvalidProperty(private val propName: String) : SProperty {
        override fun getName(): String = propName

        override fun getOwner(): SAbstractConcept = TestConcept(emptyList())

        override fun isValid(): Boolean = true

        override fun getType(): SDataType = jetbrains.mps.smodel.adapter.structure.types.SPrimitiveTypes.STRING

        override fun isValid(string: String?): Boolean = false

        override fun getSourceNode(): SNodeReference? = null

        override fun isTransient(): Boolean = false
    }

    private data class TestEnumLiteral(private val literalName: String) : SEnumerationLiteral {
        override fun getName(): String = literalName

        override fun getPresentation(): String = literalName

        override fun getOrdinal(): Int = if (literalName == "DEFAULT") 0 else 1

        override fun getSourceNode(): SNodeReference? = null

        override fun getEnumeration(): SEnumeration = TestEnumeration()
    }

    private class TestSNodeAccessUtil : SNodeAccessUtil() {
        private val values = WeakHashMap<SNode, MutableMap<SProperty, Any?>>()

        fun globalInstance(): SNodeAccessUtil? = myInstance

        fun setRawProperty(node: SNode, property: SProperty, value: Any?) {
            values.computeIfAbsent(node) { linkedMapOf() }[property] = value
        }

        override fun hasPropertyImpl(node: SNode, property: SProperty): Boolean = values[node]?.containsKey(property) == true

        override fun getPropertyValueImpl(node: SNode, property: SProperty): Any? = values[node]?.get(property)

        override fun getPropertyImpl(node: SNode, property: SProperty): String? =
            getPropertyValueImpl(node, property)?.let { property.type.toString(it) }

        override fun setPropertyValueImpl(node: SNode, property: SProperty, propertyValue: Any?) {
            setRawProperty(node, property, propertyValue)
        }

        override fun setPropertyImpl(node: SNode, property: SProperty, propertyValue: String?) {
            setRawProperty(node, property, property.type.fromString(propertyValue))
        }

        override fun setPropertyImpl(node: SNode, propertyName: String, propertyValue: String?) {
            throw UnsupportedOperationException()
        }

        override fun setReferenceTargetImpl(node: SNode, referenceLink: SReferenceLink, target: SNode?) {
            throw UnsupportedOperationException()
        }

        override fun setReferenceTargetImpl(node: SNode, role: String, target: SNode?) {
            throw UnsupportedOperationException()
        }

        override fun setReferenceImpl(node: SNode, referenceLink: SReferenceLink, reference: SReference?) {
            throw UnsupportedOperationException()
        }

        override fun setAssociationImpl(node: SNode, referenceLink: SReferenceLink, target: SNodeReference?) {
            throw UnsupportedOperationException()
        }
    }

    private fun emptyRepository(): org.jetbrains.mps.openapi.module.SRepository = proxyWithDefaults {
        when (it) {
            "getModules" -> emptyList<Any>()
            else -> null
        }
    }

    private fun stubNodeReference(tag: String): SNodeReference = proxyWithDefaults {
        when (it) {
            "toString" -> "stubNodeReference($tag)"
            else -> null
        }
    }

    private fun stubConcept(name: String): SConcept = proxyWithDefaults {
        when (it) {
            "getName" -> name
            else -> null
        }
    }

    private fun stubAttributeNode(conceptName: String): SNode {
        val concept = stubConcept(conceptName)
        val reference = stubNodeReference(conceptName)
        return proxyWithDefaults {
            when (it) {
                "getConcept" -> concept
                "getReference" -> reference
                else -> null
            }
        }
    }

    private fun stubFeature(valid: Boolean): SConceptFeature = proxyWithDefaults {
        when (it) {
            "isValid" -> valid
            "getName" -> "stubFeature"
            else -> null
        }
    }

    private fun stubRootNode(name: String, reference: SNodeReference): SNode = proxyWithDefaults {
        when (it) {
            "getName" -> name
            "getReference" -> reference
            else -> null
        }
    }

    private fun modelWithRoots(longName: String, roots: List<SNode>): SModel {
        val modelName = org.jetbrains.mps.openapi.model.SModelName(longName)
        return proxyWithDefaults {
            when (it) {
                "getName" -> modelName
                "getRootNodes" -> roots
                else -> null
            }
        }
    }

    private fun moduleWithModels(models: List<SModel>): org.jetbrains.mps.openapi.module.SModule = proxyWithDefaults {
        when (it) {
            "getModels" -> models
            else -> null
        }
    }

    private fun repositoryWithModules(modules: List<org.jetbrains.mps.openapi.module.SModule>): org.jetbrains.mps.openapi.module.SRepository = proxyWithDefaults {
        when (it) {
            "getModules" -> modules
            else -> null
        }
    }

    private fun modelWithRepository(repository: org.jetbrains.mps.openapi.module.SRepository): SModel = proxyWithDefaults {
        when (it) {
            "getRepository" -> repository
            else -> null
        }
    }

    private fun firstRegularFileOutside(vararg roots: File): File? {
        val outside = File(System.getProperty("user.dir")).canonicalFile.listFiles()?.firstOrNull { it.isFile } ?: return null
        val canonical = outside.canonicalFile
        for (root in roots) {
            val dir = try {
                if (!root.exists()) continue
                root.canonicalFile
            } catch (_: Exception) {
                continue
            }
            if (canonical.path == dir.path || canonical.path.startsWith(dir.path + File.separator)) {
                return null
            }
        }
        return canonical
    }

    private fun assertSchemaFailure(expectedMessage: String, block: () -> Unit) {
        try {
            block()
            fail("Expected schema validation failure")
        } catch (e: IllegalArgumentException) {
            assertEquals(expectedMessage, e.message)
        }
    }

    private fun parseStructureConceptSpecsForTest(json: String, sourceName: String): Any? =
        invokeSchemaFunction("parseStructureConceptSpecs", arrayOf(String::class.java, String::class.java), json, sourceName)

    private fun parseJavaParseInsertRequestForTest(parameters: String): Any? =
        invokeSchemaFunction("parseJavaParseInsertRequest", arrayOf(String::class.java), parameters)

    private fun invokeSchemaFunction(name: String, parameterTypes: Array<Class<*>>, vararg args: Any?): Any? {
        try {
            return Class.forName("jetbrains.mps.agents.mcp.tools.common.McpToolInputSchemasKt")
                .getMethod(name, *parameterTypes)
                .invoke(null, *args)
        } catch (e: InvocationTargetException) {
            val cause = e.cause
            if (cause is RuntimeException) {
                throw cause
            }
            throw e
        }
    }

    @Suppress("UNCHECKED_CAST")
    private inline fun <reified T> proxyWithDefaults(crossinline valueByMethodName: (String) -> Any?): T {
        return Proxy.newProxyInstance(T::class.java.classLoader, arrayOf(T::class.java)) { proxy, method, args ->
            when (method.name) {
                "equals" -> proxy === args?.firstOrNull()
                "hashCode" -> System.identityHashCode(proxy)
                "toString" -> "${T::class.java.simpleName}Proxy"
                else -> valueByMethodName(method.name) ?: defaultValue(method.returnType)
            }
        } as T
    }

    private fun defaultValue(returnType: Class<*>): Any? = when (returnType) {
        java.lang.Boolean.TYPE -> false
        java.lang.Byte.TYPE -> 0.toByte()
        java.lang.Short.TYPE -> 0.toShort()
        java.lang.Integer.TYPE -> 0
        java.lang.Long.TYPE -> 0L
        java.lang.Float.TYPE -> 0f
        java.lang.Double.TYPE -> 0.0
        java.lang.Character.TYPE -> 0.toChar()
        java.lang.Void.TYPE -> null
        else -> null
    }
}
