package com.pantrixui.android.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.alert.AlertStyle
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
 * An alert's style: its corners, the room in it and its two lines, which Android's preset sets, of which density
 * scales the room and leaves the rest, and which a brand, a theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class AlertStyleTest {
    @Test
    fun the_preset_has_medium_corners_room_for_a_finger_and_a_bar_of_4dp() {
        val expected = AlertStyle(ShapeRole.Medium, padding = 12.dp, contentGap = 8.dp, borderWidth = 1.dp, 4.dp)
        assertEquals(expected, AlertStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        assertEquals(BASE.with(shape = ShapeRole.Large), BASE.merge(AlertStyle(shape = ShapeRole.Large)))
        assertEquals(BASE.with(padding = 20.dp), BASE.merge(AlertStyle(padding = 20.dp)))
        assertEquals(BASE.with(contentGap = 16.dp), BASE.merge(AlertStyle(contentGap = 16.dp)))
        assertEquals(BASE.with(borderWidth = 2.dp), BASE.merge(AlertStyle(borderWidth = 2.dp)))
        assertEquals(BASE.with(accentWidth = 6.dp), BASE.merge(AlertStyle(accentWidth = 6.dp)))
        assertEquals(BASE.with(horizontalPadding = 14.dp), BASE.merge(AlertStyle(horizontalPadding = 14.dp)))
        assertEquals(BASE.with(verticalPadding = 6.dp), BASE.merge(AlertStyle(verticalPadding = 6.dp)))
        assertEquals(BASE.with(iconSize = IconSizeRole.Medium), BASE.merge(AlertStyle(iconSize = IconSizeRole.Medium)))
        assertEquals(BASE, BASE.merge(AlertStyle()))
        assertSame(BASE, BASE.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = AlertStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(IconSizeSpec.Unspecified, unset.iconSize)
        assertEquals(
            List(DIMENSIONS) { Dp.Unspecified },
            listOf(
                unset.padding,
                unset.contentGap,
                unset.borderWidth,
                unset.accentWidth,
                unset.horizontalPadding,
                unset.verticalPadding
            )
        )
    }

    /** The room in an alert is air. A corner, an edge and a bar are marks, and a denser screen has the same. */
    @Test
    fun density_scales_the_room_and_leaves_the_corners_and_the_two_lines() {
        assertSame(BASE, BASE.scaled(1f))
        assertEquals(BASE.with(padding = 18.dp, contentGap = 12.dp), BASE.scaled(1.5f))
        PantrixDensity.entries.forEach { density ->
            val resolved = AlertStyle.resolve(density = density)
            assertEquals(BASE.scaled(density.scale), resolved, "at $density")
        }
    }

    /** A style that sets one field is still a style that sets one field after it is scaled. */
    @Test
    fun what_a_style_does_not_set_stays_unset_when_it_is_scaled() {
        assertEquals(AlertStyle(padding = 30.dp), AlertStyle(padding = 20.dp).scaled(1.5f))
        assertEquals(AlertStyle(contentGap = 6.dp), AlertStyle(contentGap = 4.dp).scaled(1.5f))
        assertEquals(
            AlertStyle(horizontalPadding = 21.dp, verticalPadding = 18.dp),
            AlertStyle(horizontalPadding = 14.dp, verticalPadding = 12.dp).scaled(1.5f)
        )
        // The icon is a mark, and a denser screen draws it as large.
        assertEquals(AlertStyle(iconSize = IconSizeRole.Small), AlertStyle(iconSize = IconSizeRole.Small).scaled(1.5f))
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = AlertStyle(ShapeRole.Medium, padding = 12.dp, contentGap = 8.dp, borderWidth = 1.dp, 4.dp)
        assertEquals(BASE, same)
        assertEquals(BASE.hashCode(), same.hashCode())
        val others = listOf(
            BASE.with(shape = ShapeRole.Large),
            BASE.with(padding = 20.dp),
            BASE.with(contentGap = 16.dp),
            BASE.with(borderWidth = 2.dp),
            BASE.with(accentWidth = 6.dp),
            BASE.with(horizontalPadding = 14.dp),
            BASE.with(verticalPadding = 6.dp),
            BASE.with(iconSize = IconSizeRole.Medium)
        )
        others.forEach { other -> assertNotEquals(BASE, other) }
        assertEquals(others.size + 1, (others + BASE).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(BASE, ShapeRole.Medium)
        assertEquals(
            "AlertStyle(shape=Medium, padding=${12.dp}, contentGap=${8.dp}, borderWidth=${1.dp}, " +
                "accentWidth=${4.dp}, horizontalPadding=${Dp.Unspecified}, verticalPadding=${Dp.Unspecified}, " +
                "iconSize=${IconSizeSpec.Unspecified})",
            BASE.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("alert.shape" to ShapeRole.Large),
            dimensions = mapOf(
                "alert.padding" to 16.dp,
                "alert.contentGap" to 12.dp,
                "alert.borderWidth" to 2.dp,
                "alert.accentWidth" to 6.dp,
                "alert.horizontalPadding" to 14.dp,
                "alert.verticalPadding" to 10.dp,
                "alert.iconSize" to 18.dp
            )
        )
        assertEquals(
            AlertStyle(
                ShapeRole.Large,
                padding = 16.dp,
                contentGap = 12.dp,
                borderWidth = 2.dp,
                accentWidth = 6.dp,
                horizontalPadding = 14.dp,
                verticalPadding = 10.dp,
                iconSize = IconSizeSpec.Fixed(18.dp)
            ),
            AlertStyle.brandOverride(brand)
        )
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val shapeOnly = ComponentTokenOverrides(shapes = mapOf("alert.shape" to ShapeRole.Large))
        assertEquals(AlertStyle(shape = ShapeRole.Large), AlertStyle.brandOverride(shapeOnly))
        assertNull(AlertStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("alert.padding" to 16.dp))
        val circle = ShapeSpec.Fixed(CircleShape)
        val styles = pantrixStyles(AlertStyle.override(AlertStyle(shape = circle, accentWidth = 6.dp)))
        assertEquals(BASE.with(padding = 16.dp), AlertStyle.resolve(brand))
        assertEquals(
            BASE.with(shape = circle, padding = 16.dp, accentWidth = 6.dp),
            AlertStyle.resolve(brand, styles)
        )
        val compact = PantrixDensity.Compact
        assertEquals(
            BASE.with(
                shape = circle,
                padding = 16.dp * compact.scale,
                contentGap = 8.dp * compact.scale,
                accentWidth = 6.dp
            ),
            AlertStyle.resolve(brand, styles, compact)
        )
    }
}

/** The Android preset, which the tests change a field at a time. */
private val BASE = AlertStyle(ShapeRole.Medium, padding = 12.dp, contentGap = 8.dp, borderWidth = 1.dp, 4.dp)

/** How many of a style's fields are sizes. */
private const val DIMENSIONS = 6

/** [this] with the fields given changed, and the rest as they are. */
@Suppress("LongParameterList") // Each of the style's fields, as a data class's copy takes them.
private fun AlertStyle.with(
    shape: ShapeSpec = this.shape,
    padding: Dp = this.padding,
    contentGap: Dp = this.contentGap,
    borderWidth: Dp = this.borderWidth,
    accentWidth: Dp = this.accentWidth,
    horizontalPadding: Dp = this.horizontalPadding,
    verticalPadding: Dp = this.verticalPadding,
    iconSize: IconSizeSpec = this.iconSize
): AlertStyle =
    AlertStyle(shape, padding, contentGap, borderWidth, accentWidth, horizontalPadding, verticalPadding, iconSize)
