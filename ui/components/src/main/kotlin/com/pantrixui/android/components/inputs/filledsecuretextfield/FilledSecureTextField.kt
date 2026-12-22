package com.pantrixui.android.components.inputs.filledsecuretextfield

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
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
import com.pantrixui.android.components.inputs.securetextfield.SecureFieldEngine
import com.pantrixui.android.components.inputs.securetextfield.SecureInput
import com.pantrixui.android.components.inputs.textfield.FieldParts
import com.pantrixui.android.components.inputs.textfield.rememberFieldText
import com.pantrixui.android.components.inputs.textfield.rememberFormAction
import com.pantrixui.android.components.inputs.textfield.rememberLimited
import com.pantrixui.android.components.inputs.textfield.withAnActionToSubmit
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * A secure text field whose label is inside its box: a password, a PIN or a card's security code in the filled box of
 * [com.pantrixui.android.components.inputs.filledtextfield.PantrixFilledTextField].
 *
 * What is typed is drawn as dots, and cannot be cut, copied or dragged out of the field. Android is told that the
 * field holds a password, and while the text is hidden it is given the dots for the text: a screen reader reads no
 * password out, and a password manager still fills the field and saves it. The field holds one line.
 *
 * A button at the box's end shows the text and hides it again. With a keyboard it is a Tab stop of its own, after the
 * field, and the keyboard's `Next` goes past it to the next field. A press on it with a pointer leaves the caret where
 * it is. That the text was shown is not saved: it is hidden again when the field is made anew, as it is after the
 * screen turns.
 *
 * The label rests where the text will be, and moves up to its own line above the text when the field takes the focus
 * or holds a text. The box is filled and has no outline at rest, and is outlined with the focus and in error. It is
 * that filled box around the secure text field that
 * [com.pantrixui.android.components.inputs.securetextfield.PantrixSecureTextField] is underneath, and takes the filled
 * text field's `style` and `colors`: the two filled fields are restyled together, and the two secure fields can stand
 * in for each other. It is built on a `TextFieldState`, and has an overload for a form's field: the text is read from
 * the state, where it is used or as it changes.
 *
 * @param state the text and the selection. Create it with `remember { TextFieldState() }`, or keep it in a view
 *   model: `rememberTextFieldState()` puts what is typed into the saved state, which Android holds after the app's
 *   process has gone and may write to its disk. A remembered state goes when the screen is made anew, as it is after
 *   the screen turns, and the field is empty again. Read what was typed from it: `state.text` where the text is used,
 *   or `snapshotFlow { state.text.toString() }` to follow it as it changes.
 * @param modifier the modifier of the whole field: its box and what is under it. `fillMaxWidth()` makes the box as
 *   wide as its parent.
 * @param enabled whether the field can be typed into. One that cannot takes no focus, is drawn without its fill in
 *   the disabled colours, has no button to show its text and says so.
 * @param readOnly whether the text can only be read: it can still be focused, and shown by the button.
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
 * @param trailingIcon what stands after the text, after the clear button and the button that shows the text.
 * @param showClearButton shows a button that empties the field, while the field can be typed into and is not empty.
 *   It leaves the caret in the field, and is no stop for Tab.
 * @param showRevealButton shows the button that shows the text and hides it again, while the field is enabled. Without
 *   it the text stays as [textObfuscationMode] draws it: for a text that is never to be shown, and for a caller that
 *   shows it another way.
 * @param maxLength the most characters the user can enter, counted as `String.length` counts them. An edit that
 *   would pass the limit is turned down whole. Text set in code is not cut, and the user can still make it shorter.
 *   It has to be positive.
 * @param showCharacterCount shows `count/maxLength` under the box while [maxLength] is set.
 * @param textObfuscationMode how the text is drawn while it is hidden. `TextObfuscationMode.System` does as Android
 *   does: the last character typed shows for a moment where the system's own setting says so. `Hidden` shows nothing,
 *   and `RevealLastTyped` the last character for a moment whatever the setting.
 * @param textObfuscationCharacter what is drawn in place of a hidden character.
 * @param keyboardOptions the keyboard's type, its capitals, its corrections and its action key. What these leave unset
 *   is a password's, the password keyboard and no corrections, so that naming an action does not bring back a keyboard
 *   that learns what is typed. `KeyboardType.NumberPassword` is a PIN's.
 * @param onKeyboardAction called for the keyboard's action key, for the action [keyboardOptions] names. A field that
 *   names none is given `ImeAction.Done` for it, since the default action never reaches a handler. Null keeps what
 *   Android does.
 * @param inputTransformation what is done to the text as the user types it. With [maxLength], it comes first and the
 *   limit applies to what it lets through.
 * @param contentType what the field holds, for Android's autofill to fill it in. Left out, the field holds
 *   `ContentType.Password`, as Foundation's secure field says for itself: `ContentType.NewPassword` is one that is
 *   being chosen.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this call's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay
 *   the theme's. A disabled field has no fill and is drawn in the theme's disabled text colour whatever is given.
 * @param contentDescription what a screen reader says for the field: its name where it has no [label]. A
 *   [placeholder] that says the same is then left to the eye.
 * @param interactionSource the field's interactions, hoisted: its focus, its hover and its presses. It keeps a source
 *   of its own when this is null.
 * @param tagKey the field's automation key: the field is `FilledSecureTextField_<tagKey>`, its clear button
 *   `FilledSecureTextFieldClear_<tagKey>` and the button that shows its text `FilledSecureTextFieldReveal_<tagKey>`.
 *   The field reports that it took the focus, that it was cleared and that its text was shown or hidden, and never
 *   its text.
 */
