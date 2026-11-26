package com.pantrixui.android.components

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.heatmap.HeatmapScale
import com.pantrixui.android.components.chart.heatmap.PantrixHeatmap
import com.pantrixui.android.components.chart.treemap.PantrixTreemap
import com.pantrixui.android.components.chart.treemap.TreemapItem
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** The heatmap of the tests, and its parts. */
internal const val HEATMAP = "Heatmap_slots"
internal const val HEATMAP_PLOT = "$HEATMAP.Plot"
internal const val HEATMAP_TOOLTIP = "$HEATMAP.Tooltip"
internal const val HEATMAP_LEGEND = "$HEATMAP.Legend"

/** The treemap of the tests, and its parts. */
internal const val TREEMAP = "Treemap_boxes"
internal const val TREEMAP_PLOT = "$TREEMAP.Plot"
internal const val TREEMAP_TOOLTIP = "$TREEMAP.Tooltip"
internal const val TREEMAP_LEGEND = "$TREEMAP.Legend"

/** A slot of the tests' heatmap: a day, an hour of it, and how many came then. */
internal data class Slot(
    val day: String,
    val hour: String,
    val count: Int?
)

/**
 * Two days of three hours each, on a scale from nought to a hundred. Tuesday at twelve has no count: the fifth of
 * the six fills no cell.
 */
@Suppress("MagicNumber") // The numbers are the data the tests say things of.
internal val SLOTS = listOf(
    Slot("Mon", "9", 0),
    Slot("Mon", "12", 50),
    Slot("Mon", "15", 100),
    Slot("Tue", "9", 100),
    Slot("Tue", "12", null),
    Slot("Tue", "15", 20)
)

/** The tests' heatmap: [data] in a box [width] wide, tagged [HEATMAP]. */
@SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
@Composable
internal fun Grid(
    data: List<Slot> = SLOTS,
    modifier: Modifier = Modifier,
    width: Dp = TILES_WIDTH,
    xAxis: ChartAxis? = ChartAxis(),
    yAxis: ChartAxis? = ChartAxis(),
    scale: HeatmapScale = HeatmapScale(),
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
        PantrixHeatmap(
            data = data,
            x = { it.hour },
            y = { it.day },
            value = { it.count },
            modifier = modifier,
            xAxis = xAxis,
            yAxis = yAxis,
            scale = scale,
            labels = labels,
            legend = legend,
            tooltip = tooltip,
            state = state,
            description = description,
            onSelect = onSelect,
            style = style,
            colors = colors,
            tagKey = "slots"
        )
    }
}

/** Two boxes of the tests' treemap: three quarters and a quarter. */
@Suppress("MagicNumber") // The numbers are the data the tests say things of.
internal val TWO_BOXES = listOf(TreemapItem("big", "Big", 75), TreemapItem("small", "Small", 25))

/** A group of two and a box by itself: the group counts for sixty of a hundred. */
@Suppress("MagicNumber") // The numbers are the data the tests say things of.
internal val GROUPED_BOXES = listOf(
    TreemapItem("nuts", "Nuts", 40),
    TreemapItem(
        key = "fruit",
        name = "Fruit",
        children = listOf(TreemapItem("pear", "Pear", 20), TreemapItem("apple", "Apple", 40))
    )
)

/** The tests' treemap: [items] in a box [width] wide, tagged [TREEMAP]. */
@SuppressLint("ModifierParameter") // The helper's own modifier, given by name where a test needs it.
@Composable
internal fun Boxes(
    items: List<TreemapItem> = TWO_BOXES,
    modifier: Modifier = Modifier,
    width: Dp = TILES_WIDTH,
    scale: HeatmapScale? = null,
    labels: ChartDataLabels? = ChartDataLabels(),
    legend: ChartLegend? = ChartLegend(),
    tooltip: ChartTooltip? = ChartTooltip(),
    state: ChartState = rememberChartState(),
    description: String? = null,
    onSelect: ((ChartPoint) -> Unit)? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null
) {
    Box(Modifier.width(width)) {
        PantrixTreemap(
            items = items,
            modifier = modifier,
            scale = scale,
            labels = labels,
            legend = legend,
            tooltip = tooltip,
            state = state,
            description = description,
            onSelect = onSelect,
            style = style,
            colors = colors,
            tagKey = "boxes"
        )
    }
}

/**
 * The middle of the node tagged [tag], in the pixels of the node tagged [within]: where a pointer is sent to be
 * over it.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.middleOf(
    tag: String,
    within: String
): Offset {
    val box = boundsOf(tag)
    val plot = boundsOf(within)
    return Offset(((box.left + box.right) / 2 - plot.left).value, ((box.top + box.bottom) / 2 - plot.top).value)
}

/** How wide the tests' charts of rectangles are. */
internal val TILES_WIDTH = 400.dp
