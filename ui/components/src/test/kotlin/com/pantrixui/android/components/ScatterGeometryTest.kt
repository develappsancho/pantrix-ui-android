package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartReferenceBand
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.Extent
import com.pantrixui.android.components.chart.cartesian.PlotLines
import com.pantrixui.android.components.chart.cartesian.PlotMetrics
import com.pantrixui.android.components.chart.cartesian.valueScale
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.scatter.DrawnDot
import com.pantrixui.android.components.chart.scatter.ScatterAxes
import com.pantrixui.android.components.chart.scatter.ScatterAxesGiven
import com.pantrixui.android.components.chart.scatter.ScatterGeometry
import com.pantrixui.android.components.chart.scatter.ScatterSeries
import com.pantrixui.android.components.chart.scatter.ScatterWords
import com.pantrixui.android.components.chart.scatter.at
import com.pantrixui.android.components.chart.scatter.dotScale
import com.pantrixui.android.components.chart.scatter.lay
import com.pantrixui.android.components.chart.scatter.nearestDot
import com.pantrixui.android.components.chart.scatter.scatterGeometry
import com.pantrixui.android.components.chart.scatter.scatterModel
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * Where a scatter chart's parts are: the plot between its two axes of values, the room kept for large points, the
 * point a pointer is nearest, and where a mark lies.
 */
@RunWith(RobolectricTestRunner::class)
class ScatterGeometryTest {
    /** Six pixels to a letter and ten to a line. */
    private val measure: (String) -> IntSize = { IntSize(it.length * 6, 10) }
    private val metrics = PlotMetrics(labelGap = 4f, tickSpacing = 20f, reach = 5f)

    /** A hundred along and fifty up, written as whole numbers. */
    private val axes = ScatterAxes(
        x = { about, _ -> valueScale(Extent(0.0, 100.0), null, about, fromNought = false) },
        y = { about, _ -> valueScale(Extent(0.0, 50.0), null, about, fromNought = false) },
        writeX = { _, value -> "${value.toInt()}" },
        writeY = { _, value -> "${value.toInt()}" }
    )

    private fun geometry(
        words: ScatterWords = ScatterWords(),
        rtl: Boolean = false
    ): ScatterGeometry = scatterGeometry(IntSize(300, 200), words, metrics, rtl, measure, axes)

    /**
     * The plot has the room that is left: under it a line for the values along the chart, beside it the widest of
     * the values up it. Both axes are marked at round values, those along the chart twice as far apart.
     */
    @Test
    fun the_plot_stands_between_its_two_axes_of_values() {
        val geometry = geometry()
        assertEquals(Rect(16f, 5f, 295f, 186f), geometry.plot)
        assertEquals(listOf(0.0, 10.0, 20.0, 30.0, 40.0, 50.0), geometry.frame.scale.marks)
        assertEquals(listOf(0.0, 20.0, 40.0, 60.0, 80.0, 100.0), geometry.across.marks)
        assertEquals(listOf(16f, 71.8f, 127.6f, 183.4f, 239.2f, 295f), geometry.frame.xs.map { it.rounded() })
        assertEquals(listOf("0", "20", "40", "60", "80", "100"), geometry.frame.placeLabels.map { it.text })
        // Each value along the chart is written under its mark, and the last moved in to end inside the box.
        assertEquals(listOf(13f, 65.8f, 282f), geometry.frame.placeLabels.map { it.x.rounded() }.slice(listOf(0, 1, 5)))
        assertEquals(listOf(190f), geometry.frame.placeLabels.map { it.y }.distinct())
        val up = geometry.frame.valueLabels
        assertEquals(listOf("0", "10", "20", "30", "40", "50"), up.map { it.text })
        assertEquals(listOf(6f to 181f, 0f to 0f), listOf(up.first(), up.last()).map { it.x to it.y })
    }

