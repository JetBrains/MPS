package jetbrains.mps.agents.mcp.tools.integration

import jetbrains.mps.agents.mcp.tools.*
import jetbrains.mps.agents.mcp.tools.common.*

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import jetbrains.mps.project.Solution
import jetbrains.mps.project.modules.LanguageProducer
import jetbrains.mps.project.structure.modules.Dependency
import jetbrains.mps.smodel.Language
import jetbrains.mps.smodel.adapter.MetaAdapterByDeclaration
import jetbrains.mps.smodel.ModelImports
import jetbrains.mps.smodel.SModelInternal
import jetbrains.mps.smodel.SModelStereotype
import jetbrains.mps.smodel.SNodeUtil
import jetbrains.mps.smodel.adapter.structure.MetaAdapterFactory
import jetbrains.mps.smodel.adapter.structure.types.SConstrainedStringDatatypeAdapter
import jetbrains.mps.smodel.language.ConceptRegistry
import jetbrains.mps.smodel.runtime.ConstraintsDescriptor
import jetbrains.mps.smodel.runtime.base.BaseConstraintsDescriptor
import jetbrains.mps.smodel.runtime.base.BasePropertyConstraintsDescriptor
import jetbrains.mps.smodel.runtime.base.BaseReferenceConstraintsDescriptor
import jetbrains.mps.smodel.runtime.impl.BasicInitContext
import jetbrains.mps.util.SNodeOperations
import java.util.UUID
import org.jetbrains.mps.openapi.language.SAbstractConcept
import org.jetbrains.mps.openapi.language.SNamedElement
import org.jetbrains.mps.openapi.model.SModel
import org.jetbrains.mps.openapi.model.SNode
import org.jetbrains.mps.openapi.model.SNodeAccessUtil
import org.jetbrains.mps.openapi.module.SModule
import org.jetbrains.mps.openapi.persistence.PersistenceFacade
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.collections.listOf

/**
 * End-to-end integration tests for the MPSNodeMcpToolset operations that the
 * original `MPSNodeMcpToolsetIntegrationTest` does not yet cover:
 *  - property set/delete
 *  - reference set/delete
 *  - child replace/delete
 *  - `query_nodes` ops: `GET_PARENT`, `GET_ROOT`, `GET_MODEL_FOR_NODE`,
 *    `NODE_INDEX`, `SIBLINGS`, `GET_CHILD_ROLE`, `GET_TYPE`
 *  - `alter_nodes` ops: `MOVE_CHILD`, `MOVE_NODE_TO_PARENT`,
 *    `MAKE` (input validation, `saveTransientModels` and the `transientModels` block), `FIX_REFERENCES`,
 *  - `show_node_representation`, `print_node_json` (shallow + deep),
 *  - `check_root_node_problems` (clean root reports "no problems").
 */
class MPSNodeMcpToolsetExtendedIntegrationTest : McpIntegrationTestBase() {

    private val toolset = MPSNodeMcpToolset()

    private val propertyDeclarationFqn = "jetbrains.mps.lang.structure.structure.PropertyDeclaration"

    // ── property setters ──────────────────────────────────────────────────────────

