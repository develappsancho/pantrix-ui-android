package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsConfiguration
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.date.timepicker.PantrixTimePicker
import com.pantrixui.android.components.date.timepicker.TimePickerStyle
import com.pantrixui.android.components.overlay.popover.PantrixPopover
import com.pantrixui.android.foundation.date.PantrixTime
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.token.style.ProvidePantrixStyles
import com.pantrixui.android.foundation.token.style.pantrixStyles
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.RecordingHaptics
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * A time picker: the values its columns offer and those it does not take, the whole time a press hands over, its one
 * stop for Tab in each column and the keys that choose, where the chosen value stands, and what a screen reader hears.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the picker: its columns, its choices, its keys, its scroll and its words.
class TimePickerTest {
    private val analytics = RecordingAnalytics()
    private val haptics = RecordingHaptics()

    @Composable
    @SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
    private fun Picker(
        selected: PantrixTime?,
        onSelect: (PantrixTime) -> Unit,
        minTime: PantrixTime? = null,
        maxTime: PantrixTime? = null,
        minuteStep: Int = 1,
        is24Hour: Boolean = true,
        enabled: Boolean = true,
        modifier: Modifier = Modifier
    ) {
        PantrixTimePicker(
            selected = selected,
            onSelect = onSelect,
            modifier = modifier,
            minTime = minTime,
            maxTime = maxTime,
            minuteStep = minuteStep,
            is24Hour = is24Hour,
            enabled = enabled,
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

    /**
     * By twenty-four hours in every language unless the call asks for twelve, and then with the half of the day: the
     * picker's defaults take every minute and a choice.
     */
    @Test
    fun a_picker_counts_twenty_four_hours_unless_asked_for_twelve() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)
        var twelve by mutableStateOf<Boolean?>(null)
        setContent {
            TestTheme(locale = locale) {
                val asked = twelve
                if (asked == null) {
                    PantrixTimePicker(selected = PantrixTime(14, 5), onSelect = {}, tagKey = KEY)
                } else {
                    PantrixTimePicker(selected = PantrixTime(14, 5), onSelect = {}, is24Hour = !asked, tagKey = KEY)
                }
            }
        }
        onNodeWithTag(hour(14)).assertIsSelected()
        onNodeWithTag(hour(3)).assertIsEnabled()
        assertEquals(24, hours(), "the day's twenty-four, in English too")
        assertEquals(60, minuteRows().size, "every minute, by default")
        assertEquals(0, count(period("pm")), "no halves of the day")
        locale = PantrixLocale.Arabic
        waitForIdle()
        assertEquals(24, hours(), "and in Arabic")
        twelve = true
        waitForIdle()
        onNodeWithTag(hour(2)).assertIsSelected()
        onNodeWithTag(period("pm")).assertIsSelected()
        onNodeWithTag(period("am")).assertIsNotSelected()
        assertEquals(12, hours(), "the twelve of a half of the day")
        assertEquals(0, count(hour(12)), "the one written 12 is the half's first, nought")
        twelve = false
        waitForIdle()
        assertEquals(24, hours())
    }

