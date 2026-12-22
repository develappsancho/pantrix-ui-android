package com.pantrixui.android.components.data.datatable

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Constraints

/**
 * What the table needs to know of a column to give it a width, in pixels.
 *
 * @property fixed The width of a column that has one, or null for a column that shares what is left.
 * @property min The least width of a column that shares.
 * @property weight Its share of what is left.
 */
@Immutable
internal data class ColumnAsk(
    val key: String,
    val fixed: Int?,
    val min: Int,
    val weight: Float,
    val pin: DataTablePin
)

/** Which part of a row a column is in. */
internal enum class Zone {
    /** At the row's start, where it stays: the boxes that choose and open a row, and the columns pinned there. */
    Start,

    /** Between the two edges, where the columns scroll sideways under them. */
    Middle,

    /** At the row's end, where it stays. */
    End
}

/**
 * A column where the table lays it out.
 *
 * @property x Where the column starts in its [zone], from the zone's start, in pixels.
 * @property width How wide it is, in pixels.
 */
@Immutable
internal data class PlacedColumn(
    val key: String,
    val zone: Zone,
    val x: Int,
    val width: Int
)

/**
 * Where every column of a table is, in pixels, for one width of the table.
 *
 * A row has three parts side by side: what stays at its start ([startWidth] wide, the room at the table's side and
 * the boxes that stand before the first column first), the columns that scroll ([middleWidth] of them, shown in a
 * window [middleViewport] wide) and what stays at its end ([endWidth], the box that stands after the last column and
 * the room at the table's other side last).
 *
 * @property columns Every column in the order it is drawn: the ones at the start, the ones that scroll, the ones at
 *   the end.
 * @property controls The width of the boxes before the first column: the one that chooses a row, and the one that
 *   opens it where that stands at the start.
 * @property endControls The width of the box after the last column: the one that opens a row, where it stands at
 *   the end.
 * @property viewport The table's own width.
 * @property edge The room at each of the table's sides, before the boxes at its start and after the box at its end.
 */
@Immutable
internal data class TableGeometry(
    val columns: List<PlacedColumn>,
    val controls: Int,
    val endControls: Int,
    val startWidth: Int,
    val middleWidth: Int,
    val endWidth: Int,
    val viewport: Int,
    val edge: Int = 0
) {
    /** How much of the columns that scroll is in view at a time. */
    val middleViewport: Int get() = (viewport - startWidth - endWidth).coerceAtLeast(0)

    /** How far the columns scroll sideways: nothing where they fit. */
    val scrollRange: Int get() = (middleWidth - middleViewport).coerceAtLeast(0)

    /** The columns of [zone], in the order they are drawn. */
    fun of(zone: Zone): List<PlacedColumn> = columns.filter { it.zone == zone }

    /**
     * Where the lines down a row stand outside the columns that scroll, in pixels from the row's start, when the
     * columns are [gone] pixels along. A [grid] has a line after the boxes at the start, between every two columns
     * that stay, and before the box at the end. A table without one has a line at the edge of what stays in place,
     * and only while something has passed under that edge: it tells that there is more to that side.
     */
    fun linesDown(
        grid: Boolean,
        gone: Float
    ): List<Int> = if (grid) {
        val before = listOf(edge + controls) + of(Zone.Start).map { it.x + it.width }
        val after = of(Zone.End).map { viewport - endWidth + it.x } + (viewport - endControls - edge)
        (before + after).distinct().filter { it in 1 until viewport }
    } else {
        listOfNotNull(
            startWidth.takeIf { it > 0 && gone > 0f },
            (viewport - endWidth).takeIf { endWidth > 0 && gone < scrollRange }
        )
    }
}

/**
 * Gives every column its width and its place in a table [viewport] pixels wide, of which [controls] are taken by the
 * boxes before the first column, [endControls] by the box after the last, and [edge] at each of its sides.
 *
 * A column with a width has it. The others share what is left by their weights, and none is narrower than its least
 * width: one whose share would be less takes its least, and the rest share what that leaves. Where even the least
 * widths do not fit, every column has its least and the table scrolls sideways.
 *
 * The pinned columns are drawn first and last, whatever their place among the others, and stay at the two edges
 * while the rest scroll. A table that scrolls and would keep more than [PINNED_SHARE] of itself in place lets its
 * pinned columns scroll with the others, and keeps only the boxes: a window too narrow to scroll anything in is no
 * table to read.
 *
 * A table told no width, whose [viewport] is `Constraints.Infinity`, is as wide as its columns at their least.
 */
