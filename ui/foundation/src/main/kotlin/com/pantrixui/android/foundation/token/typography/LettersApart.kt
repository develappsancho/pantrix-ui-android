package com.pantrixui.android.foundation.token.typography

import androidx.compose.ui.text.TextStyle
import com.pantrixui.android.foundation.l10n.PantrixLocale

/**
 * This scale as a text in [locale]'s language is set in it: where the language has both a dotless ı and an i, with no
 * two letters drawn as one.
 *
 * Many a typeface, Plus Jakarta Sans among them, has one letter for an `f` and an `i` beside each other, and its `i`
 * has no dot: in Turkish that is another letter, and "grafik" is read "grafık". Such a typeface often keeps the dot in
 * a text it is told is Turkish, but Android tells it the device's language and not the theme's. So the scale asks for
 * the letters apart itself, whatever the device is set to.
 *
 * A style keeps what it asks of its typeface already, and one that says itself what becomes of its ligatures is left
 * as it is. So is [PantrixTypography.code], which is written in no language.
 */
internal fun PantrixTypography.writtenIn(locale: PantrixLocale): PantrixTypography =
    if (locale.language in DOTLESS_I_LANGUAGES) {
        copy(
            display = display.withLettersApart(),
            headline = headline.withLettersApart(),
            title = title.withLettersApart(),
            callout = callout.withLettersApart(),
            body = body.withLettersApart(),
            label = label.withLettersApart(),
            footnote = footnote.withLettersApart(),
            caption = caption.withLettersApart()
        )
    } else {
        this
    }

private fun TextStyle.withLettersApart(): TextStyle {
    val asked = fontFeatureSettings?.takeIf { it.isNotBlank() } ?: return copy(fontFeatureSettings = LETTERS_APART)
    return if (LIGATURES in asked) this else copy(fontFeatureSettings = "$asked, $LETTERS_APART")
}

/**
 * The languages whose Latin alphabet has both letters, by their primary subtag: Turkish, Azerbaijani, Crimean Tatar,
 * Gagauz, Kazakh and Tatar.
 */
private val DOTLESS_I_LANGUAGES = setOf("tr", "az", "crh", "gag", "kk", "tt")

/** The OpenType feature that draws two letters as one. */
private const val LIGATURES = "liga"

/** What a style asks its typeface for: the letters each by itself. */
private const val LETTERS_APART = "$LIGATURES 0"