    /** A press hands over the whole time it makes, the other column kept, and is felt and reported by its column. */
    @Test
    fun a_press_hands_over_the_whole_time() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(PantrixTime(8, 30, 20))
        show { Picker(selected = at, onSelect = { at = it }) }
        onNodeWithTag(hour(14)).performScrollTo().performClick()
        assertEquals(PantrixTime(14, 30, 20), at)
        onNodeWithTag(minute(45)).performScrollTo().performClick()
        assertEquals(PantrixTime(14, 45, 20), at)
        assertEquals(listOf("hour", "minute"), analytics.events.map { it.props["part"] })
        assertEquals(listOf("TimePicker", "TimePicker"), analytics.events.map { it.component })
        assertEquals(listOf("select", "select"), analytics.events.map { it.action })
        assertEquals(listOf(HapticType.Selection, HapticType.Selection), haptics.played)
        assertEquals("14:45", saidPolitely())
    }

    /** It holds no choice: a press the caller does not take leaves the picker showing the caller's time. */
    @Test
    fun the_choice_is_the_caller_s() = runComposeUiTest {
        val handed = mutableListOf<PantrixTime>()
        show { Picker(selected = PantrixTime(9, 0), onSelect = { handed += it }) }
        onNodeWithTag(hour(10)).performClick()
        assertEquals(listOf(PantrixTime(10, 0)), handed)
        onNodeWithTag(hour(9)).assertIsSelected()
        onNodeWithTag(hour(10)).assertIsNotSelected()
    }

    /** With nothing chosen, an hour comes with its first minute, and a minute with the first hour the picker takes. */
    @Test
    fun with_nothing_chosen_a_press_takes_the_first_it_can() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(null)
        show { Picker(selected = at, onSelect = { at = it }, minTime = PantrixTime(9, 20), minuteStep = 15) }
        onNodeWithTag(minute(30)).performScrollTo().performClick()
        assertEquals(PantrixTime(9, 30), at, "a minute")
        waitForIdle()
        at = null
        waitForIdle()
        onNodeWithTag(hour(9)).performClick()
        assertEquals(PantrixTime(9, 30), at, "an hour, at its first minute after 09:20")
    }

    /** The times outside the ends are not taken: their values cannot be pressed, and say so. */
    @Test
    fun the_values_outside_the_ends_cannot_be_pressed() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(PantrixTime(9, 30))
        show {
            Picker(
                selected = at,
                onSelect = { at = it },
                minTime = PantrixTime(9, 15),
                maxTime = PantrixTime(17, 30),
                minuteStep = 15
            )
        }
        onNodeWithTag(hour(8)).assertIsNotEnabled()
        onNodeWithTag(hour(9)).assertIsEnabled()
        onNodeWithTag(hour(18)).assertIsNotEnabled()
        onNodeWithTag(minute(0)).assertIsNotEnabled()
        onNodeWithTag(minute(15)).assertIsEnabled()
        onNodeWithTag(hour(8)).performScrollTo().performClick()
        assertEquals(PantrixTime(9, 30), at, "a press on what is not taken hands nothing")
        onNodeWithTag(hour(17)).performScrollTo().performClick()
        assertEquals(PantrixTime(17, 30), at)
        onNodeWithTag(minute(45)).assertIsNotEnabled()
    }

    /** By a clock of twelve hours, a press keeps the half of the day on show, and the half keeps the hour. */
    @Test
    fun the_half_of_the_day_keeps_the_hour() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(PantrixTime(20, 15))
        show { Picker(selected = at, onSelect = { at = it }, is24Hour = false) }
        onNodeWithTag(hour(9)).performScrollTo().performClick()
        assertEquals(PantrixTime(21, 15), at)
        onNodeWithTag(period("am")).performClick()
        assertEquals(PantrixTime(9, 15), at)
        onNodeWithTag(hour(0)).performScrollTo().performClick()
        assertEquals(PantrixTime(0, 15), at, "twelve before noon is midnight")
        assertEquals("12:15 AM", saidPolitely())
        assertEquals(listOf("hour", "period", "hour"), analytics.events.map { it.props["part"] })
    }

    /** A chosen minute between the steps is shown in its place. */
    @Test
    fun a_chosen_minute_between_the_steps_is_shown() = runComposeUiTest {
        show { Picker(selected = PantrixTime(9, 7), onSelect = {}, minuteStep = 15) }
        onNodeWithTag(minute(7)).assertIsSelected()
        assertEquals(listOf(1, 1, 0), listOf(minute(0), minute(15), minute(5)).map { count(it) })
        assertEquals(listOf(0, 7, 15, 30, 45).map { "$it" }, minuteRows())
    }

    /** Each column is one stop for Tab, on its chosen value; with nothing chosen, on its first it takes. */
    @Test
    fun each_column_is_one_tab_stop() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(PantrixTime(14, 30))
        show(keyboard = true) {
            Column {
                Box(Modifier.size(10.dp).testTag(BEFORE).focusable())
                Picker(selected = at, onSelect = { at = it }, minTime = PantrixTime(8, 10), is24Hour = false)
                Box(Modifier.size(10.dp).testTag(AFTER).focusable())
            }
        }
        onNodeWithTag(BEFORE).requestFocus()
        tab(from = BEFORE)
        onNodeWithTag(hour(2)).assertIsFocused()
        tab(from = hour(2))
        onNodeWithTag(minute(30)).assertIsFocused()
        tab(from = minute(30))
        onNodeWithTag(period("pm")).assertIsFocused()
        tab(from = period("pm"))
        onNodeWithTag(AFTER).assertIsFocused()
        // With the choice gone, Tab comes back to the values the focus was last on.
        at = null
        waitForIdle()
        onNodeWithTag(BEFORE).requestFocus()
        tab(from = BEFORE)
        onNodeWithTag(hour(2)).assertIsFocused()
    }

    /** With nothing chosen and the focus never in a column, Tab stops on the first value it takes. */
    @Test
    fun with_nothing_chosen_tab_stops_on_the_first_value_taken() = runComposeUiTest {
        show(keyboard = true) {
            Column {
                Box(Modifier.size(10.dp).testTag(BEFORE).focusable())
                Picker(selected = null, onSelect = {}, minTime = PantrixTime(8, 10), minuteStep = 15)
            }
        }
        onNodeWithTag(BEFORE).requestFocus()
        tab(from = BEFORE)
        onNodeWithTag(hour(8)).assertIsFocused()
        tab(from = hour(8))
        onNodeWithTag(minute(0)).assertIsFocused()
    }

    /** The arrows, Home and End, and Page Down and Page Up choose as they walk, past what is not taken. */
    @Test
    fun the_keys_choose_as_they_walk() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(PantrixTime(10, 30))
        show(keyboard = true) {
            Picker(
                selected = at,
                onSelect = { at = it },
                minTime = PantrixTime(9, 0),
                maxTime = PantrixTime(17, 45),
                minuteStep = 15
            )
        }
        onNodeWithTag(hour(10)).requestFocus()
        key(hour(10), Key.DirectionDown)
        assertEquals(PantrixTime(11, 30), at)
        onNodeWithTag(hour(11)).assertIsFocused()
        key(hour(11), Key.PageDown)
        assertEquals(PantrixTime(17, 30), at)
        key(hour(17), Key.DirectionDown)
        assertEquals(PantrixTime(17, 30), at, "the last hour stays")
        onNodeWithTag(hour(17)).assertIsFocused()
        key(hour(17), Key.MoveHome)
        assertEquals(PantrixTime(9, 30), at)
        key(hour(9), Key.DirectionUp)
        assertEquals(PantrixTime(9, 30), at, "the first too")
        onNodeWithTag(hour(9)).assertIsFocused()
        onNodeWithTag(minute(30)).requestFocus()
        key(minute(30), Key.MoveEnd)
        assertEquals(PantrixTime(9, 45), at)
        key(minute(45), Key.PageUp)
        assertEquals(PantrixTime(9, 30), at)
        key(minute(30), Key.Enter)
        assertEquals(PantrixTime(9, 30), at, "Enter chooses the value the focus is on")
        assertEquals(6, analytics.events.size, "one event for each time chosen, and none for a key that stays")
    }

    /** A key chooses as it goes down, not as it comes up: a key held down walks on. */
    @Test
    fun a_key_chooses_as_it_goes_down() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(PantrixTime(8, 0))
        show(keyboard = true) { Picker(selected = at, onSelect = { at = it }) }
        onNodeWithTag(hour(8)).requestFocus()
        onNodeWithTag(hour(8)).performKeyInput { keyDown(Key.DirectionDown) }
        waitForIdle()
        assertEquals(PantrixTime(9, 0), at)
        onNodeWithTag(hour(9)).performKeyInput { keyUp(Key.DirectionDown) }
        waitForIdle()
        assertEquals(PantrixTime(9, 0), at, "and nothing as it comes up")
        onNodeWithTag(hour(9)).performKeyInput { keyDown(Key.DirectionRight) }
        waitForIdle()
        onNodeWithTag(minute(0)).assertIsFocused()
    }

    /** At the last value an arrow keeps the focus in its column: it does not go on to what is under the picker. */
    @Test
    fun the_arrow_at_the_last_value_keeps_the_focus() = runComposeUiTest {
        show(keyboard = true) {
            Column {
                Picker(selected = PantrixTime(23, 59), onSelect = {})
                Box(Modifier.size(10.dp).testTag(AFTER).focusable())
            }
        }
        onNodeWithTag(hour(23)).requestFocus()
        key(hour(23), Key.DirectionDown)
        onNodeWithTag(hour(23)).assertIsFocused()
        onNodeWithTag(minute(59)).requestFocus()
        key(minute(59), Key.DirectionDown)
        onNodeWithTag(minute(59)).assertIsFocused()
    }

    /** Where a key sent the focus is forgotten once it has come: Tab then stops on the time the caller chooses. */
    @Test
    fun a_key_s_walk_is_forgotten_once_the_focus_has_come() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(PantrixTime(8, 0))
        show(keyboard = true) {
            Column {
                Box(Modifier.size(10.dp).testTag(BEFORE).focusable())
                Picker(selected = at, onSelect = { at = it })
            }
        }
        onNodeWithTag(hour(8)).requestFocus()
        key(hour(8), Key.DirectionDown)
        onNodeWithTag(hour(9)).assertIsFocused()
        at = PantrixTime(14, 0)
        waitForIdle()
        onNodeWithTag(BEFORE).requestFocus()
        tab(from = BEFORE)
        onNodeWithTag(hour(14)).assertIsFocused()
    }

    /** Keys pressed before the focus has come to the value the last one sent it to walk on from that value. */
    @Test
    fun fast_keys_walk_on_from_where_the_last_one_went() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(PantrixTime(8, 0))
        show(keyboard = true) { Picker(selected = at, onSelect = { at = it }) }
        onNodeWithTag(hour(8)).requestFocus()
        onNodeWithTag(hour(8)).performKeyInput {
            pressKey(Key.DirectionDown)
            pressKey(Key.DirectionDown)
            pressKey(Key.DirectionDown)
        }
        waitForIdle()
        assertEquals(PantrixTime(11, 0), at)
        onNodeWithTag(hour(11)).assertIsFocused()
    }

    /** Typed digits choose the value they write: two that write one together, or the last alone. */
    @Test
    fun typed_digits_choose_the_value_they_write() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(PantrixTime(8, 0))
        show(keyboard = true) { Picker(selected = at, onSelect = { at = it }, minuteStep = 15) }
        onNodeWithTag(hour(8)).requestFocus()
        key(hour(8), Key.One)
        assertEquals(PantrixTime(1, 0), at)
        key(hour(1), Key.Four)
        assertEquals(PantrixTime(14, 0), at)
        onNodeWithTag(hour(14)).assertIsFocused()
        key(hour(14), Key.Two)
        key(hour(2), Key.NumPad5)
        assertEquals(PantrixTime(5, 0), at, "25 is no hour: the 5 alone")
        advanceTimeBy(1_100)
        key(hour(5), Key.One)
        assertEquals(PantrixTime(1, 0), at, "after a pause a digit starts again")
        advanceTimeBy(1_100)
        key(hour(1), Key.Two)
        assertEquals(PantrixTime(2, 0), at, "and is not read after the one before the pause: not twelve")
        onNodeWithTag(minute(0)).requestFocus()
        key(minute(0), Key.Three)
        assertEquals(PantrixTime(2, 0), at, "3 is not one of the minutes")
        key(minute(0), Key.Zero)
        assertEquals(PantrixTime(2, 30), at)
    }

    /** Two digits that wrote a value start nothing with the third: `1` `2` `3` is twelve, then three. */
    @Test
    fun a_third_digit_starts_again() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(PantrixTime(8, 0))
        show(keyboard = true) { Picker(selected = at, onSelect = { at = it }) }
        onNodeWithTag(minute(0)).requestFocus()
        key(minute(0), Key.One)
        key(minute(1), Key.Two)
        assertEquals(PantrixTime(8, 12), at)
        key(minute(12), Key.Three)
        assertEquals(PantrixTime(8, 3), at, "not twenty-three")
        // Two digits that write no value leave the last to be read with the next: 7 3 is three, then 3 0 thirty.
        advanceTimeBy(1_100)
        key(minute(3), Key.Seven)
        key(minute(7), Key.Three)
        assertEquals(PantrixTime(8, 3), at)
        key(minute(3), Key.Zero)
        assertEquals(PantrixTime(8, 30), at)
    }

    /** The arrows across the columns move the focus to the column beside, as it is seen. */
    @Test
    fun the_arrows_across_move_between_the_columns() = runComposeUiTest {
        var rtl by mutableStateOf(false)
        show(keyboard = true) {
            val direction = if (rtl) LayoutDirection.Rtl else LayoutDirection.Ltr
            CompositionLocalProvider(LocalLayoutDirection provides direction) {
                Picker(selected = PantrixTime(14, 30), onSelect = {}, is24Hour = false)
            }
        }
        onNodeWithTag(hour(2)).requestFocus()
        key(hour(2), Key.DirectionRight)
        onNodeWithTag(minute(30)).assertIsFocused()
        key(minute(30), Key.DirectionRight)
        onNodeWithTag(period("pm")).assertIsFocused()
        key(period("pm"), Key.DirectionLeft)
        onNodeWithTag(minute(30)).assertIsFocused()
        rtl = true
        waitForIdle()
        // Right to left the half of the day is to the left of the time, whose hours stay left of its minutes.
        val hours = onNodeWithTag(hour(2)).getUnclippedBoundsInRoot().left
        val minutes = onNodeWithTag(minute(30)).getUnclippedBoundsInRoot().left
        val half = onNodeWithTag(period("pm")).getUnclippedBoundsInRoot().left
        assertTrue(half < hours && hours < minutes, "$half $hours $minutes")
        val hoursEnd = onNodeWithTag(hour(2)).getUnclippedBoundsInRoot().right
        val minutesEnd = onNodeWithTag(minute(30)).getUnclippedBoundsInRoot().right
        assertTrue(minutes > hoursEnd, "the mark between the hours and the minutes")
        val halfEnd = onNodeWithTag(period("pm")).getUnclippedBoundsInRoot().right
        assertTrue(halfEnd < hours, "the room between the half of the day and the time: $halfEnd and $hours")
        assertTrue(minutesEnd > minutes)
        onNodeWithTag(minute(30)).requestFocus()
        key(minute(30), Key.DirectionLeft)
        onNodeWithTag(hour(2)).assertIsFocused()
        key(hour(2), Key.DirectionLeft)
        onNodeWithTag(period("pm")).assertIsFocused()
    }

    /** A screen reader hears each column by its name and the values it holds, and each value as a button. */
    @Test
    fun a_screen_reader_hears_the_columns_and_their_values() = runComposeUiTest {
        show(locale = PantrixLocale.Turkish) { Picker(selected = PantrixTime(9, 5), onSelect = {}, is24Hour = false) }
        val value = configOf(hour(9))
        assertEquals(Role.Button, value.getOrNull(SemanticsProperties.Role))
        val at = value[SemanticsProperties.CollectionItemInfo]
        assertEquals(listOf(9, 1, 0, 1), listOf(at.rowIndex, at.rowSpan, at.columnIndex, at.columnSpan))
        assertEquals(true, configOf(ROOT).getOrNull(SemanticsProperties.IsTraversalGroup))
        assertEquals(listOf("9"), value.getOrNull(SemanticsProperties.ContentDescription))
        assertEquals(true, value.getOrNull(SemanticsProperties.Selected))
        assertEquals(listOf("5"), configOf(minute(5)).getOrNull(SemanticsProperties.ContentDescription))
        assertEquals(listOf("ÖÖ"), configOf(period("am")).getOrNull(SemanticsProperties.ContentDescription))
        onAllNodesWithText("Saat").assertCountEquals(1)
        onAllNodesWithText("Dakika").assertCountEquals(1)
        onAllNodesWithText("ÖÖ/ÖS").assertCountEquals(1)
        val lists = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.CollectionInfo))
            .fetchSemanticsNodes().map { it.config }
        assertEquals(listOf(12, 60, 2), lists.map { it[SemanticsProperties.CollectionInfo].rowCount })
        assertEquals(listOf(1, 1, 1), lists.map { it[SemanticsProperties.CollectionInfo].columnCount })
        assertTrue(lists.all { SemanticsProperties.SelectableGroup in it }, "each column a group of choices")
        assertEquals(null, saidPolitely(), "nothing is said before a choice")
        onNodeWithTag(period("pm")).performClick()
        assertEquals("ÖS 9:05", saidPolitely())
    }

    /** A picker that takes no choice cannot be pressed, nor take the focus. */
    @Test
    fun a_picker_that_takes_no_choice_cannot_be_pressed() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(PantrixTime(9, 0))
        show(keyboard = true) {
            Column {
                Box(Modifier.size(10.dp).testTag(BEFORE).focusable())
                Picker(selected = at, onSelect = { at = it }, enabled = false)
                Box(Modifier.size(10.dp).testTag(AFTER).focusable())
            }
        }
        onNodeWithTag(hour(10)).assertIsNotEnabled()
        onNodeWithTag(hour(9)).assertIsNotEnabled()
        onNodeWithTag(hour(10)).performClick()
        assertEquals(PantrixTime(9, 0), at)
        onNodeWithTag(BEFORE).requestFocus()
        tab(from = BEFORE)
        onNodeWithTag(AFTER).assertIsFocused()
        assertEquals(emptyList(), analytics.events)
    }

    /** Minutes are 1 to 60 apart. */
    @Test
    fun minutes_are_one_apart_at_the_least() = asksForAnotherStepThan(0)

    /** The other end, in a test of its own: a content that failed cannot be set again on every platform. */
    @Test
    fun minutes_are_sixty_apart_at_the_most() = asksForAnotherStepThan(61)

    private fun asksForAnotherStepThan(step: Int) = runComposeUiTest {
        assertFailsWith<IllegalArgumentException> {
            setContent { TestTheme { Picker(selected = null, onSelect = {}, minuteStep = step) } }
        }
    }

    /**
     * The picker is as wide and as tall as its columns, tells a column that asks how tall it is, stands in the middle
     * of more room, and what it tells a screen reader takes no room in what it stands in.
     */
    @Test
    fun a_picker_is_as_large_as_its_columns() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(PantrixTime(9, 0))
        show {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.testTag("box").height(IntrinsicSize.Max)) { Picker(selected = at, onSelect = { at = it }) }
                PantrixTimePicker(
                    selected = null,
                    onSelect = {},
                    modifier = Modifier.width(400.dp),
                    is24Hour = true,
                    tagKey = "wide"
                )
                Box(Modifier.size(10.dp).testTag(AFTER))
            }
        }
        // On Android: the room around, the name, the gap and five rows: 24 + 36 + 4 + 240; two columns of 72 and the
        // mark between them.
        val picker = onNodeWithTag(ROOT).getUnclippedBoundsInRoot()
        assertEquals(304.dp, picker.height)
        assertEquals(304.dp, onNodeWithTag("box").getUnclippedBoundsInRoot().height)
        val hours = onNodeWithTag(hour(9)).getUnclippedBoundsInRoot()
        assertEquals(72.dp, hours.width)
        assertEquals(12.dp, hours.left - picker.left)
        val minutes = onNodeWithTag(minute(0)).getUnclippedBoundsInRoot()
        assertTrue(minutes.left > hours.right, "the mark between them: ${minutes.left} after ${hours.right}")
        assertEquals(12.dp, picker.right - minutes.right)
        assertEquals(400.dp, onNodeWithTag("TimePicker_wide").getUnclippedBoundsInRoot().width)
        val room = onNodeWithTag("TimePicker_wide").getUnclippedBoundsInRoot()
        val before = onNodeWithTag("TimePicker_wide.Hour_0").getUnclippedBoundsInRoot().left - room.left
        val past = room.right - onNodeWithTag("TimePicker_wide.Minute_0").getUnclippedBoundsInRoot().right
        assertTrue((before - past).value in -1f..1f, "in the middle of the room it is given: $before and $past")
        val after = onNodeWithTag(AFTER).getUnclippedBoundsInRoot().top
        onNodeWithTag(hour(10)).performClick()
        waitForIdle()
        assertEquals(after, onNodeWithTag(AFTER).getUnclippedBoundsInRoot().top)
    }

    /** A value a key chooses scrolls to the middle of its column, as one the caller gives is shown there. */
    @Test
    fun a_value_a_key_chooses_stands_in_the_middle_row() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(PantrixTime(8, 0))
        show { Picker(selected = at, onSelect = { at = it }) }
        assertEquals(MIDDLE, middleOf(hour(8)))
        onNodeWithTag(hour(8)).requestFocus()
        repeat(4) { onNodeWithTag(hour(8 + it)).performKeyInput { pressKey(Key.DirectionDown) } }
        waitForIdle()
        assertEquals(PantrixTime(12, 0), at)
        assertEquals(MIDDLE, middleOf(hour(12)))
    }

    /** In a popover, as the demo opens it, the value a key chooses comes to the middle row too. */
    @Test
    fun a_value_a_key_chooses_in_a_popover_stands_in_the_middle_row() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(PantrixTime(10, 0))
        show(keyboard = true) {
            PantrixPopover(visible = true, onDismissRequest = {}, anchor = { Box(Modifier.size(40.dp)) }) {
                Picker(selected = at, onSelect = { at = it }, minuteStep = 15, is24Hour = false)
            }
        }
        waitForIdle()
        onNodeWithTag(minute(0)).requestFocus()
        onNodeWithTag(minute(0)).performKeyInput { pressKey(Key.MoveEnd) }
        waitForIdle()
        assertEquals(PantrixTime(10, 45), at)
        assertEquals(MIDDLE, middleOf(minute(45)))
        onNodeWithTag(hour(10)).requestFocus()
        onNodeWithTag(hour(10)).performKeyInput { pressKey(Key.MoveHome) }
        waitForIdle()
        assertEquals(PantrixTime(0, 45), at)
        assertEquals(MIDDLE, middleOf(hour(0)))
    }

    /** In a page that scrolls, the same. */
    @Test
    fun a_value_a_key_chooses_in_a_scrolling_page_stands_in_the_middle_row() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(PantrixTime(10, 0))
        show(keyboard = true) {
            Column(Modifier.height(300.dp).verticalScroll(rememberScrollState())) {
                Box(Modifier.size(100.dp))
                Picker(selected = at, onSelect = { at = it })
                Box(Modifier.size(600.dp))
            }
        }
        onNodeWithTag(hour(10)).requestFocus()
        onNodeWithTag(hour(10)).performKeyInput { pressKey(Key.MoveEnd) }
        waitForIdle()
        assertEquals(PantrixTime(23, 0), at)
        assertEquals(MIDDLE, middleOf(hour(23)))
    }

    /** A time the caller gives scrolls the columns, and nothing the picker stands in: the page stays where it is. */
    @Test
    fun a_time_the_caller_gives_scrolls_the_columns_and_not_the_page() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(PantrixTime(9, 0))
        val page = ScrollState(0)
        show {
            Column(Modifier.height(200.dp).verticalScroll(page)) {
                Picker(selected = at, onSelect = { at = it })
                Box(Modifier.size(600.dp))
            }
        }
        onNodeWithTag(hour(10)).performClick()
        waitForIdle()
        assertEquals(0, page.value, "a press keeps the page where it is")
        at = PantrixTime(20, 45)
        waitForIdle()
        assertEquals(0, page.value, "the picker is half under the page's edge, and the page stays")
        assertEquals(MIDDLE, middleOf(hour(20)))
        assertEquals(MIDDLE, middleOf(minute(45)))
    }

    /** The first value chosen stands in the middle row too, given at first or after. */
    @Test
    fun the_first_value_chosen_stands_in_the_middle_row() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(PantrixTime(0, 0))
        show { Picker(selected = at, onSelect = { at = it }) }
        assertEquals(MIDDLE, middleOf(hour(0)))
        assertEquals(MIDDLE, middleOf(minute(0)))
        at = PantrixTime(5, 5)
        waitForIdle()
        at = PantrixTime(0, 5)
        waitForIdle()
        assertEquals(MIDDLE, middleOf(hour(0)))
    }

    /**
     * A key in a page that scrolls brings a value from the middle of the column to the middle row, by the rows the
     * picker is drawn with now, after a change of its style.
     */
    @Test
    fun a_key_brings_a_value_to_the_middle_row_by_the_rows_drawn_now() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(PantrixTime(10, 0))
        var styles by mutableStateOf(pantrixStyles())
        setKeyboardContent {
            TestTheme {
                ProvidePantrixStyles(styles) {
                    Column(Modifier.height(500.dp).verticalScroll(rememberScrollState())) {
                        Picker(selected = at, onSelect = { at = it })
                        Box(Modifier.size(600.dp))
                    }
                }
            }
        }
        onNodeWithTag(hour(10)).requestFocus()
        repeat(3) { key(hour(10 + it), Key.DirectionDown) }
        assertEquals(PantrixTime(13, 0), at)
        assertEquals(MIDDLE, middleOf(hour(13)))
        styles = pantrixStyles(TimePickerStyle.override(SMALLER_ROWS))
        waitForIdle()
        onNodeWithTag(hour(13)).requestFocus()
        repeat(3) { key(hour(13 + it), Key.DirectionDown) }
        assertEquals(PantrixTime(16, 0), at)
        assertEquals(MIDDLE_OF_SMALLER_ROWS, middleOf(hour(16)))
    }

    /** Nothing chosen, a column shows its first values from its top row; a time the caller gives scrolls there. */
    @Test
    fun a_column_with_nothing_chosen_shows_its_first_values() = runComposeUiTest {
        var at by mutableStateOf<PantrixTime?>(null)
        show { Picker(selected = at, onSelect = { at = it }) }
        assertEquals(TOP_ROW, middleOf(hour(0)))
        at = PantrixTime(20, 40)
        waitForIdle()
        assertEquals(MIDDLE, middleOf(hour(20)))
        assertEquals(MIDDLE, middleOf(minute(40)))
    }

    /**
     * Nothing chosen, a column starts at the first value it takes, not at hours that cannot be chosen: nine in the top
     * row where the times start at nine. Where the first is among the last, the column is at its end.
     */
    @Test
    fun a_column_with_nothing_chosen_starts_at_the_first_value_it_takes() = runComposeUiTest {
        var from by mutableStateOf(PantrixTime(9, 0))
        var is24Hour by mutableStateOf(true)
        show {
            key(from, is24Hour) { Picker(selected = null, onSelect = {}, minTime = from, is24Hour = is24Hour) }
        }
        assertEquals(TOP_ROW, middleOf(hour(9)))
        assertEquals(TOP_ROW, middleOf(minute(0)))
        from = PantrixTime(22, 30)
        waitForIdle()
        assertEquals(MIDDLE, middleOf(hour(23)))
        assertEquals(TOP_ROW, middleOf(minute(0)))
        from = PantrixTime(14, 0)
        is24Hour = false
        waitForIdle()
        assertEquals(TOP_ROW, middleOf(hour(2)))
        assertEquals(MIDDLE, middleOf(period("pm")))
    }

    private fun ComposeUiTest.key(
        tag: String,
        key: Key
    ) {
        onNodeWithTag(tag).performKeyInput { pressKey(key) }
        waitForIdle()
    }

    private fun ComposeUiTest.tab(from: String) {
        onNodeWithTag(from).performKeyInput { pressKey(Key.Tab) }
        waitForIdle()
    }

    private fun ComposeUiTest.count(tag: String): Int =
        onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.TestTag, tag)).fetchSemanticsNodes().size

    private fun ComposeUiTest.configOf(tag: String): SemanticsConfiguration =
        onNodeWithTag(tag).fetchSemanticsNode().config

    /** How many hours the hours' column holds. */
    private fun ComposeUiTest.hours(): Int = rowsOf("Hour").size

    /** The minutes' column's values, by their tags, from the top. */
    private fun ComposeUiTest.minuteRows(): List<String> = rowsOf("Minute")

    private fun ComposeUiTest.rowsOf(part: String): List<String> = onAllNodes(
        SemanticsMatcher("a value of $part") {
            it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("$ROOT.${part}_") == true
        }
    ).fetchSemanticsNodes()
        .sortedBy { it.positionInRoot.y }
        .map { it.config[SemanticsProperties.TestTag].substringAfter("${part}_") }

    private fun ComposeUiTest.saidPolitely(): String? = onAllNodes(
        SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite),
        useUnmergedTree = true
    ).fetchSemanticsNodes().singleOrNull()?.config?.getOrNull(SemanticsProperties.ContentDescription)?.singleOrNull()

    /** How far the middle of a node is below the picker's top. */
    private fun ComposeUiTest.middleOf(tag: String): Dp {
        val top = onNodeWithTag(ROOT).getUnclippedBoundsInRoot().top
        val bounds = onNodeWithTag(tag).getUnclippedBoundsInRoot()
        return (bounds.top + bounds.bottom) / 2 - top
    }

    private companion object {
        const val KEY = "t"
        const val ROOT = "TimePicker_$KEY"

        /** The room around the columns, a name three quarters of a row, the gap and two rows and a half. */
        val MIDDLE = 12.dp + 36.dp + 4.dp + 48.dp * 2.5f

        /** Rows of 36dp, pills of 32dp and a room of 8dp around the columns: a style of smaller rows. */
        val SMALLER_ROWS = TimePickerStyle(cellSize = 36.dp, markHeight = 32.dp, padding = 8.dp)

        /** The middle row in [SMALLER_ROWS]. */
        val MIDDLE_OF_SMALLER_ROWS = 8.dp + 27.dp + 4.dp + 36.dp * 2.5f

        fun hour(value: Int) = "$ROOT.Hour_$value"

        fun minute(value: Int) = "$ROOT.Minute_$value"

        fun period(value: String) = "$ROOT.Period_$value"

        /** The top row's middle: the room around the columns, the name, the gap and half a row. */
        val TOP_ROW = 12.dp + 36.dp + 4.dp + 24.dp

        const val BEFORE = "before"
        const val AFTER = "after"
    }
}
