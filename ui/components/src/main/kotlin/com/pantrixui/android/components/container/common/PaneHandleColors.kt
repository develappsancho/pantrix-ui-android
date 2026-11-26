package com.pantrixui.android.components.container.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import com.pantrixui.android.components.container.listdetail.PantrixListDetailScaffold
import com.pantrixui.android.components.container.supportingpane.PantrixSupportingPaneScaffold
import com.pantrixui.android.components.container.twopane.PantrixTwoPane
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * What the handle between two panes is painted with, for a call that does not take the theme's colours: a colour that
 * is set is used, and one that is left out stays the theme's. The handle is the one of a [PantrixTwoPane] given
 * `onFirstSizeChange`, and of a resizable [PantrixListDetailScaffold] or [PantrixSupportingPaneScaffold].
 *
 * ```
 * PantrixTwoPane(…, handleColors = PaneHandleColors(bar = PantrixTheme.colors.borderStrong))
 * ```
 *
 * @property bar The handle's bar while nothing holds it, as it is drawn, with its own alpha. The theme's
 *   `textSecondary` at 40%: faint, as a sheet's drag handle is.
 * @property hoveredBar The bar under the pointer and while it is dragged. The theme's `textSecondary`.
 * @property focusedBar The bar while a keyboard's focus is on the handle. The theme's `focusRing`.
 */
@Immutable
public data class PaneHandleColors(
    public val bar: Color = Color.Unspecified,
    public val hoveredBar: Color = Color.Unspecified,
    public val focusedBar: Color = Color.Unspecified
)

/** These colours with the theme's where one is not set: what a pane's handle is drawn in. */
@Composable
@ReadOnlyComposable
internal fun PaneHandleColors?.orTheme(): PaneHandleColors {
    val theme = PantrixTheme.colors
    val own = this ?: PaneHandleColors()
    return PaneHandleColors(
        bar = own.bar.takeOrElse { theme.textSecondary.copy(alpha = HANDLE_ALPHA) },
        hoveredBar = own.hoveredBar.takeOrElse { theme.textSecondary },
        focusedBar = own.focusedBar.takeOrElse { theme.focusRing }
    )
}

/** The handle's bar is the secondary text's colour at this alpha while nothing holds it: a sheet's handle's. */
internal const val HANDLE_ALPHA = 0.4f
