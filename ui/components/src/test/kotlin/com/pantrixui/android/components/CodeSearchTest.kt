package com.pantrixui.android.components

import androidx.compose.ui.text.TextRange
import com.pantrixui.android.components.data.codeeditor.CodeDocument
import com.pantrixui.android.components.data.codeeditor.CodeEditorState
import com.pantrixui.android.components.data.codeeditor.CodeMatches
import com.pantrixui.android.components.data.codeeditor.CodeSearch
import com.pantrixui.android.components.data.codeeditor.findAll
import com.pantrixui.android.components.data.codeeditor.findNext
import com.pantrixui.android.components.data.codeeditor.replaceAll
import com.pantrixui.android.components.data.codeeditor.replaceNext
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * What a code editor's state finds and replaces: a text or a regular expression, with capitals told apart or not and
 * whole words or not, a match at a time in either direction round the text, and every match at once.
 */
@RunWith(RobolectricTestRunner::class)
class CodeSearchTest {
    /** The next match is the first after the selection, and after the last comes the first again. */
    @Test
    fun the_next_match_goes_round_the_text() {
        val state = CodeEditorState("one two\nOne three\none", initialSelection = TextRange(1))
        val one = CodeSearch("one")
        assertEquals(TextRange(8, 11), state.findNext(one))
        assertEquals(TextRange(18, 21), state.findNext(one))
        assertEquals(TextRange(0, 3), state.findNext(one))
        assertEquals(TextRange(0, 3), state.selection)
        assertEquals(TextRange(18, 21), state.findNext(one, backwards = true))
        assertEquals(TextRange(8, 11), state.findNext(one, backwards = true))
        assertNull(state.findNext(CodeSearch("four")))
        assertEquals(TextRange(8, 11), state.selection, "the selection where nothing is found")
    }

    /** Capitals are told apart where the search asks, and a whole word stands where nothing of a word is beside it. */
    @Test
    fun capitals_and_whole_words_are_told_apart_where_asked() {
        val state = CodeEditorState("Name name rename name_2 name")
        assertEquals(listOf(0, 5, 12, 17, 24), state.findAll(CodeSearch("name")).map { it.start })
        assertEquals(listOf(5, 12, 17, 24), state.findAll(CodeSearch("name", matchCase = true)).map { it.start })
        assertEquals(listOf(0, 5, 24), state.findAll(CodeSearch("name", wholeWord = true)).map { it.start })
        assertEquals(2, state.findAll(CodeSearch("name"), limit = 2).size)
    }

    /**
     * A regular expression matches as the platform reads it; one that cannot be read finds nothing, and one that
     * matches nothing at a place is passed over.
     */
    @Test
    fun a_regular_expression_is_read_and_one_that_cannot_be_finds_nothing() {
        val state = CodeEditorState("a1 b22 c333")
        val numbers = state.findAll(CodeSearch("\\d+", regex = true))
        assertEquals(listOf(TextRange(1, 2), TextRange(4, 6), TextRange(8, 11)), numbers)
        val broken = CodeSearch("(\\d", regex = true)
        assertFalse(broken.isValid)
        assertTrue(CodeSearch("(\\d").isValid)
        assertEquals(emptyList(), state.findAll(broken))
        assertNull(state.findNext(broken))
        assertEquals(3, state.findAll(CodeSearch("\\d*", regex = true)).size)
    }

    /**
     * Replacing the next match puts the replacement in place of the selected match and selects the next; a
     * regular expression's groups go into its replacement.
     */
    @Test
    fun the_selected_match_is_replaced_and_the_next_one_selected() {
        val state = CodeEditorState("\"a\": 1, \"b\": 2", initialSelection = TextRange(0))
        val key = CodeSearch("\"(\\w)\":", regex = true)
        assertEquals(TextRange(0, 4), state.replaceNext(key, "x"), "a caret on no match selects the next one")
        assertEquals("\"a\": 1, \"b\": 2", state.text)
        assertEquals(TextRange(12, 16), state.replaceNext(key, "\"$1_key\":"))
        assertEquals("\"a_key\": 1, \"b\": 2", state.text)
        assertEquals(TextRange(12, 16), state.selection)
        state.replaceNext(key, "$$$0")
        assertEquals("\"a_key\": 1, $\"b\": 2", state.text)
    }

    /** Every match is replaced at once, as one step of the history, and the count says how many there were. */
    @Test
    fun every_match_is_replaced_as_one_step() {
        val lines = List(2_000) { if (it % 3 == 0) "value = $it" else "other $it" }
        val state = CodeEditorState(lines.joinToString("\n"))
        val replaced = state.replaceAll(CodeSearch("value"), "VALUE")
        assertEquals(667, replaced)
        assertEquals("VALUE = 0", state.line(0))
        assertEquals("other 1", state.line(1))
        assertEquals("VALUE = 1998", state.line(1998))
        assertEquals(0, state.findAll(CodeSearch("value", matchCase = true)).size)
        state.undo()
        assertEquals(lines.joinToString("\n"), state.text)
        assertEquals(0, state.replaceAll(CodeSearch("nothing"), "x"))
    }

    /**
     * What the editor marks keeps the first matches by their places and counts the rest, and says which of them a
     * selection is.
     */
    @Test
    fun the_marked_matches_are_kept_by_their_places_and_counted() {
        val document = CodeDocument.of(List(30_000) { "x x" }.joinToString("\n"))
        val matches = CodeMatches.of(document, CodeSearch("x"))!!
        assertEquals(60_000, matches.count)
        assertEquals(3, matches.positionOf(TextRange(4, 5)))
        assertNull(matches.positionOf(TextRange(4, 6)))
        val seen = mutableListOf<Int>()
        matches.forEachOn(document.lineStart(1), document.lineEnd(1)) { start, _ -> seen += start }
        assertEquals(listOf(4, 6), seen)
        assertNull(CodeMatches.of(document, CodeSearch("")))
    }
}
