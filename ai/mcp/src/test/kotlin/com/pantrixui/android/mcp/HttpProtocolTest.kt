package com.pantrixui.android.mcp

import io.modelcontextprotocol.kotlin.sdk.server.Server
import io.modelcontextprotocol.kotlin.sdk.server.ServerOptions
import io.modelcontextprotocol.kotlin.sdk.types.Implementation
import io.modelcontextprotocol.kotlin.sdk.types.ServerCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.milliseconds

/**
 * The server over Streamable HTTP as a site serves it: each request handed to [PantrixMcpHttp.answer] as the site's
 * own server receives it, and answered on its own, with no session between two of them.
 */
class HttpProtocolTest {
    private val docs = PantrixDocuments.fromJar()
    private val server = PantrixMcp.server(docs, PantrixMcp.tools.toSet())
    private val pages = PantrixTools(docs)
    private val http = PantrixMcpHttp(server, setOf("pantrixui.com"))

    @Test
    fun the_server_answers_each_post_on_its_own() = runBlocking {
        val initialized = post(request(1, "initialize", initialize()))
        assertEquals(200, initialized.status)
        assertEquals("application/json", initialized.headers["Content-Type"])
        assertNull(initialized.headers.keys.firstOrNull { it.equals("Mcp-Session-Id", ignoreCase = true) })
        val info = result(initialized).getValue("serverInfo").jsonObject
        assertEquals("pantrix-ui-android", info.getValue("name").jsonPrimitive.content)
        val notified = post(notification("notifications/initialized"))
        assertEquals(202, notified.status)
        assertEquals("", notified.body)
        // Every later request comes on a session of its own, which was never initialised, as a stateless client sends.
        val listed = post(request(2, "tools/list"), "MCP-Protocol-Version" to "2025-11-25")
        val tools = result(listed).getValue("tools").jsonArray.map { it.jsonObject.getValue("name").jsonPrimitive.content }
        assertEquals(PantrixMcp.tools, tools)
        assertTrue("**Snackbar**" in text(post(call(3, "search_components", "query", "toast"))))
        val index = result(post(request(4, "resources/read", buildJsonObject { put("uri", "pantrix://llms.txt") })))
            .getValue("contents").jsonArray.first().jsonObject.getValue("text").jsonPrimitive.content
        assertTrue(index.startsWith("# Pantrix UI Android\n"))
        val prompt = result(
            post(
                request(
                    5,
                    "prompts/get",
                    buildJsonObject {
                        put("name", "find_component_for_use_case")
                        putJsonObject("arguments") { put("use_case", "a toast that offers undo") }
                    }
                )
            )
        )
        assertTrue("**Snackbar**" in prompt.toString())
        assertEquals(emptyMap(), server.sessions, "A stateless session is closed once its request is answered")
    }

    @Test
    fun a_list_of_messages_is_answered_with_a_list_in_its_order() = runBlocking {
        val body = buildJsonArray {
            add(Json.parseToJsonElement(call(7, "get_component", "name", "DatePicker")))
            add(Json.parseToJsonElement(notification("notifications/initialized")))
            add(Json.parseToJsonElement(call(8, "get_component", "name", "Button")))
        }
        val answered = Json.parseToJsonElement(post(body.toString()).body).jsonArray
        assertEquals(listOf(7, 8), answered.map { it.jsonObject.getValue("id").jsonPrimitive.int })
        assertEquals(pages.getComponent("DatePicker").text, textOf(answered[0]))
        assertEquals(pages.getComponent("Button").text, textOf(answered[1]))
    }

    @Test
    fun clients_that_ask_at_once_with_the_same_id_each_get_their_own_answer() = runBlocking {
        val names = listOf("Button", "DatePicker", "Snackbar", "Sheet", "Select", "Checkbox", "Switch", "Tabs")
        val answers = withContext(Dispatchers.Default) {
            names.map { name -> async { name to text(post(call(1, "get_component", "name", name))) } }.awaitAll()
        }
        answers.forEach { (name, page) -> assertEquals(pages.getComponent(name).text, page, name) }
        assertEquals(emptyMap(), server.sessions)
    }

