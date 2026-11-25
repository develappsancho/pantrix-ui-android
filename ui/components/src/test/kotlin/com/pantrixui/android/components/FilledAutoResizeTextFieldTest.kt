package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.inputs.filledautoresizetextfield.PantrixFilledAutoResizeTextField
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldColors
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldStyle
import com.pantrixui.android.components.inputs.filledtextfield.PantrixFilledTextField
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The filled text field that shrinks its text is the filled text field, around a text that is drawn smaller where it
 * is too long for the box: the box keeps its width and its height, and the label inside it rests and rises as it does
 * in the filled field. A text that fits is drawn as that field draws it, pixel for pixel. How a text is fitted is the
 * other shrinking field's own, and `AutoResizeTextFieldTest` holds it.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FilledAutoResizeTextFieldTest {
    /**
     * The two are one text field: while its text fits, the field that shrinks it is the same pixels as the one that
     * does not, in every state the two can be in.
     */
    @Test
    fun a_text_that_fits_is_drawn_as_the_filled_text_field_draws_it() = runComposeUiTest {
        setContent {
            TestTheme {
                OnAPage {
                    LOOKS.forEachIndexed { index, look ->
                        Row {
                            Plain(look, "$index")
                            OnAState(look, "state_$index")
                            OfAValue(look, "value_$index")
                            // A form's field is in error when its field is, and is told of no error of its own.
                            if (!look.error) OfAForm(look, "form_$index")
                        }
                    }
                }
            }
        }
        LOOKS.forEachIndexed { index, look ->
            val plain = onNodeWithTag("FilledTextField_$index").captureToImage().toPixelMap()
            assertSamePixels(plain, pixelsOf("state_$index"), "a field on a state ${look.name}")
            assertSamePixels(plain, pixelsOf("value_$index"), "a field of a value ${look.name}")
            if (!look.error) assertSamePixels(plain, pixelsOf("form_$index"), "a form's field ${look.name}")
        }
    }

    @Test
    fun a_text_too_long_for_the_box_is_drawn_smaller_and_grows_back_as_it_is_shortened() = runComposeUiTest {
        val state = TextFieldState(SHORT)
        setContent { TestTheme { OnAPage { Amount(state) } } }
        val box = field("amount").getUnclippedBoundsInRoot()
        val short = pixelsOf("amount").ink()
        setText(state, LONG)
        val layout = field("amount").textLayout()
        val share = layout.layoutInput.style.fontSize.value / LARGE.fontSize.value
        assertTrue(share in SHARES_OF_A_LONG_TEXT, "the long text is set in $share of its size, which tests nothing")
        // The box is as it was, and the text is laid out in the smaller size, no wider than its room.
        assertEquals(box, field("amount").getUnclippedBoundsInRoot(), "the box around a long text")
        assertTrue(layout.multiParagraph.maxIntrinsicWidth <= ROOM_PX, "the long text is laid out wider than its room")
        val pixels = pixelsOf("amount")
        val long = pixels.ink()
        pixels.assertFillsTheRoom(long, "the long text", letters = LONG.length)
        assertEquals(short.height * share, long.height.toFloat(), HEIGHT_SLACK_PX, "the height of the long text")
        val moved = abs((long.top + long.bottom) - (short.top + short.bottom)) / 2f
        assertTrue(moved <= 1f, "the long text is at $long, $moved off the line of the short one at $short")
        setText(state, SHORT)
        assertEquals(LARGE.fontSize, field("amount").textLayout().layoutInput.style.fontSize)
        assertEquals(short, pixelsOf("amount").ink(), "the text, short again")
    }

    /**
     * A large text makes the box taller than its style, and the label still rests in the box's middle: it is where
     * the text will be, and a label resting above the middle would look as if it had been let go on its way up. The
     * style here names a size and no line, so its line is the body's and shorter than its letters: the box is as
     * tall as the letters make it, and its middle is not the middle of a box of the style's line.
     */
    @Test
    fun the_label_rests_in_the_middle_of_a_box_that_a_large_text_makes_taller() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixFilledAutoResizeTextField(
                        state = rememberTextFieldState(),
                        label = "Amount",
                        placeholder = "0",
                        textStyle = TextStyle(fontSize = LARGE.fontSize),
                        tagKey = "amount"
                    )
                    PantrixFilledAutoResizeTextField(state = rememberTextFieldState(), tagKey = "other")
                }
            }
        }
        val box = field("amount").getUnclippedBoundsInRoot()
        assertTrue(box.bottom - box.top > ANDROID.height, "the box is ${box.bottom - box.top} tall, as its style")
        // At rest: in the body's size, whatever the text's own, in the middle of the box.
        assertEquals(BODY_SIZE, sizeOf("Amount"))
        assertNear((box.top + box.bottom) / 2, boundsOf("Amount").middle, "the middle of the label at rest")
        field("amount").performClick()
        // With the focus: on a line of its own above the text's, the two lines together in the middle of the box.
        assertEquals(FOOTNOTE_SIZE, sizeOf("Amount"))
        val up = boundsOf("Amount")
        val text = boundsOf("0")
        val lines = LABEL_LINE + (text.bottom - text.top)
        val top = box.top + (box.bottom - box.top - lines) / 2
        assertNear(top + LABEL_LINE / 2, up.middle, "the middle of the label above the text")
        assertNear(top + LABEL_LINE, text.top, "the top of the text's line")
        field("other").performClick()
        assertNear((box.top + box.bottom) / 2, boundsOf("Amount").middle, "the middle of the label back at rest")
    }

    /**
     * The text's line is its style's, whatever the font's own line: a box is as tall as its paddings, its label's
     * line and a line of the style its text is set in.
     */
    @Test
    fun the_box_is_as_tall_as_its_label_s_line_and_a_line_of_its_text_s_style() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixFilledAutoResizeTextField(
                        state = rememberTextFieldState(),
                        label = "Amount",
                        tagKey = "body"
                    )
                    PantrixFilledAutoResizeTextField(
                        state = rememberTextFieldState(),
                        label = "Amount",
                        textStyle = TALL_LINE,
                        tagKey = "tall"
                    )
                    PantrixFilledAutoResizeTextField(
                        state = rememberTextFieldState(SHORT),
                        label = "Amount",
                        textStyle = TextStyle(fontSize = LARGE.fontSize, lineHeight = 1.em),
                        tagKey = "em"
                    )
                }
            }
        }
        field("body").assertHeightIsEqualTo(ANDROID.height)
        field("tall").assertHeightIsEqualTo(ANDROID.verticalPadding * 2 + LABEL_LINE + TALL_LINE_HEIGHT)
        // A line that is no size in sp is as tall as the text makes it.
        val line = field("em").textLayout().size.height.dp
        field("em").assertHeightIsEqualTo(ANDROID.verticalPadding * 2 + LABEL_LINE + line)
    }

    @Test
    fun the_text_is_a_weight_heavier_than_the_body_unless_its_style_says() = runComposeUiTest {
        lateinit var body: TextStyle
        setContent {
            TestTheme {
                body = PantrixTheme.typography.body
                Column {
                    PantrixFilledAutoResizeTextField(state = rememberTextFieldState(SHORT), tagKey = "body")
                    PantrixFilledAutoResizeTextField(
                        state = rememberTextFieldState(SHORT),
                        textStyle = TextStyle(fontSize = LARGE.fontSize),
                        tagKey = "sized"
                    )
                    PantrixFilledAutoResizeTextField(
                        state = rememberTextFieldState(SHORT),
                        textStyle = TextStyle(fontWeight = FontWeight.Bold),
                        tagKey = "bold"
                    )
                }
            }
        }
        val plain = field("body").textLayout().layoutInput.style
        assertEquals(body.fontSize, plain.fontSize)
        assertEquals(FontWeight.Medium, plain.fontWeight)
        // A style that says nothing of the weight leaves it.
        val sized = field("sized").textLayout().layoutInput.style
        assertEquals(LARGE.fontSize, sized.fontSize)
        assertEquals(FontWeight.Medium, sized.fontWeight)
        assertEquals(FontWeight.Bold, field("bold").textLayout().layoutInput.style.fontWeight)
    }

    /**
     * With no label the placeholder shows whenever the field is empty, where the first letters will be and in their
     * size. It is no heavier than a filled field's placeholder is: the weight a filled field adds is for what is
     * typed. One too long for the box is drawn smaller, as a text is.
     */
    @Test
    fun the_placeholder_is_in_the_text_s_size_and_the_body_s_weight_and_is_drawn_smaller_to_fit() = runComposeUiTest {
        lateinit var body: TextStyle
        setContent {
            TestTheme {
                body = PantrixTheme.typography.body
                OnAPage {
                    Amount(rememberTextFieldState("0"), key = "typed")
                    Amount(rememberTextFieldState(), key = "short", placeholder = "0")
                    Amount(rememberTextFieldState(), key = "long", placeholder = LONG)
                }
            }
        }
        // What a placeholder is laid out in reads as its largest size, whatever size it is set in.
        val style = onNodeWithText(LONG, useUnmergedTree = true).textLayout().layoutInput.style
        assertEquals(LARGE.fontSize, style.fontSize)
        assertEquals(body.fontWeight, style.fontWeight)
        assertEquals(FontWeight.Medium, field("typed").textLayout().layoutInput.style.fontWeight)
        // As tall as the letters typed, and on their line.
        val typed = pixelsOf("typed").ink()
        val short = pixelsOf("short").ink()
        assertEquals(typed.top to typed.bottom, short.top to short.bottom, "the placeholder's letters, against $typed")
        val pixels = pixelsOf("long")
        val long = pixels.ink()
        assertTrue(long.height < short.height, "the long placeholder is $long, as tall as the short one at $short")
        pixels.assertFillsTheRoom(long, "the long placeholder", letters = LONG.length)
        // It stays in the middle of the text's line, as a text set smaller does.
        val moved = abs((long.top + long.bottom) - (short.top + short.bottom)) / 2f
        assertTrue(moved <= 1f, "the long placeholder is at $long, $moved off the line of the short one at $short")
    }

    /** What is fitted is what is shown, whichever text field is underneath: not the text that is held. */
    @Test
    fun the_text_is_fitted_as_it_is_shown() = runComposeUiTest {
        setContent {
            TestTheme {
                OnAPage {
                    PantrixFilledAutoResizeTextField(
                        state = rememberTextFieldState(SHORT),
                        modifier = Modifier.width(BOX),
                        textStyle = LARGE,
                        outputTransformation = WithManyZerosAfter,
                        tagKey = "state"
                    )
                    PantrixFilledAutoResizeTextField(
                        value = SHORT,
                        onValueChange = {},
                        modifier = Modifier.width(BOX),
                        textStyle = LARGE,
                        visualTransformation = ShownWithManyZerosAfter,
                        tagKey = "value"
                    )
                }
            }
        }
        listOf("state", "value").forEach { key ->
            val layout = field(key).textLayout()
            assertEquals(LONG, layout.layoutInput.text.text)
            assertTrue(layout.layoutInput.style.fontSize < LARGE.fontSize, "$key is set in its largest size")
            assertTrue(layout.multiParagraph.maxIntrinsicWidth <= ROOM_PX, "$key is laid out wider than its room")
        }
    }

    /** The filled field grows with its text as the text field does, and this one does not. */
    @Test
    fun the_box_keeps_its_width_whatever_its_text() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixFilledTextField(state = rememberTextFieldState(VERY_LONG), tagKey = "plain")
                    PantrixFilledAutoResizeTextField(state = rememberTextFieldState(VERY_LONG), tagKey = "bare")
                    PantrixFilledAutoResizeTextField(
                        value = VERY_LONG,
                        onValueChange = {},
                        label = "Amount",
                        leadingIcon = { SlotIcon() },
                        showClearButton = true,
                        tagKey = "slots"
                    )
                }
            }
        }
        val plain = onNodeWithTag("FilledTextField_plain").getUnclippedBoundsInRoot()
        assertTrue(plain.right - plain.left > ANDROID.minWidth, "the text is too short to widen a text field")
        field("bare").assertWidthIsEqualTo(ANDROID.minWidth)
        field("slots").assertWidthIsEqualTo(ANDROID.minWidth)
    }

    /**
     * The overloads are one component: the same box around the same text is the same pixels whichever text field is
     * underneath, while the text fits, where it is drawn smaller and where it scrolls at its smallest.
     */
    @Test
    fun the_field_of_a_value_and_a_form_s_field_are_drawn_as_the_field_on_a_state_is() = runComposeUiTest {
        val texts = listOf(SHORT, LONG, VERY_LONG)
        setContent {
            TestTheme {
                OnAPage {
                    texts.forEach { text ->
                        val length = text.length
                        Amount(rememberTextFieldState(text), key = "state_$length", label = "Amount")
                        PantrixFilledAutoResizeTextField(
                            value = text,
                            onValueChange = {},
                            modifier = Modifier.width(BOX),
                            label = "Amount",
                            textStyle = LARGE,
                            tagKey = "value_$length"
                        )
                        PantrixFilledAutoResizeTextField(
                            field = rememberFormState().field("form_$length", initial = text),
                            modifier = Modifier.width(BOX),
                            label = "Amount",
                            textStyle = LARGE
                        )
                    }
                }
            }
        }
        texts.map { it.length }.forEach { length ->
            val onAState = pixelsOf("state_$length")
            assertSamePixels(onAState, pixelsOf("value_$length"), "a field of a value that holds $length letters")
            assertSamePixels(onAState, pixelsOf("form_$length"), "a form's field that holds $length letters")
        }
    }

    @Test
    fun the_field_of_a_value_asks_its_caller_and_keeps_its_limit() = runComposeUiTest {
        var amount by mutableStateOf("")
        val asked = mutableListOf<String>()
        setContent {
            TestTheme {
                PantrixFilledAutoResizeTextField(
                    value = amount,
                    onValueChange = {
                        asked += it
                        if (it.all(Char::isDigit)) amount = it
                    },
                    label = "Amount",
                    showClearButton = true,
                    maxLength = 4,
                    tagKey = "amount"
                )
            }
        }
        field("amount").performTextInput("12")
        assertEquals("12", amount)
        // A change the caller does not take is not shown.
        field("amount").performTextInput("a")
        assertEquals("12", field("amount").textLayout().layoutInput.text.text)
        // An edit that passes the limit is turned down before the caller is asked.
        field("amount").performTextInput("345")
        assertEquals(listOf("12", "12a"), asked)
        onNodeWithText("2/4", useUnmergedTree = true).assertExists()
        // The clear button asks for an empty text.
        onNodeWithTag("FilledAutoResizeTextFieldClear_amount").performClick()
        assertEquals("", amount)
    }

    @Test
    fun typing_goes_into_the_state_and_the_field_reports_under_its_own_name() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val state = TextFieldState()
        setContent {
            TestTheme(analytics = analytics) {
                TestScope("Transfer") {
                    PantrixFilledAutoResizeTextField(
                        state = state,
                        label = "Amount",
                        showClearButton = true,
                        maxLength = 4,
                        tagKey = "amount"
                    )
                }
            }
        }
        onNodeWithTag("Transfer.FilledAutoResizeTextField_amount").performTextInput("1250")
        assertEquals("1250", state.text.toString())
        // The limit holds: an edit that would pass it is turned down.
        onNodeWithTag("Transfer.FilledAutoResizeTextField_amount").performTextInput("9")
        assertEquals("1250", state.text.toString())
        onNodeWithTag("Transfer.FilledAutoResizeTextFieldClear_amount").performClick()
        assertEquals("", state.text.toString())
        // Where the user went and what they did, and never what they typed.
        assertEquals(listOf("focus", "clear"), analytics.events.map { it.action })
        assertEquals(setOf("FilledAutoResizeTextField"), analytics.events.map { it.component }.toSet())
        assertEquals(
            setOf<String?>("Transfer.FilledAutoResizeTextField_amount"),
            analytics.events.map { it.testTag }.toSet()
        )
    }

    @Test
    fun a_form_s_field_gives_the_text_its_error_and_its_name() = runComposeUiTest {
        lateinit var amount: FormField<String>
        setContent {
            TestTheme {
                val form = rememberFormState()
                amount = form.field("amount", initial = "", Rules.notBlank("Enter an amount"))
                Column {
                    PantrixFilledAutoResizeTextField(field = amount, label = "Amount", supportingText = "In lira")
                    PantrixFilledTextField(field = form.field("note", initial = ""), label = "Note")
                }
            }
        }
        // The field's id is the tag. Typing reaches the field, and a change made to the field reaches the screen.
        field("amount").performTextInput("1250")
        waitForIdle()
        assertEquals("1250", amount.value)
        amount.reset("")
        waitForIdle()
        assertEquals("", field("amount").textLayout().layoutInput.text.text)
        // An error shows when the user has left the field, in the place of the help.
        field("amount").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
        field("amount").assert(hasText("In lira"))
        onNodeWithTag("FilledTextField_note").performClick()
        assertEquals("Enter an amount", amount.error)
        field("amount").assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Enter an amount"))
        field("amount").assert(hasText("Enter an amount")).assert(!hasText("In lira"))
    }

    @Test
    fun the_keyboard_action_submits_the_form_or_sends_the_focus_to_its_first_error() = runComposeUiTest {
        var sent = 0
        setContent {
            TestTheme {
                val form = rememberFormState()
                Column {
                    PantrixFilledAutoResizeTextField(
                        field = form.field("iban", initial = "", Rules.notBlank("Enter an IBAN")),
                        form = form,
                        label = "IBAN",
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )
                    // No action is named: a field that submits a form is given Done.
                    PantrixFilledAutoResizeTextField(
                        field = form.field("amount", initial = ""),
                        form = form,
                        label = "Amount"
                    )
                    PantrixButton(text = "Send", onClick = { sent++ }, form = form, tagKey = "send")
                }
            }
        }
        // Next moves the focus on, as it does from any field, and submits nothing.
        field("iban").performClick()
        field("iban").performImeAction()
        field("amount").assertIsFocused()
        assertEquals(0, sent)
        field("amount").assert(SemanticsMatcher.expectValue(SemanticsProperties.ImeAction, ImeAction.Done))
        field("amount").performImeAction()
        field("iban").assertIsFocused()
        assertEquals(0, sent)
        field("iban").performTextInput("TR00")
        field("amount").performImeAction()
        assertEquals(1, sent)
    }

    @Test
    fun a_disabled_field_on_a_state_takes_no_focus_and_a_read_only_one_takes_it_and_no_typing() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixFilledAutoResizeTextField(state = rememberTextFieldState(), tagKey = "other")
                    PantrixFilledAutoResizeTextField(
                        state = rememberTextFieldState("kept"),
                        enabled = false,
                        tagKey = "off"
                    )
                    PantrixFilledAutoResizeTextField(
                        state = rememberTextFieldState("kept"),
                        readOnly = true,
                        tagKey = "read"
                    )
                }
            }
        }
        assertNotTypedIntoWhenDisabledOrReadOnly()
    }

    @Test
    fun a_disabled_field_of_a_value_takes_no_focus_and_a_read_only_one_takes_it_and_no_typing() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixFilledAutoResizeTextField(value = "", onValueChange = {}, tagKey = "other")
                    PantrixFilledAutoResizeTextField(
                        value = "kept",
                        onValueChange = {},
                        enabled = false,
                        tagKey = "off"
                    )
                    PantrixFilledAutoResizeTextField(
                        value = "kept",
                        onValueChange = {},
                        readOnly = true,
                        tagKey = "read"
                    )
                }
            }
        }
        assertNotTypedIntoWhenDisabledOrReadOnly()
    }

    /** A caret blinks, so each field is looked at over a whole blink: it is drawn in at least one of the looks. */
    @Test
    fun the_caret_is_in_the_cursor_s_colour_and_in_the_error_s_while_the_field_is_in_error() = runComposeUiTest {
        setContent {
            TestTheme {
                OnAPage {
                    PantrixFilledAutoResizeTextField(
                        state = rememberTextFieldState(),
                        colors = CARETS,
                        tagKey = "state"
                    )
                    PantrixFilledAutoResizeTextField(value = "", onValueChange = {}, colors = CARETS, tagKey = "value")
                    PantrixFilledAutoResizeTextField(
                        state = rememberTextFieldState(),
                        error = true,
                        colors = CARETS,
                        tagKey = "state_in_error"
                    )
                    PantrixFilledAutoResizeTextField(
                        value = "",
                        onValueChange = {},
                        error = true,
                        colors = CARETS,
                        tagKey = "value_in_error"
                    )
                }
            }
        }
        listOf("state", "value").forEach { key ->
            field(key).performClick()
            assertCaret(key, CARETS.cursor)
            field("${key}_in_error").performClick()
            assertCaret("${key}_in_error", CARETS.error)
        }
    }

    /** Each overload hands what it is told to the text field it is around. */
    @Test
    @Suppress("LongMethod") // Each of the field's parameters, given and then read underneath.
    fun what_the_field_is_told_reaches_the_text_field_underneath() = runComposeUiTest {
        var searches = 0
        val onAState = MutableInteractionSource()
        val ofAValue = MutableInteractionSource()
        val ofAForm = MutableInteractionSource()
        val seen = mutableListOf<Pair<String, Interaction>>()
        val state = TextFieldState()
        var held by mutableStateOf("12")
        lateinit var bound: FormField<String>
        setContent {
            TestTheme {
                LaunchedEffect(Unit) { onAState.interactions.collect { seen += "state" to it } }
                LaunchedEffect(Unit) { ofAValue.interactions.collect { seen += "value" to it } }
                LaunchedEffect(Unit) { ofAForm.interactions.collect { seen += "form" to it } }
                bound = rememberFormState().field("form", initial = "")
                Column {
                    PantrixFilledAutoResizeTextField(
                        state = state,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        onKeyboardAction = { searches++ },
                        inputTransformation = NoSpaces,
                        outputTransformation = WithZerosAfter,
                        contentType = CARD,
                        contentDescription = "Card number",
                        tagKey = "state",
                        interactionSource = onAState
                    )
                    PantrixFilledAutoResizeTextField(
                        value = held,
                        onValueChange = { held = it },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { searches++ }),
                        visualTransformation = PasswordVisualTransformation(),
                        contentType = CARD,
                        contentDescription = "Card number",
                        tagKey = "value",
                        interactionSource = ofAValue
                    )
                    PantrixFilledAutoResizeTextField(
                        field = bound,
                        maxLength = LIMIT,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        onKeyboardAction = { searches++ },
                        inputTransformation = NoSpaces,
                        outputTransformation = WithZerosAfter,
                        contentType = CARD,
                        contentDescription = "Card number",
                        interactionSource = ofAForm
                    )
                }
            }
        }
        listOf("state", "value", "form").forEach { key ->
            field(key).assert(SemanticsMatcher.expectValue(SemanticsProperties.ImeAction, ImeAction.Search))
            field(key).assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentType, CARD))
            field(key).assertContentDescriptionEquals("Card number")
            field(key).performClick()
            field(key).performImeAction()
            assertTrue(seen.any { (from, what) -> from == key && what is FocusInteraction.Focus }, "$key: $seen")
        }
        assertEquals(OVERLOADS, searches)
        field("state").performTextInput("1 2")
        assertEquals("12", state.text.toString())
        // The form's field takes the caller's rule, then its limit, and shows its text as the caller has it shown.
        field("form").performTextInput("1 2")
        waitForIdle()
        assertEquals("12", bound.value)
        assertEquals("12$ZEROS_AFTER", field("form").textLayout().layoutInput.text.text)
        field("form").performTextInput("345")
        waitForIdle()
        assertEquals("12", bound.value)
        assertEquals("12$ZEROS_AFTER", field("state").textLayout().layoutInput.text.text)
        assertEquals(DOT.repeat(held.length), field("value").textLayout().layoutInput.text.text)
    }

    /** The field [key]. */
    private fun ComposeUiTest.field(key: String): SemanticsNodeInteraction =
        onNodeWithTag("FilledAutoResizeTextField_$key")

    /** The field [key] as it is drawn, with what is behind it. */
    private fun ComposeUiTest.pixelsOf(key: String): PixelMap = field(key).captureToImage().toPixelMap()

    /** Where the text [text] is: a label or a placeholder. */
    private fun ComposeUiTest.boundsOf(text: String): DpRect =
        onNodeWithText(text, useUnmergedTree = true).getUnclippedBoundsInRoot()

    /** The size the text [text] is laid out in. */
    private fun ComposeUiTest.sizeOf(text: String) =
        onNodeWithText(text, useUnmergedTree = true).textLayout().layoutInput.style.fontSize

    /** Half way down a text's bounds. */
    private val DpRect.middle: Dp get() = (top + bottom) / 2

    /** [actual] is [expected], give or take the pixel that halving an odd height leaves. */
    private fun assertNear(
        expected: Dp,
        actual: Dp,
        what: String
    ) {
        assertTrue(abs((actual - expected).value) <= SLACK.value, "$what is at $actual, not $expected")
    }

    /**
     * Of the fields `other`, `off` and `read`: the disabled one takes no focus from the one that has it, and the
     * read-only one takes it, since its text can still be selected and copied, and offers nothing to type with.
     */
    private fun ComposeUiTest.assertNotTypedIntoWhenDisabledOrReadOnly() {
        field("other").assert(SemanticsMatcher.keyIsDefined(SemanticsActions.SetText))
        field("off").assertIsNotEnabled()
        field("other").performClick()
        field("off").performClick()
        field("other").assertIsFocused()
        field("read").assert(SemanticsMatcher.keyNotDefined(SemanticsActions.SetText))
        field("read").performClick()
        field("read").assertIsFocused()
    }

    /** The caret of the field [key], which has the focus and no text, is drawn in [color]. */
    private fun ComposeUiTest.assertCaret(
        key: String,
        color: Color
    ) {
        val drawn = (0 until LOOKS_IN_A_BLINK).any { look ->
            if (look > 0) advanceTimeBy(BETWEEN_LOOKS_MS)
            val pixels = pixelsOf(key)
            val inside = IntRect(INSIDE_PX, INSIDE_PX, pixels.width - INSIDE_PX, pixels.height - INSIDE_PX)
            pixels.boundsOf(color, within = inside) != null
        }
        assertTrue(drawn, "no caret in $color in the field $key")
    }

    /** Sets the text in code, as a paste or a view model would, and waits for it to be drawn. */
    private fun ComposeUiTest.setText(
        state: TextFieldState,
        text: String
    ) {
        runOnIdle { state.setTextAndPlaceCursorAtEnd(text) }
        waitForIdle()
    }
}

