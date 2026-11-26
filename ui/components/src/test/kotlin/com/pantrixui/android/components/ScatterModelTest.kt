package com.pantrixui.android.components

import androidx.compose.ui.graphics.Color
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.wholeOf
import com.pantrixui.android.components.chart.scatter.DotSizes
import com.pantrixui.android.components.chart.scatter.ScatterAt
import com.pantrixui.android.components.chart.scatter.ScatterDot
import com.pantrixui.android.components.chart.scatter.ScatterSeries
import com.pantrixui.android.components.chart.scatter.at
import com.pantrixui.android.components.chart.scatter.beside
import com.pantrixui.android.components.chart.scatter.endOf
import com.pantrixui.android.components.chart.scatter.inSeries
import com.pantrixui.android.components.chart.scatter.scatterModel
import com.pantrixui.android.components.chart.scatter.shapeIn
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * A scatter chart's series as they are read: which rows are points, how large a bubble is, which point a selection
 * names, and where the arrow keys go from a point.
 */
@RunWith(RobolectricTestRunner::class)
class ScatterModelTest {
    private class Row(
        val x: Number?,
        val y: Number?,
        val size: Number? = null,
        val name: String? = null
    )

    private fun series(
        key: String,
        rows: List<Row>,
        sized: Boolean = false
    ): ScatterSeries<Row> = ScatterSeries(
        key = key,
        name = key.uppercase(),
        data = rows,
        x = { it.x },
        y = { it.y },
        size = if (sized) ({ it.size }) else null,
        label = { it.name }
    )

    /** A row is a point where it has a number for both of its places; it keeps its place among the rows. */
    @Test
    fun a_row_with_two_numbers_is_a_point() {
        val rows = listOf(
            Row(1, 2.5, size = 4, name = "first"),
            Row(null, 3),
            Row(2, null),
            Row(Double.NaN, 1),
            Row(3, Double.POSITIVE_INFINITY),
            Row(4L, 5f, size = Double.NaN)
        )
        val dots = scatterModel(listOf(series("a", rows, sized = true))).runs.single().dots
        assertEquals(
            listOf(ScatterDot(0, 1.0, 2.5, 4.0, "first"), ScatterDot(5, 4.0, 5.0, null, null)),
            dots
        )
        // A series that gives no sizes has points with none, whatever its rows hold.
        assertEquals(listOf(null), scatterModel(listOf(series("a", rows.take(1)))).runs.single().dots.map { it.size })
    }

    @Test
    fun series_built_from_the_same_parts_are_equal() {
        val rows = listOf(Row(1, 2))
        val x: (Row) -> Number? = { it.x }
        val y: (Row) -> Number? = { it.y }
        val one = ScatterSeries("a", "A", rows, x, y)
        assertEquals(one, one)
        assertEquals(one, ScatterSeries("a", "A", rows, x, y))
        assertEquals(one.hashCode(), ScatterSeries("a", "A", rows, x, y).hashCode())
        val others = listOf(
            ScatterSeries("b", "A", rows, x, y),
            ScatterSeries("a", "B", rows, x, y),
            ScatterSeries("a", "A", rows + rows, x, y),
            ScatterSeries("a", "A", rows, y, y),
            ScatterSeries("a", "A", rows, x, x),
            ScatterSeries("a", "A", rows, x, y, size = { 1 }),
            ScatterSeries("a", "A", rows, x, y, label = { "name" }),
            ScatterSeries("a", "A", rows, x, y, color = Color.Red),
            ScatterSeries("a", "A", rows, x, y, marker = ChartMarker.Square)
        )
        others.forEach { other -> assertNotEquals(one, other) }
        assertNotEquals<Any>(one, "a")
        assertEquals("ScatterSeries(key=a, name=A, points=1)", one.toString())
    }

    @Test
    fun two_series_with_one_key_are_refused() {
        val twice = listOf(series("a", emptyList()), series("b", emptyList()), series("a", emptyList()))
        val refused = assertFailsWith<IllegalArgumentException> { scatterModel(twice) }
        assertTrue("[a]" in refused.message.orEmpty(), "the refusal names the key: ${refused.message}")
    }

