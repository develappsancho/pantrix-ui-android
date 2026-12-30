package com.pantrixui.android.components.inputs.textarea

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.elements.form.boundTo
import com.pantrixui.android.components.inputs.common.BindsTheLimit
import com.pantrixui.android.components.inputs.common.TextLimit
import com.pantrixui.android.components.inputs.common.forAnArea
import com.pantrixui.android.components.inputs.common.rememberPastTheLimit
import com.pantrixui.android.components.inputs.common.rememberSubmit
import com.pantrixui.android.components.inputs.common.requireAreaLimits
import com.pantrixui.android.components.inputs.common.submitsOnShortcut
import com.pantrixui.android.components.inputs.textfield.FieldInput
import com.pantrixui.android.components.inputs.textfield.FieldLook
import com.pantrixui.android.components.inputs.textfield.FieldParts
import com.pantrixui.android.components.inputs.textfield.StateFieldEngine
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldDecoration
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.inputs.textfield.ValueFieldEngine
import com.pantrixui.android.components.inputs.textfield.ValueInput
import com.pantrixui.android.components.inputs.textfield.fieldTextStyle
import com.pantrixui.android.components.inputs.textfield.orTheme
import com.pantrixui.android.components.inputs.textfield.rememberFieldText
import com.pantrixui.android.components.inputs.textfield.rememberLimited
import com.pantrixui.android.components.inputs.textfield.typed
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * A text area: a field for text of several lines, a comment, a message or a note, that grows with what is typed and
 * then scrolls, under a label, with help or an error's message below it and a count of its characters.
 *
 * The box is [minLines] lines tall while it is empty and grows a line at a time with its text, up to [maxLines]. Past
 * them the text scrolls in the box, and a thin bar at the box's end shows how far.
 *
 * Enter starts a new line on every keyboard: a software keyboard always shows its key for one, and never an action in
 * its place. A text that is sent takes [onSubmit], which Ctrl and Enter call from a hardware keyboard; a screen gives
 * it a button as well, since a software keyboard has no such keys. Tab moves the focus on, and does not type a tab,
 * which would leave a keyboard no way forward out of the field.
 *
 * A [maxLength] is soft unless told otherwise: the text may pass it, and the count then says how far past it the text
 * is, in words, with the border in the error's colour. A paste that does not fit is kept whole, for the user to cut
 * where they choose. `TextLimit.Block` turns an edit past the limit down instead, as a text field's limit does.
 *
 * It is the label, the box and the supporting text of
 * [com.pantrixui.android.components.inputs.textfield.PantrixTextField], and takes that component's `style` and
 * `colors`: a product that restyles its text fields restyles its text areas with them. It is built on a
 * `TextFieldState`, and has an overload that takes a `value` and an `onValueChange`, and one for a form's field.
 *
 * @param state the text and the selection. Create it with `rememberTextFieldState()`, and read what was typed from
 *   it: `state.text` where the text is used, or `snapshotFlow { state.text.toString() }` to follow it as it changes.
 * @param modifier the modifier of the whole field: its label, its box and what is under it. `fillMaxWidth()` makes
 *   the box as wide as its parent. A height is the whole field's as well, in place of its lines: the box fills what the
 *   label and the supporting text leave of it, and its text scrolls in it.
 * @param enabled whether the field can be typed into. One that cannot takes no focus, is drawn in the disabled
 *   colours and says so.
 * @param readOnly whether the text can only be read: it can still be focused, selected, copied and scrolled.
 * @param label what the field is for, written above the box: the field's name for a screen reader.
 * @param optional whether the field may stay empty: the theme's word for it, `Optional`, stands at the end of the
 *   [label], and a screen reader hears it after the label's words.
 * @param required whether the field has to be filled: the theme's word for it, `Required`, stands at the end of the
 *   [label] in the place of the word for one that may stay empty, and a screen reader hears it after the label's words.
 *   It says so and checks nothing: a form's rule holds the field to it.
 * @param placeholder shown in the box while it is empty. It is no label: it goes as soon as the user types.
 * @param supportingText help under the box, in a smaller type. With [error] it is the message that says what to put
 *   right, which a screen reader announces as the error.
 * @param error whether the text is wrong: the border, the label, the supporting text and the caret turn to the danger
 *   role, and a screen reader is told. A text past a soft [maxLength] is drawn in error as well.
 * @param leadingIcon what stands before the text, at its first line, in the secondary text colour. A slot does not
 *   size what is put in it: `PantrixIcon(size = PantrixTheme.style(TextFieldStyle).iconSize.toDp())` is the style's
 *   size.
 * @param trailingIcon what stands after the text at its first line, and after the clear button.
 * @param showClearButton shows a button at the first line that empties the field, while the field can be typed into
 *   and is not empty. It leaves the caret in the field. It is no stop for Tab, and a screen reader still reaches it as
 *   a button.
 * @param minLines how many lines tall the box is at the least, while it is empty. At least one.
 * @param maxLines how many lines tall the box grows to with its text before the text scrolls in it. No fewer than
 *   [minLines]: the two the same give a box that keeps its height.
 * @param maxLength the most characters the text should hold, counted as `String.length` counts them, so that an emoji
 *   can count as two. What an edit past it does is [overLimit]'s. It has to be positive.
 * @param overLimit what an edit past [maxLength] does: `TextLimit.Allow` takes it and shows that the text is too long,
 *   and `TextLimit.Block` turns it down whole.
 * @param showCharacterCount shows the count under the box while [maxLength] is set: `120/500`, and past the limit how
 *   far past it, `12 over the limit`. A screen reader is told it once typing pauses, at the limit and past it.
 * @param onSubmit called for Ctrl and Enter on a hardware keyboard, and for Meta and Enter where the keyboard has a
 *   Meta key: the text is sent. Null leaves the keys to the field. It is reported, and the text never is.
 * @param keyboardOptions the keyboard's type, its capitals and its corrections: a sentence starts with a capital
 *   unless told otherwise. The keyboard's action is always the new line, whatever is named here.
 * @param inputTransformation what is done to the text as the user types it. With a [maxLength] that blocks, it comes
 *   first and the limit applies to what it lets through.
 * @param outputTransformation how the text is shown, without changing it.
 * @param style this call's own style, the text field's: over every enclosing one and under the density. Only the
 *   fields it sets change.
 * @param colors this call's own colours, the text field's, in place of the theme's roles: the ones it sets are used,
 *   and the rest stay the theme's. A disabled field is drawn in the theme's disabled colours whatever is given.
 * @param contentDescription what a screen reader says for the field: its name where it has no [label]. A
 *   [placeholder] that says the same is then left to the eye, so that the field is not named twice while it is empty.
 * @param interactionSource the field's interactions, hoisted: its focus, its hover and its presses. It keeps a source
 *   of its own when this is null.
 * @param tagKey the field's automation key: the field is `TextArea_<tagKey>` and its clear button
 *   `TextAreaClear_<tagKey>`. The field reports that it took the focus, that it was cleared and that it was submitted,
 *   and never its text.
 */
