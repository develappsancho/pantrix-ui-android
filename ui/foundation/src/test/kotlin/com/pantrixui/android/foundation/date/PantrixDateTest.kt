package com.pantrixui.android.foundation.date

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

/**
 * A day of the calendar: which days there are, what day of the week each is, how far apart they are, how a month or a
 * year on lands, how one is written and read, and which day a moment is somewhere.
 */
class PantrixDateTest {
    /** A month is one of twelve, and a day one of its month's, the 29th of February of a leap year among them. */
    @Test
    fun only_the_calendar_s_days_are_days() {
        assertEquals(29, PantrixDate(2024, 2, 29).day)
        assertEquals(31, PantrixDate(2026, 12, 31).day)
        listOf(Triple(2025, 2, 29), Triple(1900, 2, 29), Triple(2026, 4, 31), Triple(2026, 13, 1), Triple(2026, 0, 1))
            .forEach { (year, month, day) ->
                val refused = assertFailsWith<IllegalArgumentException> { PantrixDate(year, month, day) }
                assertTrue(
                    "$month" in refused.message.orEmpty() || "$day" in refused.message.orEmpty(),
                    "the refusal names what is wrong: ${refused.message}"
                )
            }
        assertFailsWith<IllegalArgumentException> { PantrixDate(2026, 10, 0) }
        assertEquals(29, PantrixDate(2000, 2, 29).day, "a fourth century is a leap year")
    }

