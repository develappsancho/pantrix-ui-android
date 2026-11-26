package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.emptystate.EmptyStateStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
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
 * An empty state's style: its circle, its icon, the room in it and how wide its words run, which Android's preset
 * sets, of which density scales the room and leaves the rest, and which a brand, a theme or a call can change one at
 * a time.
 */
@RunWith(RobolectricTestRunner::class)
class EmptyStateStyleTest {
    @Test
    fun the_preset_has_a_circle_of_64dp_and_room_for_a_finger() {
        assertEquals(BASE, EmptyStateStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        assertEquals(BASE.with(iconSize = 40.dp), BASE.merge(EmptyStateStyle(iconSize = 40.dp)))
        assertEquals(BASE.with(iconContainerSize = 80.dp), BASE.merge(EmptyStateStyle(iconContainerSize = 80.dp)))
        assertEquals(BASE.with(padding = 32.dp), BASE.merge(EmptyStateStyle(padding = 32.dp)))
        assertEquals(BASE.with(iconGap = 20.dp), BASE.merge(EmptyStateStyle(iconGap = 20.dp)))
        assertEquals(BASE.with(textGap = 8.dp), BASE.merge(EmptyStateStyle(textGap = 8.dp)))
        assertEquals(BASE.with(actionGap = 24.dp), BASE.merge(EmptyStateStyle(actionGap = 24.dp)))
        assertEquals(BASE.with(maxTextWidth = 480.dp), BASE.merge(EmptyStateStyle(maxTextWidth = 480.dp)))
        assertEquals(BASE, BASE.merge(EmptyStateStyle()))
        assertSame(BASE, BASE.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = EmptyStateStyle()
        assertEquals(
            List(DIMENSIONS) { Dp.Unspecified },
            with(unset) { listOf(iconSize, iconContainerSize, padding, iconGap, textGap, actionGap, maxTextWidth) }
        )
    }

    /** The room in an empty state is air. The circle, the icon and the width of the words are not. */
    @Test
    fun density_scales_the_room_and_leaves_the_circle_the_icon_and_the_width_of_the_words() {
        assertSame(BASE, BASE.scaled(1f))
        assertEquals(
            BASE.with(padding = 36.dp, iconGap = 24.dp, textGap = 6.dp, actionGap = 24.dp),
            BASE.scaled(1.5f)
        )
        PantrixDensity.entries.forEach { density ->
            val resolved = EmptyStateStyle.resolve(density = density)
            assertEquals(BASE.scaled(density.scale), resolved, "at $density")
        }
        assertEquals(EmptyStateStyle(padding = 30.dp), EmptyStateStyle(padding = 20.dp).scaled(1.5f))
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = EmptyStateStyle(32.dp, 64.dp, padding = 24.dp, iconGap = 16.dp, 4.dp, 16.dp, 360.dp)
        assertEquals(BASE, same)
        assertEquals(BASE.hashCode(), same.hashCode())
        val others = listOf(
            BASE.with(iconSize = 40.dp),
            BASE.with(iconContainerSize = 80.dp),
            BASE.with(padding = 32.dp),
            BASE.with(iconGap = 20.dp),
            BASE.with(textGap = 8.dp),
            BASE.with(actionGap = 24.dp),
            BASE.with(maxTextWidth = 480.dp)
        )
        others.forEach { other -> assertNotEquals(BASE, other) }
        assertEquals(others.size + 1, (others + BASE).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(BASE, 32.dp)
        assertEquals(
            "EmptyStateStyle(iconSize=${32.dp}, iconContainerSize=${64.dp}, padding=${24.dp}, iconGap=${16.dp}, " +
                "textGap=${4.dp}, actionGap=${16.dp}, maxTextWidth=${360.dp})",
            BASE.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            dimensions = mapOf(
                "emptyState.iconSize" to 40.dp,
                "emptyState.iconContainerSize" to 80.dp,
                "emptyState.padding" to 32.dp,
                "emptyState.iconGap" to 20.dp,
                "emptyState.textGap" to 8.dp,
                "emptyState.actionGap" to 24.dp,
                "emptyState.maxTextWidth" to 480.dp
            )
        )
        val own = EmptyStateStyle(40.dp, 80.dp, 32.dp, 20.dp, 8.dp, 24.dp, 480.dp)
        assertEquals(own, EmptyStateStyle.brandOverride(brand))
        val one = ComponentTokenOverrides(dimensions = mapOf("emptyState.padding" to 32.dp))
        assertEquals(EmptyStateStyle(padding = 32.dp), EmptyStateStyle.brandOverride(one))
        assertNull(EmptyStateStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("emptyState.padding" to 32.dp))
        val styles = pantrixStyles(EmptyStateStyle.override(EmptyStateStyle(iconSize = 40.dp, textGap = 8.dp)))
        assertEquals(BASE.with(padding = 32.dp), EmptyStateStyle.resolve(brand))
        assertEquals(
            BASE.with(padding = 32.dp, iconSize = 40.dp, textGap = 8.dp),
            EmptyStateStyle.resolve(brand, styles)
        )
    }
}

/** The Android preset, which the tests change a field at a time. */
private val BASE = EmptyStateStyle(32.dp, 64.dp, padding = 24.dp, iconGap = 16.dp, 4.dp, 16.dp, 360.dp)

/** How many of a style's fields are sizes: all of them. */
private const val DIMENSIONS = 7

/** This style with the fields given changed. */
private fun EmptyStateStyle.with(
    iconSize: Dp = this.iconSize,
    iconContainerSize: Dp = this.iconContainerSize,
    padding: Dp = this.padding,
    iconGap: Dp = this.iconGap,
    textGap: Dp = this.textGap,
    actionGap: Dp = this.actionGap,
    maxTextWidth: Dp = this.maxTextWidth
): EmptyStateStyle = EmptyStateStyle(iconSize, iconContainerSize, padding, iconGap, textGap, actionGap, maxTextWidth)
