package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.pie.PieSlice
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A row as tall as its tallest child asks each child how tall it is before it lays it out
 * (`Modifier.height(IntrinsicSize.Max)`). A chart answers the height it is laid out at, with its legend above or
 * under its plot as tall as it is at the chart's width: one that answered less would be squeezed in the row, and
 * what stands under it in a card would be cut off. A legend beside the plot makes the chart no taller.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class ChartIntrinsicHeightTest {
    @Test
    fun a_chart_with_axes_says_the_height_its_legend_and_its_tools_take() = runComposeUiTest {
        val said = sayEach(
            SIDES.map { side -> side.name to @Composable { Visits(legend = ChartLegend(side)) } } +
                listOf(ChartLegendPosition.Top, ChartLegendPosition.Bottom).flatMap { side ->
                    listOf(
                        // On as many lines as a narrow chart's entries take, as switches and not.
                        "${side.name}_wrapped" to @Composable {
                            Visits(series = MANY_SERIES, width = NARROW, legend = ChartLegend(side))
                        },
                        "${side.name}_wrapped_names" to @Composable {
                            Visits(series = MANY_SERIES, width = NARROW, legend = ChartLegend(side, toggles = false))
                        },
                        "${side.name}_zoomed" to @Composable {
                            Visits(legend = ChartLegend(side), zoom = ChartZoom(navigator = true))
                        }
                    )
                }
        )
        assertOver(said)
        assertTrue(said.getValue("Top_wrapped") > said.getValue("Top"), "a legend on more lines is taller")
        assertEquals(said.getValue("Top_wrapped"), said.getValue("Top_wrapped_names"), "its entries as switches or not")
        assertTrue(said.getValue("Bottom_zoomed") > said.getValue("Bottom"), "with its buttons and navigator")
    }

    @Test
    fun a_pie_says_the_height_its_legend_takes() = runComposeUiTest {
        val said = sayEach(
            SIDES.map { side -> side.name to @Composable { Sources(legend = ChartLegend(side)) } } +
                listOf(ChartLegendPosition.Top, ChartLegendPosition.Bottom).map { side ->
                    "${side.name}_wrapped" to @Composable {
                        // Its entries as switches above it, and as names alone under it.
                        val toggles = side == ChartLegendPosition.Top
                        Sources(slices = MANY_SLICES, width = NARROW, legend = ChartLegend(side, toggles = toggles))
                    }
                }
        )
        assertOver(said)
        assertTrue(said.getValue("Bottom_wrapped") > said.getValue("Bottom"), "a legend on more lines is taller")
    }

    @Test
    fun a_scatter_chart_says_the_height_its_legend_takes() = runComposeUiTest {
        assertOver(sayEach(SIDES.map { side -> side.name to @Composable { Study(legend = ChartLegend(side)) } }))
    }

    @Test
    fun a_round_chart_says_the_height_its_legend_takes() = runComposeUiTest {
        assertOver(sayEach(SIDES.map { side -> side.name to @Composable { Webs(legend = ChartLegend(side)) } }))
    }

    @Test
    fun a_chart_of_rectangles_says_the_height_its_scale_takes() = runComposeUiTest {
        assertOver(sayEach(SIDES.map { side -> side.name to @Composable { Grid(legend = ChartLegend(side)) } }))
    }

    /**
     * Lays each chart of [charts] out on its own, asked first how tall it is, and in a row as tall as its tallest
     * child, with a foot under it as a card has, beside a strip that fills the row's height. Each says the height it
     * is laid out at, is as tall in the row as on its own, and has its foot whole under it there. What each is laid
     * out at on its own, by its key.
     */
    private fun ComposeUiTest.sayEach(charts: List<Pair<String, @Composable () -> Unit>>): Map<String, Int> {
        val said = charts.associate { (key, _) -> key to Said() }
        setContent {
            TestTheme {
                // Scrolled, so that every chart has all the height it asks for below the window's edge too.
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    charts.forEach { (key, chart) ->
                        Asked(said.getValue(key), Modifier.testTag("alone_$key"), chart)
                        Row(Modifier.height(IntrinsicSize.Max).testTag("row_$key")) {
                            Column {
                                Box(Modifier.testTag("in_a_row_$key")) { chart() }
                                Box(Modifier.size(FOOT).testTag("foot_$key"))
                            }
                            Box(Modifier.width(FOOT).fillMaxHeight())
                        }
                    }
                }
            }
        }
        waitForIdle()
        val foot = with(density) { FOOT.roundToPx() }
        val wrong = charts.flatMap { (key, _) ->
            val one = said.getValue(key)
            val alone = heightOf("alone_$key")
            val inARow = heightOf("in_a_row_$key")
            listOfNotNull(
                "$key said ${one.least} at the least and is ${one.laid}".takeIf { one.least != one.laid },
                "$key said ${one.most} at the most and is ${one.laid}".takeIf { one.most != one.laid },
                "$key is $inARow in a row and $alone alone".takeIf { inARow != alone },
                "$key has a foot ${heightOf("foot_$key")} tall".takeIf { heightOf("foot_$key") != foot },
                "$key's row is ${heightOf("row_$key")}".takeIf { heightOf("row_$key") != alone + foot }
            )
        }
        assertEquals(emptyList(), wrong)
        return said.mapValues { it.value.laid }
    }

    /** A legend above or under the chart makes it taller, and one beside it does not. */
    private fun assertOver(said: Map<String, Int>) {
        val beside = said.getValue(ChartLegendPosition.Start.name)
        assertEquals(beside, said.getValue(ChartLegendPosition.End.name), "beside it at either side")
        assertTrue(said.getValue(ChartLegendPosition.Top.name) > beside, "above it")
        assertTrue(said.getValue(ChartLegendPosition.Bottom.name) > beside, "under it")
    }

    private fun ComposeUiTest.heightOf(tag: String): Int = onNodeWithTag(tag).fetchSemanticsNode().size.height

    /** What a chart said of its height before it was laid out, and how tall it was laid out, in pixels. */
    private class Said {
        var least = -1
        var most = -1
        var laid = -1
    }

    /**
     * Lays [chart] out as it is let be, having asked it first how tall it is as a row asks it: at the width it asks
     * for, no wider than it is let have. A chart's box of a width passes the width it is asked at to the chart
     * (`Modifier.width`), and asked at the window's width the chart would be as wide as that.
     */
    @Composable
    private fun Asked(
        said: Said,
        modifier: Modifier,
        chart: @Composable () -> Unit
    ) {
        Layout(chart, modifier) { measurables, constraints ->
            val one = measurables.single()
            val wide = one.maxIntrinsicWidth(Constraints.Infinity).coerceAtMost(constraints.maxWidth)
            said.least = one.minIntrinsicHeight(wide)
            said.most = one.maxIntrinsicHeight(wide)
            val placed = one.measure(constraints)
            said.laid = placed.height
            layout(placed.width, placed.height) { placed.place(0, 0) }
        }
    }

    private companion object {
        val SIDES = ChartLegendPosition.entries

        /** What stands under a chart in a card, and the strip beside it. */
        val FOOT = 20.dp

        /** How wide a chart is whose legend takes more than a line. */
        val NARROW = 240.dp

        /**
         * Six names of several words. Their entries take a line each of a narrow chart, and would take a third of
         * one each as narrow as their longest words: a row of entries that set them so would say too few lines.
         */
        val LONG_NAMES = listOf(
            "Sales in the north",
            "Sales in the south",
            "Sales in the east",
            "Sales in the west",
            "Sales in the middle",
            "Sales from abroad"
        )

        /** Six series of [LONG_NAMES]. */
        val MANY_SERIES = LONG_NAMES.mapIndexed { index, name ->
            LineSeries("s$index", name, FOUR_MONTHS, x = { it.name }, y = { it.desktop })
        }

        /** Six slices of [LONG_NAMES]. */
        val MANY_SLICES = LONG_NAMES.mapIndexed { index, name -> PieSlice("s$index", name, 10 + index) }
    }
}
