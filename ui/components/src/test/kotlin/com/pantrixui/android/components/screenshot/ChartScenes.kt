package com.pantrixui.android.components.screenshot

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.bar.PantrixBarChart
import com.pantrixui.android.components.chart.candlestick.PantrixCandlestickChart
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.CandleKind
import com.pantrixui.android.components.chart.cartesian.CandlestickSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartOrientation
import com.pantrixui.android.components.chart.cartesian.ChartReferenceBand
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.ChartStacking
import com.pantrixui.android.components.chart.cartesian.ChartTime
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.chart.cartesian.ChartYAxis
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.PantrixChart
import com.pantrixui.android.components.chart.cartesian.RangeKind
import com.pantrixui.android.components.chart.cartesian.RangeSeries
import com.pantrixui.android.components.chart.common.ChartColorScale
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartDataLabelPosition
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartFill
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendAlignment
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.RadialGrid
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.funnel.FunnelRate
import com.pantrixui.android.components.chart.funnel.FunnelShape
import com.pantrixui.android.components.chart.funnel.FunnelStage
import com.pantrixui.android.components.chart.funnel.PantrixFunnelChart
import com.pantrixui.android.components.chart.gantt.GanttTask
import com.pantrixui.android.components.chart.gantt.PantrixGanttChart
import com.pantrixui.android.components.chart.gauge.GaugeSegment
import com.pantrixui.android.components.chart.gauge.PantrixGauge
import com.pantrixui.android.components.chart.heatmap.PantrixHeatmap
import com.pantrixui.android.components.chart.line.PantrixLineChart
import com.pantrixui.android.components.chart.metergroup.MeterItem
import com.pantrixui.android.components.chart.metergroup.PantrixMeterGroup
import com.pantrixui.android.components.chart.pie.PantrixPieChart
import com.pantrixui.android.components.chart.pie.PieOthers
import com.pantrixui.android.components.chart.pie.PieSlice
import com.pantrixui.android.components.chart.pie.PieSort
import com.pantrixui.android.components.chart.polar.PantrixPolarChart
import com.pantrixui.android.components.chart.polar.PolarSeries
import com.pantrixui.android.components.chart.radar.PantrixRadarChart
import com.pantrixui.android.components.chart.radar.RadarSeries
import com.pantrixui.android.components.chart.range.PantrixRangeChart
import com.pantrixui.android.components.chart.sankey.PantrixSankeyChart
import com.pantrixui.android.components.chart.sankey.SankeyAlign
import com.pantrixui.android.components.chart.sankey.SankeyLink
import com.pantrixui.android.components.chart.sankey.SankeyNode
import com.pantrixui.android.components.chart.sankey.SankeyOrder
import com.pantrixui.android.components.chart.scatter.BubbleSizes
import com.pantrixui.android.components.chart.scatter.PantrixScatterChart
import com.pantrixui.android.components.chart.scatter.ScatterSeries
import com.pantrixui.android.components.chart.sparkline.PantrixSparkline
import com.pantrixui.android.components.chart.sparkline.SparklineKind
import com.pantrixui.android.components.chart.statustracker.PantrixStatusTracker
import com.pantrixui.android.components.chart.statustracker.StatusBlock
import com.pantrixui.android.components.chart.treemap.PantrixTreemap
import com.pantrixui.android.components.chart.treemap.TreemapItem
import com.pantrixui.android.components.chart.waterfall.PantrixWaterfallChart
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.progresscircle.PantrixProgressCircle
import com.pantrixui.android.components.elements.progresscircle.ProgressCircleStyle
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.roundToInt
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * A chart three ways. Two lines read from the same months, the second in dashes with its points marked, with the
 * place that is pointed at marked, its tooltip beside it and the legend under them. An area that goes under nought,
 * rounded, with a title at each axis and its legend at the side. And a line on a fill of the brand's, where the
 * grid and the words come from what is written there.
 */
@Composable
internal fun ChartScene() {
    val colors = PantrixTheme.colors
    PageFrame {
        PantrixChart(
            series = listOf(
                LineSeries("desktop", "Desktop", CHART_MONTHS, x = { it.name }, y = { it.desktop }),
                LineSeries(
                    key = "mobile",
                    name = "Mobile",
                    data = CHART_MONTHS,
                    x = { it.name },
                    y = { it.mobile },
                    marker = ChartMarker.Circle,
                    dash = ChartDash.Dashed
                )
            ),
            modifier = Modifier.height(210.dp),
            state = remember { ChartState().also { it.selection = ChartSelection("Mar") } }
        )
        PantrixChart(
            series = listOf(
                LineSeries(
                    key = "profit",
                    name = "Profit",
                    data = CHART_MONTHS,
                    x = { it.name },
                    y = { (it.desktop - CHART_COSTS) * CHART_PRICE },
                    curve = ChartCurve.Smooth,
                    fill = ChartFill.Gradient
                )
            ),
            modifier = Modifier.height(170.dp),
            xAxis = ChartAxis(title = "Month"),
            yAxis = ChartAxis(title = "Profit"),
            legend = ChartLegend(position = ChartLegendPosition.End, always = true)
        )
        PantrixSurface(modifier = Modifier.fillMaxWidth(), color = colors.primary.color) {
            PantrixChart(
                series = listOf(
                    LineSeries(
                        key = "visits",
                        name = "Visits",
                        data = CHART_MONTHS,
                        x = { it.name },
                        y = { it.desktop },
                        color = colors.primary.onColor,
                        marker = ChartMarker.Diamond
                    )
                ),
                modifier = Modifier.padding(PantrixTheme.spacing.sm).height(120.dp)
            )
        }
    }
}

/**
 * Horizontal bars three ways. A ranking of long names with their values past the bars, a target across the rows and
 * the third place pointed at, its tooltip under it. Two series stacked, with their totals and the legend. And the
 * same laid out from the right, the names at the right and the bars going left.
 */
@Composable
internal fun HorizontalBarChartScene() {
    PageFrame {
        PantrixBarChart(
            data = RANKING.zip(CHART_MONTHS) { name, month -> name to month.desktop + month.mobile },
            x = { it.first },
            values = listOf(ChartValue("sold", "Sold") { it.second }),
            modifier = Modifier.height(200.dp),
            orientation = ChartOrientation.Horizontal,
            labels = ChartDataLabels(),
            marks = listOf(ChartReferenceLine(y = TARGET, label = "Target")),
            state = remember { ChartState().also { it.selection = ChartSelection("Portable charger") } }
        )
        PantrixBarChart(
            data = CHART_MONTHS,
            x = { it.name },
            values = listOf(
                ChartValue("desktop", "Desktop") { it.desktop },
                ChartValue("mobile", "Mobile") { it.mobile }
            ),
            modifier = Modifier.height(180.dp),
            stacking = ChartStacking.Normal,
            orientation = ChartOrientation.Horizontal,
            labels = ChartDataLabels(total = true)
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            PantrixBarChart(
                data = CHART_MONTHS.take(FEW_MONTHS),
                x = { it.name },
                values = listOf(ChartValue("desktop", "Desktop") { it.desktop }),
                modifier = Modifier.height(110.dp),
                orientation = ChartOrientation.Horizontal
            )
        }
    }
}

/**
 * Bars three ways. Two series side by side, with the place that is pointed at shaded and its tooltip beside it. A
 * stack of what was sold and added over what came back, which goes under nought, with its legend at the side. And
 * bars under a rounded line that goes through the middles of their bands.
 */
