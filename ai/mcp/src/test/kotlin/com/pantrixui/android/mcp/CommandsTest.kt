package com.pantrixui.android.mcp

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.PrintStream
import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** What the jar's commands write: the documents into a folder, the skill into a folder of skills. */
class CommandsTest {
    private val folder: File = Files.createTempDirectory("pantrix-mcp").toFile()
    private val out = ByteArrayOutputStream()
    private val err = ByteArrayOutputStream()
    private val docs = PantrixDocuments.fromJar()

    @AfterTest
    fun removeFolder() {
        folder.deleteRecursively()
    }

    private fun run(vararg args: String): Int = runCommand(args.toList(), PrintStream(out, true), PrintStream(err, true)) { docs }

    @Test
    fun docs_writes_every_document_as_a_site_serves_them() {
        assertEquals(0, run("docs", folder.path))
        docs.files.forEach { path -> assertTrue(File(folder, path).isFile, path) }
        listOf("llms.txt", "llms-full.txt", "pantrix-ui-android.json", "pages/button.md", "CHANGELOG.md").forEach { path ->
            assertTrue(path in docs.files, path)
        }
        assertEquals(docs.text("llms.txt"), File(folder, "llms.txt").readText())
        assertTrue("Wrote ${docs.files.size} documents" in out.toString())
    }

    @Test
    fun skill_writes_the_skill_into_a_folder_of_its_own_name() {
        assertEquals(0, run("skill", folder.path))
        val skill = File(folder, "pantrix-ui-android/SKILL.md")
        assertTrue(skill.isFile)
        val lines = skill.readLines()
        // What the Agent Skills format asks of a skill: its name its folder's, a description of at most 1,024
        // characters, and fewer than 500 lines.
        assertEquals("---", lines.first())
        assertEquals("name: pantrix-ui-android", lines[1])
        val description = lines.first { it.startsWith("description: ") }.removePrefix("description: ")
        assertTrue(description.length <= DESCRIPTION, "${description.length} characters")
        assertTrue(lines.size < LINES, "${lines.size} lines")
    }

    @Test
    fun the_skill_s_references_are_written_with_it_and_every_link_of_it_leads_to_one_of_its_files() {
        assertEquals(0, run("skill", folder.path))
        val skill = File(folder, "pantrix-ui-android")
        val written = skill.walk().filter { it.isFile }.toList()
        assertTrue(written.size > 2, written.toString())
        written.filter { it.extension == "md" }.forEach { file ->
            LINK.findAll(file.readText()).map { it.groupValues[1] }
                .filterNot { "://" in it || it.startsWith("#") }
                .forEach { link -> assertTrue(File(file.parentFile, link.substringBefore('#')).isFile, "${file.name}: $link") }
        }
        // The reference the build writes from the library names every component.
        val components = File(skill, "references/components.md").readText()
        docs.data.components.forEach { assertTrue("`${it.function}`" in components, it.function) }
    }

    @Test
    fun help_lists_the_tools_and_a_wrong_call_is_refused() {
        assertEquals(0, run("--help"))
        assertTrue(PantrixMcp.tools.all { it in out.toString() })
        assertEquals(2, run("docs"))
        assertEquals(2, run("serve"))
        assertTrue("Usage:" in err.toString())
    }

    private companion object {
        const val DESCRIPTION = 1024
        const val LINES = 500

        /** A link of a Markdown text, by its target. */
        val LINK = Regex("""\[[^\]]*]\(([^)\s]+)\)""")
    }
}
