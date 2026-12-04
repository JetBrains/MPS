// Integration tests for the console-scoped MCP toolset.
package jetbrains.mps.agents.mcp.tools.integration

import jetbrains.mps.agents.mcp.tools.*
import jetbrains.mps.agents.mcp.tools.common.*
import jetbrains.mps.agents.mcp.tools.migration.HeadlessMigrations

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import jetbrains.mps.make.IMakeService
import jetbrains.mps.make.MakeNotification
import jetbrains.mps.project.modules.LanguageProducer
import jetbrains.mps.smodel.DynamicReference
import jetbrains.mps.smodel.SModelInternal
import jetbrains.mps.smodel.language.ConceptRegistry
import jetbrains.mps.smodel.language.LanguageRegistry
import jetbrains.mps.smodel.runtime.CheckingNodeContext
import jetbrains.mps.smodel.runtime.base.BaseConstraintsDescriptor
import jetbrains.mps.smodel.runtime.base.BasePropertyConstraintsDescriptor
import jetbrains.mps.smodel.runtime.base.BaseReferenceConstraintsDescriptor
import jetbrains.mps.smodel.runtime.impl.BasicInitContext
import org.jetbrains.mps.openapi.language.SAbstractConcept
import org.jetbrains.mps.openapi.language.SConcept
import org.jetbrains.mps.openapi.model.SModel
import org.jetbrains.mps.openapi.model.SNode
import org.jetbrains.mps.openapi.persistence.PersistenceFacade
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.lang.reflect.Proxy
import java.util.concurrent.atomic.AtomicInteger
import java.util.logging.Level
import java.util.logging.LogRecord
import java.util.logging.Logger
import kotlinx.coroutines.runBlocking

/**
 * End-to-end integration tests for [MPSConsoleMcpToolset].
 *
 * Covers the tools the toolset exposes:
 *  - `mps_mcp_insert_console_command_from_json` — the pre-console input-validation guard
 *    (malformed JSON is rejected before the Console tool window is touched). The happy paths
 *    (inserting a Command, and wrapping one or more statements into a `{ … }` block command) need
 *    a live Console tool window and are exercised manually.
 *  - `mps_mcp_get_console_history` / `mps_mcp_recall_console_command` / `mps_mcp_run_console_command` —
 *    the console-unavailable branch (structured error, no crash, in the headless fixture). The happy
 *    paths (listing real history entries; recalling one into the input slot; executing the current
 *    command) need a live Console and are verified manually.
 *  - `mps_mcp_clear_console` — the console-unavailable branch and the binding of both parameters;
 *    clearing a real history is verified live.
 */
