package com.pantrixui.android.components

import com.pantrixui.android.components.elements.selection.fairWidths
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * How a segment button's segments and a button group's buttons share a row: equally where they are asked to, each
 * its own width where they fit, and in a room too narrow the short ones whole and the long ones sharing the rest.
 */
@RunWith(RobolectricTestRunner::class)
class FairWidthsTest {
    @Test
    fun equal_parts_share_the_room_and_the_first_ones_take_the_pixels_left_over() {
        assertEquals(listOf(34, 33, 33), fairWidths(listOf(10, 60, 20), room = 100, equal = true))
        assertEquals(listOf(50, 50), fairWidths(listOf(10, 200), room = 100, equal = true))
    }

    @Test
    fun parts_that_fit_and_parts_in_a_room_without_an_end_keep_their_own_width() {
        assertEquals(listOf(10, 60, 20), fairWidths(listOf(10, 60, 20), room = 100, equal = false))
        assertEquals(listOf(10, 60, 20), fairWidths(listOf(10, 60, 20), room = Int.MAX_VALUE, equal = false))
        assertEquals(listOf(10, 60, 20), fairWidths(listOf(10, 60, 20), room = Int.MAX_VALUE, equal = true))
    }

    @Test
    fun in_a_room_too_narrow_the_parts_that_fit_a_share_keep_their_width_and_the_rest_share_what_is_left() {
        assertEquals(listOf(10, 50, 20), fairWidths(listOf(10, 70, 20), room = 80, equal = false))
        assertEquals(listOf(10, 30, 30), fairWidths(listOf(10, 70, 90), room = 70, equal = false))
        assertEquals(listOf(14, 13, 13), fairWidths(listOf(50, 60, 70), room = 40, equal = false))
        // What one keeps leaves a larger share for the rest, in which another may fit.
        assertEquals(listOf(10, 40, 50), fairWidths(listOf(10, 40, 100), room = 100, equal = false))
        // A part exactly as wide as its share is one that fits: it keeps its width, and takes no pixel from the rest.
        assertEquals(listOf(10, 11, 10), fairWidths(listOf(10, 11, 11), room = 31, equal = false))
    }
}
