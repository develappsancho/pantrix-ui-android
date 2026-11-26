package com.pantrixui.android.components.overlay.sheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.overlay.modal.LocalModalBarGrounds
import com.pantrixui.android.components.overlay.modal.LocalModalReach
import kotlin.math.roundToInt

/**
 * How wide a sheet is and how wide the window it is shown in, in pixels, and where in the window the sheet starts from
 * the left; zero until the sheet has been placed.
 *
 * @property left where the sheet's left edge is: at the end of the window for a side sheet unless told.
 */
@Immutable
internal data class SheetWidths(
    val sheet: Int,
    val window: Int,
    val left: Int = window - sheet
) {
    companion object {
        val Unknown: SheetWidths = SheetWidths(sheet = 0, window = 0)
    }
}

/** Tells [into] how wide this sheet is, and the window it is shown in, and where in it, each time it is placed. */
internal fun Modifier.sheetWidths(into: MutableState<SheetWidths>): Modifier = onPlaced { placed ->
    into.value = SheetWidths(
        sheet = placed.size.width,
        window = placed.findRootCoordinates().size.width,
        left = placed.positionInRoot().x.roundToInt()
    )
}

/**
 * Whether the icons at both ends of the status bar stand on the sheet: it is as wide as its window, but for the
 * [strip] of scrim a side sheet keeps clear at its start. Beside a narrower sheet they stand on the scrim.
 */
internal fun SheetWidths.spanTheStatusBar(strip: Int): Boolean = window > 0 && sheet + strip >= window

/**
 * Whether the handle in the middle of the navigation bar stands on the sheet: the sheet reaches [handleReach] pixels
 * past the middle of its window on both sides. A sheet along the end edge does once it is wide enough; one along the
 * bottom edge, in the middle of it, does unless it keeps to a half of a fold, beside the handle.
 */
internal fun SheetWidths.coverTheNavigationHandle(handleReach: Int): Boolean =
    window > 0 && left <= window / 2 - handleReach && left + sheet >= window / 2 + handleReach

/**
 * Tells the modal's window what the sheet draws under the system bars, for the window to choose the bars' icons by.
 * It says its own fill only for a bar whose icons stand on the sheet, and leaves the other to the app and the scrim:
 *
 * - the status bar's icons are at its two ends, so they stand on a sheet that lies under the bar and is as wide as
 *   the window. A side sheet reaches the top of the window; a sheet along the bottom edge does while it is
 *   [underStatusBar].
 * - the navigation bar's handle is in its middle, where a sheet along the bottom edge is, and a side sheet once it is
 *   wide enough.
 *
 * A sheet that keeps to the lower half of a fold, or to a frame, does not reach the top of the window, and one in a
 * frame not its bottom either ([LocalModalReach]): it stands under no bar there.
 *
 * @param widths how wide the sheet and its window are, read here so that a change composes nothing else again.
 * @param strip the strip of scrim the sheet may keep clear and still count as being as wide as the window.
 */
@Composable
internal fun SheetBarGrounds(
    container: Color,
    bottom: Boolean,
    underStatusBar: Boolean,
    widths: State<SheetWidths>,
    strip: Dp
) {
    val grounds = LocalModalBarGrounds.current ?: return
    val placed = widths.value
    val stripPx = with(LocalDensity.current) { strip.roundToPx() }
    val handleReachPx = with(LocalDensity.current) { NavigationHandleReach.roundToPx() }
    val reach = LocalModalReach.current
    val underTheStatusIcons = reach.top && (!bottom || underStatusBar) && placed.spanTheStatusBar(stripPx)
    // Until it is placed, a sheet along the bottom edge is taken to be in the middle of it, where it nearly always is.
    val coversTheHandle = (bottom && placed.window == 0) || placed.coverTheNavigationHandle(handleReachPx)
    val underTheHandle = reach.bottom && coversTheHandle
    SideEffect {
        grounds.statusBar = if (underTheStatusIcons) container else Color.Unspecified
        grounds.navigationBar = if (underTheHandle) container else Color.Unspecified
    }
}

/**
 * How far to each side of the middle of the navigation bar its handle reaches: Android's gesture handle is 108dp wide
 * on a phone.
 */
internal val NavigationHandleReach: Dp = 54.dp
