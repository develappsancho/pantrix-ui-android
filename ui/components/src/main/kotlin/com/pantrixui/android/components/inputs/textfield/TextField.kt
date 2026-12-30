package com.pantrixui.android.components.inputs.textfield

import android.annotation.SuppressLint
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.input.then
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.maxTextLength
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.common.InkOnAFill
import com.pantrixui.android.components.common.LocalInkOnAFill
import com.pantrixui.android.components.common.edge
import com.pantrixui.android.components.common.underAPointer
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.elements.form.boundTo
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.SizedText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.components.inputs.common.forAHandler
import com.pantrixui.android.components.inputs.common.forActions
import com.pantrixui.android.foundation.a11y.minTouchTarget
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.primitives.pantrixPressIndicationWithColor
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.style.toShape
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * A text field: one line of text or several that the user types, under a label, with help or an error's message below
 * it, icons at either end, a button that clears it and a count of its characters.
 *
 * It is built on a `TextFieldState` and not on a value and a callback. The state holds the text, the selection and
 * what the keyboard is still composing together, so the keyboard is never handed a text that has moved on: that is
 * what loses characters and makes the caret jump with some input methods. Code that keeps its text as a `String`
 * has an overload that takes a `value` and an `onValueChange`, and a form's field has one of its own.
 *
 * The label sits above the box and stays there. A label that never moves never covers the placeholder and stays
 * readable while the user types. The whole field is one target: a press on the label puts the caret in the box.
 *
 * The border is what shows the focus, in the primary role's colour and thicker, however the focus came: a press shows
 * it as much as Tab does. No ring is drawn around the box as well, which would read as a second border. Under a modal
 * the field keeps the focus, to have it again when the modal closes, and is drawn at rest and without its caret: the
 * modal is where the user is until then.
 *
 * Each paragraph takes its reading direction from its own first letter, so an e-mail address typed into an Arabic form
 * reads `ada@` and not `@ada`. The text is aligned with the layout, so it stays on the label's side whatever script
 * it is in.
 *
 * @param state the text and the selection. Create it with `rememberTextFieldState()`, and read what was typed from
 *   it: `state.text` where the text is used, or `snapshotFlow { state.text.toString() }` to follow it as it changes.
 * @param modifier the modifier of the whole field: its label, its box and what is under it. `fillMaxWidth()` makes
 *   the box as wide as its parent. A height is the whole field's as well: the box fills what the label and the
 *   supporting text leave of it, with one line in its middle and several from its top, and a text too long for the
 *   box scrolls in it.
 * @param enabled whether the field can be typed into. One that cannot takes no focus, is drawn in the disabled
 *   colours and says so.
 * @param readOnly whether the text can only be read: it can still be focused, selected and copied.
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
 * @param trailingIcon what stands after the text, and after the clear button.
 * @param showClearButton shows a button that empties the field, while the field can be typed into and is not empty.
 *   It leaves the caret in the field. It is no stop for Tab, since a stop after every field doubles the presses
 *   through a form, and a screen reader still reaches it as a button.
 * @param maxLength the most characters the user can enter, counted as `String.length` counts them, so that an emoji
 *   can count as two. An edit that would pass the limit is turned down whole: typing stops at the limit, and a paste
 *   that does not fit is not put in. Text set in code is not cut, and the user can still make it shorter. It has to
 *   be positive.
 * @param showCharacterCount shows `count/maxLength` under the box while [maxLength] is set.
 * @param lineLimits one line, or `TextFieldLineLimits.MultiLine`, in which the box grows with its text and Enter
 *   starts a new line. Past its most lines the text scrolls, and a thin bar at the box's end shows how far. Its icons
 *   and its clear button stand at its first line. Tab moves the focus on from either: a field of several lines does
 *   not type a tab, which would leave a keyboard no way forward out of it.
 * @param keyboardOptions the keyboard's type, its capitals, its corrections and its action key. A field of numbers
 *   takes `numberKeyboardOptions(imeAction)`. A field of several lines that names an action loses the key for a new
 *   line, since Android's keyboard shows the action in its place: such a field leaves the action unset, or is a
 *   `PantrixTextArea`.
 * @param onKeyboardAction called for the keyboard's action key: the key a software keyboard shows for the action
 *   [keyboardOptions] names, and Enter on a hardware keyboard in a field of one line. A field of one line that names
 *   no action is given `ImeAction.Done` for it, since the default one never reaches a handler; a field of several
 *   lines calls it only for an action it names. Null keeps what Android does: `Next` moves the focus on, and `Done`
 *   closes the keyboard.
 * @param inputTransformation what is done to the text as the user types it. With [maxLength], it comes first and the
 *   limit applies to what it lets through.
 * @param outputTransformation how the text is shown, without changing it: a phone number's spaces.
 * @param contentType what the field holds, for Android's autofill to fill it in: `ContentType.EmailAddress` and the
 *   like.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this call's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay
 *   the theme's. A disabled field is drawn in the theme's disabled colours whatever is given.
 * @param contentDescription what a screen reader says for the field: its name where it has no [label], as a search
 *   field has none. A [placeholder] that says the same is then left to the eye, so that the field is not named
 *   twice while it is empty.
 * @param interactionSource the field's interactions, hoisted: its focus, its hover and its presses. It keeps a source
 *   of its own when this is null.
 * @param prefix words that stand before the text in the box, in the placeholder's colour, as a site's address before
 *   a name: `pantrix.app/w/`. They are not part of the text, the user does not type them, and a screen reader hears
 *   them with it. A field of one line takes them; the text and its placeholder stand between them.
 * @param suffix words that stand after the text in the box, in the placeholder's colour, as a unit after a number:
 *   `events`. They are not part of the text, as [prefix] is not.
 * @param tagKey the field's automation key: the field is `TextField_<tagKey>`, and its clear button
 *   `TextFieldClear_<tagKey>`. The field reports that it took the focus and that it was cleared, and never its text.
 */
