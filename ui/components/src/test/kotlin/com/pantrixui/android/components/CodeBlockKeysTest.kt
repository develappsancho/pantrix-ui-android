package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * How a code block is scrolled without a finger on Android: the keys do not scroll it, as its lines hold nothing to
 * take the focus, and a mouse drags one of its bars.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CodeBlockKeysTest {
    /** The lines are no stop for Tab, however far they go: a finger scrolls them, and Tab goes past them. */
    @Test
    fun the_lines_are_no_stop_for_tab() = runComposeUiTest {
        var code by mutableStateOf(MANY_LINES)
        var width by mutableStateOf(400.dp)
        setKeyboardContent {
            TestTheme { Box(Modifier.width(width)) { Code(code = code, modifier = Modifier.height(200.dp)) } }
        }
        onNodeWithTag(CODE_WINDOW).assertDoesNotExist()
        code = "$LONG\nshort"
        width = 240.dp
        waitForIdle()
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

    private companion object {
        /** How many lines the long code of the tests has: far more than a window shows. */
        const val LINES = 200

        val MANY_LINES = List(LINES) { "line ${it + 1}" }.joinToString("\n")

        /** A line far too long for any block of the tests. */
        val LONG = "word ".repeat(40).trim()

        /** How far a mouse drags a bar, in pixels. */
        const val DRAG = 20f
    }
}