    /** The largest size is the most of the sizes over nought, of every series; nought where there is none. */
    @Test
    fun the_largest_size_is_the_most_of_every_series() {
        val small = series("a", listOf(Row(1, 1, size = 4), Row(2, 2, size = -9)), sized = true)
        val large = series("b", listOf(Row(1, 1, size = 16), Row(2, 2, size = null)), sized = true)
        assertEquals(16.0, scatterModel(listOf(small, large)).largest)
        assertEquals(0.0, scatterModel(listOf(series("a", listOf(Row(1, 1, size = -2)), sized = true))).largest)
        assertEquals(0.0, scatterModel(emptyList()).largest)
        // Sizes that are all less than one are sizes as any others are.
        val shares = series("a", listOf(Row(1, 1, size = 0.25), Row(2, 2, size = 0.5)), sized = true)
        assertEquals(0.5, scatterModel(listOf(shares)).largest)
    }

    /**
     * A point with no size is a mark. A bubble's area is its size's share of the largest: a quarter of the size is
     * half the width. One with no size, with none over nought, or too small to see is the smallest bubble, and one
     * past the largest the largest.
     */
    @Test
    fun a_bubble_s_area_is_its_share_of_the_largest() {
        val sizes = DotSizes(marker = 8f, least = 10f, most = 40f, largest = 100.0)
        assertEquals(8f, sizes.across(sized = false, size = 100.0))
        assertEquals(listOf(40f, 20f, 10f), listOf(100.0, 25.0, 1.0).map { sizes.across(sized = true, size = it) })
        assertTrue(abs(sizes.across(sized = true, size = 50.0) - 28.28f) < 0.01f, "half the size, half the area")
        assertEquals(listOf(10f, 10f, 10f), listOf(null, 0.0, -4.0).map { sizes.across(sized = true, size = it) })
        assertEquals(40f, sizes.across(sized = true, size = 400.0))
        // A chart whose sizes come to nothing has the smallest bubble for each.
        assertEquals(10f, sizes.copy(largest = 0.0).across(sized = true, size = 5.0))
        // Sizes that are shares of one are sized as any others are: the largest of them is the largest bubble.
        val shares = sizes.copy(largest = 0.5)
        assertEquals(listOf(40f, 20f), listOf(0.5, 0.125).map { shares.across(sized = true, size = it) })
    }

    /** A bubble is a circle whatever its series' mark is, and so is a point whose series names no mark. */
    @Test
    fun a_bubble_is_a_circle() {
        val rows = listOf(Row(1, 1, size = 2))
        val shapes = listOf(
            ScatterSeries("a", "A", rows, { it.x }, { it.y }, marker = ChartMarker.Square),
            ScatterSeries("b", "B", rows, { it.x }, { it.y }, size = { it.size }, marker = ChartMarker.Square),
            ScatterSeries("c", "C", rows, { it.x }, { it.y }, marker = ChartMarker.None)
        ).let { scatterModel(it).runs.map { run -> run.shapeIn(patterns = false) } }
        assertEquals(listOf(ChartMarker.Square, ChartMarker.Circle, ChartMarker.Circle), shapes)
    }

    /** A whole number is one of whatever kind; a fraction, a number past counting and what is no number are none. */
    @Test
    fun a_place_is_a_whole_number_of_whatever_kind() {
        assertEquals(listOf<Int?>(2, 2, 2, 3, 0, -1), listOf<Any>(2, 2.0, 2L, 3f, -0.0, -1).map(::wholeOf))
        val none = listOf<Any?>(2.5, Double.NaN, Double.POSITIVE_INFINITY, 4_294_967_298L, "2", null)
        assertEquals(List(none.size) { null }, none.map(::wholeOf))
    }

