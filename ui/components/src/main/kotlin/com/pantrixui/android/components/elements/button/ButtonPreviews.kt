package com.pantrixui.android.components.elements.button

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.common.PreviewRow
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun ButtonPreview() {
    ButtonSample(dark = false)
}

@Preview
@Composable
private fun ButtonDarkPreview() {
    ButtonSample(dark = true)
}

/** Every variant, and beside it the same variant disabled: without a fill of its own, a button has none. */
@Composable
private fun ButtonSample(dark: Boolean) {
    PreviewFrame(dark) {
        ButtonVariant.entries.forEach { variant ->
            PreviewRow(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm)) {
                PantrixButton(text = variant.name, onClick = {}, variant = variant)
                PantrixButton(text = "Disabled", onClick = {}, variant = variant, enabled = false)
            }
        }
    }
}
