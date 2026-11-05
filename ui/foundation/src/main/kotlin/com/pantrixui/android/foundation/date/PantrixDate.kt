package com.pantrixui.android.foundation.date

import androidx.compose.runtime.Immutable
import com.pantrixui.android.foundation.platform.systemUtcOffset
import kotlin.math.abs
import kotlin.math.min
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/**
 * A day on the calendar: a year, a month and a day of the month, with no time of day and no time zone.
 *
 * Pantrix takes no library of dates. A component that spoke one would put it into the API of every app that shows a
 * date, and which one an app uses is not a design system's to choose: this is three numbers, which an app turns into
 * its own type and back in a line, `PantrixDate(date.year, date.monthValue, date.dayOfMonth)` from `java.time`'s
 * `LocalDate` and the same from `kotlinx-datetime`'s. docs/guide/date-time/DATE_TIME_GUIDE.md has the lines for each.
 * It asks for no desugaring of `java.time`, which Android has only from API 26.
 *
 * The calendar is the one in use now, the Gregorian, and is taken back before its start as it is forwards: a year
 * before the first is written as nought, then as less than nought.
 *
 * @property year The year, as it is written.
 * @property month The month, 1 for January to 12 for December.
 * @property day The day of the month, from 1 to the month's last.
 * @throws IllegalArgumentException where the month or the day is not one of the calendar's.
 */
