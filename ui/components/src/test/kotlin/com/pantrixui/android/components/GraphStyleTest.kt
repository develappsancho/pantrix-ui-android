package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.graph.GraphLinkShape
import com.pantrixui.android.components.data.graph.GraphStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.typography.TypeRole
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

/**
 * The graph's style: a card's frame, the room between layers and cards, the links and the ground; density scales the
 * room and leaves the lines; and a brand, a theme or a call changes one field at a time.
 */
@RunWith(RobolectricTestRunner::class)
class GraphStyleTest {
    @Test
    fun a_card_stands_a_dp_over_the_ground() {
        assertEquals(everywhere(1.dp), GraphStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = GraphStyle.preset
        val merged = base.merge(GraphStyle(layerGap = 80.dp, linkShape = GraphLinkShape.Elbow))
        assertEquals(80.dp, merged.layerGap)
        assertEquals(GraphLinkShape.Elbow, merged.linkShape)
        assertEquals(base.siblingGap, merged.siblingGap)
        assertEquals(base.labelRole, merged.labelRole)
        assertEquals(base, base.merge(GraphStyle()))
        assertSame(base, base.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = GraphStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(
            List(LENGTHS) { Dp.Unspecified },
            listOf(
                unset.elevation,
                unset.borderWidth,
                unset.selectedBorderWidth,
                unset.layerGap,
                unset.siblingGap,
                unset.contentPadding,
                unset.linkWidth,
                unset.arrowSize,
                unset.dotSpacing,
                unset.dotSize,
                unset.zoomPadding
            )
        )
        assertNull(unset.linkShape)
        assertNull(unset.labelRole)
    }

    /** The room between cards follows the density; the edges, the links, the dots and the shadow stay as they are. */
    @Test
    fun density_scales_the_room_and_leaves_the_lines() {
        val style = GraphStyle.preset
        assertSame(style, style.scaled(1f))
        val scaled = style.scaled(1.5f)
        assertEquals(
            listOf(96.dp, 24.dp, 24.dp, 24.dp, 18.dp),
            scaled.run {
                listOf(layerGap, siblingGap, contentPadding, dotSpacing, zoomPadding)
            }
        )
        assertEquals(
            listOf(1.dp, 1.dp, 2.dp, 1.5.dp, 0.dp, 2.dp),
            scaled.run {
                listOf(elevation, borderWidth, selectedBorderWidth, linkWidth, arrowSize, dotSize)
            }
        )
        PantrixDensity.entries.forEach { density ->
            assertEquals(
                style.scaled(density.scale),
                GraphStyle.resolve(density = density),
                "at $density"
            )
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val style = GraphStyle.preset
        val same = style.merge(GraphStyle())
        assertEquals(style, same)
        assertEquals(style.hashCode(), same.hashCode())
        assertNotEquals(style, style.merge(GraphStyle(arrowSize = 6.dp)))
        assertNotEquals(style, style.merge(GraphStyle(labelRole = TypeRole.Code)))
        assertEquals(
            "GraphStyle(shape=${style.shape}, elevation=${1.dp}, borderWidth=${1.dp}, " +
                "selectedBorderWidth=${2.dp}, layerGap=${64.dp}, siblingGap=${16.dp}, contentPadding=${16.dp}, " +
                "linkWidth=${1.5.dp}, linkShape=Curve, arrowSize=${0.dp}, dotSpacing=${16.dp}, dotSize=${2.dp}, " +
                "zoomPadding=${12.dp}, labelRole=Caption)",
            style.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            dimensions = mapOf(
                "graph.layerGap" to 48.dp,
                "graph.siblingGap" to 12.dp,
                "graph.arrowSize" to 6.dp,
                "graph.elevation" to 0.dp
            )
        )
        val style = GraphStyle.brandOverride(brand)
        val set = style?.run { listOf(layerGap, siblingGap, arrowSize, elevation) }
        assertEquals(listOf(48.dp, 12.dp, 6.dp, 0.dp), set)
        assertNull(GraphStyle.brandOverride(ComponentTokenOverrides()))
    }

    private companion object {
        const val LENGTHS = 11

        fun everywhere(elevation: Dp) = GraphStyle(
            shape = ShapeRole.Medium,
            elevation = elevation,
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
    }
}
