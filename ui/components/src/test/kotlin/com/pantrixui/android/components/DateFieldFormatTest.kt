package com.pantrixui.android.components

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.components.date.common.DATE_DIGITS
import com.pantrixui.android.components.date.common.DateDigitsOutput
import com.pantrixui.android.components.date.common.DateFieldFormat
import com.pantrixui.android.components.date.common.DateFieldOrder
import com.pantrixui.android.components.date.common.Typed
import com.pantrixui.android.components.date.common.digitsOf
import com.pantrixui.android.components.date.common.partsSaid
import com.pantrixui.android.components.date.common.pattern
import com.pantrixui.android.components.date.common.read
import com.pantrixui.android.components.date.common.readWritten
import com.pantrixui.android.components.date.common.yearNear
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** How a date field's format is chosen, and how its digits make a day and a day its digits. */
@RunWith(RobolectricTestRunner::class)
class DateFieldFormatTest {
    /** A language and its region give the order a day is written in, and the mark between its parts. */
    @Test
    fun a_locale_gives_the_order_and_the_mark() {
        val cases = mapOf(
            "tr" to DateFieldFormat.DayMonthYearDots,
            "tr-TR" to DateFieldFormat.DayMonthYearDots,
            "de-DE" to DateFieldFormat.DayMonthYearDots,
            "en" to DateFieldFormat.MonthDayYearSlashes,
            "en-US" to DateFieldFormat.MonthDayYearSlashes,
            "en-GB" to DateFieldFormat.DayMonthYearSlashes,
            "en-AU" to DateFieldFormat.DayMonthYearSlashes,
            "en_IN" to DateFieldFormat.DayMonthYearSlashes,
            "en-CA" to DateFieldFormat.Iso,
            "en-ca" to DateFieldFormat.Iso,
            "en-us" to DateFieldFormat.MonthDayYearSlashes,
            "en-Latn-US" to DateFieldFormat.MonthDayYearSlashes,
            "en-001" to DateFieldFormat.DayMonthYearSlashes,
            "ar" to DateFieldFormat.DayMonthYearSlashes,
            "fr-FR" to DateFieldFormat.DayMonthYearSlashes,
            "nl" to DateFieldFormat(DateFieldOrder.DayMonthYear, '-'),
            "ja" to DateFieldFormat(DateFieldOrder.YearMonthDay, '/'),
            "ko" to DateFieldFormat(DateFieldOrder.YearMonthDay, '.'),
            "sv" to DateFieldFormat.Iso,
            "xx" to DateFieldFormat.Iso
        )
        cases.forEach { (tag, format) ->
            assertEquals(format, DateFieldFormat.of(PantrixLocale(tag, LayoutDirection.Ltr)), tag)
        }
    }

    /** The parts are set apart by a mark: a letter, a digit or a space is turned down. */
    @Test
    fun the_mark_between_the_parts_is_no_letter_digit_or_space() {
        listOf('a', '7', ' ').forEach { mark ->
            assertFailsWith<IllegalArgumentException> { DateFieldFormat(DateFieldOrder.DayMonthYear, mark) }
        }
        assertEquals('·', DateFieldFormat(DateFieldOrder.DayMonthYear, '·').separator)
    }

    /** A day is its eight digits in each order, and the digits read back as the day. */
    @Test
    fun a_day_and_its_digits_in_each_order() {
        val day = PantrixDate(2026, 3, 7)
        val written = mapOf(
            DateFieldOrder.DayMonthYear to "07032026",
            DateFieldOrder.MonthDayYear to "03072026",
            DateFieldOrder.YearMonthDay to "20260307"
        )
        written.forEach { (order, digits) ->
            val format = DateFieldFormat(order, '/')
            assertEquals(digits, format.digitsOf(day), "$order")
            assertEquals(Typed.Whole(day), format.read(digits), "$order")
        }
        assertEquals("00000101", DateFieldFormat.Iso.digitsOf(PantrixDate(0, 1, 1)), "the year nought, ISO 8601's 1 BC")
        assertEquals("99991231", DateFieldFormat.Iso.digitsOf(PantrixDate(9999, 12, 31)))
        assertEquals(null, DateFieldFormat.Iso.digitsOf(PantrixDate(10000, 1, 1)), "a year of five digits")
        assertEquals(null, DateFieldFormat.Iso.digitsOf(PantrixDate(-1, 1, 1)), "a year before nought")
    }

    /** No digit is nothing, fewer than eight a part, and eight that name no day are no day. */
    @Test
    fun what_digits_that_are_no_day_make() {
        val format = DateFieldFormat.DayMonthYearDots
        assertEquals(Typed.Empty, format.read(""))
        assertEquals(Typed.Part, format.read("1"))
        assertEquals(Typed.Part, format.read("1810202"))
        assertEquals(Typed.NoSuch, format.read("31022026"), "the 31st of February")
        assertEquals(Typed.NoSuch, format.read("29022026"), "the 29th of a common year")
        assertEquals(Typed.Whole(PantrixDate(2028, 2, 29)), format.read("29022028"), "a leap year's")
        assertEquals(Typed.NoSuch, format.read("18132026"), "a 13th month")
        assertEquals(Typed.Whole(PantrixDate(2026, 1, 1)), format.read("01012026"), "the year's first day")
        assertEquals(Typed.Whole(PantrixDate(2026, 12, 31)), format.read("31122026"), "the year's last day")
        assertEquals(Typed.NoSuch, format.read("00102026"), "a day nought")
        assertEquals(Typed.NoSuch, format.read("18002026"), "a month nought")
        assertEquals(Typed.NoSuch, DateFieldFormat.Iso.read("20261032"))
        assertEquals(DATE_DIGITS, "18102026".length)
    }

