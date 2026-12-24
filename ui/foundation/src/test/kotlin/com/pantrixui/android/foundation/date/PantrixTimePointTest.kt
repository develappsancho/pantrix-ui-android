package com.pantrixui.android.foundation.date

import com.pantrixui.android.foundation.date.PantrixTimePoint.Absolute
import com.pantrixui.android.foundation.date.PantrixTimePoint.Now
import com.pantrixui.android.foundation.date.PantrixTimePoint.Relative
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Days
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Hours
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Minutes
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Months
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Seconds
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Weeks
import com.pantrixui.android.foundation.date.PantrixTimeUnit.Years
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/**
 * Points in time that move with the clock: where each falls, rounded down at a range's start and up at its end, on a
 * clock three hours ahead of UTC and on one put forward and back; and how each is written as date math and read back.
 * Now is Saturday the 17th of October 2026, 14:25:30.250 on that clock.
 */
class PantrixTimePointTest {
    private val now = Instant.parse("2026-10-17T11:25:30.250Z")
    private val istanbul = { _: Instant -> 3.hours }

    private fun PantrixTimePoint.at(asEnd: Boolean = false, firstDayOfWeek: Int = 1): String =
        resolve(now, asEnd, firstDayOfWeek, istanbul).let {
            "${PantrixDate.of(it, 3.hours)} ${PantrixTime.of(it, 3.hours)}"
        }

    @Test
    fun now_and_a_moment_are_where_they_are() {
        assertEquals(now, Now.resolve(now, offsetAt = istanbul))
        val moment = Instant.parse("2025-01-02T03:04:05Z")
        val asEnd = Absolute(moment).resolve(now, asEnd = true, offsetAt = istanbul)
        assertEquals(moment, asEnd, "a moment is not rounded")
    }

    /** Seconds, minutes and hours are time that passes; days and longer the calendar's, the time of day kept. */
    @Test
    fun a_relative_point_moves_by_its_unit() {
        assertEquals("2026-10-17 14:25", Relative(-30, Seconds).at())
        assertEquals("2026-10-17 14:10:30", Relative(-15, Minutes).at())
        assertEquals("2026-10-17 16:25:30", Relative(2, Hours).at())
        assertEquals("2026-10-16 14:25:30", Relative(-1, Days).at())
        assertEquals("2026-10-03 14:25:30", Relative(-2, Weeks).at())
        assertEquals("2027-01-17 14:25:30", Relative(3, Months).at())
        assertEquals("2021-10-17 14:25:30", Relative(-5, Years).at())
        assertEquals(now + 1.hours, Relative(1, Hours).resolve(now, offsetAt = istanbul))
        val endOfMonth = Instant.parse("2026-01-31T09:00:00Z")
        val monthOn = Relative(1, Months).resolve(endOfMonth) { 3.hours }
        assertEquals("2026-02-28", PantrixDate.of(monthOn, 3.hours).toString())
        val fraction = Relative(-1, Days).resolve(now, offsetAt = istanbul)
        assertEquals(now.nanosecondsOfSecond, fraction.nanosecondsOfSecond, "the fraction of a second is kept")
    }

    /** A start is rounded down to its unit, an end up to the unit's last millisecond. */
    @Test
    fun a_rounded_point_is_at_its_unit_s_start_or_last_millisecond() {
        assertEquals("2026-10-17 00:00", Relative(0, Days, Days).at())
        assertEquals("2026-10-17 23:59:59", Relative(0, Days, Days).at(asEnd = true))
        val endOfToday = Relative(0, Days, Days).resolve(now, asEnd = true, offsetAt = istanbul)
        assertEquals(Instant.parse("2026-10-17T20:59:59.999Z"), endOfToday)
        assertEquals("2026-10-16 00:00", Relative(-1, Days, Days).at())
        assertEquals("2026-10-17 14:25", Relative(0, Minutes, Minutes).at())
        assertEquals("2026-10-17 14:25:59", Relative(0, Minutes, Minutes).at(asEnd = true))
        assertEquals("2026-10-17 14:00", Relative(0, Hours, Hours).at())
        assertEquals("2026-10-17 14:25:30", Relative(0, Seconds, Seconds).at())
        val second = Relative(0, Seconds, Seconds).resolve(now, offsetAt = istanbul)
        assertEquals(Instant.parse("2026-10-17T11:25:30Z"), second)
        assertEquals("2026-10-01 00:00", Relative(0, Months, Months).at())
        assertEquals("2026-10-31 23:59:59", Relative(0, Months, Months).at(asEnd = true))
        assertEquals("2026-01-01 00:00", Relative(0, Years, Years).at())
        assertEquals("2026-12-31 23:59:59", Relative(0, Years, Years).at(asEnd = true))
        assertEquals("2026-10-17 14:00", Relative(-15, Minutes, Hours).at(), "moved first, then rounded")
    }

