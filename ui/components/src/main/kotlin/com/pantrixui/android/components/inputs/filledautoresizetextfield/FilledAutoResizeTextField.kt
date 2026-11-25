package com.pantrixui.android.components.inputs.filledautoresizetextfield

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.TextUnit
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.inputs.common.forAHandler
import com.pantrixui.android.components.inputs.filledtextfield.FilledFieldDecoration
import com.pantrixui.android.components.inputs.filledtextfield.FilledLook
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldColors
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldStyle
import com.pantrixui.android.components.inputs.filledtextfield.filledBodyStyle
import com.pantrixui.android.components.inputs.filledtextfield.filledTextStyle
import com.pantrixui.android.components.inputs.filledtextfield.orTheme
import com.pantrixui.android.components.inputs.textfield.FieldInput
import com.pantrixui.android.components.inputs.textfield.FieldParts
import com.pantrixui.android.components.inputs.textfield.FitLines
import com.pantrixui.android.components.inputs.textfield.FittedTextField
import com.pantrixui.android.components.inputs.textfield.StateFieldEngine
import com.pantrixui.android.components.inputs.textfield.TextFit
import com.pantrixui.android.components.inputs.textfield.ValueFieldEngine
import com.pantrixui.android.components.inputs.textfield.ValueInput
import com.pantrixui.android.components.inputs.textfield.rememberFieldText
import com.pantrixui.android.components.inputs.textfield.rememberFittedText
import com.pantrixui.android.components.inputs.textfield.rememberFormAction
import com.pantrixui.android.components.inputs.textfield.rememberLimited
import com.pantrixui.android.components.inputs.textfield.rememberTextFit
import com.pantrixui.android.components.inputs.textfield.withAnActionToSubmit
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * A text field whose label is inside its box and whose text gets smaller to stay in view: an amount, a card's number,
 * a short note, anything that is read whole, in the filled box of
 * [com.pantrixui.android.components.inputs.filledtextfield.PantrixFilledTextField].
 *
 * The text is as large as its style says while it fits. A text too long for the box is set in a smaller size, as
 * small as it takes to fit, and grows back as it is shortened. The box does not grow wider with its text: its width
 * is its style's least or the one its caller gave it. At [minFontSize] the text stops shrinking and scrolls, as the
 * text of any field does.
 *
 * The field holds one line unless told: a line that is fitted to the box's width, in a box that keeps its height.
 * With [lineLimits] of several lines the text wraps, and the box grows with it from the least of its lines to the
 * most, as a filled text field's does. From there the box keeps its height and the text is set smaller, its lines as
 * much closer, so that all of it stays in the box.
 *
 * A height the field is given comes before its lines. The box fills what the supporting text leaves of it, and the
 * text is fitted to that: it is set smaller where the height holds fewer lines than the field may take, and keeps its
 * size for as many lines as a taller one holds. One line is set smaller in a box too low for it.
 *
 * What is fitted is the text as it is shown: after an output transformation, and with what the keyboard is still
 * composing. It is the text's size that changes, and nothing is drawn smaller than it is laid out: the caret, a
 * selection and its handles are those of the size the text is in, and that size is what a test reads from the text's
 * layout. The placeholder is set in the text's size, and in a smaller one where it is too long. A box whose size
 * changes has its text fitted again a frame later. A text that is too long for its box when the field is first shown
 * is drawn a frame later too, fitted, and is never seen in a size too large.
 *
 * The label rests where the text will be, in the body's size whatever the text's own, and moves up to its own line
 * above the text when the field takes the focus or holds a text. The box is filled and has no outline at rest, and is
 * outlined with the focus and in error. It is that filled box around the text that
 * [com.pantrixui.android.components.inputs.autoresizetextfield.PantrixAutoResizeTextField] shrinks, and takes the
 * filled text field's `style` and `colors`: the filled fields are restyled together, and the two fields that shrink
 * their text can stand in for each other. It is built on a `TextFieldState`, and has an overload that takes a `value`
 * and an `onValueChange`, and one for a form's field.
 *
 * @param state the text and the selection. Create it with `rememberTextFieldState()`, and read what was typed from
 *   it: `state.text` where the text is used, or `snapshotFlow { state.text.toString() }` to follow it as it changes.
 * @param modifier the modifier of the whole field: its box and what is under it. `fillMaxWidth()` makes the box as
 *   wide as its parent, and a height is one the text is fitted to as it is to the width.
 * @param enabled whether the field can be typed into. One that cannot takes no focus, is drawn without its fill in
 *   the disabled colours, and says so.
 * @param readOnly whether the text can only be read: it can still be focused, selected and copied.
 * @param label what the field is for, written inside the box: the field's name for a screen reader. Without one the
 *   text stands in the middle of the box, and the [placeholder] shows whenever the field is empty.
 * @param placeholder shown where the text goes while the field is empty and its label is out of the way:
 *   while it has the focus, or always where it has no label. It is set in the text's style, without the weight a
 *   filled field adds to what is typed.
 * @param supportingText help under the box, in a smaller type. With [error] it is the message that says what to put
 *   right, which a screen reader announces as the error.
 * @param error whether the text is wrong: the box is outlined in the danger role's colour, the supporting text and
 *   the caret turn to it, and a screen reader is told.
 * @param leadingIcon what stands before the label and the text, in the secondary text colour. A slot does not size
 *   what is put in it: `PantrixIcon(size = PantrixTheme.style(FilledTextFieldStyle).iconSize)` is the style's size.
 * @param trailingIcon what stands after the text, and after the clear button: a currency's sign after an amount.
 * @param showClearButton shows a button that empties the field, while the field can be typed into and is not empty.
 *   It leaves the caret in the field, and is no stop for Tab.
 * @param maxLength the most characters the user can enter, counted as `String.length` counts them. An edit that
 *   would pass the limit is turned down whole. Text set in code is not cut, and the user can still make it shorter.
 *   It has to be positive.
 * @param showCharacterCount shows `count/maxLength` under the box while [maxLength] is set.
 * @param textStyle the style of the text at its largest: a role of the theme's typography, such as
 *   `PantrixTheme.typography.title` for an amount. What it leaves unset is the body's in the medium weight, which is
 *   what a filled field's text is set in without it. A box too short for the style grows to hold its label and a
 *   line of it.
 * @param minFontSize the smallest the text gets: a size in sp, or one in em, which is a share of the style's own. It
 *   is the theme's footnote size unless told. A text that does not fit at this size scrolls, and at the style's own
 *   size or above it the text never shrinks.
 * @param lineLimits one line, or `TextFieldLineLimits.MultiLine`, in which the text wraps and Enter starts a new
 *   line. The box is as tall as its lines are at the text's largest size: it grows from `minHeightInLines` to
 *   `maxHeightInLines`, and past the most of them the text is set smaller. With no most lines the box grows with its
 *   text for as long as it may, and the text is set smaller only where the field is given a height. Tab moves the
 *   focus on from either.
 * @param keyboardOptions the keyboard's type, its capitals, its corrections and its action key.
 * @param onKeyboardAction called for the keyboard's action key, for the action [keyboardOptions] names. A field of
 *   one line that names none is given `ImeAction.Done` for it, since the default action never reaches a handler.
 *   Null keeps what Android does.
 * @param inputTransformation what is done to the text as the user types it. With [maxLength], it comes first and the
 *   limit applies to what it lets through.
 * @param outputTransformation how the text is shown, without changing it: an amount's separators. The text is fitted
 *   as it is shown.
 * @param contentType what the field holds, for Android's autofill to fill it in: `ContentType.CreditCardNumber` and
 *   the like.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this call's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay
 *   the theme's. A disabled field has no fill and is drawn in the theme's disabled text colour whatever is given.
 * @param contentDescription what a screen reader says for the field: its name where it has no [label]. A
 *   [placeholder] that says the same is then left to the eye.
 * @param interactionSource the field's interactions, hoisted: its focus, its hover and its presses. It keeps a source
 *   of its own when this is null.
 * @param tagKey the field's automation key: the field is `FilledAutoResizeTextField_<tagKey>`, and its clear button
 *   `FilledAutoResizeTextFieldClear_<tagKey>`. The field reports that it took the focus and that it was cleared, and
 *   never its text.
 */
