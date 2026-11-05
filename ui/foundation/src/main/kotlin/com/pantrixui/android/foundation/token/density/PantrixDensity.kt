package com.pantrixui.android.foundation.token.density

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Interface density: [Comfortable] unless the app gives `PantrixTheme` another. [Compact] suits pointer input, since a
 * pointer can hit smaller targets, and [Spacious] a reader who wants more room around what is touched.
 *
 * @property scale What the density multiplies a style's air by: its heights, paddings, gaps and margins. Strokes,
 *   borders and icon sizes stay as they are.
 */
public enum class PantrixDensity(public val scale: Float) {
    /**
     * Less air, 0.85 of it: for pointer input, which hits smaller targets. A touch target never shrinks below
     * Android's 48dp.
     */
    Compact(scale = 0.85f),

    /** The default: every style as it is. */
    Comfortable(scale = 1f),

    /** More air, 1.15 of it, and touch targets as much larger. */
    Spacious(scale = 1.15f)
}

/**
 * The interface density in effect, which `PantrixTheme` provides: what `PantrixTheme.density` reads. Outside a theme,
 * [PantrixDensity.Comfortable].
 */
public val LocalPantrixDensity: ProvidableCompositionLocal<PantrixDensity> =
    staticCompositionLocalOf { PantrixDensity.Comfortable }

/** The default density, [PantrixDensity.Comfortable]. */
@Composable
public fun rememberPantrixDensity(): PantrixDensity {
    return remember { PantrixDensity.Comfortable }
}
