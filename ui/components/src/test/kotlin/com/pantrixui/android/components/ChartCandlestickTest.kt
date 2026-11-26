package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.candlestick.PantrixCandlestickChart
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.Candle
import com.pantrixui.android.components.chart.cartesian.CandleKind
import com.pantrixui.android.components.chart.cartesian.CandlestickSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartReading
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartYAxis
import com.pantrixui.android.components.chart.cartesian.Extent
import com.pantrixui.android.components.chart.cartesian.PlotGeometry
import com.pantrixui.android.components.chart.cartesian.PlotMetrics
import com.pantrixui.android.components.chart.cartesian.PlotWords
import com.pantrixui.android.components.chart.cartesian.RangeSeries
import com.pantrixui.android.components.chart.cartesian.RunLevels
import com.pantrixui.android.components.chart.cartesian.SeriesRun
import com.pantrixui.android.components.chart.cartesian.ValueScale
import com.pantrixui.android.components.chart.cartesian.at
import com.pantrixui.android.components.chart.cartesian.barSlots
import com.pantrixui.android.components.chart.cartesian.candle
import com.pantrixui.android.components.chart.cartesian.cartesianModel
import com.pantrixui.android.components.chart.cartesian.entries
import com.pantrixui.android.components.chart.cartesian.extentOf
import com.pantrixui.android.components.chart.cartesian.hasBars
import com.pantrixui.android.components.chart.cartesian.highsOf
import com.pantrixui.android.components.chart.cartesian.levelsOf
import com.pantrixui.android.components.chart.cartesian.lowsOf
import com.pantrixui.android.components.chart.cartesian.plotGeometry
import com.pantrixui.android.components.chart.cartesian.pointsAt
import com.pantrixui.android.components.chart.cartesian.standOf
import com.pantrixui.android.components.chart.cartesian.standsOnNought
import com.pantrixui.android.components.chart.cartesian.startsWhereItsRowsSay
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.components.chart.common.ValuesInMotion
import com.pantrixui.android.components.chart.common.sampleIn
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A series of candles: how its rows are read before anything is drawn, where a candle's body and its wick are
 * laid out, and what it hands to a tooltip, a screen reader and a press.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartCandlestickTest {
    /** A row of candles: what it is called, and its opening, its highest, its lowest and its close. */
    private class Day(
        val name: String,
        val open: Number?,
        val high: Number?,
        val low: Number?,
        val close: Number?
    )

    private fun candles(
        days: List<Day>,
        key: String = "c",
        kind: CandleKind = CandleKind.Candle
    ): ChartSeries = CandlestickSeries(
        key = key,
        name = "Price",
        data = days,
        x = { it.name },
        open = { it.open },
        high = { it.high },
        low = { it.low },
        close = { it.close },
        kind = kind
    )

    /** Three days: one that closed over its opening, one that closed under it, and one that closed level. */
    private val three = listOf(
        Day("P0", open = 100, high = 360, low = 60, close = 300),
        Day("P1", open = 300, high = 320, low = 80, close = 100),
        Day("P2", open = 200, high = 240, low = 160, close = 200)
    )

    private fun runs(vararg series: ChartSeries): List<SeriesRun> = cartesianModel(series.toList()).runs

    private fun levels(series: ChartSeries): RunLevels = levelsOf(runs(series)).single()

    /**
     * A row is read as its close, with its opening for where its mark starts and the two ends of its wick. A row
     * that lacks one of the four, or has one that is no number, has no candle.
     */
    @Test
    fun a_row_has_its_four_values_or_no_candle() {
        val run = runs(candles(three)).single()
        assertEquals(listOf<Double?>(300.0, 100.0, 200.0), run.values)
        assertEquals(listOf<Double?>(100.0, 300.0, 200.0), run.bases)
        assertEquals(listOf<Double?>(360.0, 320.0, 240.0), run.highs)
        assertEquals(listOf<Double?>(60.0, 80.0, 160.0), run.lows)
        assertNull(run.tallies)
        val lacking = listOf(
            Day("P0", open = null, high = 3, low = 1, close = 2),
            Day("P1", open = 2, high = null, low = 1, close = 2),
            Day("P2", open = 2, high = 3, low = null, close = 2),
            Day("P3", open = 2, high = 3, low = 1, close = null),
            Day("P4", open = 2, high = Double.NaN, low = 1, close = 2),
            Day("P5", open = 2, high = 3, low = Double.NEGATIVE_INFINITY, close = 2),
            Day("P6", open = 2, high = 3, low = 1, close = 2.5)
        )
        val read = runs(candles(lacking)).single()
        assertEquals(List(6) { null } + 2.5, read.values)
        assertEquals(List(6) { null } + 2.0, read.bases)
        assertEquals(List(6) { null } + 3.0, read.highs)
        assertEquals(List(6) { null } + 1.0, read.lows)
        // The later of two rows that name a place is the one that counts, for all four.
        val twice = listOf(Day("P0", 1, 4, 0, 3), Day("P0", 5, 9, 2, 6))
        val later = runs(candles(twice)).single()
        assertEquals(listOf(listOf<Double?>(6.0), listOf<Double?>(5.0)), listOf(later.values, later.bases))
        assertEquals(listOf(listOf<Double?>(9.0), listOf<Double?>(2.0)), listOf(later.highs, later.lows))
        // No other kind of series has the ends of a wick.
        val bars = runs(BarSeries("b", "b", listOf(1), x = { "P0" }, y = { it })).single()
        assertNull(bars.highs)
        assertNull(bars.lows)
        val range = runs(RangeSeries("r", "r", listOf(1), x = { "P0" }, low = { 1 }, high = { 2 })).single()
        assertNull(range.highs)
        assertNull(range.lows)
    }

    /** A wick reaches at least as far as the body: a highest under the body's top is taken for the top. */
    @Test
    fun a_wick_reaches_no_less_far_than_the_body() {
        val short = listOf(
            Day("P0", open = 100, high = 200, low = 150, close = 300),
            Day("P1", open = 300, high = 200, low = 150, close = 100),
            Day("P2", open = 100, high = 400, low = 50, close = 300)
        )
        val run = runs(candles(short)).single()
        assertEquals(listOf<Double?>(300.0, 300.0, 400.0), run.highs)
        assertEquals(listOf<Double?>(100.0, 100.0, 50.0), run.lows)
    }

    /**
     * A candle stands on its own opening and reaches its close. Its series has bars, and so a band at each place;
     * it does not stand on nought, is of no stack and writes no labels; and its axis takes in the ends of the
     * wicks.
     */
    @Test
    fun a_candle_stands_on_its_own_opening() {
        val series = candles(three)
        val stood = levels(series)
        assertEquals(listOf(100.0, 300.0, 200.0), stood.from)
        assertEquals(listOf<Double?>(300.0, 100.0, 200.0), stood.to)
        assertTrue(stood.floats)
        assertTrue(series.hasBars)
        assertFalse(series.standsOnNought)
        assertTrue(series.startsWhereItsRowsSay)
        assertNull(series.stack)
        assertNull(series.labels)
        assertEquals(Swatch(patch = true), series.swatch)
        assertEquals(0, barSlots(runs(series)).of("c"))
        assertEquals(Extent(60.0, 360.0), extentOf(runs(series)))
        assertNull(extentOf(runs(candles(listOf(Day("P0", null, null, null, null))))))
        // A place with no candle stands on nought, as every place with no value does, and reaches nothing.
        val gap = levels(candles(listOf(Day("P0", null, 3, 1, 2), Day("P1", 5, 9, 2, 6))))
        assertEquals(listOf(0.0, 5.0), gap.from)
        assertEquals(listOf(null, 6.0), gap.to)
        // Of the kinds, a range starts where its rows say too, and bars do not.
        val range = RangeSeries("r", "r", listOf(1), x = { "P0" }, low = { 1 }, high = { 2 })
        assertTrue(range.startsWhereItsRowsSay)
        assertFalse(BarSeries("b", "b", listOf(1), x = { "P0" }, y = { it }).startsWhereItsRowsSay)
    }

    /**
     * A candle is drawn in the colour of the way it closed: over its opening, under it, or, where it closed where
     * it opened, in its series' own. So is the ring around it and its row in a tooltip.
     */
    @Test
    fun a_candle_is_drawn_in_the_colour_of_the_way_it_closed() {
        val stood = levels(candles(three))
        assertEquals(listOf(OWN_BROWN, OWN_PINK, OWN_TEAL), (0..2).map { PAINT.at(stood, it) })
        assertEquals(OWN_TEAL, PAINT.at(stood, 7))
        val none = levels(candles(listOf(Day("P0", null, null, null, null))))
        assertEquals(OWN_TEAL, PAINT.at(none, 0))
        val own = CandlestickSeries("c", "c", three, { it.name }, { 5 }, { 6 }, { 4 }, { 5 }, color = OWN_ORANGE)
        assertEquals(OWN_ORANGE, PAINT.at(levels(own), 0))
        // The least a candle rises or falls by is told: a close a hair over the opening goes up.
        val hair = listOf(Day("P0", 100, 101, 99, 100.001), Day("P1", 100, 101, 99, 99.999))
        assertEquals(listOf(OWN_BROWN, OWN_PINK), (0..1).map { PAINT.at(levels(candles(hair)), it) })
        // A candle of a colour of its own is drawn in that, and one given none in the colour of its way.
        val marked = CandlestickSeries(
            key = "c",
            name = "c",
            data = three,
            x = { it.name },
            open = { it.open },
            high = { it.high },
            low = { it.low },
            close = { it.close },
            colorOf = { if (it.name == "P1") OWN_ORANGE else Color.Unspecified }
        )
        assertEquals(listOf(OWN_BROWN, OWN_ORANGE, OWN_TEAL), (0..2).map { PAINT.at(levels(marked), it) })
        assertEquals(listOf(Color.Unspecified, OWN_ORANGE, Color.Unspecified), runs(marked).single().colors)
        assertNull(runs(candles(three)).single().colors, "no colours of their own")
    }

    /**
     * In the legend a series of candles is a patch of two halves, the rising colour and the falling one, whatever
     * its own colour is; any other series is of one colour. Taken out of the chart, it is faint and of one colour.
     */
    @Test
    fun the_legend_shows_candles_in_the_two_colours_of_their_ways() {
        val bars = BarSeries("b", "b", three, { it.name }, { it.close })
        val look = ChartLook(ChartStyle(), PAINT, null)
        val (candle, bar) = cartesianModel(listOf(candles(three), bars)).entries(emptySet(), look)
        assertEquals(OWN_BROWN to Swatch(patch = true, split = OWN_PINK), candle.color to candle.swatch)
        assertEquals(OWN_ORANGE to Swatch(patch = true), bar.color to bar.swatch)
        assertEquals(Swatch(patch = true, split = OWN_PINK) to OWN_BROWN, candle.sampleIn(PAINT))
        val out = cartesianModel(listOf(candles(three))).entries(setOf("c"), look).single()
        assertEquals(Swatch(patch = true) to Color.Red, out.sampleIn(PAINT))
    }

    /**
     * A candle's body is the bar between its opening and its close, on whole pixels, and its wick goes from the
     * level of its highest down to that of its lowest. A candle that closes where it opened has a body a pixel
     * tall.
     */
    @Test
    fun a_candle_is_laid_out_as_a_body_and_a_wick() {
        val rising = geometry().candle(0, 0, 1, open = 100.0, close = 300.0, high = 360.0, low = 60.0)
        assertEquals(Candle(Rect(15f, 50f, 85f, 150f), top = 20f, foot = 170f, opens = 150f, closes = 50f), rising)
        val falling = geometry().candle(1, 0, 1, open = 300.0, close = 100.0, high = 320.0, low = 80.0)
        assertEquals(Candle(Rect(115f, 50f, 185f, 150f), 40f, 160f, opens = 50f, closes = 150f), falling)
        val level = geometry().candle(2, 0, 1, open = 200.0, close = 200.0, high = 240.0, low = 160.0)
        assertEquals(Candle(Rect(215f, 100f, 285f, 101f), 80f, 120f, opens = 100f, closes = 100f), level)
        // With nothing said of its ends, and with ends inside the body, the wick is as long as the body.
        val bare = geometry().candle(0, 0, 1, open = 100.0, close = 300.0, high = null, low = null)
        assertEquals(50f to 150f, bare.top to bare.foot)
        val inside = geometry().candle(0, 0, 1, open = 100.0, close = 300.0, high = 250.0, low = 150.0)
        assertEquals(50f to 150f, inside.top to inside.foot)
        val flat = geometry().candle(2, 0, 1, open = 200.0, close = 200.0, high = null, low = null)
        assertEquals(100f to 101f, flat.top to flat.foot)
        // Past the ends of the axis a wick stops where the axis does.
        val past = geometry().candle(0, 0, 1, open = 100.0, close = 300.0, high = 900.0, low = -900.0)
        assertEquals(0f to 200f, past.top to past.foot)
        // Beside another series' bars a candle has its own bar of the band; laid out from the right, the other.
        val beside = geometry().candle(0, 1, 2, open = 100.0, close = 300.0, high = 360.0, low = 60.0)
        assertEquals(Rect(50f, 50f, 85f, 150f), beside.body)
        val mirrored = geometry(rtl = true).candle(0, 1, 2, open = 100.0, close = 300.0, high = 360.0, low = 60.0)
        assertEquals(Rect(315f, 50f, 350f, 150f), mirrored.body)
    }

    /**
     * A candle is handed over as its close, with its opening and the two ends of its wick, in the colour it is
     * drawn in, and written as its four values, each called by what it is.
     */
    @Test
    fun a_candle_is_handed_over_with_its_four_values() {
        val model = cartesianModel(listOf(candles(three)))
        val english = PantrixStrings.English
        val plain = ChartReading(model, null, null, null, null, english)
        val stand = standOf(model.runs)
        val handed = (0..2).map { pointsAt(it, null, model, stand, plain, PAINT).single() }
        val first = ChartPoint(
            series = "c",
            name = "Price",
            x = "P0",
            label = "P0",
            value = 300.0,
            text = "Open 100, High 360, Low 60, Close 300",
            color = OWN_BROWN,
            from = 100.0,
            high = 360.0,
            low = 60.0
        )
        assertEquals(first, handed[0])
        assertEquals("Open 300, High 320, Low 80, Close 100", handed[1].text)
        assertEquals(listOf(OWN_PINK, OWN_TEAL), handed.drop(1).map { it.color })
        // In the tooltip, and to a screen reader, a row for each of the four.
        val rows = plain.rowsOf(first)
        assertEquals(listOf("Open", "High", "Low", "Close"), rows.map { it.name })
        assertEquals(listOf(100.0, 360.0, 60.0, 300.0), rows.map { it.value })
        assertEquals(listOf("100", "360", "60", "300"), rows.map { it.text })
        assertTrue(rows.all { it.series == "c" && it.color == OWN_BROWN && it.label == "P0" && it.x == "P0" })
        // Written as the candle's axis says, or as the tooltip does, and called in the theme's language.
        val axis = ChartReading(model, null, ChartAxis(format = { "${it.toInt()}v" }), null, null, english)
        assertEquals("Open 100v, High 360v, Low 60v, Close 300v", axis.textOf(model.runs[0], 0, 300.0))
        assertEquals(listOf("100v", "360v", "60v", "300v"), axis.rowsOf(first).map { it.text })
        val tooltip = ChartReading(model, null, null, null, { "${it.toInt()}t" }, PantrixStrings.Turkish)
        assertEquals(listOf("100t", "360t", "60t", "300t"), tooltip.rowsOf(first).map { it.text })
        val turkish = listOf("Açılış", "En yüksek", "En düşük", "Kapanış")
        assertEquals(turkish, tooltip.rowsOf(first).map { it.name })
        // Any other value has one row, itself: a bar, and a range, which has a lower value and no wick.
        val bar = ChartPoint("b", "Bars", "P0", "P0", 5.0, "5", OWN_TEAL)
        assertEquals(listOf(bar), plain.rowsOf(bar))
        val range = bar.copy(from = 2.0)
        assertEquals(listOf(range), plain.rowsOf(range))
        assertEquals(listOf(range.copy(high = 9.0)), plain.rowsOf(range.copy(high = 9.0)))
        assertEquals(listOf(range.copy(low = 1.0)), plain.rowsOf(range.copy(low = 1.0)))
    }

    /** A candle that is read by the second axis is written as that axis says. */
    @Test
    fun a_candle_of_the_second_axis_is_written_as_that_axis_says() {
        val axis = ChartYAxis.Second
        val second = CandlestickSeries("c", "c", three, { it.name }, { 1 }, { 3 }, { 0 }, { 2 }, axis = axis)
        val model = cartesianModel(listOf(second))
        val format = ChartAxis(format = { "${it.toInt()}s" })
        val told = ChartReading(model, null, null, format, null, PantrixStrings.English)
        val point = pointsAt(0, null, model, standOf(model.runs), told, PAINT).single()
        assertEquals("Open 1s, High 3s, Low 0s, Close 2s", point.text)
        assertEquals(listOf("1s", "3s", "0s", "2s"), told.rowsOf(point).map { it.text })
    }

    /** While nothing moves, the ends of a run's wicks are its own; a run that is not of candles has none. */
    @Test
    fun the_ends_of_the_wicks_are_the_run_s_own_while_nothing_moves() {
        val still = ValuesInMotion(still = true)
        val run = runs(candles(three)).single()
        assertEquals(run.highs, still.highsOf(run))
        assertEquals(run.lows, still.lowsOf(run))
        val bars = runs(BarSeries("b", "b", listOf(1), x = { "P0" }, y = { it })).single()
        assertNull(still.highsOf(bars))
        assertNull(still.lowsOf(bars))
    }

    /** Two series of candles built alike are one; each thing one is built from tells it from another. */
    @Test
    fun a_series_of_candles_is_what_it_was_built_from() {
        val x: (Day) -> Any = { it.name }
        val open: (Day) -> Number? = { it.open }
        val high: (Day) -> Number? = { it.high }
        val low: (Day) -> Number? = { it.low }
        val close: (Day) -> Number? = { it.close }
        val one = CandlestickSeries("a", "A", three, x, open, high, low, close)
        assertEquals<ChartSeries>(one, CandlestickSeries("a", "A", three, x, open, high, low, close))
        assertEquals(one.hashCode(), CandlestickSeries("a", "A", three, x, open, high, low, close).hashCode())
        val others = listOf(
            CandlestickSeries("b", "A", three, x, open, high, low, close),
            CandlestickSeries("a", "B", three, x, open, high, low, close),
            CandlestickSeries("a", "A", three.take(2), x, open, high, low, close),
            CandlestickSeries("a", "A", three, { "Q" }, open, high, low, close),
            CandlestickSeries("a", "A", three, x, { 0 }, high, low, close),
            CandlestickSeries("a", "A", three, x, open, { 0 }, low, close),
            CandlestickSeries("a", "A", three, x, open, high, { 0 }, close),
            CandlestickSeries("a", "A", three, x, open, high, low, { 0 }),
            CandlestickSeries("a", "A", three, x, open, high, low, close, color = Color.Red),
            CandlestickSeries("a", "A", three, x, open, high, low, close, kind = CandleKind.Ohlc),
            CandlestickSeries("a", "A", three, x, open, high, low, close, hollow = true),
            CandlestickSeries("a", "A", three, x, open, high, low, close, colorOf = { Color.Red }),
            CandlestickSeries("a", "A", three, x, open, high, low, close, axis = ChartYAxis.Second)
        )
        others.forEach { assertNotEquals<ChartSeries>(one, it) }
        assertEquals("CandlestickSeries(key=a, name=A, points=3)", one.toString())
    }

    /** The tooltip and a screen reader are given a candle's four values, each by its name; a press the point. */
    @Test
    fun the_tooltip_a_screen_reader_and_a_press_are_given_the_candle() = runComposeUiTest {
        val pressed = mutableListOf<ChartPoint>()
        val state = ChartState()
        setContent {
            TestTheme {
                Visits(series = listOf(candles(three)), state = state, onSelect = { pressed += it })
            }
        }
        val said = listOf(
            "P0: Open 100, High 360, Low 60, Close 300",
            "P1: Open 300, High 320, Low 80, Close 100",
            "P2: Open 200, High 240, Low 160, Close 200"
        )
        assertEquals(said, (1..3).map { saidOf(chartPlace(it)) })
        onNodeWithTag(CHART_PLOT).performMouseInput { moveTo(overPlace(1)) }
        waitForIdle()
        assertEquals(listOf("P0", "Open", "100", "High", "360", "Low", "60", "Close", "300"), tooltipTexts())
        onNodeWithTag(CHART_PLOT).performMouseInput { click(overPlace(2)) }
        waitForIdle()
        val point = pressed.single()
        assertEquals("c" to "Price", point.series to point.name)
        assertEquals(listOf<Double?>(100.0, 300.0, 320.0, 80.0), point.run { listOf(value, from, high, low) })
        assertEquals(ChartSelection("P1"), state.selection)
        // A chart of one series of candles has no legend, and a screen reader is told it by its series' name.
        onNodeWithTag(chartLegend("c")).assertDoesNotExist()
        assertEquals("Chart: Price", saidOf(CHART_PLOT))
    }

    /**
     * The short candlestick chart hands what it is given on to the chart: its axes, its marks, its tooltip, its
     * state and a press, and what it shows while it has no candle.
     */
    @Test
    fun the_short_candlestick_chart_hands_on_what_it_is_given() = runComposeUiTest {
        var rows by mutableStateOf(listOf(1, 2))
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        setContent {
            TestTheme {
                Box(Modifier.width(CHART_WIDTH)) {
                    PantrixCandlestickChart(
                        modifier = Modifier.height(170.dp),
                        data = rows,
                        x = { it },
                        open = { it * 100 },
                        high = { it * 100 + 50 },
                        low = { it * 100 - 50 },
                        close = { it * 100 + 20 },
                        name = "Price",
                        xAxis = ChartAxis(label = { "Day $it" }),
                        yAxis = ChartAxis(format = { "${it.toInt()}$" }),
                        marks = listOf(ChartReferenceLine(y = 150, label = "Target")),
                        tooltip = null,
                        empty = { PantrixText(text = "No candles") },
                        state = state,
                        description = "Prices",
                        onSelect = { pressed += it },
                        style = ChartStyle(barMaxWidth = 4.dp),
                        colors = ChartColors(rising = OWN_PINK),
                        tagKey = "visits"
                    )
                }
            }
        }
        assertEquals("Day 1: Open 100$, High 150$, Low 50$, Close 120$", saidOf(chartPlace(1)))
        assertTrue(saidOf(CHART_PLOT).startsWith("Prices") && "Target" in saidOf(CHART_PLOT), saidOf(CHART_PLOT))
        assertEquals(170.dp, boundsOf(CHART).let { it.bottom - it.top })
        // Both candles close over their openings: drawn in the chart's own colour for that, and as wide as its style
        // lets a bar be at the most. Their bodies stand at different heights, so a row holds one of them.
        val drawn = drawnAs(CHART_PLOT)
        val widest = (0 until drawn.height).maxOf { y ->
            (0 until drawn.width).count { x -> drawn[x, y].isCloseTo(OWN_PINK) }
        }
        assertTrue(widest in 1..with(density) { 4.dp.roundToPx() } + 1, "a candle $widest pixels wide")
        onNodeWithTag(CHART_PLOT).performMouseInput { click(overPlace(2)) }
        waitForIdle()
        assertEquals(ChartSelection(2), state.selection)
        assertEquals("candles" to "Price", pressed.single().let { it.series to it.name })
        onNodeWithTag(CHART_TOOLTIP).assertDoesNotExist()
        rows = emptyList()
        waitForIdle()
        onNodeWithText("No candles").assertExists()
    }

    private fun geometry(rtl: Boolean = false): PlotGeometry = plotGeometry(
        size = IntSize(400, 200),
        words = PlotWords(listOf("A", "B", "C", "D"), placeLabels = false, valueLabels = false, banded = true),
        metrics = PlotMetrics(labelGap = 0f, tickSpacing = 40f, reach = 0f),
        rtl = rtl,
        measure = { text -> IntSize(text.length * 6, 10) },
        scale = { ValueScale(0.0, 400.0, 100.0, listOf(0.0, 100.0, 200.0, 300.0, 400.0)) },
        write = { _, value -> value.toInt().toString() }
    )

    private companion object {
        /** A chart's colours with two series' own, the two ways a candle closes, and every other one alike. */
        val PAINT = ChartPaint(
            series = listOf(OWN_TEAL, OWN_ORANGE),
            grid = Color.Red,
            axis = Color.Red,
            label = Color.Red,
            crosshair = Color.Red,
            tooltipContainer = Color.Red,
            tooltipBorder = Color.Red,
            tooltipText = Color.Red,
            tooltipLabel = Color.Red,
            disabled = Color.Red,
            ring = Color.Red,
            rising = OWN_BROWN,
            falling = OWN_PINK
        )
    }
}
