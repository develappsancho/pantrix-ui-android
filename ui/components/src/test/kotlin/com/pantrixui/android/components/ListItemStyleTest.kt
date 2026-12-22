package com.pantrixui.android.components

import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.listitem.ListItemSizeStyle
import com.pantrixui.android.components.data.listitem.ListItemStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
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
import kotlin.test.assertTrue

/**
 * A list's row: Android's own list heights and types, of which density scales the heights and the room and
 * leaves the corners, the chevron and the types, and which a brand, a theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class ListItemStyleTest {
    /** Android's list: rows of 56, 72 and 88dp, square, with a 24dp icon. */
    @Test
    fun the_rows_are_android_s_list_s() {
        val square = ShapeSpec.Fixed(RectangleShape)
        assertEquals(
            ListItemStyle(
                16.dp,
                8.dp,
                16.dp,
                square,
                IconSizeRole.ExtraLarge,
                TypeRole.Body,
                TypeRole.Label,
                rows(40.dp),
                rows(48.dp),
                rows(56.dp),
                rows(64.dp)
            ),
            ListItemStyle.preset
        )
    }

    /** Each step is lower than the one after it, at one line, two and three. */
    @Test
    fun the_steps_grow_from_the_smallest_to_the_largest() {
        val style = ListItemStyle.preset
        val steps = listOf(style.extraSmall, style.small, style.medium, style.large)
        steps.zipWithNext().forEach { (lower, taller) ->
            assertTrue(lower.oneLineHeight < taller.oneLineHeight, "one line")
            assertTrue(lower.twoLineHeight < taller.twoLineHeight, "two lines")
            assertTrue(lower.threeLineHeight < taller.threeLineHeight, "three lines")
        }
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = ListItemStyle.preset
        val other = ListItemStyle(headlineRole = TypeRole.Callout, small = ListItemSizeStyle(oneLineHeight = 44.dp))
        val merged = base.merge(other)
        assertEquals(44.dp, merged.small.oneLineHeight)
        assertEquals(base.small.twoLineHeight, merged.small.twoLineHeight)
        assertEquals(base.medium, merged.medium)
        assertEquals(TypeRole.Callout, merged.headlineRole)
        assertEquals(base.supportingRole, merged.supportingRole)
        assertEquals(base, base.merge(ListItemStyle()))
        assertSame(base, base.merge(null))
        assertSame(base.medium, base.medium.merge(null))
    }

    /** The heights and the room are air: density scales them. The corners, the chevron and the types stay. */
    @Test
    fun density_scales_the_heights_and_the_room_and_leaves_the_rest() {
        val base = ListItemStyle.preset
        assertSame(base, base.scaled(1f))
        val scaled = base.scaled(0.5f)
        assertEquals(
            listOf(28.dp, 36.dp, 44.dp, 8.dp, 4.dp, 8.dp),
            with(scaled) {
                listOf(
                    medium.oneLineHeight,
                    medium.twoLineHeight,
                    medium.threeLineHeight,
                    horizontalPadding,
                    verticalPadding,
                    gap
                )
            }
        )
        val others = listOf(scaled.extraSmall, scaled.small, scaled.large)
        assertEquals(listOf(20.dp, 24.dp, 32.dp), others.map { it.oneLineHeight })
        assertEquals(base.shape to base.chevronSize, scaled.shape to scaled.chevronSize)
        assertEquals(base.headlineRole to base.supportingRole, scaled.headlineRole to scaled.supportingRole)
        val compact = ListItemStyle.resolve(density = PantrixDensity.Compact)
        assertEquals(base.scaled(PantrixDensity.Compact.scale), compact)
        assertEquals(ListItemStyle(), ListItemStyle().scaled(2f), "what is not set stays unset")
        assertSame(base.medium, base.medium.scaled(1f))
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val base = ListItemStyle.preset
        val same = ListItemStyle.preset.merge(ListItemStyle())
        assertEquals(base, same)
        assertEquals(base.hashCode(), same.hashCode())
        val others = listOf(
            ListItemStyle(horizontalPadding = 1.dp),
            ListItemStyle(verticalPadding = 1.dp),
            ListItemStyle(gap = 1.dp),
            ListItemStyle(shape = ShapeRole.Large),
            ListItemStyle(chevronSize = IconSizeSpec.Fixed(1.dp)),
            ListItemStyle(headlineRole = TypeRole.Title),
            ListItemStyle(supportingRole = TypeRole.Caption),
            ListItemStyle(extraSmall = ListItemSizeStyle(oneLineHeight = 1.dp)),
            ListItemStyle(small = ListItemSizeStyle(twoLineHeight = 1.dp)),
            ListItemStyle(medium = ListItemSizeStyle(threeLineHeight = 1.dp)),
            ListItemStyle(large = ListItemSizeStyle(oneLineHeight = 1.dp))
        ).map { base.merge(it) }
        others.forEach { assertNotEquals(base, it) }
        assertEquals(others.size + 1, (others + base).map { it.hashCode() }.toSet().size, "two hash alike")
        assertNotEquals<Any>(base, ShapeRole.Small)
        assertNotEquals<Any>(base.medium, ShapeRole.Small)
        val unset = Dp.Unspecified
        val rows = "ListItemSizeStyle(oneLineHeight=$unset, twoLineHeight=$unset, threeLineHeight=$unset)"
        assertEquals(rows, ListItemSizeStyle().toString())
        assertEquals(
            "ListItemStyle(horizontalPadding=$unset, verticalPadding=$unset, gap=$unset, shape=Small, " +
                "chevronSize=${IconSizeSpec.Unspecified}, headlineRole=null, supportingRole=null, " +
                "extraSmall=$rows, small=$rows, medium=$rows, large=$rows)",
            ListItemStyle(shape = ShapeRole.Small).toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("listItem.shape" to ShapeRole.Large),
            dimensions = mapOf(
                "listItem.horizontalPadding" to 20.dp,
                "listItem.verticalPadding" to 10.dp,
                "listItem.gap" to 14.dp,
                "listItem.chevronSize" to 18.dp,
                "listItem.size.extraSmall.oneLineHeight" to 30.dp,
                "listItem.size.small.twoLineHeight" to 54.dp,
                "listItem.size.medium.oneLineHeight" to 50.dp,
                "listItem.size.medium.twoLineHeight" to 66.dp,
                "listItem.size.medium.threeLineHeight" to 82.dp,
                "listItem.size.large.threeLineHeight" to 96.dp
            )
        )
        assertEquals(
            ListItemStyle(
                horizontalPadding = 20.dp,
                verticalPadding = 10.dp,
                gap = 14.dp,
                shape = ShapeRole.Large,
                chevronSize = IconSizeSpec.Fixed(18.dp),
                extraSmall = ListItemSizeStyle(oneLineHeight = 30.dp),
                small = ListItemSizeStyle(twoLineHeight = 54.dp),
                medium = ListItemSizeStyle(50.dp, 66.dp, 82.dp),
                large = ListItemSizeStyle(threeLineHeight = 96.dp)
            ),
            ListItemStyle.brandOverride(brand)
        )
        assertNull(ListItemStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }
}

/** A step's rows: one line [oneLine] tall, two 16 taller and three 32. */
private fun rows(oneLine: Dp): ListItemSizeStyle = ListItemSizeStyle(oneLine, oneLine + 16.dp, oneLine + 32.dp)
