package com.pantrixui.android.components.data.graph

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import com.pantrixui.android.foundation.diagnostics.ContrastNeed
import com.pantrixui.android.foundation.diagnostics.ContrastPair
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.contentOn

/**
 * What a [PantrixGraph] is painted with, where it does not take the theme's colours: a colour that is set is used, and
 * one that is left out stays the theme's.
 *
 * ```
 * // The chosen card marked in the success role, the rest as the theme has it.
 * PantrixGraph(…, colors = GraphColors(selectedBorder = PantrixTheme.colors.success.color))
 * ```
 *
 * @property ground The fill behind the cards: the theme's `background`, a step from the `surface` the cards are.
 * @property dots The dots of [GraphGround.Dots]: the theme's `divider`.
 * @property node A card's fill: the theme's `surface`.
 * @property content What a card's content is written in where it sets no colour of its own: what reads on [node],
 *   the theme's `textPrimary` on its own surface.
 * @property border The edge around a card: the theme's `border`.
 * @property selectedBorder The edge around the chosen card, which marks it: the primary role's colour.
 * @property link A link: the theme's `textDisabled`, quieter than the cards it joins.
 * @property linkLabel A link's label, written on a patch of [ground] over the link: the theme's `textSecondary`.
 * @property focusRing The ring around the card the keys are on: the theme's `focusRing`.
 */
@Immutable
public data class GraphColors(
    public val ground: Color = Color.Unspecified,
    public val dots: Color = Color.Unspecified,
    public val node: Color = Color.Unspecified,
    public val content: Color = Color.Unspecified,
    public val border: Color = Color.Unspecified,
    public val selectedBorder: Color = Color.Unspecified,
    public val link: Color = Color.Unspecified,
    public val linkLabel: Color = Color.Unspecified,
    public val focusRing: Color = Color.Unspecified
)

/** These colours with the theme's where one is not set: what a graph is drawn in where it stands. */
@Composable
@ReadOnlyComposable
internal fun GraphColors?.orTheme(): GraphColors {
    val theme = PantrixTheme.colors
    val own = this ?: GraphColors()
    val node = own.node.takeOrElse { theme.surface }
    return GraphColors(
        ground = own.ground.takeOrElse { theme.background },
        dots = own.dots.takeOrElse { theme.divider },
        node = node,
        content = own.content.takeOrElse {
            theme.contentOn(own.node, usual = theme.surface, otherwise = theme.textPrimary)
        },
        border = own.border.takeOrElse { theme.border },
        selectedBorder = own.selectedBorder.takeOrElse { theme.primary.color },
        link = own.link.takeOrElse { theme.textDisabled },
        linkLabel = own.linkLabel.takeOrElse { theme.textSecondary },
        focusRing = own.focusRing.takeOrElse { theme.focusRing }
    )
}

/** What a graph's diagnostics hold of its colours: what is written on what it stands on, and the marks of a state. */
internal fun GraphColors.contrastPairs(): List<ContrastPair> = listOf(
    ContrastPair("content on node", content, node, ContrastNeed.Text),
    ContrastPair("linkLabel on ground", linkLabel, ground, ContrastNeed.Text),
    ContrastPair("selectedBorder on ground", selectedBorder, ground, ContrastNeed.Mark)
)
