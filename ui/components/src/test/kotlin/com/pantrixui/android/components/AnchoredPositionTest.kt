package com.pantrixui.android.components

import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.components.overlay.anchored.AnchoredPositionProvider
import com.pantrixui.android.components.overlay.anchored.Beside
import com.pantrixui.android.components.overlay.anchored.LeastBeside
import com.pantrixui.android.components.overlay.anchored.roomBeside
import com.pantrixui.android.components.overlay.popover.PopoverAlignment
import com.pantrixui.android.components.overlay.popover.PopoverSide
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Where an anchored overlay lands, in pixels, without a window to draw it in: beside its anchor with a gap between
 * them, on the other side where it has no room, slid inside where it has room on neither, lined up as it is asked
 * along the other axis, and always a margin inside the room the window has for it. And which side of its anchor an
 * overlay is kept on by the room there, whatever its size.
 *
 * The window is 400 by 800, or 800 by 600 where an overlay sits beside its anchor: neither is square, so that an
 * overlay lined up along the wrong axis lands somewhere else. The room is all of the window unless a test covers a
 * part; the overlay is 120 by 60, the gap and the margin 8.
 */
@RunWith(RobolectricTestRunner::class)
class AnchoredPositionTest {
    @Test
    fun it_sits_below_its_anchor_with_the_gap_between_them() {
        // Centred on the anchor: 100 + (100 - 120) / 2; below it: 140 + the gap.
        assertEquals(IntOffset(90, 148), place(PopoverSide.Bottom))
    }

    @Test
    fun it_sits_above_its_anchor_when_that_is_the_side_asked_for() {
        // 100 - the gap - 60.
        assertEquals(IntOffset(90, 32), place(PopoverSide.Top))
    }

    @Test
    fun it_takes_the_other_side_where_the_window_has_no_room() {
        val nearTheBottom = IntRect(left = 100, top = 740, right = 200, bottom = 780)
        // 780 + 8 + 60 runs past the window's 800 less the margin, so it goes above: 740 - 8 - 60.
        assertEquals(672, place(PopoverSide.Bottom, anchor = nearTheBottom).y)
        val nearTheTop = IntRect(left = 100, top = 20, right = 200, bottom = 60)
        // 20 - 8 - 60 is above the window, so it goes below: 60 + 8.
        assertEquals(68, place(PopoverSide.Top, anchor = nearTheTop).y)
    }

    /** Exactly a margin from the edge still fits; a pixel closer does not. */
    @Test
    fun it_fits_while_it_keeps_the_margin_and_not_a_pixel_closer() {
        // Below, it ends at 724 + 8 + 60 = 792: the window's 800 less the margin.
        val justFits = IntRect(left = 100, top = 684, right = 200, bottom = 724)
        assertEquals(732, place(PopoverSide.Bottom, anchor = justFits).y)
        val aPixelLower = IntRect(left = 100, top = 685, right = 200, bottom = 725)
        assertEquals(617, place(PopoverSide.Bottom, anchor = aPixelLower).y)
        // Above, it starts at 76 - 8 - 60 = 8: the margin.
        val justFitsAbove = IntRect(left = 100, top = 76, right = 200, bottom = 116)
        assertEquals(8, place(PopoverSide.Top, anchor = justFitsAbove).y)
        val aPixelHigher = IntRect(left = 100, top = 75, right = 200, bottom = 115)
        assertEquals(123, place(PopoverSide.Top, anchor = aPixelHigher).y)
    }

    @Test
    fun with_room_on_neither_side_it_keeps_the_side_asked_for_and_slides_inside_the_window() {
        val tall = IntSize(120, 780)
        // 780 tall in a window of 800: below, it sits as low as the margin allows, 800 - 8 - 780.
        assertEquals(12, place(PopoverSide.Bottom, content = tall).y)
        // Above, it would start above the window: it starts at the margin.
        assertEquals(8, place(PopoverSide.Top, content = tall).y)
    }

    /** It starts at the first margin and runs past the other: its start, where a text begins, stays in view. */
    @Test
    fun an_overlay_longer_than_the_window_starts_at_the_margin() {
        val tooTall = IntSize(120, 900)
        assertEquals(8, place(PopoverSide.Bottom, content = tooTall).y)
        val tooWide = IntSize(500, 60)
        assertEquals(8, place(PopoverSide.Bottom, content = tooWide).x)
        assertEquals(8, place(PopoverSide.End, content = tooWide).x)
    }

