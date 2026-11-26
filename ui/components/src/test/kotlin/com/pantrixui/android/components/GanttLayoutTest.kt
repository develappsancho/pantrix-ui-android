package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.ChartTimeUnit
import com.pantrixui.android.components.chart.cartesian.PlacedWords
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.shortenedTo
import com.pantrixui.android.components.chart.gantt.GanttModel
import com.pantrixui.android.components.chart.gantt.GanttParts
import com.pantrixui.android.components.chart.gantt.GanttTask
import com.pantrixui.android.components.chart.gantt.GanttWords
import com.pantrixui.android.components.chart.tile.TileGeometry
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.components.chart.tile.tooltipBy
import com.pantrixui.android.components.chart.time.ChartClock
import com.pantrixui.android.components.chart.time.TimeWords
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * How a Gantt chart's tasks are counted, what each is to a tooltip and a screen reader, and where they are laid
 * out: in a writing of six pixels to a letter and ten to a line, so that every place is a sum. What is written
 * beside the rows and under them stands four from them, and time is read by UTC.
 */
@RunWith(RobolectricTestRunner::class)
class GanttLayoutTest {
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

    /** Four days of design, all done; ten of building, two fifths done; and the launch, a moment. */
    private val plan = listOf(
        GanttTask("design", "Design", start = day(1), end = day(5), progress = 1f),
        GanttTask("build", "Build", start = day(5), end = day(15), progress = 0.4f),
        GanttTask("launch", "Launch", start = day(21), end = day(21))
    )

    private fun parts(
        tasks: List<GanttTask> = plan,
        names: Boolean = true,
        today: Instant? = null,
        strings: PantrixStrings = PantrixStrings.English,
        weekends: Boolean = false
    ): GanttParts {
        val model = GanttModel(tasks)
        val clock = ChartClock { Duration.ZERO }
        val time = TimeWords(clock, strings, format = null)
        val words = GanttWords(strings, time, time.unitOf(model.starts + model.ends), names, clock)
        return GanttParts(model, look, words, today?.toEpochMilliseconds(), weekends)
    }

    /** The plan in a box of 452 by 86: three rows of twenty-four, forty for the names, and twenty pixels a day. */
    private fun laid(
        rtl: Boolean = false,
        names: Boolean = true,
        today: Instant? = null
    ): TileGeometry = parts(names = names, today = today).lay(IntSize(452, 86), room(rtl))

    /**
     * A task goes from the earlier of its two moments to the later; one that ends when it starts is a moment; how
     * much of it is done is kept between nought and one; and the chart's time is from the first start to the last
     * end. Two tasks with one key are refused.
     */
    @Test
    fun a_task_goes_from_its_earlier_moment_to_its_later() {
        val backwards = GanttTask("b", "B", start = day(9), end = day(3), progress = 1.7f)
        val model = GanttModel(plan + backwards + GanttTask("n", "N", day(2), day(4), progress = Float.NaN))
        // The days of October the tasks start and end on: the first of October 2026 is day 20,727 from 1970.
        val days = model.starts.zip(model.ends).map { (start, end) ->
            listOf(start, end).map { it / 86_400_000L - 20_726L }
        }
        assertEquals(listOf(listOf(1L, 5L), listOf(5L, 15L), listOf(21L, 21L), listOf(3L, 9L), listOf(2L, 4L)), days)
        assertEquals(day(1).toEpochMilliseconds() to day(21).toEpochMilliseconds(), model.from to model.to)
        assertEquals(listOf(false, false, true, false, false), (0..4).map(model::isMoment))
        assertEquals(listOf(1f, 0.4f, null, 1f, null), (0..4).map(model::doneOf))
        assertEquals(0f, GanttModel(listOf(GanttTask("a", "A", day(1), day(2), progress = -3f))).doneOf(0))
        assertEquals(listOf(4.0, 10.0, 0.0, 6.0, 2.0), (0..4).map(model::daysOf))
        val half = GanttTask("a", "A", day(1), Instant.parse("2026-10-01T12:00:00Z"))
        assertEquals(0.5, GanttModel(listOf(half)).daysOf(0))
        assertEquals(listOf(0, 2, 3, -1, -1), listOf<Any?>("design", "launch", "b", "x", null).map(model::indexOf))
        val none = GanttModel(emptyList())
        assertNull(none.from)
        assertNull(none.to)
        val refused = assertFailsWith<IllegalArgumentException> { GanttModel(plan + plan[1]) }
        assertTrue("[build]" in refused.message.orEmpty(), "the refusal names the key: ${refused.message}")
    }

