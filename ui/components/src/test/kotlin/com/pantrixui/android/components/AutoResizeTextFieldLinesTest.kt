package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.inputs.autoresizetextfield.PantrixAutoResizeTextField
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A text field that shrinks its text holds several lines when it is told to. Its text wraps, and its box grows with
 * it from the least of its lines to the most, as a text field's does: up to there the two are the same pixels. Past
 * the most of its lines the box keeps its height, and the text is set smaller, its lines as much closer, so that all
 * of it is in the box. At its smallest size it stops shrinking and scrolls.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class AutoResizeTextFieldLinesTest {
    /** Measures a text as a field lays it out, for what a text would be in another size. */
    private lateinit var measurer: TextMeasurer

    @Test
    fun a_text_that_fits_its_lines_is_drawn_as_the_text_field_draws_it() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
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
            val plain = onNodeWithTag("TextField_$index").captureToImage().toPixelMap()
            assertSamePixels(plain, pixelsOf("state_$index"), "a field on a state ${note.name}")
            assertSamePixels(plain, pixelsOf("value_$index"), "a field of a value ${note.name}")
            if (!note.error) assertSamePixels(plain, pixelsOf("form_$index"), "a form's field ${note.name}")
        }
    }

    @Test
    fun past_the_most_of_its_lines_a_text_is_set_smaller_and_its_box_keeps_its_height() = runComposeUiTest {
        val state = TextFieldState(GROUP)
        setContent { TestTheme { OnThePage { Note(state) } } }
        val oneLine = field("note").getUnclippedBoundsInRoot()
        // The box grows with its text to the most of its lines, with the text at its size.
        setText(state, groups(2))
        val full = field("note").textLayout()
        assertEquals(LARGE.fontSize, full.fontSize())
        assertEquals(2, full.lineCount, "two groups stand on a line, which tests nothing")
        val box = field("note").getUnclippedBoundsInRoot()
        assertTrue(box.height > oneLine.height, "a box of two lines is ${box.height} tall, of one ${oneLine.height}")
        val most = full.size.height
        val pitch = full.getLineTop(1) - full.getLineTop(0)
        setText(state, groups(4))
        val fitted = field("note").textLayout()
        val share = shareOf(fitted)
        assertTrue(share in SHARES_OF_A_LONG_TEXT, "four groups are set in $share of their size, which tests nothing")
        assertEquals(box, field("note").getUnclippedBoundsInRoot(), "the box around a text that is set smaller")
        assertTrue(fitted.size.height <= most, "the text is ${fitted.size.height} tall in a place of $most")
        assertAsLargeAsItsPlaceLets(fitted, most)
        // The lines of a smaller text are as much closer.
        assertEquals(pitch * share, fitted.getLineTop(1) - fitted.getLineTop(0), HEIGHT_SLACK_PX, "the lines' pitch")
        assertNull(pixelsOf("note").underTheRoom(), "the text is drawn under its room")
        setText(state, GROUP)
        assertEquals(LARGE.fontSize, field("note").textLayout().fontSize())
        assertEquals(oneLine, field("note").getUnclippedBoundsInRoot(), "the box around the text, short again")
    }

    @Test
    fun at_its_smallest_size_a_text_of_several_lines_scrolls_inside_its_box() = runComposeUiTest {
        val state = TextFieldState(groups(2))
        setContent { TestTheme { OnThePage { Note(state, minFontSize = HALF_THE_SIZE) } } }
        val box = field("note").getUnclippedBoundsInRoot()
        val most = field("note").textLayout().size.height
        listOf(groups(20), groups(40)).forEach { text ->
            setText(state, text)
            val layout = field("note").textLayout()
            assertEquals(HALF_THE_SIZE, layout.fontSize(), "the size of ${text.length} letters")
            assertTrue(layout.size.height > most, "${text.length} letters fit their place, which tests nothing")
            assertEquals(box, field("note").getUnclippedBoundsInRoot(), "the box around ${text.length} letters")
            assertNull(pixelsOf("note").underTheRoom(), "${text.length} letters are drawn under their room")
        }
    }

    /**
     * The size is worked out when the field is composed, from the room its box last had, so a text too long for a
     * box that was not measured yet is fitted in the next frame. Until then it is not drawn: no frame shows it in a
     * size too large. A text that fits its lines in its largest size is drawn from the first frame.
     */
    @Test
    fun a_text_too_long_for_its_lines_is_first_drawn_fitted() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            TestTheme {
                OnThePage {
                    Note(rememberTextFieldState(groups(4)), key = "long")
                    Note(rememberTextFieldState(groups(2)), key = "full")
                }
            }
        }
        repeat(FRAMES_TO_SETTLE) { frame ->
            val most = field("full").textLayout().size.height
            val tall = field("long").textLayout().size.height
            val drawn = pixelsOf("long").inkOrNull() != null
            assertTrue(!drawn || tall <= most, "frame $frame: a text $tall tall is drawn in a place of $most")
            assertNotNull(pixelsOf("full").inkOrNull(), "frame $frame: the text that fits is not drawn")
            advanceTimeByFrame()
        }
        assertNotNull(pixelsOf("long").inkOrNull(), "the long text is not drawn once it is fitted")
        assertTrue(shareOf(field("long").textLayout()) in SHARES_OF_A_LONG_TEXT, "the long text, settled")
    }

    /**
     * The overloads are one component: the same box around the same text is the same pixels whichever text field is
     * underneath, while the text fits its lines, where it is set smaller and where it scrolls at its smallest. Only
     * the bar that shows how far a text is scrolled is the state's: the text field of a value does not tell, and the
     * room after its text is left out where a value is held.
     */
    @Test
    fun the_field_of_a_value_and_a_form_s_field_are_drawn_as_the_field_on_a_state_is() = runComposeUiTest {
        val texts = listOf(groups(2), groups(4), groups(40))
        setContent {
            TestTheme {
                OnThePage {
                    texts.forEach { text ->
                        val length = text.length
                        Row {
                            Note(rememberTextFieldState(text), key = "state_$length")
                            PantrixAutoResizeTextField(
                                value = text,
                                onValueChange = {},
                                modifier = Modifier.width(BOX),
                                textStyle = LARGE,
                                singleLine = false,
                                maxLines = MOST_LINES,
                                tagKey = "value_$length"
                            )
                            PantrixAutoResizeTextField(
                                field = rememberFormState().field("form_$length", initial = text),
                                modifier = Modifier.width(BOX),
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
            val bar = onAState.width - TextFieldStyle.preset.horizontalPadding.value.toInt()
            val value = pixelsOf("value_$length")
            assertSamePixels(onAState, value, "a field of a value that holds $length letters", bar until onAState.width)
            assertSamePixels(onAState, pixelsOf("form_$length"), "a form's field that holds $length letters")
        }
    }

    /**
     * The placeholder stands where the first letters will, and looks as they will: at the text's size while it fits
     * the box's lines, and smaller where it does not, in a box as tall. One too long at the smallest size is cut
     * where the box ends.
     */
    @Test
    fun the_placeholder_is_drawn_as_the_text_would_be_on_its_lines() = runComposeUiTest {
        val texts = listOf(GROUP, groups(2), groups(4))
        setContent {
            TestTheme {
                OnThePage {
                    texts.forEach { text ->
                        val length = text.length
                        Row {
                            Note(rememberTextFieldState(text), key = "typed_$length", colors = ONE_INK)
                            Note(rememberTextFieldState(), key = "shown_$length", placeholder = text, colors = ONE_INK)
                        }
                    }
                    Note(rememberTextFieldState(), key = "longest", placeholder = groups(40))
                }
            }
        }
        texts.map { it.length }.forEach { length ->
            val typed = pixelsOf("typed_$length")
            assertSamePixels(typed, pixelsOf("shown_$length"), "a placeholder of $length letters and the same text")
        }
        val longest = pixelsOf("longest")
        assertNotNull(longest.inkOrNull(), "a placeholder too long at the smallest size is not drawn")
        assertNull(longest.underTheRoom(), "a placeholder too long at the smallest size is drawn under its room")
    }

    /**
     * A box with no most lines grows with its text for as long as it is let: with nothing to end its height, the text
     * always has room, and is never set smaller.
     */
    @Test
    fun a_box_with_no_most_lines_grows_with_its_text_and_never_has_it_set_smaller() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Note(rememberTextFieldState(groups(6)), key = "endless", lines = TextFieldLineLimits.MultiLine())
                    Note(rememberTextFieldState(groups(2)), key = "full")
                }
            }
        }
        val layout = field("endless").textLayout()
        assertEquals(LARGE.fontSize, layout.fontSize())
        assertTrue(layout.lineCount > MOST_LINES, "six groups stand on ${layout.lineCount} lines, which tests nothing")
        val box = field("endless").getUnclippedBoundsInRoot()
        assertTrue(box.height > field("full").getUnclippedBoundsInRoot().height, "the box did not grow with its text")
        assertTrue(box.height.value >= layout.size.height, "the box is ${box.height} tall around ${layout.size.height}")
    }

    /** The lines a field is told of are followed when they change: a box that may grow taller has a larger text. */
    @Test
    fun lines_that_change_are_followed() = runComposeUiTest {
        var lines by mutableStateOf<TextFieldLineLimits>(UP_TO_TWO)
        setContent { TestTheme { OnThePage { Note(rememberTextFieldState(groups(4)), lines = lines) } } }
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

    /**
     * A field of one line that is told to hold several is fitted to the room its box already has, in the frame it is
     * told in: it is never set in its smallest size for want of a room.
     */
    @Test
    fun a_field_of_one_line_that_is_told_to_hold_several_is_fitted_at_once() = runComposeUiTest {
        mainClock.autoAdvance = false
        var lines by mutableStateOf<TextFieldLineLimits>(TextFieldLineLimits.SingleLine)
        setContent { TestTheme { OnThePage { Note(rememberTextFieldState(groups(2)), lines = lines) } } }
        repeat(FRAMES_TO_SETTLE) { advanceTimeByFrame() }
        assertTrue(field("note").textLayout().fontSize() < LARGE.fontSize, "two groups fit a line, which tests nothing")
        lines = UP_TO_TWO
        repeat(FRAMES_TO_SETTLE) { frame ->
            advanceTimeByFrame()
            assertEquals(LARGE.fontSize, field("note").textLayout().fontSize(), "the size in frame $frame")
            assertNotNull(pixelsOf("note").inkOrNull(), "frame $frame: the text is not drawn")
        }
    }

    /**
     * A placeholder is laid out again when its box's lines change, as a text is fitted again: one that was set
     * smaller for a box of two lines is at its size in a box that grows with it.
     */
    @Test
    fun a_placeholder_whose_box_s_lines_change_is_set_again() = runComposeUiTest {
        var lines by mutableStateOf<TextFieldLineLimits>(UP_TO_TWO)
        setContent {
            TestTheme { OnThePage { Note(rememberTextFieldState(), lines = lines, placeholder = groups(4)) } }
        }
        val onTwo = field("note").getUnclippedBoundsInRoot()
        val inkOnTwo = assertNotNull(pixelsOf("note").inkOrNull(), "no placeholder is drawn")
        lines = TextFieldLineLimits.MultiLine()
        waitForIdle()
        val grown = field("note").getUnclippedBoundsInRoot()
        assertTrue(grown.height > onTwo.height, "the box is ${grown.height} tall around a placeholder at its size")
        val ink = assertNotNull(pixelsOf("note").inkOrNull(), "no placeholder is drawn in a box that grows")
        assertTrue(ink.height > inkOnTwo.height * 2, "the placeholder is $ink in a box that grows, and was $inkOnTwo")
        lines = UP_TO_TWO
        waitForIdle()
        assertEquals(onTwo, field("note").getUnclippedBoundsInRoot(), "the box of two lines again")
    }

    /**
     * A box that is let be no taller than some of its lines is no taller, and its text is fitted to the height it
     * has: all of the text is in the box, in a smaller size than its lines alone call for.
     */
    @Test
    fun a_box_that_is_let_be_no_taller_than_its_lines_has_its_text_fitted_to_its_height() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    PantrixAutoResizeTextField(
                        state = rememberTextFieldState(groups(MOST_LINES)),
                        modifier = Modifier.width(BOX).heightIn(max = LOW),
                        textStyle = LARGE,
                        lineLimits = UP_TO_TWO,
                        tagKey = "low"
                    )
                    Note(rememberTextFieldState(groups(MOST_LINES)), key = "full")
                }
            }
        }
        assertTrue(field("full").getUnclippedBoundsInRoot().height > LOW, "two lines fit, which tests nothing")
        assertEquals(LARGE.fontSize, field("full").textLayout().fontSize(), "the size of two lines in a box of two")
        assertEquals(LOW, field("low").getUnclippedBoundsInRoot().height)
        val fitted = field("low").textLayout()
        val room = LOW.px - VERTICAL_PADDING_PX * 2
        assertTrue(shareOf(fitted) in SHARES_OF_A_LONG_TEXT, "the text is set in ${shareOf(fitted)} of its size")
        assertTrue(fitted.multiParagraph.height <= room, "the text is ${fitted.multiParagraph.height} tall in $room")
        assertAsLargeAsItsPlaceLets(fitted, room)
        assertNull(pixelsOf("low").underTheRoom(), "the text is drawn under its room")
    }

    /**
     * A height the field is given comes before its lines. The box is that tall around one line, and in a box taller
     * than the most of its lines the text keeps its size for as many lines as the box holds: it is set smaller only
     * past that.
     */
    @Test
    fun a_height_the_field_is_given_takes_the_place_of_its_lines() = runComposeUiTest {
        val state = TextFieldState(GROUP)
        setContent {
            TestTheme {
                OnThePage {
                    PantrixAutoResizeTextField(
                        state = state,
                        modifier = Modifier.width(BOX).height(TALL),
                        textStyle = LARGE,
                        lineLimits = UP_TO_TWO,
                        tagKey = "tall"
                    )
                }
            }
        }
        val room = TALL.px - VERTICAL_PADDING_PX * 2
        assertEquals(TALL, field("tall").getUnclippedBoundsInRoot().height, "the height of the box around one line")
        setText(state, groups(FOUR_LINES))
        val four = field("tall").textLayout()
        assertEquals(LARGE.fontSize, four.fontSize(), "the size of four lines in a box that holds them")
        assertEquals(FOUR_LINES, four.lineCount, "the lines of four groups")
        assertTrue(four.multiParagraph.height <= room, "four lines are ${four.multiParagraph.height} tall in $room")
        setText(state, groups(FOUR_LINES * 2))
        val eight = field("tall").textLayout()
        assertTrue(shareOf(eight) in SHARES_OF_A_LONG_TEXT, "eight groups are set in ${shareOf(eight)} of their size")
        assertTrue(eight.multiParagraph.height <= room, "eight groups are ${eight.multiParagraph.height} tall in $room")
        assertAsLargeAsItsPlaceLets(eight, room)
        assertEquals(TALL, field("tall").getUnclippedBoundsInRoot().height, "the height of the box around eight")
        assertNull(pixelsOf("tall").underTheRoom(), "the text is drawn under its room")
    }

    /**
     * A box with no most lines grows with its text for as long as it may. In a height it may not pass it stops
     * growing, and its text is set smaller to stay in it.
     */
    @Test
    fun a_box_with_no_most_lines_has_its_text_set_smaller_in_a_height_it_is_given() = runComposeUiTest {
        val state = TextFieldState(GROUP)
        setContent {
            TestTheme {
                OnThePage {
                    PantrixAutoResizeTextField(
                        state = state,
                        modifier = Modifier.width(BOX).heightIn(max = TALL),
                        textStyle = LARGE,
                        lineLimits = TextFieldLineLimits.MultiLine(),
                        tagKey = "endless"
                    )
                }
            }
        }
        val oneLine = field("endless").getUnclippedBoundsInRoot().height
        setText(state, groups(3))
        assertEquals(LARGE.fontSize, field("endless").textLayout().fontSize(), "the size of three lines")
        val grown = field("endless").getUnclippedBoundsInRoot().height
        assertTrue(grown > oneLine && grown < TALL, "the box is $grown tall around three lines, $oneLine around one")
        setText(state, groups(FOUR_LINES * 2))
        val fitted = field("endless").textLayout()
        val room = TALL.px - VERTICAL_PADDING_PX * 2
        assertTrue(shareOf(fitted) in SHARES_OF_A_LONG_TEXT, "eight groups are set in ${shareOf(fitted)} of their size")
        assertEquals(TALL, field("endless").getUnclippedBoundsInRoot().height, "the box, as tall as it may be")
        assertTrue(fitted.multiParagraph.height <= room, "the text is ${fitted.multiParagraph.height} tall in $room")
        assertAsLargeAsItsPlaceLets(fitted, room)
    }

    /** A box that is as tall as its most lines from the start does not change at all. */
    @Test
    fun a_box_whose_least_lines_are_its_most_keeps_its_height_whatever_its_text() = runComposeUiTest {
        val state = TextFieldState()
        val twoLines = TextFieldLineLimits.MultiLine(minHeightInLines = MOST_LINES, maxHeightInLines = MOST_LINES)
        setContent {
            TestTheme {
                OnThePage {
                    Note(state, lines = twoLines)
                    Note(rememberTextFieldState(groups(2)), key = "full")
                }
            }
        }
        val box = field("note").getUnclippedBoundsInRoot()
        assertEquals(field("full").getUnclippedBoundsInRoot().height, box.height, "the height of an empty box")
        listOf(GROUP, groups(2), groups(4), groups(40)).forEach { text ->
            setText(state, text)
            assertEquals(box, field("note").getUnclippedBoundsInRoot(), "the box around ${text.length} letters")
        }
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
                    Note(state)
                    PantrixAutoResizeTextField(
                        field = form.field("form", initial = ""),
                        form = form,
                        lineLimits = UP_TO_TWO
                    )
                    PantrixAutoResizeTextField(
                        field = form.field("named", initial = ""),
                        form = form,
                        lineLimits = UP_TO_TWO,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                    )
                    PantrixAutoResizeTextField(field = form.field("line", initial = ""), form = form)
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

    /**
     * The field of a value holds one line unless told, and takes its lines as the text field of a value does: the
     * least it is tall and the most it grows to.
     */
    @Test
    fun the_field_of_a_value_holds_one_line_unless_told_and_takes_its_lines() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixAutoResizeTextField(value = "one line", onValueChange = {}, tagKey = "line")
                    PantrixAutoResizeTextField(
                        value = "0\n0\n0\n0",
                        onValueChange = {},
                        singleLine = false,
                        tagKey = "endless"
                    )
                    PantrixAutoResizeTextField(
                        value = "",
                        onValueChange = {},
                        singleLine = false,
                        minLines = MOST_LINES,
                        maxLines = MOST_LINES,
                        tagKey = "tall"
                    )
                    PantrixAutoResizeTextField(
                        state = rememberTextFieldState(),
                        lineLimits = TextFieldLineLimits.MultiLine(MOST_LINES, MOST_LINES),
                        tagKey = "state"
                    )
                }
            }
        }
        field("line").assertHeightIsEqualTo(ANDROID.height)
        // With no most lines the box holds as many as its text has, at its size.
        assertEquals(BODY_SIZE, field("endless").textLayout().fontSize())
        assertEquals(FOUR_LINES, field("endless").textLayout().lineCount)
        val tall = field("tall").getUnclippedBoundsInRoot().height
        assertTrue(tall > ANDROID.height, "a box of two lines is $tall tall")
        assertEquals(field("state").getUnclippedBoundsInRoot().height, tall, "the height of the field of a value")
    }

    /** The text of [layout] is as large as its place lets it be: a little larger, it is taller than [most]. */
    private fun assertAsLargeAsItsPlaceLets(
        layout: TextLayoutResult,
        most: Int
    ) {
        val input = layout.layoutInput
        val larger = input.style.copy(fontSize = input.style.fontSize * A_LITTLE_LARGER)
        val wrapped = Constraints(maxWidth = input.constraints.maxWidth)
        val height = measurer.measure(input.text.text, larger, constraints = wrapped).size.height
        assertTrue(height > most, "a text in ${input.style.fontSize} would be $height tall a little larger, in $most")
    }

    /** A column on the page's colour, so that what is behind a field is known. */
    @Composable
    private fun OnThePage(content: @Composable () -> Unit) {
        measurer = rememberTextMeasurer()
        Column(Modifier.background(PantrixTheme.colors.background)) { content() }
    }

    /** The field [key]. */
    private fun ComposeUiTest.field(key: String): SemanticsNodeInteraction =
        onNodeWithTag("AutoResizeTextField_$key")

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

