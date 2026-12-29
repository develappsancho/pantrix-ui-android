package com.pantrixui.android.components.date.datefilledtextfield

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.date.common.DateFieldFormat
import com.pantrixui.android.components.date.common.DatePickerPresentation
import com.pantrixui.android.components.date.common.DateTextFieldState
import com.pantrixui.android.components.date.common.FilledPickerBox
import com.pantrixui.android.components.date.common.FormDateField
import com.pantrixui.android.components.date.common.PickerFieldWords
import com.pantrixui.android.components.date.common.StateDateField
import com.pantrixui.android.components.date.common.ValueDateField
import com.pantrixui.android.components.date.common.rememberDateFieldCalendar
import com.pantrixui.android.components.date.datepicker.DatePickerColors
import com.pantrixui.android.components.date.datepicker.DatePickerStyle
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldColors
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldStyle
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.rememberToday
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * A filled text field for a day: the day is typed in digits, or chosen from a calendar that a button at the box's end
 * opens. It is [com.pantrixui.android.components.date.datetextfield.PantrixDateTextField] in a filled box.
 *
 * It is drawn as [com.pantrixui.android.components.inputs.filledtextfield.PantrixFilledTextField] is, the label inside
 * the box where it rests in the text's place while the field is empty and without the focus, and the pattern shows
 * once the label has moved up. It takes digits alone: the [format]'s mark comes in by itself as each part of the day
 * is whole, so `18102026` shows as `18.10.2026` in Turkish and `10182026` as `10/18/2026` in American English. The
 * keyboard shown is one of digits. While the box is empty it shows the pattern, `GG.AA.YYYY` in Turkish and
 * `MM/DD/YYYY` in American English, which a screen reader is told as the order of the parts. A day pasted written out
 * is read as it is written, in the [format]'s order and else with the year first as ISO 8601 has it: `2026-10-18`
 * pasted in Turkish shows as `18.10.2026`, and a year of two digits is the one of the hundred years around [today]
 * that ends in them.
 *
 * [onValueChange] is told the day the field holds each time it changes: a whole day the calendar takes, as it is
 * typed or chosen, and null while the field is empty, half typed, or holds digits that make no day or a day it does
 * not take. The field keeps what is typed itself, so a half-typed day stays on the screen while [value] is null. A
 * [value] that is a day other than the field's is written in, and a null [value] empties a field that holds a day.
 *
 * The field writes its own error under the box where what is typed is wrong: digits that make no whole day, once the
 * user has left the field; a day the calendar has not, the 31st of February; a day before [minDate] or after
 * [maxDate]; and a day [isDateEnabled] turns down. An [error] of the caller's comes first, its [supportingText] the
 * message.
 *
 * The calendar opens by its button, by Alt and ↓, and in a [readOnly] field by a press on the box, by Enter or by
 * Space too: a read-only field takes a day from the calendar alone. It opens in what [presentation] says. A day
 * pressed in it is the field's at once and closes it; Escape and a press outside close it and change nothing. Opened
 * by the keyboard, the focus goes to its chosen day, or to today, and comes back to the field as it closes.
 *
 * @param value the day the field shows, or null.
 * @param onValueChange told the field's day each time the user changes it: a day, or null for none.
 * @param modifier the modifier of the whole field: its label, its box and what is under it.
 * @param enabled whether the field can be used. One that cannot takes no focus and opens no calendar.
 * @param readOnly whether the day can only be chosen from the calendar, and not typed.
 * @param label what the field is for, inside the box: the field's name for a screen reader, and its calendar's.
 * @param placeholder shown in the box while it is empty, in the place of the pattern the field shows by itself.
 * @param supportingText help under the box. With [error] it is the message that says what to put right; without it,
 *   the field's own error takes its place while there is one.
 * @param error whether the caller finds the day wrong, as a day already taken: the field is drawn in error, and
 *   [supportingText] is the message.
 * @param leadingIcon what stands before the text. A slot does not size what is put in it.
 * @param showClearButton shows a button that empties the field, while it can be typed into and is not empty.
 * @param minDate the first day the field takes, or null for no first. Not after [maxDate].
 * @param maxDate the last day the field takes, or null for no last.
 * @param isDateEnabled whether the field takes a day between the two, or null for every day: a weekday, a day not
 *   yet booked.
 * @param firstDayOfWeek the day the calendar's weeks start on, 1 for Monday to 7 for Sunday as ISO 8601 numbers them,
 *   or null for the language's.
 * @param today the day the calendar marks as today: by default the one the screen's clock shows ([rememberToday]),
 *   which turns at midnight.
 * @param format the order the parts are typed in and the mark between them: the theme's language's and region's by
 *   default.
 * @param presentation what the calendar opens in: by default a sheet in a narrow window and a popover under the box
 *   in a wider one, chosen as it opens; or always a popover, a sheet or a dialog.
 * @param style this call's own style of the field: over every enclosing one and under the density.
 * @param colors this call's own colours of the field, in place of the theme's roles.
 * @param pickerStyle this call's own style of the calendar.
 * @param pickerColors this call's own colours of the calendar.
 * @param contentDescription what a screen reader says for the field where it has no [label].
 * @param interactionSource the field's interactions, hoisted: its focus, its hover and its presses.
 * @param tagKey the field's automation key: the field is `DateFilledTextField_<tagKey>`, its button
 *   `DateFilledTextFieldCalendar_<tagKey>`, its clear button `DateFilledTextFieldClear_<tagKey>` and its calendar
 *   `DatePicker_<tagKey>`. The field reports that the calendar opened and that a day was chosen in it, and never the
 *   day.
 * @throws IllegalArgumentException where [minDate] is after [maxDate], or [firstDayOfWeek] is not one of 1 to 7.
 */
