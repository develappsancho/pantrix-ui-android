package com.pantrixui.android.components

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.AxisMark
import com.pantrixui.android.components.chart.cartesian.ChartAxes
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartParts
import com.pantrixui.android.components.chart.cartesian.ChartReading
import com.pantrixui.android.components.chart.cartesian.ChartReferenceBand
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartTime
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.PlacesAlong
import com.pantrixui.android.components.chart.cartesian.PlotGeometry
import com.pantrixui.android.components.chart.cartesian.PlotMetrics
import com.pantrixui.android.components.chart.cartesian.PlotWords
import com.pantrixui.android.components.chart.cartesian.SpanAlong
import com.pantrixui.android.components.chart.cartesian.ValueScale
import com.pantrixui.android.components.chart.cartesian.cartesianModel
import com.pantrixui.android.components.chart.cartesian.lay
import com.pantrixui.android.components.chart.cartesian.numberMarks
import com.pantrixui.android.components.chart.cartesian.plotGeometry
import com.pantrixui.android.components.chart.cartesian.spanOf
import com.pantrixui.android.components.chart.cartesian.valueAtStep
import com.pantrixui.android.components.chart.cartesian.words
import com.pantrixui.android.components.chart.cartesian.written
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.time.Instant

/**
 * Places that stand by their values along the plot: the numbers of a numeric axis, as far apart as they are and
 * marked at round numbers; moments at even steps, with no gap for the time the rows have none; and an axis that goes
 * as far as the marks of the chart.
 */
@RunWith(RobolectricTestRunner::class)
class ChartPlacesAlongTest {
    private val english = PantrixStrings.English

    /** A line through [rows], each a place and a value. */
    private fun line(vararg rows: Pair<Any, Int>): ChartSeries =
        LineSeries("v", "V", rows.toList(), x = { it.first }, y = { it.second })

    /** How a chart of [series] reads its places, with [axis] for its axis of places. */
    private fun readingOf(
        series: ChartSeries,
        axis: ChartAxis = ChartAxis(numeric = true)
    ): ChartReading = ChartReading(cartesianModel(listOf(series), axis.numeric), axis, null, null, null, english)

    /**
     * A plot four hundred wide of the places [along] with nothing written beside it; under it the marks of the axis
     * in a writing of six pixels to a letter and ten to a line, four from the plot.
     */
    private fun laid(
        along: PlacesAlong,
        banded: Boolean = false,
        rtl: Boolean = false,
        window: ClosedFloatingPointRange<Float> = 0f..1f
    ): PlotGeometry = plotGeometry(
        size = IntSize(400, 200),
        words = PlotWords(
            places = along.at.map { it.toString() },
            valueLabels = false,
            banded = banded,
            along = along,
            window = window
        ),
        metrics = PlotMetrics(labelGap = 4f, tickSpacing = 40f, reach = 0f),
        rtl = rtl,
        measure = { text -> IntSize(text.length * 6, 10) },
        scale = { ValueScale(0.0, 400.0, 100.0, listOf(0.0, 400.0)) },
        write = { _, value -> value.toInt().toString() }
    )

    /**
     * On a numeric axis places that are all numbers stand in the order of their numbers, whatever the order of the
     * rows, and the model keeps what number each is. Not numeric, or a name or a number that is no number among
     * them, and they stand as they are named.
     */
    @Test
    fun places_on_a_numeric_axis_stand_in_the_order_of_their_numbers() {
        val series = line(3 to 30, 1 to 10, 2.5 to 25)
        val model = cartesianModel(listOf(series), numeric = true)
        assertEquals(listOf<Any>(1, 2.5, 3), model.places)
        assertEquals(listOf(1.0, 2.5, 3.0), model.numbers)
        assertEquals(listOf<Double?>(10.0, 25.0, 30.0), model.runs[0].values)
        val named = cartesianModel(listOf(series))
        assertEquals(listOf<Any>(3, 1, 2.5), named.places)
        assertNull(named.numbers)
        assertNull(cartesianModel(listOf(line(1 to 1, "Total" to 2)), numeric = true).numbers)
        assertNull(cartesianModel(listOf(line(1 to 1, Double.NaN to 2)), numeric = true).numbers)
        assertNull(cartesianModel(listOf(line()), numeric = true).numbers)
        assertNull(readingOf(series, ChartAxis()).along, "numbers are names on an axis that is not numeric")
        // Moments are read as gapless where their axis' time says so.
        val moments = line(Instant.parse("2026-10-13T00:00:00Z") to 1, Instant.parse("2026-10-15T00:00:00Z") to 2)
        assertEquals(false, readingOf(moments, ChartAxis(time = ChartTime())).along?.gapless)
        assertEquals(true, readingOf(moments, ChartAxis(time = ChartTime(gapless = true))).along?.gapless)
    }

