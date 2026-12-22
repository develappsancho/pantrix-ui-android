package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import com.pantrixui.android.components.chart.cartesian.Tracer
import com.pantrixui.android.components.chart.cartesian.slopesOf
import com.pantrixui.android.components.chart.cartesian.stretchesOf
import com.pantrixui.android.components.chart.cartesian.trace
import com.pantrixui.android.components.chart.cartesian.traceArea
import com.pantrixui.android.components.chart.cartesian.traceBetween
import com.pantrixui.android.components.chart.common.ChartCurve
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** How a series' line goes through its points: where it is cut, and the way from each point to the next. */
@RunWith(RobolectricTestRunner::class)
class ChartLineTest {
    /** Keeps what is traced, a step to a line: where the pen was put down, and each line and curve from there. */
    private class Traced : Tracer {
        val steps = mutableListOf<String>()
        val curves = mutableListOf<List<Offset>>()
        private var at = Offset.Zero

        /** A whole number without its fraction: a browser writes ten as `10`, and a JVM as `10.0`. */
        private fun Float.written(): String = if (this == toInt().toFloat()) toInt().toString() else toString()

        private fun Offset.written(): String = "${x.written()},${y.written()}"

        override fun moveTo(point: Offset) {
            steps += "move ${point.written()}"
            at = point
        }

        override fun lineTo(point: Offset) {
            steps += "line ${point.written()}"
            at = point
        }

        override fun curveTo(
            first: Offset,
            second: Offset,
            end: Offset
        ) {
            steps += "curve ${end.written()}"
            curves += listOf(at, first, second, end)
            at = end
        }

        override fun close() {
            steps += "close"
        }
    }

    private fun traced(
        points: List<Offset>,
        curve: ChartCurve
    ): Traced = Traced().apply { trace(points, curve) }

    /** A line stops before a point that is missing and starts again after it; told to, it goes on over the gap. */
    @Test
    fun a_line_is_cut_where_a_point_is_missing() {
        val a = Offset(0f, 1f)
        val b = Offset(1f, 2f)
        val c = Offset(3f, 4f)
        val d = Offset(4f, 5f)
        assertEquals(listOf(listOf(a, b), listOf(c, d)), stretchesOf(listOf(a, b, null, c, d), connect = false))
        val holed = listOf(null, a, null, null, b, c, null)
        assertEquals(listOf(listOf(a), listOf(b, c)), stretchesOf(holed, connect = false))
        assertEquals(listOf(listOf(a, b, c, d)), stretchesOf(listOf(a, b, null, c, d), connect = true))
        assertEquals(listOf(listOf(a, b, c)), stretchesOf(holed, connect = true))
        assertEquals(emptyList(), stretchesOf(listOf(null, null), connect = false))
        assertEquals(emptyList(), stretchesOf(listOf(null, null), connect = true))
        assertEquals(emptyList(), stretchesOf(emptyList(), connect = false))
        assertEquals(listOf(listOf(a, b)), stretchesOf(listOf(a, b), connect = false))
    }

    /**
     * At a point between two steps of unequal length a smooth line's slope weighs the slope of each side by the
     * length of the other, and is never more than twice the gentler of the two.
     */
    @Test
    fun a_smooth_line_s_slope_weighs_the_two_sides_of_a_point() {
        // Up by two over one, then up by three over three: slopes of two and of one.
        val slopes = slopesOf(listOf(Offset(2f, 0f), Offset(3f, 2f), Offset(6f, 5f)))
        // (2 * 3 + 1 * 1) / 4 is 1.75; half of it, 0.875, is under the gentler slope, and both sides rise.
        assertEquals(1.75f, slopes[1], absoluteTolerance = 0.0001f)
        // At its ends the line leaves and arrives as a curve through the end and its neighbour does.
        assertEquals((3f * 2f - 1.75f) / 2f, slopes[0], absoluteTolerance = 0.0001f)
        assertEquals((3f * 1f - 1.75f) / 2f, slopes[2], absoluteTolerance = 0.0001f)
        // A steep side beside a gentle one: twice the gentler slope is all the line may have.
        val capped = slopesOf(listOf(Offset(0f, 0f), Offset(1f, 10f), Offset(2f, 11f)))
        assertEquals(2f, capped[1], absoluteTolerance = 0.0001f)
    }

