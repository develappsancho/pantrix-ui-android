package com.pantrixui.android.components.data.codeeditor

import androidx.compose.ui.text.TextRange

/**
 * The lines of a document that the editor's text field holds: from [first] up to [last], each as much of it as is
 * shown, joined by line feeds into [text].
 *
 * The field holds a window of lines round the caret and not the whole text: Compose lays out all of a field's text
 * at every keystroke, which a text of many megabytes would make slow. What is outside the window is drawn by the
 * editor, and the window moves with the caret.
 *
 * A line longer than [LONG_LINE] is shown up to there, in the field as it is drawn; the rest of it stays in the
 * document, and an edit in the part shown keeps it.
 *
 * @property document The document the window is of.
 * @property first The first line the window holds.
 * @property last The line after the last one it holds.
 */
internal class CodeWindow private constructor(
    val document: CodeDocument,
    val first: Int,
    val last: Int
) {
    /** How much of each of its lines the window shows. */
    private val shown = IntArray(last - first)

    /** Where each of its lines starts in [text]. */
    private val starts = IntArray(last - first)

    /** What the field holds: the window's lines, each as much of it as is shown, joined by line feeds. */
    val text: String

    init {
        text = buildString {
            document.lines(first, last).forEachIndexed { index, line ->
                if (index > 0) append(LINE_FEED)
                val count = minOf(line.length, LONG_LINE)
                starts[index] = length
                shown[index] = count
                append(line, 0, count)
            }
        }
    }

    /** How many lines the window holds. */
    val lineCount: Int get() = last - first

    /** Whether the window holds the line at [index]. */
    fun holds(index: Int): Boolean = index in first until last

    /** How much of the line at [index], one the window holds, it shows. */
    fun shownOf(index: Int): Int = shown[index - first]

    /** Whether the window shows the line at [index] in part: a line longer than [LONG_LINE]. */
    fun cuts(index: Int): Boolean = holds(index) && shown[index - first] < document.line(index).length

    /** Where the line at [index], one the window holds, starts in [text]. */
    fun fieldStartOf(index: Int): Int = starts[index - first]

    /** The line of the document that [place], a place in [text], is on. */
    fun lineOfField(place: Int): Int {
        var low = 0
        var high = starts.size - 1
        while (low < high) {
            val middle = (low + high + 1) / 2
            if (starts[middle] <= place) low = middle else high = middle - 1
        }
        return first + low
    }

    /**
     * The place in [text] of [offset], a place in the document. A place before the window is its start, one after it
     * its end, and one in the part of a long line that is not shown the end of what is.
     */
    fun toField(offset: Int): Int {
        val start = document.lineStart(first)
        val end = document.lineEnd(last - 1)
        return when {
            offset <= start -> {
                0
            }

            offset >= end && !cuts(last - 1) -> {
                text.length
            }

            else -> {
                val line = document.lineOf(offset.coerceAtMost(end))
                fieldStartOf(line) + (offset - document.lineStart(line)).coerceAtMost(shownOf(line))
            }
        }
    }

    /** [range], a range of the document, as a range of [text]. */
    fun toField(range: TextRange): TextRange = TextRange(toField(range.start), toField(range.end))

    /**
     * The place in the document of [place], a place in [text].
     *
     * @param pastTheHiddenPart where the place is the end of what a long line shows: whether it stands for the line's
     *   own end, after the part that is not shown, as the start of a range that takes the line feed after it does. By
     *   default it stands before that part, where what is typed there goes.
     */
    fun toDocument(
        place: Int,
        pastTheHiddenPart: Boolean = false
    ): Int {
        val line = lineOfField(place.coerceIn(0, text.length))
        val column = (place - fieldStartOf(line)).coerceIn(0, shownOf(line))
        val atTheCut = column == shownOf(line) && cuts(line)
        return if (atTheCut && pastTheHiddenPart) document.lineEnd(line) else document.lineStart(line) + column
    }

    /**
     * Whether the field can hold [range], a range of the document, as it is: both its ends on lines the window holds,
     * and neither in the part of a long line that is not shown.
     */
    fun covers(range: TextRange): Boolean = shows(range.start) && shows(range.end)

    /**
     * The same window over [now], a document made from this one's: the same first line, [grown] lines more, and no
     * more lines than [now] has.
     */
    fun over(
        now: CodeDocument,
        grown: Int
    ): CodeWindow = of(now, first, last + grown)

    internal companion object {
        /** The window of [document] from [first] up to [last], each kept inside the document's lines. */
        fun of(
            document: CodeDocument,
            first: Int,
            last: Int
        ): CodeWindow {
            val from = first.coerceIn(0, document.lineCount - 1)
            return CodeWindow(document, from, last.coerceIn(from + 1, document.lineCount))
        }

        /**
         * A window of [document] round the line at [center]: the lines on either side of it in turn, until it holds
         * [lines] of them, or more than [characters] are shown.
         */
        fun around(
            document: CodeDocument,
            center: Int,
            lines: Int = WINDOW_LINES,
            characters: Int = WINDOW_CHARACTERS
        ): CodeWindow {
            val middle = center.coerceIn(0, document.lineCount - 1)
            var first = middle
            var last = middle + 1
            var weight = minOf(document.line(middle).length, LONG_LINE)
            var before = true

            fun roomLeft(): Boolean = last - first < lines && weight < characters
            while (roomLeft() && (first > 0 || last < document.lineCount)) {
                val takesBefore = if (first == 0) false else before || last == document.lineCount
                val next = if (takesBefore) first - 1 else last
                weight += minOf(document.line(next).length, LONG_LINE) + 1
                if (takesBefore) first-- else last++
                before = !takesBefore
            }
            return CodeWindow(document, first, last)
        }
    }
}

/** Whether the window shows [offset], a place of the document: on a line it holds, and in the part it shows. */
private fun CodeWindow.shows(offset: Int): Boolean {
    val line = document.lineOf(offset)
    return holds(line) && offset - document.lineStart(line) <= shownOf(line)
}

/**
 * How many characters of a line the editor shows. A line longer than this is shown up to here, with a mark that
 * says how much more it holds, and kept whole in the text.
 */
internal const val LONG_LINE = 10_000

/**
 * How many lines the window round the caret holds at most: a phone's screen of them and more. The field lays its
 * whole text out again at every key, and a key costs about as much as the lines it holds; the lines past it are
 * drawn by the editor.
 */
internal const val WINDOW_LINES = 60

/** How many characters the window round the caret shows at most: the lines of a few long ones. */
internal const val WINDOW_CHARACTERS = 8_000

private const val LINE_FEED = '\n'
