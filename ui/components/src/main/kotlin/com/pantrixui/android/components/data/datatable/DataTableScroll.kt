package com.pantrixui.android.components.data.datatable

import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.requireLayoutCoordinates
import androidx.compose.ui.node.requireLayoutDirection
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.relocation.BringIntoViewModifierNode
import androidx.compose.ui.relocation.bringIntoView
import androidx.compose.ui.semantics.scrollBy
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.components.data.common.SidewaysScroll
import com.pantrixui.android.components.elements.scrollbar.ScrollBar
import com.pantrixui.android.components.elements.scrollbar.scrollBar
import com.pantrixui.android.components.elements.scrollbar.span
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * Brings what takes the focus among the columns that scroll into their window: a cell that Tab comes to under a
 * pinned column, or past the window's end, is scrolled to. It stands on the window, between a cell and whatever
 * scrolls the table itself, which is asked for the cell where it will be.
 *
 * The columns are moved by the table's own number and through no chain of scrollers, so nothing is handed on to
 * what the table stands in when they are at an end.
 */
internal fun Modifier.sidewaysIntoView(scroll: SidewaysScroll): Modifier = this then SidewaysIntoViewElement(scroll)

private data class SidewaysIntoViewElement(val scroll: SidewaysScroll) : ModifierNodeElement<SidewaysIntoViewNode>() {
    override fun create(): SidewaysIntoViewNode = SidewaysIntoViewNode(scroll)

    override fun update(node: SidewaysIntoViewNode) {
        node.scroll = scroll
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "sidewaysIntoView"
    }
}

private class SidewaysIntoViewNode(var scroll: SidewaysScroll) :
    Modifier.Node(),
    BringIntoViewModifierNode {
    override suspend fun bringIntoView(
        childCoordinates: LayoutCoordinates,
        boundsProvider: () -> Rect?
    ) {
        coroutineScope {
            launch {
                val away = asked(childCoordinates, boundsProvider)?.let(::distance) ?: 0f
                // The number counts from the columns' start, which is at the right where a row is read from there.
                val leftToRight = requireLayoutDirection() == LayoutDirection.Ltr
                if (away != 0f) scroll.scrollable.animateScrollBy(if (leftToRight) away else -away)
            }
            // What stands around the window is asked for the cell where it is once the columns have moved.
            bringIntoView { asked(childCoordinates, boundsProvider)?.let { it.translate(-distance(it), 0f) } }
        }
    }

    /**
     * What [from] asked for, in the window's own coordinates, or null once it is gone: a cell that asked and was
     * taken out of the table before the answer came. While it is there the window is, which holds it.
     */
    private fun asked(
        from: LayoutCoordinates,
        bounds: () -> Rect?
    ): Rect? {
        val rect = if (from.isAttached) bounds() else null
        return rect?.let { theirs ->
            val own = requireLayoutCoordinates()
            theirs.translate(own.localBoundingBoxOf(from, clipBounds = false).topLeft)
        }
    }

    /** How far the columns have to move for [rect] to be in the window, which is as wide as this node. */
    private fun distance(rect: Rect): Float =
        awayFromTheWindow(rect.left, rect.right, requireLayoutCoordinates().size.width.toFloat())
}

/**
 * How far something that stands from [left] to [right] in a window [width] wide has to be moved for it to be in the
 * window: to the left by a positive distance, to the right by a negative one. Nothing where it is in the window
 * already, or wider than it and over both its edges; else the shorter way, to the edge it is past, and no further.
 */
internal fun awayFromTheWindow(
    left: Float,
    right: Float,
    width: Float
): Float = when {
    left >= 0f && right <= width -> 0f
    left < 0f && right > width -> 0f
    left < 0f -> left
    else -> right - width
}

/**
 * The scroll bar along a table's side, for the rows: of the list they scroll in, or one with nothing to scroll for
 * a table that is as tall as its rows, where [rows] is null.
 */
@Composable
internal fun rememberRowsScrollBar(rows: LazyListState?): ScrollBar = remember(rows) {
    if (rows == null) {
        ScrollBar(span = { null }, scrollBy = {}, moving = { false })
    } else {
        rows.scrollBar()
    }
}

/**
 * The table's two scroll bars: the one along its side for the rows, and one along its foot for the columns. Where
 * the rows are read from the right the columns start there, and so does their thumb.
 *
 * @param rows the list the rows scroll in, or null for a table that is as tall as its rows.
 */
@Composable
internal fun rememberSidewaysScrollBars(
    scroll: SidewaysScroll,
    rows: LazyListState?
): Pair<ScrollBar, ScrollBar> {
    val rightToLeft = LocalLayoutDirection.current == LayoutDirection.Rtl
    val across = remember(scroll, rightToLeft) {
        ScrollBar(
            span = { scroll.span(fromTheRight = rightToLeft) },
            scrollBy = { scroll.moveBy(if (rightToLeft) -it else it) },
            moving = { scroll.scrollable.isScrollInProgress }
        )
    }
    return rememberRowsScrollBar(rows) to across
}
