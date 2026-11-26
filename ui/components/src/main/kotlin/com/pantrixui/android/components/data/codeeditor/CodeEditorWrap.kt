package com.pantrixui.android.components.data.codeeditor

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.TextLayoutResult
import kotlin.math.roundToInt

/*
 * An editor whose long lines wrap: a line is as many rows tall as its words are laid out in, every row as tall as
 * one another. The window's lines are placed by the field's own layout where it is the window's text laid out, and
 * the rest, which are not built yet, by the rows a line is measured to take ([LineRows]): what the list is scrolled
 * by, and what keeps the caret's row on the screen.
 */

/** The field's layout, where it is the window's text laid out, and not the text of a window before it. */
internal fun CodeEditorEngine.freshLayout(): TextLayoutResult? = windowLaid?.layout?.takeIf { window.laysOut(it) }

/**
 * How tall the line at [line] is drawn, in pixels: a row for each row its words are laid out in where lines wrap,
 * read from [layout], the window's laid out, where the window holds the line.
 */
internal fun CodeEditorEngine.heightOf(
    line: Int,
    layout: TextLayoutResult? = freshLayout()
): Int {
    val rows = lineRows ?: return rowPx
    val window = window
    return if (layout != null && window.holds(line)) {
        val start = window.fieldStartOf(line)
        val top = layout.getLineTop(layout.getLineForOffset(start))
        val bottom = layout.getLineBottom(layout.getLineForOffset(start + window.shownOf(line)))
        (bottom - top).roundToInt()
    } else {
        rows.rowsOf(state.line(line)) * rowPx
    }
}

/** How far down the window's item the line at [line], one the window holds, starts, in pixels. */
internal fun CodeEditorEngine.windowTopOf(line: Int): Int {
    val window = window
    val layout = if (lineRows == null) null else freshLayout()
    return when {
        lineRows == null -> (line - window.first) * rowPx
        layout != null -> layout.getLineTop(layout.getLineForOffset(window.fieldStartOf(line))).roundToInt()
        else -> (window.first until line).sumOf { heightOf(it, layout = null) }
    }
}

/** The window's line [offset] pixels down the window's item, and how far into the line that is. */
internal fun CodeEditorEngine.windowLineAt(offset: Int): Pair<Int, Int> {
    val window = window
    if (lineRows == null) return window.first + offset / rowPx to offset % rowPx
    val layout = freshLayout()
    var line = window.first
    var top = 0
    while (line < window.last - 1) {
        val height = heightOf(line, layout)
        if (offset < top + height) break
        top += height
        line++
    }
    return line to offset - top
}

/**
 * Where Up or Down, [up] or not, takes the caret from the line at [line], the window's first or last, to the line
 * before or after it, where lines wrap: the place on the next line's row nearest the caret's column on the screen.
 * [WITHIN] where the caret is not on the line's first row, going up, or its last, going down, and the field moves
 * it itself; nothing where lines do not wrap.
 */
internal fun CodeEditorEngine.wrappedStep(
    line: Int,
    up: Boolean
): Int? {
    val rows = lineRows
    val layout = if (rows == null) null else freshLayout()
    if (rows == null || layout == null) return null
    val window = window
    val start = window.fieldStartOf(line)
    val caret = start + (state.selection.end - state.lineStart(line)).coerceIn(0, window.shownOf(line))
    val edge = layout.getLineForOffset(if (up) start else start + window.shownOf(line))
    val to = if (up) line - 1 else line + 1
    val text = state.line(to)
    val target = if (up) rows.rowsOf(text) - 1 else 0
    val x = layout.getHorizontalPosition(caret, true)
    val onTheEdge = layout.getLineForOffset(caret) == edge
    return if (onTheEdge) state.lineStart(to) + rows.offsetAt(text, target, x).coerceAtMost(text.length) else WITHIN
}

/**
 * The place in the text nearest to [position] in the lines' own room, for a pointer that drags a selection over lines
 * that wrap: on the row it is over, as far along it as the pointer is, or the row's end past it. Nothing over the room
 * over or under the lines.
 *
 * @param codeStart how far from the lines' left side the code starts, in pixels.
 */
internal fun CodeEditorEngine.placeNear(
    position: Offset,
    codeStart: Float
): Int? {
    val info = list.layoutInfo
    val y = position.y.roundToInt() + info.viewportStartOffset
    val item = info.visibleItemsInfo.firstOrNull { y >= it.offset && y < it.offset + it.size } ?: return null
    val at = Offset((position.x - codeStart).coerceAtLeast(0f), (y - item.offset).toFloat())
    val window = window
    val line = if (item.index < window.first) item.index else window.last + item.index - window.first - 1
    return if (item.key == WINDOW_ITEM) {
        freshLayout()?.let { layout -> window.toDocument(layout.getOffsetForPosition(at)) }
    } else {
        rows[line]?.layout?.let { layout ->
            state.lineStart(line) + layout.getOffsetForPosition(at).coerceAtMost(LONG_LINE)
        }
    }
}

/**
 * The place in the text a pointer that drags from the drawn line at [line] is nearest to, at [position] in the
 * line's own room, where lines wrap: [placeNear], from where the line stands in the list.
 *
 * @param codeStart how far from the lines' left side the code starts, in pixels.
 */
internal fun CodeEditorEngine.dragPlace(
    line: Int,
    position: Offset,
    codeStart: Float
): Int? {
    val info = list.layoutInfo
    val window = window
    val index = if (line < window.first) line else window.first + 1 + line - window.last
    val item = info.visibleItemsInfo.firstOrNull { it.index == index } ?: return null
    val inList = Offset(position.x, (item.offset - info.viewportStartOffset).toFloat() + position.y)
    return placeNear(inList, codeStart)
}

/** What [wrappedStep] says where the caret moves within its line, which the field does itself. */
internal const val WITHIN = -1
