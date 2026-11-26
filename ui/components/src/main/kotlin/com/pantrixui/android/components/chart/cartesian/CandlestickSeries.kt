package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.components.chart.common.ChartDataLabels

/** How a [CandlestickSeries] draws the four values of a place. */
public enum class CandleKind {
    /** A body from the opening to the close, with a wick through its middle from the lowest to the highest. */
    Candle,

    /**
     * A line from the lowest to the highest, with a tick before it at the opening and one after it at the close: an
     * OHLC bar, which stays apart from its neighbours where candles would crowd.
     */
    Ohlc
}

/**
 * A series of four values at a place: what something opened at there and closed at, and the highest and the lowest
 * it reached between the two, as a price does in a day of trading.
 *
 * ```
 * CandlestickSeries(
 *     key = "price",
 *     name = "Price",
 *     data = days,
 *     x = { it.day },
 *     open = { it.open },
 *     high = { it.high },
 *     low = { it.low },
 *     close = { it.close }
 * )
 * ```
 *
 * A place has a body from its opening to its close, as wide as a bar, and a thin wick through the body's middle
 * from the lowest to the highest. A candle that closes over its opening is drawn in the chart's `rising` colour and
 * one that closes under it in its `falling` colour, which a chart's `colors` say; one that closes where it opened
 * is a line across, in the series' own [color]. A [hollow] series draws the body of a candle that closes over its
 * opening as its outline alone, with the wick outside it, which tells the two ways apart without their colours.
 * [colorOf] gives a candle a colour of its own, a day of news in another, and the way it went to the others. In
 * the legend a series of candles has a sample of two halves, the rising colour and the falling one.
 *
 * A row has all four values or none: where one is missing, or is no number, the place has no candle. The wick
 * reaches at least as far as the body does: a highest under the close is taken for the close.
 *
 * In the tooltip a candle has a row for each of its four values, called by what it is in the theme's language, and
 * a screen reader is told the same. A press is handed the close as the point's `value`, the opening as its `from`,
 * and the two ends of the wick as its `high` and its `low`.
 *
 * A chart that has candles gives each place a band of its width, as a chart with bars does. Its axis of values
 * does not take nought in by itself: what is read is how the values move, not how large they are. The series is of
 * no stack, and writes no values at its marks.
 *
 * Two series are the same series where everything they were built from is the same, the functions among them.
 *
 * @param T what a row is.
 * @property data The rows.
 * @property x Where a row stands along the chart: a moment, a day's name, anything that is equal to itself.
 * @property open What the row opened at.
 * @property high The highest it reached.
 * @property low The lowest it reached.
 * @property close What it closed at.
 * @property color The colour of a candle that closes where it opened, and of the series in a legend. Left out, it
 *   is the theme's chart colour for the series' place among the series of the chart.
 * @property kind Whether a place is drawn as a candle or as an OHLC bar.
 * @property hollow Whether the body of a candle that closes over its opening is its outline alone. An OHLC bar has
 *   no body, and is drawn the same either way.
 * @property colorOf The colour of a row's candle, or `Color.Unspecified` for the colour of the way it went. Null
 *   gives every candle the colour of its way.
 * @property axis Which of the chart's axes of values the series is read by.
 */
@Immutable
@Suppress("LongParameterList") // One series in one call: its key, its name, its rows and the four values of a row.
public class CandlestickSeries<T>(
    override val key: String,
    override val name: String,
    public val data: List<T>,
    public val x: (T) -> Any,
    public val open: (T) -> Number?,
    public val high: (T) -> Number?,
    public val low: (T) -> Number?,
    public val close: (T) -> Number?,
    override val color: Color = Color.Unspecified,
    public val kind: CandleKind = CandleKind.Candle,
    public val hollow: Boolean = false,
    public val colorOf: ((T) -> Color)? = null,
    override val axis: ChartYAxis = ChartYAxis.First
) : ChartSeries() {
    /** A candle stands where its own opening is: it is of no stack. */
    override val stack: String? get() = null

    /** A candle has four values and no one place for a label: none is written. */
    override val labels: ChartDataLabels? get() = null

    override fun points(): List<SeriesPoint> {
        // In the order they are read and kept: the opening first, the close last.
        val readers = listOf(open, high, low, close)
        return data.map { row ->
            val four = readers.mapNotNull { read -> read(row)?.toDouble()?.takeIf(Double::isFinite) }
            if (four.size < readers.size) {
                SeriesPoint(x(row), value = null)
            } else {
                // The wick goes from the least of the four to the most: no shorter than the body.
                SeriesPoint(
                    x = x(row),
                    value = four.last(),
                    from = four.first(),
                    high = four.max(),
                    low = four.min(),
                    color = colorOf?.invoke(row) ?: Color.Unspecified
                )
            }
        }
    }

    /** Everything a series is: two that agree in all of it are one series. */
    private val all: List<Any?>
        get() = listOf(key, name, data, x, open, high, low, close, color, kind, hollow, colorOf, axis)

    override fun equals(other: Any?): Boolean = this === other || (other is CandlestickSeries<*> && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "CandlestickSeries(key=$key, name=$name, points=${data.size})"
}
