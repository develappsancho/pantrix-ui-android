package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDataLabelPosition
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.orTheme
import com.pantrixui.android.components.chart.common.rememberChartWriting
import com.pantrixui.android.components.chart.pie.OTHERS
import com.pantrixui.android.components.chart.pie.PIE_LEAD
import com.pantrixui.android.components.chart.pie.PantrixPieChart
import com.pantrixui.android.components.chart.pie.PieArc
import com.pantrixui.android.components.chart.pie.PieGeometry
import com.pantrixui.android.components.chart.pie.PieLabelSizes
import com.pantrixui.android.components.chart.pie.PieModel
import com.pantrixui.android.components.chart.pie.PieOthers
import com.pantrixui.android.components.chart.pie.PieParts
import com.pantrixui.android.components.chart.pie.PieSlice
import com.pantrixui.android.components.chart.pie.PieSort
import com.pantrixui.android.components.chart.pie.PieTurn
import com.pantrixui.android.components.chart.pie.PieWords
import com.pantrixui.android.components.chart.pie.arcsOf
import com.pantrixui.android.components.chart.pie.box
import com.pantrixui.android.components.chart.pie.labelSizes
import com.pantrixui.android.components.chart.pie.outsideLabels
import com.pantrixui.android.components.chart.pie.pieGeometry
import com.pantrixui.android.components.chart.pie.pieModelOf
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A pie's options: where its slices begin and how much of a turn they take, the order they lie in, the smallest of
 * them gathered into one, and words written outside it.
 */
@RunWith(RobolectricTestRunner::class)
class PieOptionsTest {
    /** The slices begin where the pie says, and share out the part of a turn it takes. */
    @Test
    fun slices_begin_where_the_pie_says_and_share_its_sweep() {
        val half = arcsOf(listOf(1.0, 3.0), PieTurn(start = 270f, sweep = 180f))
        assertEquals(listOf(PieArc(0, 270f, 45f), PieArc(1, 315f, 135f)), half)
        assertEquals(listOf(PieArc(0, 0f, 90f), PieArc(1, 90f, 270f)), arcsOf(listOf(1.0, 3.0)))
    }

    /** The slices lie as given, the largest first or the smallest first; one with no value counts as nought. */
    @Test
    fun slices_lie_in_the_order_the_pie_sorts_them() {
        val given = listOf(PieSlice("b", "B", 2), PieSlice("c", "C", 3), PieSlice("a", "A", 1))
            .plus(PieSlice("n", "N", null))
        val keys = { sort: PieSort -> pieModelOf(given, sort, null, OTHER).keys }
        assertEquals(listOf("b", "c", "a", "n"), keys(PieSort.Given))
        assertEquals(listOf("c", "b", "a", "n"), keys(PieSort.Descending))
        assertEquals(listOf("n", "a", "b", "c"), keys(PieSort.Ascending))
    }

    /**
     * The slices that are each less of the whole than the share go into one slice after the rest, which counts for
     * their sum, in its name and colour or the theme's word; a lone small slice keeps its place, and so does one
     * with no value.
     */
    @Test
    fun the_smallest_slices_are_gathered_into_one_after_the_rest() {
        val model = pieModelOf(SIX, PieSort.Given, PieOthers(share = 0.05f), OTHER)
        assertEquals(listOf("a", "b", "none", OTHERS), model.keys)
        assertEquals(listOf("c", "d", "e", "f"), model.members.map { it.key })
        val gathered = model.slices.last()
        assertEquals(10.0, gathered.value?.toDouble())
        assertEquals(OTHER, gathered.name)
        assertTrue(model.gathers(3) && !model.gathers(0))
        val own = pieModelOf(SIX, PieSort.Ascending, PieOthers(0.05f, "Rest", OWN_PURPLE), OTHER).slices
        assertEquals(listOf("none", "b", "a", OTHERS), own.map { it.key }, "the gathered slice last, sorted or not")
        assertEquals("Rest" to OWN_PURPLE, own.last().name to own.last().color)
        val lone = listOf(PieSlice("a", "A", 90), PieSlice("b", "B", 8), PieSlice("c", "C", 2))
        assertEquals(listOf("a", "b", "c"), pieModelOf(lone, PieSort.Given, PieOthers(0.05f), OTHER).keys)
        assertEquals(SIX.map { it.key }, pieModelOf(SIX, PieSort.Given, PieOthers(0f), OTHER).keys)
        assertEquals(SIX.map { it.key }, pieModelOf(SIX, PieSort.Given, null, OTHER).keys)
        // Just under the share is gathered, and just at it is not.
        val edge = listOf(PieSlice("a", "A", 90), PieSlice("b", "B", 5), PieSlice("c", "C", 4.99))
            .plus(PieSlice("d", "D", 0.01))
        assertEquals(listOf("a", "b", OTHERS), pieModelOf(edge, PieSort.Given, PieOthers(0.05f), OTHER).keys)
    }

