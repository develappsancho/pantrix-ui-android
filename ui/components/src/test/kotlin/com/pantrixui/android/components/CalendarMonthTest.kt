package com.pantrixui.android.components

import androidx.compose.ui.input.key.Key
import com.pantrixui.android.components.date.datepicker.Chosen
import com.pantrixui.android.components.date.datepicker.DayBounds
import com.pantrixui.android.components.date.datepicker.StretchPlace
import com.pantrixui.android.components.date.datepicker.dayFor
import com.pantrixui.android.components.date.datepicker.firstDayOf
import com.pantrixui.android.components.date.datepicker.keyOf
import com.pantrixui.android.components.date.datepicker.monthOf
import com.pantrixui.android.components.date.datepicker.placesOf
import com.pantrixui.android.components.date.datepicker.pressedInStretch
import com.pantrixui.android.components.date.datepicker.stopIn
import com.pantrixui.android.components.date.datepicker.weekFrom
import com.pantrixui.android.components.date.datepicker.yearsOf
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.PantrixDateRange
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * What a calendar works out before it draws anything: where a month's days fall in its six weeks, which days it
 * reaches and takes, where a key walks to, where Tab stops, which years it offers, what a press does to a stretch,
 * and how each day of a stretch is drawn and said.
 */
@RunWith(RobolectricTestRunner::class)
class CalendarMonthTest {
    @Test
    fun a_month_is_counted_from_the_year_nought_and_back() {
        assertEquals(2026L * 12 + 9, monthOf(day(2026, 10, 17)))
        assertEquals(day(2026, 10, 1), firstDayOf(monthOf(day(2026, 10, 17))))
        assertEquals(day(-1, 12, 1), firstDayOf(monthOf(day(0, 1, 1)) - 1))
        assertEquals(day(2027, 1, 1), firstDayOf(monthOf(day(2026, 12, 5)) + 1))
    }

    /** October 2026 starts on a Thursday: three empty places from Monday, four from Sunday, five from Saturday. */
    @Test
    fun a_month_s_days_fall_in_six_weeks_from_the_week_s_first_day() {
        val october = monthOf(day(2026, 10, 1))
        val fromMonday = placesOf(october, firstDayOfWeek = 1)
        assertEquals(42, fromMonday.size)
        assertEquals(List(3) { null }, fromMonday.take(3))
        assertEquals(day(2026, 10, 1), fromMonday[3])
        assertEquals(day(2026, 10, 31), fromMonday[33])
        assertEquals(List(8) { null }, fromMonday.drop(34))
        assertEquals(4, placesOf(october, firstDayOfWeek = 7).indexOf(day(2026, 10, 1)))
        assertEquals(5, placesOf(october, firstDayOfWeek = 6).indexOf(day(2026, 10, 1)))
        assertEquals(0, placesOf(october, firstDayOfWeek = 4).indexOf(day(2026, 10, 1)), "a month on its week's day")
        // A long month that starts on the week's last day takes all six weeks.
        val august = placesOf(monthOf(day(2026, 8, 1)), firstDayOfWeek = 7)
        assertEquals(6, august.indexOf(day(2026, 8, 1)))
        assertEquals(day(2026, 8, 31), august[36])
        assertEquals(29, placesOf(monthOf(day(2024, 2, 1)), 1).filterNotNull().size)
    }

    /**
     * A calendar's columns are the week from its first day: Monday's, Sunday's, Saturday's, round to the day before.
     */
    @Test
    fun the_columns_are_the_week_from_its_first_day() {
        assertEquals(listOf(1, 2, 3, 4, 5, 6, 7), weekFrom(1))
        assertEquals(listOf(7, 1, 2, 3, 4, 5, 6), weekFrom(7))
        assertEquals(listOf(6, 7, 1, 2, 3, 4, 5), weekFrom(6))
        assertEquals(listOf(3, 4, 5, 6, 7, 1, 2), weekFrom(3))
    }

