package com.pantrixui.android.components.chart.common

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * A place about a middle, as a round chart counts it: how far from the middle, and at how many degrees clockwise
 * from twelve o'clock, nought to three hundred and sixty.
 */
internal class Polar(
    val far: Float,
    val turn: Float
)

/** The point [far] from [center] at [turn] degrees clockwise from twelve o'clock. */
internal fun pointAbout(
    center: Offset,
    far: Float,
    turn: Float
): Offset {
    val angle = radians(turn - QUARTER)
    return Offset(center.x + far * cos(angle), center.y + far * sin(angle))
}

/** Where [at] is about [center]: how far from it, and at what turn from twelve o'clock. */
internal fun polarOf(
    center: Offset,
    at: Offset
): Polar {
    val across = at.x - center.x
    val down = at.y - center.y
    val turn = (atan2(down, across) * HALF_TURN / PI.toFloat() + QUARTER).mod(WHOLE_TURN)
    return Polar(hypot(across, down), turn)
}

/**
 * How many degrees a side that is [side] off a ray from the middle is turned from the ray at the distance [far]:
 * what keeps a gap between two slices as wide at the rim as near the middle. A quarter turn where the side is
 * further off than the distance.
 */
internal fun turnOff(
    side: Float,
    far: Float
): Float = if (far <= side) QUARTER else degrees(asin(side / far))

/**
 * The outline of a slice of a ring about [center]: between the radii [inner] and [outer], [sweep] degrees on from
 * [start], which is counted clockwise from twelve o'clock. A ring with no hole is a disc, and its slice a wedge.
 *
 * Half of [gap] is kept free along each of the slice's two sides, as wide at the rim as near the middle, so that
 * two slices that lie side by side are a gap apart; a slice too thin for it keeps half of its own width at the rim.
 * A slice that goes all the way round has no sides, and no gap. Where the sides would meet before the hole does,
 * the slice ends in a point there.
 */
@Suppress("LongParameterList") // A middle, two radii, two angles and a gap: what a slice of a ring is.
internal fun ringSlice(
    center: Offset,
    inner: Float,
    outer: Float,
    start: Float,
    sweep: Float,
    gap: Float
): Path {
    val path = Path()
    if (outer <= 0f || sweep <= 0f) return path
    if (sweep >= WHOLE_TURN - A_HAIR) {
        path.fillType = PathFillType.EvenOdd
        path.addOval(Rect(center, outer))
        if (inner > 0f) path.addOval(Rect(center, inner))
    } else {
        val half = sweep / 2f
        val side = minOf(gap / 2f, outer * sin(radians(minOf(half, QUARTER))) / 2f)
        val atRim = turnOff(side, outer)
        // How far from the middle the two sides meet.
        val tip = side / sin(radians(half))
        path.arcTo(Rect(center, outer), start + atRim - QUARTER, sweep - atRim * 2f, forceMoveTo = true)
        if (tip >= inner) {
            pointAbout(center, tip, start + half).let { path.lineTo(it.x, it.y) }
        } else {
            val atHole = turnOff(side, inner)
            path.arcTo(Rect(center, inner), start + sweep - atHole - QUARTER, atHole * 2f - sweep, forceMoveTo = false)
        }
        path.close()
    }
    return path
}

/**
 * The outline of a slice of a ring whose rings are straight from one side of a sector to the next, as [ringSlice]
 * is of a round one: from [inner] out to [outer], [sweep] degrees on from [start] in the sector that the turn
 * [sector] spans. Its two ends are straight, on the rings at [inner] and at [outer], which meet the sector's sides
 * at those distances from [center]: a bar of a polar chart whose rings are a web ends on the web's line, and is read
 * against it. Half of [gap] is kept free along each of its sides, as in [ringSlice], and where the sides would meet
 * before the inner ring does, the slice ends in a point there.
 */
@Suppress("LongParameterList") // A middle, two radii, two angles, a gap and the sector: what such a slice is.
internal fun flatSlice(
    center: Offset,
    inner: Float,
    outer: Float,
    start: Float,
    sweep: Float,
    gap: Float,
    sector: ClosedFloatingPointRange<Float>
): Path {
    val path = Path()
    if (outer <= 0f || sweep <= 0f) return path
    val half = sweep / 2f
    val side = minOf(gap / 2f, outer * sin(radians(minOf(half, QUARTER))) / 2f)
    val middle = (sector.start + sector.endInclusive) / 2f
    val apothem = cos(radians((sector.endInclusive - sector.start) / 2f))

    // Where the straight ring [far] out is crossed by a side of the slice: the side at [turn], [inward] the way the
    // slice lies from it, a half gap in from the ray there.
    fun onRing(
        far: Float,
        turn: Float,
        inward: Float
    ): Offset {
        val turned = turn + inward * turnOff(side, far * apothem / cos(radians(turn - middle)))
        return pointAbout(center, far * apothem / cos(radians(turned - middle)), turned)
    }

    onRing(outer, start, 1f).let { path.moveTo(it.x, it.y) }
    onRing(outer, start + sweep, -1f).let { path.lineTo(it.x, it.y) }
    val tip = side / sin(radians(half))
    if (tip >= inner) {
        pointAbout(center, tip, start + half).let { path.lineTo(it.x, it.y) }
    } else {
        onRing(inner, start + sweep, -1f).let { path.lineTo(it.x, it.y) }
        onRing(inner, start, 1f).let { path.lineTo(it.x, it.y) }
    }
    path.close()
    return path
}

private fun radians(degrees: Float): Float = degrees * PI.toFloat() / HALF_TURN

private fun degrees(radians: Float): Float = radians * HALF_TURN / PI.toFloat()

/** A whole turn, half of one and a quarter of one, in degrees. */
internal const val WHOLE_TURN = 360f
private const val HALF_TURN = 180f
private const val QUARTER = 90f

/** What a sweep may miss a whole turn by and still be one. */
private const val A_HAIR = 0.01f
