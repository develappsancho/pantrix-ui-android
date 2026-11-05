package com.pantrixui.android.foundation.platform

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType

/**
 * The keyboard for a field a number is typed in, with [imeAction] on a key of it.
 *
 * A field of numbers asks for [KeyboardType.Number] and, where it has something to do once the number is typed, to
 * open a page or to go on to the next field, for an [ImeAction] with it. Android's keyboard of numbers shows the
 * action on a key of its own, and a keyboard plugged in sends it with Enter. The field itself keeps out what is no
 * number, as with an `InputTransformation`: a keyboard of numbers has a sign and a separator, and one plugged in has
 * every letter.
 *
 * @param imeAction what the keyboard's action key does and shows: [ImeAction.Go], [ImeAction.Next], [ImeAction.Done].
 * @param decimal whether the number has a fraction: [KeyboardType.Decimal] in place of [KeyboardType.Number], which
 *   puts a decimal separator on the keyboard.
 */
public fun numberKeyboardOptions(
    imeAction: ImeAction = ImeAction.Default,
    decimal: Boolean = false
): KeyboardOptions = KeyboardOptions(
    keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number,
    imeAction = imeAction
)