    /** A point stands where its two values put it: nought at the plot's foot and where lines start. */
    @Test
    fun a_point_stands_where_its_two_values_put_it() {
        val geometry = geometry()
        assertEquals(Offset(16f, 186f), geometry.at(0.0, 0.0))
        assertEquals(Offset(295f, 5f), geometry.at(100.0, 50.0))
        assertEquals(Offset(155.5f, 95.5f), geometry.at(50.0, 25.0))
        // Laid out from the right, the values along the chart run from the right and those up it are at the right.
        val mirrored = geometry(rtl = true)
        assertEquals(Rect(5f, 5f, 284f, 186f), mirrored.plot)
        assertEquals(Offset(284f, 186f), mirrored.at(0.0, 0.0))
        assertEquals(Offset(5f, 5f), mirrored.at(100.0, 50.0))
        assertEquals(listOf(284f, 5f), listOf(mirrored.frame.xs.first(), mirrored.frame.xs.last()))
        assertEquals(288f, mirrored.frame.valueLabels.first().x)
    }

    /** The titles take their room, an axis that writes nothing leaves its room, and an axis may say its marks. */
    @Test
    fun the_words_about_the_plot_take_their_room() {
        val titled = geometry(ScatterWords(xTitle = "Dose", yTitle = "Effect"))
        assertEquals(Rect(30f, 5f, 295f, 172f), titled.plot)
        assertEquals("Dose" to 190f, titled.frame.placeTitle?.let { it.text to it.y })
        assertEquals("Effect" to 0f, titled.frame.valueTitle?.let { it.text to it.x })
        val bare = geometry(ScatterWords(xLabels = false, yLabels = false))
        assertEquals(Rect(5f, 5f, 295f, 195f), bare.plot)
        assertEquals(emptyList(), bare.frame.placeLabels + bare.frame.valueLabels)
        val told = geometry(ScatterWords(xMarks = 2, yMarks = 1))
        assertEquals(listOf(0.0, 50.0, 100.0) to listOf(0.0, 50.0), told.across.marks to told.frame.scale.marks)
        assertEquals(listOf(0.0, 100.0), geometry(ScatterWords(xMarks = 1)).across.marks, "one step where one is asked")
    }

    /**
     * A narrow plot marks fewer values along it, eighty apart at the least where those up it are forty apart; and
     * a box with no room for a plot has a plot of no height.
     */
    @Test
    fun a_narrow_plot_marks_fewer_values_along_it() {
        val narrow = scatterGeometry(IntSize(150, 200), ScatterWords(), metrics, rtl = false, measure, axes)
        assertEquals(Rect(16f, 5f, 145f, 186f), narrow.plot)
        assertEquals(listOf(0.0, 50.0, 100.0), narrow.across.marks, "three steps of forty would not have room")
        val flat = scatterGeometry(IntSize(300, 10), ScatterWords(), metrics, rtl = false, measure, axes)
        assertEquals(0f, flat.plot.height)
    }

    /**
     * An axis keeps room at its two ends for what a large point reaches past them: its round values stand that far
     * in from the plot's edges, and are the marks they would be with no room kept.
     */
    @Test
    fun an_axis_keeps_room_at_its_ends_for_a_large_point() {
        val round = valueScale(Extent(0.0, 100.0), null, 5, fromNought = false)
        assertEquals(round, dotScale(Extent(0.0, 100.0), null, 5, length = 200f, inset = 0f))
        val roomy = dotScale(Extent(0.0, 100.0), null, 5, length = 200f, inset = 20f)
        assertEquals(round.copy(room = 12.5), roomy, "the same axis, with twelve and a half kept past each end")
        assertEquals(listOf(20f, 100f, 180f), listOf(0.0, 50.0, 100.0).map { roomy.share(it) * 200f })
        assertEquals(listOf(0f, 1f), listOf(-12.5, 112.5).map { roomy.share(it) }, "the plot's two edges")
        // An axis too short for the room keeps none, and an axis says its own ends and whether it takes nought in.
        assertEquals(round, dotScale(Extent(0.0, 100.0), null, 5, length = 40f, inset = 20f))
        // A pixel of room is room, and so is what an axis a pixel longer than its two insets keeps.
        assertEquals(1.0, dotScale(Extent(0.0, 100.0), null, 5, length = 102f, inset = 1f).room)
        assertEquals(2000.0, dotScale(Extent(0.0, 100.0), null, 5, length = 41f, inset = 20f).room)
        val named = dotScale(Extent(0.0, 100.0), ChartAxis(min = 3.0, max = 5.0), 4, length = 120f, inset = 10f)
        assertEquals(listOf(3.0, 5.0, 0.2), listOf(named.least, named.most, named.room.rounded()))
        assertEquals(listOf(3.0, 3.5, 4.0, 4.5, 5.0), named.marks)
        assertEquals(40.0, dotScale(Extent(40.0, 90.0), null, 5, 100f, 0f).least)
        assertEquals(0.0, dotScale(Extent(40.0, 90.0), ChartAxis(startFromZero = true), 5, 100f, 0f).least)
    }

