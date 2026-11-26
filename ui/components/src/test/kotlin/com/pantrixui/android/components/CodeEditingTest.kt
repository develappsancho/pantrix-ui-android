package com.pantrixui.android.components

import androidx.compose.ui.text.TextRange
import com.pantrixui.android.components.data.codeblock.CodeToken
import com.pantrixui.android.components.data.codeblock.CodeTokenKind
import com.pantrixui.android.components.data.codeeditor.Bracket
import com.pantrixui.android.components.data.codeeditor.CodeAids
import com.pantrixui.android.components.data.codeeditor.CodeDocument
import com.pantrixui.android.components.data.codeeditor.CodeEditorState
import com.pantrixui.android.components.data.codeeditor.CodeHighlight
import com.pantrixui.android.components.data.codeeditor.CodeHighlighter
import com.pantrixui.android.components.data.codeeditor.CodeHighlights
import com.pantrixui.android.components.data.codeeditor.CodeSyntax
import com.pantrixui.android.components.data.codeeditor.EditAid
import com.pantrixui.android.components.data.codeeditor.Typing
import com.pantrixui.android.components.data.codeeditor.deleteLines
import com.pantrixui.android.components.data.codeeditor.duplicateLines
import com.pantrixui.android.components.data.codeeditor.indent
import com.pantrixui.android.components.data.codeeditor.matchAt
import com.pantrixui.android.components.data.codeeditor.moveLines
import com.pantrixui.android.components.data.codeeditor.outdent
import com.pantrixui.android.components.data.codeeditor.selectedLines
import com.pantrixui.android.components.data.codeeditor.toggleComment
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * The help an editor gives with code: the indent a line feed carries on, the brackets and quotes closed as they are
 * typed, the lines moved, copied, taken out and commented, and the bracket that pairs with the caret's.
 */
@RunWith(RobolectricTestRunner::class)
class CodeEditingTest {
    /** A line feed carries the line's indent on, and one step more after an opening bracket. */
    @Test
    fun a_line_feed_carries_the_indent_on() {
        val text = "  key: value\n  list: ["
        assertAid("\n  ", TextRange(15), typed(text, at = 12, "\n"))
        assertAid("\n    ", TextRange(text.length + 5), typed(text, at = text.length, "\n"))
        assertNull(typed("plain", at = 5, "\n"))
    }

    /** Between an opening bracket and its closing one, a line feed puts the closing one on a line of its own. */
    @Test
    fun a_line_feed_between_a_pair_puts_the_closing_one_on_a_line_of_its_own() {
        val aid = typed("  {  }", at = 3, "\n")!!
        assertEquals("  {\n    \n  }", apply("  {  }", aid))
        assertEquals(TextRange(8), aid.selection)
    }

    /**
     * A bracket or a quote typed before a space, a closing bracket or the line's end is closed at once; one typed
     * before a word, or a quote typed after a letter, is not.
     */
    @Test
    fun a_bracket_or_a_quote_is_closed_where_nothing_follows_it() {
        assertAid("()", TextRange(6), typed("call ", at = 5, "("))
        assertAid("[]", TextRange(2), typed("{ }", at = 1, "["))
        assertAid("\"\"", TextRange(1), typed("}", at = 0, "\""))
        assertNull(typed("word", at = 0, "("))
        assertNull(typed("don", at = 3, "'"))
        assertNull(typed("x", at = 1, "a"))
        assertNull(typed("call ", at = 5, "(", aids = CodeAids(CodeSyntax(), "  ", closesPairs = false, null)))
    }

    /** Typed over a selection, a bracket or a quote goes round it, and the selection stays on what it held. */
    @Test
    fun a_bracket_typed_over_a_selection_goes_round_it() {
        val aid = typed("say hello", selection = TextRange(4, 9), "\"")!!
        assertEquals("say \"hello\"", apply("say hello", aid))
        assertEquals(TextRange(5, 10), aid.selection)
    }

    /** A closing one the editor put in is typed over; one that was there already is not. */
    @Test
    fun a_closing_one_the_editor_put_in_is_typed_over() {
        val over = typed("f()", at = 2, ")", typedOver = { it == 2 })!!
        assertEquals("f()", apply("f()", over))
        assertEquals(TextRange(3), over.selection)
        assertNull(typed("f()", at = 2, ")", typedOver = { false }))
    }

