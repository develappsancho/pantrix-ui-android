package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.card.CardStyle
import com.pantrixui.android.components.data.jsonview.JsonViewStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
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
 * A JSON view's style: the room around its lines, how far a level is set in, the chevron, the edge, the guides and
 * the corners, of which density scales the room and leaves the rest, and which a brand, a theme or a call can change
 * one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class JsonViewStyleTest {
    /** Lines of a document stand close: under a finger a line has 4dp over and under its words. */
    @Test
    fun the_lines_stand_close() {
        assertEquals(ANDROID, JsonViewStyle.preset)
    }

    /** The view is a block on a page, as a card is, and has a card's corners. */
    @Test
    fun the_corners_are_the_card_s() {
        assertEquals(CardStyle.preset.shape, JsonViewStyle.preset.shape)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        CHANGES.forEach { (name, one) ->
            val expected = one(ANDROID)
            assertNotEquals(ANDROID, expected, "$name is changed to what it was")
            assertEquals(expected, ANDROID.merge(one(JsonViewStyle())), "$name alone")
        }
        assertEquals(ANDROID, ANDROID.merge(JsonViewStyle()))
        assertSame(ANDROID, ANDROID.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = JsonViewStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(List(DIMENSIONS) { Dp.Unspecified }, unset.dimensions())
    }

    /**
     * The room around the words is air. A chevron, an edge, a guide and a shape are marks, and a denser screen has
     * the same.
     */
    @Test
    fun density_scales_the_paddings_the_indent_and_the_gap_and_leaves_the_rest() {
        assertSame(ANDROID, ANDROID.scaled(1f))
        val scaled = ANDROID.with(guideWidth = 3.dp).scaled(1.5f)
        assertEquals(listOf(18.dp, 12.dp, 6.dp, 18.dp, 16.dp, 6.dp, 1.dp, 3.dp), scaled.dimensions())
        assertEquals(ANDROID.shape, scaled.shape)
        PantrixDensity.entries.forEach { density ->
            val resolved = JsonViewStyle.resolve(density = density)
            assertEquals(ANDROID.scaled(density.scale), resolved, "at $density")
        }
    }

    /** A style that sets one field is still a style that sets one field after it is scaled. */
    @Test
    fun what_a_style_does_not_set_stays_unset_when_it_is_scaled() {
        assertEquals(JsonViewStyle(indent = 24.dp), JsonViewStyle(indent = 16.dp).scaled(1.5f))
        assertEquals(JsonViewStyle(linePadding = 6.dp), JsonViewStyle(linePadding = 4.dp).scaled(1.5f))
        assertEquals(
            JsonViewStyle(chevronSize = IconSizeSpec.Fixed(20.dp)),
            JsonViewStyle(chevronSize = IconSizeSpec.Fixed(20.dp)).scaled(1.5f)
        )
        assertEquals(JsonViewStyle(borderWidth = 2.dp), JsonViewStyle(borderWidth = 2.dp).scaled(1.5f))
        assertEquals(JsonViewStyle(guideWidth = 2.dp), JsonViewStyle(guideWidth = 2.dp).scaled(1.5f))
        val round = JsonViewStyle(shape = ShapeRole.Full)
        assertEquals(round, round.scaled(1.5f))
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = ANDROID.with()
        assertEquals(ANDROID, same)
        assertEquals(ANDROID.hashCode(), same.hashCode())
        assertEquals(same, same, "a style and itself")
        val others = CHANGES.map { (_, one) -> one(ANDROID) }
        others.forEach { other -> assertNotEquals(ANDROID, other) }
        assertEquals(others.size + 1, (others + ANDROID).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(ANDROID, ShapeRole.Medium)
        assertEquals(
            "JsonViewStyle(shape=Medium, horizontalPadding=${12.dp}, verticalPadding=${8.dp}, " +
                "linePadding=${4.dp}, indent=${13.dp}, chevronSize=${IconSizeRole.Medium}, chevronGap=${5.dp}, " +
                "borderWidth=${1.dp}, guideWidth=${3.dp})",
            ANDROID.with(indent = 13.dp, chevronGap = 5.dp, guideWidth = 3.dp).toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("jsonView.shape" to ShapeRole.Full),
            dimensions = mapOf(
                "jsonView.horizontalPadding" to 20.dp,
                "jsonView.verticalPadding" to 14.dp,
                "jsonView.linePadding" to 6.dp,
                "jsonView.indent" to 22.dp,
                "jsonView.chevronSize" to 18.dp,
                "jsonView.chevronGap" to 10.dp,
                "jsonView.borderWidth" to 2.dp,
                "jsonView.guideWidth" to 3.dp
            )
        )
        val branded = JsonViewStyle(
            shape = ShapeRole.Full,
            horizontalPadding = 20.dp,
            verticalPadding = 14.dp,
            linePadding = 6.dp,
            indent = 22.dp,
            chevronSize = IconSizeSpec.Fixed(18.dp),
            chevronGap = 10.dp,
            borderWidth = 2.dp,
            guideWidth = 3.dp
        )
        assertEquals(branded, JsonViewStyle.brandOverride(brand))
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val indentOnly = ComponentTokenOverrides(dimensions = mapOf("jsonView.indent" to 20.dp))
        assertEquals(JsonViewStyle(indent = 20.dp), JsonViewStyle.brandOverride(indentOnly))
        assertNull(JsonViewStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("card.elevation" to 4.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("jsonView.indent" to 20.dp))
        val styles = pantrixStyles(
            JsonViewStyle.override(JsonViewStyle(linePadding = 6.dp))
        )
        val branded = ANDROID.with(indent = 20.dp)
        assertEquals(branded, JsonViewStyle.resolve(brand))
        assertEquals(branded.with(linePadding = 6.dp), JsonViewStyle.resolve(brand, styles))
        assertEquals(
            JsonViewStyle.resolve(brand, styles).scaled(PantrixDensity.Spacious.scale),
            JsonViewStyle.resolve(brand, styles, PantrixDensity.Spacious)
        )
    }
}

/** Android's preset, which the tests change a field at a time. */
private val ANDROID = JsonViewStyle(
    shape = ShapeRole.Medium,
    horizontalPadding = 12.dp,
    verticalPadding = 8.dp,
    linePadding = 4.dp,
    indent = 12.dp,
    chevronSize = IconSizeRole.Medium,
    chevronGap = 4.dp,
    borderWidth = 1.dp,
    guideWidth = 1.dp
)

/** How many of a style's fields are sizes: all but its shape. */
private const val DIMENSIONS = 8

/** Each field changed by itself, by its name. */
private val CHANGES: List<Pair<String, (JsonViewStyle) -> JsonViewStyle>> = listOf(
    "shape" to { it.with(shape = ShapeRole.Full) },
    "horizontalPadding" to { it.with(horizontalPadding = 20.dp) },
    "verticalPadding" to { it.with(verticalPadding = 14.dp) },
    "linePadding" to { it.with(linePadding = 6.dp) },
    "indent" to { it.with(indent = 22.dp) },
    "chevronSize" to { it.with(chevronSize = IconSizeSpec.Fixed(18.dp)) },
    "chevronGap" to { it.with(chevronGap = 10.dp) },
    "borderWidth" to { it.with(borderWidth = 2.dp) },
    "guideWidth" to { it.with(guideWidth = 3.dp) }
)

private fun JsonViewStyle.dimensions(): List<Dp> = listOf(
    horizontalPadding,
    verticalPadding,
    linePadding,
    indent,
    chevronSize.onOwnScale,
    chevronGap,
    borderWidth,
    guideWidth
)

/** [this] with the fields given changed, and the rest as they are. */
@Suppress("LongParameterList") // One for each field of the style.
private fun JsonViewStyle.with(
    shape: ShapeSpec = this.shape,
    horizontalPadding: Dp = this.horizontalPadding,
    verticalPadding: Dp = this.verticalPadding,
    linePadding: Dp = this.linePadding,
    indent: Dp = this.indent,
    chevronSize: IconSizeSpec = this.chevronSize,
    chevronGap: Dp = this.chevronGap,
    borderWidth: Dp = this.borderWidth,
    guideWidth: Dp = this.guideWidth
): JsonViewStyle = JsonViewStyle(
    shape = shape,
    horizontalPadding = horizontalPadding,
    verticalPadding = verticalPadding,
    linePadding = linePadding,
    indent = indent,
    chevronSize = chevronSize,
    chevronGap = chevronGap,
    borderWidth = borderWidth,
    guideWidth = guideWidth
)
