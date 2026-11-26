package com.pantrixui.android.components.chart.gauge

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.common.pointAbout

/**
 * A gauge's scale: the least and the most it shows.
 *
 * @property min Where the scale begins.
 * @property max Where it ends: more than [min].
 */
@Immutable
internal class GaugeScale(
    val min: Double,
    val max: Double
) {
    init {
        require(min.isFinite() && max.isFinite() && max > min) {
            "A gauge's scale ends past where it begins: $min to $max"
        }
    }

    /** How far along the scale [value] is, nought to one: a value past an end stands at that end. */
    fun shareOf(value: Double): Float = ((value - min) / (max - min)).coerceIn(0.0, 1.0).toFloat()
}

/**
 * A segment as it lies along its gauge's scale.
 *
 * @property index Which of the gauge's segments it is, counted from nought, those with no part of the scale among
 *   them.
 * @property from Where it begins along the scale, nought to one.
 * @property to Where it ends.
 */
@Immutable
internal data class GaugeBand(
    val index: Int,
    val from: Float,
    val to: Float
)

/**
 * The [segments] as they lie along [scale]: the first from where the scale begins, each of the others from where
 * the one before it ends, up to its own value. A segment that ends where it begins, or before, has no part of the
 * scale, and what is past the scale's end is cut off there.
 */
internal fun bandsOf(
    segments: List<GaugeSegment>,
    scale: GaugeScale
): List<GaugeBand> {
    var reached = 0f
    return segments.mapIndexedNotNull { index, segment ->
        val to = scale.shareOf(segment.upTo.toDouble())
        val band = GaugeBand(index, reached, to)
        reached = maxOf(reached, to)
        band.takeIf { it.to > it.from }
    }
}

/**
 * The band a value [share] of the way along the scale is in: the first that reaches it, so that a value at the very
 * end of a segment is that segment's. Null where the value is past them all.
 */
internal fun List<GaugeBand>.at(share: Float): GaugeBand? = firstOrNull { share <= it.to }

/**
 * Where a gauge is in its box, in pixels: an arc of three quarters of a turn about [center], open at the bottom,
 * along which the scale runs clockwise from the lower left to the lower right.
 *
 * @property center The middle the arc turns about.
 * @property outer The arc's outer radius.
 * @property inner Its inner radius.
 */
@Immutable
internal class GaugeGeometry(
    val center: Offset,
    val outer: Float,
    val inner: Float
) {
    /** The turn, in degrees clockwise from twelve o'clock, at which a value [share] of the way along the scale is. */
    fun turnOf(share: Float): Float = START + SWEEP * share

    /** How many degrees of the turn the stretch of the scale from [from] to [to] takes. */
    fun sweepOf(
        from: Float,
        to: Float
    ): Float = SWEEP * (to - from)

    /** The middle of the arc's width at the end where the scale begins, or with [last] where it ends. */
    fun end(last: Boolean): Offset = pointAbout(center, (inner + outer) / 2f, turnOf(if (last) 1f else 0f))

    /** How far down the arc's two ends reach. */
    val foot: Float get() = center.y + outer * LOW
}

/**
 * The largest gauge a box of [size] holds with [under] kept free under its two ends, for what is written there: in
 * the middle of the box, its arc [width] thick and no thicker than half its radius.
 */
internal fun gaugeGeometry(
    size: IntSize,
    width: Float,
    under: Float
): GaugeGeometry {
    // The arc is two radii wide, and a radius and what its ends hang under its middle tall.
    val outer = minOf(size.width / 2f, (size.height - under) / (1f + LOW)).coerceAtLeast(0f)
    val top = (size.height - outer * (1f + LOW) - under) / 2f
    val inner = maxOf(outer - width, outer / 2f)
    return GaugeGeometry(Offset(size.width / 2f, top + outer), outer, inner)
}

/** Where the scale begins, in degrees clockwise from twelve o'clock, and how far round it goes. */
private const val START = 225f
private const val SWEEP = 270f

/** How far under the middle the arc's ends are, as a share of the radius: the cosine of an eighth of a turn. */
private const val LOW = 0.70710677f
