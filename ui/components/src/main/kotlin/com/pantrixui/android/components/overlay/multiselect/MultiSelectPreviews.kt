package com.pantrixui.android.components.overlay.multiselect

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewColumn
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.overlay.select.SelectColors
import com.pantrixui.android.components.overlay.select.SelectKind
import com.pantrixui.android.components.overlay.select.SelectList
import com.pantrixui.android.components.overlay.select.SelectListSpec
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.components.overlay.select.SelectStyle
import com.pantrixui.android.components.overlay.select.orTheme
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun MultiSelectPreview() {
    MultiSelectSample(dark = false)
}

@Preview
@Composable
private fun MultiSelectDarkPreview() {
    MultiSelectSample(dark = true)
}

/**
 * A multi select's field while nothing is ticked, where it shows its placeholder, and with two options ticked, where
 * it shows their labels, over its list as it is drawn under its box: a check box, an icon and a label in every row,
 * and one that cannot be ticked.
 */
@Composable
private fun MultiSelectSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixMultiSelect(
            options = PROJECTS,
            selected = emptySet(),
            onSelectionChange = {},
            modifier = Modifier.fillMaxWidth(),
            placeholder = "All projects (3)",
            contentDescription = "Projects"
        )
        PreviewColumn(verticalArrangement = Arrangement.spacedBy(PantrixTheme.style(SelectStyle).gap)) {
            PantrixMultiSelect(
                options = PROJECTS,
                selected = setOf("compose", "swiftui"),
                onSelectionChange = {},
                modifier = Modifier.fillMaxWidth(),
                label = "Projects"
            )
            // The list opens in a window of its own, which a preview does not draw: here it is drawn in its place.
            SelectList(
                spec = SelectListSpec(
                    kind = SelectKind("MultiSelect", true, false, null),
                    options = PROJECTS,
                    chosen = setOf(0, 2),
                    style = PantrixTheme.style(SelectStyle),
                    paint = (null as SelectColors?).orTheme(),
                    tag = null,
                    tagKey = null,
                    search = null
                ),
                onPick = {}
            )
        }
    }
}

/** Three projects with a folder each, of which the last cannot be ticked. */
private val PROJECTS = listOf(
    SelectOption(value = "compose", label = "Compose", icon = PantrixIcons.Folder),
    SelectOption(value = "android", label = "Android", icon = PantrixIcons.Folder),
    SelectOption(value = "swiftui", label = "SwiftUI", icon = PantrixIcons.Folder, enabled = false)
)
