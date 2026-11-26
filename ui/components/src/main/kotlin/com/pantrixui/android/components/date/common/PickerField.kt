package com.pantrixui.android.components.date.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.inputs.securetextfield.FocusGate
import com.pantrixui.android.components.inputs.securetextfield.staysOutOfTheWayOfTheFocus
import com.pantrixui.android.components.inputs.textfield.FieldButton
import com.pantrixui.android.components.inputs.textfield.FieldInput
import com.pantrixui.android.components.inputs.textfield.FieldParts
import com.pantrixui.android.components.overlay.anchored.AnchorPlace
import com.pantrixui.android.components.overlay.anchored.PantrixAnchoredOverlay
import com.pantrixui.android.components.overlay.anchored.tellingItsPlaceTo
import com.pantrixui.android.components.overlay.dialog.PantrixDialog
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.components.overlay.popover.PopoverColors
import com.pantrixui.android.components.overlay.popover.PopoverSide
import com.pantrixui.android.components.overlay.popover.PopoverStyle
import com.pantrixui.android.components.overlay.popover.PopoverSurface
import com.pantrixui.android.components.overlay.popover.orTheme
import com.pantrixui.android.components.overlay.sheet.PantrixSheet
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.a11y.minTouchTarget
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/** What the digits of a field make: nothing, part of a value, digits that name none, or a value. */
internal sealed interface Typed<out T> {
    /** No digit. */
    data object Empty : Typed<Nothing>

    /** Fewer digits than a whole value. */
    data object Part : Typed<Nothing>

    /** Whole digits that name no value: the 31st of February, or 25 o'clock. */
    data object NoSuch : Typed<Nothing>

    /** A value: a day, a time. */
    data class Whole<T>(val value: T) : Typed<T>
}

/**
 * One kind of field a value is typed into in digits and chosen from a picker: a day, a time. It holds the field's
 * state, and says how its digits read, what is wrong with them, and what its picker and its button are.
 *
 * @param T the kind of value.
 */
@Stable
@Suppress("TooManyFunctions") // What a kind of field gives the core: its reading, its words, its picker and its keys.
internal interface PickerKind<T : Any> {
    /** The digits typed, `0` to `9` and with no marks between them. */
    val digits: TextFieldState

    /** The field's value: what it takes, or null. */
    var value: T?

    /** What is typed, compared as a whole: the digits and what stands beside them, as a time's half of the day. */
    val typed: Any

    /** What the text is written in, as a day's format: a new one writes the value in afresh. */
    val writing: Any

    /** Whether a value chosen in the picker closes it: a day does, a time's hour does not, its minute is to come. */
    val closesOnChoice: Boolean

    /** The tag's part of the button that opens the picker: `<component><buttonPart>_<key>`. */
    val buttonPart: String

    /** The picture of the button that opens the picker. */
    val buttonIcon: ImageVector

    /** What the typed digits make. */
    fun read(): Typed<T>

    /** Writes [value] in as typed: its digits, and what stands beside them; null empties the field. */
    fun show(value: T?)

    /** Whether the field takes [value]: one in its bounds. */
    fun takes(value: T): Boolean

    /** What the field says is wrong with what is typed, or null; a part said only once the user is not [engaged]. */
    fun errorOf(
        typed: Typed<T>,
        engaged: Boolean,
        strings: PantrixStrings
    ): String?

    /** The pattern the field shows while it is empty: `DD/MM/YYYY`, `HH:MM`. */
    fun pattern(strings: PantrixStrings): String

    /** The order of the parts in words, as a screen reader is told it: "Day, Month, Year". */
    fun partsSaid(strings: PantrixStrings): String

    /** What the button that opens the picker is called. */
    fun buttonName(strings: PantrixStrings): String

    /** Takes a key pressed in the text field that is the kind's own, as a time's A and P: true where it took it. */
    fun takesKey(event: KeyEvent): Boolean

    /** How the field takes its text. */
    @Composable
    fun input(onKeyboardAction: KeyboardActionHandler?): FieldInput

