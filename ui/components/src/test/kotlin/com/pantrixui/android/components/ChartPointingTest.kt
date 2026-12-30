package com.pantrixui.android.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsActions.CustomActions
import androidx.compose.ui.semantics.getOrNull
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
import com.pantrixui.android.components.chart.cartesian.PantrixChart
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Pointing at a chart: with a mouse, which points by being over it, with a finger, which points by touching it, and
 * with the keys, which go from place to place. And pressing what is pointed at.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartPointingTest {
    /** A mouse over the plot points at the place nearest it, and lets go of it as it leaves. */
    @Test
    fun a_mouse_over_the_plot_points_at_the_place_under_it() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Visits(state = state) } }
        assertNull(state.selection)
        val second = overPlace(2)
        val fourth = overPlace(4)
        plot().performMouseInput { moveTo(second) }
        waitForIdle()
        assertEquals(ChartSelection("Feb"), state.selection)
        onNodeWithTag(CHART_TOOLTIP).assertExists()
        plot().performMouseInput { moveTo(fourth) }
        waitForIdle()
        assertEquals(ChartSelection("Apr"), state.selection)
        plot().performMouseInput { exit() }
        waitForIdle()
        assertNull(state.selection)
        onNodeWithTag(CHART_TOOLTIP).assertDoesNotExist()
    }

    /**
     * Where the tooltip tells the series apart, a pointer points at the series whose value at the place is nearest
     * it: the one above, or the one below.
     */
    @Test
    fun a_pointer_points_at_the_series_whose_value_is_nearest_it() = runComposeUiTest {
        val state = ChartState()
        setContent {
            TestTheme { Visits(tooltip = ChartTooltip(shared = false), state = state) }
        }
        // At the second place the desktop's value is 300 and the phone's 80, on an axis from nought to 400.
        val high = overPlace(2, down = 0.2f)
        val low = overPlace(2, down = 0.9f)
        plot().performMouseInput { moveTo(high) }
        waitForIdle()
        assertEquals(ChartSelection("Feb", series = "desktop"), state.selection)
        plot().performMouseInput { moveTo(low) }
        waitForIdle()
        assertEquals(ChartSelection("Feb", series = "mobile"), state.selection)
        // A series that is out of sight is no series to point at.
        state.toggle("mobile")
        waitForIdle()
        plot().performMouseInput { moveTo(Offset(low.x, low.y + 1f)) }
        waitForIdle()
        assertEquals(ChartSelection("Feb", series = "desktop"), state.selection)
    }

    /**
     * A finger points at a place by touching it, and what it points at stays when it is lifted: the tooltip is read
     * with the finger out of the way. A touch on the place it points at lets go of it.
     */
    @Test
    fun a_finger_points_at_a_place_by_a_touch_and_lets_go_by_another() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Visits(state = state) } }
        val third = overPlace(3)
        val first = overPlace(1)
        plot().performTouchInput { click(third) }
        waitForIdle()
        assertEquals(ChartSelection("Mar"), state.selection)
        plot().performTouchInput { click(first) }
        waitForIdle()
        assertEquals(ChartSelection("Jan"), state.selection)
        plot().performTouchInput { click(first) }
        waitForIdle()
        assertNull(state.selection)
    }

    /** A finger drawn along the chart points at each place it passes, and at the last when it is lifted. */
    @Test
    fun a_finger_drawn_along_the_chart_points_at_the_places_it_passes() = runComposeUiTest {
        val state = ChartState()
        val passed = mutableListOf<Any?>()
        setContent { TestTheme { Visits(state = state) } }
        val from = overPlace(1)
        val to = overPlace(4)
        plot().performTouchInput { down(from) }
        // What the chart points at is read between the finger's moves: a gesture is sent when its block ends.
        repeat(STEPS) { step ->
            plot().performTouchInput { moveTo(Offset(from.x + (to.x - from.x) * (step + 1) / STEPS, from.y)) }
            waitForIdle()
            passed += state.selection?.x
        }
        plot().performTouchInput { up() }
        waitForIdle()
        assertEquals(ChartSelection("Apr"), state.selection)
        assertEquals(listOf<Any?>("Feb", "Mar", "Apr"), passed.filterNotNull().distinct().takeLast(3))
    }

    /**
     * The chart is one stop for the keys. The arrows along it go from place to place and stop at its ends, Home and
     * End go to the first and the last, and Escape lets go. From no place the arrow that goes on starts at the first
     * and the arrow that goes back at the last.
     */
    @Test
    fun the_keys_go_from_place_to_place() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent { TestTheme { Visits(state = state) } }
        plot().requestFocus()
        plot().assertIsFocused()
        assertNull(state.selection)
        assertEquals(
            listOf("Jan", "Feb", "Mar", "Apr", "Apr", "Mar", "Jan", "Jan", "Apr"),
            listOf(
                Key.DirectionRight,
                Key.DirectionRight,
                Key.DirectionRight,
                Key.DirectionRight,
                Key.DirectionRight,
                Key.DirectionLeft,
                Key.MoveHome,
                Key.DirectionLeft,
                Key.MoveEnd
            ).map { key ->
                press(key)
                state.selection?.x
            }
        )
        onNodeWithTag(CHART_TOOLTIP).assertExists()
        press(Key.Escape)
        assertNull(state.selection)
        press(Key.DirectionLeft)
        assertEquals(ChartSelection("Apr"), state.selection)
    }

    /** In a language read from the right the places run from the right, and each arrow goes the way it points. */
    @Test
    fun an_arrow_goes_the_way_it_points_in_a_language_read_from_the_right() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent {
            TestTheme(locale = PantrixLocale.Arabic) { Visits(state = state) }
        }
        plot().requestFocus()
        press(Key.DirectionLeft)
        assertEquals(ChartSelection("Jan"), state.selection)
        press(Key.DirectionLeft)
        assertEquals(ChartSelection("Feb"), state.selection)
        press(Key.DirectionRight)
        assertEquals(ChartSelection("Jan"), state.selection)
        val before = boundsOf(chartPlace(1))
        val after = boundsOf(chartPlace(2))
        assertTrue(after.right <= before.left, "the second place is to the left of the first: $after, $before")
    }

    /**
     * Where the tooltip tells the series apart, the arrows up and down go from one series' value to the next higher
     * and the next lower at the place, and the keys along the chart keep the series while it has a value.
     */
    @Test
    fun the_arrows_up_and_down_go_from_a_series_value_to_the_next() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent {
            TestTheme { Visits(tooltip = ChartTooltip(shared = false), state = state) }
        }
        plot().requestFocus()
        press(Key.DirectionRight)
        assertEquals(ChartSelection("Jan", series = "desktop"), state.selection)
        press(Key.DirectionDown)
        assertEquals(ChartSelection("Jan", series = "mobile"), state.selection)
        press(Key.DirectionDown)
        assertEquals(ChartSelection("Jan", series = "mobile"), state.selection)
        press(Key.DirectionRight)
        assertEquals(ChartSelection("Feb", series = "mobile"), state.selection)
        press(Key.DirectionUp)
        assertEquals(ChartSelection("Feb", series = "desktop"), state.selection)
        // At the third place the phone's value is the higher one: up from the desktop's goes to it.
        press(Key.DirectionRight)
        press(Key.DirectionUp)
        assertEquals(ChartSelection("Mar", series = "mobile"), state.selection)
    }

    /**
     * A chart that shows a place's series together leaves the arrows up and down alone, and Escape with nothing to
     * let go of: they are a page's to scroll by and a dialog's to close by.
     */
    @Test
    fun a_key_the_chart_has_no_use_for_is_left_to_what_is_around_it() = runComposeUiTest {
        val state = ChartState()
        val heard = mutableListOf<Key>()
        setKeyboardContent {
            TestTheme {
                KeysHeard(onKey = { heard += it }) { Visits(state = state) }
            }
        }
        // Android moves the focus by an arrow, a page key, Enter or Escape that nothing takes, to the legend's
        // entries here: the plot is given it back before each key.
        listOf(Key.Escape, Key.DirectionUp, Key.DirectionDown, Key.A, Key.Enter).forEach { key ->
            plot().requestFocus()
            press(key)
        }
        assertEquals(listOf(Key.Escape, Key.DirectionUp, Key.DirectionDown, Key.A, Key.Enter), heard)
        heard.clear()
        plot().requestFocus()
        listOf(Key.DirectionRight, Key.MoveEnd, Key.Enter, Key.Escape).forEach { press(it) }
        assertEquals(emptyList(), heard)
        assertNull(state.selection)
    }

    /** What the keys went to is let go of when the focus leaves the chart, and what a pointer is over is not. */
    @Test
    fun what_the_keys_point_at_is_let_go_of_when_the_focus_leaves() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent {
            TestTheme {
                Column {
                    Visits(state = state)
                    PantrixChart(series = visitSeries().take(1), tagKey = "other")
                }
            }
        }
        plot().requestFocus()
        press(Key.DirectionRight)
        assertEquals(ChartSelection("Jan"), state.selection)
        onNodeWithTag("Chart_other.Plot").requestFocus()
        waitForIdle()
        assertNull(state.selection)
        // A mouse's place is the mouse's: the focus going elsewhere does not take it.
        plot().requestFocus()
        val third = overPlace(3)
        plot().performMouseInput { moveTo(third) }
        waitForIdle()
        onNodeWithTag("Chart_other.Plot").requestFocus()
        waitForIdle()
        assertEquals(ChartSelection("Mar"), state.selection)
    }

    /**
     * A pointer takes over what the keys went to: once a mouse has pointed, the place is the mouse's, and goes when
     * the mouse leaves. What the keys go to with the mouse over the plot stays when the mouse leaves.
     */
    @Test
    fun a_place_is_the_keys_or_the_pointer_s_by_which_pointed_last() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent {
            TestTheme { Visits(tooltip = ChartTooltip(shared = false), state = state) }
        }
        plot().requestFocus()
        press(Key.DirectionRight)
        assertEquals(ChartSelection("Jan", series = "desktop"), state.selection)
        val high = overPlace(2, down = 0.2f)
        plot().performMouseInput { moveTo(high) }
        waitForIdle()
        assertEquals(ChartSelection("Feb", series = "desktop"), state.selection)
        plot().performMouseInput { exit() }
        waitForIdle()
        assertNull(state.selection, "the mouse's place goes with the mouse")
        // The other way round: the mouse points, the keys go on from there, and the mouse leaves.
        plot().performMouseInput { moveTo(high) }
        waitForIdle()
        press(Key.DirectionDown)
        assertEquals(ChartSelection("Feb", series = "mobile"), state.selection)
        plot().performMouseInput { exit() }
        waitForIdle()
        assertEquals(ChartSelection("Feb", series = "mobile"), state.selection, "the keys' place stays")
    }

    /** What a finger touched after the keys went somewhere is the finger's: the focus leaving does not take it. */
    @Test
    fun a_finger_s_place_stays_when_the_focus_leaves() = runComposeUiTest {
        val state = ChartState()
        setContent {
            TestTheme {
                Column {
                    Visits(state = state)
                    PantrixChart(series = visitSeries().take(1), tagKey = "other")
                }
            }
        }
        plot().requestFocus()
        press(Key.DirectionRight)
        assertEquals(ChartSelection("Jan"), state.selection)
        val third = overPlace(3)
        plot().performTouchInput { click(third) }
        waitForIdle()
        assertEquals(ChartSelection("Mar"), state.selection)
        onNodeWithTag("Chart_other.Plot").requestFocus()
        waitForIdle()
        assertEquals(ChartSelection("Mar"), state.selection)
    }

    /**
     * A chart lets go only of what it pointed at itself. Of two charts with one state, the one the focus leaves
     * keeps the place the other's mouse points at, and the one the mouse leaves keeps the place the other's keys
     * went to.
     */
    @Test
    fun a_chart_lets_go_only_of_what_it_pointed_at_itself() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent {
            TestTheme {
                Column {
                    Visits(state = state)
                    PantrixChart(series = visitSeries(), state = state, tagKey = "other")
                }
            }
        }
        val other = onNodeWithTag("Chart_other.Plot")
        other.requestFocus()
        other.performKeyInput { pressKey(Key.DirectionRight) }
        waitForIdle()
        assertEquals(ChartSelection("Jan"), state.selection)
        val third = overPlace(3)
        plot().performMouseInput { moveTo(third) }
        waitForIdle()
        assertEquals(ChartSelection("Mar"), state.selection)
        plot().requestFocus()
        waitForIdle()
        assertEquals(ChartSelection("Mar"), state.selection, "the focus left a chart whose place this no longer was")
        // The mouse is still over the first chart; the keys of the other go on to the last place.
        other.requestFocus()
        other.performKeyInput { pressKey(Key.MoveEnd) }
        waitForIdle()
        assertEquals(ChartSelection("Apr"), state.selection)
        plot().performMouseInput { exit() }
        waitForIdle()
        assertEquals(ChartSelection("Apr"), state.selection, "the mouse left a chart whose place this no longer was")
    }

    /** A chart with no places has nowhere for the keys to go: it leaves every one of them to what is around it. */
    @Test
    fun a_chart_with_no_places_leaves_the_keys_alone() = runComposeUiTest {
        val state = ChartState()
        val heard = mutableListOf<Key>()
        val keys = listOf(Key.DirectionRight, Key.DirectionLeft, Key.MoveHome, Key.MoveEnd, Key.Enter, Key.Escape)
        setKeyboardContent {
            TestTheme {
                KeysHeard(onKey = { heard += it }) { Visits(series = emptyList(), state = state) }
            }
        }
        plot().requestFocus()
        keys.forEach { press(it) }
        assertEquals(keys, heard)
        assertNull(state.selection)
    }

    /**
     * A press on a value hands it to whoever asked: with a mouse and with a finger the value of the series nearest
     * the press, with Enter and Space the value that is pointed at.
     */
    @Test
    fun a_press_hands_over_the_value_that_is_pressed() = runComposeUiTest {
        val pressed = mutableListOf<ChartPoint>()
        val state = ChartState()
        setKeyboardContent {
            TestTheme { Visits(state = state, onSelect = { pressed += it }) }
        }
        val high = overPlace(2, down = 0.2f)
        val low = overPlace(2, down = 0.9f)
        plot().performMouseInput { click(high) }
        waitForIdle()
        plot().performMouseInput { click(low) }
        waitForIdle()
        assertEquals(listOf("desktop" to 300.0, "mobile" to 80.0), pressed.map { it.series to it.value })
        val point = pressed.first()
        assertEquals(listOf("Desktop", "Feb", "Feb", "300"), listOf(point.name, point.x, point.label, point.text))
        pressed.clear()
        plot().requestFocus()
        press(Key.MoveEnd)
        press(Key.Enter)
        press(Key.Spacebar)
        assertEquals(listOf("Apr" to "desktop", "Apr" to "desktop"), pressed.map { it.x to it.series })
    }

    /** A screen reader's press on a place hands over the place's first value, and points at the place. */
    @Test
    fun a_screen_reader_presses_a_place() = runComposeUiTest {
        val pressed = mutableListOf<ChartPoint>()
        val analytics = RecordingAnalytics()
        var asks by mutableStateOf(true)
        val state = ChartState()
        setContent {
            TestTheme(analytics = analytics) {
                Visits(state = state, onSelect = if (asks) ({ pressed += it }) else null)
            }
        }
        onNodeWithTag(chartPlace(3)).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        assertEquals(listOf("desktop" to 200.0), pressed.map { it.series to it.value })
        assertEquals(ChartSelection("Mar"), state.selection)
        assertEquals(
            listOf(PantrixUiEvent("Chart", "select", CHART, null, mapOf("series" to "desktop"))),
            analytics.events
        )
        // A chart nobody asked presses of gives a place nothing to press.
        asks = false
        waitForIdle()
        val actions = onNodeWithTag(chartPlace(3)).fetchSemanticsNode().config
        assertTrue(SemanticsActions.OnClick !in actions, "a place of a chart that hands no presses over is pressed")
    }

    /**
     * A finger presses the series whose value is nearest to it. A screen reader has the first of a place's by a press
     * on the place, and each of the others by an action of the place, called by the series. What it presses is pointed
     * at: the one series where the tooltip tells them apart, and the place where it does not.
     */
    @Test
    fun a_screen_reader_presses_each_series_of_a_place() = runComposeUiTest {
        val pressed = mutableListOf<ChartPoint>()
        var shared by mutableStateOf(false)
        var asks by mutableStateOf(true)
        val state = ChartState()
        setContent {
            TestTheme {
                val onSelect: (ChartPoint) -> Unit = { pressed += it }
                Visits(tooltip = ChartTooltip(shared = shared), state = state, onSelect = onSelect.takeIf { asks })
            }
        }

        fun actions() = onNodeWithTag(chartPlace(3)).fetchSemanticsNode().config.getOrNull(CustomActions).orEmpty()
        onNodeWithTag(chartPlace(3)).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        assertEquals(ChartSelection("Mar", series = "desktop"), state.selection)
        assertEquals(listOf("Mobile"), actions().map { it.label })
        runOnIdle { assertTrue(actions().single().action()) }
        waitForIdle()
        assertEquals(ChartSelection("Mar", series = "mobile"), state.selection)
        shared = true
        waitForIdle()
        runOnIdle { assertTrue(actions().single().action()) }
        waitForIdle()
        assertEquals(ChartSelection("Mar"), state.selection, "a place whose series are pointed at together")
        assertEquals(listOf("desktop", "mobile", "mobile"), pressed.map { it.series })
        asks = false
        waitForIdle()
        assertEquals(emptyList(), actions(), "a chart that hands no presses over")
    }

    /**
     * A press on a value and a press on a legend's entry are reported, by the series' key and never by a value: a
     * chart that hands no presses over reports none.
     */
    @Test
    fun presses_are_reported_by_the_series_key() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var asks by mutableStateOf(true)
        setContent {
            TestTheme(analytics = analytics) {
                Visits(onSelect = if (asks) ({}) else null)
            }
        }
        val high = overPlace(4, down = 0.1f)
        plot().performMouseInput { click(high) }
        waitForIdle()
        onNodeWithTag(chartLegend("mobile")).performClick()
        waitForIdle()
        onNodeWithTag(chartLegend("mobile")).performClick()
        waitForIdle()
        assertEquals(
            listOf(
                PantrixUiEvent("Chart", "select", CHART, null, mapOf("series" to "desktop")),
                PantrixUiEvent("Chart", "toggle", CHART, null, mapOf("series" to "mobile", "shown" to "false")),
                PantrixUiEvent("Chart", "toggle", CHART, null, mapOf("series" to "mobile", "shown" to "true"))
            ),
            analytics.events
        )
        analytics.clear()
        asks = false
        waitForIdle()
        plot().performMouseInput { click(high) }
        waitForIdle()
        assertEquals(emptyList(), analytics.events)
    }

    /** Two charts given one state are one to their reader: a place pointed at in the one is marked in the other. */
    @Test
    fun two_charts_with_one_state_point_at_the_same_place() = runComposeUiTest {
        val state = ChartState()
        setContent {
            TestTheme {
                Column {
                    Visits(state = state)
                    PantrixChart(series = visitSeries(FOUR_MONTHS.drop(1)), state = state, tagKey = "other")
                }
            }
        }
        val third = overPlace(3)
        plot().performMouseInput { moveTo(third) }
        waitForIdle()
        onNodeWithTag(CHART_TOOLTIP).assertExists()
        onNodeWithTag("Chart_other.Tooltip").assertExists()
        // The first month is a place of the first chart alone: the other has nothing to show for it.
        val first = overPlace(1)
        plot().performMouseInput { moveTo(first) }
        waitForIdle()
        onNodeWithTag(CHART_TOOLTIP).assertExists()
        onNodeWithTag("Chart_other.Tooltip").assertDoesNotExist()
        onNodeWithTag(chartLegend("desktop")).performClick()
        waitForIdle()
        assertEquals("Feb: 80", saidOf("Chart_other.Point_1"))
    }

    /**
     * The keys go through a chart's parts as the eye does: the legend before the plot where it stands above it, and
     * after it where it stands under it.
     */
    @Test
    fun the_keys_reach_the_legend_and_the_plot_in_the_order_they_stand() = runComposeUiTest {
        var position by mutableStateOf(ChartLegendPosition.Top)
        setKeyboardContent {
            TestTheme {
                Column {
                    Box(Modifier.size(20.dp).testTag("before").focusable())
                    Visits(legend = ChartLegend(position = position))
                    Box(Modifier.size(20.dp).testTag("after").focusable())
                }
            }
        }
        ChartLegendPosition.entries.forEach { next ->
            position = next
            waitForIdle()
            val legendFirst = next == ChartLegendPosition.Top || next == ChartLegendPosition.Start
            val entries = listOf(chartLegend("desktop"), chartLegend("mobile"))
            val parts = if (legendFirst) entries + CHART_PLOT else listOf(CHART_PLOT) + entries
            // From what is before the chart to what is after it: the parts of a chart alone are a ring, which the
            // keys go round the same way whichever part is first.
            var at = "before"
            onNodeWithTag(at).requestFocus()
            (parts + "after").forEach { expected ->
                onNodeWithTag(at).performKeyInput { pressKey(Key.Tab) }
                waitForIdle()
                onNodeWithTag(expected).assertIsFocused()
                at = expected
            }
        }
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
                    Box(Modifier.size(20.dp).testTag("before").focusable())
                    Visits()
                }
            }
        }
        onNodeWithTag("before").requestFocus()
        waitForIdle()
        val second = overPlace(2)
        plot().performMouseInput { click(second) }
        waitForIdle()
        onNodeWithTag("before").assertIsFocused()
    }

    /** A chart with no tooltip points at a place's series together: it has no card to tell them apart in. */
    @Test
    fun a_chart_with_no_tooltip_points_at_the_place() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent { TestTheme { Visits(tooltip = null, state = state) } }
        val high = overPlace(2, down = 0.2f)
        plot().performMouseInput { moveTo(high) }
        waitForIdle()
        assertEquals(ChartSelection("Feb"), state.selection)
    }

    /** Hears the keys that what it holds did not take: what is left for a page, or a dialog, around a chart. */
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

    private fun ComposeUiTest.plot(): SemanticsNodeInteraction = onNodeWithTag(CHART_PLOT)

    private fun ComposeUiTest.press(key: Key) {
        plot().performKeyInput { pressKey(key) }
        waitForIdle()
    }

    private companion object {
        /** In how many moves a finger is drawn from the first place to the last. */
        const val STEPS = 24
    }
}
