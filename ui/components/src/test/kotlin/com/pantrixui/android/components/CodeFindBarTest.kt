package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeeditor.CodeEditorState
import com.pantrixui.android.components.data.codeeditor.CodeSearch
import com.pantrixui.android.components.data.codeeditor.PantrixCodeEditor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * The code editor's find bar: opened by its keys or by the app, what it looks for selected as it is typed, which match
 * of how many is selected, the steps from one match to the next, replacing, and closing it again.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CodeFindBarTest {
    /**
     * Ctrl+F opens the bar with the selection as its search and says which match of how many is selected; Enter goes
     * to the next match, Shift+Enter back, and Escape closes the bar and gives the code the focus.
     */
    @Test
    fun ctrl_f_opens_the_bar_with_the_selection_and_steps_through_its_matches() = runComposeUiTest {
        val state = CodeEditorState(TEXT, initialSelection = TextRange(0, 5))
        setContent { TestTheme { Editor(state) } }
        code().requestFocus()
        code().performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.F) } }
        waitForIdle()
        assertTrue(state.find.isOpen)
        assertEquals("alpha", state.find.search.text)
        onNodeWithText("1 of 3").assertExists()
        query().assertIsFocused()
        query().performImeAction()
        waitForIdle()
        assertEquals(TextRange(17, 22), state.selection)
        onNodeWithText("2 of 3").assertExists()
        query().performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Enter) } }
        waitForIdle()
        assertEquals(TextRange(0, 5), state.selection)
        query().performKeyInput { pressKey(Key.Escape) }
        waitForIdle()
        assertFalse(state.find.isOpen)
        onNodeWithText("1 of 3").assertDoesNotExist()
        code().assertIsFocused()
    }

    /** A search typed in a bar the app opened selects its first match from the caret on, as it is typed. */
    @Test
    fun what_is_typed_in_the_bar_is_selected_from_the_caret_on() = runComposeUiTest {
        val state = CodeEditorState(TEXT, initialSelection = TextRange(3))
        setContent { TestTheme { Editor(state) } }
        state.find.open()
        waitForIdle()
        query().performTextInput("alp")
        waitForIdle()
        assertEquals(TextRange(17, 20), state.selection)
        query().performTextInput("ha")
        waitForIdle()
        assertEquals(TextRange(17, 22), state.selection)
        onNodeWithText("2 of 3").assertExists()
        // F3 from the code goes on to the next one.
        code().requestFocus()
        code().performKeyInput { pressKey(Key.F3) }
        waitForIdle()
        assertEquals(TextRange(29, 34), state.selection)
    }

    /** The replace row puts the replacement in place of the selected match, and of every match at once. */
    @Test
    fun the_replace_row_replaces_one_match_and_every_match() = runComposeUiTest {
        val state = CodeEditorState(TEXT)
        setContent { TestTheme { Editor(state) } }
        state.find.search = CodeSearch("alpha", wholeWord = true)
        state.find.replacement = "omega"
        state.find.open(replacing = true)
        waitForIdle()
        onNodeWithText("1 of 3").assertExists()
        onNodeWithText("Replace").performClick()
        waitForIdle()
        assertEquals("omega = 1", state.line(0))
        assertEquals(TextRange(17, 22), state.selection)
        onNodeWithText("Replace all").performClick()
        waitForIdle()
        assertEquals("beta = omega", state.line(1))
        assertEquals("print(omega)", state.line(2))
        onNodeWithText("No matches").assertExists()
    }

    /** A regular expression that cannot be read turns the search field red and says so. */
    @Test
    fun a_regular_expression_that_cannot_be_read_is_told() = runComposeUiTest {
        val state = CodeEditorState(TEXT)
        setContent { TestTheme { Editor(state) } }
        state.find.search = CodeSearch("print(", regex = true)
        state.find.open()
        waitForIdle()
        onNodeWithText("Invalid regular expression").assertExists()
        onNodeWithTag("CodeEditor_code.IconButton_regex").performClick()
        waitForIdle()
        onNodeWithText("Invalid regular expression").assertDoesNotExist()
        onNodeWithText("1 of 1").assertExists()
    }

    /** A read-only editor finds, and has no replace row: Ctrl+H does nothing, and the app's ask shows none. */
    @Test
    fun a_read_only_editor_finds_and_does_not_replace() = runComposeUiTest {
        val state = CodeEditorState(TEXT)
        setContent {
            TestTheme {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(400.dp).height(300.dp),
                    readOnly = true,
                    tagKey = "code"
                )
            }
        }
        code().requestFocus()
        code().performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.H) } }
        waitForIdle()
        assertFalse(state.find.isOpen)
        state.find.open(replacing = true)
        waitForIdle()
        onNodeWithText("Replace all").assertDoesNotExist()
        onNodeWithTag("CodeEditor_code.IconButton_replacing").assertDoesNotExist()
    }

    /** The search opens with the caret at its end, as a selection would bring its handles over the bar. */
    @Test
    fun the_search_opens_with_the_caret_at_its_end() = runComposeUiTest {
        val state = CodeEditorState(TEXT)
        setContent { TestTheme { Editor(state) } }
        state.find.search = CodeSearch("alpha")
        state.find.open()
        waitForIdle()
        assertEquals(TextRange(5), state.find.query.selection)
    }

    private fun ComposeUiTest.code(): SemanticsNodeInteraction = onNodeWithTag("CodeEditor_code")

    private fun ComposeUiTest.query(): SemanticsNodeInteraction = onNodeWithTag("CodeEditor_code.TextField_find")

    private companion object {
        /** "alpha" at 0, 17 and 29. */
        const val TEXT = "alpha = 1\nbeta = alpha\nprint(alpha)"
    }
}

@androidx.compose.runtime.Composable
private fun Editor(state: CodeEditorState) {
    PantrixCodeEditor(state = state, modifier = Modifier.width(400.dp).height(300.dp), tagKey = "code")
}
