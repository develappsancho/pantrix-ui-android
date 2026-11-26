package com.pantrixui.android.components.date.common

import androidx.compose.runtime.Immutable
import com.pantrixui.android.foundation.l10n.PantrixLocale

/** The order a date field takes a day's parts in. */
public enum class DateFieldOrder {
    /** The day, the month, then the year: `18.10.2026`. */
    DayMonthYear,

    /** The month, the day, then the year: `10/18/2026`. */
    MonthDayYear,

    /** The year, the month, then the day: `2026-10-18`, as ISO 8601 writes a day. */
    YearMonthDay
}

/**
 * How a date field takes a day: the order of its parts, and the mark that stands between them. The day and the month
 * are two digits each and the year four, whatever the order, so a whole day is eight digits.
 *
 * Only the digits are typed: the field puts the mark in itself as each part is filled, and a press on Backspace after
 * it takes the digit before it away. The order is the field's setting and not a word, so it is no part of the strings
 * pack: what the pack gives a field is the letters its pattern is written in, "DD", "MM" and "YYYY".
 *
 * @property order the order the parts are typed and shown in.
 * @property separator what stands between the parts on the screen: a mark, never a letter, a digit or a space.
 */
@Immutable
public data class DateFieldFormat(
    public val order: DateFieldOrder,
    public val separator: Char
) {
    init {
        require(!separator.isLetterOrDigit() && !separator.isWhitespace()) {
            "The parts of a date are set apart by a mark: '$separator'"
        }
    }

    /** The formats most languages write a day in, and the one a locale writes it in. */
    public companion object {
        /** `18.10.2026`: Turkish, German, Russian, Polish and the Nordic languages but Swedish. */
        public val DayMonthYearDots: DateFieldFormat = DateFieldFormat(DateFieldOrder.DayMonthYear, '.')

        /** `18/10/2026`: British English, French, Spanish, Italian, Portuguese, Greek and Arabic. */
        public val DayMonthYearSlashes: DateFieldFormat = DateFieldFormat(DateFieldOrder.DayMonthYear, '/')

        /** `10/18/2026`: American English. */
        public val MonthDayYearSlashes: DateFieldFormat = DateFieldFormat(DateFieldOrder.MonthDayYear, '/')

        /** `2026-10-18`: ISO 8601, and Swedish and Lithuanian. */
        public val Iso: DateFieldFormat = DateFieldFormat(DateFieldOrder.YearMonthDay, '-')

        /**
         * The format [locale]'s language writes a day in with digits, and for English its region: the United States
         * and an English with no region name the month first, Canada writes ISO 8601, and the rest of the English
         * speaking world the day first. A language Pantrix knows no order for is given ISO 8601, which reads the same
         * everywhere.
         */
        public fun of(locale: PantrixLocale): DateFieldFormat {
            // A tag written with underscores, as Java writes a locale, is read as one written with hyphens.
            val language = locale.languageTag.split('-', '_').first().lowercase()
            return when {
                language == "en" -> englishOf(locale.regionOrNull())
                language in DOTS -> DayMonthYearDots
                language in SLASHES -> DayMonthYearSlashes
                language == "nl" -> DateFieldFormat(DateFieldOrder.DayMonthYear, '-')
                language in YEAR_FIRST_SLASHES -> DateFieldFormat(DateFieldOrder.YearMonthDay, '/')
                language in YEAR_FIRST_DOTS -> DateFieldFormat(DateFieldOrder.YearMonthDay, '.')
                else -> Iso
            }
        }

        private fun englishOf(region: String?): DateFieldFormat = when (region) {
            null, "US", "PH" -> MonthDayYearSlashes
            "CA" -> Iso
            else -> DayMonthYearSlashes
        }

        /** The languages that write the day first and set the parts apart by a point. */
        private val DOTS = "tr de ru pl cs sk fi nb no nn da ro uk az kk".split(' ').toSet()

        /** The languages that write the day first and set the parts apart by a slash. */
        private val SLASHES = setOf("fr", "es", "it", "pt", "el", "ar", "he", "id", "vi", "ms", "ur")

        /** The languages that write the year first and set the parts apart by a slash. */
        private val YEAR_FIRST_SLASHES = setOf("ja", "zh")

        /** The languages that write the year first and set the parts apart by a point. */
        private val YEAR_FIRST_DOTS = setOf("ko", "hu")
    }
}

/**
 * The region subtag of a locale, upper-cased, where it names one: `en-GB` -> `GB`, `zh-Hant-TW` -> `TW`, and the
 * three digits of a region of the world, `en-001`.
 */
private fun PantrixLocale.regionOrNull(): String? = languageTag.split('-', '_').drop(1)
    .firstOrNull { (it.length == COUNTRY && it.all(Char::isLetter)) || (it.length == AREA && it.all(Char::isDigit)) }
    ?.uppercase()

/** How long a region subtag is: two letters for a country, three digits for a region of the world. */
private const val COUNTRY = 2
private const val AREA = 3
