package com.pantrixui.android.components.data.graph

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

/**
 * How a graph is laid out, in pixels: the way it goes, the room between its layers and between two cards of one
 * layer, and whether it is laid out from the right, as Arabic is.
 *
 * @property labelGaps The room the labels of the links that come to each layer need before it, by the layer's place:
 *   a layer whose labels need more than [layerGap] stands that much further on. Empty where none needs any.
 */
internal data class GraphRoom(
    val direction: GraphDirection,
    val layerGap: Float,
    val siblingGap: Float,
    val rtl: Boolean,
    val labelGaps: List<Float> = emptyList()
) {
    /** The room before the layer at [layer], after the one before it. */
    fun gapBefore(layer: Int): Float = maxOf(layerGap, labelGaps.getOrElse(layer) { 0f })
}

/**
 * Where a graph's shown cards stand and which way its shown links go, in pixels on the graph's own ground: its
 * top-left corner is nought, and the zoom and the pan of the view are laid over it.
 *
 * @property shape What of the graph is shown.
 * @property width How wide the ground is that the shown cards stand on.
 * @property height How tall it is.
 * @property ways Each shown link's way, by its index: the points it goes through in pairs of numbers, from where it
 *   leaves the card it comes from to where it comes to the other.
 * @property layerOrder The shown nodes of each layer, in the order they stand across it.
 */
internal class GraphPlan(
    val shape: GraphShape,
    private val boxes: Array<Rect?>,
    val width: Float,
    val height: Float,
    val ways: Map<Int, FloatArray>,
    val layerOrder: List<IntArray>
) {
    /** The box of the shown node [node] on the ground. */
    fun boxOf(node: Int): Rect = checkNotNull(boxes[node]) { "The node at $node is not shown" }

    /** Where the label of the shown link [link] is laid against: the end of its way, at the card it comes to. */
    fun labelPoint(link: Int): Offset? = ways[link]?.let { Offset(it[it.size - 2], it[it.size - 1]) }

    /** The shown nodes whose boxes meet [area] of the ground. */
    fun nodesIn(area: Rect): List<Int> = shape.reading.filter { boxOf(it).overlaps(area) }

    /** The shown links whose ways have a point in [area], or cross it, by the box their points span. */
    fun linksIn(area: Rect): List<Int> = shape.shownLinks.filter { link ->
        val way = ways[link] ?: return@filter false
        var left = Float.POSITIVE_INFINITY
        var top = Float.POSITIVE_INFINITY
        var right = Float.NEGATIVE_INFINITY
        var bottom = Float.NEGATIVE_INFINITY
        for (at in way.indices step 2) {
            left = minOf(left, way[at])
            right = maxOf(right, way[at])
            top = minOf(top, way[at + 1])
            bottom = maxOf(bottom, way[at + 1])
        }
        Rect(left, top, right, bottom).inflate(1f).overlaps(area)
    }
}

/**
 * Lays [shape] out in [room], each shown node as large as [sizeOf] says, in pixels: as a tree where no shown node has
 * two links coming to it, and else in layers.
 */
internal fun layOut(
    shape: GraphShape,
    room: GraphRoom,
    sizeOf: (Int) -> Pair<Float, Float>
): GraphPlan {
    val across = room.direction == GraphDirection.StartToEnd
    // Along is the way the graph goes, and breadth the way a layer's cards stand side by side.
    val along = FloatArray(shape.nodes.size)
    val breadth = FloatArray(shape.nodes.size)
    shape.reading.forEach { node ->
        val (width, height) = sizeOf(node)
        along[node] = if (across) width else height
        breadth[node] = if (across) height else width
    }
    val sides = Sides(along, breadth, room.siblingGap, room::gapBefore)
    val laid = if (shape.isTree) treeLayout(shape, sides) else layeredLayout(shape, sides)
    return laid.toPlan(shape, sides, room)
}

/**
 * What a layout takes from the nodes' sizes, along the way the graph goes and across it, and the gaps.
 *
 * @property along Each node's size along the way the graph goes.
 * @property breadth Each node's size across it, by which a layer's cards stand side by side.
 * @property siblingGap The room between two cards of one layer.
 * @property gapBefore The room before a layer, by its place, after the layer before it.
 */
internal class Sides(
    val along: FloatArray,
    val breadth: FloatArray,
    val siblingGap: Float,
    val gapBefore: (Int) -> Float
)

