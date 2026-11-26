package com.pantrixui.android.components.chart.candlestick

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun CandlestickChartPreview() {
    CandlestickChartSample(dark = false)
}

@Preview
@Composable
private fun CandlestickChartDarkPreview() {
    CandlestickChartSample(dark = true)
}

/** A week of a price as candles: rising days, falling days, and one that closed where it opened. */
@Composable
private fun CandlestickChartSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixCandlestickChart(
            data = DAYS,
            x = { it.day },
            open = { it.open },
            high = { it.high },
            low = { it.low },
            close = { it.close },
            name = "Price",
            modifier = Modifier.height(190.dp)
        )
    }
}

/** A day of the price: its name, and what the price opened at, reached and closed at. */
private class Day(
    val day: String,
    val open: Int,
    val high: Int,
    val low: Int,
    val close: Int
)

private val DAYS = listOf(
    Day("Mon", open = 118, high = 122, low = 116, close = 121),
    Day("Tue", open = 121, high = 124, low = 119, close = 123),
    Day("Wed", open = 123, high = 124, low = 117, close = 118),
    Day("Thu", open = 118, high = 120, low = 114, close = 118),
    Day("Fri", open = 118, high = 126, low = 118, close = 125)
)
