package com.pantrixui.android.components.overlay.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.adaptive.rememberOverlayWindow

/**
 * How an overlay that belongs to a control is shown: beside the control, or as a sheet from the bottom of the window.
 *
 * A popover beside what was pressed suits a window with room around the control, and a pointer. On a phone the same
 * overlay is small under a finger and hides the screen's middle; a sheet from the bottom edge is within the thumb's
 * reach and as wide as the window.
 */
public enum class OverlayPresentation {
    /**
     * A sheet in a narrow window, the `Compact` width class, and a popover in every wider one. The window is the one
     * the overlay is shown over, not the room of a pane it was opened in, and it is asked as the overlay opens: one
     * that is open stays as it is when the window changes, and the next one is shown by the window as it is then.
     */
    Adaptive,

    /** A popover beside the control, in every window. */
    Popover,

    /** A sheet from the bottom edge of the window, in every window. */
    Sheet
}

/**
 * How an overlay asked to be shown so is shown now, a popover or a sheet: [OverlayPresentation.Adaptive] by the
 * width class of the window it is shown over.
 */
@Composable
internal fun OverlayPresentation.inThisWindow(): OverlayPresentation {
    if (this != OverlayPresentation.Adaptive) return this
    val compact = rememberOverlayWindow().window.widthClass == WindowWidthClass.Compact
    return if (compact) OverlayPresentation.Sheet else OverlayPresentation.Popover
}

/**
 * How an overlay asked to be shown so is shown while it is [visible] and while it leaves: as it was asked, or where it
 * was asked to be [OverlayPresentation.Adaptive], as the window was when it opened.
 */
@Composable
internal fun OverlayPresentation.shownAs(visible: Boolean): OverlayPresentation {
    val asItOpened = keptWhileOpen(visible, inThisWindow())
    return if (this == OverlayPresentation.Adaptive) asItOpened else this
}

/**
 * [now] as it was when the overlay last opened: what an overlay is shown as is chosen as it opens, and kept while it
 * is open and while it leaves, whatever [now] becomes meanwhile. A window that changes under an open overlay changes
 * nothing of it; the next opening takes [now] as it is then.
 *
 * @param visible whether the overlay is shown, or asked to be.
 */
@Composable
internal fun <T> keptWhileOpen(
    visible: Boolean,
    now: T
): T {
    val kept = remember { Kept(now) }
    // Plain fields, read in this composition only: the opening is where the choice is made, and nothing composes
    // again for it.
    if (visible && !kept.open) kept.value = now
    kept.open = visible
    return kept.value
}

/** [now] while the overlay is [visible], and what it was last while it was as it leaves. */
@Composable
internal fun <T> lastWhileOpen(
    visible: Boolean,
    now: T
): T {
    val kept = remember { Kept(now) }
    if (visible) kept.value = now
    return kept.value
}

/** What an overlay is shown as, from the moment it opened, and whether it is open. */
private class Kept<T>(var value: T) {
    var open: Boolean = false
}