    /**
     * What a chart's axes say of its lines and of the words about it: both grids and a line under the plot unless
     * they say otherwise, and nothing of an axis that is not given.
     */
    @Test
    fun the_axes_say_which_lines_are_drawn_and_what_is_written() {
        val plain = ScatterAxesGiven(ChartAxis(), ChartAxis(), null)
        assertEquals(PlotLines(valueGrid = true, placeGrid = true, placeLine = true, valueLine = false), plain.lines)
        assertEquals(ScatterWords(), plain.words)
        val own = ScatterAxesGiven(
            x = ChartAxis(title = "Dose", labels = false, line = false, grid = false, ticks = 3),
            y = ChartAxis(title = "Effect", line = true, grid = false, ticks = 2),
            size = null
        )
        assertEquals(PlotLines(valueGrid = false, placeGrid = false, placeLine = false, valueLine = true), own.lines)
        val words = ScatterWords(xLabels = false, xTitle = "Dose", yTitle = "Effect", xMarks = 3, yMarks = 2)
        assertEquals(words, own.words)
        val none = ScatterAxesGiven(null, null, null)
        assertEquals(PlotLines(valueGrid = false, placeGrid = false, placeLine = false, valueLine = false), none.lines)
        assertEquals(ScatterWords(xLabels = false, yLabels = false), none.words)
    }

    private val runs = scatterModel(
        listOf(ScatterSeries("a", "A", List(4) { it }, x = { it }, y = { it }))
    ).runs

    private fun dot(
        index: Int,
        center: Offset,
        radius: Float
    ): DrawnDot = DrawnDot(checkNotNull(runs.at(ChartSelection(index, "a"))), center, radius)

    /**
     * A pointer points at the point whose edge is nearest, of those near enough; on several at once, at the
     * smallest; and of two as near and as large, at the one whose middle is nearer.
     */
    @Test
    fun a_pointer_points_at_the_nearest_point() {
        val small = dot(0, Offset(100f, 100f), radius = 4f)
        val large = dot(1, Offset(110f, 100f), radius = 30f)
        val far = dot(2, Offset(200f, 100f), radius = 4f)
        val all = listOf(large, small, far)
        assertEquals(small, nearestDot(Offset(101f, 100f), all, slack = 8f), "the smallest of those it is on")
        assertEquals(large, nearestDot(Offset(120f, 110f), all, slack = 8f))
        assertEquals(far, nearestDot(Offset(190f, 100f), all, slack = 8f), "six from its edge")
        assertNull(nearestDot(Offset(170f, 100f), all, slack = 8f), "more than the slack from every edge")
        assertEquals(far, nearestDot(Offset(188f, 100f), all, slack = 8f), "just the slack from its edge")
        assertNull(nearestDot(Offset(100f, 100f), emptyList(), slack = 8f))
        // Two as large, the pointer off both: the one whose edge is nearer.
        val left = dot(0, Offset(100f, 100f), radius = 4f)
        val right = dot(3, Offset(120f, 100f), radius = 4f)
        assertEquals(right, nearestDot(Offset(111f, 100f), listOf(left, right), slack = 8f))
        // On both of two as large: the one whose middle is nearer.
        val near = dot(3, Offset(103f, 100f), radius = 4f)
        assertEquals(near, nearestDot(Offset(102f, 100f), listOf(left, near), slack = 8f))
        // Off both of a small one and a large one: the one whose edge is nearer, though its middle is further.
        val wide = dot(1, Offset(143f, 100f), radius = 30f)
        assertEquals(wide, nearestDot(Offset(110f, 100f), listOf(left, wide), slack = 8f), "three from its edge")
        // On a large one and half a pixel off a small one: the one it is on.
        val under = dot(1, Offset(114.5f, 100f), radius = 30f)
        assertEquals(under, nearestDot(Offset(104.5f, 100f), listOf(left, under), slack = 8f))
    }

