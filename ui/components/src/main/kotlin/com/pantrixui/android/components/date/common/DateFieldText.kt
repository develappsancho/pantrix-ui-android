package com.pantrixui.android.components.date.common

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.l10n.PantrixStrings

/** How many digits a whole day is in a date field: two for the day, two for the month and four for the year. */
internal const val DATE_DIGITS = 8

/** A part of a typed day, and how many digits it is. */
internal enum class DatePart(val digits: Int) {
    Day(digits = 2),
    Month(digits = 2),
    Year(digits = 4)
}

/** The parts in the order this format types them. */
internal val DateFieldFormat.parts: List<DatePart>
    get() = when (order) {
        DateFieldOrder.DayMonthYear -> listOf(DatePart.Day, DatePart.Month, DatePart.Year)
        DateFieldOrder.MonthDayYear -> listOf(DatePart.Month, DatePart.Day, DatePart.Year)
        DateFieldOrder.YearMonthDay -> listOf(DatePart.Year, DatePart.Month, DatePart.Day)
    }

/**
 * Where the first two parts end among a whole day's digits: after the day and the month, or after the year and the
 * month. The third part runs to the eighth digit.
 */
internal fun DateFieldFormat.partEnds(): Pair<Int, Int> {
    val (first, second) = parts
    return first.digits to first.digits + second.digits
}

/** The eight digits [day] is typed as, in this order; null for a year a field of four digits cannot hold. */
internal fun DateFieldFormat.digitsOf(day: PantrixDate): String? = if (day.year in 0..LAST_YEAR) {
    parts.joinToString("") { part ->
        val value = when (part) {
            DatePart.Day -> day.day
            DatePart.Month -> day.month
            DatePart.Year -> day.year
        }
        value.toString().padStart(part.digits, '0')
    }
} else {
    null
}

/** What [digits], written as `0` to `9` in this order, make. */
internal fun DateFieldFormat.read(digits: CharSequence): Typed<PantrixDate> = when {
    digits.isEmpty() -> {
        Typed.Empty
    }

    digits.length < DATE_DIGITS -> {
        Typed.Part
    }

    else -> {
        var at = 0
        val values = parts.associateWith { part ->
            digits.substring(at, at + part.digits).toInt().also { at += part.digits }
        }
        val year = values.getValue(DatePart.Year)
        val month = values.getValue(DatePart.Month)
        val day = values.getValue(DatePart.Day)
        val fits = month in 1..MONTHS && day in 1..PantrixDate.daysInMonth(year, month)
        if (fits) Typed.Whole(PantrixDate(year, month, day)) else Typed.NoSuch
    }
}

/** The pattern a field of this format shows while it is empty, in the letters of [strings]: `DD/MM/YYYY`. */
internal fun DateFieldFormat.pattern(strings: PantrixStrings): String =
    parts(strings.dayLetters, strings.monthLetters, strings.yearLetters).joinToString(separator.toString())

/** The order of the parts in words, as a screen reader is told it: "Day, Month, Year". */
internal fun DateFieldFormat.partsSaid(strings: PantrixStrings): String =
    parts(strings.day, strings.month, strings.year).joinToString(", ")

private fun <T> DateFieldFormat.parts(
    day: T,
    month: T,
    year: T
): List<T> = when (order) {
    DateFieldOrder.DayMonthYear -> listOf(day, month, year)
    DateFieldOrder.MonthDayYear -> listOf(month, day, year)
    DateFieldOrder.YearMonthDay -> listOf(year, month, day)
}

/**
 * What a date field lets in of what is typed or pasted. A whole day written out, as one pastes it, is read by
 * [readWritten] and takes the field's place: `2026-10-18` pasted in a field of `DD.MM.YYYY` is `18.10.2026`. Anything
 * else gets in by its digits, in any script's digits and written as `0` to `9`, and nothing else; an edit that would
 * make more than a whole day's digits is turned down whole, and the caret stays after the digit it was after.
 *
 * What an edit put in comes from Foundation's list of changes, which is experimental in Compose: it is the only way to
 * tell a paste from what was there.
 */
internal data class DateDigitsInput(
    private val format: DateFieldFormat,
    private val today: PantrixDate
) : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        val written = inserted()?.let { format.readWritten(it, today) }?.let(format::digitsOf)
        // The whole text goes, the caret with it: Foundation puts the caret after what takes its place.
        if (written != null) {
            replace(0, length, written)
        } else {
            keepTheDigits(DATE_DIGITS)
        }
    }
}

/**
 * How a date field shows its digits: in the language's own [digits], with the format's mark after each part as soon
 * as the part is whole, so that `18` shows as `18.` and the next digit is the month's. The marks are not in the text,
 * so a press on Backspace after one takes away the digit before it.
 */
internal data class DateDigitsOutput(
    private val format: DateFieldFormat,
    private val digits: String
) : OutputTransformation {
    override fun TextFieldBuffer.transformOutput() {
        val (first, second) = format.partEnds()
        showTheDigits(digits, format.separator.toString(), listOf(first, second))
    }
}

private const val LAST_YEAR = 9999
internal const val MONTHS = 12
