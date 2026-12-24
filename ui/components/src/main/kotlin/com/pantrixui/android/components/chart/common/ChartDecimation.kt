package com.pantrixui.android.components.chart.common

import androidx.compose.runtime.Immutable

/** How a line with more points in view than its plot has room for is drawn through fewer of them. */
public enum class ChartDecimationAlgorithm {
    /**
     * Of the points that stand in one column of the plot's pixels, the first, the highest, the lowest and the last:
     * the line covers every pixel the whole line would, its peaks and its dips among them.
     */
    MinMax,

    /**
     * As many points as the plot is pixels wide, each the one of its share of the points that makes the largest
     * triangle with the point kept before it and the share after it (Largest-Triangle-Three-Buckets, Steinarsson,
     * 2013): the line keeps its shape with a point to a pixel, though a peak between two kept points is cut off.
     */
    Lttb
}

/**
 * What a chart does with a line, or with the band of a range, that has more points in view than it can draw apart:
 * given to a chart as its `decimation`, it draws the line, or both lines of the band, through some of them, straight
 * from one to the next, and the points have no marks. A chart given none draws every point, as many as there are.
 *
 * ```
 * PantrixLineChart(data = readings, x = { it.time }, values = levels, decimation = ChartDecimation(threshold = 2000))
 * ```
 *
 * @property threshold How many places of a line may be in view before it is thinned. Left out, twice as many as
 *   the plot is pixels wide.
 * @property algorithm Which of the points are kept.
 */
@Immutable
public class ChartDecimation(
    public val threshold: Int? = null,
    public val algorithm: ChartDecimationAlgorithm = ChartDecimationAlgorithm.MinMax
) {
    init {
        require(threshold == null || threshold >= 0) { "A line is thinned past a count of its points: $threshold" }
    }

    override fun equals(other: Any?): Boolean = this === other ||
        (other is ChartDecimation && threshold == other.threshold && algorithm == other.algorithm)

    override fun hashCode(): Int = listOf(threshold, algorithm).hashCode()

    override fun toString(): String = "ChartDecimation(threshold=$threshold, algorithm=$algorithm)"
}
