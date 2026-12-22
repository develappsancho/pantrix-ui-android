package com.pantrixui.android.mcp

import io.modelcontextprotocol.kotlin.sdk.server.Server
import io.modelcontextprotocol.kotlin.sdk.server.ServerOptions
import io.modelcontextprotocol.kotlin.sdk.types.CallToolResult
import io.modelcontextprotocol.kotlin.sdk.types.GetPromptResult
import io.modelcontextprotocol.kotlin.sdk.types.Implementation
import io.modelcontextprotocol.kotlin.sdk.types.PromptArgument
import io.modelcontextprotocol.kotlin.sdk.types.PromptMessage
import io.modelcontextprotocol.kotlin.sdk.types.ReadResourceResult
import io.modelcontextprotocol.kotlin.sdk.types.Role
import io.modelcontextprotocol.kotlin.sdk.types.ServerCapabilities
import io.modelcontextprotocol.kotlin.sdk.types.TextContent
import io.modelcontextprotocol.kotlin.sdk.types.TextResourceContents
import io.modelcontextprotocol.kotlin.sdk.types.ToolAnnotations
import io.modelcontextprotocol.kotlin.sdk.types.ToolSchema
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/**
 * Pantrix UI Android's MCP server, which answers a coding assistant from the documents the build writes of the library
 * (docs/guide/ai/AI_GUIDE.md): twelve tools that look up a component, a declaration, an icon, a page, a guide, a
 * reference of the skill, an example, the changelog and the skill itself; nine resources a client reads whole; and
 * three prompts that start a task from the library's own words.
 *
 * The tools search in English and in Turkish at once, and a call's `language` picks the one the answer says things
 * in. The tools a program calls to build something of its own, a site's search among them, give their answer as data
 * too, in the call's structured content, which their output schema describes; their text stays the Markdown an
 * assistant reads.
 *
 * The server holds no transport: a process started by an assistant gives it stdio ([main]), and a site gives it
 * Streamable HTTP ([http]) and answers the same.
 */
public object PantrixMcp {
    /** The names of the server's tools, in the order a client lists them. */
    public val tools: List<String> get() = TOOLS.map { it.name }

    /**
     * A server with Pantrix UI Android's tools, resources and prompts, answering from the documents this jar carries.
     *
     * @param only the names of the tools the server offers, every one by default: an assistant given fewer tools
     *   has fewer to choose between.
     */
    public fun server(only: Set<String> = tools.toSet()): Server = server(PantrixDocuments.fromJar(), only)

    /**
     * The same server over Streamable HTTP, for a site that serves it at an address of its own: the site hands it
     * each request made to the address ([PantrixMcpHttp.answer]).
     *
     * @param origins the hosts of the web pages that may call the server from a browser, such as the site's own
     *   (`pantrixui.com`): a request from a page of any other host is refused. An assistant's own process sends no
     *   origin, and is answered.
     * @param only the names of the tools the server offers, every one by default.
     */
    public fun http(
        origins: Set<String> = emptySet(),
        only: Set<String> = tools.toSet()
    ): PantrixMcpHttp = PantrixMcpHttp(server(only), origins.map { it.lowercase() }.toSet())

