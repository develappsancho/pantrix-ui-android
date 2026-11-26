package com.pantrixui.android.components

import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.listitem.ListItemStyle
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
            ListItemStyle(56.dp, 72.dp, 88.dp, 16.dp, 8.dp, 16.dp, square, 24.dp, TypeRole.Body, TypeRole.Label),
            ListItemStyle.preset
        )
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = ListItemStyle.preset
        val other = ListItemStyle(oneLineHeight = 48.dp, headlineRole = TypeRole.Callout)
        val merged = base.merge(other)
        assertEquals(48.dp, merged.oneLineHeight)
        assertEquals(TypeRole.Callout, merged.headlineRole)
        assertEquals(base.twoLineHeight, merged.twoLineHeight)
        assertEquals(base.supportingRole, merged.supportingRole)
        assertEquals(base, base.merge(ListItemStyle()))
        assertSame(base, base.merge(null))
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
                listOf(oneLineHeight, twoLineHeight, threeLineHeight, horizontalPadding, verticalPadding, gap)
            }
        )
        assertEquals(base.shape to base.chevronSize, scaled.shape to scaled.chevronSize)
        assertEquals(base.headlineRole to base.supportingRole, scaled.headlineRole to scaled.supportingRole)
        val compact = ListItemStyle.resolve(density = PantrixDensity.Compact)
        assertEquals(base.scaled(PantrixDensity.Compact.scale), compact)
        assertEquals(ListItemStyle(), ListItemStyle().scaled(2f), "what is not set stays unset")
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val base = ListItemStyle.preset
        val same = ListItemStyle.preset.merge(ListItemStyle())
        assertEquals(base, same)
        assertEquals(base.hashCode(), same.hashCode())
        val others = listOf(
            ListItemStyle(oneLineHeight = 1.dp),
            ListItemStyle(twoLineHeight = 1.dp),
            ListItemStyle(threeLineHeight = 1.dp),
            ListItemStyle(horizontalPadding = 1.dp),
            ListItemStyle(verticalPadding = 1.dp),
            ListItemStyle(gap = 1.dp),
            ListItemStyle(shape = ShapeRole.Large),
            ListItemStyle(chevronSize = 1.dp),
            ListItemStyle(headlineRole = TypeRole.Title),
            ListItemStyle(supportingRole = TypeRole.Caption)
        ).map { base.merge(it) }
        others.forEach { assertNotEquals(base, it) }
        assertEquals(others.size + 1, (others + base).map { it.hashCode() }.toSet().size, "two hash alike")
        assertNotEquals<Any>(base, ShapeRole.Small)
        val unset = Dp.Unspecified
        assertEquals(
            "ListItemStyle(oneLineHeight=$unset, twoLineHeight=$unset, threeLineHeight=$unset, " +
                "horizontalPadding=$unset, verticalPadding=$unset, gap=$unset, shape=Small, chevronSize=$unset, " +
                "headlineRole=null, supportingRole=null)",
            ListItemStyle(shape = ShapeRole.Small).toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("listItem.shape" to ShapeRole.Large),
            dimensions = mapOf(
                "listItem.oneLineHeight" to 50.dp,
                "listItem.twoLineHeight" to 66.dp,
                "listItem.threeLineHeight" to 82.dp,
                "listItem.horizontalPadding" to 20.dp,
                "listItem.verticalPadding" to 10.dp,
                "listItem.gap" to 14.dp,
                "listItem.chevronSize" to 18.dp
            )
        )
        assertEquals(
            ListItemStyle(50.dp, 66.dp, 82.dp, 20.dp, 10.dp, 14.dp, ShapeRole.Large, 18.dp),
            ListItemStyle.brandOverride(brand)
        )
        assertNull(ListItemStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }
}
