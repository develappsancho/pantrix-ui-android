package com.pantrixui.android.components.overlay.anchored

import androidx.compose.foundation.ScrollState
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type

/**
 * Scrolls this state as the key [event] asks, for what holds the focus over a scrolling area and has no control in
 * it to give the focus to: text alone, which a keyboard could not reach the end of otherwise. Compose scrolls a page
 * for a control inside a scrolling area, and nothing for the area itself.
 *
 * The down and up arrows move it by [step], Page Down and Page Up by a viewport less that step, so that the last
 * lines read stay in view, and the space bar as Page Down does, or Page Up with Shift. Home and End go to its ends.
 *
 * @param step how far an arrow moves it, in pixels.
 * @return whether the key was taken: one of these, pressed down, over content that does not fit its viewport. Over
 *   content that fits, every key is left for whoever hears it next. At an end of content that does not fit, a key
 *   toward that end moves nothing and is taken all the same: the focus does not go on from the text by it.
 */
internal fun ScrollState.scrollByKey(
    event: KeyEvent,
    step: Float
): Boolean {
    val delta = if (event.type == KeyEventType.KeyDown && maxValue > 0) deltaFor(event, step) else null
    if (delta != null) dispatchRawDelta(delta)
    return delta != null
}

private fun ScrollState.deltaFor(
    event: KeyEvent,
    step: Float
): Float? {
    val page = (viewportSize - step).coerceAtLeast(step)
    return when (event.key) {
        Key.DirectionDown -> step
        Key.DirectionUp -> -step
        Key.PageDown -> page
        Key.PageUp -> -page
        Key.Spacebar -> if (event.isShiftPressed) -page else page
        Key.MoveEnd -> (maxValue - value).toFloat()
        Key.MoveHome -> -value.toFloat()
        else -> null
    }
}
