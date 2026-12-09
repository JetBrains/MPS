// Integration tests for the project-scoped MCP toolset.
package jetbrains.mps.agents.mcp.tools.integration

import jetbrains.mps.agents.mcp.tools.*
import jetbrains.mps.agents.mcp.tools.common.JsonOrText
import org.jetbrains.mps.openapi.persistence.PersistenceFacade

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.ModalityState
import com.intellij.openapi.application.PathManager
import com.intellij.openapi.application.TransactionGuard
import com.intellij.openapi.application.impl.LaterInvocator
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.ProjectManager
import com.intellij.openapi.project.ProjectManagerListener
import com.intellij.openapi.util.Disposer
import com.intellij.testFramework.PlatformTestUtil
import jetbrains.mps.project.MPSProject
import jetbrains.mps.project.modules.LanguageProducer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.nio.file.Paths
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import java.util.concurrent.atomic.AtomicReference
import java.util.logging.Level

/**
 * End-to-end integration tests for [MPSProjectMcpToolset].
 *
 * Covers the tools the toolset exposes:
 *  - `mps_mcp_list_open_projects` — discovering the open MPS project, the path agents should
 *    pass as the host `projectPath` selector in multi-project checkouts, and the IDE log location;
 *  - `mps_mcp_read_ide_log` — parsing and filtering a log directory written by the test, and the
 *    live IDE log (or the NOT_FOUND envelope when the test JVM writes none);
 *  - `mps_mcp_get_project_structure` — listing project modules (default), descending into a
 *    model when `startingPoint` is set, the mutually-exclusive flag enforcement, and the
 *    NOT_FOUND envelope for an unknown starting point;
 *  - `mps_mcp_get_compact_project_structure` — covered in [CompactProjectStructureIntegrationTest];
 *  - `mps_mcp_reload_all` — happy-path smoke test against the test project's
 *    `ClassLoaderManager`;
 *  - `mps_mcp_insert_console_command_from_json` — the pre-console input-validation guard
 *    (malformed JSON is rejected before the Console tool window is touched). The happy paths
 *    (inserting a Command, and wrapping one or more statements into a `{ … }` block command) need
 *    a live Console tool window and are exercised manually.
 *  - `mps_mcp_get_console_history` / `mps_mcp_recall_console_command` / `mps_mcp_run_console_command` —
 *    the console-unavailable branch (structured error, no crash, in the headless fixture). The happy
 *    paths (listing real history entries; recalling one into the input slot; executing the current
 *    command) need a live Console and are verified manually.
 */
class MPSProjectMcpToolsetIntegrationTest : McpIntegrationTestBase() {

    private var extraProject: MPSProject? = null

    @After
    fun cleanUpCloseProjectFixtures() {
        extraProject?.let { project ->
            if (!project.project.isDisposed) {
                mcpEnvironment.closeProject(project)
            }
        }
        extraProject = null
    }

    @Test
    fun `list-open-projects reports the current MPS project and selector paths`() {
        val basePath = myProject.project.basePath
            ?: error("test project has no basePath; cannot exercise project listing")
        val base = File(basePath).toPath().toAbsolutePath().normalize()

        val response = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_list_open_projects()
        }

        val data = expectOk(response)
        assertTrue("listing must report at least one open project: $data", data.get("projectCount").asInt >= 1)
        assertTrue("listing must report at least one MPS project: $data", data.get("mpsProjectCount").asInt >= 1)

        val projects = data.getAsJsonArray("projects").map { it.asJsonObject }
        val current = projects.singleOrNull { proj ->
            val baseDir = proj.get("mpsProjectBaseDirectory")
            baseDir != null && !baseDir.isJsonNull && baseDir.asString == base.toString()
        } ?: error("expected test project base '$base' in open-project listing: $projects")

        assertTrue("test project must be marked as an MPS project: $current", current.get("hasMpsProject").asBoolean)
        assertTrue("test project must be marked current in the injected MCP context: $current", current.get("isCurrent").asBoolean)
        assertEquals(
            "agents should pass mpsProjectBaseDirectory (the project base dir) as host projectPath for mps_mcp_* tools",
            base.toString(),
            current.get("mpsProjectBaseDirectory").asString
        )
        assertTrue("listing must include the derived agent config root: $current", current.has("agentConfigRoot"))

        val live = MpsRuntimeVersion.fromApplicationOrNull()
        assertNotNull("integration run must see ApplicationInfo", live)
        assertEquals(live!!.version, data.get("mpsVersion").asString)
        assertEquals(live.build, data.get("mpsBuild").asString)
        assertEquals(live.eap, data.get("mpsEap").asBoolean)
        // The test environment calls the toolsets from the classpath without loading this plugin, so
        // there is usually no plugin version to report; a running MPS has one.
        if (live.pluginVersion != null) {
            assertEquals(live.pluginVersion, data.get("mcpToolsVersion").asString)
        } else {
            assertFalse("no plugin version must mean no mcpToolsVersion: $data", data.has("mcpToolsVersion"))
        }

