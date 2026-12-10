package jetbrains.mps.agents.mcp.tools.integration

import jetbrains.mps.agents.mcp.tools.*
import jetbrains.mps.agents.mcp.tools.java.JavaParseResolver
import jetbrains.mps.agents.mcp.tools.languages.*

import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import jetbrains.mps.java.core.newparser.FeatureKind
import jetbrains.mps.lang.smodel.generator.smodelAdapter.IAttributeDescriptor
import jetbrains.mps.lang.smodel.generator.smodelAdapter.SNodeOperations
import jetbrains.mps.project.AbstractModule
import jetbrains.mps.smodel.ModelDependencyResolver
import jetbrains.mps.smodel.ModelImports
import jetbrains.mps.smodel.SModelInternal
import jetbrains.mps.smodel.language.LanguageRegistry
import org.jetbrains.mps.openapi.model.SModel
import org.jetbrains.mps.openapi.model.SNode
import org.jetbrains.mps.openapi.persistence.PersistenceFacade
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * End-to-end integration tests for [MPSJavaMcpToolset.mps_mcp_parse_java_and_insert]:
 * exercises root and child insertion modes, the `importUsedLanguages` post-process flag, and
 * the schema-level error path. The tests provision a fresh Solution + Java model so each
 * scenario starts from an empty model with no `baseLanguage` import — letting us assert that
 * post-processing actually mutates the model.
 */
class MPSJavaMcpToolsetIntegrationTest : McpIntegrationTestBase() {

    @Test
    fun `root mode inserts class and auto-imports baseLanguage`() {
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)

        val parameters = """
            {
              "code": "class Foo {}",
              "featureKind": "CLASS",
              "insert": { "mode": "root", "modelRef": "$javaModelRef" }
            }
        """.trimIndent()

        val response = runTool(MPSJavaMcpToolset()) { it.mps_mcp_parse_java_and_insert(parameters) }
        val data = assertOkData(response)

        val inserted = data.getAsJsonArray("inserted")
        assertEquals("expected exactly one inserted root: $response", 1, inserted.size())
        val rootInfo = inserted.first().asJsonObject
        assertEquals("Foo", rootInfo.get("name").asString)
        assertEquals("ClassConcept", rootInfo.get("concept").asString)

