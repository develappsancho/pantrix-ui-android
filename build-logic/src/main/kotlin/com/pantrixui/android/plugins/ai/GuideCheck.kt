package com.pantrixui.android.plugins.ai

import com.pantrixui.android.plugins.democatalog.KotlinSource
import java.io.File

/**
 * Reads the guides against the rule that keeps their two languages together (CONTRIBUTING.md, "Languages"): a guide,
 * `X_GUIDE.md`, is written in Turkish in a folder of its own under `docs/guide`, and one for apps has its English
 * beside it, `X_GUIDE.en.md`, changed with it. The guides for the repository's own work stay Turkish. No compiler
 * reads a translation against what it translates, so the generator does, and stops the build where the two part:
 *
 * - **The place.** A guide stands in the folder named by its key, `docs/guide/date-time/` for `DATE_TIME_GUIDE`, so
 *   that its two languages are found together and its folder is its name among the documents.
 * - **The pair.** A guide for apps has its English, the English has its Turkish, and a guide for the repository's own
 *   work has no English.
 * - **The language lines.** The third line of the Turkish leads to the English,
 *   `English: [X_GUIDE.en.md](./X_GUIDE.en.md)`, and the third line of the English to the Turkish,
 *   `Türkçesi: [X_GUIDE.md](./X_GUIDE.md)`.
 * - **The shape.** The two have the same headings, by their levels and their numbers; the same tables, by their
 *   lines; the same fenced blocks, by their languages, and the same Kotlin once its comments and the insides of its
 *   strings are left out; the same list items, by their depths and their kinds; and the same images, or the English
 *   of one, `rules.en.png` for `rules.png`. A part a translation leaves out or adds shows here.
 * - **The links.** A link of either leads to a file of the repository, and a link to a place in a Markdown file to one
 *   of its headings, as GitHub names them. The English links the English of a guide that has one.
 *
 * @param guides the guides' texts by their paths from the root of the repository, in both languages:
 *   `docs/guide/date-time/DATE_TIME_GUIDE.md` and `docs/guide/date-time/DATE_TIME_GUIDE.en.md`.
 * @param repositoryGuides the guides for the repository's own work, by their names: `ROBORAZZI_GUIDE`.
 * @param read the text of a file of the repository by its path from the root, `CONTRIBUTING.md`: an empty text for a
 *   folder, and null for a path that is neither.
 */