    /** The picker, its value the field's, handing [chooses] each value chosen in it; [closes] closes it. */
    @Composable
    fun Picker(
        modifier: Modifier,
        tagKey: String?,
        chooses: (T) -> Unit,
        closes: () -> Unit
    )

    /**
     * What stands in the box between the text and the button: a time's half of the day, by a clock of twelve hours. A
     * press on it with a pointer leaves the caret in the field, as one on the button does, by [gate].
     */
    @Composable
    @Suppress("LongParameterList") // Where it stands, as the button: the field, its key, the icon's room and tint.
    fun Beside(
        component: String,
        enabled: Boolean,
        readOnly: Boolean,
        tagKey: String?,
        iconSize: Dp,
        iconPadding: Dp,
        tint: Color,
        gate: FocusGate
    )
}

/** What the caller put around a field's text: its words, its icon, its clear button and its error. */
@Immutable
internal class PickerFieldWords(
    val label: String?,
    val placeholder: String?,
    val supportingText: String?,
    val error: Boolean,
    val leadingIcon: (@Composable () -> Unit)?,
    val showClearButton: Boolean,
    val contentDescription: String?
)

/**
 * What a field's box is drawn with, by whichever box draws it: the text field's state, what stands around its text,
 * the picker's button for the box's end, and [boxModifier] for the box alone, which tells the picker's popover where
 * the box stands.
 */
@Suppress("LongParameterList") // What one box is drawn with: the field's state, words, input, button and place.
internal class PickerFieldDraw(
    val state: TextFieldState,
    val modifier: Modifier,
    val enabled: Boolean,
    val readOnly: Boolean,
    val error: Boolean,
    val parts: FieldParts,
    val input: FieldInput,
    val tagKey: String?,
    val interactionSource: MutableInteractionSource,
    val button: FieldButton,
    val boxModifier: Modifier
)

/**
 * A field a value is typed into in digits or chosen from a picker, whichever box draws it and whatever [kind] of value
 * it takes: a text field on the kind's digits, with a button at the box's end that opens the picker.
 *
 * The digits and the value are kept in step both ways. What is typed makes the field's value: the value the digits
 * name where the field takes it, and null for anything else, and a change of it is handed to [onReport]. A value set
 * on the kind from outside, and a value chosen in the picker, is written in.
 *
 * The field writes its own error under the box where what is typed is wrong, as the [kind] says. The caller's
 * [PickerFieldWords.error] comes first: with it, its supporting text is the message, and the field's own only where it
 * has none.
 *
 * The picker opens by its button, by Alt and ↓, and in a read-only field by a press on the box or by Enter or Space.
 * A value chosen in it is the field's at once; it closes the picker where the kind says so. Escape and a press outside
 * close it and change nothing.
 *
 * @param component the name the field's tag and its events carry.
 * @param modifier the whole field's: a box around the text field and its popover's anchor, which fills it.
 * @param fieldModifier the text field's own, for what has to be on it: a form field's focus.
 * @param onLeft called when the user is done with the field for now: the text field has lost the focus, and the
 *   picker is not open. Going from the field into its picker and back is no leaving it.
 * @param box draws the field: the text field of a box of one kind or another, from what it is handed.
 */
