package com.pantrixui.android.components.date.timepicker

import androidx.compose.runtime.Immutable
import androidx.compose.ui.input.key.Key
import com.pantrixui.android.foundation.date.PantrixTime

/** A column of a time picker: its hours, its minutes, or the two halves of the day of a clock of twelve hours. */
internal enum class TimePart(
    val key: String
) {
    Hour("hour"),
    Minute("minute"),
    Period("period")
}

/**
 * The minutes of the day a picker takes, from [min]'s to [max]'s, both of them taken; where [max] comes before [min],
 * the minutes run past midnight, as a night's do. A picker offers hours and minutes, and its ends are read by theirs:
 * their seconds and those of the chosen time are not looked at.
 */
@Immutable
internal class TimeBounds(
    min: PantrixTime?,
    max: PantrixTime?
) {
    private val first: Int? = min?.let { minuteOf(it.hour, it.minute) }
    private val last: Int? = max?.let { minuteOf(it.hour, it.minute) }

    /** The hour the picker's day starts at: [min]'s where the minutes run past midnight, so a night's are together. */
    val firstHour: Int = if (first != null && last != null && last < first) first / MINUTES_IN_AN_HOUR else 0

    /** Whether the picker takes the minute [minute] of the hour [hour] of the day. */
    fun takes(
        hour: Int,
        minute: Int
    ): Boolean {
        val at = minuteOf(hour, minute)
        val from = first
        val to = last
        return when {
            from == null -> to == null || at <= to
            to == null -> at >= from
            from <= to -> at in from..to
            else -> at >= from || at <= to
        }
    }
}

/**
 * The value of the column [part] the column stands at while nothing is chosen: the one of the time it was given to
 * stand around, its minute the one of the column at or before that time's, which the hour's first always is; null
 * where it was given none, or one in an hour the picker takes no minute of.
 */
internal fun TimeColumns.aroundIn(part: TimePart): Int? = around
    ?.takeIf { time -> minutes.any { bounds.takes(time.hour, it) } }
    ?.let { time -> part.valueOf(time, minutes.last { it <= time.minute }, is24Hour) }

/** The value of this column [time] is, its minute [minute], by a clock of 24 hours or of twelve. */
private fun TimePart.valueOf(
    time: PantrixTime,
    minute: Int,
    is24Hour: Boolean
): Int = when (this) {
    TimePart.Hour -> if (is24Hour) time.hour else time.hour % HOURS_IN_A_HALF
    TimePart.Minute -> minute
    TimePart.Period -> time.hour / HOURS_IN_A_HALF
}

/**
 * What a picker's columns offer for the chosen time [selected], and what a press on each of their values makes of it.
 *
 * The hours are the day's twenty-four, from the first hour of a night where the times run past midnight, or by a clock
 * of twelve hours the twelve of a half of the day, counted from nought, the one written 12; the minutes are those
 * [minuteStep] apart from the hour's first, and the chosen one wherever it falls; the halves are nought for the one
 * before noon and one for the one after it. A value the picker takes no time for cannot be pressed.
 */
