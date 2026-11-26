package com.pantrixui.android.components.date.common

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusRequester
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState

/**
 * A field of a [value] and a callback, on the state [kind] holds: a new [value] writes into it, and [onValueChange]
 * is told each value the user makes.
 */
@Composable
internal fun <T : Any> ValuePickerField(
    component: String,
    value: T?,
    onValueChange: (T?) -> Unit,
    kind: PickerKind<T>,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    words: PickerFieldWords,
    presentation: DatePickerPresentation,
    tagKey: String?,
    interactionSource: MutableInteractionSource?,
    box: @Composable (PickerFieldDraw) -> Unit
) {
    val currentKind by rememberUpdatedState(kind)
    LaunchedEffect(kind.digits, value) { if (currentKind.value != value) currentKind.value = value }
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    PickerField(
        component = component,
        kind = kind,
        modifier = modifier,
        fieldModifier = Modifier,
        enabled = enabled,
        readOnly = readOnly,
        words = words,
        presentation = presentation,
        onReport = { currentOnValueChange(it) },
        onLeft = null,
        onKeyboardAction = null,
        tagKey = tagKey,
        interactionSource = interactionSource,
        box = box
    )
}

/**
 * A field on a state its caller keeps, which [kind] holds: the state's value is the field's, and setting it writes it
 * in.
 */
@Composable
internal fun <T : Any> StatePickerField(
    component: String,
    kind: PickerKind<T>,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    words: PickerFieldWords,
    presentation: DatePickerPresentation,
    tagKey: String?,
    interactionSource: MutableInteractionSource?,
    box: @Composable (PickerFieldDraw) -> Unit
) {
    PickerField(
        component = component,
        kind = kind,
        modifier = modifier,
        fieldModifier = Modifier,
        enabled = enabled,
        readOnly = readOnly,
        words = words,
        presentation = presentation,
        onReport = {},
        onLeft = null,
        onKeyboardAction = null,
        tagKey = tagKey,
        interactionSource = interactionSource,
        box = box
    )
}

/**
 * A field bound to a form's [field], on the state [kind] holds: the field's value is the kind's, a change made to it
 * in code, a reset among them, is written in, and the field is checked as the user leaves it, the picker not
 * counting as leaving. Its error stands in the place of the supporting text, ahead of the field's own. Its id is the
 * automation key, and the form can send the focus here. With [form] the keyboard's action submits it.
 */
@Composable
internal fun <T : Any> FormPickerField(
    component: String,
    field: FormField<T?>,
    form: FormState?,
    kind: PickerKind<T>,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    words: PickerFieldWords,
    presentation: DatePickerPresentation,
    interactionSource: MutableInteractionSource?,
    box: @Composable (PickerFieldDraw) -> Unit
) {
    val currentKind by rememberUpdatedState(kind)
    LaunchedEffect(field, kind.digits) {
        snapshotFlow { field.value }.collect { value -> if (currentKind.value != value) currentKind.value = value }
    }
    val error = field.error
    val action = remember(form) { form?.let { submitted -> KeyboardActionHandler { submitted.requestSubmit() } } }
    PickerField(
        component = component,
        kind = kind,
        modifier = modifier,
        fieldModifier = Modifier.focusRequester(field.focusRequester),
        enabled = enabled,
        readOnly = readOnly,
        words = PickerFieldWords(
            label = words.label,
            placeholder = words.placeholder,
            supportingText = error ?: words.supportingText,
            error = error != null,
            leadingIcon = words.leadingIcon,
            showClearButton = words.showClearButton,
            contentDescription = words.contentDescription
        ),
        presentation = presentation,
        onReport = field::onValueChange,
        onLeft = field::onFocusLost,
        onKeyboardAction = action,
        tagKey = field.id,
        interactionSource = interactionSource,
        box = box
    )
}