    @Test
    fun the_start_side_is_the_left_in_a_left_to_right_layout_and_the_right_in_a_right_to_left_one() {
        // Left of the anchor: 300 - 8 - 120. Right of it: 400 + 8.
        assertEquals(172, place(PopoverSide.Start, anchor = MIDDLE, window = WIDE).x)
        assertEquals(408, place(PopoverSide.Start, anchor = MIDDLE, window = WIDE, direction = LayoutDirection.Rtl).x)
        assertEquals(408, place(PopoverSide.End, anchor = MIDDLE, window = WIDE).x)
        assertEquals(172, place(PopoverSide.End, anchor = MIDDLE, window = WIDE, direction = LayoutDirection.Rtl).x)
    }

    @Test
    fun beside_its_anchor_it_takes_the_other_side_where_the_window_has_no_room() {
        val atTheEnd = IntRect(left = 700, top = 100, right = 760, bottom = 140)
        // 760 + 8 + 120 runs past the window's 800: it goes to the left, 700 - 8 - 120.
        assertEquals(572, place(PopoverSide.End, anchor = atTheEnd, window = WIDE).x)
        val atTheStart = IntRect(left = 40, top = 100, right = 100, bottom = 140)
        // 40 - 8 - 120 is left of the window: it goes to the right, 100 + 8.
        assertEquals(108, place(PopoverSide.Start, anchor = atTheStart, window = WIDE).x)
    }

    @Test
    fun it_lines_up_with_the_anchor_s_start_or_end_edge() {
        assertEquals(100, place(PopoverSide.Bottom, alignment = PopoverAlignment.Start).x)
        // The anchor's right edge less the overlay: 200 - 120.
        assertEquals(80, place(PopoverSide.Bottom, alignment = PopoverAlignment.End).x)
        // In a right-to-left layout the start edge is the anchor's right one, and the end edge its left.
        val rtl = LayoutDirection.Rtl
        assertEquals(80, place(PopoverSide.Bottom, alignment = PopoverAlignment.Start, direction = rtl).x)
        assertEquals(100, place(PopoverSide.Bottom, alignment = PopoverAlignment.End, direction = rtl).x)
        assertEquals(90, place(PopoverSide.Bottom, alignment = PopoverAlignment.Center, direction = rtl).x)
    }

    /** Beside an anchor the start is the top and the end the bottom, in either layout direction. */
    @Test
    fun beside_its_anchor_it_lines_up_with_the_anchor_s_top_or_bottom_edge() {
        val anchor = IntRect(left = 300, top = 300, right = 400, bottom = 400)
        LayoutDirection.entries.forEach { direction ->
            fun y(alignment: PopoverAlignment): Int =
                place(PopoverSide.End, anchor = anchor, alignment = alignment, direction = direction, window = WIDE).y
            assertEquals(300, y(PopoverAlignment.Start), "its top, $direction")
            // In the middle of the anchor: 300 + (100 - 60) / 2.
            assertEquals(320, y(PopoverAlignment.Center), "its middle, $direction")
            // The anchor's bottom edge less the overlay: 400 - 60.
            assertEquals(340, y(PopoverAlignment.End), "its bottom, $direction")
        }
    }

    @Test
    fun it_keeps_the_margin_from_the_window_s_edges() {
        val atTheEnd = IntRect(left = 340, top = 100, right = 400, bottom = 140)
        // Centred it would start at 340 + (60 - 120) / 2 = 310 and end past 400: it slides to 400 - 8 - 120.
        assertEquals(272, place(PopoverSide.Bottom, anchor = atTheEnd).x)
        val atTheStart = IntRect(left = 0, top = 100, right = 60, bottom = 140)
        // Centred it would start left of the window: it slides to the margin.
        assertEquals(8, place(PopoverSide.Bottom, anchor = atTheStart).x)
        val atTheTop = IntRect(left = 300, top = 0, right = 400, bottom = 40)
        assertEquals(8, place(PopoverSide.End, anchor = atTheTop, window = WIDE).y)
        val atTheBottom = IntRect(left = 300, top = 560, right = 400, bottom = 600)
        // The wide window's height less the margin and the overlay: 600 - 8 - 60.
        assertEquals(532, place(PopoverSide.End, anchor = atTheBottom, window = WIDE).y)
    }

