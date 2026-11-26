package com.pantrixui.android.components.date.common

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.pantrixui.android.foundation.date.PantrixDate

/**
 * What a date field holds, for a caller that keeps it itself: the digits typed into it so far, and the day they make.
 *
 * [date] is the day the field takes: null while the field is empty, while what is typed is no whole day, names no
 * day of the calendar, or is a day the field does not take. Setting it writes the day into the field, which shows it
 * as its format writes it; setting it to null empties the field. A state the field is not drawing at the time keeps
 * the day, and the field writes it once it is drawn.
 *
 * Create it with [rememberDateTextFieldState], which keeps it across a configuration change and a process that is
 * brought back.
 *
 * @param initial the day the field starts with, or null for an empty one.
 */
@Stable
public class DateTextFieldState(initial: PantrixDate? = null) {
    /** The digits as typed, `0` to `9` and with no marks between them: what the text field underneath holds. */
    internal val digits: TextFieldState = TextFieldState()

    /** The day the field takes, or null: see the class. */
    public var date: PantrixDate? by mutableStateOf(initial)

    /**
     * The digits typed so far, without the marks the field shows between the parts: `1810` for `18.10.`. It tells a
     * field that is half typed from an empty one, where [date] is null for both.
     */
    public val text: CharSequence get() = digits.text

    /** Empties the field: no digit is left, and no day. */
    public fun clear() {
        digits.clearText()
        date = null
    }

    /** How a state is kept: its digits, and its day as ISO 8601 writes it. */
    public companion object {
        /** The saver [rememberDateTextFieldState] keeps a state with. */
        public val Saver: Saver<DateTextFieldState, Any> = listSaver(
            save = { state -> listOf(state.digits.text.toString(), state.date?.toString().orEmpty()) },
            restore = { saved ->
                val (typed, day) = saved
                DateTextFieldState(day.takeIf { it.isNotEmpty() }?.let(PantrixDate::parse)).apply {
                    digits.edit { replace(0, length, typed) }
                }
            }
        )
    }
}

/**
 * A [DateTextFieldState] that lasts as the screen does, a configuration change and a process brought back included.
 *
 * @param initial the day the field starts with, or null for an empty one. It is read once, when the state is made.
 */
@Composable
public fun rememberDateTextFieldState(initial: PantrixDate? = null): DateTextFieldState =
    rememberSaveable(saver = DateTextFieldState.Saver) { DateTextFieldState(initial) }
