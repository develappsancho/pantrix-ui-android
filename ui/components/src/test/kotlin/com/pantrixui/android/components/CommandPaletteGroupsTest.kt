package com.pantrixui.android.components

import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.commandpalette.CommandGroup
import com.pantrixui.android.components.overlay.commandpalette.CommandPalettePresentation
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommand
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommandPalette
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What a command palette says besides its commands: a group's count, its placeholders while it is searched and its
 * note, a row's own ends and a label in the code's type, a footer, an empty place of the app's own, and the palette
 * over the whole window with a way out beside its field.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class CommandPaletteGroupsTest {
    /** A group's count stands at its heading's end, and its note under its commands. */
    @Test
    fun a_group_has_its_count_and_its_note() = runComposeUiTest {
        setContent {
            Palette(groups = listOf(CommandGroup("Actions", note = NOTE, count = "2 matches")))
        }
        untilShown()
        onNodeWithText("2 matches", useUnmergedTree = true).assertExists()
        onNodeWithText(NOTE).assertExists()
        assertTrue(top(NOTE) > top("Rename"), "the note under the commands")
    }

    /** A group still searched has placeholders under its heading, whether or not it has commands yet. */
    @Test
    fun a_group_still_searched_has_placeholders() = runComposeUiTest {
        setContent { Palette(groups = listOf(CommandGroup("Crashes", loading = true)), commands = COMMANDS.take(1)) }
        untilShown()
        onNodeWithText("Crashes", useUnmergedTree = true).assertExists()
        onNode(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Loading"))).assertExists()
    }

    /** A row's own ends stand with it, and its label is read whether it is set in the code's type or not. */
    @Test
    fun a_row_has_its_ends() = runComposeUiTest {
        setContent { Palette() }
        untilShown()
        onNodeWithText("FUNNEL", useUnmergedTree = true).assertExists()
        onNodeWithText("POST", useUnmergedTree = true).assertExists()
        onNodeWithText("evt_42", useUnmergedTree = true).assertExists()
    }

    /** The footer stands under the list. */
    @Test
    fun the_footer_stands_under_the_list() = runComposeUiTest {
        setContent { Palette() }
        untilShown()
        assertTrue(top(FOOTER) > top("Rename"), "the footer under the rows")
    }

    /** Where nothing matches, the app's own empty place is shown, given what is typed. */
    @Test
    fun nothing_found_shows_the_apps_own_place() = runComposeUiTest {
        setContent { Palette() }
        untilShown()
        onNodeWithTag(FIELD).performTextInput("zzz")
        waitForIdle()
        onNodeWithText("Nothing for zzz").assertExists()
        onAllNodesWithText("No matches", useUnmergedTree = true).fetchSemanticsNodes().let { assertEquals(0, it.size) }
    }

    /** Over the whole window the palette has a way out beside its field, in the theme's words, which closes it. */
    @Test
    fun over_the_whole_window_it_has_a_way_out() = runComposeUiTest {
        var open by mutableStateOf(true)
        setContent {
            TestTheme(locale = PantrixLocale.Turkish) {
                PantrixCommandPalette(
                    visible = open,
                    onDismissRequest = { open = false },
                    commands = COMMANDS,
                    onRun = {},
                    presentation = CommandPalettePresentation.FullScreen,
                    tagKey = KEY
                )
            }
        }
        untilShown()
        onNode(hasText("Vazgeç")).performClick()
        waitForIdle()
        assertEquals(false, open)
    }

    /** A group says what it was given, and two that agree in all of it are one. */
    @Test
    fun a_group_is_what_it_was_given() {
        assertEquals(CommandGroup("A", note = "n"), CommandGroup("A", note = "n"))
        assertEquals(
            "CommandGroup(name=A, note=null, loading=true, count=3)",
            CommandGroup("A", loading = true, count = "3").toString()
        )
    }

    @Composable
    private fun Palette(
        groups: List<CommandGroup> = emptyList(),
        commands: List<PantrixCommand> = COMMANDS
    ) {
        TestTheme {
            PantrixCommandPalette(
                visible = true,
                onDismissRequest = {},
                commands = commands,
                onRun = {},
                query = remember { TextFieldState() },
                groups = groups,
                footer = { PantrixText(FOOTER) },
                empty = { query -> PantrixText("Nothing for $query") },
                tagKey = KEY
            )
        }
    }

    private fun ComposeUiTest.top(text: String): Float =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.top
}

private val COMMANDS = listOf(
    PantrixCommand(key = "rename", label = "Rename", group = "Actions"),
    PantrixCommand(key = "delete", label = "Delete", group = "Actions"),
    PantrixCommand(key = "checkout", label = "Checkout", group = "Funnels", trailing = { PantrixText("FUNNEL") }),
    PantrixCommand(key = "event", label = "evt_42", group = "Events", monospace = true),
    PantrixCommand(key = "orders", label = "/orders", group = "Requests", leading = { PantrixText("POST") })
)

private const val KEY = "g"
private const val FIELD = "CommandPalette_g.TextField_query"
private const val NOTE = "Viewers cannot change projects."
private const val FOOTER = "↑ ↓ to move"
