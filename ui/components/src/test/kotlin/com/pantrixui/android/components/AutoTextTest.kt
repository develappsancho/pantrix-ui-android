package com.pantrixui.android.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.elements.autotext.PantrixAutoText
import com.pantrixui.android.components.elements.autotext.lineShare
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.elements.text.TextRole
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A text that shrinks to fit is the text, set in a smaller size where it is too long for the room it is given: a
 * width for one line, and a width, a height and a number of lines for several. It is as large as it can be with all
 * of it in view, is back at its size as soon as it fits, and at its smallest size it stops shrinking and is cut. A
 * text that fits is drawn as the text is, pixel for pixel.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class AutoTextTest {
    /** Every text as it was laid out, by its key and in order: the size a text is set in is the layout's own. */
    private val layouts = mutableMapOf<String, MutableList<TextLayoutResult>>()

    /** What keeps each text's layouts, by its key. */
    private val callbacks = mutableMapOf<String, (TextLayoutResult) -> Unit>()

    /** While it fits, the text that shrinks is the same pixels as the text, of a string and of spans alike. */
    @Test
    fun a_text_that_fits_is_drawn_as_the_text_is() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    FITTING.forEachIndexed { index, look ->
                        Row {
                            Box(Modifier.testTag("plain_$index").width(ROOM)) { look.Plain() }
                            Box(Modifier.testTag("auto_$index").width(ROOM)) { look.Auto() }
                            Box(Modifier.testTag("spans_$index").width(ROOM)) { look.AutoOfSpans() }
                        }
                    }
                    // A line height that is no round share of its size, where a pixel is no whole dp.
                    CompositionLocalProvider(LocalDensity provides Density(UNEVEN_DENSITY)) {
                        Box(Modifier.testTag("plain_small").width(ROOM)) { SMALL.Plain() }
                        Box(Modifier.testTag("auto_small").width(ROOM)) { SMALL.Auto() }
                    }
                }
            }
        }
        FITTING.forEachIndexed { index, look ->
            val plain = pixelsOf("plain_$index")
            assertSamePixels(plain, pixelsOf("auto_$index"), look.name)
            assertSamePixels(plain, pixelsOf("spans_$index"), "${look.name}, of spans")
        }
        assertSamePixels(pixelsOf("plain_small"), pixelsOf("auto_small"), SMALL.name)
    }

    /**
     * The two overloads are one component: a text of spans that has none is fitted and drawn as the same string is,
     * whatever is said of it.
     */
    @Test
    fun a_text_of_spans_is_fitted_and_drawn_as_the_same_string_is() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    TOO_LONG.forEachIndexed { index, look ->
                        Row {
                            Box(Modifier.testTag("auto_$index").width(ROOM)) { look.Auto(seen("auto_$index")) }
                            Box(Modifier.testTag("spans_$index").width(ROOM)) { look.AutoOfSpans(seen("spans_$index")) }
                        }
                    }
                }
            }
        }
        TOO_LONG.forEachIndexed { index, look ->
            assertTrue(sizeOf("auto_$index") < LARGE.fontSize, "${look.name} fits as it is, which tests nothing")
            assertEquals(sizeOf("auto_$index"), sizeOf("spans_$index"), "the size of ${look.name}, of spans")
            assertSamePixels(pixelsOf("auto_$index"), pixelsOf("spans_$index"), "${look.name}, of spans")
        }
    }

    /** A text that fits is a text: given no style, it is set in the type a text has by itself, in both its forms. */
    @Test
    fun a_text_given_no_style_is_set_in_the_label_type_in_both_its_forms() = runComposeUiTest {
        lateinit var label: TextStyle
        setContent {
            TestTheme {
                label = PantrixTheme.typography.label
                Column {
                    PantrixAutoText(text = "Plain", tagKey = "plain")
                    PantrixAutoText(text = AnnotatedString("Annotated"), tagKey = "annotated")
                }
            }
        }
        listOf("plain", "annotated").forEach { key ->
            val set = onNodeWithTag("AutoText_$key").textLayout().layoutInput.style
            assertEquals(label.fontSize, set.fontSize, "the size of $key, which fits as it is")
            assertEquals(label.fontWeight, set.fontWeight, "the weight of $key")
        }
    }

    @Test
    fun a_line_too_long_for_its_room_is_set_smaller_and_grows_back_as_it_is_shortened() = runComposeUiTest {
        var text by mutableStateOf(SHORT)
        setContent { TestTheme { OnThePage { Fitted(text, "amount") } } }
        assertEquals(LARGE.fontSize, sizeOf("amount"))
        val short = inkOf("AutoText_amount")
        text = LONG
        waitForIdle()
        val long = layoutOf("amount")
        val share = shareOf(long)
        assertTrue(share in SHARES_OF_A_LONG_TEXT, "the long text is set in $share of its size, which tests nothing")
        assertEquals(1, long.lineCount)
        assertFalse(long.hasVisualOverflow, "the long text is cut")
        // One line is set in its style as it is given: only its size is another.
        assertEquals(LARGE.lineHeight, long.layoutInput.style.lineHeight)
        // As wide as its room, to within what the halving of sizes and letters of whole pixels leave of it.
        val width = long.multiParagraph.maxIntrinsicWidth
        assertTrue(width <= ROOM_PX, "the long text is $width wide in a room of $ROOM_PX")
        assertTrue(width >= ROOM_PX - LONG.length - HALVING_SLACK_PX, "the long text is only $width wide")
        // And drawn as much smaller as that takes.
        assertEquals(short.height * share, inkOf("AutoText_amount").height.toFloat(), HEIGHT_SLACK_PX)
        text = SHORT
        waitForIdle()
        assertEquals(LARGE.fontSize, sizeOf("amount"))
        assertEquals(short, inkOf("AutoText_amount"), "the text, short again")
    }

    @Test
    fun several_lines_wrap_first_and_are_set_smaller_when_the_lines_run_out() = runComposeUiTest {
        var text by mutableStateOf(TWO_GROUPS)
        setContent { TestTheme { OnThePage { Fitted(text, "title", maxLines = 2) } } }
        val wrapped = layoutOf("title")
        assertEquals(LARGE.fontSize, wrapped.fontSize())
        assertEquals(2, wrapped.lineCount, "the two groups stand on one line, which tests nothing")
        val pitch = wrapped.getLineTop(1) - wrapped.getLineTop(0)
        text = SIX_GROUPS
        waitForIdle()
        val fitted = layoutOf("title")
        val share = shareOf(fitted)
        assertTrue(share in SHARES_OF_A_LONG_TEXT, "six groups are set in $share of their size, which tests nothing")
        assertEquals(2, fitted.lineCount)
        assertFalse(fitted.hasVisualOverflow, "the six groups are cut")
        assertEquals(SIX_GROUPS.length, fitted.getLineEnd(1, visibleEnd = true), "where the second line ends")
        // The lines of a smaller text are as much closer.
        assertEquals(pitch * share, fitted.getLineTop(1) - fitted.getLineTop(0), HEIGHT_SLACK_PX)
        text = TWO_GROUPS
        waitForIdle()
        assertEquals(LARGE.fontSize, sizeOf("title"))
    }

    @Test
    fun a_text_of_any_number_of_lines_is_fitted_to_the_height_it_is_given() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    listOf(SHORT_BOX, TALL_BOX).forEach { height ->
                        PantrixAutoText(
                            text = TWELVE_GROUPS,
                            modifier = Modifier.size(ROOM, height),
                            style = LARGE,
                            maxLines = Int.MAX_VALUE,
                            onTextLayout = seen("box_${height.value.toInt()}")
                        )
                    }
                }
            }
        }
        val short = layoutOf("box_${SHORT_BOX.value.toInt()}")
        val tall = layoutOf("box_${TALL_BOX.value.toInt()}")
        listOf(short to SHORT_BOX, tall to TALL_BOX).forEach { (layout, height) ->
            assertFalse(layout.hasVisualOverflow, "the text is cut in a box $height tall")
            assertTrue(layout.multiParagraph.height <= height.value, "the text is taller than its box of $height")
            assertTrue(shareOf(layout) in SHARES_OF_A_LONG_TEXT, "the text is set in ${shareOf(layout)} of its size")
        }
        assertTrue(tall.fontSize() > short.fontSize(), "a taller box does not let its text be larger")
        // As large as it can be: the lines fill the box to within one of them.
        val line = short.getLineBottom(0) - short.getLineTop(0)
        assertTrue(short.multiParagraph.height > SHORT_BOX.value - line * 2, "the text leaves room for a larger size")
    }

    /**
     * A room that gets lower has its text set smaller at once, and one that gets taller has it set larger again:
     * Foundation does not lay a text out again for a room that only got taller, so the text is told to be.
     */
    @Test
    fun a_room_that_gets_taller_lets_its_text_be_larger_again() = runComposeUiTest {
        var height by mutableStateOf(TALL_BOX)
        val text = AnnotatedString(TWELVE_GROUPS)
        setContent {
            TestTheme {
                Row {
                    Box(Modifier.size(ROOM, height)) {
                        PantrixAutoText(
                            text = TWELVE_GROUPS,
                            style = LARGE,
                            maxLines = Int.MAX_VALUE,
                            onTextLayout = seen("string")
                        )
                    }
                    Box(Modifier.size(ROOM, height)) {
                        PantrixAutoText(text, style = LARGE, maxLines = Int.MAX_VALUE, onTextLayout = seen("spans"))
                    }
                }
            }
        }
        listOf("string", "spans").forEach { key ->
            height = TALL_BOX
            waitForIdle()
            val inTheTallBox = sizeOf(key)
            height = SHORT_BOX
            waitForIdle()
            assertTrue(sizeOf(key) < inTheTallBox, "a lower box does not have its text of a $key set smaller")
            height = TALL_BOX
            waitForIdle()
            assertEquals(inTheTallBox, sizeOf(key), "the size of the text of a $key in a box that is tall again")
            assertFalse(layoutOf(key).hasVisualOverflow, "the text of a $key is cut in a box that is tall again")
        }
    }

    @Test
    fun at_its_smallest_size_the_text_stops_shrinking_and_is_cut() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    Fitted(VERY_LONG, "line", minFontSize = HALF_THE_SIZE)
                    Fitted(TWELVE_GROUPS + TWELVE_GROUPS, "lines", minFontSize = HALF_THE_SIZE, maxLines = 2)
                }
            }
        }
        listOf("line" to 1, "lines" to 2).forEach { (key, lines) ->
            val layout = layoutOf(key)
            assertEquals(HALF_THE_SIZE, layout.fontSize(), "the size of $key")
            assertEquals(lines, layout.lineCount, "the lines of $key")
            assertTrue(layout.hasVisualOverflow, "$key is not cut, which tests nothing")
        }
    }

    /**
     * A size in em is that share of the text's own, and no smaller size than the text's own is no shrinking. A size of
     * nothing sets no end to it.
     */
    @Test
    fun the_smallest_size_is_a_share_of_the_text_s_own_and_never_more_than_all_of_it() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    Fitted(VERY_LONG, "sp", minFontSize = HALF_THE_SIZE)
                    Fitted(VERY_LONG, "em", minFontSize = HALF.em)
                    Fitted(VERY_LONG, "larger", minFontSize = LARGE.fontSize * 2)
                    Fitted(VERY_LONG + VERY_LONG, "none", minFontSize = 0.sp)
                }
            }
        }
        assertEquals(HALF_THE_SIZE, sizeOf("em"))
        assertSamePixels(pixelsOf("AutoText_sp"), pixelsOf("AutoText_em"), "a smallest size in em and the same in sp")
        assertEquals(LARGE.fontSize, sizeOf("larger"))
        val smallest = layoutOf("none")
        assertFalse(smallest.hasVisualOverflow, "a text with no smallest size is cut")
        assertTrue(shareOf(smallest) < HALF / 2, "the text is set in ${shareOf(smallest)} of its size")
    }

    /**
     * A text is set in the same size however it would be cut: with an ellipsis, or clipped.
     */
    @Test
    fun a_text_is_set_smaller_whichever_way_it_would_be_cut() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    CUTS.forEachIndexed { index, cut ->
                        Fitted(LONG, "line_$index", overflow = cut)
                        Fitted(SIX_GROUPS, "lines_$index", maxLines = 2, overflow = cut)
                    }
                }
            }
        }
        CUTS.forEachIndexed { index, cut ->
            listOf("line", "lines").forEach { key ->
                val layout = layoutOf("${key}_$index")
                assertFalse(layout.hasVisualOverflow, "$key cut by $cut is cut")
                assertEquals(sizeOf("${key}_0"), layout.fontSize(), "the size of $key cut by $cut")
                assertTrue(shareOf(layout) in SHARES_OF_A_LONG_TEXT, "$key cut by $cut is set in ${shareOf(layout)}")
            }
        }
    }

    @Test
    fun a_line_that_is_offered_all_the_width_there_is_keeps_its_size() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.width(ROOM).horizontalScroll(rememberScrollState())) {
                    PantrixAutoText(text = VERY_LONG, style = LARGE, onTextLayout = seen("endless"))
                }
            }
        }
        val layout = layoutOf("endless")
        assertEquals(LARGE.fontSize, layout.fontSize())
        assertTrue(layout.size.width > ROOM_PX, "the line is ${layout.size.width} wide and fits, which tests nothing")
    }

    /**
     * A text that does not wrap has only the lines its own breaks give it: the longest of them is what is fitted,
     * though the text may take more lines than it has.
     */
    @Test
    fun a_text_that_does_not_wrap_is_fitted_to_its_longest_line() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    Fitted("$SHORT\n$LONG", "lines", maxLines = 2, overflow = TextOverflow.Clip, softWrap = false)
                    Fitted(THREE_GROUPS, "line", maxLines = 3, overflow = TextOverflow.Clip, softWrap = false)
                    Fitted(THREE_GROUPS, "wrapped", maxLines = 3, overflow = TextOverflow.Clip)
                }
            }
        }
        val layout = layoutOf("lines")
        assertEquals(2, layout.lineCount)
        assertFalse(layout.hasVisualOverflow, "the lines are cut")
        assertTrue(shareOf(layout) in SHARES_OF_A_LONG_TEXT, "the lines are set in ${shareOf(layout)} of their size")
        assertTrue(layout.getLineRight(1) <= ROOM_PX, "the long line ends at ${layout.getLineRight(1)}")
        // Three groups fit three lines as they are where they wrap, and are set smaller to stand on one where not.
        assertEquals(LARGE.fontSize, sizeOf("wrapped"))
        assertEquals(1, layoutOf("line").lineCount)
        assertFalse(layoutOf("line").hasVisualOverflow, "the line that does not wrap is cut")
        assertTrue(sizeOf("line") < LARGE.fontSize, "the line that does not wrap is not set smaller")
    }

    /** The text follows what it is given, each by itself: its room, its style, its lines and its smallest size. */
    @Test
    fun a_room_a_style_the_lines_and_a_smallest_size_that_change_are_followed() = runComposeUiTest {
        var width by mutableStateOf(ROOM)
        var style by mutableStateOf(LARGE)
        var maxLines by mutableStateOf(1)
        var smallest by mutableStateOf(1.sp)
        setContent {
            TestTheme {
                OnThePage { Fitted(SIX_GROUPS, "text", width, style, minFontSize = smallest, maxLines = maxLines) }
            }
        }
        val onOneLine = sizeOf("text")
        assertTrue(onOneLine < LARGE.fontSize, "six groups fit on a line in $onOneLine, which tests nothing")
        width = ROOM * 2
        waitForIdle()
        val inTwiceTheRoom = sizeOf("text")
        assertTrue(inTwiceTheRoom > onOneLine, "a wider room does not let the text be larger")
        width = ROOM
        waitForIdle()
        assertEquals(onOneLine, sizeOf("text"))
        maxLines = 2
        waitForIdle()
        val onTwoLines = sizeOf("text")
        assertTrue(onTwoLines > onOneLine, "a second line does not let the text be larger")
        assertTrue(layoutOf("text").layoutInput.style.lineHeight.isEm, "the lines of a text of two do not follow it")
        // A style of half the size, with lines further apart for their size.
        style = HALVED
        waitForIdle()
        assertTrue(sizeOf("text") <= HALVED.fontSize, "a text is set in ${sizeOf("text")}, larger than its style")
        assertEquals(HALVED.lineHeight.value / HALVED.fontSize.value, lineShareOf("text"), SHARE_SLACK)
        style = LARGE
        waitForIdle()
        assertEquals(onTwoLines, sizeOf("text"))
        assertEquals(LARGE.lineHeight.value / LARGE.fontSize.value, lineShareOf("text"), SHARE_SLACK)
        maxLines = 1
        waitForIdle()
        assertEquals(onOneLine, sizeOf("text"))
        smallest = HALF_THE_SIZE
        waitForIdle()
        assertEquals(HALF_THE_SIZE, sizeOf("text"))
    }

    /**
     * A parent that asks how tall its content would be before it measures it offers a height with no end each time
     * it asks. That is no room that got taller: the text is not laid out again and again for it.
     */
    @Test
    fun a_parent_that_asks_how_large_the_text_would_be_does_not_have_it_laid_out_again() = runComposeUiTest {
        mainClock.autoAdvance = false
        var width by mutableStateOf(ROOM)
        setContent {
            TestTheme {
                Row(Modifier.width(width).height(IntrinsicSize.Min)) {
                    PantrixAutoText(SIX_GROUPS, style = LARGE, maxLines = Int.MAX_VALUE, onTextLayout = seen("asked"))
                }
            }
        }
        repeat(FRAMES_TO_SETTLE) { advanceTimeByFrame() }
        // A width that changes has the parent ask, and measure, once more.
        layouts.clear()
        width = ROOM * 2
        repeat(FRAMES_TO_SETTLE * 2) { advanceTimeByFrame() }
        val laidOut = layouts["asked"].orEmpty().size
        assertEquals(1, laidOut, "how often a text in a parent that asks was laid out for one change of width")
    }

    /** A text that is given another callback tells it of its layout, as the text does, and no longer the first. */
    @Test
    fun a_callback_that_changes_is_the_one_that_is_told() = runComposeUiTest {
        var told by mutableStateOf(seen("first"))
        setContent { TestTheme { PantrixAutoText(LONG, IN_THE_ROOM, LARGE, onTextLayout = told) } }
        val fitted = sizeOf("first")
        layouts.clear()
        told = seen("second")
        waitForIdle()
        assertEquals(fitted, sizeOf("second"))
        assertEquals(setOf("second"), layouts.keys)
    }

    /** The size is found while the text is laid out: no frame shows the text in another. */
    @Test
    fun the_first_frame_shows_the_text_fitted() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            TestTheme {
                OnThePage {
                    Fitted(LONG, "line")
                    Fitted(SIX_GROUPS, "lines", maxLines = 2)
                }
            }
        }
        waitForIdle()
        listOf("line", "lines").forEach { key ->
            val first = assertNotNull(layouts[key]?.first(), "$key is not laid out in its first frame")
            assertFalse(first.hasVisualOverflow, "$key is cut in its first frame")
            assertTrue(shareOf(first) in SHARES_OF_A_LONG_TEXT, "$key is first set in ${shareOf(first)} of its size")
        }
        repeat(FRAMES_TO_SETTLE) { advanceTimeByFrame() }
        listOf("line", "lines").forEach { key ->
            assertEquals(layouts.getValue(key).first().fontSize(), sizeOf(key), "the size $key settles in")
        }
    }

    /** A style whose size is a share of the size around it has no smaller size in sp to be set in. */
    @Test
    fun a_style_whose_size_is_not_in_sp_is_not_shrunk() = runComposeUiTest {
        val relative = TextStyle(fontSize = 2.em)
        setContent {
            TestTheme {
                OnThePage {
                    Box(Modifier.testTag("plain")) { PantrixText(VERY_LONG, IN_THE_ROOM, relative, maxLines = 1) }
                    Box(Modifier.testTag("auto")) { PantrixAutoText(VERY_LONG, IN_THE_ROOM, relative) }
                }
            }
        }
        assertSamePixels(pixelsOf("plain"), pixelsOf("auto"), "a text in a size of 2 em")
    }

    /**
     * The line's share of the size is worked out in pixels, so it is worked out again where a pixel changes: in this
     * style it is a hair less at three pixels to the dp than at one, where a number is in single precision.
     */
    @Test
    fun a_density_that_changes_is_followed() = runComposeUiTest {
        var density by mutableStateOf(1f)
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalDensity provides Density(density)) {
                    PantrixAutoText(SHORT, style = A_HAIR_OVER, maxLines = 2, onTextLayout = seen("lines"))
                }
            }
        }
        listOf(1f, THREE_TO_THE_DP).forEach { pixels ->
            density = pixels
            waitForIdle()
            val share = lineShare(A_HAIR_OVER.lineHeight.value * pixels, A_HAIR_OVER.fontSize.value * pixels)
            assertEquals(share, lineShareOf("lines"), "the line's share of its size at $pixels pixels to the dp")
        }
    }

    /**
     * A text that can be selected shows it when it is pressed and held, and one that cannot stays as it is.
     *
     * On Android 8.1: from Android 9 a long press shows the system's magnifier too, which has no surface to draw on in
     * a test's window, and before 8.0 a node cannot be captured.
     */
    @Test
    @Config(sdk = [Build.VERSION_CODES.O_MR1])
    fun a_selectable_text_is_selected_by_a_long_press() = runComposeUiTest {
        setContent {
            TestTheme {
                // Apart, so that the handles of one selection are not over the next text.
                Column(Modifier.background(PantrixTheme.colors.background), Arrangement.spacedBy(APART)) {
                    PantrixAutoText(text = SHORT, style = LARGE, tagKey = "plain")
                    PantrixAutoText(text = SHORT, style = LARGE, selectable = true, tagKey = "selectable")
                    PantrixAutoText(text = AnnotatedString(SHORT), style = LARGE, selectable = true, tagKey = "spans")
                }
            }
        }
        listOf("plain" to false, "selectable" to true, "spans" to true).forEach { (key, selects) ->
            val before = pixelsOf("AutoText_$key")
            onNodeWithTag("AutoText_$key").performTouchInput { longClick() }
            waitForIdle()
            assertEquals(selects, before.differsFrom(pixelsOf("AutoText_$key")), "whether a long press shows on $key")
        }
    }

    @Test
    fun a_tag_key_tags_the_text_and_its_role_reaches_a_screen_reader() = runComposeUiTest {
        setContent {
            TestTheme {
                TestScope("Home") {
                    Column {
                        PantrixAutoText(text = "Balance", role = TextRole.Heading(level = 1), tagKey = "balance")
                        PantrixAutoText(text = "Untagged")
                        PantrixAutoText(text = "TL", role = TextRole.Decorative, tagKey = "currency")
                        PantrixAutoText(
                            text = AnnotatedString("Account"),
                            role = TextRole.Heading(level = 2),
                            tagKey = "account"
                        )
                    }
                }
            }
        }
        onNodeWithTag("Home.AutoText_balance")
            .assertTextEquals("Balance")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
        onNodeWithText("Untagged").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.TestTag))
        onNodeWithTag("Home.AutoText_currency")
            .assert(hiddenFromScreenReaders)
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Text))
        onNodeWithTag("Home.AutoText_account")
            .assertTextEquals("Account")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
    }

    /**
     * A text of spans is fitted as a plain one is. A span's size in em is its share of the size the text is set in,
     * as it is of the text's own, and what stands in the text's placeholders stands in it still.
     */
    @Test
    fun a_text_of_spans_is_fitted_with_its_spans_and_what_stands_in_it() = runComposeUiTest {
        val mark = SpanStyle(color = MARK, fontSize = HALF.em)
        val spanned = buildAnnotatedString {
            append(LONG)
            withStyle(mark) { append(MARKED) }
            appendInlineContent("unit", "TL")
        }
        val short = buildAnnotatedString {
            append(SHORT)
            withStyle(mark) { append(MARKED) }
        }
        val unit = InlineTextContent(Placeholder(1.em, 1.em, PlaceholderVerticalAlign.Center)) {
            Box(Modifier.testTag("unit").size(UNIT))
        }
        setContent {
            TestTheme {
                OnThePage {
                    PantrixAutoText(
                        text = spanned,
                        modifier = Modifier.width(ROOM),
                        style = LARGE,
                        selectable = true,
                        inlineContent = mapOf("unit" to unit),
                        onTextLayout = seen("spanned"),
                        tagKey = "spanned"
                    )
                    Fitted(LONG, "plain")
                    PantrixText(text = short, style = LARGE, onTextLayout = seen("unshrunk"))
                }
            }
        }
        val layout = layoutOf("spanned")
        assertFalse(layout.hasVisualOverflow, "the text of spans is cut")
        assertTrue(layout.fontSize() < sizeOf("plain"), "what is added to a text does not make it smaller")
        onNodeWithTag("unit").assertExists()
        // A marked letter is half as wide as the others: in a text that was not shrunk, and in the one that was.
        val unshrunk = layoutOf("unshrunk")
        val share = unshrunk.getBoundingBox(SHORT.length).width / unshrunk.getBoundingBox(0).width
        assertEquals(HALF, share, SHARE_SLACK, "the share of the other letters a marked one is, in a text")
        val marked = layout.getBoundingBox(LONG.length).width / layout.getBoundingBox(0).width
        assertEquals(HALF, marked, SHARE_SLACK, "the share of the other letters a marked one is, in a text set smaller")
    }

    /** A column on the page's colour, so that what is behind a text is known. */
    @Composable
    private fun OnThePage(content: @Composable () -> Unit) {
        Column(Modifier.background(PantrixTheme.colors.background)) { content() }
    }

    /** A text [ROOM] wide in the large style unless told, whose layouts are kept under [key], which is its tag too. */
    @Composable
    private fun Fitted(
        text: String,
        key: String,
        width: Dp = ROOM,
        style: TextStyle = LARGE,
        minFontSize: TextUnit = PantrixTheme.typography.footnote.fontSize,
        maxLines: Int = 1,
        overflow: TextOverflow = TextOverflow.Ellipsis,
        softWrap: Boolean = true
    ) {
        PantrixAutoText(
            text = text,
            modifier = Modifier.width(width),
            style = style,
            minFontSize = minFontSize,
            maxLines = maxLines,
            overflow = overflow,
            softWrap = softWrap,
            onTextLayout = seen(key),
            tagKey = key
        )
    }

    /**
     * Keeps each layout of the text [key]. It is the same callback each time it is asked for: a text that is given
     * another one is laid out again for that alone, which would hide a text that does not follow what it is told.
     */
    private fun seen(key: String): (TextLayoutResult) -> Unit =
        callbacks.getOrPut(key) { { layouts.getOrPut(key, ::mutableListOf) += it } }

    /** The text [key] as it was last laid out. */
    private fun ComposeUiTest.layoutOf(key: String): TextLayoutResult {
        waitForIdle()
        return assertNotNull(layouts[key]?.lastOrNull(), "$key was not laid out")
    }

    /** The size the text [key] is set in. */
    private fun ComposeUiTest.sizeOf(key: String): TextUnit = layoutOf(key).fontSize()

    /** The share of its size that a line of the text [key] is tall, where its style says it as a share. */
    private fun ComposeUiTest.lineShareOf(key: String): Float = layoutOf(key).layoutInput.style.lineHeight.value

    /** What is tagged [tag] as it is drawn, with what is behind it. */
    private fun ComposeUiTest.pixelsOf(tag: String): PixelMap = onNodeWithTag(tag).captureToImage().toPixelMap()

    /** Where the text tagged [tag] is drawn: what is not the page behind it. */
    private fun ComposeUiTest.inkOf(tag: String): IntRect {
        val pixels = pixelsOf(tag)
        return assertNotNull(pixels.boundsOfAnythingBut(pixels[0, 0]), "no text is drawn in $tag")
    }
}