    /**
     * Each task has a row, which it is pointed at by, and in it a bar from its start to its end, half as thick as
     * the row; a task that is a moment has a diamond at it. Time keeps half a bar from the names and from the far
     * side.
     */
    @Test
    fun a_task_is_a_bar_in_its_row_from_its_start_to_its_end() {
        val tiles = laid().tiles
        val rows = listOf(Rect(0f, 0f, 452f, 24f), Rect(0f, 24f, 452f, 48f), Rect(0f, 48f, 452f, 72f))
        assertEquals(rows, tiles.map { it.rect })
        assertEquals(listOf(0, 1, 2), tiles.map { it.index })
        assertEquals(listOf(Rect(46f, 6f, 126f, 18f), Rect(126f, 30f, 326f, 42f), null), tiles.map { it.shape })
        assertEquals(listOf(1f, 0.4f, 1f), tiles.map { it.share })
        assertEquals(listOf(Rect(46f, 6f, 126f, 18f), Rect(126f, 30f, 326f, 42f), rows[2]), tiles.map { it.drawn })
        val diamond = listOf(Offset(446f, 54f), Offset(452f, 60f), Offset(446f, 66f), Offset(440f, 60f))
        assertEquals(listOf(emptyList(), emptyList(), diamond), tiles.map { it.outline })
        assertTrue(tiles.all { it.color == Color.Blue && it.lines.isEmpty() }, "one series, in its first colour")
        // Laid out from the right, time runs from the right and the names stand there.
        val mirrored = laid(rtl = true).tiles
        assertEquals(listOf(Rect(326f, 6f, 406f, 18f), Rect(126f, 30f, 326f, 42f), null), mirrored.map { it.shape })
        assertEquals(Offset(6f, 54f), mirrored[2].outline.first())
        assertEquals(rows, mirrored.map { it.rect })
        // With no names the bars have the box, less the half bar at each end: twenty-two pixels a day.
        val bare = laid(names = false)
        assertEquals(listOf(Rect(6f, 6f, 94f, 18f), Rect(94f, 30f, 314f, 42f), null), bare.tiles.map { it.shape })
        assertTrue(bare.words.none { it.text in plan.map { task -> task.name } }, "no names: ${bare.words}")
        // A task that says nothing of how far it is has its whole bar in full colour.
        val unsaid = parts(listOf(GanttTask("u", "U", start = day(1), end = day(3)))).lay(IntSize(452, 86), room())
        assertEquals(1f, unsaid.tiles.single().share)
        // A task's own colour, and a bar a pixel long at the least for a task of next to no time.
        val short = GanttTask("s", "S", start = day(1), end = Instant.parse("2026-10-01T00:00:01Z"), color = Color.Red)
        val own = parts(listOf(short, plan[1])).lay(IntSize(452, 86), room()).tiles.first()
        assertEquals(Color.Red, own.color)
        assertEquals(1f, own.drawn.width)
    }