/**
 * Where the text is drawn in a field with no label, nothing under its box and no slot in it: what is not the box's
 * fill, inside the box's edge and between the ends of its paddings.
 */
private fun PixelMap.ink(): IntRect {
    val within = IntRect(
        left = PADDING_PX - GLYPH_SLACK_PX,
        top = UNDER_THE_EDGE_PX,
        right = width - PADDING_PX + GLYPH_SLACK_PX,
        bottom = height - UNDER_THE_EDGE_PX
    )
    return assertNotNull(boundsOfAnythingBut(fill(), within), "no text is drawn")
}

/**
 * [ink], a text of [letters] letters set in the largest size that fits, runs from one end of the room to the other,
 * and nothing is drawn over the padding past the room's end.
 *
 * A letter is a whole number of pixels wide where the platform draws it so, and then no size makes a text exactly as
 * wide as its room: it is as short of the room's end as its letters are of their share of it, a pixel a letter at
 * the most.
 */
private fun PixelMap.assertFillsTheRoom(
    ink: IntRect,
    what: String,
    letters: Int
) {
    val start = PADDING_PX
    val end = width - PADDING_PX
    assertTrue(ink.left <= start + GLYPH_SLACK_PX, "$what starts at $ink, past the room's start at $start")
    assertTrue(ink.right >= end - GLYPH_SLACK_PX - letters, "$what ends at $ink, short of the room's end at $end")
    // Between the box's round corners, where only its fill should be.
    val padding = IntRect(
        left = end + GLYPH_SLACK_PX,
        top = PAST_THE_CORNER_PX,
        right = width - UNDER_THE_EDGE_PX,
        bottom = height - PAST_THE_CORNER_PX
    )
    assertNull(boundsOfAnythingBut(fill(), padding), "$what is drawn past its room, which ends at $end")
}