@PantrixComponent(
    name = "TextField",
    category = "inputs",
    description = "A text input on a TextFieldState, of one line or several, with a label, a placeholder, supporting " +
        "and error text, icons, a clear button, a character count and form binding.",
    keywords = ["input", "edit text", "text box", "form field", "entry", "outlined input"]
)
@PantrixExample(
    title = "An e-mail address",
    code = """
val email = rememberTextFieldState()
PantrixTextField(
    state = email,
    label = stringResource(R.string.email),
    showClearButton = true,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
    contentType = ContentType.EmailAddress,
    tagKey = "email"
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
PantrixTextField(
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
val name = form.field("name", initial = "", Rules.notBlank(stringResource(R.string.name_required)))
PantrixTextField(
    field = name,
    form = form,
    label = stringResource(R.string.name),
    maxLength = 40
)
"""
)
@PantrixExample(
    title = "Held as a String",
    code = """
var city by remember { mutableStateOf("") }
PantrixTextField(
    value = city,
    onValueChange = { city = it },
    label = stringResource(R.string.city),
    showClearButton = true,
    tagKey = "city"
)
"""
)
@PantrixExample(
    title = "A search field, with no label",
    code = """
val query = rememberTextFieldState()
PantrixTextField(
    state = query,
    placeholder = stringResource(R.string.search_orders),
    leadingIcon = {
        PantrixIcon(
            imageVector = PantrixIcons.Search,
            contentDescription = null,
            size = PantrixTheme.style(TextFieldStyle).iconSize.toDp()
        )
    },
    showClearButton = true,
    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
    onKeyboardAction = { onSearch(query.text.toString()) },
    contentDescription = stringResource(R.string.search_orders),
    tagKey = "search"
)
"""
)
@PantrixExample(
    title = "In colours of its own",
    code = """
val success = PantrixTheme.colors.success
val coupon = rememberTextFieldState()
PantrixTextField(
    state = coupon,
    label = stringResource(R.string.coupon),
    colors = TextFieldColors(border = success.color, focusedBorder = success.color, cursor = success.color),
    tagKey = "coupon"
)
"""
)
@Composable
public fun PantrixTextField(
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
    style: TextFieldStyle? = null,
    colors: TextFieldColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    optional: Boolean = false,
    prefix: String? = null,
    suffix: String? = null,
    required: Boolean = false,
    tagKey: String? = null
) {
    val limited = rememberLimited(inputTransformation, maxLength)
    TextFieldCore(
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
            contentDescription = contentDescription,
            prefix = prefix,
            suffix = suffix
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
 * A text field whose text is a `String` its caller holds: [value] is what it shows, and [onValueChange] is asked for
 * every change the user makes.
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
 * `TextFieldState` overload's `outputTransformation`, and a password is `PantrixSecureTextField`'s. It takes no input
 * transformation: [onValueChange] is where a change is turned down or put right.
 *
 * @param value the text the field shows.
 * @param onValueChange asked for each change the user makes, with the whole new text, and by the clear button with
 *   an empty one.
 * @param modifier the modifier of the whole field: its label, its box and what is under it.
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
 *   role, and a screen reader is told.
 * @param leadingIcon what stands before the text. A slot does not size what is put in it.
 * @param trailingIcon what stands after the text, and after the clear button.
 * @param showClearButton shows a button that asks for an empty text, while the field can be typed into and is not
 *   empty. It leaves the caret in the field, and is no stop for Tab.
 * @param maxLength the most characters the user can enter, counted as `String.length` counts them. An edit that
 *   would pass the limit is turned down whole, before [onValueChange] is asked. A [value] over the limit is shown as
 *   it is, and the user can still make it shorter. It has to be positive.
 * @param showCharacterCount shows `count/maxLength` under the box while [maxLength] is set.
 * @param singleLine whether the field holds one line, which scrolls sideways. It does unless told otherwise, as the
 *   `TextFieldState` overload does, where Foundation's own text field starts with several. A line break in [value]
 *   is then shown as a space, as that overload shows it, and [value] keeps it.
 * @param minLines the least lines the box is tall, in a field of several.
 * @param maxLines the most lines the box grows to before its text scrolls, in a field of several.
 * @param keyboardOptions the keyboard's type, its capitals, its corrections and its action key.
 * @param keyboardActions what the keyboard's action key does, for the action [keyboardOptions] names. Without one
 *   for that action Android does what it does: `Next` moves the focus on, and `Done` closes the keyboard.
 * @param contentType what the field holds, for Android's autofill to fill it in: `ContentType.Password` and the like.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets change.
 * @param colors this call's own colours, in place of the theme's roles: the ones it sets are used, and the rest stay
 *   the theme's. A disabled field is drawn in the theme's disabled colours whatever is given.
 * @param contentDescription what a screen reader says for the field: its name where it has no [label]. A
 *   [placeholder] that says the same is then left to the eye.
 * @param interactionSource the field's interactions, hoisted: its focus, its hover and its presses. It keeps a source
 *   of its own when this is null.
 * @param prefix words that stand before the text in the box, in the placeholder's colour, as a site's address before
 *   a name: `pantrix.app/w/`. They are not part of the text, the user does not type them, and a screen reader hears
 *   them with it. A field of one line takes them; the text and its placeholder stand between them.
 * @param suffix words that stand after the text in the box, in the placeholder's colour, as a unit after a number:
 *   `events`. They are not part of the text, as [prefix] is not.
 * @param tagKey the field's automation key: the field is `TextField_<tagKey>`, and its clear button
 *   `TextFieldClear_<tagKey>`. The field reports that it took the focus and that it was cleared, and never its text.
 */
@Composable
public fun PantrixTextField(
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
    style: TextFieldStyle? = null,
    colors: TextFieldColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    optional: Boolean = false,
    prefix: String? = null,
    suffix: String? = null,
    required: Boolean = false,
    tagKey: String? = null
) {
    require(maxLength == null || maxLength > 0) { "maxLength must be positive, was $maxLength" }
    ValueFieldCore(
        value = value,
        onValueChange = onValueChange,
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
            contentDescription = contentDescription,
            prefix = prefix,
            suffix = suffix
        ),
        input = ValueInput(
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            contentType = contentType,
            maxLength = maxLength
        ),
        style = style,
        colors = colors,
        tagKey = tagKey,
        interactionSource = interactionSource
    )
}

/**
 * A text field bound to a form's field: its text, its error and its name come from [field].
 *
 * The field's value and the text on screen stay in step both ways: typing changes the field, and a change made to the
 * field in code, such as a reset, replaces the text. When the focus leaves, the field is marked touched and checked,
 * which is when an error first shows. While the field is in error its message takes the place of [supportingText],
 * rather than standing beside it. The field's id is the automation key, `TextField_<id>`, and the form can send the
 * focus here when it is submitted with this field in error.
 *
 * It is an overload of its own and not a parameter of the state's form, so that a state and a field cannot both be
 * given.
 *
 * @param field the field the text field shows and changes.
 * @param modifier the modifier of the whole field.
 * @param form given, the keyboard's action key submits the form through the button registered with it: the form is
 *   checked, and then submitted or the focus sent to its first field in error. An action of `Next` or `Previous`
 *   moves the focus as it always does. A field of one line that names no action gets `ImeAction.Done`, since the
 *   default action never reaches a handler and Enter would submit nothing. A field of several lines is left alone:
 *   there Enter starts a new line. An [onKeyboardAction] of the caller's own takes the place of the submit.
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
 *   the theme's. A disabled field is drawn in the theme's disabled colours whatever is given.
 * @param contentDescription what a screen reader says for the field where it has no [label].
 * @param interactionSource the field's interactions, hoisted. It keeps a source of its own when this is null.
 * @param prefix words that stand before the text in the box: `pantrix.app/w/`. They are not part of the text.
 * @param suffix words that stand after the text in the box: `events`. They are not part of the text.
 */
@Composable
public fun PantrixTextField(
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
    style: TextFieldStyle? = null,
    colors: TextFieldColors? = null,
    contentDescription: String? = null,
    interactionSource: MutableInteractionSource? = null,
    optional: Boolean = false,
    prefix: String? = null,
    suffix: String? = null,
    required: Boolean = false
) {
    val limited = rememberLimited(inputTransformation, maxLength)
    val sync = rememberFieldText(field)
    val submits = form != null && lineLimits == TextFieldLineLimits.SingleLine
    val options = if (submits) keyboardOptions.withAnActionToSubmit() else keyboardOptions
    val action = rememberFormAction(sync, form.takeIf { submits }, options.imeAction, onKeyboardAction)
    TextFieldCore(
        state = sync.state,
        modifier = modifier.boundTo(field).onFocusChanged { sync.focusChanged(it.isFocused) },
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
            contentDescription = contentDescription,
            prefix = prefix,
            suffix = suffix
        ),
        input = FieldInput(lineLimits, options, action, limited, outputTransformation, contentType),
        style = style,
        colors = colors,
        tagKey = field.id,
        interactionSource = interactionSource
    )
}

/**
 * The field on a state, as two of the overloads draw it: the engine, with this component's decoration around its text.
 */