@PantrixComponent(
    name = "TextArea",
    category = "inputs",
    description = "A text input of several lines on a TextFieldState that grows with its text and then scrolls, with " +
        "a soft or hard character limit with its count, a submit on Ctrl and Enter, a label, supporting and error " +
        "text, icons, a clear button and form binding.",
    keywords = ["textarea", "multiline input", "comment box", "message box", "notes field", "long text"]
)
@PantrixExample(
    title = "A comment that grows with its text",
    code = """
val comment = rememberTextFieldState()
PantrixTextArea(
    state = comment,
    label = stringResource(R.string.comment),
    placeholder = stringResource(R.string.comment_hint),
    maxLength = 500,
    tagKey = "comment"
)
"""
)
@PantrixExample(
    title = "A message sent with Ctrl and Enter",
    code = """
val message = rememberTextFieldState()
PantrixTextArea(
    state = message,
    label = stringResource(R.string.message),
    minLines = 2,
    maxLines = 6,
    onSubmit = { viewModel.send(message.text.toString()) },
    tagKey = "message"
)
"""
)
@PantrixExample(
    title = "Bound to a form's field",
    code = """
val form = rememberFormState()
val bio = form.field("bio", initial = "")
PantrixTextArea(
    field = bio,
    form = form,
    label = stringResource(R.string.bio),
    maxLength = 160
)
"""
)
@PantrixExample(
    title = "Held as a String, with a limit that blocks",
    code = """
var note by remember { mutableStateOf("") }
PantrixTextArea(
    value = note,
    onValueChange = { note = it },
    label = stringResource(R.string.note),
    maxLength = 200,
    overLimit = TextLimit.Block,
    tagKey = "note"
)
"""
)
@Composable
public fun PantrixTextArea(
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
    minLines: Int = DEFAULT_MIN_LINES,
    maxLines: Int = DEFAULT_MAX_LINES,
    maxLength: Int? = null,
    overLimit: TextLimit = TextLimit.Allow,
    showCharacterCount: Boolean = true,
    onSubmit: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    style: TextFieldStyle? = null,
    colors: TextFieldColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    optional: Boolean = false,
    required: Boolean = false,
    tagKey: String? = null
) {
    requireAreaLimits(minLines, maxLines, maxLength)
    val limited = rememberLimited(inputTransformation, maxLength.takeIf { overLimit == TextLimit.Block })
    val past = rememberPastTheLimit(state, maxLength)
    val submit = rememberSubmit(COMPONENT, tagKey, onSubmit)
    TextAreaCore(
        state = state,
        modifier = modifier.submitsOnShortcut(submit),
        enabled = enabled,
        readOnly = readOnly,
        error = error || past,
        parts = FieldParts(
            label = label,
            optional = optional,
            required = required,
            placeholder = placeholder,
            supportingText = supportingText,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            showClearButton = showClearButton,
            counterLimit = maxLength?.takeIf { showCharacterCount },
            contentDescription = contentDescription,
            overLimitInWords = true,
            errorSaid = PantrixTheme.strings.tooLong.takeIf { past && !error }
        ),
        input = FieldInput(
            lineLimits = TextFieldLineLimits.MultiLine(minLines, maxLines),
            keyboardOptions = keyboardOptions.forAnArea(),
            onKeyboardAction = null,
            inputTransformation = limited,
            outputTransformation = outputTransformation,
            contentType = null
        ),
        style = style,
        colors = colors,
        tagKey = tagKey,
        interactionSource = interactionSource
    )
}

