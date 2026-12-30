package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsConfiguration
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.date.datepicker.CalendarWalk
import com.pantrixui.android.components.date.datepicker.PantrixDatePicker
import com.pantrixui.android.components.date.datepicker.monthOf
import com.pantrixui.android.components.overlay.popover.PantrixPopover
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.PantrixDateRange
import com.pantrixui.android.foundation.diagnostics.PantrixFindings
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.RecordingHaptics
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A calendar: the month it shows and turns, the days it hands over and those it does not take, the stretch two
 * presses choose, its years, its one stop for Tab and the keys that walk it, and what a screen reader hears of it.
 * Today is the 17th of October 2026, a Saturday, in every test.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the calendar: its month, its days, its stretch, its years and its keys.
class DatePickerTest {
    private var chosen: PantrixDate? = null
    private var stretch: PantrixDateRange? = null
    private val analytics = RecordingAnalytics()
    private val haptics = RecordingHaptics()

    @Composable
    @SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
    private fun Calendar(
        selected: PantrixDate? = null,
        minDate: PantrixDate? = null,
        maxDate: PantrixDate? = null,
        isDateEnabled: ((PantrixDate) -> Boolean)? = null,
        firstDayOfWeek: Int? = null,
        enabled: Boolean = true,
        modifier: Modifier = Modifier
    ) {
        PantrixDatePicker(
            selected = selected,
            onSelect = { chosen = it },
            modifier = modifier,
            minDate = minDate,
            maxDate = maxDate,
            isDateEnabled = isDateEnabled,
            firstDayOfWeek = firstDayOfWeek,
            enabled = enabled,
            today = TODAY,
            tagKey = KEY
        )
    }

    @Composable
    private fun Stretch(
        selected: PantrixDateRange? = null,
        isDateEnabled: ((PantrixDate) -> Boolean)? = null
    ) {
        PantrixDatePicker(
            selectedRange = selected,
            onRangeSelect = { stretch = it },
            isDateEnabled = isDateEnabled,
            today = TODAY,
            tagKey = KEY
        )
    }

    private fun ComposeUiTest.show(
        keyboard: Boolean = false,
        locale: PantrixLocale = PantrixLocale.English,
        content: @Composable () -> Unit
    ) {
        showIn(keyboard) {
            TestTheme(
                locale = locale,
                analytics = analytics,
                haptics = haptics,
                content = content
            )
        }
    }

    @Test
    fun a_calendar_shows_the_chosen_day_s_month() = runComposeUiTest {
        show { Calendar(selected = PantrixDate(2026, 3, 5)) }
        assertEquals("March 2026", titleWords())
        onNodeWithTag(day(2026, 3, 5)).assertIsSelected()
        onNodeWithTag(day(2026, 3, 6)).assertIsNotSelected()
        assertEquals(0, count(day(2026, 10, 17)), "today's month is not on show")
        assertEquals(31, (1..31).count { count(day(2026, 3, it)) == 1 })
    }

    /**
     * Given nothing but the choice, a calendar takes a choice, starts its weeks on the language's day and marks the
     * device's today, in either of its two forms.
     */
    @Test
    fun a_calendar_given_nothing_else_takes_a_choice_and_marks_the_device_s_today() = runComposeUiTest {
        val today = PantrixDate.today()
        setContent {
            TestTheme {
                Column {
                    PantrixDatePicker(selected = null, onSelect = { chosen = it }, tagKey = KEY)
                    PantrixDatePicker(selectedRange = null, onRangeSelect = { stretch = it }, tagKey = "stay")
                }
            }
        }
        val day = "$ROOT.Day_${today.toString().replace('-', '_')}"
        val stay = "DatePicker_stay.Day_${today.toString().replace('-', '_')}"
        // Midnight may pass between the two readings of today: then the test says nothing.
        if (PantrixDate.today() != today) return@runComposeUiTest
        onNodeWithTag(day).assertIsEnabled()
        onNodeWithTag(stay).assertIsEnabled()
        assertEquals("Today", stateOf(day))
        assertEquals("Today", stateOf(stay))
        onNodeWithTag(day).performClick()
        onNodeWithTag(stay).performClick()
        onNodeWithTag(stay).performClick()
        waitForIdle()
        assertEquals(today, chosen)
        assertEquals(PantrixDateRange(today, today), stretch)
    }

    /** With nothing chosen, today's month; today is said to be so. */
    @Test
    fun with_nothing_chosen_it_shows_today_s_month() = runComposeUiTest {
        show { Calendar() }
        assertEquals("October 2026", titleWords())
        assertEquals("Today", configOf(day(2026, 10, 17))[SemanticsProperties.StateDescription])
        assertNull(configOf(day(2026, 10, 16)).getOrNull(SemanticsProperties.StateDescription))
    }

    @Test
    fun a_press_hands_the_day_over_and_is_felt_and_reported() = runComposeUiTest {
        show { Calendar() }
        onNodeWithTag(day(2026, 10, 20)).performClick()
        waitForIdle()
        assertEquals(PantrixDate(2026, 10, 20), chosen)
        assertEquals(listOf(HapticType.Selection), haptics.played)
        val select = PantrixUiEvent("DatePicker", "select", ROOT, null, mapOf("part" to "day"))
        assertEquals(listOf(select), analytics.events)
    }

    /**
     * The days before the first, after the last and those left out are drawn and walked over, and cannot be pressed:
     * a screen reader is told so, and a press does nothing.
     */
    @Test
    fun the_days_it_does_not_take_cannot_be_pressed() = runComposeUiTest {
        show {
            Calendar(
                minDate = PantrixDate(2026, 10, 10),
                maxDate = PantrixDate(2026, 10, 25),
                isDateEnabled = { it.dayOfWeek <= 5 }
            )
        }
        listOf(5, 9, 17, 18, 26, 30).forEach { onNodeWithTag(day(2026, 10, it)).assertIsNotEnabled() }
        listOf(12, 16, 20, 23).forEach { onNodeWithTag(day(2026, 10, it)).assertIsEnabled() }
        onNodeWithTag(day(2026, 10, 17)).performClick()
        onNodeWithTag(day(2026, 10, 9)).performClick()
        waitForIdle()
        assertNull(chosen)
        assertEquals(emptyList(), analytics.events)
    }

