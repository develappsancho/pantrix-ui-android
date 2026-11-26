package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Rect
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * A mark as it lies in a plot.
 *
 * @property mark The mark.
 * @property room What it covers: a band its rectangle, and a line one with no height or no width.
 * @property across Whether it lies across the plot, at a value or between two, and not up it at a place.
 */
@Immutable
internal class LaidMark(
    val mark: ChartMark,
    val room: Rect,
    val across: Boolean
)

/**
 * Where [mark] lies in this plot, or null where it has no place in it: a value past an end of its axis, a place the
 * chart does not have. [indexOf] is where a place stands among the chart's, or -1.
 *
 * In a chart whose places stand by their values, moments or numbers, a mark stands at any value the plot covers, a
 * place of the chart or not, and a band goes from a value to another.
 */
internal fun PlotGeometry.lay(
    mark: ChartMark,
    indexOf: (Any) -> Int
): LaidMark? = when (mark) {
    is ChartReferenceLine -> layLine(mark, indexOf)
    is ChartReferenceBand -> if (mark.levels.isEmpty()) layBandUp(mark, indexOf) else layBandAcross(mark)
}

private fun PlotGeometry.layLine(
    line: ChartReferenceLine,
    indexOf: (Any) -> Int
): LaidMark? {
    val value = line.y?.toDouble()
    return if (value != null) {
        // An axis whose own ends are named short of the value has no line for it.
        val level = readBy(line.axis).y(value).takeIf { it >= plot.top - A_PIXEL && it <= plot.bottom + A_PIXEL }
        level?.let { LaidMark(line, Rect(plot.left, it, plot.right, it), across = true) }
    } else {
        val named = checkNotNull(line.x)
        val place = xs.getOrNull(indexOf(named)) ?: along?.read?.invoke(named)?.let(::xOf)
        place?.let { LaidMark(line, Rect(it, plot.top, it, plot.bottom), across = false) }
    }
}

/**
 * A band between two values: from one to the other, or from the one it has to the end of its axis, with the room
 * the axis keeps past that end.
 */
private fun PlotGeometry.layBandAcross(band: ChartReferenceBand): LaidMark {
    val own = readBy(band.axis)
    val from = own.yWithin(band.y1?.toDouble() ?: (own.scale.least - own.scale.room)).roundToInt().toFloat()
    val to = own.yWithin(band.y2?.toDouble() ?: (own.scale.most + own.scale.room)).roundToInt().toFloat()
    return LaidMark(band, Rect(plot.left, minOf(from, to), plot.right, maxOf(from, to)), across = true)
}

/**
 * A band between two places: from one to the other, or from the one it has to the last place or from the first.
 * In a chart whose places have bands it takes in the bands of both, and where they are points, half the way to the
 * place on the other side of each: a band of one place is as wide as the room the place has.
 */
private fun PlotGeometry.layBandUp(
    band: ChartReferenceBand,
    indexOf: (Any) -> Int
): LaidMark? {
    val first = band.x1?.let(indexOf) ?: 0
    val last = band.x2?.let(indexOf) ?: xs.lastIndex
    return if (along != null) {
        layBandAlong(band, along)
    } else if (first !in xs.indices || last !in xs.indices) {
        null
    } else {
        // The room of a place of points: half the way to the place on each side of it, or as far the other way
        // where it has none on a side, and no further than the plot goes.
        fun around(index: Int): Rect {
            val x = xs[index]
            val halves = listOfNotNull(xs.getOrNull(index - 1), xs.getOrNull(index + 1)).map { (it + x) / 2f }
            val sides = when (halves.size) {
                2 -> halves
                1 -> halves + (2 * x - halves.single())
                else -> listOf(x - plot.width / 2f, x + plot.width / 2f)
            }
            return Rect(max(sides.min(), plot.left), plot.top, min(sides.max(), plot.right), plot.bottom)
        }
        val ends = listOf(first, last).map { if (banded) strip(it) else around(it) }
        val left = ends.minOf { it.left }.roundToInt().toFloat()
        val right = ends.maxOf { it.right }.roundToInt().toFloat()
        LaidMark(band, Rect(left, plot.top, right, plot.bottom), across = false)
    }
}

/**
 * A band between two values, in a plot whose places stand by their values, moments or numbers: from the one to the
 * other, or from the one it has to the plot's end or from its start, and no further than the plot goes. Null where
 * an end is not of the axis' kind, or the band lies wholly before the plot's start or after its end.
 */
private fun PlotGeometry.layBandAlong(
    band: ChartReferenceBand,
    span: PlotAlong
): LaidMark? {
    val from = if (band.x1 == null) span.from else span.read(band.x1)
    val to = if (band.x2 == null) span.to else span.read(band.x2)
    val ends = listOfNotNull(from, to).takeIf { it.size == 2 && it.max() >= span.from && it.min() <= span.to }
    return ends?.mapNotNull { xOf(it.coerceIn(span.from, span.to)) }?.let { sides ->
        val left = sides.min().roundToInt().toFloat()
        LaidMark(band, Rect(left, plot.top, sides.max().roundToInt().toFloat(), plot.bottom), across = false)
    }
}

/** Whether this box is inside [other], its edges on the other's at the most. */
internal fun Rect.isWithin(other: Rect): Boolean =
    left >= other.left && top >= other.top && right <= other.right && bottom <= other.bottom

/** What a level may be past an end of the plot by and still be at that end: the pixel a rounding leaves. */
private const val A_PIXEL = 1f