@Composable
internal fun BarChartScene() {
    PageFrame {
        PantrixBarChart(
            data = CHART_MONTHS,
            x = { it.name },
            values = listOf(
                ChartValue("desktop", "Desktop") { it.desktop },
                ChartValue("mobile", "Mobile") { it.mobile }
            ),
            modifier = Modifier.height(200.dp),
            state = remember { ChartState().also { it.selection = ChartSelection("Mar") } }
        )
        PantrixChart(
            series = listOf(
                BarSeries("sold", "Sold", CHART_MONTHS, x = { it.name }, y = { it.desktop }, stack = "net"),
                BarSeries("added", "Added", CHART_MONTHS, x = { it.name }, y = { it.mobile }, stack = "net"),
                BarSeries("returned", "Returned", CHART_MONTHS, x = { it.name }, y = { -it.mobile / 2 }, stack = "net")
            ),
            modifier = Modifier.height(170.dp),
            legend = ChartLegend(position = ChartLegendPosition.End)
        )
        PantrixChart(
            series = listOf(
                BarSeries("visits", "Visits", CHART_MONTHS, x = { it.name }, y = { it.desktop }),
                LineSeries(
                    key = "trend",
                    name = "Trend",
                    data = CHART_MONTHS,
                    x = { it.name },
                    y = { (it.desktop + it.mobile) / 2 },
                    curve = ChartCurve.Smooth,
                    marker = ChartMarker.Circle
                )
            ),
            modifier = Modifier.height(130.dp),
            legend = null
        )
    }
}

/**
 * What a chart draws besides its series. Bars read by one axis under a line read by a second, which is written at
 * the other side, with a line at a target. Lines with a band between two values, a line at a place and a band
 * between two places. And a stack with its values written inside its bars, over bars with theirs at their ends.
 */
@Composable
internal fun ChartMarksScene() {
    PageFrame {
        PantrixChart(
            series = listOf(
                BarSeries("visits", "Visits", CHART_MONTHS, x = { it.name }, y = { it.desktop }),
                LineSeries(
                    key = "share",
                    name = "Share",
                    data = CHART_MONTHS,
                    x = { it.name },
                    y = { it.mobile / 400.0 },
                    marker = ChartMarker.Circle,
                    axis = ChartYAxis.Second
                )
            ),
            modifier = Modifier.height(190.dp),
            yAxis = ChartAxis(title = "Visits"),
            secondYAxis = ChartAxis(title = "Share", format = { "${(it * 100).roundToInt()}%" }),
            marks = listOf(ChartReferenceLine(y = 250, label = "Target"))
        )
        PantrixLineChart(
            data = CHART_MONTHS,
            x = { it.name },
            values = listOf(
                ChartValue("desktop", "Desktop") { it.desktop },
                ChartValue("mobile", "Mobile") { it.mobile }
            ),
            modifier = Modifier.height(160.dp),
            marks = listOf(
                ChartReferenceBand(y1 = 100, y2 = 200, label = "Usual"),
                ChartReferenceLine(x = "Feb", label = "Launch", dash = ChartDash.Dotted),
                ChartReferenceBand(x1 = "Apr", x2 = "May", label = "Sale")
            ),
            legend = null
        )
        PantrixBarChart(
            data = CHART_MONTHS,
            x = { it.name },
            values = listOf(
                ChartValue("desktop", "Desktop") { it.desktop },
                ChartValue("mobile", "Mobile") { it.mobile }
            ),
            modifier = Modifier.height(170.dp),
            stacking = ChartStacking.Normal,
            labels = ChartDataLabels(),
            legend = null
        )
        PantrixBarChart(
            data = CHART_MONTHS,
            x = { it.name },
            values = listOf(ChartValue("net", "Net") { it.desktop - it.mobile * 2 }),
            modifier = Modifier.height(150.dp),
            labels = ChartDataLabels()
        )
    }
}

/**
 * A pie four ways. A whole pie with each slice's share written on it, the slice that is pointed at standing out
 * under its tooltip, over its legend. A ring with its total in its hole and its legend beside it. And, side by
 * side, a ring in colours of its own with no gaps between its slices, and a pie with nothing in it.
 */
@Composable
internal fun PieChartScene() {
    val colors = PantrixTheme.colors
    val own = listOf(colors.primary.color, colors.success.color, colors.warning.color, colors.danger.color)
    PageFrame {
        PantrixPieChart(
            slices = PIE_SOURCES,
            modifier = Modifier.height(210.dp),
            labels = ChartDataLabels(),
            state = remember { ChartState().also { it.selection = ChartSelection("search") } }
        )
        PantrixPieChart(
            slices = PIE_SOURCES,
            modifier = Modifier.height(170.dp),
            hole = 0.6f,
            center = { PantrixText(text = "1,000", style = PantrixTheme.typography.title) },
            legend = ChartLegend(position = ChartLegendPosition.End)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
            PantrixPieChart(
                slices = PIE_SOURCES.mapIndexed { index, slice ->
                    PieSlice(slice.key, slice.name, slice.value, own[index])
                },
                modifier = Modifier.weight(1f).height(130.dp),
                hole = 0.4f,
                labels = ChartDataLabels(),
                legend = null,
                style = ChartStyle(sliceGap = 0.dp)
            )
            PantrixPieChart(
                slices = listOf(PieSlice("none", "None", null)),
                modifier = Modifier.weight(1f).height(130.dp),
                hole = 0.6f,
                legend = null
            )
        }
    }
}

/**
 * A pie's options. A half ring from nine o'clock to three, its total in the hole of the half that is drawn. And a
 * pie of eight browsers, the largest first and the smallest gathered into one, last, with each slice's name and share
 * written beside the pie and a line from each slice to its words.
 */
@Composable
internal fun PieOptionsScene() {
    PageFrame {
        PantrixPieChart(
            slices = PIE_SOURCES,
            modifier = Modifier.height(150.dp),
            hole = 0.6f,
            startAngle = 270f,
            sweepAngle = 180f,
            center = { PantrixText(text = "1,000", style = PantrixTheme.typography.title) },
            legend = null
        )
        PantrixPieChart(
            slices = PIE_BROWSERS,
            modifier = Modifier.height(200.dp),
            sort = PieSort.Descending,
            others = PieOthers(share = 0.05f),
            labels = ChartDataLabels(position = ChartDataLabelPosition.Outside),
            legend = null
        )
    }
}

/**
 * A gauge four ways. An arc filled up to its reading, which is written in its middle with the scale's two ends under
 * the arc's. One with three ranges in colours of their own, filled in the colour of the range the reading has
 * reached. One with a needle that is read against the ranges in their full colours, its reading under the hub. And,
 * side by side, a thinner gauge on a scale that begins under nought, and one with no reading.
 */
@Composable
internal fun GaugeScene() {
    val colors = PantrixTheme.colors
    val ranges = listOf(
        GaugeSegment(upTo = 60, color = colors.success.color, name = "Normal"),
        GaugeSegment(upTo = 85, color = colors.warning.color, name = "High"),
        GaugeSegment(upTo = 100, color = colors.danger.color, name = "Critical")
    )
    PageFrame {
        PantrixGauge(value = 32, modifier = Modifier.height(150.dp), max = 50, format = { "${it.toInt()} GB" })
        PantrixGauge(value = 72, modifier = Modifier.height(150.dp), segments = ranges, format = { "${it.toInt()}%" })
        PantrixGauge(
            value = 40,
            modifier = Modifier.height(150.dp),
            segments = ranges,
            needle = true,
            format = { "${it.toInt()}%" }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
            PantrixGauge(
                value = 7.5,
                modifier = Modifier.weight(1f).height(120.dp),
                min = -20,
                max = 40,
                needle = true,
                style = ChartStyle(gaugeWidth = 8.dp)
            )
            PantrixGauge(value = null, modifier = Modifier.weight(1f).height(120.dp))
        }
    }
}

