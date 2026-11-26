package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.ChartYAxis
import com.pantrixui.android.components.chart.cartesian.Extent
import com.pantrixui.android.components.chart.cartesian.PlacedWords
import com.pantrixui.android.components.chart.cartesian.PlacesAlong
import com.pantrixui.android.components.chart.cartesian.PlotGeometry
import com.pantrixui.android.components.chart.cartesian.PlotMetrics
import com.pantrixui.android.components.chart.cartesian.PlotWords
import com.pantrixui.android.components.chart.cartesian.SecondValues
import com.pantrixui.android.components.chart.cartesian.WHOLE
import com.pantrixui.android.components.chart.cartesian.bar
import com.pantrixui.android.components.chart.cartesian.clearest
import com.pantrixui.android.components.chart.cartesian.plotGeometry
import com.pantrixui.android.components.chart.cartesian.room
import com.pantrixui.android.components.chart.cartesian.start
import com.pantrixui.android.components.chart.cartesian.valueScale
import com.pantrixui.android.components.chart.cartesian.valueScaleBeside
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * Where a chart's plot, its places and what is written around it stand in the box the chart has: worked out here in
 * a type that is seven pixels to a letter and fourteen tall, so that every number can be said in advance.
 */
@RunWith(RobolectricTestRunner::class)
class ChartGeometryTest {
    private fun laidOut(
        size: IntSize = IntSize(400, 240),
        words: PlotWords = PlotWords(MONTHS),
        rtl: Boolean = false,
        most: Double = 400.0,
        metrics: PlotMetrics = PlotMetrics(labelGap = GAP, tickSpacing = SPACING, reach = REACH),
        second: SecondValues? = null
    ): PlotGeometry = plotGeometry(
        size = size,
        words = words,
        metrics = metrics,
        rtl = rtl,
        measure = { text -> IntSize(text.length * LETTER, LINE) },
        scale = { about -> valueScale(Extent(0.0, most), null, about, fromNought = false) },
        write = { _, value -> value.toInt().toString() },
        second = second
    )

    /** A second axis from nought to eighty, by twenties beside an axis of four steps, written as whole numbers. */
    private val toEighty = SecondValues(
        scale = { first -> valueScaleBeside(first, Extent(0.0, 80.0), null, fromNought = false) },
        write = { _, value -> value.toInt().toString() }
    )

    /** Four places with bands in a plot 360 wide, from 29 to 389: a band is ninety. Bars four apart, 24 at the most. */
    private fun banded(
        rtl: Boolean = false,
        places: List<String> = QUARTERS,
        barMaxWidth: Float = 24f,
        share: Float = 0.7f
    ): PlotGeometry = laidOut(
        size = IntSize(399, 240),
        words = PlotWords(places, banded = true),
        rtl = rtl,
        metrics = PlotMetrics(GAP, SPACING, REACH, 4f, barMaxWidth, barRadius = 3f, barBandShare = share)
    )

    /**
     * In a chart whose places have bands each place has an equal share of the plot's width and stands in the middle
     * of it: its strip is its band, and a pointer is at the place whose band it is in.
     */
    @Test
    fun a_place_with_a_band_stands_in_the_middle_of_it() {
        val geometry = banded()
        assertEquals(Rect(left = 29f, top = 10f, right = 389f, bottom = 218f), geometry.plot)
        assertEquals(listOf(74f, 164f, 254f, 344f), geometry.xs)
        assertEquals(90f, geometry.band)
        assertTrue(geometry.banded)
        assertEquals(Rect(left = 29f, top = 10f, right = 119f, bottom = 218f), geometry.strip(0))
        assertEquals(Rect(left = 299f, top = 10f, right = 389f, bottom = 218f), geometry.strip(3))
        assertEquals(listOf(0, 0, 1, 3, 3), listOf(-40f, 118f, 120f, 300f, 900f).map(geometry::nearest))
        // Every name is written under the middle of its band: two letters, fourteen pixels wide.
        assertEquals(QUARTERS, geometry.placeLabels.map { it.text })
        assertEquals(listOf(67f, 157f, 247f, 337f), geometry.placeLabels.map { it.x })
        val fromTheRight = banded(rtl = true)
        assertEquals(Rect(left = 10f, top = 10f, right = 370f, bottom = 218f), fromTheRight.plot)
        assertEquals(listOf(325f, 235f, 145f, 55f), fromTheRight.xs)
        assertEquals(Rect(left = 280f, top = 10f, right = 370f, bottom = 218f), fromTheRight.strip(0))
        // One place has the whole plot for its band; and the places of a chart of lines are points, as they were.
        val one = banded(places = listOf("Q1"))
        assertEquals(listOf(209f) to 360f, one.xs to one.band)
        assertFalse(laidOut().banded)
    }

