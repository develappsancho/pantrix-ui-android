package com.pantrixui.android.components.date.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.date.timepicker.TimeBounds
import com.pantrixui.android.components.date.timepicker.TimePickerAround
import com.pantrixui.android.components.date.timepicker.TimePickerColors
import com.pantrixui.android.components.date.timepicker.TimePickerStyle
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.inputs.securetextfield.FocusGate
import com.pantrixui.android.components.inputs.securetextfield.staysOutOfTheWayOfTheFocus
import com.pantrixui.android.components.inputs.textfield.FieldInput
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.a11y.minTouchTarget
import com.pantrixui.android.foundation.date.LocalPantrixClock
import com.pantrixui.android.foundation.date.PantrixTime
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.platform.numberKeyboardOptions
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * What a time field's picker is: the times it takes, its minutes' step, its clock, how it is drawn, and what it
 * opens in.
 */
@Immutable
internal data class TimeFieldClock(
    val minTime: PantrixTime?,
    val maxTime: PantrixTime?,
    val minuteStep: Int,
    val is24Hour: Boolean,
    val style: TimePickerStyle?,
    val colors: TimePickerColors?,
    val presentation: DatePickerPresentation
) {
    /** The minutes of the day the field takes, from its first's to its last's. */
    val bounds: TimeBounds = TimeBounds(minTime, maxTime)
}

/**
 * A time field's kind: [state]'s digits, four at most, with a colon after the hour, and the time picker that opens
 * from the button at the box's end. By a clock of twelve hours the half of the day stands in the box beside the digits,
 * as a button that turns it, and A and P on a keyboard turn it too.
 *
 * The field writes its own error under the box where what is typed is wrong: digits that make no whole time, once the
 * field has lost the focus, a time the clock has not, and a time outside its first and last. A value chosen in the
 * picker is written in at once and leaves the picker open, so that the minute can be chosen after the hour; Enter on a
 * value closes it.
 */
@Stable
internal class TimeKind(
    private val state: TimeTextFieldState,
    private val clock: TimeFieldClock
) : PickerKind<PantrixTime> {
    override val digits: TextFieldState get() = state.digits

    override var value: PantrixTime?
        get() = state.time
        set(value) {
            state.time = value
        }

    // The half of the day is typed too, by a clock of twelve hours: a turn of it is a time typed.
    override val typed: Any get() = state.digits.text.toString() to (!clock.is24Hour && state.afterNoon)

    override val writing: Any get() = clock.is24Hour

    override val closesOnChoice: Boolean get() = false

    override val buttonPart: String get() = "Clock"

    override val buttonIcon: ImageVector get() = PantrixIcons.Clock

    override fun read(): Typed<PantrixTime> =
        readTime(state.digits.text, clock.is24Hour, state.afterNoon, second = state.time?.second ?: 0)

    override fun show(value: PantrixTime?) {
        state.digits.setTextAndPlaceCursorAtEnd(value?.let { digitsOfTime(it, clock.is24Hour) }.orEmpty())
        if (value != null) state.afterNoon = value.hour >= HOURS_IN_A_HALF_DAY
    }

    override fun takes(value: PantrixTime): Boolean = clock.bounds.takes(value.hour, value.minute)

    override fun errorOf(
        typed: Typed<PantrixTime>,
        engaged: Boolean,
        strings: PantrixStrings
    ): String? = when (typed) {
        Typed.Empty -> null
        Typed.Part -> if (engaged) null else strings.timeFormat(pattern(strings))
        Typed.NoSuch -> strings.noSuchTime
        is Typed.Whole -> if (takes(typed.value)) null else outside(clock, strings)
    }

    override fun pattern(strings: PantrixStrings): String = "${strings.hourLetters}:${strings.minuteLetters}"

    override fun partsSaid(strings: PantrixStrings): String = strings.hour + strings.listSeparator + strings.minute

    override fun buttonName(strings: PantrixStrings): String = strings.chooseTime

    override fun takesKey(event: KeyEvent): Boolean {
        val afterNoon = when (event.key) {
            Key.A -> false
            Key.P -> true
            else -> null
        }
        val takes = !clock.is24Hour && afterNoon != null
        if (takes && event.type == KeyEventType.KeyDown) state.afterNoon = afterNoon == true
        return takes
    }

    @Composable
    override fun input(onKeyboardAction: KeyboardActionHandler?): FieldInput {
        val strings = PantrixTheme.strings
        val halves = remember(strings) {
            listOf(listOf(strings.am, "AM", "A.M."), listOf(strings.pm, "PM", "P.M."))
        }
        val output = remember(strings.digits) { TimeDigitsOutput(strings.digits) }
        return FieldInput(
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = remember { numberKeyboardOptions(ImeAction.Done) },
            onKeyboardAction = onKeyboardAction,
            inputTransformation = remember(clock.is24Hour, state, halves) {
                TimeDigitsInput(clock.is24Hour, state, halves)
            },
            outputTransformation = output,
            contentType = null
        )
    }

    @Composable
    override fun Picker(
        modifier: Modifier,
        tagKey: String?,
        chooses: (PantrixTime) -> Unit,
        closes: () -> Unit
    ) {
        // Where the picker stands while nothing is chosen, and the focus comes in: the time it opens at.
        val screenClock = LocalPantrixClock.current
        val now = remember(screenClock) { screenClock.time() }
        var enterDown by remember { mutableStateOf(false) }
        TimePickerAround(
            selected = state.time,
            onSelect = chooses,
            // Enter on a value chooses it and closes the picker; one pressed on the field that opened it does not.
            modifier = modifier.onPreviewKeyEvent { event ->
                if (event.key == Key.Enter || event.key == Key.NumPadEnter) {
                    if (event.type == KeyEventType.KeyDown) enterDown = true
                    if (event.type == KeyEventType.KeyUp && enterDown) closes()
                }
                false
            },
            minTime = clock.minTime,
            maxTime = clock.maxTime,
            minuteStep = clock.minuteStep,
            is24Hour = clock.is24Hour,
            enabled = true,
            style = clock.style,
            colors = clock.colors,
            tagKey = tagKey,
            around = now
        )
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
    ) {
        if (!clock.is24Hour) {
            HalfOfTheDay(component, state, enabled && !readOnly, tagKey, iconSize + iconPadding, tint, gate)
        }
    }
}

