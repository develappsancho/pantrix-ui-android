package com.pantrixui.android.components.date.timefilledtextfield

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.date.common.DatePickerPresentation
import com.pantrixui.android.components.date.common.FilledPickerBox
import com.pantrixui.android.components.date.common.FormTimeField
import com.pantrixui.android.components.date.common.PickerFieldWords
import com.pantrixui.android.components.date.common.StateTimeField
import com.pantrixui.android.components.date.common.TimeTextFieldState
import com.pantrixui.android.components.date.common.ValueTimeField
import com.pantrixui.android.components.date.common.timeFieldClock
import com.pantrixui.android.components.date.timepicker.TimePickerColors
import com.pantrixui.android.components.date.timepicker.TimePickerStyle
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldColors
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldStyle
import com.pantrixui.android.foundation.date.PantrixTime

/**
 * A filled text field for a time of day: the time is typed in digits, or chosen from a time picker that a button at
 * the box's end opens. It is [com.pantrixui.android.components.date.timetextfield.PantrixTimeTextField] in a filled
 * box.
 *
 * It is drawn as [com.pantrixui.android.components.inputs.filledtextfield.PantrixFilledTextField] is, the label inside
 * the box where it rests in the text's place while the field is empty and without the focus, and the pattern shows
 * once the label has moved up. It takes digits alone, four at most: the colon comes in by itself once the hour is
 * whole, so `1430` shows as `14:30`, and a first digit that cannot start an hour is an hour of one digit, so `930`
 * shows as `09:30`. The keyboard shown is one of digits. While the box is empty it shows the pattern, `SS:DD` in
 * Turkish and `HH:MM` in English, which a screen reader is told as the order of the parts. A time pasted written out
 * is read as it is written: `14:30`, `14.30`, `1430`, or `2:30 PM` with a half of the day; a second written after the
 * minute is let go.
 *
 * By a clock of twelve hours, [is24Hour] false, the hours are typed 01 to 12 and the half of the day stands in the box
 * beside them, as a button: a press on it, or Space while it holds the focus, turns it, and A and P typed in the
 * field set it.
 *
 * [onValueChange] is told the time the field holds each time it changes: a whole time the field takes, as it is
 * typed or chosen, and null while the field is empty, half typed, or holds digits that make no time or a time it does
 * not take. The field keeps what is typed itself, so a half-typed time stays on the screen while [value] is null. A
 * [value] that is a time other than the field's is written in, and a null [value] empties a field that holds a time.
 * A [value]'s second is kept while its hour and minute are not typed over; a time typed has none.
 *
 * The field writes its own error under the box where what is typed is wrong: digits that make no whole time, once the
 * user has left the field; a time the clock has not, 25 o'clock; and a time before [minTime] or after [maxTime]. An
 * [error] of the caller's comes first, its [supportingText] the message.
 *
 * The picker opens by its button, by Alt and ↓, and in a [readOnly] field by a press on the box, by Enter or by Space
 * too: a read-only field takes a time from the picker alone. It opens in what [presentation] says. A value pressed in
 * it is the field's at once and leaves it open, so that the minute can be chosen after the hour; Enter on a value,
 * Escape and a press outside close it. Opened by the keyboard, the focus goes to its chosen hour, or to the hour it is
 * now, and comes back to the field as it closes.
 *
 * @param value the time the field shows, or null.
 * @param onValueChange told the field's time each time the user changes it: a time, or null for none.
 * @param modifier the modifier of the whole field: its label, its box and what is under it.
 * @param enabled whether the field can be used. One that cannot takes no focus and opens no picker.
 * @param readOnly whether the time can only be chosen from the picker, and not typed.
 * @param label what the field is for, inside the box: the field's name for a screen reader, and its picker's.
 * @param placeholder shown in the box while it is empty, in the place of the pattern the field shows by itself.
 * @param supportingText help under the box. With [error] it is the message that says what to put right; without it,
 *   the field's own error takes its place while there is one.
 * @param error whether the caller finds the time wrong, as a time already booked: the field is drawn in error, and
 *   [supportingText] is the message.
 * @param leadingIcon what stands before the text. A slot does not size what is put in it.
 * @param showClearButton shows a button that empties the field, while it can be typed into and is not empty.
 * @param minTime the first time the field takes, or null for no first. Where it is after [maxTime], the times run
 *   past midnight, as a night's do.
 * @param maxTime the last time the field takes, or null for no last.
 * @param minuteStep how many minutes apart the picker's minutes are, 1 to 60. A minute typed between them is taken.
 * @param is24Hour whether the field and its picker count the hours of a day, 00 to 23, or by a clock of twelve hours.
 * @param presentation what the picker opens in: by default a sheet in a narrow window and a popover under the box in
 *   a wider one, chosen as it opens; or always a popover, a sheet or a dialog.
 * @param style this call's own style of the field: over every enclosing one and under the density.
 * @param colors this call's own colours of the field, in place of the theme's roles.
 * @param pickerStyle this call's own style of the picker.
 * @param pickerColors this call's own colours of the picker.
 * @param contentDescription what a screen reader says for the field where it has no [label].
 * @param interactionSource the field's interactions, hoisted: its focus, its hover and its presses.
 * @param tagKey the field's automation key: the field is `TimeFilledTextField_<tagKey>`, its button
 *   `TimeFilledTextFieldClock_<tagKey>`, its half of the day `TimeFilledTextFieldPeriod_<tagKey>`, its clear button
 *   `TimeFilledTextFieldClear_<tagKey>` and its picker `TimePicker_<tagKey>`. The field reports that the picker
 *   opened and that a value was chosen in it, and never the time.
 * @throws IllegalArgumentException where [minuteStep] is not one of 1 to 60.
 */
