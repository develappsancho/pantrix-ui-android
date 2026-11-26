package com.pantrixui.android.components.data.pagination

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun PaginationPreview() {
    PaginationSample(dark = false)
}

@Preview
@Composable
private fun PaginationDarkPreview() {
    PaginationSample(dark = true)
}

/**
 * Twenty pages on the fifth, by numbers where the frame has the room and as previous, the page's place and next where
 * it has not; three pages on the second; and a row that cannot be pressed.
 */
@Composable
private fun PaginationSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixPagination(page = 5, pageCount = 20, onPageChange = {})
        PantrixPagination(page = 2, pageCount = 3, onPageChange = {})
        PantrixPagination(page = 2, pageCount = 3, onPageChange = {}, enabled = false)
    }
}
