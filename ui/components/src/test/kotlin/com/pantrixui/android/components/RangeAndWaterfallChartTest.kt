package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartOrientation
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.RangeKind
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.range.PantrixRangeChart
import com.pantrixui.android.components.chart.waterfall.PantrixWaterfallChart
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * The two short charts of one series: each is the chart it says it is, with what it is given handed on to it, and
 * tagged and told as that chart.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class RangeAndWaterfallChartTest {
    /** A day: its name, and the coldest and the warmest it was. */
    private class Day(
        val name: String,
        val coldest: Int,
        val warmest: Int
    )

    private val days = listOf(Day("Mon", 100, 300), Day("Tue", 150, 250), Day("Wed", 100, 300))

    /** A move of cash: its name, its amount, and whether it is a total. */
    private class Move(
        val name: String,
        val amount: Int?,
        val total: Boolean = false
    )

    private val moves = listOf(Move("In", 200), Move("Out", -100), Move("Close", null, total = true))

    /**
     * A range chart is a chart of one range, with the key `range` and the name it is given: it is tagged as a chart,
     * told by its name where it has no description, has no legend, and hands a press both values.
     */
    @Test
    fun a_range_chart_is_a_chart_of_one_range() = runComposeUiTest {
        val pressed = mutableListOf<ChartPoint>()
        val state = ChartState()
        setContent {
            TestTheme {
                Box(Modifier.width(CHART_WIDTH)) {
                    PantrixRangeChart(
                        data = days,
                        x = { it.name },
                        low = { it.coldest },
                        high = { it.warmest },
                        name = "Temperature",
                        state = state,
                        onSelect = { pressed += it },
                        tagKey = "visits"
                    )
                }
            }
        }
        onNodeWithTag(CHART).assertExists()
        assertEquals("Chart: Temperature", saidOf(CHART_PLOT))
        assertEquals("Tue: 150 – 250", saidOf(chartPlace(2)))
        onNodeWithTag(chartLegend("range")).assertDoesNotExist()
        onNodeWithTag(CHART_PLOT).performMouseInput { click(overPlace(2)) }
        waitForIdle()
        assertEquals(listOf("Tue", "Temperature", "150 – 250"), tooltipTexts())
        assertEquals(ChartSelection("Tue"), state.selection)
        val point = pressed.single()
        assertEquals(listOf("range", "Temperature", "Tue"), listOf(point.series, point.name, point.label))
        assertEquals(250.0 to 150.0, point.value to point.from)
        // A band's places are points: the first has half the room of the one in the middle.
        val widths = (1..3).map { boundsOf(chartPlace(it)).let { strip -> (strip.right - strip.left).value } }
        assertTrue(abs(widths[1] - widths[0] * 2) <= 1f, "the strips of a chart of points: $widths")
    }

    /** What a range chart is given is the chart's: its description, its axes, its marks, its tooltip, its kind. */
    @Test
    fun what_a_range_chart_is_given_is_handed_on() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.width(CHART_WIDTH)) {
                    PantrixRangeChart(
                        data = days,
                        x = { it.name },
                        low = { it.coldest },
                        high = { it.warmest },
                        name = "Temperature",
                        modifier = Modifier.height(180.dp),
                        kind = RangeKind.Bar,
                        xAxis = ChartAxis(label = { "$it." }),
                        yAxis = ChartAxis(format = { "${it.toInt()}c" }),
                        marks = listOf(ChartReferenceLine(y = 200, label = "Mild")),
                        tooltip = null,
                        description = "The week",
                        tagKey = "visits"
                    )
                }
            }
        }
        assertEquals("The week. Mild: 200c", saidOf(CHART_PLOT))
        assertEquals("Mon.: 100c – 300c", saidOf(chartPlace(1)))
        assertTrue(abs(boundsOf(CHART).let { it.bottom - it.top }.value - 180f) < 0.5f, "as tall as it is told")
        onNodeWithTag(CHART_PLOT).performMouseInput { moveTo(overPlace(2)) }
        waitForIdle()
        onNodeWithTag(CHART_TOOLTIP).assertDoesNotExist()
        // Bars have bands: every place has as much of the plot as another.
        val widths = (1..3).map { boundsOf(chartPlace(it)).let { strip -> (strip.right - strip.left).value } }
        assertTrue(abs(widths[1] - widths[0]) <= 1f, "the strips of a chart of bars: $widths")
    }

    /** A range chart's colour, its curve, its labels, its style and its colours reach what is drawn. */
    @Test
    fun the_look_of_a_range_chart_is_handed_on() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixRangeChart(
                    data = days.take(1),
                    x = { it.name },
                    low = { it.coldest },
                    high = { it.warmest },
                    name = "Temperature",
                    modifier = Modifier.width(200.dp).height(150.dp),
                    color = OWN_PINK,
                    style = ChartStyle(lineWidth = 6.dp),
                    colors = ChartColors(axis = OWN_BROWN),
                    tagKey = "visits"
                )
            }
        }
        val drawn = drawnAs(CHART_PLOT)
        val band = assertNotNull(drawn.boundsOf(OWN_PINK), "the range in its own colour")
        assertTrue(drawn.shows(OWN_BROWN), "the line along the axis in the chart's own colour")
        // A range of one place is a line from its lower value to its higher, as wide as the chart's own style says.
        assertTrue(abs(band.width - 6 * 4) <= 1, "as wide as a line of the chart's own style, to a pixel: $band")
        assertNull(drawn.boundsOf(TOLD_APART.chart[0]), "and nothing in the theme's first colour")
    }

    /**
     * A waterfall chart is a chart of one waterfall, with the key `steps` and the name it is given: it is tagged as
     * a chart, told by its name, has no legend, and hands a press the step and the level it starts from.
     */
    @Test
    fun a_waterfall_chart_is_a_chart_of_one_waterfall() = runComposeUiTest {
        val pressed = mutableListOf<ChartPoint>()
        setContent {
            TestTheme {
                Box(Modifier.width(CHART_WIDTH)) {
                    PantrixWaterfallChart(
                        data = moves,
                        x = { it.name },
                        y = { it.amount },
                        name = "Cash",
                        total = { it.total },
                        onSelect = { pressed += it },
                        tagKey = "visits"
                    )
                }
            }
        }
        onNodeWithTag(CHART).assertExists()
        assertEquals("Chart: Cash", saidOf(CHART_PLOT))
        assertEquals(listOf("In: +200", "Close: 100"), listOf(1, 3).map { saidOf(chartPlace(it)) })
        onNodeWithTag(chartLegend("steps")).assertDoesNotExist()
        onNodeWithTag(CHART_PLOT).performMouseInput { click(overPlace(2)) }
        waitForIdle()
        val point = pressed.single()
        assertEquals(listOf("steps", "Cash", "Out"), listOf(point.series, point.name, point.label))
        assertEquals(-100.0 to 200.0, point.value to point.from)
    }

    /** A waterfall chart with no totals counts every row as a step, and what it is given is the chart's. */
    @Test
    fun what_a_waterfall_chart_is_given_is_handed_on() = runComposeUiTest {
        val state = ChartState()
        setContent {
            TestTheme {
                Box(Modifier.width(CHART_WIDTH)) {
                    PantrixWaterfallChart(
                        data = moves,
                        x = { it.name },
                        y = { it.amount },
                        name = "Cash",
                        modifier = Modifier.height(180.dp),
                        xAxis = ChartAxis(label = { "$it." }),
                        yAxis = ChartAxis(format = { "${it.toInt()}c" }),
                        marks = listOf(ChartReferenceLine(y = 150, label = "Floor")),
                        tooltip = ChartTooltip(shared = false),
                        state = state,
                        description = "The quarter",
                        tagKey = "visits"
                    )
                }
            }
        }
        assertEquals("The quarter. Floor: 150c", saidOf(CHART_PLOT))
        // With no totals the last row has no value, and is a step of nothing: its place says its name alone.
        assertEquals(listOf("In.: +200c", "Out.: -100c", "Close."), (1..3).map { saidOf(chartPlace(it)) })
        assertTrue(abs(boundsOf(CHART).let { it.bottom - it.top }.value - 180f) < 0.5f, "as tall as it is told")
        onNodeWithTag(CHART_PLOT).performMouseInput { moveTo(overPlace(1)) }
        waitForIdle()
        assertEquals(ChartSelection("In", series = "steps"), state.selection)
        assertEquals(listOf("In.", "Cash", "+200c"), tooltipTexts())
    }

    /**
     * A range chart and a waterfall chart lay their places down where they are horizontal, each a row as wide as the
     * plot, and along their foot otherwise, each a column as tall as it.
     */
    @Test
    fun range_and_waterfall_charts_lay_their_places_down_where_they_are_horizontal() = runComposeUiTest {
        var horizontal by mutableStateOf(true)
        var waterfall by mutableStateOf(false)
        setContent {
            TestTheme {
                Box(Modifier.width(CHART_WIDTH)) {
                    val tall = Modifier.height(180.dp)
                    if (waterfall) {
                        PantrixWaterfallChart(
                            data = moves,
                            x = { it.name },
                            y = { it.amount },
                            name = "Cash",
                            modifier = tall,
                            orientation = if (horizontal) ChartOrientation.Horizontal else ChartOrientation.Vertical,
                            tagKey = "visits"
                        )
                    } else {
                        PantrixRangeChart(
                            data = days,
                            x = { it.name },
                            low = { it.coldest },
                            high = { it.warmest },
                            name = "Temperature",
                            modifier = tall,
                            kind = RangeKind.Bar,
                            orientation = if (horizontal) ChartOrientation.Horizontal else ChartOrientation.Vertical,
                            tagKey = "visits"
                        )
                    }
                }
            }
        }
        listOf(false, true).forEach { second ->
            waterfall = second
            horizontal = true
            waitForIdle()
            val rows = (1..3).map { boundsOf(chartPlace(it)) }
            assertTrue(rows.all { it.right - it.left > it.bottom - it.top }, "rows: $rows")
            assertTrue(rows.zipWithNext().all { (one, next) -> one.top < next.top }, "down the chart: $rows")
            horizontal = false
            waitForIdle()
            val columns = (1..3).map { boundsOf(chartPlace(it)) }
            assertTrue(columns.all { it.bottom - it.top > it.right - it.left }, "columns: $columns")
            assertTrue(columns.zipWithNext().all { (one, next) -> one.left < next.left }, "along the chart: $columns")
        }
    }

    /** Left as it is, a waterfall chart has the lines between its bars. */
    @Test
    fun a_waterfall_chart_has_the_lines_between_its_bars_unless_it_is_told_otherwise() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixWaterfallChart(
                    data = moves,
                    x = { it.name },
                    y = { it.amount },
                    name = "Cash",
                    modifier = Modifier.width(200.dp).height(150.dp),
                    xAxis = null,
                    colors = ChartColors(axis = OWN_BROWN),
                    tagKey = "visits"
                )
            }
        }
        assertTrue(drawnAs(CHART_PLOT).shows(OWN_BROWN), "a line between two bars, in the colour of an axis")
    }

    /** A waterfall chart's colour, its lines, its style and its colours reach what is drawn. */
    @Test
    fun the_look_of_a_waterfall_chart_is_handed_on() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixWaterfallChart(
                    data = moves,
                    x = { it.name },
                    y = { it.amount },
                    name = "Cash",
                    modifier = Modifier.width(200.dp).height(150.dp),
                    total = { it.total },
                    connectors = false,
                    color = OWN_PINK,
                    xAxis = null,
                    style = ChartStyle(barMaxWidth = 10.dp),
                    colors = ChartColors(rising = OWN_TEAL, falling = OWN_ORANGE, axis = OWN_BROWN),
                    tagKey = "visits"
                )
            }
        }
        val drawn = drawnAs(CHART_PLOT)
        val bars = listOf(OWN_TEAL, OWN_ORANGE, OWN_PINK).map { assertNotNull(drawn.boundsOf(it), "the bar in $it") }
        bars.forEach { assertEquals(10 * 4, it.width, "as wide as the chart's own style lets a bar be: $it") }
        assertTrue(bars[0].right < bars[1].left && bars[1].right < bars[2].left, "in the rows' order: $bars")
        // With no axis under the chart and no lines between the bars, nothing is drawn in the colour of an axis.
        assertNull(drawn.boundsOf(OWN_BROWN), "no line between the bars")
    }
}