    /**
     * A numeric axis is marked at the multiples of the finest round step, one, two or five of a power of ten, whose
     * marks have room, each written with as many digits as its step needs; a stretch of no length at its one
     * number, and nowhere where no step has room.
     */
    @Test
    fun a_numeric_axis_is_marked_at_the_finest_round_step_that_has_room() {
        val write = { scale: ValueScale, value: Double -> scale.written(value, english) }

        fun texts(
            from: Double,
            to: Double,
            most: Int
        ): List<String> = numberMarks(from, to, write) { it.size <= most }.map { it.text }
        assertEquals(listOf("0", "2", "4", "6", "8", "10"), texts(0.0, 10.0, most = 6))
        assertEquals(listOf("0", "5", "10"), texts(0.0, 10.0, most = 3))
        assertEquals(listOf("0", "10"), texts(0.0, 10.0, most = 2))
        assertEquals(listOf("0.4", "0.6", "0.8"), texts(0.3, 0.9, most = 4))
        assertEquals(listOf("0.5"), texts(0.3, 0.9, most = 1), "a step of one mark, where no finer one has room")
        assertEquals(listOf("-0.5", "0", "0.5"), texts(-0.5, 0.5, most = 3))
        assertEquals(listOf("7"), texts(7.0, 7.0, most = 0))
        assertEquals(emptyList(), texts(0.0, 10.0, most = 0))
        assertEquals(listOf(0.0, 5.0, 10.0), numberMarks(0.0, 10.0, write) { it.size <= 3 }.map { it.at })
    }

    /** A numeric axis given its values marks those the plot covers, each written as it says, and no round steps. */
    @Test
    fun a_numeric_axis_marks_the_places_it_is_given() {
        val axis = ChartAxis(numeric = true, values = listOf(-24.0, -12.0, 0.0, 6.0), format = { "${it.toInt()} h" })
        val along = assertNotNull(readingOf(line(-23 to 1, -11 to 2, 0 to 3), axis).along)
        val marks = along.marks(-23.0, 0.0) { true }
        assertEquals(listOf(-12.0, 0.0), marks.map { it.at }, "the values the plot covers")
        assertEquals(listOf("-12 h", "0 h"), marks.map { it.text })
    }

    /**
     * The numbers stand as far apart along the plot as they are, from the first at its start to the last at its
     * end; the axis is marked at round numbers that have room, written as the axis' format says, and a mark of the
     * chart stands at any number between the first and the last.
     */
    @Test
    fun numbers_stand_as_far_apart_as_they_are() {
        val series = line(0 to 1, 1 to 2, 10 to 3)
        val plot = laid(assertNotNull(readingOf(series).along))
        assertEquals(listOf(0f, 40f, 400f), plot.xs)
        // Ten steps of forty: "10" and a gap are sixteen, and each whole number has room.
        assertEquals((0..10).map { it * 40f }, plot.placeMarks)
        assertEquals((0..10).map { "$it" }, plot.placeLabels.map { it.text })
        // Written longer, "10 metres" and a gap are fifty-eight: every second has room.
        val metres = ChartAxis(numeric = true, format = { "${it.toInt()} metres" })
        val far = laid(assertNotNull(readingOf(series, metres).along))
        assertEquals(listOf(0f, 80f, 160f, 240f, 320f, 400f), far.placeMarks)
        assertEquals("4 metres", far.placeLabels[2].text)

        // Up the plot, which stops over the marks written under it.
        val foot = plot.plot.bottom

        fun at(mark: Any): Rect? = plot.lay(ChartReferenceLine(x = mark)) { -1 }?.room
        assertEquals(Rect(200f, 0f, 200f, foot), at(5))
        assertEquals(Rect(100f, 0f, 100f, foot), at(2.5))
        assertNull(at(11))
        assertNull(at("Five"))
        assertEquals(Rect(100f, 0f, 300f, foot), plot.lay(ChartReferenceBand(x1 = 2.5, x2 = 7.5)) { -1 }?.room)
        // From the right the first number stands at the right.
        assertEquals(listOf(400f, 360f, 0f), laid(assertNotNull(readingOf(series).along), rtl = true).xs)
    }