/**
 * A text area whose text is a `String` its caller holds: [value] is what it shows, and [onValueChange] is asked for
 * every change the user makes.
 *
 * It looks, measures and behaves as the text area on a `TextFieldState` does, and underneath it is Foundation's text
 * field of a value and a callback, with what that brings. The text the callback is given has to come back as [value]
 * by the next frame, or the field shows the old text again and the caret jumps: keep the text in state that the
 * callback writes at once, and take the `TextFieldState` overload when the text lives in a flow or is changed away
 * from the screen. That text field does not tell how far its text is scrolled, so its box has no bar that shows it.
 *
 * @param value the text the field shows.
 * @param onValueChange asked for each change the user makes, with the whole new text, and by the clear button with
 *   an empty one.
 * @param modifier the modifier of the whole field: its label, its box and what is under it. A height is the whole
 *   field's, in place of its lines.
 * @param enabled whether the field can be typed into. One that cannot takes no focus, is drawn in the disabled
 *   colours and says so.
 * @param readOnly whether the text can only be read: it can still be focused, selected and copied.
 * @param label what the field is for, written above the box: the field's name for a screen reader.
 * @param optional whether the field may stay empty: the theme's word for it, `Optional`, stands at the end of the
 *   [label], and a screen reader hears it after the label's words.
 * @param required whether the field has to be filled: the theme's word for it, `Required`, stands at the end of the
 *   [label] in the place of the word for one that may stay empty, and a screen reader hears it after the label's words.
 *   It says so and checks nothing: a form's rule holds the field to it.
 * @param placeholder shown in the box while it is empty.
 * @param supportingText help under the box. With [error] it is the message that says what to put right, which a
 *   screen reader announces as the error.
 * @param error whether the text is wrong: the border, the label, the supporting text and the caret turn to the danger
 *   role, and a screen reader is told. A text past a soft [maxLength] is drawn in error as well.
 * @param leadingIcon what stands before the text, at its first line.
 * @param trailingIcon what stands after the text at its first line, and after the clear button.
 * @param showClearButton shows a button at the first line that asks for an empty text, while the field can be typed
 *   into and is not empty. It leaves the caret in the field, and is no stop for Tab.
 * @param minLines how many lines tall the box is at the least. At least one.
 * @param maxLines how many lines tall the box grows to with its text before the text scrolls in it. No fewer than
 *   [minLines].
 * @param maxLength the most characters the text should hold, counted as `String.length` counts them. What an edit past
 *   it does is [overLimit]'s. It has to be positive.
 * @param overLimit what an edit past [maxLength] does: `TextLimit.Allow` asks for it and shows that the text is too
 *   long, and `TextLimit.Block` turns it down before [onValueChange] is asked.
 * @param showCharacterCount shows the count under the box while [maxLength] is set, and past the limit how far past it.
 * @param onSubmit called for Ctrl and Enter on a hardware keyboard. Null leaves the keys to the field.
 * @param keyboardOptions the keyboard's type, its capitals and its corrections. The keyboard's action is always the new
 *   line, whatever is named here.
 * @param style this call's own style, the text field's: over every enclosing one and under the density.
 * @param colors this call's own colours, the text field's, in place of the theme's roles. A disabled field is drawn in
 *   the theme's disabled colours whatever is given.
 * @param contentDescription what a screen reader says for the field where it has no [label].
 * @param interactionSource the field's interactions, hoisted. It keeps a source of its own when this is null.
 * @param tagKey the field's automation key: the field is `TextArea_<tagKey>` and its clear button
 *   `TextAreaClear_<tagKey>`. The field reports that it took the focus, that it was cleared and that it was submitted,
 *   and never its text.
 */