/**
 * A progress circle as it fills, at nought, a quarter, three quarters and the whole. In three sizes, the largest with
 * its share written in its middle. And in colours of its own, with a track of its own, and on a fill of the brand's,
 * where it is drawn in what is written there.
 */
@Composable
internal fun ProgressCircleScene() {
    val colors = PantrixTheme.colors
    val gap = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ScreenshotFrame {
        Row(horizontalArrangement = gap, verticalAlignment = Alignment.CenterVertically) {
            PantrixProgressCircle(value = 0)
            PantrixProgressCircle(value = 25)
            PantrixProgressCircle(value = 75)
            PantrixProgressCircle(value = 100)
        }
        Row(horizontalArrangement = gap, verticalAlignment = Alignment.CenterVertically) {
            PantrixProgressCircle(value = 3, max = 8, style = ProgressCircleStyle(size = 32.dp, strokeWidth = 4.dp))
            PantrixProgressCircle(value = 3, max = 8)
            PantrixProgressCircle(value = 3, max = 8, style = ProgressCircleStyle(size = 96.dp, strokeWidth = 10.dp)) {
                PantrixText(text = "3/8", style = PantrixTheme.typography.title)
            }
        }
        Row(horizontalArrangement = gap, verticalAlignment = Alignment.CenterVertically) {
            PantrixProgressCircle(value = 35, color = colors.success.color)
            PantrixProgressCircle(value = 80, color = colors.warning.color, trackColor = colors.divider)
            PantrixProgressCircle(value = 97, color = colors.danger.color)
            PantrixSurface(color = colors.primary.color) {
                PantrixProgressCircle(value = 60, modifier = Modifier.padding(PantrixTheme.spacing.sm))
            }
        }
    }
}

/**
 * A meter group three ways: three amounts of a storage with what is left of it and the legend under the bar; the
 * same with its legend above, at the start; and a thicker bar with square ends, no gaps and no legend, in colours
 * of its own.
 */
@Composable
internal fun MeterGroupScene() {
    val colors = PantrixTheme.colors
    val own = listOf(colors.primary.color, colors.success.color, colors.warning.color)
    ScreenshotFrame {
        PantrixMeterGroup(items = METER_PARTS, max = METER_WHOLE, format = { "${it.toInt()} GB" })
        PantrixMeterGroup(
            items = METER_PARTS,
            max = METER_WHOLE,
            legend = ChartLegend(position = ChartLegendPosition.Top, alignment = ChartLegendAlignment.Start)
        )
        PantrixMeterGroup(
            items = METER_PARTS.mapIndexed { index, item -> MeterItem(item.key, item.name, item.value, own[index]) },
            max = METER_WHOLE,
            legend = null,
            style = ChartStyle(meterHeight = 16.dp, barRadius = 0.dp, sliceGap = 0.dp)
        )
    }
}

/** The parts of a meter's scene, and the whole they are parts of. */
private val METER_PARTS = listOf(
    MeterItem("apps", "Apps", value = 16),
    MeterItem("photos", "Photos", value = 24),
    MeterItem("system", "System", value = 10)
)

private const val METER_WHOLE = 64

/**
 * A status tracker twice: two weeks of a service with the day it was down pointed at, its name under the row and
 * the other days faint; and the same days as taller blocks with sharp corners, wider gaps and no line under them.
 */
@Composable
internal fun StatusTrackerScene() {
    val colors = PantrixTheme.colors
    val days = List(TRACKER_DAYS) { index ->
        when (index) {
            TRACKER_SLOW -> StatusBlock("Day ${index + 1}: slow", colors.warning.color)
            TRACKER_DOWN -> StatusBlock("Day ${index + 1}: down", colors.danger.color)
            TRACKER_UNKNOWN -> StatusBlock("Day ${index + 1}: no record")
            else -> StatusBlock("Day ${index + 1}: up", colors.success.color)
        }
    }
    ScreenshotFrame {
        PantrixStatusTracker(
            blocks = days,
            state = remember { ChartState().also { it.selection = ChartSelection(TRACKER_DOWN) } }
        )
        PantrixStatusTracker(
            blocks = days,
            caption = false,
            style = ChartStyle(trackerHeight = 48.dp, barGap = 6.dp, barRadius = 0.dp)
        )
    }
}

/** How many days a tracker's scene has, and which of them was slow, which down and which has no record. */
private const val TRACKER_DAYS = 14

private const val TRACKER_SLOW = 4

private const val TRACKER_DOWN = 9

private const val TRACKER_UNKNOWN = 12

/**
 * A sparkline as a line, an area and bars of the same run; a line with gaps in it beside bars that go under nought;
 * and a wider one, an area in a colour of its own.
 */
@Composable
internal fun SparklineScene() {
    val gap = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ScreenshotFrame {
        Row(horizontalArrangement = gap) {
            SparklineKind.entries.forEach { kind -> PantrixSparkline(values = SPARK_RUN, kind = kind) }
        }
        Row(horizontalArrangement = gap) {
            PantrixSparkline(values = SPARK_GAPPED)
            PantrixSparkline(values = SPARK_BALANCE, kind = SparklineKind.Bar)
        }
        PantrixSparkline(
            values = SPARK_RUN,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            kind = SparklineKind.Area,
            color = PantrixTheme.colors.success.color
        )
    }
}

/**
 * A sparkline's options: a rounded line with its last value marked over a dashed target, a line that steps after
 * each value, and bars whose last is marked over a target; under them, on one scale from nought to twelve, a run
 * that rises past its top and is cut there, drawn thicker by a style of its own.
 */
@Composable
internal fun SparklineOptionsScene() {
    val gap = Arrangement.spacedBy(PantrixTheme.spacing.md)
    ScreenshotFrame {
        Row(horizontalArrangement = gap) {
            PantrixSparkline(values = SPARK_RUN, curve = ChartCurve.Smooth, markLast = true, reference = 6)
            PantrixSparkline(values = SPARK_RUN, curve = ChartCurve.StepAfter, markLast = true)
            PantrixSparkline(values = SPARK_RUN, kind = SparklineKind.Bar, markLast = true, reference = 6)
        }
        PantrixSparkline(
            values = SPARK_PAST,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            kind = SparklineKind.Area,
            style = ChartStyle(lineWidth = 3.dp, markerSize = 10.dp),
            markLast = true,
            min = 0,
            max = 12
        )
    }
}

/** The runs of a sparkline's scene, written as a reader would list them: a dash is a value that is missing. */
private val SPARK_RUN = run("3 5 4 7 6 9 8 12")

private val SPARK_GAPPED = run("4 6 5 - - 8 9 - 11")

private val SPARK_BALANCE = run("6 3 -2 -4 2 5 8")

private val SPARK_PAST = run("2 4 3 7 9 14 11 10")

private fun run(values: String): List<Int?> = values.split(' ').map { it.toIntOrNull() }

/** The slices of a pie's scene: a half, three tenths, fifteen hundredths and a twentieth of a thousand. */
private val PIE_SOURCES = listOf(
    PieSlice("direct", "Direct", value = 500),
    PieSlice("search", "Search", value = 300),
    PieSlice("social", "Social", value = 150),
    PieSlice("mail", "Mail", value = 50)
)