    @Test
    fun a_calendar_reaches_the_days_between_its_ends_and_takes_those_it_is_let() {
        val weekdays = DayBounds(day(2026, 10, 5), day(2026, 10, 20)) { it.dayOfWeek <= 5 }
        assertFalse(weekdays.reaches(day(2026, 10, 4)))
        assertTrue(weekdays.reaches(day(2026, 10, 5)))
        assertTrue(weekdays.reaches(day(2026, 10, 20)))
        assertFalse(weekdays.reaches(day(2026, 10, 21)))
        assertTrue(weekdays.reaches(day(2026, 10, 10)), "a Saturday is walked to")
        assertFalse(weekdays.takes(day(2026, 10, 10)), "and not chosen")
        assertTrue(weekdays.takes(day(2026, 10, 9)))
        assertFalse(weekdays.takes(day(2026, 10, 4)))
        val open = DayBounds(null, null, null)
        assertTrue(open.takes(day(-5000, 1, 1)) && open.takes(day(9999, 12, 31)))
        assertEquals(day(2026, 10, 5), weekdays.clamp(day(2026, 9, 1)))
        assertEquals(day(2026, 10, 20), weekdays.clamp(day(2027, 1, 1)))
        assertEquals(day(2026, 10, 12), weekdays.clamp(day(2026, 10, 12)))
        assertEquals(day(2026, 9, 1), open.clamp(day(2026, 9, 1)))
        val one = DayBounds(day(2026, 10, 5), day(2026, 10, 5), null)
        assertTrue(one.takes(day(2026, 10, 5)), "a calendar of one day")
        val refused = assertFailsWith<IllegalArgumentException> { DayBounds(day(2026, 10, 6), day(2026, 10, 5), null) }
        assertTrue("2026-10-06" in refused.message.orEmpty(), "the refusal names the days: ${refused.message}")
    }

    @Test
    fun a_month_past_the_calendar_s_ends_is_the_end_s() {
        val bounds = DayBounds(day(2026, 3, 15), day(2026, 11, 2), null)
        assertEquals(monthOf(day(2026, 3, 1)), bounds.clampMonth(monthOf(day(2025, 1, 1))))
        assertEquals(monthOf(day(2026, 11, 1)), bounds.clampMonth(monthOf(day(2027, 1, 1))))
        assertEquals(monthOf(day(2026, 6, 1)), bounds.clampMonth(monthOf(day(2026, 6, 1))))
        assertEquals(monthOf(day(1, 1, 1)), DayBounds(null, null, null).clampMonth(monthOf(day(1, 1, 1))))
    }

    /** The arrows a day or a week, the other way across right to left; a month or a year a page; the week's ends. */
    @Test
    fun a_key_walks_to_its_day() {
        val saturday = day(2026, 10, 17)
        assertEquals(day(2026, 10, 18), walk(Key.DirectionRight, saturday))
        assertEquals(day(2026, 10, 16), walk(Key.DirectionLeft, saturday))
        assertEquals(day(2026, 10, 16), walk(Key.DirectionRight, saturday, rtl = true))
        assertEquals(day(2026, 10, 18), walk(Key.DirectionLeft, saturday, rtl = true))
        assertEquals(day(2026, 10, 24), walk(Key.DirectionDown, saturday))
        assertEquals(day(2026, 10, 10), walk(Key.DirectionUp, saturday))
        assertEquals(day(2026, 11, 17), walk(Key.PageDown, saturday))
        assertEquals(day(2026, 9, 17), walk(Key.PageUp, saturday))
        assertEquals(day(2027, 10, 17), walk(Key.PageDown, saturday, shift = true))
        assertEquals(day(2025, 10, 17), walk(Key.PageUp, saturday, shift = true))
        assertEquals(day(2026, 2, 28), walk(Key.PageDown, day(2026, 1, 31)), "the month's last day")
        // Weeks from Monday: the 12th to the 18th; from Sunday: the 11th to the 17th; from Saturday: the 17th on.
        assertEquals(day(2026, 10, 12), walk(Key.MoveHome, saturday, first = 1))
        assertEquals(day(2026, 10, 18), walk(Key.MoveEnd, saturday, first = 1))
        assertEquals(day(2026, 10, 11), walk(Key.MoveHome, saturday, first = 7))
        assertEquals(day(2026, 10, 17), walk(Key.MoveEnd, saturday, first = 7))
        assertEquals(day(2026, 10, 17), walk(Key.MoveHome, saturday, first = 6))
        assertEquals(day(2026, 10, 23), walk(Key.MoveEnd, saturday, first = 6))
        assertNull(walk(Key.A, saturday))
        assertNull(walk(Key.Enter, saturday))
    }

    /** A walk past the days that can be counted stays where it is: the key is the calendar's all the same. */
    @Test
    fun a_walk_past_the_years_that_can_be_counted_stays() {
        val last = PantrixDate(Int.MAX_VALUE, 12, 31)
        assertEquals(last, walk(Key.DirectionRight, last))
        assertEquals(last, walk(Key.PageDown, last, shift = true))
        assertNull(walk(Key.Tab, last))
    }