    /** A week starts on the day asked for: Monday the 12th, Sunday the 11th, Saturday the 17th itself. */
    @Test
    fun a_week_starts_on_the_day_asked_for() {
        val thisWeek = Relative(0, Weeks, Weeks)
        assertEquals("2026-10-12 00:00", thisWeek.at())
        assertEquals("2026-10-18 23:59:59", thisWeek.at(asEnd = true))
        assertEquals("2026-10-11 00:00", thisWeek.at(firstDayOfWeek = 7))
        assertEquals("2026-10-17 00:00", thisWeek.at(firstDayOfWeek = 6))
        assertEquals("2026-10-23 23:59:59", thisWeek.at(asEnd = true, firstDayOfWeek = 6))
        listOf(0, 8).forEach { day ->
            val refused = assertFailsWith<IllegalArgumentException> {
                thisWeek.resolve(now, firstDayOfWeek = day, offsetAt = istanbul)
            }
            assertEquals("A week starts on one of its days, 1 for Monday to 7 for Sunday: $day", refused.message)
        }
    }

    /** On a clock put forward, a day back is the same time of day, an hour less of time passing between. */
    @Test
    fun a_day_on_the_calendar_keeps_its_time_across_a_change_of_the_clock() {
        val forward = Instant.parse("2026-03-29T01:00:00Z")
        val offsetAt = { moment: Instant -> if (moment >= forward) 2.hours else 1.hours }
        val noon = Instant.parse("2026-03-29T10:00:00Z")
        val back = Relative(-1, Days).resolve(noon, offsetAt = offsetAt)
        assertEquals(Instant.parse("2026-03-28T11:00:00Z"), back, "noon the day before, by the winter clock")
        val today = Relative(0, Days, Days).resolve(noon, offsetAt = offsetAt)
        assertEquals(Instant.parse("2026-03-28T23:00:00Z"), today, "midnight by the winter clock")
        val dayEnd = Relative(0, Days, Days).resolve(noon, true, 1, offsetAt)
        assertEquals(Instant.parse("2026-03-29T21:59:59.999Z"), dayEnd)
        val hourStart = Relative(0, Hours, Hours).resolve(noon, offsetAt = offsetAt)
        assertEquals(Instant.parse("2026-03-29T10:00:00Z"), hourStart)
    }

    /** A range is read with its start rounded down and its end up; one whose end falls before its start is none. */
    @Test
    fun a_range_is_read_between_its_ends() {
        val today = PantrixTimeRange(Relative(0, Days, Days), Relative(0, Days, Days))
        val read = today.resolve(now, offsetAt = istanbul)
        assertEquals(Instant.parse("2026-10-16T21:00:00Z"), read?.start)
        assertEquals(Instant.parse("2026-10-17T20:59:59.999Z"), read?.endInclusive)
        assertNull(PantrixTimeRange(Now, Relative(-15, Minutes)).resolve(now, offsetAt = istanbul))
        assertEquals(now..now, PantrixTimeRange(Now, Now).resolve(now, offsetAt = istanbul))
        assertEquals(PantrixTimeRange(Now, Now), PantrixTimeRange(Now, Now))
        assertNotEquals(today, PantrixTimeRange(Relative(0, Days, Days), Now))
        assertEquals(today.hashCode(), PantrixTimeRange(Relative(0, Days, Days), Relative(0, Days, Days)).hashCode())
        val untilNow = PantrixTimeRange(Relative(0, Days, Days), Now)
        assertEquals("PantrixTimeRange(Relative(now/d), Now)", untilNow.toString())
        assertEquals("now/d" to "now/d", today.toDateMath(istanbul))
    }

    /** A point is written as Elasticsearch writes it: now, one operation, a rounding, and a moment with its offset. */
    @Test
    fun a_point_is_written_as_date_math() {
        assertEquals("now", Now.toDateMath(istanbul))
        assertEquals("now-15m", Relative(-15, Minutes).toDateMath(istanbul))
        assertEquals("now+2h", Relative(2, Hours).toDateMath(istanbul))
        assertEquals("now-15m/m", Relative(-15, Minutes, Minutes).toDateMath(istanbul))
        assertEquals("now/d", Relative(0, Days, Days).toDateMath(istanbul))
        assertEquals("now-1d/d", Relative(-1, Days, Days).toDateMath(istanbul))
        assertEquals("now/w", Relative(0, Hours, Weeks).toDateMath(istanbul))
        assertEquals("now", Relative(0, Hours).toDateMath(istanbul), "no move and no rounding is now")
        assertEquals("now-1M", Relative(-1, Months).toDateMath(istanbul))
        assertEquals("now-2147483648y", Relative(Int.MIN_VALUE, Years).toDateMath(istanbul))
        val moment = Absolute(Instant.parse("2026-10-17T11:15:00Z"))
        assertEquals("2026-10-17T14:15:00+03:00", moment.toDateMath(istanbul))
        assertEquals("2026-10-17T11:15:00+00:00", moment.toDateMath { Duration.ZERO })
        assertEquals("2026-10-17T05:45:00-05:30", moment.toDateMath { (-5.5).hours })
        assertEquals("Absolute(2026-10-17T11:15:00Z)", moment.toString())
        // A fraction of a second is kept, in as few groups of three digits as hold it, and read back as it was.
        val fractions = listOf(
            "11:15:00.250" to "14:15:00.250",
            "11:15:00.000250" to "14:15:00.000250",
            "11:15:00.000000250" to "14:15:00.000000250",
            "11:15:00.5" to "14:15:00.500"
        )
        for ((utc, written) in fractions) {
            val exact = Absolute(Instant.parse("2026-10-17T${utc}Z"))
            assertEquals("2026-10-17T$written+03:00", exact.toDateMath(istanbul))
            assertEquals(exact, PantrixTimePoint.parseDateMath(exact.toDateMath(istanbul)))
        }
    }