    /** Names that are wider than a band are turned and left out by the rule that leaves the names of points out. */
    @Test
    fun names_wider_than_their_bands_are_left_out_by_the_rule() {
        // Twelve bands of thirty: a name of five letters with its gap needs forty-three, and is turned; turned, a
        // line and a gap need thirty-one, and every second has room, and the last.
        val long = List(12) { "N${1000 + it}" }
        val geometry = banded(places = long)
        assertEquals(30f, geometry.band)
        val written = long.filterIndexed { index, _ -> index % 2 == 0 }.dropLast(1) + long.last()
        assertEquals(written, geometry.placeLabels.map { it.text })
        assertTrue(geometry.placeLabels.all { it.turn != 0f })
        // Two bands of a hundred and eighty: of two names of twenty-five letters, 183 with the gap, the first.
        val two = listOf("A".repeat(25), "B".repeat(25))
        assertEquals(two.take(1), banded(places = two).placeLabels.map { it.text })
    }

    /**
     * The bars of a place share the middle of its band: seven tenths of it, or the share the style gives them, or
     * less where they would be wider than a bar is let be, a gap apart. A bar goes from the level it stands on to the
     * level it reaches.
     */
    @Test
    fun the_bars_of_a_place_share_the_middle_of_its_band() {
        val geometry = banded()
        // Two bars of 24 with a gap of four: 52 across, about the middle of the first band, which is at 74.
        assertEquals(Rect(left = 48f, top = 114f, right = 72f, bottom = 218f), geometry.bar(0, 0, 2, 0.0, 200.0))
        assertEquals(Rect(left = 76f, top = 10f, right = 100f, bottom = 114f), geometry.bar(0, 1, 2, 200.0, 400.0))
        assertEquals(Rect(left = 242f, top = 114f, right = 266f, bottom = 218f), geometry.bar(2, 0, 1, 0.0, 200.0))
        // With no most to a bar's width, seven tenths of the band: one bar of 63, laid on whole pixels, or three
        // of eighteen with two gaps of four, 62 about the middle of the second band, which is at 164.
        val wide = banded(barMaxWidth = Float.POSITIVE_INFINITY)
        val alone = wide.bar(0, 0, 1, 0.0, 400.0)
        assertEquals(listOf(43f, 106f), listOf(alone.left, alone.right))
        assertEquals(
            listOf(133f to 151f, 155f to 173f, 177f to 195f),
            (0..2).map { slot -> wide.bar(1, slot, 3, 0.0, 100.0).let { it.left to it.right } }
        )
        // A style that gives the bars half of the band: one bar of 45, and nine tenths, one of 81.
        val half = banded(barMaxWidth = Float.POSITIVE_INFINITY, share = 0.5f).bar(0, 0, 1, 0.0, 400.0)
        assertEquals(listOf(52f, 97f), listOf(half.left, half.right))
        assertEquals(81f, banded(barMaxWidth = Float.POSITIVE_INFINITY, share = 0.9f).bar(0, 0, 1, 0.0, 400.0).width)
        // From the right the first bar of a place is the one at the right.
        val fromTheRight = banded(rtl = true)
        assertEquals(Rect(left = 327f, top = 114f, right = 351f, bottom = 218f), fromTheRight.bar(0, 0, 2, 0.0, 200.0))
        assertEquals(Rect(left = 299f, top = 114f, right = 323f, bottom = 218f), fromTheRight.bar(0, 1, 2, 0.0, 200.0))
    }

    /**
     * A bar behind the others is as wide as all the bars of its place and the gaps between them, from either side,
     * and as wide as one bar where none stands beside it.
     */
    @Test
    fun a_bar_behind_the_others_is_as_wide_as_all_of_them() {
        val geometry = banded()
        assertEquals(Rect(left = 48f, top = 114f, right = 100f, bottom = 218f), geometry.bar(0, WHOLE, 2, 0.0, 200.0))
        val fromTheRight = banded(rtl = true).bar(0, WHOLE, 2, 0.0, 200.0)
        assertEquals(Rect(left = 299f, top = 114f, right = 351f, bottom = 218f), fromTheRight)
        val one = geometry.bar(2, 0, 1, 0.0, 200.0)
        assertEquals(one, geometry.bar(2, WHOLE, 0, 0.0, 200.0))
        assertEquals(one, geometry.bar(2, WHOLE, 1, 0.0, 200.0))
        val three = banded(barMaxWidth = Float.POSITIVE_INFINITY).bar(1, WHOLE, 3, 0.0, 100.0)
        assertEquals(133f to 195f, three.left to three.right)
    }