@Composable
public fun PantrixTextArea(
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
    minLines: Int = DEFAULT_MIN_LINES,
    maxLines: Int = DEFAULT_MAX_LINES,
    maxLength: Int? = null,
    overLimit: TextLimit = TextLimit.Allow,
    showCharacterCount: Boolean = true,
    onSubmit: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
    style: TextFieldStyle? = null,
    colors: TextFieldColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    optional: Boolean = false,
    required: Boolean = false,
    tagKey: String? = null
) {
    requireAreaLimits(minLines, maxLines, maxLength)
    val past = maxLength != null && value.length > maxLength
    val submit = rememberSubmit(COMPONENT, tagKey, onSubmit)
    val look = FieldLook(
        style = PantrixTheme.style(TextFieldStyle, style),
        colors = colors.orTheme(),
        enabled = enabled,
        editable = enabled && !readOnly,
        error = error || past,
        singleLine = false
    )
    val parts = FieldParts(
        label = label,
        optional = optional,
        required = required,
        placeholder = placeholder,
        supportingText = supportingText,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        showClearButton = showClearButton,
        counterLimit = maxLength?.takeIf { showCharacterCount },
        contentDescription = contentDescription,
        overLimitInWords = true,
        errorSaid = PantrixTheme.strings.tooLong.takeIf { past && !error }
    )
    ValueFieldEngine(
        component = COMPONENT,
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.submitsOnShortcut(submit),
        enabled = enabled,
        readOnly = readOnly,
        error = look.error,
        parts = parts,
        input = ValueInput(
            singleLine = false,
            minLines = minLines,
            maxLines = maxLines,
            keyboardOptions = keyboardOptions.forAnArea(),
            keyboardActions = KeyboardActions.Default,
            contentType = null,
            maxLength = maxLength.takeIf { overLimit == TextLimit.Block }
        ),
        textStyle = fieldTextStyle(enabled, look.colors.text, look.style.typed()),
        cursorColor = look.colors.cursor,
        errorColor = look.colors.error,
        tagKey = tagKey,
        interactionSource = interactionSource
    ) { frame, innerTextField ->
        TextFieldDecoration(COMPONENT, look, parts, frame, tagKey, innerTextField = innerTextField)
    }
}

