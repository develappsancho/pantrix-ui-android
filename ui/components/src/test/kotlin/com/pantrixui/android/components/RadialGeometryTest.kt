package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.Extent
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.PlotMetrics
import com.pantrixui.android.components.chart.cartesian.cartesianModel
import com.pantrixui.android.components.chart.cartesian.standOf
import com.pantrixui.android.components.chart.cartesian.valueScale
import com.pantrixui.android.components.chart.common.Polar
import com.pantrixui.android.components.chart.common.placeRound
import com.pantrixui.android.components.chart.common.pointAbout
import com.pantrixui.android.components.chart.radial.RadialGeometry
import com.pantrixui.android.components.chart.radial.RadialWords
import com.pantrixui.android.components.chart.radial.boxOfAPlace
import com.pantrixui.android.components.chart.radial.heartOf
import com.pantrixui.android.components.chart.radial.nearestSeries
import com.pantrixui.android.components.chart.radial.radialGeometry
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.round
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Where the parts of a round chart are: the plot in its box, the places about its middle, how far out a value
 * stands, the place a pointer is at and the series it is nearest.
 */
@RunWith(RobolectricTestRunner::class)
class RadialGeometryTest {
    /** Six pixels to a letter and ten to a line. */
    private val measure: (String) -> IntSize = { IntSize(it.length * 6, 10) }
    private val metrics = PlotMetrics(labelGap = 4f, tickSpacing = 40f, reach = 5f)
    private val four = listOf("N", "E", "S", "W")

    private fun geometry(
        words: RadialWords = RadialWords(four),
        hole: Float = 0f,
        size: IntSize = IntSize(300, 200)
    ): RadialGeometry = radialGeometry(
        size = size,
        words = words,
        metrics = metrics,
        hole = hole,
        measure = measure,
        scale = { about -> valueScale(Extent(0.0, 80.0), null, about, fromNought = true) },
        write = { _, value -> "${value.toInt()}" }
    )

    /** The marked values that are written in this plot. */
    private fun RadialGeometry.written(): List<String> = valueLabels.map { it.text }

    /**
     * The plot is the largest circle that leaves room for the places' names about it, in the middle of its box, and
     * its rings stand at round values, twenty pixels apart at the least where a chart's lines would be forty, and
     * no fewer than four of them however short its radius.
     */
    @Test
    fun the_plot_is_the_largest_circle_with_room_for_its_names() {
        val geometry = geometry()
        assertEquals(listOf(Offset(150f, 100f), 86f, 0f), listOf(geometry.center, geometry.outer, geometry.inner))
        assertEquals(listOf(0.0, 20.0, 40.0, 60.0, 80.0), geometry.scale.marks)
        assertEquals(listOf(4, 90f, 5f), listOf(geometry.count, geometry.step, geometry.reach))
        // With no names to write, the plot keeps only what a pointed value reaches about itself.
        assertEquals(95f, geometry(RadialWords(four, placeLabels = false)).outer)
        assertEquals(emptyList(), geometry(RadialWords(four, placeLabels = false)).placeLabels)
        // The widest name decides the room at the sides, and a box wider than it is tall the height decides.
        assertEquals(86f, geometry(RadialWords(listOf("North", "E", "S", "W"))).outer)
        // A name a quarter of the width at the most: of three hundred, eleven letters and three dots.
        val long = geometry(RadialWords(listOf("Northwest by north", "E")), size = IntSize(300, 400))
        assertEquals(listOf("Northwest b\u2026", "E"), long.placeLabels.map { it.text })
        assertEquals(74f, long.outer)
        assertEquals(0f, geometry(size = IntSize(10, 10)).outer, "a box with no room has a plot of no size")
        // How far past the rim the names reach: the widest of them and its gap, and nought where none is written.
        assertEquals(10f, geometry.named)
        assertEquals(34f, geometry(RadialWords(listOf("North", "E", "S", "W"))).named)
        assertEquals(0f, geometry(RadialWords(four, placeLabels = false)).named)
        assertEquals(listOf(0.0, 50.0, 100.0), geometry(RadialWords(four, marks = 2)).scale.marks, "as it is told")
        assertEquals(listOf(0.0, 100.0), geometry(RadialWords(four, marks = 1)).scale.marks, "or one step")
        // A hole takes its part of the radius from what the rings have room in: eighty of a hundred and sixty.
        assertEquals(5, geometry(hole = 0.5f, size = IntSize(400, 348)).scale.marks.size)
        // With no places there is no name, and the plot keeps the gap alone at its sides.
        assertEquals(46f, geometry(RadialWords(emptyList()), size = IntSize(100, 400)).outer)
        // A radius of a hundred and sixty has room for eight steps, one of forty for two: it has four.
        assertEquals(9, geometry(size = IntSize(400, 348)).scale.marks.size)
        val small = geometry(size = IntSize(200, 108))
        assertEquals(listOf(40f, listOf(0.0, 20.0, 40.0, 60.0, 80.0)), listOf(small.outer, small.scale.marks))
    }

