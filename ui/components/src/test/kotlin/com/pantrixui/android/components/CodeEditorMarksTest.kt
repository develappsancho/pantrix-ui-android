package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeMarkAction
import com.pantrixui.android.components.data.codeblock.CodeTone
import com.pantrixui.android.components.data.codeeditor.CodeDocument
import com.pantrixui.android.components.data.codeeditor.CodeEditorState
import com.pantrixui.android.components.data.codeeditor.CodeRangeMark
import com.pantrixui.android.components.data.codeeditor.CodeRangeStyle
import com.pantrixui.android.components.data.codeeditor.EditorMarks
import com.pantrixui.android.components.data.codeeditor.PantrixCodeEditor
import com.pantrixui.android.components.data.codeeditor.noteFor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

/**
 * What an editor says about its lines and stretches: which marks lie on which line, which one shows its message, and
 * the message itself, shown while the caret is in a stretch or a mouse is over it.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CodeEditorMarksTest {
    /** A stretch lies on every line it touches; one past the text's end is cut to it, and a missing line left out. */
    @Test
    fun marks_are_kept_by_the_lines_they_lie_on() {
        val document = CodeDocument.of("one\ntwo\nthree")
        val across = CodeRangeMark(2, 6, CodeMark(CodeTone.Warning))
        val past = CodeRangeMark(10, 99, CodeMark(CodeTone.Info))
        val marks = EditorMarks.of(mapOf(1 to LINE, 7 to LINE), listOf(across, past), document)
        assertEquals(listOf(across), marks.rangesOn(0))
        assertEquals(listOf(across), marks.rangesOn(1))
        assertEquals(listOf(CodeRangeMark(10, 13, CodeMark(CodeTone.Info))), marks.rangesOn(2))
        assertEquals(setOf(1), marks.lines.keys)
    }

    /** Where several marks meet, the gravest is the one a line's dot and a message show. */
    @Test
    fun the_gravest_mark_is_the_one_shown() {
        val document = CodeDocument.of("a value here")
        val info = CodeRangeMark(0, 12, CodeMark(CodeTone.Info, "a hint"))
        val danger = CodeRangeMark(2, 7, CodeMark(CodeTone.Danger, "wrong"))
        val marks = EditorMarks.of(emptyMap(), listOf(info, danger), document)
        assertEquals(CodeTone.Danger, marks.dotOn(0))
        assertEquals(danger, marks.at(document, 4))
        assertEquals(info, marks.at(document, 10))
        // A stretch holds its two ends: a caret right after the last character is in it.
        assertEquals(danger, marks.at(document, 7))
    }

    /**
     * A highlighted stretch puts no dot before its line, however grave, and still shows its message: the dot is the
     * underlined stretches'.
     */
    @Test
    fun a_highlighted_stretch_puts_no_dot_before_its_line() {
        val document = CodeDocument.of("a value here")
        val changed = CodeRangeMark(2, 7, CodeMark(CodeTone.Danger, "changed"), style = CodeRangeStyle.Highlight)
        val hint = CodeRangeMark(8, 12, CodeMark(CodeTone.Info, "a hint"))
        assertNull(EditorMarks.of(emptyMap(), listOf(changed), document).dotOn(0))
        val marks = EditorMarks.of(emptyMap(), listOf(changed, hint), document)
        assertEquals(CodeTone.Info, marks.dotOn(0))
        assertEquals(changed, marks.at(document, 4))
    }

    /**
     * The stretch a mouse is over shows its message; else the one the caret is in while the editor has the focus;
     * else the mark of the caret's line. A mark without a message shows none.
     */
    @Test
    fun the_message_shown_is_the_hovered_one_then_the_caret_s() {
        val state = CodeEditorState("first line\nsecond", initialSelection = TextRange(3))
        val range = CodeRangeMark(0, 5, CodeMark(CodeTone.Danger, "under the caret"))
        val marks = EditorMarks.of(mapOf(1 to LINE), listOf(range), state.document)
        assertEquals("under the caret", marks.noteFor(state, hover = null, focused = true)?.mark?.message)
        assertNull(marks.noteFor(state, hover = null, focused = false))
        assertEquals("under the caret", marks.noteFor(state, hover = 2, focused = false)?.mark?.message)
        state.selection = TextRange(state.lineStart(1) + 2)
        assertEquals("the line's", marks.noteFor(state, hover = null, focused = true)?.mark?.message)
        val silent = EditorMarks.of(emptyMap(), listOf(range.copy(mark = CodeMark(CodeTone.Danger))), state.document)
        state.selection = TextRange(2)
        assertNull(silent.noteFor(state, hover = null, focused = true))
    }

    /** The message stands in the editor while the caret is in the stretch, and goes once the caret leaves it. */
    @Test
    fun a_stretch_s_message_shows_while_the_caret_is_in_it() = runComposeUiTest {
        val state = CodeEditorState("\"name\": \"Formatico\",\nnext", initialSelection = TextRange(12))
        val range = CodeRangeMark(8, 19, CodeMark(CodeTone.Danger, message = "Too long a name", source = "schema"))
        setContent { TestTheme { Marked(state, listOf(range)) } }
        onNodeWithTag("CodeEditor_marked").requestFocus()
        waitForIdle()
        onNodeWithText("Too long a name").assertExists()
        onNodeWithText("schema").assertExists()
        onNodeWithTag("CodeEditor_marked.Note_1").assertExists()
        state.selection = TextRange(state.lineStart(1))
        waitForIdle()
        onNodeWithText("Too long a name").assertDoesNotExist()
    }

    /** A mouse over a stretch shows its message, and takes it away when it leaves. */
    @Test
    fun a_mouse_over_a_stretch_shows_its_message() = runComposeUiTest {
        val state = CodeEditorState("0123456789012345678901234567890\nnext")
        val range = CodeRangeMark(0, 31, CodeMark(CodeTone.Warning, message = "A long number"))
        setContent { TestTheme { Marked(state, listOf(range)) } }
        onNodeWithText("A long number").assertDoesNotExist()
        onNodeWithTag("CodeEditor_marked").performMouseInput { moveTo(Offset(20f, 8f)) }
        waitForIdle()
        onNodeWithText("A long number").assertExists()
        onNodeWithTag("CodeEditor_marked.Lines_window").performMouseInput { moveTo(Offset(width - 2f, height - 2f)) }
        waitForIdle()
        onNodeWithText("A long number").assertDoesNotExist()
    }

    /**
     * A line is described by its own mark and then by its stretches, from their start; the caret's place by the
     * gravest stretch that holds it and has a description, else by its line's mark.
     */
    @Test
    fun a_line_and_the_caret_s_place_are_described_by_their_marks() {
        val document = CodeDocument.of("a value here\nnext")
        val first = CodeRangeMark(8, 12, CodeMark(CodeTone.Info, description = "Renamed"))
        val second = CodeRangeMark(0, 5, CodeMark(CodeTone.Danger, description = "Added"))
        val silent = CodeRangeMark(2, 4, CodeMark(CodeTone.Danger))
        val own = CodeMark(CodeTone.Warning, description = "Changed")
        val marks = EditorMarks.of(mapOf(0 to own), listOf(first, second, silent), document)
        assertEquals(listOf("Changed", "Added", "Renamed"), marks.descriptionsOn(0))
        assertEquals(emptyList(), marks.descriptionsOn(1))
        // The silent stretch is graver than none, but has nothing to say: the next one that holds the place does.
        assertEquals("Added", marks.describedAt(document, 3))
        assertEquals("Renamed", marks.describedAt(document, 10))
        assertEquals("Changed", marks.describedAt(document, 6))
        assertNull(marks.describedAt(document, document.length))
    }

    /**
     * The note of a mark with actions draws them as buttons under its message; a press runs the action and gives the
     * focus back to the text, where the note stays while the caret is in the stretch.
     */
    @Test
    fun a_mark_s_actions_are_buttons_under_its_message() = runComposeUiTest {
        var fixed = 0
        var next = 0
        val state = CodeEditorState(ACTED_ON, initialSelection = TextRange(3))
        val range = CodeRangeMark(0, 5, actedOn(fix = { fixed++ }, next = { next++ }))
        setContent { TestTheme { Marked(state, listOf(range)) } }
        onNodeWithTag("CodeEditor_marked").requestFocus()
        waitForIdle()
        onNodeWithTag("CodeEditor_marked.NoteAction_1").assertTextEquals("Add the comma")
        onNodeWithTag("CodeEditor_marked.NoteAction_2").assertTextEquals("Next problem")
        onNodeWithTag("CodeEditor_marked.NoteAction_1").performClick()
        waitForIdle()
        assertEquals(1, fixed)
        assertEquals(0, next)
        onNodeWithTag("CodeEditor_marked").assertIsFocused()
        onNodeWithText("Missing comma").assertExists()
    }

    /**
     * Ctrl+. takes the focus to the note's first action, and the note stays while the focus is in it, though the
     * text has lost it; Escape gives the focus back to the text.
     */
    @Test
    fun ctrl_period_takes_the_focus_to_the_first_action_and_escape_back() = runComposeUiTest {
        val state = CodeEditorState(ACTED_ON, initialSelection = TextRange(3))
        val range = CodeRangeMark(0, 5, actedOn(fix = {}, next = {}))
        setKeyboardContent { TestTheme { Marked(state, listOf(range)) } }
        onNodeWithTag("CodeEditor_marked").requestFocus()
        waitForIdle()
        onNodeWithTag("CodeEditor_marked").performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.Period) } }
        waitForIdle()
        onNodeWithTag("CodeEditor_marked.NoteAction_1").assertIsFocused()
        onNodeWithText("Missing comma").assertExists()
        onNodeWithTag("CodeEditor_marked.NoteAction_1").performKeyInput { pressKey(Key.Escape) }
        waitForIdle()
        onNodeWithTag("CodeEditor_marked").assertIsFocused()
        onNodeWithText("Missing comma").assertExists()
    }

    /** Ctrl+. in a stretch whose mark has no actions does nothing: the focus stays in the text. */
    @Test
    fun ctrl_period_without_actions_leaves_the_focus_in_the_text() = runComposeUiTest {
        val state = CodeEditorState(ACTED_ON, initialSelection = TextRange(3))
        val range = CodeRangeMark(0, 5, CodeMark(CodeTone.Danger, message = "Missing comma"))
        setContent { TestTheme { Marked(state, listOf(range)) } }
        onNodeWithTag("CodeEditor_marked").requestFocus()
        waitForIdle()
        onNodeWithTag("CodeEditor_marked").performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.Period) } }
        waitForIdle()
        onNodeWithTag("CodeEditor_marked").assertIsFocused()
        onNodeWithTag("CodeEditor_marked.NoteAction_1").assertDoesNotExist()
    }

    /** A mark offers two actions at the most: a third is an error where the mark is made. */
    @Test
    fun a_mark_offers_two_actions_at_the_most() {
        val action = CodeMarkAction("Fix") {}
        assertFailsWith<IllegalArgumentException> { CodeMark(CodeTone.Danger, actions = List(3) { action }) }
    }

    private companion object {
        val LINE = CodeMark(CodeTone.Warning, "the line's")

        /** A first line whose stretch from 0 to 5 is a problem. */
        const val ACTED_ON = "{ \"a\": 1 \"b\": 2 }\nnext"

        fun actedOn(
            fix: () -> Unit,
            next: () -> Unit
        ): CodeMark = CodeMark(
            CodeTone.Danger,
            message = "Missing comma",
            actions = listOf(CodeMarkAction("Add the comma", fix), CodeMarkAction("Next problem", next))
        )
    }
}

@Composable
private fun Marked(
    state: CodeEditorState,
    ranges: List<CodeRangeMark>
) {
    PantrixCodeEditor(
        state = state,
        modifier = Modifier.width(400.dp).height(240.dp),
        rangeMarks = ranges,
        tagKey = "marked"
    )
}
