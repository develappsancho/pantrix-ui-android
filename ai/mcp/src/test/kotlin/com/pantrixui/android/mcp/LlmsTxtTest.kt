package com.pantrixui.android.mcp

import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * `llms.txt` and `llms-full.txt` as the jar carries them: the index is what llmstxt.org says one is, links only what
 * the jar holds and stays small enough to be read whole, and the full file holds every page and the API no page
 * documents.
 */
class LlmsTxtTest {
    private val index = resource("llms.txt")
    private val document: JsonNode = JsonMapper.shared().readTree(resource("pantrix-ui-android.json"))
    private val pages = document.path("pages").values()

    @Test
    fun the_index_opens_with_the_library_s_name_and_what_it_is() {
        assertTrue(index.startsWith("# Pantrix UI Android\n\n> "), index.take(LISTED))
        // A heading below the first is a section of lists, as llmstxt.org has it.
        val headings = index.lines().filter { it.startsWith("#") }
        assertEquals("# Pantrix UI Android", headings.first())
        assertTrue(headings.drop(1).all { it.startsWith("## ") && !it.startsWith("### ") }, headings.toString())
        assertEquals("## Optional", headings.last())
    }

    @Test
    fun the_index_has_every_page_once_under_its_group_and_links_what_the_jar_holds() {
        val links = LINK.findAll(index).map { it.groupValues[2] }.toList()
        links.forEach { link -> resource(link) }
        pages.forEach { page ->
            val path = page.path("path").stringValue()
            assertEquals(1, links.count { it == path }, path)
        }
        val groups = document.path("categories").values().associate { it.path("key").stringValue() to it.path("title").stringValue() }
        var group = ""
        index.lines().forEach { line ->
            if (line.startsWith("## ")) group = line.removePrefix("## ")
            val link = LINK.find(line)?.groupValues?.get(2) ?: return@forEach
            val page = pages.firstOrNull { it.path("path").stringValue() == link } ?: return@forEach
            assertEquals(groups[page.path("category").stringValue()], group, link)
        }
    }

    @Test
    fun the_index_tells_the_rules_as_the_skill_writes_them_and_links_the_skill() {
        val rules = PantrixTools(PantrixDocuments.fromJar()).coreRules().removePrefix("## Core rules").trim()
        assertTrue("keeps to these rules:\n\n$rules\n" in index, index.take(LISTED))
        assertTrue("- [skills/pantrix-ui-android/SKILL.md](skills/pantrix-ui-android/SKILL.md): " in index)
    }

    @Test
    fun the_index_is_small_enough_to_be_read_whole() {
        assertTrue(index.length < INDEX_LIMIT, "llms.txt is ${index.length} characters")
    }

    @Test
    fun the_full_file_holds_every_page_and_the_api_no_page_documents() {
        val full = resource("llms-full.txt")
        pages.forEach { page ->
            val markdown = resource(page.path("path").stringValue())
            assertTrue(markdown in full, page.path("key").stringValue())
        }
        document.path("declarations").values()
            .filter { it.path("pages").isMissingNode }
            .forEach { declaration ->
                val name = (declaration.get("receiver")?.stringValue()?.let { "$it." } ?: "") + declaration.path("name").stringValue()
                assertTrue("\n### $name\n" in full, name)
            }
    }

    private fun resource(path: String): String =
        javaClass.getResource("/pantrix-ui-android/$path")?.readText() ?: fail("The jar has no pantrix-ui-android/$path")

    private companion object {
        /** A link of a list item of the index: its title and its address. */
        val LINK = Regex("""^- \[([^\]]+)]\(([^)]+)\)""", RegexOption.MULTILINE)

        /** How long an index may grow, in characters: some 12,000 tokens, which any assistant reads whole. */
        const val INDEX_LIMIT = 50_000

        const val LISTED = 200
    }
}