    /**
     * Bars too thin for their gap stand closer: the gap takes no more than a quarter of a bar's own room, in whole
     * pixels, and a bar is a pixel wide at the least.
     */
    @Test
    fun thin_bars_stand_closer() {
        // Sixty bands of six, the first about 32: 4.2 for two bars, two pixels each, with no pixel left for a gap.
        val geometry = banded(places = List(60) { "$it" })
        val first = geometry.bar(0, 0, 2, 0.0, 400.0)
        val second = geometry.bar(0, 1, 2, 0.0, 400.0)
        assertEquals(listOf(30f to 32f, 32f to 34f), listOf(first, second).map { it.left to it.right })
        // Three hundred and sixty bands of one: what is left for a bar is under a pixel, and the bar is one.
        val thinnest = banded(places = List(360) { "$it" }).bar(0, 0, 2, 0.0, 400.0)
        assertEquals(1f, thinnest.width)
        // Twelve bands of thirty: 21 for two bars, of which the gap may take two pixels and a little.
        val twelve = banded(places = List(12) { "$it" })
        val pair = (0..1).map { twelve.bar(0, it, 2, 0.0, 400.0) }
        assertEquals(2f, pair[1].left - pair[0].right)
        assertEquals(listOf(10f, 10f), pair.map { it.width })
    }

    /** A bar stops at the end of the axis: a level past it is drawn no further than the axis goes. */
    @Test
    fun a_bar_stops_at_the_end_of_the_axis() {
        val geometry = banded()
        assertEquals(listOf(10f, 218f), geometry.bar(0, 0, 1, -50.0, 900.0).let { listOf(it.top, it.bottom) })
        // A bar that goes down is the same rectangle as the one that goes up between the same levels.
        assertEquals(geometry.bar(0, 0, 1, 100.0, 300.0), geometry.bar(0, 0, 1, 300.0, 100.0))
        assertEquals(listOf(218f, 114f, 10f, 10f), listOf(-5.0, 200.0, 400.0, 401.0).map(geometry::yWithin))
        // A level between two pixels is laid on the nearer: 150 of 400 is at 140, and 151 at 139.48.
        assertEquals(listOf(140f, 139f), listOf(150.0, 151.0).map { geometry.bar(0, 0, 1, 0.0, it).top })
    }

    /**
     * The room is given from the outside in: half a line over the plot for the topmost value's writing, a line and
     * a gap under it for the places, the widest value and a gap beside it, and at the far side what a mark on the
     * last point reaches.
     */
    @Test
    fun the_plot_is_what_is_left_inside_what_is_written_around_it() {
        val geometry = laidOut()
        // 208 pixels of height have room for five steps of forty: 0 to 400 by hundreds, the widest three letters.
        assertEquals(listOf(0.0, 100.0, 200.0, 300.0, 400.0), geometry.scale.marks)
        assertEquals(Rect(left = 29f, top = 10f, right = 390f, bottom = 218f), geometry.plot)
        assertEquals(listOf(218f, 166f, 114f, 62f, 10f), geometry.markLevels)
        assertEquals(218f, geometry.base)
    }

    /**
     * A second axis of values has its room at the plot's far side: the widest of its values and a gap, as the first
     * has at the near one. Its values are written there beside the first axis' lines, and what is read by it
     * stands by it.
     */
    @Test
    fun a_second_axis_is_written_at_the_plot_s_far_side() {
        val geometry = laidOut(words = PlotWords(MONTHS, secondLabels = true), second = toEighty)
        // Two letters and a gap, twenty-two, in the place of the ten a mark on the last point reaches.
        assertEquals(Rect(left = 29f, top = 10f, right = 378f, bottom = 218f), geometry.plot)
        assertEquals(listOf(0.0, 20.0, 40.0, 60.0, 80.0), geometry.second?.marks)
        assertEquals(listOf("0", "20", "40", "60", "80"), geometry.secondLabels.map { it.text })
        assertTrue(geometry.secondLabels.all { it.x == 386f }, "a gap after the plot: ${geometry.secondLabels}")
        assertEquals(geometry.valueLabels.map { it.y }, geometry.secondLabels.map { it.y }, "at the first's lines")
        // What is read by the second axis stands by it: forty of eighty is where two hundred of four hundred is.
        val bySecond = geometry.readBy(ChartYAxis.Second)
        assertEquals(114f to 114f, geometry.y(200.0) to bySecond.y(40.0))
        assertEquals(geometry.second, bySecond.scale)
        assertEquals(geometry.plot to geometry.xs, bySecond.plot to bySecond.xs)
        assertSame(geometry, geometry.readBy(ChartYAxis.First))
        assertSame(bySecond, bySecond.readBy(ChartYAxis.Second))
        // From the right the first axis is at the right and the second at the left, its values ending a gap away.
        val fromTheRight = laidOut(words = PlotWords(MONTHS, secondLabels = true), rtl = true, second = toEighty)
        assertEquals(Rect(left = 22f, top = 10f, right = 371f, bottom = 218f), fromTheRight.plot)
        assertEquals(listOf(7f, 0f, 0f, 0f, 0f), fromTheRight.secondLabels.map { it.x })
        assertTrue(fromTheRight.valueLabels.all { it.x == 379f })
    }

