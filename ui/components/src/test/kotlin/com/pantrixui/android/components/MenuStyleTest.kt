package com.pantrixui.android.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.overlay.menu.MenuStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.android.foundation.token.shadow.ShadowSpec
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.style.ComponentTokenOverrides
import com.pantrixui.android.foundation.token.style.pantrixStyles
import com.pantrixui.android.foundation.token.typography.TypeRole
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertSame

/**
 * A menu's style: its panel's corners, widths, height and shadow, the gap it keeps to its anchor and the margin it
 * keeps to the window, and its rows. A density scales those that are air, and a brand, a theme or a call can change
 * one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class MenuStyleTest {
    /**
     * Material 3's menu: 112 to 280dp wide at level 2, 8dp above and below its rows, and rows of 48dp with 12dp at
     * their ends and a 24dp icon 12dp from the label.
     */
    @Test
    fun the_preset_is_material_s_menu() {
        assertEquals(ANDROID, MenuStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = ANDROID
        assertEquals(base.with(shape = ShapeRole.Full), base.merge(MenuStyle(shape = ShapeRole.Full)))
        assertEquals(base.with(minWidth = 200.dp), base.merge(MenuStyle(minWidth = 200.dp)))
        assertEquals(base.with(maxWidth = 480.dp), base.merge(MenuStyle(maxWidth = 480.dp)))
        assertEquals(base.with(maxHeight = 240.dp), base.merge(MenuStyle(maxHeight = 240.dp)))
        assertEquals(base.with(elevation = 1.dp), base.merge(MenuStyle(elevation = 1.dp)))
        assertEquals(base.with(gap = 4.dp), base.merge(MenuStyle(gap = 4.dp)))
        assertEquals(base.with(margin = 16.dp), base.merge(MenuStyle(margin = 16.dp)))
        assertEquals(base.with(verticalPadding = 2.dp), base.merge(MenuStyle(verticalPadding = 2.dp)))
        assertEquals(base.with(itemHeight = 56.dp), base.merge(MenuStyle(itemHeight = 56.dp)))
        assertEquals(base.with(itemHorizontalPadding = 20.dp), base.merge(MenuStyle(itemHorizontalPadding = 20.dp)))
        assertEquals(
            base.with(iconSize = IconSizeSpec.Fixed(18.dp)),
            base.merge(MenuStyle(iconSize = IconSizeSpec.Fixed(18.dp)))
        )
        assertEquals(base.with(iconGap = 6.dp), base.merge(MenuStyle(iconGap = 6.dp)))
        assertEquals(base.with(horizontalPadding = 6.dp), base.merge(MenuStyle(horizontalPadding = 6.dp)))
        assertEquals(base.with(itemShape = ShapeRole.Small), base.merge(MenuStyle(itemShape = ShapeRole.Small)))
        assertEquals(base.with(labelRole = TypeRole.Footnote), base.merge(MenuStyle(labelRole = TypeRole.Footnote)))
        assertEquals(
            base.with(labelWeight = FontWeight.SemiBold),
            base.merge(MenuStyle(labelWeight = FontWeight.SemiBold))
        )
        assertEquals(base.with(checksSelected = false), base.merge(MenuStyle(checksSelected = false)))
        assertEquals(base, base.merge(MenuStyle()))
        assertSame(base, base.merge(null))
    }

    @Test
    fun a_style_that_sets_nothing_has_nothing_set() {
        val unset = MenuStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(ShapeSpec.Unspecified, unset.itemShape)
        assertEquals(List(size = DIMENSIONS) { Dp.Unspecified }, unset.dimensions())
        assertEquals(listOf(null, null, null), listOf(unset.labelRole, unset.labelWeight, unset.checksSelected))
    }

    /**
     * The gap, the margin, the padding around the rows, a row's height and what is inside it, and the narrowest width
     * are air, and a denser screen has less of it. The widest width and the tallest height are limits on a line's
     * length and on how much shows at once, and the corners, the shadow and the icon are no air at all: those hold.
     */
    @Test
    fun density_scales_the_air_and_holds_the_rest() {
        assertSame(ANDROID, ANDROID.scaled(1f))
        val halved = ANDROID.with(
            minWidth = 56.dp,
            gap = 4.dp,
            margin = 4.dp,
            verticalPadding = 4.dp,
            itemHeight = 24.dp,
            itemHorizontalPadding = 6.dp,
            iconGap = 6.dp
        )
        assertEquals(halved, ANDROID.scaled(0.5f))
        // A field that is not set stays so, and the room at the panel's sides is air too.
        assertEquals(MenuStyle(), MenuStyle().scaled(0.5f))
        assertEquals(MenuStyle(horizontalPadding = 3.dp), MenuStyle(horizontalPadding = 6.dp).scaled(0.5f))
        PantrixDensity.entries.forEach { density ->
            assertEquals(
                ANDROID.scaled(density.scale),
                MenuStyle.resolve(density = density),
                "at $density"
            )
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        assertEquals(ANDROID, ANDROID.with())
        assertEquals(ANDROID.hashCode(), ANDROID.with().hashCode())
        assertNotEquals(ANDROID, ANDROID.with(shape = ShapeRole.Full))
        assertNotEquals(ANDROID, ANDROID.with(minWidth = 113.dp))
        assertNotEquals(ANDROID, ANDROID.with(maxWidth = 281.dp))
        assertNotEquals(ANDROID, ANDROID.with(maxHeight = 321.dp))
        assertNotEquals(ANDROID, ANDROID.with(elevation = 4.dp))
        assertNotEquals(ANDROID, ANDROID.with(gap = 9.dp))
        assertNotEquals(ANDROID, ANDROID.with(margin = 9.dp))
        assertNotEquals(ANDROID, ANDROID.with(verticalPadding = 9.dp))
        assertNotEquals(ANDROID, ANDROID.with(itemHeight = 49.dp))
        assertNotEquals(ANDROID, ANDROID.with(itemHorizontalPadding = 13.dp))
        assertNotEquals(ANDROID, ANDROID.with(iconSize = IconSizeSpec.Fixed(25.dp)))
        assertNotEquals(ANDROID, ANDROID.with(iconGap = 13.dp))
        assertNotEquals(ANDROID, ANDROID.with(horizontalPadding = 6.dp))
        assertNotEquals(ANDROID, ANDROID.with(itemShape = ShapeRole.Small))
        assertNotEquals(ANDROID, ANDROID.with(labelRole = TypeRole.Footnote))
        assertNotEquals(ANDROID, ANDROID.with(labelWeight = FontWeight.SemiBold))
        assertNotEquals(ANDROID, ANDROID.with(checksSelected = false))
        assertNotEquals<Any>(ANDROID, ShapeRole.Medium)
        assertEquals(
            "MenuStyle(shape=Medium, minWidth=${112.dp}, maxWidth=${280.dp}, maxHeight=${320.dp}, " +
                "elevation=${3.dp}, gap=${8.dp}, margin=${8.dp}, verticalPadding=${8.dp}, itemHeight=${48.dp}, " +
                "itemHorizontalPadding=${12.dp}, iconSize=${IconSizeRole.ExtraLarge}, iconGap=${12.dp}, " +
                "shadow=Unspecified, horizontalPadding=${Dp.Unspecified}, itemShape=Unspecified, labelRole=null, " +
                "labelWeight=null, checksSelected=null)",
            ANDROID.toString()
        )
    }

    /** Two styles that differ in one field alone do not share a hash: each field is part of it. */
    @Test
    fun every_field_is_part_of_the_hash() {
        val others = listOf(
            ANDROID.with(shape = ShapeRole.Full),
            ANDROID.with(minWidth = 113.dp),
            ANDROID.with(maxWidth = 281.dp),
            ANDROID.with(maxHeight = 321.dp),
            ANDROID.with(elevation = 4.dp),
            ANDROID.with(gap = 9.dp),
            ANDROID.with(margin = 9.dp),
            ANDROID.with(verticalPadding = 9.dp),
            ANDROID.with(itemHeight = 49.dp),
            ANDROID.with(itemHorizontalPadding = 13.dp),
            ANDROID.with(iconSize = IconSizeSpec.Fixed(25.dp)),
            ANDROID.with(iconGap = 13.dp),
            ANDROID.with(horizontalPadding = 6.dp),
            ANDROID.with(itemShape = ShapeRole.Small),
            ANDROID.with(labelRole = TypeRole.Footnote),
            ANDROID.with(labelWeight = FontWeight.SemiBold),
            ANDROID.with(checksSelected = false)
        )
        others.forEach { other -> assertNotEquals(ANDROID.hashCode(), other.hashCode(), "$other") }
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("menu.shape" to ShapeRole.Full, "menu.itemShape" to ShapeRole.Small),
            dimensions = mapOf(
                "menu.minWidth" to 200.dp,
                "menu.maxWidth" to 480.dp,
                "menu.maxHeight" to 240.dp,
                "menu.elevation" to 1.dp,
                "menu.gap" to 4.dp,
                "menu.margin" to 16.dp,
                "menu.verticalPadding" to 2.dp,
                "menu.itemHeight" to 56.dp,
                "menu.itemHorizontalPadding" to 20.dp,
                "menu.iconSize" to 18.dp,
                "menu.iconGap" to 6.dp,
                "menu.horizontalPadding" to 6.dp
            )
        )
        assertEquals(
            MenuStyle(
                shape = ShapeRole.Full,
                minWidth = 200.dp,
                maxWidth = 480.dp,
                maxHeight = 240.dp,
                elevation = 1.dp,
                gap = 4.dp,
                margin = 16.dp,
                verticalPadding = 2.dp,
                itemHeight = 56.dp,
                itemHorizontalPadding = 20.dp,
                iconSize = IconSizeSpec.Fixed(18.dp),
                iconGap = 6.dp,
                horizontalPadding = 6.dp,
                itemShape = ShapeRole.Small
            ),
            MenuStyle.brandOverride(brand)
        )
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val shapeOnly = ComponentTokenOverrides(shapes = mapOf("menu.shape" to ShapeRole.Full))
        assertEquals(MenuStyle(shape = ShapeRole.Full), MenuStyle.brandOverride(shapeOnly))
        assertNull(MenuStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_a_fixed_shape_over_the_scale() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("menu.maxWidth" to 480.dp))
        val circle = ShapeSpec.Fixed(CircleShape)
        val styles = pantrixStyles(MenuStyle.override(MenuStyle(shape = circle, elevation = 0.dp)))
        assertEquals(ANDROID.with(maxWidth = 480.dp), MenuStyle.resolve(brand))
        val expected = ANDROID.with(shape = circle, maxWidth = 480.dp, elevation = 0.dp)
        assertEquals(expected, MenuStyle.resolve(brand, styles))
    }
}