/**
 * A text area bound to a form's field: its text, its error and its name come from [field].
 *
 * The field's value and the text on screen stay in step both ways: typing changes the field, and a change made to the
 * field in code, such as a reset, replaces the text. When the focus leaves, the field is marked touched and checked,
 * which is when an error first shows. While the field is in error its message takes the place of [supportingText].
 * A text past a soft [maxLength] puts the field in error as well, so that the form is not submitted with it: the
 * message is `PantrixStrings.tooLong`, and the count says how far past the limit the text is. The field's id is the
 * automation key, `TextArea_<id>`, and the form can send the focus here when it is submitted with this field in
 * error.
 *
 * @param field the field the text area shows and changes.
 * @param modifier the modifier of the whole field.
 * @param form given, Ctrl and Enter submit the form through the button registered with it: the form is checked, and
 *   then submitted or the focus sent to its first field in error. Enter alone starts a new line. An [onSubmit] of the
 *   caller's own takes the place of the form's submit.
 * @param enabled whether the field can be typed into. One that cannot leaves its limit out of the form's check: the
 *   field's own rules alone hold the form then.
 * @param readOnly whether the text can only be read.
 * @param label what the field is for, written above the box: the field's name for a screen reader.
 * @param optional whether the field may stay empty: the theme's word for it, `Optional`, stands at the end of the
 *   [label], and a screen reader hears it after the label's words.
 * @param required whether the field has to be filled: the theme's word for it, `Required`, stands at the end of the
 *   [label] in the place of the word for one that may stay empty, and a screen reader hears it after the label's words.
 *   It says so and checks nothing: a form's rule holds the field to it.
 * @param placeholder shown in the box while it is empty.
 * @param supportingText help under the box, while the field has no error to show there.
 * @param leadingIcon what stands before the text, at its first line.
 * @param trailingIcon what stands after the text at its first line, and after the clear button.
 * @param showClearButton shows a button that empties the field, while it can be typed into and is not empty.
 * @param minLines how many lines tall the box is at the least. At least one.
 * @param maxLines how many lines tall the box grows to with its text before the text scrolls in it. No fewer than
 *   [minLines].
 * @param maxLength the most characters the text should hold. It has to be positive.
 * @param overLimit what an edit past [maxLength] does: `TextLimit.Allow` takes it and puts the field in error, and
 *   `TextLimit.Block` turns it down whole.
 * @param showCharacterCount shows the count under the box while [maxLength] is set, and past the limit how far past it.
 * @param onSubmit called for Ctrl and Enter on a hardware keyboard, in place of the form's submit.
 * @param keyboardOptions the keyboard's type, its capitals and its corrections. The keyboard's action is always the new
 *   line, whatever is named here.
 * @param inputTransformation what is done to the text as the user types it.
 * @param outputTransformation how the text is shown, without changing it.
 * @param style this call's own style, the text field's: over every enclosing one and under the density.
 * @param colors this call's own colours, the text field's, in place of the theme's roles. A disabled field is drawn in
 *   the theme's disabled colours whatever is given.
 * @param contentDescription what a screen reader says for the field where it has no [label].
 * @param interactionSource the field's interactions, hoisted. It keeps a source of its own when this is null.
 */