    /** The pattern is written in the language's letters, in the format's order, and its order in words. */
    @Test
    fun the_pattern_and_the_order_in_words() {
        assertEquals("GG.AA.YYYY", DateFieldFormat.DayMonthYearDots.pattern(PantrixStrings.Turkish))
        assertEquals("MM/DD/YYYY", DateFieldFormat.MonthDayYearSlashes.pattern(PantrixStrings.English))
        assertEquals("YYYY-MM-DD", DateFieldFormat.Iso.pattern(PantrixStrings.English))
        assertEquals("Gün, Ay, Yıl", DateFieldFormat.DayMonthYearDots.partsSaid(PantrixStrings.Turkish))
        assertEquals("Month, Day, Year", DateFieldFormat.MonthDayYearSlashes.partsSaid(PantrixStrings.English))
        assertEquals("Year, Month, Day", DateFieldFormat.Iso.partsSaid(PantrixStrings.English))
    }

    /** The marks come after each whole part, and the digits are drawn in the language's own. */
    @Test
    fun the_marks_come_after_each_whole_part() {
        val dots = DateDigitsOutput(DateFieldFormat.DayMonthYearDots, PantrixStrings.Turkish.digits)
        mapOf("" to "", "1" to "1", "18" to "18.", "181" to "18.1", "1810" to "18.10.", "18102026" to "18.10.2026")
            .forEach { (typed, shown) -> assertEquals(shown, dots.shown(typed), typed) }
        val iso = DateDigitsOutput(DateFieldFormat.Iso, PantrixStrings.English.digits)
        mapOf("202" to "202", "2026" to "2026-", "202610" to "2026-10-", "20261018" to "2026-10-18")
            .forEach { (typed, shown) -> assertEquals(shown, iso.shown(typed), typed) }
        val arabic = DateDigitsOutput(DateFieldFormat.DayMonthYearSlashes, PantrixStrings.Arabic.digits)
        assertEquals("١٨/١٠/٢٠٢٦", arabic.shown("18102026"))
    }

    /**
     * A day written out is read in the field's order first, and then with the year first; a day or a month may be one
     * digit, and the parts may be set apart by any marks, in any script's digits. What is no whole day so read, or
     * has words in it, is not read.
     */
    @Test
    fun a_written_day_is_read_in_the_field_s_order_then_with_the_year_first() {
        val day = PantrixDate(2026, 10, 18)
        val dotted = mapOf(
            "18.10.2026" to day,
            "2026-10-18" to day,
            "2026/10/18" to day,
            "18102026" to day,
            "20261018" to day,
            " 18 / 10 / 2026 " to day,
            "١٨/١٠/٢٠٢٦" to day,
            "1.2.2026" to PantrixDate(2026, 2, 1),
            "18.10.26" to day,
            "26-10-18" to PantrixDate(2018, 10, 26),
            "10/18/2026" to null,
            "31.02.2026" to null,
            "18 Ekim 2026" to null,
            "18.10" to null,
            "18.10.2026." to day,
            "(2026-10-18)" to day,
            "18.10.2026, " to day,
            "2026-10-18T10:00" to null,
            "18.10.202" to null,
            "18.10.2026x" to null,
            "26-1-18" to PantrixDate(2018, 1, 26),
            "2026-1-8" to PantrixDate(2026, 1, 8),
            "26-10-8" to null,
            "123.10.2026" to null,
            "18.100.2026" to null
        )
        dotted.forEach { (text, expected) ->
            assertEquals(expected, DateFieldFormat.DayMonthYearDots.readWritten(text, TODAY), text)
        }
        val american = mapOf(
            "10/18/2026" to day,
            "2026-10-18" to day,
            "10182026" to day,
            "18/10/2026" to null,
            "10/18/26" to day
        )
        american.forEach { (text, expected) ->
            assertEquals(expected, DateFieldFormat.MonthDayYearSlashes.readWritten(text, TODAY), text)
        }
        // A year of two digits with the year first is no ISO 8601 day: a field of that order reads it in its own.
        assertEquals(null, DateFieldFormat.DayMonthYearDots.readWritten("261018", TODAY))
        assertEquals(PantrixDate(2026, 10, 18), DateFieldFormat.Iso.readWritten("26-10-18", TODAY))
    }

    /** A year of two digits is the one of the hundred around today that ends in them: 80 years back, 19 ahead. */
    @Test
    fun a_year_of_two_digits_is_near_today() {
        val years = mapOf(26 to 2026, 45 to 2045, 46 to 1946, 99 to 1999, 0 to 2000, 50 to 1950)
        years.forEach { (lastTwo, year) -> assertEquals(year, yearNear(lastTwo, thisYear = 2026), "$lastTwo") }
        assertEquals(2080, yearNear(80, thisYear = 2061))
        assertEquals(1981, yearNear(81, thisYear = 2061))
    }

    /** What the output transformation shows for [typed]. */
    private fun DateDigitsOutput.shown(typed: String): String {
        val state = TextFieldState(typed)
        var shown = ""
        state.edit {
            with(this@shown) { transformOutput() }
            shown = asCharSequence().toString()
        }
        return shown
    }
}

private val TODAY = PantrixDate(2026, 10, 20)
