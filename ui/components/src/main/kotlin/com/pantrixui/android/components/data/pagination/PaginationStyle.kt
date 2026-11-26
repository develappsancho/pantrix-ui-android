package com.pantrixui.android.components.data.pagination

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.components.elements.focus.focusRingWhereItStands
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentOn
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/** How a [PantrixPagination] lays out its pages. */
public enum class PaginationLayout {
    /**
     * Previous, the pages by their numbers with the far ones folded into gaps, and next: where people jump between
     * pages. A row too narrow for it is laid out as [Compact].
     */
    Numbered,

    /** Previous, "Page 3 of 10", and next: where people step from one page to the one after it. */
    Compact
}

/**
 * [PantrixPagination]'s layout and geometry.
 *
 * Each item, a page's number, previous and next, is [itemSize] square at the least, in [itemShape], and [itemGap]
 * from the one beside it; around it Android's touch target is kept free. The gap follows the density; the
 * items do not.
 *
 * @property layout How the pages are laid out: by their numbers, in a row that has the room.
 * @property itemSize A page's number, previous and next: 40dp. A number too long for it makes its item wider. The
 *   icons in previous and next are half of it and 4dp.
 * @property itemShape The corners of an item, of its fill where it is the page on screen and of its ring: round.
 * @property itemGap Between two neighbours of the row.
 */
