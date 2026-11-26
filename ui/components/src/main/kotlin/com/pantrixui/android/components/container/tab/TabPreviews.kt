package com.pantrixui.android.components.container.tab

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.foundation.icons.PantrixIcons

@Preview
@Composable
private fun TabsPreview() {
    TabsSample(dark = false)
}

@Preview
@Composable
private fun TabsDarkPreview() {
    TabsSample(dark = true)
}

/** A row with the line under the selected tab, the default; one with icons and a tab that is disabled; and a pill. */
@Composable
private fun TabsSample(dark: Boolean) {
    PreviewFrame(dark) {
        PantrixTabs(
            tabs = listOf(TabItem("Overview"), TabItem("Activity"), TabItem("Settings")),
            selectedIndex = 0,
            onSelect = {}
        )
        PantrixTabs(
            tabs = listOf(
                TabItem("Mail", icon = PantrixIcons.Inbox),
                TabItem("Files", icon = PantrixIcons.Folder),
                TabItem("Team", icon = PantrixIcons.Person, enabled = false)
            ),
            selectedIndex = 1,
            onSelect = {}
        )
        PantrixTabs(
            tabs = listOf(TabItem("Day"), TabItem("Week"), TabItem("Month")),
            selectedIndex = 1,
            onSelect = {},
            style = TabsStyle(indicator = TabIndicator.Pill)
        )
    }
}
