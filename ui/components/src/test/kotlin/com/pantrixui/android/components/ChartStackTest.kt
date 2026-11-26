package com.pantrixui.android.components

import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartYAxis
import com.pantrixui.android.components.chart.cartesian.Extent
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.SeriesRun
import com.pantrixui.android.components.chart.cartesian.WHOLE
import com.pantrixui.android.components.chart.cartesian.barSlots
import com.pantrixui.android.components.chart.cartesian.cartesianModel
import com.pantrixui.android.components.chart.cartesian.extentOf
import com.pantrixui.android.components.chart.cartesian.inStackOrder
import com.pantrixui.android.components.chart.cartesian.levelsOf
import com.pantrixui.android.components.chart.cartesian.standOf
import com.pantrixui.android.components.chart.cartesian.standsBehind
import com.pantrixui.android.components.chart.common.Swatch
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

/**
 * How the series of a chart stand in its plot, by themselves on nought or on one another in a stack, and which bar
 * of a place each series of bars has: what is worked out before a bar or a stacked area is drawn.
 */
@RunWith(RobolectricTestRunner::class)
class ChartStackTest {
    private fun bars(
        key: String,
        values: List<Number?>,
        stack: String? = null,
        axis: ChartYAxis = ChartYAxis.First
    ): ChartSeries {
        val rows = values.withIndex().toList()
        return BarSeries(key, key, rows, { it.index }, { it.value }, stack = stack, axis = axis)
    }

    private fun line(
        key: String,
        values: List<Number?>,
        stack: String? = null
    ): ChartSeries = LineSeries(key, key, values.withIndex().toList(), { it.index }, { it.value }, stack = stack)

    private fun runs(vararg series: ChartSeries): List<SeriesRun> = cartesianModel(series.toList()).runs

    /** A series in no stack stands on nought, whatever is drawn beside it, and every end of it is its own. */
    @Test
    fun a_series_by_itself_stands_on_nought() {
        val (alone, other) = levelsOf(runs(bars("a", listOf(3, null, -2)), bars("b", listOf(5, 5, 5))))
        assertEquals(listOf(0.0, 0.0, 0.0), alone.from)
        assertEquals(listOf(3.0, null, -2.0), alone.to)
        assertEquals(listOf(true, true, true), alone.outer)
        assertEquals(listOf(5.0, 5.0, 5.0), other.to)
        assertEquals("a", alone.run.series.key)
    }

    /** The series of a stack stand on one another in the order they are given, and the last is the stack's end. */
    @Test
    fun the_series_of_a_stack_stand_on_one_another() {
        val stacked = runs(
            bars("a", listOf(1, 2, 3), stack = "s"),
            bars("b", listOf(10, 20, 30), stack = "s"),
            bars("c", listOf(100, 200, 300), stack = "s")
        )
        val (a, b, c) = levelsOf(stacked)
        assertEquals(listOf(0.0, 0.0, 0.0) to listOf<Double?>(1.0, 2.0, 3.0), a.from to a.to)
        assertEquals(listOf(1.0, 2.0, 3.0) to listOf<Double?>(11.0, 22.0, 33.0), b.from to b.to)
        assertEquals(listOf(11.0, 22.0, 33.0) to listOf<Double?>(111.0, 222.0, 333.0), c.from to c.to)
        assertEquals(listOf(false, false, true), listOf(a, b, c).map { it.outer.all { end -> end } })
        assertEquals(listOf(true, true, false), listOf(a, b, c).map { it.outer.none { end -> end } })
    }

    /**
     * Over nought a stack goes up and under it down, each side by itself: a value under nought stands under the
     * others of its stack that are, and takes nothing from those over it.
     */
    @Test
    fun under_nought_a_stack_goes_down_by_itself() {
        val stacked = runs(
            bars("a", listOf(5, -5, 5), stack = "s"),
            bars("b", listOf(-3, -3, 3), stack = "s"),
            bars("c", listOf(2, 2, -2), stack = "s")
        )
        val (a, b, c) = levelsOf(stacked)
        assertEquals(listOf<Double?>(5.0, -5.0, 5.0), a.to)
        assertEquals(listOf(0.0, -5.0, 5.0) to listOf<Double?>(-3.0, -8.0, 8.0), b.from to b.to)
        assertEquals(listOf(5.0, 0.0, 0.0) to listOf<Double?>(7.0, 2.0, -2.0), c.from to c.to)
        // The end of a side is the last series that goes that way: each side of nought has its own.
        assertEquals(listOf(false, false, false), a.outer)
        assertEquals(listOf(true, true, true), b.outer)
        assertEquals(listOf(true, true, true), c.outer)
    }

