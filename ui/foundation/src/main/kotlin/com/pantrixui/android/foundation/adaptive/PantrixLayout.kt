package com.pantrixui.android.foundation.adaptive

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp

/**
 * The measures a page is laid out by in a window of one width class. `PantrixTheme.layout` gives those of the window
 * in effect:
 * ```
 * Column(Modifier.padding(horizontal = PantrixTheme.layout.margin).maxContentWidth()) { … }
 * Row(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.layout.gutter)) { … }
 * ```
 * The margin and the gutter are air: the interface density scales them as it scales the spacing. The columns are a
 * count and the content's widest is a measure of the content, and the density scales neither.
 *
 * @property margin The room between the edge of the window, or of a pane, and the content: what a page pads its
 *   content by at its sides.
 * @property gutter The room between columns of a grid, and between panes that stand side by side.
 * @property columns How many columns a page's grid has across its room: a part of the page spans some of them, and
 *   [spanWidth] says how wide that is. A phone has 4, a tablet 8 and a wider window 12.
 * @property maxContentWidth How wide a page's content grows at the most: past it, the room of a wide window is left
 *   beside the content, since a line of text across a large tablet is not read. [Dp.Infinity] where the content
 *   takes all the room it has. `Modifier.maxContentWidth()` keeps content to it.
 */
@Immutable
public data class PantrixLayout(
    val margin: Dp,
    val gutter: Dp,
    val columns: Int = 4,
    val maxContentWidth: Dp = Dp.Infinity
) {
    init {
        require(columns >= 1) { "A grid has one column or more: $columns" }
    }

    /**
     * These measures at an interface density: the margin and the gutter multiplied by [factor], the columns and the
     * content's widest as they are.
     */
    public fun scaled(factor: Float): PantrixLayout = if (factor == 1f) {
        this
    } else {
        copy(margin = margin * factor, gutter = gutter * factor)
    }

    /**
     * How wide a part that spans [span] of the [columns] is in [available] room: its columns, and the gutters between
     * them. The columns are as wide as each other, and a gutter stands between each two:
     * ```
     * BoxWithConstraints {
     *     val layout = PantrixTheme.layout
     *     Row(horizontalArrangement = Arrangement.spacedBy(layout.gutter)) {
     *         Article(Modifier.width(layout.spanWidth(maxWidth, span = 8)))
     *         Related(Modifier.width(layout.spanWidth(maxWidth, span = 4)))
     *     }
     * }
     * ```
     * Room too narrow for its gutters leaves the columns no width: a part is then as wide as the gutters it spans.
     *
     * @param available the room the columns share, as wide as the page's content: within its margins.
     * @param span how many of the columns the part spans, from 1 to [columns].
     */
    public fun spanWidth(
        available: Dp,
        span: Int
    ): Dp {
        require(span in 1..columns) { "A part spans 1 to $columns columns: $span" }
        require(available.value.isFinite()) { "The columns share a room of a known width: $available" }
        val column = ((available - gutter * (columns - 1)) / columns).coerceAtLeast(0.dp)
        return column * span + gutter * (span - 1)
    }
}

/**
 * The layout's measures for each width class of a window: what `PantrixTheme.layout` picks from.
 *
 * A phone has little width to give away and a large tablet has it to spare, so the margin and the gutter grow with
 * the window. By default the margin is 16dp, 24dp from Medium and 32dp from Large; the gutter is 16dp, and 24dp from
 * Expanded. Every one of them is a step of the spacing scale. The grid has 4 columns, 8 from Medium and 12 from
 * Expanded, and the content grows without a bound until Large, where it stops at 1040dp.
 *
 * A product gives the theme its own for the classes it has designed, and the rest stay as they are:
 * ```
 * PantrixTheme(layouts = PantrixLayouts(compact = PantrixLayout(margin = 20.dp, gutter = 12.dp))) { … }
 * ```
 * A class given its own measures has the columns and the widest content it is given: left out, they are a phone's, 4
 * columns and no bound. A product that gives a wider class its own measures gives them too:
 * ```
 * PantrixLayouts(large = PantrixLayout(margin = 40.dp, gutter = 24.dp, columns = 12, maxContentWidth = 1200.dp))
 * ```
 *
 * @property compact The measures of a window narrower than 600dp: a phone held upright.
 * @property medium The measures from 600dp: a tablet held upright, an open foldable.
 * @property expanded The measures from 840dp: a tablet on its side.
 * @property large The measures from 1200dp: a large tablet on its side.
 * @property extraLarge The measures from 1600dp. They are [large]'s unless given: few products design that width
 *   apart.
 */
@Immutable
public data class PantrixLayouts(
    val compact: PantrixLayout = PantrixLayout(margin = 16.dp, gutter = 16.dp, columns = 4),
    val medium: PantrixLayout = PantrixLayout(margin = 24.dp, gutter = 16.dp, columns = 8),
    val expanded: PantrixLayout = PantrixLayout(margin = 24.dp, gutter = 24.dp, columns = 12),
    val large: PantrixLayout = PantrixLayout(margin = 32.dp, gutter = 24.dp, columns = 12, maxContentWidth = 1040.dp),
    val extraLarge: PantrixLayout = large
) {
    /** The measures of a window whose width class is [widthClass]. */
    public fun forWidth(widthClass: WindowWidthClass): PantrixLayout = when (widthClass) {
        WindowWidthClass.Compact -> compact
        WindowWidthClass.Medium -> medium
        WindowWidthClass.Expanded -> expanded
        WindowWidthClass.Large -> large
        WindowWidthClass.ExtraLarge -> extraLarge
    }

    /**
     * Density applies here, not at each call site, so one switch rescales the measures of every class.
     *
     * @param factor the interface density's scale: each class's margin and gutter are multiplied by it.
     */
    public fun scaled(factor: Float): PantrixLayouts = if (factor == 1f) {
        this
    } else {
        PantrixLayouts(
            compact = compact.scaled(factor),
            medium = medium.scaled(factor),
            expanded = expanded.scaled(factor),
            large = large.scaled(factor),
            extraLarge = extraLarge.scaled(factor)
        )
    }
}

/**
 * The layout's measures in effect, for every class: what the nearest `PantrixTheme` was given, scaled by its
 * density. `PantrixTheme.layout` picks the class of the window from them.
 */
public val LocalPantrixLayouts: ProvidableCompositionLocal<PantrixLayouts> =
    staticCompositionLocalOf { PantrixLayouts() }

/** Pantrix's layout measures. */
@Composable
public fun rememberPantrixLayouts(): PantrixLayouts {
    return remember { PantrixLayouts() }
}