    /** The arrows turn a month back and on, and stop at the calendar's first and last; each month is told. */
    @Test
    fun the_arrows_turn_the_month_and_stop_at_its_ends() = runComposeUiTest {
        show { Calendar(minDate = PantrixDate(2026, 9, 3), maxDate = PantrixDate(2026, 11, 20)) }
        onNodeWithTag(PREVIOUS).performClick()
        waitForIdle()
        assertEquals("September 2026", titleWords())
        assertEquals("September 2026", saidPolitely())
        onNodeWithTag(PREVIOUS).assertIsNotEnabled()
        onNodeWithTag(NEXT).performClick()
        onNodeWithTag(NEXT).performClick()
        waitForIdle()
        assertEquals("November 2026", titleWords())
        assertEquals("November 2026", saidPolitely())
        onNodeWithTag(NEXT).assertIsNotEnabled()
        onNodeWithTag(PREVIOUS).assertIsEnabled()
        val presses = analytics.eventsOf("IconButton")
        assertEquals(listOf(PREVIOUS, NEXT, NEXT), presses.map { it.testTag }, "the arrows report themselves")
    }

    /** With no ends, the arrows turn one month at a time either way, and say each month they turn to. */
    @Test
    fun the_arrows_turn_one_month_at_a_time() = runComposeUiTest {
        show { Calendar() }
        onNodeWithTag(PREVIOUS).performClick()
        waitForIdle()
        assertEquals("September 2026", titleWords())
        assertEquals("September 2026", saidPolitely())
        onNodeWithTag(NEXT).performClick()
        onNodeWithTag(NEXT).performClick()
        waitForIdle()
        assertEquals("November 2026", titleWords())
        assertEquals("November 2026", saidPolitely())
        onNodeWithTag(PREVIOUS).performClick()
        waitForIdle()
        assertEquals("October 2026", titleWords())
        assertEquals("October 2026", saidPolitely())
    }

    /**
     * The title stands between the arrows in a row a day's room tall, the arrows at the calendar's two sides and in
     * the middle of the row's height.
     */
    @Test
    fun the_title_row_is_a_day_tall_with_the_arrows_at_its_sides() = runComposeUiTest {
        show { Calendar() }
        val calendar = onNodeWithTag(ROOT).getUnclippedBoundsInRoot()
        val previous = onNodeWithTag(PREVIOUS).getUnclippedBoundsInRoot()
        val next = onNodeWithTag(NEXT).getUnclippedBoundsInRoot()
        val title = onNodeWithTag(TITLE).getUnclippedBoundsInRoot()
        // The room around the month is 12dp and a day's room 48dp; an arrow of 32 keeps Android's touch target of 48
        // around it, 8 either side.
        assertEquals(calendar.left + 12.dp + 8.dp, previous.left)
        assertEquals(calendar.right - 12.dp - 8.dp, next.right)
        val middle = calendar.top + 12.dp + 24.dp
        assertEquals(middle, (previous.top + previous.bottom) / 2)
        assertEquals(middle, (next.top + next.bottom) / 2)
        assertEquals(middle, (title.top + title.bottom) / 2)
        assertEquals(48.dp, title.height)
        assertTrue(title.left > previous.right && title.right < next.left, "between the arrows")
        // Under the title the gap, 4dp, and the days of the week, three quarters of a day's room: then the weeks.
        val first = onNodeWithTag(day(2026, 10, 1)).getUnclippedBoundsInRoot()
        assertEquals(calendar.top + 12.dp + 48.dp + 4.dp + 36.dp, first.top)
        assertEquals(true, configOf(ROOT)[SemanticsProperties.IsTraversalGroup], "read as one group")
    }

    /** In a calendar narrower than seven days of 48dp the days get smaller, and the arrows keep a finger's 48dp. */
    @Test
    fun the_arrows_of_a_narrow_calendar_keep_their_touch_target() = runComposeUiTest {
        val findings = PantrixFindings()
        var asked by mutableStateOf(false)
        setContent {
            TestTheme(diagnostics = findings) {
                val height = if (asked) Modifier.height(IntrinsicSize.Max) else Modifier
                Box(Modifier.testTag("room").width(300.dp).then(height)) { Calendar() }
            }
        }
        waitForIdle()
        advanceTimeBy(1_000)
        val day = onNodeWithTag(day(2026, 10, 1)).getUnclippedBoundsInRoot()
        assertTrue(day.height < 40.dp, "a day is ${day.height} tall")
        val title = onNodeWithTag(TITLE).getUnclippedBoundsInRoot()
        assertEquals(48.dp, title.height)
        assertEquals(emptyList(), findings.all.map { it.toString() })
        // What asks the calendar how tall it is before it is laid out is told as much.
        val tall = onNodeWithTag("room").getUnclippedBoundsInRoot().height
        asked = true
        waitForIdle()
        assertEquals(tall, onNodeWithTag("room").getUnclippedBoundsInRoot().height, "as tall as it says it is")
    }

    /**
     * An arrow that cannot be pressed any more leaves the focus to the days: the first month's back arrow as the last
     * month's forward one.
     */
    @Test
    fun the_first_month_s_arrow_leaves_the_focus_to_its_days() = runComposeUiTest {
        show(keyboard = true) { Calendar(minDate = PantrixDate(2026, 9, 1)) }
        onNodeWithTag(PREVIOUS).requestFocus()
        onNodeWithTag(PREVIOUS).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertEquals("September 2026", titleWords())
        onNodeWithTag(day(2026, 9, 1)).assertIsFocused()
    }

