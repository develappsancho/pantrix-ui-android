package com.pantrixui.android.components.overlay.tooltip

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * What brings a tooltip up and puts it away: a pointer, the keyboard's focus, a press that is held and a press that
 * is not, each told to this as it happens, and all of them throwing [state]'s one switch.
 *
 * - **A pointer that hovers** brings the tooltip up once it has rested on the control for [restMillis], and takes it
 *   away [TOOLTIP_GRACE_MILLIS] after it has left the control and the tooltip both. The pause is what lets the pointer
 *   cross from the one to the other and stand on the tooltip while it is read (WCAG 1.4.13). A label that leaves the
 *   screen from under the pointer is one the pointer is no longer on.
 * - **A press** on the control, or anywhere but on the tooltip, puts the tooltip away at once, and what was on its way
 *   with it: who presses a control knows what it is. The tooltip comes back for a pointer that has left and returned.
 * - **A press that is held** on the control, a finger's, brings it up, and it stays when the finger lifts: who holds
 *   a press is asking what the control is, and a tooltip that went with the finger would never be read.
 * - **The keyboard's focus** brings it up at once and takes it away as it leaves. A focus that a click gave does not
 *   bring it up.
 *
 * While the tooltip is not [heard], turned off or with its control under a modal layer, none of these brings it up
 * and it is put away. What goes on is still followed, the focus above all: a control that kept the focus under a
 * dialog has not been given it again when the dialog closes, and its tooltip does not come back for it.
 *
 * This is plain logic over a coroutine scope with nothing of a composition in it, so that its timing is tested
 * without a window.
 */
internal class TooltipTriggers(
    private val state: PantrixTooltipState,
    private val scope: CoroutineScope
) {
    /** How long a pointer rests on the control before the tooltip appears, in milliseconds. */
    var restMillis: Long = 0L

    /** Whether anything brings the tooltip up. Put to false it puts the tooltip away, whoever brought it up. */
    var heard: Boolean = true
        set(value) {
            field = value
            if (!value) putAway()
        }

    private var overControl = false
    private var overLabel = false
    private var resting: Job? = null
    private var leaving: Job? = null
    private var focused = false
    private var controlWasInView = false

    /**
     * A pointer that hovers has come over [part] of the tooltip, or has left it. A finger does not hover.
     *
     * On the control it starts its rest. Leaving either part starts the pause, at the end of which the tooltip goes
     * unless the pointer is on one of the two by then.
     */
    fun pointerOver(
        part: TooltipPart,
        over: Boolean
    ) {
        val onControl = part == TooltipPart.Control
        if (over == if (onControl) overControl else overLabel) return
        if (onControl) {
            overControl = over
            resting?.cancel()
        } else {
            overLabel = over
        }
        leaving?.cancel()
        if (!over) {
            leaving = scope.launch {
                delay(TOOLTIP_GRACE_MILLIS)
                if (!overControl && !overLabel) away()
            }
        } else if (onControl) {
            resting = scope.launch {
                delay(restMillis)
                up()
            }
        }
    }

    /**
     * A press on the control has been held, as a finger holds one to ask what a control is. Says whether the tooltip
     * came up for it: where it did, that press was no press on the control.
     */
    fun pressHeld(): Boolean {
        up()
        return heard
    }

    /** The control, or something in it, has the focus or has lost it; [byKeyboard] where the keyboard is in use. */
    fun focusChanged(
        focused: Boolean,
        byKeyboard: Boolean
    ) {
        if (focused == this.focused) return
        this.focused = focused
        if (!focused) {
            away()
        } else if (byKeyboard) {
            up()
        }
    }

    /**
     * Whether any of the control is in view, told while the tooltip is up. A control that was in view and has
     * scrolled out of it takes its tooltip with it: the tooltip would stand at the edge of the window, beside nothing.
     * One that was never told to be in view, as a control drawn outside its parent's bounds is not, keeps it. What is
     * known is known for one showing.
     */
    fun controlInView(inView: Boolean) {
        if (inView) {
            controlWasInView = true
        } else if (controlWasInView) {
            putAway()
        }
    }

    /**
     * The label has left the screen. One that leaves from under a pointer tells nothing of the pointer's leaving, so
     * the pointer is on no label from here on. What was known of the control's being in view was known for that
     * showing alone, and goes here as well, for a tooltip the screen put away itself.
     */
    fun labelGone() {
        overLabel = false
        controlWasInView = false
    }

    /**
     * Puts the tooltip away and forgets what was on its way: a press on the control or anywhere but on the tooltip,
     * Escape, a window that has changed size, a tooltip that is not heard.
     */
    fun putAway() {
        resting?.cancel()
        leaving?.cancel()
        away()
    }

    private fun up() {
        if (heard) state.show()
    }

    private fun away() {
        controlWasInView = false
        state.dismiss()
    }
}

/** The two parts of a tooltip a pointer may be over: the control it names, and the label that names it. */
internal enum class TooltipPart {
    Control,
    Label
}

/**
 * How long a tooltip stays after a pointer has left it and its control, in milliseconds. Long enough to cross the gap
 * between the control and the tooltip, and short enough not to be seen as a delay.
 */
internal const val TOOLTIP_GRACE_MILLIS: Long = 150L