/** A size in pixels, in a test where a dp is one. */
private val Dp.px: Int get() = value.toInt()

/** The share of its largest size a text in the large style is set in. */
private fun shareOf(layout: TextLayoutResult): Float = layout.fontSize().value / LARGE.fontSize.value

/**
 * Where the text is drawn in a field with nothing above its box and no slot in it, or null where none is: what is
 * not the box's fill, inside the box's border and between the ends of its paddings.
 */
private fun PixelMap.inkOrNull(): IntRect? {
    val within = IntRect(
        left = PADDING_PX - GLYPH_SLACK_PX,
        top = UNDER_THE_BORDER_PX,
        right = width - PADDING_PX + GLYPH_SLACK_PX,
        bottom = height - UNDER_THE_BORDER_PX
    )
    return boundsOfAnythingBut(fill(), within)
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
        bottom = height - UNDER_THE_BORDER_PX
    )
    return boundsOfAnythingBut(fill(), padding)
}

/** The box's fill: what is under the middle of its top border, above any text. */
private fun PixelMap.fill(): Color = this[width / 2, UNDER_THE_BORDER_PX]

/** A field of several lines in a state it can be in, for the two text fields to be drawn in side by side. */
private class NoteLook(
    val name: String,
    val text: String,
    val lines: TextFieldLineLimits.MultiLine = UP_TO_THREE,
    val placeholder: String? = null,
    val enabled: Boolean = true,
    val error: Boolean = false
)

