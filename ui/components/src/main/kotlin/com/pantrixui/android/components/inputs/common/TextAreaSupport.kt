package com.pantrixui.android.components.inputs.common

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.input.ImeAction
import com.pantrixui.android.components.elements.form.ComponentRule
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * These options for a text area: the action is always the default one, which is a new line. A field of several lines
 * that names another action loses the key for a new line, since Android's keyboard shows the action in its place, and
 * a text area's text is made of lines.
 */
internal fun KeyboardOptions.forAnArea(): KeyboardOptions =
    if (imeAction == ImeAction.Default) this else copy(imeAction = ImeAction.Default)

/** Checks a text area's lines and its limit: at least one line, no fewer most lines than least, a positive limit. */
internal fun requireAreaLimits(
    minLines: Int,
    maxLines: Int,
    maxLength: Int?
) {
    require(minLines >= 1) { "minLines must be at least 1, was $minLines" }
    require(maxLines >= minLines) { "maxLines must be at least minLines ($minLines), was $maxLines" }
    require(maxLength == null || maxLength > 0) { "maxLength must be positive, was $maxLength" }
}

/** Whether [state]'s text is past [maxLength]: read so that only a crossing of the limit is heard, and no keystroke. */
@Composable
internal fun rememberPastTheLimit(
    state: TextFieldState,
    maxLength: Int?
): Boolean {
    val past by remember(state, maxLength) { derivedStateOf { maxLength != null && state.text.length > maxLength } }
    return past
}

/**
 * What a text area does on its submit: [onSubmit], reported. Null where there is nothing to submit, and the shortcut
 * is then left to the field.
 *
 * @param component the name the report carries, as the field's tag does.
 */
@Composable
internal fun rememberSubmit(
    component: String,
    tagKey: String?,
    onSubmit: (() -> Unit)?
): (() -> Unit)? {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val tag = rememberPantrixTestTag(component, tagKey = tagKey)
    val current by rememberUpdatedState(onSubmit)
    val submits = onSubmit != null
    return remember(component, analytics, screen, tag, submits) {
        if (submits) {
            {
                current?.invoke()
                val event = PantrixUiEvent(component = component, action = "submit", testTag = tag, screen = screen)
                analytics.track(event)
            }
        } else {
            null
        }
    }
}

/**
 * Submits on Ctrl and Enter from a hardware keyboard, and on Meta and Enter where the keyboard has a Meta key: in a
 * text area Enter alone starts a new line, so the submit takes a modifier with it. Neither key is typed. A software
 * keyboard has no such keys, and a screen with a text area gives it a button that submits as well.
 */
internal fun Modifier.submitsOnShortcut(submit: (() -> Unit)?): Modifier = if (submit == null) {
    this
} else {
    onPreviewKeyEvent { event ->
        val enter = event.key == Key.Enter || event.key == Key.NumPadEnter
        val primary = (event.isCtrlPressed || event.isMetaPressed) && !event.isAltPressed && !event.isShiftPressed
        val shortcut = enter && primary
        // The key is taken going down and coming up, so that the field types neither.
        if (shortcut && event.type == KeyEventType.KeyDown) submit()
        shortcut
    }
}

/**
 * Gives a form's field the rule of a text area's limit while the text area is on the screen: the text may pass the
 * limit as it is typed, and the field is then in error with [message], so the form is not submitted. Only a limit that
 * [TextLimit.Allow]s an edit past it brings a rule: one that blocks it keeps the text within the limit itself. A text
 * area that is not [enabled] brings none either: nobody can shorten its text. A field already in error is checked again
 * as its rule changes, so that the error of a rule that has gone does not stay.
 */
@Composable
internal fun BindsTheLimit(
    field: FormField<String>,
    maxLength: Int?,
    overLimit: TextLimit,
    message: String,
    enabled: Boolean
) {
    DisposableEffect(field, maxLength, overLimit, message, enabled) {
        val rule = if (enabled && maxLength != null && overLimit == TextLimit.Allow) {
            ComponentRule<String> { value, _ -> message.takeIf { value.length > maxLength } }
        } else {
            null
        }
        field.componentRule = rule
        if (field.error != null) field.validate()
        onDispose { if (field.componentRule === rule) field.componentRule = null }
    }
}