    /** A row with no value and a value of nought take a stack nowhere, and are the end of nothing. */
    @Test
    fun no_value_and_nought_take_a_stack_nowhere() {
        val stacked = runs(
            bars("a", listOf(1, null, 0), stack = "s"),
            bars("b", listOf(2, 2, 2), stack = "s"),
            bars("c", listOf(0, null, 0), stack = "s")
        )
        val (a, b, c) = levelsOf(stacked)
        assertEquals(listOf<Double?>(1.0, null, 0.0), a.to)
        assertEquals(listOf(1.0, 0.0, 0.0) to listOf<Double?>(3.0, 2.0, 2.0), b.from to b.to)
        assertEquals(listOf(3.0, 2.0, 2.0) to listOf<Double?>(3.0, null, 2.0), c.from to c.to)
        // What is over the second series is nought or nothing: its end is the stack's.
        assertEquals(listOf(true, true, true), b.outer)
        assertEquals(false, a.outer[0])
        // A value however small is not nought: half of one on top of a series takes the stack's end from it.
        val (under, small) = levelsOf(runs(bars("a", listOf(0.4, -0.4), "s"), bars("b", listOf(0.5, -0.5), "s")))
        assertEquals(listOf(false, false) to listOf(true, true), under.outer to small.outer)
    }

    /** Two stacks and a series in none stand apart: each stack on nought, and the series by itself. */
    @Test
    fun stacks_stand_apart_from_one_another() {
        val mixed = runs(
            bars("a", listOf(1, 1), stack = "x"),
            bars("b", listOf(10, 10), stack = "y"),
            bars("c", listOf(2, 2), stack = "x"),
            bars("d", listOf(7, 7)),
            line("e", listOf(20, 20), stack = "y")
        )
        assertEquals(
            listOf(0.0 to 1.0, 0.0 to 10.0, 1.0 to 3.0, 0.0 to 7.0, 10.0 to 30.0),
            levelsOf(mixed).map { it.from.first() to it.to.first() }
        )
    }

    /** Values that are on their way are stacked as they are at the moment, not as they will be. */
    @Test
    fun values_on_their_way_are_stacked_as_they_are() {
        val stacked = runs(bars("a", listOf(10, 10), stack = "s"), bars("b", listOf(4, 4), stack = "s"))
        val (a, b) = levelsOf(stacked, values = listOf(listOf(5.0, 0.0), listOf(4.0, null)))
        assertEquals(listOf<Double?>(5.0, 0.0), a.to)
        assertEquals(listOf(5.0, 0.0) to listOf<Double?>(9.0, null), b.from to b.to)
    }

    /**
     * A tooltip reads a stack as it is seen, from the top down, under nought last; a series by itself stays where it
     * is given, and the stack stands where its first series is given.
     */
    @Test
    fun a_stack_is_read_from_the_top_down() {
        val stand = standOf(
            runs(
                bars("a", listOf(10, 10), stack = "s"),
                bars("alone", listOf(5, 5)),
                bars("b", listOf(-4, 20), stack = "s"),
                bars("c", listOf(6, 30), stack = "s")
            )
        )
        val keys = listOf("a", "alone", "b", "c")
        assertEquals(listOf("c", "a", "b", "alone"), stand.inStackOrder(keys, 0) { it })
        assertEquals(listOf("c", "b", "a", "alone"), stand.inStackOrder(keys, 1) { it })
        assertEquals(listOf("alone", "b"), stand.inStackOrder(listOf("alone", "b"), 0) { it })
        assertEquals(listOf("b", "a"), stand.inStackOrder(listOf("b", "a"), 1) { it })
    }

    /** Two stacks of one name on two axes are two stacks, each read by itself where its first series is given. */
    @Test
    fun a_stack_of_each_axis_is_read_by_itself() {
        val stand = standOf(
            runs(
                bars("a", listOf(1), stack = "s"),
                bars("b", listOf(1), stack = "s", axis = ChartYAxis.Second),
                bars("c", listOf(1), stack = "s"),
                bars("d", listOf(1), stack = "s", axis = ChartYAxis.Second)
            )
        )
        assertEquals(listOf("c", "a", "d", "b"), stand.inStackOrder(listOf("a", "b", "c", "d"), 0) { it })
    }

