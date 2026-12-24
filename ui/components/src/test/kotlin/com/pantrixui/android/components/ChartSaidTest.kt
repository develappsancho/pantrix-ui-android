package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.ChartReferenceBand
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.ChartTime
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.gantt.GanttTask
import com.pantrixui.android.components.chart.gantt.PantrixGanttChart
import com.pantrixui.android.components.chart.pie.PantrixPieChart
import com.pantrixui.android.components.chart.pie.PieSlice
import com.pantrixui.android.components.chart.radar.PantrixRadarChart
import com.pantrixui.android.components.chart.radar.RadarSeries
import com.pantrixui.android.components.chart.scatter.PantrixScatterChart
import com.pantrixui.android.components.chart.scatter.ScatterSeries
import com.pantrixui.android.components.chart.statustracker.PantrixStatusTracker
import com.pantrixui.android.components.chart.statustracker.StatusBlock
import com.pantrixui.android.foundation.l10n.PantrixLocale
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * What a screen reader is told of a chart besides its places' own boxes: where the keys go in it, which part of it is
 * in view, and that what is out of view is not told; and that its sentences are joined as the language joins them.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class ChartSaidTest {
    /** What is said politely now, or null where nothing on the page says anything so. */
    private fun ComposeUiTest.politely(): String? =
        onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion), useUnmergedTree = true)
            .fetchSemanticsNodes()
            .singleOrNull()
            ?.config
            ?.getOrNull(SemanticsProperties.ContentDescription)
            ?.joinToString("|")

    private fun ComposeUiTest.press(
        tag: String,
        key: Key
    ): String? {
        onNodeWithTag(tag).performKeyInput { pressKey(key) }
        waitForIdle()
        return politely()
    }

    /** The part of the chart tagged [tag] that is said to be in view, or null where none is. */
    private fun ComposeUiTest.inView(tag: String): String? =
        onNodeWithTag(tag).fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription)

    /** How wide and how tall the box tagged [tag] is, in whole dp. */
    private fun ComposeUiTest.sizeOf(tag: String): Pair<Int, Int> =
        boundsOf(tag).let { (it.right - it.left).value.toInt() to (it.bottom - it.top).value.toInt() }

    /**
     * A place the keys go to is said as its own box says it, each time they go on; from before they went anywhere
     * there is a place to say it in, and it goes with the focus. A mouse says nothing: a pointer is not heard.
     */
    @Test
    fun the_place_the_keys_go_to_is_said() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Visits(state = state) } }
        assertNull(politely(), "a chart nothing is done to")
        onNodeWithTag(CHART_PLOT).requestFocus()
        assertEquals("", politely(), "the focus alone")
        assertEquals("Jan: Desktop 100, Mobile 40", press(CHART_PLOT, Key.DirectionRight))
        assertEquals("Feb: Desktop 300, Mobile 80", press(CHART_PLOT, Key.DirectionRight))
        assertEquals(saidOf(chartPlace(4)), press(CHART_PLOT, Key.MoveEnd), "as the place's box says it")
        assertEquals("", press(CHART_PLOT, Key.Escape), "nothing is pointed at")
        press(CHART_PLOT, Key.MoveHome)
        onNodeWithTag(CHART_PLOT).performMouseInput { moveTo(overPlace(3)) }
        waitForIdle()
        assertEquals("Mar", state.selection?.x, "the mouse points at March")
        assertEquals("", politely(), "and says nothing of it")
    }

    /**
     * Where the series are told apart, the one the keys are at is named, since the others of its place are not said.
     */
    @Test
    fun the_series_the_keys_go_to_is_named() = runComposeUiTest {
        setContent {
            TestTheme { Visits(tooltip = ChartTooltip(shared = false)) }
        }
        onNodeWithTag(CHART_PLOT).requestFocus()
        assertEquals("Jan: Desktop 100", press(CHART_PLOT, Key.DirectionRight))
        assertEquals("Jan: Mobile 40", press(CHART_PLOT, Key.DirectionDown))
        assertEquals("Feb: Mobile 80", press(CHART_PLOT, Key.DirectionRight))
    }

    /** Every chart the arrows go through says where they go: a pie, a radar, a scatter, a Gantt chart, a tracker. */
    @Test
    fun every_chart_with_keys_says_where_they_go() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixPieChart(
                        slices = listOf(PieSlice("a", "Apples", 30), PieSlice("p", "Pears", 10)),
                        modifier = Modifier.height(120.dp),
                        tagKey = "pie"
                    )
                    PantrixRadarChart(
                        series = listOf(RadarSeries("v", "Visits", FOUR_MONTHS, x = { it.name }, y = { it.desktop })),
                        modifier = Modifier.height(120.dp),
                        tagKey = "radar"
                    )
                    PantrixScatterChart(
                        series = listOf(ScatterSeries("s", "Shots", SHOTS, x = { it.first }, y = { it.second })),
                        modifier = Modifier.width(400.dp).height(120.dp),
                        tagKey = "scatter"
                    )
                    PantrixGanttChart(tasks = TASKS, time = UTC, tagKey = "plan")
                    PantrixStatusTracker(blocks = listOf(StatusBlock("Up"), StatusBlock("Down")), tagKey = "week")
                }
            }
        }
        val told = listOf(
            "PieChart_pie.Plot",
            "RadarChart_radar.Plot",
            "ScatterChart_scatter.Plot",
            "Gantt_plan.Plot",
            "StatusTracker_week.Blocks"
        ).map { tag ->
            onNodeWithTag(tag).requestFocus()
            press(tag, Key.MoveHome)
        }
        assertEquals(
            listOf(
                "Apples: 30 (75%)",
                "Jan: 100",
                "Shots: x 0, y 0",
                "Design: Oct 1, 2026 \u2013 Oct 5, 2026",
                "Up"
            ),
            told
        )
    }

    /**
     * A chart that is looked at closer says which of its places are in view, until all of them are again. One with a
     * navigator has them said there, once.
     */
    @Test
    fun a_chart_says_which_places_are_in_view() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Visits(zoom = ChartZoom(), state = state) } }
        assertNull(inView(CHART_PLOT), "all of them")
        state.zoomTo(1f / 3f, 1f)
        waitForIdle()
        assertEquals("Range in view: Feb to Apr", inView(CHART_PLOT))
        state.resetZoom()
        waitForIdle()
        assertNull(inView(CHART_PLOT), "all of them again")
    }

    /** With a navigator under it the plot does not say it a second time. */
    @Test
    fun a_navigator_says_what_is_in_view_for_its_chart() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Visits(zoom = ChartZoom(navigator = true), state = state) } }
        state.zoomTo(1f / 3f, 1f)
        waitForIdle()
        assertNull(inView(CHART_PLOT))
        assertEquals("Feb to Apr", inView("$CHART.Navigator"))
    }

    /**
     * A scatter chart says the parts of its two values in view, each by its axis' name, and gives a screen reader no
     * stop at a point that is in neither.
     */
    @Test
    fun a_scatter_says_the_values_in_view_and_only_the_points_in_them() = runComposeUiTest {
        val state = ChartState()
        setContent {
            TestTheme {
                PantrixScatterChart(
                    series = listOf(ScatterSeries("s", "Shots", SHOTS, x = { it.first }, y = { it.second })),
                    modifier = Modifier.width(400.dp).height(300.dp),
                    state = state,
                    zoom = ChartZoom(),
                    tagKey = "scatter"
                )
            }
        }
        val plot = "ScatterChart_scatter.Plot"
        val points = (1..3).map { "ScatterChart_scatter.Point_s_$it" }
        assertNull(inView(plot))
        assertTrue(points.all { sizeOf(it) == 24 to 24 }, "every point has a box")
        state.zoomTo(0f, 0.6f)
        waitForIdle()
        assertEquals("Range in view: x 0 to 6", inView(plot), "across alone")
        assertEquals(listOf(24 to 24, 24 to 24, 0 to 0), points.map { sizeOf(it) }, "the last is past the side")
        state.zoomValuesTo(0.2f, 0.6f)
        waitForIdle()
        assertEquals("Range in view: x 0 to 6, y 20 to 60", inView(plot))
        assertEquals(listOf(0 to 0, 24 to 24, 0 to 0), points.map { sizeOf(it) }, "the first is under the foot")
    }

    /**
     * A Gantt chart says the time in view, and gives a screen reader no stop at a task none of which is in it: one
     * that only reaches into it has its box, and a moment has while its diamond is seen.
     */
    @Test
    fun a_gantt_says_the_time_in_view_and_only_the_tasks_in_it() = runComposeUiTest {
        val state = ChartState()
        setContent {
            TestTheme {
                PantrixGanttChart(
                    tasks = TASKS,
                    modifier = Modifier.width(400.dp),
                    time = UTC,
                    zoom = ChartZoom(),
                    state = state,
                    tagKey = "plan"
                )
            }
        }
        val plot = "Gantt_plan.Plot"
        val tasks = (1..TASKS.size).map { "Gantt_plan.Task_$it" }

        fun seen(): List<Boolean> = tasks.map { sizeOf(it).first > 0 }
        assertNull(inView(plot))
        assertEquals(listOf(true, true, true), seen())
        // From the first of October to the eleventh, of a plan that runs to the twenty-first.
        state.zoomTo(0f, 0.5f)
        waitForIdle()
        assertEquals("Range in view: Oct 1, 2026 to Oct 11, 2026", inView(plot))
        assertEquals(listOf(true, true, false), seen(), "the launch is on the twenty-first")
        state.zoomTo(0.75f, 1f)
        waitForIdle()
        assertEquals(listOf(false, false, true), seen())
    }

    /** What a chart says is joined as the language joins it: Arabic's list has Arabic's comma. */
    @Test
    fun what_is_said_is_joined_in_the_language() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) {
                Visits(
                    marks = listOf(
                        ChartReferenceLine(y = 250, label = "الهدف"),
                        ChartReferenceBand(y1 = 100, y2 = 200, label = "المعتاد")
                    )
                )
            }
        }
        val told = "مخطط: Desktop، Mobile. الهدف: ٢٥٠. المعتاد: ١٠٠ \u2013 ٢٠٠"
        assertEquals(told, saidOf(CHART_PLOT))
        assertEquals("Jan: Desktop ١٠٠، Mobile ٤٠", saidOf(chartPlace(1)))
        onNodeWithTag(CHART_PLOT).requestFocus()
        assertEquals("Jan: Desktop ١٠٠، Mobile ٤٠", press(CHART_PLOT, Key.MoveHome))
    }

    private companion object {
        val SHOTS = listOf(0 to 0, 5 to 50, 10 to 100)

        fun day(number: Int): Instant = Instant.parse("2026-10-${number.toString().padStart(2, '0')}T00:00:00Z")

        val TASKS = listOf(
            GanttTask("design", "Design", day(1), day(5)),
            GanttTask("build", "Build", day(5), day(13)),
            GanttTask("launch", "Launch", day(21), day(21))
        )

        val UTC = ChartTime(offset = { Duration.ZERO })
    }
}
