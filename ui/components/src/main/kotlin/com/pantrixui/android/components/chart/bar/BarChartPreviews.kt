package com.pantrixui.android.components.chart.bar

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.chart.common.PREVIEW_MONTHS
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun BarChartPreview() {
    BarChartSample(dark = false)
}

@Preview
@Composable
private fun BarChartDarkPreview() {
    BarChartSample(dark = true)
}

/** Two series of bars side by side over six months, under their legend. */
@Composable
private fun BarChartSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixBarChart(
            data = PREVIEW_MONTHS,
            x = { it.name },
            values = listOf(
                ChartValue("desktop", "Desktop") { it.desktop },
                ChartValue("mobile", "Mobile") { it.mobile }
            ),
            modifier = Modifier.height(200.dp)
        )
    }
}
