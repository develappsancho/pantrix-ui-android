package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.ChartMark
import com.pantrixui.android.components.chart.cartesian.ChartReferenceBand
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.ChartYAxis
import com.pantrixui.android.components.chart.cartesian.Extent
import com.pantrixui.android.components.chart.cartesian.LaidMark
import com.pantrixui.android.components.chart.cartesian.Level
import com.pantrixui.android.components.chart.cartesian.PlotGeometry
import com.pantrixui.android.components.chart.cartesian.PlotMetrics
import com.pantrixui.android.components.chart.cartesian.PlotWords
import com.pantrixui.android.components.chart.cartesian.SecondValues
import com.pantrixui.android.components.chart.cartesian.coveredBy
import com.pantrixui.android.components.chart.cartesian.isWithin
import com.pantrixui.android.components.chart.cartesian.lay
import com.pantrixui.android.components.chart.cartesian.linesOf
import com.pantrixui.android.components.chart.cartesian.plotGeometry
import com.pantrixui.android.components.chart.cartesian.valueScale
import com.pantrixui.android.components.chart.cartesian.valueScaleBeside
import com.pantrixui.android.components.chart.cartesian.wordPlaces
import com.pantrixui.android.components.chart.cartesian.wordsOf
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Where a chart's marks lie in its plot, and where their words begin: a line at a value or at a place, a band
 * between two. Worked out in the plot of the geometry's tests: 400 by 240, an axis from nought to four hundred, and
 * a type seven pixels to a letter and fourteen tall, which puts the plot from 29 to 390 and from 10 to 218.
 */
@RunWith(RobolectricTestRunner::class)
class ChartMarkLayoutTest {
    private fun plot(
        places: List<String> = MONTHS,
        rtl: Boolean = false,
        banded: Boolean = false,
        width: Int = 400
    ): PlotGeometry = plotGeometry(
        size = IntSize(width, 240),
        words = PlotWords(places, banded = banded),
        metrics = PlotMetrics(labelGap = 8f, tickSpacing = 40f, reach = 10f),
        rtl = rtl,
        measure = { text -> IntSize(text.length * 7, 14) },
        scale = { about -> valueScale(Extent(0.0, 400.0), null, about, fromNought = false) },
        write = { _, value -> value.toInt().toString() },
        second = SecondValues(
            scale = { first -> valueScaleBeside(first, Extent(0.0, 80.0), null, fromNought = false) },
            write = { _, value -> value.toInt().toString() }
        )
    )

    private fun PlotGeometry.laid(
        mark: ChartMark,
        places: List<String> = MONTHS
    ): LaidMark? = lay(mark) { places.indexOf(it) }

    private fun PlotGeometry.roomOf(
        mark: ChartMark,
        places: List<String> = MONTHS
    ): Rect? = laid(mark, places)?.room

    /** Where the words of [laid] begin when no other words are in their way. */
    private fun PlotGeometry.wordsFirstAt(
        laid: LaidMark,
        words: IntSize
    ): Offset = wordPlaces(laid, words).first()

    /** A line at a value lies across the plot at that value's level, by the axis it names. */
    @Test
    fun a_line_at_a_value_lies_across_the_plot_at_its_level() {
        val plot = plot()
        val line = assertNotNull(plot.laid(ChartReferenceLine(y = 200)))
        assertEquals(Rect(left = 29f, top = 114f, right = 390f, bottom = 114f), line.room)
        assertTrue(line.across)
        // The ends of the axis are in the plot: a line at nought and one at four hundred are drawn.
        assertEquals(listOf(218f, 10f), listOf(0, 400).map { plot.roomOf(ChartReferenceLine(y = it))?.top })
        // A value past an end of the axis has no place in the plot: 403 would be a pixel and a half over its top,
        // and 401 is within the pixel a rounding leaves.
        assertEquals(listOf(null, null), listOf(500, -50).map { plot.roomOf(ChartReferenceLine(y = it)) })
        assertNull(plot.roomOf(ChartReferenceLine(y = 403)))
        assertNotNull(plot.roomOf(ChartReferenceLine(y = 401)))
        assertNull(plot.roomOf(ChartReferenceLine(y = -3)))
        // By the second axis, which goes to eighty, forty is where two hundred is by the first.
        assertEquals(114f, plot.roomOf(ChartReferenceLine(y = 40, axis = ChartYAxis.Second))?.top)
        assertNull(plot.roomOf(ChartReferenceLine(y = 200, axis = ChartYAxis.Second)))
    }

