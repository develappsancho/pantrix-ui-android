package com.pantrixui.android.components.elements.link

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun LinkPreview() {
    LinkSample(dark = false)
}

@Preview
@Composable
private fun LinkDarkPreview() {
    LinkSample(dark = true)
}

/** A link that runs an action, one that opens a page in the footnote style, and a disabled one. */
@Composable
private fun LinkSample(dark: Boolean) {
    PreviewFrame(dark) {
        PantrixLink(text = "Forgot your password?", onClick = {})
        PantrixLink(
            text = "Privacy policy",
            url = "https://example.com/privacy",
            style = PantrixTheme.typography.footnote
        )
        PantrixLink(text = "Not available yet", onClick = {}, enabled = false)
    }
}
