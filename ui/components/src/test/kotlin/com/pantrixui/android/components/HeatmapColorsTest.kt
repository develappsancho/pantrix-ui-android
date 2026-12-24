package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.common.ChartColorScale
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.inkOn
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A heatmap in pixels: its cells in the shades of their values, the gaps and the corners between them, the cell
 * that nothing fills, what is written in the cells and about them, the cell that is pointed at, and its scale.
 *
 * The chart is 200dp by 140dp at four pixels to a dp, with nothing written about it unless a test says: three
 * columns that begin at 0, 269 and 539 and end at 261, 531 and 800, and two rows from 0 to 276 and from 284 to 560.
 * Monday has nought, fifty and a hundred, and Tuesday a hundred, nothing and twenty.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class HeatmapColorsTest {
    private val first = TOLD_APART.chart[0]

    /**
     * The shade of what is [share] of the way along the scale, as it lies on the theme's surface: a cell is drawn
     * opaque, whatever the page under it is.
     */
    private fun shade(
        share: Float,
        of: Color = first
    ): Color = of.copy(alpha = 0.12f + 0.88f * share).compositeOver(TOLD_APART.surface)

    /**
     * A cell has the more of the chart's first colour the further its value is along the scale: a little of it at
     * the least, all of it at the most. It is opaque, its shade laid on the theme's surface and not on the page it
     * stands on, which is another colour here. Two cells are a gap apart, and their corners are round.
     */
    @Test
    fun a_cell_has_the_shade_of_its_value() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Bare() } }
        val drawn = plot()
        assertEquals(800 to 560, drawn.width to drawn.height)
        assertClose(shade(0f), drawn[130, 138], "nought, the least")
        assertTrue(shade(0f) != first.copy(alpha = 0.12f).compositeOver(COLOR_PAGE), "the page is no surface")
        assertClose(shade(0.5f), drawn[400, 138], "fifty, halfway")
        assertClose(first, drawn[670, 138], "a hundred, the most")
        assertClose(first, drawn[130, 422], "and again in the row under")
        assertClose(shade(0.2f), drawn[670, 422], "twenty")
        // The edges of the last column and of the first row, to the pixel, and the gaps between.
        assertClose(first, drawn[539, 138], "the last column begins")
        assertClose(COLOR_PAGE, drawn[535, 138], "after a gap")
        assertClose(first, drawn[670, 275], "the first row ends")
        assertClose(COLOR_PAGE, drawn[670, 280], "before a gap")
        assertClose(first, drawn[130, 284], "and the next begins")
        assertClose(COLOR_PAGE, drawn[798, 1], "a corner is round")
        assertClose(first, drawn[790, 10], "and the cell whole inside it")
    }

    /** A cell that nothing fills is drawn faint, in half of the grid's colour, and is no cell of a value. */
    @Test
    fun a_cell_that_nothing_fills_is_faint() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Bare() } }
        val faint = TOLD_APART.divider.copy(alpha = 0.5f).compositeOver(COLOR_PAGE)
        assertClose(faint, plot()[400, 422], "Tuesday at twelve")
        assertClose(faint, plot()[290, 300], "from inside its corner on")
        assertClose(COLOR_PAGE, plot()[265, 422], "a gap from the cells beside it")
    }

    /**
     * The scale's ends are the least and the most of the values unless it names them; with steps, the values of a
     * range have one shade; and its colour is the theme's first chart colour unless it names its own.
     */
    @Test
    fun the_scale_says_how_a_value_becomes_a_shade() = runComposeUiTest {
        var scale by mutableStateOf(ChartColorScale(min = 0.0, max = 200.0))
        setContent { ColorPage(colors = TOLD_APART) { Bare(scale = scale) } }
        assertClose(shade(0.5f), plot()[670, 138], "a hundred of two hundred")
        assertClose(shade(0.25f), plot()[400, 138], "fifty of them")
        scale = ChartColorScale(min = 50.0, max = 100.0)
        waitForIdle()
        assertClose(shade(0f), plot()[130, 138], "under the scale's least: the least")
        assertClose(shade(0f), plot()[400, 138], "at it")
        scale = ChartColorScale(steps = 2)
        waitForIdle()
        assertClose(shade(0f), plot()[670, 422], "twenty, in the first of two ranges")
        assertClose(first, plot()[400, 138], "fifty, in the second")
        scale = ChartColorScale(steps = 5)
        waitForIdle()
        assertClose(shade(0.25f), plot()[670, 422], "twenty, in the second of five")
        assertClose(shade(0.5f), plot()[400, 138], "fifty, in the third")
        scale = ChartColorScale(color = TOLD_APART.success.color)
        waitForIdle()
        assertClose(TOLD_APART.success.color, plot()[670, 138], "a colour of its own")
        assertClose(shade(0.5f, of = TOLD_APART.success.color), plot()[400, 138], "and its shades")
    }

    /**
     * A value is written in its cell where the heatmap has labels, in the one of black and white that reads better
     * on the cell's shade; a cell too small for its value has none, and a chart with no labels writes none.
     */
    @Test
    fun a_value_is_written_in_its_cell_where_it_has_room() = runComposeUiTest {
        var labels by mutableStateOf<ChartDataLabels?>(null)
        var width by mutableStateOf(200.dp)
        setContent { ColorPage(colors = TOLD_APART) { Bare(width = width, labels = labels) } }
        val dark = inkOn(first.compositeOver(TOLD_APART.surface))
        val light = inkOn(first.copy(alpha = 0.12f).compositeOver(TOLD_APART.surface))
        assertTrue(dark != light, "the tests' colours give the two ends of the scale different ink")
        assertTrue(!plot().shows(dark) && !plot().shows(light), "nothing written with no labels")
        labels = ChartDataLabels()
        waitForIdle()
        val most = assertNotNull(plot().boundsOf(dark, within = IntRect(539, 0, 800, 276)), "a hundred, in its cell")
        assertTrue(abs((most.left + most.right) / 2 - 670) <= 4, "in the cell's middle across: $most")
        assertTrue(abs((most.top + most.bottom) / 2 - 138) <= 6, "and down: $most")
        assertNotNull(plot().boundsOf(light, within = IntRect(0, 0, 261, 276)), "nought, in the other ink")
        assertNull(plot().boundsOf(light, within = IntRect(269, 284, 531, 560)), "nothing in the cell nothing fills")
        labels = ChartDataLabels(format = { "" })
        waitForIdle()
        assertTrue(!plot().shows(dark), "written as the labels say")
        // Three columns in forty dp: a cell of twelve has no room for three digits.
        labels = ChartDataLabels()
        width = 40.dp
        waitForIdle()
        assertTrue(!plot().shows(dark), "no room, no value")
    }

    /** The cell that is pointed at has a ring inside it, in the ink that reads on its shade, and no other has. */
    @Test
    fun the_cell_that_is_pointed_at_is_ringed() = runComposeUiTest {
        val state = ChartState()
        setContent { ColorPage(colors = TOLD_APART) { Bare(state = state) } }
        val ink = inkOn(first.compositeOver(TOLD_APART.surface))
        assertTrue(!plot().shows(ink), "no ring with nothing pointed at")
        state.selection = ChartSelection(2)
        waitForIdle()
        val ring = assertNotNull(plot().boundsOf(ink), "the ring")
        // Two dp wide, inside the cell's edge.
        assertEquals(IntRect(539, 0, 800, 276), ring)
        assertClose(ink, plot()[670, 4], "along its top")
        assertClose(ink, plot()[670, 7], "two dp wide")
        assertClose(first, plot()[670, 9], "and the cell as it was inside it")
        assertClose(first, plot()[130, 288], "no ring in another cell")
        state.selection = ChartSelection(4)
        waitForIdle()
        assertTrue(!plot().shows(ink), "nor for a datum that fills none")
    }

    /**
     * The names of the columns are written under the cells and the names of the rows where lines start, and the
     * cells have what the names leave; an axis that writes none leaves the cells its room.
     */
    @Test
    fun the_names_are_written_about_the_cells() = runComposeUiTest {
        var columns by mutableStateOf<ChartAxis?>(ChartAxis())
        var rows by mutableStateOf<ChartAxis?>(ChartAxis())
        setContent { ColorPage(colors = TOLD_APART) { Bare(xAxis = columns, yAxis = rows) } }
        val ink = TOLD_APART.textSecondary

        fun cells(): IntRect = assertNotNull(plot().boundsOf(first), "the two cells of a hundred")
        val both = cells()
        assertTrue(both.left > 40 && both.right == 800 && both.top == 0 && both.bottom < 520, "room for both: $both")
        val atTheSide = IntRect(0, 0, both.left, both.bottom)
        val beside = assertNotNull(plot().boundsOf(ink, within = atTheSide), "the rows' names")
        assertTrue(both.left - beside.right in 28..40, "a gap of eight dp from the cells: $beside")
        val atTheFoot = IntRect(both.left, both.bottom, 800, 560)
        val under = assertNotNull(plot().boundsOf(ink, within = atTheFoot), "the columns' names")
        assertTrue(under.top - both.bottom in 32..56, "a gap under them: $under")
        rows = ChartAxis(labels = false)
        waitForIdle()
        assertEquals(0, cells().left, "no names, and the cells begin at the chart's side")
        columns = null
        waitForIdle()
        assertEquals(IntRect(0, 0, 800, 560), cells())
        assertTrue(!plot().shows(ink), "and nothing written")
        columns = ChartAxis(label = { "" })
        rows = ChartAxis(label = { "" })
        waitForIdle()
        assertTrue(!plot().shows(ink), "a name is written as its axis says")
    }

    /** In a language read from the right the first column is at the right. */
    @Test
    fun the_first_column_is_at_the_right_in_a_language_read_from_the_right() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Bare() }
            }
        }
        assertClose(first, plot()[130, 138], "Monday at fifteen, at the left")
        assertClose(shade(0f), plot()[670, 138], "and at nine, at the right")
        assertClose(first, plot()[670, 422], "Tuesday at nine under it")
    }

    /** The cells come in by growing clearer: nothing of them in the first frame, and whole once the chart is in. */
    @Test
    fun the_cells_come_in_by_growing_clearer() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent { ColorPage(motion = PantrixMotion(), colors = TOLD_APART) { Bare(labels = ChartDataLabels()) } }
        // A corner of the cell of a hundred, clear of what is written in the cell's middle.
        advanceTimeByFrame()
        assertClose(COLOR_PAGE, plot()[580, 40], "nothing in the first frame")
        advanceTimeBy(COMING_IN / 10)
        val part = plot()[580, 40]
        assertTrue(!part.isCloseTo(COLOR_PAGE) && !part.isCloseTo(first), "partway in: $part")
        assertTrue(!plot().shows(inkOn(first.compositeOver(TOLD_APART.surface))), "and nothing written yet")
        advanceTimeBy(COMING_IN)
        assertClose(first, plot()[580, 40], "whole once the chart is in")
        assertTrue(plot().shows(inkOn(first.compositeOver(TOLD_APART.surface))), "with its values written")
    }

    /**
     * The scale is a bar from the shade of the least to the shade of the most: one run of colour, or with steps
     * so many blocks, the most where lines end, or at the top where the scale stands beside the cells.
     */
    @Test
    fun the_scale_is_a_bar_of_its_shades() = runComposeUiTest {
        var scale by mutableStateOf(ChartColorScale(steps = 5))
        var legend by mutableStateOf(ChartLegend())
        var modifier by mutableStateOf(Modifier.height(180.dp))
        var style by mutableStateOf<ChartStyle?>(null)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Grid(
                    modifier = modifier,
                    width = 200.dp,
                    xAxis = null,
                    yAxis = null,
                    scale = scale,
                    legend = legend,
                    style = style
                )
            }
        }

        fun bar(): PixelMap = drawnAs(HEATMAP_LEGEND)
        // A bar of a hundred and twenty dp in five blocks, two dp apart: each ninety pixels long, and the next
        // ninety-eight on. The last of them is the full colour, and tells where the others are.
        val last = assertNotNull(bar().boundsOf(first), "the block of the most")
        assertTrue(last.width in 88..91 && last.height == 64, "a fifth of the bar, as tall as a sample: $last")
        (0..4).forEach { step ->
            val x = last.left + 45 - (4 - step) * 98
            assertClose(shade(step / 4f), bar()[x, 32], "the block $step, from where lines start")
        }
        assertClose(COLOR_PAGE, bar()[last.left - 4, 32], "a gap between two blocks")
        legend = ChartLegend(position = ChartLegendPosition.End)
        waitForIdle()
        val top = assertNotNull(bar().boundsOf(first), "the block of the most, upright")
        assertTrue(top.height in 88..91 && top.width == 64, "at the top: $top")
        (0..4).forEach { step ->
            val y = top.top + 45 + (4 - step) * 98
            assertClose(shade(step / 4f), bar()[top.left + 32, y], "the block $step, from the foot")
        }
        // The two values are written over the bar and under it, each with its middle over the bar's.
        val underTheBar = bar().let { IntRect(0, top.top + 480, it.width, it.height) }
        val least = assertNotNull(bar().boundsOf(TOLD_APART.textSecondary, within = underTheBar), "the least, under it")
        assertTrue(abs((least.left + least.right) / 2 - (top.left + 32)) <= 6, "its middle under the bar's: $least")
        // A chart lower than the bar and its two values, by its style: the bar is as long as they leave it, and
        // both are written.
        modifier = Modifier
        style = ChartStyle(height = 100.dp)
        waitForIdle()
        val low = assertNotNull(bar().boundsOf(first), "the block of the most, in a low chart")
        assertTrue(low.height in 30..60 && bar().height == 400, "a shorter bar, in the chart's height: $low")
        val foot = bar().let { IntRect(0, it.height - 80, it.width, it.height) }
        assertNotNull(bar().boundsOf(TOLD_APART.textSecondary, within = foot), "the least still written under it")
        modifier = Modifier.height(180.dp)
        style = null
        scale = ChartColorScale()
        legend = ChartLegend()
        waitForIdle()
        // One run of colour, a hundred and twenty dp long: the full colour at its very end, and no block of it.
        val end = assertNotNull(bar().boundsOf(first), "the end of the run")
        assertTrue(end.width in 1..24, "a run, and no block: $end")
        assertClose(shade(0.5f), bar()[end.right - 240, 32], "halfway along")
        assertClose(shade(0f), bar()[end.right - 478, 32], "and its start")
        assertClose(COLOR_PAGE, bar()[end.right - 484, 32], "where the bar begins")
    }

    /**
     * The tooltip's sample of a cell is a patch of its shade, as tall as it is wide, and no run of a line: a cell is
     * no line.
     */
    @Test
    fun the_tooltip_s_sample_of_a_cell_is_a_patch() = runComposeUiTest {
        val state = ChartState().also { it.selection = ChartSelection(2) }
        setContent {
            ColorPage(colors = TOLD_APART) {
                Grid(modifier = Modifier.height(140.dp), width = 200.dp, legend = null, state = state)
            }
        }
        val patch = assertNotNull(drawnAs(HEATMAP_TOOLTIP).boundsOf(first), "the sample")
        assertTrue(abs(patch.width - patch.height) <= 1 && patch.height > 20, "a square: $patch")
    }

    /** The tests' heatmap with nothing written about it and no scale, 200dp by 140dp. */
    @Composable
    private fun Bare(
        width: Dp = 200.dp,
        xAxis: ChartAxis? = null,
        yAxis: ChartAxis? = null,
        scale: ChartColorScale = ChartColorScale(),
        labels: ChartDataLabels? = null,
        state: ChartState = ChartState(),
        style: ChartStyle? = null
    ) {
        Grid(
            modifier = Modifier.height(140.dp),
            width = width,
            xAxis = xAxis,
            yAxis = yAxis,
            scale = scale,
            labels = labels,
            legend = null,
            tooltip = null,
            state = state,
            style = style
        )
    }

    private fun ComposeUiTest.plot(): PixelMap = drawnAs(HEATMAP_PLOT)

    private companion object {
        /** Long enough for a chart to have come in. */
        const val COMING_IN = 1000L
    }
}