    /** A line at a place lies up the plot where the place stands; a place the chart does not have has none. */
    @Test
    fun a_line_at_a_place_lies_up_the_plot_where_the_place_stands() {
        val plot = plot()
        val line = assertNotNull(plot.laid(ChartReferenceLine(x = "Mar")))
        assertEquals(Rect(left = plot.xs[2], top = 10f, right = plot.xs[2], bottom = 218f), line.room)
        assertTrue(!line.across)
        assertNull(plot.laid(ChartReferenceLine(x = "Never")))
        // In a chart whose places have bands it stands in the middle of the place's band.
        val quarters = plot(QUARTERS, banded = true, width = 399)
        assertEquals(254f, quarters.roomOf(ChartReferenceLine(x = "Q3"), QUARTERS)?.left)
    }

    /**
     * A band between two values lies across the plot between their levels, on whole pixels, whichever is given
     * first. With one end it goes from it to the end of the axis, and it goes no further than the axis does.
     */
    @Test
    fun a_band_between_two_values_lies_between_their_levels() {
        val plot = plot()
        val band = assertNotNull(plot.laid(ChartReferenceBand(y1 = 100, y2 = 300)))
        assertEquals(Rect(left = 29f, top = 62f, right = 390f, bottom = 166f), band.room)
        assertTrue(band.across)
        assertEquals(band.room, plot.roomOf(ChartReferenceBand(y1 = 300, y2 = 100)))
        // From three hundred up to the axis' top, and from its foot up to a hundred.
        assertEquals(Rect(29f, 10f, 390f, 62f), plot.roomOf(ChartReferenceBand(y1 = 300)))
        assertEquals(Rect(29f, 166f, 390f, 218f), plot.roomOf(ChartReferenceBand(y2 = 100)))
        assertEquals(plot.plot, plot.roomOf(ChartReferenceBand(y1 = -100, y2 = 900)))
        // A level between two pixels is laid on the nearer: 150 of 400 is at 140, and 151 at 139.48.
        assertEquals(Rect(29f, 139f, 390f, 140f), plot.roomOf(ChartReferenceBand(y1 = 150, y2 = 151)))
        // By the second axis twenty to sixty of eighty is the same band.
        assertEquals(band.room, plot.roomOf(ChartReferenceBand(y1 = 20, y2 = 60, axis = ChartYAxis.Second)))
    }

    /**
     * What a card that stands across the plot covers, where the places are points: what is drawn at each place
     * whose point is within a mark of the card, half the reach to each side of it, and no more.
     */
    @Test
    fun a_card_covers_the_places_whose_points_are_within_a_mark_of_it() {
        val plot = plot()
        val (march, april, may) = listOf(2, 3, 4).map { plot.xs[it] }

        fun covered(across: ClosedFloatingPointRange<Float>): List<ClosedFloatingPointRange<Float>> =
            coveredBy(across, plot) { index -> listOf(listOf(Level(index * 100.0, ChartYAxis.First))) }

        fun at(vararg indexes: Int): List<ClosedFloatingPointRange<Float>> =
            indexes.map { plot.y(it * 100.0).let { y -> y..y } }
        // The reach is ten: a point five past the card's side is under it, and six past it is not.
        assertEquals(at(2, 3), covered((march + 2f)..(april + 1f)))
        assertEquals(at(3, 4), covered((april - 1f)..(may - 2f)))
        assertEquals(at(), covered((april + 6f)..(may - 6f)))
    }