    /**
     * Where the rings stand a line of writing apart or more, each has its value written; where they stand nearer,
     * every second of them has, counted in from the outermost, or every third.
     */
    @Test
    fun the_values_are_written_where_they_have_room() {
        // Four rings to a radius of forty stand ten apart, which is a line: one pixel less, and they are too near.
        assertEquals(listOf("20", "40", "60", "80"), geometry(size = IntSize(200, 108)).written())
        assertEquals(listOf("40", "80"), geometry(size = IntSize(200, 106)).written())
        // Five apart or more, every second; nearer than that, every third: the outermost and the one at the middle.
        assertEquals(listOf("40", "80"), geometry(size = IntSize(200, 68)).written())
        assertEquals(listOf("20", "80"), geometry(size = IntSize(200, 66)).written())
        // An axis that says how many values it marks has those marked, and written as they have room.
        val eight = geometry(RadialWords(four, marks = 8), size = IntSize(200, 186))
        assertEquals(listOf(9, listOf("20", "40", "60", "80")), listOf(eight.scale.marks.size, eight.written()))
        assertEquals(listOf("50", "100"), geometry(RadialWords(four, marks = 2), size = IntSize(200, 68)).written())
    }

    /**
     * A place stands on its spoke, the first at twelve o'clock and the others clockwise, and a value as far from
     * the middle as it is of the axis: no nearer than the middle and no further than the rim.
     */
    @Test
    fun a_value_stands_on_its_spoke_as_far_out_as_it_is_of_the_axis() {
        val geometry = geometry()
        assertEquals(listOf(0f, 90f, 180f, 270f), (0..3).map(geometry::turn))
        assertEquals(listOf(0f, 43f, 86f, 86f, 0f), listOf(0.0, 40.0, 80.0, 100.0, -5.0).map(geometry::far))
        val points = listOf(0 to 40.0, 1 to 80.0, 2 to 80.0, 3 to 80.0).map { geometry.point(it.first, it.second) }
        val expected = listOf(150f to 57f, 236f to 100f, 150f to 186f, 64f to 100f)
        assertEquals(expected, points.map { it.x.near() to it.y.near() })
    }

    /** In a plot of bars each place has a sector of the turn and stands in its middle, and a hole starts the axis. */
    @Test
    fun a_place_of_a_plot_of_bars_stands_in_the_middle_of_its_sector() {
        val geometry = geometry(RadialWords(four, banded = true), hole = 0.5f)
        assertEquals(listOf(45f, 135f, 225f, 315f), (0..3).map(geometry::turn))
        assertEquals(listOf(86f, 43f), listOf(geometry.outer, geometry.inner))
        // What the hole leaves of the radius has room for two steps of twenty pixels: it has four, as any plot has.
        assertEquals(listOf(0.0, 20.0, 40.0, 60.0, 80.0), geometry.scale.marks)
        assertEquals(listOf(43f, 64.5f, 86f), listOf(0.0, 40.0, 80.0).map(geometry::far))
        // Nought stands at the hole's edge, and has no ring there.
        assertEquals(listOf("20", "40", "60", "80"), geometry.written())
        // A plot of one place gives it the whole turn.
        val one = geometry(RadialWords(listOf("N"), banded = true))
        assertEquals(listOf(360f, 180f), listOf(one.step, one.turn(0)))
    }

