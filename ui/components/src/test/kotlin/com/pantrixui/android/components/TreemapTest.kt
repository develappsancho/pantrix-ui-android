package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.treemap.TreemapItem
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A treemap: what a screen reader is told of it and of its tiles, what its tooltip writes, which tile a pointer, a
 * finger and the keys point at, and how its tiles lie.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TreemapTest {
    /**
     * To a screen reader the tiles together are a picture with the chart's description, and each tile says its
     * group, its name, its value and its share of the whole: the largest block first, and in it the largest tile.
     */
    @Test
    fun a_screen_reader_is_told_the_chart_and_then_each_tile() = runComposeUiTest {
        var description by mutableStateOf<String?>("Stock")
        setContent { TestTheme { Boxes(items = GROUPED_BOXES, description = description) } }
        assertEquals("Stock", saidOf(TREEMAP_PLOT))
        assertEquals(Role.Image, onNodeWithTag(TREEMAP_PLOT).fetchSemanticsNode().config[SemanticsProperties.Role])
        val said = (1..3).map { saidOf(tile(it)) }
        assertEquals(listOf("Fruit, Apple: 40 (40%)", "Fruit, Pear: 20 (20%)", "Nuts: 40 (40%)"), said)
        onNodeWithTag(tile(4)).assertDoesNotExist()
        description = null
        waitForIdle()
        assertEquals("Chart: Nuts, Fruit", saidOf(TREEMAP_PLOT), "by the names of what it was given, in their order")
    }

    /**
     * The blocks lie the largest first from where lines start, a group's tiles together under its name, and two
     * tiles a gap apart; the chart is as tall as its style says, or as its modifier does.
     */
    @Test
    fun the_tiles_lie_the_largest_first() = runComposeUiTest {
        var items by mutableStateOf(TWO_BOXES)
        var modifier by mutableStateOf<Modifier>(Modifier)
        var style by mutableStateOf<ChartStyle?>(null)
        setContent { TestTheme { Boxes(items = items, modifier = modifier, style = style) } }
        val plot = boundsOf(TREEMAP_PLOT)
        assertEquals(listOf(TILES_WIDTH, 220.dp), listOf(plot.right - plot.left, plot.bottom - plot.top))
        // Three quarters of four hundred and the rest, each half a gap of two in from its sides.
        val (big, small) = boundsOf(tile(1)) to boundsOf(tile(2))
        assertEquals(listOf(1.dp, 1.dp, 299.dp, 219.dp), listOf(big.left, big.top, big.right, big.bottom))
        assertEquals(listOf(301.dp, 1.dp, 399.dp, 219.dp), listOf(small.left, small.top, small.right, small.bottom))
        items = GROUPED_BOXES
        waitForIdle()
        val (apple, pear, nuts) = (1..3).map { boundsOf(tile(it)) }
        // The group has six tenths of the chart, two hundred and forty of its width, and its name a line of it.
        assertTrue(apple.top > plot.top + 10.dp && apple.left == plot.left + 1.dp, "the name over its tiles: $apple")
        assertEquals(listOf(159.dp, 219.dp), listOf(apple.right, apple.bottom), "two thirds of what the name leaves")
        assertEquals(listOf(161.dp, apple.top, 239.dp), listOf(pear.left, pear.top, pear.right), "the other by it")
        assertEquals(listOf(241.dp, 1.dp, 399.dp), listOf(nuts.left, nuts.top, nuts.right), "the block with no name")
        style = ChartStyle(height = 150.dp)
        waitForIdle()
        assertEquals(150.dp, boundsOf(TREEMAP_PLOT).let { it.bottom - it.top })
        modifier = Modifier.height(260.dp)
        waitForIdle()
        assertEquals(260.dp, boundsOf(TREEMAP).let { it.bottom - it.top })
    }

    /** In a language read from the right the largest tile lies at the right. */
    @Test
    fun the_largest_tile_lies_at_the_right_in_a_language_read_from_the_right() = runComposeUiTest {
        setContent { TestTheme(locale = PantrixLocale.Arabic) { Boxes() } }
        val (big, small) = boundsOf(tile(1)) to boundsOf(tile(2))
        assertEquals(listOf(101.dp, 399.dp), listOf(big.left, big.right))
        assertEquals(listOf(1.dp, 99.dp), listOf(small.left, small.right))
    }

    /**
     * The tooltip's heading is the group of the tile that is pointed at, where it lies in one, and under it the
     * tile's name and its value with its share of the whole, written as the tooltip says.
     */
    @Test
    fun the_tooltip_tells_the_tile_that_is_pointed_at() = runComposeUiTest {
        val state = ChartState()
        var tooltip by mutableStateOf<ChartTooltip?>(ChartTooltip())
        setContent { TestTheme { Boxes(items = GROUPED_BOXES, tooltip = tooltip, state = state) } }
        onNodeWithTag(TREEMAP_TOOLTIP).assertDoesNotExist()
        state.selection = ChartSelection("pear")
        waitForIdle()
        assertEquals(listOf("Fruit", "Pear", "20 (20%)"), textsUnder(TREEMAP_TOOLTIP))
        state.selection = ChartSelection("nuts")
        tooltip = ChartTooltip(format = { "${it.toInt()} kg" })
        waitForIdle()
        assertEquals(listOf("Nuts", "40 kg (40%)"), textsUnder(TREEMAP_TOOLTIP), "a tile by itself has no heading")
        listOf<Any>("fruit", "none", 1).forEach { nowhere ->
            state.selection = ChartSelection(nowhere)
            waitForIdle()
            onNodeWithTag(TREEMAP_TOOLTIP).assertDoesNotExist()
        }
        state.selection = ChartSelection("apple")
        tooltip = null
        waitForIdle()
        onNodeWithTag(TREEMAP_TOOLTIP).assertDoesNotExist()
    }

    /** A mouse points at the tile it is over, and lets go as it leaves the chart. */
    @Test
    fun a_mouse_points_at_the_tile_it_is_over() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Boxes(items = GROUPED_BOXES, state = state) } }
        listOf(1 to "apple", 2 to "pear", 3 to "nuts").forEach { (number, key) ->
            plot().performMouseInput { moveTo(over(number)) }
            waitForIdle()
            assertEquals(ChartSelection(key), state.selection, "over the tile $number")
        }
        // Over the group's name, which is no tile.
        plot().performMouseInput { moveTo(Offset(over(1).x, 4f)) }
        waitForIdle()
        assertNull(state.selection, "over a group's name")
        plot().performMouseInput { moveTo(over(3)) }
        waitForIdle()
        plot().performMouseInput { exit() }
        waitForIdle()
        assertNull(state.selection)
    }

    /**
     * A press hands the tile over and reports it by its key; a finger on the tile it points at lets go of it, and
     * a screen reader presses a tile by its box.
     */
    @Test
    fun a_press_hands_the_tile_over_and_reports_it() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                Boxes(items = GROUPED_BOXES, state = state, onSelect = { pressed += it })
            }
        }
        plot().performTouchInput { click(over(2)) }
        waitForIdle()
        assertEquals(ChartSelection("pear"), state.selection)
        val told = pressed.map { listOf(it.series, it.name, it.x, it.label, it.value, it.text) }
        assertEquals(listOf(listOf<Any>("pear", "Pear", "pear", "Pear", 20.0, "20 (20%)")), told)
        assertEquals(
            listOf(PantrixUiEvent("Treemap", "select", TREEMAP, null, mapOf("tile" to "pear"))),
            analytics.events
        )
        plot().performTouchInput { click(over(2)) }
        waitForIdle()
        assertNull(state.selection, "a finger on the tile it points at lets go of it")
        onNodeWithTag(tile(3)).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        assertEquals(ChartSelection("nuts"), state.selection)
        assertEquals(listOf("pear", "nuts"), pressed.map { it.series })
        assertEquals(mapOf("tile" to "nuts"), analytics.events.last().props)
    }

    /**
     * An arrow goes to the nearest tile the way it points and stays where there is none; Home and End go to the
     * largest tile and the last, Escape lets go, and Enter presses.
     */
    @Test
    fun an_arrow_goes_to_the_nearest_tile_the_way_it_points() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        val heard = mutableListOf<Key>()
        setKeyboardContent {
            TestTheme {
                val hears = Modifier.onKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) heard += event.key
                    false
                }
                Box(hears) {
                    // Tiles 280dp tall, in which the pear lies under the apple and the nuts beside them both.
                    val tall = ChartStyle(height = 280.dp)
                    Boxes(items = GROUPED_BOXES, state = state, onSelect = { pressed += it }, style = tall)
                }
            }
        }
        plot().requestFocus()
        val keys = listOf(
            Key.DirectionDown to "apple",
            Key.DirectionDown to "pear",
            Key.DirectionDown to "pear",
            Key.DirectionRight to "nuts",
            Key.DirectionRight to "nuts",
            Key.DirectionLeft to "apple",
            Key.MoveEnd to "nuts",
            Key.MoveHome to "apple"
        )
        keys.forEachIndexed { step, (key, tile) ->
            press(key)
            assertEquals(ChartSelection(tile), state.selection, "after the key $step, $key")
        }
        press(Key.Spacebar)
        assertEquals(listOf("apple"), pressed.map { it.series })
        press(Key.Escape)
        assertNull(state.selection)
        assertEquals(emptyList(), heard, "every key so far was the chart's")
        press(Key.Escape)
        assertEquals(listOf(Key.Escape), heard, "with nothing pointed at, Escape is not")
    }

    /** A chart of more than two hundred tiles has no box on each: it is told by its description alone. */
    @Test
    fun a_chart_of_very_many_tiles_is_told_by_its_description_alone() = runComposeUiTest {
        var count by mutableStateOf(200)
        setContent {
            TestTheme {
                Boxes(items = List(count) { TreemapItem("item$it", "Item $it", 300 - it) }, description = "Many")
            }
        }
        assertEquals("Item 199: 101 (0.3%)", saidOf(tile(200)), "two hundred have theirs")
        count = 201
        waitForIdle()
        onNodeWithTag(tile(1)).assertDoesNotExist()
        assertEquals("Many", saidOf(TREEMAP_PLOT))
    }

    /** Two tiles with one key are refused, and two items built from the same things are one item. */
    @Test
    fun two_tiles_with_one_key_are_refused() = runComposeUiTest {
        val twice = listOf(TreemapItem("x", "One", 1), TreemapItem("x", "Other", 2))
        val refused = assertFailsWith<IllegalArgumentException> { setContent { TestTheme { Boxes(items = twice) } } }
        assertEquals("Each tile of a treemap has a key of its own: [x]", refused.message)
        val one = TreemapItem("a", "A", 1, children = listOf(TreemapItem("b", "B", 2)))
        assertEquals(one, TreemapItem("a", "A", 1, children = listOf(TreemapItem("b", "B", 2))))
        assertEquals(one.hashCode(), TreemapItem("a", "A", 1, children = listOf(TreemapItem("b", "B", 2))).hashCode())
        val others = listOf(
            TreemapItem("c", "A", 1, children = listOf(TreemapItem("b", "B", 2))),
            TreemapItem("a", "A", 2, children = listOf(TreemapItem("b", "B", 2))),
            TreemapItem("a", "A", 1, children = listOf(TreemapItem("b", "B", 3))),
            TreemapItem("a", "A", 1, TOLD_APART.primary.color, listOf(TreemapItem("b", "B", 2)))
        )
        others.forEach { other -> assertTrue(one != other, "$other is another item") }
    }

    private fun ComposeUiTest.plot(): SemanticsNodeInteraction = onNodeWithTag(TREEMAP_PLOT)

    private fun ComposeUiTest.over(number: Int): Offset = middleOf(tile(number), within = TREEMAP_PLOT)

    private fun ComposeUiTest.press(key: Key) {
        plot().performKeyInput { pressKey(key) }
        waitForIdle()
    }

    private companion object {
        fun tile(number: Int): String = "$TREEMAP.Tile_$number"
    }
}