    /** A pie that gathers keeps the key `others` for the gathered slice, and refuses a slice of its own with it. */
    @Test
    fun a_pie_that_gathers_keeps_its_key_for_the_gathered_slice() {
        val taken = listOf(PieSlice(OTHERS, "Own", 1), PieSlice("a", "A", 9))
        val refused = assertFailsWith<IllegalArgumentException> { pieModelOf(taken, PieSort.Given, PieOthers(), OTHER) }
        val words = "A pie that gathers its smallest slices keeps the key \"others\" for them: " +
            "a slice of its own has it"
        assertEquals(words, refused.message)
        assertEquals("others", OTHERS)
        assertEquals(0.03f, PieOthers().share)
        assertEquals(listOf(OTHERS, "a"), pieModelOf(taken, PieSort.Given, null, OTHER).keys)
        assertFailsWith<IllegalArgumentException> { PieOthers(share = 1.5f) }
        assertFailsWith<IllegalArgumentException> { PieOthers(share = -0.1f) }
        assertEquals(PieOthers(0.1f, "R"), PieOthers(0.1f, "R"))
        assertTrue(PieOthers(0.1f) != PieOthers(0.2f))
    }

    /**
     * The gathered slice is handed on and read out with each slice it holds after it, in the order they were given;
     * another slice holds none.
     */
    @Test
    fun the_gathered_slice_is_read_out_with_the_slices_it_holds() {
        val pie = parts(pieModelOf(SIX, PieSort.Given, PieOthers(0.05f), OTHER))
        val members = pie.membersOf(3)
        assertEquals(listOf("C", "D", "E", "F"), members.map { it.name })
        assertEquals(listOf("4 (4%)", "3 (3%)", "2 (2%)", "1 (1%)"), members.map { it.text })
        assertEquals(emptyList(), pie.membersOf(0))
        assertEquals("Other: 10 (10%). C: 4 (4%). D: 3 (3%). E: 2 (2%). F: 1 (1%)", pie.said(3))
        assertEquals("A: 60 (60%)", pie.said(0))
    }

    /** Outside its slice, a label is the slice's name and the words written on it. */
    @Test
    fun outside_a_slice_its_name_comes_before_its_words() {
        val pie = parts(pieModelOf(SIX, PieSort.Given, null, OTHER), ChartDataLabels())
        assertEquals("60%" to "A 60%", pie.labelOf(0) to pie.labelOf(0, outside = true))
        // Written as a whole number: a browser writes 30.0 as 30.
        val own = parts(pieModelOf(SIX, PieSort.Given, null, OTHER), ChartDataLabels(format = { "v${it.toInt()}" }))
        assertEquals("B v30", own.labelOf(1, outside = true))
        assertNull(parts(pieModelOf(SIX, PieSort.Given, null, OTHER)).labelOf(0, outside = true))
    }

    /** The box a turn's part of a circle lies in holds its ends, the quarters it passes and the circle's middle. */
    @Test
    fun a_turn_s_box_holds_the_part_of_the_circle_it_takes() {
        assertBox(Rect(-1f, -1f, 1f, 1f), PieTurn().box())
        assertBox(Rect(-1f, -1f, 1f, 0f), PieTurn(270f, 180f).box())
        assertBox(Rect(0f, -1f, 1f, 0f), PieTurn(0f, 90f).box())
        assertBox(Rect(0f, -0.7071f, 1f, 0.7071f), PieTurn(45f, 90f).box())
        assertBox(Rect(-1f, 0f, 0f, 1f), PieTurn(180f, 90f).box())
        assertBox(Rect(-1f, -1f, 1f, 1f), PieTurn(10f, 359f).box())
    }