    /** A calendar takes no focus by itself: an arrow that cannot be pressed from the start sends none to the days. */
    @Test
    fun a_calendar_takes_no_focus_by_itself() = runComposeUiTest {
        show(keyboard = true) {
            Calendar(minDate = PantrixDate(2026, 10, 1), maxDate = PantrixDate(2026, 10, 31))
        }
        waitForIdle()
        onNodeWithTag(PREVIOUS).assertIsNotEnabled()
        onNodeWithTag(NEXT).assertIsNotEnabled()
        onNodeWithTag(day(2026, 10, 17)).assertIsNotFocused()
    }

    /** What the calendar keeps outlives a screen built again: the month on show, the years, a stretch's first day. */
    @Test
    fun what_a_calendar_keeps_is_saved_and_restored() {
        val walk = CalendarWalk(shown = monthOf(PantrixDate(2027, 3, 1)), years = true, first = PantrixDate(2027, 3, 9))
        val saved = with(CalendarWalk.Saver) { SaverScope { true }.save(walk) }
        val back = CalendarWalk.Saver.restore(assertNotNull(saved))
        assertEquals(walk.shown, back?.shown)
        assertEquals(true, back?.years)
        assertEquals(PantrixDate(2027, 3, 9), back?.first)
        val none = CalendarWalk(shown = 5L, years = false, first = null)
        val kept = with(CalendarWalk.Saver) { SaverScope { true }.save(none) }
        val again = CalendarWalk.Saver.restore(assertNotNull(kept))
        assertEquals(listOf<Any?>(5L, false, null), listOf(again?.shown, again?.years, again?.first))
    }

    /** Nothing is told of the month a calendar starts on: only a month turned to. */
    @Test
    fun the_month_a_calendar_starts_on_is_not_told() = runComposeUiTest {
        show { Calendar() }
        assertNull(saidPolitely())
    }

    @Test
    fun a_day_the_caller_chooses_brings_its_month() = runComposeUiTest {
        var selected by mutableStateOf<PantrixDate?>(PantrixDate(2026, 10, 3))
        show { Calendar(selected = selected) }
        onNodeWithTag(NEXT).performClick()
        waitForIdle()
        assertEquals("November 2026", titleWords())
        selected = PantrixDate(2027, 1, 15)
        waitForIdle()
        assertEquals("January 2027", titleWords())
        onNodeWithTag(day(2027, 1, 15)).assertIsSelected()
        // One on show stays where it is.
        onNodeWithTag(NEXT).performClick()
        waitForIdle()
        selected = PantrixDate(2027, 2, 20)
        waitForIdle()
        assertEquals("February 2027", titleWords())
    }

    /** A calendar that begins past its last day starts on its last month. */
    @Test
    fun a_calendar_starts_within_its_days() = runComposeUiTest {
        show { Calendar(maxDate = PantrixDate(2026, 6, 30)) }
        assertEquals("June 2026", titleWords())
    }

    /**
     * The title shows the years in place of the days, and the arrows go; a year chosen turns the calendar to the
     * same month of it and shows the days again.
     */
    @Test
    fun the_title_shows_the_years_and_a_year_turns_to_its_month() = runComposeUiTest {
        show { Calendar() }
        onNodeWithTag(TITLE).performClick()
        waitForIdle()
        assertEquals(listOf(PantrixUiEvent("DatePicker", "years", ROOT, null)), analytics.events)
        onNodeWithTag(year(2026)).assertIsSelected()
        assertEquals(48.dp, onNodeWithTag(year(2026)).getUnclippedBoundsInRoot().height, "a day's room tall")
        assertEquals(0, count(day(2026, 10, 17)), "the days are gone")
        assertEquals(0, count(PREVIOUS), "the arrows are hidden from a screen reader too")
        assertEquals(0, count(NEXT))
        onNodeWithTag(year(2027)).performClick()
        waitForIdle()
        assertEquals("October 2027", titleWords())
        assertEquals(1, count(day(2027, 10, 1)))
        assertEquals(0, count(year(2027)))
        assertEquals(1, count(NEXT))
    }

    /** A year is offered from a century before today to a century after, or the calendar's own. */
    @Test
    fun the_years_are_a_century_either_side_or_the_calendar_s() = runComposeUiTest {
        show { Calendar(minDate = PantrixDate(2024, 5, 1), maxDate = PantrixDate(2028, 3, 1)) }
        onNodeWithTag(TITLE).performClick()
        waitForIdle()
        assertEquals(listOf(1, 1, 1, 1, 1), (2024..2028).map { count(year(it)) })
        assertEquals(0, count(year(2023)) + count(year(2029)))
        onNodeWithTag(year(2028)).performClick()
        waitForIdle()
        assertEquals("March 2028", titleWords(), "the nearest month the calendar takes")
    }

    /** A calendar of the days of one year has no years to show: its title is words alone. */
    @Test
    fun a_calendar_of_one_year_has_no_years_to_show() = runComposeUiTest {
        show { Calendar(minDate = PantrixDate(2026, 10, 1), maxDate = PantrixDate(2026, 12, 31)) }
        onNodeWithTag(TITLE).assertHasNoClickAction()
        assertEquals(null, configOf(TITLE).getOrNull(SemanticsActions.Expand))
    }

    /**
     * The title says whether the years are on show by the act it is offered, the one that changes it, and never both:
     * TalkBack reads that as the state, in its own language, and the title has no words of its own for it.
     */
    @Test
    fun the_title_says_whether_the_years_are_on_show() = runComposeUiTest {
        show { Calendar() }
        assertNull(configOf(TITLE).getOrNull(SemanticsProperties.StateDescription))
        assertTrue(SemanticsActions.Expand in configOf(TITLE))
        assertTrue(SemanticsActions.Collapse !in configOf(TITLE))
        onNodeWithTag(TITLE).performClick()
        waitForIdle()
        assertNull(configOf(TITLE).getOrNull(SemanticsProperties.StateDescription))
        assertTrue(SemanticsActions.Collapse in configOf(TITLE))
        assertTrue(SemanticsActions.Expand !in configOf(TITLE))
    }

