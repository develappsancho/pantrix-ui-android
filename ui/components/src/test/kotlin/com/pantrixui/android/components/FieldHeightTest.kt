package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.inputs.autoresizetextfield.PantrixAutoResizeTextField
import com.pantrixui.android.components.inputs.filledautoresizetextfield.PantrixFilledAutoResizeTextField
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldColors
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldStyle
import com.pantrixui.android.components.inputs.filledtextfield.PantrixFilledTextField
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A field that is given a height keeps to it. Its label, its box and what is under the box are all within the height,
 * the box has what the others leave of it, and a text too long for the box scrolls inside the box. Nothing of the
 * field is drawn over what stands above it or below it. A field that is given no height, or more than it needs, is
 * laid out as it always was.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every height a field can be given, for both fields, each with its label, box and help.
class FieldHeightTest {
    private var density = Density(1f)

    /** The room between the box and the texts above and below it, in pixels. */
    private var gap = 0

    /**
     * The box of a field with a label above it and help below it takes what the two leave of the field's height, and
     * its text scrolls in that. The help would otherwise be drawn over what follows the field.
     */
    @Test
    fun a_field_of_several_lines_keeps_its_label_its_box_and_its_help_within_its_height() = runComposeUiTest {
        var asked = 0
        setContent {
            TestTheme {
                OnAPage {
                    PantrixTextField(
                        state = rememberTextFieldState(TWELVE_LINES),
                        modifier = Modifier.fillMaxWidth().height(HEIGHT),
                        label = labelOf("state"),
                        supportingText = helpOf("state"),
                        maxLength = 200,
                        lineLimits = TextFieldLineLimits.MultiLine(),
                        colors = EDGED,
                        tagKey = "state"
                    )
                    Between()
                    PantrixTextField(
                        value = TWELVE_LINES,
                        onValueChange = { asked++ },
                        modifier = Modifier.fillMaxWidth().height(HEIGHT),
                        label = labelOf("value"),
                        supportingText = helpOf("value"),
                        singleLine = false,
                        colors = EDGED,
                        tagKey = "value"
                    )
                    Between()
                    // No taller than the height, and told no least height: it is the text that makes the field tall.
                    PantrixTextField(
                        state = rememberTextFieldState(TWELVE_LINES),
                        modifier = Modifier.fillMaxWidth().heightIn(max = HEIGHT),
                        label = labelOf("most"),
                        supportingText = helpOf("most"),
                        lineLimits = TextFieldLineLimits.MultiLine(),
                        colors = EDGED,
                        tagKey = "most"
                    )
                }
            }
        }
        listOf("state", "value", "most").forEach { key ->
            val field = rectOf("TextField_$key")
            val label = rectOfText(labelOf(key))
            val help = rectOfText(helpOf(key))
            val box = boxOf("TextField_$key", EDGE)
            assertEquals(HEIGHT.px, field.height, "the height of the field $key")
            assertEquals(field.top, label.top, "the top of the label of $key")
            assertEquals(label.bottom + gap, box.top, "the top of the box of $key")
            assertEquals(help.top - gap, box.bottom, "the bottom of the box of $key")
            assertEquals(field.bottom, help.bottom, "the bottom of the help of $key")
            assertTrue(textHeightOf("TextField_$key") > box.height, "the text of $key fits its box")
        }
        assertNothingIsDrawnOutside("TextField_state", "TextField_value", "TextField_most")
        assertEquals(0, asked, "a field that only lays its text out asks for no change")
    }

