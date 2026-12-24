package com.pantrixui.android.components.inputs.securetextfield

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.editableText
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.elements.form.boundTo
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.inputs.common.forAHandler
import com.pantrixui.android.components.inputs.textfield.FieldButton
import com.pantrixui.android.components.inputs.textfield.FieldFrame
import com.pantrixui.android.components.inputs.textfield.FieldLook
import com.pantrixui.android.components.inputs.textfield.FieldParts
import com.pantrixui.android.components.inputs.textfield.FocusIsReported
import com.pantrixui.android.components.inputs.textfield.SelectionInTheCaretsColor
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldDecoration
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.inputs.textfield.caretBrush
import com.pantrixui.android.components.inputs.textfield.fieldSemantics
import com.pantrixui.android.components.inputs.textfield.fieldTextStyle
import com.pantrixui.android.components.inputs.textfield.orTheme
import com.pantrixui.android.components.inputs.textfield.rememberClear
import com.pantrixui.android.components.inputs.textfield.rememberFieldText
import com.pantrixui.android.components.inputs.textfield.rememberFormAction
import com.pantrixui.android.components.inputs.textfield.rememberLimited
import com.pantrixui.android.components.inputs.textfield.typed
import com.pantrixui.android.components.inputs.textfield.wholeInView
import com.pantrixui.android.components.inputs.textfield.wideAsATouchTarget
import com.pantrixui.android.components.inputs.textfield.withAnActionToSubmit
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.a11y.minTouchTarget
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * A text field for what is not to be read over a shoulder: a password, a PIN, a card's security code.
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
 * It is the label, the box and the supporting text of
 * [com.pantrixui.android.components.inputs.textfield.PantrixTextField] around Foundation's secure text field, and
 * takes that component's `style` and `colors`: a product that restyles its text fields restyles its password fields
 * with them. It is built on a `TextFieldState`, and has an overload for a form's field. Foundation's secure field has
 * none of a value and a callback: the text is read from the state, where it is used or as it changes, and a caller
 * that keeps it as a `String` is handed each change that way.
 *
 * @param state the text and the selection. Create it with `remember { TextFieldState() }`, or keep it in a view
 *   model: `rememberTextFieldState()` puts what is typed into the saved state, which Android holds after the app's
 *   process has gone and may write to its disk. A remembered state goes when the screen is made anew, as it is after
 *   the screen turns, and the field is empty again. Read what was typed from it: `state.text` where the text is used,
 *   or `snapshotFlow { state.text.toString() }` to follow it as it changes.
 * @param modifier the modifier of the whole field: its label, its box and what is under it. `fillMaxWidth()` makes
 *   the box as wide as its parent.
 * @param enabled whether the field can be typed into. One that cannot takes no focus, is drawn in the disabled
 *   colours, has no button to show its text and says so.
 * @param readOnly whether the text can only be read: it can still be focused, and shown by the button.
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
 *   role, and a screen reader is told.
 * @param leadingIcon what stands before the text, in the secondary text colour. A slot does not size what is put in
 *   it: `PantrixIcon(size = PantrixTheme.style(TextFieldStyle).iconSize.toDp())` is the style's size.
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
 *   Android does: `Next` moves the focus on, and `Done` closes the keyboard.
 * @param inputTransformation what is done to the text as the user types it. With [maxLength], it comes first and the
 *   limit applies to what it lets through.
 * @param contentType what the field holds, for Android's autofill to fill it in. Left out, the field holds
 *   `ContentType.Password`, as Foundation's secure field says for itself: `ContentType.NewPassword` is one that is
 *   being chosen.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this call's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay
 *   the theme's. A disabled field is drawn in the theme's disabled colours whatever is given.
 * @param contentDescription what a screen reader says for the field: its name where it has no [label]. A
 *   [placeholder] that says the same is then left to the eye.
 * @param interactionSource the field's interactions, hoisted: its focus, its hover and its presses. It keeps a source
 *   of its own when this is null.
 * @param tagKey the field's automation key: the field is `SecureTextField_<tagKey>`, its clear button
 *   `SecureTextFieldClear_<tagKey>` and the button that shows its text `SecureTextFieldReveal_<tagKey>`. The field
 *   reports that it took the focus, that it was cleared and that its text was shown or hidden, and never its text.
 */