    /** A selection names a point by its row's place and its series' key, among the series that are drawn. */
    @Test
    fun a_selection_names_a_point_by_its_row_and_its_series() {
        val runs = scatterModel(
            listOf(series("a", listOf(Row(1, 1), Row(null, 2), Row(3, 3))), series("b", listOf(Row(5, 5))))
        ).runs
        val third = ScatterDot(2, 3.0, 3.0, null, null)
        assertEquals(third, runs.at(ChartSelection(2, "a"))?.dot)
        assertEquals(third, runs.at(ChartSelection(2.0, "a"))?.dot, "a place is a whole number of whatever kind")
        assertSame(runs[1], runs.at(ChartSelection(0, "b"))?.run)
        assertEquals(ChartSelection(2, "a"), runs.at(ChartSelection(2L, "a"))?.selection)
        val none = listOf(
            ChartSelection(1, "a"),
            ChartSelection(3, "a"),
            ChartSelection(0, "c"),
            ChartSelection(0),
            ChartSelection("0", "a"),
            ChartSelection(0.5, "a"),
            null
        )
        assertEquals(List(none.size) { null }, none.map(runs::at))
        // A series the legend has taken out is none of the series that are drawn.
        assertNull(runs.drop(1).at(ChartSelection(0, "a")))
    }

    private val two = scatterModel(
        listOf(
            // Along the chart: (1, 9), (2, 1), (2, 4), (7, 0).
            series("a", listOf(Row(2, 4), Row(7, 0), Row(1, 9), Row(2, 1))),
            series("empty", listOf(Row(null, 1))),
            series("b", listOf(Row(0, 0), Row(6, 1), Row(2, 5)))
        )
    ).runs

    private fun dot(
        key: String,
        index: Int
    ): ScatterAt = checkNotNull(two.at(ChartSelection(index, key)))

    /**
     * The arrows along the chart go through a series' points as they stand along it, and of two at one place the
     * lower first; they stop at the series' first and last. From no point they go to the first point of the first
     * series that has any, or back to its last.
     */
    @Test
    fun the_arrows_along_go_through_a_series_as_its_points_stand() {
        val onwards = generateSequence(two.beside(null, 1)) { at -> two.beside(at, 1).takeIf { it != at } }
        assertEquals(listOf(2, 3, 0, 1), onwards.map { it.dot.index }.toList())
        assertEquals(dot("a", 2), two.beside(dot("a", 2), -1), "no further back than the first")
        assertEquals(dot("a", 3), two.beside(dot("a", 0), -1))
        assertEquals(dot("a", 1), two.beside(null, -1), "from no point, back is the last")
        assertEquals(dot("b", 2), two.beside(dot("b", 0), 1), "in the series it is of")
        assertNull(two.take(0).beside(null, 1))
        assertNull(two.subList(1, 2).beside(null, 1), "a series with no point has none to go to")
    }

    /** Home and End go to the first and the last point of the series, and from no point of the first series. */
    @Test
    fun home_and_end_go_to_the_ends_of_the_series() {
        assertEquals(dot("b", 0), two.endOf(dot("b", 2), last = false))
        assertEquals(dot("b", 1), two.endOf(dot("b", 2), last = true))
        assertEquals(dot("a", 2), two.endOf(null, last = false))
        assertEquals(dot("a", 1), two.endOf(null, last = true))
        assertNull(two.subList(1, 2).endOf(null, last = true))
    }

    /**
     * The arrows up and down go to the series after and before, past one that has no points, and there to the
     * point nearest the one they come from; at the first series and the last they stay.
     */
    @Test
    fun the_arrows_up_and_down_go_to_the_nearest_point_of_the_next_series() {
        val way = { one: ScatterDot, other: ScatterDot -> abs((one.x - other.x).toFloat()) }
        assertEquals(dot("b", 1), two.inSeries(dot("a", 1), 1, way), "seven is nearest six")
        assertEquals(dot("b", 2), two.inSeries(dot("a", 0), 1, way), "two is nearest two")
        assertEquals(dot("a", 1), two.inSeries(dot("b", 1), -1, way))
        assertEquals(dot("b", 1), two.inSeries(dot("b", 1), 1, way), "no series after the last")
        assertEquals(dot("a", 0), two.inSeries(dot("a", 0), -1, way), "and none before the first")
        assertEquals(dot("a", 2), two.inSeries(null, 1, way), "from no point, where the arrows along go")
        assertEquals(dot("a", 1), two.inSeries(null, -1, way))
    }
}