    /**
     * A filled field's text stays in its box: the box has what the help leaves of the height, the text has what the
     * paddings and the label's line leave of the box, and a bar shows that it scrolls. The text would otherwise run
     * out of the box, and the box's label over what stands above the field.
     */
    @Test
    fun a_filled_field_of_several_lines_keeps_its_text_in_its_box_and_its_help_within_its_height() = runComposeUiTest {
        setContent {
            TestTheme {
                OnAPage {
                    PantrixFilledTextField(
                        state = rememberTextFieldState(TWELVE_LINES),
                        modifier = Modifier.fillMaxWidth().height(HEIGHT),
                        label = labelOf("state"),
                        supportingText = helpOf("state"),
                        lineLimits = TextFieldLineLimits.MultiLine(),
                        colors = FILLED,
                        tagKey = "state"
                    )
                    Between()
                    PantrixFilledTextField(
                        value = TWELVE_LINES,
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth().height(HEIGHT),
                        label = labelOf("value"),
                        supportingText = helpOf("value"),
                        singleLine = false,
                        colors = FILLED,
                        tagKey = "value"
                    )
                    Between()
                    PantrixFilledTextField(
                        state = rememberTextFieldState("Ring twice"),
                        modifier = Modifier.fillMaxWidth().height(HEIGHT),
                        label = labelOf("short"),
                        supportingText = helpOf("short"),
                        lineLimits = TextFieldLineLimits.MultiLine(),
                        colors = FILLED,
                        tagKey = "short"
                    )
                }
            }
        }
        listOf("state", "value").forEach { key ->
            val field = rectOf("FilledTextField_$key")
            val label = rectOfText(labelOf(key))
            val help = rectOfText(helpOf(key))
            val box = boxOf("FilledTextField_$key", FILL)
            assertEquals(HEIGHT.px, field.height, "the height of the field $key")
            assertEquals(field.top, box.top, "the top of the box of $key")
            assertEquals(help.top - gap, box.bottom, "the bottom of the box of $key")
            assertEquals(field.bottom, help.bottom, "the bottom of the help of $key")
            assertTrue(label.top >= box.top && label.bottom <= box.bottom, "the label of $key is at $label, in $box")
            assertTrue(textHeightOf("FilledTextField_$key") > box.height, "the text of $key fits its box")
            // The text scrolls between the box's paddings: it is cut where the padding under it starts.
            val sides = FILLED_STYLE.horizontalPadding.px
            val padding = FILLED_STYLE.verticalPadding.px
            val under = IntRect(box.left + sides, box.bottom - padding, box.right - sides, box.bottom)
            assertNull(page().boundsOfAnythingBut(FILL, within = under), "the padding under the text of $key")
        }
        // The field on a state tells how far its text is scrolled, and the bar shows it: in the box's padding at
        // its end, however short the lines of the text are.
        val bar = assertNotNull(barOf("FilledTextField_state"), "a text that runs past its box shows no bar")
        val box = boxOf("FilledTextField_state", FILL)
        assertTrue(bar.left >= box.right - FILLED_STYLE.horizontalPadding.px && bar.right <= box.right, "the bar, $bar")
        assertNull(barOf("FilledTextField_short"), "a text that fits its box shows a bar")
        assertNothingIsDrawnOutside("FilledTextField_state", "FilledTextField_value", "FilledTextField_short")
    }

    /**
     * The fields that set their text smaller are drawn by the same boxes: in a height that holds fewer lines than
     * they may take, they keep to the height as well.
     */
    @Test
    fun a_field_that_shrinks_its_text_keeps_within_its_height_too() = runComposeUiTest {
        setContent {
            TestTheme {
                OnAPage {
                    PantrixAutoResizeTextField(
                        state = rememberTextFieldState(TWELVE_LINES),
                        modifier = Modifier.fillMaxWidth().height(HEIGHT),
                        label = labelOf("plain"),
                        supportingText = helpOf("plain"),
                        lineLimits = EIGHT_LINES,
                        colors = EDGED,
                        tagKey = "plain"
                    )
                    Between()
                    PantrixFilledAutoResizeTextField(
                        state = rememberTextFieldState(TWELVE_LINES),
                        modifier = Modifier.fillMaxWidth().height(HEIGHT),
                        label = labelOf("filled"),
                        supportingText = helpOf("filled"),
                        lineLimits = EIGHT_LINES,
                        colors = FILLED,
                        tagKey = "filled"
                    )
                }
            }
        }
        val plain = rectOf("AutoResizeTextField_plain")
        val filled = rectOf("FilledAutoResizeTextField_filled")
        val plainBox = boxOf("AutoResizeTextField_plain", EDGE)
        assertEquals(rectOfText(helpOf("plain")).top - gap, plainBox.bottom, "the bottom of the plain box")
        assertEquals(plain.bottom, rectOfText(helpOf("plain")).bottom, "the bottom of the help of the plain field")
        val filledBox = boxOf("FilledAutoResizeTextField_filled", FILL)
        assertEquals(rectOfText(helpOf("filled")).top - gap, filledBox.bottom, "the bottom of the filled box")
        assertEquals(filled.bottom, rectOfText(helpOf("filled")).bottom, "the bottom of the help of the filled field")
        assertNothingIsDrawnOutside("AutoResizeTextField_plain", "FilledAutoResizeTextField_filled")
    }

