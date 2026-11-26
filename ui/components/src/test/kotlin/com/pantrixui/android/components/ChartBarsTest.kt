package com.pantrixui.android.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.bar.PantrixBarChart
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.chart.cartesian.ChartYAxis
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.foundation.l10n.PantrixLocale
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * A chart with bars as it is laid out, pointed at and said: the bands of its places, a pointer on a bar, the arrows
 * of a stack, and what a tooltip that has words of its own, or no room beside the place, does.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartBarsTest {
    /**
     * A chart that has bars gives each place a band: its strips are as wide as one another, side by side. It keeps
     * them with a line among the bars and with the bars taken out by the legend; a chart of lines alone has points,
     * and its first strip is half as wide as its second.
     */
    @Test
    fun a_chart_with_bars_gives_each_place_a_band() = runComposeUiTest {
        var series by mutableStateOf(visitBars())
        val state = ChartState()
        setContent { TestTheme { Visits(series = series, state = state) } }

        fun strips() = (1..4).map { boundsOf(chartPlace(it)) }

        fun bands(): Boolean {
            val widths = strips().map { it.right - it.left }
            val sideBySide = strips().zipWithNext().all { (one, next) -> (next.left - one.right) in HAIR }
            return sideBySide && widths.all { (it - widths.first()) in HAIR }
        }
        assertTrue(bands(), "bars: ${strips()}")
        series = listOf(visitBars()[0], visitSeries()[1])
        waitForIdle()
        assertTrue(bands(), "bars and a line: ${strips()}")
        state.toggle("desktop")
        waitForIdle()
        assertTrue(bands(), "the bars out of sight: ${strips()}")
        series = visitSeries()
        waitForIdle()
        val points = strips().map { it.right - it.left }
        assertTrue((points[0] * 2 - points[1]) in HAIR, "lines: ${strips()}")
    }

    /**
     * A stack is drawn as what it comes to and said as what it is made of: each series' own value at the place, from
     * the top of the stack down, as it is seen. The legend keeps the order the series are given in.
     */
    @Test
    fun a_stack_says_each_series_own_value() = runComposeUiTest {
        val state = ChartState().also { it.selection = ChartSelection("Feb") }
        setContent { TestTheme { Visits(series = visitBars(stack = "all"), state = state) } }
        assertEquals("Feb: Mobile 80, Desktop 300, Total 380", saidOf(chartPlace(2)))
        assertEquals(listOf("Feb", "Mobile", "80", "Desktop", "300", "Total", "380"), tooltipTexts())
        val legend = listOf("desktop", "mobile").map { boundsOf(chartLegend(it)).left }
        assertTrue(legend[0] < legend[1], "legend: $legend")
    }

    /**
     * Where the tooltip tells the series apart, a pointer on a bar points at that bar's series, however low on the
     * bar it is, and beside a bar at the bar nearest it. From the right the bars of a place stand the other way.
     */
    @Test
    fun a_pointer_on_a_bar_points_at_its_series() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)
        val state = ChartState()
        setContent {
            TestTheme(locale = locale) {
                Visits(series = visitBars(), tooltip = ChartTooltip(shared = false), state = state)
            }
        }

        /** Over the second place, [aside] of its middle, and [down] of the way down the plot. */
        fun over(
            aside: Dp,
            down: Float = 0.9f
        ): Offset = overPlace(2, down).let { it.copy(x = it.x + with(density) { aside.toPx() }) }

        fun pointedWith(at: Offset): ChartSelection? {
            plot().performMouseInput { moveTo(at) }
            waitForIdle()
            return state.selection
        }
        // The desktop's bar is the first of the two, and reaches 300; the phone's is the second, and reaches 80.
        assertEquals(ChartSelection("Feb", series = "desktop"), pointedWith(over((-16).dp)))
        assertEquals(ChartSelection("Feb", series = "mobile"), pointedWith(over(16.dp)))
        // High over the phone's short bar the desktop's is the nearer: a little to the side, not a long way down.
        assertEquals(ChartSelection("Feb", series = "desktop"), pointedWith(over(16.dp, down = 0.3f)))
        // Just over the phone's bar, by its edge at the desktop's: the desktop's bar, eight dp to the side, is
        // nearer than the phone's top, eighteen dp down.
        val overTheShort = over(7.dp, down = 0.8f).let { it.copy(y = it.y - with(density) { 18.dp.toPx() }) }
        assertEquals(ChartSelection("Feb", series = "desktop"), pointedWith(overTheShort))
        locale = PantrixLocale.Arabic
        waitForIdle()
        assertEquals(ChartSelection("Feb", series = "desktop"), pointedWith(over(16.dp)))
        assertEquals(ChartSelection("Feb", series = "mobile"), pointedWith(over((-16).dp)))
    }

    /**
     * A line over bars is pointed at where the pointer is on its point, which is as large as the mark a pointed
     * value has, and elsewhere on a bar the bar is. Of the two on one spot it is the one drawn later, which is on
     * top.
     */
    @Test
    fun a_line_over_bars_is_pointed_at_on_its_point() = runComposeUiTest {
        var series by mutableStateOf(listOf(visitBars()[0], visitSeries()[1]))
        val state = ChartState()
        setContent {
            TestTheme {
                Visits(
                    series = series,
                    yAxis = ChartAxis(min = 0.0, max = 400.0),
                    tooltip = ChartTooltip(shared = false),
                    state = state
                )
            }
        }

        fun pointedWith(at: Offset): ChartSelection? {
            plot().performMouseInput { moveTo(at) }
            waitForIdle()
            return state.selection
        }
        // At the second place the bar reaches 300 and the line passes at 80, four fifths of the way down: on the bar.
        val onTheLine = overPlace(2, down = 0.8f)

        fun above(by: Dp): Offset = onTheLine.copy(y = onTheLine.y - with(density) { by.toPx() })
        assertEquals(ChartSelection("Feb", series = "mobile"), pointedWith(onTheLine))
        assertEquals(ChartSelection("Feb", series = "desktop"), pointedWith(overPlace(2, down = 0.5f)))
        // The mark is ten dp across: a little under five from its middle is on it, and twelve is on the bar.
        assertEquals(ChartSelection("Feb", series = "mobile"), pointedWith(above(4.2.dp)))
        assertEquals(ChartSelection("Feb", series = "desktop"), pointedWith(above(12.dp)))
        // Bars that are given after the line are drawn over it: on the line's point, it is the bar.
        series = listOf(visitSeries()[1], visitBars()[0])
        waitForIdle()
        assertEquals(ChartSelection("Feb", series = "desktop"), pointedWith(onTheLine))
    }

    /**
     * In a stack the arrows up and down go by where the values stand, not by how large they are: up from a bar is
     * the bar that stands on it.
     */
    @Test
    fun the_arrows_go_up_and_down_a_stack() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent {
            TestTheme {
                Visits(series = visitBars(stack = "all"), tooltip = ChartTooltip(shared = false), state = state)
            }
        }
        plot().requestFocus()
        press(Key.DirectionRight)
        assertEquals(ChartSelection("Jan", series = "desktop"), state.selection)
        // The phone's 40 stands on the desktop's 100: it is the higher of the two, though the smaller.
        press(Key.DirectionDown)
        assertEquals(ChartSelection("Jan", series = "desktop"), state.selection)
        press(Key.DirectionUp)
        assertEquals(ChartSelection("Jan", series = "mobile"), state.selection)
        press(Key.DirectionDown)
        assertEquals(ChartSelection("Jan", series = "desktop"), state.selection)
    }

    /**
     * A tooltip that says how its values are written writes them so, in its card and to a screen reader; one that
     * does not leaves it to the axis.
     */
    @Test
    fun a_tooltip_writes_its_values_its_own_way() = runComposeUiTest {
        val visits: (Double) -> String = { "${it.toInt()} visits" }
        var tooltip by mutableStateOf(ChartTooltip(format = visits))
        val state = ChartState().also { it.selection = ChartSelection("Feb") }
        setContent {
            TestTheme { Visits(yAxis = ChartAxis(format = { "${it.toInt()}v" }), tooltip = tooltip, state = state) }
        }
        assertEquals(listOf("Feb", "Desktop", "300 visits", "Mobile", "80 visits"), tooltipTexts())
        assertEquals("Feb: Desktop 300 visits, Mobile 80 visits", saidOf(chartPlace(2)))
        tooltip = ChartTooltip()
        waitForIdle()
        assertEquals(listOf("Feb", "Desktop", "300v", "Mobile", "80v"), tooltipTexts())
        assertEquals("Feb: Desktop 300v, Mobile 80v", saidOf(chartPlace(2)))
        // A tooltip is what it was built from, its way of writing with it.
        assertEquals(ChartTooltip(format = visits), ChartTooltip(format = visits))
        assertEquals(ChartTooltip(format = visits).hashCode(), ChartTooltip(format = visits).hashCode())
        assertNotEquals(ChartTooltip(format = visits), ChartTooltip())
        assertNotEquals(ChartTooltip(format = visits), ChartTooltip(format = { "$it" }))
        assertNotEquals(ChartTooltip(shared = false), ChartTooltip(crosshair = false))
    }

    /**
     * In a chart too narrow for the card to stand beside the place, the card stands over the place, as near its
     * middle as the chart lets it, at the end of the plot that the place's value is not at: at the top for a low
     * value, and at the foot for a high one.
     */
    @Test
    fun a_tooltip_with_no_room_beside_the_place_stands_clear_of_its_value() = runComposeUiTest {
        var width by mutableStateOf(96.dp)
        val state = ChartState()
        setContent {
            TestTheme {
                Visits(
                    series = listOf(LineSeries("a", "A", FOUR_MONTHS, x = { it.name }, y = { it.desktop })),
                    width = width,
                    xAxis = null,
                    yAxis = ChartAxis(labels = false, min = 0.0, max = 400.0),
                    legend = null,
                    state = state
                )
            }
        }
        val chart = boundsOf(CHART)

        fun cardAt(month: String) = boundsOf(CHART_TOOLTIP).also { check(state.selection?.x == month) }
        // 400 is at the top of the plot, and 300 a quarter of the way down: the card goes to the foot.
        listOf("Apr" to 4, "Feb" to 2).forEach { (month, number) ->
            state.selection = ChartSelection(month)
            waitForIdle()
            val plot = boundsOf(chartPlace(number))
            assertTrue((cardAt(month).bottom - plot.bottom) in HAIR, "$month: ${cardAt(month)} in $plot")
        }
        assertTrue((chart.right - cardAt("Feb").right) < 16.dp, "over the last places it ends near the chart's end")
        // 100 is three quarters of the way down: the card is clear of it at the top, where a card stands first.
        state.selection = ChartSelection("Jan")
        waitForIdle()
        val plot = boundsOf(chartPlace(1))
        assertTrue((cardAt("Jan").top - plot.top) in HAIR, "Jan: ${cardAt("Jan")} in $plot")
        assertEquals(chart.left, cardAt("Jan").left, "over the first place it starts with the chart")
        // In a chart half as wide again, which still has no room beside the place, the card's middle is over it.
        width = 150.dp
        state.selection = ChartSelection("Mar")
        waitForIdle()
        val place = boundsOf(chartPlace(3))
        val card = cardAt("Mar")
        assertTrue(((card.left + card.right) / 2 - (place.left + place.right) / 2) in HAIR, "$card over $place")
    }

    /**
     * Where the tooltip tells the series apart, a card with no room beside the place stands clear of the one value
     * that is pointed at: the values the other series have at the place do not move it.
     */
    @Test
    fun a_tooltip_of_one_series_stands_clear_of_that_series_value() = runComposeUiTest {
        val state = ChartState()
        setContent {
            TestTheme {
                Visits(
                    width = 96.dp,
                    xAxis = null,
                    yAxis = ChartAxis(labels = false, min = 0.0, max = 400.0),
                    legend = null,
                    tooltip = ChartTooltip(shared = false),
                    state = state
                )
            }
        }
        val plot = boundsOf(chartPlace(4))

        fun cardFor(series: String): DpRect {
            state.selection = ChartSelection("Apr", series = series)
            waitForIdle()
            return boundsOf(CHART_TOOLTIP)
        }
        // In April the desktop's 400 is at the plot's top, and the phone's 60 near its foot.
        assertTrue((cardFor("desktop").bottom - plot.bottom) in HAIR, "${cardFor("desktop")} in $plot")
        assertTrue((cardFor("mobile").top - plot.top) in HAIR, "${cardFor("mobile")} in $plot")
    }

    /**
     * The bar chart is the chart, written shorter: the same parts under the same tags, with a series of bars for
     * each value read from the rows, and a band for each place.
     */
    @Test
    fun the_bar_chart_is_a_chart_of_the_rows_values() = runComposeUiTest {
        val values = listOf(
            ChartValue<MonthOfVisits>("desktop", "Desktop") { it.desktop },
            ChartValue<MonthOfVisits>("mobile", "Mobile") { it.mobile }
        )
        setContent {
            TestTheme { PantrixBarChart(FOUR_MONTHS, { it.name }, values, description = "Bars", tagKey = "visits") }
        }
        assertEquals("Bars", saidOf(CHART_PLOT))
        assertEquals("Mar: Desktop 200, Mobile 320", saidOf(chartPlace(3)))
        onNodeWithTag(chartLegend("mobile")).assertIsOn()
        val widths = (1..4).map { boundsOf(chartPlace(it)).let { strip -> strip.right - strip.left } }
        assertTrue(widths.all { (it - widths.first()) in HAIR }, "a band for each place: $widths")
    }

    /**
     * A value of the short chart can be read by the second axis, which is drawn at the chart's other side and writes
     * its values as it says; the others stay with the first.
     */
    @Test
    fun a_short_chart_s_value_can_be_read_by_the_second_axis() = runComposeUiTest {
        val values = listOf(
            ChartValue<MonthOfVisits>("desktop", "Desktop") { it.desktop },
            ChartValue<MonthOfVisits>("mobile", "Mobile", axis = ChartYAxis.Second) { it.mobile }
        )
        setContent {
            TestTheme {
                PantrixBarChart(
                    FOUR_MONTHS,
                    { it.name },
                    values,
                    secondYAxis = ChartAxis(format = { "${it.toInt()}%" }),
                    tagKey = "visits"
                )
            }
        }
        assertEquals("Mar: Desktop 200, Mobile 320%", saidOf(chartPlace(3)))
        assertEquals(ChartYAxis.Second, values[1].axis)
    }

    /** A series of bars and a line of the same chart are two series, however alike they were built. */
    @Test
    fun bars_and_a_line_are_different_series() {
        val bars: ChartSeries = visitBars().first()
        val line: ChartSeries = visitSeries().first()
        assertNotEquals(bars, line)
        assertEquals(bars.key, line.key)
    }

    private fun ComposeUiTest.plot(): SemanticsNodeInteraction = onNodeWithTag(CHART_PLOT)

    private fun ComposeUiTest.press(key: Key) {
        plot().performKeyInput { pressKey(key) }
        waitForIdle()
    }

    private companion object {
        /** What two lengths that are meant to be the same may differ by: the pixel a rounding leaves. */
        val HAIR = (-1).dp..1.dp
    }
}
