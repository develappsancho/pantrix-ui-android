package com.pantrixui.android.foundation.primitives

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.opacity.PantrixOpacity
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * The feedback that tells a person a control took their press, in place of a ripple: the control is covered in
 * [pressColor] while it is pressed, and the cover fades away when it is let go.
 *
 * A press shows at once. A release lets the press finish before the fade, so that even the quickest tap is seen; a
 * cancelled press, a finger that slid off or a scroll that took the gesture over, fades at once.
 *
 * @param pressColor The colour laid over the control while it is pressed: black unless given.
 * @param pressAlpha How strong that colour is at a full press, from 0 to 1: 0.1 unless given.
 */
public class PantrixPressIndication(
    private val pressColor: Color = Color.Black,
    private val pressAlpha: Float = PantrixOpacity.Press
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode {
        return PantrixPressIndicationNode(
            interactionSource = interactionSource,
            pressColor = pressColor,
            pressAlpha = pressAlpha
        )
    }

    override fun hashCode(): Int {
        var result = pressColor.hashCode()
        result = 31 * result + pressAlpha.hashCode()
        return result
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is PantrixPressIndication) return false

        if (pressColor != other.pressColor) return false
        if (pressAlpha != other.pressAlpha) return false

        return true
    }
}

/**
 * The actual indication node that handles the press animation.
 *
 * Each interaction starts its animation and moves on, so the next one is answered when it comes: a press shows at once,
 * even over a fade still running. A release lets the press finish before fading it, so that even the quickest tap is
 * seen. A cancel is no tap, since the finger slid off or a scroll took the gesture over, so it fades at once.
 *
 * @param interactionSource The source whose presses the node draws.
 * @param pressColor The overlay's colour.
 * @param pressAlpha The overlay's alpha at a full press.
 */
private class PantrixPressIndicationNode(
    private val interactionSource: InteractionSource,
    private val pressColor: Color,
    private val pressAlpha: Float
) : Modifier.Node(), DrawModifierNode {
    private val animatedAlpha = Animatable(0f)

    override fun onAttach() {
        coroutineScope.launch {
            var pressCount = 0
            var pressing: Job? = null
            var fading: Job? = null

            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> {
                        pressCount++
                        // A fade still waiting for the last press would otherwise start over this one.
                        fading?.cancel()
                        pressing = launch {
                            animatedAlpha.animateTo(
                                targetValue = pressAlpha,
                                animationSpec = spring()
                            )
                        }
                    }

                    is PressInteraction.Release,
                    is PressInteraction.Cancel -> {
                        pressCount = (pressCount - 1).coerceAtLeast(0)
                        if (pressCount == 0) {
                            val press = pressing.takeIf { interaction is PressInteraction.Release }
                            fading = launch {
                                press?.join()
                                animatedAlpha.animateTo(
                                    targetValue = 0f,
                                    animationSpec = spring()
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun ContentDrawScope.draw() {
        // Draw the original content first
        drawContent()

        // Draw the press overlay on top if there's any alpha
        val currentAlpha = animatedAlpha.value
        if (currentAlpha > 0f) {
            drawRect(
                color = pressColor.copy(alpha = currentAlpha),
                size = size
            )
        }
    }
}

/**
 * The press indication of the current theme: it darkens a control on a light ground and lightens it on a dark one,
 * so that a press is seen on either.
 *
 * @param pressAlpha How strong the cover is at a full press, from 0 to 1: 0.1 unless given.
 */
@Composable
public fun pantrixPressIndication(pressAlpha: Float = PantrixOpacity.Press): PantrixPressIndication {
    // Use white color in dark mode for better visibility
    val pressColor = if (PantrixTheme.colors.background.luminance() < 0.5f) {
        Color.White // Dark mode: use white for brightening effect
    } else {
        Color.Black // Light mode: use black for darkening effect
    }
    // Keyed, so that the overlay follows the theme when it turns dark or light.
    return remember(pressColor, pressAlpha) { PantrixPressIndication(pressColor, pressAlpha) }
}

/**
 * A press indication in a colour the caller chooses rather than the theme's. [pantrixPressIndication] follows the
 * theme.
 *
 * @param pressColor The colour laid over the control while it is pressed.
 * @param pressAlpha How strong that colour is at a full press, from 0 to 1: 0.1 unless given.
 */
@Composable
public fun pantrixPressIndicationWithColor(
    pressColor: Color,
    pressAlpha: Float = PantrixOpacity.Press
): PantrixPressIndication {
    return remember(pressColor, pressAlpha) { PantrixPressIndication(pressColor, pressAlpha) }
}
