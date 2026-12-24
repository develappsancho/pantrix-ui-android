package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.Offset
import com.pantrixui.android.components.chart.common.ChartDecimation
import com.pantrixui.android.components.chart.common.ChartDecimationAlgorithm
import kotlin.math.abs

/**
 * Whether this decimation thins a line of [count] points in view on a plot [width] pixels wide: one of more than
 * its threshold, or than [DENSE] to a pixel where it has none. A chart with no decimation thins nothing.
 */
internal fun ChartDecimation?.thins(
    count: Int,
    width: Float
): Boolean = this != null && count > mostFor(width)

/**
 * [points], which go on along a plot [width] pixels wide, thinned as this decimation says where they are more than
 * it lets be: four to a column of pixels at the most, or as many as the plot has columns. Fewer are left as they
 * are, and so are all of them where the chart has no decimation.
 *
 * @param at where a point stands.
 */
internal fun <T> ChartDecimation?.thin(
    points: List<T>,
    width: Float,
    at: (T) -> Offset
): List<T> {
    if (this == null) return points
    val most = mostFor(width)
    return when (algorithm) {
        ChartDecimationAlgorithm.MinMax -> thinned(points, most, at)

        ChartDecimationAlgorithm.Lttb ->
            if (points.size <= most) points else largestTriangles(points, width.toInt(), at)
    }
}

/** The most points a line may have in view on a plot [width] pixels wide before this decimation thins it. */
private fun ChartDecimation.mostFor(width: Float): Int = threshold ?: (width * DENSE).toInt()

/**
 * [samples] of [points], three at the least: the first and the last, and between them one of each of as many even
 * shares of the rest, the one that makes the largest triangle with the point kept before it and the middle of the
 * next share (Largest-Triangle-Three-Buckets). Where there are no more points than that, all of them.
 *
 * @param at where a point stands.
 */
internal fun <T> largestTriangles(
    points: List<T>,
    samples: Int,
    at: (T) -> Offset
): List<T> {
    val keep = samples.coerceAtLeast(FEWEST_KEPT)
    if (points.size <= keep) return points
    // Where each share of the points between the first and the last starts: whole numbers, so that the last share
    // ends where the last point is.
    val between = points.size - 2L
    val shares = keep - 2L
    val startOf = { share: Int -> (share * between / shares).toInt() + 1 }
    val kept = ArrayList<T>(keep)
    kept += points.first()
    var last = 0
    for (share in 0 until keep - 2) {
        val next = middleOf(points, startOf(share + 1) until minOf(startOf(share + 2), points.size), at)
        last = widestFrom(points, startOf(share) until startOf(share + 1), at(points[last]), next, at)
        kept += points[last]
    }
    kept += points.last()
    return kept
}

/** The middle of the points of [points] at [indices]: where the last of them is, where there are none. */
private fun <T> middleOf(
    points: List<T>,
    indices: IntRange,
    at: (T) -> Offset
): Offset {
    if (indices.isEmpty()) return at(points.last())
    var x = 0f
    var y = 0f
    indices.forEach { index ->
        val point = at(points[index])
        x += point.x
        y += point.y
    }
    return Offset(x / indices.count(), y / indices.count())
}

/**
 * Which of the points of [points] at [indices] makes the largest triangle with [before] and [after]: of two that
 * make as large a one, the first.
 */
private fun <T> widestFrom(
    points: List<T>,
    indices: IntRange,
    before: Offset,
    after: Offset,
    at: (T) -> Offset
): Int = indices.maxByOrNull { index ->
    val point = at(points[index])
    // Twice the triangle's area: what the two sides from `before` span.
    abs((before.x - after.x) * (point.y - before.y) - (before.x - point.x) * (after.y - before.y))
} ?: indices.first

/** The fewest points a line is thinned to: its two ends and one between them. */
private const val FEWEST_KEPT = 3
