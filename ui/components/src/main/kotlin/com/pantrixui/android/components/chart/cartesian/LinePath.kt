package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import com.pantrixui.android.components.chart.common.ChartCurve
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.min
import kotlin.math.sign

/** What a line is traced on: a path, or whatever keeps what was traced for a test to read. */
internal interface Tracer {
    fun moveTo(point: Offset)

    fun lineTo(point: Offset)

    fun curveTo(
        first: Offset,
        second: Offset,
        end: Offset
    )

    fun close()
}

/** A path as what a line is traced on. */
internal class PathTracer(val path: Path = Path()) : Tracer {
    override fun moveTo(point: Offset) = path.moveTo(point.x, point.y)

    override fun lineTo(point: Offset) = path.lineTo(point.x, point.y)

    override fun curveTo(
        first: Offset,
        second: Offset,
        end: Offset
    ) = path.cubicTo(first.x, first.y, second.x, second.y, end.x, end.y)

    override fun close() = path.close()
}

/**
 * The stretches a line is drawn in: [points] one after another, cut wherever one is missing. Where the line is to
 * [connect] over what is missing, the points that are there are one stretch.
 */
internal fun <T : Any> stretchesOf(
    points: List<T?>,
    connect: Boolean
): List<List<T>> {
    if (connect) return listOf(points.filterNotNull()).filter { it.isNotEmpty() }
    val stretches = mutableListOf<MutableList<T>>()
    var open = false
    points.forEach { point ->
        if (point != null) {
            if (!open) stretches += mutableListOf<T>()
            stretches.last() += point
        }
        open = point != null
    }
    return stretches
}

/** How many points to a pixel of its width a line is drawn through before it is thinned. */
internal const val DENSE = 2f

/**
 * [points], which go on along a plot, with no more of them than four to a column of the plot's pixels where they
 * are more than [most]: of those that stand in one column, the first, the highest, the lowest and the last, in the
 * order they came in. A line through them covers the pixels a line through them all would, and is traced in a
 * fraction of the time. Fewer than [most] are left as they are.
 *
 * @param at where a point stands.
 */
internal fun <T> thinned(
    points: List<T>,
    most: Int,
    at: (T) -> Offset
): List<T> {
    if (points.size <= most) return points
    val kept = ArrayList<T>()
    var from = 0
    while (from < points.size) {
        val column = floor(at(points[from]).x)
        var to = from
        var high = from
        var low = from
        while (to + 1 < points.size && floor(at(points[to + 1]).x) == column) {
            to++
            val y = at(points[to]).y
            if (y < at(points[high]).y) high = to
            if (y > at(points[low]).y) low = to
        }
        listOf(from, high, low, to).distinct().sorted().forEach { kept += points[it] }
        from = to + 1
    }
    return kept
}

/** Traces the line through [stretch], which has a point at least, from its first point to its last. */
internal fun Tracer.trace(
    stretch: List<Offset>,
    curve: ChartCurve
) {
    moveTo(stretch.first())
    follow(stretch, curve)
}

/**
 * Traces the room between the line through [stretch] and the level [base]: along the line, straight down to the
 * level, back along it and up to where the line began.
 */
internal fun Tracer.traceArea(
    stretch: List<Offset>,
    curve: ChartCurve,
    base: Float
) {
    trace(stretch, curve)
    lineTo(Offset(stretch.last().x, base))
    lineTo(Offset(stretch.first().x, base))
    close()
}

/**
 * Traces the room between the line through [stretch] and the line through [floor], which has a point under each
 * point of the first: along the first as [curve] says, straight to the end of the second, back along it as
 * [floorCurve] says and up to where the first began. The second is the line the series under this one draws, as
 * that series draws it.
 */
internal fun Tracer.traceBetween(
    stretch: List<Offset>,
    floor: List<Offset>,
    curve: ChartCurve,
    floorCurve: ChartCurve = curve
) {
    trace(stretch, curve)
    lineTo(floor.last())
    followBack(floor, floorCurve)
    close()
}

