package com.pantrixui.android.components.overlay.select

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewColumn
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun SelectPreview() {
    SelectSample(dark = false)
}

@Preview
@Composable
private fun SelectDarkPreview() {
    SelectSample(dark = true)
}

/**
 * A select's field with nothing chosen, then with a choice, over its list as it is drawn under its box: an icon in
 * every row, the chosen row filled and ticked, and one row that cannot be chosen.
 */
@Composable
private fun SelectSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixSelect(
            options = FOLDERS,
            selected = null,
            onSelect = {},
            modifier = Modifier.fillMaxWidth(),
            label = "Folder",
            placeholder = "Choose a folder",
            supportingText = "You can change it later."
        )
        PreviewColumn(verticalArrangement = Arrangement.spacedBy(PantrixTheme.style(SelectStyle).gap)) {
            PantrixSelect(
                options = FOLDERS,
                selected = "pictures",
                onSelect = {},
                modifier = Modifier.fillMaxWidth(),
                label = "Folder"
            )
            // The list opens in a window of its own, which a preview does not draw: here it is drawn in its place.
            SelectList(
                spec = SelectListSpec(
                    kind = SelectKind("Select", false, false, null),
                    options = FOLDERS,
                    chosen = setOf(1),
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

/** Folders with an icon each, of which the last cannot be chosen. */
private val FOLDERS = listOf(
    SelectOption(value = "documents", label = "Documents", icon = PantrixIcons.Folder),
    SelectOption(value = "pictures", label = "Pictures", icon = PantrixIcons.Star),
    SelectOption(value = "archive", label = "Archive", icon = PantrixIcons.Inbox, enabled = false)
)
