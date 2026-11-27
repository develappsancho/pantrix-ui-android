package com.pantrixui.android.plugins.ai

/**
 * The catalogue as Markdown for a coding assistant to read: a document for each page of the sample app, and a
 * reference of each module's public API. A page has what the sample app shows of it, its summary, its features, its
 * examples with all their code, and the API it documents, and the short examples of its components' annotations
 * besides. A module's reference has every public declaration of it, by package, written as a page writes one.
 *
 * Links between the documents are relative, as they stand beside each other, unless [baseUrl] says where they are
 * served from. What the documents say of their own, their headings and the words before a list, is in [language], the
 * language the catalogue was read in.
 *
 * A guide a documentation names by its file in the repository, `docs/guide/date-time/DATE_TIME_GUIDE.md`, is a link:
 * to the guide's document where it is a guide for apps, one of [guides], and else to its page under [repositoryUrl].
 * A reader outside the repository has neither the file nor its path.
 *
 * @param catalog what the documents say.
 * @param baseUrl the address the documents are served under, ending in a slash, or empty for links between files.
 * @param language the language of the documents' own words.
 * @param guides the titles of the guides for apps in [language], by their keys: `date-time` to `Date and Time Guide`.
 * @param repositoryUrl where a file of the repository is read, ending in a slash; empty to leave a path as it is.
 */