/** Eight browsers that come to a thousand, in no order of size: five of them less than five hundredths each. */
private val PIE_BROWSERS = listOf(
    PieSlice("safari", "Safari", value = 198),
    PieSlice("firefox", "Firefox", value = 42),
    PieSlice("chrome", "Chrome", value = 612),
    PieSlice("opera", "Opera", value = 24),
    PieSlice("edge", "Edge", value = 54),
    PieSlice("uc", "UC", value = 17),
    PieSlice("samsung", "Samsung", value = 31),
    PieSlice("yandex", "Yandex", value = 22)
)

/** A month of a chart's scene: its name, and what came by a desktop and by a phone. */
private class ChartMonth(
    val name: String,
    val desktop: Int,
    val mobile: Int
)

/**
 * Charts whose patterns are on: bars with a texture each after the first, with their samples in the legend; lines
 * whole, dashed and dotted; and a pie whose slices after the first are textured.
 */
@Composable
internal fun ChartPatternsScene() {
    PageFrame {
        val patterns = ChartStyle(patterns = true)
        val values = listOf(
            ChartValue<ChartMonth>("desktop", "Desktop") { it.desktop },
            ChartValue("mobile", "Mobile") { it.mobile },
            ChartValue("mean", "Mean") { (it.desktop + it.mobile) / 2 }
        )
        PantrixBarChart(
            data = CHART_MONTHS,
            x = { it.name },
            values = values,
            modifier = Modifier.height(160.dp),
            style = patterns
        )
        PantrixLineChart(
            data = CHART_MONTHS,
            x = { it.name },
            values = values,
            modifier = Modifier.height(140.dp),
            style = patterns
        )
        PantrixPieChart(
            slices = CHART_MONTHS.map { PieSlice(it.name.lowercase(), it.name, it.desktop) },
            modifier = Modifier.height(160.dp),
            style = patterns
        )
    }
}

/** The names of a ranking of the horizontal bars' scene: one too long to be written whole. */
private val RANKING = listOf(
    "Wireless headphones",
    "Smart watch",
    "Portable charger",
    "Bluetooth speaker",
    "A high resolution webcam for meetings"
)

/** The target of the ranking, and how many months the scene's chart laid out from the right has. */
private const val TARGET = 300

private const val FEW_MONTHS = 3

private val CHART_MONTHS = listOf(
    ChartMonth("Jan", desktop = 186, mobile = 80),
    ChartMonth("Feb", desktop = 305, mobile = 200),
    ChartMonth("Mar", desktop = 237, mobile = 120),
    ChartMonth("Apr", desktop = 73, mobile = 190),
    ChartMonth("May", desktop = 209, mobile = 130),
    ChartMonth("Jun", desktop = 264, mobile = 140)
)

/** What a month costs, in visits, and what a visit brings: a profit that is under nought in a poor month. */
private const val CHART_COSTS = 150

private const val CHART_PRICE = 1200

/**
 * A scatter chart twice. Two series of points, each in its own mark, with a line at a value up the chart, a band
 * from a value along it and the point that is pointed at under its tooltip, over the legend. And bubbles sized by a
 * third value, each called by its name, with no legend.
 */
@Composable
internal fun ScatterChartScene() {
    PageFrame {
        PantrixScatterChart(
            series = listOf(
                ScatterSeries("morning", "Morning", SCATTER_MORNING, x = { it.along }, y = { it.up }),
                ScatterSeries(
                    key = "evening",
                    name = "Evening",
                    data = SCATTER_EVENING,
                    x = { it.along },
                    y = { it.up },
                    marker = ChartMarker.Square
                )
            ),
            modifier = Modifier.height(SCATTER_TALL),
            xAxis = ChartAxis(title = "Heat"),
            yAxis = ChartAxis(title = "Sold"),
            marks = listOf(
                ChartReferenceBand(x1 = SCATTER_HOT_FROM, label = "Hot"),
                ChartReferenceLine(y = SCATTER_TARGET, label = "Target")
            ),
            state = remember { ChartState().also { it.selection = ChartSelection(x = 2, series = "morning") } }
        )
        PantrixScatterChart(
            series = listOf(
                ScatterSeries(
                    key = "products",
                    name = "Products",
                    data = SCATTER_PRODUCTS,
                    x = { it.along },
                    y = { it.up },
                    size = { it.size },
                    label = { it.name }
                )
            ),
            modifier = Modifier.height(SCATTER_SHORT),
            sizes = BubbleSizes(title = "Sales")
        )
    }
}

/** A point of the scatter scene: where it stands, and for a bubble how large it is and what it is called. */
private class ScenePoint(
    val along: Int,
    val up: Int,
    val size: Int = 0,
    val name: String = ""
)

private val SCATTER_MORNING = listOf(
    ScenePoint(along = 12, up = 30),
    ScenePoint(along = 16, up = 48),
    ScenePoint(along = 19, up = 62),
    ScenePoint(along = 23, up = 70),
    ScenePoint(along = 27, up = 96),
    ScenePoint(along = 31, up = 118)
)

private val SCATTER_EVENING = listOf(
    ScenePoint(along = 13, up = 74),
    ScenePoint(along = 18, up = 88),
    ScenePoint(along = 22, up = 104),
    ScenePoint(along = 26, up = 128),
    ScenePoint(along = 30, up = 142)
)

private val SCATTER_PRODUCTS = listOf(
    ScenePoint(along = 10, up = 36, size = 2100, name = "Cable"),
    ScenePoint(along = 40, up = 44, size = 1260, name = "Mouse"),
    ScenePoint(along = 95, up = 43, size = 540, name = "Keyboard"),
    ScenePoint(along = 145, up = 46, size = 820, name = "Headset"),
    ScenePoint(along = 235, up = 45, size = 150, name = "Microphone"),
    ScenePoint(along = 280, up = 44, size = 360, name = "Disk")
)

private const val SCATTER_HOT_FROM = 28

private const val SCATTER_TARGET = 100

private val SCATTER_TALL = 230.dp

private val SCATTER_SHORT = 170.dp

/**
 * A radar chart twice. Two filled webs on straight rings, with the spoke that is pointed at and its tooltip, over
 * the legend. And, on round rings, a web in squares against a dashed target with no marks, neither filled.
 */
@Composable
internal fun RadarChartScene() {
    PageFrame {
        PantrixRadarChart(
            series = listOf(
                RadarSeries("ada", "Ada", RADAR_SKILLS, x = { it.skill }, y = { it.ada }),
                RadarSeries("grace", "Grace", RADAR_SKILLS, x = { it.skill }, y = { it.grace })
            ),
            modifier = Modifier.height(ROUND_TALL),
            state = remember { ChartState().also { it.selection = ChartSelection("Testing") } }
        )
        PantrixRadarChart(
            series = listOf(
                RadarSeries(
                    key = "team",
                    name = "Team",
                    data = RADAR_SKILLS,
                    x = { it.skill },
                    y = { it.ada },
                    filled = false,
                    marker = ChartMarker.Square
                ),
                RadarSeries(
                    key = "target",
                    name = "Target",
                    data = RADAR_SKILLS,
                    x = { it.skill },
                    y = { it.target },
                    filled = false,
                    marker = ChartMarker.None,
                    dash = ChartDash.Dashed
                )
            ),
            modifier = Modifier.height(ROUND_SHORT),
            grid = RadialGrid.Circle,
            legend = null
        )
    }
}

