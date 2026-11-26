package com.pantrixui.android.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.chart.area.PantrixAreaChart
import com.pantrixui.android.components.chart.bar.PantrixBarChart
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartParts
import com.pantrixui.android.components.chart.cartesian.ChartReading
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartStacking
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.chart.cartesian.ChartYAxis
import com.pantrixui.android.components.chart.cartesian.Extent
import com.pantrixui.android.components.chart.cartesian.ValueScale
import com.pantrixui.android.components.chart.cartesian.cartesianModel
import com.pantrixui.android.components.chart.cartesian.extentOf
import com.pantrixui.android.components.chart.cartesian.levelsOf
import com.pantrixui.android.components.chart.cartesian.sharesOn
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * What a stack says of itself: what it comes to at a place, in the tooltip and to a screen reader, and, stacked by
 * shares, each value as its part of the whole, along the axis, in the tooltip and at its mark.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartStackingTest {
    /** A series of bars with [values] at the places `P0`, `P1` and on, in [stack]. */
    private fun bars(
        key: String,
        values: List<Number?>,
        stack: String? = null,
        labels: ChartDataLabels? = null,
        axis: ChartYAxis = ChartYAxis.First
    ): ChartSeries {
        val rows = values.withIndex().toList()
        return BarSeries(key, key, rows, { "P${it.index}" }, { it.value }, stack = stack, axis = axis, labels = labels)
    }

    /** The parts of a chart of [series], all of them shown, its stacks by shares where [percent] says so. */
    private fun parts(
        series: List<ChartSeries>,
        percent: Boolean = false,
        yAxis: ChartAxis? = null
    ): ChartParts {
        val model = cartesianModel(series)
        val reading = ChartReading(model, null, yAxis, null, null, PantrixStrings.English, model.sharesOn(percent))
        return ChartParts(model, model.runs, reading, ChartLook(ChartStyle(), PAINT, null), percent = percent)
    }

    /**
     * Stacked by their shares, the series of a stack stand as their parts of what the stack comes to at each place,
     * the part of a value under nought under nought; a stack that comes to nought stands at nought, and a series by
     * itself stands as its values.
     */
    @Test
    fun a_stack_by_shares_stands_as_its_parts_of_the_whole() {
        val model = cartesianModel(
            listOf(
                bars("a", listOf(1, 3, 0, 6), stack = "s"),
                bars("b", listOf(3, -1, 0, null), stack = "s"),
                bars("alone", listOf(5, 5, 5, 5))
            )
        )
        val (a, b, alone) = levelsOf(model.runs, percent = true)
        assertEquals(listOf<Double?>(0.25, 0.75, 0.0, 1.0), a.to)
        assertEquals(0.25 to 1.0, b.from[0] to b.to[0])
        assertEquals(0.0 to -0.25, b.from[1] to b.to[1], "a value under nought from nought down")
        assertEquals(0.0, b.to[2], "a stack of nought")
        assertEquals(listOf<Double?>(5.0, 5.0, 5.0, 5.0), alone.to)
        val (plainA) = levelsOf(model.runs)
        assertEquals(listOf<Double?>(1.0, 3.0, 0.0, 6.0), plainA.to, "stacked by their values they are their values")
        // A stack that comes to a whole one, or less, is a whole share all the same.
        val small = cartesianModel(listOf(bars("a", listOf(0.25, 0.1), stack = "s"), bars("b", listOf(0.75, 0.1), "s")))
        assertEquals(listOf<Double?>(1.0, 1.0), levelsOf(small.runs, percent = true)[1].to)
    }

    /** Stacked by shares, the axis is made for the shares: a whole at its top, and the part under nought under it. */
    @Test
    fun the_extent_of_a_stack_by_shares_is_of_its_shares() {
        val runs = cartesianModel(listOf(bars("a", listOf(1, 3), stack = "s"), bars("b", listOf(3, -1), stack = "s")))
            .runs
        assertEquals(Extent(least = -0.25, most = 1.0), extentOf(runs, percent = true))
        assertEquals(Extent(least = -1.0, most = 4.0), extentOf(runs))
    }

    /**
     * The tooltip of a place and what a screen reader is told of it end a stack in what it comes to there, in the
     * theme's words. Bars side by side have no total, nor a tooltip that tells the series apart.
     */
    @Test
    fun a_stack_ends_in_its_total() = runComposeUiTest {
        var stack by mutableStateOf<String?>("all")
        var locale by mutableStateOf(PantrixLocale.English)
        var tooltip by mutableStateOf(ChartTooltip())
        val state = ChartState().also { it.selection = ChartSelection("Feb") }
        setContent {
            TestTheme(locale = locale) {
                Visits(series = visitBars(stack = stack), tooltip = tooltip, state = state)
            }
        }
        assertEquals("Feb: Mobile 80, Desktop 300, Total 380", saidOf(chartPlace(2)))
        assertEquals(listOf("Feb", "Mobile", "80", "Desktop", "300", "Total", "380"), tooltipTexts())
        locale = PantrixLocale.Turkish
        waitForIdle()
        assertEquals(listOf("Feb", "Mobile", "80", "Desktop", "300", "Toplam", "380"), tooltipTexts())
        locale = PantrixLocale.English
        tooltip = ChartTooltip(shared = false)
        state.selection = ChartSelection("Feb", series = "mobile")
        waitForIdle()
        assertEquals(listOf("Feb", "Mobile", "80"), tooltipTexts(), "the value of one series alone")
        tooltip = ChartTooltip()
        stack = null
        waitForIdle()
        assertEquals("Feb: Desktop 300, Mobile 80", saidOf(chartPlace(2)))
        assertEquals(listOf("Feb", "Desktop", "300", "Mobile", "80"), tooltipTexts())
    }

    /**
     * Each stack ends in its own total, after its last value, and a series by itself stands between them as it is
     * given. A stack that has one value at a place has no total there: the value is what it comes to. A total is of
     * no series, in no colour of its own.
     */
    @Test
    fun each_stack_has_a_total_of_its_own() {
        val parts = parts(
            listOf(
                bars("a", listOf(1, 1), stack = "s"),
                bars("alone", listOf(5, 5)),
                bars("b", listOf(2, null), stack = "s"),
                bars("c", listOf(10, 10), stack = "t"),
                bars("d", listOf(20, 20), stack = "t")
            )
        )

        fun rows(index: Int): List<String> = parts.rowsAt(index, null).map { "${it.name} ${it.text}" }
        assertEquals(listOf("b 2", "a 1", "Total 3", "alone 5", "d 20", "c 10", "Total 30"), rows(0))
        assertEquals(listOf("a 1", "alone 5", "d 20", "c 10", "Total 30"), rows(1))
        val total = parts.rowsAt(0, null)[2]
        assertEquals(listOf<Any>("", "P0", "P0", 3.0), listOf(total.series, total.x, total.label, total.value))
        assertEquals(Color.Unspecified, total.color)
        assertEquals(listOf("b 2"), parts.rowsAt(0, "b").map { "${it.name} ${it.text}" }, "one series' value alone")
    }

    /** A total is written as the stack's axis writes its values, as each of its values is: the second's its own way. */
    @Test
    fun a_total_is_written_as_the_axis_writes() {
        val model = cartesianModel(
            listOf(
                bars("a", listOf(1500), stack = "s"),
                bars("b", listOf(500), stack = "s"),
                bars("c", listOf(20), stack = "t", axis = ChartYAxis.Second),
                bars("d", listOf(30), stack = "t", axis = ChartYAxis.Second)
            )
        )
        val first = ChartAxis(format = { "${it.roundToInt()} u" })
        val second = ChartAxis(format = { "${it.roundToInt()} s" })
        val reading = ChartReading(model, null, first, second, null, PantrixStrings.English)
        val parts = ChartParts(model, model.runs, reading, ChartLook(ChartStyle(), PAINT, null))
        assertEquals(
            listOf("500 u", "1500 u", "2000 u", "30 s", "20 s", "50 s"),
            parts.rowsAt(0, null).map { it.text }
        )
    }

    /**
     * Stacked by shares, the tooltip and a screen reader tell each value of a stack with its share after it, and
     * its total as the values come to; a series by itself is told as itself.
     */
    @Test
    fun a_value_of_a_stack_by_shares_is_told_with_its_share() = runComposeUiTest {
        val state = ChartState().also { it.selection = ChartSelection("Feb") }
        setContent {
            TestTheme {
                Visits(series = visitBars(stack = "all"), stacking = ChartStacking.Percent, state = state)
            }
        }
        assertEquals(
            listOf("Feb", "Mobile", "80 (21%)", "Desktop", "300 (79%)", "Total", "380"),
            tooltipTexts()
        )
        assertEquals("Feb: Mobile 80 (21%), Desktop 300 (79%), Total 380", saidOf(chartPlace(2)))
        val parts = parts(
            listOf(bars("a", listOf(1), stack = "s"), bars("b", listOf(-3), stack = "s"), bars("c", listOf(7))),
            percent = true
        )
        assertEquals(listOf("1 (25%)", "-3 (75%)", "-2", "7"), parts.rowsAt(0, null).map { it.text })
    }

    /**
     * Beside an axis that reads stacks by shares, a value is written as a share of a hundred, with its sign and with
     * as many digits as its marks need; an axis that writes its own way writes so, and the other axis as it does.
     */
    @Test
    fun an_axis_of_shares_writes_shares() {
        val model = cartesianModel(listOf(bars("a", listOf(1), stack = "s")))
        assertEquals(setOf(ChartYAxis.First), model.sharesOn(true))
        assertEquals(emptySet(), model.sharesOn(false))
        val strings = PantrixStrings.English
        val reading = ChartReading(model, null, null, null, null, strings, setOf(ChartYAxis.First))
        val quarters = ValueScale(0.0, 1.0, 0.25, listOf(0.0, 0.25, 0.5, 0.75, 1.0))
        assertEquals("25%", reading.mark(quarters, 0.25))
        assertEquals("-50%", reading.mark(quarters, -0.5))
        val fine = ValueScale(0.0, 0.1, 0.025, listOf(0.0, 0.025, 0.05, 0.075, 0.1))
        assertEquals("2.5%", reading.mark(fine, 0.025))
        assertEquals("12%" to "12.3%", reading.mark(quarters, 0.123) to reading.mark(fine, 0.123), "no more digits")
        assertEquals("0.25", reading.mark(quarters, 0.25, ChartYAxis.Second), "the other axis writes its values")
        val own = ChartReading(model, null, ChartAxis(format = { "own" }), null, null, strings, setOf(ChartYAxis.First))
        assertEquals("own", own.mark(quarters, 0.25))
    }

    /**
     * At its mark a value of a stack by shares is written as its share, as its labels say where they say how, and
     * a series by itself as its value. A stack's total is written in the theme's language there, for it is no
     * share; stacked by their values, as the labels say.
     */
    @Test
    fun a_label_of_a_stack_by_shares_is_its_share() {
        val own = ChartDataLabels(format = { "<${(it * 100).roundToInt()}>" })
        val series = listOf(
            bars("a", listOf(1), stack = "s", labels = ChartDataLabels()),
            bars("b", listOf(3), stack = "s", labels = own),
            bars("c", listOf(70_000), labels = ChartDataLabels())
        )
        val shares = parts(series, percent = true)
        assertEquals("25%", shares.labelOf(series[0], 0, 1.0))
        assertEquals("<75>", shares.labelOf(series[1], 0, 3.0))
        assertEquals("70K", shares.labelOf(series[2], 0, 70_000.0))
        assertEquals("4", shares.totalOf(series[1], 4.0))
        val values = parts(series)
        assertEquals("1", values.labelOf(series[0], 0, 1.0))
        assertEquals("<400>", values.totalOf(series[1], 4.0))
    }

    /** The short bar chart and the short area chart stack by shares as they are told. */
    @Test
    fun a_short_chart_stacks_by_shares() = runComposeUiTest {
        var area by mutableStateOf(false)
        val state = ChartState().also { it.selection = ChartSelection("Feb") }
        val values = listOf(
            ChartValue<MonthOfVisits>("desktop", "Desktop") { it.desktop },
            ChartValue("mobile", "Mobile") { it.mobile }
        )
        setContent {
            TestTheme {
                if (area) {
                    PantrixAreaChart(
                        data = FOUR_MONTHS,
                        x = { it.name },
                        values = values,
                        stacked = true,
                        stacking = ChartStacking.Percent,
                        state = state,
                        tagKey = "visits"
                    )
                } else {
                    PantrixBarChart(
                        data = FOUR_MONTHS,
                        x = { it.name },
                        values = values,
                        stacked = true,
                        stacking = ChartStacking.Percent,
                        state = state,
                        tagKey = "visits"
                    )
                }
            }
        }
        assertEquals("Feb: Mobile 80 (21%), Desktop 300 (79%), Total 380", saidOf(chartPlace(2)))
        area = true
        waitForIdle()
        assertEquals("Feb: Mobile 80 (21%), Desktop 300 (79%), Total 380", saidOf(chartPlace(2)))
    }

    private companion object {
        /** A chart's colours, each alike: what they are says nothing here. */
        val PAINT = ChartPaint(
            series = listOf(Color.Red),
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
            rising = Color.Red,
            falling = Color.Red
        )
    }
}
