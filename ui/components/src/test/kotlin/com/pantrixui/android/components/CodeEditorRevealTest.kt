package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeeditor.CodeEditorState
import com.pantrixui.android.components.data.codeeditor.PantrixCodeEditor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Lines an app brings onto an editor's screen without moving the caret: as little as that takes, the first at the
 * top, under the room over the lines, where they are more than the screen holds, and an ask made before the editor
 * is laid out answered after.
 *
 * The text has three hundred lines, and the window round the caret at its start holds the first of them: the lines
 * asked for are drawn ones, each tagged by its number.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CodeEditorRevealTest {
    /** Lines under the screen come on at its foot; the caret and the selection stay at the text's start. */
    @Test
    fun lines_under_the_screen_come_on_at_its_foot_and_the_caret_stays() = runComposeUiTest {
        val state = CodeEditorState(TEXT)
        setContent { TestTheme { Shown(state) } }
        state.revealLines(149..151)
        waitForIdle()
        val lines = boundsOf(LINES)
        val last = boundsOf(line(152))
        assertTrue(boundsOf(line(150)).top >= lines.top, "the first line asked for is on the screen")
        assertTrue(last.bottom <= lines.bottom + EDGE, "the last line asked for is on the screen: $last in $lines")
        assertTrue(last.bottom > lines.bottom - ROW, "the last line asked for stands at the screen's foot")
        assertEquals(TextRange.Zero, state.selection)
    }

    /** Lines over the screen come on at its top. */
    @Test
    fun lines_over_the_screen_come_on_at_its_top() = runComposeUiTest {
        val state = CodeEditorState(TEXT)
        setContent { TestTheme { Shown(state) } }
        state.revealLines(240..240)
        waitForIdle()
        state.revealLines(119..120)
        waitForIdle()
        assertClose(boundsOf(LINES).top + OVER, boundsOf(line(120)).top, "the first line asked for stands at the top")
    }

    /** Lines more than the screen holds start at its top. */
    @Test
    fun lines_more_than_the_screen_holds_start_at_its_top() = runComposeUiTest {
        val state = CodeEditorState(TEXT)
        setContent { TestTheme { Shown(state) } }
        state.revealLines(99..139)
        waitForIdle()
        assertClose(boundsOf(LINES).top + OVER, boundsOf(line(100)).top, "the first line asked for stands at the top")
    }

    /** Lines that are on the screen already are left where they are. */
    @Test
    fun lines_on_the_screen_are_left_where_they_are() = runComposeUiTest {
        val state = CodeEditorState(TEXT)
        setContent { TestTheme { Shown(state) } }
        state.revealLines(150..150)
        waitForIdle()
        val before = boundsOf(line(151))
        state.revealLines(147..148)
        waitForIdle()
        assertEquals(before, boundsOf(line(151)))
    }

    /** An ask made before the editor is laid out is answered once it is. */
    @Test
    fun an_ask_made_before_the_editor_is_laid_out_is_answered_once_it_is() = runComposeUiTest {
        val state = CodeEditorState(TEXT)
        state.revealLines(200..200)
        setContent { TestTheme { Shown(state) } }
        waitForIdle()
        assertTrue(isOnTheScreen(201), "the line asked for is on the screen")
    }

    /** An empty range shows the line at its first, and lines past the text's end show its last. */
    @Test
    @Suppress("InvalidRange") // An empty range is what is shown.
    fun an_empty_range_shows_its_first_line_and_one_past_the_end_the_last() = runComposeUiTest {
        val state = CodeEditorState(TEXT)
        setContent { TestTheme { Shown(state) } }
        state.revealLines(180 until 180)
        waitForIdle()
        assertTrue(isOnTheScreen(181), "the line an empty range starts at is on the screen")
        state.revealLines(400..500)
        waitForIdle()
        assertTrue(isOnTheScreen(LINE_COUNT), "the text's last line is on the screen")
    }

    /** The same lines asked for again, after the reader has scrolled away from them, are brought on again. */
    @Test
    fun the_same_lines_asked_for_again_are_brought_on_again() = runComposeUiTest {
        val state = CodeEditorState(TEXT)
        setContent { TestTheme { Shown(state) } }
        state.revealLines(150..150)
        waitForIdle()
        onNodeWithTag(LINES).performScrollToIndex(0)
        waitForIdle()
        assertTrue(!isOnTheScreen(151), "the reader scrolled away")
        state.revealLines(150..150)
        waitForIdle()
        assertTrue(isOnTheScreen(151), "the line asked for again is on the screen")
    }

    @Composable
    private fun Shown(state: CodeEditorState) {
        PantrixCodeEditor(
            state = state,
            modifier = Modifier.width(320.dp).height(240.dp),
            readOnly = true,
            tagKey = "shown"
        )
    }

    private fun ComposeUiTest.boundsOf(tag: String): DpRect = onNodeWithTag(tag).getUnclippedBoundsInRoot()

    /** Whether the line numbered [number] is built and stands inside the lines' room. */
    private fun ComposeUiTest.isOnTheScreen(number: Int): Boolean {
        if (onAllNodesWithTag(line(number)).fetchSemanticsNodes().isEmpty()) return false
        val lines = boundsOf(LINES)
        val line = boundsOf(line(number))
        return line.top >= lines.top - EDGE && line.bottom <= lines.bottom + EDGE
    }

    private fun assertClose(
        expected: Dp,
        actual: Dp,
        message: String
    ) {
        assertTrue(abs((expected - actual).value) <= EDGE.value, "$message: $actual, not $expected")
    }

    private companion object {
        const val LINE_COUNT = 300
        val TEXT = (1..LINE_COUNT).joinToString("\n") { "line $it" }
        const val LINES = "CodeEditor_shown.Lines_window"

        /** How far a line may stand from where it is meant to, for the rounding of its pixels. */
        val EDGE = 1.dp

        /** The room over the lines, which a line scrolled to the top stands under: Android's 8dp. */
        val OVER = 8.dp

        /** A line of the code type: 20dp of words and 2dp over and under them. */
        val ROW = 24.dp

        fun line(number: Int): String = "CodeEditor_shown.Line_$number"
    }
}