@Immutable
public class PantrixDate(
    public val year: Int,
    public val month: Int,
    public val day: Int
) : Comparable<PantrixDate> {
    init {
        require(month in 1..MONTHS_IN_A_YEAR) { "A month is one of 1 to 12, January first: $month" }
        val last = daysInMonth(year, month)
        require(day in 1..last) { "A day of $year-${twoDigits(month)} is one of 1 to $last: $day" }
    }

    /** The day of the week this day falls on, as ISO 8601 numbers it: 1 is Monday and 7 is Sunday. */
    public val dayOfWeek: Int
        // The first of January 1970 was a Thursday, the fourth day.
        get() = (epochDays + THURSDAY - 1).mod(DAYS_IN_A_WEEK) + 1

    /** The days from the first of January 1970 to this one: nought on that day, and less than nought before it. */
    public val epochDays: Long
        get() = daysFromCivil(year, month, day)

    /** The day [days] after this one, or before it where [days] is less than nought. */
    public fun plusDays(days: Int): PantrixDate = ofEpochDays(epochDays + days)

    /**
     * The same day [months] months after this one, or before it where [months] is less than nought. Where that month
     * is shorter, its last day: a month after the 31st of January is the last day of February.
     */
    public fun plusMonths(months: Int): PantrixDate {
        val counted = year.toLong() * MONTHS_IN_A_YEAR + (month - 1) + months
        val toYear = yearOf(counted.floorDiv(MONTHS_IN_A_YEAR.toLong()))
        val toMonth = counted.mod(MONTHS_IN_A_YEAR) + 1
        return PantrixDate(toYear, toMonth, min(day, daysInMonth(toYear, toMonth)))
    }

    /** The same day [years] years after this one, or before it: the 29th of February is the 28th in a common year. */
    public fun plusYears(years: Int): PantrixDate {
        val toYear = yearOf(year.toLong() + years)
        return PantrixDate(toYear, month, min(day, daysInMonth(toYear, month)))
    }

    /**
     * The moment a clock shows [time] on this day: by default the device's own clock, whose offset from UTC
     * [offsetAt] tells for each moment, as [systemUtcOffset] does, summer time and all.
     *
     * Where the clock is put back and shows the time twice, it is the first of the two, as `java.time` takes it. Where
     * it is put forward and never shows the time, it is as far past the hour it skips as the time is into it: half
     * past two on a night that goes from two to three is half past three.
     */
    public fun at(
        time: PantrixTime,
        offsetAt: (Instant) -> Duration = ::systemUtcOffset
    ): Instant {
        val wall = Instant.fromEpochSeconds(epochDays * SECONDS_IN_A_DAY + time.secondOfDay)
        // The clock's offsets either side of the time: the same, but on the day it is put back or forward.
        val before = offsetAt(wall - HALF_A_DAY)
        val after = offsetAt(wall + HALF_A_DAY)
        val early = wall - before
        val late = wall - after
        val earlyShown = offsetAt(early) == before
        val lateShown = offsetAt(late) == after
        return when {
            earlyShown && lateShown -> minOf(early, late)
            lateShown -> late
            else -> early
        }
    }

    override fun compareTo(other: PantrixDate): Int = when {
        year != other.year -> year.compareTo(other.year)
        month != other.month -> month.compareTo(other.month)
        else -> day.compareTo(other.day)
    }

    override fun equals(other: Any?): Boolean =
        other is PantrixDate && year == other.year && month == other.month && day == other.day

    override fun hashCode(): Int = (year * HASH_STEP + month) * HASH_STEP + day

    /**
     * The day as ISO 8601 writes it, the way that reads the same in every language: `2026-10-17`. A year has four
     * digits at the least, and its sign before it where it is less than nought.
     */
    override fun toString(): String {
        val digits = abs(year.toLong()).toString().padStart(YEAR_DIGITS, '0')
        return "${if (year < 0) "-" else ""}$digits-${twoDigits(month)}-${twoDigits(day)}"
    }

    /** What days are made from: a count of them, a moment, a written day, and the calendar's rules. */
    public companion object {
        /** The day [days] days after the first of January 1970, or before it where [days] is less than nought. */
        public fun ofEpochDays(days: Long): PantrixDate {
            require(days in FIRST_DAY..LAST_DAY) { "A day too far off to be counted: $days" }
            val (year, month, day) = civilFromDays(days)
            return PantrixDate(yearOf(year), month, day)
        }

        /**
         * The day a clock [offset] ahead of UTC shows at [moment]: by default the device's own clock, as
         * [systemUtcOffset] tells it.
         */
        public fun of(
            moment: Instant,
            offset: Duration = systemUtcOffset(moment)
        ): PantrixDate = ofEpochDays((moment + offset).epochSeconds.floorDiv(SECONDS_IN_A_DAY))

        /**
         * The day the device's clock shows now. A screen reads [rememberToday] instead: the day the screen's clock
         * shows, asked again at each midnight.
         */
        public fun today(): PantrixDate = of(Clock.System.now())

        /**
         * The day ISO 8601 writes as [text]: `2026-10-17`, with four digits of year or more and a sign before a year
         * less than nought, as [toString] writes it.
         *
         * @throws IllegalArgumentException where [text] is not written so, or is not a day of the calendar.
         */
        public fun parse(text: String): PantrixDate {
            val parts = ISO_DATE.matchEntire(text)?.groupValues
            requireNotNull(parts) { "A day is written as ISO 8601 writes it, 2026-10-17: \"$text\"" }
            val year = parts[1].toIntOrNull()
            requireNotNull(year) { "A year too far off to be counted: \"$text\"" }
            return PantrixDate(year, parts[2].toInt(), parts[3].toInt())
        }

        /** How many days the month [month] of [year] has: 28 to 31, the 29th of February in a leap year. */
        public fun daysInMonth(
            year: Int,
            month: Int
        ): Int = when (month) {
            FEBRUARY -> if (isLeapYear(year)) LEAP_FEBRUARY else COMMON_FEBRUARY
            APRIL, JUNE, SEPTEMBER, NOVEMBER -> SHORT_MONTH
            else -> LONG_MONTH
        }

        /**
         * Whether [year] has a 29th of February: every fourth year, but not every hundredth, but every four
         * hundredth.
         */
        @Suppress("MagicNumber") // The calendar's own rule.
        public fun isLeapYear(year: Int): Boolean = year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)
    }
}

/**
 * A stretch of days from [start] to [end], both of them in it: a stay, a leave, the days a report is of. A stretch of
 * one day starts and ends on it.
 *
 * @throws IllegalArgumentException where [end] comes before [start].
 */
