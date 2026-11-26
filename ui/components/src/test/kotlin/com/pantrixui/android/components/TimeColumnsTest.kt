package com.pantrixui.android.components

import androidx.compose.ui.input.key.Key
import com.pantrixui.android.components.date.timepicker.TimeBounds
import com.pantrixui.android.components.date.timepicker.TimeColumns
import com.pantrixui.android.components.date.timepicker.TimePart
import com.pantrixui.android.components.date.timepicker.digitOf
import com.pantrixui.android.components.date.timepicker.keyOf
import com.pantrixui.android.components.date.timepicker.nameOf
import com.pantrixui.android.components.date.timepicker.saidIn
import com.pantrixui.android.components.date.timepicker.writtenIn
import com.pantrixui.android.foundation.date.PantrixTime
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * What a time picker's columns offer and what a press, a key or typed digits make of the chosen time: the hours of
 * either clock, the minutes a step apart, the times between two ends, and the other columns kept.
 */
@RunWith(RobolectricTestRunner::class)
class TimeColumnsTest {
    @Test
    fun the_columns_offer_the_hours_of_their_clock_and_the_minutes_a_step_apart() {
        val day = columns(null)
        assertEquals((0..23).toList(), day.hours)
        assertEquals((0..59).toList(), day.minutes)
        assertEquals(emptyList(), day.periods)
        assertEquals(listOf(TimePart.Hour, TimePart.Minute), day.parts)
        val twelve = columns(null, is24Hour = false, step = 15)
        assertEquals((0..11).toList(), twelve.hours)
        assertEquals(listOf(0, 15, 30, 45), twelve.minutes)
        assertEquals(listOf(0, 1), twelve.periods)
        assertEquals(TimePart.entries, twelve.parts)
        assertEquals(listOf(0, 7, 14, 21, 28, 35, 42, 49, 56), columns(null, step = 7).minutes)
        assertEquals(listOf(0), columns(null, step = 60).minutes)
        assertEquals(listOf(0, 45), columns(null, step = 45).minutes)
    }

    /** A chosen minute between the steps is offered all the same, in its place, and not twice where it is on one. */
    @Test
    fun a_chosen_minute_between_the_steps_is_offered_too() {
        assertEquals(listOf(0, 7, 15, 30, 45), columns(PantrixTime(9, 7), step = 15).minutes)
        assertEquals(listOf(0, 15, 30, 45), columns(PantrixTime(9, 30), step = 15).minutes)
    }

    @Test
    fun the_chosen_time_is_a_value_of_each_column() {
        val day = columns(PantrixTime(14, 5))
        assertEquals(listOf(14, 5), listOf(TimePart.Hour, TimePart.Minute).map(day::chosenIn))
        val twelve = columns(PantrixTime(14, 5), is24Hour = false)
        assertEquals(listOf(2, 5, 1), TimePart.entries.map(twelve::chosenIn))
        val halves = listOf(TimePart.Hour, TimePart.Period)
        assertEquals(listOf(0, 0), halves.map(columns(PantrixTime(0, 0), is24Hour = false)::chosenIn))
        assertEquals(listOf(0, 1), halves.map(columns(PantrixTime(12, 0), is24Hour = false)::chosenIn))
        assertNull(columns(null).chosenIn(TimePart.Hour))
        assertEquals((0..23).toList(), day.valuesOf(TimePart.Hour))
        assertEquals((0..59).toList(), day.valuesOf(TimePart.Minute))
    }

    /** A press keeps what the other columns show, and the chosen seconds. */
    @Test
    fun a_press_keeps_the_other_columns() {
        val chosen = columns(PantrixTime(8, 30, 15))
        assertEquals(PantrixTime(14, 30, 15), chosen.pressed(TimePart.Hour, 14))
        assertEquals(PantrixTime(8, 45, 15), chosen.pressed(TimePart.Minute, 45))
        val twelve = columns(PantrixTime(20, 30), is24Hour = false)
        assertEquals(PantrixTime(21, 30), twelve.pressed(TimePart.Hour, 9), "in the half on show")
        assertEquals(PantrixTime(12, 30), twelve.pressed(TimePart.Hour, 0), "twelve after noon is noon")
        assertEquals(PantrixTime(8, 30), twelve.pressed(TimePart.Period, 0))
        assertEquals(PantrixTime(20, 30), twelve.pressed(TimePart.Period, 1))
        assertEquals(PantrixTime(0, 5), columns(PantrixTime(12, 5), is24Hour = false).pressed(TimePart.Period, 0))
    }

