package com.pantrixui.android.components

import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxes
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartYAxis
import com.pantrixui.android.components.chart.cartesian.Extent
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.SeriesRun
import com.pantrixui.android.components.chart.cartesian.ValueScale
import com.pantrixui.android.components.chart.cartesian.barSlots
import com.pantrixui.android.components.chart.cartesian.cartesianModel
import com.pantrixui.android.components.chart.cartesian.extentOf
import com.pantrixui.android.components.chart.cartesian.levelsOf
import com.pantrixui.android.components.chart.cartesian.valueScale
import com.pantrixui.android.components.chart.cartesian.valueScaleBeside
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A chart's second axis of values: the scale that is made for it beside the first, on the first's lines, and what
 * the series that are read by it share with the others and what they do not.
 */
@RunWith(RobolectricTestRunner::class)
class ChartAxesTest {
    /** The first axis of the tests: nought to four hundred by hundreds, five marks and four steps. */
    private val hundreds = valueScale(Extent(0.0, 400.0), null, about = 4, fromNought = false)

    private fun beside(
        least: Double,
        most: Double,
        first: ValueScale = hundreds,
        axis: ChartAxis? = null,
        fromNought: Boolean = false
    ): ValueScale = valueScaleBeside(first, Extent(least, most), axis, fromNought)

    private fun bars(
        key: String,
        values: List<Number?>,
        stack: String? = null,
        axis: ChartYAxis = ChartYAxis.First
    ): ChartSeries {
        val rows = values.withIndex().toList()
        return BarSeries(key, key, rows, { it.index }, { it.value }, stack = stack, axis = axis)
    }

    private fun runs(vararg series: ChartSeries): List<SeriesRun> = cartesianModel(series.toList()).runs

    /** [scale] has [marks], to what a Double's sums leave, and stands them where [first]'s marks stand. */
    private fun assertOnTheLines(
        marks: List<Double>,
        scale: ValueScale,
        first: ValueScale = hundreds
    ) {
        assertEquals(marks.size, scale.marks.size, "the marks of $scale")
        marks.zip(scale.marks).forEach { (said, has) ->
            assertTrue(abs(said - has) < HAIR, "$scale has $has for $said")
        }
        first.marks.zip(scale.marks).forEach { (line, mark) ->
            assertTrue(abs(first.share(line) - scale.share(mark)) < A_SHARE, "$mark of $scale at the line of $line")
        }
    }

    /**
     * A second axis has as many marks as the first, at the first's lines, and round values at them: its ends go out
     * as far as that takes, and its step is one, two or five of a power of ten.
     */
    @Test
    fun a_second_axis_has_round_values_at_the_first_axis_lines() {
        // A share between 0.12 and 0.48 beside four steps: tenths, from one to five of them.
        val shares = beside(0.12, 0.48)
        assertOnTheLines(listOf(0.1, 0.2, 0.3, 0.4, 0.5), shares)
        assertTrue(abs(shares.least - 0.1) < HAIR && abs(shares.most - 0.5) < HAIR && abs(shares.step - 0.1) < HAIR)
        // Values that end on round ones stay where they are; others go out to the next.
        assertEquals(listOf(0.0, 20.0, 40.0, 60.0, 80.0), beside(0.0, 80.0).marks)
        assertEquals(listOf(0.0, 2.0, 4.0, 6.0, 8.0), beside(0.0, 7.0).marks)
        assertEquals(listOf(1200.0, 1400.0, 1600.0, 1800.0, 2000.0), beside(1240.0, 1950.0).marks)
        // On both sides of nought the foot goes down to a round value and the top up from it, a step at a time.
        val across = beside(-30.0, 80.0)
        assertEquals(listOf(-50.0, 0.0, 50.0, 100.0, 150.0), across.marks)
        assertEquals(Triple(-50.0, 150.0, 50.0), Triple(across.least, across.most, across.step))
        // It takes nought in where it is told to, as the first does.
        assertEquals(0.0, beside(1240.0, 1950.0, fromNought = true).least)
        assertEquals(listOf(0.0, 500.0, 1000.0, 1500.0, 2000.0), beside(1240.0, 1950.0, fromNought = true).marks)
        // A chart with no values on it still has an axis there: nought to one.
        assertOnTheLines(listOf(0.0, 0.5, 1.0, 1.5, 2.0), valueScaleBeside(hundreds, null, null, fromNought = false))
    }