/** The preset: every field set. */
private val ANDROID = MenuStyle(
    shape = ShapeRole.Medium,
    minWidth = 112.dp,
    maxWidth = 280.dp,
    maxHeight = 320.dp,
    elevation = 3.dp,
    gap = 8.dp,
    margin = 8.dp,
    verticalPadding = 8.dp,
    itemHeight = 48.dp,
    itemHorizontalPadding = 12.dp,
    iconSize = IconSizeRole.ExtraLarge,
    iconGap = 12.dp
)

/** How many of a menu style's fields are lengths. */
private const val DIMENSIONS = 12

/** This style's lengths, in the order they are declared. */
private fun MenuStyle.dimensions(): List<Dp> = listOf(
    minWidth,
    maxWidth,
    maxHeight,
    elevation,
    gap,
    margin,
    verticalPadding,
    itemHeight,
    itemHorizontalPadding,
    iconSize.onOwnScale,
    iconGap,
    horizontalPadding
)

/** This style with the fields given here in place of its own. */
@Suppress("LongParameterList") // One for each field of the style.
private fun MenuStyle.with(
    shape: ShapeSpec = this.shape,
    minWidth: Dp = this.minWidth,
    maxWidth: Dp = this.maxWidth,
    maxHeight: Dp = this.maxHeight,
    elevation: Dp = this.elevation,
    gap: Dp = this.gap,
    margin: Dp = this.margin,
    verticalPadding: Dp = this.verticalPadding,
    itemHeight: Dp = this.itemHeight,
    itemHorizontalPadding: Dp = this.itemHorizontalPadding,
    iconSize: IconSizeSpec = this.iconSize,
    iconGap: Dp = this.iconGap,
    shadow: ShadowSpec = this.shadow,
    horizontalPadding: Dp = this.horizontalPadding,
    itemShape: ShapeSpec = this.itemShape,
    labelRole: TypeRole? = this.labelRole,
    labelWeight: FontWeight? = this.labelWeight,
    checksSelected: Boolean? = this.checksSelected
): MenuStyle = MenuStyle(
    shape,
    minWidth,
    maxWidth,
    maxHeight,
    elevation,
    gap,
    margin,
    verticalPadding,
    itemHeight,
    itemHorizontalPadding,
    iconSize,
    iconGap,
    shadow,
    horizontalPadding,
    itemShape,
    labelRole,
    labelWeight,
    checksSelected
)
