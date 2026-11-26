package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.CandlestickSeries
import com.pantrixui.android.components.chart.cartesian.ChartOrientation
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.WaterfallSeries
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDataLabelPosition
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.funnel.FunnelStage
import com.pantrixui.android.components.chart.funnel.PantrixFunnelChart
import com.pantrixui.android.components.chart.gantt.GanttTask
import com.pantrixui.android.components.chart.gantt.PantrixGanttChart
import com.pantrixui.android.components.chart.gauge.GaugeSegment
import com.pantrixui.android.components.chart.gauge.PantrixGauge
import com.pantrixui.android.components.chart.metergroup.MeterItem
import com.pantrixui.android.components.chart.metergroup.PantrixMeterGroup
import com.pantrixui.android.components.chart.pie.PantrixPieChart
import com.pantrixui.android.components.chart.pie.PieSlice
import com.pantrixui.android.components.chart.polar.PantrixPolarChart
import com.pantrixui.android.components.chart.polar.PolarSeries
import com.pantrixui.android.components.chart.radar.PantrixRadarChart
import com.pantrixui.android.components.chart.radar.RadarSeries
import com.pantrixui.android.components.chart.sankey.PantrixSankeyChart
import com.pantrixui.android.components.chart.sankey.SankeyLink
import com.pantrixui.android.components.chart.sankey.SankeyNode
import com.pantrixui.android.components.chart.scatter.PantrixScatterChart
import com.pantrixui.android.components.chart.scatter.ScatterSeries
import com.pantrixui.android.components.chart.scatter.scatterModel
import com.pantrixui.android.components.chart.scatter.shapeIn
import com.pantrixui.android.components.chart.statustracker.PantrixStatusTracker
import com.pantrixui.android.components.chart.statustracker.StatusBlock
import com.pantrixui.android.components.chart.statustracker.patterns
import com.pantrixui.android.components.chart.treemap.PantrixTreemap
import com.pantrixui.android.components.chart.treemap.TreemapItem
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.Instant

