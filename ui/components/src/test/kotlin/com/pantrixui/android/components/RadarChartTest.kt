package com.pantrixui.android.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.radar.RadarSeries
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A radar chart: what a screen reader is told of it and of its spokes, what its legend and its tooltip do, which
 * spoke a mouse, a finger and the keys point at, and how large it is.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class RadarChartTest {
    /**
     * To a screen reader the plot is a picture with the chart's description, and each spoke says its name and the
     * value every series has there, in the spokes' order. Each spoke's box lies on its spoke.
     */
    @Test
    fun a_screen_reader_is_told_the_chart_and_then_each_spoke() = runComposeUiTest {
        var description by mutableStateOf<String?>("Winds")
        var series by mutableStateOf(windWebs())
        setContent { TestTheme { Webs(series = series, description = description) } }
        assertEquals("Winds", saidOf(RADAR_PLOT))
        assertEquals(Role.Image, onNodeWithTag(RADAR_PLOT).fetchSemanticsNode().config[SemanticsProperties.Role])
        assertEquals("North: Day 100, Night 50", saidOf(spoke(1)))
        assertEquals("West: Day 50, Night 100", saidOf(spoke(4)))
        val plot = boundsOf(RADAR_PLOT)
        val middle = (plot.left + plot.right) / 2 to (plot.top + plot.bottom) / 2
        val hearts = (1..4).map { boundsOf(spoke(it)) }.map { (it.left + it.right) / 2 to (it.top + it.bottom) / 2 }
        assertTrue(hearts[0].second < middle.second && hearts[2].second > middle.second, "north over south: $hearts")
        assertTrue(hearts[1].first > middle.first && hearts[3].first < middle.first, "east right of west: $hearts")
        assertTrue((hearts[0].first - middle.first).value in -1f..1f, "the first spoke at twelve o'clock: $hearts")
        description = null
        series = windWebs().take(1)
        waitForIdle()
        assertEquals("Chart: Day", saidOf(RADAR_PLOT))
        assertEquals("North: 100", saidOf(spoke(1)))
    }

    /** The legend takes a series out of the chart and reports it; a chart of one series has no legend. */
    @Test
    fun the_legend_takes_a_series_out_of_the_chart() = runComposeUiTest {
        val state = ChartState()
        val analytics = RecordingAnalytics()
        var series by mutableStateOf(windWebs())
        setContent {
            TestTheme(analytics = analytics) { Webs(series = series, state = state) }
        }
        onNodeWithTag(legend("night")).performClick()
        waitForIdle()
        assertEquals(setOf("night"), state.hidden)
        assertEquals("North: 100", saidOf(spoke(1)), "the spokes say the series that are left")
        val told = mapOf("series" to "night", "shown" to "false")
        assertEquals(listOf(PantrixUiEvent("RadarChart", "toggle", RADAR, null, told)), analytics.events)
        series = windWebs().take(1)
        waitForIdle()
        onNodeWithTag(legend("day")).assertDoesNotExist()
    }

    /**
     * The tooltip's heading is the spoke that is pointed at, and under it the value of every series there, or of
     * the one series that is pointed at where the tooltip tells them apart.
     */
    @Test
    fun the_tooltip_writes_the_values_at_the_spoke() = runComposeUiTest {
        val state = ChartState()
        var tooltip by mutableStateOf<ChartTooltip?>(ChartTooltip())
        setContent {
            TestTheme { Webs(yAxis = ChartAxis(format = { "${it.toInt()} kn" }), tooltip = tooltip, state = state) }
        }
        onNodeWithTag(RADAR_TOOLTIP).assertDoesNotExist()
        state.selection = ChartSelection("East")
        waitForIdle()
        assertEquals(listOf("East", "Day", "50 kn", "Night", "100 kn"), textsUnder(RADAR_TOOLTIP))
        tooltip = ChartTooltip(shared = false, format = { "${it.toInt()}" })
        state.selection = ChartSelection("East", "night")
        waitForIdle()
        assertEquals(listOf("East", "Night", "100"), textsUnder(RADAR_TOOLTIP))
        state.selection = ChartSelection("Nowhere")
        waitForIdle()
        onNodeWithTag(RADAR_TOOLTIP).assertDoesNotExist()
        state.selection = ChartSelection("East")
        tooltip = null
        waitForIdle()
        onNodeWithTag(RADAR_TOOLTIP).assertDoesNotExist()
    }

    /** A mouse over the plot points at the spoke nearest its turn, and lets go as it leaves the plot. */
    @Test
    fun a_mouse_points_at_the_spoke_nearest_its_turn() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Webs(state = state) } }
        val spokes = listOf("North", "North", "East", "South", "West", "North")
        val turns = listOf(0f, 44f, 46f, 180f, 270f, 350f).zip(spokes)
        turns.forEach { (turn, spoke) ->
            plot().performMouseInput { moveTo(at(turn, far = 40f)) }
            waitForIdle()
            assertEquals(ChartSelection(spoke), state.selection, "at $turn degrees")
        }
        plot().performMouseInput { moveTo(at(turn = 90f, far = 180f)) }
        waitForIdle()
        assertNull(state.selection, "far past the rim")
        plot().performMouseInput { moveTo(at(turn = 90f, far = 40f)) }
        waitForIdle()
        plot().performMouseInput { exit() }
        waitForIdle()
        assertNull(state.selection)
    }

    /**
     * A chart as wide as its box has no room for the tooltip beside it. There the card stands across the plot's
     * middle from the spoke that is pointed at, a gap under the middle for a spoke that goes up or straight to a
     * side and a gap over it for one that goes down, with its own middle as far along as the spoke's heart. It
     * covers nothing of the spoke.
     */
    @Test
    fun the_tooltip_stands_across_the_plot_s_middle_from_the_spoke() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Webs(legend = null, state = state) } }
        val middle = boundsOf(RADAR_PLOT).middleOfTheBox()
        listOf("North" to false, "East" to false, "South" to true, "West" to false).forEachIndexed { index, spoke ->
            val (name, over) = spoke
            state.selection = ChartSelection(name)
            waitForIdle()
            val card = boundsOf(RADAR_TOOLTIP)
            val heart = boundsOf(spoke(index + 1)).middleOfTheBox()
            if (over) {
                assertTrue(abs(card.bottom.value - (middle.y - ROUND_TOOLTIP_GAP)) <= 1f, "over the middle: $card")
            } else {
                assertTrue(abs(card.top.value - (middle.y + ROUND_TOOLTIP_GAP)) <= 1f, "under the middle: $card")
            }
            assertTrue(abs(card.middleOfTheBox().x - heart.x) <= 1f, "as far along as $name's heart: $card")
        }
    }

    /**
     * Where the chart's box has room beside the plot, the tooltip stands there: a gap past the rim on the side the
     * spoke is on, with its middle at the height of the spoke's heart. It covers nothing of the plot.
     */
    @Test
    fun the_tooltip_stands_beside_the_plot_where_there_is_room() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Webs(width = 800.dp, xAxis = null, legend = null, state = state) } }
        val middle = boundsOf(RADAR_PLOT).middleOfTheBox()
        // With no names about it the plot keeps only what a mark reaches: its rim is that far from the box's edge.
        val past = 220f / 2f - MARK_REACH + ROUND_TOOLTIP_GAP
        listOf("East" to true, "South" to true, "West" to false).forEach { (name, after) ->
            state.selection = ChartSelection(name)
            waitForIdle()
            val card = boundsOf(RADAR_TOOLTIP)
            val heart = boundsOf(spoke(FOUR_WINDS.indexOfFirst { it.from == name } + 1)).middleOfTheBox()
            val edge = if (after) card.left.value - middle.x else middle.x - card.right.value
            assertTrue(abs(edge - past) <= 1f, "a gap past the rim, by $name: $card")
            val half = (card.bottom - card.top).value / 2f
            assertTrue(abs(card.middleOfTheBox().y - heart.y.coerceIn(half, 220f - half)) <= 1f, "at its height: $card")
        }
    }

    /**
     * With the spokes' names written about the plot, the tooltip beside it stands past them: a gap past where the
     * widest of them reaches, so that it covers no name.
     */
    @Test
    fun the_tooltip_beside_the_plot_stands_past_the_spokes_names() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Webs(width = 800.dp, legend = null, state = state) } }
        val middle = boundsOf(RADAR_PLOT).middleOfTheBox()
        listOf("East" to 2, "West" to 4).forEach { (name, number) ->
            state.selection = ChartSelection(name)
            waitForIdle()
            val card = boundsOf(RADAR_TOOLTIP)
            // The spoke's heart is so much of the way to the rim, and a name stands a gap of eight past the rim.
            val rim = abs(boundsOf(spoke(number)).middleOfTheBox().x - middle.x) / ROUND_HEART
            val past = if (name == "East") card.left.value - middle.x else middle.x - card.right.value
            val wide = past - rim - ROUND_TOOLTIP_GAP - NAME_GAP
            assertTrue(wide in 20f..60f, "past the rim, a name of five letters and two gaps, by $name: $wide")
        }
    }

    /** Where the tooltip tells the series apart, the pointer points at the series whose corner is nearest it. */
    @Test
    fun a_mouse_points_at_the_web_whose_corner_is_nearest() = runComposeUiTest {
        val state = ChartState()
        setContent {
            TestTheme { Webs(tooltip = ChartTooltip(shared = false), state = state) }
        }
        // To the north the day's corner is on the rim and the night's halfway out.
        val rim = (boundsOf(spoke(1)).let { (it.top + it.bottom) / 2 } - boundsOf(RADAR_PLOT).top).value
        val middle = onNodeWithTag(RADAR_PLOT).fetchSemanticsNode().size.height / 2f
        val outer = (middle - rim) / 0.62f
        plot().performMouseInput { moveTo(at(turn = 0f, far = outer * 0.9f)) }
        waitForIdle()
        assertEquals(ChartSelection("North", "day"), state.selection)
        plot().performMouseInput { moveTo(at(turn = 0f, far = outer * 0.4f)) }
        waitForIdle()
        assertEquals(ChartSelection("North", "night"), state.selection)
    }

    /**
     * A finger points at a spoke by a touch, which hands over the value nearest it; a touch on the spoke it points
     * at lets go of it, and so does a touch off the plot.
     */
    @Test
    fun a_finger_points_at_a_spoke_by_a_touch() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        val analytics = RecordingAnalytics()
        setContent { TestTheme(analytics = analytics) { Webs(state = state, onSelect = { pressed += it }) } }
        plot().performTouchInput { click(at(turn = 90f, far = 20f)) }
        waitForIdle()
        assertEquals(ChartSelection("East"), state.selection)
        plot().performTouchInput { click(at(turn = 100f, far = 30f)) }
        waitForIdle()
        assertNull(state.selection, "a touch on the spoke that is pointed at lets go")
        plot().performTouchInput { click(at(turn = 180f, far = 30f)) }
        waitForIdle()
        assertEquals(ChartSelection("South"), state.selection)
        plot().performTouchInput { click(at(turn = 90f, far = 180f)) }
        waitForIdle()
        assertNull(state.selection, "and so does a touch off the plot")
        // To the east the day is halfway out and the night on the rim: near the middle the day's is the nearer.
        assertEquals(listOf("day" to "East", "night" to "South"), pressed.map { it.series to it.x })
        assertEquals(listOf("50", 50.0, "East"), pressed.first().let { listOf(it.text, it.value, it.label) })
        val reported = PantrixUiEvent("RadarChart", "select", RADAR, null, mapOf("series" to "day"))
        assertEquals(reported, analytics.events.first())
    }

    /**
     * The arrows go from spoke to spoke round the chart, and past the last to the first again; Home and End go to
     * the first and the last, Escape lets go, and Enter and Space press.
     */
    @Test
    fun the_keys_go_round_the_spokes() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        setKeyboardContent {
            TestTheme { Webs(state = state, onSelect = { pressed += it }) }
        }
        plot().requestFocus()
        val keys = listOf(
            Key.DirectionRight to "North",
            Key.DirectionRight to "East",
            Key.DirectionDown to "South",
            Key.DirectionRight to "West",
            Key.DirectionRight to "North",
            Key.DirectionLeft to "West",
            Key.DirectionUp to "South",
            Key.MoveHome to "North",
            Key.MoveEnd to "West",
            Key.Escape to null
        )
        keys.forEachIndexed { step, (key, spoke) ->
            press(key)
            assertEquals(spoke?.let { ChartSelection(it) }, state.selection, "after the key $step, $key")
        }
        press(Key.DirectionLeft)
        assertEquals(ChartSelection("West"), state.selection, "from no spoke, back is the last")
        press(Key.Enter)
        press(Key.Spacebar)
        assertEquals(listOf("day" to "West", "day" to "West"), pressed.map { it.series to it.x })
    }

    /**
     * Where the tooltip tells the series apart, the arrows up and down go from one series to the next at the spoke;
     * the series they went to is the keys', and goes with the focus.
     */
    @Test
    fun the_arrows_up_and_down_go_from_series_to_series() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        setKeyboardContent {
            TestTheme {
                Column {
                    Webs(tooltip = ChartTooltip(shared = false), state = state, onSelect = { pressed += it })
                    Box(Modifier.size(20.dp).testTag(ELSEWHERE).focusable())
                }
            }
        }
        plot().requestFocus()
        val keys = listOf(
            Key.DirectionRight to ChartSelection("North", "day"),
            Key.DirectionDown to ChartSelection("North", "night"),
            Key.DirectionDown to ChartSelection("North", "night"),
            Key.DirectionRight to ChartSelection("East", "night"),
            Key.DirectionUp to ChartSelection("East", "day"),
            Key.DirectionUp to ChartSelection("East", "day")
        )
        keys.forEachIndexed { step, (key, expected) ->
            press(key)
            assertEquals(expected, state.selection, "after the key $step, $key")
        }
        press(Key.Enter)
        assertEquals(listOf("day" to "East"), pressed.map { it.series to it.x })
        onNodeWithTag(ELSEWHERE).requestFocus()
        waitForIdle()
        assertNull(state.selection, "the series the arrows went to goes with the focus")
    }

    /** A key the chart has no use for is left to what is around it, and so is every key of a chart of no spokes. */
    @Test
    fun a_key_the_chart_has_no_use_for_is_left_to_what_is_around_it() = runComposeUiTest {
        val state = ChartState()
        val heard = mutableListOf<Key>()
        var series by mutableStateOf(windWebs())
        setKeyboardContent {
            TestTheme {
                KeysHeard(onKey = { heard += it }) { Webs(series = series, state = state) }
            }
        }
        // Android moves the focus by an arrow, a page key, Enter or Escape that nothing takes, to the legend's
        // entries here: the plot is given it back before each key.
        listOf(Key.Escape, Key.Enter, Key.A, Key.PageDown).forEach { key ->
            plot().requestFocus()
            press(key)
        }
        assertEquals(listOf(Key.Escape, Key.Enter, Key.A, Key.PageDown), heard)
        heard.clear()
        plot().requestFocus()
        listOf(Key.DirectionRight, Key.DirectionDown, Key.MoveEnd, Key.Spacebar, Key.Escape).forEach { press(it) }
        assertEquals(emptyList(), heard)
        series = emptyList()
        waitForIdle()
        val arrows = listOf(Key.DirectionRight, Key.DirectionLeft, Key.DirectionUp, Key.MoveHome, Key.MoveEnd)
        arrows.forEach { press(it) }
        assertEquals(arrows, heard)
        assertNull(state.selection)
    }

    /** What the keys went to goes with the focus, and what a pointer is over stays; a screen reader presses a spoke. */
    @Test
    fun a_spoke_is_the_keys_or_the_pointer_s_by_which_pointed_last() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        setKeyboardContent {
            TestTheme {
                Column {
                    Webs(state = state, onSelect = { pressed += it })
                    Box(Modifier.size(20.dp).testTag(ELSEWHERE).focusable())
                }
            }
        }
        plot().requestFocus()
        press(Key.DirectionRight)
        assertEquals(ChartSelection("North"), state.selection)
        onNodeWithTag(ELSEWHERE).requestFocus()
        waitForIdle()
        assertNull(state.selection, "the keys' spoke goes with the focus")
        plot().requestFocus()
        plot().performMouseInput { moveTo(at(turn = 180f, far = 40f)) }
        waitForIdle()
        onNodeWithTag(ELSEWHERE).requestFocus()
        waitForIdle()
        assertEquals(ChartSelection("South"), state.selection, "the mouse's spoke stays when the focus leaves")
        plot().requestFocus()
        plot().performTouchInput { click(at(turn = 90f, far = 40f)) }
        waitForIdle()
        onNodeWithTag(ELSEWHERE).requestFocus()
        waitForIdle()
        assertEquals(ChartSelection("East"), state.selection, "and so does the spoke a finger pressed")
        onNodeWithTag(spoke(4)).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        assertEquals(ChartSelection("West"), state.selection)
        assertEquals(listOf("day" to "East", "day" to "West"), pressed.map { it.series to it.x })
    }

    /**
     * A press on the plot leaves the focus where it is, as a touch on a button does: the arrows after it go on
     * through whatever had the focus before.
     */
    @Test
    fun a_press_leaves_the_focus_where_it_is() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                Column {
                    Box(Modifier.size(20.dp).testTag(ELSEWHERE).focusable())
                    Webs()
                }
            }
        }
        onNodeWithTag(ELSEWHERE).requestFocus()
        waitForIdle()
        plot().performMouseInput { click(at(turn = 90f, far = 40f)) }
        waitForIdle()
        onNodeWithTag(ELSEWHERE).assertIsFocused()
    }

    /**
     * The chart is as wide as its room and its plot as tall as its style says, the legend under it; and it turns
     * the same way in a language read from the right.
     */
    @Test
    fun the_chart_is_as_tall_as_its_style_says() = runComposeUiTest {
        var modifier by mutableStateOf<Modifier>(Modifier)
        var style by mutableStateOf<ChartStyle?>(null)
        var locale by mutableStateOf(PantrixLocale.English)
        setContent { TestTheme(locale = locale) { Webs(modifier = modifier, style = style) } }
        val plot = boundsOf(RADAR_PLOT)
        assertEquals(listOf(ROUND_WIDTH, 220.dp), listOf(plot.right - plot.left, plot.bottom - plot.top))
        assertTrue(boundsOf(legend("day")).top >= plot.bottom + 8.dp, "the legend under the plot")
        val east = boundsOf(spoke(2))
        style = ChartStyle(height = 150.dp)
        waitForIdle()
        assertEquals(150.dp, boundsOf(RADAR_PLOT).let { it.bottom - it.top })
        modifier = Modifier.height(260.dp)
        waitForIdle()
        assertEquals(260.dp, boundsOf(RADAR).let { it.bottom - it.top }, "the whole chart")
        modifier = Modifier
        style = null
        locale = PantrixLocale.Arabic
        waitForIdle()
        assertEquals(east, boundsOf(spoke(2)), "the east is at the right in a language read from the right too")
    }

    /**
     * The box a screen reader finds a spoke by is as large as leaves the next spoke its own, and no smaller than a
     * finger that feels for it finds.
     */
    @Test
    fun a_spoke_s_box_is_no_smaller_than_a_finger_finds() = runComposeUiTest {
        val many = List(40) { Wind("$it", day = 10 + it, night = null) }
        setContent { TestTheme { Webs(series = windWebs(many).take(1), xAxis = null, legend = null) } }
        listOf(1, 20, 40).forEach { number ->
            val box = boundsOf(spoke(number))
            assertEquals(listOf(24.dp, 24.dp), listOf(box.right - box.left, box.bottom - box.top), "the spoke $number")
        }
    }

    /** Two series built from the same things are one series, and a series that differs in anything is another. */
    @Test
    fun two_series_built_from_the_same_are_one_series() {
        val x: (Wind) -> Any = { it.from }
        val y: (Wind) -> Number? = { it.day }
        val one = RadarSeries("day", "Day", FOUR_WINDS, x, y)
        assertEquals(one, RadarSeries("day", "Day", FOUR_WINDS, x, y))
        assertEquals(one.hashCode(), RadarSeries("day", "Day", FOUR_WINDS, x, y).hashCode())
        val others = listOf(
            RadarSeries("night", "Day", FOUR_WINDS, x, y),
            RadarSeries("day", "Day", FOUR_WINDS, x, y, filled = false),
            RadarSeries("day", "Day", FOUR_WINDS, x, y, marker = ChartMarker.Square),
            RadarSeries("day", "Day", FOUR_WINDS, x, y, dash = ChartDash.Dashed)
        )
        others.forEach { other -> assertTrue(one != other, "$other is another series") }
    }

    /** Hears the keys that what it holds did not take. */
    @Composable
    private fun KeysHeard(
        onKey: (Key) -> Unit,
        content: @Composable () -> Unit
    ) {
        Box(
            Modifier.onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) onKey(event.key)
                false
            }
        ) {
            content()
        }
    }

    private fun ComposeUiTest.plot(): SemanticsNodeInteraction = onNodeWithTag(RADAR_PLOT)

    private fun ComposeUiTest.at(
        turn: Float,
        far: Float
    ): Offset = aboutTheMiddle(RADAR_PLOT, turn, far)

    private fun ComposeUiTest.press(key: Key) {
        plot().performKeyInput { pressKey(key) }
        waitForIdle()
    }

    /**
     * A radar chart with no value at any spoke says so, to a screen reader after its description; one with a value
     * does not.
     */
    @Test
    fun a_radar_chart_with_no_value_says_so() = runComposeUiTest {
        var winds by mutableStateOf(FOUR_WINDS.map { it.copy(day = null, night = null) })
        setContent { TestTheme { Webs(series = windWebs(winds), description = "Winds") } }
        assertEquals("Winds. No data", saidOf(RADAR_PLOT))
        winds = FOUR_WINDS
        waitForIdle()
        assertEquals("Winds", saidOf(RADAR_PLOT))
    }

    private companion object {
        const val ELSEWHERE = "elsewhere"

        /** What a plot with nothing written about it keeps free at its rim: what a mark that is pointed at reaches. */
        const val MARK_REACH = 10f

        /** Between the rim and a name written about it. */
        const val NAME_GAP = 8f

        fun spoke(number: Int): String = "$RADAR.Point_$number"

        fun legend(series: String): String = "$RADAR.Legend_$series"
    }
}
