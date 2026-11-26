package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartPattern

/**
 * One value of the rows a chart is read from, as a series of it: for the charts that take their rows once and name
 * each series by what it reads from a row.
 *
 * ```
 * ChartValue("desktop", "Desktop") { it.desktop }
 * ```
 *
 * @param T what a row is.
 * @property key What tells the series from the others of its chart, and stays the same while its values change.
 * @property name What the series is called: in the legend, in the tooltip and to a screen reader.
 * @property color The colour the series is drawn in. Left out, it is the theme's chart colour for its place among
 *   the chart's series.
 * @property dash Whether its line is drawn whole, in dashes or in dots. A bar has no line. Null, whole, and where the
 *   chart's patterns are on (`ChartStyle.patterns`), as its turn among the chart's series says.
 * @property marker What marks each of its points. A bar has none.
 * @property axis Which of the chart's axes of values the series is read by: the second, at the chart's other side,
 *   for a value of another kind than the first's, a share beside an amount.
 * @property pattern The texture its bars, or the room under its line where that is filled, are drawn with besides
 *   its colour. Null, none, and where the chart's patterns are on, its turn among the chart's series.
 * @property y A row's value, or null where it has none.
 */
@Immutable
public class ChartValue<T>(
    public val key: String,
    public val name: String,
    public val color: Color = Color.Unspecified,
    public val dash: ChartDash? = null,
    public val marker: ChartMarker = ChartMarker.None,
    public val axis: ChartYAxis = ChartYAxis.First,
    public val pattern: ChartPattern? = null,
    public val y: (T) -> Number?
) {
    /** Everything a value is: two that agree in all of it are one value. */
    private val all: List<Any?> get() = listOf(key, name, color, dash, marker, axis, pattern, y)

    override fun equals(other: Any?): Boolean = this === other || (other is ChartValue<*> && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "ChartValue(key=$key, name=$name)"
}
