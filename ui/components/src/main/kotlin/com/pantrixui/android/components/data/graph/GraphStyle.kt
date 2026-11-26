package com.pantrixui.android.components.data.graph

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.takeOrElse
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.shape.takeOrElse
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.PantrixStyle
import com.pantrixui.android.foundation.token.style.PantrixStyleKey
import com.pantrixui.android.foundation.token.style.scaledForDensity
import com.pantrixui.android.foundation.token.typography.TypeRole

/**
 * [PantrixGraph]'s geometry: its cards' frames, the room between its layers and its cards, its links and its ground.
 *
 * @property shape A card's shape: [ShapeRole.Medium].
 * @property elevation How high a card stands off the ground, by its shadow: 1dp.
 * @property borderWidth How wide the edge around a card is.
 * @property selectedBorderWidth How wide the edge around the chosen card is, in the colour that marks it.
 * @property layerGap The room between two layers, along the way the graph goes, which the links cross and their
 *   labels are written in.
 * @property siblingGap The room between two cards of one layer, and between two subtrees.
 * @property contentPadding The room around the cards, between them and the ground's edge, when the graph is fitted
 *   to its view or scrolled to an end.
 * @property linkWidth How wide a link is drawn.
 * @property linkShape How a link is drawn: [GraphLinkShape.Curve].
 * @property arrowSize How long the head at the end of a link is, which points at the node it goes to: none, as a
 *   tree's links need none. A graph whose links go both ways between two layers shows which way with one.
 * @property dotSpacing How far apart the dots of [GraphGround.Dots] stand, at the graph's own size: they grow and
 *   shrink with it, and are drawn twice as far apart where they would stand closer than half of it.
 * @property dotSize How wide a dot of the ground is.
 * @property zoomPadding How far the graph's own zoom buttons stand from the corner of its view.
 * @property labelRole The type a link's label is written in: [TypeRole.Caption].
 */
