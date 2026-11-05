package com.pantrixui.android.foundation.date

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/**
 * A time of day: which times there are, how they are ordered, written and read, which time a moment is somewhere, and
 * which moment a day and a time are on a clock that is put forward and back.
 */
class PantrixTimeTest {
    @Test
    fun only_a_clock_s_times_are_times() {
        assertEquals(23 to 59, PantrixTime(23, 59, 59).let { it.hour to it.minute })
        assertEquals(0, PantrixTime(14, 5).second)
        listOf(Triple(24, 0, 0), Triple(-1, 0, 0), Triple(12, 60, 0), Triple(12, -1, 0), Triple(12, 0, 60))
            .forEach { (hour, minute, second) ->
                val refused = assertFailsWith<IllegalArgumentException> { PantrixTime(hour, minute, second) }
                val said = refused.message.orEmpty()
                assertTrue(listOf(hour, minute, second).any { "$it" in said }, "the refusal names it: $said")
            }
    }

    /** A time is told by its seconds from midnight, and ordered and compared by them. */
    @Test
    fun times_are_ordered_by_their_seconds_from_midnight() {
        assertEquals(0, PantrixTime(0, 0).secondOfDay)
        assertEquals(86_399, PantrixTime(23, 59, 59).secondOfDay)
        assertEquals(50_730, PantrixTime(14, 5, 30).secondOfDay)
        assertTrue(PantrixTime(9, 59, 59) < PantrixTime(10, 0))
        assertTrue(PantrixTime(10, 0, 1) > PantrixTime(10, 0))
        assertEquals(PantrixTime(14, 5), PantrixTime(14, 5, 0))
        assertEquals(PantrixTime(14, 5).hashCode(), PantrixTime(14, 5, 0).hashCode())
        assertNotEquals(PantrixTime(14, 5), PantrixTime(14, 5, 1))
        assertNotEquals<Any>(PantrixTime(14, 5), "14:05")
        listOf(0, 1, 59, 60, 3_599, 3_600, 50_730, 86_399).forEach { seconds ->
            assertEquals(seconds, PantrixTime.ofSecondOfDay(seconds).secondOfDay)
        }
        assertEquals(PantrixTime(14, 5, 30), PantrixTime.ofSecondOfDay(50_730))
        assertFailsWith<IllegalArgumentException> { PantrixTime.ofSecondOfDay(86_400) }
        assertFailsWith<IllegalArgumentException> { PantrixTime.ofSecondOfDay(-1) }
    }

    /** A time is written as ISO 8601 writes it, with its seconds only where it has some, and read back. */
    @Test
    fun a_time_is_written_and_read_as_iso_8601_writes_it() {
        assertEquals("14:05", PantrixTime(14, 5).toString())
        assertEquals("09:05:07", PantrixTime(9, 5, 7).toString())
        assertEquals("00:00", PantrixTime(0, 0).toString())
        listOf(PantrixTime(0, 0), PantrixTime(9, 5, 7), PantrixTime(23, 59, 59), PantrixTime(12, 30)).forEach {
            assertEquals(it, PantrixTime.parse(it.toString()))
        }
        assertEquals(PantrixTime(14, 5), PantrixTime.parse("14:05:00"))
        listOf("14:5", "2:05 PM", "14.05", "1405", "14:05:", "24:00", "14:60", "").forEach { text ->
            val refused = assertFailsWith<IllegalArgumentException> { PantrixTime.parse(text) }
            assertTrue(refused.message.orEmpty().isNotEmpty(), text)
        }
    }

    /** A moment is the time a clock shows at it: UTC by default here, or a clock ahead of it or behind it. */
    @Test
    fun a_moment_is_the_time_a_clock_shows_at_it() {
        val moment = Instant.parse("2026-10-17T11:25:30Z")
        assertEquals(PantrixTime(11, 25, 30), PantrixTime.of(moment, Duration.ZERO))
        assertEquals(PantrixTime(14, 25, 30), PantrixTime.of(moment, 3.hours))
        assertEquals(PantrixTime(1, 25, 30), PantrixTime.of(moment, (-10).hours))
        assertEquals(PantrixTime(23, 59, 59), PantrixTime.of(Instant.parse("1969-12-31T23:59:59Z"), Duration.ZERO))
        assertEquals(PantrixTime(0, 0), PantrixTime.of(Instant.parse("2026-10-18T00:00:00Z"), Duration.ZERO))
        // The device's clock: whatever it is, the same as it tells it.
        val now = PantrixTime.now()
        assertTrue(now.secondOfDay in 0..86_399)
    }