    /** Where the focus was, else what is chosen, else today, else the month's first day it takes, or reaches. */
    @Test
    fun tab_stops_on_the_last_focused_day_the_chosen_today_or_the_first() {
        val october = monthOf(day(2026, 10, 1))
        val open = DayBounds(null, null, null)
        assertEquals(day(2026, 10, 9), stopIn(october, open, listOf(day(2026, 10, 9), day(2026, 10, 3))))
        assertEquals(day(2026, 10, 3), stopIn(october, open, listOf(null, day(2026, 10, 3), day(2026, 10, 17))))
        assertEquals(day(2026, 10, 17), stopIn(october, open, listOf(day(2026, 9, 9), null, day(2026, 10, 17))))
        assertEquals(day(2026, 10, 1), stopIn(october, open, listOf(null, day(2026, 11, 1))))
        val weekdays = DayBounds(null, null) { it.dayOfWeek <= 5 }
        assertEquals(day(2026, 10, 1), stopIn(october, weekdays, emptyList()))
        val late = DayBounds(day(2026, 10, 10), null) { it.dayOfWeek <= 5 }
        assertEquals(day(2026, 10, 12), stopIn(october, late, listOf(day(2026, 10, 3))), "the 3rd is not reached")
        assertEquals(day(2026, 10, 10), stopIn(october, late, listOf(day(2026, 10, 10))), "a Saturday walked to")
        val weekend = DayBounds(day(2026, 10, 3), day(2026, 10, 4)) { false }
        assertEquals(day(2026, 10, 3), stopIn(october, weekend, emptyList()), "a day reached, though none is taken")
        assertNull(stopIn(monthOf(day(2026, 11, 1)), weekend, emptyList()), "a month of no day")
    }

    @Test
    fun the_years_offered_are_the_calendar_s_or_a_century_either_side_of_today() {
        val today = day(2026, 10, 17)
        assertEquals(1926..2126, yearsOf(DayBounds(null, null, null), today, 2026))
        assertEquals(2020..2030, yearsOf(DayBounds(day(2020, 5, 1), day(2030, 1, 1), null), today, 2026))
        assertEquals(1926..2026, yearsOf(DayBounds(null, today, null), today, 2026))
        assertEquals(1850..2126, yearsOf(DayBounds(null, null, null), today, 1850), "the year on show among them")
        assertEquals(2026..2026, yearsOf(DayBounds(today, today.plusDays(30), null), today, 2026))
        val far = PantrixDate(Int.MAX_VALUE - 10, 1, 1)
        assertEquals(Int.MAX_VALUE - 110..Int.MAX_VALUE, yearsOf(DayBounds(null, null, null), far, far.year))
    }

    /** The first press starts the stretch; one on or after it ends it, one before it starts it there. */
    @Test
    fun two_presses_choose_a_stretch_and_one_before_starts_it_again() {
        val first = pressedInStretch(null, day(2026, 10, 12))
        assertEquals(day(2026, 10, 12), first.first)
        assertNull(first.chosen)
        val again = pressedInStretch(day(2026, 10, 12), day(2026, 10, 5))
        assertEquals(day(2026, 10, 5), again.first)
        assertNull(again.chosen)
        val ended = pressedInStretch(day(2026, 10, 12), day(2026, 10, 23))
        assertNull(ended.first)
        assertEquals(PantrixDateRange(day(2026, 10, 12), day(2026, 10, 23)), ended.chosen)
        val one = pressedInStretch(day(2026, 10, 12), day(2026, 10, 12))
        assertEquals(PantrixDateRange(day(2026, 10, 12), day(2026, 10, 12)), one.chosen)
    }

    /** A chosen day is marked; nothing runs under it, and nothing is said of a stretch. */
    @Test
    fun one_day_chosen_is_marked_alone() {
        val chosen = Chosen.day(day(2026, 10, 17))
        val marks = chosen.marksOf(day(2026, 10, 17), column = 5)
        assertTrue(marks.chosen)
        assertFalse(marks.banded || marks.before || marks.after || marks.preview)
        assertEquals(emptyList(), marks.places)
        assertFalse(chosen.marksOf(day(2026, 10, 18), column = 6).chosen)
        assertFalse(Chosen.day(null).marksOf(day(2026, 10, 17), 5).chosen)
    }

