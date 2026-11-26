package com.pantrixui.android.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeToken
import com.pantrixui.android.components.data.codeblock.CodeTokenKind
import com.pantrixui.android.components.data.codeblock.CodeTone
import com.pantrixui.android.components.data.codeblock.codeLines
import com.pantrixui.android.testing.TestClipboard
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * What a code block's button puts on the clipboard, read back as a text: all of its code, a line to a line, and
 * nothing that is said about it. Against a clipboard of the test's own, which gives its text back.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CodeBlockCopyTest {
    /**
     * The button copies all of the code, a line to a line: with the lines that are empty, without a colour, and
     * whatever kind of break the text itself ended its lines with.
     */
    @Test
    fun the_button_copies_the_code_a_line_to_a_line() = runComposeUiTest {
        val clipboard = TestClipboard()
        val tokens = listOf(CodeToken(0, 3, CodeTokenKind.Keyword))
        val code = "val a = 1\r\n\r\n    b()\n"
        setContent { TestTheme(clipboard = clipboard) { Code(code = code, tokens = tokens, lineNumbers = true) } }
        onNodeWithTag(CODE_COPY).performClick()
        waitForIdle()
        assertEquals("val a = 1\n\n    b()", clipboard.text())
    }

    /** What is said about a line is no part of the code, and is not copied with it. */
    @Test
    fun the_button_copies_the_lines_and_not_what_is_said_about_them() = runComposeUiTest {
        val clipboard = TestClipboard()
        val lines = codeLines(CODE_SNIPPET).marked(1, CodeMark(CodeTone.Danger, "It may be null.", "rule:42"))
        setContent { TestTheme(clipboard = clipboard) { Marked(lines, lineNumbers = true) } }
        onNodeWithTag(CODE_COPY).performClick()
        waitForIdle()
        assertEquals(CODE_SNIPPET, clipboard.text())
    }

    /** The button copies the code that is in the block now, and not the code it was first given. */
    @Test
    fun the_button_copies_the_code_the_block_has_now() = runComposeUiTest {
        val clipboard = TestClipboard()
        var code by mutableStateOf("first")
        setContent { TestTheme(clipboard = clipboard) { Code(code = code) } }
        code = "second"
        waitForIdle()
        onNodeWithTag(CODE_COPY).performClick()
        waitForIdle()
        assertEquals("second", clipboard.text())
    }
}