    /**
     * A place's name is written past the rim on the side of the plot the place is at: over the plot its middle is
     * over the place, and beside it it begins or ends there.
     */
    @Test
    fun a_name_is_written_past_the_rim_where_its_place_stands() {
        val names = geometry().placeLabels
        assertEquals(four, names.map { it.text })
        val expected = listOf(147f to 0f, 240f to 95f, 147f to 190f, 54f to 95f)
        assertEquals(expected, names.map { it.x.near() to it.y.near() })
        // The marked values are written up the first spoke, a gap beside it, each at its ring; the middle has none.
        val values = geometry().valueLabels
        assertEquals(listOf("20", "40", "60", "80"), values.map { it.text })
        assertEquals(listOf(154f to 73.5f, 154f to 9f), listOf(values.first(), values.last()).map { it.x to it.y })
        // In a plot of bars they are written on the line between the last sector and the first, their middles on it.
        val onTheLine = geometry(RadialWords(four, banded = true)).valueLabels
        assertEquals(listOf(144f, 144f, 144f, 144f), onTheLine.map { it.x })
        assertEquals(emptyList(), geometry(RadialWords(four, valueLabels = false)).valueLabels)
        // Twenty-four names about a small plot: a name that would stand on the one before it is left out.
        val hours = (0 until 24).map { "H$it" }
        val crowded = geometry(RadialWords(hours), size = IntSize(160, 160)).placeLabels
        assertTrue(crowded.size in 2 until hours.size, "${crowded.map { it.text }}")
        val boxes = crowded.map { Rect(it.x, it.y, it.x + it.text.length * 6, it.y + 10) }
        val touching = boxes.indices.any { a -> boxes.indices.any { b -> b > a && boxes[a].overlaps(boxes[b]) } }
        assertTrue(!touching, "two names stand on each other: $boxes")
    }

    /**
     * A pointer points at the spoke nearest its turn, and in a plot of bars at the sector it is in; at none past
     * what the rim reaches, in the hole, or in a plot with no places.
     */
    @Test
    fun a_pointer_points_at_the_place_it_is_at() {
        val spokes = geometry()
        val at = { turn: Float, far: Float -> pointAbout(spokes.center, far, turn) }
        val turns = listOf(0f, 44f, 46f, 90f, 180f, 270f, 350f)
        assertEquals(listOf(0, 0, 1, 1, 2, 3, 0), turns.map { spokes.placeAt(at(it, 50f)) })
        assertEquals(listOf(0, 0, -1), listOf(10f, 90f, 92f).map { spokes.placeAt(at(0f, it)) }, "five past the rim")
        val sectors = geometry(RadialWords(four, banded = true), hole = 0.5f)
        assertEquals(listOf(0, 0, 1, 3), listOf(1f, 89f, 91f, 359f).map { sectors.placeAt(at(it, 60f)) })
        assertEquals(listOf(-1, 0), listOf(42f, 44f).map { sectors.placeAt(at(10f, it)) }, "none in the hole")
        // The rim reaches five past itself and no further, and the edge of the hole is the ring's: to the pixel.
        assertEquals(listOf(1, -1), listOf(241f, 241.5f).map { spokes.placeAt(Offset(it, 100f)) })
        assertEquals(listOf(1, -1), listOf(193f, 192.5f).map { sectors.placeAt(Offset(it, 100f)) })
        // A hair before twelve o'clock is the last sector still: the arithmetic of a turn can say a whole turn there.
        val aHairBefore = Float.fromBits(150f.toBits() - 1)
        assertEquals(3, sectors.placeAt(Offset(aHairBefore, 40f)))
        assertEquals(0, geometry(RadialWords(listOf("N"), banded = true)).placeAt(at(200f, 40f)), "a plot of one place")
        assertEquals(-1, geometry(RadialWords(emptyList())).placeAt(at(10f, 20f)))
    }

    /** The heart of a place is well out on its spoke, and its box as large as leaves the next place its own. */
    @Test
    fun a_place_has_its_heart_and_its_box() {
        val geometry = geometry()
        assertEquals(203.3f to 100f, geometry.heartOf(1).let { it.x.near() to it.y.near() })
        assertEquals(53, geometry.boxOfAPlace(smallest = 24f), "no larger than its heart is far from the middle")
        val twelve = geometry(RadialWords(List(12) { "$it" }))
        assertEquals(28, twelve.boxOfAPlace(smallest = 24f), "as far as from one place to the next")
        val forty = geometry(RadialWords(List(40) { "$it" }))
        assertEquals(24, forty.boxOfAPlace(smallest = 24f), "and no smaller than a finger finds")
        // With a hole the heart is between the hole and the rim: 69.7 from the middle, along the sector's middle.
        val ring = geometry(RadialWords(four, banded = true), hole = 0.5f)
        assertEquals(199.3f to 50.7f, ring.heartOf(0).let { it.x.near() to it.y.near() })
        assertEquals(70, ring.boxOfAPlace(smallest = 24f), "as large as the heart is far from the middle there")
    }