@Composable
internal fun <T : Any> PickerField(
    component: String,
    kind: PickerKind<T>,
    modifier: Modifier,
    fieldModifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    words: PickerFieldWords,
    presentation: DatePickerPresentation,
    onReport: (T?) -> Unit,
    onLeft: (() -> Unit)?,
    onKeyboardAction: KeyboardActionHandler?,
    tagKey: String?,
    interactionSource: MutableInteractionSource?,
    box: @Composable (PickerFieldDraw) -> Unit
) {
    val strings = PantrixTheme.strings
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val gate = remember { FocusGate() }
    val place = remember { AnchorPlace() }
    val opening = rememberPickerOpening(component, tagKey, enabled)
    val report by rememberUpdatedState(onReport)
    KeepsTheTextAndTheValue(kind) { report(it) }
    // In the field or in its picker: the user is still at the field.
    val engaged = focused || opening.isOpen
    LeftAt(engaged, onLeft)

    val own = kind.errorOf(kind.read(), engaged, strings)
    val draw = PickerFieldDraw(
        state = kind.digits,
        modifier = fieldModifier.opensByKey(enabled, readOnly, opening::open, kind),
        enabled = enabled,
        readOnly = readOnly,
        error = words.error || own != null,
        parts = partsOf(words, kind, own, strings),
        input = kind.input(onKeyboardAction),
        tagKey = tagKey,
        interactionSource = source,
        button = { iconSize, iconPadding, tint ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                kind.Beside(component, enabled, readOnly, tagKey, iconSize, iconPadding, tint, gate)
                PickerButton(component, kind, iconSize, iconPadding, tint, tagKey, enabled, gate, opening::open)
            }
        },
        boxModifier = Modifier.tellingItsPlaceTo(place).opensOnAPress(enabled && readOnly, opening::open)
    )
    val chooses: (T) -> Unit = { value ->
        // Written in as typed: the field's value follows, and is told, as a value typed is.
        kind.show(value)
        opening.chose(closes = kind.closesOnChoice)
    }
    Box(modifier, propagateMinConstraints = true) {
        PickerIn(
            presentation = presentation,
            opening = opening,
            name = words.label ?: words.contentDescription ?: kind.buttonName(strings),
            place = place,
            tagKey = tagKey,
            anchor = { box(draw) }
        ) { pickerModifier -> kind.Picker(pickerModifier, tagKey, chooses, opening::close) }
    }
}

/**
 * Whether a field's picker is open, and what opens and closes it: it tells the field's events that it opened and that
 * a value was chosen in it. What opens it, the button, the keys and a press on a read-only box, does so only while
 * the field is enabled.
 */
@Stable
internal class PickerOpening(private val told: (action: String) -> Unit) {
    var isOpen by mutableStateOf(false)
        private set

    fun open() {
        if (!isOpen) {
            isOpen = true
            told("open")
        }
    }

    fun close() {
        isOpen = false
    }

    /** A value was chosen in the picker, which [closes] or stays open for the next. */
    fun chose(closes: Boolean) {
        if (closes) isOpen = false
        told("select")
    }
}

/** A picker's opening for the field [component] keyed [tagKey], which a field that is no longer [enabled] closes. */
@Composable
private fun rememberPickerOpening(
    component: String,
    tagKey: String?,
    enabled: Boolean
): PickerOpening {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val tag = rememberPantrixTestTag(component, tagKey = tagKey)
    val tells by rememberUpdatedState { action: String ->
        analytics.track(PantrixUiEvent(component, action = action, testTag = tag, screen = screen))
    }
    val opening = remember { PickerOpening { action -> tells(action) } }
    LaunchedEffect(enabled) { if (!enabled) opening.close() }
    return opening
}

/**
 * What stands around a field's text: the caller's words, with the field's [own] error as the supporting text where
 * the caller's error does not come first, and the pattern as the placeholder where the caller gave none, said to a
 * screen reader as the order of the parts.
 */
private fun partsOf(
    words: PickerFieldWords,
    kind: PickerKind<*>,
    own: String?,
    strings: PantrixStrings
): FieldParts {
    val pattern = kind.pattern(strings)
    val placeholder = words.placeholder ?: pattern
    return FieldParts(
        label = words.label,
        placeholder = placeholder,
        supportingText = if (words.error) words.supportingText ?: own else own ?: words.supportingText,
        leadingIcon = words.leadingIcon,
        trailingIcon = null,
        showClearButton = words.showClearButton,
        counterLimit = null,
        contentDescription = words.contentDescription,
        placeholderSaid = kind.partsSaid(strings).takeIf { placeholder == pattern }
    )
}

