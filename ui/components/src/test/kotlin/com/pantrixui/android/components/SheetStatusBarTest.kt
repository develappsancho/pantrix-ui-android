package com.pantrixui.android.components

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.overlay.sheet.statusBarOverlap
import com.pantrixui.android.components.overlay.sheet.topCornerScale
import com.pantrixui.android.components.overlay.sheet.withSquareBottom
import com.pantrixui.android.components.overlay.sheet.withSquareEnd
import com.pantrixui.android.components.overlay.sheet.withTopCornersScaled
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * Where a sheet that fills the whole window keeps its header, and how round its top corners are, from how far below
 * its fully open place it is and how tall the status bar is. A test scene has no status bar, so the sheet's own tests
 * cannot show this part; a device can. And which corners a sheet keeps round along each edge.
 */
@RunWith(RobolectricTestRunner::class)
class SheetStatusBarTest {
    @Test
    fun fully_open_the_header_keeps_clear_of_the_whole_status_bar() {
        assertEquals(STATUS_BAR, statusBarOverlap(offset = 0f, topInset = STATUS_BAR))
    }

    @Test
    fun partly_under_the_bar_the_header_keeps_clear_of_the_part_the_sheet_lies_under() {
        assertEquals(50, statusBarOverlap(offset = 30f, topInset = STATUS_BAR))
    }

    @Test
    fun below_the_bar_or_without_one_the_header_keeps_nothing_clear() {
        assertEquals(0, statusBarOverlap(offset = STATUS_BAR.toFloat(), topInset = STATUS_BAR))
        assertEquals(0, statusBarOverlap(offset = 400f, topInset = STATUS_BAR))
        assertEquals(0, statusBarOverlap(offset = 0f, topInset = 0))
    }

    @Test
    fun the_top_corners_square_off_as_the_sheet_slides_under_the_bar() {
        assertEquals(1f, topCornerScale(offset = 400f, topInset = STATUS_BAR))
        assertEquals(1f, topCornerScale(offset = STATUS_BAR.toFloat(), topInset = STATUS_BAR))
        assertEquals(0.5f, topCornerScale(offset = 40f, topInset = STATUS_BAR))
        assertEquals(0f, topCornerScale(offset = 0f, topInset = STATUS_BAR))
    }

    @Test
    fun without_a_status_bar_the_corners_square_off_only_at_the_top() {
        assertEquals(1f, topCornerScale(offset = 1f, topInset = 0))
        assertEquals(0f, topCornerScale(offset = 0f, topInset = 0))
    }

    @Test
    fun the_corners_change_in_a_few_steps_so_that_a_drag_rarely_composes_the_sheet_again() {
        val scales = (0..STATUS_BAR).map { topCornerScale(offset = it.toFloat(), topInset = STATUS_BAR) }.distinct()
        assertTrue(scales.size <= MAX_SCALES, "${scales.size} scales: $scales")
    }

    @Test
    fun scaling_the_top_corners_keeps_the_bottom_ones() {
        val shape = RoundedCornerShape(16.dp).withTopCornersScaled(0.5f) as CornerBasedShape
        assertEquals(listOf(8f, 8f, 16f, 16f), shape.corners())
        val square = RoundedCornerShape(16.dp).withTopCornersScaled(0f) as CornerBasedShape
        assertEquals(listOf(0f, 0f, 16f, 16f), square.corners())
    }

    @Test
    fun at_full_scale_the_shape_is_the_same_shape() {
        val shape = RoundedCornerShape(16.dp)
        assertSame(shape, shape.withTopCornersScaled(1f))
    }

    /** The corners at the window's edge are square: the bottom two along the bottom edge, the end two along the end. */
    @Test
    fun a_sheet_keeps_round_the_corners_that_face_the_app() {
        val bottom = RoundedCornerShape(16.dp).withSquareBottom() as CornerBasedShape
        assertEquals(listOf(16f, 16f, 0f, 0f), bottom.corners())
        val end = RoundedCornerShape(16.dp).withSquareEnd() as CornerBasedShape
        assertEquals(listOf(16f, 0f, 16f, 0f), end.corners())
    }

    @Test
    fun a_shape_without_corners_stays_as_it_is() {
        assertSame(RectangleShape, RectangleShape.withSquareBottom())
        assertSame(RectangleShape, RectangleShape.withSquareEnd())
        assertSame(RectangleShape, RectangleShape.withTopCornersScaled(0.5f))
    }
}

/** The four corners in pixels: top start, top end, bottom start, bottom end. */
private fun CornerBasedShape.corners(): List<Float> {
    val size = Size(100f, 100f)
    val density = Density(1f)
    return listOf(topStart, topEnd, bottomStart, bottomEnd).map { it.toPx(size, density) }
}

private const val STATUS_BAR = 80
private const val MAX_SCALES = 17
