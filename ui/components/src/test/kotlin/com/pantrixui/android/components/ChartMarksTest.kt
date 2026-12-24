package com.pantrixui.android.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.BarSeries
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartMark
import com.pantrixui.android.components.chart.cartesian.ChartMarkLabelPosition
import com.pantrixui.android.components.chart.cartesian.ChartReading
import com.pantrixui.android.components.chart.cartesian.ChartReferenceBand
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.ChartSeries
import com.pantrixui.android.components.chart.cartesian.ChartYAxis
import com.pantrixui.android.components.chart.cartesian.Extent
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.ValueScale
import com.pantrixui.android.components.chart.cartesian.cartesianModel
import com.pantrixui.android.components.chart.cartesian.valueScale
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartDataLabelPosition
import com.pantrixui.android.components.chart.common.ChartDataLabelPriority
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * A chart with a second axis of values and with marks, as it is laid out, pointed at and said: each value written
 * as its own axis writes it, the room the second axis takes, the marks a screen reader is told, and a pointer and
 * the arrows that go by where a value is drawn and not by how large it is.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartMarksTest {
    /** The desktop's visits as bars on the first axis, and the phone's share of four hundred on the second. */
    private fun visitsAndShare(): List<ChartSeries> = listOf(
        BarSeries("desktop", "Desktop", FOUR_MONTHS, x = { it.name }, y = { it.desktop }),
        LineSeries(
            key = "share",
            name = "Share",
            data = FOUR_MONTHS,
            x = { it.name },
            y = { (it.mobile ?: 0) / 400.0 },
            axis = ChartYAxis.Second
        )
    )

    private val visits: (Double) -> String = { "${it.roundToInt()}v" }
    private val percent: (Double) -> String = { "${(it * 100).roundToInt()}%" }

    /**
     * Each value is written as the axis it is read by writes it, in the tooltip and to a screen reader; a tooltip
     * that says how its values are written says it for both, and a second axis that is not drawn says nothing.
     */
    @Test
    fun each_value_is_written_as_its_own_axis_writes_it() = runComposeUiTest {
        var second by mutableStateOf<ChartAxis?>(ChartAxis(format = percent))
        var tooltip by mutableStateOf(ChartTooltip())
        val state = ChartState().also { it.selection = ChartSelection("Feb") }
        setContent {
            TestTheme {
                Visits(
                    series = visitsAndShare(),
                    yAxis = ChartAxis(format = visits),
                    secondYAxis = second,
                    tooltip = tooltip,
                    state = state
                )
            }
        }
        assertEquals("Feb: Desktop 300v, Share 20%", saidOf(chartPlace(2)))
        assertEquals(listOf("Feb", "Desktop", "300v", "Share", "20%"), tooltipTexts())
        second = null
        waitForIdle()
        assertEquals("Feb: Desktop 300v, Share 0.2", saidOf(chartPlace(2)))
        second = ChartAxis(format = percent)
        tooltip = ChartTooltip(format = { if (it < 1.0) "a share" else "a count" })
        waitForIdle()
        assertEquals(listOf("Feb", "Desktop", "a count", "Share", "a share"), tooltipTexts())
        assertEquals("Feb: Desktop a count, Share a share", saidOf(chartPlace(2)))
    }

    /**
     * A chart's marks that have labels are said after its description, each with the value or the place it stands
     * at, written as the chart writes them: a mark with no label says nothing, and a place the chart does not have
     * is not named.
     */
    @Test
    fun a_chart_says_its_marks_after_its_description() = runComposeUiTest {
        var marks by mutableStateOf(emptyList<ChartMark>())
        setContent {
            TestTheme {
                Visits(
                    series = visitsAndShare(),
                    xAxis = ChartAxis(label = { "in $it" }),
                    yAxis = ChartAxis(format = visits),
                    secondYAxis = ChartAxis(format = percent),
                    marks = marks,
                    description = "Visits"
                )
            }
        }
        assertEquals("Visits", saidOf(CHART_PLOT))
        marks = listOf(
            ChartReferenceLine(y = 250, label = "Target"),
            ChartReferenceLine(x = "Mar", label = "Launch"),
            ChartReferenceLine(y = 50),
            ChartReferenceBand(y1 = 100, y2 = 200, label = "Usual"),
            ChartReferenceBand(x1 = "Feb", x2 = "Apr", label = "Sale"),
            ChartReferenceBand(y1 = 300, label = "High"),
            ChartReferenceBand(x2 = "Feb", label = "Early"),
            ChartReferenceLine(x = "Never", label = "Gone"),
            ChartReferenceLine(y = 0.5, label = "Half", axis = ChartYAxis.Second)
        )
        waitForIdle()
        assertEquals(
            "Visits. Target: 250v. Launch: in Mar. Usual: 100v – 200v. Sale: in Feb – in Apr. High: 300v. " +
                "Early: in Feb. Gone. Half: 50%",
            saidOf(CHART_PLOT)
        )
    }

    /**
     * The second axis takes room at the chart's far side where it is drawn: where a series is read by it and the
     * chart is not told to leave it out. Its title takes more, and from the right it is the left side's room.
     */
    @Test
    fun the_second_axis_takes_room_where_it_is_drawn() = runComposeUiTest {
        var series by mutableStateOf(visitBars())
        var second by mutableStateOf<ChartAxis?>(ChartAxis())
        setContent { TestTheme { Visits(series = series, secondYAxis = second) } }

        fun end(): Dp = boundsOf(chartPlace(4)).right
        val alone = end()
        // An axis that nothing is read by is not there, whatever it would write.
        second = ChartAxis(title = "Share")
        waitForIdle()
        assertEquals(alone, end())
        series = visitsAndShare()
        second = ChartAxis()
        waitForIdle()
        val written = end()
        assertTrue(written < alone - 8.dp, "its values have their room: $written, without them $alone")
        second = ChartAxis(title = "Share")
        waitForIdle()
        assertTrue(end() < written - 8.dp, "and its title more: ${end()}, without it $written")
        second = null
        waitForIdle()
        assertEquals(alone, end(), "an axis that is not drawn takes none")
        second = ChartAxis(labels = false)
        waitForIdle()
        assertEquals(alone, end(), "nor one that writes nothing")
    }

    /**
     * A mark at a value of the second axis is enough for the chart to have that axis, with no series read by it;
     * a mark at a place stands at no value, and brings no axis whatever it names.
     */
    @Test
    fun a_mark_at_a_value_of_the_second_axis_brings_the_axis() = runComposeUiTest {
        var marks by mutableStateOf(emptyList<ChartMark>())
        setContent { TestTheme { Visits(series = visitBars(), marks = marks) } }

        fun end(): Dp = boundsOf(chartPlace(4)).right
        val alone = end()
        marks = listOf(ChartReferenceLine(x = "Feb", axis = ChartYAxis.Second))
        waitForIdle()
        assertEquals(alone, end(), "a mark at a place")
        marks = listOf(ChartReferenceLine(y = 0.5, axis = ChartYAxis.Second))
        waitForIdle()
        assertTrue(end() < alone - 8.dp, "a mark at a value: ${end()}, without it $alone")
        marks = listOf(ChartReferenceLine(y = 250))
        waitForIdle()
        assertEquals(alone, end(), "a mark at a value of the first axis")
    }

    /**
     * A chart whose series write their values at their marks keeps a line of room over its plot for them, and keeps
     * it while the series that writes them is out of sight: the plot does not move as the legend is pressed.
     */
    @Test
    fun the_room_over_the_plot_stays_while_a_labelled_series_is_out_of_sight() = runComposeUiTest {
        var labels by mutableStateOf<ChartDataLabels?>(null)
        val state = ChartState()
        setContent {
            TestTheme {
                val months = FOUR_MONTHS
                val labelled = BarSeries("desktop", "Desktop", months, { it.name }, { it.desktop }, labels = labels)
                Visits(series = listOf(labelled, visitBars()[1]), state = state)
            }
        }

        fun top(): Dp = boundsOf(chartPlace(1)).top
        val bare = top()
        labels = ChartDataLabels()
        waitForIdle()
        val roomy = top()
        assertTrue(roomy > bare + 8.dp, "a line of writing over the plot: $roomy, without labels $bare")
        state.toggle("desktop")
        waitForIdle()
        assertEquals(roomy, top(), "with the labelled series out of sight")
    }

    /**
     * Where the tooltip tells the series apart, a pointer points at the value that is drawn nearest it, and the
     * arrows up and down go by where the values are drawn: each by its own axis, not by how large it is.
     */
    @Test
    fun a_pointer_and_the_arrows_go_by_where_a_value_is_drawn() = runComposeUiTest {
        val state = ChartState()
        setKeyboardContent {
            TestTheme {
                Visits(
                    series = listOf(visitSeries()[0], visitsAndShare()[1]),
                    yAxis = ChartAxis(min = 0.0, max = 400.0),
                    secondYAxis = ChartAxis(min = 0.0, max = 1.0),
                    tooltip = ChartTooltip(shared = false),
                    state = state
                )
            }
        }

        fun pointedWith(at: Offset): ChartSelection? {
            onNodeWithTag(CHART_PLOT).performMouseInput { moveTo(at) }
            waitForIdle()
            return state.selection
        }
        // In March the desktop's 200 is halfway up its axis, and the share, 0.8 of one, four fifths up its own.
        assertEquals(ChartSelection("Mar", series = "share"), pointedWith(overPlace(3, down = 0.2f)))
        assertEquals(ChartSelection("Mar", series = "desktop"), pointedWith(overPlace(3, down = 0.5f)))
        onNodeWithTag(CHART_PLOT).requestFocus()
        press(Key.DirectionUp)
        assertEquals(ChartSelection("Mar", series = "share"), state.selection)
        press(Key.DirectionUp)
        assertEquals(ChartSelection("Mar", series = "share"), state.selection)
        press(Key.DirectionDown)
        assertEquals(ChartSelection("Mar", series = "desktop"), state.selection)
        // In February it is the other way about: 300 is three quarters up, and 0.2 a fifth.
        press(Key.DirectionLeft)
        assertEquals(ChartSelection("Feb", series = "desktop"), state.selection)
        press(Key.DirectionDown)
        assertEquals(ChartSelection("Feb", series = "share"), state.selection)
    }

    /**
     * A value at its mark is written as its series' labels say, or else as the axis it is read by writes its
     * values, or else in the theme's language, short from ten thousand on. The tooltip's way is the tooltip's.
     */
    @Test
    fun a_value_at_its_mark_is_written_as_its_labels_or_its_axis_say() {
        val model = cartesianModel(visitsAndShare())
        val english = PantrixStrings.English
        val plain = ChartReading(model, null, null, null, null, english)
        assertEquals("1,234.5", plain.label(1234.5, ChartYAxis.First, null))
        assertEquals("9,999", plain.label(9999.0, ChartYAxis.Second, null))
        assertEquals(english.compact(10_000), plain.label(10_000.0, ChartYAxis.First, null))
        assertEquals(english.compact(-2_500_000), plain.label(-2_500_000.0, ChartYAxis.First, null))
        val tooltip: (Double) -> String = { "tip" }
        val first = ChartAxis(format = visits)
        val second = ChartAxis(format = percent)
        val formatted = ChartReading(model, null, first, second, tooltip, english)
        assertEquals("12v", formatted.label(12.0, ChartYAxis.First, null))
        assertEquals("50%", formatted.label(0.5, ChartYAxis.Second, null))
        assertEquals("own", formatted.label(0.5, ChartYAxis.Second, own = { "own" }))
        // In the tooltip and to a screen reader the tooltip's way comes first, and beside an axis the axis' own.
        assertEquals("tip", formatted.value(12.0, ChartYAxis.Second))
        assertEquals("25%", formatted.mark(plainScale(), 0.25, ChartYAxis.Second))
        assertEquals("25v", formatted.mark(plainScale(), 25.0))
        val untold = ChartReading(model, null, first, second, null, english)
        assertEquals(listOf("12v", "50%"), listOf(untold.value(12.0), untold.value(0.5, ChartYAxis.Second)))
    }

    /**
     * A mark is what it was built from: two built alike are one mark, a whole number and the same number with a
     * fraction of nought are one value, and a line and a band are told what they are when they are written out.
     */
    @Test
    fun a_mark_is_what_it_was_built_from() {
        assertEquals(ChartReferenceLine(y = 500, label = "Target"), ChartReferenceLine(y = 500.0, label = "Target"))
        assertEquals(ChartReferenceLine(y = 500).hashCode(), ChartReferenceLine(y = 500.0).hashCode())
        val line = ChartReferenceLine(y = 500, label = "Target")
        val others = listOf(
            ChartReferenceLine(y = 501, label = "Target"),
            ChartReferenceLine(x = 500, label = "Target"),
            ChartReferenceLine(y = 500, label = "Aim"),
            ChartReferenceLine(y = 500, label = "Target", color = Color.Red),
            ChartReferenceLine(y = 500, label = "Target", dash = ChartDash.Solid),
            ChartReferenceLine(y = 500, label = "Target", axis = ChartYAxis.Second),
            ChartReferenceLine(y = 500, label = "Target", labelPosition = ChartMarkLabelPosition.Start),
            ChartReferenceLine(y = 500, label = "Target", inFront = false)
        )
        others.forEach { other -> assertNotEquals(line, other) }
        assertEquals(ChartDash.Dashed to Color.Unspecified, line.dash to line.color)
        assertEquals(ChartMarkLabelPosition.End to true, line.labelPosition to line.inFront)
        assertEquals("ChartReferenceLine(y=500, x=null, label=Target)", line.toString())
        assertEquals(ChartReferenceBand(y1 = 1, y2 = 2), ChartReferenceBand(y1 = 1.0, y2 = 2.0))
        val places = ChartReferenceBand(x1 = "a", x2 = "b")
        assertEquals(places.hashCode(), ChartReferenceBand(x1 = "a", x2 = "b").hashCode())
        val band = ChartReferenceBand(y1 = 1, y2 = 2, label = "Usual")
        val otherBands = listOf(
            ChartReferenceBand(y1 = 2, y2 = 1, label = "Usual"),
            ChartReferenceBand(y1 = 1, label = "Usual"),
            ChartReferenceBand(x1 = 1, x2 = 2, label = "Usual"),
            ChartReferenceBand(y1 = 1, y2 = 2),
            ChartReferenceBand(y1 = 1, y2 = 2, label = "Usual", color = Color.Red),
            ChartReferenceBand(y1 = 1, y2 = 2, label = "Usual", axis = ChartYAxis.Second),
            ChartReferenceBand(y1 = 1, y2 = 2, label = "Usual", labelPosition = ChartMarkLabelPosition.End),
            ChartReferenceBand(y1 = 1, y2 = 2, label = "Usual", inFront = true)
        )
        otherBands.forEach { other -> assertNotEquals(band, other) }
        assertEquals(ChartMarkLabelPosition.Start to false, band.labelPosition to band.inFront)
        assertEquals("ChartReferenceBand(y1=1, y2=2, x1=null, x2=null, label=Usual)", band.toString())
        assertNotEquals<ChartMark>(ChartReferenceLine(y = 1), ChartReferenceBand(y1 = 1))
        // What a mark's axis takes in: the values it stands at, and none for a mark at a place.
        assertEquals(listOf(listOf(500.0), emptyList()), listOf(line, ChartReferenceLine(x = "Mar")).map { it.levels })
        val bands = listOf(band, ChartReferenceBand(y2 = 7), places)
        assertEquals(listOf(listOf(1.0, 2.0), listOf(7.0), emptyList()), bands.map { it.levels })
    }

    /** A mark stands at a value or at a place, one of the two, and a value is a number that has an end. */
    @Test
    fun a_mark_that_stands_nowhere_or_in_two_places_is_refused() {
        assertFailsWith<IllegalArgumentException> { ChartReferenceLine() }
        assertFailsWith<IllegalArgumentException> { ChartReferenceLine(y = 1, x = "Mar") }
        assertFailsWith<IllegalArgumentException> { ChartReferenceLine(y = Double.NaN) }
        assertFailsWith<IllegalArgumentException> { ChartReferenceLine(y = Double.POSITIVE_INFINITY) }
        assertFailsWith<IllegalArgumentException> { ChartReferenceBand() }
        assertFailsWith<IllegalArgumentException> { ChartReferenceBand(y1 = 1, x1 = "Mar") }
        assertFailsWith<IllegalArgumentException> { ChartReferenceBand(y2 = 1, x2 = "Mar") }
        assertFailsWith<IllegalArgumentException> { ChartReferenceBand(y1 = 1, y2 = Double.NaN) }
        assertFailsWith<IllegalArgumentException> { ChartReferenceBand(y1 = Double.NEGATIVE_INFINITY) }
    }

    /** The labels of a series are how they write a value: two that write it the same way are the same. */
    @Test
    fun a_series_labels_are_how_they_write_a_value() {
        assertEquals(ChartDataLabels(), ChartDataLabels())
        assertEquals(ChartDataLabels(visits), ChartDataLabels(visits))
        assertEquals(ChartDataLabels(visits).hashCode(), ChartDataLabels(visits).hashCode())
        assertNotEquals(ChartDataLabels(visits), ChartDataLabels(percent))
        assertNotEquals(ChartDataLabels(), ChartDataLabels(visits))
        assertNotEquals<Any>(ChartDataLabels(), "labels")
        assertNotEquals(ChartDataLabels(), ChartDataLabels(position = ChartDataLabelPosition.Center))
        assertNotEquals(ChartDataLabels(), ChartDataLabels(total = true))
        assertNotEquals(ChartDataLabels(), ChartDataLabels(priority = ChartDataLabelPriority.Largest))
        assertEquals(
            ChartDataLabels(position = ChartDataLabelPosition.Center, total = true).hashCode(),
            ChartDataLabels(position = ChartDataLabelPosition.Center, total = true).hashCode()
        )
        assertEquals(
            "ChartDataLabels(own=false, position=Auto, total=false, priority=InOrder)",
            ChartDataLabels().toString()
        )
        assertEquals(
            "ChartDataLabels(own=true, position=InsideEnd, total=true, priority=Latest)",
            ChartDataLabels(visits, ChartDataLabelPosition.InsideEnd, true, ChartDataLabelPriority.Latest).toString()
        )
        val rows = listOf("a" to 1)
        val x: (Pair<String, Int>) -> Any = { it.first }
        val y: (Pair<String, Int>) -> Number? = { it.second }
        assertNotEquals(BarSeries("k", "K", rows, x, y), BarSeries("k", "K", rows, x, y, labels = ChartDataLabels()))
        assertNotEquals(LineSeries("k", "K", rows, x, y), LineSeries("k", "K", rows, x, y, labels = ChartDataLabels()))
        assertEquals(
            LineSeries("k", "K", rows, x, y, labels = ChartDataLabels(visits)),
            LineSeries("k", "K", rows, x, y, labels = ChartDataLabels(visits))
        )
    }

    private fun plainScale(): ValueScale = valueScale(Extent(0.0, 100.0), null, about = 4, fromNought = false)

    private fun ComposeUiTest.press(key: Key) {
        onNodeWithTag(CHART_PLOT).performKeyInput { pressKey(key) }
        waitForIdle()
    }
}
