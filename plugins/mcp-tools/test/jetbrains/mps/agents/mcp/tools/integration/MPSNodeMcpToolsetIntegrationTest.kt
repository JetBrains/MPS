package jetbrains.mps.agents.mcp.tools.integration

import jetbrains.mps.agents.mcp.tools.*
import jetbrains.mps.agents.mcp.tools.common.*

import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import jetbrains.mps.extapi.persistence.FileDataSource
import jetbrains.mps.project.MPSProject
import jetbrains.mps.smodel.StaticReference
import org.jetbrains.mps.openapi.language.SAbstractConcept
import org.jetbrains.mps.openapi.model.SModel
import org.jetbrains.mps.openapi.model.SModelReference
import org.jetbrains.mps.openapi.model.SNode
import org.jetbrains.mps.openapi.model.SReference
import org.jetbrains.mps.openapi.module.FindUsagesFacade
import org.jetbrains.mps.openapi.module.SearchScope
import org.jetbrains.mps.openapi.persistence.PersistenceFacade
import org.jetbrains.mps.openapi.util.ProgressMonitor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlinx.serialization.json.JsonNull as McpJsonNull
import kotlinx.serialization.json.JsonPrimitive as McpJsonPrimitive

/**
 * End-to-end integration tests for [MPSNodeMcpToolset].
 *
 * Covers:
 *  - `mps_mcp_query_nodes(FIND_USAGES)`: a `Base`/`Derived` concept pair routed through
 *    the structure toolset so the `extends` reference is wired by the same code paths users
 *    hit at runtime; we then ask find-usages for `Base` and assert that `Derived` shows up.
 *  - `mps_mcp_query_nodes(FIND_INSTANCES)`: the canonical home of instance search (moved here
 *    from the structure toolset), including the `propertyFilter` narrowing.
 */
class MPSNodeMcpToolsetIntegrationTest : McpIntegrationTestBase() {

    @Test
    fun `update_node ADD CHILD refuses a blueprint of an unbuilt language before checking assignability`() {
        // The parent is a built ConceptDeclaration; the child's concept is declared only in the never-built
        // fixture language, so its fail-safe adapter would otherwise fail the role's assignability check.
        val parentRef = createConceptRoot("AddChildParent${System.nanoTime()}")
        val childConcept = "UnbuiltChild${System.nanoTime()}"
        createConceptRoot(childConcept, propertiesJson = """[{"name":"initial","type":"string"}]""")
        val childJson = """{ "concept": "${language.moduleName}.structure.$childConcept", "properties": [ { "name": "initial", "value": "x" } ] }"""
        val childrenBefore = readOnRepo { resolveNodeRef(parentRef).children.count() }

        for (dryRun in listOf(true, false)) {
            val response = runTool(MPSNodeMcpToolset()) {
                it.mps_mcp_update_node(
                    "ADD", "CHILD", nodeReference = parentRef, childRole = "propertyDeclaration",
                    childJson = JsonOrText(childJson), dryRun = dryRun,
                )
            }
            // The code alone rules out the assignability failure (INVALID_REFERENCE) the fail-safe adapter produced.
            expectLanguageNotBuilt(response, language)
        }
        assertEquals("a refused ADD CHILD must not add a child", childrenBefore, readOnRepo { resolveNodeRef(parentRef).children.count() })
    }

    @Test
    fun `find-usages with null scope defaults to editable and returns the usage`() {
        val createParams = """
            {
              "structureModelRef": "$structureModelRef",
              "conceptsJson": [
                { "name": "Base" },
                { "name": "Derived", "extends": "Base" }
              ]
            }
        """.trimIndent()

        val createResponse = runTool { toolset ->
            toolset.mps_mcp_alter_structure(MPSStructureAlterOperation.CREATE_CONCEPTS, createParams)
        }
        assertOk(createResponse)
        waitForSmartMode()

        val baseRef = readOnRepo {
            val base = structureModel.rootNodes.single { it.name == "Base" }
            PersistenceFacade.getInstance().asString(base.reference)
        }

        val findParams = """
            {
              "nodeReference": "$baseRef",
              "scope": null
            }
        """.trimIndent()

        val findResponse = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(MPSQueryOperation.FIND_USAGES, findParams)
        }

