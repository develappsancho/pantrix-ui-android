package com.pantrixui.android.foundation.token.contentcolor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * The colour that text and icons draw in where they are given none, for everything inside whatever provides it. A
 * component that paints a fill provides the colour that reads on it: a solid button its role's `onColor`, a surface
 * filled with a role's colour the one paired with it.
 *
 * [Color.Unspecified], the value the theme starts with, means that nothing around has provided one. It is also what
 * the theme's own grounds provide, a scaffold on the background, a surface, a card: on them each component draws in
 * its own default, `PantrixText` in `textPrimary`, `PantrixIcon` in `onSurface`, `PantrixSpinner` in the brand's
 * colour.
 */
public val LocalPantrixContentColor: ProvidableCompositionLocal<Color> = compositionLocalOf { Color.Unspecified }

/** Draws [content] in [color]. What a component wraps its slots in. */
@Composable
public fun ProvidePantrixContentColor(
    color: Color,
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalPantrixContentColor provides color, content = content)
}