/** The size a text is laid out in. */
private fun TextLayoutResult.fontSize(): TextUnit = layoutInput.style.fontSize

/** The share of its largest size a text in the large style is set in. */
private fun shareOf(layout: TextLayoutResult): Float = layout.fontSize().value / LARGE.fontSize.value

/** Whether any pixel of [other] is not this one's: the two are not drawn alike. */
private fun PixelMap.differsFrom(other: PixelMap): Boolean =
    (0 until height).any { y -> (0 until width).any { x -> !other[x, y].isCloseTo(this[x, y]) } }

/**
 * What is said of a text, for the text, the text that shrinks and the text of spans that shrinks to be drawn with
 * the same things said of each.
 */
@Suppress("LongParameterList") // What is said of a text: each of the three components is told all of it.
private class TextLook(
    val name: String,
    val text: String,
    val style: TextStyle = LARGE,
    val minFontSize: TextUnit = SMALLEST,
    val color: Color = Color.Unspecified,
    val textAlign: TextAlign? = null,
    val maxLines: Int = 1,
    val minLines: Int = 1,
    val overflow: TextOverflow = TextOverflow.Ellipsis,
    val softWrap: Boolean = true
) {
    @Composable
    fun Plain() {
        PantrixText(text, FILLED, style, color, textAlign, maxLines, minLines, overflow, softWrap)
    }

    @Composable
    fun Auto(onTextLayout: ((TextLayoutResult) -> Unit)? = null) {
        PantrixAutoText(
            text = text,
            modifier = FILLED,
            style = style,
            minFontSize = minFontSize,
            color = color,
            textAlign = textAlign,
            maxLines = maxLines,
            minLines = minLines,
            overflow = overflow,
            softWrap = softWrap,
            onTextLayout = onTextLayout
        )
    }

    @Composable
    fun AutoOfSpans(onTextLayout: ((TextLayoutResult) -> Unit)? = null) {
        PantrixAutoText(
            text = AnnotatedString(text),
            modifier = FILLED,
            style = style,
            minFontSize = minFontSize,
            color = color,
            textAlign = textAlign,
            maxLines = maxLines,
            minLines = minLines,
            overflow = overflow,
            softWrap = softWrap,
            onTextLayout = onTextLayout
        )
    }
}

