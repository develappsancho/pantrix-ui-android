package com.pantrixui.android.components

import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.saveable.SaverScope
import com.pantrixui.android.components.date.common.TimeTextFieldState
import com.pantrixui.android.components.date.common.Typed
import com.pantrixui.android.components.date.common.digitsOfTime
import com.pantrixui.android.components.date.common.hourOfDay
import com.pantrixui.android.components.date.common.readTime
import com.pantrixui.android.components.date.common.readWrittenTime
import com.pantrixui.android.components.date.timepicker.TimeBounds
import com.pantrixui.android.components.date.timepicker.TimeColumns
import com.pantrixui.android.components.date.timepicker.TimePart
import com.pantrixui.android.components.date.timepicker.aroundIn
import com.pantrixui.android.foundation.date.PantrixTime
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** How a time field's digits read and are written, how a pasted time is read, and where its picker stands. */
@RunWith(RobolectricTestRunner::class)
class TimeFieldTextTest {
    /** Four digits are an hour and a minute: by 24 hours 00 to 23, by twelve 01 to 12 of the half of the day. */
    @Test
    fun four_digits_are_an_hour_and_a_minute() {
        assertEquals(Typed.Empty, readTime("", is24Hour = true, afterNoon = false, second = 0))
        assertEquals(Typed.Part, readTime("143", is24Hour = true, afterNoon = false, second = 0))
        assertEquals(Typed.Whole(PantrixTime(14, 30, 15)), readTime("1430", true, afterNoon = false, second = 15))
        assertEquals(Typed.Whole(PantrixTime(0, 0)), readTime("0000", is24Hour = true, afterNoon = false, second = 0))
        assertEquals(Typed.Whole(PantrixTime(23, 59)), readTime("2359", is24Hour = true, afterNoon = false, second = 0))
        assertEquals(Typed.NoSuch, readTime("2400", is24Hour = true, afterNoon = false, second = 0))
        assertEquals(Typed.NoSuch, readTime("1260", is24Hour = true, afterNoon = false, second = 0))
        assertEquals(Typed.Whole(PantrixTime(14, 30)), readTime("0230", is24Hour = false, afterNoon = true, second = 0))
        assertEquals(Typed.Whole(PantrixTime(0, 15)), readTime("1215", is24Hour = false, afterNoon = false, second = 0))
        assertEquals(Typed.Whole(PantrixTime(12, 15)), readTime("1215", is24Hour = false, afterNoon = true, second = 0))
        assertEquals(Typed.Whole(PantrixTime(1, 0)), readTime("0100", is24Hour = false, afterNoon = false, second = 0))
        assertEquals(Typed.NoSuch, readTime("0000", is24Hour = false, afterNoon = false, second = 0))
        assertEquals(Typed.NoSuch, readTime("1300", is24Hour = false, afterNoon = false, second = 0))
    }

    /** A time is written as its four digits, by a clock of twelve hours its first hour 12. */
    @Test
    fun a_time_is_written_as_four_digits() {
        assertEquals("0905", digitsOfTime(PantrixTime(9, 5), is24Hour = true))
        assertEquals("2359", digitsOfTime(PantrixTime(23, 59), is24Hour = true))
        assertEquals("0230", digitsOfTime(PantrixTime(14, 30), is24Hour = false))
        assertEquals("1200", digitsOfTime(PantrixTime(0, 0), is24Hour = false))
        assertEquals("1200", digitsOfTime(PantrixTime(12, 0), is24Hour = false))
        assertEquals("1159", digitsOfTime(PantrixTime(23, 59), is24Hour = false))
        assertEquals(0, hourOfDay(12, is24Hour = false, afterNoon = false))
        assertEquals(12, hourOfDay(12, is24Hour = false, afterNoon = true))
        assertEquals(23, hourOfDay(11, is24Hour = false, afterNoon = true))
        assertEquals(12, hourOfDay(12, is24Hour = true, afterNoon = false))
    }