/**
 * A layout before it is turned the graph's way: where each shown node starts across its layer, and the ways of the
 * links through the layers, as points across and the layer each is at.
 *
 * @property start Where each shown node starts across its layer.
 * @property passes For each shown link that passes layers between its ends, the points across the layers it passes,
 *   one for each layer from the one after where it starts.
 * @property layerOrder The shown nodes of each layer, in the order they stand across it.
 */
internal class Laid(
    val start: FloatArray,
    val passes: Map<Int, FloatArray>,
    val layerOrder: List<IntArray>
)

/** Turns [this] layout the way the graph goes and mirrors it for a layout from the right. */
private fun Laid.toPlan(
    shape: GraphShape,
    sides: Sides,
    room: GraphRoom
): GraphPlan {
    val turn = Turn(shape, start, sides, room)
    val boxes = arrayOfNulls<Rect>(shape.nodes.size)
    shape.reading.forEach { node -> boxes[node] = turn.boxOf(node) }
    val ways = HashMap<Int, FloatArray>()
    shape.shownLinks.forEach { link -> ways[link] = turn.wayOf(link, passes[link]) }
    return GraphPlan(shape, boxes, turn.width, turn.height, ways, layerOrder)
}

/**
 * Where the layers of a layout stand along the way the graph goes, and how a point given along that way and across
 * it stands on the ground: turned for a graph from the top down, and mirrored where lines start at the right.
 */
private class Turn(
    private val shape: GraphShape,
    private val start: FloatArray,
    private val sides: Sides,
    private val room: GraphRoom
) {
    private val across = room.direction == GraphDirection.StartToEnd
    private val layerSize = FloatArray(shape.layers)
    private val layerStart = FloatArray(shape.layers)

    init {
        shape.reading.forEach { node ->
            layerSize[shape.layer[node]] = maxOf(layerSize[shape.layer[node]], sides.along[node])
        }
        for (layer in 1 until shape.layers) {
            layerStart[layer] = layerStart[layer - 1] + layerSize[layer - 1] + sides.gapBefore(layer)
        }
    }

    private val acrossEnd = shape.reading.maxOfOrNull { start[it] + sides.breadth[it] } ?: 0f
    private val alongEnd = if (shape.layers == 0) 0f else layerStart.last() + layerSize.last()

    /** How wide the ground is. */
    val width = if (across) alongEnd else acrossEnd

    /** How tall the ground is. */
    val height = if (across) acrossEnd else alongEnd

    /** The point [alongAt] along the way and [acrossAt] across it, on the ground. */
    private fun point(
        alongAt: Float,
        acrossAt: Float
    ): Offset {
        val x = if (across) alongAt else acrossAt
        val y = if (across) acrossAt else alongAt
        return Offset(if (room.rtl) width - x else x, y)
    }

    /** The box of [node] on the ground. */
    fun boxOf(node: Int): Rect {
        val corner = point(layerStart[shape.layer[node]], start[node])
        val w = if (across) sides.along[node] else sides.breadth[node]
        val h = if (across) sides.breadth[node] else sides.along[node]
        val left = if (room.rtl) corner.x - w else corner.x
        return Rect(left, corner.y, left + w, corner.y + h)
    }

    /**
     * The way of [link], through the points across the layers it passes, [passes], in pairs of numbers: from the
     * middle of the end of the card it comes from to the middle of the start of the one it goes to, or backwards from
     * the start of the one to the end of the other for a link that closes a circle.
     */
    fun wayOf(
        link: Int,
        passes: FloatArray?
    ): FloatArray {
        val from = shape.from[link]
        val to = shape.to[link]
        val points = ArrayList<Offset>()
        if (shape.back[link]) {
            points += point(layerStart[shape.layer[from]], middle(from))
            points += point(layerStart[shape.layer[to]] + sides.along[to], middle(to))
        } else {
            val first = shape.layer[from]
            points += point(layerStart[first] + sides.along[from], middle(from))
            passes?.forEachIndexed { at, acrossAt ->
                val layer = first + 1 + at
                points += point(layerStart[layer], acrossAt)
                points += point(layerStart[layer] + layerSize[layer], acrossAt)
            }
            points += point(layerStart[shape.layer[to]], middle(to))
        }
        return FloatArray(points.size * 2) { if (it % 2 == 0) points[it / 2].x else points[it / 2].y }
    }

    /** Where the middle of [node] stands across its layer. */
    private fun middle(node: Int): Float = start[node] + sides.breadth[node] / 2f
}