/** A skill of the radar scene: what two people and their target have of it. */
private class SceneSkill(
    val skill: String,
    val ada: Int,
    val grace: Int,
    val target: Int
)

private val RADAR_SKILLS = listOf(
    SceneSkill("Design", ada = 80, grace = 45, target = 70),
    SceneSkill("Code", ada = 95, grace = 60, target = 80),
    SceneSkill("Testing", ada = 55, grace = 90, target = 70),
    SceneSkill("Writing", ada = 40, grace = 75, target = 60),
    SceneSkill("Support", ada = 65, grace = 85, target = 70),
    SceneSkill("Planning", ada = 70, grace = 50, target = 80)
)

/**
 * A polar chart twice. Two series of bars side by side in each sector, round a hole, with the sector that is pointed
 * at and its tooltip, over the legend. And the same two on one another in a stack with no hole, the marked values
 * written over the bars.
 */
@Composable
internal fun PolarChartScene() {
    PageFrame {
        PantrixPolarChart(
            series = listOf(
                PolarSeries("visits", "Visits", POLAR_HOURS, x = { it.hour }, y = { it.visits }),
                PolarSeries("orders", "Orders", POLAR_HOURS, x = { it.hour }, y = { it.orders })
            ),
            modifier = Modifier.height(ROUND_TALL),
            hole = POLAR_HOLE,
            state = remember { ChartState().also { it.selection = ChartSelection("18") } }
        )
        PantrixPolarChart(
            series = listOf(
                PolarSeries("visits", "Visits", POLAR_HOURS, x = { it.hour }, y = { it.visits }, stack = "all"),
                PolarSeries("orders", "Orders", POLAR_HOURS, x = { it.hour }, y = { it.orders }, stack = "all")
            ),
            modifier = Modifier.height(ROUND_SHORT),
            legend = null
        )
    }
}

/** An hour of the polar scene: how many came then, and how many of them bought. */
private class SceneHour(
    val hour: String,
    val visits: Int,
    val orders: Int
)

private val POLAR_HOURS = listOf(
    SceneHour("00", visits = 12, orders = 4),
    SceneHour("03", visits = 6, orders = 2),
    SceneHour("06", visits = 18, orders = 7),
    SceneHour("09", visits = 54, orders = 26),
    SceneHour("12", visits = 78, orders = 41),
    SceneHour("15", visits = 66, orders = 30),
    SceneHour("18", visits = 92, orders = 58),
    SceneHour("21", visits = 40, orders = 17)
)

private const val POLAR_HOLE = 0.3f

private val ROUND_TALL = 230.dp

private val ROUND_SHORT = 190.dp

/**
 * A heatmap twice. A week by the hour in one run of shades, with the cell that is pointed at ringed under its
 * tooltip, the names of its columns and rows about it and its scale under it. And scores in five shades with the
 * values written in the cells, one cell that nothing fills, and the scale beside the cells.
 */
@Composable
internal fun HeatmapScene() {
    PageFrame {
        PantrixHeatmap(
            data = HEAT_WEEK,
            x = { it.column },
            y = { it.row },
            value = { it.value },
            modifier = Modifier.height(HEAT_TALL),
            state = remember { ChartState().also { it.selection = ChartSelection(HEAT_POINTED) } }
        )
        PantrixHeatmap(
            data = HEAT_SCORES,
            x = { it.column },
            y = { it.row },
            value = { it.value },
            modifier = Modifier.height(HEAT_SHORT),
            scale = ChartColorScale(min = 0.0, max = 100.0, steps = 5),
            labels = ChartDataLabels(),
            legend = ChartLegend(position = ChartLegendPosition.End)
        )
    }
}

/** A cell of the heatmap scenes: its column, its row, and its value where it has one. */
private class SceneCell(
    val column: String,
    val row: String,
    val value: Int?
)

private val HEAT_WEEK = listOf("Mon", "Tue", "Wed", "Thu", "Fri").flatMapIndexed { day, name ->
    listOf("9", "11", "13", "15", "17", "19").mapIndexed { slot, hour ->
        SceneCell(hour, name, value = 8 + day * 7 + slot * 9 + (day * slot * 5) % 23)
    }
}

private val HEAT_SCORES = listOf(
    SceneCell("Maths", "Ada", value = 92),
    SceneCell("Physics", "Ada", value = 85),
    SceneCell("Art", "Ada", value = 78),
    SceneCell("History", "Ada", value = 64),
    SceneCell("Maths", "Lin", value = 71),
    SceneCell("Physics", "Lin", value = 58),
    SceneCell("Art", "Lin", value = null),
    SceneCell("History", "Lin", value = 90),
    SceneCell("Maths", "Can", value = 45),
    SceneCell("Physics", "Can", value = 12),
    SceneCell("Art", "Can", value = 70),
    SceneCell("History", "Can", value = 81)
)

private const val HEAT_POINTED = 21

private val HEAT_TALL = 230.dp

private val HEAT_SHORT = 170.dp

/**
 * A treemap twice. Seven tiles by themselves, each in its own colour with its name and its value written in it,
 * the tile that is pointed at ringed under its tooltip. And three groups, each with its name over its tiles in the
 * group's colour.
 */
@Composable
internal fun TreemapScene() {
    PageFrame {
        PantrixTreemap(
            items = TREE_FOLDERS,
            modifier = Modifier.height(TREE_TALL),
            state = remember { ChartState().also { it.selection = ChartSelection("music") } }
        )
        PantrixTreemap(
            items = TREE_BUDGET,
            modifier = Modifier.height(TREE_TALL)
        )
    }
}

private val TREE_FOLDERS = listOf(
    TreemapItem("photos", "Photos", value = 148),
    TreemapItem("video", "Video", value = 96),
    TreemapItem("apps", "Apps", value = 64),
    TreemapItem("music", "Music", value = 41),
    TreemapItem("docs", "Documents", value = 27),
    TreemapItem("mail", "Mail", value = 14),
    TreemapItem("other", "Other", value = 9)
)

private val TREE_BUDGET = listOf(
    TreemapItem(
        key = "product",
        name = "Product",
        children = listOf(
            TreemapItem("engineering", "Engineering", value = 420),
            TreemapItem("design", "Design", value = 160),
            TreemapItem("research", "Research", value = 90)
        )
    ),
    TreemapItem(
        key = "growth",
        name = "Growth",
        children = listOf(
            TreemapItem("ads", "Ads", value = 240),
            TreemapItem("events", "Events", value = 110),
            TreemapItem("content", "Content", value = 70)
        )
    ),
    TreemapItem(
        key = "operations",
        name = "Operations",
        children = listOf(
            TreemapItem("support", "Support", value = 130),
            TreemapItem("office", "Office", value = 80),
            TreemapItem("legal", "Legal", value = 45)
        )
    )
)

private val TREE_TALL = 200.dp

/**
 * Scales of two colours. A week's visits from the theme's warning container to its danger colour, mixed in Oklab,
 * with the values written in the cells and the scale under them. And a budget's tiles shaded by their values, from
 * the theme's primary container to its primary colour, with the scale under them.
 */
@Composable
internal fun ShadeScalesScene() {
    val colors = PantrixTheme.colors
    PageFrame {
        PantrixHeatmap(
            data = HEAT_WEEK,
            x = { it.column },
            y = { it.row },
            value = { it.value },
            modifier = Modifier.height(HEAT_TALL),
            scale = ChartColorScale(color = colors.danger.color, low = colors.warning.container),
            labels = ChartDataLabels()
        )
        PantrixTreemap(
            items = TREE_BUDGET,
            modifier = Modifier.height(TREE_TALL),
            scale = ChartColorScale(color = colors.primary.color, low = colors.primary.container)
        )
    }
}