@PantrixComponent(
    name = "TimeFilledTextField",
    category = "date",
    description = "A filled text field for a time of day, typed in digits or chosen from a time picker its button " +
        "opens, with its own errors for a time it does not take.",
    keywords = ["time input", "filled time field", "masked time", "floating label"]
)
@PantrixExample(
    title = "A meeting's start, on the quarter hour",
    code = """
var start by remember { mutableStateOf<PantrixTime?>(null) }
PantrixTimeFilledTextField(
    value = start,
    onValueChange = { start = it },
    label = stringResource(R.string.meeting_start),
    minuteStep = 15,
    tagKey = "start"
)
"""
)
@PantrixExample(
    title = "Within working hours",
    code = """
var call by remember { mutableStateOf<PantrixTime?>(null) }
PantrixTimeFilledTextField(
    value = call,
    onValueChange = { call = it },
    label = stringResource(R.string.call_time),
    minTime = PantrixTime(9, 0),
    maxTime = PantrixTime(18, 0),
    tagKey = "call"
)
"""
)
@PantrixExample(
    title = "By a clock of twelve hours",
    code = """
var alarm by remember { mutableStateOf<PantrixTime?>(PantrixTime(7, 30)) }
PantrixTimeFilledTextField(
    value = alarm,
    onValueChange = { alarm = it },
    label = stringResource(R.string.alarm),
    is24Hour = false,
    presentation = DatePickerPresentation.Sheet,
    tagKey = "alarm"
)
"""
)
@Composable
public fun PantrixTimeFilledTextField(
    value: PantrixTime?,
    onValueChange: (PantrixTime?) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    error: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    showClearButton: Boolean = false,
    minTime: PantrixTime? = null,
    maxTime: PantrixTime? = null,
    minuteStep: Int = 1,
    is24Hour: Boolean = true,
    presentation: DatePickerPresentation = DatePickerPresentation.Adaptive,
    style: FilledTextFieldStyle? = null,
    colors: FilledTextFieldColors? = null,
    pickerStyle: TimePickerStyle? = null,
    pickerColors: TimePickerColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    tagKey: String? = null
) {
    ValueTimeField(
        component = COMPONENT,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        words = PickerFieldWords(
            label = label,
            placeholder = placeholder,
            supportingText = supportingText,
            error = error,
            leadingIcon = leadingIcon,
            showClearButton = showClearButton,
            contentDescription = contentDescription
        ),
        clock = timeFieldClock(minTime, maxTime, minuteStep, is24Hour, pickerStyle, pickerColors, presentation),
        tagKey = tagKey,
        interactionSource = interactionSource
    ) { draw -> FilledPickerBox(COMPONENT, draw, style, colors) }
}

/**
 * A time field on a [state] its caller keeps, as [PantrixTimeFilledTextField] of a value is in every other way: the
 * state's `time` is the field's time, setting it writes the time in, and its `text` tells a field that is half typed
 * from an empty one.
 *
 * @param state the digits typed and the time they make. Create it with `rememberTimeTextFieldState()`.
 * @param modifier the modifier of the whole field: its label, its box and what is under it.
 * @param enabled whether the field can be used. One that cannot takes no focus and opens no picker.
 * @param readOnly whether the time can only be chosen from the picker, and not typed.
 * @param label what the field is for, inside the box: the field's name for a screen reader, and its picker's.
 * @param placeholder shown in the box while it is empty, in the place of the pattern the field shows by itself.
 * @param supportingText help under the box. With [error] it is the message; without it, the field's own error takes
 *   its place while there is one.
 * @param error whether the caller finds the time wrong: the field is drawn in error, and [supportingText] is the
 *   message.
 * @param leadingIcon what stands before the text.
 * @param showClearButton shows a button that empties the field, while it can be typed into and is not empty.
 * @param minTime the first time the field takes, or null for no first; after [maxTime], the times run past midnight.
 * @param maxTime the last time the field takes, or null for no last.
 * @param minuteStep how many minutes apart the picker's minutes are, 1 to 60.
 * @param is24Hour whether the field and its picker count the hours of a day, or by a clock of twelve hours.
 * @param presentation what the picker opens in: by default a sheet in a narrow window and a popover under the box in
 *   a wider one, chosen as it opens; or always a popover, a sheet or a dialog.
 * @param style this call's own style of the field.
 * @param colors this call's own colours of the field.
 * @param pickerStyle this call's own style of the picker.
 * @param pickerColors this call's own colours of the picker.
 * @param contentDescription what a screen reader says for the field where it has no [label].
 * @param interactionSource the field's interactions, hoisted.
 * @param tagKey the field's automation key, as [PantrixTimeFilledTextField] of a value takes it.
 * @throws IllegalArgumentException where [minuteStep] is not one of 1 to 60.
 */
