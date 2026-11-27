package com.pantrixui.android.plugins.ai

import java.io.File

/**
 * The guides that are written for apps, as the documents give them in one [language]: each one as a document of its
 * own, `guides/<key>.md` in English and `tr/guides/<key>.md` in Turkish, and the English of all of them in
 * `llms-full.txt`. A guide's key is its name without `_GUIDE`, in small letters and with hyphens, and is the folder it
 * stands in under `docs/guide`: `docs/guide/date-time/DATE_TIME_GUIDE.en.md` is `guides/date-time.md`.
 *
 * A document holds one language, so the line that leads to the other is left out, and so is the sign before the
 * title. Each link is written for where the guide stands among the documents: a link to another guide leads to that
 * one's document in the same language, and a link to another file of the repository to its page under
 * [repositoryUrl], since the documents do not hold it. `llms-full.txt` holds no links, so there a link is its text.
 *
 * @param texts the guides in [language], by their paths from the root of the repository:
 *   `docs/guide/date-time/DATE_TIME_GUIDE.en.md`.
 * @param repositoryUrl where a file of the repository is read, ending in a slash: the file's path from the root of the
 *   repository is put after it.
 * @param baseUrl the address the documents are served under, ending in a slash, or empty for links between files.
 * @param language the language of [texts], which says where their documents stand.
 */
internal class AiGuides(
    texts: Map<String, String>,
    private val repositoryUrl: String,
    private val baseUrl: String = "",
    private val language: GuideLanguage = GuideLanguage.English
) {
    /** The guides, in the order of their keys. */
    val guides: List<AiGuide> =
        texts.map { (source, text) -> AiGuide(source, text, language) }.sortedBy { it.key }

    private val bySource: Map<String, AiGuide> = guides.associateBy { it.source }

    /** The guides' titles by their keys: what a documentation that names a guide's file links it by. */
    fun titles(): Map<String, String> = guides.associate { it.key to it.title }

    /** The document of [guide], `guides/<key>.md`. */
    fun document(guide: AiGuide): String = written(guide) { text, target -> "[$text](${linkOf(guide, target)})" }

    /** [guide] as `llms-full.txt` holds it: every link is its text. */
    fun plain(guide: AiGuide): String = written(guide) { text, _ -> text }

    /** [guide] from its title on, without the line to its Turkish, with each of its links written by [link]. */
    private fun written(
        guide: AiGuide,
        link: (text: String, target: String) -> String
    ): String {
        val lines = guide.text.trimEnd().lines()
        val body = lines.drop(lines.indexOfFirst { it.startsWith(TITLE) } + 1)
            .dropWhile { it.isBlank() }
            .let { rest -> if (rest.firstOrNull()?.startsWith(language.otherLine) == true) rest.drop(1) else rest }
            .dropWhile { it.isBlank() }
        var inside = false
        val relinked = body.map { line ->
            val fence = line.trim().startsWith(FENCE)
            val kept = if (fence || inside) line else relinked(line, link)
            if (fence) inside = !inside
            kept
        }
        return (listOf("$TITLE${guide.title}", "") + relinked).joinToString("\n", postfix = "\n")
    }

    /** [line] with each of its links written by [link]: a link inside a span of code is code, and stays as it is. */
    private fun relinked(
        line: String,
        link: (text: String, target: String) -> String
    ): String {
        val spans = SPAN.findAll(line).map { it.range }.toList()
        return LINK.replace(line) { found ->
            if (spans.any { found.range.first in it }) found.value else link(found.groupValues[1], found.groupValues[2])
        }
    }

    /** Where [target], a link of [guide] as its file writes it, leads from the guide's document. */
    private fun linkOf(
        guide: AiGuide,
        target: String
    ): String {
        if (isElsewhere(target) || target.startsWith("#")) return target
        val file = target.substringBefore('#')
        val anchor = target.removePrefix(file)
        val path = File(guide.folder, file).normalize().invariantSeparatorsPath
        // A guide that leads to the other language's file of a guide leads to that guide in its own language.
        val other = bySource[path] ?: bySource[path.removeSuffix(MARKDOWN) + ENGLISH]
            ?: bySource[path.removeSuffix(ENGLISH) + MARKDOWN]
        return (if (other != null) documentLink(other.path) else repositoryUrl + path) + anchor
    }

    /** The address of [to], a document, from a guide's document: as many folders up as the guides stand deep. */
    private fun documentLink(to: String): String =
        if (baseUrl.isNotEmpty()) baseUrl + to else "../".repeat(language.folder.count { it == '/' } + 1) + to

    companion object {
        /** The folder of the guides among the documents. */
        const val FOLDER = "guides"

        /** The folder of the guides in the repository: each guide stands in a folder of its own, named by its key. */
        const val GUIDES = "docs/guide"

        /** The end of a guide's English's name, after the name of the guide: `DATE_TIME_GUIDE.en.md`. */
        const val ENGLISH = ".en.md"

        /** What a guide's name ends in. */
        const val SUFFIX = "_GUIDE"

        /** What the line that leads to a guide's Turkish starts with. */
        const val TURKISH = "Türkçesi:"

        /** What the line that leads to a guide's English starts with. */
        const val ENGLISH_LINE = "English:"

        private const val MARKDOWN = ".md"
        private const val TITLE = "# "
        private const val FENCE = "```"

        /** A link, `[text](target)`, and not an image, `![text](target)`. */
        val LINK = Regex("""(?<!!)\[([^\]]*)]\(([^)\s]+)\)""")
        val SPAN = Regex("""`[^`]*`""")

        /** Whether [target], a link, leads out of the repository: a page of the web or an address to write to. */
        fun isElsewhere(target: String): Boolean = "://" in target || target.startsWith("mailto:")

        /**
         * The key of a guide, by its name or its file, `DATE_TIME_GUIDE`, `DATE_TIME_GUIDE.md` or
         * `DATE_TIME_GUIDE.en.md`: the name without `_GUIDE`, in small letters and with hyphens, `date-time`.
         */
        fun keyOf(name: String): String =
            name.removeSuffix(ENGLISH).removeSuffix(MARKDOWN).removeSuffix(SUFFIX).lowercase().replace('_', '-')
    }
}

