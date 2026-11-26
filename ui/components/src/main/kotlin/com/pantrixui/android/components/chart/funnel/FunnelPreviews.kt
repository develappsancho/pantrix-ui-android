package com.pantrixui.android.components.chart.funnel

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun FunnelChartPreview() {
    FunnelChartSample(dark = false)
}

@Preview
@Composable
private fun FunnelChartDarkPreview() {
    FunnelChartSample(dark = true)
}

/**
 * Four stages from a visit to a payment, each with its name and its value in it or, where it is too narrow for them,
 * beside it.
 */
@Composable
private fun FunnelChartSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixFunnelChart(
            stages = listOf(
                FunnelStage("visits", "Visits", value = 3000),
                FunnelStage("signups", "Sign-ups", value = 1240),
                FunnelStage("trials", "Trials", value = 520),
                FunnelStage("paid", "Paid", value = 310)
            ),
            modifier = Modifier.height(200.dp)
        )
    }
}
