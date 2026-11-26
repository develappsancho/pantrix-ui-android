package com.pantrixui.android.components.container.toolbar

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
 * [PantrixToolbar]'s geometry: the room between two of its items and how tall a line between two groups is. The
 * buttons take Android's touch target, which is room of its own between them: the bar keeps 4dp more, and draws its
 * lines 28dp tall.
 *
 * @property gap The room between two items, and between the last item and the "…" button.
 * @property dividerHeight How tall a [ToolbarItem.Divider] is drawn.
 */
@Immutable
public class ToolbarStyle(
    public val gap: Dp = Dp.Unspecified,
    public val dividerHeight: Dp = Dp.Unspecified
) : PantrixStyle<ToolbarStyle> {
    override fun merge(other: ToolbarStyle?): ToolbarStyle = if (other == null) {
        this
    } else {
        ToolbarStyle(
            gap = other.gap.takeOrElse { gap },
            dividerHeight = other.dividerHeight.takeOrElse { dividerHeight }
        )
    }

    override fun scaled(scale: Float): ToolbarStyle = if (scale == 1f) {
        this
    } else {
        ToolbarStyle(gap = gap.scaledForDensity(scale), dividerHeight = dividerHeight.scaledForDensity(scale))
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is ToolbarStyle && gap == other.gap && dividerHeight == other.dividerHeight
    }

    override fun hashCode(): Int = arrayOf(gap, dividerHeight).contentHashCode()

    override fun toString(): String = "ToolbarStyle(gap=$gap, dividerHeight=$dividerHeight)"

    /** The toolbar's style key: `PantrixTheme.style(ToolbarStyle)`. */
    public companion object : PantrixStyleKey<ToolbarStyle>("toolbar") {
        override val preset: ToolbarStyle = ToolbarStyle(gap = 4.dp, dividerHeight = 28.dp)

        override fun brandOverride(overrides: ComponentTokenOverrides): ToolbarStyle? =
            if (overrides.hasOverridesFor(name)) {
                ToolbarStyle(
                    gap = overrides.dimension("toolbar.gap"),
                    dividerHeight = overrides.dimension("toolbar.dividerHeight")
                )
            } else {
                null
            }
    }
}

/**
 * A [PantrixToolbar]'s own colours, where they are not the theme's. The bar has no fill of its own, and its buttons
 * are drawn in their variants' colours.
 *
 * @property divider The line between two groups: the theme's `divider`.
 */
@Immutable
public data class ToolbarColors(
    public val divider: Color = Color.Unspecified
)

/** These colours with the theme's where one is not set. */
@Composable
@ReadOnlyComposable
internal fun ToolbarColors?.orTheme(): ToolbarColors {
    val own = this ?: ToolbarColors()
    return ToolbarColors(divider = own.divider.takeOrElse { PantrixTheme.colors.divider })
}
