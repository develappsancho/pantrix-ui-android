package com.pantrixui.android.components.chart.range

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.RangeKind
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun RangeChartPreview() {
    RangeChartSample(dark = false)
}

@Preview
@Composable
private fun RangeChartDarkPreview() {
    RangeChartSample(dark = true)
}

/** A band between the coldest and the warmest of each day, then the same days as bars with their two values. */
@Composable
private fun RangeChartSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixRangeChart(
            data = DAYS,
            x = { it.name },
            low = { it.low },
            high = { it.high },
            name = "Temperature",
            modifier = Modifier.height(170.dp),
            curve = ChartCurve.Smooth
        )
        PantrixRangeChart(
            data = DAYS,
            x = { it.name },
            low = { it.low },
            high = { it.high },
            name = "Temperature",
            modifier = Modifier.height(170.dp),
            kind = RangeKind.Bar,
            labels = ChartDataLabels()
        )
    }
}

/** A day: its name, and the least and the most it had. */
private class Day(
    val name: String,
    val low: Int,
    val high: Int
)

private val DAYS = listOf(
    Day("Mon", low = 9, high = 17),
    Day("Tue", low = 11, high = 19),
    Day("Wed", low = 8, high = 15),
    Day("Thu", low = 6, high = 14),
    Day("Fri", low = 10, high = 21),
    Day("Sat", low = 13, high = 24)
)
