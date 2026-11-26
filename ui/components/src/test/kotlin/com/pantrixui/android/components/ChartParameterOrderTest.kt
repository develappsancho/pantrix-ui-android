package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.funnel.FunnelStage
import com.pantrixui.android.components.chart.funnel.PantrixFunnelChart
import com.pantrixui.android.components.chart.pie.PantrixPieChart
import com.pantrixui.android.components.chart.pie.PieSlice
import com.pantrixui.android.components.chart.polar.PantrixPolarChart
import com.pantrixui.android.components.chart.sankey.PantrixSankeyChart
import com.pantrixui.android.components.chart.sankey.SankeyLink
import com.pantrixui.android.components.chart.sankey.SankeyNode
import com.pantrixui.android.components.chart.treemap.PantrixTreemap
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/**
 * The charts that took new parameters in E6 still take a call that gives their arguments by position, as it was
 * written before, up to their key: a new parameter comes after those a chart had, right before its `tagKey`, which a
 * call names. The arguments here are of types that tell their places apart (a state, a description, a lambda of one
 * argument, a style), so that a parameter put in among them would stop this file from compiling; each chart is then
 * drawn once.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartParameterOrderTest {
    @Test
    @Suppress("LongMethod") // Every chart, each called with its arguments by position.
    fun a_call_that_gives_its_arguments_by_position_still_works() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.width(300.dp)) {
                    PantrixPieChart(
                        listOf(PieSlice("a", "A", 1), PieSlice("b", "B", 2)),
                        Modifier.height(120.dp),
                        0.5f,
                        {},
                        ChartDataLabels(),
                        ChartLegend(),
                        ChartTooltip(),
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
                        ChartDataLabels(),
                        ChartTooltip(),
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
                        true,
                        ChartTooltip(),
                        {},
                        ChartState(),
                        "Sankey",
                        { _ -> },
                        ChartStyle(),
                        null,
                        tagKey = "order"
                    )
                    PantrixTreemap(
                        TWO_BOXES,
                        Modifier.height(120.dp),
                        ChartDataLabels(),
                        ChartTooltip(),
                        {},
                        ChartState(),
                        "Treemap",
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
                        ChartLegend(),
                        ChartTooltip(),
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
        listOf("PieChart", "Funnel", "Sankey", "Treemap", "PolarChart").forEach { chart ->
            onNodeWithTag("${chart}_order").assertExists("$chart, called by position")
        }
    }
}