/** The room a text is fitted to. A dp is a pixel here. */
private val ROOM = 240.dp
private const val ROOM_PX = 240

/** As wide as the room, so that where a text's lines are aligned shows. */
private val FILLED = Modifier.fillMaxWidth()
private val IN_THE_ROOM = Modifier.width(ROOM)

/** How far apart the texts of a test stand where what is drawn around one must not reach the next. */
private val APART = 64.dp

/** The heights of two boxes for a text of any number of lines. */
private val SHORT_BOX = 100.dp
private val TALL_BOX = 180.dp

/**
 * A style twice the body's size, which the footnote's size, the smallest unless told, is well under half of, and one
 * of half its size whose lines are further apart for their size.
 */
private val LARGE = TextStyle(fontSize = 32.sp, lineHeight = 38.sp)
private val HALVED = TextStyle(fontSize = 16.sp, lineHeight = 24.sp)
private val HALF_THE_SIZE = 16.sp
private const val HALF = 0.5f

/** The smallest size unless told: the theme's footnote size. */
private val SMALLEST = 12.sp

/**
 * A text that fits the room in the large style, one that fits it at more than the smallest size and less than all of
 * it, whatever the platform's font, and one that does not fit at half its size.
 */
private const val SHORT = "000"
private val LONG = "0".repeat(16)
private val VERY_LONG = "0".repeat(40)
private val SHARES_OF_A_LONG_TEXT = 0.4f..0.9f