    /**
     * A band between two places goes from the one to the other up the whole plot: where the places are points, from
     * half the way to the place before the first to half the way to the place after the last, and from the start of
     * the first's band to the end of the last's where they have bands.
     */
    @Test
    fun a_band_between_two_places_goes_from_the_one_to_the_other() {
        val plot = plot()
        // March stands at 94.6 and May at 160.3, the places 32.8 apart: half the way on is 16.4.
        val band = assertNotNull(plot.laid(ChartReferenceBand(x1 = "Mar", x2 = "May")))
        assertEquals(Rect(left = 78f, top = 10f, right = 177f, bottom = 218f), band.room)
        assertTrue(!band.across)
        assertEquals(band.room, plot.roomOf(ChartReferenceBand(x1 = "May", x2 = "Mar")))
        // A band of one place is as wide as the room the place has.
        assertEquals(Rect(78f, 10f, 111f, 218f), plot.roomOf(ChartReferenceBand(x1 = "Mar", x2 = "Mar")))
        // With one end: on to the last place, or from the first, and no further than the plot.
        assertEquals(Rect(308f, 10f, 390f, 218f), plot.roomOf(ChartReferenceBand(x1 = "Oct")))
        assertEquals(Rect(29f, 10f, 78f, 218f), plot.roomOf(ChartReferenceBand(x2 = "Feb")))
        assertNull(plot.laid(ChartReferenceBand(x1 = "Mar", x2 = "Never")))
        assertNull(plot.laid(ChartReferenceBand(x1 = "Never")))
        // Four bands of ninety from 29: the second and the third are from 119 to 299, and one alone is its band.
        val quarters = plot(QUARTERS, banded = true, width = 399)
        assertEquals(Rect(119f, 10f, 299f, 218f), quarters.roomOf(ChartReferenceBand(x1 = "Q2", x2 = "Q3"), QUARTERS))
        assertEquals(Rect(119f, 10f, 209f, 218f), quarters.roomOf(ChartReferenceBand(x1 = "Q2", x2 = "Q2"), QUARTERS))
        assertEquals(quarters.plot, quarters.roomOf(ChartReferenceBand(x1 = "Q1"), QUARTERS))
        // From the right the same two bands are the mirror of them.
        val fromTheRight = plot(QUARTERS, rtl = true, banded = true, width = 399)
        val mirrored = fromTheRight.roomOf(ChartReferenceBand(x1 = "Q2", x2 = "Q3"), QUARTERS)
        assertEquals(Rect(100f, 10f, 280f, 218f), mirrored)
        // A chart with no places has no band between them; the band of a chart's one place of points is all of it.
        assertNull(plot(emptyList()).laid(ChartReferenceBand(x1 = "Q1"), emptyList()))
        val one = plot(listOf("Only"))
        assertEquals(one.plot, one.roomOf(ChartReferenceBand(x1 = "Only", x2 = "Only"), listOf("Only")))
    }

    /**
     * The words of a line across the plot are over its end, at the side lines end, half a gap from it, and under it
     * where it is too near the plot's top.
     */
    @Test
    fun a_line_across_the_plot_has_its_words_over_its_end() {
        val words = IntSize(42, 14)
        val plot = plot()
        val middle = assertNotNull(plot.laid(ChartReferenceLine(y = 200)))
        assertEquals(Offset(390f - 4f - 42f, 114f - 4f - 14f), plot.wordsFirstAt(middle, words))
        // Three hundred and ninety is five pixels under the plot's top: there is no room over it.
        val high = assertNotNull(plot.laid(ChartReferenceLine(y = 390)))
        assertEquals(Offset(344f, 19f), plot.wordsFirstAt(high, words))
        val fromTheRight = plot(rtl = true)
        val mirrored = assertNotNull(fromTheRight.laid(ChartReferenceLine(y = 200)))
        assertEquals(Offset(fromTheRight.plot.left + 4f, 96f), fromTheRight.wordsFirstAt(mirrored, words))
    }

