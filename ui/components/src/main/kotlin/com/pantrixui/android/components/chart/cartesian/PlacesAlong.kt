package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Rect
import kotlin.math.abs
import kotlin.math.floor

/**
 * A mark of an axis whose places stand by their values along it.
 *
 * @property at Where it stands along the axis: a moment, in milliseconds from the start of 1970, or a number.
 * @property text What is written at it.
 */
@Immutable
internal data class AxisMark(
    val at: Double,
    val text: String
)

/**
 * Places that stand along the plot where their values put them: moments, each in milliseconds from the start of
 * 1970, or numbers. What a plot sets them out and marks its axis by.
 *
 * @property at Where each place stands along the axis, in the order of the places, which is that of their values.
 * @property marks The marks of a stretch of the axis, from a value to another: of the finest step whose marks `fit`,
 *   each with what is written at it.
 * @property read Where something a mark of the chart is given as its place stands along the axis: a moment's
 *   milliseconds, or a number. Null for what is not of the axis' kind.
 * @property also What else the axis goes as far as: where the marks of the chart stand. An axis of [gapless] places
 *   goes as far as its places alone.
 * @property gapless Whether the places stand at even steps, as names do, and not as far apart as their values: a
 *   mark of the axis stands at the first place at it or after it.
 */
@Immutable
internal class PlacesAlong(
    val at: List<Double>,
    val marks: (from: Double, to: Double, fit: (List<AxisMark>) -> Boolean) -> List<AxisMark>,
    val read: (Any) -> Double? = { null },
    val also: List<Double> = emptyList(),
    val gapless: Boolean = false
) {
    /** These places, with [more] for what else the axis goes as far as. */
    fun takingIn(more: List<Double>): PlacesAlong = PlacesAlong(at, marks, read, also + more, gapless)
}

/**
 * The stretch of an axis a plot covers.
 *
 * @property from The value at the plot's start.
 * @property to The value at its end.
 * @property gap How far apart the nearest two places are, or nought where there are not two.
 */
@Immutable
internal data class SpanAlong(
    val from: Double,
    val to: Double,
    val gap: Double = 0.0
) {
    /** How far along the stretch [at] is: nought at its start, one at its end, a half where it has no length. */
    fun share(at: Double): Double = if (to == from) MIDDLE else (at - from) / (to - from)

    /** How far [at] is from the start of a way [length] long that the stretch is laid along. */
    fun along(
        at: Double,
        length: Float
    ): Float = (share(at) * length).toFloat()

    /**
     * The value that is [along] from the start of a way [length] long that the stretch is laid along: no less than
     * the stretch's start and no more than its end.
     */
    fun valueAt(
        along: Float,
        length: Float
    ): Double {
        val share = if (length <= 0f) 0.0 else (along.toDouble() / length).coerceIn(0.0, 1.0)
        return from + (to - from) * share
    }
}

/**
 * A plot whose places stand by their values, as it is laid out.
 *
 * @property from The value at the plot's start: of the first place where the places are [gapless].
 * @property to The value at its end: of the last place where they are.
 * @property band How much of the plot's width a place has to itself: what the nearest two places are apart by, or
 *   all of it where there are not two.
 * @property marks Where the marks of the axis stand along the plot.
 * @property read Where something a mark of the chart is given as its place stands along the axis.
 * @property gapless The places' values, where they stand at even steps; null where they stand as far apart as their
 *   values.
 * @property banded Whether each place stands in the middle of an equal share of the plot, for places at even steps.
 */
@Immutable
internal class PlotAlong(
    val from: Double,
    val to: Double,
    val band: Float,
    val marks: List<Float>,
    val read: (Any) -> Double?,
    private val gapless: List<Double>?,
    private val banded: Boolean
) {
    /**
     * How far along all the places [at] stands: nought at the start of the way they are laid along, one at its end.
     * Null for a value before the plot's start or after its end. Places at even steps are as far apart as their
     * steps, and a value between two of them stands between them as far as it is from each.
     */
    fun shareOf(at: Double): Double? = when {
        at < from || at > to -> null
        gapless == null -> SpanAlong(from, to).share(at)
        else -> stepShareOf(gapless, at)
    }

    /** How far along all the places [at] stands among places at even steps, whose values are [steps]. */
    private fun stepShareOf(
        steps: List<Double>,
        at: Double
    ): Double {
        val after = firstIn(steps.size) { steps[it] >= at }
        val before = (after - 1).coerceAtLeast(0)
        val part = if (after == before || steps[after] == steps[before]) {
            0.0
        } else {
            (at - steps[before]) / (steps[after] - steps[before])
        }
        return stepShare(before) + (stepShare(after) - stepShare(before)) * part
    }

    /** How far along all the places the place at [index] of places at even steps stands. */
    private fun stepShare(index: Int): Double {
        val count = gapless?.size ?: 0
        return when {
            banded -> (index + MIDDLE) / count
            count <= 1 -> MIDDLE
            else -> index.toDouble() / (count - 1)
        }
    }
}