    /**
     * A stretch's ends are marked and said, the band runs under the days between and on to the next and the last
     * day in the same row, and stops at a row's ends and a month's.
     */
    @Test
    fun a_stretch_is_banded_and_said_day_by_day() {
        val stay = Chosen.stretch(PantrixDateRange(day(2026, 10, 30), day(2026, 11, 3)), first = null, pointed = null)
        val start = stay.marksOf(day(2026, 10, 30), column = 4)
        assertTrue(start.chosen && start.banded && start.after && !start.before)
        assertEquals(listOf(StretchPlace.Start), start.places)
        val lastOfMonth = stay.marksOf(day(2026, 10, 31), column = 5)
        assertTrue(lastOfMonth.banded && lastOfMonth.before && !lastOfMonth.after, "a month's last day")
        assertEquals(listOf(StretchPlace.Within), lastOfMonth.places)
        val firstOfMonth = stay.marksOf(day(2026, 11, 1), column = 6)
        assertTrue(firstOfMonth.banded && !firstOfMonth.before && !firstOfMonth.after, "a month's first, a row's last")
        val rowStart = stay.marksOf(day(2026, 11, 2), column = 0)
        assertTrue(rowStart.banded && !rowStart.before && rowStart.after)
        val end = stay.marksOf(day(2026, 11, 3), column = 1)
        assertTrue(end.chosen && end.before && !end.after)
        assertEquals(listOf(StretchPlace.End), end.places)
        val outside = stay.marksOf(day(2026, 11, 4), column = 2)
        assertFalse(outside.chosen || outside.banded)
        assertEquals(emptyList(), outside.places)
        assertFalse(start.preview || end.preview)
    }

    @Test
    fun a_stretch_of_one_day_is_its_first_and_its_last_with_no_band() {
        val one = Chosen.stretch(PantrixDateRange(day(2026, 10, 12), day(2026, 10, 12)), first = null, pointed = null)
        val marks = one.marksOf(day(2026, 10, 12), column = 0)
        assertTrue(marks.chosen)
        assertFalse(marks.banded || marks.before || marks.after)
        assertEquals(listOf(StretchPlace.Start, StretchPlace.End), marks.places)
    }

    /**
     * While the last day is chosen, the first is marked alone, and the band to the day under a pointer is the
     * lighter one; nothing is said of the band, as it is not chosen.
     */
    @Test
    fun a_stretch_being_chosen_is_banded_lightly_to_the_pointed_day() {
        val choosing = Chosen.stretch(
            selected = PantrixDateRange(day(2026, 9, 1), day(2026, 9, 3)),
            first = day(2026, 10, 12),
            pointed = day(2026, 10, 14)
        )
        val first = choosing.marksOf(day(2026, 10, 12), column = 0)
        assertTrue(first.chosen && first.banded && first.preview && first.after)
        assertEquals(listOf(StretchPlace.Start), first.places)
        val pointed = choosing.marksOf(day(2026, 10, 14), column = 2)
        assertTrue(pointed.banded && pointed.preview && pointed.before && !pointed.after && !pointed.chosen)
        assertEquals(emptyList(), pointed.places)
        val between = choosing.marksOf(day(2026, 10, 13), column = 1)
        assertEquals(emptyList(), between.places)
        assertFalse(choosing.marksOf(day(2026, 9, 2), column = 2).banded, "the chosen stretch is not drawn meanwhile")
        val before = Chosen.stretch(null, first = day(2026, 10, 12), pointed = day(2026, 10, 10))
        assertFalse(before.marksOf(day(2026, 10, 11), column = 6).banded, "no band to a day before the first")
        assertTrue(before.marksOf(day(2026, 10, 12), column = 0).chosen)
        val none = Chosen.stretch(null, first = null, pointed = day(2026, 10, 10))
        assertFalse(none.marksOf(day(2026, 10, 10), column = 5).chosen)
        assertEquals(emptyList(), none.marksOf(day(2026, 10, 10), column = 5).places)
    }

    @Test
    fun a_day_s_key_is_its_iso_day_with_underscores() {
        assertEquals("2026_10_17", keyOf(day(2026, 10, 17)))
        assertEquals("0099_01_05", keyOf(day(99, 1, 5)))
    }

    private fun walk(
        key: Key,
        from: PantrixDate,
        rtl: Boolean = false,
        shift: Boolean = false,
        first: Int = 1
    ): PantrixDate? = dayFor(key, shift, from, rtl, first)

    private fun day(
        year: Int,
        month: Int,
        day: Int
    ): PantrixDate = PantrixDate(year, month, day)
}
