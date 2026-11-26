package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.components.chart.common.ChartDataLabels

/**
 * A series whose values are steps: each bar starts where the one before it ended, so that the chart shows how an
 * amount comes about, what was added to it and what was taken from it on the way.
 *
 * ```
 * WaterfallSeries("cash", "Cash", moves, x = { it.name }, y = { it.amount }, total = { it.isTotal })
 * ```
 *
 * A row's value is what the row adds, and under nought what it takes away. The steps are counted along the chart's
 * places, in their order. A step that adds is drawn in the chart's `rising` colour and one that takes away in its
 * `falling` colour, which a chart's `colors` say; a thin line leads from the end of each bar to where the next
 * begins.
 *
 * **Totals.** A row that [total] says is a total stands on nought and shows what the steps before it come to: its
 * own value is not asked for. A total that does have a value is where the count starts again: an opening amount
 * before the first step, or a count taken up again from a known figure. Totals are drawn in the series' own
 * [color].
 *
 * A row with no value is a step of nothing, and has no bar. A waterfall does not stack, and its axis takes nought
 * in: its totals stand on it.
 *
 * In the tooltip and to a screen reader a step is what it adds, with its sign, and a total what it comes to. A
 * press is handed the step as the point's `value` and the level it starts from as its `from`: what the count has
 * come to after it is the two together.
 *
 * Two series are the same series where everything they were built from is the same, the three functions among them.
 *
 * @param T what a row is.
 * @property data The rows, in the order their steps are counted.
 * @property x Where a row stands along the chart: a name, a day, anything that is equal to itself.
 * @property y What a row adds, under nought what it takes away, or null where it has no value. For a total, the
 *   amount the count starts again from, or null for what the steps before it come to.
 * @property total Whether a row is a total. Null, the series has none.
 * @property connectors Whether a line leads from the end of each bar to the next.
 * @property axis Which of the chart's axes of values the series is read by.
 * @property labels What each bar stands for written at its end: a step with its sign, a total as it is. Null writes
 *   none.
 */
@Immutable
@Suppress("LongParameterList") // One series in one call: all but its key, its name and its rows are options.
public class WaterfallSeries<T>(
    override val key: String,
    override val name: String,
    public val data: List<T>,
    public val x: (T) -> Any,
    public val y: (T) -> Number?,
    public val total: ((T) -> Boolean)? = null,
    override val color: Color = Color.Unspecified,
    public val connectors: Boolean = true,
    override val axis: ChartYAxis = ChartYAxis.First,
    override val labels: ChartDataLabels? = null
) : ChartSeries() {
    /** The steps of a waterfall stand on one another along the chart, and on nothing at a place. */
    override val stack: String? get() = null

    override fun points(): List<SeriesPoint> = data.map { row ->
        SeriesPoint(x(row), y(row)?.toDouble()?.takeIf(Double::isFinite), total = total?.invoke(row) == true)
    }

    /** Everything a series is: two that agree in all of it are one series. */
    private val all: List<Any?> get() = listOf(key, name, data, x, y, total, color, connectors, axis, labels)

    override fun equals(other: Any?): Boolean = this === other || (other is WaterfallSeries<*> && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "WaterfallSeries(key=$key, name=$name, points=${data.size})"
}

/** What a place of a waterfall is. */
internal enum class Tally {
    /** A step: it starts where the count stands, and takes the count on by its value. */
    Step,

    /** A total with no value of its own: it stands on nought and shows what the count has come to. */
    Sum,

    /** A total with a value of its own: it stands on nought, and the count goes on from its value. */
    Reset
}

/**
 * What each place of a waterfall is, given its [values] and the places that are [totals]. A total with no value of
 * its own is given what the steps before it come to, in [values] itself: from then on the place has a value, as
 * every place with a bar has.
 */
internal fun tallied(
    values: MutableList<Double?>,
    totals: Set<Int>
): List<Tally> {
    var count = 0.0
    return values.indices.map { index ->
        val value = values[index]
        when {
            index !in totals -> Tally.Step.also { count += value ?: 0.0 }
            value != null -> Tally.Reset.also { count = value }
            else -> Tally.Sum.also { values[index] = count }
        }
    }
}