    /**
     * The words of a line up the plot are beside its top: after it, as lines go, and before it where they have no
     * room after.
     */
    @Test
    fun a_line_up_the_plot_has_its_words_beside_its_top() {
        val words = IntSize(42, 14)
        val plot = plot()
        val march = assertNotNull(plot.laid(ChartReferenceLine(x = "Mar")))
        assertEquals(Offset(99f, 14f), plot.wordsFirstAt(march, words))
        val december = assertNotNull(plot.laid(ChartReferenceLine(x = "Dec")))
        assertEquals(Offset(390f - 4f - 42f, 14f), plot.wordsFirstAt(december, words))
        // November stands at 357.2: words of 28 end inside the plot after it, and words of 29 a hair outside.
        val november = assertNotNull(plot.laid(ChartReferenceLine(x = "Nov")))
        assertEquals(Offset(361f, 14f), plot.wordsFirstAt(november, IntSize(28, 14)))
        assertEquals(Offset(324f, 14f), plot.wordsFirstAt(november, IntSize(29, 14)))
        // From the right lines go on to the left: the words end half a gap before the line.
        val fromTheRight = plot(rtl = true)
        val mirrored = assertNotNull(fromTheRight.laid(ChartReferenceLine(x = "Mar")))
        assertEquals(Offset(259f, 14f), fromTheRight.wordsFirstAt(mirrored, words))
        val last = assertNotNull(fromTheRight.laid(ChartReferenceLine(x = "Dec")))
        assertEquals(Offset(14f, 14f), fromTheRight.wordsFirstAt(last, words))
    }

    /**
     * Words that end exactly at the plot's end have room after their line, and so have words that begin exactly at
     * its start, from the right; and a box is within another whose edges it shares.
     */
    @Test
    fun words_that_reach_the_plot_s_edge_exactly_have_room() {
        val plot = plot()
        // January stands at the plot's start, 29: words of 357 after it, half a gap on, end at 390, its end.
        val january = assertNotNull(plot.laid(ChartReferenceLine(x = "Jan")))
        assertEquals(Offset(33f, 14f), plot.wordPlaces(january, IntSize(357, 14)).first())
        assertEquals(Offset(29f - 4f - 358f, 14f), plot.wordPlaces(january, IntSize(358, 14)).first())
        // From the right it stands at the plot's end, 371, and words of 357 before it begin at its start, 10.
        val fromTheRight = plot(rtl = true)
        val mirrored = assertNotNull(fromTheRight.laid(ChartReferenceLine(x = "Jan")))
        assertEquals(Offset(10f, 14f), fromTheRight.wordPlaces(mirrored, IntSize(357, 14)).first())
        assertEquals(Offset(375f, 14f), fromTheRight.wordPlaces(mirrored, IntSize(358, 14)).first())
        val box = Rect(10f, 20f, 110f, 70f)
        assertTrue(box.isWithin(box))
        assertTrue(Rect(11f, 21f, 109f, 69f).isWithin(box))
        // A pixel out at any one side, it is not.
        val out = listOf(box.copy(left = 9f), box.copy(top = 19f), box.copy(right = 111f), box.copy(bottom = 71f))
        assertEquals(listOf(false, false, false, false), out.map { it.isWithin(box) })
    }

    /** The words of a band are in its corner, at its top where lines start, half a gap from its edges. */
    @Test
    fun a_band_has_its_words_in_its_corner() {
        val words = IntSize(42, 14)
        val plot = plot()
        val across = assertNotNull(plot.laid(ChartReferenceBand(y1 = 100, y2 = 300)))
        assertEquals(Offset(33f, 66f), plot.wordsFirstAt(across, words))
        val up = assertNotNull(plot.laid(ChartReferenceBand(x1 = "Mar", x2 = "May")))
        assertEquals(Offset(82f, 14f), plot.wordsFirstAt(up, words))
        val fromTheRight = plot(rtl = true)
        val mirrored = assertNotNull(fromTheRight.laid(ChartReferenceBand(y1 = 100, y2 = 300)))
        assertEquals(Offset(371f - 4f - 42f, 66f), fromTheRight.wordsFirstAt(mirrored, words))
    }

