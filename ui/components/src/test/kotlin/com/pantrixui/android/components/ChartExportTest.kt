package com.pantrixui.android.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties.ContentDescription
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixui.android.components.chart.area.PantrixAreaChart
import com.pantrixui.android.components.chart.bar.PantrixBarChart
import com.pantrixui.android.components.chart.candlestick.PantrixCandlestickChart
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.cartesian.ChartReferenceLine
import com.pantrixui.android.components.chart.cartesian.ChartValue
import com.pantrixui.android.components.chart.cartesian.ChartYAxis
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.common.ChartCurve
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartFill
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.export.ChartExportFormat
import com.pantrixui.android.components.chart.export.VectorCanvas
import com.pantrixui.android.components.chart.export.Words
import com.pantrixui.android.components.chart.export.num
import com.pantrixui.android.components.chart.line.PantrixLineChart
import com.pantrixui.android.components.chart.range.PantrixRangeChart
import com.pantrixui.android.components.chart.waterfall.PantrixWaterfallChart
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * Taking a chart out of the app as a file: the button a chart has when it is given an export, the kinds of file it
 * makes, and what is in them.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartExportTest {
    private val files = mutableListOf<ChartExportFile>()

    /**
     * An export of the kinds [formats] that keeps the files it is handed. Its picture ends where the chart does,
     * unless a test says how much room it leaves: the sizes these tests read are the chart's own.
     */
    private fun export(
        vararg formats: ChartExportFormat,
        fileName: String = "chart",
        scale: Float = 2f,
        background: Color = Color.Unspecified,
        padding: Dp = 0.dp
    ): ChartExport = ChartExport(
        formats = formats.toList().ifEmpty { ChartExportFormat.entries },
        fileName = fileName,
        scale = scale,
        background = background,
        padding = padding,
        onExport = { files += it }
    )

    /** A chart has the button only where it is given an export, and the button says what it does. */
    @Test
    fun a_chart_has_the_button_where_it_is_given_an_export() = runComposeUiTest {
        var given by mutableStateOf<ChartExport?>(null)
        var locale by mutableStateOf(PantrixLocale.English)
        setContent { TestTheme(locale = locale) { Visits(export = given) } }
        onNodeWithTag(EXPORT).assertDoesNotExist()
        given = export()
        waitForIdle()
        assertEquals("Export", saidOf(EXPORT))
        locale = PantrixLocale.Turkish
        waitForIdle()
        assertEquals("Dışa aktar", saidOf(EXPORT))
        // The button stands with the chart's own, over the plot at the side lines end at.
        val chart = boundsOf(CHART)
        val button = boundsOf(EXPORT)
        assertEquals(chart.right to chart.top, button.right to button.top)
        assertTrue(button.bottom <= boundsOf(CHART_PLOT).top, "the button stands on the plot")
    }

    /**
     * With one kind of file alone a press makes the file: named as it was told with the kind's ending, of the
     * kind's type, and reported by its ending.
     */
    @Test
    fun one_kind_of_file_is_made_at_the_press() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                Visits(export = export(ChartExportFormat.Svg, fileName = "visits"))
            }
        }
        onNodeWithTag(EXPORT).performClick()
        waitForIdle()
        val file = files.single()
        assertEquals(listOf("visits.svg", "image/svg+xml"), listOf(file.name, file.mimeType))
        assertEquals(ChartExportFormat.Svg, file.format)
        val svg = file.bytes.decodeToString()
        assertTrue(svg.startsWith("<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"400\""), svg.take(90))
        assertTrue(svg.trimEnd().endsWith("</svg>"))
        // The places, the values beside their axis, and the legend's names under the plot.
        val written = listOf(">Jan<", ">Apr<", ">400<", ">Desktop<", ">Mobile<")
        written.forEach { assertTrue(it in svg, "no $it in the file") }
        assertEquals(listOf(PantrixUiEvent("Chart", "export", CHART, null, mapOf("format" to "svg"))), analytics.events)
        assertTrue("ChartExportFile(name=visits.svg, mimeType=image/svg+xml, " in file.toString(), file.toString())
    }

    /**
     * With more kinds than one the button opens a choice of them, each named as its ending is written, and the
     * one that is chosen is made: a PDF that begins as a PDF does, a PNG that is as many pixels wide as its scale
     * makes it.
     */
    @Test
    fun the_reader_chooses_the_kind_of_file() = runComposeUiTest {
        setContent { TestTheme { Visits(export = export()) } }
        onNodeWithText("PDF").assertDoesNotExist()
        onNodeWithTag(EXPORT).performClick()
        waitForIdle()
        listOf("PNG", "SVG", "PDF").forEach { onNodeWithText(it).assertExists() }
        assertEquals(emptyList(), files, "a file was made before a kind was chosen")
        onNodeWithText("PDF").performClick()
        waitForIdle()
        onNodeWithText("PDF").assertDoesNotExist()
        val pdf = files.single()
        assertEquals(listOf("chart.pdf", "application/pdf"), listOf(pdf.name, pdf.mimeType))
        assertTrue(pdf.bytes.decodeToString(0, 9) == "%PDF-1.4\n", "a PDF begins as one")
        assertTrue("/MediaBox [0 0 400 " in pdf.bytes.decodeToString(), "a page as wide as the chart")
        onNodeWithTag(EXPORT).performClick()
        waitForIdle()
        onNodeWithText("PNG").performClick()
        waitForIdle()
        val png = files.last()
        assertEquals(listOf("chart.png", "image/png"), listOf(png.name, png.mimeType))
        assertEquals(listOf(0x89, 'P'.code, 'N'.code, 'G'.code), png.bytes.take(4).map { it.toInt() and BYTE })
        // Four hundred dp wide, at two pixels to a dp.
        assertEquals(800, png.width())
        assertTrue(png.height() > 400, "the plot's box and the legend under it: ${png.height()}")
    }

    /** A PNG has as many pixels to a dp as the export says, whatever the screen has. */
    @Test
    fun a_png_is_as_sharp_as_it_is_told() = runComposeUiTest {
        var scale by mutableStateOf(3f)
        setContent {
            TestTheme {
                val png = export(ChartExportFormat.Png, scale = scale)
                Visits(modifier = Modifier.height(200.dp), legend = null, export = png)
            }
        }
        onNodeWithTag(EXPORT).performClick()
        waitForIdle()
        // The plot's box is the chart less its buttons and their gap: 200 - 28 - 8.
        assertEquals(1200 to 164 * 3, files.last().width() to files.last().height())
        scale = 0.5f
        waitForIdle()
        onNodeWithTag(EXPORT).performClick()
        waitForIdle()
        assertEquals(200 to 82, files.last().width() to files.last().height())
    }

    /**
     * A picture leaves the room it is told around the chart, on every side and in its ground: the picture is that
     * much larger each way and the chart is drawn that far in. Told none, the picture ends where the chart does
     * and nothing is moved.
     */
    @Test
    fun a_picture_leaves_room_around_the_chart() = runComposeUiTest {
        var padding by mutableStateOf(10.dp)
        var kind by mutableStateOf(ChartExportFormat.Svg)
        setContent {
            TestTheme {
                val roomy = export(kind, padding = padding, background = Color.White)
                Visits(modifier = Modifier.height(200.dp), legend = null, export = roomy)
            }
        }
        val edge = num(with(density) { 10.dp.toPx() })
        val far = made()
        // The plot's box is 400 by 164: ten more on every side.
        assertTrue("width=\"420\" height=\"184\"" in far, far.take(120))
        assertTrue("<g transform=\"matrix(1 0 0 1 $edge $edge)\">" in far, "the chart is not ten dp in")
        // The ground is under the room too: it is drawn before the chart is moved.
        assertTrue(far.indexOf("fill=\"#ffffff\"/>") in 0 until far.indexOf("matrix("), "the ground is moved")
        kind = ChartExportFormat.Png
        waitForIdle()
        onNodeWithTag(EXPORT).performClick()
        waitForIdle()
        assertEquals(840 to 368, files.last().width() to files.last().height())
        kind = ChartExportFormat.Svg
        padding = 0.dp
        waitForIdle()
        val near = made()
        assertTrue("width=\"400\" height=\"164\"" in near, near.take(120))
        assertFalse("matrix(1 0 0 1 0 0)" in near, "a move of nothing is written")
    }

    /**
     * The choice of kinds hangs from the button's end and its rows are tagged by their kinds. A press on a row
     * makes its file and closes the choice, and Escape closes it with nothing made.
     */
    @Test
    fun the_choice_of_kinds_opens_and_closes() = runComposeUiTest {
        setContent { TestTheme { Visits(export = export()) } }
        onNodeWithTag(EXPORT).performClick()
        waitForIdle()
        val button = onNodeWithTag(EXPORT).fetchSemanticsNode().boundsInWindow
        val row = onNodeWithTag("${EXPORT}_svg").fetchSemanticsNode().boundsInWindow
        assertTrue(row.left < button.left && row.top >= button.bottom, "under the button, from its end: $row")
        onNodeWithTag("${EXPORT}_png").assertExists()
        onNodeWithTag("${EXPORT}_pdf").performKeyInput { pressKey(Key.Escape) }
        waitForIdle()
        onNodeWithTag("${EXPORT}_pdf").assertDoesNotExist()
        assertTrue(files.isEmpty(), "a choice that was closed made a file")
        onNodeWithTag(EXPORT).performClick()
        waitForIdle()
        onNodeWithTag("${EXPORT}_pdf").performClick()
        waitForIdle()
        assertEquals(listOf("chart.pdf"), files.map { it.name })
        onNodeWithTag("${EXPORT}_pdf").assertDoesNotExist()
    }

    /** A PNG is a picture of the chart on its ground: of another ground it is another file. */
    @Test
    fun a_png_is_of_what_was_drawn() = runComposeUiTest {
        var ground by mutableStateOf(Color.Red)
        setContent { TestTheme { Visits(export = export(ChartExportFormat.Png, background = ground)) } }
        onNodeWithTag(EXPORT).performClick()
        waitForIdle()
        ground = Color.Blue
        waitForIdle()
        onNodeWithTag(EXPORT).performClick()
        waitForIdle()
        assertEquals(2, files.size)
        assertEquals(files[0].width() to files[0].height(), files[1].width() to files[1].height())
        assertFalse(files[0].bytes.contentEquals(files[1].bytes), "two grounds, one picture")
    }

    /** A file is as large as the chart is in dp whatever the screen has to a dp, and a PNG by its scale alone. */
    @Test
    fun a_file_is_as_large_as_the_chart_whatever_the_screen_has() = runComposeUiTest {
        var kind by mutableStateOf(ChartExportFormat.Png)
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(2f)) {
                TestTheme {
                    val sharp = export(kind, scale = 3f)
                    Visits(modifier = Modifier.height(200.dp), width = 200.dp, legend = null, export = sharp)
                }
            }
        }
        onNodeWithTag(EXPORT).performClick()
        waitForIdle()
        assertEquals(600 to 164 * 3, files.last().width() to files.last().height())
        kind = ChartExportFormat.Svg
        waitForIdle()
        val svg = made()
        assertTrue("width=\"200\" height=\"164\" viewBox=\"0 0 200 164\">" in svg, svg.take(120))
        assertTrue("<g transform=\"scale(0.5)\">" in svg, "drawn at two pixels to a dp, written at one")
    }

    /**
     * A canvas keeps a line of writing as it was laid out: where its box begins and how tall it is, the line its
     * letters stand on, how large they are, and whether they are heavy: semi-bold and more are, medium is not.
     */
    @Test
    fun a_line_of_writing_is_kept_as_it_was_laid_out() = runComposeUiTest {
        var measurer: TextMeasurer? = null
        setContent { measurer = rememberTextMeasurer() }
        waitForIdle()
        val write = checkNotNull(measurer)
        val heavy = write.measure("Total", TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold))
        val light = write.measure("Total", TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Medium))
        val canvas = VectorCanvas()
        canvas.words(heavy, Color.Red, Offset(30f, 40f))
        canvas.words(light, Color.Blue, Offset.Zero)
        val first = canvas.steps[0] as Words
        assertEquals("Total" to Color.Red, first.text to first.color)
        assertTrue(heavy.firstBaseline > 0f && heavy.size.height > heavy.firstBaseline, "a line with no letters")
        assertEquals(
            listOf(30f, 40f, 40f + heavy.firstBaseline, heavy.size.height.toFloat(), heavy.size.width.toFloat()),
            listOf(first.x, first.top, first.baseline, first.height, first.width)
        )
        assertEquals(with(density) { 20.sp.toPx() }, first.size)
        assertEquals(true to false, first.bold to (canvas.steps[1] as Words).bold)
    }

    /**
     * The file shows the chart as it is on the screen: a series that was taken out is out, of a chart that is
     * looked at closer the part in view, and neither the place that is pointed at nor its tooltip.
     */
    @Test
    fun the_file_shows_the_chart_as_it_is_on_the_screen() = runComposeUiTest {
        val state = ChartState()
        setContent {
            TestTheme {
                Visits(zoom = ChartZoom(buttons = false), export = export(ChartExportFormat.Svg), state = state)
            }
        }
        val whole = made()
        state.selection = ChartSelection("Mar")
        waitForIdle()
        assertEquals(whole, made(), "a place that is pointed at changed the file")
        state.selection = null
        // A series taken out leaves its line, and stays in the legend.
        state.toggle("mobile")
        waitForIdle()
        val one = made()
        assertTrue(one.count("<path") < whole.count("<path"), "a series that is out is drawn")
        assertTrue(">Mobile<" in one && ">Desktop<" in one, "the legend's names")
        state.toggle("mobile")
        // The later half of four places: the third and the fourth.
        state.zoomTo(0.5f, 1f)
        waitForIdle()
        val part = made()
        assertTrue(">Mar<" in part && ">Apr<" in part, "the places in view")
        assertFalse(">Jan<" in part || ">Feb<" in part, "a place out of view is written")
        // Every chart is cut off by how much of it has come in, which is all of it; a part in view once more.
        assertTrue(part.count("<clipPath") > whole.count("<clipPath"), "what is out of view is not cut off")
    }

    /**
     * The picture stands on the theme's background where the export says nothing, on the colour it names, and on
     * nothing where it names a colour of which there is none.
     */
    @Test
    fun the_picture_stands_on_the_theme_s_ground_or_on_what_it_is_told() = runComposeUiTest {
        var ground by mutableStateOf(Color.Unspecified)
        setContent {
            TestTheme { Visits(legend = null, export = export(ChartExportFormat.Svg, background = ground)) }
        }
        val whole = "<path d=\"M0 0 L400 0 L400"
        val themed = made()
        val light = "fill=\"#${hex(LIGHT_THEME.background)}\"/>"
        assertTrue("$whole " in themed && light in themed, themed.take(300))
        ground = Color(red = 0x11, green = 0x22, blue = 0x33)
        waitForIdle()
        assertTrue("fill=\"#112233\"/>" in made())
        ground = Color.Transparent
        waitForIdle()
        assertFalse(whole in made(), "a picture on nothing has a ground")
    }

    /**
     * A name that Helvetica cannot write is in an SVG as it is, and in a PDF as a picture of itself: a chart in
     * any language can be taken out as either.
     */
    @Test
    fun a_name_in_any_letters_is_in_the_file() = runComposeUiTest {
        val series = listOf(
            LineSeries("visits", "زيارات", FOUR_MONTHS, x = { it.name }, y = { it.desktop }, fill = ChartFill.Gradient),
            LineSeries("orders", "Sipariş", FOUR_MONTHS, x = { it.name }, y = { it.mobile })
        )
        setContent { TestTheme { Visits(series, export = export(ChartExportFormat.Svg, ChartExportFormat.Pdf)) } }
        onNodeWithTag(EXPORT).performClick()
        waitForIdle()
        onNodeWithText("SVG").performClick()
        waitForIdle()
        val svg = files.last().bytes.decodeToString()
        assertTrue(">زيارات<" in svg && ">Sipariş<" in svg, "the names as they are")
        assertTrue("<linearGradient" in svg && "spreadMethod=\"reflect\"" in svg, "the fading fill")
        onNodeWithTag(EXPORT).performClick()
        waitForIdle()
        onNodeWithText("PDF").performClick()
        waitForIdle()
        val pdf = files.last().bytes.decodeToString()
        // One name as a picture through a mask of its own, the other in letters: S, i, p, a, r, i and the s with
        // a cedilla, which has a code of the file's.
        assertTrue("/I1 Do" in pdf && "/Filter /RunLengthDecode" in pdf, "the Arabic name as a picture")
        // The picture is four times as sharp as the line was laid out, and has the line in it: where the letters
        // are thick all of their colour, and nothing of it around them.
        val file = files.last().bytes.letters()
        val laid = checkNotNull(Regex("q ([\\d.]+) 0 0 ([\\d.]+) [\\d.]+ -?[\\d.]+ cm /I1 Do Q").find(file))
        val said = "/Width (\\d+) /Height (\\d+) /ColorSpace /DeviceGray[^>]*/Length (\\d+) >>"
        val mask = checkNotNull(Regex(said).find(file))
        val (wide, tall, length) = mask.destructured
        val box = laid.groupValues[1].toFloat() to laid.groupValues[2].toFloat()
        assertEquals(box.first * 4f to box.second * 4f, wide.toFloat() to tall.toFloat())
        val packed = file.substring(mask.range.last + 1).removePrefix("\nstream\n").take(length.toInt())
        val shares = unpackedRuns(ByteArray(packed.length) { packed[it].code.toByte() }).map { it.toInt() and 0xFF }
        assertEquals(wide.toInt() * tall.toInt(), shares.size, "a share for each pixel")
        assertEquals(0 to 255, shares.min() to shares.max())
        assertFalse("/I2 Do" in pdf, "a name Helvetica writes is a picture")
        assertTrue("<53697061726988>" in pdf, "the Turkish name in letters")
        // The fill fades over what is under it: its colours, and a mask of greys beside them.
        assertTrue("/M1 gs" in pdf && "/SMask << /Type /Mask /S /Luminosity" in pdf, "the fading fill's mask")
    }

    /**
     * What a chart writes and how it breaks its lines is in the file: a line's dashes and its dots as long as its
     * width makes them, in the plot and in the legend's sample; a fill that fades from a third of its colour to
     * none of it; a mark's line and its name; the values written at their points; and an axis' title, turned.
     */
    @Test
    fun what_a_chart_writes_and_breaks_is_in_the_file() = runComposeUiTest {
        val months = FOUR_MONTHS
        val series = listOf(
            LineSeries("a", "Dashed", months, { it.name }, { it.desktop }, dash = DASHED),
            LineSeries("b", "Dotted", months, { it.name }, { it.mobile }, dash = DOTTED, labels = ChartDataLabels()),
            LineSeries("c", "Filled", months, { it.name }, { it.desktop }, fill = ChartFill.Gradient)
        )
        val target = ChartReferenceLine(y = 250, label = "Target", color = Color(red = 0x12, green = 0x34, blue = 0x56))
        setContent {
            TestTheme {
                val file = export(ChartExportFormat.Svg)
                Visits(series, yAxis = ChartAxis(title = "Visits"), marks = listOf(target), export = file)
            }
        }
        val svg = made()
        // A line two wide: dashes of four with six between them, and dots of next to nothing with five between.
        // The line in the plot has corners, and its sample in the legend has none.
        val corners = "stroke-linejoin=\"round\""
        val ends = "stroke-linecap=\"round\""
        assertEquals(1 to 1, svg.count("$corners $FOUR_SIX") to svg.count("$corners $NOUGHT_FIVE"), svg)
        assertEquals(1 to 1, svg.count("$ends $FOUR_SIX") to svg.count("$ends $NOUGHT_FIVE"), "the samples: $svg")
        assertTrue("stop-opacity=\"0.32157\"/>" in svg && "stop-opacity=\"0\"/>" in svg, "the fill's two ends")
        val mark = svg.split("\n").single { "stroke=\"#123456\"" in it }
        assertTrue("stroke-dasharray=" in mark, "the mark's line is broken: $mark")
        assertTrue(">Target<" in svg && ">320<" in svg && ">60<" in svg, "the mark's name and the values")
        assertTrue(svg.indexOf("matrix(0 -1 1 0 0 0)") in 1 until svg.indexOf(">Visits<"), "the title, turned")
    }

    /**
     * A chart's textures are in the file as they are on the screen: the second series' bars are cut with lines of
     * what the chart stands on, each kept inside its bar by the bar's outline, and the first series' are not.
     */
    @Test
    fun a_chart_s_textures_are_in_the_file() = runComposeUiTest {
        val style = ChartStyle(patterns = true)
        setContent {
            TestTheme { Visits(visitBars(), legend = null, style = style, export = export(ChartExportFormat.Svg)) }
        }
        val svg = made()
        val lines = svg.split("\n")
        // Each groove is a stroke of the surface's white; each bar of the second series cuts its own.
        val grooves = lines.count { "stroke=\"#ffffff\"" in it }
        assertTrue(grooves >= FOUR_MONTHS.size, "the grooves: $svg")
        // And the one the series are drawn in, as far as they have come in.
        assertEquals(FOUR_MONTHS.size + 1, svg.count("<clipPath"), "a bar's outline cuts each bar's grooves")
    }

    /**
     * The room under a series of a stack goes back along the line of the series it stands on as that line is
     * drawn: rounded under a straight line, where the series under it is rounded.
     */
    @Test
    fun a_stacked_area_meets_the_line_it_stands_on() = runComposeUiTest {
        val months = FOUR_MONTHS
        val series = listOf(
            LineSeries("a", "A", months, { it.name }, { it.desktop }, curve = ChartCurve.Smooth, stack = "s"),
            LineSeries("b", "B", months, { it.name }, { it.mobile }, fill = ChartFill.Solid, stack = "s")
        )
        setContent { TestTheme { Visits(series, legend = null, export = export(ChartExportFormat.Svg)) } }
        val svg = made()
        // The second's room is the one filled shape but the ground: along its own straight line and back along the
        // rounded one.
        val filled = svg.split("\n").filter { it.startsWith("<path d=\"M") && "fill=\"none\"" !in it && " Z" in it }
        val room = filled.single { !it.startsWith("<path d=\"M0 0 ") }
        val back = room.substringAfter(" C", missingDelimiterValue = "")
        assertTrue(back.isNotEmpty(), "the room goes back along a straight line: $room")
        assertTrue(room.substringBefore(" C").count { it == 'L' } >= 4, "and along its own straight one: $room")
    }

    /**
     * A place that is a number and that no axis says how to write is written in the theme's digits, whole where it
     * is whole by its value and not by its type, and with its fraction in the theme's way where it is not: the same
     * on every platform, where a browser holds every number as one kind.
     */
    @Test
    fun a_place_that_is_a_number_is_written_by_its_value() = runComposeUiTest {
        val places: List<Any> = listOf(1, 2.5, 3.0)
        val series = listOf(LineSeries("a", "A", places, { it }, { 10 }))
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) {
                Visits(series, legend = null, export = export(ChartExportFormat.Svg))
            }
        }
        val svg = made()
        val half = PantrixStrings.Arabic.decimal(2.5)
        listOf(">\u0661<", ">$half<", ">\u0663<").forEach { assertTrue(it in svg, "no $it in $svg") }
        assertFalse(">3.0<" in svg || ">2.5<" in svg, svg)
        assertEquals("\u0662\u066b\u0665", half, "two and a half in Arabic digits, with the Arabic mark")
    }

    /**
     * An axis whose series the legend has all taken out keeps the scale it had, on either side, rather than one of
     * nought to one of its own: nothing is drawn by it, and it says what it said.
     */
    @Test
    fun an_axis_with_none_of_its_series_shown_keeps_its_scale() = runComposeUiTest {
        val state = ChartState()
        val series = listOf(
            LineSeries("a", "A", FOUR_MONTHS, { it.name }, { it.desktop }),
            LineSeries("b", "B", FOUR_MONTHS, { it.name }, { it.mobile }, axis = ChartYAxis.Second)
        )
        setContent { TestTheme { Visits(series, state = state, export = export(ChartExportFormat.Svg)) } }

        fun written(): List<String> = Regex(">([^<]+)</text>").findAll(made()).map { it.groupValues[1] }.toList()
        val all = written()
        assertTrue("400" in all, "the first axis' scale: $all")
        state.hidden = setOf("a", "b")
        waitForIdle()
        assertEquals(all, written(), "an axis with nothing of its own drawn")
        assertFalse("1" in written(), "a scale of nought to one")
    }

    /**
     * A chart with no value at any place says so in the middle of its plot, and to a screen reader after its
     * description; a series with no row at all is as empty. A chart with a value says nothing of the kind.
     */
    @Test
    fun a_chart_with_no_value_says_so() = runComposeUiTest {
        var months by mutableStateOf(FOUR_MONTHS.map { it.copy(desktop = null, mobile = null) })
        setContent {
            TestTheme {
                Visits(visitSeries(months), description = "Visits", export = export(ChartExportFormat.Svg))
            }
        }

        fun told(): String = onNodeWithTag(CHART_PLOT).fetchSemanticsNode().config[ContentDescription].single()
        val svg = made()
        val said = svg.split("\n").single { it.endsWith(">No data</text>") }
        // The plot begins after the values' axis and ends at the chart's end: its middle is a little past 200.
        val middle = said.substringAfter("x=\"").substringBefore("\"").toFloat()
        assertTrue(middle in 200f..220f, "in the middle of the plot: $said")
        assertEquals("Visits. No data", told())
        months = emptyList()
        waitForIdle()
        assertTrue(">No data<" in made(), "a series with no rows")
        months = FOUR_MONTHS
        waitForIdle()
        assertFalse(">No data<" in made())
        assertEquals("Visits", told())
    }

    /**
     * A chart that shows its caller's own content while it has no value says nothing of having no data on the
     * screen, and its file says it all the same: the content is no drawing.
     */
    @Test
    fun the_file_of_a_chart_with_its_own_empty_content_says_it_has_no_data() = runComposeUiTest {
        setContent {
            TestTheme {
                Visits(
                    visitSeries(emptyList()),
                    description = "Visits",
                    export = export(ChartExportFormat.Svg),
                    empty = { PantrixText(text = "Nothing yet") }
                )
            }
        }
        assertEquals("Visits", onNodeWithTag(CHART_PLOT).fetchSemanticsNode().config[ContentDescription].single())
        assertTrue(">No data<" in made(), "the file says it")
        assertFalse("Nothing yet" in files.last().bytes.decodeToString())
    }

    /** An export is of one kind at the least and of some pixels to a dp, and two that say the same are one. */
    @Test
    fun an_export_says_what_is_made() {
        val keep: (ChartExportFile) -> Unit = {}
        assertFailsWith<IllegalArgumentException> { ChartExport(formats = emptyList(), onExport = keep) }
        assertFailsWith<IllegalArgumentException> { ChartExport(scale = 0f, onExport = keep) }
        assertFailsWith<IllegalArgumentException> { ChartExport(padding = (-1).dp, onExport = keep) }
        assertEquals(0.dp, ChartExport(padding = 0.dp, onExport = keep).padding)
        assertEquals("chart", ChartExport(onExport = keep).fileName)
        val one = ChartExport(fileName = "a", onExport = keep)
        assertEquals(ChartExportFormat.entries, one.formats)
        assertEquals(listOf<Any>("a", 2f, Color.Unspecified), listOf(one.fileName, one.scale, one.background))
        assertEquals(12.dp, one.padding)
        assertEquals(one, ChartExport(fileName = "a", onExport = keep))
        assertEquals(one.hashCode(), ChartExport(fileName = "a", onExport = keep).hashCode())
        assertNotEquals(one, ChartExport(fileName = "b", onExport = keep))
        assertNotEquals(one, ChartExport(fileName = "a", scale = 3f, onExport = keep))
        assertNotEquals(one, ChartExport(fileName = "a", background = Color.Black, onExport = keep))
        assertNotEquals(one, ChartExport(fileName = "a", padding = 8.dp, onExport = keep))
        assertNotEquals(one, ChartExport(listOf(ChartExportFormat.Png), fileName = "a", onExport = keep))
        assertNotEquals(one, ChartExport(fileName = "a") {})
        assertTrue("fileName=a" in one.toString() && "scale=2" in one.toString(), one.toString())
        assertTrue("padding=12" in one.toString(), one.toString())
    }

    /** The charts of rows that are given once take an export as the chart itself does, and hand it on. */
    @Test
    fun the_short_charts_take_an_export_too() = runComposeUiTest {
        var given by mutableStateOf<ChartExport?>(null)
        val rows = (1..5).toList()
        val values = listOf(ChartValue<Int>("v", "V", y = { it * 10 }))
        val low = Modifier.height(120.dp)
        setContent {
            TestTheme {
                Column(Modifier.width(CHART_WIDTH)) {
                    PantrixLineChart(rows, x = { it }, values = values, modifier = low, export = given, tagKey = "line")
                    PantrixAreaChart(rows, x = { it }, values = values, modifier = low, export = given, tagKey = "area")
                    PantrixBarChart(rows, x = { it }, values = values, modifier = low, export = given, tagKey = "bar")
                    PantrixRangeChart(
                        data = rows,
                        x = { it },
                        low = { it },
                        high = { it * 2 },
                        name = "Range",
                        modifier = low,
                        export = given,
                        tagKey = "range"
                    )
                    PantrixWaterfallChart(
                        data = rows,
                        x = { it },
                        y = { it },
                        name = "Steps",
                        modifier = low,
                        export = given,
                        tagKey = "waterfall"
                    )
                    PantrixCandlestickChart(
                        data = rows,
                        x = { it },
                        open = { it },
                        high = { it + 2 },
                        low = { it - 1 },
                        close = { it + 1 },
                        name = "Price",
                        modifier = low,
                        export = given,
                        tagKey = "candles"
                    )
                }
            }
        }
        val charts = listOf("line", "area", "bar", "range", "waterfall", "candles")
        charts.forEach { onNodeWithTag("Chart_$it.Export").assertDoesNotExist() }
        given = export(ChartExportFormat.Svg)
        waitForIdle()
        charts.forEach { chart ->
            onNodeWithTag("Chart_$chart.Export").performClick()
            waitForIdle()
        }
        assertEquals(charts.size, files.size, "a file of each chart")
        assertTrue(files.all { it.bytes.decodeToString().startsWith("<svg") })
    }

    /** Presses the button of a chart that makes one kind of file, and gives what the file holds as text. */
    private fun ComposeUiTest.made(): String {
        onNodeWithTag(EXPORT).performClick()
        waitForIdle()
        return files.last().bytes.decodeToString()
    }

    private fun String.count(part: String): Int = split(part).size - 1

    /** A colour as a file writes it: its three parts, two digits each. */
    private fun hex(color: Color): String = listOf(color.red, color.green, color.blue).joinToString("") { part ->
        (part * BYTE + 0.5f).toInt().toString(radix = 16).padStart(2, '0')
    }

    /** How wide a PNG is, as its first lines say: four bytes from the sixteenth, and its height after them. */
    private fun ChartExportFile.width(): Int = number(at = 16)

    private fun ChartExportFile.height(): Int = number(at = 20)

    private fun ChartExportFile.number(at: Int): Int =
        (0 until 4).fold(0) { whole, index -> whole * 256 + (bytes[at + index].toInt() and BYTE) }

    private companion object {
        val DASHED = ChartDash.Dashed
        val DOTTED = ChartDash.Dotted
        const val FOUR_SIX = "stroke-dasharray=\"4 6\""
        const val NOUGHT_FIVE = "stroke-dasharray=\"0.01 5\""
        const val EXPORT = "$CHART.Export"
        const val BYTE = 0xFF
    }
}
