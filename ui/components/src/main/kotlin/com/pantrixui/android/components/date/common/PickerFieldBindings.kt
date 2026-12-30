package com.pantrixui.android.components.date.common

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.pantrixui.android.components.elements.form.ComponentRule
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.elements.form.boundTo
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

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
 * counting as leaving. Digits that make no value the field takes hold the form ([KeepsTheFormToWhatIsTyped]). Its error
 * stands in the place of the supporting text, ahead of the field's own. Its id is the automation key, and the form can
 * send the focus here. With [form] the keyboard's action submits it.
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
    KeepsTheFormToWhatIsTyped(field, kind, enabled)
    val error = field.error
    val action = remember(form) { form?.let { submitted -> KeyboardActionHandler { submitted.requestSubmit() } } }
    PickerField(
        component = component,
        kind = kind,
        modifier = modifier,
        fieldModifier = Modifier.boundTo(field),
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

/**
 * Has a form go by what is typed in the field of [kind] and not by its value alone: half a date, a day there is none of
 * and one out of the field's bounds leave the value null, as an empty field does, and the form would be sent without
 * the date. While the field is on the screen [field] is not valid with such digits, and the message is the field's own.
 *
 * A part is wrong once the user has left the field or sends the form, not as it is typed. A field that is not [enabled]
 * holds no form: the user could not put it right. A reset empties the digits too, though the value may have been null
 * all along.
 */
@Composable
private fun <T : Any> KeepsTheFormToWhatIsTyped(
    field: FormField<T?>,
    kind: PickerKind<T>,
    enabled: Boolean
) {
    val strings = PantrixTheme.strings
    val currentKind by rememberUpdatedState(kind)
    DisposableEffect(field, strings, enabled) {
        val rule = if (enabled) {
            ComponentRule<T?> { _, typing ->
                currentKind.errorOf(currentKind.read(), engaged = typing, strings = strings)
            }
        } else {
            null
        }
        field.componentRule = rule
        onDispose { if (field.componentRule === rule) field.componentRule = null }
    }
    // A message that is shown is written again where the language or what the field takes has changed, and it goes with
    // the rule of a field that is not enabled any more.
    LaunchedEffect(field, strings, kind, enabled) { if (field.error != null) field.validate() }
    LaunchedEffect(field, kind.digits) {
        // Digits can come and go with the value null all the while, which the field's value does not tell.
        launch { snapshotFlow { currentKind.typed }.drop(1).collect { field.checkAsTyped() } }
        snapshotFlow { field.resets }.drop(1).collect { currentKind.show(field.value) }
    }
}
