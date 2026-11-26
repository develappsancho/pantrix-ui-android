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
import com.pantrixui.android.foundation.date.PantrixTime

/**
 * What a time field holds, for a caller that keeps it itself: the digits typed into it so far, and the time they make.
 *
 * [time] is the time the field takes: null while the field is empty, while what is typed is no whole time, names no
 * time of the clock, or is a time the field does not take. Setting it writes the time into the field; setting it to
 * null empties the field. A state the field is not drawing at the time keeps the time, and the field writes it once
 * it is drawn. A time's second is kept while its hour and minute are not typed over.
 *
 * Create it with [rememberTimeTextFieldState], which keeps it across a configuration change and a process that is
 * brought back.
 *
 * @param initial the time the field starts with, or null for an empty one.
 */
@Stable
public class TimeTextFieldState(initial: PantrixTime? = null) {
    /** The digits as typed, `0` to `9` and with no mark between them: what the text field underneath holds. */
    internal val digits: TextFieldState = TextFieldState()

    /**
     * Whether the digits are of the half of the day after noon, by a clock of twelve hours: before it, until a time is
     * written in or the half is turned. The field writes the state's time in as it is first drawn, its half with it.
     */
    internal var afterNoon: Boolean by mutableStateOf(false)

    /** The time the field takes, or null: see the class. */
    public var time: PantrixTime? by mutableStateOf(initial)

    /**
     * The digits typed so far, without the mark the field shows between the hour and the minute: `143` for `14:3`. It
     * tells a field that is half typed from an empty one, where [time] is null for both.
     */
    public val text: CharSequence get() = digits.text

    /** Empties the field: no digit is left, and no time. */
    public fun clear() {
        digits.clearText()
        time = null
    }

    /** How a state is kept: its digits, its half of the day, and its time as ISO 8601 writes it. */
    public companion object {
        /** The saver [rememberTimeTextFieldState] keeps a state with. */
        public val Saver: Saver<TimeTextFieldState, Any> = listSaver(
            save = { state ->
                listOf(state.digits.text.toString(), state.afterNoon.toString(), state.time?.toString().orEmpty())
            },
            restore = { saved ->
                val (typed, afterNoon, time) = saved
                TimeTextFieldState(time.takeIf { it.isNotEmpty() }?.let(PantrixTime::parse)).apply {
                    this.afterNoon = afterNoon.toBoolean()
                    digits.edit { replace(0, length, typed) }
                }
            }
        )
    }
}

/**
 * A [TimeTextFieldState] kept across recompositions, a configuration change and a process that is brought back.
 *
 * @param initial the time the field starts with, or null for an empty one.
 */
@Composable
public fun rememberTimeTextFieldState(initial: PantrixTime? = null): TimeTextFieldState =
    rememberSaveable(saver = TimeTextFieldState.Saver) { TimeTextFieldState(initial) }

/** The hours of a half of the day, by a clock of twelve hours. */
internal const val HOURS_IN_A_HALF_DAY = 12