    /**
     * The room is what the system bars, a cutout and the keyboard leave of the window. An overlay that would fit in
     * the window and not in the room takes the other side, and one lined up past the room's edge slides inside it.
     */
    @Test
    fun it_stays_inside_the_room_the_window_has_for_it() {
        // A status bar of 60 at the top and a keyboard of 300 at the bottom: the room is 60 to 500.
        val room = IntRect(left = 0, top = 60, right = 400, bottom = 500)
        val underTheBar = IntRect(left = 100, top = 130, right = 200, bottom = 170)
        // Above, it would start at 130 - 8 - 60 = 62: in the window, and closer than a margin to the bar.
        assertEquals(62, place(PopoverSide.Top, anchor = underTheBar).y)
        assertEquals(178, place(PopoverSide.Top, anchor = underTheBar, room = room).y)
        val overTheKeyboard = IntRect(left = 100, top = 400, right = 200, bottom = 440)
        // Below, it would end at 440 + 8 + 60 = 508: in the window, and under the keyboard.
        assertEquals(448, place(PopoverSide.Bottom, anchor = overTheKeyboard).y)
        assertEquals(332, place(PopoverSide.Bottom, anchor = overTheKeyboard, room = room).y)
        val atTheKeyboard = IntRect(left = 100, top = 460, right = 200, bottom = 500)
        // Beside its anchor it is lined up in the same room: in its middle it would end at 510, so it slides up to
        // 500 - 8 - 60.
        assertEquals(450, place(PopoverSide.End, anchor = atTheKeyboard).y)
        assertEquals(432, place(PopoverSide.End, anchor = atTheKeyboard, room = room).y)
    }

    @Test
    fun it_keeps_the_margin_from_the_room_s_sides() {
        // A cutout of 40 at the left and a bar of 50 at the right, as a phone on its side has: the room is 40 to 750.
        val room = IntRect(left = 40, top = 0, right = 750, bottom = 600)
        val atTheLeft = IntRect(left = 40, top = 100, right = 100, bottom = 140)
        assertEquals(48, place(PopoverSide.Bottom, anchor = atTheLeft, window = WIDE, room = room).x)
        val atTheRight = IntRect(left = 690, top = 100, right = 750, bottom = 140)
        // 750 - 8 - 120.
        assertEquals(622, place(PopoverSide.Bottom, anchor = atTheRight, window = WIDE, room = room).x)
        // To the right of it, the overlay would end at 750 + 8 + 120: past the room, so it goes to the left.
        assertEquals(562, place(PopoverSide.End, anchor = atTheRight, window = WIDE, room = room).x)
        // And to the left of the other, it would start at 40 - 8 - 120: so it goes to the right.
        assertEquals(108, place(PopoverSide.Start, anchor = atTheLeft, window = WIDE, room = room).x)
    }

    /** With room on neither side of a room that does not start at the window's corner, it slides inside the room. */
    @Test
    fun with_room_on_neither_side_it_slides_inside_the_room() {
        val room = IntRect(left = 40, top = 60, right = 360, bottom = 500)
        val tall = IntSize(120, 400)
        // As low as the margin allows, 500 - 8 - 400, and no higher than the bar's margin, 68.
        assertEquals(92, place(PopoverSide.Bottom, content = tall, room = room).y)
        assertEquals(68, place(PopoverSide.Top, content = tall, room = room).y)
        val tooTall = IntSize(120, 600)
        assertEquals(68, place(PopoverSide.Bottom, content = tooTall, room = room).y)
        val wide = IntSize(300, 60)
        // Centred on the anchor it would start at 0: it starts a margin after the room's left edge.
        assertEquals(48, place(PopoverSide.Bottom, content = wide, room = room).x)
        // Centred on an anchor at the room's other side, it ends a margin before that side: 360 - 8 - 300.
        val atTheRight = IntRect(left = 300, top = 100, right = 360, bottom = 140)
        assertEquals(52, place(PopoverSide.Bottom, anchor = atTheRight, content = wide, room = room).x)
        // And one wider than the room starts at the margin there too.
        assertEquals(48, place(PopoverSide.Bottom, anchor = atTheRight, content = IntSize(390, 60), room = room).x)
    }