@PantrixComponent(
    name = "FilledAutoResizeTextField",
    category = "inputs",
    description = "A text input whose label is inside a filled box and whose text shrinks to fit the box and grows " +
        "back as it is shortened, on one line or several, for an amount, a number or a note that is read whole, " +
        "with supporting and error text, icons, a clear button, a character count and form binding.",
    keywords = ["autosize input", "shrink to fit", "amount input", "floating label", "filled input"]
)
@PantrixExample(
    title = "An amount, read when it is used",
    code = """
val amount = rememberTextFieldState()
PantrixFilledAutoResizeTextField(
    state = amount,
    modifier = Modifier.fillMaxWidth(),
    label = stringResource(R.string.amount),
    placeholder = "0",
    trailingIcon = { PantrixText(text = "TL") },
    textStyle = PantrixTheme.typography.title,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    tagKey = "amount"
)
PantrixButton(text = stringResource(R.string.send), onClick = { onSend(amount.text.toString()) })
"""
)
@PantrixExample(
    title = "Its text, to a view model as it is typed",
    code = """
val initial = remember(viewModel) { viewModel.uiState.value }
val card = rememberTextFieldState(initial.cardNumber)
LaunchedEffect(card) {
    snapshotFlow { card.text.toString() }.collectLatest { viewModel.updateCardNumber(it) }
}
PantrixFilledAutoResizeTextField(
    state = card,
    label = stringResource(R.string.card_number),
    maxLength = 19,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    contentType = ContentType.CreditCardNumber,
    tagKey = "card"
)
"""
)
@PantrixExample(
    title = "Held as a String, digits only",
    code = """
var amount by rememberSaveable { mutableStateOf("") }
PantrixFilledAutoResizeTextField(
    value = amount,
    onValueChange = { if (it.all(Char::isDigit)) amount = it },
    label = stringResource(R.string.amount),
    textStyle = PantrixTheme.typography.title,
    minFontSize = 14.sp,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    tagKey = "amount"
)
"""
)
@PantrixExample(
    title = "A note in a box of three lines",
    code = """
val note = rememberTextFieldState()
PantrixFilledAutoResizeTextField(
    state = note,
    modifier = Modifier.fillMaxWidth(),
    label = stringResource(R.string.note),
    lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 3),
    tagKey = "note"
)
"""
)
@PantrixExample(
    title = "Bound to a form's field",
    code = """
val form = rememberFormState()
PantrixFilledAutoResizeTextField(
    field = form.field("iban", initial = "", Rules.notBlank(stringResource(R.string.iban_required))),
    form = form,
    label = stringResource(R.string.iban),
    showClearButton = true
)
"""
)
@Composable
public fun PantrixFilledAutoResizeTextField(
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
    textStyle: TextStyle? = null,
    minFontSize: TextUnit = PantrixTheme.typography.footnote.fontSize,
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
    val lines = FitLines.of(lineLimits)
    FilledAutoResizeStateCore(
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
            lineLimits = lines.limits,
            keyboardOptions = keyboardOptions.forAHandler(onKeyboardAction, lines.limits),
            onKeyboardAction = onKeyboardAction,
            inputTransformation = limited,
            outputTransformation = outputTransformation,
            contentType = contentType
        ),
        fit = rememberTextFit(
            textStyle = textStyle,
            minFontSize = minFontSize,
            lines = lines,
            base = filledBodyStyle(PantrixTheme.style(FilledTextFieldStyle, style))
        ),
        style = style,
        colors = colors,
        tagKey = tagKey,
        interactionSource = interactionSource
    )
}

