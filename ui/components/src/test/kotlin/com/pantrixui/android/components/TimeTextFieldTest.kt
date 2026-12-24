package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.height
import com.pantrixui.android.components.date.common.DatePickerPresentation
import com.pantrixui.android.components.date.common.TimeTextFieldState
import com.pantrixui.android.components.date.timefilledtextfield.PantrixTimeFilledTextField
import com.pantrixui.android.components.date.timetextfield.PantrixTimeTextField
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.RegisterSubmit
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.date.LocalPantrixClock
import com.pantrixui.android.foundation.date.PantrixClock
import com.pantrixui.android.foundation.date.PantrixTime
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/**
 * PantrixTimeTextField: digits typed with the colon coming by itself, the field's own errors, a clock of twelve hours
 * with its half of the day in the box, and the picker its button opens.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TimeTextFieldTest {
    private val changes = mutableListOf<PantrixTime?>()

    /** The colon comes as the hour is whole, and a whole time is told. */
    @Test
    fun the_colon_comes_after_the_hour() = runComposeUiTest {
        show { Field() }
        field().performTextInput("14")
        assertEquals("14:", shown())
        field().performTextInput("30")
        waitForIdle()
        assertEquals("14:30", shown())
        assertEquals(PantrixTime(14, 30), changes.last())
        field().performTextInput("5")
        assertEquals("14:30", shown(), "a fifth digit is turned down")
    }

    /** A first digit that cannot start an hour is an hour of one digit: 9 is 09, by either clock. */
    @Test
    fun a_first_digit_that_starts_no_hour_is_an_hour_of_one() = runComposeUiTest {
        var is24Hour by mutableStateOf(true)
        val state = TimeTextFieldState()
        show { PantrixTimeTextField(state = state, is24Hour = is24Hour, tagKey = KEY) }
        field().performTextInput("9")
        assertEquals("09:", shown())
        field().performTextInput("30")
        waitForIdle()
        assertEquals(PantrixTime(9, 30), state.time)
        field().performTextReplacement("")
        field().performTextInput("2")
        assertEquals("2", shown(), "by 24 hours, 2 starts 20 to 23")
        field().performTextReplacement("")
        field().performTextInput("3")
        assertEquals("03:", shown(), "and 3 starts none")
        assertEquals(TextRange(2), state.digits.selection, "the caret after the hour")
        is24Hour = false
        waitForIdle()
        field().performTextReplacement("")
        field().performTextInput("2")
        assertEquals("02:", shown(), "by twelve, 2 starts no hour of two digits")
    }

    /** Digits that make no time say so; a half-typed time says the pattern once the user has left the field. */
    @Test
    fun the_field_says_what_is_wrong() = runComposeUiTest {
        val other = FocusRequester()
        show(locale = PantrixLocale.Turkish) {
            Column {
                Field()
                PantrixTimeTextField(value = null, onValueChange = {}, modifier = Modifier.focusRequester(other))
            }
        }
        field().performTextInput("2500")
        waitForIdle()
        assertEquals("Böyle bir saat yok", errorOf(field()))
        assertEquals(null, changes.lastOrNull())
        field().performTextReplacement("14")
        waitForIdle()
        assertEquals(null, errorOf(field()), "not while it is typed")
        runOnIdle { other.requestFocus() }
        waitForIdle()
        assertEquals("Saat SS:DD biçiminde olmalı", errorOf(field()))
    }

    /** A time outside the first and the last is wrong, and is no value; past midnight, a night's hours are taken. */
    @Test
    fun the_first_and_the_last_time_bound_what_is_taken() = runComposeUiTest {
        var first by mutableStateOf(PantrixTime(9, 0))
        var last by mutableStateOf(PantrixTime(18, 0))
        var onlyFirst by mutableStateOf(false)
        var onlyLast by mutableStateOf(false)
        show(locale = PantrixLocale.Turkish) {
            Field(minTime = first.takeUnless { onlyLast }, maxTime = last.takeUnless { onlyFirst })
        }
        field().performTextInput("0800")
        waitForIdle()
        assertEquals("09:00 ile 18:00 arasında bir saat seçin", errorOf(field()))
        assertEquals(emptyList(), changes)
        field().performTextReplacement("1800")
        waitForIdle()
        assertEquals(null, errorOf(field()))
        assertEquals(PantrixTime(18, 0), changes.last())
        first = PantrixTime(22, 0)
        last = PantrixTime(6, 0)
        field().performTextReplacement("2330")
        waitForIdle()
        assertEquals(PantrixTime(23, 30), changes.last(), "past midnight")
        field().performTextReplacement("1200")
        waitForIdle()
        assertEquals("22:00 ile 06:00 arasında bir saat seçin", errorOf(field()))
        onlyFirst = true
        waitForIdle()
        assertEquals("22:00 ya da sonrasında bir saat seçin", errorOf(field()), "a first and no last")
        onlyFirst = false
        onlyLast = true
        waitForIdle()
        assertEquals("06:00 ya da öncesinde bir saat seçin", errorOf(field()), "a last and no first")
    }

    /** A value from outside is written in, its second kept until the time is typed over. */
    @Test
    fun a_value_from_outside_is_written_in() = runComposeUiTest {
        var value by mutableStateOf<PantrixTime?>(PantrixTime(7, 5, 30))
        show { Field(value = { value }) }
        assertEquals("07:05", shown())
        value = PantrixTime(16, 45)
        waitForIdle()
        assertEquals("16:45", shown())
        value = null
        waitForIdle()
        assertEquals("", shown())
    }

    /** An empty field of twelve hours is before noon: typed from nothing, its time is a morning's. */
    @Test
    fun an_empty_twelve_hour_field_is_before_noon_until_turned() = runComposeUiTest {
        show { Field(is24Hour = false) }
        "0230".forEach { digit -> field().performTextInput("$digit") }
        waitForIdle()
        assertEquals(PantrixTime(2, 30), changes.last())
        assertEquals("AM", period())
    }

    /**
     * By a clock of twelve hours the half of the day stands in the box: a value's is written there, a press turns it,
     * and A and P set it.
     */
    @Test
    fun a_clock_of_twelve_hours_shows_its_half_of_the_day() = runComposeUiTest {
        show(keyboard = true) { Field(value = { PantrixTime(14, 30) }, is24Hour = false) }
        assertEquals("02:30", shown())
        assertEquals("PM", stateOf(onNodeWithTag("TimeTextFieldPeriod_$KEY")))
        onNodeWithTag("TimeTextFieldPeriod_$KEY").performClick()
        waitForIdle()
        assertEquals("AM", stateOf(onNodeWithTag("TimeTextFieldPeriod_$KEY")))
        assertEquals(PantrixTime(2, 30), changes.last())
        field().performClick()
        field().performKeyInput { pressKey(Key.P) }
        waitForIdle()
        assertEquals(PantrixTime(14, 30), changes.last())
        assertEquals("02:30", shown(), "P is no digit")
        // Other keys are the field's: Backspace takes a digit away, and leaves the half of the day as it is.
        field().performKeyInput { pressKey(Key.Backspace) }
        waitForIdle()
        assertEquals("02:3", shown())
        assertEquals("PM", period())
        field().performTextInput("0")
        field().performKeyInput { pressKey(Key.A) }
        waitForIdle()
        assertEquals(PantrixTime(2, 30), changes.last())
        assertEquals("AM", period())
        field().performTextReplacement("")
        "1300".forEach { digit -> field().performTextInput("$digit") }
        waitForIdle()
        assertEquals("There is no such time", errorOf(field()), "a twelve-hour clock has no 13 typed")
        field().performTextReplacement("13:00")
        waitForIdle()
        assertEquals("01:00", shown(), "13:00 pasted is one after noon")
        assertEquals(PantrixTime(13, 0), changes.last())
    }

    /**
     * A time pasted into a field of twelve hours takes the half it says; with none said, an hour of one to twelve is of
     * the half the box shows, and an hour past it after noon. Noon is after it.
     */
    @Test
    fun a_twelve_hour_field_takes_the_half_a_paste_says_or_keeps_its_own() = runComposeUiTest {
        var value by mutableStateOf<PantrixTime?>(PantrixTime(12, 0))
        show { Field(value = { value }, is24Hour = false) }
        assertEquals("12:00", shown())
        assertEquals("PM", period(), "noon is after noon")
        val cases = listOf(
            "1:15" to PantrixTime(13, 15),
            "12:30 AM" to PantrixTime(0, 30),
            "1:15" to PantrixTime(1, 15),
            "13:00" to PantrixTime(13, 0),
            "12:30 PM" to PantrixTime(12, 30),
            "0:30" to PantrixTime(0, 30),
            "2:30 PM" to PantrixTime(14, 30)
        )
        cases.forEach { (pasted, time) ->
            field().performTextReplacement(pasted)
            waitForIdle()
            assertEquals(time, changes.last(), pasted)
        }
        value = PantrixTime(0, 5)
        waitForIdle()
        assertEquals("12:05", shown())
        assertEquals("AM", period(), "midnight is before noon")
    }

    /**
     * The half of the day is a button named for the two halves, with the one it is as its state, as tall as the
     * clock's button; it cannot be pressed in a read-only field or a disabled one.
     */
    @Test
    fun the_half_of_the_day_is_a_button_named_for_the_two() = runComposeUiTest {
        var readOnly by mutableStateOf(false)
        var enabled by mutableStateOf(true)
        show {
            PantrixTimeTextField(
                value = PantrixTime(9, 0),
                onValueChange = { changes += it },
                readOnly = readOnly,
                enabled = enabled,
                is24Hour = false,
                tagKey = KEY
            )
        }
        val half = onNodeWithTag("TimeTextFieldPeriod_$KEY")
        val name = half.fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription)
        assertEquals(listOf("AM/PM"), name)
        assertEquals("AM", period())
        val clock = onNodeWithTag("TimeTextFieldClock_$KEY").getUnclippedBoundsInRoot()
        assertEquals(clock.height, half.getUnclippedBoundsInRoot().height, "as tall as the clock's button")
        half.assertIsEnabled()
        readOnly = true
        waitForIdle()
        half.assertIsNotEnabled()
        readOnly = false
        enabled = false
        waitForIdle()
        half.assertIsNotEnabled()
    }

    /** The half of the day rings as the keys bring the focus to it, as the clock's button does. */
    @Test
    fun the_half_of_the_day_rings_as_the_keys_reach_it() = runComposeUiTest {
        lateinit var inputMode: InputModeManager
        show(keyboard = true, inputMode = { inputMode = it }) { Field(is24Hour = false) }
        val half = onNodeWithTag("TimeTextFieldPeriod_$KEY")
        field().performClick()
        runOnIdle { inputMode.requestInputMode(InputMode.Keyboard) }
        waitForIdle()
        val still = onRoot().captureToImage().toPixelMap()
        field().performKeyInput { pressKey(Key.Tab) }
        waitForIdle()
        half.assertIsFocused()
        val ringed = onRoot().captureToImage().toPixelMap()
        // The ring stands outside the button, past a gap: within 4dp of its start.
        val bounds = half.fetchSemanticsNode().boundsInRoot
        val y = bounds.center.y.toInt()
        val outside = (bounds.left - 4 * density.density).toInt() until bounds.left.toInt()
        assertTrue(outside.any { x -> still[x, y] != ringed[x, y] }, "no ring around the half of the day")
    }

    /** The picker opens by the button; a press writes the time at once and leaves it open; dismissed, it closes. */
    @Test
    fun the_picker_writes_each_press_and_stays_open() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        show(analytics = analytics::track) { Field() }
        val now = PantrixTime.now().hour
        onNodeWithTag("TimeTextFieldClock_$KEY").performClick()
        waitForIdle()
        onNodeWithTag("Popover_$KEY").assertExistsNow()
        // With nothing chosen, the hours stand at the one it is now.
        val shown = listOf(now, PantrixTime.now().hour).distinct()
        val onShow = shown.any { onNodeWithTag("TimePicker_$KEY.Hour_$it").isShownNow() }
        assertTrue(onShow, "the hour it is now is on show")
        pressShown("TimePicker_$KEY.Hour_15")
        assertEquals("15:00", shown())
        pressShown("TimePicker_$KEY.Minute_30")
        assertEquals("15:30", shown())
        assertEquals(PantrixTime(15, 30), changes.last())
        onNodeWithTag("Popover_$KEY").assertExistsNow()
        // Escape and a press outside dismiss it, as a popover is.
        onNodeWithTag("Popover_$KEY").performSemanticsAction(SemanticsActions.Dismiss)
        waitForIdle()
        onNodeWithTag("Popover_$KEY").assertDoesNotExist()
        // The picker's own events; the field's focus coming back as it closes is told too, where a platform sends it.
        val actions = analytics.eventsOf("TimeTextField").filter { it.action != "focus" }.map { it.action }
        assertEquals(listOf("open", "select", "select"), actions)
    }

    /**
     * With nothing chosen, the picker opens at the hour of the screen's clock: one a test sets, not the device's.
     * Istanbul's and then New York's, seven hours apart: no device shows both.
     */
    @Test
    fun the_picker_opens_at_the_hour_of_the_screen_s_clock() = runComposeUiTest {
        val elevenUtc = object : Clock {
            override fun now(): Instant = Instant.parse("2026-10-23T11:05:00Z")
        }
        var clock by mutableStateOf(PantrixClock(elevenUtc) { 3.hours })
        show { CompositionLocalProvider(LocalPantrixClock provides clock) { Field() } }
        onNodeWithTag("TimeTextFieldClock_$KEY").performClick()
        waitForIdle()
        assertTrue(onNodeWithTag("TimePicker_$KEY.Hour_14").isShownNow(), "Istanbul's hour is on show")
        assertTrue(!onNodeWithTag("TimePicker_$KEY.Hour_7").isShownNow(), "New York's is not")
        onNodeWithTag("Popover_$KEY").performSemanticsAction(SemanticsActions.Dismiss)
        waitForIdle()
        clock = PantrixClock(elevenUtc) { (-4).hours }
        waitForIdle()
        onNodeWithTag("TimeTextFieldClock_$KEY").performClick()
        waitForIdle()
        assertTrue(onNodeWithTag("TimePicker_$KEY.Hour_7").isShownNow(), "New York's hour is on show")
        assertTrue(!onNodeWithTag("TimePicker_$KEY.Hour_14").isShownNow(), "Istanbul's is not")
    }

    /** At an hour the field takes no time of, the picker opens at the first it takes: nine at three in the morning. */
    @Test
    fun the_picker_opens_at_the_first_hour_taken_where_now_is_not() = runComposeUiTest {
        val midnightUtc = object : Clock {
            override fun now(): Instant = Instant.parse("2026-10-23T00:05:00Z")
        }
        show {
            CompositionLocalProvider(LocalPantrixClock provides PantrixClock(midnightUtc) { 3.hours }) {
                Field(minTime = PantrixTime(9, 0), maxTime = PantrixTime(17, 0))
            }
        }
        onNodeWithTag("TimeTextFieldClock_$KEY").performClick()
        waitForIdle()
        assertTrue(onNodeWithTag("TimePicker_$KEY.Hour_9").isShownNow(), "the first hour taken is on show")
        assertTrue(!onNodeWithTag("TimePicker_$KEY.Hour_3").isShownNow(), "the hour it is now is not")
    }

    /** Opened by the keys, the focus is on the hour it is now; Enter on a value chooses it and closes the picker. */
    @Test
    fun the_keys_open_the_picker_and_enter_closes_it() = runComposeUiTest {
        lateinit var inputMode: InputModeManager
        show(keyboard = true, inputMode = { inputMode = it }) { Field() }
        field().performClick()
        runOnIdle { inputMode.requestInputMode(InputMode.Keyboard) }
        val before = PantrixTime.now().hour
        field().performKeyInput { withKeyDown(Key.AltLeft) { pressKey(Key.DirectionDown) } }
        advanceTimeBy(FRAMES)
        waitForIdle()
        val after = PantrixTime.now().hour
        val focused = listOf(before, after).map { onNodeWithTag("TimePicker_$KEY.Hour_$it") }
        assertTrue(focused.any { it.isFocusedNow() }, "the hour it is now has the focus")
        val hour = if (focused[0].isFocusedNow()) before else after
        onNodeWithTag("TimePicker_$KEY.Hour_$hour").performKeyInput { pressKey(Key.Enter) }
        advanceTimeBy(FRAMES)
        waitForIdle()
        onNodeWithTag("Popover_$KEY").assertDoesNotExist()
        assertEquals(hour, changes.last()?.hour)
        field().assertIsFocused()
    }

    /** A read-only field takes no digits: a press on its box opens the picker. */
    @Test
    fun a_read_only_field_opens_its_picker_on_a_press() = runComposeUiTest {
        show { Field(readOnly = true) }
        field().performClick()
        waitForIdle()
        onNodeWithTag("Popover_$KEY").assertExistsNow()
    }

    /** A time pasted written out is read as it is written, with its half of the day; its seconds are let go. */
    @Test
    fun a_pasted_time_is_read_as_it_is_written() = runComposeUiTest {
        var is24Hour by mutableStateOf(true)
        show(locale = PantrixLocale.Turkish) { Field(is24Hour = is24Hour) }
        val cases = mapOf(
            "2:30 PM" to "14:30",
            "14.30" to "14:30",
            "930" to "09:30",
            "14:30:15" to "14:30",
            "ÖS 2:30" to "14:30",
            "2:30 ÖÖ" to "02:30"
        )
        cases.forEach { (pasted, written) ->
            field().performTextReplacement(pasted)
            waitForIdle()
            assertEquals(written, shown(), pasted)
        }
        assertEquals(PantrixTime(2, 30), changes.last())
        field().performTextReplacement("saat 9")
        assertEquals("09:", shown(), "words other than a half of the day: its digits")
        is24Hour = false
        waitForIdle()
        field().performTextReplacement("14:30")
        waitForIdle()
        assertEquals("02:30", shown())
        assertEquals("ÖS", stateOf(onNodeWithTag("TimeTextFieldPeriod_$KEY")))
    }

    /** A state holds the digits, the half of the day and the time, through a save. */
    @Test
    fun a_state_keeps_its_digits_its_half_and_its_time() = runComposeUiTest {
        val state = TimeTextFieldState(PantrixTime(19, 15))
        show { PantrixTimeTextField(state = state, is24Hour = false, tagKey = KEY) }
        assertEquals("07:15", shown())
        field().performTextReplacement("0820")
        waitForIdle()
        assertEquals(PantrixTime(20, 20), state.time, "after noon, as the state was")
        state.clear()
        waitForIdle()
        assertEquals("", shown())
        assertEquals(null, state.time)
    }

    /** A form's field: the rule's message once the user has left, a time set in code, and Done submits. */
    @Test
    fun a_form_s_field_takes_the_time_and_its_error() = runComposeUiTest {
        lateinit var start: FormField<PantrixTime?>
        var submitted = 0
        val other = FocusRequester()
        show {
            val form = rememberFormState()
            start = form.field<PantrixTime?>("start", initial = null, Rules.required("Saat gerekli"))
            form.RegisterSubmit { submitted++ }
            Column {
                PantrixTimeTextField(field = start, form = form, label = "Başlangıç")
                PantrixTimeTextField(value = null, onValueChange = {}, modifier = Modifier.focusRequester(other))
            }
        }
        onNodeWithTag("TimeTextField_start").performClick()
        onNodeWithTag("TimeTextField_start").performTextInput("1")
        runOnIdle { other.requestFocus() }
        waitForIdle()
        assertEquals("Saat gerekli", errorOf(onNodeWithTag("TimeTextField_start")))
        runOnIdle { start.value = PantrixTime(10, 15) }
        waitForIdle()
        assertEquals("10:15", shown("TimeTextField_start"))
        val node = onNodeWithTag("TimeTextField_start")
        assertEquals(ImeAction.Done, node.fetchSemanticsNode().config[SemanticsProperties.ImeAction])
        // The focus by itself: a press on text leaves a magnifier, which Robolectric gives no surface to take down.
        node.requestFocus()
        node.performImeAction()
        assertEquals(1, submitted)
    }

    /** The filled field is the same field in a filled box: its own tag, digits and picker. */
    @Test
    fun the_filled_field_takes_digits_and_opens_its_picker() = runComposeUiTest {
        show {
            PantrixTimeFilledTextField(
                value = null,
                onValueChange = { changes += it },
                label = "Saat",
                presentation = DatePickerPresentation.Dialog,
                tagKey = KEY
            )
        }
        onNodeWithTag("TimeFilledTextField_$KEY").performTextInput("0745")
        waitForIdle()
        assertEquals("07:45", shown("TimeFilledTextField_$KEY"))
        assertEquals(PantrixTime(7, 45), changes.last())
        onNodeWithTag("TimeFilledTextFieldClock_$KEY").performClick()
        untilShown()
        onNodeWithTag("TimePicker_$KEY").assertExistsNow()
    }

    /** On a state of the caller's the filled field gives it the time that is typed, and shows the one it is set to. */
    @Test
    fun the_filled_field_on_a_state_types_into_it_and_follows_it() = runComposeUiTest {
        val state = TimeTextFieldState()
        show { PantrixTimeFilledTextField(state = state, label = "Saat", is24Hour = true, tagKey = KEY) }
        onNodeWithTag("TimeFilledTextField_$KEY").performTextInput("0745")
        waitForIdle()
        assertEquals(PantrixTime(7, 45), state.time)
        runOnIdle { state.time = PantrixTime(19, 15) }
        waitForIdle()
        assertEquals("19:15", shown("TimeFilledTextField_$KEY"))
    }

    /** The pattern is the placeholder, said as the order of the parts; the button says what it does. */
    @Test
    fun the_pattern_and_the_button_are_said() = runComposeUiTest {
        show(locale = PantrixLocale.Turkish) { Field(label = null) }
        val said = field().fetchSemanticsNode().config.getOrNull(SemanticsProperties.ContentDescription)
        assertEquals(listOf("Saat, Dakika"), said)
        val button = onNodeWithTag("TimeTextFieldClock_$KEY").fetchSemanticsNode().config
        assertEquals(listOf("Saati seç"), button.getOrNull(SemanticsProperties.ContentDescription))
    }

    @Composable
    private fun Field(
        value: () -> PantrixTime? = { null },
        label: String? = "Time",
        readOnly: Boolean = false,
        minTime: PantrixTime? = null,
        maxTime: PantrixTime? = null,
        is24Hour: Boolean = true
    ) {
        PantrixTimeTextField(
            value = value(),
            onValueChange = { changes += it },
            readOnly = readOnly,
            label = label,
            minTime = minTime,
            maxTime = maxTime,
            is24Hour = is24Hour,
            tagKey = KEY
        )
    }

    private fun ComposeUiTest.show(
        locale: PantrixLocale = PantrixLocale.English,
        keyboard: Boolean = false,
        analytics: ((PantrixUiEvent) -> Unit)? = null,
        inputMode: ((InputModeManager) -> Unit)? = null,
        content: @Composable () -> Unit
    ) {
        showIn(keyboard) {
            inputMode?.invoke(LocalInputModeManager.current)
            TestTheme(
                locale = locale,
                analytics = analytics?.let { record -> PantrixAnalytics { record(it) } } ?: PantrixAnalytics.NoOp
            ) { content() }
        }
        waitForIdle()
    }

    /** Presses the value tagged [tag] once its column has it on show: a press while the column scrolls is lost. */
    private fun ComposeUiTest.pressShown(tag: String) {
        onNodeWithTag(tag).performScrollTo()
        advanceTimeBy(FRAMES)
        waitForIdle()
        onNodeWithTag(tag).performClick()
        waitForIdle()
    }

    private fun ComposeUiTest.field() = onNodeWithTag("TimeTextField_$KEY")

    private fun ComposeUiTest.shown(tag: String = "TimeTextField_$KEY"): String =
        onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.EditableText)?.text.orEmpty()

    private fun errorOf(node: SemanticsNodeInteraction): String? =
        node.fetchSemanticsNode().config.getOrNull(SemanticsProperties.Error)

    private fun stateOf(node: SemanticsNodeInteraction): String? =
        node.fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)

    private fun ComposeUiTest.period(): String? = stateOf(onNodeWithTag("TimeTextFieldPeriod_$KEY"))

    /** Whether the node is drawn within what holds it: within its column's five rows, not scrolled away. */
    private fun SemanticsNodeInteraction.isShownNow(): Boolean = runCatching { assertIsDisplayed() }.isSuccess

    private fun SemanticsNodeInteraction.isFocusedNow(): Boolean =
        fetchSemanticsNode().config.getOrNull(SemanticsProperties.Focused) == true

    private fun SemanticsNodeInteraction.assertExistsNow() = assertExists()
}

private const val KEY = "time"
private const val FRAMES = 500L
