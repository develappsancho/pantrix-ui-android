package com.pantrixui.android.plugins.ai

/** What the documents for coding assistants take from the README: what the library is, and the smallest app there is. */
internal object AiReadme {
    /**
     * The first paragraph of a Markdown document, on one line: after its title, the line that leads to its other
     * language and its badges, which are pictures and say nothing of what the library is.
     */
    fun firstParagraphOf(markdown: String): String = markdown.lines()
        .dropWhile { it.isBlank() || it.startsWith("#") || it.startsWith(AiGuides.TURKISH) || it.isABadge() }
        .takeWhile { it.isNotBlank() }
        .joinToString(" ") { it.trim() }

    /** The code of the first block of Kotlin of a Markdown document, or null for a document that has none. */
    fun firstKotlinOf(markdown: String): String? {
        val lines = markdown.lines()
        val open = lines.indexOfFirst { it.trim() == KOTLIN_FENCE }
        if (open < 0) return null
        val close = lines.drop(open + 1).indexOfFirst { it.trim() == FENCE }
        if (close < 0) return null
        return lines.subList(open + 1, open + 1 + close).joinToString("\n")
    }

    /** Whether a line opens with a picture, or with one that is a link. */
    private fun String.isABadge(): Boolean = startsWith("![") || startsWith("[![")

    private const val KOTLIN_FENCE = "```kotlin"
    private const val FENCE = "```"
}
