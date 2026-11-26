package com.pantrixui.android.components.chart.treemap

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun TreemapPreview() {
    TreemapSample(dark = false)
}

@Preview
@Composable
private fun TreemapDarkPreview() {
    TreemapSample(dark = true)
}

/** Seven tiles by themselves, each in its own colour with its name and its value written in it. */
@Composable
private fun TreemapSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixTreemap(items = FOLDERS, modifier = Modifier.height(200.dp))
    }
}

/** What a disk holds, by its folders. */
private val FOLDERS = listOf(
    TreemapItem("photos", "Photos", value = 148),
    TreemapItem("video", "Video", value = 96),
    TreemapItem("apps", "Apps", value = 64),
    TreemapItem("music", "Music", value = 41),
    TreemapItem("docs", "Documents", value = 27),
    TreemapItem("mail", "Mail", value = 14),
    TreemapItem("other", "Other", value = 9)
)
