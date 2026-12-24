package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartColorScale
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.heatmap.HeatmapShades
import com.pantrixui.android.components.chart.treemap.TreemapItem
import com.pantrixui.android.components.chart.treemap.TreemapModel
import com.pantrixui.android.components.chart.treemap.TreemapParts
import com.pantrixui.android.components.chart.treemap.TreemapWords
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A scale of shades: what a value is drawn in, of one colour on the chart's ground or from a low colour to the
 * scale's colour, mixed in Oklab; and a treemap's tiles shaded by it.
 */
@RunWith(RobolectricTestRunner::class)
class ShadeScaleTest {
    private val look = ChartLook(
        style = ChartStyle(),
        paint = ChartPaint(
            series = listOf(Color.Blue, Color.Green),
            grid = Color.Gray,
            axis = Color.Gray,
            label = Color.Black,
            crosshair = Color.Black,
            tooltipContainer = Color.White,
            tooltipBorder = Color.Gray,
            tooltipText = Color.Black,
            tooltipLabel = Color.Black,
            disabled = Color.Gray,
            ring = Color.Black
        ),
        tag = null
    )

    /**
     * From a low colour to the scale's colour, the two are mixed in Oklab: the least is the low colour itself and
     * the most the colour, and halfway is not the two's average by their channels.
     */
    @Test
    fun a_scale_of_two_colours_mixes_them_in_oklab() {
        val shades = HeatmapShades(ChartColorScale(color = Color.Blue, low = Color.Red), 0.0, 10.0, look)
        assertClose(Color.Red, shades.shade(0f), "the least")
        assertClose(Color.Blue, shades.shade(1f), "the most")
        assertClose(lerp(Color.Red, Color.Blue, 0.5f), shades.shadeOf(5.0), "halfway, in Oklab")
        assertFalse(shades.shadeOf(5.0).isCloseTo(Color(0.5f, 0f, 0.5f)), "and not by the channels")
        assertClose(lerp(Color.Red, Color.Blue, 0.25f), shades.shadeOf(2.5), "a quarter of the way")
        // A low colour that lets the ground show through is laid on it, as every shade is.
        val seenThrough = ChartColorScale(color = Color.Blue, low = Color.Red.copy(alpha = 0.5f))
        val clear = HeatmapShades(seenThrough, 0.0, 1.0, look)
        assertClose(Color.Red.copy(alpha = 0.5f).compositeOver(Color.White), clear.shade(0f), "on the ground")
    }

    /**
     * With no low colour, a shade is a share of the colour on the ground: an eighth of it and a little more at the
     * least, all of it at the most. With none, the colour is the chart's first.
     */
    @Test
    fun a_scale_of_one_colour_lays_a_share_of_it_on_the_ground() {
        val shades = HeatmapShades(ChartColorScale(), 0.0, 10.0, look)
        assertClose(Color.Blue.copy(alpha = 0.12f).compositeOver(Color.White), shades.shade(0f), "the least")
        assertClose(Color.Blue.copy(alpha = 0.56f).compositeOver(Color.White), shades.shadeOf(5.0), "halfway")
        assertClose(Color.Blue, shades.shade(1f), "the most")
    }

    /** A scale's ends are its own, or else the least and the most of the values, or nought and one with none. */
    @Test
    fun a_scale_s_ends_are_its_own_or_the_values() {
        val own = HeatmapShades(ChartColorScale(min = 5.0), 1.0, 9.0, look)
        assertEquals(5.0 to 9.0, own.least to own.most)
        val none = HeatmapShades(ChartColorScale(), null, null, look)
        assertEquals(0.0 to 1.0, none.least to none.most)
    }

    /** Two scales are the same where all five of what they are made of are: the low colour among them. */
    @Test
    fun two_scales_differ_by_their_low_colour() {
        assertEquals(ChartColorScale(low = Color.Red), ChartColorScale(low = Color.Red))
        assertEquals(ChartColorScale(low = Color.Red).hashCode(), ChartColorScale(low = Color.Red).hashCode())
        assertNotEquals(ChartColorScale(low = Color.Red), ChartColorScale())
        assertTrue("low=" in ChartColorScale(low = Color.Red).toString(), ChartColorScale(low = Color.Red).toString())
    }

