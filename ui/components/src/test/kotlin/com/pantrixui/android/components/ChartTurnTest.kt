package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.AxisMark
import com.pantrixui.android.components.chart.cartesian.PlacesAlong
import com.pantrixui.android.components.chart.cartesian.PlotGeometry
import com.pantrixui.android.components.chart.cartesian.PlotMetrics
import com.pantrixui.android.components.chart.cartesian.PlotTurn
import com.pantrixui.android.components.chart.cartesian.PlotWords
import com.pantrixui.android.components.chart.cartesian.SecondValues
import com.pantrixui.android.components.chart.cartesian.ValueScale
import com.pantrixui.android.components.chart.cartesian.across
import com.pantrixui.android.components.chart.cartesian.fromScreen
import com.pantrixui.android.components.chart.cartesian.onScreen
import com.pantrixui.android.components.chart.cartesian.turnedPlotGeometry
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * A plot turned to stand with its places going down and its values along: how its frame stands on the screen, and
 * how it is laid out, the names of its places beside it and its values under it.
 */
@RunWith(RobolectricTestRunner::class)
class ChartTurnTest {
    /** A plot of a hundred pixels by fifty on the screen, from (10, 20). */
    private val screen = Rect(10f, 20f, 110f, 70f)

    /**
     * The frame's left is the screen's top, and its foot, where the values start, the screen's left, or from the
     * right its right: the frame's top left, the first place at the most value, is the screen's top right.
     */
    @Test
    fun a_turned_frame_stands_on_the_screen_with_its_places_going_down() {
        val turn = PlotTurn(screen, rtl = false)
        assertEquals(Rect(0f, 0f, 50f, 100f), turn.plot, "as long as the plot is tall, and as tall as it is wide")
        assertEquals(Offset(110f, 20f), turn.toScreen(Offset(0f, 0f)))
        assertEquals(Offset(10f, 70f), turn.toScreen(Offset(50f, 100f)))
        assertEquals(Offset(80f, 25f), turn.toScreen(Offset(5f, 30f)))
        val mirrored = PlotTurn(screen, rtl = true)
        assertEquals(Offset(10f, 20f), mirrored.toScreen(Offset(0f, 0f)))
        assertEquals(Offset(110f, 70f), mirrored.toScreen(Offset(50f, 100f)))
        assertEquals(Offset(40f, 25f), mirrored.toScreen(Offset(5f, 30f)))
        listOf(turn, mirrored).forEach { one ->
            listOf(Offset(5f, 30f), Offset(0f, 100f), Offset(-3f, 120f)).forEach { at ->
                assertEquals(at, one.toPlot(one.toScreen(at)), "there and back, rtl ${one.rtl}")
                assertEquals(one.toScreen(at), one.matrix.map(at), "the matrix turns as the turn does")
                assertEquals(at, one.back.map(one.toScreen(at)), "and turns back")
            }
        }
        // A box of the frame on the screen: as wide as it is tall there, whichever way about its corners are.
        assertEquals(Rect(80f, 25f, 100f, 33f), turn.toScreen(Rect(5f, 10f, 13f, 30f)))
        assertEquals(Rect(20f, 25f, 40f, 33f), mirrored.toScreen(Rect(5f, 10f, 13f, 30f)))
        assertEquals(Rect(5f, 10f, 13f, 30f), turn.toPlot(Rect(80f, 25f, 100f, 33f)))
    }

