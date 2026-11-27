package com.pantrixui.android.mcp

import java.io.File
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Properties

/**
 * Which build of the server is answering: the library's version its documents are of, the commit it was built from,
 * and when its jar was written; and whether a newer jar has been written where it was started from since.
 *
 * An assistant starts the server once for a session and keeps it, so a jar built again under a running server is not
 * read until the next session, and the server goes on answering from the documents it started with. It therefore says
 * which build it is, in the version of its name and at the head of the changelog, and, while the jar it was started
 * from is newer on disk than it was then, ends every answer with a note that a new session is answered by the newer
 * one.
 *
 * @property version the library's version the documents are of.
 * @property commit the commit the server was built from, `-dirty` after it where the tree had changes of its own, or
 *   null where it was built outside a repository.
 * @param jar the jar the server runs from, or null where it runs from classes, as in a test, or from inside another
 *   jar, as on a site.
 */
internal class ServerBuild(
    val version: String,
    val commit: String?,
    private val jar: File?
) {
    /** When the jar was written as the server started, or null where it runs from no jar of its own. */
    private val builtAt: Long? = jar?.writtenAt()

    /** The version a client is told, with the commit and the jar's time after it, as a version's build metadata. */
    val versionWithBuild: String
        get() {
            val metadata = listOfNotNull(commit, builtAt?.let { STAMP.format(Instant.ofEpochMilli(it)) })
            return if (metadata.isEmpty()) version else version + "+" + metadata.joinToString(".")
        }

    /** The build in words: "Pantrix UI Android 0.1.0-SNAPSHOT, commit 7f42363d, built 2026-11-27 12:31 UTC". */
    val words: String
        get() = listOfNotNull(
            "Pantrix UI Android $version",
            commit?.let { "commit $it" },
            builtAt?.let { "built " + SAID.format(Instant.ofEpochMilli(it)) }
        ).joinToString(", ")

    /**
     * What every answer ends with while the jar on disk is newer than the one the server started from, or null while
     * it is not, or where the server runs from no jar of its own.
     */
    fun newerJarNote(): String? {
        val started = builtAt ?: return null
        val now = jar?.writtenAt() ?: return null
        if (now <= started) return null
        return "Note: this answer comes from an older build of the Pantrix UI Android MCP server ($words). A newer " +
            "build was written to its jar on ${SAID.format(Instant.ofEpochMilli(now))}: start a new session, or " +
            "reconnect the server, to be answered from it."
    }

    /** [text] with [newerJarNote] after it, where there is one. */
    fun noted(text: String): String = newerJarNote()?.let { "$text\n\n$it" } ?: text

    internal companion object {
        /** The resource the build writes the commit into. */
        const val RESOURCE = "com/pantrixui/android/mcp/server-build.properties"

        private val STAMP = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmm'Z'").withZone(ZoneOffset.UTC)
        private val SAID = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm 'UTC'").withZone(ZoneOffset.UTC)

        /** This server's build: the commit from what the build wrote, and the jar this class was loaded from. */
        fun of(version: String): ServerBuild = ServerBuild(version, commitWritten(), jarOfTheServer())

        private fun commitWritten(): String? = ServerBuild::class.java.classLoader.getResourceAsStream(RESOURCE)
            ?.use { stream -> Properties().apply { load(stream) }.getProperty("commit") }
            ?.trim()
            ?.takeIf { it.isNotEmpty() }

        /** The jar the server's classes come from, where they come from a jar file of its own. */
        private fun jarOfTheServer(): File? = runCatching {
            val location = ServerBuild::class.java.protectionDomain?.codeSource?.location ?: return null
            if (location.protocol != "file") return null
            File(location.toURI()).takeIf { it.isFile && it.name.endsWith(".jar") }
        }.getOrNull()

        private fun File.writtenAt(): Long? = lastModified().takeIf { it > 0 }
    }
}
