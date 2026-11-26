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
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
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
 * Pointing at a scatter chart: which point a mouse, a finger and the keys point at, what lets go of it, and what a
 * press hands over.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ScatterChartPointingTest {
    /** A mouse on a point, or near it, points at it, and lets go of it as it goes off it and as it leaves. */
    @Test
    fun a_mouse_near_a_point_points_at_it() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Study(state = state) } }
        val middle = overPoint("treated", 3)
        plot().performMouseInput { moveTo(middle) }
        waitForIdle()
        assertEquals(ChartSelection(2, "treated"), state.selection)
        // Four from its middle to its edge, and eight of slack: eleven away is near enough, past twelve is not.
        plot().performMouseInput { moveTo(middle + Offset(11f, 0f)) }
        waitForIdle()
        assertEquals(ChartSelection(2, "treated"), state.selection, "near enough")
        plot().performMouseInput { moveTo(middle + Offset(0f, 12.6f)) }
        waitForIdle()
        assertNull(state.selection, "off every point")
        plot().performMouseInput { moveTo(overPoint("control", 2)) }
        waitForIdle()
        assertEquals(ChartSelection(1, "control"), state.selection)
        plot().performMouseInput { exit() }
        waitForIdle()
        assertNull(state.selection)
    }

    /**
     * A finger points at a point by a touch on it or near it, and the touch hands the point over; a touch on the
     * point it points at lets go of it, and so does a touch off every point.
     */
    @Test
    fun a_finger_points_at_a_point_by_a_touch() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        setContent { TestTheme { Study(state = state, onSelect = { pressed += it }) } }
        val middle = overPoint("treated", 3)
        // A finger covers what it aims at: twenty from the point's edge still points at it, and no more.
        plot().performTouchInput { click(middle + Offset(24.6f, 0f)) }
        waitForIdle()
        assertNull(state.selection, "too far from the point")
        plot().performTouchInput { click(middle + Offset(22f, 0f)) }
        waitForIdle()
        assertEquals(ChartSelection(2, "treated"), state.selection)
        plot().performTouchInput { click(middle) }
        waitForIdle()
        assertNull(state.selection, "a touch on the point that is pointed at lets go")
        plot().performTouchInput { click(overPoint("control", 1)) }
        waitForIdle()
        assertEquals(ChartSelection(0, "control"), state.selection)
        plot().performTouchInput { click(middle + Offset(0f, 40f)) }
        waitForIdle()
        assertNull(state.selection, "and so does a touch off every point")
        assertEquals(listOf("treated" to 2, "control" to 0), pressed.map { it.series to it.x })
        val handed = pressed.first()
        assertEquals(listOf("Treated", "Treated", "50"), listOf(handed.name, handed.label, handed.text))
        assertEquals(50.0, handed.value)
    }

    /**
     * In a chart too small for the card anywhere about the point it shows, the card stands in the corner furthest
     * from the point and leaves the point in sight.
     */
    @Test
    fun a_card_with_no_room_about_its_point_stands_in_the_furthest_corner() = runComposeUiTest {
        val state = ChartState()
        // The five points of the study, and one a little under the middle, which has the card in the top corner.
        val six = studySeries(treated = THE_TREATED + Reading(60, 35))
        setContent {
            TestTheme {
                Study(six, modifier = Modifier.height(110.dp), width = 160.dp, legend = null, state = state)
            }
        }
        (0..5).forEach { index ->
            state.selection = ChartSelection(index, "treated")
            waitForIdle()
            val card = boundsOf(SCATTER_TOOLTIP)
            val point = boundsOf(scatterPoint("treated", index + 1))
            val middle = DpOffset((point.left + point.right) / 2, (point.top + point.bottom) / 2)
            val covers = middle.x in card.left..card.right && middle.y in card.top..card.bottom
            assertTrue(!covers, "the card $card over the point $index at $middle")
        }
    }

    /**
     * How near is near enough, at four pixels to a dp, where a box's place is known to an eighth of one: a finger
     * reaches twenty dp past a point's edge and a mouse eight, and neither a dp more.
     */
    @Test
    fun a_finger_reaches_further_than_a_mouse_and_no_further_than_it_does() = runComposeUiTest {
        val state = ChartState()
        setContent {
            ColorPage { Study(modifier = Modifier.height(140.dp), width = 200.dp, legend = null, state = state) }
        }
        // On the colour page a node's bounds are in the page's dp, four pixels each, and not in the test's.
        val plot = boundsOf(SCATTER_PLOT)
        val box = boundsOf(scatterPoint("treated", 3))
        val middle = Offset(
            x = ((box.left + box.right) / 2 - plot.left).value * PAGE_PIXELS,
            y = ((box.top + box.bottom) / 2 - plot.top).value * PAGE_PIXELS
        )
        // Sixteen pixels from a point's middle to its edge: a finger reaches eighty past it, a mouse thirty-two.
        plot().performTouchInput { click(middle + Offset(98f, 0f)) }
        waitForIdle()
        assertNull(state.selection, "half a dp too far for a finger")
        plot().performTouchInput { click(middle + Offset(94f, 0f)) }
        waitForIdle()
        assertEquals(ChartSelection(2, "treated"), state.selection, "half a dp inside its reach")
        plot().performTouchInput { click(middle) }
        waitForIdle()
        assertNull(state.selection)
        plot().performMouseInput { moveTo(middle + Offset(50f, 0f)) }
        waitForIdle()
        assertNull(state.selection, "half a dp too far for a mouse")
        plot().performMouseInput { moveTo(middle + Offset(46f, 0f)) }
        waitForIdle()
        assertEquals(ChartSelection(2, "treated"), state.selection)
    }

    /** Of two bubbles that lie on one another, the pointer points at the smaller where it is on both. */
    @Test
    fun the_smaller_of_two_bubbles_under_the_pointer_is_pointed_at() = runComposeUiTest {
        val state = ChartState()
        val pair = listOf(
            Reading(50, 50, weight = 100),
            Reading(50, 50, weight = 4),
            Reading(0, 0, weight = 1),
            Reading(100, 100, weight = 1)
        )
        setContent { TestTheme { Study(series = weighed(pair), state = state) } }
        val middle = overPoint("treated", 1)
        plot().performMouseInput { moveTo(middle + Offset(2f, 0f)) }
        waitForIdle()
        assertEquals(ChartSelection(1, "treated"), state.selection, "the smaller, which lies on top")
        plot().performMouseInput { moveTo(middle + Offset(15f, 0f)) }
        waitForIdle()
        assertEquals(ChartSelection(0, "treated"), state.selection, "the larger, where the pointer is on it alone")
    }

    /**
     * The arrows along the chart go from point to point of a series as they stand along it and stop at its ends,
     * the arrows up and down go to the series after and before, Home and End to the series' first point and its
     * last, Escape lets go, and Enter and Space press the point that is pointed at.
     */
    @Test
    fun the_keys_go_from_point_to_point() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        val analytics = RecordingAnalytics()
        setKeyboardContent {
            TestTheme(analytics = analytics) {
                Study(state = state, onSelect = { pressed += it })
            }
        }
        plot().requestFocus()
        // Along the chart the treated stand: (0, 0), (0, 100), (50, 50), (100, 0), (100, 100).
        val keys = listOf(
            Key.DirectionRight to ChartSelection(0, "treated"),
            Key.DirectionRight to ChartSelection(3, "treated"),
            Key.DirectionRight to ChartSelection(2, "treated"),
            Key.DirectionDown to ChartSelection(0, "control"),
            Key.DirectionDown to ChartSelection(0, "control"),
            Key.DirectionRight to ChartSelection(1, "control"),
            Key.DirectionRight to ChartSelection(1, "control"),
            // The middle is as near as the corner at the foot, and comes before it among the rows.
            Key.DirectionUp to ChartSelection(2, "treated"),
            Key.MoveHome to ChartSelection(0, "treated"),
            Key.DirectionLeft to ChartSelection(0, "treated"),
            Key.MoveEnd to ChartSelection(1, "treated"),
            Key.DirectionLeft to ChartSelection(4, "treated"),
            Key.Escape to null
        )
        keys.forEachIndexed { step, (key, expected) ->
            press(key)
            assertEquals(expected, state.selection, "after the key $step, $key")
        }
        press(Key.DirectionLeft)
        assertEquals(ChartSelection(1, "treated"), state.selection, "from no point, back is the last")
        press(Key.Enter)
        press(Key.Spacebar)
        assertEquals(listOf("treated" to 1, "treated" to 1), pressed.map { it.series to it.x })
        val reported = PantrixUiEvent("ScatterChart", "select", SCATTER, null, mapOf("series" to "treated"))
        assertEquals(listOf(reported, reported), analytics.events)
    }

    /** In a language read from the right an arrow goes the way it points: left is onwards. */
    @Test
    fun an_arrow_goes_the_way_it_points_in_a_language_read_from_the_right() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent {
            TestTheme(locale = PantrixLocale.Arabic) { Study(state = state) }
        }
        plot().requestFocus()
        press(Key.MoveHome)
        assertEquals(ChartSelection(0, "treated"), state.selection)
        press(Key.DirectionLeft)
        assertEquals(ChartSelection(3, "treated"), state.selection, "left is onwards from the right")
        press(Key.DirectionRight)
        assertEquals(ChartSelection(0, "treated"), state.selection)
    }

    /** A key the chart has no use for is left to what is around it, and so is every key of a chart of no points. */
    @Test
    fun a_key_the_chart_has_no_use_for_is_left_to_what_is_around_it() = runComposeUiTest {
        val state = ChartState()
        val heard = mutableListOf<Key>()
        var series by mutableStateOf(studySeries())
        setKeyboardContent {
            TestTheme {
                KeysHeard(onKey = { heard += it }) { Study(series = series, state = state) }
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

    /**
     * What the keys went to is let go of when the focus leaves the chart, and what a pointer is on is not; a point
     * a mouse has pressed goes when the mouse does.
     */
    @Test
    fun a_point_is_the_keys_or_the_pointer_s_by_which_pointed_last() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent {
            TestTheme {
                Column {
                    Study(state = state, onSelect = {})
                    Box(Modifier.size(20.dp).testTag(ELSEWHERE).focusable())
                }
            }
        }
        plot().requestFocus()
        press(Key.DirectionRight)
        assertEquals(ChartSelection(0, "treated"), state.selection)
        onNodeWithTag(ELSEWHERE).requestFocus()
        waitForIdle()
        assertNull(state.selection, "the keys' point goes with the focus")
        plot().requestFocus()
        plot().performMouseInput { moveTo(overPoint("treated", 3)) }
        waitForIdle()
        onNodeWithTag(ELSEWHERE).requestFocus()
        waitForIdle()
        assertEquals(ChartSelection(2, "treated"), state.selection, "the mouse's point stays when the focus leaves")
        plot().performMouseInput { click(overPoint("control", 2)) }
        waitForIdle()
        assertEquals(ChartSelection(1, "control"), state.selection)
        plot().performMouseInput { exit() }
        waitForIdle()
        assertNull(state.selection, "and goes when the mouse does")
    }

    /**
     * A screen reader presses a point by its box: the point is pointed at and handed over. A chart nobody asked
     * has nothing to press.
     */
    @Test
    fun a_screen_reader_presses_a_point_by_its_box() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        val analytics = RecordingAnalytics()
        var asks by mutableStateOf(true)
        setContent {
            TestTheme(analytics = analytics) {
                Study(state = state, onSelect = if (asks) ({ pressed += it }) else null)
            }
        }
        onNodeWithTag(scatterPoint("control", 2)).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        assertEquals(ChartSelection(1, "control"), state.selection)
        assertEquals(listOf("control" to 1), pressed.map { it.series to it.x })
        assertEquals(mapOf("series" to "control"), analytics.events.single().props)
        asks = false
        analytics.clear()
        waitForIdle()
        val actions = onNodeWithTag(scatterPoint("control", 2)).fetchSemanticsNode().config
        assertTrue(SemanticsActions.OnClick !in actions, "a point of a chart that hands no presses over is pressed")
        plot().performTouchInput { click(overPoint("treated", 3)) }
        waitForIdle()
        assertEquals(ChartSelection(2, "treated"), state.selection, "a touch still points")
        assertEquals(emptyList(), analytics.events)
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
                    Study()
                }
            }
        }
        onNodeWithTag(ELSEWHERE).requestFocus()
        waitForIdle()
        plot().performMouseInput { click(overPoint("treated", 3)) }
        waitForIdle()
        onNodeWithTag(ELSEWHERE).assertIsFocused()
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

    private fun ComposeUiTest.plot(): SemanticsNodeInteraction = onNodeWithTag(SCATTER_PLOT)

    private fun ComposeUiTest.press(key: Key) {
        plot().performKeyInput { pressKey(key) }
        waitForIdle()
    }

    private companion object {
        const val ELSEWHERE = "elsewhere"

        /** How many pixels a dp is on the colour page. */
        const val PAGE_PIXELS = 4f
    }
}
