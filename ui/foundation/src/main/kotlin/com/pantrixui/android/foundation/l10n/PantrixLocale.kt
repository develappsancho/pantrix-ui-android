package com.pantrixui.android.foundation.l10n

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.LayoutDirection

/**
 * A language, the direction its script runs in, and the day its calendars start a week on. [forLanguageTag] works
 * the direction out from the tag.
 *
 * @property languageTag The language as a BCP 47 tag, e.g. `tr`, `en-GB`, `ar`.
 * @property layoutDirection The direction the language's script runs in: right to left for Arabic.
 * @property firstDayOfWeek The day a week starts on in the language's calendars, as ISO 8601 numbers the days: 1 is
 *   Monday and 7 is Sunday. Unless given, Monday in Turkish, Saturday in Arabic, and Sunday in English and in every
 *   other language. A date picker that is given no first day of its own starts its weeks on this one.
 */
@Immutable
public data class PantrixLocale(
    public val languageTag: String,
    public val layoutDirection: LayoutDirection,
    public val firstDayOfWeek: Int = firstDayOfWeekOf(languageTag)
) {
    init {
        require(firstDayOfWeek in MONDAY..SUNDAY) {
            "A week starts on one of its days, 1 for Monday to 7 for Sunday: $firstDayOfWeek"
        }
    }

    /** The primary subtag, lower-cased: `en-GB` -> `en`. */
    public val language: String
        get() = languageTag.substringBefore('-').lowercase()

    /** The locales Pantrix has strings for, and [forLanguageTag] for any other. */
    public companion object {
        /** English, written from left to right, its weeks starting on Sunday. */
        public val English: PantrixLocale = PantrixLocale("en", LayoutDirection.Ltr)

        /** Turkish, written from left to right, its weeks starting on Monday. */
        public val Turkish: PantrixLocale = PantrixLocale("tr", LayoutDirection.Ltr)

        /** Arabic, written from right to left, its weeks starting on Saturday. */
        public val Arabic: PantrixLocale = PantrixLocale("ar", LayoutDirection.Rtl)

        /**
         * Right-to-left scripts, by primary subtag. Deliberately a small explicit set rather than
         * a lookup into the system's locale data: the answer must be identical on every Android version, or the
         * same screen mirrors differently on each.
         */
        private val RTL_LANGUAGES = setOf("ar", "fa", "he", "iw", "ur", "ps", "sd", "ug", "yi")

        /**
         * Builds a locale from a tag, inferring direction.
         *
         * @param tag the language as a BCP 47 tag, `tr`, `en-GB` or `ar`: its primary subtag decides the direction and
         *   the day a week starts on.
         */
        public fun forLanguageTag(tag: String): PantrixLocale {
            val primary = tag.substringBefore('-').lowercase()
            return PantrixLocale(
                languageTag = tag,
                layoutDirection = if (primary in RTL_LANGUAGES) LayoutDirection.Rtl else LayoutDirection.Ltr
            )
        }
    }
}

/** The day [languageTag]'s calendars start a week on: Monday in Turkish, Saturday in Arabic, Sunday otherwise. */
private fun firstDayOfWeekOf(languageTag: String): Int = when (languageTag.substringBefore('-').lowercase()) {
    "tr" -> MONDAY
    "ar" -> SATURDAY
    else -> SUNDAY
}

/** Monday, Saturday and Sunday, as ISO 8601 numbers the days of a week. */
private const val MONDAY = 1
private const val SATURDAY = 6
private const val SUNDAY = 7

/**
 * The language in effect, which `PantrixTheme` provides: what `PantrixTheme.locale` reads. Outside a theme, English.
 */
public val LocalPantrixLocale: ProvidableCompositionLocal<PantrixLocale> =
    staticCompositionLocalOf { PantrixLocale.English }
