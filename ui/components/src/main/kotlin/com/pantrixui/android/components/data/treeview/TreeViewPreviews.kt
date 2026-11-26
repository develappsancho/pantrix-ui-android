package com.pantrixui.android.components.data.treeview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.foundation.icons.PantrixIcons

@Preview
@Composable
private fun TreeViewPreview() {
    TreeViewSample(dark = false)
}

@Preview
@Composable
private fun TreeViewDarkPreview() {
    TreeViewSample(dark = true)
}

/** Folders and files, one file chosen, the files' sizes at their rows' ends and a guide down each open branch. */
@Composable
private fun TreeViewSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixTreeView(
            nodes = FILES,
            expanded = setOf("app", "app/src"),
            onExpandedChange = {},
            selection = TreeSelection.Single,
            selected = setOf("app/src/App.kt"),
            onSelectionChange = {},
            guides = true
        )
    }
}

/** The folders and files of a project. */
private val FILES = listOf(
    TreeNode(
        key = "app",
        label = "app",
        icon = PantrixIcons.Folder,
        children = listOf(
            TreeNode(
                key = "app/src",
                label = "src",
                icon = PantrixIcons.Folder,
                children = listOf(
                    TreeNode(key = "app/src/App.kt", label = "App.kt", trailing = "4 KB"),
                    TreeNode(key = "app/src/Theme.kt", label = "Theme.kt", trailing = "2 KB")
                )
            ),
            TreeNode(key = "app/test", label = "test", icon = PantrixIcons.Folder, hasChildren = true)
        )
    ),
    TreeNode(key = "docs", label = "docs", icon = PantrixIcons.Folder, hasChildren = true)
)
