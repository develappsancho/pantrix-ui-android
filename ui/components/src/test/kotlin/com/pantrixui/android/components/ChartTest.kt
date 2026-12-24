package com.pantrixui.android.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.area.PantrixAreaChart
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.PantrixChart
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendAlignment
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartMissing
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.line.PantrixLineChart
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.l10n.PantrixLocale
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A chart as its reader meets it: what a screen reader is told, what its legend does, what its tooltip shows, how
 * large it is and where its parts stand.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour a reader meets: what is said, the legend, the tooltip, the size.
class ChartTest {
    /**
     * To a screen reader a chart is what it shows, then each place with the values its series have there, in the
     * places' order. A chart given no description is called a chart, with the names of its series.
     */
    @Test
    fun a_chart_says_what_it_shows_and_then_each_place_with_its_values() = runComposeUiTest {
        var description by mutableStateOf<String?>("Visits by month")
        setContent { TestTheme { Visits(description = description) } }
        assertEquals("Visits by month", saidOf(CHART_PLOT))
        assertEquals(
            listOf(
                "Jan: Desktop 100, Mobile 40",
                "Feb: Desktop 300, Mobile 80",
                "Mar: Desktop 200, Mobile 320",
                "Apr: Desktop 400, Mobile 60"
            ),
            (1..4).map { saidOf(chartPlace(it)) }
        )
        onNodeWithTag(chartPlace(5)).assertDoesNotExist()
        description = null
        waitForIdle()
        assertEquals("Chart: Desktop, Mobile", saidOf(CHART_PLOT))
    }