/** The box's fill: what is under the middle of its top edge, above any text. */
private fun PixelMap.fill(): Color = this[width / 2, UNDER_THE_EDGE_PX]

/** A state a field can be in, for the two filled fields to be drawn in side by side. */
@Suppress("LongParameterList") // One for each thing a field can be told that changes how it is drawn.
private class FilledLook(
    val name: String,
    val text: String = "1250",
    val placeholder: String? = null,
    val enabled: Boolean = true,
    val readOnly: Boolean = false,
    val error: Boolean = false,
    val counted: Boolean = true,
    val labelled: Boolean = true,
    val style: FilledTextFieldStyle? = null,
    val colors: FilledTextFieldColors? = null
)

/** The filled text field in [look], with every part a field has around its text. */
@Composable
private fun Plain(
    look: FilledLook,
    key: String
) {
    PantrixFilledTextField(
        state = rememberTextFieldState(look.text),
        modifier = Modifier.width(PAIR),
        enabled = look.enabled,
        readOnly = look.readOnly,
        label = "Amount".takeIf { look.labelled },
        placeholder = look.placeholder,
        supportingText = "In lira",
        error = look.error,
        leadingIcon = { SlotIcon() },
        trailingIcon = { SlotIcon() },
        showClearButton = true,
        maxLength = 12,
        showCharacterCount = look.counted,
        style = look.style,
        colors = look.colors,
        tagKey = key
    )
}

