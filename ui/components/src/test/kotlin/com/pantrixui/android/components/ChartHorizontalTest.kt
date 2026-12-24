package com.pantrixui.android.components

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
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.bar.PantrixBarChart
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.CandlestickSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartMark
import com.pantrixui.android.components.chart.cartesian.ChartOrientation
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.RangeKind
import com.pantrixui.android.components.chart.cartesian.RangeSeries
import com.pantrixui.android.components.chart.cartesian.WaterfallSeries
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartDataLabelPosition
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartTooltip
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A chart whose places go down its side: its bars, which go along from the side lines start at, its rows, what
 * points at them and the keys that go along them, its values written upright, and its marks across it.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartHorizontalTest {
    private val first = TOLD_APART.chart[0]
    private val ink = TOLD_APART.textSecondary

    /** Four places of one series of bars, 100, 300, 200 and 400, written at their ends where [labels] say. */
    private fun bars(labels: ChartDataLabels? = null): List<ChartSeries> {
        val rows = listOf(100, 300, 200, 400).withIndex().toList()
        return listOf(BarSeries("a", "A", rows, { "P${it.index}" }, { it.value }, labels = labels))
    }

    /** A horizontal chart of the tests' size, its values from nought to four hundred with no grid. */
    @Composable
    private fun Across(
        series: List<ChartSeries> = bars(),
        marks: List<ChartMark> = emptyList(),
        tooltip: ChartTooltip? = null,
        state: ChartState = ChartState(),
        onSelect: ((ChartPoint) -> Unit)? = null,
        colors: ChartColors? = null
    ) {
        Visits(
            series = series,
            modifier = Modifier.height(TALL),
            width = WIDE,
            yAxis = ChartAxis(min = 0.0, max = 400.0, grid = false),
            marks = marks,
            orientation = ChartOrientation.Horizontal,
            legend = null,
            tooltip = tooltip,
            state = state,
            onSelect = onSelect,
            colors = colors
        )
    }

    /**
     * The places go down the chart, the first at the top, each a row as wide as the plot; a bar goes along its row
     * from the side lines start at, as long as its value is of the axis, in the middle of the row. Laid out from the
     * right, it goes from the right.
     */
    @Test
    fun horizontal_bars_go_along_from_the_side_lines_start_at() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            ColorPage(colors = TOLD_APART) {
                CompositionLocalProvider(LocalLayoutDirection provides direction) { Across() }
            }
        }
        listOf(LayoutDirection.Ltr, LayoutDirection.Rtl).forEach { way ->
            direction = way
            waitForIdle()
            val drawn = plot()
            val rows = (1..4).map { row(it) }
            assertTrue(rows.zipWithNext().all { (one, next) -> one.bottom <= next.top + 1 }, "down the chart: $rows")
            listOf(100, 300, 200, 400).forEachIndexed { index, value ->
                val row = rows[index]
                val bar = assertNotNull(drawn.boundsOf(first, within = row), "the bar of place $index, $way")
                val long = row.width * value / AXIS_TOP
                assertTrue(abs(bar.width - long) <= 2, "as long as $value of 400: $bar in $row, $way")
                val start = if (way == LayoutDirection.Rtl) row.right - bar.right else bar.left - row.left
                assertTrue(start in 0..1, "from the side lines start at: $bar in $row, $way")
                assertTrue(abs(bar.center.y - row.center.y) <= 1, "in the middle of its row: $bar in $row")
                assertTrue(bar.height < row.height, "thinner than its row: $bar in $row")
            }
        }
    }

    /** A pointer over a row points at its place, and the tooltip stands under the row. */
    @Test
    fun a_pointer_over_a_row_points_at_its_place() = runComposeUiTest {
        val state = ChartState()
        setContent {
            TestTheme { Across(tooltip = ChartTooltip(), state = state) }
        }
        val plot = boundsOf(CHART_PLOT)
        val third = boundsOf(chartPlace(3))
        val middle = (third.top + third.bottom) / 2
        val at = with(density) {
            Offset(((third.left + third.right) / 2 - plot.left).toPx(), (middle - plot.top).toPx())
        }
        onNodeWithTag(CHART_PLOT).performMouseInput { moveTo(at) }
        waitForIdle()
        assertEquals(ChartSelection("P2"), state.selection)
        val card = boundsOf(CHART_TOOLTIP)
        assertTrue(card.top > middle, "under the row it is of: $card, $third")
        assertTrue(card.right <= boundsOf(CHART).right + 1.dp, "inside the chart: $card")
    }

    /** A press on a row hands the value of its place on. */
    @Test
    fun a_press_on_a_row_hands_its_place_on() = runComposeUiTest {
        val pressed = mutableListOf<ChartPoint>()
        setContent {
            TestTheme {
                Across(tooltip = ChartTooltip(), onSelect = { pressed += it })
            }
        }
        val plot = boundsOf(CHART_PLOT)
        val second = boundsOf(chartPlace(2))
        val at = with(density) {
            val across = (second.left + second.right) / 2 - plot.left
            val down = (second.top + second.bottom) / 2 - plot.top
            Offset(across.toPx(), down.toPx())
        }
        onNodeWithTag(CHART_PLOT).performMouseInput { click(at) }
        waitForIdle()
        assertEquals("P1" to 300.0, pressed.single().let { it.x to it.value })
    }

    /**
     * Down and up go along the places, and the arrows along the chart to the next value the way the values go and
     * back where the series are told apart: from the right, the other way about.
     */
    @Test
    fun the_arrows_go_down_the_places_and_along_the_values() = runComposeUiTest {
        val state = ChartState()
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setKeyboardContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Across(series = visitBars(), tooltip = ChartTooltip(shared = false), state = state)
                }
            }
        }
        onNodeWithTag(CHART_PLOT).requestFocus()
        press(Key.DirectionDown)
        assertEquals(ChartSelection("Jan", "desktop"), state.selection)
        press(Key.DirectionDown)
        assertEquals(ChartSelection("Feb", "desktop"), state.selection)
        press(Key.DirectionUp)
        assertEquals(ChartSelection("Jan", "desktop"), state.selection)
        press(Key.DirectionLeft)
        assertEquals(ChartSelection("Jan", "mobile"), state.selection, "the lower value, towards the start")
        press(Key.DirectionRight)
        assertEquals(ChartSelection("Jan", "desktop"), state.selection, "and the higher")
        direction = LayoutDirection.Rtl
        waitForIdle()
        press(Key.DirectionRight)
        assertEquals(ChartSelection("Jan", "mobile"), state.selection, "from the right, the lower is right")
        press(Key.DirectionLeft)
        assertEquals(ChartSelection("Jan", "desktop"), state.selection)
        press(Key.DirectionDown)
        assertEquals(ChartSelection("Feb", "desktop"), state.selection, "down is down from the right too")
    }

    /**
     * The value of a bar is written past its end, upright: wider than it is tall; that of the longest too, in the
     * room the chart keeps past the plot's end for it.
     */
    @Test
    fun a_horizontal_chart_writes_its_values_upright_past_the_bars() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Across(series = bars(ChartDataLabels())) } }
        val drawn = plot()
        listOf(1, 4).forEach { number ->
            val row = row(number)
            val bar = assertNotNull(drawn.boundsOf(first, within = row))
            val past = IntRect(bar.right, row.top, drawn.width, row.bottom)
            val written = assertNotNull(drawn.boundsOf(ink, within = past), "no value past the bar of place $number")
            assertTrue(written.left > bar.right, "past the bar's end: $written, $bar")
            assertTrue(written.width > written.height, "upright, wider than it is tall: $written")
            assertTrue(abs(written.center.y - row.center.y) <= 2, "in the middle of the row: $written in $row")
        }
    }

    /**
     * The chart keeps room past its longest bar for the widest of what it writes there, wider than its axis' values:
     * the value of the longest bar, written where there is room or always outside it, and the total of the longest
     * stack, is written past it all the same.
     */
    @Test
    fun what_is_wider_than_the_axis_is_written_past_the_longest_bar() = runComposeUiTest {
        val format = { value: Double -> "${value.toInt()} a day" }
        val labels = ChartDataLabels(format = format)
        val halves = listOf(50, 150, 100, 200).withIndex().toList()
        val totals = ChartDataLabels(format = format, total = true)
        val stack = listOf("a", "b").map { key ->
            BarSeries(key, key, halves, { "P${it.index}" }, { it.value }, stack = "s", labels = totals)
        }
        val outside = ChartDataLabels(format = format, position = ChartDataLabelPosition.Outside)
        var series by mutableStateOf(bars(labels))
        setContent { ColorPage(colors = TOLD_APART) { Across(series = series) } }
        listOf(bars(labels), bars(outside), stack).forEach { shown ->
            series = shown
            waitForIdle()
            val drawn = plot()
            val row = row(4)
            val bar = assertNotNull(drawn.boundsOf(first, within = row))
            val past = IntRect(bar.right + 1, row.top, drawn.width, row.bottom)
            val written = assertNotNull(drawn.boundsOf(ink, within = past), "nothing past the longest bar: $bar")
            // Nine letters: wider than "400", which a value of the axis takes.
            assertTrue(written.width > 4 * written.height, "the whole of it: $written")
        }
    }

    /**
     * Only what is written is kept room for: a series that writes no values takes none past the longest bar, and a
     * chart whose other series writes as narrow values as its one that does has its rows as long.
     */
    @Test
    fun a_series_that_writes_no_values_keeps_no_room_for_them() = runComposeUiTest {
        val narrow = ChartDataLabels(format = { "x" })
        val rows = listOf(100, 300, 200, 400).withIndex().toList()

        fun series(first: ChartDataLabels?): List<ChartSeries> = listOf(
            BarSeries("a", "A", rows, { "P${it.index}" }, { it.value }, labels = first),
            BarSeries("b", "B", rows, { "P${it.index}" }, { it.value / 2 }, labels = narrow)
        )
        var shown by mutableStateOf(series(null))
        setContent { ColorPage(colors = TOLD_APART) { Across(series = shown) } }
        val alone = row(1).width
        shown = series(narrow)
        waitForIdle()
        assertEquals(row(1).width, alone, "rows as long with both writing one letter")
    }

    /**
     * A line at a value stands up the chart, across all its rows, where the value is along it; its words beside it,
     * after it the way the values go, at the foot of the plot as a line's words are at the end of its line.
     */
    @Test
    fun a_line_at_a_value_stands_across_the_rows() = runComposeUiTest {
        val mark = TOLD_APART.chart[2]
        val line = ChartReferenceLine(y = 200, label = "Target", color = mark, dash = ChartDash.Solid)
        setContent { ColorPage(colors = TOLD_APART) { Across(marks = listOf(line)) } }
        val drawn = plot()
        val top = row(1)
        val foot = row(4)
        val seen = assertNotNull(drawn.boundsOf(mark), "no line")
        assertTrue(seen.width <= 2 * PIXELS, "a line, a few pixels wide: $seen")
        assertTrue(seen.top <= top.top + 1 && seen.bottom >= foot.bottom - 1, "across all the rows: $seen, $top, $foot")
        assertTrue(abs(seen.center.x - top.center.x) <= 2, "at 200 of 400, halfway along: $seen in $top")
        val words = assertNotNull(drawn.boundsOf(ink, within = IntRect(seen.right, top.top, top.right, foot.bottom)))
        assertTrue(words.width > words.height, "upright: $words")
        // Half a label's gap, four dp, and the letters' own room in their box.
        assertTrue(words.left - seen.right in PIXELS..6 * PIXELS, "a gap after the line: $words, $seen")
        assertTrue(abs(words.bottom - foot.bottom) <= 6 * PIXELS, "at the plot's foot: $words, $foot")
    }

    /**
     * The short bar chart lays its places down the chart where it is horizontal, each a row as wide as the plot, and
     * along its foot otherwise, each a column as tall as it.
     */
    @Test
    fun the_short_bar_chart_lays_its_places_down_where_it_is_horizontal() = runComposeUiTest {
        var horizontal by mutableStateOf(true)
        setContent {
            TestTheme {
                Box(Modifier.width(WIDE)) {
                    PantrixBarChart(
                        data = listOf(1, 2, 3),
                        x = { it },
                        values = listOf(ChartValue<Int>("v", "V") { it * 100 }),
                        modifier = Modifier.height(TALL),
                        orientation = if (horizontal) ChartOrientation.Horizontal else ChartOrientation.Vertical,
                        tagKey = "visits"
                    )
                }
            }
        }
        val rows = (1..3).map { boundsOf(chartPlace(it)) }
        assertTrue(rows.all { it.right - it.left > it.bottom - it.top }, "rows: $rows")
        assertTrue(rows.zipWithNext().all { (one, next) -> one.top < next.top }, "down the chart: $rows")
        horizontal = false
        waitForIdle()
        val columns = (1..3).map { boundsOf(chartPlace(it)) }
        assertTrue(columns.all { it.bottom - it.top > it.right - it.left }, "columns: $columns")
        assertTrue(columns.zipWithNext().all { (one, next) -> one.left < next.left }, "along the chart: $columns")
    }

    /**
     * A line in a horizontal chart goes down through its places, from the plot's top to its foot, each point as far
     * along it as its value is of the axis, with its mark there.
     */
    @Test
    fun a_line_goes_down_through_its_places() = runComposeUiTest {
        val values = listOf(100, 300, 200, 400)
        val rows = values.withIndex().toList()
        val line = LineSeries("a", "A", rows, { "P${it.index}" }, { it.value }, marker = ChartMarker.Circle)
        setContent { ColorPage(colors = TOLD_APART) { Across(series = listOf(line)) } }
        val drawn = plot()
        // Points stand from the plot's top to its foot, the way rows of a quarter of it each would have them.
        val top = row(1).top
        val foot = row(4).bottom
        values.forEachIndexed { index, value ->
            val row = row(index + 1)
            val x = row.left + row.width * value / AXIS_TOP
            val y = top + (foot - top) * index / (values.size - 1)
            assertClose(first, drawn[x.coerceAtMost(drawn.width - 1), y], "the point of place $index at $value")
            // Across from its mark, where the line does not pass, the page.
            val clear = if (value > AXIS_TOP / 2) row.left + 4 * PIXELS else row.right - 4 * PIXELS
            assertClose(COLOR_PAGE, drawn[clear, y], "away from the point of place $index")
        }
    }

    /** A range of bars goes along its row from its lower value to its higher, each as far as it is of the axis. */
    @Test
    fun a_range_goes_along_its_row_from_its_lower_value_to_its_higher() = runComposeUiTest {
        val spans = listOf(100 to 300, 50 to 200, 250 to 400, 0 to 100).withIndex().toList()
        val range = RangeSeries(
            key = "r",
            name = "R",
            data = spans,
            x = { "P${it.index}" },
            low = { it.value.first },
            high = { it.value.second },
            kind = RangeKind.Bar
        )
        setContent { ColorPage(colors = TOLD_APART) { Across(series = listOf(range)) } }
        val drawn = plot()
        spans.forEach { (index, span) ->
            val row = row(index + 1)
            val bar = assertNotNull(drawn.boundsOf(first, within = row), "the range of place $index")
            assertAlong(span.first, bar.left, row, "from ${span.first}: $bar")
            assertAlong(span.second, bar.right, row, "to ${span.second}: $bar")
        }
    }

    /**
     * Each step of a waterfall goes along its row from where the one over it ended, in the colour of what it adds or
     * takes away; a total from nought.
     */
    @Test
    fun a_waterfall_steps_along_from_the_row_over_it() = runComposeUiTest {
        val amounts = listOf(100, 200, -150, null).withIndex().toList()
        val steps = WaterfallSeries("w", "W", amounts, { "P${it.index}" }, { it.value }, { it.value == null })
        val colors = ChartColors(rising = OWN_BROWN, falling = OWN_PINK)
        setContent { ColorPage(colors = TOLD_APART) { Across(series = listOf(steps), colors = colors) } }
        val drawn = plot()
        // From and to along the axis, and the colour, of each step: up, up, down, and the total.
        val bars = listOf(Triple(0, 100, OWN_BROWN), Triple(100, 300, OWN_BROWN), Triple(150, 300, OWN_PINK))
        (bars + Triple(0, 150, first)).forEachIndexed { index, (from, to, color) ->
            val row = row(index + 1)
            val bar = assertNotNull(drawn.boundsOf(color, within = row), "the step of place $index")
            assertAlong(from, bar.left, row, "from $from: $bar")
            assertAlong(to, bar.right, row, "to $to: $bar")
        }
    }

    /**
     * A candle goes along its row: its wick from its lowest value to its highest, and its body, thicker, from its
     * opening to its close, in the colour of a rise or a fall.
     */
    @Test
    fun a_candle_lies_along_its_row() = runComposeUiTest {
        val days = listOf(listOf(100, 360, 60, 300), listOf(300, 320, 80, 100)).withIndex().toList()
        val candles = CandlestickSeries(
            key = "c",
            name = "C",
            data = days,
            x = { "P${it.index}" },
            open = { it.value[0] },
            high = { it.value[1] },
            low = { it.value[2] },
            close = { it.value[3] }
        )
        val colors = ChartColors(rising = OWN_BROWN, falling = OWN_PINK)
        setContent { ColorPage(colors = TOLD_APART) { Across(series = listOf(candles), colors = colors) } }
        val drawn = plot()
        listOf(OWN_BROWN, OWN_PINK).forEachIndexed { index, color ->
            @Suppress("DestructuringDeclarationWithTooManyEntries") // A candle's four values, by name.
                val (open, high, low, close) = days[index].value
            val row = row(index + 1)
            val whole = assertNotNull(drawn.boundsOf(color, within = row), "the candle of place $index")
            assertAlong(low, whole.left, row, "the wick from $low: $whole")
            assertAlong(high, whole.right, row, "to $high: $whole")
            val thick = { at: Int ->
                val x = row.left + row.width * at / AXIS_TOP
                drawn.boundsOf(color, within = IntRect(x, row.top, x + 1, row.bottom))?.height ?: 0
            }
            val body = thick((open + close) / 2)
            assertTrue(body > 2 * thick((low + minOf(open, close)) / 2), "a body thicker than the wick: $body")
            assertTrue(thick((maxOf(open, close) + high) / 2) in 1 until body, "and the wick past it")
        }
    }

    private fun ComposeUiTest.plot(): PixelMap = drawnAs(CHART_PLOT)

    /** That [edge] stands as far along [row] as [value] is of the axis, to two pixels. */
    private fun assertAlong(
        value: Int,
        edge: Int,
        row: IntRect,
        message: String
    ) {
        assertTrue(abs(edge - (row.left + row.width * value / AXIS_TOP)) <= 2, "$message in $row")
    }

    private fun ComposeUiTest.press(key: Key) {
        onNodeWithTag(CHART_PLOT).performKeyInput { pressKey(key) }
        waitForIdle()
    }

    /** The row of the place [number], in the plot's pixels: its strip. */
    private fun ComposeUiTest.row(number: Int): IntRect {
        val plot = boundsOf(CHART_PLOT)
        val strip = boundsOf(chartPlace(number))
        return IntRect(
            left = ((strip.left - plot.left).value * PIXELS).roundToInt(),
            top = ((strip.top - plot.top).value * PIXELS).roundToInt(),
            right = ((strip.right - plot.left).value * PIXELS).roundToInt(),
            bottom = ((strip.bottom - plot.top).value * PIXELS).roundToInt()
        )
    }

    private companion object {
        /** How many pixels the colour page has to a dp, and a chart that fits it. */
        const val PIXELS = 4
        val WIDE = 200.dp
        val TALL = 150.dp

        /** The tests' axis goes to four hundred. */
        const val AXIS_TOP = 400
    }
}
