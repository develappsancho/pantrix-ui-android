package com.pantrixui.android.plugins.ai

/**
 * The catalogue as the two files of llmstxt.org that a coding assistant reads first.
 *
 * - `llms.txt` is the index: what the library is, its artifacts and the tools published with it, the smallest app there
 *   is and the rules code that uses it keeps to, then a line for each page of the sample app under its group, a line
 *   for each guide, a line for each module's reference, and the rest under `Optional`, which an assistant short of
 *   room may leave. It is small enough to be read whole.
 * - `llms-full.txt` is all of it in one file, for an assistant that takes everything in at once: the same opening,
 *   every page in the order of the menu, the guides, and after them the API no page documents. A declaration a page
 *   documents is written once, on its page.
 *
 * @param catalog what the files say.
 * @param markdown what writes the pages and the references, which `llms-full.txt` holds as they are.
 * @param description what the library is, in Markdown, as its README says it first.
 * @param example the smallest app there is, as the README shows it first, or null where it shows none.
 * @param schema the file name of the schema of `pantrix-ui-android.json`.
 * @param baseUrl the address the documents are served under, ending in a slash, or empty for links between files.
 * @param rules the rules code that uses the library keeps to, as the skill `pantrix-ui-android` writes them, or null
 *   where there is no skill to take them from.
 * @param skill the path of that skill's `SKILL.md` among the documents, or null where there is none.
 * @param guides the guides for apps, as the documents give them, or null where there are none.
 * @param tools the artifacts published for an app's tools beside the library's modules,
 *   `com.pantrixui.android:detekt-rules`, with what each is for, in the order the files list them.
 */
