package com.pantrixui.android.components.date.common

import androidx.compose.runtime.Composable
import com.pantrixui.android.components.overlay.common.keptWhileOpen
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.adaptive.rememberOverlayWindow

/**
 * What a date control opens what it shows in, a field's calendar or an elastic date picker's panels. A sheet and a
 * dialog stand over a scrim, and none of them has a title over what it holds.
 */
public enum class DatePickerPresentation {
    /** A popover beside the part that was pressed: under a field's box, or beside a part of an elastic date picker. */
    Popover,

    /** A sheet from the window's edge, with no title over what it holds. */
    Sheet,

    /** A dialog in the middle of the window, over a scrim, as wide as what it holds and with no title over it. */
    Dialog,

    /**
     * A sheet in a narrow window, the `Compact` width class, within the thumb's reach on a phone, and a popover in
     * every wider one. The window is the one the control's overlay is shown over, and it is asked as the picker opens:
     * one that is open stays as it is when the window changes.
     */
    Adaptive
}

/**
 * How a picker asked to open so opens while it is [visible] and while it leaves: as it was asked, or where it was
 * asked to be [DatePickerPresentation.Adaptive], as the window was when it opened.
 */
@Composable
internal fun DatePickerPresentation.shownAs(visible: Boolean): DatePickerPresentation {
    val asItOpened = keptWhileOpen(visible, inThisWindow())
    return if (this == DatePickerPresentation.Adaptive) asItOpened else this
}

/** How a picker asked to open so opens now: [DatePickerPresentation.Adaptive] by the width class of its window. */
@Composable
internal fun DatePickerPresentation.inThisWindow(): DatePickerPresentation {
    if (this != DatePickerPresentation.Adaptive) return this
    val compact = rememberOverlayWindow().window.widthClass == WindowWidthClass.Compact
    return if (compact) DatePickerPresentation.Sheet else DatePickerPresentation.Popover
}
