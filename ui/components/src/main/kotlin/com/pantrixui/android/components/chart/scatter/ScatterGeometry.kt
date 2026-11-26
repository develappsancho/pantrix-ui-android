package com.pantrixui.android.components.chart.scatter

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartMark
import com.pantrixui.android.components.chart.cartesian.ChartReferenceBand
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.Extent
import com.pantrixui.android.components.chart.cartesian.LaidMark
import com.pantrixui.android.components.chart.cartesian.PlotGeometry
import com.pantrixui.android.components.chart.cartesian.PlotMetrics
import com.pantrixui.android.components.chart.cartesian.PlotWords
import com.pantrixui.android.components.chart.cartesian.Room
import com.pantrixui.android.components.chart.cartesian.ValueScale
import com.pantrixui.android.components.chart.cartesian.lay
import com.pantrixui.android.components.chart.cartesian.marksFor
import com.pantrixui.android.components.chart.cartesian.placeLabels
import com.pantrixui.android.components.chart.cartesian.valueScale
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Where everything of a scatter chart is, in the box it has under or beside its legend.
 *
 * @property frame The plot with the axis of the values up it, and what is written about it: the places it marks
 *   along its foot are the values marked along the chart.
 * @property across The axis of the values along the chart.
 */
@Immutable
internal class ScatterGeometry(
    val frame: PlotGeometry,
    val across: ValueScale
) {
    /** The rectangle the points are drawn in. */
    val plot: Rect get() = frame.plot

    /** Where the value [value] stands along the plot: from where lines start, which may be the right. */
    fun x(value: Double): Float = plot.along(across.share(value), frame.rtl)

    /** Where the point at [x] along the chart and [y] up it is drawn. */
    fun at(
        x: Double,
        y: Double
    ): Offset = Offset(x(x), frame.y(y))
}

/** Where a [share] of this rectangle's width from where lines start is: from its left, or with [rtl] its right. */
private fun Rect.along(
    share: Float,
    rtl: Boolean
): Float = if (rtl) right - share * width else left + share * width

/**
 * What is written around a scatter plot, whose two axes are both of values.
 *
 * @property xLabels Whether the values marked along the chart are written under it.
 * @property yLabels Whether the values marked up it are written beside it.
 * @property xTitle The title under the chart, if any.
 * @property yTitle The title along its side, if any.
 * @property xMarks About how many values are marked along the chart, or nought for as many as have room.
 * @property yMarks The same of the values up it.
 */
@Immutable
internal data class ScatterWords(
    val xLabels: Boolean = true,
    val yLabels: Boolean = true,
    val xTitle: String? = null,
    val yTitle: String? = null,
    val xMarks: Int = 0,
    val yMarks: Int = 0
)

/**
 * The two axes of a scatter plot: each made for about so many marks along so many pixels, and how each writes a
 * value it marks.
 */
internal class ScatterAxes(
    val x: (about: Int, length: Float) -> ValueScale,
    val y: (about: Int, length: Float) -> ValueScale,
    val writeX: (ValueScale, Double) -> String,
    val writeY: (ValueScale, Double) -> String
)

/**
 * Lays a scatter plot out in a box of [size], as a chart with places is laid out: the room is given from the
 * outside in, under the plot for the values marked along it and their title, beside it for the values marked up
 * it. What is left of the height decides how many values are marked up the plot, the widest of them the room
 * beside it, and what is left of the width how many are marked along it, which stand further apart than those up
 * it since a number is wider than it is tall.
 *
 * @param measure how much room a piece of writing takes, in the type the axes are written in.
 */
@Suppress("LongParameterList") // What a plot is laid out from: its box, its words, its measures and its axes.
internal fun scatterGeometry(
    size: IntSize,
    words: ScatterWords,
    metrics: PlotMetrics,
    rtl: Boolean,
    measure: (String) -> IntSize,
    axes: ScatterAxes
): ScatterGeometry {
    val room = Room(size, metrics, rtl, measure)
    val about = PlotWords(emptyList(), words.xLabels, words.yLabels, words.xTitle, words.yTitle)
    val over = room.over(about)
    val height = (size.height - over - room.under(about)).coerceAtLeast(0f)
    val up = axes.y(if (words.yMarks > 0) words.yMarks else marksFor(height, metrics.tickSpacing), height)
    val marked = if (words.yLabels) up.marks.map { axes.writeY(up, it) } else emptyList()
    val near = room.beside(words.yLabels, words.yTitle, marked)
    val left = if (rtl) metrics.reach else near
    val right = (size.width - if (rtl) near else metrics.reach).coerceAtLeast(left)
    val plot = Rect(left, over, right, over + height)
    val wide = marksFor(plot.width, metrics.tickSpacing * WIDER_APART)
    val across = axes.x(if (words.xMarks > 0) words.xMarks else wide, plot.width)
    val xs = across.marks.map { plot.along(across.share(it), rtl) }
    val frame = PlotGeometry(
        plot = plot,
        xs = xs,
        scale = up,
        valueLabels = marked.mapIndexed { index, text ->
            room.valueLabel(text, plot, plot.bottom - up.share(up.marks[index]) * plot.height)
        },
        placeLabels = when {
            words.xLabels -> room.placeLabels(across.marks.map { axes.writeX(across, it) }, xs, plot)
            else -> emptyList()
        },
        placeTitle = words.xTitle?.let { room.placeTitle(it, plot) },
        valueTitle = words.yTitle?.let { room.valueTitle(it, plot) },
        rtl = rtl,
        metrics = metrics,
        banded = false
    )
    return ScatterGeometry(frame, across)
}

