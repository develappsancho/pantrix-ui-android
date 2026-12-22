package com.pantrixui.android.mcp

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonObjectBuilder
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

/**
 * What a tool answers: its text, whether the call asked for something the documents do not have, a name nobody
 * declares, which a client shows as the call's error, and the same answer as data, which a program reads where an
 * assistant reads the text ([PantrixMcp] gives it as the call's structured content).
 */
internal class Answer(
    val text: String,
    val isError: Boolean = false,
    val data: JsonObject? = null
)

/**
 * The server's tools apart from how a client reaches them: each takes what a call gives and answers with text, in
 * Markdown for an assistant to read, or in JSON where the answer is data, and the tools a program calls give the
 * same as data beside it. A server over stdio and a site's server over HTTP give the same answers ([PantrixMcp]).
 *
 * Every search reads the documents in both their languages, so that a query in Turkish finds what one in English
 * does, and a call's [Language] picks the one its answer says things in: the descriptions, summaries, pages and
 * guides. Names, code and the answer's own words stay as they are written, in English.
 *
 * @param docs the documents the answers come from.
 * @param build which build of the server answers, which the changelog's answer starts by saying.
 */
internal class PantrixTools(
    private val docs: PantrixDocuments,
    private val build: ServerBuild = ServerBuild(docs.data.library.version, commit = null, jar = null)
) {
    private val data: Document get() = docs.data

    /** The things of the documents in one language, by what names them in every language. */
    private class Named(data: Document) {
        val components: Map<String, Component> = data.components.associateBy { it.name }
        val pages: Map<String, Page> = data.pages.associateBy { it.key }
        val declarations: Map<String, Declaration> = data.declarations.mapNotNull { d -> d.id?.let { it to d } }.toMap()
        val icons: Map<String, Icon> = data.icons.associateBy { it.name }
    }

    private val named: Map<Language, Lazy<Named>> = Language.entries.associateWith { lazy { Named(docs.data(it)) } }

    private fun named(language: Language): Named = named.getValue(language).value

    private fun Component.said(language: Language): Component = named(language).components[name] ?: this

    private fun Page.said(language: Language): Page = named(language).pages[key] ?: this

    private fun Icon.said(language: Language): Icon = named(language).icons[name] ?: this

    // Components.

    /**
     * The components that match [query], the best first, or every one where there is no query; [category] keeps
     * those of one group of packages, `elements`. Of two that match alike, the one with the shorter name comes first:
     * the plain component before the ones named for what they add to it.
     */
    fun searchComponents(
        query: String?,
        category: String?,
        limit: Int,
        language: Language = Language.English
    ): Answer {
        val inCategory = data.components.filter { category.isNullOrBlank() || it.category.equals(category, true) }
        if (inCategory.isEmpty()) {
            val categories = data.components.map { it.category }.distinct().joinToString()
            return Answer("No component is in the category \"$category\". The categories: $categories.", isError = true)
        }
        val found = if (query.isNullOrBlank()) {
            inCategory
        } else {
            Search.rank(inCategory.sortedBy { it.name.length }, query, ::componentTexts)
        }
        val shown = found.take(limit).map { it.said(language) }
        val listed = buildJsonObject {
            put("language", language.code)
            put("total", found.size)
            putJsonArray("components") {
                shown.forEach { component ->
                    addJsonObject {
                        put("name", component.name)
                        put("function", component.function)
                        put("category", component.category)
                        put("page", component.page)
                        put("description", component.description)
                        putJsonArray("keywords") { component.keywords.forEach(::add) }
                        put("import", "${component.packageName}.${component.function}")
                        put("artifact", artifactOf(component.module))
                    }
                }
            }
        }
        if (found.isEmpty()) {
            return Answer(
                "No component matches \"$query\". `search_api` looks among every declaration of the library.",
                data = listed
            )
        }
        return Answer(
            buildString {
                appendLine(countOf(found.size, shown.size, "components"))
                appendLine()
                shown.forEach { component ->
                    appendLine(
                        "- **${component.name}** (`${component.function}`, page `${component.page}`): " +
                            "${component.description} Keywords: ${component.keywords.joinToString(", ")}."
                    )
                }
                appendLine()
                append("`get_component` gives a component's page with its examples, `get_component_metadata` its ")
                append("parameters.")
            },
            data = listed
        )
    }

    /** The page of the component [name], with its features, its examples and its API. */
    fun getComponent(
        name: String,
        language: Language = Language.English
    ): Answer {
        val component = componentNamed(name) ?: return noComponent(name)
        return Answer(docs.text(pageOf(component).said(language).path))
    }

    /**
     * The component [name] as data: what its annotation says, its import and its artifact, and every overload and
     * part with their parameters, as `pantrix-ui-android.json` has them, in [language].
     */
    fun getComponentMetadata(
        name: String,
        language: Language = Language.English
    ): Answer {
        val component = componentNamed(name)?.said(language) ?: return noComponent(name)
        val tree = docs.tree(language)
        val written = tree.getValue("components").jsonArray.map { it.jsonObject }
            .first { it.getValue("name").jsonPrimitive.content == component.name }
        val declarations = declarationsOf(tree)
        val metadata = buildJsonObject {
            put("import", "${component.packageName}.${component.function}")
            put("artifact", artifactOf(component.module))
            written.forEach { (key, value) -> put(key, value) }
            put("overloadDeclarations", JsonArray(component.overloads.mapNotNull { declarations[it] }))
            put("partDeclarations", JsonArray(component.parts.mapNotNull { declarations[it] }))
        }
        return Answer(PRETTY.encodeToString(JsonElement.serializer(), metadata), data = metadata)
    }

    // The API.

    /** The declarations of the library that match [query], a type's members among them, the best first. */
    fun searchApi(
        query: String,
        module: String?,
        kind: String?,
        limit: Int,
        language: Language = Language.English
    ): Answer {
        val items = apiItems.filter { item ->
            (module.isNullOrBlank() || item.module == module.removePrefix(GROUP)) &&
                (kind.isNullOrBlank() || item.declaration.kind.equals(kind, true))
        }
        val found = Search.rank(items, query) { item ->
            listOf(
                item.title to TITLE,
                item.declaration.name to TITLE,
                firstParagraphOf(item.declaration.description) to DESCRIPTION,
                firstParagraphOf(item.inLanguage(Language.Turkish).description) to DESCRIPTION
            )
        }
        val shown = found.take(limit)
        val listed = buildJsonObject {
            put("language", language.code)
            put("total", found.size)
            putJsonArray("declarations") {
                shown.forEach { item ->
                    addJsonObject {
                        put("title", item.title)
                        put("name", item.declaration.name)
                        put("kind", item.declaration.kind)
                        put("module", item.module)
                        put("artifact", artifactOf(item.module))
                        put("package", item.packageName)
                        put("import", "${item.packageName}.${item.top.name}")
                        put("description", firstSentenceOf(item.inLanguage(language).description))
                    }
                }
            }
        }
        if (found.isEmpty()) return Answer("No declaration matches \"$query\".", data = listed)
        return Answer(
            buildString {
                appendLine(countOf(found.size, shown.size, "declarations"))
                appendLine()
                shown.forEach { item ->
                    val where = "${item.declaration.kind}, `${artifactOf(item.module)}`, `${item.packageName}`"
                    appendLine("- `${item.title}` ($where): ${firstSentenceOf(item.inLanguage(language).description)}")
                }
                appendLine()
                append("`get_api` gives a declaration in full: its signature, its parameters and its members.")
            },
            data = listed
        )
    }

    /**
     * Every declaration named [name] in full, as the module's reference has it in [language]: by its id, by its full
     * name, by what a reader calls it, `ButtonVariant.colors`, or by a member of a type, which gives the type.
     */
    fun getApi(
        name: String,
        language: Language = Language.English
    ): Answer {
        val wanted = name.trim()
        val top = data.declarations
        val found = top.filter { it.id == wanted || "${it.packageName}.${it.title}" == wanted }
            .ifEmpty { top.filter { it.title == wanted } }
            .ifEmpty { top.filter { it.title.equals(wanted, true) || it.name.equals(wanted, true) } }
            .ifEmpty {
                // A member, `PantrixSnackbarState.show`: the type it is a member of has it.
                val type = wanted.substringBeforeLast('.', "")
                val member = wanted.substringAfterLast('.')
                top.filter { it.title.equals(type, true) && it.members.any { m -> m.name.equals(member, true) } }
            }
        if (found.isEmpty()) {
            val near = Search.nearest(apiItems.map { it.title }, wanted, SUGGESTIONS)
                .ifEmpty {
                    Search.rank(apiItems, wanted) { listOf(it.title to TITLE) }.take(SUGGESTIONS).map { it.title }
                }
                .map { "`$it`" }
            val suggestion = if (near.isEmpty()) "" else " Did you mean: ${near.joinToString()}?"
            return Answer("The library declares nothing called `$wanted`.$suggestion", isError = true)
        }
        val sections = found.flatMap { declaration ->
            sectionsOf(declaration.module.orEmpty(), language)[declaration.packageName.orEmpty() to declaration.title]
                .orEmpty()
        }.distinct()
        val written = declarationsOf(docs.tree(language))
        val given = buildJsonObject {
            put("language", language.code)
            put("declarations", JsonArray(found.mapNotNull { declaration -> declaration.id?.let(written::get) }))
        }
        return Answer(sections.joinToString("\n\n"), data = given)
    }

    /** The icons of `PantrixIcons` that match [query], or every one where there is none. */
    fun searchIcons(
        query: String?,
        limit: Int,
        language: Language = Language.English
    ): Answer {
        val found = if (query.isNullOrBlank()) {
            data.icons
        } else {
            Search.rank(data.icons, query) { icon ->
                listOf(
                    icon.name to TITLE,
                    icon.description to DESCRIPTION,
                    icon.said(Language.Turkish).description to DESCRIPTION
                )
            }
        }
        val shown = found.take(limit).map { it.said(language) }
        val listed = buildJsonObject {
            put("language", language.code)
            put("total", found.size)
            putJsonArray("icons") {
                shown.forEach { icon ->
                    addJsonObject {
                        put("name", icon.name)
                        put("reference", "PantrixIcons.${icon.name}")
                        put("description", icon.description)
                        put("mirrored", icon.mirrored)
                    }
                }
            }
        }
        if (found.isEmpty()) {
            return Answer("No icon matches \"$query\". `search_icons` with no query lists them all.", data = listed)
        }
        // An icon's description says whether it mirrors, and the data says it again as a flag.
        return Answer(
            shown.joinToString("\n") { icon -> "- `PantrixIcons.${icon.name}`: ${icon.description}" },
            data = listed
        )
    }

    // The pages, the guides, and the skill's references.

    /**
     * A document a search of the documentation reads, in its English and in its Turkish: a page of the demo, a guide,
     * or a reference of the skill, which has no Turkish.
     */
    private class Searched(
        val key: String,
        val kind: String,
        val english: Said,
        val turkish: Said?
    ) {
        fun said(language: Language): Said = if (language == Language.Turkish) turkish ?: english else english
    }

    /** What a document says in one language: its title, its summary, its features, and where its text is. */
    private class Said(
        val title: String,
        val summary: String,
        val features: String,
        val path: String
    )

    /** Every page, then every guide, then every reference of the skill, as [searchDocumentation] reads them. */
    private val searched: List<Searched> by lazy {
        val turkishGuides = docs.guides(Language.Turkish).associateBy { it.name }
        data.pages.map { page ->
            val turkish = named(Language.Turkish).pages[page.key]
            Searched(
                key = page.key,
                kind = PAGE,
                english = Said(page.title, page.summary, page.features.joinToString(" "), page.path),
                turkish = turkish?.let { Said(it.title, it.summary, it.features.joinToString(" "), it.path) }
            )
        } +
            docs.guides.map { guide ->
                val turkish = turkishGuides[guide.name]
                Searched(
                    key = guide.key,
                    kind = GUIDE,
                    english = Said(guide.title, guide.summary, "", guide.path),
                    turkish = turkish?.let { Said(it.title, it.summary, "", it.path) }
                )
            } +
            docs.references.map { Searched(it.key, REFERENCE, Said(it.title, it.summary, "", it.path), null) }
    }

    /**
     * The pages, the guides and the skill's references that match [query], the best first, each with the line of it
     * that holds the most of the query: of its text in [language] where that has one, else of the other.
     */
    fun searchDocumentation(
        query: String,
        limit: Int,
        language: Language = Language.English
    ): Answer {
        val found = Search.rank(searched, query) { item ->
            listOfNotNull(item.english, item.turkish).flatMap { said ->
                listOf(
                    said.title to TITLE,
                    said.summary to SUMMARY,
                    said.features to FEATURES,
                    docs.text(said.path) to BODY
                )
            }
        }
        val words = Search.wordsOf(query).toSet()
        val shown = found.take(limit).map { item ->
            val said = item.said(language)
            val line = lineWithMostOf(words, docs.text(said.path))
                ?: listOfNotNull(item.english, item.turkish)
                    .firstNotNullOfOrNull { lineWithMostOf(words, docs.text(it.path)) }
            Triple(item, said, line)
        }
        val listed = buildJsonObject {
            put("language", language.code)
            put("total", found.size)
            putJsonArray("documents") {
                shown.forEach { (item, said, line) ->
                    addJsonObject {
                        put("key", item.key)
                        put("kind", item.kind)
                        put("title", said.title)
                        put("summary", firstSentenceOf(said.summary))
                        line?.let { put("line", plainOf(it)) }
                    }
                }
            }
        }
        if (found.isEmpty()) return Answer("No page matches \"$query\".", data = listed)
        return Answer(
            buildString {
                shown.forEach { (item, said, line) ->
                    appendLine("- **${said.title}** (`${item.key}`): ${firstSentenceOf(said.summary)}")
                    line?.let { appendLine("  > $it") }
                }
                appendLine()
                append("`get_documentation_page` gives a page, a guide or a reference by its key.")
            },
            data = listed
        )
    }

    /**
     * The page whose key is [key], `date-picker`, or whose title it is; the guide it names, `guide/testing`, or whose
     * title it is; the reference of the skill it names, `skill/theming` or `references/theming.md`; or the skill
     * itself, `skill`. A bare name is a page's first, then a reference's, then a guide's. A page and a guide are in
     * [language]; a reference and the skill are in English, the one language they are written in.
     */
    fun getDocumentationPage(
        key: String,
        language: Language = Language.English
    ): Answer {
        if (key.trim() == PantrixDocuments.SKILL_NAME) return Answer(skillText())
        docs.referenceNamed(key)?.let { return Answer(docs.text(it.path)) }
        docs.guideNamed(key)?.let { return Answer(docs.text(guideIn(it, language).path)) }
        pageNamed(key)?.let { return Answer(docs.text(it.said(language).path)) }
        val written = key.trim()
        docs.references.firstOrNull { it.name == written || it.title.equals(written, ignoreCase = true) }
            ?.let { return Answer(docs.text(it.path)) }
        docs.guides.firstOrNull { it.name == written || it.title.equals(written, ignoreCase = true) }
            ?.let { return Answer(docs.text(guideIn(it, language).path)) }
        return Answer(
            "No page has the key \"$key\". The pages: ${data.pages.joinToString { "`${it.key}`" }}. The guides: " +
                "${docs.guides.joinToString { "`${it.key}`" }}. The skill's references: " +
                "${docs.references.joinToString { "`${it.key}`" }}, and `skill` the skill itself.",
            isError = true
        )
    }

    /** The same guide in [language], or as it is where that language has none. */
    private fun guideIn(
        guide: Guide,
        language: Language
    ): Guide = docs.guides(language).firstOrNull { it.name == guide.name } ?: guide

    // Examples.

    /**
     * The examples of the page of [component] or of [page], or, where neither is given, the pages and how many
     * examples each has; their titles and what they show in [language].
     */
    fun listExamples(
        component: String?,
        page: String?,
        language: Language = Language.English
    ): Answer {
        val chosen = when {
            !component.isNullOrBlank() -> {
                componentNamed(component)?.let(::pageOf) ?: return noComponent(component)
            }

            !page.isNullOrBlank() -> {
                pageNamed(page) ?: return Answer("No page has the key \"$page\".", isError = true)
            }

            else -> {
                val pages = data.pages.filter { it.examples.isNotEmpty() }.map { it.said(language) }
                return Answer(
                    pages.joinToString("\n") { "- `${it.key}` (${it.title}): ${it.examples.size}" },
                    data = buildJsonObject {
                        put("language", language.code)
                        putJsonArray("pages") {
                            pages.forEach { listed ->
                                addJsonObject {
                                    put("key", listed.key)
                                    put("title", listed.title)
                                    put("examples", listed.examples.size)
                                }
                            }
                        }
                    }
                )
            }
        }.said(language)
        return Answer(
            buildString {
                appendLine("The examples of ${chosen.title} (`${chosen.key}`):")
                appendLine()
                chosen.examples.forEach { example ->
                    val said = firstSentenceOf(example.description)
                    appendLine("- `${example.name}`: ${example.title}." + (if (said.isEmpty()) "" else " $said"))
                }
                appendLine()
                append("`get_example` gives an example's code with its imports.")
            },
            data = buildJsonObject {
                put("language", language.code)
                putPage(chosen)
                putJsonArray("examples") {
                    chosen.examples.forEach { example ->
                        addJsonObject {
                            put("name", example.name)
                            put("title", example.title)
                            put("description", firstSentenceOf(example.description))
                        }
                    }
                }
            }
        )
    }

    /**
     * The example [name], a composable of the demo, `GaugePlain`, or `<page>/<name>`, with all its code, in
     * [language]: in Turkish, its words as the demo writes them, in its code too.
     */
    fun getExample(
        name: String,
        language: Language = Language.English
    ): Answer {
        val wanted = name.trim().substringAfterLast('/')
        val onPage = name.substringBefore('/', "").ifEmpty { null }
        val found = data.pages
            .filter { onPage == null || it.key == onPage }
            .flatMap { page -> page.examples.map { page to it } }
            .firstOrNull { (_, example) -> example.name.equals(wanted, true) }
            ?: return Answer("No example is called `$name`. `list_examples` lists a page's examples.", isError = true)
        val page = found.first.said(language)
        val example = page.examples.firstOrNull { it.name == found.second.name } ?: found.second
        return Answer(
            buildString {
                appendLine("# ${example.title}")
                appendLine()
                appendLine("An example of the page ${page.title} (`${page.key}`).")
                if (example.description.isNotEmpty()) {
                    appendLine()
                    appendLine(example.description)
                }
                appendLine()
                appendLine("```kotlin")
                example.imports.forEach { appendLine("import $it") }
                if (example.imports.isNotEmpty()) appendLine()
                appendLine(example.code)
                appendLine("```")
                if (example.appNames.isNotEmpty()) {
                    appendLine()
                    appendLine("What the code calls of the demo app itself, which an app writes for itself:")
                    appendLine()
                    example.appNames.forEach { appendLine("- `${it.name}`: ${it.description}") }
                }
            }.trimEnd(),
            data = buildJsonObject {
                put("language", language.code)
                put("name", example.name)
                put("title", example.title)
                put("description", example.description)
                putPage(page)
                putJsonArray("imports") { example.imports.forEach(::add) }
                put("code", example.code)
                putJsonArray("appNames") {
                    example.appNames.forEach { appName ->
                        addJsonObject {
                            put("name", appName.name)
                            put("description", appName.description)
                        }
                    }
                }
            }
        )
    }

    private fun JsonObjectBuilder.putPage(page: Page) {
        putJsonObject("page") {
            put("key", page.key)
            put("title", page.title)
        }
    }

    // The rest.

    /**
     * The changelog in [language], or the part of it of [version], `Unreleased` or `1.0.0`, after a line that says
     * which build of the server answers: what its `Unreleased` lists is what that build was made with.
     */
    fun getChangelog(
        version: String?,
        language: Language = Language.English
    ): Answer {
        val changelog = docs.textOrNull(language.folder + PantrixDocuments.CHANGELOG)
            ?: docs.text(PantrixDocuments.CHANGELOG)
        val answeredBy = "Answered by the MCP server of ${build.words}.\n\n"
        if (version.isNullOrBlank()) return Answer(answeredBy + changelog)
        val lines = changelog.lines()
        val start = lines.indexOfFirst { it.startsWith("## ") && version.trim().lowercase() in it.lowercase() }
        if (start < 0) {
            val versions = lines.filter { it.startsWith("## ") }.joinToString { it.removePrefix("## ") }
            return Answer("The changelog has no version \"$version\". Its versions: $versions.", isError = true)
        }
        return Answer(answeredBy + sectionAt(lines, start))
    }

    /**
     * The skill `pantrix-ui-android` itself: the rules code that uses Pantrix UI Android keeps, Pantrix's
     * counterparts of Material's names, the steps of building a screen and of reviewing one, and the references
     * [getDocumentationPage] gives. An assistant that has the server and not the skill reads in it what the skill
     * would teach it.
     */
    fun getRules(): Answer = Answer(skillText())

    /** The skill's `SKILL.md` without its front matter, which says nothing to a reader that has it from here. */
    fun skillText(): String {
        val lines = docs.text(PantrixDocuments.SKILL).lines()
        if (lines.firstOrNull() != FRONT) return lines.joinToString("\n").trim()
        val end = lines.drop(1).indexOfFirst { it == FRONT } + 1
        return lines.drop(end + 1).joinToString("\n").trim()
    }

    /** The section "Core rules" of the skill: the one place the rules are written. */
    fun coreRules(): String {
        val lines = docs.text(PantrixDocuments.SKILL).lines()
        val start = lines.indexOfFirst { it.trim() == RULES }
        check(start >= 0) { "The skill has no section \"$RULES\"" }
        return sectionAt(lines, start)
    }

    /** The section of a Markdown document whose heading of the second level is at [start] of [lines]. */
    private fun sectionAt(
        lines: List<String>,
        start: Int
    ): String {
        val after = lines.drop(start + 1).indexOfFirst { it.startsWith("## ") }
        val end = if (after < 0) lines.size else start + 1 + after
        return lines.subList(start, end).joinToString("\n").trimEnd()
    }

    /** How many [found] there are of [what], and how many of them an answer shows. */
    private fun countOf(
        found: Int,
        shown: Int,
        what: String
    ): String = "$found $what" + if (shown < found) ", the first $shown:" else ":"

    // Looking things up.

    /** The component [name] stands for: its name, `Button`, its composable, `PantrixButton`, or its page's key. */
    fun componentNamed(name: String): Component? {
        val wanted = flat(name.trim().removePrefix("Pantrix").removePrefix("pantrix"))
        return data.components.firstOrNull { flat(it.name) == wanted || flat(it.function) == flat(name) }
            ?: data.components.firstOrNull { flat(it.page) == wanted }
    }

    /** The page [name] stands for: its key, `date-picker`, or its title, `Date Picker`, in either language. */
    fun pageNamed(name: String): Page? = data.pages.firstOrNull { it.key == name.trim() }
        ?: data.pages.firstOrNull { flat(it.key) == flat(name) || flat(it.title) == flat(name) }
        ?: docs.data(Language.Turkish).pages.firstOrNull { flat(it.title) == flat(name) }
            ?.let { turkish -> data.pages.firstOrNull { it.key == turkish.key } }

    fun pageOf(component: Component): Page = data.pages.first { it.key == component.page }

    private fun noComponent(name: String): Answer {
        val near = Search.nearest(data.components.map { it.name }, name.removePrefix("Pantrix"), SUGGESTIONS)
            .ifEmpty { Search.rank(data.components, name, ::componentTexts).take(SUGGESTIONS).map { it.name } }
            .map { "`$it`" }
        val suggestion = if (near.isEmpty()) "" else " Did you mean: ${near.joinToString()}?"
        return Answer(
            "No component is called \"$name\".$suggestion `search_components` finds one by what it is for.",
            isError = true
        )
    }

    /** A component's texts a search reads, in English and in Turkish: its names, its keywords, its page, its words. */
    private fun componentTexts(component: Component): List<Pair<String, Int>> {
        val turkish = component.said(Language.Turkish)
        val page = pageOf(component)
        return listOf(
            component.name to TITLE,
            component.function to TITLE,
            component.keywords.joinToString(Search.PHRASES) to KEYWORDS,
            turkish.keywords.joinToString(Search.PHRASES) to KEYWORDS,
            page.title to SUMMARY,
            page.said(Language.Turkish).title to SUMMARY,
            component.description to DESCRIPTION,
            turkish.description to DESCRIPTION
        )
    }

    private fun artifactOf(module: String): String =
        data.library.modules.firstOrNull { it.name == module }?.artifact ?: "$GROUP$module"

    /** The declarations of a document of the library as data, as they are written, by their ids. */
    private fun declarationsOf(tree: JsonObject): Map<String?, JsonObject> =
        tree.getValue("declarations").jsonArray.map { it.jsonObject }
            .associateBy { it["id"]?.jsonPrimitive?.content }

    /**
     * A declaration as a search lists it: a top-level one, [top], or a member of a type by the type's name and its
     * own, which [top] is the type of.
     */
    private inner class ApiItem(
        val top: Declaration,
        val declaration: Declaration,
        val title: String,
        val module: String,
        val packageName: String
    ) {
        /** The same declaration in [language]: its documentation in that language where it has one. */
        fun inLanguage(language: Language): Declaration {
            val said = top.id?.let { named(language).declarations[it] } ?: return declaration
            if (declaration === top) return said
            return (said.members + said.companion).firstOrNull { it.name == declaration.name } ?: declaration
        }
    }

    private val apiItems: List<ApiItem> by lazy {
        data.declarations.flatMap { top ->
            val module = top.module.orEmpty()
            val packageName = top.packageName.orEmpty()
            listOf(ApiItem(top, top, top.title, module, packageName)) +
                (top.members + top.companion).map { member ->
                    ApiItem(top, member, "${top.title}.${member.name}", module, packageName)
                }
        }
    }

    /**
     * The sections of a module's reference in [language], by the package each stands in and the title it has: a
     * declaration's whole account, from its heading to the next one of its level, what is nested in it among it.
     * Overloads share a title.
     */
    private fun sectionsOf(
        module: String,
        language: Language
    ): Map<Pair<String, String>, List<String>> = synchronized(sections) {
        sections.getOrPut(language to module) {
            val text = docs.textOrNull("${language.folder}api/$module.md")
                ?: docs.textOrNull("api/$module.md")
                ?: return@getOrPut emptyMap()
            sectionsIn(text)
        }
    }

    private fun sectionsIn(text: String): Map<Pair<String, String>, List<String>> {
        val found = LinkedHashMap<Pair<String, String>, MutableList<String>>()
        var packageName = ""
        var open: Pair<String, String>? = null
        val lines = mutableListOf<String>()

        fun close() {
            open?.let { key -> found.getOrPut(key) { mutableListOf() } += lines.joinToString("\n").trimEnd() }
            open = null
            lines.clear()
        }
        text.lines().forEach { line ->
            when {
                line.startsWith(PACKAGE) || line.startsWith(PAKET) -> {
                    close()
                    packageName = line.substringAfter("## ").substringAfter(' ').trim()
                }

                line.startsWith("## ") -> {
                    close()
                }

                line.startsWith("### ") -> {
                    close()
                    open = packageName to line.removePrefix("### ").trim()
                    lines += line
                }

                open != null -> {
                    lines += line
                }
            }
        }
        close()
        return found
    }

    private val sections = HashMap<Pair<Language, String>, Map<Pair<String, String>, List<String>>>()

    /** The line of [text] that holds the most of [words], outside its fences of code, cut to a line's length. */
    private fun lineWithMostOf(
        words: Set<String>,
        text: String
    ): String? {
        var code = false
        return text.lines()
            .filter { line ->
                if (line.startsWith("```")) code = !code
                !code && !line.startsWith("#") && line.isNotBlank()
            }
            .map { line -> line to Search.wordsOf(line).count { it in words } }
            .filter { (_, count) -> count > 0 }
            .maxByOrNull { (_, count) -> count }
            ?.first
            ?.trim()
            ?.let { if (it.length > LINE) it.take(LINE).trimEnd() + "…" else it }
    }

    /** A line of Markdown as plain words, for a program to show: no marks of a list, a quote, code or emphasis. */
    private fun plainOf(line: String): String = line
        .removePrefix("- ")
        .removePrefix("> ")
        .replace(Regex("""[`*]"""), "")
        .replace(Regex("""^\|\s*|\s*\|$"""), "")
        .replace(Regex("""\s*\|\s*"""), ": ")
        .trim()

    private companion object {
        /** What a word found in each of a thing's texts weighs in a search. */
        const val TITLE = 12
        const val KEYWORDS = 8
        const val SUMMARY = 6
        const val FEATURES = 3
        const val DESCRIPTION = 3
        const val BODY = 1

        /** How many near names an answer to a name nobody declares offers, and how long a quoted line runs. */
        const val SUGGESTIONS = 5
        const val LINE = 220

        /** A package's heading in a module's reference, in English and in Turkish. */
        const val PACKAGE = "## Package "
        const val PAKET = "## Paket "
        const val RULES = "## Core rules"

        /** What a document a search of the documentation finds is. */
        const val PAGE = "page"
        const val GUIDE = "guide"
        const val REFERENCE = "reference"

        /** The line a front matter opens and closes with. */
        const val FRONT = "---"

        /** What an artifact's coordinates start with: the library's group and a colon. */
        const val GROUP = "com.pantrixui.android:"

        val PRETTY = Json { prettyPrint = true }

        fun flat(text: String): String = Search.flat(text)
    }
}

/** The first paragraph of [text]. */
internal fun firstParagraphOf(text: String): String = text.substringBefore("\n\n").trim()

/**
 * The first sentence of [text]: up to the first full stop of its first paragraph that ends a sentence, outside code,
 * as `llms.txt` cuts a page's summary.
 */
internal fun firstSentenceOf(text: String): String {
    val paragraph = firstParagraphOf(text)
    var code = false
    paragraph.forEachIndexed { index, char ->
        if (char == '`') code = !code
        val ends = index == paragraph.lastIndex || paragraph[index + 1] == ' '
        if (char == '.' && !code && ends) return paragraph.substring(0, index + 1)
    }
    return paragraph
}
