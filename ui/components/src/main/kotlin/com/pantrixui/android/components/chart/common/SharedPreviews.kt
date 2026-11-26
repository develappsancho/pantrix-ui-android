package com.pantrixui.android.components.chart.common

/** A month in the previews of the charts: its [name], and the visits that came by a [desktop] and by a [mobile]. */
internal class PreviewMonth(
    val name: String,
    val desktop: Int,
    val mobile: Int
)

/** Six months of visits, which the previews of the charts along an axis draw. */
internal val PREVIEW_MONTHS = listOf(
    PreviewMonth("Jan", desktop = 186, mobile = 80),
    PreviewMonth("Feb", desktop = 305, mobile = 200),
    PreviewMonth("Mar", desktop = 237, mobile = 120),
    PreviewMonth("Apr", desktop = 73, mobile = 190),
    PreviewMonth("May", desktop = 209, mobile = 130),
    PreviewMonth("Jun", desktop = 264, mobile = 140)
)
