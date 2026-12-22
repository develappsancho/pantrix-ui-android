package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight

/** Which of a chart's axes of values a series, or a mark at a value, is read by. */
public enum class ChartYAxis {
    /** The chart's axis of values, written where lines start: its `yAxis`. */
    First,

    /** The chart's second axis of values, written at its other side: its `secondYAxis`. */
    Second
}

/**
 * An axis of a [PantrixChart]: what is written along it, the lines drawn from it, and, for an axis of values, how far
 * it goes.
 *
 * A chart has an axis along which its series stand, the places their rows name, and an axis of the values they have
 * there; a chart whose series are of two kinds of value, an amount and a share of it, has a second axis of values at
 * its other side. Each takes what applies to it and leaves the rest: the places have no least and no most, the
 * values no [label].
 *
 * ```
 * val strings = PantrixTheme.strings
 * PantrixChart(series = series, yAxis = ChartAxis(title = "Visits", format = { strings.compact(it) }))
 * ```
 *
 * `null` in the place of an axis draws nothing of it: no labels, no line, no grid. The series are set out by it all
 * the same.
 *
 * @property title What the axis measures, written beside it: under the places, and turned along the side of the
 *   values. None where it is left out.
 * @property labels Whether the places, or the values at the grid's lines, are written. Where the places do not all
 *   have room, every second, or third, is written, and the same ones as the chart's width changes little.
 * @property line Whether a line is drawn along the axis. Left out, the places have one, under them, and the values
 *   have none.
 * @property grid Whether a line is drawn across the chart at each of the axis' marks. Left out, the values have
 *   them and the places do not; a second axis of values has them where the first axis is not drawn, at its own
 *   marks.
 * @property ticks About how many values are marked along an axis of values. They stand at round numbers, and no
 *   nearer each other than that many would: there may be fewer. Nought marks as many as have room. A second axis
 *   of values has its say in it only where it is marked by itself: where it names an end or is given its
 *   [values]. Otherwise its marks stand on the first's lines.
 * @property values The values marked along an axis of values, in the place of round steps: `listOf(0.0, 6.0, 12.0,
 *   18.0, 24.0)` for the hours of a day. Those that lie between the axis' ends are marked; an end that is not named
 *   goes as far as the farthest of them and of the values the axis shows. [ticks] is not read. A second axis of
 *   values that is given its own is marked by itself, and the grid stays the first's. A [numeric] axis of places
 *   marks the places it is given in the same way, those the plot covers, each written as [format] says: a window's
 *   start and now with even steps between, whatever round numbers lie there.
 * @property min The least value the axis shows. Left out, it is a round number under the least of the values, or
 *   nought where [startFromZero] says so. A second axis of values that names an end is marked by itself.
 * @property max The most the axis shows. Left out, it is a round number over the most of the values.
 * @property startFromZero Whether an axis of values starts at nought though every value is far over it, or ends
 *   there though every value is under it. Left out, it does where a series is filled, since the height of a filled
 *   area is read as an amount, and does not for lines alone, whose rise and fall is what is read.
 * @property format How a value of the axis is written: beside the axis, in the tooltip and to a screen reader. Left
 *   out, beside the axis a value is written short from ten thousand on (`12K`), and everywhere else in full, in the
 *   theme's language.
 * @property label How a place is written, given what a series' `x` gave for it: under the chart, as the tooltip's
 *   heading and to a screen reader. Left out, it is written as it writes itself, and a whole number in the theme's
 *   digits. In a chart whose places are moments it says how a place is written in the tooltip and to a screen
 *   reader, and the axis' marks are [time]'s to write.
 * @property time For a chart whose places are moments, every one a `kotlin.time.Instant`: how they are written
 *   and by which clock. Left out, in the theme's language and by the screen's clock (`LocalPantrixClock`). An axis
 *   of values reads none
 *   of it.
 * @property numeric Whether an axis of places whose places are all numbers sets them out by their numbers: in their
 *   order, as far apart as they are, with the axis marked at round numbers, each written as [format] says, as the
 *   places are too where [label] says nothing; and a mark of the chart at any number between them. Left out,
 *   numbers are names like any other, at even steps in the order the rows name them: years, the numbers of the
 *   weeks. An axis of values reads none of it.
 * @property placeLabel How a place is written, given what a series' `x` gave for it, where a place's name is more
 *   than its words: a colour or a weight of its own, and a second line under it. It is read in the place of [label].
 *   Where the names stand side by side under the plot, the second line stands under the first; where they are turned,
 *   or written beside a turned plot, it follows the first on its line. A two-line name is one place: the axis writes
 *   every second, or third, of them as it does of names of one line, by the wider of its lines. The tooltip's heading
 *   and a screen reader say both lines, and nothing of the colour. In a chart whose places are moments or numbers,
 *   the axis' marks are written as they are, and this says how a place is written in the tooltip and to a screen
 *   reader. An axis of values reads none of it.
 */