    /** The step is the smallest that holds the values: the next round one up is tried when one does not. */
    @Test
    fun a_second_axis_takes_the_smallest_round_step_that_holds_its_values() {
        // 0 to 90 in four steps is by 25 at the least, which is a round step: to 100.
        assertEquals(listOf(0.0, 25.0, 50.0, 75.0, 100.0), beside(0.0, 90.0).marks)
        // 0 to 110 is by 27.5 at the least: by 50, to 200.
        assertEquals(listOf(0.0, 50.0, 100.0, 150.0, 200.0), beside(0.0, 110.0).marks)
        // 55 to 95 would be by ten, from 50, which ends at 90: by twenty, from 40 to 120.
        assertEquals(listOf(40.0, 60.0, 80.0, 100.0, 120.0), beside(55.0, 95.0).marks)
        // Beside two steps: -5 to 5 is by five, and -30 to 80 by a hundred.
        val two = valueScale(Extent(0.0, 10.0), null, about = 2, fromNought = false)
        assertEquals(listOf(0.0, 5.0, 10.0), two.marks)
        assertEquals(listOf(-5.0, 0.0, 5.0), beside(-5.0, 5.0, first = two).marks)
        assertEquals(listOf(-100.0, 0.0, 100.0), beside(-30.0, 80.0, first = two).marks)
    }

    /**
     * A second axis that names an end is that end as it is named, and is marked by itself at round values, about as
     * many times as the first: its marks need not stand on the first's lines, whose grid stays. It says how many
     * where it says.
     */
    @Test
    fun a_second_axis_that_names_an_end_is_marked_by_itself() {
        val both = beside(12.0, 48.0, axis = ChartAxis(min = 0.0, max = 100.0))
        assertEquals(listOf(0.0, 25.0, 50.0, 75.0, 100.0), both.marks)
        assertEquals(Triple(0.0, 100.0, 25.0), Triple(both.least, both.most, both.step))
        // Its foot named, it goes up from there by a round step: by ten from ten.
        val least = beside(12.0, 48.0, axis = ChartAxis(min = 10.0))
        assertEquals(listOf(10.0, 20.0, 30.0, 40.0, 50.0), least.marks)
        assertEquals(10.0 to 50.0, least.least to least.most)
        // Its top named, it goes from the round value under the values to it: by twenty from nought to sixty.
        val most = beside(12.0, 48.0, axis = ChartAxis(max = 60.0))
        assertEquals(listOf(0.0, 20.0, 40.0, 60.0), most.marks)
        assertEquals(0.0 to 60.0, most.least to most.most)
        // Beside three steps the ends nought and a hundred are marked by fifty, and not at the first's thirds.
        val three = valueScale(Extent(0.0, 300.0), null, about = 3, fromNought = false)
        assertEquals(listOf(0.0, 50.0, 100.0), beside(0.0, 50.0, three, ChartAxis(min = 0.0, max = 100.0)).marks)
        val five = beside(0.0, 50.0, three, ChartAxis(max = 100.0, ticks = 5))
        assertEquals(listOf(0.0, 20.0, 40.0, 60.0, 80.0, 100.0), five.marks, "as many as it says")
    }

    /**
     * Where the values of both axes take nought in and the first has a line at nought, the second's nought is at that
     * line: what stands on nought by the one stands as high as by the other. Where the second's values lie under
     * nought and the first has no line there, it is not.
     */
    @Test
    fun the_two_axes_have_their_nought_at_one_line() {
        val first = valueScale(Extent(-500.0, 1000.0), null, about = 3, fromNought = true)
        assertEquals(listOf(-500.0, 0.0, 500.0, 1000.0), first.marks)
        val second = beside(0.0, 150.0, first, fromNought = true)
        assertEquals(listOf(-100.0, 0.0, 100.0, 200.0), second.marks)
        assertTrue(abs(first.share(0.0) - second.share(0.0)) < A_SHARE, "nought at one height: $first, $second")
        // Under nought too: -20 to 30 has its nought at the first's, by twenty.
        val both = beside(-20.0, 30.0, first, fromNought = true)
        assertEquals(listOf(-20.0, 0.0, 20.0, 40.0), both.marks)
        // Beside an axis that starts at nought, values under nought cannot have it at the first's line.
        val under = beside(-30.0, 80.0, hundreds)
        assertTrue(under.marks.first() < 0.0 && abs(hundreds.share(0.0) - under.share(0.0)) > A_SHARE, "$under")
    }