    /**
     * A half pie is as large as its box lets the half that is drawn be, that half in the middle of the box; a point in
     * the half it does not take is on no slice, and what stands in its hole stands in the half that is drawn.
     */
    @Test
    fun a_half_pie_is_as_large_as_its_box_lets_its_half_be() {
        val half = pieGeometry(IntSize(400, 220), hole = 0.5f, gap = 2f, reach = 5f, PieTurn(270f, 180f))
        assertEquals(195f, half.outer)
        assertNear(Offset(200f, 207.5f), half.center)
        val whole = pieGeometry(IntSize(400, 220), hole = 0.5f, gap = 2f, reach = 5f)
        assertEquals(105f, whole.outer)
        val arcs = arcsOf(listOf(1.0, 1.0), PieTurn(270f, 180f))
        assertEquals(0, half.arcAt(Offset(100f, 150f), arcs)?.index)
        assertEquals(1, half.arcAt(Offset(300f, 150f), arcs)?.index)
        assertNull(half.arcAt(Offset(300f, 215f), arcs), "under the middle, where the half pie takes nothing")
        val hole = half.hole()
        assertBox(Rect(102.5f, 110f, 297.5f, 207.5f), hole)
        assertBox(Rect(150f, 60f, 250f, 160f), PieGeometry(Offset(200f, 110f), 100f, 50f, 0f, 0f).hole())
    }

    /** The room kept for words outside the pie is taken from its size at each side, and above and under it. */
    @Test
    fun room_for_words_outside_makes_the_pie_smaller() {
        val roomy = pieGeometry(IntSize(400, 300), hole = 0f, gap = 0f, reach = 5f, room = IntSize(80, 20))
        assertEquals(115f, roomy.outer)
        assertEquals(IntSize(80, 20), roomy.room)
        assertEquals(IntSize.Zero, pieGeometry(IntSize(400, 300), hole = 0f, gap = 0f, reach = 5f).room)
        val tall = pieGeometry(IntSize(400, 200), hole = 0f, gap = 0f, reach = 5f, room = IntSize(80, 20))
        assertEquals(75f, tall.outer)
    }

    /**
     * Words outside the pie stand in a column at the side of the pie their slice's middle is on, a lead and another
     * past the rim, as high as their slice's middle; a line goes out of the rim and across to them.
     */
    @Test
    fun words_outside_stand_in_a_column_at_their_slice_s_side() {
        val pie = PieGeometry(Offset(200f, 200f), outer = 100f, inner = 0f, gap = 0f, reach = 0f)
        val labels = pie.outsideLabels(arcsOf(listOf(1.0, 1.0)), { IntSize(40, 10) }, IntSize(400, 400), lead = 8f)
        val (right, left) = labels.partition { it.index == 0 }.let { it.first.single() to it.second.single() }
        assertBox(Rect(316f, 195f, 356f, 205f), right.box)
        assertEquals(listOf(Offset(300f, 200f), Offset(308f, 200f), Offset(316f, 200f)), right.lead.map(::rounded))
        assertBox(Rect(44f, 195f, 84f, 205f), left.box)
        assertEquals(listOf(Offset(100f, 200f), Offset(92f, 200f), Offset(84f, 200f)), left.lead.map(::rounded))
        // A slice whose middle is at half past one is at the right; one at half past seven at the left.
        val slanted = listOf(PieArc(0, 40f, 10f), PieArc(1, 220f, 10f))
        val sides = pie.outsideLabels(slanted, { IntSize(40, 10) }, IntSize(400, 400), lead = 8f)
        assertEquals(listOf(316f, 44f), sides.sortedBy { it.index }.map { it.box.left })
    }

