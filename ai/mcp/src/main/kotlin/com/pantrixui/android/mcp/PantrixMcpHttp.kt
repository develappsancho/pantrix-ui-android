package com.pantrixui.android.mcp

import io.modelcontextprotocol.kotlin.sdk.server.Server
import io.modelcontextprotocol.kotlin.sdk.shared.AbstractTransport
import io.modelcontextprotocol.kotlin.sdk.shared.TransportSendOptions
import io.modelcontextprotocol.kotlin.sdk.types.JSONRPCError
import io.modelcontextprotocol.kotlin.sdk.types.JSONRPCMessage
import io.modelcontextprotocol.kotlin.sdk.types.JSONRPCRequest
import io.modelcontextprotocol.kotlin.sdk.types.JSONRPCResponse
import io.modelcontextprotocol.kotlin.sdk.types.McpJson
import io.modelcontextprotocol.kotlin.sdk.types.RPCError
import io.modelcontextprotocol.kotlin.sdk.types.RequestId
import io.modelcontextprotocol.kotlin.sdk.types.SUPPORTED_PROTOCOL_VERSIONS
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import java.net.URI
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * Pantrix UI Android's MCP server over Streamable HTTP, for a site that serves it at an address of its own, such as
 * `https://pantrixui.com/mcp/android`: an assistant is then given the address, and needs neither Java nor the jar.
 *
 * It belongs to no web framework. The site's own server, Spring Boot, Ktor or a servlet, hands each request made to
 * the address to [answer] and writes back the [Response] it gets. The server is stateless: every POST is answered on
 * its own, in JSON, with no session and no stream, which is all a server that only answers needs. A GET, which would
 * open a stream for the server's own messages, and a DELETE, which would end a session, are refused, as the protocol
 * allows.
 *
 * The protocol asks a server to refuse a request from a web page it does not trust, so that a page cannot reach a
 * server through the browser of someone who reads it: a request whose `Origin` header names a host other than
 * [origins] is refused. A request with no `Origin`, which is what an assistant's own process sends, is answered.
 */
