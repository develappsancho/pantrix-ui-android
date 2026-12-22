package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.inputs.filledautoresizetextfield.PantrixFilledAutoResizeTextField
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldColors
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldStyle
import com.pantrixui.android.components.inputs.filledtextfield.PantrixFilledTextField
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.iconsize.toDp
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The filled text field that shrinks its text holds several lines when it is told to, in the filled text field's
 * box of several lines: up to the most of its lines the two are the same pixels. Past them the box keeps its height
 * and the text is set smaller, and at its smallest size it scrolls and shows how far. How a text of several lines is
 * fitted is the other shrinking field's own, and `AutoResizeTextFieldLinesTest` holds it.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FilledAutoResizeTextFieldLinesTest {
    @Test
    fun a_text_that_fits_its_lines_is_drawn_as_the_filled_text_field_draws_it() = runComposeUiTest {
        setContent {
            TestTheme {
                OnAPage {
                    NOTES.forEachIndexed { index, note ->
                        Row {
                            Plain(note, "$index")
                            OnAState(note, "state_$index")
                            OfAValue(note, "value_$index")
                            // A form's field is in error when its field is, and is told of no error of its own.
                            if (!note.error) OfAForm(note, "form_$index")
                        }
                    }
                }
            }
        }
        NOTES.forEachIndexed { index, note ->
            val plain = onNodeWithTag("FilledTextField_$index").captureToImage().toPixelMap()
            assertSamePixels(plain, pixelsOf("state_$index"), "a field on a state ${note.name}")
            assertSamePixels(plain, pixelsOf("value_$index"), "a field of a value ${note.name}")
            if (!note.error) assertSamePixels(plain, pixelsOf("form_$index"), "a form's field ${note.name}")
        }
    }

    @Test
    fun past_the_most_of_its_lines_a_text_is_set_smaller_and_its_box_keeps_its_height() = runComposeUiTest {
        val state = TextFieldState(GROUP)
        setContent { TestTheme { OnAPage { Note(state, label = "Note") } } }
        val oneLine = field("note").getUnclippedBoundsInRoot()
        setText(state, groups(2))
        val full = field("note").textLayout()
        assertEquals(LARGE.fontSize, full.fontSize())
        assertEquals(2, full.lineCount, "two groups stand on a line, which tests nothing")
        val box = field("note").getUnclippedBoundsInRoot()
        assertTrue(box.height > oneLine.height, "a box of two lines is ${box.height} tall, of one ${oneLine.height}")
        val most = full.size.height
        setText(state, groups(4))
        val fitted = field("note").textLayout()
        val share = fitted.fontSize().value / LARGE.fontSize.value
        assertTrue(share in SHARES_OF_A_LONG_TEXT, "four groups are set in $share of their size, which tests nothing")
        assertEquals(box, field("note").getUnclippedBoundsInRoot(), "the box around a text that is set smaller")
        assertTrue(fitted.size.height <= most, "the text is ${fitted.size.height} tall in a place of $most")
        assertNull(pixelsOf("note").underTheRoom(), "the text is drawn under its room")
        setText(state, GROUP)
        assertEquals(LARGE.fontSize, field("note").textLayout().fontSize())
        assertEquals(oneLine, field("note").getUnclippedBoundsInRoot(), "the box around the text, short again")
    }

    /**
     * A height the field is given comes before its lines, in a filled box as in the other: the box is that tall
     * around one line, the text keeps its size for as many lines as the box holds under the label's line, and is
     * set smaller past that.
     */
    @Test
    fun a_height_the_field_is_given_takes_the_place_of_its_lines() = runComposeUiTest {
        val state = TextFieldState(GROUP)
        setContent {
            TestTheme {
                OnAPage {
                    PantrixFilledAutoResizeTextField(
                        state = state,
                        modifier = Modifier.width(BOX).height(TALL),
                        label = "Note",
                        textStyle = LARGE,
                        lineLimits = UP_TO_TWO,
                        tagKey = "tall"
                    )
                }
            }
        }
        val room = (TALL - ANDROID.verticalPadding * 2 - LABEL_LINE).value.toInt()
        assertEquals(TALL, field("tall").getUnclippedBoundsInRoot().height, "the height of the box around one line")
        setText(state, groups(FOUR_LINES))
        val four = field("tall").textLayout()
        assertEquals(LARGE.fontSize, four.fontSize(), "the size of four lines in a box that holds them")
        assertEquals(FOUR_LINES, four.lineCount, "the lines of four groups")
        assertTrue(four.multiParagraph.height <= room, "four lines are ${four.multiParagraph.height} tall in $room")
        setText(state, groups(FOUR_LINES * 2))
        val eight = field("tall").textLayout()
        val share = eight.fontSize().value / LARGE.fontSize.value
        assertTrue(share in SHARES_OF_A_LONG_TEXT, "eight groups are set in $share of their size, which tests nothing")
        assertTrue(eight.multiParagraph.height <= room, "eight groups are ${eight.multiParagraph.height} tall in $room")
        assertEquals(TALL, field("tall").getUnclippedBoundsInRoot().height, "the height of the box around eight")
        assertNull(pixelsOf("tall").underTheRoom(), "the text is drawn under its room")
    }

    /**
     * A text that is set smaller is all in its box, and shows no bar. At its smallest size it runs past the box,
     * scrolls inside it, and shows how far it is scrolled.
     */
    @Test
    fun at_its_smallest_size_a_text_of_several_lines_scrolls_and_shows_how_far() = runComposeUiTest {
        lateinit var colors: PantrixColors
        val state = TextFieldState(groups(4))
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                OnAPage { Note(state, label = "Note", minFontSize = HALF_THE_SIZE) }
            }
        }
        val box = field("note").getUnclippedBoundsInRoot()
        val fill = pixelsOf("note").fill()
        assertTrue(field("note").textLayout().fontSize() > HALF_THE_SIZE, "four groups are at their smallest size")
        assertClose(fill, pixelsOf("note").besideTheText(), "beside a text that is set smaller and fits")
        setText(state, groups(40))
        assertEquals(HALF_THE_SIZE, field("note").textLayout().fontSize())
        assertEquals(box, field("note").getUnclippedBoundsInRoot(), "the box around a text at its smallest size")
        val pixels = pixelsOf("note")
        assertNull(pixels.underTheRoom(), "a text at its smallest size is drawn under its room")
        assertClose(colors.borderStrong, pixels.besideTheText(), "beside a text that runs past its box")
    }

    /**
     * The overloads are one component: the same box around the same text is the same pixels whichever text field is
     * underneath, while the text fits its lines, where it is set smaller and where it scrolls at its smallest.
     */
    @Test
    fun the_field_of_a_value_and_a_form_s_field_are_drawn_as_the_field_on_a_state_is() = runComposeUiTest {
        val texts = listOf(groups(2), groups(4), groups(40))
        setContent {
            TestTheme {
                OnAPage {
                    texts.forEach { text ->
                        val length = text.length
                        Row {
                            Note(rememberTextFieldState(text), key = "state_$length", label = "Note")
                            PantrixFilledAutoResizeTextField(
                                value = text,
                                onValueChange = {},
                                modifier = Modifier.width(BOX),
                                label = "Note",
                                textStyle = LARGE,
                                singleLine = false,
                                maxLines = MOST_LINES,
                                tagKey = "value_$length"
                            )
                            PantrixFilledAutoResizeTextField(
                                field = rememberFormState().field("form_$length", initial = text),
                                modifier = Modifier.width(BOX),
                                label = "Note",
                                textStyle = LARGE,
                                lineLimits = UP_TO_TWO
                            )
                        }
                    }
                }
            }
        }
        texts.map { it.length }.forEach { length ->
            val onAState = pixelsOf("state_$length")
            // The field of a value does not tell how far its text is scrolled, so the bar is the field on a state's:
            // the two are alike up to the room the bar stands in.
            val ofAValue = pixelsOf("value_$length")
            val different = (0 until onAState.height).count { y ->
                (0 until onAState.width - PADDING_PX).any { x -> !ofAValue[x, y].isCloseTo(onAState[x, y]) }
            }
            assertEquals(0, different, "the rows that differ in a field of a value that holds $length letters")
            assertSamePixels(onAState, pixelsOf("form_$length"), "a form's field that holds $length letters")
        }
    }

    /** A style whose size and line are shares of the size around it has no size to shrink from: it is left alone. */
    @Test
    fun a_style_in_em_is_set_as_it_is() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixFilledAutoResizeTextField(
                    state = rememberTextFieldState(groups(4)),
                    modifier = Modifier.width(BOX),
                    label = "Note",
                    textStyle = TextStyle(fontSize = 2.em, lineHeight = 1.5.em),
                    lineLimits = UP_TO_TWO,
                    tagKey = "relative"
                )
            }
        }
        val style = field("relative").textLayout().layoutInput.style
        assertEquals(2.em to 1.5.em, style.fontSize to style.lineHeight)
    }

    /**
     * The placeholder is set as a text is: in the text's size while it fits the box's lines, and smaller where it
     * does not, in a box as tall as the one a text makes.
     */
    @Test
    fun the_placeholder_is_set_smaller_to_fit_the_box_s_lines() = runComposeUiTest {
        setContent {
            TestTheme {
                OnAPage {
                    Row {
                        Note(rememberTextFieldState(groups(2)), key = "typed_fits")
                        Note(rememberTextFieldState(), key = "shown_fits", placeholder = groups(2))
                    }
                    Row {
                        Note(rememberTextFieldState(groups(4)), key = "typed_long")
                        Note(rememberTextFieldState(), key = "shown_long", placeholder = groups(4))
                    }
                    Note(rememberTextFieldState(), key = "longest", placeholder = groups(40))
                }
            }
        }
        val box = field("typed_fits").getUnclippedBoundsInRoot().height
        listOf("shown_fits", "typed_long", "shown_long", "longest").forEach { key ->
            assertEquals(box, field(key).getUnclippedBoundsInRoot().height, "the height of the box of $key")
            assertNull(pixelsOf(key).underTheRoom(), "$key is drawn under its room")
        }
        // Two lines at the text's size are as tall typed as shown, and four groups are set smaller in both.
        val fits = pixelsOf("shown_fits").ink()
        assertEquals(pixelsOf("typed_fits").ink().height, fits.height, "the height of a placeholder that fits")
        val long = pixelsOf("shown_long").ink()
        assertTrue(long.height < fits.height - GLYPH_SLACK_PX, "a long placeholder is $long, as tall as one at $fits")
        val typed = pixelsOf("typed_long").ink()
        assertTrue(abs(typed.height - long.height) <= A_LINE_S_SLACK_PX, "a placeholder at $long, its text at $typed")
    }

    /**
     * The label rests where it would in a box of one line of the text's style, and its line is above the text's:
     * a box of several lines is read from its first line, whatever style its text is in.
     */
    @Test
    fun the_label_rests_where_it_would_in_a_box_of_one_line_of_the_text_s_style() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Note(rememberTextFieldState(), label = "Note", lines = TWO_TALL)
                    PantrixFilledAutoResizeTextField(
                        state = rememberTextFieldState(),
                        modifier = Modifier.width(BOX),
                        label = "Line",
                        textStyle = LARGE,
                        tagKey = "line"
                    )
                }
            }
        }
        val box = field("note").getUnclippedBoundsInRoot()
        val oneLine = field("line").getUnclippedBoundsInRoot().height
        assertTrue(box.height > oneLine, "a box of two lines is ${box.height} tall, and one of a line $oneLine")
        assertNear(box.top + oneLine / 2, middleOf("Note"), "the middle of the label at rest")
        field("note").performClick()
        assertNear(box.top + ANDROID.verticalPadding + LABEL_LINE / 2, middleOf("Note"), "the middle of the label")
    }

    /**
     * It is a field of several lines to the keyboard too: Enter starts a new line, Tab moves the focus on, and in a
     * form it is given no action to submit with.
     */
    @Test
    fun enter_starts_a_new_line_and_tab_moves_the_focus_on() = runComposeUiTest {
        val state = TextFieldState()
        var sent = 0
        setContent {
            TestTheme {
                val form = rememberFormState()
                Column {
                    Note(state, label = "Note")
                    PantrixFilledAutoResizeTextField(
                        field = form.field("form", initial = ""),
                        form = form,
                        lineLimits = UP_TO_TWO
                    )
                    PantrixFilledAutoResizeTextField(
                        field = form.field("named", initial = ""),
                        form = form,
                        lineLimits = UP_TO_TWO,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                    )
                    PantrixFilledAutoResizeTextField(field = form.field("line", initial = ""), form = form)
                    PantrixButton(text = "Send", onClick = { sent++ }, form = form, tagKey = "send")
                }
            }
        }
        field("note").performClick()
        field("note").performTextInput("0\n0")
        assertEquals("0\n0", state.text.toString())
        assertEquals(2, field("note").textLayout().lineCount)
        field("note").performKeyInput { pressKey(Key.Tab) }
        field("form").assertIsFocused()
        assertEquals("0\n0", state.text.toString())
        field("form").assert(SemanticsMatcher.expectValue(SemanticsProperties.ImeAction, ImeAction.Default))
        field("line").assert(SemanticsMatcher.expectValue(SemanticsProperties.ImeAction, ImeAction.Done))
        // An action a field of several lines names is the platform's to do, and submits nothing.
        field("named").performImeAction()
        assertEquals(0, sent)
        field("line").performImeAction()
        assertEquals(1, sent)
    }

    /** The lines a field is told of are followed when they change: a box that may grow taller has a larger text. */
    @Test
    fun lines_that_change_are_followed() = runComposeUiTest {
        var lines by mutableStateOf<TextFieldLineLimits>(UP_TO_TWO)
        setContent { TestTheme { OnAPage { Note(rememberTextFieldState(groups(4)), lines = lines) } } }
        val onTwo = field("note").textLayout().fontSize()
        val box = field("note").getUnclippedBoundsInRoot()
        assertTrue(onTwo < LARGE.fontSize, "four groups fit two lines as they are, which tests nothing")
        lines = TextFieldLineLimits.MultiLine(minHeightInLines = 1, maxHeightInLines = FOUR_LINES)
        waitForIdle()
        assertEquals(LARGE.fontSize, field("note").textLayout().fontSize())
        assertTrue(field("note").getUnclippedBoundsInRoot().height > box.height, "the box of four lines is no taller")
        lines = TextFieldLineLimits.SingleLine
        waitForIdle()
        assertEquals(1, field("note").textLayout().lineCount)
        assertTrue(field("note").textLayout().fontSize() < onTwo, "four groups on a line are no smaller than on two")
    }

    /** The middle of the text [text], which is a label's, from the top of the root. */
    private fun ComposeUiTest.middleOf(text: String): Dp {
        val bounds = onNodeWithText(text, useUnmergedTree = true).getUnclippedBoundsInRoot()
        return (bounds.top + bounds.bottom) / 2
    }

    private fun assertNear(
        expected: Dp,
        actual: Dp,
        what: String
    ) {
        assertTrue(abs((expected - actual).value) <= SLACK.value, "$what is at $actual, not at $expected")
    }

    /** The field [key]. */
    private fun ComposeUiTest.field(key: String): SemanticsNodeInteraction =
        onNodeWithTag("FilledAutoResizeTextField_$key")

    /** The field [key] as it is drawn, with what is behind it. */
    private fun ComposeUiTest.pixelsOf(key: String): PixelMap = field(key).captureToImage().toPixelMap()

    /** Sets the text in code, as a paste or a view model would, and waits for it to be drawn. */
    private fun ComposeUiTest.setText(
        state: TextFieldState,
        text: String
    ) {
        runOnIdle { state.setTextAndPlaceCursorAtEnd(text) }
        waitForIdle()
    }
}