@Immutable
internal class TimeColumns(
    val selected: PantrixTime?,
    val is24Hour: Boolean,
    minuteStep: Int,
    val bounds: TimeBounds,
    val around: PantrixTime? = null
) {
    val hours: List<Int> = if (is24Hour) dayFrom(bounds.firstHour) else List(HOURS_IN_A_HALF) { it }
    val minutes: List<Int> = minutesOf(minuteStep, selected?.minute)
    val periods: List<Int> = if (is24Hour) emptyList() else listOf(BEFORE_NOON, AFTER_NOON)

    /** The columns the picker shows, in their order. */
    val parts: List<TimePart> = if (is24Hour) listOf(TimePart.Hour, TimePart.Minute) else TimePart.entries

    /** The values of the column [part], from its first row. */
    fun valuesOf(part: TimePart): List<Int> = when (part) {
        TimePart.Hour -> hours
        TimePart.Minute -> minutes
        TimePart.Period -> periods
    }

    /** The value of the column [part] the chosen time is, or null while none is chosen. */
    fun chosenIn(part: TimePart): Int? = selected?.let { part.valueOf(it, it.minute, is24Hour) }

    /**
     * The time a press on [value] of the column [part] chooses, or null where the picker takes none for it.
     *
     * The other columns keep what they show where the picker takes it. An hour with a minute it does not take is at its
     * first minute it takes; a half of the day with an hour it does not take is at its first hour it takes. With
     * nothing chosen, an hour is at its first minute, a minute at the first hour it takes, and by a clock of twelve
     * hours an hour is before noon where the picker takes it so, and after it where not.
     */
    fun pressed(
        part: TimePart,
        value: Int
    ): PantrixTime? = when (part) {
        TimePart.Hour -> hoursOfDay(value).firstNotNullOfOrNull { at(it, selected?.minute) }
        TimePart.Minute -> minuteChosen(value)
        TimePart.Period -> halfChosen(value)
    }

    /** Whether a press on [value] of the column [part] chooses a time. */
    fun takes(
        part: TimePart,
        value: Int
    ): Boolean = pressed(part, value) != null

    /**
     * The value of the column [part] a key walks to from [from], or null where the key is not one that walks a column:
     * the arrows to the value below and above, Home and End to the first and the last, Page Down and Page Up six hours,
     * fifteen minutes or a half of the day on, in the column's order. A walk passes over the values the picker takes
     * no time for; at the last one it stays where it is. With no value to walk from, it starts at the column's first.
     */
    fun walked(
        part: TimePart,
        from: Int?,
        key: Key
    ): Int? {
        val column = valuesOf(part)
        // An hour is walked by its row, an hour from the next: a night's hours are not in the order of their numbers.
        val placeOf: (Int) -> Int = if (part == TimePart.Hour) column::indexOf else { value -> value }
        val open = column.filter { takes(part, it) }
        val places = open.map(placeOf)
        val start = from ?: chosenIn(part)
        return when {
            open.isEmpty() || key !in WALKING_KEYS -> null
            start == null -> open.first()
            else -> open[places.indexOf(places.walkedFrom(placeOf(start), key, pageOf(part)))]
        }
    }

    /**
     * The value of the column [part] the digits [typed] name, as the column writes its values, where the picker takes
     * a time for it: `14` for the fourteenth hour, `12` for the first hour of a half of a clock of twelve hours. The
     * halves of the day are not typed.
     */
    fun typed(
        part: TimePart,
        typed: String
    ): Int? {
        val number = typed.toIntOrNull() ?: return null
        val value = when (part) {
            TimePart.Hour -> if (is24Hour) number.takeIf { it in hours } else number.takeIf { it in 1..HOURS_IN_A_HALF }
            TimePart.Minute -> number.takeIf { it in minutes }
            TimePart.Period -> null
        }
        return value?.let { if (part == TimePart.Hour && !is24Hour) it % HOURS_IN_A_HALF else it }
            ?.takeIf { takes(part, it) }
    }

    /** The hours of the day a press on the hour [value] can be: by a clock of twelve hours, in the half on show. */
    private fun hoursOfDay(value: Int): List<Int> = when {
        is24Hour -> listOf(value)
        selected != null -> listOf(value + selected.hour / HOURS_IN_A_HALF * HOURS_IN_A_HALF)
        else -> listOf(value, value + HOURS_IN_A_HALF)
    }

    private fun halfChosen(value: Int): PantrixTime? {
        val ofHalf = (selected?.hour ?: 0) % HOURS_IN_A_HALF
        return at(ofHalf + value * HOURS_IN_A_HALF, selected?.minute)
            ?: hours.firstNotNullOfOrNull { at(it % HOURS_IN_A_HALF + value * HOURS_IN_A_HALF, null) }
    }

    private fun minuteChosen(value: Int): PantrixTime? = if (selected != null) {
        PantrixTime(selected.hour, value, selected.second).takeIf { bounds.takes(selected.hour, value) }
    } else {
        dayFrom(bounds.firstHour).firstOrNull { bounds.takes(it, value) }?.let { PantrixTime(it, value) }
    }

    /** The time at [hour] and [minute] where the picker takes it, or at the hour's first minute it takes. */
    private fun at(
        hour: Int,
        minute: Int?
    ): PantrixTime? {
        val kept = minute?.takeIf { bounds.takes(hour, it) }
        val chosen = kept ?: minutes.firstOrNull { bounds.takes(hour, it) } ?: return null
        return PantrixTime(hour, chosen, selected?.second ?: 0)
    }
}

