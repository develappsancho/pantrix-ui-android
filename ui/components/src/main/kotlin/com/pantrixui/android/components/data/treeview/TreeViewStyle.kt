package com.pantrixui.android.components.data.treeview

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
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentColorFor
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
import com.pantrixui.android.foundation.token.typography.TypeRole

/**
 * [PantrixTreeView]'s geometry, and a [com.pantrixui.android.components.data.lazytreeview.PantrixLazyTreeView]'s: how
 * tall a row is, how far each level steps in, how large the twisty is, and the type the labels are set in.
 *
 * A row is a row of Android's own list, which is what a tree is made of: 48dp, the least a finger is given. A row is
 * never lower than Android's touch target.
 *
 * The row's height, the gap and the padding follow the density, as the room around the words. The indent, the icon's
 * size, the guides' width, the shape and the labels' type do not.
 *
 * @property shape The corners of a chosen row's fill: a step of the brand's shape scale, or a fixed shape.
 * @property rowHeight The least height of a row. It is raised to Android's touch target where it is lower: a row asked
 *   to be 36dp tall is 48dp. A larger type makes it taller.
 * @property indent How far a level steps in from the one it stands under.
 * @property iconSize The width and height of the twisty, of a node's own icon and of the spinner of a branch that
 *   loads.
 * @property gap Between the twisty, the checkbox, the icon, the label and what stands at the row's end.
 * @property horizontalPadding The room between a row's sides and what it holds.
 * @property guideWidth The width of the lines that run down from an open branch where the tree draws them.
 * @property labelRole The type the rows' labels are set in: the body, and the code's for the keys of a document, which
 *   stand under one another letter by letter.
 */
