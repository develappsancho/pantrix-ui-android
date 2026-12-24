package com.pantrixui.android.components.chart.common

import androidx.compose.runtime.Immutable

/**
 * The values of a series written in the chart, each at its mark: over a point of a line, at the end of a bar, and
 * inside a bar of a stack, in the one of black and white that reads better on the bar's colour.
 *
 * ```
 * BarSeries("revenue", "Revenue", months, x = { it.name }, y = { it.revenue }, labels = ChartDataLabels())
 * BarSeries("online", "Online", months, x = { it.name }, y = { it.online }, stack = "sales",
 *     labels = ChartDataLabels(position = ChartDataLabelPosition.InsideEnd, total = true))
 * ```
 *
 * A value has its label where the label has room. Placed by itself, one that would stand on another, or reach out of
 * the chart, is written under its point instead, or inside the end of its bar; where it has no room there either it
 * is left out, as is one that a bar is too small to hold. Placed where its [position] says, it has no other place.
 * The tooltip and the screen reader still have the value. A chart of more than two hundred places writes none. Which
 * of two labels that would stand on each other is the one written is its [priority]'s to say.
 *
 * A line the chart draws to read the values by, through a label, is covered where the label is: the label is
 * written on a plate, of the tooltip's colour past a bar and of the bar's colour inside it.
 *
 * Its [position], its [total] and its [priority] are of a chart with axes: a pie and a heatmap write their labels
 * where they do.
 *
 * Two are the same where they write a value the same way, at the same place.
 *
 * @property format How a value is written. Left out, it is written as the axis the series is read by writes its
 *   values, and where that says nothing in the theme's language, short from ten thousand on. In a stack that stands
 *   as shares, it is given a value's share, and left out the share is written as a share of a hundred.
 * @property position Where on its bar a value is written. A point of a line has its label over it, or under it where
 *   it has no room over it, whatever this says.
 * @property total Whether what a stack of the series comes to at each place is written past its end: over the stack
 *   where it comes to nought or more, and under it where it comes to less. It is written as [format] says, but in a
 *   stack that stands as shares in the theme's language, for it is no share. One series of the stack asking for it
 *   is enough.
 * @property priority Which of the series' values has its label first where two would stand on each other: the one
 *   that comes first in the chart, unless it says the largest or the latest. What a stack comes to is written before
 *   the values of any series.
 */
@Immutable
public class ChartDataLabels(
    public val format: ((Double) -> String)? = null,
    public val position: ChartDataLabelPosition = ChartDataLabelPosition.Auto,
    public val total: Boolean = false,
    public val priority: ChartDataLabelPriority = ChartDataLabelPriority.InOrder
) {
    /** Everything a label is: two that agree in all of it write the same. */
    private val all: List<Any?> get() = listOf(format, position, total, priority)

    override fun equals(other: Any?): Boolean = this === other || (other is ChartDataLabels && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String =
        "ChartDataLabels(own=${format != null}, position=$position, total=$total, priority=$priority)"
}

/**
 * Which values of a series have their labels first where a chart has no room for all of them: what is written first
 * keeps its place, and what would stand on it goes elsewhere or is left out.
 *
 * The series of a chart that ask for the largest are written together, whichever of them a value is of, then those
 * that ask for the latest, and after them the series that ask for neither, one after another as they are given.
 */
public enum class ChartDataLabelPriority {
    /** The values as they come: series by series, and in each from its first place to its last. */
    InOrder,

    /**
     * The value furthest from nought first: what a chart is read for where its peaks matter. Of two series that are
     * read by different axes, the one that goes further along its own axis.
     */
    Largest,

    /** The value at the last place first: what a chart is read for where the present matters. */
    Latest
}

/**
 * Where on its bar a value's label is written. Along a bar, the end is where its value is, and the start where the
 * bar stands: on nought, on the bar of its stack before it, at the lower value of a range.
 */
public enum class ChartDataLabelPosition {
    /**
     * Where it has room: past the end of a bar that stands by itself, or inside that end where it has none there;
     * in the middle of a bar of a stack.
     */
    Auto,

    /**
     * Past the end of the bar. In a stack, where the bar of the next value stands, it is written inside the end of
     * its own bar instead.
     */
    Outside,

    /** Inside the bar, at its end. */
    InsideEnd,

    /** In the middle of the bar. */
    Center,

    /** Inside the bar, at its start. */
    InsideStart
}
