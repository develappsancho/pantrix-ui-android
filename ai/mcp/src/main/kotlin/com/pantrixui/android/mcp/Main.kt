package com.pantrixui.android.mcp

import io.modelcontextprotocol.kotlin.sdk.server.StdioServerTransport
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlinx.io.asSink
import kotlinx.io.asSource
import kotlinx.io.buffered
import java.io.File
import java.io.PrintStream
import kotlin.system.exitProcess

/**
 * Runs Pantrix UI Android's MCP server, or writes the documents it answers from (docs/guide/ai/AI_GUIDE.md):
 *
 * - with no arguments, the server over stdio, as an assistant starts it: `java -jar mcp-<version>-all.jar`;
 * - `--tools <name>,<name>`, the server with those tools alone;
 * - `docs <folder>`, every document into the folder, as a site serves them;
 * - `skill <folder>`, the skill `pantrix-ui-android` into `<folder>/pantrix-ui-android`, in an assistant's folder of
 *   skills.
 *
 * While the server runs, its standard output is the protocol's alone: whatever else prints, a library's line among
 * it, goes to the standard error, which a client keeps apart.
 */
public fun main(args: Array<String>) {
    exitProcess(runCommand(args.toList(), protocol = System.out, err = System.err))
}

/** What [main] does with [args], with what it writes to [protocol] and to [err]; the code the process exits with. */
internal fun runCommand(
    args: List<String>,
    protocol: PrintStream,
    err: PrintStream,
    docs: () -> PantrixDocuments = PantrixDocuments::fromJar
): Int {
    val command = args.firstOrNull()
    return when {
        command == null -> {
            serve(PantrixMcp.tools.toSet(), protocol, docs())
        }

        command == TOOLS -> {
            args.getOrNull(1)?.let { serveNamed(it, protocol, err, docs) } ?: usage(err, WRONG)
        }

        command.startsWith("$TOOLS=") -> {
            serveNamed(command.removePrefix("$TOOLS="), protocol, err, docs)
        }

        command == DOCS -> {
            args.getOrNull(1)?.let { writeDocs(File(it), protocol, docs()) } ?: usage(err, WRONG)
        }

        command == SKILL -> {
            args.getOrNull(1)?.let { writeSkill(File(it), protocol, docs()) } ?: usage(err, WRONG)
        }

        command == "--version" -> {
            protocol.println(docs().data.library.version)
            0
        }

        command == "--help" || command == "-h" -> {
            usage(protocol, 0)
        }

        else -> {
            usage(err, WRONG)
        }
    }
}

private fun serveNamed(
    names: String,
    protocol: PrintStream,
    err: PrintStream,
    docs: () -> PantrixDocuments
): Int {
    val tools = names.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    val unknown = tools - PantrixMcp.tools.toSet()
    if (tools.isEmpty() || unknown.isNotEmpty()) {
        val asked = unknown.joinToString().ifEmpty { "\"$names\"" }
        err.println("No tools called $asked. The tools: ${PantrixMcp.tools.joinToString()}.")
        return WRONG
    }
    return serve(tools, protocol, docs())
}

/** The server over stdio, with [tools], until the client closes its end. */
private fun serve(
    tools: Set<String>,
    protocol: PrintStream,
    docs: PantrixDocuments
): Int {
    // kotlin-logging says it is starting on the standard output unless it is told not to; the SDK logs through it.
    System.setProperty("kotlin-logging.logStartupMessage", "false")
    System.setOut(System.err)
    runBlocking {
        val server = PantrixMcp.server(docs, tools)
        val transport = StdioServerTransport(
            input = System.`in`.asSource().buffered(),
            output = protocol.asSink().buffered()
        )
        // Heard on the transport, before the session is made: input that ends at once closes the transport while the
        // session is still being made, and a listener added after it would wait for a close that has happened.
        val closed = CompletableDeferred<Unit>()
        transport.onClose { closed.complete(Unit) }
        server.createSession(transport)
        closed.await()
    }
    return 0
}

/** Every document into [folder], as a site serves them. */
private fun writeDocs(
    folder: File,
    out: PrintStream,
    docs: PantrixDocuments
): Int {
    docs.files.forEach { path -> File(folder, path).apply { parentFile.mkdirs() }.writeText(docs.text(path)) }
    out.println("Wrote ${docs.files.size} documents to ${folder.absolutePath}")
    return 0
}

/** The skill into a folder of its own, its name's, under [folder]: where an assistant looks for its skills. */
private fun writeSkill(
    folder: File,
    out: PrintStream,
    docs: PantrixDocuments
): Int {
    val files = docs.files.filter { it.startsWith(SKILLS) }
    files.forEach { path ->
        File(folder, path.removePrefix(SKILLS)).apply { parentFile.mkdirs() }.writeText(docs.text(path))
    }
    out.println(
        "Wrote the skill pantrix-ui-android, ${files.size} files, to " +
            File(folder, "pantrix-ui-android").absolutePath
    )
    return 0
}

private fun usage(
    out: PrintStream,
    code: Int
): Int {
    out.println(
        """
        Pantrix UI Android's MCP server, and the documents it answers from.

        Usage:
          java -jar mcp-<version>-all.jar                      the server over stdio, which an assistant starts
          java -jar mcp-<version>-all.jar --tools a,b          the server with those tools alone
          java -jar mcp-<version>-all.jar docs <folder>        every document into the folder
          java -jar mcp-<version>-all.jar skill <folder>       the skill pantrix-ui-android into <folder>/pantrix-ui-android
          java -jar mcp-<version>-all.jar --version

        The tools: ${PantrixMcp.tools.joinToString()}.
        """.trimIndent()
    )
    return code
}

private const val TOOLS = "--tools"
private const val DOCS = "docs"
private const val SKILL = "skill"

/** Where the skills are among the documents, before the skill's own folder. */
private const val SKILLS = "skills/"

/** The code a process exits with when it was called as it cannot be. */
private const val WRONG = 2