@Immutable
@Suppress("LongParameterList") // An axis in one call: every part of it is an option.
public class ChartAxis(
    public val title: String? = null,
    public val labels: Boolean = true,
    public val line: Boolean? = null,
    public val grid: Boolean? = null,
    public val ticks: Int = 0,
    public val values: List<Double>? = null,
    public val min: Double? = null,
    public val max: Double? = null,
    public val startFromZero: Boolean? = null,
    public val format: ((Double) -> String)? = null,
    public val label: ((Any) -> String)? = null,
    public val time: ChartTime? = null,
    public val numeric: Boolean = false,
    public val placeLabel: ((Any) -> ChartPlaceLabel)? = null
) {
    init {
        require(ticks >= 0) { "An axis marks no fewer values than none: $ticks" }
        require(min == null || max == null || min < max) { "An axis goes from its least up to its most: $min to $max" }
        require(listOfNotNull(min, max).all(Double::isFinite)) { "An axis ends at a number: $min to $max" }
        require(values == null || (values.isNotEmpty() && values.all(Double::isFinite))) {
            "An axis is marked at one number at the least, and at numbers: $values"
        }
    }

    /** Everything an axis is: two that agree in all of it are one axis. */
    private val all: List<Any?>
        get() = listOf(
            title,
            labels,
            line,
            grid,
            ticks,
            values,
            min,
            max,
            startFromZero,
            format,
            label,
            time,
            numeric,
            placeLabel
        )

    override fun equals(other: Any?): Boolean = this === other || (other is ChartAxis && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "ChartAxis(title=$title, labels=$labels, line=$line, grid=$grid, " +
        "ticks=$ticks, values=$values, min=$min, max=$max, startFromZero=$startFromZero, numeric=$numeric)"
}

/**
 * How one place of a chart's axis of places is written, where its name is more than its words: what a [ChartAxis]'s
 * `placeLabel` gives for each place.
 *
 * ```
 * // A day's number, its weekday under it, and the weekend in the colour of its bars.
 * ChartAxis(
 *     placeLabel = { place ->
 *         val day = place as Day
 *         ChartPlaceLabel(
 *             text = day.number,
 *             secondLine = day.weekday,
 *             color = if (day.weekend) weekendColor else Color.Unspecified
 *         )
 *     }
 * )
 * ```
 *
 * @property text The place's name, as the axis writes it: the line nearest the plot.
 * @property secondLine What is written under the name, in a smaller type: a day's number with the name of its weekday
 *   under it, a month with its year. Null for a name of one line. Where the names are turned, or written beside a
 *   turned plot, it follows the name on its line.
 * @property color What both lines are written in: the axis' own colour unless given, as a design that sets the
 *   weekend's days apart in their bars' colour gives it. A colour that reads on the chart's ground is the caller's
 *   to choose.
 * @property weight How heavy both lines are written: the axis' own weight unless given, as today's place in a week.
 *   The axis makes room for a heavier name.
 */
@Immutable
public class ChartPlaceLabel(
    public val text: String,
    public val secondLine: String? = null,
    public val color: Color = Color.Unspecified,
    public val weight: FontWeight? = null
) {
    override fun equals(other: Any?): Boolean = this === other ||
        (
            other is ChartPlaceLabel && text == other.text && secondLine == other.secondLine && color == other.color &&
                weight == other.weight
        )

    override fun hashCode(): Int = listOf(text, secondLine, color, weight).hashCode()

    override fun toString(): String =
        "ChartPlaceLabel(text=$text, secondLine=$secondLine, color=$color, weight=$weight)"
}
