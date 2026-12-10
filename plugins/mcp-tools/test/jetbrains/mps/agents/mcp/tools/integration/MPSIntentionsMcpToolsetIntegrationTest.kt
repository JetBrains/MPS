package jetbrains.mps.agents.mcp.tools.integration

import jetbrains.mps.agents.mcp.tools.*
import jetbrains.mps.agents.mcp.tools.unit.*

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import jetbrains.mps.intentions.IntentionsManager
import org.jetbrains.mps.openapi.model.SNode
import org.jetbrains.mps.openapi.persistence.PersistenceFacade
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * End-to-end integration tests for [MPSIntentionsMcpToolset] and the `quickFixes` /
 * `autoApplyQuickFixes` enrichment of `mps_mcp_check_root_node_problems`.
 *
 * The reliable, bundled checking-rule fix these tests lean on is
 * `jetbrains.mps.lang.structure.typesystem.GenerateConceptIds_QuickFix`, attached to the
 * "Concept id is not defined" error emitted by `check_AbstractConceptDeclaration_Ids`. A concept
 * with a blank `conceptId` provokes it deterministically; applying the fix regenerates the id.
 *
 * Not covered end-to-end (no deterministic bundled fixture exists): the Ambiguous error path of
 * `mps_mcp_apply_intention` (unit-tested in [IntentionsCandidateSelectionTest]) and the auto-apply
 * execution loop (unit-tested in [AbstractOpsAutoApplyQuickFixesTest]).
 */
class MPSIntentionsMcpToolsetIntegrationTest : McpIntegrationTestBase() {

    private val generateIdsFixFqn = "jetbrains.mps.lang.structure.typesystem.GenerateConceptIds_QuickFix"

    // Two bundled intentions on ConceptDeclaration used as fixtures: ToggleConceptAbstract flips the
    // `abstract` flag and is current-node-only; MakeRootable is available-in-child-nodes, so it lets
    // us prove ancestor listing from a child node.
    private val toggleAbstractIntentionId = "jetbrains.mps.lang.structure.intentions.ToggleConceptAbstract_Intention"

    // ── helpers ────────────────────────────────────────────────────────────────────────

    /** Blanks the `conceptId` of the concept at [conceptRef] to provoke the missing-id checker error. */
    private fun clearConceptId(conceptRef: String) {
        executeCommand {
            val node = PersistenceFacade.getInstance().createNodeReference(conceptRef).resolve(myProject.repository)
                ?: error("could not resolve $conceptRef")
            val prop = node.concept.properties.first { it.name == "conceptId" }
            node.setProperty(prop, null)
        }
    }

    private fun conceptIdOf(conceptRef: String): String? = readOnRepo {
        val node = PersistenceFacade.getInstance().createNodeReference(conceptRef).resolve(myProject.repository)!!
        node.getPropertyByName("conceptId")
    }

    /**
     * The intentions list tool returns its array inline in `data` up to `maxInlineBytes`, and as a
     * temp-file path above it; the base helper accepts both shapes.
     */
    private fun listEntries(response: String): JsonArray = payloadArrayFromOkData(response)

    private fun JsonArray.objects(): List<JsonObject> = map { it.asJsonObject }

    private fun listOn(nodeRef: String, includeAncestors: Boolean = true, includeQuickFixes: Boolean = true): List<JsonObject> =
        listEntries(runTool(MPSIntentionsMcpToolset()) {
            it.mps_mcp_list_node_intentions(nodeRef, includeAncestors = includeAncestors, includeQuickFixes = includeQuickFixes)
        }).objects()

    private fun booleanProp(nodeRef: String, propertyName: String): Boolean = readOnRepo {
        val node = PersistenceFacade.getInstance().createNodeReference(nodeRef).resolve(myProject.repository)!!
        node.getPropertyByName(propertyName) == "true"
    }

