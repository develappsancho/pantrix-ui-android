package com.pantrixui.android.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartReading
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartYAxis
import com.pantrixui.android.components.chart.cartesian.Extent
import com.pantrixui.android.components.chart.cartesian.PlotGeometry
import com.pantrixui.android.components.chart.cartesian.PlotMetrics
import com.pantrixui.android.components.chart.cartesian.PlotWords
import com.pantrixui.android.components.chart.cartesian.RunLevels
import com.pantrixui.android.components.chart.cartesian.SeriesRun
import com.pantrixui.android.components.chart.cartesian.Tally
import com.pantrixui.android.components.chart.cartesian.ValueScale
import com.pantrixui.android.components.chart.cartesian.WaterfallSeries
import com.pantrixui.android.components.chart.cartesian.at
import com.pantrixui.android.components.chart.cartesian.barSlots
import com.pantrixui.android.components.chart.cartesian.cartesianModel
import com.pantrixui.android.components.chart.cartesian.connectorsOf
import com.pantrixui.android.components.chart.cartesian.extentOf
import com.pantrixui.android.components.chart.cartesian.hasBars
import com.pantrixui.android.components.chart.cartesian.levelsOf
import com.pantrixui.android.components.chart.cartesian.plotGeometry
import com.pantrixui.android.components.chart.cartesian.pointsAt
import com.pantrixui.android.components.chart.cartesian.signed
import com.pantrixui.android.components.chart.cartesian.standOf
import com.pantrixui.android.components.chart.cartesian.standsOnNought
import com.pantrixui.android.components.chart.cartesian.tallied
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A series of steps: how its steps are counted and its totals made before anything is drawn, where the lines
 * between its bars run, and what it hands to a tooltip, a screen reader and a press.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartWaterfallTest {
    /** A row of a waterfall: what it is called, what it adds, and whether it is a total. */
    private class Move(
        val name: String,
        val amount: Number?,
        val total: Boolean = false
    )

    private fun waterfall(
        moves: List<Move>,
        key: String = "w",
        connectors: Boolean = true
    ): ChartSeries = WaterfallSeries(
        key = key,
        name = "Cash",
        data = moves,
        x = { it.name },
        y = { it.amount },
        total = { it.total },
        connectors = connectors
    )

    /** Steps with the amounts [amounts] at the places P0, P1 and so on, where `null` is a total of what came before. */
    private fun steps(vararg amounts: Number?): ChartSeries =
        waterfall(amounts.mapIndexed { index, amount -> Move("P$index", amount, total = amount == null) })

    private fun runs(vararg series: ChartSeries): List<SeriesRun> = cartesianModel(series.toList()).runs

    private fun levels(series: ChartSeries): RunLevels = levelsOf(runs(series)).single()

    /**
     * Beside the place that is pointed at, the tooltip stands at the end of the plot that it covers less of the
     * steps under it at: at the foot where the steps stand high, and at the top where they stand low or where both
     * ends are as clear.
     */
    @Test
    fun the_tooltip_stands_at_the_end_the_steps_under_it_leave_clear() = runComposeUiTest {
        var series by mutableStateOf(steps(300, 40, -30, 50, 20, -10))
        val state = ChartState()
        setContent {
            TestTheme {
                Visits(listOf(series), yAxis = ChartAxis(min = 0.0, max = 400.0), legend = null, state = state)
            }
        }
        state.selection = ChartSelection("P1")
        waitForIdle()
        val plot = boundsOf(CHART_PLOT)
        val middle = (plot.top + plot.bottom) / 2

        fun middleOfTheCard(): Dp = boundsOf(CHART_TOOLTIP).let { (it.top + it.bottom) / 2 }
        assertTrue(middleOfTheCard() > middle, "the steps stand high, the card at the foot: ${boundsOf(CHART_TOOLTIP)}")
        series = steps(20, 40, -30, 50, 20, -10)
        waitForIdle()
        assertTrue(middleOfTheCard() < middle, "the steps stand low, the card at the top: ${boundsOf(CHART_TOOLTIP)}")
    }

    /**
     * A step takes the count on by its value, and one with no value by nothing. A total with no value of its own is
     * given what the count has come to; one that has a value is where the count starts again.
     */
    @Test
    fun the_steps_are_counted_and_the_totals_given_what_they_come_to() {
        val values = mutableListOf<Double?>(200.0, -100.0, null, 300.0, null, 50.0, 10.0, null)
        val tallies = tallied(values, totals = setOf(2, 5, 7))
        val expected = listOf(
            Tally.Step,
            Tally.Step,
            Tally.Sum,
            Tally.Step,
            Tally.Step,
            Tally.Reset,
            Tally.Step,
            Tally.Sum
        )
        assertEquals(expected, tallies)
        assertEquals(listOf(200.0, -100.0, 100.0, 300.0, null, 50.0, 10.0, 60.0), values)
        // A total before any step comes to nothing, and a waterfall with no total has only steps.
        val first = mutableListOf<Double?>(null, 5.0)
        assertEquals(listOf(Tally.Sum, Tally.Step), tallied(first, totals = setOf(0)))
        assertEquals(listOf<Double?>(0.0, 5.0), first)
        assertEquals(listOf(Tally.Step, Tally.Step), tallied(mutableListOf(1.0, null), totals = emptySet()))
        // A step with no value takes the count nowhere: the total after it is what the step before it came to.
        val past = mutableListOf<Double?>(5.0, null, null)
        tallied(past, totals = setOf(2))
        assertEquals(listOf<Double?>(5.0, null, 5.0), past)
    }

    /**
     * The model keeps what each place of a waterfall is, and gives a total with no value what the steps before it
     * come to. A waterfall keeps no lower values, as a range does, and any other series no tally.
     */
    @Test
    fun the_model_keeps_what_each_place_of_a_waterfall_is() {
        val moves = listOf(Move("Open", 100, total = true), Move("In", 50), Move("Out", -30), Move("Close", null, true))
        val run = runs(waterfall(moves)).single()
        assertEquals(listOf(100.0, 50.0, -30.0, 120.0), run.values)
        assertEquals(listOf(Tally.Reset, Tally.Step, Tally.Step, Tally.Sum), run.tallies)
        assertNull(run.bases)
        assertNull(runs(BarSeries("b", "b", listOf(1), x = { "P0" }, y = { it })).single().tallies)
        // A series that is told of no totals has none.
        val plain = WaterfallSeries("w", "w", listOf(5, null), x = { "P$it" }, y = { it })
        assertEquals(listOf(Tally.Step, Tally.Step), runs(plain).single().tallies)
        assertEquals(listOf(5.0, null), runs(plain).single().values)
    }

    /** Of two rows that name a place the later counts, for whether the place is a total too. */
    @Test
    fun the_later_of_two_rows_says_whether_a_place_is_a_total() {
        val stepLast = listOf(Move("A", 10), Move("B", null, total = true), Move("B", 5))
        assertEquals(listOf(Tally.Step, Tally.Step), runs(waterfall(stepLast)).single().tallies)
        assertEquals(listOf(10.0, 5.0), runs(waterfall(stepLast)).single().values)
        val totalLast = listOf(Move("A", 10), Move("B", 5), Move("B", null, total = true))
        assertEquals(listOf(Tally.Step, Tally.Sum), runs(waterfall(totalLast)).single().tallies)
        assertEquals(listOf(10.0, 10.0), runs(waterfall(totalLast)).single().values)
    }

    /**
     * A step starts where the count stands and reaches what it takes the count to; a total stands on nought and
     * reaches what the count has come to, or its own value, from which the count goes on. A step with no value has
     * no bar, and the count goes on past it.
     */
    @Test
    fun a_step_starts_where_the_one_before_it_ended() {
        val moves = listOf(
            Move("P0", 200),
            Move("P1", -100),
            Move("P2", null, total = true),
            Move("P3", 300),
            Move("P4", null),
            Move("P5", 50, total = true),
            Move("P6", 10),
            Move("P7", null, total = true)
        )
        val stood = levels(waterfall(moves))
        assertEquals(listOf(0.0, 200.0, 0.0, 100.0, 400.0, 0.0, 50.0, 0.0), stood.from)
        assertEquals(listOf(200.0, 100.0, 100.0, 400.0, null, 50.0, 60.0, 60.0), stood.to)
        assertTrue(stood.outer.all { it })
        assertTrue(stood.floats)
        assertEquals(stood.to, standOf(runs(waterfall(moves))).levels.single().to)
        // The step after one with no value starts where the one before that ended, and not a whit higher.
        val past = levels(waterfall(listOf(Move("A", 100), Move("B", null), Move("C", 50))))
        assertEquals(listOf(0.0, 100.0, 100.0), past.from)
        assertEquals(listOf(100.0, null, 150.0), past.to)
    }

    /**
     * While the steps are on their way a total with no value of its own reaches what they come to as they are then,
     * and not what it is going to: its bar stays level with the end of the step before it.
     */
    @Test
    fun a_total_stays_level_with_the_steps_while_they_are_on_their_way() {
        val own = runs(steps(200, -100, null))
        assertEquals(listOf(200.0, -100.0, 100.0), own.single().values)
        val (moving) = levelsOf(own, values = listOf(listOf(100.0, -50.0, 999.0)))
        assertEquals(listOf(0.0, 100.0, 0.0), moving.from)
        assertEquals(listOf<Double?>(100.0, 50.0, 50.0), moving.to)
        // A total that names its own value is drawn at the value it has then, and the count goes on from it.
        val opening = runs(waterfall(listOf(Move("Open", 80, total = true), Move("In", 20))))
        val (opened) = levelsOf(opening, values = listOf(listOf(40.0, 20.0)))
        assertEquals(listOf(0.0, 40.0), opened.from)
        assertEquals(listOf<Double?>(40.0, 60.0), opened.to)
    }

    /**
     * The axis of a waterfall goes as far as its steps reach, up and down, and takes nought in: its totals stand
     * on it. A waterfall is a series of bars, a patch of colour in the legend, and stands on no stack.
     */
    @Test
    fun the_axis_of_a_waterfall_goes_as_far_as_its_steps_reach() {
        assertEquals(Extent(-200.0, 100.0), extentOf(runs(steps(100, -300, 50))))
        assertEquals(Extent(100.0, 400.0), extentOf(runs(steps(200, -100, null, 300))))
        assertNull(extentOf(runs(waterfall(listOf(Move("P0", null))))))
        val series = steps(1)
        assertTrue(series.standsOnNought)
        assertTrue(series.hasBars)
        assertEquals(Swatch(patch = true), series.swatch)
        assertNull(series.stack)
        val slots = barSlots(runs(BarSeries("b", "b", listOf(1), x = { "P0" }, y = { it }), series))
        assertEquals(listOf(0, 1), listOf("b", "w").map(slots::of))
    }

    /** Two waterfalls built alike are one series, and each thing one is built from tells it from another. */
    @Test
    fun a_waterfall_is_what_it_was_built_from() {
        val rows = listOf(1, 2)
        val x: (Int) -> Any = { "P$it" }
        val y: (Int) -> Number? = { it }
        val total: (Int) -> Boolean = { it > 1 }
        val one = WaterfallSeries("a", "A", rows, x, y, total)
        assertEquals(one, WaterfallSeries("a", "A", rows, x, y, total))
        assertEquals(one.hashCode(), WaterfallSeries("a", "A", rows, x, y, total).hashCode())
        val others = listOf(
            WaterfallSeries("b", "A", rows, x, y, total),
            WaterfallSeries("a", "B", rows, x, y, total),
            WaterfallSeries("a", "A", rows + rows, x, y, total),
            WaterfallSeries("a", "A", rows, { "Q" }, y, total),
            WaterfallSeries("a", "A", rows, x, { 0 }, total),
            WaterfallSeries("a", "A", rows, x, y),
            WaterfallSeries("a", "A", rows, x, y, total, color = Color.Red),
            WaterfallSeries("a", "A", rows, x, y, total, connectors = false),
            WaterfallSeries("a", "A", rows, x, y, total, axis = ChartYAxis.Second),
            WaterfallSeries("a", "A", rows, x, y, total, labels = ChartDataLabels())
        )
        others.forEach { assertNotEquals<ChartSeries>(one, it) }
        assertEquals("WaterfallSeries(key=a, name=A, points=2)", one.toString())
    }

    /**
     * A step is drawn in the colour of the way it goes, up or down, and a total in its series' own; so is any other
     * series, and a place with no value.
     */
    @Test
    fun a_step_is_drawn_in_the_colour_of_the_way_it_goes() {
        val stood = levels(steps(200, -100, null, 0, 300))
        val colours = (0..4).map { PAINT.at(stood, it) }
        assertEquals(listOf(OWN_BROWN, OWN_PINK, OWN_TEAL, OWN_BROWN, OWN_BROWN), colours)
        val none = levels(waterfall(listOf(Move("P0", null))))
        assertEquals(OWN_TEAL, PAINT.at(none, 0))
        assertEquals(OWN_TEAL, PAINT.at(none, 5))
        val orange = WaterfallSeries(
            "w",
            "w",
            listOf(1),
            x = { "P" },
            y = { null },
            total = { true },
            color = OWN_ORANGE
        )
        val named = levels(orange)
        assertEquals(OWN_ORANGE, PAINT.at(named, 0))
        val (bars) = levelsOf(runs(BarSeries("b", "b", listOf(-4), x = { "P0" }, y = { it })))
        assertEquals(OWN_TEAL, PAINT.at(bars, 0))
    }

    /** What a step adds is written with a plus before it; what it takes away has its own sign, and nought none. */
    @Test
    fun a_step_that_adds_is_written_with_a_plus() {
        assertEquals("+5", signed("5", 2.0))
        assertEquals("+1", signed("1", 1.0))
        assertEquals("+0.5", signed("0.5", 0.5))
        assertEquals("-5", signed("-5", -2.0))
        assertEquals("0", signed("0", 0.0))
    }

    /**
     * A step is handed over as what it adds, with the level it starts from, and written with its sign; a total as
     * what it comes to, with no level of its own. Each in the colour it is drawn in.
     */
    @Test
    fun a_step_is_handed_over_with_the_level_it_starts_from() {
        val model = cartesianModel(listOf(steps(200, -100, null, 50)))
        val english = PantrixStrings.English
        val plain = ChartReading(model, null, null, null, null, english)
        val stand = standOf(model.runs)
        val handed = (0..3).map { pointsAt(it, null, model, stand, plain, PAINT).single() }
        val expected = listOf(
            ChartPoint("w", "Cash", "P0", "P0", 200.0, "+200", OWN_BROWN, from = 0.0),
            ChartPoint("w", "Cash", "P1", "P1", -100.0, english.decimal(-100), OWN_PINK, from = 200.0),
            ChartPoint("w", "Cash", "P2", "P2", 100.0, "100", OWN_TEAL),
            ChartPoint("w", "Cash", "P3", "P3", 50.0, "+50", OWN_BROWN, from = 100.0)
        )
        assertEquals(expected, handed)
        assertNull(handed[2].from)
        val told = ChartReading(model, null, ChartAxis(format = { "${it.toInt()}v" }), null, null, english)
        assertEquals("+200v", told.textOf(model.runs[0], 0, 200.0))
        assertEquals("-100v", told.textOf(model.runs[0], 1, -100.0))
        assertEquals("100v", told.textOf(model.runs[0], 2, 100.0))
    }

    /**
     * A line leads from the side of each bar that faces the next to the side of the next that faces it, at the
     * level the first has reached: where a step after it starts, and what a total after it comes to.
     */
    @Test
    fun a_line_leads_from_the_end_of_each_bar_to_the_next() {
        val stood = levels(steps(200, -100, null, 300))
        val lines = geometry().connectorsOf(stood, slot = 0, slots = 1)
        val expected = listOf(
            Offset(85f, 100f) to Offset(115f, 100f),
            Offset(185f, 150f) to Offset(215f, 150f),
            Offset(285f, 150f) to Offset(315f, 150f)
        )
        assertEquals(expected, lines)
        // Laid out from the right, the bars stand the other way about, and so do the sides that face each other.
        val mirrored = geometry(rtl = true).connectorsOf(stood, slot = 0, slots = 1)
        assertEquals(Offset(315f, 100f) to Offset(285f, 100f), mirrored.first())
        assertEquals(3, mirrored.size)
        // Beside another series' bars each waterfall's lines run between its own.
        val beside = geometry().connectorsOf(stood, slot = 1, slots = 2)
        assertEquals(Offset(85f, 100f) to Offset(150f, 100f), beside.first())
    }

    /**
     * Only a bar that is drawn has a line to it or from it: a step of nothing and a row with no value are passed
     * over. No line leads to a total that names its own value, and one leads on from it.
     */
    @Test
    fun a_line_passes_over_what_has_no_bar_and_stops_before_a_new_count() {
        val over = geometry().connectorsOf(levels(steps(200, 0, 100)), slot = 0, slots = 1)
        assertEquals(listOf(Offset(85f, 100f) to Offset(215f, 100f)), over)
        val missing = listOf(Move("P0", 200), Move("P1", null), Move("P2", 100))
        assertEquals(over, geometry().connectorsOf(levels(waterfall(missing)), slot = 0, slots = 1))
        val again = listOf(Move("P0", 200), Move("P1", 100, total = true), Move("P2", 100))
        val counted = geometry().connectorsOf(levels(waterfall(again)), slot = 0, slots = 1)
        assertEquals(listOf(Offset(185f, 150f) to Offset(215f, 150f)), counted)
        assertEquals(emptyList(), geometry().connectorsOf(levels(steps(200)), slot = 0, slots = 1))
    }

    /** The tooltip and a screen reader are given a step with its sign and a total as it is; a press the point. */
    @Test
    fun the_tooltip_a_screen_reader_and_a_press_are_given_the_steps() = runComposeUiTest {
        val pressed = mutableListOf<ChartPoint>()
        val state = ChartState()
        setContent {
            TestTheme {
                Visits(series = listOf(steps(200, -100, null)), state = state, onSelect = { pressed += it })
            }
        }
        val minus = PantrixStrings.English.decimal(-100)
        assertEquals(listOf("P0: +200", "P1: $minus", "P2: 100"), (1..3).map { saidOf(chartPlace(it)) })
        onNodeWithTag(CHART_PLOT).performMouseInput { moveTo(overPlace(1)) }
        waitForIdle()
        assertEquals(listOf("P0", "Cash", "+200"), tooltipTexts())
        onNodeWithTag(CHART_PLOT).performMouseInput { click(overPlace(2)) }
        waitForIdle()
        assertEquals(listOf(Triple("w", -100.0, 200.0)), pressed.map { Triple(it.series, it.value, it.from) })
        assertEquals(ChartSelection("P1"), state.selection)
        // A chart of one waterfall has no legend, and a screen reader is told it by its series' name.
        onNodeWithTag(chartLegend("w")).assertDoesNotExist()
        assertEquals("Chart: Cash", saidOf(CHART_PLOT))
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
        /** A chart's colours with two series' own, the two ways a step goes, and every other one alike. */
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
