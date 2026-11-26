package com.pantrixui.android.components

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.AxisMark
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartReading
import com.pantrixui.android.components.chart.cartesian.ChartReferenceBand
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartTime
import com.pantrixui.android.components.chart.cartesian.ChartYAxis
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.PlacedWords
import com.pantrixui.android.components.chart.cartesian.PlacesAlong
import com.pantrixui.android.components.chart.cartesian.PlotGeometry
import com.pantrixui.android.components.chart.cartesian.PlotMetrics
import com.pantrixui.android.components.chart.cartesian.PlotWords
import com.pantrixui.android.components.chart.cartesian.Room
import com.pantrixui.android.components.chart.cartesian.SecondValues
import com.pantrixui.android.components.chart.cartesian.SpanAlong
import com.pantrixui.android.components.chart.cartesian.ValueScale
import com.pantrixui.android.components.chart.cartesian.cartesianModel
import com.pantrixui.android.components.chart.cartesian.lay
import com.pantrixui.android.components.chart.cartesian.plotGeometry
import com.pantrixui.android.components.chart.cartesian.spanOf
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.time.TimeMark
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * A chart whose places are moments: they stand in the order of time and where their times are, the axis is marked
 * at round moments that have room, marks stand at any moment, and a place is written as a date.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartTimeAxisTest {
    private fun moment(text: String): Instant = Instant.parse(text)

    private fun day(number: Int): Instant = moment("2026-10-${number}T00:00:00Z")

    /** A line through [rows], each a moment and a value. */
    private fun line(
        vararg rows: Pair<Any, Int>,
        key: String = "v"
    ): ChartSeries = LineSeries(key, "Visits", rows.toList(), x = { it.first }, y = { it.second })

    /** An axis of places that reads moments by UTC, whatever the device's clock. */
    private val byUtc = ChartAxis(time = ChartTime(offset = { Duration.ZERO }))

    /**
     * A plot four hundred wide for [moments], in milliseconds, with nothing written beside it; under it the marks
     * [marks] gives, where [labels] says so, in a writing of six pixels to a letter and ten to a line, four from
     * the plot.
     */
    private fun inTime(
        moments: List<Long>,
        banded: Boolean = false,
        rtl: Boolean = false,
        labels: Boolean = false,
        marks: (Long, Long, (List<TimeMark>) -> Boolean) -> List<TimeMark> = { _, _, _ -> emptyList() }
    ): PlotGeometry = plotGeometry(
        size = IntSize(400, 200),
        words = PlotWords(
            places = moments.map { it.toString() },
            placeLabels = labels,
            valueLabels = false,
            banded = banded,
            along = PlacesAlong(
                at = moments.map(Long::toDouble),
                marks = { from, to, fit ->
                    val along = { tried: List<TimeMark> -> tried.map { AxisMark(it.moment.toDouble(), it.text) } }
                    along(marks(from.toLong(), to.toLong()) { fit(along(it)) })
                },
                read = { (it as? Instant)?.toEpochMilliseconds()?.toDouble() }
            )
        ),
        metrics = PlotMetrics(labelGap = 4f, tickSpacing = 40f, reach = 0f),
        rtl = rtl,
        measure = { text -> IntSize(text.length * 6, 10) },
        scale = { ValueScale(0.0, 400.0, 100.0, listOf(0.0, 100.0, 200.0, 300.0, 400.0)) },
        write = { _, value -> value.toInt().toString() }
    )

    private val three = listOf(0L, 10_000L, 40_000L)

    /** How a chart of [series] writes its places, with [axis] for its axis of places. */
    private fun placesOf(
        series: ChartSeries,
        axis: ChartAxis? = byUtc,
        strings: PantrixStrings = PantrixStrings.English
    ): List<String> = ChartReading(cartesianModel(listOf(series)), axis, null, null, null, strings).places

    /**
     * Places that are all moments stand in the order of time, whatever the order of the rows and of the series,
     * and the model keeps when each is. A name among them, and they stand as they are named.
     */
    @Test
    fun places_that_are_moments_stand_in_the_order_of_time() {
        val model = cartesianModel(
            listOf(
                line(day(16) to 4, day(13) to 1, day(14) to 2),
                line(day(15) to 30, day(13) to 10, key = "w")
            )
        )
        assertEquals(listOf<Any>(day(13), day(14), day(15), day(16)), model.places)
        assertEquals(listOf(13, 14, 15, 16).map { day(it).toEpochMilliseconds() }, model.times)
        assertEquals(listOf<Double?>(1.0, 2.0, null, 4.0), model.runs[0].values)
        assertEquals(listOf<Double?>(10.0, null, 30.0, null), model.runs[1].values)
        assertEquals(listOf(0, 3, -1), listOf<Any>(day(13), day(16), day(20)).map(model::indexOf))
        val mixed = cartesianModel(listOf(line(day(16) to 4, "Total" to 9, day(13) to 1)))
        assertEquals(listOf<Any>(day(16), "Total", day(13)), mixed.places)
        assertNull(mixed.times)
        assertNull(cartesianModel(listOf(line("B" to 1, "A" to 2))).times)
        assertNull(cartesianModel(listOf(line())).times)
        assertNull(cartesianModel(emptyList()).times)
    }

    /**
     * The moment at a point of the way a stretch of time is laid along: as far into the stretch as the point is
     * into the way, no earlier than its start and no later than its end. A way of no length is its start.
     */
    @Test
    fun the_moment_at_a_point_is_as_far_into_the_time_as_the_point_is_into_the_way() {
        val span = SpanAlong(0.0, 40_000.0, gap = 10_000.0)
        assertEquals(10_000.0, span.valueAt(along = 25f, length = 100f))
        assertEquals(30_000.0, span.valueAt(along = 75f, length = 100f))
        assertEquals(0.0, span.valueAt(along = -5f, length = 100f))
        assertEquals(40_000.0, span.valueAt(along = 150f, length = 100f))
        assertEquals(0.0, span.valueAt(along = 10f, length = 0f))
        assertEquals(20_000.0, span.valueAt(along = 0.25f, length = 0.5f), "half a pixel's way")
    }

    /**
     * The time a plot covers goes from the first moment to the last, and in a chart with bands half a band more
     * at each end, a band being as long as the nearest two moments are apart.
     */
    @Test
    fun the_time_a_plot_covers_goes_from_the_first_moment_to_the_last() {
        assertEquals(SpanAlong(0.0, 40_000.0, gap = 10_000.0), spanOf(three.map(Long::toDouble), banded = false))
        assertEquals(SpanAlong(-5_000.0, 45_000.0, gap = 10_000.0), spanOf(three.map(Long::toDouble), banded = true))
        assertEquals(SpanAlong(7.0, 7.0, gap = 0.0), spanOf(listOf(7.0), banded = true))
        assertEquals(SpanAlong(7.0, 7.0, gap = 0.0), spanOf(listOf(7.0, 7.0), banded = false))
        assertNull(spanOf(emptyList(), banded = true))
        // Two moments no time apart are not what a band is measured by; two a millisecond apart are.
        assertEquals(SpanAlong(0.0, 40.0, gap = 10.0), spanOf(listOf(0.0, 0.0, 10.0, 40.0), banded = false))
        assertEquals(SpanAlong(0.0, 5.0, gap = 1.0), spanOf(listOf(0.0, 1.0, 5.0), banded = false))
        val span = SpanAlong(100.0, 300.0, gap = 50.0)
        assertEquals(listOf(0.0, 0.25, 1.0, -0.5), listOf(100.0, 150.0, 300.0, 0.0).map(span::share))
        assertEquals(0.5, SpanAlong(7.0, 7.0, gap = 0.0).share(7.0))
        assertEquals(listOf(0f, 100f, 400f, -200f), listOf(100.0, 150.0, 300.0, 0.0).map { span.along(it, 400f) })
        // A third of a way, and three tenths of it, to the pixel.
        assertEquals(120f, SpanAlong(-5_000.0, 45_000.0, gap = 10_000.0).along(10_000.0, 400f))
        assertEquals(100f, SpanAlong(0.0, 3.0, gap = 1.0).along(1.0, 300f))
    }

    /**
     * Moments stand where their times are along the plot, from its start to its end, or from its right in a
     * language read from there; in a chart with bands they keep half a band from each end; and one moment alone
     * stands in the middle.
     */
    @Test
    fun moments_stand_where_their_times_are() {
        val plain = inTime(three)
        assertEquals(Rect(0f, 0f, 400f, 200f), plain.plot)
        assertEquals(listOf(0f, 100f, 400f), plain.xs)
        assertEquals(100f, plain.band)
        assertEquals(listOf(400f, 300f, 0f), inTime(three, rtl = true).xs)
        val banded = inTime(three, banded = true)
        assertEquals(listOf(40f, 120f, 360f), banded.xs)
        assertEquals(80f, banded.band)
        assertEquals(listOf(360f, 280f, 40f), inTime(three, banded = true, rtl = true).xs)
        val alone = inTime(listOf(7L), banded = true)
        assertEquals(listOf(200f), alone.xs)
        assertEquals(400f, alone.band)
        assertEquals(listOf(200f), inTime(listOf(7L)).xs)
        // No moments, and the plot is one of no places.
        val none = inTime(emptyList())
        assertTrue(none.xs.isEmpty())
        assertNull(none.along)
        assertEquals(-1, none.nearest(100f))
    }

    /**
     * A pointer is at the moment nearest it, whatever the way between the moments; a moment's strip goes halfway
     * to its neighbours, and its band half a band to each side.
     */
    @Test
    fun the_nearest_moment_is_pointed_at_and_its_strip_goes_halfway() {
        val plot = inTime(three)
        assertEquals(listOf(0, 0, 1, 1, 2, 2), listOf(-50f, 49f, 51f, 249f, 251f, 999f).map(plot::nearest))
        assertEquals(Rect(0f, 0f, 50f, 200f), plot.strip(0))
        assertEquals(Rect(50f, 0f, 250f, 200f), plot.strip(1))
        assertEquals(Rect(250f, 0f, 400f, 200f), plot.strip(2))
        assertEquals(Rect(50f, 0f, 150f, 200f), plot.bandAt(1))
        assertEquals(Rect(350f, 0f, 400f, 200f), plot.bandAt(2))
        val mirrored = inTime(three, rtl = true)
        assertEquals(listOf(0, 1, 1, 2), listOf(351f, 349f, 151f, 149f).map(mirrored::nearest))
        assertEquals(Rect(150f, 0f, 350f, 200f), mirrored.strip(1))
        assertEquals(Rect(350f, 0f, 400f, 200f), mirrored.strip(0))
        assertEquals(Rect(0f, 0f, 150f, 200f), mirrored.strip(2))
        // With bands the first and the last have half a band past them.
        val banded = inTime(three, banded = true)
        assertEquals(Rect(0f, 0f, 80f, 200f), banded.strip(0))
        assertEquals(Rect(80f, 0f, 240f, 200f), banded.strip(1))
        assertEquals(Rect(240f, 0f, 400f, 200f), banded.strip(2))
        assertEquals(Rect(80f, 0f, 160f, 200f), banded.bandAt(1))
        assertEquals(0, inTime(listOf(7L)).nearest(399f))
        assertEquals(Rect(0f, 0f, 400f, 200f), inTime(listOf(7L)).strip(0))
    }

    /**
     * The axis is asked for the marks of the time the plot covers, and takes the first that have room: the widest
     * of them, with a gap, no wider than the way between the nearest two. They are written under where they
     * stand, moved into the box, and one that would then stand on the one before it is left out.
     */
    @Test
    fun the_axis_is_marked_by_the_marks_that_have_room() {
        fun marked(
            at: List<Long>,
            letters: Int
        ): List<TimeMark> = at.mapIndexed { index, moment ->
            TimeMark(moment, ('a' + index).toString().repeat(letters))
        }
        val asked = ArrayList<Pair<Long, Long>>()

        fun plot(
            candidates: List<List<TimeMark>>,
            banded: Boolean = false,
            rtl: Boolean = false,
            labels: Boolean = true
        ): PlotGeometry = inTime(three, banded, rtl, labels) { from, to, fit ->
            asked += from to to
            candidates.firstOrNull(fit).orEmpty()
        }
        val five = marked(listOf(0L, 10_000L, 20_000L, 30_000L, 40_000L), letters = 17)
        val wide = marked(listOf(0L, 20_000L, 40_000L), letters = 32)
        // A hundred between five marks: seventeen letters and the gap are a hundred and six, and have no room.
        val taken = plot(listOf(five, wide))
        assertEquals(listOf(0f, 200f, 400f), taken.placeMarks)
        assertEquals(listOf(0L to 40_000L), asked)
        // Sixteen letters and the gap are a hundred: just the room.
        assertEquals(5, plot(listOf(marked(five.map { it.moment }, letters = 16), wide)).placeMarks.size)
        // Two hundred between three: thirty-two letters fit, thirty-three do not, and then there are no marks.
        assertEquals(emptyList(), plot(listOf(marked(wide.map { it.moment }, letters = 33))).placeMarks)
        assertTrue(plot(listOf(marked(wide.map { it.moment }, letters = 33))).placeLabels.isEmpty())
        // The way between two marks is what counts, wherever along the plot they stand.
        val inner = listOf(10_000L, 20_000L, 30_000L)
        assertEquals(listOf(100f, 200f, 300f), plot(listOf(marked(inner, letters = 16))).placeMarks)
        assertEquals(emptyList(), plot(listOf(marked(inner, letters = 17))).placeMarks)
        // One mark alone has the plot's width.
        assertEquals(listOf(100f), plot(listOf(marked(listOf(10_000L), letters = 66))).placeMarks)
        assertEquals(emptyList(), plot(listOf(marked(listOf(10_000L), letters = 67))).placeMarks)
        // Under the plot, four from it: the first is moved in from the left and the last from the right; the one
        // between them would stand on the first, and is left out.
        val a = "a".repeat(32)
        val c = "c".repeat(32)
        assertEquals(listOf(PlacedWords(a, 0f, 190f), PlacedWords(c, 208f, 190f)), taken.placeLabels)
        assertEquals(Rect(0f, 0f, 400f, 186f), taken.plot)
        val short = plot(listOf(marked(wide.map { it.moment }, letters = 2)))
        val written = listOf(PlacedWords("aa", 0f, 190f), PlacedWords("bb", 194f, 190f), PlacedWords("cc", 388f, 190f))
        assertEquals(written, short.placeLabels)
        // Laid out from the right the marks stand the other way about, and are written from the left all the same.
        val mirrored = plot(listOf(marked(wide.map { it.moment }, letters = 2)), rtl = true)
        assertEquals(listOf(400f, 200f, 0f), mirrored.placeMarks)
        assertEquals(listOf("cc", "bb", "aa"), mirrored.placeLabels.map { it.text })
        assertEquals(listOf(0f, 194f, 388f), mirrored.placeLabels.map { it.x })
        // An axis that writes nothing still has its marks: its grid stands at them.
        val silent = plot(listOf(wide), labels = false)
        assertTrue(silent.placeLabels.isEmpty())
        assertEquals(listOf(0f, 200f, 400f), silent.placeMarks)
        // With bands the time goes half a band past each end, and the marks are asked for all of it.
        asked.clear()
        val banded = plot(listOf(marked(listOf(-5_000L, 20_000L, 45_000L), letters = 2)), banded = true)
        assertEquals(listOf(-5_000L to 45_000L), asked)
        assertEquals(listOf(0f, 200f, 400f), banded.placeMarks)
        // A plot of names has its grid at its places.
        val named = plotGeometry(
            size = IntSize(400, 200),
            words = PlotWords(listOf("A", "B", "C"), placeLabels = false, valueLabels = false),
            metrics = PlotMetrics(labelGap = 4f, tickSpacing = 40f, reach = 0f),
            rtl = false,
            measure = { text -> IntSize(text.length * 6, 10) },
            scale = { ValueScale(0.0, 400.0, 100.0, listOf(0.0, 400.0)) },
            write = { _, value -> value.toInt().toString() }
        )
        assertEquals(named.xs, named.placeMarks)
        assertNull(named.xOf(0L))
    }

    /**
     * A mark's label that would begin just where the one before it ends, with its gap, is written; a pixel
     * nearer, and it is left out.
     */
    @Test
    fun a_label_that_just_clears_the_one_before_it_is_written() {
        val room = Room(IntSize(400, 200), PlotMetrics(labelGap = 4f, tickSpacing = 40f, reach = 0f), rtl = false) {
            IntSize(it.length * 6, 10)
        }
        val plot = Rect(0f, 0f, 400f, 186f)

        fun texts(second: Float): List<String> =
            room.markLabels(listOf(0f to "aaaa", second to "bbbb"), plot).map { it.text }
        // The first is twenty-four wide and moved in to the box's left: the next may begin at twenty-eight, which
        // a mark at forty has it do.
        assertEquals(listOf("aaaa", "bbbb"), texts(40f))
        assertEquals(listOf("aaaa"), texts(39f))
        assertEquals(listOf("aaaa"), texts(30f))
        val labels = room.markLabels(listOf(300f to "cc", 100f to "aaaa", 200f to "bbbb"), plot)
        val places = listOf("aaaa" to 88f, "bbbb" to 188f, "cc" to 294f)
        val written = places.map { (text, x) -> PlacedWords(text, x, 190f) }
        assertEquals(written, labels)
    }

    /**
     * A chart with two axes of values has one time: what is read by the second axis stands at the same moments,
     * in bands as wide.
     */
    @Test
    fun the_second_axis_plot_keeps_the_chart_s_time() {
        val second = SecondValues(
            scale = { ValueScale(0.0, 80.0, 20.0, listOf(0.0, 20.0, 40.0, 60.0, 80.0)) },
            write = { _, value -> value.toInt().toString() }
        )
        val plot = plotGeometry(
            size = IntSize(400, 200),
            words = PlotWords(
                places = three.map { it.toString() },
                placeLabels = false,
                valueLabels = false,
                banded = true,
                along = PlacesAlong(three.map(Long::toDouble), { _, _, _ -> emptyList() })
            ),
            metrics = PlotMetrics(labelGap = 4f, tickSpacing = 40f, reach = 0f),
            rtl = false,
            measure = { text -> IntSize(text.length * 6, 10) },
            scale = { ValueScale(0.0, 400.0, 100.0, listOf(0.0, 100.0, 200.0, 300.0, 400.0)) },
            write = { _, value -> value.toInt().toString() },
            second = second
        )
        val bySecond = plot.readBy(ChartYAxis.Second)
        assertEquals(80.0, bySecond.scale.most)
        assertEquals(plot.xs, bySecond.xs)
        assertEquals(80f, plot.band)
        assertEquals(80f, bySecond.band)
        assertEquals(200f, bySecond.xOf(20_000L))
        assertEquals(plot.strip(1), bySecond.strip(1))
        assertEquals(1, bySecond.nearest(130f))
        // A plot of two names with bands: each has half of it.
        val two = plotGeometry(
            size = IntSize(400, 200),
            words = PlotWords(listOf("A", "B"), placeLabels = false, valueLabels = false, banded = true),
            metrics = PlotMetrics(labelGap = 4f, tickSpacing = 40f, reach = 0f),
            rtl = false,
            measure = { text -> IntSize(text.length * 6, 10) },
            scale = { ValueScale(0.0, 400.0, 100.0, listOf(0.0, 400.0)) },
            write = { _, value -> value.toInt().toString() }
        )
        assertEquals(200f, two.band)
    }

    /** A moment of the time a plot covers stands along it by its time; one before it or after it stands nowhere. */
    @Test
    fun a_moment_of_the_plot_s_time_stands_along_it() {
        val plot = inTime(three)
        assertEquals(listOf(0f, 200f, 400f), listOf(0L, 20_000L, 40_000L).map(plot::xOf))
        assertEquals(listOf<Float?>(null, null), listOf(-1L, 40_001L).map(plot::xOf))
        assertEquals(300f, inTime(three, rtl = true).xOf(10_000L))
        assertEquals(200f, inTime(three, banded = true).xOf(20_000L))
        assertEquals(0f, inTime(three, banded = true).xOf(-5_000L))
        assertEquals(200f, inTime(listOf(7L)).xOf(7L))
        assertNull(inTime(listOf(7L)).xOf(8L))
    }

    /**
     * A mark stands at any moment of the plot's time, a place of the chart or not; a band goes from a moment to
     * another, or to an end of the plot, and no further than the plot; and what is no moment, or wholly out of
     * the plot's time, has no place.
     */
    @Test
    fun a_mark_stands_at_any_moment_of_the_plot_s_time() {
        val plot = inTime(three)

        fun at(milliseconds: Long): Instant = Instant.fromEpochMilliseconds(milliseconds)

        fun line(x: Any): Rect? {
            val mark = ChartReferenceLine(x = x)
            return plot.lay(mark) { place -> if (place == at(10_000)) 1 else -1 }?.room
        }

        fun band(
            from: Any?,
            to: Any?,
            of: PlotGeometry = plot
        ): Rect? = of.lay(ChartReferenceBand(x1 = from, x2 = to)) { -1 }?.room
        assertEquals(Rect(200f, 0f, 200f, 200f), line(at(20_000)))
        assertEquals(Rect(100f, 0f, 100f, 200f), line(at(10_000)))
        assertEquals(Rect(400f, 0f, 400f, 200f), line(at(40_000)))
        assertNull(line(at(40_001)))
        assertNull(line(at(-1)))
        assertNull(line("Launch"))
        assertEquals(Rect(100f, 0f, 300f, 200f), band(at(10_000), at(30_000)))
        assertEquals(Rect(100f, 0f, 300f, 200f), band(at(30_000), at(10_000)))
        assertEquals(Rect(100f, 0f, 400f, 200f), band(at(10_000), null))
        assertEquals(Rect(0f, 0f, 300f, 200f), band(null, at(30_000)))
        assertEquals(Rect(0f, 0f, 300f, 200f), band(at(-90_000), at(30_000)))
        assertEquals(Rect(100f, 0f, 400f, 200f), band(at(10_000), at(90_000)))
        assertEquals(Rect(0f, 0f, 400f, 200f), band(at(-1), at(40_001)))
        assertNull(band(at(-9), at(-1)))
        assertNull(band(at(40_001), at(40_009)))
        assertEquals(Rect(400f, 0f, 400f, 200f), band(at(40_000), at(40_009)))
        assertEquals(Rect(0f, 0f, 0f, 200f), band(at(-9), at(0)))
        assertFalse(assertNotNull(plot.lay(ChartReferenceBand(x1 = at(10_000), x2 = at(30_000))) { -1 }).across)
        assertNull(band("Mon", at(30_000)))
        assertNull(band(at(10_000), "Fri"))
        assertEquals(Rect(100f, 0f, 300f, 200f), band(at(10_000), at(30_000), of = inTime(three, rtl = true)))
    }

    /**
     * A place that is a moment is written as a date, down to what tells the chart's places apart, by the clock
     * the axis names; as the axis' `label` says, where it says; and a mark at a moment is told with its date.
     */
    @Test
    fun a_place_that_is_a_moment_is_written_as_a_date() {
        val english = PantrixStrings.English
        val days = cartesianModel(listOf(line(day(14) to 2, day(13) to 1)))
        val read = ChartReading(days, byUtc, null, null, null, english)
        assertEquals(listOf("Oct 13, 2026", "Oct 14, 2026"), read.places)
        val two = line(day(14) to 2, day(13) to 1)
        val hours = line(moment("2026-10-13T09:30:00Z") to 1, day(13) to 2)
        assertEquals(listOf("Oct 13, 2026 00:00", "Oct 13, 2026 09:30"), placesOf(hours))
        val months = line(moment("2026-01-01T00:00:00Z") to 1, moment("2026-03-01T00:00:00Z") to 2)
        assertEquals(listOf("Oca 2026", "Mar 2026"), placesOf(months, strings = PantrixStrings.Turkish))
        // By another clock the same moments are other days.
        val east = ChartAxis(time = ChartTime(offset = { Duration.parse("10h") }))
        assertEquals(listOf("Oct 13, 2026 10:00", "Oct 14, 2026 10:00"), placesOf(two, east))
        // As the caller writes a moment, told the unit; and as the axis' label says before that.
        val counting: (Instant, Any) -> String = { at, unit -> "${at.epochSeconds / 86_400} $unit" }
        val counted = ChartTime(format = counting, offset = { Duration.ZERO })
        assertEquals(listOf("20739 Day", "20740 Day"), placesOf(two, ChartAxis(time = counted)))
        val labelled = ChartAxis(label = { "L" + (it as Instant).epochSeconds / 86_400 }, time = counted)
        assertEquals(listOf("L20739", "L20740"), placesOf(two, labelled))
        // The marks of a stretch of the chart's time, of the finest step that fits.
        val time = assertNotNull(read.along)
        assertEquals(listOf(day(13), day(14)).map { it.toEpochMilliseconds().toDouble() }, time.at)
        val marks = time.marks(time.at.first(), time.at.last()) { it.size <= 3 }
        assertEquals(listOf("Oct 13", "12:00", "Oct 14"), marks.map { it.text })
        // A chart of names has no time, and one with no axis of places reads its moments by the device's clock.
        assertNull(ChartReading(cartesianModel(listOf(line("A" to 1))), byUtc, null, null, null, english).along)
        assertEquals(2, placesOf(two, axis = null).count { "2026" in it })
        // A mark is told with the date it stands at: a place of the chart, or any other moment.
        assertEquals("Launch: Oct 14, 2026", read.said(ChartReferenceLine(x = day(14), label = "Launch")))
        assertEquals("Launch: Oct 20, 2026", read.said(ChartReferenceLine(x = day(20), label = "Launch")))
        val sale = ChartReferenceBand(x1 = day(13), x2 = day(20), label = "Sale")
        assertEquals("Sale: Oct 13, 2026 \u2013 Oct 20, 2026", read.said(sale))
        assertEquals("Launch", read.said(ChartReferenceLine(x = "Soon", label = "Launch")))
    }

    /**
     * On the screen: the places are read out in the order of time and as dates, a day with no row leaves a gap,
     * and the tooltip's heading is the date.
     */
    @Test
    fun a_chart_of_moments_is_read_in_the_order_of_time() = runComposeUiTest {
        val state = ChartState()
        val bars = BarSeries("v", "Visits", listOf(16 to 4, 13 to 1, 14 to 2), x = { day(it.first) }, y = { it.second })
        setContent {
            TestTheme {
                Visits(series = listOf(bars), xAxis = byUtc, yAxis = null, state = state)
            }
        }
        val said = listOf("Oct 13, 2026: 1", "Oct 14, 2026: 2", "Oct 16, 2026: 4")
        assertEquals(said, (1..3).map { saidOf(chartPlace(it)) })
        // Three days from the first to the last and a band a day wide: four days across the plot. The strips
        // meet halfway between the moments: a day in, and two and a half days in.
        val strips = (1..3).map { boundsOf(chartPlace(it)) }
        val wide = (strips[2].right - strips[0].left).value
        val meets = strips.take(2).map { (it.right - strips[0].left).value / wide }
        assertTrue(abs(meets[0] - 1f / 4f) < 0.01f, "the first two meet a day in: $meets")
        assertTrue(abs(meets[1] - 2.5f / 4f) < 0.01f, "the last two meet two and a half days in: $meets")
        onNodeWithTag(CHART_PLOT).performMouseInput { moveTo(overPlace(2)) }
        waitForIdle()
        assertEquals(listOf("Oct 14, 2026", "Visits", "2"), tooltipTexts())
        assertEquals(day(14), state.selection?.x)
    }
}