    /** Two presses choose a stretch; one before the first starts it again; the stretch is handed over once. */
    @Test
    fun two_presses_choose_a_stretch() = runComposeUiTest {
        show { Stretch() }
        onNodeWithTag(day(2026, 10, 12)).performClick()
        waitForIdle()
        assertNull(stretch)
        assertEquals("Range start", stateOf(day(2026, 10, 12)))
        onNodeWithTag(day(2026, 10, 12)).assertIsSelected()
        onNodeWithTag(day(2026, 10, 8)).performClick()
        waitForIdle()
        assertNull(stretch, "a day before the first starts the stretch there")
        onNodeWithTag(day(2026, 10, 12)).assertIsNotSelected()
        onNodeWithTag(day(2026, 10, 23)).performClick()
        waitForIdle()
        assertEquals(PantrixDateRange(PantrixDate(2026, 10, 8), PantrixDate(2026, 10, 23)), stretch)
        assertEquals(listOf("start", "start", "end"), analytics.events.map { it.props["part"] })
    }

    /** A stretch can run over days it does not take; its ends cannot be such a day. */
    @Test
    fun a_stretch_runs_over_days_it_does_not_take() = runComposeUiTest {
        show { Stretch(isDateEnabled = { it.dayOfWeek <= 5 }) }
        onNodeWithTag(day(2026, 10, 16)).performClick()
        onNodeWithTag(day(2026, 10, 17)).performClick()
        waitForIdle()
        assertNull(stretch, "a Saturday is no end")
        onNodeWithTag(day(2026, 10, 19)).performClick()
        waitForIdle()
        assertEquals(PantrixDateRange(PantrixDate(2026, 10, 16), PantrixDate(2026, 10, 19)), stretch)
    }

    /** Pressing the first day again is a stretch of one day. */
    @Test
    fun the_first_day_pressed_again_is_a_stretch_of_one_day() = runComposeUiTest {
        show { Stretch() }
        onNodeWithTag(day(2026, 10, 12)).performClick()
        onNodeWithTag(day(2026, 10, 12)).performClick()
        waitForIdle()
        assertEquals(PantrixDateRange(PantrixDate(2026, 10, 12), PantrixDate(2026, 10, 12)), stretch)
    }

    /** A chosen stretch's ends are chosen and said to be its ends, the days between said to be in it. */
    @Test
    fun a_chosen_stretch_is_said_day_by_day() = runComposeUiTest {
        show { Stretch(selected = PantrixDateRange(PantrixDate(2026, 10, 15), PantrixDate(2026, 10, 18))) }
        onNodeWithTag(day(2026, 10, 15)).assertIsSelected()
        onNodeWithTag(day(2026, 10, 16)).assertIsNotSelected()
        onNodeWithTag(day(2026, 10, 18)).assertIsSelected()
        assertEquals("Range start", stateOf(day(2026, 10, 15)))
        assertEquals("In range", stateOf(day(2026, 10, 16)))
        assertEquals("In range, Today", stateOf(day(2026, 10, 17)))
        assertEquals("Range end", stateOf(day(2026, 10, 18)))
        assertNull(stateOf(day(2026, 10, 19)))
    }

    /** A day is heard in full, with the day of the week, in the theme's language. */
    @Test
    fun a_day_is_said_in_full() = runComposeUiTest {
        show(locale = PantrixLocale.Turkish) { Calendar() }
        val said = configOf(day(2026, 10, 17))[SemanticsProperties.ContentDescription]
        assertEquals(listOf("17 Ekim 2026 Cumartesi"), said)
        assertEquals("Bugün", stateOf(day(2026, 10, 17)))
        assertEquals("Ekim 2026", titleWords())
        val numbers = onAllNodesWithText("17", useUnmergedTree = true).fetchSemanticsNodes()
        assertEquals(0, numbers.size, "a day's number is not said beside its name")
        val heads = onAllNodesWithText("Ct", useUnmergedTree = true).fetchSemanticsNodes()
        assertEquals(0, heads.size, "the heads over the columns are for the eye")
    }