@Immutable
public class PaginationStyle(
    public val layout: PaginationLayout? = null,
    public val itemSize: Dp = Dp.Unspecified,
    public val itemShape: ShapeSpec = ShapeSpec.Unspecified,
    public val itemGap: Dp = Dp.Unspecified
) : PantrixStyle<PaginationStyle> {
    override fun merge(other: PaginationStyle?): PaginationStyle = if (other == null) {
        this
    } else {
        PaginationStyle(
            layout = other.layout ?: layout,
            itemSize = other.itemSize.takeOrElse { itemSize },
            itemShape = other.itemShape.takeOrElse { itemShape },
            itemGap = other.itemGap.takeOrElse { itemGap }
        )
    }

    override fun scaled(scale: Float): PaginationStyle = if (scale == 1f) {
        this
    } else {
        PaginationStyle(
            layout = layout,
            itemSize = itemSize,
            itemShape = itemShape,
            itemGap = itemGap.scaledForDensity(scale)
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is PaginationStyle && layout == other.layout && itemSize == other.itemSize &&
            itemShape == other.itemShape && itemGap == other.itemGap
    }

    override fun hashCode(): Int = arrayOf(layout, itemSize, itemShape, itemGap).contentHashCode()

    override fun toString(): String =
        "PaginationStyle(layout=$layout, itemSize=$itemSize, itemShape=$itemShape, itemGap=$itemGap)"

    /** The pagination's style key: `PantrixTheme.style(PaginationStyle)`. */
    public companion object : PantrixStyleKey<PaginationStyle>("pagination") {
        override val preset: PaginationStyle = PaginationStyle(
            layout = PaginationLayout.Numbered,
            itemSize = 40.dp,
            itemShape = ShapeRole.Full,
            itemGap = 4.dp
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): PaginationStyle? {
            return if (overrides.hasOverridesFor(name)) {
                PaginationStyle(
                    itemSize = overrides.dimension("pagination.itemSize"),
                    itemShape = overrides.shape("pagination.itemShape"),
                    itemGap = overrides.dimension("pagination.itemGap")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What a [PantrixPagination] is painted with, for a row that does not take the theme's colours: a colour that is set
 * is used, and one that is left out stays the theme's.
 *
 * ```
 * PantrixPagination(…, colors = PaginationColors(selectedContainer = PantrixTheme.colors.success.container))
 * ```
 *
 * A row has no fill of its own and stands on what is behind it. On a fill, which says what is written on it, all of
 * the row is written in that: the theme's texts and its brand's fill are colours for the theme's own grounds. The
 * page on screen is told there by a fill that is a share of the same colour.
 *
 * @property content The numbers of the pages that are not on screen, and the words of a row that has no room for
 *   numbers. The theme's `textPrimary`.
 * @property control Previous and next, and the marks that stand for the pages folded away. The theme's
 *   `textSecondary`.
 * @property selectedContainer The fill of the page on screen. The primary role's `container`.
 * @property selectedContent The number of the page on screen: what the theme pairs with [selectedContainer], which is
 *   the primary role's `onContainer` on the fill the row has by itself. The theme has no pair for a fill that is none
 *   of its roles' and writes on it as on the row's own: give such a fill its number too.
 */
@Immutable
public data class PaginationColors(
    public val content: Color = Color.Unspecified,
    public val control: Color = Color.Unspecified,
    public val selectedContainer: Color = Color.Unspecified,
    public val selectedContent: Color = Color.Unspecified
)

/**
 * What a row is drawn in where it stands, each colour settled.
 *
 * @property ring The focus ring around an item: it is drawn outside the item, on what the row stands on.
 */
@Immutable
internal data class PaginationPaint(
    val content: Color,
    val control: Color,
    val selectedContainer: Color,
    val selectedContent: Color,
    val disabled: Color,
    val disabledContainer: Color,
    val disabledContent: Color,
    val ring: Color
) {
    /**
     * A page's fill and what its number is written in. [current] is the page on screen, and [enabled] whether the
     * row can be pressed.
     */
    fun page(
        current: Boolean,
        enabled: Boolean
    ): Pair<Color, Color> = when {
        current && enabled -> selectedContainer to selectedContent
        current -> disabledContainer to disabledContent
        enabled -> Color.Transparent to content
        else -> Color.Transparent to disabled
    }

    /** What previous, next and a gap's mark are drawn in. */
    fun control(enabled: Boolean): Color = if (enabled) control else disabled

    /** What the words of a row without numbers are written in. */
    fun words(enabled: Boolean): Color = if (enabled) content else disabled
}

/** These colours with the theme's where one is not set: what a row is drawn in, where it stands. */
@Composable
@ReadOnlyComposable
internal fun PaginationColors?.orTheme(): PaginationPaint {
    val theme = PantrixTheme.colors
    val primary = theme.primary
    val own = this ?: PaginationColors()
    // What is written on the fill the row stands on. A ground gives its content no colour, or one of the theme's own
    // inks, as a card does: the row is on a ground then, and the theme's colours are for it.
    val written = LocalPantrixContentColor.current
    val onAFill = written.isSpecified && written != theme.onSurface && written != theme.textPrimary &&
        written != theme.textSecondary
    val content = own.content.takeOrElse { if (onAFill) written else theme.textPrimary }
    val selectedContainer = own.selectedContainer.takeOrElse {
        if (onAFill) written.times(SELECTED_ON_A_FILL) else primary.container
    }
    val selectedContent = own.selectedContent.takeOrElse {
        val paired = theme.contentOn(own.selectedContainer, usual = primary.container, otherwise = primary.onContainer)
        // A share of what is written on the fill is no fill a role has: the number on it is written as the others.
        if (onAFill && !own.selectedContainer.isSpecified) content else paired
    }
    val faded = content.times(DISABLED_ON_A_FILL)
    return PaginationPaint(
        content = content,
        control = own.control.takeOrElse { if (onAFill) written else theme.textSecondary },
        selectedContainer = selectedContainer,
        selectedContent = selectedContent,
        disabled = if (onAFill) faded else theme.textDisabled,
        disabledContainer = if (onAFill) faded.times(SELECTED_ON_A_FILL) else theme.disabledContainer,
        disabledContent = if (onAFill) faded else theme.disabledContent,
        ring = focusRingWhereItStands()
    )
}

/** This colour at [share] of its own strength. */
private fun Color.times(share: Float): Color = copy(alpha = alpha * share)

/** How much of what is written on a fill the fill of the page on screen is, where the row stands on one. */
private const val SELECTED_ON_A_FILL = 0.16f

/** How much of its colour a row that cannot be pressed keeps on a fill, as a menu's row and a sidebar's do. */
private const val DISABLED_ON_A_FILL = 0.38f
