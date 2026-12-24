package com.pantrixui.android.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.platform.testTag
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
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.common.ChartColorScale
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A heatmap: what a screen reader is told of it and of its cells, what its tooltip writes, which cell a pointer, a
 * finger and the keys point at, where its scale stands, and how large it is.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class HeatmapTest {
    /**
     * To a screen reader the cells together are a picture with the chart's description, and each cell that is
     * filled says its column, its row and its value, row after row. Each cell's box lies on its cell.
     */
    @Test
    fun a_screen_reader_is_told_the_chart_and_then_each_cell() = runComposeUiTest {
        var description by mutableStateOf<String?>("Visits")
        setContent { TestTheme { Grid(description = description) } }
        assertEquals("Visits", saidOf(HEATMAP_PLOT))
        assertEquals(Role.Image, onNodeWithTag(HEATMAP_PLOT).fetchSemanticsNode().config[SemanticsProperties.Role])
        val said = (1..5).map { saidOf(cell(it)) }
        assertEquals(listOf("9, Mon: 0", "12, Mon: 50", "15, Mon: 100", "9, Tue: 100", "15, Tue: 20"), said)
        onNodeWithTag(cell(6)).assertDoesNotExist()
        val boxes = (1..5).map { boundsOf(cell(it)) }
        assertTrue(boxes[0].right < boxes[1].left && boxes[1].right < boxes[2].left, "a row from where lines start")
        assertTrue(boxes[3].top > boxes[0].bottom && boxes[3].left == boxes[0].left, "the next row under it")
        assertEquals(boxes[2].left, boxes[4].left, "past the cell that nothing fills")
        description = null
        waitForIdle()
        assertEquals("Chart: Mon, Tue", saidOf(HEATMAP_PLOT))
    }

    /**
     * A heatmap with no value at any cell says so: in the middle of its cells, in the colour of its words, and to a
     * screen reader after its description. One with a value says nothing of the kind.
     */
    @Test
    fun a_heatmap_with_no_value_says_so() = runComposeUiTest {
        var data by mutableStateOf(SLOTS.map { it.copy(count = null) })
        setContent { ColorPage(colors = TOLD_APART) { Grid(data = data, description = "Visits") } }
        assertEquals("Visits. No data", saidOf(HEATMAP_PLOT))
        val drawn = drawnAs(HEATMAP_PLOT)
        // The names of the rows and the columns stand at the edges: in the middle are the words alone.
        val middle = IntRect(drawn.width / 2 - 80, drawn.height / 2 - 20, drawn.width / 2 + 80, drawn.height / 2 + 20)
        val words = assertNotNull(drawn.boundsOf(TOLD_APART.textSecondary, within = middle), "no words in the middle")
        assertTrue(abs(words.center.x - drawn.width / 2) <= 4 && abs(words.center.y - drawn.height / 2) <= 4, "$words")
        data = SLOTS
        waitForIdle()
        assertEquals("Visits", saidOf(HEATMAP_PLOT))
    }

    /**
     * The tooltip's heading is the column of the cell that is pointed at, and under it the cell's row and its
     * value, written as the tooltip says; a datum that fills no cell has none.
     */
    @Test
    fun the_tooltip_tells_the_cell_that_is_pointed_at() = runComposeUiTest {
        val state = ChartState()
        var tooltip by mutableStateOf<ChartTooltip?>(ChartTooltip())
        setContent { TestTheme { Grid(tooltip = tooltip, state = state) } }
        onNodeWithTag(HEATMAP_TOOLTIP).assertDoesNotExist()
        state.selection = ChartSelection(1)
        waitForIdle()
        assertEquals(listOf("12", "Mon", "50"), textsUnder(HEATMAP_TOOLTIP))
        tooltip = ChartTooltip(format = { "${it.toInt()} came" })
        waitForIdle()
        assertEquals(listOf("12", "Mon", "50 came"), textsUnder(HEATMAP_TOOLTIP))
        listOf<Any>(4, 6, 1.5, "Mon").forEach { nowhere ->
            state.selection = ChartSelection(nowhere)
            waitForIdle()
            onNodeWithTag(HEATMAP_TOOLTIP).assertDoesNotExist()
        }
        state.selection = ChartSelection(5)
        tooltip = null
        waitForIdle()
        onNodeWithTag(HEATMAP_TOOLTIP).assertDoesNotExist()
    }

    /** The tooltip stands over its cell, a gap above it, and under it where the chart has no room above. */
    @Test
    fun the_tooltip_stands_over_its_cell_or_under_it() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Grid(xAxis = null, yAxis = null, legend = null, state = state) } }
        state.selection = ChartSelection(5)
        waitForIdle()
        val low = boundsOf(cell(5))
        val over = boundsOf(HEATMAP_TOOLTIP)
        assertEquals(low.top - TOOLTIP_GAP, over.bottom, "a gap over the cell")
        assertTrue(((over.left + over.right) / 2 - (low.left + low.right) / 2).value in -1f..1f, "its middle over it")
        state.selection = ChartSelection(0)
        waitForIdle()
        val high = boundsOf(cell(1))
        val under = boundsOf(HEATMAP_TOOLTIP)
        assertEquals(high.bottom + TOOLTIP_GAP, under.top, "under a cell at the top")
        assertTrue(((under.left + under.right) / 2 - (high.left + high.right) / 2).value in -1f..1f, "its middle there")
    }

    /** The first touch of a chart points at the cell it is on, the first of the data's as any other's. */
    @Test
    fun a_first_touch_points_at_the_first_datum_s_cell() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        setContent { TestTheme { Grid(state = state, onSelect = { pressed += it }) } }
        plot().performTouchInput { click(over(1)) }
        waitForIdle()
        assertEquals(ChartSelection(0), state.selection)
        assertEquals(listOf(0), pressed.map { it.x })
        plot().performTouchInput { click(over(1)) }
        waitForIdle()
        assertNull(state.selection, "and a second lets go of it")
    }

    /** A mouse points at the cell it is over, at none over a cell that nothing fills, and lets go as it leaves. */
    @Test
    fun a_mouse_points_at_the_cell_it_is_over() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Grid(state = state) } }
        listOf(1 to 0, 3 to 2, 4 to 3, 5 to 5).forEach { (number, datum) ->
            plot().performMouseInput { moveTo(over(number)) }
            waitForIdle()
            assertEquals(ChartSelection(datum), state.selection, "over the cell $number")
        }
        // Tuesday at twelve: under Monday's, beside Tuesday at nine.
        plot().performMouseInput { moveTo(Offset(over(2).x, over(4).y)) }
        waitForIdle()
        assertNull(state.selection, "a cell that nothing fills")
        plot().performMouseInput { moveTo(over(2)) }
        waitForIdle()
        plot().performMouseInput { exit() }
        waitForIdle()
        assertNull(state.selection)
    }

    /**
     * A press hands the cell over and reports it by the datum's number; a finger on the cell it points at lets go
     * of it, and a screen reader presses a cell by its box.
     */
    @Test
    fun a_press_hands_the_cell_over_and_reports_it() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                Grid(state = state, onSelect = { pressed += it })
            }
        }
        plot().performTouchInput { click(over(2)) }
        waitForIdle()
        assertEquals(ChartSelection(1), state.selection)
        val told = pressed.map { listOf(it.series, it.name, it.x, it.label, it.value, it.text) }
        assertEquals(listOf(listOf<Any>("", "Mon", 1, "12", 50.0, "50")), told)
        assertEquals(listOf(PantrixUiEvent("Heatmap", "select", HEATMAP, null, mapOf("cell" to "2"))), analytics.events)
        plot().performTouchInput { click(over(2)) }
        waitForIdle()
        assertNull(state.selection, "a finger on the cell it points at lets go of it")
        assertEquals(1, pressed.size)
        // The first of the data is a datum as any: nought is its place, and no sign of none.
        plot().performTouchInput { click(over(1)) }
        waitForIdle()
        assertEquals(ChartSelection(0), state.selection)
        assertEquals(mapOf("cell" to "1"), analytics.events.last().props)
        onNodeWithTag(cell(5)).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        assertEquals(ChartSelection(5), state.selection)
        assertEquals(listOf(1, 0, 5), pressed.map { it.x })
        assertEquals(mapOf("cell" to "6"), analytics.events.last().props)
    }

    /**
     * The arrows go from cell to cell, past a cell that nothing fills, and stay at the chart's sides; Home and End
     * go to the first cell and the last, Escape lets go, and Enter presses.
     */
    @Test
    fun the_arrows_go_from_cell_to_cell() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        val heard = mutableListOf<Key>()
        val let = mutableListOf<Key>()
        setKeyboardContent {
            TestTheme {
                val hears = Modifier.onKeyEvent { event ->
                    if (event.type == KeyEventType.KeyDown) heard += event.key else let += event.key
                    false
                }
                Box(hears) {
                    Grid(state = state, onSelect = { pressed += it })
                }
            }
        }
        plot().requestFocus()
        val keys = listOf(
            Key.DirectionRight to 0,
            Key.DirectionRight to 1,
            Key.DirectionRight to 2,
            Key.DirectionRight to 2,
            Key.DirectionDown to 5,
            Key.DirectionLeft to 3,
            Key.DirectionUp to 0,
            Key.DirectionUp to 0,
            Key.MoveEnd to 5,
            Key.MoveHome to 0
        )
        keys.forEachIndexed { step, (key, datum) ->
            press(key)
            assertEquals(ChartSelection(datum), state.selection, "after the key $step, $key")
        }
        press(Key.Enter)
        assertEquals(listOf(0), pressed.map { it.x })
        press(Key.Escape)
        assertNull(state.selection)
        assertEquals(emptyList(), heard, "every key so far was the chart's")
        assertTrue(Key.DirectionRight in let && Key.Escape in let, "as it went down, and not as it was let go: $let")
        listOf(Key.Escape, Key.Enter, Key.PageDown).forEach { press(it) }
        assertEquals(listOf(Key.Escape, Key.Enter, Key.PageDown), heard, "with nothing pointed at, and no key of its")
        press(Key.DirectionLeft)
        assertEquals(ChartSelection(5), state.selection, "backwards from none, the last")
    }

    /**
     * What the keys went to goes with the focus, and what a pointer is over or a finger pressed stays; what a
     * pointer left is let go of only while it is this chart's own.
     */
    @Test
    fun a_cell_is_the_keys_or_the_pointer_s_by_which_pointed_last() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent {
            TestTheme {
                Column {
                    Grid(state = state)
                    Box(Modifier.size(20.dp).testTag(ELSEWHERE).focusable())
                }
            }
        }
        plot().requestFocus()
        plot().performMouseInput { moveTo(over(3)) }
        waitForIdle()
        press(Key.DirectionLeft)
        plot().performMouseInput { exit() }
        waitForIdle()
        assertEquals(ChartSelection(1), state.selection, "the keys' cell stays when a pointer leaves")
        onNodeWithTag(ELSEWHERE).requestFocus()
        waitForIdle()
        assertNull(state.selection, "and goes with the focus")
        plot().requestFocus()
        plot().performMouseInput { moveTo(over(3)) }
        waitForIdle()
        onNodeWithTag(ELSEWHERE).requestFocus()
        waitForIdle()
        assertEquals(ChartSelection(2), state.selection, "the mouse's cell stays when the focus leaves")
        plot().requestFocus()
        plot().performTouchInput { click(over(4)) }
        waitForIdle()
        onNodeWithTag(ELSEWHERE).requestFocus()
        waitForIdle()
        assertEquals(ChartSelection(3), state.selection, "and so does the cell a finger pressed")
        // Another chart with the same state points elsewhere: what this chart's pointer leaves is no longer its own.
        plot().performMouseInput { moveTo(over(1)) }
        waitForIdle()
        state.selection = ChartSelection(5)
        plot().performMouseInput { exit() }
        waitForIdle()
        assertEquals(ChartSelection(5), state.selection)
    }

    /** In a language read from the right the columns run from the right, and an arrow goes the way it points. */
    @Test
    fun the_columns_run_from_the_right_in_a_language_read_from_the_right() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent {
            TestTheme(locale = PantrixLocale.Arabic) { Grid(state = state) }
        }
        val boxes = (1..3).map { boundsOf(cell(it)) }
        assertTrue(boxes[0].left > boxes[1].right && boxes[1].left > boxes[2].right, "the first column at the right")
        assertTrue(boxes[0].right < boundsOf(HEATMAP_PLOT).right, "and the rows' names past it")
        plot().requestFocus()
        state.selection = ChartSelection(1)
        waitForIdle()
        press(Key.DirectionRight)
        assertEquals(ChartSelection(0), state.selection, "to the right is the column before")
        press(Key.DirectionRight)
        assertEquals(ChartSelection(0), state.selection)
    }

    /**
     * The scale of shades stands where the legend says, with the least and the most of the values at its ends, or
     * of the scale where it names them; a chart with no legend, and one with nothing to show, has none.
     */
    @Test
    fun the_scale_stands_where_the_legend_says() = runComposeUiTest {
        var legend by mutableStateOf<ChartLegend?>(ChartLegend())
        var scale by mutableStateOf(ChartColorScale())
        var data by mutableStateOf(SLOTS)
        setContent { TestTheme { Grid(data = data, scale = scale, legend = legend) } }
        val plot = boundsOf(HEATMAP_PLOT)
        assertEquals(listOf(TILES_WIDTH, 220.dp), listOf(plot.right - plot.left, plot.bottom - plot.top))
        assertTrue(boundsOf(HEATMAP_LEGEND).top >= plot.bottom + 8.dp, "under the cells, a gap from them")
        assertEquals(listOf("0", "100"), textsUnder(HEATMAP_LEGEND))
        legend = ChartLegend(position = ChartLegendPosition.End)
        scale = ChartColorScale(min = 10.0, max = 200.0)
        waitForIdle()
        assertTrue(boundsOf(HEATMAP_LEGEND).left >= boundsOf(HEATMAP_PLOT).right + 8.dp, "beside the cells")
        assertEquals(listOf("200", "10"), textsUnder(HEATMAP_LEGEND), "the most at the top")
        legend = ChartLegend(position = ChartLegendPosition.Top)
        waitForIdle()
        assertTrue(boundsOf(HEATMAP_LEGEND).bottom <= boundsOf(HEATMAP_PLOT).top - 8.dp, "over the cells")
        data = SLOTS.map { it.copy(count = null) }
        waitForIdle()
        onNodeWithTag(HEATMAP_LEGEND).assertDoesNotExist()
        data = SLOTS
        legend = null
        waitForIdle()
        onNodeWithTag(HEATMAP_LEGEND).assertDoesNotExist()
    }

    /**
     * The cells fill the chart where nothing is written about them, and leave the names their room where they
     * are; the chart is as tall as its style says, or as its modifier does.
     */
    @Test
    fun the_cells_fill_what_the_names_leave() = runComposeUiTest {
        var names by mutableStateOf<ChartAxis?>(null)
        var modifier by mutableStateOf<Modifier>(Modifier)
        var style by mutableStateOf<ChartStyle?>(null)
        setContent {
            TestTheme { Grid(modifier = modifier, xAxis = names, yAxis = names, legend = null, style = style) }
        }
        val plot = boundsOf(HEATMAP_PLOT)
        val (first, last) = boundsOf(cell(1)) to boundsOf(cell(5))
        assertEquals(listOf(plot.left, plot.top), listOf(first.left, first.top))
        assertEquals(listOf(plot.right, plot.bottom), listOf(last.right, last.bottom))
        // Two columns are a gap of two apart: three in four hundred are a hundred and thirty-two each, to the pixel.
        assertEquals(2.dp, boundsOf(cell(2)).left - first.right)
        assertEquals(listOf(132.dp, 109.dp), listOf(first.right - first.left, first.bottom - first.top))
        names = ChartAxis()
        waitForIdle()
        assertTrue(boundsOf(cell(1)).left > plot.left + 8.dp, "the rows' names where lines start")
        assertTrue(boundsOf(cell(5)).bottom < plot.bottom - 8.dp, "the columns' under the cells")
        assertEquals(plot.right, boundsOf(cell(5)).right)
        style = ChartStyle(height = 150.dp)
        waitForIdle()
        assertEquals(150.dp, boundsOf(HEATMAP_PLOT).let { it.bottom - it.top })
        modifier = Modifier.height(260.dp)
        waitForIdle()
        assertEquals(260.dp, boundsOf(HEATMAP).let { it.bottom - it.top })
    }

    /** A chart of more than two hundred cells has no box on each: it is told by its description alone. */
    @Test
    fun a_chart_of_very_many_cells_is_told_by_its_description_alone() = runComposeUiTest {
        var rows by mutableStateOf(10)
        setContent {
            TestTheme {
                Column { Grid(data = List(rows * 20) { Slot("${it / 20}", "${it % 20}", it) }, description = "Many") }
            }
        }
        assertEquals("19, 9: 199", saidOf(cell(200)), "two hundred have theirs")
        rows = 11
        waitForIdle()
        onNodeWithTag(cell(1)).assertDoesNotExist()
        assertEquals("Many", saidOf(HEATMAP_PLOT))
    }

    /** A scale is refused that has fewer shades than none, ends the wrong way round, or ends at no number. */
    @Test
    fun a_scale_that_makes_no_sense_is_refused() {
        val refusals = listOf(
            "A scale has no fewer shades than none: -1" to { ChartColorScale(steps = -1) },
            // With halves: a browser writes a whole Double with no fraction, and the others with one.
            "A scale goes from its least up to its most: 5.5 to 5.5" to { ChartColorScale(min = 5.5, max = 5.5) },
            "A scale goes from its least up to its most: 9.5 to 1.5" to { ChartColorScale(min = 9.5, max = 1.5) },
            "A scale ends at a number: NaN to null" to { ChartColorScale(min = Double.NaN) },
            "A scale ends at a number: null to Infinity" to { ChartColorScale(max = Double.POSITIVE_INFINITY) }
        )
        refusals.forEach { (message, scale) ->
            assertEquals(message, assertFailsWith<IllegalArgumentException> { scale() }.message)
        }
        val one = ChartColorScale(min = 0.0, max = 10.0, steps = 5)
        assertEquals(one, ChartColorScale(min = 0.0, max = 10.0, steps = 5))
        assertEquals(one.hashCode(), ChartColorScale(min = 0.0, max = 10.0, steps = 5).hashCode())
        val others = listOf(ChartColorScale(1.0, 10.0, 5), ChartColorScale(0.0, 11.0, 5), ChartColorScale(0.0, 10.0, 4))
        others.forEach { other -> assertTrue(one != other, "$other is another scale") }
        assertTrue(one != ChartColorScale(0.0, 10.0, 5, TOLD_APART.primary.color), "and so is one of another colour")
    }

    private fun ComposeUiTest.plot(): SemanticsNodeInteraction = onNodeWithTag(HEATMAP_PLOT)

    private fun ComposeUiTest.over(number: Int): Offset = middleOf(cell(number), within = HEATMAP_PLOT)

    private fun ComposeUiTest.press(key: Key) {
        plot().performKeyInput { pressKey(key) }
        waitForIdle()
    }

    private companion object {
        const val ELSEWHERE = "elsewhere"

        /** How far the tooltip stands from its cell, where the theme is a phone's. */
        val TOOLTIP_GAP = 16.dp

        fun cell(number: Int): String = "$HEATMAP.Cell_$number"
    }
}
