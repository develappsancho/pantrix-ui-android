package com.pantrixui.android.components.navigation.sidebar

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewBox
import com.pantrixui.android.components.common.PreviewTheme
import com.pantrixui.android.foundation.icons.PantrixIcons

@Preview
@Composable
private fun SidebarPreview() {
    SidebarSample(dark = false)
}

@Preview
@Composable
private fun SidebarDarkPreview() {
    SidebarSample(dark = true)
}

/**
 * A sidebar as an app draws it: three destinations, then under a group's name an open section with the current
 * destination inside it and one that cannot be pressed.
 */
@Composable
private fun SidebarSample(dark: Boolean) {
    PreviewTheme(dark) {
        PreviewBox(Modifier.height(SIDEBAR_HEIGHT)) {
            PantrixSidebar(
                groups = GROUPS,
                selected = "crashes",
                onSelect = {},
                expanded = setOf("quality"),
                onExpandedChange = {},
                adaptive = false
            )
        }
    }
}

/** Tall enough for every row of the sidebar. */
private val SIDEBAR_HEIGHT = 420.dp

/** What an app is above the line, and under it a section of what it measures. */
private val GROUPS = listOf(
    SidebarGroup(
        SidebarItem("overview", "Overview", PantrixIcons.Star),
        SidebarItem("projects", "Projects", PantrixIcons.Folder),
        SidebarItem("inbox", "Inbox", PantrixIcons.Inbox)
    ),
    SidebarGroup(
        listOf(
            SidebarItem(
                key = "quality",
                label = "Quality",
                icon = PantrixIcons.Search,
                children = listOf(
                    SidebarItem("crashes", "Crashes", detail = "87 open"),
                    SidebarItem("archive", "Archive", enabled = false)
                )
            )
        ),
        title = "Monitoring"
    )
)