    /**
     * A field in less height than it needs has a box that is lower than its style says, and nothing of it outside
     * the height: the box gives way, since the label and the help cannot. In less height than the label and the help
     * take by themselves the box has none, and the field is still laid out.
     */
    @Test
    @Suppress("LongMethod") // Both fields, each measured part by part.
    fun a_field_in_less_height_than_it_needs_gives_up_its_box_and_not_its_bounds() = runComposeUiTest {
        setContent {
            TestTheme {
                OnAPage {
                    PantrixTextField(
                        state = rememberTextFieldState("Ada"),
                        modifier = Modifier.fillMaxWidth().height(LOW),
                        label = labelOf("plain"),
                        supportingText = helpOf("plain"),
                        colors = EDGED,
                        tagKey = "plain"
                    )
                    Between()
                    PantrixFilledTextField(
                        state = rememberTextFieldState("Ada"),
                        modifier = Modifier.fillMaxWidth().height(LOW),
                        label = labelOf("filled"),
                        supportingText = helpOf("filled"),
                        colors = FILLED,
                        tagKey = "filled"
                    )
                    Between()
                    PantrixFilledTextField(
                        state = rememberTextFieldState("Ada"),
                        modifier = Modifier.fillMaxWidth().height(LOW),
                        label = labelOf("lines"),
                        supportingText = helpOf("lines"),
                        lineLimits = TextFieldLineLimits.MultiLine(),
                        colors = FILLED,
                        tagKey = "lines"
                    )
                    Between()
                    PantrixTextField(
                        state = rememberTextFieldState("Ada"),
                        modifier = Modifier.fillMaxWidth().height(NO_ROOM),
                        label = labelOf("none"),
                        supportingText = helpOf("none"),
                        tagKey = "none"
                    )
                    Between()
                    PantrixFilledTextField(
                        state = rememberTextFieldState("Ada"),
                        modifier = Modifier.fillMaxWidth().height(NO_ROOM),
                        label = labelOf("no fill"),
                        supportingText = helpOf("no fill"),
                        tagKey = "nofill"
                    )
                }
            }
        }
        val plain = boxOf("TextField_plain", EDGE)
        assertEquals(rectOfText(labelOf("plain")).bottom + gap, plain.top, "the top of the plain box")
        assertEquals(rectOfText(helpOf("plain")).top - gap, plain.bottom, "the bottom of the plain box")
        assertEquals(rectOf("TextField_plain").bottom, rectOfText(helpOf("plain")).bottom, "the plain field's help")
        val filled = boxOf("FilledTextField_filled", FILL)
        assertEquals(rectOf("FilledTextField_filled").top, filled.top, "the top of the filled box")
        assertEquals(rectOfText(helpOf("filled")).top - gap, filled.bottom, "the bottom of the filled box")
        assertEquals(rectOf("FilledTextField_filled").bottom, rectOfText(helpOf("filled")).bottom, "the filled help")
        // A box of several lines starts its label under its padding, in a box that is lower than its style says too.
        val lines = boxOf("FilledTextField_lines", FILL)
        assertEquals(rectOfText(helpOf("lines")).top - gap, lines.bottom, "the bottom of the filled box of several")
        val label = rectOfText(labelOf("lines"))
        val line = lines.top + FILLED_STYLE.verticalPadding.px + LABEL_LINE.px / 2
        assertTrue(abs((label.top + label.bottom) / 2 - line) <= 1, "its label is at $label, off its line at $line")
        val fields = arrayOf("TextField_plain", "FilledTextField_filled", "FilledTextField_lines")
        assertNothingIsDrawnOutside(*fields, upTo = "TextField_none")
        assertEquals(NO_ROOM.px, rectOf("TextField_none").height, "the height of a field with no room for its box")
        assertEquals(NO_ROOM.px, rectOf("FilledTextField_nofill").height, "the height of a filled field with no room")
    }