@Composable
private fun TextFieldCore(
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
 * A text field on a `TextFieldState` for a component to put its own decoration around: Foundation's text field, with
 * the tag, the touch target, the Tab rule, the semantics and the events that every Pantrix text field has.
 *
 * @param component the name the field's tag and its events carry.
 * @param textStyle the style the typed text is drawn in.
 * @param cursorColor the caret's colour, which the handles and the highlight of a selection take too.
 * @param errorColor the caret's colour while the field is in error.
 * @param decoration draws what stands around the text: `innerTextField` is the text, to be called once.
 */
@Composable
internal fun StateFieldEngine(
    component: String,
    state: TextFieldState,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    error: Boolean,
    parts: FieldParts,
    input: FieldInput,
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
    val focusManager = LocalFocusManager.current
    val focused by source.collectIsFocusedAsState()
    val scrollState = rememberScrollState()
    val singleLine = input.lineLimits == TextFieldLineLimits.SingleLine
    // The message says what to put right, so it is what is announced. The general word stands in for an error with
    // no message.
    val announced = (parts.errorSaid ?: parts.supportingText ?: PantrixTheme.strings.invalidInput).takeIf { error }
    // The name of a field of several lines is inside it (see NamedInside).
    val nameOnTheField = parts.contentDescription.takeIf { singleLine }
    val onClear = rememberClear(component, focusRequester, tag) { state.clearText() }
    FocusIsReported(component, focused, tag)

    SelectionInTheCaretsColor(cursorColor) {
        BasicTextField(
            state = state,
            modifier = modifier
                .pantrixTestTag(tag)
                .checkName(component, parts.contentDescription ?: parts.label.orEmpty())
                // The box is as tall as the touch target at the default density. This keeps the room when a density
                // makes the box shorter than it.
                .minTouchTarget(PantrixTheme.platform.minTouchTarget)
                .focusRequester(focusRequester)
                .tabMovesTheFocusOn(focusManager, singleLine)
                // The limit is told by the input transformation that keeps it.
                .fieldSemantics(announced, input.contentType, nameOnTheField, maxLength = null)
                .wholeInView(singleLine),
            enabled = enabled,
            readOnly = readOnly,
            inputTransformation = input.inputTransformation,
            textStyle = textStyle,
            keyboardOptions = input.keyboardOptions,
            onKeyboardAction = input.onKeyboardAction,
            lineLimits = input.lineLimits,
            interactionSource = source,
            cursorBrush = caretBrush(cursorColor, errorColor, error),
            outputTransformation = input.outputTransformation,
            scrollState = scrollState,
            decorator = { innerTextField ->
                // The text's length is read here and not in the field, so that a keystroke recomposes the
                // decoration only.
                NamedInside(parts.contentDescription.takeUnless { singleLine }) {
                    decoration(FieldFrame(state.text.length, source, scrollState, onClear), innerTextField)
                }
            }
        )
    }
}

/**
 * The field of a value and a callback: the engine of that kind, with the same decoration around its text as
 * [TextFieldCore] puts around its own, so that the two are drawn and measured alike.
 */
@Composable
private fun ValueFieldCore(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    error: Boolean,
    parts: FieldParts,
    input: ValueInput,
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
        singleLine = input.singleLine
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
 * A text field of a value and a callback for a component to put its own decoration around: Foundation's text field
 * of that kind, with what [StateFieldEngine] gives the field on a state. It keeps the limit itself, before the
 * caller is asked.
 *
 * @param component the name the field's tag and its events carry.
 * @param textStyle the style the typed text is drawn in.
 * @param cursorColor the caret's colour, which the handles and the highlight of a selection take too.
 * @param errorColor the caret's colour while the field is in error.
 * @param decoration draws what stands around the text: `innerTextField` is the text, to be called once.
 */
@Suppress("DEPRECATION") // Compose deprecates the text field of a value that the String overloads stand on.
@Composable
internal fun ValueFieldEngine(
    component: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    readOnly: Boolean,
    error: Boolean,
    parts: FieldParts,
    input: ValueInput,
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
    val focusManager = LocalFocusManager.current
    val focused by source.collectIsFocusedAsState()
    val singleLine = input.singleLine
    val announced = (parts.errorSaid ?: parts.supportingText ?: PantrixTheme.strings.invalidInput).takeIf { error }
    // The name of a field of several lines is inside it (see NamedInside).
    val nameOnTheField = parts.contentDescription.takeIf { singleLine }
    val onClear = rememberClear(component, focusRequester, tag) { onValueChange("") }
    val limit = input.maxLength
    FocusIsReported(component, focused, tag)

    SelectionInTheCaretsColor(cursorColor) {
        BasicTextField(
            value = value,
            // An edit that passes the limit is not asked for, and the field goes on showing the text it has.
            onValueChange = { text ->
                if (limit == null || !passesTheLimit(text.length, value.length, limit)) onValueChange(text)
            },
            modifier = modifier
                .pantrixTestTag(tag)
                .checkName(component, parts.contentDescription ?: parts.label.orEmpty())
                .minTouchTarget(PantrixTheme.platform.minTouchTarget)
                .focusRequester(focusRequester)
                .tabMovesTheFocusOn(focusManager, singleLine)
                .fieldSemantics(announced, input.contentType, nameOnTheField, limit)
                .wholeInView(singleLine),
            enabled = enabled,
            readOnly = readOnly,
            textStyle = textStyle,
            keyboardOptions = input.keyboardOptions.forActions(input.keyboardActions, singleLine),
            keyboardActions = input.keyboardActions,
            singleLine = singleLine,
            maxLines = input.maxLines,
            minLines = input.minLines,
            visualTransformation = if (singleLine) OnOneLine else VisualTransformation.None,
            interactionSource = source,
            cursorBrush = caretBrush(cursorColor, errorColor, error),
            decorationBox = { innerTextField ->
                NamedInside(parts.contentDescription.takeUnless { singleLine }) {
                    // This text field does not tell how far its text is scrolled.
                    decoration(FieldFrame(value.length, source, scrollState = null, onClear), innerTextField)
                }
            }
        )
    }
}

/**
 * A field's [content] with its [name] inside it, as its label is, and merged into it: what a field of several lines is
 * called where it has no label. On the field itself the name would cost TalkBack its steps by the line and by the page
 * (AndroidComposeViewAccessibilityDelegateCompat, "We only traverse the text when contentDescription is not set"). Null
 * leaves the content as it is.
 */
@Composable
private fun NamedInside(
    name: String?,
    content: @Composable () -> Unit
) {
    if (name == null) {
        content()
    } else {
        Box(propagateMinConstraints = true) {
            content()
            Box(Modifier.matchParentSize().semantics { contentDescription = name })
        }
    }
}

/**
 * Shows the text of a field of a value on one line as the field on a state shows the same text: a line break is a
 * space. Foundation's text field of a value lays what follows a break out as a second line, which a box of one line
 * cuts off. Each character is replaced by one, so every offset of the text still holds.
 */
@Suppress("DEPRECATION") // Compose deprecates the text field of a value that the String overloads stand on.
private object OnOneLine : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText =
        TransformedText(AnnotatedString(text.text.onOneLine()), OffsetMapping.Identity)
}

/**
 * This text as a field of one line shows it: a line feed is a space and a carriage return takes no room, which is
 * what Foundation's text field on a state makes of them. The text is as long as it was.
 */
internal fun String.onOneLine(): String = replace(LINE_FEED, ' ').replace(CARRIAGE_RETURN, NO_ROOM)

/**
 * Draws [content] with the handles and the highlight of a selection in [color], the caret's: a field with a caret of
 * its own colour is then not selected in the theme's. A caret in the theme's colour leaves the selection as it is
 * around the field.
 */
@Composable
internal fun SelectionInTheCaretsColor(
    color: Color,
    content: @Composable () -> Unit
) {
    val around = LocalTextSelectionColors.current
    val themes = PantrixTheme.colors.primary.color
    val selection = remember(color, themes, around) {
        if (color == themes) {
            around
        } else {
            TextSelectionColors(handleColor = color, backgroundColor = color.copy(alpha = around.backgroundColor.alpha))
        }
    }
    CompositionLocalProvider(LocalTextSelectionColors provides selection, content = content)
}

/**
 * What stands around the text: the label above the box, the box with its slots, and the supporting text and the
 * count below it, one under another and all as wide as the box.
 *
 * A column is as wide as its widest child, so a long message would widen the field. Here the box says how wide the
 * field is, by its text, its least width or the caller's modifier, and the label and the supporting text wrap inside
 * that width.
 *
 * A field that is given a height keeps all three within it: the box fills what the label and the supporting text
 * leave of the height, and a text too long for that scrolls inside the box.
 *
 * It is the decoration of every field that is drawn as [PantrixTextField] is, whatever text field is underneath, and
 * of what is drawn as a field and holds no text field at all: a select's box.
 *
 * @param component the name of the field the decoration is around: its clear button's tag carries it.
 * @param boxModifier applied to the box alone, before its fill and its border: for a field that has to know where
 *   its box stands, as one that hangs a list from it does.
 */
@SuppressLint("ModifierParameter") // The box's own: the label and the help around the box take none of it.
@Composable
internal fun TextFieldDecoration(
    component: String,
    look: FieldLook,
    parts: FieldParts,
    frame: FieldFrame,
    tagKey: String?,
    boxModifier: Modifier = Modifier,
    innerTextField: @Composable () -> Unit
) {
    val style = look.style
    val gap = PantrixTheme.spacing.xs
    val atStart = style.labelPlacement == FieldLabelPlacement.Start && parts.label != null
    val labelGap = style.labelGap.takeOrElse { if (atStart) PantrixTheme.spacing.lg else gap }
    val labelWidth = style.labelWidth.takeOrElse { LABEL_COLUMN_WIDTH }
    val countAtLabel = style.countPlacement == FieldCountPlacement.Label && parts.label != null
    val count: (@Composable () -> Unit)? = parts.counterLimit?.takeIf { countAtLabel }?.let { limit ->
        { FieldCount(frame.length, limit, look.enabled, parts.overLimitInWords, look.colors) }
    }
    val below = parts.counterLimit.takeUnless { countAtLabel }
    Layout(
        content = {
            parts.label?.let { text ->
                val word = when {
                    parts.required -> PantrixTheme.strings.required
                    parts.optional -> PantrixTheme.strings.optional
                    else -> null
                }
                FieldLabel(text, look, word, count, column = atStart)
            }
            FieldBox(component, look, parts, frame, tagKey, boxModifier, innerTextField)
            if (parts.supportingText != null || below != null) {
                SupportingRow(
                    text = parts.supportingText,
                    enabled = look.enabled,
                    error = look.error,
                    length = frame.length,
                    limit = below,
                    color = look.colors.supportingText,
                    errorColor = look.colors.error,
                    modifier = Modifier.layoutId(SUPPORTING_SLOT),
                    inWords = parts.overLimitInWords,
                    type = style.supporting(),
                    errorType = style.erring()
                )
            }
        },
        modifier = Modifier.checkContrast(component) { outlinedFieldPairs(look, parts) }
    ) { measurables, constraints ->
        val label = measurables.firstOrNull { it.layoutId == LABEL_SLOT }
        val laid = DecorationParts(
            label = label,
            box = measurables.first { it.layoutId == BOX_SLOT },
            supporting = measurables.firstOrNull { it.layoutId == SUPPORTING_SLOT }
        )
        if (atStart && label != null) {
            layBeside(laid, constraints, style, gap.roundToPx(), labelGap.roundToPx(), labelWidth.roundToPx())
        } else {
            layOver(laid, constraints, style, gap.roundToPx(), labelGap.roundToPx())
        }
    }
}

/**
 * The label: in the error's colour while the field is in error, so that the eye finds which field it is, in the type
 * of the field's style. A field that has to be filled, or may stay empty, writes the theme's [word] for it at the
 * label's end, in the supporting text's colour, which a screen reader hears after the label, and a [count] stands after
 * it. In a [column] at the box's start, the word and the count stand under the label.
 */
@Composable
private fun FieldLabel(
    text: String,
    look: FieldLook,
    word: String?,
    count: (@Composable () -> Unit)?,
    column: Boolean
) {
    // Unset, the label's own colour leaves it to what a text is drawn in where the field stands. The label is outside
    // the box, so a disabled one is a disabled text on that ground, and not content on the box's disabled fill.
    val color = when {
        !look.enabled -> PantrixTheme.colors.textDisabled
        look.error -> look.colors.errorLabel
        else -> look.colors.label
    }
    val name: @Composable (Modifier) -> Unit = { modifier ->
        PantrixText(
            text = text,
            modifier = modifier,
            style = look.style.labelled(),
            color = color,
            role = TextRole.Label
        )
    }
    val said: @Composable () -> Unit = {
        PantrixText(
            text = word.orEmpty(),
            style = PantrixTheme.typography.caption,
            color = if (look.enabled) look.colors.supportingText else PantrixTheme.colors.textDisabled
        )
    }
    when {
        column -> Column(
            modifier = Modifier.layoutId(LABEL_SLOT),
            verticalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)
        ) {
            name(Modifier)
            if (word != null) said()
            count?.invoke()
        }

        word == null && count == null -> name(Modifier.layoutId(LABEL_SLOT))

        else -> Row(
            modifier = Modifier.layoutId(LABEL_SLOT),
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalAlignment = Alignment.Bottom
        ) {
            name(Modifier.weight(1f))
            if (word != null) said()
            count?.invoke()
        }
    }
}