/**
 * A language the documents hold the guides for apps in: English, which every guide for apps has, and Turkish, the
 * language they are written in.
 *
 * @property folder where its documents stand among the documents.
 * @property otherLine what the line that leads to the guide in the other language starts with.
 */
internal enum class GuideLanguage(
    val folder: String,
    val otherLine: String
) {
    /** The guides' English, `guides/<key>.md`: what an assistant reads. */
    English(AiGuides.FOLDER, AiGuides.TURKISH),

    /** The guides' Turkish, `tr/guides/<key>.md`: what a reader in Turkish, a Turkish site, reads. */
    Turkish("tr/${AiGuides.FOLDER}", AiGuides.ENGLISH_LINE)
}

/**
 * A guide for apps, in one language.
 *
 * @property source its file's path from the root of the repository, `docs/guide/date-time/DATE_TIME_GUIDE.en.md`.
 * @property text what the file says.
 * @property language the language it is written in.
 */
internal class AiGuide(
    val source: String,
    val text: String,
    val language: GuideLanguage = GuideLanguage.English
) {
    /** The folder it stands in, in the repository: `docs/guide/date-time`. */
    val folder: String = source.substringBeforeLast('/', "")

    /** Its key, its name without `_GUIDE` in small letters and with hyphens: `date-time`. */
    val key: String = AiGuides.keyOf(source.substringAfterLast('/'))

    /** Its document's path among the documents, `guides/date-time.md` or, in Turkish, `tr/guides/date-time.md`. */
    val path: String = "${language.folder}/$key.md"

    /** Its title, without the sign the file puts before it: `Date and Time Guide`. */
    val title: String = text.lines().firstOrNull { it.startsWith("# ") }.orEmpty().removePrefix("# ").trim()
        .dropWhile { !it.isLetterOrDigit() }

    /** Its first paragraph after the title and the line to its other language, on one line: what it is about. */
    val summary: String = text.lines()
        .dropWhile { !it.startsWith("# ") }
        .drop(1)
        .dropWhile { it.isBlank() || it.startsWith(language.otherLine) }
        .takeWhile { it.isNotBlank() }
        .joinToString(" ") { it.trim() }
}