@Composable
public fun PantrixTextArea(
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
    minLines: Int = DEFAULT_MIN_LINES,
    maxLines: Int = DEFAULT_MAX_LINES,
    maxLength: Int? = null,
    overLimit: TextLimit = TextLimit.Allow,
    showCharacterCount: Boolean = true,
    onSubmit: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
    inputTransformation: InputTransformation? = null,
    outputTransformation: OutputTransformation? = null,
    style: TextFieldStyle? = null,
    colors: TextFieldColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    optional: Boolean = false,
    required: Boolean = false
) {
    requireAreaLimits(minLines, maxLines, maxLength)
    val limited = rememberLimited(inputTransformation, maxLength.takeIf { overLimit == TextLimit.Block })
    val sync = rememberFieldText(field)
    val tooLong = PantrixTheme.strings.tooLong
    BindsTheLimit(field, maxLength, overLimit, tooLong, enabled)
    val past = rememberPastTheLimit(sync.state, maxLength)
    val formSubmit = form?.let { submitted ->
        {
            // The last keystroke may not have reached the field yet.
            sync.pushText()
            submitted.requestSubmit()
        }
    }
    val submit = rememberSubmit(COMPONENT, field.id, onSubmit ?: formSubmit)
    TextAreaCore(
        state = sync.state,
        modifier = modifier
            .boundTo(field)
            .onFocusChanged { sync.focusChanged(it.isFocused) }
            .submitsOnShortcut(submit),
        enabled = enabled,
        readOnly = readOnly,
        error = field.error != null || past,
        parts = FieldParts(
            label = label,
            optional = optional,
            required = required,
            placeholder = placeholder,
            supportingText = field.error ?: supportingText,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            showClearButton = showClearButton,
            counterLimit = maxLength?.takeIf { showCharacterCount },
            contentDescription = contentDescription,
            overLimitInWords = true,
            errorSaid = tooLong.takeIf { past && field.error == null }
        ),
        input = FieldInput(
            lineLimits = TextFieldLineLimits.MultiLine(minLines, maxLines),
            keyboardOptions = keyboardOptions.forAnArea(),
            onKeyboardAction = null,
            inputTransformation = limited,
            outputTransformation = outputTransformation,
            contentType = null
        ),
        style = style,
        colors = colors,
        tagKey = field.id,
        interactionSource = interactionSource
    )
}

/** The text area on a state, as two of the overloads draw it: the text field's engine, with its decoration. */
@Composable
private fun TextAreaCore(
    state: TextFieldState,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    error: Boolean,
    parts: FieldParts,
    input: FieldInput,
    style: TextFieldStyle?,
    colors: TextFieldColors?,
    tagKey: String?,
    interactionSource: MutableInteractionSource?
) {
    val look = FieldLook(
        style = PantrixTheme.style(TextFieldStyle, style),
        colors = colors.orTheme(),
        enabled = enabled,
        editable = enabled && !readOnly,
        error = error,
        singleLine = false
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
        textStyle = fieldTextStyle(enabled, look.colors.text, look.style.typed()),
        cursorColor = look.colors.cursor,
        errorColor = look.colors.error,
        tagKey = tagKey,
        interactionSource = interactionSource
    ) { frame, innerTextField ->
        TextFieldDecoration(COMPONENT, look, parts, frame, tagKey, innerTextField = innerTextField)
    }
}

/** The name the field's tag and its events carry. */
private const val COMPONENT = "TextArea"

/** A box of three lines while it is empty, which reads as a place to write in, that grows to eight and then scrolls. */
private const val DEFAULT_MIN_LINES = 3
private const val DEFAULT_MAX_LINES = 8