    /**
     * The room between two lines goes along the upper one, straight to the end of the lower one, and back along that
     * as it is drawn, whichever way a line goes from point to point.
     */
    @Test
    fun the_room_between_two_lines_goes_back_along_the_lower_one() {
        val tops = listOf(Offset(0f, 10f), Offset(10f, 30f), Offset(20f, 20f))
        val feet = listOf(Offset(0f, 60f), Offset(10f, 80f), Offset(20f, 70f))

        fun between(curve: ChartCurve): Traced = Traced().apply { traceBetween(tops, feet, curve) }

        /** What a line draws on its way, gone back along: the same corners in the other order. */
        fun back(curve: ChartCurve): List<String> =
            traced(feet, curve).steps.dropLast(1).reversed().map { it.replace("move", "line") }
        listOf(ChartCurve.Linear, ChartCurve.Step, ChartCurve.StepBefore, ChartCurve.StepAfter).forEach { curve ->
            val upper = traced(tops, curve).steps
            assertEquals(upper + "line 20,70" + back(curve) + "close", between(curve).steps, "$curve")
        }
        assertEquals(
            listOf("move 0,10", "line 0,30", "line 10,30", "line 10,20", "line 20,20") +
                listOf("line 20,70", "line 10,70", "line 10,80", "line 0,80", "line 0,60", "close"),
            between(ChartCurve.StepBefore).steps
        )
        // A rounded line is gone back along by its own curves, each with its two handles changed over.
        val forward = traced(feet, ChartCurve.Smooth).curves
        val rounded = between(ChartCurve.Smooth).curves.drop(2)
        assertEquals(forward.reversed().map { it.reversed() }, rounded)
        // The line under it drawn another way, the room goes back along that line as it is drawn: the two meet.
        val mixed = Traced().apply { traceBetween(tops, feet, ChartCurve.Linear, ChartCurve.Smooth) }
        assertEquals(traced(tops, ChartCurve.Linear).steps + "line 20,70", mixed.steps.take(4))
        assertEquals(forward.reversed().map { it.reversed() }, mixed.curves)
    }

    @Test
    fun a_straight_line_goes_from_point_to_point() {
        val line = traced(listOf(Offset(0f, 10f), Offset(5f, 30f), Offset(10f, 20f)), ChartCurve.Linear)
        assertEquals(listOf("move 0,10", "line 5,30", "line 10,20"), line.steps)
        assertEquals(listOf("move 3,4"), traced(listOf(Offset(3f, 4f)), ChartCurve.Linear).steps)
    }

    /**
     * A stepped line is level at each point's value. It steps halfway to the next point, or at the point it leaves,
     * so that it is level before the next, or at the point it comes to, so that a value holds until it changes.
     */
    @Test
    fun a_stepped_line_is_level_and_steps_where_its_kind_says() {
        val points = listOf(Offset(0f, 10f), Offset(10f, 30f))
        assertEquals(
            listOf("move 0,10", "line 5,10", "line 5,30", "line 10,30"),
            traced(points, ChartCurve.Step).steps
        )
        assertEquals(
            listOf("move 0,10", "line 0,30", "line 10,30"),
            traced(points, ChartCurve.StepBefore).steps
        )
        assertEquals(
            listOf("move 0,10", "line 10,10", "line 10,30"),
            traced(points, ChartCurve.StepAfter).steps
        )
    }

    /** Through two points the smoothest line is the straight one: its handles lie on the way between them. */
    @Test
    fun a_smooth_line_through_two_points_is_straight() {
        val two = listOf(Offset(0f, 0f), Offset(30f, 60f))

        @Suppress("DestructuringDeclarationWithTooManyEntries") // A curve's four points, by name.
            val (from, first, second, to) = traced(two, ChartCurve.Smooth).curves.single()
        assertEquals(Offset(0f, 0f) to Offset(30f, 60f), from to to)
        assertEquals(Offset(10f, 20f) to Offset(20f, 40f), first to second)
        assertEquals(listOf(2f, 2f), slopesOf(listOf(Offset(0f, 0f), Offset(30f, 60f))))
        assertEquals(listOf(0f), slopesOf(listOf(Offset(4f, 4f))))
        assertEquals(emptyList(), slopesOf(emptyList()))
    }

