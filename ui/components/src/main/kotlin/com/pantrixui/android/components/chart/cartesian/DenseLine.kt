package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.export.dashed
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.sqrt

/**
 * A line of [color], [width] wide with [dash], traced through [points] as [curve] says.
 *
 * A [dense] line, one that was thinned to what a column of pixels shows, goes up and down in every column where its
 * values jump about, and a stroke pays for each of those turns: it is drawn as the one shape such a stroke covers.
 */
@Suppress("LongParameterList") // The line, how it goes, and what it is drawn with.
internal fun DrawScope.drawTraced(
    points: List<Offset>,
    curve: ChartCurve,
    color: Color,
    width: Float,
    dash: ChartDash,
    dense: Boolean
) {
    val shape = if (dense && dash == ChartDash.Solid) shapeOfDense(points, width) else null
    if (shape != null) {
        drawPath(shape, color)
    } else {
        val line = PathTracer().apply { trace(points, curve) }.path
        val stroke = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = dashed(dash, width))
        drawPath(line, color, style = stroke)
    }
}

/**
 * The shape a stroke [width] wide covers along the straight lines from each of [points] to the next, which go on one
 * way along the plot: over each column of pixels, from the highest a round brush reaches there to the lowest. Null for
 * a line that is calm, whose stroke is as cheap and is drawn finer than by columns: one that does not go up and down
 * by more than [JUMPY] times its width in a column, taken together.
 */
internal fun shapeOfDense(
    points: List<Offset>,
    width: Float
): Path? {
    val columns = Columns.of(points)?.takeIf { it.jumps(width) } ?: return null
    val half = width / 2f
    val reach = ceil(half).toInt()
    // How much higher than its middle a round brush reaches in the columns beside it. One no wider than two columns
    // reaches the middle of none beside its own, and is let into them by a part of one: a peak would be drawn too thin.
    val lean = if (half <= 1f) LEAN else 0f
    val brush = FloatArray(reach + 1) { column ->
        val away = (column - lean).coerceAtLeast(0f)
        if (away < half) sqrt(half * half - away * away) else NOWHERE
    }
    val from = -reach
    val to = columns.count - 1 + reach
    val tops = FloatArray(to - from + 1) { Float.NaN }
    val feet = FloatArray(to - from + 1) { Float.NaN }
    for (column in from..to) {
        var top = Float.POSITIVE_INFINITY
        var foot = Float.NEGATIVE_INFINITY
        for (beside in maxOf(column - reach, 0)..minOf(column + reach, columns.count - 1)) {
            val more = brush[if (beside > column) beside - column else column - beside]
            if (more != NOWHERE) {
                top = minOf(top, columns.top[beside] - more)
                foot = maxOf(foot, columns.foot[beside] + more)
            }
        }
        if (foot >= top) {
            tops[column - from] = top
            feet[column - from] = foot
        }
    }
    return pathOf(columns.left + from, tops, feet)
}

/**
 * The room between two lines that go on one way along the plot, straight from each point to the next: over each column
 * of pixels, from the highest either of them is there to the lowest. Null where both are calm, as a line [width] wide
 * is told to be by [shapeOfDense]: the room is then as cheap to trace along the two.
 */
internal fun roomOfDense(
    one: List<Offset>,
    other: List<Offset>,
    width: Float
): Path? {
    val first = Columns.of(one)
    val second = Columns.of(other)?.takeIf { it.left == first?.left && it.count == first.count }
    val jumpy = listOfNotNull(first, second).any { it.jumps(width) }
    if (first == null || second == null || !jumpy) return null
    return pathOf(
        left = first.left,
        tops = FloatArray(first.count) { minOf(first.top[it], second.top[it]) },
        feet = FloatArray(first.count) { maxOf(first.foot[it], second.foot[it]) }
    )
}

/**
 * The shape between [tops] and [feet], one of each for each column of pixels from [left] on, and none for a column that
 * has nothing in it.
 */
private fun pathOf(
    left: Float,
    tops: FloatArray,
    feet: FloatArray
): Path {
    val drawn = tops.indices.filter { !tops[it].isNaN() }
    val x = { place: Int -> left + place + HALF_A_COLUMN }
    return Path().apply {
        drawn.firstOrNull()?.let { moveTo(x(it), tops[it]) }
        drawn.drop(1).forEach { lineTo(x(it), tops[it]) }
        drawn.asReversed().forEach { place -> lineTo(x(place), feet[place]) }
        close()
    }
}

/**
 * How high and how low a line goes in each column of pixels it crosses.
 *
 * @property left The first of the columns.
 * @property top The highest the line is in each.
 * @property foot The lowest.
 */
private class Columns(
    val left: Float,
    val top: FloatArray,
    val foot: FloatArray
) {
    /** How many columns the line crosses. */
    val count: Int get() = top.size

    /** Whether the line, [width] wide, goes up and down in its columns by more than it is wide, taken together. */
    fun jumps(width: Float): Boolean =
        top.indices.sumOf { (foot[it] - top[it]).toDouble() } > count * width * JUMPY.toDouble()

    /** Takes in the straight line from [one] to [other], the part of it that is in each column it crosses. */
    private fun cross(
        one: Offset,
        other: Offset
    ) {
        val (near, far) = if (one.x <= other.x) one to other else other to one
        val first = columnOf(near.x)
        val last = columnOf(far.x)
        val slope = if (far.x > near.x) (far.y - near.y) / (far.x - near.x) else 0f
        for (column in first..last) {
            // Where the line enters the column, and where it leaves it: its own ends in the first and the last.
            val enters = if (column == first) near.y else near.y + (left + column - near.x) * slope
            val leaves = if (column == last) far.y else near.y + (left + column + 1 - near.x) * slope
            top[column] = minOf(top[column], enters, leaves)
            foot[column] = maxOf(foot[column], enters, leaves)
        }
    }

    /** Which of the columns [x] is in. */
    private fun columnOf(x: Float): Int = (floor(x) - left).toInt().coerceIn(0, count - 1)

    companion object {
        /** The columns the line through [points] crosses, or null where it has no length. */
        fun of(points: List<Offset>): Columns? {
            if (points.size < 2) return null
            val left = floor(minOf(points.first().x, points.last().x))
            val count = (floor(maxOf(points.first().x, points.last().x)) - left).toInt() + 1
            val columns = Columns(
                left = left,
                top = FloatArray(count) { Float.POSITIVE_INFINITY },
                foot = FloatArray(count) { Float.NEGATIVE_INFINITY }
            )
            for (index in 1 until points.size) columns.cross(points[index - 1], points[index])
            return columns
        }
    }
}

/** How many times its own width a line goes up and down in a column, on average, before it is drawn as one shape. */
private const val JUMPY = 2f

/** The middle of a column of pixels, from its left. */
private const val HALF_A_COLUMN = 0.5f

/** How far a thin brush is let into the column beside the one it goes through. */
private const val LEAN = 0.25f

/** What a brush reaches in a column that it does not reach at all. */
private const val NOWHERE = -1f