        assertTrue("listing must report the IDE log directory: $data", data.has("logDirectory"))
        assertTrue("listing must report the IDE log file: $data", data.has("logFile"))
        val logDirectory = data.get("logDirectory").asString
        val logFile = data.get("logFile").asString
        assertTrue("logDirectory must be an existing directory: $logDirectory", File(logDirectory).isDirectory)
        assertTrue("logFile must name idea.log: $logFile", logFile.endsWith("idea.log"))
        assertTrue("logFile must lie in logDirectory: $logFile vs $logDirectory", logFile.startsWith(logDirectory))
    }

    @Test
    fun `read-ide-log parses a log directory end to end`() {
        val directory = Files.createTempDirectory("mcp-read-ide-log")
        try {
            val format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss,SSS")
            fun line(ago: Long, level: String, message: String) =
                "${LocalDateTime.now().minusMinutes(ago).format(format)} [  12345] ${level.padStart(6)} - jetbrains.mps.Test - $message"
            // pretend this IDE started 10 minutes ago: the 20- and 30-minute-old records are then a
            // previous process's, still sitting in the same files (idea.log is not truncated on start)
            val ideStart = LocalDateTime.now().minusMinutes(10)
            val marker = "mcp-read-ide-log-marker-${UUID.randomUUID()}"
            Files.writeString(directory.resolve("idea.1.log"), line(30, "WARN", "$marker old") + "\n")
            Files.writeString(
                directory.resolve("idea.log"),
                listOf(
                    line(20, "INFO", "started"),
                    line(1, "WARN", marker),
                    "java.lang.IllegalStateException: boom",
                    "\tat jetbrains.mps.Test.run(Test.kt:1)",
                    line(0, "INFO", "idle"),
                ).joinToString("\n", postfix = "\n"),
            )
            val toolset = MPSProjectMcpToolset(
                ideLogDirectorySource = { directory },
                ideStartTimeSource = { ideStart },
            )

            val all = payloadObjectFromOkData(runTool(toolset) { it.mps_mcp_read_ide_log() })
            assertEquals(directory.resolve("idea.log").toAbsolutePath().normalize().toString(), all.get("logFile").asString)
            assertEquals("idea.log alone does not fill the tail, so idea.1.log is read too: $all", 2, all.getAsJsonArray("filesRead").size())
            assertEquals(4, all.getAsJsonArray("records").size())
            assertEquals(ideStart.format(format), all.get("ideStartTimestamp").asString)
            assertEquals(2, all.get("previousSessionRecords").asInt)
            val allRecords = all.getAsJsonArray("records").map { it.asJsonObject }
            assertEquals(
                "the two records older than the IDE start must be marked, the recent ones must not: $all",
                listOf(true, true, false, false),
                allRecords.map { it.get("previousSession")?.asBoolean ?: false },
            )

            // the documented way to read the current session only: feed ideStartTimestamp back as since
            val currentSession = payloadObjectFromOkData(runTool(toolset) {
                it.mps_mcp_read_ide_log(since = all.get("ideStartTimestamp").asString)
            })
            val currentRecords = currentSession.getAsJsonArray("records").map { it.asJsonObject }
            assertEquals(
                "since = ideStartTimestamp must keep exactly the unmarked records: $currentSession",
                listOf(marker, "idle"),
                currentRecords.map { it.get("message").asString },
            )
            assertFalse("no record after the IDE start may be marked: $currentSession", currentRecords.any { it.has("previousSession") })
            assertFalse("nothing marked means no such count: $currentSession", currentSession.has("previousSessionRecords"))

            val found = payloadObjectFromOkData(runTool(toolset) {
                it.mps_mcp_read_ide_log(grep = marker, minLevel = "WARN", sinceMinutes = 5)
            })
            val records = found.getAsJsonArray("records").map { it.asJsonObject }
            assertEquals("only the recent marker record must match: $found", 1, records.size)
            val record = records.single()
            assertEquals("WARN", record.get("level").asString)
            assertEquals(marker, record.get("message").asString)
            assertEquals("jetbrains.mps.Test", record.get("category").asString)
            assertFalse("a record of this session must not be marked: $record", record.has("previousSession"))
            assertFalse("nothing marked means no such count: $found", found.has("previousSessionRecords"))
            assertTrue(record.get("stackTrace").asString.startsWith("java.lang.IllegalStateException: boom\n\tat "))
            assertEquals(1, found.getAsJsonObject("levelCounts").get("WARN").asInt)
            assertEquals(1, found.getAsJsonArray("filesRead").size())

            val headOnly = payloadObjectFromOkData(runTool(toolset) {
                it.mps_mcp_read_ide_log(grep = "IllegalStateException", includeStackTraces = false)
            })
            assertFalse(headOnly.getAsJsonArray("records").single().asJsonObject.has("stackTrace"))
        } finally {
            directory.toFile().deleteRecursively()
        }
    }

    @Test
    fun `read-ide-log reads the live IDE log or names the directory without one`() {
        // The test JVM's logger does not write an idea.log; a live MPS does. Accept either, but check
        // each outcome fully.
        val marker = "mcp-read-ide-log-marker-${UUID.randomUUID()}"
        Logger.getInstance(MPSProjectMcpToolsetIntegrationTest::class.java).warn(marker)
        val response = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_read_ide_log(grep = marker, minLevel = "WARN", sinceMinutes = 5)
        }
        val logDirectory = Paths.get(PathManager.getLogPath()).toAbsolutePath().normalize()
        if (Files.isRegularFile(logDirectory.resolve("idea.log"))) {
            val data = payloadObjectFromOkData(response)
            assertTrue(data.get("logFile").asString.endsWith("idea.log"))
            val records = data.getAsJsonArray("records").map { it.asJsonObject }
            assertEquals("the freshly logged warning must be found: $data", 1, records.size)
            assertTrue(records.single().get("message").asString.contains(marker))
        } else {
            val envelope = JsonParser.parseString(response).asJsonObject
            assertFalse("no idea.log must be an error: $response", envelope.get("ok").asBoolean)
            assertEquals("NOT_FOUND", envelope.get("code").asString)
            assertTrue("the error must name the directory: $response", envelope.get("error").asString.contains(logDirectory.toString()))
        }
    }

    @Test
    fun `read-ide-log rejects an unknown minLevel`() {
        val error = expectErr(runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_read_ide_log(minLevel = "bogus")
        })
        assertTrue("the error must name the bad value and the accepted ones: $error", error.contains("bogus") && error.contains("SEVERE"))
    }

    @Test
    fun `get-project-structure inlines a small dump and honours maxInlineBytes`() {
        // The default module listing of the test project is a few hundred characters, well under
        // the 20000-character default, so it must come back inline — the whole point of R1 is that
        // a tiny payload no longer costs a second call to read a temp file.
        val inline = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure()
        }
        val inlineEnvelope = JsonParser.parseString(inline).asJsonObject
        assertTrue("expected ok envelope: $inline", inlineEnvelope.get("ok").asBoolean)
        assertTrue(
            "a small project dump must be inlined as a JSON object in `data`, got: ${inlineEnvelope.get("data")}",
            inlineEnvelope.get("data").isJsonObject,
        )
        assertTrue(
            "the inlined dump must carry the module list",
            inlineEnvelope.getAsJsonObject("data").has("modules"),
        )

        val saved = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(maxInlineBytes = 1)
        }
        val savedEnvelope = JsonParser.parseString(saved).asJsonObject
        assertTrue("expected ok envelope: $saved", savedEnvelope.get("ok").asBoolean)
        val path = savedEnvelope.get("data").asString
        assertTrue("`data` must be a temp-file path above maxInlineBytes: $path", File(path).isFile)
        assertTrue(
            "the saved dump must carry the module list",
            readJsonObjectFromOkPath(saved).has("modules"),
        )
    }

    @Test
    fun `get-project-structure reports a language's own languageVersion without includeDependencies`() {
        // D46: nothing exposed the language's own version integer (the one a MigrationScript's
        // `fromVersion` gates on), only the consumer-side `usedLanguages[].version` stamps —
        // which is what made agents mistake one for the other. It must be readable from a plain
        // discovery dump, i.e. without paying for includeDependencies.
        val moduleName = language.moduleName!!
        executeCommand { language.setLanguageVersion(6) }

        val data = payloadObjectFromOkData(runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(startingPoint = moduleName)
        })
        assertEquals("Language", data.get("kind").asString)
        assertEquals(6, data.get("languageVersion").asInt)

        // A Solution has no such field — the key must be absent, not 0.
        val solution = createSolution()
        val solData = payloadObjectFromOkData(runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(startingPoint = solution.moduleName!!)
        })
        assertFalse("a Solution must not report a languageVersion: $solData", solData.has("languageVersion"))
    }

    @Test
    fun `get-project-structure with a model starting point returns the model JSON`() {
        val response = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(
                startingPoint = structureModelRef,
                includeRootNodes = false,
            )
        }

        val payload = readJsonObjectFromOkPath(response)
        // Drilling into a single model yields the model JSON shape (name + reference), not a
        // top-level `modules` array — the toolset's docstring guarantees this dispatch.
        // The reported name is the full SModelName.value (stereotype included when present); a
        // structure model has no stereotype, so value == longName here.
        assertEquals(structureModel.name.value, payload.get("name").asString)
        assertFalse(
            "a model-rooted response should not be wrapped as a module list",
            payload.has("modules")
        )
        assertEquals(0, payload.get("rootNodesCount").asInt)
    }

    @Test
    fun `get-project-structure reports a stereotyped model name with the stereotype kept`() {
        // Regression: the reported model name must keep its stereotype (e.g. @tests). It used to
        // be built from SModelName.longName, which drops the stereotype, so a @tests/@generator
        // model came back under a name that could not be addressed back. It now uses .value.
        val solution = createSolution("test.proj.stereo${System.nanoTime()}")
        createModel(solution, "test.proj.stereo.sample@tests")

        // Address the model by its stereotyped name (not the persistent reference). This guards
        // the documented promise that the reported `name` — stereotype included — round-trips as
        // a startingPoint: resolveModel must match `foo.bar@tests` against SModelName.value.
        val response = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(startingPoint = "test.proj.stereo.sample@tests")
        }

        val payload = readJsonObjectFromOkPath(response)
        assertEquals(
            "the reported name must include the @tests stereotype",
            "test.proj.stereo.sample@tests", payload.get("name").asString
        )
    }

    @Test
    fun `reference near misses are resolved by uuid or hinted by stereotype or refused with the root named (D271)`() {
        val solutionName = "test.proj.near${System.nanoTime()}"
        val solution = createSolution(solutionName)
        createModel(solution, "$solutionName.sample@tests")
        val projectTools = MPSProjectMcpToolset()

        // (a) the stereotype left out, or written as a name segment: NOT_FOUND names the model meant.
        for (missed in listOf("$solutionName.sample", "$solutionName.sample.tests")) {
            val obj = JsonParser.parseString(runTool(projectTools) { it.mps_mcp_get_compact_project_structure(startingPoint = missed) }).asJsonObject
            assertFalse("expected error envelope for '$missed': $obj", obj.get("ok").asBoolean)
            assertEquals("NOT_FOUND", obj.get("code").asString)
            assertTrue("the miss '$missed' must name the stereotyped model: $obj", obj.get("error").asString.contains("'$solutionName.sample@tests'"))
        }
        val unrelated = JsonParser.parseString(runTool(projectTools) { it.mps_mcp_get_compact_project_structure(startingPoint = "no.such.model.tests") }).asJsonObject
        assertFalse("an unrelated miss gets no suggestion: $unrelated", unrelated.get("error").asString.contains("did you mean"))

        // (b) `r:<uuid>` and `r:<uuid>/<node-id>` without the model name resolve by the uuid.
        val rootRef = createConceptRoot("D271Probe")
        val namelessModel = readOnRepo { structureModel.reference.modelId.toString() }
        assertTrue("fixture: a globally unique model id: $namelessModel", namelessModel.startsWith("r:") && !namelessModel.contains('('))
        val namelessNode = namelessModel + "/" + rootRef.substringAfterLast('/')
        val modelPayload = readJsonObjectFromOkPath(runTool(projectTools) { it.mps_mcp_get_project_structure(startingPoint = namelessModel) })
        assertEquals("a nameless model reference resolves to its model", structureModel.name.value, modelPayload.get("name").asString)
        val printed = runTool(MPSNodeMcpToolset()) { it.mps_mcp_print_node(namelessNode, format = "AGENTIC VIEW") }
        assertTrue("a nameless node reference resolves for print_node: $printed", JsonParser.parseString(printed).asJsonObject.get("ok").asBoolean)
        val checked = runTool(MPSNodeMcpToolset()) { it.mps_mcp_check_root_node_problems(namelessNode) }
        assertTrue("a nameless node reference resolves for the check: $checked", JsonParser.parseString(checked).asJsonObject.get("ok").asBoolean)

        // (c) a node name where the node id goes is refused, naming the root of that name.
        val inserted = runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_insert_root_node_from_json(
                structureModelRef,
                JsonOrText("""{
                    "concept": "jetbrains.mps.lang.structure.structure.ConceptDeclaration",
                    "properties": [{ "name": "name", "value": "D271Sub" }],
                    "references": [{ "role": "extends", "target": "$structureModelRef/D271Probe" }]
                }"""),
            )
        }
        val refusal = JsonParser.parseString(inserted).asJsonObject
        assertFalse("a name in the node id slot must be refused: $refusal", refusal.get("ok").asBoolean)
        // A blueprint insert reports every instantiation failure as INVALID_REQUEST, as for a featureId target.
        assertEquals("INVALID_REQUEST", refusal.get("code").asString)
        assertTrue("the refusal names the root's reference: $refusal", refusal.get("error").asString.contains(rootRef))
        assertTrue("nothing is inserted", readOnRepo { structureModel.rootNodes.none { it.name == "D271Sub" } })
        // Both near misses at once: nameless and a name in the node id slot.
        val nameless = JsonParser.parseString(runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_insert_root_node_from_json(
                structureModelRef,
                JsonOrText("""{
                    "concept": "jetbrains.mps.lang.structure.structure.ConceptDeclaration",
                    "properties": [{ "name": "name", "value": "D271Sub" }],
                    "references": [{ "role": "extends", "target": "$namelessModel/D271Probe" }]
                }"""),
            )
        }).asJsonObject
        assertFalse("a nameless reference with a name in the node id slot must be refused: $nameless", nameless.get("ok").asBoolean)
        assertTrue("the refusal names the root's reference: $nameless", nameless.get("error").asString.contains(rootRef))
        val noSuchRoot = JsonParser.parseString(runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_insert_root_node_from_json(
                structureModelRef,
                JsonOrText("""{
                    "concept": "jetbrains.mps.lang.structure.structure.ConceptDeclaration",
                    "properties": [{ "name": "name", "value": "D271Sub" }],
                    "references": [{ "role": "extends", "target": "$structureModelRef/NoSuchRoot" }]
                }"""),
            )
        }).asJsonObject
        assertEquals("INVALID_REQUEST", noSuchRoot.get("code").asString)
        assertTrue("a name with no root says so: $noSuchRoot", noSuchRoot.get("error").asString.contains("has no root named 'NoSuchRoot'"))
        // A numeric node id is untouched by this rule.
        expectOk(runTool(MPSRootNodeMcpToolset()) {
            it.mps_mcp_insert_root_node_from_json(
                structureModelRef,
                JsonOrText("""{
                    "concept": "jetbrains.mps.lang.structure.structure.ConceptDeclaration",
                    "properties": [{ "name": "name", "value": "D271Sub" }],
                    "references": [{ "role": "extends", "target": "$rootRef" }]
                }"""),
            )
        })
        assertEquals(
            PersistenceFacade.getInstance().createNodeReference(rootRef),
            readOnRepo { structureModel.rootNodes.single { it.name == "D271Sub" }.references.single { it.link.name == "extends" }.targetNode?.reference },
        )
    }

    @Test
    fun `get-project-structure rejects conflicting startingPoint and moduleKind`() {
        val response = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(
                startingPoint = structureModelRef,
                moduleKind = "Solution",
            )
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertTrue(
            "error should call out the conflicting parameter combination: ${obj.get("error").asString}",
            obj.get("error").asString.contains("cannot be used together")
        )
    }

    @Test
    fun `get-project-structure with an unknown starting point is rejected as NOT_FOUND`() {
        val response = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(
                startingPoint = "no.such.module.or.model.or.node",
            )
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        assertEquals("NOT_FOUND", obj.get("code").asString)
        assertFalse(
            "a genuinely unknown name must not be reported as filtered out: $response",
            obj.get("error").asString.contains("filtered out"),
        )
    }

    @Test
    fun `get-project-structure names includeStubModules for a library model or module starting point`() {
        for ((startingPoint, kind) in listOf(
            "jetbrains.mps.lang.core.structure" to "model",
            "jetbrains.mps.lang.core" to "module",
        )) {
            val response = runTool(MPSProjectMcpToolset()) {
                it.mps_mcp_get_project_structure(startingPoint = startingPoint)
            }

            val obj = JsonParser.parseString(response).asJsonObject
            assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
            assertEquals("NOT_FOUND", obj.get("code").asString)
            val error = obj.get("error").asString
            assertTrue(
                "a library $kind must be reported as filtered out, naming includeStubModules: $error",
                error.contains("resolved to a non-project $kind and was filtered out") &&
                    error.contains("'includeStubModules' to true"),
            )

            val included = runTool(MPSProjectMcpToolset()) {
                it.mps_mcp_get_project_structure(startingPoint = startingPoint, includeStubModules = true)
            }
            assertEquals(startingPoint, readJsonObjectFromOkPath(included).get("name").asString)
        }
    }

    @Test
    fun `get-project-structure with a module starting point returns module JSON with facets`() {
        val solution = createSolution("test.proj.modulesp${System.nanoTime()}")

        val response = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(startingPoint = solution.moduleName!!)
        }

        val payload = readJsonObjectFromOkPath(response)
        assertEquals(solution.moduleName, payload.get("name").asString)
        assertTrue("response must echo the module reference", payload.has("reference"))
        assertTrue("response must include facets array", payload.has("facets"))
        val facets = payload.getAsJsonArray("facets").map { it.asString }.toSet()
        assertTrue("a plain solution must carry the default `java` facet; got=$facets", facets.contains("java"))
    }

    @Test
    fun `get-project-structure filtered by moduleKind keeps only matching modules`() {
        // Adding a Solution next to the existing test Language module gives the kind filter
        // something non-trivial to discriminate. With moduleKind=Solution we must see only
        // the new solution and never the language.
        val solution = createSolution("test.proj.solution${System.nanoTime()}")

        val response = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(moduleKind = "Solution")
        }

        val payload = readJsonObjectFromOkPath(response)
        val modules = payload.getAsJsonArray("modules")
        val kinds = modules.map { it.asJsonObject.get("kind").asString }.toSet()
        assertEquals(
            "moduleKind=Solution must filter the listing to solutions only; got=$kinds",
            setOf("Solution"), kinds
        )
        val names = modules.map { it.asJsonObject.get("name").asString }.toSet()
        assertTrue(
            "the freshly created solution must be present; got=$names",
            names.contains(solution.moduleName)
        )
    }

    // ── generators field ──────────────────────────────────────────────────────────────────

    @Test
    fun `get-project-structure language entry has empty generators array when language owns no generator`() {
        // Use moduleKind="Language" to get an unambiguous language-only listing — looking up a
        // language by name via startingPoint can resolve to a Generator module (same base name)
        // when one is present in the repository.
        val response = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(moduleKind = "Language")
        }

        val payload = readJsonObjectFromOkPath(response)
        val langEntry = payload.getAsJsonArray("modules")
            .map { it.asJsonObject }
            .single { it.get("name").asString == language.moduleName }
        assertTrue("language entry must always carry a 'generators' field", langEntry.has("generators"))
        val generators = langEntry.getAsJsonArray("generators")
        assertEquals(
            "language with no generator must have an empty generators array; got=$generators",
            0, generators.size()
        )
    }

    @Test
    fun `get-project-structure language entry lists owned generators with name and reference`() {
        val name = "test.lang.withgen${System.nanoTime()}"
        val moduleDir = createDirInProject(name)
        executeCommand {
            LanguageProducer(myProject).withGenerator(true).create(name, moduleDir)
        }

        // Use moduleKind="Language" rather than startingPoint=name: in MPS a Language and its
        // owned Generator share the same base module name, so resolveModule by name is ambiguous
        // and may return the Generator. Filtering by kind gives an unambiguous language-only list.
        val response = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(moduleKind = "Language")
        }

        val payload = readJsonObjectFromOkPath(response)
        val langEntry = payload.getAsJsonArray("modules")
            .map { it.asJsonObject }
            .single { it.get("name").asString == name }
        assertTrue("language entry must carry a 'generators' field", langEntry.has("generators"))
        val generators = langEntry.getAsJsonArray("generators")
        assertEquals(
            "language with one generator must list exactly one entry; got=$generators",
            1, generators.size()
        )
        val genEntry = generators[0].asJsonObject
        assertTrue("generator entry must have a 'name' field", genEntry.has("name"))
        assertTrue("generator entry must have a 'reference' field", genEntry.has("reference"))
        assertTrue(
            "generator name must contain the parent language name; got=${genEntry.get("name").asString}",
            genEntry.get("name").asString.contains(name)
        )
    }

    @Test
    fun `get-project-structure flat module listing carries generators array on language entries`() {
        val response = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure()
        }

        val payload = readJsonObjectFromOkPath(response)
        val modules = payload.getAsJsonArray("modules")
        val langEntry = modules.map { it.asJsonObject }
            .single { it.get("kind").asString == "Language" && it.get("name").asString == language.moduleName }
        assertTrue(
            "language entry in the flat module listing must include a 'generators' field",
            langEntry.has("generators")
        )
    }

    @Test
    fun `get-project-structure generator entry points back to its language via sourceLanguage when dependencies are included`() {
        val name = "test.lang.gensrc${System.nanoTime()}"
        val moduleDir = createDirInProject(name)
        executeCommand {
            LanguageProducer(myProject).withGenerator(true).create(name, moduleDir)
        }

        // Reverse of the `generators` navigation: a Generator entry carries `sourceLanguage`
        // pointing back to its owning language — but only when includeDependencies is set.
        // Filter by moduleKind="Generator" for an unambiguous generator-only listing (a language
        // and its owned generator share a base name, so startingPoint=name would be ambiguous).
        val withDeps = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(moduleKind = "Generator", includeDependencies = true)
        }
        val genEntry = readJsonObjectFromOkPath(withDeps).getAsJsonArray("modules")
            .map { it.asJsonObject }
            .single { it.get("name").asString.contains(name) }
        assertTrue(
            "generator entry must carry a 'sourceLanguage' field when includeDependencies=true",
            genEntry.has("sourceLanguage")
        )
        val sourceLanguage = genEntry.getAsJsonObject("sourceLanguage")
        assertEquals(
            "sourceLanguage must name the owning language; got=$sourceLanguage",
            name, sourceLanguage.get("name").asString
        )
        assertTrue("sourceLanguage must carry a 'reference' field", sourceLanguage.has("reference"))

        // The back-link is gated on includeDependencies — the mps-aspect-generator skill documents
        // this asymmetry, so a plain listing of the same generator must omit sourceLanguage.
        val withoutDeps = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(moduleKind = "Generator")
        }
        val bareGenEntry = readJsonObjectFromOkPath(withoutDeps).getAsJsonArray("modules")
            .map { it.asJsonObject }
            .single { it.get("name").asString.contains(name) }
        assertFalse(
            "sourceLanguage must be absent without includeDependencies; got=$bareGenEntry",
            bareGenEntry.has("sourceLanguage")
        )
    }

    @Test
    fun `reload-all returns an ok envelope and leaves project state resolvable`() {
        val response = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_reload_all()
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertTrue("expected ok=true envelope, got: $response", obj.get("ok").asBoolean)
        assertNotNull("reload-all must carry a data payload: $response", obj.get("data"))
        val data: JsonElement = obj.get("data")
        val message = if (data.isJsonPrimitive) data.asString else data.toString()
        assertTrue(
            "data should confirm the reload happened: $message",
            message.contains("reloaded")
        )

        // Observable post-condition: a no-op stub would still produce the envelope above,
        // but a real reloadAll must leave the test language module and its structure model
        // resolvable through the project repository, and the language must still be
        // recognized as a module of the project.
        readOnRepo {
            val repo = myProject.repository
            val resolvedModule = repo.getModule(language.moduleReference.moduleId)
            assertNotNull(
                "test language module must remain resolvable after reloadAll",
                resolvedModule
            )
            assertTrue(
                "test language must remain registered with the project after reloadAll",
                myProject.projectModulesWithGenerators.any { it.moduleReference == language.moduleReference }
            )
            val resolvedModel = repo.getModel(structureModel.reference.modelId)
            assertNotNull(
                "structure model must remain resolvable after reloadAll",
                resolvedModel
            )
        }
    }

    @Test
    fun `get-project-structure includeNodes implies includeRootNodes and inlines the AST`() {
        // IMPL-4: includeNodes=true must descend into root nodes even when includeRootNodes is
        // left at its default (false). Before the fix the model reported only `rootNodesCount`
        // and the requested AST was silently dropped.
        val rootName = "ImplFourRoot${System.nanoTime()}"
        createConceptRoot(rootName)

        val response = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(
                startingPoint = structureModelRef,
                includeNodes = true,
                // includeRootNodes intentionally left at its default (false) to exercise the implication
            )
        }

        val payload = readJsonObjectFromOkPath(response)
        assertFalse(
            "includeNodes must inline root nodes, not fall back to the rootNodesCount summary: $payload",
            payload.has("rootNodesCount")
        )
        val rootNodes = payload.getAsJsonArray("rootNodes")
        assertNotNull("model payload must carry an inlined rootNodes array: $payload", rootNodes)
        val root = rootNodes.map { it.asJsonObject }.singleOrNull { it.get("name").asString == rootName }
            ?: error("created root '$rootName' must appear in the inlined rootNodes: $payload")
        // The inlined root carries the full deep node shape (concept + children container) that
        // nodeHierarchyJsonObject produces with deep=true.
        assertEquals("ConceptDeclaration", root.get("concept").asString)
        assertTrue("inlined root must carry a children container: $root", root.has("children"))
    }

    // ── D38/P9: node projection ─────────────────────────────────────────────────────────────

    /**
     * One child link declaration, so the created `ConceptDeclaration` root has a populated
     * containment role for the depth-bound test to cut at.
     */
    private val CONCEPT_WITH_ONE_PROPERTY_CHILD = """
        [ { "role": "part", "target": "jetbrains.mps.lang.core.structure.BaseConcept", "multiple": false, "optional": true } ]
    """.trimIndent()

    @Test
    fun `get-project-structure nodeDetail names reduces a root listing to name concept and reference`() {
        // "What roots does this model have, and what are their names and ids" used to cost the
        // full record for every root — concept javadoc, every property with its own javadoc,
        // every reference, and the per-role children scaffolding (study defect D38).
        val rootName = "NamesProjectionRoot${System.nanoTime()}"
        createConceptRoot(rootName)

        val projected = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(
                startingPoint = structureModelRef,
                includeRootNodes = true,
                nodeDetail = "names",
            )
        }
        val root = rootNamed(readJsonObjectFromOkPath(projected), rootName)
        assertEquals("ConceptDeclaration", root.get("concept").asString)
        assertTrue("the names projection must keep the addressable reference: $root", root.has("reference"))
        for (projectedAway in listOf("doc", "deprecated", "conceptReference", "properties", "references", "children")) {
            assertFalse("the names projection must not carry '$projectedAway': $root", root.has(projectedAway))
        }

        val full = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(
                startingPoint = structureModelRef,
                includeRootNodes = true,
            )
        }
        val fullRoot = rootNamed(readJsonObjectFromOkPath(full), rootName)
        assertTrue(
            "the default projection must still be the full record: $fullRoot",
            fullRoot.has("properties") && fullRoot.has("references") && fullRoot.has("children")
        )
        assertTrue(
            "the names projection must be smaller than the full record",
            root.toString().length < fullRoot.toString().length
        )
    }

    @Test
    fun `get-project-structure nodeDepth bounds how far includeNodes inlines the AST`() {
        // nodeDepth=0 keeps the root record but stops before inlining its children, so the role
        // falls back to the {name, reference} summaries and says it did.
        val rootName = "DepthBoundRoot${System.nanoTime()}"
        createConceptRoot(rootName, childrenJson = CONCEPT_WITH_ONE_PROPERTY_CHILD)

        val bounded = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(
                startingPoint = structureModelRef,
                includeNodes = true,
                nodeDepth = 0,
            )
        }
        val boundedRoot = rootNamed(readJsonObjectFromOkPath(bounded), rootName)
        val boundedRole = nonEmptyChildRole(boundedRoot)
        assertTrue("a cut-off role must be marked: $boundedRole", boundedRole.get("childrenTruncated")?.asBoolean == true)
        assertFalse("a cut-off role must not inline its children: $boundedRole", boundedRole.has("nodes"))
        assertTrue("a cut-off role must still list its children: $boundedRole", boundedRole.has("children"))

        val unbounded = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(
                startingPoint = structureModelRef,
                includeNodes = true,
            )
        }
        val unboundedRole = nonEmptyChildRole(rootNamed(readJsonObjectFromOkPath(unbounded), rootName))
        assertTrue("the default depth must inline the children: $unboundedRole", unboundedRole.has("nodes"))
        assertFalse("the default depth must not mark a cut-off: $unboundedRole", unboundedRole.has("childrenTruncated"))
    }

    @Test
    fun `get-project-structure nodeDetail names with includeNodes drops the role metadata`() {
        // With includeNodes, `names` used to keep every child role's type, cardinality and doc
        // (study defect D131). A role is now just its name beside nodes / children.
        val behaviorRoot = createConceptBehaviorRoot()

        val names = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(
                startingPoint = behaviorRoot,
                includeNodes = true,
                nodeDetail = "names",
                nodeDepth = 1,
            )
        }
        val namesRoot = readJsonObjectFromOkPath(names)
        val constructorRole = childRole(namesRoot, "constructor")
        for (projectedAway in listOf("type", "typeReference", "cardinality", "doc", "deprecated")) {
            assertFalse("the names projection must not carry '$projectedAway' on a role: $constructorRole", constructorRole.has(projectedAway))
        }
        val constructor = constructorRole.getAsJsonArray("nodes").single().asJsonObject
        assertEquals("ConceptConstructorDeclaration", constructor.get("concept").asString)
        val bodyRole = childRole(constructor, "body")
        assertTrue("depth cut-off must still be marked: $bodyRole", bodyRole.get("childrenTruncated").asBoolean)
        assertFalse("a cut-off role must not carry 'type': $bodyRole", bodyRole.has("type"))

        val full = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(startingPoint = behaviorRoot, includeNodes = true, nodeDepth = 1)
        }
        val fullRoot = readJsonObjectFromOkPath(full)
        assertTrue("the full projection must keep the role metadata", childRole(fullRoot, "constructor").has("cardinality"))
        assertTrue("the names dump must be smaller than the full one", names.length < full.length)
    }

    @Test
    fun `get-project-structure nodeDepth default is identical to the unlimited descent`() {
        // Requirement that the whole projection rests on: a caller that does not opt in gets
        // exactly what it got before. -1 is the documented spelling of the default, so the two
        // must be indistinguishable, and nodeDepth must stay inert without includeNodes.
        val rootName = "DepthIdentityRoot${System.nanoTime()}"
        createConceptRoot(rootName, childrenJson = CONCEPT_WITH_ONE_PROPERTY_CHILD)

        val omitted = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(startingPoint = structureModelRef, includeNodes = true)
        }
        val explicit = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(startingPoint = structureModelRef, includeNodes = true, nodeDepth = -1)
        }
        assertEquals(
            "nodeDepth=-1 must be the default, byte for byte",
            readJsonObjectFromOkPath(omitted).toString(),
            readJsonObjectFromOkPath(explicit).toString()
        )

        val inertWithoutNodes = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(startingPoint = structureModelRef, includeRootNodes = true, nodeDepth = 0)
        }
        val plainRootNodes = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(startingPoint = structureModelRef, includeRootNodes = true)
        }
        assertEquals(
            "nodeDepth must be inert when includeNodes is false",
            readJsonObjectFromOkPath(plainRootNodes).toString(),
            readJsonObjectFromOkPath(inertWithoutNodes).toString()
        )
    }

    @Test
    fun `get-project-structure nodeDepth one inlines exactly one level below the starting point`() {
        // Pins the descend() arithmetic at the only value where an off-by-one is invisible both
        // at depth 0 and at the default. Needs a genuinely three-level tree: a ConceptBehavior
        // root is `constructor` -> ConceptConstructorDeclaration -> `body` -> StatementList,
        // whereas the structure-model fixture bottoms out at a leaf LinkDeclaration and could
        // only be asserted on vacuously.
        val behaviorRoot = createConceptBehaviorRoot()

        val response = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(
                startingPoint = behaviorRoot,
                includeNodes = true,
                nodeDepth = 1,
            )
        }

        // A node starting point serializes that node directly, not a model wrapper.
        val root = readJsonObjectFromOkPath(response)
        val constructorRole = childRole(root, "constructor")
        assertFalse(
            "the starting point's own role must be inlined at nodeDepth=1: $constructorRole",
            constructorRole.has("childrenTruncated")
        )

        val constructor = constructorRole.getAsJsonArray("nodes").single().asJsonObject
        assertEquals("ConceptConstructorDeclaration", constructor.get("concept").asString)
        val bodyRole = childRole(constructor, "body")
        assertTrue("the role one level further down must be cut off: $bodyRole", bodyRole.get("childrenTruncated").asBoolean)
        assertFalse("a cut-off role must not inline its children: $bodyRole", bodyRole.has("nodes"))
        assertEquals(
            "a cut-off role must still name the child it did not inline",
            1, bodyRole.getAsJsonArray("children").size()
        )

        // Same root, unlimited: the body that was cut off above is inlined as a full record.
        val unbounded = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(startingPoint = behaviorRoot, includeNodes = true)
        }
        val unboundedBody = childRole(
            childRole(readJsonObjectFromOkPath(unbounded), "constructor").getAsJsonArray("nodes").single().asJsonObject,
            "body",
        )
        assertFalse("the default depth must not cut off the body role: $unboundedBody", unboundedBody.has("childrenTruncated"))
        assertEquals(
            "StatementList",
            unboundedBody.getAsJsonArray("nodes").single().asJsonObject.get("concept").asString
        )
    }

    @Test
    fun `get-project-structure rejects an unknown nodeDetail by naming the allowed values`() {
        val response = runTool(MPSProjectMcpToolset()) {
            it.mps_mcp_get_project_structure(startingPoint = structureModelRef, nodeDetail = "shape")
        }

        val obj = JsonParser.parseString(response).asJsonObject
        assertFalse("expected error envelope: $response", obj.get("ok").asBoolean)
        val error = obj.get("error").asString
        assertTrue(
            "the rejection must name the value and the allowed set: $error",
            error.contains("'shape'") && error.contains("full") && error.contains("names")
        )
    }

    @Test
    fun `close-project with force runs projectClosing in a write-safe context under a modal`() {
        val target = (mcpEnvironment.createEmptyProject() as MPSProject).also { extraProject = it }
        val targetIdeaProject = target.project
        val writingAllowed = AtomicReference<Boolean?>(null)
        val disposable = Disposer.newDisposable("close-project-f5a-test")
        try {
            ApplicationManager.getApplication().messageBus.connect(disposable)
                .subscribe(ProjectManager.TOPIC, object : ProjectManagerListener {
                    override fun projectClosing(project: Project) {
                        if (project === targetIdeaProject) {
                            writingAllowed.set(TransactionGuard.getInstance().isWritingAllowed)
                        }
                    }
                })
            val modal = Any()
            ApplicationManager.getApplication().invokeAndWait({ LaterInvocator.enterModal(modal) }, ModalityState.nonModal())
            val response = try {
                runToolForProject(target, MPSProjectMcpToolset()) {
                    it.mps_mcp_close_project(force = true)
                }
            } finally {
                ApplicationManager.getApplication().invokeAndWait({ LaterInvocator.leaveModal(modal) }, ModalityState.any())
            }
            val data = expectOk(response)
            assertTrue(data.get("closed").asBoolean)
            assertTrue(data.get("force").asBoolean)
            assertEquals(
                "force close must re-dispatch under the modal's modality so projectClosing runs write-safe",
                true,
                writingAllowed.get(),
            )
            assertTrue("target project must be closed", targetIdeaProject.isDisposed || !targetIdeaProject.isOpen)
        } finally {
            Disposer.dispose(disposable)
        }
    }

    @Test
    fun `close-project non-force timeout reports closePending and completes once the modal closes`() {
        val target = (mcpEnvironment.createEmptyProject() as MPSProject).also { extraProject = it }
        val targetIdeaProject = target.project
        val targetName = targetIdeaProject.name
        val modal = Any()
        var modalEntered = true
        ApplicationManager.getApplication().invokeAndWait({ LaterInvocator.enterModal(modal) }, ModalityState.nonModal())
        try {
            val toolset = MPSProjectMcpToolset(closeProjectTimeoutMs = 200L)
            val response = runToolForProject(target, toolset) {
                it.mps_mcp_close_project(force = false)
            }
            val envelope = JsonParser.parseString(response).asJsonObject
            assertFalse("expected MODAL_BLOCKED envelope: $response", envelope.get("ok").asBoolean)
            assertEquals("MODAL_BLOCKED", envelope.get("code").asString)
            val error = envelope.get("error").asString
            assertTrue("error must say the close is still pending: $error", error.contains("still pending"))
            assertTrue("error must direct the caller to mps_mcp_list_open_projects: $error", error.contains("mps_mcp_list_open_projects"))
            val details = envelope.getAsJsonObject("details")
            assertTrue("MODAL_BLOCKED details must carry closePending=true: $details", details.get("closePending").asBoolean)
            assertTrue("MODAL_BLOCKED details must carry modalDialogOpen=true while modal is open: $details", details.get("modalDialogOpen").asBoolean)
            assertFalse("project must still be open while the modal blocks the EDT", targetIdeaProject.isDisposed)

            val (_, records) = captureLogRecords {
                ApplicationManager.getApplication().invokeAndWait({
                    LaterInvocator.leaveModal(modal)
                    modalEntered = false
                    PlatformTestUtil.dispatchAllEventsInIdeEventQueue()
                }, ModalityState.any())
            }
            assertTrue("the pending close must complete once the modal is left", targetIdeaProject.isDisposed || !targetIdeaProject.isOpen)
            assertTrue(
                "the abandoned close completion must be logged at INFO: ${records.map { "${it.level}: ${it.message}" }}",
                records.any {
                    it.level == Level.INFO &&
                        it.message?.contains("Abandoned close_project for '$targetName' finished after timeout: project closed") == true
                },
            )
        } finally {
            if (modalEntered) {
                ApplicationManager.getApplication().invokeAndWait({ LaterInvocator.leaveModal(modal) }, ModalityState.any())
            }
        }
    }

    @Test
    fun `close-project non-force timeout without a modal dialog reports busy IDE instead of modal prompt`() {
        val target = (mcpEnvironment.createEmptyProject() as MPSProject).also { extraProject = it }
        val toolset = MPSProjectMcpToolset(closeProjectTimeoutMs = 0L)
        val response = runToolForProject(target, toolset) {
            it.mps_mcp_close_project(force = false)
        }
        val envelope = JsonParser.parseString(response).asJsonObject
        assertFalse("expected MODAL_BLOCKED envelope: $response", envelope.get("ok").asBoolean)
        assertEquals("MODAL_BLOCKED", envelope.get("code").asString)
        val error = envelope.get("error").asString
        assertTrue("error must say no active modal dialog was detected: $error", error.contains("no active modal dialog detected"))
        assertTrue("error must say the close is still pending: $error", error.contains("still pending"))
        assertFalse("error must not ask the user to close a blocking modal dialog: $error", error.contains("blocking modal dialog"))
        val details = envelope.getAsJsonObject("details")
        assertTrue("MODAL_BLOCKED details must carry closePending=true: $details", details.get("closePending").asBoolean)
        assertFalse("MODAL_BLOCKED details must carry modalDialogOpen=false when no modal is open: $details", details.get("modalDialogOpen").asBoolean)
    }

    @Test
    fun `list_open_projects rejects unknown top-level keys and tolerates projectPath and JsonNull`() {
        val rejected = JsonParser.parseString(
            callThroughBridge(
                MPSProjectMcpToolset(), "mps_mcp_list_open_projects",
                mapOf("includeClosed" to kotlinx.serialization.json.JsonPrimitive(true)),
            )
        ).asJsonObject
        assertFalse("unknown key on zero-parameter tool must be rejected: $rejected", rejected.get("ok").asBoolean)
        assertEquals("INVALID_REQUEST", rejected.get("code").asString)
        assertEquals(
            listOf("includeClosed"),
            rejected.getAsJsonObject("details").getAsJsonArray("unknownParameters").map { it.asString },
        )
        assertTrue(
            "zero-parameter rejection must state no parameters are accepted: ${rejected.get("error").asString}",
            rejected.get("error").asString.contains("This tool takes no parameters (other than 'projectPath')."),
        )

        val tolerated = callThroughBridge(
            MPSProjectMcpToolset(), "mps_mcp_list_open_projects",
            mapOf(
                "projectPath" to kotlinx.serialization.json.JsonPrimitive("/tmp/ignored-project-path"),
                "includeClosed" to kotlinx.serialization.json.JsonNull,
            ),
        )
        expectOk(tolerated)
    }

    private fun rootNamed(payload: JsonObject, rootName: String): JsonObject =
        payload.getAsJsonArray("rootNodes")?.map { it.asJsonObject }?.singleOrNull { it.get("name").asString == rootName }
            ?: error("root '$rootName' must appear in the dump: $payload")

    private fun childRole(node: JsonObject, role: String): JsonObject =
        node.getAsJsonArray("children").map { it.asJsonObject }.singleOrNull { it.get("role").asString == role }
            ?: error("node must carry a '$role' containment role: $node")

    /** The first containment role of [node] that actually holds children. */
    private fun nonEmptyChildRole(node: JsonObject): JsonObject =
        node.getAsJsonArray("children").map { it.asJsonObject }
            .firstOrNull { (it.getAsJsonArray("nodes")?.size() ?: 0) > 0 || (it.getAsJsonArray("children")?.size() ?: 0) > 0 }
            ?: error("root must have at least one populated containment role: $node")

    /**
     * `mps_mcp_get_project_structure` returns its payload inline when small and as a temp-file
     * path when it exceeds `maxInlineBytes`; the base helper accepts both shapes.
     */
    private fun readJsonObjectFromOkPath(response: String): JsonObject = payloadObjectFromOkData(response)
}
