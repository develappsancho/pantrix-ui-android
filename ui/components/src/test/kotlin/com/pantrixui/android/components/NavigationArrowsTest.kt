package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.navigation.common.NavigationItem
import com.pantrixui.android.components.navigation.navigationbar.PantrixNavigationBar
import com.pantrixui.android.components.navigation.navigationrail.PantrixNavigationRail
import com.pantrixui.android.components.navigation.sidebar.PantrixSidebar
import com.pantrixui.android.components.navigation.sidebar.SidebarGroup
import com.pantrixui.android.components.navigation.sidebar.SidebarItem
import com.pantrixui.android.foundation.icons.PantrixIcons
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The arrow keys in what an app is navigated by: they take the focus from one destination to the next along the bar,
 * the rail or the sidebar, stop at its two ends, and choose nothing.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class NavigationArrowsTest {
    @Test
    fun the_left_and_the_right_arrow_walk_a_bar_and_stop_at_its_ends() = runComposeUiTest {
        val chosen = mutableListOf<String>()
        setKeyboardContent { TestTheme { Bar(onSelect = { chosen += it }) } }
        walks(BAR, Key.DirectionRight, listOf("home", "search", "inbox", "inbox"))
        walks(BAR, Key.DirectionLeft, listOf("inbox", "search", "home", "home"))
        assertEquals(emptyList(), chosen, "an arrow chose a destination")
        onNodeWithTag("$BAR.Item_search").requestFocus()
        press("$BAR.Item_search", Key.Enter)
        assertEquals(listOf("search"), chosen)
    }

    /** The arrows point where they go: read from the right, the destination after is to the left. */
    @Test
    fun right_to_left_the_left_arrow_goes_on() = runComposeUiTest {
        setKeyboardContent {
            TestTheme { CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Bar() } }
        }
        walks(BAR, Key.DirectionLeft, listOf("home", "search", "inbox", "inbox"))
        walks(BAR, Key.DirectionRight, listOf("inbox", "search", "home", "home"))
    }

    @Test
    fun the_up_and_the_down_arrow_walk_a_rail() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                Box(Modifier.height(ROOM)) {
                    PantrixNavigationRail(items = DESTINATIONS, selected = "home", onSelect = {}, tagKey = "main")
                }
            }
        }
        walks(RAIL, Key.DirectionDown, listOf("home", "search", "inbox", "inbox"))
        walks(RAIL, Key.DirectionUp, listOf("inbox", "search", "home", "home"))
    }

    @Test
    fun a_rail_s_arrows_leave_a_destination_that_cannot_be_pressed_out() = runComposeUiTest {
        val some = DESTINATIONS.map { NavigationItem(it.key, it.label, it.icon, enabled = it.key != "search") }
        setKeyboardContent {
            TestTheme {
                Box(Modifier.height(ROOM)) {
                    PantrixNavigationRail(items = some, selected = "home", onSelect = {}, tagKey = "main")
                }
            }
        }
        walks(RAIL, Key.DirectionDown, listOf("home", "inbox", "inbox"))
        walks(RAIL, Key.DirectionUp, listOf("inbox", "home", "home"))
    }

    /** With another key held an arrow is the app's: a shortcut is not a step. */
    @Test
    fun an_arrow_held_with_another_key_takes_no_step() = runComposeUiTest {
        val passed = mutableListOf<Key>()
        // What the bar leaves comes out to the app, which takes it here: Compose would move the focus by the arrow.
        val app = Modifier.onKeyEvent { event -> passed.add(event.key) }
        setKeyboardContent { TestTheme { Box(app) { Bar() } } }
        val first = onNodeWithTag("$BAR.Item_home")
        first.requestFocus()
        first.performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.DirectionRight) } }
        first.assertIsFocused()
        assertTrue(Key.DirectionRight in passed, "the bar kept the arrow")
    }

    /** The rows of every group, a section's own and what an open one holds, and the pinned rows after them all. */
    @Test
    fun a_sidebar_is_walked_from_its_first_row_to_its_last_pinned_one() = runComposeUiTest {
        val chosen = mutableListOf<String>()
        setKeyboardContent { TestTheme { Sidebar(collapsed = false, onSelect = { chosen += it }) } }
        val rows = listOf("Item_overview", "Section_quality", "Item_crashes", "Item_speed", "Item_settings")
        steps(SIDEBAR, Key.DirectionDown, rows + rows.last())
        steps(SIDEBAR, Key.DirectionUp, rows.reversed() + rows.first())
        assertEquals(emptyList(), chosen, "an arrow chose a destination")
    }

    @Test
    fun a_sidebar_s_rail_is_walked_as_its_column_is() = runComposeUiTest {
        setKeyboardContent { TestTheme { Sidebar(collapsed = true) } }
        steps(SIDEBAR, Key.DirectionDown, listOf("Item_overview", "Section_quality", "Item_settings", "Item_settings"))
    }

    /** Starts at the first of [keys] and expects [key] to go to each of the others in turn. */
    private fun ComposeUiTest.walks(
        control: String,
        key: Key,
        keys: List<String>
    ) = steps(control, key, keys.map { "Item_$it" })

    private fun ComposeUiTest.steps(
        control: String,
        key: Key,
        parts: List<String>
    ) {
        onNodeWithTag("$control.${parts.first()}").requestFocus()
        parts.zipWithNext().forEach { (from, to) ->
            press("$control.$from", key)
            onNodeWithTag("$control.$to").assertIsFocused()
        }
    }

    private fun ComposeUiTest.press(
        tag: String,
        key: Key
    ) {
        onNodeWithTag(tag).performKeyInput { pressKey(key) }
        waitForIdle()
    }
}

@Composable
private fun Bar(onSelect: (String) -> Unit = {}) {
    PantrixNavigationBar(
        items = DESTINATIONS,
        selected = "home",
        onSelect = onSelect,
        tagKey = "main"
    )
}

@Composable
private fun Sidebar(
    collapsed: Boolean,
    onSelect: (String) -> Unit = {}
) {
    Box(Modifier.height(ROOM)) {
        PantrixSidebar(
            groups = listOf(
                SidebarGroup(SidebarItem("overview", "Overview", PantrixIcons.Home)),
                SidebarGroup(
                    SidebarItem(
                        key = "quality",
                        label = "Quality",
                        icon = PantrixIcons.Success,
                        children = listOf(SidebarItem("crashes", "Crashes"), SidebarItem("speed", "Speed"))
                    )
                )
            ),
            selected = "overview",
            onSelect = onSelect,
            expanded = setOf("quality"),
            onExpandedChange = {},
            collapsed = collapsed,
            adaptive = false,
            footerItems = listOf(SidebarItem("settings", "Settings", PantrixIcons.Settings)),
            tagKey = "main"
        )
    }
}

private val DESTINATIONS = listOf(
    NavigationItem("home", "Home", PantrixIcons.Home),
    NavigationItem("search", "Search", PantrixIcons.Search),
    NavigationItem("inbox", "Inbox", PantrixIcons.Inbox)
)

private const val BAR = "NavigationBar_main"
private const val RAIL = "NavigationRail_main"
private const val SIDEBAR = "Sidebar_main"
private val ROOM = 600.dp
