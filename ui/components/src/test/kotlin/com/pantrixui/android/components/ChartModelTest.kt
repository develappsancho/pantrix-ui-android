package com.pantrixui.android.components

import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.chart.cartesian.Extent
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.cartesianModel
import com.pantrixui.android.components.chart.cartesian.extentOf
import com.pantrixui.android.components.chart.cartesian.marksFor
import com.pantrixui.android.components.chart.cartesian.valueScale
import com.pantrixui.android.components.chart.cartesian.written
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartFill
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartMissing
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * How a chart's series are set out along the places their rows name, and how its axis of values is made: what is
 * worked out before anything is drawn.
 */
@RunWith(RobolectricTestRunner::class)
class ChartModelTest {
    private fun line(
        key: String,
        rows: List<Pair<Any, Number?>>,
        missing: ChartMissing = ChartMissing.Gap
    ): ChartSeries = LineSeries(key, key, rows, x = { it.first }, y = { it.second }, missing = missing)

    /**
     * A chart has every place any of its series names, once, in the order they are first named: the places of the
     * first series, then what the second adds to them. A series has no value at a place it does not name.
     */
    @Test
    fun the_places_are_every_place_a_series_names_in_the_order_they_are_first_named() {
        val model = cartesianModel(
            listOf(
                line("a", listOf("Jan" to 1, "Feb" to 2, "Mar" to 3)),
                line("b", listOf("Mar" to 30, "Apr" to 40, "Jan" to 10))
            )
        )
        assertEquals(listOf<Any>("Jan", "Feb", "Mar", "Apr"), model.places)
        assertEquals(listOf(1.0, 2.0, 3.0, null), model.runs[0].values)
        assertEquals(listOf(10.0, null, 30.0, 40.0), model.runs[1].values)
        assertEquals(listOf(0, 1), model.runs.map { it.place })
        assertEquals(listOf(0, 2, 3, -1), listOf("Jan", "Mar", "Apr", "May").map(model::indexOf))
    }

    /** A place is a place by being equal: a day, a number, a name. Of two rows of one series, the later counts. */
    @Test
    fun a_place_is_one_place_for_whatever_is_equal_to_it() {
        val model = cartesianModel(
            listOf(
                line("a", listOf(2024 to 1, 2025 to 2, 2024 to 5)),
                line("b", listOf(2025 to 7, 2026 to 9))
            )
        )
        assertEquals(listOf<Any>(2024, 2025, 2026), model.places)
        assertEquals(listOf(5.0, 2.0, null), model.runs[0].values)
        assertEquals(listOf(null, 7.0, 9.0), model.runs[1].values)
    }

    /** A value that is no number, or has no end, is no value: the line has a gap there, as at a row with none. */
    @Test
    fun a_value_that_is_no_number_is_no_value() {
        val endless = Double.POSITIVE_INFINITY
        val rows = listOf<Pair<Any, Number?>>("a" to 1.5f, "b" to Double.NaN, "c" to endless, "d" to null)
        assertEquals(listOf(1.5, null, null, null), cartesianModel(listOf(line("s", rows))).runs.single().values)
    }

    /**
     * A series that takes a missing value for nought has nought wherever it has no value: at a row that gives none,
     * and at a place that only another series names.
     */
    @Test
    fun a_series_that_takes_none_for_nought_has_nought_where_it_has_no_value() {
        val model = cartesianModel(
            listOf(
                line("zeroed", listOf("a" to 4, "b" to null), missing = ChartMissing.Zero),
                line("gapped", listOf("a" to 4, "b" to null, "c" to 2)),
                line("joined", listOf("a" to 4, "b" to null), missing = ChartMissing.Connect)
            )
        )
        assertEquals(listOf(4.0, 0.0, 0.0), model.runs[0].values)
        assertEquals(listOf(4.0, null, 2.0), model.runs[1].values)
        assertEquals(listOf(4.0, null, null), model.runs[2].values)
    }

    /** The series of a chart are told apart by their keys, and two with one key are refused, by the key. */
    @Test
    fun two_series_with_one_key_are_refused() {
        val refused = assertFailsWith<IllegalArgumentException> {
            cartesianModel(listOf("visits", "orders", "visits").map { line(it, emptyList()) })
        }
        assertTrue("[visits]" in refused.message.orEmpty(), "the refusal names the key: ${refused.message}")
        assertEquals(2, cartesianModel(listOf(line("a", emptyList()), line("b", emptyList()))).runs.size)
    }

