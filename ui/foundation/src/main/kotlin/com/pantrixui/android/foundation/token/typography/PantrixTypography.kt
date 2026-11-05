package com.pantrixui.android.foundation.token.typography

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * Nine type roles: eight from the largest to the smallest,
 * `display > headline > title > callout > body > label > footnote > caption`, and [code] beside them, a label's size
 * in a monospace family.
 *
 * @property display Page title. Typically one per screen.
 * @property headline Section heading.
 * @property title Card, panel or dialog title.
 * @property callout Emphasised body: a lead paragraph, an empty state's description.
 * @property body Body text: a paragraph, a description, what a field is typed in.
 * @property label Control label: button, nav item, form field label, tab. The base text: what the theme starts
 *   [LocalPantrixTextStyle] at, and so what a `PantrixText` is set in when it is given no style.
 * @property footnote Supporting text: form help, error explanation, secondary guidance.
 * @property caption Metadata: timestamp, counter, table cell detail.
 * @property code Identity-bearing text: IDs, event names, code fragments; what a code block and a JSON view are written
 *   in.
 */
@Immutable
public data class PantrixTypography(
    val display: TextStyle,
    val headline: TextStyle,
    val title: TextStyle,
    val callout: TextStyle,
    val body: TextStyle,
    val label: TextStyle,
    val footnote: TextStyle,
    val caption: TextStyle,
    val code: TextStyle
)

/**
 * The type scale in effect, which `PantrixTheme` provides: what `PantrixTheme.typography` reads. Outside a theme,
 * Pantrix's own in the system's typeface.
 */
public val LocalPantrixTypography: ProvidableCompositionLocal<PantrixTypography> =
    staticCompositionLocalOf { buildPantrixTypography() }

/** Pantrix's type scale in its own face, Plus Jakarta Sans, from the library's resources. */
@Composable
public fun rememberPantrixTypography(): PantrixTypography = rememberPantrixTypography(PantrixTypeface.Default)

/**
 * Pantrix's type scale in [typeface], an app's own: the scale's sizes and weights, in the fonts the typeface names,
 * and its `code` in [codeTypeface] where one is given.
 *
 * Android reads a font where it is asked for, so the scale is given in [typeface] from the first frame, and in a new
 * one from the frame it is changed in.
 *
 * ```
 * val typography = rememberPantrixTypography(Brand, codeTypeface = BrandMono)
 * PantrixTheme(typography = typography) { App() }
 * ```
 *
 * @param typeface what every role but `code` is set in.
 * @param codeTypeface what `code` is set in: identifiers, values, a code block's lines. Without one, the system's
 *   monospace family.
 */
@Composable
public fun rememberPantrixTypography(
    typeface: PantrixTypeface,
    codeTypeface: PantrixTypeface? = null
): PantrixTypography {
    val fontFamily = rememberPantrixFontFamily(typeface)
    val codeFamily = codeTypeface?.let { rememberPantrixFontFamily(it) }
    return remember(fontFamily, codeFamily) {
        buildPantrixTypography(fontFamily, monoFamily = codeFamily ?: FontFamily.Monospace)
    }
}

/**
 * Pantrix's type scale, set in [fontFamily], with [headingFontFamily] for display, headline and title and [monoFamily]
 * for code. Pass a brand's families to keep the scale and change the face.
 */
public fun buildPantrixTypography(
    fontFamily: FontFamily = FontFamily.Default,
    headingFontFamily: FontFamily = fontFamily,
    monoFamily: FontFamily = FontFamily.Monospace
): PantrixTypography = PantrixTypography(
    display = headingFontFamily.textStyle(FontWeight.Bold, size = 36, lineHeight = 42, letterSpacing = -0.75f),
    headline = headingFontFamily.textStyle(FontWeight.Bold, size = 28, lineHeight = 34, letterSpacing = -0.5f),
    title = headingFontFamily.textStyle(FontWeight.SemiBold, size = 22, lineHeight = 28, letterSpacing = -0.2f),
    callout = fontFamily.textStyle(FontWeight.Medium, size = 18, lineHeight = 26),
    body = fontFamily.textStyle(FontWeight.Medium, size = 16, lineHeight = 24),
    label = fontFamily.textStyle(FontWeight.Medium, size = 14, lineHeight = 20),
    footnote = fontFamily.textStyle(FontWeight.Medium, size = 12, lineHeight = 16),
    caption = fontFamily.textStyle(FontWeight.Medium, size = 11, lineHeight = 14, letterSpacing = 0.1f),
    code = monoFamily.textStyle(FontWeight.Medium, size = 14, lineHeight = 20)
)

/** One role of the scale in this family: [size], [lineHeight] and [letterSpacing] in sp. */
private fun FontFamily.textStyle(
    weight: FontWeight,
    size: Int,
    lineHeight: Int,
    letterSpacing: Float = 0f
): TextStyle = TextStyle(
    fontFamily = this,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp
)
