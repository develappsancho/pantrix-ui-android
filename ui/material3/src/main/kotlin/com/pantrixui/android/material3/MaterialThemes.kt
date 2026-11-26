package com.pantrixui.android.material3

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.takeOrElse
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.typography.LocalPantrixTextStyle
import com.pantrixui.android.foundation.token.typography.rememberPantrixTypography

/**
 * A Pantrix theme made of the Material theme around it: inside a Material app, Pantrix's components in [content] take
 * its colours, its type scale and its shapes, so that a screen moved to Pantrix reads as the app's other screens do.
 *
 * The colours are [toPantrixColors] of the scheme, as dark as it; the type is [toPantrixTypography] over Pantrix's own
 * scale; the shapes are [toPantrixShapes]. Everything else is Pantrix's own, or what a `PantrixTheme` inside gives.
 *
 * At its root, Pantrix's text style is the one a Material text takes there, the scheme's large body. Its content colour
 * stays Pantrix's own, which on the theme's grounds is already the scheme's text colour: at a Material theme's root
 * Material's own is its default black, which only a Material surface replaces. Inside a Material surface,
 * [PantrixContentFromMaterial] gives Pantrix's content the surface's colour.
 *
 * Where it is the outermost Pantrix theme, it makes the icons of the status bar and the navigation bar follow the
 * scheme's dark rather than the system's dark mode. A Material app that sets them itself gives the other form
 * `followSystemBars = false`.
 */
@Composable
public fun PantrixThemeFromMaterial(content: @Composable () -> Unit) {
    PantrixThemeFromMaterial(followSystemBars = true, content = content)
}

/**
 * [PantrixThemeFromMaterial], told whether it sets the icons of the system bars.
 *
 * @param followSystemBars whether this theme, where it is the outermost Pantrix theme, makes the icons of the status
 *   bar and the navigation bar follow the scheme's dark rather than the system's dark mode. A Material app that sets
 *   them itself, or whose bars are coloured, turns it off. docs/guide/system-bars/SYSTEM_BARS_GUIDE.md has the whole
 *   of it.
 * @param content what takes the theme: Pantrix's components inside the Material app.
 */
@Composable
public fun PantrixThemeFromMaterial(
    followSystemBars: Boolean,
    content: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val shapes = MaterialTheme.shapes
    val pantrixTypography = rememberPantrixTypography()
    PantrixTheme(
        darkTheme = scheme.isDark(),
        colors = remember(scheme) { scheme.toPantrixColors() },
        typography = remember(typography, pantrixTypography) { typography.toPantrixTypography(pantrixTypography) },
        shapes = remember(shapes) { shapes.toPantrixShapes() },
        followSystemBars = followSystemBars
    ) {
        CompositionLocalProvider(LocalPantrixTextStyle provides LocalTextStyle.current, content = content)
    }
}

/**
 * A Material theme made of the Pantrix theme around it: inside a Pantrix app, Material's components in [content] take
 * its colours, its type scale and its shapes, so that a component Pantrix does not have reads as Pantrix's own do.
 *
 * The scheme is [toColorScheme] of Pantrix's colours, the type scale [toMaterialTypography] and the shapes
 * [toMaterialShapes].
 *
 * At its root, Material's content colour and text style are the ones a Pantrix text would take there:
 * [MaterialContentFromPantrix].
 */
@Composable
public fun MaterialThemeFromPantrix(content: @Composable () -> Unit) {
    val colors = PantrixTheme.colors
    val typography = PantrixTheme.typography
    val shapes = PantrixTheme.shapes
    MaterialTheme(
        colorScheme = remember(colors) { colors.toColorScheme() },
        typography = remember(typography) { typography.toMaterialTypography() },
        shapes = remember(shapes) { shapes.toMaterialShapes() }
    ) {
        MaterialContentFromPantrix(content)
    }
}

/**
 * Gives Pantrix's text and icons in [content] the colour and the style a Material text takes where this stands: what
 * Pantrix's content inside a Material surface is wrapped in, so that it reads on the surface as Material's does.
 */
@Composable
public fun PantrixContentFromMaterial(content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalPantrixContentColor provides LocalContentColor.current,
        LocalPantrixTextStyle provides LocalTextStyle.current,
        content = content
    )
}

/**
 * Gives Material's text and icons in [content] the colour and the style a Pantrix text takes where this stands: what
 * Material's content on a Pantrix surface or fill is wrapped in, so that it reads there as Pantrix's does. Where
 * nothing gives Pantrix a content colour, it is the theme's text colour.
 */
@Composable
public fun MaterialContentFromPantrix(content: @Composable () -> Unit) {
    val color = LocalPantrixContentColor.current.takeOrElse { PantrixTheme.colors.textPrimary }
    CompositionLocalProvider(
        LocalContentColor provides color,
        LocalTextStyle provides LocalPantrixTextStyle.current,
        content = content
    )
}