    /**
     * A field that says how wide it is does so by its box, and its help is as wide as the box: the help's height is
     * taken at the box's least width, which is the box's width while its text is short. Under a box that a long text
     * made wider the help has fewer lines than that, and the field is within its height all the same.
     */
    @Test
    @Suppress("LongMethod") // Both fields, each measured part by part.
    fun a_field_that_is_given_no_width_keeps_within_its_height_whatever_its_help_wraps_to() = runComposeUiTest {
        setContent {
            TestTheme {
                OnAPage(width = WIDE) {
                    PantrixTextField(
                        state = rememberTextFieldState("Ada"),
                        modifier = Modifier.height(TIGHT),
                        label = LABEL_THAT_WRAPS,
                        supportingText = HELP_THAT_WRAPS,
                        colors = EDGED,
                        tagKey = "least"
                    )
                    Between()
                    PantrixTextField(
                        state = rememberTextFieldState(WIDER_THAN_THE_LEAST_WIDTH),
                        modifier = Modifier.height(TIGHT),
                        label = "$LABEL_THAT_WRAPS.",
                        supportingText = "$HELP_THAT_WRAPS.",
                        colors = EDGED,
                        tagKey = "grown"
                    )
                    Between()
                    PantrixTextField(
                        state = rememberTextFieldState("Ada"),
                        modifier = Modifier.fillMaxWidth().height(TIGHT),
                        label = "$LABEL_THAT_WRAPS?",
                        supportingText = "$HELP_THAT_WRAPS?",
                        colors = EDGED,
                        tagKey = "given"
                    )
                    Between()
                    PantrixFilledTextField(
                        state = rememberTextFieldState("Ada"),
                        modifier = Modifier.height(SNUG),
                        label = "Name",
                        supportingText = "$HELP_THAT_WRAPS!",
                        colors = FILLED,
                        tagKey = "least"
                    )
                }
            }
        }
        val least = rectOf("TextField_least")
        val grown = rectOf("TextField_grown")
        assertTrue(least.width < grown.width, "the long text did not widen its box: $least and $grown")
        listOf(LABEL_THAT_WRAPS, HELP_THAT_WRAPS).forEach { text ->
            assertEquals(2, linesOfText(text), "the lines of '$text' at the box's least width")
            assertEquals(1, linesOfText("$text."), "the lines of '$text' at the width of the wider box")
        }
        // At its least width the box has exactly what the two lines of the label and the two of the help leave.
        val box = boxOf("TextField_least", EDGE)
        assertEquals(rectOfText(LABEL_THAT_WRAPS).bottom + gap, box.top, "the top of the box at its least")
        assertEquals(rectOfText(HELP_THAT_WRAPS).top - gap, box.bottom, "the bottom of the box at its least")
        assertEquals(least.bottom, rectOfText(HELP_THAT_WRAPS).bottom, "the bottom of the help of two lines")
        assertTrue(rectOfText("$HELP_THAT_WRAPS.").bottom <= grown.bottom, "the help under the wider box")
        // A field that is given its width has its texts at that width: a line each, and the rest is its box's.
        val given = boxOf("TextField_given", EDGE)
        assertEquals(1, linesOfText("$HELP_THAT_WRAPS?"), "the lines of the help of a field as wide as the page")
        assertEquals(rectOfText("$LABEL_THAT_WRAPS?").bottom + gap, given.top, "the top of the box given its width")
        assertEquals(rectOfText("$HELP_THAT_WRAPS?").top - gap, given.bottom, "the bottom of the box given its width")
        assertEquals(rectOf("TextField_given").bottom, rectOfText("$HELP_THAT_WRAPS?").bottom, "its help's bottom")
        // A filled box at its least width has what its two lines of help leave, which is less than its style says.
        val filled = rectOf("FilledTextField_least")
        assertEquals(least.width, filled.width, "the width of a filled field that is given none")
        assertEquals(2, linesOfText("$HELP_THAT_WRAPS!"), "the lines of the help under the filled box")
        assertEquals(rectOfText("$HELP_THAT_WRAPS!").top - gap, boxOf("FilledTextField_least", FILL).bottom, "filled")
        assertEquals(filled.bottom, rectOfText("$HELP_THAT_WRAPS!").bottom, "the bottom of the filled field's help")
        assertNothingIsDrawnOutside("TextField_least", "TextField_grown", "TextField_given", "FilledTextField_least")
    }

    /**
     * On a page narrower than a box's least width the box is as wide as the page, and its help wraps to more lines
     * than it would at the least width: the box has what those lines leave.
     */
    @Test
    fun a_field_narrower_than_its_least_width_keeps_within_its_height() = runComposeUiTest {
        setContent {
            TestTheme {
                OnAPage(width = NARROW) {
                    PantrixTextField(
                        state = rememberTextFieldState(TWELVE_LINES),
                        modifier = Modifier.height(HEIGHT),
                        label = labelOf("narrow"),
                        supportingText = LONG_MESSAGE,
                        lineLimits = TextFieldLineLimits.MultiLine(),
                        colors = EDGED,
                        tagKey = "narrow"
                    )
                }
            }
        }
        val field = rectOf("TextField_narrow")
        val help = rectOfText(LONG_MESSAGE)
        assertEquals(NARROW.px, field.width, "the width of a field on a narrow page")
        assertTrue(linesOfText(LONG_MESSAGE) > 2, "the help takes no more lines than at the box's least width")
        assertEquals(help.top - gap, boxOf("TextField_narrow", EDGE).bottom, "the bottom of the narrow box")
        assertEquals(field.bottom, help.bottom, "the bottom of the help of the narrow field")
        assertNothingIsDrawnOutside("TextField_narrow")
    }

    /** A height with room to spare changes nothing: the field is drawn as one that is given no height. */
    @Test
    fun a_field_with_room_to_spare_is_laid_out_as_one_that_is_given_no_height() = runComposeUiTest {
        setContent {
            TestTheme {
                OnAPage {
                    listOf("natural" to Modifier, "roomy" to Modifier.heightIn(max = ROOMY)).forEach { (key, height) ->
                        PantrixTextField(
                            state = rememberTextFieldState(THREE_LINES),
                            modifier = Modifier.fillMaxWidth().then(height),
                            label = "Note",
                            supportingText = "For the courier",
                            lineLimits = TextFieldLineLimits.MultiLine(),
                            tagKey = key
                        )
                        Between()
                        PantrixFilledTextField(
                            state = rememberTextFieldState(THREE_LINES),
                            modifier = Modifier.fillMaxWidth().then(height),
                            label = "Note",
                            supportingText = "For the courier",
                            lineLimits = TextFieldLineLimits.MultiLine(),
                            tagKey = key
                        )
                        if (key == "natural") Between()
                    }
                }
            }
        }
        assertSamePixels(pixelsOf("TextField_natural"), pixelsOf("TextField_roomy"), "a field with room to spare")
        assertSamePixels(pixelsOf("FilledTextField_natural"), pixelsOf("FilledTextField_roomy"), "a filled field")
    }

