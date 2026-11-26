package com.pantrixui.android.components.chart.common

import kotlin.math.abs
import kotlin.math.pow

/**
 * The part of a chart's places that is in view: from a share of the way along them to another, nought at the first
 * place and one at the last. The whole of them is `0f..1f`.
 */
internal typealias ChartWindow = ClosedFloatingPointRange<Float>

/** The whole of a chart's places: what a chart that is not looked at closer shows. */
internal val WHOLE: ChartWindow = 0f..1f

/** How much of the whole this part is. */
internal val ChartWindow.share: Float get() = endInclusive - start

/**
 * The part from [start] to [end] as a chart can show it: its two ends in order and within the whole, and no
 * narrower than [least] of it. A part too narrow is widened about its middle. An end that is no number leaves the
 * whole, and a part that is all of it but a hair is the whole.
 */
internal fun windowOf(
    start: Float,
    end: Float,
    least: Float = LEAST_WINDOW
): ChartWindow {
    if (start.isNaN() || end.isNaN()) return WHOLE
    val from = minOf(start, end).coerceIn(0f, 1f)
    val to = maxOf(start, end).coerceIn(0f, 1f)
    val least = least.coerceIn(0f, 1f)
    // The two ends as they were told, where the part is wide enough as it is: no sum stands between them and what
    // is shown.
    return if (to - from >= least) (from..to).settled() else partOf((from + to - least) / 2f, least)
}

/**
 * The part [wide] of the whole that begins at [first], or as near it as the whole's ends let it. Where it reaches
 * an end of the whole it ends there exactly: a sum of floats that came a hair short of one would leave the last
 * place a step away for ever, and the button that goes on awake with nowhere to go.
 */
private fun partOf(
    first: Float,
    wide: Float
): ChartWindow {
    val room = 1f - wide
    val start = first.coerceIn(0f, room.coerceAtLeast(0f))
    return when {
        wide > 1f - SLIVER -> WHOLE
        start <= END_HAIR -> 0f..wide
        start >= room - END_HAIR -> room..1f
        else -> start..(start + wide)
    }
}

/**
 * This part looked at [by] times closer, or under one that many times further off, about the place that is the
 * share [at] of the whole: that place stays where it is on the screen. A place outside the part is as good as
 * the end of the part nearest it. No closer than [least] of the whole, and no further off than the whole: what
 * would be all of it but a hair is the whole, so that looking closer and as much further off again leaves nothing
 * out of view.
 */
internal fun ChartWindow.zoomedBy(
    by: Float,
    at: Float,
    least: Float = LEAST_WINDOW
): ChartWindow {
    if (!(by > 0f) || by.isInfinite() || at.isNaN()) return this
    val wide = (share / by).coerceIn(least.coerceIn(0f, 1f), 1f)
    // The place keeps its share of the part in view: as far along it after as before.
    val about = at.coerceIn(start, endInclusive)
    val along = if (share > 0f) (about - start) / share else HALF
    return partOf(about - along * wide, wide)
}

/** This part moved along by [by] of the whole, onwards or, under nought, back: no further than the whole's ends. */
internal fun ChartWindow.movedBy(by: Float): ChartWindow {
    return if (by.isNaN()) this else partOf(start + by, share)
}

/**
 * This part moved as little as brings the stretch from [from] to [to] of the whole into it: not at all where the
 * stretch is in it already, and to the stretch's start where the stretch is longer than the part.
 */
internal fun ChartWindow.showing(
    from: Float,
    to: Float
): ChartWindow = when {
    from < start || to - from > share -> movedBy(from - start)
    to > endInclusive -> movedBy(to - endInclusive)
    else -> this
}

/**
 * This part with its start moved along the places by [by] of the whole, onwards or, under nought, back: no further
 * back than the first place, and no nearer its end than [least] of the whole. Its end stays where it is.
 */
internal fun ChartWindow.startMovedBy(
    by: Float,
    least: Float = LEAST_WINDOW
): ChartWindow {
    if (by.isNaN()) return this
    val first = (start + by).coerceIn(0f, (endInclusive - least.coerceIn(0f, 1f)).coerceAtLeast(0f))
    return (first..endInclusive).settled()
}

/**
 * This part with its end moved along the places by [by] of the whole: no further on than the last place, and no
 * nearer its start than [least] of the whole. Its start stays where it is.
 */
internal fun ChartWindow.endMovedBy(
    by: Float,
    least: Float = LEAST_WINDOW
): ChartWindow {
    if (by.isNaN()) return this
    val last = (endInclusive + by).coerceIn((start + least.coerceIn(0f, 1f)).coerceAtMost(1f), 1f)
    return (start..last).settled()
}

/** This part moved to have its middle at the share [at] of the whole, or as near it as the whole's ends let it. */
internal fun ChartWindow.about(at: Float): ChartWindow = movedBy(at - (start + endInclusive) / 2f)

/** This part, or the whole where it is all of it but a hair. */
private fun ChartWindow.settled(): ChartWindow = if (share > 1f - SLIVER) WHOLE else this

/**
 * This part after a wheel turned over the share [at] of the whole: [away] from the reader by so many notches, or
 * under nought towards them, and [along] the places by so many, or under nought back along them. Held with the key
 * that looks closer, which [zooming] says, a turn away looks closer about that place and one towards the reader
 * further off, no closer than [least] of the whole. A turn that is more along the places than not moves a part
 * that is not the whole along them. Null where the turn is none of the chart's: it is left to what the chart
 * stands in, a page that scrolls.
 */
internal fun ChartWindow.turnedBy(
    along: Float,
    away: Float,
    at: Float,
    zooming: Boolean,
    least: Float = LEAST_WINDOW
): ChartWindow? = when {
    zooming && away != 0f -> zoomedBy(WHEEL_ZOOM.pow(-away.coerceIn(-MOST_TURNS, MOST_TURNS)), at, least)
    this != WHOLE && abs(along) > abs(away) -> movedBy(along.coerceIn(-MOST_TURNS, MOST_TURNS) * WHEEL_MOVE * share)
    else -> null
}

/** The narrowest part a chart shows: a thousandth of its places. */
internal const val LEAST_WINDOW = 0.001f

/** How many times closer one notch of a wheel looks. */
internal const val WHEEL_ZOOM = 1.2f

/** How much of itself one notch of a wheel moves the part in view along the places. */
internal const val WHEEL_MOVE = 0.2f

/** The most notches one event of a wheel counts for: a flick of a trackpad is not a leap. */
internal const val MOST_TURNS = 3f

/** How much of the whole a part may lack and be the whole: what a float loses in a few turns. */
private const val SLIVER = 1e-4f

/** How near an end of the whole a part's end is and is at it: what a sum of two floats can be out by. */
private const val END_HAIR = 1e-6f
private const val HALF = 0.5f