@Immutable
public class TreeViewStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val rowHeight: Dp = Dp.Unspecified,
    public val indent: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val gap: Dp = Dp.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val guideWidth: Dp = Dp.Unspecified,
    public val labelRole: TypeRole? = null
) : PantrixStyle<TreeViewStyle> {
    override fun merge(other: TreeViewStyle?): TreeViewStyle = if (other == null) {
        this
    } else {
        TreeViewStyle(
            shape = other.shape.takeOrElse { shape },
            rowHeight = other.rowHeight.takeOrElse { rowHeight },
            indent = other.indent.takeOrElse { indent },
            iconSize = other.iconSize.takeOrElse { iconSize },
            gap = other.gap.takeOrElse { gap },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            guideWidth = other.guideWidth.takeOrElse { guideWidth },
            labelRole = other.labelRole ?: labelRole
        )
    }

    override fun scaled(scale: Float): TreeViewStyle = if (scale == 1f) {
        this
    } else {
        TreeViewStyle(
            shape = shape,
            rowHeight = rowHeight.scaledForDensity(scale),
            indent = indent,
            iconSize = iconSize,
            gap = gap.scaledForDensity(scale),
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            guideWidth = guideWidth,
            labelRole = labelRole
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is TreeViewStyle &&
            shape == other.shape && rowHeight == other.rowHeight && indent == other.indent &&
            iconSize == other.iconSize && gap == other.gap && horizontalPadding == other.horizontalPadding &&
            guideWidth == other.guideWidth && labelRole == other.labelRole
    }

    override fun hashCode(): Int =
        arrayOf(shape, rowHeight, indent, iconSize, gap, horizontalPadding, guideWidth, labelRole).contentHashCode()

    override fun toString(): String = "TreeViewStyle(shape=$shape, rowHeight=$rowHeight, indent=$indent, " +
        "iconSize=$iconSize, gap=$gap, horizontalPadding=$horizontalPadding, guideWidth=$guideWidth, " +
        "labelRole=$labelRole)"

    /** The tree's style key: `PantrixTheme.style(TreeViewStyle)`. */
    public companion object : PantrixStyleKey<TreeViewStyle>("treeView") {
        override val preset: TreeViewStyle = TreeViewStyle(
            shape = ShapeRole.Small,
            rowHeight = 48.dp,
            indent = 24.dp,
            iconSize = IconSizeRole.Large,
            gap = 8.dp,
            horizontalPadding = 8.dp,
            guideWidth = 1.dp,
            labelRole = TypeRole.Body
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): TreeViewStyle? {
            return if (overrides.hasOverridesFor(name)) {
                TreeViewStyle(
                    shape = overrides.shape("treeView.shape"),
                    rowHeight = overrides.dimension("treeView.rowHeight"),
                    indent = overrides.dimension("treeView.indent"),
                    iconSize = overrides.iconSize("treeView.iconSize"),
                    gap = overrides.dimension("treeView.gap"),
                    horizontalPadding = overrides.dimension("treeView.horizontalPadding"),
                    guideWidth = overrides.dimension("treeView.guideWidth")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What a [PantrixTreeView] or a [com.pantrixui.android.components.data.lazytreeview.PantrixLazyTreeView] is painted
 * with, for a tree that does not take the theme's colours: a colour that is set is used, and one that is left out
 * stays the theme's.
 *
 * ```
 * // The chosen row in the success role, the rest as the theme has it.
 * PantrixTreeView(…, colors = TreeViewColors(selectedContainer = PantrixTheme.colors.success.container))
 * ```
 *
 * A [container] given here that is one of the theme's role colours brings the colour the theme pairs with it for the
 * rows, unless [content] is given too, and a [selectedContainer] brings its pair for the chosen row, unless
 * [selectedContent] is given. A fill no role has does not: what reads on it is the caller's to give.
 *
 * @property container The fill behind the rows. None: the tree stands on what is behind it.
 * @property content A row's label and its icon. The theme's `textPrimary`, or on a fill that is not the tree's, the
 *   colour that fill gives what stands on it. The twisty and what stands at a row's end are the theme's
 *   `textSecondary` on the theme's own grounds, and this colour elsewhere and where it is given.
 * @property selectedContainer The fill behind the chosen row. The primary role's `container`.
 * @property selectedContent The chosen row's label, icon and twisty: the colour that reads on [selectedContainer].
 *   The primary role's `onContainer`.
 * @property guide The lines that run down from an open branch. The theme's `divider` on the theme's own grounds. On a
 *   fill, where that line would not read, a share of [content].
 * @property match What is laid behind the letters a filter found. The theme's warning role softened, written in what
 *   the theme pairs with it; on a fill a share of what is written there, under letters that keep their colour. A row
 *   that cannot be chosen lays a share of it under letters that keep the row's faint colour.
 */
@Immutable
public data class TreeViewColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val selectedContainer: Color = Color.Unspecified,
    public val selectedContent: Color = Color.Unspecified,
    public val guide: Color = Color.Unspecified,
    public val match: Color = Color.Unspecified
)

/**
 * What a tree and its rows are drawn in: the caller's colours, the theme's where one is not set, and what follows from
 * them.
 *
 * @property container The fill, or transparent where the tree has none of its own.
 * @property quiet The twisty, and what stands at a row's end.
 * @property disabled A row that cannot be chosen or checked.
 * @property onMatch The letters a filter found, on [match]: what the theme pairs with that colour, or
 *   [Color.Unspecified] where it pairs nothing and the letters keep their own.
 * @property disabledMatch What is laid behind the letters a filter found in a row that cannot be chosen: a share of
 *   [match], as faint as the row's letters, which keep their colour.
 * @property ring The focus ring inside a row that is not chosen: the theme's on the theme's grounds, and on a fill
 *   what is written there. A chosen row's ring is drawn in what is written on it.
 */
@Immutable
internal data class TreeViewPaint(
    val container: Color,
    val content: Color,
    val quiet: Color,
    val selectedContainer: Color,
    val selectedContent: Color,
    val disabled: Color,
    val guide: Color,
    val match: Color,
    val onMatch: Color,
    val disabledMatch: Color,
    val ring: Color
)

/** What a tree's diagnostics hold of its colours: each text on what it stands on. */
internal fun TreeViewPaint.contrastPairs(): List<ContrastPair> = listOf(
    ContrastPair("content on container", content, container, ContrastNeed.Text),
    ContrastPair("quiet text on container", quiet, container, ContrastNeed.Text),
    ContrastPair("selectedContent on selectedContainer", selectedContent, selectedContainer, ContrastNeed.Text),
    ContrastPair("onMatch on match", onMatch, match, ContrastNeed.Text)
)

/** These colours with the theme's where one is not set: what a tree is drawn in where it stands. */
@Composable
@ReadOnlyComposable
internal fun TreeViewColors?.orTheme(): TreeViewPaint {
    val theme = PantrixTheme.colors
    val own = this ?: TreeViewColors()
    val around = LocalPantrixContentColor.current
    // A fill of its own covers what is behind the tree. Without one the tree stands on that, and is written as what
    // stands there is.
    val filled = own.container.isSpecified && own.container != Color.Transparent
    val ownGround = !own.container.isSpecified || own.container == theme.surface || own.container == theme.background
    val onAGround = if (filled) ownGround else !around.isSpecified
    val content = own.content.takeOrElse {
        if (filled) {
            theme.contentOn(own.container, usual = theme.surface, otherwise = theme.textPrimary)
        } else {
            around.takeOrElse { theme.textPrimary }
        }
    }
    // The theme draws its line for its own grounds. On a fill a line is told by what is written there.
    val line = if (onAGround) theme.divider else content.asLineOnAFill()
    val match = own.match.takeOrElse { if (onAGround) theme.warning.container else line }
    val primary = theme.primary
    return TreeViewPaint(
        container = own.container.takeOrElse { Color.Transparent },
        content = content,
        quiet = if (onAGround && !own.content.isSpecified) theme.textSecondary else content,
        selectedContainer = own.selectedContainer.takeOrElse { primary.container },
        selectedContent = own.selectedContent.takeOrElse {
            theme.contentOn(own.selectedContainer, usual = primary.container, otherwise = primary.onContainer)
        },
        // The theme writes a disabled text for its own grounds alone. On another fill it is a share of the content's.
        disabled = if (onAGround) theme.textDisabled else content.copy(alpha = content.alpha * DISABLED_ON_A_FILL),
        guide = own.guide.takeOrElse { line },
        match = match,
        // A role's fill is written in the role's own pair, which is known to read on it. What no role has, a share
        // of the text's own colour among it, is laid under letters that stay as they are.
        onMatch = theme.contentColorFor(match),
        disabledMatch = match.copy(alpha = match.alpha * DISABLED_ON_A_FILL),
        ring = if (onAGround) theme.focusRing else content
    )
}

/**
 * How much of the content's colour a disabled row keeps on a fill, as a sidebar's and an accordion's does, and how much
 * of the mark a filter lays behind its letters.
 */
private const val DISABLED_ON_A_FILL = 0.38f
