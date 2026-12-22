package com.pantrixui.android.components.data.listitem

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.elements.divider.asLineOnAFill
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.takeOrElse
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity
import com.pantrixui.android.foundation.token.typography.TypeRole

/**
 * How tall a [PantrixListItem] is at the least: four steps of one family, which a screen chooses by what the row is
 * for. A row of two or three lines is a step's own taller one.
 */
public enum class ListItemSize {
    /** The densest row: an item of a menu or a dropdown, among others like it. */
    ExtraSmall,

    /** A dense row: a pane's actions, a list read at a glance. */
    Small,

    /** Material 3's own row: what a list item is unless told. */
    Medium,

    /** A tall row: one that leads with a larger mark, or reads a figure. */
    Large
}

/**
 * One [ListItemSize]'s heights: how tall a row of one, two and three lines is at the least. A row is taller where what
 * it holds needs more, as a larger type does, and a row that is pressed is never lower than Android's touch target.
 *
 * The heights are air, and follow the density.
 *
 * @property oneLineHeight The least height of a row of its title alone.
 * @property twoLineHeight The least height of a row of a title and one other line: an overline or a supporting text.
 * @property threeLineHeight The least height of a row of a title, an overline and a supporting text.
 */
@Immutable
public class ListItemSizeStyle(
    public val oneLineHeight: Dp = Dp.Unspecified,
    public val twoLineHeight: Dp = Dp.Unspecified,
    public val threeLineHeight: Dp = Dp.Unspecified
) : PantrixStyle<ListItemSizeStyle> {
    override fun merge(other: ListItemSizeStyle?): ListItemSizeStyle = if (other == null) {
        this
    } else {
        ListItemSizeStyle(
            oneLineHeight = other.oneLineHeight.takeOrElse { oneLineHeight },
            twoLineHeight = other.twoLineHeight.takeOrElse { twoLineHeight },
            threeLineHeight = other.threeLineHeight.takeOrElse { threeLineHeight }
        )
    }

    override fun scaled(scale: Float): ListItemSizeStyle = if (scale == 1f) {
        this
    } else {
        ListItemSizeStyle(
            oneLineHeight = oneLineHeight.scaledForDensity(scale),
            twoLineHeight = twoLineHeight.scaledForDensity(scale),
            threeLineHeight = threeLineHeight.scaledForDensity(scale)
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is ListItemSizeStyle &&
            oneLineHeight == other.oneLineHeight && twoLineHeight == other.twoLineHeight &&
            threeLineHeight == other.threeLineHeight
    }

    override fun hashCode(): Int = arrayOf(oneLineHeight, twoLineHeight, threeLineHeight).contentHashCode()

    override fun toString(): String = "ListItemSizeStyle(oneLineHeight=$oneLineHeight, twoLineHeight=$twoLineHeight, " +
        "threeLineHeight=$threeLineHeight)"
}

/**
 * [PantrixListItem]'s geometry and type: how tall a row of one, two and three lines is at the least at each
 * [ListItemSize], the room around and between what it holds, the corners of its fill and the types it writes in.
 *
 * The [ListItemSize.Medium] rows are Material 3's: 56, 72 and 88dp, 16dp in from the sides, the title in the body
 * type. The other steps are lower and taller, 40, 48 and 64 for a row of one line, the densest as low as its title and
 * its room allow; a row of two lines is 16 taller, of three 32, at every step, and taller still where its lines need
 * more. A row's fill runs to its edges.
 *
 * The heights and the room follow the density. The corners, the chevron and the types do not.
 *
 * @property horizontalPadding The room between the row's sides and what it holds.
 * @property verticalPadding The room over and under what the row holds, where it is taller than the least height.
 * @property gap The room between what leads the row, its text and what ends it.
 * @property shape The corners of the row's fill: none.
 * @property chevronSize The width and height of the chevron at the end of a row that leads on.
 * @property headlineRole The type the title is set in: the body.
 * @property supportingRole The type the supporting text and the trailing text are set in: the label.
 * @property extraSmall [ListItemSize.ExtraSmall]'s heights.
 * @property small [ListItemSize.Small]'s heights.
 * @property medium [ListItemSize.Medium]'s heights.
 * @property large [ListItemSize.Large]'s heights.
 */
@Immutable
public class ListItemStyle(
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val verticalPadding: Dp = Dp.Unspecified,
    public val gap: Dp = Dp.Unspecified,
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val chevronSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val headlineRole: TypeRole? = null,
    public val supportingRole: TypeRole? = null,
    public val extraSmall: ListItemSizeStyle = ListItemSizeStyle(),
    public val small: ListItemSizeStyle = ListItemSizeStyle(),
    public val medium: ListItemSizeStyle = ListItemSizeStyle(),
    public val large: ListItemSizeStyle = ListItemSizeStyle()
) : PantrixStyle<ListItemStyle> {
    override fun merge(other: ListItemStyle?): ListItemStyle = if (other == null) {
        this
    } else {
        ListItemStyle(
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            verticalPadding = other.verticalPadding.takeOrElse { verticalPadding },
            gap = other.gap.takeOrElse { gap },
            shape = other.shape.takeOrElse { shape },
            chevronSize = other.chevronSize.takeOrElse { chevronSize },
            headlineRole = other.headlineRole ?: headlineRole,
            supportingRole = other.supportingRole ?: supportingRole,
            extraSmall = extraSmall.merge(other.extraSmall),
            small = small.merge(other.small),
            medium = medium.merge(other.medium),
            large = large.merge(other.large)
        )
    }

    /** The heights and the room are air, and follow the density. The corners, the chevron and the types do not. */
    override fun scaled(scale: Float): ListItemStyle = if (scale == 1f) {
        this
    } else {
        ListItemStyle(
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            verticalPadding = verticalPadding.scaledForDensity(scale),
            gap = gap.scaledForDensity(scale),
            shape = shape,
            chevronSize = chevronSize,
            headlineRole = headlineRole,
            supportingRole = supportingRole,
            extraSmall = extraSmall.scaled(scale),
            small = small.scaled(scale),
            medium = medium.scaled(scale),
            large = large.scaled(scale)
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is ListItemStyle &&
            horizontalPadding == other.horizontalPadding && verticalPadding == other.verticalPadding &&
            gap == other.gap && shape == other.shape && chevronSize == other.chevronSize &&
            headlineRole == other.headlineRole && supportingRole == other.supportingRole &&
            extraSmall == other.extraSmall && small == other.small && medium == other.medium && large == other.large
    }

    override fun hashCode(): Int = arrayOf(
        horizontalPadding,
        verticalPadding,
        gap,
        shape,
        chevronSize,
        headlineRole,
        supportingRole,
        extraSmall,
        small,
        medium,
        large
    ).contentHashCode()

    override fun toString(): String = "ListItemStyle(horizontalPadding=$horizontalPadding, " +
        "verticalPadding=$verticalPadding, gap=$gap, shape=$shape, chevronSize=$chevronSize, " +
        "headlineRole=$headlineRole, supportingRole=$supportingRole, extraSmall=$extraSmall, small=$small, " +
        "medium=$medium, large=$large)"

    /** The list item's style key: `PantrixTheme.style(ListItemStyle)`. */
    public companion object : PantrixStyleKey<ListItemStyle>("listItem") {
        override val preset: ListItemStyle = ListItemStyle(
            horizontalPadding = 16.dp,
            verticalPadding = 8.dp,
            gap = 16.dp,
            shape = ShapeSpec.Fixed(RectangleShape),
            chevronSize = IconSizeRole.ExtraLarge,
            headlineRole = TypeRole.Body,
            supportingRole = TypeRole.Label,
            extraSmall = rowsOf(40.dp),
            small = rowsOf(48.dp),
            medium = rowsOf(56.dp),
            large = rowsOf(64.dp)
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): ListItemStyle? {
            return if (overrides.hasOverridesFor(name)) {
                ListItemStyle(
                    horizontalPadding = overrides.dimension("listItem.horizontalPadding"),
                    verticalPadding = overrides.dimension("listItem.verticalPadding"),
                    gap = overrides.dimension("listItem.gap"),
                    shape = overrides.shape("listItem.shape"),
                    chevronSize = overrides.iconSize("listItem.chevronSize"),
                    extraSmall = overrides.rowSize("extraSmall"),
                    small = overrides.rowSize("small"),
                    medium = overrides.rowSize("medium"),
                    large = overrides.rowSize("large")
                )
            } else {
                null
            }
        }

        /** A step's rows: one line [oneLine] tall, two lines 16 taller and three 32. */
        private fun rowsOf(oneLine: Dp) = ListItemSizeStyle(
            oneLineHeight = oneLine,
            twoLineHeight = oneLine + 16.dp,
            threeLineHeight = oneLine + 32.dp
        )

        private fun ComponentTokenOverrides.rowSize(size: String) = ListItemSizeStyle(
            oneLineHeight = dimension("listItem.size.$size.oneLineHeight"),
            twoLineHeight = dimension("listItem.size.$size.twoLineHeight"),
            threeLineHeight = dimension("listItem.size.$size.threeLineHeight")
        )
    }
}

/** This style's heights for [size]. */
internal fun ListItemStyle.forSize(size: ListItemSize): ListItemSizeStyle = when (size) {
    ListItemSize.ExtraSmall -> extraSmall
    ListItemSize.Small -> small
    ListItemSize.Medium -> medium
    ListItemSize.Large -> large
}

/**
 * What a [PantrixListItem] is painted with, where it is not the theme's: a colour that is set is used, and one that is
 * left out stays the theme's.
 *
 * ```
 * PantrixListItem(
 *     headline = message.from,
 *     supportingText = message.subject,
 *     selected = message.id == open,
 *     onClick = { open = message.id },
 *     colors = ListItemColors(selectedContainer = brand.container, selectedContent = brand.onContainer)
 * )
 * ```
 *
 * A row has no fill of its own unless [container] is given: it stands on what holds it, and is written in what is
 * written there, the theme's text on the theme's grounds and the colour a fill around it gives on one.
 *
 * @property container The row's own fill: none, by default.
 * @property content The title and the trailing text: the theme's primary text on its grounds, what reads on a fill.
 * @property supportingContent The overline, the supporting text and the chevron: the theme's secondary text on its
 *   grounds, and on a fill [content].
 * @property selectedContainer The fill of a selected row: the primary role's `container`.
 * @property selectedContent What a selected row is written in: what the theme pairs with [selectedContainer].
 * @property divider The line under a row that draws one: the theme's divider on its grounds, a share of [content] on
 *   a fill.
 */
@Immutable
public data class ListItemColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val supportingContent: Color = Color.Unspecified,
    public val selectedContainer: Color = Color.Unspecified,
    public val selectedContent: Color = Color.Unspecified,
    public val divider: Color = Color.Unspecified
)

/** What a row is drawn in: the caller's colours, and the theme's where one is not set. */
@Immutable
internal data class ListItemPaint(
    val container: Color,
    val content: Color,
    val supporting: Color,
    val selectedContainer: Color,
    val selectedContent: Color,
    val disabled: Color,
    val divider: Color,
    val ring: Color,
    val selectedRing: Color
)

/**
 * What a row is drawn in for its state: its fill, its title's colour, the colour of the rest of what it writes and
 * draws, and its focus ring's.
 */
@Immutable
internal data class ListItemLook(
    val fill: Color,
    val ink: Color,
    val quiet: Color,
    val ring: Color
)

/**
 * What a [selected] row, or one that is not, is drawn in where it can be pressed, or not where it is not [enabled]:
 * a row that cannot be pressed is written in the disabled colour, on the fill of its selection. The theme's ring
 * where it has one for the row's fill, and the row's ink where it has none.
 */
internal fun ListItemPaint.lookOf(
    selected: Boolean,
    enabled: Boolean
): ListItemLook {
    val ink = when {
        !enabled -> disabled
        selected -> selectedContent
        else -> content
    }
    val quiet = when {
        !enabled -> disabled
        selected -> selectedContent
        else -> supporting
    }
    return ListItemLook(
        fill = if (selected) selectedContainer else container,
        ink = ink,
        quiet = quiet,
        ring = (if (selected) selectedRing else ring).takeOrElse { ink }
    )
}

/** These colours with the theme's where one is not set, on what the row stands on. */
@Composable
@ReadOnlyComposable
internal fun ListItemColors?.orTheme(): ListItemPaint {
    val theme = PantrixTheme.colors
    val own = this ?: ListItemColors()
    // What a fill around the row writes in, or nothing where the row stands on the theme's grounds.
    val around = LocalPantrixContentColor.current
    val content = own.content.takeOrElse {
        if (own.container.isSpecified) {
            theme.contentOn(own.container, usual = theme.surface, otherwise = theme.textPrimary)
        } else {
            around.takeOrElse { theme.textPrimary }
        }
    }
    val onAGround = (!own.container.isSpecified && !around.isSpecified) ||
        own.container == theme.surface || own.container == theme.background
    val primary = theme.primary
    return ListItemPaint(
        container = own.container.takeOrElse { Color.Transparent },
        content = content,
        supporting = own.supportingContent.takeOrElse { if (onAGround) theme.textSecondary else content },
        selectedContainer = own.selectedContainer.takeOrElse { primary.container },
        selectedContent = own.selectedContent.takeOrElse {
            theme.contentOn(own.selectedContainer, usual = primary.container, otherwise = primary.onContainer)
        },
        disabled = if (onAGround) theme.textDisabled else content.copy(alpha = content.alpha * DISABLED_ON_A_FILL),
        divider = own.divider.takeOrElse { if (onAGround) theme.divider else content.asLineOnAFill() },
        // The theme's ring is a colour for its own grounds and its own fill of a selected row. On a fill of the
        // caller's none is named, and a row's ring is its ink.
        ring = if (onAGround) theme.focusRing else Color.Unspecified,
        selectedRing = if (own.selectedContainer.takeOrElse { primary.container } == primary.container) {
            theme.focusRing
        } else {
            Color.Unspecified
        }
    )
}

/** How much of a row's colour a disabled row keeps on a fill, as a sidebar's and a menu's does. */
private const val DISABLED_ON_A_FILL = 0.38f