    /** Backspace on an opening bracket with its closing one after it takes the two out. */
    @Test
    fun backspace_takes_an_empty_pair_out() {
        val aid = CodeAids(CodeSyntax(), "  ", closesPairs = true, null)
            .aid(CodeDocument.of("f()"), Typing(1, 2, "", TextRange(2))) { false }!!
        assertEquals("f", apply("f()", aid))
        assertEquals(TextRange(1), aid.selection)
    }

    /** In a string or a comment, as the highlighter reads them, nothing is closed. */
    @Test
    fun nothing_is_closed_in_a_string_or_a_comment() {
        val text = "\"a b\" // c "
        val aids = aidsOf(text)
        assertNull(typed(text, at = 2, "(", aids))
        assertNull(typed(text, at = text.length, "(", aids))
        assertAid("()", TextRange(6), typed(text, at = 5, "(", aids))
    }

    /** Tab puts spaces in as far as the next step; Shift+Tab takes them out back to the step before, or a tab. */
    @Test
    fun tab_goes_to_the_next_step_and_shift_tab_back() {
        val state = CodeEditorState("abc\n   d\n\te", initialSelection = TextRange(1))
        state.indent("    ")
        assertEquals("a   bc", state.line(0))
        state.selection = TextRange(state.lineStart(1), state.lineStart(2) + 1)
        state.outdent("    ")
        assertEquals(listOf("a   bc", "d", "e"), state.text.lines())
        state.selection = TextRange(0, state.lineStart(1))
        state.indent("\t")
        assertEquals("\ta   bc", state.line(0))
    }

    /** A selection that ends at a line's start is not on that line: the lines worked on end before it. */
    @Test
    fun a_selection_that_ends_at_a_line_s_start_is_not_on_that_line() {
        val state = CodeEditorState("a\nb\nc", initialSelection = TextRange(0, 2))
        assertEquals(0..0, state.selectedLines())
        state.selection = TextRange(0, 3)
        assertEquals(0..1, state.selectedLines())
        state.selection = TextRange(2)
        assertEquals(1..1, state.selectedLines())
    }

    /** Lines move a line up and down, with the selection on them, and stay where they are at the text's ends. */
    @Test
    fun lines_move_up_and_down() {
        val state = CodeEditorState("one\ntwo\nthree", initialSelection = TextRange(5))
        state.moveLines(down = true)
        assertEquals("one\nthree\ntwo", state.text)
        assertEquals(TextRange(11), state.selection)
        state.moveLines(down = true)
        assertEquals("one\nthree\ntwo", state.text)
        state.selection = TextRange(0, 6)
        state.moveLines(down = true)
        assertEquals("two\none\nthree", state.text)
        assertEquals(TextRange(4, 10), state.selection)
        state.moveLines(down = false)
        assertEquals("one\nthree\ntwo", state.text)
        state.undo()
        assertEquals("two\none\nthree", state.text)
    }

    /** Lines are copied under themselves with the selection on the copy, or over themselves. */
    @Test
    fun lines_are_copied_under_and_over_themselves() {
        val state = CodeEditorState("a\nb", initialSelection = TextRange(1))
        state.duplicateLines(down = true)
        assertEquals("a\na\nb", state.text)
        assertEquals(TextRange(3), state.selection)
        state.duplicateLines(down = false)
        assertEquals("a\na\na\nb", state.text)
        assertEquals(TextRange(3), state.selection)
    }

    /** The selection's lines are taken out, and the caret goes to the same column of the line in their place. */
    @Test
    fun lines_are_taken_out() {
        val state = CodeEditorState("first\nsecond\nthird", initialSelection = TextRange(9))
        state.deleteLines()
        assertEquals("first\nthird", state.text)
        assertEquals(TextRange(9), state.selection)
        state.deleteLines()
        assertEquals("first", state.text)
        assertEquals(TextRange(3), state.selection)
        state.deleteLines()
        assertEquals("", state.text)
    }