    /** A series the legend has taken out is not drawn, and keeps its place: its colour goes by that. */
    @Test
    fun a_hidden_series_is_not_drawn_and_keeps_its_place() {
        val model = cartesianModel(listOf("a", "b", "c").map { line(it, listOf("x" to 1)) })
        assertEquals(listOf("a", "c"), model.shown(setOf("b")).map { it.series.key })
        assertEquals(listOf(0, 2), model.shown(setOf("b")).map { it.place })
        assertEquals(3, model.shown(emptySet()).size)
        assertEquals(emptyList(), model.shown(setOf("a", "b", "c", "none")))
    }

    /** The least and the most are of the values that are there, and a chart with none has neither. */
    @Test
    fun the_extent_is_of_the_values_that_are_there() {
        val first = line("a", listOf("x" to 5, "y" to null, "z" to -2))
        val model = cartesianModel(listOf(first, line("b", listOf("x" to 9))))
        assertEquals(Extent(-2.0, 9.0), extentOf(model.runs))
        assertEquals(Extent(9.0, 9.0), extentOf(model.shown(setOf("a"))))
        assertNull(extentOf(emptyList()))
        assertNull(extentOf(cartesianModel(listOf(line("none", listOf("x" to null)))).runs))
    }

    /**
     * Two series built from the same things are one series, and so are two models of them: a chart whose caller
     * builds its series anew each time is not set out anew. Anything that differs makes another.
     */
    @Test
    fun series_built_from_the_same_things_are_the_same_series() {
        val rows = listOf("a" to 1, "b" to 2)
        val x: (Pair<String, Int>) -> Any = { it.first }
        val y: (Pair<String, Int>) -> Number? = { it.second }
        val one = LineSeries("k", "Name", rows, x, y)
        assertEquals(one, LineSeries("k", "Name", rows, x, y))
        assertEquals(one.hashCode(), LineSeries("k", "Name", rows, x, y).hashCode())
        assertEquals(one, LineSeries("k", "Name", rows.toList(), x, y))
        assertNotEquals(one, LineSeries("other", "Name", rows, x, y))
        assertNotEquals(one, LineSeries("k", "Other", rows, x, y))
        assertNotEquals(one, LineSeries("k", "Name", rows.dropLast(1), x, y))
        assertNotEquals(one, LineSeries("k", "Name", rows, x, { it.second * 2 }))
        assertNotEquals(one, LineSeries("k", "Name", rows, x, y, missing = ChartMissing.Zero))
        assertEquals(cartesianModel(listOf(one)), cartesianModel(listOf(LineSeries("k", "Name", rows, x, y))))
        assertEquals("LineSeries(key=k, name=Name, points=2)", one.toString())
    }

    /** The marks stand at round numbers, about as many as asked for, and the axis ends on one. */
    @Test
    fun the_axis_of_values_is_marked_at_round_numbers() {
        val visits = valueScale(Extent(40.0, 420.0), axis = null, about = 5, fromNought = false)
        assertEquals(listOf(0.0, 100.0, 200.0, 300.0, 400.0, 500.0), visits.marks)
        assertEquals(0.0 to 500.0, visits.least to visits.most)
        assertEquals(100.0, visits.step)
        val prices = valueScale(Extent(186.0, 420.0), axis = null, about = 4, fromNought = false)
        assertEquals(listOf(100.0, 200.0, 300.0, 400.0, 500.0), prices.marks)
        val shares = valueScale(Extent(0.12, 0.47), axis = null, about = 4, fromNought = false)
        assertEquals(listOf(1, 2, 3, 4, 5), shares.marks.map { (it * TENTHS).roundToInt() })
        // An end that is on a round value stays on it: no step is added past it.
        val exact = valueScale(Extent(0.0, 300.0), axis = null, about = 3, fromNought = false)
        assertEquals(listOf(0.0, 100.0, 200.0, 300.0), exact.marks)
    }

