package com.pantrixui.android.mcp

import java.io.File
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The server says which build it is, by the version, the commit and the jar's time; and while the jar it started from
 * is newer on disk, every answer ends with a note that a new session is answered by the newer one.
 */
class ServerBuildTest {
    private val folder: File = Files.createTempDirectory("server-build").toFile()

    @AfterTest
    fun clean() {
        folder.deleteRecursively()
    }

    @Test
    fun the_build_is_said_by_its_version_its_commit_and_its_jar_s_time() {
        val jar = jarWrittenAt(BUILT)
        val build = ServerBuild("0.1.2-SNAPSHOT", "7f42363d", jar)
        assertEquals("0.1.2-SNAPSHOT+7f42363d.20261110T1231Z", build.versionWithBuild)
        assertEquals("Pantrix UI Android 0.1.2-SNAPSHOT, commit 7f42363d, built 2026-11-10 12:31 UTC", build.words)
    }

    @Test
    fun what_is_not_known_is_left_out() {
        val build = ServerBuild("0.1.2-SNAPSHOT", commit = null, jar = null)
        assertEquals("0.1.2-SNAPSHOT", build.versionWithBuild)
        assertEquals("Pantrix UI Android 0.1.2-SNAPSHOT", build.words)
        assertNull(build.newerJarNote())
        assertEquals("An answer.", build.noted("An answer."))
    }

    @Test
    fun a_jar_written_again_under_the_server_ends_every_answer_with_a_note() {
        val jar = jarWrittenAt(BUILT)
        val build = ServerBuild("0.1.2-SNAPSHOT", "7f42363d", jar)
        assertNull(build.newerJarNote(), "the jar it started from")
        assertEquals("An answer.", build.noted("An answer."))
        jar.setLastModified(BUILT + HOUR)
        val noted = build.noted("An answer.")
        assertTrue(noted.startsWith("An answer.\n\nNote: this answer comes from an older build"), noted)
        assertTrue("(Pantrix UI Android 0.1.2-SNAPSHOT, commit 7f42363d, built 2026-11-10 12:31 UTC)" in noted, noted)
        assertTrue("on 2026-11-10 13:31 UTC: start a new session, or reconnect the server" in noted, noted)
    }

    @Test
    fun the_server_s_own_build_runs_from_no_jar_in_a_test() {
        val build = ServerBuild.of("0.1.2-SNAPSHOT")
        assertNull(build.newerJarNote())
        assertTrue(build.versionWithBuild.startsWith("0.1.2-SNAPSHOT"), build.versionWithBuild)
    }

    private fun jarWrittenAt(time: Long): File = File(folder, "mcp-all.jar").apply {
        writeText("jar")
        setLastModified(time)
    }

    private companion object {
        /** 2026-11-10 12:31 UTC. */
        const val BUILT = 1_794_313_860_000L
        const val HOUR = 3_600_000L
    }
}