    /**
     * A field that is given more height than it needs gives the rest of it to its box: the label stays above the box
     * and the help under it, at the field's two ends. Several lines start at the box's top as they always do, and
     * are the box's to its bottom padding. One line stands in the box's middle.
     */
    @Test
    fun a_field_in_more_height_than_it_needs_gives_the_rest_of_it_to_its_box() = runComposeUiTest {
        setContent {
            TestTheme {
                OnAPage {
                    listOf("natural" to Modifier, "tall" to Modifier.height(TALL)).forEach { (key, height) ->
                        PantrixTextField(
                            state = rememberTextFieldState(THREE_LINES),
                            modifier = Modifier.fillMaxWidth().then(height),
                            label = labelOf(key),
                            supportingText = helpOf(key),
                            lineLimits = TextFieldLineLimits.MultiLine(),
                            colors = EDGED,
                            tagKey = key
                        )
                        Between()
                    }
                    PantrixTextField(
                        state = rememberTextFieldState("Ada"),
                        modifier = Modifier.fillMaxWidth().height(HEIGHT),
                        label = labelOf("line"),
                        supportingText = helpOf("line"),
                        colors = EDGED,
                        tagKey = "line"
                    )
                }
            }
        }
        listOf("tall" to TALL, "line" to HEIGHT).forEach { (key, height) ->
            val field = rectOf("TextField_$key")
            val box = boxOf("TextField_$key", EDGE)
            assertEquals(height.px, field.height, "the height of the field $key")
            assertEquals(field.top, rectOfText(labelOf(key)).top, "the top of the label of $key")
            assertEquals(rectOfText(labelOf(key)).bottom + gap, box.top, "the top of the box of $key")
            assertEquals(rectOfText(helpOf(key)).top - gap, box.bottom, "the bottom of the box of $key")
            assertEquals(field.bottom, rectOfText(helpOf(key)).bottom, "the bottom of the help of $key")
        }
        // Several lines are where they are in a box as tall as they make it, and have the taller box to its padding.
        val natural = boxOf("TextField_natural", EDGE)
        val tall = boxOf("TextField_tall", EDGE)
        assertTrue(tall.height > natural.height, "the box is $tall in a taller field, and $natural by itself")
        assertEquals(inkIn(natural).top - natural.top, inkIn(tall).top - tall.top, "the top of the lines, in the box")
        val padding = PLAIN_STYLE.verticalPadding.px
        assertEquals(tall.height - padding * 2, textHeightOf("TextField_tall"), "the height of the text's place")
        // One line is in the middle of its box.
        val line = boxOf("TextField_line", EDGE)
        val ink = inkIn(line)
        assertTrue(line.height > PLAIN_STYLE.height.px, "the box of one line is $line, no taller than its style says")
        val off = abs((ink.top + ink.bottom) - (line.top + line.bottom))
        assertTrue(off <= GLYPH_SLACK_PX, "one line is at $ink in $line, off its middle")
        assertNothingIsDrawnOutside("TextField_natural", "TextField_tall", "TextField_line")
    }