/**
 * Groups of seven letters with a space between them. Two do not fit a line in the large style and stand on a line
 * each, and six stand on two lines, three to a line, in a size well over the smallest.
 */
private const val GROUP = "0000000"
private val TWO_GROUPS = groups(2)
private val THREE_GROUPS = groups(3)
private val SIX_GROUPS = groups(6)
private val TWELVE_GROUPS = groups(12)

private fun groups(count: Int): String = List(count) { GROUP }.joinToString(" ")

/** The ways a text that does not fit is cut. */
private val CUTS = listOf(
    TextOverflow.Clip,
    TextOverflow.Ellipsis,
    TextOverflow.Visible,
    TextOverflow.StartEllipsis,
    TextOverflow.MiddleEllipsis
)

/** A span's colour, the letters it marks, and how large what stands in the text is drawn. */
private val MARK = Color(0xFFD50000)
private const val MARKED = "00"
private val UNIT = 8.dp

/**
 * How far the share of a marked letter can be from its share in a text of another size: where letters are whole
 * pixels wide, the two widths are rounded each on its own.
 */
private const val SHARE_SLACK = 0.07f

/** The texts that fit, as the text and the text that shrinks are drawn side by side. */
private val FITTING = listOf(
    TextLook("a line", SHORT),
    TextLook("a line at the room's end", SHORT, textAlign = TextAlign.End),
    TextLook("a line in a colour of its own", SHORT, color = MARK),
    TextLook("a line that is as tall as two", SHORT, maxLines = 2, minLines = 2),
    TextLook("two lines", TWO_GROUPS, maxLines = 2),
    TextLook("two lines of three, in the middle", TWO_GROUPS, maxLines = 3, textAlign = TextAlign.Center)
)

