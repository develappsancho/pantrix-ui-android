package com.pantrixui.android.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.export.Cut
import com.pantrixui.android.components.chart.export.Filled
import com.pantrixui.android.components.chart.export.Flat
import com.pantrixui.android.components.chart.export.LineTo
import com.pantrixui.android.components.chart.export.MoveTo
import com.pantrixui.android.components.chart.export.Restore
import com.pantrixui.android.components.chart.export.Save
import com.pantrixui.android.components.chart.export.Stroked
import com.pantrixui.android.components.chart.export.VectorCanvas
import com.pantrixui.android.components.chart.export.VectorPath
import com.pantrixui.android.components.chart.export.VectorStep
import com.pantrixui.android.components.chart.export.written
import com.pantrixui.android.components.chart.tile.TileArrow
import com.pantrixui.android.components.chart.tile.TileMark
import com.pantrixui.android.components.chart.tile.TileWindow
import com.pantrixui.android.components.chart.tile.cutAt
import com.pantrixui.android.components.chart.tile.drawArrow
import com.pantrixui.android.components.chart.tile.drawMark
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The shapes and the arrows of a chart of rectangles, as a canvas that keeps what is drawn has them: each path
 * step by step, in a box a hundred by fifty at a pixel to a dp.
 */
@RunWith(RobolectricTestRunner::class)
class TileMarksTest {
    private val red = Color(red = 1f, green = 0f, blue = 0f)
    private val blue = Color(red = 0f, green = 0f, blue = 1f)

    private fun kept(draw: DrawScope.() -> Unit): List<VectorStep> {
        val canvas = VectorCanvas()
        CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, canvas, Size(100f, 50f), draw)
        assertEquals(Save to Restore, canvas.steps.first() to canvas.steps.last())
        return canvas.steps.drop(1).dropLast(1)
    }

    /** A look whose grid lines are [grid] wide. */
    private fun look(grid: Dp): ChartLook = PLAIN_LOOK.let { ChartLook(ChartStyle(gridWidth = grid), it.paint, it.tag) }

    /**
     * A shape is filled along its corners, one after another and back to the first, in its colour with as much of
     * its opacity as it has come in by; one with no corners is not drawn.
     */
    @Test
    fun a_shape_is_filled_round_its_corners_as_far_in_as_it_has_come() {
        val outline = listOf(Offset(0f, 0f), Offset(10f, 0f), Offset(10f, 4f), Offset(0f, 4f))
        val steps = kept {
            drawMark(TileMark(outline, red.copy(alpha = 0.8f)), shown = 0.5f)
            drawMark(TileMark(outline, blue), shown = 2f)
            drawMark(TileMark(emptyList(), blue), shown = 1f)
        }
        val half = steps[0] as Filled
        assertEquals("M0 0 L10 0 L10 4 L0 4 Z", half.path.written())
        assertEquals(Flat(red.copy(alpha = 0.4f)), half.ink)
        assertEquals(Flat(blue), (steps[1] as Filled).ink, "no more than all of it")
        assertEquals(2, steps.size, "a shape with no corners")
    }

    /**
     * An arrow is a line along its points to the foot of its head, as wide as the grid's lines and a pixel at the
     * least, and its head a filled triangle with its point at the last point, as long as the arrow's head and as
     * wide, pointing the way the last stretch goes.
     */
    @Test
    fun an_arrow_is_a_line_to_the_foot_of_its_head_and_a_triangle() {
        val arrow = TileArrow(listOf(Offset(10f, 10f), Offset(30f, 10f), Offset(30f, 40f)), head = 6f)
        val thin = kept { drawArrow(arrow, blue, look(0.5.dp)) }
        val line = thin[0] as Stroked
        assertEquals("M10 10 L30 10 L30 34" to blue, line.path.written() to line.color)
        assertEquals(1f, line.width, "a pixel at the least")
        val head = thin[1] as Filled
        assertEquals("M30 40 L27 34 L33 34 Z" to Flat(blue), head.path.written() to head.ink)
        assertEquals(2, thin.size)
        assertEquals(3f, (kept { drawArrow(arrow, blue, look(3.dp)) }[0] as Stroked).width, "as wide as the grid's")
        // An arrow of two points, the way to the left: its line runs from the first to the foot of its head.
        val two = kept { drawArrow(TileArrow(listOf(Offset(40f, 5f), Offset(20f, 5f)), head = 4f), red, look(1.dp)) }
        assertEquals(listOf("M40 5 L24 5", "M20 5 L24 3 L24 7 Z"), two.map { it.pathOf().written() })
    }

    /**
     * The head points the way of the last stretch however short it is; an arrow of one point, or none, is not
     * drawn, and a last stretch of no length draws a head of no size at the point, and no point that is not a
     * number.
     */
    @Test
    fun the_head_follows_a_short_last_stretch() {
        val short = kept {
            drawArrow(TileArrow(listOf(Offset(0f, 0f), Offset(4f, 0f), Offset(4.5f, 0f)), head = 2f), red, look(1.dp))
        }
        assertEquals(LineTo(2.5f, 0f), (short[0] as Stroked).path.steps.last(), "two back from the point")
        val none = kept {
            drawArrow(TileArrow(listOf(Offset(3f, 3f)), head = 2f), red, look(1.dp))
            drawArrow(TileArrow(emptyList(), head = 2f), red, look(1.dp))
        }
        assertTrue(none.isEmpty(), "an arrow of one point: $none")
        val still = kept {
            drawArrow(TileArrow(listOf(Offset(0f, 0f), Offset(6f, 0f), Offset(6f, 0f)), head = 2f), red, look(1.dp))
        }
        // With no way to point, the foot of the head is the point itself.
        assertEquals(LineTo(6f, 0f), still[0].pathOf().steps.last())
        assertEquals(MoveTo(6f, 0f), still[1].pathOf().steps.first())
        assertEquals(2, still.size)
    }

    /**
     * While a part of a chart is in view, what is drawn is cut at the two sides of its window, from the top of the
     * chart to its foot; all of it in view, nothing is cut.
     */
    @Test
    fun a_window_cuts_what_is_drawn_at_its_sides() {
        val box = Rect(10f, 5f, 90f, 40f)
        val cut = kept { cutAt(TileWindow(box, cut = true)) { drawRect(red) } }
        assertEquals("M10 0 L90 0 L90 50 L10 50 Z", cut.filterIsInstance<Cut>().single().path.written())
        val whole = kept { cutAt(TileWindow(box, cut = false)) { drawRect(red) } }
        assertTrue(whole.none { it is Cut }, "nothing cut: $whole")
        assertTrue(kept { cutAt(null) { drawRect(red) } }.none { it is Cut }, "no window")
    }

    /** The path of a line or of a shape. */
    private fun VectorStep.pathOf(): VectorPath = (this as? Stroked)?.path ?: (this as Filled).path
}
