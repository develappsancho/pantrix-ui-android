package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeblock.CodeBlockStyle
import com.pantrixui.android.foundation.l10n.PantrixLocale
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * How a code block is scrolled without a finger: by the keys, while a keyboard leads and the lines are a stop for Tab,
 * and by a mouse that drags one of its bars.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CodeBlockKeysTest {
    /**
     * Code holds nothing to take the focus, and a keyboard scrolls it all the same: while a keyboard leads, the
     * lines' window is a stop while there are lines out of view. There the arrows go by a line, Page Down and Page
     * Up by a window of lines, and End and Home to the last line and the first.
     */
    @Test
    fun a_keyboard_scrolls_the_lines_of_code_that_has_a_height() = runComposeUiTest {
        setKeyboardContent {
            TestTheme { Code(code = MANY_LINES, modifier = Modifier.height(200.dp)) }
        }
        // A line that is on the screen before and after each key: the seventh, 144dp down a window of 166dp.
        val start = codeLineAt(SEVENTH).top

        fun moved(): Dp = start - codeLineAt(SEVENTH).top
        onNodeWithTag(CODE_WINDOW).requestFocus()
        onNodeWithTag(CODE_WINDOW).assertIsFocused()
        press(Key.DirectionDown)
        assertEquals(LINE, moved(), "one line down")
        press(Key.DirectionDown)
        assertEquals(LINE * 2, moved(), "two lines")
        press(Key.DirectionUp)
        assertEquals(LINE, moved(), "and one back")
        press(Key.DirectionUp)
        press(Key.PageDown)
        assertEquals(WINDOW, moved(), "a window of lines down")
        press(Key.PageUp)
        assertEquals(0.dp, moved(), "a window back")
        press(Key.MoveEnd)
        onNodeWithTag(codeLine(LINES)).assertIsDisplayed()
        onNodeWithTag(codeLine(1)).assertDoesNotExist()
        press(Key.MoveHome)
        onNodeWithTag(codeLine(1)).assertIsDisplayed()
        assertEquals(0.dp, moved(), "at the first line")
        // Up at the first line has nowhere to go, and the lines stay.
        press(Key.DirectionUp)
        press(Key.PageUp)
        press(Key.MoveHome)
        assertEquals(0.dp, moved(), "still at the first line")
    }

    /** An arrow scrolls by a line as the block sets it: a line of the type, and the room over and under its words. */
    @Test
    fun an_arrow_scrolls_by_a_line_and_the_room_around_its_words() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                Code(code = MANY_LINES, modifier = Modifier.height(200.dp), style = CodeBlockStyle(linePadding = 3.dp))
            }
        }
        val start = codeLineAt(5).top
        onNodeWithTag(CODE_WINDOW).requestFocus()
        press(Key.DirectionDown)
        assertEquals(CODE_TEXT_LINE + 3.dp * 2, start - codeLineAt(5).top)
    }

    /**
     * With the focus on the lines' window the arrows along the line scroll the code sideways, by a step of 80dp. Code
     * is laid out from the left in every language, and its arrows go the same way in an app read from the right.
     */
    @Test
    fun a_keyboard_scrolls_the_code_sideways_by_a_step() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)
        setKeyboardContent {
            TestTheme(locale = locale) {
                Box(Modifier.width(240.dp)) { Code(code = "$LONG\nshort") }
            }
        }
        val step = with(density) { STEP.toPx() }

        fun at(): Float = assertNotNull(codeSideways()).first
        onNodeWithTag(CODE_WINDOW).requestFocus()
        press(Key.DirectionRight)
        assertEquals(step, at(), "a step along")
        press(Key.DirectionRight)
        assertEquals(step * 2, at(), "two steps")
        press(Key.DirectionLeft)
        assertEquals(step, at(), "and one back")
        press(Key.DirectionLeft)
        press(Key.DirectionLeft)
        assertEquals(0f, at(), "no further than its start")
        locale = PantrixLocale.Arabic
        waitForIdle()
        onNodeWithTag(CODE_WINDOW).requestFocus()
        press(Key.DirectionLeft)
        assertEquals(0f, at(), "the left arrow, back towards a start the code is at")
        press(Key.DirectionRight)
        assertEquals(step, at(), "the right arrow, a step along")
    }

    /**
     * The lines' window is a stop only while there is something to scroll and only while a keyboard leads: code that
     * shows all it has needs none, and under a finger TalkBack walks the lines themselves.
     */
    @Test
    fun the_lines_are_a_stop_only_while_a_keyboard_leads_and_something_scrolls() = runComposeUiTest {
        var code by mutableStateOf(MANY_LINES)
        var width by mutableStateOf(400.dp)
        setKeyboardContent {
            TestTheme {
                Box(Modifier.width(width)) { Code(code = code, modifier = Modifier.height(200.dp)) }
            }
        }
        onNodeWithTag(CODE_WINDOW).assertExists()
        code = CODE_SNIPPET
        waitForIdle()
        onNodeWithTag(CODE_WINDOW).assertDoesNotExist()
        // Code that goes nowhere down is a stop for what it has sideways.
        code = "$LONG\nshort"
        width = 240.dp
        waitForIdle()
        onNodeWithTag(CODE_WINDOW).assertExists()
        code = MANY_LINES
        waitForIdle()
        onNodeWithTag(CODE_WINDOW).assertExists()
    }

    @Test
    fun the_lines_are_no_stop_under_a_finger() = runComposeUiTest {
        setContent { TestTheme { Code(code = MANY_LINES, modifier = Modifier.height(200.dp)) } }
        onNodeWithTag(CODE_WINDOW).assertDoesNotExist()
        onNodeWithTag(codeLine(1)).assertIsDisplayed()
    }

    /** A mouse drags the bar at the block's side, and the lines go with it. */
    @Test
    fun a_mouse_drags_the_bar_at_the_block_s_side() = runComposeUiTest {
        setContent {
            TestTheme { Code(code = MANY_LINES, modifier = Modifier.height(200.dp)) }
        }
        onNodeWithTag(codeLine(1)).assertIsDisplayed()
        onNodeWithTag(CODE_BLOCK).performMouseInput {
            moveTo(Offset(width - 6f, height / 2f))
            press()
            moveBy(Offset(0f, 60f))
            release()
        }
        waitForIdle()
        onNodeWithTag(codeLine(1)).assertDoesNotExist()
    }

    /**
     * A mouse drags the bar along the block's foot, and the code goes sideways with it, and further: the thumb is a
     * share of its track. Dragged back, it brings the code back.
     */
    @Test
    fun a_mouse_drags_the_bar_along_the_block_s_foot() = runComposeUiTest {
        setContent {
            TestTheme { Box(Modifier.width(240.dp)) { Code(code = "$LONG\nshort") } }
        }
        val top = codeLineAt(1).top

        fun drag(by: Float) {
            onNodeWithTag(CODE_BLOCK).performMouseInput {
                moveTo(Offset(40f, height - 6f))
                press()
                moveBy(Offset(by, 0f))
                release()
            }
            waitForIdle()
        }
        drag(DRAG)
        val along = assertNotNull(codeSideways()).first
        assertTrue(along > DRAG * 2, "the code went $along for a mouse that went $DRAG")
        assertEquals(top, codeLineAt(1).top, "the lines moved down")
        drag(-DRAG)
        val back = assertNotNull(codeSideways()).first
        assertTrue(back < along, "the code was at $along, and is at $back after the mouse went back")
    }

    private fun ComposeUiTest.press(key: Key) {
        onNodeWithTag(CODE_WINDOW).performKeyInput { pressKey(key) }
        waitForIdle()
    }

    private companion object {
        /** How many lines the long code of the tests has: far more than a window shows. */
        const val LINES = 200

        val MANY_LINES = List(LINES) { "line ${it + 1}" }.joinToString("\n")

        /** A line of the block: a line of text, and the room over and under its words. */
        val LINE = CODE_TEXT_LINE + 2.dp * 2

        /** A line that is on the screen of a block 200dp tall before and after it is scrolled by a window. */
        const val SEVENTH = 7

        /** What a block 200dp tall has for its lines: between its edges, under the strip of its button. */
        val WINDOW = 200.dp - 1.dp - 32.dp - 1.dp

        /** How far the code goes sideways at one press of an arrow key. */
        val STEP = 80.dp

        /** A line far too long for any block of the tests. */
        val LONG = "word ".repeat(40).trim()

        /** How far a mouse drags a bar, in pixels. */
        const val DRAG = 20f
    }
}
