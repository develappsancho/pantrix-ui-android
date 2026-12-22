package com.pantrixui.android.components.overlay.menu

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.elements.divider.asLineOnAFill
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.takeOrElse
import com.pantrixui.android.foundation.token.shadow.ShadowSpec
import com.pantrixui.android.foundation.token.shadow.takeOrElse
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity
import com.pantrixui.android.foundation.token.typography.TypeRole
import com.pantrixui.android.foundation.token.typography.get

/**
 * [PantrixMenu]'s geometry: the panel it draws, how far that sits from its anchor and from the edges of the window,
 * and the rows in it.
 *
 * The air follows density: the gap, the margin, the padding above the first row, below the last and at the panel's
 * sides, a row's height and the padding and the gap inside it, and the narrowest width. The widest width, the tallest
 * height, the corners, the shadow and the icon do not. A row is never shorter than Android's touch target, whatever the
 * density. A menu's colours are not part of its style: they are the theme's, and [MenuColors] where a call has its own.
 */
@Immutable
public class MenuStyle(
    /** The panel's corners: medium. */
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    /** The narrowest the panel gets, however short its labels. */
    public val minWidth: Dp = Dp.Unspecified,
    /** The widest the panel gets: a longer label is cut short. */
    public val maxWidth: Dp = Dp.Unspecified,
    /** The tallest the panel gets: more rows than fit scroll. */
    public val maxHeight: Dp = Dp.Unspecified,
    /** How high the panel floats over the app, which is how large its shadow is. */
    public val elevation: Dp = Dp.Unspecified,
    /** Between the anchor and the panel. */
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
    /** Inside a row, before its icon and after its shortcut. */
    public val itemHorizontalPadding: Dp = Dp.Unspecified,
    /** A row's icon. */
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    /** Between a row's icon and its label, and between its label and its shortcut. */
    public val iconGap: Dp = Dp.Unspecified,
    /** The panel's shadow, drawn as a page draws one, in place of [elevation]. Unspecified keeps the elevation. */
    public val shadow: ShadowSpec = ShadowSpec.Unspecified,
    /**
     * At the panel's sides, between its edge and its rows: none unless given, the rows reaching from one edge to the
     * other. A design whose rows are rounded and stand inside the panel sets it with [itemShape].
     */
    public val horizontalPadding: Dp = Dp.Unspecified,
    /**
     * A row's corners, which its fill when chosen, under a pointer and pressed, and its focus ring, take: square unless
     * given.
     */
    public val itemShape: ShapeSpec = ShapeSpec.Unspecified,
    /** The role of the type scale a row's label is set in: the theme's `label` unless given. */
    public val labelRole: TypeRole? = null,
    /** A row's label's weight: its role's own unless given, as a design whose menus write their rows in semibold. */
    public val labelWeight: FontWeight? = null,
    /**
     * Whether a chosen row has a check at its end: it has unless told not to, as a menu whose chosen row is told by
     * its fill alone ([MenuColors.selectedContainer]) is. A screen reader is told it is selected either way.
     */
    public val checksSelected: Boolean? = null
) : PantrixStyle<MenuStyle> {
    override fun merge(other: MenuStyle?): MenuStyle = if (other == null) {
        this
    } else {
        MenuStyle(
            shape = other.shape.takeOrElse { shape },
            minWidth = other.minWidth.takeOrElse { minWidth },
            maxWidth = other.maxWidth.takeOrElse { maxWidth },
            maxHeight = other.maxHeight.takeOrElse { maxHeight },
            elevation = other.elevation.takeOrElse { elevation },
            gap = other.gap.takeOrElse { gap },
            margin = other.margin.takeOrElse { margin },
            verticalPadding = other.verticalPadding.takeOrElse { verticalPadding },
            itemHeight = other.itemHeight.takeOrElse { itemHeight },
            itemHorizontalPadding = other.itemHorizontalPadding.takeOrElse { itemHorizontalPadding },
            iconSize = other.iconSize.takeOrElse { iconSize },
            iconGap = other.iconGap.takeOrElse { iconGap },
            shadow = other.shadow.takeOrElse { shadow },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            itemShape = other.itemShape.takeOrElse { itemShape },
            labelRole = other.labelRole ?: labelRole,
            labelWeight = other.labelWeight ?: labelWeight,
            checksSelected = other.checksSelected ?: checksSelected
        )
    }

    override fun scaled(scale: Float): MenuStyle = if (scale == 1f) {
        this
    } else {
        MenuStyle(
            shape = shape,
            minWidth = minWidth.scaledForDensity(scale),
            maxWidth = maxWidth,
            maxHeight = maxHeight,
            elevation = elevation,
            gap = gap.scaledForDensity(scale),
            margin = margin.scaledForDensity(scale),
            verticalPadding = verticalPadding.scaledForDensity(scale),
            itemHeight = itemHeight.scaledForDensity(scale),
            itemHorizontalPadding = itemHorizontalPadding.scaledForDensity(scale),
            iconSize = iconSize,
            iconGap = iconGap.scaledForDensity(scale),
            shadow = shadow,
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            itemShape = itemShape,
            labelRole = labelRole,
            labelWeight = labelWeight,
            checksSelected = checksSelected
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is MenuStyle && fields().contentEquals(other.fields())
    }

    override fun hashCode(): Int = fields().contentHashCode()

    override fun toString(): String = "MenuStyle(shape=$shape, minWidth=$minWidth, maxWidth=$maxWidth, " +
        "maxHeight=$maxHeight, elevation=$elevation, gap=$gap, margin=$margin, verticalPadding=$verticalPadding, " +
        "itemHeight=$itemHeight, itemHorizontalPadding=$itemHorizontalPadding, iconSize=$iconSize, iconGap=$iconGap, " +
        "shadow=$shadow, horizontalPadding=$horizontalPadding, itemShape=$itemShape, labelRole=$labelRole, " +
        "labelWeight=$labelWeight, checksSelected=$checksSelected)"

    private fun fields(): Array<Any?> = arrayOf(
        shape,
        minWidth,
        maxWidth,
        maxHeight,
        elevation,
        gap,
        margin,
        verticalPadding,
        itemHeight,
        itemHorizontalPadding,
        iconSize,
        iconGap,
        shadow,
        horizontalPadding,
        itemShape,
        labelRole,
        labelWeight,
        checksSelected
    )

    /** The menu's style key: `PantrixTheme.style(MenuStyle)`. */
    public companion object : PantrixStyleKey<MenuStyle>("menu") {
        // Material 3's menu: 112 to 280dp wide at level 2, 8dp above and below its rows, and rows of 48dp with 12dp at
        // their ends and a 24dp icon 12dp from the label. The tallest height, the gap and the margin are not in its
        // specification.
        override val preset: MenuStyle = MenuStyle(
            shape = ShapeRole.Medium,
            minWidth = 112.dp,
            maxWidth = 280.dp,
            maxHeight = 320.dp,
            elevation = 3.dp,
            gap = 8.dp,
            margin = 8.dp,
            verticalPadding = 8.dp,
            itemHeight = 48.dp,
            itemHorizontalPadding = 12.dp,
            iconSize = IconSizeRole.ExtraLarge,
            iconGap = 12.dp
        )

        override fun brandOverride(
            overrides: ComponentTokenOverrides
        ): MenuStyle? = if (overrides.hasOverridesFor(name)) {
            MenuStyle(
                shape = overrides.shape("menu.shape"),
                minWidth = overrides.dimension("menu.minWidth"),
                maxWidth = overrides.dimension("menu.maxWidth"),
                maxHeight = overrides.dimension("menu.maxHeight"),
                elevation = overrides.dimension("menu.elevation"),
                gap = overrides.dimension("menu.gap"),
                margin = overrides.dimension("menu.margin"),
                verticalPadding = overrides.dimension("menu.verticalPadding"),
                itemHeight = overrides.dimension("menu.itemHeight"),
                itemHorizontalPadding = overrides.dimension("menu.itemHorizontalPadding"),
                iconSize = overrides.iconSize("menu.iconSize"),
                iconGap = overrides.dimension("menu.iconGap"),
                horizontalPadding = overrides.dimension("menu.horizontalPadding"),
                itemShape = overrides.shape("menu.itemShape")
            )
        } else {
            null
        }
    }
}

/** What this style's rows' labels are set in: its [MenuStyle.labelRole], the label's where unset, in its weight. */
@Composable
@ReadOnlyComposable
internal fun MenuStyle.label(): TextStyle {
    val type = PantrixTheme.typography[labelRole ?: TypeRole.Label]
    return if (labelWeight == null) type else type.copy(fontWeight = labelWeight)
}

/**
 * What a [PantrixMenu] is painted with, for a call that does not take the theme's colours: a colour that is set is
 * used, and one that is left out stays the theme's.
 *
 * ```
 * PantrixMenu(…, colors = MenuColors(container = PantrixTheme.colors.primary.container))
 * ```
 *
 * A [container] given here that is one of the theme's role colours brings the colour the theme pairs with it for the
 * rows, unless [content] is given too. A fill no role has does not: what reads on it is the caller's to give, and so
 * is a [destructive] colour that reads on it.
 *
 * @property container The panel's fill. The theme's `surface`.
 * @property content A row's label and icon. The theme's `textPrimary`. A row's shortcut is the theme's
 *   `textSecondary` on the theme's own grounds, and this colour on a fill of the caller's.
 * @property destructive The label and icon of a row that deletes or cannot be undone. The theme's `danger` colour.
 * @property border The hairline around the panel, which tells it from a surface of its own colour under it, as in the
 *   dark theme, where a shadow shows little. The theme's `divider` on the theme's own grounds. On a fill, where that
 *   line would not read, a share of [content]: the edge a subtle button has. A transparent colour draws none.
 * @property selectedContainer The fill of the chosen row, in the style's row corners: none unless given, the check at
 *   its end telling it.
 * @property selectedContent The chosen row's label, icon and check: what the theme pairs with [selectedContainer]
 *   where that is a role's colour, and [content] otherwise.
 */
@Immutable
public data class MenuColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val destructive: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified,
    public val selectedContainer: Color = Color.Unspecified,
    public val selectedContent: Color = Color.Unspecified
)

