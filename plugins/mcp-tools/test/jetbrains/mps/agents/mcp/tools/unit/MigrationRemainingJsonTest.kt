package jetbrains.mps.agents.mcp.tools.unit

import jetbrains.mps.agents.mcp.tools.*
import jetbrains.mps.agents.mcp.tools.migration.HeadlessMigrations

import com.google.gson.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * Unit tests for [MPSMigrationMcpToolset.remainingJson], the `remaining` block of an APPLY (D252),
 * on built plans. The integration test covers the wiring; these pin the filtering, which the
 * integration fixture cannot tell apart from no filter at all.
 */
class MigrationRemainingJsonTest {

    private val toolset = MPSMigrationMcpToolset()

    private fun script(name: String, vararg affected: String) =
        HeadlessMigrations.PendingScript(name, "ref:$name", "language", "my.lang", 0, true, affected.toList())

    private fun plan(scripts: List<HeadlessMigrations.PendingScript>, versionUpdates: List<String> = emptyList()) =
        HeadlessMigrations.Plan(scripts, emptyList(), versionUpdates, 0, emptyList(), emptyList())

    private fun JsonObject.int(key: String) = get(key).asInt
    private fun JsonObject.names(key: String) = getAsJsonArray(key).map { it.asString }

    @Test
    fun `an unscoped run counts the project and has no outside`() {
        val json = toolset.remainingJson(plan(listOf(script("S", "a"))), null, null)
        assertEquals("project", json.get("scope").asString)
        assertEquals(1, json.int("pendingModuleMigrations"))
        assertFalse(json.has("outsideScope"))
    }

    @Test
    fun `a scoped run keeps only rows and version updates that reach outside the scope`() {
        val project = HeadlessMigrations.PendingWork(
            listOf(
                script("InsideOnly", "in"),
                script("Both", "in", "out1"),
                script("OutsideOnly", "out2"),
            ),
            listOf("in", "out3", "out3"),
        )
        val json = toolset.remainingJson(plan(emptyList()), setOf("in"), project)
        assertEquals("modules", json.get("scope").asString)
        assertEquals("the scoped counts come from the scoped plan", 0, json.int("pendingModuleMigrations"))
        val outside = json.getAsJsonObject("outsideScope")
        assertEquals("a row that also reaches an outside module counts; an inside-only one does not", 2, outside.int("pendingModuleMigrations"))
        assertEquals("an in-scope update is left out, a repeated name counts once", 1, outside.int("modulesToUpdateVersions"))
        assertEquals("only outside modules are named, sorted", listOf("out1", "out2", "out3"), outside.names("modules"))
    }

    @Test
    fun `nothing outside gives zero counts and no modules`() {
        val project = HeadlessMigrations.PendingWork(listOf(script("S", "in")), listOf("in"))
        val outside = toolset.remainingJson(plan(emptyList()), setOf("in"), project).getAsJsonObject("outsideScope")
        assertEquals(0, outside.int("pendingModuleMigrations"))
        assertEquals(0, outside.int("modulesToUpdateVersions"))
        assertEquals(emptyList<String>(), outside.names("modules"))
    }

    @Test
    fun `a failed project recount keeps the scoped counts and leaves outsideScope out`() {
        val json = toolset.remainingJson(plan(listOf(script("S", "in")), listOf("in")), setOf("in"), null)
        assertEquals("modules", json.get("scope").asString)
        assertEquals(1, json.int("pendingModuleMigrations"))
        assertEquals(1, json.int("modulesToUpdateVersions"))
        assertFalse(json.has("outsideScope"))
    }
}
