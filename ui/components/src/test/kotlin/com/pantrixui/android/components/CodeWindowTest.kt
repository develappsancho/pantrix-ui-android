package com.pantrixui.android.components

import androidx.compose.ui.text.TextRange
import com.pantrixui.android.components.data.codeeditor.CodeDocument
import com.pantrixui.android.components.data.codeeditor.CodeWindow
import com.pantrixui.android.components.data.codeeditor.FieldEdit
import com.pantrixui.android.components.data.codeeditor.LONG_LINE
import com.pantrixui.android.components.data.codeeditor.StepKind
import com.pantrixui.android.components.data.codeeditor.spanBetween
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The window of lines an editor's text field holds: which lines it takes round the caret, and how a place in the
 * field and a place in the text become one another, a line too long to show whole among them.
 */
@RunWith(RobolectricTestRunner::class)
class CodeWindowTest {
    /** The window takes lines on either side of the caret's in turn, up to its count of lines or of characters. */
    @Test
    fun a_window_takes_the_lines_round_a_line() {
        val document = CodeDocument.of(List(1000) { "line $it" }.joinToString("\n"))
        val middle = CodeWindow.around(document, center = 500, lines = 10)
        assertEquals(495 until 505, middle.first until middle.last)
        val top = CodeWindow.around(document, center = 2, lines = 10)
        assertEquals(0 until 10, top.first until top.last)
        val foot = CodeWindow.around(document, center = 999, lines = 10)
        assertEquals(990 until 1000, foot.first until foot.last)
        // Long lines fill the window's characters before its lines.
        val heavy = CodeDocument.of(List(10) { "x".repeat(100) }.joinToString("\n"))
        assertEquals(3, CodeWindow.around(heavy, center = 5, characters = 250).lineCount)
    }

    @Test
    fun the_field_s_places_and_the_text_s_are_one_another() {
        val document = CodeDocument.of("zero\none\ntwo\nthree\nfour")
        val window = CodeWindow.of(document, 1, 4)
        assertEquals("one\ntwo\nthree", window.text)
        val start = document.lineStart(1)
        for (place in 0..window.text.length) {
            assertEquals(start + place, window.toDocument(place))
            assertEquals(place, window.toField(start + place))
        }
        // A place before the window is its start, and one after it its end.
        assertEquals(0, window.toField(2))
        assertEquals(window.text.length, window.toField(document.length))
        assertEquals(2, window.lineOfField(4))
        assertTrue(window.covers(TextRange(start, start + 5)))
        assertFalse(window.covers(TextRange(0, start + 5)))
    }

    /**
     * A line longer than the editor shows is held in part: a place in the part not shown is the end of what is, and
     * the end of that part stands for the line's own end where a range takes the line feed after it.
     */
    @Test
    fun a_line_too_long_to_show_is_held_in_part() {
        val long = "a".repeat(LONG_LINE + 50)
        val document = CodeDocument.of("$long\nb")
        val window = CodeWindow.of(document, 0, 2)
        assertEquals(LONG_LINE + 2, window.text.length)
        assertTrue(window.cuts(0))
        assertFalse(window.cuts(1))
        assertEquals(LONG_LINE, window.toField(LONG_LINE + 20))
        assertEquals(LONG_LINE, window.toDocument(LONG_LINE))
        assertEquals(LONG_LINE + 50, window.toDocument(LONG_LINE, pastTheHiddenPart = true))
        assertEquals(document.lineStart(1), window.toDocument(LONG_LINE + 1))
        assertFalse(window.covers(TextRange(LONG_LINE + 10)))
    }

    /** A window over a text that lost lines keeps no more lines than the text has. */
    @Test
    fun a_window_over_a_shorter_text_keeps_inside_it() {
        val document = CodeDocument.of(List(100) { "l" }.joinToString("\n"))
        val window = CodeWindow.of(document, 80, 100)
        val shorter = CodeDocument.of("x")
        val over = window.over(shorter, grown = -99)
        assertEquals(0 until 1, over.first until over.last)
        assertEquals("x", over.text)
    }

    /**
     * What a keyboard does to the field is one edit, with what the old and the new text share at its ends left out:
     * a keyboard that writes the word being typed again with each letter types that letter.
     */
    @Test
    fun an_edit_of_the_field_is_trimmed_to_what_changed() {
        val composed = spanBetween("val hel = 1", "val hell = 1", start = 4, oldEnd = 7).trimmed()!!
        assertEquals(7, composed.start)
        assertEquals(0, composed.removedLength)
        assertEquals("l", composed.inserted)
        assertEquals(StepKind.Typing, composed.kind())
        assertNull(spanBetween("same", "same", start = 0, oldEnd = 4).trimmed())
        assertEquals(StepKind.Deleting, FieldEdit(2, 1, "").kind())
        assertEquals(StepKind.Other, FieldEdit(0, 0, "a\nb").kind())
        assertEquals(StepKind.Other, FieldEdit(0, 2, "x").kind())
        assertTrue(FieldEdit(3, 4, "x").replaces(TextRange(7, 3)))
    }

    /**
     * A trimmed edit stands where the caret was, where it makes the same text there: a closing bracket typed before
     * another, which the web reports as the one replaced by two, and a Backspace in a run of like brackets.
     */
    @Test
    fun a_trimmed_edit_stands_where_the_caret_was() {
        val typed = spanBetween("f(x)", "f(x))", start = 3, oldEnd = 4).trimmed()!!
        assertEquals(4, typed.start)
        assertEquals(3, typed.atTheCaret(TextRange(3)).start)
        val back = spanBetween("((", "(", start = 0, oldEnd = 1).trimmed()!!.atTheCaret(TextRange(2))
        assertEquals(1, back.start)
        assertEquals(1, back.removedLength)
        // An edit that would make another text at the caret stays where it was made.
        assertEquals(4, FieldEdit(4, 0, "y", "f(x)").atTheCaret(TextRange(2)).start)
        assertEquals(4, FieldEdit(4, 0, ")", "f(x)").atTheCaret(TextRange(3, 2)).start)
    }
}
