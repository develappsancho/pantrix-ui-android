package com.pantrixui.android.components.data.listitem

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewColumn
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.elements.avatar.PantrixAvatar
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.foundation.icons.PantrixIcons

@Preview
@Composable
private fun ListItemPreview() {
    ListItemSample(dark = false)
}

@Preview
@Composable
private fun ListItemDarkPreview() {
    ListItemSample(dark = true)
}

/**
 * Rows of a list: an inbox's, led by an avatar with the time at the end of its title's line, the second one chosen,
 * parted by lines from where their text starts; then a setting that leads on, led by an icon, with a value and a
 * chevron at its end, and one that is a switch as a whole.
 */
@Composable
private fun ListItemSample(dark: Boolean) {
    PreviewFrame(dark) {
        PreviewColumn {
            listOf("Ada Lovelace" to "AL", "Mert Kaya" to "MK").forEachIndexed { index, (name, initials) ->
                PantrixListItem(
                    headline = name,
                    supportingText = if (index == 0) "The agenda of Monday's meeting" else "The design files are ready",
                    trailingText = if (index == 0) "12:40" else "11:05",
                    leading = { PantrixAvatar(contentDescription = null, initials = initials) },
                    selected = index == 1,
                    onClick = {},
                    divider = ListItemDivider.Inset
                )
            }
            PantrixListItem(
                headline = "Downloads",
                trailingText = "Wi-Fi only",
                leading = { PantrixIcon(PantrixIcons.Download, contentDescription = null) },
                chevron = true,
                onClick = {}
            )
            PantrixListItem(headline = "Dark mode", checked = true, onCheckedChange = {})
        }
    }
}