    @Test
    fun a_month_has_its_own_number_of_days() {
        val days = (1..12).map { PantrixDate.daysInMonth(2026, it) }
        assertEquals(listOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31), days)
        assertEquals(29, PantrixDate.daysInMonth(2028, 2))
        assertTrue(PantrixDate.isLeapYear(2024))
        assertTrue(PantrixDate.isLeapYear(2000))
        assertFalse(PantrixDate.isLeapYear(1900))
        assertFalse(PantrixDate.isLeapYear(2026))
        assertTrue(PantrixDate.isLeapYear(-4), "the calendar is taken back before its start")
    }

    /** ISO 8601's numbers: 1 is Monday, and the first of January 1970 a Thursday. */
    @Test
    fun a_day_falls_on_its_day_of_the_week() {
        assertEquals(4, PantrixDate(1970, 1, 1).dayOfWeek)
        assertEquals(3, PantrixDate(1969, 12, 31).dayOfWeek)
        assertEquals(6, PantrixDate(2026, 10, 17).dayOfWeek)
        assertEquals(7, PantrixDate(2026, 10, 18).dayOfWeek)
        assertEquals(1, PantrixDate(2026, 10, 19).dayOfWeek)
        assertEquals(6, PantrixDate(2000, 1, 1).dayOfWeek)
        assertEquals(1, PantrixDate(1, 1, 1).dayOfWeek)
        val week = (0 until 7).map { PantrixDate(2026, 10, 12).plusDays(it).dayOfWeek }
        assertEquals(listOf(1, 2, 3, 4, 5, 6, 7), week)
    }

    /** Days are counted from 1970, both ways, and a day counted leads back to itself over thousands of years. */
    @Test
    fun a_day_is_counted_from_1970_and_back() {
        assertEquals(0L, PantrixDate(1970, 1, 1).epochDays)
        assertEquals(-1L, PantrixDate(1969, 12, 31).epochDays)
        assertEquals(11_017L, PantrixDate(2000, 3, 1).epochDays)
        assertEquals(20_743L, PantrixDate(2026, 10, 17).epochDays)
        assertEquals(PantrixDate(2026, 10, 17), PantrixDate.ofEpochDays(20_743))
        var before = PantrixDate.ofEpochDays(-800_000)
        for (days in -799_999L..800_000L step 997) {
            val date = PantrixDate.ofEpochDays(days)
            assertEquals(days, date.epochDays, "the day of $days leads back to it")
            assertTrue(date > before, "$date comes after $before")
            before = date
        }
        assertEquals(146_097L, PantrixDate(2400, 1, 1).epochDays - PantrixDate(2000, 1, 1).epochDays)
    }

    /** The first and the last day of a year a whole number counts are days; one past either is refused. */
    @Test
    fun a_day_past_the_years_that_can_be_counted_is_refused() {
        val first = PantrixDate(Int.MIN_VALUE, 1, 1)
        val last = PantrixDate(Int.MAX_VALUE, 12, 31)
        assertEquals(first, PantrixDate.ofEpochDays(first.epochDays))
        assertEquals(last, PantrixDate.ofEpochDays(last.epochDays))
        assertFailsWith<IllegalArgumentException> { PantrixDate.ofEpochDays(last.epochDays + 1) }
        assertFailsWith<IllegalArgumentException> { PantrixDate.ofEpochDays(first.epochDays - 1) }
        assertFailsWith<IllegalArgumentException> { last.plusDays(1) }
        assertFailsWith<IllegalArgumentException> { last.plusMonths(1) }
        assertFailsWith<IllegalArgumentException> { last.plusYears(1) }
        assertFailsWith<IllegalArgumentException> { first.plusYears(-1) }
    }

    @Test
    fun days_on_cross_months_and_years() {
        assertEquals(PantrixDate(2026, 11, 1), PantrixDate(2026, 10, 31).plusDays(1))
        assertEquals(PantrixDate(2027, 1, 1), PantrixDate(2026, 12, 31).plusDays(1))
        assertEquals(PantrixDate(2024, 2, 29), PantrixDate(2024, 3, 1).plusDays(-1))
        assertEquals(PantrixDate(2026, 10, 17), PantrixDate(2026, 10, 17).plusDays(0))
        assertEquals(PantrixDate(2027, 10, 17), PantrixDate(2026, 10, 17).plusDays(365))
    }

    /** A month on keeps the day where the month has it, and takes the month's last where it does not. */
    @Test
    fun a_month_on_lands_on_the_same_day_or_the_month_s_last() {
        assertEquals(PantrixDate(2026, 11, 17), PantrixDate(2026, 10, 17).plusMonths(1))
        assertEquals(PantrixDate(2026, 2, 28), PantrixDate(2026, 1, 31).plusMonths(1))
        assertEquals(PantrixDate(2024, 2, 29), PantrixDate(2024, 1, 31).plusMonths(1))
        assertEquals(PantrixDate(2026, 2, 28), PantrixDate(2026, 3, 31).plusMonths(-1))
        assertEquals(PantrixDate(2027, 1, 17), PantrixDate(2026, 12, 17).plusMonths(1))
        assertEquals(PantrixDate(2025, 9, 17), PantrixDate(2026, 10, 17).plusMonths(-13))
        assertEquals(PantrixDate(2028, 10, 17), PantrixDate(2026, 10, 17).plusMonths(24))
        assertEquals(PantrixDate(-1, 12, 1), PantrixDate(0, 1, 1).plusMonths(-1))
    }

    @Test
    fun a_year_on_takes_the_29th_of_february_to_the_28th() {
        assertEquals(PantrixDate(2025, 2, 28), PantrixDate(2024, 2, 29).plusYears(1))
        assertEquals(PantrixDate(2028, 2, 29), PantrixDate(2024, 2, 29).plusYears(4))
        assertEquals(PantrixDate(2016, 10, 17), PantrixDate(2026, 10, 17).plusYears(-10))
    }

    @Test
    fun days_are_in_the_calendar_s_order() {
        val days = listOf(
            PantrixDate(2026, 10, 17),
            PantrixDate(-5, 6, 1),
            PantrixDate(2026, 9, 30),
            PantrixDate(2027, 1, 1),
            PantrixDate(2026, 10, 2)
        )
        val ordered = listOf(
            PantrixDate(-5, 6, 1),
            PantrixDate(2026, 9, 30),
            PantrixDate(2026, 10, 2),
            PantrixDate(2026, 10, 17),
            PantrixDate(2027, 1, 1)
        )
        assertEquals(ordered, days.sorted())
        assertEquals(0, PantrixDate(2026, 10, 17).compareTo(PantrixDate(2026, 10, 17)))
        assertTrue(PantrixDate(Int.MIN_VALUE, 1, 1) < PantrixDate(Int.MAX_VALUE, 1, 1), "no sum that overflows")
    }

    @Test
    fun a_day_is_equal_to_itself_alone() {
        val day = PantrixDate(2026, 10, 17)
        assertEquals(day, PantrixDate(2026, 10, 17))
        assertEquals(day.hashCode(), PantrixDate(2026, 10, 17).hashCode())
        assertNotEquals(day, PantrixDate(2026, 10, 18))
        assertNotEquals(day, PantrixDate(2026, 11, 17))
        assertNotEquals(day, PantrixDate(2025, 10, 17))
        assertNotEquals<Any>(day, "2026-10-17")
        assertEquals(31, (1..31).map { PantrixDate(2026, 10, it).hashCode() }.toSet().size)
    }

    /** ISO 8601's way, which reads the same in every language, both ways. */
    @Test
    fun a_day_is_written_and_read_as_iso_8601_writes_it() {
        assertEquals("2026-10-17", PantrixDate(2026, 10, 17).toString())
        assertEquals("0099-01-05", PantrixDate(99, 1, 5).toString())
        assertEquals("-0001-03-04", PantrixDate(-1, 3, 4).toString())
        assertEquals("0000-01-01", PantrixDate(0, 1, 1).toString(), "the year nought has no sign")
        assertEquals("12026-12-31", PantrixDate(12_026, 12, 31).toString())
        listOf(PantrixDate(2026, 10, 17), PantrixDate(99, 1, 5), PantrixDate(-1, 3, 4), PantrixDate(12_026, 12, 31))
            .forEach { assertEquals(it, PantrixDate.parse(it.toString())) }
        listOf("2026-1-7", "17.10.2026", "2026-10-17T10:00", " 2026-10-17", "26-10-17", "").forEach { text ->
            val refused = assertFailsWith<IllegalArgumentException> { PantrixDate.parse(text) }
            assertTrue("\"$text\"" in refused.message.orEmpty(), "the refusal names the text: ${refused.message}")
        }
        assertFailsWith<IllegalArgumentException> { PantrixDate.parse("2026-02-30") }
        assertFailsWith<IllegalArgumentException> { PantrixDate.parse("99999999999-01-01") }
    }

    /** A moment is one day or another by the clock it is read on: the day starts at midnight of that clock. */
    @Test
    fun a_moment_is_the_day_its_clock_shows() {
        val evening = Instant.parse("2026-10-16T22:30:00Z")
        assertEquals(PantrixDate(2026, 10, 16), PantrixDate.of(evening, 0.hours))
        assertEquals(PantrixDate(2026, 10, 17), PantrixDate.of(evening, 3.hours))
        assertEquals(PantrixDate(2026, 10, 16), PantrixDate.of(evening, 1.hours + 29.minutes))
        assertEquals(PantrixDate(2026, 10, 17), PantrixDate.of(evening, 1.hours + 30.minutes))
        assertEquals(PantrixDate(2026, 10, 16), PantrixDate.of(Instant.parse("2026-10-17T03:00:00Z"), -(4.hours)))
        assertEquals(PantrixDate(1969, 12, 31), PantrixDate.of(Instant.parse("1969-12-31T23:59:59Z"), 0.hours))
        assertEquals(PantrixDate(1970, 1, 1), PantrixDate.of(Instant.parse("1970-01-01T00:00:00Z"), 0.hours))
    }

    /** A stretch has its two ends and the days between, and ends on its first day at the earliest. */
    @Test
    fun a_stretch_of_days_holds_its_ends_and_what_is_between() {
        val stay = PantrixDateRange(PantrixDate(2026, 10, 17), PantrixDate(2026, 10, 21))
        assertTrue(PantrixDate(2026, 10, 17) in stay)
        assertTrue(PantrixDate(2026, 10, 19) in stay)
        assertTrue(PantrixDate(2026, 10, 21) in stay)
        assertFalse(PantrixDate(2026, 10, 16) in stay)
        assertFalse(PantrixDate(2026, 10, 22) in stay)
        val one = PantrixDateRange(PantrixDate(2026, 10, 17), PantrixDate(2026, 10, 17))
        assertTrue(PantrixDate(2026, 10, 17) in one)
        val refused = assertFailsWith<IllegalArgumentException> {
            PantrixDateRange(PantrixDate(2026, 10, 21), PantrixDate(2026, 10, 17))
        }
        assertTrue("2026-10-21" in refused.message.orEmpty(), "the refusal names the stretch: ${refused.message}")
        assertEquals("2026-10-17/2026-10-21", stay.toString())
        assertEquals(stay, PantrixDateRange(PantrixDate(2026, 10, 17), PantrixDate(2026, 10, 21)))
        assertEquals(stay.hashCode(), PantrixDateRange(PantrixDate(2026, 10, 17), PantrixDate(2026, 10, 21)).hashCode())
        assertNotEquals(stay, one)
        assertNotEquals(stay, PantrixDateRange(PantrixDate(2026, 10, 16), PantrixDate(2026, 10, 21)))
    }
}