@PantrixComponent(
    name = "DateFilledTextField",
    category = "date",
    description = "A filled text field for a day, typed in digits in the locale's order or chosen from a calendar " +
        "its button opens, with its own errors for a day it does not take.",
    keywords = ["date input", "filled date field", "birthday", "masked date", "floating label"]
)
@PantrixExample(
    title = "A birthday, typed",
    code = """
var birthday by remember { mutableStateOf<PantrixDate?>(null) }
PantrixDateFilledTextField(
    value = birthday,
    onValueChange = { birthday = it },
    label = stringResource(R.string.birthday),
    maxDate = rememberToday(),
    tagKey = "birthday"
)
"""
)
@PantrixExample(
    title = "A delivery day on a weekday, from a sheet",
    code = """
var delivery by remember { mutableStateOf<PantrixDate?>(null) }
val today = rememberToday()
PantrixDateFilledTextField(
    value = delivery,
    onValueChange = { delivery = it },
    label = stringResource(R.string.delivery_day),
    minDate = today.plusDays(1),
    maxDate = today.plusMonths(1),
    isDateEnabled = { it.dayOfWeek <= 5 },
    presentation = DatePickerPresentation.Sheet,
    tagKey = "delivery"
)
"""
)
@PantrixExample(
    title = "On a state, half typed or whole",
    code = """
val start = rememberDateTextFieldState()
PantrixDateFilledTextField(
    state = start,
    label = stringResource(R.string.start_date),
    format = DateFieldFormat.Iso,
    tagKey = "start"
)
val shown = start.date?.toString() ?: if (start.text.isEmpty()) "–" else "…"
"""
)
@Composable
public fun PantrixDateFilledTextField(
    value: PantrixDate?,
    onValueChange: (PantrixDate?) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    error: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    showClearButton: Boolean = false,
    minDate: PantrixDate? = null,
    maxDate: PantrixDate? = null,
    isDateEnabled: ((PantrixDate) -> Boolean)? = null,
    firstDayOfWeek: Int? = null,
    today: PantrixDate = rememberToday(),
    format: DateFieldFormat = DateFieldFormat.of(PantrixTheme.locale),
    presentation: DatePickerPresentation = DatePickerPresentation.Adaptive,
    style: FilledTextFieldStyle? = null,
    colors: FilledTextFieldColors? = null,
    pickerStyle: DatePickerStyle? = null,
    pickerColors: DatePickerColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    tagKey: String? = null
) {
    ValueDateField(
        component = COMPONENT,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        format = format,
        words = PickerFieldWords(
            label = label,
            placeholder = placeholder,
            supportingText = supportingText,
            error = error,
            leadingIcon = leadingIcon,
            showClearButton = showClearButton,
            contentDescription = contentDescription
        ),
        calendar = rememberDateFieldCalendar(
            minDate = minDate,
            maxDate = maxDate,
            isDateEnabled = isDateEnabled,
            firstDayOfWeek = firstDayOfWeek,
            today = today,
            style = pickerStyle,
            colors = pickerColors,
            presentation = presentation
        ),
        tagKey = tagKey,
        interactionSource = interactionSource
    ) { draw -> FilledPickerBox(COMPONENT, draw, style, colors) }
}

