package com.pantrixui.android.components

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.statustracker.PantrixStatusTracker
import com.pantrixui.android.components.chart.statustracker.StatusBlock
import com.pantrixui.android.components.chart.statustracker.blockAfter
import com.pantrixui.android.components.chart.statustracker.blockAt
import com.pantrixui.android.components.chart.statustracker.pointedBlock
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A status tracker: where its blocks stand, which block a pointer, a finger and the keys point at, what is written
 * under the row and said to a screen reader, and, in pixels, the blocks and the one that is pointed at.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class StatusTrackerTest {
    /** A point along the row is on the block whose share of the width it is in, counted from where lines start. */
    @Test
    fun a_point_is_on_the_block_whose_share_of_the_row_it_is_in() {
        assertEquals(listOf(0, 0, 1, 2, 3, 3), listOf(0f, 24f, 25f, 60f, 99f, 100f).map { blockAt(it, 100f, 4, false) })
        assertEquals(listOf(3, 3, 2, 1, 0, 0), listOf(0f, 24f, 26f, 60f, 99f, 100f).map { blockAt(it, 100f, 4, true) })
        assertEquals(listOf(0, 3), listOf(-20f, 140f).map { blockAt(it, 100f, 4, false) })
        assertEquals(listOf(null, null), listOf(blockAt(10f, 100f, 0, false), blockAt(10f, 0f, 4, false)))
        // A row of one block is all that block, and a row a pixel wide has its four blocks still.
        assertEquals(listOf(0, 0), listOf(10f, 90f).map { blockAt(it, 100f, 1, false) })
        assertEquals(listOf(0, 2, 3), listOf(0f, 0.5f, 1f).map { blockAt(it, 1f, 4, false) })
    }

    /** The arrows stop at the row's two ends, and from no block they go to the first, or back to the last. */
    @Test
    fun the_arrows_stop_at_the_row_s_ends() {
        assertEquals(listOf(1, 2, 3, 3), (0..3).map { blockAfter(it, 1, count = 4) })
        assertEquals(listOf(0, 0, 1, 2), (0..3).map { blockAfter(it, -1, count = 4) })
        assertEquals(listOf(0, 3), listOf(1, -1).map { blockAfter(-1, it, count = 4) })
        assertEquals(listOf(-1, -1), listOf(1, -1).map { blockAfter(-1, it, count = 0) })
    }

    /** A selection points at a block where its `x` is a place the row has. */
    @Test
    fun a_selection_points_at_a_block_the_row_has() {
        assertEquals(2, pointedBlock(ChartSelection(2), count = 4))
        assertEquals(0, pointedBlock(ChartSelection(0), count = 1))
        // A place is a whole number of whatever kind: a browser has one kind of number, and the others follow it.
        val whole = listOf(ChartSelection(2.0), ChartSelection(2L), ChartSelection(3f))
        assertEquals(listOf<Int?>(2, 2, 3), whole.map { pointedBlock(it, count = 4) })
        // One with a fraction is no place, nor is one past the row's ends, nor one too large to be a place at all.
        val none = listOf<Any>(4, -1, "2", 2.5, -0.5, Double.NaN, 4_294_967_298L).map { ChartSelection(it) } + null
        assertEquals(List(none.size) { null }, none.map { pointedBlock(it, count = 4) })
    }

    @Test
    fun blocks_with_the_same_name_and_colour_are_equal() {
        val block = StatusBlock("Monday: up", OWN_TEAL)
        assertEquals(block, block)
        assertEquals(block, StatusBlock("Monday: up", OWN_TEAL))
        assertEquals(block.hashCode(), StatusBlock("Monday: up", OWN_TEAL).hashCode())
        val others = listOf(
            StatusBlock("Tuesday: up", OWN_TEAL),
            StatusBlock("Monday: up", OWN_PINK),
            StatusBlock("Monday: up"),
            StatusBlock("Monday: up", OWN_TEAL, fraction = 0.5f)
        )
        others.forEach { other -> assertNotEquals(block, other) }
        assertEquals(others.size + 1, (others + block).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(block, "Monday: up")
        assertEquals("StatusBlock(name=Monday: up)", block.toString())
    }

    /** A block is filled from nought to one, and no other amount is one. */
    @Test
    fun a_block_is_filled_from_nought_to_one() {
        listOf(0f, 1f).forEach { StatusBlock("Monday", fraction = it) }
        listOf(-0.1f, 1.1f, Float.NaN).forEach { amount ->
            assertFailsWith<IllegalArgumentException> { StatusBlock("Monday", fraction = amount) }
        }
    }

    /**
     * A block that is not full is in its own colour from its foot up, as much of it as it says, and in the grid's over
     * that, with the corners of a whole one; an empty one is in the grid's alone. Another block pointed at, both parts
     * are fainter, and neither shows through the other.
     */
    @Test
    fun a_block_that_is_not_full_is_filled_from_its_foot() = runComposeUiTest {
        val state = ChartState()
        val amounts = mapOf(1 to 0.25f, 2 to 0f)
        val week = DAYS.mapIndexed { index, day -> StatusBlock(day.name, OWN_AMBER, fraction = amounts[index] ?: 1f) }
        setContent { ColorPage(colors = TOLD_APART) { Week(blocks = week, state = state, width = 175.dp) } }
        val drawn = blocks()
        val quarter = assertNotNull(drawn.boundsOf(OWN_AMBER, within = IntRect(100, 0, 200, 128)))
        assertEquals(listOf(104, 96, 196, 128), listOf(quarter.left, quarter.top, quarter.right, quarter.bottom))
        assertClose(TOLD_APART.divider, drawn[150, 40], "over what is filled")
        assertClose(COLOR_PAGE, drawn[105, 1], "its corner at the top")
        assertClose(COLOR_PAGE, drawn[105, 126], "and at the foot")
        assertClose(TOLD_APART.divider, drawn[250, 100], "an empty block")
        assertClose(OWN_AMBER, drawn[50, 2], "a whole one is its colour to the top")
        state.selection = ChartSelection(0)
        waitForIdle()
        val faint = blocks()
        assertClose(OWN_AMBER.copy(alpha = 0.45f).compositeOver(COLOR_PAGE), faint[150, 110], "filled, and faint")
        assertClose(TOLD_APART.divider.copy(alpha = 0.45f).compositeOver(COLOR_PAGE), faint[150, 40], "and over it")
    }

    /**
     * A line in the first of the chart's colours runs under the blocks that are highlighted, from the first one's left
     * to the last one's right, clear of them; a screen reader is told of each that it is selected. What the row has no
     * blocks for is left out, and the line's room is kept as the range changes.
     */
    @Test
    fun a_line_runs_under_the_blocks_that_are_highlighted() = runComposeUiTest {
        var marked by mutableStateOf<IntRange?>(1..3)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.width(175.dp)) {
                    PantrixStatusTracker(blocks = DAYS, highlighted = marked, caption = false, tagKey = "week")
                }
            }
        }
        val under = assertNotNull(line())
        // Its two ends are round: the pixel at each is half the page's.
        assertTrue(under.left in 104..105 && under.right in 395..396, "from the second block to the fourth: $under")
        assertEquals(listOf(140, 148), listOf(under.top, under.bottom), "two dp thick, three under the blocks")
        assertEquals(148, blocks().height, "and the row is as much taller")
        assertClose(OWN_TEAL, blocks()[50, 126], "the blocks are as tall as they were")
        val selected = DAYS.indices.filter {
            onNodeWithTag(block(it + 1)).fetchSemanticsNode().config.getOrNull(SemanticsProperties.Selected) == true
        }
        assertEquals(listOf(1, 2, 3), selected)
        assertEquals(32.dp, boundsOf(block(1)).let { it.bottom - it.top }, "a block's box is over the block alone")
        marked = -5..Int.MAX_VALUE
        waitForIdle()
        val whole = assertNotNull(line())
        assertTrue(whole.left in 4..5 && whole.right in 695..696, "no further than the row's blocks: $whole")
        marked = 9..12
        waitForIdle()
        assertNull(line(), "none past the row")
        assertEquals(148, blocks().height, "and its room is kept")
        marked = null
        waitForIdle()
        assertEquals(128, blocks().height, "a tracker with no range has no room for one")
    }

    /** In a language read from the right the line is under the same blocks, counted from the right. */
    @Test
    fun from_the_right_the_line_is_under_the_same_blocks() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Box(Modifier.width(175.dp)) {
                        PantrixStatusTracker(blocks = DAYS, highlighted = 0..1, caption = false, tagKey = "week")
                    }
                }
            }
        }
        val line = assertNotNull(line())
        assertTrue(line.left in 504..505 && line.right in 695..696, "under the two at the right: $line")
    }

    /**
     * To a screen reader the row is a picture with the tracker's description, and each block says its name, in the
     * blocks' order. The name written under the row is for the eye.
     */
    @Test
    fun a_screen_reader_is_told_the_row_and_then_each_block() = runComposeUiTest {
        var description by mutableStateOf<String?>("Uptime")
        val state = ChartState()
        setContent { TestTheme { Week(state = state, description = description) } }
        assertEquals("Uptime", saidOf(ROW))
        assertEquals(Role.Image, onNodeWithTag(ROW).fetchSemanticsNode().config[SemanticsProperties.Role])
        assertEquals(DAYS.map { it.name }, DAYS.indices.map { saidOf(block(it + 1)) })
        // The tracker is read as one group, and a block's box lies over the block: a seventh of the row, as tall.
        val group = onNodeWithTag(TRACKER).fetchSemanticsNode().config
        assertEquals(true, group.getOrNull(SemanticsProperties.IsTraversalGroup), "read as one group")
        val third = boundsOf(block(3))
        assertEquals(listOf(100.dp, 0.dp, 150.dp, 32.dp), listOf(third.left, third.top, third.right, third.bottom))
        state.selection = ChartSelection(2)
        waitForIdle()
        // The line is written, and a screen reader is given none of it: the block's own box says the name.
        assertEquals(listOf("Wed: slow"), textsUnder(TRACKER))
        assertTrue(onAllNodes(hasText("Wed: slow")).fetchSemanticsNodes().isEmpty(), "the line is not read")
        description = null
        waitForIdle()
        assertEquals("Chart", saidOf(ROW))
    }

    /** A row of more than two hundred blocks is told by its description alone. */
    @Test
    fun a_row_of_very_many_blocks_is_told_by_its_description() = runComposeUiTest {
        var count by mutableStateOf(200)
        setContent { TestTheme { Week(blocks = List(count) { StatusBlock("Step ${it + 1}") }) } }
        onNodeWithTag(block(200)).assertExists()
        count = 201
        waitForIdle()
        onNodeWithTag(block(1)).assertDoesNotExist()
        assertEquals(WIDE, boundsOf(ROW).right, "the row is as wide with no boxes in it")
    }

    /** As it comes, a tracker has the line under its row. */
    @Test
    fun a_tracker_as_it_comes_has_a_line_under_its_row() = runComposeUiTest {
        setContent { TestTheme { PantrixStatusTracker(blocks = DAYS, tagKey = "week") } }
        assertTrue(boundsOf(CAPTION).top > boundsOf(ROW).bottom, "the line under the row")
    }

    /**
     * The row is as wide as the tracker and as tall as the style says; the line under it keeps its room whether a
     * block is pointed at or not, and a tracker with no caption has no line.
     */
    @Test
    fun the_line_under_the_row_keeps_its_room() = runComposeUiTest {
        val state = ChartState()
        var caption by mutableStateOf(true)
        setContent { TestTheme { Week(caption = caption, state = state) } }
        val row = boundsOf(ROW)
        assertEquals(listOf(0.dp, 0.dp, WIDE, 32.dp), listOf(row.left, row.top, row.right, row.bottom))
        val empty = boundsOf(TRACKER)
        assertTrue(empty.bottom > row.bottom + 8.dp, "a gap and a line under the row: $empty")
        assertEquals(row.bottom + 8.dp, boundsOf(CAPTION).top, "the line stands a gap under the row")
        state.selection = ChartSelection(3)
        waitForIdle()
        assertEquals(empty, boundsOf(TRACKER), "the tracker is as tall with a block pointed at")
        assertEquals(listOf("Thu: down"), textsUnder(TRACKER))
        caption = false
        waitForIdle()
        assertEquals(row, boundsOf(TRACKER), "a tracker with no caption is its row")
        onNodeWithTag(CAPTION).assertDoesNotExist()
    }

    /** A mouse over a block points at it, and lets go of it as it leaves the row. */
    @Test
    fun a_mouse_over_a_block_points_at_it() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Week(state = state) } }
        row().performMouseInput { moveTo(over(2)) }
        waitForIdle()
        assertEquals(ChartSelection(2), state.selection)
        assertEquals(listOf("Wed: slow"), textsUnder(TRACKER))
        row().performMouseInput { moveTo(over(6)) }
        waitForIdle()
        assertEquals(ChartSelection(6), state.selection)
        row().performMouseInput { exit() }
        waitForIdle()
        assertNull(state.selection)
    }

    /** A finger points at a block by a touch, and a touch on the block it points at lets go of it. */
    @Test
    fun a_finger_points_at_a_block_by_a_touch_and_lets_go_by_another() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<Int>()
        setContent { TestTheme { Week(state = state, onSelect = { pressed += it }) } }
        row().performTouchInput { click(over(4)) }
        waitForIdle()
        assertEquals(ChartSelection(4), state.selection)
        row().performTouchInput { click(over(1)) }
        waitForIdle()
        assertEquals(ChartSelection(1), state.selection)
        row().performTouchInput { click(over(1)) }
        waitForIdle()
        assertNull(state.selection)
        assertEquals(listOf(4, 1), pressed, "the touch that points hands the block over, the one that lets go does not")
    }

    /**
     * The arrows go from block to block and stop at the row's ends, Home and End go to the first and the last,
     * Escape lets go, and Enter and Space press the block that is pointed at.
     */
    @Test
    fun the_keys_go_from_block_to_block() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<Int>()
        setKeyboardContent {
            TestTheme { Week(state = state, onSelect = { pressed += it }) }
        }
        row().requestFocus()
        val keys = listOf(
            Key.DirectionRight,
            Key.DirectionRight,
            Key.DirectionLeft,
            Key.DirectionLeft,
            Key.DirectionLeft,
            Key.MoveEnd,
            Key.DirectionRight,
            Key.MoveHome,
            Key.Escape
        )
        val went = keys.map { key ->
            press(key)
            state.selection?.x
        }
        assertEquals(listOf<Any?>(0, 1, 0, 0, 0, 6, 6, 0, null), went)
        press(Key.DirectionLeft)
        assertEquals(ChartSelection(6), state.selection, "from no block, back is the last")
        press(Key.Enter)
        press(Key.Spacebar)
        assertEquals(listOf(6, 6), pressed)
    }

    /** In a row of one block every key that goes anywhere goes to that block. */
    @Test
    fun every_key_goes_to_the_one_block_of_a_row_of_one() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent { TestTheme { Week(blocks = DAYS.take(1), state = state) } }
        row().requestFocus()
        listOf(Key.MoveHome, Key.MoveEnd, Key.DirectionRight, Key.DirectionLeft).forEach { key ->
            state.selection = null
            waitForIdle()
            press(key)
            assertEquals(ChartSelection(0), state.selection, "$key")
        }
    }

    /** In a language read from the right the first block stands at the right, and an arrow goes the way it points. */
    @Test
    fun an_arrow_goes_the_way_it_points_in_a_language_read_from_the_right() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent { TestTheme(locale = PantrixLocale.Arabic) { Week(state = state) } }
        assertTrue(boundsOf(block(1)).left > boundsOf(block(7)).right, "the first block at the right")
        row().requestFocus()
        press(Key.MoveHome)
        assertEquals(ChartSelection(0), state.selection)
        press(Key.DirectionLeft)
        assertEquals(ChartSelection(1), state.selection, "left is onwards from the right")
        press(Key.DirectionRight)
        assertEquals(ChartSelection(0), state.selection)
        // A pointer at the row's left is over its last block.
        row().performMouseInput { moveTo(Offset(4f, 4f)) }
        waitForIdle()
        assertEquals(ChartSelection(6), state.selection)
    }

    /** A key the row has no use for is left to what is around it, and so is every key of a row with no blocks. */
    @Test
    fun a_key_the_row_has_no_use_for_is_left_to_what_is_around_it() = runComposeUiTest {
        val state = ChartState()
        val heard = mutableListOf<Key>()
        var blocks by mutableStateOf(DAYS)
        setKeyboardContent {
            TestTheme {
                KeysHeard(onKey = { heard += it }) { Week(blocks = blocks, state = state) }
            }
        }
        row().requestFocus()
        listOf(Key.Escape, Key.Enter, Key.A, Key.DirectionUp).forEach { press(it) }
        assertEquals(listOf(Key.Escape, Key.Enter, Key.A, Key.DirectionUp), heard)
        heard.clear()
        listOf(Key.DirectionRight, Key.MoveEnd, Key.MoveHome, Key.Spacebar, Key.Escape).forEach { press(it) }
        assertEquals(emptyList(), heard)
        blocks = emptyList()
        waitForIdle()
        val arrows = listOf(Key.DirectionRight, Key.DirectionLeft, Key.MoveHome, Key.MoveEnd)
        arrows.forEach { press(it) }
        assertEquals(arrows, heard)
        assertNull(state.selection)
    }

    /**
     * What the keys went to is let go of when the focus leaves the row, and what a pointer is over is not; a block
     * a mouse has pressed goes when the mouse leaves.
     */
    @Test
    fun a_block_is_the_keys_or_the_pointer_s_by_which_pointed_last() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent {
            TestTheme {
                Column {
                    Week(state = state, onSelect = {})
                    Box(Modifier.size(20.dp).testTag(ELSEWHERE).focusable())
                }
            }
        }
        row().requestFocus()
        press(Key.DirectionRight)
        assertEquals(ChartSelection(0), state.selection)
        onNodeWithTag(ELSEWHERE).requestFocus()
        waitForIdle()
        assertNull(state.selection, "the keys' block goes with the focus")
        row().requestFocus()
        row().performMouseInput { moveTo(over(3)) }
        waitForIdle()
        onNodeWithTag(ELSEWHERE).requestFocus()
        waitForIdle()
        assertEquals(ChartSelection(3), state.selection, "the mouse's block stays when the focus leaves")
        row().performMouseInput { click(over(5)) }
        waitForIdle()
        assertEquals(ChartSelection(5), state.selection)
        row().performMouseInput { exit() }
        waitForIdle()
        assertNull(state.selection, "and goes when the mouse does")
    }

    /**
     * A press on a block is handed over by its place and reported by its number, never by its name; a screen
     * reader presses a block too, and a tracker nobody asked has nothing to press.
     */
    @Test
    fun a_press_hands_over_the_block_s_place_and_is_reported_by_its_number() = runComposeUiTest {
        val pressed = mutableListOf<Int>()
        val analytics = RecordingAnalytics()
        var asks by mutableStateOf(true)
        val state = ChartState()
        setContent {
            TestTheme(analytics = analytics) {
                Week(state = state, onSelect = if (asks) ({ pressed += it }) else null)
            }
        }
        row().performMouseInput { click(over(3)) }
        waitForIdle()
        onNodeWithTag(block(6)).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        assertEquals(listOf(3, 5), pressed)
        assertEquals(ChartSelection(5), state.selection)
        assertEquals(
            listOf("4", "6").map { PantrixUiEvent("StatusTracker", "select", TRACKER, null, mapOf("block" to it)) },
            analytics.events
        )
        asks = false
        analytics.clear()
        waitForIdle()
        row().performMouseInput { click(over(1)) }
        waitForIdle()
        assertEquals(emptyList(), analytics.events)
        assertEquals(ChartSelection(1), state.selection, "a press still points")
        val actions = onNodeWithTag(block(6)).fetchSemanticsNode().config
        assertTrue(SemanticsActions.OnClick !in actions, "a block of a tracker that hands no presses over is pressed")
    }

    /**
     * A press on the row leaves the focus where it is, as a touch on a button does: the arrows after it go on
     * through whatever had the focus before.
     */
    @Test
    fun a_press_leaves_the_focus_where_it_is() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                Column {
                    Box(Modifier.size(20.dp).testTag(ELSEWHERE).focusable())
                    Week()
                }
            }
        }
        onNodeWithTag(ELSEWHERE).requestFocus()
        waitForIdle()
        row().performMouseInput { click(over(2)) }
        waitForIdle()
        onNodeWithTag(ELSEWHERE).assertIsFocused()
    }

    /**
     * Each block is drawn in its colour, in its share of the row with a gap to the next and round corners; a block
     * that names no colour is in the colour of the chart's grid.
     */
    @Test
    fun each_block_is_drawn_in_its_colour_in_its_share_of_the_row() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Week(width = 175.dp) } }
        val drawn = blocks()
        // Seven blocks in 700 pixels: a hundred each, two dp of the page between two of them.
        val expected = listOf(OWN_TEAL, OWN_TEAL, OWN_AMBER, OWN_ORANGE, OWN_TEAL, TOLD_APART.divider, OWN_TEAL)
        expected.forEachIndexed { index, color ->
            assertClose(color, drawn[index * 100 + 50, drawn.height / 2], "the block ${index + 1}")
        }
        val third = assertNotNull(drawn.boundsOf(OWN_AMBER))
        assertEquals(listOf(204, 0, 296, 128), listOf(third.left, third.top, third.right, third.bottom))
        assertClose(COLOR_PAGE, drawn[200, 64], "the gap between two blocks")
        assertClose(COLOR_PAGE, drawn[205, 1], "a block's round corner")
    }

    /**
     * With a block pointed at, the others are drawn faint and the block's name is written under the row beside a
     * patch of its colour; with none pointed at they are all in full.
     */
    @Test
    fun the_block_that_is_pointed_at_is_in_full_and_the_others_faint() = runComposeUiTest {
        val state = ChartState()
        setContent { ColorPage(colors = TOLD_APART) { Week(width = 175.dp, state = state) } }
        state.selection = ChartSelection(3)
        waitForIdle()
        val drawn = blocks()
        val faint = { color: Color -> color.copy(alpha = 0.45f).compositeOver(COLOR_PAGE) }
        assertClose(OWN_ORANGE, drawn[350, 64], "the block that is pointed at")
        assertClose(faint(OWN_TEAL), drawn[50, 64], "another block")
        assertClose(faint(OWN_AMBER), drawn[250, 64], "and another")

        // Under the row, which is 128 pixels tall: a patch of the block's colour beside its name.
        fun patch(): IntRect? = drawnAs(TRACKER).let { whole ->
            whole.boundsOf(OWN_ORANGE, IntRect(0, 130, whole.width, whole.height))
        }
        val square = assertNotNull(patch(), "a patch of its colour under the row")
        assertTrue(abs(square.width - 48) <= 2 && abs(square.height - 48) <= 2, "a square of twelve dp: $square")
        state.selection = null
        waitForIdle()
        assertClose(OWN_TEAL, blocks()[50, 64], "in full again")
        assertNull(patch(), "and nothing under the row")
        // A selection that is no block of this row dims nothing.
        state.selection = ChartSelection(40)
        waitForIdle()
        assertClose(OWN_TEAL, blocks()[50, 64], "a selection elsewhere is none here")
    }

    /** The style gives the blocks' height, the gap between them and their corners. */
    @Test
    fun the_style_s_sizes_are_the_blocks() = runComposeUiTest {
        val style = ChartStyle(trackerHeight = 20.dp, barGap = 5.dp, barRadius = 0.dp)
        setContent { ColorPage(colors = TOLD_APART) { Week(width = 175.dp, style = style) } }
        val drawn = blocks()
        assertEquals(80, drawn.height)
        val third = assertNotNull(drawn.boundsOf(OWN_AMBER))
        assertEquals(listOf(210, 290), listOf(third.left, third.right), "five dp between two blocks")
        assertClose(OWN_AMBER, drawn[211, 1], "square corners")
    }

    /** A corner rounder than a block has room for makes the block's two ends half circles, and no more than that. */
    @Test
    fun a_corner_too_round_for_a_block_is_half_the_block_s_width() = runComposeUiTest {
        val style = ChartStyle(barRadius = 100.dp)
        setContent { ColorPage(colors = TOLD_APART) { Week(width = 175.dp, style = style) } }
        // The third block is 92 pixels wide, so its top is half a circle of 46: two pixels down, a chord of some 30.
        val chord = assertNotNull(blocks().columnsOf(OWN_AMBER, y = 2))
        assertTrue(chord.last - chord.first + 1 in 26..34, "the top of a half circle of 46 pixels: $chord")
        assertTrue(abs((chord.first + chord.last) / 2 - 250) <= 2, "in the middle of the block: $chord")
    }

    /** In a language read from the right the first block is drawn at the right. */
    @Test
    fun the_first_block_is_drawn_at_the_right_in_a_language_read_from_the_right() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { Week(width = 175.dp) }
            }
        }
        val drawn = blocks()
        assertClose(OWN_AMBER, drawn[450, 64], "the third block, third from the right")
        assertClose(TOLD_APART.divider, drawn[150, 64], "the sixth, second from the left")
        assertNull(drawn.boundsOf(OWN_AMBER, within = IntRect(0, 0, 400, drawn.height)))
    }

    /** The tests' tracker: the seven days of a week, in a box [width] wide. */
    @Composable
    private fun Week(
        blocks: List<StatusBlock> = DAYS,
        width: Dp = WIDE,
        caption: Boolean = true,
        state: ChartState = ChartState(),
        description: String? = null,
        onSelect: ((Int) -> Unit)? = null,
        style: ChartStyle? = null
    ) {
        Box(Modifier.width(width)) {
            PantrixStatusTracker(
                blocks = blocks,
                caption = caption,
                state = state,
                description = description,
                onSelect = onSelect,
                style = style,
                tagKey = "week"
            )
        }
    }

    /** Hears the keys that what it holds did not take. */
    @Composable
    private fun KeysHeard(
        onKey: (Key) -> Unit,
        content: @Composable () -> Unit
    ) {
        Box(
            Modifier.onKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown) onKey(event.key)
                false
            }
        ) {
            content()
        }
    }

    private fun ComposeUiTest.row(): SemanticsNodeInteraction = onNodeWithTag(ROW)

    private fun ComposeUiTest.blocks(): PixelMap = drawnAs(ROW)

    /** Where the line of the blocks that are highlighted is drawn: under them, in the first of the chart's colours. */
    private fun ComposeUiTest.line(): IntRect? =
        blocks().let { it.boundsOf(TOLD_APART.chart.first(), within = IntRect(0, 128, it.width, it.height)) }

    private fun ComposeUiTest.press(key: Key) {
        row().performKeyInput { pressKey(key) }
        waitForIdle()
    }

    /** A point over the middle of the block at [index], counted from nought, of a week in a row [WIDE] wide. */
    private fun ComposeUiTest.over(index: Int): Offset {
        val size = onNodeWithTag(ROW).fetchSemanticsNode().size
        return Offset(size.width / 7f * (index + 0.5f), size.height / 2f)
    }

    private companion object {
        const val TRACKER = "StatusTracker_week"
        const val ROW = "$TRACKER.Blocks"
        const val CAPTION = "$TRACKER.Caption"
        const val ELSEWHERE = "elsewhere"
        val WIDE = 350.dp

        fun block(number: Int): String = "$TRACKER.Block_$number"

        /** A week: up but for a slow Wednesday and a Thursday that was down; of Saturday nothing is known. */
        val DAYS = listOf(
            StatusBlock("Mon: up", OWN_TEAL),
            StatusBlock("Tue: up", OWN_TEAL),
            StatusBlock("Wed: slow", OWN_AMBER),
            StatusBlock("Thu: down", OWN_ORANGE),
            StatusBlock("Fri: up", OWN_TEAL),
            StatusBlock("Sat: no record"),
            StatusBlock("Sun: up", OWN_TEAL)
        )
    }
}