    /** With nothing chosen, an hour is at its first minute, and a minute at the first hour, the picker takes. */
    @Test
    fun with_nothing_chosen_a_press_takes_the_first_it_can() {
        val any = columns(null)
        assertEquals(PantrixTime(14, 0), any.pressed(TimePart.Hour, 14))
        assertEquals(PantrixTime(0, 45), any.pressed(TimePart.Minute, 45))
        val working = columns(null, step = 15, min = PantrixTime(9, 20), max = PantrixTime(17, 0))
        assertEquals(PantrixTime(9, 30), working.pressed(TimePart.Hour, 9))
        assertEquals(PantrixTime(10, 0), working.pressed(TimePart.Hour, 10))
        assertEquals(PantrixTime(9, 30), working.pressed(TimePart.Minute, 30))
        assertEquals(PantrixTime(10, 15), working.pressed(TimePart.Minute, 15))
        val twelve = columns(null, is24Hour = false, min = PantrixTime(13, 0))
        assertEquals(PantrixTime(14, 0), twelve.pressed(TimePart.Hour, 2), "after noon where before it is not taken")
        assertEquals(PantrixTime(13, 0), twelve.pressed(TimePart.Period, 1))
        assertNull(twelve.pressed(TimePart.Period, 0))
        assertEquals(PantrixTime(3, 0), columns(null, is24Hour = false).pressed(TimePart.Hour, 3), "before noon")
        assertEquals(PantrixTime(12, 0), columns(null, is24Hour = false).pressed(TimePart.Period, 1), "noon")
    }

    /**
     * The ends are read by their hours and minutes: the times between them are taken, the ends among them; an hour
     * with a minute outside them is at its first minute inside them, and one none of whose minutes are cannot be
     * pressed.
     */
    @Test
    fun only_the_times_between_the_ends_are_taken() {
        val chosen = columns(PantrixTime(9, 30, 59), step = 15, min = PantrixTime(9, 15, 30), max = PantrixTime(17, 30))
        assertFalse(chosen.takes(TimePart.Hour, 8))
        assertTrue(chosen.takes(TimePart.Hour, 9) && chosen.takes(TimePart.Hour, 17))
        assertFalse(chosen.takes(TimePart.Hour, 18))
        assertFalse(chosen.takes(TimePart.Minute, 0), "09:00 is before 09:15")
        assertTrue(chosen.takes(TimePart.Minute, 15), "the end itself, its seconds not looked at")
        assertEquals(PantrixTime(17, 30, 59), chosen.pressed(TimePart.Hour, 17), "the minute kept")
        val late = columns(PantrixTime(16, 45), step = 15, min = PantrixTime(9, 15), max = PantrixTime(17, 30))
        assertEquals(PantrixTime(17, 0), late.pressed(TimePart.Hour, 17), "17:45 is not taken: the hour's first")
        assertEquals(PantrixTime(9, 45), late.pressed(TimePart.Hour, 9), "09:45 is taken: the minute kept")
        val early = columns(PantrixTime(16, 0), step = 15, min = PantrixTime(9, 15), max = PantrixTime(17, 30))
        assertEquals(PantrixTime(9, 15), early.pressed(TimePart.Hour, 9), "09:00 is not: the hour's first taken")
        val open = TimeBounds(null, null)
        assertTrue(open.takes(0, 0) && open.takes(23, 59))
        val morning = TimeBounds(null, PantrixTime(12, 0))
        assertTrue(morning.takes(0, 0) && morning.takes(12, 0) && !morning.takes(12, 1))
        val afternoon = TimeBounds(PantrixTime(12, 0), null)
        assertTrue(!afternoon.takes(11, 59) && afternoon.takes(12, 0) && afternoon.takes(23, 59))
        assertTrue(TimeBounds(PantrixTime(9, 0), PantrixTime(9, 0)).let { it.takes(9, 0) && !it.takes(9, 1) })
    }

