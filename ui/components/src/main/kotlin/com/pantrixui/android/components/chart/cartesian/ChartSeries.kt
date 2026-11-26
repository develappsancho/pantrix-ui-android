package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartFill
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartMissing
import com.pantrixui.android.components.chart.common.ChartPattern

/**
 * One run of values in a [PantrixChart]: what is drawn for it, and the rows it is read from.
 *
 * A series carries its own rows. Two series of one chart may be read from one list or from two, and need not stand
 * at the same places: the chart sets out every place any of them names, in the order they are first named, and a
 * series has no value where it names none.
 *
 * The kinds of series are the kinds of mark a chart draws: a [LineSeries], which is an area too where it is filled,
 * a [BarSeries], a [RangeSeries] of two values at a place, a [WaterfallSeries] of steps, and a [CandlestickSeries]
 * of four values at a place. Kinds mix in one chart.
 */
@Immutable
public sealed class ChartSeries {
    /**
     * What tells the series from the others of its chart, and stays the same while its values change: what the
     * legend keeps a hidden series by, what a selection names, and what an event reports. Written as a test tag's
     * key is, in small letters and digits.
     */
    public abstract val key: String

    /** What the series is called: in the legend, in the tooltip and to a screen reader. */
    public abstract val name: String

    /**
     * The colour the series is drawn in. Left out, it is the theme's chart colour for its place among the series of
     * the chart: the first of them for the first.
     */
    public abstract val color: Color

    /**
     * What the series is stacked with. The series of a chart that name the same stack stand on one another at each
     * place, in the order they are given: the first on nought, and each of the others on the one before it. A value
     * under nought goes down from nought, under the others of its stack that do. Null, a series stands on nought by
     * itself. A stack is of the series of one axis: two that name the same stack and are read by different axes
     * stand apart.
     */
    public abstract val stack: String?

    /**
     * Which of the chart's axes of values the series is read by. A series on the second is set out by a scale of
     * its own, written at the chart's other side: for values of another kind than the first axis', or of another
     * size, a share beside an amount.
     */
    public abstract val axis: ChartYAxis

    /** The series' values written at its marks, where it is given any: none where this is null. */
    public abstract val labels: ChartDataLabels?

    /** The series as it is read from its rows: where each point stands, and its value where it has one. */
    internal abstract fun points(): List<SeriesPoint>
}

/** What a series stands on others with: its stack, of the axis it is read by. Null for a series by itself. */
internal val ChartSeries.pile: Pair<ChartYAxis, String>? get() = stack?.let { axis to it }

/**
 * A point of a series: where it stands, and its value, or null where the row has none.
 *
 * @property from Where the value's mark starts, for a series whose marks start where its rows say: the lower value
 *   of a range, the opening of a candle.
 * @property total Whether the row is a total of a waterfall.
 * @property high The highest a candle reached.
 * @property low The lowest it reached.
 * @property color The colour of the point's own mark, a candle's, or unspecified for the colour its series gives.
 */
internal class SeriesPoint(
    val x: Any,
    val value: Double?,
    val from: Double? = null,
    val total: Boolean = false,
    val high: Double? = null,
    val low: Double? = null,
    val color: Color = Color.Unspecified
)

/** The points [data] gives: each row where [x] puts it, with the value [y] reads, or none where that is no number. */
private fun <T> pointsOf(
    data: List<T>,
    x: (T) -> Any,
    y: (T) -> Number?
): List<SeriesPoint> = data.map { row -> SeriesPoint(x(row), y(row)?.toDouble()?.takeIf(Double::isFinite)) }

/**
 * A series drawn as a line through its points, and as an area where the room under the line is filled.
 *
 * ```
 * LineSeries("visits", "Visits", days, x = { it.day }, y = { it.visits })
 * ```
 *
 * [x] says where a row stands along the chart: a name, a day, anything that is equal to itself, as a category; the
 * chart writes it with its axis' `label`, and as it writes itself where that is left out. Where every row of the
 * chart gives a moment, a `kotlin.time.Instant`, the places are set out by time: see [ChartTime]. [y] is the row's
 * value, and null where it has none: what the line does there is [missing]'s to say. A value that is no number, or
 * has no
 * end, is taken as none.
 *
 * Two series are the same series where everything they were built from is the same, the two functions among them:
 * a chart whose caller builds its series anew each time is not drawn anew for it.
 *
 * @param T what a row is.
 * @property data The rows, in the order the line goes through them.
 * @property x Where a row stands along the chart.
 * @property y A row's value, or null where it has none.
 * @property curve How the line goes from a point to the next.
 * @property fill What the room between the line and nought is filled with: nothing, for a line.
 * @property marker What marks each point. A point with none before it and none after is always marked: a line
 *   through one point has nothing to show. Where the chart's patterns are on (`ChartStyle.patterns`), a line that
 *   marks its points with none has a mark in turn from the fourth line of its chart on.
 * @property dash Whether the line is drawn whole, in dashes or in dots: a way to tell a series by more than its
 *   colour, and what a forecast or a target is told from what was measured by. Null, it is drawn whole, and where the
 *   chart's patterns are on, whole, dashed or dotted by its place among the chart's series.
 * @property missing What the line does where a row has no value.
 * @property stack What the series is stacked with: the lines of a stack go through the sums of its values, and
 *   where they are filled, each is filled down to the line it stands on.
 * @property axis Which of the chart's axes of values the series is read by.
 * @property labels The series' values written over its points. Null writes none.
 * @property pattern The texture the room between the line and nought is filled with besides its colour, where it is
 *   filled. Null, none, and where the chart's patterns are on, its turn by its place among the chart's series.
 */