    /**
     * A filled field's box takes the height its field is given too. Several lines start under the label's line at
     * the box's top and have the box to its bottom padding; one line and its label stand in the box's middle, as far
     * apart as they always are.
     */
    @Test
    fun a_filled_field_in_more_height_than_it_needs_gives_the_rest_of_it_to_its_box() = runComposeUiTest {
        setContent {
            TestTheme {
                OnAPage {
                    PantrixFilledTextField(
                        state = rememberTextFieldState("Ada"),
                        modifier = Modifier.fillMaxWidth(),
                        label = labelOf("natural"),
                        supportingText = helpOf("natural"),
                        colors = FILLED,
                        tagKey = "natural"
                    )
                    Between()
                    PantrixFilledTextField(
                        state = rememberTextFieldState(THREE_LINES),
                        modifier = Modifier.fillMaxWidth().height(TALL),
                        label = labelOf("tall"),
                        supportingText = helpOf("tall"),
                        lineLimits = TextFieldLineLimits.MultiLine(),
                        colors = FILLED,
                        tagKey = "tall"
                    )
                    Between()
                    PantrixFilledTextField(
                        state = rememberTextFieldState("Ada"),
                        modifier = Modifier.fillMaxWidth().height(HEIGHT),
                        label = labelOf("line"),
                        supportingText = helpOf("line"),
                        colors = FILLED,
                        tagKey = "line"
                    )
                }
            }
        }
        listOf("tall" to TALL, "line" to HEIGHT).forEach { (key, height) ->
            val field = rectOf("FilledTextField_$key")
            val box = boxOf("FilledTextField_$key", FILL)
            assertEquals(height.px, field.height, "the height of the field $key")
            assertEquals(field.top, box.top, "the top of the box of $key")
            assertEquals(rectOfText(helpOf(key)).top - gap, box.bottom, "the bottom of the box of $key")
            assertEquals(field.bottom, rectOfText(helpOf(key)).bottom, "the bottom of the help of $key")
        }
        val padding = FILLED_STYLE.verticalPadding.px
        val tall = boxOf("FilledTextField_tall", FILL)
        val label = rectOfText(labelOf("tall"))
        val onItsLine = tall.top + padding + LABEL_LINE.px / 2
        assertTrue(abs((label.top + label.bottom) / 2 - onItsLine) <= 1, "the label of several lines is at $label")
        val place = tall.height - padding * 2 - LABEL_LINE.px
        assertEquals(place, textHeightOf("FilledTextField_tall"), "the height of the text's place in the tall box")
        // One line and its label are as far down a taller box as half of what it is taller by.
        val natural = boxOf("FilledTextField_natural", FILL)
        val line = boxOf("FilledTextField_line", FILL)
        val lower = (line.height - natural.height) / 2
        assertTrue(lower > 0, "the box of one line is $line, no taller than $natural")
        val down = rectOfText(labelOf("line")).top - line.top
        val downByItself = rectOfText(labelOf("natural")).top - natural.top
        assertTrue(abs(down - downByItself - lower) <= 1, "the label is $down down a box $lower taller each way")
        assertNothingIsDrawnOutside("FilledTextField_natural", "FilledTextField_tall", "FilledTextField_line")
    }

    /**
     * On a page that scrolls a field may be any height. It is as tall as its text makes it, with every line in its
     * box, and a least height that it is given is its box's: the box fills what the label and the help leave of it.
     */
    @Test
    @Suppress("LongMethod") // Both fields, each measured part by part.
    fun a_field_that_may_be_any_height_is_as_tall_as_its_text_makes_it() = runComposeUiTest {
        setContent {
            TestTheme {
                OnAPage(scrolls = true) {
                    PantrixTextField(
                        state = rememberTextFieldState(FOUR_LINES),
                        modifier = Modifier.fillMaxWidth(),
                        label = labelOf("plain"),
                        supportingText = helpOf("plain"),
                        lineLimits = TextFieldLineLimits.MultiLine(),
                        colors = EDGED,
                        tagKey = "plain"
                    )
                    PantrixFilledTextField(
                        state = rememberTextFieldState(FOUR_LINES),
                        modifier = Modifier.fillMaxWidth(),
                        label = labelOf("filled"),
                        supportingText = helpOf("filled"),
                        lineLimits = TextFieldLineLimits.MultiLine(),
                        colors = FILLED,
                        tagKey = "filled"
                    )
                    PantrixTextField(
                        state = rememberTextFieldState("Ada"),
                        modifier = Modifier.fillMaxWidth().heightIn(min = HEIGHT),
                        label = labelOf("least"),
                        supportingText = helpOf("least"),
                        colors = EDGED,
                        tagKey = "least"
                    )
                    PantrixFilledTextField(
                        state = rememberTextFieldState("Ada"),
                        modifier = Modifier.fillMaxWidth().heightIn(min = HEIGHT),
                        label = labelOf("filled least"),
                        supportingText = helpOf("filled least"),
                        lineLimits = TextFieldLineLimits.MultiLine(),
                        colors = FILLED,
                        tagKey = "least"
                    )
                }
            }
        }
        val plain = boxOf("TextField_plain", EDGE)
        assertTrue(plain.height > textHeightOf("TextField_plain"), "the plain box is $plain, lower than its text")
        assertEquals(rectOf("TextField_plain").bottom, rectOfText(helpOf("plain")).bottom, "the plain field's help")
        val filled = boxOf("FilledTextField_filled", FILL)
        assertTrue(filled.height > textHeightOf("FilledTextField_filled"), "the filled box is $filled")
        assertEquals(rectOf("FilledTextField_filled").bottom, rectOfText(helpOf("filled")).bottom, "the filled help")
        val field = rectOf("TextField_least")
        assertEquals(HEIGHT.px, field.height, "the height of a field with a least height")
        val least = boxOf("TextField_least", EDGE)
        assertEquals(rectOfText(labelOf("least")).bottom + gap, least.top, "the top of its box")
        assertEquals(rectOfText(helpOf("least")).top - gap, least.bottom, "the bottom of its box")
        assertEquals(field.bottom, rectOfText(helpOf("least")).bottom, "the bottom of its help")
        val filledField = rectOf("FilledTextField_least")
        assertEquals(HEIGHT.px, filledField.height, "the height of a filled field with a least height")
        val filledLeast = boxOf("FilledTextField_least", FILL)
        assertEquals(rectOfText(helpOf("filled least")).top - gap, filledLeast.bottom, "the bottom of its box")
        assertEquals(filledField.bottom, rectOfText(helpOf("filled least")).bottom, "the bottom of its help")
    }

