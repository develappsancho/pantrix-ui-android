package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartTime
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.gantt.GanttModel
import com.pantrixui.android.components.chart.gantt.GanttParts
import com.pantrixui.android.components.chart.gantt.GanttTask
import com.pantrixui.android.components.chart.gantt.GanttWords
import com.pantrixui.android.components.chart.gantt.PantrixGanttChart
import com.pantrixui.android.components.chart.tile.TileGeometry
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.components.chart.time.ChartClock
import com.pantrixui.android.components.chart.time.TimeWords
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * A Gantt chart's tasks that follow one another round, which are refused, and the tasks of a shared row whose times
 * overlap, which stand one under another in lanes of the row. Laid out in a writing of six pixels to a letter and
 * ten to a line, with four between what is written and the rows.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class GanttLanesTest {
    private val look = ChartLook(
        style = ChartStyle(),
        paint = ChartPaint(
            series = listOf(Color.Blue),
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

    private fun day(number: Int): Instant = Instant.parse("2026-10-${number.toString().padStart(2, '0')}T00:00:00Z")

    private fun task(
        key: String,
        from: Int,
        to: Int,
        row: String? = null,
        after: List<String> = emptyList()
    ): GanttTask = GanttTask(key, key.uppercase(), day(from), day(to), after = after, row = row)

    private fun laid(
        tasks: List<GanttTask>,
        size: IntSize
    ): TileGeometry {
        val model = GanttModel(tasks)
        val strings = PantrixStrings.English
        val clock = ChartClock { Duration.ZERO }
        val time = TimeWords(clock, strings, format = null)
        val words = GanttWords(strings, time, time.unitOf(model.starts + model.ends), names = true, clock)
        val parts = GanttParts(model, look, words, today = null, weekends = false) { 0f..1f }
        return parts.lay(size, TileRoom({ IntSize(it.length * 6, 10) }, gap = 2f, labelGap = 4f, pad = 3f, rtl = false))
    }

    /**
     * Tasks that follow one another round a ring are refused, the ring named from the first task that waits on it:
     * a task that follows a ring is not in it. Tasks that follow the same ones by two ways are no ring.
     */
    @Test
    fun tasks_that_follow_one_another_round_are_refused() {
        val two = assertFailsWith<IllegalArgumentException> {
            GanttModel(listOf(task("a", 1, 2, after = listOf("b")), task("b", 2, 3, after = listOf("a"))))
        }
        assertEquals("No task of a Gantt chart follows what follows it: a after b after a", two.message)
        val three = assertFailsWith<IllegalArgumentException> {
            GanttModel(
                listOf(
                    task("d", 1, 2, after = listOf("a")),
                    task("a", 1, 2, after = listOf("c")),
                    task("b", 2, 3, after = listOf("a")),
                    task("c", 3, 4, after = listOf("b"))
                )
            )
        }
        assertEquals("No task of a Gantt chart follows what follows it: a after c after b after a", three.message)
        // Two ways from one task to another, and a key named twice: no ring.
        val diamond = GanttModel(
            listOf(
                task("a", 1, 2),
                task("b", 2, 3, after = listOf("a")),
                task("c", 2, 3, after = listOf("a", "a")),
                task("d", 3, 4, after = listOf("b", "c"))
            )
        )
        assertEquals(listOf(0 to 1, 0 to 2, 0 to 2, 1 to 3, 2 to 3), diamond.follows)
    }

    /**
     * The tasks of a row whose times overlap stand in lanes, each in the first that is free when it starts: a task
     * that starts when another ends shares its lane, two moments at one moment do not. A row of one task, and a
     * group's header, have one lane.
     */
    @Test
    fun the_tasks_of_a_row_whose_times_overlap_stand_in_lanes() {
        val model = GanttModel(
            listOf(
                task("p", 1, 5, row = "R"),
                task("q", 5, 11, row = "R"),
                task("r", 3, 8, row = "R"),
                task("s", 9, 12, row = "R"),
                task("t", 1, 21),
                task("m", 5, 5, row = "M"),
                task("n", 5, 5, row = "M"),
                task("o", 1, 5, row = "M"),
                GanttTask("g", "G", day(1), day(3), group = "Group")
            )
        )
        assertEquals(listOf(0, 0, 1, 1, 0, 0, 1, 0, 0), model.laneOf)
        // R's lanes, T's, M's, then the group's header and its task.
        assertEquals(listOf(2, 1, 2, 1, 1), model.lanes)
        assertEquals(listOf(0, 2, 3, 5, 6, 7), model.laneStarts)
    }

    /**
     * A row of two lanes is as tall as two rows, its name halfway down the two, each task pointed at by its own
     * lane; an arrow from a task in the lower lane leaves from the middle of it.
     */
    @Test
    fun a_row_of_two_lanes_is_two_rows_tall() {
        val tasks = listOf(
            task("p", 1, 5, row = "R"),
            task("r", 3, 8, row = "R"),
            task("u", 12, 21, after = listOf("r"))
        )
        // Three lanes of twenty: the names take ten, the time is five in, nine and seven tenths a day.
        val laid = laid(tasks, IntSize(214, 74))
        assertEquals(Rect(0f, 0f, 214f, 20f), laid.tiles[0].rect, "P in the first lane, the row its own")
        assertEquals(Rect(0f, 20f, 214f, 40f), laid.tiles[1].rect, "R in the second")
        assertEquals(Rect(0f, 40f, 214f, 60f), laid.tiles[2].rect, "U's row under both")
        assertEquals(listOf(5f, 25f, 45f), laid.tiles.map { it.drawn.top }, "each bar halfway down its lane")
        val names = laid.words.take(2)
        assertEquals(listOf("R" to 15f, "U" to 45f), names.map { it.text to it.y }, "halfway down each row")
        val arrow = laid.arrows.single().points
        assertEquals(Offset(83f, 30f), arrow.first(), "from where R ends, in the middle of its lane")
        assertEquals(50f, arrow.last().y, "to the middle of U's row")
    }

    /**
     * In a box too low for a line to each row a name that would stand on another is left out: the groups' are
     * written, and of the rows between them those that have room. A row as tall as a line has its name.
     */
    @Test
    fun a_name_that_would_stand_on_another_is_left_out() {
        val plain = List(6) { task("t$it", 1 + it, 3 + it) }
        val each = laid(plain, IntSize(300, 74)).words.map { it.text }.filter { it.startsWith("T") }
        assertEquals(listOf("T0", "T1", "T2", "T3", "T4", "T5"), each, "ten to a row, as tall as a line")
        // Five to a row, and a line is ten: every other row.
        val low = laid(plain, IntSize(300, 44)).words.map { it.text }.filter { it.startsWith("T") }
        assertEquals(listOf("T0", "T2", "T4"), low)
        // Four rows of a group's: its name, two of its three tasks' at the most, and the next group's name.
        val grouped = List(6) {
            GanttTask("t$it", "T$it", day(1 + it), day(3 + it), group = if (it < 3) "First" else "Second")
        }
        val rows = grouped.map { it.name } + grouped.mapNotNull { it.group }
        val names = laid(grouped, IntSize(300, 54)).words.map { it.text }.filter { it in rows }
        assertEquals(listOf("First", "T1", "Second", "T4"), names)
    }

    /**
     * The tasks of a lane share it in the order of their times, whatever the order they are given in: each from
     * halfway between the one before it and itself.
     */
    @Test
    fun the_tasks_of_a_lane_share_it_in_the_order_of_their_times() {
        val tasks = listOf(task("q", 11, 21, row = "R"), task("p", 1, 5, row = "R"))
        // One row of twenty: the names take ten, the time is five in, nine and seven tenths a day.
        val tiles = laid(tasks, IntSize(214, 34)).tiles
        assertEquals(listOf(0, 0), tiles.map { it.rect.top.toInt() }, "one lane")
        assertEquals(Rect(0f, 0f, 82.9f, 20f), tiles[1].rect.tenths(), "P from the row's start")
        assertEquals(Rect(82.9f, 0f, 214f, 20f), tiles[0].rect.tenths(), "Q from halfway after P")
    }

    /** A rectangle with its sides to a tenth. */
    private fun Rect.tenths(): Rect = Rect(tenth(left), tenth(top), tenth(right), tenth(bottom))

    private fun tenth(of: Float): Float = kotlin.math.round(of * 10f) / 10f

    /** Told no height, the chart is thirty-two dp a lane: a row whose tasks overlap is as tall as one for each. */
    @Test
    fun a_chart_told_no_height_grows_by_a_row_for_each_lane() = runComposeUiTest {
        var tasks by mutableStateOf(listOf(task("p", 1, 5, row = "R"), task("q", 5, 9, row = "R")))
        setContent {
            TestTheme {
                Box(Modifier.width(200.dp)) {
                    PantrixGanttChart(tasks, time = ChartTime(offset = { Duration.ZERO }), tagKey = "lanes")
                }
            }
        }
        val one = boundsOf("Gantt_lanes").let { it.bottom - it.top }
        tasks = listOf(task("p", 1, 5, row = "R"), task("q", 4, 9, row = "R"))
        waitForIdle()
        val two = boundsOf("Gantt_lanes").let { it.bottom - it.top }
        assertEquals(one + 32.dp, two, "a lane more")
    }

    /** With the keys, the arrows down and up go from lane to lane of a row as from row to row. */
    @Test
    fun the_arrows_go_from_lane_to_lane() = runComposeUiTest {
        val state = ChartState()
        val tasks = listOf(task("p", 1, 5, row = "R"), task("r", 3, 8, row = "R"), task("s", 1, 21))
        setKeyboardContent {
            TestTheme {
                Box(Modifier.width(200.dp)) {
                    PantrixGanttChart(
                        tasks,
                        time = ChartTime(offset = { Duration.ZERO }),
                        state = state,
                        tagKey = "lanes"
                    )
                }
            }
        }
        val plot = onNodeWithTag("Gantt_lanes.Plot")
        plot.requestFocus()
        plot.performKeyInput { pressKey(Key.MoveHome) }
        waitForIdle()
        assertEquals(ChartSelection("p"), state.selection)
        plot.performKeyInput { pressKey(Key.DirectionDown) }
        waitForIdle()
        assertEquals(ChartSelection("r"), state.selection, "down to the lower lane of the row")
        plot.performKeyInput { pressKey(Key.DirectionDown) }
        waitForIdle()
        assertEquals(ChartSelection("s"), state.selection, "and on to the next row")
        plot.performKeyInput { pressKey(Key.DirectionUp) }
        waitForIdle()
        assertEquals(ChartSelection("r"), state.selection, "back up")
    }
}
