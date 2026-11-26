package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.common.pointAbout
import com.pantrixui.android.components.chart.common.polarOf
import com.pantrixui.android.components.chart.common.ringSlice
import com.pantrixui.android.components.chart.common.turnOff
import com.pantrixui.android.components.chart.pie.PieArc
import com.pantrixui.android.components.chart.pie.PieGeometry
import com.pantrixui.android.components.chart.pie.arcsOf
import com.pantrixui.android.components.chart.pie.pieGeometry
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Where a round chart's parts are: a turn counted clockwise from twelve o'clock, the outline of a slice of a ring,
 * and a pie in its box: which slice a point is on, where a slice's middle is, and what a slice has room for.
 */
@RunWith(RobolectricTestRunner::class)
class PieGeometryTest {
    private val center = Offset(100f, 100f)

    /** A turn is counted clockwise from twelve o'clock: nought is up, a quarter to the right, a half down. */
    @Test
    fun a_turn_is_counted_clockwise_from_twelve_o_clock() {
        val points = listOf(0f, 90f, 180f, 270f, 360f).map { pointAbout(center, 50f, it) }
        val expected = listOf(Offset(100f, 50f), Offset(150f, 100f), Offset(100f, 150f), Offset(50f, 100f))
        (expected + expected.first()).zip(points).forEach { (one, other) -> assertNear(one, other) }
        assertNear(center, pointAbout(center, 0f, 123f))
        val diagonal = pointAbout(center, 100f, 45f)
        assertNear(Offset(100f + 100f / sqrt(2f), 100f - 100f / sqrt(2f)), diagonal)
    }

    /** A point is read back as how far it is from the middle and at what turn, nought to a whole turn. */
    @Test
    fun a_point_is_read_back_as_its_distance_and_its_turn() {
        listOf(0f, 30f, 90f, 135f, 180f, 200f, 270f, 315f, 359f).forEach { turn ->
            val polar = polarOf(center, pointAbout(center, 40f, turn))
            assertTrue(abs(polar.far - 40f) < 0.01f, "as far as it was put, at $turn: ${polar.far}")
            assertTrue(abs(polar.turn - turn) < 0.01f, "at the turn it was put at, $turn: ${polar.turn}")
        }
        // Just before twelve o'clock is the end of the turn, not a turn under nought.
        val before = polarOf(center, Offset(99f, 50f))
        assertTrue(before.turn > 358f && before.turn < 360f, "just before twelve: ${before.turn}")
        assertEquals(0f, polarOf(center, center).far)
    }

    /**
     * A side that keeps a width off a ray is turned less from it the further out it is: thirty degrees at twice
     * the width, and a quarter turn where the width reaches the distance.
     */
    @Test
    fun a_side_off_a_ray_is_turned_less_the_further_out_it_is() {
        assertTrue(abs(turnOff(side = 5f, far = 10f) - 30f) < 0.001f)
        assertTrue(abs(turnOff(side = 5f, far = 5f * sqrt(2f)) - 45f) < 0.001f)
        assertEquals(listOf(90f, 90f, 90f), listOf(5f, 4f, 0f).map { turnOff(side = 5f, far = it) })
        assertEquals(0f, turnOff(side = 0f, far = 10f))
        assertTrue(turnOff(side = 1f, far = 100f) < turnOff(side = 1f, far = 50f))
    }

    /** A slice that goes all the way round is the whole ring, with no gap: it has no sides to keep one at. */
    @Test
    fun a_slice_all_the_way_round_is_the_whole_ring() {
        val disc = ringSlice(center, inner = 0f, outer = 50f, start = 0f, sweep = 360f, gap = 8f)
        assertNear(Rect(50f, 50f, 150f, 150f), disc.getBounds())
        val ring = ringSlice(center, inner = 20f, outer = 50f, start = 90f, sweep = 360f, gap = 8f)
        assertNear(Rect(50f, 50f, 150f, 150f), ring.getBounds())
        assertTrue(ringSlice(center, 0f, 50f, 0f, 0f, 8f).isEmpty, "a slice of no sweep is nothing")
        assertTrue(ringSlice(center, 0f, 50f, 0f, -10f, 8f).isEmpty, "nor is one that goes backwards")
        assertTrue(ringSlice(center, 0f, 0f, 0f, 90f, 8f).isEmpty, "nor one of a pie of no size")
        // However thin the slice and however small the pie, what has a sweep and a size is something.
        assertFalse(ringSlice(center, 0f, 50f, 0f, 0.5f, 0f).isEmpty, "half a degree of a pie")
        assertFalse(ringSlice(center, 0f, 0.8f, 0f, 90f, 0f).isEmpty, "a quarter of a pie under a pixel")
    }