    internal fun server(
        docs: PantrixDocuments,
        only: Set<String>
    ): Server {
        val unknown = only - tools.toSet()
        require(unknown.isEmpty()) {
            "The server has no tools called ${unknown.joinToString()}: its tools are ${tools.joinToString()}"
        }
        val build = ServerBuild.of(docs.data.library.version)
        val answers = PantrixTools(docs, build)
        val prompts = PantrixPrompts(answers)
        val resources = PantrixResources(docs)
        val server = Server(
            serverInfo = Implementation(name = NAME, version = build.versionWithBuild, title = TITLE),
            options = ServerOptions(
                capabilities = ServerCapabilities(
                    tools = ServerCapabilities.Tools(listChanged = false),
                    resources = ServerCapabilities.Resources(listChanged = false, subscribe = false),
                    prompts = ServerCapabilities.Prompts(listChanged = false)
                )
            ),
            instructions = INSTRUCTIONS
        )
        TOOLS.filter { it.name in only }.forEach { tool ->
            server.addTool(
                name = tool.name,
                description = tool.description,
                inputSchema = tool.schema,
                title = tool.title,
                outputSchema = tool.output,
                toolAnnotations = READ_ONLY
            ) { request ->
                val answer = tool.answer(answers, request.arguments ?: JsonObject(emptyMap()))
                CallToolResult(
                    content = listOf(TextContent(build.noted(answer.text))),
                    isError = answer.isError.takeIf { it },
                    structuredContent = answer.data.takeUnless { answer.isError }
                )
            }
        }
        resources.all.forEach { resource ->
            server.addResource(resource.uri, resource.name, resource.description, resource.mimeType) { request ->
                val text = resources.read(request.uri) ?: error("The server has no resource at ${request.uri}")
                ReadResourceResult(listOf(TextResourceContents(text, request.uri, resource.mimeType)))
            }
        }
        PROMPTS.forEach { prompt ->
            server.addPrompt(prompt.name, prompt.description, prompt.arguments) { request ->
                val text = prompt.text(prompts, request.arguments.orEmpty())
                GetPromptResult(listOf(PromptMessage(Role.User, TextContent(text))), description = prompt.description)
            }
        }
        return server
    }

    /**
     * A tool as the server offers it: what a client lists of it, the shape of the data it answers with where it
     * answers with data, and how it answers.
     */
    private class PantrixTool(
        val name: String,
        val title: String,
        val description: String,
        val schema: ToolSchema,
        val output: ToolSchema? = null,
        val answer: (PantrixTools, JsonObject) -> Answer
    )

    /** A prompt as the server offers it: what a client lists of it, and the message it writes. */
    private class PantrixPrompt(
        val name: String,
        val description: String,
        val arguments: List<PromptArgument>,
        val text: (PantrixPrompts, Map<String, String>) -> String
    )

    private const val NAME = "pantrix-ui-android"
    private const val TITLE = "Pantrix UI Android"

    private const val INSTRUCTIONS = "Pantrix UI Android's own documents: a design system for Android apps on " +
        "Jetpack Compose, with no Material dependency, imported from com.pantrixui.android. Read get_rules before " +
        "writing code with the library: it gives the skill pantrix-ui-android, with the rules, Pantrix's " +
        "counterparts of Material's names and the steps of building a screen. search_components finds a component " +
        "by what it is for; get_component gives its page, with examples that compile and their imports; " +
        "get_component_metadata gives its parameters. get_api looks up any declaration. search_documentation " +
        "searches the pages of the theme, the window and the platform's services, the guides on how a part of the " +
        "library is used across an app (guide/testing, guide/adaptive-usage, guide/date-time and the rest), and the " +
        "skill's references on how the parts fit together, which get_documentation_page gives: skill/setup, " +
        "skill/theming, skill/layout, skill/forms, skill/overlays, skill/testing and the rest."

    private val READ_ONLY = ToolAnnotations(
        readOnlyHint = true,
        destructiveHint = false,
        idempotentHint = true,
        openWorldHint = false
    )

    private const val LIMIT = 20
    private const val ICONS = 50
    private const val PAGES = 10

    /** Any object, whose shape `pantrix-ui-android.schema.json` says. */
    private val OBJECT: JsonObject = buildJsonObject { put("type", "object") }

    /** A page an answer names: its key and its title. */
    private val PAGE_OUT: JsonObject = item(
        "key" to string("The page's key."),
        "title" to string("Its title, in the answer's language.")
    )

    /** What a call names the language of its answer by. */
    private val LANGUAGE: JsonObject = buildJsonObject {
        put("type", "string")
        put(
            "description",
            "The language the answer says things in: en, the library's own and the default, or tr. A search reads " +
                "both whatever this is; names and code stay as they are written."
        )
        putJsonArray("enum") { Language.CODES.forEach(::add) }
        put("default", Language.English.code)
    }

    /** The language an answer says things in. */
    private val LANGUAGE_OUT: JsonObject = string("The language the answer says things in.", Language.CODES)