/**
 * A filled text field whose text shrinks to fit, and whose text is a `String` its caller holds: [value] is what it
 * shows, and [onValueChange] is asked for every change the user makes.
 *
 * It looks, measures and shrinks its text as the field on a `TextFieldState` does, and underneath it is Foundation's
 * text field of a value and a callback. The text the callback is given has to come back as [value] by the next frame,
 * or the field shows the old text again and the caret jumps: keep the text in state that the callback writes at once,
 * and take the `TextFieldState` overload when the text lives in a flow. What comes back may differ from what was asked
 * for, which is how this overload filters: a change the callback does not take is not shown.
 *
 * It speaks the vocabulary of the text field underneath: [singleLine], [minLines] and [maxLines] for its lines.
 *
 * @param value the text the field shows.
 * @param onValueChange asked for each change the user makes, with the whole new text, and by the clear button with
 *   an empty one.
 * @param modifier the modifier of the whole field: its box and what is under it.
 * @param enabled whether the field can be typed into.
 * @param readOnly whether the text can only be read: it can still be focused, selected and copied.
 * @param label what the field is for, written inside the box: the field's name for a screen reader.
 * @param placeholder shown where the text goes while the field is empty and its label is out of the way, in the
 *   text's size.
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
 * @param textStyle the style of the text at its largest. What it leaves unset is the body's in the medium weight.
 * @param minFontSize the smallest the text gets, in sp or in em: the theme's footnote size unless told. A text that
 *   does not fit at this size scrolls.
 * @param singleLine whether the field holds one line, which is fitted to the box's width. It does unless told. A
 *   line break in [value] is then shown as a space, and [value] keeps it.
 * @param minLines the least lines the box is tall, in a field of several, counted at the text's largest size.
 * @param maxLines the most lines the box grows to, in a field of several, before its text is set smaller.
 * @param keyboardOptions the keyboard's type, its capitals, its corrections and its action key.
 * @param keyboardActions what the keyboard's action key does, for the action [keyboardOptions] names.
 * @param visualTransformation how the text is shown, without changing it: an amount's separators. The text is fitted
 *   as it is shown.
 * @param contentType what the field holds, for Android's autofill to fill it in.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this call's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay
 *   the theme's. A disabled field has no fill and is drawn in the theme's disabled text colour whatever is given.
 * @param contentDescription what a screen reader says for the field: its name where it has no [label].
 * @param interactionSource the field's interactions, hoisted. It keeps a source of its own when this is null.
 * @param tagKey the field's automation key: the field is `FilledAutoResizeTextField_<tagKey>`, and its clear button
 *   `FilledAutoResizeTextFieldClear_<tagKey>`.
 */
