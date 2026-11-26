package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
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
import com.pantrixui.android.components.chart.cartesian.ChartTime
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.gantt.GanttTask
import com.pantrixui.android.components.chart.gantt.PantrixGanttChart
import com.pantrixui.android.components.chart.tile.UNDONE
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.testing.RecordingAnalytics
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
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * A Gantt chart on the screen: what a screen reader is told, what the tooltip says, how a pointer, a finger and
 * the keys point at its tasks and press them, how tall it is, and what it draws, looked at in pixels.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class GanttChartTest {
    private fun day(number: Int): Instant = Instant.parse("2026-10-${number.toString().padStart(2, '0')}T00:00:00Z")

    /** Three tasks one after another, no two at the same time: an arrow has to go by the rows, not by the bars. */
    private val plan = listOf(
        GanttTask("design", "Design", start = day(1), end = day(5), progress = 1f),
        GanttTask("build", "Build", start = day(5), end = day(15), progress = 0.4f),
        GanttTask("launch", "Launch", start = day(21), end = day(21))
    )

    /** The tests' chart, read by UTC, in a box of a width, tagged `Gantt_plan`. */
    @SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
    @Composable
    private fun Gantt(
        of: List<GanttTask> = plan,
        modifier: Modifier = Modifier,
        width: Dp = TILES_WIDTH,
        today: Instant? = null,
        names: Boolean = true,
        tooltip: ChartTooltip? = ChartTooltip(),
        state: ChartState = rememberChartState(),
        description: String? = null,
        onSelect: ((ChartPoint) -> Unit)? = null,
        style: ChartStyle? = null
    ) {
        Box(Modifier.width(width)) {
            PantrixGanttChart(
                tasks = of,
                modifier = modifier,
                time = ChartTime(offset = { Duration.ZERO }),
                today = today,
                names = names,
                tooltip = tooltip,
                state = state,
                description = description,
                onSelect = onSelect,
                style = style,
                tagKey = "plan"
            )
        }
    }

    /** A screen reader is told the chart, by its description or by its tasks' names, and then each task. */
    @Test
    fun a_screen_reader_is_told_the_chart_and_then_each_task() = runComposeUiTest {
        var description by mutableStateOf<String?>(null)
        setContent { TestTheme { Gantt(description = description) } }
        assertEquals("Chart: Design, Build, Launch", saidOf(PLOT))
        val said = listOf(
            "Design: Oct 1, 2026 \u2013 Oct 5, 2026 (100%)",
            "Build: Oct 5, 2026 \u2013 Oct 15, 2026 (40%)",
            "Launch: Oct 21, 2026"
        )
        assertEquals(said, (1..3).map { saidOf(task(it)) })
        description = "The plan of the release"
        waitForIdle()
        assertEquals("The plan of the release", saidOf(PLOT))
        onNodeWithTag(GANTT).assertExists()
    }

    /**
     * The tasks lie one under another in their order, each a row as wide as the chart. Told no height, the chart
     * is as tall as its rows need, thirty-two dp each, and a line of writing under them for its axis; told one, it
     * is that tall, and the rows share what the axis leaves.
     */
    @Test
    fun the_chart_is_as_tall_as_its_tasks_need() = runComposeUiTest {
        var modifier by mutableStateOf<Modifier>(Modifier)
        setContent { TestTheme { Gantt(modifier = modifier) } }
        val chart = boundsOf(GANTT)
        val rows = (1..3).map { boundsOf(task(it)) }
        val axis = (chart.bottom - rows.last().bottom).value
        assertTrue(axis > 12f && axis < 32f, "a line of writing and its gap under the rows: $axis")
        assertTrue(rows.all { it.left == chart.left && abs((it.right - chart.right).value) < 0.5f }, "as wide: $rows")
        assertTrue(rows.zipWithNext().all { (one, next) -> abs((next.top - one.bottom).value) < 0.5f }, "under: $rows")
        assertTrue(rows.all { abs((it.bottom - it.top).value - 32f) < 0.5f }, "thirty-two dp a row: $rows")
        modifier = Modifier.height(200.dp)
        waitForIdle()
        val told = boundsOf(GANTT)
        assertEquals(200.dp, told.bottom - told.top)
        val shared = (1..3).map { boundsOf(task(it)).let { row -> (row.bottom - row.top).value } }
        assertTrue(shared.all { abs(it - (200f - axis) / 3f) <= 1f }, "the rows share what the axis leaves: $shared")
    }

    /** The tooltip has the name of the task that is pointed at, and when it starts and ends; it has no heading. */
    @Test
    fun the_tooltip_tells_the_task_that_is_pointed_at() = runComposeUiTest {
        val state = ChartState()
        var tooltip by mutableStateOf<ChartTooltip?>(ChartTooltip())
        setContent { TestTheme { Gantt(tooltip = tooltip, state = state) } }
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        state.selection = ChartSelection("build")
        waitForIdle()
        assertEquals(listOf("Build", "Oct 5, 2026 \u2013 Oct 15, 2026 (40%)"), textsUnder(TOOLTIP))
        state.selection = ChartSelection("launch")
        waitForIdle()
        assertEquals(listOf("Launch", "Oct 21, 2026"), textsUnder(TOOLTIP))
        state.selection = ChartSelection("nothing")
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
        state.selection = ChartSelection("build")
        tooltip = null
        waitForIdle()
        onNodeWithTag(TOOLTIP).assertDoesNotExist()
    }

    /** A mouse points at the task whose row it is over, over its name too, and lets go as it leaves the chart. */
    @Test
    fun a_mouse_points_at_the_task_whose_row_it_is_over() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Gantt(state = state) } }
        listOf(1 to "design", 3 to "launch", 2 to "build").forEach { (number, key) ->
            plot().performMouseInput { moveTo(over(number)) }
            waitForIdle()
            assertEquals(ChartSelection(key), state.selection, "over the row $number")
        }
        // Over the task's name, at the row's start, and at its far end, where the bar is not.
        listOf(4f, 395f).forEach { x ->
            plot().performMouseInput { moveTo(Offset(x, over(1).y)) }
            waitForIdle()
            assertEquals(ChartSelection("design"), state.selection, "in the row of the first task, at $x")
        }
        plot().performMouseInput { exit() }
        waitForIdle()
        assertNull(state.selection)
    }

    /**
     * A press hands the task over and reports it by its key; a finger on the task it points at lets go of it, and a
     * screen reader presses a task by its box.
     */
    @Test
    fun a_press_hands_the_task_over_and_reports_it() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                Gantt(state = state, onSelect = { pressed += it })
            }
        }
        plot().performTouchInput { click(over(2)) }
        waitForIdle()
        assertEquals(ChartSelection("build"), state.selection)
        val told = pressed.map { listOf(it.series, it.name, it.x, it.label, it.value, it.text) }
        val text = "Oct 5, 2026 \u2013 Oct 15, 2026 (40%)"
        assertEquals(listOf(listOf<Any>("build", "Build", "build", "Build", 10.0, text)), told)
        assertEquals(listOf(PantrixUiEvent("Gantt", "select", GANTT, null, mapOf("task" to "build"))), analytics.events)
        plot().performTouchInput { click(over(2)) }
        waitForIdle()
        assertNull(state.selection, "a finger on the task it points at lets go of it")
        onNodeWithTag(task(3)).performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        assertEquals(ChartSelection("launch"), state.selection)
        assertEquals(listOf("build", "launch"), pressed.map { it.series })
    }

    /**
     * The arrows down and up go from task to task, though no two of them are at the same time, and stay at the
     * ends; Home and End go to the first and the last, Escape lets go, and Enter presses.
     */
    @Test
    fun the_arrows_go_from_task_to_task() = runComposeUiTest {
        val state = ChartState()
        val pressed = mutableListOf<ChartPoint>()
        setKeyboardContent {
            TestTheme { Gantt(state = state, onSelect = { pressed += it }) }
        }
        plot().requestFocus()
        waitForIdle()
        val steps = listOf(
            Key.DirectionDown to "design",
            Key.DirectionDown to "build",
            Key.DirectionDown to "launch",
            Key.DirectionDown to "launch",
            Key.DirectionUp to "build",
            Key.MoveHome to "design",
            Key.DirectionUp to "design",
            Key.MoveEnd to "launch"
        )
        steps.forEach { (key, at) ->
            press(key)
            assertEquals(ChartSelection(at), state.selection, "after $key")
        }
        press(Key.Enter)
        assertEquals(listOf("launch"), pressed.map { it.series })
        press(Key.Escape)
        assertNull(state.selection)
    }

    /** Two tasks with one key cannot be told apart: the chart refuses them. */
    @Test
    fun two_tasks_with_one_key_are_refused() = runComposeUiTest {
        val twice = listOf(GanttTask("a", "A", day(1), day(2)), GanttTask("a", "B", day(2), day(3)))
        assertFailsWith<IllegalArgumentException> { setContent { TestTheme { Gantt(of = twice) } } }
    }

    /**
     * A task's bar is drawn in the chart's first colour: as much of it as is done in full, from where lines start,
     * and the rest fainter. Laid out from the right the done part is at the right.
     */
    @Test
    fun the_part_of_a_task_that_is_done_is_drawn_in_full_colour() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        val half = listOf(GanttTask("a", "A", start = day(1), end = day(11), progress = 0.5f))
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Gantt(of = half, width = 200.dp, names = false)
                }
            }
        }
        val full = TOLD_APART.chart[0]
        // Opaque, laid on the theme's surface and not on the page.
        val faint = full.copy(alpha = UNDONE).compositeOver(TOLD_APART.surface)
        val done = assertNotNull(plot().drawn().boundsOf(full), "the part that is done")
        // Along the bar's middle, where its round corners have no part: at a corner a soft pixel of the full
        // colour looks like the faint one.
        val middle = IntRect(0, done.center.y, plot().drawn().width, done.center.y + 1)
        val rest = assertNotNull(plot().drawn().boundsOf(faint, within = middle), "the part that is not")
        assertTrue(abs(done.right - rest.left) <= 1, "the one ends where the other starts: $done, $rest")
        assertTrue(abs(done.width - rest.width) <= 2, "half of the bar each: $done, $rest")
        assertTrue(abs(done.height - 16 * PIXELS) <= 1, "half as thick as its row of thirty-two dp: $done")
        direction = LayoutDirection.Rtl
        waitForIdle()
        val turned = assertNotNull(plot().drawn().boundsOf(full))
        val left = assertNotNull(plot().drawn().boundsOf(faint, within = middle))
        assertTrue(abs(left.right - turned.left) <= 1, "the done part at the right: $turned after $left")
    }

    /**
     * A task that is a moment is a diamond as tall as a bar is thick, in the middle of its row; and where the
     * chart is read at a moment of its time, a line in the colour of what is pointed at lies over the bars there,
     * from the top of the rows to their foot, and the word for today is written over the rows, which move down for
     * it.
     */
    @Test
    fun a_moment_is_a_diamond_and_today_a_line_over_the_bars() = runComposeUiTest {
        val two = listOf(GanttTask("a", "A", start = day(1), end = day(11)), GanttTask("m", "M", day(6), day(6)))
        var today by mutableStateOf<Instant?>(null)
        setContent { ColorPage(colors = TOLD_APART) { Gantt(of = two, width = 200.dp, today = today, names = false) } }
        val own = TOLD_APART.chart[0]
        val line = TOLD_APART.borderHover
        val rows = (1..2).map { rowOf(it) }
        val bar = assertNotNull(plot().drawn().boundsOf(own, within = rows[0]))
        val diamond = assertNotNull(plot().drawn().boundsOf(own, within = rows[1]))
        assertTrue(abs(diamond.width - diamond.height) <= 1, "as wide as it is tall: $diamond")
        // To its points, which are soft: a pixel or two of each is fainter than the colour.
        assertTrue(abs(diamond.height - bar.height) <= 3, "as tall as a bar is thick: $diamond, $bar")
        assertTrue(abs(diamond.center.x - bar.center.x) <= 1, "at its moment, halfway along the bar: $diamond")
        assertTrue(abs(diamond.center.y - rows[1].center.y) <= 1, "in the middle of its row: $diamond")
        assertClose(own, plot().drawn()[diamond.center.x, diamond.center.y], "the diamond's middle")
        assertClose(COLOR_PAGE, plot().drawn()[diamond.left, diamond.top], "its corner, which is cut")
        assertNull(plot().drawn().boundsOf(line), "no line where the chart is told no moment")
        today = day(3)
        waitForIdle()
        val under = (1..2).map { rowOf(it) }
        assertTrue(under[0].top > rows[0].top, "the rows moved down: ${under[0]}, ${rows[0]}")
        val moved = assertNotNull(plot().drawn().boundsOf(own, within = under[0]))
        val drawn = assertNotNull(plot().drawn().boundsOf(line), "the line at today")
        assertTrue(abs(drawn.width - PIXELS) <= 1, "a dp wide: $drawn")
        assertTrue(drawn.top <= under[0].top + 1 && drawn.bottom >= under[1].bottom - 1, "down all the rows: $drawn")
        val along = moved.left + (moved.width * 0.2f).roundToInt()
        assertTrue(abs(drawn.center.x - along) <= 2, "a fifth of the way along the bar: $drawn, $moved")
        assertClose(line, plot().drawn()[drawn.left + 1, moved.center.y], "over the bar")
        val over = IntRect(0, 0, plot().drawn().width, under[0].top)
        val word = assertNotNull(plot().drawn().boundsOf(TOLD_APART.textSecondary, within = over), "the word over them")
        assertTrue(abs(word.center.x - drawn.center.x) <= 2, "its middle over the line: $word, $drawn")
        today = day(20)
        waitForIdle()
        assertNull(plot().drawn().boundsOf(line), "no line at a moment after the last task")
        assertEquals(rows[0], rowOf(1), "and no line over the rows for the word")
    }

    /**
     * The lines of a Gantt chart are as wide as the grid's lines: a pixel wide where those are, and where those
     * have no width there are none, not a hairline either.
     */
    @Test
    fun the_lines_are_as_wide_as_the_grid_s() = runComposeUiTest {
        val one = listOf(GanttTask("a", "A", start = day(1), end = day(11)))
        var style by mutableStateOf(ChartStyle(gridWidth = 0.25.dp))
        setContent {
            ColorPage(colors = TOLD_APART) {
                Gantt(of = one, width = 200.dp, today = day(3), names = false, style = style)
            }
        }
        val line = TOLD_APART.borderHover
        val thin = assertNotNull(plot().drawn().boundsOf(line), "a line a pixel wide")
        assertEquals(1, thin.width)
        assertNotNull(plot().drawn().boundsOf(TOLD_APART.divider), "the lines at the marks of time")
        style = ChartStyle(gridWidth = 0.dp)
        waitForIdle()
        assertNull(plot().drawn().boundsOf(line), "no line at today")
        assertNull(plot().drawn().boundsOf(TOLD_APART.divider), "and none at the marks")
        // Where the line was there is the bar, or the page: nothing of a hairline's faint colour.
        val row = rowOf(1)
        val own = TOLD_APART.chart[0]
        (row.top until row.bottom).forEach { y ->
            val drawn = plot().drawn()[thin.left, y]
            assertTrue(drawn.isCloseTo(COLOR_PAGE) || drawn.isCloseTo(own), "at row $y there is $drawn")
        }
    }

    /** The plot as it is drawn. */
    private fun SemanticsNodeInteraction.drawn(): PixelMap = captureToImage().toPixelMap()

    /** The row of the task [number], in the plot's pixels on the colour page. */
    private fun ComposeUiTest.rowOf(number: Int): IntRect {
        val plot = boundsOf(PLOT)
        val row = boundsOf(task(number))
        return IntRect(
            left = ((row.left - plot.left).value * PIXELS).roundToInt(),
            top = ((row.top - plot.top).value * PIXELS).roundToInt(),
            right = ((row.right - plot.left).value * PIXELS).roundToInt(),
            bottom = ((row.bottom - plot.top).value * PIXELS).roundToInt()
        )
    }

    private fun ComposeUiTest.plot(): SemanticsNodeInteraction = onNodeWithTag(PLOT)

    private fun ComposeUiTest.over(number: Int): Offset = middleOf(task(number), within = PLOT)

    private fun ComposeUiTest.press(key: Key) {
        plot().performKeyInput { pressKey(key) }
        waitForIdle()
    }

    private companion object {
        const val GANTT = "Gantt_plan"
        const val PLOT = "$GANTT.Plot"
        const val TOOLTIP = "$GANTT.Tooltip"

        /** How many pixels the colour page has to a dp. */
        const val PIXELS = 4

        fun task(number: Int): String = "$GANTT.Task_$number"
    }
}