    @Test
    fun what_is_not_a_message_of_the_protocol_is_refused_before_it_reaches_the_server() = runBlocking {
        val get = http.answer("GET", mapOf("Accept" to "text/event-stream"), "")
        assertEquals(405, get.status)
        assertEquals("POST", get.headers["Allow"])
        assertEquals(-32000, code(get))
        assertEquals(403, post(request(1, "tools/list"), "Origin" to "https://elsewhere.example").status)
        assertEquals(200, post(request(1, "tools/list"), "origin" to "https://pantrixui.com:443").status)
        assertEquals(415, post(request(1, "tools/list"), "Content-Type" to "text/plain").status)
        assertEquals(406, post(request(1, "tools/list"), "Accept" to "text/html").status)
        assertEquals(200, post(request(1, "tools/list"), "Accept" to "*/*").status)
        assertEquals(400, post(request(1, "tools/list"), "MCP-Protocol-Version" to "2020-01-01").status)
        val broken = post("{\"jsonrpc\": ")
        assertEquals(400, broken.status)
        assertEquals(-32700, code(broken))
        assertEquals(400, post("[]").status)
        assertEquals(400, post("\"tools/list\"").status)
        val large = post(request(1, "tools/list", buildJsonObject { put("pad", "x".repeat(PantrixMcpHttp.MAX_BODY)) }))
        assertEquals(413, large.status)
        assertEquals(emptyMap(), server.sessions)
    }

    @Test
    fun the_tools_it_is_given_are_the_only_ones_it_offers() = runBlocking {
        val only = PantrixMcp.http(only = setOf("get_rules"))
        val listed = only.answer("POST", HEADERS, request(1, "tools/list"))
        assertEquals(
            listOf("get_rules"),
            result(listed).getValue("tools").jsonArray.map { it.jsonObject.getValue("name").jsonPrimitive.content }
        )
        val origin = HEADERS + ("Origin" to "https://pantrixui.com")
        assertEquals(403, only.answer("POST", origin, request(1, "tools/list")).status)
        assertEquals(200, PantrixMcp.http(setOf("PantrixUI.com")).answer("POST", origin, request(1, "tools/list")).status)
    }

    @Test
    fun a_request_the_server_does_not_answer_in_time_is_answered_with_an_error() = runBlocking {
        val slow = Server(
            Implementation("slow", "1"),
            ServerOptions(ServerCapabilities(tools = ServerCapabilities.Tools(listChanged = false)))
        )
        slow.addTool("wait", "Never answers.") { awaitCancellation() }
        val answered = PantrixMcpHttp(slow, emptySet(), timeout = 200.milliseconds)
            .answer("POST", HEADERS, call(9, "wait", "x", "y"))
        assertEquals(200, answered.status)
        val error = Json.parseToJsonElement(answered.body).jsonObject
        assertEquals(9, error.getValue("id").jsonPrimitive.int)
        assertEquals(-32001, error.getValue("error").jsonObject.getValue("code").jsonPrimitive.int)
        assertEquals(emptyMap(), slow.sessions)
    }

    private suspend fun post(
        body: String,
        vararg headers: Pair<String, String>
    ): PantrixMcpHttp.Response {
        val given = headers.toMap()
        val kept = HEADERS.filterKeys { name -> given.keys.none { it.equals(name, ignoreCase = true) } }
        return http.answer("POST", kept + given, body)
    }

    private fun result(response: PantrixMcpHttp.Response): JsonObject {
        assertEquals(200, response.status, response.toString())
        return Json.parseToJsonElement(response.body).jsonObject.getValue("result").jsonObject
    }

    private fun text(response: PantrixMcpHttp.Response): String = textOf(Json.parseToJsonElement(response.body))

    private fun textOf(message: JsonElement): String = message.jsonObject.getValue("result").jsonObject
        .getValue("content").jsonArray.first().jsonObject.getValue("text").jsonPrimitive.content

    private fun code(response: PantrixMcpHttp.Response): Int =
        Json.parseToJsonElement(response.body).jsonObject.getValue("error").jsonObject.getValue("code").jsonPrimitive.int

    private companion object {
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

        fun notification(method: String): String = buildJsonObject {
            put("jsonrpc", "2.0")
            put("method", method)
        }.toString()

        fun call(
            id: Int,
            tool: String,
            argument: String,
            value: String
        ): String = request(
            id,
            "tools/call",
            buildJsonObject {
                put("name", tool)
                putJsonObject("arguments") { put(argument, value) }
            }
        )

        fun initialize(): JsonObject = buildJsonObject {
            put("protocolVersion", "2025-11-25")
            putJsonObject("capabilities") {}
            putJsonObject("clientInfo") {
                put("name", "test")
                put("version", "1")
            }
        }
    }
}
