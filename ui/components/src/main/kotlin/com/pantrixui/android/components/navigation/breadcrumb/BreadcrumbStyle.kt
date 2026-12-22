package com.pantrixui.android.components.navigation.breadcrumb

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.iconsize.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * [PantrixBreadcrumb]'s geometry: the room between a page and the mark beside it, how large that mark is, and how
 * large a page's own icon is. A trail of pages is a line of text, with 16dp marks, icons of the icon size scale's `md`,
 * 4dp from the words. The room follows the density; the mark and the icon do not. The pages above the one on screen are
 * underlined, as every link on Android is.
 *
 * @property itemGap Between a page's name and the mark that parts it from the next, and between a page's icon and
 *   its name.
 * @property separatorSize The mark between two pages, and the button that stands for the pages a trail has folded.
 * @property iconSize A page's own icon, before its name or in its place.
 * @property minHeight The least height of the trail's row: Android's touch target where it is not set, so that
 *   nothing else lies under a touch beside a page. A lower one fits a trail to a line of text over a page's title; a
 *   touch beside a page still reaches it, as the theme gives a small target its room for a touch without room in the
 *   layout.
 * @property separator The mark between two pages: an arrow, [BreadcrumbSeparator.Chevron], where it is not set, or a
 *   slash written in the trail's type, [BreadcrumbSeparator.Slash], as a path is written. Either takes
 *   [separatorSize]'s room, the slash in its middle.
 */
@Immutable
public class BreadcrumbStyle(
    public val itemGap: Dp = Dp.Unspecified,
    public val separatorSize: Dp = Dp.Unspecified,
    public val iconSize: IconSizeSpec = IconSizeSpec.Unspecified,
    public val minHeight: Dp = Dp.Unspecified,
    public val separator: BreadcrumbSeparator? = null
) : PantrixStyle<BreadcrumbStyle> {
    override fun merge(other: BreadcrumbStyle?): BreadcrumbStyle = if (other == null) {
        this
    } else {
        BreadcrumbStyle(
            itemGap = other.itemGap.takeOrElse { itemGap },
            separatorSize = other.separatorSize.takeOrElse { separatorSize },
            iconSize = other.iconSize.takeOrElse { iconSize },
            minHeight = other.minHeight.takeOrElse { minHeight },
            separator = other.separator ?: separator
        )
    }

    override fun scaled(scale: Float): BreadcrumbStyle = if (scale == 1f) {
        this
    } else {
        BreadcrumbStyle(
            itemGap = itemGap.scaledForDensity(scale),
            separatorSize = separatorSize,
            iconSize = iconSize,
            minHeight = minHeight.scaledForDensity(scale),
            separator = separator
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is BreadcrumbStyle && itemGap == other.itemGap && separatorSize == other.separatorSize &&
            iconSize == other.iconSize && minHeight == other.minHeight && separator == other.separator
    }

    override fun hashCode(): Int = arrayOf(itemGap, separatorSize, iconSize, minHeight, separator).contentHashCode()

    override fun toString(): String = "BreadcrumbStyle(itemGap=$itemGap, separatorSize=$separatorSize, " +
        "iconSize=$iconSize, minHeight=$minHeight, separator=$separator)"

    /** The breadcrumb's style key: `PantrixTheme.style(BreadcrumbStyle)`. */
    public companion object : PantrixStyleKey<BreadcrumbStyle>("breadcrumb") {
        override val preset: BreadcrumbStyle = BreadcrumbStyle(
            itemGap = 4.dp,
            separatorSize = 16.dp,
            iconSize = IconSizeRole.Medium,
            separator = BreadcrumbSeparator.Chevron
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): BreadcrumbStyle? {
            return if (overrides.hasOverridesFor(name)) {
                BreadcrumbStyle(
                    itemGap = overrides.dimension("breadcrumb.itemGap"),
                    separatorSize = overrides.dimension("breadcrumb.separatorSize"),
                    iconSize = overrides.iconSize("breadcrumb.iconSize"),
                    minHeight = overrides.dimension("breadcrumb.minHeight")
                )
            } else {
                null
            }
        }
    }
}

/**
 * The mark between two pages of a [PantrixBreadcrumb]'s trail, which [BreadcrumbStyle.separator] chooses. Either
 * points the way the trail is read, and a screen reader passes over it.
 */
public enum class BreadcrumbSeparator {
    /** An arrow towards the next page, turned round where the language is read from right to left: the theme's. */
    Chevron,

    /** A slash, as a path is written, in the trail's type: the same in every language. */
    Slash
}

/**
 * What a [PantrixBreadcrumb] is painted with, for a trail that does not take the theme's colours: a colour that is
 * set is used, and one that is left out stays the theme's.
 *
 * ```
 * PantrixBreadcrumb(…, colors = BreadcrumbColors(link = PantrixTheme.colors.success.color))
 * ```
 *
 * A trail has no fill of its own and stands on what is behind it. On a fill, which says what is written on it, all of
 * the trail is written in that: the theme's link, its texts and its marks are colours for the theme's own grounds. A
 * link is told from the page on screen by its underline there.
 *
 * @property link The pages above the one on screen, which are links, and their icons. The primary role's `color`.
 * @property current The page on screen, the trail's last, and its icon. The theme's `textPrimary`.
 * @property separator The marks between two pages, and the button that shows the pages a long trail has folded
 *   away. The theme's `textSecondary`.
 */
@Immutable
public data class BreadcrumbColors(
    public val link: Color = Color.Unspecified,
    public val current: Color = Color.Unspecified,
    public val separator: Color = Color.Unspecified
)

/** These colours with the theme's where one is not set: what a trail is drawn in, where it stands. */
@Composable
@ReadOnlyComposable
internal fun BreadcrumbColors?.orTheme(): BreadcrumbColors {
    val theme = PantrixTheme.colors
    val own = this ?: BreadcrumbColors()
    // What is written on the fill the trail stands on, or nothing on the theme's own grounds.
    val around = LocalPantrixContentColor.current
    return BreadcrumbColors(
        link = own.link.takeOrElse { around.takeOrElse { theme.primary.color } },
        current = own.current.takeOrElse { around.takeOrElse { theme.textPrimary } },
        separator = own.separator.takeOrElse { around.takeOrElse { theme.textSecondary } }
    )
}
