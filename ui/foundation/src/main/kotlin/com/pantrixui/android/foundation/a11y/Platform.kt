package com.pantrixui.android.foundation.a11y

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.foundation.platform.systemIsInHighContrast
import com.pantrixui.android.foundation.token.density.PantrixDensity

/**
 * The conventions of a screen that are accessibility decisions rather than visual ones.
 *
 * @property minTouchTarget The smallest touch target a control has: the room it takes in the layout and the room a
 *   touch reaches it in, both. Android's guideline gives 48dp. `Modifier.minTouchTarget` gives a control this room.
 * @property showFocusRingOnlyForKeyboard Whether the focus ring appears only during keyboard navigation. True by
 *   default: a ring that follows a touch is noise, and the people who need it are navigating by keyboard. Kept as a
 *   flag because it is a product decision, not a law.
 * @property focusRingWidth Ring thickness. A token rather than a constant because high contrast thickens it.
 */
@Immutable
public data class PantrixPlatform(
    public val minTouchTarget: Dp = 48.dp,
    public val showFocusRingOnlyForKeyboard: Boolean = true,
    public val focusRingWidth: Dp = 2.dp
) {
    /**
     * How far a focus ring reaches past its element: a gap as wide as the ring, and the ring. It is the room what
     * scrolls keeps at its ends for the ring of what stands there, and what a lazy list adds to its content padding
     * and tells its items with `Modifier.scrollPadding`.
     */
    public val focusRingReach: Dp get() = focusRingWidth * RING_AND_GAP

    /**
     * Density applied to the touch target: Spacious enlarges it, Compact never shrinks it.
     *
     * The guideline's value is a floor, not a starting point. Compact exists to tighten spacing for
     * pointer users; it must not make the region a finger — or a hand with a tremor — has to hit
     * smaller than the guideline's minimum.
     *
     * @param density the interface density the theme is given.
     */
    public fun scaled(density: PantrixDensity): PantrixPlatform = if (density.scale <= 1f) {
        this
    } else {
        copy(minTouchTarget = minTouchTarget * density.scale)
    }

    /** Builds the conventions of a screen: [of]. */
    public companion object {
        /**
         * The conventions of a screen: Android's touch target of 48dp, and a focus ring of 2dp, thickened to 3dp in
         * [highContrast].
         */
        public fun of(highContrast: Boolean = false): PantrixPlatform =
            PantrixPlatform(focusRingWidth = if (highContrast) 3.dp else 2.dp)
    }
}

/**
 * The conventions in effect, which `PantrixTheme` provides: what `PantrixTheme.platform` reads. Outside a theme,
 * [PantrixPlatform.of]'s.
 */
public val LocalPantrixPlatform: ProvidableCompositionLocal<PantrixPlatform> =
    staticCompositionLocalOf { PantrixPlatform.of() }

/**
 * This device's conventions, with the focus ring thickened while the system is in high contrast, and followed as that
 * changes.
 */
@Composable
public fun rememberPantrixPlatform(): PantrixPlatform {
    val highContrast = systemIsInHighContrast()
    return remember(highContrast) { PantrixPlatform.of(highContrast = highContrast) }
}
