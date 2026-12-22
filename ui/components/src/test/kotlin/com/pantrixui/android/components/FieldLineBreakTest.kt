package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.inputs.autoresizetextfield.PantrixAutoResizeTextField
import com.pantrixui.android.components.inputs.filledautoresizetextfield.PantrixFilledAutoResizeTextField
import com.pantrixui.android.components.inputs.filledtextfield.PantrixFilledTextField
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.onOneLine
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A field of one line shows a line break in its text as a space, whichever text field is underneath: a text that is
 * set in code or pasted can hold one, and what follows it is then read on the same line and not cut off. The text
 * the field holds is left as it is.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FieldLineBreakTest {
    /**
     * Foundation's text field of a value lays what follows a line break out as a second line, which a box of one line
     * cuts off. Each field of a value is drawn as the same field on a state is, which shows a space.
     */
    @Test
    fun a_line_break_in_a_field_of_one_line_is_a_space_as_it_is_in_the_field_on_a_state() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    PantrixTextField(state = rememberTextFieldState(TWO_LINES), tagKey = "state")
                    PantrixTextField(value = TWO_LINES, onValueChange = {}, tagKey = "value")
                    PantrixFilledTextField(state = rememberTextFieldState(TWO_LINES), label = "Note", tagKey = "state")
                    PantrixFilledTextField(value = TWO_LINES, onValueChange = {}, label = "Note", tagKey = "value")
                    PantrixAutoResizeTextField(state = rememberTextFieldState(TWO_LINES), tagKey = "state")
                    PantrixAutoResizeTextField(value = TWO_LINES, onValueChange = {}, tagKey = "value")
                    PantrixFilledAutoResizeTextField(state = rememberTextFieldState(TWO_LINES), tagKey = "state")
                    PantrixFilledAutoResizeTextField(value = TWO_LINES, onValueChange = {}, tagKey = "value")
                }
            }
        }
        FIELDS.forEach { field ->
            val layout = onNodeWithTag("${field}_value").textLayout()
            assertEquals(ON_ONE_LINE, layout.layoutInput.text.text, "what the $field of a value shows")
            assertEquals(1, layout.lineCount, "the lines of the $field of a value")
            assertSamePixels(pixelsOf("${field}_state"), pixelsOf("${field}_value"), "the $field of a value")
        }
    }

    /** A carriage return takes no room, so the two characters that end a line on Windows are one space. */
    @Test
    fun a_carriage_return_before_a_line_feed_takes_no_room() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    PantrixTextField(state = rememberTextFieldState(TWO_WINDOWS_LINES), tagKey = "state")
                    PantrixTextField(value = TWO_WINDOWS_LINES, onValueChange = {}, tagKey = "value")
                    PantrixTextField(value = TWO_LINES, onValueChange = {}, tagKey = "feed")
                }
            }
        }
        val layout = onNodeWithTag("TextField_value").textLayout()
        assertEquals("the first line\uFEFF the second", layout.layoutInput.text.text, "what the field shows")
        assertEquals(1, layout.lineCount, "the lines of a text with a carriage return")
        assertSamePixels(pixelsOf("TextField_state"), pixelsOf("TextField_value"), "a carriage return in a value")
        assertSamePixels(pixelsOf("TextField_feed"), pixelsOf("TextField_value"), "a carriage return and a line feed")
    }

    /** What is shown is not what is held: the caller's text keeps its line break, and so does what is typed after. */
    @Test
    fun the_text_the_field_holds_keeps_its_line_break() = runComposeUiTest {
        var text by mutableStateOf(TWO_LINES)
        val asked = mutableListOf<String>()
        setContent {
            TestTheme {
                PantrixTextField(
                    value = text,
                    onValueChange = {
                        asked += it
                        text = it
                    },
                    tagKey = "note"
                )
            }
        }
        assertTrue(asked.isEmpty(), "showing a text asked for $asked")
        onNodeWithTag("TextField_note").performTextInputSelection(TextRange(TWO_LINES.length))
        onNodeWithTag("TextField_note").performTextInput("!")
        assertEquals(listOf("$TWO_LINES!"), asked)
        assertEquals("$ON_ONE_LINE!", onNodeWithTag("TextField_note").textLayout().layoutInput.text.text)
    }

    /** A field of several lines is where a line break starts a line. */
    @Test
    fun a_field_of_several_lines_keeps_its_line_breaks() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    PantrixTextField(value = TWO_LINES, onValueChange = {}, singleLine = false, tagKey = "plain")
                }
            }
        }
        val plain = onNodeWithTag("TextField_plain").textLayout()
        assertEquals(TWO_LINES, plain.layoutInput.text.text)
        assertEquals(2, plain.lineCount, "the lines of a field of several")
    }

    /**
     * A text that is set smaller to fit is fitted as it is shown: one that holds a line break is as wide as its box
     * on one line, in the field of a value as in the field on a state, and a carriage return does not end what is
     * measured.
     */
    @Test
    fun a_text_that_shrinks_is_fitted_to_the_line_it_is_shown_on() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    PantrixAutoResizeTextField(
                        state = rememberTextFieldState(LONG_LINES),
                        minFontSize = SMALL,
                        tagKey = "state"
                    )
                    PantrixAutoResizeTextField(
                        value = LONG_LINES,
                        onValueChange = {},
                        minFontSize = SMALL,
                        tagKey = "value"
                    )
                    PantrixAutoResizeTextField(
                        state = rememberTextFieldState(LONG_WINDOWS_LINES),
                        minFontSize = SMALL,
                        tagKey = "returned"
                    )
                    PantrixAutoResizeTextField(
                        state = rememberTextFieldState(LONG_SHOWN),
                        minFontSize = SMALL,
                        tagKey = "shown"
                    )
                }
            }
        }
        val fitted = onNodeWithTag("AutoResizeTextField_value").textLayout()
        val size = fitted.layoutInput.style.fontSize
        assertTrue(size > SMALL && size < BODY, "the text is set in $size, and not between $SMALL and $BODY")
        assertEquals(1, fitted.lineCount, "the lines of a text that shrinks")
        assertSamePixels(pixelsOf("AutoResizeTextField_state"), pixelsOf("AutoResizeTextField_value"), "a line break")
        assertSamePixels(pixelsOf("AutoResizeTextField_shown"), pixelsOf("AutoResizeTextField_returned"), "a return")
    }

    /**
     * Each character that ends a line is replaced by one, so the text is as long as it was and every offset into it
     * still holds. A text with nothing to replace is as it was.
     */
    @Test
    fun a_text_put_on_one_line_is_as_long_as_it_was() {
        assertEquals("a b", "a\nb".onOneLine())
        assertEquals("a\uFEFF b", "a\r\nb".onOneLine())
        assertEquals("a\uFEFFb", "a\rb".onOneLine())
        assertEquals(" a  b ", "\na\n\nb\n".onOneLine())
        assertEquals("a text of one line", "a text of one line".onOneLine())
        assertEquals("", "".onOneLine())
    }

    /** The node tagged [tag] as it is drawn, with what is behind it. */
    private fun ComposeUiTest.pixelsOf(tag: String): PixelMap = onNodeWithTag(tag).captureToImage().toPixelMap()
}

/** A column on the page's colour, so that what is behind a field is known, as wide as a field is by itself. */
@Composable
private fun OnThePage(content: @Composable () -> Unit) {
    Column(Modifier.width(PAGE_WIDTH).background(PantrixTheme.colors.background)) { content() }
}

/** The components that have a field of a value, by the name their tags carry. */
private val FIELDS = listOf("TextField", "FilledTextField", "AutoResizeTextField", "FilledAutoResizeTextField")

private val PAGE_WIDTH = 320.dp

private const val TWO_LINES = "the first line\nthe second"
private const val TWO_WINDOWS_LINES = "the first line\r\nthe second"
private const val ON_ONE_LINE = "the first line the second"

/**
 * Two lines that are wider than a field's box when they are read as one, and each narrower than it: a text that was
 * measured to its first line only would be left as large as it is.
 */
private const val LONG_LINES = "the first line of an address\nand then the second"
private const val LONG_WINDOWS_LINES = "the first line of an address\r\nand then the second"
private const val LONG_SHOWN = "the first line of an address\uFEFF and then the second"

/** The body's size, which a field types in, and a size small enough for the long lines never to reach it. */
private val BODY = 16.sp
private val SMALL = 6.sp
