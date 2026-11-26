package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.pie.PieSlice
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.l10n.PantrixLocale
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * A pie chart as it is told and laid out: what a screen reader hears of it, where the pie, its slices' boxes, what
 * its hole holds, its legend and its tooltip stand, and what the legend takes out of it.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class PieChartTest {
    /**
     * To a screen reader a pie is a picture with a description, the names of its slices where none is given, and
     * then each slice with its value and its share, in the slices' order.
     */
    @Test
    fun a_screen_reader_is_told_the_pie_and_then_each_slice() = runComposeUiTest {
        var description by mutableStateOf<String?>(null)
        setContent { TestTheme { Sources(description = description) } }
        assertEquals("Chart: Direct, Search, Social, Mail", saidOf(PIE_PLOT))
        val plot = onNodeWithTag(PIE_PLOT).fetchSemanticsNode().config
        assertEquals(Role.Image, plot[SemanticsProperties.Role])
        assertEquals(
            listOf("Direct: 500 (50%)", "Search: 300 (30%)", "Social: 150 (15%)", "Mail: 50 (5%)"),
            (1..4).map { saidOf(pieSlice(it)) }
        )
        onNodeWithTag(PIE).assertExists()
        description = "Visits by where they came from"
        waitForIdle()
        assertEquals("Visits by where they came from", saidOf(PIE_PLOT))
    }

    /**
     * A slice with no part of the pie has no box for a screen reader to find, and keeps its number and its entry
     * in the legend: the slices after it are still the pie's fifth and not its second.
     */
    @Test
    fun a_slice_with_no_part_of_the_pie_has_no_box_and_keeps_its_number() = runComposeUiTest {
        val slices = listOf(
            PieSlice("a", "A", 100),
            PieSlice("b", "B", null),
            PieSlice("c", "C", 0),
            PieSlice("d", "D", -5),
            PieSlice("e", "E", 300)
        )
        setContent { TestTheme { Sources(slices = slices) } }
        assertEquals(listOf("A: 100 (25%)", "E: 300 (75%)"), listOf(1, 5).map { saidOf(pieSlice(it)) })
        (2..4).forEach { onNodeWithTag(pieSlice(it)).assertDoesNotExist() }
        listOf("a", "b", "c", "d", "e").forEach { onNodeWithTag(pieLegend(it)).assertExists() }
        assertEquals("Chart: A, B, C, D, E", saidOf(PIE_PLOT))
    }

    /** A pie with nothing in it is still a chart with a name, a legend and no slices. */
    @Test
    fun a_pie_with_nothing_in_it_has_no_slices() = runComposeUiTest {
        var slices by mutableStateOf(listOf(PieSlice("a", "A", null), PieSlice("b", "B", 0)))
        setContent { TestTheme { Sources(slices = slices) } }
        assertEquals("Chart: A, B. No data", saidOf(PIE_PLOT), "nothing to share out")
        (1..2).forEach { onNodeWithTag(pieSlice(it)).assertDoesNotExist() }
        onNodeWithTag(pieLegend("a")).assertExists()
        slices = emptyList()
        waitForIdle()
        assertEquals("Chart. No data", saidOf(PIE_PLOT))
        onNodeWithTag(pieLegend("a")).assertDoesNotExist()
    }

    /**
     * The chart is as wide as it has room and as tall as its style says, with the legend's height added under it;
     * the pie's box is what the legend leaves, and the pie the largest circle in the middle of that.
     */
    @Test
    fun the_pie_has_the_room_the_legend_leaves() = runComposeUiTest {
        var legend by mutableStateOf<ChartLegend?>(ChartLegend())
        var tall by mutableStateOf<Dp?>(null)
        setContent {
            TestTheme { Sources(modifier = tall?.let { Modifier.height(it) } ?: Modifier, legend = legend) }
        }
        val whole = boundsOf(PIE)
        // The legend's own height: its entries are as tall as a finger needs, whatever is written in them.
        val entries = whole.bottom - HEIGHT - GAP
        assertEquals(DpRect(0.dp, 0.dp, PIE_WIDTH, HEIGHT), boundsOf(PIE_PLOT))
        assertTrue(entries > 0.dp, "the legend adds its height under the pie: $whole")
        assertTrue(boundsOf(pieLegend("direct")).top >= HEIGHT + GAP, "a gap under the pie")
        assertTrue(boundsOf(pieLegend("direct")).bottom <= whole.bottom, "and inside the chart")
        legend = null
        waitForIdle()
        assertEquals(DpRect(0.dp, 0.dp, PIE_WIDTH, HEIGHT), boundsOf(PIE))
        assertEquals(boundsOf(PIE), boundsOf(PIE_PLOT))
        // A height on the modifier is the whole chart's: the legend's comes out of it.
        tall = 180.dp
        legend = ChartLegend()
        waitForIdle()
        assertEquals(DpRect(0.dp, 0.dp, PIE_WIDTH, 180.dp), boundsOf(PIE))
        assertEquals(DpRect(0.dp, 0.dp, PIE_WIDTH, 180.dp - GAP - entries), boundsOf(PIE_PLOT))
        // Beside the pie the legend takes of its width, and none of its height: the chart is as tall as its style.
        tall = null
        legend = ChartLegend(position = ChartLegendPosition.End)
        waitForIdle()
        assertEquals(HEIGHT, boundsOf(PIE).bottom, "a legend at the side adds nothing to the height")
        assertEquals(HEIGHT, boundsOf(PIE_PLOT).bottom)
        tall = 180.dp
        waitForIdle()
        val after = boundsOf(PIE_PLOT)
        assertEquals(listOf(0.dp, 0.dp, 180.dp), listOf(after.left, after.top, after.bottom))
        assertTrue(after.right + GAP <= boundsOf(pieLegend("direct")).left, "the legend after the pie: $after")
        assertEquals(PIE_WIDTH, boundsOf(PIE).right)
        legend = ChartLegend(position = ChartLegendPosition.Start)
        waitForIdle()
        val before = boundsOf(PIE_PLOT)
        assertEquals(listOf(0.dp, PIE_WIDTH, 180.dp), listOf(before.top, before.right, before.bottom))
        assertTrue(boundsOf(pieLegend("search")).right + GAP <= before.left, "the legend before the pie: $before")
        assertEquals(0.dp, boundsOf(pieLegend("search")).left, "its entries begin where the chart does")
        assertEquals(after.right - after.left, before.right - before.left, "the pie's box is as wide either way")
    }

    /**
     * The box a screen reader finds a slice by lies about the slice's middle: well out from the middle of a whole
     * pie and halfway across a ring, at the middle of the slice's stretch of the turn.
     */
    @Test
    fun a_slice_s_box_lies_about_the_middle_of_its_slice() = runComposeUiTest {
        var hole by mutableStateOf(0f)
        setContent { TestTheme { Sources(hole = hole, legend = null) } }
        listOf(0f to 0.62f, 0.6f to 0.8f).forEach { (cut, far) ->
            hole = cut
            waitForIdle()
            val side = (OUTER * (1f - cut) * 0.6f)
            FOUR_MIDDLES.forEachIndexed { index, turn ->
                val box = boundsOf(pieSlice(index + 1))
                val middle = onThePie(turn, far)
                assertTrue(abs((box.left + box.right).value / 2f - middle.x) <= 1f, "across, slice $index: $box")
                assertTrue(abs((box.top + box.bottom).value / 2f - middle.y) <= 1f, "down, slice $index: $box")
                assertTrue(abs((box.right - box.left).value - side) <= 1f, "its side, slice $index: $box")
                assertEquals(box.right - box.left, box.bottom - box.top, "it is a square")
            }
        }
    }

    /**
     * What stands in the hole of a ring stands in its middle, and has the largest square the hole holds; a whole
     * pie has no hole, and no place for it.
     */
    @Test
    fun what_stands_in_the_hole_is_in_its_middle() = runComposeUiTest {
        var hole by mutableStateOf(0.6f)
        var fills by mutableStateOf(false)
        setContent {
            TestTheme {
                Sources(
                    hole = hole,
                    center = {
                        Box((if (fills) Modifier.fillMaxSize() else Modifier.size(20.dp, 10.dp)).testTag(CENTER))
                    },
                    legend = null
                )
            }
        }
        assertEquals(DpRect(190.dp, 105.dp, 210.dp, 115.dp), boundsOf(CENTER))
        fills = true
        waitForIdle()
        val filled = boundsOf(CENTER)
        val square = (OUTER * 0.6f * sqrt(2f)).toInt()
        assertEquals(square.dp to square.dp, (filled.right - filled.left) to (filled.bottom - filled.top))
        assertTrue(abs((filled.left + filled.right).value / 2f - 200f) <= 0.5f, "in the middle across: $filled")
        assertTrue(abs((filled.top + filled.bottom).value / 2f - 110f) <= 0.5f, "in the middle down: $filled")
        hole = 0f
        waitForIdle()
        onNodeWithTag(CENTER).assertDoesNotExist()
    }

    /** A hole is no more than nine tenths of the pie's radius, and the refusal says the number it was given. */
    @Test
    fun a_hole_larger_than_the_pie_has_room_for_is_refused() = runComposeUiTest {
        val hole = 0.95f
        val refused = assertFailsWith<IllegalArgumentException> { setContent { TestTheme { Sources(hole = hole) } } }
        assertEquals("A pie's hole is from nought to nine tenths of its radius: $hole", refused.message)
    }

    /** Nor is a hole less than nothing. */
    @Test
    fun a_hole_of_less_than_nothing_is_refused() = runComposeUiTest {
        val hole = -0.5f
        val refused = assertFailsWith<IllegalArgumentException> { setContent { TestTheme { Sources(hole = hole) } } }
        assertTrue("$hole" in refused.message.orEmpty(), "the refusal says the number: ${refused.message}")
    }

    /** Nought and nine tenths are holes a pie may have. */
    @Test
    fun the_smallest_and_the_largest_hole_are_taken() = runComposeUiTest {
        var hole by mutableStateOf(0f)
        setContent { TestTheme { Sources(hole = hole) } }
        onNodeWithTag(pieSlice(1)).assertExists()
        hole = 0.9f
        waitForIdle()
        onNodeWithTag(pieSlice(1)).assertExists()
    }

    /** Two slices with one key are refused: the legend, a selection and an event could not tell them apart. */
    @Test
    fun two_slices_with_one_key_are_refused() = runComposeUiTest {
        val twice = listOf(PieSlice("a", "A", 1), PieSlice("a", "B", 2))
        val refused = assertFailsWith<IllegalArgumentException> { setContent { TestTheme { Sources(slices = twice) } } }
        assertTrue("[a]" in refused.message.orEmpty(), "the refusal names the key: ${refused.message}")
    }

    /**
     * The legend lists every slice as a switch that is on. A press on one takes its slice out of the pie: its box
     * goes, the others are shares of what is left, and the entry stays, switched off, to bring it back.
     */
    @Test
    fun the_legend_takes_a_slice_out_and_brings_it_back() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Sources(state = state) } }
        listOf("direct", "search", "social", "mail").forEach { onNodeWithTag(pieLegend(it)).assertIsOn() }
        assertEquals(listOf("Direct", "Search", "Social", "Mail"), textsUnder(PIE).take(4))
        onNodeWithTag(pieLegend("direct")).performClick()
        waitForIdle()
        assertEquals(setOf("direct"), state.hidden)
        onNodeWithTag(pieLegend("direct")).assertIsOff()
        onNodeWithTag(pieSlice(1)).assertDoesNotExist()
        assertEquals(
            listOf("Search: 300 (60%)", "Social: 150 (30%)", "Mail: 50 (10%)"),
            (2..4).map { saidOf(pieSlice(it)) }
        )
        onNodeWithTag(pieLegend("direct")).performClick()
        waitForIdle()
        assertEquals(emptySet(), state.hidden)
        assertEquals("Direct: 500 (50%)", saidOf(pieSlice(1)))
    }

    /** A legend that does not toggle lists the slices and takes none out. */
    @Test
    fun a_legend_that_does_not_toggle_takes_nothing_out() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Sources(legend = ChartLegend(toggles = false), state = state) } }
        onNodeWithTag(pieLegend("direct")).assertExists()
        onNodeWithTag(pieLegend("direct")).performClick()
        waitForIdle()
        assertEquals(emptySet(), state.hidden)
        onNodeWithTag(pieSlice(1)).assertExists()
    }

    /** A pie of one slice has no legend unless it is asked to keep one, and a pie given none has none. */
    @Test
    fun a_pie_of_one_slice_has_no_legend_unless_it_is_asked_for() = runComposeUiTest {
        var legend by mutableStateOf<ChartLegend?>(ChartLegend())
        var slices by mutableStateOf(FOUR_SOURCES.take(1))
        setContent { TestTheme { Sources(slices = slices, legend = legend) } }
        onNodeWithTag(pieLegend("direct")).assertDoesNotExist()
        assertEquals(boundsOf(PIE), boundsOf(PIE_PLOT))
        legend = ChartLegend(always = true)
        waitForIdle()
        onNodeWithTag(pieLegend("direct")).assertExists()
        slices = FOUR_SOURCES
        legend = null
        waitForIdle()
        onNodeWithTag(pieLegend("direct")).assertDoesNotExist()
    }

    /**
     * The tooltip tells the slice that is pointed at: its name, and its value with its share. A pie with no
     * tooltip shows none, and neither does a selection that is no slice of the pie, or one that is taken out.
     */
    @Test
    fun the_tooltip_tells_the_slice_that_is_pointed_at() = runComposeUiTest {
        val state = ChartState()
        var tooltip by mutableStateOf<ChartTooltip?>(ChartTooltip())
        setContent { TestTheme { Sources(tooltip = tooltip, state = state) } }
        onNodeWithTag(PIE_TOOLTIP).assertDoesNotExist()
        state.selection = ChartSelection("search")
        waitForIdle()
        assertEquals(listOf("Search", "300 (30%)"), textsUnder(PIE_TOOLTIP))
        tooltip = ChartTooltip(format = { "${it.toInt()} visits" })
        waitForIdle()
        assertEquals(listOf("Search", "300 visits (30%)"), textsUnder(PIE_TOOLTIP))
        tooltip = ChartTooltip(content = { points -> PantrixText(text = points.single().name + "!") })
        waitForIdle()
        assertEquals(listOf("Search!"), textsUnder(PIE_TOOLTIP))
        state.selection = ChartSelection("elsewhere")
        waitForIdle()
        onNodeWithTag(PIE_TOOLTIP).assertDoesNotExist()
        state.selection = ChartSelection("search")
        state.hidden = setOf("search")
        waitForIdle()
        onNodeWithTag(PIE_TOOLTIP).assertDoesNotExist()
        state.hidden = emptySet()
        tooltip = null
        waitForIdle()
        onNodeWithTag(PIE_TOOLTIP).assertDoesNotExist()
    }

    /**
     * Where the pie's box has room beside the pie, the tooltip stands there: a gap past where the slice that is
     * pointed at reaches, on the slice's side of the pie, with its middle at the height of the slice's. It covers
     * nothing of the pie.
     */
    @Test
    fun the_tooltip_stands_beside_the_pie_where_there_is_room() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Sources(width = 800.dp, legend = null, state = state) } }
        val box = boundsOf(PIE_PLOT)
        val middle = (box.left + box.right).value / 2f
        // The slice that stands out reaches the edge of the room the pie keeps: half the box's height from its
        // middle.
        val past = HEIGHT.value / 2f + TOOLTIP_GAP
        val pointed = listOf("direct" to FOUR_MIDDLES[0], "search" to FOUR_MIDDLES[1], "mail" to FOUR_MIDDLES[3])
        pointed.forEach { (key, turn) ->
            state.selection = ChartSelection(key)
            waitForIdle()
            val card = boundsOf(PIE_TOOLTIP)
            val at = onThePie(turn, far = 0.62f)
            if (turn < 180f) {
                assertTrue(abs(card.left.value - (middle + past)) <= 1f, "a gap past the rim, after $key: $card")
            } else {
                assertTrue(abs(card.right.value - (middle - past)) <= 1f, "a gap past the rim, before $key: $card")
            }
            // Its middle at the height of the slice's, as far as the box lets it.
            val half = (card.bottom - card.top).value / 2f
            val level = at.y.coerceIn(half, HEIGHT.value - half)
            assertTrue(abs((card.top + card.bottom).value / 2f - level) <= 1f, "at the height of $key's: $card")
        }
    }

    /**
     * The room beside the pie is enough where the card fits in it to the pixel, between the gap past the slice's
     * reach and the box's edge; in a box two pixels narrower the card has no room there and stands over its slice.
     * A slice whose middle is on the upright through the pie's middle has its card where lines end.
     */
    @Test
    fun the_tooltip_stands_beside_the_pie_where_it_just_fits() = runComposeUiTest {
        val state = ChartState()
        var width by mutableStateOf(800.dp)
        var slices by mutableStateOf(FOUR_SOURCES)
        setContent { TestTheme { Sources(slices = slices, width = width, legend = null, state = state) } }
        // How far from the pie's middle a card beside it begins: the slice's reach, half the box's height, and a gap.
        val past = HEIGHT / 2 + TOOLTIP_GAP.dp

        fun card(key: String): DpRect {
            state.selection = ChartSelection(key)
            waitForIdle()
            return boundsOf(PIE_TOOLTIP)
        }
        // The first slice is on the right of the pie and the second on its left: each card's own width.
        listOf("direct" to true, "search" to false).forEach { (key, after) ->
            width = 800.dp
            val wide = card(key).let { it.right - it.left }
            width = (past + wide) * 2
            val fits = card(key)
            assertEquals(if (after) width else 0.dp, if (after) fits.right else fits.left, "to the box's edge, $key")
            assertEquals(wide, fits.right - fits.left, "the card is as wide as it was")
            width = (past + wide) * 2 - 2.dp
            val over = card(key)
            assertTrue(over.left > 0.dp && over.right < width, "no room beside the pie for $key: $over")
        }
        // A pie of one slice: its middle is straight under the pie's.
        width = 800.dp
        slices = FOUR_SOURCES.take(1)
        waitForIdle()
        assertEquals(400.dp + past, card("direct").left, "where lines end, for a slice on the upright")
    }

    /**
     * A pie as wide as its box has no room beside it. There the tooltip stands across the pie's middle from its
     * slice, as a radar's does: a gap over the middle for a slice whose middle is under it, and a gap under the
     * middle for one over it or level with it, with its own middle as far along as the slice's. The slice it tells
     * stays in sight, and so does what a ring holds in its hole: the card keeps clear of the hole.
     */
    @Test
    fun the_tooltip_stands_across_the_middle_from_its_slice() = runComposeUiTest {
        var hole by mutableStateOf(0f)
        val state = ChartState()
        setContent { TestTheme { Sources(hole = hole, legend = null, state = state) } }
        val middle = onThePie(0f, far = 0f)
        // The first slice's middle is level with the pie's, at three o'clock; the second's is low on the left and
        // the last's high.
        listOf("direct" to FOUR_MIDDLES[0], "search" to FOUR_MIDDLES[1], "mail" to FOUR_MIDDLES[3]).forEach {
            val (key, turn) = it
            state.selection = ChartSelection(key)
            waitForIdle()
            val card = boundsOf(PIE_TOOLTIP)
            val heart = onThePie(turn, far = 0.62f)
            if (heart.y > middle.y + 0.5f) {
                assertTrue(abs(card.bottom.value - (middle.y - TOOLTIP_GAP)) <= 1f, "over the middle, $key: $card")
            } else {
                assertTrue(abs(card.top.value - (middle.y + TOOLTIP_GAP)) <= 1f, "under the middle, $key: $card")
            }
            assertTrue(abs((card.left + card.right).value / 2f - heart.x) <= 1f, "as far along as $key: $card")
        }
        hole = 0.5f
        listOf("direct", "search", "mail").forEach { key ->
            state.selection = ChartSelection(key)
            waitForIdle()
            val card = boundsOf(PIE_TOOLTIP)
            val clear = card.bottom.value <= middle.y - OUTER / 2 || card.top.value >= middle.y + OUTER / 2
            assertTrue(clear, "clear of the hole, $key: $card")
        }
    }

    /** In a box too narrow for the card to stand with its middle over a slice's, it is kept inside the box. */
    @Test
    fun the_tooltip_stays_inside_the_pie_s_box() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Sources(width = 150.dp, legend = null, state = state) } }
        val box = boundsOf(PIE_PLOT)
        listOf("direct", "search", "social", "mail").forEach { key ->
            state.selection = ChartSelection(key)
            waitForIdle()
            val kept = boundsOf(PIE_TOOLTIP)
            assertTrue(kept.left >= box.left && kept.right <= box.right, "inside across, $key: $kept in $box")
            assertTrue(kept.top >= box.top && kept.bottom <= box.bottom, "inside down, $key: $kept in $box")
        }
        state.selection = ChartSelection("direct")
        waitForIdle()
        assertEquals(box.right, boundsOf(PIE_TOOLTIP).right, "as far to the side of its slice as the box lets it")
    }

    /**
     * A pie turns clockwise in a language read from the right too: its first slice is still on the right. Its
     * legend follows the reading direction, and where lines start is the right there.
     */
    @Test
    fun a_pie_turns_the_same_way_in_a_language_read_from_the_right() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) {
                Sources(legend = ChartLegend(position = ChartLegendPosition.Start))
            }
        }
        val plot = boundsOf(PIE_PLOT)
        val first = boundsOf(pieSlice(1))
        val second = boundsOf(pieSlice(2))
        val middle = (plot.left + plot.right) / 2
        assertTrue(first.left > middle, "the first slice is on the right: $first in $plot")
        assertTrue(second.right < middle, "the second is on the left: $second in $plot")
        assertEquals(0.dp, plot.left)
        assertTrue(boundsOf(pieLegend("direct")).left > plot.right, "the legend is where lines start, on the right")
    }

    private companion object {
        const val CENTER = "center"

        /** A phone's chart is this tall where nothing says, with this much between it and its legend. */
        val HEIGHT = 220.dp
        val GAP = 8.dp

        /** The radius of the pie in a box as tall as that, and how far a phone's tooltip keeps from its slice. */
        const val OUTER = 106f
        const val TOOLTIP_GAP = 16f
    }
}
