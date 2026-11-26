package com.pantrixui.android.components.chart.pie

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.common.WHOLE_TURN
import com.pantrixui.android.components.chart.common.pointAbout
import com.pantrixui.android.components.chart.common.polarOf
import com.pantrixui.android.components.chart.common.turnOff

/**
 * Where a pie is in the box it has, in pixels.
 *
 * @property center The pie's middle: the middle of the box for a whole pie.
 * @property outer The pie's radius.
 * @property inner The radius of its hole: nought for a whole pie.
 * @property gap Between two slices that lie side by side.
 * @property reach How far the slice that is pointed at stands out past the rim: the room kept for it about the
 *   pie.
 * @property turn How much of a turn its slices take, and where they begin.
 * @property room The room kept at each of its sides, and above and under it, for what is written outside it: none
 *   where nothing is.
 */
@Immutable
internal class PieGeometry(
    val center: Offset,
    val outer: Float,
    val inner: Float,
    val gap: Float,
    val reach: Float,
    val turn: PieTurn = PieTurn(),
    val room: IntSize = IntSize.Zero
) {
    /** How far from the middle a slice's own middle is: halfway across a ring, and well out in a whole pie. */
    private val heart: Float get() = if (inner > 0f) (inner + outer) / 2f else outer * HEART_OF_A_WEDGE

    /**
     * The slice of [arcs] that [at] is on, or null where it is on none: in the hole, past what the pointed slice
     * reaches, or in the part of the turn the slices do not take.
     */
    fun arcAt(
        at: Offset,
        arcs: List<PieArc>
    ): PieArc? {
        val where = polarOf(center, at)
        val onThePie = where.far >= inner && where.far <= outer + reach
        // Counted from each slice's start, so that a slice across twelve o'clock is one stretch.
        return arcs.firstOrNull { (where.turn - it.start).mod(WHOLE_TURN) <= it.sweep }?.takeIf { onThePie }
    }

    /** The middle of [arc]: where what is written on it stands, and what its tooltip stands by. */
    fun middleOf(arc: PieArc): Offset = pointAbout(center, heart, arc.middle)

    /**
     * Whether [arc] holds [box] whole: each of its corners is on the slice, clear of the gap at its sides and
     * between the hole and the rim.
     */
    fun holds(
        arc: PieArc,
        box: Rect
    ): Boolean = listOf(box.topLeft, box.topRight, box.bottomLeft, box.bottomRight).all { corner ->
        val where = polarOf(center, corner)
        val off = turnOff(gap / 2f, where.far)
        // Counted from the slice's start, so that a slice across twelve o'clock is one stretch.
        val along = (where.turn - arc.start).mod(WHOLE_TURN)
        where.far in inner..outer && along >= off && along <= arc.sweep - off
    }

    /**
     * The box the pie's hole is drawn in, as much of it as the slices' turn takes: what stands in the hole of a half
     * ring stands in the half that is drawn.
     */
    fun hole(): Rect = turn.box().let { box ->
        Rect(center + box.topLeft * inner, center + box.bottomRight * inner)
    }
}

/**
 * The largest pie that a box of [size] holds, with room about it for what the pointed slice [reach]es and [room]
 * at each side and above and under it for what is written outside it: of the part of a turn its slices take,
 * [turn], so that a half pie is as wide as its box lets it be, with [hole] of its radius cut out.
 */
@Suppress("LongParameterList") // The box, the pie's own measures, and the room kept about it.
internal fun pieGeometry(
    size: IntSize,
    hole: Float,
    gap: Float,
    reach: Float,
    turn: PieTurn = PieTurn(),
    room: IntSize = IntSize.Zero
): PieGeometry {
    val box = turn.box()
    val across = (size.width - (reach + room.width) * 2f) / box.width
    val down = (size.height - (reach + room.height) * 2f) / box.height
    val outer = minOf(across, down).coerceAtLeast(0f)
    // The drawn part of the turn in the middle of the box: for a whole pie, its middle.
    val center = Offset(size.width / 2f, size.height / 2f) - box.center * outer
    return PieGeometry(center, outer, outer * hole, gap, reach, turn, room)
}

/**
 * The box the part of a circle of radius one that this turn takes lies in, about the circle's middle, with that
 * middle in it: the ends of the turn, and each of twelve, three, six and nine o'clock it goes past.
 */
internal fun PieTurn.box(): Rect {
    if (sweep >= WHOLE_TURN) return Rect(-1f, -1f, 1f, 1f)
    val passed = QUARTERS.filter { (it - start).mod(WHOLE_TURN) <= sweep }
    val points = (listOf(start, start + sweep) + passed).map { pointAbout(Offset.Zero, 1f, it) } + Offset.Zero
    return Rect(points.minOf { it.x }, points.minOf { it.y }, points.maxOf { it.x }, points.maxOf { it.y })
}

/** Twelve, three, six and nine o'clock: where a circle reaches furthest up, right, down and left. */
private val QUARTERS = List(QUARTERS_IN_A_TURN) { it * WHOLE_TURN / QUARTERS_IN_A_TURN }

/** How many quarters a turn has. */
private const val QUARTERS_IN_A_TURN = 4

/** How far out the middle of a wedge is, as a share of its radius: where its two sides are far enough apart. */
private const val HEART_OF_A_WEDGE = 0.62f
