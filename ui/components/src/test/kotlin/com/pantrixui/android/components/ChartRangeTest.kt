package com.pantrixui.android.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.CandlestickSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartParts
import com.pantrixui.android.components.chart.cartesian.ChartReading
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartYAxis
import com.pantrixui.android.components.chart.cartesian.Extent
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.RangeKind
import com.pantrixui.android.components.chart.cartesian.RangeSeries
import com.pantrixui.android.components.chart.cartesian.SeriesRun
import com.pantrixui.android.components.chart.cartesian.barSlots
import com.pantrixui.android.components.chart.cartesian.cartesianModel
import com.pantrixui.android.components.chart.cartesian.extentOf
import com.pantrixui.android.components.chart.cartesian.hasBars
import com.pantrixui.android.components.chart.cartesian.levelsOf
import com.pantrixui.android.components.chart.cartesian.pointsAt
import com.pantrixui.android.components.chart.cartesian.standOf
import com.pantrixui.android.components.chart.cartesian.standsOnNought
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A series of two values at a place: how it is set out before anything is drawn, what it hands to a tooltip, a
 * screen reader and a press, and which series a pointer is nearest.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartRangeTest {
    /** A range named [key] with the lower and the higher values [ends] at the places P0, P1 and so on. */
    private fun range(
        key: String,
        ends: List<Pair<Number?, Number?>>,
        kind: RangeKind = RangeKind.Area
    ): ChartSeries = RangeSeries(
        key = key,
        name = key,
        data = ends.withIndex().toList(),
        x = { "P${it.index}" },
        low = { it.value.first },
        high = { it.value.second },
        kind = kind
    )

    private fun runs(vararg series: ChartSeries): List<SeriesRun> = cartesianModel(series.toList()).runs

    /**
     * A row has both of a range's values or neither: one that lacks the lower has no higher either, and a value
     * that is no number, or has no end, is none.
     */
    @Test
    fun a_row_has_both_values_of_a_range_or_neither() {
        val ends = listOf<Pair<Number?, Number?>>(
            2 to 5,
            null to 7,
            3 to null,
            4 to Double.NaN,
            Double.POSITIVE_INFINITY to 9,
            1.5 to 2.5
        )
        val run = runs(range("a", ends)).single()
        assertEquals(listOf(5.0, null, null, null, null, 2.5), run.values)
        assertEquals(listOf(2.0, null, null, null, null, 1.5), run.bases)
        assertNull(run.tallies)
        // Another kind of series keeps no lower values at all.
        assertNull(runs(BarSeries("b", "b", listOf(1), x = { "P0" }, y = { it })).single().bases)
    }

    /** Of two rows of a range that name one place the later counts, for both of its values. */
    @Test
    fun the_later_of_two_rows_that_name_a_place_gives_both_values() {
        val twice = RangeSeries("a", "a", listOf(1 to 4, 2 to 9), x = { "P" }, low = { it.first }, high = { it.second })
        val run = runs(twice).single()
        assertEquals(listOf<Double?>(9.0), run.values)
        assertEquals(listOf<Double?>(2.0), run.bases)
        val gone = RangeSeries<Pair<Int?, Int?>>(
            key = "a",
            name = "a",
            data = listOf(1 to 4, null to null),
            x = { "P" },
            low = { it.first },
            high = { it.second }
        )
        assertEquals(listOf<Double?>(null), runs(gone).single().bases)
    }

    /**
     * A range stands on its own lower values and reaches its higher ones, whichever of the two is the greater, and
     * on nought where it has none. Its ends are its own: no other series stands on it.
     */
    @Test
    fun a_range_stands_on_its_lower_values() {
        val (levels) = levelsOf(runs(range("a", listOf(2 to 5, null to null, 9 to 4))))
        assertEquals(listOf(2.0, 0.0, 9.0), levels.from)
        assertEquals(listOf(5.0, null, 4.0), levels.to)
        assertEquals(listOf(true, true, true), levels.outer)
        assertTrue(levels.floats)
        val (bars) = levelsOf(runs(BarSeries("b", "b", listOf(1), x = { "P0" }, y = { it })))
        assertFalse(bars.floats)
    }

    /**
     * While a range is on its way it stands on the lower values it has then, and beside a stack it leaves the stack
     * as it is: the bars go on standing on one another, and the range on its own.
     */
    @Test
    fun a_range_on_its_way_stands_on_the_lower_values_it_has_then() {
        val own = runs(range("a", listOf(2 to 5, 3 to 6)))
        val (moving) = levelsOf(own, values = listOf(listOf(4.0, 5.0)), bases = listOf(listOf(1.0, null)))
        assertEquals(listOf(1.0, 0.0), moving.from)
        assertEquals(listOf(4.0, 5.0), moving.to)
        val stacked = runs(
            BarSeries("x", "x", listOf(10), x = { "P0" }, y = { it }, stack = "s"),
            range("a", listOf(2 to 5)),
            BarSeries("y", "y", listOf(20), x = { "P0" }, y = { it }, stack = "s")
        )
        val stood = listOf(0.0 to 10.0, 2.0 to 5.0, 10.0 to 30.0)
        assertEquals(stood, levelsOf(stacked).map { it.from[0] to it.to[0] })
        assertEquals(stood, standOf(stacked).levels.map { it.from[0] to it.to[0] })
    }

    /**
     * The axis of a range goes from the least of its values to the most, the lower ones among them: where a range
     * starts is as much a level of the plot as where it ends. A place with no range gives neither.
     */
    @Test
    fun the_axis_of_a_range_takes_in_where_it_starts() {
        assertEquals(Extent(2.0, 9.0), extentOf(runs(range("a", listOf(3 to 5, 2 to 9, null to 40)))))
        assertEquals(Extent(1.0, 8.0), extentOf(runs(range("a", listOf(8 to 1)))))
        assertNull(extentOf(runs(range("a", listOf(null to 4)))))
        // A line beside the range is taken in by its values, and not by nought, which it stands on.
        val line = LineSeries("l", "l", listOf(20), x = { "P0" }, y = { it })
        assertEquals(Extent(3.0, 20.0), extentOf(runs(range("a", listOf(3 to 5)), line)))
    }

    /** Nothing of a range stands on nought: its axis is not made to take nought in, as a bar's is. */
    @Test
    fun a_range_does_not_stand_on_nought() {
        assertFalse(range("a", listOf(3 to 5)).standsOnNought)
        assertFalse(range("a", listOf(3 to 5), RangeKind.Bar).standsOnNought)
        assertTrue(BarSeries("b", "b", listOf(1), x = { "P0" }, y = { it }).standsOnNought)
        assertNull(range("a", listOf(3 to 5)).stack)
    }

    /**
     * A range drawn as bars is a series of bars: it has a bar of each place's band, after the bars before it, and
     * its chart's places have bands. A range drawn as a band has none.
     */
    @Test
    fun a_range_of_bars_has_a_bar_of_the_band() {
        val band = range("band", listOf(3 to 5))
        val bar = range("bar", listOf(3 to 5), RangeKind.Bar)
        assertFalse(band.hasBars)
        assertTrue(bar.hasBars)
        val slots = barSlots(runs(BarSeries("b", "b", listOf(1), x = { "P0" }, y = { it }), band, bar))
        assertEquals(2, slots.count)
        assertEquals(listOf(0, null, 1), listOf("b", "band", "bar").map(slots::of))
    }

    /** In the legend and in the tooltip a range is a patch of its colour, as a bar is. */
    @Test
    fun the_sample_of_a_range_is_a_patch() {
        assertEquals(Swatch(patch = true), range("a", listOf(3 to 5)).swatch)
        assertEquals(Swatch(patch = true), range("a", listOf(3 to 5), RangeKind.Bar).swatch)
    }

    /** Two ranges built alike are one range, and each thing a range is built from tells it from another. */
    @Test
    fun a_range_is_what_it_was_built_from() {
        val rows = listOf(1 to 2)
        val x: (Pair<Int, Int>) -> Any = { "P" }
        val low: (Pair<Int, Int>) -> Number? = { it.first }
        val high: (Pair<Int, Int>) -> Number? = { it.second }
        val one = RangeSeries("a", "A", rows, x, low, high)
        assertEquals(one, RangeSeries("a", "A", rows, x, low, high))
        assertEquals(one.hashCode(), RangeSeries("a", "A", rows, x, low, high).hashCode())
        val others = listOf(
            RangeSeries("b", "A", rows, x, low, high),
            RangeSeries("a", "B", rows, x, low, high),
            RangeSeries("a", "A", rows + rows, x, low, high),
            RangeSeries("a", "A", rows, { "Q" }, low, high),
            RangeSeries("a", "A", rows, x, { 0 }, high),
            RangeSeries("a", "A", rows, x, low, { 9 }),
            RangeSeries("a", "A", rows, x, low, high, color = Color.Red),
            RangeSeries("a", "A", rows, x, low, high, kind = RangeKind.Bar),
            RangeSeries("a", "A", rows, x, low, high, curve = ChartCurve.Step),
            RangeSeries("a", "A", rows, x, low, high, lines = false),
            RangeSeries("a", "A", rows, x, low, high, dash = ChartDash.Dashed),
            RangeSeries("a", "A", rows, x, low, high, marker = ChartMarker.Circle),
            RangeSeries("a", "A", rows, x, low, high, fillAlpha = 0.5f),
            RangeSeries("a", "A", rows, x, low, high, axis = ChartYAxis.Second),
            RangeSeries("a", "A", rows, x, low, high, labels = ChartDataLabels())
        )
        others.forEach { assertNotEquals<ChartSeries>(one, it) }
        assertEquals("RangeSeries(key=a, name=A, points=1)", one.toString())
    }

    /** A band's tint is a share of its colour: from none of it to all of it, and nothing else. */
    @Test
    fun a_band_s_tint_is_a_share_of_its_colour() {
        val rows = listOf(1 to 2)
        val tinted = { alpha: Float ->
            RangeSeries("a", "A", rows, { "P" }, { it.first }, { it.second }, fillAlpha = alpha)
        }
        assertEquals(listOf(0f, 0.5f, 1f), listOf(0f, 0.5f, 1f).map { tinted(it).fillAlpha })
        listOf(-0.01f, 1.01f, Float.NaN).forEach { alpha ->
            assertFailsWith<IllegalArgumentException>("a tint of $alpha") { tinted(alpha) }
        }
    }

    /**
     * A range is handed over as its higher value, with its lower as where it starts, and written as the two with a
     * dash between them, each as the tooltip or the axis writes a value. Any other series starts nowhere of its own.
     */
    @Test
    fun a_range_is_handed_over_with_both_of_its_values() {
        val model = cartesianModel(
            listOf(
                range("r", listOf(1500 to 2500, null to null)),
                LineSeries("l", "Line", listOf(7), x = { "P0" }, y = { it })
            )
        )
        val english = PantrixStrings.English
        val plain = ChartReading(model, null, null, null, null, english)
        val points = pointsAt(0, null, model, standOf(model.runs), plain, PAINT)
        val expected = listOf(
            ChartPoint("r", "r", "P0", "P0", 2500.0, "1,500 – 2,500", OWN_TEAL, from = 1500.0),
            ChartPoint("l", "Line", "P0", "P0", 7.0, "7", OWN_ORANGE)
        )
        assertEquals(expected, points)
        assertNull(points.last().from)
        // A place where the range has no values hands nothing over for it.
        assertEquals(emptyList(), pointsAt(1, null, model, standOf(model.runs), plain, PAINT))
        assertEquals(listOf("r"), pointsAt(0, "r", model, standOf(model.runs), plain, PAINT).map { it.series })
        val told = ChartReading(model, null, ChartAxis(format = { "${it.toInt()}v" }), null, null, english)
        assertEquals("1500v – 2500v", told.textOf(model.runs[0], 0, 2500.0))
        val tipped = ChartReading(model, null, ChartAxis(format = { "v" }), null, { "${it.toInt()}t" }, english)
        assertEquals("1500t – 2500t", tipped.textOf(model.runs[0], 0, 2500.0))
        assertEquals("7t", tipped.textOf(model.runs[1], 0, 7.0))
    }

    /**
     * The tooltip keeps clear of both ends of a range where it has to stand over the place: a range has two levels
     * there, the one it reaches and the one it starts from, where a line has one. A place with no range has none.
     */
    @Test
    fun a_range_has_two_levels_for_the_tooltip_to_keep_clear_of() {
        val model = cartesianModel(
            listOf(
                range("r", listOf(150 to 250, null to null)),
                LineSeries("l", "Line", listOf(7), x = { "P0" }, y = { it })
            )
        )
        val reading = ChartReading(model, null, null, null, null, PantrixStrings.English)
        val parts = ChartParts(model, model.runs, reading, ChartLook(ChartStyle(), PAINT, null))
        assertEquals(listOf(250.0, 150.0, 7.0), parts.levelsAt(0, null).map { it.value })
        assertEquals(listOf(250.0, 150.0), parts.levelsAt(0, "r").map { it.value })
        assertEquals(emptyList(), parts.levelsAt(1, null).map { it.value })
    }

    /**
     * What is drawn at a place, as the levels each mark goes between, which the tooltip weighs where it keeps clear
     * of what it covers: a range from its upper value to its lower, a bar from its end to where it starts, and a
     * point of a line at its value alone, a candle from its close to its opening and its wick from its highest to
     * its lowest. A series with no value at the place has nothing drawn there.
     */
    @Test
    fun what_is_drawn_at_a_place_goes_between_its_levels() {
        val model = cartesianModel(
            listOf(
                range("r", listOf(150 to 250, null to null)),
                BarSeries("b", "Bar", listOf(40, 60).withIndex().toList(), x = { "P${it.index}" }, y = { it.value }),
                LineSeries("l", "Line", listOf(7), x = { "P0" }, y = { it }),
                CandlestickSeries("c", "Candle", listOf(1), { "P0" }, { 100 }, { 360 }, { 60 }, { 300 })
            )
        )
        val reading = ChartReading(model, null, null, null, null, PantrixStrings.English)
        val parts = ChartParts(model, model.runs, reading, ChartLook(ChartStyle(), PAINT, null))

        fun drawn(index: Int): List<List<Double>> = parts.drawnAt(index).map { levels -> levels.map { it.value } }
        // A candle from its close to its opening, and its wick from its highest to its lowest.
        val candle = listOf(300.0, 100.0, 360.0, 60.0)
        assertEquals(listOf(listOf(250.0, 150.0), listOf(40.0, 0.0), listOf(7.0), candle), drawn(0))
        assertEquals(listOf(listOf(60.0, 0.0)), drawn(1))
    }

    /** The tooltip and a screen reader are given a range as its two values, and a press the point that says both. */
    @Test
    fun the_tooltip_a_screen_reader_and_a_press_are_given_both_values() = runComposeUiTest {
        val pressed = mutableListOf<ChartPoint>()
        val state = ChartState()
        setContent {
            TestTheme {
                Visits(
                    series = listOf(range("r", listOf(150 to 250, 100 to 300))),
                    state = state,
                    onSelect = { pressed += it }
                )
            }
        }
        assertEquals("P0: 150 – 250", saidOf(chartPlace(1)))
        assertEquals("P1: 100 – 300", saidOf(chartPlace(2)))
        onNodeWithTag(CHART_PLOT).performMouseInput { moveTo(overPlace(2)) }
        waitForIdle()
        assertEquals(listOf("P1", "r", "100 – 300"), tooltipTexts())
        onNodeWithTag(CHART_PLOT).performMouseInput { click(overPlace(2)) }
        waitForIdle()
        assertEquals(listOf(300.0 to 100.0), pressed.map { it.value to it.from })
        assertEquals(ChartSelection("P1"), state.selection)
    }

    /**
     * Where the series are told apart a pointer is on the band it is between the two lines of, however far each of
     * them is; outside it the band is as far as the nearer of its lines.
     */
    @Test
    fun a_pointer_between_the_two_lines_of_a_band_is_on_it() = runComposeUiTest {
        val state = ChartState()
        val band = range("band", listOf(100 to 200, 100 to 200))
        val line = LineSeries("line", "line", listOf(0, 1), x = { "P$it" }, y = { 250 })
        setContent {
            TestTheme {
                Visits(
                    series = listOf(band, line),
                    modifier = Modifier,
                    yAxis = ChartAxis(min = 0.0, max = 400.0),
                    tooltip = ChartTooltip(shared = false),
                    state = state
                )
            }
        }

        fun nearestAt(value: Int): String? {
            onNodeWithTag(CHART_PLOT).performMouseInput { moveTo(overPlace(2, down = 1f - value / 400f)) }
            waitForIdle()
            return state.selection?.series
        }
        // In the middle of the band, which is nearer the line's level than either of the band's own lines is.
        assertEquals("band", nearestAt(190))
        assertEquals("band", nearestAt(110))
        // Over the band: fifteen from its upper line, and thirty-five from the line.
        assertEquals("band", nearestAt(215))
        // Nearer the line.
        assertEquals("line", nearestAt(235))
        // Under the band, far from both: the band's lower line is the nearer.
        assertEquals("band", nearestAt(20))
    }

    private companion object {
        /** A chart's colours with two series' own and every other one alike. */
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
