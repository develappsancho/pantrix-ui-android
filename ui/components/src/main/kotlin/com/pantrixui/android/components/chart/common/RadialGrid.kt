package com.pantrixui.android.components.chart.common

/**
 * How the rings of a round chart are drawn, a
 * [radar chart][com.pantrixui.android.components.chart.radar.PantrixRadarChart]'s or a
 * [polar chart][com.pantrixui.android.components.chart.polar.PantrixPolarChart]'s: the lines that mark its values about
 * its middle.
 */
public enum class RadialGrid {
    /** Straight from one spoke to the next: a web. */
    Polygon,

    /** Round. */
    Circle
}
