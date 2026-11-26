package com.pantrixui.android.components.data.pagination

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun PageSizePreview() {
    PageSizeSample(dark = false)
}

@Preview
@Composable
private fun PageSizeDarkPreview() {
    PageSizeSample(dark = true)
}

/** A choice of twenty-five rows of the sizes a row has by itself, and one that cannot be used. */
@Composable
private fun PageSizeSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixPageSize(pageSize = 25, onPageSizeChange = {})
        PantrixPageSize(pageSize = 10, onPageSizeChange = {}, enabled = false)
    }
}