/**
 * A date field on a [state] its caller keeps, as [PantrixDateFilledTextField] of a value is in every other way: the
 * state's `date` is the field's day, setting it writes the day in, and its `text` tells a field that is half typed
 * from an empty one.
 *
 * @param state the digits typed and the day they make. Create it with `rememberDateTextFieldState()`.
 * @param modifier the modifier of the whole field: its label, its box and what is under it.
 * @param enabled whether the field can be used. One that cannot takes no focus and opens no calendar.
 * @param readOnly whether the day can only be chosen from the calendar, and not typed.
 * @param label what the field is for, inside the box: the field's name for a screen reader, and its calendar's.
 * @param placeholder shown in the box while it is empty, in the place of the pattern the field shows by itself.
 * @param supportingText help under the box. With [error] it is the message; without it, the field's own error takes
 *   its place while there is one.
 * @param error whether the caller finds the day wrong: the field is drawn in error, and [supportingText] is the
 *   message.
 * @param leadingIcon what stands before the text.
 * @param showClearButton shows a button that empties the field, while it can be typed into and is not empty.
 * @param minDate the first day the field takes, or null for no first. Not after [maxDate].
 * @param maxDate the last day the field takes, or null for no last.
 * @param isDateEnabled whether the field takes a day between the two, or null for every day.
 * @param firstDayOfWeek the day the calendar's weeks start on, 1 for Monday to 7 for Sunday, or null for the
 *   language's.
 * @param today the day the calendar marks as today: by default the one the screen's clock shows ([rememberToday]).
 * @param format the order the parts are typed in and the mark between them: the theme's locale's by default.
 * @param presentation what the calendar opens in: by default a sheet in a narrow window and a popover under the box
 *   in a wider one, chosen as it opens; or always a popover, a sheet or a dialog.
 * @param style this call's own style of the field.
 * @param colors this call's own colours of the field.
 * @param pickerStyle this call's own style of the calendar.
 * @param pickerColors this call's own colours of the calendar.
 * @param contentDescription what a screen reader says for the field where it has no [label].
 * @param interactionSource the field's interactions, hoisted.
 * @param tagKey the field's automation key, as [PantrixDateFilledTextField] of a value takes it.
 * @throws IllegalArgumentException where [minDate] is after [maxDate], or [firstDayOfWeek] is not one of 1 to 7.
 */
@Composable
public fun PantrixDateFilledTextField(
    state: DateTextFieldState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    error: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    showClearButton: Boolean = false,
    minDate: PantrixDate? = null,
    maxDate: PantrixDate? = null,
    isDateEnabled: ((PantrixDate) -> Boolean)? = null,
    firstDayOfWeek: Int? = null,
    today: PantrixDate = rememberToday(),
    format: DateFieldFormat = DateFieldFormat.of(PantrixTheme.locale),
    presentation: DatePickerPresentation = DatePickerPresentation.Adaptive,
    style: FilledTextFieldStyle? = null,
    colors: FilledTextFieldColors? = null,
    pickerStyle: DatePickerStyle? = null,
    pickerColors: DatePickerColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    tagKey: String? = null
) {
    StateDateField(
        component = COMPONENT,
        state = state,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        format = format,
        words = PickerFieldWords(
            label = label,
            placeholder = placeholder,
            supportingText = supportingText,
            error = error,
            leadingIcon = leadingIcon,
            showClearButton = showClearButton,
            contentDescription = contentDescription
        ),
        calendar = rememberDateFieldCalendar(
            minDate = minDate,
            maxDate = maxDate,
            isDateEnabled = isDateEnabled,
            firstDayOfWeek = firstDayOfWeek,
            today = today,
            style = pickerStyle,
            colors = pickerColors,
            presentation = presentation
        ),
        tagKey = tagKey,
        interactionSource = interactionSource
    ) { draw -> FilledPickerBox(COMPONENT, draw, style, colors) }
}