internal class GuideCheck(
    private val guides: Map<String, String>,
    private val repositoryGuides: Set<String>,
    private val read: (String) -> String?
) {
    /** What is wrong with the guides, each problem with its file's path and its line where it has one. */
    fun problems(): List<String> {
        val problems = mutableListOf<String>()
        guides.keys.sorted().forEach { path ->
            val file = path.substringAfterLast('/')
            val found = GUIDE.matchEntire(file) ?: return@forEach
            val name = found.groupValues[1]
            val folder = "${AiGuides.GUIDES}/${AiGuides.keyOf(name)}"
            if (path.substringBeforeLast('/', "") != folder) {
                problems += "$path: a guide stands in the folder of its key, with its other language beside it: " +
                    "$folder/$file"
                return@forEach
            }
            val turkish = "$folder/$name$MARKDOWN"
            val english = "$folder/$name${AiGuides.ENGLISH}"
            when {
                found.groupValues[2].isNotEmpty() -> {
                    if (turkish !in guides) {
                        problems += "$english: the English of a guide stands beside its Turkish, $turkish, and there " +
                            "is none"
                    }
                }

                name in repositoryGuides -> {
                    if (english in guides) {
                        problems += "$english: $name is a guide for the repository's own work, which stays " +
                            "Turkish; a guide for apps is not named among AiDocsPlugin's REPOSITORY_GUIDES"
                    }
                }

                english !in guides -> {
                    problems += "$turkish: a guide for apps has its English beside it, " +
                        "$english, of the same shape; a guide for the repository's own work is named among " +
                        "AiDocsPlugin's REPOSITORY_GUIDES"
                }

                else -> {
                    problems += problemsOfPair(turkish, english)
                }
            }
        }
        return problems
    }

    /** What is wrong with a guide, [turkish], and its English, [english], which are both among [guides]. */
    private fun problemsOfPair(
        turkish: String,
        english: String
    ): List<String> {
        val problems = mutableListOf<String>()
        val turkishText = guides.getValue(turkish)
        val englishText = guides.getValue(english)
        val turkishFile = turkish.substringAfterLast('/')
        val englishFile = english.substringAfterLast('/')
        problems += listOfNotNull(
            languageLineOf(turkish, turkishText, "$ENGLISH_LINE [$englishFile](./$englishFile)"),
            languageLineOf(english, englishText, "${AiGuides.TURKISH} [$turkishFile](./$turkishFile)")
        )
        val turkishParts = partsOf(turkishText).groupBy { it.kind }
        val englishParts = partsOf(englishText).groupBy { it.kind }
        Kind.entries.forEach { kind ->
            difference(turkish, turkishParts[kind].orEmpty(), english, englishParts[kind].orEmpty())
                ?.let { problems += it }
        }
        problems += linksOf(turkish, turkishText, english = false)
        problems += linksOf(english, englishText, english = true)
        return problems
    }

    /** What is wrong with the third line of the guide at [path], which should be [expected], or null. */
    private fun languageLineOf(
        path: String,
        text: String,
        expected: String
    ): String? {
        if (text.lines().getOrNull(LANGUAGE_LINE - 1) == expected) return null
        return "$path:$LANGUAGE_LINE: the third line, after the title, leads to the other language: `$expected`"
    }

    // The shape.

    /** The kinds of parts of a guide whose translation has the same, in the order they are read. */
    private enum class Kind { Heading, Table, Block, Item, Image }

    /**
     * A part of a guide that its translation has too: what kind it is, the line it starts on, and what has to be the
     * same in the translation, written so that two of a kind are equal when they are.
     */
    private class Part(
        val kind: Kind,
        val line: Int,
        val value: String
    )

    /** The parts of [text], in their order. */
    private fun partsOf(text: String): List<Part> {
        val parts = mutableListOf<Part>()
        var block: Part? = null
        val code = mutableListOf<String>()
        var table = 0
        var rows = 0

        fun endTable() {
            if (rows > 0) parts += Part(Kind.Table, table, "$rows")
            rows = 0
        }
        text.lines().forEachIndexed { index, line ->
            val number = index + 1
            val trimmed = line.trim()
            val opened = block
            when {
                trimmed.startsWith(FENCE) && opened == null -> {
                    endTable()
                    block = Part(Kind.Block, number, trimmed.removePrefix(FENCE).trim())
                    code.clear()
                }

                trimmed.startsWith(FENCE) && opened != null -> {
                    val written = if (opened.value == KOTLIN) "$KOTLIN\n${maskedKotlin(code)}" else opened.value
                    parts += Part(Kind.Block, opened.line, written)
                    block = null
                }

                opened != null -> {
                    code += line
                }

                trimmed.startsWith("|") -> {
                    if (rows == 0) table = number
                    rows++
                }

                else -> {
                    endTable()
                    val heading = HEADING.find(line)
                    if (heading != null) {
                        val (level, numbered) = heading.destructured
                        parts += Part(Kind.Heading, number, "${level.length} $numbered")
                    } else {
                        ITEM.find(line)?.let { item ->
                            val kind = if (item.groupValues[2].first().isDigit()) NUMBERED else BULLET
                            parts += Part(Kind.Item, number, "${item.groupValues[1].length} $kind")
                        }
                        IMAGE.findAll(line).forEach { image ->
                            parts += Part(Kind.Image, number, image.groupValues[1].replace(ENGLISH_IMAGE, ".$1"))
                        }
                    }
                }
            }
        }
        endTable()
        return parts
    }

    /** [code], a block of Kotlin, without its comments and the insides of its strings, its spaces made one. */
    private fun maskedKotlin(code: List<String>): String =
        KotlinSource("", code.joinToString("\n")).code.replace(SPACES, " ").trim()

    /**
     * The first place where the parts of a kind of [english] are not those of [turkish], or null where they are the
     * same.
     */
    private fun difference(
        turkish: String,
        turkishParts: List<Part>,
        english: String,
        englishParts: List<Part>
    ): String? {
        val common = minOf(turkishParts.size, englishParts.size)
        (0 until common).firstOrNull { turkishParts[it].value != englishParts[it].value }?.let { at ->
            val ours = englishParts[at]
            val theirs = turkishParts[at]
            if (ours.kind == Kind.Block && ours.value.startsWith(KOTLIN) && theirs.value.startsWith(KOTLIN)) {
                return "$english:${ours.line}: the Kotlin of this block is not that of the Turkish's, " +
                    "$turkish:${theirs.line}, once their comments and the insides of their strings are left out"
            }
            return "$english:${ours.line}: ${describe(ours)}, where the Turkish has ${describe(theirs)}, " +
                "$turkish:${theirs.line}"
        }
        return when {
            turkishParts.size > common -> turkishParts[common].let { missing ->
                "$english: the Turkish has ${describe(missing)} at $turkish:${missing.line}, and the " +
                    "English has none there"
            }

            englishParts.size > common -> englishParts[common].let { extra ->
                "$english:${extra.line}: ${describe(extra)} that the Turkish, $turkish, does not have"
            }

            else -> null
        }
    }

    private fun describe(part: Part): String = when (part.kind) {
        Kind.Heading -> {
            val (level, number) = part.value.split(' ', limit = 2)
            "a heading of level $level" + if (number.isEmpty()) "" else " numbered $number"
        }

        Kind.Table -> {
            "a table of ${part.value} lines"
        }

        Kind.Block -> {
            part.value.substringBefore('\n').let { language ->
                if (language.isEmpty()) "a block with no language" else "a block of `$language`"
            }
        }

        Kind.Item -> {
            val (depth, kind) = part.value.split(' ')
            (if (kind == NUMBERED) "a numbered item" else "a bullet") + if (depth == "0") "" else " indented by $depth"
        }

        Kind.Image -> {
            "the image `${part.value}`"
        }
    }

    // The links.

    /** What is wrong with the links of the guide at [source], whose text is [text], each with its line. */
    private fun linksOf(
        source: String,
        text: String,
        english: Boolean
    ): List<String> {
        val problems = mutableListOf<String>()
        val folder = source.substringBeforeLast('/')
        proseOf(text).forEachIndexed { index, line ->
            val number = index + 1
            val spans = AiGuides.SPAN.findAll(line).map { it.range }.toList()
            AiGuides.LINK.findAll(line).filter { link -> spans.none { link.range.first in it } }.forEach { link ->
                val target = link.groupValues[2]
                if (AiGuides.isElsewhere(target)) return@forEach
                val written = target.substringBefore('#')
                val anchor = target.substringAfter('#', "")
                val path = if (written.isEmpty()) {
                    source
                } else {
                    File(folder, written).normalize().invariantSeparatorsPath
                }
                val content = guides[path] ?: read(path)
                if (content == null) {
                    problems += "$source:$number: `$target` leads to no file of the repository"
                    return@forEach
                }
                if (anchor.isNotEmpty() && path.endsWith(MARKDOWN) && anchor !in anchorsOf(content)) {
                    problems += "$source:$number: `$target` leads to no heading of $path"
                }
                val translated = path.removeSuffix(MARKDOWN) + AiGuides.ENGLISH
                val isTurkish = GUIDE.matchEntire(path.substringAfterLast('/'))?.groupValues?.get(2)?.isEmpty() == true
                if (english && number != LANGUAGE_LINE && isTurkish && translated in guides) {
                    val link = File(translated).relativeTo(File(folder)).invariantSeparatorsPath
                    problems += "$source:$number: `$target` is the Turkish of a guide that has its English: `$link`"
                }
            }
        }
        return problems
    }

    /** The places a link can lead to in [text], a Markdown file: its headings as GitHub names them. */
    private fun anchorsOf(text: String): Set<String> {
        val seen = mutableMapOf<String, Int>()
        return proseOf(text).mapNotNull { HEADING_TEXT.matchEntire(it)?.groupValues?.get(1) }.map { heading ->
            val slug = slugOf(heading)
            val times = seen.getOrDefault(slug, 0)
            seen[slug] = times + 1
            if (times == 0) slug else "$slug-$times"
        }.toSet()
    }

    /**
     * What GitHub names a heading's place: its text, a link's being its words, in small letters, with what is no
     * letter, digit, mark, space, hyphen or underscore left out and its spaces made hyphens.
     */
    private fun slugOf(heading: String): String = heading
        .replace(AiGuides.LINK) { it.groupValues[1] }
        .lowercase()
        .filter { it.isLetterOrDigit() || it == ' ' || it == '-' || it == '_' || Character.getType(it) in MARKS }
        .replace(' ', '-')

    /** The lines of [text], its fenced blocks made empty: the Markdown a reader reads as text, each line in place. */
    private fun proseOf(text: String): List<String> {
        var inside = false
        return text.lines().map { line ->
            val fence = line.trim().startsWith(FENCE)
            val kept = if (fence || inside) "" else line
            if (fence) inside = !inside
            kept
        }
    }

    private companion object {
        /** A guide's file, `DATE_TIME_GUIDE.md`, its English's with `.en`. */
        val GUIDE = Regex("""([A-Z0-9_]+${AiGuides.SUFFIX})(\.en)?\.md""")

        const val MARKDOWN = ".md"
        const val FENCE = "```"
        const val KOTLIN = "kotlin"
        const val NUMBERED = "numbered"
        const val BULLET = "bullet"

        /** The line of a guide that leads to the other language, after its title and a blank line. */
        const val LANGUAGE_LINE = 3

        /** What the line that leads to a guide's English starts with. */
        const val ENGLISH_LINE = "English:"

        val HEADING = Regex("""^(#{1,6})\s+(\d+(?:\.\d+)*\.)?""")
        val HEADING_TEXT = Regex("""#{1,6}\s+(.*?)\s*#*\s*""")
        val ITEM = Regex("""^(\s*)(\*|-|\d+\.)\s{1,4}\S""")

        /** What tells the English of an image from its Turkish: `.en` before the file's kind. */
        val ENGLISH_IMAGE = Regex("""\.en\.(\w+)$""")

        val IMAGE = Regex("""!\[[^\]]*]\(([^)]+)\)""")
        val SPACES = Regex("""\s+""")

        /** The marks a letter is written with, which GitHub keeps in a heading's place: the dot of `i̇` in `İ`. */
        val MARKS = setOf(
            Character.NON_SPACING_MARK.toInt(),
            Character.ENCLOSING_MARK.toInt(),
            Character.COMBINING_SPACING_MARK.toInt()
        )
    }
}
