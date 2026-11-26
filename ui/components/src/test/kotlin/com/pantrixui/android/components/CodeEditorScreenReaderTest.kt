package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeblock.CodeMark
import com.pantrixui.android.components.data.codeblock.CodeTone
import com.pantrixui.android.components.data.codeeditor.CodeEditorState
import com.pantrixui.android.components.data.codeeditor.CodeRangeMark
import com.pantrixui.android.components.data.codeeditor.CodeSearch
import com.pantrixui.android.components.data.codeeditor.PantrixCodeEditor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * What a screen reader is told of a code editor: its name; a line outside the window, which it can press; the message
 * of a mark and the find bar's count, said as they change; and not the line numbers.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CodeEditorScreenReaderTest {
    /** The editor is called what its call says, or "Code editor", read-only or not. */
    @Test
    fun the_editor_is_named() = runComposeUiTest {
        var readOnly by mutableStateOf(false)
        var name by mutableStateOf<String?>(null)
        val state = CodeEditorState(TEXT)
        setContent {
            TestTheme {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(400.dp).height(200.dp),
                    readOnly = readOnly,
                    contentDescription = name,
                    tagKey = "code"
                )
            }
        }
        code().assertContentDescriptionEquals("Code editor")
        // The name is merged into the field from inside it, as a field's label is: on the field's own node it would
        // take a screen reader's steps by the line on Android.
        onNodeWithTag("CodeEditor_code", useUnmergedTree = true)
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.ContentDescription))
        name = "Settings"
        waitForIdle()
        code().assertContentDescriptionEquals("Settings")
        readOnly = true
        waitForIdle()
        code().assertContentDescriptionEquals("Settings")
    }

    /** The numbers before the lines are not read: the screen reader is told the lines themselves. */
    @Test
    fun the_line_numbers_are_not_read() = runComposeUiTest {
        setContent { TestTheme { Editor(CodeEditorState(TEXT)) } }
        onAllNodes(hasText("1\n2\n3")).assertCountEquals(0)
        onAllNodesWithText("alpha = 1", substring = true).assertCountEquals(1)
    }

    /**
     * A line outside the window, on the screen after a scroll, is read as one; a screen reader's press on it puts the
     * caret at its start and gives the code the focus.
     */
    @Test
    fun a_line_outside_the_window_is_read_and_pressed() = runComposeUiTest {
        val state = CodeEditorState(List(3_000) { "line $it" }.joinToString("\n"))
        setContent { TestTheme { Editor(state) } }
        onNodeWithTag("CodeEditor_code.Lines_window").performScrollToIndex(5)
        waitForIdle()
        val drawn = onAllNodes(DRAWN_LINE).onFirst()
        val tag = drawn.fetchSemanticsNode().config[SemanticsProperties.TestTag]
        val line = tag.substringAfter("Line_").toInt() - 1
        drawn.assertTextEquals("line $line")
        drawn.performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        assertEquals(TextRange(state.lineStart(line)), state.selection)
        code().assertIsFocused()
    }

    /** The message of the mark the caret is in is said as it comes, and so is the find bar's count as it steps. */
    @Test
    fun a_marks_message_and_the_count_of_matches_are_said_as_they_change() = runComposeUiTest {
        val state = CodeEditorState(TEXT, initialSelection = TextRange(2))
        setContent {
            TestTheme {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(400.dp).height(200.dp),
                    lineMarks = mapOf(0 to CodeMark(CodeTone.Warning, message = "Unused")),
                    tagKey = "code"
                )
            }
        }
        code().requestFocus()
        waitForIdle()
        onNodeWithTag("CodeEditor_code.Note_1").assert(SAID)
        state.find.search = CodeSearch("alpha")
        state.find.open()
        waitForIdle()
        // From the caret, in the first "alpha", the search selects the second.
        onNodeWithText("2 of 2").assert(SAID)
    }

    /**
     * A mark's description is the state of a line outside the window, read with its words, and the field's while the
     * caret is in the mark, changing as the caret comes to it and leaves it.
     */
    @Test
    fun a_mark_s_description_is_read_with_its_line_and_where_the_caret_is() = runComposeUiTest {
        val state = CodeEditorState(List(3_000) { "line $it" }.joinToString("\n"))
        val changed = CodeMark(CodeTone.Warning, gutter = "~", description = "Changed")
        setContent {
            TestTheme {
                PantrixCodeEditor(
                    state = state,
                    modifier = Modifier.width(400.dp).height(200.dp),
                    lineMarks = (0 until 3_000).associateWith { changed },
                    rangeMarks = listOf(CodeRangeMark(0, 4, CodeMark(CodeTone.Info, description = "Renamed"))),
                    tagKey = "code"
                )
            }
        }
        code().assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Renamed"))
        state.selection = TextRange(state.lineStart(1))
        waitForIdle()
        code().assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Changed"))
        onNodeWithTag("CodeEditor_code.Lines_window").performScrollToIndex(5)
        waitForIdle()
        onAllNodes(DRAWN_LINE).onFirst()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Changed"))
    }

    private fun ComposeUiTest.code(): SemanticsNodeInteraction = onNodeWithTag("CodeEditor_code")

    private companion object {
        /** "alpha" at 0 and 17. */
        const val TEXT = "alpha = 1\nbeta = alpha\ngamma"

        val DRAWN_LINE = SemanticsMatcher("a line outside the window") {
            it.config.getOrNull(SemanticsProperties.TestTag)?.startsWith("CodeEditor_code.Line_") == true
        }

        val SAID = SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite)
    }
}

@androidx.compose.runtime.Composable
private fun Editor(state: CodeEditorState) {
    PantrixCodeEditor(state = state, modifier = Modifier.width(400.dp).height(200.dp), tagKey = "code")
}
