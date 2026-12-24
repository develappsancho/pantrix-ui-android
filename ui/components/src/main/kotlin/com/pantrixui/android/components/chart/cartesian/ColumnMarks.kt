package com.pantrixui.android.components.chart.cartesian

/**
 * The mark of a value where a chart has more places than its plot has columns of pixels, and several of them are drawn
 * in one column: a bar, a step, a candle.
 *
 * @property index The place it is at.
 * @property left Where it starts across the plot: two that start at the same pixel and are as [wide] lie on each other.
 * @property wide How wide it is.
 * @property top How high it reaches, all that is drawn of it.
 * @property foot How low it reaches.
 * @property hides Whether nothing shows through it: one of a colour that is not whole hides nothing.
 * @property roundTop How far in from its top its corners are round: what is under it shows at them.
 * @property roundFoot The same from its foot.
 */
@Suppress("LongParameterList") // Where it is, whether it hides what is under it, and where it does not.
internal class ColumnMark(
    val index: Int,
    val left: Float,
    val wide: Float,
    val top: Float,
    val foot: Float,
    val hides: Boolean,
    val roundTop: Float = 0f,
    val roundFoot: Float = 0f
)

/**
 * The places whose marks are seen, of [marks] that are drawn one after the other, the later over the earlier: all but
 * those that lie whole under what is drawn after them. Drawing these alone leaves the same picture, in a fraction of
 * the time where a hundred places share a column of pixels, and the peaks and the dips of a column are among them.
 *
 * Marks that are [alike], of one colour and one texture, leave the same picture in whatever order they are drawn: the
 * longest of a column stands for all that it covers.
 */
internal fun seenOf(
    marks: List<ColumnMark>,
    alike: Boolean
): List<Int> {
    val seen = ArrayList<Int>(marks.size)
    var from = 0
    while (from < marks.size) {
        var to = from
        while (to + 1 < marks.size && marks[to + 1].isOver(marks[from])) to++
        if (to == from) seen += marks[from].index else seenIn(marks.subList(from, to + 1), alike, seen)
        from = to + 1
    }
    return seen
}

/** Whether this mark is drawn in the column of pixels [other] is drawn in. */
private fun ColumnMark.isOver(other: ColumnMark): Boolean = left == other.left && wide == other.wide

/** Adds to [seen] the places of [column] that are seen, in the order they are drawn: see [seenOf]. */
private fun seenIn(
    column: List<ColumnMark>,
    alike: Boolean,
    seen: MutableList<Int>
) {
    // From the one drawn last back, or of marks that are alike from the longest down.
    val order = if (alike) column.sortedByDescending { it.foot - it.top } else column.asReversed()
    val hidden = Covered()
    val kept = ArrayList<Int>()
    order.forEach { mark ->
        if (!hidden.holds(mark.top, mark.foot)) {
            kept += mark.index
            if (mark.hides) hidden.add(mark.top + mark.roundTop, mark.foot - mark.roundFoot)
        }
    }
    seen += kept.sorted()
}

/** The stretches of a column of pixels that are covered: none of them touches another. */
private class Covered {
    private val stretches = ArrayList<ClosedFloatingPointRange<Float>>()

    /** Whether the stretch from [top] to [foot] is covered whole. */
    fun holds(
        top: Float,
        foot: Float
    ): Boolean = stretches.any { top >= it.start && foot <= it.endInclusive }

    /** Covers the stretch from [top] to [foot], joined to those it touches. */
    fun add(
        top: Float,
        foot: Float
    ) {
        if (foot <= top) return
        val touched = stretches.filter { it.start <= foot && it.endInclusive >= top }
        stretches -= touched.toSet()
        val first = touched.minOfOrNull { it.start } ?: top
        val last = touched.maxOfOrNull { it.endInclusive } ?: foot
        stretches += minOf(top, first)..maxOf(foot, last)
    }
}

/**
 * Whether two places of this plot may be drawn in the same column of pixels: where they stand less than a pixel and a
 * half apart. Further apart, no two of them start at the same pixel.
 */
internal val PlotGeometry.crowded: Boolean get() = band < CROWDED

/** How near two places stand for their marks to start at one pixel, once each is laid on whole pixels. */
private const val CROWDED = 1.5f
