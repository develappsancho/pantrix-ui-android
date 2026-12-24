package com.pantrixui.android.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartPlaceLabel
import com.pantrixui.android.components.chart.cartesian.Extent
import com.pantrixui.android.components.chart.cartesian.PlotGeometry
import com.pantrixui.android.components.chart.cartesian.PlotMetrics
import com.pantrixui.android.components.chart.cartesian.PlotWords
import com.pantrixui.android.components.chart.cartesian.asName
import com.pantrixui.android.components.chart.cartesian.nameOnOneLine
import com.pantrixui.android.components.chart.cartesian.plotGeometry
import com.pantrixui.android.components.chart.cartesian.said
import com.pantrixui.android.components.chart.cartesian.shortenedName
import com.pantrixui.android.components.chart.cartesian.styledName
import com.pantrixui.android.components.chart.cartesian.valueScale
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.rememberChartWriting
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.export.ChartExportFormat
import com.pantrixui.android.foundation.l10n.PantrixStrings
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A place's label that is more than its words: a colour and a weight of its own, and a second line under it, which
 * the axis lays out as one place, turns onto one line, and writes in its own colour on the screen and in a picture.
 */
@RunWith(RobolectricTestRunner::class)
@OptIn(ExperimentalTestApi::class)
class ChartPlaceLabelTest {
    /**
     * A label is written into a place's name and read back whole: its words, its second line, its colour and its
     * weight. What a caller writes cannot be taken for the name's own marks or for a line break.
     */
    @Test
    fun a_label_is_written_into_a_name_and_read_back() {
        val name = assertNotNull(styledName(ChartPlaceLabel("12", "TUE", WEEKEND, FontWeight.Bold).asName()))
        assertEquals(listOf("12", "TUE"), name.lines)
        assertEquals(WEEKEND, name.ink)
        assertEquals(FontWeight.Bold, name.weight)
        val plain = assertNotNull(styledName(ChartPlaceLabel("12").asName()))
        assertEquals(listOf("12"), plain.lines)
        assertEquals(Color.Unspecified, plain.ink)
        assertNull(plain.weight)
        val odd = assertNotNull(styledName(ChartPlaceLabel("a\nb\uE001c", "d\ne").asName()))
        assertEquals(listOf("a bc", "d e"), odd.lines)
        assertNull(styledName("12"), "a name of words alone")
        assertNull(styledName("\uE000 12"), "a name that only begins as one")
    }

    /** A screen reader and a tooltip say both lines once, and nothing of the colour. */
    @Test
    fun a_label_is_said_as_both_its_lines() {
        assertEquals("12, TUE", ChartPlaceLabel("12", "TUE", WEEKEND).said(PantrixStrings.English))
        assertEquals("12", ChartPlaceLabel("12").said(PantrixStrings.English))
    }

    /** Turned, or beside a turned plot, a name of two lines is written on one; cut short, it keeps its colour. */
    @Test
    fun a_name_of_two_lines_goes_onto_one_and_is_cut_short_in_its_colour() {
        val name = ChartPlaceLabel("12", "Tuesday", WEEKEND).asName()
        val one = assertNotNull(styledName(nameOnOneLine(name)))
        assertEquals(listOf("12 Tuesday"), one.lines)
        assertEquals(WEEKEND, one.ink)
        assertEquals("Words", nameOnOneLine("Words"))
        val wide = { text: String -> ((styledName(text)?.body ?: text).length * LETTER).toFloat() }
        val cut = assertNotNull(styledName(assertNotNull(shortenedName(nameOnOneLine(name), 6f * LETTER, wide))))
        assertEquals(listOf("12 Tu…"), cut.lines)
        assertEquals(WEEKEND, cut.ink)
        assertEquals("Wor…", shortenedName("Words", 4f * LETTER, wide))
    }

    /**
     * Names of two lines make the room under the plot a line taller, and each is kept whole: its two lines stand
     * together under its place.
     */
    @Test
    fun names_of_two_lines_take_a_line_more_under_the_plot() {
        val one = laidOut(DAYS.map { it.first })
        val two = laidOut(DAYS.map { (day, weekday) -> ChartPlaceLabel(day, weekday).asName() })
        assertEquals(one.plot.bottom - LINE, two.plot.bottom)
        assertEquals(DAYS.size, two.placeLabels.size)
        assertTrue(two.placeLabels.all { assertNotNull(styledName(it.text)).lines.size == 2 })
        assertEquals(two.plot.bottom + GAP, two.placeLabels.first().y)
    }

    /**
     * A name of two lines is as wide as the wider of them: where that has no room between two places, the names are
     * turned, as names that wide on one line would be, though their first lines alone would have room flat.
     */
    @Test
    fun the_wider_line_says_whether_the_names_have_room() {
        val numbers = (1..12).map { it.toString() }
        assertTrue(laidOut(numbers, size = IntSize(600, 240)).placeLabels.all { it.turn == 0f }, "the numbers fit")
        val laid = laidOut(numbers.map { ChartPlaceLabel(it, "Thursday").asName() }, size = IntSize(600, 240))
        val alike = laidOut(numbers.map { "Thursday" }, size = IntSize(600, 240))
        assertTrue(alike.placeLabels.all { it.turn != 0f }, "names as wide on one line are turned")
        assertTrue(laid.placeLabels.all { it.turn != 0f }, "and so are names of two lines")
        assertEquals(alike.placeLabels.size, laid.placeLabels.size)
    }

