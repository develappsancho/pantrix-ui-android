package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect

/**
 * Which of [rooms], the places the label of the point at [index] of the line of [levels] may be written at, the line
 * leaves it: those the line does not run through, over the top of a peak and under the bottom of a dip, by their
 * place in the list.
 *
 * Where the line runs through all of them, as it does on a steep way up, there is the first alone: a label is read
 * across a line. But where the places are so crowded that the label would lie on its neighbours' points as well,
 * there is none, and the value is left out: the tooltip and a screen reader still tell it.
 */
internal fun PlotGeometry.offTheLine(
    levels: RunLevels,
    index: Int,
    rooms: List<Rect>
): List<Int> {
    val clear = rooms.indices.filterNot { runsThrough(levels, index, rooms[it]) }
    return clear.ifEmpty { rooms.indices.take(1).filterNot { crowds(index, rooms[it]) } }
}

/** Whether a point beside the one at [index] stands within the width of [box]. */
private fun PlotGeometry.crowds(
    index: Int,
    box: Rect
): Boolean = listOf(index - 1, index + 1).mapNotNull(xs::getOrNull).any { it in box.left..box.right }

/** Whether the line of [levels] runs through [box], which stands over or under its point at [index]. */
private fun PlotGeometry.runsThrough(
    levels: RunLevels,
    index: Int,
    box: Rect
): Boolean = listOf(-1, 1).any { step ->
    // On from the point, from place to place, as far as the box is wide.
    generateSequence(index) { it + step }
        .takeWhile { it in xs.indices && xs[it] in box.left..box.right }
        .any { at ->
            val from = pointOf(levels, at)
            val to = pointOf(levels, at + step)
            from != null && to != null && box.isCrossedBy(from, to)
        }
}

/** Where the point of [levels] at the place [index] stands, or null where it has none. */
private fun PlotGeometry.pointOf(
    levels: RunLevels,
    index: Int
): Offset? = levels.to.getOrNull(index)?.let { value -> xs.getOrNull(index)?.let { Offset(it, y(value)) } }

/** Whether the straight line from [from] to [to] has a part in this box. */
private fun Rect.isCrossedBy(
    from: Offset,
    to: Offset
): Boolean {
    val start = maxOf(minOf(from.x, to.x), left)
    val end = minOf(maxOf(from.x, to.x), right)
    if (start >= end) return false
    val slope = (to.y - from.y) / (to.x - from.x)
    val heights = listOf(start, end).map { from.y + (it - from.x) * slope }
    return heights.max() > top && heights.min() < bottom
}