/**
 * The box: its fill, its border, an icon's slot at either end and the text between them. It is what a pointer is over:
 * the label and the supporting text are not.
 *
 * At the box's end stand the clear button, while there is something to clear, then the button the field's engine
 * hands it, and then the caller's trailing icon.
 */
@Composable
private fun FieldBox(
    component: String,
    look: FieldLook,
    parts: FieldParts,
    frame: FieldFrame,
    tagKey: String?,
    modifier: Modifier,
    innerTextField: @Composable () -> Unit
) {
    val colors = PantrixTheme.colors
    val style = look.style
    val length = frame.length
    val interactionSource = frame.interactionSource
    val shape = style.shape.forLines(look.singleLine).toShape()
    val tint = if (look.enabled) look.colors.icon else colors.disabledContent
    val ink = inkOnAFieldsFill(look.colors.container, look.colors.text)
    val slot = style.iconSize.toDp() + style.iconPadding * 2
    val clears = parts.showClearButton && look.editable && length > 0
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
            .hoverable(interactionSource, enabled = look.enabled)
            .background(if (look.enabled) look.colors.container else colors.disabledContainer, shape)
            .edge(fieldBorder(look, interactionSource), shape),
        minWidth = style.minWidth,
        minHeight = style.height,
        textGrows = look.fit == null,
        alignTextTop = !look.singleLine,
        slotsAtTop = !look.singleLine,
        leading = parts.leadingIcon?.let { icon -> { IconSlot(slot, tint, ink, icon) } },
        text = {
            val placeholder = parts.placeholder.takeIf { length == 0 }
            val named = parts.placeholder == parts.contentDescription
            val said = parts.placeholderSaid
            val scrolled = frame.scrollState.takeIf { !look.singleLine }
            val afterSlot = parts.leadingIcon != null
            val affixes = Affixes(parts.prefix, parts.suffix)
                .takeIf { look.singleLine && (it.prefix != null || it.suffix != null) }
            FieldText(look, placeholder, named, said, afterSlot, trailing != null, scrolled, affixes, innerTextField)
        },
        trailing = trailing
    )
}

/**
 * The text and, while there is none, the placeholder in its place, inside the box's padding. Beside a slot the
 * padding is what the slot's own leaves of it, so the text starts where the style says from the box's edge. Beside
 * a text of several lines stands the bar that shows how far it is scrolled, in the padding after it.
 *
 * @param placeholderIsTheName whether the placeholder says what the field's content description already does. It is
 *   then left to the eye, so that a screen reader does not say the field's name twice while the field is empty.
 * @param placeholderSaid what a screen reader is told in the placeholder's place, where it is no words to read out.
 * @param scrollState how far a text of several lines is scrolled, for its bar; null for one line, and where the text
 *   field underneath does not tell.
 */