@PantrixComponent(
    name = "SecureTextField",
    category = "inputs",
    description = "A text input for a password or a PIN: one line drawn as dots that cannot be cut or copied, with a " +
        "button that shows it and hides it again, a label, supporting and error text, icons, a character count and " +
        "form binding.",
    keywords = ["password", "pin", "secret", "password field", "hidden input", "show password"]
)
@PantrixExample(
    title = "A password, read when it is used",
    code = """
val password = remember { TextFieldState() }
PantrixSecureTextField(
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
PantrixSecureTextField(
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
PantrixSecureTextField(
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
PantrixSecureTextField(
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
PantrixSecureTextField(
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
public fun PantrixSecureTextField(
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
    style: TextFieldStyle? = null,
    colors: TextFieldColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    optional: Boolean = false,
    required: Boolean = false,
    tagKey: String? = null
) {
    SecureTextFieldCore(
        state = state,
        modifier = modifier,
        enabled = enabled,
        readOnly = readOnly,
        error = error,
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
 * A secure text field bound to a form's field: its text, its error and its name come from [field].
 *
 * The field's value and the text on screen stay in step both ways: typing changes the field, and a change made to the
 * field in code, such as a reset, replaces the text. When the focus leaves the field and its buttons, the field is
 * marked touched and checked, which is when an error first shows. While the field is in error its message takes the
 * place of [supportingText]. The field's id is the automation key, `SecureTextField_<id>`, and the form can send the
 * focus here when it is submitted with this field in error.
 *
 * @param field the field the text field shows and changes.
 * @param modifier the modifier of the whole field.
 * @param form given, the keyboard's action key submits the form through the button registered with it. An action of
 *   `Next` or `Previous` moves the focus as it always does. A field that names no action gets `ImeAction.Done`, since
 *   the default action never reaches a handler. An [onKeyboardAction] of the caller's own takes the place of the
 *   submit.
 * @param enabled whether the field can be typed into.
 * @param readOnly whether the text can only be read.
 * @param label what the field is for, written above the box: the field's name for a screen reader.
 * @param optional whether the field may stay empty: the theme's word for it, `Optional`, stands at the end of the
 *   [label], and a screen reader hears it after the label's words.
 * @param required whether the field has to be filled: the theme's word for it, `Required`, stands at the end of the
 *   [label] in the place of the word for one that may stay empty, and a screen reader hears it after the label's words.
 *   It says so and checks nothing: a form's rule holds the field to it.
 * @param placeholder shown in the box while it is empty.
 * @param supportingText help under the box, while the field has no error to show there.
 * @param leadingIcon what stands before the text.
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
 *   the theme's. A disabled field is drawn in the theme's disabled colours whatever is given.
 * @param contentDescription what a screen reader says for the field where it has no [label].
 * @param interactionSource the field's interactions, hoisted. It keeps a source of its own when this is null.
 */
@Composable
public fun PantrixSecureTextField(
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
    style: TextFieldStyle? = null,
    colors: TextFieldColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    optional: Boolean = false,
    required: Boolean = false
) {
    val sync = rememberFieldText(field)
    // A secure field holds one line, so in a form its action key always has the form to submit.
    val options = if (form != null) keyboardOptions.withAnActionToSubmit() else keyboardOptions
    SecureTextFieldCore(
        state = sync.state,
        // The button that shows the text is inside the field: the focus has not left while it is on that.
        modifier = modifier.boundTo(field).onFocusChanged { sync.focusChanged(it.hasFocus) },
        enabled = enabled,
        readOnly = readOnly,
        error = field.error != null,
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

/** The secure field as both overloads draw it: the secure engine, with the text field's decoration around its text. */
@Composable
private fun SecureTextFieldCore(
    state: TextFieldState,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    error: Boolean,
    parts: FieldParts,
    input: SecureInput,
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
 * A secure text field for a component to put its own decoration around: Foundation's secure text field, with the tag,
 * the touch target, the semantics and the events that every Pantrix text field has, and with the button that shows
 * its text.
 *
 * @param component the name the field's tag and its events carry.
 * @param textStyle the style the typed text is drawn in.
 * @param cursorColor the caret's colour, which the handles and the highlight of a selection take too.
 * @param errorColor the caret's colour while the field is in error.
 * @param decoration draws what stands around the text: `innerTextField` is the text, to be called once.
 */
@Composable
internal fun SecureFieldEngine(
    component: String,
    state: TextFieldState,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    error: Boolean,
    parts: FieldParts,
    input: SecureInput,
    textStyle: TextStyle,
    cursorColor: Color,
    errorColor: Color,
    tagKey: String?,
    interactionSource: MutableInteractionSource?,
    decoration: @Composable (frame: FieldFrame, innerTextField: @Composable () -> Unit) -> Unit
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val tag = rememberPantrixTestTag(component, tagKey = tagKey)
    val focusRequester = remember { FocusRequester() }
    val focused by source.collectIsFocusedAsState()
    val scrollState = rememberScrollState()
    // The message says what to put right, so it is what is announced. The general word stands in for an error with
    // no message.
    val announced = (parts.supportingText ?: PantrixTheme.strings.invalidInput).takeIf { error }
    val onClear = rememberClear(component, focusRequester, tag) { state.clearText() }
    val gate = remember { FocusGate() }
    val reveal = rememberReveal(component, tag, tagKey, gate, offered = input.showRevealButton && enabled)
    val mode = if (reveal.shown) TextObfuscationMode.Visible else input.obfuscationMode
    FocusIsReported(component, focused, tag)

    SelectionInTheCaretsColor(cursorColor) {
        BasicSecureTextField(
            state = state,
            modifier = modifier
                .pantrixTestTag(tag)
                .checkName(component, parts.contentDescription ?: parts.label.orEmpty())
                // The box is as tall as the touch target at the default density. This keeps the room when a density
                // makes the box shorter than it.
                .minTouchTarget(PantrixTheme.platform.minTouchTarget)
                .focusRequester(focusRequester)
                // The limit is told by the input transformation that keeps it.
                .fieldSemantics(announced, input.contentType, parts.contentDescription, maxLength = null)
                .saysDotsForAHiddenText(state, mode != TextObfuscationMode.Visible, input.obfuscationCharacter)
                .wholeInView(singleLine = true),
            enabled = enabled,
            readOnly = readOnly,
            inputTransformation = input.inputTransformation,
            textStyle = textStyle,
            keyboardOptions = input.keyboardOptions.forASecureField(),
            onKeyboardAction = rememberActionPastTheButton(input.onKeyboardAction, gate),
            interactionSource = source,
            cursorBrush = caretBrush(cursorColor, errorColor, error),
            decorator = { innerTextField ->
                // The text's length is read here and not in the field, so that a keystroke recomposes the
                // decoration only.
                decoration(FieldFrame(state.text.length, source, scrollState, onClear, reveal.button), innerTextField)
            },
            textObfuscationMode = mode,
            textObfuscationCharacter = input.obfuscationCharacter,
            scrollState = scrollState
        )
    }
}

/**
 * The keyboard's action with the field's own button out of its way.
 *
 * `Next` moves the focus to the next thing that can take it, and after a secure field that is the button that shows
 * its text, wherever a button can take the focus: with a keyboard, the action would stop on the button, and Enter
 * once more would show the password. The button is kept from the focus while the action moves it, so `Next` goes on
 * to the next field. Tab still stops at the button.
 *
 * @param action the caller's own handler, or null where Android's action is the whole of it.
 */
@Composable
private fun rememberActionPastTheButton(
    action: KeyboardActionHandler?,
    gate: FocusGate
): KeyboardActionHandler = remember(action, gate) {
    KeyboardActionHandler { performDefaultAction ->
        val pastTheButton = { gate.closedWhile(performDefaultAction) }
        if (action != null) action.onKeyboardAction(pastTheButton) else pastTheButton()
    }
}

/**
 * Says dots for the field's text, while it is [hidden], to whatever reads the screen for its user.
 *
 * Foundation's secure field hides its text where it is drawn and nowhere else: the text it gives accessibility
 * services is the one that was typed, marked as a password. Android's own password field gives them the dots, and so
 * does this one: a screen reader that does not honour the mark then reads no password out, and nothing else that
 * reads the tree is handed it. There is a dot for each `Char`, so that a place in the dots is the same place in the
 * text. What Android's autofill is given to fill the field in and to save it is another property, and is left as it
 * is.
 */
private fun Modifier.saysDotsForAHiddenText(
    state: TextFieldState,
    hidden: Boolean,
    dot: Char
): Modifier = semantics {
    if (hidden) editableText = AnnotatedString(dot.toString().repeat(state.text.length))
}

/**
 * Whether a secure field's text is shown, and the button that changes that.
 *
 * It is remembered and not saved: a text that was shown is hidden again when the field is made anew. A field that is
 * not [offered] the button has nothing to hide its text again with, so it does not go on showing it.
 *
 * @param tag the field's own tag, which the event of a press carries: whether the text was shown, and never the text.
 * @param gate what keeps the focus off the button when it is not meant for it.
 */
@Composable
private fun rememberReveal(
    component: String,
    tag: String?,
    tagKey: String?,
    gate: FocusGate,
    offered: Boolean
): Reveal {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    var revealed by remember { mutableStateOf(false) }
    LaunchedEffect(offered) { if (!offered) revealed = false }
    if (!offered) return Reveal(shown = false, button = null)
    val shown = revealed
    return Reveal(shown) { iconSize, iconPadding, tint ->
        RevealButton(component, iconSize, iconPadding, tint, tagKey, shown, gate) {
            revealed = !revealed
            val props = mapOf("revealed" to revealed.toString())
            analytics.track(PantrixUiEvent(component, action = "toggle", testTag = tag, screen = screen, props = props))
        }
    }
}

/**
 * The button that shows a secure field's text and hides it again: an eye, struck through while the text is shown,
 * with the touch target around it.
 *
 * It is a Tab stop wherever a button is one, since nothing else a keyboard can do shows the text, and it shows the
 * focus ring a button does. A press with a pointer does not give it the focus, and neither does the keyboard's own
 * action: see [staysOutOfTheWayOfTheFocus].
 *
 * @param component the name of the field the button is in: the button's tag is `<component>Reveal`.
 */
@Composable
private fun RevealButton(
    component: String,
    iconSize: Dp,
    iconPadding: Dp,
    tint: Color,
    tagKey: String?,
    shown: Boolean,
    gate: FocusGate,
    onToggle: () -> Unit
) {
    val strings = PantrixTheme.strings
    val platform = PantrixTheme.platform
    // The name says what a press does, so it changes with the text: no state is announced beside it.
    val description = if (shown) strings.hidePassword else strings.showPassword
    val tag = rememberPantrixTestTag("${component}Reveal", tagKey = tagKey)
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .pantrixTestTag(tag)
            .wideAsATouchTarget(platform.minTouchTarget)
            .size(iconSize + iconPadding)
            .focusRing(source, CircleShape, focusRingWhereItStands(), platform.focusRingWidth)
            .clip(CircleShape)
            .staysOutOfTheWayOfTheFocus(gate)
            .underAPointer(source, tint)
            .clickable(source, pantrixPressIndicationWithColor(tint), role = Role.Button, onClick = onToggle)
            // One leaf: the eye is a picture of what the button says, and a node of its own under it would give the
            // button a second node for its description.
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        // No description on the icon: the button has it, and saying it twice would read it twice.
        PantrixIcon(
            imageVector = if (shown) PantrixIcons.EyeOff else PantrixIcons.Eye,
            contentDescription = null,
            size = iconSize,
            tint = tint
        )
    }
}

/**
 * Keeps the button from the focus while [gate] is closed, and leaves the keyboard its Tab stop.
 *
 * In a window that is not in touch mode, as under a mouse, a pressed button takes the focus, which here would take the
 * caret out of the field for a press that only changes how the field's text is drawn. The press is heard on its way
 * down to the button, before the button hears it and asks for the focus, and the gate is closed while it lasts.
 *
 * The focus is only ever kept from the button, never given to it: whether a button can take the focus at all is
 * Android's to say, and a window in touch mode gives it none. A button made to take it there would be where the
 * keyboard's `Next` lands.
 */
internal fun Modifier.staysOutOfTheWayOfTheFocus(gate: FocusGate): Modifier = this
    .pointerInput(gate) {
        awaitEachGesture {
            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            gate.pressed = true
            waitForUpOrCancellation(PointerEventPass.Final)
            gate.pressed = false
        }
    }
    .focusProperties { if (gate.closed) canFocus = false }

/**
 * What keeps the focus off the button that shows the text, when the focus is not meant for it. It is read when the
 * button is asked whether it can take the focus, and by nothing that is drawn.
 */
internal class FocusGate {
    /** A pointer is down on the button. */
    var pressed: Boolean = false

    /** The keyboard's action is moving the focus on from the field. */
    private var passing: Boolean = false

    /** Whether the button is kept from the focus now. */
    val closed: Boolean get() = pressed || passing

    /** Runs [move] with the gate closed: what moves the focus then goes past the button. */
    fun closedWhile(move: () -> Unit) {
        passing = true
        try {
            move()
        } finally {
            passing = false
        }
    }
}

/**
 * Whether a secure field's text is shown, and the button that changes that for the box's end.
 *
 * @property button The button, or null in a field that has none.
 */
private class Reveal(
    val shown: Boolean,
    val button: FieldButton?
)

/** How a secure field takes its text and hides it: its keyboard, what is done to the text on its way in, its dots. */
@Immutable
internal class SecureInput(
    val keyboardOptions: KeyboardOptions,
    val onKeyboardAction: KeyboardActionHandler?,
    val inputTransformation: InputTransformation?,
    val contentType: ContentType?,
    val obfuscationMode: TextObfuscationMode,
    val obfuscationCharacter: Char,
    val showRevealButton: Boolean
)

/**
 * These options over a password's: what they leave unset is the keyboard of a secure field.
 *
 * Foundation takes a caller's options whole, so a caller who names an action and nothing else gets the keyboard of
 * any text field, corrections and all, under a field that is drawn as dots.
 */
internal fun KeyboardOptions.forASecureField(): KeyboardOptions = SECURE_KEYBOARD.merge(this)

/**
 * The keyboard of a secure field, where its caller says nothing else: the password keyboard, which keeps no record of
 * what is typed, and no corrections. Foundation has the same options and keeps them to itself.
 */
private val SECURE_KEYBOARD = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Password)

/** The name the field's tag and its events carry. */
private const val COMPONENT = "SecureTextField"
