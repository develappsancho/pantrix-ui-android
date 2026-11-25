package com.pantrixui.android.components.inputs.common

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import com.pantrixui.android.components.inputs.textfield.withAnActionToSubmit

/**
 * These options for a field of [lineLimits] the caller gave a [handler] of the keyboard's action: with `ImeAction.Done`
 * where it is a field of one line that names no action, whose default action would never reach the handler. A field
 * of several lines keeps them, since there Enter starts a new line.
 */
internal fun KeyboardOptions.forAHandler(
    handler: KeyboardActionHandler?,
    lineLimits: TextFieldLineLimits
): KeyboardOptions =
    if (handler != null && lineLimits == TextFieldLineLimits.SingleLine) withAnActionToSubmit() else this
