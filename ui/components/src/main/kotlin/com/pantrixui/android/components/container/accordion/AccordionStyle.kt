package com.pantrixui.android.components.container.accordion

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.elements.divider.asLineOnAFill
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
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
 * [PantrixAccordion]'s geometry: the room in a section's header and around what the header opens, and the edge.
 *
 * A header is a row of a list: Material 3's one-line list item, 56dp tall with 16dp at its sides. The corners are
 * the card's, medium, since a section of [AccordionVariant.Separated] is a card.
 *
 * The header's height, the paddings and the gaps follow the density, since they are the room around the words. The
 * icon's size, the edge's width and the shape do not.
 *
 * @property shape The corners of the edge around the set in [AccordionVariant.Bordered], and around each section in
 *   [AccordionVariant.Separated]: a step of the brand's shape scale, or a fixed shape.
 * @property headerMinHeight The least height of a header. A title on two lines, a subtitle or a larger type makes it
 *   taller, and Android's touch target is its floor.
 * @property horizontalPadding The room between a header's sides and what it holds.
 * @property verticalPadding The room over and under a header's lines, where they need more than the least height.
 * @property contentPadding The room at the sides of what an open section shows, and under it.
 * @property iconGap Between a header's icon, its title, what it has at its end and its chevron.
 * @property iconSize The width and height of a header's icon and of its chevron.
 * @property borderWidth The width of the lines between sections, and of the edges. Zero draws none.
 * @property sectionGap Between one section and the next in [AccordionVariant.Separated].
 */