/** Goes back from the last point of [stretch], where the tracer stands, to its first, along the line [follow] draws. */
private fun Tracer.followBack(
    stretch: List<Offset>,
    curve: ChartCurve
) {
    val slopes = if (curve == ChartCurve.Smooth) slopesOf(stretch) else emptyList()
    for (index in stretch.lastIndex downTo 1) {
        // The piece of the line that goes on from `from` to `to`, gone back along.
        val from = stretch[index - 1]
        val to = stretch[index]
        when (curve) {
            ChartCurve.Linear -> {
                lineTo(from)
            }

            ChartCurve.Smooth -> {
                val third = (to.x - from.x) / THIRDS
                curveTo(
                    first = Offset(to.x - third, to.y - slopes[index] * third),
                    second = Offset(from.x + third, from.y + slopes[index - 1] * third),
                    end = from
                )
            }

            ChartCurve.Step -> {
                val half = (from.x + to.x) / 2f
                lineTo(Offset(half, to.y))
                lineTo(Offset(half, from.y))
                lineTo(from)
            }

            ChartCurve.StepBefore -> {
                lineTo(Offset(from.x, to.y))
                lineTo(from)
            }

            ChartCurve.StepAfter -> {
                lineTo(Offset(to.x, from.y))
                lineTo(from)
            }
        }
    }
}

/** Goes on from the first point of [stretch], where the tracer stands, through the rest of it. */
private fun Tracer.follow(
    stretch: List<Offset>,
    curve: ChartCurve
) {
    val slopes = if (curve == ChartCurve.Smooth) slopesOf(stretch) else emptyList()
    for (index in 1 until stretch.size) {
        val from = stretch[index - 1]
        val to = stretch[index]
        when (curve) {
            ChartCurve.Linear -> {
                lineTo(to)
            }

            ChartCurve.Smooth -> {
                val third = (to.x - from.x) / THIRDS
                curveTo(
                    first = Offset(from.x + third, from.y + slopes[index - 1] * third),
                    second = Offset(to.x - third, to.y - slopes[index] * third),
                    end = to
                )
            }

            ChartCurve.Step -> {
                val half = (from.x + to.x) / 2f
                lineTo(Offset(half, from.y))
                lineTo(Offset(half, to.y))
                lineTo(to)
            }

            ChartCurve.StepBefore -> {
                lineTo(Offset(from.x, to.y))
                lineTo(to)
            }

            ChartCurve.StepAfter -> {
                lineTo(Offset(to.x, from.y))
                lineTo(to)
            }
        }
    }
}

/**
 * How steep a smooth line is at each point of [stretch]: steep enough to go through the points in one sweep, and
 * never so steep that it rises above the higher of two neighbours or falls below the lower. At a point that is a
 * peak or a dip the line is level. (Steffen's rule, 1990, as charts have come to use it.)
 *
 * The points go one way along the chart, from the left or from the right; the rule holds for either.
 */
internal fun slopesOf(stretch: List<Offset>): List<Float> {
    val last = stretch.lastIndex
    // The slope of the straight line from each point to the next.
    val straight = List(maxOf(last, 0)) { index ->
        val run = stretch[index + 1].x - stretch[index].x
        if (run == 0f) 0f else (stretch[index + 1].y - stretch[index].y) / run
    }
    return when {
        last < 1 -> List(stretch.size) { 0f }

        // Through two points the smoothest line is the straight one.
        last == 1 -> listOf(straight.first(), straight.first())

        else -> sweepOf(stretch, straight)
    }
}

/** The slopes at three points or more, given the slope of the [straight] line from each to the next. */
private fun sweepOf(
    stretch: List<Offset>,
    straight: List<Float>
): List<Float> {
    val last = stretch.lastIndex
    val inner = List(stretch.size) { index ->
        if (index == 0 || index == last) {
            0f
        } else {
            val before = stretch[index].x - stretch[index - 1].x
            val after = stretch[index + 1].x - stretch[index].x
            val through = (straight[index - 1] * after + straight[index] * before) / (before + after)
            val least = min(abs(straight[index - 1]), abs(straight[index]))
            (sign(straight[index - 1]) + sign(straight[index])) * min(least, abs(through) / 2f)
        }
    }
    // At its two ends the line leaves and arrives as a curve through the end and its neighbour does.
    return List(stretch.size) { index ->
        when (index) {
            0 -> (ENDS * straight.first() - inner[1]) / 2f
            last -> (ENDS * straight.last() - inner[last - 1]) / 2f
            else -> inner[index]
        }
    }
}

/** A curve's handles stand a third of the way from each of its ends. */
private const val THIRDS = 3f

/** What the slope at an end is worked out from: three times the straight slope, less the slope at its neighbour. */
private const val ENDS = 3f
