package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.PlatformTextInputInterceptor
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeToken
import com.pantrixui.android.components.data.codeblock.CodeTokenKind
import com.pantrixui.android.components.data.codeblock.CodeTone
import com.pantrixui.android.components.data.codeeditor.CodeEditorState
import com.pantrixui.android.components.data.codeeditor.CodeHighlight
import com.pantrixui.android.components.data.codeeditor.CodeHighlighter
import com.pantrixui.android.components.data.codeeditor.CodeSyntax
import com.pantrixui.android.components.data.codeeditor.PantrixCodeEditor
import com.pantrixui.android.components.elements.button.PantrixButton
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What the code editor does with what is typed and pressed: the text field over the window of lines round the caret
 * and the state kept one, the window moving with the caret, and the keys the editor answers itself.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CodeEditorTest {
    @Test
    fun what_is_typed_becomes_the_state_s_text() = runComposeUiTest {
        val state = CodeEditorState("val a = 1\nval b = 2", initialSelection = TextRange(9))
        setContent { TestTheme { Editor(state) } }
        field().requestFocus()
        field().performTextInput("0")
        waitForIdle()
        assertEquals("val a = 10\nval b = 2", state.text)
        assertEquals(TextRange(10), state.selection)
    }

    /** A caret put far down a long text brings the window there, and what is typed goes where the caret is. */
    @Test
    fun what_is_typed_far_down_a_long_text_goes_where_the_caret_is() = runComposeUiTest {
        val state = CodeEditorState(LONG)
        setContent { TestTheme { Editor(state) } }
        val line = 600
        val caret = state.lineStart(line) + 5
        state.selection = TextRange(caret)
        waitForIdle()
        field().requestFocus()
        field().performTextInput("XYZ")
        waitForIdle()
        assertEquals("line XYZ600", state.line(line))
        assertEquals(TextRange(caret + 3), state.selection)
        field().performTextInput("ab")
        waitForIdle()
        assertEquals("line XYZab600", state.line(line))
    }

    /**
     * A press on a line the editor draws, outside the window, puts the caret where it was and the window round it,
     * gives the field the focus, and what is typed then goes there.
     */
    @Test
    fun a_press_on_a_drawn_line_puts_the_caret_there_and_typing_follows() = runComposeUiTest {
        val state = CodeEditorState(LONG)
        setContent { TestTheme { Editor(state) } }
        // The window holds the lines round the caret at the start: a line past it is drawn by the editor.
        onNodeWithTag("CodeEditor_code.Lines_window").performScrollToNode(hasTestTag("CodeEditor_code.Line_301"))
        waitForIdle()
        onNodeWithTag("CodeEditor_code.Line_301").performTouchInput { click(Offset(right - 1f, centerY)) }
        waitForIdle()
        assertEquals(TextRange(state.lineStart(300) + state.line(300).length), state.selection)
        field().assertIsFocused()
        field().performTextInput("!")
        waitForIdle()
        assertEquals("line 300!", state.line(300))
    }

    /** Undo takes a word of typing back at a time, and the field shows the text the state has. */
    @Test
    fun undo_takes_typing_back_and_the_field_follows() = runComposeUiTest {
        val state = CodeEditorState("x", initialSelection = TextRange(1))
        setContent { TestTheme { Editor(state) } }
        field().requestFocus()
        "yz w".forEach { field().performTextInput(it.toString()) }
        waitForIdle()
        assertEquals("xyz w", state.text)
        field().performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.Z) } }
        waitForIdle()
        assertEquals("xyz", state.text)
        field().performTextInput("!")
        waitForIdle()
        assertEquals("xyz!", state.text)
    }

    /** The end of the text is the end of the whole text, and not of the window. */
    @Test
    fun ctrl_end_goes_to_the_end_of_the_whole_text() = runComposeUiTest {
        val state = CodeEditorState(LONG)
        setContent { TestTheme { Editor(state) } }
        field().requestFocus()
        field().performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.MoveEnd) } }
        waitForIdle()
        assertEquals(TextRange(state.length), state.selection)
        field().performTextInput("!")
        waitForIdle()
        assertEquals("line 999!", state.line(999))
    }

    /**
     * Tab indents the caret's line, or every line a selection is on, a selection that ends at a line's start not on
     * that one; Shift+Tab takes the indent out again.
     */
    @Test
    fun tab_indents_and_shift_tab_takes_the_indent_out() = runComposeUiTest {
        val state = CodeEditorState("a\nb\nc", initialSelection = TextRange(1))
        setContent { TestTheme { Editor(state) } }
        field().requestFocus()
        field().performKeyInput { pressKey(Key.Tab) }
        waitForIdle()
        assertEquals("a \nb\nc", state.text)
        state.selection = TextRange(0, state.lineStart(2))
        waitForIdle()
        field().performKeyInput { pressKey(Key.Tab) }
        waitForIdle()
        assertEquals("  a \n  b\nc", state.text)
        field().performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        waitForIdle()
        assertEquals("a \nb\nc", state.text)
    }

    /**
     * What is typed is helped as code is: a bracket is closed at once and its closing one typed over, a line feed
     * between the two indents the line between them, and Backspace takes an empty pair out.
     */
    @Test
    fun brackets_are_closed_and_a_line_feed_indents_between_them() = runComposeUiTest {
        val state = CodeEditorState("val a = ", initialSelection = TextRange(8))
        setContent { TestTheme { Editor(state) } }
        field().requestFocus()
        field().performTextInput("{")
        waitForIdle()
        assertEquals("val a = {}", state.text)
        assertEquals(TextRange(9), state.selection)
        field().performTextInput("\n")
        waitForIdle()
        assertEquals("val a = {\n  \n}", state.text)
        assertEquals(TextRange(12), state.selection)
        "f()".forEach { typed ->
            field().performTextInput(typed.toString())
            waitForIdle()
        }
        assertEquals("val a = {\n  f()\n}", state.text)
        assertEquals(TextRange(15), state.selection)
        field().performTextInput("(")
        waitForIdle()
        assertEquals("  f()()", state.line(1))
        field().performKeyInput { pressKey(Key.Backspace) }
        waitForIdle()
        assertEquals("val a = {\n  f()\n}", state.text)
    }

    /**
     * Alt+Down moves the caret's line down and Alt+Up back, Alt+Shift+Down copies it, Ctrl+/ comments it out, and
     * Ctrl+Shift+K takes it out.
     */
    @Test
    fun the_keys_for_lines_move_copy_comment_and_take_them_out() = runComposeUiTest {
        val state = CodeEditorState("one\ntwo\nthree", initialSelection = TextRange(0))
        setContent { TestTheme { Editor(state, syntax = CodeSyntax(lineComment = "#")) } }
        field().requestFocus()
        field().performKeyInput { withKeyDown(Key.AltLeft) { pressKey(Key.DirectionDown) } }
        waitForIdle()
        assertEquals("two\none\nthree", state.text)
        field().performKeyInput {
            withKeyDown(Key.AltLeft) { withKeyDown(Key.ShiftLeft) { pressKey(Key.DirectionDown) } }
        }
        waitForIdle()
        assertEquals("two\none\none\nthree", state.text)
        field().performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.Slash) } }
        waitForIdle()
        assertEquals("two\none\n# one\nthree", state.text)
        field().performKeyInput {
            withKeyDown(Key.CtrlLeft) { withKeyDown(Key.ShiftLeft) { pressKey(Key.K) } }
        }
        waitForIdle()
        assertEquals("two\none\nthree", state.text)
        assertEquals(2, state.lineOf(state.selection.end))
    }

    /** Ctrl+Shift+\\ goes to the bracket that pairs with the caret's, and back again. */
    @Test
    fun ctrl_shift_backslash_goes_to_the_bracket_that_pairs() = runComposeUiTest {
        val state = CodeEditorState("f(a, [b])", initialSelection = TextRange(1))
        setContent { TestTheme { Editor(state) } }
        field().requestFocus()
        val go: () -> Unit = {
            field().performKeyInput {
                withKeyDown(Key.CtrlLeft) { withKeyDown(Key.ShiftLeft) { pressKey(Key.Backslash) } }
            }
            waitForIdle()
        }
        go()
        assertEquals(TextRange(9), state.selection)
        go()
        assertEquals(TextRange(1), state.selection)
    }

    /** After Escape a Tab moves the focus on, so that the keyboard can always leave the editor. */
    @Test
    fun after_escape_tab_moves_the_focus_on() = runComposeUiTest {
        val state = CodeEditorState("a")
        setKeyboardContent {
            TestTheme {
                Column {
                    Editor(state)
                    PantrixButton(text = "Next", onClick = {}, tagKey = "next")
                }
            }
        }
        field().requestFocus()
        field().performKeyInput {
            pressKey(Key.Escape)
            pressKey(Key.Tab)
        }
        waitForIdle()
        assertEquals("a", state.text)
        onNodeWithTag("Button_next").assertIsFocused()
    }

    /**
     * A selection wider than the window, which the field holds only a part of, is replaced whole by what is typed and
     * taken out whole by Backspace.
     */
    @Test
    fun a_selection_wider_than_the_window_is_replaced_and_taken_out_whole() = runComposeUiTest {
        val state = CodeEditorState(LONG)
        setContent { TestTheme { Editor(state) } }
        field().requestFocus()
        field().performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.A) } }
        waitForIdle()
        assertEquals(TextRange(0, state.length), state.selection)
        field().performTextInput("x")
        waitForIdle()
        assertEquals("x", state.text)
        state.undo()
        waitForIdle()
        state.selection = TextRange(state.lineStart(10), state.lineStart(900))
        waitForIdle()
        field().performKeyInput { pressKey(Key.Backspace) }
        waitForIdle()
        assertEquals(LONG.lines().take(10) + LONG.lines().drop(900), state.text.lines())
    }

    /**
     * A line of more than ten thousand characters is shown up to there, with a mark saying how many more it holds,
     * and what is typed in the part shown keeps the rest of it.
     */
    @Test
    fun a_very_long_line_is_shown_in_part_and_kept_whole() = runComposeUiTest {
        val long = "a".repeat(12_000)
        val state = CodeEditorState("$long\nnext", initialSelection = TextRange(5))
        setContent { TestTheme { Editor(state) } }
        onNodeWithText("+2000 more").assertExists()
        field().requestFocus()
        field().performTextInput("b")
        waitForIdle()
        assertEquals("aaaaab" + "a".repeat(11_995), state.line(0))
        assertEquals("next", state.line(1))
        // The line feed after the part shown is the line's own: taking it out joins the next line to all of it.
        state.selection = TextRange(state.lineStart(1))
        waitForIdle()
        field().performKeyInput { pressKey(Key.Backspace) }
        waitForIdle()
        assertEquals("aaaaab" + "a".repeat(11_995) + "next", state.text)
    }

    /** A drag from a drawn line selects as far as the pointer goes, over the lines it passes. */
    @Test
    fun a_drag_from_a_drawn_line_selects_as_far_as_the_pointer_goes() = runComposeUiTest {
        val state = CodeEditorState(LONG)
        setContent { TestTheme { Editor(state) } }
        onNodeWithTag("CodeEditor_code.Lines_window").performScrollToNode(hasTestTag("CodeEditor_code.Line_301"))
        waitForIdle()
        onNodeWithTag("CodeEditor_code.Line_301").performTouchInput {
            down(Offset(1f, centerY))
            moveBy(Offset(0f, height * 2f))
            moveBy(Offset(width - 2f, 0f))
            up()
        }
        waitForIdle()
        assertEquals(state.lineStart(300), state.selection.start)
        assertEquals(302, state.lineOf(state.selection.end))
    }

    /** The code scrolls sideways to keep the caret on the screen as a long line is typed at its end. */
    @Test
    fun the_code_scrolls_sideways_to_keep_the_caret_on_the_screen() = runComposeUiTest {
        val line = "x".repeat(200)
        val state = CodeEditorState(line, initialSelection = TextRange(line.length))
        setContent { TestTheme { Editor(state) } }
        field().requestFocus()
        field().performTextInput("!")
        waitForIdle()
        // The field is placed as far back as the code is scrolled: its start has gone off the editor's left side.
        val field = field().getUnclippedBoundsInRoot()
        val lines = onNodeWithTag("CodeEditor_code.Lines_window").getUnclippedBoundsInRoot()
        assertTrue(field.left < lines.left, "the code was not scrolled: ${field.left} is not before ${lines.left}")
    }

    @Test
    fun a_read_only_editor_takes_no_typing_and_no_tab() = runComposeUiTest {
        val state = CodeEditorState("abc", initialSelection = TextRange(1))
        setContent {
            TestTheme {
                PantrixCodeEditor(state = state, modifier = Modifier.height(200.dp), readOnly = true, tagKey = "code")
            }
        }
        field().requestFocus()
        field().performKeyInput { pressKey(Key.Tab) }
        field().performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.Z) } }
        waitForIdle()
        assertEquals("abc", state.text)
    }

    /**
     * A comment's run is slanted and a run over a part of it upright; the other runs ask for no style of the type: a
     * run that asks for one has its font found again where the window's thousands of runs are laid out.
     */
    @Test
    fun a_comment_is_slanted_a_run_over_it_upright_and_the_rest_ask_for_no_style() = runComposeUiTest {
        val state = CodeEditorState("val a // TODO")
        setContent {
            TestTheme {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(400.dp).height(200.dp),
                    highlighter = CommentAndTodo,
                    tagKey = "code"
                )
            }
        }
        val layouts = mutableListOf<TextLayoutResult>()
        field().performSemanticsAction(SemanticsActions.GetTextLayoutResult) { assertTrue(it(layouts)) }
        val runs = layouts.first().layoutInput.text.spanStyles

        fun slantOf(start: Int, end: Int) = runs.single { it.start == start && it.end == end }.item.fontStyle
        assertEquals(null, slantOf(0, 3), "a keyword")
        assertEquals(FontStyle.Italic, slantOf(6, 13), "the comment")
        assertEquals(FontStyle.Normal, slantOf(9, 13), "a keyword over the comment")
    }

    /**
     * Typing keeps the keyboard's session: the field is the same field to Foundation from key to key, in an editor
     * with a mark on a line, whose marks are read anew at each key. A session started again at a key loses a key that
     * comes meanwhile, as an iPhone's do.
     */
    @Test
    fun typing_keeps_the_keyboard_s_session() = runComposeUiTest {
        val state = CodeEditorState("val a = 1", initialSelection = TextRange(9))
        var sessions = 0
        val counting = PlatformTextInputInterceptor { request, next ->
            sessions++
            next.startInputMethod(request)
        }
        setContent {
            TestTheme {
                InterceptPlatformTextInput(counting) {
                    PantrixCodeEditor(
                        state = state,
                        modifier = Modifier.width(400.dp).height(300.dp),
                        lineMarks = mapOf(0 to CodeMark(CodeTone.Warning, "A mark")),
                        tagKey = "code"
                    )
                }
            }
        }
        field().requestFocus()
        waitForIdle()
        val started = sessions
        repeat(3) {
            field().performTextInput("x")
            waitForIdle()
        }
        assertEquals("val a = 1xxx", state.text)
        assertEquals(started, sessions, "sessions started while typing")
    }

    /**
     * A far drag of a long document's thumb shows the lines where the thumb is: half way down the track, the lines
     * half way down the document. The list is put there straight, not scrolled by pixels across every line between.
     */
    @Test
    fun a_far_drag_of_the_thumb_shows_the_lines_where_the_thumb_is() = runComposeUiTest {
        val state = CodeEditorState(List(50_000) { "line $it" }.joinToString("\n"))
        setContent { TestTheme { Editor(state) } }
        waitForIdle()
        onNodeWithTag("CodeEditor_code.Lines_window").performMouseInput {
            moveTo(Offset(width - 4f, 8f))
            press()
            moveBy(Offset(0f, height / 2f))
            release()
        }
        waitForIdle()
        val shown = onAllNodes(
            SemanticsMatcher("a line") { node ->
                node.config.getOrNull(SemanticsProperties.TestTag).orEmpty().startsWith("CodeEditor_code.Line_")
            }
        ).fetchSemanticsNodes().map { it.config[SemanticsProperties.TestTag].substringAfterLast('_').toInt() }
        val first = shown.min()
        assertTrue(first in 20_000..30_000, "half way down the track, half way down the document: $first")
    }

    private fun ComposeUiTest.field(): SemanticsNodeInteraction = onNodeWithTag("CodeEditor_code")

    private companion object {
        val LONG = List(1000) { "line $it" }.joinToString("\n")
    }
}

@androidx.compose.runtime.Composable
private fun Editor(
    state: CodeEditorState,
    syntax: CodeSyntax = CodeSyntax()
) {
    PantrixCodeEditor(
        state = state,
        modifier = Modifier.width(400.dp).height(300.dp),
        syntax = syntax,
        tagKey = "code"
    )
}

/** A keyword at the line's start, a comment from `//` on, and a keyword over a part of the comment. */
private object CommentAndTodo : CodeHighlighter<Unit> {
    override val initialState = Unit

    override fun highlight(
        line: String,
        state: Unit
    ): CodeHighlight<Unit> {
        val comment = line.indexOf("//")
        val todo = line.indexOf("TODO")
        val tokens = listOf(
            CodeToken(0, 3, CodeTokenKind.Keyword),
            CodeToken(comment, line.length, CodeTokenKind.Comment),
            CodeToken(todo, todo + 4, CodeTokenKind.Keyword)
        )
        return CodeHighlight(tokens, state)
    }
}
