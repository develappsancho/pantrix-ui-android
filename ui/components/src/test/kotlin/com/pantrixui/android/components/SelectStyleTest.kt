package com.pantrixui.android.components

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.components.overlay.select.SelectOption
import com.pantrixui.android.components.overlay.select.SelectStyle
import com.pantrixui.android.foundation.icons.PantrixIcons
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
 * The style of the list a select opens: its panel's corners, height and shadow, the gap it keeps to its box and the
 * margin it keeps to the window, and its rows. Android's preset sets them, a density scales those that are air, and
 * a brand, a theme or a call can change one at a time. And an option, which is a value with a label.
 */
@RunWith(RobolectricTestRunner::class)
class SelectStyleTest {
    /** Material 3's menu, which its exposed dropdown opens: rows of 48dp at level 2. */
    @Test
    fun the_preset_is_material_s_menu() {
        assertEquals(ANDROID, SelectStyle.preset)
    }

    /**
     * An option's label starts where the box's text does, and the tick is as large as the box's chevron: the list
     * takes its padding, its icon and its corners from the text field.
     */
    @Test
    fun the_list_has_the_text_field_s_padding_and_icon() {
        val list = SelectStyle.preset
        val box = TextFieldStyle.preset
        assertEquals(box.horizontalPadding, list.horizontalPadding)
        assertEquals(box.iconSize, list.iconSize)
        assertEquals(box.shape, list.shape)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = ANDROID
        assertEquals(base.with(shape = ShapeRole.Full), base.merge(SelectStyle(shape = ShapeRole.Full)))
        assertEquals(base.with(maxHeight = 240.dp), base.merge(SelectStyle(maxHeight = 240.dp)))
        assertEquals(base.with(elevation = 1.dp), base.merge(SelectStyle(elevation = 1.dp)))
        assertEquals(base.with(gap = 9.dp), base.merge(SelectStyle(gap = 9.dp)))
        assertEquals(base.with(margin = 16.dp), base.merge(SelectStyle(margin = 16.dp)))
        assertEquals(base.with(verticalPadding = 2.dp), base.merge(SelectStyle(verticalPadding = 2.dp)))
        assertEquals(base.with(itemHeight = 56.dp), base.merge(SelectStyle(itemHeight = 56.dp)))
        assertEquals(base.with(horizontalPadding = 20.dp), base.merge(SelectStyle(horizontalPadding = 20.dp)))
        assertEquals(
            base.with(iconSize = IconSizeSpec.Fixed(18.dp)),
            base.merge(SelectStyle(iconSize = IconSizeSpec.Fixed(18.dp)))
        )
        assertEquals(base.with(iconGap = 6.dp), base.merge(SelectStyle(iconGap = 6.dp)))
        assertEquals(base, base.merge(SelectStyle()))
        assertSame(base, base.merge(null))
    }

    @Test
    fun a_style_that_sets_nothing_has_nothing_set() {
        val unset = SelectStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(List(size = DIMENSIONS) { Dp.Unspecified }, unset.dimensions())
    }

    /**
     * The gap, the margin, the padding around the rows, a row's height and what is inside it are air, and a denser
     * screen has less of it. The tallest height is a limit on how much shows at once, and the corners, the shadow
     * and the icon are no air at all: those hold.
     */
    @Test
    fun density_scales_the_air_and_holds_the_rest() {
        assertSame(ANDROID, ANDROID.scaled(1f))
        val halved = ANDROID.with(
            gap = 2.dp,
            margin = 4.dp,
            verticalPadding = 4.dp,
            itemHeight = 24.dp,
            horizontalPadding = 7.dp,
            iconGap = 6.dp
        )
        assertEquals(halved, ANDROID.scaled(0.5f))
        // A field that is not set stays so.
        assertEquals(SelectStyle(), SelectStyle().scaled(0.5f))
        PantrixDensity.entries.forEach { density ->
            assertEquals(
                ANDROID.scaled(density.scale),
                SelectStyle.resolve(density = density),
                "at $density"
            )
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        assertEquals(ANDROID, ANDROID.with())
        assertEquals(ANDROID.hashCode(), ANDROID.with().hashCode())
        ANDROID.oneFieldApart().forEach { other -> assertNotEquals(ANDROID, other) }
        assertNotEquals<Any>(ANDROID, ShapeRole.Medium)
        assertEquals(
            "SelectStyle(shape=Medium, maxHeight=${320.dp}, elevation=${3.dp}, gap=${4.dp}, margin=${8.dp}, " +
                "verticalPadding=${8.dp}, itemHeight=${48.dp}, horizontalPadding=${14.dp}, " +
                "iconSize=${IconSizeRole.ExtraLarge}, iconGap=${12.dp}, minListWidth=${Dp.Unspecified}, " +
                "groupRole=null, groupWeight=null)",
            ANDROID.toString()
        )
    }

    /** Two styles that differ in one field alone do not share a hash: each field is part of it. */
    @Test
    fun every_field_is_part_of_the_hash() {
        ANDROID.oneFieldApart().forEach { other -> assertNotEquals(ANDROID.hashCode(), other.hashCode(), "$other") }
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("select.shape" to ShapeRole.Full),
            dimensions = mapOf(
                "select.maxHeight" to 240.dp,
                "select.elevation" to 1.dp,
                "select.gap" to 9.dp,
                "select.margin" to 16.dp,
                "select.verticalPadding" to 2.dp,
                "select.itemHeight" to 56.dp,
                "select.horizontalPadding" to 20.dp,
                "select.iconSize" to 18.dp,
                "select.iconGap" to 6.dp
            )
        )
        assertEquals(
            SelectStyle(
                shape = ShapeRole.Full,
                maxHeight = 240.dp,
                elevation = 1.dp,
                gap = 9.dp,
                margin = 16.dp,
                verticalPadding = 2.dp,
                itemHeight = 56.dp,
                horizontalPadding = 20.dp,
                iconSize = IconSizeSpec.Fixed(18.dp),
                iconGap = 6.dp
            ),
            SelectStyle.brandOverride(brand)
        )
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val shapeOnly = ComponentTokenOverrides(shapes = mapOf("select.shape" to ShapeRole.Full))
        assertEquals(SelectStyle(shape = ShapeRole.Full), SelectStyle.brandOverride(shapeOnly))
        assertNull(SelectStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_a_fixed_shape_over_the_scale() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("select.maxHeight" to 480.dp))
        val circle = ShapeSpec.Fixed(CircleShape)
        val styles = pantrixStyles(SelectStyle.override(SelectStyle(shape = circle, elevation = 0.dp)))
        assertEquals(ANDROID.with(maxHeight = 480.dp), SelectStyle.resolve(brand))
        val expected = ANDROID.with(shape = circle, maxHeight = 480.dp, elevation = 0.dp)
        assertEquals(expected, SelectStyle.resolve(brand, styles))
    }