/** The filled field that shrinks its text on a state in [look], with the same parts around a text that fits. */
@Composable
private fun OnAState(
    look: FilledLook,
    key: String
) {
    PantrixFilledAutoResizeTextField(
        state = rememberTextFieldState(look.text),
        modifier = Modifier.width(PAIR),
        enabled = look.enabled,
        readOnly = look.readOnly,
        label = "Amount".takeIf { look.labelled },
        placeholder = look.placeholder,
        supportingText = "In lira",
        error = look.error,
        leadingIcon = { SlotIcon() },
        trailingIcon = { SlotIcon() },
        showClearButton = true,
        maxLength = 12,
        showCharacterCount = look.counted,
        style = look.style,
        colors = look.colors,
        tagKey = key
    )
}

/** The same field of a value and a callback. */
@Composable
private fun OfAValue(
    look: FilledLook,
    key: String
) {
    PantrixFilledAutoResizeTextField(
        value = look.text,
        onValueChange = {},
        modifier = Modifier.width(PAIR),
        enabled = look.enabled,
        readOnly = look.readOnly,
        label = "Amount".takeIf { look.labelled },
        placeholder = look.placeholder,
        supportingText = "In lira",
        error = look.error,
        leadingIcon = { SlotIcon() },
        trailingIcon = { SlotIcon() },
        showClearButton = true,
        maxLength = 12,
        showCharacterCount = look.counted,
        style = look.style,
        colors = look.colors,
        tagKey = key
    )
}

