package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartMark
import com.pantrixui.android.components.chart.cartesian.ChartOrientation
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartStacking
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.PantrixChart
import com.pantrixui.android.components.chart.cartesian.PlotGeometry
import com.pantrixui.android.components.chart.cartesian.cartesianModel
import com.pantrixui.android.components.chart.cartesian.swatchIn
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.export.ChartExport
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The chart of the tests, and its parts. */
internal const val CHART = "Chart_visits"
internal const val CHART_PLOT = "$CHART.Plot"
internal const val CHART_TOOLTIP = "$CHART.Tooltip"

/** The strip of the place [number] of the tests' chart, counted from one. */
internal fun chartPlace(number: Int): String = "$CHART.Point_$number"

/** The legend's entry of the series with the key [series]. */
internal fun chartLegend(series: String): String = "$CHART.Legend_$series"

/** A month of the tests' chart: its name, and how many came by a desktop and by a phone. */
internal data class MonthOfVisits(
    val name: String,
    val desktop: Int?,
    val mobile: Int?
)

/** Four months. The desktop's values are the higher at each of them but the third. */
internal val FOUR_MONTHS = listOf(
    MonthOfVisits("Jan", desktop = 100, mobile = 40),
    MonthOfVisits("Feb", desktop = 300, mobile = 80),
    MonthOfVisits("Mar", desktop = 200, mobile = 320),
    MonthOfVisits("Apr", desktop = 400, mobile = 60)
)

/** The two series of the tests' chart, read from [months]. */
internal fun visitSeries(months: List<MonthOfVisits> = FOUR_MONTHS): List<ChartSeries> = listOf(
    LineSeries("desktop", "Desktop", months, x = { it.name }, y = { it.desktop }),
    LineSeries("mobile", "Mobile", months, x = { it.name }, y = { it.mobile })
)

/** The two series of the tests' chart as bars, read from [months]: side by side, or on one another in [stack]. */
internal fun visitBars(
    months: List<MonthOfVisits> = FOUR_MONTHS,
    stack: String? = null
): List<ChartSeries> = listOf(
    BarSeries("desktop", "Desktop", months, x = { it.name }, y = { it.desktop }, stack = stack),
    BarSeries("mobile", "Mobile", months, x = { it.name }, y = { it.mobile }, stack = stack)
)

/** The tests' chart: [series] in a box [width] wide, tagged [CHART]. */
@SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
@Composable
internal fun Visits(
    series: List<ChartSeries> = visitSeries(),
    modifier: Modifier = Modifier,
    width: Dp = CHART_WIDTH,
    xAxis: ChartAxis? = ChartAxis(),
    yAxis: ChartAxis? = ChartAxis(),
    secondYAxis: ChartAxis? = ChartAxis(),
    marks: List<ChartMark> = emptyList(),
    stacking: ChartStacking = ChartStacking.Normal,
    orientation: ChartOrientation = ChartOrientation.Vertical,
    legend: ChartLegend? = ChartLegend(),
    tooltip: ChartTooltip? = ChartTooltip(),
    zoom: ChartZoom? = null,
    export: ChartExport? = null,
    empty: (@Composable () -> Unit)? = null,
    state: ChartState = rememberChartState(),
    description: String? = null,
    onSelect: ((ChartPoint) -> Unit)? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null
) {
    Box(Modifier.width(width)) {
        PantrixChart(
            series = series,
            modifier = modifier,
            xAxis = xAxis,
            yAxis = yAxis,
            secondYAxis = secondYAxis,
            marks = marks,
            stacking = stacking,
            orientation = orientation,
            legend = legend,
            tooltip = tooltip,
            zoom = zoom,
            export = export,
            empty = empty,
            state = state,
            description = description,
            onSelect = onSelect,
            style = style,
            colors = colors,
            tagKey = "visits"
        )
    }
}

/** A file's bytes as letters, a letter to a byte: a file with a picture in it is not all text. */
internal fun ByteArray.letters(): String = buildString {
    this@letters.forEach { append((it.toInt() and BYTE).toChar()) }
}

/** [packed] as a PDF's `RunLengthDecode` unpacks it: a count and its bytes, or a count and the byte it repeats. */
internal fun unpackedRuns(packed: ByteArray): List<Byte> {
    val out = ArrayList<Byte>()
    var at = 0
    while (at < packed.size) {
        val count = packed[at].toInt() and BYTE
        when {
            count == END_OF_RUNS -> {
                return out
            }

            count < END_OF_RUNS -> {
                for (index in 1..count + 1) out += packed[at + index]
                at += count + 2
            }

            else -> {
                repeat(REPEATS_FROM - count) { out += packed[at + 1] }
                at += 2
            }
        }
    }
    error("no mark at the end")
}

/** The texts of the tests' chart's tooltip, in the order they are read. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.tooltipTexts(): List<String> =
    onAllNodes(hasAnyAncestor(hasTestTag(CHART_TOOLTIP)) and hasText("", substring = true), useUnmergedTree = true)
        .fetchSemanticsNodes()
        .flatMap { node -> node.config[SemanticsProperties.Text].map { it.text } }

/** What a screen reader is told the node tagged [tag] is. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.saidOf(tag: String): String =
    onNodeWithTag(tag, useUnmergedTree = true)
        .fetchSemanticsNode()
        .config[SemanticsProperties.ContentDescription]
        .joinToString(" ")

/** Where the node tagged [tag] is, in the tests' root. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.boundsOf(tag: String): DpRect =
    onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot()

/**
 * A point of the plot, in the plot's own pixels: over the middle of the strip of the place [number], [down] of the
 * way from the plot's top to its foot.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.overPlace(
    number: Int,
    down: Float = 0.5f
): Offset {
    val plot = boundsOf(CHART_PLOT)
    val strip = boundsOf(chartPlace(number))
    val x = (strip.left + strip.right) / 2 - plot.left
    val y = strip.top + (strip.bottom - strip.top) * down - plot.top
    return with(density) { Offset(x.toPx(), y.toPx()) }
}

/** How wide the tests' chart is. */
internal val CHART_WIDTH = 400.dp

/** Where the moment [moment], in milliseconds from the start of 1970, stands along this plot. */
internal fun PlotGeometry.xOf(moment: Long): Float? = xOf(moment.toDouble())

/** The sample of this series in the legend and in the tooltip, as the first series of a chart with no patterns. */
internal val ChartSeries.swatch: Swatch
    get() = cartesianModel(listOf(this)).runs.single().swatchIn(PLAIN_LOOK)

/** A chart's look with no patterns, in colours that do not matter to what it is asked for. */
internal val PLAIN_LOOK: ChartLook = ChartLook(
    style = ChartStyle(),
    paint = ChartPaint(
        series = listOf(Color.Red),
        grid = Color.Red,
        axis = Color.Red,
        label = Color.Red,
        crosshair = Color.Red,
        tooltipContainer = Color.Red,
        tooltipBorder = Color.Red,
        tooltipText = Color.Red,
        tooltipLabel = Color.Red,
        disabled = Color.Red,
        ring = Color.Red
    ),
    tag = null
)

/** A byte's eight bits, read as a number from nought up. */
private const val BYTE = 0xFF

/** The count that ends a PDF's runs of bytes; under it, so many bytes and one more follow as they are. */
private const val END_OF_RUNS = 128

/** What a count of one byte repeated is taken from: the byte comes this less the count times. */
private const val REPEATS_FROM = 257
