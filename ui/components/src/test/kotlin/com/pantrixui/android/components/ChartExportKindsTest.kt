package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartTime
import com.pantrixui.android.components.chart.common.ChartColorScale
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.rememberChartWriting
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.export.ChartExportFormat
import com.pantrixui.android.components.chart.export.Fade
import com.pantrixui.android.components.chart.export.Filled
import com.pantrixui.android.components.chart.export.LineTo
import com.pantrixui.android.components.chart.export.MoveTo
import com.pantrixui.android.components.chart.export.VectorCanvas
import com.pantrixui.android.components.chart.export.VectorStep
import com.pantrixui.android.components.chart.export.Words
import com.pantrixui.android.components.chart.funnel.FunnelStage
import com.pantrixui.android.components.chart.funnel.PantrixFunnelChart
import com.pantrixui.android.components.chart.gantt.GanttTask
import com.pantrixui.android.components.chart.gantt.PantrixGanttChart
import com.pantrixui.android.components.chart.gauge.PantrixGauge
import com.pantrixui.android.components.chart.heatmap.HeatmapScalePicture
import com.pantrixui.android.components.chart.heatmap.HeatmapShades
import com.pantrixui.android.components.chart.heatmap.PantrixHeatmap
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
import com.pantrixui.android.components.chart.sparkline.PantrixSparkline
import com.pantrixui.android.components.chart.statustracker.PantrixStatusTracker
import com.pantrixui.android.components.chart.statustracker.StatusBlock
import com.pantrixui.android.components.chart.treemap.PantrixTreemap
import com.pantrixui.android.components.chart.treemap.TreemapItem
import com.pantrixui.android.components.elements.progresscircle.PantrixProgressCircle
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * Every kind of chart besides the ones with axes is taken out of the app as the ones with axes are: a button over
 * it at the side lines end at, given an export, which makes a file of what it draws, as it is, with nothing pointed
 * at and no tooltip, and what stands under it there.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartExportKindsTest {
    private val files = mutableListOf<ChartExportFile>()

    private fun svg(): ChartExport =
        ChartExport(formats = listOf(ChartExportFormat.Svg), fileName = "kind", padding = 0.dp) { files += it }

    /** A kind of chart: what its tag begins with, and the chart, given an export or none. */
    private class Kind(
        val name: String,
        val chart: @Composable (ChartExport?) -> Unit
    )

    private fun day(number: Int): Instant = Instant.parse("2026-06-${number.toString().padStart(2, '0')}T00:00:00Z")

    private val kinds = listOf(
        Kind("PieChart") { e ->
            PantrixPieChart(SLICES, PLOT, tagKey = KEY, export = e)
        },
        Kind("Gauge") { e -> PantrixGauge(62, Modifier.size(160.dp), tagKey = KEY, export = e) },
        Kind("ProgressCircle") { e -> PantrixProgressCircle(40, tagKey = KEY, export = e) },
        Kind("MeterGroup") { e ->
            val items = listOf(MeterItem("a", "Apps", 30), MeterItem("p", "Photos", 20))
            PantrixMeterGroup(items, tagKey = KEY, export = e)
        },
        Kind("StatusTracker") { e ->
            PantrixStatusTracker(listOf(StatusBlock("Up", Color.Green), StatusBlock("Down")), tagKey = KEY, export = e)
        },
        Kind("Sparkline") { e -> PantrixSparkline(listOf(1, 3, 2, 5), tagKey = KEY, export = e) },
        Kind("ScatterChart") { e ->
            val shots = ScatterSeries("s", "Shots", listOf(1 to 20, 3 to 40), x = { it.first }, y = { it.second })
            PantrixScatterChart(listOf(shots), PLOT, tagKey = KEY, export = e)
        },
        Kind("RadarChart") { e ->
            val skills = RadarSeries("s", "Skills", SKILLS, x = { it.first }, y = { it.second })
            PantrixRadarChart(listOf(skills), PLOT, tagKey = KEY, export = e)
        },
        Kind("PolarChart") { e ->
            val wind = PolarSeries("w", "Wind", SKILLS, x = { it.first }, y = { it.second })
            PantrixPolarChart(listOf(wind), PLOT, tagKey = KEY, export = e)
        },
        Kind("Heatmap") { e ->
            PantrixHeatmap(CELLS, { it.first }, { it.second }, { it.third }, PLOT, tagKey = KEY, export = e)
        },
        Kind("Treemap") { e ->
            val trees = listOf(TreemapItem("o", "Oak", 6), TreemapItem("e", "Elm", 3))
            PantrixTreemap(trees, PLOT, tagKey = KEY, export = e)
        },
        Kind("Funnel") { e ->
            PantrixFunnelChart(STAGES, PLOT, tagKey = KEY, export = e)
        },
        Kind("Sankey") { e ->
            val nodes = listOf(SankeyNode("i", "Income"), SankeyNode("r", "Rent"))
            PantrixSankeyChart(nodes, listOf(SankeyLink("i", "r", 5)), PLOT, tagKey = KEY, export = e)
        },
        Kind("Gantt") { e ->
            val tasks = listOf(GanttTask("d", "Design", day(1), day(5)), GanttTask("b", "Build", day(5), day(12)))
            PantrixGanttChart(tasks, time = ChartTime(offset = { Duration.ZERO }), tagKey = KEY, export = e)
        }
    )

    /** What [kind] writes in its file, among the rest. */
    private val written = mapOf(
        "PieChart" to listOf("Apples", "Pears"),
        "Gauge" to listOf("62", "0", "100"),
        "MeterGroup" to listOf("Apps: 30", "Photos: 20"),
        "ScatterChart" to listOf("40"),
        "RadarChart" to listOf("Speed", "Range", "Power"),
        "PolarChart" to listOf("Speed", "Range", "Power"),
        "Heatmap" to listOf("Mon", "Tue", "Day", "Night", "1", "4"),
        "Treemap" to listOf("Oak", "Elm"),
        "Funnel" to listOf("Visits", "Buys"),
        "Sankey" to listOf("Income", "Rent"),
        "Gantt" to listOf("Design", "Build")
    )

    /** Each kind has the button only where it is given an export: over the chart, at the side lines end at. */
    @Test
    fun every_kind_has_the_button_over_it_where_it_is_given_an_export() = runComposeUiTest {
        var given by mutableStateOf<ChartExport?>(null)
        setContent {
            TestTheme {
                Column(Modifier.width(320.dp).verticalScroll(rememberScrollState())) {
                    kinds.forEach { it.chart(given) }
                }
            }
        }
        kinds.forEach { onNodeWithTag("${it.name}_$KEY.Export").assertDoesNotExist() }
        given = svg()
        waitForIdle()
        kinds.forEach { kind ->
            val chart = boundsOf("${kind.name}_$KEY")
            val button = boundsOf("${kind.name}_$KEY.Export")
            assertEquals(chart.right to chart.top, button.right to button.top, kind.name)
            assertEquals("Export", saidOf("${kind.name}_$KEY.Export"), kind.name)
        }
    }

    /**
     * A press makes the file of what the chart draws, named as it was told, and the chart reports it under its own
     * name: the names, the values and the marks it writes are in it.
     */
    @Test
    fun every_kind_makes_a_file_of_what_it_draws() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var shown by mutableStateOf(kinds.first())
        setContent {
            TestTheme(analytics = analytics) {
                Column(Modifier.width(320.dp)) { shown.chart(svg()) }
            }
        }
        kinds.forEach { kind ->
            shown = kind
            files.clear()
            waitForIdle()
            onNodeWithTag("${kind.name}_$KEY.Export").performClick()
            waitForIdle()
            val file = files.singleOrNull() ?: error("${kind.name} made no file")
            assertEquals("kind.svg" to "image/svg+xml", file.name to file.mimeType, kind.name)
            val made = file.bytes.decodeToString()
            assertTrue("<path" in made, "${kind.name} draws nothing in its file")
            written[kind.name].orEmpty().forEach { assertTrue(">$it<" in made, "${kind.name} has no $it in its file") }
        }
        val reported = analytics.events.filter { it.action == "export" }.map { it.component to it.testTag }
        assertEquals(kinds.map { it.name to "${it.name}_$KEY" }, reported)
    }

    /** The file is of the chart as it is: a part that is pointed at, and its tooltip, are not in it. */
    @Test
    fun what_is_pointed_at_is_not_in_the_file() = runComposeUiTest {
        val pie = ChartState()
        val heat = ChartState()
        setContent {
            TestTheme {
                Column(Modifier.width(320.dp)) {
                    PantrixPieChart(SLICES, PLOT, state = pie, tagKey = KEY, export = svg())
                    PantrixHeatmap(
                        CELLS,
                        { it.first },
                        { it.second },
                        { it.third },
                        PLOT,
                        state = heat,
                        tagKey = KEY,
                        export = svg()
                    )
                }
            }
        }

        fun made(tag: String): String {
            files.clear()
            onNodeWithTag("${tag}_$KEY.Export").performClick()
            waitForIdle()
            return files.single().bytes.decodeToString()
        }
        val wholePie = made("PieChart")
        val wholeHeat = made("Heatmap")
        pie.selection = ChartSelection("a")
        heat.selection = ChartSelection(0)
        waitForIdle()
        onNodeWithTag("PieChart_$KEY.Tooltip").assertExists()
        assertEquals(wholePie, made("PieChart"), "a slice that is pointed at changed the file")
        assertEquals(wholeHeat, made("Heatmap"), "a cell that is pointed at changed the file")
        // A ring is the one line drawn and not filled in a heatmap.
        assertFalse("fill=\"none\"" in wholeHeat, "a ring in the heatmap's file")
    }

    /**
     * What a caller puts in a pie's hole or a gauge's middle is not in the file; the reading a gauge writes there
     * of itself is, where it writes it.
     */
    @Test
    fun what_a_caller_puts_in_the_middle_is_not_in_the_file() = runComposeUiTest {
        var own by mutableStateOf(false)
        setContent {
            TestTheme {
                Column(Modifier.width(320.dp)) {
                    val center: (@Composable () -> Unit)? = if (own) ({ PantrixText("Inside") }) else null
                    PantrixPieChart(SLICES, PLOT, hole = 0.6f, center = center, tagKey = KEY, export = svg())
                    PantrixGauge(62, Modifier.size(160.dp), center = center, tagKey = KEY, export = svg())
                }
            }
        }

        fun made(tag: String): String {
            files.clear()
            onNodeWithTag("${tag}_$KEY.Export").performClick()
            waitForIdle()
            return files.single().bytes.decodeToString()
        }
        val reading = made("Gauge")
        assertTrue(">62<" in reading, "the gauge's own reading")
        // In the middle of the gauge, a hundred and sixty wide, as it is on the screen.
        val at = Regex("<text x=\"([-\\d.]+)\" y=\"([-\\d.]+)\"[^>]*>62</text>").find(reading)!!.groupValues
        assertEquals(80f, at[1].toFloat(), 1f, "across")
        assertTrue(at[2].toFloat() in 60f..100f, "up and down: ${at[2]}")
        own = true
        waitForIdle()
        assertFalse(">Inside<" in made("PieChart"), "what stands in the pie's hole")
        val gauge = made("Gauge")
        assertFalse(">Inside<" in gauge || ">62<" in gauge, "what stands in the gauge's middle")
    }

    /**
     * A heatmap's scale of shades stands under its cells in the file: the least, a run of colour and the most, the
     * least where lines start, wherever the scale stands on the screen.
     */
    @Test
    fun a_heatmap_s_scale_stands_under_its_cells_in_the_file() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    PantrixHeatmap(CELLS, { it.first }, { it.second }, { it.third }, PLOT, tagKey = KEY, export = svg())
                }
            }
        }

        fun ends(): Pair<Float, Float> {
            files.clear()
            onNodeWithTag("Heatmap_$KEY.Export").performClick()
            waitForIdle()
            val made = files.single().bytes.decodeToString()
            assertTrue("<linearGradient" in made, "no run of colour")
            val at = Regex("<text x=\"([-\\d.]+)\" y=\"([-\\d.]+)\"[^>]*>([^<]+)</text>").findAll(made)
                .associate { it.groupValues[3] to (it.groupValues[1].toFloat() to it.groupValues[2].toFloat()) }
            val least = at.getValue("1")
            val most = at.getValue("4")
            assertEquals(least.second, most.second, "the two ends on one line")
            assertTrue(least.second > at.getValue("Night").second, "the scale under the cells")
            return least.first to most.first
        }
        val (least, most) = ends()
        assertTrue(least < most, "from the left, the least at the left")
        direction = LayoutDirection.Rtl
        waitForIdle()
        val (back, forth) = ends()
        assertTrue(back > forth, "from the right, the least at the right")
    }

    /**
     * Laid out from the right, the button stands at the left; a chart given no height grows by the row of its
     * buttons, and one that is given a height keeps it, its plot the shorter.
     */
    @Test
    fun the_row_of_buttons_stands_over_the_chart() = runComposeUiTest {
        var given by mutableStateOf<ChartExport?>(null)
        var direction by mutableStateOf(LayoutDirection.Ltr)
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Column(Modifier.width(320.dp)) {
                        PantrixFunnelChart(STAGES, Modifier.height(200.dp), tagKey = KEY, export = given)
                        PantrixSparkline(listOf(1, 3, 2), tagKey = KEY, export = given)
                    }
                }
            }
        }
        val plot = boundsOf("Funnel_$KEY.Plot").height
        val spark = boundsOf("Sparkline_$KEY").height
        given = svg()
        waitForIdle()
        assertEquals(200.dp, boundsOf("Funnel_$KEY").height, "the height it was given")
        val button = boundsOf("Funnel_$KEY.Export")
        assertTrue(boundsOf("Funnel_$KEY.Plot").top >= button.bottom, "the plot under the button")
        assertTrue(boundsOf("Funnel_$KEY.Plot").height < plot, "the plot as tall as before")
        assertTrue(boundsOf("Sparkline_$KEY").height > spark + button.height, "the sparkline grew by the row")
        direction = LayoutDirection.Rtl
        waitForIdle()
        assertEquals(boundsOf("Funnel_$KEY").left, boundsOf("Funnel_$KEY.Export").left, "from the right, at the left")
    }

    /** Presses the button of the chart tagged [tag] and gives back the file it makes, as text. */
    private fun ComposeUiTest.fileOf(tag: String): String {
        files.clear()
        onNodeWithTag("${tag}_$KEY.Export").performClick()
        waitForIdle()
        return files.single().bytes.decodeToString()
    }

    /**
     * A picture is as large as the chart's drawing and what stands under it, and no larger: a sparkline's is its
     * own size. A meter group's bar is drawn as tall as it is on the screen, its legend under it.
     */
    @Test
    fun a_picture_is_as_large_as_the_drawing_and_what_stands_under_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.width(320.dp)) {
                    PantrixSparkline(listOf(1, 3, 2), tagKey = KEY, export = svg())
                    PantrixMeterGroup(listOf(MeterItem("a", "Apps", 30)), tagKey = KEY, export = svg())
                    PantrixProgressCircle(40, tagKey = KEY, export = svg())
                }
            }
        }
        val line = fileOf("Sparkline")
        val box = Regex("<svg[^>]* width=\"([\\d.]+)\" height=\"([\\d.]+)\"").find(line)!!.groupValues
        assertEquals(listOf("96", "32"), box.drop(1), "the sparkline's own size")
        val wide = boundsOf("MeterGroup_$KEY.Bar").width.value
        val bar = boundsOf("MeterGroup_$KEY.Bar").height.value
        val meter = fileOf("MeterGroup")
        val cut = Regex("<clipPath[^>]*><path d=\"([^\"]+)\"").find(meter)!!.groupValues[1]
        val ys = Regex("[ML]?[-\\d.]+ ([-\\d.]+)").findAll(cut).map { it.groupValues[1].toFloat() }.toList()
        assertTrue(ys.max() <= bar + 0.5f, "the bar drawn $bar tall: $cut")
        assertTrue(">Apps: 30<" in meter, "the legend")
        val meterBox = Regex("<svg[^>]* width=\"([\\d.]+)\"").find(meter)!!.groupValues[1].toFloat()
        assertEquals(wide, meterBox, 0.5f, "as wide as its bar")
        val ring = fileOf("ProgressCircle")
        val ringBox = Regex("<svg[^>]* width=\"([\\d.]+)\" height=\"([\\d.]+)\"").find(ring)!!.groupValues
        val ringWide = boundsOf("ProgressCircle_$KEY").width.value
        assertEquals(listOf(ringWide, ringWide), ringBox.drop(1).map { it.toFloat() }, "the ring's own size")
    }

    /** A chart with values says nothing of having none in its file; one with none says so. */
    @Test
    fun only_a_chart_with_no_values_says_so_in_its_file() = runComposeUiTest {
        var full by mutableStateOf(true)
        setContent {
            TestTheme {
                Column(Modifier.width(320.dp)) {
                    val slices = if (full) SLICES else emptyList()
                    PantrixPieChart(slices, PLOT, tagKey = KEY, export = svg())
                    val known = if (full) SKILLS else emptyList()
                    val skills = RadarSeries("s", "Skills", known, x = { it.first }, y = { it.second })
                    PantrixRadarChart(listOf(skills), PLOT, tagKey = KEY, export = svg())
                    // One series with points and one with none: the chart has values.
                    val shots = ScatterSeries("s", "Shots", listOf(1 to 2), x = { it.first }, y = { it.second })
                    val nothing = emptyList<Pair<Int, Int>>()
                    val none = ScatterSeries("n", "None", nothing, x = { it.first }, y = { it.second })
                    val series = if (full) listOf(shots, none) else listOf(none)
                    PantrixScatterChart(series, PLOT, tagKey = KEY, export = svg())
                    PantrixFunnelChart(if (full) STAGES else emptyList(), PLOT, tagKey = KEY, export = svg())
                }
            }
        }
        val kinds = listOf("PieChart", "RadarChart", "ScatterChart", "Funnel")
        kinds.forEach { assertFalse(">No data<" in fileOf(it), "$it with values says it has none") }
        full = false
        waitForIdle()
        kinds.forEach { assertTrue(">No data<" in fileOf(it), "$it with no values does not say so") }
    }

    /**
     * A file made while the chart is still coming in is of the chart as it will be: the same as one made once it
     * is in.
     */
    @Test
    fun a_file_made_while_the_chart_comes_in_is_of_the_chart_as_it_is() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            TestTheme(motion = PantrixMotion(reduceMotion = false)) {
                Column(Modifier.width(320.dp)) {
                    PantrixPieChart(SLICES, PLOT, labels = ChartDataLabels(), tagKey = KEY, export = svg())
                    val skills = RadarSeries("s", "Skills", SKILLS, x = { it.first }, y = { it.second })
                    val ten = ChartAxis(max = 10.0)
                    PantrixRadarChart(listOf(skills), PLOT, yAxis = ten, tagKey = KEY, export = svg())
                    val doubled = SKILLS.map { it.first to it.second * 2 }
                    val twice = RadarSeries("s", "Skills", doubled, x = { it.first }, y = { it.second })
                    PantrixRadarChart(listOf(twice), PLOT, yAxis = ten, tagKey = "twice", export = svg())
                    val shots = ScatterSeries("s", "Shots", listOf(1 to 20), x = { it.first }, y = { it.second })
                    PantrixScatterChart(listOf(shots), PLOT, tagKey = KEY, export = svg())
                }
            }
        }
        advanceTimeByFrame()
        val kinds = listOf("PieChart", "RadarChart", "ScatterChart")
        val early = kinds.map { fileOf(it) }
        // Whole, the pie writes its shares, and a web of other values is another web.
        val words = Regex(">([^<]+)</text>").findAll(early[0]).map { it.groupValues[1] }.toList()
        assertTrue("60%" in words, "the pie's shares: $words")
        files.clear()
        onNodeWithTag("RadarChart_twice.Export").performClick()
        waitForIdle()
        assertTrue(files.single().bytes.decodeToString() != early[1], "two webs of other values drew one web")
        advanceTimeBy(COME_IN)
        assertEquals(early, kinds.map { fileOf(it) })
    }

    /** Laid out from the left, a status tracker's first block is drawn at the left of its file. */
    @Test
    fun a_status_tracker_s_blocks_stand_in_their_order_in_the_file() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.width(320.dp)) {
                    val blocks = listOf(StatusBlock("Up", Color.Red), StatusBlock("Down", Color.Blue))
                    PantrixStatusTracker(blocks, tagKey = KEY, export = svg())
                }
            }
        }
        val made = fileOf("StatusTracker")

        fun leftOf(fill: String): Float =
            Regex("<path d=\"M([-\\d.]+) [^\"]*\" fill=\"$fill\"").find(made)!!.groupValues[1].toFloat()
        assertTrue(leftOf("#ff0000") < leftOf("#0000ff"), made)
    }

    /** A chart is a group to a screen reader, its own buttons in it, with an export or without. */
    @Test
    fun a_chart_and_its_buttons_are_one_group() = runComposeUiTest {
        var given by mutableStateOf<ChartExport?>(null)
        setContent {
            TestTheme {
                Column(Modifier.width(320.dp)) {
                    PantrixPieChart(SLICES, PLOT, tagKey = KEY, export = given)
                    val skills = RadarSeries("s", "S", SKILLS, x = { it.first }, y = { it.second })
                    PantrixRadarChart(listOf(skills), PLOT, tagKey = KEY, export = given)
                    PantrixFunnelChart(STAGES, PLOT, tagKey = KEY, export = given)
                    val shots = ScatterSeries("s", "S", listOf(1 to 2), x = { it.first }, y = { it.second })
                    PantrixScatterChart(listOf(shots), PLOT, tagKey = KEY, export = given)
                }
            }
        }
        val tags = listOf("PieChart", "RadarChart", "Funnel", "ScatterChart")
        repeat(2) {
            tags.forEach { tag ->
                val config = onNodeWithTag("${tag}_$KEY").fetchSemanticsNode().config
                val group = config.getOrNull(SemanticsProperties.IsTraversalGroup)
                assertEquals(true, group, "$tag, export $given")
            }
            given = svg()
            waitForIdle()
        }
    }

    /**
     * A scale of colours stands in a picture under what is drawn above [top], its row in the middle of the
     * picture's width: the least written, a gap, the bar a hundred and twenty long in a run of colour from its start
     * to its end, a gap, and the most, each up and down in the middle of the row, which is as tall as the taller of
     * the bar and the words. From the right the most comes first.
     */
    @Test
    fun a_scale_of_colours_stands_in_the_middle_of_its_row() = runComposeUiTest {
        var writing: ChartWriting? = null
        setContent { TestTheme { writing = rememberChartWriting() } }
        waitForIdle()
        val style = ChartStyle(legendGap = 8.dp, swatchSize = 12.dp, swatchGap = 4.dp, barRadius = 0.dp)
        val shades = HeatmapShades(ChartColorScale(), least = 1.0, most = 4.0, ChartLook(style, PLAIN_LOOK.paint, null))
        val picture = HeatmapScalePicture(shades, { "${it.toInt()}" }, checkNotNull(writing))

        fun drawn(direction: LayoutDirection): List<VectorStep> {
            val canvas = VectorCanvas()
            val box = Size(300f, 100f)
            CanvasDrawScope().draw(Density(1f), direction, canvas, box) { with(picture) { draw(top = 50f) } }
            return canvas.steps
        }
        val steps = drawn(LayoutDirection.Ltr)
        val (least, most) = steps.filterIsInstance<Words>()
        assertEquals("1" to "4", least.text to most.text)
        val tall = maxOf(12f, least.height, most.height)
        assertEquals(8f + tall, picture.height(300f, Density(1f)))
        val middle = 50f + 8f + tall / 2f
        val bar = steps.filterIsInstance<Filled>().single()
        val xs = bar.path.steps.mapNotNull { (it as? LineTo)?.x ?: (it as? MoveTo)?.x }
        val ys = bar.path.steps.mapNotNull { (it as? LineTo)?.y ?: (it as? MoveTo)?.y }
        val across = least.width + 4f + 120f + 4f + most.width
        // Placed as the picture places it: a half pixel goes up, as Android's words can leave one.
        val start = ((300f - across) / 2f).roundToInt().toFloat()
        assertEquals(start, least.x, "the row in the middle")
        assertEquals(start + least.width + 4f, xs.min(), "the bar after the least and a gap")
        assertEquals(xs.min() + 120f, xs.max(), "a hundred and twenty long")
        assertEquals((xs.max() + 4f).roundToInt().toFloat(), most.x, "the most after the bar and a gap")
        assertEquals(middle - 6f to middle + 6f, ys.min() to ys.max(), "the bar in the middle of the row")
        assertEquals(middle, least.top + least.height / 2f, 0.5f, "the least in the middle of the row")
        val fade = bar.ink as Fade
        assertEquals(Offset(xs.min(), middle) to Offset(xs.max(), middle), fade.from to fade.to, "along the bar")
        val back = drawn(LayoutDirection.Rtl).filterIsInstance<Words>()
        assertEquals(listOf("4", "1"), back.map { it.text }, "from the right, the most first")
    }

    /** A chart under its buttons is placed at their row's start, and stays as wide as it is where they are not. */
    @Test
    fun a_chart_under_its_buttons_keeps_its_place_and_width() = runComposeUiTest {
        var given by mutableStateOf<ChartExport?>(null)
        setContent {
            TestTheme {
                Column(Modifier.width(320.dp)) {
                    PantrixProgressCircle(40, tagKey = KEY, export = given)
                    PantrixFunnelChart(STAGES, PLOT, tagKey = KEY, export = given)
                }
            }
        }
        val ring = boundsOf("ProgressCircle_$KEY").width
        given = svg()
        waitForIdle()
        assertEquals(ring, boundsOf("ProgressCircle_$KEY").width, "as wide as the ring, the button narrower")
        assertEquals(boundsOf("Funnel_$KEY").left, boundsOf("Funnel_$KEY.Plot").left, "at the row's start")
    }

    private companion object {
        const val KEY = "kinds"
        val PLOT = Modifier.height(180.dp)
        const val COME_IN = 5_000L
        val SLICES = listOf(PieSlice("a", "Apples", 3), PieSlice("p", "Pears", 2))
        val STAGES = listOf(FunnelStage("v", "Visits", 10), FunnelStage("b", "Buys", 4))
        val SKILLS = listOf("Speed" to 3, "Range" to 5, "Power" to 4)
        val CELLS = listOf(
            Triple("Mon", "Day", 1),
            Triple("Tue", "Day", 2),
            Triple("Mon", "Night", 3),
            Triple("Tue", "Night", 4)
        )
    }
}