/**
 * Round charts with straight rings and fills of their own. Two series of bars side by side on a web of straight
 * rings with a hole, their ends straight on the rings' lines, filled with three fifths of their colours so that the
 * rings show through. And two webs, one filled with half its colour and the other with a twelfth.
 */
@Composable
internal fun RadialOptionsScene() {
    PageFrame {
        PantrixPolarChart(
            series = listOf(
                PolarSeries("visits", "Visits", POLAR_HOURS, x = { it.hour }, y = { it.visits }, fillAlpha = 0.6f),
                PolarSeries("orders", "Orders", POLAR_HOURS, x = { it.hour }, y = { it.orders }, fillAlpha = 0.6f)
            ),
            modifier = Modifier.height(ROUND_TALL),
            hole = POLAR_HOLE,
            grid = RadialGrid.Polygon
        )
        PantrixRadarChart(
            series = listOf(
                RadarSeries("ada", "Ada", RADAR_SKILLS, x = { it.skill }, y = { it.ada }, fillAlpha = 0.5f),
                RadarSeries("grace", "Grace", RADAR_SKILLS, x = { it.skill }, y = { it.grace }, fillAlpha = 0.08f)
            ),
            modifier = Modifier.height(ROUND_SHORT),
            legend = null
        )
    }
}

/**
 * Ranges three ways. A band between the coldest and the warmest of each day, with the day that is pointed at marked
 * at both of its ends and its tooltip beside it. The same days as bars that stand on no axis, with their two values
 * written at their two ends. And a forecast as a dashed line over the band it is trusted within.
 */
@Composable
internal fun RangeChartScene() {
    PageFrame {
        PantrixRangeChart(
            data = RANGE_DAYS,
            x = { it.name },
            low = { it.low },
            high = { it.high },
            name = "Temperature",
            modifier = Modifier.height(170.dp),
            curve = ChartCurve.Smooth,
            state = remember { ChartState().also { it.selection = ChartSelection("Thu") } }
        )
        PantrixRangeChart(
            data = RANGE_DAYS,
            x = { it.name },
            low = { it.low },
            high = { it.high },
            name = "Temperature",
            modifier = Modifier.height(170.dp),
            kind = RangeKind.Bar,
            labels = ChartDataLabels()
        )
        PantrixChart(
            series = listOf(
                RangeSeries(
                    key = "bounds",
                    name = "Expected range",
                    data = RANGE_DAYS,
                    x = { it.name },
                    low = { it.low },
                    high = { it.high }
                ),
                LineSeries(
                    key = "forecast",
                    name = "Forecast",
                    data = RANGE_DAYS,
                    x = { it.name },
                    y = { (it.low + it.high) / 2 },
                    dash = ChartDash.Dashed
                )
            ),
            modifier = Modifier.height(150.dp),
            legend = ChartLegend(position = ChartLegendPosition.End)
        )
    }
}

/**
 * Waterfalls three ways. A quarter's cash from its opening amount to its closing one, each bar with what it stands
 * for written at its end. Steps that take the count under nought and back, with a subtotal on the way, and the step
 * that is pointed at with its tooltip. And a waterfall in its own colours with no lines between its bars.
 */
@Composable
internal fun WaterfallChartScene() {
    PageFrame {
        PantrixWaterfallChart(
            data = CASH_MOVES,
            x = { it.name },
            y = { it.amount },
            name = "Cash",
            modifier = Modifier.height(200.dp),
            total = { it.total },
            labels = ChartDataLabels()
        )
        PantrixWaterfallChart(
            data = CASH_BELOW_NOUGHT,
            x = { it.name },
            y = { it.amount },
            name = "Balance",
            modifier = Modifier.height(160.dp),
            total = { it.total },
            state = remember { ChartState().also { it.selection = ChartSelection("Feb") } }
        )
        PantrixWaterfallChart(
            data = CASH_MOVES,
            x = { it.name },
            y = { it.amount },
            name = "Cash",
            modifier = Modifier.height(130.dp),
            total = { it.total },
            connectors = false,
            color = PantrixTheme.colors.neutral.color,
            colors = ChartColors(rising = PantrixTheme.colors.info.color, falling = PantrixTheme.colors.warning.color)
        )
    }
}

/** A day of the range scene: its name, and the least and the most it had. */
private class RangeDay(
    val name: String,
    val low: Int,
    val high: Int
)

private val RANGE_DAYS = listOf(
    RangeDay("Mon", low = 9, high = 17),
    RangeDay("Tue", low = 11, high = 19),
    RangeDay("Wed", low = 8, high = 15),
    RangeDay("Thu", low = 6, high = 14),
    RangeDay("Fri", low = 10, high = 21),
    RangeDay("Sat", low = 13, high = 24)
)

/** A row of the waterfall scene: its name, what it adds, and whether it is a total. */
private class CashMove(
    val name: String,
    val amount: Int?,
    val total: Boolean = false
)

private val CASH_MOVES = listOf(
    CashMove("Open", amount = 420, total = true),
    CashMove("Sales", amount = 310),
    CashMove("Fees", amount = 120),
    CashMove("Pay", amount = -260),
    CashMove("Rent", amount = -90),
    CashMove("Close", amount = null, total = true)
)

private val CASH_BELOW_NOUGHT = listOf(
    CashMove("Jan", amount = 120),
    CashMove("Feb", amount = -200),
    CashMove("Mar", amount = -60),
    CashMove("Q1", amount = null, total = true),
    CashMove("Apr", amount = 190),
    CashMove("May", amount = 80)
)

/**
 * Funnels three ways. Four stages from a visit to a payment, each with its name and its value in it or, where it
 * is too narrow for them, beside it. A funnel whose second stage is larger than its first. And a funnel with
 * nothing written at its stages, with the stage that is pointed at ringed and its tooltip, which says it.
 */
@Composable
internal fun FunnelChartScene() {
    PageFrame {
        PantrixFunnelChart(stages = FUNNEL_STAGES, modifier = Modifier.height(200.dp))
        PantrixFunnelChart(
            stages = listOf(
                FunnelStage("leads", "Leads", value = 800),
                FunnelStage("calls", "Calls", value = 950),
                FunnelStage("offers", "Offers", value = 300),
                FunnelStage("won", "Won", value = 40)
            ),
            modifier = Modifier.height(160.dp)
        )
        PantrixFunnelChart(
            stages = FUNNEL_STAGES,
            modifier = Modifier.height(130.dp),
            labels = null,
            state = remember { ChartState().also { it.selection = ChartSelection("paid") } }
        )
    }
}

/**
 * Sankeys two ways. Where visitors come from, what they do and how they end up, in three columns, with the node
 * that is pointed at ringed, its flows drawn stronger, and its tooltip. And what an income is made of and spent on,
 * in two columns.
 */
@Composable
internal fun SankeyChartScene() {
    PageFrame {
        PantrixSankeyChart(
            nodes = SANKEY_NODES,
            links = SANKEY_LINKS,
            modifier = Modifier.height(260.dp),
            state = remember { ChartState().also { it.selection = ChartSelection("browse") } }
        )
        PantrixSankeyChart(
            nodes = listOf(
                SankeyNode("salary", "Salary"),
                SankeyNode("extra", "Extra"),
                SankeyNode("rent", "Rent"),
                SankeyNode("food", "Food"),
                SankeyNode("saved", "Saved")
            ),
            links = listOf(
                SankeyLink("salary", "rent", value = 1800),
                SankeyLink("salary", "food", value = 1200),
                SankeyLink("salary", "saved", value = 1000),
                SankeyLink("extra", "saved", value = 600),
                SankeyLink("extra", "food", value = 200)
            ),
            modifier = Modifier.height(180.dp)
        )
    }
}