internal class AiMarkdown(
    private val catalog: AiCatalog,
    private val baseUrl: String = "",
    private val language: AiLanguage = AiLanguage.English,
    private val guides: Map<String, String> = emptyMap(),
    private val repositoryUrl: String = ""
) {
    private val byId: Map<String, AiDeclaration> = catalog.declarations.associateBy { it.id.orEmpty() }
    private val modules: Map<String, AiModule> = catalog.modules.associateBy { it.name }
    private val pagesByKey: Map<String, AiPage> = catalog.pages.associateBy { it.key }

    /** The document of [page], `pages/<key>.md`. */
    fun page(page: AiPage): String = buildString {
        appendLine("# ${page.title}")
        blank()
        appendLine(page.summary)
        val components = catalog.components.filter { it.page == page.key }
        if (components.isNotEmpty()) {
            blank()
            components.forEach { component ->
                val artifact = modules[component.module]?.artifact.orEmpty()
                appendLine(
                    "- `${component.function}` (`${component.packageName}`, `$artifact`): ${component.description} " +
                        "${words("Keywords", "Anahtar sözcükler")}: ${component.keywords.joinToString(", ")}."
                )
            }
        }
        if (page.features.isNotEmpty()) {
            section(words("Features", "Özellikler"))
            page.features.forEach { appendItem(it) }
        }
        val snippets = components.flatMap { it.snippets }
        if (snippets.isNotEmpty()) {
            section(words("Usage", "Kullanım"))
            snippets.forEachIndexed { index, snippet ->
                if (index > 0) blank()
                appendLine("### ${snippet.title}")
                blank()
                fence(snippet.code)
            }
        }
        if (page.examples.isNotEmpty()) {
            section(words("Examples", "Örnekler"))
            page.examples.forEachIndexed { index, example ->
                if (index > 0) blank()
                example(example)
            }
        }
        val api = page.api.mapNotNull { byId[it] }
        if (api.isNotEmpty()) {
            section("API")
            api.forEachIndexed { index, declaration ->
                if (index > 0) blank()
                declaration(declaration, level = 3, from = PAGES)
            }
        }
    }

    /**
     * The reference of [module], `api/<module>.md`: every public declaration of it, by package.
     *
     * @param title what the reference is called, its artifact by default.
     * @param only which of the module's declarations it holds, every one by default: `llms-full.txt` holds those no
     *   page documents, since its pages hold the rest.
     */
    fun module(
        module: AiModule,
        title: String = module.artifact,
        only: (AiDeclaration) -> Boolean = { true }
    ): String = buildString {
        appendLine("# $title")
        blank()
        appendLine(module.description)
        val declarations = catalog.declarations.filter { it.module == module.name && only(it) }
        declarations.groupBy { it.packageName.orEmpty() }.toSortedMap().forEach { (packageName, inPackage) ->
            section("${words("Package", "Paket")} $packageName")
            inPackage.forEachIndexed { index, declaration ->
                if (index > 0) blank()
                declaration(declaration, level = 3, from = API)
                if (declaration.pages.isNotEmpty()) {
                    blank()
                    val links = declaration.pages.mapNotNull { pagesByKey[it] }.joinToString(", ") { page ->
                        "[${page.title}](${link(from = API, to = "$PAGES/${page.key}.md")})"
                    }
                    appendLine("${words("Documented on", "Belgelendiği sayfalar")}: $links")
                }
            }
        }
    }

    private fun StringBuilder.example(example: AiExample) {
        appendLine("### ${example.title}")
        if (example.description.isNotEmpty()) {
            blank()
            appendLine(example.description)
        }
        blank()
        val imports = example.imports.joinToString("\n") { "import $it" }
        fence(if (imports.isEmpty()) example.code else imports + "\n\n" + example.code)
        if (example.appNames.isNotEmpty()) {
            blank()
            appendLine(
                words(
                    "What the code calls of the demo app itself, which an app writes for itself:",
                    "Kodun demo uygulamasının kendisinden çağırdıkları; bir uygulama bunları kendisi yazar:"
                )
            )
            blank()
            example.appNames.forEach { name ->
                appendItem(if (name.description.isEmpty()) "`${name.name}`" else "`${name.name}`: ${name.description}")
            }
        }
    }

    private fun StringBuilder.declaration(
        declaration: AiDeclaration,
        level: Int,
        from: String,
        on: String = ""
    ) {
        appendLine("${"#".repeat(level)} $on${titleOf(declaration)}")
        blank()
        declaration.packageName?.let { packageName ->
            val artifact = modules[declaration.module]?.artifact.orEmpty()
            val from = words("from `$artifact`", "`$artifact` içinden")
            appendLine("`import $packageName.${declaration.name}`, $from")
            blank()
        }
        declaration.deprecated?.let { deprecated ->
            appendLine("**${words("Deprecated", "Kullanımdan kalkıyor")}:** $deprecated")
            blank()
        }
        // A constant's value is what a reader of it wants to know.
        fence(declaration.value?.let { "${declaration.signature} = $it" } ?: declaration.signature)
        if (declaration.description.isNotEmpty()) {
            blank()
            appendLine(kotlinFences(declaration.description))
        }
        if (declaration.returns.isNotEmpty()) {
            blank()
            appendLine(returned(declaration.returns))
        }
        parameters(words("Parameters", "Parametreler"), declaration.parameters)
        declaration.constructors.forEach { constructor ->
            blank()
            appendLine("${words("Another constructor", "Başka bir kurucu")}:")
            blank()
            fence(constructor.signature)
            if (constructor.description.isNotEmpty()) {
                blank()
                appendLine(kotlinFences(constructor.description))
            }
            parameters(words("Its parameters", "Parametreleri"), constructor.parameters)
        }
        if (declaration.entries.isNotEmpty()) {
            blank()
            appendLine("${words("Entries", "Değerleri")}:")
            blank()
            declaration.entries.forEach { appendItem(described("`${it.name}`", it.description)) }
        }
        members(words("Members", "Üyeleri"), declaration.members.filter { it.id == null }, on = "")
        members(words("On the type", "Tipin kendisinde"), declaration.companion, on = "${declaration.name}.")
        declaration.members.filter { it.id != null }.forEach { type ->
            blank()
            declaration(type, level + 1, from, on = "$on${declaration.name}.")
        }
    }

    private fun StringBuilder.parameters(
        title: String,
        parameters: List<AiParameter>
    ) {
        if (parameters.isEmpty()) return
        blank()
        appendLine("$title:")
        blank()
        parameters.forEach { parameter ->
            val vararg = if (parameter.vararg) "vararg " else ""
            val said = listOf(parameter.description, parameter.defaultNote).filter { it.isNotEmpty() }
            appendItem(described("`$vararg${parameter.name}: ${parameter.type}`", said.joinToString(" ")))
        }
    }

    private fun StringBuilder.members(
        title: String,
        members: List<AiDeclaration>,
        on: String
    ) {
        if (members.isEmpty()) return
        blank()
        appendLine("$title:")
        blank()
        members.forEach { member ->
            val written = if (member.kind == "property") {
                "`$on${member.name}: ${member.type.orEmpty()}`"
            } else {
                // What is called on the type's name is written as the call is: the name first, with no `fun`.
                val signature = oneLine(member.signature)
                "`${if (on.isEmpty()) signature else signature.replaceFirst(FUN, on)}`"
            }
            val said = buildList {
                if (member.description.isNotEmpty()) add(member.description)
                member.parameters
                    .filter { it.description.isNotEmpty() }
                    .forEach { add("`${it.name}`: ${it.description}") }
                if (member.returns.isNotEmpty()) add(returned(member.returns))
            }
            appendItem(described(written, said.joinToString(BLOCK_GAP)))
        }
    }

    /** [signature] on one line, with no room inside its brackets where its lines were joined. */
    private fun oneLine(signature: String): String = signature.lines()
        .joinToString(" ") { it.trim() }
        .replace("( ", "(")
        .replace(" )", ")")

    /** What [returns], a function's `@return`, says, as a sentence of its own. */
    private fun returned(returns: String): String =
        words("Returns", "Döndürdüğü:") + " " + returns.replaceFirstChar { it.lowercaseChar() }

    /** The documents' own words: [english], or [turkish] in a document in Turkish. */
    private fun words(
        english: String,
        turkish: String
    ): String = if (language == AiLanguage.Turkish) turkish else english

    private fun titleOf(declaration: AiDeclaration): String =
        (declaration.receiver?.let { "$it." } ?: "") + declaration.name

    private fun described(
        written: String,
        description: String
    ): String = if (description.isEmpty()) written else "$written: $description"

    /**
     * The address of [to], a document of the catalogue in the documents' language, from a document in the folder
     * [from]: the Turkish documents stand in a folder of their own, which a served address names.
     */
    private fun link(
        from: String,
        to: String
    ): String =
        if (baseUrl.isNotEmpty()) baseUrl + language.folder + to else "../".repeat(from.count { it == '/' } + 1) + to

    /**
     * [line], a documentation's, with each guide it names by its file in the repository written as a link, as the
     * class says. A path inside a span of code with more in it stays as it is.
     */
    private fun guidesLinked(line: String): String = GUIDE_PATH.replace(line) { found ->
        val path = found.groupValues[1].ifEmpty { found.groupValues[3] }
        val key = found.groupValues[2].ifEmpty { found.groupValues[4] }
        val title = guides[key]
        when {
            title != null -> "[$title](${link(from = API, to = "${AiGuides.FOLDER}/$key.md")})"
            repositoryUrl.isNotEmpty() -> "[$path]($repositoryUrl$path)"
            else -> found.value
        }
    }

    private fun StringBuilder.section(title: String) {
        blank()
        appendLine("## $title")
        blank()
    }

    private fun StringBuilder.blank() {
        appendLine()
    }

    /**
     * [text], a documentation's, with each fence that names no language marked as Kotlin, as KDoc's code is, and
     * outside the fences each guide it names written as a link ([guidesLinked]).
     */
    private fun kotlinFences(text: String): String {
        var open = false
        return text.lines().joinToString("\n") { line ->
            val fence = line.trimStart().startsWith("```")
            val marked = when {
                fence && !open && line.trim() == "```" -> line.replace("```", "```kotlin")
                fence || open -> line
                else -> guidesLinked(line)
            }
            if (fence) open = !open
            marked
        }
    }

    private fun StringBuilder.fence(code: String) {
        appendLine("```kotlin")
        appendLine(code)
        appendLine("```")
    }

    /**
     * [text] as an item of a list: its first line after the mark, and every line under it indented to stand in the
     * item, a paragraph, a list and a fence of code among them.
     */
    private fun StringBuilder.appendItem(text: String) {
        kotlinFences(text).lines().forEachIndexed { index, line ->
            when {
                index == 0 -> appendLine("- $line")
                line.isEmpty() -> appendLine()
                else -> appendLine("  $line")
            }
        }
    }

    companion object {
        /** The folders the pages and the references of the modules are written in. */
        const val PAGES = "pages"
        const val API = "api"

        /**
         * A guide named by its file in the repository: in a span of code of its own, or as words. Its path and its key
         * are the first two groups in a span, the last two in words.
         */
        private val GUIDE_PATH = Regex(
            """`(docs/guide/([a-z0-9-]+)/[A-Z0-9_]+_GUIDE(?:\.en)?\.md)`""" +
                """|(?<![`\w/])(docs/guide/([a-z0-9-]+)/[A-Z0-9_]+_GUIDE(?:\.en)?\.md)"""
        )
        private val FUN = Regex("""\bfun\s+""")
        private const val BLOCK_GAP = "\n\n"
    }
}
