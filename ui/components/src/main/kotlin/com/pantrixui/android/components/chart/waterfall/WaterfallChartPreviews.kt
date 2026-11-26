package com.pantrixui.android.components.chart.waterfall

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun WaterfallChartPreview() {
    WaterfallChartSample(dark = false)
}

@Preview
@Composable
private fun WaterfallChartDarkPreview() {
    WaterfallChartSample(dark = true)
}

/** A quarter's cash from its opening amount to its closing one, each bar with what it stands for written at its end. */
@Composable
private fun WaterfallChartSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixWaterfallChart(
            data = MOVES,
            x = { it.name },
            y = { it.amount },
            name = "Cash",
            modifier = Modifier.height(200.dp),
            total = { it.total },
            labels = ChartDataLabels()
        )
    }
}

/** A row of the waterfall: its name, what it adds, and whether it is a total. */
private class Move(
    val name: String,
    val amount: Int?,
    val total: Boolean = false
)

private val MOVES = listOf(
    Move("Open", amount = 420, total = true),
    Move("Sales", amount = 310),
    Move("Fees", amount = 120),
    Move("Pay", amount = -260),
    Move("Rent", amount = -90),
    Move("Close", amount = null, total = true)
)