    /**
     * An axis given its values is marked at them, in the place of round steps: from the least of them, or of what it
     * shows, to the most. An end it names cuts its marks there. A second axis given its own is marked by itself, and
     * so is one beside a first whose marks do not stand a step apart.
     */
    @Test
    fun an_axis_given_its_values_is_marked_at_them() {
        val hours = ChartAxis(values = listOf(24.0, 0.0, 6.0, 12.0, 18.0, 6.0))
        val day = valueScale(Extent(3.0, 22.0), hours, about = 2, fromNought = false)
        assertEquals(listOf(0.0, 6.0, 12.0, 18.0, 24.0), day.marks)
        assertEquals(Triple(0.0, 24.0, 6.0), Triple(day.least, day.most, day.step))
        val past = valueScale(Extent(3.0, 30.0), hours, about = 2, fromNought = false)
        assertEquals(0.0 to 30.0, past.least to past.most)
        val cut = valueScale(Extent(3.0, 22.0), ChartAxis(values = hours.values, min = 5.0), 2, fromNought = false)
        assertEquals(listOf(6.0, 12.0, 18.0, 24.0), cut.marks)
        assertEquals(2, valueScale(Extent(0.0, 1.0), ChartAxis(values = listOf(0.0, 0.25, 1.0)), 4, false).digits)
        assertEquals(3, ValueScale(0.0, 1.0, 0.125, emptyList()).digits, "an eighth")
        assertEquals(0, ValueScale(0.0, 100.0, 100.0 / 3, emptyList()).digits, "a third, as it was")
        assertEquals(1, ValueScale(0.0, 1.0, 1.0 / 3, emptyList()).digits, "a third of one: as far as one")
        val second = beside(12.0, 48.0, axis = ChartAxis(values = listOf(10.0, 45.0)))
        assertEquals(listOf(10.0, 45.0), second.marks)
        val uneven = valueScale(Extent(0.0, 100.0), ChartAxis(values = listOf(0.0, 10.0, 100.0)), 4, false)
        assertEquals(listOf(0.0, 25.0, 50.0), beside(0.0, 50.0, uneven).marks, "made by itself, by the first's steps")
        assertFailsWith<IllegalArgumentException> { ChartAxis(values = emptyList()) }
        assertFailsWith<IllegalArgumentException> { ChartAxis(values = listOf(Double.NaN)) }
    }

    /**
     * One grid serves both axes of values: the first's, unless it says otherwise; the second's, at its own marks,
     * where it asks for one while the first has none, or where the first is not drawn.
     */
    @Test
    fun one_grid_serves_both_axes() {
        val grids = { places: ChartAxis?, values: ChartAxis?, second: ChartAxis? ->
            ChartAxes(places, values, second).lines(twoAxes = true).let { it.valueGrid to it.secondGrid }
        }
        assertEquals(true to false, grids(ChartAxis(), ChartAxis(), ChartAxis()))
        assertEquals(false to true, grids(ChartAxis(), null, ChartAxis()))
        assertEquals(false to true, grids(ChartAxis(), ChartAxis(grid = false), ChartAxis(grid = true)))
        assertEquals(true to false, grids(ChartAxis(), ChartAxis(), ChartAxis(grid = true)))
        assertEquals(false to false, grids(ChartAxis(), null, ChartAxis(grid = false)))
    }

    /**
     * The first axis' marks need not start at its foot: an axis whose ends are named between two marks has its
     * lowest line a way up, and the second axis has a round value there all the same.
     */
    @Test
    fun a_second_axis_follows_lines_that_do_not_start_at_the_foot() {
        val named = valueScale(Extent(40.0, 420.0), ChartAxis(min = 30.0, max = 470.0), about = 5, fromNought = false)
        assertEquals(listOf(100.0, 200.0, 300.0, 400.0), named.marks)
        val second = beside(0.0, 90.0, first = named, fromNought = true)
        assertOnTheLines(listOf(0.0, 25.0, 50.0, 75.0), second, named)
        // Its foot is under nought by as much as the first's is under its lowest mark: seven tenths of a step.
        assertTrue(abs(second.least + 17.5) < HAIR && abs(second.most - 92.5) < HAIR, "$second")
        // The lowest line has the highest round value that leaves the least of the values over the foot: with
        // twenty there the foot is at thirteen, under fifteen, and with thirty it would be at twenty-three.
        val higher = beside(15.0, 40.0, first = named)
        assertOnTheLines(listOf(20.0, 30.0, 40.0, 50.0), higher, named)
        assertTrue(abs(higher.least - 13.0) < HAIR && abs(higher.most - 57.0) < HAIR, "$higher")
    }

