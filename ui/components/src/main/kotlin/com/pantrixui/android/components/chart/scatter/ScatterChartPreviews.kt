package com.pantrixui.android.components.chart.scatter

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun ScatterChartPreview() {
    ScatterChartSample(dark = false)
}

@Preview
@Composable
private fun ScatterChartDarkPreview() {
    ScatterChartSample(dark = true)
}

/** Two series of points, each in its own mark, over their legend, with a title at each axis. */
@Composable
private fun ScatterChartSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixScatterChart(
            series = listOf(
                ScatterSeries("morning", "Morning", MORNING, x = { it.along }, y = { it.up }),
                ScatterSeries(
                    key = "evening",
                    name = "Evening",
                    data = EVENING,
                    x = { it.along },
                    y = { it.up },
                    marker = ChartMarker.Square
                )
            ),
            modifier = Modifier.height(230.dp),
            xAxis = ChartAxis(title = "Heat"),
            yAxis = ChartAxis(title = "Sold")
        )
    }
}

/** A point: where it stands along the chart and up it. */
private class Point(
    val along: Int,
    val up: Int
)

private val MORNING = listOf(Point(12, 30), Point(16, 48), Point(19, 62), Point(23, 70), Point(27, 96), Point(31, 118))

private val EVENING = listOf(Point(13, 74), Point(18, 88), Point(22, 104), Point(26, 128), Point(30, 142))
