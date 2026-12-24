package com.pantrixui.android.plugins.democatalog

/**
 * A documentation comment taken apart: what it says, as paragraphs and list items, and what its tags say of each
 * parameter and each property, and of what a function gives back.
 *
 * What it says is kept as plain text with two marks the sample app draws: a name between backticks is code, and a
 * block that starts with [BULLET] is a list item. A link, `[Name]`, becomes the name as code, without the package it
 * may be written with: the app has nowhere to follow it to.
 */
internal class Documentation(
    /** Its paragraphs and its list items, in the order they are written. */
    val blocks: List<String>,
    /** What `@param` and `@property` say, by the name they say it of. */
    val named: Map<String, String>,
    /** What `@return` says a function gives back, on one line. Empty for a comment that has no such tag. */
    val returns: String,
    /** What each `@throws` says is thrown and when, on one line: the type as code, then the words of the tag. */
    val throws: List<String> = emptyList()
) {
    val paragraphs: List<String> get() = blocks.filterNot { it.startsWith(BULLET) }

    val bullets: List<String> get() = blocks.filter { it.startsWith(BULLET) }.map { it.removePrefix(BULLET) }

    /** All of it as one text, a blank line between its blocks. */
    val text: String get() = blocks.joinToString(BLOCK_GAP)

    /**
     * It in another language: each block, each tag's text and what it says a function gives back, by [translate]. A
     * list item keeps its mark, which is no part of what it says.
     */
    fun translated(translate: (String) -> String): Documentation = Documentation(
        blocks = blocks.map { block ->
            if (block.startsWith(BULLET)) BULLET + translate(block.removePrefix(BULLET)) else translate(block)
        },
        named = named.mapValues { (_, said) -> translate(said) },
        returns = if (returns.isEmpty()) returns else translate(returns),
        throws = throws.map(translate)
    )

    companion object {
        const val BULLET = "- "
        const val FENCE = "```"
        const val BLOCK_GAP = "\n\n"

        private val NAMED_TAGS = setOf("@param", "@property")

        /** The tag that says what a function gives back: it names nothing, and its text starts right after it. */
        private const val RETURN = "@return"

        /** The tag that says what is thrown: a type, and then when. */
        private const val THROWS = "@throws"

        /** What [comment] says, or nothing for no comment. */
        fun of(comment: String?): Documentation {
            if (comment == null) return Documentation(emptyList(), emptyMap(), returns = "")
            val lines = comment.removePrefix("/**").removeSuffix("*/").lines().map(::withoutMargin)
            val firstTag = firstTagOf(lines)
            val (named, returns) = tagsOf(lines.drop(firstTag))
            // `@throws IllegalArgumentException when …` is kept with the names, by the tag and the type together.
            val (thrown, told) = named.entries.partition { it.key.startsWith(THROWS) }
            return Documentation(
                blocks = blocksOf(lines.take(firstTag)),
                named = told.associate { it.key to it.value },
                returns = returns,
                throws = thrown.map { (type, said) -> "`${type.removePrefix(THROWS).trim()}` $said".trim() }
            )
        }

        /**
         * Where the tags of a comment start: at its first line that starts with `@` and stands in no fenced block,
         * or after its last line where it has none. A line of code in a fence may start so too, as `@Composable`
         * does, and is part of what the comment says.
         */
        private fun firstTagOf(lines: List<String>): Int {
            var fenced = false
            lines.forEachIndexed { index, line ->
                when {
                    line.trimStart().startsWith(FENCE) -> fenced = !fenced
                    !fenced && line.startsWith("@") -> return index
                }
            }
            return lines.size
        }

        /** A comment's line without the star down its margin; the indent it has after the star is kept. */
        private fun withoutMargin(line: String): String {
            val trimmed = line.trim()
            return when {
                trimmed.startsWith("* ") -> line.trimStart().drop(2).trimEnd()
                trimmed.startsWith("*") -> trimmed.drop(1)
                else -> trimmed
            }
        }

        private fun blocksOf(lines: List<String>): List<String> {
            val blocks = mutableListOf<String>()
            val open = mutableListOf<String>()
            var fenced = false

            fun close() {
                if (open.isEmpty()) return
                // A blank line parts blocks: one inside a fence keeps a space, so that the fence stays one block.
                val kept = open.joinToString("\n") { it.ifEmpty { " " } }
                blocks += if (fenced) kept else inline(open.joinToString(" ") { it.trim() })
                open.clear()
            }
            lines.forEach { line ->
                when {
                    line.trimStart().startsWith(FENCE) -> {
                        // A fence closes the block before it, and the one it closes is kept line by line.
                        if (fenced) open += FENCE
                        close()
                        fenced = !fenced
                        if (fenced) open += FENCE
                    }

                    fenced -> {
                        open += line
                    }

                    line.isBlank() -> {
                        close()
                    }

                    line.startsWith(BULLET) -> {
                        close()
                        open += line
                    }

                    // A list item goes on in indented lines; a line that is not indented starts a paragraph.
                    !line.startsWith(" ") && open.firstOrNull()?.startsWith(BULLET) == true -> {
                        close()
                        open += line
                    }

                    else -> {
                        open += line
                    }
                }
            }
            close()
            return blocks
        }

        /**
         * What the tags on [lines] say: of each name a `@param` or a `@property` gives, by that name, and with them
         * what `@return` says; of what is thrown, by `@throws` and the type. A tag's text goes on in the lines under
         * it, up to the next tag. A tag of another kind says nothing here, and neither do the lines under it.
         */
        private fun tagsOf(lines: List<String>): Pair<Map<String, String>, String> {
            val named = linkedMapOf<String, MutableList<String>>()
            val returns = mutableListOf<String>()
            var open: MutableList<String>? = null
            lines.forEach { line ->
                if (line.startsWith("@")) {
                    val words = line.split(Regex("""\s+"""), limit = 3)
                    open = when {
                        words[0] == RETURN -> returns
                        words.size > 1 && words[0] in NAMED_TAGS -> named.getOrPut(words[1]) { mutableListOf() }
                        words.size > 1 && words[0] == THROWS -> named.getOrPut("$THROWS ${words[1]}") { mutableListOf() }
                        else -> null
                    }
                    // What a tag says stands after the name it gives, and right after the tag where it gives none.
                    open?.add(if (words[0] == RETURN) line.removePrefix(RETURN) else words.getOrElse(2) { "" })
                } else {
                    open?.add(line.trim())
                }
            }
            return named.mapValues { (_, said) -> inline(said.joinToString(" ")) } to inline(returns.joinToString(" "))
        }

        /**
         * A block's text on one line, its links turned to what the app draws. What already stands between backticks
         * is code and is left as it is: an index, `a[0]`, is no link.
         */
        fun inline(text: String): String = text
            .split('`')
            .mapIndexed { index, part -> if (index % 2 == 0) withoutLinks(part) else part }
            .joinToString("`")
            .replace(Regex("""\s+"""), " ")
            .trim()

        private fun withoutLinks(text: String): String = text
            .replace(Regex("""\[([^\]]+)]\[[^\]]+]"""), "$1")
            .replace(Regex("""\[([^\]]+)]\([^)]*\)"""), "$1")
            .replace(Regex("""\[([^\]\s][^\]]*)]""")) { link -> "`${link.groupValues[1].replace(PACKAGE, "")}`" }

        /**
         * The package a link names its target by, `com.pantrixui.android.components.elements.text.` before
         * `PantrixText`. A source links by the full name what it does not import; a reader is told the name, which is
         * the whole of what the app can show of it, and a line of a phone has no room for the rest.
         */
        private val PACKAGE = Regex("""^(?:[a-z_]\w*\.)+(?=[A-Z])""")
    }
}
