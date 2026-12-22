package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.WindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.pantrixui.android.components.data.codeeditor.CodeEditorState
import com.pantrixui.android.components.data.codeeditor.CodeKey
import com.pantrixui.android.components.data.codeeditor.PantrixCodeEditor
import com.pantrixui.android.components.data.codeeditor.RowPlace
import com.pantrixui.android.components.data.codeeditor.aboveTheKeyboard
import com.pantrixui.android.components.data.codeeditor.rowLift
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * The row of keys at a code editor's foot on a phone: when it stands there, what its keys of text type, what the
 * editor's own keys do, and that none of them takes the focus from the code.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CodeKeyRowTest {
    /**
     * The row stands at the foot of an editor that has the focus on a platform used by touch, and goes when the focus
     * goes, here to the find bar's search field.
     */
    @Test
    fun the_row_stands_while_the_editor_has_the_focus_on_touch() = runComposeUiTest {
        val state = CodeEditorState(TEXT)
        setContent { TestTheme { Editor(state) } }
        key("tab").assertDoesNotExist()
        code().requestFocus()
        waitForIdle()
        key("tab").assertExists()
        text(1).assertExists()
        state.find.open()
        waitForIdle()
        key("tab").assertDoesNotExist()
    }

    /** A row stands over the keyboard, but not in an editor whose text cannot be changed, or given no keys. */
    @Test
    fun no_row_stands_in_a_read_only_editor_or_without_keys() = runComposeUiTest {
        var readOnly by mutableStateOf(false)
        var keys by mutableStateOf(CodeKey.DefaultRow)
        val state = CodeEditorState(TEXT)
        setContent { TestTheme { Editor(state, keys, readOnly) } }
        code().requestFocus()
        waitForIdle()
        key("tab").assertExists()
        readOnly = true
        waitForIdle()
        key("tab").assertDoesNotExist()
        readOnly = false
        keys = emptyList()
        waitForIdle()
        key("tab").assertDoesNotExist()
    }

    /**
     * A key of text types as the keyboard does, with the editor's help: an opening bracket is closed and its closing
     * one typed over, a quote round a selection wraps it. The code keeps the focus.
     */
    @Test
    fun a_key_of_text_types_with_the_editors_help_and_keeps_the_focus() = runComposeUiTest {
        val state = CodeEditorState("", initialSelection = TextRange(0))
        setContent { TestTheme { Editor(state) } }
        code().requestFocus()
        text(1).performClick()
        waitForIdle()
        assertEquals("{}", state.text)
        assertEquals(TextRange(1), state.selection)
        code().assertIsFocused()
        text(2).performClick()
        waitForIdle()
        assertEquals("{}", state.text, "the closing bracket the editor put in, typed over")
        assertEquals(TextRange(2), state.selection)
        state.replace(0, state.length, "name")
        state.selection = TextRange(0, 4)
        text(5).performClick()
        waitForIdle()
        assertEquals("\"name\"", state.text)
        code().assertIsFocused()
    }

    /** A key clicked with a mouse, as on a tablet with one, keeps the focus on the code too. */
    @Test
    fun a_key_clicked_with_a_mouse_keeps_the_focus_on_the_code() = runComposeUiTest {
        val text = List(12) { "line $it" }.joinToString("\n")
        val state = CodeEditorState(text, initialSelection = TextRange(text.length))
        setKeyboardContent { TestTheme { Editor(state) } }
        code().requestFocus()
        waitForIdle()
        text(3).performMouseInput { click() }
        waitForIdle()
        code().assertIsFocused()
        assertEquals("$text[]", state.text, "typed at the caret, which the click did not move")
        key("tab").performMouseInput { click() }
        waitForIdle()
        code().assertIsFocused()
        assertEquals("$text[  ]", state.text, "to the next step of two spaces")
    }

    /** Tab indents the selection's lines; undo takes a change back and redo makes it again, each while it can. */
    @Test
    fun tab_indents_and_undo_and_redo_go_through_the_history() = runComposeUiTest {
        val state = CodeEditorState("a\nb")
        setContent { TestTheme { Editor(state) } }
        code().requestFocus()
        waitForIdle()
        key("undo").assertIsNotEnabled()
        key("redo").assertIsNotEnabled()
        state.selection = TextRange(0, 3)
        key("tab").performClick()
        waitForIdle()
        assertEquals("  a\n  b", state.text)
        key("undo").assertIsEnabled().performClick()
        waitForIdle()
        assertEquals("a\nb", state.text)
        key("redo").assertIsEnabled().performClick()
        waitForIdle()
        assertEquals("  a\n  b", state.text)
        key("redo").assertIsNotEnabled()
        code().assertIsFocused()
    }

    /**
     * Left and Right move the caret a character, a selection to its start or its end, and never between the two
     * halves of a character past Unicode's first plane.
     */
    @Test
    fun left_and_right_move_a_character_at_a_time() = runComposeUiTest {
        val state = CodeEditorState("a😀b", initialSelection = TextRange(1))
        setContent { TestTheme { Editor(state) } }
        code().requestFocus()
        key("right").performClick()
        waitForIdle()
        assertEquals(TextRange(3), state.selection, "past both halves of the face")
        key("left").performClick()
        waitForIdle()
        assertEquals(TextRange(1), state.selection)
        state.selection = TextRange(1, 3)
        key("left").performClick()
        waitForIdle()
        assertEquals(TextRange(1), state.selection)
        state.selection = TextRange(1, 3)
        key("right").performClick()
        waitForIdle()
        assertEquals(TextRange(3), state.selection)
    }

    /**
     * Up and Down keep the column the caret was in through a line too short for it; past the first line Up goes to
     * the text's start, and past the last Down to its end.
     */
    @Test
    fun up_and_down_keep_the_column_through_a_short_line() = runComposeUiTest {
        val state = CodeEditorState("abcdef\nab\nabcdef", initialSelection = TextRange(5))
        setContent { TestTheme { Editor(state) } }
        code().requestFocus()
        val seen = listOf("down", "down", "down", "up", "up", "up", "up").map { name ->
            key(name).performClick()
            waitForIdle()
            state.selection.end
        }
        // Down past the last line takes the caret to the end, and Up from there goes back to the column it came in.
        assertEquals(listOf(9, 15, 16, 9, 5, 0, 0), seen)
    }

    /** An arrow held goes on moving the caret until it is let go, and the click that ends the press adds none. */
    @Test
    fun an_arrow_held_goes_on_until_it_is_let_go() = runComposeUiTest {
        val state = CodeEditorState("x".repeat(100), initialSelection = TextRange(0))
        setContent { TestTheme { Editor(state) } }
        code().requestFocus()
        waitForIdle()
        val right = key("right")
        mainClock.autoAdvance = false
        right.performTouchInput { down(center) }
        advanceTimeBy(1_000)
        val held = state.selection.end
        right.performTouchInput { up() }
        advanceTimeBy(500)
        mainClock.autoAdvance = true
        waitForIdle()
        assertTrue(held >= 5, "moved $held while held")
        assertEquals(held, state.selection.end, "nothing more once let go")
    }

    /** An app's own row: only its keys, its keys of text tagged by their places. */
    @Test
    fun an_app_gives_its_own_row() = runComposeUiTest {
        val state = CodeEditorState("ab", initialSelection = TextRange(2))
        setContent { TestTheme { Editor(state, keys = listOf(CodeKey.Left, CodeKey.Text("$."))) } }
        code().requestFocus()
        waitForIdle()
        key("tab").assertDoesNotExist()
        key("left").performClick()
        text(1).performClick()
        waitForIdle()
        assertEquals("a$.b", state.text)
        assertEquals(TextRange(3), state.selection)
        assertFailsWith<IllegalArgumentException> { CodeKey.Text("") }
    }

    /** The caret's line stays above the row when the row comes and takes room from the lines. */
    @Test
    fun the_caret_stays_above_the_row_when_it_comes() = runComposeUiTest {
        val text = List(40) { "line $it" }.joinToString("\n")
        val state = CodeEditorState(text)
        setContent {
            TestTheme {
                PantrixCodeEditor(state = state, modifier = Modifier.width(300.dp).height(200.dp), tagKey = "code")
            }
        }
        waitForIdle()
        // The last line that is whole on the screen before the row comes: the editor is 200dp tall, at the top.
        val line = (0 until 40).last { bottomOf(it) <= 198.dp }
        state.selection = TextRange(state.lineStart(line))
        code().requestFocus()
        waitForIdle()
        val rowTop = key("tab").getUnclippedBoundsInRoot().top
        assertTrue(bottomOf(line) <= rowTop, "line $line ends at ${bottomOf(line)}, the row starts at $rowTop")
    }

    /**
     * Where a phone's keyboard covers the row's foot, the row is drawn on the keyboard's top edge, and no higher than
     * the room it has above it; where nothing is known of a keyboard or of the window, it stays where it is laid out.
     */
    @Test
    fun the_row_stands_on_the_keyboard_that_covers_its_foot() = runComposeUiTest {
        var keyboard by mutableStateOf(0.dp)
        lateinit var window: WindowInfo
        setContent {
            window = LocalWindowInfo.current
            Box(Modifier.fillMaxSize()) {
                Column(Modifier.align(Alignment.BottomStart)) {
                    Spacer(Modifier.height(100.dp))
                    val place = remember { RowPlace() }
                    val keyboardInsets = WindowInsets(bottom = keyboard)
                    Box(Modifier.aboveTheKeyboard(place, keyboardInsets, window).size(50.dp, 40.dp).testTag(ROW))
                }
            }
        }
        val windowFoot = with(density) { window.containerSize.height.toDp() }

        fun foot(): Dp = onNodeWithTag(ROW).getUnclippedBoundsInRoot().bottom
        assertEquals(windowFoot, foot())
        keyboard = 60.dp
        waitForIdle()
        assertEquals(windowFoot - 60.dp, foot(), "on the keyboard's top edge")
        keyboard = 300.dp
        waitForIdle()
        assertEquals(windowFoot - 100.dp, foot(), "no higher than its room")
        keyboard = 0.dp
        waitForIdle()
        assertEquals(windowFoot, foot())
        assertEquals(0, rowLift(foot = 900, room = 500, windowHeight = 0, keyboard = 300), "a window of no known size")
    }

    /**
     * In a page that scrolls, the editor has the caret shown with the row's room under it: a row at the editor's foot,
     * or on the keyboard's top edge, is not drawn over the caret's line.
     */
    @Test
    fun a_page_shows_the_caret_with_the_row_s_room_under_it() = runComposeUiTest {
        val state = CodeEditorState(TEXT, initialSelection = TextRange(0))
        setContent {
            TestTheme {
                Column(Modifier.height(400.dp).verticalScroll(rememberScrollState()).testTag(PAGE)) {
                    Spacer(Modifier.height(360.dp))
                    Editor(state)
                }
            }
        }
        code().requestFocus()
        code().performTextInput("x")
        waitForIdle()
        val room = key("tab").getUnclippedBoundsInRoot().height
        val page = onNodeWithTag(PAGE).getUnclippedBoundsInRoot()
        val line = bottomOf(0)
        assertTrue(line + room <= page.bottom, "the caret's line ends at $line, the page at ${page.bottom}")
    }

    private fun ComposeUiTest.code(): SemanticsNodeInteraction = onNodeWithTag("CodeEditor_code")

    /** One of the editor's own keys, scrolled onto the screen: the row is wider than the editor. */
    private fun ComposeUiTest.key(name: String): SemanticsNodeInteraction {
        val tag = "CodeEditor_code.IconButton_$name"
        if (onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()) onNodeWithTag(tag).performScrollTo()
        return onNodeWithTag(tag)
    }

    private fun ComposeUiTest.text(place: Int): SemanticsNodeInteraction =
        onNodeWithTag("CodeEditor_code.Button_text$place")

    /** Where the bottom of the line at [line] stands in the window, in the field that holds every line here. */
    private fun ComposeUiTest.bottomOf(line: Int): Dp {
        val layouts = mutableListOf<TextLayoutResult>()
        code().performSemanticsAction(SemanticsActions.GetTextLayoutResult) { assertTrue(it(layouts)) }
        return code().getUnclippedBoundsInRoot().top + with(density) { layouts.first().getLineBottom(line).toDp() }
    }

    private companion object {
        const val TEXT = "alpha = 1\nbeta = alpha"
        const val ROW = "row"
        const val PAGE = "page"
    }
}

@Composable
private fun Editor(
    state: CodeEditorState,
    keys: List<CodeKey> = CodeKey.DefaultRow,
    readOnly: Boolean = false
) {
    PantrixCodeEditor(
        state = state,
        modifier = Modifier.width(400.dp).height(300.dp),
        keyRow = keys,
        readOnly = readOnly,
        tagKey = "code"
    )
}