    /** Turned, a name of two lines is written on one, in its colour, and reaches as far down as that line does. */
    @Test
    fun turned_names_are_written_on_one_line() {
        val names = (1..12).map { ChartPlaceLabel("Day $it", "Wednesday", WEEKEND).asName() }
        val laid = laidOut(names, size = IntSize(240, 240))
        assertTrue(laid.placeLabels.isNotEmpty() && laid.placeLabels.all { it.turn != 0f }, "turned")
        laid.placeLabels.forEach { words ->
            val name = assertNotNull(styledName(words.text))
            assertEquals(1, name.lines.size, words.text)
            assertEquals(WEEKEND, name.ink)
        }
    }

    /**
     * Written, the second line is smaller than the first: the name is as wide as its wider line, and as tall as both,
     * less than two lines of the first's type.
     */
    @Test
    fun the_second_line_is_written_smaller_under_the_first() = runComposeUiTest {
        lateinit var writing: ChartWriting
        setContent { TestTheme { writing = rememberChartWriting() } }
        val first = writing.size("12")
        val second = writing.layout("Wednesday", weight = null, smaller = true).size
        val both = writing.size(ChartPlaceLabel("12", "Wednesday").asName())
        assertEquals(maxOf(first.width, second.width), both.width)
        assertEquals(first.height + second.height, both.height)
        assertTrue(second.height < first.height, "the second line is smaller: ${second.height} of ${first.height}")
        assertTrue(writing.size("Wednesday").width > second.width)
        // A heavier name is measured in its own weight: the room the axis gives it is that writing's.
        val heavy = ChartPlaceLabel("Wednesday", weight = FontWeight.Black).asName()
        val laid = writing.lines(assertNotNull(styledName(heavy))).single()
        assertEquals(FontWeight.Black, laid.layoutInput.style.fontWeight)
        assertEquals(laid.size, writing.size(heavy))
    }

    /**
     * On the screen the weekend's place is written in its own colour, the others in the axis'; a screen reader and
     * the tooltip say both lines.
     */
    @Test
    fun a_place_is_drawn_in_its_colour_and_said_with_both_lines() = runComposeUiTest {
        val state = ChartState()
        setContent {
            ColorPage(colors = TOLD_APART) { Visits(xAxis = ChartAxis(placeLabel = ::quarterOf), state = state) }
        }
        assertTrue(drawnAs(CHART).shows(WEEKEND), "the third place's name in its own colour")
        assertTrue(saidOf(chartPlace(3)).startsWith("Mar, Q1: "), saidOf(chartPlace(3)))
        state.selection = ChartSelection("Mar")
        waitForIdle()
        assertEquals("Mar, Q1", tooltipTexts().first())
    }

    /** In a picture of the chart each line is written by itself, in the place's colour. */
    @Test
    fun a_picture_writes_each_line_in_the_place_s_colour() = runComposeUiTest {
        val files = mutableListOf<ChartExportFile>()
        val export = ChartExport(formats = listOf(ChartExportFormat.Svg), onExport = { files += it })
        setContent { TestTheme { Visits(xAxis = ChartAxis(placeLabel = ::quarterOf), export = export) } }
        onNodeWithTag("$CHART.Export").performClick()
        waitForIdle()
        val svg = files.single().bytes.decodeToString()
        listOf(">Mar<", ">Q1<", ">Jan<", ">Q2<").forEach { assertTrue(it in svg, "no $it in the file") }
        val mar = svg.lines().single { ">Mar<" in it }
        assertTrue("fill=\"#ff6d00\"" in mar, mar)
        assertTrue("\uE000" !in svg, "a name's own marks are not written")
    }

    private fun laidOut(
        places: List<String>,
        size: IntSize = IntSize(400, 240)
    ): PlotGeometry = plotGeometry(
        size = size,
        words = PlotWords(places),
        metrics = PlotMetrics(labelGap = GAP, tickSpacing = SPACING, reach = REACH),
        rtl = false,
        measure = ::measured,
        scale = { about -> valueScale(Extent(0.0, 100.0), null, about, fromNought = false) },
        write = { _, value -> value.toInt().toString() }
    )

    /** A type of seven pixels to a letter and fourteen to a line: a name of two as wide as its wider and two tall. */
    private fun measured(text: String): IntSize {
        val lines = styledName(text)?.lines ?: listOf(text)
        return IntSize(lines.maxOf { it.length } * LETTER, lines.size * LINE)
    }
}

/** How the tests' months are written: the third in the weekend's colour, and each with its quarter under it. */
private fun quarterOf(place: Any): ChartPlaceLabel {
    val month = place.toString()
    val quarter = if (month in listOf("Jan", "Feb", "Mar")) "Q1" else "Q2"
    return ChartPlaceLabel(month, quarter, if (month == "Mar") WEEKEND else Color.Unspecified)
}

private val DAYS = listOf("12" to "TUE", "13" to "WED", "14" to "THU", "15" to "FRI")
private val WEEKEND = Color(0xFFFF6D00)
private const val LETTER = 7
private const val LINE = 14
private const val GAP = 8f
private const val SPACING = 40f
private const val REACH = 4f