/** The same field bound to a form's field, whose id is its key. */
@Composable
private fun OfAForm(
    look: FilledLook,
    key: String
) {
    PantrixFilledAutoResizeTextField(
        field = rememberFormState().field(key, initial = look.text),
        modifier = Modifier.width(PAIR),
        enabled = look.enabled,
        readOnly = look.readOnly,
        label = "Amount".takeIf { look.labelled },
        placeholder = look.placeholder,
        supportingText = "In lira",
        leadingIcon = { SlotIcon() },
        trailingIcon = { SlotIcon() },
        showClearButton = true,
        maxLength = 12,
        showCharacterCount = look.counted,
        style = look.style,
        colors = look.colors
    )
}

/** A field in the large style and [BOX] wide, with nothing under its box or in it but its text and its label. */
@Composable
private fun Amount(
    state: TextFieldState,
    key: String = "amount",
    label: String? = null,
    placeholder: String? = null,
    colors: FilledTextFieldColors? = null
) {
    PantrixFilledAutoResizeTextField(
        state = state,
        modifier = Modifier.width(BOX),
        label = label,
        placeholder = placeholder,
        textStyle = LARGE,
        colors = colors,
        tagKey = key
    )
}

/** A column on a colour no part of a field has, so that what is behind a field is known. */
@Composable
private fun OnAPage(content: @Composable () -> Unit) {
    Column(Modifier.background(PAGE)) { content() }
}

