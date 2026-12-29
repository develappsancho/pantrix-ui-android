package com.pantrixui.android.components.inputs.filledtextfield

import android.annotation.SuppressLint
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.lerp
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.util.lerp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.edge
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.elements.form.boundTo
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.SizedText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.inputs.common.forAHandler
import com.pantrixui.android.components.inputs.textfield.ClearButton
import com.pantrixui.android.components.inputs.textfield.FieldFrame
import com.pantrixui.android.components.inputs.textfield.FieldInput
import com.pantrixui.android.components.inputs.textfield.FieldParts
import com.pantrixui.android.components.inputs.textfield.IconSlot
import com.pantrixui.android.components.inputs.textfield.StateFieldEngine
import com.pantrixui.android.components.inputs.textfield.SupportingRow
import com.pantrixui.android.components.inputs.textfield.TextFieldBoxLayout
import com.pantrixui.android.components.inputs.textfield.TextFit
import com.pantrixui.android.components.inputs.textfield.ValueFieldEngine
import com.pantrixui.android.components.inputs.textfield.ValueInput
import com.pantrixui.android.components.inputs.textfield.fieldTextStyle
import com.pantrixui.android.components.inputs.textfield.forLines
import com.pantrixui.android.components.inputs.textfield.forTheBoxBetween
import com.pantrixui.android.components.inputs.textfield.inThePlaceOf
import com.pantrixui.android.components.inputs.textfield.inkOnAFieldsFill
import com.pantrixui.android.components.inputs.textfield.leastBoxWidth
import com.pantrixui.android.components.inputs.textfield.placeholderSemantics
import com.pantrixui.android.components.inputs.textfield.rememberFieldText
import com.pantrixui.android.components.inputs.textfield.rememberFormAction
import com.pantrixui.android.components.inputs.textfield.rememberLimited
import com.pantrixui.android.components.inputs.textfield.scrollBar
import com.pantrixui.android.components.inputs.textfield.showsFocus
import com.pantrixui.android.components.inputs.textfield.withAnActionToSubmit
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.toShape
import kotlin.math.roundToInt

/**
 * A text field whose label is inside its box: the label rests where the text will be, and moves up to its own line
 * above the text when the field takes the focus or holds a text.
 *
 * The box is filled and has no outline at rest. With the focus it is outlined in the primary role's colour, and in
 * error in the danger role's, on the surface's colour both times: the outline is what shows the focus and the error,
 * and a message under the box says what to put right. A box that cannot be typed into has no fill at all.
 *
 * It holds one line, or several in a box that scrolls its text and shows how far with a bar at its end.
 *
 * It is the text field [com.pantrixui.android.components.inputs.textfield.PantrixTextField] is underneath, with
 * another decoration around the text, and takes what that one takes: the two can stand in for each other. It is built
 * on a `TextFieldState`, and has an overload that takes a `value` and an `onValueChange`, and one for a form's field.
 *
 * @param state the text and the selection. Create it with `rememberTextFieldState()`, and read what was typed from
 *   it: `state.text` where the text is used, or `snapshotFlow { state.text.toString() }` to follow it as it changes.
 * @param modifier the modifier of the whole field: its box and what is under it. `fillMaxWidth()` makes the box as
 *   wide as its parent. A height is the whole field's as well: the box fills what the supporting text leaves of it,
 *   with one line in its middle and several from its top, and a text too long for the box scrolls in it.
 * @param enabled whether the field can be typed into. One that cannot takes no focus, is drawn without its fill in
 *   the disabled colours, and says so.
 * @param readOnly whether the text can only be read: it can still be focused, selected and copied.
 * @param label what the field is for, written inside the box: the field's name for a screen reader. Without one the
 *   text stands in the middle of the box, and the [placeholder] shows whenever the field is empty.
 * @param placeholder shown where the text goes while the field is empty and its label is out of the way:
 *   while it has the focus, or always where it has no label.
 * @param supportingText help under the box, in a smaller type. With [error] it is the message that says what to put
 *   right, which a screen reader announces as the error.
 * @param error whether the text is wrong: the box is outlined in the danger role's colour, the supporting text and
 *   the caret turn to it, and a screen reader is told.
 * @param leadingIcon what stands before the label and the text, in the secondary text colour. A slot does not size
 *   what is put in it: `PantrixIcon(size = PantrixTheme.style(FilledTextFieldStyle).iconSize.toDp())` is the style's
 *   size.
 * @param trailingIcon what stands after the text, and after the clear button.
 * @param showClearButton shows a button that empties the field, while the field can be typed into and is not empty.
 *   It leaves the caret in the field, and is no stop for Tab.
 * @param maxLength the most characters the user can enter, counted as `String.length` counts them. An edit that
 *   would pass the limit is turned down whole. Text set in code is not cut, and the user can still make it shorter.
 *   It has to be positive.
 * @param showCharacterCount shows `count/maxLength` under the box while [maxLength] is set.
 * @param lineLimits one line, or `TextFieldLineLimits.MultiLine`: the box is as tall as its least lines, grows to its
 *   most, and scrolls from there. Tab moves the focus on from either.
 * @param keyboardOptions the keyboard's type, its capitals, its corrections and its action key.
 * @param onKeyboardAction called for the keyboard's action key, for the action [keyboardOptions] names. A field of
 *   one line that names none is given `ImeAction.Done` for it, since the default action never reaches a handler.
 *   Null keeps what Android does.
 * @param inputTransformation what is done to the text as the user types it. With [maxLength], it comes first and the
 *   limit applies to what it lets through.
 * @param outputTransformation how the text is shown, without changing it.
 * @param contentType what the field holds, for Android's autofill to fill it in: `ContentType.EmailAddress` and the
 *   like.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this call's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay
 *   the theme's. A disabled field has no fill and is drawn in the theme's disabled text colour whatever is given.
 * @param contentDescription what a screen reader says for the field: its name where it has no [label]. A
 *   [placeholder] that says the same is then left to the eye.
 * @param interactionSource the field's interactions, hoisted: its focus, its hover and its presses. It keeps a source
 *   of its own when this is null.
 * @param tagKey the field's automation key: the field is `FilledTextField_<tagKey>`, and its clear button
 *   `FilledTextFieldClear_<tagKey>`. The field reports that it took the focus and that it was cleared, and never its
 *   text.
 */