    /**
     * A slice keeps half of the gap free along each of its sides, as wide at the rim as near the middle: the right
     * half of a pie starts half a gap off the upright through the middle, all the way down.
     */
    @Test
    fun a_slice_keeps_half_of_the_gap_along_each_side() {
        // A path's bounds take in the points its curves are drawn by, which lie past the rim: its straight sides
        // are what the bounds tell of it.
        val half = ringSlice(center, inner = 0f, outer = 50f, start = 0f, sweep = 180f, gap = 8f).getBounds()
        assertTrue(abs(half.left - 104f) < 0.01f, "four off the upright: $half")
        assertTrue(half.right >= 150f, "out to the rim: $half")
        // The side is a chord, so the slice's top is a little under the rim's: where the chord meets the circle.
        val top = 100f - sqrt(50f * 50f - 4f * 4f)
        assertTrue(abs(half.top - top) < 0.01f && abs(half.bottom - (200f - top)) < 0.01f, "$half")
        val ungapped = ringSlice(center, inner = 0f, outer = 50f, start = 0f, sweep = 180f, gap = 0f).getBounds()
        assertTrue(abs(ungapped.left - 100f) < 0.01f && abs(ungapped.top - 50f) < 0.01f, "$ungapped")
        // A quarter with a hole: its sides are four off the upright and four off the level.
        val quarter = ringSlice(center, inner = 20f, outer = 50f, start = 0f, sweep = 90f, gap = 8f).getBounds()
        assertTrue(abs(quarter.left - 104f) < 0.01f && abs(quarter.bottom - 96f) < 0.01f, "$quarter")
    }

    /**
     * Where the sides of a slice would meet before the hole does, the slice ends in a point there: a wedge of a
     * whole pie does not reach the pie's middle, and stays its half gap off each neighbour.
     */
    @Test
    fun a_wedge_ends_in_a_point_short_of_the_middle() {
        val wedge = ringSlice(center, inner = 0f, outer = 50f, start = 0f, sweep = 90f, gap = 8f).getBounds()
        // The two sides, each four off its ray, meet at four right of the middle and four above it.
        assertTrue(abs(wedge.left - 104f) < 0.01f && abs(wedge.bottom - 96f) < 0.01f, "$wedge")
        // A slice too thin for the gap keeps half of its own width at the rim, and is still there.
        val thin = ringSlice(center, inner = 0f, outer = 50f, start = 0f, sweep = 2f, gap = 8f)
        assertFalse(thin.isEmpty, "a slice thinner than the gap is still drawn")
        assertTrue(thin.getBounds().width < 2f, "and is thin: ${thin.getBounds()}")
    }

    /** A pie is the largest circle its box holds with room about it for the slice that stands out. */
    @Test
    fun a_pie_is_the_largest_circle_its_box_holds() {
        val wide = pieGeometry(IntSize(400, 220), hole = 0f, gap = 2f, reach = 5f)
        assertEquals(Offset(200f, 110f), wide.center)
        assertEquals(listOf(105f, 0f, 2f, 5f), listOf(wide.outer, wide.inner, wide.gap, wide.reach))
        val tall = pieGeometry(IntSize(100, 300), hole = 0.6f, gap = 2f, reach = 10f)
        assertEquals(Offset(50f, 150f), tall.center)
        assertEquals(40f, tall.outer)
        assertTrue(abs(tall.inner - 24f) < 0.001f, "six tenths of it: ${tall.inner}")
        assertEquals(0f, pieGeometry(IntSize(8, 8), hole = 0.5f, gap = 2f, reach = 5f).outer)
        assertEquals(0f, pieGeometry(IntSize(0, 0), hole = 0f, gap = 2f, reach = 5f).outer)
    }

    /**
     * A point is on the slice whose stretch of the turn it is in, between the hole and what the slice that stands
     * out reaches: in the hole and past that reach it is on none.
     */
    @Test
    fun a_point_is_on_the_slice_whose_turn_it_is_in() {
        val pie = PieGeometry(center, outer = 50f, inner = 20f, gap = 2f, reach = 5f)
        val arcs = arcsOf(listOf(500.0, 300.0, 150.0, 50.0))
        val found = FOUR_MIDDLES.map { pie.arcAt(pointAbout(center, 35f, it), arcs)?.index }
        assertEquals(listOf(0, 1, 2, 3), found)
        assertEquals(listOf(0, 0, 1, 3), listOf(1f, 179f, 181f, 359f).map { pie.arcAt(at(35f, it), arcs)?.index })
        // From the hole's edge out to what the pointed slice reaches, and no further.
        val along = listOf(19f, 21f, 50f, 54f, 56f).map { pie.arcAt(at(it, 90f), arcs)?.index }
        assertEquals(listOf(null, 0, 0, 0, null), along)
        assertNull(pie.arcAt(center, arcs))
        assertNull(pie.arcAt(at(35f, 90f), emptyList()))
        // The hole's very edge and the very end of the reach are the slice's, and so are a slice's two ends: the
        // level through the middle is at a quarter turn to the pixel, and the upright at none.
        assertEquals(listOf(0, 0), listOf(Offset(120f, 100f), Offset(155f, 100f)).map { pie.arcAt(it, arcs)?.index })
        assertEquals(0, pie.arcAt(Offset(100f, 65f), arcs)?.index, "where the first slice begins")
        assertEquals(0, pie.arcAt(Offset(135f, 100f), listOf(PieArc(0, 0f, 90f)))?.index, "where a slice ends")
        assertNull(pie.arcAt(Offset(100f, 135f), listOf(PieArc(0, 0f, 90f))), "past where it ends")
        // With a slice taken out the others lie elsewhere, and are found by their own numbers.
        val three = arcsOf(listOf(0.0, 300.0, 150.0, 50.0))
        assertEquals(listOf(1, 2, 3), listOf(90f, 270f, 350f).map { pie.arcAt(at(35f, it), three)?.index })
    }