/**
 * A date field bound to a form's field: its day, its error and its name come from [field].
 *
 * The field's value is the day the date field holds, null while it holds none, and a change made to the value in code,
 * a reset among them, is written in. When the user leaves the field, the calendar not counting as leaving it, the field
 * is marked touched and checked. While it is in error its message takes the place of [supportingText], and of the date
 * field's own error. Digits that make no day the field takes hold the form, whether a day is required or not: it is not
 * submitted with half a date, and the message is the date field's own. Give the field a rule for null where a day is
 * required, and its message is shown once the user has left. The field's id is the automation key,
 * `DateFilledTextField_<id>`, and the form can send the focus here.
 *
 * @param field the form's field the date field shows and changes.
 * @param modifier the modifier of the whole field.
 * @param form given, the keyboard's action key submits the form through the button registered with it.
 * @param enabled whether the field can be used. One that cannot leaves what is typed in it out of the form's check:
 *   the field's own rules alone hold the form then.
 * @param readOnly whether the day can only be chosen from the calendar.
 * @param label what the field is for, inside the box.
 * @param placeholder shown in the box while it is empty, in the place of the pattern.
 * @param supportingText help under the box, while the field has no error to show there.
 * @param leadingIcon what stands before the text.
 * @param showClearButton shows a button that empties the field, while it can be typed into and is not empty.
 * @param minDate the first day the field takes, or null for no first. Not after [maxDate].
 * @param maxDate the last day the field takes, or null for no last.
 * @param isDateEnabled whether the field takes a day between the two, or null for every day.
 * @param firstDayOfWeek the day the calendar's weeks start on, 1 for Monday to 7 for Sunday, or null for the
 *   language's.
 * @param today the day the calendar marks as today: by default the one the screen's clock shows ([rememberToday]).
 * @param format the order the parts are typed in and the mark between them: the theme's locale's by default.
 * @param presentation what the calendar opens in: by default a sheet in a narrow window and a popover under the box
 *   in a wider one, chosen as it opens; or always a popover, a sheet or a dialog.
 * @param style this call's own style of the field.
 * @param colors this call's own colours of the field.
 * @param pickerStyle this call's own style of the calendar.
 * @param pickerColors this call's own colours of the calendar.
 * @param contentDescription what a screen reader says for the field where it has no [label].
 * @param interactionSource the field's interactions, hoisted.
 * @throws IllegalArgumentException where [minDate] is after [maxDate], or [firstDayOfWeek] is not one of 1 to 7.
 */
@Composable
public fun PantrixDateFilledTextField(
    field: FormField<PantrixDate?>,
    modifier: Modifier = Modifier,
    form: FormState? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    showClearButton: Boolean = false,
    minDate: PantrixDate? = null,
    maxDate: PantrixDate? = null,
    isDateEnabled: ((PantrixDate) -> Boolean)? = null,
    firstDayOfWeek: Int? = null,
    today: PantrixDate = rememberToday(),
    format: DateFieldFormat = DateFieldFormat.of(PantrixTheme.locale),
    presentation: DatePickerPresentation = DatePickerPresentation.Adaptive,
    style: FilledTextFieldStyle? = null,
    colors: FilledTextFieldColors? = null,
    pickerStyle: DatePickerStyle? = null,
    pickerColors: DatePickerColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null
) {
    FormDateField(
        component = COMPONENT,
        field = field,
        form = form,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        format = format,
        words = PickerFieldWords(
            label = label,
            placeholder = placeholder,
            supportingText = supportingText,
            error = false,
            leadingIcon = leadingIcon,
            showClearButton = showClearButton,
            contentDescription = contentDescription
        ),
        calendar = rememberDateFieldCalendar(
            minDate = minDate,
            maxDate = maxDate,
            isDateEnabled = isDateEnabled,
            firstDayOfWeek = firstDayOfWeek,
            today = today,
            style = pickerStyle,
            colors = pickerColors,
            presentation = presentation
        ),
        interactionSource = interactionSource
    ) { draw -> FilledPickerBox(COMPONENT, draw, style, colors) }
}

private const val COMPONENT = "DateFilledTextField"