@Composable
private fun FieldText(
    look: FieldLook,
    placeholder: String?,
    placeholderIsTheName: Boolean,
    placeholderSaid: String?,
    afterSlot: Boolean,
    beforeSlot: Boolean,
    scrollState: ScrollState?,
    affixes: Affixes?,
    innerTextField: @Composable () -> Unit
) {
    val style = look.style
    val besideSlot = (style.horizontalPadding - style.iconPadding).coerceAtLeast(Dp.Hairline)
    val end = if (beforeSlot) besideSlot else style.horizontalPadding
    Box(
        modifier = Modifier.padding(
            start = if (afterSlot) besideSlot else style.horizontalPadding,
            end = end,
            top = style.verticalPadding,
            bottom = style.verticalPadding
        ),
        propagateMinConstraints = true
    ) {
        val text: @Composable () -> Unit = {
            if (placeholder != null) {
                SizedText(
                    text = placeholder,
                    autoSize = look.fit?.placeholderSize,
                    modifier = Modifier
                        .placeholderSemantics(placeholderIsTheName, placeholderSaid)
                        .inThePlaceOf(look.fit),
                    style = look.fit?.placeholderStyle ?: look.style.placeholderType(),
                    color = if (look.enabled) look.colors.placeholder else PantrixTheme.colors.disabledContent,
                    maxLines = if (look.singleLine) 1 else Int.MAX_VALUE,
                    onTextLayout = look.fit?.onPlaceholderLayout
                )
            }
            innerTextField()
        }
        if (affixes == null) text() else AffixedText(look, affixes, text)
        if (scrollState != null) {
            val color = if (look.enabled) look.colors.scrollBar else PantrixTheme.colors.disabledContent
            Box(Modifier.matchParentSize().scrollBar(scrollState, color, end))
        }
    }
}

/** The words a field of one line shows before its text and after it. */
@Immutable
private class Affixes(val prefix: String?, val suffix: String?)

/**
 * The text between the words before it and after it, which take the room they need and leave the rest to the text:
 * in the placeholder's type and colour, a step of the spacing scale apart from it, on its line.
 */
@Composable
private fun AffixedText(
    look: FieldLook,
    affixes: Affixes,
    text: @Composable () -> Unit
) {
    val gap = PantrixTheme.spacing.xs
    val type = look.style.placeholderType()
    val color = if (look.enabled) look.colors.placeholder else PantrixTheme.colors.disabledContent
    Row(verticalAlignment = Alignment.CenterVertically) {
        affixes.prefix?.let { words ->
            PantrixText(
                text = words,
                modifier = Modifier.padding(end = gap),
                style = type,
                color = color,
                maxLines = 1
            )
        }
        Box(modifier = Modifier.weight(1f), propagateMinConstraints = true) { text() }
        affixes.suffix?.let { words ->
            PantrixText(
                text = words,
                modifier = Modifier.padding(start = gap),
                style = type,
                color = color,
                maxLines = 1
            )
        }
    }
}

/**
 * A slot at the box's end, at least [size] each way, that gives what is put in it the colour an icon takes there, and
 * tells it what is typed on a fill of the field's own ([inkOnAFieldsFill]): a button's focus ring is drawn in that.
 */
@Composable
internal fun IconSlot(
    size: Dp,
    tint: Color,
    ink: Color?,
    content: @Composable () -> Unit
) {
    Box(modifier = Modifier.sizeIn(minWidth = size, minHeight = size), contentAlignment = Alignment.Center) {
        CompositionLocalProvider(
            LocalPantrixContentColor provides tint,
            LocalInkOnAFill provides ink?.let { InkOnAFill(given = tint, ink = it) },
            content = content
        )
    }
}

/** [text], what is typed in a field on [container], or null where that is one of the theme's own grounds or clear. */
@Composable
@ReadOnlyComposable
internal fun inkOnAFieldsFill(
    container: Color,
    text: Color
): Color? {
    val theme = PantrixTheme.colors
    val ground = container.alpha == 0f || container == theme.surface || container == theme.background ||
        container == theme.neutral.container
    return if (ground) null else text
}

/**
 * The button that empties the field: a cross in a circle, with the touch target around it.
 *
 * It is left out of the Tab order, which does not hide it from a screen reader: that moves by what is on the screen
 * and not by the keyboard's focus.
 *
 * @param component the name of the field the button is in: the button's tag is `<component>Clear`.
 */
@Composable
internal fun ClearButton(
    component: String,
    iconSize: Dp,
    iconPadding: Dp,
    tint: Color,
    tagKey: String?,
    onClear: () -> Unit
) {
    val description = PantrixTheme.strings.clear
    val tag = rememberPantrixTestTag("${component}Clear", tagKey = tagKey)
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .pantrixTestTag(tag)
            .wideAsATouchTarget(PantrixTheme.platform.minTouchTarget)
            .size(iconSize + iconPadding)
            .clip(CircleShape)
            .focusProperties { canFocus = false }
            .underAPointer(source, tint)
            .clickable(source, pantrixPressIndicationWithColor(tint), role = Role.Button, onClick = onClear)
            // One leaf: the cross is a picture of what the button says, and a node of its own under it would give
            // the button a second node for its description.
            .clearAndSetSemantics { contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        // No description on the icon: the button has it, and saying it twice would read it twice.
        PantrixIcon(imageVector = PantrixIcons.Close, contentDescription = null, size = iconSize, tint = tint)
    }
}

/**
 * The supporting text, as wide as the row leaves it, and the count at the row's end.
 *
 * @param color the colour of help, and of the count.
 * @param errorColor the colour of an error's message, and of a count that is past its limit.
 * @param inWords whether a count past its limit says in words how far past it is, and is told once typing pauses:
 *   the count of a field whose text may pass its limit.
 * @param type the type help and the count are set in.
 * @param errorType the type an error's message is set in.
 */
@Composable
internal fun SupportingRow(
    text: String?,
    enabled: Boolean,
    error: Boolean,
    length: Int,
    limit: Int?,
    color: Color,
    errorColor: Color,
    modifier: Modifier,
    inWords: Boolean = false,
    type: TextStyle = PantrixTheme.typography.footnote,
    errorType: TextStyle = type
) {
    // Under the box, on whatever the field is put on: the text of a field that cannot be used.
    val disabled = PantrixTheme.colors.textDisabled
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            if (text != null) {
                // The colour is the only thing that tells a message from help, so it comes from the state.
                val textColor = when {
                    !enabled -> disabled
                    error -> errorColor
                    else -> color
                }
                PantrixText(text = text, style = if (error) errorType else type, color = textColor)
            }
        }
        if (limit != null) CountOf(length, limit, enabled, inWords, color, errorColor)
    }
}

/** A field's count in its [colors], wherever the field's style puts it. */
@Composable
private fun FieldCount(
    length: Int,
    limit: Int,
    enabled: Boolean,
    inWords: Boolean,
    colors: TextFieldColors
) {
    CountOf(length, limit, enabled, inWords, colors.supportingText, colors.error)
}

/** The count: in [color], or in [errorColor] past the limit, and in the disabled text's colour where not [enabled]. */
@Suppress("LongParameterList") // The count's own parts and colours.
@Composable
private fun CountOf(
    length: Int,
    limit: Int,
    enabled: Boolean,
    inWords: Boolean,
    color: Color,
    errorColor: Color
) {
    // Typing passes the limit only where the limit is soft: elsewhere only text set in code does.
    val countColor = when {
        !enabled -> PantrixTheme.colors.textDisabled
        length > limit -> errorColor
        else -> color
    }
    if (inWords) {
        CountInWords(count = length, limit = limit, color = countColor)
    } else {
        CharacterCount(count = length, limit = limit, color = countColor)
    }
}

/**
 * The count: digits on the screen, and a sentence for a screen reader.
 *
 * It is a node of its own, outside the field's: in the field's, "12/50" would be read as part of what was typed. It
 * is announced only at the limit, where typing starts to be turned down: announced at every keystroke, it would talk
 * over the keyboard's own echo of each character.
 *
 * There are no spaces around the slash, and that matters: a slash between two numbers joins them into one run from
 * left to right, so an Arabic layout shows `12/50` too. With spaces they are two runs, and a right-to-left paragraph
 * swaps them into `50 / 12`.
 */
