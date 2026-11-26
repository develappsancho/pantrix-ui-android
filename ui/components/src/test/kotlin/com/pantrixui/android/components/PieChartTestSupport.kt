package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.pointAbout
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.pie.PantrixPieChart
import com.pantrixui.android.components.chart.pie.PieOthers
import com.pantrixui.android.components.chart.pie.PieSlice
import com.pantrixui.android.components.chart.pie.PieSort
import com.pantrixui.android.components.chart.pie.PieTurn
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The pie of the tests, and its parts. */
internal const val PIE = "PieChart_sources"
internal const val PIE_PLOT = "$PIE.Plot"
internal const val PIE_TOOLTIP = "$PIE.Tooltip"

/** The box of the slice [number] of the tests' pie, counted from one. */
internal fun pieSlice(number: Int): String = "$PIE.Slice_$number"

/** The legend's entry of the slice with the key [key]. */
internal fun pieLegend(key: String): String = "$PIE.Legend_$key"

/**
 * Four slices that come to a thousand: a half, three tenths, fifteen hundredths and a twentieth. The first lies
 * from twelve o'clock to six, the second on to 288 degrees, the third to 342 and the last back to twelve.
 */
@Suppress("MagicNumber") // The numbers are the data the tests say things of.
internal val FOUR_SOURCES = listOf(
    PieSlice("direct", "Direct", 500),
    PieSlice("search", "Search", 300),
    PieSlice("social", "Social", 150),
    PieSlice("mail", "Mail", 50)
)

/** The turns of the middles of the four slices, in degrees clockwise from twelve o'clock. */
@Suppress("MagicNumber") // The turns are what the tests point at.
internal val FOUR_MIDDLES = listOf(90f, 234f, 315f, 351f)

/** The tests' pie: [slices] in a box [width] wide, tagged [PIE]. */
@SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
@Composable
internal fun Sources(
    slices: List<PieSlice> = FOUR_SOURCES,
    modifier: Modifier = Modifier,
    width: Dp = PIE_WIDTH,
    hole: Float = 0f,
    turn: PieTurn = PieTurn(),
    sort: PieSort = PieSort.Given,
    others: PieOthers? = null,
    center: (@Composable () -> Unit)? = null,
    labels: ChartDataLabels? = null,
    legend: ChartLegend? = ChartLegend(),
    tooltip: ChartTooltip? = ChartTooltip(),
    state: ChartState = rememberChartState(),
    description: String? = null,
    onSelect: ((ChartPoint) -> Unit)? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null
) {
    Box(Modifier.width(width)) {
        PantrixPieChart(
            slices = slices,
            modifier = modifier,
            hole = hole,
            startAngle = turn.start,
            sweepAngle = turn.sweep,
            sort = sort,
            others = others,
            center = center,
            labels = labels,
            legend = legend,
            tooltip = tooltip,
            state = state,
            description = description,
            onSelect = onSelect,
            style = style,
            colors = colors,
            tagKey = "sources"
        )
    }
}

/** The texts under the node tagged [tag], in the order they are read. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.textsUnder(tag: String): List<String> =
    onAllNodes(hasAnyAncestor(hasTestTag(tag)) and hasText("", substring = true), useUnmergedTree = true)
        .fetchSemanticsNodes()
        .flatMap { node -> node.config[SemanticsProperties.Text].map { it.text } }

/** How large the tests' pie's box is, in pixels: the pie is in the middle of it. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.pieBox(): IntSize = onNodeWithTag(PIE_PLOT).fetchSemanticsNode().size

/**
 * A point of the pie, in its box's own pixels: at [turn] degrees clockwise from twelve o'clock, [far] of the way
 * from the middle to the rim. [reach] is the room the box keeps about the pie for the slice that stands out, in
 * pixels.
 */
internal fun pointOn(
    box: IntSize,
    turn: Float,
    far: Float,
    reach: Float
): Offset {
    val outer = minOf(box.width, box.height) / 2f - reach
    return pointAbout(Offset(box.width / 2f, box.height / 2f), outer * far, turn)
}

/** A point on the tests' pie as [pointOn] counts it, where a dp is a pixel wide times the test's density. */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.onThePie(
    turn: Float,
    far: Float = 0.6f
): Offset = pointOn(pieBox(), turn, far, with(density) { PIE_REACH.toPx() })

/** How wide the tests' pie is. */
internal val PIE_WIDTH = 400.dp

/** How far the slice that is pointed at stands out past the rim, as the presets have it. */
internal val PIE_REACH = 4.dp
