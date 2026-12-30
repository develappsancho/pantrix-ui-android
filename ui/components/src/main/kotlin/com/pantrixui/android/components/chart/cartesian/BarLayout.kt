package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.Rect
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Which bar of a place's band each series of bars has: every stack one bar, and every series that is in no stack
 * one of its own, in the order the chart has them. A range drawn as bars and a waterfall are series of bars too. A
 * series that stands behind the others has the [WHOLE] of the place's bars.
 *
 * @property count How many bars stand side by side at a place, none of them behind the others.
 */
internal class BarSlots(
    private val slots: Map<String, Int>,
    val count: Int
) {
    /**
     * The bar of the series with the key [series], counted from nought, [WHOLE] for one behind the others, or null
     * for a series that has no bars.
     */
    fun of(series: String): Int? = slots[series]
}

/** The slot of a series whose bars stand behind those of the others: all of a place's bars side by side. */
internal const val WHOLE: Int = -1

/** The bars the series of bars among [runs] stand in. */
internal fun barSlots(runs: List<SeriesRun>): BarSlots {
    val stacks = HashMap<Pair<ChartYAxis, String>, Int>()
    val slots = HashMap<String, Int>()
    var count = 0
    runs.filter { it.series.hasBars }.forEach { run ->
        val stack = run.series.pile
        slots[run.series.key] = when {
            run.series.standsBehind -> WHOLE
            stack == null -> count++
            else -> stacks.getOrPut(stack) { count++ }
        }
    }
    return BarSlots(slots, count)
}

/**
 * The bar [slot] of [slots] at the place [index], between the levels [from] and [to] of the axis.
 *
 * The bars of a place share the middle of its band, which keeps room for the next place at its sides: the share of
 * the band the style gives them, seven tenths unless it says, or less where the bars would be wider than a bar is
 * let be. They stand a gap apart, and closer where they are thin. In a language read from the right the first bar
 * is at the right. The [WHOLE] slot is all of them and the gaps between, and is as wide as one bar where there are
 * none beside it. A level past an end of the axis stops at that end.
 *
 * A bar is laid on whole pixels, its sides and its ends: an edge between two pixels is a blurred edge, and of a bar
 * a pixel wide nothing would be left.
 */
internal fun PlotGeometry.bar(
    index: Int,
    slot: Int,
    slots: Int,
    from: Double,
    to: Double
): Rect {
    val beside = slots.coerceAtLeast(1)
    val wanted = beside * metrics.barMaxWidth + (beside - 1) * metrics.barGap
    val group = minOf(band * metrics.barBandShare, wanted)
    val gap = floor(minOf(metrics.barGap, group / beside * GAP_SHARE))
    val width = ((group - gap * (beside - 1)) / beside).roundToInt().coerceAtLeast(1).toFloat()
    val across = beside * width + (beside - 1) * gap
    val first = (xs[index] - across / 2f).roundToInt().toFloat()
    val left = when {
        slot == WHOLE -> first
        rtl -> first + across - (slot + 1) * width - slot * gap
        else -> first + slot * (width + gap)
    }
    val start = yWithin(from).roundToInt().toFloat()
    val end = yWithin(to).roundToInt().toFloat()
    return Rect(left, minOf(start, end), left + if (slot == WHOLE) across else width, maxOf(start, end))
}

/**
 * The bar of the series of [levels] at the place [index], in the [slot] of [slots], up or down to the level [to]. A
 * part of a stack that stands on another leaves the style's gap between the two, and less where it is thin: a value
 * shows, however small it is. It gives the gap up at the end it stands on, so that the stack ends at what it comes to.
 */
internal fun PlotGeometry.barOf(
    levels: RunLevels,
    index: Int,
    slot: Int,
    slots: Int,
    to: Double
): Rect {
    val from = levels.from[index]
    val bar = bar(index, slot, slots, from, to)
    val standsOnAnother = levels.run.series.pile != null && from != 0.0
    if (!standsOnAnother) return bar
    val gap = floor(minOf(metrics.stackGap, bar.height * GAP_SHARE))
    return if (to >= from) bar.copy(bottom = bar.bottom - gap) else bar.copy(top = bar.top + gap)
}

/** The most of a bar's own room that the gap beside it takes, or the one it stands on in a stack. */
private const val GAP_SHARE = 0.25f
