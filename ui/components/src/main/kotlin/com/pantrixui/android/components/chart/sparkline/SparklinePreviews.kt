package com.pantrixui.android.components.chart.sparkline

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.common.PreviewRow
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun SparklinePreview() {
    SparklineSample(dark = false)
}

@Preview
@Composable
private fun SparklineDarkPreview() {
    SparklineSample(dark = true)
}

/** A sparkline as a line, an area and bars of the same run. */
@Composable
private fun SparklineSample(dark: Boolean) {
    PreviewFrame(dark) {
        PreviewRow(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
            SparklineKind.entries.forEach { kind -> PantrixSparkline(values = RUN, kind = kind) }
        }
    }
}

/** A run of values that rises, with a fall now and then. */
private val RUN = listOf(3, 5, 4, 7, 6, 9, 8, 12)