    /** A slice's middle is halfway across a ring, and well out from the middle of a whole pie, at its own turn. */
    @Test
    fun a_slice_s_middle_is_halfway_across_the_ring() {
        val ring = PieGeometry(center, outer = 50f, inner = 20f, gap = 2f, reach = 5f)
        assertNear(Offset(135f, 100f), ring.middleOf(PieArc(0, 0f, 180f)))
        assertNear(Offset(100f, 135f), ring.middleOf(PieArc(1, 90f, 180f)))
        val whole = PieGeometry(center, outer = 50f, inner = 0f, gap = 2f, reach = 5f)
        assertNear(Offset(131f, 100f), whole.middleOf(PieArc(0, 0f, 180f)))
        assertNear(Offset(69f, 100f), whole.middleOf(PieArc(1, 180f, 180f)))
        // A hole however small is a hole: the middle is halfway across what is left.
        val pierced = PieGeometry(center, outer = 50f, inner = 0.5f, gap = 2f, reach = 5f)
        assertNear(Offset(125.25f, 100f), pierced.middleOf(PieArc(0, 0f, 180f)))
    }

    /**
     * A slice holds a box whose every corner is on it, clear of the gap at its sides: a box over a side, in the
     * hole, past the rim or on another slice is not held.
     */
    @Test
    fun a_slice_holds_a_box_whose_corners_are_all_on_it() {
        val pie = PieGeometry(center, outer = 50f, inner = 20f, gap = 4f, reach = 5f)
        val right = PieArc(0, 0f, 180f)
        assertTrue(pie.holds(right, box(Offset(135f, 100f), 10f)), "about its middle")
        assertFalse(pie.holds(right, box(Offset(135f, 100f), 30f)), "larger than the ring is wide")
        assertFalse(pie.holds(right, box(Offset(115f, 100f), 10f)), "over the hole's edge")
        assertFalse(pie.holds(right, box(Offset(148f, 100f), 10f)), "over the rim")
        assertFalse(pie.holds(right, box(Offset(65f, 100f), 10f)), "on the other half")
        // By the upright the slice begins at: a box two off it is over the gap's half, one seven off it is clear.
        assertFalse(pie.holds(right, Rect(Offset(101f, 60f), Size(8f, 8f))), "over the gap at its side")
        assertTrue(pie.holds(right, Rect(Offset(104f, 60f), Size(8f, 8f))), "clear of the gap at its side")
        // The half gap, forty out from the middle, is two pixels of the turn: a corner 1.7 off the upright is in
        // it, and one 2.3 off is clear.
        assertFalse(pie.holds(right, Rect(Offset(101.7f, 60f), Size(8f, 8f))), "a hair inside the half gap")
        assertTrue(pie.holds(right, Rect(Offset(102.3f, 60f), Size(8f, 8f))), "a hair clear of it")
        // A slice that ends at twelve o'clock holds what is just before twelve, and not what is just after.
        val last = PieArc(3, 270f, 90f)
        assertTrue(pie.holds(last, Rect(Offset(88f, 60f), Size(8f, 8f))), "just before twelve")
        assertFalse(pie.holds(last, Rect(Offset(96f, 60f), Size(8f, 8f))), "across twelve")
        assertFalse(pie.holds(last, Rect(Offset(91f, 60f), Size(8f, 8f))), "over the gap at its end")
        // With no gap a slice's own two sides are the slice's: a box that stands on one is held.
        val close = PieGeometry(center, outer = 50f, inner = 20f, gap = 0f, reach = 5f)
        assertTrue(close.holds(right, Rect(Offset(100f, 60f), Size(8f, 8f))), "on the side it begins at")
        assertTrue(close.holds(last, Rect(Offset(92f, 60f), Size(8f, 8f))), "on the side it ends at")
    }

    private fun at(
        far: Float,
        turn: Float
    ): Offset = pointAbout(center, far, turn)

    private fun box(
        middle: Offset,
        side: Float
    ): Rect = Rect(Offset(middle.x - side / 2f, middle.y - side / 2f), Size(side, side))

    private fun assertNear(
        expected: Offset,
        actual: Offset
    ) {
        assertTrue((expected - actual).getDistance() < 0.01f, "$actual, not $expected")
    }

    private fun assertNear(
        expected: Rect,
        actual: Rect
    ) {
        assertNear(expected.topLeft, actual.topLeft)
        assertNear(expected.bottomRight, actual.bottomRight)
    }
}
