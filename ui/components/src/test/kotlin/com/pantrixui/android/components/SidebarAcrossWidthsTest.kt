package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.scaffold.PantrixScaffold
import com.pantrixui.android.components.container.scaffold.ScaffoldNavigationPlacement
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.navigation.sidebar.PantrixSidebar
import com.pantrixui.android.components.navigation.sidebar.SidebarGroup
import com.pantrixui.android.components.navigation.sidebar.SidebarItem
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.testing.PantrixTestTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A sidebar that a scaffold moves away and back as its window narrows and widens: once it is back, a press on a row
 * still marks the row, as the reader expects of a window they only resized.
 */
@RunWith(RobolectricTestRunner::class)
class SidebarAcrossWidthsTest {
    /**
     * Given the scaffold's insets, the sidebar is composed again at every measure of the scaffold. Narrowed past the
     * start edge's width and widened again, it still marks the destination it opens: what its width box draws is
     * what it was last told, not what it was told when it came back.
     */
    @Test
    fun a_sidebar_moved_away_and_back_marks_what_it_opens() = runComposeUiTest {
        var width by mutableStateOf(1440)
        var selected by mutableStateOf("overview")
        setContent {
            // Read here, above the scaffold, and handed down as a value, as an app's shell hands its screen down.
            val shown = selected
            PantrixTestTheme(window = PantrixWindow(DpSize(width.dp, 900.dp))) {
                PantrixScaffold(
                    modifier = Modifier.size(PantrixTheme.window.size),
                    navigation = { placement, insets ->
                        Navigation(placement, shown, onSelect = { selected = it }, insets = insets)
                    }
                ) {}
            }
        }
        listOf(1100, 900, 700, 390, 700, 900, 1100, 1440).forEach {
            width = it
            waitForIdle()
        }

        onNodeWithTag("Sidebar_main.Item_projects").performClick()
        waitForIdle()

        assertEquals("projects", selected)
        onNodeWithTag("Sidebar_main.Item_projects").assertIsSelected()
        onNodeWithTag("Sidebar_main.Item_overview").assertIsNotSelected()
    }
}

/** The app's destinations where the scaffold puts them: a sidebar at the start edge, a bar of its own elsewhere. */
@Composable
private fun Navigation(
    placement: ScaffoldNavigationPlacement,
    selected: String,
    onSelect: (String) -> Unit,
    insets: PaddingValues
) {
    if (placement == ScaffoldNavigationPlacement.Start) {
        var expanded by rememberSaveable(selected) { mutableStateOf(setOf("quality")) }
        PantrixSidebar(
            groups = listOf(SidebarGroup(listOf(OVERVIEW, PROJECTS)), SidebarGroup(listOf(QUALITY))),
            selected = selected,
            onSelect = onSelect,
            expanded = expanded,
            onExpandedChange = { expanded = it },
            header = { PantrixText(text = if (collapsed) "P" else "Pantrix") },
            footerItems = listOf(SidebarItem("settings", "Settings", PantrixIcons.Settings)),
            insets = insets,
            tagKey = "main"
        )
    } else {
        Box(Modifier.size(56.dp))
    }
}

private val OVERVIEW = SidebarItem("overview", "Overview", PantrixIcons.Star)
private val PROJECTS = SidebarItem("projects", "Projects", PantrixIcons.Folder)
private val QUALITY = SidebarItem(
    key = "quality",
    label = "Quality",
    icon = PantrixIcons.Search,
    children = listOf(SidebarItem("crashes", "Crashes"), SidebarItem("networks", "Networks"))
)
