package com.pantrixui.android.components.elements.divider

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.common.PreviewRow
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun DividerPreview() {
    DividerSample(dark = false)
}

@Preview
@Composable
private fun DividerDarkPreview() {
    DividerSample(dark = true)
}

/** A line between rows, an indented one, one with a label in its middle, and vertical ones between words. */
@Composable
private fun DividerSample(dark: Boolean) {
    PreviewFrame(dark) {
        PantrixText(text = "Profile")
        PantrixDivider()
        PantrixText(text = "Security")
        PantrixDivider(startIndent = PantrixTheme.spacing.xl)
        PantrixDivider(label = "Or")
        PreviewRow(
            modifier = Modifier.height(PantrixTheme.spacing.xl),
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixText(text = "Bold")
            PantrixVerticalDivider()
            PantrixText(text = "Italic")
        }
    }
}
