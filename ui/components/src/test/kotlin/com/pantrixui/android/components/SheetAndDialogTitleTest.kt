package com.pantrixui.android.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.dialog.PantrixDialog
import com.pantrixui.android.components.overlay.sheet.PantrixSheet
import com.pantrixui.android.components.overlay.sheet.SheetEdge
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A sheet and a dialog with no title, a title that is null or blank, keep no line for one: what they hold starts where
 * the title would have, and a screen reader finds no heading and is told no name.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SheetAndDialogTitleTest {
    /**
     * A sheet a drag can move, with no title: its content starts under the handle, the handle's 10 + 4 + 10 on Android
     * and the body's 8 under it.
     */
    @Test
    fun a_sheet_with_no_title_starts_its_content_under_the_handle() = runComposeUiTest {
        var title by mutableStateOf<String?>(null)
        show { Sheet(title = title) }
        listOf<String?>(null, "  ").forEach { given ->
            title = given
            waitForIdle()
            assertEquals(32.dp, content().top - sheet().top, "with the title \"$given\"")
            noTitle()
        }
    }

    /** With a title, the title's line stands between the handle and the content. */
    @Test
    fun a_sheet_with_a_title_keeps_its_line() = runComposeUiTest {
        show { Sheet(title = "Sort by") }
        assertTrue(content().top - sheet().top > 32.dp + 20.dp, "the title's line over the content")
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)).assertCountEquals(1)
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Sort by")).assertExists()
    }

    /** A sheet no drag moves has no handle: with no title, its content starts at the sheet's padding from its top. */
    @Test
    fun a_sheet_with_no_handle_and_no_title_starts_at_its_padding() = runComposeUiTest {
        var padding = 0.dp
        show {
            padding = PantrixTheme.spacing.lg
            Sheet(title = null, dismissible = false)
        }
        assertEquals(padding, content().top - sheet().top)
    }

    /** A side sheet with no title keeps its close button, alone at the end of its top line. */
    @Test
    fun a_side_sheet_with_no_title_keeps_its_close_button() = runComposeUiTest {
        show { Sheet(title = null, edge = SheetEdge.End) }
        val close = onNodeWithTag("SheetClose_$KEY", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue(close.top < content().top, "over the content: $close")
        assertTrue(close.right > sheet().right - 48.dp, "at the end: $close")
        noTitle()
    }

    /** A dialog with no title starts with what it holds, at its padding from the top; its actions stay. */
    @Test
    fun a_dialog_with_no_title_starts_with_what_it_holds() = runComposeUiTest {
        var padding = 0.dp
        var title by mutableStateOf<String?>(null)
        show {
            padding = PantrixTheme.spacing.xl
            PantrixDialog(
                visible = true,
                onDismissRequest = {},
                title = title,
                actions = { PantrixButton(text = "OK", onClick = {}, tagKey = "ok") },
                tagKey = KEY
            ) {
                PantrixText(text = "What it holds", tagKey = "first")
            }
        }
        listOf<String?>(null, "").forEach { given ->
            title = given
            waitForIdle()
            assertEquals(padding, content().top - dialog().top, "with the title \"$given\"")
            onNodeWithTag("Button_ok").assertExists()
            noTitle()
        }
    }

    /**
     * A dialog of a control's own, with no actions, keeps no line for them: what it holds ends at its padding. Its name
     * is told to a screen reader with no title on show.
     */
    @Test
    fun a_dialog_with_no_actions_ends_with_what_it_holds() = runComposeUiTest {
        show {
            PantrixDialog(
                visible = true,
                onDismissRequest = {},
                title = null,
                actions = null,
                modifier = Modifier,
                message = null,
                icon = null,
                dismissible = true,
                style = null,
                colors = null,
                tagKey = KEY,
                padding = 8.dp,
                paneTitle = "Start date"
            ) {
                PantrixText(text = "What it holds", tagKey = "first")
            }
        }
        assertEquals(8.dp, content().top - dialog().top)
        assertEquals(8.dp, dialog().bottom - content().bottom)
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Start date")).assertExists()
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)).assertCountEquals(0)
    }

    /** A sheet of a control's own is told to a screen reader by its name, with no title on show. */
    @Test
    fun a_sheet_named_with_no_title_on_show() = runComposeUiTest {
        show {
            PantrixSheet(visible = true, onDismissRequest = {}, title = null, tagKey = KEY, paneTitle = "End date") {
                PantrixText(text = "What it holds", tagKey = "first")
            }
        }
        assertEquals(32.dp, content().top - sheet().top)
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "End date")).assertExists()
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)).assertCountEquals(0)
    }

    @Composable
    private fun Sheet(
        title: String?,
        dismissible: Boolean = true,
        edge: SheetEdge = SheetEdge.Bottom
    ) {
        PantrixSheet(
            visible = true,
            onDismissRequest = {},
            title = title,
            edge = edge,
            dismissible = dismissible,
            tagKey = KEY
        ) {
            PantrixText(text = "What it holds", tagKey = "first")
        }
    }

    private fun ComposeUiTest.show(content: @Composable () -> Unit) {
        setContent { TestTheme { content() } }
        untilShown()
        waitForIdle()
    }

    private fun ComposeUiTest.sheet(): DpRect = onNodeWithTag("Sheet_$KEY").getUnclippedBoundsInRoot()

    private fun ComposeUiTest.dialog(): DpRect = onNodeWithTag("Dialog_$KEY").getUnclippedBoundsInRoot()

    private fun ComposeUiTest.content(): DpRect =
        onNodeWithTag("Text_first", useUnmergedTree = true).getUnclippedBoundsInRoot()

    private fun ComposeUiTest.noTitle() {
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)).assertCountEquals(0)
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle)).assertCountEquals(0)
    }
}

private const val KEY = "plain"
