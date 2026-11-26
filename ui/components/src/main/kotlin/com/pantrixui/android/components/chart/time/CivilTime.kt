package com.pantrixui.android.components.chart.time

import com.pantrixui.android.foundation.date.PantrixDate

/**
 * A moment as a calendar and a clock show it: its year, its month counted from one, its day of the month, and the
 * hour, the minute and the second of its day.
 */
internal data class CivilTime(
    val year: Int,
    val month: Int,
    val day: Int,
    val hour: Int = 0,
    val minute: Int = 0,
    val second: Int = 0
)

/**
 * The day and the time of day that are [seconds] after the start of 1970, on a clock that is never put forward or
 * back: the device's clock is such a one once what it is ahead of UTC by has been added to the moment.
 */
internal fun civilOf(seconds: Long): CivilTime {
    val (year, month, day) = dateOf(seconds.floorDiv(SECONDS_IN_A_DAY))
    val ofDay = seconds.mod(SECONDS_IN_A_DAY).toInt()
    return CivilTime(
        year = year,
        month = month,
        day = day,
        hour = ofDay / SECONDS_IN_AN_HOUR,
        minute = ofDay % SECONDS_IN_AN_HOUR / SECONDS_IN_A_MINUTE,
        second = ofDay % SECONDS_IN_A_MINUTE
    )
}

/**
 * The seconds from the start of 1970 to this day and time of day, on such a clock. A month past the twelfth runs
 * on into the next year, and one before the first back into the year before: the thirteenth month of a year is
 * the January after it.
 */
internal fun CivilTime.seconds(): Long =
    daysTo(year, month, day) * SECONDS_IN_A_DAY + hour * SECONDS_IN_AN_HOUR + minute * SECONDS_IN_A_MINUTE + second

/**
 * The days from the first of January 1970 to the day [day] of the month [month] of [year], counted in the calendar
 * that is in use now, forwards and backwards alike: [PantrixDate]'s count, for a month past the twelfth or before the
 * first and a day past the month's last too.
 */
internal fun daysTo(
    year: Int,
    month: Int,
    day: Int
): Long {
    val months = year * MONTHS_IN_A_YEAR + (month - 1)
    val first = PantrixDate(months.floorDiv(MONTHS_IN_A_YEAR).toInt(), months.mod(MONTHS_IN_A_YEAR).toInt() + 1, 1)
    return first.epochDays + (day - 1)
}

/** The year, the month and the day of the month that are [days] after the first of January 1970. */
internal fun dateOf(days: Long): Triple<Int, Int, Int> =
    PantrixDate.ofEpochDays(days).let { Triple(it.year, it.month, it.day) }

internal const val SECONDS_IN_A_MINUTE = 60
internal const val SECONDS_IN_AN_HOUR = 3600
internal const val SECONDS_IN_A_DAY = 86_400L
internal const val MONTHS_IN_A_YEAR = 12L
