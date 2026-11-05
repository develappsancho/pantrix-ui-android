package com.pantrixui.android.foundation.token.elevation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The elevation scale: how far a surface stands out from what is under it.
 *
 * @property none Flat on what is under it.
 * @property sm 1dp by default.
 * @property md 2dp by default.
 * @property lg 4dp by default.
 * @property xl 8dp by default, the highest step.
 */
@Immutable
public data class PantrixElevation(
    val none: Dp = 0.dp,
    val sm: Dp = 1.dp,
    val md: Dp = 2.dp,
    val lg: Dp = 4.dp,
    val xl: Dp = 8.dp
)

/**
 * The depths of the shadows in effect, which `PantrixTheme` provides: what `PantrixTheme.elevation` reads. Outside a
 * theme, Pantrix's own.
 */
public val LocalPantrixElevation: ProvidableCompositionLocal<PantrixElevation> =
    staticCompositionLocalOf { PantrixElevation() }

/** Pantrix's elevation scale. */
@Composable
public fun rememberPantrixElevation(): PantrixElevation {
    return remember { PantrixElevation() }
}