@PantrixComponent(
    name = "FilledSecureTextField",
    category = "inputs",
    description = "A text input for a password or a PIN whose label is inside a filled box: one line drawn as dots " +
        "that cannot be cut or copied, with a button that shows it and hides it again, supporting and error text, " +
        "icons, a character count and form binding.",
    keywords = ["password", "pin", "filled password field", "floating label", "show password"]
)
@PantrixExample(
    title = "A password, read when it is used",
    code = """
val password = remember { TextFieldState() }
PantrixFilledSecureTextField(
    state = password,
    modifier = Modifier.fillMaxWidth(),
    label = stringResource(R.string.password),
    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
    tagKey = "password"
)
PantrixButton(text = stringResource(R.string.sign_in), onClick = { onSignIn(password.text.toString()) })
"""
)
@PantrixExample(
    title = "Its text, to a view model as it is typed",
    code = """
val initial = remember(viewModel) { viewModel.uiState.value }
val password = remember { TextFieldState(initial.password) }
LaunchedEffect(password) {
    snapshotFlow { password.text.toString() }.collectLatest { viewModel.updatePassword(it) }
}
PantrixFilledSecureTextField(
    state = password,
    label = stringResource(R.string.password),
    tagKey = "password"
)
"""
)
@PantrixExample(
    title = "Its text, to a caller that keeps it as a String",
    code = """
var password by remember { mutableStateOf("") }
val state = remember { TextFieldState(password) }
LaunchedEffect(state) {
    snapshotFlow { state.text.toString() }.collect { password = it }
}
PantrixFilledSecureTextField(
    state = state,
    label = stringResource(R.string.password),
    tagKey = "password"
)
"""
)
@PantrixExample(
    title = "Bound to a form's field",
    code = """
val form = rememberFormState()
PantrixFilledSecureTextField(
    field = form.field("password", initial = "", Rules.notBlank(stringResource(R.string.password_required))),
    form = form,
    label = stringResource(R.string.password)
)
"""
)
@PantrixExample(
    title = "A PIN that is never shown",
    code = """
val pin = remember { TextFieldState() }
PantrixFilledSecureTextField(
    state = pin,
    label = stringResource(R.string.pin),
    showRevealButton = false,
    maxLength = 6,
    textObfuscationMode = TextObfuscationMode.Hidden,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
    tagKey = "pin"
)
"""
)
@Composable
public fun PantrixFilledSecureTextField(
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
    showRevealButton: Boolean = true,
    maxLength: Int? = null,
    showCharacterCount: Boolean = true,
    textObfuscationMode: TextObfuscationMode = TextObfuscationMode.System,
    textObfuscationCharacter: Char = '•',
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    inputTransformation: InputTransformation? = null,
    contentType: ContentType? = null,
    style: FilledTextFieldStyle? = null,
    colors: FilledTextFieldColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    tagKey: String? = null
) {
    FilledSecureCore(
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
        input = SecureInput(
            keyboardOptions = keyboardOptions.forAHandler(onKeyboardAction, TextFieldLineLimits.SingleLine),
            onKeyboardAction = onKeyboardAction,
            inputTransformation = rememberLimited(inputTransformation, maxLength),
            contentType = contentType,
            obfuscationMode = textObfuscationMode,
            obfuscationCharacter = textObfuscationCharacter,
            showRevealButton = showRevealButton
        ),
        style = style,
        colors = colors,
        tagKey = tagKey,
        interactionSource = interactionSource
    )
}

