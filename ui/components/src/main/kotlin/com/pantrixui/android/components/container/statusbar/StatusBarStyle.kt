package com.pantrixui.android.components.container.statusbar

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
 * [PantrixStatusBar]'s geometry: how tall the bar is, the room at its two ends and the room between two items. Its
 * buttons are pressed past it, up to Android's touch target, rather than made taller.
 *
 * @property height How tall the bar is, under its line: 32dp.
 * @property horizontalPadding The room at the bar's start and its end.
 * @property gap The room between two items. A button is pressed in half of it on either side, where it is narrower
 *   than the touch target.
 */
@Immutable
public class StatusBarStyle(
    public val height: Dp = Dp.Unspecified,
    public val horizontalPadding: Dp = Dp.Unspecified,
    public val gap: Dp = Dp.Unspecified
) : PantrixStyle<StatusBarStyle> {
    override fun merge(other: StatusBarStyle?): StatusBarStyle = if (other == null) {
        this
    } else {
        StatusBarStyle(
            height = other.height.takeOrElse { height },
            horizontalPadding = other.horizontalPadding.takeOrElse { horizontalPadding },
            gap = other.gap.takeOrElse { gap }
        )
    }

    override fun scaled(scale: Float): StatusBarStyle = if (scale == 1f) {
        this
    } else {
        StatusBarStyle(
            height = height.scaledForDensity(scale),
            horizontalPadding = horizontalPadding.scaledForDensity(scale),
            gap = gap.scaledForDensity(scale)
        )
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is StatusBarStyle && height == other.height && horizontalPadding == other.horizontalPadding &&
            gap == other.gap
    }

    override fun hashCode(): Int = arrayOf(height, horizontalPadding, gap).contentHashCode()

    override fun toString(): String =
        "StatusBarStyle(height=$height, horizontalPadding=$horizontalPadding, gap=$gap)"

    /** The status bar's style key: `PantrixTheme.style(StatusBarStyle)`. */
    public companion object : PantrixStyleKey<StatusBarStyle>("statusBar") {
        override val preset: StatusBarStyle = StatusBarStyle(height = 32.dp, horizontalPadding = 12.dp, gap = 16.dp)

        override fun brandOverride(overrides: ComponentTokenOverrides): StatusBarStyle? =
            if (overrides.hasOverridesFor(name)) {
                StatusBarStyle(
                    height = overrides.dimension("statusBar.height"),
                    horizontalPadding = overrides.dimension("statusBar.horizontalPadding"),
                    gap = overrides.dimension("statusBar.gap")
                )
            } else {
                null
            }
    }
}

/**
 * A [PantrixStatusBar]'s own colours, where they are not the theme's.
 *
 * @property container The bar's fill: the theme's `background`, a step from the `surface` of the panes over it.
 * @property line The line over the bar: the theme's `divider`.
 * @property content Its words, a button's among them: the theme's `textSecondary`, quieter than a pane's.
 * @property selected The words of a button that is selected, as one that shows a pane while the pane is shown: the
 *   theme's `primary` colour.
 */
@Immutable
public data class StatusBarColors(
    public val container: Color = Color.Unspecified,
    public val line: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val selected: Color = Color.Unspecified
)

/** These colours with the theme's where one is not set. */
@Composable
@ReadOnlyComposable
internal fun StatusBarColors?.orTheme(): StatusBarColors {
    val theme = PantrixTheme.colors
    val own = this ?: StatusBarColors()
    return StatusBarColors(
        container = own.container.takeOrElse { theme.background },
        line = own.line.takeOrElse { theme.divider },
        content = own.content.takeOrElse { theme.textSecondary },
        selected = own.selected.takeOrElse { theme.primary.color }
    )
}