/**
 * What a menu and its rows are drawn in: the caller's colours, the theme's where one is not set, and what follows.
 *
 * @property amongTheRows What the panel gives the things in it that are no rows, a line between two groups of them:
 *   none on the theme's own grounds, where a line and a text have their own colours, and [content] on a fill.
 */
@Immutable
internal data class MenuPaint(
    val container: Color,
    val content: Color,
    val shortcut: Color,
    val destructive: Color,
    val disabled: Color,
    val border: Color,
    val amongTheRows: Color,
    val selectedContainer: Color,
    val selectedContent: Color
)

/** These colours with the theme's where one is not set: what a menu is drawn in. */
@Composable
@ReadOnlyComposable
internal fun MenuColors?.orTheme(): MenuPaint {
    val theme = PantrixTheme.colors
    val own = this ?: MenuColors()
    // On a fill the caller gave, what the theme pairs with it; a text's own colour on the theme's grounds, and on a
    // fill no role has.
    val content = own.content.takeOrElse {
        theme.contentOn(own.container, usual = theme.surface, otherwise = theme.textPrimary)
    }
    // The theme writes a second and a disabled text for its own grounds alone. On another fill both are told by the
    // rows' own colour: the one in it, the other in a share of it.
    val onAGround = !own.container.isSpecified || own.container == theme.surface || own.container == theme.background
    val container = own.container.takeOrElse { theme.surface }
    return MenuPaint(
        container = container,
        content = content,
        shortcut = if (onAGround) theme.textSecondary else content,
        destructive = own.destructive.takeOrElse { theme.danger.color },
        disabled = if (onAGround) theme.textDisabled else content.copy(alpha = content.alpha * DISABLED_ON_A_FILL),
        // The divider, not the border colour: the edge is decoration around what the menu holds, not a control's.
        // The theme draws that line for its own grounds. On a fill it is told by what is written there.
        border = own.border.takeOrElse { if (onAGround) theme.divider else content.asLineOnAFill() },
        amongTheRows = if (onAGround) Color.Unspecified else content,
        selectedContainer = own.selectedContainer,
        selectedContent = own.selectedContent.takeOrElse {
            theme.contentOn(own.selectedContainer, usual = container, otherwise = content)
        }
    )
}

/** How much of the rows' colour a row that cannot be chosen keeps on a fill for which the theme names no such text. */
private const val DISABLED_ON_A_FILL = 0.38f
