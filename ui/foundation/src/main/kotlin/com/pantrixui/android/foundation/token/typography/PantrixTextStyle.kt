package com.pantrixui.android.foundation.token.typography

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.structuralEqualityPolicy
import androidx.compose.ui.text.TextStyle

/**
 * The style that text is set in where it is given none, for everything inside whatever provides it: what
 * `PantrixText`, `PantrixLink` and `PantrixAutoText` take when no style is given them. The theme starts it at its
 * scale's [PantrixTypography.label], the base text. What a card, a dialog and a popover hold is prose more often than
 * not, and is set in its [PantrixTypography.body]. A part of a screen that reads in another role, a page of prose in
 * the body's, provides that one with [ProvidePantrixTextStyle].
 *
 * Compose Foundation's own `BasicText` reads no such value: given no style it sets its text in `TextStyle.Default`,
 * the system's typeface at 14sp. A text of an app's own that is not one of Pantrix's takes this one itself:
 * `BasicText(text, style = LocalPantrixTextStyle.current)`. [TextStyle.Default] is also what this holds outside a
 * `PantrixTheme`.
 */
public val LocalPantrixTextStyle: ProvidableCompositionLocal<TextStyle> =
    compositionLocalOf(structuralEqualityPolicy()) { TextStyle.Default }

/**
 * Sets the text in [content] that is given no style in [style] over the one around it: what [style] sets wins, and
 * what it leaves out stays as it was, so `TextStyle(fontWeight = FontWeight.SemiBold)` makes the text around heavier
 * and keeps its size.
 */
@Composable
public fun ProvidePantrixTextStyle(
    style: TextStyle,
    content: @Composable () -> Unit
) {
    val merged = LocalPantrixTextStyle.current.merge(style)
    CompositionLocalProvider(LocalPantrixTextStyle provides merged, content = content)
}
