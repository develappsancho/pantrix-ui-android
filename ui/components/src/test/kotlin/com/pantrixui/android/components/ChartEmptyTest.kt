package com.pantrixui.android.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.PantrixChart
import com.pantrixui.android.components.chart.funnel.PantrixFunnelChart
import com.pantrixui.android.components.chart.gantt.PantrixGanttChart
import com.pantrixui.android.components.chart.heatmap.PantrixHeatmap
import com.pantrixui.android.components.chart.pie.PantrixPieChart
import com.pantrixui.android.components.chart.polar.PantrixPolarChart
import com.pantrixui.android.components.chart.radar.PantrixRadarChart
import com.pantrixui.android.components.chart.sankey.PantrixSankeyChart
import com.pantrixui.android.components.chart.scatter.PantrixScatterChart
import com.pantrixui.android.components.chart.treemap.PantrixTreemap
import com.pantrixui.android.components.elements.text.PantrixText
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A chart with no value to draw shows its caller's own content in the place of the theme's words for having no
 * data, where it is given some: in its plot, and with nothing said of having no data, for the content says what it
 * says. Each of the ten kinds of chart.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartEmptyTest {
    /** A kind of chart with no values: what its tags begin with, and the chart, given its caller's own content. */
    private class Kind(
        val tag: String,
        val chart: @Composable (own: (@Composable () -> Unit)?) -> Unit
    )

    private val kinds = listOf(
        Kind("Chart_none") { own -> PantrixChart(series = emptyList(), empty = own, tagKey = "none") },
        Kind("PieChart_none") { own -> PantrixPieChart(slices = emptyList(), empty = own, tagKey = "none") },
        Kind("ScatterChart_none") { own -> PantrixScatterChart(series = emptyList(), empty = own, tagKey = "none") },
        Kind("RadarChart_none") { own -> PantrixRadarChart(series = emptyList(), empty = own, tagKey = "none") },
        Kind("PolarChart_none") { own -> PantrixPolarChart(series = emptyList(), empty = own, tagKey = "none") },
        Kind("Heatmap_none") { own ->
            PantrixHeatmap(emptyList<Int>(), x = { it }, y = { it }, value = { it }, empty = own, tagKey = "none")
        },
        Kind("Treemap_none") { own -> PantrixTreemap(items = emptyList(), empty = own, tagKey = "none") },
        Kind("Funnel_none") { own -> PantrixFunnelChart(stages = emptyList(), empty = own, tagKey = "none") },
        Kind("Sankey_none") { own ->
            PantrixSankeyChart(nodes = emptyList(), links = emptyList(), empty = own, tagKey = "none")
        },
        Kind("Gantt_none") { own -> PantrixGanttChart(tasks = emptyList(), empty = own, tagKey = "none") }
    )

    /**
     * Given its own content, a chart with no values shows it inside its plot and says nothing of having no data;
     * given none, it says it, and the content is gone.
     */
    @Test
    fun a_chart_with_no_values_shows_its_caller_s_own_content() = runComposeUiTest {
        var at by mutableStateOf(0)
        var own by mutableStateOf<(@Composable () -> Unit)?>(null)
        setContent { TestTheme { Box(Modifier.width(320.dp)) { kinds[at].chart(own) } } }
        kinds.forEachIndexed { index, kind ->
            at = index
            own = { PantrixText(text = NOTHING_YET) }
            waitForIdle()
            val plot = boundsOf("${kind.tag}.Plot")
            val shown = onNodeWithText(NOTHING_YET).getUnclippedBoundsInRoot()
            onNodeWithTag("${kind.tag}.Empty", useUnmergedTree = true).assertExists()
            if (kind.tag.substringBefore('_') in BOXED) {
                // A chart of rectangles writes its words in the middle of its box, and its content stands there.
                val across = (shown.left + shown.right) / 2 - (plot.left + plot.right) / 2
                val down = (shown.top + shown.bottom) / 2 - (plot.top + plot.bottom) / 2
                assertTrue(across in (-1).dp..1.dp && down in (-1).dp..1.dp, "${kind.tag}: $shown in $plot")
            }
            val inside = shown.left >= plot.left && shown.right <= plot.right &&
                shown.top >= plot.top && shown.bottom <= plot.bottom
            assertTrue(inside, "${kind.tag}: $shown in $plot")
            assertFalse("No data" in saidOf("${kind.tag}.Plot"), "${kind.tag}: ${saidOf("${kind.tag}.Plot")}")
            own = null
            waitForIdle()
            onAllNodesWithText(NOTHING_YET).assertCountEquals(0)
            assertTrue("No data" in saidOf("${kind.tag}.Plot"), "${kind.tag}: ${saidOf("${kind.tag}.Plot")}")
        }
    }

    /**
     * Where nothing bounds its width, in a row that scrolls sideways, a chart with no values still shows its caller's
     * content in its plot: the room it is shown in is the chart's own.
     */
    @Test
    fun in_a_row_that_scrolls_sideways_a_chart_with_no_values_shows_its_content() = runComposeUiTest {
        var at by mutableStateOf(0)
        setContent {
            TestTheme {
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    kinds[at].chart { PantrixText(text = NOTHING_YET) }
                }
            }
        }
        kinds.forEachIndexed { index, kind ->
            at = index
            waitForIdle()
            val plot = boundsOf("${kind.tag}.Plot")
            val shown = onNodeWithText(NOTHING_YET).getUnclippedBoundsInRoot()
            val inside = shown.left >= plot.left && shown.right <= plot.right &&
                shown.top >= plot.top && shown.bottom <= plot.bottom
            assertTrue(inside, "${kind.tag}: $shown in $plot")
        }
    }

    /** The content goes once the chart has a value to draw, and comes back when it has none again. */
    @Test
    fun the_content_goes_when_the_chart_has_values() = runComposeUiTest {
        var series by mutableStateOf(emptyList<ChartSeries>())
        setContent { TestTheme { Visits(series = series, empty = { PantrixText(text = NOTHING_YET) }) } }
        onNodeWithText(NOTHING_YET).assertExists()
        series = visitSeries()
        waitForIdle()
        onAllNodesWithText(NOTHING_YET).assertCountEquals(0)
        series = emptyList()
        waitForIdle()
        onNodeWithText(NOTHING_YET).assertExists()
    }

    /**
     * A ring with nothing in it shows nothing in its hole: what it says of having nothing stands there, the theme's
     * words or its caller's own.
     */
    @Test
    fun a_ring_with_nothing_in_it_shows_nothing_in_its_hole() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixPieChart(slices = emptyList(), hole = 0.6f, center = { PantrixText(text = "Total") })
            }
        }
        onAllNodesWithText("Total").assertCountEquals(0)
    }

    private companion object {
        const val NOTHING_YET = "Nothing yet"

        /** The charts of rectangles, by what their tags begin with. */
        val BOXED = setOf("Heatmap", "Treemap", "Funnel", "Sankey", "Gantt")
    }
}
