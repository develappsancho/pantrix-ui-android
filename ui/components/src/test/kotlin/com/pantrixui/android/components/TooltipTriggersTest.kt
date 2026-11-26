package com.pantrixui.android.components

import com.pantrixui.android.components.overlay.tooltip.PantrixTooltipState
import com.pantrixui.android.components.overlay.tooltip.TOOLTIP_GRACE_MILLIS
import com.pantrixui.android.components.overlay.tooltip.TooltipPart
import com.pantrixui.android.components.overlay.tooltip.TooltipTriggers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * What brings a tooltip up and puts it away, with no window: the pointer's rest and the pause after it leaves, a
 * press, a press that is held, and the keyboard's focus. Time is the test's own, so that a wait is a number and not a
 * guess.
 *
 * The pointer rests for 400 milliseconds here.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class TooltipTriggersTest {
    @Test
    fun a_pointer_brings_it_up_once_it_has_rested_on_the_control_and_not_before() = tooltip {
        triggers.pointerOver(TooltipPart.Control, over = true)
        after(REST - 1)
        assertFalse(state.visible, "it is up before the pointer has rested")
        after(1)
        assertTrue(state.visible, "it is not up once the pointer has rested")
    }

    /** Not for a moment: neither as the rest it had begun would have ended, nor at any time after. */
    @Test
    fun a_pointer_that_leaves_just_before_it_has_rested_brings_nothing_up() = tooltip {
        triggers.pointerOver(TooltipPart.Control, over = true)
        after(REST - 1)
        triggers.pointerOver(TooltipPart.Control, over = false)
        after(1)
        assertFalse(state.visible, "it came up for a pointer that had left, as its rest would have ended")
        after(REST * 2)
        assertFalse(state.visible, "it came up for a pointer that had left")
    }

    /** One that only passed over the control: the pause after it is long over when its rest would have ended. */
    @Test
    fun a_pointer_that_only_passes_over_the_control_brings_nothing_up() = tooltip {
        triggers.pointerOver(TooltipPart.Control, over = true)
        after(1)
        triggers.pointerOver(TooltipPart.Control, over = false)
        after(REST * 2)
        assertFalse(state.visible)
    }

    @Test
    fun it_goes_a_moment_after_the_pointer_has_left_and_not_at_once() = tooltip {
        hoveredUntilItIsUp()
        triggers.pointerOver(TooltipPart.Control, over = false)
        after(TOOLTIP_GRACE_MILLIS - 1)
        assertTrue(state.visible, "it went before the pause was over")
        after(1)
        assertFalse(state.visible, "it is still up after the pause")
    }

    /**
     * The pause runs from the last time the pointer left. One that left, came back and left again is owed the whole
     * of it, not what an earlier leaving had left over.
     */
    @Test
    fun the_pause_starts_over_each_time_the_pointer_leaves() = tooltip {
        hoveredUntilItIsUp()
        triggers.pointerOver(TooltipPart.Control, over = false)
        after(TOOLTIP_GRACE_MILLIS - 1)
        triggers.pointerOver(TooltipPart.Control, over = true)
        triggers.pointerOver(TooltipPart.Control, over = false)
        after(TOOLTIP_GRACE_MILLIS - 1)
        assertTrue(state.visible, "the pause of the first leaving took it away")
        after(1)
        assertFalse(state.visible, "it is still up after the pause")
    }

    /** The pause is what lets a pointer cross the gap: on the label it keeps the tooltip, and leaving that ends it. */
    @Test
    fun a_pointer_that_crosses_onto_the_label_keeps_it_up_until_it_leaves_that_too() = tooltip {
        hoveredUntilItIsUp()
        triggers.pointerOver(TooltipPart.Control, over = false)
        after(TOOLTIP_GRACE_MILLIS - 1)
        triggers.pointerOver(TooltipPart.Label, over = true)
        after(TOOLTIP_GRACE_MILLIS * 4)
        assertTrue(state.visible, "it went with the pointer on its label")

        triggers.pointerOver(TooltipPart.Label, over = false)
        after(TOOLTIP_GRACE_MILLIS - 1)
        assertTrue(state.visible, "it went before the pause was over")
        after(1)
        assertFalse(state.visible, "it is still up after the pointer left its label")
    }

    @Test
    fun a_pointer_that_goes_back_from_the_label_to_the_control_keeps_it_up() = tooltip {
        hoveredUntilItIsUp()
        triggers.pointerOver(TooltipPart.Control, over = false)
        triggers.pointerOver(TooltipPart.Label, over = true)
        after(TOOLTIP_GRACE_MILLIS * 2)
        triggers.pointerOver(TooltipPart.Label, over = false)
        after(TOOLTIP_GRACE_MILLIS - 1)
        triggers.pointerOver(TooltipPart.Control, over = true)
        after(TOOLTIP_GRACE_MILLIS * 4)
        assertTrue(state.visible)
    }

    /**
     * The control and the label are two layers, and which of them tells first of a pointer that crosses is not one
     * order on every platform. Told to be on the label before it is told to have left the control, the pointer
     * still keeps the tooltip up; and so it does on its way back, told to be on the control before it has left the
     * label.
     */
    @Test
    fun a_pointer_that_crosses_keeps_it_up_whichever_part_tells_first() = tooltip {
        hoveredUntilItIsUp()
        triggers.pointerOver(TooltipPart.Label, over = true)
        triggers.pointerOver(TooltipPart.Control, over = false)
        after(TOOLTIP_GRACE_MILLIS * 4)
        assertTrue(state.visible, "it went with the pointer on its label")

        triggers.pointerOver(TooltipPart.Control, over = true)
        triggers.pointerOver(TooltipPart.Label, over = false)
        // As the pause ends, and not only later: the rest the pointer began on its return would bring back a tooltip
        // that had gone, and hide that it went.
        after(TOOLTIP_GRACE_MILLIS)
        assertTrue(state.visible, "it went with the pointer back on its control")
        after(TOOLTIP_GRACE_MILLIS * 4)
        assertTrue(state.visible, "it went with the pointer back on its control, later")
    }

    /**
     * A label that leaves the screen from under a pointer tells nothing of the pointer's leaving. Once it is gone the
     * pointer is on no label: the next tooltip goes as the pointer leaves the control.
     */
    @Test
    fun a_label_that_left_from_under_the_pointer_is_not_one_the_pointer_is_still_on() = tooltip {
        hoveredUntilItIsUp()
        triggers.pointerOver(TooltipPart.Control, over = false)
        triggers.pointerOver(TooltipPart.Label, over = true)
        // Escape, or its control scrolling away: put away with the pointer on it, and then gone from the screen.
        triggers.putAway()
        triggers.labelGone()

        hoveredUntilItIsUp()
        triggers.pointerOver(TooltipPart.Control, over = false)
        after(TOOLTIP_GRACE_MILLIS)
        assertFalse(state.visible, "it stayed for a pointer that was on a label long gone")
    }

    /** Only a pointer on the control rests towards a tooltip: one on a label that is fading away brings none back. */
    @Test
    fun a_pointer_on_the_label_alone_brings_nothing_up() = tooltip {
        triggers.pointerOver(TooltipPart.Label, over = true)
        after(REST * 2)
        assertFalse(state.visible)
    }

    /** Who presses a control knows what it is: the tooltip goes, and comes back only for a pointer that returns. */
    @Test
    fun a_mouse_button_on_the_control_puts_it_away_until_the_pointer_has_left_and_come_back() = tooltip {
        hoveredUntilItIsUp()
        triggers.putAway()
        assertFalse(state.visible, "it is still up with the button down")
        after(REST * 4)
        assertFalse(state.visible, "it came back with the pointer still on the control")

        triggers.pointerOver(TooltipPart.Control, over = false)
        triggers.pointerOver(TooltipPart.Control, over = true)
        after(REST)
        assertTrue(state.visible, "it does not come back for a pointer that returns")
    }

    @Test
    fun what_was_on_its_way_is_forgotten_when_it_is_put_away() = tooltip {
        triggers.pointerOver(TooltipPart.Control, over = true)
        after(REST - 1)
        triggers.putAway()
        after(REST * 2)
        assertFalse(state.visible)
    }

    /**
     * Put away, it owes nothing to what was on its way out either: a pause that had started does not take away a
     * tooltip that the keyboard brings up a moment later.
     */
    @Test
    fun what_was_on_its_way_out_is_forgotten_when_it_is_put_away() = tooltip {
        hoveredUntilItIsUp()
        triggers.pointerOver(TooltipPart.Control, over = false)
        triggers.putAway()
        triggers.focusChanged(focused = true, byKeyboard = true)
        after(TOOLTIP_GRACE_MILLIS * 4)
        assertTrue(state.visible, "the pause of the pointer that left took the keyboard's tooltip away")
    }

    /** Who holds a press is asking what the control is. The tooltip is said to have come up, and it stays. */
    @Test
    fun a_press_that_is_held_brings_it_up_and_it_stays() = tooltip {
        assertTrue(triggers.pressHeld(), "a held press is not said to have brought it up")
        assertTrue(state.visible, "a held press does not bring it up")
        after(REST * 10)
        assertTrue(state.visible, "it went by itself")
    }

    /** A press on the control, or anywhere but on the tooltip, puts it away at once, whoever brought it up. */
    @Test
    fun a_press_puts_it_away_at_once_whoever_brought_it_up() = tooltip {
        heldUp()
        triggers.putAway()
        assertFalse(state.visible, "a press left up the tooltip a held press had brought")

        triggers.focusChanged(focused = true, byKeyboard = true)
        triggers.putAway()
        assertFalse(state.visible, "a press left up the tooltip the keyboard had brought")
    }

    @Test
    fun the_keyboard_s_focus_brings_it_up_at_once_and_takes_it_away_as_it_leaves() = tooltip {
        triggers.focusChanged(focused = true, byKeyboard = true)
        assertTrue(state.visible, "the focus does not bring it up")
        triggers.focusChanged(focused = false, byKeyboard = true)
        assertFalse(state.visible, "it is still up with the focus gone")
    }

    /** A click leaves the focus on the control on the desktop and the web: that is no one asking for its name. */
    @Test
    fun a_focus_the_keyboard_did_not_give_brings_nothing_up_and_its_leaving_still_takes_it_away() = tooltip {
        triggers.focusChanged(focused = true, byKeyboard = false)
        assertFalse(state.visible, "a focus given by a click brought it up")

        heldUp()
        triggers.focusChanged(focused = false, byKeyboard = false)
        assertFalse(state.visible, "it is still up with the focus gone")
    }

    /** The focus is told again whenever anything about it changes: only its coming and its going count. */
    @Test
    fun a_focus_told_twice_is_one_focus() = tooltip {
        triggers.focusChanged(focused = true, byKeyboard = false)
        triggers.focusChanged(focused = true, byKeyboard = true)
        assertFalse(state.visible, "the same focus told again brought it up")

        heldUp()
        triggers.focusChanged(focused = true, byKeyboard = true)
        triggers.focusChanged(focused = false, byKeyboard = true)
        triggers.focusChanged(focused = false, byKeyboard = true)
        assertFalse(state.visible)
    }

    /** No pointer was over the control, so none has left it: the keyboard's tooltip stays. */
    @Test
    fun a_pointer_said_to_leave_a_control_it_was_not_over_takes_nothing_away() = tooltip {
        triggers.focusChanged(focused = true, byKeyboard = true)
        triggers.pointerOver(TooltipPart.Control, over = false)
        triggers.pointerOver(TooltipPart.Label, over = false)
        after(TOOLTIP_GRACE_MILLIS * 4)
        assertTrue(state.visible)
    }

    /** One switch: a pointer that leaves takes away a tooltip the keyboard brought up, as it takes its own. */
    @Test
    fun a_pointer_that_leaves_takes_away_the_tooltip_the_keyboard_brought_up() = tooltip {
        triggers.focusChanged(focused = true, byKeyboard = true)
        triggers.pointerOver(TooltipPart.Control, over = true)
        triggers.pointerOver(TooltipPart.Control, over = false)
        after(TOOLTIP_GRACE_MILLIS)
        assertFalse(state.visible)
    }

    @Test
    fun a_control_that_scrolls_out_of_view_takes_its_tooltip_with_it() = tooltip {
        heldUp()
        triggers.controlInView(true)
        assertTrue(state.visible, "it went with its control in view")
        triggers.controlInView(false)
        assertFalse(state.visible, "it is still up with its control out of view")
    }

    /**
     * A control drawn outside its parent's bounds is never told to be in view, though it is seen: its tooltip stays.
     * So does one that comes up again after its control has scrolled away once.
     */
    @Test
    fun a_control_that_was_never_told_to_be_in_view_keeps_its_tooltip() = tooltip {
        heldUp()
        triggers.controlInView(false)
        assertTrue(state.visible, "it went though its control was never in view")

        triggers.controlInView(true)
        triggers.controlInView(false)
        assertFalse(state.visible, "it is still up with its control out of view")
        heldUp()
        triggers.controlInView(false)
        assertTrue(state.visible, "what it knew of the last time put it away")
    }

    /**
     * Put away by the screen itself, the tooltip is told of nothing. What it knew of its control goes as its label
     * leaves the screen, and the next showing starts knowing nothing.
     */
    @Test
    fun what_was_known_of_the_control_goes_with_the_label() = tooltip {
        heldUp()
        triggers.controlInView(true)
        state.dismiss()
        triggers.labelGone()

        state.show()
        triggers.controlInView(false)
        assertTrue(state.visible, "what it knew of the last showing put it away")
    }

    /** Turned off, or with its control under a modal layer: nothing the control hears brings it up. */
    @Test
    fun a_tooltip_that_is_not_heard_is_brought_up_by_nothing() = tooltip {
        triggers.heard = false
        triggers.pointerOver(TooltipPart.Control, over = true)
        after(REST * 2)
        assertFalse(state.visible, "a pointer brought it up")
        triggers.focusChanged(focused = true, byKeyboard = true)
        assertFalse(state.visible, "the focus brought it up")
        // The press is not said to have asked for the tooltip either: it stays the control's.
        assertFalse(triggers.pressHeld(), "a held press is said to have brought it up")
        assertFalse(state.visible, "a held press brought it up")
    }

    @Test
    fun a_tooltip_that_stops_being_heard_is_put_away_with_what_was_on_its_way() = tooltip {
        heldUp()
        triggers.heard = false
        assertFalse(state.visible, "it is still up")

        triggers.heard = true
        triggers.pointerOver(TooltipPart.Control, over = true)
        after(REST - 1)
        triggers.heard = false
        after(REST * 2)
        assertFalse(state.visible, "the pointer's rest ended while it was not heard, and brought it up")
    }

    /** Whether it is heard is told at every composition. Told to be heard when it already is, it changes nothing. */
    @Test
    fun a_tooltip_told_again_that_it_is_heard_keeps_what_it_has() = tooltip {
        heldUp()
        triggers.heard = true
        assertTrue(state.visible, "being heard put away a tooltip that was up")

        triggers.putAway()
        triggers.pointerOver(TooltipPart.Control, over = true)
        after(REST - 1)
        triggers.heard = true
        after(1)
        assertTrue(state.visible, "being heard cut the pointer's rest short")
    }

    /**
     * A control that kept the focus while its tooltip was not heard, as one under a dialog does, has not been given
     * the focus again when the tooltip is heard once more: no one is asking for its name, and the tooltip stays away
     * until the focus has left and come back.
     */
    @Test
    fun a_focus_that_was_kept_while_it_was_not_heard_does_not_bring_it_back() = tooltip {
        triggers.focusChanged(focused = true, byKeyboard = true)
        triggers.heard = false
        triggers.focusChanged(focused = true, byKeyboard = true)
        triggers.heard = true
        triggers.focusChanged(focused = true, byKeyboard = true)
        assertFalse(state.visible, "the focus it had all along brought it back")

        triggers.focusChanged(focused = false, byKeyboard = true)
        triggers.focusChanged(focused = true, byKeyboard = true)
        assertTrue(state.visible, "a focus that left and came back does not bring it up")
    }

    @Test
    fun a_pointer_with_no_rest_to_wait_brings_it_up_as_it_arrives() = tooltip(rest = 0L) {
        triggers.pointerOver(TooltipPart.Control, over = true)
        after(0)
        assertTrue(state.visible)
    }

    /** One tooltip under test: its state, its triggers and the test's clock. */
    private class Case(
        val state: PantrixTooltipState,
        val triggers: TooltipTriggers,
        private val scope: TestScope
    ) {
        /** Lets [millis] pass, and whatever falls due at their end run. */
        fun after(millis: Long) {
            scope.advanceTimeBy(millis)
            scope.runCurrent()
        }

        fun hoveredUntilItIsUp() {
            triggers.pointerOver(TooltipPart.Control, over = true)
            after(REST)
            assertTrue(state.visible, "the pointer's rest did not bring it up")
        }

        fun heldUp() {
            assertTrue(triggers.pressHeld(), "the held press is not said to have brought it up")
            assertTrue(state.visible, "the held press did not bring it up")
        }
    }

    private fun tooltip(
        rest: Long = REST,
        test: Case.() -> Unit
    ) = runTest {
        val state = PantrixTooltipState(visible = false)
        val triggers = TooltipTriggers(state, backgroundScope).apply { restMillis = rest }
        Case(state, triggers, this).test()
    }

    private companion object {
        const val REST = 400L
    }
}