    /** Adds a PropertyDeclaration child under [conceptRef] and returns the child's persistent ref. */
    private fun addPropertyChildAndGetRef(conceptRef: String): String {
        val childJson = """
            { "concept": "jetbrains.mps.lang.structure.structure.PropertyDeclaration",
              "properties": [ { "name": "name", "value": "p1" } ] }
        """.trimIndent()
        val resp = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = conceptRef, childRole = "propertyDeclaration", childJson = childJson)
        }
        assertTrue("seeding a property child should succeed: $resp", JsonParser.parseString(resp).asJsonObject.get("ok").asBoolean)
        return readOnRepo {
            val concept = PersistenceFacade.getInstance().createNodeReference(conceptRef).resolve(myProject.repository)!!
            val child = concept.children.first()
            PersistenceFacade.getInstance().asString(child.reference)
        }
    }

    // ── tests ──────────────────────────────────────────────────────────────────────────

    @Test
    fun `list surfaces the missing-concept-id quick fix on the concept`() {
        val conceptRef = createConceptRoot("Foo")
        clearConceptId(conceptRef)

        val response = runTool(MPSIntentionsMcpToolset()) {
            it.mps_mcp_list_node_intentions(conceptRef)
        }
        val entries = listEntries(response).objects()

        val quickFix = entries.singleOrNull {
            it.get("type").asString == "quickFix" && it.get("id")?.asString == generateIdsFixFqn
        }
        assertTrue("expected a GenerateConceptIds quickFix entry; got: $entries", quickFix != null)
        assertEquals("ERROR", quickFix!!.get("kind").asString)
        assertEquals(conceptRef, quickFix.get("targetNode").asString)
        assertFalse("the id fix is not auto-applicable", quickFix.get("autoApplicable").asBoolean)
    }

    @Test
    fun `list returns well-formed intention entries including a known bundled intention`() {
        val conceptRef = createConceptRoot("Bar")
        val entries = listOn(conceptRef, includeQuickFixes = false)

        // Guard against a regression that silently returns nothing from the headless IntentionsManager.
        assertFalse("intention listing must not be empty for a concept", entries.isEmpty())
        // Every entry must carry the identifying fields the apply tool needs.
        for (entry in entries) {
            assertTrue("entry missing type: $entry", entry.has("type"))
            assertTrue("entry missing id: $entry", entry.has("id"))
            assertTrue("entry missing kind: $entry", entry.has("kind"))
            assertTrue("entry missing targetNode: $entry", entry.has("targetNode"))
        }
        val toggleAbstract = entries.singleOrNull {
            it.get("type").asString == "intention" && it.get("id").asString == toggleAbstractIntentionId
        }
        assertTrue(
            "a known bundled intention (ToggleConceptAbstract) should be offered on a concept; got $entries",
            toggleAbstract != null,
        )
        assertEquals("NORMAL", toggleAbstract!!.get("kind").asString)
    }

    @Test
    fun `list honours maxInlineBytes on both sides of the threshold`() {
        val conceptRef = createConceptRoot("Inl")

        // A fresh concept's intention listing is a few KB, well under the 20000-character default.
        val inline = runTool(MPSIntentionsMcpToolset()) {
            it.mps_mcp_list_node_intentions(conceptRef, includeQuickFixes = false)
        }
        val inlineEnvelope = JsonParser.parseString(inline).asJsonObject
        assertTrue("expected ok envelope: $inline", inlineEnvelope.get("ok").asBoolean)
        val inlineData = inlineEnvelope.get("data")
        assertTrue("a small listing must be inlined as a JSON array in `data`, got: $inlineData", inlineData.isJsonArray)
        assertTrue(
            "the inlined listing must carry ToggleConceptAbstract",
            inlineData.asJsonArray.objects().any { it.get("id").asString == toggleAbstractIntentionId },
        )

        val spilled = runTool(MPSIntentionsMcpToolset()) {
            it.mps_mcp_list_node_intentions(conceptRef, includeQuickFixes = false, maxInlineBytes = 1)
        }
        val path = extractFilePathFromData(spilled)
        assertTrue("`data` must be a temp-file path above maxInlineBytes: $path", File(path).isFile)
        assertEquals(
            "the saved listing must carry the same entries as the inline one",
            inlineData.asJsonArray.objects().map { it.get("id").asString }.toSet(),
            listEntries(spilled).objects().map { it.get("id").asString }.toSet(),
        )
    }

    @Test
    fun `apply a bundled intention toggles the concept abstract flag`() {
        val conceptRef = createConceptRoot("Togg")
        assertFalse("fresh concept starts non-abstract", booleanProp(conceptRef, "abstract"))

        val response = runTool(MPSIntentionsMcpToolset()) {
            it.mps_mcp_apply_intention(conceptRef, toggleAbstractIntentionId)
        }
        val data = expectOk(response)
        assertTrue("apply should report applied=true: $response", data.get("applied").asBoolean)
        assertEquals("intention", data.get("type").asString)
        // The intention actually ran: the `abstract` flag flipped on the model node.
        assertTrue("ToggleConceptAbstract must set abstract=true", booleanProp(conceptRef, "abstract"))
    }

    @Test
    fun `includeDisabled controls whether disabled intentions are listed`() {
        val conceptRef = createConceptRoot("Dis")
        val manager = IntentionsManager.getInstance()
        manager.disableIntention(toggleAbstractIntentionId)
        try {
            val hidden = listOn(conceptRef, includeQuickFixes = false).any {
                it.get("id").asString == toggleAbstractIntentionId
            }
            assertFalse("a disabled intention must be hidden with includeDisabled=false (default)", hidden)

            val shown = listEntries(runTool(MPSIntentionsMcpToolset()) {
                it.mps_mcp_list_node_intentions(conceptRef, includeDisabled = true, includeQuickFixes = false)
            }).objects().any { it.get("id").asString == toggleAbstractIntentionId }
            assertTrue("includeDisabled=true must surface the disabled intention", shown)
        } finally {
            manager.enableIntention(toggleAbstractIntentionId)
        }
    }

    @Test
    fun `includeAncestors adds ancestor-node intentions`() {
        val conceptRef = createConceptRoot("Anc")
        val childRef = addPropertyChildAndGetRef(conceptRef)

        // MakeRootable is available-in-child-nodes and applies to the ancestor ConceptDeclaration.
        val withAncestors = listOn(childRef, includeAncestors = true)
        assertTrue(
            "with includeAncestors=true, entries should include ones targeting the ancestor concept; got $withAncestors",
            withAncestors.any { it.get("targetNode").asString == conceptRef },
        )

        val withoutAncestors = listOn(childRef, includeAncestors = false)
        assertTrue(
            "with includeAncestors=false, no entry should target the ancestor concept; got $withoutAncestors",
            withoutAncestors.none { it.get("targetNode").asString == conceptRef },
        )
    }

    @Test
    fun `a child filter is judged with the caret on the queried node`() {
        // MakeClassFinal is available in child nodes, and its child filter admits only the class's
        // `visibility` child. Headless listing and apply must judge it as the editor does with the caret
        // on the queried node: offered from the visibility and on the class itself, not from a method.
        val makeFinalId = "jetbrains.mps.baseLanguage.intentions.MakeClassFinal_Intention"
        val model = createModel(createSolution(), "test.childfilter${System.nanoTime()}")
        val seeded = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"public class Filtered { public void m() {} }","featureKind":"CLASS","insert":{"mode":"root","modelRef":"${modelRefOf(model)}"}}"""
            )
        }
        expectOk(seeded)
        val (classRef, visibilityRef, methodRef) = readOnRepo {
            val cls = model.rootNodes.single()
            val refOf = { n: SNode -> PersistenceFacade.getInstance().asString(n.reference) }
            Triple(
                refOf(cls),
                refOf(cls.children.single { it.containmentLink?.name == "visibility" }),
                refOf(cls.children.single { it.containmentLink?.name == "member" }),
            )
        }

        val fromVisibility = listOn(visibilityRef, includeQuickFixes = false)
        assertTrue(
            "MakeClassFinal must be listed from the class's visibility, targeting the class; got $fromVisibility",
            fromVisibility.any { it.get("id").asString == makeFinalId && it.get("targetNode").asString == classRef },
        )
        val fromMethod = listOn(methodRef, includeQuickFixes = false)
        assertTrue(
            "the child filter hides MakeClassFinal from a method; got $fromMethod",
            fromMethod.none { it.get("id").asString == makeFinalId },
        )
        val onClass = listOn(classRef, includeQuickFixes = false)
        assertTrue(
            "on the class itself the filter does not apply; got $onClass",
            onClass.any { it.get("id").asString == makeFinalId },
        )

        val applied = runTool(MPSIntentionsMcpToolset()) { it.mps_mcp_apply_intention(classRef, makeFinalId) }
        assertTrue("apply on the class must succeed: $applied", expectOk(applied).get("applied").asBoolean)
        assertTrue("MakeClassFinal must set isFinal", booleanProp(classRef, "isFinal"))
    }

    @Test
    fun `check report carries quickFixes and apply_intention repairs the missing id`() {
        val conceptRef = createConceptRoot("Baz")
        clearConceptId(conceptRef)

        // 1. the check report must expose the fix on the problem
        val checkResponse = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_check_root_node_problems(conceptRef)
        }
        val reportText = payloadFromOkData(checkResponse).toString()
        assertTrue("check report should list quickFixes: $reportText", reportText.contains("\"quickFixes\""))
        assertTrue("check report should name the fix: $reportText", reportText.contains(generateIdsFixFqn))

        // 2. apply it by id and assert the response
        val applyResponse = runTool(MPSIntentionsMcpToolset()) {
            it.mps_mcp_apply_intention(conceptRef, generateIdsFixFqn)
        }
        val data = expectOk(applyResponse)
        assertTrue("apply should report applied=true: $applyResponse", data.get("applied").asBoolean)
        assertEquals("quickFix", data.get("type").asString)

        // 3. the id is regenerated → the problem is gone
        val newId = conceptIdOf(conceptRef)
        assertTrue("conceptId should be regenerated, was '$newId'", !newId.isNullOrBlank())
    }

    @Test
    fun `auto-apply mode returns an appliedQuickFixes detail`() {
        val conceptRef = createConceptRoot("Qux")
        clearConceptId(conceptRef)

        val response = runTool(MPSNodeMcpToolset()) {
            it.mps_mcp_check_root_node_problems(conceptRef, autoApplyQuickFixes = true)
        }
        val envelope = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", envelope.get("ok").asBoolean)
        // The problem survives (the id fix is not auto-applicable), so `data` carries a report —
        // inline for a small one, a temp-file path above the threshold (then deleted after the test).
        payloadFromOkData(response)
        // The bundled id fix is not auto-applicable, so the list may be empty — but the mechanism
        // must run and the detail must be present as an array (serialization + command path). The
        // execution path itself (apply/retry/termination/throw containment) is unit-tested in
        // AbstractOpsAutoApplyQuickFixesTest.
        val details = envelope.getAsJsonObject("details")
        assertTrue("auto-apply must report a details.appliedQuickFixes array: $response",
            details != null && details.get("appliedQuickFixes").isJsonArray)
    }

    @Test
    fun `apply with an unknown id yields NOT_FOUND with a re-list hint`() {
        val conceptRef = createConceptRoot("Quux")
        val response = runTool(MPSIntentionsMcpToolset()) {
            it.mps_mcp_apply_intention(conceptRef, "com.nonexistent.lang.intentions.Nope_Intention")
        }
        val error = expectErr(response)
        assertTrue("error should hint to re-list: $error", error.contains("mps_mcp_list_node_intentions"))
        val code = JsonParser.parseString(response).asJsonObject.get("code").asString
        assertEquals("NOT_FOUND", code)
    }

    // ── D43: missing-required-parameter rejections through the real bridge ────────────────
    // These go through callThroughBridge, not runTool: only the bridge's own argument binding
    // can observe a wrong-key spelling being silently dropped before the tool body runs.

    @Test
    fun `list_node_intentions names nodeReference when the caller sent node`() {
        val response = callThroughBridge(
            MPSIntentionsMcpToolset(), "mps_mcp_list_node_intentions",
            mapOf("node" to kotlinx.serialization.json.JsonPrimitive("r:00000000-0000-0000-0000-000000000000(ghost)/0")),
        )
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertEquals(listOf("nodeReference"), obj.getAsJsonObject("details").getAsJsonArray("missingParameters").map { it.asString })
        val error = obj.get("error").asString
        assertTrue(
            "must name the key and the dropped spelling: $error",
            error.startsWith("nodeReference is required.") && error.contains("'node'"),
        )
    }

    @Test
    fun `list_node_intentions succeeds once retried with the correct key`() {
        val conceptRef = createConceptRoot("BridgeList")
        val response = callThroughBridge(
            MPSIntentionsMcpToolset(), "mps_mcp_list_node_intentions",
            mapOf("nodeReference" to kotlinx.serialization.json.JsonPrimitive(conceptRef)),
        )
        assertTrue("expected ok envelope: $response", JsonParser.parseString(response).asJsonObject.get("ok").asBoolean)
    }

    @Test
    fun `apply_intention names both nodeReference and intentionId when the caller sent node and intention`() {
        val response = callThroughBridge(
            MPSIntentionsMcpToolset(), "mps_mcp_apply_intention",
            mapOf(
                "node" to kotlinx.serialization.json.JsonPrimitive("r:00000000-0000-0000-0000-000000000000(ghost)/1"),
                "intention" to kotlinx.serialization.json.JsonPrimitive(toggleAbstractIntentionId),
            ),
        )
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertEquals(
            listOf("nodeReference", "intentionId"),
            obj.getAsJsonObject("details").getAsJsonArray("missingParameters").map { it.asString },
        )
        val error = obj.get("error").asString
        assertTrue(
            "must name both keys and both dropped spellings: $error",
            error.contains("nodeReference") && error.contains("intentionId") &&
                error.contains("'node'") && error.contains("'intention'"),
        )
    }

    @Test
    fun `apply_intention succeeds once retried with the correct keys`() {
        val conceptRef = createConceptRoot("BridgeApply")
        val response = callThroughBridge(
            MPSIntentionsMcpToolset(), "mps_mcp_apply_intention",
            mapOf(
                "nodeReference" to kotlinx.serialization.json.JsonPrimitive(conceptRef),
                "intentionId" to kotlinx.serialization.json.JsonPrimitive(toggleAbstractIntentionId),
            ),
        )
        val data = expectOk(response)
        assertTrue("apply should report applied=true: $response", data.get("applied").asBoolean)
    }
}
