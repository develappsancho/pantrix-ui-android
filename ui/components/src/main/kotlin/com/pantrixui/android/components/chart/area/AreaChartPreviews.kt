package com.pantrixui.android.components.chart.area

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartStacking
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.chart.common.PREVIEW_MONTHS
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun AreaChartPreview() {
    AreaChartSample(dark = false)
}

@Preview
@Composable
private fun AreaChartDarkPreview() {
    AreaChartSample(dark = true)
}

/** Two series over six months, stacked: how a whole is made of its parts along a time. */
@Composable
private fun AreaChartSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixAreaChart(
            data = PREVIEW_MONTHS,
            x = { it.name },
            values = listOf(
                ChartValue("desktop", "Desktop") { it.desktop },
                ChartValue("mobile", "Mobile") { it.mobile }
            ),
            modifier = Modifier.height(210.dp),
            stacking = ChartStacking.Normal
        )
    }
}
