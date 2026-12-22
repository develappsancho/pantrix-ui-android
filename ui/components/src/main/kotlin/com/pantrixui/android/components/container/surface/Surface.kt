package com.pantrixui.android.components.container.surface

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentColorFor
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.shadow.PantrixShadow
import com.pantrixui.android.foundation.token.shadow.pantrixShadow

/**
 * A container that paints [color] in [shape] and clips its content to it, with an optional one-dp [border] and a
 * shadow of [elevation].
 *
 * What it holds draws in [contentColor], or else in the colour that reads on [color] where that is a role's fill: a
 * `PantrixText` or a `PantrixIcon` inside takes it without being told. On the theme's `surface`, on its `background`
 * and on a colour the theme does not have, the surface gives none, whatever it stands on itself: each component inside
 * draws in its own default, a text in `textPrimary` and an icon in `onSurface`.
 *
 * @param modifier the surface's modifier: its size and its place.
 * @param color the fill painted in [shape]: the theme's `surface` by default.
 * @param contentColor the colour what the surface holds draws in; unspecified for the one that reads on [color].
 * @param shape the shape the fill is painted in and the content clipped to.
 * @param border the colour of a one-dp border around [shape]; unspecified for none.
 * @param elevation how high the surface stands: the height its shadow is drawn from.
 * @param shadow a shadow drawn as a page draws one, offset, blurred and coloured, under the surface: none unless given.
 *   It goes with [elevation] or in its place, as the design writes its shadows.
 * @param content what the surface holds, drawn in its content colour and clipped to [shape].
 */
@PantrixComponent(
    name = "Surface",
    category = "container",
    description = "A themed background that gives everything inside it the content colour that reads on it.",
    keywords = ["background", "container", "paper", "box", "themed background"]
)
@PantrixExample(
    title = "Tinted container",
    code = """
PantrixSurface(color = PantrixTheme.colors.primary.container) {
    PantrixText(
        text = stringResource(R.string.trial_ends_soon),
        modifier = Modifier.padding(PantrixTheme.spacing.lg)
    )
}
"""
)
@PantrixExample(
    title = "Outlined panel",
    code = """
PantrixSurface(border = PantrixTheme.colors.divider, shape = PantrixTheme.shapes.lg) {
    PanelContent()
}
"""
)
@Composable
public fun PantrixSurface(
    modifier: Modifier = Modifier,
    color: Color = PantrixTheme.colors.surface,
    contentColor: Color = Color.Unspecified,
    shape: Shape = PantrixTheme.shapes.md,
    border: Color = Color.Unspecified,
    elevation: Dp = 0.dp,
    shadow: PantrixShadow = PantrixShadow.None,
    content: @Composable BoxScope.() -> Unit
) {
    // None on a ground, and it is still provided: a surface on a fill is a ground again, and what the fill gave its
    // content does not read on it.
    val resolvedContentColor = contentColor.takeOrElse { PantrixTheme.colors.contentColorFor(color) }
    Box(
        modifier = modifier
            .pantrixShadow(shadow, shape)
            .shadow(elevation, shape, clip = false)
            .clip(shape)
            .background(color, shape)
            .thenIf(condition = border.isSpecified) { border(width = 1.dp, color = border, shape = shape) }
    ) {
        CompositionLocalProvider(LocalPantrixContentColor provides resolvedContentColor, content = { content() })
    }
}
