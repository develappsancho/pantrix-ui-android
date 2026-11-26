package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeTone
import com.pantrixui.android.components.data.codeeditor.CodeEditorState
import com.pantrixui.android.components.data.codeeditor.CodeRangeMark
import com.pantrixui.android.components.data.codeeditor.CodeRangeStyle
import com.pantrixui.android.components.data.codeeditor.PantrixCodeEditor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * An editor whose long lines wrap: a line goes on under itself, a row at a time, and nothing scrolls sideways; its
 * number stands by its first row, its band covers all its rows. The lines the window holds and the ones the editor
 * draws wrap alike, and are brought onto the screen whole. The arrows' rows are in `CodeEditorWrapDesktopTest`.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CodeEditorWrapTest {
    /** A long line goes on under itself, and a swipe across the code moves nothing sideways. */
    @Test
    fun a_long_line_goes_on_under_itself_and_nothing_scrolls_sideways() = runComposeUiTest {
        val state = CodeEditorState("one\n$LONG\nthree")
        setContent { TestTheme { Wrapped(state) } }
        val field = onNodeWithTag(FIELD).getUnclippedBoundsInRoot()
        val rows = ((field.bottom - field.top) / ROW).roundToInt()
        assertTrue(rows > 3, "the long line wraps: the window's three lines take $rows rows")
        val before = field.left
        onNodeWithTag(LINES).performTouchInput { swipeLeft() }
        waitForIdle()
        assertEquals(before, onNodeWithTag(FIELD).getUnclippedBoundsInRoot().left, "the code moved sideways")
    }

    /**
     * Each line's number stands by its first row: the long line's rows after its first carry none, and the next
     * line's number stands by the row after its last.
     */
    @Test
    fun a_wrapped_line_s_number_stands_by_its_first_row() = runComposeUiTest {
        val state = CodeEditorState("one\n$MEDIUM\nthree")
        setContent {
            ColorPage(colors = TOLD_APART) { Wrapped(state, Modifier.width(240.dp).height(160.dp)) }
        }
        val lines = drawnAs(LINES)
        val numbered = (0 until lines.height / ROW_PX).filter { row ->
            val gutter = IntRect(0, OVER_PX + row * ROW_PX, CODE_FROM_PX, OVER_PX + (row + 1) * ROW_PX)
            gutter.bottom <= lines.height && lines.boundsOf(TOLD_APART.textSecondary, within = gutter) != null
        }
        assertEquals(3, numbered.size, "a number for each line, by its first row: rows $numbered")
        assertEquals(listOf(0, 1), numbered.take(2))
        assertTrue(numbered[2] > 2, "the third line's number stands under the long line's last row: rows $numbered")
    }

    /** The band of a marked line that wraps covers every row of it, and stops at the line after. */
    @Test
    fun the_band_of_a_wrapped_line_covers_all_its_rows() = runComposeUiTest {
        val state = CodeEditorState("one\n$MEDIUM\nthree", initialSelection = TextRange(1))
        val mark = mapOf(1 to CodeMark(CodeTone.Warning))
        setContent {
            ColorPage(colors = TOLD_APART) { Wrapped(state, Modifier.width(240.dp).height(160.dp), lineMarks = mark) }
        }
        val field = onNodeWithTag(FIELD).getUnclippedBoundsInRoot()
        val rows = ((field.bottom - field.top) / ROW).roundToInt()
        val lines = drawnAs(LINES)
        val x = lines.width - 20 * PIXELS
        for (row in 1 until rows - 1) {
            val y = OVER_PX + row * ROW_PX + ROW_PX / 2
            assertClose(TOLD_APART.warning.container, lines[x, y], "the band on row $row")
        }
        val after = OVER_PX + (rows - 1) * ROW_PX + ROW_PX / 2
        assertTrue(lines[x, after] != TOLD_APART.warning.container, "the band on the line after the marked one")
    }

    /**
     * A line the editor draws, outside the window, wraps as the window's lines do, and is brought on whole: the
     * editor counts its rows before it is built.
     */
    @Test
    fun a_drawn_line_wraps_and_is_brought_on_whole() = runComposeUiTest {
        val state = CodeEditorState(MANY)
        setContent { TestTheme { Wrapped(state) } }
        state.revealLines(LONG_AT..LONG_AT)
        waitForIdle()
        val line = onNodeWithTag(drawn(LONG_AT + 1)).getUnclippedBoundsInRoot()
        val rows = ((line.bottom - line.top) / ROW).roundToInt()
        assertTrue(rows > 1, "the drawn line wraps: it takes $rows rows")
        val room = onNodeWithTag(LINES).getUnclippedBoundsInRoot()
        assertTrue(line.top >= room.top - EDGE && line.bottom <= room.bottom + EDGE, "the line is on the screen whole")
        assertEquals(TextRange.Zero, state.selection)
    }

    /** A press on the second row of a drawn line that wraps puts the caret on that row, past the first. */
    @Test
    fun a_press_on_a_drawn_line_s_second_row_puts_the_caret_there() = runComposeUiTest {
        val state = CodeEditorState(MANY)
        setContent { TestTheme { Wrapped(state) } }
        state.revealLines(LONG_AT..LONG_AT)
        waitForIdle()
        onNodeWithTag(drawn(LONG_AT + 1)).performTouchInput {
            // Well past the numbers of three hundred lines, on the second row.
            click(Offset(INTO_THE_CODE.toPx(), ROW.toPx() * 1.5f))
        }
        waitForIdle()
        val column = state.selection.end - state.lineStart(LONG_AT)
        assertEquals(LONG_AT, state.lineOf(state.selection.end), "the caret is on the line pressed")
        assertTrue(column > 10, "the caret is on the second row, not the first: column $column")
    }

    /** A stretch over a line that wraps is marked on every row it lies on, and only there. */
    @Test
    fun a_stretch_over_a_wrapped_line_is_marked_on_each_of_its_rows() = runComposeUiTest {
        val state = CodeEditorState("one\n$MEDIUM\nthree", initialSelection = TextRange(1))
        val start = state.lineStart(1)
        val whole = CodeRangeMark(start, start + MEDIUM.length, CodeMark(CodeTone.Danger), CodeRangeStyle.Highlight)
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(240.dp).height(160.dp),
                    rangeMarks = listOf(whole),
                    softWrap = true,
                    tagKey = "wrap"
                )
            }
        }
        val field = onNodeWithTag(FIELD).getUnclippedBoundsInRoot()
        val rows = ((field.bottom - field.top) / ROW).roundToInt()
        val fill = TOLD_APART.danger.color.copy(alpha = HIGHLIGHT).compositeOver(TOLD_APART.surface)
        val lines = drawnAs(LINES)
        val marked = (0 until rows).filter { row ->
            val strip = IntRect(0, OVER_PX + row * ROW_PX, lines.width, OVER_PX + (row + 1) * ROW_PX)
            lines.boundsOf(fill, within = strip) != null
        }
        assertEquals((1 until rows - 1).toList(), marked, "the rows the stretch is filled on, of $rows")
    }

    /** The app's selection on a line that wraps, far down the text, brings the caret's row onto the screen. */
    @Test
    fun a_caret_moved_far_by_the_app_is_brought_onto_the_screen() = runComposeUiTest {
        val state = CodeEditorState(MANY)
        setContent { TestTheme { Wrapped(state) } }
        waitForIdle()
        state.selection = TextRange(state.lineStart(LONG_AT) + MEDIUM.length)
        waitForIdle()
        val field = onNodeWithTag(FIELD).getUnclippedBoundsInRoot()
        val room = onNodeWithTag(LINES).getUnclippedBoundsInRoot()
        assertTrue(field.top < room.bottom && field.bottom > room.top, "the window round the caret is on the screen")
        assertEquals(LONG_AT, state.lineOf(state.selection.end))
    }

    @Composable
    @SuppressLint("ModifierParameter") // The size the tests' editor has unless a test gives its own.
    private fun Wrapped(
        state: CodeEditorState,
        modifier: Modifier = Modifier.width(240.dp).height(240.dp),
        lineMarks: Map<Int, CodeMark> = emptyMap()
    ) {
        PantrixCodeEditor(
            state = state,
            modifier = modifier,
            lineMarks = lineMarks,
            softWrap = true,
            tagKey = "wrap"
        )
    }

    private fun drawn(number: Int): String = "CodeEditor_wrap.Line_$number"

    private companion object {
        const val FIELD = "CodeEditor_wrap"
        const val LINES = "CodeEditor_wrap.Lines_window"

        /** A line of some two hundred characters, in words. */
        val LONG = (1..30).joinToString(" ") { "word$it" }

        /** A line of some fifty characters, in words: three rows or so of an editor 240dp wide. */
        val MEDIUM = (1..8).joinToString(" ") { "word$it" }

        /** Three hundred short lines, and a longer one far down them, outside the window round the text's start. */
        const val LONG_AT = 150
        val MANY = (0 until 300).joinToString("\n") { if (it == LONG_AT) MEDIUM else "line ${it + 1}" }

        /** A line of the code type on Android: 20dp of words and 2dp over and under them. */
        val ROW: Dp = 24.dp

        /** How far a line may stand from where it is meant to, for the rounding of its pixels. */
        val EDGE: Dp = 1.dp

        /** Some way into the code of a text of three hundred lines, past its numbers. */
        val INTO_THE_CODE: Dp = 80.dp

        /** The page of the colour tests has four pixels to a dp. */
        const val PIXELS = 4
        const val ROW_PX = 24 * PIXELS
        const val OVER_PX = 8 * PIXELS
        const val CODE_FROM_PX = 40 * PIXELS

        /** How strong a highlighted stretch's fill is: a share of its tone's colour. */
        const val HIGHLIGHT = 0.28f
    }
}