/** An icon at the size the platform's slot is made for. */
@Composable
private fun SlotIcon() {
    PantrixIcon(
        imageVector = PantrixIcons.Search,
        contentDescription = null,
        size = PantrixTheme.style(FilledTextFieldStyle).iconSize
    )
}

/** The overloads a field has, and a limit short enough to be passed in a few keys. */
private const val OVERLOADS = 3
private const val LIMIT = 4

/** What a field that holds a card's number tells the platform it holds. */
private val CARD = ContentType.CreditCardNumber

/** A rule of a caller's own: spaces are taken out of what is typed. */
private val NoSpaces = InputTransformation {
    val typed = asCharSequence().toString()
    if (' ' in typed) replace(0, length, typed.replace(" ", ""))
}

/** Zeros drawn after the text and never part of it, as an amount's decimals might be. */
private const val ZEROS_AFTER = ",00"
private val WithZerosAfter = OutputTransformation { append(ZEROS_AFTER) }

/** As many zeros after the short text as make it the long one, shown and never held. */
private val MANY_ZEROS_AFTER = "0".repeat(11)
private val WithManyZerosAfter = OutputTransformation { append(MANY_ZEROS_AFTER) }
private val ShownWithManyZerosAfter = VisualTransformation { text ->
    TransformedText(AnnotatedString(text.text + MANY_ZEROS_AFTER), ShownAfter(text.length))
}