    /**
     * The axis goes as far as what else it is to take in, past its first place or its last: what the chart's marks
     * at its places stand at. A value between them changes nothing.
     */
    @Test
    fun an_axis_goes_as_far_as_what_it_takes_in() {
        assertEquals(SpanAlong(5.0, 40.0, gap = 10.0), spanOf(listOf(10.0, 20.0), banded = false, listOf(40.0, 5.0)))
        assertEquals(SpanAlong(10.0, 20.0, gap = 10.0), spanOf(listOf(10.0, 20.0), banded = false, listOf(15.0)))
        assertEquals(SpanAlong(5.0, 30.0, gap = 10.0), spanOf(listOf(10.0, 20.0), banded = true, listOf(30.0)))
        val along = assertNotNull(readingOf(line(0 to 1, 1 to 2, 10 to 3)).along).takingIn(listOf(20.0))
        val plot = laid(along)
        assertEquals(listOf(0f, 20f, 200f), plot.xs)
        assertEquals(Rect(400f, 0f, 400f, plot.plot.bottom), plot.lay(ChartReferenceLine(x = 20)) { -1 }?.room)
    }

    /**
     * The chart hands its axis of places the places of its marks to take in: of a line at a place and of both ends
     * of a band, read as its places are, a moment as a moment; a mark at a value has none, and a chart of names no
     * such axis.
     */
    @Test
    fun a_chart_s_axis_takes_in_its_marks() {
        fun day(number: Int): Instant = Instant.parse("2026-10-${number}T00:00:00Z")
        val series = line(day(13) to 1, day(14) to 2)
        val model = cartesianModel(listOf(series))
        val reading = ChartReading(model, ChartAxis(), null, null, null, english)
        val marks = listOf(
            ChartReferenceLine(x = day(20)),
            ChartReferenceBand(x1 = day(11), x2 = day(12)),
            ChartReferenceLine(y = 5),
            ChartReferenceLine(x = "Launch")
        )
        val parts = ChartParts(model, model.runs, reading, ChartLook(ChartStyle(), PAINT, null), marks)
        val also = parts.words(ChartAxes(ChartAxis(), ChartAxis())).along?.also
        assertEquals(listOf(20, 11, 12).map { day(it).toEpochMilliseconds().toDouble() }, also)
        val names = cartesianModel(listOf(line("A" to 1)))
        val named = ChartParts(names, names.runs, ChartReading(names, null, null, null, null, english), parts.look)
        assertNull(named.words(ChartAxes(ChartAxis(), ChartAxis())).along)
    }