@Composable
public fun PantrixTimeFilledTextField(
    state: TimeTextFieldState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    error: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    showClearButton: Boolean = false,
    minTime: PantrixTime? = null,
    maxTime: PantrixTime? = null,
    minuteStep: Int = 1,
    is24Hour: Boolean = true,
    presentation: DatePickerPresentation = DatePickerPresentation.Adaptive,
    style: FilledTextFieldStyle? = null,
    colors: FilledTextFieldColors? = null,
    pickerStyle: TimePickerStyle? = null,
    pickerColors: TimePickerColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    tagKey: String? = null
) {
    StateTimeField(
        component = COMPONENT,
        state = state,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        words = PickerFieldWords(
            label = label,
            placeholder = placeholder,
            supportingText = supportingText,
            error = error,
            leadingIcon = leadingIcon,
            showClearButton = showClearButton,
            contentDescription = contentDescription
        ),
        clock = timeFieldClock(minTime, maxTime, minuteStep, is24Hour, pickerStyle, pickerColors, presentation),
        tagKey = tagKey,
        interactionSource = interactionSource
    ) { draw -> FilledPickerBox(COMPONENT, draw, style, colors) }
}

/**
 * A time field bound to a form's field: its time, its error and its name come from [field].
 *
 * The field's value is the time the time field holds, null while it holds none, and a change made to the value in code,
 * a reset among them, is written in. When the user leaves the field, the picker not counting as leaving it, the field
 * is marked touched and checked. While it is in error its message takes the place of [supportingText], and of the time
 * field's own error. Digits that make no time the field takes hold the form, whether a time is required or not: it is
 * not submitted with half a time, and the message is the time field's own. Give the field a rule for null where a time
 * is required, `Rules.required`, and its message is shown once the user has left. The field's id is the automation key,
 * `TimeFilledTextField_<id>`, and the form can send the focus here.
 *
 * @param field the form's field the time field shows and changes.
 * @param modifier the modifier of the whole field.
 * @param form given, the keyboard's action key submits the form through the button registered with it.
 * @param enabled whether the field can be used. One that cannot leaves what is typed in it out of the form's check:
 *   the field's own rules alone hold the form then.
 * @param readOnly whether the time can only be chosen from the picker.
 * @param label what the field is for, inside the box.
 * @param placeholder shown in the box while it is empty, in the place of the pattern.
 * @param supportingText help under the box, while the field has no error to show there.
 * @param leadingIcon what stands before the text.
 * @param showClearButton shows a button that empties the field, while it can be typed into and is not empty.
 * @param minTime the first time the field takes, or null for no first; after [maxTime], the times run past midnight.
 * @param maxTime the last time the field takes, or null for no last.
 * @param minuteStep how many minutes apart the picker's minutes are, 1 to 60.
 * @param is24Hour whether the field and its picker count the hours of a day, or by a clock of twelve hours.
 * @param presentation what the picker opens in: by default a sheet in a narrow window and a popover under the box in
 *   a wider one, chosen as it opens; or always a popover, a sheet or a dialog.
 * @param style this call's own style of the field.
 * @param colors this call's own colours of the field.
 * @param pickerStyle this call's own style of the picker.
 * @param pickerColors this call's own colours of the picker.
 * @param contentDescription what a screen reader says for the field where it has no [label].
 * @param interactionSource the field's interactions, hoisted.
 * @throws IllegalArgumentException where [minuteStep] is not one of 1 to 60.
 */
@Composable
public fun PantrixTimeFilledTextField(
    field: FormField<PantrixTime?>,
    modifier: Modifier = Modifier,
    form: FormState? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    showClearButton: Boolean = false,
    minTime: PantrixTime? = null,
    maxTime: PantrixTime? = null,
    minuteStep: Int = 1,
    is24Hour: Boolean = true,
    presentation: DatePickerPresentation = DatePickerPresentation.Adaptive,
    style: FilledTextFieldStyle? = null,
    colors: FilledTextFieldColors? = null,
    pickerStyle: TimePickerStyle? = null,
    pickerColors: TimePickerColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null
) {
    FormTimeField(
        component = COMPONENT,
        field = field,
        form = form,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        words = PickerFieldWords(
            label = label,
            placeholder = placeholder,
            supportingText = supportingText,
            error = false,
            leadingIcon = leadingIcon,
            showClearButton = showClearButton,
            contentDescription = contentDescription
        ),
        clock = timeFieldClock(minTime, maxTime, minuteStep, is24Hour, pickerStyle, pickerColors, presentation),
        interactionSource = interactionSource
    ) { draw -> FilledPickerBox(COMPONENT, draw, style, colors) }
}

private const val COMPONENT = "TimeFilledTextField"