    /** A plot that is not turned is its own frame: what stands on the screen stands so in it. */
    @Test
    fun a_plot_that_is_not_turned_is_its_own_frame() {
        val flat = PlotGeometry(
            plot = screen,
            xs = listOf(20f, 60f),
            scale = SCALE,
            valueLabels = emptyList(),
            placeLabels = emptyList(),
            placeTitle = null,
            valueTitle = null,
            rtl = false,
            metrics = METRICS,
            banded = true
        )
        assertNull(flat.turn)
        assertSame(flat.plot, flat.onScreen)
        assertEquals(Offset(3f, 4f), flat.fromScreen(Offset(3f, 4f)))
        assertEquals(Rect(1f, 2f, 3f, 4f), flat.fromScreen(Rect(1f, 2f, 3f, 4f)))
        assertEquals(IntSize(30, 12), flat.across(IntSize(30, 12)))
        val turned = laid(listOf("A", "B"))
        assertEquals(IntSize(12, 30), turned.across(IntSize(30, 12)), "as tall as it is wide")
        assertEquals(turned.turn?.screen, turned.onScreen)
        assertEquals(turned.turn?.toPlot(Offset(100f, 100f)), turned.fromScreen(Offset(100f, 100f)))
    }

    /**
     * Turned, the names of the places stand beside the plot at the side lines start at, each in the middle of its
     * place and against the plot, and the marked values under it, each with its middle under its mark. The plot is
     * of its own frame, and its places go from its left.
     */
    @Test
    fun a_turned_plot_has_its_names_beside_it_and_its_values_under_it() {
        val geometry = laid(listOf("Alpha", "B", "Charlie", "D"))
        // The widest name, seven letters of six, and a gap: the plot starts 46 from the left. Half a line over it
        // for the first name; under it a line of values and a gap; at its end half of the widest value.
        val turn = assertNotNull(geometry.turn)
        assertEquals(Rect(46f, 5f, 391f, 286f), turn.screen)
        assertFalse(turn.rtl)
        assertEquals(Rect(0f, 0f, 281f, 345f), geometry.plot)
        assertFalse(geometry.rtl, "in its frame the places go from the left")
        assertEquals(listOf(35.125f, 105.375f, 175.625f, 245.875f), geometry.xs)
        assertEquals(
            listOf(
                PlacedName("Alpha", 12f, 35.125f),
                PlacedName("B", 36f, 105.375f),
                PlacedName("Charlie", 0f, 175.625f),
                PlacedName("D", 36f, 245.875f)
            ),
            geometry.placeLabels.map { PlacedName(it.text, it.x, it.y) }
        )
        assertEquals(listOf(43f, 123.25f, 209.5f, 295.75f, 382f), geometry.valueLabels.map { it.x })
        assertTrue(geometry.valueLabels.all { it.y == 290f }, "under the plot, a gap away")
        assertEquals(listOf("0", "100", "200", "300", "400"), geometry.valueLabels.map { it.text })
    }

    /** From the right, the names stand at the plot's right and the values go from it. */
    @Test
    fun a_turned_plot_laid_out_from_the_right_is_mirrored() {
        val geometry = laid(listOf("Alpha", "B", "Charlie", "D"), rtl = true)
        val turn = assertNotNull(geometry.turn)
        assertEquals(Rect(9f, 5f, 354f, 286f), turn.screen)
        assertTrue(turn.rtl)
        assertEquals(listOf(358f, 358f, 358f, 358f), geometry.placeLabels.map { it.x })
        assertEquals(listOf(351f, 258.75f, 172.5f, 86.25f, 0f), geometry.valueLabels.map { it.x })
    }