    /** What is written is read back as the same point; Kibana's short forms and Elasticsearch's `H` are read too. */
    @Test
    fun date_math_is_read_back() {
        val points = listOf(
            Now,
            Relative(-15, Minutes),
            Relative(2, Hours),
            Relative(-15, Minutes, Minutes),
            Relative(0, Days, Days),
            Relative(-1, Days, Days),
            Relative(3, Weeks, Months),
            Relative(-1, Years, Years),
            Absolute(Instant.parse("2026-10-17T11:15:00Z"))
        )
        points.forEach { assertEquals(it, PantrixTimePoint.parseDateMath(it.toDateMath(istanbul)), "$it") }
        assertEquals(Relative(-1, Days), PantrixTimePoint.parseDateMath("now-d"))
        assertEquals(Relative(-2, Hours), PantrixTimePoint.parseDateMath("now-2H"))
        assertEquals(Relative(0, Days, Days), PantrixTimePoint.parseDateMath("now/1d"))
        assertEquals(Relative(1, Seconds), PantrixTimePoint.parseDateMath("now+1s"))
        assertEquals(Relative(-1, Months), PantrixTimePoint.parseDateMath("now-1M"))
        assertEquals(Relative(-1, Minutes), PantrixTimePoint.parseDateMath("now-1m"))
        val iso = PantrixTimePoint.parseDateMath("2026-10-17T11:15:00Z")
        assertEquals(Absolute(Instant.parse("2026-10-17T11:15:00Z")), iso)
    }

    /**
     * A moment written without its offset from UTC is one on the clock the reader has, and a day alone is that day's
     * first moment there: three hours before UTC's in Istanbul.
     */
    @Test
    fun a_moment_with_no_offset_is_read_on_the_clock() {
        val read = mapOf(
            "2026-10-17" to "2026-10-16T21:00:00Z",
            "2026-10-17T14:15" to "2026-10-17T11:15:00Z",
            "2026-10-17T14:15:30" to "2026-10-17T11:15:30Z",
            "2026-10-17T14:15:30.25" to "2026-10-17T11:15:30.250Z"
        )
        read.forEach { (text, moment) ->
            assertEquals(Absolute(Instant.parse(moment)), PantrixTimePoint.parseDateMath(text, istanbul), text)
        }
        val inUtc = PantrixTimePoint.parseDateMath("2026-10-17") { Duration.ZERO }
        assertEquals(Absolute(Instant.parse("2026-10-17T00:00:00Z")), inUtc)
    }

    /** Date math these points do not hold is not read: two operations, a date before `||`, milliseconds, words. */
    @Test
    fun date_math_these_points_do_not_hold_is_not_read() {
        listOf(
            "now-1d/d+8h",
            "now-1d-2h",
            "2026-09-01||+1M/d",
            "now-15ms",
            "now-99999999999m",
            "now/2d",
            "now-1x",
            "Now",
            "yesterday",
            "",
            "2026-13-01",
            "2026-10-17T25:00",
            "2026-10-17 11:15",
            "2026-10"
        ).forEach { assertNull(PantrixTimePoint.parseDateMath(it), it) }
    }

    @Test
    fun points_are_equal_by_what_they_hold() {
        assertEquals(Relative(-15, Minutes), Relative(-15, Minutes))
        assertEquals(Relative(-15, Minutes).hashCode(), Relative(-15, Minutes, null).hashCode())
        assertNotEquals<PantrixTimePoint>(Relative(-15, Minutes), Relative(-15, Minutes, Minutes))
        assertNotEquals<PantrixTimePoint>(Relative(-15, Minutes), Relative(-15, Hours))
        assertNotEquals<PantrixTimePoint>(Relative(-15, Minutes), Relative(15, Minutes))
        assertEquals("Relative(now-15m/m)", Relative(-15, Minutes, Minutes).toString())
        assertEquals(Absolute(now), Absolute(now))
        assertNotEquals<Any>(Absolute(now), now)
    }
}
