package com.pantrixui.android.components.chart.cartesian

/**
 * Where a [ChartMark]'s label is written along it.
 *
 * Along a line across the plot, and along any band, it goes as lines go: from the side lines start at to the side
 * they end at. Along a line up the plot it goes as values go, from the line's foot to its top.
 */
public enum class ChartMarkLabelPosition {
    /** At the side lines start at, or at the foot of a line up the plot. */
    Start,

    /** Half-way along. */
    Center,

    /** At the side lines end at, or at the top of a line up the plot. */
    End
}