    /**
     * A second axis that writes nothing takes no room: the plot is what it is without one, and what is read by the
     * axis is set out by it all the same. A chart with no second axis has none to stand by but its first.
     */
    @Test
    fun a_second_axis_that_writes_nothing_takes_no_room() {
        val unwritten = laidOut(second = toEighty)
        assertEquals(laidOut().plot, unwritten.plot)
        assertEquals(emptyList(), unwritten.secondLabels)
        assertEquals(114f, unwritten.readBy(ChartYAxis.Second).y(40.0))
        // Words for a second axis that the chart does not have are no words.
        val none = laidOut(words = PlotWords(MONTHS, secondLabels = true, secondTitle = "Share"))
        assertEquals(laidOut().plot, none.plot)
        assertNull(none.second)
        assertNull(none.secondTitle)
        assertEquals(emptyList(), none.secondLabels)
        assertSame(none, none.readBy(ChartYAxis.Second))
    }

    /** The second axis' title is turned along the far side, outside its values, as the first's is along the near. */
    @Test
    fun the_second_axis_title_stands_outside_its_values() {
        val words = PlotWords(MONTHS, secondLabels = true, secondTitle = "Share")
        val titled = laidOut(words = words, second = toEighty)
        // A line and a gap more at the far side: 44 in all.
        assertEquals(356f, titled.plot.right)
        assertEquals(PlacedWords("Share", x = 386f, y = 114f - 17.5f), titled.secondTitle)
        assertTrue(titled.secondLabels.all { it.x == 364f })
        val fromTheRight = laidOut(words = words, rtl = true, second = toEighty)
        assertEquals(0f, fromTheRight.secondTitle?.x)
        assertEquals(44f, fromTheRight.plot.left)
        // A title alone, with no values written, still has its room.
        val alone = laidOut(words = PlotWords(MONTHS, secondTitle = "Share"), second = toEighty)
        assertEquals(400f - 10f - 22f, alone.plot.right)
    }

    /**
     * Where the values are written at their marks, a line of writing and a gap are kept over the plot: the label of
     * a value at the very top of the axis has room there.
     */
    @Test
    fun values_written_at_their_marks_have_room_over_the_plot() {
        val geometry = laidOut(words = PlotWords(MONTHS, headroom = true))
        assertEquals(Rect(left = 29f, top = 22f, right = 390f, bottom = 218f), geometry.plot)
        assertEquals(listOf(0.0, 100.0, 200.0, 300.0, 400.0), geometry.scale.marks)
    }

    /**
     * The room over the plot is the most that is asked of it: what a mark on a point reaches, half a line where
     * values are written beside either axis, and a line and a gap where they are written at their marks.
     */
    @Test
    fun the_room_over_the_plot_is_the_most_that_is_asked_of_it() {
        // A mark that reaches half a pixel asks for less than any writing does.
        val thin = PlotMetrics(labelGap = GAP, tickSpacing = SPACING, reach = 0.5f)

        fun top(
            words: PlotWords,
            second: SecondValues? = null
        ): Float = laidOut(words = words, metrics = thin, second = second).plot.top
        assertEquals(7f, top(PlotWords(MONTHS)), "half a line for the first axis' values")
        assertEquals(0.5f, top(PlotWords(MONTHS, valueLabels = false)), "nothing written: the mark's reach")
        val secondAlone = PlotWords(MONTHS, valueLabels = false, secondLabels = true)
        assertEquals(7f, top(secondAlone, toEighty), "half a line for the second axis' values")
        assertEquals(22f, top(PlotWords(MONTHS, valueLabels = false, headroom = true)), "a line and a gap")
        assertEquals(22f, top(PlotWords(MONTHS, headroom = true)))
    }

    /** The first place is at the plot's start, the last at its end, and the others at even steps between. */
    @Test
    fun the_places_stand_at_even_steps_from_the_plot_s_start_to_its_end() {
        val geometry = laidOut()
        assertEquals(MONTHS.size, geometry.xs.size)
        assertEquals(29f to 390f, geometry.xs.first() to geometry.xs.last())
        val steps = geometry.xs.zipWithNext { one, next -> next - one }
        steps.forEach { step -> assertEquals(361f / 11f, step, absoluteTolerance = HAIR) }
        assertEquals(Offset(geometry.xs[2], 114f), geometry.point(2, 200.0))
        assertNull(geometry.point(2, null))
    }

    /** A value is written beside its mark, its middle at the mark's height and its end a gap from the plot. */
    @Test
    fun a_marked_value_is_written_beside_its_mark() {
        val geometry = laidOut()
        assertEquals(
            listOf(
                PlacedWords("0", x = 14f, y = 211f),
                PlacedWords("100", x = 0f, y = 159f),
                PlacedWords("200", x = 0f, y = 107f),
                PlacedWords("300", x = 0f, y = 55f),
                PlacedWords("400", x = 0f, y = 3f)
            ),
            geometry.valueLabels
        )
    }

