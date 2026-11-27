package com.pantrixui.android.mcp

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonObject
import java.io.File
import java.util.Collections
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * The server as an assistant runs it: the jar a process of its own, spoken to in JSON-RPC over its standard input and
 * output. Its standard output carries the protocol and nothing else, which is what keeps a client from failing on a
 * line it cannot read.
 */
class StdioProtocolTest {
    private val jar = File(System.getProperty("pantrix.mcp.jar") ?: fail("The test is given no -Dpantrix.mcp.jar"))

    @Test
    fun the_server_answers_over_stdio_and_writes_nothing_but_the_protocol() {
        Client(jar).use { client ->
            val initialized = client.initialize().getValue("result").jsonObject
            val info = initialized.getValue("serverInfo").jsonObject
            assertEquals("pantrix-ui-android", info.getValue("name").jsonPrimitive.content)
            // A jar says which build it is after the library's version: when it was written, and its commit.
            val version = info.getValue("version").jsonPrimitive.content
            assertTrue(Regex("""\+([0-9a-f]{8,}(-dirty)?\.)?\d{8}T\d{4}Z$""").containsMatchIn(version), version)
            assertEquals(PantrixMcp.tools, client.names("tools/list", "tools", "name"))
            assertEquals(
                listOf(
                    "pantrix://components",
                    "pantrix://api",
                    "pantrix://examples",
                    "pantrix://documentation",
                    "pantrix://icons",
                    "pantrix://llms.txt",
                    "pantrix://llms-full.txt",
                    "pantrix://schema",
                    "pantrix://skill"
                ),
                client.names("resources/list", "resources", "uri")
            )
            assertEquals(
                listOf("find_component_for_use_case", "implement_screen", "write_ui_test"),
                client.names("prompts/list", "prompts", "name")
            )
            val called = client.call("search_components", buildJsonObject { put("query", "toast") })
            assertTrue("**Snackbar**" in called, called)
            val index = client.request("resources/read", buildJsonObject { put("uri", "pantrix://llms.txt") })
                .getValue("result").jsonObject.getValue("contents").jsonArray.first().jsonObject
            assertTrue(index.getValue("text").jsonPrimitive.content.startsWith("# Pantrix UI Android\n"))
            val prompt = client.request(
                "prompts/get",
                buildJsonObject {
                    put("name", "find_component_for_use_case")
                    putJsonObject("arguments") { put("use_case", "a toast that offers undo") }
                }
            ).getValue("result").jsonObject.getValue("messages").jsonArray.first().jsonObject
            val text = prompt.getValue("content").jsonObject.getValue("text").jsonPrimitive.content
            assertTrue("**Snackbar**" in text && "## Core rules" in text, text)
            assertEquals(0, client.finish())
            assertEquals(client.answered, client.stdout.size, "stdout: ${client.stdout}")
            client.stdout.forEach { line ->
                assertEquals("2.0", Json.parseToJsonElement(line).jsonObject.getValue("jsonrpc").jsonPrimitive.content)
            }
        }
    }

    @Test
    fun a_client_that_closes_its_end_at_once_gets_its_answers_and_the_server_leaves() {
        Client(jar).use { client ->
            // Every message and the end of the input together, as `printf … | java -jar` sends them.
            client.sendAll(
                listOf(
                    client.message("initialize", 1, Client.INITIALIZE),
                    client.message("notifications/initialized"),
                    client.message("tools/list", 2)
                )
            )
            assertEquals(0, client.finish())
            val ids = client.stdout.map { Json.parseToJsonElement(it).jsonObject["id"]?.jsonPrimitive?.intOrNull }
            assertEquals(listOf(1, 2), ids, "stdout: ${client.stdout}")
        }
    }

    @Test
    fun the_tools_it_is_given_are_the_only_ones_it_offers() {
        Client(jar, "--tools", "search_components,get_rules").use { client ->
            client.initialize()
            assertEquals(listOf("search_components", "get_rules"), client.names("tools/list", "tools", "name"))
            val refused = client.request("tools/call", buildJsonObject { put("name", "get_component") })
            assertTrue(
                "error" in refused || refused.getValue("result").jsonObject["isError"]?.jsonPrimitive?.content == "true",
                refused.toString()
            )
            assertEquals(0, client.finish())
        }
    }