/**
 * The field and its picker in what [presentation] says: a popover under the field's box, or the field and a sheet or
 * a dialog, each named [name] to a screen reader; or by the window's width, chosen as the picker opens and kept until
 * it has closed. The field stands in the popover's place whatever the picker opens in, so it keeps its state, its
 * focus among it, from one opening to the next.
 */
@Composable
private fun PickerIn(
    presentation: DatePickerPresentation,
    opening: PickerOpening,
    name: String,
    place: AnchorPlace,
    tagKey: String?,
    anchor: @Composable () -> Unit,
    picker: @Composable (Modifier) -> Unit
) {
    val shown = presentation.shownAs(opening.isOpen)
    val inAPopover = opening.isOpen && shown == DatePickerPresentation.Popover
    PickerPopover(inAPopover, opening::close, name, place, tagKey, anchor, picker)
    when (shown) {
        DatePickerPresentation.Popover, DatePickerPresentation.Adaptive -> {
            // The popover is above, around the field; an adaptive picker has been told which of the others it is.
        }

        DatePickerPresentation.Sheet -> {
            PantrixSheet(
                visible = opening.isOpen,
                onDismissRequest = opening::close,
                title = null,
                tagKey = tagKey,
                paneTitle = name
            ) {
                picker(Modifier.fillMaxWidth())
            }
        }

        DatePickerPresentation.Dialog -> {
            PantrixDialog(
                visible = opening.isOpen,
                onDismissRequest = opening::close,
                title = null,
                actions = null,
                modifier = Modifier,
                message = null,
                icon = null,
                dismissible = true,
                style = null,
                colors = null,
                tagKey = tagKey,
                padding = PantrixTheme.spacing.sm,
                paneTitle = name
            ) {
                picker(Modifier)
            }
        }
    }
}

/**
 * The picker in a popover under the field's box, at its start: the box is where the popover is placed against, not
 * the field's label over it or its help under it. The picker's own room stands inside the popover's edge, and the
 * popover is as wide and tall as the picker, within the window.
 */
@Composable
private fun PickerPopover(
    open: Boolean,
    closes: () -> Unit,
    name: String,
    place: AnchorPlace,
    tagKey: String?,
    anchor: @Composable () -> Unit,
    picker: @Composable (Modifier) -> Unit
) {
    val style = PantrixTheme.style(PopoverStyle, PICKER_POPOVER)
    val noColors: PopoverColors? = null
    val colors = noColors.orTheme()
    val tag = rememberPantrixTestTag("Popover", tagKey = tagKey)
    PantrixAnchoredOverlay(
        visible = open,
        onDismissRequest = closes,
        side = PopoverSide.Bottom,
        alignment = PopoverAlignment.Start,
        gap = style.gap,
        margin = style.margin,
        dismissible = true,
        paneTitle = name,
        anchorPlace = place,
        modifier = Modifier.pantrixTestTag(tag),
        anchor = anchor
    ) { scroll ->
        PopoverSurface(title = null, style = style, colors = colors, scroll = scroll, padding = 0.dp) {
            picker(Modifier)
        }
    }
}

/**
 * The text and the value of [kind], kept in step: a value set from outside, and the value there from the start, is
 * written in; what is typed makes the field's value, which is told to [report] when it changes. A new way of writing,
 * as a new format, writes the value in afresh.
 */
@Composable
private fun <T : Any> KeepsTheTextAndTheValue(
    kind: PickerKind<T>,
    report: (T?) -> Unit
) {
    val current by rememberUpdatedState(kind)
    LaunchedEffect(kind.digits, kind.writing) {
        var seen: Pair<Any, T?>? = null
        snapshotFlow { current.typed to current.value }.collect { now ->
            val (typed, value) = now
            val before = seen
            seen = now
            val taken = current.read().takenBy(current)
            when {
                // There from the start, or set from outside: the value is what the field is to show.
                before == null || value != before.second -> {
                    if (value != taken) current.show(value)
                }

                // Typed: what the digits make is the field's value now.
                typed != before.first && taken != value -> {
                    current.value = taken
                    seen = typed to taken
                    report(taken)
                }
            }
        }
    }
}

