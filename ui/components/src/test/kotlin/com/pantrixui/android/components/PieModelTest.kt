package com.pantrixui.android.components

import androidx.compose.ui.graphics.Color
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.LegendEntry
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.components.chart.common.placeRound
import com.pantrixui.android.components.chart.pie.PieArc
import com.pantrixui.android.components.chart.pie.PieModel
import com.pantrixui.android.components.chart.pie.PieParts
import com.pantrixui.android.components.chart.pie.PieSlice
import com.pantrixui.android.components.chart.pie.PieWords
import com.pantrixui.android.components.chart.pie.amount
import com.pantrixui.android.components.chart.pie.arcsOf
import com.pantrixui.android.foundation.l10n.PantrixStrings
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
 * What a pie is counted from: which slices have a part of it and how much of the turn each takes, how they are told
 * apart, and what is written for them.
 */
@RunWith(RobolectricTestRunner::class)
class PieModelTest {
    /** Each slice is as much of the whole turn as its amount is of the sum, one after the other from twelve. */
    @Test
    fun a_slice_is_as_much_of_the_turn_as_it_is_of_the_whole() {
        val arcs = arcsOf(listOf(500.0, 300.0, 150.0, 50.0))
        assertEquals(listOf(0, 1, 2, 3), arcs.map { it.index })
        assertTurns(listOf(0f, 180f, 288f, 342f), arcs.map { it.start })
        assertTurns(listOf(180f, 108f, 54f, 18f), arcs.map { it.sweep })
        assertTurns(FOUR_MIDDLES, arcs.map { it.middle })
        // The amounts are shares of their sum, whatever they come to.
        assertTurns(listOf(90f, 270f), arcsOf(listOf(0.25, 0.75)).map { it.sweep })
        assertEquals(listOf(PieArc(0, 0f, 360f)), arcsOf(listOf(7.0)))
    }

    /**
     * A slice that counts for nothing has no part of the pie, and keeps its number: the slices after it are still
     * the third and the fourth of their pie. What is under nought counts for nothing, and takes nothing away.
     */
    @Test
    fun a_slice_that_counts_for_nothing_has_no_part_and_keeps_its_place() {
        val arcs = arcsOf(listOf(100.0, 0.0, 100.0, -50.0, 200.0))
        assertEquals(listOf(0, 2, 4), arcs.map { it.index })
        assertTurns(listOf(0f, 90f, 180f), arcs.map { it.start })
        assertTurns(listOf(90f, 90f, 180f), arcs.map { it.sweep })
        assertEquals(emptyList(), arcsOf(emptyList()))
        assertEquals(emptyList(), arcsOf(listOf(0.0, 0.0)))
        assertEquals(emptyList(), arcsOf(listOf(-3.0)))
    }

    /** A slice counts for its value where that is a number over nought, and for nothing otherwise. */
    @Test
    fun a_slice_counts_for_its_value_where_that_is_over_nought() {
        val counted = listOf<Number?>(3, 2.5, 0, -4, null, Double.NaN, Double.POSITIVE_INFINITY, 7L, 0.001f)
        val amounts = counted.map { PieSlice("k", "K", it).amount }
        assertEquals(listOf(3.0, 2.5, 0.0, 0.0, 0.0, 0.0, 0.0, 7.0), amounts.dropLast(1))
        assertTrue(abs(amounts.last() - 0.001) < 1e-6, "a small value is still a value: ${amounts.last()}")
    }

    /** The slices of a pie are told apart by their keys: two with one key are refused, and the message names it. */
    @Test
    fun the_slices_of_a_pie_are_told_apart_by_their_keys() {
        val model = PieModel(FOUR_SOURCES)
        assertEquals(listOf("direct", "search", "social", "mail"), model.keys)
        assertEquals(listOf(0, 1, 2, 3), model.keys.map { model.indexOf(it) })
        assertEquals(listOf(-1, -1, -1), listOf<Any?>("Direct", 2, null).map { model.indexOf(it) })
        val refused = assertFailsWith<IllegalArgumentException> {
            PieModel(listOf(PieSlice("a", "A", 1), PieSlice("b", "B", 2), PieSlice("a", "Again", 3)))
        }
        assertTrue("[a]" in refused.message.orEmpty(), "the message names the key: ${refused.message}")
        assertEquals(emptyList(), PieModel(emptyList()).keys)
    }

