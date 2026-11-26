package com.pantrixui.android.components.date.common

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import com.pantrixui.android.foundation.date.PantrixTime

/** How many digits a whole time is in a time field: two for the hour and two for the minute. */
internal const val TIME_DIGITS = 4

/**
 * What a time field's [digits], written as `0` to `9`, make: by a clock of 24 hours an hour of 00 to 23, by one of
 * twelve an hour of 01 to 12 of the half of the day [afterNoon] says, and a minute of 00 to 59. The time takes
 * [second] as its own.
 */
internal fun readTime(
    digits: CharSequence,
    is24Hour: Boolean,
    afterNoon: Boolean,
    second: Int
): Typed<PantrixTime> = when {
    digits.isEmpty() -> {
        Typed.Empty
    }

    digits.length < TIME_DIGITS -> {
        Typed.Part
    }

    else -> {
        val hour = digits.substring(0, PART_DIGITS).toInt()
        val minute = digits.substring(PART_DIGITS, TIME_DIGITS).toInt()
        val hours = if (is24Hour) 0 until HOURS_IN_A_DAY else 1..HOURS_IN_A_HALF_DAY
        if (hour in hours && minute in 0 until MINUTES_IN_AN_HOUR) {
            Typed.Whole(PantrixTime(hourOfDay(hour, is24Hour, afterNoon), minute, second))
        } else {
            Typed.NoSuch
        }
    }
}

/** The hour of the day [hour] of a field's clock is: itself by 24 hours, by twelve of the half [afterNoon] says. */
internal fun hourOfDay(
    hour: Int,
    is24Hour: Boolean,
    afterNoon: Boolean
): Int = if (is24Hour) hour else hour % HOURS_IN_A_HALF_DAY + if (afterNoon) HOURS_IN_A_HALF_DAY else 0

/** The four digits [time] is typed as: its hour by a clock of 24 hours, or by one of twelve, 12 for the first. */
internal fun digitsOfTime(
    time: PantrixTime,
    is24Hour: Boolean
): String {
    val ofHalf = (time.hour % HOURS_IN_A_HALF_DAY).let { if (it == 0) HOURS_IN_A_HALF_DAY else it }
    return twoDigits(if (is24Hour) time.hour else ofHalf) + twoDigits(time.minute)
}

/**
 * What a time field lets in of what is typed or pasted. A whole time written out, as one pastes it, is read by
 * [readWrittenTime] and takes the field's place, its half of the day [state]'s: `2:30 PM` pasted in a field of 24
 * hours is `14:30`. Anything else gets in by its digits, four at most, the caret staying after the digit it was after;
 * a first digit that cannot start an hour is an hour of one digit, so `9` is `09`.
 *
 * @param halves the words of the two halves of the day a pasted time may carry, before noon first.
 */
internal data class TimeDigitsInput(
    private val is24Hour: Boolean,
    private val state: TimeTextFieldState,
    private val halves: List<List<String>>
) : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        val written = inserted()?.let { readWrittenTime(it, halves) }
        if (written != null) {
            // The whole text goes, the caret with it: Foundation puts the caret after what takes its place.
            replace(0, length, digitsOfTime(written.time, is24Hour))
            // An hour of twelve written with no half of the day is of the half the box shows.
            if (written.saysItsHalf || written.time.hour !in 1..HOURS_IN_A_HALF_DAY) {
                state.afterNoon = written.time.hour >= HOURS_IN_A_HALF_DAY
            }
        } else {
            keepTheDigits(TIME_DIGITS)
            val first = asCharSequence().singleOrNull()?.digitToInt()
            // The caret goes after the two digits: Foundation puts it after what takes the text's place.
            if (first != null && first > if (is24Hour) LAST_FIRST_OF_A_DAY else LAST_FIRST_OF_A_HALF) {
                replace(0, length, "0$first")
            }
        }
    }
}

/**
 * How a time field shows its digits: in the language's own [digits], with a colon after the hour as soon as it is
 * whole, so that `14` shows as `14:` and the next digit is the minute's.
 */
internal data class TimeDigitsOutput(
    private val digits: String
) : OutputTransformation {
    override fun TextFieldBuffer.transformOutput() {
        showTheDigits(digits, ":", listOf(PART_DIGITS))
    }
}

/**
 * A time written out: its [time], and whether it said its half of the day, as `2:30 PM` does and `14:30` does not.
 */
internal class WrittenTime(
    val time: PantrixTime,
    val saysItsHalf: Boolean
)

/**
 * The time [text] writes when it is a whole time written out, as one pastes it, or null: an hour and its minute set
 * apart by any mark (`14:30`, `14.30`), or written together (`1430`, `930`), with a second after them that is let
 * go (`14:30:15`), and a half of the day after or before them in one of [halves]' words or in English's (`2:30 PM`,
 * `ÖS 2:30`). With a half of the day the hour is one of twelve, else one of 24. Words of nothing else are not read.
 *
 * @param halves the words of the two halves of the day, before noon first: each a list of the ways it is written.
 */
internal fun readWrittenTime(
    text: CharSequence,
    halves: List<List<String>>
): WrittenTime? {
    var rest = text.toString()
    var afterNoon: Boolean? = null
    halves.forEachIndexed { half, words ->
        words.firstOrNull { word -> rest.contains(word, ignoreCase = true) }?.let { word ->
            afterNoon = half == 1
            rest = rest.replace(word, " ", ignoreCase = true)
        }
    }
    val runs = digitRuns(rest).orEmpty()
    val apart = runs.size in 2..WITH_SECONDS && runs[0].length <= PART_DIGITS &&
        runs.drop(1).all { it.length == PART_DIGITS }
    val (hour, minute) = when {
        runs.size == 1 && runs[0].length in PART_DIGITS + 1..TIME_DIGITS -> {
            runs[0].dropLast(PART_DIGITS) to runs[0].takeLast(PART_DIGITS)
        }

        apart -> {
            runs[0] to runs[1]
        }

        else -> {
            return null
        }
    }
    val half = afterNoon
    return timeOf(hour.toInt(), minute.toInt(), half)?.let { time -> WrittenTime(time, saysItsHalf = half != null) }
}

/** The time of [hour] and [minute], the hour one of twelve of the half [afterNoon] says where it says one. */
private fun timeOf(
    hour: Int,
    minute: Int,
    afterNoon: Boolean?
): PantrixTime? {
    val hours = if (afterNoon == null) 0 until HOURS_IN_A_DAY else 1..HOURS_IN_A_HALF_DAY
    if (hour !in hours || minute !in 0 until MINUTES_IN_AN_HOUR) return null
    return PantrixTime(if (afterNoon == null) hour else hourOfDay(hour, is24Hour = false, afterNoon), minute)
}

private fun twoDigits(number: Int): String = number.toString().padStart(PART_DIGITS, '0')

/** How many digits an hour, a minute and a second are written in. */
private const val PART_DIGITS = 2
private const val WITH_SECONDS = 3
private const val HOURS_IN_A_DAY = 24
private const val MINUTES_IN_AN_HOUR = 60

/** The last digit an hour of a day starts with: 2, for 20 to 23. */
private const val LAST_FIRST_OF_A_DAY = 2

/** The last digit an hour of a half of the day starts with: 1, for 10 to 12. */
private const val LAST_FIRST_OF_A_HALF = 1
