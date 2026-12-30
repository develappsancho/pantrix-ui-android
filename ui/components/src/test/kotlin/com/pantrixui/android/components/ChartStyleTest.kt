package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.pantrixStyles
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * A chart's style: how tall it is where nothing says, its lines and marks, and the room between its parts, of which
 * density scales the room and leaves the rest, and which a brand, a theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class ChartStyleTest {
    /** A chart leaves a phone's screen room, marks its values a finger apart and keeps its tooltip clear of it. */
    @Test
    fun a_chart_leaves_a_phone_s_screen_room() {
        assertEquals(PHONE, ChartStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        CHANGES.forEachIndexed { index, one ->
            val merged = PHONE.merge(one)
            assertNotEquals(PHONE, merged, "the change $index changes nothing")
            val changed = merged.fields().zip(PHONE.fields()).count { (now, was) -> now != was }
            assertEquals(1, changed, "the change $index alone")
            assertEquals(one.fields()[index], merged.fields()[index], "the change $index is the one that was asked")
        }
        assertEquals(PHONE, PHONE.merge(ChartStyle()))
        assertSame(PHONE, PHONE.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = ChartStyle()
        assertEquals(ShapeSpec.Unspecified, unset.tooltipShape)
        assertEquals(List(DIMENSIONS) { Dp.Unspecified }, unset.dimensions())
        assertTrue(unset.barBandShare.isNaN() && unset.markBandAlpha.isNaN(), "the two shares are unset")
        assertNull(unset.patterns, "patterns left to the system")
    }

    /** Patterns a style turns off stay off over one that turns them on, and a style that says nothing keeps them. */
    @Test
    fun a_style_s_patterns_go_over_another_s() {
        val on = ChartStyle(patterns = true)
        assertEquals(true, on.merge(ChartStyle()).patterns)
        assertEquals(false, on.merge(ChartStyle(patterns = false)).patterns)
        assertEquals(true, on.scaled(2f).patterns, "density leaves them as they are")
    }

    /** A place's bars take more than none of its band and all of it at the most; a band is a share of its colour. */
    @Test
    fun the_shares_of_a_style_are_shares() {
        listOf(0f, -0.1f, 1.1f).forEach { share ->
            assertFailsWith<IllegalArgumentException> { ChartStyle(barBandShare = share) }
        }
        listOf(-0.1f, 1.1f).forEach { alpha ->
            assertFailsWith<IllegalArgumentException> { ChartStyle(markBandAlpha = alpha) }
        }
        assertEquals(1f, ChartStyle(barBandShare = 1f).barBandShare)
        assertEquals(0f, ChartStyle(markBandAlpha = 0f).markBandAlpha)
    }

    /**
     * The room between a chart's parts is air, and a denser screen has less of it, between two bars and between two
     * slices as well. A chart's height, the widths of its lines, its marks and its samples, how wide and how round
     * a bar is, how far a pointed slice stands out, how thick a gauge's arc is, how tall a meter's bar, a
     * tracker's blocks and a navigator's strip are, and its tooltip's shadow and corners are what it is, and stay.
     */
    @Test
    fun density_scales_the_room_between_the_parts_and_leaves_the_rest() {
        assertSame(PHONE, PHONE.scaled(1f))
        val scaled = PHONE.scaled(1.5f)
        val air = listOf(12.dp, 66.dp, 12.dp, 24.dp, 16.dp, 9.dp, 18.dp, 12.dp, 24.dp)
        assertEquals(
            listOf(220.dp, 2.dp, 8.dp, 10.dp, 1.dp) + air + listOf(3.dp, 3.dp, 40.dp, 4.dp, 3.dp) + ROUND +
                // A sankey's node is as wide as ever, and two of a column are further apart. No gap stays none.
                listOf(1.dp, 12.dp, 12.dp, 0.dp),
            scaled.dimensions()
        )
        assertEquals(PHONE.tooltipShape, scaled.tooltipShape)
        PantrixDensity.entries.forEach { density ->
            val resolved = ChartStyle.resolve(density = density)
            assertEquals(PHONE.scaled(density.scale), resolved, "at $density")
        }
    }

    /** A style that sets one field is still a style that sets one field after it is scaled. */
    @Test
    fun what_a_style_does_not_set_stays_unset_when_it_is_scaled() {
        val scaledOnes = setOf(5, 6, 7, 8, 10, 12, 13, 14, 16, 19, 32, 33)
        CHANGES.forEachIndexed { index, one ->
            val scaled = one.scaled(2f)
            val unset = scaled.fields().withIndex().filter { it.index != index }.map { it.value }
            assertEquals(ChartStyle().fields().filterIndexed { place, _ -> place != index }, unset, "the change $index")
            if (index in scaledOnes) {
                assertEquals((one.fields()[index] as Dp) * 2, scaled.fields()[index], "the change $index is room")
            } else {
                assertEquals(one.fields()[index], scaled.fields()[index], "the change $index is no room")
            }
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = PHONE.merge(ChartStyle())
        assertEquals(PHONE, PHONE.merge(PHONE))
        assertEquals(PHONE.hashCode(), PHONE.merge(PHONE).hashCode())
        assertEquals(same, same, "a style and itself")
        val others = CHANGES.map { PHONE.merge(it) }
        others.forEach { other -> assertNotEquals(PHONE, other) }
        assertEquals(others.size + 1, (others + PHONE).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(PHONE, ShapeRole.Small)
        assertEquals(
            "ChartStyle(height=${220.dp}, lineWidth=${2.dp}, markerSize=${8.dp}, selectedMarkerSize=${10.dp}, " +
                "gridWidth=${1.dp}, labelGap=${8.dp}, tickSpacing=${44.dp}, legendGap=${8.dp}, " +
                "legendItemGap=${16.dp}, swatchSize=${16.dp}, swatchGap=${6.dp}, tooltipShape=Small, " +
                "tooltipHorizontalPadding=${12.dp}, tooltipVerticalPadding=${8.dp}, tooltipGap=${16.dp}, " +
                "tooltipElevation=${3.dp}, barGap=${2.dp}, barMaxWidth=${40.dp}, barRadius=${4.dp}, " +
                "sliceGap=${2.dp}, selectedSliceOffset=${4.dp}, gaugeWidth=${16.dp}, " +
                "meterHeight=${8.dp}, trackerHeight=${32.dp}, bubbleMinSize=${8.dp}, bubbleMaxSize=${40.dp}, " +
                "navigatorHeight=${44.dp}, barBandShare=0.7, markLineWidth=${1.dp}, markBandAlpha=0.12, " +
                "patterns=null, nodeWidth=${12.dp}, nodeGap=${8.dp}, gridDash=null, areaAlpha=NaN, " +
                "stackGap=${0.dp})",
            PHONE.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val names = listOf(
            "height",
            "lineWidth",
            "markerSize",
            "selectedMarkerSize",
            "gridWidth",
            "labelGap",
            "tickSpacing",
            "legendGap",
            "legendItemGap",
            "swatchSize",
            "swatchGap",
            "tooltipHorizontalPadding",
            "tooltipVerticalPadding",
            "tooltipGap",
            "tooltipElevation",
            "barGap",
            "barMaxWidth",
            "barRadius",
            "sliceGap",
            "selectedSliceOffset",
            "gaugeWidth",
            "meterHeight",
            "trackerHeight",
            "bubbleMinSize",
            "bubbleMaxSize",
            "navigatorHeight",
            "markLineWidth",
            "nodeWidth",
            "nodeGap",
            "stackGap"
        )
        val sizes = names.mapIndexed { index, name -> "chart.$name" to (index + 31).dp }.toMap()
        val brand = ComponentTokenOverrides(shapes = mapOf("chart.tooltipShape" to ShapeRole.Full), dimensions = sizes)
        val branded = checkNotNull(ChartStyle.brandOverride(brand))
        assertEquals(ShapeRole.Full, branded.tooltipShape)
        assertEquals(List(DIMENSIONS) { (it + 31).dp }, branded.dimensions())
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val gapOnly = ComponentTokenOverrides(dimensions = mapOf("chart.labelGap" to 20.dp))
        assertEquals(ChartStyle(labelGap = 20.dp), ChartStyle.brandOverride(gapOnly))
        assertNull(ChartStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("card.elevation" to 4.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("chart.labelGap" to 20.dp))
        val styles = pantrixStyles(ChartStyle.override(ChartStyle(lineWidth = 3.dp)))
        val branded = PHONE.merge(ChartStyle(labelGap = 20.dp))
        assertEquals(branded, ChartStyle.resolve(brand))
        val themed = branded.merge(ChartStyle(lineWidth = 3.dp))
        assertEquals(themed, ChartStyle.resolve(brand, styles))
        assertEquals(
            themed.scaled(PantrixDensity.Spacious.scale),
            ChartStyle.resolve(brand, styles, PantrixDensity.Spacious)
        )
    }
}

/** A phone's preset, which the tests change a field at a time. */
private val PHONE = ChartStyle(
    height = 220.dp,
    lineWidth = 2.dp,
    markerSize = 8.dp,
    selectedMarkerSize = 10.dp,
    gridWidth = 1.dp,
    labelGap = 8.dp,
    tickSpacing = 44.dp,
    legendGap = 8.dp,
    legendItemGap = 16.dp,
    swatchSize = 16.dp,
    swatchGap = 6.dp,
    tooltipShape = ShapeRole.Small,
    tooltipHorizontalPadding = 12.dp,
    tooltipVerticalPadding = 8.dp,
    tooltipGap = 16.dp,
    tooltipElevation = 3.dp,
    barGap = 2.dp,
    barMaxWidth = 40.dp,
    barRadius = 4.dp,
    sliceGap = 2.dp,
    selectedSliceOffset = 4.dp,
    gaugeWidth = 16.dp,
    meterHeight = 8.dp,
    trackerHeight = 32.dp,
    bubbleMinSize = 8.dp,
    bubbleMaxSize = 40.dp,
    navigatorHeight = 44.dp,
    barBandShare = 0.7f,
    markLineWidth = 1.dp,
    markBandAlpha = 0.12f,
    nodeWidth = 12.dp,
    nodeGap = 8.dp,
    stackGap = 0.dp
)

/** The sizes of the round and the small charts' own marks and of the bubbles, which density leaves as they are. */
private val ROUND = listOf(4.dp, 16.dp, 8.dp, 32.dp, 8.dp, 40.dp, 44.dp)

/** How many of a style's fields are sizes: all but its tooltip's shape and its two shares. */
private const val DIMENSIONS = 30

/** Each field set by itself, to a value no preset has, in the order the style declares its fields. */
private val CHANGES: List<ChartStyle> = listOf(
    ChartStyle(height = 301.dp),
    ChartStyle(lineWidth = 5.dp),
    ChartStyle(markerSize = 13.dp),
    ChartStyle(selectedMarkerSize = 17.dp),
    ChartStyle(gridWidth = 3.dp),
    ChartStyle(labelGap = 21.dp),
    ChartStyle(tickSpacing = 57.dp),
    ChartStyle(legendGap = 23.dp),
    ChartStyle(legendItemGap = 27.dp),
    ChartStyle(swatchSize = 29.dp),
    ChartStyle(swatchGap = 11.dp),
    ChartStyle(tooltipShape = ShapeRole.Full),
    ChartStyle(tooltipHorizontalPadding = 19.dp),
    ChartStyle(tooltipVerticalPadding = 15.dp),
    ChartStyle(tooltipGap = 33.dp),
    ChartStyle(tooltipElevation = 9.dp),
    ChartStyle(barGap = 7.dp),
    ChartStyle(barMaxWidth = 53.dp),
    ChartStyle(barRadius = 25.dp),
    ChartStyle(sliceGap = 14.dp),
    ChartStyle(selectedSliceOffset = 37.dp),
    ChartStyle(gaugeWidth = 43.dp),
    ChartStyle(meterHeight = 47.dp),
    ChartStyle(trackerHeight = 59.dp),
    ChartStyle(bubbleMinSize = 61.dp),
    ChartStyle(bubbleMaxSize = 67.dp),
    ChartStyle(navigatorHeight = 71.dp),
    ChartStyle(barBandShare = 0.55f),
    ChartStyle(markLineWidth = 3.dp),
    ChartStyle(markBandAlpha = 0.3f),
    ChartStyle(patterns = true),
    ChartStyle(nodeWidth = 73.dp),
    ChartStyle(nodeGap = 79.dp),
    ChartStyle(stackGap = 83.dp)
)

/** A style's fields in the order it declares them. */
private fun ChartStyle.fields(): List<Any?> = listOf(
    height,
    lineWidth,
    markerSize,
    selectedMarkerSize,
    gridWidth,
    labelGap,
    tickSpacing,
    legendGap,
    legendItemGap,
    swatchSize,
    swatchGap,
    tooltipShape,
    tooltipHorizontalPadding,
    tooltipVerticalPadding,
    tooltipGap,
    tooltipElevation,
    barGap,
    barMaxWidth,
    barRadius,
    sliceGap,
    selectedSliceOffset,
    gaugeWidth,
    meterHeight,
    trackerHeight,
    bubbleMinSize,
    bubbleMaxSize,
    navigatorHeight,
    barBandShare,
    markLineWidth,
    markBandAlpha,
    patterns,
    nodeWidth,
    nodeGap,
    stackGap
)

/** A style's sizes: its fields but its tooltip's shape and its shares. */
private fun ChartStyle.dimensions(): List<Dp> = fields().filterIsInstance<Dp>()