/** Where the caret goes in a text shown with more after it: nowhere past what is held. */
private class ShownAfter(private val held: Int) : OffsetMapping {
    override fun originalToTransformed(offset: Int): Int = offset

    override fun transformedToOriginal(offset: Int): Int = offset.coerceAtMost(held)
}

/** The character a password's transformation draws each character as. */
private const val DOT = "\u2022"

/**
 * The Android preset, which the tests that measure a field are drawn in. What is expected is worked out from the
 * style's own values, so these tests hold where the layout puts things for any numbers.
 */
private val ANDROID = FilledTextFieldStyle.preset

/** A box narrower than the style's least, so that a few letters of a large text fill it. A dp is a pixel here. */
private val BOX = 240.dp
private const val BOX_PX = 240

/** The width of each of the four fields that stand side by side, which leaves a short text room between its slots. */
private val PAIR = 200.dp
private val PADDING_PX = ANDROID.horizontalPadding.value.toInt()
private val ROOM_PX = BOX_PX - PADDING_PX * 2

/** The footnote role, which the label is set in above the text, and the body role, which it is at rest. */
private val FOOTNOTE_SIZE = 12.sp
private val BODY_SIZE = 16.sp
private val LABEL_LINE = 16.dp

/** A style twice the body's size, and one whose line is far taller than any font makes a line of its size. */
private val LARGE = TextStyle(fontSize = 32.sp, lineHeight = 38.sp)
private val TALL_LINE_HEIGHT = 60.dp
private val TALL_LINE = TextStyle(fontSize = 20.sp, lineHeight = 60.sp)