    /** The axis is made for what the series come to: a stack's sum, and not its largest part. */
    @Test
    fun the_extent_of_a_stack_is_what_it_comes_to() {
        val stacked = runs(bars("a", listOf(10, 30), stack = "s"), bars("b", listOf(5, -20), stack = "s"))
        assertEquals(Extent(least = -20.0, most = 30.0), extentOf(stacked))
        val up = runs(bars("a", listOf(10, 30), stack = "s"), bars("b", listOf(5, 20), stack = "s"))
        assertEquals(Extent(least = 10.0, most = 50.0), extentOf(up))
        val apart = runs(bars("a", listOf(10, 30)), bars("b", listOf(5, 20)))
        assertEquals(Extent(least = 5.0, most = 30.0), extentOf(apart))
        assertNull(extentOf(runs(bars("a", listOf(null, null), stack = "s"))))
    }

    /**
     * Each stack of bars has one bar at a place, and each series of bars that is in no stack one of its own, in the
     * order the chart has them. A line has none.
     */
    @Test
    fun each_stack_and_each_series_by_itself_has_a_bar_of_its_own() {
        val mixed = runs(
            bars("a", listOf(1)),
            bars("b", listOf(1), stack = "x"),
            line("l", listOf(1), stack = "x"),
            bars("c", listOf(1), stack = "x"),
            bars("d", listOf(1)),
            bars("e", listOf(1), stack = "y")
        )
        val slots = barSlots(mixed)
        assertEquals(listOf(0, 1, null, 1, 2, 3), listOf("a", "b", "l", "c", "d", "e").map(slots::of))
        assertEquals(4, slots.count)
        // With the first series out of sight the others move up: the bars of a place are those that are drawn.
        val without = barSlots(mixed.drop(1))
        assertEquals(listOf(null, 0, 0, 1, 2), listOf("a", "b", "c", "d", "e").map(without::of))
        assertEquals(3, without.count)
        assertEquals(0, barSlots(runs(line("l", listOf(1)))).count)
    }

    /**
     * A series of bars behind the others has the whole of a place's bars and takes none of them from the others,
     * wherever it is among the chart's series. A series behind is in no stack.
     */
    @Test
    fun a_series_behind_the_others_has_the_whole_of_a_place_s_bars() {
        val behind = BarSeries("v", "v", listOf(1), { 0 }, { it }, behind = true)
        val slots = barSlots(runs(bars("a", listOf(1)), behind, bars("b", listOf(1))))
        assertEquals(listOf(0, WHOLE, 1), listOf("a", "v", "b").map(slots::of))
        assertEquals(2, slots.count)
        assertEquals(0, barSlots(runs(behind)).count)
        assertEquals(listOf(true, false), listOf(behind, bars("a", listOf(1))).map { it.standsBehind })
        assertFailsWith<IllegalArgumentException> {
            BarSeries("v", "v", listOf(1), { 0 }, { it }, stack = "s", behind = true)
        }
    }

    /** A series of bars is what it was built from, its stack with it, and is shown in a legend as a patch. */
    @Test
    fun a_series_of_bars_is_what_it_was_built_from() {
        val rows = listOf("Jan" to 1, "Feb" to 2)
        val x: (Pair<String, Int>) -> Any = { it.first }
        val y: (Pair<String, Int>) -> Number? = { it.second }
        val one = BarSeries("a", "A", rows, x, y)
        assertEquals(one, BarSeries("a", "A", rows, x, y))
        assertEquals(one.hashCode(), BarSeries("a", "A", rows, x, y).hashCode())
        assertNotEquals(one, BarSeries("a", "A", rows, x, y, stack = "s"))
        assertNotEquals(one, BarSeries("a", "A", rows, x, y, behind = true))
        assertNotEquals(one, BarSeries("b", "A", rows, x, y))
        assertNotEquals<Any>(one, LineSeries("a", "A", rows, x, y))
        assertEquals("BarSeries(key=a, name=A, points=2)", one.toString())
        assertEquals(Swatch(patch = true), one.swatch)
        assertNotEquals(LineSeries("a", "A", rows, x, y), LineSeries("a", "A", rows, x, y, stack = "s"))
        assertEquals(listOf<Double?>(1.0, 2.0), cartesianModel(listOf(one)).runs.single().values)
    }
}
