package com.pantrixui.android.mcp

import com.networknt.schema.InputFormat
import com.networknt.schema.SchemaRegistry
import com.networknt.schema.SpecificationVersion
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The tools a program calls give their answer as data too, over the protocol as a site's search calls them: each
 * lists the shape of its data, and every answer that is no error holds data of that shape, in either language.
 */
class StructuredAnswersTest {
    private val docs = PantrixDocuments.fromJar()
    private val http = PantrixMcpHttp(PantrixMcp.server(docs, PantrixMcp.tools.toSet()), emptySet())
    private val registry = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)

    @Test
    fun the_tools_that_answer_with_data_say_its_shape() = runBlocking {
        val shaped = listed().filterValues { it != null }.keys
        assertEquals(STRUCTURED, shaped)
    }

    @Test
    fun every_answer_of_a_tool_with_data_is_of_its_shape_in_both_languages() = runBlocking {
        val schemas = listed()
        val calls = listOf(
            "search_components" to mapOf("query" to "toast"),
            "search_components" to mapOf("query" to "spaceship"),
            "get_component_metadata" to mapOf("name" to "Snackbar"),
            "search_api" to mapOf("query" to "snackbar"),
            "get_api" to mapOf("name" to "SnackbarDuration"),
            "search_icons" to mapOf("query" to "arrow"),
            "search_documentation" to mapOf("query" to "toast"),
            "list_examples" to mapOf("component" to "Gauge"),
            "list_examples" to emptyMap(),
            "get_example" to mapOf("name" to "GaugePlain")
        )
        listOf("en", "tr").forEach { language ->
            calls.forEach { (tool, arguments) ->
                val result = call(tool, arguments + ("language" to language))
                val said = "$tool $arguments in $language"
                val data = assertNotNull(result["structuredContent"]?.jsonObject, "$said has no data")
                val schema = registry.getSchema(schemas.getValue(tool).toString(), InputFormat.JSON)
                val wrong = schema.validate(data.toString(), InputFormat.JSON)
                assertTrue(wrong.isEmpty(), "$said: ${wrong.take(LISTED).joinToString { it.message }}")
                if (data.containsKey("language")) assertEquals(language, data.getValue("language").jsonPrimitive.content)
            }
        }
    }

    @Test
    fun an_answer_in_turkish_says_its_words_in_turkish_and_its_names_as_they_are() = runBlocking {
        val found = call("search_components", mapOf("query" to "bildirim", "language" to "tr"))
            .getValue("structuredContent").jsonObject
        val snackbar = found.getValue("components").jsonArray.first().jsonObject
        assertEquals("PantrixSnackbarHost", snackbar.getValue("function").jsonPrimitive.content)
        assertTrue(snackbar.getValue("description").jsonPrimitive.content.startsWith("Uygulamanın"), snackbar.toString())
        assertTrue("bildirim" in snackbar.getValue("keywords").jsonArray.map { it.jsonPrimitive.content })
        val english = call("search_components", mapOf("query" to "bildirim")).getValue("structuredContent").jsonObject
        val same = english.getValue("components").jsonArray.first().jsonObject
        assertTrue(same.getValue("description").jsonPrimitive.content.startsWith("A short message"), same.toString())
        assertEquals(found.getValue("total").jsonPrimitive.int, english.getValue("total").jsonPrimitive.int)
    }

    @Test
    fun an_answer_that_is_an_error_holds_no_data() = runBlocking {
        val result = call("get_component_metadata", mapOf("name" to "Buton"))
        assertEquals(true, result["isError"]?.jsonPrimitive?.content?.toBoolean())
        assertNull(result["structuredContent"])
        assertFalse(call("get_api", mapOf("name" to "NoSuchThing")).containsKey("structuredContent"))
    }

    /** Every tool the server lists, with the shape of its data where it says one. */
    private suspend fun listed(): Map<String, JsonObject?> {
        val tools = result(request(1, "tools/list")).getValue("tools").jsonArray.map { it.jsonObject }
        return tools.associate { it.getValue("name").jsonPrimitive.content to it["outputSchema"]?.jsonObject }
    }

    private suspend fun call(
        tool: String,
        arguments: Map<String, String>
    ): JsonObject = result(
        request(
            2,
            "tools/call",
            buildJsonObject {
                put("name", tool)
                putJsonObject("arguments") { arguments.forEach { (name, value) -> put(name, value) } }
            }
        )
    )

    private suspend fun result(body: String): JsonObject {
        val response = http.answer("POST", HEADERS, body)
        assertEquals(200, response.status, response.toString())
        return Json.parseToJsonElement(response.body).jsonObject.getValue("result").jsonObject
    }

    private companion object {
        /** The tools whose answer a program reads as data: a site's search among them. */
        val STRUCTURED = setOf(
            "search_components",
            "get_component_metadata",
            "search_api",
            "get_api",
            "search_icons",
            "search_documentation",
            "list_examples",
            "get_example"
        )

        /** How many of a wrong answer's problems a failure names. */
        const val LISTED = 5

        /** What a client of Streamable HTTP sends with each message. */
        val HEADERS = mapOf("Content-Type" to "application/json", "Accept" to "application/json, text/event-stream")

        fun request(
            id: Int,
            method: String,
            params: JsonObject? = null
        ): String = buildJsonObject {
            put("jsonrpc", "2.0")
            put("id", id)
            put("method", method)
            params?.let { put("params", it) }
        }.toString()
    }
}