/** The day's hours from [first] on, past midnight to the one before it. */
private fun dayFrom(first: Int): List<Int> = List(HOURS_IN_A_DAY) { (first + it) % HOURS_IN_A_DAY }

/**
 * The place of these, the places of the values the picker takes in a column from its first, a key walks to from the
 * place [start]: past [page] for Page Down and Page Up.
 */
private fun List<Int>.walkedFrom(
    start: Int,
    key: Key,
    page: Int
): Int = when (key) {
    Key.DirectionDown -> firstOrNull { it > start } ?: last()
    Key.DirectionUp -> lastOrNull { it < start } ?: first()
    Key.MoveHome -> first()
    Key.MoveEnd -> last()
    Key.PageDown -> firstOrNull { it >= start + page } ?: last()
    else -> lastOrNull { it <= start - page } ?: first()
}

/** How far Page Down and Page Up walk the column [part]: six hours, fifteen minutes, or a half of the day. */
private fun pageOf(part: TimePart): Int = when (part) {
    TimePart.Hour -> HOURS_A_PAGE
    TimePart.Minute -> MINUTES_A_PAGE
    TimePart.Period -> 1
}

/** The minutes [step] apart from the hour's first, and [chosen] among them wherever it falls. */
private fun minutesOf(
    step: Int,
    chosen: Int?
): List<Int> = (List(MINUTES_IN_AN_HOUR.ceilDiv(step)) { it * step } + listOfNotNull(chosen)).distinct().sorted()

/** The digit a key types, or null for one that types none. */
internal fun digitOf(key: Key): Char? = DIGIT_KEYS.indexOfFirst { key in it }.takeIf { it >= 0 }?.digitToChar()

private fun minuteOf(
    hour: Int,
    minute: Int
): Int = hour * MINUTES_IN_AN_HOUR + minute

private fun Int.ceilDiv(other: Int): Int = (this + other - 1) / other

private val WALKING_KEYS = setOf(
    Key.DirectionDown,
    Key.DirectionUp,
    Key.MoveHome,
    Key.MoveEnd,
    Key.PageDown,
    Key.PageUp
)

/** The keys of each digit, nought first: the row over the letters and the number pad. */
private val DIGIT_KEYS = listOf(
    setOf(Key.Zero, Key.NumPad0),
    setOf(Key.One, Key.NumPad1),
    setOf(Key.Two, Key.NumPad2),
    setOf(Key.Three, Key.NumPad3),
    setOf(Key.Four, Key.NumPad4),
    setOf(Key.Five, Key.NumPad5),
    setOf(Key.Six, Key.NumPad6),
    setOf(Key.Seven, Key.NumPad7),
    setOf(Key.Eight, Key.NumPad8),
    setOf(Key.Nine, Key.NumPad9)
)

internal const val BEFORE_NOON = 0
internal const val AFTER_NOON = 1
private const val HOURS_IN_A_DAY = 24
private const val HOURS_IN_A_HALF = 12
private const val MINUTES_IN_AN_HOUR = 60
private const val HOURS_A_PAGE = 6
private const val MINUTES_A_PAGE = 15