    /**
     * A step is one, two or five of a power of ten, or 25 of one where that is a whole number, and no shorter than
     * the room asked for: an axis asked for room for seven steps does not come out with ten, each too near the next
     * to be read. Never 2.5 or a quarter, which would write halves on an axis of whole values.
     */
    @Test
    fun a_step_is_a_round_number_and_no_shorter_than_asked() {
        val steps = (1..12).map { about -> valueScale(Extent(0.0, 1000.0), null, about, fromNought = false).step }
        assertEquals(listOf(1000.0, 500.0, 500.0, 250.0, 200.0, 200.0, 200.0, 200.0, 200.0, 100.0, 100.0, 100.0), steps)
        assertEquals(25.0, valueScale(Extent(0.0, 100.0), null, about = 4, fromNought = false).step)
        assertEquals(5.0, valueScale(Extent(0.0, 10.0), null, about = 4, fromNought = false).step, "not 2.5")
        assertEquals(0.5, valueScale(Extent(0.0, 1.0), null, about = 4, fromNought = false).step, "not a quarter")
        // The stack of the screenshot scene: -100 to 505 in three steps goes from -250 to 750, and not to 1000.
        val stack = valueScale(Extent(-100.0, 505.0), null, about = 3, fromNought = true)
        assertEquals(listOf(-250.0, 0.0, 250.0, 500.0, 750.0), stack.marks)
        (1..12).forEach { about ->
            val scale = valueScale(Extent(0.0, 450.0), null, about, fromNought = false)
            val made = scale.marks.size - 1
            assertTrue(made <= about, "$about steps asked, $made made: ${scale.marks}")
        }
        assertEquals(0.002, valueScale(Extent(0.0, 0.01), null, about = 5, fromNought = false).step)
        assertEquals(2_000_000.0, valueScale(Extent(0.0, 9_400_000.0), null, about = 5, fromNought = false).step)
    }

    /**
     * An axis is marked in as many steps as stand the spacing apart, eight at the most; three at the least where
     * three fit two thirds as far apart, and two where they do not.
     */
    @Test
    fun a_short_axis_is_marked_in_three_steps_where_they_fit() {
        assertEquals(5, marksFor(5 * 44f, 44f))
        assertEquals(8, marksFor(1000f, 44f))
        assertEquals(3, marksFor(120f, 44f), "two steps of 44 fit, and three of 40")
        assertEquals(3, marksFor(89f, 44f), "three of a little more than two thirds of 44")
        assertEquals(2, marksFor(87f, 44f), "and two of a little less")
        assertEquals(2, marksFor(10f, 44f))
    }

    /** A chart of lines starts where its values do, and one that is told to take nought in starts or ends there. */
    @Test
    fun an_axis_takes_nought_in_where_it_is_told_to() {
        assertEquals(1200.0, valueScale(Extent(1240.0, 1950.0), null, about = 4, fromNought = false).least)
        assertEquals(0.0, valueScale(Extent(1240.0, 1950.0), null, about = 4, fromNought = true).least)
        val under = valueScale(Extent(-80.0, -20.0), null, about = 4, fromNought = true)
        assertEquals(-80.0 to 0.0, under.least to under.most)
        val across = valueScale(Extent(-46_000.0, 140_000.0), null, about = 4, fromNought = false)
        assertEquals(listOf(-50_000.0, 0.0, 50_000.0, 100_000.0, 150_000.0), across.marks)
    }

    /** An end the axis names is that end, as it is named, and the marks are the round values inside it. */
    @Test
    fun an_end_the_axis_names_is_that_end() {
        val named = valueScale(Extent(40.0, 420.0), ChartAxis(min = 30.0, max = 470.0), about = 5, fromNought = false)
        assertEquals(30.0 to 470.0, named.least to named.most)
        assertEquals(listOf(100.0, 200.0, 300.0, 400.0), named.marks)
        val least = valueScale(Extent(40.0, 420.0), ChartAxis(min = 0.0), about = 5, fromNought = false)
        assertEquals(0.0 to 500.0, least.least to least.most)
        val most = valueScale(Extent(40.0, 420.0), ChartAxis(max = 1000.0), about = 5, fromNought = false)
        assertEquals(0.0 to 1000.0, most.least to most.most)
        // The axis' own word on nought is the caller's to pass on: a named end is over it.
        assertEquals(30.0, valueScale(Extent(40.0, 420.0), ChartAxis(min = 30.0), about = 5, fromNought = true).least)
    }