@PantrixComponent(
    name = "FilledTextField",
    category = "inputs",
    description = "A text input whose label is inside a filled box and moves up when the field has the focus or a " +
        "text, of one line or several, with supporting and error text, icons, a clear button, a character count and " +
        "form binding.",
    keywords = ["filled input", "floating label", "edit text", "text box", "form field"]
)
@PantrixExample(
    title = "A name",
    code = """
val name = rememberTextFieldState()
PantrixFilledTextField(
    state = name,
    modifier = Modifier.fillMaxWidth(),
    label = stringResource(R.string.name),
    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
    tagKey = "name"
)
"""
)
@PantrixExample(
    title = "Its text, to a view model as it is typed",
    code = """
val initial = remember(viewModel) { viewModel.uiState.value }
val username = rememberTextFieldState(initial.username)
LaunchedEffect(username) {
    snapshotFlow { username.text.toString() }.collectLatest { viewModel.updateUsername(it) }
}
PantrixFilledTextField(
    state = username,
    label = stringResource(R.string.username),
    tagKey = "username"
)
"""
)
@PantrixExample(
    title = "Bound to a form's field",
    code = """
val form = rememberFormState()
PantrixFilledTextField(
    field = form.field("iban", initial = "", Rules.notBlank(stringResource(R.string.iban_required))),
    form = form,
    label = stringResource(R.string.iban),
    showClearButton = true
)
"""
)
@PantrixExample(
    title = "Several lines that scroll",
    code = """
val note = rememberTextFieldState()
PantrixFilledTextField(
    state = note,
    modifier = Modifier.fillMaxWidth(),
    label = stringResource(R.string.note),
    maxLength = 280,
    lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 3),
    tagKey = "note"
)
"""
)
@PantrixExample(
    title = "In colours of its own",
    code = """
val info = PantrixTheme.colors.info
val reference = rememberTextFieldState()
PantrixFilledTextField(
    state = reference,
    label = stringResource(R.string.reference),
    colors = FilledTextFieldColors(container = info.container, focusedOutline = info.color, cursor = info.color),
    tagKey = "reference"
)
"""
)
@Composable
public fun PantrixFilledTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    error: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    showClearButton: Boolean = false,
    maxLength: Int? = null,
    showCharacterCount: Boolean = true,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.SingleLine,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    contentType: ContentType? = null,
    style: FilledTextFieldStyle? = null,
    colors: FilledTextFieldColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    tagKey: String? = null
) {
    val limited = rememberLimited(inputTransformation, maxLength)
    FilledStateCore(
        state = state,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        error = error,
        parts = FieldParts(
            label = label,
            placeholder = placeholder,
            supportingText = supportingText,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            showClearButton = showClearButton,
            counterLimit = maxLength?.takeIf { showCharacterCount },
            contentDescription = contentDescription
        ),
        input = FieldInput(
            lineLimits = lineLimits,
            keyboardOptions = keyboardOptions.forAHandler(onKeyboardAction, lineLimits),
            onKeyboardAction = onKeyboardAction,
            inputTransformation = limited,
            outputTransformation = outputTransformation,
            contentType = contentType
        ),
        style = style,
        colors = colors,
        tagKey = tagKey,
        interactionSource = interactionSource
    )
}