@Immutable
public class PantrixDateRange(
    public val start: PantrixDate,
    public val end: PantrixDate
) {
    init {
        require(end >= start) { "A stretch of days ends on its first day or after it: $start to $end" }
    }

    /** Whether [date] is one of the stretch's days, its first and its last among them. */
    public operator fun contains(date: PantrixDate): Boolean = date >= start && date <= end

    override fun equals(other: Any?): Boolean = other is PantrixDateRange && start == other.start && end == other.end

    override fun hashCode(): Int = start.hashCode() * HASH_STEP + end.hashCode()

    /** The stretch as ISO 8601 writes one: `2026-10-17/2026-10-21`. */
    override fun toString(): String = "$start/$end"
}

/** The year [counted] is, where the calendar's years can be told by a whole number. */
private fun yearOf(counted: Long): Int {
    require(counted in Int.MIN_VALUE..Int.MAX_VALUE) { "A year too far off to be counted: $counted" }
    return counted.toInt()
}

/**
 * The days from the first of January 1970 to the day [day] of the month [month] of [year], in the calendar in use now,
 * forwards and backwards alike: Howard Hinnant's count, which takes a year from March, so that February's odd day is
 * its last.
 */
@Suppress("MagicNumber") // The calendar's own numbers: the days of four hundred years, of a century, of five months.
internal fun daysFromCivil(
    year: Int,
    month: Int,
    day: Int
): Long {
    val counted = if (month <= 2) year.toLong() - 1 else year.toLong()
    val era = counted.floorDiv(400)
    val yearOfEra = counted - era * 400
    val dayOfYear = (153 * (month + (if (month > 2) -3 else 9)) + 2) / 5 + day - 1
    val dayOfEra = yearOfEra * 365 + yearOfEra / 4 - yearOfEra / 100 + dayOfYear
    return era * 146_097 + dayOfEra - 719_468
}

/**
 * The year, the month and the day of the month that are [days] after the first of January 1970: [daysFromCivil] the
 * other way.
 */
@Suppress("MagicNumber") // The calendar's own numbers, as in daysFromCivil.
internal fun civilFromDays(days: Long): Triple<Long, Int, Int> {
    val shifted = days + 719_468
    val era = shifted.floorDiv(146_097)
    val dayOfEra = shifted - era * 146_097
    val yearOfEra = (dayOfEra - dayOfEra / 1460 + dayOfEra / 36_524 - dayOfEra / 146_096) / 365
    val dayOfYear = dayOfEra - (365 * yearOfEra + yearOfEra / 4 - yearOfEra / 100)
    val fromMarch = (5 * dayOfYear + 2) / 153
    val day = dayOfYear - (153 * fromMarch + 2) / 5 + 1
    val month = if (fromMarch < 10) fromMarch + 3 else fromMarch - 9
    val year = yearOfEra + era * 400 + if (month <= 2) 1 else 0
    return Triple(year, month.toInt(), day.toInt())
}

/** The first and the last day a year of a whole number has: the days a [PantrixDate] can be. */
private val FIRST_DAY = daysFromCivil(Int.MIN_VALUE, 1, 1)
private val LAST_DAY = daysFromCivil(Int.MAX_VALUE, 12, 31)

private fun twoDigits(number: Int): String = number.toString().padStart(2, '0')

/** A day written as ISO 8601 writes it: a year of four digits or more and its sign, a month and a day of two. */
private val ISO_DATE = Regex("(-?\\d{4,})-(\\d{2})-(\\d{2})")

internal const val DAYS_IN_A_WEEK = 7
internal const val SECONDS_IN_A_DAY = 86_400L
private const val MONTHS_IN_A_YEAR = 12
private const val THURSDAY = 4
private const val YEAR_DIGITS = 4
private const val HASH_STEP = 31
private const val FEBRUARY = 2
private const val APRIL = 4
private const val JUNE = 6
private const val SEPTEMBER = 9
private const val NOVEMBER = 11
private const val COMMON_FEBRUARY = 28
private const val LEAP_FEBRUARY = 29
private const val SHORT_MONTH = 30
private const val LONG_MONTH = 31

/** Far enough from a time to read the clock's offset on either side of a change of it that day. */
private val HALF_A_DAY = 12.hours