    @Test
    fun a_tool_it_does_not_have_is_refused_before_it_starts() {
        Client(jar, "--tools", "search_components,nope").use { client ->
            assertEquals(2, client.finish())
            assertEquals(emptyList(), client.stdout)
            assertTrue("No tools called nope" in client.errors, client.errors)
        }
    }

    /** A client of the server, in a process of its own. */
    private class Client(
        jar: File,
        vararg args: String
    ) : AutoCloseable {
        private val process = ProcessBuilder(listOf(java, "-jar", jar.path) + args).start()
        private val writer = process.outputStream.bufferedWriter()
        private val lines = LinkedBlockingQueue<String>()

        /** Every line the server wrote to its standard output, in order. */
        val stdout: MutableList<String> = Collections.synchronizedList(mutableListOf())

        private val errorText = StringBuffer()
        private val reading = thread(isDaemon = true) {
            process.inputStream.bufferedReader().forEachLine { line ->
                stdout += line
                lines.put(line)
            }
        }
        private val readingErrors = thread(isDaemon = true) {
            process.errorStream.bufferedReader().forEachLine { errorText.appendLine(it) }
        }
        private var id = 0

        /** How many requests the server answered. */
        var answered = 0
            private set

        val errors: String get() = errorText.toString()

        fun initialize(): JsonObject = request("initialize", INITIALIZE).also {
            send(
                buildJsonObject {
                    put("jsonrpc", "2.0")
                    put("method", "notifications/initialized")
                }
            )
        }

        fun request(
            method: String,
            params: JsonObject? = null
        ): JsonObject {
            val asked = ++id
            send(
                buildJsonObject {
                    put("jsonrpc", "2.0")
                    put("id", asked)
                    put("method", method)
                    params?.let { put("params", it) }
                }
            )
            while (true) {
                val line = lines.poll(TIMEOUT, TimeUnit.SECONDS) ?: fail("No answer to $method in $TIMEOUT s: $errors")
                val message = Json.parseToJsonElement(line).jsonObject
                if (message["id"]?.jsonPrimitive?.intOrNull == asked) {
                    answered++
                    return message
                }
            }
        }

        /** What a list request answers, by one field of each of its items. */
        fun names(
            method: String,
            list: String,
            field: String
        ): List<String> = request(method).getValue("result").jsonObject.getValue(list).jsonArray
            .map { it.jsonObject.getValue(field).jsonPrimitive.content }

        /** The text a tool answers with. */
        fun call(
            tool: String,
            arguments: JsonObject
        ): String = request(
            "tools/call",
            buildJsonObject {
                put("name", tool)
                put("arguments", arguments)
            }
        ).getValue("result").jsonObject.getValue("content").jsonArray.first().jsonObject.getValue("text").jsonPrimitive.content

        /** Closes the client's end and waits for the server to leave: the code it exits with. */
        fun finish(): Int {
            runCatching { writer.close() }
            if (!process.waitFor(TIMEOUT, TimeUnit.SECONDS)) fail("The server did not leave when its input closed")
            reading.join(TimeUnit.SECONDS.toMillis(TIMEOUT))
            readingErrors.join(TimeUnit.SECONDS.toMillis(TIMEOUT))
            return process.exitValue()
        }

        /** A message of the protocol: a request where it has an [id], a notification where it has none. */
        fun message(
            method: String,
            id: Int? = null,
            params: JsonObject? = null
        ): JsonObject = buildJsonObject {
            put("jsonrpc", "2.0")
            id?.let { put("id", it) }
            put("method", method)
            params?.let { put("params", it) }
        }

        /** Writes every one of [messages] and closes the client's end, without waiting for an answer. */
        fun sendAll(messages: List<JsonObject>) {
            messages.forEach { message ->
                writer.write(message.toString())
                writer.newLine()
            }
            writer.close()
        }

        private fun send(message: JsonObject) {
            writer.write(message.toString())
            writer.newLine()
            writer.flush()
        }

        override fun close() {
            process.destroyForcibly()
        }

        companion object {
            /** How long the server has for an answer, in seconds: reading the documents first takes the longest. */
            private const val TIMEOUT = 30L

            /** What a client says of itself when it opens a session. */
            val INITIALIZE = buildJsonObject {
                put("protocolVersion", "2025-11-25")
                putJsonObject("capabilities") {}
                putJsonObject("clientInfo") {
                    put("name", "test")
                    put("version", "1")
                }
            }

            private val java: String = File(System.getProperty("java.home"), "bin/java").path
        }
    }
}