/** The texts that do not fit, as the text that shrinks is drawn side by side with the same text of spans. */
private val TOO_LONG = listOf(
    TextLook("a line", LONG),
    TextLook("a line in a colour of its own, at the room's end", LONG, color = MARK, textAlign = TextAlign.End),
    TextLook("a line at its smallest size", VERY_LONG, minFontSize = HALF_THE_SIZE),
    TextLook("a clipped line at its smallest", VERY_LONG, minFontSize = HALF_THE_SIZE, overflow = TextOverflow.Clip),
    TextLook("two lines", SIX_GROUPS, maxLines = 2),
    TextLook("two lines that are as tall as three", SIX_GROUPS, maxLines = 3, minLines = 3),
    TextLook("lines that do not wrap", "$SHORT\n$LONG", maxLines = 2, overflow = TextOverflow.Clip, softWrap = false),
    TextLook("a line that does not wrap", THREE_GROUPS, maxLines = 3, overflow = TextOverflow.Clip, softWrap = false)
)

/** Three lines in a small style, where a line is no round share of the size and a pixel is not a whole dp. */
private val SMALL = TextLook(
    name = "lines whose height is no round share of their size",
    text = groups(8),
    style = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    maxLines = 4
)
private const val UNEVEN_DENSITY = 2.625f

/**
 * A style whose line, taken as a plain share of its size, comes out a hair over itself at three pixels to the dp, and
 * not at one.
 */
private val A_HAIR_OVER = TextStyle(fontSize = 9.sp, lineHeight = 10.sp)
private const val THREE_TO_THE_DP = 3f

/** How many frames a text is looked at for after it is composed. */
private const val FRAMES_TO_SETTLE = 3

/** What the halving of sizes can leave a line short of its room, and what rounding a height to pixels leaves. */
private const val HALVING_SLACK_PX = 2
private const val HEIGHT_SLACK_PX = 1.5f