    /**
     * A chart with no values has an axis from nought to one, a chart of one value an axis around it, and an end named
     * on the far side of every value an axis that still goes up from its least.
     */
    @Test
    fun an_axis_has_room_though_the_values_have_none() {
        val none = valueScale(null, null, about = 4, fromNought = false)
        assertEquals(0.0 to 1.0, none.least to none.most)
        val nought = valueScale(Extent(0.0, 0.0), null, about = 4, fromNought = false)
        assertEquals(0.0 to 1.0, nought.least to nought.most)
        val one = valueScale(Extent(50.0, 50.0), null, about = 4, fromNought = false)
        assertEquals(45.0 to 55.0, one.least to one.most)
        val under = valueScale(Extent(-50.0, -50.0), null, about = 4, fromNought = false)
        assertEquals(-55.0 to -45.0, under.least to under.most)
        val past = valueScale(Extent(10.0, 80.0), ChartAxis(min = 100.0), about = 4, fromNought = false)
        assertTrue(past.least == 100.0 && past.most > 100.0, "from ${past.least} to ${past.most}")
        val before = valueScale(Extent(50.0, 80.0), ChartAxis(max = 10.0), about = 4, fromNought = false)
        assertTrue(before.most == 10.0 && before.least < 10.0, "from ${before.least} to ${before.most}")
        listOf(none, nought, one, under, past, before).forEach { scale ->
            assertTrue(scale.marks.isNotEmpty() && scale.step > 0.0, "$scale")
        }
    }

    /** A value stands along the axis by its share of the way from the foot to the top. */
    @Test
    fun a_value_stands_by_its_share_of_the_axis() {
        val scale = valueScale(Extent(0.0, 400.0), null, about = 4, fromNought = false)
        assertEquals(listOf(0f, 0.25f, 0.5f, 1f), listOf(0.0, 100.0, 200.0, 400.0).map(scale::share))
        assertEquals(1.5f, scale.share(600.0))
        assertEquals(-0.25f, scale.share(-100.0))
    }

    /**
     * Beside the axis a value has the digits that tell it from the next mark and no more, and from ten thousand on
     * it is written short, in the theme's language.
     */
    @Test
    fun a_marked_value_is_written_with_the_digits_that_tell_it_from_the_next() {
        val english = PantrixStrings.English
        val small = valueScale(Extent(0.0, 2.2), null, about = 5, fromNought = false)
        assertEquals(listOf("0", "0.5", "1", "1.5", "2", "2.5"), small.marks.map { small.written(it, english) })
        assertEquals(1, small.digits)
        val hundredths = valueScale(Extent(0.0, 0.09), null, about = 5, fromNought = false)
        assertEquals(2, hundredths.digits)
        assertEquals("0.04", hundredths.written(0.04, english))
        val whole = valueScale(Extent(0.0, 7000.0), null, about = 4, fromNought = false)
        val thousand = listOf("0", "2,000", "4,000", "6,000", "8,000")
        assertEquals(thousand, whole.marks.map { whole.written(it, english) })
        assertEquals(0, whole.digits)
        // An axis that reaches ten thousand is written short from its foot up.
        val reaching = valueScale(Extent(0.0, 9000.0), null, about = 5, fromNought = false)
        assertEquals(listOf("0", "2K", "4K", "6K", "8K", "10K"), reaching.marks.map { reaching.written(it, english) })
        val large = valueScale(Extent(0.0, 1_950_000.0), null, about = 4, fromNought = false)
        assertEquals(listOf("0", "500K", "1M", "1.5M", "2M"), large.marks.map { large.written(it, english) })
        val underTwo = valueScale(Extent(0.0, 1_400_000.0), null, about = 3, fromNought = false)
        assertEquals(listOf("0", "500K", "1M", "1.5M"), underTwo.marks.map { underTwo.written(it, english) })
        // Marks too near each other for the short form to tell apart are written in full: three digits after the
        // mark is the most it has.
        val near = valueScale(Extent(1_000_000.0, 1_000_400.0), null, about = 4, fromNought = false)
        val inFull = listOf("1,000,000", "1,000,100", "1,000,200", "1,000,300", "1,000,400")
        assertEquals(inFull, near.marks.map { near.written(it, english) })
        val nearEnough = valueScale(Extent(1_000_000.0, 1_004_000.0), null, about = 4, fromNought = false)
        val stillShort = listOf("1M", "1.001M", "1.002M", "1.003M", "1.004M")
        assertEquals(stillShort, nearEnough.marks.map { nearEnough.written(it, english) })
        val thousands = valueScale(Extent(10_000.0, 12_400.0), null, about = 5, fromNought = false)
        val short = listOf("10K", "10.5K", "11K", "11.5K", "12K", "12.5K")
        assertEquals(short, thousands.marks.map { thousands.written(it, english) })
        val turkish = PantrixStrings.Turkish
        val inTurkish = listOf("0", "500\u00A0B", "1\u00A0Mn", "1,5\u00A0Mn", "2\u00A0Mn")
        assertEquals(inTurkish, large.marks.map { large.written(it, turkish) })
        assertEquals(listOf("0", "0,5", "1", "1,5", "2", "2,5"), small.marks.map { small.written(it, turkish) })
    }