/**
 * The way the places of a plot that stand by their values are laid along: [whole], from its left or, [rtl], from its
 * right; as far apart as their values along [span], or at even [steps] where they are gapless, each in the middle of
 * an equal share of the way where they are [banded].
 */
internal class AlongWay(
    private val span: SpanAlong,
    private val steps: List<Double>?,
    private val whole: Rect,
    private val rtl: Boolean,
    private val banded: Boolean,
    private val read: (Any) -> Double?
) {
    /** The plot along the way, with no marks yet: what tells how far along a value stands. */
    private val shares: PlotAlong = when (steps) {
        null -> PlotAlong(span.from, span.to, 0f, emptyList(), read, null, banded)
        else -> PlotAlong(steps.first(), steps.last(), 0f, emptyList(), read, steps, banded)
    }

    /** Where the point [share] of the way along stands. */
    private fun x(share: Double): Float {
        val way = (share * whole.width).toFloat()
        return if (rtl) whole.right - way else whole.left + way
    }

    /** The value at [x] along the plot: no less than the way's start, and no more than its end. */
    fun valueAt(x: Float): Double {
        val way = if (rtl) whole.right - x else x - whole.left
        return when (steps) {
            null -> span.valueAt(way, whole.width)
            else -> valueAtStep(steps, if (whole.width <= 0f) 0.0 else (way / whole.width).toDouble(), banded)
        }
    }

    /**
     * Where [marks] stand along the plot, each with itself: at their values, or at the first place at each of them
     * or after it, where the later of two at one place stands.
     */
    fun placed(marks: List<AxisMark>): List<Pair<Float, AxisMark>> = when (steps) {
        null -> {
            marks.map { x(span.share(it.at)) to it }
        }

        else -> {
            marks.mapNotNull { mark ->
                firstIn(steps.size) { steps[it] >= mark.at }.takeIf { it < steps.size }?.let { it to mark }
            }.associate { it }.map { (index, mark) -> x(checkNotNull(shares.shareOf(steps[index]))) to mark }
        }
    }

    /**
     * Whether the marks [tried] have room under [plot], as [room] writes them: the widest of them, and a gap, no
     * wider than the way between the nearest two of them where they stand.
     */
    fun fit(
        tried: List<AxisMark>,
        plot: Rect,
        room: Room
    ): Boolean {
        val at = placed(tried)
        val nearest = at.map { it.first }.zipWithNext { one, next -> abs(next - one) }.minOrNull()
        val widest = at.maxOfOrNull { room.wide(it.second.text) } ?: return false
        return widest + room.metrics.labelGap <= (nearest ?: plot.width)
    }

    /** Where the places at [at] stand along the plot. */
    fun xs(at: List<Double>): List<Float> = when (steps) {
        null -> Places(at.size) { x(span.share(at[it])) }
        else -> placesAlong(whole, at.size, rtl, banded)
    }

    /**
     * The plot along the way, of [count] places and with the axis' marks at [marks]: each place with a band as wide
     * as the nearest two are apart, or as a step, or all of the way where there are not two.
     */
    fun laid(
        count: Int,
        marks: List<Float>
    ): PlotAlong {
        val band = when {
            steps != null && banded -> whole.width / count
            steps != null && count > 1 -> whole.width / (count - 1)
            steps == null && span.gap > 0.0 -> span.along(span.from + span.gap, whole.width)
            else -> whole.width
        }
        return PlotAlong(shares.from, shares.to, band, marks, read, steps, banded)
    }
}

/**
 * The value at [share] of the way along all the places, of places at even steps whose values are [steps]: between
 * the two places it lies between, as far from each as it is, and the first or the last before the first or past the
 * last. [banded] places stand in the middle of equal shares of the way.
 */
internal fun valueAtStep(
    steps: List<Double>,
    share: Double,
    banded: Boolean
): Double {
    val last = steps.lastIndex
    val index = when {
        banded -> share * steps.size - MIDDLE
        last <= 0 -> 0.0
        else -> share * last
    }.coerceIn(0.0, last.toDouble().coerceAtLeast(0.0))
    val before = floor(index).toInt()
    val after = (before + 1).coerceAtMost(last)
    return steps[before] + (steps[after] - steps[before]) * (index - before)
}

/**
 * The places of a plot as they are laid out.
 *
 * @property xs Where each place stands along the plot.
 * @property labels What is written under the plot: the places, or the marks of the values they stand by.
 * @property along The stretch the plot covers, with where its marks stand, where the places stand by their values.
 */
internal class LaidPlaces(
    val xs: List<Float>,
    val labels: List<PlacedWords>,
    val along: PlotAlong?
)

private const val MIDDLE = 0.5