    /**
     * An overlay that keeps its side does not take the other where it does not fit: it slides inside the room, over
     * its anchor, on either axis. Where it fits it is where any overlay is.
     */
    @Test
    fun an_overlay_that_keeps_its_side_slides_inside_the_room_and_does_not_take_the_other() {
        val nearTheBottom = IntRect(left = 100, top = 740, right = 200, bottom = 780)
        // Under it there is no room for 60, and above it there is: 740 - 8 - 60.
        assertEquals(672, place(PopoverSide.Bottom, anchor = nearTheBottom).y)
        // Kept under it, it is as low as the margin allows: 800 - 8 - 60.
        assertEquals(732, place(PopoverSide.Bottom, anchor = nearTheBottom, keepsItsSide = true).y)
        val nearTheTop = IntRect(left = 100, top = 20, right = 200, bottom = 60)
        assertEquals(68, place(PopoverSide.Top, anchor = nearTheTop).y)
        assertEquals(8, place(PopoverSide.Top, anchor = nearTheTop, keepsItsSide = true).y)
        val atTheEnd = IntRect(left = 700, top = 100, right = 760, bottom = 140)
        // 800 - 8 - 120.
        assertEquals(672, place(PopoverSide.End, anchor = atTheEnd, window = WIDE, keepsItsSide = true).x)

        assertEquals(148, place(PopoverSide.Bottom, keepsItsSide = true).y)
        assertEquals(32, place(PopoverSide.Top, keepsItsSide = true).y)
    }

    /**
     * An overlay that is not beside its anchor yet goes under it while the room there, the gap and the margin left
     * out, holds what it takes to take a side: though there is more room above. With less than that under the
     * anchor it goes above it, and where neither side holds as much it is beside its anchor on neither.
     */
    @Test
    fun an_overlay_opens_under_its_anchor_while_the_room_there_holds_the_least_it_may_be() {
        val window = IntRect(left = 0, top = 0, right = WINDOW.width, bottom = WINDOW.height)
        val low = IntRect(left = 100, top = 500, right = 200, bottom = 540)

        // What it takes to stay is not asked of one that is on no side yet.
        fun opens(least: Int): Beside? =
            roomBeside(low, window, clear = GAP + MARGIN, LeastBeside(least, toStay = 1), wasUnder = null)
        // Under it: 800 - 540, less the gap and the margin. Above it there are 484.
        assertEquals(Beside(height = 244, under = true), opens(least = 244))
        assertEquals(Beside(height = 484, under = false), opens(least = 245))
        assertEquals(Beside(height = 484, under = false), opens(least = 484))
        assertEquals(null, opens(least = 485))
    }

    /** The room is counted inside what the window has for it: under a bar at its top, and above a keyboard. */
    @Test
    fun the_room_beside_an_anchor_is_counted_inside_the_room_the_window_has() {
        val room = IntRect(left = 0, top = 50, right = 400, bottom = 600)
        val low = IntRect(left = 100, top = 500, right = 200, bottom = 540)

        fun opens(least: Int): Beside? =
            roomBeside(low, room, clear = GAP + MARGIN, LeastBeside(least, toStay = least), wasUnder = null)
        // Under it: 600 - 540 - 16. Above it: 500 - 50 - 16.
        assertEquals(Beside(height = 44, under = true), opens(least = 44))
        assertEquals(Beside(height = 434, under = false), opens(least = 45))
        assertEquals(null, opens(least = 435))
    }