    /**
     * Gapless places stand at even steps, as names do; a value between two of them stands between them, as far from
     * each as it is, and one before the first or after the last stands nowhere. Each mark of the axis stands at the
     * first place at it or after it, and of two at one place the later is written there.
     */
    @Test
    fun gapless_places_stand_at_even_steps() {
        val asked = ArrayList<Pair<Double, Double>>()
        val candidates = listOf(0.0 to "a", 5.0 to "b", 10.0 to "c", 30.0 to "d", 60.0 to "e")
        val along = PlacesAlong(
            at = listOf(0.0, 10.0, 40.0, 50.0),
            marks = { from, to, fit ->
                asked += from to to
                candidates.map { (at, text) -> AxisMark(at, text) }.takeIf(fit).orEmpty()
            },
            read = { (it as? Number)?.toDouble() },
            gapless = true
        )
        val plot = laid(along)

        // To the pixel: a third of four hundred is no whole number.
        fun pixels(xs: List<Float?>): List<Int?> = xs.map { it?.roundToInt() }
        assertEquals(listOf(0, 133, 267, 400), pixels(plot.xs))
        assertEquals(133, plot.band.roundToInt())
        assertEquals(listOf(0.0 to 50.0), asked, "the values at the plot's two sides")
        assertEquals(listOf(0, 133, 267), pixels(plot.placeMarks))
        assertEquals(listOf("a", "c", "d"), plot.placeLabels.map { it.text })
        assertEquals(listOf(133, 200, null, null), pixels(listOf(10.0, 25.0, -1.0, 51.0).map(plot::xOf)))
        assertEquals(listOf(0, 400), pixels(listOf(0.0, 50.0).map(plot::xOf)), "the first place and the last")
        // A part of them in view: the values at its sides are found between the places.
        asked.clear()
        laid(along, window = 0f..0.5f)
        assertEquals(listOf(0.0 to 25.0), asked)
        // With bands, each in the middle of its share.
        val banded = laid(along, banded = true)
        assertEquals(listOf(50f, 150f, 250f, 350f), banded.xs)
        assertEquals(100f, banded.band)
        assertEquals(200f, banded.xOf(25.0))
        // One place alone stands in the middle and has all the way; two stand at its ends.
        val one = laid(PlacesAlong(listOf(5.0), { _, _, _ -> emptyList() }, gapless = true))
        assertEquals(listOf(200f) to 400f, one.xs.toList() to one.band)
        assertEquals(200f, one.xOf(5.0))
        val two = laid(PlacesAlong(listOf(5.0, 9.0), { _, _, _ -> emptyList() }, gapless = true))
        assertEquals(listOf(0f, 400f), two.xs.toList())
        assertEquals(100f, two.xOf(6.0))
        // Marks of the chart before or after the places are not taken in.
        assertEquals(listOf(0, 133, 267, 400), pixels(laid(along.takingIn(listOf(100.0))).xs))
    }

    /**
     * The value at a share of the way along places at even steps: between the two places it lies between, and the
     * first or the last outside them; with bands, the places stand in the middle of their shares.
     */
    @Test
    fun the_value_at_a_share_of_even_steps_lies_between_two_places() {
        val steps = listOf(0.0, 10.0, 40.0)
        val points = listOf(0.0, 0.25, 0.5, 0.75, 1.0).map { valueAtStep(steps, it, banded = false) }
        assertEquals(listOf(0.0, 5.0, 10.0, 25.0, 40.0), points)
        val bands = listOf(-1.0, 0.1, 0.5, 2.0).map { valueAtStep(steps, it, banded = true) }
        assertEquals(listOf(0.0, 0.0, 10.0, 40.0), bands)
        assertEquals(7.0, valueAtStep(listOf(7.0), 0.9, banded = false))
    }

    /**
     * A number that is not a whole one is written in the theme's way with a fraction; a mark at a number that is
     * none of the places is said with its number.
     */
    @Test
    fun a_number_is_written_in_the_theme_s_way() {
        val series = line(1 to 1, 2.5 to 2)
        assertEquals(listOf("1", "2.5"), readingOf(series).places)
        val model = cartesianModel(listOf(series), numeric = true)
        val turkish = ChartReading(model, null, null, null, null, PantrixStrings.Turkish)
        assertEquals(listOf("1", "2,5"), turkish.places)
        assertEquals("Peak: 5", readingOf(series).said(ChartReferenceLine(x = 5, label = "Peak")))
        // On a numeric axis the places are written as its format says, where its label says nothing.
        val km = ChartAxis(numeric = true, format = { "${it.roundToInt()} km" })
        assertEquals(listOf("1 km", "3 km"), readingOf(line(1 to 1, 3 to 2), km).places)
        val labelled = ChartAxis(numeric = true, format = { "x" }, label = { "L$it" })
        assertEquals(listOf("L1", "L3"), readingOf(line(1 to 1, 3 to 2), labelled).places)
        assertEquals(listOf("1", "3"), readingOf(line(1 to 1, 3 to 2), ChartAxis(format = { "x" })).places, "names")
        assertEquals("Peak", readingOf(series, ChartAxis()).said(ChartReferenceLine(x = 5, label = "Peak")))
    }

    private companion object {
        /** A chart's colours, each alike: what they are says nothing here. */
        val PAINT = ChartPaint(
            series = listOf(Color.Red),
            grid = Color.Red,
            axis = Color.Red,
            label = Color.Red,
            crosshair = Color.Red,
            tooltipContainer = Color.Red,
            tooltipBorder = Color.Red,
            tooltipText = Color.Red,
            tooltipLabel = Color.Red,
            disabled = Color.Red,
            ring = Color.Red,
            rising = Color.Red,
            falling = Color.Red
        )
    }
}
