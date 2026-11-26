package com.pantrixui.android.components.chart.common

import androidx.compose.ui.geometry.Offset

/**
 * Where a mouse over a chart last moved to, and what it found there.
 *
 * Android moves a mouse that stands still once more after each layout of the screen, so that what is under it hears
 * of it (`AndroidComposeView`'s `resendMotionEventOnLayout`). A chart that points at something lays itself out
 * again, for the tooltip it opens or the caption it writes, and so the mouse comes again to where it was. A hand
 * that took that for a move would point again at what is under the mouse, over what the keys, a press or another
 * chart went to since. A move to where the mouse last was, over what it found there, is that move sent again, and
 * is let be; a mouse that stands still over something else, as over a chart that has changed under it, points at it.
 */
internal class StillMouse {
    private var at: Offset? = null
    private var found: Any? = null

    /** Whether a move to [to], over [now], is the mouse's own: false for its last move sent again. */
    fun moved(
        to: Offset,
        now: Any?
    ): Boolean {
        val again = to == at && now == found
        at = to
        found = now
        return !again
    }

    /** The mouse has left: where it comes in again is a move of its own. */
    fun left() {
        at = null
        found = null
    }
}