/**
 * The textures of the charts that are not drawn on axes, where their patterns are on: of two items in two colours,
 * the first is drawn whole in its colour and the second has its colour cut with grooves, so that less of it is its
 * colour than with the patterns off.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartPatternKindsTest {
    private val first = OWN_TEAL
    private val second = OWN_ORANGE

    @Test
    fun a_pie_s_slices_take_their_textures() = runComposeUiTest {
        assertTextured { patterns ->
            val slices = listOf(PieSlice("a", "A", 3, first), PieSlice("b", "B", 2, second))
            PantrixPieChart(slices, style = style(patterns))
        }
    }

    @Test
    fun a_polar_chart_s_bars_take_their_textures() = runComposeUiTest {
        val rows = listOf("N" to 3, "E" to 4, "S" to 2)
        assertTextured { patterns ->
            PantrixPolarChart(
                series = listOf(
                    PolarSeries("a", "A", rows, x = { it.first }, y = { it.second }, color = first),
                    PolarSeries("b", "B", rows, x = { it.first }, y = { it.second }, color = second)
                ),
                style = style(patterns)
            )
        }
    }

    @Test
    fun a_gauge_s_segments_take_their_textures() = runComposeUiTest {
        assertTextured { patterns ->
            PantrixGauge(
                value = 70,
                segments = listOf(GaugeSegment(50, first), GaugeSegment(100, second)),
                needle = true,
                style = style(patterns)
            )
        }
    }

    /**
     * Where no needle stands over a gauge's segments, they are faint, and a faint one is hatched in its colour, half
     * of it: of the hatching, only the soft edges of its lines come near its whole colour.
     */
    @Test
    fun a_gauge_s_faint_segments_are_hatched_in_half_their_colour() = runComposeUiTest {
        var patterns by mutableStateOf(false)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.width(CHART_WIDTH).testTag(KIND)) {
                    val segments = listOf(GaugeSegment(50, first), GaugeSegment(100, second))
                    PantrixGauge(value = null, segments = segments, style = style(patterns))
                }
            }
        }
        val plain = drawnAs(KIND)
        patterns = true
        waitForIdle()
        val hatched = drawnAs(KIND)
        val cut = differing(plain, hatched)
        val half = second.copy(alpha = 0.5f).compositeOver(second.copy(alpha = FAINT).compositeOver(COLOR_PAGE))
        assertTrue(hatched.count(half) > cut / 4, "the hatching is half the colour over the faint segment: $cut")
        assertTrue(hatched.count(second) - plain.count(second) < cut / 10, "the hatching is not the whole colour")
    }

    @Test
    fun a_meter_group_s_items_take_their_textures() = runComposeUiTest {
        assertTextured { patterns ->
            val items = listOf(MeterItem("a", "A", 40, first), MeterItem("b", "B", 30, second))
            PantrixMeterGroup(items, legend = null, style = style(patterns))
        }
    }

    /** A meter group's texture reaches the bar's edges: its grooves are cut in its first and last rows of pixels. */
    @Test
    fun a_meter_group_s_texture_reaches_the_bar_s_edges() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.width(CHART_WIDTH).testTag(KIND)) {
                    val items = listOf(MeterItem("a", "A", 40, first), MeterItem("b", "B", 30, second))
                    PantrixMeterGroup(items, legend = null, style = style(true))
                }
            }
        }
        val drawn = drawnAs(KIND)
        val part = assertNotNull(drawn.boundsOf(second), "no second item")
        listOf(part.top, part.bottom - 1).forEach { y ->
            val cut = (part.left until part.right).count { x -> drawn[x, y].isCloseTo(TOLD_APART.surface) }
            assertTrue(cut > 0, "no groove in the row $y of $part")
        }
    }

    /** A status is one texture, as it is one colour: every block of the second colour has the second's. */
    @Test
    fun a_status_tracker_s_statuses_take_their_textures() = runComposeUiTest {
        val blocks = listOf(first, second, first, second).mapIndexed { index, color -> StatusBlock("$index", color) }
        assertTextured { patterns -> PantrixStatusTracker(blocks, style = style(patterns)) }
        assertEquals(
            listOf(ChartPattern.None, ChartPattern.Diagonal, ChartPattern.None, ChartPattern.Diagonal),
            blocks.patterns(draws = true)
        )
    }

    /** A bubble is cut with its series' texture; a point that is a mark takes a shape in turn instead. */
    @Test
    fun a_scatter_chart_s_bubbles_and_marks_are_told_apart() = runComposeUiTest {
        val rows = listOf(1 to 1, 3 to 3)

        fun bubbles(
            key: String,
            color: Color,
            shift: Int
        ) = ScatterSeries(key, key, rows, { it.first + shift }, { it.second }, size = { 5 }, color = color)
        val faint = { color: Color -> color.copy(alpha = BUBBLE).compositeOver(COLOR_PAGE) }
        assertTextured(faint) { patterns ->
            PantrixScatterChart(listOf(bubbles("a", first, 0), bubbles("b", second, 1)), style = style(patterns))
        }
        val marks = listOf("a", "b", "c").map { ScatterSeries(it, it, rows, { r -> r.first }, { r -> r.second }) } +
            ScatterSeries("d", "d", rows, { it.first }, { it.second }, marker = ChartMarker.Triangle)
        val shapes = scatterModel(marks).runs.map { it.shapeIn(patterns = true) }
        assertEquals(listOf(ChartMarker.Circle, ChartMarker.Square, ChartMarker.Diamond, ChartMarker.Triangle), shapes)
        assertTrue(scatterModel(marks).runs.all { it.shapeIn(patterns = false) != ChartMarker.Square })
    }

    @Test
    fun a_treemap_s_blocks_take_their_textures() = runComposeUiTest {
        assertTextured { patterns ->
            val items = listOf(TreemapItem("a", "A", 3, first), TreemapItem("b", "B", 2, second))
            PantrixTreemap(items, style = style(patterns))
        }
    }

    @Test
    fun a_funnel_s_stages_take_their_textures() = runComposeUiTest {
        assertTextured { patterns ->
            val stages = listOf(FunnelStage("a", "A", 10, first), FunnelStage("b", "B", 6, second))
            PantrixFunnelChart(stages, style = style(patterns))
        }
    }

    @Test
    fun a_sankey_s_nodes_take_their_textures() = runComposeUiTest {
        assertTextured { patterns ->
            PantrixSankeyChart(
                nodes = listOf(SankeyNode("a", "A", first), SankeyNode("b", "B", second)),
                links = listOf(SankeyLink("a", "b", 5)),
                style = style(patterns)
            )
        }
    }

    /** Tasks are one series: a group set apart by its colour is set apart by a texture too. */
    @Test
    fun a_gantt_chart_s_groups_take_their_textures() = runComposeUiTest {
        val day = 86_400_000L
        val moment = { days: Int -> Instant.fromEpochMilliseconds(days * day) }

        fun task(
            key: String,
            at: Int,
            color: Color
        ) = GanttTask(key, key, moment(at), moment(at + 3), color = color)
        val tasks = listOf(task("a", 0, first), task("b", 2, second), task("c", 4, first))
        assertTextured { patterns -> PantrixGanttChart(tasks, style = style(patterns)) }
    }

    /** An item that names its own texture has it with the patterns off, in every kind of chart that has items. */
    @Test
    fun items_have_the_textures_they_name() = runComposeUiTest {
        var own by mutableStateOf<ChartPattern?>(null)
        var kind by mutableStateOf(KINDS.first())
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.width(CHART_WIDTH).testTag(KIND)) { Owning(kind, own) }
            }
        }
        KINDS.forEach { shown ->
            kind = shown
            own = null
            waitForIdle()
            val plain = drawnAs(KIND)
            own = ChartPattern.Grid
            waitForIdle()
            assertTrue(differing(plain, drawnAs(KIND)) > 0, "no texture of its own in the $shown")
        }
    }

    /**
     * The samples of the legends, of a tracker's caption and of the tooltips show the textures: of the second item
     * where the patterns are on, and of an item that names its own.
     */
    @Test
    fun the_samples_show_the_textures() = runComposeUiTest {
        var kind by mutableStateOf("pie")
        var patterns by mutableStateOf(true)
        val state = ChartState()
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.width(CHART_WIDTH)) { Sampled(kind, patterns, state) }
            }
        }
        kind = "PieChart"
        waitForIdle()
        assertEquals(0, drawnAs("PieChart_k.Legend_a").count(TOLD_APART.surface), "the first slice's sample is plain")
        listOf("PieChart_k.Legend_b", "MeterGroup_k.Legend_b", "Chart_visits.Legend_c").forEach { entry ->
            kind = entry.substringBefore('_')
            waitForIdle()
            assertTrue(drawnAs(entry).count(TOLD_APART.surface) > 0, "no texture in $entry")
        }
        // A candle's sample is the colour of a rise and the colour of a fall, the second half with the texture.
        listOf("Chart", "ChartRtl").forEach { shown ->
            kind = shown
            waitForIdle()
            val sample = drawnAs("Chart_visits.Legend_c")
            val up = assertNotNull(sample.boundsOf(OWN_BROWN), "no rise in the sample")
            val down = assertNotNull(sample.boundsOf(OWN_PINK), "no fall in the sample")
            assertEquals(0, sample.count(TOLD_APART.surface, within = up), "the rise is plain, $shown")
            assertTrue(sample.count(TOLD_APART.surface, within = down) > 0, "the fall is cut, $shown")
        }
        kind = "StatusTracker"
        state.selection = ChartSelection(1)
        waitForIdle()
        assertTrue(drawnAs("StatusTracker_k.Caption").count(TOLD_APART.surface) > 0, "no texture in the caption")
        // A tooltip stands on the surface the grooves are cut in: told by what changes with the texture.
        listOf("ScatterChart" to ChartSelection(0, "b"), "Treemap" to ChartSelection("a")).forEach { (shown, at) ->
            kind = shown
            patterns = false
            state.selection = at
            waitForIdle()
            val plain = drawnAs("${shown}_k.Tooltip")
            patterns = true
            waitForIdle()
            assertTrue(differing(plain, drawnAs("${shown}_k.Tooltip")) > 0, "no texture in the $shown's tooltip")
        }
    }

    /**
     * Words written on a fill that is cut with a texture stand on a patch of the fill's colour: no groove crosses
     * them, in a treemap's rectangle, in a funnel's stage, on a pie's slice, in a bar upright and on its side, and in
     * a step of a waterfall that takes away.
     */
    @Test
    fun words_on_a_texture_stand_on_a_patch() = runComposeUiTest {
        var kind by mutableStateOf("treemap")
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.width(CHART_WIDTH).testTag(KIND)) { Written(kind) }
            }
        }
        listOf("treemap", "funnel", "pie", "bar", "turned", "waterfall").forEach { shown ->
            kind = shown
            waitForIdle()
            val drawn = drawnAs(KIND)
            val fill = assertNotNull(drawn.boundsOf(OWN_AMBER), "no fill in the $shown")
            assertNotNull(drawn.boundsOf(Color.Black, within = fill), "no words in the $shown")
            assertTrue(drawn.count(TOLD_APART.surface, within = fill) > 0, "the $shown's fill is not cut")
            assertEquals(0, drawn.amongWords(TOLD_APART.surface, fill), "a groove crosses the $shown's words")
        }
    }

    /**
     * How many pixels of [color] lie among the words written in black in [within]: in a row of pixels, between the
     * first black one and the last.
     */
    private fun PixelMap.amongWords(
        color: Color,
        within: IntRect
    ): Int = (within.top until within.bottom).sumOf { y ->
        val black = (within.left until within.right).filter { this[it, y].isCloseTo(Color.Black) }
        if (black.isEmpty()) 0 else (black.first()..black.last()).count { this[it, y].isCloseTo(color) }
    }

    /** A chart of [kind] of one item in amber, cut with lines across, with its words written on it. */
    @Composable
    private fun Written(kind: String) {
        val lines = ChartPattern.HorizontalLines
        when (kind) {
            "treemap" -> {
                PantrixTreemap(listOf(TreemapItem("a", "Disk", 3, OWN_AMBER, pattern = lines)))
            }

            "funnel" -> {
                PantrixFunnelChart(listOf(FunnelStage("a", "Visits", 10, OWN_AMBER, lines)))
            }

            "pie" -> {
                val slice = PieSlice("a", "Disk", 3, OWN_AMBER, lines)
                PantrixPieChart(listOf(slice), labels = ChartDataLabels(), legend = null)
            }

            "waterfall" -> {
                // The way down is drawn in amber, cut with the texture of a way down where the patterns are on.
                val steps = WaterfallSeries(
                    key = "w",
                    name = "W",
                    data = listOf(200, -100),
                    x = { "P$it" },
                    y = { it },
                    labels = ChartDataLabels(position = ChartDataLabelPosition.Center)
                )
                val colors = ChartColors(falling = OWN_AMBER)
                Visits(listOf(steps), legend = null, style = style(true), colors = colors)
            }

            else -> {
                val bar = BarSeries(
                    key = "a",
                    name = "A",
                    // Four bars, narrower than the plot: a patch drawn in the plot's frame and not turned to the
                    // screen with the words would miss them.
                    data = listOf("N" to 3, "E" to 4, "S" to 2, "W" to 5),
                    x = { it.first },
                    y = { it.second },
                    color = OWN_AMBER,
                    labels = ChartDataLabels(position = ChartDataLabelPosition.Center),
                    pattern = lines
                )
                val orientation = if (kind == "bar") ChartOrientation.Vertical else ChartOrientation.Horizontal
                Visits(listOf(bar), legend = null, orientation = orientation)
            }
        }
    }

    /** The chart of [kind] whose first item names [own] as its texture. */
    @Composable
    private fun Owning(
        kind: String,
        own: ChartPattern?
    ) {
        val rows = listOf("N" to 3, "E" to 4, "S" to 2)
        val at = { day: Int -> Instant.fromEpochMilliseconds(day * A_DAY) }
        when (kind) {
            "pie" -> {
                PantrixPieChart(listOf(PieSlice("a", "A", 3, first, own), PieSlice("b", "B", 2, second)))
            }

            "polar" -> {
                PantrixPolarChart(listOf(PolarSeries("a", "A", rows, { it.first }, { it.second }, pattern = own)))
            }

            "gauge" -> {
                PantrixGauge(70, segments = listOf(GaugeSegment(100, first, pattern = own)), needle = true)
            }

            "meter" -> {
                PantrixMeterGroup(listOf(MeterItem("a", "A", 40, first, own)))
            }

            "tracker" -> {
                PantrixStatusTracker(listOf(StatusBlock("a", first, own), StatusBlock("b", second)))
            }

            "bubbles" -> {
                val bubbles = ScatterSeries("a", "A", rows, { it.second }, { it.second }, size = { 5 }, pattern = own)
                PantrixScatterChart(listOf(bubbles))
            }

            "group" -> {
                val tiles = listOf(TreemapItem("a", "A", 3), TreemapItem("b", "B", 2))
                PantrixTreemap(listOf(TreemapItem("g", "G", color = first, children = tiles, pattern = own)))
            }

            "funnel" -> {
                PantrixFunnelChart(listOf(FunnelStage("a", "A", 10, first, own), FunnelStage("b", "B", 6)))
            }

            "sankey" -> {
                val nodes = listOf(SankeyNode("a", "A", first, own), SankeyNode("b", "B"))
                PantrixSankeyChart(nodes, listOf(SankeyLink("a", "b", 5)))
            }

            "gantt" -> {
                PantrixGanttChart(listOf(GanttTask("a", "A", at(0), at(3), pattern = own)))
            }

            "radar" -> {
                PantrixRadarChart(listOf(RadarSeries("a", "A", rows, { it.first }, { it.second }, pattern = own)))
            }
        }
    }

    /** The chart of [kind], tagged `k`, with two items or series, its patterns on or off. */
    @Composable
    private fun Sampled(
        kind: String,
        patterns: Boolean,
        state: ChartState
    ) {
        // A square tooltip: at its corners, what is under it would show, and that is cut with the patterns too.
        val style = ChartStyle(patterns = patterns, tooltipShape = ShapeSpec.Fixed(RectangleShape))
        val rows = listOf(1 to 1, 3 to 3)
        when (kind) {
            "PieChart" -> {
                val slices = listOf(PieSlice("a", "A", 3, first), PieSlice("b", "B", 2, second))
                PantrixPieChart(slices, style = style, tagKey = "k")
            }

            "MeterGroup" -> {
                val items = listOf(MeterItem("a", "A", 4, first), MeterItem("b", "B", 3, second))
                PantrixMeterGroup(items, style = style, tagKey = "k")
            }

            "Chart", "ChartRtl" -> {
                val colors = ChartColors(rising = OWN_BROWN, falling = OWN_PINK)
                val direction = if (kind == "Chart") LayoutDirection.Ltr else LayoutDirection.Rtl
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Visits(listOf(fallingCandle()), style = style, legend = ChartLegend(always = true), colors = colors)
                }
            }

            "StatusTracker" -> {
                val blocks = listOf(StatusBlock("a", first), StatusBlock("b", second))
                PantrixStatusTracker(blocks, style = style, state = state, tagKey = "k")
            }

            "ScatterChart" -> {
                val bubbles = listOf("a", "b").map { key ->
                    ScatterSeries(key, key, rows, { it.first }, { it.second }, size = { 5 })
                }
                PantrixScatterChart(bubbles, style = style, state = state, tagKey = "k")
            }

            "Treemap" -> {
                val own = if (patterns) ChartPattern.Grid else null
                val items = listOf(TreemapItem("a", "A", 3, first, pattern = own))
                PantrixTreemap(items, style = style, state = state, tagKey = "k")
            }
        }
    }

    /** A series of one candle that falls. */
    private fun fallingCandle(): ChartSeries = CandlestickSeries(
        key = "c",
        name = "C",
        data = listOf(1),
        x = { "P0" },
        open = { 300 },
        high = { 320 },
        low = { 80 },
        close = { 100 }
    )

    /** How many pixels of [one] and [other], which are as large, differ. */
    private fun differing(
        one: PixelMap,
        other: PixelMap
    ): Int = (0 until minOf(one.width, other.width)).sumOf { x ->
        (0 until minOf(one.height, other.height)).count { y -> !one[x, y].isCloseTo(other[x, y]) }
    }

    /**
     * That with the patterns on, [content] draws as much of the first item's colour as with them off, and less of the
     * second's: [shade] gives the colour an item is filled with.
     */
    private fun ComposeUiTest.assertTextured(
        shade: (Color) -> Color = { it },
        content: @Composable (patterns: Boolean) -> Unit
    ) {
        var patterns by mutableStateOf(false)
        setContent {
            ColorPage(colors = TOLD_APART) {
                Box(Modifier.width(CHART_WIDTH).testTag(KIND)) { content(patterns) }
            }
        }
        val plain = drawnAs(KIND).let { it.count(shade(first)) to it.count(shade(second)) }
        patterns = true
        waitForIdle()
        val textured = drawnAs(KIND).let { it.count(shade(first)) to it.count(shade(second)) }
        assertEquals(plain.first, textured.first, "the first item is plain")
        assertTrue(plain.second > 0 && textured.second < plain.second * CUT, "the second is cut: $plain, $textured")
    }

    private fun style(patterns: Boolean): ChartStyle = ChartStyle(patterns = patterns)

    private companion object {
        const val KIND = "kind"

        /** The kinds of chart that name their items' textures, as [Owning] draws them. */
        val KINDS = listOf(
            "pie",
            "polar",
            "gauge",
            "meter",
            "tracker",
            "bubbles",
            "group",
            "funnel",
            "sankey",
            "gantt",
            "radar"
        )

        /** A day, in milliseconds. */
        const val A_DAY = 86_400_000L

        /** How much of its colour is left of a fill at the most that grooves are cut in. */
        const val CUT = 0.95f

        /** How much of its colour a gauge's segment is drawn with where no needle stands over it. */
        const val FAINT = 0.25f

        /** How much of its series' colour a bubble is filled with. */
        const val BUBBLE = 0.5f
    }
}
