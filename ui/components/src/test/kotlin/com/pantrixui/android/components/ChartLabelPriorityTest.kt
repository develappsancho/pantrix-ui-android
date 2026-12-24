package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartStacking
import com.pantrixui.android.components.chart.cartesian.ChartYAxis
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.RangeSeries
import com.pantrixui.android.components.chart.common.ChartDataLabelPriority
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.export.ChartExportFormat
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Which values of a chart have their labels where not all of them have room: read from the chart's file, whose words
 * come in the order they were written. The lines lie flat, so that a label stands on those beside it.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class ChartLabelPriorityTest {
    private val files = mutableListOf<ChartExportFile>()

    private fun labels(
        priority: ChartDataLabelPriority,
        sign: String = "#"
    ): ChartDataLabels = ChartDataLabels(format = { "$sign${it.toInt()}" }, priority = priority)

    private fun line(
        key: String,
        values: List<Int>,
        labels: ChartDataLabels,
        axis: ChartYAxis = ChartYAxis.First
    ): ChartSeries = LineSeries(
        key = key,
        name = key,
        data = values.withIndex().toList(),
        x = { "p${it.index}" },
        y = { it.value },
        axis = axis,
        labels = labels
    )

    /** An axis from nought to [most] with nothing written beside it, for a label at a side to stand on. */
    private fun upTo(most: Int): ChartAxis = ChartAxis(min = 0.0, max = most.toDouble(), labels = false)

    /** The labels the chart has once [show] has given it its series, in the order they were written. */
    private fun ComposeUiTest.written(show: () -> Unit): List<String> {
        show()
        waitForIdle()
        files.clear()
        onNodeWithTag("$CHART.Export").performClick()
        waitForIdle()
        return Regex(">([#@%+-][^<]*)</text>").findAll(files.single().bytes.decodeToString())
            .map { it.groupValues[1] }.toList()
    }

    /** One page whose series change: a composition for each of them would be a test for each in a browser. */
    private fun shows(check: ComposeUiTest.((List<ChartSeries>, ChartStacking) -> List<String>) -> Unit) =
        runComposeUiTest {
            var series by mutableStateOf(emptyList<ChartSeries>())
            var stacking by mutableStateOf(ChartStacking.Normal)
            setContent {
                TestTheme {
                    Visits(
                        series = series,
                        modifier = Modifier.height(200.dp),
                        width = 160.dp,
                        xAxis = null,
                        // A stack that stands as shares goes from none of a hundred to all of it by itself.
                        yAxis = if (stacking == ChartStacking.Percent) ChartAxis(labels = false) else upTo(10_000),
                        secondYAxis = ChartAxis(min = -100_000.0, max = 100_000.0, labels = false),
                        legend = null,
                        stacking = stacking,
                        export = ChartExport(formats = listOf(ChartExportFormat.Svg)) { files += it }
                    )
                }
            }
            check { given, stands ->
                written {
                    series = given
                    stacking = stands
                }
            }
        }

    /**
     * In order the first place is written and what would stand on it is not; the largest first, the peak is, and the
     * latest first, the last place. Which of the others have room depends on the platform's letters.
     */
    @Test
    fun a_series_says_which_of_its_values_is_written_first() = shows { written ->
        val values = listOf(500, 510, 520, 530, 540, 599, 545, 535, 525, 515, 505, 501)
        val of = { priority: ChartDataLabelPriority ->
            written(listOf(line("a", values, labels(priority))), ChartStacking.Normal)
        }
        val inOrder = of(ChartDataLabelPriority.InOrder)
        assertTrue(inOrder.size in 2 until values.size, "some have no room: $inOrder")
        assertEquals("#500", inOrder.first())
        assertEquals(inOrder, values.map { "#$it" }.filter { it in inOrder }, "as they come")
        val largest = of(ChartDataLabelPriority.Largest)
        assertEquals("#599", largest.first(), "$largest")
        assertEquals(largest.sortedDescending(), largest, "from the largest down")
        val latest = of(ChartDataLabelPriority.Latest)
        assertEquals("#501", latest.first(), "$latest")
        assertEquals(latest, values.asReversed().map { "#$it" }.filter { it in latest }, "from the last place back")
    }

    /**
     * The series that ask for the largest are written together, those that ask for nothing after them. The largest is
     * the one that goes furthest along the axis it is read by, under nought as well as over it.
     */
    @Test
    fun the_largest_of_every_series_that_asks_comes_first() = shows { written ->
        val asks = labels(ChartDataLabelPriority.Largest)
        val plain = labels(ChartDataLabelPriority.InOrder, sign = "@")
        val two = written(
            listOf(
                line("n", listOf(900, 900), plain),
                line("a", listOf(3000, 100), asks),
                line("b", listOf(1, 5000), asks)
            ),
            ChartStacking.Normal
        )
        assertEquals(listOf("#5000", "#3000", "#100", "#1"), two.filter { it.startsWith("#") }, "$two")
        assertTrue(two.indexOfFirst { it.startsWith("@") } > two.indexOfLast { it.startsWith("#") }, "$two")
        // 40 000 of 100 000 is less of its axis than 5000 of 10 000.
        val axes = written(
            listOf(line("a", listOf(40_000, 0), asks, ChartYAxis.Second), line("b", listOf(0, 5000), asks)),
            ChartStacking.Normal
        )
        assertEquals(listOf("#5000", "#40000"), axes.take(2))
        // Beside the series of the first axis alone, one that goes under nought by the second.
        val under = written(
            listOf(line("a", listOf(20_000, -30_000, 10_000), asks, ChartYAxis.Second)),
            ChartStacking.Normal
        )
        assertEquals(listOf("#-30000", "#20000", "#10000"), under)
    }

    /**
     * A value's label stands where its own line does not run: over the point as a rule, and under the bottom of a dip.
     * Where the places are crowded and the line runs through both, the value has none.
     */
    @Test
    fun a_label_keeps_off_its_own_line() = shows { written ->
        val asks = labels(ChartDataLabelPriority.Largest)

        fun heightOf(vararg values: Int): Float {
            assertTrue("#1000" in written(listOf(line("a", values.toList(), asks)), ChartStacking.Normal))
            val svg = files.single().bytes.decodeToString()
            return Regex("""<text[^>]* y="([0-9.]+)"[^>]*>#1000</text>""").find(svg)!!.groupValues[1].toFloat()
        }
        val flat = heightOf(1000, 1000, 1000)
        assertTrue(heightOf(5000, 1000, 5000) > flat + 10f, "the label of a dip is under it")
        assertEquals(flat, heightOf(500, 1000, 500), "the label of a peak is over it")
        // Fifteen teeth in the width of a few labels: the tops and the feet have theirs, and the ways between none.
        val teeth = List(60) { listOf(3000, 5000, 7000, 5000)[it % 4] }
        val crowded = written(listOf(line("a", teeth, asks)), ChartStacking.Normal)
        assertEquals(setOf("#7000", "#3000"), crowded.toSet(), "$crowded")
    }

    /** A range's two values are two labels, each as large as it is; a share of a stack is compared as the share. */
    @Test
    fun a_range_and_a_share_are_told_by_what_is_written() = shows { written ->
        val asks = labels(ChartDataLabelPriority.Largest)
        val rows = listOf(Triple("p0", 3000, 7000), Triple("p1", 4000, 6000))
        val range = RangeSeries("r", "R", rows, { it.first }, low = { it.second }, high = { it.third }, labels = asks)
        val ends = written(listOf(range), ChartStacking.Normal)
        assertEquals(listOf("#7000", "#6000", "#4000", "#3000"), ends)
        // At the first place seven of ten, at the second 300 of 1000: the share is what is compared.
        val share = ChartDataLabels(format = { "%${(it * 100).toInt()}" }, priority = ChartDataLabelPriority.Largest)
        val places = listOf("p0" to 7, "p1" to 300)
        val rest = listOf("p0" to 3, "p1" to 700)
        val stack = listOf(places to "a", rest to "b").map { (of, key) ->
            BarSeries(key, key, of, x = { it.first }, y = { it.second }, stack = "s", labels = share)
        }
        val shares = written(stack, ChartStacking.Percent)
        assertEquals(setOf("%70", "%30"), shares.toSet())
        assertEquals(listOf("%70", "%70"), shares.take(2), "$shares")
    }
}
