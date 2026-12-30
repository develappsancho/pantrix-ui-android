package com.pantrixui.android.components.container.supportingpane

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
 * [PantrixSupportingPaneScaffold]'s geometry: how wide the supporting pane is beside the main content, how narrow a
 * drag of the handle may make it and the main content, and the handle itself.
 *
 * The gap between the panes follows density, as the layout's gutter it is by default does; the widths and the handle
 * do not. The panes' colours are not part of the style: each pane is drawn by the app, on what it puts in it. Where the
 * supporting pane is shown in a sheet, the sheet's own style draws it.
 */
@Immutable
public class SupportingPaneScaffoldStyle(
    /**
     * How wide the supporting pane is beside the main content until its handle is dragged, and the side sheet it is
     * shown in where there is no room beside: 360dp, a phone's width.
     */
    public val supportingWidth: Dp = Dp.Unspecified,
    /** The narrowest a drag of the handle makes the supporting pane. */
    public val minSupportingWidth: Dp = Dp.Unspecified,
    /**
     * The narrowest the main content is let be beside the supporting pane: a drag of the handle stops where it would
     * be narrower, and a room too narrow for both at their narrowest shows the supporting pane over the main content.
     */
    public val minMainWidth: Dp = Dp.Unspecified,
    /**
     * Between the panes. Unspecified in the preset: the layout's gutter, `PantrixTheme.layout.gutter`, which grows
     * with the window. A brand whose panes meet edge to edge, with a line of their own between them, gives 0dp.
     */
    public val gap: Dp = Dp.Unspecified,
    /** The mark a resizable supporting pane's handle draws in the gap: a short upright bar. */
    public val handleWidth: Dp = Dp.Unspecified,
    /** How tall the handle's upright bar is: [handleWidth] is how thick it is. */
    public val handleHeight: Dp = Dp.Unspecified,
    /**
     * How wide the strip is that a finger, a stylus or a mouse catches the handle by, centred on the gap and over the
     * panes' edges where the gap is narrower: Android's touch target, 48dp.
     */
    public val handleTarget: Dp = Dp.Unspecified,
    /**
     * Which side of the main content the supporting pane stands at: the end, the right in a language read from the
     * left, unless told. A list of what the main content shows, as a chat's conversations, stands at the start. The
     * pane's side sheet comes from that side too, and in the main content's place it slides in from there.
     */
    public val side: SupportingPaneSide? = null,
    /**
     * The narrowest width class of the scaffold's room the supporting pane stands beside the main content in, where
     * the room keeps both at their least: Expanded unless told. A pane a tablet's Medium window keeps beside its main
     * content gives Medium, and one that is to stay over it up to a wide window gives Large. A fold that divides the
     * room stands it beside in a narrower one all the same.
     */
    public val besideFrom: WindowWidthClass? = null
) : PantrixStyle<SupportingPaneScaffoldStyle> {
    override fun merge(other: SupportingPaneScaffoldStyle?): SupportingPaneScaffoldStyle = if (other == null) {
        this
    } else {
        SupportingPaneScaffoldStyle(
            supportingWidth = other.supportingWidth.takeOrElse { supportingWidth },
            minSupportingWidth = other.minSupportingWidth.takeOrElse { minSupportingWidth },
            minMainWidth = other.minMainWidth.takeOrElse { minMainWidth },
            gap = other.gap.takeOrElse { gap },
            handleWidth = other.handleWidth.takeOrElse { handleWidth },
            handleHeight = other.handleHeight.takeOrElse { handleHeight },
            handleTarget = other.handleTarget.takeOrElse { handleTarget },
            side = other.side ?: side,
            besideFrom = other.besideFrom ?: besideFrom
        )
    }

    override fun scaled(scale: Float): SupportingPaneScaffoldStyle = if (scale == 1f) {
        this
    } else {
        SupportingPaneScaffoldStyle(
            supportingWidth = supportingWidth,
            minSupportingWidth = minSupportingWidth,
            minMainWidth = minMainWidth,
            gap = gap.scaledForDensity(scale),
            handleWidth = handleWidth,
            handleHeight = handleHeight,
            handleTarget = handleTarget,
            side = side,
            besideFrom = besideFrom
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is SupportingPaneScaffoldStyle &&
            supportingWidth == other.supportingWidth && minSupportingWidth == other.minSupportingWidth &&
            minMainWidth == other.minMainWidth && gap == other.gap && handleWidth == other.handleWidth &&
            handleHeight == other.handleHeight && handleTarget == other.handleTarget && side == other.side &&
            besideFrom == other.besideFrom
    }

    override fun hashCode(): Int = arrayOf(
        supportingWidth,
        minSupportingWidth,
        minMainWidth,
        gap,
        handleWidth,
        handleHeight,
        handleTarget,
        side,
        besideFrom
    ).contentHashCode()

    override fun toString(): String = "SupportingPaneScaffoldStyle(supportingWidth=$supportingWidth, " +
        "minSupportingWidth=$minSupportingWidth, minMainWidth=$minMainWidth, gap=$gap, handleWidth=$handleWidth, " +
        "handleHeight=$handleHeight, handleTarget=$handleTarget, side=$side, besideFrom=$besideFrom)"

    /** The supporting pane scaffold's style key: `PantrixTheme.style(SupportingPaneScaffoldStyle)`. */
    public companion object : PantrixStyleKey<SupportingPaneScaffoldStyle>("supportingPaneScaffold") {
        // Material 3's supporting pane: 360dp beside the main content, a drag handle of 4 by 48dp caught by a touch
        // target of 48dp. A supporting pane narrower than 240dp no longer holds a line of filters or a comment; main
        // content narrower than 360dp, a phone's width, is no longer read as a page.
        override val preset: SupportingPaneScaffoldStyle = SupportingPaneScaffoldStyle(
            supportingWidth = 360.dp,
            minSupportingWidth = 240.dp,
            minMainWidth = 360.dp,
            handleWidth = 4.dp,
            handleHeight = 48.dp,
            handleTarget = 48.dp,
            side = SupportingPaneSide.End,
            besideFrom = WindowWidthClass.Expanded
        )

        override fun brandOverride(
            overrides: ComponentTokenOverrides
        ): SupportingPaneScaffoldStyle? = if (overrides.hasOverridesFor(name)) {
            SupportingPaneScaffoldStyle(
                supportingWidth = overrides.dimension("supportingPaneScaffold.supportingWidth"),
                minSupportingWidth = overrides.dimension("supportingPaneScaffold.minSupportingWidth"),
                minMainWidth = overrides.dimension("supportingPaneScaffold.minMainWidth"),
                gap = overrides.dimension("supportingPaneScaffold.gap"),
                handleWidth = overrides.dimension("supportingPaneScaffold.handleWidth"),
                handleHeight = overrides.dimension("supportingPaneScaffold.handleHeight"),
                handleTarget = overrides.dimension("supportingPaneScaffold.handleTarget")
            )
        } else {
            null
        }
    }
}

/** Which side of the main content a [PantrixSupportingPaneScaffold]'s supporting pane stands at. */
public enum class SupportingPaneSide {
    /** Before the main content: the left, and the right in a language read from the right. */
    Start,

    /** After the main content: the right, and the left in a language read from the right. */
    End
}
