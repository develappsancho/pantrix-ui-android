package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbSeparator
import com.pantrixui.android.components.navigation.breadcrumb.BreadcrumbStyle
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.IconSizeRole
import com.pantrixui.android.foundation.token.iconsize.IconSizeSpec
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
 * A breadcrumb's style: the room between a page and the mark beside it, the mark's size and what it is, and the size
 * of a page's own icon, which Android's preset sets, of which density scales the room and leaves the mark and the
 * icon, and which a brand, a theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class BreadcrumbStyleTest {
    /** A trail of pages is a line of text: 16dp arrows and icons, 4dp from the words. */
    @Test
    fun the_preset_is_a_line_of_text() {
        assertEquals(ALL, BreadcrumbStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        CHANGES.forEach { (name, one) ->
            val expected = one(ALL)
            assertNotEquals(ALL, expected, "$name is changed to what it was")
            assertEquals(expected, ALL.merge(one(BreadcrumbStyle())), "$name alone")
        }
        assertEquals(ALL, ALL.merge(BreadcrumbStyle()))
        assertSame(ALL, ALL.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        assertEquals(List(4) { Dp.Unspecified }, BreadcrumbStyle().dimensions())
        assertNull(BreadcrumbStyle().separator)
    }

    /** The room beside a mark is air. The mark and the icon are marks, the same when denser. */
    @Test
    fun density_scales_the_room_and_leaves_the_mark_and_the_icon() {
        assertSame(ALL, ALL.scaled(1f))
        assertEquals(listOf(6.dp, 16.dp, 16.dp, Dp.Unspecified), ALL.scaled(1.5f).dimensions())
        assertEquals(
            listOf(6.dp, 12.dp, 20.dp, Dp.Unspecified),
            BreadcrumbStyle(4.dp, 12.dp, IconSizeSpec.Fixed(20.dp)).scaled(1.5f).dimensions()
        )
        // A row told its height is room, scaled with the rest; what the mark is is no size.
        val told = BreadcrumbStyle(minHeight = 20.dp, separator = BreadcrumbSeparator.Slash).scaled(1.5f)
        assertEquals(30.dp, told.minHeight)
        assertEquals(BreadcrumbSeparator.Slash, told.separator)
        PantrixDensity.entries.forEach { density ->
            val resolved = BreadcrumbStyle.resolve(density = density)
            assertEquals(ALL.scaled(density.scale), resolved, "at $density")
        }
    }

    /** A style that sets one field is still a style that sets one field after it is scaled. */
    @Test
    fun what_a_style_does_not_set_stays_unset_when_it_is_scaled() {
        assertEquals(BreadcrumbStyle(itemGap = 6.dp), BreadcrumbStyle(itemGap = 4.dp).scaled(1.5f))
        assertEquals(BreadcrumbStyle(separatorSize = 16.dp), BreadcrumbStyle(separatorSize = 16.dp).scaled(1.5f))
        assertEquals(
            BreadcrumbStyle(iconSize = IconSizeRole.Medium),
            BreadcrumbStyle(iconSize = IconSizeRole.Medium).scaled(1.5f)
        )
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = BreadcrumbStyle(
            itemGap = 4.dp,
            separatorSize = 16.dp,
            iconSize = IconSizeRole.Medium,
            separator = BreadcrumbSeparator.Chevron
        )
        assertEquals(ALL, same)
        assertEquals(ALL.hashCode(), same.hashCode())
        // Each field changed by itself, and the sizes turned about: a style is not the sum of its fields.
        val others = CHANGES.map { (_, one) -> one(ALL) } + BreadcrumbStyle(16.dp, 4.dp, IconSizeRole.Medium) +
            BreadcrumbStyle(4.dp, 20.dp, IconSizeSpec.Fixed(12.dp))
        others.forEach { other -> assertNotEquals(ALL, other) }
        assertEquals(others.size + 1, (others + ALL).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(ALL, "a style")
        assertEquals(
            "BreadcrumbStyle(itemGap=${4.dp}, separatorSize=${12.dp}, iconSize=${IconSizeSpec.Fixed(20.dp)}, " +
                "minHeight=${Dp.Unspecified}, separator=null)",
            BreadcrumbStyle(itemGap = 4.dp, separatorSize = 12.dp, iconSize = IconSizeSpec.Fixed(20.dp)).toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            dimensions = mapOf(
                "breadcrumb.itemGap" to 6.dp,
                "breadcrumb.separatorSize" to 20.dp,
                "breadcrumb.iconSize" to 18.dp
            )
        )
        assertEquals(BreadcrumbStyle(6.dp, 20.dp, IconSizeSpec.Fixed(18.dp)), BreadcrumbStyle.brandOverride(brand))
        // One token is enough: the other fields stay unset, and the preset keeps them.
        TOKENS.forEach { (token, one) ->
            val alone = ComponentTokenOverrides(dimensions = mapOf(token to 22.dp))
            assertEquals(one(22.dp), BreadcrumbStyle.brandOverride(alone), token)
        }
        val anothers = ComponentTokenOverrides(dimensions = mapOf("card.elevation" to 4.dp))
        assertNull(BreadcrumbStyle.brandOverride(anothers))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("breadcrumb.separatorSize" to 20.dp))
        val own = BreadcrumbStyle(itemGap = 6.dp, iconSize = IconSizeSpec.Fixed(18.dp))
        val styles = pantrixStyles(BreadcrumbStyle.override(own))
        val branded = ALL.changed(separatorSize = 20.dp)
        assertEquals(branded, BreadcrumbStyle.resolve(brand))
        val themed = branded.changed(itemGap = 6.dp, iconSize = IconSizeSpec.Fixed(18.dp))
        assertEquals(themed, BreadcrumbStyle.resolve(brand, styles))
        assertEquals(
            themed.scaled(PantrixDensity.Spacious.scale),
            BreadcrumbStyle.resolve(brand, styles, PantrixDensity.Spacious)
        )
    }
}

private val CHEVRON = BreadcrumbSeparator.Chevron

/** Android's preset. */
private val ALL = BreadcrumbStyle(
    itemGap = 4.dp,
    separatorSize = 16.dp,
    iconSize = IconSizeRole.Medium,
    separator = CHEVRON
)

private fun BreadcrumbStyle.dimensions(): List<Dp> = listOf(itemGap, separatorSize, iconSize.onOwnScale, minHeight)

/** Each field changed by itself, by its name. */
private val CHANGES: List<Pair<String, (BreadcrumbStyle) -> BreadcrumbStyle>> = listOf(
    "itemGap" to { it.changed(itemGap = 8.dp) },
    "separatorSize" to { it.changed(separatorSize = 12.dp) },
    "iconSize" to { it.changed(iconSize = IconSizeSpec.Fixed(20.dp)) },
    "minHeight" to { it.changed(minHeight = 24.dp) },
    "separator" to { it.changed(separator = BreadcrumbSeparator.Slash) }
)

/** This style with the fields given changed, and the others as they are. */
private fun BreadcrumbStyle.changed(
    itemGap: Dp = this.itemGap,
    separatorSize: Dp = this.separatorSize,
    iconSize: IconSizeSpec = this.iconSize,
    minHeight: Dp = this.minHeight,
    separator: BreadcrumbSeparator? = this.separator
): BreadcrumbStyle = BreadcrumbStyle(itemGap, separatorSize, iconSize, minHeight, separator)

/** A brand's token for each field, and the style that sets that field alone. */
private val TOKENS: List<Pair<String, (Dp) -> BreadcrumbStyle>> = listOf(
    "breadcrumb.itemGap" to { BreadcrumbStyle(itemGap = it) },
    "breadcrumb.separatorSize" to { BreadcrumbStyle(separatorSize = it) },
    "breadcrumb.iconSize" to { BreadcrumbStyle(iconSize = IconSizeSpec.Fixed(it)) },
    "breadcrumb.minHeight" to { BreadcrumbStyle(minHeight = it) }
)
