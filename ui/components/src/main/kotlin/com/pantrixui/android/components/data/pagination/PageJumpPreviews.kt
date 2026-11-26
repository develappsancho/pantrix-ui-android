package com.pantrixui.android.components.data.pagination

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun PageJumpPreview() {
    PageJumpSample(dark = false)
}

@Preview
@Composable
private fun PageJumpDarkPreview() {
    PageJumpSample(dark = true)
}

/** A field that goes to one of forty pages, as wide as two digits need, and one that cannot be used. */
@Composable
private fun PageJumpSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixPageJump(pageCount = 40, onPageChange = {})
        PantrixPageJump(pageCount = 40, onPageChange = {}, enabled = false)
    }
}
