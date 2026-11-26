package com.pantrixui.android.components.chart.scatter

import androidx.compose.runtime.Immutable
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.wholeOf
import kotlin.math.sqrt

/**
 * A point of a scatter chart, as it is read from its row.
 *
 * @property index Which of its series' rows it is, counted from nought: what a selection names it by.
 * @property x Where it stands along the chart.
 * @property y Where it stands up the chart.
 * @property size How large it is, where its series gives its points sizes and the row has one.
 * @property label What it is called, where its series names its points.
 */
@Immutable
internal data class ScatterDot(
    val index: Int,
    val x: Double,
    val y: Double,
    val size: Double?,
    val label: String?
)

/**
 * A series of a scatter chart with the points its rows give.
 *
 * @property series The series.
 * @property place Where it stands among its chart's series, counted from nought, the hidden ones among them: what
 *   its colour goes by, so that a series keeps its colour while another is out of sight.
 * @property dots Its points, in its rows' order: a row with no number for its place has none.
 */
@Immutable
internal class ScatterRun(
    val series: ScatterSeries<*>,
    val place: Int,
    val dots: List<ScatterDot>
) {
    /** Whether the series gives its points sizes: they are bubbles then. */
    val sized: Boolean get() = series.size != null

    /** The points in the order the arrow keys go through them: along the chart, and of two at one place up it. */
    val along: List<ScatterDot> = dots.sortedWith(compareBy({ it.x }, { it.y }))
}

/**
 * A point with the series it is of.
 *
 * @property run The series.
 * @property dot The point.
 */
@Immutable
internal data class ScatterAt(
    val run: ScatterRun,
    val dot: ScatterDot
) {
    /** The point as a chart's state is told it is pointed at: its place among its series' rows, and its series. */
    val selection: ChartSelection get() = ChartSelection(dot.index, run.series.key)
}

/**
 * The series of a scatter chart, told apart by their keys, which no two of them share.
 *
 * @property runs The series, each with its points.
 */
@Immutable
internal class ScatterModel(val runs: List<ScatterRun>) {
    init {
        val twice = runs.groupingBy { it.series.key }.eachCount().filterValues { it > 1 }.keys
        require(twice.isEmpty()) { "The series of a chart are told apart by their keys, and two have the same: $twice" }
    }

    /** The most of the sizes the points have: nought where none has a size over nought. */
    val largest: Double = runs.flatMap { it.dots }.mapNotNull { it.size }.filter { it > 0.0 }.maxOrNull() ?: 0.0

    /** The series that are drawn: all but those whose keys are in [hidden]. */
    fun shown(hidden: Set<String>): List<ScatterRun> = runs.filterNot { it.series.key in hidden }
}

/** Reads [series] into a chart's model. */
internal fun scatterModel(series: List<ScatterSeries<*>>): ScatterModel =
    ScatterModel(series.mapIndexed { place, one -> ScatterRun(one, place, one.dots()) })

/**
 * How large the points of a scatter chart are drawn, in pixels.
 *
 * @property marker How far across a point with no size is: a mark.
 * @property least How far across the smallest bubble is.
 * @property most How far across the largest is.
 * @property largest The size the largest bubble stands for.
 */
@Immutable
internal data class DotSizes(
    val marker: Float,
    val least: Float,
    val most: Float,
    val largest: Double
) {
    /**
     * How far across a point is drawn. A point of a series with no sizes is a mark. A bubble is as large as its
     * [size] is of the largest, by its area: one of half the size has half the area, and so seven tenths of the
     * width. One with no size, or a size of nothing, is as small as a bubble is drawn, and one past the largest as
     * large.
     */
    fun across(
        sized: Boolean,
        size: Double?
    ): Float = if (sized) {
        val share = if (largest > 0.0 && size != null && size > 0.0) (size / largest).coerceAtMost(1.0) else 0.0
        maxOf(least, most * sqrt(share).toFloat())
    } else {
        marker
    }
}

/**
 * The point of these series that [selection] points at, or null where it points at none of them: a place its series
 * does not have, a series that is not among them, something that is no place of a scatter chart at all.
 */
internal fun List<ScatterRun>.at(selection: ChartSelection?): ScatterAt? {
    val index = wholeOf(selection?.x)
    val run = firstOrNull { it.series.key == selection?.series }
    return run?.dots?.firstOrNull { it.index == index }?.let { ScatterAt(run, it) }
}

/**
 * The point the arrows along the chart go to from [from]: [by] one onwards or one back in its series, as the
 * points stand along the chart, and no further than the series' first and last. From no point they go to the first
 * point of the first series that has any, or, going back, to its last. Null where no series has a point.
 */
internal fun List<ScatterRun>.beside(
    from: ScatterAt?,
    by: Int
): ScatterAt? = if (from == null) {
    endOf(null, last = by < 0)
} else {
    val along = from.run.along
    ScatterAt(from.run, along[(along.indexOf(from.dot) + by).coerceIn(0, along.lastIndex)])
}

/**
 * The first point of the series of [from] as its points stand along the chart, or its [last]; from no point, of the
 * first series that has any. Null where no series has a point.
 */
internal fun List<ScatterRun>.endOf(
    from: ScatterAt?,
    last: Boolean
): ScatterAt? {
    val run = from?.run ?: firstOrNull { it.dots.isNotEmpty() }
    return run?.let { ScatterAt(it, if (last) it.along.last() else it.along.first()) }
}

/**
 * The point the arrows up and down go to from [from]: in the series [by] one after its own or one before, among
 * those that have points, the point that is the least [way] from it. At the first series and the last they stay
 * where they are, and from no point they go where the arrows along the chart do.
 */
internal fun List<ScatterRun>.inSeries(
    from: ScatterAt?,
    by: Int,
    way: (ScatterDot, ScatterDot) -> Float
): ScatterAt? {
    val drawn = filter { it.dots.isNotEmpty() }
    val next = from?.let { drawn.getOrNull(drawn.indexOf(it.run) + by) }
    return when {
        from == null -> beside(null, by)
        next == null -> from
        else -> ScatterAt(next, next.dots.minBy { way(from.dot, it) })
    }
}
