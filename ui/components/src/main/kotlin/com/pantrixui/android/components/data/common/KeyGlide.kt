package com.pantrixui.android.components.data.common

import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.animateTo
import androidx.compose.foundation.gestures.ScrollableState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Glides what [state] scrolls by a step at each press of a key, as far as the presses ask in all.
 *
 * A press that comes while the last one's glide is on its way takes its place, and what that glide had left to go is
 * gone with it: held down, or pressed fast, a key would scroll by less than it was pressed for. Here a press the same
 * way adds its step to what is left; one the other way starts from where the view is.
 */
internal class KeyGlide(private val state: ScrollableState) {
    /** How far the glide on its way has yet to go, in pixels: nought at rest. */
    private var left = 0f

    /** Which press the glide on its way is of: one that a later press took the place of clears nothing. */
    private var press = 0

    /** Scrolls by [step] pixels in [scope], and by what the glide on its way has left where that goes the same way. */
    fun by(
        step: Float,
        scope: CoroutineScope
    ) {
        val whole = if (left * step > 0f) left + step else step
        val mine = ++press
        left = whole
        scope.launch {
            try {
                state.scroll {
                    var gone = 0f
                    AnimationState(0f).animateTo(whole) {
                        gone += scrollBy(value - gone)
                        if (press == mine) left = whole - value
                    }
                }
            } finally {
                if (press == mine) left = 0f
            }
        }
    }
}
