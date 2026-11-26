package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartPattern

/** What a [RangeSeries] draws between the two values it has at a place. */
public enum class RangeKind {
    /** A band from place to place, between the line through the lower values and the line through the higher. */
    Area,

    /** A bar at each place, from its lower value to its higher: a bar that stands on no axis. */
    Bar
}

/**
 * A series of two values at each place, drawn as what lies between them: the least and the most of a day, the
 * bounds a forecast is trusted within, the hours a shift starts and ends at.
 *
 * ```
 * RangeSeries("temperature", "Temperature", days, x = { it.name }, low = { it.coldest }, high = { it.warmest })
 * ```
 *
 * As an [Area][RangeKind.Area] it is a band between two lines, tinted in the series' colour; as a
 * [Bar][RangeKind.Bar] a bar at each place that starts at the one value and ends at the other, round at both of its
 * ends. A line over a band, a forecast within its bounds, is a [LineSeries] given after it in the same chart. A band
 * is drawn as its [lines], [dash], [marker] and [fillAlpha] say; a bar reads none of them. Both are drawn with the
 * texture [pattern] says.
 *
 * Nothing of a range stands on nought, so its axis does not take nought in for it, and a range does not stack: its
 * [stack] is always null. A row that has no [low] or no [high] has neither: the band stops before it and starts
 * again after it. Which of the two is the greater does not matter to what is drawn.
 *
 * The tooltip and a screen reader are given both values with a dash between them, and a press is handed the higher
 * as the point's `value` and the lower as its `from`.
 *
 * Two series are the same series where everything they were built from is the same, the three functions among them.
 *
 * @param T what a row is.
 * @property data The rows.
 * @property x Where a row stands along the chart: a name, a day, anything that is equal to itself.
 * @property low A row's lower value, or null where it has none.
 * @property high A row's higher value, or null where it has none.
 * @property kind Whether the range is a band from place to place or a bar at each place.
 * @property curve How the two lines of a band go from a point to the next. A bar has no line.
 * @property lines Whether the two lines of a band are drawn, or the tint between them alone.
 * @property dash Whether the two lines are drawn whole, in dashes or in dots. Null, whole, and where the chart's
 *   patterns are on (`ChartStyle.patterns`), as its turn among the chart's series says.
 * @property marker The mark drawn on each point of the two lines, where they are drawn or not. None by default.
 * @property fillAlpha How much of the series' colour the tint between the lines has: from none, a band of its lines
 *   alone, to all of it. Left out, about a sixth, as a filled line's tint.
 * @property axis Which of the chart's axes of values the series is read by.
 * @property labels The two values written at the range's ends: the higher over it and the lower under it. Null
 *   writes none.
 * @property pattern The texture the band or the bars are drawn with besides their colour. Null, none, and where the
 *   chart's patterns are on, its turn by its place among the chart's series.
 */
@Immutable
@Suppress("LongParameterList") // One series in one call: all but its key, its name and its rows are options.
public class RangeSeries<T>(
    override val key: String,
    override val name: String,
    public val data: List<T>,
    public val x: (T) -> Any,
    public val low: (T) -> Number?,
    public val high: (T) -> Number?,
    override val color: Color = Color.Unspecified,
    public val kind: RangeKind = RangeKind.Area,
    public val curve: ChartCurve = ChartCurve.Linear,
    public val lines: Boolean = true,
    public val dash: ChartDash? = null,
    public val marker: ChartMarker = ChartMarker.None,
    public val fillAlpha: Float = FILL_TINT,
    override val axis: ChartYAxis = ChartYAxis.First,
    override val labels: ChartDataLabels? = null,
    public val pattern: ChartPattern? = null
) : ChartSeries() {
    init {
        require(fillAlpha in 0f..1f) { "A band's tint is a share of its colour, from none to all of it: $fillAlpha" }
    }

    /** A range stands on nothing, and nothing stands on it. */
    override val stack: String? get() = null

    override fun points(): List<SeriesPoint> = data.map { row ->
        val from = low(row)?.toDouble()?.takeIf(Double::isFinite)
        val to = high(row)?.toDouble()?.takeIf(Double::isFinite)
        // A range of one value is no range: the row has both, or it has none.
        SeriesPoint(x(row), to.takeIf { from != null }, from.takeIf { to != null })
    }

    /** Everything a series is: two that agree in all of it are one series. */
    private val all: List<Any?>
        get() = listOf(
            key,
            name,
            data,
            x,
            low,
            high,
            color,
            kind,
            curve,
            lines,
            dash,
            marker,
            fillAlpha,
            axis,
            labels,
            pattern
        )

    override fun equals(other: Any?): Boolean = this === other || (other is RangeSeries<*> && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "RangeSeries(key=$key, name=$name, points=${data.size})"
}