/**
 * A filled secure text field bound to a form's field: its text, its error and its name come from [field].
 *
 * The field's value and the text on screen stay in step both ways: typing changes the field, and a change made to the
 * field in code, such as a reset, replaces the text. When the focus leaves the field and its buttons, the field is
 * marked touched and checked, which is when an error first shows. While the field is in error its message takes the
 * place of [supportingText]. The field's id is the automation key, `FilledSecureTextField_<id>`, and the form can send
 * the focus here when it is submitted with this field in error.
 *
 * @param field the field the text field shows and changes.
 * @param modifier the modifier of the whole field.
 * @param form given, the keyboard's action key submits the form through the button registered with it. An action of
 *   `Next` or `Previous` moves the focus as it always does. A field that names no action gets `ImeAction.Done`, since
 *   the default action never reaches a handler. An [onKeyboardAction] of the caller's own takes the place of the
 *   submit.
 * @param enabled whether the field can be typed into.
 * @param readOnly whether the text can only be read.
 * @param label what the field is for, written inside the box: the field's name for a screen reader.
 * @param placeholder shown where the text goes while the field is empty and its label is out of the way.
 * @param supportingText help under the box, while the field has no error to show there.
 * @param leadingIcon what stands before the label and the text.
 * @param trailingIcon what stands after the text, after the clear button and the button that shows the text.
 * @param showClearButton shows a button that empties the field, while it can be typed into and is not empty.
 * @param showRevealButton shows the button that shows the text and hides it again, while the field is enabled.
 * @param maxLength the most characters the user can enter. It has to be positive.
 * @param showCharacterCount shows `count/maxLength` under the box while [maxLength] is set.
 * @param textObfuscationMode how the text is drawn while it is hidden.
 * @param textObfuscationCharacter what is drawn in place of a hidden character.
 * @param keyboardOptions the keyboard's type, its capitals, its corrections and its action key. What these leave unset
 *   is a password's.
 * @param onKeyboardAction called for the keyboard's action key, in place of the form's submit.
 * @param inputTransformation what is done to the text as the user types it.
 * @param contentType what the field holds, for Android's autofill to fill it in. Left out, it is
 *   `ContentType.Password`.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this call's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay
 *   the theme's. A disabled field has no fill and is drawn in the theme's disabled text colour whatever is given.
 * @param contentDescription what a screen reader says for the field where it has no [label].
 * @param interactionSource the field's interactions, hoisted. It keeps a source of its own when this is null.
 */
@Composable
public fun PantrixFilledSecureTextField(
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
    showRevealButton: Boolean = true,
    maxLength: Int? = null,
    showCharacterCount: Boolean = true,
    textObfuscationMode: TextObfuscationMode = TextObfuscationMode.System,
    textObfuscationCharacter: Char = '•',
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    inputTransformation: InputTransformation? = null,
    contentType: ContentType? = null,
    style: FilledTextFieldStyle? = null,
    colors: FilledTextFieldColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null
) {
    val sync = rememberFieldText(field)
    // A secure field holds one line, so in a form its action key always has the form to submit.
    val options = if (form != null) keyboardOptions.withAnActionToSubmit() else keyboardOptions
    FilledSecureCore(
        state = sync.state,
        // The button that shows the text is inside the field: the focus has not left while it is on that.
        modifier = modifier.focusRequester(field.focusRequester).onFocusChanged { sync.focusChanged(it.hasFocus) },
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
        input = SecureInput(
            keyboardOptions = options,
            onKeyboardAction = rememberFormAction(sync, form, options.imeAction, onKeyboardAction),
            inputTransformation = rememberLimited(inputTransformation, maxLength),
            contentType = contentType,
            obfuscationMode = textObfuscationMode,
            obfuscationCharacter = textObfuscationCharacter,
            showRevealButton = showRevealButton
        ),
        style = style,
        colors = colors,
        tagKey = field.id,
        interactionSource = interactionSource
    )
}

/**
 * The filled secure field as both overloads draw it: the secure text field's engine, with the filled text field's
 * decoration around its text.
 */
@Composable
private fun FilledSecureCore(
    state: TextFieldState,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    error: Boolean,
    parts: FieldParts,
    input: SecureInput,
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
        singleLine = true
    )
    SecureFieldEngine(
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

/** The name the field's tag and its events carry. */
private const val COMPONENT = "FilledSecureTextField"