        readOnRepo {
            val roots = javaModel.rootNodes.toList()
            assertEquals(1, roots.size)
            assertEquals("Foo", roots.single().name)
            assertEquals(
                "default postProcess should auto-import exactly baseLanguage and nothing else",
                setOf("jetbrains.mps.baseLanguage"),
                usedLanguageNames(javaModel)
            )
        }
    }

    @Test
    fun `fully qualified type resolves from a directly imported model`() {
        val (javaModel, externalType) = createModelWithImportedExternalType()
        val javaModelRef = modelRefOf(javaModel)

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "class Probe { mcp.external.ExternalType value; }",
                  "featureKind": "CLASS",
                  "insert": { "mode": "root", "modelRef": "$javaModelRef" }
                }
                """.trimIndent()
            )
        }
        val data = assertOkData(response)
        assertNoErrorProblems(data, response)

        readOnRepo {
            val probe = javaModel.rootNodes.single()
            assertEquals(externalType.reference, singleClassifierTarget(probe).reference)
        }
    }

    @Test
    fun `Java import resolves a type from a directly imported model`() {
        val (javaModel, externalType) = createModelWithImportedExternalType()
        val javaModelRef = modelRefOf(javaModel)

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "import mcp.external.ExternalType;\nclass Probe { ExternalType value; }",
                  "featureKind": "CLASS",
                  "insert": { "mode": "root", "modelRef": "$javaModelRef" }
                }
                """.trimIndent()
            )
        }
        val data = assertOkData(response)
        assertNoErrorProblems(data, response)

        readOnRepo {
            val probe = javaModel.rootNodes.single()
            assertEquals(externalType.reference, singleClassifierTarget(probe).reference)
            assertTrue(ModelImports(javaModel).importedModels.any { it == externalType.model!!.reference })
        }
    }

    @Test
    fun `explicit static import resolves a field from a directly imported model`() {
        val (javaModel, externalType) = createModelWithImportedExternalType()
        val javaModelRef = modelRefOf(javaModel)
        val externalField = readOnRepo { descendantNamed(externalType, "VALUE") }

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "import static mcp.external.ExternalType.VALUE;\nclass Probe { int value = VALUE; }",
                  "featureKind": "CLASS",
                  "insert": { "mode": "root", "modelRef": "$javaModelRef" }
                }
                """.trimIndent()
            )
        }
        val data = assertOkData(response)
        assertNoErrorProblems(data, response)

        readOnRepo {
            assertReferences(javaModel.rootNodes.single(), externalField)
        }
    }

    @Test
    fun `wildcard static import resolves a method from a directly imported model`() {
        val (javaModel, externalType) = createModelWithImportedExternalType()
        val javaModelRef = modelRefOf(javaModel)
        val externalMethod = readOnRepo { descendantNamed(externalType, "answer") }

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "import static mcp.external.ExternalType.*;\nclass Probe { int value = answer(); }",
                  "featureKind": "CLASS",
                  "insert": { "mode": "root", "modelRef": "$javaModelRef" }
                }
                """.trimIndent()
            )
        }
        val data = assertOkData(response)
        assertNoErrorProblems(data, response)

        readOnRepo {
            assertReferences(javaModel.rootNodes.single(), externalMethod)
        }
    }

    @Test
    fun `Java import resolves a JDK type on the first insert`() {
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)
        val jdkRef = PersistenceFacade.getInstance()
            .createModuleReference("6354ebe7-c22a-4a0f-ac54-50b52ab9b065(JDK)")

        readOnRepo {
            val module = javaModel.module as AbstractModule
            assertTrue(module.moduleDescriptor!!.dependencies.none { it.moduleRef == jdkRef })
        }

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "import java.math.BigDecimal;\nclass Probe { BigDecimal value; }",
                  "featureKind": "CLASS",
                  "insert": { "mode": "root", "modelRef": "$javaModelRef" }
                }
                """.trimIndent()
            )
        }
        val data = assertOkData(response)
        assertNoErrorProblems(data, response)

        readOnRepo {
            val target = singleClassifierTarget(javaModel.rootNodes.single())
            assertEquals("BigDecimal", target.name)
            assertEquals("java.math", target.model!!.name.longName)
            assertTrue(ModelImports(javaModel).importedModels.any { it.name.longName == "java.math" })
            val module = javaModel.module as AbstractModule
            assertTrue(module.moduleDescriptor!!.dependencies.any { it.moduleRef == jdkRef })
        }
    }

    @Test
    fun `root CLASS insert copies a divergent package onto packageName and warns`() {
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "package mcp.study.generated;\npublic class RecipeTemplate {}",
                  "featureKind": "CLASS",
                  "insert": { "mode": "root", "modelRef": "$javaModelRef" }
                }
                """.trimIndent()
            )
        }

        val envelope = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok=true envelope, got: $response", envelope.get("ok").asBoolean)
        val warnings = envelope.getAsJsonArray("warnings").map { it.asString }
        assertTrue(
            "top-level warnings must name Classifier.packageName: $warnings",
            warnings.any { it.contains("Classifier.packageName") }
        )
        assertTrue(
            "divergent package warning must state the package differs from the model name: $warnings",
            warnings.any { it.contains("differs from the destination model name") }
        )
        assertTrue(
            "divergent package warning must name the undo hatch: $warnings",
            warnings.any { it.contains("mps_mcp_update_node") && it.contains("packageName") && it.contains("empty") }
        )

        val data = assertOkData(response)
        assertEquals("mcp.study.generated", data.get("package").asString)

        readOnRepo {
            val root = javaModel.rootNodes.single()
            assertEquals("RecipeTemplate", root.name)
            assertEquals("mcp.study.generated", root.getPropertyByName("packageName"))
        }
    }

    @Test
    fun `root CLASS insert without a package leaves packageName empty and does not warn`() {
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "class Foo {}",
                  "featureKind": "CLASS",
                  "insert": { "mode": "root", "modelRef": "$javaModelRef" }
                }
                """.trimIndent()
            )
        }

        val envelope = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok=true envelope, got: $response", envelope.get("ok").asBoolean)
        val warningsEl = envelope.get("warnings")
        val warnings = if (warningsEl == null || warningsEl.isJsonNull) emptyList()
        else warningsEl.asJsonArray.map { it.asString }
        assertTrue(
            "envelope must not warn about packageName when source has no package: $warnings",
            warnings.none { it.contains("packageName") }
        )

        readOnRepo {
            val root = javaModel.rootNodes.single()
            val pkg = root.getPropertyByName("packageName")
            assertTrue("packageName must stay empty without a package statement, got: $pkg", pkg.isNullOrEmpty())
        }
    }

    @Test
    fun `root CLASS insert applies one package to both types in a compilation unit`() {
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "package p.q;\nclass A {}\nclass B {}",
                  "featureKind": "CLASS",
                  "insert": { "mode": "root", "modelRef": "$javaModelRef" }
                }
                """.trimIndent()
            )
        }
        val data = assertOkData(response)
        assertEquals("p.q", data.get("package").asString)
        assertEquals(2, data.getAsJsonArray("inserted").size())

        readOnRepo {
            val roots = javaModel.rootNodes.associateBy { it.name }
            assertEquals(setOf("A", "B"), roots.keys)
            assertEquals("p.q", roots.getValue("A").getPropertyByName("packageName"))
            assertEquals("p.q", roots.getValue("B").getPropertyByName("packageName"))
        }
    }

    @Test
    fun `child CLASS insert does not set packageName on the nested classifier`() {
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)
        val toolset = MPSJavaMcpToolset()
        val classRef = seedClassRoot(toolset, javaModelRef, "Outer")

        val response = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "package nested.pkg;\nclass Inner {}",
                  "featureKind": "CLASS",
                  "insert": { "mode": "child", "parentRef": "$classRef", "role": "member" }
                }
                """.trimIndent()
            )
        }
        assertOkData(response)

        readOnRepo {
            val outer = javaModel.rootNodes.single { it.name == "Outer" }
            val inner = outer.children.single { it.containmentLink?.name == "member" }
            val pkg = inner.getPropertyByName("packageName")
            assertTrue("child CLASS insert must not set packageName, got: $pkg", pkg.isNullOrEmpty())
        }
    }

    @Test
    fun `child mode appends a method to an existing class`() {
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)

        // Seed the model with a class root via root-mode insertion so the test exercises the
        // real toolset path rather than constructing the SNode manually.
        val toolset = MPSJavaMcpToolset()
        val seedResponse = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "class Bar {}",
                  "featureKind": "CLASS",
                  "insert": { "mode": "root", "modelRef": "$javaModelRef" }
                }
                """.trimIndent()
            )
        }
        val classRef = assertOkData(seedResponse).getAsJsonArray("inserted")
            .first().asJsonObject.get("reference").asString

        val response = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "void greet() { }",
                  "featureKind": "METHOD",
                  "contextNodeRef": "$classRef",
                  "insert": { "mode": "child", "parentRef": "$classRef", "role": "member" }
                }
                """.trimIndent()
            )
        }
        val data = assertOkData(response)

        val inserted = data.getAsJsonArray("inserted")
        assertEquals("expected one inserted method: $response", 1, inserted.size())
        assertEquals("greet", inserted.first().asJsonObject.get("name").asString)
        assertEquals(
            "the append path must also report the actual landing index: $response",
            0,
            inserted.first().asJsonObject.get("index").asInt,
        )

        readOnRepo {
            val classRoot = javaModel.rootNodes.single { it.name == "Bar" }
            val methods = classRoot.children.filter { it.containmentLink?.name == "member" }
            assertEquals(1, methods.size)
            assertEquals("greet", methods.single().name)
            assertEquals(classRoot, methods.single().parent)
        }
    }

    @Test
    fun `replace mode swaps a child node in place`() {
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)

        val toolset = MPSJavaMcpToolset()

        // Seed: class Baz with a single method greet() reachable for replacement.
        val seedClass = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "class Baz {}",
                  "featureKind": "CLASS",
                  "insert": { "mode": "root", "modelRef": "$javaModelRef" }
                }
                """.trimIndent()
            )
        }
        val classRef = assertOkData(seedClass).getAsJsonArray("inserted")
            .first().asJsonObject.get("reference").asString

        val seedMethod = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "void greet() { }",
                  "featureKind": "METHOD",
                  "contextNodeRef": "$classRef",
                  "insert": { "mode": "child", "parentRef": "$classRef", "role": "member" }
                }
                """.trimIndent()
            )
        }
        val originalMethodRef = assertOkData(seedMethod).getAsJsonArray("inserted")
            .first().asJsonObject.get("reference").asString

        val response = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "void farewell() { }",
                  "featureKind": "METHOD",
                  "contextNodeRef": "$classRef",
                  "insert": { "mode": "replace", "targetRef": "$originalMethodRef" }
                }
                """.trimIndent()
            )
        }
        val data = assertOkData(response)

        val inserted = data.getAsJsonArray("inserted")
        assertEquals("expected one replacement node: $response", 1, inserted.size())
        val replacedInfo = inserted.first().asJsonObject
        assertEquals("farewell", replacedInfo.get("name").asString)
        val newMethodRef = replacedInfo.get("reference").asString
        assertNotEquals(
            "replace mode must produce a fresh SNodeReference, not echo the original",
            originalMethodRef, newMethodRef
        )

        readOnRepo {
            val classRoot = javaModel.rootNodes.single { it.name == "Baz" }
            val methods = classRoot.children.filter { it.containmentLink?.name == "member" }
            assertEquals(
                "the original greet() must be gone and only farewell() remain",
                listOf("farewell"),
                methods.mapNotNull { it.name }
            )
            // The replacement must inherit the original parent + role; nextSibling unchanged
            // (there is no following sibling, so just confirm the parent linkage).
            assertEquals(classRoot, methods.single().parent)
            assertEquals("member", methods.single().containmentLink?.name)
        }
    }

    @Test
    fun `importUsedLanguages false leaves model imports untouched`() {
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)

        val parameters = """
            {
              "code": "class Quiet {}",
              "featureKind": "CLASS",
              "insert": { "mode": "root", "modelRef": "$javaModelRef" },
              "postProcess": { "importUsedLanguages": false, "resolveReferences": false }
            }
        """.trimIndent()

        val response = runTool(MPSJavaMcpToolset()) { it.mps_mcp_parse_java_and_insert(parameters) }
        assertOkData(response)

        readOnRepo {
            val rootNames = javaModel.rootNodes.mapNotNull { it.name }.toList()
            assertEquals("expected the class to land as a root regardless: $rootNames", listOf("Quiet"), rootNames)
            assertFalse(
                "with importUsedLanguages=false the toolset must not auto-import baseLanguage",
                usedLanguageNames(javaModel).contains("jetbrains.mps.baseLanguage")
            )
        }
    }

    @Test
    fun `console mode returns an error envelope when the console is unavailable`() {
        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "1 + 2",
                  "featureKind": "EXPRESSION",
                  "insert": { "mode": "console" }
                }
                """.trimIndent()
            )
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope when the console is unavailable: $response", obj.get("ok").asBoolean)
    }

    @Test
    fun `child mode with console parent ref returns an error envelope when the console is unavailable`() {
        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "int x = 1;",
                  "featureKind": "STATEMENTS",
                  "insert": { "mode": "child", "parentRef": "r:m#p", "role": "statement" }
                }
                """.trimIndent()
            )
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope when parent ref is not found: $response", obj.get("ok").asBoolean)
    }

    @Test
    fun `importUsedLanguages false suppresses imports even when resolveReferences runs`() {
        // Regression: the reference-resolution loop calls updateModelDependencies(), which used to
        // add used languages unconditionally. That meant importUsedLanguages=false did NOT suppress
        // language imports whenever resolveReferences=true. The flag must win in both passes.
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)

        val parameters = """
            {
              "code": "class Quiet {}",
              "featureKind": "CLASS",
              "insert": { "mode": "root", "modelRef": "$javaModelRef" },
              "postProcess": { "importUsedLanguages": false, "resolveReferences": true }
            }
        """.trimIndent()

        val response = runTool(MPSJavaMcpToolset()) { it.mps_mcp_parse_java_and_insert(parameters) }
        assertOkData(response)

        readOnRepo {
            val rootNames = javaModel.rootNodes.mapNotNull { it.name }.toList()
            assertEquals("expected the class to land as a root regardless: $rootNames", listOf("Quiet"), rootNames)
            assertFalse(
                "importUsedLanguages=false must suppress language imports even when the resolution loop runs",
                usedLanguageNames(javaModel).contains("jetbrains.mps.baseLanguage")
            )
        }
    }

    @Test
    fun `unknown parameter key is rejected instead of silently ignored`() {
        // Regression: unrecognized keys (e.g. the unsupported `dryRun`) used to be silently dropped
        // and the model mutated anyway. They must now fail as INVALID_REQUEST without mutating.
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)

        val parameters = """
            {
              "code": "class Foo {}",
              "featureKind": "CLASS",
              "dryRun": true,
              "insert": { "mode": "root", "modelRef": "$javaModelRef" }
            }
        """.trimIndent()

        val response = runTool(MPSJavaMcpToolset()) { it.mps_mcp_parse_java_and_insert(parameters) }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertTrue(
            "error must name the offending unknown key: ${obj.get("error").asString}",
            obj.get("error").asString.contains("dryRun")
        )

        readOnRepo {
            assertEquals(
                "rejected request must not mutate the model",
                emptyList<SNode>(),
                javaModel.rootNodes.toList()
            )
        }
    }

    @Test
    fun `blob keys sent at the top level are answered as a missing parameters blob naming where they belong`() {
        // D43: `parameters` used to be required in the Kotlin signature, so a caller who sent
        // `code`/`featureKind`/`insert` as top-level arguments got the binder's generic
        // "No argument is passed for required parameter 'parameters'" — never that those keys
        // belong inside the object.
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)
        val response = callThroughBridge(
            MPSJavaMcpToolset(), "mps_mcp_parse_java_and_insert",
            mapOf(
                "code" to kotlinx.serialization.json.JsonPrimitive("class Foo {}"),
                "featureKind" to kotlinx.serialization.json.JsonPrimitive("CLASS"),
                "insert" to kotlinx.serialization.json.JsonPrimitive("""{"mode":"root","modelRef":"$javaModelRef"}"""),
            ),
        )
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertEquals(listOf("parameters"), obj.getAsJsonObject("details").getAsJsonArray("missingParameters").map { it.asString })
        val error = obj.get("error").asString
        assertFalse(error, error.contains("No argument is passed for required parameter"))
        assertTrue(error, error.startsWith("parameters is required."))
        assertTrue("must name the blob's own keys: $error", listOf("`code`", "`featureKind`", "`insert`").all { error.contains(it) })
        assertTrue("must say they go inside the object: $error", error.contains("rather than at the top level"))
        assertTrue("must name the near-miss spellings: $error", error.contains("'params'"))
        readOnRepo {
            assertEquals("rejected request must not mutate the model", emptyList<SNode>(), javaModel.rootNodes.toList())
        }
    }

    @Test
    fun `replace mode rejects code that parses to multiple top-level nodes`() {
        // Replace mode substitutes the target node with a single replacement; multiple parsed
        // nodes cannot fill a single containment slot. Previously the toolset silently consumed
        // `parsedNodes.first()` and dropped the rest, hiding caller misuse. The toolset must
        // surface the mismatch up front and leave the existing node intact.
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)
        val toolset = MPSJavaMcpToolset()

        // Seed: a class with a single method we will attempt to replace.
        val seedClass = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"class Holder {}","featureKind":"CLASS",
                    "insert":{"mode":"root","modelRef":"$javaModelRef"}}"""
            )
        }
        val classRef = assertOkData(seedClass).getAsJsonArray("inserted")
            .first().asJsonObject.get("reference").asString

        val seedMethod = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"void only() {}","featureKind":"METHOD","contextNodeRef":"$classRef",
                    "insert":{"mode":"child","parentRef":"$classRef","role":"member"}}"""
            )
        }
        val methodRef = assertOkData(seedMethod).getAsJsonArray("inserted")
            .first().asJsonObject.get("reference").asString

        // Attempt to replace with CLASS_CONTENT code that parses to two methods.
        val response = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"void m1() {} void m2() {}","featureKind":"CLASS_CONTENT",
                    "contextNodeRef":"$classRef",
                    "insert":{"mode":"replace","targetRef":"$methodRef"}}"""
            )
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        val err = obj.get("error").asString
        assertTrue(
            "error must call out the replace-mode multi-node mismatch: $err",
            err.contains("Replace mode requires exactly one top-level parsed node"),
        )

        readOnRepo {
            val classRoot = javaModel.rootNodes.single { it.name == "Holder" }
            val methodNames = classRoot.children
                .filter { it.containmentLink?.name == "member" }
                .mapNotNull { it.name }
            assertEquals(
                "replace rejection must not partially mutate the model; got members: $methodNames",
                listOf("only"),
                methodNames,
            )
        }
    }

    @Test
    fun `METHOD without contextNodeRef is rejected as INVALID_REQUEST`() {
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)

        val parameters = """
            {
              "code": "void noop() { }",
              "featureKind": "METHOD",
              "insert": { "mode": "root", "modelRef": "$javaModelRef" }
            }
        """.trimIndent()

        val response = runTool(MPSJavaMcpToolset()) { it.mps_mcp_parse_java_and_insert(parameters) }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertTrue(
            "error should mention the missing contextNodeRef requirement: ${obj.get("error").asString}",
            obj.get("error").asString.contains("contextNodeRef")
        )
        assertTrue(
            "the updated wording must mention ConceptBehavior as an admissible context: ${obj.get("error").asString}",
            obj.get("error").asString.contains("ConceptBehavior")
        )

        readOnRepo {
            assertEquals("schema-level rejection must not touch the model", emptyList<SNode>(), javaModel.rootNodes.toList())
        }
    }

    @Test
    fun `root mode rejects a position other than the append sentinel as INVALID_REQUEST`() {
        // INC-6: a root insert with position:0 used to return ok:true while silently appending the
        // root (never prepending it), leaving the caller with no signal that the parameter had no
        // effect. It must now be rejected up front, before the model is touched.
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)

        val parameters = """
            {
              "code": "class Foo {}",
              "featureKind": "CLASS",
              "insert": { "mode": "root", "modelRef": "$javaModelRef", "position": 0 }
            }
        """.trimIndent()

        val response = runTool(MPSJavaMcpToolset()) { it.mps_mcp_parse_java_and_insert(parameters) }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertTrue(
            "error should explain that root inserts do not support position: ${obj.get("error").asString}",
            obj.get("error").asString.contains("'position' is not supported for root insertion")
        )

        readOnRepo {
            assertEquals("schema-level rejection must not touch the model", emptyList<SNode>(), javaModel.rootNodes.toList())
        }
    }

    @Test
    fun `replace mode on a root is refused with the routes that do work`() {
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)
        val toolset = MPSJavaMcpToolset()

        val seed = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "class Foo { void greet() { } }",
                  "featureKind": "CLASS",
                  "insert": { "mode": "root", "modelRef": "$javaModelRef" }
                }
                """.trimIndent()
            )
        }
        val rootRef = assertOkData(seed).getAsJsonArray("inserted").first().asJsonObject.get("reference").asString

        val response = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "class Foo { void farewell() { } }",
                  "featureKind": "CLASS",
                  "insert": { "mode": "replace", "targetRef": "$rootRef" }
                }
                """.trimIndent()
            )
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        val error = obj.get("error").asString
        for (route in listOf("each member as targetRef", "class header", "operation DELETE", "insert.mode 'root'", "new node id", "never replaces")) {
            assertTrue("error should name '$route': $error", error.contains(route))
        }

        readOnRepo {
            val classRoot = javaModel.rootNodes.single { it.name == "Foo" }
            assertEquals(
                "the refused replace must leave the class as it was",
                listOf("greet"),
                classRoot.children.filter { it.containmentLink?.name == "member" }.mapNotNull { it.name }
            )
        }
    }

    @Test
    fun `child mode inserts an expression into an expression-bearing role`() {
        // Regression: EXPRESSION input is parsed through a temporary `Object __mcp_expr__ = …;`
        // wrapper. JavaParser detaches the top-level statement, but the unwrapped initializer was
        // handed back still attached to that wrapper, so child-mode addChild() (which asserts the
        // incoming node has no parent) threw. The unwrap step must detach the expression so it can
        // be re-parented.
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)
        val toolset = MPSJavaMcpToolset()

        val seedClass = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"class Holder {}","featureKind":"CLASS",
                    "insert":{"mode":"root","modelRef":"$javaModelRef"}}"""
            )
        }
        val classRef = assertOkData(seedClass).getAsJsonArray("inserted")
            .first().asJsonObject.get("reference").asString

        // Seed a field whose (empty) `initializer` role accepts an Expression.
        val seedField = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"int total;","featureKind":"FIELD","contextNodeRef":"$classRef",
                    "insert":{"mode":"child","parentRef":"$classRef","role":"member"}}"""
            )
        }
        val fieldRef = assertOkData(seedField).getAsJsonArray("inserted")
            .first().asJsonObject.get("reference").asString

        val response = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"1 + 2","featureKind":"EXPRESSION",
                    "insert":{"mode":"child","parentRef":"$fieldRef","role":"initializer"}}"""
            )
        }
        val data = assertOkData(response)
        val inserted = data.getAsJsonArray("inserted")
        assertEquals("expected one inserted expression: $response", 1, inserted.size())
        assertEquals("PlusExpression", inserted.first().asJsonObject.get("concept").asString)

        readOnRepo {
            val field = javaModel.rootNodes.single { it.name == "Holder" }
                .children.single { it.name == "total" }
            val initializer = field.children.single { it.containmentLink?.name == "initializer" }
            assertEquals("PlusExpression", initializer.concept.name)
        }
    }

    @Test
    fun `child mode rejects an expression placed in the member role`() {
        // Regression (E6): child mode called parent.addChild() without checking that the node's
        // concept fits the role, so an Expression dropped into `member` silently corrupted the
        // model. The toolset must reject the mismatch up front and leave the model untouched.
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)
        val toolset = MPSJavaMcpToolset()

        val seedClass = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"class Box {}","featureKind":"CLASS",
                    "insert":{"mode":"root","modelRef":"$javaModelRef"}}"""
            )
        }
        val classRef = assertOkData(seedClass).getAsJsonArray("inserted")
            .first().asJsonObject.get("reference").asString

        val response = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"1 + 2","featureKind":"EXPRESSION",
                    "insert":{"mode":"child","parentRef":"$classRef","role":"member"}}"""
            )
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        val err = obj.get("error").asString
        assertTrue(
            "error must call out the role assignability mismatch: $err",
            err.contains("cannot be placed in role 'member'"),
        )

        readOnRepo {
            val classRoot = javaModel.rootNodes.single { it.name == "Box" }
            assertEquals(
                "assignability rejection must not mutate the model",
                emptyList<String>(),
                classRoot.children.filter { it.containmentLink?.name == "member" }.mapNotNull { it.name },
            )
        }
    }

    @Test
    fun `replace mode rejects a concept incompatible with the target role`() {
        // Regression (E6): replace mode called SNodeOperations.replaceWithAnother() without
        // checking that the replacement's concept fits the target's containment role, so swapping
        // a method (member role) for an Expression corrupted the AST. The mismatch must be
        // rejected and the original node left in place.
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)
        val toolset = MPSJavaMcpToolset()

        val seedClass = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"class Crate {}","featureKind":"CLASS",
                    "insert":{"mode":"root","modelRef":"$javaModelRef"}}"""
            )
        }
        val classRef = assertOkData(seedClass).getAsJsonArray("inserted")
            .first().asJsonObject.get("reference").asString

        val seedMethod = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"void run() {}","featureKind":"METHOD","contextNodeRef":"$classRef",
                    "insert":{"mode":"child","parentRef":"$classRef","role":"member"}}"""
            )
        }
        val methodRef = assertOkData(seedMethod).getAsJsonArray("inserted")
            .first().asJsonObject.get("reference").asString

        val response = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"1 + 2","featureKind":"EXPRESSION",
                    "insert":{"mode":"replace","targetRef":"$methodRef"}}"""
            )
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        val err = obj.get("error").asString
        assertTrue(
            "error must call out the role assignability mismatch: $err",
            err.contains("cannot be placed in role 'member'"),
        )

        readOnRepo {
            val classRoot = javaModel.rootNodes.single { it.name == "Crate" }
            assertEquals(
                "replace rejection must leave the original method intact",
                listOf("run"),
                classRoot.children.filter { it.containmentLink?.name == "member" }.mapNotNull { it.name },
            )
        }
    }

    @Test
    fun `child mode wraps statements into the empty StatementList of a body role`() {
        // D45: a body-like role declares `StatementList` as its target concept, so bare parsed
        // statements used to be rejected and the caller had to insert a StatementList itself and
        // re-target its `statement` role. The tool now redirects into that list instead. The
        // pre-existing empty StatementList (MPS fills the obligatory `body` role) must be reused,
        // not duplicated, and the warning must say where the reported index refers to.
        val (methodRef, bodyRef) = seedMethodWithBody("Holder", "void run() {}")

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"int a = 1;\nint b = 2;","featureKind":"STATEMENTS",
                    "insert":{"mode":"child","parentRef":"$methodRef","role":"body"}}"""
            )
        }
        val envelope = JsonParser.parseString(response).asJsonObject
        val data = assertOkData(response)
        val inserted = data.getAsJsonArray("inserted")
        assertEquals("both statements must be reported as inserted: $response", 2, inserted.size())
        assertEquals(
            "each inserted node must report its index inside the statement list",
            listOf(0, 1),
            inserted.map { it.asJsonObject.get("index").asInt },
        )
        val warnings = envelope.getAsJsonArray("warnings").map { it.asString }
        assertTrue(
            "the auto-wrap must be reported in warnings: $warnings",
            warnings.any { it.contains("StatementList") && it.contains("'body'") },
        )

        readOnRepo {
            val method = resolveNodeRef(methodRef)
            val body = method.children.single { it.containmentLink?.name == "body" }
            assertEquals(
                "the existing empty StatementList must be reused, not replaced",
                bodyRef,
                PersistenceFacade.getInstance().asString(body.reference),
            )
            assertEquals(
                "both statements must land inside the statement list",
                2,
                bodyStatements(body).size,
            )
        }
    }

    @Test
    fun `child mode appends into a non-empty body at the requested position`() {
        // D45: the wrap must never discard an existing body — appending is the non-destructive
        // reading, and it makes `position` index within the statement list.
        val (methodRef, _) = seedMethodWithBody("Appender", "void run() { int first = 1; }")

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"int second = 2;","featureKind":"STATEMENTS",
                    "insert":{"mode":"child","parentRef":"$methodRef","role":"body","position":0}}"""
            )
        }
        val inserted = assertOkData(response).getAsJsonArray("inserted")
        assertEquals("expected one inserted statement: $response", 1, inserted.size())
        assertEquals(
            "an explicit position must index within the statement list",
            0,
            inserted.first().asJsonObject.get("index").asInt,
        )

        readOnRepo {
            val method = resolveNodeRef(methodRef)
            val body = method.children.single { it.containmentLink?.name == "body" }
            assertEquals(
                "the pre-existing statement must survive, with the new one ahead of it",
                listOf("second", "first"),
                bodyStatements(body).flatMap { statement -> statement.children.mapNotNull { it.name } },
            )
        }
    }

    @Test
    fun `child mode still rejects an expression in a StatementList role`() {
        // D45 guard: the wrap is gated on the parsed nodes actually being statements, so an
        // Expression into a body-like role keeps the pre-existing rejection and mutates nothing.
        val (methodRef, bodyRef) = seedMethodWithBody("Strict", "void run() {}")

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"1 + 2","featureKind":"EXPRESSION",
                    "insert":{"mode":"child","parentRef":"$methodRef","role":"body"}}"""
            )
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertTrue(
            "error must still call out the role assignability mismatch: $response",
            obj.get("error").asString.contains("cannot be placed in role 'body'"),
        )

        readOnRepo {
            val body = resolveNodeRef(bodyRef)
            assertTrue(
                "the rejection must not have touched the body: ${body.children.toList()}",
                body.children.none(),
            )
        }
    }

    @Test
    fun `replace mode wraps several statements into one StatementList`() {
        // D45: replacing a StatementList-typed slot is the same two-step. Several statements
        // collapse into exactly one replacement node, so the single-node check must not fire
        // before the wrap.
        val (methodRef, bodyRef) = seedMethodWithBody("Swapper", "void run() { int old = 0; }")

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"int a = 1;\nint b = 2;","featureKind":"STATEMENTS",
                    "insert":{"mode":"replace","targetRef":"$bodyRef"}}"""
            )
        }
        val envelope = JsonParser.parseString(response).asJsonObject
        val inserted = assertOkData(response).getAsJsonArray("inserted")
        assertEquals("the replacement must be the single wrapping list: $response", 1, inserted.size())
        assertEquals("StatementList", inserted.first().asJsonObject.get("concept").asString)
        val warnings = envelope.getAsJsonArray("warnings").map { it.asString }
        assertTrue(
            "the destructive wrap must be reported in warnings: $warnings",
            warnings.any { it.contains("StatementList") && it.contains("replaced") },
        )

        readOnRepo {
            val method = resolveNodeRef(methodRef)
            val body = method.children.single { it.containmentLink?.name == "body" }
            assertEquals("StatementList", body.concept.name)
            assertEquals(
                "the new body must hold exactly the parsed statements",
                listOf("a", "b"),
                bodyStatements(body).flatMap { statement -> statement.children.mapNotNull { it.name } },
            )
        }
    }

    @Test
    fun `STATEMENTS with a leading import is rejected with the header hint`() {
        // D117: ecj answers a leading import with "Syntax error on token import, assert expected";
        // the rejection must name the import and the fix instead, and drop the inapplicable
        // `recovery: true` opt-in.
        val (methodRef, bodyRef) = seedMethodWithBody("Importer", "void run() {}")

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"import java.util.List;\nList<String> xs = null;","featureKind":"STATEMENTS",
                    "insert":{"mode":"child","parentRef":"$methodRef","role":"body"}}"""
            )
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        val error = obj.get("error").asString
        assertTrue(error, error.contains("`import java.util.List;`"))
        assertTrue(error, error.contains("featureKind \"STATEMENTS\""))
        assertTrue(error, error.contains("fully qualified (`java.util.List`)"))
        assertTrue(error, error.contains("mps_mcp_model_dependency"))
        assertFalse("the header's own ecj errors are dropped: $error", error.contains("assert expected"))
        assertFalse("recovery is no fix for a header: $error", error.contains("recovery: true"))
        assertFalse(error, error.contains("featureKind \"CLASS\""))

        readOnRepo {
            assertTrue("the rejection must not have touched the body", resolveNodeRef(bodyRef).children.none())
        }
    }

    @Test
    fun `METHOD with a leading import names METHOD in the header hint`() {
        val (methodRef, _) = seedMethodWithBody("MemberImporter", "void run() {}")
        val classRef = readOnRepo {
            PersistenceFacade.getInstance().asString(checkNotNull(resolveNodeRef(methodRef).parent).reference)
        }

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"import java.util.List;\nvoid other() {}","featureKind":"METHOD","contextNodeRef":"$classRef",
                    "insert":{"mode":"child","parentRef":"$classRef","role":"member"}}"""
            )
        }
        val error = expectErr(response)
        assertTrue(error, error.contains("featureKind \"METHOD\" accepts no `import`"))
        assertFalse(error, error.contains("recovery: true"))
    }

    @Test
    fun `EXPRESSION with a leading import names EXPRESSION in the header hint`() {
        // The EXPRESSION is parsed inside `Object __mcp_expr__ = ...;`, so detection must run on the caller's code.
        val (methodRef, _) = seedMethodWithBody("ExpressionImporter", "int run() { return 0; }")
        val returnRef = readOnRepo {
            val returnStatement = SNodeOperations.getNodeDescendants(resolveNodeRef(methodRef), null, false, emptyArray())
                .single { it.concept.name == "ReturnStatement" }
            PersistenceFacade.getInstance().asString(returnStatement.reference)
        }

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"import java.util.List; new java.util.ArrayList<String>()","featureKind":"EXPRESSION",
                    "insert":{"mode":"child","parentRef":"$returnRef","role":"expression"}}"""
            )
        }
        val error = expectErr(response)
        assertTrue(error, error.contains("featureKind \"EXPRESSION\" accepts no `import`"))
        assertFalse(error, error.contains("delete this token"))
    }

    @Test
    fun `a body error after a header on the same line is still reported`() {
        // Pruning is by ecj offset, not line: the transcript put imports and code on one line.
        val (methodRef, _) = seedMethodWithBody("SameLine", "void run() {}")

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"/* c */ import java.util.List; x != null && y;","featureKind":"STATEMENTS",
                    "insert":{"mode":"child","parentRef":"$methodRef","role":"body"}}"""
            )
        }
        val error = expectErr(response)
        assertTrue(error, error.contains("`import java.util.List;`"))
        assertTrue(error, error.contains("Other parser errors: line 1: "))
        assertTrue(error, error.contains("\"!=\""))
        assertFalse(error, error.contains("assert expected"))
    }

    @Test
    fun `recovery true with a leading import inserts the repaired code and warns with the header hint`() {
        // Live probe 2026-10-27: recovery does not drop an import, it turns it into
        // `assert List.<no static member>;`. If ecj ever returns no nodes instead, this must fail
        // so that branch gets its own assertion.
        val (methodRef, bodyRef) = seedMethodWithBody("Recovered", "void run() {}")

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"import java.util.List;","featureKind":"STATEMENTS","recovery":true,
                    "insert":{"mode":"child","parentRef":"$methodRef","role":"body"}}"""
            )
        }
        assertOkData(response)
        val warnings = JsonParser.parseString(response).asJsonObject.getAsJsonArray("warnings").map { it.asString }
        assertTrue(
            "the recovery warning must carry the header hint: $warnings",
            warnings.any { it.contains("repaired because 'recovery' is true") && it.contains("fully qualified (`java.util.List`)") },
        )
        readOnRepo {
            assertTrue(
                "recovery turns the import into an assert statement",
                SNodeOperations.getNodeDescendants(resolveNodeRef(bodyRef), null, false, emptyArray())
                    .any { it.concept.name == "AssertStatement" },
            )
        }
    }

    private fun bodyStatements(body: SNode): List<SNode> =
        body.children.filter { it.containmentLink?.name == "statement" }

    /**
     * Seeds a class named [className] with the single method parsed from [methodCode] and returns
     * the method's persistent reference together with the reference of the `StatementList` MPS
     * installs in its obligatory `body` role.
     */
    private fun seedMethodWithBody(className: String, methodCode: String): Pair<String, String> {
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)
        val toolset = MPSJavaMcpToolset()

        val seedClass = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"class $className {}","featureKind":"CLASS",
                    "insert":{"mode":"root","modelRef":"$javaModelRef"}}"""
            )
        }
        val classRef = assertOkData(seedClass).getAsJsonArray("inserted")
            .first().asJsonObject.get("reference").asString

        val seedMethod = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"$methodCode","featureKind":"METHOD","contextNodeRef":"$classRef",
                    "insert":{"mode":"child","parentRef":"$classRef","role":"member"}}"""
            )
        }
        val methodRef = assertOkData(seedMethod).getAsJsonArray("inserted")
            .first().asJsonObject.get("reference").asString

        val bodyRef = readOnRepo {
            val body = resolveNodeRef(methodRef).children.single { it.containmentLink?.name == "body" }
            PersistenceFacade.getInstance().asString(body.reference)
        }
        return methodRef to bodyRef
    }

    @Test
    fun `child mode clamps an out-of-range position to an append and reports the actual index`() {
        // INC-5: a multi-cardinality child insert with a `position` past the current child count
        // used to fail hard with "Target index N is out of bounds (count: …)". It must now clamp
        // to an append, return ok:true, and report the node's actual landing index so a caller
        // that overshoots (e.g. a loop counter) can still see where the node ended up.
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)
        val toolset = MPSJavaMcpToolset()

        val classRef = seedClassRoot(toolset, javaModelRef, "Seq")
        seedFieldMember(toolset, classRef, "a")
        seedFieldMember(toolset, classRef, "b")
        seedFieldMember(toolset, classRef, "c")

        val response = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"int z;","featureKind":"FIELD","contextNodeRef":"$classRef",
                    "insert":{"mode":"child","parentRef":"$classRef","role":"member","position":99}}"""
            )
        }
        val data = assertOkData(response)
        val inserted = data.getAsJsonArray("inserted")
        assertEquals("expected one inserted member: $response", 1, inserted.size())
        assertEquals("z", inserted.first().asJsonObject.get("name").asString)
        assertEquals(
            "out-of-range position must clamp to the append index (3 existing members): $response",
            3,
            inserted.first().asJsonObject.get("index").asInt,
        )

        readOnRepo {
            val classRoot = javaModel.rootNodes.single { it.name == "Seq" }
            assertEquals(
                "the overshooting member must be appended last, original order preserved",
                listOf("a", "b", "c", "z"),
                classRoot.children.filter { it.containmentLink?.name == "member" }.mapNotNull { it.name },
            )
        }
    }

    @Test
    fun `child mode inserts at position 0 and reports the actual index`() {
        // The complement of the clamp case: an in-range `position` is honoured, and the response
        // reports the same index the node actually landed at.
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)
        val toolset = MPSJavaMcpToolset()

        val classRef = seedClassRoot(toolset, javaModelRef, "Front")
        seedFieldMember(toolset, classRef, "a")
        seedFieldMember(toolset, classRef, "b")

        val response = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"int y;","featureKind":"FIELD","contextNodeRef":"$classRef",
                    "insert":{"mode":"child","parentRef":"$classRef","role":"member","position":0}}"""
            )
        }
        val data = assertOkData(response)
        val inserted = data.getAsJsonArray("inserted")
        assertEquals(
            "position 0 must report index 0: $response",
            0,
            inserted.first().asJsonObject.get("index").asInt,
        )

        readOnRepo {
            val classRoot = javaModel.rootNodes.single { it.name == "Front" }
            assertEquals(
                "position 0 must prepend, pushing existing members back",
                listOf("y", "a", "b"),
                classRoot.children.filter { it.containmentLink?.name == "member" }.mapNotNull { it.name },
            )
        }
    }

    @Test
    fun `child mode rejects a negative position other than the append sentinel`() {
        // -1 is the only append sentinel; any other negative value is meaningless as an index and
        // is rejected up front, leaving the model untouched.
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)
        val toolset = MPSJavaMcpToolset()

        val classRef = seedClassRoot(toolset, javaModelRef, "Neg")
        seedFieldMember(toolset, classRef, "a")

        val response = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"int z;","featureKind":"FIELD","contextNodeRef":"$classRef",
                    "insert":{"mode":"child","parentRef":"$classRef","role":"member","position":-2}}"""
            )
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertTrue(
            "error should explain the invalid negative position: ${obj.get("error").asString}",
            obj.get("error").asString.contains("position -2 is invalid"),
        )

        readOnRepo {
            val classRoot = javaModel.rootNodes.single { it.name == "Neg" }
            assertEquals(
                "a rejected insert must not mutate the model",
                listOf("a"),
                classRoot.children.filter { it.containmentLink?.name == "member" }.mapNotNull { it.name },
            )
        }
    }

    @Test
    fun `lambda is accepted as a closure and closures language is imported`() {
        // INC-4: a Java 8 lambda is no longer rejected. The parser maps it to a
        // baseLanguage.closures ClosureLiteral and the closures language is auto-imported. Because a
        // closure only type-checks against a matching functional-type target, placing one in an
        // int-typed slot is a type error — surfaced through the always-present `problems` array
        // (see the next test) rather than by silently leaving the model broken. The exact
        // type-system wording depends on the closures typesystem runtime (mirroring the
        // check_root_node_problems test), so here we assert the closure mapping + import + the
        // presence of the problems channel rather than pinning the message text.
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)
        val toolset = MPSJavaMcpToolset()

        // Seed a class with an int field initializer that we will replace with a lambda.
        val seedResponse = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"class L { int f = 0; }","featureKind":"CLASS",
                    "insert":{"mode":"root","modelRef":"$javaModelRef"}}"""
            )
        }
        assertOkData(seedResponse)

        val initializerRef = readOnRepo {
            val cls = javaModel.rootNodes.single { it.name == "L" }
            val field = cls.children.single { it.containmentLink?.name == "member" && it.name == "f" }
            val initializer = field.children.single { it.containmentLink?.name == "initializer" }
            PersistenceFacade.getInstance().asString(initializer.reference)
        }

        val response = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"() -> 42","featureKind":"EXPRESSION","recovery":false,
                    "insert":{"mode":"replace","targetRef":"$initializerRef"}}"""
            )
        }
        val data = assertOkData(response)

        val inserted = data.getAsJsonArray("inserted")
        assertEquals("lambda should map to exactly one inserted node: $response", 1, inserted.size())
        assertEquals(
            "a Java 8 lambda must be mapped to a closures ClosureLiteral: $response",
            "ClosureLiteral",
            inserted.first().asJsonObject.get("concept").asString,
        )

        val languages = data.getAsJsonArray("languages").map { it.asString }
        assertTrue(
            "the closures language must be reported as used/imported: $languages",
            languages.contains("jetbrains.mps.baseLanguage.closures"),
        )

        assertTrue("the success envelope must always carry a problems array: $response", data.has("problems"))

        readOnRepo {
            assertTrue(
                "the closures language must be imported into the model: ${usedLanguageNames(javaModel)}",
                usedLanguageNames(javaModel).contains("jetbrains.mps.baseLanguage.closures"),
            )
        }
    }

    @Test
    fun `insert response carries a problems array and a clean insert has no errors`() {
        // The success envelope now always carries a `problems` array — the same checks as
        // mps_mcp_check_root_node_problems, scoped to the inserted nodes' subtrees — so an
        // ok:true result that nonetheless leaves a type error is never silent. A clean insert
        // leaves no error-severity problems.
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"class Clean {}","featureKind":"CLASS",
                    "insert":{"mode":"root","modelRef":"$javaModelRef"}}"""
            )
        }
        val data = assertOkData(response)

        assertTrue("the response must carry a problems array: $response", data.has("problems"))
        val problems = data.getAsJsonArray("problems")
        assertTrue(
            "a clean insert must not leave any error-severity problems: $problems",
            problems.none { it.asJsonObject.get("severity").asString == "error" },
        )
    }

    @Test
    fun `METHOD on a ConceptBehavior inserts a ConceptMethodDeclaration in the method role`() {
        val behaviorRef = createConceptBehaviorRoot()

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "void greet() { }",
                  "featureKind": "METHOD",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }
        val data = assertOkData(response)
        assertEquals(
            "a trivial method must insert with no problems: $response",
            0,
            data.getAsJsonArray("problems").size()
        )

        val inserted = data.getAsJsonArray("inserted")
        assertEquals("expected one inserted method: $response", 1, inserted.size())
        assertEquals("greet", inserted.first().asJsonObject.get("name").asString)
        assertEquals("ConceptMethodDeclaration", inserted.first().asJsonObject.get("concept").asString)

        readOnRepo {
            val behavior = resolveNodeRef(behaviorRef)
            val methods = behavior.children.filter { it.containmentLink?.name == "method" }
            assertEquals(1, methods.size)
            assertEquals("greet", methods.single().name)
        }
    }

    @Test
    fun `METHOD on a ConceptBehavior rewrites an unqualified this to ThisNodeExpression`() {
        // `name` is inherited via INamedConcept, not declared on the seeded concept directly, so
        // this also exercises the "inherited property" case: SConcept.properties includes it.
        val behaviorRef = createConceptBehaviorRoot(implements = "jetbrains.mps.lang.core.structure.INamedConcept")

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "String n() { return this.name; }",
                  "featureKind": "METHOD",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }
        val data = assertOkData(response)
        assertEquals(
            "this.name must resolve to a real property access with no leftover problems: $response",
            0,
            data.getAsJsonArray("problems").size()
        )

        readOnRepo {
            val behavior = resolveNodeRef(behaviorRef)
            val method = behavior.children.single { it.containmentLink?.name == "method" }
            val descendantConceptNames = SNodeOperations.getNodeDescendants(method, null, true, emptyArray())
                .map { it.concept.name }
            assertTrue(
                "expected a ThisNodeExpression in the converted body: $descendantConceptNames",
                descendantConceptNames.contains("ThisNodeExpression")
            )
            assertFalse(
                "no BaseLanguage ThisExpression should remain: $descendantConceptNames",
                descendantConceptNames.contains("ThisExpression")
            )
            assertTrue(
                "this.name must be rewritten to an SPropertyAccess: $descendantConceptNames",
                descendantConceptNames.contains("SPropertyAccess")
            )
            assertFalse(
                "no unresolved FieldReferenceOperation should remain: $descendantConceptNames",
                descendantConceptNames.contains("FieldReferenceOperation")
            )
        }
    }

    @Test
    fun `METHOD on a ConceptBehavior rewrites this on a single child link to SLinkAccess and a multiple child link to SLinkListAccess`() {
        val behaviorRef = createConceptBehaviorRoot(
            childrenJson = """
                [
                  { "role": "single", "target": "jetbrains.mps.lang.core.structure.BaseConcept", "multiple": false, "optional": true },
                  { "role": "many", "target": "jetbrains.mps.lang.core.structure.BaseConcept", "multiple": true, "optional": true }
                ]
            """.trimIndent()
        )

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "void m() { this.single.hashCode(); this.many.hashCode(); }",
                  "featureKind": "METHOD",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }
        assertOkData(response)

        readOnRepo {
            val behavior = resolveNodeRef(behaviorRef)
            val method = behavior.children.single { it.containmentLink?.name == "method" }
            val descendantConceptNames = SNodeOperations.getNodeDescendants(method, null, true, emptyArray())
                .map { it.concept.name }
            assertTrue(
                "this.single must be rewritten to an SLinkAccess: $descendantConceptNames",
                descendantConceptNames.contains("SLinkAccess")
            )
            assertTrue(
                "this.many must be rewritten to an SLinkListAccess: $descendantConceptNames",
                descendantConceptNames.contains("SLinkListAccess")
            )
            assertFalse(
                "no unresolved FieldReferenceOperation should remain: $descendantConceptNames",
                descendantConceptNames.contains("FieldReferenceOperation")
            )
        }
    }

    @Test
    fun `METHOD on a ConceptBehavior leaves this access to an unmatched name untouched`() {
        val behaviorRef = createConceptBehaviorRoot()

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "Object m() { return this.doesNotExist; }",
                  "featureKind": "METHOD",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }
        assertOkData(response)

        readOnRepo {
            val behavior = resolveNodeRef(behaviorRef)
            val method = behavior.children.single { it.containmentLink?.name == "method" }
            val descendantConceptNames = SNodeOperations.getNodeDescendants(method, null, true, emptyArray())
                .map { it.concept.name }
            assertTrue(
                "an unmatched name must be left as a FieldReferenceOperation, not guessed: $descendantConceptNames",
                descendantConceptNames.contains("FieldReferenceOperation")
            )
            assertTrue(
                "the ThisNodeExpression rewrite still applies even when the field access is left alone: $descendantConceptNames",
                descendantConceptNames.contains("ThisNodeExpression")
            )
        }
    }

    @Test
    fun `METHOD on a ConceptBehavior rewriting this to SPropertyAccess imports jetbrains-mps-lang-smodel`() {
        // The grafted SPropertyAccess is never reported in parseResult.languages (JavaParser never
        // produced it), so this pins the post-hoc scan of the *inserted* subtree in
        // finalizeResolutionDependencies/updateModelDependencies as what pulls
        // jetbrains.mps.lang.smodel in.
        //
        // Getting the assertion to mean anything takes two removals. A behavior aspect model is
        // created with smodel among its explicitly used languages AND with the
        // jetbrains.mps.devkit.general-purpose devkit, which exports smodel too; while either is in
        // place addMissingUsedLanguages correctly declines to add an import for a language already
        // in scope. Nothing the fixture's ConceptBehavior root contains needs either one, and the
        // fixture adds baseLanguage explicitly, so dropping the devkit does not take that away.
        val behaviorRef = createConceptBehaviorRoot(implements = "jetbrains.mps.lang.core.structure.INamedConcept")

        val behaviorModel = readOnRepo { resolveNodeRef(behaviorRef).model!! }
        val modelToolset = MPSModelMcpToolset()
        for ((name, kind) in listOf(
            "jetbrains.mps.lang.smodel" to "language",
            "jetbrains.mps.devkit.general-purpose" to "devkit"
        )) {
            expectOk(runTool(modelToolset) {
                it.mps_mcp_model_used_language(modelRefOf(behaviorModel), name, kind, DependencyOperation.DELETE)
            })
        }
        // usedLanguageNames reads the explicitly used languages only, which is the same set the
        // post-parse assertion below watches; the devkit removal above is what makes an import
        // there necessary rather than redundant.
        readOnRepo {
            assertFalse(
                "smodel must not be an explicitly used language before the parse: " +
                    "${usedLanguageNames(behaviorModel)}",
                usedLanguageNames(behaviorModel).contains("jetbrains.mps.lang.smodel")
            )
        }

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "String n() { return this.name; }",
                  "featureKind": "METHOD",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }
        val data = assertOkData(response)
        assertEquals(
            "this.name must resolve with no leftover problems: $response",
            0,
            data.getAsJsonArray("problems").size()
        )

        readOnRepo {
            assertTrue(
                "jetbrains.mps.lang.smodel must be imported after grafting an SPropertyAccess the parser never produced: " +
                    "${usedLanguageNames(behaviorModel)}",
                usedLanguageNames(behaviorModel).contains("jetbrains.mps.lang.smodel")
            )
        }
    }

    @Test
    fun `METHOD on a ConceptBehavior leaves this inside a nested anonymous class untouched`() {
        val behaviorRef = createConceptBehaviorRoot()

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "void report() { Runnable r = new Runnable() { public void run() { System.out.println(this); } }; System.out.println(this); }",
                  "featureKind": "METHOD",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }
        // Errors only: the unused `r` local this snippet needs in order to hold an anonymous class
        // draws two baseLanguage warnings ("Unused variable", "initializer is redundant") that say
        // nothing about the `this` rewrite under test.
        val nestedThisProblems = assertOkData(response).getAsJsonArray("problems")
        assertTrue(
            "nested this handling must leave no error-severity problems: $nestedThisProblems",
            nestedThisProblems.none { it.asJsonObject.get("severity").asString == "error" }
        )

        readOnRepo {
            val behavior = resolveNodeRef(behaviorRef)
            val method = behavior.children.single { it.containmentLink?.name == "method" }
            val descendants = SNodeOperations.getNodeDescendants(method, null, true, emptyArray())
            val anonymousClass = descendants.single { it.concept.name == "AnonymousClass" }

            // The `this` nested inside the anonymous class's own method still refers to that
            // anonymous Classifier, so it must stay a BaseLanguage ThisExpression.
            val nestedThis = SNodeOperations.getNodeDescendants(anonymousClass, null, true, emptyArray())
                .filter { it.concept.name == "ThisExpression" || it.concept.name == "ThisNodeExpression" }
            assertEquals("expected exactly one this inside the anonymous class: $nestedThis", 1, nestedThis.size)
            assertEquals("ThisExpression", nestedThis.single().concept.name)

            // The outer-level `this` (same method, outside the anonymous class) has no enclosing
            // Classifier within the converted subtree, so it must be rewritten.
            val nestedThisSet = nestedThis.toSet()
            val outerThis = descendants
                .filter { it.concept.name == "ThisExpression" || it.concept.name == "ThisNodeExpression" }
                .filterNot { it in nestedThisSet }
            assertEquals("expected exactly one outer this: $outerThis", 1, outerThis.size)
            assertEquals("ThisNodeExpression", outerThis.single().concept.name)
        }
    }

    @Test
    fun `static METHOD on a ConceptBehavior sets isStatic and leaves isVirtual unset`() {
        val behaviorRef = createConceptBehaviorRoot()

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "static int count() { return 0; }",
                  "featureKind": "METHOD",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }
        val staticData = assertOkData(response)
        assertEquals(
            "a trivial static method must insert with no problems: $response",
            0,
            staticData.getAsJsonArray("problems").size()
        )

        readOnRepo {
            val behavior = resolveNodeRef(behaviorRef)
            val method = behavior.children.single { it.containmentLink?.name == "method" }
            assertEquals("true", method.getPropertyByName("isStatic"))
            assertNotEquals("true", method.getPropertyByName("isVirtual"))
        }
    }

    @Test
    fun `abstract METHOD on a ConceptBehavior sets isAbstract and isVirtual and keeps an empty body`() {
        val behaviorRef = createConceptBehaviorRoot()

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "abstract void hook();",
                  "featureKind": "METHOD",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }
        // check_ConceptBehaviorForNotImplementedMethods and check_AbstractMethodIsVirtual fire on
        // the seeded concept during the post-insert problems collection, so `problems` cannot be
        // asserted empty. The obligatory-role guard below is narrow enough to survive them - and it
        // is the one that matters: dropping the parser's empty body used to leave every abstract
        // method structurally invalid with "No child in the obligatory role 'body'".
        val problems = assertOkData(response).getAsJsonArray("problems")
        assertTrue(
            "the obligatory 'body' role must be filled: $problems",
            problems.none { it.asJsonObject.get("message").asString.contains("obligatory role 'body'") }
        )

        readOnRepo {
            val behavior = resolveNodeRef(behaviorRef)
            val method = behavior.children.single { it.containmentLink?.name == "method" }
            assertEquals("true", method.getPropertyByName("isAbstract"))
            assertEquals("true", method.getPropertyByName("isVirtual"))
            // `body` has cardinality 1 on BaseMethodDeclaration, so an abstract method keeps the
            // empty StatementList rather than having no body at all - same shape MPS gives an
            // abstract baseLanguage method.
            val body = method.children.single { it.containmentLink?.name == "body" }
            assertEquals("StatementList", body.concept.name)
            assertTrue("an abstract method's body must be empty: ${body.children.toList()}", body.children.none())
        }
    }

    @Test
    fun `METHOD on a ConceptBehavior with two parameters inserts both without error`() {
        val behaviorRef = createConceptBehaviorRoot()

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "void m(int a, String b) {}",
                  "featureKind": "METHOD",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }
        val twoParamData = assertOkData(response)
        assertEquals(
            "a two-parameter method must insert with no problems: $response",
            0,
            twoParamData.getAsJsonArray("problems").size()
        )

        readOnRepo {
            val behavior = resolveNodeRef(behaviorRef)
            val method = behavior.children.single { it.containmentLink?.name == "method" }
            val paramNames = method.children.filter { it.containmentLink?.name == "parameter" }.mapNotNull { it.name }
            assertEquals(listOf("a", "b"), paramNames)
        }
    }

    @Test
    fun `final synchronized METHOD on a ConceptBehavior keeps isSynchronized but drops isFinal since the method is non-virtual`() {
        val behaviorRef = createConceptBehaviorRoot()

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "public final synchronized void m() {}",
                  "featureKind": "METHOD",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }
        val data = assertOkData(response)
        assertEquals(
            "a non-virtual method must insert with no problems: $response",
            0,
            data.getAsJsonArray("problems").size()
        )

        readOnRepo {
            val behavior = resolveNodeRef(behaviorRef)
            val method = behavior.children.single { it.containmentLink?.name == "method" }
            // `final` only makes sense on a virtual ConceptMethodDeclaration; this method is
            // non-abstract/non-virtual, so isFinal must not be copied even though the Java source
            // had `final` - copying it unconditionally used to trip "isFinal does not make sense
            // on the non-virtual method".
            assertNotEquals("true", method.getPropertyByName("isFinal"))
            assertEquals("true", method.getPropertyByName("isSynchronized"))
        }
    }

    @Test
    fun `METHOD on a ConceptBehavior keeps a javadoc MethodDocComment attribute`() {
        val behaviorRef = createConceptBehaviorRoot()

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "/** Doc. */ void m() {}",
                  "featureKind": "METHOD",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }
        val javadocData = assertOkData(response)
        assertEquals(
            "a documented method must insert with no problems: $response",
            0,
            javadocData.getAsJsonArray("problems").size()
        )

        readOnRepo {
            val behavior = resolveNodeRef(behaviorRef)
            val method = behavior.children.single { it.containmentLink?.name == "method" }
            assertNotNull(
                "converted method should keep its MethodDocComment attribute",
                IAttributeDescriptor.NodeAttribute(JavadocLanguageMeta.methodDocCommentConcept).get(method)
            )
        }
    }

    @Test
    fun `FIELD on a ConceptBehavior is rejected as a structured error, not INTERNAL_ERROR`() {
        val behaviorRef = createConceptBehaviorRoot()

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "int x;",
                  "featureKind": "FIELD",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
    }

    @Test
    fun `METHOD parsing a field declaration on a ConceptBehavior is rejected as a structured error`() {
        val behaviorRef = createConceptBehaviorRoot()

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "int x;",
                  "featureKind": "METHOD",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
    }

    @Test
    fun `a constructor snippet against a ConceptBehavior is rejected by name, not silently converted`() {
        val behaviorRef = createConceptBehaviorRoot()

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "Foo() {}",
                  "featureKind": "METHOD",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertTrue(
            "error should reject the constructor by name: ${obj.get("error").asString}",
            obj.get("error").asString.contains("constructor")
        )

        readOnRepo {
            val behavior = resolveNodeRef(behaviorRef)
            assertTrue(
                "the rejected constructor must not have been inserted into the method role",
                behavior.children.none { it.containmentLink?.name == "method" }
            )
        }
    }

    @Test
    fun `METHOD against a plain ConceptDeclaration context names the concept in the error`() {
        val conceptRef = createConceptRoot("PlainConcept${System.nanoTime()}")

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "void greet() { }",
                  "featureKind": "METHOD",
                  "contextNodeRef": "$conceptRef",
                  "insert": { "mode": "child", "parentRef": "$conceptRef", "role": "method" }
                }
                """.trimIndent()
            )
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertTrue(
            "error should name the offending context concept: ${obj.get("error").asString}",
            obj.get("error").asString.contains("ConceptDeclaration")
        )
    }

    @Test
    fun `CLASS_CONTENT on a ConceptBehavior inserts multiple method stubs without NodeCastException`() {
        val behaviorRef = createConceptBehaviorRoot()

        val code = """
            public SNode prepStep(SNode extra, int minutes) { return null; }
            public int countSteps(int limit) { return limit; }
            public String summary() { return "ok"; }
        """.trimIndent()

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": ${Gson().toJson(code)},
                  "featureKind": "CLASS_CONTENT",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }

        val data = assertOkData(response)
        val inserted = data.getAsJsonArray("inserted")
        assertEquals("expected three inserted methods: $response", 3, inserted.size())
        assertEquals(
            listOf("prepStep", "countSteps", "summary"),
            inserted.map { it.asJsonObject.get("name").asString }
        )
        assertTrue(
            "every inserted member must be converted to ConceptMethodDeclaration: $response",
            inserted.all { it.asJsonObject.get("concept").asString == "ConceptMethodDeclaration" }
        )

        readOnRepo {
            val behavior = resolveNodeRef(behaviorRef)
            val methods = behavior.children.filter { it.containmentLink?.name == "method" }
            assertEquals(listOf("prepStep", "countSteps", "summary"), methods.map { it.name })
        }
    }

    @Test
    fun `CLASS_CONTENT with a single method on a ConceptBehavior works with explicit and inferred contextNodeRef`() {
        val behaviorRef = createConceptBehaviorRoot()
        val toolset = MPSJavaMcpToolset()

        val explicitResponse = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "void explicitMethod() { }",
                  "featureKind": "CLASS_CONTENT",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }
        val explicitData = assertOkData(explicitResponse)
        assertNoErrorProblems(explicitData, explicitResponse)
        assertEquals(
            listOf("explicitMethod"),
            explicitData.getAsJsonArray("inserted").map { it.asJsonObject.get("name").asString }
        )

        val inferredResponse = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "String inferredMethod() { return \"ok\"; }",
                  "featureKind": "CLASS_CONTENT",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }
        val inferredEnvelope = JsonParser.parseString(inferredResponse).asJsonObject
        val inferredData = assertOkData(inferredResponse)
        assertNoErrorProblems(inferredData, inferredResponse)
        assertEquals(
            listOf("contextNodeRef"),
            inferredEnvelope.getAsJsonObject("details").getAsJsonArray("inferredParameters").map { it.asString }
        )
        assertEquals(
            listOf("inferredMethod"),
            inferredData.getAsJsonArray("inserted").map { it.asJsonObject.get("name").asString }
        )

        readOnRepo {
            val behavior = resolveNodeRef(behaviorRef)
            val methods = behavior.children.filter { it.containmentLink?.name == "method" }
            assertEquals(listOf("explicitMethod", "inferredMethod"), methods.map { it.name })
        }
    }

    @Test
    fun `CLASS_CONTENT on a ConceptBehavior rewrites this property access and resolves external signature types`() {
        val behaviorRef = createConceptBehaviorRoot(implements = "jetbrains.mps.lang.core.structure.INamedConcept")

        val code = """
            public String label() { return this.name; }
            public java.util.List<String> firstOnly(java.util.List<String> xs) { return xs.subList(0, 1); }
        """.trimIndent()

        val response = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": ${Gson().toJson(code)},
                  "featureKind": "CLASS_CONTENT",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }

        val data = assertOkData(response)
        assertNoErrorProblems(data, response)

        readOnRepo {
            val behavior = resolveNodeRef(behaviorRef)
            val methodsByName = behavior.children
                .filter { it.containmentLink?.name == "method" }
                .associateBy { it.name }
            assertEquals(setOf("label", "firstOnly"), methodsByName.keys)

            val labelConcepts = SNodeOperations.getNodeDescendants(methodsByName.getValue("label"), null, true, emptyArray())
                .map { it.concept.name }
            assertTrue("expected ThisNodeExpression in label(): $labelConcepts", labelConcepts.contains("ThisNodeExpression"))
            assertTrue("expected SPropertyAccess in label(): $labelConcepts", labelConcepts.contains("SPropertyAccess"))
            assertFalse("no FieldReferenceOperation should remain in label(): $labelConcepts", labelConcepts.contains("FieldReferenceOperation"))

            val firstOnlyMethod = methodsByName.getValue("firstOnly")
            val unresolvedClassifiers = SNodeOperations.getNodeDescendants(firstOnlyMethod, null, true, emptyArray())
                .filter { it.concept.name == "ClassifierType" }
                .filter { ct -> ct.references.none { it.link.name == "classifier" && it.targetNode != null } }
            assertTrue("all ClassifierTypes in firstOnly() must resolve", unresolvedClassifiers.isEmpty())
            val firstOnlyConcepts = SNodeOperations.getNodeDescendants(firstOnlyMethod, null, true, emptyArray())
                .map { it.concept.name }
            assertTrue(
                "xs.subList(0, 1) must resolve to an InstanceMethodCallOperation: $firstOnlyConcepts",
                firstOnlyConcepts.contains("InstanceMethodCallOperation")
            )
        }
    }

    @Test
    fun `CLASS_CONTENT in replace mode replaces an existing ConceptMethodDeclaration on a ConceptBehavior`() {
        val behaviorRef = createConceptBehaviorRoot()
        val toolset = MPSJavaMcpToolset()

        val seedResponse = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "int compute() { return 1; }",
                  "featureKind": "METHOD",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                }
                """.trimIndent()
            )
        }
        val oldMethodRef = assertOkData(seedResponse).getAsJsonArray("inserted").first().asJsonObject.get("reference").asString

        val replaceResponse = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": "int computeUpdated(int x) { return x + 1; }",
                  "featureKind": "CLASS_CONTENT",
                  "contextNodeRef": "$behaviorRef",
                  "insert": { "mode": "replace", "targetRef": "$oldMethodRef" }
                }
                """.trimIndent()
            )
        }
        val replaceData = assertOkData(replaceResponse)
        assertNoErrorProblems(replaceData, replaceResponse)
        assertEquals(
            listOf("computeUpdated"),
            replaceData.getAsJsonArray("inserted").map { it.asJsonObject.get("name").asString }
        )

        readOnRepo {
            val behavior = resolveNodeRef(behaviorRef)
            val methods = behavior.children.filter { it.containmentLink?.name == "method" }
            assertEquals(listOf("computeUpdated"), methods.map { it.name })
        }
    }

    @Test
    fun `CLASS_CONTENT on a ConceptBehavior rejects fields and constructors without modifying the behavior`() {
        val behaviorRef = createConceptBehaviorRoot()
        val toolset = MPSJavaMcpToolset()

        for (snippet in listOf("int x; void m() {}", "Foo() {} void m() {}")) {
            val response = runTool(toolset) {
                it.mps_mcp_parse_java_and_insert(
                    """
                    {
                      "code": ${Gson().toJson(snippet)},
                      "featureKind": "CLASS_CONTENT",
                      "contextNodeRef": "$behaviorRef",
                      "insert": { "mode": "child", "parentRef": "$behaviorRef", "role": "method" }
                    }
                    """.trimIndent()
                )
            }
            val obj = JsonParser.parseString(response).asJsonObject
            assertFalse("expected INVALID_REQUEST for '$snippet': $response", obj.get("ok").asBoolean)
            assertEquals("INVALID_REQUEST", obj.get("code").asString)
        }

        readOnRepo {
            val behavior = resolveNodeRef(behaviorRef)
            assertTrue(
                "rejected CLASS_CONTENT snippets must leave the behavior unchanged",
                behavior.children.none { it.containmentLink?.name == "method" }
            )
        }
    }

    @Test
    fun `effectiveResolveLevel keeps the level the nodes satisfy and demotes the rest to STATEMENTS`() {
        val resolver = JavaParseResolver()
        readOnRepo {
            // Detached nodes: isInstanceOf only needs the concept hierarchy, not a model.
            val classifier = jetbrains.mps.smodel.SNode(BaseLanguageMeta.classConceptConcept)
            val member = jetbrains.mps.smodel.SNode(BaseLanguageMeta.instanceMethodDeclarationConcept)
            val field = jetbrains.mps.smodel.SNode(BaseLanguageMeta.fieldDeclarationConcept)
            val conceptMethod = jetbrains.mps.smodel.SNode(BehaviorLanguageMeta.conceptMethodDeclarationConcept)
            val statements = jetbrains.mps.smodel.SNode(BaseLanguageMeta.statementListConcept)

            fun level(kind: FeatureKind, vararg nodes: SNode) = resolver.effectiveResolveLevel(nodes.toList(), kind)

            assertEquals(FeatureKind.CLASS, level(FeatureKind.CLASS, classifier))
            // A Classifier is also a ClassifierMember (nested class), so CLASS_CONTENT keeps it.
            assertEquals(FeatureKind.CLASS_CONTENT, level(FeatureKind.CLASS_CONTENT, classifier))
            assertEquals(FeatureKind.CLASS_CONTENT, level(FeatureKind.CLASS, member, field))
            assertEquals(FeatureKind.STATEMENTS, level(FeatureKind.CLASS, classifier, statements))
            assertEquals(FeatureKind.STATEMENTS, level(FeatureKind.CLASS, conceptMethod))

            assertEquals(FeatureKind.CLASS_CONTENT, level(FeatureKind.CLASS_CONTENT, member, field))
            assertEquals(FeatureKind.STATEMENTS, level(FeatureKind.CLASS_CONTENT, conceptMethod))
            assertEquals(FeatureKind.STATEMENTS, level(FeatureKind.CLASS_CONTENT, member, conceptMethod))

            // Other kinds pass through untouched, whatever the nodes are.
            assertEquals(FeatureKind.METHOD, level(FeatureKind.METHOD, conceptMethod))
            assertEquals(FeatureKind.STATEMENTS, level(FeatureKind.STATEMENTS, statements))
        }
    }

    @Test
    fun `CLASS_CONTENT on a regular ClassConcept still inserts and resolves multiple members`() {
        val toolset = MPSJavaMcpToolset()
        val javaModel = createJavaModel()
        val classRef = seedClassRoot(toolset, modelRefOf(javaModel), "ClassContentHost")

        val code = """
            private int count = 1;
            public int getCount() { return count; }
            public int increment(int delta) { count += delta; return count; }
        """.trimIndent()

        val response = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """
                {
                  "code": ${Gson().toJson(code)},
                  "featureKind": "CLASS_CONTENT",
                  "contextNodeRef": "$classRef",
                  "insert": { "mode": "child", "parentRef": "$classRef", "role": "member" }
                }
                """.trimIndent()
            )
        }

        val data = assertOkData(response)
        assertNoErrorProblems(data, response)
        assertEquals(
            listOf("count", "getCount", "increment"),
            data.getAsJsonArray("inserted").map { it.asJsonObject.get("name").asString }
        )

        readOnRepo {
            val clazz = resolveNodeRef(classRef)
            val members = clazz.children.filter { it.containmentLink?.name == "member" }
            assertEquals(listOf("count", "getCount", "increment"), members.map { it.name })
        }
    }

    @Test
    fun `hasUnresolvedJavaNames flags an unbound type and passes resolved code`() {
        // The console-mode imports hint keys on this check; the console itself is not available
        // headlessly, so the check runs on root-mode inserts.
        val toolset = MPSJavaMcpToolset()
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)
        for (code in listOf("class Resolved { String value; }", "class Unresolved { no.such.Type value; }")) {
            assertOkData(runTool(toolset) {
                it.mps_mcp_parse_java_and_insert(
                    """{"code":"$code","featureKind":"CLASS","insert":{"mode":"root","modelRef":"$javaModelRef"}}"""
                )
            })
        }
        readOnRepo {
            val roots = javaModel.rootNodes.associateBy { it.name }
            assertFalse(toolset.hasUnresolvedJavaNames(listOf(roots.getValue("Resolved"))))
            assertTrue(toolset.hasUnresolvedJavaNames(listOf(roots.getValue("Unresolved"))))
        }
    }

    @Test
    fun `child mode infers contextNodeRef from Classifier and ConceptBehavior parentRef`() {
        val toolset = MPSJavaMcpToolset()
        val javaModel = createJavaModel()
        val javaModelRef = modelRefOf(javaModel)
        val classRef = seedClassRoot(toolset, javaModelRef, "InferredContextHolder")

        val classResponse = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"public int compute() { return 7; }","featureKind":"METHOD",
                    "insert":{"mode":"child","parentRef":"$classRef","role":"member"}}"""
            )
        }
        val classEnvelope = JsonParser.parseString(classResponse).asJsonObject
        assertTrue("child mode on Classifier must infer contextNodeRef: $classResponse", classEnvelope.get("ok").asBoolean)
        val classDetails = classEnvelope.getAsJsonObject("details")
        assertEquals(listOf("contextNodeRef"), classDetails.getAsJsonArray("inferredParameters").map { it.asString })
        assertEquals(classRef, classDetails.get("contextNodeRef").asString)

        val behaviorRef = createConceptBehaviorRoot("InferredBehaviorConcept${System.nanoTime()}")
        val behaviorResponse = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"public String label() { return \"ok\"; }","featureKind":"METHOD",
                    "insert":{"mode":"child","parentRef":"$behaviorRef","role":"method"}}"""
            )
        }
        val behaviorEnvelope = JsonParser.parseString(behaviorResponse).asJsonObject
        assertTrue("child mode on ConceptBehavior must infer contextNodeRef: $behaviorResponse", behaviorEnvelope.get("ok").asBoolean)
        val behaviorDetails = behaviorEnvelope.getAsJsonObject("details")
        assertEquals(listOf("contextNodeRef"), behaviorDetails.getAsJsonArray("inferredParameters").map { it.asString })
        assertEquals(behaviorRef, behaviorDetails.get("contextNodeRef").asString)

        // Negative cases for child-mode contextNodeRef inference (D141):
        for (unsupportedKind in listOf("FIELD", "NESTED_CLASS")) {
            val unsupportedResp = JsonParser.parseString(
                runTool(toolset) {
                    it.mps_mcp_parse_java_and_insert(
                        """{"code":"int x;","featureKind":"$unsupportedKind",
                            "insert":{"mode":"child","parentRef":"$behaviorRef","role":"method"}}"""
                    )
                }
            ).asJsonObject
            assertFalse("ConceptBehavior + $unsupportedKind must fail: $unsupportedResp", unsupportedResp.get("ok").asBoolean)
            assertEquals("INVALID_REQUEST", unsupportedResp.get("code").asString)
            val err = unsupportedResp.get("error").asString
            assertTrue(
                "must report unsupported featureKind on ConceptBehavior rather than missing contextNodeRef: $err",
                err.contains("featureKind '$unsupportedKind' is not supported") && err.contains("ConceptBehavior only supports parsing METHOD/CLASS_CONTENT"),
            )
        }

        val methodRef = assertOkData(behaviorResponse).getAsJsonArray("inserted").first().asJsonObject.get("reference").asString
        val nonClassifierResp = JsonParser.parseString(
            runTool(toolset) {
                it.mps_mcp_parse_java_and_insert(
                    """{"code":"void inner() {}","featureKind":"METHOD",
                        "insert":{"mode":"child","parentRef":"$methodRef","role":"body"}}"""
                )
            }
        ).asJsonObject
        assertFalse("non-Classifier/non-ConceptBehavior parentRef must fail without contextNodeRef: $nonClassifierResp", nonClassifierResp.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", nonClassifierResp.get("code").asString)
        assertTrue(
            "must explain that contextNodeRef is required and name the resolved parent concept: $nonClassifierResp",
            nonClassifierResp.get("error").asString.contains("'contextNodeRef' is required") &&
                nonClassifierResp.get("error").asString.contains("ConceptMethodDeclaration"),
        )

        val missingParentResp = JsonParser.parseString(
            runTool(toolset) {
                it.mps_mcp_parse_java_and_insert(
                    """{"code":"void inner() {}","featureKind":"METHOD",
                        "insert":{"mode":"child","parentRef":"r:00000000-0000-0000-0000-000000000000(missing)/999","role":"member"}}"""
                )
            }
        ).asJsonObject
        assertFalse("unresolved parentRef must fail: $missingParentResp", missingParentResp.get("ok").asBoolean)
        assertEquals("NOT_FOUND", missingParentResp.get("code").asString)
    }

    /** Seeds an empty class root via root-mode insertion and returns its SNodeReference string. */
    private fun seedClassRoot(toolset: MPSJavaMcpToolset, modelRef: String, name: String): String {
        val seed = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"class $name {}","featureKind":"CLASS",
                    "insert":{"mode":"root","modelRef":"$modelRef"}}"""
            )
        }
        return assertOkData(seed).getAsJsonArray("inserted").first().asJsonObject.get("reference").asString
    }

    /** Appends a field named [fieldName] into the class's `member` role. */
    private fun seedFieldMember(toolset: MPSJavaMcpToolset, classRef: String, fieldName: String) {
        val seed = runTool(toolset) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"int $fieldName;","featureKind":"FIELD","contextNodeRef":"$classRef",
                    "insert":{"mode":"child","parentRef":"$classRef","role":"member"}}"""
            )
        }
        assertOkData(seed)
    }

    private fun createJavaModel(): SModel {
        val solution = createSolution()
        return createModel(solution, "${solution.moduleName}.code")
    }

    private fun createModelWithImportedExternalType(): Pair<SModel, SNode> {
        val targetSolution = createSolution()
        val targetModel = createModel(targetSolution, "mcp.external")
        val targetModelRef = modelRefOf(targetModel)
        val seedResponse = runTool(MPSJavaMcpToolset()) {
            it.mps_mcp_parse_java_and_insert(
                """{"code":"public class ExternalType { public static int VALUE = 42; public static int answer() { return 42; } }","featureKind":"CLASS",
                    "insert":{"mode":"root","modelRef":"$targetModelRef"}}"""
            )
        }
        assertOkData(seedResponse)
        val externalType = readOnRepo { targetModel.rootNodes.single() }

        val sourceModel = createJavaModel()
        executeCommand { ModelImports(sourceModel).addModelImport(targetModel.reference) }
        readOnRepo {
            val sourceModule = sourceModel.module as AbstractModule
            assertTrue(
                "fixture must expose the target through a model import only",
                sourceModule.moduleDescriptor!!.dependencies.none { it.moduleRef == targetSolution.moduleReference }
            )
            val repo = sourceModel.repository!!
            val directImports = ModelDependencyResolver(LanguageRegistry.getInstance(repo), repo).directImports(sourceModel)
            assertTrue("fixture model import must resolve in the repository", directImports.contains(targetModel))
        }
        return sourceModel to externalType
    }

    private fun descendantNamed(root: SNode, name: String): SNode {
        return SNodeOperations.getNodeDescendants(root, null, true, emptyArray()).single { it.name == name }
    }

    private fun assertReferences(root: SNode, target: SNode) {
        val referencesTarget = SNodeOperations.getNodeDescendants(root, null, true, emptyArray())
            .any { node -> node.references.any { it.targetNode == target } }
        assertTrue("expected ${root.name} to reference ${target.name}", referencesTarget)
    }

    private fun singleClassifierTarget(root: SNode): SNode {
        val classifierTypes = SNodeOperations.getNodeDescendants(root, null, true, emptyArray())
            .filter { it.concept.name == "ClassifierType" }
            .toList()
        assertEquals("expected one classifier type under ${root.name}", 1, classifierTypes.size)
        return checkNotNull(classifierTypes.single().references.single { it.link.name == "classifier" }.targetNode)
    }

    private fun assertNoErrorProblems(data: JsonObject, response: String) {
        val errors = data.getAsJsonArray("problems").filter {
            it.asJsonObject.get("severity").asString == "error"
        }
        assertTrue("insert must not report errors: $response", errors.isEmpty())
    }

    private fun assertOkData(response: String): JsonObject {
        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok=true envelope, got: $response", obj.get("ok").asBoolean)
        val data = obj.get("data")
        assertNotNull("ok envelope must carry data: $response", data)
        // The Java toolset wraps an inner JSON object as a string in `data`. Both shapes are
        // accepted here so this helper survives a future switch to add(JsonElement).
        return when {
            data.isJsonObject -> data.asJsonObject
            data.isJsonPrimitive -> JsonParser.parseString(data.asString).asJsonObject
            else -> error("unexpected data shape in $response")
        }
    }

    private fun usedLanguageNames(model: SModel): Set<String> =
        (model as SModelInternal).importedLanguageIds().map { it.qualifiedName }.toSet()
}
