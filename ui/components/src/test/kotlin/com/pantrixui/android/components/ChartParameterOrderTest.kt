package com.pantrixui.android.components

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.common.ChartColorScale
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.RadialGrid
import com.pantrixui.android.components.chart.funnel.FunnelRate
import com.pantrixui.android.components.chart.funnel.FunnelShape
import com.pantrixui.android.components.chart.funnel.FunnelStage
import com.pantrixui.android.components.chart.funnel.PantrixFunnelChart
import com.pantrixui.android.components.chart.heatmap.PantrixHeatmap
import com.pantrixui.android.components.chart.pie.PantrixPieChart
import com.pantrixui.android.components.chart.pie.PieOthers
import com.pantrixui.android.components.chart.pie.PieSlice
import com.pantrixui.android.components.chart.pie.PieSort
import com.pantrixui.android.components.chart.polar.PantrixPolarChart
import com.pantrixui.android.components.chart.sankey.PantrixSankeyChart
import com.pantrixui.android.components.chart.sankey.SankeyAlign
import com.pantrixui.android.components.chart.sankey.SankeyLink
import com.pantrixui.android.components.chart.sankey.SankeyNode
import com.pantrixui.android.components.chart.sankey.SankeyOrder
import com.pantrixui.android.components.chart.treemap.PantrixTreemap
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/**
 * Every chart takes its arguments in one order: what it draws and its modifier, what is its own (a pie's hole, a
 * funnel's shape), its axes, its labels and its legend, and then what all of them have, the tooltip, the export, what
 * an empty chart shows, the state, the description, `onSelect`, the style and the colours. The arguments here are given
 * by position up to the key, which a call names, and are of types that tell their places apart, so that a parameter put
 * in among them, or out of that order, stops this file from compiling; each chart is then drawn once. What a chart is
 * given after 1.0.0 comes last, right before its key, whatever it is: a sankey's labels.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartParameterOrderTest {
    @Test
    @Suppress("LongMethod") // Every chart, each called with its arguments by position.
    fun the_charts_take_their_arguments_in_one_order() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.width(300.dp)) {
                    PantrixPieChart(
                        listOf(PieSlice("a", "A", 1), PieSlice("b", "B", 2)),
                        Modifier.height(120.dp),
                        0.5f,
                        0f,
                        360f,
                        PieSort.Given,
                        PieOthers(),
                        {},
                        ChartDataLabels(),
                        ChartLegend(),
                        ChartTooltip(),
                        null,
                        {},
                        ChartState(),
                        "Pie",
                        { _ -> },
                        ChartStyle(),
                        null,
                        tagKey = "order"
                    )
                    PantrixFunnelChart(
                        listOf(FunnelStage("a", "A", 2), FunnelStage("b", "B", 1)),
                        Modifier.height(120.dp),
                        FunnelShape.Bars,
                        Orientation.Vertical,
                        FunnelRate.First,
                        null,
                        ChartDataLabels(),
                        { _ -> },
                        { _ -> },
                        ChartTooltip(),
                        null,
                        {},
                        ChartState(),
                        "Funnel",
                        { _ -> },
                        ChartStyle(),
                        null,
                        tagKey = "order"
                    )
                    PantrixSankeyChart(
                        listOf(SankeyNode("a", "A"), SankeyNode("b", "B")),
                        listOf(SankeyLink("a", "b", 1)),
                        Modifier.height(120.dp),
                        SankeyAlign.Start,
                        SankeyOrder.Given,
                        true,
                        ChartTooltip(),
                        null,
                        {},
                        ChartState(),
                        "Sankey",
                        { _ -> },
                        ChartStyle(),
                        null,
                        ChartDataLabels(),
                        tagKey = "order"
                    )
                    PantrixTreemap(
                        TWO_BOXES,
                        Modifier.height(120.dp),
                        ChartColorScale(),
                        ChartDataLabels(),
                        ChartLegend(),
                        ChartTooltip(),
                        null,
                        {},
                        ChartState(),
                        "Treemap",
                        { _ -> },
                        ChartStyle(),
                        null,
                        tagKey = "order"
                    )
                    PantrixHeatmap(
                        listOf("a", "b"),
                        { it },
                        { "row" },
                        { it.length },
                        Modifier.height(120.dp),
                        ChartAxis(),
                        ChartAxis(),
                        ChartColorScale(),
                        emptySet(),
                        ChartDataLabels(),
                        ChartLegend(),
                        ChartTooltip(),
                        null,
                        {},
                        ChartState(),
                        "Heatmap",
                        { _ -> },
                        ChartStyle(),
                        null,
                        tagKey = "order"
                    )
                    PantrixPolarChart(
                        windBars(),
                        Modifier.height(120.dp),
                        0.3f,
                        ChartAxis(),
                        ChartAxis(),
                        RadialGrid.Circle,
                        ChartLegend(),
                        ChartTooltip(),
                        null,
                        {},
                        ChartState(),
                        "Polar",
                        { _ -> },
                        ChartStyle(),
                        null,
                        tagKey = "order"
                    )
                }
            }
        }
        listOf("PieChart", "Funnel", "Sankey", "Treemap", "Heatmap", "PolarChart").forEach { chart ->
            onNodeWithTag("${chart}_order").assertExists("$chart, called by position")
        }
    }
}