/**
 * A filled text field whose text is a `String` its caller holds: [value] is what it shows, and [onValueChange] is
 * asked for every change the user makes.
 *
 * It looks and measures as the field on a `TextFieldState` does, and underneath it is Foundation's text field of a
 * value and a callback, with what that brings. The text the callback is given has to come back as [value] by the next
 * frame, or the field shows the old text again and the caret jumps: keep the text in state that the callback writes
 * at once, and take the `TextFieldState` overload when the text lives in a flow or is changed away from the screen.
 * What comes back may differ from what was asked for, which is how this overload filters: a change the callback does
 * not take is not shown.
 *
 * It speaks the vocabulary of the text field underneath: [singleLine], [minLines] and [maxLines] for its lines, and
 * [keyboardActions] for the keyboard's action key. It draws the text as it is: how the text is shown is the
 * `TextFieldState` overload's `outputTransformation`, and a password is `PantrixSecureTextField`'s. That text field
 * does not tell how far its text is scrolled, so a box of several lines has no bar here.
 *
 * @param value the text the field shows.
 * @param onValueChange asked for each change the user makes, with the whole new text, and by the clear button with
 *   an empty one.
 * @param modifier the modifier of the whole field: its box and what is under it.
 * @param enabled whether the field can be typed into.
 * @param readOnly whether the text can only be read: it can still be focused, selected and copied.
 * @param label what the field is for, written inside the box: the field's name for a screen reader.
 * @param placeholder shown where the text goes while the field is empty and its label is out of the way.
 * @param supportingText help under the box. With [error] it is the message that says what to put right.
 * @param error whether the text is wrong: the box is outlined in the danger role's colour, and a screen reader is
 *   told.
 * @param leadingIcon what stands before the label and the text. A slot does not size what is put in it.
 * @param trailingIcon what stands after the text, and after the clear button.
 * @param showClearButton shows a button that asks for an empty text, while the field can be typed into and is not
 *   empty.
 * @param maxLength the most characters the user can enter. An edit that would pass the limit is turned down whole,
 *   before [onValueChange] is asked. A [value] over the limit is shown as it is, and the user can still make it
 *   shorter. It has to be positive.
 * @param showCharacterCount shows `count/maxLength` under the box while [maxLength] is set.
 * @param singleLine whether the field holds one line, which scrolls sideways. It does unless told otherwise. A line
 *   break in [value] is then shown as a space, and [value] keeps it.
 * @param minLines the least lines the box is tall, in a field of several.
 * @param maxLines the most lines the box grows to before its text scrolls, in a field of several.
 * @param keyboardOptions the keyboard's type, its capitals, its corrections and its action key.
 * @param keyboardActions what the keyboard's action key does, for the action [keyboardOptions] names.
 * @param contentType what the field holds, for Android's autofill to fill it in.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this call's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay
 *   the theme's. A disabled field has no fill and is drawn in the theme's disabled text colour whatever is given.
 * @param contentDescription what a screen reader says for the field: its name where it has no [label].
 * @param interactionSource the field's interactions, hoisted. It keeps a source of its own when this is null.
 * @param tagKey the field's automation key: the field is `FilledTextField_<tagKey>`, and its clear button
 *   `FilledTextFieldClear_<tagKey>`.
 */
@Composable
public fun PantrixFilledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    error: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    showClearButton: Boolean = false,
    maxLength: Int? = null,
    showCharacterCount: Boolean = true,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    contentType: ContentType? = null,
    style: FilledTextFieldStyle? = null,
    colors: FilledTextFieldColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    tagKey: String? = null
) {
    require(maxLength == null || maxLength > 0) { "maxLength must be positive, was $maxLength" }
    val parts = FieldParts(
        label = label,
        placeholder = placeholder,
        supportingText = supportingText,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        showClearButton = showClearButton,
        counterLimit = maxLength?.takeIf { showCharacterCount },
        contentDescription = contentDescription
    )
    val look = FilledLook(
        style = PantrixTheme.style(FilledTextFieldStyle, style),
        colors = colors.orTheme(),
        enabled = enabled,
        editable = enabled && !readOnly,
        error = error,
        singleLine = singleLine
    )
    ValueFieldEngine(
        component = COMPONENT,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        error = error,
        parts = parts,
        input = ValueInput(
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            contentType = contentType,
            maxLength = maxLength
        ),
        textStyle = filledTextStyle(enabled, look.colors.text, filledBodyStyle(look.style)),
        cursorColor = look.colors.cursor,
        errorColor = look.colors.error,
        tagKey = tagKey,
        interactionSource = interactionSource
    ) { frame, innerTextField ->
        FilledFieldDecoration(COMPONENT, look, parts, frame, tagKey, innerTextField = innerTextField)
    }
}

