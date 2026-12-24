package com.pantrixui.android.components

import androidx.compose.ui.graphics.Color
import com.pantrixui.android.components.date.datepicker.DatePickerPaint
import com.pantrixui.android.components.date.datepicker.DayInk
import com.pantrixui.android.components.date.datepicker.DayMarks
import com.pantrixui.android.components.date.datepicker.DayState
import com.pantrixui.android.components.date.datepicker.inkOf
import com.pantrixui.android.components.date.datepicker.yearInk
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Which of a calendar's colours each part of a day and of a year is drawn in, for every state they can be in: worked
 * out apart from any drawing, in colours that are each a role of their own.
 */
@RunWith(RobolectricTestRunner::class)
class DatePickerInkTest {
    private val paint = DatePickerPaint(
        content = Color(0xFF000001),
        weekday = Color(0xFF000002),
        selectedContainer = Color(0xFF000003),
        selectedContent = Color(0xFF000004),
        rangeContainer = Color(0xFF000005),
        rangeContent = Color(0xFF000006),
        today = Color(0xFF000007),
        hover = Color(0xFF000008),
        disabled = Color(0xFF000009)
    )
    private val off = Color(0xFF00000A)
    private val none = Color.Transparent

    @Test
    fun a_plain_day_is_written_in_the_content_colour_on_nothing() {
        assertEquals(ink(none, paint.content, none, paint.rangeContainer), day())
    }

    @Test
    fun a_chosen_day_is_filled_and_written_on_its_fill() {
        val chosen = day(marks(chosen = true))
        assertEquals(ink(paint.selectedContainer, paint.selectedContent, none, paint.rangeContainer), chosen)
        assertEquals(paint.selectedContainer, day(marks(chosen = true), state(hovered = true)).fill, "hover or not")
    }

    @Test
    fun the_day_under_a_pointer_is_marked_where_it_can_be_chosen() {
        assertEquals(paint.hover, day(state = state(hovered = true)).fill)
        assertEquals(none, day(state = state(hovered = true, choosable = false)).fill, "not where it cannot")
    }

    /** Today is ringed and written in its colour, unless it is chosen; on a chosen band it is written as the band. */
    @Test
    fun today_is_ringed_unless_it_is_chosen() {
        assertEquals(ink(none, paint.today, paint.today, paint.rangeContainer), day(state = state(today = true)))
        val chosen = day(marks(chosen = true), state(today = true))
        assertEquals(none, chosen.ring)
        assertEquals(paint.selectedContent, chosen.number)
        assertEquals(paint.rangeContent, day(marks(banded = true), state(today = true)).number, "on the band")
        assertEquals(paint.today, day(marks(banded = true, preview = true), state(today = true)).number)
        assertEquals(paint.today, day(state = state(today = true, choosable = false)).ring, "a day it does not take")
    }

    /** A day it does not take is written in the disabled colour, even on a band and even today. */
    @Test
    fun a_day_it_does_not_take_is_written_faintly() {
        assertEquals(paint.disabled, day(state = state(choosable = false)).number)
        assertEquals(paint.disabled, day(marks(banded = true), state(choosable = false)).number)
        assertEquals(paint.disabled, day(state = state(choosable = false, today = true)).number)
        assertEquals(paint.selectedContent, day(marks(chosen = true), state(choosable = false)).number, "but chosen")
    }

    @Test
    fun a_stretch_s_band_is_the_range_colour_and_lighter_while_it_is_chosen() {
        assertEquals(paint.rangeContent, day(marks(banded = true)).number)
        assertEquals(paint.content, day(marks(banded = true, preview = true)).number, "a preview is no choice")
        assertEquals(paint.rangeContainer, day(marks(banded = true)).band)
        assertEquals(paint.previewContainer, day(marks(banded = true, preview = true)).band)
    }

    /**
     * In a calendar that takes no choice everything is the disabled colour, and a chosen day the disabled fill: its
     * band is fainter, so that a range's two ends are told from the days between them.
     */
    @Test
    fun a_calendar_that_takes_no_choice_is_faint_throughout() {
        val disabled = state(enabled = false)
        assertEquals(
            ink(off, paint.disabled, none, off.copy(alpha = off.alpha / 2)),
            day(marks(chosen = true, banded = true), disabled)
        )
        assertEquals(paint.disabled, day(state = state(enabled = false, today = true)).ring)
        assertEquals(paint.disabled, day(state = state(enabled = false, today = true)).number)
        assertEquals(none, day(state = state(enabled = false, hovered = true, choosable = false)).fill)
    }

    @Test
    fun the_year_on_show_is_filled_and_this_year_ringed() {
        assertEquals(ink(none, paint.content, none, none), year(chosen = false, state()))
        assertEquals(ink(paint.selectedContainer, paint.selectedContent, none, none), year(chosen = true, state()))
        assertEquals(ink(none, paint.today, paint.today, none), year(chosen = false, state(today = true)))
        assertEquals(ink(paint.selectedContainer, paint.selectedContent, none, none), year(true, state(today = true)))
        assertEquals(paint.hover, year(chosen = false, state(hovered = true)).fill)
        assertEquals(paint.selectedContainer, year(chosen = true, state(hovered = true)).fill)
        assertEquals(ink(off, paint.disabled, none, none), year(chosen = true, state(enabled = false, today = true)))
        assertEquals(none, year(chosen = false, state(enabled = false, hovered = true)).fill)
    }

    private fun day(
        marks: DayMarks = marks(),
        state: DayState = state()
    ): DayInk = paint.inkOf(marks, state, disabledContainer = off)

    private fun year(
        chosen: Boolean,
        state: DayState
    ): DayInk = paint.yearInk(chosen, state, disabledContainer = off)

    private fun marks(
        chosen: Boolean = false,
        banded: Boolean = false,
        preview: Boolean = false
    ): DayMarks = DayMarks(chosen, banded, before = false, after = false, preview = preview, places = emptyList())

    private fun state(
        enabled: Boolean = true,
        choosable: Boolean = enabled,
        today: Boolean = false,
        hovered: Boolean = false
    ): DayState = DayState(enabled, choosable, today, hovered)

    private fun ink(
        fill: Color,
        number: Color,
        ring: Color,
        band: Color
    ): DayInk = DayInk(fill, number, ring, band)

    private fun assertEquals(
        expected: DayInk,
        actual: DayInk
    ) {
        assertEquals(
            listOf(expected.fill, expected.number, expected.ring, expected.band),
            listOf(actual.fill, actual.number, actual.ring, actual.band)
        )
    }
}
