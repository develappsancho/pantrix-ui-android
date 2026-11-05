package com.pantrixui.android.components.elements.filedrop

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame

@Preview
@Composable
private fun FileDropPreview() {
    FileDropSample(dark = false)
}

@Preview
@Composable
private fun FileDropDarkPreview() {
    FileDropSample(dark = true)
}

/**
 * A drop zone as it waits, in the theme's words, with what it takes under it; and showing a refusal, its edge and its
 * reason in the danger colour.
 */
@Composable
private fun FileDropSample(dark: Boolean) {
    PreviewFrame(dark) {
        PantrixFileDrop(onFiles = {}, supportingText = "PDF or a picture, up to 10 MB", picker = { _, _ -> })
        PantrixFileDrop(
            onFiles = {},
            supportingText = "This kind is not taken: notes.txt",
            error = true,
            picker = { _, _ -> }
        )
    }
}
