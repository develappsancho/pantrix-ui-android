package com.pantrixui.android.components.chart.heatmap

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun HeatmapPreview() {
    HeatmapSample(dark = false)
}

@Preview
@Composable
private fun HeatmapDarkPreview() {
    HeatmapSample(dark = true)
}

/** A week by the hour in one run of shades, the names of its columns and rows about it and its scale under it. */
@Composable
private fun HeatmapSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixHeatmap(
            data = WEEK,
            x = { it.column },
            y = { it.row },
            value = { it.value },
            modifier = Modifier.height(230.dp)
        )
    }
}

/** A cell of the heatmap: its column, its row, and its value. */
private class Cell(
    val column: String,
    val row: String,
    val value: Int
)

private val WEEK = listOf("Mon", "Tue", "Wed", "Thu", "Fri").flatMapIndexed { day, name ->
    listOf("9", "11", "13", "15", "17", "19").mapIndexed { slot, hour ->
        Cell(hour, name, value = 8 + day * 7 + slot * 9 + (day * slot * 5) % 23)
    }
}
