package com.pantrixui.android.components.elements.icon

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.common.PreviewRow
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun IconPreview() {
    IconSample(dark = false)
}

@Preview
@Composable
private fun IconDarkPreview() {
    IconSample(dark = true)
}

/** Icons in the content colour, then one tinted in each accent role. */
@Composable
private fun IconSample(dark: Boolean) {
    PreviewFrame(dark) {
        val gap = Arrangement.spacedBy(PantrixTheme.spacing.md)
        PreviewRow(horizontalArrangement = gap) {
            ICONS.forEach { icon -> PantrixIcon(imageVector = icon, contentDescription = null) }
        }
        PreviewRow(horizontalArrangement = gap) {
            val colors = PantrixTheme.colors
            listOf(colors.primary, colors.success, colors.warning, colors.danger).forEach { role ->
                PantrixIcon(imageVector = PantrixIcons.Star, contentDescription = null, tint = role.color)
            }
        }
    }
}

/** A few of the icons the library draws with. */
private val ICONS = listOf(
    PantrixIcons.Check,
    PantrixIcons.Close,
    PantrixIcons.Search,
    PantrixIcons.Calendar,
    PantrixIcons.Info,
    PantrixIcons.Inbox,
    PantrixIcons.Folder,
    PantrixIcons.Person
)