    /**
     * The selection's lines are commented out at the column of the least indented, the empty ones left as they are,
     * and in again where they all are.
     */
    @Test
    fun lines_are_commented_out_and_in_again() {
        val json = CodeSyntax(lineComment = "//")
        val state = CodeEditorState("{\n  \"a\": 1,\n\n    \"b\": 2\n}")
        state.selection = TextRange(state.lineStart(1), state.lineStart(4) - 1)
        state.toggleComment(json)
        assertEquals("{\n  // \"a\": 1,\n\n  //   \"b\": 2\n}", state.text)
        state.toggleComment(json)
        assertEquals("{\n  \"a\": 1,\n\n    \"b\": 2\n}", state.text)
    }

    /** A language with only comments that close comments the lines out with one comment round them all. */
    @Test
    fun lines_are_commented_out_with_a_comment_that_closes() {
        val xml = CodeSyntax(brackets = "", blockCommentStart = "<!--", blockCommentEnd = "-->")
        val state = CodeEditorState("<a>\n  <b/>\n  <c/>\n</a>")
        state.selection = TextRange(state.lineStart(1), state.lineStart(2) + 3)
        state.toggleComment(xml)
        assertEquals("<a>\n  <!-- <b/>\n  <c/> -->\n</a>", state.text)
        state.toggleComment(xml)
        assertEquals("<a>\n  <b/>\n  <c/>\n</a>", state.text)
    }

    /**
     * The bracket by the caret pairs with the one that closes it, over lines and past the brackets in strings; the
     * bracket before the caret first.
     */
    @Test
    fun the_bracket_by_the_caret_pairs_with_the_one_that_closes_it() {
        val text = "{\n  \"a\": [\"]\", 1],\n  \"b\": {}\n}"
        val aids = aidsOf(text)
        val document = CodeDocument.of(text)
        assertEquals(Bracket(3, 0), aids.matchAt(document, 1)?.far)
        val list = text.indexOf('[')
        assertEquals(Bracket(1, 14), aids.matchAt(document, list + 1)?.far)
        assertEquals(Bracket(0, 0), aids.matchAt(document, text.length)?.far)
        // In a string, a bracket pairs with nothing.
        assertNull(aids.matchAt(document, text.indexOf("]\"") + 1))
        assertNull(aids.matchAt(document, 3))
    }

    private fun typed(
        text: String,
        at: Int,
        inserted: String,
        aids: CodeAids = CodeAids(CodeSyntax(), "  ", closesPairs = true, null),
        typedOver: (Int) -> Boolean = { false }
    ): EditAid? = aids.aid(CodeDocument.of(text), Typing(at, at, inserted, TextRange(at)), typedOver)

    private fun typed(
        text: String,
        selection: TextRange,
        inserted: String
    ): EditAid? = CodeAids(CodeSyntax(), "  ", closesPairs = true, null)
        .aid(CodeDocument.of(text), Typing(selection.min, selection.max, inserted, selection)) { false }

    private fun typed(
        text: String,
        at: Int,
        inserted: String,
        aids: CodeAids
    ): EditAid? = typed(text, at, inserted, aids, typedOver = { false })

    private fun assertAid(
        text: String,
        selection: TextRange,
        aid: EditAid?
    ) {
        assertEquals(text, aid?.text)
        assertEquals(selection, aid?.selection)
    }

    private fun apply(
        text: String,
        aid: EditAid
    ): String = text.substring(0, aid.start) + aid.text + text.substring(aid.end)

    /** Aids for [text] whose highlighter knows strings and line comments, with the text read. */
    private fun aidsOf(text: String): CodeAids {
        val highlights = CodeHighlights(StringsAndComments)
        highlights.follow(CodeDocument.of(text))
        highlights.readAll()
        @Suppress("UNCHECKED_CAST")
        return CodeAids(CodeSyntax(lineComment = "//"), "  ", closesPairs = true, highlights as CodeHighlights<Any>)
    }
}

/** Strings between double quotes, and comments from two slashes to the line's end. */
private object StringsAndComments : CodeHighlighter<Unit> {
    override val initialState = Unit

    override fun highlight(
        line: String,
        state: Unit
    ): CodeHighlight<Unit> {
        val tokens = Regex("\"(\\\\.|[^\"])*\"?|//.*").findAll(line).map { match ->
            val kind = if (match.value.startsWith("//")) CodeTokenKind.Comment else CodeTokenKind.StringLiteral
            CodeToken(match.range.first, match.range.last + 1, kind)
        }
        return CodeHighlight(tokens.toList(), state)
    }
}
