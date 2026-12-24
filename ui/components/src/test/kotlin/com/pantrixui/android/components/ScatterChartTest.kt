package com.pantrixui.android.components

import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartMark
import com.pantrixui.android.components.chart.cartesian.ChartReferenceBand
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.scatter.BubbleSizes
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A scatter chart: what a screen reader is told of it and of its points, what its legend does, what its tooltip
 * writes and where it stands, and how large the chart and the boxes on its points are.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ScatterChartTest {
    private val ada = listOf(
        Reading(0, 0, weight = 50, name = "Lin"),
        Reading(100, 100, weight = 100, name = "Max"),
        Reading(50, 50, weight = 70, name = "Ada")
    )

    /**
     * To a screen reader the plot is a picture with the chart's description, and each point says its series and
     * its two values, under the letters they go by where the axes have no titles.
     */
    @Test
    fun a_screen_reader_is_told_the_chart_and_then_each_point() = runComposeUiTest {
        var description by mutableStateOf<String?>("A trial")
        setContent { TestTheme { Study(description = description) } }
        assertEquals("A trial", saidOf(SCATTER_PLOT))
        assertEquals(Role.Image, onNodeWithTag(SCATTER_PLOT).fetchSemanticsNode().config[SemanticsProperties.Role])
        assertEquals("Treated: x 50, y 50", saidOf(scatterPoint("treated", 3)))
        assertEquals("Control: x 75, y 25", saidOf(scatterPoint("control", 2)))
        val chart = onNodeWithTag(SCATTER, useUnmergedTree = true).fetchSemanticsNode()
        assertEquals(true, chart.config.getOrNull(SemanticsProperties.IsTraversalGroup), "read as one group")
        // The plot, then the points series by series, each along the chart, then the legend under it.
        val read = chart.children.mapNotNull { it.config.getOrNull(SemanticsProperties.TestTag) }
        val points = listOf("treated" to 1, "treated" to 4, "treated" to 3, "treated" to 5, "treated" to 2) +
            listOf("control" to 1, "control" to 2)
        assertEquals(
            listOf(SCATTER_PLOT) + points.map { scatterPoint(it.first, it.second) } +
                listOf(scatterLegend("treated"), scatterLegend("control")),
            read
        )
        description = null
        waitForIdle()
        assertEquals("Chart: Treated, Control", saidOf(SCATTER_PLOT))
    }

    /** A point says what it is called, and each of its values by its axis' title and as its axis writes it. */
    @Test
    fun a_point_says_its_name_and_its_values_by_their_titles() = runComposeUiTest {
        setContent {
            TestTheme {
                Study(
                    series = weighed(ada),
                    xAxis = ChartAxis(title = "Dose", format = { "${it.toInt()} mg" }),
                    yAxis = ChartAxis(title = "Effect"),
                    sizes = BubbleSizes(title = "Weight", format = { "${it.toInt()} kg" })
                )
            }
        }
        assertEquals("Treated, Ada: Dose 50 mg, Effect 50, Weight 70 kg", saidOf(scatterPoint("treated", 3)))
    }

    /** The marks that have a label are said after the description, each with the value it stands at. */
    @Test
    fun a_mark_with_a_label_is_said_after_the_description() = runComposeUiTest {
        val marks = listOf(
            ChartReferenceLine(y = 60, label = "Target"),
            ChartReferenceBand(x1 = 20, x2 = 40, label = "Usual"),
            ChartReferenceLine(x = 5),
            ChartReferenceLine(x = 80, label = "Limit")
        )
        val doses = ChartAxis(format = { "${it.toInt()} mg" })
        setContent { TestTheme { Study(marks = marks, xAxis = doses, description = "A trial") } }
        assertEquals("A trial. Target: 60. Usual: 20 mg \u2013 40 mg. Limit: 80 mg", saidOf(SCATTER_PLOT))
    }

    /** A chart of more than two hundred points is told by its description alone. */
    @Test
    fun a_chart_of_very_many_points_is_told_by_its_description() = runComposeUiTest {
        var count by mutableStateOf(200)
        setContent { TestTheme { Study(series = weighed(List(count) { Reading(it, it) })) } }
        onNodeWithTag(scatterPoint("treated", 200)).assertExists()
        count = 201
        waitForIdle()
        onNodeWithTag(scatterPoint("treated", 1)).assertDoesNotExist()
        onNodeWithTag(SCATTER_PLOT).assertExists()
    }

    /**
     * The legend lists the series, and a press on an entry takes its series out of the chart and reports it; a
     * chart of one series has no legend unless it asks for one.
     */
    @Test
    fun the_legend_takes_a_series_out_of_the_chart() = runComposeUiTest {
        val state = ChartState()
        val analytics = RecordingAnalytics()
        var series by mutableStateOf(studySeries())
        var legend by mutableStateOf<ChartLegend?>(ChartLegend())
        setContent {
            TestTheme(analytics = analytics) {
                Study(series = series, legend = legend, state = state)
            }
        }
        assertEquals(listOf("Treated", "Control"), textsUnder(SCATTER).take(2))
        onNodeWithTag(scatterLegend("control")).performClick()
        waitForIdle()
        assertEquals(setOf("control"), state.hidden)
        onNodeWithTag(scatterPoint("control", 1)).assertDoesNotExist()
        onNodeWithTag(scatterPoint("treated", 1)).assertExists()
        onNodeWithTag(scatterLegend("control")).assertExists()
        val told = mapOf("series" to "control", "shown" to "false")
        assertEquals(listOf(PantrixUiEvent("ScatterChart", "toggle", SCATTER, null, told)), analytics.events)
        onNodeWithTag(scatterLegend("control")).performClick()
        waitForIdle()
        onNodeWithTag(scatterPoint("control", 1)).assertExists()
        assertEquals(told + ("shown" to "true"), analytics.events.last().props)
        series = studySeries().take(1)
        waitForIdle()
        onNodeWithTag(scatterLegend("treated")).assertDoesNotExist()
        legend = ChartLegend(always = true)
        waitForIdle()
        onNodeWithTag(scatterLegend("treated")).assertExists()
        series = studySeries()
        legend = null
        waitForIdle()
        onNodeWithTag(scatterLegend("treated")).assertDoesNotExist()
    }

    /**
     * The tooltip's heading is the series of the point that is pointed at, and under it a row for each of the
     * point's values, under the letter it goes by. A selection that names no point of the chart shows none.
     */
    @Test
    fun the_tooltip_writes_the_point_s_values() = runComposeUiTest {
        val state = ChartState()
        var tooltip by mutableStateOf<ChartTooltip?>(ChartTooltip())
        setContent { TestTheme { Study(tooltip = tooltip, state = state) } }
        onNodeWithTag(SCATTER_TOOLTIP).assertDoesNotExist()
        state.selection = ChartSelection(1, "control")
        waitForIdle()
        assertEquals(listOf("Control", "x", "75", "y", "25"), textsUnder(SCATTER_TOOLTIP))
        tooltip = ChartTooltip(format = { "${it.toInt()}%" })
        waitForIdle()
        assertEquals(listOf("Control", "x", "75", "y", "25%"), textsUnder(SCATTER_TOOLTIP))
        listOf(ChartSelection(7, "control"), ChartSelection(1, "other"), ChartSelection("Jan"), null).forEach { none ->
            state.selection = none
            waitForIdle()
            onNodeWithTag(SCATTER_TOOLTIP).assertDoesNotExist()
        }
        // A series the legend has taken out has no point to show.
        state.selection = ChartSelection(1, "control")
        state.hidden = setOf("control")
        waitForIdle()
        onNodeWithTag(SCATTER_TOOLTIP).assertDoesNotExist()
        state.hidden = emptySet()
        tooltip = null
        waitForIdle()
        onNodeWithTag(SCATTER_TOOLTIP).assertDoesNotExist()
    }

    /**
     * A point that is called something has its name for the tooltip's heading, with its series' after it where the
     * chart has more than one; its values go by their axes' titles and are written as the axes write them, its
     * size among them. A tooltip's own content is given the same rows.
     */
    @Test
    fun the_tooltip_names_a_point_and_its_values() = runComposeUiTest {
        val state = ChartState()
        var series by mutableStateOf(weighed(ada))
        var own by mutableStateOf(false)
        val handed = mutableListOf<List<ChartPoint>>()
        setContent {
            TestTheme {
                Study(
                    series = series,
                    xAxis = ChartAxis(title = "Dose", format = { "${it.toInt()} mg" }),
                    yAxis = ChartAxis(title = "Effect"),
                    sizes = BubbleSizes(title = "Weight", format = { "${it.toInt()} kg" }),
                    tooltip = ChartTooltip(
                        content = if (own) {
                            { points ->
                                handed += points
                                PantrixText("own")
                            }
                        } else {
                            null
                        }
                    ),
                    state = state
                )
            }
        }
        state.selection = ChartSelection(2, "treated")
        waitForIdle()
        val rows = listOf("Dose", "50 mg", "Effect", "50", "Weight", "70 kg")
        assertEquals(listOf("Ada") + rows, textsUnder(SCATTER_TOOLTIP))
        series = weighed(ada) + studySeries().drop(1)
        waitForIdle()
        assertEquals(listOf("Ada \u00B7 Treated") + rows, textsUnder(SCATTER_TOOLTIP))
        own = true
        waitForIdle()
        assertEquals(listOf("own"), textsUnder(SCATTER_TOOLTIP))
        val given = handed.last()
        assertEquals(listOf("Dose", "Effect", "Weight"), given.map { it.name })
        assertEquals(listOf(50.0, 50.0, 70.0), given.map { it.value })
        val size = given.last()
        assertEquals(listOf("treated" to 2, "Ada" to "70 kg"), listOf(size.series to size.x, size.label to size.text))
    }

    /** With no title for the sizes, a bubble's size goes by the letter z, and is written as a number. */
    @Test
    fun a_size_with_no_title_goes_by_a_letter() = runComposeUiTest {
        val state = ChartState(emptySet()).apply { selection = ChartSelection(1, "treated") }
        setContent { TestTheme { Study(series = weighed(ada), state = state) } }
        assertEquals(listOf("Max", "x", "100", "y", "100", "z", "100"), textsUnder(SCATTER_TOOLTIP))
    }

    /**
     * The tooltip stands beside the point it is of, a gap past the point's edge, on the side lines go on to where
     * it has room and on the other where it has not, with its middle at the point's height and inside the chart.
     */
    @Test
    fun the_tooltip_stands_beside_the_point() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Study(state = state) } }
        val plot = boundsOf(SCATTER_PLOT)

        fun cardFor(row: Int) = boundsOf(SCATTER_TOOLTIP).also {
            check(state.selection == ChartSelection(row, "treated"))
        }
        state.selection = ChartSelection(2, "treated")
        waitForIdle()
        val middle = boundsOf(scatterPoint("treated", 3))
        val beside = cardFor(2)
        // Four dp from the point's middle to its edge, and the tooltip's gap of sixteen past it.
        val across = (middle.left + middle.right) / 2
        val up = (middle.top + middle.bottom) / 2
        assertTrue((beside.left - across - 20.dp).value in -1f..1f, "a gap past the point: $beside, $middle")
        assertTrue(((beside.top + beside.bottom) / 2 - up).value in -1f..1f, "at the point's height: $beside")
        state.selection = ChartSelection(1, "treated")
        waitForIdle()
        val corner = boundsOf(scatterPoint("treated", 2))
        val before = cardFor(1)
        assertTrue(((corner.left + corner.right) / 2 - before.right - 20.dp).value in -1f..1f, "before it: $before")
        assertTrue(before.top >= plot.top && before.bottom <= plot.bottom, "inside the chart: $before, $plot")
    }

    /**
     * Where the tooltip has no room beside the point it stands over it, a gap above it, with its middle over the
     * point's; where it has no room above either, a gap under it. It stays inside the chart.
     */
    @Test
    fun the_tooltip_stands_over_the_point_in_a_narrow_chart() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Study(width = 130.dp, legend = null, state = state) } }
        val chart = boundsOf(SCATTER)
        state.selection = ChartSelection(2, "treated")
        waitForIdle()
        val middle = boundsOf(scatterPoint("treated", 3))
        val above = boundsOf(SCATTER_TOOLTIP)
        val across = (middle.left + middle.right) / 2
        val up = (middle.top + middle.bottom) / 2
        assertTrue((up - 20.dp - above.bottom).value in -1f..1f, "a gap above the point: $above, $middle")
        assertTrue(((above.left + above.right) / 2 - across).value in -1f..1f, "its middle over the point's: $above")
        state.selection = ChartSelection(3, "treated")
        waitForIdle()
        val top = boundsOf(scatterPoint("treated", 4))
        val under = boundsOf(SCATTER_TOOLTIP)
        assertTrue((under.top - (top.top + top.bottom) / 2 - 20.dp).value in -1f..1f, "a gap under it: $under, $top")
        assertEquals(chart.left, under.left, "moved in where it would stand out of the chart")
        // Three quarters of the way along: no room beside it, and its middle too near the chart's end.
        state.selection = ChartSelection(1, "control")
        waitForIdle()
        assertEquals(chart.right, boundsOf(SCATTER_TOOLTIP).right, "at the other side too")
    }

    /** An axis goes far enough to show a mark that stands past its values, along the chart and up it. */
    @Test
    fun an_axis_goes_far_enough_to_show_a_mark() = runComposeUiTest {
        var marks by mutableStateOf(emptyList<ChartMark>())
        setContent { TestTheme { Study(marks = marks) } }
        val alone = boundsOf(scatterPoint("treated", 2))
        marks = listOf(ChartReferenceLine(x = 180))
        waitForIdle()
        val beforeTheLine = boundsOf(scatterPoint("treated", 2))
        assertTrue(beforeTheLine.left < alone.left - 100.dp, "the axis along the chart goes on: $beforeTheLine")
        assertEquals(alone.top, beforeTheLine.top, "and the axis up it is as it was")
        marks = listOf(ChartReferenceBand(y1 = 150, y2 = 190))
        waitForIdle()
        val underTheBand = boundsOf(scatterPoint("treated", 2))
        assertTrue(underTheBand.top > alone.top + 50.dp, "the axis up the chart goes on to the band: $underTheBand")
        assertEquals(alone.left, underTheBand.left)
    }

    /**
     * With nothing written about it the plot is the chart, less what a pointed point reaches at each side, and a
     * plain point at the end of an axis stands on the plot's very edge.
     */
    @Test
    fun a_point_at_the_end_of_an_axis_stands_on_the_plot_s_edge() = runComposeUiTest {
        setContent { TestTheme { Study(xAxis = null, yAxis = null, legend = null) } }
        val foot = boundsOf(scatterPoint("treated", 1))
        val top = boundsOf(scatterPoint("treated", 2))
        // Ten dp kept at each side, and a box of twenty-four about each point.
        assertEquals(listOf((-2).dp, 198.dp), listOf(foot.left, foot.top))
        assertEquals(listOf(378.dp, (-2).dp), listOf(top.left, top.top))
    }

    /**
     * A point's box lies on the point: a plain point's is as large as a finger can find, and a bubble's as large
     * as the bubble. The points stand where their values put them, between the plot's corners.
     */
    @Test
    fun a_point_s_box_lies_on_the_point() = runComposeUiTest {
        var bubbles by mutableStateOf(false)
        setContent { TestTheme { Study(series = if (bubbles) weighed(ada) else studySeries()) } }
        val boxes = (1..5).map { boundsOf(scatterPoint("treated", it)) }
        boxes.forEach { box -> assertEquals(24.dp to 24.dp, (box.right - box.left) to (box.bottom - box.top)) }
        val (foot, top, middle) = boxes
        assertTrue(top.left > foot.left && top.top < foot.top, "more is further along and further up: $foot, $top")
        assertTrue(((foot.left + top.left) / 2 - middle.left).value in -1f..1f, "halfway along: $middle")
        assertTrue(((foot.top + top.top) / 2 - middle.top).value in -1f..1f, "and halfway up: $middle")
        assertEquals(listOf(foot.left, top.left), listOf(boxes[3].left, boxes[4].left), "the other two corners")
        assertEquals(listOf(top.top, foot.top), listOf(boxes[3].top, boxes[4].top))
        bubbles = true
        waitForIdle()
        // Forty dp across the largest, and as much of its area as its weight is of the largest's for another.
        val largest = boundsOf(scatterPoint("treated", 2))
        val half = boundsOf(scatterPoint("treated", 1))
        assertEquals(40.dp, largest.right - largest.left)
        assertTrue(((half.right - half.left) - 28.dp).value in -1f..1f, "half the area: $half")
    }

    /**
     * The chart is as wide as its room. Told no height, its plot is as tall as its style says and the legend adds
     * its own; a height on its modifier is the whole chart's.
     */
    @Test
    fun the_chart_is_as_tall_as_its_style_says() = runComposeUiTest {
        var modifier by mutableStateOf<Modifier>(Modifier)
        var style by mutableStateOf<ChartStyle?>(null)
        setContent { TestTheme { Study(modifier = modifier, style = style) } }
        val chart = boundsOf(SCATTER)
        val plot = boundsOf(SCATTER_PLOT)
        assertEquals(SCATTER_WIDTH, chart.right - chart.left)
        assertEquals(220.dp, plot.bottom - plot.top, "a phone's chart")
        val entry = boundsOf(scatterLegend("treated"))
        assertTrue(entry.top >= plot.bottom + 8.dp && chart.bottom >= entry.bottom, "the legend under it: $entry")
        style = ChartStyle(height = 150.dp)
        waitForIdle()
        assertEquals(150.dp, boundsOf(SCATTER_PLOT).let { it.bottom - it.top })
        modifier = Modifier.height(200.dp)
        waitForIdle()
        assertEquals(200.dp, boundsOf(SCATTER).let { it.bottom - it.top }, "the whole chart")
        assertTrue(boundsOf(SCATTER_PLOT).let { it.bottom - it.top } < 200.dp, "the legend's height is of it")
    }

    /** The legend stands where it is asked to, and the plot has what it leaves. */
    @Test
    fun the_legend_stands_at_the_side_it_is_asked_to() = runComposeUiTest {
        var position by mutableStateOf(ChartLegendPosition.Top)
        setContent { TestTheme { Study(legend = ChartLegend(position = position)) } }
        ChartLegendPosition.entries.forEach { next ->
            position = next
            waitForIdle()
            val plot = boundsOf(SCATTER_PLOT)
            val entry = boundsOf(scatterLegend("treated"))
            val clear = when (next) {
                ChartLegendPosition.Top -> entry.bottom <= plot.top
                ChartLegendPosition.Bottom -> entry.top >= plot.bottom
                ChartLegendPosition.Start -> entry.right <= plot.left
                ChartLegendPosition.End -> entry.left >= plot.right
            }
            assertTrue(clear, "the legend at $next: $entry, the plot $plot")
        }
    }

    /** In a language read from the right the values along the chart run from the right. */
    @Test
    fun the_values_run_from_the_right_in_a_language_read_from_the_right() = runComposeUiTest {
        setContent { TestTheme(locale = PantrixLocale.Arabic) { Study() } }
        val nought = boundsOf(scatterPoint("treated", 1))
        val hundred = boundsOf(scatterPoint("treated", 2))
        assertTrue(nought.left > hundred.left, "nought at the right: $nought, $hundred")
        assertTrue(hundred.top < nought.top, "and more is still further up")
    }

    /** A scatter chart with no point says so, to a screen reader after its description; one with a point does not. */
    @Test
    fun a_scatter_chart_with_no_point_says_so() = runComposeUiTest {
        var treated by mutableStateOf(listOf(Reading(null, 5), Reading(5, null)))
        setContent { TestTheme { Study(series = studySeries(treated, emptyList()), description = "Doses") } }
        assertEquals("Doses. No data", saidOf(SCATTER_PLOT))
        treated = THE_TREATED
        waitForIdle()
        assertEquals("Doses", saidOf(SCATTER_PLOT))
    }
}
