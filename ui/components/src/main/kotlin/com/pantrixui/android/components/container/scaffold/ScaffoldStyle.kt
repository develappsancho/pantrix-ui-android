package com.pantrixui.android.components.container.scaffold

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey

/**
 * [PantrixScaffold]'s one decision of its own: how wide it has to be before its adaptive navigation moves from the
 * bottom edge to the start edge.
 *
 * The scaffold measures its own width, not the window's, so a scaffold in one pane of a wider window decides by the
 * space it has. The width does not follow the density. On a foldable held like a laptop on a table the navigation
 * stays along the bottom edge at any width: that is the window's posture, not a style. A scaffold's colours are not
 * part of its style: its container is `background` by default, and its insets come from the window.
 *
 * @property sideNavigationMinWidth The narrowest a scaffold is when its adaptive navigation sits along the start edge;
 *   a narrower scaffold puts it along the bottom edge. 600dp, the width at which Material 3 moves navigation from a
 *   bar to a rail.
 */
@Immutable
public class ScaffoldStyle(
    public val sideNavigationMinWidth: Dp = Dp.Unspecified
) : PantrixStyle<ScaffoldStyle> {
    override fun merge(other: ScaffoldStyle?): ScaffoldStyle {
        return if (other == null) {
            this
        } else {
            ScaffoldStyle(sideNavigationMinWidth = other.sideNavigationMinWidth.takeOrElse { sideNavigationMinWidth })
        }
    }

    /** Nothing here is air: the width navigation moves at is a breakpoint, and stays where it is. */
    override fun scaled(scale: Float): ScaffoldStyle = this

    override fun equals(other: Any?): Boolean = this === other ||
        (other is ScaffoldStyle && sideNavigationMinWidth == other.sideNavigationMinWidth)

    override fun hashCode(): Int = sideNavigationMinWidth.hashCode()

    override fun toString(): String = "ScaffoldStyle(sideNavigationMinWidth=$sideNavigationMinWidth)"

    /** The scaffold's style key: `PantrixTheme.style(ScaffoldStyle)`. */
    public companion object : PantrixStyleKey<ScaffoldStyle>("scaffold") {
        override val preset: ScaffoldStyle = ScaffoldStyle(sideNavigationMinWidth = 600.dp)

        override fun brandOverride(overrides: ComponentTokenOverrides): ScaffoldStyle? {
            return if (overrides.hasOverridesFor(name)) {
                ScaffoldStyle(sideNavigationMinWidth = overrides.dimension("scaffold.sideNavigationMinWidth"))
            } else {
                null
            }
        }
    }
}
