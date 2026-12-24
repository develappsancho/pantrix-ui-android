package com.pantrixui.android.components.chart.sankey

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.PlacedWords
import com.pantrixui.android.components.chart.tile.Ribbon
import com.pantrixui.android.components.chart.tile.Tile
import com.pantrixui.android.components.chart.tile.TileGeometry
import com.pantrixui.android.components.chart.tile.TileRoom
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Lays the nodes out in a box of [size]: the columns from where lines start to where they end, the first at the
 * box's one side and the last at its other; in each column its nodes one under another, the style's `nodeGap`
 * apart at the least, each as level with what it flows from and flows to as its column lets it be. A node is as tall as
 * it counts for, on the scale of the column that has least room to spare, and as wide as the style's `nodeWidth`.
 *
 * Between the nodes lie the flows, each a band as wide as what flows: out of the side of its node that faces the
 * next columns, into the side of the other that faces the columns before. A node's bands leave it, and reach it,
 * in the order of what stands at their other ends, so that they do not cross at the node. A flow that goes past a
 * column has room of its own among the column's nodes, and goes through it level.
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
    val lanes = model.lanes
    val between = gapIn(size.height)
    val counts = model.totals + lanes.stops.map { model.flows[it].amount }
    val scale = lanes.lanes.minOf { lane ->
        (size.height - between * (lane.size - 1)).coerceAtLeast(0f) / lane.sumOf { counts[it] }.toFloat()
    }
    // A pixel at the least: a node that counts for next to nothing is still seen, and pointed at.
    val talls = FloatArray(counts.size) { (counts[it].toFloat() * scale).coerceAtLeast(1f) }
    val widths = FloatArray(lanes.legs.size) { lanes.legs[it].amount.toFloat() * scale }
    val tops = lanes.levels(LaneRoom(talls, widths, between, size.height.toFloat()))
    val stride = (size.width - wide) / (columns.size - 1).coerceAtLeast(1)
    val rects = HashMap<Int, Rect>()
    lanes.lanes.forEachIndexed { place, lane ->
        val along = place * stride
        val left = (if (room.rtl) size.width - wide - along else along).roundToInt().toFloat()
        lane.forEach { thing ->
            val top = tops[thing]
            val foot = (top + talls[thing]).roundToInt().toFloat()
            rects[thing] = Rect(left, top.roundToInt().toFloat(), left + wide.roundToInt(), foot)
        }
    }
    val names = if (words.names) namesBeside(columns, rects, stride - wide, room) else emptyList()
    return TileGeometry(
        tiles = columns.flatten().map { node -> Tile(node, rects.getValue(node), colorOf(node)) },
        words = names,
        plated = true,
        ribbons = ribbonsBetween(rects, widths, room.rtl)
    )
}

/**
 * How far apart two things of a column stand in a box [tall] tall: as far as the style says. Where flows go past
 * columns, the gaps beside them take no more than a share of the box between them, so that many of them leave the nodes
 * their height.
 */
private fun SankeyParts.gapIn(tall: Int): Float {
    if (model.lanes.stops.isEmpty()) return nodes.gap
    val gaps = model.lanes.lanes.maxOf { it.size } - 1
    return minOf(nodes.gap, tall * GAPS_SHARE / gaps.coerceAtLeast(1))
}

/**
 * The bands of the flows between the nodes at [rects], as wide as [widths] says of each leg: each from the side
 * of its node that faces onwards to the side of the other that faces back, through its stops on the way, under the
 * bands that leave or reach the same node higher up. A band is in the colour of the node it leaves, and stands for its
 * flow, which the chart counts after its nodes.
 */
private fun SankeyParts.ribbonsBetween(
    rects: Map<Int, Rect>,
    widths: FloatArray,
    rtl: Boolean
): List<Ribbon> {
    val lanes = model.lanes
    val leaves = lanes.offsets(widths, end = Leg::from, other = Leg::to)
    val comes = lanes.offsets(widths, end = Leg::to, other = Leg::from)
    return lanes.legs.indices.groupBy { lanes.legs[it].flow }.map { (place, legs) ->
        val flow = model.flows[place]
        val from = rects.getValue(flow.from)
        val to = rects.getValue(flow.to)
        Ribbon(
            from = flow.from,
            to = flow.to,
            start = Offset(if (rtl) from.left else from.right, from.top + leaves[legs.first()]),
            end = Offset(if (rtl) to.right else to.left, to.top + comes[legs.last()]),
            width = widths[legs.first()],
            color = colorOf(flow.from),
            index = model.nodes.size + place,
            by = legs.drop(1).map { leg ->
                val stop = rects.getValue(lanes.legs[leg].from)
                val sides = Offset(stop.left, stop.top) to Offset(stop.right, stop.top)
                if (rtl) sides.second to sides.first else sides
            }
        )
    }
}

/**
 * The names of the nodes of [columns], each beside its node at [rects], halfway up it: a gap after the node, and
 * for the nodes of the last column a gap before it, as lines run. A name wider than the room [between] two
 * columns leaves, less a gap at each of its ends, is cut short to it, and one that would stand on the name over it
 * is left out. The last two columns write into the same room, from its two sides: two names of theirs that stand
 * beside each other share it.
 */
private fun SankeyParts.namesBeside(
    columns: List<List<Int>>,
    rects: Map<Int, Rect>,
    between: Float,
    room: TileRoom
): List<PlacedWords> {
    fun topOf(node: Int): Float = rects.getValue(node).center.y - room.line / 2f

    val across = between - room.labelGap * 2f
    // In each column those that stand clear of the one over them.
    val named = columns.map { column ->
        var free = Float.NEGATIVE_INFINITY
        column.filter { node ->
            val fits = topOf(node) >= free && room.shortened(model.nodes[node].name, across) != null
            if (fits) free = topOf(node) + room.line
            fits
        }
    }
    val facing = named.getOrNull(named.lastIndex - 1).orEmpty()

    /** The room the name of [node] has beside the names of [others] that stand at its height, across from it. */
    fun roomBeside(
        node: Int,
        others: List<Int>
    ): Float {
        val own = room.wide(model.nodes[node].name)
        val shared = across - room.labelGap
        return others.filter { abs(topOf(it) - topOf(node)) < room.line }.minOfOrNull { other ->
            val left = shared - room.wide(model.nodes[other].name)
            if (own <= left) across else maxOf(left, shared / 2f)
        } ?: across
    }
    return named.flatMapIndexed { place, column ->
        val before = place == named.lastIndex
        val others = if (before) facing else named.last().takeIf { place == named.lastIndex - 1 }.orEmpty()
        column.mapNotNull { node ->
            room.shortened(model.nodes[node].name, roomBeside(node, others))?.let { name ->
                val rect = rects.getValue(node)
                // Before a node as lines run is at its left, and laid out from the right at its right.
                val left = rect.left - room.labelGap - room.wide(name)
                PlacedWords(name, if (before != room.rtl) left else rect.right + room.labelGap, topOf(node))
            }
        }
    }
}

/** How much of the box's height the gaps of a column take at the most, where flows go past the columns. */
private const val GAPS_SHARE = 0.4f