    /** A place is written under where it stands, its middle under it, and moved in where it would leave the box. */
    @Test
    fun a_place_is_written_under_where_it_stands() {
        val geometry = laidOut()
        assertEquals(MONTHS, geometry.placeLabels.map { it.text })
        assertTrue(geometry.placeLabels.all { it.y == 226f }, "a gap under the plot: ${geometry.placeLabels}")
        assertEquals(29f - 10.5f, geometry.placeLabels.first().x)
        assertEquals(geometry.xs[5] - 10.5f, geometry.placeLabels[5].x)
        // The last would end ten pixels and a half past the plot's end, which is ten from the box's: it is moved in.
        assertEquals(379f, geometry.placeLabels.last().x)
    }

    /**
     * Where the places do not all have room, every second is written, or every third: counted from the first, by
     * the widest of them and a gap, and the same ones for every width between two such steps. The last is written
     * all the same, and the one before it that it would stand on is left out.
     */
    @Test
    fun places_that_have_no_room_are_left_out_by_a_rule() {
        fun written(width: Int): List<String> = laidOut(size = IntSize(width, 240)).placeLabels.map { it.text }
        // A place and a gap are 29 pixels; the way from a place to the next is the plot's width in eleven.
        assertEquals(MONTHS, written(400))
        assertEquals(MONTHS, written(358))
        val everySecond = listOf("Jan", "Mar", "May", "Jul", "Sep", "Dec")
        assertEquals(everySecond, written(357))
        assertEquals(everySecond, written(320))
        assertTrue(laidOut(size = IntSize(320, 240)).placeLabels.all { it.turn == 0f }, "flat while the box has room")
    }

    /**
     * Where more of the places have room turned than flat, they are turned back an eighth to end under where they
     * stand: flat, a name and a gap are as far apart as two written ones stand at the least, and turned, a line and a
     * gap across their slant, 31 pixels here. Every so many are written by the same rule, and the last; a name that
     * would reach out of the box at its side, or further down than a third of it, is cut short. Under the plot they
     * take the room they reach down to. Short names, of which no more have room turned, stay flat.
     */
    @Test
    fun places_that_have_more_room_turned_are_turned() {
        val names = "January February March April May June July August September October November December"
        val full = PlotWords(names.split(" "))

        fun laid(width: Int): PlotGeometry = laidOut(size = IntSize(width, 240), words = full)
        val wide = laid(400)
        assertTrue(wide.placeLabels.all { it.turn == -45f }, "turned back an eighth: ${wide.placeLabels}")
        // All twelve have room turned, where flat every third would; the first is cut short at the box's side.
        val written = listOf("Jan\u2026") + full.places.drop(1)
        assertEquals(written, wide.placeLabels.map { it.text })
        // Each ends under its place, May the fifth, a gap under the plot and as far again as its middle reaches up.
        assertEquals(wide.xs[4], wide.placeLabels[4].x)
        assertEquals(GAP + LINE / 2f / sqrt(2f), wide.placeLabels.first().y - wide.plot.bottom, 0.01f)
        // The plot gives up the room the turned names reach down to: the widest, September, and a line, slanted.
        val reach = (9 * LETTER + LINE) / sqrt(2f)
        assertEquals(240f - GAP - reach, wide.plot.bottom, 0.5f)
        val everySecond = listOf("Jan\u2026", "March", "May", "July", "September", "December")
        assertEquals(everySecond, laid(318).placeLabels.map { it.text })
        assertEquals(listOf("Jan\u2026", "April", "July", "December"), laid(200).placeLabels.map { it.text })
        assertEquals(listOf("Jan\u2026", "May", "December"), laid(140).placeLabels.map { it.text })
        assertEquals(listOf("Jan\u2026"), laid(60).placeLabels.map { it.text })
        // A box with almost no room writes as much of the first as stays in it under its place, and breaks nothing.
        assertEquals(listOf("J\u2026"), laid(20).placeLabels.map { it.text })
        // The names of three letters have no more room turned: they stay flat, every second of them.
        assertTrue(laidOut(size = IntSize(318, 240)).placeLabels.all { it.turn == 0f })
        // One long name: all have room turned, and it is cut short at a third of the box's height.
        val long = laidOut(words = PlotWords(listOf("A", "B", "A much longer place", "D", "E", "F", "G", "H")))
        assertEquals(listOf("A", "B", "A much longer\u2026", "D", "E", "F", "G", "H"), long.placeLabels.map { it.text })
        assertTrue(240f - long.plot.bottom <= 240f / 3f + GAP + 1f, "no further than a third: ${long.plot}")
    }