    /** A day and a time are the moment a clock shows them, and the moment is that day and that time again. */
    @Test
    fun a_day_at_a_time_is_the_moment_a_clock_shows_them() {
        val day = PantrixDate(2026, 10, 17)
        assertEquals(Instant.parse("2026-10-17T11:25:30Z"), day.at(PantrixTime(14, 25, 30)) { 3.hours })
        assertEquals(Instant.parse("2026-10-17T00:00:00Z"), day.at(PantrixTime(0, 0)) { Duration.ZERO })
        assertEquals(Instant.parse("2026-10-18T09:59:00Z"), day.at(PantrixTime(23, 59)) { (-10).hours })
        assertEquals(Instant.parse("1969-12-31T22:00:00Z"), PantrixDate(1970, 1, 1).at(PantrixTime(0, 0)) { 2.hours })
        val moment = day.at(PantrixTime(8, 45))
        assertEquals(day, PantrixDate.of(moment))
        assertEquals(PantrixTime(8, 45), PantrixTime.of(moment))
    }

    /**
     * On a clock put forward from two to three, half past two never shows, and is the half past three it would have
     * been; on one put back from three to two, half past two shows twice, and is the first.
     */
    @Test
    fun a_time_a_clock_skips_or_shows_twice_is_one_moment() {
        // Central European: an hour ahead in winter and two in summer, as in 2026.
        val forward = Instant.parse("2026-03-29T01:00:00Z")
        val back = Instant.parse("2026-10-25T01:00:00Z")
        val offsetAt = { moment: Instant -> if (moment >= forward && moment < back) 2.hours else 1.hours }
        val spring = PantrixDate(2026, 3, 29)
        val autumn = PantrixDate(2026, 10, 25)
        assertEquals(Instant.parse("2026-03-29T00:59:00Z"), spring.at(PantrixTime(1, 59), offsetAt))
        assertEquals(Instant.parse("2026-03-29T01:30:00Z"), spring.at(PantrixTime(2, 30), offsetAt), "skipped")
        assertEquals(Instant.parse("2026-03-29T01:00:00Z"), spring.at(PantrixTime(3, 0), offsetAt))
        assertEquals(Instant.parse("2026-03-29T10:00:00Z"), spring.at(PantrixTime(12, 0), offsetAt))
        assertEquals(Instant.parse("2026-10-25T00:30:00Z"), autumn.at(PantrixTime(2, 30), offsetAt), "the first")
        assertEquals(Instant.parse("2026-10-24T23:59:00Z"), autumn.at(PantrixTime(1, 59), offsetAt))
        assertEquals(Instant.parse("2026-10-25T02:00:00Z"), autumn.at(PantrixTime(3, 0), offsetAt))
        assertEquals(Instant.parse("2026-10-25T11:00:00Z"), autumn.at(PantrixTime(12, 0), offsetAt))
        // A day the clock is not touched, between the two, and one before them.
        assertEquals(Instant.parse("2026-07-01T06:15:00Z"), PantrixDate(2026, 7, 1).at(PantrixTime(8, 15), offsetAt))
        assertEquals(Instant.parse("2026-01-10T22:50:00Z"), PantrixDate(2026, 1, 10).at(PantrixTime(23, 50), offsetAt))
        // A clock put forward late in the evening: the morning before it is by the old offset, the hour after by
        // the new.
        val evening = Instant.parse("2026-05-01T21:00:00Z")
        val late = { moment: Instant -> if (moment >= evening) 30.minutes else Duration.ZERO }
        assertEquals(Instant.parse("2026-05-01T06:00:00Z"), PantrixDate(2026, 5, 1).at(PantrixTime(6, 0), late))
        assertEquals(Instant.parse("2026-05-01T21:15:00Z"), PantrixDate(2026, 5, 1).at(PantrixTime(21, 45), late))
        assertEquals(Instant.parse("2026-05-01T21:15:00Z"), PantrixDate(2026, 5, 1).at(PantrixTime(21, 15), late))
    }
}
