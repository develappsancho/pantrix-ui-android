package com.pantrixui.android.components.elements.filedrop

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame

@Preview
@Composable
private fun FileItemPreview() {
    FileItemSample(dark = false)
}

@Preview
@Composable
private fun FileItemDarkPreview() {
    FileItemSample(dark = true)
}

/** A file on its way, one sent and one that failed, each with its size. */
@Composable
private fun FileItemSample(dark: Boolean) {
    PreviewFrame(dark) {
        PantrixFileItem(name = "report-2026.pdf", size = 482_000L, progress = 0.4f, onRemove = {})
        PantrixFileItem(name = "photo.jpg", size = 1_250_000L, onRemove = {})
        PantrixFileItem(name = "notes.txt", size = 2_048L, error = "Could not be sent", onRemove = {})
    }
}
