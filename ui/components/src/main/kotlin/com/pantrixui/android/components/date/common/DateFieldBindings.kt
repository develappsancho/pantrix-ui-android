package com.pantrixui.android.components.date.common

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.pantrixui.android.components.date.datepicker.DatePickerColors
import com.pantrixui.android.components.date.datepicker.DatePickerStyle
import com.pantrixui.android.components.date.datepicker.DayBounds
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.foundation.date.PantrixDate

/**
 * A date field's calendar from its caller's parameters. The days it takes are remembered by those parameters, so that
 * the field is asked again only when one of them changes.
 */
@Composable
internal fun rememberDateFieldCalendar(
    minDate: PantrixDate?,
    maxDate: PantrixDate?,
    isDateEnabled: ((PantrixDate) -> Boolean)?,
    firstDayOfWeek: Int?,
    today: PantrixDate,
    style: DatePickerStyle?,
    colors: DatePickerColors?,
    presentation: DatePickerPresentation
): DateFieldCalendar {
    require(minDate == null || maxDate == null || minDate <= maxDate) {
        "A date field's first day is not after its last: $minDate to $maxDate"
    }
    val bounds = remember(minDate, maxDate, isDateEnabled) { DayBounds(minDate, maxDate, isDateEnabled) }
    return DateFieldCalendar(bounds, firstDayOfWeek, today, style, colors, presentation)
}

/**
 * A date field of a [value] and a callback: it keeps a state of its own, which a new [value] writes into, and tells
 * [onValueChange] each day the user makes.
 */
@Composable
internal fun ValueDateField(
    component: String,
    value: PantrixDate?,
    onValueChange: (PantrixDate?) -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    format: DateFieldFormat,
    words: PickerFieldWords,
    calendar: DateFieldCalendar,
    tagKey: String?,
    interactionSource: MutableInteractionSource?,
    box: @Composable (PickerFieldDraw) -> Unit
) {
    val state = rememberSaveable(saver = DateTextFieldState.Saver) { DateTextFieldState(value) }
    ValuePickerField(
        component = component,
        value = value,
        onValueChange = onValueChange,
        kind = rememberDateKind(state, format, calendar),
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        words = words,
        presentation = calendar.presentation,
        tagKey = tagKey,
        interactionSource = interactionSource,
        box = box
    )
}

/** A date field on a [state] its caller keeps: the state's day is the field's, and setting it writes it in. */
@Composable
internal fun StateDateField(
    component: String,
    state: DateTextFieldState,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    format: DateFieldFormat,
    words: PickerFieldWords,
    calendar: DateFieldCalendar,
    tagKey: String?,
    interactionSource: MutableInteractionSource?,
    box: @Composable (PickerFieldDraw) -> Unit
) {
    StatePickerField(
        component = component,
        kind = rememberDateKind(state, format, calendar),
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        words = words,
        presentation = calendar.presentation,
        tagKey = tagKey,
        interactionSource = interactionSource,
        box = box
    )
}

/**
 * A date field bound to a form's [field]: the field's value is the day, a change made to it in code, a reset among
 * them, is written in, and the field is checked as the user leaves it, the calendar not counting as leaving. Its
 * error stands in the place of the supporting text, ahead of the date field's own. Its id is the automation key, and
 * the form can send the focus here. With [form] the keyboard's action submits it.
 */
@Composable
internal fun FormDateField(
    component: String,
    field: FormField<PantrixDate?>,
    form: FormState?,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    format: DateFieldFormat,
    words: PickerFieldWords,
    calendar: DateFieldCalendar,
    interactionSource: MutableInteractionSource?,
    box: @Composable (PickerFieldDraw) -> Unit
) {
    val state = rememberSaveable(field, saver = DateTextFieldState.Saver) { DateTextFieldState(field.value) }
    FormPickerField(
        component = component,
        field = field,
        form = form,
        kind = rememberDateKind(state, format, calendar),
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        words = words,
        presentation = calendar.presentation,
        interactionSource = interactionSource,
        box = box
    )
}