/**
 * A funnel's options two ways. A funnel on its side, its last stage pointed at and its tooltip over the stage's
 * shape, in its column; the stages too low for their words have them under them, the name over the value. And the
 * stages as bars with both shares, the third pointed at: its tooltip has the value on the stage's row and each share
 * on a row of its own under it.
 */
@Composable
internal fun FunnelOptionsScene() {
    PageFrame {
        PantrixFunnelChart(
            stages = FUNNEL_STAGES,
            modifier = Modifier.height(170.dp),
            orientation = Orientation.Horizontal,
            state = remember { ChartState().also { it.selection = ChartSelection("paid") } }
        )
        PantrixFunnelChart(
            stages = FUNNEL_STAGES,
            modifier = Modifier.height(170.dp),
            shape = FunnelShape.Bars,
            rate = FunnelRate.Both,
            state = remember { ChartState().also { it.selection = ChartSelection("trials") } }
        )
    }
}

/**
 * A sankey's options two ways. Its nodes aligned to the left, a flow pointed at, drawn stronger than the others,
 * and its tooltip, which names its two nodes. And its nodes aligned to the right in the order they were given,
 * wider and further apart than the theme's.
 */
@Composable
internal fun SankeyOptionsScene() {
    PageFrame {
        PantrixSankeyChart(
            nodes = SANKEY_NODES,
            links = SANKEY_LINKS,
            modifier = Modifier.height(220.dp),
            align = SankeyAlign.Start,
            state = remember { ChartState().also { it.selection = ChartSelection("free", series = "signup") } }
        )
        PantrixSankeyChart(
            nodes = SANKEY_NODES,
            links = SANKEY_LINKS,
            modifier = Modifier.height(200.dp),
            align = SankeyAlign.End,
            order = SankeyOrder.Given,
            style = ChartStyle(nodeWidth = 20.dp, nodeGap = 16.dp)
        )
    }
}

/**
 * Candles three ways. A fortnight of a price on an axis of time, its days moments with a weekend between them, and
 * a day that closed where it opened. The same days by their names as OHLC bars, with the day that is pointed at and
 * its tooltip. And candles in their own colours, with a dashed line through the middle of each day.
 */
@Composable
internal fun CandlestickChartScene() {
    PageFrame {
        PantrixCandlestickChart(
            data = PRICE_DAYS,
            x = { Instant.parse("2026-06-${it.day.padStart(2, '0')}T00:00:00Z") },
            open = { it.open },
            high = { it.high },
            low = { it.low },
            close = { it.close },
            name = "Price",
            modifier = Modifier.height(190.dp),
            // Read by UTC, so that the picture is the same whatever the clock of the machine that takes it.
            xAxis = ChartAxis(time = ChartTime(offset = { Duration.ZERO }))
        )
        PantrixCandlestickChart(
            data = PRICE_DAYS,
            x = { it.day },
            open = { it.open },
            high = { it.high },
            low = { it.low },
            close = { it.close },
            name = "Price",
            modifier = Modifier.height(170.dp),
            kind = CandleKind.Ohlc,
            state = remember { ChartState().also { it.selection = ChartSelection("9") } }
        )
        PantrixChart(
            series = listOf(
                CandlestickSeries(
                    key = "price",
                    name = "Price",
                    data = PRICE_DAYS,
                    x = { it.day },
                    open = { it.open },
                    high = { it.high },
                    low = { it.low },
                    close = { it.close },
                    color = PantrixTheme.colors.neutral.color
                ),
                LineSeries(
                    key = "middle",
                    name = "Middle",
                    data = PRICE_DAYS,
                    x = { it.day },
                    y = { (it.high + it.low) / 2 },
                    dash = ChartDash.Dashed
                )
            ),
            modifier = Modifier.height(170.dp),
            colors = ChartColors(rising = PantrixTheme.colors.info.color, falling = PantrixTheme.colors.warning.color)
        )
    }
}

/** A day of the candlestick scene: which day of June 2026, and what the price opened at, reached and closed at. */
private class PriceDay(
    val day: String,
    val open: Int,
    val high: Int,
    val low: Int,
    val close: Int
)

private val PRICE_DAYS = listOf(
    PriceDay("1", open = 118, high = 122, low = 116, close = 121),
    PriceDay("2", open = 121, high = 124, low = 119, close = 123),
    PriceDay("3", open = 123, high = 124, low = 117, close = 118),
    PriceDay("4", open = 118, high = 120, low = 114, close = 115),
    PriceDay("5", open = 115, high = 120, low = 115, close = 119),
    PriceDay("8", open = 119, high = 126, low = 118, close = 125),
    PriceDay("9", open = 125, high = 128, low = 122, close = 123),
    PriceDay("10", open = 123, high = 126, low = 120, close = 123),
    PriceDay("11", open = 123, high = 130, low = 122, close = 129),
    PriceDay("12", open = 129, high = 131, low = 125, close = 126)
)

/**
 * A chart that is looked at closer, two ways. Sixty days with a part of them in view: the buttons over the plot,
 * all with something to do, the days' names that have room now, and under the plot the navigator with the part
 * marked on it. And bars with the first quarter of the days in view and, of the buttons, only the one that takes
 * the chart out of the app as a file: the part at the navigator's start.
 */
@Composable
internal fun ChartZoomScene() {
    PageFrame {
        PantrixChart(
            series = listOf(
                LineSeries(
                    key = "visits",
                    name = "Visits",
                    data = ZOOM_VISITS,
                    x = { it.first },
                    y = { it.second },
                    fill = ChartFill.Gradient,
                    marker = ChartMarker.Circle
                )
            ),
            modifier = Modifier.height(290.dp),
            xAxis = ChartAxis(label = { "Day $it" }),
            zoom = ChartZoom(navigator = true),
            state = remember { ChartState().also { it.zoomTo(start = 0.4f, end = 0.7f) } }
        )
        PantrixChart(
            series = listOf(BarSeries("visits", "Visits", ZOOM_VISITS, x = { it.first }, y = { it.second })),
            modifier = Modifier.height(230.dp),
            zoom = ChartZoom(buttons = false, navigator = true),
            export = ChartExport {},
            state = remember { ChartState().also { it.zoomTo(start = 0f, end = 0.25f) } }
        )
    }
}

private const val ZOOM_DAYS = 60

private const val ZOOM_BASE = 300

private const val ZOOM_GROWTH = 4

private const val ZOOM_WEEK = 7

private const val ZOOM_WORKDAYS = 5

private const val ZOOM_DIP = 110

/** Sixty days of visits: a slow rise, and a dip at each week's end. */
private val ZOOM_VISITS: List<Pair<Int, Int>> = List(ZOOM_DAYS) { day ->
    (day + 1) to ZOOM_BASE + day * ZOOM_GROWTH - if (day % ZOOM_WEEK >= ZOOM_WORKDAYS) ZOOM_DIP else 0
}

/**
 * Gantt charts two ways. A plan of four tasks and a milestone, some of them partly done, with a line at the day
 * it is read on and the task that is pointed at with its tooltip. And the same plan with no names, lower, with
 * its tasks in colours of their own.
 */