    /**
     * The words of two marks do not stand on one another: each mark has a second place for its words, the other
     * side of its line, and takes it where the first is taken by the words of a mark before it. Words that would
     * stand on others at both places are written at the first, and a mark with no label has no words.
     */
    @Test
    fun the_words_of_two_marks_keep_off_one_another() {
        val plot = plot()
        val measure: (String) -> IntSize = { IntSize(it.length * 7, 14) }

        fun written(vararg marks: ChartMark): List<Pair<String, Offset>> =
            plot.wordsOf(marks.mapNotNull { plot.laid(it) }, measure).map { it.text to it.room.topLeft }
        // By itself each is at its first place: the target over its line's end, the launch after its line's top.
        // A line at 360 is at 30.8, and October stands at 324.4.
        val target = ChartReferenceLine(y = 360, label = "Target")
        val launch = ChartReferenceLine(x = "Oct", label = "New")
        assertEquals(listOf("Target" to Offset(344f, 13f)), written(target))
        assertEquals(listOf("New" to Offset(328f, 14f)), written(launch))
        // Together, the one that comes second is at its other place: under its line, or before it.
        assertEquals(listOf("New" to Offset(328f, 14f), "Target" to Offset(344f, 35f)), written(launch, target))
        assertEquals(listOf("Target" to Offset(344f, 13f), "New" to Offset(299f, 14f)), written(target, launch))
        val ofTarget = plot.wordPlaces(assertNotNull(plot.laid(target)), IntSize(42, 14))
        assertEquals(listOf(Offset(344f, 13f), Offset(344f, 35f)), ofTarget)
        val ofLaunch = plot.wordPlaces(assertNotNull(plot.laid(launch)), IntSize(21, 14))
        assertEquals(listOf(Offset(328f, 14f), Offset(299f, 14f)), ofLaunch)
        // A second place that is not inside the plot is no place: over a line at the plot's top, before a line
        // at its start. Words that have no other place are written at their first, on whatever stands there.
        val high = assertNotNull(plot.laid(ChartReferenceLine(y = 390, label = "Target")))
        assertEquals(listOf(Offset(344f, 19f)), plot.wordPlaces(high, IntSize(42, 14)))
        val early = assertNotNull(plot.laid(ChartReferenceLine(x = "Jan", label = "New")))
        assertEquals(listOf(Offset(33f, 14f)), plot.wordPlaces(early, IntSize(21, 14)))
        val under = ChartReferenceLine(y = 392, label = "Limit")
        assertEquals(listOf(Offset(344f, 19f), Offset(351f, 18f)), written(high.mark, under).map { it.second })
        // Three lines at one value: the first over it, the second under it, and the third, with both places
        // taken, over it again.
        val again = ChartReferenceLine(y = 360, label = "Aim")
        val third = ChartReferenceLine(y = 360, label = "End")
        assertEquals(
            listOf(Offset(344f, 13f), Offset(365f, 35f), Offset(365f, 13f)),
            written(target, again, third).map { it.second }
        )
        // A band has one place: words that stand on others there are written there all the same.
        val one = ChartReferenceBand(y1 = 100, y2 = 300, label = "Usual")
        val same = ChartReferenceBand(y1 = 150, y2 = 300, label = "Again")
        assertEquals(listOf("Usual" to Offset(33f, 66f), "Again" to Offset(33f, 66f)), written(one, same))
        assertEquals(emptyList(), written(ChartReferenceLine(y = 200), ChartReferenceBand(x1 = "Mar")))
        assertEquals(Rect(33f, 66f, 33f + 35f, 80f), plot.wordsOf(listOfNotNull(plot.laid(one)), measure).single().room)
    }

    private companion object {
        val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val QUARTERS = listOf("Q1", "Q2", "Q3", "Q4")
    }

    /**
     * A line of a mark covers its own width, half of it on each side of where it stands, which the labels of values
     * keep off: a line across the plot as tall as it is wide, and a line up the plot as wide. A band covers nothing
     * of that kind, and nor does a line drawn no width at all.
     */
    @Test
    fun a_line_covers_its_own_width() {
        val across = LaidMark(ChartReferenceLine(y = 1), Rect(10f, 50f, 110f, 50f), across = true)
        val up = LaidMark(ChartReferenceLine(x = "a"), Rect(30f, 0f, 30f, 80f), across = false)
        val band = LaidMark(ChartReferenceBand(y1 = 1, y2 = 2), Rect(10f, 20f, 110f, 40f), across = true)
        val marks = listOf(across, up, band)
        assertEquals(listOf(Rect(10f, 48f, 110f, 52f), Rect(28f, -2f, 32f, 82f)), linesOf(marks, width = 4f))
        val thin = listOf(Rect(10f, 49.5f, 110f, 50.5f), Rect(29.5f, -0.5f, 30.5f, 80.5f))
        assertEquals(thin, linesOf(marks, width = 1f))
        assertEquals(emptyList(), linesOf(marks, width = 0f))
    }
}