/** The size a text is laid out in. */
private fun TextLayoutResult.fontSize(): TextUnit = layoutInput.style.fontSize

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
 * What is drawn over the padding at the bottom of the box, or null when nothing is: where a text that was not kept
 * to its place would run on. It looks between the box's round corners, where only the fill should be.
 */
private fun PixelMap.underTheRoom(): IntRect? {
    val padding = IntRect(
        left = PAST_THE_CORNER_PX,
        top = height - VERTICAL_PADDING_PX + GLYPH_SLACK_PX,
        right = width - PAST_THE_CORNER_PX,
        bottom = height - UNDER_THE_EDGE_PX
    )
    return boundsOfAnythingBut(fill(), padding)
}

/**
 * What is drawn in the room between the text and the box's end, a little way down the text of a field with a label:
 * the bar's place.
 */
private fun PixelMap.besideTheText(): Color {
    val x = width - PADDING_PX / 2
    val y = VERTICAL_PADDING_PX + LABEL_LINE.value.toInt() + UNDER_THE_EDGE_PX
    return this[x, y]
}

/** The box's fill: what is under the middle of its top edge, above any text. */
private fun PixelMap.fill(): Color = this[width / 2, UNDER_THE_EDGE_PX]

/** A field of several lines in a state it can be in, for the two filled fields to be drawn in side by side. */
private class FilledNoteLook(
    val name: String,
    val text: String,
    val lines: TextFieldLineLimits.MultiLine = UP_TO_THREE,
    val placeholder: String? = null,
    val enabled: Boolean = true,
    val error: Boolean = false,
    val labelled: Boolean = true
)

