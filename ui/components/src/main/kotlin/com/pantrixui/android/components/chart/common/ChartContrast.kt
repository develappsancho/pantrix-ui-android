package com.pantrixui.android.components.chart.common

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.diagnostics.checkContrast

/**
 * Tells the theme's diagnostics what a chart in [paint] is read by: the colours of its series, its rising and falling
 * colours and its words on what it stands on, and its tooltip's words on the tooltip. A series given a colour of its
 * own is drawn in that colour, which is not measured here.
 */
internal fun Modifier.checkChartContrast(paint: ChartPaint): Modifier = checkContrast(CHART) {
    val ground = Color.Transparent
    val series = paint.series.mapIndexed { place, color ->
        ContrastPair("series ${place + 1} on its ground", color, ground, ContrastNeed.Mark)
    }
    series + listOf(
        ContrastPair("rising on its ground", paint.rising, ground, ContrastNeed.Mark),
        ContrastPair("falling on its ground", paint.falling, ground, ContrastNeed.Mark),
        ContrastPair("label on its ground", paint.label, ground, ContrastNeed.Text),
        ContrastPair("tooltipText on tooltipContainer", paint.tooltipText, paint.tooltipContainer, ContrastNeed.Text),
        ContrastPair("tooltipLabel on tooltipContainer", paint.tooltipLabel, paint.tooltipContainer, ContrastNeed.Text)
    )
}

private const val CHART = "Chart"
