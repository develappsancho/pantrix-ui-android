package com.pantrixui.android.foundation.token.contentcolor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * The colour of the fill everything inside stands on, where an app's own fill tells it: what a component that lets
 * its ground through, as a tile of white at a sixth on a brand's blue, is read over by the theme's contrast check.
 *
 * [Color.Unspecified], the value the theme starts with, means that nothing around has told one. A translucent fill is
 * then read over the theme's background and its surface where it stands on one of the theme's own grounds, and not at
 * all on a fill of another colour, whose colour is not known. Pantrix's own surfaces and cards do not tell it.
 */
public val LocalPantrixGround: ProvidableCompositionLocal<Color> = compositionLocalOf { Color.Unspecified }

/**
 * Tells everything in [content] that it stands on [color]: an app's own fill, drawn around it, as a panel of the
 * brand's colour with tiles of white on it.
 *
 * ```
 * Box(Modifier.background(brand)) {
 *     ProvidePantrixGround(brand) {
 *         PantrixAvatar(contentDescription = null, colors = AvatarColors(container = White.copy(alpha = 1f / 6)))
 *     }
 * }
 * ```
 */
@Composable
public fun ProvidePantrixGround(
    color: Color,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalPantrixGround provides color, content = content)
}