    /**
     * Turned from the left, a name ends at its place and reaches back down to the left; from the right it begins
     * there and reaches down to the right. What it covers is the box around it as it is turned.
     */
    @Test
    fun a_turned_name_covers_the_box_around_it() {
        val back = PlacedWords("Jan", x = 100f, y = 50f, turn = -45f)
        val on = PlacedWords("Jan", x = 100f, y = 50f, turn = 45f)
        val size = IntSize(28, 14)
        // Twenty-eight wide and fourteen tall, an eighth turned: (28 + 7) and 7 over the root of two.
        val far = 35f / sqrt(2f)
        val near = 7f / sqrt(2f)
        val left = back.room(size)
        assertEquals(100f - far, left.left, 0.01f)
        assertEquals(100f + near, left.right, 0.01f)
        assertEquals(50f - near, left.top, 0.01f)
        assertEquals(50f + far, left.bottom, 0.01f)
        val right = on.room(size)
        assertEquals(100f - near, right.left, 0.01f)
        assertEquals(100f + far, right.right, 0.01f)
        assertEquals(left.top to left.bottom, right.top to right.bottom)
        assertEquals(Rect(100f, 50f, 128f, 64f), PlacedWords("Jan", 100f, 50f).room(size))
        // Where the box begins before it is turned: ending at the point, or beginning there, its middle at it.
        assertEquals(Offset(72f, 43f), back.start(size))
        assertEquals(Offset(100f, 43f), on.start(size))
        assertEquals(Offset(100f, 50f), PlacedWords("Jan", 100f, 50f).start(size))
    }

    /**
     * A turned name at the very side of the box, where not one letter of it has room to reach down, is moved in as far
     * as it reaches, where it is the first or the last: from the left the first, from the right the first too.
     */
    @Test
    fun an_end_with_no_room_at_the_side_is_moved_in() {
        // Nothing written beside the plot: it begins ten from the box's side, where the first place stands.
        val words = PlotWords(List(12) { "January" }, valueLabels = false)
        val left = laidOut(size = IntSize(200, 240), words = words).placeLabels.first()
        // Seven letters and half a line, slanted: (49 + 7) over the root of two.
        val reach = 56f / sqrt(2f)
        assertEquals("January" to reach, left.text to left.x)
        val right = laidOut(size = IntSize(200, 240), words = words, rtl = true).placeLabels.first()
        assertEquals("January" to 200f - reach, right.text to right.x)
    }

    /**
     * Two names have the way between them: long ones that have not are turned. Names that are not written are not
     * turned, and nor are the marks of an axis of moments or numbers, which are marked at round values that have
     * room: the plot keeps a flat line's room under it.
     */
    @Test
    fun only_names_that_are_written_are_turned() {
        val two = PlotWords(listOf("A long first name", "A long last name"))
        // A name of seventeen letters and its gap are 127 wide; the way across a box of 120 is less.
        val turned = laidOut(size = IntSize(120, 240), words = two).placeLabels
        assertTrue(turned.isNotEmpty() && turned.all { it.turn == -45f }, "$turned")
        val flat = 240f - GAP - LINE
        assertEquals(flat, laidOut(words = PlotWords(listOf("A", "B"))).plot.bottom)
        val unwritten = laidOut(size = IntSize(120, 240), words = two.copy(placeLabels = false))
        assertEquals(240f - REACH, unwritten.plot.bottom, "no room for names that are not written")
        val along = PlacesAlong(listOf(0.0, 1.0), { _, _, _ -> emptyList() })
        val marked = laidOut(size = IntSize(120, 240), words = two.copy(along = along))
        assertEquals(flat, marked.plot.bottom, "a flat line's room under an axis of values")
    }

    /**
     * Laid out from the right, the places run from the right and the values are written at the right: the mirror of
     * the chart laid out from the left.
     */
    @Test
    fun a_chart_from_the_right_is_the_mirror_of_the_one_from_the_left() {
        val left = laidOut()
        val right = laidOut(rtl = true)
        assertTrue(right.rtl && !left.rtl)
        assertEquals(Rect(left = 10f, top = 10f, right = 371f, bottom = 218f), right.plot)
        // To a hair: a browser keeps a Float's sums in a Double, and the two charts round differently there.
        assertEquals(left.xs.size, right.xs.size)
        left.xs.zip(right.xs).forEach { (from, mirrored) ->
            assertEquals(400f - from, mirrored, absoluteTolerance = HAIR)
        }
        assertEquals(371f to 10f, right.xs.first() to right.xs.last())
        assertEquals(listOf(379f, 379f, 379f, 379f, 379f), right.valueLabels.map { it.x })
        assertEquals(left.valueLabels.map { it.y }, right.valueLabels.map { it.y })
        assertEquals(MONTHS, right.placeLabels.map { it.text })
        assertEquals(371f - 10.5f, right.placeLabels.first().x)
        assertEquals(0f, right.placeLabels.last().x)
    }

