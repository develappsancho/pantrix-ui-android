package com.pantrixui.android.components.chart.gauge

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun GaugePreview() {
    GaugeSample(dark = false)
}

@Preview
@Composable
private fun GaugeDarkPreview() {
    GaugeSample(dark = true)
}

/**
 * An arc filled up to its reading, which is written in its middle with the scale's two ends under the arc's; then
 * one with a needle that is read against three ranges in their colours.
 */
@Composable
private fun GaugeSample(dark: Boolean) {
    PreviewPage(dark) {
        val colors = PantrixTheme.colors
        PantrixGauge(value = 32, modifier = Modifier.height(150.dp), max = 50, format = { "${it.toInt()} GB" })
        PantrixGauge(
            value = 72,
            modifier = Modifier.height(150.dp),
            segments = listOf(
                GaugeSegment(upTo = 60, color = colors.success.color, name = "Normal"),
                GaugeSegment(upTo = 85, color = colors.warning.color, name = "High"),
                GaugeSegment(upTo = 100, color = colors.danger.color, name = "Critical")
            ),
            needle = true,
            format = { "${it.toInt()}%" }
        )
    }
}