/** The filled text field in [look], with every part a field has around its text. */
@Composable
private fun Plain(
    look: FilledNoteLook,
    key: String
) {
    PantrixFilledTextField(
        state = rememberTextFieldState(look.text),
        modifier = Modifier.width(PAIR),
        enabled = look.enabled,
        label = "Note".takeIf { look.labelled },
        placeholder = look.placeholder,
        supportingText = "For the courier",
        error = look.error,
        leadingIcon = { SlotIcon() },
        showClearButton = true,
        maxLength = LIMIT,
        lineLimits = look.lines,
        tagKey = key
    )
}

/** The filled field that shrinks its text on a state in [look], with the same parts around a text that fits. */
@Composable
private fun OnAState(
    look: FilledNoteLook,
    key: String
) {
    PantrixFilledAutoResizeTextField(
        state = rememberTextFieldState(look.text),
        modifier = Modifier.width(PAIR),
        enabled = look.enabled,
        label = "Note".takeIf { look.labelled },
        placeholder = look.placeholder,
        supportingText = "For the courier",
        error = look.error,
        leadingIcon = { SlotIcon() },
        showClearButton = true,
        maxLength = LIMIT,
        lineLimits = look.lines,
        tagKey = key
    )
}

/** The same field of a value and a callback. */
@Composable
private fun OfAValue(
    look: FilledNoteLook,
    key: String
) {
    PantrixFilledAutoResizeTextField(
        value = look.text,
        onValueChange = {},
        modifier = Modifier.width(PAIR),
        enabled = look.enabled,
        label = "Note".takeIf { look.labelled },
        placeholder = look.placeholder,
        supportingText = "For the courier",
        error = look.error,
        leadingIcon = { SlotIcon() },
        showClearButton = true,
        maxLength = LIMIT,
        singleLine = false,
        minLines = look.lines.minHeightInLines,
        maxLines = look.lines.maxHeightInLines,
        tagKey = key
    )
}