class MPSConsoleMcpToolsetIntegrationTest : McpIntegrationTestBase() {
    @Test
    fun `insert-console-command rejects malformed JSON before touching the console`() {
        // Malformed JSON is rejected in the pre-console parse guard, so this exercises the tool's
        // input contract without needing a live Console tool window in the test fixture. (The
        // happy paths — a single Command, or wrapping one/many statements into a block command —
        // require the running console and are verified manually.)
        val response = runTool(MPSConsoleMcpToolset()) {
            it.mps_mcp_insert_console_command_from_json(json = JsonOrText("{\"concept\":"))
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_JSON", obj.get("code").asString)
        val error = obj.get("error").asString
        assertTrue("expected the bracket diagnosis: $error", error.contains("unbalanced"))
        assertTrue("expected received length: $error", error.contains("received 11 chars (inline limit 4096)"))
    }

    @Test
    fun `get_console_history returns an error envelope when the console is unavailable`() {
        // The headless fixture never initializes the Console tool window, so this exercises the
        // console-resolution branch: it must return a structured error rather than crashing. The
        // happy path (a real history with command/response entries) is verified manually.
        val response = runTool(MPSConsoleMcpToolset()) {
            it.mps_mcp_get_console_history()
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope when the console is unavailable: $response", obj.get("ok").asBoolean)
    }

    @Test
    fun `run_console_command returns an error envelope when the console is unavailable`() {
        // The headless fixture never initializes the Console tool window, so this exercises the
        // console-resolution branch: it must return a structured error rather than running anything.
        // The happy path (executing a present command) and the empty-input guard are verified
        // manually against a running Console.
        val response = runTool(MPSConsoleMcpToolset()) {
            it.mps_mcp_run_console_command()
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope when the console is unavailable: $response", obj.get("ok").asBoolean)
    }

    @Test
    fun `clear_console returns an error envelope when the console is unavailable`() {
        // The headless fixture never initializes the Console tool window; the happy path (history
        // removed, input kept or cleared) is verified live in mcp-verification-scenario-console-imports.md.
        val response = runTool(MPSConsoleMcpToolset()) {
            it.mps_mcp_clear_console()
        }
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope when the console is unavailable: $response", obj.get("ok").asBoolean)
    }

    @Test
    fun `insert-console-command rejects an empty JSON array before touching the console`() {
        val response = runTool(MPSConsoleMcpToolset()) {
            it.mps_mcp_insert_console_command_from_json(json = JsonOrText("[]"))
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_JSON", obj.get("code").asString)
        assertTrue("error should explain the empty array: $response", obj.get("error").asString.contains("empty"))
    }

    @Test
    fun `insert-console-command rejects non-object array elements before touching the console`() {
        val response = runTool(MPSConsoleMcpToolset()) {
            it.mps_mcp_insert_console_command_from_json(json = JsonOrText("[1]"))
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_JSON", obj.get("code").asString)
        assertTrue("error should point at the invalid element: $response", obj.get("error").asString.contains("[0]"))
    }

    /**
     * `mps_mcp_get_project_structure` returns its payload inline when small and as a temp-file
     * path when it exceeds `maxInlineBytes`; the base helper accepts both shapes.
     */
    private fun readJsonObjectFromOkPath(response: String): JsonObject = payloadObjectFromOkData(response)

    // ── D43: missing-required-parameter rejections through the real bridge ────────────────
    // These go through callThroughBridge, not runTool: only the bridge's own argument binding
    // can observe a wrong-key spelling being silently dropped before the tool body runs.

    @Test
    fun `insert_console_command_from_json names json when the caller sent blueprint`() {
        val response = callThroughBridge(
            MPSConsoleMcpToolset(), "mps_mcp_insert_console_command_from_json",
            mapOf("blueprint" to kotlinx.serialization.json.JsonPrimitive("""{"concept":"jetbrains.mps.console.base.structure.BLExpression"}""")),
        )
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertEquals(listOf("json"), obj.getAsJsonObject("details").getAsJsonArray("missingParameters").map { it.asString })
        val error = obj.get("error").asString
        assertTrue(
            "must name the key and the dropped spelling: $error",
            error.startsWith("json is required.") && error.contains("'blueprint'"),
        )
    }

    @Test
    fun `recall_console_command names historyNodeReference when the caller sent nodeReference`() {
        val response = callThroughBridge(
            MPSConsoleMcpToolset(), "mps_mcp_recall_console_command",
            mapOf("nodeReference" to kotlinx.serialization.json.JsonPrimitive("r:does-not-exist/0")),
        )
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", obj.get("code").asString)
        assertEquals(listOf("historyNodeReference"), obj.getAsJsonObject("details").getAsJsonArray("missingParameters").map { it.asString })
        val error = obj.get("error").asString
        assertTrue(
            "must name the key and the dropped spelling: $error",
            error.startsWith("historyNodeReference is required.") && error.contains("'nodeReference'"),
        )
    }

    @Test
    fun `recall_console_command reaches the console-unavailable branch once retried with the correct key`() {
        val response = callThroughBridge(
            MPSConsoleMcpToolset(), "mps_mcp_recall_console_command",
            mapOf("historyNodeReference" to kotlinx.serialization.json.JsonPrimitive("r:does-not-exist/0")),
        )
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope when the console is unavailable: $response", obj.get("ok").asBoolean)
        assertFalse("must not be the missing-parameter rejection anymore", obj.get("code")?.asString == "INVALID_REQUEST" &&
            obj.get("error").asString.startsWith("historyNodeReference is required."))
    }

    @Test
    fun `clear_console binds clearInput and dryRun through the bridge`() {
        val properties = publishedInputSchema(MPSConsoleMcpToolset(), "mps_mcp_clear_console").propertiesSchema
        assertTrue("both parameters must be published: ${properties.keys}", properties.keys.containsAll(listOf("clearInput", "dryRun")))
        val response = callThroughBridge(
            MPSConsoleMcpToolset(), "mps_mcp_clear_console",
            mapOf(
                "clearInput" to kotlinx.serialization.json.JsonPrimitive(true),
                "dryRun" to kotlinx.serialization.json.JsonPrimitive(true),
            ),
        )
        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected the console-unavailable envelope: $response", obj.get("ok").asBoolean)
        assertEquals("a binding rejection is not the console-unavailable branch: $response", "NOT_FOUND", obj.get("code").asString)
    }

    /**
     * Headless `McpToolsIntegrationTestSuite` does not deploy the optional `jetbrains.mps.console`
     * plugin, so we substitute `jetbrains.mps.baseLanguage.structure.Classifier` as the command
     * superconcept (`ClassConcept` stands in for a console `Command`, `InstanceInitializer` wraps
     * statements inside a `ClassConcept`).
     */
    private fun baseLanguageConcept(simpleName: String): SAbstractConcept = readOnRepo {
        LanguageRegistry.getInstance(myProject.repository)
            .getLanguage("jetbrains.mps.baseLanguage")!!
            .concepts
            .single { it.name == simpleName }
    }

    private fun wrapStatementsInClassInitializer(statements: List<JsonObject>): JsonObject {
        val statementNodes = JsonArray().apply { statements.forEach { add(it) } }
        val statementList = JsonObject().apply {
            addProperty("concept", "jetbrains.mps.baseLanguage.structure.StatementList")
            add("children", JsonArray().apply {
                add(JsonObject().apply {
                    addProperty("role", "statement")
                    add("nodes", statementNodes)
                })
            })
        }
        val initializer = JsonObject().apply {
            addProperty("concept", "jetbrains.mps.baseLanguage.structure.InstanceInitializer")
            add("children", JsonArray().apply {
                add(JsonObject().apply {
                    addProperty("role", "statementList")
                    add("nodes", JsonArray().apply { add(statementList) })
                })
            })
        }
        return JsonObject().apply {
            addProperty("concept", "jetbrains.mps.baseLanguage.structure.ClassConcept")
            add("children", JsonArray().apply {
                add(JsonObject().apply {
                    addProperty("role", "member")
                    add("nodes", JsonArray().apply { add(initializer) })
                })
            })
        }
    }

    @Test
    fun `resolveBlueprintConcept classifies Commands, narrows unique Statement collisions, and leaves Command or multi-Statement collisions unresolved`() {
        val consoleToolset = MPSConsoleMcpToolset()
        val modelToolset = MPSModelMcpToolset()
        val fakeCommandConcept = baseLanguageConcept("Classifier")
        val solution = createSolution()
        val scratchModel = createModel(solution, "${solution.moduleName}.consoleprobe")
        val scratchModelRef = modelRefOf(scratchModel)
        for (lang in listOf("jetbrains.mps.baseLanguage", readOnRepo { language.moduleName!! })) {
            assertTrue(
                JsonParser.parseString(
                    runTool(modelToolset) { it.mps_mcp_model_used_language(scratchModelRef, lang, "language", "ADD") }
                ).asJsonObject.get("ok").asBoolean
            )
        }

        // 1. Single Command passthrough by short name and FQN.
        readOnRepo {
            val byShort = consoleToolset.resolveBlueprintConcept(
                scratchModel,
                JsonParser.parseString("""{"concept":"ClassConcept"}""").asJsonObject,
                fakeCommandConcept,
            )
            assertEquals("jetbrains.mps.baseLanguage.structure.ClassConcept", byShort?.let { "${it.language.qualifiedName}.structure.${it.name}" })
            val byFqn = consoleToolset.resolveBlueprintConcept(
                scratchModel,
                JsonParser.parseString("""{"concept":"jetbrains.mps.baseLanguage.structure.ClassConcept"}""").asJsonObject,
                fakeCommandConcept,
            )
            assertEquals("jetbrains.mps.baseLanguage.structure.ClassConcept", byFqn?.let { "${it.language.qualifiedName}.structure.${it.name}" })
        }

        // 2. Colliding short name where neither candidate is a Command and exactly one is a baseLanguage Statement:
        //    add a non-Statement, non-Command concept named ReturnStatement in the fixture language.
        expectOk(runTool {
            it.mps_mcp_alter_structure(
                MPSStructureAlterOperation.CREATE_CONCEPTS,
                """{ "structureModelRef": "$structureModelRef", "conceptsJson": [ { "name": "ReturnStatement" } ] }""",
            )
        })
        readOnRepo {
            val narrowed = consoleToolset.resolveBlueprintConcept(
                scratchModel,
                JsonParser.parseString("""{"concept":"ReturnStatement"}""").asJsonObject,
                fakeCommandConcept,
            )
            assertEquals(
                "must narrow colliding non-Command ReturnStatement to the unique baseLanguage Statement",
                "jetbrains.mps.baseLanguage.structure.ReturnStatement",
                narrowed?.let { "${it.language.qualifiedName}.structure.${it.name}" },
            )
        }

        // 3. Colliding short name involving a Command (ClassConcept): resolveBlueprintConcept returns null so
        //    instantiateConsoleCommand rejects the ambiguous short name with both candidates.
        expectOk(runTool {
            it.mps_mcp_alter_structure(
                MPSStructureAlterOperation.CREATE_CONCEPTS,
                """{ "structureModelRef": "$structureModelRef", "conceptsJson": [ { "name": "ClassConcept" } ] }""",
            )
        })
        readOnRepo {
            val collidingCmd = consoleToolset.resolveBlueprintConcept(
                scratchModel,
                JsonParser.parseString("""{"concept":"ClassConcept"}""").asJsonObject,
                fakeCommandConcept,
            )
            assertEquals("Command collision must not be narrowed", null, collidingCmd)
        }
        var cmdCollisionErr: String? = null
        executeCommand {
            val res = consoleToolset.instantiateConsoleCommand(
                listOf(JsonParser.parseString("""{"concept":"ClassConcept"}""").asJsonObject),
                scratchModel,
                myProject,
                dryRun = false,
                warnings = mutableListOf(),
                commandConcept = fakeCommandConcept,
                wrapStatements = ::wrapStatementsInClassInitializer,
            )
            assertTrue("expected Err on colliding ClassConcept", res is MPSConsoleMcpToolset.ConsoleCommandInstantiation.Err)
            cmdCollisionErr = (res as MPSConsoleMcpToolset.ConsoleCommandInstantiation.Err).errJson
        }
        val cmdErrObj = JsonParser.parseString(cmdCollisionErr!!).asJsonObject
        assertEquals("INVALID_REQUEST", cmdErrObj.get("code").asString)
        val candidates = cmdErrObj.getAsJsonObject("details").getAsJsonArray("candidates").map { it.asString }
        assertTrue(candidates.toString(), "jetbrains.mps.baseLanguage.structure.ClassConcept" in candidates)
        assertTrue(candidates.toString(), candidates.any { it.endsWith(".structure.ClassConcept") && !it.startsWith("jetbrains.mps.baseLanguage.") })

        // 4. Multi-Statement collision: build a second language declaring ReturnStatement extends baseLanguage.Statement -> returns null.
        val secondLangName = "test.lang2_${System.nanoTime()}"
        val secondLangDir = createDirInProject(secondLangName)
        var secondStructRef = ""
        executeCommand {
            val secondLang = LanguageProducer(myProject).withGenerator(false).create(secondLangName, secondLangDir)
            val secondStruct = secondLang.models.single { it.name.longName.endsWith(".structure") }
            secondStructRef = PersistenceFacade.getInstance().asString(secondStruct.reference)
        }
        expectOk(runTool {
            it.mps_mcp_alter_structure(
                MPSStructureAlterOperation.CREATE_CONCEPTS,
                """{ "structureModelRef": "$secondStructRef", "make": true, "conceptsJson": [ { "name": "ReturnStatement", "extends": "jetbrains.mps.baseLanguage.structure.Statement" } ] }""",
            )
        })
        assertTrue(
            JsonParser.parseString(
                runTool(modelToolset) { it.mps_mcp_model_used_language(scratchModelRef, secondLangName, "language", "ADD") }
            ).asJsonObject.get("ok").asBoolean
        )
        readOnRepo {
            val multiStmt = consoleToolset.resolveBlueprintConcept(
                scratchModel,
                JsonParser.parseString("""{"concept":"ReturnStatement"}""").asJsonObject,
                fakeCommandConcept,
            )
            assertEquals("multi-Statement collision must not pick arbitrarily", null, multiStmt)
        }
    }

    @Test
    fun `instantiateConsoleCommand undoes auto-imported languages when nested blueprint fails`() {
        val consoleToolset = MPSConsoleMcpToolset()
        val fakeCommandConcept = baseLanguageConcept("Classifier")
        val solution = createSolution()
        val scratchModel = createModel(solution, "${solution.moduleName}.consoleleak")
        val beforeLangs = readOnRepo {
            (scratchModel as SModelInternal).importedLanguageIds().map { it.qualifiedName }.toSet()
        }
        assertFalse("precondition: baseLanguage is not imported yet", "jetbrains.mps.baseLanguage" in beforeLangs)
        assertFalse("precondition: closures is not imported yet", "jetbrains.mps.baseLanguage.closures" in beforeLangs)

        // Outer ReturnStatement (wrapped in ClassConcept/InstanceInitializer) auto-imports baseLanguage,
        // and nested ClosureLiteral auto-imports closures before failing on noSuchProp: both imports must roll back.
        var errJson: String? = null
        executeCommand {
            val res = consoleToolset.instantiateConsoleCommand(
                listOf(
                    JsonParser.parseString(
                        """{"concept":"jetbrains.mps.baseLanguage.structure.ReturnStatement","children":[{"role":"expression","nodes":[{"concept":"jetbrains.mps.baseLanguage.closures.structure.ClosureLiteral","properties":[{"name":"noSuchProp","value":"x"}]}]}]}"""
                    ).asJsonObject
                ),
                scratchModel,
                myProject,
                dryRun = false,
                warnings = mutableListOf(),
                commandConcept = fakeCommandConcept,
                wrapStatements = ::wrapStatementsInClassInitializer,
            )
            assertTrue("expected Err on invalid nested child", res is MPSConsoleMcpToolset.ConsoleCommandInstantiation.Err)
            errJson = (res as MPSConsoleMcpToolset.ConsoleCommandInstantiation.Err).errJson
        }
        val errObj = JsonParser.parseString(errJson!!).asJsonObject
        assertEquals("INVALID_REQUEST", errObj.get("code").asString)
        assertTrue(errObj.toString(), errObj.get("error").asString.contains("Unknown property 'noSuchProp'"))
        val afterLangs = readOnRepo {
            (scratchModel as SModelInternal).importedLanguageIds().map { it.qualifiedName }.toSet()
        }
        assertEquals("failed console blueprint must undo all auto-imported languages", beforeLangs, afterLangs)
    }

    // ── W3: run_console_command reports what the console did, not only that it was triggered ──────────

    private val makeServiceStub: IMakeService =
        Proxy.newProxyInstance(IMakeService::class.java.classLoader, arrayOf(IMakeService::class.java)) { _, _, _ -> null } as IMakeService

    private fun notify(watch: MPSConsoleMcpToolset.ConsoleRunWatch, kind: MakeNotification.Kind, project: jetbrains.mps.project.Project = myProject) =
        watch.handleNotification(MakeNotification(project, makeServiceStub, kind))

    private fun awaitRun(toolset: MPSConsoleMcpToolset, watch: MPSConsoleMcpToolset.ConsoleRunWatch, edtCame: Boolean = true) = runBlocking {
        toolset.awaitConsoleRun(watch, waitMs = 600, graceMs = 50, pollMs = 10) { edtCame }
    }

    private fun scratchWatch(
        suffix: String,
        onRelease: (MPSConsoleMcpToolset.ConsoleRunWatch) -> Unit = {},
        isHistoryEntry: (org.jetbrains.mps.openapi.model.SNode) -> Boolean,
    ): MPSConsoleMcpToolset.ConsoleRunWatch {
        val solution = createSolution()
        val model = createModel(solution, "${solution.moduleName}.$suffix")
        return MPSConsoleMcpToolset.ConsoleRunWatch(myProject, model, null, isHistoryEntry, onRelease = onRelease)
    }

    /** Adds a root, then a child under it: a history-entry predicate sees only the child. */
    private fun addRootThenChild(watch: MPSConsoleMcpToolset.ConsoleRunWatch) {
        val classConcept = baseLanguageConcept("ClassConcept") as SConcept
        val member = classConcept.containmentLinks.single { it.name == "member" }
        executeCommand {
            val root = watch.consoleModel.createNode(classConcept)
            watch.consoleModel.addRootNode(root)
            root.addChild(member, watch.consoleModel.createNode(baseLanguageConcept("FieldDeclaration") as SConcept))
        }
    }

    private fun waitFor(timeoutMs: Long = 5_000, condition: () -> Boolean): Boolean {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (condition()) return true
            Thread.sleep(10)
        }
        return condition()
    }

    @Test
    fun `the reaper releases a run once its command reached the history, and onRelease runs once`() {
        val releases = AtomicInteger()
        val watch = scratchWatch("reaphistory", onRelease = { releases.incrementAndGet() }) { true }
        watch.attach()
        try {
            watch.startReaper(graceMs = 50, maxMs = 60_000, periodMs = 10)
            addRootThenChild(watch)
            assertTrue("a history entry must release the run", waitFor { watch.isReleased })
            watch.release()
            assertEquals("onRelease must run exactly once", 1, releases.get())
        } finally {
            watch.release()
        }
    }

    @Test
    fun `the reaper releases a run after the make it saw has finished and the grace passed`() {
        val watch = scratchWatch("reapmake") { false }
        watch.attach()
        try {
            watch.startReaper(graceMs = 50, maxMs = 60_000, periodMs = 10)
            notify(watch, MakeNotification.Kind.SESSION_OPENED)
            notify(watch, MakeNotification.Kind.SCRIPT_ABOUT_TO_START)
            notify(watch, MakeNotification.Kind.SESSION_CLOSED)
            Thread.sleep(200)
            assertFalse("a make whose script has not finished keeps the run", watch.isReleased)
            notify(watch, MakeNotification.Kind.SCRIPT_FINISHED)
            assertTrue("a finished make without a history entry must release the run", waitFor { watch.isReleased })
        } finally {
            watch.release()
        }
    }

    @Test
    fun `the reaper releases a run after maxMs, but not while the make that opened with it is open`() {
        val idle = scratchWatch("reapidle") { false }
        idle.attach()
        val making = scratchWatch("reapopen") { false }
        making.attach()
        try {
            idle.startReaper(graceMs = 50, maxMs = 300, periodMs = 10)
            // A larger grace, so the session opened just after the start counts as the run's own.
            making.startReaper(graceMs = 500, maxMs = 300, periodMs = 10)
            notify(making, MakeNotification.Kind.SESSION_OPENED)
            assertTrue("a run with nothing happening must be released after maxMs", waitFor { idle.isReleased })
            Thread.sleep(400)
            assertFalse("the make that opened with the run keeps it past maxMs", making.isReleased)
            notify(making, MakeNotification.Kind.SESSION_CLOSED)
            assertTrue(waitFor { making.isReleased })
        } finally {
            idle.release()
            making.release()
        }
    }

    @Test
    fun `the registry refuses while a run is in flight and frees it once the entry is in the history`() {
        val registry = MPSConsoleMcpToolset.ConsoleRunRegistry()
        val first = scratchWatch("registryfirst", onRelease = registry::remove) { true }
        val second = scratchWatch("registrysecond", onRelease = registry::remove) { true }
        try {
            first.attach()
            registry.register(first)
            assertSame(first, registry.inFlight(myProject))
            second.attach()
            registry.register(second)
            assertTrue("a newer run replaces and releases the older one", first.isReleased)
            assertSame(second, registry.inFlight(myProject))
            addRootThenChild(second)
            assertNull("a run whose command reached the history no longer blocks", registry.inFlight(myProject))
            assertTrue(second.isReleased)
        } finally {
            first.release()
            second.release()
        }
    }

    @Test
    fun `awaitConsoleRun reports a failed make only for a session it saw open and finish`() {
        val toolset = MPSConsoleMcpToolset()
        val watch = scratchWatch("consolerun") { false }
        watch.attach()
        try {
            assertEquals(MPSConsoleMcpToolset.ConsoleRunOutcome.PENDING, awaitRun(toolset, watch))

            // A close of a session the watch did not see open (opened before the run) proves nothing.
            notify(watch, MakeNotification.Kind.SESSION_CLOSED)
            assertEquals(MPSConsoleMcpToolset.ConsoleRunOutcome.PENDING, awaitRun(toolset, watch))

            // Seen open, closed, but its script has not finished: the make is not over.
            notify(watch, MakeNotification.Kind.SESSION_OPENED)
            notify(watch, MakeNotification.Kind.SCRIPT_ABOUT_TO_START)
            notify(watch, MakeNotification.Kind.SESSION_CLOSED)
            assertEquals(null, watch.makeSettledAt)
            assertEquals(MPSConsoleMcpToolset.ConsoleRunOutcome.PENDING, awaitRun(toolset, watch))

            // Script finished too, the EDT came, no history entry: the console dropped the command.
            notify(watch, MakeNotification.Kind.SCRIPT_FINISHED)
            assertEquals(MPSConsoleMcpToolset.ConsoleRunOutcome.MAKE_FAILED, awaitRun(toolset, watch))
            // ... unless the EDT never came, which leaves the outcome open.
            assertEquals(MPSConsoleMcpToolset.ConsoleRunOutcome.PENDING, awaitRun(toolset, watch, edtCame = false))

            // A new session opening resets the finished one.
            notify(watch, MakeNotification.Kind.SESSION_OPENED)
            assertEquals(null, watch.makeSettledAt)
            assertEquals(MPSConsoleMcpToolset.ConsoleRunOutcome.PENDING, awaitRun(toolset, watch))
        } finally {
            watch.release()
        }
    }

    @Test
    fun `awaitConsoleRun counts dumb mode only before the first make session`() {
        val toolset = MPSConsoleMcpToolset()
        val solution = createSolution()
        val dumbAtStart = MPSConsoleMcpToolset.ConsoleRunWatch(
            myProject, createModel(solution, "${solution.moduleName}.consoledumb"), null, { false }, isDumb = { true })
        val dumbAfterMake = MPSConsoleMcpToolset.ConsoleRunWatch(
            myProject, createModel(solution, "${solution.moduleName}.consolereindex"), null, { false }, isDumb = { true })
        dumbAtStart.attach()
        dumbAfterMake.attach()
        try {
            // Indexing when the run starts: the session seen may be another caller's, so no hard failure.
            dumbAtStart.sampleDumbMode()
            notify(dumbAtStart, MakeNotification.Kind.SESSION_OPENED)
            notify(dumbAtStart, MakeNotification.Kind.SESSION_CLOSED)
            assertEquals(MPSConsoleMcpToolset.ConsoleRunOutcome.PENDING, awaitRun(toolset, dumbAtStart))
            assertTrue(dumbAtStart.dumbSeen)

            // Re-indexing after the console's own make does not hide its failure.
            notify(dumbAfterMake, MakeNotification.Kind.SESSION_OPENED)
            notify(dumbAfterMake, MakeNotification.Kind.SESSION_CLOSED)
            assertEquals(MPSConsoleMcpToolset.ConsoleRunOutcome.MAKE_FAILED, awaitRun(toolset, dumbAfterMake))
            assertFalse(dumbAfterMake.dumbSeen)
        } finally {
            dumbAtStart.release()
            dumbAfterMake.release()
        }
    }

    @Test
    fun `ConsoleRunWatch ignores another project's make sessions`() {
        val other = mcpEnvironment.createEmptyProject() as jetbrains.mps.project.MPSProject
        val watch = scratchWatch("consoleother") { false }
        watch.attach()
        try {
            notify(watch, MakeNotification.Kind.SESSION_OPENED, project = other)
            notify(watch, MakeNotification.Kind.SESSION_CLOSED, project = other)
            assertFalse("another project's session must not count", watch.makeSessionSeen)
            assertEquals(null, watch.makeSettledAt)
            notify(watch, MakeNotification.Kind.SESSION_OPENED)
            notify(watch, MakeNotification.Kind.SESSION_CLOSED)
            assertTrue(watch.makeSessionSeen)
            assertTrue(watch.makeSettledAt != null)
        } finally {
            watch.release()
            mcpEnvironment.closeProject(other)
        }
    }

    @Test
    fun `ConsoleRunWatch sees a history entry child but not a root, and stops at release`() {
        val toolset = MPSConsoleMcpToolset()
        val classConcept = baseLanguageConcept("ClassConcept") as SConcept
        val member = classConcept.containmentLinks.single { it.name == "member" }
        val watch = scratchWatch("consolehistory") { true }
        watch.attach()
        try {
            executeCommand { watch.consoleModel.addRootNode(watch.consoleModel.createNode(classConcept)) }
            assertFalse("a root must not count as a history entry", watch.historyEntryAdded)
            executeCommand {
                watch.consoleModel.rootNodes.single()
                    .addChild(member, watch.consoleModel.createNode(baseLanguageConcept("FieldDeclaration") as SConcept))
            }
            assertTrue("the model listener must see the history entry", watch.historyEntryAdded)
            assertEquals(MPSConsoleMcpToolset.ConsoleRunOutcome.IN_HISTORY, awaitRun(toolset, watch, edtCame = false))
        } finally {
            watch.release()
        }
        assertTrue(watch.isReleased)
    }

    @Test
    fun `ConsoleRunWatch collects ModuleMaker records only while a session it saw open is open`() {
        val logger = Logger.getLogger("jetbrains.mps.make.ModuleMaker")
        val savedLevel = logger.level
        logger.level = Level.ALL
        val watch = scratchWatch("consolelog") { false }
        try {
            watch.attach()
            logger.log(LogRecord(Level.WARNING, "before the session"))
            notify(watch, MakeNotification.Kind.SESSION_OPENED)
            logger.log(LogRecord(Level.INFO, "Compiling Java"))
            logger.log(LogRecord(Level.WARNING, "illegal start of expression (Main.java:12)"))
            notify(watch, MakeNotification.Kind.SESSION_CLOSED)
            logger.log(LogRecord(Level.WARNING, "after the session"))
            assertEquals(listOf("WARNING: illegal start of expression (Main.java:12)"), watch.compilerMessages)
            assertFalse("a WARNING is no compile error", watch.compilerErrorSeen)
            watch.release()
            assertFalse("release must remove the log handler", logger.handlers.any { it.javaClass.enclosingClass == MPSConsoleMcpToolset.ConsoleRunWatch::class.java })
        } finally {
            watch.release()
            logger.level = savedLevel
        }
    }

    @Test
    fun `makeBusyReason names an MCP make or a migration APPLY`() {
        val toolset = MPSConsoleMcpToolset()
        assertEquals(null, toolset.makeBusyReason(null))
        try {
            HeadlessMigrations.mcpMakeRunning.set(true)
            assertEquals("Another make session is already active", toolset.makeBusyReason(null))
            HeadlessMigrations.mcpMakeRunning.set(false)
            HeadlessMigrations.applyRunning.set(true)
            assertEquals("a run_migrations APPLY is running", toolset.makeBusyReason(null))
        } finally {
            HeadlessMigrations.mcpMakeRunning.set(false)
            HeadlessMigrations.applyRunning.set(false)
        }
    }

    /**
     * The insert tool's reference step on a console-shaped command (statements wrapped as for a `{ … }` block;
     * the headless fixture has no Console, so `ClassConcept` stands in for the command and a scratch model for
     * the console model). Not covered: the Console's own `insertCommand` / `addNodeImports` and the envelope.
     */
    private class InsertedCommand(
        val info: JsonObject,
        val warning: String?,
        val resolvedTargetName: String?,
        val dynamicBefore: Boolean,
        val dynamicAfter: Boolean,
    )

    private fun insertedLocalVariableCommand(targetName: String): InsertedCommand {
        val consoleToolset = MPSConsoleMcpToolset()
        val solution = createSolution()
        val scratchModel = createModel(solution, "${solution.moduleName}.consolerefs")
        val statements = listOf(
            JsonParser.parseString(
                """{"concept":"jetbrains.mps.baseLanguage.structure.LocalVariableDeclarationStatement","children":[{"role":"localVariableDeclaration","nodes":[{"concept":"jetbrains.mps.baseLanguage.structure.LocalVariableDeclaration","properties":[{"name":"name","value":"answer"}],"children":[{"role":"type","nodes":[{"concept":"jetbrains.mps.baseLanguage.structure.IntegerType"}]}]}]}]}"""
            ).asJsonObject,
            JsonParser.parseString(
                """{"concept":"jetbrains.mps.baseLanguage.structure.ExpressionStatement","children":[{"role":"expression","nodes":[{"concept":"jetbrains.mps.baseLanguage.structure.VariableReference","references":[{"role":"variableDeclaration","target":"$targetName"}]}]}]}"""
            ).asJsonObject,
        )
        var result: InsertedCommand? = null
        executeCommand {
            val res = consoleToolset.instantiateConsoleCommand(
                statements, scratchModel, myProject, dryRun = false, warnings = mutableListOf(),
                commandConcept = baseLanguageConcept("Classifier"),
                wrapStatements = ::wrapStatementsInClassInitializer,
            )
            assertTrue("instantiation failed: ${(res as? MPSConsoleMcpToolset.ConsoleCommandInstantiation.Err)?.errJson}", res is MPSConsoleMcpToolset.ConsoleCommandInstantiation.Ok)
            val command = (res as MPSConsoleMcpToolset.ConsoleCommandInstantiation.Ok).command
            scratchModel.addRootNode(command)
            val variableReference = org.jetbrains.mps.openapi.model.SNodeUtil.getDescendants(command).toList()
                .single { it.concept.name == "VariableReference" }
            val dynamicBefore = variableReference.references.single() is DynamicReference
            val (info, warning) = consoleToolset.insertedConsoleCommandInfo(myProject, command)
            val reference = variableReference.references.single()
            result = InsertedCommand(info, warning, reference.targetNode?.name, dynamicBefore, reference is DynamicReference)
        }
        return result!!
    }

    @Test
    fun `an inserted console command resolves a by-name reference in its role's scope`() {
        // A by-name target is stored as a dynamic reference. Its scope already finds "answer", so it counts as
        // resolved before the fix pass and `fixed` stays 0; the fix pass makes it a static reference to the target.
        val inserted = insertedLocalVariableCommand("answer")
        assertEquals(inserted.info.toString(), 0, inserted.info.getAsJsonObject("fixReferences").get("stillBroken").asInt)
        assertEquals("answer", inserted.resolvedTargetName)
        assertTrue("precondition: the by-name target starts as a dynamic reference", inserted.dynamicBefore)
        assertFalse("the fix pass must make the reference static", inserted.dynamicAfter)
        assertEquals(null, inserted.warning)
    }

    @Test
    fun `an inserted console command reports a by-name reference that resolves nowhere`() {
        val inserted = insertedLocalVariableCommand("noSuchVariable")
        assertEquals(inserted.info.toString(), 1, inserted.info.getAsJsonObject("fixReferences").get("stillBroken").asInt)
        assertEquals(null, inserted.resolvedTargetName)
        assertTrue("expected the unresolved-reference warning: ${inserted.warning}", inserted.warning?.contains("do not resolve") == true)
    }

    // ── runConstraintHandlers (D210) ──────────────────────────────────────

    /**
     * A built probe language whose `ProbeCommand` stands in for the console command, as `ClassConcept` does
     * above, in a scratch model that holds a `ProbeTarget` named `TargetA`. Its `ref` handler copies the new
     * target's name into `label` and records it in [refEvents]; its `code` validator refuses values that
     * start with "bad".
     */
    private inner class ConsoleProbeFixture {
        val refEvents = mutableListOf<String?>()
        /** The command's `label` as the reveal step saw it, one entry per real insert. */
        val labelsAtReveal = mutableListOf<String?>()
        val commandFqn: String
        val commandConcept: SConcept
        val scratchModel: SModel

        init {
            val created = expectOk(runTool {
                it.mps_mcp_alter_structure(
                    MPSStructureAlterOperation.CREATE_CONCEPTS,
                    """{
                        "structureModelRef": "$structureModelRef",
                        "make": true,
                        "conceptsJson": [
                            { "name": "ProbeTarget", "rootable": true, "implements": "jetbrains.mps.lang.core.structure.INamedConcept" },
                            { "name": "ProbeCommand", "rootable": true,
                              "properties": [ { "name": "label", "type": "string" }, { "name": "code", "type": "string" } ],
                              "references": [ { "role": "ref", "target": "ProbeTarget", "optional": true } ] }
                        ]
                    }""",
                )
            })
            assertEquals("probe language must build cleanly: $created", "success", created.get("makeStatus").asString)
            commandFqn = "${language.moduleName}.structure.ProbeCommand"
            commandConcept = deployedConcept("ProbeCommand")
            val solution = createSolution()
            scratchModel = createModel(solution, "${solution.moduleName}.consoleprobe")
            expectOk(runTool(MPSRootNodeMcpToolset()) {
                it.mps_mcp_insert_root_node_from_json(
                    modelRefOf(scratchModel),
                    JsonOrText("""{ "concept": "${language.moduleName}.structure.ProbeTarget", "properties": [{ "name": "name", "value": "TargetA" }] }"""),
                )
            })
        }

        fun <R> withProbeConstraints(block: () -> R): R {
            val label = commandConcept.properties.single { it.name == "label" }
            val code = commandConcept.properties.single { it.name == "code" }
            val ref = commandConcept.referenceLinks.single { it.name == "ref" }
            val registry = ConceptRegistry.getInstance().constraintsRegistry
            val descriptor = object : BaseConstraintsDescriptor(commandConcept, BasicInitContext(registry)) {
                init {
                    record(object : BaseReferenceConstraintsDescriptor(ref, this, false, true) {
                        override fun validate(referenceNode: SNode, oldReferentNode: SNode?, newReferentNode: SNode?): Boolean = true
                        override fun onReferenceSet(referenceNode: SNode, oldReferentNode: SNode?, newReferentNode: SNode?) {
                            refEvents += newReferentNode?.name
                            referenceNode.setProperty(label, "copied:${newReferentNode?.name}")
                        }
                    })
                    record(object : BasePropertyConstraintsDescriptor(code, this, false, false, true) {
                        override fun validateValue(node: SNode, value: Any?, checkingNodeContext: CheckingNodeContext?): Boolean =
                            (value as? String)?.startsWith("bad") != true
                    })
                }
            }
            return withConstraintsDescriptors(commandConcept to descriptor, block = block)
        }

        /**
         * Runs the insert tool's body, [MPSConsoleMcpToolset.insertConsoleCommandFromBlueprints], on [blueprint]
         * with the scratch model standing in for the console model (attached as a root instead of through the
         * console tab), and a reveal step that records the `label` and adds a warning. Returns the envelope.
         */
        fun insertEnvelope(blueprint: String, runConstraintHandlers: Boolean, dryRun: Boolean = false): JsonObject {
            var response: String? = null
            executeCommand {
                response = MPSConsoleMcpToolset().insertConsoleCommandFromBlueprints(
                    myProject, scratchModel, listOf(JsonParser.parseString(blueprint).asJsonObject), dryRun, runConstraintHandlers,
                    commandConcept = commandConcept, attach = { scratchModel.addRootNode(it) },
                    reveal = { command ->
                        labelsAtReveal += command.getPropertyByName("label")
                        listOf("probe reveal ran")
                    },
                )
            }
            val envelope = JsonParser.parseString(response!!).asJsonObject
            assertTrue("expected ok envelope: $response", envelope.get("ok").asBoolean)
            return envelope
        }

        /** [insertEnvelope], then the warnings and the inserted command's `label`, `code` and `ref` target name. */
        fun insert(blueprint: String, runConstraintHandlers: Boolean): ConsoleProbeResult {
            val envelope = insertEnvelope(blueprint, runConstraintHandlers)
            val info = envelope.getAsJsonObject("data")
            val warnings = envelope.getAsJsonArray("warnings")?.map { it.asString } ?: emptyList()
            val command = resolveNodeRef(info.get("reference").asString)
            return readOnRepo {
                ConsoleProbeResult(
                    warnings, info,
                    command.getPropertyByName("label"), command.getPropertyByName("code"),
                    command.getReferenceTarget(commandConcept.referenceLinks.single { it.name == "ref" })?.name,
                )
            }
        }
    }

    private class ConsoleProbeResult(
        val warnings: List<String>,
        val info: JsonObject,
        val label: String?,
        val code: String?,
        val refTarget: String?,
    )

    @Test
    fun `an inserted console command runs its referent set handler unless runConstraintHandlers is false`() {
        val fixture = ConsoleProbeFixture()
        val blueprint = """{ "concept": "${fixture.commandFqn}", "references": [{ "role": "ref", "target": "TargetA" }] }"""
        fixture.withProbeConstraints {
            val handled = fixture.insert(blueprint, runConstraintHandlers = true)
            assertEquals(handled.info.toString(), "TargetA", handled.refTarget)
            assertEquals("the handler must run once, for the resolved target", listOf<String?>("TargetA"), fixture.refEvents)
            assertEquals("the handler's side effect must be kept", "copied:TargetA", handled.label)
            assertEquals("the handlers must run before the console is revealed", listOf<String?>("copied:TargetA"), fixture.labelsAtReveal)
            assertTrue("the reveal warnings must reach the envelope: ${handled.warnings}", "probe reveal ran" in handled.warnings)
            assertEquals(handled.info.toString(), 0, handled.info.getAsJsonObject("fixReferences").get("stillBroken").asInt)

            fixture.refEvents.clear()
            val raw = fixture.insert(blueprint, runConstraintHandlers = false)
            assertEquals(raw.info.toString(), "TargetA", raw.refTarget)
            assertTrue("runConstraintHandlers=false must skip the handler: ${fixture.refEvents}", fixture.refEvents.isEmpty())
            assertNull("runConstraintHandlers=false must leave the copied field empty", raw.label)

            val rootsBefore = readOnRepo { fixture.scratchModel.rootNodes.count() }
            val dry = fixture.insertEnvelope(blueprint, runConstraintHandlers = true, dryRun = true)
            assertTrue(dry.toString(), dry.getAsJsonObject("data").get("dryRun").asBoolean)
            assertTrue("a dry run must run no handler: ${fixture.refEvents}", fixture.refEvents.isEmpty())
            assertEquals("a dry run must reveal nothing", 2, fixture.labelsAtReveal.size)
            assertEquals("a dry run must attach nothing", rootsBefore, readOnRepo { fixture.scratchModel.rootNodes.count() })
        }
    }

    @Test
    fun `an inserted console command does not store a property value its validator refuses unless runConstraintHandlers is false`() {
        val fixture = ConsoleProbeFixture()
        fun blueprint(code: String) = """{ "concept": "${fixture.commandFqn}", "properties": [{ "name": "code", "value": "$code" }, { "name": "label", "value": "L" }] }"""
        fixture.withProbeConstraints {
            val rejected = fixture.insert(blueprint("badCode"), runConstraintHandlers = true)
            assertNull("a value the validator refuses must not be stored", rejected.code)
            assertEquals("the other values of the blueprint are still written", "L", rejected.label)
            assertTrue(
                "expected the validator rejection in warnings: ${rejected.warnings}",
                rejected.warnings.any { it.contains("'ProbeCommand.code' value 'badCode' was rejected by its constraint validator") },
            )

            val accepted = fixture.insert(blueprint("goodCode"), runConstraintHandlers = true)
            assertEquals("goodCode", accepted.code)
            assertTrue("an accepted value adds no warning: ${accepted.warnings}", accepted.warnings.none { it.contains("ProbeCommand.code") })

            val raw = fixture.insert(blueprint("badCode"), runConstraintHandlers = false)
            assertEquals("runConstraintHandlers=false must store the value as given", "badCode", raw.code)
            assertTrue("runConstraintHandlers=false must not validate: ${raw.warnings}", raw.warnings.none { it.contains("ProbeCommand.code") })
        }
    }
}
