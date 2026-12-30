package com.pantrixui.android.components.navigation.sidebar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.common.disabledOnAFill
import com.pantrixui.android.components.elements.divider.asLineOnAFill
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.takeOrElse
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * [PantrixSidebar]'s geometry: its width as a column and as a rail, its rows at both levels, and the line that says a
 * section's destinations are inside it.
 *
 * The column is 248dp wide: a sidebar that changed its width would move the app's whole layout with it. The rows and
 * the room in them follow the density; the widths, the icons, the indent, the corners, the line and the mark do not.
 * A sidebar's colours are not part of its style: they are the theme's, and [SidebarColors] where a sidebar has its
 * own.
 *
 * @property width How wide the sidebar is as a column, and how wide the column a rail's section opens beside it: 248dp.
 * @property collapsedWidth How wide the sidebar is as a rail of icons: 76dp.
 * @property rowHeight The least height of a top-level row, a destination's or a section's: 44dp. A row is never lower
 *   than Android's touch target.
 * @property childRowHeight The least height of a destination inside a section: 40dp. It is never lower than
 *   Android's touch target either.
 * @property shape The corners of a row's fill: medium.
 * @property horizontalPadding The room between the sidebar's edge and a row's fill, and again between the fill's edge
 *   and what the row holds: 12dp.
 * @property iconSize A row's icon, and a section's chevron: the icon size scale's `lg`.
 * @property collapsedIconSize A row's icon on the rail, where the icon is the row: the icon size scale's `xl`.
 * @property iconGap The room between a row's icon and its label: 12dp.
 * @property childIndent How far a destination inside a section starts in from where its section does: 32dp.
 * @property guideWidth How thick the line down an open section's destinations is: 1dp.
 * @property markerSize How thick the bar on the rail's edge is, beside the row the app is at: 4dp.
 * @property columnMarker Whether the column marks the row the app is at with that bar on its edge too, besides the
 *   row's fill, as a design that draws the bar at both widths does: unspecified in the preset, which is no.
 * @property headerDivider Whether a line parts the header from the rows under it, on the column and on the rail:
 *   unspecified in the preset, which is yes. A design whose header stands over the rows with nothing between them says
 *   no; the lines over the pinned destinations and the footer are not told by it.
 */
