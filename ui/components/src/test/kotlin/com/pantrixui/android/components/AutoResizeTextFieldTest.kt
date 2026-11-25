package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.inputs.autoresizetextfield.PantrixAutoResizeTextField
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.typography.LocalPantrixTypography
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A text field that shrinks its text is the text field, around a text that is drawn smaller where it is too long for
 * the box. The box keeps its width and its height. The text is as wide as its room at the most and is back at its
 * size as soon as it fits, and at its smallest size it stops shrinking and scrolls. A text that fits is drawn as the
 * text field draws it, pixel for pixel.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the field that shrinks its text, of one line and of several.
class AutoResizeTextFieldTest {
    /**
     * The two are one text field: while its text fits, the field that shrinks it is the same pixels as the one that
     * does not, in every state the two can be in.
     */
    @Test
    fun a_text_that_fits_is_drawn_as_the_text_field_draws_it() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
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
            val plain = onNodeWithTag("TextField_$index").captureToImage().toPixelMap()
            assertSamePixels(plain, pixelsOf("state_$index"), "a field on a state ${look.name}")
            assertSamePixels(plain, pixelsOf("value_$index"), "a field of a value ${look.name}")
            if (!look.error) assertSamePixels(plain, pixelsOf("form_$index"), "a form's field ${look.name}")
        }
    }

    @Test
    fun a_text_too_long_for_the_box_is_drawn_smaller_and_grows_back_as_it_is_shortened() = runComposeUiTest {
        val state = TextFieldState(SHORT)
        setContent { TestTheme { OnThePage { Amount(state) } } }
        val box = field("amount").getUnclippedBoundsInRoot()
        val short = pixelsOf("amount").ink()
        setText(state, LONG)
        val layout = field("amount").textLayout()
        val share = shareOf(layout)
        assertTrue(share in SHARES_OF_A_LONG_TEXT, "the long text is set in $share of its size, which tests nothing")
        // The box is as it was, and the text is laid out in the smaller size, no wider than its room.
        assertEquals(box, field("amount").getUnclippedBoundsInRoot(), "the box around a long text")
        assertTrue(layout.multiParagraph.maxIntrinsicWidth <= ROOM_PX, "the long text is laid out wider than its room")
        val pixels = pixelsOf("amount")
        val long = pixels.ink()
        // As wide as its room, and as much smaller as that takes.
        pixels.assertFillsTheRoom(long, "the long text", letters = LONG.length)
        assertEquals(short.height * share, long.height.toFloat(), HEIGHT_SLACK_PX, "the height of the long text")
        // It stays in the middle of its line, and does not move up or down the box.
        val moved = abs((long.top + long.bottom) - (short.top + short.bottom)) / 2f
        assertTrue(moved <= 1f, "the long text is at $long, $moved off the line of the short one at $short")
        setText(state, SHORT)
        assertEquals(LARGE.fontSize, field("amount").textLayout().layoutInput.style.fontSize)
        assertEquals(short, pixelsOf("amount").ink(), "the text, short again")
    }

    @Test
    fun the_text_stops_shrinking_at_its_smallest_size_and_scrolls_from_there() = runComposeUiTest {
        val state = TextFieldState(SHORT)
        setContent { TestTheme { OnThePage { Amount(state, minFontSize = HALF_THE_SIZE) } } }
        val short = pixelsOf("amount").ink()
        listOf(VERY_LONG, VERY_LONG + VERY_LONG).forEach { text ->
            setText(state, text)
            val layout = field("amount").textLayout()
            assertEquals(HALF_THE_SIZE, layout.layoutInput.style.fontSize, "the size of ${text.length} letters")
            val width = layout.multiParagraph.maxIntrinsicWidth
            assertTrue(width > ROOM_PX, "${text.length} letters are $width wide and fit, which tests nothing")
            val pixels = pixelsOf("amount")
            val ink = pixels.ink()
            assertEquals(short.height * HALF, ink.height.toFloat(), HEIGHT_SLACK_PX, "the height of the smallest text")
            // What does not fit at that size is scrolled out of the room, and not drawn over the box's padding.
            pixels.assertFillsTheRoom(ink, "${text.length} letters")
        }
    }

    /**
     * A size in em is that share of the text's own, and no smaller size than the text's own is no shrinking. Nor is
     * a size in sp for a text whose own is in em: there is no share of the one in the other.
     */
    @Test
    fun the_smallest_size_is_a_share_of_the_text_s_own_and_never_more_than_all_of_it() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    Amount(rememberTextFieldState(VERY_LONG), key = "sp", minFontSize = HALF_THE_SIZE)
                    Amount(rememberTextFieldState(VERY_LONG), key = "em", minFontSize = HALF.em)
                    Amount(rememberTextFieldState(VERY_LONG), key = "larger", minFontSize = LARGE.fontSize * 2)
                    Amount(rememberTextFieldState(VERY_LONG + VERY_LONG), key = "none", minFontSize = (-1).sp)
                    listOf(SHORT, VERY_LONG).forEach { text ->
                        PantrixAutoResizeTextField(
                            state = rememberTextFieldState(text),
                            modifier = Modifier.width(BOX),
                            textStyle = TextStyle(fontSize = 2.em),
                            minFontSize = 1.sp,
                            tagKey = "relative_${text.length}"
                        )
                    }
                }
            }
        }
        assertEquals(HALF_THE_SIZE, field("em").textLayout().layoutInput.style.fontSize)
        assertSamePixels(pixelsOf("sp"), pixelsOf("em"), "a smallest size in em and the same one in sp")
        val pixels = pixelsOf("larger")
        assertEquals(LARGE.fontSize, field("larger").textLayout().layoutInput.style.fontSize)
        pixels.assertFillsTheRoom(pixels.ink(), "a text that may not shrink")
        // A size that is none sets no end to the shrinking: the text is as small as it takes to fit.
        val smallest = field("none").textLayout()
        assertTrue(smallest.multiParagraph.maxIntrinsicWidth <= ROOM_PX, "the text is wider than its room")
        assertTrue(shareOf(smallest) < HALF / 2, "the text is set in ${shareOf(smallest)} of its size")
        val relative = field("relative_${VERY_LONG.length}").textLayout().layoutInput.style.fontSize
        assertEquals(field("relative_${SHORT.length}").textLayout().layoutInput.style.fontSize, relative)
    }

    @Test
    fun the_text_is_set_in_its_style_over_the_body_and_the_box_holds_a_line_of_it() = runComposeUiTest {
        lateinit var body: TextStyle
        setContent {
            TestTheme {
                body = PantrixTheme.typography.body
                Column {
                    PantrixAutoResizeTextField(state = rememberTextFieldState(SHORT), tagKey = "body")
                    Amount(rememberTextFieldState(SHORT), key = "large")
                }
            }
        }
        val plain = field("body").textLayout().layoutInput.style
        assertEquals(body.fontSize, plain.fontSize)
        assertEquals(body.lineHeight, plain.lineHeight)
        val large = field("large").textLayout()
        assertEquals(LARGE.fontSize, large.layoutInput.style.fontSize)
        assertEquals(LARGE.lineHeight, large.layoutInput.style.lineHeight)
        // What the style leaves unset is the body's.
        assertEquals(body.fontWeight, large.layoutInput.style.fontWeight)
        assertEquals(body.fontFamily, large.layoutInput.style.fontFamily)
        // The body's line fits the box as its style made it, and a taller line makes the box taller.
        field("body").assertHeightIsEqualTo(ANDROID.height)
        field("large").assertHeightIsEqualTo(large.size.height.dp + ANDROID.verticalPadding * 2)
    }

    /**
     * The size is worked out when the field is composed, from the room its box last had. A box that was not measured
     * yet has its text fitted in the next frame, and until then a text too long for it is not drawn: no frame shows
     * it in a size too large. A text that fits in its largest size is drawn from the first frame.
     */
    @Test
    fun a_text_too_long_for_its_box_is_first_drawn_fitted() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            TestTheme {
                OnThePage {
                    Amount(rememberTextFieldState(LONG), key = "long")
                    Amount(rememberTextFieldState(SHORT), key = "short")
                }
            }
        }
        repeat(FRAMES_TO_SETTLE) { frame ->
            val pixels = pixelsOf("long")
            val laidOut = field("long").textLayout().multiParagraph.maxIntrinsicWidth
            val drawn = pixels.inkOrNull() != null
            assertTrue(!drawn || laidOut <= ROOM_PX, "frame $frame: a text $laidOut wide is drawn in $ROOM_PX")
            assertNotNull(pixelsOf("short").inkOrNull(), "frame $frame: the short text is not drawn")
            advanceTimeByFrame()
        }
        pixelsOf("long").let { it.assertFillsTheRoom(it.ink(), "the long text, settled", LONG.length) }
    }

    /**
     * A box whose width changes keeps its text in view: for a frame the text is in the size of the room it had, and
     * in the next it is fitted to the one it has. A box that is resized for many frames on end, as a window is when
     * its edge is dragged, shows its text all the while.
     */
    @Test
    fun a_text_stays_in_view_while_its_box_changes_width_and_is_fitted_a_frame_later() = runComposeUiTest {
        mainClock.autoAdvance = false
        var width by mutableStateOf(BOX)
        setContent { TestTheme { OnThePage { Amount(rememberTextFieldState(LONG), key = "long", width = width) } } }
        repeat(FRAMES_TO_SETTLE) { advanceTimeByFrame() }
        listOf(NARROWER_BOX, BOX).forEach { next ->
            width = next
            repeat(FRAMES_TO_SETTLE) { frame ->
                advanceTimeByFrame()
                val pixels = pixelsOf("long")
                assertNotNull(pixels.inkOrNull(), "frame $frame of a box made $next wide: the text is not drawn")
                val room = pixels.width - PADDING_PX * 2
                val laidOut = field("long").textLayout().multiParagraph.maxIntrinsicWidth
                assertTrue(frame == 0 || laidOut <= room, "frame $frame: a text $laidOut wide in a room of $room")
            }
            pixelsOf("long").let { it.assertFillsTheRoom(it.ink(), "the long text in a box $next wide", LONG.length) }
        }
    }

    /**
     * The room is the box's and not the style's: a field whose style changes is fitted to the room it has in the
     * frame it changes in, and its text is in view all the while.
     */
    @Test
    fun a_style_that_changes_is_fitted_at_once_to_the_room_the_box_has() = runComposeUiTest {
        mainClock.autoAdvance = false
        var style by mutableStateOf(LARGE)
        setContent { TestTheme { OnThePage { Amount(rememberTextFieldState(LONG), key = "long", textStyle = style) } } }
        repeat(FRAMES_TO_SETTLE) { advanceTimeByFrame() }
        style = LARGER
        repeat(FRAMES_TO_SETTLE) { frame ->
            advanceTimeByFrame()
            val pixels = pixelsOf("long")
            assertNotNull(pixels.inkOrNull(), "frame $frame of a field in another style: the text is not drawn")
            val laidOut = field("long").textLayout().multiParagraph.maxIntrinsicWidth
            assertTrue(laidOut <= ROOM_PX, "frame $frame of a field in another style: a text $laidOut wide")
        }
    }

    /**
     * What a field is set in is worked out again when it changes: the theme's body, the style the field is given and
     * the smallest size its text may get.
     */
    @Test
    fun a_theme_a_style_and_a_smallest_size_that_change_are_followed() = runComposeUiTest {
        var bodySize by mutableStateOf(BODY_SIZE)
        var style by mutableStateOf<TextStyle?>(null)
        var smallest by mutableStateOf(HALF_THE_SIZE)
        setContent {
            TestTheme {
                val typography = PantrixTheme.typography
                val resized = typography.copy(body = typography.body.copy(fontSize = bodySize))
                CompositionLocalProvider(LocalPantrixTypography provides resized) {
                    OnThePage {
                        Amount(rememberTextFieldState(SHORT), textStyle = style)
                        Amount(rememberTextFieldState(), key = "empty", placeholder = "0", textStyle = style)
                        Amount(rememberTextFieldState(VERY_LONG), key = "long", minFontSize = smallest)
                        Amount(rememberTextFieldState(), key = "hint", placeholder = VERY_LONG, minFontSize = smallest)
                        PantrixAutoResizeTextField(
                            value = VERY_LONG,
                            onValueChange = {},
                            modifier = Modifier.width(BOX),
                            textStyle = LARGE,
                            minFontSize = smallest,
                            tagKey = "value"
                        )
                    }
                }
            }
        }
        val typed = { field("amount").textLayout().layoutInput.style.fontSize }
        // What a placeholder is laid out in reads as its largest size whatever it is set in, so it is held by what
        // it is drawn as: as tall as the same text typed.
        val shownAsTyped = { pixelsOf("empty").ink().height == pixelsOf("amount").ink().height }
        assertEquals(BODY_SIZE, typed())
        bodySize = LARGER_BODY_SIZE
        waitForIdle()
        assertEquals(LARGER_BODY_SIZE, typed())
        assertTrue(shownAsTyped(), "the placeholder in a theme whose body grew")
        style = LARGE
        waitForIdle()
        assertEquals(LARGE.fontSize, typed())
        assertTrue(shownAsTyped(), "the placeholder in the large style")
        assertEquals(HALF_THE_SIZE, field("long").textLayout().layoutInput.style.fontSize)
        assertEquals(HALF_THE_SIZE, field("value").textLayout().layoutInput.style.fontSize)
        val halved = pixelsOf("hint").ink().height
        smallest = LARGE.fontSize
        waitForIdle()
        assertEquals(LARGE.fontSize, field("long").textLayout().layoutInput.style.fontSize)
        assertEquals(LARGE.fontSize, field("value").textLayout().layoutInput.style.fontSize)
        // The placeholder follows the smallest size too, though nothing else of it changes.
        val whole = pixelsOf("hint").ink().height
        assertTrue(whole > halved * NEARLY_TWICE, "a placeholder is $whole tall at its size, and $halved at half")
    }

    /**
     * The placeholder stands where the first letters will, and looks as they will: at the text's size, or smaller
     * where it is too long for the box. One too long at the smallest size is cut where the box ends.
     */
    @Test
    fun the_placeholder_is_drawn_as_the_text_would_be_at_its_size_or_smaller() = runComposeUiTest {
        val texts = listOf("0", LONG)
        setContent {
            TestTheme {
                OnThePage {
                    texts.forEach { text ->
                        val length = text.length
                        Amount(rememberTextFieldState(text), key = "typed_$length", colors = ONE_INK)
                        Amount(rememberTextFieldState(), key = "shown_$length", placeholder = text, colors = ONE_INK)
                    }
                    Amount(rememberTextFieldState(), key = "longest", placeholder = VERY_LONG)
                }
            }
        }
        texts.map { it.length }.forEach { length ->
            val typed = pixelsOf("typed_$length")
            assertSamePixels(typed, pixelsOf("shown_$length"), "a placeholder of $length letters and the same text")
        }
        val longest = pixelsOf("longest")
        longest.assertFillsTheRoom(
            ink = longest.ink(),
            what = "a placeholder too long at the smallest size",
            cutBefore = SMALLEST_LETTER_PX
        )
    }

    /**
     * A line in a box too low for it is set smaller until it is as low as its place, as a line too long is set
     * smaller until it is as wide, and its placeholder with it. In a box too low for the smallest size it is set in
     * the smallest.
     */
    @Test
    fun a_line_too_tall_for_its_box_is_set_smaller() = runComposeUiTest {
        var snug by mutableStateOf(LOW)
        setContent {
            TestTheme {
                OnThePage {
                    Amount(rememberTextFieldState(SHORT), key = "free", colors = ONE_INK)
                    LowAmount(rememberTextFieldState(SHORT), key = "snug", height = snug)
                    LowAmount(rememberTextFieldState(SHORT), key = "low")
                    LowAmount(rememberTextFieldState(), key = "shown", placeholder = SHORT)
                    LowAmount(rememberTextFieldState(SHORT), key = "lowest", height = TOO_LOW)
                    LowAmount(rememberTextFieldState(LONG), key = "longest", height = TOO_LOW)
                }
            }
        }
        val free = field("free").textLayout()
        val room = (LOW - ANDROID.verticalPadding * 2).value
        assertEquals(LARGE.fontSize, free.layoutInput.style.fontSize, "the size of a line in a box that holds it")
        assertTrue(free.multiParagraph.height > room, "a line of the large style fits the low box, which tests nothing")
        assertEquals(LOW, field("low").getUnclippedBoundsInRoot().height, "the height of the low box")
        val low = field("low").textLayout()
        assertTrue(low.multiParagraph.height <= room, "the line is ${low.multiParagraph.height} tall in $room")
        // As low as its place, and no lower: a line is as much lower as its letters are smaller.
        val size = low.layoutInput.style.fontSize.value
        assertEquals(LARGE.fontSize.value * room / free.multiParagraph.height, size, SIZE_SLACK_SP, "the line's size")
        // A box that is exactly as tall as its line and its paddings has room for the line at its size.
        snug = ceil(free.multiParagraph.height).dp + ANDROID.verticalPadding * 2
        waitForIdle()
        assertEquals(snug, field("snug").getUnclippedBoundsInRoot().height, "the height of the snug box")
        assertEquals(LARGE.fontSize, field("snug").textLayout().layoutInput.style.fontSize, "the size in a snug box")
        assertSamePixels(pixelsOf("low"), pixelsOf("shown"), "a placeholder in a low box and the same text")
        // The smallest size is the same one for a line that is too long as well: a share of the text's own size.
        listOf("lowest", "longest").forEach { key ->
            assertEquals(SMALLEST, field(key).textLayout().layoutInput.style.fontSize, "the size in the box $key")
        }
    }

    /**
     * A text field grows with its text up to the width it is offered. This one has the text make room for itself, so
     * its box is its style's least width whatever it holds, with slots or without.
     */
    @Test
    fun the_box_keeps_its_width_whatever_its_text() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(state = rememberTextFieldState(VERY_LONG), tagKey = "plain")
                    PantrixAutoResizeTextField(state = rememberTextFieldState(VERY_LONG), tagKey = "bare")
                    PantrixAutoResizeTextField(
                        value = VERY_LONG,
                        onValueChange = {},
                        leadingIcon = { SlotIcon() },
                        showClearButton = true,
                        tagKey = "slots"
                    )
                }
            }
        }
        val plain = onNodeWithTag("TextField_plain").getUnclippedBoundsInRoot()
        assertTrue(plain.right - plain.left > ANDROID.minWidth, "the text is too short to widen a text field")
        field("bare").assertWidthIsEqualTo(ANDROID.minWidth)
        field("slots").assertWidthIsEqualTo(ANDROID.minWidth)
    }

    /**
     * A style can leave the box no least width, and then there is no room to keep the text to. The text makes its
     * own, as a text field's does, rather than be given none.
     */
    @Test
    fun a_box_with_no_least_width_makes_room_for_its_text() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixAutoResizeTextField(
                        state = rememberTextFieldState(SHORT),
                        style = TextFieldStyle(minWidth = 0.dp),
                        tagKey = "amount"
                    )
                }
            }
        }
        val text = field("amount").textLayout().size.width.dp
        field("amount").assertWidthIsEqualTo(text + ANDROID.horizontalPadding * 2)
    }

    @Test
    fun the_text_stays_at_the_right_of_a_box_that_is_read_from_the_right() = runComposeUiTest {
        val state = TextFieldState(SHORT)
        setContent { TestTheme(locale = PantrixLocale.Arabic) { OnThePage { Amount(state) } } }
        val short = pixelsOf("amount").ink()
        val end = BOX_PX - PADDING_PX
        assertTrue(short.right >= end - GLYPH_SLACK_PX, "the short text ends at $short, short of $end")
        assertTrue(short.left > BOX_PX / 2, "the short text starts at $short")
        setText(state, LONG)
        val share = shareOf(field("amount").textLayout())
        val pixels = pixelsOf("amount")
        val long = pixels.ink()
        pixels.assertFillsTheRoom(long, "the long text", letters = LONG.length, startsAtTheRight = true)
        assertEquals(short.height * share, long.height.toFloat(), HEIGHT_SLACK_PX, "the height of the long text")
    }

    /** What is fitted is what is drawn: the text after what is done to it on its way out, and not the text held. */
    @Test
    fun the_text_is_fitted_as_it_is_shown() = runComposeUiTest {
        val state = TextFieldState(SHORT)
        setContent {
            TestTheme {
                OnThePage {
                    Amount(rememberTextFieldState(SHORT), key = "short")
                    Amount(state, outputTransformation = WithZerosAfter)
                    // One that styles what it shows, which only a text field lets it do: the text is fitted still.
                    Amount(rememberTextFieldState(SHORT), key = "styled", outputTransformation = WithStyledZerosAfter)
                    PantrixAutoResizeTextField(
                        value = SHORT,
                        onValueChange = {},
                        modifier = Modifier.width(BOX),
                        textStyle = LARGE,
                        visualTransformation = ShownWithZerosAfter,
                        tagKey = "value"
                    )
                    // A line break is shown as a space in a field of one line, and takes a space's room.
                    Amount(rememberTextFieldState(BROKEN), key = "broken")
                }
            }
        }
        assertEquals(SHORT, state.text.toString())
        assertTrue(field("broken").textLayout().multiParagraph.maxIntrinsicWidth <= ROOM_PX, "a text with a line break")
        listOf("amount", "styled", "value").forEach { key ->
            val layout = field(key).textLayout()
            assertEquals(SHORT + ZEROS_AFTER, layout.layoutInput.text.text)
            assertTrue(layout.multiParagraph.maxIntrinsicWidth <= ROOM_PX, "$key is laid out wider than its room")
            val pixels = pixelsOf(key)
            val shown = pixels.ink()
            assertTrue(shown.height < pixelsOf("short").ink().height, "$key is shown at $shown, in its largest size")
            pixels.assertFillsTheRoom(shown, key, letters = LONG.length)
        }
    }

    /**
     * The field follows what it is given, each by itself: another way to show the text, another state, another value
     * and another way to show a value.
     */
    @Test
    fun a_state_a_value_and_a_transformation_that_change_are_fitted() = runComposeUiTest {
        var state by mutableStateOf(TextFieldState(SHORT))
        var shown by mutableStateOf<OutputTransformation?>(null)
        var value by mutableStateOf(SHORT)
        var shownValue by mutableStateOf(VisualTransformation.None)
        setContent {
            TestTheme {
                OnThePage {
                    Amount(state, outputTransformation = shown)
                    PantrixAutoResizeTextField(
                        value = value,
                        onValueChange = {},
                        modifier = Modifier.width(BOX),
                        textStyle = LARGE,
                        visualTransformation = shownValue,
                        tagKey = "value"
                    )
                }
            }
        }
        val size = { key: String -> field(key).textLayout().layoutInput.style.fontSize }
        assertEquals(LARGE.fontSize to LARGE.fontSize, size("amount") to size("value"))
        // The short text, shown with as many zeros after it as make it the long one.
        shown = WithZerosAfter
        waitForIdle()
        val fitted = size("amount")
        assertTrue(fitted < LARGE.fontSize, "the text shown with zeros after it is set in $fitted")
        shown = null
        waitForIdle()
        assertEquals(LARGE.fontSize, size("amount"))
        state = TextFieldState(LONG)
        waitForIdle()
        assertEquals(fitted, size("amount"))
        shownValue = ShownWithZerosAfter
        waitForIdle()
        assertEquals(fitted, size("value"))
        shownValue = VisualTransformation.None
        waitForIdle()
        assertEquals(LARGE.fontSize, size("value"))
        value = LONG
        waitForIdle()
        assertEquals(fitted, size("value"))
    }

    @Test
    fun typing_goes_into_the_state_and_the_field_reports_under_its_own_name() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val state = TextFieldState()
        setContent {
            TestTheme(analytics = analytics) {
                TestScope("Transfer") {
                    PantrixAutoResizeTextField(state = state, showClearButton = true, maxLength = 4, tagKey = "amount")
                }
            }
        }
        onNodeWithTag("Transfer.AutoResizeTextField_amount").performTextInput("1250")
        assertEquals("1250", state.text.toString())
        // The limit holds: an edit that would pass it is turned down.
        onNodeWithTag("Transfer.AutoResizeTextField_amount").performTextInput("9")
        assertEquals("1250", state.text.toString())
        onNodeWithTag("Transfer.AutoResizeTextFieldClear_amount").performClick()
        assertEquals("", state.text.toString())
        // Where the user went and what they did, and never what they typed.
        assertEquals(listOf("focus", "clear"), analytics.events.map { it.action })
        assertEquals(setOf("AutoResizeTextField"), analytics.events.map { it.component }.toSet())
        assertEquals(setOf<String?>("Transfer.AutoResizeTextField_amount"), analytics.events.map { it.testTag }.toSet())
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
                OnThePage {
                    texts.forEach { text ->
                        val length = text.length
                        Amount(rememberTextFieldState(text), key = "state_$length")
                        PantrixAutoResizeTextField(
                            value = text,
                            onValueChange = {},
                            modifier = Modifier.width(BOX),
                            textStyle = LARGE,
                            tagKey = "value_$length"
                        )
                        PantrixAutoResizeTextField(
                            field = rememberFormState().field("form_$length", initial = text),
                            modifier = Modifier.width(BOX),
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
                PantrixAutoResizeTextField(
                    value = amount,
                    onValueChange = {
                        asked += it
                        if (it.all(Char::isDigit)) amount = it
                    },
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
        onNodeWithTag("AutoResizeTextFieldClear_amount").performClick()
        assertEquals("", amount)
    }

    @Test
    fun a_form_s_field_gives_the_text_its_error_and_its_name() = runComposeUiTest {
        lateinit var amount: FormField<String>
        setContent {
            TestTheme {
                val form = rememberFormState()
                amount = form.field("amount", initial = "", Rules.notBlank("Enter an amount"))
                Column {
                    PantrixAutoResizeTextField(field = amount, label = "Amount", supportingText = "In lira")
                    PantrixTextField(field = form.field("note", initial = ""), label = "Note")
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
        onNodeWithTag("TextField_note").performClick()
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
                    PantrixAutoResizeTextField(
                        field = form.field("iban", initial = "", Rules.notBlank("Enter an IBAN")),
                        form = form,
                        label = "IBAN",
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )
                    // No action is named: a field that submits a form is given Done.
                    PantrixAutoResizeTextField(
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
                    PantrixAutoResizeTextField(state = rememberTextFieldState(), tagKey = "other")
                    PantrixAutoResizeTextField(state = rememberTextFieldState("kept"), enabled = false, tagKey = "off")
                    PantrixAutoResizeTextField(state = rememberTextFieldState("kept"), readOnly = true, tagKey = "read")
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
                    PantrixAutoResizeTextField(value = "", onValueChange = {}, tagKey = "other")
                    PantrixAutoResizeTextField(value = "kept", onValueChange = {}, enabled = false, tagKey = "off")
                    PantrixAutoResizeTextField(value = "kept", onValueChange = {}, readOnly = true, tagKey = "read")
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
                OnThePage {
                    PantrixAutoResizeTextField(state = rememberTextFieldState(), colors = CARETS, tagKey = "state")
                    PantrixAutoResizeTextField(value = "", onValueChange = {}, colors = CARETS, tagKey = "value")
                    PantrixAutoResizeTextField(
                        state = rememberTextFieldState(),
                        error = true,
                        colors = CARETS,
                        tagKey = "state_in_error"
                    )
                    PantrixAutoResizeTextField(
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
                    PantrixAutoResizeTextField(
                        state = state,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        onKeyboardAction = { searches++ },
                        inputTransformation = NoSpaces,
                        contentType = CARD,
                        contentDescription = "Card number",
                        tagKey = "state",
                        interactionSource = onAState
                    )
                    PantrixAutoResizeTextField(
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
                    PantrixAutoResizeTextField(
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
        assertEquals(DOT.repeat(held.length), field("value").textLayout().layoutInput.text.text)
    }

    /** The field [key]. */
    private fun ComposeUiTest.field(key: String): SemanticsNodeInteraction =
        onNodeWithTag("AutoResizeTextField_$key")

    /** The field [key] as it is drawn, with what is behind it. */
    private fun ComposeUiTest.pixelsOf(key: String): PixelMap = field(key).captureToImage().toPixelMap()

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

/** The share of its largest size a text in the large style is set in: the size its layout says it is in. */
private fun shareOf(layout: TextLayoutResult): Float = layout.layoutInput.style.fontSize.value / LARGE.fontSize.value

/**
 * Where the text is drawn in a field with nothing above its box and no slot in it: what is not the box's fill, inside
 * the box's border and between the ends of its paddings.
 */
private fun PixelMap.ink(): IntRect = assertNotNull(inkOrNull(), "no text is drawn")

/** Where the text is drawn, as [ink] finds it, or null where none is. */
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
 * What is drawn over the padding at the end of a box read from the left, or null when nothing is: where a text that
 * was not kept to its room would run on. It looks between the box's round corners, where only the fill should be.
 */
private fun PixelMap.pastTheRoom(): IntRect? {
    val padding = IntRect(
        left = width - PADDING_PX + GLYPH_SLACK_PX,
        top = PAST_THE_CORNER_PX,
        right = width - UNDER_THE_BORDER_PX,
        bottom = height - PAST_THE_CORNER_PX
    )
    return boundsOfAnythingBut(fill(), padding)
}

/**
 * [ink] runs from one end of the room to the other, and nothing is drawn past the room's end: a text that is cut
 * where its room ends, or one of [letters] letters that is set in the largest size that fits.
 *
 * A letter is a whole number of pixels wide where the platform draws it so, and then no size makes a text exactly as
 * wide as its room: it is as short of the room's far end as its letters are of their share of it, a pixel a letter
 * at the most. The far end is the right one unless the text [startsAtTheRight].
 *
 * A text cut with an ellipsis stops before the first letter that does not fit, and so is short of the far end by less
 * than that letter: [cutBefore] is the widest the letter can be, in pixels, whatever the weight of the type.
 */
private fun PixelMap.assertFillsTheRoom(
    ink: IntRect,
    what: String,
    letters: Int = 0,
    startsAtTheRight: Boolean = false,
    cutBefore: Int = 0
) {
    val start = PADDING_PX
    val end = width - PADDING_PX
    val nearSlack = GLYPH_SLACK_PX
    val farSlack = GLYPH_SLACK_PX + letters + cutBefore
    val (leftSlack, rightSlack) = if (startsAtTheRight) farSlack to nearSlack else nearSlack to farSlack
    assertTrue(ink.left <= start + leftSlack, "$what starts at $ink, past the room's start at $start")
    assertTrue(ink.right >= end - rightSlack, "$what ends at $ink, short of the room's end at $end")
    assertNull(pastTheRoom(), "$what is drawn past its room, which ends at $end")
}

/** The box's fill: what is under the middle of its top border, above any text. */
private fun PixelMap.fill(): Color = this[width / 2, UNDER_THE_BORDER_PX]

/** A state a field can be in, for the two text fields to be drawn in side by side. */
@Suppress("LongParameterList") // One for each thing a field can be told that changes how it is drawn.
private class Look(
    val name: String,
    val text: String = "1250",
    val placeholder: String? = null,
    val enabled: Boolean = true,
    val readOnly: Boolean = false,
    val error: Boolean = false,
    val counted: Boolean = true,
    val style: TextFieldStyle? = null,
    val colors: TextFieldColors? = null
)

/** The text field in [look], with every part a field has around its text. */
@Composable
private fun Plain(
    look: Look,
    key: String
) {
    PantrixTextField(
        state = rememberTextFieldState(look.text),
        modifier = Modifier.width(PAIR),
        enabled = look.enabled,
        readOnly = look.readOnly,
        label = "Amount",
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

/** The field that shrinks its text on a state in [look], with the same parts around a text that fits. */
@Composable
private fun OnAState(
    look: Look,
    key: String
) {
    PantrixAutoResizeTextField(
        state = rememberTextFieldState(look.text),
        modifier = Modifier.width(PAIR),
        enabled = look.enabled,
        readOnly = look.readOnly,
        label = "Amount",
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
    look: Look,
    key: String
) {
    PantrixAutoResizeTextField(
        value = look.text,
        onValueChange = {},
        modifier = Modifier.width(PAIR),
        enabled = look.enabled,
        readOnly = look.readOnly,
        label = "Amount",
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
    look: Look,
    key: String
) {
    PantrixAutoResizeTextField(
        field = rememberFormState().field(key, initial = look.text),
        modifier = Modifier.width(PAIR),
        enabled = look.enabled,
        readOnly = look.readOnly,
        label = "Amount",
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

/**
 * A field with nothing above its box, under it or in it but its text: [BOX] wide and in the large style unless told.
 */
@Composable
private fun Amount(
    state: TextFieldState,
    key: String = "amount",
    width: Dp = BOX,
    placeholder: String? = null,
    textStyle: TextStyle? = LARGE,
    minFontSize: TextUnit = PantrixTheme.typography.footnote.fontSize,
    colors: TextFieldColors? = null,
    outputTransformation: OutputTransformation? = null
) {
    PantrixAutoResizeTextField(
        state = state,
        modifier = Modifier.width(width),
        placeholder = placeholder,
        textStyle = textStyle,
        minFontSize = minFontSize,
        outputTransformation = outputTransformation,
        colors = colors,
        tagKey = key
    )
}

/** A field in the large style and one ink, in a box [height] tall: lower than a line of that style. */
@Composable
private fun LowAmount(
    state: TextFieldState,
    key: String,
    height: Dp = LOW,
    placeholder: String? = null
) {
    PantrixAutoResizeTextField(
        state = state,
        modifier = Modifier.width(BOX).height(height),
        placeholder = placeholder,
        textStyle = LARGE,
        colors = ONE_INK,
        tagKey = key
    )
}

/** A column on the page's colour, so that what is behind a field is known. */
@Composable
private fun OnThePage(content: @Composable () -> Unit) {
    Column(Modifier.background(PantrixTheme.colors.background)) { content() }
}

/** An icon at the size the platform's slot is made for. */
@Composable
private fun SlotIcon() {
    PantrixIcon(
        imageVector = PantrixIcons.Search,
        contentDescription = null,
        size = PantrixTheme.style(TextFieldStyle).iconSize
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

/** The character a password's transformation draws each character as. */
private const val DOT = "\u2022"

/** Zeros drawn after the text and never part of it, as an amount's decimals might be. */
private val WithZerosAfter = OutputTransformation { append(ZEROS_AFTER) }

/** The same zeros after a value. */
private val ShownWithZerosAfter = VisualTransformation { text ->
    TransformedText(AnnotatedString(text.text + ZEROS_AFTER), ZerosAfterMapping(text.length))
}

/** Where the caret goes in a text shown with zeros after it: nowhere past what is held. */
private class ZerosAfterMapping(private val held: Int) : OffsetMapping {
    override fun originalToTransformed(offset: Int): Int = offset

    override fun transformedToOriginal(offset: Int): Int = offset.coerceAtMost(held)
}

/** The same zeros, in a colour of their own. */
private val WithStyledZerosAfter = OutputTransformation {
    val held = length
    append(ZEROS_AFTER)
    addStyle(SpanStyle(color = Color(0xFF8D6E63)), held, length)
}

/**
 * The Android preset, which the tests that measure a field are drawn in. What is expected is worked out from the
 * style's own values, so these tests hold where the layout puts things for any numbers.
 */
private val ANDROID = TextFieldStyle.preset

/** A box narrower than the style's least, so that a few letters of a large text fill it. A dp is a pixel here. */
private val BOX = 240.dp
private const val BOX_PX = 240

/** A box narrower still, and how many frames a field is looked at for after its room changes. */
private val NARROWER_BOX = 160.dp

/** A box lower than a line of the large style, and one lower than a line of the smallest size. */
private val LOW = 44.dp
private val TOO_LOW = 30.dp

/** The smallest size unless told: the theme's footnote size. */
private val SMALLEST = 12.sp

/** What the whole pixels of a line's height leave of the size that is as low as a place, in sp. */
private const val SIZE_SLACK_SP = 1f
private const val FRAMES_TO_SETTLE = 3

/** The width of each of the four fields that stand side by side, which leaves a short text room between its slots. */
private val PAIR = 200.dp
private val PADDING_PX = ANDROID.horizontalPadding.value.toInt()
private val ROOM_PX = BOX_PX - PADDING_PX * 2

/** The body's size, and one a theme might change it to. */
private val BODY_SIZE = 16.sp
private val LARGER_BODY_SIZE = 20.sp

/** A style twice the body's size, which the footnote's size, the smallest unless told, is well under half of. */
private val LARGE = TextStyle(fontSize = 32.sp, lineHeight = 38.sp)
private val LARGER = TextStyle(fontSize = 36.sp, lineHeight = 42.sp)
private val HALF_THE_SIZE = 16.sp
private const val HALF = 0.5f
private const val NEARLY_TWICE = 1.7f

/**
 * A text that fits the box in the large style, one that fits it at more than the smallest size and less than all of
 * it, whatever the platform's font, and one that does not fit at half its size.
 */
private const val SHORT = "000"
private const val BROKEN = "0000000\n0000000"
private val LONG = "0".repeat(14)
private val VERY_LONG = "0".repeat(40)
private val SHARES_OF_A_LONG_TEXT = 0.45f..0.9f
private val ZEROS_AFTER = "0".repeat(11)

/** A colour for the text and the placeholder alike, so that the two are told apart by nothing but their place. */
private val ONE_INK = TextFieldColors(text = Color(0xFF1B5E20), placeholder = Color(0xFF1B5E20))

/** A colour for each part of a field, unlike the theme's, so that a part the other field drew otherwise shows. */
private val OWN = TextFieldColors(
    container = Color(0xFFFFF8E1),
    border = Color(0xFF00695C),
    text = Color(0xFF1B5E20),
    label = Color(0xFF0D47A1),
    placeholder = Color(0xFF8D6E63),
    supportingText = Color(0xFF455A64),
    icon = Color(0xFF827717)
)

/** A style of a caller's own, which changes where the box's edges and its text are. */
private val TALLER_AND_ROOMIER = TextFieldStyle(height = 56.dp, horizontalPadding = 20.dp)

/** The states the two text fields are compared in. */
private val LOOKS = listOf(
    Look("at rest"),
    Look("that is empty", text = "", placeholder = "0"),
    Look("in error", error = true),
    Look("that is disabled", enabled = false),
    Look("that is read only", readOnly = true),
    Look("that keeps its count to itself", counted = false),
    Look("in a style and colours of its own", style = TALLER_AND_ROOMIER, colors = OWN)
)

/** A caret's colour and an error's that no other part of a field is drawn in. */
private val CARETS = TextFieldColors(cursor = Color(0xFF00B8D4), error = Color(0xFFE65100))

/** Far enough in from the field's edge to be past the box's edge and the curve of its corners. */
private const val INSIDE_PX = 6

/** A blink is a second, the caret drawn for half of it: four looks a quarter of a second apart catch it. */
private const val LOOKS_IN_A_BLINK = 4
private const val BETWEEN_LOOKS_MS = 250L

/** How far a glyph's own edge can be from where its letter starts or ends, at the large size. */
private const val GLYPH_SLACK_PX = 3

/** The widest a letter can be at the smallest size a field's text is set in, the theme's footnote: its 12sp. */
private const val SMALLEST_LETTER_PX = 12

/** What rounding a height to whole pixels leaves, at either edge. */
private const val HEIGHT_SLACK_PX = 1.5f

/** Past the box's border, which is two pixels with the focus, and past the curve of its corners. */
private const val UNDER_THE_BORDER_PX = 3
private const val PAST_THE_CORNER_PX = 14