    @Test
    fun `set_node_properties writes the listed properties in one call`() {
        val ref = createConceptRoot("PropHost")
        val response = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY,
                properties = listOf(
                    listOf(ref, "name", "Renamed"),
                    listOf(ref, "virtualPackage", "test.pkg"),
                ),
            )
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)

        readOnRepo {
            val node = resolveNode(ref)
            assertEquals("Renamed", node.name)
            assertEquals("test.pkg", node.getPropertyByName("virtualPackage"))
        }
    }

    @Test
    fun `set_node_properties rejects triplets shorter than 3 elements per-row`() {
        val ref = createConceptRoot("ShortTriplet")
        val response = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY, properties = listOf(listOf(ref, "name")))
        }
        // The envelope is ok=false due to the row failure.
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected ok=false envelope because of the failure: $response", obj.get("ok").asBoolean)
        val arr = obj.getAsJsonArray("data")
        assertEquals(1, arr.size())
        val rowObj = parseRowObject(arr.get(0))
        assertFalse("the short-triplet row must be an error envelope: $rowObj", rowObj.get("ok").asBoolean)
        assertTrue(rowObj.get("error").asString.contains("at least 3"))
    }

    @Test
    fun `delete_node_property clears the value`() {
        val ref = createConceptRoot("ToBlank")
        // First set virtualPackage to something
        runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY, properties = listOf(listOf(ref, "virtualPackage", "before")))
        }
        readOnRepo {
            assertEquals("before", resolveNode(ref).getPropertyByName("virtualPackage"))
        }
        val response = runTool(toolset) { it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY, properties = listOf(listOf(ref, "virtualPackage", null))) }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
        readOnRepo {
            assertNull(resolveNode(ref).getPropertyByName("virtualPackage"))
        }
    }

    @Test
    fun `delete_node_property on unknown property returns NOT_FOUND envelope`() {
        val ref = createConceptRoot("NoSuchProp")
        val response = runTool(toolset) { it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY, properties = listOf(listOf(ref, "no_such_property", null))) }
        val rowError = expectBatchRowError(response, 0)
        assertTrue("inner row error must mention 'not found', got: $rowError", rowError.contains("not found"))
        assertTrue(
            "the rejection lists the concept's properties, got: $rowError",
            rowError.substringAfter("; its properties are: ", "").split(", ").contains("'name'"),
        )
    }

    // ── reference setters ────────────────────────────────────────────────────────

    @Test
    fun `set_node_references and delete_node_reference round-trip on extends`() {
        val baseRef = createConceptRoot("RefBase")
        val derivedRef = createConceptRoot("RefDerived")

        // Set 'extends' = base
        val setResp = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = listOf(listOf(derivedRef, "extends", baseRef)))
        }
        val setObj = JsonParser.parseString(setResp).asJsonObject
        assertTrue("expected ok envelope: $setResp", setObj.get("ok").asBoolean)
        readOnRepo {
            val target = resolveNode(derivedRef).references.firstOrNull { it.link.name == "extends" }?.targetNode
            assertNotNull("'extends' reference must be set", target)
            assertEquals(resolveNode(baseRef).reference, target!!.reference)
        }

        // Delete 'extends'
        val delResp = runTool(toolset) { it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = listOf(listOf(derivedRef, "extends", null))) }
        val delObj = JsonParser.parseString(delResp).asJsonObject
        assertTrue("expected ok envelope: $delResp", delObj.get("ok").asBoolean)
        readOnRepo {
            val target = resolveNode(derivedRef).references.firstOrNull { it.link.name == "extends" }?.targetNode
            // Note: 'extends' in ConceptDeclaration is implicitly BaseConcept once cleared, so the
            // *displayed* target may not be null; checking that the explicit-on-disk reference is
            // gone is enough to confirm delete_node_reference's contract. We assert it does not
            // point to RefBase anymore, which is the user-visible effect.
            if (target != null) {
                assertNotEquals(
                    "'extends' must no longer point to RefBase after deleting a node reference",
                    resolveNode(baseRef).reference,
                    target.reference,
                )
            }
        }
    }

    @Test
    fun `delete_node_reference on unknown role returns NOT_FOUND envelope`() {
        val ref = createConceptRoot("NoSuchRole")
        val response = runTool(toolset) { it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = listOf(listOf(ref, "no_such_role", null))) }
        val rowError = expectBatchRowError(response, 0)
        assertTrue("inner row error must mention 'not found', got: $rowError", rowError.contains("not found"))
        assertTrue(
            "the rejection lists the concept's reference roles, got: $rowError",
            rowError.substringAfter("; its reference roles are: ", "").split(", ").contains("'extends'"),
        )
    }

    @Test
    fun `set_node_references rejects triplets shorter than 3 elements per-row`() {
        val ref = createConceptRoot("ShortRefTriplet")
        val response = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = listOf(listOf(ref, "extends")))
        }
        // The envelope is ok=false due to the row failure.
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected ok=false envelope because of the failure: $response", obj.get("ok").asBoolean)
        val arr = obj.getAsJsonArray("data")
        assertEquals(1, arr.size())
        val rowObj = parseRowObject(arr.get(0))
        assertFalse("the short-triplet row must be an error envelope: $rowObj", rowObj.get("ok").asBoolean)
        assertTrue(rowObj.get("error").asString.contains("at least 3"))
    }

    @Test
    fun `set_node_references with an unresolvable name fails with NOT_FOUND and stores no dangling reference`() {
        // IMPL-2: a plain name that resolves to nothing must fail loudly instead of silently
        // persisting an unresolved dynamic reference. The 'extends' role must be left without a
        // dangling (null-target) reference.
        val derivedRef = createConceptRoot("RefDanglingHost")

        val response = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                references = listOf(listOf(derivedRef, "extends", "ZZZNoSuchConceptInScope")),
            )
        }
        val rowError = expectBatchRowError(response, 0)
        assertTrue(
            "row error must explain the target did not resolve in scope: $rowError",
            rowError.contains("did not resolve") && rowError.contains("scope"),
        )

        readOnRepo {
            val extendsRefs = resolveNode(derivedRef).references.filter { it.link.name == "extends" }
            assertTrue(
                "no dangling (null-target) 'extends' reference may remain after a failed set: $extendsRefs",
                extendsRefs.all { it.targetNode != null },
            )
        }
    }

    @Test
    fun `set_node_references with an unresolvable name preserves an existing reference`() {
        val baseRef = createConceptRoot("RefPreservedBase")
        val derivedRef = createConceptRoot("RefPreservedHost")

        val seedResponse = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                references = listOf(listOf(derivedRef, "extends", baseRef)),
            )
        }
        assertTrue(
            "expected ok envelope from seed reference set: $seedResponse",
            JsonParser.parseString(seedResponse).asJsonObject.get("ok").asBoolean,
        )

        val response = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                references = listOf(listOf(derivedRef, "extends", "ZZZStillNoSuchConceptInScope")),
            )
        }
        val rowError = expectBatchRowError(response, 0)
        assertTrue(
            "row error must explain the target did not resolve in scope: $rowError",
            rowError.contains("did not resolve") && rowError.contains("scope"),
        )

        readOnRepo {
            val target = resolveNode(derivedRef).references.firstOrNull { it.link.name == "extends" }?.targetNode
            assertNotNull("failed reference replacement must preserve the previous 'extends' target", target)
            assertEquals(resolveNode(baseRef).reference, target!!.reference)
        }
    }

    @Test
    fun `set_node_references resolves a target given by plain name`() {
        // A plain name that denotes an in-scope node resolves to a proper reference (parity with
        // the blueprint-insert path), rather than being stored as an unresolved dynamic reference.
        val baseRef = createConceptRoot("RefByNameBase")
        val derivedRef = createConceptRoot("RefByNameDerived")

        val response = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                references = listOf(listOf(derivedRef, "extends", "RefByNameBase")),
            )
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)

        readOnRepo {
            val target = resolveNode(derivedRef).references.firstOrNull { it.link.name == "extends" }?.targetNode
            assertNotNull("'extends' set by plain name must resolve to a node", target)
            assertEquals(resolveNode(baseRef).reference, target!!.reference)
        }
    }

    @Test
    fun `set_node_references with a bare name matching only an out-of-scope root fails with NOT_FOUND`() {
        // IMPL-2 (scope correctness): a bare plain name must resolve within the reference role's
        // search scope, NOT via a global first-match root lookup. A concept that exists only in a
        // separate, un-imported language is out of scope for 'extends', so setting it by bare name
        // must fail with NOT_FOUND instead of silently binding the out-of-scope root globally.
        val derivedRef = createConceptRoot("RefScopeDerived")

        // A second, independent language whose structure model is NOT imported by the test
        // language's structure model — its concept is therefore out of scope here.
        val otherLangName = "test.otherlang${System.nanoTime()}"
        val otherDir = createDirInProject(otherLangName)
        var otherStructureModelRef = ""
        executeCommand {
            val otherLang = LanguageProducer(myProject).withGenerator(false).create(otherLangName, otherDir)
            val otherStructureModel = otherLang.models.single { it.name.longName.endsWith(".structure") }
            otherStructureModelRef = PersistenceFacade.getInstance().asString(otherStructureModel.reference)
        }
        val createOther = runTool {
            it.mps_mcp_alter_structure(
                MPSStructureAlterOperation.CREATE_CONCEPTS,
                """{ "structureModelRef": "$otherStructureModelRef", "conceptsJson": [ { "name": "OutOfScopeBase" } ] }""",
            )
        }
        assertTrue(
            "setup: creating the out-of-scope concept must succeed: $createOther",
            JsonParser.parseString(createOther).asJsonObject.get("ok").asBoolean,
        )

        val response = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                references = listOf(listOf(derivedRef, "extends", "OutOfScopeBase")),
            )
        }
        val rowError = expectBatchRowError(response, 0)
        assertTrue(
            "an out-of-scope bare name must fail to resolve in scope (not bind globally): $rowError",
            rowError.contains("did not resolve") && rowError.contains("scope"),
        )

        readOnRepo {
            val extendsRefs = resolveNode(derivedRef).references.filter { it.link.name == "extends" }
            assertTrue(
                "no dangling (null-target) 'extends' reference may remain after the failed set: $extendsRefs",
                extendsRefs.all { it.targetNode != null },
            )
        }
    }

    @Test
    fun `set_node_references by bare name binds the in-scope concept when an out-of-scope namesake exists`() {
        // IMPL-2 (scope correctness, ambiguity half): when a bare name matches BOTH an in-scope
        // concept and a same-named concept in a separate, un-imported language, scope resolution
        // must bind the IN-SCOPE one — not an arbitrary global first-match. Post-fix this is
        // deterministic because the out-of-scope namesake is not in the 'extends' search scope.
        val inScopeBaseRef = createConceptRoot("AmbBase")   // same structure model → in scope for extends
        val derivedRef = createConceptRoot("AmbDerived")

        // A same-named concept in a separate, un-imported language: a global first-match lookup
        // could pick this one, but scope resolution must not.
        val otherLangName = "test.otherlang${System.nanoTime()}"
        val otherDir = createDirInProject(otherLangName)
        var otherStructureModelRef = ""
        executeCommand {
            val otherLang = LanguageProducer(myProject).withGenerator(false).create(otherLangName, otherDir)
            val otherStructureModel = otherLang.models.single { it.name.longName.endsWith(".structure") }
            otherStructureModelRef = PersistenceFacade.getInstance().asString(otherStructureModel.reference)
        }
        val createDecoy = runTool {
            it.mps_mcp_alter_structure(
                MPSStructureAlterOperation.CREATE_CONCEPTS,
                """{ "structureModelRef": "$otherStructureModelRef", "conceptsJson": [ { "name": "AmbBase" } ] }""",
            )
        }
        assertTrue(
            "setup: creating the out-of-scope namesake must succeed: $createDecoy",
            JsonParser.parseString(createDecoy).asJsonObject.get("ok").asBoolean,
        )

        val response = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                references = listOf(listOf(derivedRef, "extends", "AmbBase")),
            )
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)

        readOnRepo {
            val target = resolveNode(derivedRef).references.firstOrNull { it.link.name == "extends" }?.targetNode
            assertNotNull("'extends' must resolve to the in-scope concept", target)
            assertEquals(
                "bare name must bind the in-scope AmbBase, not the out-of-scope namesake",
                resolveNode(inScopeBaseRef).reference,
                target!!.reference,
            )
        }
    }

    @Test
    fun `set_node_references by a name shared by two in-scope nodes fails with an ambiguous NOT_FOUND`() {
        // MPS-39848: when a bare name matches MORE THAN ONE node in the reference role's search
        // scope, by-name resolution must refuse to guess — it fails with NOT_FOUND and an
        // *ambiguity* diagnostic that reports how many candidates were found and to disambiguate
        // with a persistent reference, distinct from the "no node named X" wording used when the
        // name matches nothing. The platform Scope contract returns null on an ambiguous name, so
        // the failure is deterministic. This reduces the scenario's two same-named `go` events to
        // two concepts named "DupBase" in one structure model, both in scope for 'extends'.
        //
        // createConceptRoot looks the new root up by name (single), so it cannot mint two roots
        // sharing a name directly; create a distinct seed and rename it to form the duplicate.
        createConceptRoot("DupBase")                    // first in-scope concept named DupBase
        val seedRef = createConceptRoot("DupBaseSeed")  // renamed below to a second DupBase
        val derivedRef = createConceptRoot("DupDerived")

        val renameResp = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY,
                properties = listOf(listOf(seedRef, "name", "DupBase")),
            )
        }
        assertTrue(
            "setup: renaming the seed to a duplicate name must succeed: $renameResp",
            JsonParser.parseString(renameResp).asJsonObject.get("ok").asBoolean,
        )

        val response = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                references = listOf(listOf(derivedRef, "extends", "DupBase")),
            )
        }
        val rowError = expectBatchRowError(response, 0)
        assertTrue(
            "an ambiguous bare name must fail with an 'ambiguous' diagnostic naming the role: $rowError",
            rowError.contains("ambiguous") && rowError.contains("extends"),
        )
        assertTrue(
            "the ambiguity diagnostic should report the candidate count (2 here): $rowError",
            rowError.contains("2 nodes named"),
        )

        readOnRepo {
            val extendsRefs = resolveNode(derivedRef).references.filter { it.link.name == "extends" }
            assertTrue(
                "no dangling (null-target) 'extends' reference may remain after an ambiguous set: $extendsRefs",
                extendsRefs.all { it.targetNode != null },
            )
        }
    }

    @Test
    fun `a TypeVarReference given by name binds the type variable although its scope never resolves by text`() {
        // TypeVarScope.resolve returns null for every name; only getAvailableElements lists the variables.
        val modelRef = modelRefOf(createModel(createSolution("typevar.sol${System.nanoTime()}"), "typevar.model"))
        val inserted = expectOk(runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_insert_root_node_from_json(modelRef, JsonOrText(typeVarRule("typeof_Probe", listOf("T"))))
        })
        assertEquals("both by-name type-variable references must resolve: $inserted", 0,
            inserted.getAsJsonObject("fixReferences").get("stillBroken").asInt)
        val (declRef, refRefs) = typeVarNodes(inserted.get("reference").asString)
        readOnRepo { refRefs.forEach { assertEquals(resolveNode(declRef[0]), resolveNode(it).references.single().targetNode) } }

        executeCommand { resolveNode(refRefs[0]).dropReference(resolveNode(refRefs[0]).references.single().link) }
        val set = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                references = listOf(listOf(refRefs[0], "typeVarDeclaration", "T")))
        }
        assertTrue("SET REFERENCE by name must succeed: $set", JsonParser.parseString(set).asJsonObject.get("ok").asBoolean)
        readOnRepo { assertEquals(resolveNode(declRef[0]), resolveNode(refRefs[0]).references.single().targetNode) }
    }

    @Test
    fun `a TypeVarReference whose name two type variables in scope carry stays unresolved`() {
        val modelRef = modelRefOf(createModel(createSolution("typevar2.sol${System.nanoTime()}"), "typevar2.model"))
        val inserted = expectOk(runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_insert_root_node_from_json(modelRef, JsonOrText(typeVarRule("typeof_Twice", listOf("T", "T"))))
        })
        assertEquals("an ambiguous name must not be bound: $inserted", 2,
            inserted.getAsJsonObject("fixReferences").get("stillBroken").asInt)
        val (_, refRefs) = typeVarNodes(inserted.get("reference").asString)
        readOnRepo { refRefs.forEach { assertNull(resolveNode(it).references.single().targetNode) } }
        val set = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                references = listOf(listOf(refRefs[0], "typeVarDeclaration", "T")))
        }
        assertTrue("an ambiguous name must fail as ambiguous: $set", expectBatchRowError(set, 0).contains("ambiguous"))
    }

    /** An InferenceRule whose body declares [vars] and then equates two by-name references to `T`. */
    private fun typeVarRule(name: String, vars: List<String>): String {
        val ts = "jetbrains.mps.lang.typesystem.structure."
        val tvr = """{"concept":"${ts}TypeVarReference","references":[{"role":"typeVarDeclaration","target":"T"}]}"""
        fun clause(role: String) = """{"role":"$role","nodes":[{"concept":"${ts}NormalTypeClause","children":[{"role":"normalType","nodes":[$tvr]}]}]}"""
        val decls = vars.joinToString(",") { """{"concept":"${ts}TypeVarDeclaration","properties":[{"name":"name","value":"$it"}]}""" }
        return """{"concept":"${ts}InferenceRule","properties":[{"name":"name","value":"$name"}],"children":[
            {"role":"body","nodes":[{"concept":"jetbrains.mps.baseLanguage.structure.StatementList","children":[{"role":"statement","nodes":[
              $decls,{"concept":"${ts}CreateEquationStatement","children":[${clause("leftExpression")},${clause("rightExpression")}]}]}]}]}]}"""
    }

    /** The references of the TypeVarDeclarations and TypeVarReferences under [rootRef], in document order. */
    private fun typeVarNodes(rootRef: String): Pair<List<String>, List<String>> = readOnRepo {
        val nodes = jetbrains.mps.lang.smodel.generator.smodelAdapter.SNodeOperations.getNodeDescendants(resolveNode(rootRef), null, false, emptyArray())
        fun refsOf(concept: String) = nodes.filter { it.concept.name == concept }.map { PersistenceFacade.getInstance().asString(it.reference) }
        refsOf("TypeVarDeclaration") to refsOf("TypeVarReference")
    }

    // ── child replace / delete ───────────────────────────────────────────────────────────

    @Test
    fun `replace_node_child swaps a property declaration for a new one`() {
        val parentRef = createConceptRoot("ReplaceHost")
        // Seed one property
        addPropertyChild(parentRef, "first", "string")
        val firstChildRef = readOnRepo {
            val parent = resolveNode(parentRef)
            val p = parent.children.single { it.containmentLink?.name == "propertyDeclaration" }
            PersistenceFacade.getInstance().asString(p.reference)
        }

        val replacement = """
            {
              "concept": "$propertyDeclarationFqn",
              "properties": [ { "name": "name", "value": "second" } ]
            }
        """.trimIndent()
        val response = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.CHILD, childNodeRef = firstChildRef, childJson = replacement, dryRun = false)
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)

        readOnRepo {
            val parent = resolveNode(parentRef)
            val children = parent.children.filter { it.containmentLink?.name == "propertyDeclaration" }
            assertEquals("replacement must leave exactly one property", 1, children.size)
            assertEquals("second", children.single().name)
        }
    }

    // ── query_nodes: NODE_INFO_READ family ─────────────────────────────────────────

    @Test
    fun `query_nodes GET_PARENT returns the parent node`() {
        val parentRef = createConceptRoot("ParentHost")
        addPropertyChild(parentRef, "kid", "string")
        val childRef = readOnRepo {
            val parent = resolveNode(parentRef)
            val p = parent.children.single { it.containmentLink?.name == "propertyDeclaration" }
            PersistenceFacade.getInstance().asString(p.reference)
        }

        val response = runTool(toolset) {
            it.mps_mcp_query_nodes(MPSQueryOperation.GET_PARENT, """{ "nodeReference": "$childRef" }""")
        }
        val data = expectOk(response)
        assertEquals(parentRef, data.get("reference").asString)
    }

    @Test
    fun `query_nodes GET_ROOT returns the containing root`() {
        val rootRef = createConceptRoot("RootHost")
        addPropertyChild(rootRef, "kid", "string")
        val childRef = readOnRepo {
            val p = resolveNode(rootRef).children.single { it.containmentLink?.name == "propertyDeclaration" }
            PersistenceFacade.getInstance().asString(p.reference)
        }

        val response = runTool(toolset) {
            it.mps_mcp_query_nodes(MPSQueryOperation.GET_ROOT, """{ "nodeReference": "$childRef" }""")
        }
        val data = expectOk(response)
        assertEquals(rootRef, data.get("reference").asString)
    }

    @Test
    fun `query_nodes GET_MODEL_FOR_NODE returns the containing model reference`() {
        val ref = createConceptRoot("ModelHost")
        val response = runTool(toolset) {
            it.mps_mcp_query_nodes(MPSQueryOperation.GET_MODEL_FOR_NODE, """{ "nodeReference": "$ref" }""")
        }
        val data = parseDataObject(JsonParser.parseString(response).asJsonObject.get("data"))
        // modelReferenceJson serialises both reference and a name; assert at least the reference is correct.
        assertEquals(structureModelRef, data.get("reference").asString)
    }

    @Test
    fun `query_nodes NODE_INDEX returns the position of a child within its multiple role`() {
        val parentRef = createConceptRoot("IndexHost")
        addPropertyChild(parentRef, "first", "string")
        addPropertyChild(parentRef, "second", "string")
        val secondRef = readOnRepo {
            val kids = resolveNode(parentRef).children
                .filter { it.containmentLink?.name == "propertyDeclaration" }
            val second = kids.single { it.name == "second" }
            PersistenceFacade.getInstance().asString(second.reference)
        }
        val response = runTool(toolset) {
            it.mps_mcp_query_nodes(MPSQueryOperation.NODE_INDEX, """{ "nodeReference": "$secondRef" }""")
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
        val raw = if (obj.get("data").isJsonPrimitive) obj.get("data").asString else obj.get("data").toString()
        assertEquals("1", raw.trim())
    }

    @Test
    fun `query_nodes NODE_INDEX on a root node is rejected`() {
        val ref = createConceptRoot("RootIndex")
        val response = runTool(toolset) {
            it.mps_mcp_query_nodes(MPSQueryOperation.NODE_INDEX, """{ "nodeReference": "$ref" }""")
        }
        assertTrue(expectErr(response).contains("root node"))
    }

    @Test
    fun `query_nodes SIBLINGS returns the children of the role`() {
        val parentRef = createConceptRoot("SibHost")
        addPropertyChild(parentRef, "a", "string")
        addPropertyChild(parentRef, "b", "string")
        val aRef = readOnRepo {
            val kids = resolveNode(parentRef).children
                .filter { it.containmentLink?.name == "propertyDeclaration" }
            val a = kids.single { it.name == "a" }
            PersistenceFacade.getInstance().asString(a.reference)
        }
        val response = runTool(toolset) {
            it.mps_mcp_query_nodes(MPSQueryOperation.SIBLINGS, """{ "nodeReference": "$aRef" }""")
        }
        val arr = parseDataArray(response)
        val names = arr.map { it.asJsonObject.get("name").asString }.toSet()
        assertEquals(setOf("a", "b"), names)
    }

    @Test
    fun `query_nodes GET_TYPE answers the computed type of an expression`() {
        val host = createTypeHost()
        val data = getTypeData(host.plusRef)
        assertEquals("IntegerType", data.get("concept").asString)
        assertEquals("int", data.get("presentation").asString)
        assertFalse("a fully inferred type has no hasTypeVariables key: $data", data.has("hasTypeVariables"))
        val blueprint = data.getAsJsonObject("blueprint")
        assertEquals("IntegerType", blueprint.get("concept").asString)
        assertNoReferenceKey(blueprint)
    }

    @Test
    fun `query_nodes GET_TYPE answers the declared type of a field`() {
        val host = createTypeHost()
        val data = getTypeData(host.fieldRef)
        assertEquals("IntegerType", data.get("concept").asString)
        assertNoReferenceKey(data)
    }

    @Test
    fun `query_nodes GET_TYPE answers data null for a node without a type`() {
        val rootRef = createConceptRoot("TypeHostConcept")
        addPropertyChild(rootRef, "untyped", "string")
        val childRef = readOnRepo {
            val child = resolveNode(rootRef).children.single { it.containmentLink?.name == "propertyDeclaration" }
            PersistenceFacade.getInstance().asString(child.reference)
        }
        // A bare type variable and no type both answer null; the root check and the one-node computation agree, so
        // the answer is the root's and carries no warning.
        for (ref in listOf(rootRef, childRef)) {
            val response = runTool(toolset) {
                it.mps_mcp_query_nodes(MPSQueryOperation.GET_TYPE, """{ "nodeReference": "$ref" }""")
            }
            assertEquals(
                JsonParser.parseString("""{"ok":true,"data":null,"details":{"scope":"root"}}"""),
                JsonParser.parseString(response),
            )
        }
    }

    @Test
    fun `alter_nodes GET_CHILD_ROLE returns containment link info`() {
        val parentRef = createConceptRoot("RoleHost")
        addPropertyChild(parentRef, "p", "string")
        val pRef = readOnRepo {
            val p = resolveNode(parentRef).children.single { it.containmentLink?.name == "propertyDeclaration" }
            PersistenceFacade.getInstance().asString(p.reference)
        }
        val response = runTool(toolset) {
            it.mps_mcp_query_nodes(MPSQueryOperation.GET_CHILD_ROLE, """{ "nodeReference": "$pRef" }""")
        }
        val data = parseDataObject(JsonParser.parseString(response).asJsonObject.get("data"))
        assertEquals("propertyDeclaration", data.get("role").asString)
    }

    @Test
    fun `query_nodes with missing nodeReference parameter is rejected`() {
        val response = runTool(toolset) {
            it.mps_mcp_query_nodes(MPSQueryOperation.GET_PARENT, "{}")
        }
        assertTrue(expectErr(response).contains("nodeReference"))
    }

    @Test
    fun `query_nodes with invalid JSON parameters is rejected`() {
        val response = runTool(toolset) {
            it.mps_mcp_query_nodes(MPSQueryOperation.GET_PARENT, "{ not really JSON")
        }
        assertTrue(expectErr(response).contains("Invalid JSON parameters"))
    }

    @Test
    fun `query_nodes with truncated JSON parameters reports the missing closer without temp-file advice`() {
        val response = runTool(toolset) {
            it.mps_mcp_query_nodes(MPSQueryOperation.GET_PARENT, "{ \"nodeReference\": \"x\"")
        }
        val error = expectErr(response)
        assertTrue(error, error.startsWith("Invalid JSON parameters: "))
        assertTrue(error, error.contains("unbalanced: 1 closer(s) missing at the end of input: '}'"))
        assertTrue(error, error.contains("mps-node-editing/references/troubleshooting.md"))
        assertFalse("a parameters blob cannot be a file: $error", error.contains("temp-file"))
        assertFalse("a parameters blob cannot be a file: $error", error.contains("temp file"))
    }

    @Test
    fun `query_nodes with a blank parameters blob still names the accepted keys`() {
        // The enum overload skips rejectMissingParameters, so blank text reaches the parse and must
        // decode to null for rejectUnknownParameterKeys, not fail as an empty JSON string.
        val response = runTool(toolset) { it.mps_mcp_query_nodes(MPSQueryOperation.GET_PARENT, " ") }
        val envelope = JsonParser.parseString(response).asJsonObject
        assertEquals(response, "INVALID_REQUEST", envelope.get("code").asString)
        assertTrue(response, envelope.get("error").asString.contains("must be a JSON object carrying the keys for GET_PARENT"))
        assertTrue(response, envelope.get("error").asString.contains("Accepted: 'nodeReference'"))
    }

    // ── alter_nodes: MOVE_CHILD ─────────────────────────────────────────────────────

    @Test
    fun `alter_nodes MOVE_CHILD relocates a child within its multiple role`() {
        val parentRef = createConceptRoot("MoveHost")
        addPropertyChild(parentRef, "x", "string")
        addPropertyChild(parentRef, "y", "string")
        addPropertyChild(parentRef, "z", "string")

        val (yRef, currentNames) = readOnRepo {
            val kids = resolveNode(parentRef).children
                .filter { it.containmentLink?.name == "propertyDeclaration" }
            val y = kids.single { it.name == "y" }
            PersistenceFacade.getInstance().asString(y.reference) to kids.mapNotNull { it.name }
        }
        assertEquals(listOf("x", "y", "z"), currentNames)

        // Move 'y' (index 1) to index 0
        val params = """
            {
              "nodeReference": "$parentRef",
              "childRole": "propertyDeclaration",
              "childNodeRef": "$yRef",
              "position": 0
            }
        """.trimIndent()
        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.MOVE_CHILD, params)
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)

        readOnRepo {
            val kids = resolveNode(parentRef).children
                .filter { it.containmentLink?.name == "propertyDeclaration" }
            assertEquals(listOf("y", "x", "z"), kids.mapNotNull { it.name })
        }
    }

    @Test
    fun `alter_nodes MOVE_CHILD infers parent and childRole when omitted`() {
        // D99: agents call MOVE_CHILD with {"nodeReference": "<child>", "position": N} or
        // {"childNodeRef": "<child>", "position": N}, omitting the parent and/or containment role.
        val parentRef = createConceptRoot("MoveHostInferred")
        val otherParentRef = createConceptRoot("MoveHostOther")
        addPropertyChild(parentRef, "x", "string")
        addPropertyChild(parentRef, "y", "string")
        addPropertyChild(parentRef, "z", "string")

        val (xRef, yRef, zRef) = readOnRepo {
            val kids = resolveNode(parentRef).children
                .filter { it.containmentLink?.name == "propertyDeclaration" }
            val byName = kids.associate { it.name to PersistenceFacade.getInstance().asString(it.reference) }
            Triple(byName.getValue("x"), byName.getValue("y"), byName.getValue("z"))
        }

        fun propertyOrder(): List<String> = readOnRepo {
            resolveNode(parentRef).children
                .filter { it.containmentLink?.name == "propertyDeclaration" }
                .mapNotNull { it.name }
        }

        fun envelope(parameters: String) = JsonParser.parseString(runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.MOVE_CHILD, parameters)
        }).asJsonObject

        fun warnings(obj: JsonObject): List<String> =
            obj.getAsJsonArray("warnings")?.map { it.asString }.orEmpty()

        fun inferred(obj: JsonObject): List<String> =
            obj.getAsJsonObject("details")?.getAsJsonArray("inferredParameters")?.map { it.asString }.orEmpty()

        // 1. Lone nodeReference + position (Call 1 shape in S2-opus-1, S4-opus-3, S4-opus-4): move 'z' to 0 -> [z, x, y]
        val viaNodeRef = envelope("""{"nodeReference":"$zRef","position":0}""")
        assertEquals(0, expectOk(viaNodeRef.toString()).get("index").asInt)
        assertEquals(listOf("z", "x", "y"), propertyOrder())
        // The caller is told that nodeReference was read as the child, not the parent.
        val nodeRefWarnings = warnings(viaNodeRef)
        assertEquals("one interpretation warning expected: $viaNodeRef", 1, nodeRefWarnings.size)
        assertTrue(nodeRefWarnings.single(), nodeRefWarnings.single().contains("was read as the node to move"))
        assertTrue(nodeRefWarnings.single(), nodeRefWarnings.single().contains(parentRef))
        val nodeRefDetails = viaNodeRef.getAsJsonObject("details")
        assertEquals(zRef, nodeRefDetails.get("movedNode").asString)
        assertEquals(parentRef, nodeRefDetails.get("parentReference").asString)
        assertEquals("propertyDeclaration", nodeRefDetails.get("childRole").asString)
        assertEquals(listOf("parent", "childRole"), inferred(viaNodeRef))

        // The no-op answer (already at the target index) carries the same interpretation.
        val noOp = envelope("""{"nodeReference":"$zRef","position":0}""")
        assertTrue("no-op must be ok: $noOp", noOp.get("ok").asBoolean)
        assertEquals(1, warnings(noOp).size)
        assertEquals(listOf("parent", "childRole"), inferred(noOp))

        // 2. Lone childNodeRef + position (Call 1 shape in S2-sonnet-1): move 'z' to end (-1) -> [x, y, z]
        val viaChildRef = envelope("""{"childNodeRef":"$zRef","position":-1}""")
        assertEquals(2, expectOk(viaChildRef.toString()).get("index").asInt)
        assertEquals(listOf("x", "y", "z"), propertyOrder())
        // childNodeRef is unambiguous: no warning, but the inferred parent and role are reported.
        assertEquals("childNodeRef needs no warning: $viaChildRef", emptyList<String>(), warnings(viaChildRef))
        assertEquals(listOf("parent", "childRole"), inferred(viaChildRef))

        // 3. childNodeRef + childRole + position (Call 2 shape in S4-opus-3, S4-opus-4): move 'y' to 0 -> [y, x, z]
        val moveWithRole = expectOk(runTool(toolset) {
            it.mps_mcp_alter_nodes(
                MPSAlterOperation.MOVE_CHILD,
                """{"childNodeRef":"$yRef","childRole":"propertyDeclaration","position":0}""",
            )
        })
        assertEquals(0, moveWithRole.get("index").asInt)
        assertEquals(listOf("y", "x", "z"), propertyOrder())

        // The full form infers nothing, so it reports neither details nor warnings: move 'y' to end -> [x, z, y]
        val fullForm = envelope(
            """{"nodeReference":"$parentRef","childRole":"propertyDeclaration","childNodeRef":"$yRef","position":-1}""",
        )
        assertTrue("full form must be ok: $fullForm", fullForm.get("ok").asBoolean)
        assertEquals(listOf("x", "z", "y"), propertyOrder())
        assertFalse("full form must carry no details: $fullForm", fullForm.has("details"))
        assertFalse("full form must carry no warnings: $fullForm", fullForm.has("warnings"))

        // 4. nodeReference (parent) + childNodeRef + position (childRole omitted): move 'x' to end -> [z, y, x]
        val moveWithParent = expectOk(runTool(toolset) {
            it.mps_mcp_alter_nodes(
                MPSAlterOperation.MOVE_CHILD,
                """{"nodeReference":"$parentRef","childNodeRef":"$xRef","position":-1}""",
            )
        })
        assertEquals(2, moveWithParent.get("index").asInt)
        assertEquals(listOf("z", "y", "x"), propertyOrder())

        // 5. Supplied parent/role are still validated
        val wrongParentErr = expectErr(runTool(toolset) {
            it.mps_mcp_alter_nodes(
                MPSAlterOperation.MOVE_CHILD,
                """{"nodeReference":"$otherParentRef","childNodeRef":"$xRef","position":0}""",
            )
        })
        assertTrue("wrong parent must be rejected: $wrongParentErr", wrongParentErr.contains("is not a child of"))

        // PropertyDeclaration itself declares no 'linkDeclaration' role; a role the child's own concept
        // declares would hit the ambiguity rejection instead (see the test below).
        val wrongRoleErr = expectErr(runTool(toolset) {
            it.mps_mcp_alter_nodes(
                MPSAlterOperation.MOVE_CHILD,
                """{"nodeReference":"$xRef","childRole":"linkDeclaration","position":0}""",
            )
        })
        assertTrue("wrong role must be rejected: $wrongRoleErr", wrongRoleErr.contains("is not in role 'linkDeclaration'"))

        // An unknown role on an inferred parent names where that parent came from.
        val unknownRole = envelope("""{"childNodeRef":"$xRef","childRole":"noSuchRole","position":0}""")
        assertFalse("unknown role must be rejected: $unknownRole", unknownRole.get("ok").asBoolean)
        assertEquals("NOT_FOUND", unknownRole.get("code").asString)
        val unknownRoleErr = unknownRole.get("error").asString
        assertTrue(unknownRoleErr, unknownRoleErr.contains("(the parent inferred from '$xRef')"))
    }

    @Test
    fun `alter_nodes MOVE_CHILD rejects a root node passed as a lone reference`() {
        val rootRef = createConceptRoot("MoveRootError")
        for (key in listOf("nodeReference", "childNodeRef")) {
            val response = runTool(toolset) {
                it.mps_mcp_alter_nodes(MPSAlterOperation.MOVE_CHILD, """{"$key":"$rootRef","position":0}""")
            }
            val obj = JsonParser.parseString(response).asJsonObject
            assertFalse("root node under '$key' must be rejected: $response", obj.get("ok").asBoolean)
            assertEquals("INVALID_REQUEST", obj.get("code").asString)
            val error = obj.get("error").asString
            assertEquals(
                "Node '$rootRef' is a root node and cannot be reordered with MOVE_CHILD; to move one of its " +
                    "children, pass nodeReference='$rootRef' and childNodeRef=<child>",
                error,
            )
        }
    }

    @Test
    fun `alter_nodes MOVE_CHILD rejects a lone nodeReference whose concept has the given childRole`() {
        // D99 follow-up: {nodeReference:<parent>, childRole, position} with childNodeRef forgotten
        // reads nodeReference as the node to move. When that node's own concept declares childRole,
        // the caller most likely meant it as the parent, and in a self-nesting structure the call
        // would otherwise move the parent itself and answer ok.
        val parentRef = createConceptRoot("MoveAmbiguous")
        addPropertyChild(parentRef, "x", "string")
        addPropertyChild(parentRef, "y", "string")
        fun propertyOrder(): List<String> = readOnRepo {
            resolveNode(parentRef).children
                .filter { it.containmentLink?.name == "propertyDeclaration" }
                .mapNotNull { it.name }
        }

        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(
                MPSAlterOperation.MOVE_CHILD,
                """{"nodeReference":"$parentRef","childRole":"propertyDeclaration","position":0}""",
            )
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("ambiguous request must be rejected: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        val error = obj.get("error").asString
        assertTrue(error, error.startsWith("Ambiguous MOVE_CHILD request"))
        assertTrue(error, error.contains("childNodeRef=<child>"))
        assertEquals("a rejected request must not move anything", listOf("x", "y"), propertyOrder())
    }

    @Test
    fun `MOVE_CHILD console guard admits only parents inside the current command`() {
        // The headless fixture has no live MPS Console, so the guard the lone-reference form runs
        // for a console node is exercised directly: a project root stands in for the command.
        val rootRef = createConceptRoot("MoveConsoleGuard")
        addPropertyChild(rootRef, "x", "string")
        readOnRepo {
            val root = resolveNode(rootRef)
            val x = root.children.single { it.containmentLink?.name == "propertyDeclaration" }
            // A child of the command: its parent is the command itself, so the move is allowed.
            assertNull(toolset.moveChildConsoleError("x", root, currentCommand = root))
            // The command node itself: its parent lies outside the command, so it is refused.
            assertEquals(
                "Node 'x' is the top-level MPS Console input command and has no parent inside the command.",
                toolset.moveChildConsoleError("x", root, currentCommand = x),
            )
            // An empty console input admits nothing.
            assertEquals(
                "The MPS Console has no current input command, so 'x' cannot be moved.",
                toolset.moveChildConsoleError("x", root, currentCommand = null),
            )
        }
    }

    @Test
    fun `alter_nodes MOVE_CHILD clamps an over-range position to the last index`() {
        val parentRef = createConceptRoot("MoveHostClamp")
        addPropertyChild(parentRef, "x", "string")
        addPropertyChild(parentRef, "y", "string")

        val xRef = readOnRepo {
            val x = resolveNode(parentRef).children
                .filter { it.containmentLink?.name == "propertyDeclaration" }
                .single { it.name == "x" }
            PersistenceFacade.getInstance().asString(x.reference)
        }

        // Move 'x' (index 0) to position 5 — past the last index (count 2) — which clamps to the
        // end rather than failing, matching the insert tools. The response reports the actual
        // resulting index.
        val params = """
            {
              "nodeReference": "$parentRef",
              "childRole": "propertyDeclaration",
              "childNodeRef": "$xRef",
              "position": 5
            }
        """.trimIndent()
        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.MOVE_CHILD, params)
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
        assertEquals(
            "over-range position must clamp to the last index: $response",
            1,
            obj.getAsJsonObject("data").get("index").asInt,
        )

        readOnRepo {
            val kids = resolveNode(parentRef).children
                .filter { it.containmentLink?.name == "propertyDeclaration" }
            assertEquals(listOf("y", "x"), kids.mapNotNull { it.name })
        }
    }

    @Test
    fun `alter_nodes MOVE_CHILD rejects a fractional position instead of truncating it`() {
        // `?.asInt` truncated 1.5 to 1 and moved the child there; the typed reader rejects it by
        // name. The companion case — an explicit `null` — used to throw out of `?.asInt` and
        // answer INTERNAL_ERROR; it now reads as absent, i.e. "position is required" here.
        val parentRef = createConceptRoot("MoveHostFraction")
        addPropertyChild(parentRef, "x", "string")
        addPropertyChild(parentRef, "y", "string")

        val yRef = readOnRepo {
            val y = resolveNode(parentRef).children
                .filter { it.containmentLink?.name == "propertyDeclaration" }
                .single { it.name == "y" }
            PersistenceFacade.getInstance().asString(y.reference)
        }

        for ((position, expected) in listOf(
            "1.5" to "must be an integer",
            "null" to "position is required",
            // gson's asInt wrapped this to -2147483648, which then hit the negative-position
            // branch and answered "position -2147483648 is invalid" — about a number the caller
            // never sent.
            "2147483648" to "must be an integer",
        )) {
            val params = """
                {
                  "nodeReference": "$parentRef",
                  "childRole": "propertyDeclaration",
                  "childNodeRef": "$yRef",
                  "position": $position
                }
            """.trimIndent()
            val response = runTool(toolset) {
                it.mps_mcp_alter_nodes(MPSAlterOperation.MOVE_CHILD, params)
            }
            val obj = JsonParser.parseString(response).asJsonObject
            assertFalse("position $position must be rejected: $response", obj.get("ok").asBoolean)
            val error = obj.get("error").asString
            assertTrue("position $position: error should say '$expected', got: $error", error.contains(expected))
            assertTrue("position $position must not be reported as an internal error: $error", !error.contains("Internal error"))
        }

        readOnRepo {
            val kids = resolveNode(parentRef).children
                .filter { it.containmentLink?.name == "propertyDeclaration" }
            assertEquals("a rejected move must not reorder the role", listOf("x", "y"), kids.mapNotNull { it.name })
        }
    }

    @Test
    fun `alter_nodes MOVE_CHILD rejects a negative position other than -1`() {
        val parentRef = createConceptRoot("MoveHostNeg")
        addPropertyChild(parentRef, "x", "string")
        addPropertyChild(parentRef, "y", "string")

        val yRef = readOnRepo {
            val y = resolveNode(parentRef).children
                .filter { it.containmentLink?.name == "propertyDeclaration" }
                .single { it.name == "y" }
            PersistenceFacade.getInstance().asString(y.reference)
        }

        val params = """
            {
              "nodeReference": "$parentRef",
              "childRole": "propertyDeclaration",
              "childNodeRef": "$yRef",
              "position": -2
            }
        """.trimIndent()
        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.MOVE_CHILD, params)
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertTrue(
            "error should explain the invalid negative position: ${obj.get("error").asString}",
            obj.get("error").asString.contains("position -2 is invalid"),
        )

        readOnRepo {
            val kids = resolveNode(parentRef).children
                .filter { it.containmentLink?.name == "propertyDeclaration" }
            assertEquals("a rejected move must not reorder the role", listOf("x", "y"), kids.mapNotNull { it.name })
        }
    }

    // ── alter_nodes: MOVE_NODE_TO_PARENT ───────────────────────────────────────────

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT treats null modelReference as absent when reparenting`() {
        val parentARef = createConceptRoot("MNPParentA")
        val parentBRef = createConceptRoot("MNPParentB")
        addPropertyChild(parentARef, "movee", "string")
        val moveeRef = readOnRepo {
            val p = resolveNode(parentARef).children.single { it.containmentLink?.name == "propertyDeclaration" }
            PersistenceFacade.getInstance().asString(p.reference)
        }

        val params = """
            {
              "nodeReference": "$moveeRef",
              "newParentRef": "$parentBRef",
              "role": "propertyDeclaration",
              "modelReference": null
            }
        """.trimIndent()
        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.MOVE_NODE_TO_PARENT, params)
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)

        readOnRepo {
            val a = resolveNode(parentARef)
            val b = resolveNode(parentBRef)
            assertTrue(
                "parent A must no longer have any propertyDeclaration",
                a.children.none { it.containmentLink?.name == "propertyDeclaration" },
            )
            val bKids = b.children.filter { it.containmentLink?.name == "propertyDeclaration" }
            assertEquals(1, bKids.size)
            assertEquals("movee", bKids.single().name)
        }
    }

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT treats null role as missing without changing the node`() {
        val parentARef = createConceptRoot("MNPNullRoleA")
        val parentBRef = createConceptRoot("MNPNullRoleB")
        addPropertyChild(parentARef, "movee", "string")
        val moveeRef = readOnRepo {
            val movee = resolveNode(parentARef).children.single { it.name == "movee" }
            PersistenceFacade.getInstance().asString(movee.reference)
        }

        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(
                MPSAlterOperation.MOVE_NODE_TO_PARENT,
                """{"nodeReference":"$moveeRef","newParentRef":"$parentBRef","role":null}""",
            )
        }
        val envelope = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", envelope.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", envelope.get("code").asString)
        assertTrue(envelope.get("error").asString.contains("role"))

        readOnRepo {
            val movee = resolveNode(moveeRef)
            assertEquals(parentARef, PersistenceFacade.getInstance().asString(movee.parent!!.reference))
            assertTrue(resolveNode(parentBRef).children.none { it.name == "movee" })
        }
    }

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT rejects explicit null parent without changing the node`() {
        val parentRef = createConceptRoot("MNPNullParent")
        addPropertyChild(parentRef, "before", "string")
        addPropertyChild(parentRef, "movee", "string")
        addPropertyChild(parentRef, "after", "string")
        val moveeRef = readOnRepo {
            val movee = resolveNode(parentRef).children.single { it.name == "movee" }
            PersistenceFacade.getInstance().asString(movee.reference)
        }

        for (modelReference in listOf(null, structureModelRef)) {
            val params = JsonObject().apply {
                addProperty("nodeReference", moveeRef)
                add("newParentRef", com.google.gson.JsonNull.INSTANCE)
                modelReference?.let { addProperty("modelReference", it) }
            }.toString()
            val response = runTool(toolset) {
                it.mps_mcp_alter_nodes(MPSAlterOperation.MOVE_NODE_TO_PARENT, params)
            }
            val envelope = JsonParser.parseString(response).asJsonObject
            assertFalse("expected error envelope: $response", envelope.get("ok").asBoolean)
            assertEquals("INVALID_REQUEST", envelope.get("code").asString)
            assertTrue(envelope.get("error").asString.contains("newParentRef"))

            readOnRepo {
                val parent = resolveNode(parentRef)
                val children = parent.children.filter { it.containmentLink?.name == "propertyDeclaration" }
                assertEquals("a rejected move must preserve containment order", listOf("before", "movee", "after"), children.mapNotNull { it.name })
                val movee = resolveNode(moveeRef)
                assertEquals(parent.reference, movee.parent?.reference)
                assertEquals(structureModel.reference, movee.model?.reference)
            }
        }
    }

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT omission still promotes a child to a root`() {
        // A rootable child is needed since D110 (M4): a nested class is a ClassConcept in `member`.
        val host = createMoveHost()
        val params = JsonObject().apply {
            addProperty("nodeReference", host.innerRef)
            addProperty("modelReference", host.modelRef)
        }.toString()

        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.MOVE_NODE_TO_PARENT, params)
        }
        val envelope = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", envelope.get("ok").asBoolean)
        assertFalse("nothing was ignored: $response", envelope.has("warnings"))

        readOnRepo {
            val promoted = resolveNode(host.innerRef)
            assertNull("the promoted node must become a root", promoted.parent)
            assertEquals(host.modelRef, PersistenceFacade.getInstance().asString(promoted.model!!.reference))
            assertTrue(promoted.model!!.rootNodes.any { it.reference == promoted.reference })
        }
    }

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT treats an explicit null position as an append`() {
        // The one shape in the typed-reader change that turned an error into a successful
        // mutation: this site read `params.get("position").asInt` with no `?.`, so an explicit
        // JSON null threw and answered INTERNAL_ERROR. It now reads as absent, which this op
        // documents as "omit position to append".
        val parentARef = createConceptRoot("MNPNullPosA")
        val parentBRef = createConceptRoot("MNPNullPosB")
        addPropertyChild(parentARef, "movee", "string")
        addPropertyChild(parentBRef, "first", "string")
        addPropertyChild(parentBRef, "second", "string")
        val moveeRef = readOnRepo {
            val p = resolveNode(parentARef).children.single { it.containmentLink?.name == "propertyDeclaration" }
            PersistenceFacade.getInstance().asString(p.reference)
        }

        val params = """
            {
              "nodeReference": "$moveeRef",
              "newParentRef": "$parentBRef",
              "role": "propertyDeclaration",
              "position": null
            }
        """.trimIndent()
        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.MOVE_NODE_TO_PARENT, params)
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)

        readOnRepo {
            val bKids = resolveNode(parentBRef).children
                .filter { it.containmentLink?.name == "propertyDeclaration" }
            assertEquals("a null position must append, not insert", listOf("first", "second", "movee"), bKids.mapNotNull { it.name })
        }
    }

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT clamps an over-range position to an append`() {
        val parentARef = createConceptRoot("MNPClampA")
        val parentBRef = createConceptRoot("MNPClampB")
        addPropertyChild(parentARef, "movee", "string")
        addPropertyChild(parentBRef, "existing", "string")
        val moveeRef = readOnRepo {
            val p = resolveNode(parentARef).children.single { it.containmentLink?.name == "propertyDeclaration" }
            PersistenceFacade.getInstance().asString(p.reference)
        }

        // parentB already has 1 child; position 9 is past the end and must clamp to an append
        // rather than fail, with the response reporting the actual landing index.
        val params = """
            {
              "nodeReference": "$moveeRef",
              "newParentRef": "$parentBRef",
              "role": "propertyDeclaration",
              "position": 9
            }
        """.trimIndent()
        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.MOVE_NODE_TO_PARENT, params)
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
        assertEquals(
            "over-range position must clamp to the append index (1 existing child): $response",
            1,
            obj.getAsJsonObject("data").get("index").asInt,
        )

        readOnRepo {
            val bKids = resolveNode(parentBRef).children.filter { it.containmentLink?.name == "propertyDeclaration" }
            assertEquals(listOf("existing", "movee"), bKids.mapNotNull { it.name })
        }
    }

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT rejects request without target`() {
        val ref = createConceptRoot("MNPLonely")
        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(
                MPSAlterOperation.MOVE_NODE_TO_PARENT,
                """{ "nodeReference": "$ref" }""",
            )
        }
        assertTrue(expectErr(response).contains("one of newParentRef/modelReference is required"))
    }

    // D110: every rejection comes before the detach, so each of these asserts the model is unchanged.

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT rejects a move under the node itself or its descendant`() {
        val host = createMoveHost()
        val before = placementOf(host.plusRef)
        for ((nodeRef, newParentRef) in listOf(host.plusRef to host.plusRef, host.totalRef to host.plusRef)) {
            val (response, records) = captureLogRecords {
                moveNodeToParent("""{"nodeReference":"$nodeRef","newParentRef":"$newParentRef","role":"leftExpression"}""")
            }
            val envelope = JsonParser.parseString(response).asJsonObject
            assertFalse("expected error envelope: $response", envelope.get("ok").asBoolean)
            assertEquals("INVALID_REQUEST", envelope.get("code").asString)
            assertTrue(response, envelope.get("error").asString.contains("the new parent is the node itself or one of its descendants"))
            assertEquals("no SEVERE may be logged: $records", emptyList<String>(),
                records.filter { it.level == java.util.logging.Level.SEVERE }.map { it.message })
        }
        assertEquals("the subtree must stay in place", before, placementOf(host.plusRef))
        readOnRepo {
            assertEquals("the subtree must stay intact", 2, resolveNode(host.plusRef).children.count())
            assertEquals(host.totalRef, PersistenceFacade.getInstance().asString(resolveNode(host.plusRef).parent!!.reference))
        }
    }

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT keeps a single-valued role to one child`() {
        val host = createMoveHost()
        val rightBefore = placementOf(host.rightRef)

        val occupied = moveNodeToParent("""{"nodeReference":"${host.rightRef}","newParentRef":"${host.totalRef}","role":"initializer"}""")
        val occupiedError = expectErr(occupied)
        assertTrue(occupiedError, occupiedError.contains("single-valued (0..1) and already holds '${host.plusRef}'"))
        // D142: `right` lies inside the occupant `plus`, so deleting the occupant would delete it too:
        // the rejection names the occupant but offers no delete-then-retry recovery.
        val occupiedDetails = JsonParser.parseString(occupied).asJsonObject.getAsJsonObject("details")
        assertNotNull("expected details on the occupied-role rejection: $occupied", occupiedDetails)
        val occupant = occupiedDetails.getAsJsonObject("occupant")
        assertEquals(host.plusRef, occupant.get("reference").asString)
        assertTrue(occupied, occupant.get("concept").asString.endsWith("PlusExpression"))
        assertTrue(occupied, occupiedDetails.get("movedNodeInsideOccupant").asBoolean)
        assertFalse("no recovery may delete the moved node: $occupied", occupiedDetails.has("recovery"))
        assertTrue(occupiedError, occupiedError.contains("lies inside that node"))

        val badPosition = moveNodeToParent("""{"nodeReference":"${host.rightRef}","newParentRef":"${host.emptyRef}","role":"initializer","position":1}""")
        val badPositionError = expectErr(badPosition)
        assertTrue(badPositionError, badPositionError.contains("only -1 or 0 are allowed"))
        assertEquals("rejected moves must leave the node in place", rightBefore, placementOf(host.rightRef))

        // The occupant moved onto its own slot is a no-op.
        val plusBefore = placementOf(host.plusRef)
        expectOk(moveNodeToParent("""{"nodeReference":"${host.plusRef}","newParentRef":"${host.totalRef}","role":"initializer","position":0}"""))
        assertEquals(plusBefore, placementOf(host.plusRef))

        val moved = moveNodeToParent("""{"nodeReference":"${host.plusRef}","newParentRef":"${host.emptyRef}","role":"initializer"}""")
        val envelope = JsonParser.parseString(moved).asJsonObject
        assertTrue("expected ok envelope: $moved", envelope.get("ok").asBoolean)
        assertFalse("an optional role left empty is no warning: $moved", envelope.has("warnings"))
        readOnRepo {
            assertEquals(host.emptyRef, PersistenceFacade.getInstance().asString(resolveNode(host.plusRef).parent!!.reference))
            assertTrue(resolveNode(host.totalRef).children.none { it.containmentLink?.name == "initializer" })
        }
    }

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT occupied-role rejection carries a recovery that works as given`() {
        // D142: follow details.recovery literally, then retry the identical move.
        val host = createMoveHost()
        val (totalTypeRef, emptyTypeRef) = readOnRepo {
            val facade = PersistenceFacade.getInstance()
            fun typeOf(ref: String) = facade.asString(resolveNode(ref).children.single { it.containmentLink?.name == "type" }.reference)
            typeOf(host.totalRef) to typeOf(host.emptyRef)
        }
        val move = """{"nodeReference":"$totalTypeRef","newParentRef":"${host.emptyRef}","role":"type"}"""

        val rejected = JsonParser.parseString(moveNodeToParent(move)).asJsonObject
        assertFalse("expected error envelope: $rejected", rejected.get("ok").asBoolean)
        val rejectedDetails = rejected.getAsJsonObject("details")
        assertEquals(emptyTypeRef, rejectedDetails.getAsJsonObject("occupant").get("reference").asString)
        assertFalse(rejected.toString(), rejectedDetails.has("movedNodeInsideOccupant"))
        val recovery = rejectedDetails.getAsJsonObject("recovery")
        assertEquals("mps_mcp_update_node", recovery.get("tool").asString)
        assertEquals("SET", recovery.get("operation").asString)
        assertEquals("CHILD", recovery.get("kind").asString)
        assertEquals(emptyTypeRef, recovery.get("childNodeRef").asString)
        assertTrue(rejected.toString(), rejected.get("error").asString.contains("childNodeRef='$emptyTypeRef'"))

        val deleted = runTool(toolset) {
            it.mps_mcp_update_node(
                recovery.get("operation").asString, recovery.get("kind").asString,
                childNodeRef = recovery.get("childNodeRef").asString,
            )
        }
        assertTrue("expected the recovery deletion to succeed: $deleted", JsonParser.parseString(deleted).asJsonObject.get("ok").asBoolean)

        expectOk(moveNodeToParent(move))
        readOnRepo {
            val emptyTypes = resolveNode(host.emptyRef).children.filter { it.containmentLink?.name == "type" }
            assertEquals(listOf(totalTypeRef), emptyTypes.map { PersistenceFacade.getInstance().asString(it.reference) })
        }
    }

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT rejects a concept the role does not accept, with wrapper hints`() {
        val host = createMoveHost()
        val before = placementOf(host.rightRef)
        val response = moveNodeToParent("""{"nodeReference":"${host.rightRef}","newParentRef":"${host.bodyRef}","role":"statement"}""")
        val envelope = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", envelope.get("ok").asBoolean)
        assertTrue(response, envelope.get("error").asString.contains("Concept assignability error"))
        val wrappers = envelope.getAsJsonObject("details").getAsJsonArray("wrapperCandidates")
        assertEquals(response, "jetbrains.mps.baseLanguage.structure.ExpressionStatement", wrappers[0].asJsonObject.get("concept").asString)
        assertEquals(before, placementOf(host.rightRef))
    }

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT lists the roles that fit when the role is unknown`() {
        val sourceRef = createConceptRoot("MNPRoleSource")
        val targetRef = createConceptRoot("MNPRoleTarget")
        addPropertyChild(sourceRef, "movee", "string")
        val moveeRef = childRef(sourceRef, "movee")
        val before = placementOf(moveeRef)

        val response = moveNodeToParent("""{"nodeReference":"$moveeRef","newParentRef":"$targetRef","role":"properties"}""")
        val envelope = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", envelope.get("ok").asBoolean)
        assertEquals("NOT_FOUND", envelope.get("code").asString)
        assertTrue(response, envelope.get("error").asString.contains("accept a 'PropertyDeclaration': 'propertyDeclaration' (0..n)"))
        val candidates = envelope.getAsJsonObject("details").getAsJsonArray("candidateRoles")
        assertEquals("attribute and BaseConcept-typed links must not be offered: $response",
            listOf("propertyDeclaration"), candidates.map { it.asJsonObject.get("role").asString })
        assertEquals("0..n", candidates[0].asJsonObject.get("cardinality").asString)
        assertEquals(before, placementOf(moveeRef))
    }

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT refuses to make a non-rootable node a root`() {
        val parentRef = createConceptRoot("MNPNotRootable")
        addPropertyChild(parentRef, "movee", "string")
        val moveeRef = childRef(parentRef, "movee")
        val before = placementOf(moveeRef)

        val response = moveNodeToParent("""{"nodeReference":"$moveeRef","modelReference":"$structureModelRef"}""")
        val envelope = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", envelope.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", envelope.get("code").asString)
        assertTrue(response, envelope.get("error").asString.contains("Concept 'PropertyDeclaration' is not a rootable concept"))
        assertEquals(before, placementOf(moveeRef))
    }

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT rejects both targets and warns about keys the make-root form ignores`() {
        val host = createMoveHost()
        val before = placementOf(host.innerRef)
        val both = moveNodeToParent(
            """{"nodeReference":"${host.innerRef}","newParentRef":"${host.rootRef}","role":"member","modelReference":"${host.modelRef}"}"""
        )
        val bothError = expectErr(both)
        assertTrue(bothError, bothError.contains("not both"))
        assertEquals(before, placementOf(host.innerRef))

        val response = moveNodeToParent("""{"nodeReference":"${host.innerRef}","modelReference":"${host.modelRef}","role":"member","position":0}""")
        val envelope = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", envelope.get("ok").asBoolean)
        val warnings = envelope.getAsJsonArray("warnings").map { it.asString }
        assertTrue(response, warnings.any { it.contains("'role' and 'position' apply only with newParentRef") })
        readOnRepo { assertNull(resolveNode(host.innerRef).parent) }
    }

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT across models imports the source model and warns about incoming usages`() {
        val targetConceptRef = createConceptRoot("MNPXTarget")
        val holderRef = createConceptRoot(
            "MNPXHolder",
            childrenJson = """[ { "role": "item", "target": "jetbrains.mps.lang.core.structure.BaseConcept", "multiple": true, "optional": true } ]""",
        )
        val linkRef = readOnRepo {
            val link = resolveNode(holderRef).children.single { it.containmentLink?.name == "linkDeclaration" }
            PersistenceFacade.getInstance().asString(link.reference)
        }
        okEnvelope(runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = listOf(listOf(linkRef, "target", targetConceptRef)))
        })

        val otherLanguage = freshLanguage()
        val otherStructure = readOnRepo { otherLanguage.models.single { it.name.longName.endsWith(".structure") } }
        val otherStructureRef = modelRefOf(otherStructure)
        okEnvelope(runTool {
            it.mps_mcp_alter_structure(
                MPSStructureAlterOperation.CREATE_CONCEPTS,
                """{ "structureModelRef": "$otherStructureRef", "conceptsJson": [ { "name": "MNPXDestination" } ] }""",
            )
        })
        val destinationRef = readOnRepo {
            PersistenceFacade.getInstance().asString(otherStructure.rootNodes.single { it.name == "MNPXDestination" }.reference)
        }

        val response = moveNodeToParent("""{"nodeReference":"$linkRef","newParentRef":"$destinationRef","role":"linkDeclaration"}""")
        val envelope = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", envelope.get("ok").asBoolean)
        val fixReferences = envelope.getAsJsonObject("data").getAsJsonObject("fixReferences")
        assertEquals(response, 0, fixReferences.get("stillBroken").asInt)
        val warnings = envelope.getAsJsonArray("warnings").map { it.asString }
        assertTrue(response, warnings.any { it.contains("does not update incoming usages") })

        readOnRepo {
            val moved = resolveNodeRef(linkRef.replace(structureModelRef, otherStructureRef))
            assertEquals(destinationRef, PersistenceFacade.getInstance().asString(moved.parent!!.reference))
            val target = moved.references.single { it.link.name == "target" }.targetNode
            assertEquals("the reference out of the subtree must still resolve", targetConceptRef,
                target?.let { PersistenceFacade.getInstance().asString(it.reference) })
            assertTrue("the target model must import the source model",
                (otherStructure as jetbrains.mps.smodel.SModelInternal).modelImports.contains(structureModel.reference))
        }
    }

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT make-root across models keeps references inside the moved subtree`() {
        val selfRef = createConceptRoot(
            "MNPXSelf",
            childrenJson = """[
                { "role": "first", "target": "jetbrains.mps.lang.core.structure.BaseConcept", "multiple": false, "optional": true },
                { "role": "second", "target": "jetbrains.mps.lang.core.structure.BaseConcept", "multiple": true, "optional": true }
            ]""",
        )
        val linkRefs = readOnRepo {
            resolveNode(selfRef).children.filter { it.containmentLink?.name == "linkDeclaration" }
                .map { PersistenceFacade.getInstance().asString(it.reference) }
        }
        assertEquals(2, linkRefs.size)
        okEnvelope(runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = linkRefs.map { listOf(it, "target", selfRef) })
        })

        val otherLanguage = freshLanguage()
        val otherStructure = readOnRepo { otherLanguage.models.single { it.name.longName.endsWith(".structure") } }
        val otherStructureRef = modelRefOf(otherStructure)

        val response = moveNodeToParent("""{"nodeReference":"$selfRef","modelReference":"$otherStructureRef"}""")
        val envelope = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", envelope.get("ok").asBoolean)
        assertEquals(response, 0, envelope.getAsJsonObject("data").getAsJsonObject("fixReferences").get("stillBroken").asInt)
        assertEquals(selfRef, envelope.getAsJsonObject("details").get("movedNode").asString.replace(otherStructureRef, structureModelRef))
        assertEquals(structureModelRef, envelope.getAsJsonObject("details").get("previousModelReference").asString)

        readOnRepo {
            val moved = resolveNodeRef(selfRef.replace(structureModelRef, otherStructureRef))
            assertNull(moved.parent)
            assertEquals(otherStructure.reference, moved.model?.reference)
            for (link in moved.children.filter { it.containmentLink?.name == "linkDeclaration" }) {
                val reference = link.references.single { it.link.name == "target" }
                assertEquals("'${link.name}' must point at the moved node in its new model", moved.reference, reference.targetNode?.reference)
                assertEquals("'${link.name}' must persist the new model", otherStructure.reference, reference.targetSModelReference)
            }
        }
    }

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT across models imports the languages of the moved subtree`() {
        val host = createMoveHost()
        val solution = createSolution()
        val targetModel = createModel(solution, "${solution.moduleName}.target")
        val baseLanguage = "jetbrains.mps.baseLanguage"
        readOnRepo {
            val internal = targetModel as jetbrains.mps.smodel.SModelInternal
            assertTrue("the fixture model must import no DevKit", internal.importedDevkits().isEmpty())
            assertFalse("the fixture model must not use BaseLanguage yet",
                internal.importedLanguageIds().any { it.qualifiedName == baseLanguage })
        }

        val response = moveNodeToParent("""{"nodeReference":"${host.innerRef}","modelReference":"${modelRefOf(targetModel)}"}""")
        val envelope = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", envelope.get("ok").asBoolean)
        val added = envelope.getAsJsonObject("details").getAsJsonArray("addedUsedLanguages").map { it.asString }
        assertTrue(response, baseLanguage in added)
        readOnRepo {
            assertTrue("the target model must now use BaseLanguage",
                (targetModel as jetbrains.mps.smodel.SModelInternal).importedLanguageIds().any { it.qualifiedName == baseLanguage })
        }

        // A move within one model adds nothing.
        val sameModel = JsonParser.parseString(moveNodeToParent(
            """{"nodeReference":"${host.totalRef}","newParentRef":"${host.rootRef}","role":"member"}"""
        )).asJsonObject
        assertTrue("expected ok envelope: $sameModel", sameModel.get("ok").asBoolean)
        assertFalse(sameModel.toString(), sameModel.getAsJsonObject("details").has("addedUsedLanguages"))
    }

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT warns when it empties a required role`() {
        val host = createMoveHost()
        val response = moveNodeToParent("""{"nodeReference":"${host.rightRef}","newParentRef":"${host.emptyRef}","role":"initializer"}""")
        val envelope = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", envelope.get("ok").asBoolean)
        val warnings = envelope.getAsJsonArray("warnings").map { it.asString }
        assertTrue(response, warnings.any { it.contains("required role 'rightExpression' (1)") && it.contains(host.plusRef) })
    }

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT reports the move in details for both forms`() {
        val sourceRef = createConceptRoot("MNPDetailsSource")
        val targetRef = createConceptRoot("MNPDetailsTarget")
        addPropertyChild(sourceRef, "movee", "string")
        val moveeRef = childRef(sourceRef, "movee")
        val reparent = JsonParser.parseString(
            moveNodeToParent("""{"nodeReference":"$moveeRef","newParentRef":"$targetRef","role":"propertyDeclaration"}""")
        ).asJsonObject
        assertTrue("expected ok envelope: $reparent", reparent.get("ok").asBoolean)
        val reparentDetails = reparent.getAsJsonObject("details")
        assertEquals(moveeRef, reparentDetails.get("movedNode").asString)
        assertEquals(sourceRef, reparentDetails.get("previousParentReference").asString)
        assertEquals(targetRef, reparentDetails.get("parentReference").asString)
        assertEquals("propertyDeclaration", reparentDetails.get("role").asString)
        assertEquals(0, reparent.getAsJsonObject("data").get("index").asInt)

        val host = createMoveHost()
        val makeRoot = JsonParser.parseString(
            moveNodeToParent("""{"nodeReference":"${host.innerRef}","modelReference":"${host.modelRef}"}""")
        ).asJsonObject
        assertTrue("expected ok envelope: $makeRoot", makeRoot.get("ok").asBoolean)
        val makeRootDetails = makeRoot.getAsJsonObject("details")
        assertEquals(host.innerRef, makeRootDetails.get("movedNode").asString)
        assertEquals(host.rootRef, makeRootDetails.get("previousParentReference").asString)
        assertEquals(host.modelRef, makeRootDetails.get("modelReference").asString)
        assertFalse(makeRootDetails.has("role"))
    }

    private fun moveNodeToParent(parameters: String): String =
        runTool(toolset) { it.mps_mcp_alter_nodes(MPSAlterOperation.MOVE_NODE_TO_PARENT, parameters) }

    private fun childRef(parentRef: String, name: String): String = readOnRepo {
        PersistenceFacade.getInstance().asString(resolveNode(parentRef).children.single { it.name == name }.reference)
    }

    /** Where [ref] sits: its parent, role, index in the role and model, as reference strings. */
    private fun placementOf(ref: String): List<Any?> = readOnRepo {
        val node = resolveNode(ref)
        val facade = PersistenceFacade.getInstance()
        val link = node.containmentLink
        listOf(
            node.parent?.let { facade.asString(it.reference) },
            link?.name,
            link?.let { node.parent!!.getChildren(it).indexOfFirst { c -> c.reference == node.reference } },
            node.model?.let { facade.asString(it.reference) },
        )
    }

    private class MoveHost(
        val modelRef: String, val rootRef: String, val totalRef: String, val plusRef: String,
        val rightRef: String, val emptyRef: String, val bodyRef: String, val innerRef: String,
    )

    /** `class MoveHost { int total = 1 + 2; int empty; void m() {} static class Inner {} }` in a fresh solution's model. */
    private fun createMoveHost(): MoveHost {
        val solution = createSolution()
        val model = createModel(solution, "${solution.moduleName}.code")
        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"class MoveHost { int total = 1 + 2; int empty; void m() { } static class Inner { } }","featureKind":"CLASS",
                    "insert":{"mode":"root","modelRef":"${modelRefOf(model)}"}}"""
            )
        }
        assertTrue("expected ok envelope from parse_java_and_insert: $response",
            JsonParser.parseString(response).asJsonObject.get("ok").asBoolean)
        return readOnRepo {
            val facade = PersistenceFacade.getInstance()
            fun ref(node: SNode) = facade.asString(node.reference)
            val root = model.rootNodes.single { it.name == "MoveHost" }
            val total = root.children.single { it.name == "total" }
            val plus = total.children.single { it.containmentLink?.name == "initializer" }
            val method = root.children.single { it.name == "m" }
            MoveHost(
                modelRef = modelRefOf(model),
                rootRef = ref(root),
                totalRef = ref(total),
                plusRef = ref(plus),
                rightRef = ref(plus.children.single { it.containmentLink?.name == "rightExpression" }),
                emptyRef = ref(root.children.single { it.name == "empty" }),
                bodyRef = ref(method.children.single { it.containmentLink?.name == "body" }),
                innerRef = ref(root.children.single { it.name == "Inner" }),
            )
        }
    }

    // ── alter_nodes: MAKE input validation ─────────────────────────────────────────

    @Test
    fun `alter_nodes MAKE rejects wholeProject combined with explicit models or modules`() {
        val params = """
            {
              "wholeProject": true,
              "models": ["$structureModelRef"]
            }
        """.trimIndent()
        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.MAKE, params)
        }
        assertTrue(expectErr(response).contains("must not be provided when 'wholeProject' is true"))
    }

    @Test
    fun `alter_nodes MAKE rejects an empty scope`() {
        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.MAKE, "{}")
        }
        val err = expectErr(response)
        assertTrue(err.contains("No model or module references were provided"))
        assertTrue("Error should list 'models': $err", err.contains("'models'"))
        assertTrue("Error should list 'modules': $err", err.contains("'modules'"))
        assertTrue("Error should list 'wholeProject': $err", err.contains("'wholeProject'"))
    }

    @Test
    fun `alter_nodes MAKE rejects unknown parameter and lists expected keys`() {
        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.MAKE, """{ "target": "any.module" }""")
        }
        val err = expectErr(response)
        assertTrue("Error should name the unknown key, was: $err", err.contains("'target'"))
        assertTrue("Error should list 'models': $err", err.contains("'models'"))
        assertTrue("Error should list 'modules': $err", err.contains("'modules'"))
    }

    @Test
    fun `alter_nodes MAKE suggests close match for typo`() {
        // 'module' is one edit away from 'modules'
        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.MAKE, """{ "module": ["any.module"] }""")
        }
        val err = expectErr(response)
        assertTrue("Error should suggest 'modules', was: $err", err.contains("did you mean 'modules'"))
    }

    @Test
    fun `alter_nodes MAKE response carries runtimeReady alongside success`() {
        // Pins the contract change that makes `runtimeReady` a first-class response field for
        // mps_mcp_make_models. Without it, callers chaining make → scaffold_editor /
        // get_concept_details cannot tell "build succeeded and the language runtime reloaded"
        // from "build succeeded but the runtime is still stale" without scanning `details` for
        // a specific warning string, which is the very mode the user reported.
        //
        // The test harness cannot reliably force a particular MakeResult outcome (the make
        // service may not start in tests, may report success with no class-file deltas, …).
        // We therefore assert:
        //   - `runtimeReady` is always present and a boolean
        //   - when `success=true` AND `runtimeReady=false`, `details` carries the warning that
        //     justifies it (so future contributors cannot drop `runtimeReady=false` without
        //     either also dropping the warning or breaking the diagnostic chain).
        val params = """
            {
              "models": ["$structureModelRef"]
            }
        """.trimIndent()
        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.MAKE, params)
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope (input is valid): $response", obj.get("ok").asBoolean)
        val data = parseDataObject(obj.get("data"))

        assertTrue("MAKE response must include 'runtimeReady': $data", data.has("runtimeReady"))
        val runtimeReadyElement = data.get("runtimeReady")
        assertTrue("'runtimeReady' must be a JSON boolean: $data", runtimeReadyElement.isJsonPrimitive)
        assertTrue(
            "'runtimeReady' primitive must be boolean-typed: $data",
            runtimeReadyElement.asJsonPrimitive.isBoolean,
        )
        assertTrue("MAKE response must include 'success': $data", data.has("success"))

        val success = data.get("success").asBoolean
        val runtimeReady = runtimeReadyElement.asBoolean
        if (success && !runtimeReady) {
            // The only branch in performMake that flips success=true with runtimeReady=false is
            // the latch-timeout branch, which also pushes a WARNING into `messages`. The
            // make_models response surfaces those messages as `details`. Asserting presence
            // here protects the (success ∧ ¬runtimeReady) ↔ warning-emitted invariant.
            assertTrue(
                "success=true with runtimeReady=false must carry runtime-stale 'details': $data",
                data.has("details"),
            )
            val details = data.get("details").asJsonArray
            val joined = details.joinToString("|") { it.toString() }
            assertTrue(
                "details must mention the runtime-reload warning, got: $joined",
                joined.contains("Language runtime did not reload") ||
                    joined.contains("ClassLoaderManager.reload failed"),
            )
        }
    }

    // ── alter_nodes: MAKE saveTransientModels ──────────────────────────────────────

    private fun generationSettings(): jetbrains.mps.generator.IModifiableGenerationSettings =
        checkNotNull(myProject.getComponent(jetbrains.mps.generator.GenerationSettingsProvider::class.java)?.generationSettings) {
            "The integration environment must provide generation settings"
        }

    private fun makeStructureModel(extra: String): JsonObject {
        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.MAKE, """{ "models": ["$structureModelRef"]$extra }""")
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
        val data = parseDataObject(obj.get("data"))
        assertTrue("the make must succeed: $data", data.get("success").asBoolean)
        return data
    }

    @Test
    fun `alter_nodes MAKE saveTransientModels keeps the transient models for this make only`() {
        val settings = generationSettings()
        val original = settings.isSaveTransientModels
        try {
            settings.isSaveTransientModels = false
            val kept = makeStructureModel(""", "saveTransientModels": true""")
            assertFalse("the global setting is restored after the make", settings.isSaveTransientModels)
            val transients = kept.getAsJsonObject("transientModels")
            assertNotNull("a make that ran reports transientModels: $kept", transients)
            assertTrue("saved: $transients", transients.get("saved").asBoolean)
            val modules = transients.getAsJsonArray("modules").map { it.asJsonObject }
            assertTrue("the kept make lists its transient module: $transients", modules.isNotEmpty())
            assertTrue("the transient module has models: $transients", modules.all { it.get("models").asInt > 0 })
            val structureModelName = readOnRepo { structureModel.name.value }
            assertTrue(
                "the structure model has a trace: $transients",
                transients.getAsJsonArray("traceAvailableFor").any { it.asString == structureModelName },
            )
            assertTrue("kept transients carry the warning: $kept", warningsOf(kept).any { it.startsWith("Transient models were kept") })
            val transientModelRef = readOnRepo {
                val module = PersistenceFacade.getInstance().createModuleReference(modules.first().get("reference").asString)
                    .resolve(myProject.repository)
                assertNotNull("the reported transient module resolves", module)
                module!!.models.first().reference
            }

            settings.isSaveTransientModels = true
            val dropped = makeStructureModel(""", "saveTransientModels": false""")
            assertTrue("the global setting is restored to true after the make", settings.isSaveTransientModels)
            val droppedTransients = dropped.getAsJsonObject("transientModels")
            assertFalse("saved: $droppedTransients", droppedTransients.get("saved").asBoolean)
            assertTrue("the earlier transient models are reported dropped: $droppedTransients", droppedTransients.get("droppedPrevious").asBoolean)
            assertEquals("nothing is kept: $droppedTransients", 0, droppedTransients.getAsJsonArray("modules").size())
            assertEquals("no trace without kept transients: $droppedTransients", 0, droppedTransients.getAsJsonArray("traceAvailableFor").size())
            assertTrue("no kept-transients warning: $dropped", warningsOf(dropped).none { it.startsWith("Transient models were kept") })
            readOnRepo {
                assertNull("the earlier transient model no longer resolves", transientModelRef.resolve(myProject.repository))
            }
        } finally {
            settings.isSaveTransientModels = original
        }
    }

    @Test
    fun `alter_nodes MAKE without saveTransientModels follows the IDE setting`() {
        val settings = generationSettings()
        val original = settings.isSaveTransientModels
        try {
            settings.isSaveTransientModels = false
            val data = makeStructureModel("")
            val transients = data.getAsJsonObject("transientModels")
            assertFalse("saved follows the setting: $transients", transients.get("saved").asBoolean)
            assertFalse("the setting is untouched", settings.isSaveTransientModels)
            assertFalse("the first make of a fresh test project drops nothing: $transients", transients.get("droppedPrevious").asBoolean)
        } finally {
            settings.isSaveTransientModels = original
        }
    }

    @Test
    fun `alter_nodes MAKE rejects a non-boolean saveTransientModels`() {
        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.MAKE, """{ "models": ["$structureModelRef"], "saveTransientModels": "yes" }""")
        }
        val err = expectErr(response)
        assertTrue("the error names the parameter: $err", err.contains("saveTransientModels"))
    }

    // ── alter_nodes: COPY_NODE ─────────────────────────────────────────────────────

    @Test
    fun `alter_nodes COPY_NODE creates a deep copy of a root node`() {
        val originalRef = createConceptRoot("CopyRootOriginal")
        addPropertyChild(originalRef, "child", "string")

        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.COPY_NODE, """{ "nodeReference": "$originalRef" }""")
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
        val copiedRef = obj.getAsJsonObject("data").get("reference").asString
        assertNotEquals("copy should have a different reference", originalRef, copiedRef)

        readOnRepo {
            val original = resolveNode(originalRef)
            val copied = resolveNode(copiedRef)
            assertEquals("CopyRootOriginal", copied.name)
            // Verify the copy has the same structure: one property child
            val originalKids = original.children.filter { it.containmentLink?.name == "propertyDeclaration" }
            val copiedKids = copied.children.filter { it.containmentLink?.name == "propertyDeclaration" }
            assertEquals("copy should have the same number of children", originalKids.size, copiedKids.size)
            assertEquals("child", copiedKids.single().name)
        }
    }

    @Test
    fun `alter_nodes COPY_NODE creates a deep copy of a collection child`() {
        val parentRef = createConceptRoot("CopyCollectionParent")
        addPropertyChild(parentRef, "first", "string")
        addPropertyChild(parentRef, "second", "string")

        val childRef = readOnRepo {
            val kids = resolveNode(parentRef).children
                .filter { it.containmentLink?.name == "propertyDeclaration" }
            val first = kids.single { it.name == "first" }
            PersistenceFacade.getInstance().asString(first.reference)
        }

        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.COPY_NODE, """{ "nodeReference": "$childRef" }""")
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
        val data = obj.getAsJsonObject("data")
        val copiedRef = data.get("reference").asString
        val index = data.get("index").asInt

        assertNotEquals("copy should have a different reference", childRef, copiedRef)
        assertEquals("copy should be inserted immediately after the original at index 1", 1, index)

        readOnRepo {
            val kids = resolveNode(parentRef).children
                .filter { it.containmentLink?.name == "propertyDeclaration" }
            assertEquals("parent should now have 3 children", 3, kids.size)
            assertEquals(listOf("first", "first", "second"), kids.mapNotNull { it.name })
        }
    }

    @Test
    fun `alter_nodes COPY_NODE rejects copying a single-cardinality child`() {
        // `helpURL` is a 0..1 child role on AbstractConceptDeclaration.
        val parentRef = createConceptRoot("SingleChildParent")

        val helpUrlJson = """
            {
              "concept": "jetbrains.mps.lang.resources.structure.HelpURL",
              "properties": [{"name": "url", "value": "https://example.org/help"}]
            }
        """.trimIndent()
        val addResp = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = parentRef, childRole = "helpURL", childJson = helpUrlJson
            )
        }
        assertTrue("setup: adding child must succeed: $addResp",
            JsonParser.parseString(addResp).asJsonObject.get("ok").asBoolean)

        val childRef = readOnRepo {
            val p = resolveNode(parentRef).children.single { it.containmentLink?.name == "helpURL" }
            PersistenceFacade.getInstance().asString(p.reference)
        }

        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.COPY_NODE, """{ "nodeReference": "$childRef" }""")
        }
        val err = expectErr(response)
        assertTrue("error must mention single-child role, got: $err", err.contains("single-child"))
    }

    @Test
    fun `alter_nodes COPY_NODE rejects missing nodeReference parameter`() {
        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.COPY_NODE, "{}")
        }
        assertTrue(expectErr(response).contains("nodeReference"))
    }

    @Test
    fun `alter_nodes COPY_NODE rejects unknown nodeReference`() {
        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(
                MPSAlterOperation.COPY_NODE,
                """{ "nodeReference": "r:00000000-0000-0000-0000-000000000000(ghost)/0" }""",
            )
        }
        assertTrue(expectErr(response).contains("not found"))
    }

    @Test
    fun `alter_nodes COPY_NODE rejects node from non-editable model`() {
        // Resolves a platform concept declaration node (BaseConcept) whose serialized model is
        // not an EditableSModel, exercising the console/non-editable rejection path.
        // Platform module models are loaded as read-only serialized models, so the check
        // `sourceModel !is EditableSModel` triggers the same error branch used for console
        // node rejection.
        val langToolset = MPSLanguageMcpToolset()
        val conceptResp = runTool(langToolset) {
            it.mps_mcp_get_concept_details(
                conceptRefs = listOf("jetbrains.mps.lang.core.structure.BaseConcept"),
            )
        }
        // get_concept_details inlines small results and falls back to a temp-file path.
        val conceptObj = payloadArrayFromOkData(conceptResp).get(0).asJsonObject
        val sourceNodeRef = conceptObj.get("sourceNode").asString
        assertTrue("sourceNode reference should not be empty", sourceNodeRef.isNotEmpty())

        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(
                MPSAlterOperation.COPY_NODE,
                """{ "nodeReference": "$sourceNodeRef" }""",
            )
        }
        val err = expectErr(response)
        assertTrue(
            "expected rejection for platform node, got: $err",
            err.contains("not editable") || err.contains("Console") || err.contains("not part of the project")
        )
    }

    // ── alter_nodes: FIX_REFERENCES ────────────────────────────────────────────────

    @Test
    fun `alter_nodes FIX_REFERENCES on a clean root returns counts payload`() {
        val ref = createConceptRoot("FixHost")
        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.FIX_REFERENCES, """{ "nodeReference": "$ref" }""")
        }
        // ok envelope; data is a JSON string with `fixed` and `repointed` keys.
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
        val raw = if (obj.get("data").isJsonPrimitive) obj.get("data").asString else obj.get("data").toString()
        val payload = JsonParser.parseString(raw).asJsonObject
        assertTrue("payload must include 'fixed' counter: $payload", payload.has("fixed"))
        assertTrue("payload must include 'repointed' counter: $payload", payload.has("repointed"))
    }

    // ── print_node_json ──────────────────────────────────────────────────────────────────

    @Test
    fun `print_node_json shallow inlines a small printout in data`() {
        val ref = createConceptRoot("PrintTarget")
        val response = runTool(toolset) { it.mps_mcp_print_node(ref, deep = false) }
        // A single concept root is far below the default 20000-character threshold, so `data`
        // must be the node object itself — no second call to read a temp file.
        val envelope = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", envelope.get("ok").asBoolean)
        assertTrue(
            "a small printout must be inlined as a JSON object in `data`, got: ${envelope.get("data")}",
            envelope.get("data").isJsonObject,
        )
        val node = envelope.getAsJsonObject("data")
        assertEquals("PrintTarget", node.get("name").asString)
        assertEquals("ConceptDeclaration", node.get("concept").asString)
    }

    @Test
    fun `print_node_json falls back to a temp-file path above maxInlineBytes`() {
        val ref = createConceptRoot("TinyThresholdTarget")
        val response = runTool(toolset) { it.mps_mcp_print_node(ref, deep = false, maxInlineBytes = 1) }
        val path = extractFilePathFromData(response)
        val text = java.io.File(path).readText()
        assertTrue("saved file must contain the printed concept: $text", text.contains("TinyThresholdTarget"))
        assertTrue(text.contains("ConceptDeclaration"))
    }

    @Test
    fun `print_node_json deep includes descendant property names`() {
        val ref = createConceptRoot("DeepPrintHost")
        addPropertyChild(ref, "deepKid", "string")
        val response = runTool(toolset) { it.mps_mcp_print_node(ref, deep = true) }
        val text = payloadFromOkData(response).toString()
        assertTrue("deep print must include the child property name: $text", text.contains("deepKid"))
    }

    @Test
    fun `print_node_json emits an enum property at its default with the isDefault flag`() {
        // A property holding its enumeration's default stores nothing, and that is exactly the case
        // that used to disappear from the printout (study defects D5/D12). The node factory may
        // pre-set such a property, so the test deletes it to reach the "genuinely unset" state
        // instead of depending on what the factory did.
        val ref = createConceptRoot("DefaultPropProbe")
        val (propertyName, defaultLiteral) = unsetDefaultedEnumProperty(ref)

        val printed = payloadObjectFromOkData(runTool(toolset) { it.mps_mcp_print_node(ref, deep = false) })
        val properties = printed.getAsJsonArray("properties").associate { entry ->
            entry.asJsonObject.get("name").asString to entry.asJsonObject
        }

        val entry = properties[propertyName]
        assertNotNull("an unset defaulted enum property must be printed, not omitted: $printed", entry)
        assertEquals("the default literal is the printed value", defaultLiteral, entry!!.get("value").asString)
        assertTrue("the printed default must be flagged: $entry", entry.get("isDefault").asBoolean)
        for ((name, property) in properties) {
            if (!property.has("isDefault")) continue
            val type = property.get("type").asString
            assertTrue(
                "only an enum or boolean property can be flagged as holding its default, but '$name' is $type",
                type.startsWith("enum:") || type == "boolean",
            )
        }
    }

    @Test
    fun `a constrained string datatype property prints its datatype name as type`() {
        val ref = createConceptRoot("ConstrainedTypeProbe")
        val constrained = readOnRepo {
            resolveNode(ref).concept.properties
                .filter { it.type is SConstrainedStringDatatypeAdapter }
                .associate { it.name to (it.type as SNamedElement).name }
        }
        assertTrue("test precondition: ConceptDeclaration declares a constrained string property", constrained.isNotEmpty())
        val printed = payloadObjectFromOkData(runTool(toolset) { it.mps_mcp_print_node(ref, deep = false) })
        val types = printed.getAsJsonArray("properties").associate { entry ->
            entry.asJsonObject.get("name").asString to entry.asJsonObject.get("type").asString
        }
        for ((name, type) in types) assertFalse("'$name' has an object-hash type: $type", type.contains("@"))
        assertTrue(types.toString(), constrained.keys.any { it in types })
        for ((name, datatype) in constrained) if (name in types) assertEquals(name, datatype, types[name])
        val details = payloadArrayFromOkData(runTool(MPSLanguageMcpToolset()) {
            it.mps_mcp_get_concept_details(conceptRefs = listOf("jetbrains.mps.lang.structure.structure.ConceptDeclaration"))
        }).first().asJsonObject.getAsJsonArray("properties")
            .associate { it.asJsonObject.get("name").asString to it.asJsonObject.get("type").asString }
        for ((name, type) in types) if (name in details && !type.startsWith("enum:")) assertEquals(name, details[name], type)
    }

    @Test
    fun `a refused constrained string value names its data type and pattern in the warning`() {
        // D212: the warning interpolated the SDataType object (`SConstrainedStringDatatypeAdapter@15b9c99a`).
        val ref = createConceptRoot("ConstrainedTypeRefusal")
        val (property, datatype, pattern, bad) = readOnRepo {
            val node = resolveNode(ref)
            node.concept.properties.firstNotNullOfOrNull { p ->
                val type = p.type as? SConstrainedStringDatatypeAdapter ?: return@firstNotNullOfOrNull null
                val regex = type.pattern ?: return@firstNotNullOfOrNull null
                listOf("@@ not valid @@", " ", "#", "9-9-9").firstOrNull { !type.isInstanceOf(it) }
                    ?.let { listOf(p.name, type.name, regex.pattern(), it) }
            }
        } ?: error("test precondition: ConceptDeclaration declares a constrained string property with a pattern")
        val response = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY, properties = listOf(listOf(ref, property, bad)))
        }
        val envelope = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", envelope.get("ok").asBoolean)
        val row = parseRowObject(envelope.getAsJsonArray("data").get(0))
        val warnings = row.getAsJsonArray("warnings")?.map { it.asString }.orEmpty()
        val refusal = warnings.singleOrNull { it.contains("is not a valid") } ?: error("expected one refusal warning: $warnings")
        assertFalse("the data type must not print as an object: $refusal", refusal.contains("@") && refusal.contains("Adapter"))
        assertTrue("the warning names the data type and its pattern: $refusal", refusal.contains("is not a valid $datatype (pattern $pattern)"))
    }

    @Test
    fun `a printout carrying a defaulted enum property is still accepted as a blueprint`() {
        // Round-trip guard for the flag above: the mutation tools consume printouts, and the
        // default literal's name is a value the property writer accepts.
        val ref = createConceptRoot("RoundTripProbe")
        unsetDefaultedEnumProperty(ref)
        val printed = payloadObjectFromOkData(runTool(toolset) { it.mps_mcp_print_node(ref, deep = false) })
        assertTrue(
            "test precondition: the printout must carry a flagged default",
            printed.getAsJsonArray("properties").any { it.asJsonObject.has("isDefault") },
        )

        val response = runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_insert_root_node_from_json(structureModelRef, JsonOrText(printed.toString()), dryRun = true)
        }
        val data = expectOk(response)
        assertTrue("the printout must validate as a blueprint: $response", data.get("dryRun").asBoolean)
    }

    @Test
    fun `print_node_json emits stored and unset false booleans, omits deprecated unset booleans, and keeps integers unchanged`() {
        val sol = createSolution("d70.bool.sol${System.nanoTime()}")
        val model = createModel(sol, "d70.bool.model")
        val modelRef = modelRefOf(model)

        // Insert a ClassConcept with two static fields: BooleanConstant(false) and IntegerConstant(0).
        val classBlueprint = """
            {
              "concept": "jetbrains.mps.baseLanguage.structure.ClassConcept",
              "properties": [ { "name": "name", "value": "BoolIntProbe" } ],
              "children": [
                {
                  "role": "member",
                  "nodes": [
                    {
                      "concept": "jetbrains.mps.baseLanguage.structure.StaticFieldDeclaration",
                      "properties": [ { "name": "name", "value": "B" } ],
                      "children": [
                        { "role": "type", "nodes": [ { "concept": "jetbrains.mps.baseLanguage.structure.BooleanType" } ] },
                        { "role": "initializer", "nodes": [ { "concept": "jetbrains.mps.baseLanguage.structure.BooleanConstant", "properties": [ { "name": "value", "value": "false" } ] } ] }
                      ]
                    },
                    {
                      "concept": "jetbrains.mps.baseLanguage.structure.StaticFieldDeclaration",
                      "properties": [ { "name": "name", "value": "I" } ],
                      "children": [
                        { "role": "type", "nodes": [ { "concept": "jetbrains.mps.baseLanguage.structure.IntegerType" } ] },
                        { "role": "initializer", "nodes": [ { "concept": "jetbrains.mps.baseLanguage.structure.IntegerConstant", "properties": [ { "name": "value", "value": "0" } ] } ] }
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()
        // Raw write: through its setter a false boolean is stored implicitly (unset), and this test
        // needs a stored "false", as a model saved by older tools or by hand can hold.
        val classRef = expectOk(runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_insert_root_node_from_json(modelRef, JsonOrText(classBlueprint), runConstraintHandlers = false)
        }).get("reference").asString

        val (boolRef, intRef) = readOnRepo {
            val root = resolveNode(classRef)
            val descendants = jetbrains.mps.lang.smodel.generator.smodelAdapter.SNodeOperations.getNodeDescendants(root, null, false, emptyArray())
            val boolNode = descendants.single { it.concept.name == "BooleanConstant" }
            val intNode = descendants.single { it.concept.name == "IntegerConstant" }
            PersistenceFacade.getInstance().asString(boolNode.reference) to PersistenceFacade.getInstance().asString(intNode.reference)
        }

        // 1. Stored BooleanConstant(false): printed as "value":"false" WITHOUT "isDefault".
        val storedBoolPrinted = payloadObjectFromOkData(runTool(toolset) { it.mps_mcp_print_node(boolRef, deep = false) })
        val storedBoolProp = storedBoolPrinted.getAsJsonArray("properties").map { it.asJsonObject }.single { it.get("name").asString == "value" }
        assertEquals("false", storedBoolProp.get("value").asString)
        assertFalse("stored false boolean must not be flagged isDefault: $storedBoolProp", storedBoolProp.has("isDefault"))

        // 2. Unset BooleanConstant.value: printed as "value":"false" WITH "isDefault":true.
        executeCommand {
            val node = resolveNode(boolRef)
            val valueProp = node.concept.properties.single { it.name == "value" }
            node.setProperty(valueProp, null)
        }
        val unsetBoolPrinted = payloadObjectFromOkData(runTool(toolset) { it.mps_mcp_print_node(boolRef, deep = false) })
        val unsetBoolProp = unsetBoolPrinted.getAsJsonArray("properties").map { it.asJsonObject }.single { it.get("name").asString == "value" }
        assertEquals("false", unsetBoolProp.get("value").asString)
        assertTrue("unset false boolean must be flagged isDefault: $unsetBoolProp", unsetBoolProp.get("isDefault")?.asBoolean == true)

        // 3. Deprecated unset booleans on ClassConcept must be omitted while non-deprecated unset booleans are emitted.
        val classPrinted = payloadObjectFromOkData(runTool(toolset) { it.mps_mcp_print_node(classRef, deep = false) })
        val classProps = classPrinted.getAsJsonArray("properties").map { it.asJsonObject }
        val abstractProp = classProps.singleOrNull { it.get("name").asString == "abstractClass" }
        assertNotNull("non-deprecated unset boolean 'abstractClass' must be printed: $classPrinted", abstractProp)
        assertEquals("false", abstractProp!!.get("value").asString)
        assertTrue("unset 'abstractClass' must be flagged isDefault: $abstractProp", abstractProp.get("isDefault")?.asBoolean == true)
        for (prop in classProps) {
            val isDeprecated = prop.get("deprecated")?.asString?.startsWith("true") == true
            val isDefault = prop.get("isDefault")?.asBoolean == true
            assertFalse("deprecated unset property must not be emitted with isDefault: $prop", isDeprecated && isDefault)
        }

        // 4. Stored IntegerConstant(0): printed as "value":"0" WITHOUT "isDefault".
        val intPrinted = payloadObjectFromOkData(runTool(toolset) { it.mps_mcp_print_node(intRef, deep = false) })
        val intProp = intPrinted.getAsJsonArray("properties").map { it.asJsonObject }.single { it.get("name").asString == "value" }
        assertEquals("0", intProp.get("value").asString)
        assertFalse("stored integer 0 must not be flagged isDefault: $intProp", intProp.has("isDefault"))

        // 5. Unset integer property (PureMigrationScript.fromVersion): must remain omitted.
        val migBlueprint = """
            {
              "concept": "jetbrains.mps.lang.migration.structure.PureMigrationScript",
              "properties": [ { "name": "name", "value": "UnversionedIntProbe" }, { "name": "fromVersion" } ]
            }
        """.trimIndent()
        val migRef = expectOk(runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_insert_root_node_from_json(modelRef, JsonOrText(migBlueprint))
        }).get("reference").asString
        val migPrinted = payloadObjectFromOkData(runTool(toolset) { it.mps_mcp_print_node(migRef, deep = false) })
        val migPropNames = migPrinted.getAsJsonArray("properties").map { it.asJsonObject.get("name").asString }
        assertFalse("unset integer property fromVersion must remain omitted: $migPrinted", "fromVersion" in migPropNames)
    }

    @Test
    fun `print_node_json boolean round-trip preserves false on factory-initialized boolean and honors edited isDefault true`() {
        val sol = createSolution("d70.style.sol${System.nanoTime()}")
        val model = createModel(sol, "d70.style.model")
        val modelRef = modelRefOf(model)

        // ConceptEditorDeclaration -> CellModel_Constant -> PunctuationLeftStyleClassItem (constructor/factory initializes flag=true).
        val editorBlueprint = """
            {
              "concept": "jetbrains.mps.lang.editor.structure.ConceptEditorDeclaration",
              "children": [
                {
                  "role": "cellModel",
                  "nodes": [
                    {
                      "concept": "jetbrains.mps.lang.editor.structure.CellModel_Constant",
                      "properties": [ { "name": "text", "value": "x" } ],
                      "children": [
                        {
                          "role": "styleItem",
                          "nodes": [
                            { "concept": "jetbrains.mps.lang.editor.structure.PunctuationLeftStyleClassItem" }
                          ]
                        }
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()
        val editorRef = expectOk(runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_insert_root_node_from_json(modelRef, JsonOrText(editorBlueprint))
        }).get("reference").asString

        val (cellRef, itemRef) = readOnRepo {
            val root = resolveNode(editorRef)
            val cell = root.children.single { it.concept.name == "CellModel_Constant" }
            val item = cell.children.single { it.concept.name == "PunctuationLeftStyleClassItem" }
            val flagProp = item.concept.properties.single { it.name == "flag" }
            assertEquals("precondition: factory/constructor initializes flag to true", true, org.jetbrains.mps.openapi.model.SNodeAccessUtil.getPropertyValue(item, flagProp))
            PersistenceFacade.getInstance().asString(cell.reference) to PersistenceFacade.getInstance().asString(item.reference)
        }

        // Unset flag (false, as SPropertyOperations.assign(item, flag, false) does).
        executeCommand {
            val item = resolveNode(itemRef)
            val flagProp = item.concept.properties.single { it.name == "flag" }
            item.setProperty(flagProp, null)
        }

        val printedItem = payloadObjectFromOkData(runTool(toolset) { it.mps_mcp_print_node(itemRef, deep = true) })
        val flagEntry = printedItem.getAsJsonArray("properties").map { it.asJsonObject }.single { it.get("name").asString == "flag" }
        assertEquals("false", flagEntry.get("value").asString)
        assertTrue("unset false flag must carry isDefault:true: $flagEntry", flagEntry.get("isDefault")?.asBoolean == true)

        // Replay printed JSON into styleItem: must preserve false (clearing the constructor/factory's true).
        val replayedRef = expectOk(runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = cellRef, childRole = "styleItem", childJson = printedItem.toString(),
            )
        }).get("reference").asString
        readOnRepo {
            val replayed = resolveNode(replayedRef)
            val flagProp = replayed.concept.properties.single { it.name == "flag" }
            assertFalse("replayed isDefault:true false must remain unset", org.jetbrains.mps.openapi.model.SNodeAccessUtil.hasProperty(replayed, flagProp))
            assertEquals("replayed PunctuationLeftStyleClassItem.flag must stay false", false, org.jetbrains.mps.openapi.model.SNodeAccessUtil.getPropertyValue(replayed, flagProp))
        }

        // Edit "value" to "true" while leaving "isDefault": true intact: must write true.
        val editedItem = printedItem.deepCopy()
        editedItem.getAsJsonArray("properties").map { it.asJsonObject }.single { it.get("name").asString == "flag" }
            .addProperty("value", "true")
        val editedRef = expectOk(runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = cellRef, childRole = "styleItem", childJson = editedItem.toString(),
            )
        }).get("reference").asString
        readOnRepo {
            val edited = resolveNode(editedRef)
            val flagProp = edited.concept.properties.single { it.name == "flag" }
            assertEquals("edited isDefault:true value:'true' must write true", true, org.jetbrains.mps.openapi.model.SNodeAccessUtil.getPropertyValue(edited, flagProp))
        }
    }

    // ── print_node_json: stored features the concept does not declare (D89) ─────────────

    /**
     * A root whose concept belongs to a language that does not exist, as a sandbox of a language
     * that was never built looks: `name` = G1, an invented `size` = 3, one child in an invented
     * `parts` role (itself a ghost with `size` = 7), and an invented `buddy` reference to [buddy].
     */
    private class GhostFixture(val root: SNode, val child: SNode, val conceptName: String) {
        val ref: String get() = PersistenceFacade.getInstance().asString(root.reference)
    }

    private fun createGhostRoot(model: org.jetbrains.mps.openapi.model.SModel, buddy: SNode): GhostFixture {
        val uuid = java.util.UUID.randomUUID()
        val (hi, lo) = uuid.mostSignificantBits to uuid.leastSignificantBits
        val conceptName = "ghost${System.nanoTime()}.structure.Ghost"
        val concept = MetaAdapterFactory.getConcept(hi, lo, 1L, conceptName)
        val size = MetaAdapterFactory.getProperty(hi, lo, 1L, 11L, "size")
        val parts = MetaAdapterFactory.getContainmentLink(hi, lo, 1L, 12L, "parts")
        val buddyLink = MetaAdapterFactory.getReferenceLink(hi, lo, 1L, 13L, "buddy")
        lateinit var root: SNode
        lateinit var child: SNode
        executeCommand {
            root = jetbrains.mps.smodel.SNode(concept)
            root.setProperty(SNodeUtil.property_INamedConcept_name, "G1")
            root.setProperty(size, "3")
            child = jetbrains.mps.smodel.SNode(concept)
            child.setProperty(size, "7")
            root.addChild(parts, child)
            root.setReferenceTarget(buddyLink, buddy)
            model.addRootNode(root)
        }
        return GhostFixture(root, child, conceptName)
    }

    private fun deleteNode(node: SNode) = executeCommand { if (node.model != null) node.delete() }

    private fun byKey(array: com.google.gson.JsonArray, key: String): Map<String, JsonObject> =
        array.associate { it.asJsonObject.get(key).asString to it.asJsonObject }

    /** Every object key anywhere in [element], for the byte-compatibility guard. */
    private fun allKeys(element: JsonElement): Set<String> = when {
        element.isJsonObject -> element.asJsonObject.entrySet().flatMap { (k, v) -> allKeys(v) + k }.toSet()
        element.isJsonArray -> element.asJsonArray.flatMap { allKeys(it) }.toSet()
        else -> emptySet()
    }

    private fun warningsOf(response: String): List<String> =
        JsonParser.parseString(response).asJsonObject.getAsJsonArray("warnings")?.map { it.asString } ?: emptyList()

    @Test
    fun `print_node_json prints the stored content of a node whose concept is not loaded`() {
        val buddyRef = createConceptRoot("GhostBuddy")
        val model = createModel(createSolution(), "ghost.sandbox${System.nanoTime()}")
        val ghost = createGhostRoot(model, resolveNodeRef(buddyRef))
        try {
            val response = runTool(toolset) { it.mps_mcp_print_node(ghost.ref, deep = false) }
            val printed = payloadObjectFromOkData(response)
            assertFalse("the record must say its concept is not loaded: $printed", printed.get("conceptLoaded").asBoolean)

            val properties = byKey(printed.getAsJsonArray("properties"), "name")
            val size = properties["size"]
            assertNotNull("the stored 'size' must be printed: $printed", size)
            assertEquals("3", size!!.get("value").asString)
            assertFalse(size.get("declared").asBoolean)
            assertFalse("an invalid property has no type: $size", size.has("type"))
            val name = properties["name"]
            assertNotNull("the stored name must be printed: $printed", name)
            assertEquals("the raw read works for a valid feature too", "G1", name!!.get("value").asString)
            assertFalse(name.get("declared").asBoolean)
            assertTrue("INamedConcept.name is valid, so it keeps its type: $name", name.has("type"))

            val parts = byKey(printed.getAsJsonArray("children"), "role")["parts"]
            assertNotNull("the stored child role must be printed: $printed", parts)
            assertFalse(parts!!.get("declared").asBoolean)
            assertFalse("an invalid link has no cardinality: $parts", parts.has("cardinality"))
            assertEquals(1, parts.getAsJsonArray("children").size())

            val buddy = byKey(printed.getAsJsonArray("references"), "role")["buddy"]
            assertNotNull("the stored reference must be printed: $printed", buddy)
            assertFalse(buddy!!.get("declared").asBoolean)
            assertFalse("an invalid link has no type: $buddy", buddy.has("type"))
            assertEquals(buddyRef, buddy.get("targetReference").asString)

            val warnings = warningsOf(response)
            assertEquals("exactly one envelope warning: $response", 1, warnings.size)
            assertTrue("the warning names the persisted concept FQN: $warnings", warnings.single().contains(ghost.conceptName))
        } finally {
            deleteNode(ghost.root)
        }
    }

    @Test
    fun `print_node_json deep inlines the children of a node whose concept is not loaded`() {
        val model = createModel(createSolution(), "ghost.sandbox${System.nanoTime()}")
        val ghost = createGhostRoot(model, resolveNodeRef(createConceptRoot("GhostBuddyDeep")))
        try {
            val response = runTool(toolset) { it.mps_mcp_print_node(ghost.ref, deep = true) }
            val printed = payloadObjectFromOkData(response)
            val child = byKey(printed.getAsJsonArray("children"), "role")["parts"]!!.getAsJsonArray("nodes").single().asJsonObject
            assertFalse(child.get("conceptLoaded").asBoolean)
            assertEquals("7", byKey(child.getAsJsonArray("properties"), "name")["size"]!!.get("value").asString)
            assertEquals("root and child share one concept, so one warning: $response", 1, warningsOf(response).size)
        } finally {
            deleteNode(ghost.root)
        }
    }

    @Test
    fun `get_project_structure marks and warns about nodes whose concept is not loaded`() {
        val model = createModel(createSolution(), "ghost.sandbox${System.nanoTime()}")
        val ghost = createGhostRoot(model, resolveNodeRef(createConceptRoot("GhostBuddyDump")))
        try {
            val response = runTool(MPSProjectMcpToolset()) {
                it.mps_mcp_get_project_structure(includeNodes = true, startingPoint = modelRefOf(model))
            }
            val root = payloadObjectFromOkData(response).getAsJsonArray("rootNodes").single().asJsonObject
            assertFalse("the dump marks the root: $root", root.get("conceptLoaded").asBoolean)
            assertTrue("the dump prints the stored child: $root", root.toString().contains("\"parts\""))
            assertTrue("the dump envelope warns: $response", warningsOf(response).single().contains(ghost.conceptName))

            // The names projection: undeclared roles are inlined with includeNodes, and a roots
            // listing without includeNodes still marks the node and warns.
            val namesDump = runTool(MPSProjectMcpToolset()) {
                it.mps_mcp_get_project_structure(includeNodes = true, nodeDetail = "names", startingPoint = modelRefOf(model))
            }
            val namesRoot = payloadObjectFromOkData(namesDump).getAsJsonArray("rootNodes").single().asJsonObject
            val parts = byKey(namesRoot.getAsJsonArray("children"), "role")["parts"]
            assertNotNull("names+includeNodes inlines the undeclared role: $namesRoot", parts)
            assertFalse(parts!!.get("declared").asBoolean)
            val listing = runTool(MPSProjectMcpToolset()) {
                it.mps_mcp_get_project_structure(includeRootNodes = true, nodeDetail = "names", startingPoint = modelRefOf(model))
            }
            val listed = payloadObjectFromOkData(listing).getAsJsonArray("rootNodes").single().asJsonObject
            assertFalse("a names roots listing marks the node: $listed", listed.get("conceptLoaded").asBoolean)
            assertTrue("a names roots listing warns: $listing", warningsOf(listing).single().contains(ghost.conceptName))
        } finally {
            deleteNode(ghost.root)
        }
    }

    /** A fresh concept root holding a value for a property its concept does not declare. */
    private fun conceptRootWithStaleProperty(name: String): Pair<String, org.jetbrains.mps.openapi.language.SProperty> {
        val ref = createConceptRoot(name)
        val node = resolveNodeRef(ref)
        val stale = readOnRepo { MetaAdapterFactory.getProperty(node.concept, 0x7ffffff0_0000_0011L, "staleProp") }
        executeCommand { node.setProperty(stale, "kept") }
        return ref to stale
    }

    @Test
    fun `print_node_json marks a stale stored property of a loaded concept`() {
        val (ref, _) = conceptRootWithStaleProperty("StalePropHost")
        val response = runTool(toolset) { it.mps_mcp_print_node(ref, deep = false) }
        val printed = payloadObjectFromOkData(response)
        val stale = byKey(printed.getAsJsonArray("properties"), "name")["staleProp"]
        assertNotNull("the stale property must be printed: $printed", stale)
        assertFalse(stale!!.get("declared").asBoolean)
        assertFalse("its owner has no descriptor entry, so no type: $stale", stale.has("type"))
        assertFalse("the concept is loaded: $printed", printed.has("conceptLoaded"))
        assertTrue("no envelope warning for a loaded concept: $response", warningsOf(response).isEmpty())
    }

    @Test
    fun `a printout with a stale property round-trips and keeps the stored value`() {
        val (ref, stale) = conceptRootWithStaleProperty("StaleRoundTrip")
        val printed = payloadObjectFromOkData(runTool(toolset) { it.mps_mcp_print_node(ref, deep = true) })
        val response = runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_update_root_node_from_json(ref, JsonOrText(printed.toString()))
        }
        expectOk(response)
        assertTrue(
            "the skipped property is reported: $response",
            warningsOf(response).any { it.contains("staleProp") && it.contains("left as it is") },
        )
        assertEquals("kept", readOnRepo { resolveNodeRef(ref).getProperty(stale) })
    }

    @Test
    fun `a blueprint with a declared-false child role is rejected and the root is unchanged`() {
        val ref = createConceptRoot("UndeclaredRoleHost")
        val printed = payloadObjectFromOkData(runTool(toolset) { it.mps_mcp_print_node(ref, deep = true) })
        val before = printed.toString()
        printed.getAsJsonArray("children").add(JsonParser.parseString(
            """{"role":"ghostRole","declared":false,"nodes":[{"concept":"jetbrains.mps.lang.structure.structure.PropertyDeclaration","properties":[{"name":"name","value":"x"}]}]}"""
        ))
        val error = expectErr(runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_update_root_node_from_json(ref, JsonOrText(printed.toString()))
        })
        assertTrue("the rejection names the marker and the recovery: $error", error.contains("declared:false") && error.contains("MAKE"))
        val after = payloadObjectFromOkData(runTool(toolset) { it.mps_mcp_print_node(ref, deep = true) }).toString()
        assertEquals("the root must be unchanged", before, after)
    }

    @Test
    fun `a printout holding a node whose concept is not loaded is rejected on update`() {
        val ref = createConceptRoot("GhostChildHost")
        val host = resolveNodeRef(ref)
        val uuid = java.util.UUID.randomUUID()
        val ghostConcept = MetaAdapterFactory.getConcept(uuid.mostSignificantBits, uuid.leastSignificantBits, 1L, "ghostc.structure.Ghost")
        val link = readOnRepo { host.concept.containmentLinks.single { it.name == "propertyDeclaration" } }
        executeCommand { host.addChild(link, jetbrains.mps.smodel.SNode(ghostConcept)) }
        val printed = payloadObjectFromOkData(runTool(toolset) { it.mps_mcp_print_node(ref, deep = true) })
        val error = expectErr(runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_update_root_node_from_json(ref, JsonOrText(printed.toString()))
        })
        assertTrue("the rejection names the marker: $error", error.contains("conceptLoaded:false"))
        assertTrue(
            "a nested node can be left out of the blueprint: $error",
            error.contains("Node at $.children[") && error.contains(
                "print the node again, or remove the node from the blueprint (mps_mcp_update_root_node_from_json then deletes the stored node)."
            ),
        )
        assertEquals("the ghost child must still be stored", 1, readOnRepo { host.getChildren(link).count() })
    }

    @Test
    fun `a printout of a root whose concept is not loaded is rejected on update with a root-level hint`() {
        val model = createModel(createSolution(), "ghost.sandbox${System.nanoTime()}")
        val ghost = createGhostRoot(model, resolveNodeRef(createConceptRoot("GhostBuddyUpdate")))
        try {
            val printed = payloadObjectFromOkData(runTool(toolset) { it.mps_mcp_print_node(ghost.ref, deep = true) })
            val error = expectErr(runTool(MPSRootNodeMcpToolset()) {
                it.mps_mcp_update_root_node_from_json(ghost.ref, JsonOrText(printed.toString()))
            })
            assertTrue(
                "the rejection is about the root itself: $error",
                error.contains("Node at $ is marked conceptLoaded:false: concept '") &&
                    error.contains("' was not loaded when this node was printed (its language was not loaded or no longer declared it)"),
            )
            assertTrue(
                "a root cannot be removed from its own blueprint, only deleted: $error",
                error.contains("print the node again, or, if the root is no longer wanted, delete it with " +
                    "mps_mcp_update_root_node_from_json operation DELETE."),
            )
            assertFalse("no remove-from-the-blueprint hint for the root: $error", error.contains("remove the node from the blueprint"))
            readOnRepo {
                assertEquals("the root keeps its name", "G1", ghost.root.getProperty(SNodeUtil.property_INamedConcept_name))
                assertEquals("the root keeps its child", 1, ghost.root.children.count())
            }
        } finally {
            deleteNode(ghost.root)
        }
    }

    @Test
    fun `a normal printout carries no D89 markers and no warnings`() {
        val ref = createConceptRoot("PlainPrint")
        addPropertyChild(ref, "plainKid", "string")
        val response = runTool(toolset) { it.mps_mcp_print_node(ref, deep = true) }
        val keys = allKeys(payloadFromOkData(response))
        assertFalse("no declared key: $response", "declared" in keys)
        assertFalse("no conceptLoaded key: $response", "conceptLoaded" in keys)
        assertTrue("no warnings: $response", warningsOf(response).isEmpty())
    }

    // ── update_node ADD CHILD: responseDetail ────────────────────────────────────────────

    @Test
    fun `update_node ADD CHILD returns the full envelope by default`() {
        val parentRef = createConceptRoot("AddChildFull")
        val response = addPropertyChildResponse(parentRef, "pFull", responseDetail = null)

        val data = expectOk(response)
        assertTrue("the default response is the full node envelope: $response", data.has("conceptDoc"))
        assertTrue("the full envelope reports the landing index: $response", data.has("index"))
    }

    @Test
    fun `update_node ADD CHILD responseDetail summary returns the compact form`() {
        val parentRef = createConceptRoot("AddChildSummary")
        val response = addPropertyChildResponse(parentRef, "pSummary", responseDetail = "summary")

        val data = expectOk(response)
        assertEquals(1, data.get("added").asInt)
        val nodes = data.getAsJsonArray("nodes").map { it.asJsonObject }
        assertEquals(1, nodes.size)
        assertEquals(
            "a summary entry is {name, reference, concept}: ${nodes.first()}",
            setOf("name", "reference", "concept"), nodes.first().keySet(),
        )
        assertEquals("pSummary", nodes.first().get("name").asString)
        assertFalse("the summary must drop conceptDoc: $data", data.has("conceptDoc"))
        assertTrue("the summary must keep the fix-references counters: $data", data.has("fixReferences"))

        readOnRepo {
            val child = resolveNode(parentRef).children.singleOrNull { it.name == "pSummary" }
            assertNotNull("the child must really have been added: $response", child)
        }
    }

    @Test
    fun `update_node ADD CHILD rejects an unknown responseDetail before mutating`() {
        val parentRef = createConceptRoot("AddChildBadDetail")
        val response = addPropertyChildResponse(parentRef, "pBad", responseDetail = "brief")

        val error = expectErr(response)
        assertTrue("the error must list the allowed values: $error", error.contains("summary") && error.contains("full"))
        readOnRepo {
            assertTrue(
                "a rejected responseDetail must not add anything: $error",
                resolveNode(parentRef).children.none { it.name == "pBad" },
            )
        }
    }

    @Test
    fun `print_node_json returns NOT_FOUND envelope for unknown reference`() {
        val response = runTool(toolset) {
            it.mps_mcp_print_node("r:00000000-0000-0000-0000-000000000000(ghost)/0", deep = false)
        }
        assertTrue(expectErr(response).contains("not found"))
    }

    // ── show_node_representation ─────────────────────────────────────────────────────────

    @Test
    fun `show_node_representation returns NOT_FOUND envelope for unknown reference`() {
        // The happy path requires booting a HeadlessEditorComponent for a structure concept,
        // which loads the editor language at runtime; the failure path is independent and is
        // the only assertion that does not depend on that runtime.
        val response = runTool(toolset) {
            it.mps_mcp_print_node(
                "r:00000000-0000-0000-0000-000000000000(ghost)/0",
                format = "HTML",
                deep = false,
            )
        }
        assertTrue(expectErr(response).contains("not found"))
    }

    // ── check_root_node_problems ─────────────────────────────────────────────────────────

    @Test
    fun `check_root_node_problems returns an ok envelope for a real root`() {
        // The checker pipeline may surface real findings for a freshly-created, never-compiled
        // ConceptDeclaration (e.g. missing extends, validation, language-runtime state), so we
        // don't pin the wording. What matters is the contract: the call succeeds with either an
        // inline "no problems found" payload or a path to a JSON file with the findings.
        val ref = createConceptRoot("CheckedRoot")
        val response = runTool(toolset) { it.mps_mcp_check_root_node_problems(ref, onlyNodesWithProblems = true) }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
        val raw = if (obj.get("data").isJsonPrimitive) obj.get("data").asString else obj.get("data").toString()
        val saysClean = raw.contains("no problems found")
        val pointsToReport = raw.startsWith("/") && raw.endsWith(".json") && java.io.File(raw).exists()
        val inlinedReport = obj.get("data").isJsonArray || obj.get("data").isJsonObject
        assertTrue(
            "envelope data must be the 'no problems found' phrase, an inlined report, or a path to a saved report: $raw",
            saysClean || pointsToReport || inlinedReport,
        )
    }

    @Test
    fun `check_root_node_problems on a clean model reports the scope and the roots it checked`() {
        // R2 / study defect D7: agents re-checked every root because the model-level answer never
        // said what it covered. A model reference now sweeps every root and states the coverage.
        val solution = createSolution()
        val emptyModel = createModel(solution, "test.model.clean${System.nanoTime()}")

        val response = runTool(toolset) { it.mps_mcp_check_root_node_problems(modelRefOf(emptyModel)) }

        val envelope = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", envelope.get("ok").asBoolean)
        assertEquals("no problems found", envelope.get("data").asString)
        val details = envelope.getAsJsonObject("details")
        assertNotNull("the clean model answer must carry coverage details: $response", details)
        assertEquals("model", details.get("scope").asString)
        assertEquals("an empty model has no roots to check", 0, details.get("rootsChecked").asInt)
    }

    @Test
    fun `check_root_node_problems accepts a qualified model name`() {
        // D33: createModelReference on a bare name yields a name-only ref that does not resolve,
        // so the checker used to reject the same string get_project_structure startingPoint accepts.
        val modelName = "test.model.byname${System.nanoTime()}"
        val solution = createSolution()
        createModel(solution, modelName)

        val response = runTool(toolset) { it.mps_mcp_check_root_node_problems(modelName) }

        val envelope = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope for the qualified model name: $response", envelope.get("ok").asBoolean)
        assertEquals("no problems found", envelope.get("data").asString)
        val details = envelope.getAsJsonObject("details")
        assertEquals("model", details.get("scope").asString)
        assertEquals(0, details.get("rootsChecked").asInt)
    }

    @Test
    fun `check_root_node_problems on a model lists the offending root under roots`() {
        val conceptRef = createConceptRoot("ModelScopeProblem")
        clearConceptId(conceptRef)
        val rootCount = readOnRepo { structureModel.rootNodes.count() }

        val response = runTool(toolset) { it.mps_mcp_check_root_node_problems(structureModelRef) }

        val envelope = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", envelope.get("ok").asBoolean)
        val details = envelope.getAsJsonObject("details")
        assertEquals("model", details.get("scope").asString)
        assertEquals(rootCount, details.get("rootsChecked").asInt)

        val report = payloadObjectFromOkData(response)
        assertTrue("the model report must keep the model fields: $report", report.has("name") && report.has("problems"))
        val roots = report.getAsJsonArray("roots").map { it.asJsonObject }
        val entry = roots.singleOrNull { it.get("root").asString == conceptRef }
        assertNotNull("the root with the cleared conceptId must be listed: $report", entry)
        assertEquals("ModelScopeProblem", entry!!.get("name").asString)
        assertEquals("ConceptDeclaration", entry.get("concept").asString)
        assertTrue("the entry must tally its problems: $entry", entry.get("errors").asInt >= 1)
        assertTrue(
            "onlyNodesWithProblems=true must attach the per-node list: $entry",
            entry.getAsJsonArray("nodes").size() >= 1,
        )
    }

    @Test
    fun `check_root_node_problems perRoot lists every root of the model including clean ones`() {
        val brokenRef = createConceptRoot("PerRootBroken")
        clearConceptId(brokenRef)
        val otherRef = createConceptRoot("PerRootOther")
        val rootCount = readOnRepo { structureModel.rootNodes.count() }

        val response = runTool(toolset) {
            it.mps_mcp_check_root_node_problems(structureModelRef, perRoot = true)
        }

        val envelope = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", envelope.get("ok").asBoolean)
        assertEquals(rootCount, envelope.getAsJsonObject("details").get("rootsChecked").asInt)

        val entries = payloadArrayFromOkData(response).map { it.asJsonObject }
        assertEquals("perRoot must answer for every root, clean ones included", rootCount, entries.size)
        val baseKeys = setOf("root", "name", "concept", "errors", "warnings")
        for (entry in entries) {
            val total = entry.get("errors").asInt + entry.get("warnings").asInt
            val expectedKeys = if (total == 0) baseKeys else baseKeys + "messages"
            assertEquals(
                "clean rows have $baseKeys and rows with problems add messages: $entry",
                expectedKeys, entry.keySet() - "moreMessages",
            )
        }
        val refs = entries.map { it.get("root").asString }.toSet()
        assertTrue("both roots must be covered: $refs", refs.containsAll(setOf(brokenRef, otherRef)))
        val broken = entries.single { it.get("root").asString == brokenRef }
        assertTrue("the broken root must report at least one error: $broken", broken.get("errors").asInt >= 1)
        val messages = broken.getAsJsonArray("messages").map { it.asJsonObject }
        assertTrue("the broken root must carry at least one error entry: $messages", messages.any { it.get("severity").asString == "error" })
        if (!broken.has("moreMessages")) {
            assertEquals(
                "message counts must sum to errors + warnings when uncapped: $broken",
                broken.get("errors").asInt + broken.get("warnings").asInt,
                messages.sumOf { it.get("count").asInt },
            )
        }
        for (msg in messages) {
            val nodeRef = msg.get("node").asString
            readOnRepo {
                val resolved = resolveNode(nodeRef)
                assertEquals(
                    "message node '$nodeRef' must belong to the broken root: $msg",
                    brokenRef,
                    PersistenceFacade.getInstance().asString(resolved.containingRoot.reference),
                )
            }
        }
    }

    // ── module scope (D63) ─────────────────────────────────────────────────────────────────

    private fun moduleRefOf(module: SModule): String = PersistenceFacade.getInstance().asString(module.moduleReference)

    // D118: an `info` item (BaseLanguage's "It's recommended to use string type" on a java.lang.String
    // field type) never makes a check unclean; it is summarized in details.infoMessages.

    private class InfoHost(val solution: Solution, val model: SModel, val rootRef: String)

    /**
     * A fresh solution model (or [host]'s) with `public class <name> { <body> }` parsed in as a root.
     * Public, with public members, so BaseLanguage's "never used" warnings stay out of the fixture.
     */
    private fun createInfoHost(name: String, body: String, host: InfoHost? = null): InfoHost {
        val solution = host?.solution ?: createSolution()
        val model = host?.model ?: createModel(solution, "${solution.moduleName}.code")
        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"public class $name { $body }","featureKind":"CLASS",
                    "insert":{"mode":"root","modelRef":"${modelRefOf(model)}"}}"""
            )
        }
        okEnvelope(response)
        val rootRef = readOnRepo { PersistenceFacade.getInstance().asString(model.rootNodes.single { it.name == name }.reference) }
        return InfoHost(solution, model, rootRef)
    }

    /** `data` as the clean verdict string, failing with the whole envelope when it is a report. */
    private fun verdictOf(envelope: JsonObject): String {
        val data = envelope.get("data")
        assertTrue("expected a verdict string, got a report: $envelope", data.isJsonPrimitive)
        return data.asString
    }

    private fun stringTypeHint(details: JsonObject?): JsonObject {
        assertNotNull("expected details.infoMessages", details)
        val infos = details!!.getAsJsonArray("infoMessages")
        assertNotNull("expected details.infoMessages: $details", infos)
        val hint = infos.map { it.asJsonObject }.single { it.get("message").asString.contains("string type") }
        assertEquals("info", hint.get("severity").asString)
        assertTrue("the hint must name its node: $hint", hint.has("node"))
        return hint
    }

    @Test
    fun `check_root_node_problems answers clean on an info-only root and lists the hint with its fix id`() {
        val host = createInfoHost("InfoOnly", "public java.lang.String name;")

        val envelope = okEnvelope(runTool(toolset) { it.mps_mcp_check_root_node_problems(host.rootRef) })

        assertEquals("no problems found", verdictOf(envelope))
        val hint = stringTypeHint(envelope.getAsJsonObject("details"))
        val fixId = hint.getAsJsonArray("quickFixIds").map { it.asString }.single { it.endsWith("ConvertString_QuickFix") }

        val applied = okEnvelope(runTool(MPSIntentionsMcpToolset()) {
            it.mps_mcp_apply_intention(nodeReference = hint.get("node").asString, intentionId = fixId)
        })
        assertTrue("the hint's fix must apply on its node: $applied", applied.getAsJsonObject("data").get("applied").asBoolean)
        val after = okEnvelope(runTool(toolset) { it.mps_mcp_check_root_node_problems(host.rootRef) })
        assertEquals("no problems found", verdictOf(after))
        assertFalse("the applied fix removes the hint: $after", after.getAsJsonObject("details")?.has("infoMessages") == true)
    }

    @Test
    fun `check_root_node_problems answers clean on a model whose only items are info at model and perRoot and module scope`() {
        val host = createInfoHost("InfoModel", "public java.lang.String name;")

        val clean = okEnvelope(runTool(toolset) { it.mps_mcp_check_root_node_problems(modelRefOf(host.model)) })
        assertEquals("no problems found", verdictOf(clean))
        assertEquals(1, clean.getAsJsonObject("details").get("rootsChecked").asInt)
        stringTypeHint(clean.getAsJsonObject("details"))

        val perRoot = runTool(toolset) { it.mps_mcp_check_root_node_problems(modelRefOf(host.model), perRoot = true) }
        val row = payloadArrayFromOkData(perRoot).single().asJsonObject
        assertEquals(0, row.get("errors").asInt)
        assertEquals(0, row.get("warnings").asInt)
        assertFalse("info stays out of the row's messages: $row", row.has("messages"))
        stringTypeHint(okEnvelope(perRoot).getAsJsonObject("details"))

        val module = okEnvelope(runTool(toolset) { it.mps_mcp_check_root_node_problems(moduleRefOf(host.solution)) })
        assertEquals("no problems found", verdictOf(module))
        stringTypeHint(module.getAsJsonObject("details"))
    }

    @Test
    fun `check_root_node_problems on a model lists only the erroring root and not the info-only one`() {
        val infoHost = createInfoHost("InfoSibling", "public java.lang.String name;")
        val broken = createInfoHost("BrokenSibling", "public int n = true;", infoHost)

        val envelope = okEnvelope(runTool(toolset) { it.mps_mcp_check_root_node_problems(modelRefOf(infoHost.model)) })

        val roots = envelope.getAsJsonObject("data").getAsJsonArray("roots").map { it.asJsonObject.get("root").asString }
        assertEquals("$envelope", listOf(broken.rootRef), roots)
        stringTypeHint(envelope.getAsJsonObject("details"))
    }

    @Test
    fun `check_root_node_problems drops an error that an ancestor SuppressErrorsAnnotation suppresses`() {
        // E1/E2 editor-dynamics runs: an EditorTestCase `result` with an empty mandatory operand checked
        // unclean although MPS suppresses it; the checker ignored ISuppressErrors.
        val host = createInfoHost("Suppressed", "public int n = true;")
        val before = okEnvelope(runTool(toolset) { it.mps_mcp_check_root_node_problems(host.rootRef) })
        assertTrue("the type error must be reported without a suppressor: $before", before.get("data").let { !it.isJsonPrimitive })

        okEnvelope(runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = host.rootRef, childRole = "smodelAttribute",
                childJson = """{"concept": "jetbrains.mps.lang.core.structure.SuppressErrorsAnnotation"}""",
            )
        })

        val after = okEnvelope(runTool(toolset) { it.mps_mcp_check_root_node_problems(host.rootRef) })
        assertEquals("no problems found", verdictOf(after))
        val model = okEnvelope(runTool(toolset) { it.mps_mcp_check_root_node_problems(modelRefOf(host.model)) })
        assertEquals("no problems found", verdictOf(model))
    }

    @Test
    fun `check_root_node_problems keeps the errors that a lang test has-error container expects`() {
        // lang.test's NodeOperationsContainer is an ISuppressErrors; like lang.test's TestsErrorsChecker, the check
        // ignores it, so an agent can still see that the annotated node has the error its test asserts. With an
        // attribute on the root, this is also the control that the typesystem checker still reports there.
        val host = createInfoHost("ExpectedError", "public int n = true;")
        okEnvelope(runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = host.rootRef, childRole = "smodelAttribute",
                childJson = """{"concept": "jetbrains.mps.lang.test.structure.NodeOperationsContainer", "children": [
                    {"role": "nodeOperations", "nodes": [{"concept": "jetbrains.mps.lang.test.structure.NodeErrorCheckOperation"}]}]}""",
            )
        })
        val after = okEnvelope(runTool(toolset) { it.mps_mcp_check_root_node_problems(host.rootRef) })
        assertTrue("a has-error container must not hide the error it expects: $after", !after.get("data").isJsonPrimitive)
    }

    @Test
    fun `check_root_node_problems on an unclean root drops the info-only node from data but keeps the hint even when spilled`() {
        val host = createInfoHost("MixedRoot", "public java.lang.String name; public int n = true;")

        val response = runTool(toolset) { it.mps_mcp_check_root_node_problems(host.rootRef) }
        val envelope = okEnvelope(response)
        val listed = payloadArrayFromOkData(response).map { it.asJsonObject }
        assertTrue("the error must be listed: $response", listed.isNotEmpty())
        val hint = stringTypeHint(envelope.getAsJsonObject("details"))
        assertFalse("the info-only node must not be listed: $response", listed.any { it.get("reference").asString == hint.get("node").asString })

        val spilled = okEnvelope(runTool(toolset) { it.mps_mcp_check_root_node_problems(host.rootRef, maxInlineBytes = 1) })
        assertTrue("maxInlineBytes=1 spills data to a file: $spilled", spilled.get("data").asString.endsWith(".json"))
        stringTypeHint(spilled.getAsJsonObject("details"))
    }

    @Test
    fun `a reference into an accessory model of a used language adds no import or dependency`() {
        // D234: the IDE treats a used language's accessory models as imported (ModelDependencyUpdate),
        // so a reference into one needs no model import and no module dependency on the language.
        val provider = freshLanguage()
        val library = createModel(provider, "${provider.moduleName}.library")
        val plain = createModel(provider, "${provider.moduleName}.plain")
        fun insertConcept(model: SModel, name: String): String = expectOk(runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_insert_root_node_from_json(
                modelRefOf(model),
                JsonOrText("""{ "concept": "jetbrains.mps.lang.structure.structure.ConceptDeclaration", "properties": [{ "name": "name", "value": "$name" }] }"""),
            )
        }).get("reference").asString
        val sharedRef = insertConcept(library, "Shared")
        val otherRef = insertConcept(plain, "Unshared")
        executeCommand {
            val descriptor = provider.moduleDescriptor
            descriptor.accessoryModels.add(library.reference)
            provider.setModuleDescriptor(descriptor)
            ModelImports(structureModel).addUsedLanguage(MetaAdapterByDeclaration.getLanguage(provider))
        }
        fun imports(model: SModel): Boolean = readOnRepo { (structureModel as SModelInternal).modelImports.contains(model.reference) }
        fun dependsOnProvider(): Boolean = readOnRepo { language.moduleDescriptor.dependencies.any { it.moduleRef == provider.moduleReference } }

        // SET REFERENCE with a persistent target (ensureReferenceDependencies).
        val derivedRef = createConceptRoot("AccessoryDerived")
        okEnvelope(runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = listOf(listOf(derivedRef, "extends", sharedRef)))
        })
        assertEquals("Shared", readOnRepo { resolveNode(derivedRef).references.single { it.link.name == "extends" }.targetNode?.name })
        assertFalse("an accessory model of a used language must not be imported", imports(library))
        assertFalse("nor may the module gain a dependency on that language", dependsOnProvider())

        // A blueprint reference resolved by the insert (performFixReferences).
        expectOk(runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_insert_root_node_from_json(
                structureModelRef,
                JsonOrText("""{ "concept": "jetbrains.mps.lang.structure.structure.ConceptDeclaration", "properties": [{ "name": "name", "value": "AccessoryDerived2" }], "references": [{ "role": "extends", "target": "$sharedRef" }] }"""),
            )
        })
        assertFalse("a blueprint reference into the accessory model must not import it", imports(library))
        assertFalse(dependsOnProvider())

        // Control: a model of the same language that is not an accessory model is imported as before.
        val controlRef = createConceptRoot("PlainDerived")
        okEnvelope(runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = listOf(listOf(controlRef, "extends", otherRef)))
        })
        assertTrue("a plain model must still be imported", imports(plain))
        assertTrue("and its module added as a dependency", dependsOnProvider())
    }

    @Test
    fun `an explicit reference target in a model not imported yet is kept and not repointed by name`() {
        // D249: the fix-up re-resolved every reference of the written subtree by name in its role's
        // scope. An explicit r: target in a model the source model does not import yet is out of that
        // scope, so it was "repointed" to an in-scope node of the same name, with ok and repointed=1.
        val provider = freshLanguage()
        fun remoteTwin(modelSuffix: String, name: String): Pair<SModel, String> {
            val remote = createModel(provider, "${provider.moduleName}.$modelSuffix")
            val ref = expectOk(runTool(MPSRootNodeMcpToolset()) {
                it.mps_mcp_insert_root_node_from_json(
                    modelRefOf(remote),
                    JsonOrText("""{ "concept": "jetbrains.mps.lang.structure.structure.ConceptDeclaration", "properties": [{ "name": "name", "value": "$name" }] }"""),
                )
            }).get("reference").asString
            return remote to ref
        }
        fun imports(model: SModel): Boolean = readOnRepo { (structureModel as SModelInternal).modelImports.contains(model.reference) }
        fun extendsOf(ref: String): String? = readOnRepo {
            resolveNode(ref).references.single { it.link.name == "extends" }.targetNode?.reference
                ?.let { PersistenceFacade.getInstance().asString(it) }
        }
        fun conceptBlueprint(name: String, extendsTarget: String) =
            """{ "concept": "jetbrains.mps.lang.structure.structure.ConceptDeclaration", "properties": [{ "name": "name", "value": "$name" }], "references": [{ "role": "extends", "target": "$extendsTarget" }] }"""
        fun repointed(data: JsonObject): Int = data.getAsJsonObject("fixReferences").get("repointed").asInt
        fun linkTargetOf(conceptRef: String, role: String): String? = readOnRepo {
            val link = resolveNode(conceptRef).children.single {
                it.containmentLink?.name == "linkDeclaration" && it.getProperty(SNodeUtil.property_LinkDeclaration_role) == role
            }
            link.references.single { it.link.name == "target" }.targetNode?.reference?.let { PersistenceFacade.getInstance().asString(it) }
        }

        val twin = "Twin${System.nanoTime()}"
        val (remote, remoteTwinRef) = remoteTwin("remote", twin)
        val localTwinRef = createConceptRoot(twin)

        // Control: a target given by name still resolves in the role's scope, to the local twin.
        val byName = expectOk(runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_insert_root_node_from_json(structureModelRef, JsonOrText(conceptBlueprint("NamedDerived", twin)))
        })
        assertEquals("a by-name target resolves in scope", localTwinRef, extendsOf(byName.get("reference").asString))
        assertFalse("precondition: the structure model does not import the remote model", imports(remote))

        // Insert with the default runConstraintHandlers=true, which defers the import to the handler pass;
        // the nested LinkDeclaration covers a reference below the top node (fillChildren).
        val nestedLink = """{ "role": "linkDeclaration", "nodes": [{ "concept": "jetbrains.mps.lang.structure.structure.LinkDeclaration", "properties": [{ "name": "role", "value": "nested" }, { "name": "metaClass", "value": "reference" }], "references": [{ "role": "target", "target": "$remoteTwinRef" }] }] }"""
        val inserted = expectOk(runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_insert_root_node_from_json(
                structureModelRef,
                JsonOrText(conceptBlueprint("ExplicitDerived", remoteTwinRef).removeSuffix(" }") + """, "children": [$nestedLink] }"""),
            )
        })
        val insertedRef = inserted.get("reference").asString
        assertEquals("nothing may be repointed: $inserted", 0, repointed(inserted))
        assertEquals("the explicit target is kept", remoteTwinRef, extendsOf(insertedRef))
        assertEquals("a nested explicit target is kept", remoteTwinRef, linkTargetOf(insertedRef, "nested"))
        assertTrue("and its model is imported", imports(remote))

        // A root rewrite (staged references) keeps an explicit target in another model not imported yet.
        val twin2 = "Twin${System.nanoTime()}"
        val (remote2, remoteTwin2Ref) = remoteTwin("remote2", twin2)
        createConceptRoot(twin2)
        val rewritten = expectOk(runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_update_root_node_from_json(insertedRef, JsonOrText(conceptBlueprint("ExplicitDerived", remoteTwin2Ref)))
        })
        assertEquals("nothing may be repointed on a rewrite: $rewritten", 0, repointed(rewritten))
        assertEquals("the rewritten explicit target is kept", remoteTwin2Ref, extendsOf(insertedRef))
        assertTrue(imports(remote2))

        // A child added by blueprint (createNode + fillChildrenOrDelete) keeps an explicit target too.
        val twin3 = "Twin${System.nanoTime()}"
        val (remote3, remoteTwin3Ref) = remoteTwin("remote3", twin3)
        createConceptRoot(twin3)
        val linkJson = """{ "concept": "jetbrains.mps.lang.structure.structure.LinkDeclaration", "properties": [{ "name": "role", "value": "twinRef" }, { "name": "metaClass", "value": "reference" }], "references": [{ "role": "target", "target": "$remoteTwin3Ref" }] }"""
        val added = expectOk(runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = insertedRef, childRole = "linkDeclaration", childJson = linkJson)
        })
        assertEquals("nothing may be repointed on an added child: $added", 0, repointed(added))
        assertEquals("the added child's explicit target is kept", remoteTwin3Ref, linkTargetOf(insertedRef, "twinRef"))
        assertTrue(imports(remote3))
    }

    private fun freshLanguage(withGenerator: Boolean = false): Language {
        val name = "test.modscope${System.nanoTime()}"
        val dir = createDirInProject(name)
        var lang: Language? = null
        executeCommand { lang = LanguageProducer(myProject).withGenerator(withGenerator).create(name, dir) }
        return checkNotNull(lang)
    }

    private fun okEnvelope(response: String): JsonObject {
        val envelope = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", envelope.get("ok").asBoolean)
        return envelope
    }

    private fun warningsOf(envelope: JsonObject): List<String> =
        envelope.getAsJsonArray("warnings")?.map { it.asString }.orEmpty()

    @Test
    fun `check_root_node_problems on a clean language module reports the module scope`() {
        val lang = freshLanguage()
        createModel(lang, "${lang.moduleName}.extra")

        val envelope = okEnvelope(runTool(toolset) { it.mps_mcp_check_root_node_problems(moduleRefOf(lang)) })

        assertEquals("no problems found", envelope.get("data").asString)
        val details = envelope.getAsJsonObject("details")
        assertEquals("module", details.get("scope").asString)
        assertEquals(listOf(lang.moduleName), details.getAsJsonArray("modulesChecked").map { it.asString })
        // The producer's five aspect models (structure, editor, constraints, behavior, typesystem)
        // plus the extra one; the @descriptor model is not counted.
        assertEquals(6, details.get("modelsChecked").asInt)
        assertEquals(0, details.get("rootsChecked").asInt)
    }

    @Test
    fun `check_root_node_problems accepts a bare module name`() {
        val lang = freshLanguage()

        val envelope = okEnvelope(runTool(toolset) { it.mps_mcp_check_root_node_problems(lang.moduleName!!) })

        assertEquals("no problems found", envelope.get("data").asString)
        assertEquals("module", envelope.getAsJsonObject("details").get("scope").asString)
    }

    @Test
    fun `check_root_node_problems on a module lists only the model with the broken root`() {
        val conceptRef = createConceptRoot("ModuleScopeProblem")
        clearConceptId(conceptRef)
        createModel(language, "${language.moduleName}.clean")

        val response = runTool(toolset) { it.mps_mcp_check_root_node_problems(moduleRefOf(language)) }

        assertEquals("module", okEnvelope(response).getAsJsonObject("details").get("scope").asString)
        val report = payloadObjectFromOkData(response)
        assertEquals(language.moduleName, report.get("name").asString)
        assertEquals(moduleRefOf(language), report.get("reference").asString)
        assertTrue("the module object must carry its own problems array: $report", report.get("problems").isJsonArray)
        val models = report.getAsJsonArray("models")
        assertEquals("only the structure model has problems: $report", listOf(structureModelRef), models.map { it.asJsonObject.get("reference").asString })
        val root = models[0].asJsonObject.getAsJsonArray("roots").map { it.asJsonObject }.single { it.get("root").asString == conceptRef }
        assertTrue("the broken root must report an error: $root", root.get("errors").asInt >= 1)
        assertTrue("onlyNodesWithProblems=true lists nodes: $root", root.get("nodes").isJsonArray)
    }

    @Test
    fun `check_root_node_problems perRoot on a module gives one row per model`() {
        val conceptRef = createConceptRoot("ModuleScopePerRoot")
        clearConceptId(conceptRef)
        val clean = createModel(language, "${language.moduleName}.clean")

        val response = runTool(toolset) { it.mps_mcp_check_root_node_problems(moduleRefOf(language), perRoot = true) }

        val rows = payloadArrayFromOkData(response).map { it.asJsonObject }
        assertEquals("one row per model, clean ones included: $rows", 6, rows.size)
        val baseKeys = setOf("model", "name", "rootsChecked", "errors", "warnings")
        for (row in rows) {
            val total = row.get("errors").asInt + row.get("warnings").asInt
            val expectedKeys = if (total == 0) baseKeys else baseKeys + "messages"
            assertEquals(expectedKeys, row.keySet() - "moreMessages")
        }
        val structureRow = rows.single { it.get("model").asString == structureModelRef }
        assertTrue(structureRow.get("errors").asInt >= 1)
        assertTrue(structureRow.getAsJsonArray("messages").size() >= 1)
        val cleanRow = rows.single { it.get("model").asString == modelRefOf(clean) }
        assertEquals(0, cleanRow.get("errors").asInt)
        assertEquals(0, cleanRow.get("warnings").asInt)
    }

    @Test
    fun `check_root_node_problems perRoot reports model-level problems on model and module scopes`() {
        val lang = freshLanguage()
        val model = createModel(lang, "${lang.moduleName}.ghostlang")
        val modelRef = modelRefOf(model)
        val ghostLangName = "test.ghost.used.language.${System.nanoTime()}"
        executeCommand {
            val uuid = UUID.randomUUID()
            val ghostLang = MetaAdapterFactory.getLanguage(uuid.mostSignificantBits, uuid.leastSignificantBits, ghostLangName)
            (model as SModelInternal).addLanguage(ghostLang)
        }

        val modelPerRoot = okEnvelope(runTool(toolset) {
            it.mps_mcp_check_root_node_problems(modelRef, perRoot = true)
        })
        val modelProblems = modelPerRoot.getAsJsonObject("details").getAsJsonArray("modelProblems").map { it.asJsonObject }
        val modelProblem = modelProblems.singleOrNull { it.get("message").asString.contains(ghostLangName) }
        assertNotNull("details.modelProblems must list the missing used language: $modelProblems", modelProblem)
        assertEquals("error", modelProblem!!.get("severity").asString)
        assertFalse("MissingImportedLanguageError is not a NodeReportItem, so node is omitted: $modelProblem", modelProblem.has("node"))
        assertTrue(
            warningsOf(modelPerRoot).toString(),
            warningsOf(modelPerRoot).any { it.contains("see details.modelProblems") },
        )

        val modulePerRoot = runTool(toolset) {
            it.mps_mcp_check_root_node_problems(moduleRefOf(lang), perRoot = true)
        }
        val modelRow = payloadArrayFromOkData(modulePerRoot).map { it.asJsonObject }.single { it.get("model").asString == modelRef }
        val rowMessages = modelRow.getAsJsonArray("messages").map { it.asJsonObject }
        val rowEntry = rowMessages.singleOrNull { it.get("message").asString.contains(ghostLangName) }
        assertNotNull("module perRoot row must include the model-level problem in messages: $modelRow", rowEntry)
        assertFalse("model-level problem must omit node: $rowEntry", rowEntry!!.has("node"))
        assertFalse("model-level problem must omit hasQuickFixes even when the item carries a fix: $rowEntry", rowEntry.has("hasQuickFixes"))
        assertEquals(
            "message counts must sum to errors + warnings on the model row: $modelRow",
            modelRow.get("errors").asInt + modelRow.get("warnings").asInt,
            rowMessages.sumOf { it.get("count").asInt },
        )
    }

    @Test
    fun `check_root_node_problems perRoot falls back to 1 message per row when form 1 exceeds maxInlineBytes`() {
        val brokenRef = createConceptRoot("PerRootFallback")
        clearConceptId(brokenRef)
        executeCommand {
            val root = resolveNode(brokenRef)
            val linkRole = root.concept.containmentLinks.first { it.name == "linkDeclaration" }
            val decl = jetbrains.mps.smodel.SNode(SNodeUtil.concept_LinkDeclaration)
            root.addChild(linkRole, decl)
        }

        val uncappedResponse = runTool(toolset) {
            it.mps_mcp_check_root_node_problems(structureModelRef, perRoot = true)
        }
        val uncappedEnvelope = okEnvelope(uncappedResponse)
        assertTrue("uncapped call must stay inline: $uncappedEnvelope", uncappedEnvelope.get("data").isJsonArray)
        assertEquals(5, uncappedEnvelope.getAsJsonObject("details").get("messagesPerRow").asInt)
        assertEquals(5, uncappedEnvelope.getAsJsonObject("details").get("nodesPerMessage").asInt)
        val uncappedRows = uncappedEnvelope.getAsJsonArray("data").map { it.asJsonObject }
        val multiMessageRow = uncappedRows.firstOrNull {
            it.has("messages") && it.getAsJsonArray("messages").size() >= 2
        }
        assertNotNull("precondition: at least one row must have >= 2 distinct messages: $uncappedRows", multiMessageRow)
        val form1Length = uncappedEnvelope.get("data").toString().length

        val fallbackResponse = runTool(toolset) {
            it.mps_mcp_check_root_node_problems(structureModelRef, perRoot = true, maxInlineBytes = form1Length - 1)
        }
        val fallbackEnvelope = okEnvelope(fallbackResponse)
        assertTrue("form 2 must fit inline at form1Length - 1: $fallbackEnvelope", fallbackEnvelope.get("data").isJsonArray)
        // One link: no text is on two nodes, so the one-node form is skipped (D119).
        assertEquals(1, fallbackEnvelope.getAsJsonObject("details").get("messagesPerRow").asInt)
        assertEquals(1, fallbackEnvelope.getAsJsonObject("details").get("nodesPerMessage").asInt)
        val fallbackBroken = fallbackEnvelope.getAsJsonArray("data").map { it.asJsonObject }
            .single { it.get("root").asString == multiMessageRow!!.get("root").asString }
        assertEquals(1, fallbackBroken.getAsJsonArray("messages").size())
        assertTrue(fallbackBroken.get("moreMessages").asInt >= 1)
    }

    @Test
    fun `check_root_node_problems perRoot lists every node of a repeated text and cuts nodes before messages`() {
        // D119: two empty links under one root report the same text, so one message covers two nodes.
        val rootRef = createConceptRoot("PerRootNodes")
        clearConceptId(rootRef)
        val linkRefs = mutableListOf<String>()
        executeCommand {
            val root = resolveNode(rootRef)
            val linkRole = root.concept.containmentLinks.first { it.name == "linkDeclaration" }
            repeat(2) {
                val decl = jetbrains.mps.smodel.SNode(SNodeUtil.concept_LinkDeclaration)
                root.addChild(linkRole, decl)
                linkRefs.add(PersistenceFacade.getInstance().asString(decl.reference))
            }
        }

        val uncapped = okEnvelope(runTool(toolset) { it.mps_mcp_check_root_node_problems(structureModelRef, perRoot = true) })
        assertEquals(5, uncapped.getAsJsonObject("details").get("nodesPerMessage").asInt)
        val rootRow = uncapped.getAsJsonArray("data").map { it.asJsonObject }
            .single { it.get("root").asString.endsWith(rootRef.substringAfterLast('/')) }
        val messages = rootRow.getAsJsonArray("messages").map { it.asJsonObject }
        val repeated = messages.firstOrNull { it.has("nodes") }
        assertNotNull("precondition: a text reported on both links: $rootRow", repeated)
        assertTrue("precondition: the row must have >= 2 distinct messages: $rootRow", messages.size >= 2)
        assertEquals(linkRefs, repeated!!.getAsJsonArray("nodes").map { it.asJsonObject.get("reference").asString })
        assertEquals(linkRefs[0], repeated.get("node").asString)
        assertTrue(repeated.get("count").asInt >= 2)
        assertFalse(repeated.has("moreNodes"))
        assertEquals("LinkDeclaration", repeated.get("nodeConcept").asString)
        repeated.getAsJsonArray("nodes").forEach { assertEquals("LinkDeclaration", it.asJsonObject.get("concept").asString) }
        val form1Length = uncapped.get("data").toString().length

        val oneNode = okEnvelope(runTool(toolset) {
            it.mps_mcp_check_root_node_problems(structureModelRef, perRoot = true, maxInlineBytes = form1Length - 1)
        })
        assertTrue("the one-node form must fit inline at form1Length - 1: $oneNode", oneNode.get("data").isJsonArray)
        assertEquals(5, oneNode.getAsJsonObject("details").get("messagesPerRow").asInt)
        assertEquals(1, oneNode.getAsJsonObject("details").get("nodesPerMessage").asInt)
        val oneNodeRow = oneNode.getAsJsonArray("data").map { it.asJsonObject }
            .single { it.get("root").asString == rootRow.get("root").asString }
        assertEquals("nodes are cut before messages", messages.size, oneNodeRow.getAsJsonArray("messages").size())
        val oneNodeRepeated = oneNodeRow.getAsJsonArray("messages").map { it.asJsonObject }
            .single { it.get("message").asString == repeated.get("message").asString }
        assertFalse(oneNodeRepeated.has("nodes"))
        assertEquals(linkRefs[0], oneNodeRepeated.get("node").asString)
        assertEquals(1, oneNodeRepeated.get("moreNodes").asInt)
        assertEquals("LinkDeclaration", oneNodeRepeated.get("nodeConcept").asString)

        val form2 = okEnvelope(runTool(toolset) {
            it.mps_mcp_check_root_node_problems(structureModelRef, perRoot = true, maxInlineBytes = oneNode.get("data").toString().length - 1)
        })
        assertTrue("form 2 must fit inline: $form2", form2.get("data").isJsonArray)
        assertEquals(1, form2.getAsJsonObject("details").get("messagesPerRow").asInt)
        assertEquals(1, form2.getAsJsonObject("details").get("nodesPerMessage").asInt)
        val form2Row = form2.getAsJsonArray("data").map { it.asJsonObject }
            .single { it.get("root").asString == rootRow.get("root").asString }
        assertEquals(1, form2Row.getAsJsonArray("messages").size())
        assertTrue(form2Row.get("moreMessages").asInt >= 1)
    }

    @Test
    fun `check_root_node_problems on a module skips the descriptor model`() {
        val lang = freshLanguage()
        val descriptor = readOnRepo { lang.models.filter { SModelStereotype.isDescriptorModel(it) }.map { modelRefOf(it) } }
        assertEquals("the fixture must own a @descriptor model, or this test is vacuous", 1, descriptor.size)

        val response = runTool(toolset) { it.mps_mcp_check_root_node_problems(moduleRefOf(lang), perRoot = true) }

        val checked = payloadArrayFromOkData(response).map { it.asJsonObject.get("model").asString }
        assertFalse("the @descriptor model must not be checked: $checked", checked.contains(descriptor.single()))
        assertEquals("the five aspect models: $checked", 5, checked.size)
    }

    @Test
    fun `check_root_node_problems on a language includes its generator`() {
        val lang = freshLanguage(withGenerator = true)
        val generator = readOnRepo { lang.ownedGenerators.single() }
        val templateModels = readOnRepo { generator.models.filter { !SModelStereotype.isDescriptorModel(it) }.map { modelRefOf(it) } }
        assertTrue("the producer must create a template model", templateModels.isNotEmpty())

        val response = runTool(toolset) { it.mps_mcp_check_root_node_problems(moduleRefOf(lang), perRoot = true) }

        val details = okEnvelope(response).getAsJsonObject("details")
        assertEquals(listOf(lang.moduleName, generator.moduleName), details.getAsJsonArray("modulesChecked").map { it.asString })
        val checked = payloadArrayFromOkData(response).map { it.asJsonObject.get("model").asString }
        assertTrue("the generator's models $templateModels must be checked: $checked", checked.containsAll(templateModels))
    }

    @Test
    fun `check_root_node_problems lists module-level warnings without flipping the verdict`() {
        // Decision B2: LanguageValidator warns about routine states of healthy languages, so a
        // module-level warning alone must still answer "no problems found".
        val lang = freshLanguage()
        executeCommand {
            val ghost = PersistenceFacade.getInstance().createModuleReference("00000000-0000-0000-0000-00000000d064(test.ghost.runtime)")
            lang.moduleDescriptor.runtimeModules.add(ghost)
        }

        val envelope = okEnvelope(runTool(toolset) { it.mps_mcp_check_root_node_problems(moduleRefOf(lang)) })

        assertTrue("module warnings must not flip the verdict: $envelope", envelope.get("data").isJsonPrimitive)
        assertEquals("no problems found", envelope.get("data").asString)
        val rows = envelope.getAsJsonObject("details").getAsJsonArray("moduleProblems").map { it.asJsonObject }
        val row = rows.single { it.get("message").asString.contains("test.ghost.runtime") }
        assertEquals(lang.moduleName, row.get("module").asString)
        assertEquals("warning", row.get("severity").asString)
    }

    @Test
    fun `check_root_node_problems on a solution checks its models`() {
        val solution = createSolution()
        val model = createModel(solution, "test.model.modscope${System.nanoTime()}")

        val response = runTool(toolset) { it.mps_mcp_check_root_node_problems(moduleRefOf(solution), perRoot = true) }

        val details = okEnvelope(response).getAsJsonObject("details")
        assertEquals("module", details.get("scope").asString)
        assertEquals(1, details.get("modelsChecked").asInt)
        assertEquals(listOf(modelRefOf(model)), payloadArrayFromOkData(response).map { it.asJsonObject.get("model").asString })
    }

    @Test
    fun `check_root_node_problems ignores autoApplyQuickFixes on a module`() {
        val conceptRef = createConceptRoot("ModuleScopeAutoApply")
        clearConceptId(conceptRef)

        val envelope = okEnvelope(runTool(toolset) {
            it.mps_mcp_check_root_node_problems(moduleRefOf(language), autoApplyQuickFixes = true)
        })

        assertTrue(warningsOf(envelope).toString(), warningsOf(envelope).any { it.contains("ignored for a module reference") })
        assertNull("nothing may be applied at module scope", envelope.getAsJsonObject("details").get("appliedQuickFixes"))
        val conceptId = readOnRepo { resolveNode(conceptRef).let { n -> n.getProperty(n.concept.properties.first { it.name == "conceptId" }) } }
        assertNull("the broken concept must be left as it was", conceptId)
    }

    @Test
    fun `check_root_node_problems stops a module sweep at the budget`() {
        val lang = freshLanguage()
        createModel(lang, "${lang.moduleName}.a")
        createModel(lang, "${lang.moduleName}.b")
        val budgeted = MPSNodeMcpToolset().apply { moduleCheckBudgetMs = 0 }

        val envelope = okEnvelope(runTool(budgeted) { it.mps_mcp_check_root_node_problems(moduleRefOf(lang)) })

        assertEquals("no problems found in 1 of 7 models", envelope.get("data").asString)
        val details = envelope.getAsJsonObject("details")
        assertTrue(details.get("truncated").asBoolean)
        assertEquals(1, details.get("modelsChecked").asInt)
        assertEquals(6, details.getAsJsonArray("modelsNotChecked").size())
        assertTrue(warningsOf(envelope).toString(), warningsOf(envelope).any { it.startsWith("Stopped after 1 of 7 models") })

        val perRoot = runTool(budgeted) { it.mps_mcp_check_root_node_problems(moduleRefOf(lang), perRoot = true) }
        assertEquals("a truncated perRoot run has rows for the checked models only", 1, payloadArrayFromOkData(perRoot).size())
        assertEquals(6, okEnvelope(perRoot).getAsJsonObject("details").getAsJsonArray("modelsNotChecked").size())
    }

    @Test
    fun `check_root_node_problems warns when a bare name also names a module`() {
        val name = "test.shadow${System.nanoTime()}"
        val solution = createSolution(name)
        createModel(solution, name)

        val envelope = okEnvelope(runTool(toolset) { it.mps_mcp_check_root_node_problems(name) })

        assertEquals("the model wins by the resolution order", "model", envelope.getAsJsonObject("details").get("scope").asString)
        assertTrue(warningsOf(envelope).toString(), warningsOf(envelope).any { it.contains("also names module") && it.contains(moduleRefOf(solution)) })
    }

    @Test
    fun `check_root_node_problems on a devkit validates only the module`() {
        val name = "test.dk.modscope${System.nanoTime()}"
        val created = runTool(MPSModuleMcpToolset()) {
            it.mps_mcp_create_module("devkit", name, freshPathInProject(name), null, null, false, false, false)
        }
        okEnvelope(created)

        val envelope = okEnvelope(runTool(toolset) { it.mps_mcp_check_root_node_problems(name) })

        assertEquals(0, envelope.getAsJsonObject("details").get("modelsChecked").asInt)
        assertTrue(warningsOf(envelope).toString(), warningsOf(envelope).any { it.contains("A DevKit owns no models") })
    }

    @Test
    fun `check_root_node_problems reports a generator's module error under the generator`() {
        val lang = freshLanguage(withGenerator = true)
        val generator = readOnRepo { lang.ownedGenerators.single() }
        executeCommand {
            val ghost = PersistenceFacade.getInstance().createModuleReference("00000000-0000-0000-0000-00000000d063(test.ghost.dependency)")
            generator.moduleDescriptor!!.dependencies.add(Dependency(ghost, false))
        }

        val response = runTool(toolset) { it.mps_mcp_check_root_node_problems(moduleRefOf(lang)) }

        val rows = payloadObjectFromOkData(response).getAsJsonArray("problems").map { it.asJsonObject }
        val row = rows.firstOrNull { it.get("message").asString.contains("test.ghost.dependency") }
        assertNotNull("the unresolved dependency must be reported: $rows", row)
        assertEquals(generator.moduleName, row!!.get("module").asString)
        assertEquals("error", row.get("severity").asString)

        val perRoot = okEnvelope(runTool(toolset) { it.mps_mcp_check_root_node_problems(moduleRefOf(lang), perRoot = true) })
        val listed = perRoot.getAsJsonObject("details").getAsJsonArray("moduleProblems").map { it.asJsonObject.get("module").asString }
        assertTrue("perRoot lists module problems in details: $perRoot", listed.contains(generator.moduleName))
        assertTrue(warningsOf(perRoot).toString(), warningsOf(perRoot).any { it.startsWith("The module itself has") })
    }

    @Test
    fun `check_root_node_problems returns NOT_FOUND envelope for unresolvable input`() {
        val response = runTool(toolset) {
            it.mps_mcp_check_root_node_problems(
                "r:00000000-0000-0000-0000-000000000000(ghost)/0",
                onlyNodesWithProblems = true,
            )
        }
        val error = expectErr(response)
        assertTrue("must say neither a node, a model, nor a module: $error", error.contains("neither a node, a model, nor a module"))
        assertTrue("must name nodeReference: $error", error.contains("nodeReference"))
        assertTrue("must name a qualified model name: $error", error.contains("qualified model name"))
        assertTrue("must name the module forms: $error", error.contains("module reference (<uuid>(module)) or module name"))
        // D63: the caller sent only nodeReference, so no near-miss key may be named.
        assertFalse("must not name a parameter the caller did not send: $error", error.contains("no 'modelReference' parameter"))
        assertFalse(error, error.contains("retry with nodeReference set to"))
    }

    @Test
    fun `print_node rejects a model reference with a retry line`() {
        // D33: a model reference the checker accepts used to come back from print_node as a
        // generic NOT_FOUND, so agents retried the same string instead of switching tools.
        val response = runTool(toolset) { it.mps_mcp_print_node(structureModelRef, deep = false) }
        val envelope = JsonParser.parseString(response).asJsonObject
        assertEquals("INVALID_REQUEST", envelope.get("code").asString)
        val error = expectErr(response)
        assertTrue("must say it is a model: $error", error.contains("is a model"))
        assertTrue("must name get_compact_project_structure: $error", error.contains("mps_mcp_get_compact_project_structure"))
        assertTrue("must name get_project_structure for JSON: $error", error.contains("mps_mcp_get_project_structure"))
        assertTrue("must name includeNodes: $error", error.contains("includeNodes"))
        assertTrue("must offer a retry line: $error", error.contains("Retry with mps_mcp_get_compact_project_structure"))
        assertTrue("must name startingPoint: $error", error.contains("startingPoint"))
    }

    @Test
    fun `print_node rejects a qualified model name with a retry line`() {
        val modelName = readOnRepo { structureModel.name.value }
        val response = runTool(toolset) { it.mps_mcp_print_node(modelName, deep = false) }
        val error = expectErr(response)
        assertEquals("INVALID_REQUEST", JsonParser.parseString(response).asJsonObject.get("code").asString)
        assertTrue("must say it is a model: $error", error.contains("is a model"))
        assertTrue("must name get_compact_project_structure: $error", error.contains("mps_mcp_get_compact_project_structure"))
        assertTrue("must name get_project_structure for JSON: $error", error.contains("mps_mcp_get_project_structure"))
    }

    // ── helpers ──────────────────────────────────────────────────────────────────────────

    /**
     * Deletes the value of one enum property of [ref] whose enumeration declares a default member,
     * and returns its name together with that default literal's name. Deleting is what puts the
     * property into the "MPS stores nothing" state the printout has to reconstruct.
     */
    private fun unsetDefaultedEnumProperty(ref: String): Pair<String, String> {
        val candidate = readOnRepo {
            resolveNode(ref).concept.properties
                .mapNotNull { prop ->
                    val enumeration = prop.type as? org.jetbrains.mps.openapi.language.SEnumeration
                        ?: return@mapNotNull null
                    val default = enumeration.default ?: return@mapNotNull null
                    prop.name to (default.name ?: default.presentation)
                }
                .firstOrNull()
        }
        assertNotNull(
            "test precondition: the concept must declare an enum property whose enumeration has a default member",
            candidate,
        )
        val (propertyName, defaultLiteral) = candidate!!
        val response = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY,
                properties = listOf(listOf(ref, propertyName, null)),
            )
        }
        assertTrue(
            "deleting '$propertyName' must succeed: $response",
            JsonParser.parseString(response).asJsonObject.get("ok").asBoolean,
        )
        return propertyName to defaultLiteral
    }

    /** Blanks the `conceptId` of the concept at [conceptRef] to provoke the missing-id checker error. */
    private fun clearConceptId(conceptRef: String) {
        executeCommand {
            val node = resolveNode(conceptRef)
            val prop = node.concept.properties.first { it.name == "conceptId" }
            node.setProperty(prop, null)
        }
    }

    /** Raw `ADD CHILD` response for a `PropertyDeclaration` child, with an optional `responseDetail`. */
    private fun addPropertyChildResponse(parentRef: String, propertyName: String, responseDetail: String?): String {
        val childJson = """
            {
              "concept": "$propertyDeclarationFqn",
              "properties": [ { "name": "name", "value": "$propertyName" } ]
            }
        """.trimIndent()
        return runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = parentRef,
                childRole = "propertyDeclaration",
                childJson = childJson,
                responseDetail = responseDetail,
            )
        }
    }

    /** Adds a `PropertyDeclaration` child with the given name and primitive type to the parent root. */
    private fun addPropertyChild(parentRef: String, propertyName: String, type: String) {
        val childJson = """
            {
              "concept": "$propertyDeclarationFqn",
              "properties": [ { "name": "name", "value": "$propertyName" } ]
            }
        """.trimIndent()
        val resp = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = parentRef, childRole = "propertyDeclaration", childJson = childJson)
        }
        val obj = JsonParser.parseString(resp).asJsonObject
        assertTrue("expected ok envelope when seeding property: $resp", obj.get("ok").asBoolean)
    }

    private class TypeHost(val fieldRef: String, val plusRef: String)

    /** `class TypeHost { int total = 1 + 2; }`, parsed into a fresh solution's model. */
    private fun createTypeHost(): TypeHost {
        val solution = createSolution()
        val model = createModel(solution, "${solution.moduleName}.code")
        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"class TypeHost { int total = 1 + 2; }","featureKind":"CLASS",
                    "insert":{"mode":"root","modelRef":"${modelRefOf(model)}"}}"""
            )
        }
        assertTrue("expected ok envelope from parse_java_and_insert: $response",
            JsonParser.parseString(response).asJsonObject.get("ok").asBoolean)
        return readOnRepo {
            val field = model.rootNodes.single { it.name == "TypeHost" }.children.single { it.name == "total" }
            val plus = field.children.single { it.containmentLink?.name == "initializer" }
            assertEquals("PlusExpression", plus.concept.name)
            TypeHost(
                PersistenceFacade.getInstance().asString(field.reference),
                PersistenceFacade.getInstance().asString(plus.reference),
            )
        }
    }

    private fun getTypeData(nodeRef: String): JsonObject {
        val response = runTool(toolset) {
            it.mps_mcp_query_nodes(MPSQueryOperation.GET_TYPE, """{ "nodeReference": "$nodeRef" }""")
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
        assertTrue("expected a type, got: $response", obj.get("data").isJsonObject)
        assertEquals("the root check answers: $response", "root", obj.getAsJsonObject("details").get("scope").asString)
        assertFalse("no fallback warning: $response", obj.has("warnings"))
        return obj.getAsJsonObject("data")
    }

    /** GET_TYPE strips every node record's `reference`, so none may appear anywhere in its answer. */
    private fun assertNoReferenceKey(element: JsonElement) {
        when {
            element.isJsonObject -> element.asJsonObject.entrySet().forEach { (key, value) ->
                assertNotEquals("unexpected node reference in $element", "reference", key)
                assertNoReferenceKey(value)
            }
            element.isJsonArray -> element.asJsonArray.forEach(::assertNoReferenceKey)
        }
    }

    private fun resolveNode(ref: String): SNode =
        PersistenceFacade.getInstance().createNodeReference(ref).resolve(structureModel.repository)
            ?: error("node '$ref' did not resolve")

    @Test
    fun `a stored value of an undeclared property is reported by the check and removed by SET PROPERTY null (D275)`() {
        val target = createModel(createSolution(), "test.undeclaredprop${System.nanoTime()}")
        val rootRef = expectOk(runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_insert_root_node_from_json(
                modelRefOf(target),
                jetbrains.mps.agents.mcp.tools.common.JsonOrText("""{ "concept": "jetbrains.mps.baseLanguage.structure.ClassConcept", "name": "Holder" }"""),
            )
        }).get("reference").asString
        // A property no concept declares, as a deleted property leaves its values behind.
        val ghost = MetaAdapterFactory.getProperty(0x5c3a1b2d4e6f7081L, -0x7e6d5c4b3a291807L, 0x1234567L, 0x7654321L, "ghost")
        executeCommand { resolveNodeRef(rootRef).setProperty(ghost, "500") }

        val checked = JsonParser.parseString(runTool(toolset) { it.mps_mcp_check_root_node_problems(rootRef, onlyNodesWithProblems = false) }).asJsonObject
        assertTrue("check ok: $checked", checked.get("ok").asBoolean)
        val ghostEntry = checked.toString()
        assertTrue("the undeclared stored property is listed with declared:false: $ghostEntry", ghostEntry.contains("\"name\":\"ghost\",\"declared\":false,\"value\":\"500\""))
        assertTrue("its checker message reaches the caller: $ghostEntry", ghostEntry.contains("does not belong to the concept"))
        val flat = runTool(toolset) { it.mps_mcp_check_root_node_problems(rootRef) }
        assertTrue("the default flat report lists it too: $flat", flat.contains("\"name\":\"ghost\",\"declared\":false") && flat.contains("does not belong to the concept"))

        val refused = parseRowObject(JsonParser.parseString(runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY, properties = listOf(listOf(rootRef, "ghost", "1")))
        }).asJsonObject.getAsJsonArray("data").get(0))
        assertFalse("a new value for an undeclared property is refused: $refused", refused.get("ok").asBoolean)
        assertTrue("the refusal names the stored value: $refused", refused.toString().contains("stores '500'"))

        val removed = parseRowObject(JsonParser.parseString(runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY, properties = listOf(listOf(rootRef, "ghost", null)))
        }).asJsonObject.getAsJsonArray("data").get(0))
        assertTrue("null removes the stored value: $removed", removed.get("ok").asBoolean)
        assertTrue("with a warning: $removed", removed.toString().contains("removed its stored value '500'"))
        readOnRepo { assertTrue("the value is gone", resolveNodeRef(rootRef).properties.none { it.name == "ghost" }) }

        val unknown = parseRowObject(JsonParser.parseString(runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY, properties = listOf(listOf(rootRef, "ghost", null)))
        }).asJsonObject.getAsJsonArray("data").get(0))
        assertFalse("a name with no stored value stays NOT_FOUND: $unknown", unknown.get("ok").asBoolean)
    }

    @Test
    fun `a tree report visits children and lists references stored in roles the concept does not declare (D294)`() {
        val target = createModel(createSolution(), "test.undeclaredrole${System.nanoTime()}")
        fun insertClass(name: String) = expectOk(runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_insert_root_node_from_json(
                modelRefOf(target),
                jetbrains.mps.agents.mcp.tools.common.JsonOrText("""{ "concept": "jetbrains.mps.baseLanguage.structure.ClassConcept", "name": "$name" }"""),
            )
        }).get("reference").asString
        val rootRef = insertClass("Keeper")
        val orphanRef = insertClass("Orphan")
        // A child role and a reference link no concept declares, as a deleted role leaves its content behind;
        // the child carries its own problem (a stored value of an undeclared property).
        val ghostRole = MetaAdapterFactory.getContainmentLink(0x5c3a1b2d4e6f7081L, -0x7e6d5c4b3a291807L, 0x1234567L, 0x7654322L, "ghostRole")
        val ghostRef = MetaAdapterFactory.getReferenceLink(0x5c3a1b2d4e6f7081L, -0x7e6d5c4b3a291807L, 0x1234567L, 0x7654323L, "ghostRef")
        val ghostProp = MetaAdapterFactory.getProperty(0x5c3a1b2d4e6f7081L, -0x7e6d5c4b3a291807L, 0x1234567L, 0x7654324L, "ghostInChild")
        executeCommand {
            val keeper = resolveNodeRef(rootRef)
            val orphan = resolveNodeRef(orphanRef)
            orphan.model!!.removeRootNode(orphan)
            keeper.addChild(ghostRole, orphan)
            orphan.setProperty(ghostProp, "7")
            keeper.setReferenceTarget(ghostRef, keeper)
        }

        val tree = runTool(toolset) { it.mps_mcp_check_root_node_problems(rootRef, onlyNodesWithProblems = false) }
        assertTrue("check ok: $tree", JsonParser.parseString(tree).asJsonObject.get("ok").asBoolean)
        assertTrue("the undeclared child role is listed with declared:false: $tree", tree.contains("\"role\":\"ghostRole\",\"declared\":false"))
        assertTrue("its child is visited, with the child's own problem: $tree", tree.contains("\"name\":\"ghostInChild\",\"declared\":false,\"value\":\"7\""))
        assertTrue("the undeclared reference is listed with declared:false: $tree", tree.contains("\"role\":\"ghostRef\",\"declared\":false,\"target\":\"Keeper\""))
        val root = parseDataObject(JsonParser.parseString(tree).asJsonObject.get("data"))
        assertFalse("the leftovers' messages are not at node level: $root", root.getAsJsonArray("problems").toString().contains("does not belong"))
        val roleEntry = root.getAsJsonArray("children").map { it.asJsonObject }.single { it.get("role").asString == "ghostRole" }
        assertTrue("the role entry carries its message: $roleEntry", roleEntry.getAsJsonArray("problems").toString().contains("does not belong"))
        val refEntry = root.getAsJsonArray("references").map { it.asJsonObject }.single { it.get("role").asString == "ghostRef" }
        assertTrue("the reference entry carries its message: $refEntry", refEntry.getAsJsonArray("problems").toString().contains("does not belong"))
        val child = roleEntry.getAsJsonArray("nodes").single().asJsonObject
        val childProp = child.getAsJsonArray("properties").map { it.asJsonObject }.single { it.get("name").asString == "ghostInChild" }
        assertTrue("the child's own problem is in its entry: $childProp", childProp.getAsJsonArray("problems").toString().contains("does not belong"))
        val flat = runTool(toolset) { it.mps_mcp_check_root_node_problems(rootRef) }
        assertTrue("the flat report reaches the child too: $flat", flat.contains("\"name\":\"ghostInChild\",\"declared\":false"))
    }

    /**
     * `set_node_properties` returns ok=true with `data` as a JSON array of per-row envelopes
     * (each entry is itself an envelope JsonObject). Normalises a row element to a JsonObject.
     */
    private fun parseRowObject(rowElement: JsonElement): JsonObject = when {
        rowElement.isJsonObject -> rowElement.asJsonObject
        rowElement.isJsonPrimitive -> JsonParser.parseString(rowElement.asString).asJsonObject
        else -> error("unexpected row shape: $rowElement")
    }

    // ── mps_mcp_update_node: invalid parameter combinations ──────────────────────────────

    @Test
    fun `update_node ADD PROPERTY is rejected as an invalid combination`() {
        val ref = createConceptRoot("BadCombo1")
        val response = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.PROPERTY, properties = listOf(listOf(ref, "name", "value")))
        }
        val err = expectErr(response)
        assertTrue("error must mention the invalid combination, got: $err", err.contains("ADD") && err.contains("PROPERTY"))
    }

    @Test
    fun `update_node ADD REFERENCE is rejected as an invalid combination`() {
        val ref = createConceptRoot("BadCombo2")
        val response = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.REFERENCE, references = listOf(listOf(ref, "extends", null)))
        }
        val err = expectErr(response)
        assertTrue("error must mention the invalid combination, got: $err", err.contains("ADD") && err.contains("REFERENCE"))
    }

    @Test
    fun `update_node SET CHILD without childNodeRef is rejected`() {
        val response = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.CHILD, childJson = "{}")
        }
        val err = expectErr(response)
        assertTrue("error must point at the missing childNodeRef, got: $err", err.contains("childNodeRef"))
    }

    @Test
    fun `update_node SET CHILD without childJson deletes the child`() {
        val parentRef = createConceptRoot("SetChildNullJson")
        addPropertyChild(parentRef, "p", "string")
        val childRef = readOnRepo {
            val p = resolveNode(parentRef).children.single { it.containmentLink?.name == "propertyDeclaration" }
            PersistenceFacade.getInstance().asString(p.reference)
        }
        val response = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.CHILD, childNodeRef = childRef)
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope when SET CHILD with null childJson deletes the child: $response", obj.get("ok").asBoolean)
        readOnRepo {
            val parent = resolveNode(parentRef)
            assertTrue(
                "child must be gone after SET CHILD with null childJson",
                parent.children.none { it.containmentLink?.name == "propertyDeclaration" },
            )
        }
    }

    @Test
    fun `update_node SET CHILD without childJson and dryRun does not delete the child`() {
        val parentRef = createConceptRoot("SetChildNullJsonDryRun")
        addPropertyChild(parentRef, "survivor", "string")
        val childRef = readOnRepo {
            val p = resolveNode(parentRef).children.single { it.containmentLink?.name == "propertyDeclaration" }
            PersistenceFacade.getInstance().asString(p.reference)
        }
        val response = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.CHILD, childNodeRef = childRef, dryRun = true)
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope for dryRun deletion: $response", obj.get("ok").asBoolean)
        readOnRepo {
            val parent = resolveNode(parentRef)
            val kids = parent.children.filter { it.containmentLink?.name == "propertyDeclaration" }
            assertEquals("dryRun must not delete the child", 1, kids.size)
            assertEquals("survivor", kids.single().name)
        }
    }

    @Test
    fun `update_node SET PROPERTY with null nodeReference in a triplet is rejected per-row`() {
        val response = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY, properties = listOf(listOf(null, "name", "value")))
        }
        val err = expectBatchRowError(response, 0)
        assertTrue("row error must mention 'nodeReference', got: $err", err.contains("nodeReference"))
    }

    @Test
    fun `update_node SET PROPERTY with null propertyName in a triplet is rejected per-row`() {
        val ref = createConceptRoot("SetPropMissingName")
        val response = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY, properties = listOf(listOf(ref, null, "value")))
        }
        val err = expectBatchRowError(response, 0)
        assertTrue("row error must mention 'propertyName', got: $err", err.contains("propertyName"))
    }

    @Test
    fun `update_node SET REFERENCE with null nodeReference in a triplet is rejected per-row`() {
        val response = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = listOf(listOf(null, "extends", null)))
        }
        val err = expectBatchRowError(response, 0)
        assertTrue("row error must mention 'nodeReference', got: $err", err.contains("nodeReference"))
    }

    @Test
    fun `update_node SET REFERENCE with null referenceRole in a triplet is rejected per-row`() {
        val ref = createConceptRoot("SetRefMissingRole")
        val response = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = listOf(listOf(ref, null, null)))
        }
        val err = expectBatchRowError(response, 0)
        assertTrue("row error must mention 'referenceRole', got: $err", err.contains("referenceRole"))
    }

    // ── new coverage for the unified SET semantics ───────────────────────────────────────

    @Test
    fun `update_node SET PROPERTY mixed set-and-delete in one batch applies both`() {
        val ref = createConceptRoot("MixedPropBatch")
        // Seed both properties
        runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY,
                properties = listOf(
                    listOf(ref, "name", "OriginalName"),
                    listOf(ref, "virtualPackage", "test.pkg"),
                ),
            )
        }
        // Now: rename `name` AND delete `virtualPackage` in one batch
        val response = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY,
                properties = listOf(
                    listOf(ref, "name", "Renamed"),
                    listOf(ref, "virtualPackage", null),
                ),
            )
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
        readOnRepo {
            val node = resolveNode(ref)
            assertEquals("Renamed", node.name)
            assertNull("virtualPackage must be deleted", node.getPropertyByName("virtualPackage"))
        }
    }

    @Test
    fun `update_node SET REFERENCE mixed set-and-delete in one batch applies both`() {
        val baseRef = createConceptRoot("MixedRefBase")
        val derivedARef = createConceptRoot("MixedRefDerivedA")
        val derivedBRef = createConceptRoot("MixedRefDerivedB")

        // Seed derivedA.extends = base; derivedB.extends = base
        runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                references = listOf(
                    listOf(derivedARef, "extends", baseRef),
                    listOf(derivedBRef, "extends", baseRef),
                ),
            )
        }
        // Now: keep derivedA.extends = base; delete derivedB.extends in one batch
        val response = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                references = listOf(
                    listOf(derivedARef, "extends", baseRef),
                    listOf(derivedBRef, "extends", null),
                ),
            )
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
        readOnRepo {
            val aTarget = resolveNode(derivedARef).references.firstOrNull { it.link.name == "extends" }?.targetNode
            assertNotNull("derivedA.extends must still be set", aTarget)
            assertEquals(resolveNode(baseRef).reference, aTarget!!.reference)

            val bTarget = resolveNode(derivedBRef).references.firstOrNull { it.link.name == "extends" }?.targetNode
            // Like the round-trip test: if MPS reports an implicit target, just ensure it is not RefBase any more
            if (bTarget != null) {
                assertNotEquals(resolveNode(baseRef).reference, bTarget.reference)
            }
        }
    }

    @Test
    fun `update_node SET PROPERTY batch continues past a per-row failure and applies the good rows`() {
        val refA = createConceptRoot("BatchContinueA")
        val refB = createConceptRoot("BatchContinueB")
        val response = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY,
                properties = listOf(
                    listOf(refA, "name", "RenamedA"),
                    listOf(null, "name", "shouldFail"),
                    listOf(refB, "name", "RenamedB"),
                ),
            )
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("outer envelope must report ok=false because the middle row failed: $response", obj.get("ok").asBoolean)
        val arr = obj.getAsJsonArray("data")
        assertEquals(3, arr.size())
        assertTrue("row 0 must succeed", parseRowObject(arr.get(0)).get("ok").asBoolean)
        assertFalse("row 1 must fail", parseRowObject(arr.get(1)).get("ok").asBoolean)
        assertTrue("row 2 must succeed", parseRowObject(arr.get(2)).get("ok").asBoolean)
        readOnRepo {
            assertEquals("RenamedA", resolveNode(refA).name)
            assertEquals("RenamedB", resolveNode(refB).name)
        }
    }

    @Test
    fun `update_node SET REFERENCE batch continues past a per-row failure and applies the good rows`() {
        val baseRef = createConceptRoot("BatchRefBase")
        val derivedARef = createConceptRoot("BatchRefDerivedA")
        val derivedBRef = createConceptRoot("BatchRefDerivedB")
        val response = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                references = listOf(
                    listOf(derivedARef, "extends", baseRef),
                    listOf(null, "extends", baseRef),
                    listOf(derivedBRef, "extends", baseRef),
                ),
            )
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("outer envelope must report ok=false because the middle row failed: $response", obj.get("ok").asBoolean)
        val arr = obj.getAsJsonArray("data")
        assertEquals(3, arr.size())
        assertTrue("row 0 must succeed", parseRowObject(arr.get(0)).get("ok").asBoolean)
        assertFalse("row 1 must fail", parseRowObject(arr.get(1)).get("ok").asBoolean)
        assertTrue("row 2 must succeed", parseRowObject(arr.get(2)).get("ok").asBoolean)
        readOnRepo {
            val baseNodeRef = resolveNode(baseRef).reference
            assertEquals(baseNodeRef, resolveNode(derivedARef).references.first { it.link.name == "extends" }.targetNode!!.reference)
            assertEquals(baseNodeRef, resolveNode(derivedBRef).references.first { it.link.name == "extends" }.targetNode!!.reference)
        }
    }

    @Test
    fun `update_node SET PROPERTY with empty-string nodeReference in a triplet is rejected per-row`() {
        val response = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY, properties = listOf(listOf("", "name", "value")))
        }
        val err = expectBatchRowError(response, 0)
        assertTrue("row error must mention 'nodeReference', got: $err", err.contains("nodeReference"))
    }

    @Test
    fun `update_node SET PROPERTY with empty-string propertyName in a triplet is rejected per-row`() {
        val ref = createConceptRoot("EmptyPropName")
        val response = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY, properties = listOf(listOf(ref, "", "value")))
        }
        val err = expectBatchRowError(response, 0)
        assertTrue("row error must mention 'propertyName', got: $err", err.contains("propertyName"))
    }

    @Test
    fun `update_node SET REFERENCE with empty-string nodeReference in a triplet is rejected per-row`() {
        val response = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = listOf(listOf("", "extends", null)))
        }
        val err = expectBatchRowError(response, 0)
        assertTrue("row error must mention 'nodeReference', got: $err", err.contains("nodeReference"))
    }

    @Test
    fun `update_node SET REFERENCE with empty-string referenceRole in a triplet is rejected per-row`() {
        val ref = createConceptRoot("EmptyRefRole")
        val response = runTool(toolset) {
            it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = listOf(listOf(ref, "", null)))
        }
        val err = expectBatchRowError(response, 0)
        assertTrue("row error must mention 'referenceRole', got: $err", err.contains("referenceRole"))
    }

    // ── blob-key aliases (`…Ref` / `…Reference`) ──────────────────────────────────

    @Test
    fun `node blob keys accept both the Reference and the Ref spelling`() {
        val parentRef = createConceptRoot("AliasNodeParent")
        addPropertyChild(parentRef, "kid", "string")
        val childRef = readOnRepo {
            val p = resolveNode(parentRef).children.single { it.containmentLink?.name == "propertyDeclaration" }
            PersistenceFacade.getInstance().asString(p.reference)
        }

        // query_nodes: nodeReference / nodeRef
        val parentData = expectOk(runTool(toolset) {
            it.mps_mcp_query_nodes(MPSQueryOperation.GET_PARENT, """{ "nodeRef": "$childRef" }""")
        })
        assertEquals(parentRef, parentData.get("reference").asString)

        // alter_nodes MOVE_CHILD: childNodeRef / childNodeReference
        addPropertyChild(parentRef, "kid2", "string")
        val moveResponse = runTool(toolset) {
            it.mps_mcp_alter_nodes(
                MPSAlterOperation.MOVE_CHILD,
                """{"nodeRef":"$parentRef","childRole":"propertyDeclaration","childNodeReference":"$childRef","position":-1}"""
            )
        }
        assertTrue("MOVE_CHILD must accept the alias spellings: $moveResponse",
            JsonParser.parseString(moveResponse).asJsonObject.get("ok").asBoolean)
        readOnRepo {
            val kids = resolveNode(parentRef).children.filter { it.containmentLink?.name == "propertyDeclaration" }
            assertEquals(listOf("kid2", "kid"), kids.map { it.name })
        }

        // alter_nodes MOVE_NODE_TO_PARENT: newParentRef / newParentReference and modelReference / modelRef
        val otherParentRef = createConceptRoot("AliasNodeOtherParent")
        val reparent = runTool(toolset) {
            it.mps_mcp_alter_nodes(
                MPSAlterOperation.MOVE_NODE_TO_PARENT,
                """{"nodeReference":"$childRef","newParentReference":"$otherParentRef","role":"propertyDeclaration","modelRef":null}"""
            )
        }
        assertTrue("MOVE_NODE_TO_PARENT must accept the alias spellings: $reparent",
            JsonParser.parseString(reparent).asJsonObject.get("ok").asBoolean)
        readOnRepo {
            val kids = resolveNode(otherParentRef).children.filter { it.containmentLink?.name == "propertyDeclaration" }
            assertEquals(listOf("kid"), kids.map { it.name })
        }
    }

    @Test
    fun `node blob keys reject two spellings of the same parameter`() {
        val ref = createConceptRoot("AliasNodeConflict")
        val response = runTool(toolset) {
            it.mps_mcp_query_nodes(MPSQueryOperation.GET_ROOT, """{"nodeReference":"$ref","nodeRef":"$ref"}""")
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        val error = obj.get("error").asString
        assertTrue(error, error.contains("'nodeReference'") && error.contains("'nodeRef'"))
        assertTrue("must name the winner: $error", error.contains("Keep 'nodeReference'"))
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
    }

    @Test
    fun `alter_nodes MOVE_NODE_TO_PARENT rejects an explicit null parent under the alias spelling`() {
        // Absence of newParentRef means "promote to root", so an explicit null must stay a
        // rejection under either spelling rather than silently promoting the node.
        val parentRef = createConceptRoot("AliasNullParent")
        addPropertyChild(parentRef, "kid", "string")
        val childRef = readOnRepo {
            val p = resolveNode(parentRef).children.single { it.containmentLink?.name == "propertyDeclaration" }
            PersistenceFacade.getInstance().asString(p.reference)
        }
        val params = JsonObject().apply {
            addProperty("nodeReference", childRef)
            add("newParentReference", com.google.gson.JsonNull.INSTANCE)
        }.toString()
        val response = runTool(toolset) {
            it.mps_mcp_alter_nodes(MPSAlterOperation.MOVE_NODE_TO_PARENT, params)
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertTrue(obj.get("error").asString.contains("newParentRef"))
        readOnRepo {
            assertNotNull("the node must not have been promoted", resolveNode(childRef).parent)
        }
    }

    // ── update_node required-parameter rejections ─────────────────────────────────

    @Test
    fun `update_node missing-parameter rejections name the key and the retry`() {
        // Top-level parameters get no alias (that would grow the published schema on every turn),
        // so the whole remedy is the message: the correct key plus the literal edit to make.
        data class Case(val response: String, val key: String, val nearMiss: String?)

        val cases = listOf(
            Case(runTool(toolset) {
                it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, childRole = "r", childJson = "{}")
            }, "nodeReference", "'parentRef'/'nodeRef'"),
            Case(runTool(toolset) {
                it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = "r:x(y)/1", childJson = "{}")
            }, "childRole", "'role'"),
            Case(runTool(toolset) {
                it.mps_mcp_update_node(NodeUpdateOperation.ADD, NodeUpdateKind.CHILD, nodeReference = "r:x(y)/1", childRole = "r")
            }, "childJson", "'json'"),
            // nodeReference is a real update_node parameter, so it is named as ignored, not as a near-miss.
            Case(runTool(toolset) {
                it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.CHILD)
            }, "childNodeRef", "'childNodeReference'/'target'"),
            Case(runTool(toolset) {
                it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY)
            }, "properties", null),
            Case(runTool(toolset) {
                it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE)
            }, "references", null),
        )

        for ((response, key, nearMiss) in cases) {
            val obj = JsonParser.parseString(response).asJsonObject
            assertFalse("expected error envelope for $key: $response", obj.get("ok").asBoolean)
            assertEquals("$key rejection must be classified: $response", "INVALID_REQUEST", obj.get("code").asString)
            val error = obj.get("error").asString
            assertTrue("$error must name '$key'", error.contains(key))
            assertTrue("$error must offer the retry line", error.contains("Retry with $key set to"))
            assertEquals(listOf(key), obj.getAsJsonObject("details").getAsJsonArray("missingParameters").map { it.asString })
            if (nearMiss != null) {
                assertTrue("$error must name the near-miss spelling '$nearMiss'", error.contains(nearMiss))
            }
        }
    }

    // ── runConstraintHandlers (D204 / D205) ──────────────────────────────────────

    @Test
    fun `SET PROPERTY runs property setters by default and bypasses them with runConstraintHandlers false`() {
        // LinkDeclaration.name has a custom setter (LinkDeclaration_Constraints.Name_PD) that
        // writes `role`; ClassConcept.isStatic has IsStatic_PD which writes `nonStatic = !value`.
        val conceptRef = createConceptRoot("SetterHost")
        val addLinkResp = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = conceptRef,
                childRole = "linkDeclaration",
                childJson = """{
                    "concept": "jetbrains.mps.lang.structure.structure.LinkDeclaration",
                    "properties": [{ "name": "role", "value": "origRole" }]
                }""",
            )
        }
        val linkRef = JsonParser.parseString(addLinkResp).asJsonObject
            .getAsJsonObject("data").get("reference").asString

        // runConstraintHandlers = false: raw write to `name` leaves `role` untouched.
        val rawResp = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY,
                properties = listOf(listOf(linkRef, "name", "rawName")),
                runConstraintHandlers = false,
            )
        }
        assertTrue("expected ok envelope: $rawResp", JsonParser.parseString(rawResp).asJsonObject.get("ok").asBoolean)
        readOnRepo {
            val link = resolveNode(linkRef)
            assertEquals("origRole", link.getPropertyByName("role"))
            assertEquals("rawName", link.getPropertyByName("name"))
        }

        // Default (runConstraintHandlers = true): Name_PD setter writes `role`.
        val handledResp = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY,
                properties = listOf(listOf(linkRef, "name", "setterRole")),
            )
        }
        assertTrue("expected ok envelope: $handledResp", JsonParser.parseString(handledResp).asJsonObject.get("ok").asBoolean)
        readOnRepo {
            val link = resolveNode(linkRef)
            assertEquals("setterRole", link.getPropertyByName("role"))
        }

        // A deletion is validated like an emptied editor cell: LinkDeclaration's name validator refuses
        // an empty name, so the name and the role it drives stay, with a warning.
        val nullResp = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY,
                properties = listOf(listOf(linkRef, "name", null)),
            )
        }
        val nullRow = parseRowObject(JsonParser.parseString(nullResp).asJsonObject.getAsJsonArray("data").get(0))
        assertTrue("expected ok row: $nullRow", nullRow.get("ok").asBoolean)
        assertTrue(
            "the refused deletion must be reported: $nullRow",
            nullRow.getAsJsonArray("warnings")?.any { it.asString.contains("LinkDeclaration.name") && it.asString.contains("kept the previous value") } == true,
        )
        readOnRepo {
            assertEquals("the refused deletion must leave the role its setter wrote", "setterRole", resolveNode(linkRef).getPropertyByName("role"))
        }
        // A raw deletion is not validated.
        val rawNullResp = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY,
                properties = listOf(listOf(linkRef, "name", null)),
                runConstraintHandlers = false,
            )
        }
        assertTrue("expected ok envelope: $rawNullResp", JsonParser.parseString(rawNullResp).asJsonObject.get("ok").asBoolean)
        readOnRepo { assertNull("a raw deletion clears the name", resolveNode(linkRef).getPropertyByName("name")) }

        // Boolean setter: ClassConcept.isStatic = false sets nonStatic = true via IsStatic_PD.
        val sol = createSolution()
        val blModel = createModel(sol, "${sol.moduleName}.bl")
        val blModelRef = PersistenceFacade.getInstance().asString(blModel.reference)
        val clsResp = runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_insert_root_node_from_json(
                blModelRef,
                JsonOrText("""{ "concept": "jetbrains.mps.baseLanguage.structure.ClassConcept", "properties": [{ "name": "name", "value": "SetterClass" }] }"""),
            )
        }
        val clsRef = JsonParser.parseString(clsResp).asJsonObject
            .getAsJsonObject("data").get("reference").asString

        val rawBool = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY,
                properties = listOf(listOf(clsRef, "isStatic", "false")),
                runConstraintHandlers = false,
            )
        }
        assertTrue("expected ok envelope: $rawBool", JsonParser.parseString(rawBool).asJsonObject.get("ok").asBoolean)
        readOnRepo {
            assertNull("a raw write must leave nonStatic unset", resolveNode(clsRef).getPropertyByName("nonStatic"))
        }

        val handledBool = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY,
                properties = listOf(listOf(clsRef, "isStatic", "false")),
                runConstraintHandlers = true,
            )
        }
        assertTrue("expected ok envelope: $handledBool", JsonParser.parseString(handledBool).asJsonObject.get("ok").asBoolean)
        readOnRepo {
            assertEquals("true", resolveNode(clsRef).getPropertyByName("nonStatic"))
        }
    }

    @Test
    fun `SET REFERENCE and ADD or SET CHILD run referent set handlers unless runConstraintHandlers is false`() {
        // ConceptReference.concept has ConceptReference_Constraints.RD1.onReferenceSet, which
        // sets ConceptReference.name = decapitalize(target.name) and parent InferenceRule.name = "typeof_" + target.name.
        val alphaRef = createConceptRoot("AlphaConcept")
        val betaRef = createConceptRoot("BetaConcept")
        val tsModelRef = readOnRepo {
            val tsModel = language.models.single { it.name.longName.endsWith(".typesystem") }
            PersistenceFacade.getInstance().asString(tsModel.reference)
        }

        val ruleResp = runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_insert_root_node_from_json(
                tsModelRef,
                JsonOrText("""{
                    "concept": "jetbrains.mps.lang.typesystem.structure.InferenceRule",
                    "properties": [{ "name": "name", "value": "InitialRule" }],
                    "children": [{
                        "role": "applicableNode",
                        "nodes": [{ "concept": "jetbrains.mps.lang.typesystem.structure.ConceptReference" }]
                    }]
                }"""),
            )
        }
        val ruleRef = JsonParser.parseString(ruleResp).asJsonObject
            .getAsJsonObject("data").get("reference").asString
        val conceptRefNodeRef = readOnRepo {
            val child = resolveNode(ruleRef).children.single { it.containmentLink?.name == "applicableNode" }
            PersistenceFacade.getInstance().asString(child.reference)
        }

        // 1. SET REFERENCE with runConstraintHandlers = false: skips onReferenceSet.
        val rawSet = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                references = listOf(listOf(conceptRefNodeRef, "concept", alphaRef)),
                runConstraintHandlers = false,
            )
        }
        assertTrue("expected ok envelope: $rawSet", JsonParser.parseString(rawSet).asJsonObject.get("ok").asBoolean)
        readOnRepo {
            assertNull("a raw SET REFERENCE must skip the handler", resolveNode(conceptRefNodeRef).getPropertyByName("name"))
            assertEquals("InitialRule", resolveNode(ruleRef).getPropertyByName("name"))
        }

        // 2. Default SET REFERENCE with a persistent ref: fires the handler and preserves resolveInfo.
        val handledPersistent = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                references = listOf(listOf(conceptRefNodeRef, "concept", betaRef)),
            )
        }
        assertTrue("expected ok envelope: $handledPersistent", JsonParser.parseString(handledPersistent).asJsonObject.get("ok").asBoolean)
        readOnRepo {
            val refNode = resolveNode(conceptRefNodeRef)
            assertEquals("betaConcept", refNode.getPropertyByName("name"))
            assertEquals("typeof_BetaConcept", resolveNode(ruleRef).getPropertyByName("name"))
            val staticRef = refNode.references.single { it.link.name == "concept" } as jetbrains.mps.smodel.StaticReference
            assertEquals("BetaConcept", staticRef.resolveInfo)
        }

        // 3. SET REFERENCE by name with runConstraintHandlers = true: resolves in scope and fires handler.
        val handledByName = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                references = listOf(listOf(conceptRefNodeRef, "concept", "AlphaConcept")),
                runConstraintHandlers = true,
            )
        }
        assertTrue("expected ok envelope: $handledByName", JsonParser.parseString(handledByName).asJsonObject.get("ok").asBoolean)
        readOnRepo {
            assertEquals("alphaConcept", resolveNode(conceptRefNodeRef).getPropertyByName("name"))
            assertEquals("typeof_AlphaConcept", resolveNode(ruleRef).getPropertyByName("name"))
        }

        // 4. SET CHILD with runConstraintHandlers = true (by name): fires handler after attachment and scope resolution.
        val replaceResp = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.SET, NodeUpdateKind.CHILD,
                childNodeRef = conceptRefNodeRef,
                childJson = """{
                    "concept": "jetbrains.mps.lang.typesystem.structure.ConceptReference",
                    "references": [{ "role": "concept", "target": "BetaConcept" }]
                }""",
                runConstraintHandlers = true,
            )
        }
        assertTrue("expected ok envelope: $replaceResp", JsonParser.parseString(replaceResp).asJsonObject.get("ok").asBoolean)
        readOnRepo {
            val child = resolveNode(ruleRef).children.single { it.containmentLink?.name == "applicableNode" }
            assertEquals("betaConcept", child.getPropertyByName("name"))
            assertEquals("typeof_BetaConcept", resolveNode(ruleRef).getPropertyByName("name"))
        }

        // 5. ADD CHILD dryRun with runConstraintHandlers = true must not run handlers or mutate the parent.
        val dryAddResp = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = ruleRef,
                childRole = "applicableNode",
                childJson = """{
                    "concept": "jetbrains.mps.lang.typesystem.structure.ConceptReference",
                    "references": [{ "role": "concept", "target": "$alphaRef" }]
                }""",
                dryRun = true,
                runConstraintHandlers = true,
            )
        }
        assertTrue("expected ok dryRun envelope: $dryAddResp", JsonParser.parseString(dryAddResp).asJsonObject.get("ok").asBoolean)
        readOnRepo {
            assertEquals("dryRun must not mutate parent name", "typeof_BetaConcept", resolveNode(ruleRef).getPropertyByName("name"))
        }

        // 6. Default ADD CHILD fires the handler on the live attached child.
        val addResp = runTool(toolset) {
            it.mps_mcp_update_node(
                NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                nodeReference = ruleRef,
                childRole = "applicableNode",
                childJson = """{
                    "concept": "jetbrains.mps.lang.typesystem.structure.ConceptReference",
                    "references": [{ "role": "concept", "target": "AlphaConcept" }]
                }""",
            )
        }
        assertTrue("expected ok envelope: $addResp", JsonParser.parseString(addResp).asJsonObject.get("ok").asBoolean)
        readOnRepo {
            val child = resolveNode(ruleRef).children.single { it.containmentLink?.name == "applicableNode" }
            assertEquals("alphaConcept", child.getPropertyByName("name"))
            assertEquals("typeof_AlphaConcept", resolveNode(ruleRef).getPropertyByName("name"))
        }
    }

    @Test
    fun `runConstraintHandlers defers property setters and preserves old values and surfaces rejections and failures`() {
        // Seed and build a dedicated 3-concept test language fixture so we can attach real
        // BaseConstraintsDescriptors (without touching any built-in MPS concept) and verify exact
        // invocation counts, attachment state, prior property values, validate() rejections, and
        // throwing setters through the live SNodeAccessUtilImpl path.
        val createResp = runTool {
            it.mps_mcp_alter_structure(
                MPSStructureAlterOperation.CREATE_CONCEPTS,
                """{
                    "structureModelRef": "$structureModelRef",
                    "make": true,
                    "conceptsJson": [
                        {
                            "name": "ProbeTarget",
                            "rootable": true,
                            "implements": "jetbrains.mps.lang.core.structure.INamedConcept"
                        },
                        {
                            "name": "ProbeItem",
                            "implements": "jetbrains.mps.lang.core.structure.INamedConcept",
                            "properties": [
                                { "name": "label", "type": "string" }
                            ],
                            "references": [
                                { "role": "itemRef", "target": "ProbeTarget", "optional": true }
                            ]
                        },
                        {
                            "name": "ProbeBox",
                            "rootable": true,
                            "implements": "jetbrains.mps.lang.core.structure.INamedConcept",
                            "properties": [
                                { "name": "label", "type": "string" },
                                { "name": "tag", "type": "string" },
                                { "name": "count", "type": "integer" },
                                { "name": "throwingProp", "type": "string" },
                                { "name": "code", "type": "string" },
                                { "name": "shown", "type": "string" },
                                { "name": "upper", "type": "string" }
                            ],
                            "children": [
                                { "role": "items", "target": "ProbeItem", "multiple": true, "optional": true }
                            ],
                            "references": [
                                { "role": "ref", "target": "ProbeTarget", "optional": true },
                                { "role": "rejectedRef", "target": "ProbeTarget", "optional": true },
                                { "role": "rewritingRef", "target": "ProbeTarget", "optional": true },
                                { "role": "onceValidRef", "target": "ProbeTarget", "optional": true },
                                { "role": "throwingRef", "target": "ProbeTarget", "optional": true },
                                { "role": "throwingValidateRef", "target": "ProbeTarget", "optional": true },
                                { "role": "resettingRef", "target": "ProbeTarget", "optional": true },
                                { "role": "selfRef", "target": "ProbeBox", "optional": true },
                                { "role": "replacingRef", "target": "ProbeTarget", "optional": true }
                            ]
                        }
                    ]
                }""",
            )
        }
        val createData = expectOk(createResp)
        assertEquals("probe language must build cleanly: $createData", "success", createData.get("makeStatus").asString)

        val langFq = language.moduleName
        val probeTargetFqn = "$langFq.structure.ProbeTarget"
        val probeItemFqn = "$langFq.structure.ProbeItem"
        val probeBoxFqn = "$langFq.structure.ProbeBox"

        val sol = createSolution()
        val sampleModel = createModel(sol, "${sol.moduleName}.probe")
        val sampleModelRef = PersistenceFacade.getInstance().asString(sampleModel.reference)
        val rootToolset = MPSRootNodeMcpToolset()

        // Create two target roots first so by-name and persistent references have real targets.
        val targetARef = expectOk(runTool(rootToolset) {
            it.mps_mcp_insert_root_node_from_json(
                sampleModelRef,
                JsonOrText("""{ "concept": "$probeTargetFqn", "properties": [{ "name": "name", "value": "TargetA" }] }"""),
            )
        }).get("reference").asString
        val targetBRef = expectOk(runTool(rootToolset) {
            it.mps_mcp_insert_root_node_from_json(
                sampleModelRef,
                JsonOrText("""{ "concept": "$probeTargetFqn", "properties": [{ "name": "name", "value": "TargetB" }] }"""),
            )
        }).get("reference").asString

        // Resolve deployed SConcepts and their features from the built structure model.
        val (boxConcept, itemConcept) = readOnRepo {
            val boxNode = structureModel.rootNodes.single { it.name == "ProbeBox" }
            val itemNode = structureModel.rootNodes.single { it.name == "ProbeItem" }
            val bc = MetaAdapterFactory.getConcept(
                jetbrains.mps.smodel.adapter.ids.MetaIdByDeclaration.getConceptId(boxNode),
                probeBoxFqn,
            )
            val ic = MetaAdapterFactory.getConcept(
                jetbrains.mps.smodel.adapter.ids.MetaIdByDeclaration.getConceptId(itemNode),
                probeItemFqn,
            )
            bc to ic
        }

        val itemLabelCalls = mutableListOf<String>()
        val boxPropCalls = mutableListOf<String>()
        val refEvents = mutableListOf<Pair<String?, String?>>()
        val rewritingRefEvents = mutableListOf<Pair<String?, String?>>()
        val onceValidRefEvents = mutableListOf<Pair<String?, String?>>()
        var onceValidateCalls = 0
        var rejectedOnRefSetCount = 0
        val throwingRefEvents = mutableListOf<Pair<String?, String?>>()
        var resettingValidateCalls = 0
        var resettingOnSetCalls = 0
        val replacingEvents = mutableListOf<Pair<String?, String?>>()

        val constraintsRegistry = ConceptRegistry.getInstance().constraintsRegistry
        val boxDescriptor = object : BaseConstraintsDescriptor(boxConcept, BasicInitContext(constraintsRegistry)) {
            init {
                val labelProp = boxConcept.properties.single { it.name == "label" }
                val tagProp = boxConcept.properties.single { it.name == "tag" }
                val countProp = boxConcept.properties.single { it.name == "count" }
                val throwingProp = boxConcept.properties.single { it.name == "throwingProp" }
                val refLink = boxConcept.referenceLinks.single { it.name == "ref" }
                val rejectedLink = boxConcept.referenceLinks.single { it.name == "rejectedRef" }
                val rewritingLink = boxConcept.referenceLinks.single { it.name == "rewritingRef" }
                val onceValidLink = boxConcept.referenceLinks.single { it.name == "onceValidRef" }
                val throwingLink = boxConcept.referenceLinks.single { it.name == "throwingRef" }
                val throwingValidateLink = boxConcept.referenceLinks.single { it.name == "throwingValidateRef" }
                val resettingLink = boxConcept.referenceLinks.single { it.name == "resettingRef" }
                val replacingLink = boxConcept.referenceLinks.single { it.name == "replacingRef" }
                val itemsLink = boxConcept.containmentLinks.single { it.name == "items" }
                val codeProp = boxConcept.properties.single { it.name == "code" }
                val shownProp = boxConcept.properties.single { it.name == "shown" }
                val upperProp = boxConcept.properties.single { it.name == "upper" }

                record(object : BasePropertyConstraintsDescriptor(labelProp, this, false, true, false) {
                    override fun setPropertyValue(node: SNode, value: Any?) {
                        val old = node.getProperty(labelProp)
                        val seenRejected = node.getReferenceTarget(rejectedLink)?.name
                        boxPropCalls += "label:model=${node.model != null}:old=$old:new=$value:rejectedRef=$seenRejected"
                        node.setProperty(labelProp, value as? String)
                    }
                })
                record(object : BasePropertyConstraintsDescriptor(tagProp, this, false, true, false) {
                    override fun setPropertyValue(node: SNode, value: Any?) {
                        val old = node.getProperty(tagProp)
                        boxPropCalls += "tag:model=${node.model != null}:old=$old:new=$value"
                        node.setProperty(tagProp, value as? String)
                    }
                })
                record(object : BasePropertyConstraintsDescriptor(countProp, this, false, true, false) {
                    override fun setPropertyValue(node: SNode, value: Any?) {
                        val old = node.getProperty(countProp)
                        boxPropCalls += "count:old=$old:new=$value"
                        node.setProperty(countProp, countProp.type.toString(value))
                    }
                })
                record(object : BasePropertyConstraintsDescriptor(throwingProp, this, false, true, false) {
                    override fun setPropertyValue(node: SNode, value: Any?) {
                        throw RuntimeException("intentional probe setter failure for $value")
                    }
                })
                record(object : BaseReferenceConstraintsDescriptor(refLink, this, false, true) {
                    override fun validate(referenceNode: SNode, oldReferentNode: SNode?, newReferentNode: SNode?): Boolean = true
                    override fun onReferenceSet(referenceNode: SNode, oldReferentNode: SNode?, newReferentNode: SNode?) {
                        refEvents += (oldReferentNode?.name to newReferentNode?.name)
                    }
                })
                record(object : BaseReferenceConstraintsDescriptor(rejectedLink, this, false, true) {
                    override fun validate(referenceNode: SNode, oldReferentNode: SNode?, newReferentNode: SNode?): Boolean = false
                    override fun onReferenceSet(referenceNode: SNode, oldReferentNode: SNode?, newReferentNode: SNode?) {
                        rejectedOnRefSetCount++
                    }
                })
                record(object : BaseReferenceConstraintsDescriptor(rewritingLink, this, false, true) {
                    override fun validate(referenceNode: SNode, oldReferentNode: SNode?, newReferentNode: SNode?): Boolean = true
                    override fun onReferenceSet(referenceNode: SNode, oldReferentNode: SNode?, newReferentNode: SNode?) {
                        rewritingRefEvents += (oldReferentNode?.name to newReferentNode?.name)
                        // Handler accepts the set and intentionally points the link back at oldReferentNode
                        // (clearing it to null on a new node, or restoring the previous target on an edit).
                        referenceNode.setReferenceTarget(rewritingLink, oldReferentNode)
                    }
                })
                record(object : BaseReferenceConstraintsDescriptor(onceValidLink, this, false, true) {
                    override fun validate(referenceNode: SNode, oldReferentNode: SNode?, newReferentNode: SNode?): Boolean {
                        onceValidateCalls++
                        // Non-idempotent keepsReference: returns true only on its first invocation.
                        return onceValidateCalls == 1
                    }
                    override fun onReferenceSet(referenceNode: SNode, oldReferentNode: SNode?, newReferentNode: SNode?) {
                        onceValidRefEvents += (oldReferentNode?.name to newReferentNode?.name)
                    }
                })
                record(object : BaseReferenceConstraintsDescriptor(throwingLink, this, false, true) {
                    override fun validate(referenceNode: SNode, oldReferentNode: SNode?, newReferentNode: SNode?): Boolean = true
                    override fun onReferenceSet(referenceNode: SNode, oldReferentNode: SNode?, newReferentNode: SNode?) {
                        throwingRefEvents += (oldReferentNode?.name to newReferentNode?.name)
                        throw RuntimeException("intentional probe onReferenceSet failure")
                    }
                })
                record(object : BaseReferenceConstraintsDescriptor(throwingValidateLink, this, false, true) {
                    override fun validate(referenceNode: SNode, oldReferentNode: SNode?, newReferentNode: SNode?): Boolean =
                        throw RuntimeException("intentional probe validate failure")
                })
                record(object : BaseReferenceConstraintsDescriptor(resettingLink, this, false, true) {
                    override fun validate(referenceNode: SNode, oldReferentNode: SNode?, newReferentNode: SNode?): Boolean {
                        resettingValidateCalls++
                        return true
                    }
                    override fun onReferenceSet(referenceNode: SNode, oldReferentNode: SNode?, newReferentNode: SNode?) {
                        resettingOnSetCalls++
                        // Re-sets its own link the way smodel `node.link = target` does; the editor turns
                        // this reentry into a plain write, so validate and this handler must not run again.
                        SNodeAccessUtil.setReferenceTarget(referenceNode, resettingLink, newReferentNode)
                    }
                })
                record(object : BaseReferenceConstraintsDescriptor(replacingLink, this, false, true) {
                    override fun validate(referenceNode: SNode, oldReferentNode: SNode?, newReferentNode: SNode?): Boolean = true
                    override fun onReferenceSet(referenceNode: SNode, oldReferentNode: SNode?, newReferentNode: SNode?) {
                        replacingEvents += (oldReferentNode?.name to newReferentNode?.name)
                        // Like ConceptMethodDeclaration.overriddenMethod: replaces children and writes properties.
                        referenceNode.getChildren(itemsLink).toList().forEach { it.delete() }
                        val item = referenceNode.model!!.createNode(itemConcept)
                        item.setProperty(jetbrains.mps.smodel.SNodeUtil.property_INamedConcept_name, "handlerItem")
                        if (referenceNode.name?.startsWith("BoxReplacingStatic") == true) {
                            // A static reference to a missing node of the model, as a blueprint stores one given by node reference.
                            item.setReference(
                                itemConcept.referenceLinks.single { it.name == "itemRef" },
                                jetbrains.mps.smodel.SNodePointer(referenceNode.model!!.reference, PersistenceFacade.getInstance().createNodeId("4242424242")),
                            )
                        }
                        if (referenceNode.name == "BoxReplacingUnresolved") {
                            // The same unresolved by-name target a blueprint stores for a name that is not found.
                            item.setReference(itemConcept.referenceLinks.single { it.name == "itemRef" }, org.jetbrains.mps.openapi.model.ResolveInfo.of("NoSuchTarget"))
                        }
                        referenceNode.addChild(itemsLink, item)
                        referenceNode.setProperty(boxConcept.properties.single { it.name == "label" }, "handlerLabel")
                        referenceNode.setProperty(boxConcept.properties.single { it.name == "tag" }, "handlerTag")
                        referenceNode.setProperty(jetbrains.mps.smodel.SNodeUtil.property_INamedConcept_name, "handlerName")
                    }
                })
                // A derived getter and no setter, like PropertyPatternVariableDeclaration's `$` + name.
                record(object : BasePropertyConstraintsDescriptor(shownProp, this, true, false, false) {
                    override fun getValue(node: SNode): Any? = node.getProperty(shownProp)?.let { "$$it" }
                })
                record(object : BasePropertyConstraintsDescriptor(upperProp, this, false, true, false) {
                    override fun setPropertyValue(node: SNode, value: Any?) {
                        node.setProperty(upperProp, (value as? String)?.uppercase())
                    }
                })
                record(object : BasePropertyConstraintsDescriptor(codeProp, this, false, false, true) {
                    // `dup` is refused only next to label `dupLabel`: a validator that reads a sibling property.
                    override fun validateValue(node: SNode, value: Any?, checkingNodeContext: jetbrains.mps.smodel.runtime.CheckingNodeContext?): Boolean =
                        (value as? String)?.startsWith("bad") != true &&
                            !(value == "dup" && node.getProperty(boxConcept.properties.single { it.name == "label" }) == "dupLabel")
                })
            }
        }
        val itemDescriptor = object : BaseConstraintsDescriptor(itemConcept, BasicInitContext(constraintsRegistry)) {
            init {
                val labelProp = itemConcept.properties.single { it.name == "label" }
                record(object : BasePropertyConstraintsDescriptor(labelProp, this, false, true, false) {
                    override fun setPropertyValue(node: SNode, value: Any?) {
                        val parentName = node.parent?.name
                        itemLabelCalls += "parent=$parentName:attached=${node.parent != null && node.model != null}:old=${node.getProperty(labelProp)}:new=$value"
                        node.setProperty(labelProp, value as? String)
                    }
                })
            }
        }

        val mapField = constraintsRegistry.javaClass.getDeclaredField("myConstraintsDescriptors")
        mapField.isAccessible = true
        @Suppress("UNCHECKED_CAST")
        val descriptorsMap = mapField.get(constraintsRegistry) as MutableMap<SAbstractConcept, ConstraintsDescriptor>
        val prevBox = descriptorsMap.put(boxConcept, boxDescriptor)
        val prevItem = descriptorsMap.put(itemConcept, itemDescriptor)

        fun warningsOf(response: String): List<String> {
            val obj = JsonParser.parseString(response).asJsonObject
            assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
            return obj.getAsJsonArray("warnings")?.map { it.asString } ?: emptyList()
        }

        fun rowWarningsOf(response: String, rowIndex: Int = 0): List<String> {
            val obj = JsonParser.parseString(response).asJsonObject
            assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
            val row = parseRowObject(obj.getAsJsonArray("data").get(rowIndex))
            assertTrue("expected ok row: $row", row.get("ok").asBoolean)
            return row.getAsJsonArray("warnings")?.map { it.asString } ?: emptyList()
        }

        try {
            // ── Finding 1: Property setters deferred until attached, run once (not twice) ──
            val insertBoxResp = runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    sampleModelRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [
                            { "name": "name", "value": "Box1" },
                            { "name": "label", "value": "L1" },
                            { "name": "tag", "value": "T1" }
                        ],
                        "children": [{
                            "role": "items",
                            "nodes": [{
                                "concept": "$probeItemFqn",
                                "properties": [
                                    { "name": "name", "value": "Item1" },
                                    { "name": "label", "value": "IL1" }
                                ]
                            }]
                        }],
                        "references": [
                            { "role": "ref", "target": "TargetA" },
                            { "role": "rejectedRef", "target": "TargetA" },
                            { "role": "rewritingRef", "target": "TargetA" },
                            { "role": "onceValidRef", "target": "TargetA" }
                        ]
                    }"""),
                    runConstraintHandlers = true,
                )
            }
            val insertWarnings = warningsOf(insertBoxResp)
            val boxRef = JsonParser.parseString(insertBoxResp).asJsonObject.getAsJsonObject("data").get("reference").asString

            assertEquals("nested ProbeItem.label setter must run exactly once and attached", listOf("parent=Box1:attached=true:old=null:new=IL1"), itemLabelCalls)
            assertEquals(
                "root ProbeBox setters must run attached, see old=null, and never observe unvalidated staged references",
                listOf("label:model=true:old=null:new=L1:rejectedRef=null", "tag:model=true:old=null:new=T1"),
                boxPropCalls,
            )
            // Non-idempotent validate/keepsReference must run exactly once on the success path.
            assertEquals("validate must run once on insert for onceValidRef", 1, onceValidateCalls)
            assertEquals("onceValidRef handler must have run on insert", listOf(null to "TargetA"), onceValidRefEvents)
            assertTrue("onceValidRef must not warn on insert: $insertWarnings", insertWarnings.none { it.contains("onceValidRef") })
            // validate=false on insert: honors editor semantics (keeps unset/null, skips onReferenceSet) and warns.
            assertEquals("onReferenceSet must not run when validate returns false", 0, rejectedOnRefSetCount)
            assertTrue(
                "insert warnings must report validate/keepsReference rejection on rejectedRef: $insertWarnings",
                insertWarnings.any { it.contains("validate/keepsReference") && it.contains("rejectedRef") && it.contains("none") },
            )
            // Handler that accepts and clears its own link back to null must NOT be misclassified as a rejection or undone.
            assertEquals("rewritingRef handler must have run on insert", listOf(null to "TargetA"), rewritingRefEvents)
            assertTrue(
                "rewritingRef handler clearing link back to null must not produce a rejection warning: $insertWarnings",
                insertWarnings.none { it.contains("rewritingRef") },
            )
            assertEquals("normal ref handler must have run on insert", listOf(null to "TargetA"), refEvents)
            readOnRepo {
                val box = resolveNode(boxRef)
                assertNull("rejectedRef must stay unset when validate returns false (editor semantics)", box.references.singleOrNull { it.link.name == "rejectedRef" })
                assertNull("rewritingRef clear performed by onReferenceSet must stand", box.references.singleOrNull { it.link.name == "rewritingRef" })
                assertEquals("onceValidRef must be stored after single validate", "TargetA", box.references.singleOrNull { it.link.name == "onceValidRef" }?.targetNode?.name)
            }

            // Finding 1 on ADD CHILD and SET CHILD: setter runs once, attached to Box1.
            itemLabelCalls.clear()
            val addItemResp = runTool(toolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.ADD, NodeUpdateKind.CHILD,
                    nodeReference = boxRef,
                    childRole = "items",
                    childJson = """{ "concept": "$probeItemFqn", "properties": [{ "name": "label", "value": "IL2" }] }""",
                    runConstraintHandlers = true,
                )
            }
            assertTrue("expected ok ADD CHILD: $addItemResp", JsonParser.parseString(addItemResp).asJsonObject.get("ok").asBoolean)
            val item2Ref = JsonParser.parseString(addItemResp).asJsonObject.getAsJsonObject("data").get("reference").asString
            assertEquals("ADD CHILD setter must run once and attached", listOf("parent=Box1:attached=true:old=null:new=IL2"), itemLabelCalls)

            itemLabelCalls.clear()
            val setItemResp = runTool(toolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.SET, NodeUpdateKind.CHILD,
                    childNodeRef = item2Ref,
                    childJson = """{ "concept": "$probeItemFqn", "properties": [{ "name": "label", "value": "IL3" }] }""",
                    runConstraintHandlers = true,
                )
            }
            assertTrue("expected ok SET CHILD: $setItemResp", JsonParser.parseString(setItemResp).asJsonObject.get("ok").asBoolean)
            assertEquals("SET CHILD setter must run once and attached", listOf("parent=Box1:attached=true:old=null:new=IL3"), itemLabelCalls)

            // ── Finding 2 & Finding 3 & Smaller Gap 1 on update_root_node_from_json ──
            // Seed raw throwingProp = "keepMe" and raw rejectedRef = TargetA (with default raw writes) so we
            // verify root rewrite preserves prior property and reference values when a setter throws or validate=false.
            rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY,
                    properties = listOf(listOf(boxRef, "throwingProp", "keepMe")),
                    runConstraintHandlers = false,
                )
            })
            rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                    references = listOf(listOf(boxRef, "rejectedRef", targetARef)),
                    runConstraintHandlers = false,
                )
            })

            boxPropCalls.clear()
            refEvents.clear()
            val updateBoxResp = runTool(rootToolset) {
                it.mps_mcp_update_root_node_from_json(
                    boxRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [
                            { "name": "name", "value": "Box1" },
                            { "name": "label", "value": "L2" },
                            { "name": "throwingProp", "value": "failNew" }
                        ],
                        "references": [
                            { "role": "rejectedRef", "target": "TargetB" }
                        ]
                    }"""),
                    operation = "UPDATE",
                    runConstraintHandlers = true,
                )
            }
            val updateWarnings = warningsOf(updateBoxResp)

            // Finding 2 & pre-setter reference restore: tag clears via setter seeing old=T1; label sees old=L1 and prior rejectedRef=TargetA (NOT the soon-to-be-rejected staged TargetB).
            assertEquals(
                "root rewrite must clear omitted stored props via setter and pass true old values and pre-change refs to updated props",
                listOf("tag:model=true:old=T1:new=null", "label:model=true:old=L1:new=L2:rejectedRef=TargetA"),
                boxPropCalls,
            )
            // Smaller Gap 1: omitted previously resolved `ref` fires onReferenceSet(TargetA, null).
            assertEquals("omitting a previously resolved ref on root rewrite must fire handler with null", listOf("TargetA" to null), refEvents)
            // validate=false on root update: honors rejection (keeps prior TargetA) and warns.
            assertEquals(0, rejectedOnRefSetCount)
            assertTrue(
                "update warnings must report validate/keepsReference rejection keeping TargetA: $updateWarnings",
                updateWarnings.any { it.contains("validate/keepsReference") && it.contains("TargetA") },
            )
            // Finding 4 on root update: throwingProp keeps "keepMe" (not pre-cleared) and warns.
            assertTrue(
                "update warnings must report throwingProp mismatch: $updateWarnings",
                updateWarnings.any { it.contains("throwingProp") && it.contains("keepMe") && it.contains("failNew") },
            )
            readOnRepo {
                val box = resolveNode(boxRef)
                assertEquals("L2", box.getPropertyByName("label"))
                assertNull("omitted tag must be cleared", box.getPropertyByName("tag"))
                assertEquals("throwing setter must leave prior value intact on root rewrite", "keepMe", box.getPropertyByName("throwingProp"))
                assertNull("omitted ref must be cleared", box.references.singleOrNull { it.link.name == "ref" })
                assertEquals("rejectedRef must keep prior TargetA when validate=false", "TargetA", box.references.singleOrNull { it.link.name == "rejectedRef" }?.targetNode?.name)
            }

            // ── Direct SET REFERENCE with validate=false (persistent, by-name, clear) and handler-rewritten link ──
            val rejectPersistentWarnings = rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                    references = listOf(listOf(boxRef, "rejectedRef", targetBRef)),
                    runConstraintHandlers = true,
                )
            })
            assertTrue("persistent SET REFERENCE must warn on validate=false: $rejectPersistentWarnings", rejectPersistentWarnings.any { it.contains("validate/keepsReference") })
            readOnRepo {
                assertEquals("TargetA", resolveNode(boxRef).references.singleOrNull { it.link.name == "rejectedRef" }?.targetNode?.name)
            }

            val rejectByNameWarnings = rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                    references = listOf(listOf(boxRef, "rejectedRef", "TargetB")),
                    runConstraintHandlers = true,
                )
            })
            assertTrue("by-name SET REFERENCE must warn on validate=false: $rejectByNameWarnings", rejectByNameWarnings.any { it.contains("validate/keepsReference") })
            run {
                val rejectByNameResp = runTool(toolset) {
                    it.mps_mcp_update_node(
                        NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                        references = listOf(listOf(boxRef, "rejectedRef", "TargetB")),
                        runConstraintHandlers = true,
                    )
                }
                val row = parseRowObject(JsonParser.parseString(rejectByNameResp).asJsonObject.getAsJsonArray("data").get(0))
                val fix = row.getAsJsonObject("data").getAsJsonObject("fixReferences")
                assertEquals("a rejected by-name target must not count as fixed: $fix", 0, fix.get("fixed").asInt)
                assertEquals("a rejected by-name target must not count as repointed: $fix", 0, fix.get("repointed").asInt)
                assertTrue("fixReferences must say the target was rejected: $fix", fix.get("message").asString.contains("rejected"))
            }
            readOnRepo {
                assertEquals("TargetA", resolveNode(boxRef).references.singleOrNull { it.link.name == "rejectedRef" }?.targetNode?.name)
            }

            val rejectClearWarnings = rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                    references = listOf(listOf(boxRef, "rejectedRef", null)),
                    runConstraintHandlers = true,
                )
            })
            assertTrue("SET REFERENCE clear must warn on validate=false: $rejectClearWarnings", rejectClearWarnings.any { it.contains("validate/keepsReference") })
            assertEquals(0, rejectedOnRefSetCount)
            readOnRepo {
                assertEquals("rejectedRef clear must keep TargetA when validate=false", "TargetA", resolveNode(boxRef).references.singleOrNull { it.link.name == "rejectedRef" }?.targetNode?.name)
            }

            // Handler that accepts (validate=true) and points the link back at oldTarget must NOT warn or be undone.
            rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                    references = listOf(listOf(boxRef, "rewritingRef", targetARef)),
                    runConstraintHandlers = false,
                )
            })
            rewritingRefEvents.clear()
            val rewritingWarnings = rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                    references = listOf(listOf(boxRef, "rewritingRef", targetBRef)),
                    runConstraintHandlers = true,
                )
            })
            assertEquals("rewritingRef handler must have run on SET REFERENCE", listOf("TargetA" to "TargetB"), rewritingRefEvents)
            assertTrue("handler reverting link to previous target must not produce a rejection warning: $rewritingWarnings", rewritingWarnings.isEmpty())
            readOnRepo {
                assertEquals("handler revert to TargetA must stand", "TargetA", resolveNode(boxRef).references.singleOrNull { it.link.name == "rewritingRef" }?.targetNode?.name)
            }

            // Single validate on direct SET REFERENCE with non-idempotent keepsReference.
            rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                    references = listOf(listOf(boxRef, "onceValidRef", targetARef)),
                    runConstraintHandlers = false,
                )
            })
            onceValidateCalls = 0
            onceValidRefEvents.clear()
            val onceWarnings = rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                    references = listOf(listOf(boxRef, "onceValidRef", targetBRef)),
                    runConstraintHandlers = true,
                )
            })
            assertEquals("validate must run once on SET REFERENCE for onceValidRef", 1, onceValidateCalls)
            assertEquals("onceValidRef handler must have run on SET REFERENCE", listOf("TargetA" to "TargetB"), onceValidRefEvents)
            assertTrue("onceValidRef must not warn on SET REFERENCE: $onceWarnings", onceWarnings.isEmpty())
            readOnRepo {
                assertEquals("TargetB", resolveNode(boxRef).references.singleOrNull { it.link.name == "onceValidRef" }?.targetNode?.name)
            }

            // Root rewrite replacing resolved links with targets that never resolve:
            // `ref` (validate=true) fires onReferenceSet(TargetA, null), stores the unresolved ref, and warns;
            // `rejectedRef` (validate=false) rejects replacing TargetA with unresolved, keeps TargetA, and warns.
            expectOk(runTool(rootToolset) {
                it.mps_mcp_update_root_node_from_json(
                    boxRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [
                            { "name": "name", "value": "Box1" },
                            { "name": "throwingProp", "value": "keepMe" }
                        ],
                        "references": [
                            { "role": "ref", "target": "$targetARef" },
                            { "role": "rejectedRef", "target": "$targetARef" }
                        ]
                    }"""),
                    operation = "UPDATE",
                    runConstraintHandlers = false,
                )
            })
            refEvents.clear()
            val (replaceWithUnresolvedResp, replaceUnresolvedLog) = captureLogRecords { runTool(rootToolset) {
                it.mps_mcp_update_root_node_from_json(
                    boxRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [
                            { "name": "name", "value": "Box1" },
                            { "name": "throwingProp", "value": "keepMe" }
                        ],
                        "references": [
                            { "role": "ref", "target": "NeverResolves" },
                            { "role": "rejectedRef", "target": "NeverResolves" }
                        ]
                    }"""),
                    operation = "UPDATE",
                    runConstraintHandlers = true,
                )
            } }
            val replaceUnresolvedWarnings = warningsOf(replaceWithUnresolvedResp)
            assertNoResolutionLogNoise("root rewrite to a name that never resolves", replaceUnresolvedLog)
            // onReferenceSet has no target node to be given; telling it null would read as a clear.
            assertTrue("replacing a resolved ref with an unresolved target must not run onReferenceSet: $refEvents", refEvents.isEmpty())
            assertTrue(
                "replacing resolved ref with unresolved target must warn: $replaceUnresolvedWarnings",
                replaceUnresolvedWarnings.any { it.contains("ProbeBox.ref'") && it.contains("did not resolve") && it.contains("skipped onReferenceSet") && it.contains("TargetA") },
            )
            assertEquals(0, rejectedOnRefSetCount)
            assertTrue(
                "replacing resolved rejectedRef with unresolved target must warn with validate/keepsReference keeping TargetA: $replaceUnresolvedWarnings",
                replaceUnresolvedWarnings.any { it.contains("validate/keepsReference") && it.contains("rejectedRef") && it.contains("TargetA") },
            )
            readOnRepo {
                val box = resolveNode(boxRef)
                val brokenRef = box.references.singleOrNull { it.link.name == "ref" }
                assertTrue("unresolved ref replacement must remain stored on box", brokenRef != null && brokenRef.targetNode == null)
                assertEquals("rejectedRef must keep TargetA when validate=false rejects unresolved replacement", "TargetA", box.references.singleOrNull { it.link.name == "rejectedRef" }?.targetNode?.name)
            }

            // Fresh insert with an unresolved reference under runConstraintHandlers=true warns and skips handler.
            refEvents.clear()
            val (insertUnresolvedResp, insertUnresolvedLog) = captureLogRecords { runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    sampleModelRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [{ "name": "name", "value": "BoxBrokenRef" }],
                        "references": [{ "role": "ref", "target": "NeverResolves" }]
                    }"""),
                    runConstraintHandlers = true,
                )
            } }
            val insertUnresolvedWarnings = warningsOf(insertUnresolvedResp)
            assertNoResolutionLogNoise("insert with a name that never resolves", insertUnresolvedLog)
            // A persistent pointer that names no node takes the same path. Its log is not checked: the
            // platform's model save (ResolveInfoUpdater) logs any dangling static reference, flag or not.
            val danglingResp = runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    sampleModelRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [{ "name": "name", "value": "BoxDanglingRef" }],
                        "references": [{ "role": "onceValidRef", "target": "$sampleModelRef/4242424242424242424" }]
                    }"""),
                    runConstraintHandlers = true,
                )
            }
            val danglingWarnings = warningsOf(danglingResp)
            assertTrue(
                "a dangling persistent pointer must warn like an unresolved name: $danglingWarnings",
                danglingWarnings.any { it.contains("onceValidRef") && it.contains("did not resolve") },
            )
            val brokenBoxRef = JsonParser.parseString(insertUnresolvedResp).asJsonObject.getAsJsonObject("data").get("reference").asString
            assertTrue("fresh insert with unresolved ref must not run handler: $refEvents", refEvents.isEmpty())
            assertTrue(
                "fresh insert with unresolved ref must warn: $insertUnresolvedWarnings",
                insertUnresolvedWarnings.any { it.contains("ref") && it.contains("did not resolve; stored it unresolved") },
            )
            // D282: a link that was unset gets no clause about a handler (most links have none).
            assertTrue(
                "the warning for a previously unset link must not mention a handler: $insertUnresolvedWarnings",
                insertUnresolvedWarnings.none { it.contains("did not resolve") && it.contains("handler") },
            )
            readOnRepo {
                val broken = resolveNode(brokenBoxRef).references.singleOrNull { it.link.name == "ref" }
                assertTrue("unresolved ref on fresh insert must remain stored", broken != null && broken.targetNode == null)
            }

            // Root rewrite omitting unresolved old references:
            // `ref` (validate=true) fires onReferenceSet(null, null) and drops the unresolved ref;
            // `rejectedRef` (validate=false) warns and keeps the unresolved ref.
            expectOk(runTool(rootToolset) {
                it.mps_mcp_update_root_node_from_json(
                    boxRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [
                            { "name": "name", "value": "Box1" },
                            { "name": "throwingProp", "value": "keepMe" }
                        ],
                        "references": [
                            { "role": "ref", "target": "MissingTarget" },
                            { "role": "rejectedRef", "target": "MissingTarget" }
                        ]
                    }"""),
                    operation = "UPDATE",
                    runConstraintHandlers = false,
                )
            })
            readOnRepo {
                val box = resolveNode(boxRef)
                val unresolvedRef = box.references.singleOrNull { it.link.name == "ref" }
                val unresolvedRejected = box.references.singleOrNull { it.link.name == "rejectedRef" }
                assertTrue("precondition: ref must be present and unresolved", unresolvedRef != null && unresolvedRef.targetNode == null)
                assertTrue("precondition: rejectedRef must be present and unresolved", unresolvedRejected != null && unresolvedRejected.targetNode == null)
            }
            refEvents.clear()
            val omitUnresolvedResp = runTool(rootToolset) {
                it.mps_mcp_update_root_node_from_json(
                    boxRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [
                            { "name": "name", "value": "Box1" },
                            { "name": "throwingProp", "value": "keepMe" }
                        ]
                    }"""),
                    operation = "UPDATE",
                    runConstraintHandlers = true,
                )
            }
            val omitUnresolvedWarnings = warningsOf(omitUnresolvedResp)
            assertEquals("omitting an unresolved ref on root rewrite must fire handler with (null, null)", listOf(null to null), refEvents)
            assertEquals(0, rejectedOnRefSetCount)
            assertTrue(
                "omitting unresolved rejectedRef must warn with validate/keepsReference and unresolved reference: $omitUnresolvedWarnings",
                omitUnresolvedWarnings.any { it.contains("validate/keepsReference") && it.contains("rejectedRef") && it.contains("unresolved reference") },
            )
            readOnRepo {
                val box = resolveNode(boxRef)
                assertNull("unresolved ref must be dropped after handler runs", box.references.singleOrNull { it.link.name == "ref" })
                val keptRejected = box.references.singleOrNull { it.link.name == "rejectedRef" }
                assertTrue("unresolved rejectedRef must be kept when validate=false", keptRejected != null && keptRejected.targetNode == null)
            }

            // SET REFERENCE deletion: raw (false) skips handler; runConstraintHandlers = true fires handler with (TargetA, null).
            rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = listOf(listOf(boxRef, "ref", targetARef)))
            })
            refEvents.clear()
            rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = listOf(listOf(boxRef, "ref", null)), runConstraintHandlers = false)
            })
            assertTrue("default SET REFERENCE deletion must skip handler: $refEvents", refEvents.isEmpty())

            rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = listOf(listOf(boxRef, "ref", targetARef)))
            })
            refEvents.clear()
            rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = listOf(listOf(boxRef, "ref", null)), runConstraintHandlers = true)
            })
            assertEquals("SET REFERENCE deletion with runConstraintHandlers=true must fire handler", listOf("TargetA" to null), refEvents)

            // ── Finding 4 on SET PROPERTY & Smaller Gap 2 (unparseable integer) ──
            val throwingSetWarnings = rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY,
                    properties = listOf(listOf(boxRef, "throwingProp", "anotherFail")),
                    runConstraintHandlers = true,
                )
            })
            assertTrue("SET PROPERTY must warn when throwing setter fails: $throwingSetWarnings", throwingSetWarnings.any { it.contains("throwingProp") })
            readOnRepo {
                assertEquals("keepMe", resolveNode(boxRef).getPropertyByName("throwingProp"))
            }

            boxPropCalls.clear()
            val badIntWarnings = rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY,
                    properties = listOf(listOf(boxRef, "count", "notAnInt")),
                    runConstraintHandlers = true,
                )
            })
            assertTrue("an unparseable integer must be rejected with a warning: $badIntWarnings", badIntWarnings.any { it.contains("is not a valid integer") && it.contains("left it unset") && !it.contains("kept the previous value") })
            assertTrue("an unparseable integer must not reach the setter: $boxPropCalls", boxPropCalls.isEmpty())
            readOnRepo {
                assertNull("an unparseable integer must not be stored", resolveNode(boxRef).getPropertyByName("count"))
            }
            val rawBadIntWarnings = rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY,
                    properties = listOf(listOf(boxRef, "count", "notAnInt")),
                    runConstraintHandlers = false,
                )
            })
            assertTrue("a raw write does not validate: $rawBadIntWarnings", rawBadIntWarnings.isEmpty())
            readOnRepo {
                assertEquals("a raw write stores the unparseable text as given", "notAnInt", resolveNode(boxRef).getPropertyByName("count"))
            }

            // ── D282: a derived getter's read-back is not a setter change; a normalizing setter still warns ──
            val derivedWarnings = rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY,
                    properties = listOf(listOf(boxRef, "shown", "price")),
                    runConstraintHandlers = true,
                )
            })
            assertTrue("a value stored as given must not warn because its getter derives another: $derivedWarnings", derivedWarnings.none { it.contains("shown") })
            readOnRepo {
                assertEquals("the value is stored as given", "price", resolveNode(boxRef).getProperty(boxConcept.properties.single { it.name == "shown" }))
            }
            val normalizedWarnings = rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY,
                    properties = listOf(listOf(boxRef, "upper", "low")),
                    runConstraintHandlers = true,
                )
            })
            assertTrue(
                "a setter that stores another value must still warn: $normalizedWarnings",
                normalizedWarnings.any { it.contains("ProbeBox.upper") && it.contains("reads as 'LOW'") && it.contains("'low'") },
            )

            // ── A throwing onReferenceSet or validate must not wipe the links written after it ──
            refEvents.clear()
            val throwingResp = runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    sampleModelRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [{ "name": "name", "value": "BoxThrowing" }],
                        "references": [
                            { "role": "throwingRef", "target": "TargetA" },
                            { "role": "throwingValidateRef", "target": "TargetA" },
                            { "role": "ref", "target": "TargetB" }
                        ]
                    }"""),
                    runConstraintHandlers = true,
                )
            }
            val throwingWarnings = warningsOf(throwingResp)
            val throwingData = JsonParser.parseString(throwingResp).asJsonObject.getAsJsonObject("data")
            val throwingBoxRef = throwingData.get("reference").asString
            assertEquals("throwingRef handler must have run once", listOf(null to "TargetA"), throwingRefEvents)
            assertEquals("the link after the throwing handlers must still get its handler", listOf(null to "TargetB"), refEvents)
            assertTrue(
                "a throwing onReferenceSet must warn: $throwingWarnings",
                throwingWarnings.any { it.contains("onReferenceSet threw") && it.contains("throwingRef") && it.contains("intentional probe onReferenceSet failure") },
            )
            assertTrue(
                "a throwing validate must warn and keep the previous target: $throwingWarnings",
                throwingWarnings.any { it.contains("validate/keepsReference threw") && it.contains("throwingValidateRef") && it.contains("none") },
            )
            val throwingFix = throwingData.getAsJsonObject("fixReferences")
            // By-name blueprint targets are dynamic references that resolve on first read, so the
            // fix pass may count none of them; it must never count the one validate rejected.
            assertTrue(
                "the target validate rejected must not count as fixed or repointed: $throwingFix",
                throwingFix.get("fixed").asInt + throwingFix.get("repointed").asInt <= 2,
            )
            readOnRepo {
                val box = resolveNode(throwingBoxRef)
                fun targetOf(role: String) = box.references.singleOrNull { it.link.name == role }?.let { SNodeOperations.getTargetNodeSilently(it)?.name }
                assertEquals("a throwing onReferenceSet leaves the new target stored, as in the editor", "TargetA", targetOf("throwingRef"))
                assertNull("a throwing validate leaves a new link unset", box.references.singleOrNull { it.link.name == "throwingValidateRef" })
                assertEquals("the link after the throwing handlers must not be wiped", "TargetB", targetOf("ref"))
            }

            // ── A handler that re-sets its own link gets a plain write, as in the editor ──
            resettingValidateCalls = 0
            resettingOnSetCalls = 0
            val resettingWarnings = rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                    references = listOf(listOf(throwingBoxRef, "resettingRef", targetARef)),
                    runConstraintHandlers = true,
                )
            })
            assertEquals("validate must run once when the handler re-sets its own link", 1, resettingValidateCalls)
            assertEquals("onReferenceSet must run once when the handler re-sets its own link", 1, resettingOnSetCalls)
            assertTrue("re-setting its own link must not warn: $resettingWarnings", resettingWarnings.isEmpty())
            resettingValidateCalls = 0
            resettingOnSetCalls = 0
            expectOk(runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    sampleModelRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [{ "name": "name", "value": "BoxResetting" }],
                        "references": [{ "role": "resettingRef", "target": "TargetB" }]
                    }"""),
                    runConstraintHandlers = true,
                )
            })
            assertEquals("blueprint: validate must run once when the handler re-sets its own link", 1, resettingValidateCalls)
            assertEquals("blueprint: onReferenceSet must run once when the handler re-sets its own link", 1, resettingOnSetCalls)

            // ── A root rewrite that renames the root resolves a reference to the root by its new name ──
            val selfBoxRef = expectOk(runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    sampleModelRef,
                    JsonOrText("""{ "concept": "$probeBoxFqn", "properties": [{ "name": "name", "value": "BoxBeforeRename" }] }"""),
                )
            }).get("reference").asString
            val renameResp = runTool(rootToolset) {
                it.mps_mcp_update_root_node_from_json(
                    selfBoxRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [{ "name": "name", "value": "BoxAfterRename" }],
                        "references": [{ "role": "selfRef", "target": "BoxAfterRename" }]
                    }"""),
                    operation = "UPDATE",
                    runConstraintHandlers = true,
                )
            }
            val renameWarnings = warningsOf(renameResp)
            val renameFix = JsonParser.parseString(renameResp).asJsonObject.getAsJsonObject("data").getAsJsonObject("fixReferences")
            assertEquals("the self-reference must resolve against the new name: $renameFix", 0, renameFix.get("stillBroken").asInt)
            assertTrue("the self-reference must not be reported unresolved: $renameWarnings", renameWarnings.none { it.contains("did not resolve") })
            readOnRepo {
                val box = resolveNode(selfBoxRef)
                assertEquals("BoxAfterRename", box.name)
                val self = box.references.singleOrNull { it.link.name == "selfRef" }?.let { SNodeOperations.getTargetNodeSilently(it) }
                assertEquals("selfRef must point at the renamed root itself", box.reference, self?.reference)
            }

            // ── A dotted plain name that matches a root by its whole name still goes through the scope ──
            expectOk(runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    sampleModelRef,
                    JsonOrText("""{ "concept": "$probeTargetFqn", "properties": [{ "name": "name", "value": "Dotted.Target" }] }"""),
                )
            })
            for (handlers in listOf(false, true)) {
                refEvents.clear()
                val dottedResp = runTool(toolset) {
                    it.mps_mcp_update_node(
                        NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                        references = listOf(listOf(throwingBoxRef, "ref", "Dotted.Target")),
                        runConstraintHandlers = handlers,
                    )
                }
                val row = parseRowObject(JsonParser.parseString(dottedResp).asJsonObject.getAsJsonArray("data").get(0))
                assertTrue("expected ok row: $row", row.get("ok").asBoolean)
                assertTrue(
                    "a dotted plain name must be resolved in the role's scope (handlers=$handlers), which reports fixReferences: $row",
                    row.getAsJsonObject("data").has("fixReferences"),
                )
                if (handlers) {
                    assertEquals("the handler must run once, on the in-scope target", listOf("TargetB" to "Dotted.Target"), refEvents)
                } else {
                    assertTrue("the default write must not run the handler: $refEvents", refEvents.isEmpty())
                }
                readOnRepo {
                    val target = resolveNode(throwingBoxRef).references.singleOrNull { it.link.name == "ref" }?.let { SNodeOperations.getTargetNodeSilently(it) }
                    assertEquals("Dotted.Target", target?.name)
                    assertEquals("the in-scope Dotted.Target lives in the sample model", sampleModel.reference, target?.model?.reference)
                }
                if (!handlers) {
                    // Point it back so the handler run in the next iteration sees TargetB as the previous target.
                    rowWarningsOf(runTool(toolset) {
                        it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = listOf(listOf(throwingBoxRef, "ref", targetBRef)))
                    })
                }
            }

            // ── A batch of roots: handlers run once per link after every root is attached ──
            refEvents.clear()
            val batchResp = runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    sampleModelRef,
                    JsonOrText("""[
                        {
                            "concept": "$probeBoxFqn",
                            "properties": [{ "name": "name", "value": "BatchA" }],
                            "references": [
                                { "role": "selfRef", "target": "BatchB" },
                                { "role": "ref", "target": "TargetA" }
                            ]
                        },
                        {
                            "concept": "$probeBoxFqn",
                            "properties": [{ "name": "name", "value": "BatchB" }],
                            "references": [
                                { "role": "rejectedRef", "target": "TargetA" },
                                { "role": "ref", "target": "TargetB" }
                            ]
                        }
                    ]"""),
                    runConstraintHandlers = true,
                )
            }
            val batchEnvelope = JsonParser.parseString(batchResp).asJsonObject
            assertTrue("expected ok batch envelope: $batchResp", batchEnvelope.get("ok").asBoolean)
            val batchWarnings = batchEnvelope.getAsJsonArray("warnings")?.map { it.asString } ?: emptyList()
            val batchRoots = batchEnvelope.getAsJsonArray("data")
            assertEquals("one envelope per root: $batchResp", 2, batchRoots.size())
            assertEquals("each ref handler must run once, in blueprint order", listOf(null to "TargetA", null to "TargetB"), refEvents)
            assertTrue(
                "the rejection on the second root must be reported: $batchWarnings",
                batchWarnings.count { it.contains("validate/keepsReference") && it.contains("rejectedRef") } == 1,
            )
            for (i in 0 until 2) {
                val fix = batchRoots.get(i).asJsonObject.getAsJsonObject("fixReferences")
                assertEquals("root $i: no reference may stay broken, including the forward one to BatchB: $fix", 0, fix.get("stillBroken").asInt)
            }
            readOnRepo {
                val batchA = resolveNode(batchRoots.get(0).asJsonObject.get("reference").asString)
                val batchB = resolveNode(batchRoots.get(1).asJsonObject.get("reference").asString)
                fun targetOf(box: SNode, role: String) = box.references.singleOrNull { it.link.name == role }?.let { SNodeOperations.getTargetNodeSilently(it) }
                assertEquals("BatchA.selfRef must resolve forward to BatchB of the same batch", batchB.reference, targetOf(batchA, "selfRef")?.reference)
                assertEquals("TargetA", targetOf(batchA, "ref")?.name)
                assertEquals("TargetB", targetOf(batchB, "ref")?.name)
                assertNull("BatchB.rejectedRef must stay unset", batchB.references.singleOrNull { it.link.name == "rejectedRef" })
            }

            // ── A target that validate rejects must not leave a model import or module dependency ──
            val foreignSol = createSolution()
            val foreignModel = createModel(foreignSol, "${foreignSol.moduleName}.foreign")
            val foreignTargetRef = expectOk(runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    PersistenceFacade.getInstance().asString(foreignModel.reference),
                    JsonOrText("""{ "concept": "$probeTargetFqn", "properties": [{ "name": "name", "value": "ForeignTarget" }] }"""),
                )
            }).get("reference").asString
            fun importsForeign(): Boolean = readOnRepo {
                (sampleModel as SModelInternal).modelImports.contains(foreignModel.reference) ||
                    sol.moduleDescriptor!!.dependencies.any { it.moduleRef == foreignSol.moduleReference }
            }
            assertFalse("precondition: the sample model does not import the foreign model", importsForeign())
            val foreignRejectWarnings = rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(
                    NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE,
                    references = listOf(listOf(throwingBoxRef, "rejectedRef", foreignTargetRef)),
                    runConstraintHandlers = true,
                )
            })
            assertTrue("SET REFERENCE to a rejected foreign target must warn: $foreignRejectWarnings", foreignRejectWarnings.any { it.contains("validate/keepsReference") })
            assertFalse("a rejected SET REFERENCE target must not add an import or a dependency", importsForeign())
            expectOk(runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    sampleModelRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [{ "name": "name", "value": "BoxForeignRejected" }],
                        "references": [{ "role": "rejectedRef", "target": "$foreignTargetRef" }]
                    }"""),
                    runConstraintHandlers = true,
                )
            })
            assertFalse("a rejected blueprint target must not add an import or a dependency", importsForeign())
            // Control: the same target on a link whose validate accepts it does add them.
            expectOk(runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    sampleModelRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [{ "name": "name", "value": "BoxForeignAccepted" }],
                        "references": [{ "role": "ref", "target": "$foreignTargetRef" }]
                    }"""),
                    runConstraintHandlers = true,
                )
            })
            readOnRepo {
                assertTrue("an accepted foreign target must import its model", (sampleModel as SModelInternal).modelImports.contains(foreignModel.reference))
                assertTrue("an accepted foreign target must add the module dependency", sol.moduleDescriptor!!.dependencies.any { it.moduleRef == foreignSol.moduleReference })
            }

            // ── Property validators run by default: a rejected value keeps the previous one ──
            val codeOk = rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY, properties = listOf(listOf(boxRef, "code", "good1")))
            })
            assertTrue("a valid value must not warn: $codeOk", codeOk.isEmpty())
            val codeBad = rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY, properties = listOf(listOf(boxRef, "code", "bad1")))
            })
            assertTrue(
                "a value the validator rejects must warn and name the kept value: $codeBad",
                codeBad.any { it.contains("ProbeBox.code") && it.contains("rejected by its constraint validator") && it.contains("'good1'") },
            )
            readOnRepo { assertEquals("good1", resolveNode(boxRef).getPropertyByName("code")) }
            rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.PROPERTY, properties = listOf(listOf(boxRef, "code", "bad1")), runConstraintHandlers = false)
            })
            readOnRepo { assertEquals("a raw write skips the validator", "bad1", resolveNode(boxRef).getPropertyByName("code")) }
            val badCodeInsert = runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    sampleModelRef,
                    JsonOrText("""{ "concept": "$probeBoxFqn", "properties": [{ "name": "name", "value": "BoxBadCode" }, { "name": "code", "value": "bad2" }] }"""),
                )
            }
            assertTrue(
                "a blueprint value the validator rejects must warn: $badCodeInsert",
                warningsOf(badCodeInsert).any { it.contains("ProbeBox.code") && it.contains("rejected by its constraint validator") },
            )
            readOnRepo {
                val box = resolveNode(JsonParser.parseString(badCodeInsert).asJsonObject.getAsJsonObject("data").get("reference").asString)
                assertNull("a rejected blueprint value must not be stored", box.getPropertyByName("code"))
                assertEquals("the other blueprint values are still written", "BoxBadCode", box.name)
            }

            // D215: a blueprint dry run lists the values the write would refuse, and says setters do not run.
            fun dryRunWarnings(response: String): List<String> {
                val obj = JsonParser.parseString(response).asJsonObject
                assertTrue("expected ok envelope: $response", obj.get("ok").asBoolean)
                assertTrue("expected a dry run: $response", obj.getAsJsonObject("data").get("dryRun").asBoolean)
                return obj.getAsJsonArray("warnings")?.map { it.asString } ?: emptyList()
            }
            fun refusesBad(what: String, warnings: List<String>, value: String) = assertTrue(
                "$what must list the refused value and the setter note: $warnings",
                warnings.any { it.contains("ProbeBox.code") && it.contains("'$value'") && it.contains("rejected by its constraint validator") && it.contains("would not store it") } &&
                    warnings.any { it.contains("does not run property setters") },
            )
            val badChild = """{ "concept": "$probeBoxFqn", "properties": [{ "name": "name", "value": "BoxDry" }, { "name": "code", "value": "bad3" }] }"""
            refusesBad("an insert dry run", dryRunWarnings(runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(sampleModelRef, JsonOrText(badChild), dryRun = true)
            }), "bad3")
            val goodDry = dryRunWarnings(runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    sampleModelRef,
                    JsonOrText("""{ "concept": "$probeBoxFqn", "properties": [{ "name": "name", "value": "BoxDry" }, { "name": "code", "value": "good3" }] }"""),
                    dryRun = true,
                )
            })
            assertTrue("an accepted value must not warn on a dry run: $goodDry", goodDry.none { it.contains("ProbeBox.code") || it.contains("does not run property setters") })
            assertTrue(
                "runConstraintHandlers=false skips the dry-run check, as the write stores the value",
                dryRunWarnings(runTool(rootToolset) {
                    it.mps_mcp_insert_root_node_from_json(sampleModelRef, JsonOrText(badChild), dryRun = true, runConstraintHandlers = false)
                }).none { it.contains("ProbeBox.code") },
            )
            val badCodeRootRef = JsonParser.parseString(badCodeInsert).asJsonObject.getAsJsonObject("data").get("reference").asString
            refusesBad("a root rewrite dry run", dryRunWarnings(runTool(rootToolset) {
                it.mps_mcp_update_root_node_from_json(
                    badCodeRootRef,
                    JsonOrText("""{ "concept": "$probeBoxFqn", "properties": [{ "name": "name", "value": "BoxBadCode" }, { "name": "code", "value": "bad4" }] }"""),
                    dryRun = true,
                    operation = "UPDATE",
                )
            }), "bad4")
            // The rewrite's validators see the blueprint's sibling values, not the live root's.
            val siblingDry = dryRunWarnings(runTool(rootToolset) {
                it.mps_mcp_update_root_node_from_json(
                    badCodeRootRef,
                    JsonOrText("""{ "concept": "$probeBoxFqn", "properties": [{ "name": "name", "value": "BoxBadCode" }, { "name": "label", "value": "dupLabel" }, { "name": "code", "value": "dup" }] }"""),
                    dryRun = true,
                    operation = "UPDATE",
                )
            })
            refusesBad("a root rewrite dry run with a blueprint sibling", siblingDry, "dup")
            assertEquals("a root value is checked once: $siblingDry", 1, siblingDry.count { it.contains("ProbeBox.code") })
            readOnRepo { assertNull("a dry run must not touch the live root", resolveNode(badCodeRootRef).getPropertyByName("label")) }

            // ── A handler's side effects never replace what the blueprint sets, only fill in the rest ──
            replacingEvents.clear()
            val replacingResp = runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    sampleModelRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [{ "name": "name", "value": "BoxReplacing" }, { "name": "label", "value": "bpLabel" }],
                        "children": [{ "role": "items", "nodes": [{
                            "concept": "$probeItemFqn",
                            "properties": [{ "name": "name", "value": "bpItem" }],
                            "references": [{ "role": "itemRef", "target": "TargetB" }]
                        }] }],
                        "references": [{ "role": "replacingRef", "target": "TargetA" }]
                    }"""),
                )
            }
            val replacingWarnings = warningsOf(replacingResp)
            val replacingBoxRef = JsonParser.parseString(replacingResp).asJsonObject.getAsJsonObject("data").get("reference").asString
            assertEquals("the replacing handler must run once", listOf(null to "TargetA"), replacingEvents)
            assertTrue(
                "restoring the blueprint's children must be reported: $replacingWarnings",
                replacingWarnings.any { it.contains("'items' children") && it.contains("kept the blueprint's children") },
            )
            assertTrue(
                "the warning must say what differed: $replacingWarnings",
                replacingWarnings.any { it.contains("kept the blueprint's children") && it.contains("the handler wrote 'handlerItem', the blueprint has 'bpItem'") },
            )
            fun itemsOf(ref: String) = readOnRepo { resolveNode(ref).children.filter { it.containmentLink?.name == "items" }.map { it.name } }
            // D214: a blueprint that spells out exactly what the handler writes is restored without a warning.
            val sameAsHandlerResp = runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    sampleModelRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [{ "name": "name", "value": "BoxReplacingSame" }],
                        "children": [{ "role": "items", "nodes": [{
                            "concept": "$probeItemFqn",
                            "properties": [{ "name": "name", "value": "handlerItem" }]
                        }] }],
                        "references": [{ "role": "replacingRef", "target": "TargetA" }]
                    }"""),
                )
            }
            val sameAsHandlerWarnings = warningsOf(sameAsHandlerResp)
            assertTrue("children equal to the handler's must not warn: $sameAsHandlerWarnings", sameAsHandlerWarnings.none { it.contains("kept the blueprint's children") })
            val sameAsHandlerRef = JsonParser.parseString(sameAsHandlerResp).asJsonObject.getAsJsonObject("data").get("reference").asString
            assertEquals(listOf("handlerItem"), itemsOf(sameAsHandlerRef))
            // A child that differs only in a reference is still reported, naming the link.
            val refDiffWarnings = warningsOf(runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    sampleModelRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [{ "name": "name", "value": "BoxReplacingRefDiff" }],
                        "children": [{ "role": "items", "nodes": [{
                            "concept": "$probeItemFqn",
                            "properties": [{ "name": "name", "value": "handlerItem" }],
                            "references": [{ "role": "itemRef", "target": "TargetB" }]
                        }] }],
                        "references": [{ "role": "replacingRef", "target": "TargetA" }]
                    }"""),
                )
            })
            // Both sides hold the same unresolved by-name target: equal, so no warning.
            val unresolvedWarnings = warningsOf(runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    sampleModelRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [{ "name": "name", "value": "BoxReplacingUnresolved" }],
                        "children": [{ "role": "items", "nodes": [{
                            "concept": "$probeItemFqn",
                            "properties": [{ "name": "name", "value": "handlerItem" }],
                            "references": [{ "role": "itemRef", "target": "NoSuchTarget" }]
                        }] }],
                        "references": [{ "role": "replacingRef", "target": "TargetA" }]
                    }"""),
                )
            })
            assertTrue("the same unresolved target must not warn: $unresolvedWarnings", unresolvedWarnings.none { it.contains("kept the blueprint's children") })
            // A static reference is its target pointer: the same missing node is equal, another one is not.
            fun staticWarnings(boxName: String, missingId: String) = warningsOf(runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    sampleModelRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [{ "name": "name", "value": "$boxName" }],
                        "children": [{ "role": "items", "nodes": [{
                            "concept": "$probeItemFqn",
                            "properties": [{ "name": "name", "value": "handlerItem" }],
                            "references": [{ "role": "itemRef", "targetReference": "$sampleModelRef/$missingId" }]
                        }] }],
                        "references": [{ "role": "replacingRef", "target": "TargetA" }]
                    }"""),
                )
            })
            val sameStatic = staticWarnings("BoxReplacingStaticSame", "4242424242")
            assertTrue("the same missing static target must not warn: $sameStatic", sameStatic.none { it.contains("kept the blueprint's children") })
            val otherStatic = staticWarnings("BoxReplacingStaticOther", "4343434343")
            assertTrue(
                "another missing static target must warn and show the pointers: $otherStatic",
                otherStatic.any { it.contains("kept the blueprint's children") && it.contains(".itemRef:") && it.contains("4242424242") && it.contains("4343434343") },
            )
            assertTrue(
                "a differing reference must be reported: $refDiffWarnings",
                refDiffWarnings.any { it.contains("kept the blueprint's children") && it.contains(".itemRef: the handler points it to unset") },
            )
            assertEquals("the blueprint's items must survive the handler", listOf("bpItem"), itemsOf(replacingBoxRef))
            readOnRepo {
                val box = resolveNode(replacingBoxRef)
                assertEquals("the blueprint's label must win over the handler's", "bpLabel", box.getPropertyByName("label"))
                assertEquals("the handler fills in the tag the blueprint leaves out", "handlerTag", box.getPropertyByName("tag"))
                assertEquals("the blueprint's name must win over the handler's", "BoxReplacing", box.name)
                val bpItem = box.children.single { it.containmentLink?.name == "items" }
                assertEquals(
                    "a reference inside a blueprint child the handler had detached must survive its restore",
                    "TargetB", bpItem.references.singleOrNull { it.link.name == "itemRef" }?.let { SNodeOperations.getTargetNodeSilently(it)?.name },
                )
            }
            val emptyReplacingRef = expectOk(runTool(rootToolset) {
                it.mps_mcp_insert_root_node_from_json(
                    sampleModelRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [{ "name": "name", "value": "BoxReplacingEmpty" }],
                        "references": [{ "role": "replacingRef", "target": "TargetA" }]
                    }"""),
                )
            }).get("reference").asString
            assertEquals("a role the blueprint leaves empty keeps the handler's children", listOf("handlerItem"), itemsOf(emptyReplacingRef))

            // A rewrite skips the handler of a root link whose target does not change, and runs it when it does.
            fun replacingRewrite(target: String) = runTool(rootToolset) {
                it.mps_mcp_update_root_node_from_json(
                    replacingBoxRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [{ "name": "name", "value": "BoxReplacing" }, { "name": "label", "value": "bpLabel" }, { "name": "tag", "value": "handlerTag" }],
                        "children": [{ "role": "items", "nodes": [{ "concept": "$probeItemFqn", "properties": [{ "name": "name", "value": "bpItem" }] }] }],
                        "references": [{ "role": "replacingRef", "target": "$target" }]
                    }"""),
                    operation = "UPDATE",
                )
            }
            replacingEvents.clear()
            val unchangedWarnings = warningsOf(replacingRewrite("TargetA"))
            assertTrue("an unchanged root link must not run its handler: $replacingEvents", replacingEvents.isEmpty())
            assertTrue("nothing to restore when the handler did not run: $unchangedWarnings", unchangedWarnings.none { it.contains("kept the blueprint's children") })
            val changedWarnings = warningsOf(replacingRewrite("TargetB"))
            assertEquals("a changed root link runs its handler", listOf("TargetA" to "TargetB"), replacingEvents)
            assertTrue("the rewrite's children are restored too: $changedWarnings", changedWarnings.any { it.contains("kept the blueprint's children") })
            assertEquals(listOf("bpItem"), itemsOf(replacingBoxRef))
            // A rewrite that omits `name` keeps the root's name, although the handler renames the box.
            val omittedNameWarnings = warningsOf(runTool(rootToolset) {
                it.mps_mcp_update_root_node_from_json(
                    replacingBoxRef,
                    JsonOrText("""{
                        "concept": "$probeBoxFqn",
                        "properties": [{ "name": "label", "value": "bpLabel" }],
                        "references": [{ "role": "replacingRef", "target": "TargetA" }]
                    }"""),
                    operation = "UPDATE",
                )
            })
            assertEquals("the changed link ran the handler", listOf("TargetA" to "TargetB", "TargetB" to "TargetA"), replacingEvents)
            readOnRepo { assertEquals("an omitted name must keep the root's name", "BoxReplacing", resolveNode(replacingBoxRef).name) }
            assertTrue("keeping the name must be reported: $omittedNameWarnings", omittedNameWarnings.any { it.contains("ProbeBox.name") && it.contains("handlerName") })

            // A direct SET REFERENCE is an editor-like pick: the handler's changes stand.
            rowWarningsOf(runTool(toolset) {
                it.mps_mcp_update_node(NodeUpdateOperation.SET, NodeUpdateKind.REFERENCE, references = listOf(listOf(replacingBoxRef, "replacingRef", targetARef)))
            })
            assertEquals("SET REFERENCE leaves the handler's children in place", listOf("handlerItem"), itemsOf(replacingBoxRef))
        } finally {
            if (prevBox != null) descriptorsMap[boxConcept] = prevBox else descriptorsMap.remove(boxConcept)
            if (prevItem != null) descriptorsMap[itemConcept] = prevItem else descriptorsMap.remove(itemConcept)
        }
    }

    /**
     * A reference that does not resolve under `runConstraintHandlers=true` is reported in the
     * envelope's `warnings`; the write must not also log a resolution error or warning, which the
     * workflow skill treats as a failed write. Matches the platform's resolution messages
     * (`SReference` "Could not resolve reference …", `StaticReference` "… can't resolve node …") only,
     * because the fixture's throwing property setter logs its exception on purpose.
     */
    private fun assertNoResolutionLogNoise(what: String, records: List<java.util.logging.LogRecord>) {
        val noisy = records.filter {
            it.level.intValue() >= java.util.logging.Level.WARNING.intValue() &&
                it.message?.contains("resolve", ignoreCase = true) == true
        }
        assertEquals("$what must not log resolution errors: $noisy", emptyList<String?>(), noisy.map { it.message })
    }

    /**
     * Extracts the per-row error message from a batch envelope `{"ok":false,"data":[<rows>]}`.
     * Use for tests that pin per-row failure semantics in SET PROPERTY / SET REFERENCE.
     */
    private fun expectBatchRowError(response: String, rowIndex: Int): String {
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected outer ok=false envelope: $response", obj.get("ok").asBoolean)
        val arr = obj.getAsJsonArray("data")
        assertTrue("batch must have at least ${rowIndex + 1} row(s): $response", arr.size() > rowIndex)
        val row = parseRowObject(arr.get(rowIndex))
        assertFalse("row $rowIndex must be an error envelope: $row", row.get("ok").asBoolean)
        return row.get("error").asString
    }
}