    /**
     * A name wider than a third of the box is cut short; where a line has no room for each, every second name is
     * written, from the first, and the last always, for which the one before it gives way.
     */
    @Test
    fun turned_names_are_cut_short_and_left_out_where_they_have_no_room() {
        val long = "A name of very many letters, longer than a third"
        val cut = laid(listOf(long, "B")).placeLabels.first().text
        assertTrue(cut.endsWith("\u2026") && cut.length * 6 <= 400 / 3, "cut short: $cut")
        assertTrue(cut.length * 6 > 400 / 4, "to a third of the box: $cut")
        // Two places with no line's room each: the first and the last all the same.
        val words = PlotWords(listOf("A", "B"), banded = true)
        val two = turnedPlotGeometry(IntSize(400, 30), words, METRICS, false, MEASURE, { SCALE }, WRITE)
        assertEquals(listOf("A", "B"), two.placeLabels.map { it.text })
        // One place has the plot's height to itself.
        assertEquals(listOf("A"), laid(listOf("A")).placeLabels.map { it.text })
        val many = List(40) { "P$it" }
        val written = laid(many).placeLabels.map { it.text }
        assertEquals((0..36 step 2).map { "P$it" } + "P39", written)
        // Six hundred places in 281, each less than a pixel tall: every twenty-second has a line's room.
        val crowded = laid(List(600) { "P$it" }).placeLabels.map { it.text }
        assertEquals((0..572 step 22).map { "P$it" } + "P599", crowded)
    }

    /**
     * A second axis is written over the plot, and its title over it; the places' title is turned along the side at
     * the box's edge, and the values' is under them, flat.
     */
    @Test
    fun a_turned_plot_writes_its_second_axis_over_it_and_its_titles_round_it() {
        val words = PlotWords(
            places = listOf("Alpha", "B"),
            banded = true,
            placeTitle = "Places",
            valueTitle = "Values",
            secondLabels = true,
            secondTitle = "Rate"
        )
        val second = SecondValues(scale = { SECOND }, write = { _, value -> "${value.toInt()}%" })
        val geometry = turnedPlotGeometry(IntSize(400, 300), words, METRICS, false, MEASURE, { SCALE }, WRITE, second)
        val turn = assertNotNull(geometry.turn)
        // Names, a gap, a turned title and a gap beside it; the second axis' values and title over it, each a line
        // and a gap; the values and their title under it.
        assertEquals(Rect(48f, 28f, 388f, 272f), turn.screen)
        assertEquals(SECOND, geometry.second)
        assertEquals(listOf("0%", "50%", "100%", "Rate"), geometry.secondLabels.map { it.text })
        assertEquals(listOf(14f, 14f, 14f, 0f), geometry.secondLabels.map { it.y })
        // Each value's middle over its mark, and the title over the middle of the plot.
        assertEquals(listOf(42f, 209f, 376f, 206f), geometry.secondLabels.map { it.x })
        // A second axis whose values are not written takes no room over the plot.
        val unwritten = turnedPlotGeometry(
            IntSize(400, 300),
            words.copy(secondLabels = false, secondTitle = null),
            METRICS,
            false,
            MEASURE,
            { SCALE },
            WRITE,
            second
        )
        assertEquals(5f, unwritten.turn?.screen?.top, "half a line for the first name")
        // A second axis that writes its title and none of its values has a line and a gap over the plot for it.
        val titled = turnedPlotGeometry(
            IntSize(400, 300),
            words.copy(secondLabels = false),
            METRICS,
            false,
            MEASURE,
            { SCALE },
            WRITE,
            second
        )
        assertEquals(14f, titled.turn?.screen?.top, "the title alone")
        assertEquals("Places" to 0f, geometry.valueTitle?.let { it.text to it.x }, "turned up the near side")
        assertEquals("Values" to 290f, geometry.placeTitle?.let { it.text to it.y }, "flat at the foot")
    }

    /**
     * Where the values are written at their marks, the far side keeps room for the widest of what may be written past
     * a mark's end, and a gap; where nothing is, half of the last marked value.
     */
    @Test
    fun a_turned_plot_of_written_values_keeps_room_past_its_longest_bar() {
        val words = PlotWords(listOf("A", "B"), banded = true, headroom = true, past = listOf("12", "1,234 kg"))
        val box = IntSize(400, 300)
        val geometry = turnedPlotGeometry(box, words, METRICS, false, MEASURE, { SCALE }, WRITE)
        // "1,234 kg", eight letters, and a gap: wider than any value of the axis.
        assertEquals(348f, geometry.turn?.screen?.right)
        val none = turnedPlotGeometry(box, words.copy(past = emptyList()), METRICS, false, MEASURE, { SCALE }, WRITE)
        assertEquals(391f, none.turn?.screen?.right, "half of 400")
        // Nothing written past a mark's end nor under the plot, and marks that reach nowhere: the plot to the edge.
        val bare = words.copy(past = emptyList(), valueLabels = false)
        val reachless = PlotMetrics(labelGap = 4f, tickSpacing = 40f, reach = 0f)
        val edge = turnedPlotGeometry(box, bare, reachless, false, MEASURE, { SCALE }, WRITE)
        assertEquals(400f, edge.turn?.screen?.right)
    }

