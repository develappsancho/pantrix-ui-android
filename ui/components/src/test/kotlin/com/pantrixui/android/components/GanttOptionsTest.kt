package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartTime
import com.pantrixui.android.components.chart.cartesian.PlacedWords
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
import com.pantrixui.android.components.chart.time.weekends
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/**
 * A Gantt chart's groups, shared rows, arrows, weekends and the word for today, laid out in a writing of six pixels
 * to a letter and ten to a line, with four between what is written and the rows, and time read by UTC. In October
 * 2026 the first was a Thursday: its weekends are the third and fourth, the tenth and eleventh, the seventeenth and
 * eighteenth.
 */
@RunWith(RobolectricTestRunner::class)
class GanttOptionsTest {
    private val measure: (String) -> IntSize = { IntSize(it.length * 6, 10) }
    private val look = ChartLook(
        style = ChartStyle(),
        paint = ChartPaint(
            series = listOf(Color.Blue, Color.Red, Color.Green),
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

    private fun room(rtl: Boolean = false): TileRoom = TileRoom(measure, gap = 2f, labelGap = 4f, pad = 3f, rtl = rtl)

    private fun day(number: Int): Instant = Instant.parse("2026-10-${number.toString().padStart(2, '0')}T00:00:00Z")

    private fun ms(number: Int): Long = day(number).toEpochMilliseconds()

    /**
     * A group of two, A and then B, which follows it at once, and C, by itself, which follows B two days later.
     * Its four rows, the group's header among them, are twenty each in a box of 214 by 94: the names take fourteen,
     * the time is five in from each side, nine and a half pixels a day from the first to the twenty-first.
     */
    private val grouped = listOf(
        GanttTask("a", "A", start = day(1), end = day(5), group = "G"),
        GanttTask("b", "B", start = day(5), end = day(11), after = listOf("a"), group = "G"),
        GanttTask("c", "C", start = day(13), end = day(21), after = listOf("b"))
    )

    private fun parts(
        tasks: List<GanttTask>,
        today: Instant? = null,
        weekends: Boolean = false,
        window: ClosedFloatingPointRange<Float> = 0f..1f
    ): GanttParts {
        val model = GanttModel(tasks)
        val strings = PantrixStrings.English
        val clock = ChartClock { Duration.ZERO }
        val time = TimeWords(clock, strings, format = null)
        val words = GanttWords(strings, time, time.unitOf(model.starts + model.ends), names = true, clock)
        return GanttParts(model, look, words, today?.toEpochMilliseconds(), weekends) { window }
    }

    private fun laid(
        tasks: List<GanttTask> = grouped,
        size: IntSize = IntSize(214, 94),
        rtl: Boolean = false,
        today: Instant? = null,
        weekends: Boolean = false,
        window: ClosedFloatingPointRange<Float> = 0f..1f
    ): TileGeometry = parts(tasks, today, weekends, window).lay(size, room(rtl))

    /**
     * A group's tasks stand under its header, in the place of the first of them, and the tasks that name one row
     * share it, in the place of the first of them; among a group's tasks, or among those in none.
     */
    @Test
    fun the_rows_come_in_the_order_of_the_tasks_with_a_group_s_under_its_header() {
        val tasks = listOf(
            GanttTask("a", "A", day(1), day(2), group = "G"),
            GanttTask("b", "B", day(1), day(2)),
            GanttTask("c", "C", day(1), day(2), group = "G"),
            GanttTask("d", "D", day(1), day(2), row = "R"),
            GanttTask("e", "E", day(3), day(4), row = "R"),
            GanttTask("f", "F", day(1), day(2), group = "H", row = "X"),
            GanttTask("g", "G2", day(3), day(4), group = "H", row = "X")
        )
        val model = GanttModel(tasks)
        assertEquals(
            listOf("G", "A", "C", "B", "R", "H", "X"),
            model.rows.map { it.name }
        )
        assertEquals(
            listOf(listOf(0, 2), listOf(0), listOf(2), listOf(1), listOf(3, 4), listOf(5, 6), listOf(5, 6)),
            model.rows.map { it.tasks }
        )
        assertEquals(listOf(true, false, false, false, false, true, false), model.rows.map { it.header })
        assertEquals(listOf(true, true, true, false, false, true, true), model.rows.map { it.grouped })
        assertEquals(listOf(1, 3, 2, 4, 4, 6, 6), model.rowOf)
    }

    /** A task follows only tasks of its chart, and not itself; what follows what is kept as the arrows to draw. */
    @Test
    fun a_task_follows_tasks_of_its_chart() {
        val unknown = assertFailsWith<IllegalArgumentException> {
            GanttModel(listOf(GanttTask("a", "A", day(1), day(2), after = listOf("z"))))
        }
        assertEquals("A task of a Gantt chart follows its tasks: a after [z]", unknown.message)
        val itself = assertFailsWith<IllegalArgumentException> {
            GanttModel(listOf(GanttTask("a", "A", day(1), day(2), after = listOf("a"))))
        }
        assertEquals("A task of a Gantt chart follows another, not itself: a", itself.message)
        assertEquals(listOf(0 to 1, 1 to 2), GanttModel(grouped).follows)
    }

    /**
     * A task's group and its row are the heading of its tooltip, and come first to a screen reader; a task in
     * neither has no heading.
     */
    @Test
    fun a_task_s_group_and_row_are_its_heading() {
        val alone = GanttTask("c", "C", day(13), day(21))
        val shared = parts(listOf(GanttTask("f", "F", day(1), day(5), group = "G", row = "X"), alone))
        assertEquals("G, X", shared.headingOf(0))
        assertEquals("G, X, F: Oct 1, 2026 – Oct 5, 2026", shared.said(0))
        assertNull(shared.headingOf(1))
        assertEquals("C: Oct 13, 2026 – Oct 21, 2026", shared.said(1))
        assertEquals("G", parts(grouped).headingOf(0))
    }

    /**
     * A group's header is pointed at by none: the tasks' rows come under it. Its bar runs from where A starts to
     * where B ends, five thick with a point five down at each end, in the colour the chart writes in. The names of
     * the group's rows stand four in from its header's.
     */
    @Test
    fun a_group_s_header_has_a_bar_from_its_first_task_to_its_last() {
        val laid = laid()
        assertEquals(
            listOf(Rect(0f, 20f, 214f, 40f), Rect(0f, 40f, 214f, 60f), Rect(0f, 60f, 214f, 80f)),
            laid.tiles.map { it.rect }
        )
        val bar = laid.marks.single()
        assertEquals(
            listOf(
                Offset(19f, 5f),
                Offset(114f, 5f),
                Offset(114f, 15f),
                Offset(109f, 10f),
                Offset(24f, 10f),
                Offset(19f, 15f)
            ),
            bar.outline
        )
        assertEquals(Color.Black, bar.color)
        assertEquals(
            listOf(PlacedWords("G", 0f, 5f), PlacedWords("A", 4f, 25f), PlacedWords("B", 4f, 45f)),
            laid.words.take(3)
        )
        assertEquals(PlacedWords("C", 0f, 65f), laid.words[3])
        // From the right, the names stand at the right, a group's four in from its header's.
        val mirrored = laid(rtl = true).words.take(3)
        assertEquals(listOf(208f, 204f, 204f), mirrored.map { it.x })
    }

    /**
     * An arrow leads from where a task ends to where the one after it starts: out of it five, the way time runs,
     * then down to the next's row and on into it. Where the next starts too soon for that, at once here, the arrow
     * goes round: down to the top of the next's row, back to five before where it starts, and in. From the right,
     * the same the other way.
     */
    @Test
    fun an_arrow_leads_from_a_task_s_end_to_the_next_s_start() {
        val arrows = laid().arrows
        assertEquals(
            listOf(
                listOf(
                    Offset(57f, 30f),
                    Offset(62f, 30f),
                    Offset(62f, 40f),
                    Offset(52f, 40f),
                    Offset(52f, 50f),
                    Offset(57f, 50f)
                ),
                listOf(Offset(114f, 50f), Offset(119f, 50f), Offset(119f, 70f), Offset(133f, 70f))
            ),
            arrows.map { it.points }
        )
        assertEquals(listOf(5f, 5f), arrows.map { it.head })
        val back = laid(rtl = true).arrows[1].points
        assertEquals(listOf(Offset(100f, 50f), Offset(95f, 50f), Offset(95f, 70f), Offset(81f, 70f)), back)
    }

    /**
     * An arrow from a task to the one after it in the same row goes round under the row where there is no room
     * between them; from a moment it leaves at the diamond's point, and into a moment it goes to its point.
     */
    @Test
    fun an_arrow_in_a_row_goes_round_under_it_and_a_diamond_s_from_its_point() {
        val row = listOf(
            GanttTask("p", "P", day(1), day(5), row = "R"),
            GanttTask("q", "Q", day(5), day(11), after = listOf("p"), row = "R"),
            GanttTask("m", "M", day(21), day(21), after = listOf("q")),
            GanttTask("n", "N", day(1), day(1))
        )
        val laid = laid(row, IntSize(214, 74))
        // Three rows of twenty: the names take ten, the time is five in, nine and seven tenths a day.
        val under = laid.arrows[0].points
        assertEquals(listOf(Offset(54f, 10f), Offset(59f, 10f), Offset(59f, 20f)), under.take(3), "round under")
        assertEquals(listOf(Offset(49f, 20f), Offset(49f, 10f), Offset(54f, 10f)), under.drop(3))
        val into = laid.arrows[1].points
        assertEquals(Offset(112f, 10f), into.first(), "from where Q ends")
        assertEquals(Offset(204f, 30f), into.last(), "to the diamond's point, five before its moment")
        val out = laid(listOf(row[3], GanttTask("o", "O", day(11), day(21), after = listOf("n"))), IntSize(214, 54))
        assertEquals(Offset(20f, 10f), out.arrows.single().points.first(), "from the diamond's point")
    }

    /**
     * Where the next task starts just a bar's thickness after the one before it ends, the arrow turns half a bar
     * out and goes straight on in: there is room enough, if no more.
     */
    @Test
    fun an_arrow_goes_straight_in_with_just_room_enough() {
        val soon = grouped.take(2) + GanttTask("c", "C", start = day(12), end = day(21), after = listOf("b"))
        assertEquals(
            listOf(Offset(114f, 50f), Offset(119f, 50f), Offset(119f, 70f), Offset(124f, 70f)),
            laid(soon).arrows[1].points
        )
    }

    /**
     * A group of one moment has a bar a pixel wide, its points half a pixel; in rows four pixels tall, whose bars
     * are two thick, it is one thick. Its three rows, the header among them, under a box of 214 by 26: the names
     * take fourteen, the time is one in, and the moment stands at 114.
     */
    @Test
    fun a_group_of_one_moment_has_a_bar_a_pixel_wide() {
        val tasks = listOf(
            GanttTask("m", "M", start = day(5), end = day(5), group = "G"),
            GanttTask("x", "X", start = day(1), end = day(9))
        )
        assertEquals(
            listOf(
                Offset(114f, 1f),
                Offset(115f, 1f),
                Offset(115f, 2.5f),
                Offset(114.5f, 2f),
                Offset(114.5f, 2f),
                Offset(114f, 2.5f)
            ),
            laid(tasks, IntSize(214, 26)).marks.single().outline
        )
    }

    /**
     * A day of two pixels is wide enough for the weekends to be shaded: sixty-four days in 128 pixels, a name of
     * ten and a bar of fifteen, half of it at each end of the time.
     */
    @Test
    fun the_weekends_are_shaded_where_a_day_is_two_pixels_wide() {
        val long = listOf(GanttTask("l", "L", day(1), Instant.parse("2026-12-04T00:00:00Z")))
        assertEquals(9, laid(long, IntSize(154, 94), weekends = true).shades.size, "nine weekends")
    }

    /**
     * Looked at closer, the part of the time in view lies along the box the whole did, and what lies past it is cut
     * there: the later half, the eleventh to the twenty-first, is nineteen pixels a day. C, from the thirteenth,
     * starts two days in; A ends far before the box. The marks of time are of the part; today's line is drawn only
     * where it is in view, and its line of writing kept.
     */
    @Test
    fun the_part_of_the_time_in_view_lies_along_the_box() {
        val whole = laid()
        assertEquals(Rect(19f, 0f, 209f, 80f) to false, whole.window?.let { it.box to it.cut })
        val half = laid(window = 0.5f..1f)
        assertEquals(Rect(19f, 0f, 209f, 80f) to true, half.window?.let { it.box to it.cut })
        assertEquals(57f, half.tiles[2].shape?.left?.let(::tenth))
        assertEquals(209f, half.tiles[2].shape?.right?.let(::tenth))
        assertTrue(checkNotNull(half.tiles[0].shape).right < 19f, "A ends before the box")
        val marks = half.rules.filter { !it.over }.map { it.from.x }
        assertTrue(marks.isNotEmpty() && marks.all { it in 19f..209f }, "the marks of the part: $marks")
        val seen = laid(today = day(16), window = 0.5f..1f)
        assertEquals(1, seen.rules.count { it.over }, "today in view")
        val gone = laid(today = day(3), window = 0.5f..1f)
        assertEquals(0, gone.rules.count { it.over }, "today out of view")
        assertEquals(seen.tiles.first().rect.top, gone.tiles.first().rect.top, "its line of writing kept")
    }

    /**
     * The tasks of a row share it, each from halfway between where the one before it ends and where it starts, to
     * halfway to the one after it: the first from the row's start, the last to its end.
     */
    @Test
    fun the_tasks_of_a_row_share_it_halfway_between_them() {
        val shared = listOf(
            GanttTask("p", "P", day(1), day(5), row = "R"),
            GanttTask("q", "Q", day(9), day(21), row = "R"),
            GanttTask("s", "S", day(1), day(21))
        )
        // Two rows of twenty: the names take ten, the time is five in, nine and seven tenths a day.
        val tiles = laid(shared, IntSize(214, 54)).tiles
        assertEquals(Rect(0f, 0f, 73.2f, 20f), tiles[0].rect.round())
        assertEquals(Rect(73.2f, 0f, 214f, 20f), tiles[1].rect.round())
        assertEquals(Rect(0f, 20f, 214f, 40f), tiles[2].rect)
        assertEquals(listOf("R", "S"), laid(shared, IntSize(214, 54)).words.take(2).map { it.text })
    }

    /** A rectangle with its sides to a tenth. */
    private fun Rect.round(): Rect = Rect(tenth(left), tenth(top), tenth(right), tenth(bottom))

    private fun tenth(of: Float): Float = kotlin.math.round(of * 10f) / 10f

    /**
     * The weekends are shaded from the top of the rows to their foot, each from its Saturday's midnight to its
     * Monday's; with no shading asked for, or a day narrower than two pixels, there are none.
     */
    @Test
    fun the_weekends_are_shaded_down_the_rows() {
        val shades = laid(weekends = true).shades
        assertEquals(
            listOf(Rect(38f, 0f, 57f, 80f), Rect(104.5f, 0f, 123.5f, 80f), Rect(171f, 0f, 190f, 80f)),
            shades.map { it.round() }
        )
        assertTrue(laid().shades.isEmpty(), "none asked for")
        val long = listOf(GanttTask("l", "L", day(1), Instant.parse("2027-05-01T00:00:00Z")))
        assertTrue(laid(long, weekends = true).shades.isEmpty(), "two hundred days in a hundred and ninety pixels")
    }

    /**
     * A clock's weekends from one moment to another, cut to them: one that the first moment lies in, on its
     * Sunday, is the rest of it. By a clock three hours ahead of UTC, a day starts at nine the evening before.
     */
    @Test
    fun a_clock_s_weekends_are_cut_to_the_moments_asked_about() {
        val sunday = Instant.parse("2026-10-04T12:00:00Z").toEpochMilliseconds()
        val saturday = Instant.parse("2026-10-17T06:00:00Z").toEpochMilliseconds()
        assertEquals(
            listOf(sunday to ms(5), ms(10) to ms(12), ms(17) to saturday),
            ChartClock { Duration.ZERO }.weekends(sunday, saturday)
        )
        val ahead = ChartClock { 3.hours }.weekends(ms(1), ms(6))
        val nine = 3.hours.inWholeMilliseconds
        assertEquals(listOf(ms(3) - nine to ms(5) - nine), ahead)
        assertTrue(ChartClock { Duration.ZERO }.weekends(ms(5), ms(9)).isEmpty(), "a Monday to a Friday")
        assertTrue(ChartClock { Duration.ZERO }.weekends(ms(5), ms(10)).isEmpty(), "to the midnight a Saturday starts")
    }

    /**
     * The word for today stands over the rows, its middle over its line, and no further out than the box. Under
     * it the rows are sixteen and a half, their bars eight thick, the time four in: the first moment is at eighteen,
     * so the word's thirty start at three; the last at the box's end, so the word ends there. From the right, the
     * last moment is four in, and the word starts at the box's start.
     */
    @Test
    fun the_word_for_today_stays_in_the_box() {
        val word = { rtl: Boolean, at: Int -> laid(rtl = rtl, today = day(at)).words.single { it.text == "Today" } }
        assertEquals(PlacedWords("Today", 3f, 0f), word(false, 1))
        assertEquals(PlacedWords("Today", 184f, 0f), word(false, 21))
        assertEquals(PlacedWords("Today", 0f, 0f), word(true, 21))
    }
}

/** A Gantt chart's groups, rows, arrows and weekends on the screen and in pixels. */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class GanttOptionsChartTest {
    private fun day(number: Int): Instant = Instant.parse("2026-10-${number.toString().padStart(2, '0')}T00:00:00Z")

    /** Design and then Build in a group, and Launch, a moment, after Build. */
    private val plan = listOf(
        GanttTask("design", "Design", start = day(1), end = day(5), group = "Product"),
        GanttTask("build", "Build", start = day(8), end = day(15), after = listOf("design"), group = "Product"),
        GanttTask("launch", "Launch", start = day(21), end = day(21), after = listOf("build"))
    )

    @Composable
    private fun Gantt(
        of: List<GanttTask> = plan,
        width: Dp = 200.dp,
        today: Instant? = null,
        weekends: Boolean = false,
        state: ChartState = ChartState()
    ) {
        Box(Modifier.width(width)) {
            PantrixGanttChart(
                tasks = of,
                time = ChartTime(offset = { Duration.ZERO }),
                today = today,
                state = state,
                tagKey = "options",
                weekends = weekends
            )
        }
    }

    /**
     * A screen reader is told the day the chart is read at after its description, where its line is drawn, and
     * each task with its group first.
     */
    @Test
    fun a_screen_reader_is_told_today_and_each_task_s_group() = runComposeUiTest {
        var today by mutableStateOf<Instant?>(day(9))
        setContent { TestTheme { Gantt(today = today) } }
        assertEquals("Chart: Design, Build, Launch. Today: Oct 9, 2026", saidOf(PLOT))
        assertEquals("Product, Design: Oct 1, 2026 – Oct 5, 2026", saidOf("$GANTT.Task_1"))
        today = day(30)
        waitForIdle()
        assertEquals("Chart: Design, Build, Launch", saidOf(PLOT), "nothing of a day past the chart's time")
    }

    /**
     * Told no height, the chart is thirty-two dp a row, a group's header among them, and a line of writing for the
     * marks of time; with the word for today, one more.
     */
    @Test
    fun the_chart_is_as_tall_as_its_rows_and_its_lines_of_writing() = runComposeUiTest {
        var today by mutableStateOf<Instant?>(null)
        setContent { TestTheme { Gantt(today = today) } }
        val bare = boundsOf(GANTT).let { it.bottom - it.top }
        today = day(9)
        waitForIdle()
        val dated = boundsOf(GANTT).let { it.bottom - it.top }
        val line = dated - bare
        assertTrue(line > 0.dp, "a line more: $bare, $dated")
        assertEquals(32.dp * 4 + line, bare, "four rows and the marks of time")
    }

    /** With the keys, the arrows left and right go from task to task along a row they share. */
    @Test
    fun the_arrows_go_along_a_shared_row() = runComposeUiTest {
        val state = ChartState()
        val lane = listOf(
            GanttTask("p", "P", day(1), day(5), row = "Ada"),
            GanttTask("q", "Q", day(9), day(21), row = "Ada"),
            GanttTask("s", "S", day(1), day(21))
        )
        setKeyboardContent { TestTheme { Gantt(of = lane, state = state) } }
        onNodeWithTag(PLOT).requestFocus()
        onNodeWithTag(PLOT).performKeyInput { pressKey(Key.MoveHome) }
        waitForIdle()
        assertEquals(ChartSelection("p"), state.selection)
        onNodeWithTag(PLOT).performKeyInput { pressKey(Key.DirectionRight) }
        waitForIdle()
        assertEquals(ChartSelection("q"), state.selection, "along the row")
        onNodeWithTag(PLOT).performKeyInput { pressKey(Key.DirectionDown) }
        waitForIdle()
        assertEquals(ChartSelection("s"), state.selection, "and down to the next")
    }

    /**
     * The group's bar and the arrows are drawn in the colour the chart writes in, and with weekends the Saturdays
     * and Sundays are shaded faint, the colour of a heatmap's empty cell.
     */
    @Test
    fun the_group_s_bar_the_arrows_and_the_weekends_in_pixels() = runComposeUiTest {
        var weekends by mutableStateOf(false)
        setContent { ColorPage(colors = TOLD_APART) { Gantt(weekends = weekends) } }
        val ink = TOLD_APART.textSecondary
        val faint = TOLD_APART.divider.copy(alpha = 0.5f).compositeOver(COLOR_PAGE)

        fun plot(): PixelMap = onNodeWithTag(PLOT).captureToImage().toPixelMap()
        val header = headerRow()
        // Past the names' column, whose words are in the same colour.
        val past = IntRect(plot().width / 2 - 40, header.first, plot().width, header.last)
        val bar = assertNotNull(plot().boundsOf(ink, within = past), "the group's bar")
        val design = IntRect(0, header.last + 1, plot().width, header.last + 1 + header.count())
        val task = assertNotNull(plot().boundsOf(TOLD_APART.chart[0], within = design), "Design's bar")
        assertTrue(abs(bar.height - task.height) <= 2, "half a bar and its points, a bar's thickness: $bar, $task")
        val between = IntRect(plot().width / 2 - 40, header.last, plot().width, plot().height - 60)
        assertNotNull(plot().boundsOf(ink, within = between), "the arrows")
        assertNull(plot().boundsOf(faint), "no weekends")
        weekends = true
        waitForIdle()
        val shaded = assertNotNull(plot().boundsOf(faint), "the weekends")
        assertTrue(abs(shaded.top - header.first) <= 1, "from the top of the rows: $shaded")
    }

    /** The header's row, in the plot's pixels: the row over the first task's, which is in the group. */
    private fun ComposeUiTest.headerRow(): IntRange {
        val plot = boundsOf(PLOT)
        val task = boundsOf("$GANTT.Task_1")
        val top = ((task.top - plot.top).value * PIXELS).toInt()
        val tall = ((task.bottom - task.top).value * PIXELS).toInt()
        return top - tall until top
    }

    private companion object {
        const val GANTT = "Gantt_options"
        const val PLOT = "$GANTT.Plot"

        /** How many pixels the colour page has to a dp. */
        const val PIXELS = 4
    }
}