    /**
     * Words outside the pie that would stand on each other are pushed down past the one above, and up again where
     * the last would reach out of the canvas.
     */
    @Test
    fun words_outside_that_would_stand_on_each_other_are_pushed_apart() {
        val pie = PieGeometry(Offset(200f, 200f), outer = 100f, inner = 0f, gap = 0f, reach = 0f)
        val near = listOf(PieArc(0, 85f, 2f), PieArc(1, 87f, 2f), PieArc(2, 89f, 2f))
        val tops = pie.outsideLabels(near, { IntSize(40, 10) }, IntSize(400, 400), lead = 8f).map { it.box.top }
        // The first stays where its slice's middle is, and those after it are pushed down.
        assertEquals(listOf(187f, 197f, 207f), tops)
        // Above the canvas, a label stops at its top.
        val high = PieGeometry(Offset(200f, 100f), outer = 100f, inner = 0f, gap = 0f, reach = 0f)
        val top = high.outsideLabels(listOf(PieArc(0, 0f, 2f)), { IntSize(40, 10) }, IntSize(400, 400), lead = 8f)
        assertEquals(0f, top.single().box.top)
        val low = listOf(PieArc(0, 150f, 2f), PieArc(1, 152f, 2f), PieArc(2, 154f, 2f))
        val pushed = pie.outsideLabels(low, { IntSize(40, 10) }, IntSize(400, 290), lead = 8f).map { it.box }
        assertTrue(pushed.all { it.bottom <= 290f && it.top >= 0f }, "inside the canvas: $pushed")
        assertTrue(pushed.zipWithNext().all { (above, below) -> below.top >= above.bottom }, "apart: $pushed")
    }

    /**
     * The room a pie keeps for its words outside it: at each side two leads and the widest of them, above and under
     * it a lead and half the tallest.
     */
    @Test
    fun the_room_for_words_outside_is_two_leads_and_the_widest() {
        val sizes = PieLabelSizes(
            ChartDataLabelPosition.Outside,
            listOf(IntSize(10, 5), IntSize(10, 5)),
            listOf(IntSize(40, 10), IntSize(60, 12))
        )
        assertEquals(IntSize(76, 14), sizes.room(Density(1f)))
        // The leads are of the screen's density; the words are measured in pixels already.
        assertEquals(IntSize(92, 22), sizes.room(Density(2f)))
    }

    /**
     * Words outside the pie that a side's column has no room for, one under another, are left out: those of its
     * smallest slices, as many as it takes, and of a smaller one that still has room after them. The rest stand in
     * the canvas, apart; the other side's column is a column of its own.
     */
    @Test
    fun words_outside_that_the_canvas_has_no_room_for_are_left_out() {
        val pie = PieGeometry(Offset(200f, 200f), outer = 100f, inner = 0f, gap = 0f, reach = 0f)
        val crowd = (0 until 5).map { PieArc(it, 4f + it * 2f, 2f) }
        val kept = pie.outsideLabels(crowd, { IntSize(40, 10) }, IntSize(400, 30), lead = 8f)
        assertEquals(listOf(0, 1, 2), kept.map { it.index }, "slices alike: the first three")
        val boxes = kept.map { it.box }.sortedBy { it.top }
        assertTrue(boxes.all { it.top >= 0f && it.bottom <= 30f }, "in the canvas: $boxes")
        assertTrue(boxes.zipWithNext().all { (above, below) -> below.top >= above.bottom }, "apart: $boxes")
        // The largest first, fourteen and twelve of thirty: ten more has no room, and three still has.
        val sizes = mapOf(0 to IntSize(40, 10), 1 to IntSize(40, 14), 2 to IntSize(40, 12), 3 to IntSize(40, 3))
        val mixed = listOf(PieArc(0, 10f, 4f), PieArc(1, 14f, 20f), PieArc(2, 34f, 6f), PieArc(3, 40f, 3f))
        val fitted = pie.outsideLabels(mixed, { sizes.getValue(it) }, IntSize(400, 30), lead = 8f)
        assertEquals(setOf(1, 2, 3), fitted.map { it.index }.toSet(), "the second smallest left out")
        val sides = crowd.take(3) + crowd.take(3).map { PieArc(it.index + 5, 184f + it.start, 2f) }
        val both = pie.outsideLabels(sides, { IntSize(40, 10) }, IntSize(400, 30), lead = 8f)
        assertEquals(6, both.size, "three at each side")
    }

