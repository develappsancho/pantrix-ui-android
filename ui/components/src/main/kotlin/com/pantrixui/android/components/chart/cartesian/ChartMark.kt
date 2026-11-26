package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.components.chart.common.ChartDash

/**
 * Something a [PantrixChart] draws in its plot besides its series, for them to be read by: a line at a value or at
 * a place, a band between two.
 *
 * ```
 * PantrixChart(
 *     series = series,
 *     marks = listOf(
 *         ChartReferenceLine(y = 500, label = "Target"),
 *         ChartReferenceBand(x1 = "Jun", x2 = "Aug", label = "Summer")
 *     )
 * )
 * ```
 *
 * A mark at a value is drawn against the axis of values it names, and that axis goes far enough to show it. A mark
 * at a place that no series of the chart names is not drawn. A mark that has a label is said to a screen reader
 * after the chart's description, with the value or the place it stands at.
 *
 * In a chart whose places are moments, each a `kotlin.time.Instant`, a mark at a place stands at any moment,
 * whether a row names it or not, and a band goes from a moment to another: the hour of a release, the days of a
 * holiday. The axis of time goes as far as a mark that stands before the rows or after them, as an axis of values
 * goes as far as a mark at a value; one whose places stand at even steps (`ChartTime.gapless`) does not, and a mark
 * past its rows is not drawn. On a numeric axis of places (`ChartAxis.numeric`) a mark stands at any number in the
 * same way.
 *
 * A scatter chart draws them too. Both of its axes are of values: a mark at a place stands there at a value of the
 * axis along the chart, a number, and that axis goes far enough to show it.
 */
@Immutable
public sealed class ChartMark {
    /** What is written at the mark, and said of it to a screen reader. Left out, the mark has no words. */
    public abstract val label: String?

    /** The colour the mark is drawn in. Left out, it is the colour the axes are written in. */
    public abstract val color: Color

    /** Which of the chart's axes of values the mark's values are read by. A mark at a place has no use for it. */
    public abstract val axis: ChartYAxis

    /** Where the label is written along the mark. */
    public abstract val labelPosition: ChartMarkLabelPosition

    /**
     * Whether the mark is drawn over the series, and not behind them. Its label is written over the series either
     * way, on a plate of the tooltip's colour: so that it reads on a bar and over a line.
     */
    public abstract val inFront: Boolean

    /** The values the mark stands at, which its axis takes in. None for a mark at a place. */
    internal abstract val levels: List<Double>

    /** The places the mark stands at, which an axis of moments or numbers takes in. None for a mark at a value. */
    internal abstract val places: List<Any>
}

/**
 * A line through the plot: across it at the value [y], or up it at the place [x], one of the two.
 *
 * ```
 * ChartReferenceLine(y = 500, label = "Target")
 * ChartReferenceLine(x = "Mar", label = "Launch", dash = ChartDash.Dotted)
 * ```
 *
 * It is drawn over the series unless it says otherwise, as wide as the style's `markLineWidth`. Its label is written
 * over a line across the plot, or under it where it is too near the plot's top, and beside a line up the plot; at
 * its end unless it says otherwise: at the side lines end at, and at the top of a line up the plot.
 *
 * Two are the same line where everything they were built from is the same.
 *
 * @property y The value the line stands at.
 * @property x The place the line stands at: what a series' `x` gives for that place.
 * @property dash Whether the line is drawn whole, in dashes or in dots.
 */
@Immutable
public class ChartReferenceLine(
    public val y: Number? = null,
    public val x: Any? = null,
    override val label: String? = null,
    override val color: Color = Color.Unspecified,
    public val dash: ChartDash = ChartDash.Dashed,
    override val axis: ChartYAxis = ChartYAxis.First,
    override val labelPosition: ChartMarkLabelPosition = ChartMarkLabelPosition.End,
    override val inFront: Boolean = true
) : ChartMark() {
    init {
        require((x == null) != (y == null)) { "A reference line stands at a value or at a place, one of them: $y, $x" }
        require(y == null || y.toDouble().isFinite()) { "A reference line stands at a number: $y" }
    }

    override val levels: List<Double> get() = listOfNotNull(y?.toDouble())

    override val places: List<Any> get() = listOfNotNull(x)

    /** Everything a line is: two that agree in all of it are one line. */
    private val all: List<Any?> get() = listOf(y?.toDouble(), x, label, color, dash, axis, labelPosition, inFront)

    override fun equals(other: Any?): Boolean = this === other || (other is ChartReferenceLine && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "ChartReferenceLine(y=$y, x=$x, label=$label)"
}

/**
 * A band of the plot, shaded: across it between the values [y1] and [y2], or up it between the places [x1] and
 * [x2], one of the two.
 *
 * ```
 * ChartReferenceBand(y1 = 300, y2 = 450, label = "Usual")
 * ChartReferenceBand(x1 = "Jun", x2 = "Aug", label = "Summer")
 * ChartReferenceBand(y1 = 900, label = "Too many")
 * ```
 *
 * A band with one end goes from it to the end of the axis: [y1] alone up to the axis' top and [y2] alone from its
 * foot, [x1] alone on to the last place and [x2] alone from the first. Between two places of a chart with bars it
 * takes in the bars of both.
 *
 * It is drawn behind the series unless it says otherwise, in a tint of its colour, as much of it as the style's
 * `markBandAlpha` says. Its label is written inside it at its top: in its corner at the side lines start at unless
 * it says otherwise.
 *
 * Two are the same band where everything they were built from is the same.
 *
 * @property y1 The value the band starts at.
 * @property y2 The value it ends at.
 * @property x1 The place the band starts at: what a series' `x` gives for that place.
 * @property x2 The place it ends at.
 */
@Immutable
@Suppress("LongParameterList") // Its two values or its two places, its words, its colour, its axis and its place.
public class ChartReferenceBand(
    public val y1: Number? = null,
    public val y2: Number? = null,
    public val x1: Any? = null,
    public val x2: Any? = null,
    override val label: String? = null,
    override val color: Color = Color.Unspecified,
    override val axis: ChartYAxis = ChartYAxis.First,
    override val labelPosition: ChartMarkLabelPosition = ChartMarkLabelPosition.Start,
    override val inFront: Boolean = false
) : ChartMark() {
    init {
        val places = x1 != null || x2 != null
        val values = y1 != null || y2 != null
        require(places != values) { "A reference band goes between values or between places, one of them: $this" }
        require(levels.all(Double::isFinite)) { "A reference band ends at a number: $y1, $y2" }
    }

    override val levels: List<Double> get() = listOfNotNull(y1?.toDouble(), y2?.toDouble())

    override val places: List<Any> get() = listOfNotNull(x1, x2)

    /** Everything a band is: two that agree in all of it are one band. */
    private val all: List<Any?>
        get() = listOf(y1?.toDouble(), y2?.toDouble(), x1, x2, label, color, axis, labelPosition, inFront)

    override fun equals(other: Any?): Boolean = this === other || (other is ChartReferenceBand && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "ChartReferenceBand(y1=$y1, y2=$y2, x1=$x1, x2=$x2, label=$label)"
}
