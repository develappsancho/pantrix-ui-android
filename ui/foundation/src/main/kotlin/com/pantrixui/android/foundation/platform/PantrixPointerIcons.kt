package com.pantrixui.android.foundation.platform

import androidx.compose.ui.input.pointer.PointerIcon

/**
 * The pointer's shapes for a control that is dragged to make something larger or smaller: the handle between two
 * panes, the end of a table's column, the edge of a panel. Compose's own [PointerIcon] has four shapes, an arrow, a
 * crosshair, a text cursor and a hand, and none of these: this gives Android's own.
 *
 * ```
 * Box(Modifier.pointerHoverIcon(PantrixPointerIcons.ResizeHorizontal).draggable(…))
 * ```
 *
 * They are the system's double arrows, shown under a mouse or a trackpad by `pointerHoverIcon`. A stylus that hovers
 * takes them from `stylusHoverIcon`, and under a finger there is no pointer to shape.
 */
public object PantrixPointerIcons {
    /** Over a control dragged to the side to make something wider or narrower: the handle between two panes. */
    public val ResizeHorizontal: PointerIcon = PointerIcon(android.view.PointerIcon.TYPE_HORIZONTAL_DOUBLE_ARROW)

    /** Over a control dragged up and down to make something taller or shorter: the handle above a pane. */
    public val ResizeVertical: PointerIcon = PointerIcon(android.view.PointerIcon.TYPE_VERTICAL_DOUBLE_ARROW)
}