    /**
     * The values are marked in as many steps as have room for them side by side, a gap at each side of each: as
     * many as the axis asks where they have, and fewer where they are written wide. An axis told how many marks it
     * has has them.
     */
    @Test
    fun a_turned_plot_marks_as_many_values_as_have_room_side_by_side() {
        val steps = { about: Int -> ValueScale(0.0, about * 100.0, 100.0, (0..about).map { it * 100.0 }) }
        val metrics = PlotMetrics(labelGap = 4f, tickSpacing = 40f, reach = 10f)
        val words = PlotWords(listOf("A", "B"), banded = true)
        val box = IntSize(400, 300)
        // About 380 wide, the names' column of ten and a mark's ten taken off: eight steps of forty.
        val narrow = turnedPlotGeometry(box, words, metrics, false, MEASURE, steps, WRITE)
        assertEquals(9, narrow.valueLabels.size)
        // Each written twelve letters wide, 72, and a gap at each side: four steps of eighty.
        val wide: (ValueScale, Double) -> String = { _, value -> "${value.toInt()}".padStart(12, '#') }
        assertEquals(5, turnedPlotGeometry(box, words, metrics, false, MEASURE, steps, wide).valueLabels.size)
        val told = { marks: Int ->
            turnedPlotGeometry(box, words.copy(marks = marks), metrics, false, MEASURE, steps, WRITE).valueLabels.size
        }
        assertEquals(4, told(3))
        assertEquals(2, told(1))
        // An axis that has two marks more than it is asked for at round values is asked for fewer until they have
        // room: for nine it has eleven, for four six, which want 400, and for three five.
        val more = { about: Int -> ValueScale(0.0, (about + 1) * 100.0, 100.0, (0..about + 1).map { it * 100.0 }) }
        assertEquals(5, turnedPlotGeometry(box, words, metrics, false, MEASURE, more, wide).valueLabels.size)
        // Ten of five letters each, a gap at each side, in a box 362 wide: nine steps of 38, all the room there is,
        // which is enough.
        val five: (ValueScale, Double) -> String = { _, value -> "${value.toInt()}".padStart(5, '#') }
        val exact = IntSize(362, 300)
        assertEquals(10, turnedPlotGeometry(exact, words, metrics, false, MEASURE, more, five).valueLabels.size)
        // Asked for fewer where the marks are written narrower as they are fewer: eleven of twelve letters want 800,
        // six of one letter 70, and the narrower are measured again.
        val shorter: (ValueScale, Double) -> String = { axis, _ -> if (axis.marks.size > 6) "#".repeat(12) else "#" }
        assertEquals(6, turnedPlotGeometry(box, words, metrics, false, MEASURE, more, shorter).valueLabels.size)
        // From three to two, a step at a time: five marks of seventeen letters want 440, four 330.
        val long: (ValueScale, Double) -> String = { _, value -> "${value.toInt()}".padStart(17, '#') }
        assertEquals(4, turnedPlotGeometry(box, words, metrics, false, MEASURE, more, long).valueLabels.size)
        // Two at the fewest, where even those have no room.
        val wider: (ValueScale, Double) -> String = { _, value -> "${value.toInt()}".padStart(40, '#') }
        assertEquals(4, turnedPlotGeometry(box, words, metrics, false, MEASURE, more, wider).valueLabels.size)
    }

