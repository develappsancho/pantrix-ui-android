package com.pantrixui.android.components

import androidx.compose.ui.text.TextRange
import com.pantrixui.android.components.data.codeeditor.CodeChange
import com.pantrixui.android.components.data.codeeditor.CodeEditorBuffer
import com.pantrixui.android.components.data.codeeditor.CodeEditorState
import com.pantrixui.android.components.data.codeeditor.CodeHistory
import com.pantrixui.android.components.data.codeeditor.CodeStep
import com.pantrixui.android.components.data.codeeditor.StepKind
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** What a code editor's state holds and does: its text and its places, the selection, edits and their history. */
@RunWith(RobolectricTestRunner::class)
class CodeEditorStateTest {
    @Test
    fun the_state_reads_its_text_a_line_at_a_time_and_whole() {
        val state = CodeEditorState("one\r\ntwo\n")
        assertEquals("one\ntwo\n", state.text)
        assertEquals(3, state.lineCount)
        assertEquals(8, state.length)
        assertEquals("two", state.line(1))
        assertEquals(4, state.lineStart(1))
        assertEquals(2, state.lineOf(8))
        // The whole text is made once for each change.
        assertSame(state.text, state.text)
    }

    /** The selection moves with the text around it, as it does when the same text is typed. */
    @Test
    fun an_edit_moves_the_selection_with_the_text_around_it() {
        val state = CodeEditorState("abcdef", initialSelection = TextRange(4, 5))
        state.replace(0, 2, "xyz")
        assertEquals(TextRange(5, 6), state.selection)
        state.replace(6, 7, "")
        assertEquals(TextRange(5, 6), state.selection)
        // Inside what was taken out, an end of the selection goes to the end of what was put in.
        state.replace(4, 6, "--")
        assertEquals(TextRange(6, 6), state.selection)
        // A caret where a text goes in, and nothing is taken out, ends up after it.
        state.replace(6, 6, "!")
        assertEquals(TextRange(7), state.selection)
        assertEquals("xyzc--!", state.text)
    }

    @Test
    fun the_selection_is_kept_inside_the_text() {
        val state = CodeEditorState("abc", initialSelection = TextRange(1, 9))
        assertEquals(TextRange(1, 3), state.selection)
        state.selection = TextRange(5, 1)
        assertEquals(TextRange(3, 1), state.selection)
        assertFailsWith<IllegalArgumentException> { state.replace(2, 4, "") }
        assertFailsWith<IllegalArgumentException> { state.replace(2, 1, "") }
    }

    /** One edit of several changes is one step: undone at once, with the selection put back where it was. */
    @Test
    fun an_edit_of_several_changes_is_undone_and_made_again_at_once() {
        val state = CodeEditorState("{\"a\": 1 \"b\": tru}", initialSelection = TextRange(3))
        state.edit {
            replace(13, 16, "true")
            replace(7, 7, ",")
            selection = TextRange(length)
        }
        assertEquals("{\"a\": 1, \"b\": true}", state.text)
        assertTrue(state.canUndo)
        state.undo()
        assertEquals("{\"a\": 1 \"b\": tru}", state.text)
        assertEquals(TextRange(3), state.selection)
        assertFalse(state.canUndo)
        assertTrue(state.canRedo)
        state.redo()
        assertEquals("{\"a\": 1, \"b\": true}", state.text)
        assertEquals(TextRange(19), state.selection)
        assertFalse(state.canRedo)
    }

    /** A block that changes nothing makes no step, and its selection is the state's all the same. */
    @Test
    fun an_edit_that_changes_nothing_makes_no_step() {
        val state = CodeEditorState("abc")
        state.edit {
            replace(1, 1, "")
            selection = TextRange(1, 2)
        }
        assertFalse(state.canUndo)
        assertEquals(0, state.revision)
        assertEquals(TextRange(1, 2), state.selection)
    }

    /** Typing is undone a word at a time: a space after a word starts a step, and the next word goes on it. */
    @Test
    fun typing_is_undone_a_word_at_a_time() {
        val state = CodeEditorState()
        "val a".forEach { state.type(it.toString()) }
        assertEquals("val a", state.text)
        state.undo()
        assertEquals("val", state.text)
        assertEquals(TextRange(3), state.selection)
        state.undo()
        assertEquals("", state.text)
        assertFalse(state.canUndo)
    }

