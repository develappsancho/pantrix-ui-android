package com.pantrixui.android.foundation.theme.preset

import androidx.compose.runtime.Composable
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.shape.PantrixShapes
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.typography.PantrixTypography

/**
 * A brand's look in one place: its colours, type, shapes and component overrides. `PantrixTheme(preset = …)` builds a
 * theme from it.
 */
public interface DesignPreset {
    /** The preset's name, as a picker or a log shows it. */
    public val name: String

    /** The colours: the dark set when [dark]. */
    public fun colors(dark: Boolean = false): PantrixColors

    /** The type scale, in the brand's fonts. */
    @Composable
    public fun typography(): PantrixTypography

    /** The shape scale. */
    @Composable
    public fun shapes(): PantrixShapes

    /** Each component's token overrides; none unless the brand has some. */
    public fun componentOverrides(): ComponentTokenOverrides = ComponentTokenOverrides.None
}
