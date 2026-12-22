package com.pantrixui.android.foundation.token.iconsize

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The icon size scale: the sizes icons are drawn at, the ones a screen draws itself and the components' own, which ask
 * for a step of it with an [IconSizeRole]. The interface density does not scale it: an icon is part of what a control
 * says, as its label's type is, and somebody who asked for a tighter layout has not asked for smaller icons.
 *
 * @property xs 12dp by default: an icon beside a caption, in a tag or a badge.
 * @property sm 14dp by default: an icon beside small text, in a small control.
 * @property md 16dp by default: an icon beside body text, in a field, a menu or a list.
 * @property lg 20dp by default: an icon in a control of the platform's size, a tab or a navigation item.
 * @property xl 24dp by default, the largest step: an icon that stands on its own, in a large control.
 */
@Immutable
public data class PantrixIconSizes(
    val xs: Dp = 12.dp,
    val sm: Dp = 14.dp,
    val md: Dp = 16.dp,
    val lg: Dp = 20.dp,
    val xl: Dp = 24.dp
)

/**
 * The icon size scale in effect, which `PantrixTheme` provides: what `PantrixTheme.iconSizes` reads. Outside a theme,
 * Pantrix's own.
 */
public val LocalPantrixIconSizes: ProvidableCompositionLocal<PantrixIconSizes> =
    staticCompositionLocalOf { PantrixIconSizes() }

/** Pantrix's icon size scale. */
@Composable
public fun rememberPantrixIconSizes(): PantrixIconSizes {
    return remember { PantrixIconSizes() }
}
