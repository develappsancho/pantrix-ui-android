package com.pantrixui.android.components.common

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Draws a ring of [color] that grows out of a dot and fades, again and again, behind it, while [on]: the mark of
 * something live, as a stream that is being received. The ring is drawn past the dot's bounds and takes no room. Where
 * the system asks for less motion it is not drawn, and the dot stands still.
 *
 * The ring's place is read where it is drawn: the dot is drawn again for each frame and composed once.
 */
internal fun Modifier.pulsing(
    color: Color,
    on: Boolean
): Modifier = if (!on) {
    this
} else {
    composed {
        if (PantrixTheme.motion.reduceMotion) {
            Modifier
        } else {
            val transition = rememberInfiniteTransition(label = "PantrixPulse")
            val progress = transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(PULSE_DURATION_MS, easing = LinearOutSlowInEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "PantrixPulseRing"
            )
            Modifier.drawBehind {
                val grown = progress.value
                drawCircle(
                    color = color.copy(alpha = color.alpha * PULSE_ALPHA * (1f - grown)),
                    radius = size.minDimension / 2f * (1f + grown * PULSE_GROWTH)
                )
            }
        }
    }
}

/** How long one ring takes to grow and fade. */
private const val PULSE_DURATION_MS = 1600

/** How much of the dot's colour the ring starts in. */
private const val PULSE_ALPHA = 0.5f

/** How far past the dot the ring grows, as a share of the dot's radius. */
private const val PULSE_GROWTH = 1.4f
