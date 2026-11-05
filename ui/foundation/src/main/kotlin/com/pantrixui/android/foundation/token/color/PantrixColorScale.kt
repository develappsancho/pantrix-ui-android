package com.pantrixui.android.foundation.token.color

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * One hue in eleven steps, from all but white to all but black.
 *
 * In the default themes a role's colour is its 600 or 700 in the light theme and its 400 in the dark, and its container
 * its 100 in the light theme and its 900 in the dark, Slate's 800 for `neutral`.
 *
 * @property shade50 The lightest step, all but white.
 * @property shade100 A pale tint.
 * @property shade200 A light tint.
 * @property shade300 The last of the light tints.
 * @property shade400 A light middle step.
 * @property shade500 The middle of the scale.
 * @property shade600 A dark middle step.
 * @property shade700 A dark step.
 * @property shade800 A deeper step.
 * @property shade900 A deep step, near the end of the scale.
 * @property shade950 The darkest step, all but black.
 */
@Immutable
public data class PantrixColorScale(
    val shade50: Color,
    val shade100: Color,
    val shade200: Color,
    val shade300: Color,
    val shade400: Color,
    val shade500: Color,
    val shade600: Color,
    val shade700: Color,
    val shade800: Color,
    val shade900: Color,
    val shade950: Color
)