@Immutable
@Suppress("LongParameterList") // A graph's geometry, each by its name; a new field goes last.
public class GraphStyle(
    public val shape: ShapeSpec = ShapeSpec.Unspecified,
    public val elevation: Dp = Dp.Unspecified,
    public val borderWidth: Dp = Dp.Unspecified,
    public val selectedBorderWidth: Dp = Dp.Unspecified,
    public val layerGap: Dp = Dp.Unspecified,
    public val siblingGap: Dp = Dp.Unspecified,
    public val contentPadding: Dp = Dp.Unspecified,
    public val linkWidth: Dp = Dp.Unspecified,
    public val linkShape: GraphLinkShape? = null,
    public val arrowSize: Dp = Dp.Unspecified,
    public val dotSpacing: Dp = Dp.Unspecified,
    public val dotSize: Dp = Dp.Unspecified,
    public val zoomPadding: Dp = Dp.Unspecified,
    public val labelRole: TypeRole? = null
) : PantrixStyle<GraphStyle> {
    override fun merge(other: GraphStyle?): GraphStyle = if (other == null) {
        this
    } else {
        GraphStyle(
            shape = other.shape.takeOrElse { shape },
            elevation = other.elevation.takeOrElse { elevation },
            borderWidth = other.borderWidth.takeOrElse { borderWidth },
            selectedBorderWidth = other.selectedBorderWidth.takeOrElse { selectedBorderWidth },
            layerGap = other.layerGap.takeOrElse { layerGap },
            siblingGap = other.siblingGap.takeOrElse { siblingGap },
            contentPadding = other.contentPadding.takeOrElse { contentPadding },
            linkWidth = other.linkWidth.takeOrElse { linkWidth },
            linkShape = other.linkShape ?: linkShape,
            arrowSize = other.arrowSize.takeOrElse { arrowSize },
            dotSpacing = other.dotSpacing.takeOrElse { dotSpacing },
            dotSize = other.dotSize.takeOrElse { dotSize },
            zoomPadding = other.zoomPadding.takeOrElse { zoomPadding },
            labelRole = other.labelRole ?: labelRole
        )
    }

    // The edges, the links and the dots stay hairlines, and the shadow its height: a denser screen needs them no
    // thinner. The room between cards follows the density.
    override fun scaled(scale: Float): GraphStyle = if (scale == 1f) {
        this
    } else {
        GraphStyle(
            shape = shape,
            elevation = elevation,
            borderWidth = borderWidth,
            selectedBorderWidth = selectedBorderWidth,
            layerGap = layerGap.scaledForDensity(scale),
            siblingGap = siblingGap.scaledForDensity(scale),
            contentPadding = contentPadding.scaledForDensity(scale),
            linkWidth = linkWidth,
            linkShape = linkShape,
            arrowSize = arrowSize,
            dotSpacing = dotSpacing.scaledForDensity(scale),
            dotSize = dotSize,
            zoomPadding = zoomPadding.scaledForDensity(scale),
            labelRole = labelRole
        )
    }

    /** Every field, in the order they are declared: what two styles are told apart by. */
    private fun fields(): List<Any?> = listOf(
        shape,
        elevation,
        borderWidth,
        selectedBorderWidth,
        layerGap,
        siblingGap,
        contentPadding,
        linkWidth,
        linkShape,
        arrowSize,
        dotSpacing,
        dotSize,
        zoomPadding,
        labelRole
    )

    override fun equals(other: Any?): Boolean = this === other || (other is GraphStyle && fields() == other.fields())

    override fun hashCode(): Int = fields().hashCode()

    override fun toString(): String = "GraphStyle(shape=$shape, elevation=$elevation, borderWidth=$borderWidth, " +
        "selectedBorderWidth=$selectedBorderWidth, layerGap=$layerGap, siblingGap=$siblingGap, " +
        "contentPadding=$contentPadding, linkWidth=$linkWidth, linkShape=$linkShape, arrowSize=$arrowSize, " +
        "dotSpacing=$dotSpacing, dotSize=$dotSize, zoomPadding=$zoomPadding, labelRole=$labelRole)"

    /** The graph's style key: `PantrixTheme.style(GraphStyle)`. */
    public companion object : PantrixStyleKey<GraphStyle>("graph") {
        override val preset: GraphStyle = GraphStyle(
            shape = ShapeRole.Medium,
            elevation = 1.dp,
            borderWidth = 1.dp,
            selectedBorderWidth = 2.dp,
            layerGap = 64.dp,
            siblingGap = 16.dp,
            contentPadding = 16.dp,
            linkWidth = 1.5.dp,
            linkShape = GraphLinkShape.Curve,
            arrowSize = 0.dp,
            dotSpacing = 16.dp,
            dotSize = 2.dp,
            zoomPadding = 12.dp,
            labelRole = TypeRole.Caption
        )

        override fun brandOverride(overrides: ComponentTokenOverrides): GraphStyle? =
            if (overrides.hasOverridesFor(name)) {
                GraphStyle(
                    shape = overrides.shape("graph.shape"),
                    elevation = overrides.dimension("graph.elevation"),
                    borderWidth = overrides.dimension("graph.borderWidth"),
                    selectedBorderWidth = overrides.dimension("graph.selectedBorderWidth"),
                    layerGap = overrides.dimension("graph.layerGap"),
                    siblingGap = overrides.dimension("graph.siblingGap"),
                    contentPadding = overrides.dimension("graph.contentPadding"),
                    linkWidth = overrides.dimension("graph.linkWidth"),
                    arrowSize = overrides.dimension("graph.arrowSize"),
                    dotSpacing = overrides.dimension("graph.dotSpacing"),
                    dotSize = overrides.dimension("graph.dotSize"),
                    zoomPadding = overrides.dimension("graph.zoomPadding")
                )
            } else {
                null
            }
    }
}
