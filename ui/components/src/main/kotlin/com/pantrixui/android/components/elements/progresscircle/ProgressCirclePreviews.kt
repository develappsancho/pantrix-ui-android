package com.pantrixui.android.components.elements.progresscircle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.common.PreviewRow
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun ProgressCirclePreview() {
    ProgressCircleSample(dark = false)
}

@Preview
@Composable
private fun ProgressCircleDarkPreview() {
    ProgressCircleSample(dark = true)
}

/**
 * A progress circle as it fills, at nought, a quarter, three quarters and the whole, then a larger one with its share
 * written in its middle.
 */
@Composable
private fun ProgressCircleSample(dark: Boolean) {
    PreviewFrame(dark) {
        PreviewRow(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixProgressCircle(value = 0)
            PantrixProgressCircle(value = 25)
            PantrixProgressCircle(value = 75)
            PantrixProgressCircle(value = 100)
            PantrixProgressCircle(value = 3, max = 8, style = ProgressCircleStyle(size = 96.dp, strokeWidth = 10.dp)) {
                PantrixText(text = "3/8", style = PantrixTheme.typography.title)
            }
        }
    }
}
