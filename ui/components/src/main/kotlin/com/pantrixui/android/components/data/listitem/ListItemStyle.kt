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
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity
import com.pantrixui.android.foundation.token.typography.TypeRole

/**
 * [PantrixListItem]'s geometry and type: how tall a row of one, two and three lines is at the least, the room around
 * and between what it holds, the corners of its fill and the types it writes in.
 *
 * The rows are Material 3's: 56, 72 and 88dp, 16dp in from the sides, the title in the body type. A row is taller
 * where what it holds needs more, as a larger type does. Its fill runs to the row's edges.
 *
 * The heights and the room follow the density. The corners, the chevron and the types do not.
 *
 * @property oneLineHeight The least height of a row of its title alone.
 * @property twoLineHeight The least height of a row of a title and one other line: an overline or a supporting text.
 * @property threeLineHeight The least height of a row of a title, an overline and a supporting text.
 * @property horizontalPadding The room between the row's sides and what it holds.
 * @property verticalPadding The room over and under what the row holds, where it is taller than the least height.
 * @property gap The room between what leads the row, its text and what ends it.
 * @property shape The corners of the row's fill: none.
 * @property chevronSize The width and height of the chevron at the end of a row that leads on.
 * @property headlineRole The type the title is set in: the body.
 * @property supportingRole The type the supporting text and the trailing text are set in: the label.
 */
@Immutable
public class ListItemStyle(
    public val oneLineHeight: Dp = Dp.Unspecified,
    public val twoLineHeight: Dp = Dp.Unspecified,
    public val threeLineHeight: Dp = Dp.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val verticalPadding: Dp = Dp.Unspecified,
    public val gap: Dp = Dp.Unspecified,
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val chevronSize: Dp = Dp.Unspecified,
    public val headlineRole: TypeRole? = null,
    public val supportingRole: TypeRole? = null
) : PantrixStyle<ListItemStyle> {
    override fun merge(other: ListItemStyle?): ListItemStyle = if (other == null) {
        this
    } else {
        ListItemStyle(
            oneLineHeight = other.oneLineHeight.takeOrElse { oneLineHeight },
            twoLineHeight = other.twoLineHeight.takeOrElse { twoLineHeight },
            threeLineHeight = other.threeLineHeight.takeOrElse { threeLineHeight },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            verticalPadding = other.verticalPadding.takeOrElse { verticalPadding },
            gap = other.gap.takeOrElse { gap },
            shape = other.shape.takeOrElse { shape },
            chevronSize = other.chevronSize.takeOrElse { chevronSize },
            headlineRole = other.headlineRole ?: headlineRole,
            supportingRole = other.supportingRole ?: supportingRole
        )
    }

    /** The heights and the room are air, and follow the density. The corners, the chevron and the types do not. */
    override fun scaled(scale: Float): ListItemStyle = if (scale == 1f) {
        this
    } else {
        ListItemStyle(
            oneLineHeight = oneLineHeight.scaledForDensity(scale),
            twoLineHeight = twoLineHeight.scaledForDensity(scale),
            threeLineHeight = threeLineHeight.scaledForDensity(scale),
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            verticalPadding = verticalPadding.scaledForDensity(scale),
            gap = gap.scaledForDensity(scale),
            shape = shape,
            chevronSize = chevronSize,
            headlineRole = headlineRole,
            supportingRole = supportingRole
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is ListItemStyle &&
            oneLineHeight == other.oneLineHeight && twoLineHeight == other.twoLineHeight &&
            threeLineHeight == other.threeLineHeight && horizontalPadding == other.horizontalPadding &&
            verticalPadding == other.verticalPadding && gap == other.gap && shape == other.shape &&
            chevronSize == other.chevronSize && headlineRole == other.headlineRole &&
            supportingRole == other.supportingRole
    }

    override fun hashCode(): Int = arrayOf(
        oneLineHeight,
        twoLineHeight,
        threeLineHeight,
        horizontalPadding,
        verticalPadding,
        gap,
        shape,
        chevronSize,
        headlineRole,
        supportingRole
    ).contentHashCode()

    override fun toString(): String = "ListItemStyle(oneLineHeight=$oneLineHeight, twoLineHeight=$twoLineHeight, " +
        "threeLineHeight=$threeLineHeight, horizontalPadding=$horizontalPadding, verticalPadding=$verticalPadding, " +
        "gap=$gap, shape=$shape, chevronSize=$chevronSize, headlineRole=$headlineRole, supportingRole=$supportingRole)"

    /** The list item's style key: `PantrixTheme.style(ListItemStyle)`. */
    public companion object : PantrixStyleKey<ListItemStyle>("listItem") {
        override val preset: ListItemStyle = ListItemStyle(
            oneLineHeight = 56.dp,
            twoLineHeight = 72.dp,
            threeLineHeight = 88.dp,
            horizontalPadding = 16.dp,
            verticalPadding = 8.dp,
            gap = 16.dp,
            shape = ShapeSpec.Fixed(RectangleShape),
            chevronSize = 24.dp,
            headlineRole = TypeRole.Body,
            supportingRole = TypeRole.Label
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): ListItemStyle? {
            return if (overrides.hasOverridesFor(name)) {
                ListItemStyle(
                    oneLineHeight = overrides.dimension("listItem.oneLineHeight"),
                    twoLineHeight = overrides.dimension("listItem.twoLineHeight"),
                    threeLineHeight = overrides.dimension("listItem.threeLineHeight"),
                    horizontalPadding = overrides.dimension("listItem.horizontalPadding"),
                    verticalPadding = overrides.dimension("listItem.verticalPadding"),
                    gap = overrides.dimension("listItem.gap"),
                    shape = overrides.shape("listItem.shape"),
                    chevronSize = overrides.dimension("listItem.chevronSize")
                )
            } else {
                null
            }
        }
    }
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
