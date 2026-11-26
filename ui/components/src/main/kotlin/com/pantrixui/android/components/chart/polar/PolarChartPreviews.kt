package com.pantrixui.android.components.chart.polar

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun PolarChartPreview() {
    PolarChartSample(dark = false)
}

@Preview
@Composable
private fun PolarChartDarkPreview() {
    PolarChartSample(dark = true)
}

/** Two series of bars side by side in each sector of a day, round a hole, over their legend. */
@Composable
private fun PolarChartSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixPolarChart(
            series = listOf(
                PolarSeries("visits", "Visits", HOURS, x = { it.hour }, y = { it.visits }),
                PolarSeries("orders", "Orders", HOURS, x = { it.hour }, y = { it.orders })
            ),
            modifier = Modifier.height(230.dp),
            hole = 0.3f
        )
    }
}

/** An hour of the day: how many came then, and how many of them bought. */
private class Hour(
    val hour: String,
    val visits: Int,
    val orders: Int
)

private val HOURS = listOf(
    Hour("00", visits = 12, orders = 4),
    Hour("03", visits = 6, orders = 2),
    Hour("06", visits = 18, orders = 7),
    Hour("09", visits = 54, orders = 26),
    Hour("12", visits = 78, orders = 41),
    Hour("15", visits = 66, orders = 30),
    Hour("18", visits = 92, orders = 58),
    Hour("21", visits = 40, orders = 17)
)
