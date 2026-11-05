package com.pantrixui.android.components.elements.iconbutton

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.common.PreviewRow
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun IconButtonPreview() {
    IconButtonSample(dark = false)
}

@Preview
@Composable
private fun IconButtonDarkPreview() {
    IconButtonSample(dark = true)
}

/** Every variant, then every variant disabled: without a fill of its own, a button has none. */
@Composable
private fun IconButtonSample(dark: Boolean) {
    PreviewFrame(dark) {
        listOf(true, false).forEach { enabled ->
            PreviewRow(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xs)) {
                ButtonVariant.entries.forEach { variant ->
                    PantrixIconButton(
                        imageVector = PantrixIcons.Plus,
                        contentDescription = variant.name,
                        onClick = {},
                        variant = variant,
                        enabled = enabled
                    )
                }
            }
        }
    }
}