    private val TOOLS: List<PantrixTool> = listOf(
        PantrixTool(
            name = "search_components",
            title = "Search components",
            description = "Finds Pantrix UI Android's components by what they are for, in English or in Turkish: " +
                "words of a use case, a name another design system gives one (toast, dropdown, bottom sheet), or a " +
                "part of a component's name. With no query, lists every component. Each comes with its composable, " +
                "its page and its keywords.",
            schema = schema(
                "query" to text("Words of what the component is for: \"toast\", \"pick a range of dates\", \"bildirim\"."),
                "category" to text(
                    "Keeps the components of one group of packages under com.pantrixui.android.components.",
                    listOf("elements", "inputs", "date", "container", "navigation", "overlay", "data", "chart")
                ),
                "limit" to number("How many to give at most.", LIMIT),
                "language" to LANGUAGE
            ),
            output = output(
                "language" to LANGUAGE_OUT,
                "total" to integer("How many components match, of which the answer gives the first."),
                "components" to array(
                    item(
                        "name" to string("The component's name: Snackbar."),
                        "function" to string("Its composable: PantrixSnackbarHost."),
                        "category" to string("The group of packages it is in."),
                        "page" to string("The key of its page."),
                        "description" to string("What it is for, in the answer's language."),
                        "keywords" to strings("The words a search finds it by, in the answer's language."),
                        "import" to string("What a file imports to call it."),
                        "artifact" to string("The artifact it is published in.")
                    )
                )
            ),
            answer = { tools, args ->
                tools.searchComponents(
                    args.text("query"),
                    args.text("category"),
                    args.number("limit", LIMIT),
                    args.language()
                )
            }
        ),
        PantrixTool(
            name = "get_component",
            title = "Get a component's page",
            description = "Gives a component's page in Markdown: what it is for and what it can do, its short " +
                "examples, examples whose code the demo compiles, with their imports, and its API in full.",
            schema = schema("name" to text(COMPONENT_NAME), "language" to LANGUAGE, required = listOf("name")),
            answer = { tools, args -> tools.getComponent(args.text("name").orEmpty(), args.language()) }
        ),
        PantrixTool(
            name = "get_component_metadata",
            title = "Get a component's metadata",
            description = "Gives a component as data, in JSON: its import and artifact, its description, keywords, " +
                "page and automation tags, and each overload and part with its signature and parameters: name, " +
                "type, kind, default and description.",
            schema = schema("name" to text(COMPONENT_NAME), "language" to LANGUAGE, required = listOf("name")),
            output = output(
                "import" to string("What a file imports to call it."),
                "artifact" to string("The artifact it is published in."),
                "name" to string("The component's name."),
                "function" to string("Its composable."),
                "category" to string("The group of packages it is in."),
                "description" to string("What it is for, in the answer's language."),
                "keywords" to strings("The words a search finds it by, in the answer's language."),
                "module" to string("The module it is in."),
                "package" to string("The package it is in."),
                "declaration" to string("The id of its primary overload."),
                "overloads" to strings("The ids of its overloads, the primary one first."),
                "page" to string("The key of its page."),
                "overloadDeclarations" to array(OBJECT, "Each overload as pantrix-ui-android.json has it."),
                "partDeclarations" to array(OBJECT, "Each part as pantrix-ui-android.json has it.")
            ),
            answer = { tools, args -> tools.getComponentMetadata(args.text("name").orEmpty(), args.language()) }
        ),
        PantrixTool(
            name = "search_api",
            title = "Search the API",
            description = "Finds declarations of the library by their names or by what they do, in English or in " +
                "Turkish: classes, functions, properties, enums, and the members of types (PantrixSnackbarState.show).",
            schema = schema(
                "query" to text("Words of the declaration's name or of what it does."),
                "module" to text(
                    "Keeps the declarations of one module.",
                    listOf("components", "foundation", "annotations", "testing", "material3")
                ),
                "kind" to text(
                    "Keeps the declarations of one kind.",
                    listOf("function", "property", "class", "interface", "object", "enum", "annotation", "typealias")
                ),
                "limit" to number("How many to give at most.", LIMIT),
                "language" to LANGUAGE,
                required = listOf("query")
            ),
            output = output(
                "language" to LANGUAGE_OUT,
                "total" to integer("How many declarations match, of which the answer gives the first."),
                "declarations" to array(
                    item(
                        "title" to string("What a reader calls it: SnackbarDuration, PantrixSnackbarState.show."),
                        "name" to string("Its own name."),
                        "kind" to string("What it is: function, class, enum and the rest."),
                        "module" to string("The module it is in."),
                        "artifact" to string("The artifact it is published in."),
                        "package" to string("The package it is in."),
                        "import" to string("What a file imports to use it: a member's type."),
                        "description" to string("Its first sentence, in the answer's language.")
                    )
                )
            ),
            answer = { tools, args ->
                tools.searchApi(
                    query = args.text("query").orEmpty(),
                    module = args.text("module"),
                    kind = args.text("kind"),
                    limit = args.number("limit", LIMIT),
                    language = args.language()
                )
            }
        ),
        PantrixTool(
            name = "get_api",
            title = "Get a declaration",
            description = "Gives declarations in full, as the module's reference writes them: the signature, the " +
                "description, every parameter, entry and member. A name is looked up by its id, its full name, its " +
                "own name (PantrixButton gives every overload) or a member of a type (PantrixSnackbarState.show " +
                "gives the type).",
            schema = schema(
                "name" to text(
                    "The declaration: ButtonVariant, ButtonVariant.colors, " +
                        "com.pantrixui.android.foundation.theme.PantrixTheme."
                ),
                "language" to LANGUAGE,
                required = listOf("name")
            ),
            output = output(
                "language" to LANGUAGE_OUT,
                "declarations" to array(
                    OBJECT,
                    "Each declaration found, as pantrix-ui-android.json has it in the language."
                )
            ),
            answer = { tools, args -> tools.getApi(args.text("name").orEmpty(), args.language()) }
        ),
        PantrixTool(
            name = "search_icons",
            title = "Search icons",
            description = "Finds the icons of PantrixIcons by their names or by what they show, in English or in " +
                "Turkish. With no query, lists them all.",
            schema = schema(
                "query" to text("Words of the icon's name or of what it shows: \"close\", \"calendar\"."),
                "limit" to number("How many to give at most.", ICONS),
                "language" to LANGUAGE
            ),
            output = output(
                "language" to LANGUAGE_OUT,
                "total" to integer("How many icons match, of which the answer gives the first."),
                "icons" to array(
                    item(
                        "name" to string("The icon's name: ArrowBack."),
                        "reference" to string("How code names it: PantrixIcons.ArrowBack."),
                        "description" to string("What it shows, in the answer's language."),
                        "mirrored" to boolean("Whether it is mirrored in a language read from right to left.")
                    )
                )
            ),
            answer = { tools, args ->
                tools.searchIcons(args.text("query"), args.number("limit", ICONS), args.language())
            }
        ),
        PantrixTool(
            name = "search_documentation",
            title = "Search the documentation",
            description = "Searches every page of the documents, in English and in Turkish, the theme's, the " +
                "window's and the platform services' among them (colors, adaptive-window, clipboard), the guides on " +
                "how a part of the library is used across an app (guide/testing, guide/date-time), and the " +
                "references of the skill pantrix-ui-android on how the parts fit together (skill/forms, " +
                "skill/testing). Gives each match with its key and the line of it that holds the most of the query.",
            schema = schema(
                "query" to text("Words to look for."),
                "limit" to number("How many pages to give at most.", PAGES),
                "language" to LANGUAGE,
                required = listOf("query")
            ),
            output = output(
                "language" to LANGUAGE_OUT,
                "total" to integer("How many documents match, of which the answer gives the first."),
                "documents" to array(
                    item(
                        "key" to string("What get_documentation_page takes: snackbar, guide/ai, skill/components."),
                        "kind" to string("What it is.", listOf("page", "guide", "reference")),
                        "title" to string("Its title, in the answer's language."),
                        "summary" to string("Its first sentence, in the answer's language."),
                        "line" to string("The line of it that holds the most of the query, as plain words."),
                        required = listOf("key", "kind", "title", "summary")
                    )
                )
            ),
            answer = { tools, args ->
                tools.searchDocumentation(args.text("query").orEmpty(), args.number("limit", PAGES), args.language())
            }
        ),
        PantrixTool(
            name = "get_documentation_page",
            title = "Get a page",
            description = "Gives a page of the documents in Markdown by its key (colors, adaptive-window, " +
                "date-picker) or its title; a guide by its key (guide/testing, guide/adaptive-usage, " +
                "guide/date-time) or its title; a reference of the skill pantrix-ui-android by its key " +
                "(skill/setup, skill/theming, skill/layout, skill/forms, skill/overlays, skill/testing) or by the " +
                "link the skill writes (references/forms.md); and the skill itself by the key skill. A page and a " +
                "guide come in the language asked for; a reference and the skill are in English.",
            schema = schema(
                "key" to text(
                    "The page's key or title, a guide's key (guide/testing), a reference's key (skill/forms), or skill."
                ),
                "language" to LANGUAGE,
                required = listOf("key")
            ),
            answer = { tools, args -> tools.getDocumentationPage(args.text("key").orEmpty(), args.language()) }
        ),
        PantrixTool(
            name = "list_examples",
            title = "List examples",
            description = "Lists the examples of a component's page or of a page: the name get_example takes, the " +
                "title and what each shows. With neither, lists the pages with how many examples each has.",
            schema = schema(
                "component" to text(COMPONENT_NAME),
                "page" to text("A page's key: colors, adaptive-window."),
                "language" to LANGUAGE
            ),
            output = output(
                "language" to LANGUAGE_OUT,
                "page" to PAGE_OUT,
                "examples" to array(
                    item(
                        "name" to string("What get_example takes: GaugePlain."),
                        "title" to string("What it shows, in the answer's language."),
                        "description" to string("Its first sentence, in the answer's language; empty for none.")
                    )
                ),
                "pages" to array(
                    item(
                        "key" to string("The page's key."),
                        "title" to string("Its title, in the answer's language."),
                        "examples" to integer("How many examples it has.")
                    )
                ),
                required = listOf("language")
            ),
            answer = { tools, args -> tools.listExamples(args.text("component"), args.text("page"), args.language()) }
        ),
        PantrixTool(
            name = "get_example",
            title = "Get an example",
            description = "Gives one example with all its code: its imports, the code the demo compiles and draws, " +
                "and what the code calls of the demo app itself. In Turkish, its words are the demo's own, in its " +
                "code too.",
            schema = schema(
                "name" to text("The example's name, as list_examples gives it: GaugePlain, or <page>/<name>."),
                "language" to LANGUAGE,
                required = listOf("name")
            ),
            output = output(
                "language" to LANGUAGE_OUT,
                "name" to string("The example's name."),
                "title" to string("What it shows, in the answer's language."),
                "description" to string("What the demo says of it, in the answer's language; empty for nothing."),
                "page" to PAGE_OUT,
                "imports" to strings("What its code imports."),
                "code" to string("Its code, as the demo compiles and draws it."),
                "appNames" to array(
                    item(
                        "name" to string("A name the code calls of the demo app itself."),
                        "description" to string("What it is, which an app writes for itself.")
                    )
                )
            ),
            answer = { tools, args -> tools.getExample(args.text("name").orEmpty(), args.language()) }
        ),
        PantrixTool(
            name = "get_changelog",
            title = "Get the changelog",
            description = "Gives the changelog of the library, or the part of it of one version.",
            schema = schema(
                "version" to text("A version as the changelog writes it: Unreleased, 1.0.0."),
                "language" to LANGUAGE
            ),
            answer = { tools, args -> tools.getChangelog(args.text("version"), args.language()) }
        ),
        PantrixTool(
            name = "get_rules",
            title = "Get the rules",
            description = "Gives the skill pantrix-ui-android: the rules code written with Pantrix UI Android keeps " +
                "(no Material, text through Pantrix, values from the theme, a tagKey on every control, and the " +
                "rest), Pantrix's counterparts of Material's names, the steps of building and of reviewing a " +
                "screen, and the list of its references, which get_documentation_page gives. Read it before " +
                "writing code.",
            schema = schema(),
            answer = { tools, _ -> tools.getRules() }
        )
    )

