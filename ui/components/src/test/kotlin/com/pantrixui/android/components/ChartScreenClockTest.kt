package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartReading
import com.pantrixui.android.components.chart.cartesian.ChartTime
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.cartesianModel
import com.pantrixui.android.components.chart.gantt.GanttTask
import com.pantrixui.android.components.chart.gantt.PantrixGanttChart
import com.pantrixui.android.components.chart.polar.PolarSeries
import com.pantrixui.android.components.chart.radar.RadarSeries
import com.pantrixui.android.foundation.date.LocalPantrixClock
import com.pantrixui.android.foundation.date.PantrixClock
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/**
 * Charts read their moments by the screen's clock ([LocalPantrixClock]) where their axis names no clock of its own:
 * a test sets one, and a chart says the same on every device. Each chart is read by Istanbul's clock and then by New
 * York's, seven hours apart: no device shows both.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartScreenClockTest {
    private fun day(number: Int): Instant = Instant.parse("2026-10-${number.toString().padStart(2, '0')}T00:00:00Z")

    /** Three days and a value on each. */
    private val days = listOf(13 to 1, 14 to 2, 15 to 3)

    private val inIstanbul = PantrixClock(Clock.System) { 3.hours }

    private val inNewYork = PantrixClock(Clock.System) { (-4).hours }

    /** The screen's clock of a test: Istanbul's, until the test turns to another. */
    private var clock by mutableStateOf(inIstanbul)

    /** [content] on a screen whose clock is [clock]. */
    @Composable
    private fun ByTheClock(content: @Composable () -> Unit) {
        TestTheme { CompositionLocalProvider(LocalPantrixClock provides clock, content = content) }
    }

    /** Turns the screen's clock to New York's. */
    private fun ComposeUiTest.turnToNewYork() {
        clock = inNewYork
        waitForIdle()
    }

    /** A chart's reading takes the offset it is given, and an axis that names a clock keeps its own. */
    @Test
    fun a_reading_takes_the_offset_it_is_given_unless_its_axis_names_one() {
        val visits = LineSeries("v", "Visits", days, x = { day(it.first) }, y = { it.second })
        val model = cartesianModel(listOf(visits))
        val english = PantrixStrings.English
        val unnamed = { offset: Duration ->
            ChartReading(model, ChartAxis(), null, null, null, english, utcOffset = { offset }).places
        }
        assertEquals(listOf("Oct 13, 2026 03:00", "Oct 14, 2026 03:00", "Oct 15, 2026 03:00"), unnamed(3.hours))
        assertEquals(listOf("Oct 12, 2026 20:00", "Oct 13, 2026 20:00", "Oct 14, 2026 20:00"), unnamed((-4).hours))
        val byUtc = ChartAxis(time = ChartTime(offset = { Duration.ZERO }))
        val named = ChartReading(model, byUtc, null, null, null, english, utcOffset = { 3.hours })
        assertEquals(listOf("Oct 13, 2026", "Oct 14, 2026", "Oct 15, 2026"), named.places)
    }

    /** A chart of moments says its places by the screen's clock. */
    @Test
    fun a_chart_says_its_moments_by_the_screen_s_clock() = runComposeUiTest {
        val bars = BarSeries("v", "Visits", days, x = { day(it.first) }, y = { it.second })
        setContent { ByTheClock { Visits(series = listOf(bars), yAxis = null) } }
        val said = listOf("Oct 13, 2026 03:00: 1", "Oct 14, 2026 03:00: 2", "Oct 15, 2026 03:00: 3")
        assertEquals(said, (1..3).map { saidOf(chartPlace(it)) })
        turnToNewYork()
        assertEquals("Oct 12, 2026 20:00: 1", saidOf(chartPlace(1)))
    }

    /** A polar chart and a radar chart of moments say them by the screen's clock too. */
    @Test
    fun round_charts_say_their_moments_by_the_screen_s_clock() = runComposeUiTest {
        val bars = PolarSeries("v", "Visits", days, x = { day(it.first) }, y = { it.second })
        val web = RadarSeries("v", "Visits", days, x = { day(it.first) }, y = { it.second })
        setContent {
            ByTheClock {
                Column {
                    Rose(series = listOf(bars))
                    Webs(series = listOf(web))
                }
            }
        }
        assertEquals("Oct 13, 2026 03:00: 1", saidOf("$POLAR.Point_1"))
        assertEquals("Oct 15, 2026 03:00: 3", saidOf("$RADAR.Point_3"))
        turnToNewYork()
        assertEquals("Oct 12, 2026 20:00: 1", saidOf("$POLAR.Point_1"))
        assertEquals("Oct 14, 2026 20:00: 3", saidOf("$RADAR.Point_3"))
    }

    /** A Gantt chart that names no clock reads its tasks' moments by the screen's. */
    @Test
    fun a_gantt_chart_reads_its_tasks_by_the_screen_s_clock() = runComposeUiTest {
        val plan = listOf(GanttTask("design", "Design", start = day(1), end = day(5)))
        setContent {
            ByTheClock { Box(Modifier.width(TILES_WIDTH)) { PantrixGanttChart(tasks = plan, tagKey = "plan") } }
        }
        assertEquals("Design: Oct 1, 2026 03:00 \u2013 Oct 5, 2026 03:00", saidOf("Gantt_plan.Task_1"))
        turnToNewYork()
        assertEquals("Design: Sep 30, 2026 20:00 \u2013 Oct 4, 2026 20:00", saidOf("Gantt_plan.Task_1"))
    }
}