    /**
     * A legend and a tooltip show a line as a run of the line, its dashes and its mark with it, and a filled series
     * as a patch.
     */
    @Test
    fun a_series_sample_is_a_run_of_its_line_or_a_patch_of_its_fill() {
        fun sample(fill: ChartFill) = LineSeries(
            key = "a",
            name = "A",
            data = listOf(1),
            x = { it },
            y = { it },
            fill = fill,
            marker = ChartMarker.Square,
            dash = ChartDash.Dotted
        ).swatch
        val line = Swatch(patch = false, dash = ChartDash.Dotted, marker = ChartMarker.Square)
        assertEquals(line, sample(ChartFill.None))
        assertEquals(line.copy(patch = true), sample(ChartFill.Solid))
        assertEquals(line.copy(patch = true), sample(ChartFill.Gradient))
    }

    /** Two values of the rows that were built alike are one value, and a tooltip says what it is. */
    @Test
    fun a_value_of_the_rows_is_what_it_was_built_from() {
        val read: (MonthOfVisits) -> Number? = { it.desktop }
        val one = ChartValue("desktop", "Desktop", y = read)
        assertEquals(one, ChartValue("desktop", "Desktop", y = read))
        assertEquals(one.hashCode(), ChartValue("desktop", "Desktop", y = read).hashCode())
        assertNotEquals(one, ChartValue("mobile", "Desktop", y = read))
        assertNotEquals(one, ChartValue("desktop", "Desktop", dash = ChartDash.Dashed, y = read))
        assertNotEquals<Any>(one, "desktop")
        assertEquals(0, ChartAxis().ticks, "an axis that says nothing marks as many values as have room")
        val plain = ChartTooltip(crosshair = false)
        assertEquals("ChartTooltip(shared=true, crosshair=false, pin=false, own=false)", plain.toString())
        val own = ChartTooltip(shared = false, content = { _ -> })
        assertEquals("ChartTooltip(shared=false, crosshair=true, pin=false, own=true)", own.toString())
    }

    /** An axis that cannot be is refused: marks under none, a least over its most, an end that is no number. */
    @Test
    fun an_axis_that_cannot_be_is_refused() {
        val refusals = listOf(
            assertFailsWith<IllegalArgumentException> { ChartAxis(ticks = -1) },
            assertFailsWith<IllegalArgumentException> { ChartAxis(min = 5.0, max = 5.0) },
            assertFailsWith<IllegalArgumentException> { ChartAxis(min = 9.0, max = 3.0) },
            assertFailsWith<IllegalArgumentException> { ChartAxis(max = Double.NaN) },
            assertFailsWith<IllegalArgumentException> { ChartAxis(min = Double.NEGATIVE_INFINITY) }
        )
        assertTrue("-1" in refusals[0].message.orEmpty(), refusals[0].message)
        // A browser writes nine as `9`, a JVM as `9.0`.
        assertTrue(Regex("""9(\.0)? to 3(\.0)?$""").containsMatchIn(refusals[2].message.orEmpty()), refusals[2].message)
        assertTrue("NaN" in refusals[3].message.orEmpty(), refusals[3].message)
        // Two axes that say the same are one axis, and one that says anything else is another.
        val format: (Double) -> String = { "$it" }
        val visits = ChartAxis(title = "Visits", ticks = 4, format = format)
        assertEquals(visits, ChartAxis("Visits", ticks = 4, format = format))
        assertEquals(ChartAxis(min = 0.0).hashCode(), ChartAxis(min = 0.0).hashCode())
        assertNotEquals(ChartAxis(min = 0.0), ChartAxis(max = 0.0))
        assertNotEquals(ChartAxis(grid = false), ChartAxis(line = false))
        assertNotEquals(ChartAxis(format = format), ChartAxis(format = { "$it" }))
        assertNotEquals(ChartAxis(), ChartAxis(numeric = true))
        assertEquals(ChartAxis(numeric = true).hashCode(), ChartAxis(numeric = true).hashCode())
        assertTrue("numeric=true" in ChartAxis(numeric = true).toString())
    }

    private companion object {
        /** A mark in tenths: a Double holds three tenths a hair off, and a whole number of them is what is meant. */
        const val TENTHS = 10
    }
}