    /**
     * Beside an axis of one step, an axis with values on both sides of nought has no round values for both lines
     * with nought between them: it goes out to round ends, and they are its marks. Beside an axis with no step at
     * all there is no line to stand on, and the second axis is made by itself.
     */
    @Test
    fun a_second_axis_beside_too_few_lines_is_made_by_itself() {
        val oneStep = valueScale(Extent(0.0, 10.0), null, about = 1, fromNought = false)
        assertEquals(listOf(0.0, 10.0), oneStep.marks)
        assertEquals(listOf(-10.0, 10.0), beside(-5.0, 5.0, first = oneStep).marks)
        assertEquals(listOf(0.0, 50.0), beside(0.0, 30.0, first = oneStep).marks)
        val noMark = valueScale(Extent(0.2, 0.8), ChartAxis(min = 0.2, max = 0.8), about = 1, fromNought = false)
        assertEquals(emptyList(), noMark.marks)
        val alone = valueScale(Extent(3.0, 7.0), null, about = 1, fromNought = false)
        assertEquals(alone, beside(3.0, 7.0, first = noMark))
    }

    /**
     * A stack is of the series of one axis: two series that name the same stack and are read by different axes
     * stand apart, each on nought, and have a bar each.
     */
    @Test
    fun a_stack_is_of_the_series_of_one_axis() {
        val mixed = runs(
            bars("a", listOf(1, 2), stack = "s"),
            bars("b", listOf(10, 20), stack = "s", axis = ChartYAxis.Second),
            bars("c", listOf(100, 200), stack = "s"),
            bars("d", listOf(1000, 2000), stack = "s", axis = ChartYAxis.Second)
        )

        @Suppress("DestructuringDeclarationWithTooManyEntries") // The four series, by name.
            val (a, b, c, d) = levelsOf(mixed)
        assertEquals(listOf(0.0, 0.0) to listOf<Double?>(1.0, 2.0), a.from to a.to)
        assertEquals(listOf(0.0, 0.0) to listOf<Double?>(10.0, 20.0), b.from to b.to)
        assertEquals(listOf(1.0, 2.0) to listOf<Double?>(101.0, 202.0), c.from to c.to)
        assertEquals(listOf(10.0, 20.0) to listOf<Double?>(1010.0, 2020.0), d.from to d.to)
        // The end of each stack is the last series of its own axis.
        assertEquals(listOf(false, false, true, true), listOf(a, b, c, d).map { it.outer.all { end -> end } })
        val slots = barSlots(mixed)
        assertEquals(2, slots.count)
        assertEquals(listOf(0, 1, 0, 1), listOf("a", "b", "c", "d").map(slots::of))
    }

    /** Each axis goes as far as the series that are read by it, and as what else is drawn against it. */
    @Test
    fun each_axis_has_the_extent_of_what_is_read_by_it() {
        val two = runs(
            bars("a", listOf(5, 300)),
            bars("b", listOf(0.2, 0.9), axis = ChartYAxis.Second),
            bars("c", listOf(-40, 10))
        )
        assertEquals(Extent(-40.0, 300.0), extentOf(two))
        assertEquals(Extent(0.2, 0.9), extentOf(two, ChartYAxis.Second))
        assertEquals(Extent(-40.0, 500.0), extentOf(two, also = listOf(500.0, 100.0)))
        assertEquals(Extent(-1.0, 0.9), extentOf(two, ChartYAxis.Second, also = listOf(-1.0)))
        // An axis that nothing is read by has no extent, and one with a mark alone has the mark's.
        assertNull(extentOf(runs(bars("a", listOf(1, 2))), ChartYAxis.Second))
        assertEquals(Extent(7.0, 7.0), extentOf(emptyList(), ChartYAxis.Second, also = listOf(7.0)))
    }

    /** A series is what it was built from, the axis it is read by with it. */
    @Test
    fun the_axis_a_series_is_read_by_is_part_of_what_it_is() {
        val rows = listOf("a" to 1)
        val x: (Pair<String, Int>) -> Any = { it.first }
        val y: (Pair<String, Int>) -> Number? = { it.second }
        assertEquals(ChartYAxis.First, BarSeries("k", "K", rows, x, y).axis)
        assertEquals(ChartYAxis.First, LineSeries("k", "K", rows, x, y).axis)
        assertNotEquals(BarSeries("k", "K", rows, x, y), BarSeries("k", "K", rows, x, y, axis = ChartYAxis.Second))
        assertNotEquals(LineSeries("k", "K", rows, x, y), LineSeries("k", "K", rows, x, y, axis = ChartYAxis.Second))
        assertEquals(
            LineSeries("k", "K", rows, x, y, axis = ChartYAxis.Second),
            LineSeries("k", "K", rows, x, y, axis = ChartYAxis.Second)
        )
        assertEquals(listOf(ChartYAxis.First, ChartYAxis.Second), ChartYAxis.entries.toList())
    }

    private companion object {
        /** What two values that are meant to be the same may differ by: what a Double's sums leave. */
        const val HAIR = 1e-9

        /** And two places along an axis, which are kept as a Float. */
        const val A_SHARE = 1e-6f
    }
}
