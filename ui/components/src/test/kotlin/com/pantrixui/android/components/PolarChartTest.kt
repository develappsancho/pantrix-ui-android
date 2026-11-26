package com.pantrixui.android.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.polar.PolarSeries
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A polar chart: what a screen reader is told of it and of its sectors, which sector and which bar a mouse, a
 * finger and the keys point at, its hole, and what its tooltip writes.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PolarChartTest {
    /**
     * To a screen reader the plot is a picture with the chart's description, and each sector says its name and the
     * value every series has there. The first sector begins at twelve o'clock: its box is up and to the right.
     */
    @Test
    fun a_screen_reader_is_told_the_chart_and_then_each_sector() = runComposeUiTest {
        var description by mutableStateOf<String?>("Winds")
        setContent { TestTheme { Rose(description = description) } }
        assertEquals("Winds", saidOf(POLAR_PLOT))
        assertEquals(Role.Image, onNodeWithTag(POLAR_PLOT).fetchSemanticsNode().config[SemanticsProperties.Role])
        assertEquals("North: Day 100, Night 50", saidOf(sector(1)))
        assertEquals("West: Day 50, Night 100", saidOf(sector(4)))
        val plot = boundsOf(POLAR_PLOT)
        val middle = (plot.left + plot.right) / 2 to (plot.top + plot.bottom) / 2
        val hearts = (1..4).map { boundsOf(sector(it)) }.map { (it.left + it.right) / 2 to (it.top + it.bottom) / 2 }
        assertTrue(hearts[0].first > middle.first && hearts[0].second < middle.second, "the first up, right: $hearts")
        assertTrue(hearts[1].first > middle.first && hearts[1].second > middle.second, "the second down and right")
        assertTrue(hearts[3].first < middle.first && hearts[3].second < middle.second, "the last up and left")
        description = null
        waitForIdle()
        assertEquals("Chart: Day, Night", saidOf(POLAR_PLOT))
    }

    /** A hole of more than nine tenths of the radius is refused. */
    @Test
    fun a_hole_too_large_is_refused() = runComposeUiTest {
        val refused = assertFailsWith<IllegalArgumentException> { setContent { TestTheme { Rose(hole = 0.95f) } } }
        assertTrue("0.95" in refused.message.orEmpty(), "the refusal says what it was given: ${refused.message}")
    }

    /** A mouse points at the sector it is in, at none in the hole, and lets go as it leaves the plot. */
    @Test
    fun a_mouse_points_at_the_sector_it_is_in() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Rose(hole = 0.5f, state = state) } }
        val turns = listOf(1f to "North", 89f to "North", 91f to "East", 200f to "South", 359f to "West")
        turns.forEach { (turn, sector) ->
            plot().performMouseInput { moveTo(at(turn, far = 60f)) }
            waitForIdle()
            assertEquals(ChartSelection(sector), state.selection, "at $turn degrees")
        }
        plot().performMouseInput { moveTo(at(turn = 45f, far = 20f)) }
        waitForIdle()
        assertNull(state.selection, "in the hole")
        plot().performMouseInput { moveTo(at(turn = 45f, far = 60f)) }
        waitForIdle()
        plot().performMouseInput { exit() }
        waitForIdle()
        assertNull(state.selection)
    }

    /**
     * Where the tooltip tells the series apart, the pointer points at the bar whose part of the sector it is in, and
     * of the bars of a stack at the one whose stretch of the radius it is on.
     */
    @Test
    fun a_mouse_points_at_the_bar_it_is_on() = runComposeUiTest {
        val state = ChartState()
        var stack by mutableStateOf<String?>(null)
        setContent {
            TestTheme {
                Rose(series = windBars(stack = stack), tooltip = ChartTooltip(shared = false), state = state)
            }
        }
        plot().performMouseInput { moveTo(at(turn = 20f, far = 30f)) }
        waitForIdle()
        assertEquals(ChartSelection("North", "day"), state.selection, "the first half of the sector")
        plot().performMouseInput { moveTo(at(turn = 70f, far = 30f)) }
        waitForIdle()
        assertEquals(ChartSelection("North", "night"), state.selection, "its second half")
        stack = "all"
        waitForIdle()
        // A hundred by day and fifty on it by night, of an axis to a hundred and fifty.
        plot().performMouseInput { moveTo(at(turn = 70f, far = 20f)) }
        waitForIdle()
        assertEquals(ChartSelection("North", "day"), state.selection, "the bar nearer the middle")
        // The sector's box is 0.62 of the way out, along the sector's middle at forty-five degrees.
        val middle = boundsOf(POLAR_PLOT).let { (it.top + it.bottom) / 2 }
        val heart = boundsOf(sector(1)).let { (it.top + it.bottom) / 2 }
        val outer = (middle - heart).value / 0.62f / 0.7071f
        plot().performMouseInput { moveTo(at(turn = 70f, far = outer * 0.9f)) }
        waitForIdle()
        assertEquals(ChartSelection("North", "night"), state.selection, "the bar on it")
    }

    /** A finger points at a sector by a touch and hands the bar it is on over; a second touch lets go. */
    @Test
    fun a_finger_points_at_a_sector_by_a_touch() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        setContent { TestTheme { Rose(state = state, onSelect = { pressed += it }) } }
        plot().performTouchInput { click(at(turn = 160f, far = 30f)) }
        waitForIdle()
        assertEquals(ChartSelection("East"), state.selection)
        plot().performTouchInput { click(at(turn = 100f, far = 30f)) }
        waitForIdle()
        assertNull(state.selection, "a touch on the sector that is pointed at lets go")
        assertEquals(listOf("night" to "East"), pressed.map { it.series to it.x }, "the bar in the second half")
    }

    /** The arrows go round the sectors, and the tooltip writes the values of the sector they are at. */
    @Test
    fun the_keys_go_round_the_sectors() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        setKeyboardContent {
            TestTheme { Rose(state = state, onSelect = { pressed += it }) }
        }
        plot().requestFocus()
        val keys = listOf(
            Key.DirectionLeft to "West",
            Key.DirectionRight to "North",
            Key.DirectionDown to "East",
            Key.MoveEnd to "West",
            Key.DirectionRight to "North"
        )
        keys.forEachIndexed { step, (key, sector) ->
            press(key)
            assertEquals(ChartSelection(sector), state.selection, "after the key $step, $key")
        }
        assertEquals(listOf("North", "Day", "100", "Night", "50"), textsUnder(POLAR_TOOLTIP))
        press(Key.Enter)
        assertEquals(listOf("day" to "North"), pressed.map { it.series to it.x })
        press(Key.Escape)
        assertNull(state.selection)
        onNodeWithTag(POLAR_TOOLTIP).assertDoesNotExist()
    }

    /**
     * In a chart as wide as its box the tooltip stands across the plot's middle from the sector that is pointed
     * at: under the middle for a sector over it, over the middle for one under it, as far along as the sector's
     * heart. It covers nothing of the sector's bars.
     */
    @Test
    fun the_tooltip_stands_across_the_plot_s_middle_from_the_sector() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Rose(legend = null, state = state) } }
        val middle = boundsOf(POLAR_PLOT).middleOfTheBox()
        listOf("North" to false, "East" to true, "South" to true, "West" to false).forEachIndexed { index, sector ->
            val (name, over) = sector
            state.selection = ChartSelection(name)
            waitForIdle()
            val card = boundsOf(POLAR_TOOLTIP)
            val heart = boundsOf(sector(index + 1)).middleOfTheBox()
            assertTrue(if (over) heart.y > middle.y else heart.y < middle.y, "$name's heart: $heart about $middle")
            if (over) {
                assertTrue(abs(card.bottom.value - (middle.y - ROUND_TOOLTIP_GAP)) <= 1f, "over the middle: $card")
            } else {
                assertTrue(abs(card.top.value - (middle.y + ROUND_TOOLTIP_GAP)) <= 1f, "under the middle: $card")
            }
            assertTrue(abs(card.middleOfTheBox().x - heart.x) <= 1f, "as far along as $name's heart: $card")
        }
    }

    /** The legend takes a series out of the chart, and reports it under the chart's own name. */
    @Test
    fun the_legend_takes_a_series_out_of_the_chart() = runComposeUiTest {
        val state = ChartState()
        val analytics = RecordingAnalytics()
        var legend by mutableStateOf<ChartLegend?>(ChartLegend())
        setContent {
            TestTheme(analytics = analytics) { Rose(legend = legend, state = state) }
        }
        onNodeWithTag("$POLAR.Legend_day").performClick()
        waitForIdle()
        assertEquals("North: 50", saidOf(sector(1)))
        val told = mapOf("series" to "day", "shown" to "false")
        assertEquals(listOf(PantrixUiEvent("PolarChart", "toggle", POLAR, null, told)), analytics.events)
        legend = null
        waitForIdle()
        onNodeWithTag("$POLAR.Legend_day").assertDoesNotExist()
    }

    /** Two series built from the same things are one series, and a series that differs in anything is another. */
    @Test
    fun two_series_built_from_the_same_are_one_series() {
        val x: (Wind) -> Any = { it.from }
        val y: (Wind) -> Number? = { it.day }
        val one = PolarSeries("day", "Day", FOUR_WINDS, x, y)
        assertEquals(one, PolarSeries("day", "Day", FOUR_WINDS, x, y))
        assertEquals(one.hashCode(), PolarSeries("day", "Day", FOUR_WINDS, x, y).hashCode())
        val others = listOf(
            PolarSeries("night", "Day", FOUR_WINDS, x, y),
            PolarSeries("day", "Day", FOUR_WINDS, x, y, stack = "all")
        )
        others.forEach { other -> assertTrue(one != other, "$other is another series") }
    }

    private fun ComposeUiTest.plot(): SemanticsNodeInteraction = onNodeWithTag(POLAR_PLOT)

    private fun ComposeUiTest.at(
        turn: Float,
        far: Float
    ): Offset = aboutTheMiddle(POLAR_PLOT, turn, far)

    private fun ComposeUiTest.press(key: Key) {
        plot().performKeyInput { pressKey(key) }
        waitForIdle()
    }

    private companion object {
        fun sector(number: Int): String = "$POLAR.Point_$number"
    }
}
