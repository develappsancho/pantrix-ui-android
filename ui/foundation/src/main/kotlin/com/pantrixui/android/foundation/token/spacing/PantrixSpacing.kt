package com.pantrixui.android.foundation.token.spacing

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The spacing scale: the gaps and paddings layouts are built from. [scaled] applies the interface density to every
 * step but [none].
 *
 * @property none No space.
 * @property xs 4dp by default.
 * @property sm 8dp by default: the gap between a button's icon and its label.
 * @property md 12dp by default.
 * @property lg 16dp by default.
 * @property xl 24dp by default.
 * @property xxl 32dp by default, the widest step.
 */
@Immutable
public data class PantrixSpacing(
    val none: Dp = 0.dp,
    val xs: Dp = 4.dp,
    val sm: Dp = 8.dp,
    val md: Dp = 12.dp,
    val lg: Dp = 16.dp,
    val xl: Dp = 24.dp,
    val xxl: Dp = 32.dp
) {
    /**
     * Density applies here, not at each call site, so one switch rescales the whole system.
     *
     * @param factor the interface density's scale: each step is multiplied by it.
     */
    public fun scaled(factor: Float): PantrixSpacing = if (factor == 1f) {
        this
    } else {
        PantrixSpacing(
            xs = xs * factor,
            sm = sm * factor,
            md = md * factor,
            lg = lg * factor,
            xl = xl * factor,
            xxl = xxl * factor
        )
    }
}

/**
 * The spacing scale in effect, which `PantrixTheme` provides: what `PantrixTheme.spacing` reads. Outside a theme,
 * Pantrix's own.
 */
public val LocalPantrixSpacing: ProvidableCompositionLocal<PantrixSpacing> =
    staticCompositionLocalOf { PantrixSpacing() }

/** Pantrix's spacing scale. */
@Composable
public fun rememberPantrixSpacing(): PantrixSpacing {
    return remember { PantrixSpacing() }
}
