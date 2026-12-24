package com.pantrixui.android.components.overlay.select

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.font.FontWeight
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
import com.pantrixui.android.foundation.token.typography.TypeRole

/**
 * The list a [PantrixSelect] opens: the panel it is drawn in, how far that sits from the box it belongs to and from
 * the edges of the window, and its rows.
 *
 * The box is no part of it: a select's box is a text field's box, and is drawn by `TextFieldStyle`. The list is as
 * wide as the box, or [minListWidth] where that is more. Its corners are its own, [shape], the ones a text field's box
 * starts with: a box given other corners by its style leaves the list's as they are.
 *
 * The air follows density: the gap, the margin, the padding above the first row and below the last, a row's height
 * and the padding and the gap inside it. The tallest height, the corners, the shadow and the icon do not. A row is
 * never shorter than Android's touch target, whatever the density. A list's colours are not part of its style: they
 * are the theme's, and [SelectColors] where a call has its own.
 */
@Immutable
public class SelectStyle(
    /** The panel's corners: medium, as the box's are. */
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    /** The tallest the panel gets: more options than fit scroll. */
    public val maxHeight: Dp = Dp.Unspecified,
    /** How high the panel floats over the app, which is how large its shadow is. */
    public val elevation: Dp = Dp.Unspecified,
    /** Between the box and its list. */
    public val gap: Dp = Dp.Unspecified,
    /**
     * Kept clear between the panel and the edges of the window, and of what covers the window there: a system bar, a
     * cutout, the keyboard.
     */
    public val margin: Dp = Dp.Unspecified,
    /** Above the first row and below the last. */
    public val verticalPadding: Dp = Dp.Unspecified,
    /** The least a row is tall, where Android's touch target is not taller. */
    public val itemHeight: Dp = Dp.Unspecified,
    /**
     * From the panel's edge to what a row starts with, and from what it ends with to the other edge. The preset has
     * the text field's own, so that an option's label starts where the box's text does.
     */
    public val horizontalPadding: Dp = Dp.Unspecified,
    /** An option's icon, and the tick beside the chosen one. */
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    /** Between a row's parts: its check box, its icon, its label and its tick. */
    public val iconGap: Dp = Dp.Unspecified,
    /**
     * The least the list is wide, where its box is narrower: a role's list with a line under each name, under a box as
     * wide as a role's name. It lines up with the box's start, and is no wider than the window leaves it. Unspecified,
     * the list is as wide as its box.
     */
    public val minListWidth: Dp = Dp.Unspecified,
    /** The role of the type scale a group's head is set in: the theme's `footnote` unless given, as its `caption`. */
    public val groupRole: TypeRole? = null,
    /** The weight of a group's head: its role's own unless given, as a design that writes its groups in bold. */
    public val groupWeight: FontWeight? = null
) : PantrixStyle<SelectStyle> {
    override fun merge(other: SelectStyle?): SelectStyle = if (other == null) {
        this
    } else {
        SelectStyle(
            shape = other.shape.takeOrElse { shape },
            maxHeight = other.maxHeight.takeOrElse { maxHeight },
            elevation = other.elevation.takeOrElse { elevation },
            gap = other.gap.takeOrElse { gap },
            margin = other.margin.takeOrElse { margin },
            verticalPadding = other.verticalPadding.takeOrElse { verticalPadding },
            itemHeight = other.itemHeight.takeOrElse { itemHeight },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            iconSize = other.iconSize.takeOrElse { iconSize },
            iconGap = other.iconGap.takeOrElse { iconGap },
            minListWidth = other.minListWidth.takeOrElse { minListWidth },
            groupRole = other.groupRole ?: groupRole,
            groupWeight = other.groupWeight ?: groupWeight
        )
    }

    override fun scaled(scale: Float): SelectStyle = if (scale == 1f) {
        this
    } else {
        SelectStyle(
            shape = shape,
            maxHeight = maxHeight,
            elevation = elevation,
            gap = gap.scaledForDensity(scale),
            margin = margin.scaledForDensity(scale),
            verticalPadding = verticalPadding.scaledForDensity(scale),
            itemHeight = itemHeight.scaledForDensity(scale),
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            iconSize = iconSize,
            iconGap = iconGap.scaledForDensity(scale),
            minListWidth = minListWidth.scaledForDensity(scale),
            groupRole = groupRole,
            groupWeight = groupWeight
        )
    }

    override fun equals(other: Any?): Boolean =
        this === other || (other is SelectStyle && fields().contentEquals(other.fields()))

    override fun hashCode(): Int = fields().contentHashCode()

    /** Every field of the style, in their order: what two styles are compared and hashed by. */
    private fun fields(): Array<Any?> = arrayOf(
        shape,
        maxHeight,
        elevation,
        gap,
        margin,
        verticalPadding,
        itemHeight,
        horizontalPadding,
        iconSize,
        iconGap,
        minListWidth,
        groupRole,
        groupWeight
    )

    override fun toString(): String = "SelectStyle(shape=$shape, maxHeight=$maxHeight, elevation=$elevation, " +
        "gap=$gap, margin=$margin, verticalPadding=$verticalPadding, itemHeight=$itemHeight, " +
        "horizontalPadding=$horizontalPadding, iconSize=$iconSize, iconGap=$iconGap, minListWidth=$minListWidth, " +
        "groupRole=$groupRole, groupWeight=$groupWeight)"

    /** The list's style key: `PantrixTheme.style(SelectStyle)`. */
    public companion object : PantrixStyleKey<SelectStyle>("select") {
        // Material 3's menu, which is what its exposed dropdown opens: rows of 48dp, 8dp above and below them, level
        // 2. About seven rows before the list scrolls. The paddings and the icon are the text field's.
        override val preset: SelectStyle = SelectStyle(
            shape = ShapeRole.Medium,
            maxHeight = 320.dp,
            elevation = 3.dp,
            gap = 4.dp,
            margin = 8.dp,
            verticalPadding = 8.dp,
            itemHeight = 48.dp,
            horizontalPadding = 14.dp,
            iconSize = IconSizeRole.ExtraLarge,
            iconGap = 12.dp
        )

        override fun brandOverride(
            overrides: ComponentTokenOverrides
        ): SelectStyle? = if (overrides.hasOverridesFor(name)) {
            SelectStyle(
                shape = overrides.shape("select.shape"),
                maxHeight = overrides.dimension("select.maxHeight"),
                elevation = overrides.dimension("select.elevation"),
                gap = overrides.dimension("select.gap"),
                margin = overrides.dimension("select.margin"),
                verticalPadding = overrides.dimension("select.verticalPadding"),
                itemHeight = overrides.dimension("select.itemHeight"),
                horizontalPadding = overrides.dimension("select.horizontalPadding"),
                iconSize = overrides.iconSize("select.iconSize"),
                iconGap = overrides.dimension("select.iconGap"),
                minListWidth = overrides.dimension("select.minListWidth")
            )
        } else {
            null
        }
    }
}

