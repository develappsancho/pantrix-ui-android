package com.pantrixui.android.components.chart.cartesian

/** Which way the places of a chart go, and so which way its values do. */
public enum class ChartOrientation {
    /** The places along the chart's foot, from the side lines start at, and the values up its side: columns. */
    Vertical,

    /**
     * The places down the chart's side, from its top, and the values along its foot, from the side lines start at:
     * bars. Long names have the room of a line each, written across.
     */
    Horizontal
}
