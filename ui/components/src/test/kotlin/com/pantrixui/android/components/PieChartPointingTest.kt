package com.pantrixui.android.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.pie.PantrixPieChart
import com.pantrixui.android.components.chart.pie.PieSlice
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Pointing at a pie: with a mouse, which points by being over a slice, with a finger, which points by touching it,
 * and with the keys, which go from slice to slice round the pie. And pressing the slice that is pointed at.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PieChartPointingTest {
    /** A mouse over a slice points at it, and lets go of it as it leaves the slice for no other, or the pie. */
    @Test
    fun a_mouse_over_a_slice_points_at_it() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Sources(state = state) } }
        assertNull(state.selection)
        val first = onThePie(FOUR_MIDDLES[0])
        val second = onThePie(FOUR_MIDDLES[1])
        plot().performMouseInput { moveTo(first) }
        waitForIdle()
        assertEquals(ChartSelection("direct"), state.selection)
        onNodeWithTag(PIE_TOOLTIP).assertExists()
        plot().performMouseInput { moveTo(second) }
        waitForIdle()
        assertEquals(ChartSelection("search"), state.selection)
        // A corner of the pie's box is on no slice.
        plot().performMouseInput { moveTo(Offset(3f, 3f)) }
        waitForIdle()
        assertNull(state.selection)
        onNodeWithTag(PIE_TOOLTIP).assertDoesNotExist()
        plot().performMouseInput { moveTo(first) }
        waitForIdle()
        plot().performMouseInput { exit() }
        waitForIdle()
        assertNull(state.selection)
    }

    /**
     * A slice is the mouse's from the edge of the hole out to where it would reach if it were pointed at: a little
     * past the rim, so that the slice that stands out does not go back under a mouse on its edge. The hole and
     * what is further out are on no slice.
     */
    @Test
    fun a_slice_reaches_from_the_hole_to_a_little_past_the_rim() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Sources(hole = 0.5f, state = state) } }
        // In a window the rim is 136 pixels from the middle, and the slice that stands out reaches four further.
        val pointed = listOf(0f, 0.45f, 0.55f, 0.98f, 1.02f, 1.07f).map { far ->
            val at = onThePie(FOUR_MIDDLES[0], far)
            plot().performMouseInput { moveTo(at) }
            waitForIdle()
            state.selection?.x
        }
        assertEquals(listOf(null, null, "direct", "direct", "direct", null), pointed)
    }

    /**
     * A finger points at a slice by touching it, and what it points at stays when it is lifted: the tooltip is read
     * with the finger out of the way. A touch on the slice it points at lets go of it, and so does a touch on none.
     */
    @Test
    fun a_finger_points_at_a_slice_by_a_touch_and_lets_go_by_another() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Sources(state = state) } }
        val third = onThePie(FOUR_MIDDLES[2])
        val first = onThePie(FOUR_MIDDLES[0])
        plot().performTouchInput { click(third) }
        waitForIdle()
        assertEquals(ChartSelection("social"), state.selection)
        plot().performTouchInput { click(first) }
        waitForIdle()
        assertEquals(ChartSelection("direct"), state.selection)
        plot().performTouchInput { click(first) }
        waitForIdle()
        assertNull(state.selection)
        plot().performTouchInput { click(third) }
        waitForIdle()
        plot().performTouchInput { click(Offset(3f, 3f)) }
        waitForIdle()
        assertNull(state.selection, "a touch on no slice lets go")
        plot().performTouchInput { click(Offset(3f, 3f)) }
        waitForIdle()
        assertNull(state.selection)
    }

    /**
     * The arrows go from slice to slice round the pie: right and down to the next, left and up to the one before,
     * and past the last to the first again. Home and End go to the first and the last, and Escape lets go.
     */
    @Test
    fun the_keys_go_round_the_pie() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent { TestTheme { Sources(state = state) } }
        plot().requestFocus()
        val went = listOf(
            Key.DirectionRight,
            Key.DirectionRight,
            Key.DirectionDown,
            Key.DirectionRight,
            Key.DirectionRight,
            Key.DirectionLeft,
            Key.DirectionUp,
            Key.MoveHome,
            Key.MoveEnd,
            Key.Escape
        ).map { key ->
            press(key)
            state.selection?.x
        }
        val expected = listOf("direct", "search", "social", "mail", "direct", "mail", "social", "direct", "mail", null)
        assertEquals(expected, went)
        // From no slice, back is the last.
        press(Key.DirectionLeft)
        assertEquals(ChartSelection("mail"), state.selection)
        onNodeWithTag(PIE_TOOLTIP).assertExists()
    }

    /** The keys pass over a slice with no part of the pie, and over one the legend has taken out. */
    @Test
    fun the_keys_pass_over_the_slices_that_are_not_drawn() = runComposeUiTest {
        val state = ChartState()
        val slices = listOf(
            PieSlice("a", "A", 1),
            PieSlice("b", "B", null),
            PieSlice("c", "C", 1),
            PieSlice("d", "D", 0),
            PieSlice("e", "E", 1)
        )
        setKeyboardContent { TestTheme { Sources(slices = slices, state = state) } }
        plot().requestFocus()
        val went = List(4) {
            press(Key.DirectionRight)
            state.selection?.x
        }
        assertEquals(listOf("a", "c", "e", "a"), went)
        state.hidden = setOf("a", "e")
        waitForIdle()
        val among = listOf(Key.MoveHome, Key.MoveEnd, Key.DirectionRight).map { key ->
            press(key)
            state.selection?.x
        }
        assertEquals(listOf("c", "c", "c"), among)
    }

    /**
     * A key the pie has no use for is left to what is around it: Escape and Enter with nothing pointed at, a
     * letter, and every key of a pie with nothing in it. They are a dialog's to close by and a page's to scroll by.
     */
    @Test
    fun a_key_the_pie_has_no_use_for_is_left_to_what_is_around_it() = runComposeUiTest {
        val state = ChartState()
        val heard = mutableListOf<Key>()
        var slices by mutableStateOf(FOUR_SOURCES)
        setKeyboardContent {
            TestTheme {
                KeysHeard(onKey = { heard += it }) { Sources(slices = slices, state = state) }
            }
        }
        plot().requestFocus()
        listOf(Key.Escape, Key.Enter, Key.Spacebar, Key.A).forEach { press(it) }
        assertEquals(listOf(Key.Escape, Key.Enter, Key.Spacebar, Key.A), heard)
        heard.clear()
        listOf(Key.DirectionRight, Key.DirectionUp, Key.MoveEnd, Key.MoveHome, Key.Enter, Key.Spacebar, Key.Escape)
            .forEach { press(it) }
        assertEquals(emptyList(), heard)
        assertNull(state.selection)
        slices = listOf(PieSlice("none", "None", null))
        waitForIdle()
        val arrows = listOf(Key.DirectionRight, Key.DirectionLeft, Key.MoveHome, Key.MoveEnd)
        arrows.forEach { press(it) }
        assertEquals(arrows, heard)
        assertNull(state.selection)
    }

    /** What the keys went to is let go of when the focus leaves the pie, and what a pointer is over is not. */
    @Test
    fun what_the_keys_point_at_is_let_go_of_when_the_focus_leaves() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent {
            TestTheme {
                Column {
                    Sources(state = state)
                    Box(Modifier.size(20.dp).testTag(ELSEWHERE).focusable())
                }
            }
        }
        plot().requestFocus()
        press(Key.DirectionRight)
        assertEquals(ChartSelection("direct"), state.selection)
        onNodeWithTag(ELSEWHERE).requestFocus()
        waitForIdle()
        assertNull(state.selection)
        // A mouse's slice is the mouse's: the focus going elsewhere does not take it.
        plot().requestFocus()
        val second = onThePie(FOUR_MIDDLES[1])
        plot().performMouseInput { moveTo(second) }
        waitForIdle()
        onNodeWithTag(ELSEWHERE).requestFocus()
        waitForIdle()
        assertEquals(ChartSelection("search"), state.selection)
    }

    /**
     * A pointer takes over what the keys went to: once a mouse has pointed, the slice is the mouse's and goes when
     * the mouse leaves. What the keys go to with the mouse over the pie stays when the mouse leaves.
     */
    @Test
    fun a_slice_is_the_keys_or_the_pointer_s_by_which_pointed_last() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent { TestTheme { Sources(state = state) } }
        plot().requestFocus()
        press(Key.DirectionRight)
        val second = onThePie(FOUR_MIDDLES[1])
        plot().performMouseInput { moveTo(second) }
        waitForIdle()
        assertEquals(ChartSelection("search"), state.selection)
        plot().performMouseInput { exit() }
        waitForIdle()
        assertNull(state.selection, "the mouse's slice goes with the mouse")
        plot().performMouseInput { moveTo(second) }
        waitForIdle()
        press(Key.DirectionRight)
        assertEquals(ChartSelection("social"), state.selection)
        plot().performMouseInput { exit() }
        waitForIdle()
        assertEquals(ChartSelection("social"), state.selection, "the keys' slice stays")
    }

    /** What a finger touched after the keys went somewhere is the finger's: the focus leaving does not take it. */
    @Test
    fun a_finger_s_slice_stays_when_the_focus_leaves() = runComposeUiTest {
        val state = ChartState()
        setContent {
            TestTheme {
                Column {
                    Sources(state = state)
                    Box(Modifier.size(20.dp).testTag(ELSEWHERE).focusable())
                }
            }
        }
        plot().requestFocus()
        press(Key.DirectionRight)
        assertEquals(ChartSelection("direct"), state.selection)
        val third = onThePie(FOUR_MIDDLES[2])
        plot().performTouchInput { click(third) }
        waitForIdle()
        assertEquals(ChartSelection("social"), state.selection)
        onNodeWithTag(ELSEWHERE).requestFocus()
        waitForIdle()
        assertEquals(ChartSelection("social"), state.selection)
    }

    /** A slice a mouse has pressed is still the mouse's: it goes when the mouse leaves the pie. */
    @Test
    fun a_slice_a_mouse_pressed_goes_when_the_mouse_leaves() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Sources(state = state) } }
        val second = onThePie(FOUR_MIDDLES[1])
        plot().performMouseInput { moveTo(second) }
        waitForIdle()
        plot().performMouseInput { click(second) }
        waitForIdle()
        assertEquals(ChartSelection("search"), state.selection)
        plot().performMouseInput { exit() }
        waitForIdle()
        assertNull(state.selection)
    }

    /**
     * A pie lets go only of what it pointed at itself. Of two pies with one state, the one the mouse leaves keeps
     * the slice the other's keys went to, and the one the focus leaves keeps the slice the other's mouse is over.
     */
    @Test
    fun a_pie_lets_go_only_of_what_it_pointed_at_itself() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent {
            TestTheme {
                Column {
                    Sources(legend = null, state = state)
                    Box(Modifier.width(PIE_WIDTH)) {
                        PantrixPieChart(slices = FOUR_SOURCES, legend = null, state = state, tagKey = "other")
                    }
                }
            }
        }
        val other = onNodeWithTag("PieChart_other.Plot")
        val second = onThePie(FOUR_MIDDLES[1])
        other.requestFocus()
        other.performKeyInput { pressKey(Key.MoveEnd) }
        waitForIdle()
        assertEquals(ChartSelection("mail"), state.selection)
        plot().performMouseInput { moveTo(Offset(3f, 3f)) }
        waitForIdle()
        plot().performMouseInput { exit() }
        waitForIdle()
        assertEquals(ChartSelection("mail"), state.selection, "the other pie's keys' slice stays")
        // The first pie's keys go to a slice, the second's mouse to another, and the focus leaves the first.
        plot().requestFocus()
        press(Key.MoveHome)
        other.performMouseInput { moveTo(second) }
        waitForIdle()
        assertEquals(ChartSelection("search"), state.selection)
        other.requestFocus()
        waitForIdle()
        assertEquals(ChartSelection("search"), state.selection, "the other pie's mouse's slice stays")
    }

    /**
     * A press on a slice hands it to whoever asked: its key as its series and its place, its name, its value, and
     * what the pie writes for it. With a mouse and a finger the slice that is pressed, with Enter and Space the
     * slice that is pointed at. A press on no slice hands nothing over.
     */
    @Test
    fun a_press_hands_over_the_slice_that_is_pressed() = runComposeUiTest {
        val pressed = mutableListOf<ChartPoint>()
        val state = ChartState()
        setKeyboardContent {
            TestTheme { Sources(state = state, onSelect = { pressed += it }) }
        }
        val second = onThePie(FOUR_MIDDLES[1])
        plot().performMouseInput { click(second) }
        waitForIdle()
        plot().performMouseInput { click(Offset(3f, 3f)) }
        waitForIdle()
        val point = pressed.single()
        assertEquals(
            listOf("search", "Search", "search", "Search", 300.0, "300 (30%)"),
            listOf(point.series, point.name, point.x, point.label, point.value, point.text)
        )
        // A mouse's press on the slice it points at presses it again: it is a finger's that lets go.
        plot().performMouseInput { click(second) }
        waitForIdle()
        assertEquals(listOf("search", "search"), pressed.map { it.series })
        assertEquals(ChartSelection("search"), state.selection)
        pressed.clear()
        plot().requestFocus()
        press(Key.MoveEnd)
        press(Key.Enter)
        press(Key.Spacebar)
        assertEquals(listOf("mail", "mail"), pressed.map { it.series })
    }

    /** A finger's touch on a slice hands it over as it points at it, and the touch that lets go of it does not. */
    @Test
    fun a_finger_s_touch_hands_over_the_slice_it_points_at() = runComposeUiTest {
        val pressed = mutableListOf<ChartPoint>()
        setContent { TestTheme { Sources(onSelect = { pressed += it }) } }
        val third = onThePie(FOUR_MIDDLES[2])
        plot().performTouchInput { click(third) }
        waitForIdle()
        plot().performTouchInput { click(third) }
        waitForIdle()
        assertEquals(listOf("social"), pressed.map { it.series })
    }

    /** A screen reader's press on a slice hands it over and points at it; a pie nobody asked has nothing to press. */
    @Test
    fun a_screen_reader_presses_a_slice() = runComposeUiTest {
        val pressed = mutableListOf<ChartPoint>()
        val analytics = RecordingAnalytics()
        var asks by mutableStateOf(true)
        val state = ChartState()
        setContent {
            TestTheme(analytics = analytics) {
                Sources(state = state, onSelect = if (asks) ({ pressed += it }) else null)
            }
        }
        onNodeWithTag(pieSlice(3)).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        assertEquals(listOf("social" to 150.0), pressed.map { it.series to it.value })
        assertEquals(ChartSelection("social"), state.selection)
        assertEquals(
            listOf(PantrixUiEvent("PieChart", "select", PIE, null, mapOf("slice" to "social"))),
            analytics.events
        )
        asks = false
        waitForIdle()
        val actions = onNodeWithTag(pieSlice(3)).fetchSemanticsNode().config
        assertTrue(SemanticsActions.OnClick !in actions, "a slice of a pie that hands no presses over is pressed")
    }

    /**
     * A press on a slice and a press on a legend's entry are reported, by the slice's key and never by a value: a
     * pie that hands no presses over reports none.
     */
    @Test
    fun presses_are_reported_by_the_slice_s_key() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var asks by mutableStateOf(true)
        setKeyboardContent {
            TestTheme(analytics = analytics) {
                Sources(onSelect = if (asks) ({}) else null)
            }
        }
        val first = onThePie(FOUR_MIDDLES[0])
        plot().performMouseInput { click(first) }
        waitForIdle()
        onNodeWithTag(pieLegend("mail")).performClick()
        waitForIdle()
        onNodeWithTag(pieLegend("mail")).performClick()
        waitForIdle()
        plot().requestFocus()
        press(Key.MoveEnd)
        press(Key.Enter)
        assertEquals(
            listOf(
                PantrixUiEvent("PieChart", "select", PIE, null, mapOf("slice" to "direct")),
                PantrixUiEvent("PieChart", "toggle", PIE, null, mapOf("slice" to "mail", "shown" to "false")),
                PantrixUiEvent("PieChart", "toggle", PIE, null, mapOf("slice" to "mail", "shown" to "true")),
                PantrixUiEvent("PieChart", "select", PIE, null, mapOf("slice" to "mail"))
            ),
            analytics.events
        )
        analytics.clear()
        asks = false
        waitForIdle()
        plot().performMouseInput { click(first) }
        waitForIdle()
        press(Key.MoveEnd)
        press(Key.Enter)
        assertEquals(emptyList(), analytics.events)
    }

    /**
     * A press on the pie leaves the focus where it is, as a touch on a button does: the arrows after it go on
     * through whatever had the focus before.
     */
    @Test
    fun a_press_leaves_the_focus_where_it_is() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                Column {
                    Box(Modifier.size(20.dp).testTag(ELSEWHERE).focusable())
                    Sources()
                }
            }
        }
        onNodeWithTag(ELSEWHERE).requestFocus()
        waitForIdle()
        val first = onThePie(FOUR_MIDDLES[0])
        plot().performMouseInput { click(first) }
        waitForIdle()
        onNodeWithTag(ELSEWHERE).assertIsFocused()
    }

    /**
     * The keys go through a pie's parts as the eye does: the legend before the pie where it stands above it or
     * where lines start, and after it otherwise.
     */
    @Test
    fun the_keys_reach_the_legend_and_the_pie_in_the_order_they_stand() = runComposeUiTest {
        var position by mutableStateOf(ChartLegendPosition.Top)
        setKeyboardContent {
            TestTheme {
                Column {
                    Box(Modifier.size(20.dp).testTag("before").focusable())
                    Sources(slices = FOUR_SOURCES.take(2), legend = ChartLegend(position = position))
                    Box(Modifier.size(20.dp).testTag("after").focusable())
                }
            }
        }
        ChartLegendPosition.entries.forEach { next ->
            position = next
            waitForIdle()
            val legendFirst = next == ChartLegendPosition.Top || next == ChartLegendPosition.Start
            val entries = listOf(pieLegend("direct"), pieLegend("search"))
            val parts = if (legendFirst) entries + PIE_PLOT else listOf(PIE_PLOT) + entries
            // From what is before the pie to what is after it: the parts of a chart alone are a ring, which the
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

    /** Hears the keys that what it holds did not take: what is left for a page, or a dialog, around a pie. */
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

    private fun ComposeUiTest.plot(): SemanticsNodeInteraction = onNodeWithTag(PIE_PLOT)

    private fun ComposeUiTest.press(key: Key) {
        plot().performKeyInput { pressKey(key) }
        waitForIdle()
    }

    private companion object {
        const val ELSEWHERE = "elsewhere"
    }
}
