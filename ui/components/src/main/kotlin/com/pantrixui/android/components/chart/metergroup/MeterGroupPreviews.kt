package com.pantrixui.android.components.chart.metergroup

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame

@Preview
@Composable
private fun MeterGroupPreview() {
    MeterGroupSample(dark = false)
}

@Preview
@Composable
private fun MeterGroupDarkPreview() {
    MeterGroupSample(dark = true)
}

/** Three amounts of a storage with what is left of it, and the legend under the bar. */
@Composable
private fun MeterGroupSample(dark: Boolean) {
    PreviewFrame(dark) {
        PantrixMeterGroup(
            items = listOf(
                MeterItem("apps", "Apps", value = 16),
                MeterItem("photos", "Photos", value = 24),
                MeterItem("system", "System", value = 10)
            ),
            max = 64,
            format = { "${it.toInt()} GB" }
        )
    }
}