    /** With no names written, the plot keeps only the room a mark reaches beside it, and half a line over it none. */
    @Test
    fun a_turned_plot_with_no_names_keeps_a_mark_s_room_beside_it() {
        val words = PlotWords(listOf("Alpha", "B"), banded = true, placeLabels = false)
        val geometry = turnedPlotGeometry(IntSize(400, 300), words, METRICS, false, MEASURE, { SCALE }, WRITE)
        assertEquals(Rect(2f, 2f, 391f, 286f), geometry.turn?.screen)
        assertEquals(emptyList(), geometry.placeLabels)
    }

    /**
     * Places that stand by their values stand as far apart as those are, down the plot, and what is written at their
     * marks is written beside them, each in the middle of where its mark is, moved in at the plot's ends.
     */
    @Test
    fun a_turned_plot_of_numbers_writes_its_marks_beside_it() {
        val along = PlacesAlong(
            at = listOf(0.0, 10.0, 40.0, 50.0),
            marks = { _, _, fit ->
                listOf(AxisMark(0.0, "a"), AxisMark(25.0, "b"), AxisMark(50.0, "c")).takeIf(fit).orEmpty()
            },
            read = { (it as? Number)?.toDouble() }
        )
        val words = PlotWords(listOf("0", "10", "40", "50"), along = along)
        val geometry = turnedPlotGeometry(IntSize(400, 300), words, METRICS, false, MEASURE, { SCALE }, WRITE)
        assertNotNull(geometry.along, "set out by their values")
        assertEquals(listOf(0, 562, 2248, 2810), geometry.xs.map { (it * 10).roundToInt() })
        // Each a line tall: the first and the last moved in a line's room from the plot's ends.
        assertEquals(
            listOf(PlacedName("a", 0f, 5f), PlacedName("b", 0f, 140.5f), PlacedName("c", 0f, 276f)),
            geometry.placeLabels.map { PlacedName(it.text, it.x, it.y) }
        )
    }

    /**
     * The column beside a turned plot of numbers is as wide as what is written at its marks, and not as the places
     * themselves would be written: short numbers marked at long ones have those whole.
     */
    @Test
    fun a_turned_plot_of_numbers_has_room_for_what_is_written_at_its_marks() {
        val along = PlacesAlong(
            at = listOf(0.0, 50.0),
            marks = { _, _, fit -> listOf(AxisMark(0.0, "nought"), AxisMark(50.0, "fifty")).takeIf(fit).orEmpty() },
            read = { (it as? Number)?.toDouble() }
        )

        fun leftOf(vararg places: String): Pair<List<String>, Float> {
            val words = PlotWords(places.toList(), along = along)
            val geometry = turnedPlotGeometry(IntSize(400, 300), words, METRICS, false, MEASURE, { SCALE }, WRITE)
            return geometry.placeLabels.map { it.text } to assertNotNull(geometry.turn).screen.left
        }
        val short = leftOf("0", "5")
        assertEquals(listOf("nought", "fifty"), short.first, "neither is cut short")
        assertEquals(leftOf("0.000000000", "50.000000000"), short, "the places are not written")
    }

    /**
     * Places that stand by their values are marked as finely as their marks have room one under another, a line and
     * a gap apart: not as far apart as the marks are written wide.
     */
    @Test
    fun a_turned_plot_of_numbers_is_marked_as_finely_as_a_line_has_room() {
        val along = PlacesAlong(
            at = listOf(0.0, 100.0),
            marks = { from, to, fit ->
                listOf(4.0, 10.0, 25.0, 50.0).asSequence().map { step ->
                    (0..((to - from) / step).toInt()).map { AxisMark(from + it * step, "Mark ${from + it * step}") }
                }.first(fit)
            },
            read = { (it as? Number)?.toDouble() }
        )
        val words = PlotWords(listOf("The place at nought", "The place at a hundred"), along = along)
        val geometry = turnedPlotGeometry(IntSize(400, 300), words, METRICS, false, MEASURE, { SCALE }, WRITE)
        // 281 tall: steps of ten stand 28 apart, room for a line of ten and a gap; steps of four, 11, have none. The
        // marks are written far wider than 28.
        assertEquals((0..10).map { "Mark ${0.0 + it * 10.0}" }, geometry.placeLabels.map { it.text })
    }