    /**
     * A time written out is read as it is written: apart or together, its second let go, its half of the day in the
     * language's word or in English's, before or after it. Words of nothing else are not read.
     */
    @Test
    fun a_written_time_is_read_as_it_is_written() {
        val halves = listOf(listOf("ÖÖ", "AM", "A.M."), listOf("ÖS", "PM", "P.M."))
        val cases = mapOf(
            "14:30" to PantrixTime(14, 30),
            "14.30" to PantrixTime(14, 30),
            "9:05" to PantrixTime(9, 5),
            "1430" to PantrixTime(14, 30),
            "0:30" to PantrixTime(0, 30),
            "00:15" to PantrixTime(0, 15),
            "930" to PantrixTime(9, 30),
            "14:30:15" to PantrixTime(14, 30),
            " 14 : 30 " to PantrixTime(14, 30),
            "2:30 PM" to PantrixTime(14, 30),
            "2:30 pm" to PantrixTime(14, 30),
            "2:30 p.m." to PantrixTime(14, 30),
            "12:00 AM" to PantrixTime(0, 0),
            "12:00 PM" to PantrixTime(12, 0),
            "ÖS 2:30" to PantrixTime(14, 30),
            "2:30 ÖÖ" to PantrixTime(2, 30),
            "١٤:٣٠" to PantrixTime(14, 30),
            "24:00" to null,
            "14:60" to null,
            "13:00 PM" to null,
            "0:30 AM" to null,
            "14" to null,
            "12345" to null,
            "14:3" to null,
            "14:30:5" to null,
            "saat 14:30" to null,
            "14:30:15:01" to null,
            "" to null
        )
        cases.forEach { (text, time) -> assertEquals(time, readWrittenTime(text, halves)?.time, text) }
        assertEquals(true, readWrittenTime("2:30 PM", halves)?.saysItsHalf)
        assertEquals(false, readWrittenTime("14:30", halves)?.saysItsHalf)
    }

    /** A state keeps its half-typed digits, its half of the day and its time through a save; clearing empties it. */
    @Test
    fun a_state_keeps_its_digits_its_half_and_its_time_and_clears_them() {
        val state = TimeTextFieldState(PantrixTime(14, 30, 15))
        state.digits.setTextAndPlaceCursorAtEnd("023")
        state.afterNoon = true
        val saved = with(TimeTextFieldState.Saver) { SaverScope { true }.save(state) }
        val restored = TimeTextFieldState.Saver.restore(checkNotNull(saved))
        assertEquals("023", restored?.text.toString())
        assertEquals(true, restored?.afterNoon)
        assertEquals(PantrixTime(14, 30, 15), restored?.time)
        restored?.clear()
        assertEquals("", restored?.text.toString())
        assertEquals(null, restored?.time)
    }

    /** With nothing chosen, a picker's columns stand at the time it was given, its minute at or before it. */
    @Test
    fun a_picker_stands_around_its_time_while_nothing_is_chosen() {
        val around = PantrixTime(14, 37)
        val open = TimeBounds(null, null)
        val columns = TimeColumns(null, is24Hour = true, minuteStep = 15, bounds = open, around = around)
        assertEquals(14, columns.aroundIn(TimePart.Hour))
        assertEquals(30, columns.aroundIn(TimePart.Minute))
        val twelve = TimeColumns(null, is24Hour = false, minuteStep = 1, bounds = open, around = around)
        assertEquals(2, twelve.aroundIn(TimePart.Hour))
        assertEquals(37, twelve.aroundIn(TimePart.Minute))
        assertEquals(1, twelve.aroundIn(TimePart.Period))
        val early = TimeColumns(null, is24Hour = true, minuteStep = 15, bounds = open, around = PantrixTime(9, 0))
        assertEquals(0, early.aroundIn(TimePart.Minute))
        assertEquals(null, TimeColumns(null, is24Hour = true, minuteStep = 1, bounds = open).aroundIn(TimePart.Hour))
    }

    /** A time in an hour the picker takes no minute of is none to stand around; one in an hour it takes in part is. */
    @Test
    fun a_picker_stands_around_no_time_it_cannot_take() {
        val nine = TimeBounds(PantrixTime(9, 30), PantrixTime(17, 0))
        listOf(true, false).forEach { is24Hour ->
            val night = TimeColumns(null, is24Hour, minuteStep = 15, bounds = nine, around = PantrixTime(3, 40))
            night.parts.forEach { assertEquals(null, night.aroundIn(it), "$it at 03:40, $is24Hour") }
        }
        val early = TimeColumns(null, is24Hour = true, minuteStep = 15, bounds = nine, around = PantrixTime(9, 10))
        assertEquals(9, early.aroundIn(TimePart.Hour))
        assertEquals(0, early.aroundIn(TimePart.Minute))
    }
}
