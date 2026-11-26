package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeeditor.CodeEditorState
import com.pantrixui.android.components.data.codeeditor.CodeSyntax
import com.pantrixui.android.components.data.codeeditor.PantrixCodeEditor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A code editor under a keyboard plugged into the device: Ctrl and Alt together, which a layout's AltGr sends, run no
 * shortcut, and Down over a line that wraps moves the caret a row at a time.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CodeEditorKeyboardTest {
    /**
     * Ctrl and Alt together are how a keyboard sends AltGr, which types a letter: AltGr+Z is "ż" in Polish and takes
     * nothing back, and AltGr+F, "[" in Hungarian, opens no find bar.
     */
    @Test
    fun altgr_runs_no_shortcut() = runComposeUiTest {
        val state = CodeEditorState("", initialSelection = TextRange(0))
        setKeyboardContent {
            TestTheme {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(400.dp).height(300.dp),
                    syntax = CodeSyntax(lineComment = "//"),
                    tagKey = "code"
                )
            }
        }
        onNodeWithTag(CODE).requestFocus()
        state.replace(0, 0, "abc")
        waitForIdle()
        listOf(Key.Z, Key.F).forEach { key ->
            onNodeWithTag(CODE).performKeyInput {
                withKeyDown(Key.CtrlLeft) { withKeyDown(Key.AltRight) { pressKey(key) } }
            }
        }
        waitForIdle()
        // What the layout types with the keys is the field's; what was written is all there.
        assertTrue(state.text.startsWith("abc"), "nothing taken back: ${state.text}")
        assertFalse(state.find.isOpen, "no find bar")
    }

    /** Down moves the caret a row at a time over a line that wraps, and to the next line only from its last row. */
    @Test
    fun down_moves_the_caret_a_row_at_a_time() = runComposeUiTest {
        val state = CodeEditorState("one\n$LONG\nthree", initialSelection = TextRange(4))
        setKeyboardContent {
            TestTheme {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(240.dp).height(240.dp),
                    softWrap = true,
                    tagKey = "wrap"
                )
            }
        }
        onNodeWithTag(WRAPPED).requestFocus()
        waitForIdle()
        onNodeWithTag(WRAPPED).performKeyInput { pressKey(Key.DirectionDown) }
        waitForIdle()
        assertEquals(1, state.lineOf(state.selection.end), "one Down stays on the long line, a row down")
        assertTrue(state.selection.end > 4, "the caret went a row down the long line: ${state.selection}")
        repeat(LONG.length) { onNodeWithTag(WRAPPED).performKeyInput { pressKey(Key.DirectionDown) } }
        waitForIdle()
        assertEquals(2, state.lineOf(state.selection.end), "Down from the long line's last row goes to the next")
    }

    private companion object {
        const val CODE = "CodeEditor_code"
        const val WRAPPED = "CodeEditor_wrap"

        /** A line of some two hundred characters, in words. */
        val LONG = (1..30).joinToString(" ") { "word$it" }
    }
}
