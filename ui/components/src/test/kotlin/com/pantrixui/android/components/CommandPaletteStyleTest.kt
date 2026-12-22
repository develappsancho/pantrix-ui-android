package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.overlay.commandpalette.CommandPaletteStyle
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
 * A command palette's style: the panel Android's dialog, the rows its list rows; density scales the room and the rows
 * and leaves the panel's size; a brand, a theme or a call changes one field at a time.
 */
@RunWith(RobolectricTestRunner::class)
class CommandPaletteStyleTest {
    /** Android's dialog for the panel, at the top of the window, and its list rows for the commands. */
    @Test
    fun the_panel_is_android_s_dialog_and_the_rows_its_list_rows() {
        assertEquals(ANDROID, CommandPaletteStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        CHANGES.forEach { (name, one) ->
            val expected = one(ANDROID)
            assertNotEquals(ANDROID, expected, "$name is changed to what it was")
            assertEquals(expected, ANDROID.merge(one(CommandPaletteStyle())), "$name alone")
        }
        assertEquals(ANDROID, ANDROID.merge(CommandPaletteStyle()))
        assertSame(ANDROID, ANDROID.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = CommandPaletteStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(List(DIMENSIONS) { Dp.Unspecified }, unset.dimensions())
    }

    /** The room and the rows are air; the panel's size, its shadow, the icons and the corners are not. */
    @Test
    fun density_scales_the_room_and_the_rows_and_leaves_the_panel() {
        assertSame(ANDROID, ANDROID.scaled(1f))
        val scaled = ANDROID.scaled(1.5f)
        assertEquals(listOf(560.dp, 420.dp, 6.dp, 36.dp, 0.dp, 72.dp, 24.dp, 24.dp, 18.dp), scaled.dimensions())
        assertEquals(ANDROID.shape, scaled.shape)
        PantrixDensity.entries.forEach { density ->
            val resolved = CommandPaletteStyle.resolve(density = density)
            assertEquals(ANDROID.scaled(density.scale), resolved, "at $density")
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = ANDROID.with()
        assertEquals(ANDROID, same)
        assertEquals(ANDROID.hashCode(), same.hashCode())
        val others = CHANGES.map { (_, one) -> one(ANDROID) }
        others.forEach { other -> assertNotEquals(ANDROID, other) }
        assertEquals(others.size + 1, (others + ANDROID).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(ANDROID, ShapeRole.Large)
        assertEquals(
            "CommandPaletteStyle(shape=Large, maxWidth=${560.dp}, maxHeight=${420.dp}, elevation=${6.dp}, " +
                "margin=${24.dp}, topSpace=${0.dp}, itemHeight=${48.dp}, itemHorizontalPadding=${16.dp}, " +
                "iconSize=${IconSizeRole.ExtraLarge}, iconGap=${12.dp})",
            ANDROID.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("commandPalette.shape" to ShapeRole.Full),
            dimensions = mapOf(
                "commandPalette.maxWidth" to 500.dp,
                "commandPalette.maxHeight" to 300.dp,
                "commandPalette.elevation" to 2.dp,
                "commandPalette.margin" to 16.dp,
                "commandPalette.topSpace" to 40.dp,
                "commandPalette.itemHeight" to 40.dp,
                "commandPalette.itemHorizontalPadding" to 14.dp,
                "commandPalette.iconSize" to 18.dp,
                "commandPalette.iconGap" to 8.dp
            )
        )
        val branded = CommandPaletteStyle(
            shape = ShapeRole.Full,
            maxWidth = 500.dp,
            maxHeight = 300.dp,
            elevation = 2.dp,
            margin = 16.dp,
            topSpace = 40.dp,
            itemHeight = 40.dp,
            itemHorizontalPadding = 14.dp,
            iconSize = IconSizeSpec.Fixed(18.dp),
            iconGap = 8.dp
        )
        assertEquals(branded, CommandPaletteStyle.brandOverride(brand))
        val one = ComponentTokenOverrides(dimensions = mapOf("commandPalette.topSpace" to 40.dp))
        assertEquals(CommandPaletteStyle(topSpace = 40.dp), CommandPaletteStyle.brandOverride(one))
        assertNull(CommandPaletteStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("menu.gap" to 4.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("commandPalette.itemHeight" to 40.dp))
        val styles = pantrixStyles(CommandPaletteStyle.override(CommandPaletteStyle(topSpace = 32.dp)))
        val branded = ANDROID.with(itemHeight = 40.dp)
        assertEquals(branded, CommandPaletteStyle.resolve(brand))
        assertEquals(branded.with(topSpace = 32.dp), CommandPaletteStyle.resolve(brand, styles))
    }
}

private val ANDROID = CommandPaletteStyle(
    shape = ShapeRole.Large,
    maxWidth = 560.dp,
    maxHeight = 420.dp,
    elevation = 6.dp,
    margin = 24.dp,
    topSpace = 0.dp,
    itemHeight = 48.dp,
    itemHorizontalPadding = 16.dp,
    iconSize = IconSizeRole.ExtraLarge,
    iconGap = 12.dp
)

private const val DIMENSIONS = 9

private val CHANGES: List<Pair<String, (CommandPaletteStyle) -> CommandPaletteStyle>> = listOf(
    "shape" to { it.with(shape = ShapeRole.Full) },
    "maxWidth" to { it.with(maxWidth = 500.dp) },
    "maxHeight" to { it.with(maxHeight = 300.dp) },
    "elevation" to { it.with(elevation = 2.dp) },
    "margin" to { it.with(margin = 16.dp) },
    "topSpace" to { it.with(topSpace = 40.dp) },
    "itemHeight" to { it.with(itemHeight = 40.dp) },
    "itemHorizontalPadding" to { it.with(itemHorizontalPadding = 14.dp) },
    "iconSize" to { it.with(iconSize = IconSizeSpec.Fixed(18.dp)) },
    "iconGap" to { it.with(iconGap = 8.dp) }
)

private fun CommandPaletteStyle.dimensions(): List<Dp> =
    listOf(
        maxWidth,
        maxHeight,
        elevation,
        margin,
        topSpace,
        itemHeight,
        itemHorizontalPadding,
        iconSize.onOwnScale,
        iconGap
    )

@Suppress("LongParameterList") // One for each field of the style.
private fun CommandPaletteStyle.with(
    shape: ShapeSpec = this.shape,
    maxWidth: Dp = this.maxWidth,
    maxHeight: Dp = this.maxHeight,
    elevation: Dp = this.elevation,
    margin: Dp = this.margin,
    topSpace: Dp = this.topSpace,
    itemHeight: Dp = this.itemHeight,
    itemHorizontalPadding: Dp = this.itemHorizontalPadding,
    iconSize: IconSizeSpec = this.iconSize,
    iconGap: Dp = this.iconGap
): CommandPaletteStyle = CommandPaletteStyle(
    shape = shape,
    maxWidth = maxWidth,
    maxHeight = maxHeight,
    elevation = elevation,
    margin = margin,
    topSpace = topSpace,
    itemHeight = itemHeight,
    itemHorizontalPadding = itemHorizontalPadding,
    iconSize = iconSize,
    iconGap = iconGap
)
