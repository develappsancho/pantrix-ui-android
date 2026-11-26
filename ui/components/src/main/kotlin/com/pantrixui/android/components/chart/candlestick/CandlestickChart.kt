package com.pantrixui.android.components.chart.candlestick

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.cartesian.CandleKind
import com.pantrixui.android.components.chart.cartesian.CandlestickSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartMark
import com.pantrixui.android.components.chart.cartesian.PantrixChart
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.export.ChartExport

/**
 * A candlestick chart: at each place what something opened at and closed at, and the highest and the lowest it
 * reached between the two, as a price does in a day of trading.
 *
 * It is a [PantrixChart] with one [CandlestickSeries], written shorter: it does everything a chart does. A place
 * has a body from its opening to its close and a thin wick from its lowest to its highest. A candle that closes
 * over its opening is drawn in the chart's `rising` colour and one that closes under it in its `falling` colour,
 * the theme's `success` and `danger` unless [colors] says otherwise; one that closes where it opened is a line
 * across, in [color].
 *
 * A row has all four values or none: where one is missing, the place has no candle. The axis of values does not
 * take nought in by itself: it goes from a round number under the lowest to one over the highest.
 *
 * In the tooltip and to a screen reader a candle is its four values, each called by what it is in the theme's
 * language. A press is handed the close as the point's `value`, the opening as its `from`, and the ends of the
 * wick as its `high` and its `low`.
 *
 * Where every row's [x] is a moment, a `kotlin.time.Instant`, the candles stand where their moments are, and a
 * day with no row is a gap: a weekend between two weeks of trading.
 *
 * ```
 * PantrixCandlestickChart(
 *     data = days,
 *     x = { it.day },
 *     open = { it.open },
 *     high = { it.high },
 *     low = { it.low },
 *     close = { it.close },
 *     name = "Price",
 *     tagKey = "price"
 * )
 * ```
 *
 * @param data the rows.
 * @param x where a row stands along the chart: a moment, a day's name, anything that is equal to itself.
 * @param open what a row opened at, or null where it has no value.
 * @param high the highest it reached.
 * @param low the lowest it reached.
 * @param close what it closed at.
 * @param name what the values are of: what a screen reader calls the chart where it has no [description].
 * @param modifier the chart's modifier. A height here is the chart's.
 * @param kind whether a place is drawn as a candle or as an OHLC bar: a line with a tick at each side.
 * @param hollow whether the body of a candle that closes over its opening is its outline alone, with the wick
 *   outside it. An OHLC bar is drawn the same either way.
 * @param color the colour of a candle that closes where it opened. Left out, it is the first of the chart's
 *   colours.
 * @param colorOf the colour of a row's candle, or `Color.Unspecified` for the colour of the way it went. `null`
 *   gives every candle the colour of its way.
 * @param xAxis the axis of the places, under the chart. `null` draws nothing of it.
 * @param yAxis the axis of the values, beside the chart. `null` draws nothing of it.
 * @param marks the lines and the bands drawn in the plot besides the candles: a level that held, a target.
 * @param tooltip what is shown for the place that is pointed at. `null` shows none.
 * @param zoom what lets the reader look closer at a part of the places and move along the rest. `null`, which it
 *   is unless the chart is given one, shows all the places and no more.
 * @param export what lets the reader take the chart out of the app as a file: a picture, or a drawing that is
 *   sharp at any size. `null`, which it is unless the chart is given one, and the chart has no such button.
 * @param empty what the chart shows in its plot while it has no value to draw, in the place of the theme's words
 *   for it ("No data"), which a screen reader is then not told either. `null` writes the words. A file the chart is
 *   exported as says them.
 * @param state what the reader points at: the chart's own where none is given.
 * @param description what the chart shows, in a few words, for a screen reader.
 * @param onSelect called with the candle that is pressed.
 * @param style this chart's own geometry: a candle is as wide as a bar, and its wick as thin as the grid's lines.
 * @param colors this chart's own colours, where they are not the theme's: `rising` and `falling` among them.
 * @param tagKey the chart's automation key. The chart is tagged as the [PantrixChart] it is, `Chart_<tagKey>`, and
 *   its parts and events are that chart's; its one series has the key `candles`.
 */
@PantrixComponent(
    name = "CandlestickChart",
    category = "chart",
    description = "What something opened at, closed at, and the highest and the lowest it reached between, at each " +
        "place: a body with a wick, in the colour of the way it closed, or an OHLC bar. The short way to a chart of " +
        "one series of candles.",
    keywords = ["ohlc", "stock chart", "financial chart", "price chart", "candles"]
)
@PantrixExample(
    title = "A month of a price, day by day",
    code = """
PantrixCandlestickChart(
    data = days,
    x = { it.day },
    open = { it.open },
    high = { it.high },
    low = { it.low },
    close = { it.close },
    name = stringResource(R.string.price),
    description = stringResource(R.string.price_of_the_month),
    tagKey = "price"
)
"""
)
@PantrixExample(
    title = "OHLC bars in the brand's own colours, with a level that held",
    code = """
PantrixCandlestickChart(
    data = days,
    x = { it.day },
    open = { it.open },
    high = { it.high },
    low = { it.low },
    close = { it.close },
    name = stringResource(R.string.price),
    kind = CandleKind.Ohlc,
    marks = listOf(ChartReferenceLine(y = 120, label = stringResource(R.string.support))),
    colors = ChartColors(rising = brand.gain, falling = brand.loss),
    tagKey = "price_bars"
)
"""
)
@Composable
public fun <T> PantrixCandlestickChart(
    data: List<T>,
    x: (T) -> Any,
    open: (T) -> Number?,
    high: (T) -> Number?,
    low: (T) -> Number?,
    close: (T) -> Number?,
    name: String,
    modifier: Modifier = Modifier,
    kind: CandleKind = CandleKind.Candle,
    hollow: Boolean = false,
    color: Color = Color.Unspecified,
    colorOf: ((T) -> Color)? = null,
    xAxis: ChartAxis? = ChartAxis(),
    yAxis: ChartAxis? = ChartAxis(),
    marks: List<ChartMark> = emptyList(),
    tooltip: ChartTooltip? = ChartTooltip(),
    zoom: ChartZoom? = null,
    export: ChartExport? = null,
    empty: (@Composable () -> Unit)? = null,
    state: ChartState = rememberChartState(),
    description: String? = null,
    onSelect: ((ChartPoint) -> Unit)? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null,
    tagKey: String? = null
) {
    val series = remember(data, x, open, high, low, close, name, kind, hollow, color, colorOf) {
        listOf(CandlestickSeries(CANDLES, name, data, x, open, high, low, close, color, kind, hollow, colorOf))
    }
    PantrixChart(
        series = series,
        modifier = modifier,
        xAxis = xAxis,
        yAxis = yAxis,
        marks = marks,
        legend = null,
        tooltip = tooltip,
        zoom = zoom,
        export = export,
        empty = empty,
        state = state,
        description = description,
        onSelect = onSelect,
        style = style,
        colors = colors,
        tagKey = tagKey
    )
}

/** The key of the chart's one series. */
private const val CANDLES = "candles"
