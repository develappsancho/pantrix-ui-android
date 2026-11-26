package com.pantrixui.android.components.data.codeeditor

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp

/** A bracket in the text: the line it is on, and its column there. */
@Immutable
internal data class Bracket(
    val line: Int,
    val column: Int
)

/** The bracket by the caret, [near], and the one it pairs with, [far]. */
@Immutable
internal data class BracketMatch(
    val near: Bracket,
    val far: Bracket
)

/**
 * The bracket by a caret at [caret] and the one it pairs with: the bracket before the caret, else the one after it.
 * Nothing where neither is a bracket of the language, where it is in a string or a comment, or where the one it pairs
 * with is not within a few thousand lines of it.
 */
internal fun CodeAids.matchAt(
    document: CodeDocument,
    caret: Int
): BracketMatch? {
    val line = document.lineOf(caret)
    val column = caret - document.lineStart(line)
    return if (syntax.brackets.isEmpty()) {
        null
    } else {
        listOf(column - 1, column).firstNotNullOfOrNull { place -> matchOf(document, Bracket(line, place)) }
    }
}

/** The bracket at [near] and the one it pairs with, or nothing where it is no bracket or pairs with none. */
private fun CodeAids.matchOf(
    document: CodeDocument,
    near: Bracket
): BracketMatch? {
    val bracket = document.line(near.line).getOrNull(near.column)?.takeIf { near.column < LONG_LINE }
    val closer = bracket?.let(syntax::closerOf)
    val opener = bracket?.let(syntax::openerOf)
    val far = when {
        bracket == null || (closer == null && opener == null) -> null
        quiet.at(document, document.lineStart(near.line) + near.column) -> null
        closer != null -> pairOf(document, near, BracketCount(bracket, closer, forward = true))
        opener != null -> pairOf(document, near, BracketCount(opener, bracket, forward = false))
        else -> null
    }
    return far?.let { BracketMatch(near, it) }
}

/**
 * The bracket that pairs with the one at [from], as [count] counts them: going on, the first closing one that no
 * opening one between them takes, or going back, the first opening one. Brackets in strings and comments are passed
 * over.
 */
private fun CodeAids.pairOf(
    document: CodeDocument,
    from: Bracket,
    count: BracketCount
): Bracket? {
    var budget = MATCH_CHARACTERS
    val lines = if (count.forward) {
        from.line until minOf(document.lineCount, from.line + MATCH_LINES)
    } else {
        from.line downTo maxOf(0, from.line - MATCH_LINES)
    }
    for (index in lines) {
        val text = document.line(index).take(LONG_LINE)
        budget -= text.length
        val column = if (budget >= 0 && count.mayBeIn(text)) {
            count.find(text, columnsOf(from, index, text.length, count.forward), quiet.runsOn(index, text))
        } else {
            null
        }
        if (column != null || budget < 0) return column?.let { Bracket(index, it) }
    }
    return null
}

/** The columns of the line at [index], of [length] characters, that the brackets are counted in, in their order. */
private fun columnsOf(
    from: Bracket,
    index: Int,
    length: Int,
    forward: Boolean
): IntProgression = when {
    index == from.line && forward -> from.column + 1 until length
    index == from.line -> from.column - 1 downTo 0
    forward -> 0 until length
    else -> length - 1 downTo 0
}

/**
 * The brackets of one kind, [open] and [close], counted from one of them on, or back: how many more of them have
 * been opened than closed since.
 *
 * @property forward Whether the count goes on through the text, from an opening bracket, or back from a closing one.
 */
private class BracketCount(
    private val open: Char,
    private val close: Char,
    val forward: Boolean
) {
    private var depth = 0

    /** Whether [text] has a bracket of this kind at all. */
    fun mayBeIn(text: String): Boolean = open in text || close in text

    /** The column, among [columns], of the bracket that pairs with the first, or nothing where it is not there. */
    fun find(
        text: String,
        columns: IntProgression,
        quiet: List<IntRange>
    ): Int? = columns.firstOrNull { column ->
        val character = text[column]
        val counted = (character == open || character == close) && quiet.none { column in it }
        counted && pairs(character)
    }

    /**
     * Counts [character], a bracket of this kind, and says whether it is the one that pairs: going on, an opening
     * bracket is one more to close; going back, a closing one is one more to open.
     */
    private fun pairs(character: Char): Boolean = when {
        (character == open) == forward -> {
            depth++
            false
        }

        depth == 0 -> {
            true
        }

        else -> {
            depth--
            false
        }
    }
}

/**
 * Puts the caret by the bracket that pairs with the one by it: after it where it closes, before it where it opens,
 * so that the key goes back again.
 */
internal fun CodeEditorEngine.goToBracket() {
    val match = aids.matchAt(state.document, state.selection.end) ?: return
    val far = match.far
    val at = state.lineStart(far.line) + far.column
    val closes = aids.syntax.openerOf(state.line(far.line)[far.column]) != null
    state.selection = TextRange(if (closes) at + 1 else at)
}

/**
 * Draws an edge round each bracket of [match] on the line [row] holds, laid out in [layout]: the line's own text or
 * the field's.
 */
internal fun DrawScope.drawMatch(
    match: BracketMatch?,
    row: MarkedRow,
    layout: TextLayoutResult?,
    look: EditorLook,
    scroll: Float
) {
    if (match == null || layout == null) return
    val shown = layout.layoutInput.text.length
    val stroke = MATCH_EDGE.toPx()
    val codeStart = look.codeStart.toPx()
    // Where the line wraps, a bracket's row is as far down the line as it stands below the line's first.
    val lineTop = layout.getLineTop(layout.getLineForOffset(row.fieldStart.coerceIn(0, shown)))
    for (bracket in listOf(match.near, match.far)) {
        val at = row.fieldStart + bracket.column
        val box = if (bracket.line == row.line && at < shown) layout.getBoundingBox(at) else null
        val left = codeStart - scroll + (box?.left ?: 0f)
        // A bracket under the line numbers is not drawn round.
        if (box == null || left < codeStart) continue
        val top = row.top + layout.getLineTop(layout.getLineForOffset(at)) - lineTop
        drawRect(
            look.paint.matchingBracket,
            topLeft = Offset(left + stroke / 2, top + stroke / 2),
            size = Size(box.width - stroke, look.rowPx - stroke),
            style = Stroke(stroke)
        )
    }
}

/** How many lines either way the bracket that pairs with the caret's is looked for in. */
private const val MATCH_LINES = 5_000

/** How many characters it is looked for in at most, for the lines of a long text that are long themselves. */
private const val MATCH_CHARACTERS = 500_000

/** How wide the edge round a bracket and the one it pairs with is. */
private val MATCH_EDGE = 1.dp
