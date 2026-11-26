package com.pantrixui.android.components.date.common

import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import com.pantrixui.android.components.date.datepicker.Calendar
import com.pantrixui.android.components.date.datepicker.Choosing
import com.pantrixui.android.components.date.datepicker.DatePickerColors
import com.pantrixui.android.components.date.datepicker.DatePickerStyle
import com.pantrixui.android.components.date.datepicker.DayBounds
import com.pantrixui.android.components.inputs.securetextfield.FocusGate
import com.pantrixui.android.components.inputs.textfield.FieldInput
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.platform.numberKeyboardOptions
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * What a date field's calendar is: the days it takes, how it is drawn, and what it opens in.
 *
 * @property bounds the days the field takes, typed or chosen.
 */
@Immutable
internal data class DateFieldCalendar(
    val bounds: DayBounds,
    val firstDayOfWeek: Int?,
    val today: PantrixDate,
    val style: DatePickerStyle?,
    val colors: DatePickerColors?,
    val presentation: DatePickerPresentation
)

/**
 * A date field's kind: [state]'s digits, which take digits alone and show the [format]'s marks between the parts,
 * and the calendar that opens from the button at the box's end.
 *
 * The field writes its own error under the box where what is typed is wrong: digits that make no whole day, once the
 * field has lost the focus, a day the calendar has not, and a day it does not take. A day chosen in the calendar
 * closes it. Opened by the keyboard, the focus goes to its chosen day, or today.
 */
@Stable
internal class DateKind(
    private val state: DateTextFieldState,
    private val format: DateFieldFormat,
    private val calendar: DateFieldCalendar
) : PickerKind<PantrixDate> {
    override val digits: TextFieldState get() = state.digits

    override var value: PantrixDate?
        get() = state.date
        set(value) {
            state.date = value
        }

    override val typed: Any get() = state.digits.text.toString()

    override val writing: Any get() = format

    override val closesOnChoice: Boolean get() = true

    override val buttonPart: String get() = "Calendar"

    override val buttonIcon: ImageVector get() = PantrixIcons.Calendar

    override fun read(): Typed<PantrixDate> = format.read(state.digits.text)

    override fun show(value: PantrixDate?) {
        state.digits.setTextAndPlaceCursorAtEnd(value?.let(format::digitsOf).orEmpty())
    }

    override fun takes(value: PantrixDate): Boolean = calendar.bounds.takes(value)

    override fun errorOf(
        typed: Typed<PantrixDate>,
        engaged: Boolean,
        strings: PantrixStrings
    ): String? = when (typed) {
        Typed.Empty -> null

        Typed.Part -> if (engaged) null else strings.dateFormat(format.pattern(strings))

        Typed.NoSuch -> strings.noSuchDay

        is Typed.Whole -> when {
            !calendar.bounds.reaches(typed.value) -> outside(calendar.bounds.min, calendar.bounds.max, strings)
            !calendar.bounds.takes(typed.value) -> strings.dayNotAllowed
            else -> null
        }
    }

    override fun pattern(strings: PantrixStrings): String = format.pattern(strings)

    override fun partsSaid(strings: PantrixStrings): String = format.partsSaid(strings)

    override fun buttonName(strings: PantrixStrings): String = strings.openCalendar

    override fun takesKey(event: KeyEvent): Boolean = false

    @Composable
    override fun input(onKeyboardAction: KeyboardActionHandler?): FieldInput =
        rememberDateInput(format, calendar.today, onKeyboardAction)

    @Composable
    override fun Picker(
        modifier: Modifier,
        tagKey: String?,
        chooses: (PantrixDate) -> Unit,
        closes: () -> Unit
    ) {
        FieldCalendar(state, calendar, tagKey, modifier, chooses)
    }

    @Composable
    override fun Beside(
        component: String,
        enabled: Boolean,
        readOnly: Boolean,
        tagKey: String?,
        iconSize: Dp,
        iconPadding: Dp,
        tint: Color,
        gate: FocusGate
    ) = Unit
}

/** The kind of a date field on [state], remembered by what it is made of. */
@Composable
internal fun rememberDateKind(
    state: DateTextFieldState,
    format: DateFieldFormat,
    calendar: DateFieldCalendar
): DateKind = remember(state, format, calendar) { DateKind(state, format, calendar) }

/**
 * How a date field takes its text: one line, digits alone, shown with the format's marks in the language's digits. Its
 * keyboard is one of digits, with a key that is done.
 */
@Composable
private fun rememberDateInput(
    format: DateFieldFormat,
    today: PantrixDate,
    onKeyboardAction: KeyboardActionHandler?
): FieldInput {
    val digits = PantrixTheme.strings.digits
    val output = remember(format, digits) { DateDigitsOutput(format, digits) }
    return FieldInput(
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = remember { numberKeyboardOptions(ImeAction.Done) },
        onKeyboardAction = onKeyboardAction,
        inputTransformation = remember(format, today) { DateDigitsInput(format, today) },
        outputTransformation = output,
        contentType = null
    )
}

/** The calendar of a date field: the field's day chosen in it, and the focus that comes in on that day or today. */
@Composable
private fun FieldCalendar(
    state: DateTextFieldState,
    calendar: DateFieldCalendar,
    tagKey: String?,
    modifier: Modifier,
    chooses: (PantrixDate) -> Unit
) {
    val chosen = state.date
    val currentChooses by rememberUpdatedState(chooses)
    Calendar(
        choosing = remember(chosen) { Choosing.OneDay(chosen) { currentChooses(it) } },
        modifier = modifier,
        bounds = calendar.bounds,
        firstDayOfWeek = calendar.firstDayOfWeek,
        enabled = true,
        today = calendar.today,
        style = calendar.style,
        colors = calendar.colors,
        tagKey = tagKey,
        focusesItsDayFirst = true
    )
}

/** What a field says of a day outside [first] and [last], as many of them as there are. */
private fun outside(
    first: PantrixDate?,
    last: PantrixDate?,
    strings: PantrixStrings
): String {
    val written = { day: PantrixDate -> strings.date(day.day, day.month, day.year) }
    return when {
        first != null && last != null -> strings.dateBetween(written(first), written(last))
        first != null -> strings.dateFrom(written(first))
        else -> strings.dateUntil(written(requireNotNull(last)))
    }
}
