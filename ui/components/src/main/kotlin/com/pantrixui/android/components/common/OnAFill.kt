package com.pantrixui.android.components.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor

/**
 * What is written on the fill a component stands on, or null on the theme's own grounds.
 *
 * A fill says what is written on it with the content colour. A ground gives none, or one of the inks the theme writes
 * on its grounds with: a text field gives the icons in its slots the theme's own ink, and a card on the theme's
 * background its texts. Where what is written is such an ink, the ground is still the theme's.
 */
@Composable
@ReadOnlyComposable
internal fun writtenOnAFill(): Color? {
    val theme = PantrixTheme.colors
    val written = LocalPantrixContentColor.current
    val onAFill = written.isSpecified && written != theme.onSurface && written != theme.textPrimary &&
        written != theme.textSecondary
    return if (onAFill) written else null
}

/**
 * How much of what is written on a fill a control that cannot be pressed keeps there: the theme's disabled colours
 * are for its own grounds.
 */
internal const val DISABLED_ON_A_FILL_SHARE = 0.38f