/**
 * What the list of a [PantrixSelect] is painted with, for a call that does not take the theme's colours: a colour
 * that is set is used, and one that is left out stays the theme's. The box's colours are `TextFieldColors`.
 *
 * ```
 * PantrixSelect(…, colors = SelectColors(selectedContainer = PantrixTheme.colors.success.container))
 * ```
 *
 * A [container] or a [selectedContainer] given here that is one of the theme's role colours brings the colour the
 * theme pairs with it for what is written on it, unless that is given too. A fill no role has does not: what reads on
 * it is the caller's to give.
 *
 * @property container The panel's fill. The theme's `surface`.
 * @property content An option's label and icon. The theme's `textPrimary`.
 * @property selectedContainer The fill of the chosen option's row, in a select of one choice. The primary role's
 *   container. A select of several marks its choices with check boxes, and fills no row.
 * @property selectedContent The chosen option's label, its icon and the tick beside it, in a select of one choice.
 *   The primary role's `onContainer`.
 * @property border The hairline around the panel, which tells it from a surface of its own colour under it, as in the
 *   dark theme, where a shadow shows little, and the line between the rows and the field a list is searched by. The
 *   theme's `divider` on the theme's own grounds. On a fill, where that line would not read, a share of [content]:
 *   the edge a subtle button has. A transparent colour draws none.
 */
@Immutable
public data class SelectColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val selectedContainer: Color = Color.Unspecified,
    public val selectedContent: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified
)

/** What a list and its rows are drawn in: the caller's colours, the theme's where one is not set, and what follows. */
@Immutable
internal data class SelectPaint(
    val container: Color,
    val content: Color,
    val selectedContainer: Color,
    val selectedContent: Color,
    val disabled: Color,
    val quiet: Color,
    val hint: Color,
    val border: Color,
    val ring: Color,
    val selectedRing: Color
) {
    /**
     * The focus ring inside a row written in [ink]: the theme's ring on the theme's own colours, which it was chosen
     * for, and on a fill of the caller's the row's own ink. [filled] is a row that wears the selected fill.
     */
    fun ringOn(
        filled: Boolean,
        ink: Color
    ): Color = (if (filled) selectedRing else ring).takeOrElse { ink }
}

/** These colours with the theme's where one is not set: what a select's list is drawn in. */
@Composable
@ReadOnlyComposable
internal fun SelectColors?.orTheme(): SelectPaint {
    val theme = PantrixTheme.colors
    val own = this ?: SelectColors()
    // On a fill the caller gave, what the theme pairs with it; a text's own colour on the theme's grounds, and on a
    // fill no role has.
    val content = own.content.takeOrElse {
        theme.contentOn(own.container, usual = theme.surface, otherwise = theme.textPrimary)
    }
    // The theme writes a second and a disabled text for its own grounds alone. On another fill both are told by the
    // rows' own colour: the one in it, the other in a share of it.
    val onAGround = !own.container.isSpecified || own.container == theme.surface || own.container == theme.background
    val usual = theme.primary.container
    val none = Color.Unspecified
    return SelectPaint(
        container = own.container.takeOrElse { theme.surface },
        content = content,
        selectedContainer = own.selectedContainer.takeOrElse { theme.primary.container },
        selectedContent = own.selectedContent.takeOrElse {
            theme.contentOn(
                given = own.selectedContainer,
                usual = theme.primary.container,
                otherwise = theme.primary.onContainer
            )
        },
        disabled = if (onAGround) theme.textDisabled else content.disabledOnAFill(),
        quiet = if (onAGround) theme.textSecondary else content,
        hint = if (onAGround) theme.textSecondary else content.copy(alpha = content.alpha * HINT_ON_A_FILL_SHARE),
        // The divider, not the border colour: the edge is decoration around what the list holds, not a control's.
        // The theme draws that line for its own grounds. On a fill it is told by what is written there.
        border = own.border.takeOrElse { if (onAGround) theme.divider else content.asLineOnAFill() },
        // The theme's ring is a colour for the theme's grounds and for its own fill of the chosen row. Elsewhere
        // none is named here, and a row's ring is its ink.
        ring = if (onAGround) theme.focusRing else none,
        selectedRing = if (onAGround && own.selectedContainer.takeOrElse { usual } == usual) theme.focusRing else none
    )
}

/** How much of the rows' own colour the words of an empty search field keep on a fill: less than what is typed. */
private const val HINT_ON_A_FILL_SHARE = 0.7f