/**
 * A filled text field bound to a form's field: its text, its error and its name come from [field].
 *
 * The field's value and the text on screen stay in step both ways: typing changes the field, and a change made to the
 * field in code, such as a reset, replaces the text. When the focus leaves, the field is marked touched and checked,
 * which is when an error first shows. While the field is in error its message takes the place of [supportingText].
 * The field's id is the automation key, `FilledTextField_<id>`, and the form can send the focus here when it is
 * submitted with this field in error.
 *
 * @param field the field the text field shows and changes.
 * @param modifier the modifier of the whole field.
 * @param form given, the keyboard's action key submits the form through the button registered with it. An action of
 *   `Next` or `Previous` moves the focus as it always does. A field of one line that names no action gets
 *   `ImeAction.Done`, since the default action never reaches a handler. A field of several lines is left alone: there
 *   Enter starts a new line. An [onKeyboardAction] of the caller's own takes the place of the submit.
 * @param enabled whether the field can be typed into.
 * @param readOnly whether the text can only be read.
 * @param label what the field is for, written inside the box: the field's name for a screen reader.
 * @param placeholder shown where the text goes while the field is empty and its label is out of the way.
 * @param supportingText help under the box, while the field has no error to show there.
 * @param leadingIcon what stands before the label and the text.
 * @param trailingIcon what stands after the text, and after the clear button.
 * @param showClearButton shows a button that empties the field, while it can be typed into and is not empty.
 * @param maxLength the most characters the user can enter. It has to be positive.
 * @param showCharacterCount shows `count/maxLength` under the box while [maxLength] is set.
 * @param lineLimits one line, or `TextFieldLineLimits.MultiLine`. Tab moves the focus on from either.
 * @param keyboardOptions the keyboard's type, its capitals, its corrections and its action key.
 * @param onKeyboardAction called for the keyboard's action key, in place of the form's submit.
 * @param inputTransformation what is done to the text as the user types it.
 * @param outputTransformation how the text is shown, without changing it.
 * @param contentType what the field holds, for Android's autofill to fill it in.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this call's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay
 *   the theme's. A disabled field has no fill and is drawn in the theme's disabled text colour whatever is given.
 * @param contentDescription what a screen reader says for the field where it has no [label].
 * @param interactionSource the field's interactions, hoisted. It keeps a source of its own when this is null.
 */
@Composable
public fun PantrixFilledTextField(
    field: FormField<String>,
    modifier: Modifier = Modifier,
    form: FormState? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: String? = null,
    placeholder: String? = null,
    supportingText: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    showClearButton: Boolean = false,
    maxLength: Int? = null,
    showCharacterCount: Boolean = true,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.SingleLine,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    contentType: ContentType? = null,
    style: FilledTextFieldStyle? = null,
    colors: FilledTextFieldColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null
) {
    val limited = rememberLimited(inputTransformation, maxLength)
    val sync = rememberFieldText(field)
    val submits = form != null && lineLimits == TextFieldLineLimits.SingleLine
    val options = if (submits) keyboardOptions.withAnActionToSubmit() else keyboardOptions
    val action = rememberFormAction(sync, form.takeIf { submits }, options.imeAction, onKeyboardAction)
    FilledStateCore(
        state = sync.state,
        modifier = modifier.boundTo(field).onFocusChanged { sync.focusChanged(it.isFocused) },
        enabled = enabled,
        readOnly = readOnly,
        error = field.error != null,
        parts = FieldParts(
            label = label,
            placeholder = placeholder,
            supportingText = field.error ?: supportingText,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            showClearButton = showClearButton,
            counterLimit = maxLength?.takeIf { showCharacterCount },
            contentDescription = contentDescription
        ),
        input = FieldInput(lineLimits, options, action, limited, outputTransformation, contentType),
        style = style,
        colors = colors,
        tagKey = field.id,
        interactionSource = interactionSource
    )
}

/**
 * The field on a state, as two of the overloads draw it: the text field's engine, with this component's decoration
 * around its text.
 */