    private val PROMPTS: List<PantrixPrompt> = listOf(
        PantrixPrompt(
            name = "find_component_for_use_case",
            description = "Finds the Pantrix UI Android component for a need, and shows how to use it.",
            arguments = listOf(
                PromptArgument(
                    name = "use_case",
                    description = "What the screen needs, in a few words: a toast that offers undo.",
                    required = true
                )
            ),
            text = { prompts, args -> prompts.findComponentForUseCase(args["use_case"].orEmpty()) }
        ),
        PantrixPrompt(
            name = "implement_screen",
            description = "Builds a screen with Pantrix UI Android, keeping to the library's rules.",
            arguments = listOf(
                PromptArgument(
                    name = "description",
                    description = "The screen: what it shows and what the user does on it.",
                    required = true
                )
            ),
            text = { prompts, args -> prompts.implementScreen(args["description"].orEmpty()) }
        ),
        PantrixPrompt(
            name = "write_ui_test",
            description = "Writes a UI test of a component with com.pantrixui.android:testing.",
            arguments = listOf(
                PromptArgument("component", COMPONENT_NAME, required = true),
                PromptArgument("behavior", "What the test is to show.", required = false)
            ),
            text = { prompts, args -> prompts.writeUiTest(args["component"].orEmpty(), args["behavior"]) }
        )
    )

