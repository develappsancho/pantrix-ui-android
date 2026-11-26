package com.pantrixui.android.components.date.timepicker

import com.pantrixui.android.foundation.l10n.PantrixStrings

/** How the value [value] of the column [part] is written in it: `09`, `9` by a clock of twelve hours, `05`, `PM`. */
internal fun PantrixStrings.writtenIn(
    part: TimePart,
    value: Int,
    is24Hour: Boolean
): String = when (part) {
    TimePart.Hour -> if (is24Hour) twoDigits(value) else number(hourOfHalf(value))
    TimePart.Minute -> twoDigits(value)
    TimePart.Period -> if (value == BEFORE_NOON) am else pm
}

/** How a screen reader is told the value [value] of the column [part]: the number as it is said, or the half. */
internal fun PantrixStrings.saidIn(
    part: TimePart,
    value: Int,
    is24Hour: Boolean
): String = when (part) {
    TimePart.Hour -> number(if (is24Hour) value else hourOfHalf(value))
    TimePart.Minute -> number(value)
    TimePart.Period -> if (value == BEFORE_NOON) am else pm
}

/** What the column [part] is called, over it and to a screen reader. */
internal fun PantrixStrings.nameOf(part: TimePart): String = when (part) {
    TimePart.Hour -> hour
    TimePart.Minute -> minute
    TimePart.Period -> period
}

/** The key a value of the column [part] is tagged by: `14`, `5`, `am` and `pm`. */
internal fun keyOf(
    part: TimePart,
    value: Int
): String = if (part == TimePart.Period) (if (value == BEFORE_NOON) "am" else "pm") else "$value"

private fun PantrixStrings.twoDigits(value: Int): String = number(value).padStart(2, digits.first())

/** The hour [value] of a half of the day as a clock of twelve hours writes it: 12 for nought. */
private fun hourOfHalf(value: Int): Int = if (value == 0) HOURS_IN_A_HALF_DAY else value

private const val HOURS_IN_A_HALF_DAY = 12
