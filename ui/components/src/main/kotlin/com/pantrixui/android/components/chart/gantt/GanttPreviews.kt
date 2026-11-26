package com.pantrixui.android.components.chart.gantt

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.chart.cartesian.ChartTime
import com.pantrixui.android.components.common.PreviewPage
import kotlin.time.Duration
import kotlin.time.Instant

@Preview
@Composable
private fun GanttChartPreview() {
    GanttChartSample(dark = false)
}

@Preview
@Composable
private fun GanttChartDarkPreview() {
    GanttChartSample(dark = true)
}

/** A plan of four tasks and a milestone, some of them partly done, with a line at the day it is read on. */
@Composable
private fun GanttChartSample(dark: Boolean) {
    PreviewPage(dark) {
        // Read by UTC, so that the plan stands on the same days whatever the clock of the device.
        PantrixGanttChart(tasks = TASKS, time = ChartTime(offset = { Duration.ZERO }), today = juneDay(day = 12))
    }
}

/** The midnight of UTC that starts the day [day] of June 2026. */
private fun juneDay(day: Int): Instant = Instant.parse("2026-06-${day.toString().padStart(2, '0')}T00:00:00Z")

private val TASKS = listOf(
    GanttTask("research", "Research", start = juneDay(day = 1), end = juneDay(day = 6), progress = 1f),
    GanttTask("design", "Design", start = juneDay(day = 4), end = juneDay(day = 13), progress = 1f),
    GanttTask("build", "Build", start = juneDay(day = 10), end = juneDay(day = 24), progress = 0.4f),
    GanttTask("test", "Test", start = juneDay(day = 20), end = juneDay(day = 27)),
    GanttTask("launch", "Launch", start = juneDay(day = 29), end = juneDay(day = 29))
)