public class PantrixMcpHttp internal constructor(
    private val server: Server,
    private val origins: Set<String>,
    private val timeout: Duration = TIMEOUT
) {
    /**
     * Answers one HTTP request made to the server's address.
     *
     * @param method the request's method, `POST` for every message of the protocol.
     * @param headers the request's headers, by their names in any case.
     * @param body the request's body, as text.
     */
    public suspend fun answer(
        method: String,
        headers: Map<String, String>,
        body: String
    ): Response {
        val header = headers.mapKeys { (name, _) -> name.lowercase() }
        return refusal(method, header) ?: answerPost(body)
    }

    /** Why the request is refused before its body is read, or null when it is not. */
    private fun refusal(
        method: String,
        header: Map<String, String>
    ): Response? {
        val origin = header["origin"]
        val accept = header["accept"]
        val type = header["content-type"]
        val version = header["mcp-protocol-version"]
        return when {
            origin != null && hostOf(origin) !in origins -> {
                refused(FORBIDDEN, CONNECTION_CLOSED, "Forbidden: a page of $origin may not call this server")
            }

            !method.equals("POST", ignoreCase = true) -> {
                refused(METHOD_NOT_ALLOWED, CONNECTION_CLOSED, "Method not allowed: the server answers POST alone")
                    .with("Allow", "POST")
            }

            accept != null && !acceptsJson(accept) -> {
                refused(NOT_ACCEPTABLE, CONNECTION_CLOSED, "Not acceptable: the server answers in application/json")
            }

            type == null || !type.substringBefore(';').trim().equals(JSON, ignoreCase = true) -> {
                refused(UNSUPPORTED_MEDIA_TYPE, CONNECTION_CLOSED, "Unsupported media type: a body is application/json")
            }

            version != null && version !in SUPPORTED_PROTOCOL_VERSIONS -> {
                val supported = SUPPORTED_PROTOCOL_VERSIONS.joinToString()
                refused(BAD_REQUEST, CONNECTION_CLOSED, "Bad request: protocol version $version is not one of $supported")
            }

            else -> {
                null
            }
        }
    }

    private suspend fun answerPost(body: String): Response {
        if (body.encodeToByteArray().size > MAX_BODY) {
            return refused(PAYLOAD_TOO_LARGE, INVALID_REQUEST, "Invalid request: the body is over $MAX_BODY bytes")
        }
        val element = runCatching { McpJson.parseToJsonElement(body) }
            .getOrElse { return refused(BAD_REQUEST, PARSE_ERROR, "Parse error: ${it.message}") }
        val messages = runCatching {
            when (element) {
                is JsonObject -> listOf(McpJson.decodeFromJsonElement<JSONRPCMessage>(element))
                is JsonArray -> McpJson.decodeFromJsonElement(MESSAGES, element)
                else -> null
            }
        }.getOrNull()
        if (messages.isNullOrEmpty()) {
            return refused(BAD_REQUEST, INVALID_REQUEST, "Invalid request: the body is a message or a list of them")
        }
        val requests = messages.filterIsInstance<JSONRPCRequest>()
        val exchange = Exchange(requests.map { it.id })
        val session = server.createSession(exchange)
        try {
            // A session that was never initialised runs a handler in the delivering coroutine, and one that was
            // runs it beside it: the wait covers both.
            val answered = withTimeoutOrNull(timeout) {
                messages.forEach { exchange.deliver(it) }
                requests.map { exchange.answerTo(it.id) }
            } ?: requests.map { request ->
                exchange.answeredOrNull(request.id)
                    ?: JSONRPCError(request.id, RPCError(REQUEST_TIMEOUT, "Request timeout: no answer in $timeout"))
            }
            if (requests.isEmpty()) return Response(ACCEPTED, emptyMap(), "")
            val text = if (element is JsonArray) {
                McpJson.encodeToString(MESSAGES, answered)
            } else {
                McpJson.encodeToString(JSONRPCMessage.serializer(), answered.single())
            }
            return Response(OK, mapOf(CONTENT_TYPE to JSON), text)
        } finally {
            // A stateless session serves one request: closing it takes it out of the server's sessions.
            session.close()
        }
    }

    /**
     * What the site writes back for a request.
     *
     * @property status the HTTP status.
     * @property headers the headers the answer carries, `Content-Type` among them where it has a body.
     * @property body the answer's body: a message of the protocol, a list of them, or nothing.
     */
    public class Response(
        public val status: Int,
        public val headers: Map<String, String>,
        public val body: String
    ) {
        internal fun with(
            name: String,
            value: String
        ): Response = Response(status, headers + (name to value), body)

        override fun toString(): String = "$status $headers $body"
    }

    /** One POST's connection to the server: the messages it delivers, and the answers to the requests among them. */
    private class Exchange(
        ids: List<RequestId>
    ) : AbstractTransport() {
        private val answers = ids.associateWith { CompletableDeferred<JSONRPCMessage>() }

        suspend fun deliver(message: JSONRPCMessage) = _onMessage(message)

        suspend fun answerTo(id: RequestId): JSONRPCMessage = answers.getValue(id).await()

        @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
        fun answeredOrNull(id: RequestId): JSONRPCMessage? =
            answers.getValue(id).takeIf { it.isCompleted }?.getCompleted()

        override suspend fun start() = Unit

        // The server's notifications and its own requests have nowhere to go without a stream, and are dropped.
        override suspend fun send(
            message: JSONRPCMessage,
            options: TransportSendOptions?
        ) {
            val id = when (message) {
                is JSONRPCResponse -> message.id
                is JSONRPCError -> message.id
                else -> null
            }
            id?.let { answers[it]?.complete(message) }
        }

        override suspend fun close() {
            answers.values.forEach { it.cancel() }
            invokeOnCloseCallback()
        }
    }

    internal companion object {
        /** How long a request waits for the server's answer. */
        val TIMEOUT: Duration = 30.seconds

        /** The largest body the server reads: a message of the protocol to this server is a few hundred bytes. */
        const val MAX_BODY = 64 * 1024

        private const val JSON = "application/json"
        private const val CONTENT_TYPE = "Content-Type"

        private const val OK = 200
        private const val ACCEPTED = 202
        private const val BAD_REQUEST = 400
        private const val FORBIDDEN = 403
        private const val METHOD_NOT_ALLOWED = 405
        private const val NOT_ACCEPTABLE = 406
        private const val PAYLOAD_TOO_LARGE = 413
        private const val UNSUPPORTED_MEDIA_TYPE = 415

        private const val CONNECTION_CLOSED = RPCError.ErrorCode.CONNECTION_CLOSED
        private const val PARSE_ERROR = RPCError.ErrorCode.PARSE_ERROR
        private const val INVALID_REQUEST = RPCError.ErrorCode.INVALID_REQUEST
        private const val REQUEST_TIMEOUT = RPCError.ErrorCode.REQUEST_TIMEOUT

        private val MESSAGES = ListSerializer(JSONRPCMessage.serializer())

        /** A refusal, as a message of the protocol with no request's id, since it answers the request as a whole. */
        private fun refused(
            status: Int,
            code: Int,
            message: String
        ): Response {
            val error = McpJson.encodeToString(JSONRPCMessage.serializer(), JSONRPCError(null, RPCError(code, message)))
            return Response(status, mapOf(CONTENT_TYPE to JSON), error)
        }

        /** Whether an `Accept` header takes JSON: by its name, or by a wildcard for its kind or for any. */
        private fun acceptsJson(accept: String): Boolean = accept.split(',')
            .map { it.substringBefore(';').trim().lowercase() }
            .any { it == JSON || it == "application/*" || it == "*/*" }

        /** The host an `Origin` header names, with no scheme and no port; the header itself where it is no address. */
        private fun hostOf(origin: String): String =
            runCatching { URI(origin).host }.getOrNull()?.lowercase() ?: origin.lowercase()
    }
}