    /**
     * A mark at a value up the chart lies across the plot, and one at a value along it up the plot; a band goes
     * between two values, or from the one it names to the end of the axis, and no further than the axis.
     */
    @Test
    fun a_mark_lies_at_the_values_it_names() {
        val geometry = geometry()
        val across = assertNotNull(geometry.lay(ChartReferenceLine(y = 25)))
        assertEquals(Rect(16f, 95.5f, 295f, 95.5f) to true, across.room to across.across)
        val up = assertNotNull(geometry.lay(ChartReferenceLine(x = 50)))
        assertEquals(Rect(155.5f, 5f, 155.5f, 186f) to false, up.room to up.across)
        assertEquals(Rect(295f, 5f, 295f, 186f), geometry.lay(ChartReferenceLine(x = 100.0))?.room)
        assertEquals(Rect(16f, 5f, 16f, 186f), geometry.lay(ChartReferenceLine(x = 0))?.room, "at the axis' very start")
        val bands = listOf(
            ChartReferenceBand(x1 = 20, x2 = 60) to Rect(72f, 5f, 183f, 186f),
            ChartReferenceBand(x1 = 60, x2 = 20) to Rect(72f, 5f, 183f, 186f),
            ChartReferenceBand(x1 = 80) to Rect(239f, 5f, 295f, 186f),
            ChartReferenceBand(x2 = 20) to Rect(16f, 5f, 72f, 186f),
            ChartReferenceBand(x1 = -50, x2 = 500) to Rect(16f, 5f, 295f, 186f),
            ChartReferenceBand(y1 = 10, y2 = 20) to Rect(16f, 114f, 295f, 150f)
        )
        bands.forEach { (band, room) -> assertEquals(room, geometry.lay(band)?.room, "$band") }
        assertEquals(listOf(false, true), listOf(bands[0], bands[5]).map { geometry.lay(it.first)?.across })
        // A value the axis does not reach, and what is no value at all, have no place.
        val none = listOf(
            ChartReferenceLine(x = 150),
            ChartReferenceLine(x = -1),
            ChartReferenceLine(x = "Mar"),
            ChartReferenceBand(x1 = "Jun", x2 = 60),
            ChartReferenceBand(x1 = 20, x2 = "Aug")
        )
        none.forEach { mark -> assertNull(geometry.lay(mark), "$mark") }
        // Laid out from the right a band from a value on goes to the plot's left.
        assertEquals(Rect(5f, 5f, 61f, 186f), geometry(rtl = true).lay(ChartReferenceBand(x1 = 80))?.room)
    }

    /**
     * Where the axes keep room past their ends, a band that goes on to the end of an axis goes on to the plot's
     * edge, along the chart and up it alike, and a line stands in the room too.
     */
    @Test
    fun a_band_to_the_end_of_an_axis_reaches_the_plot_s_edge() {
        val roomy = ScatterAxes(
            x = { about, length -> dotScale(Extent(0.0, 100.0), null, about, length, inset = 27.9f) },
            y = { about, length -> dotScale(Extent(0.0, 50.0), null, about, length, inset = 18.1f) },
            writeX = { _, value -> "${value.toInt()}" },
            writeY = { _, value -> "${value.toInt()}" }
        )
        val geometry = scatterGeometry(IntSize(300, 200), ScatterWords(), metrics, rtl = false, measure, roomy)
        // A tenth of each axis' length is room at each of its ends: nought stands that far in.
        assertEquals(Offset(43.9f, 167.9f), geometry.at(0.0, 0.0).let { Offset(it.x.rounded(), it.y.rounded()) })
        assertEquals(Rect(156f, 5f, 295f, 186f), geometry.lay(ChartReferenceBand(x1 = 50))?.room)
        assertEquals(Rect(16f, 5f, 156f, 186f), geometry.lay(ChartReferenceBand(x2 = 50))?.room)
        assertEquals(Rect(16f, 5f, 295f, 96f), geometry.lay(ChartReferenceBand(y1 = 25))?.room)
        assertEquals(Rect(16f, 96f, 295f, 186f), geometry.lay(ChartReferenceBand(y2 = 25))?.room)
        assertNotNull(geometry.lay(ChartReferenceLine(x = -5)), "a line in the room past the axis' end")
        assertNull(geometry.lay(ChartReferenceLine(x = -15)), "and none past the plot's edge")
    }

    private fun Float.rounded(): Float = kotlin.math.round(this * 10f) / 10f

    private fun Double.rounded(): Double = kotlin.math.round(this * 10.0) / 10.0
}