    /** A message that comes under the box takes its height from the box, in the same frame. */
    @Test
    fun the_box_makes_room_for_a_message_that_comes_under_it() = runComposeUiTest {
        var message by mutableStateOf<String?>(null)
        setContent {
            TestTheme {
                OnAPage {
                    PantrixTextField(
                        state = rememberTextFieldState(TWELVE_LINES),
                        modifier = Modifier.fillMaxWidth().height(HEIGHT),
                        label = labelOf("note"),
                        supportingText = message,
                        lineLimits = TextFieldLineLimits.MultiLine(),
                        colors = EDGED,
                        tagKey = "note"
                    )
                }
            }
        }
        val field = rectOf("TextField_note")
        assertEquals(field.bottom, boxOf("TextField_note", EDGE).bottom, "the bottom of the box with nothing under it")
        message = LONG_MESSAGE
        waitForIdle()
        val help = rectOfText(LONG_MESSAGE)
        assertTrue(linesOfText(LONG_MESSAGE) > 1, "the message is one line, which tests less")
        assertEquals(help.top - gap, boxOf("TextField_note", EDGE).bottom, "the bottom of the box over a message")
        assertEquals(field.bottom, help.bottom, "the bottom of the message")
        assertNothingIsDrawnOutside("TextField_note")
        message = null
        waitForIdle()
        assertEquals(field.bottom, boxOf("TextField_note", EDGE).bottom, "the bottom of the box with the message gone")
    }

    /** The node tagged [tag], in pixels of the page. */
    private fun ComposeUiTest.rectOf(tag: String): IntRect = onNodeWithTag(tag).rect()

    /** The text [text], a label or help, in pixels of the page. */
    private fun ComposeUiTest.rectOfText(text: String): IntRect = onNodeWithText(text, useUnmergedTree = true).rect()

    /** How many lines the text [text] is laid out on. */
    private fun ComposeUiTest.linesOfText(text: String): Int =
        onNodeWithText(text, useUnmergedTree = true).textLayout().lineCount

    /** How tall the typed text of the field tagged [tag] is, all of it, in pixels. */
    private fun ComposeUiTest.textHeightOf(tag: String): Int = onNodeWithTag(tag).textLayout().size.height

    private fun SemanticsNodeInteraction.rect(): IntRect {
        val bounds = getUnclippedBoundsInRoot()
        return with(density) {
            IntRect(
                left = bounds.left.roundToPx(),
                top = bounds.top.roundToPx(),
                right = bounds.right.roundToPx(),
                bottom = bounds.bottom.roundToPx()
            )
        }
    }

    /** The page as it is drawn. */
    private fun ComposeUiTest.page(): PixelMap = onNodeWithTag(PAGE_TAG).captureToImage().toPixelMap()

    /** The field tagged [tag] as it is drawn, with what is behind it. */
    private fun ComposeUiTest.pixelsOf(tag: String): PixelMap = onNodeWithTag(tag).captureToImage().toPixelMap()

    /** The box of the field tagged [tag], in pixels of the page: what is drawn in [color], its edge or its fill. */
    private fun ComposeUiTest.boxOf(
        tag: String,
        color: Color
    ): IntRect = assertNotNull(page().boundsOf(color, within = rectOf(tag)), "the field $tag has no box")

    /**
     * Where the text is drawn in the box [box] of a field with no slot: what is not the box's fill, inside its
     * edge and between its round corners.
     */
    private fun ComposeUiTest.inkIn(box: IntRect): IntRect {
        val page = page()
        val inside = IntRect(box.left + CORNER_PX, box.top + EDGE_PX, box.right - CORNER_PX, box.bottom - EDGE_PX)
        val fill = page[inside.left, inside.top]
        return assertNotNull(page.boundsOfAnythingBut(fill, within = inside), "no text is drawn in the box $box")
    }

    /** The bar that shows how far the text of the field tagged [tag] is scrolled, or null where none is drawn. */
    private fun ComposeUiTest.barOf(tag: String): IntRect? = page().boundsOf(BAR, within = rectOf(tag))