/**
 * A text that fits the box in the large style, one that fits it at more than the smallest size and less than all of
 * it, whatever the platform's font, and one that does not fit at the smallest.
 */
private const val SHORT = "000"
private val LONG = "0".repeat(14)
private val VERY_LONG = "0".repeat(40)
private val SHARES_OF_A_LONG_TEXT = 0.45f..0.9f

/** The page behind the fields. */
private val PAGE = Color(0xFFFFE0B2)

/** A colour for each part of a field, unlike the theme's, so that a part the other field drew otherwise shows. */
private val OWN = FilledTextFieldColors(
    container = Color(0xFFFFF8E1),
    text = Color(0xFF1B5E20),
    label = Color(0xFF0D47A1),
    placeholder = Color(0xFF8D6E63),
    supportingText = Color(0xFF455A64),
    icon = Color(0xFF827717)
)

/** A style of a caller's own, which changes where the box's edges and its text are. */
private val TALLER_AND_ROOMIER = FilledTextFieldStyle(height = 64.dp, horizontalPadding = 20.dp)

/** The states the two filled fields are compared in. */
private val LOOKS = listOf(
    FilledLook("at rest"),
    FilledLook("that is empty", text = "", placeholder = "0"),
    FilledLook("that is empty and has no label", text = "", placeholder = "0", labelled = false),
    FilledLook("in error", error = true),
    FilledLook("that is disabled", enabled = false),
    FilledLook("that is read only", readOnly = true),
    FilledLook("that keeps its count to itself", counted = false),
    FilledLook("in a style and colours of its own", style = TALLER_AND_ROOMIER, colors = OWN)
)

/** Give or take the pixel that halving an odd height leaves. */
private val SLACK = 1.dp

/** A caret's colour and an error's that no other part of a field is drawn in. */
private val CARETS = FilledTextFieldColors(cursor = Color(0xFF00B8D4), error = Color(0xFFE65100))

/** Far enough in from the field's edge to be past the box's edge and the curve of its corners. */
private const val INSIDE_PX = 6

/** A blink is a second, the caret drawn for half of it: four looks a quarter of a second apart catch it. */
private const val LOOKS_IN_A_BLINK = 4
private const val BETWEEN_LOOKS_MS = 250L

/** How far a glyph's own edge can be from where its letter starts or ends, at the large size. */
private const val GLYPH_SLACK_PX = 3

/** What rounding a height to whole pixels leaves, at either edge. */
private const val HEIGHT_SLACK_PX = 1.5f

/** Past the box's outline, and past the curve of its corners. */
private const val UNDER_THE_EDGE_PX = 3
private const val PAST_THE_CORNER_PX = 20
