package com.pantrixui.android.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartTooltip
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

/**
 * A tooltip that a press pins: it stays where a place is pressed while a mouse moves on and leaves, moves to another
 * place that is pressed, and closes by the close at its head; and a place the screen sets is held the same way.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class ChartTooltipPinTest {
    /** A press holds the place: a mouse that moves on and leaves takes the tooltip nowhere, and the close closes it. */
    @Test
    fun a_press_holds_the_tooltip_until_it_is_closed() = runComposeUiTest {
        val state = ChartState()
        setContent { Pinned(state) }
        val second = overPlace(2)
        val fourth = overPlace(4)
        plot().performMouseInput { moveTo(second) }
        waitForIdle()
        // Passed over, the place is not held: the tooltip has no close, and goes with the mouse.
        onNodeWithTag(CLOSE, useUnmergedTree = true).assertDoesNotExist()
        plot().performMouseInput { click(second) }
        waitForIdle()
        onNodeWithTag(CLOSE, useUnmergedTree = true).assertExists()
        plot().performMouseInput { moveTo(fourth) }
        waitForIdle()
        assertEquals(ChartSelection("Feb"), state.selection)
        plot().performMouseInput { exit() }
        waitForIdle()
        assertEquals(ChartSelection("Feb"), state.selection)
        onNodeWithTag(CHART_TOOLTIP).assertExists()
        onNodeWithTag(CLOSE, useUnmergedTree = true).performClick()
        waitForIdle()
        // Closed, the place is let go of: what a pointer over the plot points at now is only passed over.
        onNodeWithTag(CLOSE, useUnmergedTree = true).assertDoesNotExist()
        assertNotEquals(ChartSelection("Feb"), state.selection)
    }

    /** A press on another place moves the held tooltip there. */
    @Test
    fun a_press_on_another_place_moves_it_there() = runComposeUiTest {
        val state = ChartState()
        setContent { Pinned(state) }
        val first = overPlace(1)
        val third = overPlace(3)
        plot().performMouseInput { click(first) }
        waitForIdle()
        plot().performMouseInput { click(third) }
        waitForIdle()
        assertEquals(ChartSelection("Mar"), state.selection)
        onNodeWithTag(CLOSE, useUnmergedTree = true).assertExists()
    }

    /** A place the screen sets is held as one pressed: it opens with the chart, with its close. */
    @Test
    fun a_place_the_screen_sets_is_held() = runComposeUiTest {
        val state = ChartState().apply { selection = ChartSelection("Mar") }
        setContent { Pinned(state) }
        waitForIdle()
        onNodeWithTag(CLOSE, useUnmergedTree = true).assertExists()
        plot().performMouseInput { moveTo(overPlace(1)) }
        waitForIdle()
        plot().performMouseInput { exit() }
        waitForIdle()
        assertEquals(ChartSelection("Mar"), state.selection)
    }

    /** A finger's touch holds the place too, and a second touch on it lets go of it, as without a pin. */
    @Test
    fun a_finger_holds_the_place_and_lets_go_by_a_second_touch() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Visits(tooltip = ChartTooltip(pin = true), state = state) } }
        val third = overPlace(3)
        plot().performTouchInput { click(third) }
        waitForIdle()
        onNodeWithTag(CLOSE, useUnmergedTree = true).assertExists()
        plot().performTouchInput { click(third) }
        waitForIdle()
        assertNull(state.selection)
    }

    /** A tooltip that does not pin has no close, and goes as the mouse leaves, a press or none. */
    @Test
    fun a_tooltip_that_does_not_pin_goes_with_the_mouse() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Visits(state = state) } }
        val second = overPlace(2)
        plot().performMouseInput {
            moveTo(second)
            click(second)
        }
        waitForIdle()
        onNodeWithTag(CLOSE, useUnmergedTree = true).assertDoesNotExist()
        plot().performMouseInput { exit() }
        waitForIdle()
        assertNull(state.selection)
    }

    /** A tooltip that pins says so, and two that agree in all else and not in it are two tooltips. */
    @Test
    fun a_pin_is_part_of_what_a_tooltip_is() {
        assertEquals(ChartTooltip(pin = true), ChartTooltip(pin = true))
        assertEquals(false, ChartTooltip() == ChartTooltip(pin = true))
        assertEquals(
            "ChartTooltip(shared=true, crosshair=true, pin=true, own=false)",
            ChartTooltip(pin = true).toString()
        )
    }

    private fun ComposeUiTest.plot(): SemanticsNodeInteraction = onNodeWithTag(CHART_PLOT)

    /** The tests' chart, its tooltip pinned by a press. */
    @Composable
    private fun Pinned(state: ChartState) {
        TestTheme { Visits(tooltip = ChartTooltip(pin = true), state = state) }
    }

    private companion object {
        const val CLOSE = "$CHART_TOOLTIP.Close"
    }
}