    /** An axis that writes nothing takes no room for it: the plot goes out to what a mark on a point reaches. */
    @Test
    fun an_axis_that_writes_nothing_takes_no_room() {
        val bare = laidOut(words = PlotWords(MONTHS, placeLabels = false, valueLabels = false))
        assertEquals(Rect(left = 10f, top = 10f, right = 390f, bottom = 230f), bare.plot)
        assertEquals(emptyList(), bare.valueLabels)
        assertEquals(emptyList(), bare.placeLabels)
        val noValues = laidOut(words = PlotWords(MONTHS, valueLabels = false))
        assertEquals(Rect(left = 10f, top = 10f, right = 390f, bottom = 218f), noValues.plot)
        val noPlaces = laidOut(words = PlotWords(MONTHS, placeLabels = false))
        assertEquals(Rect(left = 29f, top = 10f, right = 390f, bottom = 230f), noPlaces.plot)
        assertNull(bare.placeTitle)
        assertNull(bare.valueTitle)
    }

    /**
     * A title takes a line and a gap: under the places, in the middle of the plot's width, and turned along the
     * side of the values, in the middle of the plot's height.
     */
    @Test
    fun the_titles_stand_outside_what_is_written_at_the_axes() {
        val titled = laidOut(words = PlotWords(MONTHS, placeTitle = "Month", valueTitle = "Visits"))
        // A line and a gap less of height: 186 pixels have room for four steps, and the marks are the same.
        assertEquals(Rect(left = 51f, top = 10f, right = 390f, bottom = 196f), titled.plot)
        assertEquals(PlacedWords("Month", x = 220.5f - 17.5f, y = 226f), titled.placeTitle)
        assertEquals(PlacedWords("Visits", x = 0f, y = 103f - 21f), titled.valueTitle)
        val fromTheRight = laidOut(words = PlotWords(MONTHS, valueTitle = "Visits"), rtl = true)
        assertEquals(386f, fromTheRight.valueTitle?.x)
        assertEquals(349f, fromTheRight.plot.right)
    }

    /** As many values are marked as have room, two at the least and eight at the most, or as many as the axis says. */
    @Test
    fun as_many_values_are_marked_as_have_room() {
        fun steps(
            height: Int,
            marks: Int = 0,
            most: Double = 840.0
        ): Int {
            val words = PlotWords(MONTHS, marks = marks)
            return laidOut(size = IntSize(400, height), words = words, most = most).scale.marks.size - 1
        }
        // 840 in so many steps of at least forty pixels: by 500, by 200, by 200, by 200 and, with all the room, by 200.
        assertEquals(listOf(2, 5, 5, 5, 5), listOf(60, 240, 400, 2000, 20000).map { steps(it) })
        assertEquals(9, steps(height = 240, marks = 9))
        assertEquals(1, steps(height = 2000, marks = 1))
        // Three hundred in two steps is by 200, and in three by 100: a plot with room for none still has two.
        assertEquals(2, steps(height = 60, most = 300.0))
        assertEquals(listOf(0.0, 200.0, 400.0), laidOut(size = IntSize(400, 60), most = 300.0).scale.marks)
    }

    /** The place nearest a pointer is the one whose strip it is in: halfway to each neighbour. */
    @Test
    fun a_pointer_is_at_the_place_nearest_it() {
        val geometry = laidOut()
        val way = 361f / 11f
        assertEquals(0, geometry.nearest(-50f))
        assertEquals(0, geometry.nearest(29f + way / 2f - 1f))
        assertEquals(1, geometry.nearest(29f + way / 2f + 1f))
        assertEquals(5, geometry.nearest(geometry.xs[5]))
        assertEquals(11, geometry.nearest(9000f))
        val fromTheRight = laidOut(rtl = true)
        assertEquals(0, fromTheRight.nearest(371f))
        assertEquals(0, fromTheRight.nearest(9000f))
        assertEquals(11, fromTheRight.nearest(-50f))
        assertEquals(3, fromTheRight.nearest(fromTheRight.xs[3] + 2f))
    }

    /** A place's strip is the plot from halfway to the place before it to halfway to the one after it. */
    @Test
    fun a_place_s_strip_goes_halfway_to_its_neighbours() {
        val geometry = laidOut()
        val half = 361f / 22f
        val first = geometry.strip(0)
        assertEquals(listOf(29f, 10f, 218f), listOf(first.left, first.top, first.bottom))
        assertEquals(29f + half, first.right, absoluteTolerance = HAIR)
        val third = geometry.strip(3)
        assertEquals(geometry.xs[3] - half, third.left, absoluteTolerance = HAIR)
        assertEquals(geometry.xs[3] + half, third.right, absoluteTolerance = HAIR)
        assertEquals(390f, geometry.strip(11).right)
        val fromTheRight = laidOut(rtl = true)
        assertEquals(371f, fromTheRight.strip(0).right)
        assertEquals(10f, fromTheRight.strip(11).left)
    }