    /**
     * Once it is under its anchor an overlay stays there while the room holds what it takes to stay, which is less
     * than it took to open there: a keyboard that comes up makes it shorter where it is. With less than that it goes
     * above its anchor, for as little.
     */
    @Test
    fun an_overlay_under_its_anchor_stays_there_while_the_room_holds_what_it_takes_to_stay() {
        val least = LeastBeside(toTakeASide = 200, toStay = 60)
        val anchor = IntRect(left = 100, top = 300, right = 200, bottom = 340)

        // The room ends where a keyboard starts: under the anchor there is that less 340 and the 16 kept clear.
        fun stands(
            keyboardAt: Int,
            wasUnder: Boolean?
        ): Beside? {
            val room = IntRect(left = 0, top = 0, right = WINDOW.width, bottom = keyboardAt)
            return roomBeside(anchor, room, clear = GAP + MARGIN, least, wasUnder)
        }
        // 416 - 356 = 60 under it: too little to open there, and enough to stay. Above it there are 284.
        assertEquals(Beside(height = 284, under = false), stands(keyboardAt = 416, wasUnder = null))
        assertEquals(Beside(height = 60, under = true), stands(keyboardAt = 416, wasUnder = true))
        // A pixel less, and it goes above its anchor.
        assertEquals(Beside(height = 284, under = false), stands(keyboardAt = 415, wasUnder = true))
    }

    /**
     * Above its anchor an overlay stays there while that room holds what it takes to stay, though the room under
     * the anchor has come to hold all it takes to open there. With less above, it goes under its anchor for as
     * little; and with too little on both sides it is beside its anchor no more.
     */
    @Test
    fun an_overlay_above_its_anchor_stays_there_though_there_is_room_under_it_again() {
        val least = LeastBeside(toTakeASide = 200, toStay = 60)
        val window = IntRect(left = 0, top = 0, right = WINDOW.width, bottom = WINDOW.height)

        // Above an anchor there is its top less the 16 kept clear, and under one 40 tall the rest less 16 again.
        fun stands(
            anchorTop: Int,
            wasUnder: Boolean?,
            room: IntRect = window
        ): Beside? {
            val anchor = IntRect(left = 100, top = anchorTop, right = 200, bottom = anchorTop + 40)
            return roomBeside(anchor, room, clear = GAP + MARGIN, least, wasUnder)
        }
        // 60 above it and 668 under it: one that is above stays, and one that is on no side opens under it.
        assertEquals(Beside(height = 60, under = false), stands(anchorTop = 76, wasUnder = false))
        assertEquals(Beside(height = 668, under = true), stands(anchorTop = 76, wasUnder = null))
        // A pixel less above, and it goes under its anchor.
        assertEquals(Beside(height = 669, under = true), stands(anchorTop = 75, wasUnder = false))
        // In a room 150 tall there are 59 above an anchor at 75 and 19 under it: neither side is enough to stay.
        val short = IntRect(left = 0, top = 0, right = WINDOW.width, bottom = 150)
        assertEquals(null, stands(anchorTop = 75, wasUnder = false, room = short))
        assertEquals(null, stands(anchorTop = 75, wasUnder = true, room = short))
        // And with 60 under an anchor at 34, where 18 are above it, one that was above goes under it for as little.
        assertEquals(Beside(height = 60, under = true), stands(anchorTop = 34, wasUnder = false, room = short))
    }

    /**
     * What it takes to stay counts for no more than what it takes to take a side: an overlay that opened on a side
     * is not sent from it by the same room the moment after.
     */
    @Test
    fun what_it_takes_to_stay_is_never_more_than_what_it_takes_to_take_a_side() {
        val least = LeastBeside(toTakeASide = 100, toStay = 300)
        val window = IntRect(left = 0, top = 0, right = WINDOW.width, bottom = WINDOW.height)
        val low = IntRect(left = 100, top = 500, right = 200, bottom = 540)
        // Under it there are 244: more than the 100 to open there, and less than the 300 asked to stay.
        val opened = roomBeside(low, window, clear = GAP + MARGIN, least, wasUnder = null)
        assertEquals(Beside(height = 244, under = true), opened)
        assertEquals(opened, roomBeside(low, window, clear = GAP + MARGIN, least, wasUnder = true))
    }

