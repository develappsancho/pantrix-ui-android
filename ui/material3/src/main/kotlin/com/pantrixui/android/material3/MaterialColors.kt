package com.pantrixui.android.material3

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixColors

/**
 * Pantrix's colours from this Material scheme: what Pantrix's components are drawn in inside a Material app, so that
 * a screen written with them reads as the app's other screens do.
 *
 * Each colour Material has a role for comes from the scheme. The brand's role is Material's primary, the neutral one
 * its secondary, and danger its error. The backdrop is the scheme's background and a raised surface its
 * `surfaceContainerLow`, which stands forward of the background as a card does in Material. The text is drawn in the
 * scheme's `onBackground` and `onSurfaceVariant`, and the edges in its `outline` and `outlineVariant`.
 *
 * What Material has no role for comes from [base]: the success, info and warning roles, the edge under a pointer, the
 * focus ring, the colours of what is disabled, the chart's colours, and how much the scrim dims.
 *
 * @param base the Pantrix colours for what the scheme has none of: Pantrix's own by default, as dark as the scheme.
 */
public fun ColorScheme.toPantrixColors(base: PantrixColors = pantrixColorsAsDarkAs(this)): PantrixColors =
    PantrixColors(
        primary = PantrixColor(primary, onPrimary, primaryContainer, onPrimaryContainer),
        success = base.success,
        info = base.info,
        warning = base.warning,
        danger = PantrixColor(error, onError, errorContainer, onErrorContainer),
        neutral = PantrixColor(secondary, onSecondary, secondaryContainer, onSecondaryContainer),
        background = background,
        surface = surfaceContainerLow,
        onSurface = onSurface,
        disabledContainer = base.disabledContainer,
        disabledContent = base.disabledContent,
        textPrimary = onBackground,
        textSecondary = onSurfaceVariant,
        textDisabled = base.textDisabled,
        textInverse = inverseOnSurface,
        border = outline,
        borderHover = base.borderHover,
        borderStrong = outline,
        divider = outlineVariant,
        focusRing = base.focusRing,
        scrim = scrim.copy(alpha = base.scrim.alpha),
        chart = base.chart
    )

/**
 * A Material scheme from these Pantrix colours: what Material's components are drawn in inside a Pantrix app, so that
 * a component Pantrix does not have reads as Pantrix's own do.
 *
 * The brand's role is Material's primary, the neutral role its secondary, the info role its tertiary and danger its
 * error; each of them gives its fixed colours too, from its container. The scheme's surface is the backdrop, as in
 * Material's own schemes, and its containers step from the raised surface towards the text: `surfaceContainerLow` is
 * the surface, and each container after it lays a little more of the text's colour over it. `outline` is the mark of
 * a control, and `outlineVariant` the edge of a box: Material draws an outlined button, a chip and an outlined card in
 * it, so they stand out as clearly as Pantrix's own fields and chips. Material's dividers take that edge too, a step
 * stronger than Pantrix's.
 *
 * Material's scrim is opaque, and its components dim with it as they need; the one given is these colours' scrim at
 * full strength.
 */
public fun PantrixColors.toColorScheme(): ColorScheme {
    val dark = isDarkGround(background)
    // The ground farther from the text: the white surface in a light theme, the darker backdrop in a dark one.
    val farthest = if (dark) background else surface
    val toward = { amount: Float -> textPrimary.copy(alpha = amount).compositeOver(surface) }
    val highest = toward(HIGHEST)
    return ColorScheme(
        primary = primary.color,
        onPrimary = primary.onColor,
        primaryContainer = primary.container,
        onPrimaryContainer = primary.onContainer,
        inversePrimary = primary.container,
        secondary = neutral.color,
        onSecondary = neutral.onColor,
        secondaryContainer = neutral.container,
        onSecondaryContainer = neutral.onContainer,
        tertiary = info.color,
        onTertiary = info.onColor,
        tertiaryContainer = info.container,
        onTertiaryContainer = info.onContainer,
        background = background,
        onBackground = textPrimary,
        surface = background,
        onSurface = onSurface,
        surfaceVariant = highest,
        onSurfaceVariant = textSecondary,
        surfaceTint = primary.color,
        inverseSurface = neutral.color,
        inverseOnSurface = textInverse,
        error = danger.color,
        onError = danger.onColor,
        errorContainer = danger.container,
        onErrorContainer = danger.onContainer,
        outline = borderStrong,
        outlineVariant = border,
        scrim = scrim.copy(alpha = 1f),
        surfaceBright = if (dark) toward(EXTREME) else farthest,
        surfaceDim = if (dark) farthest else toward(EXTREME),
        surfaceContainer = toward(CONTAINER),
        surfaceContainerHigh = toward(HIGH),
        surfaceContainerHighest = highest,
        surfaceContainerLow = surface,
        surfaceContainerLowest = farthest,
        primaryFixed = primary.container,
        primaryFixedDim = primary.container,
        onPrimaryFixed = primary.onContainer,
        onPrimaryFixedVariant = primary.onContainer,
        secondaryFixed = neutral.container,
        secondaryFixedDim = neutral.container,
        onSecondaryFixed = neutral.onContainer,
        onSecondaryFixedVariant = neutral.onContainer,
        tertiaryFixed = info.container,
        tertiaryFixedDim = info.container,
        onTertiaryFixed = info.onContainer,
        onTertiaryFixedVariant = info.onContainer
    )
}

/** Pantrix's own colours as dark as [scheme]: the dark set when its background is. */
internal fun pantrixColorsAsDarkAs(scheme: ColorScheme): PantrixColors =
    if (scheme.isDark()) PantrixColors.Dark else PantrixColors.Light

/** Whether the scheme is a dark one: its background is a dark ground. */
internal fun ColorScheme.isDark(): Boolean = isDarkGround(background)

/** Whether [ground] is darker than the middle grey: what tells a dark theme from a light one. */
private fun isDarkGround(ground: Color): Boolean = ground.luminance() < HALF

/** The luminance below which a ground is dark. */
private const val HALF = 0.5f

/** How much of the text's colour each container lays over the surface, and the step past the highest one. */
private const val CONTAINER = 0.04f
private const val HIGH = 0.08f
private const val HIGHEST = 0.12f
private const val EXTREME = 0.16f
