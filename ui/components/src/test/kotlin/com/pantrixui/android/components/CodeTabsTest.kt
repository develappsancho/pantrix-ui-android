package com.pantrixui.android.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.pantrixui.android.components.data.codeblock.PantrixCodeBlock
import com.pantrixui.android.components.data.codeeditor.CodeEditorState
import com.pantrixui.android.components.data.codeeditor.PantrixCodeEditor
import com.pantrixui.android.components.data.common.CopiesTabs
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.runBlocking
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Code indented with tabs, which Android's text lays out at stops of twenty pixels: a tab is as wide as four spaces,
 * takes one place in the text, and is copied as the tab it is.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "xxhdpi")
class CodeTabsTest {
    @Test
    fun a_tab_in_a_block_of_code_is_four_spaces_wide() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false) {
                PantrixCodeBlock(code = "\t\tx\n        x\na\tx", modifier = Modifier.width(300.dp), tagKey = "code")
            }
        }
        val tabbed = lineWith("x", at = 1).textLayout()
        val spaced = lineWith("x", at = 2).textLayout()
        val inside = lineWith("x", at = 3).textLayout()
        assertEquals(3, tabbed.layoutInput.text.length, "two places")
        assertEquals(spaced.getHorizontalPosition(8, true), tabbed.getHorizontalPosition(2, true), 1f)
        assertEquals(spaced.getHorizontalPosition(4, true), tabbed.getHorizontalPosition(1, true), 1f)
        assertEquals(spaced.getHorizontalPosition(5, true), inside.getHorizontalPosition(2, true), 1f)
    }

    @Test
    fun a_tab_in_the_editor_is_four_spaces_wide_and_stays_in_the_text() = runComposeUiTest {
        val state = CodeEditorState("\t\tx\n        x")
        setContent {
            PantrixTheme(darkTheme = false) {
                PantrixCodeEditor(state = state, modifier = Modifier.width(300.dp).height(200.dp), tagKey = "code")
            }
        }
        val layout = onNodeWithTag("CodeEditor_code").textLayout()
        val second = "\t\tx\n".length
        val spaces = layout.getHorizontalPosition(second + 8, true) - layout.getHorizontalPosition(second, true)
        assertTrue(spaces > 50f, "eight spaces are $spaces wide")
        assertEquals(spaces, layout.getHorizontalPosition(2, true) - layout.getHorizontalPosition(0, true), 1f)
        assertEquals(spaces / 2, layout.getHorizontalPosition(1, true) - layout.getHorizontalPosition(0, true), 1f)
        assertEquals(state.text, "\t\tx\n        x")
    }

    @Test
    fun a_tab_is_copied_as_a_tab() = runComposeUiTest {
        lateinit var clipboard: Clipboard
        lateinit var drawn: String
        setContent {
            PantrixTheme(darkTheme = false) {
                PantrixCodeBlock(code = "\tx", modifier = Modifier.width(300.dp), tagKey = "code")
                CopiesTabs { clipboard = LocalClipboard.current }
            }
        }
        // What a selection hands to the clipboard is the text as it is laid out.
        drawn = lineWith("x", at = 1).textLayout().layoutInput.text.text
        runOnIdle { runBlocking { clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("code", drawn))) } }
        val system = ApplicationProvider.getApplicationContext<Context>()
            .getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        assertEquals(system.primaryClip?.getItemAt(0)?.text.toString(), "\tx")
    }

    private fun androidx.compose.ui.test.ComposeUiTest.lineWith(
        text: String,
        at: Int
    ): SemanticsNodeInteraction = onNode(
        hasText(text, substring = true) and hasAnyAncestor(hasTestTag("CodeBlock_code.Line_$at")),
        useUnmergedTree = true
    )

    private fun SemanticsNodeInteraction.textLayout(): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        performSemanticsAction(SemanticsActions.GetTextLayoutResult) { assertTrue(it(results)) }
        return results.single()
    }
}