@Composable
private fun CharacterCount(
    count: Int,
    limit: Int,
    color: Color
) {
    val strings = PantrixTheme.strings
    val description = strings.characterCount(count, limit)
    PantrixText(
        text = "${strings.number(count)}/${strings.number(limit)}",
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription = description
            if (count >= limit) liveRegion = LiveRegionMode.Polite
        },
        style = PantrixTheme.typography.footnote,
        color = color,
        maxLines = 1
    )
}

/**
 * The count of a field whose text may pass its limit: digits up to the limit, `120/500`, and past it how far past it
 * is, in words: `12 over the limit`.
 *
 * A screen reader is told the count once typing pauses for [TYPING_PAUSE], and only at the limit or past it. Past the
 * limit each keystroke changes the count, and told at each one it would talk over the keyboard's own echo of every
 * character. So the count is a node of its own whose words take the place of the text on the screen, and those words
 * change only after the pause.
 */
@Composable
private fun CountInWords(
    count: Int,
    limit: Int,
    color: Color
) {
    val strings = PantrixTheme.strings
    var told by remember { mutableIntStateOf(count) }
    LaunchedEffect(count) {
        delay(TYPING_PAUSE)
        told = count
    }
    val over = count - limit
    val toldOver = told - limit
    val description = if (toldOver > 0) strings.overLimit(toldOver) else strings.characterCount(told, limit)
    PantrixText(
        text = if (over > 0) strings.overLimit(over) else "${strings.number(count)}/${strings.number(limit)}",
        modifier = Modifier.clearAndSetSemantics {
            contentDescription = description
            if (toldOver >= 0) liveRegion = LiveRegionMode.Polite
        },
        style = PantrixTheme.typography.footnote,
        color = color,
        maxLines = 1
    )
}

/**
 * The box's own layout: a slot, the text, a slot.
 *
 * A row whose text takes the room that is left stretches to the widest width it is offered, so a field without a
 * width of its own would fill the screen. Here the text takes what the slots leave of the box's least width, and
 * grows past that only with its own content or with the caller's constraints.
 *
 * @param textGrows whether a text wider than that widens the box. False for a text that shrinks to fit: the box then
 *   keeps its width, its least or the one its caller gave it, and the text has that much room and no more.
 * @param alignTextTop true puts the text at the box's top and not in its middle: a box taller than its text is read
 *   from its first line. Such a text is also as tall as the box is told to be at the least, so that a box that is
 *   given a height is the text's from its top to its bottom.
 * @param slotsAtTop true puts the slots at the first line, where a box of [minHeight] has them, and not in the box's
 *   middle: an icon beside a text of several lines stands at the line it is read with.
 */
@Composable
internal fun TextFieldBoxLayout(
    modifier: Modifier,
    minWidth: Dp,
    minHeight: Dp,
    textGrows: Boolean,
    alignTextTop: Boolean,
    slotsAtTop: Boolean = false,
    leading: (@Composable () -> Unit)?,
    text: @Composable () -> Unit,
    trailing: (@Composable () -> Unit)?
) {
    Layout(
        modifier = modifier,
        content = {
            if (leading != null) Box(Modifier.layoutId(LEADING_SLOT)) { leading() }
            // The text is told the least it is wide as well as the most: it is as wide as the slots leave the box, and
            // not only as wide as what is typed. A label and a scroll bar that stand with the text go by its width.
            Box(Modifier.layoutId(TEXT_SLOT), propagateMinConstraints = true) { text() }
            if (trailing != null) Box(Modifier.layoutId(TRAILING_SLOT)) { trailing() }
        }
    ) { measurables, constraints ->
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val leadingPlaceable = measurables.firstOrNull { it.layoutId == LEADING_SLOT }?.measure(loose)
        val trailingPlaceable = measurables.firstOrNull { it.layoutId == TRAILING_SLOT }?.measure(loose)
        val taken = (leadingPlaceable?.width ?: 0) + (trailingPlaceable?.width ?: 0)
        val boxMinWidth = leastBoxWidth(minWidth, constraints)
        val textMaxWidth = if (constraints.hasBoundedWidth) {
            (constraints.maxWidth - taken).coerceAtLeast(0)
        } else {
            Constraints.Infinity
        }
        val textMinWidth = (boxMinWidth - taken).coerceIn(0, textMaxWidth)
        val textConstraints = Constraints(
            minWidth = textMinWidth,
            // A box with no room for a text at its least width lets the text make its own, whatever the text is.
            maxWidth = if (textGrows || textMinWidth == 0) textMaxWidth else textMinWidth,
            // A text that starts at the box's top has the box to its bottom edge, in a box that is told to be taller
            // than the text makes it. One line stays as tall as it is, and stands in the box's middle.
            minHeight = if (alignTextTop) constraints.minHeight else 0,
            maxHeight = constraints.maxHeight
        )
        val textPlaceable = measurables.first { it.layoutId == TEXT_SLOT }.measure(textConstraints)
        // A parent that only asks how wide the box would be measures nothing, and is told how wide the letters are:
        // the text is as wide as it would have been made, so that the box is no narrower asked than measured.
        val textWidth = textPlaceable.width.coerceIn(textConstraints.minWidth, textConstraints.maxWidth)
        val width = (taken + textWidth).coerceIn(constraints.minWidth, constraints.maxWidth)
        val tallest = maxOf(textPlaceable.height, leadingPlaceable?.height ?: 0, trailingPlaceable?.height ?: 0)
        val height = maxOf(minHeight.roundToPx(), tallest).coerceIn(constraints.minHeight, constraints.maxHeight)
        // The slots stand in the middle of the box, or of its first line's room.
        val slotRoom = if (slotsAtTop) minOf(height, minHeight.roundToPx()) else height
        layout(width, height) {
            // Placed relative to the line's start throughout: right to left, the leading slot is at the right.
            leadingPlaceable?.placeRelative(0, (slotRoom - leadingPlaceable.height) / 2)
            val textTop = if (alignTextTop) 0 else (height - textPlaceable.height) / 2
            textPlaceable.placeRelative(leadingPlaceable?.width ?: 0, textTop)
            trailingPlaceable?.placeRelative(width - trailingPlaceable.width, (slotRoom - trailingPlaceable.height) / 2)
        }
    }
}

/**
 * The least a field's box is wide within [constraints]: its style's [minWidth], or its caller's where that is more,
 * and no more than the box may be.
 */
internal fun Density.leastBoxWidth(
    minWidth: Dp,
    constraints: Constraints
): Int = maxOf(constraints.minWidth, minWidth.roundToPx()).coerceAtMost(constraints.maxWidth)

/**
 * These constraints for a field's box: what the texts [above] and [below] the box leave of the least height and of
 * the most, each of them with its gap to the box, [gapAbove] over it and [gap] under it. So a field that is given a
 * height has a box that fills what is left of it, and a field that may be any height leaves its box any height.
 *
 * The texts are as wide as the box, which says how wide it is only once it is measured. So their heights are asked
 * for at the box's [leastWidth], where they are at their tallest: the height they have wherever the field is given
 * its width, and wherever each of them is one line. Under a box that its own text made wider, a text that wrapped at
 * the least width leaves the box shorter than it could be, and the field never taller than it may be.
 */
internal fun Constraints.forTheBoxBetween(
    above: IntrinsicMeasurable?,
    below: IntrinsicMeasurable?,
    leastWidth: Int,
    gap: Int,
    gapAbove: Int = gap
): Constraints {
    if (minHeight == 0 && !hasBoundedHeight) return this
    val aboveTheBox = above?.let { it.maxIntrinsicHeight(leastWidth) + gapAbove } ?: 0
    val belowTheBox = below?.let { it.maxIntrinsicHeight(leastWidth) + gap } ?: 0
    val around = aboveTheBox + belowTheBox
    val most = if (hasBoundedHeight) (maxHeight - around).coerceAtLeast(0) else Constraints.Infinity
    return copy(minHeight = (minHeight - around).coerceAtLeast(0), maxHeight = most)
}