@Composable
private fun FilledStateCore(
    state: TextFieldState,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    error: Boolean,
    parts: FieldParts,
    input: FieldInput,
    style: FilledTextFieldStyle?,
    colors: FilledTextFieldColors?,
    tagKey: String?,
    interactionSource: MutableInteractionSource?
) {
    val look = FilledLook(
        style = PantrixTheme.style(FilledTextFieldStyle, style),
        colors = colors.orTheme(),
        enabled = enabled,
        editable = enabled && !readOnly,
        error = error,
        singleLine = input.lineLimits == TextFieldLineLimits.SingleLine
    )
    StateFieldEngine(
        component = COMPONENT,
        state = state,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        error = error,
        parts = parts,
        input = input,
        textStyle = filledTextStyle(enabled, look.colors.text, filledBodyStyle(look.style)),
        cursorColor = look.colors.cursor,
        errorColor = look.colors.error,
        tagKey = tagKey,
        interactionSource = interactionSource
    ) { frame, innerTextField ->
        FilledFieldDecoration(COMPONENT, look, parts, frame, tagKey, innerTextField = innerTextField)
    }
}

/**
 * What stands around the text: the box, and under it the supporting text and the count, as wide as the box.
 *
 * The box says how wide the field is, by its text, its least width or the caller's modifier, and the supporting text
 * wraps inside that width: a long message does not widen the field it is the message of.
 *
 * A field that is given a height keeps both within it: the box fills what the supporting text leaves of the height,
 * and a text too long for that scrolls inside the box.
 *
 * It is the decoration of every field that is drawn as [PantrixFilledTextField] is, whatever text field is underneath.
 *
 * @param component the name of the field the decoration is around: its clear button's tag carries it.
 * @param boxModifier applied to the box alone, before its fill and its outline: for a field that has to know where
 *   its box stands, as one that hangs a calendar from it does.
 */
@SuppressLint("ModifierParameter") // The box's own: the label and the help around the box take none of it.
@Composable
internal fun FilledFieldDecoration(
    component: String,
    look: FilledLook,
    parts: FieldParts,
    frame: FieldFrame,
    tagKey: String?,
    boxModifier: Modifier = Modifier,
    innerTextField: @Composable () -> Unit
) {
    val gap = PantrixTheme.spacing.xs
    Layout(
        content = {
            FilledBox(component, look, parts, frame, tagKey, boxModifier, innerTextField)
            if (parts.supportingText != null || parts.counterLimit != null) {
                SupportingRow(
                    text = parts.supportingText,
                    enabled = look.enabled,
                    error = look.error,
                    length = frame.length,
                    limit = parts.counterLimit,
                    color = look.colors.supportingText,
                    errorColor = look.colors.error,
                    modifier = Modifier.layoutId(SUPPORTING_SLOT),
                    inWords = parts.overLimitInWords
                )
            }
        },
        modifier = Modifier.checkContrast(component) { filledFieldPairs(look, parts) }
    ) { measurables, constraints ->
        val gapPx = gap.roundToPx()
        val supporting = measurables.firstOrNull { it.layoutId == SUPPORTING_SLOT }
        val leastWidth = leastBoxWidth(look.style.minWidth, constraints)
        val boxConstraints = constraints.forTheBoxBetween(
            above = null,
            below = supporting,
            leastWidth = leastWidth,
            gap = gapPx
        )
        val box = measurables.first { it.layoutId == BOX_SLOT }.measure(boxConstraints)
        val row = supporting?.measure(Constraints.fixedWidth(box.width))
        val rowTop = box.height + gapPx
        val bottom = row?.let { rowTop + it.height } ?: box.height
        layout(box.width, bottom.coerceIn(constraints.minHeight, constraints.maxHeight)) {
            box.placeRelative(0, 0)
            row?.placeRelative(0, rowTop)
        }
    }
}

/**
 * The box: its fill, its outline, an icon's slot at either end and the label and the text between them. It is what a
 * pointer is over.
 *
 * At the box's end stand the clear button, while there is something to clear, then the button the field's engine
 * hands it, and then the caller's trailing icon.
 */
@Composable
private fun FilledBox(
    component: String,
    look: FilledLook,
    parts: FieldParts,
    frame: FieldFrame,
    tagKey: String?,
    modifier: Modifier,
    innerTextField: @Composable () -> Unit
) {
    val style = look.style
    val source = frame.interactionSource
    val shape = style.shape.forLines(look.singleLine).toShape()
    // A disabled filled field has no fill: its icons, like its text, stand on whatever the field is put on.
    val tint = if (look.enabled) look.colors.icon else PantrixTheme.colors.textDisabled
    val ink = inkOnAFieldsFill(look.colors.container, look.colors.text)
    val slot = style.iconSize.toDp() + style.iconPadding * 2
    val clears = parts.showClearButton && look.editable && frame.length > 0
    val button = frame.button
    val trailing: (@Composable () -> Unit)? = if (clears || button != null || parts.trailingIcon != null) {
        {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (clears) {
                    IconSlot(slot, tint, ink) {
                        ClearButton(component, style.iconSize.toDp(), style.iconPadding, tint, tagKey, frame.onClear)
                    }
                }
                if (button != null) IconSlot(slot, tint, ink) { button(style.iconSize.toDp(), style.iconPadding, tint) }
                parts.trailingIcon?.let { icon -> IconSlot(slot, tint, ink, icon) }
            }
        }
    } else {
        null
    }
    TextFieldBoxLayout(
        modifier = Modifier
            .layoutId(BOX_SLOT)
            .then(modifier)
            // Foundation's text field reports its focus and its presses and never a pointer over it, so the box
            // reports that itself, into the same source.
            .hoverable(source, enabled = look.enabled)
            .background(filledContainer(look, source), shape)
            .edge(filledOutline(look, source), shape),
        minWidth = style.minWidth,
        minHeight = style.height,
        textGrows = look.fit == null,
        // The body is as tall as the box, and puts the label and the text where they go inside it.
        alignTextTop = true,
        slotsAtTop = !look.singleLine,
        leading = parts.leadingIcon?.let { icon -> { IconSlot(slot, tint, ink, icon) } },
        text = { FilledBody(look, parts, frame, parts.leadingIcon != null, trailing != null, innerTextField) },
        trailing = trailing
    )
}

