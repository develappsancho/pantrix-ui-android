package com.pantrixui.android.components.chart.cartesian

/**
 * How the series of a stack stand on one another in a [PantrixChart]: as their values, or as their shares of what
 * the stack comes to at each place.
 */
public enum class ChartStacking {
    /** As their values: a stack is as tall as its series' values come to. */
    Normal,

    /**
     * As their shares: every stack is as tall as every other, a hundred percent, and each series takes its share of
     * it, its value over what the values of its stack come to there, under nought or over it. The axis the stacks
     * are read by writes shares, where it writes nothing of its own; the tooltip writes a value with its share after
     * it, and a label the share. A series in no stack is drawn as its values all the same: read it by the second
     * axis.
     */
    Percent
}
