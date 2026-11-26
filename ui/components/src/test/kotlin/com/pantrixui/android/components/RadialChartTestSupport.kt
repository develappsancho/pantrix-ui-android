package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.pointAbout
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.polar.PantrixPolarChart
import com.pantrixui.android.components.chart.polar.PolarSeries
import com.pantrixui.android.components.chart.radar.PantrixRadarChart
import com.pantrixui.android.components.chart.radar.RadarGrid
import com.pantrixui.android.components.chart.radar.RadarSeries
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The radar chart of the tests, and its parts. */
internal const val RADAR = "RadarChart_winds"
internal const val RADAR_PLOT = "$RADAR.Plot"
internal const val RADAR_TOOLTIP = "$RADAR.Tooltip"

/** The polar chart of the tests, and its parts. */
internal const val POLAR = "PolarChart_winds"
internal const val POLAR_PLOT = "$POLAR.Plot"
internal const val POLAR_TOOLTIP = "$POLAR.Tooltip"

/** A wind of the tests' round charts: where it blows from, and how strong it was by day and by night. */
internal data class Wind(
    val from: String,
    val day: Int?,
    val night: Int?
)

/**
 * Four winds, of an axis from nought to a hundred. By day the north and the south are the strongest, and by night
 * the east and the west.
 */
internal val FOUR_WINDS = listOf(
    Wind("North", day = 100, night = 50),
    Wind("East", day = 50, night = 100),
    Wind("South", day = 100, night = 50),
    Wind("West", day = 50, night = 100)
)

/** The two webs of the tests' radar chart. */
internal fun windWebs(winds: List<Wind> = FOUR_WINDS): List<RadarSeries<Wind>> = listOf(
    RadarSeries("day", "Day", winds, x = { it.from }, y = { it.day }),
    RadarSeries("night", "Night", winds, x = { it.from }, y = { it.night })
)

/** The two series of bars of the tests' polar chart: side by side, or on one another in [stack]. */
internal fun windBars(
    winds: List<Wind> = FOUR_WINDS,
    stack: String? = null
): List<PolarSeries<Wind>> = listOf(
    PolarSeries("day", "Day", winds, x = { it.from }, y = { it.day }, stack = stack),
    PolarSeries("night", "Night", winds, x = { it.from }, y = { it.night }, stack = stack)
)

/** The tests' radar chart: [series] in a box [width] wide, tagged [RADAR]. */
@SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
@Composable
internal fun Webs(
    series: List<RadarSeries<*>> = windWebs(),
    modifier: Modifier = Modifier,
    width: Dp = ROUND_WIDTH,
    xAxis: ChartAxis? = ChartAxis(),
    yAxis: ChartAxis? = ChartAxis(),
    grid: RadarGrid = RadarGrid.Polygon,
    legend: ChartLegend? = ChartLegend(),
    tooltip: ChartTooltip? = ChartTooltip(),
    state: ChartState = rememberChartState(),
    description: String? = null,
    onSelect: ((ChartPoint) -> Unit)? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null
) {
    Box(Modifier.width(width)) {
        PantrixRadarChart(
            series = series,
            modifier = modifier,
            xAxis = xAxis,
            yAxis = yAxis,
            grid = grid,
            legend = legend,
            tooltip = tooltip,
            state = state,
            description = description,
            onSelect = onSelect,
            style = style,
            colors = colors,
            tagKey = "winds"
        )
    }
}

/** The tests' polar chart: [series] in a box [width] wide, tagged [POLAR]. */
@SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
@Composable
internal fun Rose(
    series: List<PolarSeries<*>> = windBars(),
    modifier: Modifier = Modifier,
    width: Dp = ROUND_WIDTH,
    hole: Float = 0f,
    xAxis: ChartAxis? = ChartAxis(),
    yAxis: ChartAxis? = ChartAxis(),
    grid: RadarGrid = RadarGrid.Circle,
    legend: ChartLegend? = ChartLegend(),
    tooltip: ChartTooltip? = ChartTooltip(),
    state: ChartState = rememberChartState(),
    description: String? = null,
    onSelect: ((ChartPoint) -> Unit)? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null
) {
    Box(Modifier.width(width)) {
        PantrixPolarChart(
            series = series,
            modifier = modifier,
            hole = hole,
            xAxis = xAxis,
            yAxis = yAxis,
            grid = grid,
            legend = legend,
            tooltip = tooltip,
            state = state,
            description = description,
            onSelect = onSelect,
            style = style,
            colors = colors,
            tagKey = "winds"
        )
    }
}

/**
 * A point of the round plot tagged [plot], in its own pixels: at [turn] degrees clockwise from twelve o'clock, [far]
 * pixels from the middle of the plot's box, which is the plot's middle.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.aboutTheMiddle(
    plot: String,
    turn: Float,
    far: Float
): Offset {
    val size = onNodeWithTag(plot).fetchSemanticsNode().size
    return pointAbout(Offset(size.width / 2f, size.height / 2f), far, turn)
}

/** The middle of this box, across and down, in dp. */
internal fun DpRect.middleOfTheBox(): Offset = Offset((left + right).value / 2f, (top + bottom).value / 2f)

/** How wide the tests' round charts are. */
internal val ROUND_WIDTH = 400.dp

/** How far the tooltip of a round chart stands from what it stands by, in dp, where the theme is a phone's. */
internal const val ROUND_TOOLTIP_GAP = 16f

/** How far out the heart of a place is, as a share of the way from the plot's middle to its rim. */
internal const val ROUND_HEART = 0.62f