    /** A chart is called a chart in the theme's language, and writes its values in that language's digits. */
    @Test
    fun a_chart_speaks_the_theme_s_language() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.Turkish)
        val thousands = FOUR_MONTHS.map { it.copy(desktop = it.desktop?.times(TEN_THOUSAND)) }
        setContent { TestTheme(locale = locale) { Visits(series = visitSeries(thousands)) } }
        assertEquals("Grafik: Desktop, Mobile", saidOf(CHART_PLOT))
        assertEquals("Feb: Desktop 3.000.000, Mobile 80", saidOf(chartPlace(2)))
        locale = PantrixLocale.Arabic
        waitForIdle()
        assertEquals("مخطط: Desktop، Mobile", saidOf(CHART_PLOT))
        assertEquals("Feb: Desktop ٣٬٠٠٠٬٠٠٠، Mobile ٨٠", saidOf(chartPlace(2)))
    }

    /** With one series there is no other to tell it from: a place is its name and its value. */
    @Test
    fun a_chart_of_one_series_says_a_place_s_value_without_the_series_name() = runComposeUiTest {
        setContent { TestTheme { Visits(series = visitSeries().take(1)) } }
        assertEquals(listOf("Jan: 100", "Feb: 300"), (1..2).map { saidOf(chartPlace(it)) })
        assertEquals("Chart: Desktop", saidOf(CHART_PLOT))
    }

    /** A series says nothing at a place where it has no value, and a place where none has one is its name alone. */
    @Test
    fun a_place_says_the_values_that_are_there() = runComposeUiTest {
        val months = listOf(
            MonthOfVisits("Jan", desktop = 100, mobile = null),
            MonthOfVisits("Feb", desktop = null, mobile = null),
            MonthOfVisits("Mar", desktop = null, mobile = 7)
        )
        setContent { TestTheme { Visits(series = visitSeries(months)) } }
        assertEquals(listOf("Jan: 100", "Feb", "Mar: 7"), (1..3).map { saidOf(chartPlace(it)) })
    }

    /**
     * An axis says how its values and its places are written, and what it says is what a screen reader hears and
     * what the tooltip shows.
     */
    @Test
    fun an_axis_says_how_its_values_and_its_places_are_written() = runComposeUiTest {
        val state = ChartState().also { it.selection = ChartSelection("Feb") }
        setContent {
            TestTheme {
                Visits(
                    xAxis = ChartAxis(label = { "$it 2026" }),
                    yAxis = ChartAxis(format = { "${it.toInt()} visits" }),
                    state = state
                )
            }
        }
        assertEquals("Feb 2026: Desktop 300 visits, Mobile 80 visits", saidOf(chartPlace(2)))
        assertEquals(listOf("Feb 2026", "Desktop", "300 visits", "Mobile", "80 visits"), tooltipTexts())
    }

    /** Places are named by whatever is equal to itself, and a whole number is written in the theme's digits. */
    @Test
    fun a_place_that_is_a_number_is_written_in_the_theme_s_digits() = runComposeUiTest {
        val years = listOf(2024 to 5, 2025 to 9)
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) {
                PantrixChart(
                    series = listOf(LineSeries("sales", "Sales", years, x = { it.first }, y = { it.second })),
                    tagKey = "visits"
                )
            }
        }
        assertEquals(listOf("٢٠٢٤: ٥", "٢٠٢٥: ٩"), (1..2).map { saidOf(chartPlace(it)) })
    }

    /**
     * The places run from where lines start: from the left, and from the right in a language read from the right.
     * Each has a strip of the plot, side by side, and together they are the plot's width.
     */
    @Test
    fun the_places_run_from_where_lines_start() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)
        setContent { TestTheme(locale = locale) { Visits() } }
        val leftToRight = (1..4).map { boundsOf(chartPlace(it)) }
        leftToRight.zipWithNext().forEach { (one, next) ->
            assertTrue(one.right <= next.left + 1.dp, "$one then $next")
        }
        assertTrue(leftToRight.first().left < leftToRight.last().left)
        locale = PantrixLocale.Arabic
        waitForIdle()
        val rightToLeft = (1..4).map { boundsOf(chartPlace(it)) }
        rightToLeft.zipWithNext { one, next -> assertTrue(next.right <= one.left + 1.dp, "$one then $next") }
        // The values are written at the other side, and the plot has moved over by their width and the gap before
        // them: it keeps more room there than at its far end. Arabic's digits are narrower than these on Android.
        val chart = boundsOf(CHART)
        val far = chart.right - leftToRight.last().right
        assertTrue(chart.right - rightToLeft.first().right > far + 8.dp, "${rightToLeft.first()} in $chart")
        assertTrue(leftToRight.first().left - chart.left > far + 8.dp, "${leftToRight.first()} in $chart")
    }

    /** A chart of one series has no legend, since there is nothing to tell apart, unless it is asked for one. */
    @Test
    fun a_chart_has_a_legend_from_its_second_series_on() = runComposeUiTest {
        var count by mutableStateOf(2)
        var legend by mutableStateOf<ChartLegend?>(ChartLegend())
        setContent { TestTheme { Visits(series = visitSeries().take(count), legend = legend) } }
        onNodeWithTag(chartLegend("desktop")).assertExists()
        onNodeWithTag(chartLegend("mobile")).assertExists()
        count = 1
        waitForIdle()
        onNodeWithTag(chartLegend("desktop")).assertDoesNotExist()
        legend = ChartLegend(always = true)
        waitForIdle()
        onNodeWithTag(chartLegend("desktop")).assertExists()
        count = 2
        legend = null
        waitForIdle()
        onNodeWithTag(chartLegend("desktop")).assertDoesNotExist()
        onNodeWithTag(chartLegend("mobile")).assertDoesNotExist()
    }

    /**
     * A legend's entry is a switch for its series. Pressed, the series is out of the chart: its values are said no
     * more, the entry stays and says it is off, and the state names the series. Pressed again, it is back.
     */
    @Test
    fun a_legend_s_entry_takes_its_series_out_and_brings_it_back() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Visits(state = state) } }
        onNodeWithTag(chartLegend("desktop")).assertIsOn()
        onNodeWithTag(chartLegend("desktop")).performClick()
        waitForIdle()
        assertEquals(setOf("desktop"), state.hidden)
        onNodeWithTag(chartLegend("desktop")).assertIsOff()
        onNodeWithTag(chartLegend("mobile")).assertIsOn()
        assertEquals("Feb: 80", saidOf(chartPlace(2)))
        onNodeWithTag(chartLegend("mobile")).performClick()
        waitForIdle()
        assertEquals(setOf("desktop", "mobile"), state.hidden)
        assertEquals("Feb", saidOf(chartPlace(2)))
        onNodeWithTag(chartLegend("desktop")).performClick()
        waitForIdle()
        assertEquals(setOf("mobile"), state.hidden)
        assertEquals("Feb: 300", saidOf(chartPlace(2)))
    }

    /** A chart can start with a series out of sight, and a legend that is no switch leaves its series be. */
    @Test
    fun a_series_can_be_hidden_from_the_start_and_a_legend_need_not_switch() = runComposeUiTest {
        val state = ChartState(hidden = setOf("mobile"))
        setContent { TestTheme { Visits(legend = ChartLegend(toggles = false), state = state) } }
        assertEquals("Jan: 100", saidOf(chartPlace(1)))
        onNodeWithTag(chartLegend("mobile")).performClick()
        waitForIdle()
        assertEquals(setOf("mobile"), state.hidden)
        state.toggle("mobile")
        state.toggle("desktop")
        waitForIdle()
        assertEquals(setOf("desktop"), state.hidden)
        assertEquals("Jan: 40", saidOf(chartPlace(1)))
    }

    /**
     * The tooltip shows the place that is pointed at: its name, and a row for each series that has a value there
     * and is not out of sight. No place, no tooltip.
     */
    @Test
    fun the_tooltip_shows_the_values_at_the_place_that_is_pointed_at() = runComposeUiTest {
        val state = ChartState()
        setContent { TestTheme { Visits(state = state) } }
        onNodeWithTag(CHART_TOOLTIP).assertDoesNotExist()
        state.selection = ChartSelection("Mar")
        waitForIdle()
        assertEquals(listOf("Mar", "Desktop", "200", "Mobile", "320"), tooltipTexts())
        state.toggle("desktop")
        waitForIdle()
        assertEquals(listOf("Mar", "Mobile", "320"), tooltipTexts())
        state.selection = ChartSelection("No such month")
        waitForIdle()
        onNodeWithTag(CHART_TOOLTIP).assertDoesNotExist()
        state.selection = null
        waitForIdle()
        onNodeWithTag(CHART_TOOLTIP).assertDoesNotExist()
    }

    /**
     * A tooltip that tells the series apart shows the one that is pointed at. One that is of the place shows every
     * series there, whatever series the state names: a state can be shared with a chart that tells them apart.
     */
    @Test
    fun a_tooltip_is_of_the_place_or_of_one_series_there() = runComposeUiTest {
        var tooltip by mutableStateOf<ChartTooltip?>(ChartTooltip(shared = false))
        val state = ChartState().also { it.selection = ChartSelection("Feb", series = "mobile") }
        setContent { TestTheme { Visits(tooltip = tooltip, state = state) } }
        assertEquals(listOf("Feb", "Mobile", "80"), tooltipTexts())
        tooltip = ChartTooltip(shared = true)
        waitForIdle()
        assertEquals(listOf("Feb", "Desktop", "300", "Mobile", "80"), tooltipTexts())
        tooltip = null
        waitForIdle()
        onNodeWithTag(CHART_TOOLTIP).assertDoesNotExist()
        assertEquals(ChartSelection("Feb", series = "mobile"), state.selection)
    }

    /** The card's content can be the screen's own: it is given the values at the place, and the card stays. */
    @Test
    fun a_tooltip_can_show_what_the_screen_makes_of_the_values() = runComposeUiTest {
        val state = ChartState().also { it.selection = ChartSelection("Apr") }
        setContent {
            TestTheme {
                Visits(
                    tooltip = ChartTooltip(
                        content = { points ->
                            PantrixText("${points.first().label}: ${points.sumOf { it.value }.toInt()} in all")
                            PantrixText(points.joinToString { "${it.series}=${it.text}" })
                        }
                    ),
                    state = state
                )
            }
        }
        assertEquals(listOf("Apr: 460 in all", "desktop=400, mobile=60"), tooltipTexts())
    }

    /**
     * A value too long for the tooltip's card is cut, and the name of its series keeps its place in the row: with no
     * name beside them, several values say nothing.
     */
    @Test
    fun a_long_value_leaves_the_name_of_its_series_in_the_tooltip() = runComposeUiTest {
        val state = ChartState().also { it.selection = ChartSelection("Apr") }
        setContent {
            TestTheme {
                Box(Modifier.width(240.dp)) {
                    Visits(tooltip = ChartTooltip(format = { "${it.toInt()} $LONG_UNIT" }), state = state)
                }
            }
        }
        val inTheCard = hasAnyAncestor(hasTestTag(CHART_TOOLTIP))

        fun text(said: String) = onNode(inTheCard and hasText(said, substring = true), useUnmergedTree = true)
        val name = text("Desktop").textLayout()
        assertTrue(!name.isLineEllipsized(0) && name.size.width > 0, "the name is cut: ${name.size}")
        assertTrue(text("400 $LONG_UNIT").textLayout().isLineEllipsized(0), "the long value is not cut")
    }

    /**
     * The tooltip stands inside the chart, beside the place: after it where there is room, and before it at the
     * places near the chart's end. In a language read from the right it is the other way round.
     */
    @Test
    fun the_tooltip_stands_beside_the_place_and_inside_the_chart() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)
        val state = ChartState()
        setContent { TestTheme(locale = locale) { Visits(state = state) } }
        listOf(PantrixLocale.English, PantrixLocale.Arabic).forEach { next ->
            locale = next
            listOf("Jan" to 1, "Apr" to 4).forEach { (month, number) ->
                state.selection = ChartSelection(month)
                waitForIdle()
                val chart = boundsOf(CHART)
                val card = boundsOf(CHART_TOOLTIP)
                val strip = boundsOf(chartPlace(number))
                // The first place is at the plot's start and the last at its end: at the outer edge of its strip.
                val atTheLeft = (number == 1) == (next == PantrixLocale.English)
                val place = if (atTheLeft) strip.left else strip.right
                assertTrue(card.left >= chart.left && card.right <= chart.right, "$month, $next: $card in $chart")
                assertTrue(card.top >= chart.top && card.bottom <= chart.bottom, "$month, $next: $card in $chart")
                // The card is on the far side of the place from the chart's edge, where the room is.
                val after = atTheLeft
                if (after) {
                    assertTrue(card.left > place, "$month, $next: the card at ${card.left} is after $place")
                } else {
                    assertTrue(card.right < place, "$month, $next: the card ending ${card.right} is before $place")
                }
            }
        }
    }

    /**
     * A chart is as wide as it is given room. Given no height, its plot is as tall as its style says and a legend
     * under it adds its own; given one, that is the whole chart's.
     */
    @Test
    fun a_chart_is_as_tall_as_its_style_says_and_its_legend_adds_to_it() = runComposeUiTest {
        setContent {
            TestTheme {
                // Three charts are taller than the test's window: in a column that scrolls each has its height.
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Visits(series = visitSeries().take(1))
                    PantrixChart(series = visitSeries(), modifier = Modifier.width(CHART_WIDTH), tagKey = "two")
                    PantrixChart(
                        series = visitSeries(),
                        modifier = Modifier.width(CHART_WIDTH).height(180.dp),
                        tagKey = "set"
                    )
                    PantrixChart(
                        series = visitSeries(),
                        modifier = Modifier.width(CHART_WIDTH),
                        legend = ChartLegend(position = ChartLegendPosition.End),
                        tagKey = "side"
                    )
                }
            }
        }
        val tall = 220.dp
        val alone = boundsOf(CHART)
        assertEquals(CHART_WIDTH, alone.right - alone.left)
        assertEquals(tall, alone.bottom - alone.top, "the chart with no legend,")
        val withLegend = boundsOf("Chart_two")
        val plot = boundsOf("Chart_two.Plot")
        assertEquals(tall, plot.bottom - plot.top, "the plot of the chart with a legend,")
        // An entry of the legend is a switch, as tall as it looks: a finger is given more to hit around it,
        // which takes nothing of the chart's room.
        val entry = boundsOf("Chart_two.Legend_desktop").let { it.bottom - it.top }
        assertTrue(entry < PantrixPlatform().minTouchTarget, "an entry $entry")
        assertEquals(tall + 8.dp + entry, withLegend.bottom - withLegend.top, "with its legend,")
        val set = boundsOf("Chart_set")
        assertEquals(180.dp, set.bottom - set.top, "the chart that is told its height,")
        // A legend at the side takes of the chart's width, and nothing of its height.
        val side = boundsOf("Chart_side")
        assertEquals(tall, side.bottom - side.top, "the chart with its legend at the side,")
    }

    /** A style gives a chart its own height, and a chart with no bound on its width is 320dp wide. */
    @Test
    fun a_chart_takes_its_height_from_its_style_and_a_width_where_none_bounds_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    PantrixChart(
                        series = visitSeries().take(1),
                        style = ChartStyle(height = 150.dp),
                        tagKey = "visits"
                    )
                }
            }
        }
        val chart = boundsOf(CHART)
        assertEquals(150.dp, chart.bottom - chart.top)
        assertEquals(320.dp, chart.right - chart.left, "in a row that scrolls sideways a chart has a width of its own")
    }

    /**
     * The legend stands on the side it is given: above the plot or under it, as wide as the chart, or beside it,
     * where lines start or where they end, which changes sides in a language read from the right.
     */
    @Test
    fun the_legend_stands_on_the_side_it_is_given() = runComposeUiTest {
        var position by mutableStateOf(ChartLegendPosition.Top)
        var locale by mutableStateOf(PantrixLocale.English)
        setContent { TestTheme(locale = locale) { Visits(legend = ChartLegend(position = position)) } }

        fun entry() = boundsOf(chartLegend("desktop"))

        fun plot() = boundsOf(CHART_PLOT)
        assertTrue(entry().bottom <= plot().top, "above: ${entry()} over ${plot()}")
        position = ChartLegendPosition.Bottom
        waitForIdle()
        assertTrue(entry().top >= plot().bottom, "under: ${entry()} under ${plot()}")
        position = ChartLegendPosition.Start
        waitForIdle()
        assertTrue(entry().right <= plot().left, "where lines start: ${entry()} before ${plot()}")
        position = ChartLegendPosition.End
        waitForIdle()
        assertTrue(entry().left >= plot().right, "where lines end: ${entry()} after ${plot()}")
        locale = PantrixLocale.Arabic
        waitForIdle()
        assertTrue(entry().right <= plot().left, "where lines end, from the right: ${entry()} before ${plot()}")
        position = ChartLegendPosition.Start
        waitForIdle()
        assertTrue(entry().left >= plot().right, "where lines start, from the right: ${entry()} after ${plot()}")
    }

    /** Above and under the chart the entries stand at the start of its width, in its middle or at its end. */
    @Test
    fun the_legend_s_entries_stand_where_its_alignment_says() = runComposeUiTest {
        var alignment by mutableStateOf(ChartLegendAlignment.Start)
        setContent { TestTheme { Visits(legend = ChartLegend(alignment = alignment)) } }
        val chart = boundsOf(CHART)
        val atStart = boundsOf(chartLegend("desktop"))
        assertEquals(chart.left, atStart.left)
        alignment = ChartLegendAlignment.End
        waitForIdle()
        assertEquals(chart.right, boundsOf(chartLegend("mobile")).right)
        alignment = ChartLegendAlignment.Center
        waitForIdle()
        val before = boundsOf(chartLegend("desktop")).left - chart.left
        val after = chart.right - boundsOf(chartLegend("mobile")).right
        assertTrue(before > 40.dp && (before - after) in (-1).dp..1.dp, "$before before, $after after")
    }

    /** A chart of more than two hundred places gives a screen reader no stop for each: its description tells it. */
    @Test
    fun a_chart_of_very_many_places_has_no_stop_for_each() = runComposeUiTest {
        var count by mutableStateOf(MANY)
        setContent {
            TestTheme {
                val days = List(count) { it + 1 }
                PantrixChart(
                    series = listOf(LineSeries("days", "Days", days, x = { it }, y = { it % 7 })),
                    modifier = Modifier.width(CHART_WIDTH),
                    description = "Days",
                    tagKey = "visits"
                )
            }
        }
        onNodeWithTag(chartPlace(1)).assertExists()
        onNodeWithTag(chartPlace(MANY)).assertExists()
        count = MANY + 1
        waitForIdle()
        onNodeWithTag(chartPlace(1)).assertDoesNotExist()
        assertEquals("Days", saidOf(CHART_PLOT))
    }

    /**
     * A chart with no series, and one whose series have no rows, is an empty plot and breaks nothing: it says it has
     * no data, and is "Chart" to a screen reader with nothing after it to name.
     */
    @Test
    fun a_chart_with_nothing_to_draw_is_an_empty_plot() = runComposeUiTest {
        var series by mutableStateOf(visitSeries(emptyList()))
        setContent { TestTheme { Visits(series = series) } }
        onNodeWithTag(CHART_PLOT).assertExists()
        onNodeWithTag(chartPlace(1)).assertDoesNotExist()
        series = emptyList()
        waitForIdle()
        assertEquals("Chart. No data", saidOf(CHART_PLOT))
        onNodeWithTag(chartLegend("desktop")).assertDoesNotExist()
    }

    /**
     * The line chart and the area chart are the chart, written shorter: the same parts under the same tags, with a
     * series for each value read from the rows.
     */
    @Test
    fun the_line_chart_and_the_area_chart_are_charts_of_the_rows_values() = runComposeUiTest {
        val values = listOf(
            ChartValue<MonthOfVisits>("desktop", "Desktop") { it.desktop },
            ChartValue<MonthOfVisits>("mobile", "Mobile") { it.mobile }
        )
        var area by mutableStateOf(false)
        setContent {
            TestTheme {
                if (area) {
                    PantrixAreaChart(FOUR_MONTHS, { it.name }, values, description = "Areas", tagKey = "visits")
                } else {
                    PantrixLineChart(FOUR_MONTHS, { it.name }, values, description = "Lines", tagKey = "visits")
                }
            }
        }
        listOf("Lines", "Areas").forEach { said ->
            area = said == "Areas"
            waitForIdle()
            assertEquals(said, saidOf(CHART_PLOT))
            assertEquals("Mar: Desktop 200, Mobile 320", saidOf(chartPlace(3)))
            onNodeWithTag(chartLegend("mobile")).assertIsOn()
        }
    }

    /**
     * Beside the plot the legend is inside the chart, a gap from the plot, and takes no more than four tenths of
     * the chart's width however long a name is.
     */
    @Test
    fun a_legend_beside_the_plot_is_inside_the_chart_and_no_wider_than_its_share() = runComposeUiTest {
        var position by mutableStateOf(ChartLegendPosition.End)
        var name by mutableStateOf("Desktop")
        setContent {
            TestTheme {
                Visits(
                    series = listOf(
                        LineSeries("desktop", name, FOUR_MONTHS, x = { it.name }, y = { it.desktop }),
                        LineSeries("mobile", "Mobile", FOUR_MONTHS, x = { it.name }, y = { it.mobile })
                    ),
                    legend = ChartLegend(position = position)
                )
            }
        }
        val chart = boundsOf(CHART)

        fun entry() = boundsOf(chartLegend("desktop"))

        fun plot() = boundsOf(CHART_PLOT)
        assertEquals(chart.right, entry().right, "where lines end, the widest entry ends with the chart")
        assertEquals(8.dp, entry().left - plot().right, "a gap from the plot")
        position = ChartLegendPosition.Start
        waitForIdle()
        assertEquals(chart.left, entry().left, "where lines start, the entries start with the chart")
        assertEquals(8.dp, plot().left - entry().right, "a gap from the plot")
        name = "A series with a name that goes on for much longer than a legend has room for"
        waitForIdle()
        assertEquals(160.dp, entry().right - entry().left, "four tenths of the chart's 400dp, and no more")
        assertEquals(232.dp, plot().right - plot().left, "and the plot has the rest, less the gap")
    }

    /**
     * Beside the plot the legend stands at the chart's top, in its middle or at its foot, its entries half as far
     * apart as two entries of a row.
     */
    @Test
    fun a_legend_beside_the_plot_stands_where_its_alignment_says() = runComposeUiTest {
        var alignment by mutableStateOf(ChartLegendAlignment.Start)
        setContent {
            TestTheme {
                Visits(legend = ChartLegend(position = ChartLegendPosition.End, alignment = alignment))
            }
        }
        val chart = boundsOf(CHART)

        fun first() = boundsOf(chartLegend("desktop"))

        fun last() = boundsOf(chartLegend("mobile"))
        // An entry is as tall as it looks, and the first stands at the chart's very top.
        val hair = (-1).dp..1.dp
        assertTrue(first().top - chart.top in hair, "at the top: ${first()} in $chart")
        assertTrue(last().top - first().bottom - 8.dp in hair, "apart: ${first()}, ${last()}")
        alignment = ChartLegendAlignment.End
        waitForIdle()
        assertTrue(chart.bottom - last().bottom in hair, "at the foot: ${last()} in $chart")
        alignment = ChartLegendAlignment.Center
        waitForIdle()
        val over = first().top - chart.top
        val under = chart.bottom - last().bottom
        assertTrue(over > 20.dp && (over - under) in (-1).dp..1.dp, "$over over it, $under under it")
    }

    /** A legend under the plot that takes two lines has them half as far apart as two entries of a line. */
    @Test
    fun a_legend_of_two_lines_has_them_half_a_gap_apart() = runComposeUiTest {
        val many = (1..6).map { n -> LineSeries("s$n", "Series $n", FOUR_MONTHS, x = { it.name }, y = { n * 10 }) }
        setContent { TestTheme { Visits(series = many, width = 240.dp) } }
        val entries = (1..6).map { boundsOf(chartLegend("s$it")) }
        val first = entries.first()
        val under = entries.first { it.top > first.bottom }
        assertTrue(under.top - first.bottom - 8.dp in (-1).dp..1.dp, "$first, then $under")
    }

    /**
     * A finger is given the touch target to hit an entry of the legend with, though the entry is not as
     * tall: a touch a little over it or under it switches it, and between two entries the nearer one.
     */
    @Test
    fun a_finger_switches_an_entry_from_within_its_touch_target() = runComposeUiTest {
        val state = ChartState()
        setContent {
            TestTheme {
                Visits(legend = ChartLegend(position = ChartLegendPosition.End), state = state)
            }
        }
        val first = boundsOf(chartLegend("desktop"))
        val tall = first.bottom - first.top
        val room = PantrixPlatform().minTouchTarget
        assertTrue(tall < room - 8.dp, "an entry is less tall than a finger's room: $tall")
        val over = with(density) { -((room - tall) / 2 - 2.dp).toPx() }
        val entry = onNodeWithTag(chartLegend("desktop"), useUnmergedTree = true)
        entry.performTouchInput { click(Offset(centerX, over)) }
        waitForIdle()
        assertEquals(setOf("desktop"), state.hidden, "a touch over the first entry")
        // Under the first entry, a little nearer to it than to the second, is still the first.
        val gap = boundsOf(chartLegend("mobile")).top - first.bottom
        val under = with(density) { (tall + gap / 2 - 1.dp).toPx() }
        entry.performTouchInput { click(Offset(centerX, under)) }
        waitForIdle()
        assertEquals(emptySet(), state.hidden, "a touch between the two, nearer the first")
    }

    /**
     * A chart too narrow for its tooltip keeps it inside, whichever way lines run, and a chart too short for it
     * keeps it at its top.
     */
    @Test
    fun a_tooltip_with_no_room_beside_the_place_stays_inside_the_chart() = runComposeUiTest {
        var locale by mutableStateOf(PantrixLocale.English)
        var short by mutableStateOf(false)
        val state = ChartState().also { it.selection = ChartSelection("Feb") }
        setContent {
            TestTheme(locale = locale) {
                Visits(
                    modifier = if (short) Modifier.height(44.dp) else Modifier,
                    width = if (short) CHART_WIDTH else 96.dp,
                    xAxis = null,
                    yAxis = null,
                    legend = null,
                    state = state
                )
            }
        }
        listOf(PantrixLocale.English to false, PantrixLocale.Arabic to false, PantrixLocale.English to true).forEach {
            locale = it.first
            short = it.second
            waitForIdle()
            val chart = boundsOf(CHART)
            val card = boundsOf(CHART_TOOLTIP)
            assertTrue(card.left >= chart.left && card.right <= chart.right, "$it: $card in $chart")
            assertTrue(card.top >= chart.top && card.bottom <= chart.bottom, "$it: $card in $chart")
        }
    }

    /** The card is what it holds with the style's padding around it, and half of that between two things it holds. */
    @Test
    fun the_tooltip_s_card_is_what_it_holds_and_the_style_s_padding() = runComposeUiTest {
        val state = ChartState().also { it.selection = ChartSelection("Feb") }
        setContent {
            TestTheme {
                Visits(
                    tooltip = ChartTooltip(
                        content = {
                            Box(Modifier.size(width = 60.dp, height = 30.dp))
                            Box(Modifier.size(width = 40.dp, height = 20.dp))
                        }
                    ),
                    state = state,
                    style = ChartStyle(tooltipHorizontalPadding = 14.dp, tooltipVerticalPadding = 6.dp)
                )
            }
        }
        val card = boundsOf(CHART_TOOLTIP)
        assertEquals(60.dp + 14.dp * 2, card.right - card.left)
        assertEquals(30.dp + 20.dp + 3.dp + 6.dp * 2, card.bottom - card.top)
    }

    /** A place's strip is a part of the plot: inside it, and most of its height, wherever the legend stands. */
    @Test
    fun a_place_s_strip_is_inside_the_plot() = runComposeUiTest {
        var position by mutableStateOf(ChartLegendPosition.Top)
        setContent { TestTheme { Visits(legend = ChartLegend(position = position)) } }
        listOf(ChartLegendPosition.Top, ChartLegendPosition.Start).forEach { next ->
            position = next
            waitForIdle()
            val plot = boundsOf(CHART_PLOT)
            (1..4).forEach { number ->
                val strip = boundsOf(chartPlace(number))
                assertTrue(strip.left >= plot.left && strip.right <= plot.right, "$next, $number: $strip in $plot")
                assertTrue(strip.top >= plot.top && strip.bottom <= plot.bottom, "$next, $number: $strip in $plot")
                assertTrue(strip.bottom - strip.top > (plot.bottom - plot.top) * 0.75f, "$next, $number: $strip")
            }
        }
    }

    /** To a screen reader the plot is a picture, and the chart one group, read through before what comes after it. */
    @Test
    fun the_plot_is_a_picture_and_the_chart_a_group() = runComposeUiTest {
        setContent { TestTheme { Visits() } }
        val plot = onNodeWithTag(CHART_PLOT, useUnmergedTree = true).fetchSemanticsNode().config
        assertEquals(Role.Image, plot[SemanticsProperties.Role])
        val chart = onNodeWithTag(CHART, useUnmergedTree = true).fetchSemanticsNode().config
        assertEquals(true, chart[SemanticsProperties.IsTraversalGroup])
    }

    /** The line chart and the area chart hand on what a line does at a row that has no value. */
    @Test
    fun the_line_chart_and_the_area_chart_hand_on_what_a_missing_value_is() = runComposeUiTest {
        val rows = listOf(
            MonthOfVisits("Jan", desktop = 100, mobile = null),
            MonthOfVisits("Feb", desktop = null, mobile = null),
            MonthOfVisits("Mar", desktop = 300, mobile = null)
        )
        val values = listOf(ChartValue<MonthOfVisits>("desktop", "Desktop") { it.desktop })
        var area by mutableStateOf(false)
        var missing by mutableStateOf(ChartMissing.Gap)
        setContent {
            TestTheme {
                if (area) {
                    PantrixAreaChart(rows, { it.name }, values, missing = missing, tagKey = "visits")
                } else {
                    PantrixLineChart(rows, { it.name }, values, missing = missing, tagKey = "visits")
                }
            }
        }
        listOf(false, true).forEach { next ->
            area = next
            missing = ChartMissing.Gap
            waitForIdle()
            assertEquals("Feb", saidOf(chartPlace(2)), "a gap, in the area chart: $next")
            missing = ChartMissing.Zero
            waitForIdle()
            assertEquals("Feb: 0", saidOf(chartPlace(2)), "nought, in the area chart: $next")
        }
    }

    /**
     * A tooltip has no more room than the plot: where its rows do not all fit, it shows the first of them that do and
     * says under them how many it leaves out. The strip of the place still says every value.
     */
    @Test
    fun a_tooltip_with_no_room_for_every_row_says_how_many_it_leaves_out() = runComposeUiTest {
        val many = (1..12).map { n -> LineSeries("s$n", "S$n", FOUR_MONTHS, x = { it.name }, y = { n * 10 }) }
        val state = ChartState().also { it.selection = ChartSelection("Feb") }
        setContent {
            TestTheme { Visits(series = many, modifier = Modifier.height(160.dp), legend = null, state = state) }
        }
        val texts = tooltipTexts()
        val rows = (texts.size - 2) / 2
        assertTrue(rows in 1..11, "$texts")
        assertEquals(listOf("Feb") + (1..rows).flatMap { listOf("S$it", "${it * 10}") }, texts.dropLast(1))
        assertEquals("+${12 - rows} more", texts.last())
        val card = boundsOf(CHART_TOOLTIP)
        val plot = boundsOf(CHART_PLOT)
        assertTrue(card.top >= plot.top && card.bottom <= plot.bottom, "card $card, plot $plot")
        assertEquals(12, saidOf(chartPlace(2)).split(", ").size)
        // As many rows as there is room for: the last line inside the card, and no room under it for one more row.
        val last = tooltipLine("+${12 - rows} more")
        assertTrue(last.bottom <= card.bottom, "the last line $last in the card $card")
        val pitch = tooltipLine("S2").top - tooltipLine("S1").top
        assertTrue(card.bottom - card.top + pitch > plot.bottom - plot.top, "room for one more: $card, $plot")
    }

    /**
     * The card's lines stand under one another, half its padding apart, the values in a column at its end; the
     * heading and the values are written in the tooltip's text colour, the names in its label colour.
     */
    @Test
    fun the_tooltip_s_lines_stand_in_a_column() = runComposeUiTest {
        val state = ChartState().also { it.selection = ChartSelection("Feb") }
        setContent {
            TestTheme {
                Visits(
                    state = state,
                    style = ChartStyle(tooltipVerticalPadding = 12.dp),
                    colors = ChartColors(tooltipText = OWN_PINK, tooltipLabel = OWN_TEAL)
                )
            }
        }
        val heading = tooltipLine("Feb")
        val desktop = tooltipLine("Desktop")
        val mobile = tooltipLine("Mobile")
        val hair = (-1).dp..1.dp
        assertTrue(desktop.top - heading.bottom - 6.dp in hair, "under the heading: $heading, $desktop")
        assertTrue(mobile.top - desktop.bottom - 6.dp in hair, "under each other: $desktop, $mobile")
        assertTrue(tooltipLine("300").right - tooltipLine("80").right in hair, "the values in a column")
        assertTrue(tooltipLine("80").left > mobile.right, "at the end, after the name")
        listOf("Feb" to OWN_PINK, "300" to OWN_PINK, "Desktop" to OWN_TEAL).forEach { (text, color) ->
            assertTrue(tooltipNode(text).captureToImage().toPixelMap().shows(color), "$text in its colour")
        }
    }

    /** The node of the line of the tests' chart's tooltip that writes [text]. */
    private fun ComposeUiTest.tooltipNode(text: String): SemanticsNodeInteraction =
        onNode(hasAnyAncestor(hasTestTag(CHART_TOOLTIP)) and hasText(text), useUnmergedTree = true)

    /** Where the line of the tests' chart's tooltip that writes [text] is. */
    private fun ComposeUiTest.tooltipLine(text: String): DpRect = tooltipNode(text).getUnclippedBoundsInRoot()

    /** A tooltip whose rows all fit says nothing of a rest. */
    @Test
    fun a_tooltip_with_room_for_every_row_shows_them_all() = runComposeUiTest {
        val few = (1..3).map { n -> LineSeries("s$n", "S$n", FOUR_MONTHS, x = { it.name }, y = { n * 10 }) }
        val state = ChartState().also { it.selection = ChartSelection("Feb") }
        setContent {
            TestTheme { Visits(series = few, modifier = Modifier.height(160.dp), legend = null, state = state) }
        }
        assertEquals(listOf("Feb", "S1", "10", "S2", "20", "S3", "30"), tooltipTexts())
    }

    private companion object {
        const val TEN_THOUSAND = 10_000

        /** As many places as a chart gives a screen reader a stop for. */
        const val MANY = 200

        /** A unit long enough to take a card's whole row by itself. */
        const val LONG_UNIT = "visits counted from the first of the month to its last day"
    }
}
