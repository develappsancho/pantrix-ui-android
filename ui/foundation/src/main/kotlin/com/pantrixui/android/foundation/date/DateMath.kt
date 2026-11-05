package com.pantrixui.android.foundation.date

import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.nanoseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/** The moment [point] falls on: [PantrixTimePoint.resolve]. */
internal fun resolved(
    point: PantrixTimePoint,
    now: Instant,
    asEnd: Boolean,
    firstDayOfWeek: Int,
    offsetAt: (Instant) -> Duration
): Instant {
    require(firstDayOfWeek in 1..DAYS_IN_A_WEEK) {
        "A week starts on one of its days, 1 for Monday to 7 for Sunday: $firstDayOfWeek"
    }
    return when (point) {
        PantrixTimePoint.Now -> {
            now
        }

        is PantrixTimePoint.Absolute -> {
            point.moment
        }

        is PantrixTimePoint.Relative -> {
            val moved = now.moved(point.amount, point.unit, offsetAt)
            point.roundTo?.let { moved.rounded(it, asEnd, firstDayOfWeek, offsetAt) } ?: moved
        }
    }
}

/** [amount] [unit]s on from this moment: time that passes up to hours, the calendar's on the clock from days. */
internal fun Instant.moved(
    amount: Int,
    unit: PantrixTimeUnit,
    offsetAt: (Instant) -> Duration
): Instant = when (unit) {
    PantrixTimeUnit.Seconds -> this + amount.seconds
    PantrixTimeUnit.Minutes -> this + amount.minutes
    PantrixTimeUnit.Hours -> this + amount.hours
    PantrixTimeUnit.Days -> onTheCalendar(offsetAt) { it.plusDaysCounted(amount.toLong()) }
    PantrixTimeUnit.Weeks -> onTheCalendar(offsetAt) { it.plusDaysCounted(amount.toLong() * DAYS_IN_A_WEEK) }
    PantrixTimeUnit.Months -> onTheCalendar(offsetAt) { it.plusMonths(amount) }
    PantrixTimeUnit.Years -> onTheCalendar(offsetAt) { it.plusYears(amount) }
}

/**
 * This moment rounded to [unit] on the clock: to the start of the second, minute, hour, day, week, month or year it is
 * in, or where [up], to that one's last millisecond.
 */
private fun Instant.rounded(
    unit: PantrixTimeUnit,
    up: Boolean,
    firstDayOfWeek: Int,
    offsetAt: (Instant) -> Duration
): Instant {
    val start = startOf(unit, firstDayOfWeek, offsetAt)
    return if (up) start.moved(1, unit, offsetAt) - 1.milliseconds else start
}

private fun Instant.startOf(
    unit: PantrixTimeUnit,
    firstDayOfWeek: Int,
    offsetAt: (Instant) -> Duration
): Instant {
    val offset = offsetAt(this)
    val day = PantrixDate.of(this, offset)
    val wall = epochSeconds + offset.inWholeSeconds
    return when (unit) {
        PantrixTimeUnit.Seconds -> Instant.fromEpochSeconds(epochSeconds)
        PantrixTimeUnit.Minutes -> Instant.fromEpochSeconds(epochSeconds - wall.mod(SECONDS_IN_A_MINUTE.toLong()))
        PantrixTimeUnit.Hours -> Instant.fromEpochSeconds(epochSeconds - wall.mod(SECONDS_AN_HOUR))
        PantrixTimeUnit.Days -> day.at(MIDNIGHT, offsetAt)
        PantrixTimeUnit.Weeks -> day.weekFrom(firstDayOfWeek).at(MIDNIGHT, offsetAt)
        PantrixTimeUnit.Months -> PantrixDate(day.year, day.month, 1).at(MIDNIGHT, offsetAt)
        PantrixTimeUnit.Years -> PantrixDate(day.year, 1, 1).at(MIDNIGHT, offsetAt)
    }
}

/** This moment on the clock's calendar, its day moved by [move] and its time of day kept, to the nanosecond. */
private fun Instant.onTheCalendar(
    offsetAt: (Instant) -> Duration,
    move: (PantrixDate) -> PantrixDate
): Instant {
    val offset = offsetAt(this)
    val time = PantrixTime.of(this, offset)
    return move(PantrixDate.of(this, offset)).at(time, offsetAt) + nanosecondsOfSecond.nanoseconds
}

private fun PantrixDate.plusDaysCounted(days: Long): PantrixDate = PantrixDate.ofEpochDays(epochDays + days)

/** The first day of the week this day is in, a week starting on [firstDayOfWeek]. */
private fun PantrixDate.weekFrom(firstDayOfWeek: Int): PantrixDate =
    plusDays(-(dayOfWeek - firstDayOfWeek).mod(DAYS_IN_A_WEEK))

private val MIDNIGHT = PantrixTime(0, 0)
private const val SECONDS_AN_HOUR = 3_600L
