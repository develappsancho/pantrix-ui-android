package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.inkOn
import com.pantrixui.android.components.chart.treemap.TreemapItem
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A treemap in pixels: its tiles in their colours, as large as their values, the gaps and the corners between
 * them, a group's tiles under its name, what is written in the tiles, and the tile that is pointed at.
 *
 * The chart is 200dp by 140dp at four pixels to a dp. Its two boxes are three quarters and a quarter of it: the
 * big one from the left to 600, the small one from there to 800, each four pixels in from its sides.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TreemapColorsTest {
    private val first = TOLD_APART.chart[0]
    private val second = TOLD_APART.chart[1]

    /**
     * Each of the items the treemap was given has the chart colour of its place among them, and is as much of the
     * chart as its value is of them all. Two tiles are a gap apart, and their corners are round.
     */
    @Test
    fun a_tile_is_as_large_as_its_value_in_its_colour() = runComposeUiTest {
        var items by mutableStateOf(TWO_BOXES)
        setContent { ColorPage(colors = TOLD_APART) { Bare(items = items) } }
        val drawn = plot()
        assertEquals(800 to 560, drawn.width to drawn.height)
        assertEquals(IntRect(4, 4, 596, 556), drawn.boundsOf(first), "three quarters, half a gap in from each side")
        assertEquals(IntRect(604, 4, 796, 556), drawn.boundsOf(second), "and the rest")
        assertClose(COLOR_PAGE, drawn[600, 280], "a gap between them")
        assertClose(COLOR_PAGE, drawn[5, 5], "a corner is round")
        assertClose(first, drawn[20, 20], "and the tile whole inside it")
        // The smaller one first among those given: it keeps its place's colour, and still lies after the larger.
        items = TWO_BOXES.reversed()
        waitForIdle()
        assertEquals(IntRect(4, 4, 596, 556), plot().boundsOf(second), "the larger first, in the second colour")
        assertEquals(IntRect(604, 4, 796, 556), plot().boundsOf(first))
        items = listOf(TreemapItem("big", "Big", 75, TOLD_APART.success.color), TreemapItem("small", "Small", 25))
        waitForIdle()
        assertEquals(IntRect(4, 4, 596, 556), plot().boundsOf(TOLD_APART.success.color), "a colour of its own")
        assertEquals(IntRect(604, 4, 796, 556), plot().boundsOf(second), "and the other its place's still")
    }

    /**
     * A group's tiles lie together in the group's colour, under its name where the block has room for it; a tile
     * of a group that names a colour has its own.
     */
    @Test
    fun a_group_s_tiles_lie_together_under_its_name() = runComposeUiTest {
        var items by mutableStateOf(GROUPED_BOXES)
        setContent { ColorPage(colors = TOLD_APART) { Bare(items = items, labels = null) } }
        val ink = TOLD_APART.textSecondary
        // The group is the second of the items given: its sixty of a hundred are the first 480 pixels, in the
        // second colour, and what was given first has the rest in the first.
        val group = assertNotNull(plot().boundsOf(second), "the group's two tiles")
        assertEquals(listOf(4, 476, 556), listOf(group.left, group.right, group.bottom))
        assertEquals(IntRect(484, 4, 796, 556), plot().boundsOf(first), "the tile by itself, with no name over it")
        val name = assertNotNull(plot().boundsOf(ink, within = IntRect(0, 0, 480, group.top)), "the group's name")
        assertTrue(name.left in 4..16 && group.top - name.bottom in 4..40, "over its tiles, where lines start: $name")
        // Its larger tile has two thirds of what the name leaves, and the smaller the rest under it.
        val between = group.top + (group.bottom - group.top) * 2 / 3
        assertClose(COLOR_PAGE, plot()[240, between], "a gap between its two tiles")
        assertClose(second, plot()[240, between - 12], "the larger over it")
        assertClose(second, plot()[240, between + 12], "and the smaller under it")
        assertTrue(!plot().shows(inkOn(second.compositeOver(TOLD_APART.surface))), "nothing written in them")
        val own = listOf(TreemapItem("pear", "Pear", 20), TreemapItem("apple", "Apple", 40, TOLD_APART.success.color))
        items = listOf(GROUPED_BOXES[0], TreemapItem("fruit", "Fruit", children = own))
        waitForIdle()
        assertClose(TOLD_APART.success.color, plot()[240, between - 12], "a tile with a colour of its own")
        assertClose(second, plot()[240, between + 12], "over one in its group's")
        // A group that names a colour gives it to its tiles.
        items = listOf(GROUPED_BOXES[0], TreemapItem("fruit", "Fruit", color = TOLD_APART.danger.color, children = own))
        waitForIdle()
        assertClose(TOLD_APART.danger.color, plot()[240, between + 12], "the group's own colour")
        assertClose(TOLD_APART.success.color, plot()[240, between - 12], "and the tile's own still")
    }

    /**
     * A group whose block is too low for its name over rows of tiles has its tiles alone: one of twenty dp, where
     * three lines of the chart's writing are more than thirty in any typeface.
     */
    @Test
    fun a_block_too_low_for_a_name_has_none() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Bare(items = GROUPED_BOXES, tall = 20.dp, labels = null) } }
        assertTrue(!plot().shows(TOLD_APART.textSecondary), "no name")
        assertEquals(4, assertNotNull(plot().boundsOf(second)).top, "and the tiles from the block's top")
    }

    /**
     * A tile has its name and under it its value written in it, in the one of black and white that reads better
     * on its colour, at its top where lines start; a tile too small for its name has neither.
     */
    @Test
    fun a_tile_has_its_name_and_its_value_written_in_it() = runComposeUiTest {
        var labels by mutableStateOf<ChartDataLabels?>(ChartDataLabels())
        var width by mutableStateOf(200.dp)
        var tall by mutableStateOf(140.dp)
        setContent { ColorPage(colors = TOLD_APART) { Bare(width = width, tall = tall, labels = labels) } }
        val ink = inkOn(first.compositeOver(TOLD_APART.surface))
        val other = inkOn(second.compositeOver(TOLD_APART.surface))
        assertTrue(ink != other, "the tests' two colours are written on in different ink")

        fun written(): IntRect? = plot().let { it.boundsOf(ink, within = IntRect(4, 4, 596, it.height - 4)) }
        val both = assertNotNull(written(), "the big tile's name and value")
        // Six dp in from the tile's side and its top, and two lines of writing tall.
        assertTrue(both.left in 28..40 && both.top in 28..52, "at its top, where lines start: $both")
        assertTrue(both.height in 80..128, "two lines: $both")
        assertNotNull(plot().boundsOf(other, within = IntRect(604, 4, 796, 556)), "the small tile's, in its own ink")
        labels = ChartDataLabels(format = { "" })
        waitForIdle()
        val name = assertNotNull(written(), "the name alone")
        assertTrue(name.height in 24..60 && name.top == both.top, "one line: $name")
        // A chart too low for two lines has the name alone, and one too low for one has nothing.
        labels = ChartDataLabels()
        tall = 28.dp
        waitForIdle()
        assertTrue(assertNotNull(written(), "the name, in a low tile").height in 24..60, "one line")
        tall = 14.dp
        waitForIdle()
        assertNull(plot().boundsOf(ink), "no room for a line")
        // A tile too narrow for its name has neither its name nor its value.
        tall = 140.dp
        width = 20.dp
        waitForIdle()
        assertTrue(!plot().shows(ink) && !plot().shows(other), "no room across")
        width = 200.dp
        labels = null
        waitForIdle()
        assertTrue(!plot().shows(ink) && !plot().shows(other), "and a chart with no labels writes none")
    }

    /** The tile that is pointed at has a ring inside it, in the ink that reads on its colour, and no other has. */
    @Test
    fun the_tile_that_is_pointed_at_is_ringed() = runComposeUiTest {
        val state = ChartState()
        setContent { ColorPage(colors = TOLD_APART) { Bare(labels = null, state = state) } }
        val ink = inkOn(second.compositeOver(TOLD_APART.surface))
        assertTrue(!plot().shows(ink), "no ring with nothing pointed at")
        state.selection = ChartSelection("small")
        waitForIdle()
        assertEquals(IntRect(604, 4, 796, 556), plot().boundsOf(ink), "inside the tile's edge")
        assertClose(ink, plot()[700, 5], "along its top")
        assertClose(ink, plot()[700, 11], "two dp wide")
        assertClose(second, plot()[700, 13], "and the tile as it was inside it")
        assertEquals(IntRect(4, 4, 596, 556), plot().boundsOf(first), "no ring in the other tile")
    }

    /** In a language read from the right the largest tile lies at the right. */
    @Test
    fun the_largest_tile_lies_at_the_right_in_a_language_read_from_the_right() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Bare(labels = null) }
            }
        }
        assertEquals(IntRect(204, 4, 796, 556), plot().boundsOf(first))
        assertEquals(IntRect(4, 4, 196, 556), plot().boundsOf(second))
    }

    /** With lines that start at the right, what is written in a tile begins at the tile's right. */
    @Test
    fun a_tile_s_writing_begins_where_lines_start() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides direction) { Bare() }
            }
        }
        val ink = inkOn(first.compositeOver(TOLD_APART.surface))
        val left = assertNotNull(plot().boundsOf(ink, within = IntRect(4, 4, 596, 556)), "written from the left")
        assertTrue(left.left - 4 in 24..36 && left.right < 300, "six dp in from the tile's left: $left")
        direction = LayoutDirection.Rtl
        waitForIdle()
        val right = assertNotNull(plot().boundsOf(ink, within = IntRect(204, 4, 796, 556)), "written from the right")
        assertTrue(796 - right.right in 24..36 && right.left > 500, "six dp in from the tile's right: $right")
        assertEquals(left.top, right.top, "at the same height")
    }

    /** A chart draws its tiles in its own colours where it is given some, in their order. */
    @Test
    fun a_chart_s_own_colours_are_its_tiles() = runComposeUiTest {
        val own = ChartColors(series = listOf(TOLD_APART.success.color, TOLD_APART.danger.color))
        setContent { ColorPage(colors = TOLD_APART) { Bare(labels = null, colors = own) } }
        assertEquals(IntRect(4, 4, 596, 556), plot().boundsOf(TOLD_APART.success.color))
        assertEquals(IntRect(604, 4, 796, 556), plot().boundsOf(TOLD_APART.danger.color))
    }

    /** The tiles come in by growing clearer: nothing of them in the first frame, and whole once the chart is in. */
    @Test
    fun the_tiles_come_in_by_growing_clearer() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent { ColorPage(motion = PantrixMotion(), colors = TOLD_APART) { Bare() } }
        advanceTimeByFrame()
        assertClose(COLOR_PAGE, plot()[300, 400], "nothing in the first frame")
        advanceTimeBy(COMING_IN / 10)
        val part = plot()[300, 400]
        assertTrue(!part.isCloseTo(COLOR_PAGE) && !part.isCloseTo(first), "partway in: $part")
        assertTrue(!plot().shows(inkOn(first.compositeOver(TOLD_APART.surface))), "and nothing written yet")
        advanceTimeBy(COMING_IN)
        assertClose(first, plot()[300, 400], "whole once the chart is in")
        assertTrue(plot().shows(inkOn(first.compositeOver(TOLD_APART.surface))), "with its names written")
    }

    /** The tests' treemap, 200dp by 140dp. */
    @Composable
    private fun Bare(
        items: List<TreemapItem> = TWO_BOXES,
        width: Dp = 200.dp,
        tall: Dp = 140.dp,
        labels: ChartDataLabels? = ChartDataLabels(),
        state: ChartState = ChartState(),
        style: ChartStyle? = null,
        colors: ChartColors? = null
    ) {
        Boxes(
            items = items,
            modifier = Modifier.height(tall),
            width = width,
            labels = labels,
            tooltip = null,
            state = state,
            style = style,
            colors = colors
        )
    }

    private fun ComposeUiTest.plot(): PixelMap = drawnAs(TREEMAP_PLOT)

    private companion object {
        /** Long enough for a chart to have come in. */
        const val COMING_IN = 1000L
    }
}
