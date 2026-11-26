package com.pantrixui.android.components.chart.common

/**
 * The place the arrows go to from the place [at] round a chart of [count] places, [by] one onwards or one back:
 * after the last comes the first, and before the first the last. From no place, which is -1, they go to the first,
 * or to the last where they go backwards. No place, -1, in a chart with none.
 */
internal fun placeRound(
    at: Int,
    by: Int,
    count: Int
): Int = when {
    count <= 0 -> -1
    at < 0 -> if (by > 0) 0 else count - 1
    else -> (at + by).mod(count)
}