    /** Where the last end comes before the first, the times run past midnight: a night's. */
    @Test
    fun ends_that_cross_midnight_take_a_night() {
        val night = TimeBounds(PantrixTime(22, 0), PantrixTime(6, 0))
        assertEquals(
            listOf(false, true, true, true, true, false, false),
            listOf(21 to 59, 22 to 0, 23 to 59, 0 to 0, 6 to 0, 6 to 1, 12 to 0).map { (h, m) -> night.takes(h, m) }
        )
        val columns = TimeColumns(null, is24Hour = true, minuteStep = 30, bounds = night)
        assertEquals(PantrixTime(22, 30), columns.pressed(TimePart.Minute, 30), "the night's first hour")
        assertNull(columns.pressed(TimePart.Hour, 12))
    }

    /**
     * By a clock of 24 hours a night's hours stand together: the column starts at the first end's hour, and the keys
     * walk its rows past midnight. A clock of twelve hours keeps its halves from 12, where the night is two of them.
     */
    @Test
    fun a_night_s_hours_stand_together_from_its_first() {
        val night = columns(PantrixTime(23, 0), min = PantrixTime(22, 30), max = PantrixTime(6, 0))
        assertEquals(listOf(22, 23, 0, 1, 2, 3, 4, 5, 6, 7), night.hours.take(10))
        assertEquals(21, night.hours.last())
        assertEquals(0, night.walked(TimePart.Hour, 23, Key.DirectionDown), "past midnight")
        assertEquals(23, night.walked(TimePart.Hour, 0, Key.DirectionUp), "back over it")
        val hours = { from: Int, key: Key -> night.walked(TimePart.Hour, from, key) }
        assertEquals(22 to 6, hours(2, Key.MoveHome) to hours(2, Key.MoveEnd))
        assertEquals(4, night.walked(TimePart.Hour, 22, Key.PageDown), "six rows on")
        assertEquals(6, night.walked(TimePart.Hour, 4, Key.PageDown), "and at the last it stays")
        assertEquals(22, night.walked(TimePart.Hour, 2, Key.PageUp))
        assertEquals((0..23).toList(), columns(null, min = PantrixTime(6, 0), max = PantrixTime(22, 0)).hours)
        assertEquals((0..23).toList(), columns(null, min = PantrixTime(22, 0)).hours, "a day with one end")
        val twelve = columns(null, is24Hour = false, min = PantrixTime(22, 0), max = PantrixTime(6, 0))
        assertEquals((0..11).toList(), twelve.hours)
    }

    /** The keys walk the values the picker takes, and stay at the column's ends. */
    @Test
    fun the_keys_walk_the_values_that_are_taken() {
        val chosen = columns(PantrixTime(10, 30), step = 15, min = PantrixTime(9, 0), max = PantrixTime(17, 30))
        assertEquals(11, chosen.walked(TimePart.Hour, 10, Key.DirectionDown))
        assertEquals(9, chosen.walked(TimePart.Hour, 10, Key.DirectionUp))
        assertEquals(9, chosen.walked(TimePart.Hour, 9, Key.DirectionUp), "at the first it stays")
        assertEquals(17, chosen.walked(TimePart.Hour, 17, Key.DirectionDown), "and at the last")
        val hours = { from: Int, key: Key -> chosen.walked(TimePart.Hour, from, key) }
        assertEquals(9 to 17, hours(12, Key.MoveHome) to hours(12, Key.MoveEnd))
        assertEquals(16 to 17, hours(10, Key.PageDown) to hours(12, Key.PageDown))
        assertEquals(9 to 10, hours(14, Key.PageUp) to hours(16, Key.PageUp))
        assertEquals(45, chosen.walked(TimePart.Minute, 30, Key.PageDown))
        assertEquals(45, chosen.walked(TimePart.Minute, 45, Key.PageDown))
        assertEquals(0, chosen.walked(TimePart.Minute, 15, Key.PageUp))
        assertEquals(15, chosen.walked(TimePart.Minute, 30, Key.PageUp))
        assertNull(chosen.walked(TimePart.Hour, 10, Key.Enter), "not a key that walks")
        val late = columns(PantrixTime(17, 15), step = 15, min = PantrixTime(9, 0), max = PantrixTime(17, 30))
        assertEquals(30, late.walked(TimePart.Minute, 15, Key.MoveEnd), "17:45 is not taken")
        assertEquals(30, late.walked(TimePart.Minute, 30, Key.DirectionDown))
        val none = columns(null)
        assertEquals(0, none.walked(TimePart.Hour, null, Key.DirectionDown), "with none chosen, the first")
        assertEquals(15, columns(PantrixTime(14, 0)).walked(TimePart.Hour, null, Key.DirectionDown), "from the chosen")
        val twelve = columns(PantrixTime(9, 0), is24Hour = false)
        assertEquals(1, twelve.walked(TimePart.Period, 0, Key.DirectionDown))
        assertEquals(0, twelve.walked(TimePart.Period, 1, Key.PageUp))
    }