    /** Two options that say the same are equal, and one that differs in any one thing is another. */
    @Test
    fun options_with_the_same_values_are_equal_and_name_their_fields() {
        val option = SelectOption(value = "tr", label = "Türkiye", icon = PantrixIcons.Folder, tagKey = "tr")
        val same = SelectOption(value = "tr", label = "Türkiye", icon = PantrixIcons.Folder, tagKey = "tr")
        assertEquals(option, same)
        assertEquals(option.hashCode(), same.hashCode())
        val others = listOf(
            SelectOption(value = "gb", label = "Türkiye", icon = PantrixIcons.Folder, tagKey = "tr"),
            SelectOption(value = "tr", label = "Turkey", icon = PantrixIcons.Folder, tagKey = "tr"),
            SelectOption(value = "tr", label = "Türkiye", icon = PantrixIcons.Search, tagKey = "tr"),
            SelectOption(value = "tr", label = "Türkiye", icon = PantrixIcons.Folder, enabled = false, tagKey = "tr"),
            SelectOption(value = "tr", label = "Türkiye", icon = PantrixIcons.Folder, tagKey = "turkiye"),
            SelectOption(value = "tr", label = "Türkiye", icon = PantrixIcons.Folder, group = "Europe", tagKey = "tr")
        )
        others.forEach { other ->
            assertNotEquals(option, other)
            assertNotEquals(option.hashCode(), other.hashCode(), "$other")
        }
        assertNotEquals<Any>(option, "tr")
        assertEquals(
            "SelectOption(value=tr, label=Türkiye, icon=null, enabled=true, group=null, supportingText=null, " +
                "own=false, tagKey=null)",
            SelectOption(value = "tr", label = "Türkiye").toString()
        )
        assertEquals(
            "SelectOption(value=7, label=Seven, icon=${PantrixIcons.Folder}, enabled=false, group=null, " +
                "supportingText=null, own=false, tagKey=seven)",
            SelectOption(value = 7, label = "Seven", icon = PantrixIcons.Folder, enabled = false, tagKey = "seven")
                .toString()
        )
    }
}

/** Android's preset: every field set. */
private val ANDROID = SelectStyle(
    shape = ShapeRole.Medium,
    maxHeight = 320.dp,
    elevation = 3.dp,
    gap = 4.dp,
    margin = 8.dp,
    verticalPadding = 8.dp,
    itemHeight = 48.dp,
    horizontalPadding = 14.dp,
    iconSize = IconSizeRole.ExtraLarge,
    iconGap = 12.dp
)

/** How many of a select style's fields are lengths. */
private const val DIMENSIONS = 9

/** This style's lengths, in the order they are declared. */
private fun SelectStyle.dimensions(): List<Dp> = listOf(
    maxHeight,
    elevation,
    gap,
    margin,
    verticalPadding,
    itemHeight,
    horizontalPadding,
    iconSize.onOwnScale,
    iconGap
)

/** Every style that differs from this one in one field alone. */
private fun SelectStyle.oneFieldApart(): List<SelectStyle> = listOf(
    with(shape = ShapeRole.Full),
    with(maxHeight = 321.dp),
    with(elevation = 4.dp),
    with(gap = 5.dp),
    with(margin = 9.dp),
    with(verticalPadding = 9.dp),
    with(itemHeight = 49.dp),
    with(horizontalPadding = 15.dp),
    with(iconSize = IconSizeSpec.Fixed(25.dp)),
    with(iconGap = 13.dp)
)

/** This style with the fields given here in place of its own. */
@Suppress("LongParameterList") // One for each field of the style.
private fun SelectStyle.with(
    shape: ShapeSpec = this.shape,
    maxHeight: Dp = this.maxHeight,
    elevation: Dp = this.elevation,
    gap: Dp = this.gap,
    margin: Dp = this.margin,
    verticalPadding: Dp = this.verticalPadding,
    itemHeight: Dp = this.itemHeight,
    horizontalPadding: Dp = this.horizontalPadding,
    iconSize: IconSizeSpec = this.iconSize,
    iconGap: Dp = this.iconGap
): SelectStyle = SelectStyle(
    shape,
    maxHeight,
    elevation,
    gap,
    margin,
    verticalPadding,
    itemHeight,
    horizontalPadding,
    iconSize,
    iconGap
)