/** The kind of a time field on [state], remembered by what it is made of. */
@Composable
internal fun rememberTimeKind(
    state: TimeTextFieldState,
    clock: TimeFieldClock
): TimeKind = remember(state, clock) { TimeKind(state, clock) }

/**
 * The half of the day of a time field of twelve hours, in the box beside the digits: its word, `AM` or `PM`, which a
 * press turns. A screen reader hears it as a button named for the two halves, with the one it is as its state.
 */
@Composable
@Suppress("LongParameterList") // The button's field, state and key, and the room, tint and gate of the clock's button.
private fun HalfOfTheDay(
    component: String,
    state: TimeTextFieldState,
    enabled: Boolean,
    tagKey: String?,
    height: Dp,
    tint: Color,
    gate: FocusGate
) {
    val strings = PantrixTheme.strings
    val platform = PantrixTheme.platform
    val words = if (state.afterNoon) strings.pm else strings.am
    val tag = rememberPantrixTestTag("${component}Period", tagKey = tagKey)
    val source = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(PantrixTheme.spacing.xs)
    val turns = { state.afterNoon = !state.afterNoon }
    Box(
        modifier = Modifier
            .pantrixTestTag(tag)
            .minTouchTarget(platform.minTouchTarget)
            .height(height)
            .focusRing(source, shape, focusRingWhereItStands(), platform.focusRingWidth)
            .clip(shape)
            .staysOutOfTheWayOfTheFocus(gate)
            .underAPointer(source, tint)
            .clickable(
                interactionSource = source,
                indication = pantrixPressIndicationWithColor(tint),
                enabled = enabled,
                role = Role.Button,
                onClick = turns
            )
            // One leaf, as the clock's button: the two halves are its name, and the one it is its state.
            .clearAndSetSemantics {
                contentDescription = strings.period
                stateDescription = words
            }
            .padding(horizontal = PantrixTheme.spacing.xs),
        contentAlignment = Alignment.Center
    ) {
        PantrixText(text = words, style = PantrixTheme.typography.label, color = tint, maxLines = 1)
    }
}

/** What a field says of a time outside its clock's first and last, as many of them as there are. */
private fun outside(
    clock: TimeFieldClock,
    strings: PantrixStrings
): String {
    val written = { time: PantrixTime -> strings.time(time.hour, time.minute, is24Hour = clock.is24Hour) }
    val first = clock.minTime
    val last = clock.maxTime
    return when {
        first != null && last != null -> strings.timeBetween(written(first), written(last))
        first != null -> strings.timeFrom(written(first))
        else -> strings.timeUntil(written(requireNotNull(last)))
    }
}
