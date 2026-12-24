package com.pantrixui.android.components.data.codeeditor

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import com.pantrixui.android.components.data.common.withTabs

/**
 * Where a line's marks, matches and selection are drawn: the line at [line], which starts at [lineStart] in the text
 * and at [fieldStart] in the text it is laid out in, the field's or its own, and ends at [fieldEnd] there, in a row
 * that starts at [top]. Where long lines wrap, the line is [height] tall, a row for each row its words are laid out
 * in; else it is one row.
 */
internal class MarkedRow(
    val line: Int,
    val lineStart: Int,
    val fieldStart: Int,
    val fieldEnd: Int,
    val top: Float,
    val height: Float
)

/**
 * Calls [each] for every row of this layout that the run from [from] up to [to] lies on, places in the layout's text
 * cut to [row]'s line: with where the run starts and ends along the row, from the layout's left, and where the row's
 * top is drawn. A line that does not wrap is one row; a run of nothing lies on the row it stands at.
 */
internal inline fun TextLayoutResult.forEachRowOf(
    row: MarkedRow,
    from: Int,
    to: Int,
    each: (left: Float, right: Float, top: Float) -> Unit
) {
    val shown = layoutInput.text.length
    val start = from.coerceIn(0, shown)
    val end = to.coerceIn(start, maxOf(start, minOf(shown, row.fieldEnd)))
    val lineRow = getLineForOffset(row.fieldStart.coerceIn(0, shown))
    val first = getLineForOffset(start)
    val last = if (end > start) getLineForOffset(end - 1) else first
    val endRow = getLineForOffset(end)
    for (at in first..last) {
        val left = if (at == first) getHorizontalPosition(start, true) else getLineLeft(at)
        // A run that ends where a row wraps ends at that row's right, and not at the next row's start.
        val right = if (at < endRow) getLineRight(at) else getHorizontalPosition(end, true)
        each(left, right, row.top + getLineTop(at) - getLineTop(lineRow))
    }
}

/** Where a line of the window stands in it: its first row's top and how tall it is, in pixels. */
internal class LinePlace(
    val top: Float,
    val height: Float
)

/**
 * Where the line at [line], one this window holds, stands in the field laid out in [layout]: as many rows as its
 * words are laid out in where the [look]'s lines wrap, and one row a line where they do not, or where there is no
 * layout of this window's text ([laysOut]).
 */
internal fun CodeWindow.placeOf(
    line: Int,
    look: EditorLook,
    layout: TextLayoutResult?
): LinePlace {
    val row = look.rowPx.toFloat()
    if (!look.softWrap || layout == null) return LinePlace((line - first) * row, row)
    val start = fieldStartOf(line)
    val top = layout.getLineTop(layout.getLineForOffset(start))
    val bottom = layout.getLineBottom(layout.getLineForOffset(start + shownOf(line)))
    return LinePlace(top, bottom - top)
}

/** Whether [layout] is this window's text laid out, and not the text of a window before it. */
internal fun CodeWindow.laysOut(layout: TextLayoutResult): Boolean = layout.layoutInput.text.text == text

/**
 * How many rows each line of an editor whose long lines wrap is laid out in, [room] pixels wide in the [look]'s
 * type, measured by [measurer]: what the editor scrolls by where the lines are not built yet. A line is measured as a
 * drawn line lays it out, and kept for the next time it is asked for while the room and the type stay the same.
 */
internal class LineRows(
    private val measurer: TextMeasurer,
    private val look: EditorLook,
    val room: Int
) {
    private val counted = HashMap<String, Int>()

    /** How many rows [text], a line without its line feed, is laid out in: one at least. */
    fun rowsOf(text: String): Int {
        if (room <= 0 || text.isEmpty()) return 1
        if (counted.size > KEPT_LINES) counted.clear()
        return counted.getOrPut(text) { layoutOf(text).lineCount.coerceAtLeast(1) }
    }

    /** How far down the line [text] the row that [column] stands on starts, in pixels. */
    fun rowTopOf(
        text: String,
        column: Int
    ): Int {
        if (room <= 0 || text.isEmpty()) return 0
        val layout = layoutOf(text)
        return layout.getLineTop(layout.getLineForOffset(column.coerceIn(0, layout.layoutInput.text.length))).toInt()
    }

    /** The place in [text] a pointer [x] pixels along the row at [row], counted from nought, is over. */
    fun offsetAt(
        text: String,
        row: Int,
        x: Float
    ): Int {
        if (text.isEmpty()) return 0
        val layout = layoutOf(text)
        val y = (row.coerceIn(0, layout.lineCount - 1) + HALF) * look.rowPx
        return layout.getOffsetForPosition(Offset(x, y))
    }

    private fun layoutOf(text: String): TextLayoutResult = measurer.measure(
        AnnotatedString(text.take(LONG_LINE)).withTabs(look.tabs),
        look.type,
        constraints = Constraints(maxWidth = room)
    )
}

/**
 * How wide the words of a line wrap in, in pixels, where the [look]'s lines wrap: the room after the line numbers,
 * [window] pixels wide, less the side's room at its end.
 */
internal fun Density.wrapRoomOf(
    window: Int,
    look: EditorLook
): Int = (window - look.style.horizontalPadding.roundToPx()).coerceAtLeast(1)

/** How many lines' rows are kept at most before they are counted again. */
private const val KEPT_LINES = 4_096

/** The middle of a row, as a share of its height. */
private const val HALF = 0.5f