    /**
     * A bar is no thicker than a line and a half of writing, however tall its row; and in a row lower than two
     * pixels it is a pixel thick.
     */
    @Test
    fun a_bar_is_no_thicker_than_a_line_and_a_half() {
        val tall = parts().lay(IntSize(452, 314), room()).tiles
        assertEquals(Rect(0f, 0f, 452f, 100f), tall[0].rect)
        // Fifteen thick about the row's middle, which is fifty: from forty-two and a half, laid on a whole pixel.
        assertEquals(43f to 58f, tall[0].drawn.let { it.top to it.bottom })
        val low = parts().lay(IntSize(452, 17), room()).tiles
        assertEquals(1f, low[0].drawn.height)
        // A box with no room for the rows has rows of no height, and a bar a pixel thick in each.
        val none = parts().lay(IntSize(452, 10), room()).tiles
        assertEquals(listOf(0f, 0f, 0f), none.map { it.rect.height })
    }

    /**
     * The names stand in a column where lines start, each halfway up its row; a name too long for the column,
     * which is no wider than two fifths of the box, is cut short with three dots.
     */
    @Test
    fun the_names_stand_in_a_column_where_lines_start() {
        val names = laid().words.take(3)
        val halfway = listOf("Design" to 7f, "Build" to 31f, "Launch" to 55f)
        assertEquals(halfway.map { (name, y) -> PlacedWords(name, 0f, y) }, names)
        val mirrored = laid(rtl = true).words.filter { it.y < 72f }
        assertEquals(listOf(416f, 422f, 416f), mirrored.map { it.x })
        // A name of a hundred letters: the column is two fifths of 452, which is 180.8, and twenty-nine letters
        // and the dots are 180.
        val long = plan.take(2) + GanttTask("long", "N".repeat(100), day(7), day(9))
        val cut = parts(long).lay(IntSize(452, 86), room())
        assertEquals("N".repeat(29) + "\u2026", cut.words[2].text)
        assertEquals(listOf("Design", "Build"), cut.words.take(2).map { it.text })
        // The bars begin past the column, its gap and the half bar: 180.8 and four and six.
        assertEquals(191f, cut.tiles[0].drawn.left)
        assertEquals("Deplo\u2026", room().shortened("Deployment", 40f))
        assertEquals("Deployment", room().shortened("Deployment", 60f))
        assertEquals("Go\u2026", room().shortened("Go live now", 24f))
        assertEquals("G\u2026", room().shortened("Go live now", 12f))
        assertEquals(null, room().shortened("Go live now", 11f))
        assertEquals("", room().shortened("", 0f))
        // A letter written with two halves is kept whole or left out, never cut between them.
        assertEquals("ab\u2026", room().shortened("ab\uD83D\uDE00cd", 24f))
        assertEquals(null, room().shortened("\uD83D\uDE00b", 6f))
        // Where the three dots are narrower than a letter, all but the last letter can be kept.
        val narrow: (String) -> Float = { text -> text.sumOf { if (it == '\u2026') 2.0 else 6.0 }.toFloat() }
        assertEquals("Deploymen\u2026", shortenedTo("Deployment", 58f, narrow))
    }

    /**
     * Under the rows stand the marks of the time, of the finest step whose marks have room: every second day
     * here, each written under where it stands, with a line up the rows at it. A mark that would stand on the one
     * before it once it is moved into the box is left out.
     */
    @Test
    fun the_time_is_marked_under_the_rows() {
        val geometry = laid()
        val marks = geometry.words.drop(3)
        assertEquals((1..19 step 2).map { "Oct $it" }, marks.map { it.text })
        assertTrue(marks.all { it.y == 76f }, "four under the rows: $marks")
        assertEquals(listOf(31f, 71f, 111f, 151f, 191f, 228f, 268f, 308f, 348f, 388f), marks.map { it.x })
        val lines = geometry.rules
        assertEquals((0..10).map { 46f + it * 40f }, lines.map { it.from.x })
        assertTrue(lines.all { it.from.x == it.to.x && it.from.y == 0f && it.to.y == 72f && !it.over }, "up the rows")
        // Laid out from the right the marks run from the right, and are written from the left all the same.
        val mirrored = laid(rtl = true)
        assertEquals((0..10).map { 406f - it * 40f }, mirrored.rules.map { it.from.x })
        val written = mirrored.words.filter { it.y == 76f }
        assertEquals(written.sortedBy { it.x }, written)
        assertEquals("Oct 21", written.first().text)
        // Eight days at forty pixels each, with no names: the first mark's label is moved in to the box's start
        // and the last to its end, and each leaves the one next to it no room: that one is left out.
        val week = listOf(GanttTask("w", "W", start = day(1), end = day(9)))
        val moved = parts(week, names = false).lay(IntSize(332, 38), room())
        assertEquals(listOf(1, 3, 4, 5, 6, 7, 8).map { "Oct $it" }, moved.words.map { it.text })
        assertEquals(listOf(0f, 71f, 111f, 151f, 191f, 231f, 271f), moved.words.map { it.x })
        assertEquals(9, moved.rules.size)
        // A box too narrow for a mark of any step has none, and no lines.
        val narrow = parts(names = false).lay(IntSize(30, 86), room())
        assertTrue(narrow.rules.isEmpty() && narrow.words.isEmpty(), "no marks: ${narrow.words}")
    }