@Immutable
@Suppress("LongParameterList") // One series in one call: all but its key, its name and its rows are options.
public class LineSeries<T>(
    override val key: String,
    override val name: String,
    public val data: List<T>,
    public val x: (T) -> Any,
    public val y: (T) -> Number?,
    override val color: Color = Color.Unspecified,
    public val curve: ChartCurve = ChartCurve.Linear,
    public val fill: ChartFill = ChartFill.None,
    public val marker: ChartMarker = ChartMarker.None,
    public val dash: ChartDash? = null,
    public val missing: ChartMissing = ChartMissing.Gap,
    override val stack: String? = null,
    override val axis: ChartYAxis = ChartYAxis.First,
    override val labels: ChartDataLabels? = null,
    public val pattern: ChartPattern? = null
) : ChartSeries() {
    override fun points(): List<SeriesPoint> = pointsOf(data, x, y)

    /** Everything a series is: two that agree in all of it are one series. */
    private val all: List<Any?>
        get() = listOf(key, name, data, x, y, color, curve, fill, marker, dash, missing, stack, axis, labels, pattern)

    override fun equals(other: Any?): Boolean = this === other || (other is LineSeries<*> && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "LineSeries(key=$key, name=$name, points=${data.size})"
}

/**
 * A series drawn as a bar at each of its places, from nought to its value.
 *
 * ```
 * BarSeries("revenue", "Revenue", months, x = { it.name }, y = { it.revenue })
 * ```
 *
 * The bars of a chart's series stand side by side at a place, each in its series' colour, and the series that name
 * the same [stack] share one bar there, each on top of the one before it. A bar goes up from nought for a value
 * over it and down for one under it; a row with no value has no bar.
 *
 * A chart that has bars gives each place a band of its width, and a line of the same chart goes through the middles
 * of the bands. Its axis of values starts at nought unless the axis says otherwise: a bar's length is read as an
 * amount, and a bar cut off above nought shows less than there is.
 *
 * A series [behind] the others takes no bar of its own at a place: its bar is as wide as all of the place's bars
 * side by side, and is drawn before every series that is not behind, the volume of a day under its candle. Of two
 * series behind, the one given later is drawn over the other.
 *
 * Two series are the same series where everything they were built from is the same, the two functions among them.
 *
 * @param T what a row is.
 * @property data The rows.
 * @property x Where a row stands along the chart: a name, a day, anything that is equal to itself.
 * @property y A row's value, or null where it has none.
 * @property behind Whether the series' bars stand behind those of the other series, as wide as all of them, rather
 *   than beside them. A series behind is in no [stack].
 * @property axis Which of the chart's axes of values the series is read by.
 * @property labels The series' values written at the ends of its bars, and inside the bars of a stack. Null writes
 *   none.
 * @property pattern The texture the bars are drawn with besides their colour. Null, none, and where the chart's
 *   patterns are on (`ChartStyle.patterns`), its turn by its place among the chart's series.
 */
@Immutable
@Suppress("LongParameterList") // One series in one call: all but its key, its name and its rows are options.
public class BarSeries<T>(
    override val key: String,
    override val name: String,
    public val data: List<T>,
    public val x: (T) -> Any,
    public val y: (T) -> Number?,
    override val color: Color = Color.Unspecified,
    override val stack: String? = null,
    public val behind: Boolean = false,
    override val axis: ChartYAxis = ChartYAxis.First,
    override val labels: ChartDataLabels? = null,
    public val pattern: ChartPattern? = null
) : ChartSeries() {
    init {
        require(!behind || stack == null) { "A series of bars behind the others stands in no stack: $key in $stack" }
    }

    override fun points(): List<SeriesPoint> = pointsOf(data, x, y)

    /** Everything a series is: two that agree in all of it are one series. */
    private val all: List<Any?> get() = listOf(key, name, data, x, y, color, stack, behind, axis, labels, pattern)

    override fun equals(other: Any?): Boolean = this === other || (other is BarSeries<*> && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "BarSeries(key=$key, name=$name, points=${data.size})"
}
