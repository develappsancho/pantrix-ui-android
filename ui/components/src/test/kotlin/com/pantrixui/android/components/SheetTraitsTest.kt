package com.pantrixui.android.components

import com.pantrixui.android.components.overlay.modal.ModalPlacement
import com.pantrixui.android.components.overlay.sheet.SheetEdge
import com.pantrixui.android.components.overlay.sheet.sheetTraits
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * What a sheet is, of what it was asked to be: some of what a caller may ask for applies along one edge only, or only
 * together with something else. A test scene has no status bar, so whether a sheet reaches under one shows here and
 * on a device, and not in the sheet's own tests.
 */
@RunWith(RobolectricTestRunner::class)
class SheetTraitsTest {
    @Test
    fun a_full_screen_sheet_stays_below_the_status_bar_unless_it_is_asked_to_cover_it() {
        val below = sheetTraits(edge = SheetEdge.Bottom, dismissible = true, fullScreen = true)
        assertFalse(below.underStatusBar)
        assertEquals(ModalPlacement.Bottom, below.placement)

        val under = sheetTraits(edge = SheetEdge.Bottom, dismissible = true, fullScreen = true, coverStatusBar = true)
        assertTrue(under.underStatusBar)
        assertEquals(ModalPlacement.BottomUnderStatusBar, under.placement)
    }

    @Test
    fun covering_the_status_bar_is_for_a_full_screen_sheet_only() {
        val short = sheetTraits(edge = SheetEdge.Bottom, dismissible = true, coverStatusBar = true)
        assertFalse(short.underStatusBar)
        assertEquals(ModalPlacement.Bottom, short.placement)
    }

    /** A side sheet has the one place: it is never half open, full screen or under the status bar as a sheet is. */
    @Test
    fun a_side_sheet_sets_aside_what_is_for_the_bottom_edge() {
        val side = sheetTraits(
            edge = SheetEdge.End,
            dismissible = true,
            halfOpen = true,
            fullScreen = true,
            coverStatusBar = true
        )
        assertFalse(side.halfOpen)
        assertFalse(side.fullScreen)
        assertFalse(side.underStatusBar)
        assertFalse(side.ownDismissAction)
        assertEquals(ModalPlacement.End, side.placement)
        assertTrue(side.fillsTheHeight)
    }

    @Test
    fun a_sheet_can_be_dragged_while_a_drag_can_close_it_or_move_it_between_two_stops() {
        assertTrue(sheetTraits(edge = SheetEdge.Bottom, dismissible = true).draggable)
        assertTrue(sheetTraits(edge = SheetEdge.Bottom, dismissible = false, halfOpen = true).draggable)
        assertFalse(sheetTraits(edge = SheetEdge.Bottom, dismissible = false).draggable)
        assertFalse(sheetTraits(edge = SheetEdge.End, dismissible = false, halfOpen = true).draggable)
    }

    @Test
    fun only_a_side_sheet_that_may_close_has_a_close_button() {
        assertTrue(sheetTraits(edge = SheetEdge.End, dismissible = true).closeButton)
        assertFalse(sheetTraits(edge = SheetEdge.End, dismissible = false).closeButton)
        assertFalse(sheetTraits(edge = SheetEdge.Bottom, dismissible = true).closeButton)
    }
}
