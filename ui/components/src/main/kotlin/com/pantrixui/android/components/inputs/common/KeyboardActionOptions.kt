package com.pantrixui.android.components.inputs.common

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.ui.text.input.ImeAction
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

/**
 * These options for a field of a value and a callback that was given [actions]: where the field is of a [singleLine]
 * and names no action, with the one the actions have a handler for, and `ImeAction.Done` where they have several and
 * that among them. Foundation hands the default action to no handler there either, and Enter would do nothing.
 */
internal fun KeyboardOptions.forActions(
    actions: KeyboardActions,
    singleLine: Boolean
): KeyboardOptions {
    val named = imeAction != ImeAction.Unspecified && imeAction != ImeAction.Default
    val action = if (named || !singleLine) null else actions.theOneToRun()
    return if (action == null) this else copy(imeAction = action)
}

/** The action these have a handler for, `ImeAction.Done` where they have several and that among them, or null. */
private fun KeyboardActions.theOneToRun(): ImeAction? {
    val handled = listOfNotNull(
        ImeAction.Done.takeIf { onDone != null },
        ImeAction.Go.takeIf { onGo != null },
        ImeAction.Next.takeIf { onNext != null },
        ImeAction.Previous.takeIf { onPrevious != null },
        ImeAction.Search.takeIf { onSearch != null },
        ImeAction.Send.takeIf { onSend != null }
    )
    return handled.singleOrNull() ?: ImeAction.Done.takeIf { it in handled }
}
