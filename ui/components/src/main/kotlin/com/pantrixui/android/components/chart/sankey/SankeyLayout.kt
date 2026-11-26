package com.pantrixui.android.components.chart.sankey

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.PlacedWords
import com.pantrixui.android.components.chart.tile.Ribbon
import com.pantrixui.android.components.chart.tile.Tile
import com.pantrixui.android.components.chart.tile.TileGeometry
import com.pantrixui.android.components.chart.tile.TileRoom
import kotlin.math.roundToInt

/**
 * Lays the nodes out in a box of [size]: the columns from where lines start to where they end, the first at the
 * box's one side and the last at its other; in each column its nodes one under another, the style's `nodeGap`
 * apart, and the column in the middle of the box's height. A node is as tall as it counts for, on the scale of the
 * column that has least room to spare, and as wide as the style's `nodeWidth`.
 *
 * Between the nodes lie the flows, each a band as wide as what flows: out of the side of its node that faces the
 * next columns, into the side of the other that faces the columns before. A node's bands leave it, and reach it,
 * in the order of the nodes at their other ends, so that they do not cross at the node.
 *
 * A node's name is written beside it, towards the middle of the chart: after the nodes of every column but the
 * last, and before those of the last. A name that has no room between two columns, or would stand on the name over
 * it, is left out.
 */
internal fun SankeyParts.layNodes(
    size: IntSize,
    room: TileRoom
): TileGeometry {
    val columns = model.columns
    if (columns.isEmpty() || size.width <= 0 || size.height <= 0) return TileGeometry(emptyList())
    val wide = nodes.width
    val between = nodes.gap
    val scale = columns.minOf { column ->
        (size.height - between * (column.size - 1)).coerceAtLeast(0f) / column.sumOf { model.totals[it] }.toFloat()
    }
    val stride = (size.width - wide) / (columns.size - 1).coerceAtLeast(1)
    val rects = HashMap<Int, Rect>()
    columns.forEachIndexed { place, column ->
        val along = place * stride
        val left = (if (room.rtl) size.width - wide - along else along).roundToInt().toFloat()
        val tall = column.sumOf { model.totals[it] }.toFloat() * scale + between * (column.size - 1)
        var top = (size.height - tall) / 2f
        column.forEach { node ->
            // A pixel at the least: a node that counts for next to nothing is still seen, and pointed at.
            val height = (model.totals[node].toFloat() * scale).coerceAtLeast(1f)
            val foot = (top + height).roundToInt().toFloat()
            rects[node] = Rect(left, top.roundToInt().toFloat(), left + wide.roundToInt(), foot)
            top += height + between
        }
    }
    val names = if (words.names) namesBeside(columns, rects, stride - wide, room) else emptyList()
    return TileGeometry(
        tiles = columns.flatten().map { node -> Tile(node, rects.getValue(node), colorOf(node)) },
        words = names,
        plated = true,
        ribbons = ribbonsBetween(rects, scale, room.rtl)
    )
}

/**
 * The bands of the flows between the nodes at [rects], on the [scale] the nodes are drawn by: each from the side
 * of its node that faces onwards to the side of the other that faces back, under the bands that leave or reach
 * the same node higher up. A band is in the colour of the node it leaves, and stands for its flow, which the chart
 * counts after its nodes.
 */
private fun SankeyParts.ribbonsBetween(
    rects: Map<Int, Rect>,
    scale: Float,
    rtl: Boolean
): List<Ribbon> {
    // A node's bands in the order of the nodes at their other ends, from the top down.
    val starts = downTheSide(model.flows.sortedBy { rects.getValue(it.to).center.y }, scale) { it.from }
    val ends = downTheSide(model.flows.sortedBy { rects.getValue(it.from).center.y }, scale) { it.to }
    return model.flows.mapIndexed { place, flow ->
        val from = rects.getValue(flow.from)
        val to = rects.getValue(flow.to)
        Ribbon(
            from = flow.from,
            to = flow.to,
            start = Offset(if (rtl) from.left else from.right, from.top + starts.getValue(flow)),
            end = Offset(if (rtl) to.right else to.left, to.top + ends.getValue(flow)),
            width = flow.across(scale),
            color = colorOf(flow.from),
            index = model.nodes.size + place
        )
    }
}

/**
 * How far down the side of its node each of [flows] starts, at the end of it that [end] names: under the bands of
 * the same node that come before it, each as wide as what flows on the [scale] the nodes are drawn by.
 */
private fun downTheSide(
    flows: List<Flow>,
    scale: Float,
    end: (Flow) -> Int
): Map<Flow, Float> {
    val taken = HashMap<Int, Float>()
    return flows.associateWith { flow ->
        val at = taken[end(flow)] ?: 0f
        taken[end(flow)] = at + flow.across(scale)
        at
    }
}

/** How wide the band of this flow is on the [scale] the nodes are drawn by. */
private fun Flow.across(scale: Float): Float = amount.toFloat() * scale

/**
 * The names of the nodes of [columns], each beside its node at [rects], halfway up it: a gap after the node, and
 * for the nodes of the last column a gap before it, as lines run. A name wider than the room [between] two
 * columns leaves, less a gap at each of its ends, is cut short to it, and one that would stand on the name over it
 * is left out.
 */
private fun SankeyParts.namesBeside(
    columns: List<List<Int>>,
    rects: Map<Int, Rect>,
    between: Float,
    room: TileRoom
): List<PlacedWords> = columns.flatMapIndexed { place, column ->
    val before = place == columns.lastIndex
    var free = Float.NEGATIVE_INFINITY
    column.mapNotNull { node ->
        val rect = rects.getValue(node)
        val name = room.shortened(model.nodes[node].name, between - room.labelGap * 2f)
        val wide = name?.let(room::wide) ?: 0f
        val y = rect.center.y - room.line / 2f
        // Before a node as lines run is at its left, and laid out from the right at its right.
        val x = if (before != room.rtl) rect.left - room.labelGap - wide else rect.right + room.labelGap
        val fits = name != null && y >= free
        if (fits) free = y + room.line
        name?.let { PlacedWords(it, x, y) }.takeIf { fits }
    }
}