    /**
     * The room and the anchor are told on the screen, and the place is handed back in the platform's terms, those of
     * the bounds it tells of what the popup is composed in: in a window whose corner is at 100, 50 on the screen, the
     * window's pixels.
     */
    @Test
    fun a_place_worked_out_on_the_screen_is_handed_back_in_the_window_s_pixels() {
        val corner = IntOffset(100, 50)
        val onScreen = ANCHOR.translate(corner)
        val provider = AnchoredPositionProvider(
            side = PopoverSide.Bottom,
            alignment = PopoverAlignment.Center,
            gap = GAP,
            margin = MARGIN,
            room = IntRect(corner, WINDOW),
            anchor = { onScreen },
            layer = { corner }
        )
        // At the window's corner, where the platform tells nought: as in a window at the screen's corner.
        val composedAtTheCorner = IntRect(IntOffset.Zero, IntSize.Zero)
        val placed = provider.calculatePosition(composedAtTheCorner, UNTOLD, LayoutDirection.Ltr, CONTENT)
        assertEquals(IntOffset(90, 148), placed)
    }

    /**
     * A popup in a popup on Android is told on the screen where what it is composed in stands, and placed by the
     * screen: the list of a field in a popover, whose window is not the app's. Its place is the screen's then, and
     * not the popover window's.
     */
    @Test
    fun a_popup_told_the_screen_s_terms_is_placed_on_the_screen() {
        // The popover's window has its corner at 40, 300 on the screen, and the field stands at 20, 60 in it.
        val field = IntRect(left = 60, top = 360, right = 160, bottom = 400)
        val composedIn = IntOffset(60, 360)
        val provider = AnchoredPositionProvider(
            side = PopoverSide.Bottom,
            alignment = PopoverAlignment.Center,
            gap = GAP,
            margin = MARGIN,
            room = IntRect(IntOffset.Zero, WINDOW),
            anchor = { field },
            layer = { composedIn }
        )
        val told = IntRect(composedIn, IntSize(100, 40))
        // Centred on the field, 60 + (100 - 120) / 2, and under it, 400 + the gap.
        assertEquals(IntOffset(50, 408), provider.calculatePosition(told, UNTOLD, LayoutDirection.Ltr, CONTENT))
    }

    /**
     * An overlay that grows while it is open takes the side that has the room for it at its tallest, and is there still
     * once it has grown. Where neither side has that room it is placed as it is, by its own size.
     */
    @Test
    fun an_overlay_that_grows_opens_where_it_will_have_its_room() {
        val low = IntRect(left = 100, top = 600, right = 200, bottom = 640)
        val tall = IntSize(CONTENT.width, 400)
        assertEquals(648, place(PopoverSide.Bottom, low).y)
        assertEquals(600 - GAP - CONTENT.height, place(PopoverSide.Bottom, low, tallest = tall.height).y)
        assertEquals(600 - GAP - tall.height, place(PopoverSide.Bottom, low, content = tall, tallest = tall.height).y)
        assertEquals(148, place(PopoverSide.Bottom, tallest = tall.height).y)
        assertEquals(148, place(PopoverSide.Top, tallest = tall.height).y)
        assertEquals(648, place(PopoverSide.Bottom, low, tallest = 700).y)
    }

    @Suppress("LongParameterList") // One for each thing a place is counted from.
    private fun place(
        side: PopoverSide,
        anchor: IntRect = ANCHOR,
        alignment: PopoverAlignment = PopoverAlignment.Center,
        direction: LayoutDirection = LayoutDirection.Ltr,
        window: IntSize = WINDOW,
        content: IntSize = CONTENT,
        room: IntRect = IntRect(left = 0, top = 0, right = window.width, bottom = window.height),
        keepsItsSide: Boolean = false,
        tallest: Int = 0
    ): IntOffset = AnchoredPositionProvider(side, alignment, GAP, MARGIN, room, keepsItsSide, tallest)
        .calculatePosition(anchor, UNTOLD, direction, content)

    private companion object {
        val WINDOW = IntSize(400, 800)
        val WIDE = IntSize(800, 600)
        val ANCHOR = IntRect(left = 100, top = 100, right = 200, bottom = 140)
        val MIDDLE = IntRect(left = 300, top = 100, right = 400, bottom = 140)
        val CONTENT = IntSize(120, 60)

        /** The size a platform's popup tells, which is not asked: the room is what the overlay is placed in. */
        val UNTOLD = IntSize(1, 1)
        const val GAP = 8
        const val MARGIN = 8
    }
}