/**
 * The box's border in the state the field is in: the error's colour while it is in error, the focus's and thicker
 * while it has the focus, the hover's under a pointer. The colour changes at the theme's fast duration, and the width
 * at once.
 */
@Composable
private fun fieldBorder(
    look: FieldLook,
    interactionSource: InteractionSource
): BorderStroke {
    val motion = PantrixTheme.motion
    // Asked whether the box is active or not: what hears the focus come and go has to stay in the composition, or a
    // focus that came while the box was active would never have been heard.
    val showsFocus = interactionSource.showsFocus()
    val focused = look.active || showsFocus
    val hovered by interactionSource.collectIsHoveredAsState()
    // A disabled field keeps the theme's soft edge, and has no mark of its own: its fill says that it cannot be used,
    // and an edge in the disabled content colour would be the sharpest line on the form.
    val target = when {
        !look.enabled -> PantrixTheme.colors.border
        look.error -> look.colors.error
        focused -> look.colors.focusedBorder
        hovered -> look.colors.hoveredBorder
        else -> look.colors.border
    }
    val spec = tween<Color>(motion.duration(motion.fast), easing = motion.standardEasing.curve)
    val color by animateColorAsState(target, spec, label = "TextFieldBorder")
    return BorderStroke(if (focused) look.style.focusedBorderWidth else look.style.borderWidth, color)
}

/**
 * Whether a field shows that it has the focus: it has it, and no modal lies over it.
 *
 * Under a modal the focus stays where it was, to be there again when the modal closes, but the modal is where the
 * user is until then. A field that went on looking focused under it, with a caret that blinks, would say that the
 * user is still there. So it is drawn as a field at rest, as a control under a modal shows no focus ring.
 */
@Composable
internal fun InteractionSource.showsFocus(): Boolean {
    val focused by collectIsFocusedAsState()
    return focused && !PantrixTheme.isUnderModal
}

/**
 * The caret's brush: [color], or [errorColor] while the field is in [error]. Under a modal it is no colour at all,
 * which Foundation's text field takes for no caret: see [showsFocus].
 */
@Composable
internal fun caretBrush(
    color: Color,
    errorColor: Color,
    error: Boolean
): Brush = SolidColor(
    when {
        PantrixTheme.isUnderModal -> Color.Unspecified
        error -> errorColor
        else -> color
    }
)

/**
 * The typed text's style: [base], the role the field's style types in or a style of the field's own, in [color] or in
 * [disabled] where the field is not enabled, in the reading direction of its own first letter, on the layout's side.
 *
 * @param disabled what a disabled field's text is drawn in: the disabled content colour, the pair of the disabled
 *   fill its box has, unless a field with no such fill gives another.
 */
@Composable
internal fun fieldTextStyle(
    enabled: Boolean,
    color: Color,
    base: TextStyle,
    disabled: Color = PantrixTheme.colors.disabledContent
): TextStyle {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    return base.copy(
        color = if (enabled) color else disabled,
        textDirection = TextDirection.Content,
        // Absolute, and not Start: Start follows each paragraph's own direction, and would put an e-mail address at
        // the left of an Arabic form, away from its label.
        textAlign = if (rtl) TextAlign.Right else TextAlign.Left
    )
}

/** Reports that the field took the focus: where the user went, and never what they typed. */
@Composable
internal fun FocusIsReported(
    component: String,
    focused: Boolean,
    tag: String?
) {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    LaunchedEffect(focused) {
        if (focused) {
            analytics.track(PantrixUiEvent(component = component, action = "focus", testTag = tag, screen = screen))
        }
    }
}

/**
 * What the clear button does: the field is emptied, takes the focus and reports it.
 *
 * Clearing is how a new text starts, so the caret goes to the field: a field cleared and left without the focus would
 * need a second press before the first letter.
 *
 * @param empty how this field's text is emptied: in its state, or by asking its caller for an empty one.
 */
@Composable
internal fun rememberClear(
    component: String,
    focusRequester: FocusRequester,
    tag: String?,
    empty: () -> Unit
): () -> Unit {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val currentEmpty by rememberUpdatedState(empty)
    return remember(component, focusRequester, analytics, tag, screen) {
        {
            currentEmpty()
            focusRequester.requestFocus()
            analytics.track(PantrixUiEvent(component = component, action = "clear", testTag = tag, screen = screen))
        }
    }
}

/** [transformation] with the limit after it, so that the limit applies to what the caller's rule lets through. */
@Composable
internal fun rememberLimited(
    transformation: InputTransformation?,
    maxLength: Int?
): InputTransformation? {
    require(maxLength == null || maxLength > 0) { "maxLength must be positive, was $maxLength" }
    return remember(transformation, maxLength) {
        when {
            maxLength == null -> transformation
            transformation == null -> LimitedTo(maxLength)
            else -> transformation.then(LimitedTo(maxLength))
        }
    }
}

/**
 * Whether an edit is turned down for its length: it leaves the text longer than [maxLength], and no shorter than it
 * was. Text set in code can be over the limit, and the user is the one who has to bring it back under, so an edit
 * that shortens such a text is taken though what it leaves is still too long.
 */
private fun passesTheLimit(
    newLength: Int,
    oldLength: Int,
    maxLength: Int
): Boolean = newLength > maxLength && newLength >= oldLength

/**
 * Keeps a `TextFieldState`'s text within [maxLength], and tells accessibility services how long it may be.
 *
 * Foundation's own limit turns down every edit that leaves the text over the limit, one that shortens it among
 * them: a text set over the limit in code could then only be cut by selecting enough of it at once.
 */
private class LimitedTo(private val maxLength: Int) : InputTransformation {
    override fun SemanticsPropertyReceiver.applySemantics() {
        maxTextLength = maxLength
    }

    override fun TextFieldBuffer.transformInput() {
        if (passesTheLimit(length, originalText.length, maxLength)) revertAllChanges()
    }
}

/** The text of [field] in a state of its own, kept in step with the field both ways while it is on the screen. */
@Composable
internal fun rememberFieldText(field: FormField<String>): FieldTextSync {
    val sync = remember(field) { FieldTextSync(field, TextFieldState(field.value)) }
    LaunchedEffect(sync) { sync.run() }
    return sync
}

/**
 * What the keyboard's action key does in a form's field: the text is given to the field first, since the last
 * keystroke may not have reached it, and then the caller's own action runs, or the form is submitted, or Android does
 * what it does.
 *
 * @param form the form to submit, or null for a field that submits none.
 */
@Composable
internal fun rememberFormAction(
    sync: FieldTextSync,
    form: FormState?,
    imeAction: ImeAction,
    onKeyboardAction: KeyboardActionHandler?
): KeyboardActionHandler = remember(sync, form, imeAction, onKeyboardAction) {
    // Next and Previous move the focus, as they do in a field that submits nothing.
    val submitted = form.takeIf { imeAction != ImeAction.Next && imeAction != ImeAction.Previous }
    KeyboardActionHandler { performDefaultAction ->
        sync.pushText()
        when {
            onKeyboardAction != null -> onKeyboardAction.onKeyboardAction(performDefaultAction)
            submitted != null -> submitted.requestSubmit()
            else -> performDefaultAction()
        }
    }
}

/**
 * Keeps a form's field and the text on the screen in step, without either echoing the other.
 *
 * [agreed] is the last text both sides were known to hold. A field value that differs from it came from outside, as
 * a reset does, and replaces the text. A field value equal to it is only the field catching up with typing, and must
 * not overwrite the characters typed since.
 *
 * It is stable for the reason a form's state is: what it keeps to itself is bookkeeping composition never reads,
 * and the two values it reconciles are snapshot state.
 */
