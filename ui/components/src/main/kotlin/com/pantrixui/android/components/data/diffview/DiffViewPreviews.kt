package com.pantrixui.android.components.data.diffview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun DiffViewPreview() {
    DiffViewSample(dark = false)
}

@Preview
@Composable
private fun DiffViewDarkPreview() {
    DiffViewSample(dark = true)
}

/**
 * Two versions of a small file side by side under their names: a line written otherwise with its changed words
 * marked, one taken out across from crossed room, one put in, and the unchanged lines around them.
 */
@Composable
private fun DiffViewSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixDiffView(
            before = BEFORE,
            after = AFTER,
            layout = DiffLayout.SideBySide,
            beforeTitle = "saved.json",
            afterTitle = "edited.json"
        )
    }
}

private const val BEFORE = "{\n  \"name\": \"Ada\",\n  \"age\": 36,\n  \"city\": \"London\",\n  \"active\": true\n}"
private const val AFTER = "{\n  \"name\": \"Ada\",\n  \"age\": 37,\n  \"active\": true,\n  \"team\": \"engines\"\n}"
