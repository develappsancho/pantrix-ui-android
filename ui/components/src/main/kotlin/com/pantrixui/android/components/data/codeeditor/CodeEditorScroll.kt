package com.pantrixui.android.components.data.codeeditor

import com.pantrixui.android.components.elements.scrollbar.ScrollSpan
import kotlin.math.roundToInt

/**
 * How far the editor's lines are along all of them, as a scroll bar draws it, or nothing while they all fit. Where
 * lines wrap, the lines not on the screen are counted as tall as the ones on it are on the whole.
 */
internal fun CodeEditorEngine.span(): ScrollSpan? {
    val info = list.layoutInfo
    val viewport = (info.viewportEndOffset - info.viewportStartOffset).toFloat()
    val line = if (lineRows == null) rowPx.toFloat() else averageLine()
    val total = state.lineCount * line + info.beforeContentPadding + info.afterContentPadding
    if (rowPx <= 0 || total <= viewport) return null
    val window = window
    val index = list.firstVisibleItemIndex
    val lines = when {
        index <= window.first -> index
        else -> window.last + index - window.first - 1
    }
    val top = lines * line + list.firstVisibleItemScrollOffset
    val before = (top / (total - viewport)).coerceIn(0f, 1f)
    return ScrollSpan(shown = viewport / total, before = before, hidden = total - viewport)
}

/**
 * Puts the lines straight at the place [before] of the way along those off the screen, as [span] counts it: what a
 * far drag of the thumb asks for. Scrolled by pixels the list would build every line it passed.
 */
internal fun CodeEditorEngine.jumpTo(before: Float) {
    val info = list.layoutInfo
    val viewport = (info.viewportEndOffset - info.viewportStartOffset).toFloat()
    val line = if (lineRows == null) rowPx.toFloat() else averageLine()
    val total = state.lineCount * line + info.beforeContentPadding + info.afterContentPadding
    if (rowPx <= 0 || line <= 0f || total <= viewport) return
    val top = before.coerceIn(0f, 1f) * (total - viewport)
    val at = (top / line).toInt().coerceIn(0, state.lineCount - 1)
    scrollToPoint(at, (top - at * line).roundToInt())
}

/** How tall the lines on the screen are on the whole, in pixels, where lines wrap: a row where none is built. */
private fun CodeEditorEngine.averageLine(): Float {
    val items = list.layoutInfo.visibleItemsInfo
    val lines = items.sumOf { if (it.key == WINDOW_ITEM) window.lineCount else 1 }
    return if (lines == 0) rowPx.toFloat() else items.sumOf { it.size }.toFloat() / lines
}

/** How tall the room the lines are scrolled in is, under the room over the first line, in pixels. */
private fun CodeEditorEngine.screenRoom(): Int {
    val info = list.layoutInfo
    return (info.viewportSize.height - info.beforeContentPadding).coerceAtLeast(rowPx)
}

/**
 * How far down the screen, whose top is [fromOffset] pixels into the line at [fromLine], the place [toOffset] pixels
 * into the line at [toLine] stands, in pixels: less than nought where it is above, and counted no further than past
 * [limit].
 */
private fun CodeEditorEngine.distance(
    fromLine: Int,
    fromOffset: Int,
    toLine: Int,
    toOffset: Int,
    limit: Int
): Int {
    if (toLine <= fromLine) return if (toLine < fromLine) -1 else toOffset - fromOffset
    val layout = freshLayout()
    var down = heightOf(fromLine, layout) - fromOffset
    var line = fromLine + 1
    while (line < toLine && down <= limit) {
        down += heightOf(line, layout)
        line++
    }
    return down + toOffset
}

/**
 * Scrolls the list so that the screen's top is [offset] pixels into the line at [line]: an offset less than nought
 * is as far into the lines before it, and one past the line's foot as far into the lines after it.
 */
private fun CodeEditorEngine.scrollToPoint(
    line: Int,
    offset: Int
) {
    val layout = freshLayout()
    val last = state.lineCount - 1
    var at = line.coerceIn(0, last)
    var down = offset
    while (down < 0 && at > 0) {
        at--
        down += heightOf(at, layout)
    }
    down = down.coerceAtLeast(0)
    while (at < last && down >= heightOf(at, layout)) {
        down -= heightOf(at, layout)
        at++
    }
    scrollTo(at, down)
}

/** How far down the line at [line] the row the caret is on starts, in pixels: nought on a line that does not wrap. */
private fun CodeEditorEngine.caretRowTop(line: Int): Int {
    val column = state.selection.end - state.lineStart(line)
    val window = window
    val layout = freshLayout()
    if (layout != null && window.holds(line)) {
        val start = window.fieldStartOf(line)
        val caret = start + column.coerceIn(0, window.shownOf(line))
        return (layout.getLineTop(layout.getLineForOffset(caret)) - layout.getLineTop(layout.getLineForOffset(start)))
            .roundToInt()
    }
    return lineRows?.rowTopOf(state.line(line), column) ?: 0
}

/**
 * Scrolls the list so that the caret's row is on the screen, as little as that takes, where lines wrap and it is
 * not; and back to [top], the line that was at the top and how far into it, where the window [moved].
 */
internal fun CodeEditorEngine.keepRowOnScreen(
    top: Pair<Int, Int>,
    caretLine: Int,
    moved: Boolean
) {
    val (line, offset) = top
    val room = screenRoom()
    val row = caretRowTop(caretLine)
    val down = distance(line, offset, caretLine, row, limit = room)
    when {
        down < 0 -> scrollToPoint(caretLine, row)
        down + rowPx > room -> scrollToPoint(caretLine, row + rowPx - room)
        moved -> scrollTo(line, offset)
    }
}

/**
 * Scrolls the list so that the lines from [first] to [end] are on the screen, as little as that takes, and the first
 * of them at the top where they are taller than it, where lines wrap; the screen's top is [offset] pixels into the
 * line at [line].
 */
internal fun CodeEditorEngine.revealRows(
    first: Int,
    end: Int,
    line: Int,
    offset: Int
) {
    val room = screenRoom()
    val foot = heightOf(end)
    when {
        first < line || (first == line && offset > 0) -> scrollTo(first, 0)
        distance(line, offset, end, foot, limit = room) <= room -> Unit
        distance(first, 0, end, foot, limit = room) > room -> scrollTo(first, 0)
        else -> scrollToPoint(end, foot - room)
    }
}
