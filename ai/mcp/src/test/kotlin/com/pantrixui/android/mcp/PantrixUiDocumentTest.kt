package com.pantrixui.android.mcp

import com.networknt.schema.Error
import com.networknt.schema.InputFormat
import com.networknt.schema.SchemaLocation
import com.networknt.schema.SchemaRegistry
import com.networknt.schema.SpecificationVersion
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import tools.jackson.databind.node.ObjectNode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * The documents the build writes for coding assistants, as the jar carries them: `pantrix-ui-android.json` is what its
 * schema says, what one part of it names another part has, and every page and every module has its Markdown.
 */
class PantrixUiDocumentTest {
    private val schemaText = resource("pantrix-ui-android.schema.json")
    private val documentText = resource("pantrix-ui-android.json")
    private val document: JsonNode = JsonMapper.shared().readTree(documentText)
    private val registry = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)

    @Test
    fun the_schema_is_a_json_schema_of_2020_12() {
        val meta = registry.getSchema(SchemaLocation.of(SpecificationVersion.DRAFT_2020_12.dialectId))
        assertNone(meta.validate(schemaText, InputFormat.JSON), "The schema")
    }

    @Test
    fun the_document_is_what_its_schema_says() {
        val schema = registry.getSchema(schemaText, InputFormat.JSON)
        assertNone(schema.validate(documentText, InputFormat.JSON), "pantrix-ui-android.json")
    }

    /** The same document in Turkish is what the same schema says, and each of its pages has its Markdown in Turkish. */
    @Test
    fun the_document_in_turkish_is_what_its_schema_says() {
        val turkish = resource("tr/pantrix-ui-android.json")
        assertNone(registry.getSchema(schemaText, InputFormat.JSON).validate(turkish, InputFormat.JSON), "tr/pantrix-ui-android.json")
        val tree = JsonMapper.shared().readTree(turkish)
        assertEquals(document.path("components").size(), tree.path("components").size())
        tree.path("pages").values().forEach { page ->
            val path = page.path("path").stringValue()
            assertTrue(path.startsWith("tr/pages/"), path)
            assertTrue(resource(path).startsWith("# ${page.path("title").stringValue()}\n"), path)
        }
        document.path("library").path("modules").values().forEach { module ->
            assertTrue(resource("tr/api/${module.path("name").stringValue()}.md").startsWith("# "))
        }
    }

    @Test
    fun the_schema_knows_every_field_and_asks_for_what_is_needed() {
        val schema = registry.getSchema(schemaText, InputFormat.JSON)
        val unknown = JsonMapper.shared().readTree(documentText) as ObjectNode
        val member = unknown.path("declarations").values().first { it.path("members").size() > 0 }.path("members")[0]
        (member as ObjectNode).put("unknown", true)
        assertTrue(schema.validate(unknown).any { "unknown" in it.message }, "A member's field the schema does not know")
        val missing = JsonMapper.shared().readTree(documentText) as ObjectNode
        (missing.path("components")[0] as ObjectNode).remove("page")
        assertTrue(schema.validate(missing).any { "page" in it.message }, "A component without its page")
    }

    @Test
    fun what_one_part_names_another_part_has() {
        val declarations = document.path("declarations").values()
        val ids = declarations.flatMap { typeIdsOf(it) + it.path("id").stringValue() }.toSet()
        val pages = document.path("pages").values().map { it.path("key").stringValue() }.toSet()
        val missing = buildList {
            document.path("pages").values().forEach { page ->
                page.path("api").values().map { it.stringValue() }.filter { it !in ids }.forEach { add("page api $it") }
            }
            document.path("components").values().forEach { component ->
                val named = listOf(component.path("declaration")) + component.path("overloads").values() +
                    component.path("parts").values()
                named.map { it.stringValue() }.filter { it !in ids }.forEach { add("component $it") }
                component.path("page").stringValue().takeIf { it !in pages }?.let { add("page $it") }
            }
            declarations.forEach { declaration ->
                declaration.path("pages").values().map { it.stringValue() }.filter { it !in pages }.forEach { add("page $it") }
                refsOf(declaration).filter { it !in ids }.forEach { add("ref $it") }
            }
        }
        assertEquals(emptyList(), missing)
    }

    @Test
    fun every_page_and_every_module_has_its_markdown() {
        document.path("pages").values().forEach { page ->
            val markdown = resource(page.path("path").stringValue())
            assertTrue(markdown.startsWith("# ${page.path("title").stringValue()}\n"), page.path("key").stringValue())
        }
        document.path("library").path("modules").values().forEach { module ->
            val markdown = resource("api/${module.path("name").stringValue()}.md")
            assertTrue(markdown.startsWith("# ${module.path("artifact").stringValue()}\n"), module.path("name").stringValue())
        }
    }

    @Test
    fun every_component_is_the_primary_overload_of_one_declaration() {
        val components = document.path("components").values().map { it.path("declaration").stringValue() }
        val declared = document.path("declarations").values().filter { it.has("component") }.map { it.path("id").stringValue() }
        assertTrue(components.isNotEmpty())
        assertEquals(declared.sorted(), components.sorted())
    }

    /** The ids of the types inside [declaration], as the document names them. */
    private fun typeIdsOf(declaration: JsonNode): List<String> = declaration.path("members").values().flatMap { member ->
        listOfNotNull(member.get("id")?.stringValue()) + typeIdsOf(member)
    }

    /** What the parameters of [declaration] and of its members name of the library's types. */
    private fun refsOf(declaration: JsonNode): List<String> {
        val parameters = declaration.path("parameters").values() +
            declaration.path("constructors").values().flatMap { it.path("parameters").values() }
        val members = declaration.path("members").values() + declaration.path("companion").values()
        return parameters.mapNotNull { it.get("ref")?.stringValue() } + members.flatMap { refsOf(it) }
    }

    private fun assertNone(
        errors: List<Error>,
        what: String
    ) {
        if (errors.isNotEmpty()) {
            fail("$what has ${errors.size} errors:\n" + errors.take(LISTED).joinToString("\n"))
        }
    }

    private fun resource(path: String): String =
        javaClass.getResource("/pantrix-ui-android/$path")?.readText() ?: fail("The jar has no pantrix-ui-android/$path")

    private companion object {
        /** How many errors a failure lists. */
        const val LISTED = 30
    }
}