/**
 * The axis for the values in [extent], marked at round values as [axis] says, with [inset] pixels of its [length]
 * kept free at each end: its least and its most stand that far in from the plot's edges, so that a large point at
 * either is drawn whole. The axis is the one it would be with no room kept, but for the room.
 */
internal fun dotScale(
    extent: Extent?,
    axis: ChartAxis?,
    about: Int,
    length: Float,
    inset: Float
): ValueScale {
    val round = valueScale(extent, axis, about, fromNought = axis?.startFromZero ?: false)
    val inside = length - inset * 2f
    return if (inset > 0f && inside > 0f) round.copy(room = (round.most - round.least) * inset / inside) else round
}

/**
 * A point as it is drawn.
 *
 * @property at The point and its series.
 * @property center Where its middle is.
 * @property radius How far it reaches from there.
 */
@Immutable
internal class DrawnDot(
    val at: ScatterAt,
    val center: Offset,
    val radius: Float
)

/**
 * The one of [dots] that a pointer at [at] points at: the nearest, by how far the pointer is from its edge, of
 * those no further than [slack] from it. A pointer that is on several, as on a small bubble that lies on a large
 * one, points at the smallest of them, which is the one drawn on top; of two as near and as large, at the one whose
 * middle is nearer. Null where none is near enough.
 */
internal fun nearestDot(
    at: Offset,
    dots: List<DrawnDot>,
    slack: Float
): DrawnDot? = dots
    .map { dot -> dot to hypot(dot.center.x - at.x, dot.center.y - at.y) }
    .filter { (dot, far) -> far - dot.radius <= slack }
    .minWithOrNull(NEARER)
    ?.first

/**
 * Of two points near a pointer, each with how far its middle is from it: the one whose edge is nearer, then the
 * smaller, then the one whose middle is nearer.
 */
private val NEARER: Comparator<Pair<DrawnDot, Float>> = compareBy(
    { (dot, far) -> (far - dot.radius).coerceAtLeast(0f) },
    { it.first.radius },
    { it.second }
)

/**
 * Where [mark] lies in this plot, or null where it has no place in it. A mark at a value of the axis up the chart
 * lies as it does in a chart with places. A mark at a place lies at that value of the axis along the chart, which
 * here is a number: a line at it, a band between two, or from the one it names to the end of the axis.
 */
internal fun ScatterGeometry.lay(mark: ChartMark): LaidMark? = when {
    mark.levels.isNotEmpty() -> frame.lay(mark) { NO_PLACE }
    mark is ChartReferenceLine -> lineUp(mark)
    mark is ChartReferenceBand -> bandUp(mark)
    else -> null
}

/** A line up the plot at the value its `x` names, where that is a number the plot has room for. */
private fun ScatterGeometry.lineUp(line: ChartReferenceLine): LaidMark? {
    val at = (line.x as? Number)?.toDouble()?.takeIf { it >= start && it <= end }?.let(::x)
    return at?.let { LaidMark(line, Rect(it, plot.top, it, plot.bottom), across = false) }
}

/**
 * A band up the plot between the two values it names, or from the one it names to the plot's edge, and no further
 * than the plot goes. None where what it names is no number.
 */
private fun ScatterGeometry.bandUp(band: ChartReferenceBand): LaidMark? {
    val ends = listOf(band.x1 to start, band.x2 to end).map { (named, edge) ->
        val value = if (named == null) edge else (named as? Number)?.toDouble()
        value?.coerceIn(start, end)?.let(::x)?.roundToInt()?.toFloat()
    }
    val from = ends[0]
    val to = ends[1]
    return if (from == null || to == null) {
        null
    } else {
        LaidMark(band, Rect(minOf(from, to), plot.top, maxOf(from, to), plot.bottom), across = false)
    }
}

/** The values along the chart at the plot's two edges: the axis' ends, and past them the room it keeps. */
private val ScatterGeometry.start: Double get() = across.least - across.room
private val ScatterGeometry.end: Double get() = across.most + across.room

/** What a mark that is at no place of a chart with places is told its place is. */
private const val NO_PLACE = -1

/** How much further apart the values marked along the chart stand than those marked up it. */
private const val WIDER_APART = 2f
