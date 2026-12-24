package com.pantrixui.android.components.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.contentColorFor
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.opacity.PantrixOpacity

/**
 * What is written on the fill a component stands on, or null on the theme's own grounds.
 *
 * A fill says what is written on it with the content colour. A ground gives none, or one of the inks the theme writes
 * on its grounds with: a text field gives the icons in its slots the theme's own ink, and a card on the theme's
 * background its texts. Where what is written is such an ink, the ground is still the theme's, unless the component
 * that gave it says that it stands on a fill of its own ([LocalInkOnAFill]).
 */
@Composable
@ReadOnlyComposable
internal fun writtenOnAFill(): Color? {
    val theme = PantrixTheme.colors
    val written = LocalPantrixContentColor.current
    LocalInkOnAFill.current?.let { own -> if (own.given == written) return own.ink }
    val onAFill = written.isSpecified && written != theme.onSurface && written != theme.textPrimary &&
        written != theme.textSecondary
    return if (onAFill) written else null
}

/**
 * What is written on the fill of a component that gives what stands in it one of the theme's own inks, as a text field
 * given a container of its own gives the icons in its slots.
 *
 * @property given The colour the component gives what stands in it. What stands on another fill inside is given
 *   another, and this says nothing of it.
 * @property ink What is written on the fill.
 */
@Immutable
internal class InkOnAFill(
    val given: Color,
    val ink: Color
)

/** What the component around says of its own fill, or null. */
internal val LocalInkOnAFill: ProvidableCompositionLocal<InkOnAFill?> = compositionLocalOf { null }

/**
 * This colour, which is written on a fill, as a control that cannot be pressed is drawn in there: the theme's disabled
 * colours are for its own grounds.
 */
internal fun Color.disabledOnAFill(): Color = copy(alpha = alpha * PantrixOpacity.DisabledOnFill)

/**
 * Has what [content] draws written in [written], on a component's own [fill].
 *
 * On a [fill] that is no ground of the theme's, what stands there is told that it is on one: a line in it is a share of
 * [written] whichever colour that is, the theme's own ink among them, as the component's own edge is.
 */
@Composable
internal fun WrittenOn(
    fill: Color,
    written: Color,
    content: @Composable () -> Unit
) {
    val theme = PantrixTheme.colors
    val onAFill = written.isSpecified && fill.isSpecified && fill != theme.surface && fill != theme.background
    CompositionLocalProvider(
        LocalPantrixContentColor provides written,
        LocalInkOnAFill provides if (onAFill) InkOnAFill(given = written, ink = written) else null,
        content = content
    )
}

/**
 * What a component given [fill] writes what it holds in, where the caller gives no colour for it: none on the theme's
 * own grounds, where each thing has the theme's default, the colour the theme pairs with a role's fill, and [otherwise]
 * on a fill no role has.
 */
internal fun PantrixColors.writtenIn(
    fill: Color,
    otherwise: Color
): Color = when {
    !fill.isSpecified || fill == surface || fill == background -> Color.Unspecified
    else -> contentColorFor(fill).takeOrElse { otherwise }
}
