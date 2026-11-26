package com.pantrixui.android.components

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.LegendEntry
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.components.chart.common.orTheme
import com.pantrixui.android.components.chart.common.rememberChartWriting
import com.pantrixui.android.components.chart.export.Filled
import com.pantrixui.android.components.chart.export.Flat
import com.pantrixui.android.components.chart.export.PictureLegend
import com.pantrixui.android.components.chart.export.Stroked
import com.pantrixui.android.components.chart.export.Turn
import com.pantrixui.android.components.chart.export.VectorCanvas
import com.pantrixui.android.components.chart.export.VectorStep
import com.pantrixui.android.components.chart.export.Words
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The legend a chart's picture has under its plot: drawn by the picture itself, as no legend of the screen is, and
 * so told here by where it puts each sample and each name.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChartExportLegendTest {
    private val entries = listOf(
        LegendEntry("desktop", "Desktop", Color.Red, Swatch(patch = true), shown = true),
        LegendEntry("mobile", "Mobile", Color.Blue, Swatch(patch = false), shown = false)
    )

    /** What a chart is drawn with in the tests' theme: its look, and the writing its names are laid out by. */
    private class Drawn(
        val look: ChartLook,
        val writing: ChartWriting
    )

    private fun ComposeUiTest.drawn(): Drawn {
        var look: ChartLook? = null
        var writing: ChartWriting? = null
        setContent {
            TestTheme {
                look = ChartLook(PantrixTheme.style(ChartStyle, null), (null as ChartColors?).orTheme(), null)
                writing = rememberChartWriting()
            }
        }
        waitForIdle()
        return Drawn(checkNotNull(look), checkNotNull(writing))
    }

    /** What [legend] draws under [top] in a picture [wide] wide, where lines run as [direction] says. */
    private fun ComposeUiTest.steps(
        legend: PictureLegend,
        wide: Float,
        top: Float,
        direction: LayoutDirection = LayoutDirection.Ltr
    ): List<VectorStep> {
        val canvas = VectorCanvas()
        CanvasDrawScope().draw(density, direction, canvas, Size(wide, PICTURE_HEIGHT)) { with(legend) { draw(top) } }
        // Without the save and the restore a draw scope puts around all it draws.
        return canvas.steps.drop(1).dropLast(1)
    }

    /**
     * The entries stand in one row in the middle of the picture, the legend's gap under the plot: each the sample
     * of its series and its name after it. A series that was taken out is drawn in the colour of what is not
     * there, sample and name.
     */
    @Test
    fun the_entries_stand_in_a_row_in_the_picture_s_middle() = runComposeUiTest {
        val drawn = drawn()
        val style = drawn.look.style
        val legend = PictureLegend(entries, drawn.look, drawn.writing)
        val steps = steps(legend, wide = 400f, top = 200f)
        with(density) {
            val sample = style.swatchSize.toPx()
            val after = sample + style.swatchGap.toPx()
            val names = entries.map { drawn.writing.size(it.name) }
            val rooms = names.map { after + it.width }
            val between = style.legendItemGap.toPx()
            val start = (400f - rooms.sum() - between) / 2f
            val tall = maxOf(12.dp.toPx(), names.maxOf { it.height }.toFloat())
            val row = 200f + style.legendGap.toPx()
            val words = steps.filterIsInstance<Words>()
            assertEquals(listOf("Desktop", "Mobile"), words.map { it.text })
            // A name begins after its sample and the gap, on a whole pixel, and stands in the middle of the row.
            assertEquals((start + after).roundToInt().toFloat(), words[0].x)
            assertEquals((start + rooms[0] + between + after).roundToInt().toFloat(), words[1].x)
            assertEquals(row + (tall - names[0].height) / 2f, words[0].top, HAIR)
            assertEquals(words[0].top, words[1].top, HAIR)
            assertEquals(drawn.look.paint.label to drawn.look.paint.disabled, words[0].color to words[1].color)
            // A sample is drawn in a box of its own, moved to where the entry begins and put back after.
            val moves = steps.filterIsInstance<Turn>()
            assertEquals(4, moves.size, "a move to each sample and back: $moves")
            assertEquals(start to row + (tall - 12.dp.toPx()) / 2f, moves[0].e to moves[0].f)
            assertEquals(start + rooms[0] + between, moves[2].e, HAIR)
            assertEquals(-moves[0].e to -moves[0].f, moves[1].e to moves[1].f)
            // A patch in its series' colour, and a line in the faint colour of a series that is out.
            val patch = steps.filterIsInstance<Filled>().single()
            assertEquals(Flat(Color.Red), patch.ink)
            val line = steps.filterIsInstance<Stroked>().single()
            assertEquals(drawn.look.paint.disabled to style.lineWidth.toPx(), line.color to line.width)
            // The legend adds its gap and one row to the picture.
            assertEquals(style.legendGap.toPx() + tall, legend.height(400f, this), HAIR)
        }
    }

    /**
     * Entries that have no room beside each other stand in rows, each row in the middle of the picture and four dp
     * under the last, and the picture is taller by each of them.
     */
    @Test
    fun entries_with_no_room_beside_each_other_stand_in_rows() = runComposeUiTest {
        val drawn = drawn()
        val style = drawn.look.style
        val legend = PictureLegend(entries, drawn.look, drawn.writing)
        with(density) {
            val after = style.swatchSize.toPx() + style.swatchGap.toPx()
            val names = entries.map { drawn.writing.size(it.name) }
            val rooms = names.map { after + it.width }
            // As wide as the wider of the two and a little more: one to a row.
            val wide = rooms.max() + 2f
            val tall = maxOf(12.dp.toPx(), names.maxOf { it.height }.toFloat())
            val words = steps(legend, wide, top = 100f).filterIsInstance<Words>()
            val first = 100f + style.legendGap.toPx() + (tall - names[0].height) / 2f
            assertEquals(first, words[0].top, HAIR)
            assertEquals(first + tall + 4.dp.toPx(), words[1].top, HAIR)
            assertEquals(((wide - rooms[0]) / 2f + after).roundToInt().toFloat(), words[0].x)
            assertEquals(((wide - rooms[1]) / 2f + after).roundToInt().toFloat(), words[1].x)
            assertEquals(style.legendGap.toPx() + 2 * tall + 4.dp.toPx(), legend.height(wide, this), HAIR)
            // A picture narrower than an entry has the entry begin at its edge, and not before it.
            val narrow = steps(legend, wide = 10f, top = 0f).filterIsInstance<Turn>()
            assertEquals(0f, narrow[0].e)
        }
    }

    /** Where lines run from the right an entry is its name and then its sample, at the entry's end. */
    @Test
    fun a_name_stands_before_its_sample_where_lines_run_from_the_right() = runComposeUiTest {
        val drawn = drawn()
        val style = drawn.look.style
        val legend = PictureLegend(entries, drawn.look, drawn.writing)
        val steps = steps(legend, wide = 400f, top = 200f, direction = LayoutDirection.Rtl)
        with(density) {
            val sample = style.swatchSize.toPx()
            val rooms = entries.map { sample + style.swatchGap.toPx() + drawn.writing.size(it.name).width }
            val start = (400f - rooms.sum() - style.legendItemGap.toPx()) / 2f
            val words = steps.filterIsInstance<Words>()
            assertEquals(start.roundToInt().toFloat(), words[0].x)
            assertEquals(start + rooms[0] - sample, steps.filterIsInstance<Turn>()[0].e, HAIR)
        }
    }

    /**
     * A row is as tall as its tallest name: a name in a script that stands taller than Latin letters is inside
     * the picture, and the picture is taller by it.
     */
    @Test
    fun a_row_is_as_tall_as_its_tallest_name() = runComposeUiTest {
        val drawn = drawn()
        val arabic = entries + LegendEntry("visits", "زيارات", Color.Green, Swatch(patch = true), shown = true)
        val legend = PictureLegend(arabic, drawn.look, drawn.writing)
        with(density) {
            val tallest = arabic.maxOf { drawn.writing.size(it.name).height }.toFloat()
            val gap = drawn.look.style.legendGap.toPx()
            assertEquals(gap + maxOf(12.dp.toPx(), tallest), legend.height(2000f, this), HAIR)
            val words = steps(legend, wide = 2000f, top = 0f).filterIsInstance<Words>()
            assertEquals(3, words.size)
            words.forEach { name ->
                assertTrue(name.top >= gap - HAIR, "${name.text} begins above its row: ${name.top}")
                assertTrue(name.top + name.height <= legend.height(2000f, this) + HAIR, "${name.text} ends under it")
            }
        }
    }

    /** A chart with no legend has none in its picture: nothing is drawn and the picture is no taller. */
    @Test
    fun a_legend_of_no_entries_is_nothing() = runComposeUiTest {
        val drawn = drawn()
        val none = PictureLegend(emptyList(), drawn.look, drawn.writing)
        assertEquals(0f, none.height(400f, density))
        assertTrue(steps(none, wide = 400f, top = 200f).isEmpty())
    }

    private companion object {
        const val PICTURE_HEIGHT = 300f
        const val HAIR = 0.01f
    }
}
