package com.pantrixui.android.components.elements.chip

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.common.PreviewRow
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun ChipPreview() {
    ChipSample(dark = false)
}

@Preview
@Composable
private fun ChipDarkPreview() {
    ChipSample(dark = true)
}

/** Actions, one with an icon and one disabled; filters that are off and on; and a value with its remove button. */
@Composable
private fun ChipSample(dark: Boolean) {
    PreviewFrame(dark) {
        val between = Arrangement.spacedBy(PantrixTheme.spacing.sm)
        PreviewRow(horizontalArrangement = between) {
            PantrixChip(label = "Share", onClick = {})
            PantrixChip(label = "Calendar", onClick = {}, leadingIcon = PantrixIcons.Calendar)
            PantrixChip(label = "Disabled", onClick = {}, enabled = false)
        }
        PreviewRow(horizontalArrangement = between) {
            PantrixChip(label = "In stock", selected = false, onSelectedChange = {})
            PantrixChip(label = "On sale", selected = true, onSelectedChange = {})
            PantrixChip(label = "Kotlin", onClick = null, onRemove = {})
        }
    }
}