/**
 * The label and the text, between the box's paddings and as tall as the box.
 *
 * The label's line is above the text's. While the field is empty and without the focus the label rests in the text's
 * place instead, in the text's size, and it moves between the two at the theme's fast duration. A style that keeps the
 * label raised has it on its line all the while. A field with no label has nothing to move: its text is where it always
 * is.
 *
 * In a box of one line the two lines stand in the box's middle. In a box of several they start at its top, and the
 * label rests where it would in a box of one line: a box taller than its text is read from its first line.
 *
 * The body is as tall as it is told to be: the text has what the paddings and the label's line leave of the height,
 * and scrolls in that where it is longer. In a body taller than its lines one line stands in the middle with its
 * label, and several lines have the body to its bottom padding.
 *
 * @param afterSlot whether an icon's slot is before the label and the text.
 * @param beforeSlot whether one is after them.
 */
@Composable
private fun FilledBody(
    look: FilledLook,
    parts: FieldParts,
    frame: FieldFrame,
    afterSlot: Boolean,
    beforeSlot: Boolean,
    innerTextField: @Composable () -> Unit
) {
    val style = look.style
    val typography = PantrixTheme.typography
    val typed = style.typed()
    val motion = PantrixTheme.motion
    val focused = frame.interactionSource.showsFocus()
    val label = parts.label
    val floated = label == null || focused || frame.length > 0 || style.keepsLabelRaised == true
    val raised by animateFloatAsState(
        targetValue = if (floated) 1f else 0f,
        animationSpec = tween(motion.duration(motion.fast), easing = motion.standardEasing.curve),
        label = "FilledTextFieldLabel"
    )
    val besideSlot = (style.horizontalPadding - style.iconPadding).coerceAtLeast(Dp.Hairline)
    val start = if (afterSlot) besideSlot else style.horizontalPadding
    val end = if (beforeSlot) besideSlot else style.horizontalPadding
    Layout(
        content = {
            if (label != null) FloatingLabel(label, look, raised)
            FilledInput(look, parts, frame, raised, end, innerTextField)
        }
    ) { measurables, constraints ->
        val startPx = start.roundToPx()
        val sides = startPx + end.roundToPx()
        val padding = style.verticalPadding.roundToPx()
        val labelLine = if (label != null) typography.footnote.lineHeight.roundToPx() else 0
        val textLine = lineOf(look.fit?.textStyle ?: typed)
        val around = padding * 2 + labelLine
        val inputConstraints = constraints.forTheInput(sides, around, fills = !look.singleLine)
        val input = measurables.first { it.layoutId == INPUT_SLOT }.measure(inputConstraints)
        val labelPlaceable = measurables.firstOrNull { it.layoutId == LABEL_SLOT }?.measure(Constraints(0, input.width))
        // The text's line is its style's, though the font's own line is shorter: a field of one line is then as tall
        // as its style says whatever the font.
        val inputRoom = maxOf(textLine, input.height)
        val lines = labelLine + inputRoom
        val oneLine = maxOf(style.height.roundToPx(), padding * 2 + labelLine + textLine)
        val height = maxOf(oneLine, padding * 2 + lines).coerceIn(constraints.minHeight, constraints.maxHeight)
        layout((sides + input.width).coerceIn(constraints.minWidth, constraints.maxWidth), height) {
            val top = if (look.singleLine) (height - lines) / 2 else padding
            val inputTop = top + labelLine + if (look.singleLine) (inputRoom - input.height) / 2 else 0
            input.placeRelative(startPx, inputTop)
            if (labelPlaceable != null) {
                // The label's middle moves between the middle of a box of one line and the middle of its own line. A
                // box of one line is that box, however tall its text's style makes it.
                val rest = if (look.singleLine) height / 2 else oneLine / 2
                val middle = lerp(rest, top + labelLine / 2, raised)
                labelPlaceable.placeRelative(startPx, middle - labelPlaceable.height / 2)
            }
        }
    }
}