    /**
     * Given a scale, a treemap's tile is the shade of its value, whatever colour it or its group names, between the
     * least and the most of the tiles' values; given none, its own colour or its group's.
     */
    @Test
    fun a_treemap_s_scale_shades_its_tiles_by_their_values() {
        val items = listOf(
            TreemapItem("a", "A", 10, color = Color.Magenta),
            TreemapItem("g", "G", children = listOf(TreemapItem("b", "B", 30), TreemapItem("c", "C", 20)))
        )
        val words = TreemapWords(PantrixStrings.English, null, null)
        val scale = ChartColorScale(color = Color.Blue, low = Color.Red)
        val shaded = TreemapParts(TreemapModel(items), look, words, scale)
        val shades = assertNotNull(shaded.shades)
        assertEquals(10.0 to 30.0, shades.least to shades.most)
        val keys = shaded.model.leaves.map { it.key }
        assertClose(Color.Red, shaded.colorOf(keys.indexOf("a")), "the least, its own colour not read")
        assertClose(Color.Blue, shaded.colorOf(keys.indexOf("b")), "the most")
        assertClose(lerp(Color.Red, Color.Blue, 0.5f), shaded.colorOf(keys.indexOf("c")), "halfway")
        assertEquals(shaded.colorOf(keys.indexOf("c")), shaded.pointAt(keys.indexOf("c"))?.color, "and so is its point")
        val plain = TreemapParts(TreemapModel(items), look, words, scale = null)
        assertNull(plain.shades)
        assertEquals(Color.Magenta, plain.colorOf(keys.indexOf("a")), "with no scale, its own")
        assertEquals(Color.Green, plain.colorOf(keys.indexOf("b")), "or its group's")
    }
}

/**
 * A scale of two colours in pixels, at four pixels to a dp: a heatmap's cells and its bar, and a treemap's tiles and
 * its scale. The heatmap is the colour tests' (Monday nought, fifty and a hundred, Tuesday a hundred, nothing and
 * twenty), and the treemap's two boxes are three quarters and a quarter of it.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class ShadeScaleColorsTest {
    private val first = TOLD_APART.chart[0]
    private val low = Color.Red

    /** The shade of what is [share] of the way along a scale from [low] to the chart's first colour. */
    private fun mixed(share: Float): Color = lerp(low, first, share)

    /**
     * A cell of the least is in the low colour, one of the most in the scale's colour, and one between them in the
     * two mixed; the bar runs through the same shades from end to end.
     */
    @Test
    fun a_heatmap_s_cells_and_bar_go_from_the_low_colour_to_the_colour() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                Grid(modifier = Modifier.height(180.dp), width = 200.dp, xAxis = null, yAxis = null, scale = SCALE)
            }
        }
        val cells = drawnAs(HEATMAP_PLOT)
        assertClose(low, cells[130, 100], "nought, the least")
        assertClose(mixed(0.5f), cells[400, 100], "fifty, halfway")
        assertClose(first, cells[670, 100], "a hundred, the most")

        // A run of a hundred and twenty dp: the full colour at its very end.
        fun bar(): PixelMap = drawnAs(HEATMAP_LEGEND)
        val end = assertNotNull(bar().boundsOf(first), "the end of the run")
        assertClose(mixed(0.5f), bar()[end.right - 240, 32], "halfway along, in Oklab")
        assertClose(mixed(0.25f), bar()[end.right - 360, 32], "a quarter of the way")
        assertClose(mixed(0.125f), bar()[end.right - 420, 32], "an eighth of it")
        assertClose(low, bar()[end.right - 478, 32], "its start")
    }

    /**
     * A treemap given a scale has its tiles in the shades of their values, and its scale where its legend says,
     * the values at its ends written as the tooltip writes them; with no scale, or no legend, it shows none.
     */
    @Test
    fun a_treemap_s_tiles_are_shaded_and_its_scale_shown() = runComposeUiTest {
        var scale by mutableStateOf<ChartColorScale?>(SCALE)
        var legend by mutableStateOf<ChartLegend?>(ChartLegend())
        setContent {
            ColorPage(colors = TOLD_APART) {
                Boxes(
                    modifier = Modifier.height(180.dp),
                    width = 200.dp,
                    scale = scale,
                    labels = null,
                    legend = legend,
                    tooltip = ChartTooltip(format = { "${it.toInt()} u" })
                )
            }
        }
        val tiles = drawnAs(TREEMAP_PLOT)
        assertClose(first, tiles[300, 100], "the big one, the most")
        assertClose(low, tiles[700, 100], "the small one, the least")
        assertEquals(listOf("25 u", "75 u"), textsUnder(TREEMAP_LEGEND), "the scale, its ends written by the tooltip")
        legend = null
        waitForIdle()
        assertEquals(0, legends(), "no legend, no scale")
        legend = ChartLegend()
        scale = null
        waitForIdle()
        assertEquals(0, legends(), "and none with nothing to show")
        assertClose(TOLD_APART.chart[1], drawnAs(TREEMAP_PLOT)[700, 100], "each tile in its own colour again")
    }

    private fun ComposeUiTest.legends(): Int = onAllNodesWithTag(TREEMAP_LEGEND).fetchSemanticsNodes().size

    private companion object {
        /** A scale from red to the chart's first colour. */
        val SCALE = ChartColorScale(low = Color.Red)
    }
}
