package com.pantrixui.android.components.container.alert

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun AlertPreview() {
    AlertSample(dark = false)
}

@Preview
@Composable
private fun AlertDarkPreview() {
    AlertSample(dark = true)
}

/** The six tones in the pale fill, then an outlined failure with a title and a close button. */
@Composable
private fun AlertSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixAlert(message = "A new version is ready to install")
        PantrixAlert(message = "Your changes were saved", tone = AlertTone.Success)
        PantrixAlert(message = "Your storage is almost full", tone = AlertTone.Warning)
        PantrixAlert(message = "The message could not be sent", tone = AlertTone.Danger)
        PantrixAlert(message = "Try the new editor", tone = AlertTone.Primary)
        PantrixAlert(message = "Last opened yesterday", tone = AlertTone.Neutral)
        PantrixAlert(
            message = "Check the address and try again",
            tone = AlertTone.Danger,
            variant = AlertVariant.Outline,
            title = "Not sent",
            onDismiss = {}
        )
    }
}