    /**
     * Where the labels say outside, every slice's words go outside; where they say `Auto`, those its slice does not
     * hold; and where they say anything else, none.
     */
    @Test
    fun the_labels_say_whose_words_go_outside() {
        val pie = PieGeometry(Offset(200f, 200f), outer = 100f, inner = 0f, gap = 0f, reach = 0f)
        val arcs = arcsOf(listOf(95.0, 5.0))
        val sizes = { position: ChartDataLabelPosition ->
            PieLabelSizes(position, listOf(IntSize(30, 12), IntSize(30, 12)), listOf(IntSize(50, 12), IntSize(50, 12)))
        }
        assertEquals(listOf(true, true), arcs.map { sizes(ChartDataLabelPosition.Outside).outside(pie, it) })
        assertEquals(listOf(false, true), arcs.map { sizes(ChartDataLabelPosition.Auto).outside(pie, it) })
        assertEquals(listOf(false, false), arcs.map { sizes(ChartDataLabelPosition.Center).outside(pie, it) })
        assertTrue(sizes(ChartDataLabelPosition.Auto).anyOutside(pie, arcs))
        assertTrue(!sizes(ChartDataLabelPosition.Auto).anyOutside(pie, arcs.take(1)))
    }

    private fun parts(
        model: PieModel,
        labels: ChartDataLabels? = null
    ): PieParts {
        val look = ChartLook(ChartStyle(), PAINT, null)
        return PieParts(model, emptySet(), look, PieWords(PantrixStrings.English, null, labels))
    }

    private fun rounded(point: Offset): Offset = Offset(point.x.roundToInt().toFloat(), point.y.roundToInt().toFloat())

    private fun assertBox(
        expected: Rect,
        actual: Rect
    ) {
        val off = listOf(expected.left - actual.left, expected.top - actual.top, expected.right - actual.right) +
            (expected.bottom - actual.bottom)
        assertTrue(off.all { abs(it) < 0.01f }, "$actual, not $expected")
    }

    private fun assertNear(
        expected: Offset,
        actual: Offset
    ) {
        assertTrue(abs(expected.x - actual.x) < 0.01f && abs(expected.y - actual.y) < 0.01f, "$actual, not $expected")
    }

    private companion object {
        /** The theme's word for the gathered slice, as the tests give it. */
        const val OTHER = "Other"

        /** Six slices that come to a hundred, the last four less than five each, and one with no value. */
        val SIX = listOf(
            PieSlice("a", "A", 60),
            PieSlice("b", "B", 30),
            PieSlice("c", "C", 4),
            PieSlice("d", "D", 3),
            PieSlice("none", "None", null),
            PieSlice("e", "E", 2),
            PieSlice("f", "F", 1)
        )

        val PAINT = ChartPaint(
            series = listOf(OWN_TEAL, OWN_ORANGE, OWN_BROWN),
            grid = Color.Gray,
            axis = Color.Gray,
            label = Color.Gray,
            crosshair = Color.Gray,
            tooltipContainer = Color.White,
            tooltipBorder = Color.Gray,
            tooltipText = Color.Black,
            tooltipLabel = Color.Gray,
            disabled = Color.Gray,
            ring = Color.Blue
        )
    }
}

