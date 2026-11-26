package com.pantrixui.android.components.chart.sankey

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewPage

@Preview
@Composable
private fun SankeyChartPreview() {
    SankeyChartSample(dark = false)
}

@Preview
@Composable
private fun SankeyChartDarkPreview() {
    SankeyChartSample(dark = true)
}

/** What an income is made of and spent on, in two columns. */
@Composable
private fun SankeyChartSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixSankeyChart(
            nodes = listOf(
                SankeyNode("salary", "Salary"),
                SankeyNode("extra", "Extra"),
                SankeyNode("rent", "Rent"),
                SankeyNode("food", "Food"),
                SankeyNode("saved", "Saved")
            ),
            links = listOf(
                SankeyLink("salary", "rent", value = 1800),
                SankeyLink("salary", "food", value = 1200),
                SankeyLink("salary", "saved", value = 1000),
                SankeyLink("extra", "saved", value = 600),
                SankeyLink("extra", "food", value = 200)
            ),
            modifier = Modifier.height(180.dp)
        )
    }
}