/** The same field bound to a form's field, whose id is its key. */
@Composable
private fun OfAForm(
    look: FilledNoteLook,
    key: String
) {
    PantrixFilledAutoResizeTextField(
        field = rememberFormState().field(key, initial = look.text),
        modifier = Modifier.width(PAIR),
        enabled = look.enabled,
        label = "Note".takeIf { look.labelled },
        placeholder = look.placeholder,
        supportingText = "For the courier",
        leadingIcon = { SlotIcon() },
        showClearButton = true,
        maxLength = LIMIT,
        lineLimits = look.lines
    )
}

/**
 * A field of several lines with nothing under its box or in it but its text and its label: [BOX] wide, in the large
 * style, and from one line to two unless told.
 */
@Composable
private fun Note(
    state: TextFieldState,
    key: String = "note",
    label: String? = null,
    lines: TextFieldLineLimits = UP_TO_TWO,
    placeholder: String? = null,
    minFontSize: TextUnit = PantrixTheme.typography.footnote.fontSize,
    colors: FilledTextFieldColors? = null
) {
    PantrixFilledAutoResizeTextField(
        state = state,
        modifier = Modifier.width(BOX),
        label = label,
        placeholder = placeholder,
        textStyle = LARGE,
        minFontSize = minFontSize,
        lineLimits = lines,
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
        size = PantrixTheme.style(FilledTextFieldStyle).iconSize.toDp()
    )
}

