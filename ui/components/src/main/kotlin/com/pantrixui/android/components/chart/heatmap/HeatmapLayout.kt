package com.pantrixui.android.components.chart.heatmap

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.PlacedWords
import com.pantrixui.android.components.chart.tile.Tile
import com.pantrixui.android.components.chart.tile.TileGeometry
import com.pantrixui.android.components.chart.tile.TileRoom
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Lays a heatmap's cells out in a box of [size]: the rows' names where lines start, as wide as the widest of them,
 * the columns' names under the cells, and the cells in what is left, every column as wide as the next and every
 * row as tall, a gap apart, on whole pixels. A name that has no room is left out by a rule, every second, every
 * third, and a value is written in its cell where the cell has room for it. A box that leaves the cells no room
 * has nothing in it.
 */
internal fun HeatmapParts.layCells(
    size: IntSize,
    room: TileRoom
): TileGeometry {
    val rows = model.rows.indices.map { words.row(model, it) }.takeIf { words.yAxis?.labels == true }.orEmpty()
    val columns = model.columns.indices.map { words.column(model, it) }.takeIf { words.xAxis?.labels == true }.orEmpty()
    val cells = cellsIn(size, rows, columns.isNotEmpty(), room)
    if (cells.width <= 0f || cells.height <= 0f) return TileGeometry(emptyList())
    val across = bands(cells.left, cells.width, model.columns.size, room.gap, room.rtl)
    val down = bands(cells.top, cells.height, model.rows.size, room.gap, reversed = false)
    val tiles = ArrayList<Tile>(model.filled.size)
    val blanks = ArrayList<Rect>()
    down.forEachIndexed { row, (top, bottom) ->
        across.forEachIndexed { column, (left, right) ->
            val rect = Rect(left, top, right, bottom)
            val index = model.owner(column, row)
            if (index >= 0) tiles += tileOf(index, rect, room) else blanks += rect
        }
    }
    return TileGeometry(tiles, blanks, namesUnder(columns, across, cells, room) + namesBeside(rows, down, cells, room))
}

/**
 * The box the cells have in a box of [size]: what the [rows]' names leave of its width, on the side lines start
 * at, each as wide as the widest of them and a gap; and what a line of names under the cells and a gap leave of
 * its height, where the columns are [named].
 */
internal fun cellsIn(
    size: IntSize,
    rows: List<String>,
    named: Boolean,
    room: TileRoom
): Rect {
    val aside = if (rows.isEmpty()) 0f else rows.maxOf(room::wide) + room.labelGap
    val under = if (named) room.line + room.labelGap else 0f
    return Rect(if (room.rtl) 0f else aside, 0f, size.width - if (room.rtl) aside else 0f, size.height - under)
}

/**
 * The cell of the datum [index] at [rect], in its shade or plain, with its value written in it where it has room.
 */
private fun HeatmapParts.tileOf(
    index: Int,
    rect: Rect,
    room: TileRoom
): Tile {
    val value = model.values[index]
    // A plain column's figure is written whether the cells write their values or not: it has no shade to say it.
    val text = words.label(value) ?: words.strings.compact(value).takeIf { isPlain(index) }
    val written = text?.takeIf { room.wide(it) + room.gap * 2f <= rect.width && room.line <= rect.height }
    return Tile(index, rect, colorOf(index), listOfNotNull(written))
}

/**
 * The columns' [names], each with its middle under its column, a gap under the [cells]. Where the widest of them
 * and a gap have no room under one column, every second is written, or every third, counted from the first.
 */
internal fun namesUnder(
    names: List<String>,
    across: List<Pair<Float, Float>>,
    cells: Rect,
    room: TileRoom
): List<PlacedWords> {
    if (names.isEmpty()) return emptyList()
    val every = ceil((names.maxOf(room::wide) + room.labelGap) / (cells.width / names.size)).toInt().coerceAtLeast(1)
    return names.mapIndexedNotNull { index, name ->
        val (left, right) = across[index]
        val x = (left + right - room.wide(name)) / 2f
        PlacedWords(name, x, cells.bottom + room.labelGap).takeIf { index % every == 0 }
    }
}

/**
 * The rows' [names], each at its row's height, a gap from the [cells] on the side lines start at and ending
 * there. Where the rows are lower than a line of writing, every second is written, or every third.
 */
internal fun namesBeside(
    names: List<String>,
    down: List<Pair<Float, Float>>,
    cells: Rect,
    room: TileRoom
): List<PlacedWords> {
    if (names.isEmpty()) return emptyList()
    val every = ceil(room.line / (cells.height / names.size)).toInt().coerceAtLeast(1)
    return names.mapIndexedNotNull { index, name ->
        val (top, bottom) = down[index]
        val x = if (room.rtl) cells.right + room.labelGap else cells.left - room.labelGap - room.wide(name)
        PlacedWords(name, x, (top + bottom - room.line) / 2f).takeIf { index % every == 0 }
    }
}

/**
 * Where [count] bands stand in a stretch [length] long that begins at [start]: each as long as the next, [gap]
 * apart, on whole pixels, each band's two ends. The gap is no more than a quarter of a band's share of the
 * stretch, so that very many bands keep most of each. With [reversed] the first band is the last along the stretch.
 */
internal fun bands(
    start: Float,
    length: Float,
    count: Int,
    gap: Float,
    reversed: Boolean
): List<Pair<Float, Float>> {
    val between = minOf(gap, length / count / WIDEST_GAP)
    val band = (length - between * (count - 1)) / count
    return List(count) { index ->
        val place = if (reversed) count - 1 - index else index
        val from = start + place * (band + between)
        from.roundToInt().toFloat() to (from + band).roundToInt().toFloat()
    }
}

/** The gap between two bands is no more than their share of the stretch over this. */
private const val WIDEST_GAP = 4f
