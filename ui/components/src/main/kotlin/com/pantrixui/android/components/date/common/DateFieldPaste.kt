package com.pantrixui.android.components.date.common

import com.pantrixui.android.foundation.date.PantrixDate

/**
 * The day [text] writes when it is a whole day written out, as one pastes it: its three parts in this format's order,
 * or else the year first, as ISO 8601 writes it (`2026-10-18`, `20261018`); null where it is neither. The parts are
 * set apart, and may be stood around, by any marks but letters (`(2026-10-18)`, `18.10.2026,`), and may be written in
 * any script's digits. A day or a month may be one digit; a year of two digits is the one of the hundred years around
 * [today] that ends in them, from 80 years before it to 19 after, as Unicode's date formats read one.
 */
internal fun DateFieldFormat.readWritten(
    text: CharSequence,
    today: PantrixDate
): PantrixDate? {
    val runs = digitRuns(text).orEmpty()
    return when {
        runs.size == 1 && runs[0].length == DATE_DIGITS -> {
            dayOf(runs[0]) ?: DateFieldFormat.Iso.dayOf(runs[0])
        }

        runs.size == DatePart.entries.size -> {
            dayOf(parts.zip(runs).toMap(), today, twoDigitYear = true)
                ?: dayOf(DateFieldFormat.Iso.parts.zip(runs).toMap(), today, twoDigitYear = false)
        }

        else -> {
            null
        }
    }
}

/** The day eight digits make in this order, or null. */
private fun DateFieldFormat.dayOf(digits: String): PantrixDate? = (read(digits) as? Typed.Whole)?.value

/** The day of written parts, a day and a month of one or two digits and a year of four, or of two where it may be. */
private fun dayOf(
    written: Map<DatePart, String>,
    today: PantrixDate,
    twoDigitYear: Boolean
): PantrixDate? {
    val day = written.getValue(DatePart.Day)
    val month = written.getValue(DatePart.Month)
    val year = written.getValue(DatePart.Year)
    val shortYear = twoDigitYear && year.length == SHORT_YEAR
    val fits = day.length in 1..DatePart.Day.digits && month.length in 1..DatePart.Month.digits &&
        (year.length == DatePart.Year.digits || shortYear)
    if (!fits) return null
    val inYear = if (shortYear) yearNear(year.toInt(), today.year) else year.toInt()
    val inMonth = month.toInt()
    val inDay = day.toInt()
    val real = inMonth in 1..MONTHS && inDay in 1..PantrixDate.daysInMonth(inYear, inMonth)
    return if (real) PantrixDate(inYear, inMonth, inDay) else null
}

/** The year that ends in [lastTwo] digits, of the hundred from 80 years before [thisYear] to 19 after it. */
internal fun yearNear(
    lastTwo: Int,
    thisYear: Int
): Int {
    val first = thisYear - YEARS_BEFORE
    val year = first - first.mod(CENTURY) + lastTwo
    return if (year < first) year + CENTURY else year
}

private const val SHORT_YEAR = 2
private const val YEARS_BEFORE = 80
private const val CENTURY = 100