internal class AiLlms(
    private val catalog: AiCatalog,
    private val markdown: AiMarkdown,
    private val description: String,
    private val example: String?,
    private val schema: String,
    private val baseUrl: String = "",
    private val rules: String? = null,
    private val skill: String? = null,
    private val guides: AiGuides? = null,
    private val tools: Map<String, String> = emptyMap()
) {
    /** The guides the files hold, in the order of their keys. */
    private val written: List<AiGuide> = guides?.guides.orEmpty()

    /** The index, `llms.txt`: what the library is, and a line for each page, each guide and each module's reference. */
    fun index(): String = buildString {
        opening(
            "Each page below is a page of the demo app as Markdown: what it is for, what it can do, examples whose " +
                "code the demo compiles, with their imports, and the API it documents." +
                (if (written.isEmpty()) "" else " $GUIDES_ARE") +
                " A module's API reference has every public declaration of the module, and `$FULL` all of it in one " +
                "file."
        )
        skill?.let {
            appendLine()
            appendLine(
                "An assistant given ${AiJson.NAME}'s MCP server, `${AiSkill.NAME}`, asks these same documents " +
                    "through its tools, and one given the skill `${AiSkill.NAME}` has these rules, how a screen is " +
                    "built and how the parts of the library fit together."
            )
        }
        catalog.categories.forEach { category ->
            val pages = catalog.pages.filter { it.category == category.key }
            if (pages.isEmpty()) return@forEach
            section(category.title)
            pages.forEach { page ->
                appendLine("- [${page.title}](${link("${AiMarkdown.PAGES}/${page.key}.md")}): ${noteOf(page)}")
            }
        }
        if (written.isNotEmpty()) {
            section(GUIDES)
            written.forEach { guide ->
                appendLine("- [${guide.title}](${link(guide.path)}): ${firstSentenceOf(guide.summary)}")
            }
        }
        section("API reference")
        catalog.modules.forEach { module ->
            appendLine("- [${module.artifact}](${link("${AiMarkdown.API}/${module.name}.md")}): ${module.description}")
        }
        section(OPTIONAL)
        appendLine(
            "- [${AiJson.FILE}](${link(AiJson.FILE)}): The library as data, for tools: its pages with their " +
                "examples, its components and every public declaration with its parameters."
        )
        appendLine("- [$schema](${link(schema)}): The JSON Schema that says what ${AiJson.FILE} holds.")
        val held = if (written.isEmpty()) "Every page" else "Every page, every guide"
        appendLine("- [$FULL](${link(FULL)}): $held and the rest of the API in one file.")
        appendLine(
            "- [$CHANGELOG](${link(CHANGELOG)}): What changed in each version, for someone who uses the library."
        )
        skill?.let { path ->
            appendLine(
                "- [$path](${link(path)}): The skill `${AiSkill.NAME}`: these rules, how a screen is built, and " +
                    "references on how the parts of the library fit together, for an assistant to install."
            )
        }
    }

    /** All of it in one file, `llms-full.txt`: every page, every guide, and after them the API no page documents. */
    fun full(): String = buildString {
        opening(
            "This file holds every page of the demo app as Markdown, in the order of its menu: what it is for, what " +
                "it can do, examples whose code the demo compiles, with their imports, and the API it documents. " +
                if (written.isEmpty()) {
                    "After the pages comes the API no page documents, by module."
                } else {
                    "After the pages come the guides, which tell how a part of the library is used across an app, " +
                        "and after them the API no page documents, by module."
                }
        )
        catalog.pages.forEach { page ->
            appendLine()
            append(markdown.page(page))
        }
        guides?.let { all ->
            written.forEach { guide ->
                appendLine()
                append(all.plain(guide))
            }
        }
        catalog.modules.forEach { module ->
            val unlisted = catalog.declarations.any { it.module == module.name && it.pages.isEmpty() }
            if (!unlisted) return@forEach
            appendLine()
            append(markdown.module(module, "${module.artifact}: the API no page documents") { it.pages.isEmpty() })
        }
    }

    /**
     * What both files open with: the library, its artifacts and its tools, the smallest app, and [what] the file holds.
     */
    private fun StringBuilder.opening(what: String) {
        appendLine("# ${AiJson.NAME}")
        appendLine()
        appendLine("> $description")
        appendLine()
        appendLine("Version `${catalog.version}`, under the Maven group `${AiJson.GROUP}`:")
        appendLine()
        catalog.modules.forEach { appendLine("- `${it.artifact}`: ${it.description}") }
        if (tools.isNotEmpty()) {
            appendLine()
            appendLine("For an app's tools, in the same version:")
            appendLine()
            tools.forEach { (artifact, said) -> appendLine("- `$artifact`: $said") }
        }
        example?.let { code ->
            appendLine()
            appendLine("```kotlin")
            appendLine(code)
            appendLine("```")
        }
        rules?.let { said ->
            appendLine()
            appendLine("Code that uses ${AiJson.NAME} keeps to these rules:")
            appendLine()
            appendLine(said)
        }
        appendLine()
        appendLine(what)
    }

    /**
     * What the index says of [page]: the first sentence of its summary, and the composables it is the page of, which
     * a reader looks the page up by.
     */
    private fun noteOf(page: AiPage): String {
        val composables = catalog.components.filter { it.page == page.key }.map { "`${it.function}`" }
        val named = when (composables.size) {
            0 -> ""
            1 -> " Composable: ${composables.single()}."
            else -> " Composables: ${composables.joinToString(", ")}."
        }
        return firstSentenceOf(page.summary) + named
    }

    private fun link(path: String): String = baseUrl + path

    private fun StringBuilder.section(title: String) {
        appendLine()
        appendLine("## $title")
        appendLine()
    }

    companion object {
        const val INDEX = "llms.txt"
        const val FULL = "llms-full.txt"
        const val CHANGELOG = "CHANGELOG.md"

        /** The section of the guides in the index, and what the index says of them. */
        private const val GUIDES = "Guides"
        private const val GUIDES_ARE = "A guide tells how a part of the library is used across an app: the problem " +
            "every Android app with Jetpack Compose has there, the library's answer, its pitfalls and how it is " +
            "tested."

        /** The section of an index whose files an assistant short of room may leave, as llmstxt.org names it. */
        private const val OPTIONAL = "Optional"

        /**
         * The first sentence of [text]'s first paragraph: up to the first full stop that ends a sentence, one with
         * room or nothing after it and outside code, where `PantrixTheme.colors` has one of its own.
         */
        fun firstSentenceOf(text: String): String {
            val paragraph = text.substringBefore("\n\n").trim()
            var code = false
            paragraph.forEachIndexed { index, char ->
                if (char == '`') code = !code
                val ends = index == paragraph.lastIndex || paragraph[index + 1] == ' '
                if (char == '.' && !code && ends) return paragraph.substring(0, index + 1)
            }
            return paragraph
        }
    }
}
