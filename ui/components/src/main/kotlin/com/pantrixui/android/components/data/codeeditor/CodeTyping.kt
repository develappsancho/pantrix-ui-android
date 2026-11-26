package com.pantrixui.android.components.data.codeeditor

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextRange

/**
 * The help an editor gives with what is typed: the indent a line feed carries on, the bracket or the quote that
 * closes the one typed, the closing one typed over, and the empty pair taken out at once.
 *
 * @property syntax The language's brackets, quotes and comments.
 * @property indent One step of indent: spaces, or a tab.
 * @property closesPairs Whether a bracket or a quote that is typed is closed at once.
 * @param highlights What tells a place in a string or a comment, where nothing is closed or paired.
 */
@Immutable
internal class CodeAids(
    val syntax: CodeSyntax,
    val indent: String,
    val closesPairs: Boolean,
    highlights: CodeHighlights<Any>?
) {
    /** What tells a place in a string or a comment. */
    val quiet: CodeQuiet = CodeQuiet(syntax, highlights)

    /**
     * What is to be put in for what was [typing] typed, or nothing where it goes in as it was typed.
     *
     * @param typedOver whether the closing bracket or quote at a place is one the editor put in, which a closing
     *   one typed there types over.
     */
    fun aid(
        document: CodeDocument,
        typing: Typing,
        typedOver: (Int) -> Boolean
    ): EditAid? {
        val start = typing.start
        val selection = typing.selection
        val atTheCaret = selection.min == start && selection.max == typing.end
        val one = atTheCaret && typing.inserted.length == 1
        val backspace = typing.inserted.isEmpty() && selection.collapsed && selection.start == typing.end
        return when {
            atTheCaret && typing.inserted == "\n" -> lineFeed(document, start, typing.end)
            one && typesOver(document, typing, typedOver) -> EditAid(start, start, "", TextRange(start + 1))
            one && closes(document, typing) -> closing(document, typing)
            backspace && typing.end - start == 1 -> takeOutPair(document, start)
            else -> null
        }
    }

    /**
     * A line feed that carries the indent of the line it was typed in on, with one step more after an opening
     * bracket; where the bracket's closing one followed the caret, it goes on a line of its own under the opening
     * one's line.
     */
    private fun lineFeed(
        document: CodeDocument,
        start: Int,
        end: Int
    ): EditAid? {
        val line = document.lineOf(start)
        val lineStart = document.lineStart(line)
        val before = document.line(line).substring(0, start - lineStart)
        val lead = before.takeWhile { it == ' ' || it == '\t' }
        val last = before.indexOfLast { !it.isWhitespace() }
        val closer = before.getOrNull(last)?.let(syntax::closerOf)?.takeUnless { quiet.at(document, lineStart + last) }
        val endLine = document.lineOf(end)
        val after = document.line(endLine).substring(end - document.lineStart(endLine))
        val spaces = after.length - after.trimStart().length
        val splits = closer != null && after.getOrNull(spaces) == closer
        val inner = if (closer != null) lead + indent else lead
        return when {
            splits -> EditAid(start, end + spaces, "\n$inner\n$lead", TextRange(start + 1 + inner.length))
            inner.isEmpty() -> null
            else -> EditAid(start, end, "\n$inner", TextRange(start + 1 + inner.length))
        }
    }

    /** Whether the character typed at the caret is the closing one the editor put in after it, to be typed over. */
    private fun typesOver(
        document: CodeDocument,
        typing: Typing,
        typedOver: (Int) -> Boolean
    ): Boolean = typing.selection.collapsed &&
        document.characterAt(typing.start) == typing.inserted[0] &&
        typedOver(typing.start)

    /**
     * Whether the character typed is to be closed at once: an opening bracket or a quote, not in a string or a
     * comment, typed over a selection or before a space, a closing bracket or the line's end; a quote not after a
     * letter or a digit.
     */
    private fun closes(
        document: CodeDocument,
        typing: Typing
    ): Boolean {
        val typed = typing.inserted[0]
        val start = typing.start
        val next = document.characterAt(start)
        return when {
            !closesPairs || syntax.closingOf(typed) == null || quiet.inside(document, start) -> false
            !typing.selection.collapsed -> true
            typed in syntax.quotes && document.characterAt(start - 1)?.isLetterOrDigit() == true -> false
            else -> next == null || next.isWhitespace() || syntax.openerOf(next) != null || next in CLOSE_BEFORE
        }
    }

    /** The character typed and the one that closes it, round what was selected: the selection stays on it. */
    private fun closing(
        document: CodeDocument,
        typing: Typing
    ): EditAid {
        val typed = typing.inserted[0]
        val start = typing.start
        val selected = document.substring(start, typing.end)
        val inner = TextRange(start + 1, start + 1 + selected.length)
        return EditAid(start, typing.end, "$typed$selected${syntax.closingOf(typed)}", inner, closed = inner.end)
    }

    /** Backspace on an opening bracket or a quote with its closing one after it: the closing one goes too. */
    private fun takeOutPair(
        document: CodeDocument,
        start: Int
    ): EditAid? {
        val closer = document.characterAt(start)?.let(syntax::closingOf)
        val pair = closesPairs && closer != null && document.characterAt(start + 1) == closer
        return if (pair) EditAid(start, start + 2, "", TextRange(start)) else null
    }
}

