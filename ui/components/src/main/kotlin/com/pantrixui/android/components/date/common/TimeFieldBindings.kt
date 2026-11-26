package com.pantrixui.android.components.date.common

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.pantrixui.android.components.date.timepicker.TimePickerColors
import com.pantrixui.android.components.date.timepicker.TimePickerStyle
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.foundation.date.PantrixTime

/** A time field's picker from its caller's parameters. */
@Suppress("LongParameterList") // The picker's parameters as the field's caller gives them.
internal fun timeFieldClock(
    minTime: PantrixTime?,
    maxTime: PantrixTime?,
    minuteStep: Int,
    is24Hour: Boolean,
    style: TimePickerStyle?,
    colors: TimePickerColors?,
    presentation: DatePickerPresentation
): TimeFieldClock {
    require(minuteStep in 1..MINUTES_IN_AN_HOUR) { "Minutes are 1 to 60 apart: $minuteStep" }
    return TimeFieldClock(minTime, maxTime, minuteStep, is24Hour, style, colors, presentation)
}

/**
 * A time field of a [value] and a callback: it keeps a state of its own, which a new [value] writes into, and tells
 * [onValueChange] each time the user makes.
 */
@Composable
internal fun ValueTimeField(
    component: String,
    value: PantrixTime?,
    onValueChange: (PantrixTime?) -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    words: PickerFieldWords,
    clock: TimeFieldClock,
    tagKey: String?,
    interactionSource: MutableInteractionSource?,
    box: @Composable (PickerFieldDraw) -> Unit
) {
    val state = rememberSaveable(saver = TimeTextFieldState.Saver) { TimeTextFieldState(value) }
    ValuePickerField(
        component = component,
        value = value,
        onValueChange = onValueChange,
        kind = rememberTimeKind(state, clock),
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        words = words,
        presentation = clock.presentation,
        tagKey = tagKey,
        interactionSource = interactionSource,
        box = box
    )
}

/** A time field on a [state] its caller keeps: the state's time is the field's, and setting it writes it in. */
@Composable
internal fun StateTimeField(
    component: String,
    state: TimeTextFieldState,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    words: PickerFieldWords,
    clock: TimeFieldClock,
    tagKey: String?,
    interactionSource: MutableInteractionSource?,
    box: @Composable (PickerFieldDraw) -> Unit
) {
    StatePickerField(
        component = component,
        kind = rememberTimeKind(state, clock),
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        words = words,
        presentation = clock.presentation,
        tagKey = tagKey,
        interactionSource = interactionSource,
        box = box
    )
}

/**
 * A time field bound to a form's [field]: the field's value is the time, a change made to it in code, a reset among
 * them, is written in, and the field is checked as the user leaves it, the picker not counting as leaving. Its error
 * stands in the place of the supporting text, ahead of the time field's own. Its id is the automation key, and the
 * form can send the focus here. With [form] the keyboard's action submits it.
 */
@Composable
internal fun FormTimeField(
    component: String,
    field: FormField<PantrixTime?>,
    form: FormState?,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    words: PickerFieldWords,
    clock: TimeFieldClock,
    interactionSource: MutableInteractionSource?,
    box: @Composable (PickerFieldDraw) -> Unit
) {
    val state = rememberSaveable(field, saver = TimeTextFieldState.Saver) { TimeTextFieldState(field.value) }
    FormPickerField(
        component = component,
        field = field,
        form = form,
        kind = rememberTimeKind(state, clock),
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        words = words,
        presentation = clock.presentation,
        interactionSource = interactionSource,
        box = box
    )
}

private const val MINUTES_IN_AN_HOUR = 60