@Stable
internal class FieldTextSync(
    private val field: FormField<String>,
    val state: TextFieldState
) {
    private var agreed: String = field.value
    private var hadFocus: Boolean = false

    /** The screen's text to the field. */
    fun pushText() {
        val text = state.text.toString()
        if (text != field.value) {
            agreed = text
            field.onValueChange(text)
        }
    }

    /** The field's value to the screen, for a change that did not come from typing. */
    private fun pullValue() {
        val value = field.value
        if (value == agreed) return
        agreed = value
        if (value != state.text.toString()) state.setTextAndPlaceCursorAtEnd(value)
    }

    /** When the focus leaves, the field takes the text, is marked touched and is checked. */
    fun focusChanged(focused: Boolean) {
        if (hadFocus && !focused) {
            pushText()
            field.onFocusLost()
        }
        hadFocus = focused
    }

    /** Both ways, until the field leaves the screen. Each value is read again, and never taken from the flow. */
    suspend fun run(): Unit = coroutineScope {
        launch { snapshotFlow { state.text.toString() }.collect { pushText() } }
        snapshotFlow { field.value }.collect { pullValue() }
    }
}

/**
 * What the caller put around a field's text: its words, its slots, the limit its count runs to, and what a screen
 * reader calls it.
 *
 * @property placeholderSaid what a screen reader is told in the place of the placeholder, where the placeholder is no
 *   words to be read out: a date field's pattern, `DD/MM/YYYY`, is told as the order of its parts.
 * @property overLimitInWords whether the count says in words how far past its limit the text is, and is told once
 *   typing pauses: a text area's, whose text may pass its limit.
 * @property errorSaid what a screen reader is told of the field's error where the supporting text is not its message:
 *   a text area's text that is past its limit, under help that says what the field is for.
 */
@Immutable
@Suppress("LongParameterList") // What the caller put around a field's text: each slot and word is an option of its own.
internal class FieldParts(
    val label: String?,
    val placeholder: String?,
    val supportingText: String?,
    val leadingIcon: (@Composable () -> Unit)?,
    val trailingIcon: (@Composable () -> Unit)?,
    val showClearButton: Boolean,
    val counterLimit: Int?,
    val contentDescription: String?,
    val placeholderSaid: String? = null,
    val overLimitInWords: Boolean = false,
    val errorSaid: String? = null,
    val optional: Boolean = false,
    val prefix: String? = null,
    val suffix: String? = null,
    val required: Boolean = false
)

/**
 * What a screen reader is told of a field's placeholder: nothing where it says what the field's name does, so that the
 * field is not named twice while it is empty, and [said] in its place where that is given.
 */
internal fun Modifier.placeholderSemantics(
    named: Boolean,
    said: String?
): Modifier = when {
    named -> clearAndSetSemantics { }
    said != null -> clearAndSetSemantics { contentDescription = said }
    else -> this
}

/** How a field takes its text: its lines, its keyboard, and what is done to the text on its way in and out. */
@Immutable
internal class FieldInput(
    val lineLimits: TextFieldLineLimits,
    val keyboardOptions: KeyboardOptions,
    val onKeyboardAction: KeyboardActionHandler?,
    val inputTransformation: InputTransformation?,
    val outputTransformation: OutputTransformation?,
    val contentType: ContentType?
)

/**
 * How a field of a value and a callback takes its text: its lines, its keyboard, what it holds, and how long it may
 * be.
 */
@Immutable
internal class ValueInput(
    val singleLine: Boolean,
    val minLines: Int,
    val maxLines: Int,
    val keyboardOptions: KeyboardOptions,
    val keyboardActions: KeyboardActions,
    val contentType: ContentType?,
    val maxLength: Int?
)

/**
 * What a text field's engine hands to the decoration around its text, each time the decoration is drawn.
 *
 * @property length How many characters the field holds.
 * @property interactionSource The field's interactions: its focus and its presses, and a pointer over it where the
 *   decoration reports one.
 * @property scrollState How far the text is scrolled inside its box, or null where the text field underneath does not
 *   tell: the field of a value and a callback.
 * @property onClear Empties the field, gives it the focus and reports that it was cleared.
 * @property button A button of the engine's own for the box's end, or null where it has none.
 */
internal class FieldFrame(
    val length: Int,
    val interactionSource: MutableInteractionSource,
    val scrollState: ScrollState?,
    val onClear: () -> Unit,
    val button: FieldButton? = null
)

/**
 * A button that a text field's engine puts at the box's end itself, between the clear button and the caller's trailing
 * icon: the one that shows a secure field's text and hides it again. The box gives it a slot of its own, and tells it
 * the size of an icon there, the room around one and the colour of one, so that it sits as the clear button does in
 * whichever box draws it.
 */
internal typealias FieldButton = @Composable (iconSize: Dp, iconPadding: Dp, tint: Color) -> Unit

/**
 * The state a field is drawn in, and what it is drawn with.
 *
 * @property colors The field's colours, with none left unset but the label's.
 * @property editable Whether the text can be changed: the field is enabled and not read-only.
 * @property fit How the text shrinks to fit the box, in a field whose text does. Null in every other.
 * @property active Whether the box is drawn as one with the focus wherever the focus is: a select's while its list
 *   is open, when the focus is in the list and the box is where the user still is.
 */
@Immutable
internal class FieldLook(
    val style: TextFieldStyle,
    val colors: TextFieldColors,
    val enabled: Boolean,
    val editable: Boolean,
    val error: Boolean,
    val singleLine: Boolean,
    val fit: TextFit? = null,
    val active: Boolean = false
)

/**
 * What Android is told of the field beyond its text: its error's message, what it holds, its name where it has no
 * label, and how long its text may be where nothing else tells that.
 */
internal fun Modifier.fieldSemantics(
    errorMessage: String?,
    contentType: ContentType?,
    contentDescription: String?,
    maxLength: Int?
): Modifier = semantics {
    if (errorMessage != null) error(errorMessage)
    if (contentType != null) this.contentType = contentType
    if (contentDescription != null) this.contentDescription = contentDescription
    if (maxLength != null) maxTextLength = maxLength
}

/**
 * In a field of several lines Tab moves the focus on. Foundation types a tab there, which leaves a keyboard no way
 * forward out of the field: Shift and Tab still go back, and nothing goes on. A field of one line is left alone, since
 * Foundation hands its Tab to the focus already.
 */
private fun Modifier.tabMovesTheFocusOn(
    focusManager: FocusManager,
    singleLine: Boolean
): Modifier = if (singleLine) {
    this
} else {
    onPreviewKeyEvent { event ->
        val modified = event.isShiftPressed || event.isCtrlPressed || event.isAltPressed || event.isMetaPressed
        val plainTabDown = event.key == Key.Tab && event.type == KeyEventType.KeyDown && !modified
        // With nowhere to go the key is left to the field.
        plainTabDown && focusManager.moveFocus(FocusDirection.Next)
    }
}

/**
 * These options with `ImeAction.Done` where they name no action. Foundation keeps the default action to itself and
 * never hands it to a handler, so a field that named none would submit nothing on Enter. Done is the action that
 * means the user has finished.
 */
internal fun KeyboardOptions.withAnActionToSubmit(): KeyboardOptions =
    if (imeAction == ImeAction.Unspecified || imeAction == ImeAction.Default) copy(imeAction = ImeAction.Done) else this

/** The name the field's tag and its events carry. */
private const val COMPONENT = "TextField"

/** The two characters that end a line, and the one that takes no room in a line: the zero-width no-break space. */
private const val LINE_FEED = '\n'
private const val CARRIAGE_RETURN = '\r'
private const val NO_ROOM = '\uFEFF'

/** The parts of the field, as its layout finds them: the label, the box, and what is under the box. */
private const val LABEL_SLOT = "label"
private const val BOX_SLOT = "box"
private const val SUPPORTING_SLOT = "supporting"

/**
 * How long typing has to pause before a count that may pass its limit is told: long enough that a word typed at the
 * pace of someone who listens to each letter is not cut by it.
 */
private val TYPING_PAUSE: Duration = 1.seconds

/** The parts of the box, as its layout finds them: a slot, the text, a slot. */
private const val LEADING_SLOT = "leading"
private const val TEXT_SLOT = "text"
private const val TRAILING_SLOT = "trailing"
