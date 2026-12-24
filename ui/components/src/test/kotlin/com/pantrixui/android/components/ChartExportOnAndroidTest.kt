package com.pantrixui.android.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.PantrixChart
import com.pantrixui.android.components.chart.common.ChartFill
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.ChartExportFile
import com.pantrixui.android.components.chart.export.ChartExportFormat
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * A chart's PNG on Android. The other export tests hold what is in a file, the steps of an SVG's and a PDF's paths
 * among it; here is what Android's own bitmap does for one: the picture is packed by the platform, and read back by
 * it as what was drawn.
 *
 * The screen has a pixel to a dp, the chart is 300 by 200dp, and its button and the gap under it take 36 of them.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [ROBOLECTRIC_SDK], qualifiers = QUALIFIERS)
class ChartExportOnAndroidTest {
    private val files = mutableListOf<ChartExportFile>()

    @Test
    fun a_png_is_read_back_as_the_picture_that_was_drawn() = runComposeUiTest {
        val png = ChartExport(PNG, "sales", background = GROUND, padding = 10.dp) { files += it }
        setContent { Themed { Sales(png) } }
        onNodeWithTag(EXPORT).performClick()
        waitForIdle()
        val file = files.single()
        assertEquals("sales.png" to "image/png", file.name to file.mimeType)
        val picture = BitmapFactory.decodeByteArray(file.bytes, 0, file.bytes.size)
        // The plot's box and ten dp on every side of it, at two pixels to a dp.
        assertEquals(640 to 368, picture.width to picture.height)
        // The room around the chart is the ground alone, and the chart is drawn inside it.
        val edges = listOf(2 to 2, 637 to 2, 2 to 365, 637 to 365, 320 to 8, 8 to 184)
        edges.forEach { (x, y) -> assertEquals("the ground at $x, $y", GROUND.toArgb(), picture.getPixel(x, y)) }
        val drawn = (0 until picture.width).count { x -> picture.getPixel(x, 184) != GROUND.toArgb() }
        assertTrue("nothing of the chart across the picture's middle", drawn > 20)
    }

    @Test
    fun an_svg_holds_the_lines_and_the_words_of_the_chart() = runComposeUiTest {
        val svg = ChartExport(listOf(ChartExportFormat.Svg), "sales") { files += it }
        setContent { Themed { Sales(svg) } }
        onNodeWithTag(EXPORT).performClick()
        waitForIdle()
        val written = files.single().bytes.decodeToString()
        assertTrue("an SVG begins as one does: ${written.take(80)}", written.startsWith("<svg"))
        MONTHS.forEach { (month, _) -> assertTrue("$month is not in it", ">$month<" in written) }
        val steps = Regex(" d=\"([^\"]*)\"").findAll(written).sumOf { it.groupValues[1].count(Char::isLetter) }
        assertTrue("$steps steps of paths", steps > MONTHS.size * 2)
        assertTrue("the run of colour under the line", "<linearGradient" in written)
    }

    @Test
    fun a_pdf_is_made_of_the_chart() = runComposeUiTest {
        val pdf = ChartExport(listOf(ChartExportFormat.Pdf), "sales") { files += it }
        setContent { Themed { Sales(pdf) } }
        onNodeWithTag(EXPORT).performClick()
        waitForIdle()
        val file = files.single()
        assertEquals("sales.pdf" to "application/pdf", file.name to file.mimeType)
        val written = file.bytes.decodeToString()
        assertTrue(written.startsWith("%PDF-1.4\n") && written.trimEnd().endsWith("%%EOF"))
        assertTrue("no path is in it", Regex("[0-9.]+ [0-9.]+ l\\b").containsMatchIn(written))
    }
}

@Composable
private fun Themed(content: @Composable () -> Unit) {
    PantrixTheme(
        darkTheme = false,
        motion = PantrixMotion(reduceMotion = true),
        content = content
    )
}

/** Four months of sales in a chart 300 by 200dp, which is taken out as [export] says. */
@Composable
private fun Sales(
    export: ChartExport
) {
    Box(Modifier.width(300.dp)) {
        PantrixChart(
            series = listOf(
                LineSeries("sales", "Sales", MONTHS, x = { it.first }, y = { it.second }, fill = ChartFill.Gradient)
            ),
            modifier = Modifier.height(200.dp),
            legend = null,
            export = export,
            tagKey = "sales"
        )
    }
}

private val MONTHS = listOf("Jan" to 120f, "Feb" to 180f, "Mar" to 150f, "Apr" to 240f)
private val PNG = listOf(ChartExportFormat.Png)
private val GROUND = Color(red = 0x11, green = 0x22, blue = 0x33)
private const val EXPORT = "Chart_sales.Export"
private const val QUALIFIERS = "w400dp-h800dp-mdpi"
private const val ROBOLECTRIC_SDK = 34