    /** Typed digits name a value as the column writes it; the halves of the day are not typed. */
    @Test
    fun typed_digits_name_a_value() {
        val day = columns(PantrixTime(8, 0), step = 15)
        assertEquals(14, day.typed(TimePart.Hour, "14"))
        assertEquals(5, day.typed(TimePart.Hour, "05"))
        assertNull(day.typed(TimePart.Hour, "25"))
        assertEquals(30, day.typed(TimePart.Minute, "30"))
        assertNull(day.typed(TimePart.Minute, "3"), "not a step")
        assertNull(day.typed(TimePart.Minute, ""))
        val twelve = columns(PantrixTime(20, 0), is24Hour = false)
        assertEquals(0, twelve.typed(TimePart.Hour, "12"), "the hour written 12")
        assertEquals(9, twelve.typed(TimePart.Hour, "9"))
        assertEquals(1, twelve.typed(TimePart.Hour, "1"))
        assertNull(twelve.typed(TimePart.Hour, "0"))
        assertNull(twelve.typed(TimePart.Hour, "13"))
        assertNull(twelve.typed(TimePart.Period, "1"))
        val working = columns(PantrixTime(10, 0), min = PantrixTime(9, 0), max = PantrixTime(17, 0))
        assertNull(working.typed(TimePart.Hour, "8"), "an hour it does not take")
        val keys = listOf(Key.Zero, Key.NumPad5, Key.Nine, Key.One, Key.NumPad4, Key.A)
        assertEquals(listOf('0', '5', '9', '1', '4', null), keys.map(::digitOf))
    }

    /** How the values are written in their columns and told to a screen reader, and what the columns are called. */
    @Test
    fun a_value_is_written_as_its_column_writes_it() {
        val english = PantrixStrings.English
        val written = { part: TimePart, value: Int, day: Boolean -> english.writtenIn(part, value, day) }
        assertEquals("09" to "05", written(TimePart.Hour, 9, true) to written(TimePart.Minute, 5, true))
        assertEquals("12" to "9", written(TimePart.Hour, 0, false) to written(TimePart.Hour, 9, false))
        assertEquals("AM" to "PM", written(TimePart.Period, 0, false) to written(TimePart.Period, 1, false))
        val said = { part: TimePart, value: Int, day: Boolean -> english.saidIn(part, value, day) }
        assertEquals("9" to "5", said(TimePart.Hour, 9, true) to said(TimePart.Minute, 5, true))
        assertEquals("12" to "0", said(TimePart.Hour, 0, false) to said(TimePart.Hour, 0, true))
        assertEquals("PM", said(TimePart.Period, 1, false))
        val arabic = PantrixStrings.Arabic
        assertEquals("٠٩", arabic.writtenIn(TimePart.Hour, 9, true))
        assertEquals("م", arabic.writtenIn(TimePart.Period, 1, false))
        assertEquals(listOf("Saat", "Dakika", "ÖÖ/ÖS"), TimePart.entries.map(PantrixStrings.Turkish::nameOf))
        val keys = listOf(TimePart.Hour to 14, TimePart.Minute to 5, TimePart.Period to 0, TimePart.Period to 1)
        assertEquals(listOf("14", "5", "am", "pm"), keys.map { (part, value) -> keyOf(part, value) })
    }

    private fun columns(
        selected: PantrixTime?,
        is24Hour: Boolean = true,
        step: Int = 1,
        min: PantrixTime? = null,
        max: PantrixTime? = null
    ): TimeColumns = TimeColumns(selected, is24Hour, step, TimeBounds(min, max))
}