    private const val COMPONENT_NAME =
        "The component: its name (Button), its composable (PantrixButton) or its page's key (button)."

    private fun schema(
        vararg properties: Pair<String, JsonObject>,
        required: List<String> = emptyList()
    ): ToolSchema = ToolSchema(
        properties = buildJsonObject { properties.forEach { (name, property) -> put(name, property) } },
        required = required.ifEmpty { null }
    )

    private fun text(
        description: String,
        values: List<String>? = null
    ): JsonObject = buildJsonObject {
        put("type", "string")
        put("description", description)
        values?.let { putJsonArray("enum") { it.forEach(::add) } }
    }

    private fun number(
        description: String,
        default: Int
    ): JsonObject = buildJsonObject {
        put("type", "integer")
        put("description", description)
        put("minimum", 1)
        put("default", default)
    }

    /**
     * The shape of what a tool answers with as data, an object of [properties], each required unless [required] says
     * which are. It may hold more than it names, as a component's metadata holds all `pantrix-ui-android.json` has of
     * it.
     */
    private fun output(
        vararg properties: Pair<String, JsonObject>,
        required: List<String> = properties.map { it.first }
    ): ToolSchema = ToolSchema(
        properties = buildJsonObject { properties.forEach { (name, property) -> put(name, property) } },
        required = required.ifEmpty { null }
    )