    /** One place stands in the middle of the plot and has all of it; a chart of no places has none to point at. */
    @Test
    fun one_place_stands_in_the_middle_and_none_is_no_place() {
        val one = laidOut(words = PlotWords(listOf("Only")))
        assertEquals(listOf(one.plot.center.x), one.xs)
        assertEquals(one.plot, one.strip(0))
        assertEquals(listOf(0, 0, 0), listOf(-5f, 900f, one.plot.center.x).map(one::nearest))
        val none = laidOut(words = PlotWords(emptyList()))
        assertEquals(emptyList(), none.xs)
        assertEquals(-1, none.nearest(100f))
        assertEquals(emptyList(), none.placeLabels)
    }

    /** A box too small for anything has a plot of no size and breaks nothing. */
    @Test
    fun a_box_with_no_room_has_a_plot_of_no_size() {
        listOf(IntSize.Zero, IntSize(5, 5), IntSize(400, 0), IntSize(0, 240)).forEach { size ->
            listOf(false, true).forEach { rtl ->
                val geometry = laidOut(size = size, rtl = rtl)
                assertTrue(geometry.plot.width >= 0f && geometry.plot.height >= 0f, "$size: ${geometry.plot}")
                assertTrue(geometry.xs.all { it.isFinite() }, "$size: ${geometry.xs}")
                assertTrue(geometry.nearest(3f) in MONTHS.indices, "$size")
                assertTrue(geometry.strip(0).width >= 0f, "$size: ${geometry.strip(0)}")
            }
        }
    }

    /**
     * A card with no room beside its place stands at the height at which it covers the fewest of the values that
     * are pointed at, each of them a mark about where it stands, and at the first of two heights that cover as few.
     * A mark that only touches the card's edge is not covered.
     */
    @Test
    fun a_card_over_its_place_stands_where_it_covers_the_fewest_values() {
        // A card fifty tall at the top, from 0 to 50, or at the foot, from 150 to 200. A mark is ten across.
        fun topFirst(vararg values: Float): Int = clearest(listOf(0, 150), 50, values.toList(), mark = 10f)

        fun footFirst(vararg values: Float): Int = clearest(listOf(150, 0), 50, values.toList(), mark = 10f)
        assertEquals(0, topFirst(), "with nothing to cover, the first")
        assertEquals(150, topFirst(20f), "a value under the card at the top")
        assertEquals(0, topFirst(170f))
        assertEquals(0, topFirst(20f, 170f), "one under each: the first")
        assertEquals(150, footFirst(20f, 170f))
        assertEquals(150, topFirst(20f, 30f, 170f), "two under the one and one under the other")
        // A mark reaches five each way: at 54 it is under the top card's foot, and at 55 it touches it.
        assertEquals(listOf(150, 0), listOf(topFirst(54f), topFirst(55f)))
        // And over the card at the foot: at 146 it reaches into it, and at 145 it touches it.
        assertEquals(listOf(0, 150), listOf(footFirst(146f), footFirst(145f)))
    }

    /** The room under a line is filled down to nought, or to the end of the axis nearest nought. */
    @Test
    fun the_level_of_nought_is_inside_the_plot() {
        val over = plotGeometry(
            size = IntSize(400, 240),
            words = PlotWords(MONTHS),
            metrics = PlotMetrics(GAP, SPACING, REACH),
            rtl = false,
            measure = { text -> IntSize(text.length * LETTER, LINE) },
            scale = { about -> valueScale(Extent(120.0, 380.0), null, about, fromNought = false) },
            write = { _, value -> value.toInt().toString() }
        )
        assertEquals(100.0, over.scale.least)
        assertEquals(over.plot.bottom, over.base)
        val across = plotGeometry(
            size = IntSize(400, 240),
            words = PlotWords(MONTHS),
            metrics = PlotMetrics(GAP, SPACING, REACH),
            rtl = false,
            measure = { text -> IntSize(text.length * LETTER, LINE) },
            scale = { about -> valueScale(Extent(-200.0, 200.0), null, about, fromNought = false) },
            write = { _, value -> value.toInt().toString() }
        )
        assertEquals(across.plot.center.y, across.base)
        assertEquals(across.plot.top, across.y(200.0))
    }

    private companion object {
        val MONTHS = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val QUARTERS = listOf("Q1", "Q2", "Q3", "Q4")

        /** The type the plot is measured in: so wide a letter, and so tall a line. */
        const val LETTER = 7
        const val LINE = 14
        const val GAP = 8f
        const val SPACING = 40f
        const val REACH = 10f
        const val HAIR = 0.001f
    }
}