@Immutable
public class AccordionStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val headerMinHeight: Dp = Dp.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val verticalPadding: Dp = Dp.Unspecified,
    public val contentPadding: Dp = Dp.Unspecified,
    public val iconGap: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val borderWidth: Dp = Dp.Unspecified,
    public val sectionGap: Dp = Dp.Unspecified
) : PantrixStyle<AccordionStyle> {
    override fun merge(other: AccordionStyle?): AccordionStyle = if (other == null) {
        this
    } else {
        AccordionStyle(
            shape = other.shape.takeOrElse { shape },
            headerMinHeight = other.headerMinHeight.takeOrElse { headerMinHeight },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            verticalPadding = other.verticalPadding.takeOrElse { verticalPadding },
            contentPadding = other.contentPadding.takeOrElse { contentPadding },
            iconGap = other.iconGap.takeOrElse { iconGap },
            iconSize = other.iconSize.takeOrElse { iconSize },
            borderWidth = other.borderWidth.takeOrElse { borderWidth },
            sectionGap = other.sectionGap.takeOrElse { sectionGap }
        )
    }

    override fun scaled(scale: Float): AccordionStyle = if (scale == 1f) {
        this
    } else {
        AccordionStyle(
            shape = shape,
            headerMinHeight = headerMinHeight.scaledForDensity(scale),
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            verticalPadding = verticalPadding.scaledForDensity(scale),
            contentPadding = contentPadding.scaledForDensity(scale),
            iconGap = iconGap.scaledForDensity(scale),
            iconSize = iconSize,
            borderWidth = borderWidth,
            sectionGap = sectionGap.scaledForDensity(scale)
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is AccordionStyle &&
            shape == other.shape && headerMinHeight == other.headerMinHeight &&
            horizontalPadding == other.horizontalPadding && verticalPadding == other.verticalPadding &&
            contentPadding == other.contentPadding && iconGap == other.iconGap && iconSize == other.iconSize &&
            borderWidth == other.borderWidth && sectionGap == other.sectionGap
    }

    override fun hashCode(): Int = arrayOf(
        shape,
        headerMinHeight,
        horizontalPadding,
        verticalPadding,
        contentPadding,
        iconGap,
        iconSize,
        borderWidth,
        sectionGap
    ).contentHashCode()

    override fun toString(): String = "AccordionStyle(shape=$shape, headerMinHeight=$headerMinHeight, " +
        "horizontalPadding=$horizontalPadding, verticalPadding=$verticalPadding, contentPadding=$contentPadding, " +
        "iconGap=$iconGap, iconSize=$iconSize, borderWidth=$borderWidth, sectionGap=$sectionGap)"

    /** The accordion's style key: `PantrixTheme.style(AccordionStyle)`. */
    public companion object : PantrixStyleKey<AccordionStyle>("accordion") {
        override val preset: AccordionStyle = AccordionStyle(
            shape = ShapeRole.Medium,
            headerMinHeight = 56.dp,
            horizontalPadding = 16.dp,
            verticalPadding = 12.dp,
            contentPadding = 16.dp,
            iconGap = 12.dp,
            iconSize = IconSizeRole.ExtraLarge,
            borderWidth = 1.dp,
            sectionGap = 8.dp
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): AccordionStyle? {
            return if (overrides.hasOverridesFor(name)) {
                AccordionStyle(
                    shape = overrides.shape("accordion.shape"),
                    headerMinHeight = overrides.dimension("accordion.headerMinHeight"),
                    horizontalPadding = overrides.dimension("accordion.horizontalPadding"),
                    verticalPadding = overrides.dimension("accordion.verticalPadding"),
                    contentPadding = overrides.dimension("accordion.contentPadding"),
                    iconGap = overrides.dimension("accordion.iconGap"),
                    iconSize = overrides.iconSize("accordion.iconSize"),
                    borderWidth = overrides.dimension("accordion.borderWidth"),
                    sectionGap = overrides.dimension("accordion.sectionGap")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What a [PantrixAccordion] is painted with, for an accordion that does not take the theme's colours: a colour that
 * is set is used, and one that is left out stays the theme's.
 *
 * ```
 * // Each section a card in the primary role's soft fill, written in what the theme pairs with it.
 * PantrixAccordion(…, colors = AccordionColors(container = PantrixTheme.colors.primary.container))
 * ```
 *
 * A [container] given here that is one of the theme's role colours brings the colour the theme pairs with it, unless
 * [content] is given too. A fill no role has does not: what reads on it is the caller's to give.
 *
 * @property container The fill behind the sections. None in [AccordionVariant.Plain] and
 *   [AccordionVariant.Bordered], which stand on what is behind them, and the theme's `surface` under each section of
 *   [AccordionVariant.Separated].
 * @property content A header's title and its icon, and what a section shows where that gives no colour of its own.
 *   The theme's `textPrimary`, or on a fill that is not the accordion's, the colour that fill gives what stands on
 *   it. A subtitle and a chevron are the theme's `textSecondary` on the theme's own grounds, and this colour
 *   elsewhere and where it is given.
 * @property divider The lines between sections, and the edges. The theme's `divider` on the theme's own grounds. On
 *   a fill, where that line would not read, a share of [content]: the edge a subtle button has.
 */
@Immutable
public data class AccordionColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val divider: Color = Color.Unspecified
)

/**
 * What an accordion is drawn in: the caller's colours, the theme's where one is not set, and what follows from them.
 *
 * @property container The fill, or transparent where the accordion has none of its own.
 * @property title A header's title and its icon.
 * @property quiet A header's subtitle and its chevron.
 * @property disabled A header that cannot be pressed.
 * @property slots What a section's content and a header's own end are given for what they hold: none on the theme's
 *   grounds, where a text and an icon have their own colours, and [title] elsewhere and where the caller gave one.
 * @property ring The focus ring inside a header: the theme's on the theme's grounds, and [title] on a fill.
 */
@Immutable
internal data class AccordionPaint(
    val container: Color,
    val title: Color,
    val quiet: Color,
    val disabled: Color,
    val divider: Color,
    val slots: Color,
    val ring: Color
)

/** These colours with the theme's where one is not set: what an accordion of [variant] is drawn in. */
@Composable
@ReadOnlyComposable
internal fun AccordionColors?.orTheme(variant: AccordionVariant): AccordionPaint {
    val theme = PantrixTheme.colors
    val own = this ?: AccordionColors()
    val around = LocalPantrixContentColor.current
    // A fill of its own covers what is behind it. Without one the accordion stands on that, and is written as what
    // stands there is.
    val filled = own.container.isSpecified || variant == AccordionVariant.Separated
    val ownGround = !own.container.isSpecified || own.container == theme.surface || own.container == theme.background
    val onAGround = ownGround && (filled || !around.isSpecified)
    val content = own.content.takeOrElse {
        val written = if (filled) theme.textPrimary else around.takeOrElse { theme.textPrimary }
        theme.contentOn(own.container, usual = theme.surface, otherwise = written)
    }
    val themes = onAGround && !own.content.isSpecified
    return AccordionPaint(
        container = own.container.takeOrElse { if (filled) theme.surface else Color.Transparent },
        title = content,
        quiet = if (themes) theme.textSecondary else content,
        // The theme writes a disabled text for its own grounds alone. On another fill it is a share of the title's.
        disabled = if (onAGround) theme.textDisabled else content.copy(alpha = content.alpha * DISABLED_ON_A_FILL),
        // The theme draws its line for its own grounds. On a fill the line is told by what is written there.
        divider = own.divider.takeOrElse { if (onAGround) theme.divider else content.asLineOnAFill() },
        slots = if (themes) Color.Unspecified else content,
        ring = theme.ringWhere(onAGround, content)
    )
}

/**
 * The focus ring inside a header: the theme's where the accordion stands on a ground of the theme's, which that ring
 * is a colour for, and on a fill what is [written] there.
 */
private fun PantrixColors.ringWhere(
    onAGround: Boolean,
    written: Color
): Color = if (onAGround) focusRing else written

/** How much of the title's colour a disabled header keeps on a fill, as a sidebar's and a menu's row does. */
private const val DISABLED_ON_A_FILL = 0.38f