/** Calls [onLeft] each time [engaged] turns false, from true. */
@Composable
private fun LeftAt(
    engaged: Boolean,
    onLeft: (() -> Unit)?
) {
    val currentOnLeft by rememberUpdatedState(onLeft)
    var was by remember { mutableStateOf(engaged) }
    LaunchedEffect(engaged) {
        if (was && !engaged) currentOnLeft?.invoke()
        was = engaged
    }
}

/** The value this makes that [kind] takes, or null for anything else. */
private fun <T : Any> Typed<T>.takenBy(kind: PickerKind<T>): T? = (this as? Typed.Whole<T>)?.value?.takeIf(kind::takes)

/**
 * [opens] on a press that ends on the box, while [listening]: a read-only field opens its picker so, as the box of a
 * choice does, where a press on a field that can be typed into places the caret. The press is heard on its way down
 * to the text field, which handles a press in its own way, and is left to it.
 */
private fun Modifier.opensOnAPress(
    listening: Boolean,
    opens: () -> Unit
): Modifier = if (!listening) {
    this
} else {
    pointerInput(opens) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            if (waitForUpOrCancellation(PointerEventPass.Initial) != null) opens()
        }
    }
}

/**
 * [opens] for Alt and ↓, and in a [readOnly] field for Enter and Space too, while the field is [enabled]; and the
 * keys the [kind] takes for its own.
 */
private fun Modifier.opensByKey(
    enabled: Boolean,
    readOnly: Boolean,
    opens: () -> Unit,
    kind: PickerKind<*>
): Modifier = onPreviewKeyEvent { event ->
    val down = event.type == KeyEventType.KeyDown && enabled
    val altDown = event.key == Key.DirectionDown && event.isAltPressed
    val presses = readOnly && (event.key == Key.Enter || event.key == Key.NumPadEnter || event.key == Key.Spacebar)
    val takes = down && (altDown || presses)
    if (takes) opens()
    takes || (enabled && !readOnly && kind.takesKey(event))
}

/**
 * The button that opens a field's picker: the kind's picture, with Android's touch target around it.
 *
 * It is a Tab stop, as the secure field's button is, since the picker is a way to the value of its own, and it shows
 * the focus ring a button does. A press with a pointer leaves the caret in the field: the focus is kept from it on
 * its way down, so that the field is where the focus comes back to as the picker closes.
 *
 * @param component the name of the field the button is in: the button's tag is `<component><buttonPart>`.
 */
@Composable
private fun PickerButton(
    component: String,
    kind: PickerKind<*>,
    iconSize: Dp,
    iconPadding: Dp,
    tint: Color,
    tagKey: String?,
    enabled: Boolean,
    gate: FocusGate,
    onPress: () -> Unit
) {
    val platform = PantrixTheme.platform
    val description = kind.buttonName(PantrixTheme.strings)
    val tag = rememberPantrixTestTag("$component${kind.buttonPart}", tagKey = tagKey)
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .pantrixTestTag(tag)
            .minTouchTarget(platform.minTouchTarget)
            .size(iconSize + iconPadding)
            .focusRing(source, CircleShape, focusRingWhereItStands(), platform.focusRingWidth)
            .clip(CircleShape)
            .staysOutOfTheWayOfTheFocus(gate)
            .underAPointer(source, tint)
            .clickable(
                interactionSource = source,
                indication = pantrixPressIndicationWithColor(tint),
                enabled = enabled,
                role = Role.Button,
                onClick = onPress
            )
            // One leaf: the picture is of what the button says, and a node of its own under it would give the
            // button a second node for its description.
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        // No description on the icon: the button has it, and saying it twice would read it twice.
        PantrixIcon(imageVector = kind.buttonIcon, contentDescription = null, size = iconSize, tint = tint)
    }
}

/** A picker's popover is as wide and as tall as the picker: the window is the only bound. */
private val PICKER_POPOVER = PopoverStyle(maxWidth = Dp.Infinity, maxHeight = Dp.Infinity)
