package com.pantrixui.android.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.pantrixui.android.components.chart.common.bandRect
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** Where a band stands in a row: a status tracker's block and a sparkline's bar. */
@RunWith(RobolectricTestRunner::class)
class BandRectTest {
    private val size = Size(100f, 20f)

    /** A band stands in its even share of the row, half a gap in from each side, and is as tall as the row. */
    @Test
    fun a_band_stands_in_its_share_of_the_row_half_a_gap_in() {
        assertEquals(Rect(Offset(26f, 0f), Size(23f, 20f)), bandRect(1, 4, size, gap = 2f, rtl = false))
        assertEquals(Rect(Offset(1f, 0f), Size(23f, 20f)), bandRect(0, 4, size, gap = 2f, rtl = false))
        assertEquals(Rect(Offset(0f, 0f), Size(100f, 20f)), bandRect(0, 1, size, gap = 0f, rtl = false))
    }

    /** In a row laid out from the right the first band stands at the right, and the others before it. */
    @Test
    fun the_first_band_stands_at_the_right_in_a_row_from_the_right() {
        assertEquals(Rect(Offset(76f, 0f), Size(23f, 20f)), bandRect(0, 4, size, gap = 2f, rtl = true))
        assertEquals(Rect(Offset(51f, 0f), Size(23f, 20f)), bandRect(1, 4, size, gap = 2f, rtl = true))
        assertEquals(Rect(Offset(1f, 0f), Size(23f, 20f)), bandRect(3, 4, size, gap = 2f, rtl = true))
    }

    /** A gap as wide as a band is cut to a quarter of the band's share: a row of very many keeps most of each. */
    @Test
    fun a_gap_is_no_more_than_a_quarter_of_a_band_s_share() {
        val narrow = bandRect(0, 50, size, gap = 2f, rtl = false)
        assertEquals(listOf(0.25f, 1.5f), listOf(narrow.left, narrow.width))
        // Where the gap is just the quarter, it is kept whole.
        val even = bandRect(0, 10, size, gap = 2.5f, rtl = false)
        assertEquals(listOf(1.25f, 7.5f), listOf(even.left, even.width))
    }
}
