package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.multiselect.PantrixMultiSelect
import com.pantrixui.android.components.overlay.select.PantrixSelect
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A select's options listed in groups, each run of one group under its name and how many of it the list shows, and a
 * note the caller puts under the options.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class SelectGroupsTest {
    /**
     * Each group's head stands over its first option, with its count, and reads as a heading; the options of a group
     * follow it, and a search counts what it has left.
     */
    @Test
    fun each_group_stands_under_its_head_with_its_count() = runComposeUiTest {
        setContent { TestTheme { OnThePage { EventSelect(searchable = true) } } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        val custom = boundsOfText(CUSTOM)
        val screens = boundsOfText(SCREENS)
        assertTrue(custom.bottom <= boundsOfText("checkout_started").top, "the custom events' head over them")
        assertTrue(boundsOfText("payment_failed").bottom <= screens.top, "the screens' head after the custom events")
        assertTrue(screens.bottom <= boundsOfText("Home").top, "the screens' head over them")
        onNode(hasText(CUSTOM) and isHeading).assertExists()
        onNode(hasText(SCREENS) and isHeading).assertExists()
        assertEquals(listOf(CUSTOM, "3"), textsOf(CUSTOM))
        assertEquals(listOf(SCREENS, "2"), textsOf(SCREENS))

        // Two of the custom events end in "ed", and no screen does: the screens' head goes with them.
        onNodeWithTag(SEARCH).performTextInput("ed")
        waitForIdle()
        assertEquals(listOf(CUSTOM, "2"), textsOf(CUSTOM))
        onAllNodesWithText(SCREENS, useUnmergedTree = true).assertCountEquals(0)
    }

    /** A group whose options a search has all taken away has no head left. */
    @Test
    fun a_group_with_no_option_left_has_no_head() = runComposeUiTest {
        setContent { TestTheme { OnThePage { EventSelect(searchable = true) } } }
        onNodeWithTag(SELECT).performClick()
        onNodeWithTag(SEARCH).performTextInput("Home")
        waitForIdle()
        onAllNodesWithText(CUSTOM, useUnmergedTree = true).assertCountEquals(0)
        assertEquals(listOf(SCREENS, "1"), textsOf(SCREENS))
    }

    /** A multi select lists its options in their groups as well. */
    @Test
    fun a_multi_select_lists_its_groups_too() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    PantrixMultiSelect(
                        options = EVENTS,
                        selected = setOf("home"),
                        onSelectionChange = {},
                        label = "Events",
                        tagKey = "events"
                    )
                }
            }
        }
        onNodeWithTag("MultiSelect_events").performClick()
        waitForIdle()
        assertEquals(listOf(CUSTOM, "3"), textsOf(CUSTOM))
        assertEquals(listOf(SCREENS, "2"), textsOf(SCREENS))
    }

    /**
     * The note stands under the options, whatever the search leaves, in the list's quiet colour; a search that leaves
     * nothing keeps it.
     */
    @Test
    fun the_footer_stands_under_the_options_in_the_quiet_colour() = runComposeUiTest {
        var ink = Color.Unspecified
        var quiet = Color.Unspecified
        setContent {
            TestTheme {
                quiet = PantrixTheme.colors.textSecondary
                OnThePage {
                    EventSelect(searchable = true) {
                        ink = LocalPantrixContentColor.current
                        PantrixText(NOTE)
                    }
                }
            }
        }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        assertTrue(boundsOfText("Settings").bottom <= boundsOfText(NOTE).top, "the note under the options")
        assertEquals(quiet, ink)
        onNodeWithTag(SEARCH).performTextInput("nothing like it")
        waitForIdle()
        onNodeWithText(NOTE, useUnmergedTree = true).assertExists()
    }

    /** A head is no option: the options keep their tags and their places, and one in a group is chosen as before. */
    @Test
    fun a_head_is_no_option_and_an_option_in_a_group_is_chosen() = runComposeUiTest {
        val chosen = mutableListOf<String>()
        setContent { TestTheme { OnThePage { EventSelect(searchable = false, onSelect = { chosen += it }) } } }
        onNodeWithTag(SELECT).performClick()
        waitForIdle()
        onNode(hasText(SCREENS) and isHeading).assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Role))
        onNodeWithTag("$SELECT.SelectOption_home").performClick()
        waitForIdle()
        assertEquals(listOf("home"), chosen)
    }

    private fun ComposeUiTest.boundsOfText(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    /** The words of the heading that holds [name]: its name and its count. */
    private fun ComposeUiTest.textsOf(name: String): List<String> = onNode(hasText(name) and isHeading)
        .fetchSemanticsNode()
        .config[SemanticsProperties.Text]
        .map { it.text }

    private val isHeading = SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)
}

/** The select under test: three custom events and two screens, with a note under them where one is given. */
@Composable
private fun EventSelect(
    searchable: Boolean,
    onSelect: (String) -> Unit = {},
    footer: (@Composable () -> Unit)? = null
) {
    PantrixSelect(
        options = EVENTS,
        selected = null,
        onSelect = onSelect,
        label = "Event",
        searchable = searchable,
        footer = footer,
        tagKey = "event"
    )
}

@Composable
private fun OnThePage(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) { Box(Modifier.offset(200.dp, 40.dp)) { content() } }
}

private const val CUSTOM = "CUSTOM EVENTS"
private const val SCREENS = "SCREENS"
private const val NOTE = "Events from the last 30 days"
private const val SELECT = "Select_event"
private const val SEARCH = "SelectSearch_event"

private val EVENTS = listOf(
    SelectOption("app_open", "app_open", group = CUSTOM, tagKey = "app_open"),
    SelectOption("checkout_started", "checkout_started", group = CUSTOM, tagKey = "checkout"),
    SelectOption("payment_failed", "payment_failed", group = CUSTOM, tagKey = "payment"),
    SelectOption("home", "Home", group = SCREENS, tagKey = "home"),
    SelectOption("settings", "Settings", group = SCREENS, tagKey = "settings")
)
