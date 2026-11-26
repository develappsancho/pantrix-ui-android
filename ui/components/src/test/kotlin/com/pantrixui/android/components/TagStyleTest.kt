package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.tag.TagStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.pantrixStyles
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

/**
 * A tag's style: its corners, its height, the room around its words, the icon's and the dot's sizes and its edge,
 * of which density scales the room and leaves the marks, and which a brand, a theme or a call can change one at a
 * time.
 */
@RunWith(RobolectricTestRunner::class)
class TagStyleTest {
    /** Lower than a chip, 24dp, and with small corners where a chip is round. */
    @Test
    fun a_tag_is_lower_than_a_chip() {
        assertEquals(ANDROID, TagStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        CHANGES.forEach { (name, one) ->
            val expected = one(ANDROID)
            assertNotEquals(ANDROID, expected, "$name is changed to what it was")
            assertEquals(expected, ANDROID.merge(one(TagStyle())), "$name alone")
        }
        assertEquals(ANDROID, ANDROID.merge(TagStyle()))
        assertSame(ANDROID, ANDROID.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = TagStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(List(DIMENSIONS) { Dp.Unspecified }, unset.dimensions())
    }

    /** The height and the room around the words are air. The icon, the dot, the edge and the corners are marks. */
    @Test
    fun density_scales_the_height_and_the_room_and_leaves_the_marks() {
        assertSame(ANDROID, ANDROID.scaled(1f))
        val scaled = ANDROID.scaled(1.5f)
        assertEquals(listOf(36.dp, 12.dp, 6.dp, 14.dp, 1.dp, 6.dp), scaled.dimensions())
        assertEquals(ANDROID.shape, scaled.shape)
        PantrixDensity.entries.forEach { density ->
            val resolved = TagStyle.resolve(density = density)
            assertEquals(ANDROID.scaled(density.scale), resolved, "at $density")
        }
        assertEquals(TagStyle(height = 30.dp), TagStyle(height = 20.dp).scaled(1.5f))
        assertEquals(TagStyle(dotSize = 8.dp), TagStyle(dotSize = 8.dp).scaled(1.5f))
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = ANDROID.with()
        assertEquals(ANDROID, same)
        assertEquals(ANDROID.hashCode(), same.hashCode())
        val others = CHANGES.map { (_, one) -> one(ANDROID) }
        others.forEach { other -> assertNotEquals(ANDROID, other) }
        assertEquals(others.size + 1, (others + ANDROID).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(ANDROID, ShapeRole.ExtraSmall)
        assertEquals(
            "TagStyle(shape=ExtraSmall, height=${24.dp}, horizontalPadding=${8.dp}, iconPadding=${4.dp}, " +
                "iconSize=${14.dp}, borderWidth=${1.dp}, dotSize=${6.dp})",
            ANDROID.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("tag.shape" to ShapeRole.Full),
            dimensions = mapOf(
                "tag.height" to 28.dp,
                "tag.horizontalPadding" to 10.dp,
                "tag.iconPadding" to 6.dp,
                "tag.iconSize" to 16.dp,
                "tag.borderWidth" to 2.dp,
                "tag.dotSize" to 8.dp
            )
        )
        val branded = TagStyle(
            shape = ShapeRole.Full,
            height = 28.dp,
            horizontalPadding = 10.dp,
            iconPadding = 6.dp,
            iconSize = 16.dp,
            borderWidth = 2.dp,
            dotSize = 8.dp
        )
        assertEquals(branded, TagStyle.brandOverride(brand))
        val dotOnly = ComponentTokenOverrides(dimensions = mapOf("tag.dotSize" to 8.dp))
        assertEquals(TagStyle(dotSize = 8.dp), TagStyle.brandOverride(dotOnly))
        assertNull(TagStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("chip.height" to 40.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("tag.height" to 28.dp))
        val styles = pantrixStyles(TagStyle.override(TagStyle(horizontalPadding = 12.dp)))
        val branded = ANDROID.with(height = 28.dp)
        assertEquals(branded, TagStyle.resolve(brand))
        assertEquals(branded.with(horizontalPadding = 12.dp), TagStyle.resolve(brand, styles))
    }
}

private val ANDROID = TagStyle(
    shape = ShapeRole.ExtraSmall,
    height = 24.dp,
    horizontalPadding = 8.dp,
    iconPadding = 4.dp,
    iconSize = 14.dp,
    borderWidth = 1.dp,
    dotSize = 6.dp
)

/** How many of a style's fields are sizes: all but its shape. */
private const val DIMENSIONS = 6

/** Each field changed by itself, by its name. */
private val CHANGES: List<Pair<String, (TagStyle) -> TagStyle>> = listOf(
    "shape" to { it.with(shape = ShapeRole.Full) },
    "height" to { it.with(height = 28.dp) },
    "horizontalPadding" to { it.with(horizontalPadding = 10.dp) },
    "iconPadding" to { it.with(iconPadding = 6.dp) },
    "iconSize" to { it.with(iconSize = 16.dp) },
    "borderWidth" to { it.with(borderWidth = 2.dp) },
    "dotSize" to { it.with(dotSize = 8.dp) }
)

private fun TagStyle.dimensions(): List<Dp> =
    listOf(height, horizontalPadding, iconPadding, iconSize, borderWidth, dotSize)

/** [this] with the fields given changed, and the rest as they are. */
private fun TagStyle.with(
    shape: ShapeSpec = this.shape,
    height: Dp = this.height,
    horizontalPadding: Dp = this.horizontalPadding,
    iconPadding: Dp = this.iconPadding,
    iconSize: Dp = this.iconSize,
    borderWidth: Dp = this.borderWidth,
    dotSize: Dp = this.dotSize
): TagStyle = TagStyle(
    shape = shape,
    height = height,
    horizontalPadding = horizontalPadding,
    iconPadding = iconPadding,
    iconSize = iconSize,
    borderWidth = borderWidth,
    dotSize = dotSize
)
