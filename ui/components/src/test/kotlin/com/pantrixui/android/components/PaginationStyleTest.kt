package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.pagination.PaginationLayout
import com.pantrixui.android.components.data.pagination.PaginationStyle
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
 * A pagination's style: how its pages are laid out, how large an item is and what its corners are, and the room
 * between two items, which density scales; a brand, a theme or a call changes one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class PaginationStyleTest {
    /** Round 40dp items under a finger, in a row of numbers. */
    @Test
    fun the_items_are_round_and_the_row_is_one_of_numbers() {
        assertEquals(PaginationStyle(PaginationLayout.Numbered, 40.dp, ShapeRole.Full, 4.dp), PaginationStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        CHANGES.forEach { (name, one) ->
            val expected = one(ALL)
            assertNotEquals(ALL, expected, "$name is changed to what it was")
            assertEquals(expected, ALL.merge(one(PaginationStyle())), "$name alone")
        }
        assertEquals(ALL, ALL.merge(PaginationStyle()))
        assertSame(ALL, ALL.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val nothing = PaginationStyle()
        assertNull(nothing.layout)
        assertEquals(listOf(Dp.Unspecified, Dp.Unspecified), listOf(nothing.itemSize, nothing.itemGap))
        assertEquals(ShapeSpec.Unspecified, nothing.itemShape)
    }

    /** The room between two items is air. An item is a mark, the same when denser. */
    @Test
    fun density_scales_the_room_between_the_items_and_leaves_the_items() {
        assertSame(ALL, ALL.scaled(1f))
        assertEquals(PaginationStyle(PaginationLayout.Compact, 40.dp, ShapeRole.Full, 6.dp), ALL.scaled(1.5f))
        PantrixDensity.entries.forEach { density ->
            val resolved = PaginationStyle.resolve(density = density)
            assertEquals(PaginationStyle.preset.scaled(density.scale), resolved, "at $density")
        }
    }

    /** A style that sets one field is still a style that sets one field after it is scaled. */
    @Test
    fun what_a_style_does_not_set_stays_unset_when_it_is_scaled() {
        assertEquals(PaginationStyle(itemGap = 6.dp), PaginationStyle(itemGap = 4.dp).scaled(1.5f))
        assertEquals(PaginationStyle(itemSize = 40.dp), PaginationStyle(itemSize = 40.dp).scaled(1.5f))
        val round = PaginationStyle(itemShape = ShapeRole.Full)
        assertEquals(round, round.scaled(1.5f))
        val compact = PaginationStyle(layout = PaginationLayout.Compact)
        assertEquals(compact, compact.scaled(1.5f))
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = PaginationStyle(PaginationLayout.Compact, 40.dp, ShapeRole.Full, 4.dp)
        assertEquals(ALL, same)
        assertEquals(ALL.hashCode(), same.hashCode())
        // Each field changed by itself, and the two sizes turned about: a style is not the sum of its fields.
        val turned = PaginationStyle(PaginationLayout.Compact, 4.dp, ShapeRole.Full, 40.dp)
        val others = CHANGES.map { (_, one) -> one(ALL) } + turned
        others.forEach { other -> assertNotEquals(ALL, other) }
        assertEquals(others.size + 1, (others + ALL).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(ALL, "a style")
        assertEquals(
            "PaginationStyle(layout=Compact, itemSize=${40.dp}, itemShape=${ShapeRole.Full}, itemGap=${4.dp})",
            ALL.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("pagination.itemShape" to ShapeRole.Medium),
            dimensions = mapOf("pagination.itemSize" to 44.dp, "pagination.itemGap" to 8.dp)
        )
        // A brand does not say how the pages are laid out: that is the app's.
        assertEquals(PaginationStyle(null, 44.dp, ShapeRole.Medium, 8.dp), PaginationStyle.brandOverride(brand))
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val size = ComponentTokenOverrides(dimensions = mapOf("pagination.itemSize" to 44.dp))
        assertEquals(PaginationStyle(itemSize = 44.dp), PaginationStyle.brandOverride(size))
        val gap = ComponentTokenOverrides(dimensions = mapOf("pagination.itemGap" to 8.dp))
        assertEquals(PaginationStyle(itemGap = 8.dp), PaginationStyle.brandOverride(gap))
        val shape = ComponentTokenOverrides(shapes = mapOf("pagination.itemShape" to ShapeRole.Large))
        assertEquals(PaginationStyle(itemShape = ShapeRole.Large), PaginationStyle.brandOverride(shape))
        val anothers = ComponentTokenOverrides(dimensions = mapOf("card.elevation" to 4.dp))
        assertNull(PaginationStyle.brandOverride(anothers))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("pagination.itemSize" to 44.dp))
        val styles = pantrixStyles(
            PaginationStyle.override(PaginationStyle(itemGap = 8.dp))
        )
        val branded = PaginationStyle(PaginationLayout.Numbered, 44.dp, ShapeRole.Full, 4.dp)
        assertEquals(branded, PaginationStyle.resolve(brand))
        val themed = PaginationStyle(PaginationLayout.Numbered, 44.dp, ShapeRole.Full, 8.dp)
        assertEquals(themed, PaginationStyle.resolve(brand, styles))
        assertEquals(
            PaginationStyle.resolve(brand, styles).scaled(PantrixDensity.Spacious.scale),
            PaginationStyle.resolve(brand, styles, PantrixDensity.Spacious)
        )
    }

    private companion object {
        /** A style that sets every field, to none of the values a preset has together. */
        val ALL = PaginationStyle(PaginationLayout.Compact, 40.dp, ShapeRole.Full, 4.dp)

        /** Each field changed by itself, in a style that otherwise is the one it is given. */
        val CHANGES: List<Pair<String, (PaginationStyle) -> PaginationStyle>> = listOf(
            "layout" to { it.with(layout = PaginationLayout.Numbered) },
            "itemSize" to { it.with(itemSize = 32.dp) },
            "itemShape" to { it.with(itemShape = ShapeRole.Small) },
            "itemGap" to { it.with(itemGap = 8.dp) }
        )

        /** This style with the fields that are given, and its own for the rest. */
        fun PaginationStyle.with(
            layout: PaginationLayout? = this.layout,
            itemSize: Dp = this.itemSize,
            itemShape: ShapeSpec = this.itemShape,
            itemGap: Dp = this.itemGap
        ): PaginationStyle = PaginationStyle(layout, itemSize, itemShape, itemGap)
    }
}
