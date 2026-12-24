package com.pantrixui.android.components

import android.view.KeyEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.SaverScope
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
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.date.common.DateFieldFormat
import com.pantrixui.android.components.date.common.DatePickerPresentation
import com.pantrixui.android.components.date.common.DateTextFieldState
import com.pantrixui.android.components.date.datefilledtextfield.PantrixDateFilledTextField
import com.pantrixui.android.components.date.datetextfield.PantrixDateTextField
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.RegisterSubmit
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.pressAsTheWindowDoes
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * A date field: digits typed with the marks shown between the parts, the day told as it is made, the field's own
 * errors, the calendar opened by its button, by the keys and by a press on a read-only box, and the three ways to
 * bind it.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DateTextFieldTest {
    private val changes = mutableListOf<PantrixDate?>()

    /** Turkish takes the day first with points between: the marks come as each part is whole, and the day is told. */
    @Test
    fun digits_typed_show_the_marks_and_make_the_day() = runComposeUiTest {
        show(locale = PantrixLocale.Turkish) { Field() }
        field().performTextInput("18")
        assertEquals("18.", shown())
        field().performTextInput("10")
        assertEquals("18.10.", shown())
        field().performTextInput("2026")
        assertEquals("18.10.2026", shown())
        assertEquals(listOf<PantrixDate?>(PantrixDate(2026, 10, 18)), changes)
    }

    /** American English takes the month first with slashes; ISO 8601 takes the year first with hyphens. */
    @Test
    fun the_format_gives_the_order_and_the_marks() = runComposeUiTest {
        var format by mutableStateOf(DateFieldFormat.MonthDayYearSlashes)
        show { Field(format = format) }
        field().performTextInput("10182026")
        assertEquals("10/18/2026", shown())
        assertEquals(PantrixDate(2026, 10, 18), changes.last())
        format = DateFieldFormat.Iso
        waitForIdle()
        field().performTextReplacement("20261019")
        assertEquals("2026-10-19", shown())
        assertEquals(PantrixDate(2026, 10, 19), changes.last())
    }

    /**
     * Only digits get in, in any script's digits, eight at most; a paste of a written day brings its digits. The
     * keyboard's key is Done.
     */
    @Test
    fun only_eight_digits_get_in() = runComposeUiTest {
        show(locale = PantrixLocale.Turkish) { Field() }
        field().performTextInput("1a8")
        assertEquals("18.", shown())
        field().performTextReplacement("١٨.١٠.٢٠٢٦")
        assertEquals("18.10.2026", shown())
        field().performTextInput("7")
        assertEquals("18.10.2026", shown(), "a ninth digit is turned down")
        assertEquals(PantrixDate(2026, 10, 18), changes.last())
        // A keyboard that can be put away: an iPhone's number pad has no key for it.
        assertEquals(ImeAction.Done, field().fetchSemanticsNode().config[SemanticsProperties.ImeAction])
    }

    /**
     * A day pasted written out takes the field's place, read in the field's order and then with the year first; what
     * reads as no day gets in by its digits.
     */
    @Test
    fun a_pasted_day_is_read_as_it_is_written() = runComposeUiTest {
        show(locale = PantrixLocale.Turkish) { Field() }
        field().performTextReplacement("2026-10-18")
        waitForIdle()
        assertEquals("18.10.2026", shown())
        assertEquals(PantrixDate(2026, 10, 18), changes.last())
        field().performTextReplacement("1210")
        field().performTextInput("5.11.26")
        waitForIdle()
        assertEquals("05.11.2026", shown(), "a whole day pasted after digits takes their place")
        assertEquals(PantrixDate(2026, 11, 5), changes.last())

        field().performTextReplacement("10/18/2026")
        assertEquals("10.18.2026", shown(), "no day in this order, nor with the year first: its digits")
    }

    /** A day pasted between digits takes the whole field, and the caret stands after it. */
    @Test
    fun a_day_pasted_between_digits_takes_the_field() = runComposeUiTest {
        val state = DateTextFieldState()
        show { PantrixDateTextField(state = state, format = DateFieldFormat.DayMonthYearDots, tagKey = KEY) }
        field().performTextInput("1210")
        runOnIdle { state.digits.edit { selection = TextRange(2) } }
        field().performTextInput("2026-10-18")
        waitForIdle()
        assertEquals("18102026", state.text.toString())
        assertEquals(TextRange(8), state.digits.selection)
        assertEquals(PantrixDate(2026, 10, 18), state.date)
    }

    /** A letter typed between digits gets no further: the digits stay as they were, and so does the caret. */
    @Test
    fun a_letter_typed_between_digits_leaves_the_caret_where_it_was() = runComposeUiTest {
        val state = DateTextFieldState()
        show { PantrixDateTextField(state = state, format = DateFieldFormat.Iso, tagKey = KEY) }
        field().performTextInput("2026")
        runOnIdle { state.digits.edit { selection = TextRange(2) } }
        field().performTextInput("a")
        waitForIdle()
        assertEquals("2026", state.text.toString())
        assertEquals(TextRange(2), state.digits.selection)
        field().performTextInput("7")
        waitForIdle()
        assertEquals("20726", state.text.toString(), "the next digit goes where the caret stayed")
    }

    /** The field's modifier is the whole field's: `fillMaxWidth()` makes it as wide as what it stands in. */
    @Test
    fun the_modifier_sizes_the_whole_field() = runComposeUiTest {
        show(keyboard = true) {
            Box(Modifier.width(300.dp)) {
                PantrixDateTextField(value = null, onValueChange = {}, modifier = Modifier.fillMaxWidth(), tagKey = KEY)
            }
        }
        assertEquals(300.dp, field().getUnclippedBoundsInRoot().width)
    }

    /** The Arabic pack's digits are shown, and read back as the day. */
    @Test
    fun the_language_s_digits_are_shown() = runComposeUiTest {
        show(locale = PantrixLocale.Arabic) { Field() }
        field().performTextInput("18102026")
        assertEquals("١٨/١٠/٢٠٢٦", shown())
        assertEquals(PantrixDate(2026, 10, 18), changes.last())
    }

    /**
     * Part of a day is no day: null is told, and no error is shown while the field has the focus. Once the focus has
     * left, the field says the pattern it takes.
     */
    @Test
    fun part_of_a_day_is_wrong_only_once_the_field_is_left() = runComposeUiTest {
        val other = FocusRequester()
        show(locale = PantrixLocale.Turkish) {
            Column {
                Field()
                PantrixDateTextField(value = null, onValueChange = {}, modifier = Modifier.focusRequester(other))
            }
        }
        field().performTextInput("18102026")
        field().performTextReplacement("181020")
        waitForIdle()
        assertEquals(listOf(PantrixDate(2026, 10, 18), null), changes)
        assertEquals(null, errorOf(field()))
        runOnIdle { other.requestFocus() }
        waitForIdle()
        assertEquals("Tarih GG.AA.YYYY biçiminde olmalı", errorOf(field()))
    }

    /** Eight digits that name no day, a day outside the first and last, and a day turned down each have their word. */
    @Test
    fun a_day_the_field_does_not_take_says_why() = runComposeUiTest {
        var min by mutableStateOf<PantrixDate?>(PantrixDate(2026, 10, 1))
        var max by mutableStateOf<PantrixDate?>(PantrixDate(2026, 10, 31))
        show(locale = PantrixLocale.Turkish) {
            Field(minDate = min, maxDate = max, isDateEnabled = { it.dayOfWeek <= 5 })
        }
        field().performTextInput("31022026")
        assertEquals("Böyle bir gün yok", errorOf(field()))
        field().performTextReplacement("01112026")
        assertEquals("1 Eki 2026 ile 31 Eki 2026 arasında bir gün seçin", errorOf(field()))
        max = null
        waitForIdle()
        field().performTextReplacement("30092026")
        assertEquals("1 Eki 2026 ya da sonrasında bir gün seçin", errorOf(field()))
        min = null
        max = PantrixDate(2026, 10, 31)
        waitForIdle()
        field().performTextReplacement("01112026")
        assertEquals("31 Eki 2026 ya da öncesinde bir gün seçin", errorOf(field()))
        field().performTextReplacement("17102026")
        assertEquals("Bu gün seçilemez", errorOf(field()), "a Saturday")
        field().performTextReplacement("16102026")
        assertEquals(null, errorOf(field()))
        assertEquals(PantrixDate(2026, 10, 16), changes.last())
        assertTrue(changes.dropLast(1).all { it == null }, "only the day taken is told: $changes")
    }

    /** The caller's error comes first, its message the supporting text; without one the field's own is shown. */
    @Test
    fun the_caller_s_error_comes_first() = runComposeUiTest {
        var error by mutableStateOf(true)
        show(locale = PantrixLocale.Turkish) { Field(supportingText = "Bu gün dolu", error = error) }
        assertEquals("Bu gün dolu", errorOf(field()))
        field().performTextInput("31022026")
        assertEquals("Bu gün dolu", errorOf(field()))
        error = false
        waitForIdle()
        assertEquals("Böyle bir gün yok", errorOf(field()))
        field().performTextReplacement("")
        assertEquals(null, errorOf(field()), "the supporting text is help again")
    }

    /** A value from outside is written in; a null one empties a field that holds a day; a half day stays as typed. */
    @Test
    fun a_value_from_outside_is_written_in() = runComposeUiTest {
        var value by mutableStateOf<PantrixDate?>(PantrixDate(2026, 1, 2))
        show(locale = PantrixLocale.Turkish) { Field(value = { value }, onChange = { value = it }) }
        assertEquals("02.01.2026", shown())
        value = PantrixDate(2027, 3, 4)
        waitForIdle()
        assertEquals("04.03.2027", shown())
        value = null
        waitForIdle()
        assertEquals("", shown())
        field().performTextInput("1810")
        assertEquals("18.10.", shown(), "half typed, with the value null all along")
        assertEquals(null, value)
    }

    /** On a state: setting its day writes it in, its text tells half typed from empty, and clearing empties it. */
    @Test
    fun a_state_holds_the_digits_and_the_day() = runComposeUiTest {
        val state = DateTextFieldState(PantrixDate(2026, 10, 18))
        show {
            PantrixDateTextField(state = state, format = DateFieldFormat.Iso, tagKey = KEY)
        }
        assertEquals("2026-10-18", shown())
        assertEquals("20261018", state.text.toString())
        field().performTextReplacement("2026")
        waitForIdle()
        assertEquals(null, state.date)
        assertEquals("2026", state.text.toString())
        runOnIdle { state.date = PantrixDate(2025, 12, 31) }
        waitForIdle()
        assertEquals("2025-12-31", shown())
        runOnIdle { state.clear() }
        waitForIdle()
        assertEquals("", shown())
        assertEquals("", state.text.toString())
        assertEquals(null, state.date)
    }

    /** The calendar's button opens the popover; a day pressed in it is written, told and closes it. */
    @Test
    fun a_day_chosen_in_the_calendar_is_the_field_s() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        show(locale = PantrixLocale.Turkish, analytics = analytics::track) { Field() }
        onNodeWithTag("DateTextFieldCalendar_$KEY").assert(hasContentDescription("Takvimi aç")).performClick()
        waitForIdle()
        onNodeWithTag("Popover_$KEY").assertExistsNow()
        onNodeWithTag("DatePicker_$KEY.Day_2026_10_14").performClick()
        waitForIdle()
        assertEquals("14.10.2026", shown())
        assertEquals(listOf<PantrixDate?>(PantrixDate(2026, 10, 14)), changes)
        onNodeWithTag("Popover_$KEY").assertDoesNotExist()
        val ours = analytics.eventsOf("DateTextField").map { it.action }
        assertTrue(ours.containsAll(listOf("open", "select")), "the field's events: $ours")
    }

    /**
     * Alt and ↓ open the calendar from the field, with the focus on the chosen day, or today where none is chosen;
     * Escape closes it and leaves the day as it was, and Enter on a day takes it.
     */
    @Test
    fun the_keys_open_the_calendar_and_choose_in_it() = runComposeUiTest {
        lateinit var inputMode: InputModeManager
        show(locale = PantrixLocale.Turkish, keyboard = true, inputMode = { inputMode = it }) {
            Field()
        }
        field().performClick()
        runOnIdle { inputMode.requestInputMode(InputMode.Keyboard) }
        field().performKeyInput { withKeyDown(Key.AltLeft) { pressKey(Key.DirectionDown) } }
        advanceTimeBy(FRAMES)
        waitForIdle()
        onNodeWithTag("DatePicker_$KEY.Day_2026_10_20").assertIsFocused()
        onNodeWithTag("DatePicker_$KEY.Day_2026_10_20").performKeyInput { pressKey(Key.Escape) }
        advanceTimeBy(FRAMES)
        waitForIdle()
        onNodeWithTag("Popover_$KEY").assertDoesNotExist()
        field().assertIsFocused()
        assertEquals(emptyList(), changes)

        field().performTextInput("12102026")
        field().performKeyInput { withKeyDown(Key.AltLeft) { pressKey(Key.DirectionDown) } }
        advanceTimeBy(FRAMES)
        waitForIdle()
        onNodeWithTag("DatePicker_$KEY.Day_2026_10_12").assertIsFocused()
        onNodeWithTag("DatePicker_$KEY.Day_2026_10_12").performKeyInput { pressKey(Key.DirectionRight) }
        onNodeWithTag("DatePicker_$KEY.Day_2026_10_13").performKeyInput { pressKey(Key.Enter) }
        advanceTimeBy(FRAMES)
        waitForIdle()
        assertEquals("13.10.2026", shown())
        onNodeWithTag("Popover_$KEY").assertDoesNotExist()
        field().assertIsFocused()
    }

    /**
     * Only Alt and ↓ together open the calendar from a field that is typed into, as the key goes down: Alt alone,
     * ↓ alone, Enter and Space do not. A read-only field opens it by Enter, the keypad's Enter and Space as well.
     */
    @Test
    fun only_the_calendar_s_keys_open_it() = runComposeUiTest {
        var readOnly by mutableStateOf(false)
        lateinit var inputMode: InputModeManager
        show(locale = PantrixLocale.Turkish, keyboard = true, inputMode = { inputMode = it }) {
            Field(readOnly = readOnly)
        }
        field().performClick()
        runOnIdle { inputMode.requestInputMode(InputMode.Keyboard) }
        listOf(Key.AltLeft, Key.DirectionDown, Key.Enter, Key.Spacebar, Key.One).forEach { key ->
            field().performKeyInput { pressKey(key) }
            waitForIdle()
            onNodeWithTag("Popover_$KEY").assertDoesNotExist()
        }
        field().performKeyInput {
            keyDown(Key.AltLeft)
            keyDown(Key.DirectionDown)
        }
        waitForIdle()
        onNodeWithTag("Popover_$KEY").assertExists()
        field().performKeyInput {
            keyUp(Key.DirectionDown)
            keyUp(Key.AltLeft)
        }
        advanceTimeBy(FRAMES)
        onNodeWithTag("DatePicker_$KEY.Day_2026_10_20").performKeyInput { pressKey(Key.Escape) }
        advanceTimeBy(FRAMES)
        waitForIdle()
        readOnly = true
        waitForIdle()
        listOf(Key.Enter, Key.NumPadEnter, Key.Spacebar).forEach { key ->
            onNodeWithTag("Popover_$KEY").assertDoesNotExist()
            field().performKeyInput { keyDown(key) }
            waitForIdle()
            onNodeWithTag("Popover_$KEY").assertExists()
            field().performKeyInput { keyUp(key) }
            advanceTimeBy(FRAMES)
            onNodeWithTag("DatePicker_$KEY.Day_2026_10_20").performKeyInput { pressKey(Key.Escape) }
            advanceTimeBy(FRAMES)
            waitForIdle()
        }
        field().performKeyInput { pressKey(Key.One) }
        waitForIdle()
        onNodeWithTag("Popover_$KEY").assertDoesNotExist()
    }

    /**
     * The calendar's button is as big as the box makes an icon's room, and a finger reaches it from the platform's
     * touch target around it.
     */
    @Test
    fun the_calendar_s_button_has_an_icon_s_room_and_a_touch_target() = runComposeUiTest {
        show { Field() }
        val button = onNodeWithTag("DateTextFieldCalendar_$KEY")
        val style = TextFieldStyle.preset
        val room = style.iconSize.onOwnScale + style.iconPadding
        assertEquals(room, button.getUnclippedBoundsInRoot().width)
        val touch = button.fetchSemanticsNode().touchBoundsInRoot
        assertTrue(touch.width >= 48 * density.density - 0.5f, "a touch target of 48dp: ${touch.width}")
    }

    /** A read-only field takes no digits: a press on its box opens the calendar, and so do Enter and Space. */
    @Test
    fun a_read_only_field_opens_its_calendar_on_a_press() = runComposeUiTest {
        show(locale = PantrixLocale.Turkish) { Field(readOnly = true) }
        field().assert(SemanticsMatcher.keyNotDefined(SemanticsActions.SetText))
        field().performClick()
        waitForIdle()
        onNodeWithTag("Popover_$KEY").assertExistsNow()
        onNodeWithTag("DatePicker_$KEY.Day_2026_10_15").performClick()
        waitForIdle()
        assertEquals("15.10.2026", shown())
        field().performKeyInput { pressKey(Key.Spacebar) }
        waitForIdle()
        onNodeWithTag("Popover_$KEY").assertExistsNow()
    }

    /** A disabled field opens nothing: its button takes no press. One disabled while its calendar is open closes it. */
    @Test
    fun a_disabled_field_opens_no_calendar() = runComposeUiTest {
        var enabled by mutableStateOf(false)
        show { Field(enabled = enabled) }
        onNodeWithTag("DateTextFieldCalendar_$KEY").assertIsNotEnabled().performClick()
        waitForIdle()
        onNodeWithTag("Popover_$KEY").assertDoesNotExist()
        enabled = true
        waitForIdle()
        onNodeWithTag("DateTextFieldCalendar_$KEY").performClick()
        waitForIdle()
        onNodeWithTag("Popover_$KEY").assertExists()
        enabled = false
        waitForIdle()
        onNodeWithTag("Popover_$KEY").assertDoesNotExist()
    }

    /** In a sheet and in a dialog the calendar opens named after the field, and a day chosen closes either. */
    @Test
    fun the_calendar_opens_in_a_sheet_or_a_dialog() = runComposeUiTest {
        var presentation by mutableStateOf(DatePickerPresentation.Sheet)
        show(locale = PantrixLocale.Turkish) { Field(label = "Randevu", presentation = presentation) }
        listOf(DatePickerPresentation.Sheet to "Sheet_$KEY", DatePickerPresentation.Dialog to "Dialog_$KEY")
            .forEachIndexed { at, (shownIn, tag) ->
                presentation = shownIn
                waitForIdle()
                onNodeWithTag("DateTextFieldCalendar_$KEY").performClick()
                untilShown()
                onNodeWithTag(tag).assertExistsNow()
                onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Randevu")).assertExistsNow()
                onNodeWithTag("DatePicker_$KEY.Day_2026_10_${21 + at}").performClick()
                waitForIdle()
                onNodeWithTag(tag).assertDoesNotExist()
                assertEquals("${21 + at}.10.2026", shown())
                // Escape closes either, and changes nothing.
                onNodeWithTag("DateTextFieldCalendar_$KEY").performClick()
                untilShown()
                onNodeWithTag("DatePicker_$KEY.Day_2026_10_${21 + at}").requestFocus()
                pressAsTheWindowDoes("DatePicker_$KEY.Day_2026_10_${21 + at}", KeyEvent.KEYCODE_ESCAPE)
                onNodeWithTag(tag).assertDoesNotExist()
                assertEquals("${21 + at}.10.2026", shown())
            }
    }

    /** While it is empty the field shows its pattern, which a screen reader is told as the order of the parts. */
    @Test
    fun the_pattern_is_shown_and_its_order_said() = runComposeUiTest {
        show(locale = PantrixLocale.Turkish) { Field() }
        onNode(hasTestTag("DateTextField_$KEY"), useUnmergedTree = false)
            .assert(hasContentDescription("Gün, Ay, Yıl", substring = true))
        field().performTextInput("1")
        onNodeWithTag("DateTextField_$KEY").assert(hasContentDescription("Gün, Ay, Yıl", substring = true).not())
    }

    /**
     * Bound to a form: the day goes to the field's value, leaving the field checks it, and going into the calendar
     * is no leaving it.
     */
    @Test
    fun a_form_s_field_takes_the_day_and_its_error() = runComposeUiTest {
        lateinit var start: FormField<PantrixDate?>
        val other = FocusRequester()
        show {
            val form = rememberFormState()
            start = form.field<PantrixDate?>("start", initial = null, Rules.required("Gün gerekli"))
            Column {
                // The day pressed below is in the month of the calendar's today, whatever the day the test runs on.
                PantrixDateTextField(
                    field = start,
                    form = form,
                    label = "Başlangıç",
                    format = DateFieldFormat.Iso,
                    today = TODAY
                )
                PantrixDateTextField(value = null, onValueChange = {}, modifier = Modifier.focusRequester(other))
            }
        }
        onNodeWithTag("DateTextField_start").performClick()
        onNodeWithTag("DateTextFieldCalendar_start").performClick()
        waitForIdle()
        assertEquals(null, errorOf(onNodeWithTag("DateTextField_start")), "into the calendar is no leaving")
        onNodeWithTag("DatePicker_start.Day_2026_10_20").performClick()
        waitForIdle()
        assertEquals(PantrixDate(2026, 10, 20), start.value)
        onNodeWithTag("DateTextField_start").performTextReplacement("")
        runOnIdle { other.requestFocus() }
        waitForIdle()
        assertEquals("Gün gerekli", errorOf(onNodeWithTag("DateTextField_start")))
    }

    /** The filled field is the same field in a filled box: its own tag, digits and calendar. */
    @Test
    fun the_filled_field_takes_digits_and_opens_its_calendar() = runComposeUiTest {
        show {
            PantrixDateFilledTextField(
                value = null,
                onValueChange = { changes += it },
                label = "Gün",
                today = TODAY,
                format = DateFieldFormat.DayMonthYearDots,
                tagKey = KEY
            )
        }
        onNodeWithTag("DateFilledTextField_$KEY").performTextInput("18102026")
        assertEquals("18.10.2026", shown("DateFilledTextField_$KEY"))
        assertEquals(PantrixDate(2026, 10, 18), changes.last())
        onNodeWithTag("DateFilledTextFieldCalendar_$KEY").performClick()
        waitForIdle()
        onNodeWithTag("Popover_$KEY").assertExistsNow()
    }

    /** On a state of the caller's the filled field gives it the day that is typed, and shows the one it is set to. */
    @Test
    fun the_filled_field_on_a_state_types_into_it_and_follows_it() = runComposeUiTest {
        val state = DateTextFieldState()
        show { PantrixDateFilledTextField(state = state, label = "Gün", format = DateFieldFormat.Iso, tagKey = KEY) }
        onNodeWithTag("DateFilledTextField_$KEY").performTextInput("20261018")
        waitForIdle()
        assertEquals(PantrixDate(2026, 10, 18), state.date)
        runOnIdle { state.date = PantrixDate(2026, 10, 21) }
        waitForIdle()
        assertEquals("2026-10-21", shown("DateFilledTextField_$KEY"))
    }

    /**
     * A form's field shows a day set to it in code, keeps the caller's supporting text while it has no error, and its
     * keyboard's Done submits the form.
     */
    @Test
    fun a_form_s_field_shows_a_day_set_in_code_and_its_done_submits() = runComposeUiTest {
        lateinit var start: FormField<PantrixDate?>
        var submitted = 0
        show {
            val form = rememberFormState()
            start = form.field<PantrixDate?>("start", initial = null)
            form.RegisterSubmit { submitted++ }
            PantrixDateTextField(field = start, form = form, supportingText = "İlk gün", format = DateFieldFormat.Iso)
        }
        onNodeWithText("İlk gün", useUnmergedTree = true).assertExists()
        runOnIdle { start.value = PantrixDate(2026, 10, 21) }
        waitForIdle()
        assertEquals("2026-10-21", shown("DateTextField_start"))
        val node = onNodeWithTag("DateTextField_start")
        assertEquals(ImeAction.Done, node.fetchSemanticsNode().config[SemanticsProperties.ImeAction])
        node.performClick()
        node.performImeAction()
        assertEquals(1, submitted)
    }

    /** A first day that is the last day too leaves that one day to take. */
    @Test
    fun the_first_day_may_be_the_last() = runComposeUiTest {
        show(locale = PantrixLocale.Turkish) { Field(minDate = TODAY, maxDate = TODAY) }
        field().performTextInput("20102026")
        waitForIdle()
        assertEquals(TODAY, changes.last())
        assertEquals(null, errorOf(field()))
    }

    /** A state keeps its half-typed digits and its day through a save, and clearing it empties both. */
    @Test
    fun a_state_keeps_its_digits_and_its_day_and_clears_both() {
        val state = DateTextFieldState(TODAY)
        state.digits.setTextAndPlaceCursorAtEnd("2010")
        val saved = with(DateTextFieldState.Saver) { SaverScope { true }.save(state) }
        val restored = DateTextFieldState.Saver.restore(checkNotNull(saved))
        assertEquals("2010", restored?.text.toString())
        assertEquals(TODAY, restored?.date)
        restored?.clear()
        assertEquals("", restored?.text.toString())
        assertEquals(null, restored?.date)
    }

    /** The popover holds the calendar and nothing around it: the two are one size. */
    @Test
    fun the_popover_is_the_calendar_s_size() = runComposeUiTest {
        show { Field() }
        onNodeWithTag("DateTextFieldCalendar_$KEY").performClick()
        waitForIdle()
        assertEquals(
            onNodeWithTag("DatePicker_$KEY").fetchSemanticsNode().size,
            onNodeWithTag("Popover_$KEY").fetchSemanticsNode().size
        )
    }

    /** A press on the calendar's button fills its circle, and not the corners around it. */
    @Test
    fun a_press_on_the_calendar_s_button_fills_a_circle() = runComposeUiTest {
        show { Field() }
        val button = onNodeWithTag("DateTextFieldCalendar_$KEY")
        val still = button.captureToImage().toPixelMap()
        button.performTouchInput { down(center) }
        advanceTimeBy(FRAMES)
        waitForIdle()
        val pressed = button.captureToImage().toPixelMap()
        assertEquals(still[1, 1], pressed[1, 1], "the corner is outside the circle")
        assertNotEquals(still[2, still.height / 2], pressed[2, pressed.height / 2], "the circle's edge is pressed")
    }

    /** The calendar's button rings as the keys bring the focus to it. */
    @Test
    fun the_calendar_s_button_rings_as_the_keys_reach_it() = runComposeUiTest {
        lateinit var inputMode: InputModeManager
        show(keyboard = true, inputMode = { inputMode = it }) { Field() }
        val button = onNodeWithTag("DateTextFieldCalendar_$KEY")
        field().performClick()
        runOnIdle { inputMode.requestInputMode(InputMode.Keyboard) }
        waitForIdle()
        val still = onRoot().captureToImage().toPixelMap()
        field().performKeyInput { pressKey(Key.Tab) }
        waitForIdle()
        button.assertIsFocused()
        val ringed = onRoot().captureToImage().toPixelMap()
        // The ring stands outside the button, past a gap: within 4dp of its start.
        val bounds = button.fetchSemanticsNode().boundsInRoot
        val y = bounds.center.y.toInt()
        val outside = (bounds.left - 4 * density.density).toInt() until bounds.left.toInt()
        assertTrue(outside.any { x -> still[x, y] != ringed[x, y] }, "no ring around the button")
    }

    /** A read-only filled field opens its calendar on a press on its box, as the outlined one does. */
    @Test
    fun a_read_only_filled_field_opens_its_calendar_on_a_press() = runComposeUiTest {
        show {
            PantrixDateFilledTextField(
                value = null,
                onValueChange = { changes += it },
                readOnly = true,
                label = "Gün",
                today = TODAY,
                tagKey = KEY
            )
        }
        onNodeWithTag("DateFilledTextField_$KEY").performClick()
        waitForIdle()
        onNodeWithTag("Popover_$KEY").assertExistsNow()
    }

    @Composable
    private fun Field(
        value: () -> PantrixDate? = { null },
        onChange: (PantrixDate?) -> Unit = { changes += it },
        format: DateFieldFormat? = null,
        label: String? = "Day",
        supportingText: String? = null,
        error: Boolean = false,
        enabled: Boolean = true,
        readOnly: Boolean = false,
        minDate: PantrixDate? = null,
        maxDate: PantrixDate? = null,
        isDateEnabled: ((PantrixDate) -> Boolean)? = null,
        presentation: DatePickerPresentation = DatePickerPresentation.Popover
    ) {
        PantrixDateTextField(
            value = value(),
            onValueChange = onChange,
            enabled = enabled,
            readOnly = readOnly,
            label = label,
            supportingText = supportingText,
            error = error,
            minDate = minDate,
            maxDate = maxDate,
            isDateEnabled = isDateEnabled,
            today = TODAY,
            format = format ?: DateFieldFormat.of(PantrixTheme.locale),
            presentation = presentation,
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

    private fun ComposeUiTest.field() = onNodeWithTag("DateTextField_$KEY")

    /** What the field shows: its text as drawn, the marks and the language's digits among it. */
    private fun ComposeUiTest.shown(tag: String = "DateTextField_$KEY"): String =
        onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.EditableText)?.text.orEmpty()

    private fun errorOf(node: androidx.compose.ui.test.SemanticsNodeInteraction): String? =
        node.fetchSemanticsNode().config.getOrNull(SemanticsProperties.Error)

    private fun androidx.compose.ui.test.SemanticsNodeInteraction.assertExistsNow() = assertExists()
}

private const val KEY = "day"
private val TODAY = PantrixDate(2026, 10, 20)
private const val FRAMES = 500L
