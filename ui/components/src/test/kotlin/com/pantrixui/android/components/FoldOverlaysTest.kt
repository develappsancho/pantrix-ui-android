package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommand
import com.pantrixui.android.components.overlay.commandpalette.PantrixCommandPalette
import com.pantrixui.android.components.overlay.common.FoldHalves
import com.pantrixui.android.components.overlay.common.foldHalvesOf
import com.pantrixui.android.components.overlay.dialog.PantrixDialog
import com.pantrixui.android.components.overlay.modal.LocalModalBarGrounds
import com.pantrixui.android.components.overlay.modal.ModalBarGrounds
import com.pantrixui.android.components.overlay.modal.ModalPlacement
import com.pantrixui.android.components.overlay.modal.ModalReach
import com.pantrixui.android.components.overlay.modal.partOf
import com.pantrixui.android.components.overlay.modal.reachOf
import com.pantrixui.android.components.overlay.popover.PantrixPopover
import com.pantrixui.android.components.overlay.popover.PopoverSide
import com.pantrixui.android.components.overlay.sheet.PantrixSheet
import com.pantrixui.android.components.overlay.sheet.SheetEdge
import com.pantrixui.android.components.overlay.sheet.SheetStyle
import com.pantrixui.android.components.overlay.snackbar.PantrixSnackbarHost
import com.pantrixui.android.components.overlay.snackbar.SnackbarDuration
import com.pantrixui.android.components.overlay.snackbar.SnackbarPlacement
import com.pantrixui.android.components.overlay.snackbar.SnackbarStyle
import com.pantrixui.android.components.overlay.snackbar.rememberPantrixSnackbarState
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.LocalPantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixBreakpoints
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.foundation.adaptive.WindowFold
import com.pantrixui.android.foundation.adaptive.WindowPosture
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Overlays on a foldable: each keeps to a half of the fold the window is in two pieces at, and never lies across it;
 * and an overlay opened in a frame takes the frame for its window.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FoldOverlaysTest {
    /** A fold that divides the room gives two halves, each from an edge to the fold's strip. */
    @Test
    fun a_dividing_fold_gives_two_halves() {
        val room = Rect(0f, 0f, 480f, 360f)
        val book = foldHalvesOf(room, listOf(fold(FoldOrientation.Vertical, at = 240f, clear = 10f)))
        assertEquals(Rect(0f, 0f, 230f, 360f), book?.first)
        assertEquals(Rect(250f, 0f, 480f, 360f), book?.second)
        assertEquals(true, book?.upright)
        val table = foldHalvesOf(room, listOf(fold(FoldOrientation.Horizontal, at = 180f, clear = 10f)))
        assertEquals(Rect(0f, 0f, 480f, 170f), table?.first)
        assertEquals(Rect(0f, 190f, 480f, 360f), table?.second)
        assertEquals(false, table?.upright)
    }

    /** A fold opened flat divides nothing, and neither does one outside the room or along its edge. */
    @Test
    fun a_fold_that_divides_nothing_gives_none() {
        val room = Rect(100f, 0f, 400f, 360f)
        assertNull(foldHalvesOf(room, listOf(fold(FoldOrientation.Vertical, at = 240f, separating = false))))
        assertNull(foldHalvesOf(room, listOf(fold(FoldOrientation.Vertical, at = 60f))))
        assertNull(foldHalvesOf(room, listOf(fold(FoldOrientation.Vertical, at = 400f))))
        assertNull(foldHalvesOf(room, emptyList()))
        // An upright fold that only reaches the room's bottom edge from below.
        val below = fold(FoldOrientation.Vertical, at = 240f).let { it.copy(bounds = Rect(240f, 360f, 240f, 800f)) }
        assertNull(foldHalvesOf(room, listOf(below)))
        // Folds lying across, above the room, on its bottom edge, and beside it.
        val tall = Rect(100f, 100f, 400f, 400f)
        assertNull(foldHalvesOf(tall, listOf(fold(FoldOrientation.Horizontal, at = 50f))))
        assertNull(foldHalvesOf(tall, listOf(fold(FoldOrientation.Horizontal, at = 400f))))
        val beside = fold(FoldOrientation.Horizontal, at = 200f).let { it.copy(bounds = Rect(400f, 200f, 900f, 200f)) }
        assertNull(foldHalvesOf(tall, listOf(beside)))
    }

    /** The half a point is in, and the one holding most of a box; nothing on the strip or outside. */
    @Test
    fun a_point_and_a_box_have_a_half() {
        val halves = book()
        assertEquals(halves.second, halves.holding(Offset(300f, 10f)))
        assertEquals(halves.first, halves.holding(Offset(20f, 10f)))
        assertNull(halves.holding(Offset(240f, 10f)))
        assertNull(halves.holding(Offset(500f, 10f)))
        assertEquals(halves.second, halves.holdingMostOf(Rect(200f, 0f, 320f, 40f)))
        assertEquals(halves.first, halves.holdingMostOf(Rect(180f, 0f, 260f, 40f)))
        assertEquals(halves.first, halves.holdingMostOf(Rect(200f, 0f, 280f, 40f)))
        assertNull(halves.holdingMostOf(Rect(232f, 0f, 248f, 40f)))
        // Only touching a half's edge is holding none of it.
        assertNull(halves.holdingMostOf(Rect(230f, 0f, 248f, 40f)))
        // Above a fold that lies across, the half that holds most of it down the room.
        val table = FoldHalves(Rect(0f, 0f, 480f, 170f), Rect(0f, 190f, 480f, 360f), upright = false)
        assertEquals(table.first, table.holdingMostOf(Rect(0f, 100f, 40f, 200f)))
        assertEquals(table.second, table.holdingMostOf(Rect(0f, 150f, 40f, 250f)))
        assertNull(table.holdingMostOf(Rect(0f, 172f, 40f, 188f)))
    }

    /** In a book: the side sheet the end half, everything else the half it was opened from or the start half. */
    @Test
    fun in_a_book_the_half_opened_from_or_the_start() {
        val room = Rect(0f, 0f, 480f, 360f)
        val halves = book()
        val right = Offset(400f, 100f)
        val ltr = LayoutDirection.Ltr
        val rtl = LayoutDirection.Rtl
        assertEquals(halves.second, ModalPlacement.Center.partOf(room, halves, right, ltr))
        assertEquals(halves.first, ModalPlacement.Center.partOf(room, halves, null, ltr))
        assertEquals(halves.second, ModalPlacement.Center.partOf(room, halves, null, rtl))
        assertEquals(halves.first, ModalPlacement.Top.partOf(room, halves, Offset(240f, 10f), ltr))
        assertEquals(halves.second, ModalPlacement.Bottom.partOf(room, halves, right, ltr))
        assertEquals(halves.first, ModalPlacement.BottomUnderStatusBar.partOf(room, halves, null, ltr))
        assertEquals(halves.second, ModalPlacement.End.partOf(room, halves, Offset(20f, 10f), ltr))
        assertEquals(halves.first, ModalPlacement.End.partOf(room, halves, null, rtl))
        assertEquals(room, ModalPlacement.Center.partOf(room, null, right, ltr))
    }

    /** On a table: the palette the upper half, a dialog the half it was opened from or the lower, sheets the lower. */
    @Test
    fun on_a_table_the_palette_above_and_the_sheets_below() {
        val room = Rect(0f, 0f, 480f, 360f)
        val halves = FoldHalves(Rect(0f, 0f, 480f, 170f), Rect(0f, 190f, 480f, 360f), upright = false)
        val above = Offset(100f, 50f)
        val ltr = LayoutDirection.Ltr
        assertEquals(halves.first, ModalPlacement.Top.partOf(room, halves, Offset(100f, 300f), ltr))
        assertEquals(halves.first, ModalPlacement.Center.partOf(room, halves, above, ltr))
        assertEquals(halves.second, ModalPlacement.Center.partOf(room, halves, null, ltr))
        assertEquals(halves.second, ModalPlacement.Bottom.partOf(room, halves, above, ltr))
        assertEquals(halves.second, ModalPlacement.BottomUnderStatusBar.partOf(room, halves, above, ltr))
        assertEquals(halves.second, ModalPlacement.End.partOf(room, halves, above, ltr))
    }

    /** What a part reaches of its window: edges it touches, and none in a frame. */
    @Test
    fun a_part_reaches_the_edges_it_touches() {
        val layer = Size(480f, 360f)
        assertEquals(ModalReach.All, reachOf(Rect(0f, 0f, 480f, 360f), layer, inFrame = false))
        // Half a pixel from an edge is at it: places are whole pixels or halves.
        assertEquals(ModalReach.All, reachOf(Rect(0.5f, 0.5f, 479.5f, 359.5f), layer, inFrame = false))
        // A whole pixel from it is not.
        assertEquals(
            ModalReach(left = false, top = false, right = false, bottom = false),
            reachOf(Rect(1f, 1f, 479f, 359f), layer, inFrame = false)
        )
        assertEquals(
            ModalReach(left = true, top = false, right = true, bottom = true),
            reachOf(Rect(0f, 190f, 480f, 360f), layer, inFrame = false)
        )
        assertEquals(
            ModalReach(left = false, top = true, right = true, bottom = true),
            reachOf(Rect(250.4f, 0f, 480f, 360f), layer, inFrame = false)
        )
        assertEquals(
            ModalReach(left = false, top = false, right = false, bottom = false),
            reachOf(Rect(0f, 0f, 480f, 360f), layer, inFrame = true)
        )
        assertNull(ModalReach.All.sidesNotReached)
        // The insets along the edges not reached are the ones the content is clear of already.
        assertEquals(
            WindowInsetsSides.Bottom,
            ModalReach(left = true, top = true, right = true, bottom = false).sidesNotReached
        )
        assertEquals(
            WindowInsetsSides.Left + WindowInsetsSides.Top,
            ModalReach(left = false, top = false, right = true, bottom = true).sidesNotReached
        )
        assertEquals(
            WindowInsetsSides.Right,
            ModalReach(left = true, top = true, right = false, bottom = true).sidesNotReached
        )
    }

    /** A dialog opened by a press in the end half of a book is in the middle of that half. */
    @Test
    fun a_dialog_opens_in_the_half_it_was_opened_from() = runComposeUiTest {
        var open by mutableStateOf(false)
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            TestTheme {
                Folded(FoldOrientation.Vertical) {
                    PantrixButton(
                        text = "Open",
                        onClick = { open = true },
                        modifier = Modifier.offset(x = 330.dp, y = 40.dp),
                        tagKey = "open"
                    )
                    Dialog(visible = open)
                }
            }
        }
        untilShown()
        onNodeWithTag("Button_open").performClick()
        untilShown()
        val dialog = boundsOf(DIALOG)
        val px = with(density) { 1.dp.toPx() }
        assertTrue(dialog.left >= 250 * px - TOLERANCE && dialog.right <= 480 * px + TOLERANCE, "$dialog")
        assertEquals(365 * px, dialog.center.x, TOLERANCE)
    }

    /** Opened with nothing pressed, a dialog takes the start half of a book, and the lower half of a table. */
    @Test
    fun with_nothing_pressed_the_start_half_or_the_lower() = runComposeUiTest {
        var orientation by mutableStateOf(FoldOrientation.Vertical)
        var direction by mutableStateOf(LayoutDirection.Ltr)
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Folded(orientation) { Dialog(visible = true) }
                }
            }
        }
        untilShown()
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        assertEquals(115 * px, boundsOf(DIALOG).center.x, TOLERANCE)
        direction = LayoutDirection.Rtl
        waitForIdle()
        assertEquals(365 * px, boundsOf(DIALOG).center.x, TOLERANCE)
        direction = LayoutDirection.Ltr
        orientation = FoldOrientation.Horizontal
        waitForIdle()
        assertEquals(275 * px, boundsOf(DIALOG).center.y, TOLERANCE)
        assertEquals(240 * px, boundsOf(DIALOG).center.x, TOLERANCE)
    }

    /** On a table a sheet along the bottom keeps to the lower half, and a full-screen one fills it. */
    @Test
    fun on_a_table_a_sheet_keeps_below_the_fold() = runComposeUiTest {
        var fullScreen by mutableStateOf(false)
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            TestTheme {
                Folded(FoldOrientation.Horizontal) {
                    PantrixSheet(
                        visible = true,
                        onDismissRequest = {},
                        title = "Sort by",
                        fullScreen = fullScreen,
                        tagKey = "sort"
                    ) {
                        PantrixText("Newest first")
                    }
                }
            }
        }
        untilShown()
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        val sheet = boundsOf("Sheet_sort")
        assertEquals(360 * px, sheet.bottom, TOLERANCE)
        assertTrue(sheet.top >= 190 * px - TOLERANCE, "$sheet")
        fullScreen = true
        waitForIdle()
        assertEquals(190 * px, boundsOf("Sheet_sort").top, TOLERANCE)
        assertEquals(360 * px, boundsOf("Sheet_sort").bottom, TOLERANCE)
    }

    /**
     * Over the app's own window, folded like a book, a sheet along the bottom keeps to the start half: beside the
     * navigation bar's handle in the middle of the window, it does not tell the window it stands under it.
     */
    @Test
    fun over_the_app_s_window_a_sheet_in_a_half_is_beside_the_handle() = runComposeUiTest {
        var grounds: ModalBarGrounds? = null
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            val book = with(density) {
                fold(FoldOrientation.Vertical, at = 240.dp.toPx(), clear = 10.dp.toPx(), length = 2000.dp.toPx())
            }
            PantrixTheme(
                window = PantrixWindow(DpSize(480.dp, 360.dp), posture = WindowPosture(listOf(book))),
                motion = PantrixMotion(reduceMotion = true)
            ) {
                PantrixSheet(visible = true, onDismissRequest = {}, title = "Sort by", tagKey = "sort") {
                    grounds = LocalModalBarGrounds.current
                    PantrixText("Newest first")
                }
            }
        }
        untilShown()
        waitForIdle()
        val sheet = boundsOf("Sheet_sort")
        val px = with(density) { 1.dp.toPx() }
        assertTrue(sheet.right <= 230 * px + TOLERANCE, "$sheet")
        assertEquals(Color.Unspecified, grounds?.navigationBar)
    }

    /**
     * In a book a side sheet is the end half: from the fold's strip to the window's end, with no strip of scrim of its
     * own, and as wide as the half where it would be narrower.
     */
    @Test
    fun in_a_book_a_side_sheet_is_the_end_half() = runComposeUiTest {
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            TestTheme {
                Folded(FoldOrientation.Vertical) {
                    PantrixSheet(
                        visible = true,
                        onDismissRequest = {},
                        title = "Details",
                        edge = SheetEdge.End,
                        style = SheetStyle(sideWidth = 120.dp),
                        tagKey = "details"
                    ) {
                        PantrixText("Order 1042")
                    }
                }
            }
        }
        untilShown()
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        val sheet = boundsOf("Sheet_details")
        // The fold is 240dp in, 10dp kept clear each side: the half is wider than the sheet's 120dp.
        assertEquals(250 * px, sheet.left, TOLERANCE)
        assertEquals(480 * px, sheet.right, TOLERANCE)
        assertEquals(0f, sheet.top, TOLERANCE)
        assertEquals(360 * px, sheet.bottom, TOLERANCE)
        // Its surface is the half too, not its own 120dp: the close button at its end is at the window's end.
        assertTrue(boundsOf("SheetClose_details").right > 440 * px, "${boundsOf("SheetClose_details")}")
    }

    /** On a table the command palette is in the upper half, and no taller than it. */
    @Test
    fun on_a_table_the_palette_is_above_the_fold() = runComposeUiTest {
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            TestTheme {
                Folded(FoldOrientation.Horizontal) {
                    PantrixCommandPalette(
                        visible = true,
                        onDismissRequest = {},
                        commands = (1..20).map { PantrixCommand(key = "c$it", label = "Command $it") },
                        onRun = {},
                        tagKey = "c"
                    )
                }
            }
        }
        untilShown()
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        val palette = boundsOf("CommandPalette_c")
        assertTrue(palette.top >= 0f && palette.bottom <= 170 * px + TOLERANCE, "$palette")
    }

    /** A popover beside an anchor near the fold goes to the anchor's other side, and stays in the anchor's half. */
    @Test
    fun an_anchored_overlay_stays_in_its_anchor_s_half() = runComposeUiTest {
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            TestTheme {
                Folded(FoldOrientation.Vertical) {
                    Box(Modifier.offset(x = 180.dp, y = 100.dp)) {
                        PantrixPopover(
                            visible = true,
                            onDismissRequest = {},
                            anchor = { Box(Modifier.size(40.dp).testTag(ANCHOR)) },
                            side = PopoverSide.End,
                            tagKey = "beside"
                        ) {
                            Box(Modifier.size(100.dp, 60.dp))
                        }
                    }
                }
            }
        }
        untilShown()
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        val popover = boundsOf("Popover_beside")
        // End of the anchor would cross the fold at 240dp: it is at the anchor's start instead, in the left half.
        assertTrue(popover.right <= 180 * px + TOLERANCE, "$popover")
        assertTrue(popover.left >= 0f, "$popover")
    }

    /** Over the app's own window, folded like a book, a popover keeps to its anchor's half of the window. */
    @Test
    fun over_the_app_s_window_an_anchored_overlay_keeps_to_its_half() = runComposeUiTest {
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            val book = with(density) {
                fold(FoldOrientation.Vertical, at = 240.dp.toPx(), clear = 10.dp.toPx(), length = 2000.dp.toPx())
            }
            PantrixTheme(
                window = PantrixWindow(DpSize(480.dp, 360.dp), posture = WindowPosture(listOf(book))),
                motion = PantrixMotion(reduceMotion = true)
            ) {
                Box(Modifier.offset(x = 180.dp, y = 100.dp)) {
                    PantrixPopover(
                        visible = true,
                        onDismissRequest = {},
                        anchor = { Box(Modifier.size(40.dp)) },
                        side = PopoverSide.End,
                        tagKey = "beside"
                    ) {
                        Box(Modifier.size(100.dp, 60.dp))
                    }
                }
            }
        }
        untilShown()
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        val popover = boundsOf("Popover_beside")
        assertTrue(popover.right <= 180 * px + TOLERANCE, "$popover")
    }

    /** In a frame with no fold a popover keeps to the frame: at its anchor's start where its end is past the frame. */
    @Test
    fun in_a_frame_an_anchored_overlay_keeps_to_the_frame() = runComposeUiTest {
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            TestTheme {
                PantrixWindowFrame(PantrixWindow(DpSize(300.dp, 360.dp)), Modifier.size(300.dp, 360.dp)) {
                    Box(Modifier.offset(x = 240.dp, y = 100.dp)) {
                        PantrixPopover(
                            visible = true,
                            onDismissRequest = {},
                            anchor = { Box(Modifier.size(40.dp)) },
                            side = PopoverSide.End,
                            tagKey = "framed"
                        ) {
                            Box(Modifier.size(100.dp, 60.dp))
                        }
                    }
                }
            }
        }
        untilShown()
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        val popover = boundsOf("Popover_framed")
        assertTrue(popover.right <= 240 * px + TOLERANCE, "$popover")
    }

    /**
     * A snackbar in the end corner keeps to the end half, as wide as a phone's window as it is; and the fold is found
     * where it crosses the host, wherever the host stands.
     */
    @Test
    fun a_snackbar_in_a_corner_stays_and_the_fold_is_the_host_s() = runComposeUiTest {
        var placement by mutableStateOf(SnackbarPlacement.BottomEnd)
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            TestTheme {
                Folded(FoldOrientation.Vertical) {
                    val snackbars = rememberPantrixSnackbarState()
                    // The host starts 100dp in: the fold, 240dp into the window, is 140dp into it.
                    Box(Modifier.offset(x = 100.dp).size(380.dp, 360.dp)) {
                        PantrixSnackbarHost(snackbars, style = SnackbarStyle(placement = placement))
                    }
                    LaunchedEffect(Unit) {
                        snackbars.show(message = "Saved", duration = SnackbarDuration.UntilDismissed, tagKey = "saved")
                    }
                }
            }
        }
        untilShown()
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        val inTheCorner = boundsOf("Snackbar_saved")
        assertTrue(inTheCorner.left >= 250 * px - TOLERANCE && inTheCorner.right <= 480 * px, "$inTheCorner")
        placement = SnackbarPlacement.BottomCenter
        waitForIdle()
        // The start half of the host: from its start, 100dp in, to the fold's strip at 230dp.
        assertEquals(165 * px, boundsOf("Snackbar_saved").center.x, TOLERANCE)
    }

    /** In a book a snackbar in the middle of the bottom edge is in the middle of the start half. */
    @Test
    fun in_a_book_a_centred_snackbar_keeps_to_the_start_half() = runComposeUiTest {
        var direction by mutableStateOf(LayoutDirection.Ltr)
        lateinit var density: Density
        setContent {
            density = LocalDensity.current
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides direction) {
                    Folded(FoldOrientation.Vertical) {
                        val snackbars = rememberPantrixSnackbarState()
                        Box(Modifier.size(480.dp, 360.dp)) { PantrixSnackbarHost(snackbars) }
                        LaunchedEffect(Unit) {
                            snackbars.show(
                                message = "Saved",
                                duration = SnackbarDuration.UntilDismissed,
                                tagKey = "saved"
                            )
                        }
                    }
                }
            }
        }
        untilShown()
        waitForIdle()
        val px = with(density) { 1.dp.toPx() }
        val snackbar = boundsOf("Snackbar_saved")
        assertTrue(snackbar.right <= 230 * px + TOLERANCE, "$snackbar")
        assertEquals(115 * px, snackbar.center.x, TOLERANCE)
        // Right to left the start half is the right one.
        direction = LayoutDirection.Rtl
        waitForIdle()
        assertEquals(365 * px, boundsOf("Snackbar_saved").center.x, TOLERANCE)
    }

    /**
     * A dialog in a frame drawn at half its size is drawn at half its size, over where the frame is. It is placed as it
     * opens: the next one opened after the frame has changed is placed by the frame as it is then. Its words are
     * short, so that it is as wide as the style's least width: Android measures a text at the size it is drawn at,
     * and a line drawn at half the size is not always half as long.
     */
    @Test
    fun a_frame_drawn_smaller_draws_its_dialog_smaller() = runComposeUiTest {
        var scale by mutableStateOf(1f)
        var open by mutableStateOf(true)
        setContent {
            TestTheme {
                val smaller = Modifier.graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    transformOrigin = TransformOrigin(0f, 0f)
                }
                PantrixWindowFrame(flatWindow(), Modifier.size(480.dp, 360.dp).then(smaller)) {
                    PantrixDialog(
                        visible = open,
                        onDismissRequest = {},
                        title = "Delete?",
                        actions = {},
                        message = "It is gone.",
                        tagKey = "delete"
                    )
                }
            }
        }
        untilShown()
        waitForIdle()
        val whole = boundsOf(DIALOG)
        open = false
        waitForIdle()
        scale = 0.5f
        open = true
        untilShown()
        val half = boundsOf(DIALOG)
        assertEquals(280f, whole.width, 1f, "the style's least width")
        assertEquals(whole.width / 2, half.width, 1f)
        assertEquals(whole.center.x / 2, half.center.x, 1f)
    }

    /** What a dialog holds is told of the frame's window, and not of the pane's room it was opened in. */
    @Test
    fun a_dialog_is_told_of_the_frame_s_window() = runComposeUiTest {
        var told: PantrixWindow? = null
        var toldInAPopover: PantrixWindow? = null
        // Bounds of its own, which the window the dialog is told of keeps.
        val frame = PantrixWindow(DpSize(480.dp, 360.dp), breakpoints = PantrixBreakpoints(medium = 300.dp))
        setContent {
            TestTheme {
                PantrixWindowFrame(frame, Modifier.size(480.dp, 360.dp)) {
                    CompositionLocalProvider(LocalPantrixWindow provides PantrixWindow(DpSize(200.dp, 360.dp))) {
                        PantrixDialog(visible = true, onDismissRequest = {}, title = "Delete", actions = {}) {
                            told = LocalPantrixWindow.current
                        }
                        PantrixPopover(visible = true, onDismissRequest = {}, anchor = { Box(Modifier.size(40.dp)) }) {
                            toldInAPopover = LocalPantrixWindow.current
                        }
                    }
                }
            }
        }
        untilShown()
        waitForIdle()
        assertEquals(frame.size, told?.size)
        assertEquals(frame.breakpoints, told?.breakpoints)
        assertEquals(frame, toldInAPopover)
    }

    @Composable
    private fun Dialog(visible: Boolean) {
        PantrixDialog(
            visible = visible,
            onDismissRequest = {},
            title = "Delete this file?",
            actions = {},
            message = "It is removed from every device.",
            tagKey = "delete"
        )
    }

    /** A 480 by 360dp frame, as [width] wide, held half open with its fold in the middle, 10dp kept clear around it. */
    @Composable
    private fun Folded(
        orientation: FoldOrientation,
        width: Dp = 480.dp,
        content: @Composable () -> Unit
    ) {
        val density = LocalDensity.current
        val window = with(density) {
            val vertical = orientation == FoldOrientation.Vertical
            val at = if (vertical) (width / 2).toPx() else 180.dp.toPx()
            val clear = 10.dp.toPx()
            val across = if (vertical) 360.dp.toPx() else width.toPx()
            val fold = fold(orientation, at, clear, length = across)
            PantrixWindow(DpSize(width, 360.dp), posture = WindowPosture(listOf(fold)))
        }
        PantrixWindowFrame(window, Modifier.size(width, 360.dp)) { Box { content() } }
    }

    private fun flatWindow(): PantrixWindow = PantrixWindow(DpSize(480.dp, 360.dp))

    private fun book(): FoldHalves = FoldHalves(Rect(0f, 0f, 230f, 360f), Rect(250f, 0f, 480f, 360f), upright = true)

    private fun fold(
        orientation: FoldOrientation,
        at: Float,
        clear: Float = 0f,
        length: Float = 1000f,
        separating: Boolean = true
    ): WindowFold {
        val vertical = orientation == FoldOrientation.Vertical
        // A fold in one screen is a line; a hinge between two screens is as wide as the strip it hides.
        val bounds = if (vertical) {
            Rect(at - clear, 0f, at + clear, length)
        } else {
            Rect(0f, at - clear, length, at + clear)
        }
        return WindowFold(
            bounds = bounds,
            orientation = orientation,
            isHalfOpened = true,
            isSeparating = separating,
            isOccluding = clear > 0f
        )
    }

    /** Where the node tagged [tag] is, in the pixels of the window it is drawn in. */
    private fun ComposeUiTest.boundsOf(tag: String): Rect = onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    private companion object {
        const val DIALOG = "Dialog_delete"
        const val ANCHOR = "anchor"
        const val TOLERANCE = 0.5f
    }
}
