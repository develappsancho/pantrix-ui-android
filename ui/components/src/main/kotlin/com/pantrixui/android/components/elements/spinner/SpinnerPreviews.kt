package com.pantrixui.android.components.elements.spinner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.common.PreviewRow
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun SpinnerPreview() {
    SpinnerSample(dark = false)
}

@Preview
@Composable
private fun SpinnerDarkPreview() {
    SpinnerSample(dark = true)
}

/** Still, as it is under reduced motion: three sizes, and one in a colour of its own. */
@Composable
private fun SpinnerSample(dark: Boolean) {
    PreviewFrame(dark) {
        PreviewRow(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.lg),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixSpinner()
            PantrixSpinner(size = PantrixTheme.spacing.xl)
            PantrixSpinner(size = PantrixTheme.spacing.xxl)
            PantrixSpinner(color = PantrixTheme.colors.success.color)
        }
    }
}
