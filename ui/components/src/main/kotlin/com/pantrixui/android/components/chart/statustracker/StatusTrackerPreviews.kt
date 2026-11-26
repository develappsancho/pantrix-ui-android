package com.pantrixui.android.components.chart.statustracker

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun StatusTrackerPreview() {
    StatusTrackerSample(dark = false)
}

@Preview
@Composable
private fun StatusTrackerDarkPreview() {
    StatusTrackerSample(dark = true)
}

/** Two weeks of a service, its days up, one slow, one down and one with no record, with the line under the row. */
@Composable
private fun StatusTrackerSample(dark: Boolean) {
    PreviewFrame(dark) {
        val colors = PantrixTheme.colors
        PantrixStatusTracker(
            blocks = List(DAYS) { index ->
                when (index) {
                    SLOW -> StatusBlock("Day ${index + 1}: slow", colors.warning.color)
                    DOWN -> StatusBlock("Day ${index + 1}: down", colors.danger.color)
                    UNKNOWN -> StatusBlock("Day ${index + 1}: no record")
                    else -> StatusBlock("Day ${index + 1}: up", colors.success.color)
                }
            }
        )
    }
}

/** How many days the tracker has, and which of them was slow, which down and which has no record. */
private const val DAYS = 14

private const val SLOW = 4

private const val DOWN = 9

private const val UNKNOWN = 12