    /**
     * Looked at closer, the part of the places in view fills the plot's height, and the names written are those of
     * the places in view: of every so many, the same ones wherever the view is moved to, and the last where it is in
     * view, for which the one before it gives way. The axes as all the places have them are kept where given.
     */
    @Test
    fun a_turned_plot_looked_at_closer_writes_the_names_of_the_places_in_view() {
        val places = List(40) { "P$it" }
        val box = IntSize(400, 300)

        fun named(window: ClosedFloatingPointRange<Float>): PlotGeometry {
            val words = PlotWords(places, banded = true, window = window)
            return turnedPlotGeometry(box, words, METRICS, false, MEASURE, { SCALE }, WRITE, overall = SECOND to null)
        }
        // 281 tall: a place has 9.9 of it looked at as close as this, less than a line, and every second is named.
        val closer = named(0.25f..0.96f)
        assertEquals(281f / 0.71f, closer.whole.width, 0.01f)
        assertEquals(-0.25f * closer.whole.width, closer.whole.left, 0.01f)
        assertTrue(closer.windowed)
        assertEquals((10..36 step 2).map { "P$it" }, closer.placeLabels.map { it.text }, "the last is out of view")
        assertSame(SECOND, closer.overall, "the axis as all the places have it")
        // And the second, where the chart has one.
        val beside = SecondValues(scale = { SECOND }, write = { _, value -> "${value.toInt()}" })
        val words = PlotWords(places, banded = true, window = 0.25f..0.96f)
        val both = turnedPlotGeometry(box, words, METRICS, false, MEASURE, { SCALE }, WRITE, beside, SCALE to SCALE)
        assertSame(SCALE, both.overallSecond, "the second axis as all the places have it")
        // Moved on to the last: the eleventh is in view but not named, and the thirty-ninth gives way to the last.
        val moved = named(0.27f..0.99f)
        assertEquals((12..36 step 2).map { "P$it" } + "P39", moved.placeLabels.map { it.text })
        // Closer still, each place has a line's room: every one in view is named, and none after.
        assertEquals((10..19).map { "P$it" }, named(0.25f..0.5f).placeLabels.map { it.text })
    }

    /** A turned plot of the [places], laid out in a box of 400 by 300 by the tests' axis. */
    private fun laid(
        places: List<String>,
        rtl: Boolean = false
    ): PlotGeometry =
        turnedPlotGeometry(IntSize(400, 300), PlotWords(places, banded = true), METRICS, rtl, MEASURE, { SCALE }, WRITE)

    /** A name as it is written: what it says and the top left of its box. */
    private data class PlacedName(
        val text: String,
        val x: Float,
        val y: Float
    )

    private companion object {
        /** A gap of four, room for nothing more than a mark of two at an edge with nothing written. */
        val METRICS = PlotMetrics(labelGap = 4f, tickSpacing = 40f, reach = 2f)

        /** Six pixels to a letter, a line ten tall. */
        val MEASURE = { text: String -> IntSize(text.length * 6, 10) }
        val WRITE = { _: ValueScale, value: Double -> value.toInt().toString() }

        val SCALE = ValueScale(0.0, 400.0, 100.0, listOf(0.0, 100.0, 200.0, 300.0, 400.0))
        val SECOND = ValueScale(0.0, 100.0, 50.0, listOf(0.0, 50.0, 100.0))
    }
}