    /**
     * Where the chart is read at a moment of its time, a line is drawn over the bars at it, and the word for today
     * over the rows, its middle over the line, on a line of writing and its gap that the rows move down for: they
     * start fourteen down, a third of fifty-eight each, their bars ten thick and the time five in from each side,
     * twenty pixels and a tenth a day. At a moment before the first task or after the last there is neither.
     */
    @Test
    fun a_line_is_drawn_at_the_moment_the_chart_is_read_at() {
        val noon = Instant.parse("2026-10-09T12:00:00Z")
        val laid = laid(today = noon)
        val over = laid.rules.single { it.over }
        assertEquals(listOf(14f, 72f), listOf(over.from.y, over.to.y))
        assertEquals(215.85f, over.from.x, 0.01f)
        val word = laid.words.single { it.text == "Today" }
        assertEquals(listOf(200.85f, 0f), listOf(word.x, word.y).map { (it * 100).roundToInt() / 100f })
        assertEquals(11, laid.rules.count { !it.over })
        assertEquals(14f, laid.tiles.first().rect.top, "the rows under it")
        val ends = listOf(day(1), day(21)).map { laid(today = it).rules.single { rule -> rule.over }.from.x }
        assertEquals(listOf(45f, 447f), ends)
        assertTrue(laid(today = day(22)).words.none { it.text == "Today" })
        assertTrue(laid(today = day(22)).rules.none { it.over })
        assertTrue(laid(today = Instant.parse("2026-09-30T23:59:59Z")).rules.none { it.over })
        assertTrue(laid().rules.none { it.over })
    }

    /**
     * A task is handed over with how many days it takes, and written as its start and its end with a dash between
     * them, or as its one moment, with how much of it is done after it. A screen reader is told the same.
     */
    @Test
    fun a_task_is_told_with_when_it_starts_and_ends() {
        val told = parts()
        val text = "Oct 5, 2026 \u2013 Oct 15, 2026 (40%)"
        assertEquals(ChartPoint("build", "Build", "build", "Build", 10.0, text, Color.Blue), told.pointAt(1))
        assertEquals("Oct 1, 2026 \u2013 Oct 5, 2026 (100%)", told.textOf(0))
        assertEquals("Oct 21, 2026", told.textOf(2))
        assertEquals("Build: $text", told.said(1))
        assertEquals("Launch: Oct 21, 2026", told.said(2))
        assertNull(told.pointAt(3))
        assertNull(told.said(-1))
        assertNull(told.headingOf(1))
        assertEquals(listOf(0, 1, 2), told.indexes)
        assertEquals("build" to ChartSelection("build"), told.reported(1) to told.selectionOf(1))
        assertEquals(listOf(1, -1, -1), listOf(ChartSelection("build"), ChartSelection("x"), null).map(told::indexOf))
        // In the theme's language, and down to what tells the chart's moments apart: here a time of day.
        val shift = Instant.parse("2026-10-01T09:30:00Z") to Instant.parse("2026-10-01T17:00:00Z")
        val hours = listOf(GanttTask("a", "A", shift.first, shift.second))
        val turkish = parts(hours, strings = PantrixStrings.Turkish)
        assertEquals("1 Eki 2026 09:30 \u2013 1 Eki 2026 17:00", turkish.textOf(0))
        assertEquals(ChartTimeUnit.Minute, parts(hours).words.unit)
        assertEquals(ChartTimeUnit.Day, parts().words.unit)
        val own = GanttTask("o", "O", day(1), day(2), color = Color.Green)
        val coloured = parts(listOf(own, plan[0]))
        assertEquals(listOf(Color.Green, Color.Blue), listOf(coloured.colorOf(0), coloured.colorOf(1)))
    }

