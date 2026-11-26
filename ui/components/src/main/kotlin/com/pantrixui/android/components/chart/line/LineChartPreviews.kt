package com.pantrixui.android.components.chart.line

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.PREVIEW_MONTHS
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun LineChartPreview() {
    LineChartSample(dark = false)
}

@Preview
@Composable
private fun LineChartDarkPreview() {
    LineChartSample(dark = true)
}

/** Two series over six months, the second smoothed: a change along a time. */
@Composable
private fun LineChartSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixLineChart(
            data = PREVIEW_MONTHS,
            x = { it.name },
            values = listOf(
                ChartValue("desktop", "Desktop") { it.desktop },
                ChartValue("mobile", "Mobile") { it.mobile }
            ),
            modifier = Modifier.height(210.dp),
            curve = ChartCurve.Smooth
        )
    }
}