        val obj = JsonParser.parseString(findResponse).asJsonObject
        assertTrue("expected ok envelope: $findResponse", obj.get("ok").asBoolean)
        val data = obj.get("data")
        assertNotNull("ok envelope must carry data: $findResponse", data)
        // The envelope wraps a JSON-array string in `data` (okJson(String)). Parse it.
        val rawData = if (data.isJsonPrimitive) data.asString else data.toString()
        val results = JsonParser.parseString(rawData).asJsonArray
        val resultNames = results.map { it.asJsonObject.get("name").asString }.toSet()
        assertEquals(
            "find-usages on Base in this fixture should report exactly the Derived subconcept; got=$resultNames",
            setOf("Derived"),
            resultNames
        )
    }

    @Test
    fun `find-instances scoped to one model returns the nodes of the concept`() {
        createAlphaBetaGamma()

        val findParams = """
            {
              "conceptRef": "jetbrains.mps.lang.structure.structure.ConceptDeclaration",
              "scope": "models",
              "models": [ "$structureModelRef" ]
            }
        """.trimIndent()

        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(MPSQueryOperation.FIND_INSTANCES, findParams)
        }

        assertEquals(
            "find-instances scoped to the test structure model should return exactly the three new concepts",
            setOf("Alpha", "Beta", "Gamma"),
            parseResultNames(response)
        )
    }

    @Test
    fun `find-instances with propertyFilter returns only nodes whose property matches`() {
        createAlphaBetaGamma()

        val findParams = """
            {
              "conceptRef": "jetbrains.mps.lang.structure.structure.ConceptDeclaration",
              "scope": "models",
              "models": [ "$structureModelRef" ],
              "propertyFilter": { "name": "name", "value": "Beta" }
            }
        """.trimIndent()

        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(MPSQueryOperation.FIND_INSTANCES, findParams)
        }

        assertEquals(
            "propertyFilter name=Beta should narrow the result to the single matching concept",
            setOf("Beta"),
            parseResultNames(response)
        )
    }

    @Test
    fun `find-instances null scope matches omitted and explicit editable by node identity`() {
        val uniqueName = "ScopeDefault_${System.nanoTime()}"
        val createParams = """
            {
              "structureModelRef": "$structureModelRef",
              "conceptsJson": [ { "name": "$uniqueName" } ]
            }
        """.trimIndent()
        assertOk(runTool { it.mps_mcp_alter_structure(MPSStructureAlterOperation.CREATE_CONCEPTS, createParams) })
        waitForSmartMode()
        val createdRef = readOnRepo {
            val created = structureModel.rootNodes.single { it.name == uniqueName }
            PersistenceFacade.getInstance().asString(created.reference)
        }

        val variants = listOf(
            "omitted" to JsonObject(),
            "null" to JsonObject().apply { add("scope", JsonNull.INSTANCE) },
            "editable" to JsonObject().apply { addProperty("scope", "editable") },
        )
        for ((label, params) in variants) {
            params.addProperty("conceptRef", "jetbrains.mps.lang.structure.structure.ConceptDeclaration")
            params.add("propertyFilter", JsonObject().apply {
                addProperty("name", "name")
                addProperty("value", uniqueName)
            })
            val response = runTool(MPSNodeMcpToolset()) {
                it.mps_mcp_query_nodes(MPSQueryOperation.FIND_INSTANCES, params.toString())
            }
            assertEquals(
                "$label scope must select exactly the created node",
                setOf(createdRef),
                parseResultReferences(response),
            )
        }
    }

    @Test
    fun `required string null follows the existing missing-parameter path`() {
        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(MPSQueryOperation.GET_PARENT, """{"nodeReference":null}""")
        }
        val envelope = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", envelope.get("ok").asBoolean)
        assertEquals(
            "nodeReference is required in 'parameters' for GET_PARENT. " +
                "Retry with nodeReference set to the reference of the node to inspect.",
            envelope.get("error").asString,
        )
    }

    @Test
    fun `non-null string coercion and failure envelopes remain compatible`() {
        for (nodeReference in listOf("42", "[42]")) {
            val response = runTool(MPSNodeMcpToolset()) {
                it.mps_mcp_query_nodes(MPSQueryOperation.GET_PARENT, """{"nodeReference":$nodeReference}""")
            }
            val envelope = JsonParser.parseString(response).asJsonObject
            assertFalse("expected error envelope: $response", envelope.get("ok").asBoolean)
            assertEquals("NOT_FOUND", envelope.get("code").asString)
            assertTrue("coerced reference must remain visible: $response", envelope.get("error").asString.contains("42"))
        }

        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(MPSQueryOperation.GET_PARENT, """{"nodeReference":{}}""")
        }
        val envelope = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", envelope.get("ok").asBoolean)
        assertEquals("INTERNAL_ERROR", envelope.get("code").asString)
    }

    @Test
    fun `find-instances treats an explicit null propertyFilter as no filter`() {
        createAlphaBetaGamma()

        val findParams = """
            {
              "conceptRef": "jetbrains.mps.lang.structure.structure.ConceptDeclaration",
              "scope": "models",
              "models": [ "$structureModelRef" ],
              "propertyFilter": null
            }
        """.trimIndent()

        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(MPSQueryOperation.FIND_INSTANCES, findParams)
        }

        assertEquals(
            "an explicit JSON null propertyFilter must mean 'no filter', not INVALID_REQUEST",
            setOf("Alpha", "Beta", "Gamma"),
            parseResultNames(response)
        )
    }

    @Test
    fun `find-instances rejects a malformed propertyFilter`() {
        val findParams = """
            {
              "conceptRef": "jetbrains.mps.lang.structure.structure.ConceptDeclaration",
              "propertyFilter": { "name": "name" }
            }
        """.trimIndent()

        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(MPSQueryOperation.FIND_INSTANCES, findParams)
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("propertyFilter without 'value' must be rejected: $response", obj.get("ok").asBoolean)
    }

    @Test
    fun `find-instances rejects a partially resolved model scope`() {
        val findParams = """
            {
              "conceptRef": "jetbrains.mps.lang.structure.structure.ConceptDeclaration",
              "scope": "models",
              "models": [ "$structureModelRef", "definitely.missing.model" ]
            }
        """.trimIndent()

        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(MPSQueryOperation.FIND_INSTANCES, findParams)
        }
        assertInvalidRequest(response, "models", "definitely.missing.model")
    }

    @Test
    fun `find-usages rejects a partially resolved module scope`() {
        val targetRef = createConceptRoot("PartialUsageTarget")
        val moduleRef = readOnRepo { PersistenceFacade.getInstance().asString(language.moduleReference) }
        val findParams = """
            {
              "nodeReference": "$targetRef",
              "scope": "modules",
              "modules": [ "$moduleRef", "definitely.missing.module" ]
            }
        """.trimIndent()

        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(MPSQueryOperation.FIND_USAGES, findParams)
        }
        assertInvalidRequest(response, "modules", "definitely.missing.module")
    }

    @Test
    fun `scope validation errors do not escape the background read action`() {
        val rootRef = createConceptRoot("ScopeLogTarget")
        val conceptReference = readOnRepo {
            val facade = PersistenceFacade.getInstance()
            val root = facade.createNodeReference(rootRef).resolve(myProject.repository)
                ?: error("test root did not resolve")
            facade.asString(root.concept)
        }
        val malformedParams = listOf(
            """
                {
                  "conceptRef": "jetbrains.mps.lang.structure.structure.ConceptDeclaration",
                  "scope": "models",
                  "models": { "ref": "$structureModelRef" }
                }
            """.trimIndent() to "models",
            """
                {
                  "conceptRef": "jetbrains.mps.lang.structure.structure.ConceptDeclaration",
                  "scope": "roots",
                  "roots": [ "$conceptReference" ]
                }
            """.trimIndent() to "roots",
        )

        for ((params, expectedParameter) in malformedParams) {
            val (response, messages) = captureLogMessages {
                runTool(MPSNodeMcpToolset()) {
                    it.mps_mcp_query_nodes(MPSQueryOperation.FIND_INSTANCES, params)
                }
            }
            assertInvalidRequest(response, expectedParameter)
            assertTrue(
                "scope validation must not log an action-dispatch failure: $messages",
                messages.none { it.contains("Action dispatch failed") || it.contains("Unexpected failure in MCP tool") },
            )
        }
    }

    /** Three fresh ConceptDeclaration roots in the test's structure model. */
    private fun createAlphaBetaGamma() {
        val createParams = """
            {
              "structureModelRef": "$structureModelRef",
              "conceptsJson": [
                { "name": "Alpha" },
                { "name": "Beta" },
                { "name": "Gamma" }
              ]
            }
        """.trimIndent()
        assertOk(runTool { it.mps_mcp_alter_structure(MPSStructureAlterOperation.CREATE_CONCEPTS, createParams) })
        waitForSmartMode()
    }

    /** Parses an ok envelope whose `data` is a JSON-array string and returns the result names. */
    private fun parseResultNames(response: String): Set<String> {
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
        val data = obj.get("data")
        val rawData = if (data.isJsonPrimitive) data.asString else data.toString()
        return JsonParser.parseString(rawData).asJsonArray.map { it.asJsonObject.get("name").asString }.toSet()
    }

    /** Parses an ok envelope whose `data` is a JSON-array string and returns the result references. */
    private fun parseResultReferences(response: String): Set<String> {
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
        val data = obj.get("data")
        val rawData = if (data.isJsonPrimitive) data.asString else data.toString()
        return JsonParser.parseString(rawData).asJsonArray
            .map { it.asJsonObject.get("reference").asString }
            .toSet()
    }

    private fun assertInvalidRequest(response: String, vararg expectedText: String) {
        val envelope = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", envelope.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", envelope.get("code").asString)
        val error = envelope.get("error").asString
        for (text in expectedText) {
            assertTrue("error must name '$text': $response", error.contains(text))
        }
        assertFalse("scope errors must not return warnings: $response", envelope.has("warnings"))
    }

    // ── FIND_INSTANCES `conceptRefs` + `detail:"count"` (study remedy M1) ───────────────────
    //
    // The counting fixture leans on the structure language's own concept hierarchy so that the
    // requested set genuinely overlaps: `ConceptDeclaration` and `InterfaceConceptDeclaration`
    // are both subconcepts of the abstract `AbstractConceptDeclaration`. A wrong count cannot be
    // detected by anything downstream, so each test below pins one specific way of getting it
    // wrong rather than just the happy path.

    @Test
    fun `find-instances count reports one row per requested concept in input order`() {
        createCountFixture()

        val response = countResponse(
            """[ "$INTERFACE_CONCEPT_DECL", "$CONCEPT_DECL", "$ENUMERATION_DECL" ]"""
        )

        assertEquals(
            "rows must mirror the request, including a zero row for a concept with no instances",
            listOf(INTERFACE_CONCEPT_DECL to 1, CONCEPT_DECL to 3, ENUMERATION_DECL to 0),
            countRows(response),
        )
        for (row in parseDataArray(response)) {
            assertTrue(
                "every row must carry the concept's persistent reference: $row",
                row.asJsonObject.get("conceptReference").asString.startsWith("c:"),
            )
        }
    }

    @Test
    fun `find-instances count counts a subconcept instance for its requested superconcept`() {
        createCountFixture()

        val rows = countRows(
            countResponse("""[ "$CONCEPT_DECL", "$ABSTRACT_CONCEPT_DECL", "$INTERFACE_CONCEPT_DECL" ]""")
        )

        // The fixture holds 4 declaration roots: Alpha/Beta/Gamma plus the IMarker interface.
        // AbstractConceptDeclaration has no direct instances, so its 4 are entirely subconcept
        // instances — and the rows sum to 8 over 4 distinct nodes, which is the documented overlap.
        assertEquals(
            listOf(CONCEPT_DECL to 3, ABSTRACT_CONCEPT_DECL to 4, INTERFACE_CONCEPT_DECL to 1),
            rows,
        )
        assertEquals("overlapping rows must not be expected to sum to a node total", 8, rows.sumOf { it.second })
    }

    @Test
    fun `find-instances count agrees with the node list of the same query`() {
        createCountFixture()

        for (conceptRef in listOf(CONCEPT_DECL, ABSTRACT_CONCEPT_DECL, INTERFACE_CONCEPT_DECL)) {
            val nodes = parseResultReferences(
                runTool(MPSNodeMcpToolset()) {
                    it.mps_mcp_query_nodes(MPSQueryOperation.FIND_INSTANCES, findParams(""""$conceptRef""""))
                }
            )
            assertEquals(
                "the count of '$conceptRef' must equal the number of nodes the same query returns",
                nodes.size,
                countRows(countResponse(""""$conceptRef"""")).single().second,
            )
        }
    }

    @Test
    fun `find-instances count with exact excludes subconcept instances`() {
        createCountFixture()

        assertEquals(
            "exact:true must drop the subconcept instances an abstract concept has no others of",
            listOf(ABSTRACT_CONCEPT_DECL to 0, CONCEPT_DECL to 3),
            countRows(countResponse("""[ "$ABSTRACT_CONCEPT_DECL", "$CONCEPT_DECL" ]""", extra = ""","exact": true""")),
        )
        assertEquals(
            "exact:false is the default and keeps them",
            listOf(ABSTRACT_CONCEPT_DECL to 4, CONCEPT_DECL to 3),
            countRows(countResponse("""[ "$ABSTRACT_CONCEPT_DECL", "$CONCEPT_DECL" ]""")),
        )
    }

    @Test
    fun `find-instances count keeps subconcept instances when the index lags behind the model`() {
        createCountFixture()

        // A saved model whose index entry has not caught up yet is claimed by the index participant
        // but yields no hit, so the tool's direct-walk fallback answers instead. That fallback must
        // honour exact:false just like the facade: here it used to report only the requested
        // concepts' exact instances, so AbstractConceptDeclaration counted the three
        // ConceptDeclarations and lost IMarker.
        val rows = IndexLaggingFindUsagesFacade().use {
            countRows(countResponse("""[ "$ABSTRACT_CONCEPT_DECL", "$CONCEPT_DECL" ]"""))
        }
        assertEquals(listOf(ABSTRACT_CONCEPT_DECL to 4, CONCEPT_DECL to 3), rows)

        val exactRows = IndexLaggingFindUsagesFacade().use {
            countRows(countResponse("""[ "$ABSTRACT_CONCEPT_DECL", "$CONCEPT_DECL" ]""", extra = ""","exact": true"""))
        }
        assertEquals(listOf(ABSTRACT_CONCEPT_DECL to 0, CONCEPT_DECL to 3), exactRows)
    }

    /** Stands in for an index that has not caught up with the model yet: every search finds nothing. */
    private class IndexLaggingFindUsagesFacade : FindUsagesFacade(), AutoCloseable {
        private val previous: FindUsagesFacade? = getInstance()

        init {
            INSTANCE = this
        }

        override fun close() {
            INSTANCE = previous
        }

        @Deprecated("Deprecated in Java")
        override fun findUsages(scope: SearchScope, nodes: Set<SNode>, monitor: ProgressMonitor?): Set<SReference> = emptySet()

        @Deprecated("Deprecated in Java")
        override fun findInstances(
            scope: SearchScope,
            concepts: Set<SAbstractConcept>,
            exact: Boolean,
            monitor: ProgressMonitor?,
        ): Set<SNode> = emptySet()

        @Deprecated("Deprecated in Java")
        override fun findModelUsages(scope: SearchScope, modelReferences: Set<SModelReference>, monitor: ProgressMonitor?): Set<SModel> =
            emptySet()
    }

    @Test
    fun `find-instances count of one concept is unchanged by batching others alongside it`() {
        createCountFixture()

        // Guards Creathe two ways batching could corrupt a count: a node reported once per matching
        // concept being tallied more than once, and one concept's index coverage deciding whether
        // another concept gets the fallback walk.
        val alone = countRows(countResponse(""""$ABSTRACT_CONCEPT_DECL""""))
        val batched = countRows(
            countResponse("""[ "$CONCEPT_DECL", "$ABSTRACT_CONCEPT_DECL", "$ENUMERATION_DECL" ]""")
        )

        assertEquals(listOf(ABSTRACT_CONCEPT_DECL to 4), alone)
        assertEquals(alone.single(), batched.single { it.first == ABSTRACT_CONCEPT_DECL })
    }

    @Test
    fun `find-instances count keeps a row per repeated reference`() {
        createCountFixture()

        assertEquals(
            "a repeated reference keeps its own row and is not counted twice into one",
            listOf(CONCEPT_DECL to 3, CONCEPT_DECL to 3),
            countRows(countResponse("""[ "$CONCEPT_DECL", "$CONCEPT_DECL" ]""")),
        )
    }

    @Test
    fun `find-instances count honours propertyFilter`() {
        createCountFixture()

        assertEquals(
            listOf(CONCEPT_DECL to 1, ABSTRACT_CONCEPT_DECL to 1),
            countRows(
                countResponse(
                    """[ "$CONCEPT_DECL", "$ABSTRACT_CONCEPT_DECL" ]""",
                    extra = ""","propertyFilter": { "name": "name", "value": "Beta" }""",
                )
            ),
        )
    }

    @Test
    fun `find-instances accepts several conceptRefs as the union of their instances`() {
        createCountFixture()

        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                findParams("""[ "$CONCEPT_DECL", "$INTERFACE_CONCEPT_DECL" ]"""),
            )
        }

        assertEquals(setOf("Alpha", "Beta", "Gamma", "IMarker"), parseResultNames(response))
    }

    @Test
    fun `find-instances conceptRefs accepts a single reference as well as an array`() {
        createCountFixture()

        assertEquals(setOf("Alpha", "Beta", "Gamma"), parseResultNames(
            runTool(MPSNodeMcpToolset()) {
                it.mps_mcp_query_nodes(MPSQueryOperation.FIND_INSTANCES, findParams(""""$CONCEPT_DECL""""))
            }
        ))
    }

    @Test
    fun `find-instances rejects conceptRefs together with either singular spelling`() {
        for (singular in listOf("conceptRef", "conceptReference")) {
            val response = runTool(MPSNodeMcpToolset()) {
                it.mps_mcp_query_nodes(
                    MPSQueryOperation.FIND_INSTANCES,
                    """{ "conceptRefs": [ "$CONCEPT_DECL" ], "$singular": "$CONCEPT_DECL" }""",
                )
            }
            assertInvalidRequest(response, "'conceptRefs'", "'$singular'", "Keep 'conceptRefs'")
        }
    }

    @Test
    fun `find-instances names both concept selectors when neither is given`() {
        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(MPSQueryOperation.FIND_INSTANCES, """{ "scope": "editable" }""")
        }
        assertMissingParameterKeys(response, listOf("one of conceptRef/conceptRefs"))
    }

    @Test
    fun `find-instances rejects an empty conceptRefs array`() {
        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(MPSQueryOperation.FIND_INSTANCES, """{ "conceptRefs": [] }""")
        }
        assertInvalidRequest(response, "conceptRefs", "nonempty array")
    }

    @Test
    fun `find-instances rejects detail count together with sampleOnly`() {
        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                """{ "conceptRef": "$CONCEPT_DECL", "detail": "count", "sampleOnly": true }""",
            )
        }
        assertInvalidRequest(response, "sampleOnly")
    }

    @Test
    fun `find-instances rejects an unknown detail value`() {
        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                """{ "conceptRef": "$CONCEPT_DECL", "detail": "counts" }""",
            )
        }
        assertInvalidRequest(response, "Invalid detail 'counts'", "nodes", "count")
    }

    @Test
    fun `find-instances count rejects an unresolvable concept without dropping the row`() {
        createCountFixture()

        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                findParams("""[ "$CONCEPT_DECL", "definitely.missing.structure.Nope" ]""", ""","detail": "count""""),
            )
        }
        val envelope = JsonParser.parseString(response).asJsonObject
        assertFalse("one unresolvable concept must reject the whole query: $response", envelope.get("ok").asBoolean)
        assertEquals("NOT_FOUND", envelope.get("code").asString)
        assertTrue(envelope.get("error").asString.contains("definitely.missing.structure.Nope"))
    }

    @Test
    fun `find-instances rejects a concept reference whose id names another concept than its name`() {
        // D115, study round 43: a mis-copied id that names an existing concept must not answer for it.
        createCountFixture()
        val conceptRef = conceptReferenceOf(CONCEPT_DECL)
        val idPart = conceptRef.substringBeforeLast(':')
        val mixed = "$idPart:$INTERFACE_CONCEPT_DECL"

        val response = countResponse(""""$mixed"""")
        val envelope = JsonParser.parseString(response).asJsonObject
        assertFalse("a mixed id and name must not resolve: $response", envelope.get("ok").asBoolean)
        assertEquals("NOT_FOUND", envelope.get("code").asString)
        val error = envelope.get("error").asString
        assertTrue("error must say the id names $CONCEPT_DECL: $response", error.contains("its id names $CONCEPT_DECL"))
        assertTrue("error must say it is not $INTERFACE_CONCEPT_DECL: $response", error.contains("not $INTERFACE_CONCEPT_DECL"))
        val idNames = envelope.get("details").asJsonObject.get("idNames").asJsonObject
        assertEquals("details.idNames must name $CONCEPT_DECL: $response", CONCEPT_DECL, idNames.get("qualifiedName").asString)
        assertEquals("details.idNames must carry the id's reference: $response", conceptRef, idNames.get("conceptReference").asString)
    }

    @Test
    fun `find-instances resolves a concept reference whose id names no concept by its qualified name`() {
        // D115, study round 43: a dead id must fall back to the qualified name instead of failing.
        createCountFixture()
        val conceptRef = conceptReferenceOf(CONCEPT_DECL)
        val dead = conceptRef.substringBefore('/') + "/999999999:" + CONCEPT_DECL

        assertEquals(
            listOf(CONCEPT_DECL to 3),
            countRows(countResponse(""""$dead"""")),
        )
    }

    @Test
    fun `find-instances accepts the parenthesized name form of a concept reference`() {
        // D115, study round 43: the `(<qualified name>)` suffix form must resolve like the plain reference.
        createCountFixture()
        val conceptRef = conceptReferenceOf(CONCEPT_DECL)
        val paren = conceptRef.substringBeforeLast(':') + "(" + CONCEPT_DECL + ")"

        assertEquals(
            listOf(CONCEPT_DECL to 3),
            countRows(countResponse(""""$paren"""")),
        )
    }

    @Test
    fun `find-instances accepts a concept reference that carries the short concept name`() {
        // D115, study round 43: a reference whose name part is the short concept name must resolve to the same concept.
        createCountFixture()
        val conceptRef = conceptReferenceOf(CONCEPT_DECL)
        val short = conceptRef.substringBeforeLast(':') + ":ConceptDeclaration"

        assertEquals(
            listOf(CONCEPT_DECL to 3),
            countRows(countResponse(""""$short"""")),
        )
    }

    @Test
    fun `find-instances names the closest concepts for a concept that is not found`() {
        // D115, study round 43 (D125): a near-miss name used to get a bare NOT_FOUND.
        createCountFixture()

        val response = countResponse(""""jetbrains.mps.lang.structure.structure.InterfaceConceptDecl"""")
        val envelope = JsonParser.parseString(response).asJsonObject
        assertFalse("a not-found concept must fail the query: $response", envelope.get("ok").asBoolean)
        assertEquals("NOT_FOUND", envelope.get("code").asString)
        assertTrue(
            "the error must name the closest concepts: $response",
            envelope.get("error").asString.contains(". Closest concepts: "),
        )
        val suggestions = envelope.get("details").asJsonObject.get("suggestions").asJsonArray
        assertTrue(
            "suggestions must offer $INTERFACE_CONCEPT_DECL: $response",
            suggestions.any { it.asJsonObject.get("qualifiedName").asString == INTERFACE_CONCEPT_DECL },
        )
    }

    @Test
    fun `find-instances with rootsOnly true returns only root nodes and excludes child nodes on mixed-depth concept`() {
        createColorEnum()

        val withoutRootsOnly = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                findParams(""""$INAMED_CONCEPT""""),
            )
        }
        val withRootsOnly = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                findParams(""""$INAMED_CONCEPT"""", extra = ""","rootsOnly": true"""),
            )
        }

        val allNames = parseResultNames(withoutRootsOnly)
        assertTrue("without rootsOnly must include root enum 'Color': $allNames", allNames.contains("Color"))
        assertTrue("without rootsOnly must include child members: $allNames", allNames.containsAll(setOf("RED", "GREEN", "BLUE")))

        val rootNames = parseResultNames(withRootsOnly)
        assertTrue("with rootsOnly must include root enum 'Color': $rootNames", rootNames.contains("Color"))
        assertFalse("with rootsOnly must exclude child member RED: $rootNames", rootNames.contains("RED"))
        assertFalse("with rootsOnly must exclude child member GREEN: $rootNames", rootNames.contains("GREEN"))
        assertFalse("with rootsOnly must exclude child member BLUE: $rootNames", rootNames.contains("BLUE"))

        readOnRepo {
            val rootRefs = parseResultReferences(withRootsOnly)
            for (refStr in rootRefs) {
                val node = PersistenceFacade.getInstance().createNodeReference(refStr).resolve(structureModel.repository)
                assertNotNull("root node should resolve", node)
                assertNull("node '${node?.name}' must be a root node (parent == null)", node?.parent)
            }
        }
    }

    @Test
    fun `find-instances with rootsOnly true filters out child nodes for child concepts`() {
        createColorEnum()
        val memberConcept = ENUMERATION_MEMBER_DECL

        val withoutRootsOnly = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                findParams(""""$memberConcept""""),
            )
        }
        val explicitFalse = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                findParams(""""$memberConcept"""", extra = ""","rootsOnly": false"""),
            )
        }
        val explicitNull = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                findParams(""""$memberConcept"""", extra = ""","rootsOnly": null"""),
            )
        }
        val withRootsOnly = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                findParams(""""$memberConcept"""", extra = ""","rootsOnly": true"""),
            )
        }

        assertEquals(setOf("RED", "GREEN", "BLUE"), parseResultNames(withoutRootsOnly))
        assertEquals(setOf("RED", "GREEN", "BLUE"), parseResultNames(explicitFalse))
        assertEquals(setOf("RED", "GREEN", "BLUE"), parseResultNames(explicitNull))
        assertEquals(emptySet<String>(), parseResultNames(withRootsOnly))
    }

    @Test
    fun `find-instances count with rootsOnly true counts only root nodes`() {
        createColorEnum()
        val memberConcept = ENUMERATION_MEMBER_DECL

        val rowsWithoutRootsOnly = countRows(countResponse("""[ "$ENUMERATION_DECL", "$memberConcept" ]"""))
        assertEquals(listOf(ENUMERATION_DECL to 1, memberConcept to 3), rowsWithoutRootsOnly)

        val rowsWithRootsOnly = countRows(countResponse("""[ "$ENUMERATION_DECL", "$memberConcept" ]""", extra = ""","rootsOnly": true"""))
        assertEquals(listOf(ENUMERATION_DECL to 1, memberConcept to 0), rowsWithRootsOnly)
    }

    @Test
    fun `find-instances with rootsOnly true composes with all valid scopes`() {
        val uniqueName = "RootsOnlyScope_${System.nanoTime()}"
        val createParams = """
            {
              "structureModelRef": "$structureModelRef",
              "conceptsJson": [ { "name": "$uniqueName" } ]
            }
        """.trimIndent()
        assertOk(runTool { it.mps_mcp_alter_structure(MPSStructureAlterOperation.CREATE_CONCEPTS, createParams) })
        waitForSmartMode()
        val moduleRef = readOnRepo { PersistenceFacade.getInstance().asString(language.moduleReference) }

        val modelsScoped = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                """
                {
                  "conceptRef": "$CONCEPT_DECL",
                  "scope": "models",
                  "models": [ "$structureModelRef" ],
                  "rootsOnly": true,
                  "propertyFilter": { "name": "name", "value": "$uniqueName" }
                }
                """.trimIndent()
            )
        }
        assertEquals(setOf(uniqueName), parseResultNames(modelsScoped))

        val modulesScoped = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                """
                {
                  "conceptRef": "$CONCEPT_DECL",
                  "scope": "modules",
                  "modules": [ "$moduleRef" ],
                  "rootsOnly": true,
                  "propertyFilter": { "name": "name", "value": "$uniqueName" }
                }
                """.trimIndent()
            )
        }
        assertEquals(setOf(uniqueName), parseResultNames(modulesScoped))

        val editableScoped = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                """
                {
                  "conceptRef": "$CONCEPT_DECL",
                  "scope": "editable",
                  "rootsOnly": true,
                  "propertyFilter": { "name": "name", "value": "$uniqueName" }
                }
                """.trimIndent()
            )
        }
        assertEquals(setOf(uniqueName), parseResultNames(editableScoped))

        // `scope: "all"` is served by the FindUsages index over the visible-dependency closure.
        // A just-created project node is often still unindexed, and because ConceptDeclaration
        // already has indexed library hits the fallback walk never runs — so this query looks up
        // a well-known indexed root instead of `$uniqueName`.
        val allScoped = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                """
                {
                  "conceptRef": "$CONCEPT_DECL",
                  "scope": "all",
                  "exact": true,
                  "rootsOnly": true,
                  "propertyFilter": { "name": "name", "value": "BaseConcept" }
                }
                """.trimIndent()
            )
        }
        assertEquals(setOf("BaseConcept"), parseResultNames(allScoped))
        readOnRepo {
            val node = PersistenceFacade.getInstance()
                .createNodeReference(parseResultReferences(allScoped).single())
                .resolve(structureModel.repository)
            assertNotNull("BaseConcept should resolve", node)
            assertNull("BaseConcept must be a root node (parent == null)", node?.parent)
        }

        // Also verify that child concepts with rootsOnly: true return empty across modules and all scopes
        val modulesChildScoped = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                """
                {
                  "conceptRef": "$ENUMERATION_MEMBER_DECL",
                  "scope": "modules",
                  "modules": [ "$moduleRef" ],
                  "rootsOnly": true
                }
                """.trimIndent()
            )
        }
        assertEquals(emptySet<String>(), parseResultNames(modulesChildScoped))

        val allChildScoped = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                """
                {
                  "conceptRef": "$ENUMERATION_MEMBER_DECL",
                  "scope": "all",
                  "rootsOnly": true
                }
                """.trimIndent()
            )
        }
        assertEquals(emptySet<String>(), parseResultNames(allChildScoped))
    }

    @Test
    fun `find-instances with scope roots and rootsOnly true returns only the specified roots and excludes descendant instances`() {
        val enumRef = createColorEnum()

        // 1. Mixed-depth concept (INamedConcept):
        // Without rootsOnly: returns the root enum ("Color") AND its 3 member children ("RED", "GREEN", "BLUE")
        val withoutRootsOnly = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                """
                {
                  "conceptRef": "$INAMED_CONCEPT",
                  "scope": "roots",
                  "roots": [ "$enumRef" ]
                }
                """.trimIndent()
            )
        }
        assertEquals(setOf("Color", "RED", "GREEN", "BLUE"), parseResultNames(withoutRootsOnly))

        // With rootsOnly: true: returns ONLY the root enum ("Color"), excluding all child descendants!
        val withRootsOnly = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                """
                {
                  "conceptRef": "$INAMED_CONCEPT",
                  "scope": "roots",
                  "roots": [ "$enumRef" ],
                  "rootsOnly": true
                }
                """.trimIndent()
            )
        }
        assertEquals(setOf("Color"), parseResultNames(withRootsOnly))

        // 2. Child-only concept (EnumerationMemberDeclaration):
        // Without rootsOnly: returns the 3 member children ("RED", "GREEN", "BLUE")
        val childWithoutRootsOnly = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                """
                {
                  "conceptRef": "$ENUMERATION_MEMBER_DECL",
                  "scope": "roots",
                  "roots": [ "$enumRef" ]
                }
                """.trimIndent()
            )
        }
        assertEquals(setOf("RED", "GREEN", "BLUE"), parseResultNames(childWithoutRootsOnly))

        // With rootsOnly: true: returns empty because the children are descendants, not roots!
        val childWithRootsOnly = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                """
                {
                  "conceptRef": "$ENUMERATION_MEMBER_DECL",
                  "scope": "roots",
                  "roots": [ "$enumRef" ],
                  "rootsOnly": true
                }
                """.trimIndent()
            )
        }
        assertEquals(emptySet<String>(), parseResultNames(childWithRootsOnly))
    }

    @Test
    fun `find-instances rejects non-boolean rootsOnly`() {
        for (invalidValue in listOf("\"notABoolean\"", "123", "[]", "{}")) {
            val response = runTool(MPSNodeMcpToolset()) {
                it.mps_mcp_query_nodes(
                    MPSQueryOperation.FIND_INSTANCES,
                    """{ "conceptRef": "$CONCEPT_DECL", "rootsOnly": $invalidValue }""",
                )
            }
            assertInvalidRequest(response, "rootsOnly", "boolean")
        }
    }

    @Test
    fun `find-instances with scope roots and missing roots gives actionable error pointing to rootsOnly`() {
        for (params in listOf(
            """{ "conceptRef": "$CONCEPT_DECL", "scope": "roots" }""",
            """{ "conceptRef": "$CONCEPT_DECL", "scope": "roots", "roots": null }"""
        )) {
            val response = runTool(MPSNodeMcpToolset()) {
                it.mps_mcp_query_nodes(MPSQueryOperation.FIND_INSTANCES, params)
            }
            assertInvalidRequest(
                response,
                "Parameter 'roots' is missing for scope 'roots'",
                "Scope 'roots' searches within the subtrees of the specified roots",
                "'rootsOnly': true"
            )
        }

        val malformedResponse = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                """{ "conceptRef": "$CONCEPT_DECL", "scope": "roots", "roots": [] }"""
            )
        }
        assertInvalidRequest(malformedResponse, "Parameter 'roots' must be a nonempty array of nonblank strings")
    }

    @Test
    fun `find-instances with sampleOnly and rootsOnly true returns only root sample on mixed-depth concept`() {
        createColorEnum()

        // 1. On mixed-depth concept (INamedConcept) where children outnumber roots (Color vs RED, GREEN, BLUE):
        // Running sampleOnly with rootsOnly: true must always pick a root node, never a child.
        val sampleResponse = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                findParams(""""$INAMED_CONCEPT"""", extra = ""","sampleOnly": true, "rootsOnly": true"""),
            )
        }
        val sampleNames = parseResultNames(sampleResponse)
        assertEquals(1, sampleNames.size)
        val sampleRefs = parseResultReferences(sampleResponse)
        readOnRepo {
            val node = PersistenceFacade.getInstance().createNodeReference(sampleRefs.single()).resolve(structureModel.repository)
            assertNotNull("sampled node must resolve", node)
            assertNull("sampled node ${node?.name} must be a root node (parent == null)", node?.parent)
        }
        assertFalse("sample must not be a child member: $sampleNames", sampleNames.single() in setOf("RED", "GREEN", "BLUE"))

        // 2. On child-only concept (EnumerationMemberDeclaration):
        // sampleOnly without rootsOnly returns 1 child sample
        val childSampleWithoutRootsOnly = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                findParams(""""$ENUMERATION_MEMBER_DECL"""", extra = ""","sampleOnly": true"""),
            )
        }
        assertEquals(1, parseResultNames(childSampleWithoutRootsOnly).size)

        // sampleOnly with rootsOnly: true returns empty because all candidate instances are children
        val childSampleWithRootsOnly = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                findParams(""""$ENUMERATION_MEMBER_DECL"""", extra = ""","sampleOnly": true, "rootsOnly": true"""),
            )
        }
        assertEquals(emptySet<String>(), parseResultNames(childSampleWithRootsOnly))
    }

    @Test
    fun `find-usages with rootsOnly true returns only root source nodes`() {
        val uniqueSuffix = System.nanoTime()
        val baseName = "Base_$uniqueSuffix"
        val derivedName = "Derived_$uniqueSuffix"
        val holderName = "Holder_$uniqueSuffix"
        val createParams = """
            {
              "structureModelRef": "$structureModelRef",
              "conceptsJson": [
                { "name": "$baseName" },
                { "name": "$derivedName", "extends": "$baseName" },
                {
                  "name": "$holderName",
                  "references": [ { "role": "refToBase", "target": "$baseName", "optional": true } ]
                }
              ]
            }
        """.trimIndent()
        assertOk(runTool { it.mps_mcp_alter_structure(MPSStructureAlterOperation.CREATE_CONCEPTS, createParams) })
        waitForSmartMode()

        val baseRef = readOnRepo {
            val base = structureModel.rootNodes.single { it.name == baseName }
            PersistenceFacade.getInstance().asString(base.reference)
        }

        val withoutRootsOnly = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_USAGES,
                """
                {
                  "nodeReference": "$baseRef",
                  "scope": "models",
                  "models": [ "$structureModelRef" ]
                }
                """.trimIndent()
            )
        }
        val withRootsOnly = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_USAGES,
                """
                {
                  "nodeReference": "$baseRef",
                  "scope": "models",
                  "models": [ "$structureModelRef" ],
                  "rootsOnly": true
                }
                """.trimIndent()
            )
        }

        val allUsageRefs = parseResultReferences(withoutRootsOnly)
        assertTrue("all usages must include at least two results: $allUsageRefs", allUsageRefs.size >= 2)

        val rootUsageNames = parseResultNames(withRootsOnly)
        assertEquals(setOf(derivedName), rootUsageNames)
    }

    /**
     * Three `ConceptDeclaration` roots plus one `InterfaceConceptDeclaration` root — four nodes
     * whose concepts overlap under `AbstractConceptDeclaration`.
     */
    private fun createCountFixture() {
        val createParams = """
            {
              "structureModelRef": "$structureModelRef",
              "conceptsJson": [
                { "name": "Alpha" },
                { "name": "Beta" },
                { "name": "Gamma" }
              ],
              "interfaceConceptsJson": [ { "name": "IMarker" } ]
            }
        """.trimIndent()
        assertOk(runTool { it.mps_mcp_alter_structure(MPSStructureAlterOperation.CREATE_CONCEPTS, createParams) })
        // The counts below come from an index-backed search; let the write above finish indexing
        // first, or the search races the re-index and undercounts.
        waitForSmartMode()
    }

    /** FIND_INSTANCES parameters scoped to the test's structure model, with [conceptRefs] verbatim. */
    private fun findParams(conceptRefs: String, extra: String = ""): String = """
        {
          "conceptRefs": $conceptRefs,
          "scope": "models",
          "models": [ "$structureModelRef" ]$extra
        }
    """.trimIndent()

    private fun countResponse(conceptRefs: String, extra: String = ""): String =
        runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(
                MPSQueryOperation.FIND_INSTANCES,
                findParams(conceptRefs, ""","detail": "count"$extra"""),
            )
        }

    /** The `[{concept, conceptReference, count}]` rows of a `detail:"count"` response, in order. */
    private fun countRows(response: String): List<Pair<String, Int>> =
        parseDataArray(response).map {
            val row = it.asJsonObject
            row.get("concept").asString to row.get("count").asInt
        }

    /** The persistent `c:<language>/<id>:<qualified name>` reference of [concept], as a count row reports it. */
    private fun conceptReferenceOf(concept: String): String =
        parseDataArray(countResponse(""""$concept"""")).single().asJsonObject.get("conceptReference").asString

    @Test
    fun `add-node-child without position appends and returns the new child's reference`() {
        val enumRef = createColorEnum()

        val (childRef, parentRef) = addMember(enumRef, name = "YELLOW")

        assertEquals(enumRef, parentRef)
        readOnRepo {
            assertEquals(
                listOf("RED", "GREEN", "BLUE", "YELLOW"),
                membersOf(enumRef).mapNotNull { it.name }
            )
            // Acceptance criterion 5: the returned reference resolves to the new child.
            val resolvedChild = PersistenceFacade.getInstance()
                .createNodeReference(childRef)
                .resolve(structureModel.repository)
            assertNotNull("data.reference should resolve to the inserted child", resolvedChild)
            assertEquals("YELLOW", resolvedChild!!.name)
            assertEquals("members", resolvedChild.containmentLink?.name)
        }
    }

    @Test
    fun `add-node-child with position 0 inserts at head and shifts existing children right`() {
        val enumRef = createColorEnum()

        val (newRef, _) = addMember(enumRef, name = "ALPHA", position = 0)

        readOnRepo {
            assertEquals(
                listOf("ALPHA", "RED", "GREEN", "BLUE"),
                membersOf(enumRef).mapNotNull { it.name }
            )
            assertEquals("ALPHA", resolveChildName(newRef))
        }
    }

    @Test
    fun `add-node-child with position in the middle inserts at the requested index`() {
        val enumRef = createColorEnum()

        // Three existing children: insert BETA at index 1, between RED and GREEN.
        val (newRef, _) = addMember(enumRef, name = "BETA", position = 1)

        readOnRepo {
            assertEquals(
                listOf("RED", "BETA", "GREEN", "BLUE"),
                membersOf(enumRef).mapNotNull { it.name }
            )
            assertEquals("BETA", resolveChildName(newRef))
        }
    }

    @Test
    fun `add-node-child with position -1 appends at end`() {
        val enumRef = createColorEnum()

        val (newRef, _) = addMember(enumRef, name = "GAMMA", position = -1)

        readOnRepo {
            assertEquals(
                listOf("RED", "GREEN", "BLUE", "GAMMA"),
                membersOf(enumRef).mapNotNull { it.name }
            )
            assertEquals("GAMMA", resolveChildName(newRef))
        }
    }

    @Test
    fun `add-node-child with position equal to current count appends at end`() {
        val enumRef = createColorEnum()

        // The enum has 3 existing members, so position = 3 == N must be accepted as append.
        val (newRef, _) = addMember(enumRef, name = "DELTA", position = 3)

        readOnRepo {
            assertEquals(
                listOf("RED", "GREEN", "BLUE", "DELTA"),
                membersOf(enumRef).mapNotNull { it.name }
            )
            assertEquals("DELTA", resolveChildName(newRef))
        }
    }

    @Test
    fun `add-node-child clamps a position past the current count to an append`() {
        val enumRef = createColorEnum()

        // 3 existing children; position 4 is past the end and must clamp to an append rather
        // than fail, with the response reporting the actual landing index (matches
        // mps_mcp_parse_java_and_insert).
        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = enumRef, childRole = "members", childJson = memberJson("ZETA"), position = 4)
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
        assertEquals(
            "over-range position must clamp to the append index (3 existing members): $response",
            3,
            obj.get("data").asNodeInfo().get("index").asInt,
        )

        readOnRepo {
            assertEquals(
                listOf("RED", "GREEN", "BLUE", "ZETA"),
                membersOf(enumRef).mapNotNull { it.name }
            )
        }
    }

    @Test
    fun `add-node-child rejects position less than -1 and leaves model unchanged`() {
        val enumRef = createColorEnum()

        val before = readOnRepo { membersOf(enumRef).mapNotNull { it.name } }
        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = enumRef, childRole = "members", childJson = memberJson("EPSILON"), position = -2)
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertTrue(
            "error should explain the invalid negative position: ${obj.get("error").asString}",
            obj.get("error").asString.contains("position -2 is invalid")
        )

        readOnRepo {
            assertEquals("model must be unchanged after rejected insertion", before,
                membersOf(enumRef).mapNotNull { it.name })
        }
    }

    @Test
    fun `add-node-child with an unknown concept names the closest concept of the named language`() {
        // D116, study run r43 S6-sonnet-1: the collections operation is GetSizeOperation.
        val fooRef = createFooConcept()
        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = fooRef, childRole = "propertyDeclaration",
                childJson = """{ "concept": "jetbrains.mps.baseLanguage.collections.structure.SizeOperation" }""", dryRun = true,
            )
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse(response, obj.get("ok").asBoolean)
        assertTrue(response, obj.get("error").asString.contains(". Closest concepts: jetbrains.mps.baseLanguage.collections.structure.GetSizeOperation"))
        val first = obj.getAsJsonObject("details").getAsJsonArray("suggestions")[0].asJsonObject
        assertEquals("jetbrains.mps.baseLanguage.collections.structure.GetSizeOperation", first.get("qualifiedName").asString)
        assertTrue(response, first.get("conceptReference").asString.startsWith("c:"))
    }

    @Test
    fun `add-node-child rewrites a references map into the array form`() {
        val fooRef = createFooConcept()
        val childJson = """
            {
              "concept": "jetbrains.mps.lang.structure.structure.PropertyDeclaration",
              "properties": [ { "name": "name", "value": "amount" } ],
              "references": { "dataType": "integer" }
            }
        """.trimIndent()

        val msg = expectErr(runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = fooRef, childRole = "propertyDeclaration", childJson = childJson)
        })
        assertTrue(msg, msg.startsWith("Failed to instantiate child node from JSON: 'references' at $ must be an array of {\"role\",\"target\"} objects, not a map."))
        assertTrue(msg, msg.contains("""Write it as "references":[{"role":"dataType","target":"integer"}]."""))
        assertTrue(msg, msg.contains("Blueprint fields are arrays, not maps:"))

        readOnRepo {
            val foo = PersistenceFacade.getInstance().createNodeReference(fooRef).resolve(structureModel.repository)
            assertTrue("a rejected blueprint must not add a child",
                foo!!.children.none { it.containmentLink?.name == "propertyDeclaration" })
        }
    }

    @Test
    fun `add-node-child rejects non-zero position on single-cardinality role`() {
        // helpURL on AbstractConceptDeclaration is a 0..1 child link.
        val fooRef = createFooConcept()

        val helpUrlJson = """
            {
              "concept": "jetbrains.mps.lang.resources.structure.HelpURL"
            }
        """.trimIndent()

        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = fooRef, childRole = "helpURL", childJson = helpUrlJson, position = 1)
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        val msg = obj.get("error").asString
        assertTrue("error should call out single-cardinality role: $msg",
            msg.contains("not applicable to single-cardinality role"))
        assertTrue("error should mention the role: $msg", msg.contains("helpURL"))
        assertTrue("error should echo the rejected position value: $msg", msg.contains("position 1"))
        assertTrue("error should list the allowed values: $msg", msg.contains("-1 or 0"))

        readOnRepo {
            val foo = PersistenceFacade.getInstance().createNodeReference(fooRef).resolve(structureModel.repository)
            assertNotNull(foo)
            assertNull("rejected single-cardinality insertion must not add a child",
                foo!!.children.firstOrNull { it.containmentLink?.name == "helpURL" })
        }
    }

    @Test
    fun `add-node-child with position 0 on occupied single-cardinality role still replaces the existing child`() {
        // helpURL is a 0..1 child link on AbstractConceptDeclaration. After seeding it once,
        // calling add_node_child again with position=0 must replace the existing child (today's
        // behaviour for 0..1) rather than reject or accumulate.
        val fooRef = createFooConcept()

        val firstUrl = """https://example.org/first"""
        val secondUrl = """https://example.org/second"""

        // Seed: add the first HelpURL with no position (today's replace-or-add path).
        val firstAdd = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = fooRef, childRole = "helpURL", childJson = helpUrlJson(firstUrl))
        }
        assertOk(firstAdd)
        val firstChildRef = parseChildRef(firstAdd)

        // Sanity-check the seed: exactly one helpURL child, with the first url.
        readOnRepo {
            val foo = PersistenceFacade.getInstance().createNodeReference(fooRef)
                .resolve(structureModel.repository)!!
            val helpKids = foo.children.filter { it.containmentLink?.name == "helpURL" }
            assertEquals(1, helpKids.size)
            assertEquals(firstUrl, helpKids.single().getPropertyByName("url"))
        }

        // Replace with position=0 — must succeed and swap the child cleanly.
        val secondAdd = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = fooRef, childRole = "helpURL", childJson = helpUrlJson(secondUrl), position = 0)
        }
        assertOk(secondAdd)
        val secondChildRef = parseChildRef(secondAdd)
        assertFalse(
            "replacement must produce a new node, not return the previous child's reference",
            secondChildRef == firstChildRef
        )

        readOnRepo {
            val foo = PersistenceFacade.getInstance().createNodeReference(fooRef)
                .resolve(structureModel.repository)!!
            val helpKids = foo.children.filter { it.containmentLink?.name == "helpURL" }
            assertEquals("0..1 replacement must leave exactly one child", 1, helpKids.size)
            assertEquals(secondUrl, helpKids.single().getPropertyByName("url"))
            // The first child should be gone from the model.
            assertNull(
                "first helpURL should be detached after replacement",
                PersistenceFacade.getInstance().createNodeReference(firstChildRef)
                    .resolve(structureModel.repository)
            )
        }
    }

    @Test
    fun `add-node-child with a non-assignable concept on occupied single-cardinality role keeps the existing child`() {
        // helpURL is a 0..1 child link on AbstractConceptDeclaration. A rejected ADD must not delete
        // the occupant: the command wrapper commits even when the tool throws a user error.
        val fooRef = createFooConcept()
        val firstUrl = "https://example.org/first"

        val firstAdd = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = fooRef, childRole = "helpURL", childJson = helpUrlJson(firstUrl))
        }
        assertOk(firstAdd)
        val firstChildRef = parseChildRef(firstAdd)

        val wrongConceptJson = """
            {
              "concept": "jetbrains.mps.lang.structure.structure.PropertyDeclaration",
              "name": "notAHelpUrl"
            }
        """.trimIndent()
        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = fooRef, childRole = "helpURL", childJson = wrongConceptJson)
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        val msg = obj.get("error").asString
        assertTrue("error should report the assignability mismatch: $msg", msg.contains("Concept assignability error"))

        readOnRepo {
            val foo = PersistenceFacade.getInstance().createNodeReference(fooRef)
                .resolve(structureModel.repository)!!
            val helpKids = foo.children.filter { it.containmentLink?.name == "helpURL" }
            assertEquals("rejected ADD must leave the existing child in place", 1, helpKids.size)
            assertEquals(firstUrl, helpKids.single().getPropertyByName("url"))
            assertEquals(firstChildRef, PersistenceFacade.getInstance().asString(helpKids.single().reference))
        }
    }

    @Test
    fun `add-node-child response carries data fixReferences with zero counts for a leaf insert`() {
        // EnumerationMemberDeclaration has no references, so performFixReferences finds nothing
        // and returns the "No references found" message. The response should now expose those
        // counters under data.fixReferences instead of dropping them.
        val enumRef = createColorEnum()
        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = enumRef, childRole = "members", childJson = memberJson("MAGENTA"))
        }
        val data = expectOk(response)
        val fix = data.get("fixReferences")
        assertNotNull("response must expose data.fixReferences: $response", fix)
        val fixObj = fix.asJsonObject
        assertEquals(0, fixObj.get("fixed").asInt)
        assertEquals(0, fixObj.get("repointed").asInt)
        assertEquals(0, fixObj.get("stillBroken").asInt)
        assertTrue(
            "fixReferences.message should describe the no-references case: $fixObj",
            fixObj.get("message").asString.contains("No references found"),
        )
    }

    @Test
    fun `add-node-child rejects unknown property name on target concept`() {
        val enumRef = createColorEnum()
        val badJson = """
            {
              "concept": "jetbrains.mps.lang.structure.structure.EnumerationMemberDeclaration",
              "properties": [
                { "name": "name", "value": "BOGUS" },
                { "name": "totallyMadeUpProperty", "value": "X" }
              ]
            }
        """.trimIndent()

        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = enumRef, childRole = "members", childJson = badJson)
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        val msg = obj.get("error").asString
        assertTrue("error must name the bogus property: $msg", msg.contains("totallyMadeUpProperty"))
        assertTrue("error must name the target concept: $msg", msg.contains("EnumerationMemberDeclaration"))

        readOnRepo {
            assertEquals(
                "rejected insertion must not add a child",
                listOf("RED", "GREEN", "BLUE"),
                membersOf(enumRef).mapNotNull { it.name },
            )
        }
    }

    @Test
    fun `set-node-child rejects the string null and says how to express the null`() {
        // The docs say `childJson = null` deletes the child; a worker sent the 4-character string
        // and got "neither a valid JSON object/array nor an existing file path" with no way out.
        val enumRef = createColorEnum()
        val greenRef = readOnRepo {
            PersistenceFacade.getInstance().asString(membersOf(enumRef).single { it.name == "GREEN" }.reference)
        }

        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.CHILD, childNodeRef = greenRef, childJson = "null")
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        val msg = obj.get("error").asString
        // Pin the two facts, not the grammar: omit the parameter, or send a real JSON null.
        assertTrue("error must say to omit the parameter: $msg", msg.contains("omit", ignoreCase = true))
        assertTrue("error must name the JSON null form: $msg", msg.contains("JSON null"))

        readOnRepo {
            assertEquals(
                "the rejected call must neither replace nor delete the child",
                listOf("RED", "GREEN", "BLUE"),
                membersOf(enumRef).mapNotNull { it.name },
            )
        }
    }

    @Test
    fun `add-node-child rejects unknown child role on target concept`() {
        val enumRef = createColorEnum()
        // EnumerationMemberDeclaration has no containment links, so any `children` entry is invalid.
        val badJson = """
            {
              "concept": "jetbrains.mps.lang.structure.structure.EnumerationMemberDeclaration",
              "properties": [ { "name": "name", "value": "STRAY" } ],
              "children": [
                { "role": "definitelyNotARealRole", "nodes": [
                  { "concept": "jetbrains.mps.lang.structure.structure.PropertyDeclaration" }
                ] }
              ]
            }
        """.trimIndent()

        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = enumRef, childRole = "members", childJson = badJson)
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        val msg = obj.get("error").asString
        assertTrue("error must name the bogus role: $msg", msg.contains("definitelyNotARealRole"))
        assertTrue("error must mention 'child role': $msg", msg.contains("child role"))

        readOnRepo {
            assertEquals(
                listOf("RED", "GREEN", "BLUE"),
                membersOf(enumRef).mapNotNull { it.name },
            )
        }
    }

    @Test
    fun `add-node-child rejects unknown reference role on target concept`() {
        val enumRef = createColorEnum()
        val badJson = """
            {
              "concept": "jetbrains.mps.lang.structure.structure.EnumerationMemberDeclaration",
              "properties": [ { "name": "name", "value": "GHOST" } ],
              "references": [
                { "role": "ghostRefRole", "target": "anything" }
              ]
            }
        """.trimIndent()

        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = enumRef, childRole = "members", childJson = badJson)
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        val msg = obj.get("error").asString
        assertTrue("error must name the bogus reference role: $msg", msg.contains("ghostRefRole"))
        assertTrue("error must mention 'reference role': $msg", msg.contains("reference role"))

        readOnRepo {
            assertEquals(
                listOf("RED", "GREEN", "BLUE"),
                membersOf(enumRef).mapNotNull { it.name },
            )
        }
    }

    @Test
    fun `add-node-child dryRun with valid position does not mutate the model`() {
        val enumRef = createColorEnum()

        val before = readOnRepo { membersOf(enumRef).mapNotNull { it.name } }
        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = enumRef, childRole = "members", childJson = memberJson("DRY"), position = 0, dryRun = true)
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
        // dryRun envelope contains an embedded JSON string with "dryRun":true.
        val data = obj.get("data")
        val raw = if (data.isJsonPrimitive) data.asString else data.toString()
        val payload = JsonParser.parseString(raw).asJsonObject
        assertTrue("dryRun payload should be flagged: $payload",
            payload.get("dryRun")?.asBoolean == true)
        // dryRun never calls performFixReferences, so the marker payload must not carry
        // fixReferences. Locks in the contract so a future refactor doesn't quietly run
        // ScopeResolver under a dryRun flag.
        assertFalse(
            "dryRun payload must not expose fixReferences: $payload",
            payload.has("fixReferences"),
        )

        readOnRepo {
            assertEquals("dryRun must not mutate the model", before,
                membersOf(enumRef).mapNotNull { it.name })
        }
    }

    @Test
    fun `add-node-child dryRun with invalid position returns error and does not mutate the model`() {
        val enumRef = createColorEnum()

        val before = readOnRepo { membersOf(enumRef).mapNotNull { it.name } }
        val response = runTool(MPSNodeMcpToolset()) {
            // position -2 is invalid (only -1 is the append sentinel); an over-range positive
            // value would now clamp, so a negative value is used to exercise the validation path
            // under dryRun.
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = enumRef, childRole = "members", childJson = memberJson("DRY"), position = -2, dryRun = true)
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("dryRun with bad position should fail: $response", obj.get("ok").asBoolean)
        assertTrue(obj.get("error").asString.contains("position -2 is invalid"))

        readOnRepo {
            assertEquals("model must be unchanged after rejected dryRun", before,
                membersOf(enumRef).mapNotNull { it.name })
        }
    }

    // ── `parameters` blob key validation (study defects D14b / D18b) ────────────────────────

    @Test
    fun `query_nodes rejects an unrecognised parameters key instead of dropping it`() {
        // Before this, an unknown blob key was read past: a caller who misspelled `nodeReference`
        // got "Parameter 'nodeReference' is missing" for a value it had passed.
        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_query_nodes(MPSQueryOperation.GET_ROOT, """{"nodeRefernce":"whatever"}""")
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        val error = obj.get("error").asString
        assertTrue("error must name the key that was sent: $error", error.contains("'nodeRefernce'"))
        assertTrue("error must name the key that was meant: $error", error.contains("nodeReference"))
        assertTrue("error must name the operation: $error", error.contains("GET_ROOT"))
    }

    @Test
    fun `alter_nodes tolerates projectPath inside parameters`() {
        // Study remedy P5(a). The platform has already resolved the project from the top-level
        // `projectPath` by the time this runs, so repeating it in the blob drops nothing and must
        // not fail the call.
        val enumRef = createColorEnum()
        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_alter_nodes(
                MPSAlterOperation.FIX_REFERENCES,
                """{"nodeReference":"$enumRef","projectPath":"/wherever/the/caller/thinks"}""",
            )
        }
        assertOk(response)
    }

    @Test
    fun `alter_nodes MAKE still names the accepted keys for a misplaced top-level argument`() {
        // MAKE keeps its own rejection, richer than the shared one (MAKE_INPUT_INVALID plus an
        // `expectedParameters` schema map), and that must survive the shared unknown-key check
        // being added around the dispatcher.
        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.MAKE, """{"moduleName":"some.module","rebuild":true}""")
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("MAKE_INPUT_INVALID", obj.get("code").asString)
        val error = obj.get("error").asString
        assertTrue("error must name the key that was sent: $error", error.contains("'moduleName'"))
        assertTrue("error must name the accepted keys: $error", error.contains("'modules'"))
    }

    // ── fixtures & helpers ─────────────────────────────────────────────────────────────────

    /** Creates `Color` enum with members `[RED, GREEN, BLUE]` and returns its node reference. */
    private fun createColorEnum(): String {
        val params = """
            {
              "structureModelRef": "$structureModelRef",
              "enumName": "Color",
              "valuesJson": [
                { "enumName": "RED" },
                { "enumName": "GREEN" },
                { "enumName": "BLUE" }
              ]
            }
        """.trimIndent()
        assertOk(runTool { toolset ->
            toolset.mps_mcp_alter_structure(MPSStructureAlterOperation.CREATE_ENUM, params)
        })
        waitForSmartMode()
        return readOnRepo {
            val enumNode = structureModel.rootNodes.single { it.name == "Color" }
            PersistenceFacade.getInstance().asString(enumNode.reference)
        }
    }

    /** Creates a `Foo` ConceptDeclaration with no extra members and returns its node reference. */
    private fun createFooConcept(): String {
        val params = """
            {
              "structureModelRef": "$structureModelRef",
              "conceptsJson": [
                { "name": "Foo" }
              ]
            }
        """.trimIndent()
        assertOk(runTool { it.mps_mcp_alter_structure(MPSStructureAlterOperation.CREATE_CONCEPTS, params) })
        return readOnRepo {
            val foo = structureModel.rootNodes.single { it.name == "Foo" }
            PersistenceFacade.getInstance().asString(foo.reference)
        }
    }

    /** Builds the minimum-viable JSON blueprint for an EnumerationMemberDeclaration. */
    private fun memberJson(name: String): String = """
        {
          "concept": "jetbrains.mps.lang.structure.structure.EnumerationMemberDeclaration",
          "properties": [
            { "name": "name",     "value": "$name" },
            { "name": "memberId", "value": "${name.hashCode().toLong().and(Long.MAX_VALUE)}" }
          ]
        }
    """.trimIndent()

    /** Builds a HelpURL blueprint with the given url. */
    private fun helpUrlJson(url: String): String = """
        {
          "concept": "jetbrains.mps.lang.resources.structure.HelpURL",
          "properties": [
            { "name": "url", "value": "$url" }
          ]
        }
    """.trimIndent()

    /** Reads `data.reference` from an add_node_child success envelope. */
    private fun parseChildRef(response: String): String {
        val data = JsonParser.parseString(response).asJsonObject.get("data").asNodeInfo()
        return data.get("reference").asString
    }

    /**
     * Adds a member to the given enum and returns `(newChildRef, parentRefFromResponse)`.
     * Asserts ok and parses the new envelope shape: `data` is now the *child* nodeInfo, with
     * `parentReference` pointing back at the enum.
     */
    private fun addMember(enumRef: String, name: String, position: Int? = null): Pair<String, String> {
        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = enumRef, childRole = "members", childJson = memberJson(name), position = position)
        }
        assertOk(response)
        val obj = JsonParser.parseString(response).asJsonObject
        val data = obj.get("data").asNodeInfo()
        val childRef = data.get("reference").asString
        val parentRef = data.get("parentReference").asString
        return childRef to parentRef
    }

    private fun membersOf(enumRef: String): List<SNode> {
        val node = PersistenceFacade.getInstance().createNodeReference(enumRef)
            .resolve(structureModel.repository) ?: error("enum '$enumRef' not found")
        return node.children.filter { it.containmentLink?.name == "members" }
    }

    private fun resolveChildName(ref: String): String? {
        val node = PersistenceFacade.getInstance().createNodeReference(ref)
            .resolve(structureModel.repository)
        return node?.name
    }

    @Test
    fun `update_node with unknown operation returns INVALID_REQUEST instead of crashing`() {
        // Regression: an operation outside NodeUpdateOperation must be a classified error, not a
        // kotlinx SerializationException escaping the framework's pre-call enum decode.
        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node("UPSERT", "CHILD", nodeReference = "x", childRole = "y", childJson = JsonOrText("{}"))
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertTrue("error should list valid operations: ${obj.get("error").asString}", obj.get("error").asString.contains("ADD"))
        // The deletion recipe rides on every unresolvable operation, not just DELETE: the caller
        // who reached for one verb this tool does not have is the one who needs to be told what it
        // does have. See `update_node DELETE names the deletion recipe for the kind asked about`.
        assertTrue(
            "error should name the deletion recipe: ${obj.get("error").asString}",
            obj.get("error").asString.contains("Deletion is SET CHILD with childJson omitted"),
        )
        assertTrue(
            "error should deny a DELETE operation: ${obj.get("error").asString}",
            obj.get("error").asString.contains("There is no DELETE operation"),
        )
    }

    @Test
    fun `update_node with unknown kind returns INVALID_REQUEST instead of crashing`() {
        // `kind` is the second enum selector on this tool; it must be validated as a String too.
        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node("ADD", "ATTRIBUTE", nodeReference = "x", childRole = "y", childJson = JsonOrText("{}"))
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertTrue("error should list valid kinds: ${obj.get("error").asString}", obj.get("error").asString.contains("CHILD"))
    }

    // ---------------------------------------------------------------------------------------
    // Study hotspot 7 (D28, D29, D32, D36): a rejection the caller can retry from.
    //
    // These go through `callThroughBridge`, not `runTool`: the defects being fixed lived in the
    // *binder*, which rejected the call for a missing required argument before the tool body ran.
    // A direct Kotlin call can never reproduce that, so only the bridge proves the body now
    // answers. Since D43 no parameter of these tools may be required in the signature — the schema
    // test below states that on its own, so a regression names itself instead of surfacing as a
    // bridge failure in every test here.
    // ---------------------------------------------------------------------------------------

    @Test
    fun `published schema of the node tools requires no parameter`() {
        fun required(tool: String): Set<String> =
            publishedInputSchema(MPSNodeMcpToolset(), tool).requiredProperties
        assertEquals(
            "update_node's selectors must stay optional so a call that omits one reaches the body " +
                    "and gets missingUpdateNodeSelector instead of the binder's missing-argument line",
            emptySet<String>(),
            setOf("operation", "kind").intersect(required("mps_mcp_update_node")),
        )
        assertEquals(
            "alter_nodes.parameters must stay optional so MAKE called with top-level arguments " +
                    "reaches the body and gets missingAlterNodesParameters",
            emptySet<String>(),
            setOf("parameters").intersect(required("mps_mcp_alter_nodes")),
        )
        // D43 extended D29's lever to every published parameter: nothing is left for the binder to
        // reject, so each tool's own rejection names the key a dropped value should have used.
        for (tool in listOf("mps_mcp_query_nodes", "mps_mcp_alter_nodes", "mps_mcp_check_root_node_problems", "mps_mcp_print_node")) {
            assertEquals("$tool must publish no required parameter (D43)", emptySet<String>(), required(tool))
        }
    }

    @Test
    fun `update_node DELETE names the deletion recipe for the kind asked about`() {
        // D36: `DELETE` was guessed three times across two study runs because the rejection listed
        // the valid operations but never said how to delete. Asserted with `kind` both present and
        // absent: an unresolvable `operation` must win over the missing-`kind` path, or the caller
        // who guessed DELETE is sent to fix `kind` and guesses DELETE again on the retry.
        // The recipe is kind-dependent: telling a DELETE/PROPERTY caller to use SET CHILD would be
        // wrong advice, so each kind must get its own form and a blank kind must get both.
        val recipePerKind = mapOf(
            "CHILD" to "Deletion is SET CHILD with childJson omitted",
            "PROPERTY" to "Deletion is SET PROPERTY with an explicit null as the triplet's third element",
            "REFERENCE" to "Deletion is SET REFERENCE with an explicit null as the triplet's third element",
            "" to "SET PROPERTY / SET REFERENCE with an explicit null triplet value",
            // An unresolvable kind cannot select a form either, so it gets both, like a blank one.
            "ATTRIBUTE" to "SET PROPERTY / SET REFERENCE with an explicit null triplet value",
        )
        for ((kind, expectedRecipe) in recipePerKind) {
            val args = buildMap {
                put("operation", McpJsonPrimitive("DELETE"))
                if (kind.isNotEmpty()) put("kind", McpJsonPrimitive(kind))
            }
            val response = callThroughBridge(MPSNodeMcpToolset(), "mps_mcp_update_node", args)
            val obj = JsonParser.parseString(response).asJsonObject
            assertFalse("expected error envelope for kind='$kind': $response", obj.get("ok").asBoolean)
            assertEquals("INVALID_REQUEST", obj.get("code").asString)
            val error = obj.get("error").asString
            assertTrue("must quote the rejected value: $error", error.contains("Unknown operation 'DELETE'"))
            assertTrue("must list the valid operations: $error", error.contains("ADD, SET"))
            assertTrue("kind='$kind' must get its own recipe: $error", error.contains(expectedRecipe))
            if (expectedRecipe.startsWith("SET PROPERTY")) {
                // The both-forms answer has to name the child form too, not only the triplet one.
                assertTrue(
                    "kind='$kind' must also name the child form: $error",
                    error.contains("SET CHILD with childJson omitted for a child"),
                )
            }
            assertTrue("must deny a DELETE operation outright: $error", error.contains("There is no DELETE operation"))
            assertFalse(
                "an unresolvable operation must not be answered as a missing kind: $error",
                error.contains("required. Received operation="),
            )
        }
        // A CHILD caller must not be handed the triplet form, nor a PROPERTY caller the child form.
        val childOnly = callThroughBridge(
            MPSNodeMcpToolset(), "mps_mcp_update_node",
            mapOf("operation" to McpJsonPrimitive("DELETE"), "kind" to McpJsonPrimitive("CHILD")),
        )
        assertFalse(
            "a CHILD caller must not be sent to the triplet form: $childOnly",
            JsonParser.parseString(childOnly).asJsonObject.get("error").asString.contains("triplet"),
        )
        val propertyOnly = callThroughBridge(
            MPSNodeMcpToolset(), "mps_mcp_update_node",
            mapOf("operation" to McpJsonPrimitive("DELETE"), "kind" to McpJsonPrimitive("PROPERTY")),
        )
        assertFalse(
            "a PROPERTY caller must not be sent to SET CHILD: $propertyOnly",
            JsonParser.parseString(propertyOnly).asJsonObject.get("error").asString.contains("SET CHILD"),
        )
    }

    @Test
    fun `update_node names whichever selector is blank and never reports a supplied one as missing`() {
        // D28. The binder used to answer this with "No argument is passed for required parameter
        // 'kind'" — one wrong key named, none of the right ones.
        val cases = mapOf(
            emptyMap<String, McpJsonPrimitive>() to "operation and kind are required",
            mapOf("operation" to McpJsonPrimitive("ADD")) to "kind is required",
            mapOf("kind" to McpJsonPrimitive("CHILD")) to "operation is required",
        )
        for ((args, expectedSubject) in cases) {
            val response = callThroughBridge(MPSNodeMcpToolset(), "mps_mcp_update_node", args)
            val obj = JsonParser.parseString(response).asJsonObject
            assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
            assertEquals("INVALID_REQUEST", obj.get("code").asString)
            val error = obj.get("error").asString
            assertFalse(
                "the platform's missing-argument line must not reach the caller: $error",
                error.contains("No argument is passed for required parameter"),
            )
            assertTrue("must name only the blank selector(s) — expected '$expectedSubject': $error", error.startsWith(expectedSubject))
            assertFalse("a blank selector is not an unknown one: $error", error.contains("Unknown operation"))
            assertTrue("must echo what was received: $error", error.contains("Received operation="))
            assertTrue(
                "must name the valid pairs: $error",
                error.contains("Valid pairs: ADD CHILD, SET CHILD, SET PROPERTY, SET REFERENCE"),
            )
            // ADD is rejected for PROPERTY and REFERENCE, so the message must not advertise the
            // full cross product to a caller who has already guessed wrong once.
            assertTrue(
                "must say ADD is not valid for PROPERTY/REFERENCE: $error",
                error.contains("ADD is not valid for PROPERTY or REFERENCE"),
            )
            assertTrue(
                "must name the ADD CHILD keys, since omitting kind went with guessed key names: $error",
                listOf("nodeReference", "childRole", "childJson").all { error.contains(it) },
            )
            assertTrue("must name the near-misses: $error", error.contains("parentRef/nodeRef/role/target"))
        }
    }

    @Test
    fun `update_node ADD CHILD reports every missing key in one rejection`() {
        // D28's actual incident: `parentRef`/`role`/`target` — all three keys wrong at once. The
        // bridge drops all three as unknown, so the tool sees three nulls and must name all three
        // correct keys; answering one per call would cost three round trips.
        val response = callThroughBridge(
            MPSNodeMcpToolset(),
            "mps_mcp_update_node",
            mapOf(
                "operation" to McpJsonPrimitive("ADD"),
                "kind" to McpJsonPrimitive("CHILD"),
                "parentRef" to McpJsonPrimitive("r:00000000-0000-0000-0000-000000000000(dummy)/1"),
                "role" to McpJsonPrimitive("members"),
                "target" to McpJsonPrimitive("r:00000000-0000-0000-0000-000000000000(dummy)/2"),
            ),
        )
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        val error = obj.get("error").asString
        assertTrue("must name all three required keys: $error", error.contains("nodeReference, childRole and childJson are required for ADD CHILD"))
        assertTrue("must keep the copy-pasteable 'set to' phrasing: $error", error.contains("nodeReference set to the parent node's reference"))
        assertTrue("must name the parentRef/nodeRef near-miss: $error", error.contains("(not 'parentRef'/'nodeRef')"))
        assertTrue("must name the role near-miss: $error", error.contains("(not 'role')"))
        assertTrue("must name the json near-miss: $error", error.contains("(not 'json')"))
        // 'target' is NOT offered as a near-miss for nodeReference: in parse_java_and_insert it
        // names the node being replaced, whose counterpart is SET CHILD's childNodeRef. Sending
        // such a caller to ADD CHILD's parent would mis-route them into the wrong operation.
        val nodeReferenceClause = error.substringAfter("nodeReference set to").substringBefore(";")
        assertFalse(
            "must not map 'target' onto nodeReference: $nodeReferenceClause",
            nodeReferenceClause.contains("target"),
        )
        assertEquals(
            listOf("nodeReference", "childRole", "childJson"),
            obj.getAsJsonObject("details").getAsJsonArray("missingParameters").map { it.asString },
        )
    }

    @Test
    fun `update_node ADD CHILD uses the shared singular wording when only one key is missing`() {
        val response = callThroughBridge(
            MPSNodeMcpToolset(),
            "mps_mcp_update_node",
            mapOf(
                "operation" to McpJsonPrimitive("ADD"),
                "kind" to McpJsonPrimitive("CHILD"),
                "nodeReference" to McpJsonPrimitive("r:00000000-0000-0000-0000-000000000000(dummy)/1"),
                "childRole" to McpJsonPrimitive("members"),
            ),
        )
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertEquals(
            "childJson is required for ADD CHILD. Retry with childJson set to the child's JSON blueprint, " +
                    "or an absolute path to a temporary file holding it. This tool spells it 'childJson'; " +
                    "a value sent as 'json' never reaches it.",
            obj.get("error").asString,
        )
    }

    @Test
    fun `alter_nodes MOVE_CHILD names every missing parameter at once`() {
        // D49 / D99: MOVE_CHILD requires one of nodeReference/childNodeRef and position; omitting both
        // reports both requirements in a single rejection.
        val response = callThroughBridge(
            MPSNodeMcpToolset(),
            "mps_mcp_alter_nodes",
            mapOf(
                "operation" to McpJsonPrimitive("MOVE_CHILD"),
                "parameters" to McpJsonPrimitive("""{"childRole":"propertyDeclaration"}"""),
            ),
        )
        assertMissingParameterKeys(response, listOf("one of nodeReference/childNodeRef", "position"))
        assertEquals(
            "one of nodeReference/childNodeRef and position are required in 'parameters' for MOVE_CHILD. Retry with " +
                "one of nodeReference/childNodeRef set to the reference of the child to move (childNodeRef, or " +
                "nodeReference when childNodeRef is omitted; when both are passed, nodeReference is the parent " +
                "node's reference); position set to the 0-based target index, or -1 to move to the end.",
            JsonParser.parseString(response).asJsonObject.get("error").asString,
        )
    }

    @Test
    fun `every node operation rejects every absent required key in one rejection`() {
        val toolset = MPSNodeMcpToolset()
        val dummyModel = DUMMY_NODE_REF.substringBeforeLast('/')
        // Per operation: what `{}` lacks, and a payload carrying just the required keys, all
        // unresolvable. The coverage asserts make a new operation fail here until it is listed.
        val queries = listOf(
            MPSQueryOperation.GET_PARENT, MPSQueryOperation.GET_ROOT, MPSQueryOperation.GET_MODEL_FOR_NODE,
            MPSQueryOperation.NODE_INDEX, MPSQueryOperation.SIBLINGS, MPSQueryOperation.GET_CHILD_ROLE,
            MPSQueryOperation.GET_TYPE, MPSQueryOperation.GET_EXPECTED_TYPE, MPSQueryOperation.FIND_USAGES,
        ).associateWith { listOf("nodeReference") to """{"nodeReference":"$DUMMY_NODE_REF"}""" } +
            (MPSQueryOperation.FIND_INSTANCES to (listOf("one of conceptRef/conceptRefs") to """{"conceptRef":"$NO_SUCH_CONCEPT"}"""))
        assertEquals(MPSQueryOperation.entries.toSet(), queries.keys)
        for ((operation, expectation) in queries) {
            val (missing, onlyRequired) = expectation
            assertMissingParameterKeys(runTool(toolset) { it.mps_mcp_query_nodes(operation, "{}") }, missing)
            assertPastMissingParameterKeys(operation.name, runTool(toolset) { it.mps_mcp_query_nodes(operation, onlyRequired) })
        }

        val alterations = mapOf(
            MPSAlterOperation.MOVE_CHILD to (listOf("one of nodeReference/childNodeRef", "position") to
                """{"childNodeRef":"$DUMMY_NODE_REF","position":0}"""),
            MPSAlterOperation.MOVE_NODE_TO_PARENT to (listOf("nodeReference", "one of newParentRef/modelReference") to
                """{"nodeReference":"$DUMMY_NODE_REF","modelReference":"$dummyModel"}"""),
            MPSAlterOperation.COPY_NODE to (listOf("nodeReference") to """{"nodeReference":"$DUMMY_NODE_REF"}"""),
            MPSAlterOperation.FIX_REFERENCES to (listOf("nodeReference") to """{"nodeReference":"$DUMMY_NODE_REF"}"""),
        )
        // MAKE keeps its own MAKE_INPUT_INVALID rejection, which carries the expectedParameters map.
        assertEquals(MPSAlterOperation.entries.toSet(), alterations.keys + MPSAlterOperation.MAKE)
        for ((operation, expectation) in alterations) {
            val (missing, onlyRequired) = expectation
            assertMissingParameterKeys(runTool(toolset) { it.mps_mcp_alter_nodes(operation, "{}") }, missing)
            assertPastMissingParameterKeys(operation.name, runTool(toolset) { it.mps_mcp_alter_nodes(operation, onlyRequired) })
        }
    }

    @Test
    fun `MOVE_NODE_TO_PARENT requires role only together with newParentRef`() {
        val toolset = MPSNodeMcpToolset()
        fun move(parameters: String) = runTool(toolset) { it.mps_mcp_alter_nodes(MPSAlterOperation.MOVE_NODE_TO_PARENT, parameters) }
        assertMissingParameterKeys(move("""{"newParentRef":"$DUMMY_NODE_REF"}"""), listOf("nodeReference", "role"))
        assertMissingParameterKeys(move("""{"nodeReference":"$DUMMY_NODE_REF"}"""), listOf("one of newParentRef/modelReference"))
        assertPastMissingParameterKeys(
            "MOVE_NODE_TO_PARENT",
            move("""{"nodeReference":"$DUMMY_NODE_REF","newParentRef":"$DUMMY_NODE_REF","role":"kid"}"""),
        )
    }

    @Test
    fun `a required key counts as present under an alias, as an empty string, or ill-typed`() {
        val toolset = MPSNodeMcpToolset()
        fun missing(parameters: String): List<String> {
            val obj = JsonParser.parseString(runTool(toolset) { it.mps_mcp_alter_nodes(MPSAlterOperation.MOVE_CHILD, parameters) }).asJsonObject
            return obj.getAsJsonObject("details")?.getAsJsonArray("missingParameters")?.map { it.asString }.orEmpty()
        }
        assertEquals(listOf("position"), missing("""{"nodeRef":"$DUMMY_NODE_REF"}"""))
        assertEquals(listOf("position"), missing("""{"childNodeReference":"$DUMMY_NODE_REF"}"""))
        assertEquals(listOf("one of nodeReference/childNodeRef", "position"), missing("""{"nodeRef":null,"childRole":"","childNodeRef":null,"position":null}"""))
        assertEquals(listOf("position"), missing("""{"childNodeRef":"","position":null}"""))
        assertEquals(listOf("one of nodeReference/childNodeRef"), missing("""{"childNodeRef":null,"position":"end"}"""))
        assertEquals(listOf("position"), missing("""{"childNodeRef":["x"],"position":null}"""))
        // Two spellings of one key do not hide another absent key: the missing-key check answers first.
        assertEquals(listOf("position"), missing("""{"nodeReference":"x","nodeRef":"x"}"""))
        // Once nothing is absent, the typed read rejects the duplicate spelling itself.
        val duplicate = JsonParser.parseString(runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.MOVE_CHILD, """{"nodeReference":"x","nodeRef":"x","position":0}""")
        }).asJsonObject
        assertFalse("duplicate spelling must be rejected: $duplicate", duplicate.get("ok").asBoolean)
        val duplicateError = duplicate.get("error").asString
        assertTrue(duplicateError, duplicateError.contains("same parameter under different spellings"))
        assertTrue(duplicateError, duplicateError.contains("Keep 'nodeReference' and remove 'nodeRef'"))
    }

    @Test
    fun `alter_nodes MAKE without parameters says the arguments belong inside the object`() {
        // D29. The study call put MAKE's own arguments at the top level, where the binder drops
        // them; it then failed the call for the missing `parameters` argument without ever saying
        // that is where they belong.
        val response = callThroughBridge(
            MPSNodeMcpToolset(),
            "mps_mcp_alter_nodes",
            mapOf(
                "operation" to McpJsonPrimitive("MAKE"),
                "rebuild" to McpJsonPrimitive(true),
                "moduleName" to McpJsonPrimitive("mcp.study.kitchen"),
            ),
        )
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        // MAKE input rejections all carry MAKE_INPUT_INVALID; a missing blob must not be the one
        // that lands in a different errorCode class (the D14b contract).
        assertEquals("MAKE_INPUT_INVALID", obj.get("code").asString)
        val error = obj.get("error").asString
        assertFalse(
            "the platform's missing-argument line must not reach the caller: $error",
            error.contains("No argument is passed for required parameter"),
        )
        assertTrue("must name the parameter: $error", error.contains("'parameters' is required for MAKE"))
        assertTrue("must say the arguments go inside it: $error", error.contains("belong inside that object"))
        assertTrue(
            "must list the MAKE keys: $error",
            listOf("models", "modules", "wholeProject", "rebuild").all { error.contains(it) },
        )
        assertTrue("must name the dropped top-level near-miss: $error", error.contains("'moduleName'"))
        assertTrue("must say a top-level send is dropped: $error", error.contains("dropped before the call reaches this tool"))
        assertTrue("must carry the machine-readable schema: $response", obj.getAsJsonObject("details").has("expectedParameters"))
    }

    @Test
    fun `alter_nodes MOVE_CHILD without parameters names its own keys and not the MAKE schema`() {
        val response = callThroughBridge(
            MPSNodeMcpToolset(),
            "mps_mcp_alter_nodes",
            mapOf("operation" to McpJsonPrimitive("MOVE_CHILD")),
        )
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        val error = obj.get("error").asString
        assertTrue("must name the parameter: $error", error.contains("'parameters' is required for MOVE_CHILD"))
        assertTrue(
            "must name MOVE_CHILD's own keys: $error",
            listOf("nodeReference", "childRole", "childNodeRef", "position").all { error.contains(it) },
        )
        assertFalse(
            "MAKE's schema must not leak into another operation's rejection: $error",
            error.contains("wholeProject") || error.contains("modules"),
        )
    }

    @Test
    fun `alter_nodes answers a bare JSON null for parameters like an omitted one`() {
        // The JsonOrText serializer maps a JSON null to the empty string, the same state as an
        // omitted argument, so both have to land on the same in-tool rejection. FIX_REFERENCES was
        // never the operation that crashed on this — `rejectUnknownParameterKeys` already answered
        // a null blob for every operation with a key list. MAKE, which has none, is the one that
        // dereferenced it; this case pins the uniform answer rather than a former crash.
        val response = callThroughBridge(
            MPSNodeMcpToolset(),
            "mps_mcp_alter_nodes",
            mapOf("operation" to McpJsonPrimitive("FIX_REFERENCES"), "parameters" to McpJsonNull),
        )
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertTrue(
            "must be the in-tool rejection, not an internal failure: ${obj.get("error").asString}",
            obj.get("error").asString.contains("'parameters' is required for FIX_REFERENCES"),
        )
    }

    @Test
    fun `update_node and alter_nodes still accept a well-formed call through the bridge`() {
        // The happy path is otherwise only covered by direct Kotlin calls, which cannot see the
        // binder. Since this change altered both signatures, one end-to-end bridge call per tool
        // guards against the defaults having broken ordinary dispatch — a blank-selector or
        // missing-parameters rejection here would mean the supplied arguments never bound.
        val enumRef = createColorEnum()
        val added = callThroughBridge(
            MPSNodeMcpToolset(),
            "mps_mcp_update_node",
            mapOf(
                "operation" to McpJsonPrimitive("ADD"),
                "kind" to McpJsonPrimitive("CHILD"),
                "nodeReference" to McpJsonPrimitive(enumRef),
                "childRole" to McpJsonPrimitive("members"),
                "childJson" to McpJsonPrimitive(memberJson("BRIDGED")),
            ),
        )
        assertOk(added)
        readOnRepo {
            assertTrue(
                "the bridged ADD CHILD must really have inserted: $added",
                membersOf(enumRef).mapNotNull { it.name }.contains("BRIDGED"),
            )
        }

        val fixed = callThroughBridge(
            MPSNodeMcpToolset(),
            "mps_mcp_alter_nodes",
            mapOf(
                "operation" to McpJsonPrimitive("FIX_REFERENCES"),
                "parameters" to McpJsonPrimitive("""{"nodeReference":"$enumRef"}"""),
            ),
        )
        assertOk(fixed)
    }

    @Test
    fun `print_node rejects an unknown format quoting the rejected value`() {
        // D32: `format` is a free String — a Kotlin enum at the tool boundary throws
        // SerializationException in the framework's pre-call decode (see
        // AbstractOps.resolveOperationOrNull's KDoc for why every selector here takes a String) —
        // so a plausible fourth literal can always be guessed. The rejection carries the allowed
        // set because nothing in the schema can.
        val response = callThroughBridge(
            MPSNodeMcpToolset(),
            "mps_mcp_print_node",
            mapOf(
                "nodeReference" to McpJsonPrimitive("r:00000000-0000-0000-0000-000000000000(dummy)/1"),
                "format" to McpJsonPrimitive("structural"),
            ),
        )
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertEquals(
            "Invalid format 'structural'. Allowed values: JSON, HTML, PLAIN TEXT, IMAGE, AGENTIC VIEW",
            obj.get("error").asString,
        )
    }

    // ---------------------------------------------------------------------------------------
    // Study D43: every published parameter is Kotlin-optional, so an omitted required one is
    // answered by the tool — naming the key and the spellings that never reached it — instead of
    // the binder's "No argument is passed for required parameter 'x'".
    // ---------------------------------------------------------------------------------------

    /** Asserts a D43 missing-parameter envelope and returns its `error` text. */
    private fun assertMissingParameters(response: String, vararg expected: String): String {
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertEquals(
            expected.toList(),
            obj.getAsJsonObject("details").getAsJsonArray("missingParameters").map { it.asString },
        )
        val error = obj.get("error").asString
        assertFalse(
            "the platform's missing-argument line must not reach the caller: $error",
            error.contains("No argument is passed for required parameter"),
        )
        return error
    }

    @Test
    fun `query_nodes names parameters when the caller sent params`() {
        val error = assertMissingParameters(
            callThroughBridge(
                MPSNodeMcpToolset(), "mps_mcp_query_nodes",
                mapOf(
                    "operation" to McpJsonPrimitive("GET_PARENT"),
                    "params" to McpJsonPrimitive("""{"nodeReference":"r:00000000-0000-0000-0000-000000000000(dummy)/1"}"""),
                ),
            ),
            "parameters",
        )
        assertTrue(error, error.startsWith("parameters is required."))
        assertTrue("must name the dropped spelling: $error", error.contains("'params'"))
        assertTrue("must name the operation's own keys: $error", error.contains("GET_PARENT's arguments") && error.contains("nodeReference"))
        assertTrue("must say the arguments go inside the object: $error", error.contains("rather than at the top level"))
    }

    @Test
    fun `query_nodes reports a missing operation as missing, not unknown`() {
        val both = assertMissingParameters(
            callThroughBridge(MPSNodeMcpToolset(), "mps_mcp_query_nodes", emptyMap()),
            "operation", "parameters",
        )
        assertTrue(both, both.startsWith("operation and parameters are required."))
        assertFalse("a blank selector is not an unknown one: $both", both.contains("Unknown operation"))

        val opOnly = assertMissingParameters(
            callThroughBridge(
                MPSNodeMcpToolset(), "mps_mcp_query_nodes",
                mapOf(
                    "op" to McpJsonPrimitive("GET_ROOT"),
                    "parameters" to McpJsonPrimitive("""{"nodeReference":"r:00000000-0000-0000-0000-000000000000(dummy)/1"}"""),
                ),
            ),
            "operation",
        )
        assertTrue(opOnly, opOnly.startsWith("operation is required."))
        assertTrue("must name the dropped spelling: $opOnly", opOnly.contains("'op'"))
        assertTrue("must list the valid operations: $opOnly", opOnly.contains("FIND_INSTANCES") && opOnly.contains("GET_CHILD_ROLE"))
    }

    @Test
    fun `query_nodes answers an unknown operation before a blank parameters blob`() {
        // The caller who guessed a verb must fix that first; being told about `parameters` would
        // send them back with the same wrong operation (the D36 ordering).
        val response = callThroughBridge(
            MPSNodeMcpToolset(), "mps_mcp_query_nodes",
            mapOf("operation" to McpJsonPrimitive("LIST_ROOTS")),
        )
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertTrue(response, obj.get("error").asString.contains("Unknown operation 'LIST_ROOTS'"))
        assertFalse("an unknown operation is not a missing parameter: $response", obj.has("details"))
    }

    @Test
    fun `alter_nodes reports a missing operation and keeps D29 for a missing blob`() {
        val error = assertMissingParameters(
            callThroughBridge(
                MPSNodeMcpToolset(), "mps_mcp_alter_nodes",
                mapOf(
                    "action" to McpJsonPrimitive("MAKE"),
                    "parameters" to McpJsonPrimitive("""{"wholeProject":true}"""),
                ),
            ),
            "operation",
        )
        assertTrue(error, error.startsWith("operation is required."))
        assertTrue("must name the dropped spelling: $error", error.contains("'action'"))
        assertTrue("must list the valid operations: $error", error.contains("MOVE_CHILD") && error.contains("FIX_REFERENCES"))

        val both = assertMissingParameters(
            callThroughBridge(MPSNodeMcpToolset(), "mps_mcp_alter_nodes", emptyMap()),
            "operation", "parameters",
        )
        assertTrue(both, both.startsWith("operation and parameters are required."))
    }

    @Test
    fun `check_root_node_problems names nodeReference when the caller sent modelReference`() {
        // D33 already made the checker accept a model under `nodeReference`; the natural guess
        // `modelReference` used to die in the binder without that ever being said.
        val error = assertMissingParameters(
            callThroughBridge(
                MPSNodeMcpToolset(), "mps_mcp_check_root_node_problems",
                mapOf("modelReference" to McpJsonPrimitive(structureModelRef)),
            ),
            "nodeReference",
        )
        assertTrue(error, error.startsWith("nodeReference is required."))
        assertTrue("must say a model goes under nodeReference: $error", error.contains("model reference") && error.contains("no modelReference or moduleReference parameter"))

        val retried = callThroughBridge(
            MPSNodeMcpToolset(), "mps_mcp_check_root_node_problems",
            mapOf("nodeReference" to McpJsonPrimitive(structureModelRef)),
        )
        assertOk(retried)
    }

    @Test
    fun `check_root_node_problems names nodeReference when the caller sent moduleReference`() {
        val moduleRef = PersistenceFacade.getInstance().asString(language.moduleReference)
        val error = assertMissingParameters(
            callThroughBridge(
                MPSNodeMcpToolset(), "mps_mcp_check_root_node_problems",
                mapOf("moduleReference" to McpJsonPrimitive(moduleRef)),
            ),
            "nodeReference",
        )
        assertTrue("must name the dropped spelling: $error", error.contains("'moduleReference'"))
        assertTrue("must say a module goes under nodeReference: $error", error.contains("module reference or module name"))

        val retried = callThroughBridge(
            MPSNodeMcpToolset(), "mps_mcp_check_root_node_problems",
            mapOf("nodeReference" to McpJsonPrimitive(moduleRef)),
        )
        assertOk(retried)
        assertEquals("module", JsonParser.parseString(retried).asJsonObject.getAsJsonObject("details").get("scope").asString)
    }

    @Test
    fun `check_root_node_problems rejects unknown near-miss keys alongside nodeReference and tolerates JsonNull`() {
        // D63 + D158: an extra near-miss key sent alongside nodeReference is rejected up front
        // with INVALID_REQUEST and details.unknownParameters instead of being silently ignored;
        // a lone nodeReference or an explicit JsonNull reaches resolution normally without naming
        // any unsent near-miss key.
        val ghost = "r:00000000-0000-0000-0000-000000000000(ghost)/0"
        val withModelEnvelope = JsonParser.parseString(
            callThroughBridge(
                MPSNodeMcpToolset(), "mps_mcp_check_root_node_problems",
                mapOf("nodeReference" to McpJsonPrimitive(ghost), "modelReference" to McpJsonPrimitive(structureModelRef)),
            )
        ).asJsonObject
        assertFalse("unknown modelReference must be rejected: $withModelEnvelope", withModelEnvelope.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", withModelEnvelope.get("code").asString)
        assertEquals(
            listOf("modelReference"),
            withModelEnvelope.getAsJsonObject("details").getAsJsonArray("unknownParameters").map { it.asString },
        )
        val withModel = withModelEnvelope.get("error").asString
        assertTrue(withModel, withModel.contains("'modelReference' (did you mean 'nodeReference'?)"))
        assertFalse(withModel, withModel.contains("'moduleReference'"))

        val withModuleEnvelope = JsonParser.parseString(
            callThroughBridge(
                MPSNodeMcpToolset(), "mps_mcp_check_root_node_problems",
                mapOf("nodeReference" to McpJsonPrimitive(ghost), "moduleReference" to McpJsonPrimitive("some.module")),
            )
        ).asJsonObject
        assertFalse("unknown moduleReference must be rejected: $withModuleEnvelope", withModuleEnvelope.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", withModuleEnvelope.get("code").asString)
        assertEquals(
            listOf("moduleReference"),
            withModuleEnvelope.getAsJsonObject("details").getAsJsonArray("unknownParameters").map { it.asString },
        )
        val withModule = withModuleEnvelope.get("error").asString
        assertTrue(withModule, withModule.contains("'moduleReference' (did you mean 'nodeReference'?)"))
        assertFalse(withModule, withModule.contains("'modelReference'"))

        val aloneEnvelope = JsonParser.parseString(
            callThroughBridge(
                MPSNodeMcpToolset(), "mps_mcp_check_root_node_problems",
                mapOf("nodeReference" to McpJsonPrimitive(ghost)),
            )
        ).asJsonObject
        assertFalse("ghost reference must fail: $aloneEnvelope", aloneEnvelope.get("ok").asBoolean)
        assertEquals("NOT_FOUND", aloneEnvelope.get("code").asString)
        val alone = aloneEnvelope.get("error").asString
        assertFalse(alone, alone.contains("Unknown parameter"))

        val withNull = expectErr(callThroughBridge(
            MPSNodeMcpToolset(), "mps_mcp_check_root_node_problems",
            mapOf("nodeReference" to McpJsonPrimitive(ghost), "modelReference" to McpJsonNull),
        ))
        assertFalse("a key sent as null must be tolerated: $withNull", withNull.contains("Unknown parameter"))
    }

    @Test
    fun `check_root_node_problems rejects an extra near-miss key instead of silently checking only nodeReference`() {
        // D158: even when nodeReference is valid, an extra non-null modelReference is rejected
        // rather than silently dropped with ok:true.
        val response = callThroughBridge(
            MPSNodeMcpToolset(), "mps_mcp_check_root_node_problems",
            mapOf("nodeReference" to McpJsonPrimitive(structureModelRef), "modelReference" to McpJsonPrimitive("other.model")),
        )
        val envelope = JsonParser.parseString(response).asJsonObject
        assertFalse("extra modelReference must be rejected: $response", envelope.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", envelope.get("code").asString)
        assertEquals(
            listOf("modelReference"),
            envelope.getAsJsonObject("details").getAsJsonArray("unknownParameters").map { it.asString },
        )
        assertTrue(envelope.get("error").asString, envelope.get("error").asString.contains("'modelReference' (did you mean 'nodeReference'?)"))
    }

    @Test
    fun `print_node rejects unknown optional keys with hints and tolerates projectPath and JsonNull`() {
        // D158: depth/outputFile alongside a valid nodeReference must fail with INVALID_REQUEST
        // and details.unknownParameters rather than silently printing defaults.
        val enumRef = createColorEnum()
        val rejected = JsonParser.parseString(
            callThroughBridge(
                MPSNodeMcpToolset(), "mps_mcp_print_node",
                mapOf(
                    "nodeReference" to McpJsonPrimitive(enumRef),
                    "format" to McpJsonPrimitive("AGENTIC VIEW"),
                    "depth" to McpJsonPrimitive(2),
                    "outputFile" to McpJsonPrimitive("/tmp/out.txt"),
                ),
            )
        ).asJsonObject
        assertFalse("unknown optional keys must be rejected: $rejected", rejected.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", rejected.get("code").asString)
        assertEquals(
            listOf("depth", "outputFile"),
            rejected.getAsJsonObject("details").getAsJsonArray("unknownParameters").map { it.asString },
        )
        val error = rejected.get("error").asString
        assertTrue("depth should suggest nodeDepth: $error", error.contains("'depth' (did you mean 'nodeDepth'?)"))
        assertTrue("outputFile must be named: $error", error.contains("'outputFile'"))

        val tolerated = callThroughBridge(
            MPSNodeMcpToolset(), "mps_mcp_print_node",
            mapOf(
                "nodeReference" to McpJsonPrimitive(enumRef),
                "format" to McpJsonPrimitive("AGENTIC VIEW"),
                "projectPath" to McpJsonPrimitive("/tmp/ignored-project-path"),
                "depth" to McpJsonNull,
            ),
        )
        assertOk(tolerated)
    }

    @Test
    fun `update_node rejects unknown optional keys after required checks and tolerates projectPath and JsonNull`() {
        // D158: index on a complete ADD CHILD is rejected with a did-you-mean suggestion for position,
        // without mutating the model; projectPath and explicit JsonNull are still tolerated.
        val enumRef = createColorEnum()
        val membersBefore = readOnRepo { membersOf(enumRef).size }

        val rejected = JsonParser.parseString(
            callThroughBridge(
                MPSNodeMcpToolset(), "mps_mcp_update_node",
                mapOf(
                    "operation" to McpJsonPrimitive("ADD"),
                    "kind" to McpJsonPrimitive("CHILD"),
                    "nodeReference" to McpJsonPrimitive(enumRef),
                    "childRole" to McpJsonPrimitive("members"),
                    "childJson" to McpJsonPrimitive(memberJson("SHOULD_NOT_LAND")),
                    "index" to McpJsonPrimitive(0),
                ),
            )
        ).asJsonObject
        assertFalse("unknown index parameter must be rejected: $rejected", rejected.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", rejected.get("code").asString)
        assertEquals(
            listOf("index"),
            rejected.getAsJsonObject("details").getAsJsonArray("unknownParameters").map { it.asString },
        )
        assertTrue(
            "index should suggest position: ${rejected.get("error").asString}",
            rejected.get("error").asString.contains("'index' (did you mean 'position'?)"),
        )
        assertEquals("rejected call must not mutate the model", membersBefore, readOnRepo { membersOf(enumRef).size })

        val tolerated = callThroughBridge(
            MPSNodeMcpToolset(), "mps_mcp_update_node",
            mapOf(
                "operation" to McpJsonPrimitive("ADD"),
                "kind" to McpJsonPrimitive("CHILD"),
                "nodeReference" to McpJsonPrimitive(enumRef),
                "childRole" to McpJsonPrimitive("members"),
                "childJson" to McpJsonPrimitive(memberJson("TOLERATED")),
                "projectPath" to McpJsonPrimitive("/tmp/ignored-project-path"),
                "index" to McpJsonNull,
            ),
        )
        assertOk(tolerated)
        assertEquals(membersBefore + 1, readOnRepo { membersOf(enumRef).size })
    }

    @Test
    fun `print_node names nodeReference when the caller sent nodeRef`() {
        val error = assertMissingParameters(
            callThroughBridge(
                MPSNodeMcpToolset(), "mps_mcp_print_node",
                mapOf(
                    "nodeRef" to McpJsonPrimitive("r:00000000-0000-0000-0000-000000000000(dummy)/1"),
                    // A bad format must not win over the missing key: the retry has to name it.
                    "format" to McpJsonPrimitive("structural"),
                ),
            ),
            "nodeReference",
        )
        assertTrue(error, error.startsWith("nodeReference is required."))
        assertTrue("must name the dropped spelling: $error", error.contains("'nodeRef'"))
        assertTrue("must say a model is not accepted: $error", error.contains("a model is not accepted"))
    }

    // ── MPS-40267: the stored reference text (resolveInfo) ─────────────────────────────────

    @Test
    fun `SET REFERENCE with a persistent target stores the target name as resolveInfo`() {
        val (derivedRef, otherRef) = createExtendsFixture()

        assertOk(setExtends(derivedRef, otherRef))

        assertEquals("Other", extendsResolveInfo(derivedRef))
    }

    @Test
    fun `SET REFERENCE persists the resolve attribute of the new target`() {
        val (derivedRef, otherRef) = createExtendsFixture()

        assertOk(setExtends(derivedRef, otherRef))

        val persisted = readOnRepo {
            (structureModel.source as FileDataSource).file.openInputStream().use { String(it.readAllBytes()) }
        }
        assertTrue("the saved model must carry the new reference text", persisted.contains("resolve=\"Other\""))
    }

    @Test
    fun `renaming a referenced node refreshes the resolveInfo of a same-model reference`() {
        val (derivedRef, _) = createExtendsFixture()
        val baseRef = readOnRepo { PersistenceFacade.getInstance().asString(structureModel.rootNodes.single { it.name == "Base" }.reference) }
        assertEquals("Base", extendsResolveInfo(derivedRef))

        assertOk(runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY, properties = listOf(listOf(baseRef, "name", "BaseRenamed")))
        })

        assertEquals("BaseRenamed", extendsResolveInfo(derivedRef))
    }

    @Test
    fun `FIX_REFERENCES refreshes a stale resolveInfo without counting it as a fix`() {
        val (derivedRef, _) = createExtendsFixture()
        // A stale text that names another in-scope node: resolving by it would repoint the reference.
        executeCommand {
            (extendsReference(resolveNodeRef(derivedRef)) as StaticReference).resolveInfo = "Other"
        }

        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.FIX_REFERENCES, """{ "nodeReference": "$derivedRef" }""")
        }
        assertOk(response)

        assertEquals("Base", extendsResolveInfo(derivedRef))
        readOnRepo { assertEquals("Base", extendsReference(resolveNodeRef(derivedRef)).targetNode?.name) }
        val counts = payloadObjectFromOkData(response)
        assertEquals("a text refresh is neither a fix nor a repoint: $response", 0, counts.get("fixed").asInt + counts.get("repointed").asInt)
    }

    @Test
    fun `a reference built from a blueprint carries the target name before any save`() {
        // The tool saves refresh every text, so this unsaved path is the one that pins the write itself.
        val baseRef = createConceptRoot("Base")
        val blueprint = JsonParser.parseString(
            """{ "concept": "$CONCEPT_DECL", "references": [ { "role": "extends", "targetReference": "$baseRef" } ] }"""
        ).asJsonObject

        val text = readOnRepo {
            val node = BlueprintProbe().typeOperand(blueprint, myProject)
            (extendsReference(node) as jetbrains.mps.smodel.SReference).resolveInfo
        }

        assertEquals("Base", text)
    }

    @Test
    fun `check_root_node_problems warns when perRoot is passed with a node reference`() {
        val conceptRef = createConceptRoot("SingleRootPerRootCheck")
        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_check_root_node_problems(conceptRef, perRoot = true)
        }
        val envelope = JsonParser.parseString(response).asJsonObject
        assertTrue("expected clean ok envelope: $response", envelope.get("ok").asBoolean)
        val warnings = envelope.getAsJsonArray("warnings")?.map { it.asString }.orEmpty()
        assertTrue(
            "must warn that perRoot is ignored for a node reference: $warnings",
            warnings.any { it.contains("perRoot applies only to model and module references") },
        )
    }

    @Test
    fun `print_node JSON round-trips StringLiteral value through SET PROPERTY without double escaping`() {
        val solution = createSolution()
        val javaModel = createModel(solution, "${solution.moduleName}.strings")
        val javaModelRef = modelRefOf(javaModel)
        assertOk(runTool(MPSModelMcpToolset()) {
            it.mps_mcp_model_used_language(
                modelReference = javaModelRef,
                usedLanguage = "jetbrains.mps.baseLanguage",
                kind = "language",
                operation = "ADD",
            )
        })
        assertOk(runTool(MPSModelMcpToolset()) {
            it.mps_mcp_model_dependency(
                modelReference = javaModelRef,
                targetModels = JsonOrText("6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.lang(JDK/)"),
                operation = "ADD",
            )
        })
        val javaToolset = MPSJavaMcpToolset()
        val nodeToolset = MPSNodeMcpToolset()

        val seedRequest = com.google.gson.JsonObject().apply {
            addProperty("code", """class Esc { String s = "line1\n\"quoted\""; }""")
            addProperty("featureKind", "CLASS")
            add("insert", com.google.gson.JsonObject().apply {
                addProperty("mode", "root")
                addProperty("modelRef", javaModelRef)
            })
        }.toString()
        val seeded = runTool(javaToolset) {
            it.mps_mcp_parse_java_and_insert(seedRequest)
        }
        assertOk(seeded)
        val literalRef = readOnRepo {
            val root = javaModel.rootNodes.single { it.name == "Esc" }
            val lit = jetbrains.mps.lang.smodel.generator.smodelAdapter.SNodeOperations.getNodeDescendants(root, null, false, emptyArray())
                .single { it.concept.name == "StringLiteral" }
            PersistenceFacade.getInstance().asString(lit.reference)
        }
        val originalStored = readOnRepo { resolveNodeRef(literalRef).getPropertyByName("value") }
        val printed = runTool(nodeToolset) { it.mps_mcp_print_node(literalRef, deep = false, format = "JSON") }
        val printedObj = JsonParser.parseString(printed).asJsonObject.get("data").asNodeInfo()
        val printedValue = printedObj.getAsJsonArray("properties")
            .map { it.asJsonObject }
            .single { it.get("name").asString == "value" }
            .get("value").asString
        assertEquals("JSON print_node must emit exact stored StringLiteral.value", originalStored, printedValue)

        assertOk(runTool(nodeToolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY, properties = listOf(listOf(literalRef, "value", printedValue)))
        })
        assertEquals("round-trip through SET PROPERTY must not double-escape", originalStored, readOnRepo { resolveNodeRef(literalRef).getPropertyByName("value") })
    }

    @Test
    fun `typeOperandNode honors edited value when isDefault true remains on an enum property`() {
        val targetRef = createConceptRoot("TypeOperandTarget")
        val probe = BlueprintProbe()
        val editedBlueprint = JsonParser.parseString(
            """
            {
              "concept": "jetbrains.mps.lang.structure.structure.LinkDeclaration",
              "properties": [
                { "name": "role", "value": "items" },
                { "name": "metaClass", "value": "aggregation", "isDefault": true },
                { "name": "sourceCardinality", "value": "_0__1", "isDefault": true }
              ],
              "references": [
                { "role": "target", "targetReference": "$targetRef" }
              ]
            }
            """.trimIndent()
        ).asJsonObject

        readOnRepo {
            val built = probe.typeOperand(editedBlueprint, myProject)
            val metaClassProp = built.concept.properties.single { it.name == "metaClass" }
            val cardinalityProp = built.concept.properties.single { it.name == "sourceCardinality" }
            assertTrue(
                "edited non-default enum value must apply even when isDefault:true remains",
                org.jetbrains.mps.openapi.model.SNodeAccessUtil.hasProperty(built, metaClassProp),
            )
            assertEquals(
                "aggregation",
                (org.jetbrains.mps.openapi.model.SNodeAccessUtil.getPropertyValue(built, metaClassProp) as org.jetbrains.mps.openapi.language.SEnumerationLiteral).name,
            )
            assertFalse(
                "unedited default enum literal with isDefault:true must remain unset",
                org.jetbrains.mps.openapi.model.SNodeAccessUtil.hasProperty(built, cardinalityProp),
            )
        }
    }

    // ── D114: scoped short concept name disambiguation ────────────────────────────────────

    @Test
    fun `add-node-child resolves an unambiguous in-scope short concept name with warning and no extra language import`() {
        val solution = createSolution()
        val model = createModel(solution, "${solution.moduleName}.dfonly")
        val modelRef = modelRefOf(model)
        val modelToolset = MPSModelMcpToolset()
        assertOk(runTool(modelToolset) { it.mps_mcp_model_used_language(modelRef, "jetbrains.mps.lang.dataFlow", "language", "ADD") })
        assertOk(runTool(modelToolset) { it.mps_mcp_model_used_language(modelRef, "jetbrains.mps.baseLanguage", "language", "ADD") })

        val rootToolset = MPSRootNodeMcpToolset()
        val builderJson = """
            {
              "concept": "jetbrains.mps.lang.dataFlow.structure.DataFlowBuilderDeclaration",
              "children": [{
                "role": "builderBlock",
                "nodes": [{
                  "concept": "jetbrains.mps.lang.dataFlow.structure.BuilderBlock",
                  "children": [{
                    "role": "body",
                    "nodes": [{
                      "concept": "jetbrains.mps.baseLanguage.structure.StatementList",
                      "children": [{
                        "role": "statement",
                        "nodes": [{
                          "concept": "jetbrains.mps.baseLanguage.structure.ExpressionStatement",
                          "children": [{
                            "role": "expression",
                            "nodes": [{ "concept": "jetbrains.mps.baseLanguage.structure.DotExpression" }]
                          }]
                        }]
                      }]
                    }]
                  }]
                }]
              }]
            }
        """.trimIndent()
        assertOk(runTool(rootToolset) { it.mps_mcp_insert_root_node_from_json(modelRef, JsonOrText(builderJson), dryRun = false) })
        val dotRef = readOnRepo {
            val root = model.rootNodes.single()
            val dot = jetbrains.mps.lang.smodel.generator.smodelAdapter.SNodeOperations.getNodeDescendants(root, null, false, emptyArray())
                .single { it.concept.name == "DotExpression" }
            PersistenceFacade.getInstance().asString(dot.reference)
        }

        val addResp = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = dotRef, childRole = "operand",
                childJson = """{ "concept": "NodeParameter" }""",
            )
        }
        val env = JsonParser.parseString(addResp).asJsonObject
        assertTrue("expected ok=true: $addResp", env.get("ok").asBoolean)
        val warnings = env.getAsJsonArray("warnings")?.map { it.asString }.orEmpty()
        assertTrue(
            "expected short-name resolution warning naming dataFlow NodeParameter: $warnings",
            warnings.any { it.contains("jetbrains.mps.lang.dataFlow.structure.NodeParameter") },
        )
        readOnRepo {
            val operand = resolveNodeRef(dotRef).children.single { it.containmentLink?.name == "operand" }
            assertEquals("jetbrains.mps.lang.dataFlow.structure.NodeParameter", operand.concept.language.qualifiedName + ".structure." + operand.concept.name)
            val used = (model as jetbrains.mps.smodel.SModelInternal).importedLanguageIds().map { it.qualifiedName }
            assertFalse("textGen must not be imported: $used", "jetbrains.mps.lang.textGen" in used)
        }
    }

    @Test
    fun `add-node-child rejects colliding in-scope short concept names and narrows by role when unique`() {
        val solution = createSolution()
        val model = createModel(solution, "${solution.moduleName}.collide")
        val modelRef = modelRefOf(model)
        val modelToolset = MPSModelMcpToolset()
        for (lang in listOf(
            "jetbrains.mps.baseLanguage",
            "jetbrains.mps.lang.dataFlow",
            "jetbrains.mps.lang.textGen",
            "jetbrains.mps.lang.migration",
            "jetbrains.mps.lang.script",
        )) {
            assertOk(runTool(modelToolset) { it.mps_mcp_model_used_language(modelRef, lang, "language", "ADD") })
        }

        val rootToolset = MPSRootNodeMcpToolset()
        val classJson = """
            {
              "concept": "jetbrains.mps.baseLanguage.structure.ClassConcept",
              "properties": [{ "name": "name", "value": "Host" }],
              "children": [{
                "role": "member",
                "nodes": [{
                  "concept": "jetbrains.mps.baseLanguage.structure.InstanceMethodDeclaration",
                  "properties": [{ "name": "name", "value": "m" }],
                  "children": [{
                    "role": "body",
                    "nodes": [{
                      "concept": "jetbrains.mps.baseLanguage.structure.StatementList",
                      "children": [{
                        "role": "statement",
                        "nodes": [{
                          "concept": "jetbrains.mps.baseLanguage.structure.ExpressionStatement",
                          "children": [{
                            "role": "expression",
                            "nodes": [{ "concept": "jetbrains.mps.baseLanguage.structure.DotExpression" }]
                          }]
                        }]
                      }]
                    }]
                  }]
                }]
              }]
            }
        """.trimIndent()
        val classRef = payloadObjectFromOkData(
            runTool(rootToolset) { it.mps_mcp_insert_root_node_from_json(modelRef, JsonOrText(classJson), dryRun = false) }
        ).get("reference").asString
        val (dotRef, stmtListRef) = readOnRepo {
            val root = resolveNodeRef(classRef)
            val all = jetbrains.mps.lang.smodel.generator.smodelAdapter.SNodeOperations.getNodeDescendants(root, null, false, emptyArray())
            val dot = all.single { it.concept.name == "DotExpression" }
            val stmtList = all.single { it.concept.name == "StatementList" }
            PersistenceFacade.getInstance().asString(dot.reference) to PersistenceFacade.getInstance().asString(stmtList.reference)
        }

        val nodeToolset = MPSNodeMcpToolset()
        // 1. Both dataFlow.NodeParameter and textGen.NodeParameter extend Expression -> ambiguous rejection.
        val ambiguous = JsonParser.parseString(runTool(nodeToolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = dotRef, childRole = "operand",
                childJson = """{ "concept": "NodeParameter" }""",
            )
        }).asJsonObject
        assertFalse("ambiguous NodeParameter must fail: $ambiguous", ambiguous.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", ambiguous.get("code").asString)
        val ambigError = ambiguous.get("error").asString
        assertTrue(ambigError, ambigError.contains("jetbrains.mps.lang.dataFlow.structure.NodeParameter"))
        assertTrue(ambigError, ambigError.contains("jetbrains.mps.lang.textGen.structure.NodeParameter"))
        val ambigCandidates = ambiguous.getAsJsonObject("details").getAsJsonArray("candidates").map { it.asString }
        assertEquals(
            listOf("jetbrains.mps.lang.dataFlow.structure.NodeParameter", "jetbrains.mps.lang.textGen.structure.NodeParameter"),
            ambigCandidates,
        )

        // Bare name in conceptReference must not bypass D114 ambiguity or scoping checks.
        val ambiguousByRef = JsonParser.parseString(runTool(nodeToolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = dotRef, childRole = "operand",
                childJson = """{ "concept": "NodeParameter", "conceptReference": "NodeParameter" }""",
            )
        }).asJsonObject
        assertFalse("ambiguous NodeParameter with bare conceptReference must fail: $ambiguousByRef", ambiguousByRef.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", ambiguousByRef.get("code").asString)
        assertEquals(
            listOf("jetbrains.mps.lang.dataFlow.structure.NodeParameter", "jetbrains.mps.lang.textGen.structure.NodeParameter"),
            ambiguousByRef.getAsJsonObject("details").getAsJsonArray("candidates").map { it.asString },
        )
        val bareRefOnly = JsonParser.parseString(runTool(nodeToolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = dotRef, childRole = "operand",
                childJson = """{ "conceptReference": "NodeParameter" }""",
            )
        }).asJsonObject
        assertFalse("bare conceptReference alone must fail: $bareRefOnly", bareRefOnly.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", bareRefOnly.get("code").asString)
        assertTrue(bareRefOnly.toString(), bareRefOnly.get("error").asString.contains("Concept reference 'NodeParameter' not found"))

        // 2. Role-narrowed 2-to-1: only lang.migration.MigrationScript extends ClassifierMember (ClassConcept).
        val narrowedResp = runTool(nodeToolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = classRef, childRole = "member",
                childJson = """{ "concept": "MigrationScript", "properties": [{ "name": "name", "value": "Inner" }] }""",
                dryRun = true,
            )
        }
        val narrowedEnv = JsonParser.parseString(narrowedResp).asJsonObject
        assertTrue("role-narrowed MigrationScript must succeed: $narrowedResp", narrowedEnv.get("ok").asBoolean)
        val narrowedWarnings = narrowedEnv.getAsJsonArray("warnings")?.map { it.asString }.orEmpty()
        assertTrue(
            "expected warning naming resolved lang.migration.MigrationScript: $narrowedWarnings",
            narrowedWarnings.any { it.contains("jetbrains.mps.lang.migration.structure.MigrationScript") },
        )

        // 3. Role-narrowed 2-to-0: neither MigrationScript extends Statement -> clear NoneAssignable error.
        val noneAssignable = JsonParser.parseString(runTool(nodeToolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = stmtListRef, childRole = "statement",
                childJson = """{ "concept": "MigrationScript" }""",
                dryRun = true,
            )
        }).asJsonObject
        assertFalse("neither MigrationScript is a Statement: $noneAssignable", noneAssignable.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", noneAssignable.get("code").asString)
        val noneErr = noneAssignable.get("error").asString
        assertTrue(noneErr, noneErr.contains("jetbrains.mps.lang.migration.structure.MigrationScript"))
        assertTrue(noneErr, noneErr.contains("jetbrains.mps.lang.script.structure.MigrationScript"))
        assertTrue(noneErr, noneErr.contains("Statement"))
    }

    @Test
    fun `add-node-child preserves D51 assignability hints and D116 interface errors and extended-language scope and rejects out-of-scope short names`() {
        val solution = createSolution()
        val model = createModel(solution, "${solution.moduleName}.hints")
        val modelRef = modelRefOf(model)
        assertOk(runTool(MPSModelMcpToolset()) {
            it.mps_mcp_model_used_language(modelRef, "jetbrains.mps.baseLanguage", "language", "ADD")
        })
        val classJson = """
            {
              "concept": "jetbrains.mps.baseLanguage.structure.ClassConcept",
              "properties": [{ "name": "name", "value": "HintHost" }],
              "children": [{
                "role": "member",
                "nodes": [{
                  "concept": "jetbrains.mps.baseLanguage.structure.InstanceMethodDeclaration",
                  "properties": [{ "name": "name", "value": "m" }],
                  "children": [{
                    "role": "body",
                    "nodes": [{ "concept": "jetbrains.mps.baseLanguage.structure.StatementList" }]
                  }]
                }]
              }]
            }
        """.trimIndent()
        val classRef = payloadObjectFromOkData(
            runTool(MPSRootNodeMcpToolset()) { it.mps_mcp_insert_root_node_from_json(modelRef, JsonOrText(classJson), dryRun = false) }
        ).get("reference").asString
        val stmtListRef = readOnRepo {
            val root = resolveNodeRef(classRef)
            val list = jetbrains.mps.lang.smodel.generator.smodelAdapter.SNodeOperations.getNodeDescendants(root, null, false, emptyArray())
                .single { it.concept.name == "StatementList" }
            PersistenceFacade.getInstance().asString(list.reference)
        }

        val nodeToolset = MPSNodeMcpToolset()
        // D51/D52: single in-scope match PlusExpression in statement role still surfaces ExpressionStatement wrapper hint.
        val plusErr = JsonParser.parseString(runTool(nodeToolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = stmtListRef, childRole = "statement",
                childJson = """{ "concept": "PlusExpression" }""",
                dryRun = true,
            )
        }).asJsonObject
        assertFalse(plusErr.toString(), plusErr.get("ok").asBoolean)
        assertEquals("INVALID_REFERENCE", plusErr.get("code").asString)
        val wrappers = plusErr.getAsJsonObject("details").getAsJsonArray("wrapperCandidates")
            .map { it.asJsonObject.get("concept").asString }
        assertTrue("expected ExpressionStatement wrapper hint: $wrappers", "jetbrains.mps.baseLanguage.structure.ExpressionStatement" in wrappers)

        // D116: single in-scope match INamedConcept (via extended lang.core) reports interface error, not "not found".
        val intfcErr = JsonParser.parseString(runTool(nodeToolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = stmtListRef, childRole = "statement",
                childJson = """{ "concept": "INamedConcept" }""",
                dryRun = true,
            )
        }).asJsonObject
        assertFalse(intfcErr.toString(), intfcErr.get("ok").asBoolean)
        assertTrue(intfcErr.toString(), intfcErr.get("error").asString.contains("is an interface concept; a node needs a concrete concept"))

        // SLanguageHierarchy extended language (lang.core extended by baseLanguage): BaseCommentAttribute resolves
        // without needing a direct lang.core import, and must not add lang.core to model.importedLanguageIds().
        val usedBefore = readOnRepo { (model as jetbrains.mps.smodel.SModelInternal).importedLanguageIds().map { it.qualifiedName }.toSet() }
        val commentResp = runTool(nodeToolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = classRef, childRole = "smodelAttribute",
                childJson = """{ "concept": "BaseCommentAttribute" }""",
                dryRun = false,
            )
        }
        val commentEnv = JsonParser.parseString(commentResp).asJsonObject
        assertTrue("extended lang.core BaseCommentAttribute must resolve: $commentResp", commentEnv.get("ok").asBoolean)
        assertTrue(
            "expected warning naming resolved lang.core.BaseCommentAttribute: $commentResp",
            commentEnv.getAsJsonArray("warnings")?.any { it.asString.contains("jetbrains.mps.lang.core.structure.BaseCommentAttribute") } == true,
        )
        val usedAfterComment = readOnRepo { (model as jetbrains.mps.smodel.SModelInternal).importedLanguageIds().map { it.qualifiedName }.toSet() }
        assertEquals("short-name resolution must not add new direct imports", usedBefore, usedAfterComment)

        // Out-of-scope bare name (NodeParameter not in baseLanguage): rejected with FQN suggestions, no import added.
        val outOfScope = JsonParser.parseString(runTool(nodeToolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = stmtListRef, childRole = "statement",
                childJson = """{ "concept": "NodeParameter" }""",
                dryRun = false,
            )
        }).asJsonObject
        assertFalse("out-of-scope bare NodeParameter must fail: $outOfScope", outOfScope.get("ok").asBoolean)
        assertTrue(outOfScope.toString(), outOfScope.get("error").asString.contains("not found in languages used by model"))
        val suggestions = outOfScope.getAsJsonObject("details")?.getAsJsonArray("suggestions")
            ?.map { it.asJsonObject.get("qualifiedName").asString }.orEmpty()
        assertTrue("expected out-of-scope FQN suggestions: $suggestions", suggestions.any { it.endsWith(".structure.NodeParameter") })
        val usedAfterMiss = readOnRepo { (model as jetbrains.mps.smodel.SModelInternal).importedLanguageIds().map { it.qualifiedName }.toSet() }
        assertEquals("failed bare name must never import unused languages", usedBefore, usedAfterMiss)

        // Out-of-scope bare name passed in conceptReference must also be rejected without auto-importing unused languages.
        val outOfScopeByRef = JsonParser.parseString(runTool(nodeToolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = stmtListRef, childRole = "statement",
                childJson = """{ "conceptReference": "NodeParameter" }""",
                dryRun = false,
            )
        }).asJsonObject
        assertFalse("out-of-scope bare conceptReference must fail: $outOfScopeByRef", outOfScopeByRef.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", outOfScopeByRef.get("code").asString)
        assertTrue(outOfScopeByRef.toString(), outOfScopeByRef.get("error").asString.contains("Concept reference 'NodeParameter' not found"))
        val refSuggestions = outOfScopeByRef.getAsJsonObject("details")?.getAsJsonArray("suggestions")
            ?.map { it.asJsonObject.get("qualifiedName").asString }.orEmpty()
        assertTrue("expected out-of-scope FQN suggestions for bare conceptReference: $refSuggestions", refSuggestions.any { it.endsWith(".structure.NodeParameter") })
        val usedAfterRefMiss = readOnRepo { (model as jetbrains.mps.smodel.SModelInternal).importedLanguageIds().map { it.qualifiedName }.toSet() }
        assertEquals("failed bare conceptReference must never import unused languages", usedBefore, usedAfterRefMiss)

        // Quoted numeric concept IDs must not bypass model scoping or auto-import out-of-scope languages.
        for (quotedNumericJson in listOf(
            """{ "concept": "1206442747519" }""",
            """{ "conceptReference": "1206442747519" }""",
        )) {
            val bad = JsonParser.parseString(runTool(nodeToolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                    nodeReference = stmtListRef, childRole = "statement",
                    childJson = quotedNumericJson,
                    dryRun = false,
                )
            }).asJsonObject
            assertFalse("quoted numeric ID $quotedNumericJson must fail: $bad", bad.get("ok").asBoolean)
        }
        val usedAfterQuotedNumeric = readOnRepo { (model as jetbrains.mps.smodel.SModelInternal).importedLanguageIds().map { it.qualifiedName }.toSet() }
        assertEquals("quoted numeric concept ID must never import unused languages", usedBefore, usedAfterQuotedNumeric)

        // Whitespace-only concept must fail as missing (INVALID_REQUEST), not NOT_FOUND.
        val blankConcept = JsonParser.parseString(runTool(nodeToolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = stmtListRef, childRole = "statement",
                childJson = """{ "concept": "   " }""",
                dryRun = true,
            )
        }).asJsonObject
        assertFalse("blank concept must fail: $blankConcept", blankConcept.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", blankConcept.get("code").asString)
        assertTrue(blankConcept.toString(), blankConcept.get("error").asString.contains("Missing 'concept' or 'conceptReference'"))

        val blankConceptUnloaded = JsonParser.parseString(runTool(nodeToolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = stmtListRef, childRole = "statement",
                childJson = """{ "concept": "   ", "conceptReference": "c:00000000-0000-0000-0000-000000000000/1", "conceptLoaded": false }""",
                dryRun = true,
            )
        }).asJsonObject
        assertEquals("INVALID_REQUEST", blankConceptUnloaded.get("code").asString)
        assertTrue(blankConceptUnloaded.toString(), blankConceptUnloaded.get("error").asString.contains("concept 'c:00000000-0000-0000-0000-000000000000/1'"))

        // Non-string primitives in concept / conceptReference (including a real numeric concept ID) must fail with
        // INVALID_REQUEST ("must be a string") and never resolve globally or auto-import unused languages.
        for (badChildJson in listOf(
            """{ "concept": true }""",
            """{ "concept": 42 }""",
            """{ "concept": 1206442747519 }""",
            """{ "conceptReference": true }""",
            """{ "conceptReference": 1206442747519 }""",
        )) {
            val bad = JsonParser.parseString(runTool(nodeToolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                    nodeReference = stmtListRef, childRole = "statement",
                    childJson = badChildJson,
                    dryRun = false,
                )
            }).asJsonObject
            assertFalse("non-string primitive $badChildJson must fail: $bad", bad.get("ok").asBoolean)
            assertEquals("INVALID_REQUEST", bad.get("code").asString)
            assertTrue("expected 'must be a string' for $badChildJson: $bad", bad.get("error").asString.contains("must be a string"))
        }
        val usedAfterBadPrimitive = readOnRepo { (model as jetbrains.mps.smodel.SModelInternal).importedLanguageIds().map { it.qualifiedName }.toSet() }
        assertEquals("non-string primitive concept must never import unused languages", usedBefore, usedAfterBadPrimitive)

        // Primitive coercion for properties[].value (numbers/booleans) must continue to work.
        val numericPropValue = JsonParser.parseString(runTool(nodeToolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = stmtListRef, childRole = "statement",
                childJson = """{ "concept": "jetbrains.mps.baseLanguage.structure.ExpressionStatement", "children": [{ "role": "expression", "nodes": [{ "concept": "jetbrains.mps.baseLanguage.structure.IntegerConstant", "properties": [{ "name": "value", "value": 42 }] }] }] }""",
                dryRun = true,
            )
        }).asJsonObject
        assertTrue("numeric primitive in properties[].value must still be accepted: $numericPropValue", numericPropValue.get("ok").asBoolean)
    }

    /** Concepts `Base`, `Other` and `Derived extends Base`; returns the references of `Derived` and `Other`. */
    private fun createExtendsFixture(): Pair<String, String> {
        createConceptRoot("Base")
        val otherRef = createConceptRoot("Other")
        val params = """
            {
              "structureModelRef": "$structureModelRef",
              "conceptsJson": [ { "name": "Derived", "extends": "Base" } ]
            }
        """.trimIndent()
        assertOk(runTool { it.mps_mcp_alter_structure(MPSStructureAlterOperation.CREATE_CONCEPTS, params) })
        val derivedRef = readOnRepo { PersistenceFacade.getInstance().asString(structureModel.rootNodes.single { it.name == "Derived" }.reference) }
        return derivedRef to otherRef
    }

    private fun setExtends(derivedRef: String, targetRef: String): String = runTool(MPSNodeMcpToolset()) {
        it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = listOf(listOf(derivedRef, "extends", targetRef)))
    }

    private fun extendsReference(node: SNode): SReference =
        node.references.single { it.link.name == "extends" }

    private fun extendsResolveInfo(derivedRef: String): String? =
        readOnRepo { (extendsReference(resolveNodeRef(derivedRef)) as jetbrains.mps.smodel.SReference).resolveInfo }

    /** node-info responses arrive as a JSON-string inside the `data` field; normalise either form. */
    private fun JsonElement.asNodeInfo(): JsonObject {
        return if (isJsonPrimitive) JsonParser.parseString(asString).asJsonObject else asJsonObject
    }

    private fun assertOk(response: String) {
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok=true envelope, got: $response", obj.get("ok").asBoolean)
    }

    private companion object {
        // The structure language's own hierarchy, used as the FIND_INSTANCES counting fixture:
        // ConceptDeclaration and InterfaceConceptDeclaration are both subconcepts of the abstract
        // AbstractConceptDeclaration, so a request naming several of them genuinely overlaps.
        private const val CONCEPT_DECL = "jetbrains.mps.lang.structure.structure.ConceptDeclaration"
        private const val INTERFACE_CONCEPT_DECL = "jetbrains.mps.lang.structure.structure.InterfaceConceptDeclaration"
        private const val ABSTRACT_CONCEPT_DECL = "jetbrains.mps.lang.structure.structure.AbstractConceptDeclaration"
        private const val ENUMERATION_DECL = "jetbrains.mps.lang.structure.structure.EnumerationDeclaration"
        private const val ENUMERATION_MEMBER_DECL = "jetbrains.mps.lang.structure.structure.EnumerationMemberDeclaration"
        private const val INAMED_CONCEPT = "jetbrains.mps.lang.core.structure.INamedConcept"
        private const val DUMMY_NODE_REF = "r:00000000-0000-0000-0000-000000000000(dummy)/1"
        private const val NO_SUCH_CONCEPT = "no.such.language.structure.NoSuchConcept"
    }
}

/** Exposes the protected [AbstractNodeOps.typeOperandNode], which builds a detached node and saves nothing. */
private class BlueprintProbe : AbstractNodeOps() {
    fun typeOperand(blueprint: JsonObject, project: MPSProject): SNode = typeOperandNode(blueprint, project, "$")
}