/**
 * These constraints for the text of a filled box: the width that the room at its [sides] leaves, and the height that
 * what stands [around] it leaves, the paddings and the label's line. A body that may be any height leaves its text
 * any height, and a text that is given one scrolls in it.
 *
 * @param fills whether the text is as tall as the body lets it be at the least: several lines are, so that a box
 *   that is given a height is the text's to its bottom padding. One line stays as tall as it is.
 */
private fun Constraints.forTheInput(
    sides: Int,
    around: Int,
    fills: Boolean
): Constraints {
    val leastWidth = (minWidth - sides).coerceAtLeast(0)
    val mostWidth = if (hasBoundedWidth) (maxWidth - sides).coerceAtLeast(leastWidth) else Constraints.Infinity
    val mostHeight = if (hasBoundedHeight) (maxHeight - around).coerceAtLeast(0) else Constraints.Infinity
    val leastHeight = if (fills) (minHeight - around).coerceAtLeast(0) else 0
    return Constraints(leastWidth, mostWidth, leastHeight, mostHeight)
}

/**
 * The label: in the size the text is typed in while it rests in the text's place, in the footnote's on its own line
 * above the text, and in between on the way. It keeps its own colour in error: the outline and the message say that.
 *
 * @param raised how far the label is from where it rests, from 0 to 1 on its own line.
 */
@Composable
private fun FloatingLabel(
    text: String,
    look: FilledLook,
    raised: Float
) {
    val typography = PantrixTheme.typography
    PantrixText(
        text = text,
        modifier = Modifier.layoutId(LABEL_SLOT),
        style = lerp(look.style.typed(), typography.footnote, raised),
        color = if (look.enabled) look.colors.label else PantrixTheme.colors.textDisabled,
        maxLines = 1,
        role = TextRole.Label
    )
}

/**
 * The text and, while there is none and the label is out of its place, the placeholder; and beside the text of a box
 * of several lines, the bar that shows how far it is scrolled.
 *
 * @param raised how far the label is from the text's place: the placeholder comes in as the label leaves.
 * @param endPadding the room between the text and the box's edge, or the slot, after it: the bar is drawn in it.
 */
@Composable
private fun FilledInput(
    look: FilledLook,
    parts: FieldParts,
    frame: FieldFrame,
    raised: Float,
    endPadding: Dp,
    innerTextField: @Composable () -> Unit
) {
    val theme = PantrixTheme.colors
    val placeholder = parts.placeholder.takeIf { frame.length == 0 && raised > 0f }
    val scrollState = frame.scrollState.takeIf { !look.singleLine }
    Box(modifier = Modifier.layoutId(INPUT_SLOT), propagateMinConstraints = true) {
        if (placeholder != null) {
            // A placeholder that says what the content description does is left to the eye: the field is named once.
            val named = placeholder == parts.contentDescription
            SizedText(
                text = placeholder,
                autoSize = look.fit?.placeholderSize,
                modifier = Modifier
                    .alpha(raised)
                    .placeholderSemantics(named, parts.placeholderSaid)
                    .inThePlaceOf(look.fit),
                style = look.style.placeholderIn(look.fit?.placeholderStyle ?: look.style.typed()),
                color = if (look.enabled) look.colors.placeholder else theme.textDisabled,
                maxLines = if (look.singleLine) 1 else Int.MAX_VALUE,
                onTextLayout = look.fit?.onPlaceholderLayout
            )
        }
        innerTextField()
        if (scrollState != null) {
            val color = if (look.enabled) look.colors.scrollBar else theme.disabledContent
            Box(Modifier.matchParentSize().scrollBar(scrollState, color, endPadding))
        }
    }
}

/**
 * The box's fill in the state the field is in: the container's colour at rest, the focused container's under an
 * outline, and none where the field is disabled. It changes at the theme's fast duration.
 */
@Composable
private fun filledContainer(
    look: FilledLook,
    interactionSource: InteractionSource
): Color {
    val colors = look.colors
    val motion = PantrixTheme.motion
    val focused = interactionSource.showsFocus()
    // No fill is the fill's own colour with no opacity, and not the transparent black: a fade to that one passes
    // through grey.
    val target = when {
        !look.enabled -> colors.container.copy(alpha = 0f)
        look.error || focused -> colors.focusedContainer
        else -> colors.container
    }
    val spec = tween<Color>(motion.duration(motion.fast), easing = motion.standardEasing.curve)
    val color by animateColorAsState(target, spec, label = "FilledTextFieldContainer")
    return color
}