@Composable
public fun PantrixFilledAutoResizeTextField(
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
    textStyle: TextStyle? = null,
    minFontSize: TextUnit = PantrixTheme.typography.footnote.fontSize,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    contentType: ContentType? = null,
    style: FilledTextFieldStyle? = null,
    colors: FilledTextFieldColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    tagKey: String? = null
) {
    require(maxLength == null || maxLength > 0) { "maxLength must be positive, was $maxLength" }
    val lines = FitLines.of(singleLine, minLines, maxLines)
    FilledAutoResizeValueCore(
        value = value,
        onValueChange = onValueChange,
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
        input = ValueInput(
            singleLine = lines.single,
            // The box keeps the heights of several lines: the text field would count them in the size it is given.
            minLines = 1,
            maxLines = if (lines.single) 1 else Int.MAX_VALUE,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            visualTransformation = visualTransformation,
            contentType = contentType,
            maxLength = maxLength
        ),
        fit = rememberTextFit(
            textStyle = textStyle,
            minFontSize = minFontSize,
            lines = lines,
            base = filledBodyStyle(PantrixTheme.style(FilledTextFieldStyle, style))
        ),
        style = style,
        colors = colors,
        tagKey = tagKey,
        interactionSource = interactionSource
    )
}

/**
 * A filled text field whose text shrinks to fit, bound to a form's field: its text, its error and its name come from
 * [field].
 *
 * The field's value and the text on screen stay in step both ways: typing changes the field, and a change made to the
 * field in code, such as a reset, replaces the text. When the focus leaves, the field is marked touched and checked,
 * which is when an error first shows. While the field is in error its message takes the place of [supportingText].
 * The field's id is the automation key, `FilledAutoResizeTextField_<id>`, and the form can send the focus here when
 * it is submitted with this field in error.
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
 * @param placeholder shown where the text goes while the field is empty and its label is out of the way, in the
 *   text's size.
 * @param supportingText help under the box, while the field has no error to show there.
 * @param leadingIcon what stands before the label and the text.
 * @param trailingIcon what stands after the text, and after the clear button.
 * @param showClearButton shows a button that empties the field, while it can be typed into and is not empty.
 * @param maxLength the most characters the user can enter. It has to be positive.
 * @param showCharacterCount shows `count/maxLength` under the box while [maxLength] is set.
 * @param textStyle the style of the text at its largest. What it leaves unset is the body's in the medium weight.
 * @param minFontSize the smallest the text gets, in sp or in em: the theme's footnote size unless told.
 * @param lineLimits one line, or `TextFieldLineLimits.MultiLine`, whose text is set smaller past the most of its
 *   lines. Tab moves the focus on from either.
 * @param keyboardOptions the keyboard's type, its capitals, its corrections and its action key.
 * @param onKeyboardAction called for the keyboard's action key, in place of the form's submit.
 * @param inputTransformation what is done to the text as the user types it.
 * @param outputTransformation how the text is shown, without changing it. The text is fitted as it is shown.
 * @param contentType what the field holds, for Android's autofill to fill it in.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this call's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay
 *   the theme's. A disabled field has no fill and is drawn in the theme's disabled text colour whatever is given.
 * @param contentDescription what a screen reader says for the field where it has no [label].
 * @param interactionSource the field's interactions, hoisted. It keeps a source of its own when this is null.
 */