    /** The arrows go round: after the last place comes the first, and before the first the last. */
    @Test
    fun the_arrows_go_round_the_places() {
        assertEquals(listOf(1, 2, 3, 0), (0..3).map { placeRound(it, 1, count = 4) })
        assertEquals(listOf(3, 0, 1, 2), (0..3).map { placeRound(it, -1, count = 4) })
        assertEquals(listOf(0, 3), listOf(1, -1).map { placeRound(-1, it, count = 4) })
        assertEquals(listOf(-1, -1), listOf(1, -1).map { placeRound(-1, it, count = 0) })
    }

    private class Row(
        val place: String,
        val one: Int?,
        val other: Int?
    )

    private val rows = listOf(Row("N", 20, 60), Row("E", 80, null), Row("S", 40, 40), Row("W", 10, 30))

    /**
     * Of the corners of several webs at a spoke, the pointer is nearest the one whose distance from the middle is
     * nearest its own; a series with no value there is none, and of two as near it is the one drawn later.
     */
    @Test
    fun a_pointer_is_nearest_the_web_whose_corner_is_as_far_out() {
        val webs = listOf(
            LineSeries("one", "One", rows, x = { it.place }, y = { it.one }),
            LineSeries("other", "Other", rows, x = { it.place }, y = { it.other })
        )
        val stand = standOf(cartesianModel(webs).runs)
        val geometry = geometry()
        // Twenty stands 21.5 from the middle and sixty 64.5.
        assertEquals("one", nearestSeries(0, Polar(far = 30f, turn = 0f), geometry, stand))
        assertEquals("other", nearestSeries(0, Polar(far = 50f, turn = 0f), geometry, stand))
        assertEquals("one", nearestSeries(1, Polar(far = 5f, turn = 90f), geometry, stand), "the only one with a value")
        assertEquals("other", nearestSeries(2, Polar(far = 43f, turn = 180f), geometry, stand), "the one on top")
        assertNull(nearestSeries(7, Polar(far = 43f, turn = 0f), geometry, stand))
    }

    /**
     * Of the bars of a sector, the pointer is nearest the one whose part of the sector it is in; and of the bars of
     * a stack, the one whose stretch of the radius it is on.
     */
    @Test
    fun a_pointer_is_nearest_the_bar_it_is_on() {
        val geometry = geometry(RadialWords(four, banded = true))
        val beside = listOf(
            BarSeries("one", "One", rows, x = { it.place }, y = { it.one }),
            BarSeries("other", "Other", rows, x = { it.place }, y = { it.other })
        )
        val sideBySide = standOf(cartesianModel(beside).runs)
        // The first sector is the first quarter of the turn: its first half is the first series' bar.
        assertEquals("one", nearestSeries(0, Polar(far = 10f, turn = 20f), geometry, sideBySide))
        assertEquals("other", nearestSeries(0, Polar(far = 10f, turn = 70f), geometry, sideBySide))
        assertEquals("other", nearestSeries(0, Polar(far = 80f, turn = 70f), geometry, sideBySide), "past its end")
        assertEquals("one", nearestSeries(1, Polar(far = 10f, turn = 170f), geometry, sideBySide), "the only bar there")
        // The third sector is the third quarter of the turn, and its two bars have its two halves as well.
        val third = listOf(200f, 250f).map { nearestSeries(2, Polar(far = 10f, turn = it), geometry, sideBySide) }
        assertEquals(listOf("one", "other"), third)
        val stacked = beside.map { BarSeries(it.key, it.name, rows, it.x, it.y, stack = "all") }
        val onOneAnother = standOf(cartesianModel(stacked).runs)
        // Twenty and sixty of eighty: the first bar goes out to 21.5, the second from there to 86.
        assertEquals("one", nearestSeries(0, Polar(far = 10f, turn = 20f), geometry, onOneAnother))
        assertEquals("other", nearestSeries(0, Polar(far = 40f, turn = 20f), geometry, onOneAnother))
        assertEquals("other", nearestSeries(0, Polar(far = 40f, turn = 80f), geometry, onOneAnother), "one bar in all")
        assertEquals("one", nearestSeries(0, Polar(far = 21f, turn = 20f), geometry, onOneAnother), "to its very end")
    }

    private fun Float.near(): Float = round(this * 10f) / 10f
}