/**
 * The box's outline in the state the field is in: the error's colour in error, the focus's with the focus, the
 * hover's under a pointer, at rest the one the colours give or none, and none where the field is disabled. It is always
 * as thick, and fades in and out at the theme's fast duration.
 */
@Composable
private fun filledOutline(
    look: FilledLook,
    interactionSource: InteractionSource
): BorderStroke {
    val colors = look.colors
    val motion = PantrixTheme.motion
    val focused = interactionSource.showsFocus()
    val hovered by interactionSource.collectIsHoveredAsState()
    // No outline is the hover's own colour with no opacity, as no fill is the fill's.
    val none = colors.hoveredOutline.copy(alpha = 0f)
    val target = when {
        !look.enabled -> none
        look.error -> colors.error
        focused -> colors.focusedOutline
        hovered -> colors.hoveredOutline
        else -> colors.outline.takeOrElse { none }
    }
    val spec = tween<Color>(motion.duration(motion.fast), easing = motion.standardEasing.curve)
    val color by animateColorAsState(target, spec, label = "FilledTextFieldOutline")
    return BorderStroke(look.style.borderWidth, color)
}

/**
 * The typed text's style: [base], which is [filledBodyStyle] unless a field types in a style of its own, in [color]
 * or the theme's disabled text colour. A disabled filled field has no fill, so what was typed in it is a disabled text
 * on whatever the field is put on.
 */
@Composable
internal fun filledTextStyle(
    enabled: Boolean,
    color: Color,
    base: TextStyle
): TextStyle = fieldTextStyle(enabled, color, base, disabled = PantrixTheme.colors.textDisabled)

/**
 * The style a field of [style] types in: the role it names, in the weight it names or the medium one, whatever a
 * typography of an app's own gives that role, so that the text stands out from its label.
 */
@Composable
internal fun filledBodyStyle(style: FilledTextFieldStyle): TextStyle =
    style.typed().copy(fontWeight = style.textWeight ?: FontWeight.Medium)

/**
 * How tall a line of [style] is, in pixels: its line height in sp, or the share of its size that a line height in em
 * is. Where the style says neither it is nothing, and the text's own height then says how tall its line is.
 */
private fun Density.lineOf(style: TextStyle): Int {
    val line = style.lineHeight
    return when {
        line.isSp -> line.roundToPx()
        line.isEm && style.fontSize.isSp -> (style.fontSize.toPx() * line.value).roundToInt()
        else -> 0
    }
}

/**
 * What a filled field is read by while it can be used: its text, its label, its placeholder and its icons on its fill,
 * and its supporting text and its error's message on what it stands on.
 */
internal fun filledFieldPairs(
    look: FilledLook,
    parts: FieldParts
): List<ContrastPair> {
    if (!look.enabled) return emptyList()
    val colors = look.colors
    val hasIcons = parts.leadingIcon != null || parts.trailingIcon != null || parts.showClearButton
    return listOfNotNull(
        ContrastPair("text on container", colors.text, colors.container, ContrastNeed.Text),
        ContrastPair("label on container", colors.label, colors.container, ContrastNeed.Text)
            .takeIf { parts.label != null },
        ContrastPair("placeholder on container", colors.placeholder, colors.container, ContrastNeed.Text)
            .takeIf { parts.placeholder != null },
        ContrastPair("icon on container", colors.icon, colors.container, ContrastNeed.Mark).takeIf { hasIcons },
        ContrastPair("supportingText on its ground", colors.supportingText, Color.Transparent, ContrastNeed.Text)
            .takeIf { parts.supportingText != null && !look.error },
        ContrastPair("error on its ground", colors.error, Color.Transparent, ContrastNeed.Text).takeIf { look.error }
    )
}

/**
 * The state a filled field is drawn in, and what it is drawn with.
 *
 * @property colors The field's colours, with none left unset.
 * @property editable Whether the text can be changed: the field is enabled and not read-only.
 * @property fit How the text shrinks to fit the box, in a field whose text does. Null in every other.
 */
@Immutable
internal class FilledLook(
    val style: FilledTextFieldStyle,
    val colors: FilledTextFieldColors,
    val enabled: Boolean,
    val editable: Boolean,
    val error: Boolean,
    val singleLine: Boolean,
    val fit: TextFit? = null
)

/** The name the field's tag and its events carry. */
private const val COMPONENT = "FilledTextField"

/** The parts of the field, as its layout finds them: the box and what is under the box. */
private const val BOX_SLOT = "box"
private const val SUPPORTING_SLOT = "supporting"

/** The parts of the box's body, as its layout finds them: the label and the text. */
private const val LABEL_SLOT = "label"
private const val INPUT_SLOT = "input"