@Composable
internal fun GanttChartScene() {
    val byUtc = ChartTime(offset = { Duration.ZERO })
    val theme = PantrixTheme.colors
    PageFrame {
        PantrixGanttChart(
            tasks = GANTT_TASKS,
            time = byUtc,
            today = juneDay(day = 12),
            state = remember { ChartState().also { it.selection = ChartSelection("build") } }
        )
        PantrixGanttChart(
            tasks = GANTT_TASKS.mapIndexed { place, task ->
                val color = if (place % 2 == 0) theme.info.color else theme.warning.color
                GanttTask(task.key, task.name, task.start, task.end, task.progress, color)
            },
            modifier = Modifier.height(130.dp),
            time = byUtc,
            names = false
        )
    }
}

/**
 * Gantt charts with groups, rows and arrows. A plan in two groups, each under its header's bar with its tasks a
 * step in, an arrow from each task to the one that follows it, one going round where the next starts too soon,
 * the weekends shaded and the word for today over its line. And two people's rows, each with its tasks side by
 * side, an arrow along one of them.
 */
@Composable
internal fun GanttOptionsScene() {
    val byUtc = ChartTime(offset = { Duration.ZERO })
    PageFrame {
        PantrixGanttChart(tasks = GANTT_GROUPED, time = byUtc, today = juneDay(day = 12), weekends = true)
        PantrixGanttChart(tasks = GANTT_LANES, time = byUtc, weekends = true)
    }
}

/** A plan of June 2026 in two groups, each task after the one before it. The first of June was a Monday. */
private val GANTT_GROUPED = listOf(
    GanttTask("research", "Research", juneDay(day = 1), juneDay(day = 6), progress = 1f, group = "Product"),
    GanttTask(
        key = "design",
        name = "Design",
        start = juneDay(day = 8),
        end = juneDay(day = 13),
        progress = 1f,
        after = listOf("research"),
        group = "Product"
    ),
    GanttTask(
        key = "build",
        name = "Build",
        start = juneDay(day = 10),
        end = juneDay(day = 24),
        progress = 0.4f,
        after = listOf("design"),
        group = "Software"
    ),
    GanttTask("test", "Test", juneDay(day = 25), juneDay(day = 27), after = listOf("build"), group = "Software"),
    GanttTask("launch", "Launch", juneDay(day = 29), juneDay(day = 29), after = listOf("test"))
)

/** Two people's tasks, each in a row of their own. */
private val GANTT_LANES = listOf(
    GanttTask("login", "Sign-in", juneDay(day = 1), juneDay(day = 5), progress = 1f, row = "Ada"),
    GanttTask("profile", "Profile", juneDay(day = 8), juneDay(day = 12), row = "Ada"),
    GanttTask("api", "API", juneDay(day = 1), juneDay(day = 10), progress = 0.7f, row = "Lin"),
    GanttTask("sync", "Sync", juneDay(day = 10), juneDay(day = 15), after = listOf("api"), row = "Lin")
)

/**
 * Charts of other kinds given an export: each with its button in a row over it at the side lines end at, the chart
 * under it. A pie with its legend, a gauge, a sparkline and a progress circle, which grow by the row, and a heatmap
 * given a height, which keeps it.
 */
@Composable
internal fun ChartExportKindsScene() {
    val none = ChartExport {}
    PageFrame {
        PantrixPieChart(
            slices = EXPORT_SLICES,
            modifier = Modifier.height(150.dp),
            export = none
        )
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Bottom) {
            PantrixGauge(value = 62, modifier = Modifier.size(120.dp), export = none)
            PantrixSparkline(values = EXPORT_SPARK, export = none)
            PantrixProgressCircle(value = 40, export = none)
        }
        PantrixHeatmap(
            data = EXPORT_CELLS,
            x = { it.first },
            y = { it.second },
            value = { it.third },
            modifier = Modifier.height(140.dp),
            export = none
        )
    }
}

/**
 * A Gantt chart and a scatter chart looked at closer, each with its row of buttons over it: the middle half of the
 * Gantt chart's time, its bars cut at the time's ends and its names kept; the lower left quarter of the scatter
 * chart's values, both axes marked anew and the points past the plot's edges cut off.
 */
@Composable
internal fun ChartZoomKindsScene() {
    val byUtc = ChartTime(offset = { Duration.ZERO })
    PageFrame {
        PantrixGanttChart(
            tasks = GANTT_TASKS,
            time = byUtc,
            state = remember { ChartState().also { it.zoomTo(start = 0.25f, end = 0.75f) } },
            zoom = ChartZoom()
        )
        PantrixScatterChart(
            series = listOf(ScatterSeries("morning", "Morning", SCATTER_MORNING, x = { it.along }, y = { it.up })),
            modifier = Modifier.height(SCATTER_SHORT),
            state = remember {
                ChartState().also {
                    it.zoomTo(start = 0f, end = 0.5f)
                    it.zoomValuesTo(start = 0f, end = 0.5f)
                }
            },
            zoom = ChartZoom()
        )
    }
}

/** The export scene's slices, line and cells. */
private val EXPORT_SLICES = listOf(PieSlice("direct", "Direct", value = 45), PieSlice("search", "Search", value = 30))

private val EXPORT_SPARK = run("3 5 4 7 6 9")

private val EXPORT_CELLS = listOf(
    Triple("Mon", "Day", third = 1),
    Triple("Tue", "Day", third = 3),
    Triple("Mon", "Night", third = 2)
)

/** The midnight of UTC that starts the day [day] of June 2026. */
private fun juneDay(day: Int): Instant = Instant.parse("2026-06-${day.toString().padStart(2, '0')}T00:00:00Z")

private val GANTT_TASKS = listOf(
    GanttTask("research", "Research", start = juneDay(day = 1), end = juneDay(day = 6), progress = 1f),
    GanttTask("design", "Design", start = juneDay(day = 4), end = juneDay(day = 13), progress = 1f),
    GanttTask("build", "Build", start = juneDay(day = 10), end = juneDay(day = 24), progress = 0.4f),
    GanttTask("test", "Test", start = juneDay(day = 20), end = juneDay(day = 27)),
    GanttTask("launch", "Launch", start = juneDay(day = 29), end = juneDay(day = 29))
)

private val FUNNEL_STAGES = listOf(
    FunnelStage("visits", "Visits", value = 3000),
    FunnelStage("signups", "Sign-ups", value = 1240),
    FunnelStage("trials", "Trials", value = 520),
    FunnelStage("paid", "Paid", value = 310)
)

private val SANKEY_NODES = listOf(
    SankeyNode("search", "Search"),
    SankeyNode("social", "Social"),
    SankeyNode("direct", "Direct"),
    SankeyNode("signup", "Sign-up"),
    SankeyNode("browse", "Browse"),
    SankeyNode("paid", "Paid"),
    SankeyNode("free", "Free"),
    SankeyNode("left", "Left")
)

private val SANKEY_LINKS = listOf(
    SankeyLink("search", "signup", value = 300),
    SankeyLink("search", "browse", value = 200),
    SankeyLink("social", "signup", value = 100),
    SankeyLink("social", "browse", value = 200),
    SankeyLink("direct", "signup", value = 120),
    SankeyLink("direct", "browse", value = 80),
    SankeyLink("signup", "paid", value = 220),
    SankeyLink("signup", "free", value = 300),
    SankeyLink("browse", "free", value = 180),
    SankeyLink("browse", "left", value = 300)
)