/** The Android preset, which the tests that measure a field are drawn in. */
private val ANDROID = FilledTextFieldStyle.preset

/** A box narrower than the style's least, so that a few letters of a large text fill a line of it. */
private val BOX = 240.dp

/** A height that holds four lines of the large style under the label's line, and not eight. */
private val TALL = 210.dp

/** The width of each of the four fields that stand side by side. */
private val PAIR = 200.dp
private val PADDING_PX = ANDROID.horizontalPadding.value.toInt()
private val VERTICAL_PADDING_PX = ANDROID.verticalPadding.value.toInt()

/** The line of the label above the text, in the footnote role. */
private val LABEL_LINE = 16.dp

/** A style twice the body's size, which the footnote's size, the smallest unless told, is well under half of. */
private val LARGE = TextStyle(fontSize = 32.sp, lineHeight = 38.sp)
private val HALF_THE_SIZE = 16.sp

/** The lines of the fields: from one to two for a field in the large style, and to three in the body's. */
private const val MOST_LINES = 2
private const val FOUR_LINES = 4
private val UP_TO_TWO = TextFieldLineLimits.MultiLine(minHeightInLines = 1, maxHeightInLines = MOST_LINES)
private val TWO_TALL = TextFieldLineLimits.MultiLine(minHeightInLines = MOST_LINES, maxHeightInLines = MOST_LINES)
private val UP_TO_THREE = TextFieldLineLimits.MultiLine(minHeightInLines = 1, maxHeightInLines = 3)
private val THREE_TALL = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 3)