    /**
     * A chart with no tasks, or no box, has nothing; and one moment alone stands in the middle of the chart's
     * time, which has no length.
     */
    @Test
    fun a_chart_with_no_tasks_has_nothing() {
        assertTrue(parts(emptyList()).lay(IntSize(452, 86), room()).tiles.isEmpty())
        assertTrue(parts().lay(IntSize(0, 86), room()).tiles.isEmpty())
        assertTrue(parts().lay(IntSize(452, 0), room()).tiles.isEmpty())
        val alone = parts(listOf(plan[2]), names = false).lay(IntSize(412, 38), room())
        // One row of twenty-four: a bar would be twelve thick, the time keeps six from each end, and its middle
        // is at two hundred and six.
        assertEquals(Offset(206f, 6f), alone.tiles.single().outline.first())
        assertEquals(listOf("Oct 21, 2026"), alone.words.map { it.text })
        assertEquals(listOf(206f), alone.rules.map { it.from.x })
    }

    /**
     * The tooltip of a task stands over its bar or under it, by the bar and not by the row; that of a moment
     * beside its diamond.
     */
    @Test
    fun the_tooltip_stands_by_the_bar() {
        val tiles = laid().tiles
        val card = IntSize(80, 20)
        val box = IntSize(452, 86)
        assertEquals(IntOffset(186, 6), tooltipBy(card, tiles[1], gap = 4, canvas = box, rtl = false))
        assertEquals(IntOffset(46, 22), tooltipBy(card, tiles[0], gap = 4, canvas = box, rtl = false))
        assertEquals(IntOffset(356, 50), tooltipBy(card, tiles[2], gap = 4, canvas = box, rtl = false))
        assertEquals(IntOffset(356, 50), tooltipBy(card, tiles[2], gap = 4, canvas = box, rtl = true))
    }

    /** Two tasks built alike are one; each thing one is built from tells it from another. */
    @Test
    fun a_task_is_what_it_was_built_from() {
        val one = GanttTask("a", "A", day(1), day(2), progress = 0.5f)
        assertEquals(one, GanttTask("a", "A", day(1), day(2), progress = 0.5f))
        assertEquals(one.hashCode(), GanttTask("a", "A", day(1), day(2), progress = 0.5f).hashCode())
        val others = listOf(
            GanttTask("b", "A", day(1), day(2), progress = 0.5f),
            GanttTask("a", "B", day(1), day(2), progress = 0.5f),
            GanttTask("a", "A", day(3), day(2), progress = 0.5f),
            GanttTask("a", "A", day(1), day(3), progress = 0.5f),
            GanttTask("a", "A", day(1), day(2), progress = 0.6f),
            GanttTask("a", "A", day(1), day(2)),
            GanttTask("a", "A", day(1), day(2), progress = 0.5f, color = Color.Red)
        )
        others.forEach { assertNotEquals(one, it) }
        assertEquals("GanttTask(key=a, name=A, start=2026-10-01T00:00:00Z, end=2026-10-02T00:00:00Z)", one.toString())
    }
}