@Composable
public fun PantrixFilledAutoResizeTextField(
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
    textStyle: TextStyle? = null,
    minFontSize: TextUnit = PantrixTheme.typography.footnote.fontSize,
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
    val lines = FitLines.of(lineLimits)
    val submits = form != null && lines.single
    val options = if (submits) keyboardOptions.withAnActionToSubmit() else keyboardOptions
    val action = rememberFormAction(sync, form.takeIf { submits }, options.imeAction, onKeyboardAction)
    FilledAutoResizeStateCore(
        state = sync.state,
        modifier = modifier.focusRequester(field.focusRequester).onFocusChanged { sync.focusChanged(it.isFocused) },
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
        input = FieldInput(lines.limits, options, action, limited, outputTransformation, contentType),
        fit = rememberTextFit(
            textStyle = textStyle,
            minFontSize = minFontSize,
            lines = lines,
            base = filledBodyStyle(PantrixTheme.style(FilledTextFieldStyle, style))
        ),
        style = style,
        colors = colors,
        tagKey = field.id,
        interactionSource = interactionSource
    )
}

/**
 * The field on a state, as two of the overloads draw it: the text field's engine and the filled text field's
 * decoration, with the text set in the size that fits the room the decoration gives it.
 */
@Composable
private fun FilledAutoResizeStateCore(
    state: TextFieldState,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    error: Boolean,
    parts: FieldParts,
    input: FieldInput,
    fit: TextFit,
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
        singleLine = fit.lines.single,
        fit = fit
    )
    val largest = filledTextStyle(enabled, look.colors.text, fit.textStyle)
    val fitted = rememberFittedText(fit, largest, state, input.outputTransformation)
    StateFieldEngine(
        component = COMPONENT,
        state = state,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        error = error,
        parts = parts,
        input = input,
        textStyle = largest.copy(fontSize = fitted.value.size),
        cursorColor = look.colors.cursor,
        errorColor = look.colors.error,
        tagKey = tagKey,
        interactionSource = interactionSource
    ) { frame, innerTextField ->
        FilledFieldDecoration(COMPONENT, look, parts, frame, tagKey) { FittedTextField(fit, fitted, innerTextField) }
    }
}

/**
 * The field of a value and a callback: the engine of that kind, with the same decoration and the same fit around its
 * text as [FilledAutoResizeStateCore] puts around its own.
 */
@Composable
private fun FilledAutoResizeValueCore(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    error: Boolean,
    parts: FieldParts,
    input: ValueInput,
    fit: TextFit,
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
        singleLine = fit.lines.single,
        fit = fit
    )
    val largest = filledTextStyle(enabled, look.colors.text, fit.textStyle)
    val fitted = rememberFittedText(fit, largest, value, input.visualTransformation)
    ValueFieldEngine(
        component = COMPONENT,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        error = error,
        parts = parts,
        input = input,
        textStyle = largest.copy(fontSize = fitted.value.size),
        cursorColor = look.colors.cursor,
        errorColor = look.colors.error,
        tagKey = tagKey,
        interactionSource = interactionSource
    ) { frame, innerTextField ->
        FilledFieldDecoration(COMPONENT, look, parts, frame, tagKey) { FittedTextField(fit, fitted, innerTextField) }
    }
}

/** The name the field's tag and its events carry. */
private const val COMPONENT = "FilledAutoResizeTextField"