/** A pie's options as the chart draws them, and hands them to a screen reader. */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class PieOptionsChartTest {
    /**
     * A half pie from nine o'clock to three draws the half it takes, as wide as its box lets it be, less the room for
     * the slice that stands out, and half as tall.
     */
    @Test
    fun a_half_pie_draws_the_half_it_takes() = runComposeUiTest {
        setContent {
            ColorPage {
                Sources(slices = listOf(PieSlice("a", "A", 1, OWN_TEAL)), turn = PieTurn(270f, 180f), legend = null)
            }
        }
        val drawn = drawnAs(PIE_PLOT)
        val half = assertNotNull(drawn.boundsOf(OWN_TEAL), "no half pie")
        val reach = PIE_REACH.value * PAGE_PIXELS
        assertTrue(abs(half.width - (drawn.width - reach * 2f)) <= 2f, "as wide as its box: $half in ${drawn.width}")
        // Its flat side keeps half of the gap between slices, as the side of any slice does.
        assertTrue(abs(half.width - half.height * 2) <= 10, "half as tall as it is wide: $half")
    }

    /**
     * The smallest slices are one slice, last: its tooltip and what a screen reader hears of it name each it holds,
     * and its legend's entry takes them out together.
     */
    @Test
    fun the_smallest_are_gathered_and_opened_in_the_tooltip_and_to_a_screen_reader() = runComposeUiTest {
        val state = ChartState()
        setContent { Sources(slices = SIX_SOURCES, others = PieOthers(0.05f), state = state) }
        state.selection = ChartSelection("others")
        waitForIdle()
        val texts = textsUnder(PIE_TOOLTIP)
        assertTrue(listOf("Other", "C", "D", "E", "F").all { name -> texts.any { it.startsWith(name) } }, "$texts")
        val said = onNodeWithTag(pieSlice(4)).fetchSemanticsNode().config[SemanticsProperties.ContentDescription]
        assertEquals("Other: 10 (10%). C: 4 (4%). D: 3 (3%). E: 2 (2%). F: 1 (1%)", said.single())
        onNodeWithTag(pieLegend("others")).performClick()
        waitForIdle()
        assertEquals(setOf("others"), state.hidden)
    }

    /** Sorted the largest first, the first slice from where the pie begins is the largest. */
    @Test
    fun sorted_the_largest_first_the_first_slice_is_the_largest() = runComposeUiTest {
        setContent { Sources(slices = FOUR_SOURCES.reversed(), sort = PieSort.Descending) }
        val said = { number: Int ->
            onNodeWithTag(pieSlice(number)).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single()
        }
        assertEquals(listOf("Direct", "Search", "Social", "Mail"), (1..4).map { said(it).substringBefore(':') })
    }

    /**
     * Words written outside the pie stand at its two sides, beyond its rim, in the chart's label colour; the pie is
     * smaller for the room they take.
     */
    @Test
    fun words_outside_stand_beside_the_pie() = runComposeUiTest {
        var labels by mutableStateOf<ChartDataLabels?>(null)
        var named by mutableStateOf(1)
        setContent {
            ColorPage {
                Sources(
                    slices = OWN_SOURCES.map { slice ->
                        PieSlice(slice.key, NAMES.getValue(slice.key).take(named), slice.value, slice.color)
                    },
                    labels = labels,
                    legend = null,
                    colors = ChartColors(label = OWN_PURPLE)
                )
            }
        }
        // The first slice is the pie's right half: as tall as the pie, and starting at its middle.
        val plain = assertNotNull(drawnAs(PIE_PLOT).boundsOf(OWN_TEAL))
        labels = ChartDataLabels(position = ChartDataLabelPosition.Outside)
        waitForIdle()
        val drawn = drawnAs(PIE_PLOT)
        val right = assertNotNull(drawn.boundsOf(OWN_TEAL))
        assertTrue(right.height < plain.height, "the pie is smaller: $right, not $plain")
        val middle = right.left
        val radius = right.height / 2
        val leftOf = IntRect(0, 0, middle - radius, drawn.height)
        val rightOf = IntRect(middle + radius, 0, drawn.width, drawn.height)
        assertTrue(drawn.count(OWN_PURPLE, within = leftOf) > 0, "no words at the left")
        assertTrue(drawn.count(OWN_PURPLE, within = rightOf) > 0, "no words at the right")
        // A line in the slice's colour leads out of the rim to its words: the first slice reaches past its radius.
        assertTrue(right.width > radius + PIE_LEAD.value * PAGE_PIXELS, "no line from the slice: $right")
        // The widest words, a name and a share, take the room kept for them, up to the box's side.
        val purple = (0 until drawn.width).filter { x ->
            (0 until drawn.height).any { drawn[x, it].isCloseTo(OWN_PURPLE) }
        }
        val reach = (PIE_REACH.value + 2f) * PAGE_PIXELS
        assertTrue(purple.min() <= reach || purple.max() >= drawn.width - reach, "short of the side: ${purple.min()}")
        // The words outside have the slice's name: a longer name, wider words.
        val short = wordsAtTheRight()
        named = 2
        waitForIdle()
        val longer = wordsAtTheRight()
        assertTrue(longer > short, "the name is not written: $longer, $short")
    }

    /** How far across the words at the right of the first slice, its half of the pie, reach. */
    private fun ComposeUiTest.wordsAtTheRight(): Int {
        val drawn = drawnAs(PIE_PLOT)
        val half = assertNotNull(drawn.boundsOf(OWN_TEAL))
        return wordsAcross(drawn, IntRect(half.left + half.height / 2, 0, drawn.width, drawn.height))
    }

    /** How far across [within] the chart's words, in purple, reach. */
    private fun wordsAcross(
        drawn: PixelMap,
        within: IntRect
    ): Int {
        val xs = (within.left until within.right).filter { x ->
            (within.top until within.bottom).any { drawn[x, it].isCloseTo(OWN_PURPLE) }
        }
        return if (xs.isEmpty()) 0 else xs.max() - xs.min()
    }

    /**
     * Where the labels say `Auto`, a slice that holds its words has them on it, and only the one that does not has
     * them outside.
     */
    @Test
    fun on_auto_only_the_words_a_slice_does_not_hold_go_outside() = runComposeUiTest {
        setContent {
            ColorPage {
                Sources(
                    slices = OWN_SOURCES,
                    labels = ChartDataLabels(),
                    legend = null,
                    colors = ChartColors(label = OWN_PURPLE)
                )
            }
        }
        val drawn = drawnAs(PIE_PLOT)
        val half = assertNotNull(drawn.boundsOf(OWN_TEAL))
        assertTrue(drawn.count(Color.White, within = half) > 0, "the first slice's share is not on it")
        assertTrue(drawn.count(OWN_PURPLE) > 0, "the last slice's words are not outside")
    }

    /**
     * The box a screen reader finds a slice by stands on the slice's middle: the first slice, a half pie's worth,
     * at three o'clock, and from nine o'clock at twelve.
     */
    @Test
    fun a_slice_s_box_stands_on_its_middle_from_where_the_pie_begins() = runComposeUiTest {
        var turn by mutableStateOf<PieTurn?>(null)
        setContent {
            TestTheme {
                Box(Modifier.width(PIE_WIDTH)) {
                    val shown = turn
                    // With no turn given, the pie's own: from twelve o'clock, all the way round.
                    if (shown == null) {
                        PantrixPieChart(FOUR_SOURCES, legend = null, tagKey = "sources")
                    } else {
                        Sources(turn = shown, legend = null)
                    }
                }
            }
        }
        // The pie of a box 400 wide and 220 tall: its middle at 200, 110, and a slice's middle 62 hundredths out.
        val heart = 106f * 0.62f

        fun middle(): Offset {
            val box = onNodeWithTag(pieSlice(1)).getUnclippedBoundsInRoot()
            return Offset((box.left + box.right).value / 2f, (box.top + box.bottom).value / 2f)
        }
        assertNear(Offset(200f + heart, 110f), middle())
        turn = PieTurn(start = 270f)
        waitForIdle()
        assertNear(Offset(200f, 110f - heart), middle())
    }

    /** A label outside its slice is wider than the one on it: it has the slice's name before its share. */
    @Test
    fun the_words_outside_are_measured_with_the_slice_s_name() = runComposeUiTest {
        var sizes: PieLabelSizes? = null
        setContent {
            val writing = rememberChartWriting()
            val look = ChartLook(ChartStyle(), ChartColors().orTheme(), null)
            val model = pieModelOf(FOUR_SOURCES, PieSort.Given, null, "Other")
            val words = PieWords(PantrixStrings.English, null, ChartDataLabels())
            sizes = PieParts(model, emptySet(), look, words).labelSizes(writing)
        }
        val measured = assertNotNull(sizes)
        measured.inside.zip(measured.outside).forEach { (on, out) ->
            assertTrue(out.width > on.width, "outside $out, on the slice $on")
        }
    }

    private fun assertNear(
        expected: Offset,
        actual: Offset
    ) {
        assertTrue(abs(expected.x - actual.x) < 0.5f && abs(expected.y - actual.y) < 0.5f, "$actual, not $expected")
    }

    /**
     * What stands in the hole of a half ring stands in the middle of the half of the hole that is drawn, and has the
     * largest box that half holds.
     */
    @Test
    fun what_stands_in_a_half_ring_s_hole_is_in_the_half_that_is_drawn() = runComposeUiTest {
        setContent {
            TestTheme {
                Sources(
                    hole = 0.6f,
                    turn = PieTurn(270f, 180f),
                    center = { Box(Modifier.fillMaxSize().testTag(CENTER)) },
                    legend = null
                )
            }
        }
        // A box 400 wide and 220 tall holds a half pie 196 across, its middle at 208 down; its hole is 117.6 across.
        val filled = onNodeWithTag(CENTER).getUnclippedBoundsInRoot()
        assertEquals(166.dp to 83.dp, (filled.right - filled.left) to (filled.bottom - filled.top))
        assertTrue(abs((filled.left + filled.right).value / 2f - 200f) <= 0.5f, "in the middle across: $filled")
        assertTrue(abs((filled.top + filled.bottom).value / 2f - 149.2f) <= 0.5f, "in the drawn half: $filled")
    }

    /**
     * A pie too narrow to keep room for its words outside, and stay half its size, writes none there: and is as
     * large as it is with no words.
     */
    @Test
    fun a_pie_too_narrow_for_words_outside_writes_none_there() = runComposeUiTest {
        var labels by mutableStateOf<ChartDataLabels?>(null)
        setContent {
            ColorPage {
                Sources(
                    slices = OWN_SOURCES.map { PieSlice(it.key, "A long name", it.value, it.color) },
                    width = 150.dp,
                    labels = labels,
                    legend = null,
                    colors = ChartColors(label = OWN_PURPLE)
                )
            }
        }
        val plain = drawnAs(PIE_PLOT).boundsOf(OWN_TEAL)
        labels = ChartDataLabels(position = ChartDataLabelPosition.Outside)
        waitForIdle()
        val drawn = drawnAs(PIE_PLOT)
        assertEquals(0, drawn.count(OWN_PURPLE), "words outside")
        assertEquals(plain, drawn.boundsOf(OWN_TEAL), "the pie's size")
    }

    /** A pie takes some of a turn: none is refused, and the refusal says the number it was given. */
    @Test
    fun a_sweep_of_none_is_refused() = runComposeUiTest {
        val refused = assertFailsWith<IllegalArgumentException> {
            setContent { TestTheme { Sources(turn = PieTurn(0f, 0f)) } }
        }
        assertEquals("A pie takes some of a turn, and no more: ${0f}", refused.message)
    }

    /** Nor is more than a whole turn taken. */
    @Test
    fun a_sweep_of_more_than_a_turn_is_refused() = runComposeUiTest {
        val refused = assertFailsWith<IllegalArgumentException> {
            setContent { TestTheme { Sources(turn = PieTurn(0f, 361f)) } }
        }
        assertEquals("A pie takes some of a turn, and no more: ${361f}", refused.message)
    }

    private companion object {
        const val CENTER = "center"

        /** Six slices that come to a hundred, the last four less than five each, and one with no value. */
        val SIX_SOURCES = listOf(
            PieSlice("a", "A", 60),
            PieSlice("b", "B", 30),
            PieSlice("c", "C", 4),
            PieSlice("d", "D", 3),
            PieSlice("none", "None", null),
            PieSlice("e", "E", 2),
            PieSlice("f", "F", 1)
        )

        /**
         * The four sources in colours of their own, with names short enough for the colour page's narrow chart to
         * keep room for them beside the pie.
         */
        val OWN_SOURCES = FOUR_SOURCES.zip(listOf(OWN_TEAL, OWN_ORANGE, OWN_BROWN, OWN_AMBER)) { slice, color ->
            PieSlice(slice.key, slice.name.take(1), slice.value, color)
        }

        /** The four sources' names, by their keys. */
        val NAMES = FOUR_SOURCES.associate { it.key to it.name }

        /** How many pixels a dp is on the colour page. */
        const val PAGE_PIXELS = 4f
    }
}
