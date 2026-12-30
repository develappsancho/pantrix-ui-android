package com.pantrixui.android.components.container.listdetail

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.adaptive.WindowWidthClass
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * [PantrixListDetailScaffold]'s geometry: how wide the list and the extra pane are beside the detail, how narrow a
 * drag of the handle may make the list and the detail, and the handle itself.
 *
 * The gap between the panes follows density, as the layout's gutter it is by default does; the widths and the handle
 * do not. The panes' colours are not part of the style: each pane is drawn by the app, on what it puts in it.
 */
@Immutable
public class ListDetailScaffoldStyle(
    /** How wide the list is beside the detail until its handle is dragged: 360dp, a phone's width. */
    public val listWidth: Dp = Dp.Unspecified,
    /** The narrowest a drag of the handle makes the list. */
    public val minListWidth: Dp = Dp.Unspecified,
    /**
     * The narrowest the detail is let be beside the list: a drag of the handle stops where the detail would be
     * narrower, and so does a list width set on the state.
     */
    public val minDetailWidth: Dp = Dp.Unspecified,
    /** How wide the extra pane is beside the detail, where there is room for three panes. */
    public val extraWidth: Dp = Dp.Unspecified,
    /**
     * Between the panes. Unspecified in the preset: the layout's gutter, `PantrixTheme.layout.gutter`, which grows
     * with the window. A brand whose panes meet edge to edge, with a line of their own between them, gives 0dp.
     */
    public val gap: Dp = Dp.Unspecified,
    /** The mark a resizable list's handle draws in the gap: a short upright bar. */
    public val handleWidth: Dp = Dp.Unspecified,
    /** How tall the handle's upright bar is: [handleWidth] is how thick it is. */
    public val handleHeight: Dp = Dp.Unspecified,
    /**
     * How wide the strip is that a finger, a stylus or a mouse catches the handle by, centred on the gap and over the
     * panes' edges where the gap is narrower: Android's touch target, 48dp.
     */
    public val handleTarget: Dp = Dp.Unspecified,
    /**
     * The narrowest width class of the scaffold's room the list and the detail stand side by side in, where the room
     * keeps both at their least: Expanded unless told. A list a tablet's Medium window keeps beside its detail gives
     * Medium, and one that is to stand alone up to a wide window gives Large. A fold in the room stands the two side by
     * side in a narrower one all the same, and the extra pane stands beside them from Large on at the earliest.
     */
    public val besideFrom: WindowWidthClass? = null
) : PantrixStyle<ListDetailScaffoldStyle> {
    override fun merge(other: ListDetailScaffoldStyle?): ListDetailScaffoldStyle = if (other == null) {
        this
    } else {
        ListDetailScaffoldStyle(
            listWidth = other.listWidth.takeOrElse { listWidth },
            minListWidth = other.minListWidth.takeOrElse { minListWidth },
            minDetailWidth = other.minDetailWidth.takeOrElse { minDetailWidth },
            extraWidth = other.extraWidth.takeOrElse { extraWidth },
            gap = other.gap.takeOrElse { gap },
            handleWidth = other.handleWidth.takeOrElse { handleWidth },
            handleHeight = other.handleHeight.takeOrElse { handleHeight },
            handleTarget = other.handleTarget.takeOrElse { handleTarget },
            besideFrom = other.besideFrom ?: besideFrom
        )
    }

    override fun scaled(scale: Float): ListDetailScaffoldStyle = if (scale == 1f) {
        this
    } else {
        ListDetailScaffoldStyle(
            listWidth = listWidth,
            minListWidth = minListWidth,
            minDetailWidth = minDetailWidth,
            extraWidth = extraWidth,
            gap = gap.scaledForDensity(scale),
            handleWidth = handleWidth,
            handleHeight = handleHeight,
            handleTarget = handleTarget,
            besideFrom = besideFrom
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is ListDetailScaffoldStyle &&
            listWidth == other.listWidth && minListWidth == other.minListWidth &&
            minDetailWidth == other.minDetailWidth && extraWidth == other.extraWidth && gap == other.gap &&
            handleWidth == other.handleWidth && handleHeight == other.handleHeight &&
            handleTarget == other.handleTarget && besideFrom == other.besideFrom
    }

    override fun hashCode(): Int = arrayOf(
        listWidth,
        minListWidth,
        minDetailWidth,
        extraWidth,
        gap,
        handleWidth,
        handleHeight,
        handleTarget,
        besideFrom
    ).contentHashCode()

    override fun toString(): String = "ListDetailScaffoldStyle(listWidth=$listWidth, minListWidth=$minListWidth, " +
        "minDetailWidth=$minDetailWidth, extraWidth=$extraWidth, gap=$gap, handleWidth=$handleWidth, " +
        "handleHeight=$handleHeight, handleTarget=$handleTarget, besideFrom=$besideFrom)"

    /** The list-detail scaffold's style key: `PantrixTheme.style(ListDetailScaffoldStyle)`. */
    public companion object : PantrixStyleKey<ListDetailScaffoldStyle>("listDetailScaffold") {
        // Material 3's adaptive panes: a list and an extra pane of 360dp, and a drag handle of 4 by 48dp caught by a
        // touch target of 48dp. A list narrower than 240dp no longer shows a line of text and its date; a detail
        // narrower than 320dp, a phone's narrowest, no longer shows what was opened.
        override val preset: ListDetailScaffoldStyle = ListDetailScaffoldStyle(
            listWidth = 360.dp,
            minListWidth = 240.dp,
            minDetailWidth = 320.dp,
            extraWidth = 360.dp,
            handleWidth = 4.dp,
            handleHeight = 48.dp,
            handleTarget = 48.dp,
            besideFrom = WindowWidthClass.Expanded
        )

        override fun brandOverride(
            overrides: ComponentTokenOverrides
        ): ListDetailScaffoldStyle? = if (overrides.hasOverridesFor(name)) {
            ListDetailScaffoldStyle(
                listWidth = overrides.dimension("listDetailScaffold.listWidth"),
                minListWidth = overrides.dimension("listDetailScaffold.minListWidth"),
                minDetailWidth = overrides.dimension("listDetailScaffold.minDetailWidth"),
                extraWidth = overrides.dimension("listDetailScaffold.extraWidth"),
                gap = overrides.dimension("listDetailScaffold.gap"),
                handleWidth = overrides.dimension("listDetailScaffold.handleWidth"),
                handleHeight = overrides.dimension("listDetailScaffold.handleHeight"),
                handleTarget = overrides.dimension("listDetailScaffold.handleTarget")
            )
        } else {
            null
        }
    }
}