@Immutable
public class SidebarStyle(
    public val width: Dp = Dp.Unspecified,
    public val collapsedWidth: Dp = Dp.Unspecified,
    public val rowHeight: Dp = Dp.Unspecified,
    public val childRowHeight: Dp = Dp.Unspecified,
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val collapsedIconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val iconGap: Dp = Dp.Unspecified,
    public val childIndent: Dp = Dp.Unspecified,
    public val guideWidth: Dp = Dp.Unspecified,
    public val markerSize: Dp = Dp.Unspecified,
    public val columnMarker: Boolean? = null,
    public val headerDivider: Boolean? = null
) : PantrixStyle<SidebarStyle> {
    override fun merge(other: SidebarStyle?): SidebarStyle {
        return if (other == null) {
            this
        } else {
            SidebarStyle(
                width = other.width.takeOrElse { width },
                collapsedWidth = other.collapsedWidth.takeOrElse { collapsedWidth },
                rowHeight = other.rowHeight.takeOrElse { rowHeight },
                childRowHeight = other.childRowHeight.takeOrElse { childRowHeight },
                shape = other.shape.takeOrElse { shape },
                horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
                iconSize = other.iconSize.takeOrElse { iconSize },
                collapsedIconSize = other.collapsedIconSize.takeOrElse { collapsedIconSize },
                iconGap = other.iconGap.takeOrElse { iconGap },
                childIndent = other.childIndent.takeOrElse { childIndent },
                guideWidth = other.guideWidth.takeOrElse { guideWidth },
                markerSize = other.markerSize.takeOrElse { markerSize },
                columnMarker = other.columnMarker ?: columnMarker,
                headerDivider = other.headerDivider ?: headerDivider
            )
        }
    }

    /** The rows and the room in them are air, and follow the density. The rest stays as it is. */
    override fun scaled(scale: Float): SidebarStyle = if (scale == 1f) {
        this
    } else {
        SidebarStyle(
            width = width,
            collapsedWidth = collapsedWidth,
            rowHeight = rowHeight.scaledForDensity(scale),
            childRowHeight = childRowHeight.scaledForDensity(scale),
            shape = shape,
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            iconSize = iconSize,
            collapsedIconSize = collapsedIconSize,
            iconGap = iconGap.scaledForDensity(scale),
            childIndent = childIndent,
            guideWidth = guideWidth,
            markerSize = markerSize,
            columnMarker = columnMarker,
            headerDivider = headerDivider
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is SidebarStyle && fields().contentEquals(other.fields())
    }

    override fun hashCode(): Int = fields().contentHashCode()

    /** Every field of the style, in their order: what two styles are compared and hashed by. */
    private fun fields(): Array<Any?> = arrayOf(
        width,
        collapsedWidth,
        rowHeight,
        childRowHeight,
        shape,
        horizontalPadding,
        iconSize,
        collapsedIconSize,
        iconGap,
        childIndent,
        guideWidth,
        markerSize,
        columnMarker,
        headerDivider
    )

    override fun toString(): String = "SidebarStyle(width=$width, collapsedWidth=$collapsedWidth, " +
        "rowHeight=$rowHeight, childRowHeight=$childRowHeight, shape=$shape, " +
        "horizontalPadding=$horizontalPadding, iconSize=$iconSize, collapsedIconSize=$collapsedIconSize, " +
        "iconGap=$iconGap, childIndent=$childIndent, guideWidth=$guideWidth, markerSize=$markerSize, " +
        "columnMarker=$columnMarker, headerDivider=$headerDivider)"

    /** The sidebar's style key: `PantrixTheme.style(SidebarStyle)`. */
    public companion object : PantrixStyleKey<SidebarStyle>("sidebar") {
        override val preset: SidebarStyle = SidebarStyle(
            width = 248.dp,
            collapsedWidth = 76.dp,
            rowHeight = 44.dp,
            childRowHeight = 40.dp,
            shape = ShapeRole.Medium,
            horizontalPadding = 12.dp,
            iconSize = IconSizeRole.Large,
            collapsedIconSize = IconSizeRole.ExtraLarge,
            iconGap = 12.dp,
            childIndent = 32.dp,
            guideWidth = 1.dp,
            markerSize = 4.dp
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): SidebarStyle? {
            return if (overrides.hasOverridesFor(name)) {
                SidebarStyle(
                    width = overrides.dimension("sidebar.width"),
                    collapsedWidth = overrides.dimension("sidebar.collapsedWidth"),
                    rowHeight = overrides.dimension("sidebar.rowHeight"),
                    childRowHeight = overrides.dimension("sidebar.childRowHeight"),
                    shape = overrides.shape("sidebar.shape"),
                    horizontalPadding = overrides.dimension("sidebar.horizontalPadding"),
                    iconSize = overrides.iconSize("sidebar.iconSize"),
                    collapsedIconSize = overrides.iconSize("sidebar.collapsedIconSize"),
                    iconGap = overrides.dimension("sidebar.iconGap"),
                    childIndent = overrides.dimension("sidebar.childIndent"),
                    guideWidth = overrides.dimension("sidebar.guideWidth"),
                    markerSize = overrides.dimension("sidebar.markerSize"),
                    columnMarker = overrides.flag("sidebar.columnMarker"),
                    headerDivider = overrides.flag("sidebar.headerDivider")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What a [PantrixSidebar] is painted with, for a sidebar that does not take the theme's colours: a colour that is set
 * is used, and one that is left out stays the theme's.
 *
 * ```
 * // The current destination in the success role, the rest as the theme has it.
 * PantrixSidebar(…, colors = SidebarColors(selectedContainer = PantrixTheme.colors.success.container))
 * ```
 *
 * A [container] given here that is one of the theme's role colours brings the colour the theme pairs with it for the
 * rows, unless [content] is given too, and a [selectedContainer] brings its pair for the current destination, unless
 * [selectedContent] is given. A fill no role has does not: what reads on it is the caller's to give.
 *
 * @property container The sidebar's fill. The theme's `surface`.
 * @property content A section's icon and name, and what the header and the footer hold where they give no colour of
 *   their own. The theme's `textPrimary`. A destination that is not the current one, and a section's chevron, are the
 *   theme's `textSecondary` on the theme's own fill, and this colour on a fill of the caller's.
 * @property selectedContainer The fill behind the current destination. The primary role's `container`.
 * @property selectedContent The current destination's icon and label: the colour that reads on [selectedContainer].
 *   The primary role's `onContainer`.
 * @property divider The lines between the header, the groups, the pinned destinations and the footer, the line down
 *   an open section's destinations, and the edge of what a rail's section opens. The theme's `divider` on the theme's
 *   own grounds. On a fill, where that line would not read, a share of [content]: the edge a subtle button has.
 * @property marker The bar on the rail's edge beside the row the app is at. The primary role's `color` on the theme's
 *   own fill, and [content] on a fill of the caller's.
 */
@Immutable
public data class SidebarColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val selectedContainer: Color = Color.Unspecified,
    public val selectedContent: Color = Color.Unspecified,
    public val divider: Color = Color.Unspecified,
    public val marker: Color = Color.Unspecified
)

/**
 * What a sidebar and its rows are drawn in: the caller's colours, the theme's where one is not set, and what follows
 * from them.
 *
 * @property quiet A destination that is not the current one, and a section's chevron.
 * @property disabled A row that cannot be pressed.
 * @property slots What the header and the footer are given for what they hold: none on the theme's own grounds,
 *   where a text and an icon have their own colours, and [content] on a fill or where the caller gave one.
 * @property disabledContainer The fill of a current destination that cannot be pressed, and [disabledContent] what
 *   is drawn on it: the theme's disabled pair, whatever the sidebar's own colours are.
 * @property marker The bar on the rail's edge beside the row the app is at.
 */
@Immutable
internal data class SidebarPaint(
    val container: Color,
    val content: Color,
    val quiet: Color,
    val selectedContainer: Color,
    val selectedContent: Color,
    val disabled: Color,
    val divider: Color,
    val slots: Color,
    val disabledContainer: Color,
    val disabledContent: Color,
    val marker: Color,
    val ring: Color,
    val selectedRing: Color
) {
    /**
     * The focus ring inside a row that is filled with [fill] and written in [ink]: the theme's ring on the theme's
     * own colours, which it was chosen for, and on a fill of the caller's the row's own ink, which reads there.
     */
    fun ringOn(
        fill: Color,
        ink: Color
    ): Color = (if (fill == Color.Transparent) ring else selectedRing).takeOrElse { ink }

    /**
     * A destination's fill and what is drawn on it. [current] is where the app is, and [enabled] whether the
     * destination can be pressed: one that cannot has the theme's disabled colours whatever the sidebar's own are.
     */
    fun destination(
        current: Boolean,
        enabled: Boolean
    ): Pair<Color, Color> = when {
        current && enabled -> selectedContainer to selectedContent
        current -> disabledContainer to disabledContent
        enabled -> Color.Transparent to quiet
        else -> Color.Transparent to disabled
    }
}

/** These colours with the theme's where one is not set: what a sidebar is drawn in. */
@Composable
@ReadOnlyComposable
internal fun SidebarColors?.orTheme(): SidebarPaint {
    val theme = PantrixTheme.colors
    val own = this ?: SidebarColors()
    // On a fill the caller gave, what the theme pairs with it; a text's own colour on the theme's grounds, and on a
    // fill no role has.
    val content = own.content.takeOrElse {
        theme.contentOn(own.container, usual = theme.surface, otherwise = theme.textPrimary)
    }
    // The theme writes a second and a disabled text for its own grounds alone. On another fill both are told by the
    // rows' own colour: the one in it, the other in a share of it.
    val onAGround = !own.container.isSpecified || own.container == theme.surface || own.container == theme.background
    val primary = theme.primary
    return SidebarPaint(
        container = own.container.takeOrElse { theme.surface },
        content = content,
        quiet = if (onAGround) theme.textSecondary else content,
        selectedContainer = own.selectedContainer.takeOrElse { primary.container },
        selectedContent = own.selectedContent.takeOrElse {
            theme.contentOn(own.selectedContainer, usual = primary.container, otherwise = primary.onContainer)
        },
        disabled = if (onAGround) theme.textDisabled else content.disabledOnAFill(),
        // The theme draws its line for its own grounds too. On a fill the lines are told by what is written there.
        divider = own.divider.takeOrElse { if (onAGround) theme.divider else content.asLineOnAFill() },
        slots = if (onAGround && !own.content.isSpecified) Color.Unspecified else content,
        disabledContainer = theme.disabledContainer,
        disabledContent = theme.disabledContent,
        // The brand's own colour reads on the theme's grounds. On another fill nothing says that it does, and the
        // rows' colour is there to read.
        marker = own.marker.takeOrElse { if (onAGround) primary.color else content },
        // The theme's ring is a colour for the theme's grounds and for its own fill of the current row. Elsewhere
        // none is named here, and a row's ring is its ink.
        ring = if (onAGround) theme.focusRing else Color.Unspecified,
        selectedRing = if (onAGround && own.selectedContainer.takeOrElse { primary.container } == primary.container) {
            theme.focusRing
        } else {
            Color.Unspecified
        }
    )
}
