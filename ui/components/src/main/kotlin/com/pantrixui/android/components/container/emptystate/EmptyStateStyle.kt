package com.pantrixui.android.components.container.emptystate

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity

/**
 * [PantrixEmptyState]'s geometry: the circle its icon stands in, the room around what it holds and between its parts,
 * and how wide its words run.
 *
 * The room follows the density; the circle, the icon and the width of the words do not: they are not air.
 *
 * @property iconSize The icon's own size: 32dp.
 * @property iconContainerSize The circle the icon stands in the middle of: 64dp.
 * @property padding The room between the edge of what the empty state stands in and what it holds: 24dp.
 * @property iconGap The room between the circle and the title: 16dp.
 * @property textGap The room between the title and the description: 4dp.
 * @property actionGap The room between the words and the action under them: 16dp.
 * @property maxTextWidth How wide the title and the description run at the most, in the middle of a wide room: a line
 *   that runs across a whole window is not read. 360dp.
 */
@Immutable
public class EmptyStateStyle(
    public val iconSize: Dp = Dp.Unspecified,
    public val iconContainerSize: Dp = Dp.Unspecified,
    public val padding: Dp = Dp.Unspecified,
    public val iconGap: Dp = Dp.Unspecified,
    public val textGap: Dp = Dp.Unspecified,
    public val actionGap: Dp = Dp.Unspecified,
    public val maxTextWidth: Dp = Dp.Unspecified
) : PantrixStyle<EmptyStateStyle> {
    override fun merge(other: EmptyStateStyle?): EmptyStateStyle {
        return if (other == null) {
            this
        } else {
            EmptyStateStyle(
                iconSize = other.iconSize.takeOrElse { iconSize },
                iconContainerSize = other.iconContainerSize.takeOrElse { iconContainerSize },
                padding = other.padding.takeOrElse { padding },
                iconGap = other.iconGap.takeOrElse { iconGap },
                textGap = other.textGap.takeOrElse { textGap },
                actionGap = other.actionGap.takeOrElse { actionGap },
                maxTextWidth = other.maxTextWidth.takeOrElse { maxTextWidth }
            )
        }
    }

    /** The room is air, and follows the density. The circle, the icon and the width of the words stay as they are. */
    override fun scaled(scale: Float): EmptyStateStyle = if (scale == 1f) {
        this
    } else {
        EmptyStateStyle(
            iconSize = iconSize,
            iconContainerSize = iconContainerSize,
            padding = padding.scaledForDensity(scale),
            iconGap = iconGap.scaledForDensity(scale),
            textGap = textGap.scaledForDensity(scale),
            actionGap = actionGap.scaledForDensity(scale),
            maxTextWidth = maxTextWidth
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is EmptyStateStyle &&
            iconSize == other.iconSize && iconContainerSize == other.iconContainerSize && padding == other.padding &&
            iconGap == other.iconGap && textGap == other.textGap && actionGap == other.actionGap &&
            maxTextWidth == other.maxTextWidth
    }

    override fun hashCode(): Int =
        arrayOf(iconSize, iconContainerSize, padding, iconGap, textGap, actionGap, maxTextWidth).contentHashCode()

    override fun toString(): String = "EmptyStateStyle(iconSize=$iconSize, iconContainerSize=$iconContainerSize, " +
        "padding=$padding, iconGap=$iconGap, textGap=$textGap, actionGap=$actionGap, maxTextWidth=$maxTextWidth)"

    /** The empty state's style key: `PantrixTheme.style(EmptyStateStyle)`. */
    public companion object : PantrixStyleKey<EmptyStateStyle>("emptyState") {
        override val preset: EmptyStateStyle = EmptyStateStyle(
            iconSize = 32.dp,
            iconContainerSize = 64.dp,
            padding = 24.dp,
            iconGap = 16.dp,
            textGap = 4.dp,
            actionGap = 16.dp,
            maxTextWidth = 360.dp
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): EmptyStateStyle? {
            return if (overrides.hasOverridesFor(name)) {
                EmptyStateStyle(
                    iconSize = overrides.dimension("emptyState.iconSize"),
                    iconContainerSize = overrides.dimension("emptyState.iconContainerSize"),
                    padding = overrides.dimension("emptyState.padding"),
                    iconGap = overrides.dimension("emptyState.iconGap"),
                    textGap = overrides.dimension("emptyState.textGap"),
                    actionGap = overrides.dimension("emptyState.actionGap"),
                    maxTextWidth = overrides.dimension("emptyState.maxTextWidth")
                )
            } else {
                null
            }
        }
    }
}

/**
 * What [PantrixEmptyState] is painted with, where it is not the theme's: a colour that is set is used, and one that is
 * left out stays the theme's.
 *
 * ```
 * PantrixEmptyState(
 *     title = stringResource(R.string.no_results),
 *     icon = PantrixIcons.Search,
 *     colors = EmptyStateColors(iconContainer = brand.container, icon = brand.onContainer)
 * )
 * ```
 *
 * @property icon The icon: the `onContainer` of the theme's neutral role.
 * @property iconContainer The circle behind the icon: the `container` of the theme's neutral role.
 * @property title The title: the theme's `textPrimary`.
 * @property description The description: the theme's `textSecondary`.
 */
@Immutable
public data class EmptyStateColors(
    public val icon: Color = Color.Unspecified,
    public val iconContainer: Color = Color.Unspecified,
    public val title: Color = Color.Unspecified,
    public val description: Color = Color.Unspecified
)

/** These colours with the theme's where one is not set: what an empty state is drawn in. */
@Composable
@ReadOnlyComposable
internal fun EmptyStateColors?.orTheme(): EmptyStateColors {
    val theme = PantrixTheme.colors
    val own = this ?: EmptyStateColors()
    return EmptyStateColors(
        icon = own.icon.takeOrElse { theme.neutral.onContainer },
        iconContainer = own.iconContainer.takeOrElse { theme.neutral.container },
        title = own.title.takeOrElse { theme.textPrimary },
        description = own.description.takeOrElse { theme.textSecondary }
    )
}