/**
 * Groups of seven letters with a space between them. In the large style a group fills most of a line of the box, so
 * two stand on a line each. Four are set smaller to stand on the two lines' height, in a size well over the smallest,
 * and forty do not fit at half the size.
 */
private const val GROUP = "0000000"
private val SHARES_OF_A_LONG_TEXT = 0.4f..0.9f

private fun groups(count: Int): String = List(count) { GROUP }.joinToString(" ")

/** A limit the count runs to, which the texts of the looks are under. */
private const val LIMIT = 40

/** The page behind the fields. */
private val PAGE = Color(0xFFFFE0B2)

/** The states the two filled fields are compared in, with a text that fits the box's lines in each. */
private val NOTES = listOf(
    FilledNoteLook("that is empty", text = "", placeholder = "0"),
    FilledNoteLook("that holds one line", text = "0"),
    FilledNoteLook("that holds two lines and has no label", text = "0\n0", labelled = false),
    FilledNoteLook("that holds the most of its lines, in error", text = "0\n0\n0", error = true),
    FilledNoteLook("that is three lines tall, and disabled", text = "0", lines = THREE_TALL, enabled = false)
)

/** Give or take the pixel that halving an odd height leaves. */
private val SLACK = 1.dp

/** How far a glyph's own edge can be from where its line starts or ends, at the large size. */
private const val GLYPH_SLACK_PX = 3

/**
 * How far apart a text and its placeholder can be in height where both are set smaller: the two are a weight apart,
 * so a line of the one can hold a letter more than a line of the other.
 */
private const val A_LINE_S_SLACK_PX = 12

/** Past the box's outline, and past the curve of its corners. */
private const val UNDER_THE_EDGE_PX = 3
private const val PAST_THE_CORNER_PX = 20
