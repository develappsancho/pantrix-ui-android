package com.pantrixui.android.components.elements.filedrop

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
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
 * [PantrixFileDrop]'s geometry: the zone, its dashed edge and what stands in it.
 *
 * Android has no drop zone of its own. The zone is tall enough to be a target from across a screen, for a thumb that
 * presses it; its corners are a card's, and its edge is dashed: a solid edge reads as a card, a dashed one as a place
 * to put something.
 *
 * The least height, the room inside, the gaps and the dashes' gaps follow the density. The edge's width, the dashes'
 * length, the corners and the icon do not.
 *
 * @property shape The zone's corners: a step of the brand's shape scale, or a fixed shape.
 * @property minHeight The least height of the zone. A larger type makes it taller.
 * @property padding The room between the zone's edge and what stands in it.
 * @property borderWidth The width of the dashed edge.
 * @property dashLength The length of each of the edge's dashes.
 * @property dashGap The room between two dashes.
 * @property iconSize The width and height of the icon over the zone's words.
 * @property gap Between the icon and the words, and between the two lines of words.
 */
@Immutable
public class FileDropStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val minHeight: Dp = Dp.Unspecified,
    public val padding: Dp = Dp.Unspecified,
    public val borderWidth: Dp = Dp.Unspecified,
    public val dashLength: Dp = Dp.Unspecified,
    public val dashGap: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val gap: Dp = Dp.Unspecified
) : PantrixStyle<FileDropStyle> {
    override fun merge(other: FileDropStyle?): FileDropStyle = if (other == null) {
        this
    } else {
        FileDropStyle(
            shape = other.shape.takeOrElse { shape },
            minHeight = other.minHeight.takeOrElse { minHeight },
            padding = other.padding.takeOrElse { padding },
            borderWidth = other.borderWidth.takeOrElse { borderWidth },
            dashLength = other.dashLength.takeOrElse { dashLength },
            dashGap = other.dashGap.takeOrElse { dashGap },
            iconSize = other.iconSize.takeOrElse { iconSize },
            gap = other.gap.takeOrElse { gap }
        )
    }

    override fun scaled(scale: Float): FileDropStyle = if (scale == 1f) {
        this
    } else {
        FileDropStyle(
            shape = shape,
            minHeight = minHeight.scaledForDensity(scale),
            padding = padding.scaledForDensity(scale),
            borderWidth = borderWidth,
            dashLength = dashLength,
            dashGap = dashGap.scaledForDensity(scale),
            iconSize = iconSize,
            gap = gap.scaledForDensity(scale)
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is FileDropStyle &&
            shape == other.shape && minHeight == other.minHeight && padding == other.padding &&
            borderWidth == other.borderWidth && dashLength == other.dashLength && dashGap == other.dashGap &&
            iconSize == other.iconSize && gap == other.gap
    }

    override fun hashCode(): Int =
        arrayOf(shape, minHeight, padding, borderWidth, dashLength, dashGap, iconSize, gap).contentHashCode()

    override fun toString(): String = "FileDropStyle(shape=$shape, minHeight=$minHeight, padding=$padding, " +
        "borderWidth=$borderWidth, dashLength=$dashLength, dashGap=$dashGap, iconSize=$iconSize, gap=$gap)"

    /** The file drop's style key: `PantrixTheme.style(FileDropStyle)`. */
    public companion object : PantrixStyleKey<FileDropStyle>("fileDrop") {
        override val preset: FileDropStyle = FileDropStyle(
            shape = ShapeRole.Medium,
            minHeight = 140.dp,
            padding = 16.dp,
            borderWidth = 1.dp,
            dashLength = 6.dp,
            dashGap = 4.dp,
            iconSize = IconSizeSpec.Fixed(32.dp),
            gap = 8.dp
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): FileDropStyle? {
            return if (overrides.hasOverridesFor(name)) {
                FileDropStyle(
                    shape = overrides.shape("fileDrop.shape"),
                    minHeight = overrides.dimension("fileDrop.minHeight"),
                    padding = overrides.dimension("fileDrop.padding"),
                    borderWidth = overrides.dimension("fileDrop.borderWidth"),
                    dashLength = overrides.dimension("fileDrop.dashLength"),
                    dashGap = overrides.dimension("fileDrop.dashGap"),
                    iconSize = overrides.iconSize("fileDrop.iconSize"),
                    gap = overrides.dimension("fileDrop.gap")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What a [PantrixFileDrop] is painted with, in place of the theme's colours: a colour that is set is used, and one
 * that is left out stays the theme's.
 *
 * A [container] given here that is one of the theme's role colours brings the colour the theme pairs with it for
 * what is written in the zone, unless [content] is given too, and an [overContainer] brings its pair for the zone
 * something is dragged over, unless [overContent] is given. A fill no role has does not: what reads on it is the
 * caller's to give.
 *
 * @property container The zone's fill. The theme's `surface`.
 * @property content The zone's first line and its icon. The theme's `textPrimary`, or the colour a role's fill given
 *   as [container] gives what stands on it.
 * @property action The second line, the press that opens the picker, as a link is. The primary role's `color` on the
 *   theme's own grounds, and [content] on another fill.
 * @property border The dashed edge. The theme's `border`, `borderHover` under a pointer, on its own grounds; a share
 *   of [content] on another fill, as a line on a fill is.
 * @property overContainer The zone's fill while something is dragged over it. The primary role's `container`.
 * @property overContent What is written in it then. The primary role's `onContainer`.
 * @property overBorder The edge then. The primary role's `color`.
 * @property error The edge and the supporting text of a zone that shows an error. The danger role's `color`.
 * @property supporting The supporting text under the zone. The theme's `textSecondary`.
 */
@Immutable
public data class FileDropColors(
    public val container: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val action: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified,
    public val overContainer: Color = Color.Unspecified,
    public val overContent: Color = Color.Unspecified,
    public val overBorder: Color = Color.Unspecified,
    public val error: Color = Color.Unspecified,
    public val supporting: Color = Color.Unspecified
)

/**
 * What a zone is drawn in: the caller's colours, the theme's where one is not set, and what follows from them.
 *
 * @property hoveredBorder The edge under a pointer.
 * @property disabled The words, the icon and the edge of a zone that takes nothing.
 */
@Immutable
internal data class FileDropPaint(
    val container: Color,
    val content: Color,
    val action: Color,
    val border: Color,
    val hoveredBorder: Color,
    val overContainer: Color,
    val overContent: Color,
    val overBorder: Color,
    val error: Color,
    val supporting: Color,
    val disabled: Color
)

/** These colours with the theme's where one is not set. */
@Composable
@ReadOnlyComposable
internal fun FileDropColors?.orTheme(): FileDropPaint {
    val theme = PantrixTheme.colors
    val own = this ?: FileDropColors()
    val primary = theme.primary
    val container = own.container.takeOrElse { theme.surface }
    val content = own.content.takeOrElse {
        theme.contentOn(own.container, usual = theme.surface, otherwise = theme.textPrimary)
    }
    // The theme draws its lines, its links and its quieter texts for its own grounds. On another fill they are told
    // by what is written there.
    val onAGround = container == theme.surface || container == theme.background
    val line = if (onAGround) theme.border else content.asLineOnAFill()
    return FileDropPaint(
        container = container,
        content = content,
        action = own.action.takeOrElse { if (onAGround) primary.color else content },
        border = own.border.takeOrElse { line },
        hoveredBorder = own.border.takeOrElse { if (onAGround) theme.borderHover else content },
        overContainer = own.overContainer.takeOrElse { primary.container },
        overContent = own.overContent.takeOrElse {
            theme.contentOn(own.overContainer, usual = primary.container, otherwise = primary.onContainer)
        },
        overBorder = own.overBorder.takeOrElse { primary.color },
        error = own.error.takeOrElse { theme.danger.color },
        supporting = own.supporting.takeOrElse { theme.textSecondary },
        disabled = if (onAGround) theme.textDisabled else content.copy(alpha = content.alpha * DISABLED_ON_A_FILL)
    )
}

/** How much of the content's colour a zone that takes nothing keeps on a fill, as a tree's row does. */
private const val DISABLED_ON_A_FILL = 0.38f

/**
 * [PantrixFileItem]'s geometry: a row for a file the app took, with its icon, its name and size, and the button that
 * takes it away.
 *
 * The row is a list's row on a phone: 56dp tall, where a thumb presses its button. Its corners and its edge are a
 * card's, a step lower than the zone's.
 *
 * The least height, the room inside, the gap and the progress bar's height follow the density. The edge's width, the
 * corners and the icon do not.
 *
 * @property shape The row's corners.
 * @property minHeight The least height of the row. A larger type, a progress bar or an error makes it taller.
 * @property horizontalPadding The room between the row's sides and what it holds.
 * @property verticalPadding The room above and below what it holds.
 * @property borderWidth The width of the row's edge.
 * @property iconSize The width and height of the file's icon.
 * @property gap Between the icon, the words and the button, and between the words and the progress bar.
 * @property progressHeight The height of the progress bar under the words.
 */
@Immutable
public class FileItemStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val minHeight: Dp = Dp.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val verticalPadding: Dp = Dp.Unspecified,
    public val borderWidth: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val gap: Dp = Dp.Unspecified,
    public val progressHeight: Dp = Dp.Unspecified
) : PantrixStyle<FileItemStyle> {
    override fun merge(other: FileItemStyle?): FileItemStyle = if (other == null) {
        this
    } else {
        FileItemStyle(
            shape = other.shape.takeOrElse { shape },
            minHeight = other.minHeight.takeOrElse { minHeight },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            verticalPadding = other.verticalPadding.takeOrElse { verticalPadding },
            borderWidth = other.borderWidth.takeOrElse { borderWidth },
            iconSize = other.iconSize.takeOrElse { iconSize },
            gap = other.gap.takeOrElse { gap },
            progressHeight = other.progressHeight.takeOrElse { progressHeight }
        )
    }

    override fun scaled(scale: Float): FileItemStyle = if (scale == 1f) {
        this
    } else {
        FileItemStyle(
            shape = shape,
            minHeight = minHeight.scaledForDensity(scale),
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            verticalPadding = verticalPadding.scaledForDensity(scale),
            borderWidth = borderWidth,
            iconSize = iconSize,
            gap = gap.scaledForDensity(scale),
            progressHeight = progressHeight.scaledForDensity(scale)
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is FileItemStyle &&
            shape == other.shape && minHeight == other.minHeight && horizontalPadding == other.horizontalPadding &&
            verticalPadding == other.verticalPadding && borderWidth == other.borderWidth &&
            iconSize == other.iconSize && gap == other.gap && progressHeight == other.progressHeight
    }

    override fun hashCode(): Int = arrayOf(
        shape,
        minHeight,
        horizontalPadding,
        verticalPadding,
        borderWidth,
        iconSize,
        gap,
        progressHeight
    ).contentHashCode()

    override fun toString(): String = "FileItemStyle(shape=$shape, minHeight=$minHeight, " +
        "horizontalPadding=$horizontalPadding, verticalPadding=$verticalPadding, borderWidth=$borderWidth, " +
        "iconSize=$iconSize, gap=$gap, progressHeight=$progressHeight)"

    /** The file item's style key: `PantrixTheme.style(FileItemStyle)`. */
    public companion object : PantrixStyleKey<FileItemStyle>("fileItem") {
        override val preset: FileItemStyle = FileItemStyle(
            shape = ShapeRole.Small,
            minHeight = 56.dp,
            horizontalPadding = 12.dp,
            verticalPadding = 8.dp,
            borderWidth = 1.dp,
            iconSize = IconSizeRole.ExtraLarge,
            gap = 12.dp,
            progressHeight = 4.dp
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): FileItemStyle? {
            return if (overrides.hasOverridesFor(name)) {
                FileItemStyle(
                    shape = overrides.shape("fileItem.shape"),
                    minHeight = overrides.dimension("fileItem.minHeight"),
                    horizontalPadding = overrides.dimension("fileItem.horizontalPadding"),
                    verticalPadding = overrides.dimension("fileItem.verticalPadding"),
                    borderWidth = overrides.dimension("fileItem.borderWidth"),
                    iconSize = overrides.iconSize("fileItem.iconSize"),
                    gap = overrides.dimension("fileItem.gap"),
                    progressHeight = overrides.dimension("fileItem.progressHeight")
                )
            } else {
                null
            }
        }
    }
}