    /** A slice the legend has taken out counts for nothing, and the others for what they are. */
    @Test
    fun a_hidden_slice_counts_for_nothing() {
        val model = PieModel(FOUR_SOURCES + PieSlice("none", "None", null))
        assertEquals(listOf(500.0, 300.0, 150.0, 50.0, 0.0), model.amounts(emptySet()))
        assertEquals(listOf(0.0, 300.0, 150.0, 0.0, 0.0), model.amounts(setOf("direct", "mail", "elsewhere")))
    }

    /**
     * Two slices are one where everything they were built from is the same, and a whole number and the same number
     * with a fraction of nought are one value.
     */
    @Test
    fun slices_with_the_same_values_are_equal() {
        val slice = PieSlice("direct", "Direct", 500, OWN_PURPLE)
        assertEquals(slice, slice)
        assertEquals(slice, PieSlice("direct", "Direct", 500.0, OWN_PURPLE))
        assertEquals(slice.hashCode(), PieSlice("direct", "Direct", 500L, OWN_PURPLE).hashCode())
        val others = listOf(
            PieSlice("search", "Direct", 500, OWN_PURPLE),
            PieSlice("direct", "Search", 500, OWN_PURPLE),
            PieSlice("direct", "Direct", 501, OWN_PURPLE),
            PieSlice("direct", "Direct", null, OWN_PURPLE),
            PieSlice("direct", "Direct", 500, OWN_PINK),
            PieSlice("direct", "Direct", 500)
        )
        others.forEach { other -> assertNotEquals(slice, other) }
        assertEquals(others.size + 1, (others + slice).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(slice, "direct")
        assertEquals(Color.Unspecified, PieSlice("direct", "Direct", 500).color)
        assertEquals("PieSlice(key=direct, name=Direct, value=500)", slice.toString())
    }

    /**
     * A slice is handed to a tooltip and to a press as a point: its key for its series and its place, its name, its
     * value, and its value written with its share of the whole after it. A slice with no part of the pie is none.
     */
    @Test
    fun a_slice_is_written_with_its_value_and_its_share() {
        val pie = parts(FOUR_SOURCES + PieSlice("none", "None", null))
        assertEquals(
            ChartPoint("search", "Search", "search", "Search", 300.0, "300 (30%)", SERIES[1]),
            pie.pointAt(1)
        )
        assertEquals(
            listOf("Direct: 500 (50%)", "Search: 300 (30%)", "Social: 150 (15%)", "Mail: 50 (5%)", null),
            (0..4).map { pie.said(it) }
        )
        assertEquals(listOf(null, null, null), listOf(4, 5, -1).map { pie.pointAt(it) })
        // A slice counts for what it is, however little that is.
        val small = parts(listOf(PieSlice("a", "A", 0.5), PieSlice("b", "B", 1.5)))
        assertEquals(listOf("A: 0.5 (25%)", "B: 1.5 (75%)"), (0..1).map { small.said(it) })
        // A share is written with one digit after the mark, where it has one, and a value in the theme's way.
        val thirds = parts(listOf(PieSlice("a", "A", 1000), PieSlice("b", "B", 2000.5)))
        assertEquals(listOf("A: 1,000 (33.3%)", "B: 2,000.5 (66.7%)"), (0..1).map { thirds.said(it) })
        val turkish = parts(thirds.model.slices, strings = PantrixStrings.Turkish)
        assertEquals(listOf("A: 1.000 (%33,3)", "B: 2.000,5 (%66,7)"), (0..1).map { turkish.said(it) })
    }

    /** A tooltip's own way of writing a value writes it for a slice too, and the share stays as the theme has it. */
    @Test
    fun a_tooltip_s_format_writes_the_value_and_leaves_the_share() {
        val pie = parts(FOUR_SOURCES, format = { "${it.toInt()} visits" })
        assertEquals("500 visits (50%)", pie.pointAt(0)?.text)
        assertEquals("Mail: 50 visits (5%)", pie.said(3))
    }

    /** The shares are of what is shown: with a slice taken out, the others are shares of what is left. */
    @Test
    fun the_shares_are_of_the_slices_that_are_shown() {
        val pie = parts(FOUR_SOURCES, hidden = setOf("direct"))
        assertEquals(listOf(0.0, 300.0, 150.0, 50.0), pie.amounts)
        assertEquals(listOf(1, 2, 3), pie.arcs.map { it.index })
        val said = listOf(null, "Search: 300 (60%)", "Social: 150 (30%)", "Mail: 50 (10%)")
        assertEquals(said, (0..3).map { pie.said(it) })
        assertNull(pie.pointAt(0))
    }

    /**
     * What is written on a slice is its share with no digit after the mark, or its value as the labels say; a pie
     * that writes nothing on its slices has no words for them.
     */
    @Test
    fun a_label_is_the_share_or_the_value_as_the_labels_say() {
        val slices = listOf(PieSlice("a", "A", 1), PieSlice("b", "B", 2))
        assertEquals(listOf(null, null), (0..1).map { parts(slices).labelOf(it) })
        assertEquals(listOf("33%", "67%"), (0..1).map { parts(slices, labels = ChartDataLabels()).labelOf(it) })
        val own = parts(slices, labels = ChartDataLabels(format = { "v${it.toInt()}" }))
        assertEquals(listOf("v1", "v2"), (0..1).map { own.labelOf(it) })
    }

    /**
     * A slice is drawn in the chart colour of its place among the pie's slices, or in the colour it names: one that
     * names its own leaves the others theirs, and so does one that is taken out.
     */
    @Test
    fun a_slice_takes_the_colour_of_its_place_or_its_own() {
        val slices = listOf(
            PieSlice("a", "A", 1),
            PieSlice("b", "B", 2, OWN_PURPLE),
            PieSlice("c", "C", 3),
            PieSlice("d", "D", 4),
            PieSlice("e", "E", 5)
        )
        val pie = parts(slices, hidden = setOf("a"))
        assertEquals(listOf(SERIES[0], OWN_PURPLE, SERIES[2], SERIES[0], SERIES[1]), (0..4).map { pie.colorOf(it) })
        assertEquals(
            listOf(
                LegendEntry("a", "A", SERIES[0], Swatch(patch = true), shown = false),
                LegendEntry("b", "B", OWN_PURPLE, Swatch(patch = true), shown = true),
                LegendEntry("c", "C", SERIES[2], Swatch(patch = true), shown = true)
            ),
            pie.entries().take(3)
        )
    }

    /** Round a pie the arrows go on past the last slice to the first, and back before the first to the last. */
    @Test
    fun the_arrows_go_round_the_pie() {
        assertEquals(listOf(1, 2, 3, 0), (0..3).map { placeRound(it, 1, count = 4) })
        assertEquals(listOf(3, 0, 1, 2), (0..3).map { placeRound(it, -1, count = 4) })
        assertEquals(listOf(0, 3), listOf(1, -1).map { placeRound(-1, it, count = 4) })
        assertEquals(listOf(0, 0, 0, 0), listOf(1, -1).flatMap { by -> listOf(-1, 0).map { placeRound(it, by, 1) } })
        assertEquals(listOf(-1, -1, -1), listOf(1, -1, 0).map { placeRound(-1, it, count = 0) })
    }

    private fun assertTurns(
        expected: List<Float>,
        actual: List<Float>
    ) {
        assertEquals(expected.size, actual.size, "$actual")
        expected.zip(actual).forEach { (one, other) -> assertTrue(abs(one - other) < 0.001f, "$actual, not $expected") }
    }

    @Suppress("LongParameterList") // Each of them is a thing a pie's words rest on, and a test sets one at a time.
    private fun parts(
        slices: List<PieSlice>,
        hidden: Set<String> = emptySet(),
        strings: PantrixStrings = PantrixStrings.English,
        format: ((Double) -> String)? = null,
        labels: ChartDataLabels? = null
    ): PieParts {
        val look = ChartLook(ChartStyle(), PAINT, null)
        return PieParts(PieModel(slices), hidden, look, PieWords(strings, format, labels))
    }

    private companion object {
        /** Three chart colours: fewer than a pie may have slices, so that a fourth slice starts them again. */
        val SERIES = listOf(OWN_TEAL, OWN_ORANGE, OWN_BROWN)

        val PAINT = ChartPaint(
            series = SERIES,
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
