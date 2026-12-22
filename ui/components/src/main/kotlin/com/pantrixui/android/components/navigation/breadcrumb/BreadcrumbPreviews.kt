package com.pantrixui.android.components.navigation.breadcrumb

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.foundation.icons.PantrixIcons

@Preview
@Composable
private fun BreadcrumbPreview() {
    BreadcrumbSample(dark = false)
}

@Preview
@Composable
private fun BreadcrumbDarkPreview() {
    BreadcrumbSample(dark = true)
}

/**
 * Three pages, the last the one on screen; a deep trail told to show three, its middle behind a button; one with
 * icons, the first page shown by its icon alone; and two pages marked by a slash.
 */
@Composable
private fun BreadcrumbSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixBreadcrumb(
            items = listOf(
                BreadcrumbItem(key = "home", label = "Home"),
                BreadcrumbItem(key = "components", label = "Components"),
                BreadcrumbItem(key = "breadcrumb", label = "Breadcrumb")
            ),
            onSelect = {}
        )
        PantrixBreadcrumb(
            items = listOf("Home", "Library", "Components", "Navigation", "Breadcrumb").map { name ->
                BreadcrumbItem(key = name.lowercase(), label = name)
            },
            onSelect = {},
            maxItems = 3
        )
        PantrixBreadcrumb(
            items = listOf(
                BreadcrumbItem(key = "files", label = "Files", icon = PantrixIcons.Folder, iconOnly = true),
                BreadcrumbItem(key = "starred", label = "Starred", icon = PantrixIcons.Star),
                BreadcrumbItem(key = "schedule", label = "Schedule", icon = PantrixIcons.Calendar)
            ),
            onSelect = {}
        )
        PantrixBreadcrumb(
            items = listOf(
                BreadcrumbItem(key = "projects", label = "Projects"),
                BreadcrumbItem(key = "new", label = "New project")
            ),
            onSelect = {},
            style = BreadcrumbStyle(separator = BreadcrumbSeparator.Slash)
        )
    }
}
