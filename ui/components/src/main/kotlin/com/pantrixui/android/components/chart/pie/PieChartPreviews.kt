package com.pantrixui.android.components.chart.pie

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun PieChartPreview() {
    PieChartSample(dark = false)
}

@Preview
@Composable
private fun PieChartDarkPreview() {
    PieChartSample(dark = true)
}

/** A whole pie with each slice's share written on it, over its legend; then a ring with its total in its hole. */
@Composable
private fun PieChartSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixPieChart(slices = SOURCES, modifier = Modifier.height(210.dp), labels = ChartDataLabels())
        PantrixPieChart(
            slices = SOURCES,
            modifier = Modifier.height(170.dp),
            hole = 0.6f,
            center = { PantrixText(text = "1,000", style = PantrixTheme.typography.title) },
            legend = ChartLegend(position = ChartLegendPosition.End)
        )
    }
}

/** The slices: a half, three tenths, fifteen hundredths and a twentieth of a thousand. */
private val SOURCES = listOf(
    PieSlice("direct", "Direct", value = 500),
    PieSlice("search", "Search", value = 300),
    PieSlice("social", "Social", value = 150),
    PieSlice("mail", "Mail", value = 50)
)