    /** An object in a list of an answer, of [properties], each required unless [required] says which are. */
    private fun item(
        vararg properties: Pair<String, JsonObject>,
        required: List<String> = properties.map { it.first }
    ): JsonObject = buildJsonObject {
        put("type", "object")
        putJsonObject("properties") { properties.forEach { (name, property) -> put(name, property) } }
        putJsonArray("required") { required.forEach(::add) }
        put("additionalProperties", false)
    }

    private fun string(
        description: String,
        values: List<String>? = null
    ): JsonObject = text(description, values)

    private fun strings(description: String): JsonObject = array(buildJsonObject { put("type", "string") }, description)

    private fun integer(description: String): JsonObject = buildJsonObject {
        put("type", "integer")
        put("description", description)
    }

    private fun boolean(description: String): JsonObject = buildJsonObject {
        put("type", "boolean")
        put("description", description)
    }

    private fun array(
        items: JsonObject,
        description: String? = null
    ): JsonObject = buildJsonObject {
        put("type", "array")
        description?.let { put("description", it) }
        put("items", items)
    }

    private fun JsonObject.text(name: String): String? =
        this[name]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() }

    private fun JsonObject.language(): Language = Language.of(text("language"))

    private fun JsonObject.number(
        name: String,
        default: Int
    ): Int = this[name]?.jsonPrimitive?.intOrNull?.coerceAtLeast(1) ?: default
}