    /**
     * A smooth line never shows what the values do not have. Between two points it stays between their two values:
     * it has no peak over the higher of them and no dip under the lower, however sharply the values turn.
     */
    @Test
    @Suppress("DestructuringDeclarationWithTooManyEntries") // Each curve's four points, by name.
    fun a_smooth_line_stays_between_the_two_points_it_joins() {
        val heights = listOf(10f, 300f, 12f, 11f, 280f, 280f, 0f, 150f, 149f, 400f, 1f)
        listOf(1f, -1f).forEach { way ->
            val points = heights.mapIndexed { index, y -> Offset(way * index * STEP, y) }
            val curves = traced(points, ChartCurve.Smooth).curves
            assertEquals(heights.size - 1, curves.size)
            curves.forEach { (from, first, second, to) ->
                val least = minOf(from.y, to.y) - HAIR
                val most = maxOf(from.y, to.y) + HAIR
                (1 until SAMPLES).map { it / SAMPLES.toFloat() }.forEach { share ->
                    val y = along(from.y, first.y, second.y, to.y, share)
                    assertTrue(y in least..most, "from $from to $to the line is at $y a share $share along, way $way")
                }
            }
        }
    }

    /** At a peak and at a dip a smooth line is level: the value there is the highest, or the lowest, the line has. */
    @Test
    fun a_smooth_line_is_level_at_a_peak_and_at_a_dip() {
        val points = listOf(Offset(0f, 50f), Offset(10f, 90f), Offset(20f, 20f), Offset(30f, 60f), Offset(40f, 60f))
        val slopes = slopesOf(points)
        assertEquals(0f, slopes[1], "at the peak")
        assertEquals(0f, slopes[2], "at the dip")
        assertEquals(0f, slopes[3], "before a level stretch")
        assertTrue(slopes[0] > 0f, "it leaves upwards: ${slopes[0]}")
        // On a steady climb it climbs: as steeply as the way between its neighbours.
        assertEquals(listOf(2f, 2f, 2f), slopesOf(listOf(Offset(0f, 0f), Offset(10f, 20f), Offset(20f, 40f))))
    }

    /**
     * A chart laid out from the right is the mirror of the one laid out from the left: the same heights, and every
     * slope the other way.
     */
    @Test
    fun a_smooth_line_from_the_right_is_the_mirror_of_the_one_from_the_left() {
        val heights = listOf(10f, 80f, 60f, 65f, 20f, 90f)
        val left = heights.mapIndexed { index, y -> Offset(index * STEP, y) }
        val right = heights.mapIndexed { index, y -> Offset(WIDTH - index * STEP, y) }
        // Nought the other way is nought.
        assertEquals(slopesOf(left), slopesOf(right).map { if (it == 0f) 0f else -it })
        val mirrored = traced(right, ChartCurve.Smooth).curves
        traced(left, ChartCurve.Smooth).curves.forEachIndexed { index, curve ->
            assertEquals(curve.map { Offset(WIDTH - it.x, it.y) }, mirrored[index], "the curve $index")
        }
    }

    /** Two points over each other have no way between them to be steep along: the line is level there, and no worse. */
    @Test
    fun points_over_each_other_make_no_slope_that_is_no_number() {
        val slopes = slopesOf(listOf(Offset(0f, 0f), Offset(10f, 10f), Offset(10f, 50f), Offset(20f, 60f)))
        assertTrue(slopes.all { it.isFinite() }, "$slopes")
    }

    /** The room under a line is the line, then straight down to the level, back along it, and closed. */
    @Test
    fun the_room_under_a_line_goes_down_to_the_level_and_back() {
        val points = listOf(Offset(0f, 10f), Offset(10f, 30f))
        val area = Traced().apply { traceArea(points, ChartCurve.Linear, base = 100f) }
        assertEquals(
            listOf("move 0,10", "line 10,30", "line 10,100", "line 0,100", "close"),
            area.steps
        )
        val stepped = Traced().apply { traceArea(points, ChartCurve.StepAfter, base = 0f) }
        assertEquals(
            listOf("move 0,10", "line 10,10", "line 10,30", "line 10,0", "line 0,0", "close"),
            stepped.steps
        )
    }

    /** Where a curve from [from] to [to] with the handles [first] and [second] is, a [share] of the way along it. */
    private fun along(
        from: Float,
        first: Float,
        second: Float,
        to: Float,
        share: Float
    ): Float {
        val left = 1f - share
        return left * left * left * from + 3f * left * left * share * first + 3f * left * share * share * second +
            share * share * share * to
    }

    private companion object {
        const val STEP = 24f
        const val WIDTH = 500f

        /** How many places each curve is looked at in. */
        const val SAMPLES = 20

        /** What a height may be out by and still be between two values: a Float's own slip. */
        const val HAIR = 0.01f
    }
}