    /** A screen reader is told the month's grid: six weeks of seven days, and where each day is in it. */
    @Test
    fun a_screen_reader_is_told_the_grid() = runComposeUiTest {
        show { Calendar() }
        val grid = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.CollectionInfo)).fetchSemanticsNodes()
        val told = grid.map { it.config[SemanticsProperties.CollectionInfo] }
        assertEquals(listOf(6 to 7), told.map { it.rowCount to it.columnCount })
        val place = configOf(day(2026, 10, 17))[SemanticsProperties.CollectionItemInfo]
        // From Sunday, the 1st of October 2026 is a Thursday: the 17th is in the third week's last place.
        assertEquals(listOf(2, 1, 6, 1), listOf(place.rowIndex, place.rowSpan, place.columnIndex, place.columnSpan))
        assertEquals(Role.Button, configOf(day(2026, 10, 17))[SemanticsProperties.Role], "a day is a button")
    }

    /** Weeks start on the language's day, Sunday in English and Monday in Turkish, or on the one given. */
    @Test
    fun the_week_starts_on_the_language_s_day_or_the_one_given() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)
        var first by mutableStateOf<Int?>(null)
        setContent { TestTheme(locale = locale) { Calendar(firstDayOfWeek = first) } }
        assertEquals(0, columnOf(day(2026, 10, 4)), "a Sunday first in English")
        locale = PantrixLocale.Turkish
        waitForIdle()
        assertEquals(6, columnOf(day(2026, 10, 4)), "a Sunday last in Turkish")
        assertEquals(0, columnOf(day(2026, 10, 5)))
        first = 3
        waitForIdle()
        assertEquals(0, columnOf(day(2026, 10, 7)), "a Wednesday first where it is asked for")
    }

    @Test
    fun a_week_that_starts_before_monday_is_refused() = runComposeUiTest {
        val refused = assertFailsWith<IllegalArgumentException> {
            setContent { TestTheme { Calendar(firstDayOfWeek = 0) } }
        }
        assertTrue("0" in refused.message.orEmpty(), "the refusal names the day: ${refused.message}")
    }

    @Test
    fun a_week_that_starts_after_sunday_is_refused() = runComposeUiTest {
        val refused = assertFailsWith<IllegalArgumentException> {
            setContent { TestTheme { Calendar(firstDayOfWeek = 8) } }
        }
        assertTrue("8" in refused.message.orEmpty(), "the refusal names the day: ${refused.message}")
    }

    @Test
    fun a_last_day_before_the_first_is_refused() = runComposeUiTest {
        assertFailsWith<IllegalArgumentException> {
            setContent {
                TestTheme { Calendar(minDate = PantrixDate(2026, 10, 2), maxDate = PantrixDate(2026, 10, 1)) }
            }
        }
    }

    /** A calendar that takes no choice takes no press and no focus: its days, its arrows and its title. */
    @Test
    fun a_calendar_that_takes_no_choice_takes_no_press() = runComposeUiTest {
        show { Calendar(selected = PantrixDate(2026, 10, 5), enabled = false) }
        listOf(day(2026, 10, 5), day(2026, 10, 20), PREVIOUS, NEXT, TITLE).forEach {
            onNodeWithTag(it).assertIsNotEnabled()
        }
        onNodeWithTag(day(2026, 10, 20)).performClick()
        waitForIdle()
        assertNull(chosen)
    }

    /** Seven days' rooms and the room around them on a phone, 360dp, and narrower where the room is narrower. */
    @Test
    fun a_calendar_is_seven_days_wide_and_narrower_where_it_must_be() = runComposeUiTest {
        var room by mutableStateOf(500.dp)
        setContent { TestTheme { Box(Modifier.width(room)) { Calendar() } } }
        assertEquals(360.dp, onNodeWithTag(ROOT).getUnclippedBoundsInRoot().width)
        assertEquals(48.dp, onNodeWithTag(day(2026, 10, 14)).getUnclippedBoundsInRoot().width)
        room = 300.dp
        waitForIdle()
        assertEquals(300.dp, onNodeWithTag(ROOT).getUnclippedBoundsInRoot().width)
        val narrower = onNodeWithTag(day(2026, 10, 14)).getUnclippedBoundsInRoot()
        assertTrue(narrower.width < 40.dp && narrower.width > 38.dp, "a seventh of 276dp: ${narrower.width}")
        assertEquals(narrower.width.value, narrower.height.value, 0.6f, "a day's room is square")
    }

    /** A dialog that asks how wide the calendar would be is answered, the years on show or not. */
    @Test
    fun a_calendar_tells_how_wide_it_would_be() = runComposeUiTest {
        setContent { TestTheme { Column(Modifier.width(IntrinsicSize.Max)) { Calendar() } } }
        assertEquals(360.dp, onNodeWithTag(ROOT).getUnclippedBoundsInRoot().width)
        onNodeWithTag(TITLE).performClick()
        waitForIdle()
        assertEquals(360.dp, onNodeWithTag(ROOT).getUnclippedBoundsInRoot().width)
        assertEquals(1, count(year(2026)))
    }

    /** The calendar is one stop for Tab, on the chosen day; the arrows and the title are stops of their own. */
    @Test
    fun the_calendar_is_one_tab_stop() = runComposeUiTest {
        show(keyboard = true) {
            Column {
                Calendar(selected = PantrixDate(2026, 10, 9))
                Box(Modifier.size(10.dp).testTag(AFTER).focusable())
            }
        }
        onNodeWithTag(PREVIOUS).requestFocus()
        tab(from = PREVIOUS)
        onNodeWithTag(TITLE).assertIsFocused()
        tab(from = TITLE)
        onNodeWithTag(NEXT).assertIsFocused()
        tab(from = NEXT)
        onNodeWithTag(day(2026, 10, 9)).assertIsFocused()
        tab(from = day(2026, 10, 9))
        onNodeWithTag(AFTER).assertIsFocused()
        onNodeWithTag(AFTER).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        waitForIdle()
        onNodeWithTag(day(2026, 10, 9)).assertIsFocused()
    }

    /** Without a choice Tab stops on today, and where today is not on show on the month's first day it takes. */
    @Test
    fun tab_stops_on_today_or_the_first_day() = runComposeUiTest {
        show(keyboard = true) { Calendar(isDateEnabled = { it.dayOfWeek <= 5 }) }
        onNodeWithTag(NEXT).requestFocus()
        tab(from = NEXT)
        onNodeWithTag(day(2026, 10, 17)).assertIsFocused()
        onNodeWithTag(NEXT).performClick()
        onNodeWithTag(NEXT).requestFocus()
        tab(from = NEXT)
        // November 2026 starts on a Sunday, which is not taken.
        onNodeWithTag(day(2026, 11, 2)).assertIsFocused()
    }

    /** The arrows walk a day and a week, a page a month and with Shift a year, Home and End the week's ends. */
    @Test
    fun the_keys_walk_the_days() = runComposeUiTest {
        show(keyboard = true) { Calendar(selected = PantrixDate(2026, 10, 14)) }
        onNodeWithTag(day(2026, 10, 14)).requestFocus()
        walk(PantrixDate(2026, 10, 14), Key.DirectionRight, PantrixDate(2026, 10, 15))
        walk(PantrixDate(2026, 10, 15), Key.DirectionDown, PantrixDate(2026, 10, 22))
        walk(PantrixDate(2026, 10, 22), Key.DirectionLeft, PantrixDate(2026, 10, 21))
        walk(PantrixDate(2026, 10, 21), Key.DirectionUp, PantrixDate(2026, 10, 14))
        walk(PantrixDate(2026, 10, 14), Key.MoveHome, PantrixDate(2026, 10, 11))
        walk(PantrixDate(2026, 10, 11), Key.MoveEnd, PantrixDate(2026, 10, 17))
        walk(PantrixDate(2026, 10, 17), Key.PageDown, PantrixDate(2026, 11, 17))
        assertEquals("November 2026", titleWords())
        assertEquals("November 2026", saidPolitely())
        walk(PantrixDate(2026, 11, 17), Key.PageUp, PantrixDate(2026, 10, 17))
        onNodeWithTag(day(2026, 10, 17)).performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.PageDown) } }
        waitForIdle()
        onNodeWithTag(day(2027, 10, 17)).assertIsFocused()
        walk(PantrixDate(2027, 10, 17), Key.DirectionRight, PantrixDate(2027, 10, 18))
        onNodeWithTag(day(2027, 10, 18)).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertEquals(PantrixDate(2027, 10, 18), chosen)
    }

    /** A key walks the days as it goes down, once: as it comes up again it is not the calendar's. */
    @Test
    fun a_key_walks_the_days_as_it_goes_down() = runComposeUiTest {
        show(keyboard = true) { Calendar(selected = PantrixDate(2026, 10, 14)) }
        onNodeWithTag(day(2026, 10, 14)).requestFocus()
        onNodeWithTag(day(2026, 10, 14)).performKeyInput { keyDown(Key.DirectionRight) }
        waitForIdle()
        onNodeWithTag(day(2026, 10, 15)).assertIsFocused()
        onNodeWithTag(day(2026, 10, 15)).performKeyInput { keyUp(Key.DirectionRight) }
        waitForIdle()
        onNodeWithTag(day(2026, 10, 15)).assertIsFocused()
    }

    /** A key the calendar takes goes no further: Page Down turns the month and does not scroll the page too. */
    @Test
    fun a_key_the_calendar_takes_does_not_scroll_the_page() = runComposeUiTest {
        val page = ScrollState(0)
        show(keyboard = true) {
            Column(Modifier.height(300.dp).verticalScroll(page)) {
                Calendar(selected = PantrixDate(2026, 10, 14))
                Box(Modifier.size(10.dp, 2000.dp))
            }
        }
        onNodeWithTag(day(2026, 10, 14)).requestFocus()
        waitForIdle()
        val before = page.value
        onNodeWithTag(day(2026, 10, 14)).performKeyInput { pressKey(Key.PageDown) }
        waitForIdle()
        assertEquals("November 2026", titleWords())
        assertEquals(before, page.value, "the page stays where it was")
    }

    /**
     * A year chosen by a key sends the focus to the days once: a month turned by a pointer later leaves the focus
     * where it is.
     */
    @Test
    fun a_year_chosen_by_a_key_sends_the_focus_once() = runComposeUiTest {
        show(keyboard = true) {
            Column {
                Calendar()
                Box(Modifier.size(10.dp).testTag(AFTER).focusable())
            }
        }
        onNodeWithTag(TITLE).performClick()
        waitForIdle()
        onNodeWithTag(year(2026)).requestFocus()
        onNodeWithTag(year(2026)).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        onNodeWithTag(day(2026, 10, 17)).assertIsFocused()
        onNodeWithTag(NEXT).performClick()
        waitForIdle()
        assertEquals("November 2026", titleWords())
        onNodeWithTag(day(2026, 11, 1)).assertIsNotFocused()
    }

    /** Keys typed faster than the focus moves each walk on from where the last one went. */
    @Test
    fun keys_typed_fast_walk_on_from_each_other() = runComposeUiTest {
        show(keyboard = true) { Calendar(selected = PantrixDate(2026, 10, 14)) }
        onNodeWithTag(day(2026, 10, 14)).requestFocus()
        onNodeWithTag(day(2026, 10, 14)).performKeyInput {
            pressKey(Key.DirectionRight)
            pressKey(Key.DirectionRight)
            pressKey(Key.DirectionDown)
        }
        waitForIdle()
        onNodeWithTag(day(2026, 10, 23)).assertIsFocused()
    }

    /** The keys stay within the calendar's days, and walk over the days it does not take. */
    @Test
    fun the_keys_stay_within_the_calendar_s_days() = runComposeUiTest {
        show(keyboard = true) {
            Calendar(
                minDate = PantrixDate(2026, 10, 12),
                maxDate = PantrixDate(2026, 10, 20),
                isDateEnabled = { it.dayOfWeek <= 5 }
            )
        }
        onNodeWithTag(day(2026, 10, 17)).requestFocus()
        walk(PantrixDate(2026, 10, 17), Key.DirectionUp, PantrixDate(2026, 10, 12))
        walk(PantrixDate(2026, 10, 12), Key.PageDown, PantrixDate(2026, 10, 20))
        walk(PantrixDate(2026, 10, 20), Key.DirectionLeft, PantrixDate(2026, 10, 19))
        walk(PantrixDate(2026, 10, 19), Key.DirectionLeft, PantrixDate(2026, 10, 18))
        onNodeWithTag(day(2026, 10, 18)).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertNull(chosen, "a Sunday is walked to and not chosen")
    }

    /** Right to left, the arrows across walk the other way: right is the day before. */
    @Test
    fun right_to_left_the_arrows_across_walk_the_other_way() = runComposeUiTest {
        show(keyboard = true) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Calendar(selected = PantrixDate(2026, 10, 14))
            }
        }
        onNodeWithTag(day(2026, 10, 14)).requestFocus()
        walk(PantrixDate(2026, 10, 14), Key.DirectionRight, PantrixDate(2026, 10, 13))
        walk(PantrixDate(2026, 10, 13), Key.DirectionLeft, PantrixDate(2026, 10, 14))
        val sunday = onNodeWithTag(day(2026, 10, 11)).getUnclippedBoundsInRoot()
        val monday = onNodeWithTag(day(2026, 10, 12)).getUnclippedBoundsInRoot()
        assertTrue(sunday.left > monday.left, "the week runs from the right")
    }

    /** The years' arrows walk across a year and up and down a row; Enter chooses; Escape goes back to the title. */
    @Test
    fun the_keys_walk_the_years() = runComposeUiTest {
        show(keyboard = true) { Calendar() }
        onNodeWithTag(TITLE).performClick()
        waitForIdle()
        onNodeWithTag(year(2026)).requestFocus()
        onNodeWithTag(year(2026)).performKeyInput { pressKey(Key.DirectionDown) }
        waitForIdle()
        onNodeWithTag(year(2029)).assertIsFocused()
        onNodeWithTag(year(2029)).performKeyInput {
            pressKey(Key.DirectionLeft)
            pressKey(Key.DirectionUp)
        }
        waitForIdle()
        onNodeWithTag(year(2025)).assertIsFocused()
        onNodeWithTag(year(2025)).performKeyInput { pressKey(Key.Escape) }
        waitForIdle()
        onNodeWithTag(TITLE).assertIsFocused()
        assertEquals("October 2026", titleWords(), "Escape chooses no year")
        onNodeWithTag(TITLE).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        onNodeWithTag(year(2026)).requestFocus()
        onNodeWithTag(year(2026)).performKeyInput { pressKey(Key.DirectionRight) }
        waitForIdle()
        onNodeWithTag(year(2027)).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertEquals("October 2027", titleWords())
        onNodeWithTag(day(2027, 10, 1)).assertIsFocused()
    }

    /** A year chosen with a pointer leaves the focus where it was: only a year chosen by a key sends it to the days. */
    @Test
    fun a_year_chosen_with_a_pointer_takes_no_focus_to_the_days() = runComposeUiTest {
        show(keyboard = true) { Calendar() }
        onNodeWithTag(TITLE).performClick()
        waitForIdle()
        onNodeWithTag(year(2028)).performClick()
        waitForIdle()
        assertEquals("October 2028", titleWords())
        onNodeWithTag(day(2028, 10, 1)).assertIsNotFocused()
    }

    /** A year walked to that the grid has scrolled far from is scrolled to, and takes the focus. */
    @Test
    fun a_year_walked_to_far_from_the_view_is_scrolled_to() = runComposeUiTest {
        show(keyboard = true) { Calendar() }
        onNodeWithTag(TITLE).performClick()
        waitForIdle()
        onNodeWithTag(year(2026)).requestFocus()
        onNode(hasScrollToIndexAction()).performScrollToIndex(0)
        waitForIdle()
        onNodeWithTag(year(2026)).performKeyInput { pressKey(Key.DirectionDown) }
        waitForIdle()
        onNodeWithTag(year(2029)).assertIsFocused()
    }

    /** The years are one stop for Tab, on the year on show; right to left, the right arrow is the year before. */
    @Test
    fun the_years_are_one_tab_stop_and_turn_right_to_left() = runComposeUiTest {
        show(keyboard = true) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Calendar() }
        }
        onNodeWithTag(TITLE).performClick()
        waitForIdle()
        onNodeWithTag(TITLE).requestFocus()
        tab(from = TITLE)
        onNodeWithTag(year(2026)).assertIsFocused()
        onNodeWithTag(year(2026)).performKeyInput { pressKey(Key.DirectionRight) }
        waitForIdle()
        onNodeWithTag(year(2025)).assertIsFocused()
        onNodeWithTag(year(2025)).performKeyInput { pressKey(Key.DirectionLeft) }
        waitForIdle()
        onNodeWithTag(year(2026)).assertIsFocused()
    }

    /** Escape in the years of a calendar in a popover shows the days again, and leaves the popover open. */
    @Test
    fun escape_in_the_years_leaves_a_popover_open() = runComposeUiTest {
        var open by mutableStateOf(true)
        show(keyboard = true) {
            PantrixPopover(
                visible = open,
                onDismissRequest = { open = false },
                anchor = { Box(Modifier.size(10.dp)) }
            ) {
                Calendar()
            }
        }
        waitForIdle()
        onNodeWithTag(TITLE).performClick()
        waitForIdle()
        onNodeWithTag(year(2026)).requestFocus()
        onNodeWithTag(year(2026)).performKeyInput { pressKey(Key.Escape) }
        waitForIdle()
        assertEquals(true, open, "the popover stays")
        assertEquals(1, count(day(2026, 10, 17)), "the days are back")
    }

    /** A key walks the years as it goes down, once: as it comes up again it is not the years'. */
    @Test
    fun a_key_walks_the_years_as_it_goes_down() = runComposeUiTest {
        show(keyboard = true) { Calendar() }
        onNodeWithTag(TITLE).performClick()
        waitForIdle()
        onNodeWithTag(year(2026)).requestFocus()
        onNodeWithTag(year(2026)).performKeyInput { keyDown(Key.DirectionDown) }
        waitForIdle()
        onNodeWithTag(year(2029)).assertIsFocused()
        onNodeWithTag(year(2029)).performKeyInput { keyUp(Key.DirectionDown) }
        waitForIdle()
        onNodeWithTag(year(2029)).assertIsFocused()
    }

    /** A year is a button, chosen where it is the year on show, and the title a button that says what it does. */
    @Test
    fun the_years_and_the_title_are_buttons() = runComposeUiTest {
        show { Calendar() }
        assertEquals(Role.Button, configOf(TITLE)[SemanticsProperties.Role])
        assertEquals("Choose year", configOf(TITLE)[SemanticsActions.OnClick].label)
        onNodeWithTag(TITLE).performClick()
        waitForIdle()
        assertEquals(Role.Button, configOf(year(2026))[SemanticsProperties.Role])
        assertEquals(null, configOf(TITLE)[SemanticsActions.OnClick].label, "pressing it now shows the days again")
    }

    /**
     * A calendar given a width fills it: its columns grow, its rows keep a day's room's height and the calendar its
     * own; past the widest columns, 72dp on Android, it stands in the middle of the width.
     */
    @Test
    fun a_calendar_given_a_width_fills_it_as_far_as_its_widest_columns() = runComposeUiTest {
        var room by mutableStateOf(500.dp)
        setContent { TestTheme { Box(Modifier.width(room)) { Calendar(modifier = Modifier.fillMaxWidth()) } } }
        // 500dp less 12dp either side, in seven columns of 68dp; Sunday the 4th stands first in its week.
        assertEquals(500.dp, onNodeWithTag(ROOT).getUnclippedBoundsInRoot().width)
        val sunday = onNodeWithTag(day(2026, 10, 4)).getUnclippedBoundsInRoot()
        assertEquals(listOf(12.dp, 68.dp, 48.dp), listOf(sunday.left, sunday.width, sunday.height))
        assertEquals(400.dp, onNodeWithTag(ROOT).getUnclippedBoundsInRoot().height, "as tall as at its own width")
        room = 700.dp
        waitForIdle()
        // Seven columns of 72dp and the room around them, 528dp, with 86dp either side.
        val widest = onNodeWithTag(day(2026, 10, 4)).getUnclippedBoundsInRoot()
        assertEquals(listOf(98.dp, 72.dp, 48.dp), listOf(widest.left, widest.width, widest.height))
        assertEquals(700.dp, onNodeWithTag(ROOT).getUnclippedBoundsInRoot().width)
    }

    /** A calendar given room and no width stands at its own width where it is put. */
    @Test
    fun a_calendar_given_room_and_no_width_keeps_its_own() = runComposeUiTest {
        setContent { TestTheme { Box(Modifier.width(700.dp)) { Calendar() } } }
        val calendar = onNodeWithTag(ROOT).getUnclippedBoundsInRoot()
        assertEquals(listOf(0.dp, 360.dp), listOf(calendar.left, calendar.width))
    }

    /** A column that asks how tall the calendar is, as a dialog can, is told the height it then takes. */
    @Test
    fun a_calendar_tells_how_tall_it_is() = runComposeUiTest {
        setContent { TestTheme { Box(Modifier.testTag("box").height(IntrinsicSize.Max)) { Calendar() } } }
        // The room around it, the gap, the title, the days of the week and six weeks: 24 + 4 + 48 × 7.75.
        assertEquals(400.dp, onNodeWithTag("box").getUnclippedBoundsInRoot().height)
        assertEquals(400.dp, onNodeWithTag(ROOT).getUnclippedBoundsInRoot().height)
    }

    /**
     * What a screen reader is told of a turned month is the calendar's own: in a column spaced by a gap, what stands
     * under the calendar stays where it was.
     */
    @Test
    fun a_month_turned_takes_no_room_in_what_the_calendar_stands_in() = runComposeUiTest {
        show {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Calendar()
                Box(Modifier.size(10.dp).testTag(AFTER))
            }
        }
        val before = onNodeWithTag(AFTER).getUnclippedBoundsInRoot().top
        onNodeWithTag(NEXT).performClick()
        waitForIdle()
        assertEquals("November 2026", saidPolitely())
        assertEquals(before, onNodeWithTag(AFTER).getUnclippedBoundsInRoot().top)
    }

    /** A year far from the one on show is scrolled to before it takes the focus. */
    @Test
    fun a_year_walked_to_is_scrolled_to() = runComposeUiTest {
        show(keyboard = true) { Calendar() }
        onNodeWithTag(TITLE).performClick()
        waitForIdle()
        onNodeWithTag(year(2026)).requestFocus()
        repeat(12) {
            onNodeWithTag(year(2026 + it * 3)).performKeyInput { pressKey(Key.DirectionDown) }
            waitForIdle()
        }
        onNodeWithTag(year(2062)).assertIsFocused()
    }

    /** An arrow that can no longer be pressed leaves the focus to the days of the month it reached. */
    @Test
    fun the_last_month_s_arrow_leaves_the_focus_to_its_days() = runComposeUiTest {
        show(keyboard = true) { Calendar(maxDate = PantrixDate(2026, 11, 30)) }
        onNodeWithTag(NEXT).requestFocus()
        onNodeWithTag(NEXT).performKeyInput { pressKey(Key.Enter) }
        waitForIdle()
        assertEquals("November 2026", titleWords())
        onNodeWithTag(day(2026, 11, 1)).assertIsFocused()
    }

    private fun ComposeUiTest.walk(
        from: PantrixDate,
        key: Key,
        to: PantrixDate
    ) {
        onNodeWithTag(day(from.year, from.month, from.day)).performKeyInput { pressKey(key) }
        waitForIdle()
        onNodeWithTag(day(to.year, to.month, to.day)).assertIsFocused()
    }

    private fun ComposeUiTest.tab(from: String) {
        onNodeWithTag(from).performKeyInput { pressKey(Key.Tab) }
        waitForIdle()
    }

    private fun ComposeUiTest.count(tag: String): Int =
        onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.TestTag, tag)).fetchSemanticsNodes().size

    private fun ComposeUiTest.configOf(tag: String): SemanticsConfiguration =
        onNodeWithTag(tag).fetchSemanticsNode().config

    private fun ComposeUiTest.stateOf(tag: String): String? =
        configOf(tag).getOrNull(SemanticsProperties.StateDescription)

    /** The title's words: the button's, or the words alone where it opens no years. */
    private fun ComposeUiTest.titleWords(): String {
        val title = onNodeWithTag(TITLE).fetchSemanticsNode()
        val words = (listOf(title) + title.children).firstNotNullOf { it.config.getOrNull(SemanticsProperties.Text) }
        return words.joinToString("") { it.text }
    }

    private fun ComposeUiTest.columnOf(tag: String): Int {
        val first = onNodeWithTag(ROOT).getUnclippedBoundsInRoot().left
        val place = onNodeWithTag(tag).getUnclippedBoundsInRoot()
        return ((place.left - first - 12.dp) / place.width).toInt()
    }

    private fun ComposeUiTest.saidPolitely(): String? = onAllNodes(
        SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite),
        useUnmergedTree = true
    ).fetchSemanticsNodes().singleOrNull()?.config?.getOrNull(SemanticsProperties.ContentDescription)?.singleOrNull()
}

private val TODAY = PantrixDate(2026, 10, 17)
private const val KEY = "due"
private const val ROOT = "DatePicker_due"
private const val PREVIOUS = "$ROOT.IconButton_previous"
private const val NEXT = "$ROOT.IconButton_next"
private const val TITLE = "$ROOT.Button_years"
private const val AFTER = "after"

private fun day(
    year: Int,
    month: Int,
    day: Int
): String = "$ROOT.Day_${PantrixDate(year, month, day).toString().replace('-', '_')}"

private fun year(year: Int): String = "$ROOT.Year_$year"
