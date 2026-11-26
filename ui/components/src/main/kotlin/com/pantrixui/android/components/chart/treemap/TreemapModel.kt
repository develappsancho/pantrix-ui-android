package com.pantrixui.android.components.chart.treemap

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.components.chart.common.ChartPattern

/**
 * A tile of a treemap as it is counted: an item that has a value of its own.
 *
 * @property key The item's key.
 * @property name Its name.
 * @property value How much it counts for: over nought.
 * @property group Which of the treemap's groups it lies in.
 * @property color The colour it names, where it names one.
 * @property pattern The texture it names, where it names one.
 */
internal class TreemapLeaf(
    val key: String,
    val name: String,
    val value: Double,
    val group: Int,
    val color: Color,
    val pattern: ChartPattern? = null
)

/**
 * A block of a treemap: one of the items it was given, with the tiles that lie in it.
 *
 * @property name The item's name.
 * @property place The item's place among those the treemap was given: what its colour goes by.
 * @property color The colour it names, where it names one.
 * @property headed Whether it is a group, with its name over its tiles, and not one tile by itself.
 * @property leaves Its tiles, the largest first, as they are counted among the treemap's.
 * @property total What its tiles count for together.
 */
internal class TreemapGroup(
    val name: String,
    val place: Int,
    val color: Color,
    val headed: Boolean,
    val leaves: List<Int>,
    val total: Double,
    val pattern: ChartPattern? = null
)

/**
 * The items a treemap is given, counted once: its blocks, the largest first, and in each its tiles, the largest
 * first.
 *
 * An item with items of its own is a group: its tiles are its items, and what it counts for is what they count
 * for together. An item of a group that has items of its own is one tile, which counts for all of them. An item
 * that counts for nothing, because its value is no number or is not over nought, has no tile.
 *
 * @property groups The blocks, the largest first.
 * @property leaves The tiles, block after block, in each the largest first.
 */
internal class TreemapModel(items: List<TreemapItem>) {
    val groups: List<TreemapGroup>
    val leaves: List<TreemapLeaf>

    init {
        val tiles = ArrayList<TreemapLeaf>()
        val blocks = items
            .mapIndexed { place, item -> place to item }
            .sortedByDescending { amountOf(it.second) }
            .filter { amountOf(it.second) > 0.0 }
        groups = blocks.mapIndexed { group, (place, item) ->
            val own = item.children.ifEmpty { listOf(item) }
                .filter { amountOf(it) > 0.0 }
                .sortedByDescending(::amountOf)
            val from = tiles.size
            own.mapTo(tiles) { TreemapLeaf(it.key, it.name, amountOf(it), group, it.color, it.pattern) }
            val headed = item.children.isNotEmpty()
            val leaves = (from until tiles.size).toList()
            TreemapGroup(item.name, place, item.color, headed, leaves, amountOf(item), item.pattern)
        }
        leaves = tiles
        val keys = leaves.map { it.key }
        require(keys.size == keys.toSet().size) {
            "Each tile of a treemap has a key of its own: ${keys.groupBy { it }.filter { it.value.size > 1 }.keys}"
        }
    }

    /** What all the tiles count for together. */
    val total: Double = leaves.sumOf { it.value }

    /** The tile whose key is [key], counted from nought, or -1 where there is none. */
    fun indexOf(key: Any?): Int = leaves.indexOfFirst { it.key == key }
}

/**
 * How much [item] counts for: its own value where it has no items of its own, and otherwise what they count for
 * together. Nought for a value that is no number, has no end or is not over nought.
 */
internal fun amountOf(item: TreemapItem): Double = if (item.children.isEmpty()) {
    item.value?.toDouble()?.takeIf { it.isFinite() && it > 0.0 } ?: 0.0
} else {
    item.children.sumOf(::amountOf)
}

/**
 * Cuts [box] into a rectangle for each of [values], each as much of the box's area as its value is of them all,
 * and as near a square as the cutting lets it be. The values are to be given the largest first: a strip is cut
 * along the box's shorter side and filled with values for as long as the one more makes its rectangles squarer,
 * and then the next strip is cut from what is left.
 *
 * The rectangles come back in the values' order. A box of no size, and values that count for nothing, give
 * rectangles of no size at the box's corner.
 */
internal fun squarify(
    values: List<Double>,
    box: Rect
): List<Rect> {
    val total = values.sum()
    if (total <= 0.0) return values.map { Rect(box.topLeft, box.topLeft) }
    val areas = values.map { it / total * box.width * box.height }
    val out = ArrayList<Rect>(values.size)
    var left = box
    var strip = ArrayList<Double>()
    var next = 0
    while (next < areas.size) {
        val side = minOf(left.width, left.height).toDouble()
        if (strip.isEmpty() || worst(strip + areas[next], side) <= worst(strip, side)) {
            strip.add(areas[next])
            next++
        } else {
            left = cut(strip, left, out)
            strip = ArrayList()
        }
    }
    cut(strip, left, out)
    return out
}

/** How far from a square the least square rectangle of a strip of [areas] is, cut along a side of [side]. */
private fun worst(
    areas: List<Double>,
    side: Double
): Double {
    val sum = areas.sum()
    return maxOf(side * side * areas.max() / (sum * sum), sum * sum / (side * side * areas.min()))
}

/**
 * Cuts a strip for [areas] off [box], along its shorter side, with a rectangle for each of them added to [out],
 * and gives back what is left of the box.
 */
private fun cut(
    areas: List<Double>,
    box: Rect,
    out: MutableList<Rect>
): Rect {
    val sum = areas.sum().toFloat()
    // A box of no size, and what rounding has left no room for, has rectangles of no size where the room ran out.
    if (box.width <= 0f || box.height <= 0f) {
        areas.forEach { _ -> out += Rect(box.topLeft, box.topLeft) }
        return box
    }
    return if (box.width >= box.height) {
        val wide = sum / box.height
        var top = box.top
        areas.forEach { area ->
            val tall = area.toFloat() / wide
            out += Rect(box.left, top, box.left + wide, top + tall)
            top += tall
        }
        Rect(box.left + wide, box.top, box.right, box.bottom)
    } else {
        val tall = sum / box.width
        var start = box.left
        areas.forEach { area ->
            val wide = area.toFloat() / tall
            out += Rect(start, box.top, start + wide, box.top + tall)
            start += wide
        }
        Rect(box.left, box.top + tall, box.right, box.bottom)
    }
}
