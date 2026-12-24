package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.common.OverlayPresentation
import com.pantrixui.android.components.overlay.select.PantrixSelect
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A select's box with its choice's mark and a note after it, its options' notes and marks, what its list says where it
 * has no rows, its rows still being read, and the title of its list in a sheet.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class SelectStatesTest {
    /** The box shows the chosen option's mark before it and the call's note after it. */
    @Test
    fun the_box_shows_the_choice_with_its_mark_and_a_note() = runComposeUiTest {
        setContent { TestTheme { OnThePage { RoleSelect(selected = "admin") } } }
        val mark = boundsOfText("A")
        val choice = boundsOfText("Admin")
        val note = boundsOfText("Full access")
        assertTrue(mark.right <= choice.left, "the mark before the choice")
        assertTrue(choice.right <= note.left, "the note after the choice")
    }

    /** An option's note stands under its label, and its own mark before it. */
    @Test
    fun an_option_has_its_note_and_its_mark() = runComposeUiTest {
        setContent { TestTheme { OnThePage { RoleSelect(selected = null) } } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        val label = boundsOfText("Viewer")
        assertTrue(boundsOfText("Reads everything").top >= label.bottom, "the note under the label")
        assertTrue(boundsOfText("V").right <= label.left, "the mark before the label")
    }

    /** Where a search leaves no row, the call's words for it are shown, given what was typed. */
    @Test
    fun an_empty_search_says_the_calls_words() = runComposeUiTest {
        setContent { TestTheme { OnThePage { RoleSelect(selected = null, searchable = true) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag("SelectSearch_role").performTextInput("cart")
        waitForIdle()
        onNodeWithText("Nothing matches cart").assertExists()
    }

    /** Options still being read stand as placeholders after those there are, heard as loading. */
    @Test
    fun options_still_being_read_are_placeholders() = runComposeUiTest {
        setContent { TestTheme { OnThePage { RoleSelect(selected = null, loading = true) } } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Loading"))).assertExists()
        onNodeWithText("Viewer", useUnmergedTree = true).assertExists()
    }

    /** Shown as a sheet, the list is titled by its own title, and not by the field's label. */
    @Test
    fun a_sheet_has_its_own_title() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage { RoleSelect(selected = null, presentation = OverlayPresentation.Sheet) }
            }
        }
        onNodeWithTag(SELECT).performClick()
        untilShown()
        onNodeWithText(SHEET_TITLE, useUnmergedTree = true).assertExists()
    }

    /** An option's note and mark are part of what it is. */
    @Test
    fun an_option_is_what_it_was_given() {
        assertEquals(SelectOption(1, "One", supportingText = "n"), SelectOption(1, "One", supportingText = "n"))
        assertEquals(false, SelectOption(1, "One") == SelectOption(1, "One", supportingText = "n"))
    }

    private fun ComposeUiTest.boundsOfText(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
}

@Composable
private fun RoleSelect(
    selected: String?,
    searchable: Boolean = false,
    loading: Boolean = false,
    presentation: OverlayPresentation = OverlayPresentation.Popover
) {
    PantrixSelect(
        options = ROLES,
        selected = selected,
        onSelect = {},
        label = "Role",
        searchable = searchable,
        presentation = presentation,
        trailing = { PantrixText("Full access") },
        empty = { query -> PantrixText("Nothing matches $query") },
        loading = loading,
        sheetTitle = SHEET_TITLE,
        tagKey = "role"
    )
}

@Composable
private fun OnThePage(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) { Box(Modifier.offset(40.dp, 40.dp)) { content() } }
}

private const val SELECT = "Select_role"
private const val SHEET_TITLE = "Pick a role"

private val ROLES = listOf(
    SelectOption("admin", "Admin", supportingText = "Changes everything", leading = { PantrixText("A") }),
    SelectOption("viewer", "Viewer", supportingText = "Reads everything", leading = { PantrixText("V") })
)
