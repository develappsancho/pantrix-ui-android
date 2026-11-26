package com.pantrixui.android.components.chart.cartesian

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.PREVIEW_MONTHS
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun ChartPreview() {
    ChartSample(dark = false)
}

@Preview
@Composable
private fun ChartDarkPreview() {
    ChartSample(dark = true)
}

/** Two lines read from the same months, the second in dashes with its points marked, over their legend. */
@Composable
private fun ChartSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixChart(
            series = listOf(
                LineSeries("desktop", "Desktop", PREVIEW_MONTHS, x = { it.name }, y = { it.desktop }),
                LineSeries(
                    key = "mobile",
                    name = "Mobile",
                    data = PREVIEW_MONTHS,
                    x = { it.name },
                    y = { it.mobile },
                    marker = ChartMarker.Circle,
                    dash = ChartDash.Dashed
                )
            ),
            modifier = Modifier.height(210.dp)
        )
    }
}