internal fun tableGeometry(
    asks: List<ColumnAsk>,
    viewport: Int,
    controls: Int,
    endControls: Int = 0,
    edge: Int = 0
): TableGeometry {
    val boxes = controls + endControls + edge * 2
    val least = asks.sumOf { it.fixed ?: it.min }
    val unbounded = viewport == Constraints.Infinity
    val room = if (unbounded) least else (viewport - boxes).coerceAtLeast(0)
    val fits = least <= room
    val widths = if (fits) shared(asks, room) else asks.map { it.fixed ?: it.min }
    val width = if (unbounded) boxes + least else viewport

    val pinned = asks.indices.filter { asks[it].pin != DataTablePin.None }.sumOf { widths[it] }
    val keepsPins = fits || (boxes + pinned) <= width * PINNED_SHARE
    // How far each part of the row is filled: the one at the start begins after the boxes.
    val filled = mutableMapOf(Zone.Start to edge + controls, Zone.Middle to 0, Zone.End to 0)
    val placed = asks.indices.sortedBy { asks[it].pin.order }.map { index ->
        val zone = asks[index].zone(keepsPins)
        val x = filled.getValue(zone)
        filled[zone] = x + widths[index]
        PlacedColumn(key = asks[index].key, zone = zone, x = x, width = widths[index])
    }
    return TableGeometry(
        columns = placed,
        controls = controls,
        endControls = endControls,
        startWidth = filled.getValue(Zone.Start),
        middleWidth = filled.getValue(Zone.Middle),
        endWidth = filled.getValue(Zone.End) + endControls + edge,
        viewport = width,
        edge = edge
    )
}

/** Which part of the row this column is in: its pin's, or among the columns that scroll where the pins are let go. */
private fun ColumnAsk.zone(keepsPins: Boolean): Zone = when {
    !keepsPins || pin == DataTablePin.None -> Zone.Middle
    pin == DataTablePin.Start -> Zone.Start
    else -> Zone.End
}

/**
 * The widths of columns that fit [room]: a fixed one its own, and the others their shares of the rest, none under its
 * least. A column whose share by weight would be under its least takes the least, and the others share again what
 * is left; the pixels a division leaves over go to the first columns, one each.
 */
private fun shared(
    asks: List<ColumnAsk>,
    room: Int
): List<Int> {
    val widths = IntArray(asks.size) { index -> asks[index].fixed ?: UNSET }
    var left = room - asks.sumOf { it.fixed ?: 0 }
    var open = asks.indices.filter { asks[it].fixed == null }
    var settling = true
    while (settling) {
        val weight = open.sumOf { asks[it].weight.toDouble() }
        val short = open.filter { index -> left * asks[index].weight / weight < asks[index].min }
        short.forEach { index ->
            widths[index] = asks[index].min
            left -= asks[index].min
        }
        open = open - short.toSet()
        settling = short.isNotEmpty() && open.isNotEmpty()
    }
    val weight = open.sumOf { asks[it].weight.toDouble() }
    val shares = open.map { index -> (left * asks[index].weight / weight).toInt() }
    val over = left - shares.sum()
    open.forEachIndexed { position, index -> widths[index] = shares[position] + if (position < over) 1 else 0 }
    return widths.toList()
}

/** Where a pinned column is drawn among the others: the ones at the start first, the ones at the end last. */
private val DataTablePin.order: Int
    get() = when (this) {
        DataTablePin.Start -> 0
        DataTablePin.None -> 1
        DataTablePin.End -> 2
    }

/** How much of a table that scrolls sideways may stay in place: more, and the pinned columns scroll too. */
internal const val PINNED_SHARE = 0.6f

/** A column whose width has not been worked out yet. */
private const val UNSET = -1