/** The text field in [look], with every part a field has around its text. */
@Composable
private fun Plain(
    look: NoteLook,
    key: String
) {
    PantrixTextField(
        state = rememberTextFieldState(look.text),
        modifier = Modifier.width(PAIR),
        enabled = look.enabled,
        label = "Note",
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

/** The field that shrinks its text on a state in [look], with the same parts around a text that fits. */
@Composable
private fun OnAState(
    look: NoteLook,
    key: String
) {
    PantrixAutoResizeTextField(
        state = rememberTextFieldState(look.text),
        modifier = Modifier.width(PAIR),
        enabled = look.enabled,
        label = "Note",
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
    look: NoteLook,
    key: String
) {
    PantrixAutoResizeTextField(
        value = look.text,
        onValueChange = {},
        modifier = Modifier.width(PAIR),
        enabled = look.enabled,
        label = "Note",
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
    look: NoteLook,
    key: String
) {
    PantrixAutoResizeTextField(
        field = rememberFormState().field(key, initial = look.text),
        modifier = Modifier.width(PAIR),
        enabled = look.enabled,
        label = "Note",
        placeholder = look.placeholder,
        supportingText = "For the courier",
        leadingIcon = { SlotIcon() },
        showClearButton = true,
        maxLength = LIMIT,
        lineLimits = look.lines
    )
}

/**
 * A field of several lines with nothing above its box, under it or in it but its text: [BOX] wide, in the large
 * style, and from one line to two unless told.
 */
@Composable
private fun Note(
    state: TextFieldState,
    key: String = "note",
    lines: TextFieldLineLimits = UP_TO_TWO,
    placeholder: String? = null,
    minFontSize: TextUnit = PantrixTheme.typography.footnote.fontSize,
    colors: TextFieldColors? = null
) {
    PantrixAutoResizeTextField(
        state = state,
        modifier = Modifier.width(BOX),
        placeholder = placeholder,
        textStyle = LARGE,
        minFontSize = minFontSize,
        lineLimits = lines,
        colors = colors,
        tagKey = key
    )
}

/** An icon at the size the platform's slot is made for. */
@Composable
private fun SlotIcon() {
    PantrixIcon(
        imageVector = PantrixIcons.Search,
        contentDescription = null,
        size = PantrixTheme.style(TextFieldStyle).iconSize.toDp()
    )
}

/** The Android preset, which the tests that measure a field are drawn in. */
private val ANDROID = TextFieldStyle.preset

/** A box narrower than the style's least, so that a few letters of a large text fill a line of it. */
private val BOX = 240.dp

/** A height too low for two lines of the large style and the box's paddings. */
private val LOW = 80.dp

/** A height that holds four lines of the large style, and not eight. */
private val TALL = 190.dp

/** The width of each of the four fields that stand side by side. */
private val PAIR = 200.dp
private val PADDING_PX = ANDROID.horizontalPadding.value.toInt()
private val VERTICAL_PADDING_PX = ANDROID.verticalPadding.value.toInt()

/** The body's size, which a field types in unless told. */
private val BODY_SIZE = 16.sp

/** A style twice the body's size, which the footnote's size, the smallest unless told, is well under half of. */
private val LARGE = TextStyle(fontSize = 32.sp, lineHeight = 38.sp)
private val HALF_THE_SIZE = 16.sp

/** The lines of the fields: from one to two for a field in the large style, and to three in the body's. */
private const val MOST_LINES = 2
private const val FOUR_LINES = 4
private val UP_TO_TWO = TextFieldLineLimits.MultiLine(minHeightInLines = 1, maxHeightInLines = MOST_LINES)
private val UP_TO_THREE = TextFieldLineLimits.MultiLine(minHeightInLines = 1, maxHeightInLines = 3)
private val THREE_TALL = TextFieldLineLimits.MultiLine(minHeightInLines = 3, maxHeightInLines = 3)

/**
 * Groups of seven letters with a space between them. In the large style a group fills most of a line of the box, so
 * two stand on a line each. Four are set smaller to stand on the two lines' height, in a size well over the smallest,
 * and twenty do not fit at half the size.
 */
private const val GROUP = "0000000"
private val SHARES_OF_A_LONG_TEXT = 0.4f..0.9f

private fun groups(count: Int): String = List(count) { GROUP }.joinToString(" ")

/** A limit the count runs to, which the texts of the looks are under. */
private const val LIMIT = 40

/** A colour for the text and the placeholder alike, so that the two are told apart by nothing but their place. */
private val ONE_INK = TextFieldColors(text = Color(0xFF1B5E20), placeholder = Color(0xFF1B5E20))

/** The states the two text fields are compared in, with a text that fits the box's lines in each. */
private val NOTES = listOf(
    NoteLook("that is empty", text = "", placeholder = "0"),
    NoteLook("that holds one line", text = "0"),
    NoteLook("that holds two lines", text = "0\n0"),
    NoteLook("that holds the most of its lines, in error", text = "0\n0\n0", error = true),
    NoteLook("that is three lines tall, and disabled", text = "0", lines = THREE_TALL, enabled = false)
)

/** How many frames a field is looked at for after it is composed. */
private const val FRAMES_TO_SETTLE = 3

/** How much larger a text is tried, to see that it is as large as it can be: more than the sizes found are apart. */
private const val A_LITTLE_LARGER = 1.01f

/** How far a glyph's own edge can be from where its line starts or ends, at the large size. */
private const val GLYPH_SLACK_PX = 3

/** What rounding a height to whole pixels leaves, at either edge. */
private const val HEIGHT_SLACK_PX = 1.5f

/** Past the box's border, which is two pixels with the focus, and past the curve of its corners. */
private const val UNDER_THE_BORDER_PX = 3
private const val PAST_THE_CORNER_PX = 14