    /**
     * Above the first of the fields tagged [tags], between each and the next, and below the last, the page shows
     * through: nothing of a field is drawn outside it. [upTo] ends the search at the top of the node it tags, for a
     * page that goes on with fields that are not held to this.
     */
    private fun ComposeUiTest.assertNothingIsDrawnOutside(
        vararg tags: String,
        upTo: String? = null
    ) {
        val page = page()
        val end = upTo?.let { rectOf(it).top } ?: page.height
        val fields = tags.map { rectOf(it) }
        val tops = fields.map { it.top } + end
        val bottoms = listOf(0) + fields.map { it.bottom }
        bottoms.zip(tops).forEachIndexed { index, (from, to) ->
            val between = IntRect(0, from, page.width, to)
            val drawn = page.boundsOfAnythingBut(PAGE, within = between)
            assertNull(drawn, "something is drawn at $drawn, in the room $between before the field ${index + 1}")
        }
    }

    /** A size in pixels of the page. */
    private val Dp.px: Int get() = with(density) { roundToPx() }

    /**
     * A column of [width] on a colour no part of a field has, with room above and below what it holds: what is drawn
     * outside a field shows on it. One that [scrolls] lets what it holds be any height.
     */
    @Composable
    private fun OnAPage(
        width: Dp = PAGE_WIDTH,
        scrolls: Boolean = false,
        content: @Composable () -> Unit
    ) {
        density = LocalDensity.current
        gap = with(density) { PantrixTheme.spacing.xs.roundToPx() }
        val scroll = if (scrolls) Modifier.verticalScroll(rememberScrollState()) else Modifier
        Column(Modifier.testTag(PAGE_TAG).width(width).background(PAGE).then(scroll)) {
            Between()
            content()
            Between()
        }
    }
}

/** The room between two fields on the page, and above the first and below the last. */
@Composable
private fun Between() {
    Spacer(Modifier.height(MARGIN))
}

/** A label and a help of a field's own, for a page of several. */
private fun labelOf(key: String): String = "Note, $key"

private fun helpOf(key: String): String = "For the courier, $key"

/** A colour of the page that neither theme has, so that a pixel that shows it is one nothing was drawn on. */
private val PAGE = Color(0xFFFFE0B2)

/** Colours no text is drawn in and no blend of a text's with the page's passes: a box drawn in one is found by it. */
private val EDGE = Color(0xFFFF00FF)
private val FILL = Color(0xFF00E5FF)
private val BAR = Color(0xFFFF00FF)
private val EDGED = TextFieldColors(border = EDGE)

/** The line a filled box's label stands on above its text: the footnote's. */
private val LABEL_LINE = 16.dp

/** The Android presets, which the fields of these tests are drawn in. */
private val PLAIN_STYLE = TextFieldStyle.preset
private val FILLED_STYLE = FilledTextFieldStyle.preset
private val FILLED = FilledTextFieldColors(container = FILL, scrollBar = BAR)

private const val PAGE_TAG = "page"
private val PAGE_WIDTH = 320.dp
private val MARGIN = 48.dp

/** A page wider than a field's least width, on which a field that is given no width says its own. */
private val WIDE = 400.dp

/** A page narrower than a field's least width. */
private val NARROW = 160.dp

/** A height that holds a label, a box of a few lines and a line of help, and not twelve lines. */
private val HEIGHT = 160.dp

/** A height more than any of these fields needs. */
private val ROOMY = 320.dp

/** A height that holds more than three lines, a label and a line of help. */
private val TALL = 220.dp

/** Past a box's edge, and past its round corners: where only its fill and its text are. */
private const val EDGE_PX = 3
private const val CORNER_PX = 16

/** What a font's own height leaves of the middle of a line, in pixels, doubled. */
private const val GLYPH_SLACK_PX = 6

/** Less than a label, a box of one line and a line of help take, and more than the label and the help do. */
private val LOW = 60.dp

/** Less than the label and the help of a field take by themselves. */
private val NO_ROOM = 10.dp

/**
 * What a label of one line, a box of one line at its style's height and a line of help take, and less than they take
 * with a label and help of two lines each.
 */
private val TIGHT = 100.dp

/** Less than a filled box of one line at its style's height and two lines of help take. */
private val SNUG = 80.dp

private val EIGHT_LINES = TextFieldLineLimits.MultiLine(minHeightInLines = 2, maxHeightInLines = 8)

private val TWELVE_LINES = (1..12).joinToString("\n") { "line $it" }
private val FOUR_LINES = (1..4).joinToString("\n") { "line $it" }
private val THREE_LINES = (1..3).joinToString("\n") { "line $it" }

/** A label and help that each take two lines at a box's least width, and one at the width of the page. */
private const val LABEL_THAT_WRAPS = "The name that is printed on the invoices we send"
private const val HELP_THAT_WRAPS = "Shown on the invoices we send you and on every parcel"

/** A text of one line that is wider than a box at its least width. */
private const val WIDER_THAN_THE_LEAST_WIDTH = "The second door on the left after the porter's lodge, past the bicycles"

private const val LONG_MESSAGE = "This is not a note the courier can read: it has to say which door to ring at"