    /** A caret that was moved ends the step being typed: what is typed there is a step of its own. */
    @Test
    fun typing_after_the_caret_moved_is_a_step_of_its_own() {
        val state = CodeEditorState()
        "abc".forEach { state.type(it.toString()) }
        state.selection = TextRange(1)
        state.type("x")
        assertEquals("axbc", state.text)
        state.undo()
        assertEquals("abc", state.text)
        state.undo()
        assertEquals("", state.text)
    }

    /** Characters taken out a key at a time, backwards or forwards, are one step until something else is done. */
    @Test
    fun characters_taken_out_a_key_at_a_time_are_one_step() {
        val state = CodeEditorState("abcdef", initialSelection = TextRange(4))
        state.takeOut(3, 4)
        state.takeOut(2, 3)
        state.takeOut(2, 3)
        assertEquals("abf", state.text)
        state.undo()
        assertEquals("abcdef", state.text)
        assertEquals(TextRange(4), state.selection)
    }

    /** A text put in place of the whole is undone as the user's own changes are, and the caret stays where it was. */
    @Test
    fun a_whole_new_text_is_one_step_and_keeps_the_caret() {
        val state = CodeEditorState("{\"a\":1}", initialSelection = TextRange(5))
        state.setText("{\n  \"a\": 1\n}")
        assertEquals(TextRange(5), state.selection)
        state.setText("x")
        assertEquals(TextRange(1), state.selection)
        state.undo()
        assertEquals("{\n  \"a\": 1\n}", state.text)
        state.undo()
        assertEquals("{\"a\":1}", state.text)
    }

    @Test
    fun a_text_put_in_has_its_carriage_returns_kept_as_line_feeds() {
        val state = CodeEditorState()
        state.replace(0, 0, "a\r\nb\rc")
        assertEquals("a\nb\nc", state.text)
        assertEquals(5, state.length)
        assertEquals(TextRange(5), state.selection)
    }

    /** The revision counts the changes of the text: a selection that moves is none. */
    @Test
    fun the_revision_counts_changes_of_the_text_and_not_of_the_selection() {
        val state = CodeEditorState("abc")
        state.selection = TextRange(1)
        assertEquals(0, state.revision)
        state.replace(0, 1, "x")
        state.undo()
        state.redo()
        assertEquals(3, state.revision)
        // An undo with nothing to undo changes nothing.
        state.redo()
        assertEquals(3, state.revision)
    }

    /** The history keeps its newest steps, and drops the oldest past its count or its weight. */
    @Test
    fun the_history_drops_its_oldest_steps_past_its_limits() {
        val counted = CodeHistory(limit = 3)
        repeat(5) { counted.record(step(it)) }
        assertEquals(3, counted.undoCount)
        val weighed = CodeHistory(weight = 10)
        weighed.record(step(0, "12345"))
        weighed.record(step(1, "123456"))
        assertEquals(1, weighed.undoCount)
        // The newest step stays, however much it weighs.
        weighed.record(step(2, "a text of more than ten characters"))
        assertEquals(1, weighed.undoCount)
        weighed.clear()
        assertEquals(0, weighed.undoCount)
    }

    /** Typed as the editor types: one change at the caret, put in as typing. */
    private fun CodeEditorState.type(text: String) {
        val caret = selection.end
        commit(CodeEditorBuffer(document, selection).apply { replace(caret, caret, text) }, StepKind.Typing)
    }

    /** Taken out as a key takes characters out. */
    private fun CodeEditorState.takeOut(
        start: Int,
        end: Int
    ) {
        commit(CodeEditorBuffer(document, selection).apply { replace(start, end, "") }, StepKind.Deleting)
    }

    private fun step(
        at: Int,
        put: String = "x"
    ): CodeStep = CodeStep(listOf(CodeChange(at, "", put)), TextRange(at), TextRange(at + 1), StepKind.Other)
}
