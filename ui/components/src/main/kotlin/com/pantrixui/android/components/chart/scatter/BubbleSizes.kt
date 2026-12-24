package com.pantrixui.android.components.chart.scatter

import androidx.compose.runtime.Immutable

/**
 * What the sizes of a [PantrixScatterChart]'s bubbles measure, a third value of each point beside the two it stands at.
 *
 * ```
 * BubbleSizes(title = "Population", format = { strings.compact(it) })
 * ```
 *
 * A bubble's area goes by its value, from nought: one of twice the value is twice as large, and not twice as wide.
 *
 * Two are the same where their titles, their ways of writing and their largest are.
 *
 * @property title What a size is called in the tooltip and to a screen reader. Left out, `z`.
 * @property format How a size is written. Left out, as a number is in the theme's language.
 * @property max The value the largest bubble stands for. Left out, it is the largest in the chart: two charts given one
 *   can be read against each other.
 */
@Immutable
public class BubbleSizes(
    public val title: String? = null,
    public val format: ((Double) -> String)? = null,
    public val max: Double? = null
) {
    override fun equals(other: Any?): Boolean =
        this === other || (other is BubbleSizes && title == other.title && format == other.format && max == other.max)

    override fun hashCode(): Int = listOf(title, format, max).hashCode()

    override fun toString(): String = "BubbleSizes(title=$title, format=$format, max=$max)"
}