/**
 * What was typed: [inserted] in place of the text from [start] up to [end], while the state's selection was
 * [selection].
 */
internal data class Typing(
    val start: Int,
    val end: Int,
    val inserted: String,
    val selection: TextRange
)

/**
 * What the editor puts in for what was typed: [text] in place of the text from [start] up to [end], and the
 * selection then.
 *
 * @property closed The place of the closing bracket or quote the editor put in, which is typed over, or nothing.
 */
internal class EditAid(
    val start: Int,
    val end: Int,
    val text: String,
    val selection: TextRange,
    val closed: Int? = null
)

/**
 * The closing brackets and quotes the editor put in on the caret's line, which a closing one typed there types over.
 * They are known for the text they were put in, and forgotten once the text changes in any other way.
 */
internal class Closers {
    private var places: List<Int> = emptyList()

    /** The state's revision the places are of. */
    private var revision: Int = -1

    /** Whether the place [at] holds a closing one the editor put in, in the text of [revision]. */
    fun has(
        at: Int,
        revision: Int
    ): Boolean = revision == this.revision && at in places

    /**
     * Moves the places along with [changes], made in the text of [before], and takes [closed] on: the places that
     * are now on the caret's line, in the text of [after].
     */
    fun follow(
        changes: List<CodeChange>,
        before: Int,
        after: Int,
        closed: Int?,
        line: (Int) -> Int,
        caretLine: Int
    ) {
        val kept = if (before == revision) places else emptyList()
        val moved = kept.mapNotNull { place ->
            changes.fold<CodeChange, Int?>(place) { at, change -> at?.let { change.moved(it) } }
        }
        places = (moved + listOfNotNull(closed)).filter { line(it) == caretLine }
        revision = after
    }
}

/** Where [place] is after this change, or nothing where the change took it out. */
private fun CodeChange.moved(place: Int): Int? {
    val end = start + removed.length
    return when {
        place < start -> place
        place >= end -> place + inserted.length - removed.length
        else -> null
    }
}

/** The character at [place] on its line: nothing where it is a line's end, or outside the text. */
internal fun CodeDocument.characterAt(place: Int): Char? {
    if (place < 0 || place >= length) return null
    val line = lineOf(place)
    return line(line).getOrNull(place - lineStart(line))
}

/** What may follow the caret, besides a space and a closing bracket, for a bracket typed there to be closed. */
private const val CLOSE_BEFORE = ",;:"
