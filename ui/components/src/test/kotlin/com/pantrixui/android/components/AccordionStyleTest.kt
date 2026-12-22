package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.accordion.AccordionStyle
import com.pantrixui.android.components.container.card.CardStyle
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
import kotlin.test.assertTrue

/**
 * An accordion's style: the room in a header and around what it opens, the icons' size, the edge and its corners,
 * which Android's preset sets, of which density scales the room and leaves the rest, and which a brand, a theme or a
 * call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class AccordionStyleTest {
    /** Material 3's one-line list item, 56dp tall with 16dp at its sides. */
    @Test
    fun a_header_is_a_list_s_row() {
        assertEquals(ANDROID, AccordionStyle.preset)
    }

    /** A section that stands by itself is a card, and has a card's corners. */
    @Test
    fun the_corners_are_the_card_s() {
        val preset = AccordionStyle.preset
        assertEquals(CardStyle.preset.shape, preset.shape, "the corners")
        // Two lines of padding and an icon fit in the least height: a header with an icon is no taller for it.
        assertTrue(preset.iconSize.onOwnScale + preset.verticalPadding * 2 <= preset.headerMinHeight, "the icon")
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        CHANGES.forEach { (name, one) ->
            val expected = one(ANDROID)
            assertNotEquals(ANDROID, expected, "$name is changed to what it was")
            assertEquals(expected, ANDROID.merge(one(AccordionStyle())), "$name alone")
        }
        assertEquals(ANDROID, ANDROID.merge(AccordionStyle()))
        assertSame(ANDROID, ANDROID.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = AccordionStyle()
        assertEquals(ShapeSpec.Unspecified, unset.shape)
        assertEquals(List(DIMENSIONS) { Dp.Unspecified }, unset.dimensions())
    }

    /** The room around the words is air. An icon, an edge and a shape are marks, and a denser screen has the same. */
    @Test
    fun density_scales_the_height_the_paddings_and_the_gaps_and_leaves_the_rest() {
        assertSame(ANDROID, ANDROID.scaled(1f))
        val scaled = ANDROID.scaled(1.5f)
        assertEquals(listOf(84.dp, 24.dp, 18.dp, 24.dp, 18.dp, 24.dp, 1.dp, 12.dp), scaled.dimensions())
        assertEquals(ANDROID.shape, scaled.shape)
        PantrixDensity.entries.forEach { density ->
            val resolved = AccordionStyle.resolve(density = density)
            assertEquals(ANDROID.scaled(density.scale), resolved, "at $density")
        }
    }

    /** A style that sets one field is still a style that sets one field after it is scaled. */
    @Test
    fun what_a_style_does_not_set_stays_unset_when_it_is_scaled() {
        assertEquals(AccordionStyle(headerMinHeight = 60.dp), AccordionStyle(headerMinHeight = 40.dp).scaled(1.5f))
        assertEquals(AccordionStyle(sectionGap = 9.dp), AccordionStyle(sectionGap = 6.dp).scaled(1.5f))
        assertEquals(
            AccordionStyle(iconSize = IconSizeRole.Large),
            AccordionStyle(iconSize = IconSizeRole.Large).scaled(1.5f)
        )
        val round = AccordionStyle(shape = ShapeRole.Full)
        assertEquals(round, round.scaled(1.5f))
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = ANDROID.with()
        assertEquals(ANDROID, same)
        assertEquals(ANDROID.hashCode(), same.hashCode())
        val others = CHANGES.map { (_, one) -> one(ANDROID) }
        others.forEach { other -> assertNotEquals(ANDROID, other) }
        assertEquals(others.size + 1, (others + ANDROID).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(ANDROID, ShapeRole.Medium)
        assertEquals(
            "AccordionStyle(shape=Medium, headerMinHeight=${56.dp}, horizontalPadding=${16.dp}, " +
                "verticalPadding=${12.dp}, contentPadding=${16.dp}, iconGap=${12.dp}, " +
                "iconSize=${IconSizeRole.ExtraLarge}, borderWidth=${1.dp}, sectionGap=${8.dp})",
            ANDROID.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            shapes = mapOf("accordion.shape" to ShapeRole.Full),
            dimensions = mapOf(
                "accordion.headerMinHeight" to 64.dp,
                "accordion.horizontalPadding" to 20.dp,
                "accordion.verticalPadding" to 14.dp,
                "accordion.contentPadding" to 22.dp,
                "accordion.iconGap" to 10.dp,
                "accordion.iconSize" to 28.dp,
                "accordion.borderWidth" to 2.dp,
                "accordion.sectionGap" to 4.dp
            )
        )
        val branded = AccordionStyle(
            shape = ShapeRole.Full,
            headerMinHeight = 64.dp,
            horizontalPadding = 20.dp,
            verticalPadding = 14.dp,
            contentPadding = 22.dp,
            iconGap = 10.dp,
            iconSize = IconSizeSpec.Fixed(28.dp),
            borderWidth = 2.dp,
            sectionGap = 4.dp
        )
        assertEquals(branded, AccordionStyle.brandOverride(brand))
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val gapOnly = ComponentTokenOverrides(dimensions = mapOf("accordion.sectionGap" to 4.dp))
        assertEquals(AccordionStyle(sectionGap = 4.dp), AccordionStyle.brandOverride(gapOnly))
        assertNull(AccordionStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("card.elevation" to 4.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("accordion.headerMinHeight" to 64.dp))
        val themedOnly = AccordionStyle(shape = ShapeRole.Small, sectionGap = 12.dp)
        val styles = pantrixStyles(AccordionStyle.override(themedOnly))
        val branded = ANDROID.with(headerMinHeight = 64.dp)
        assertEquals(branded, AccordionStyle.resolve(brand))
        val themed = branded.with(shape = ShapeRole.Small, sectionGap = 12.dp)
        assertEquals(themed, AccordionStyle.resolve(brand, styles))
        assertEquals(
            themed.scaled(PantrixDensity.Spacious.scale),
            AccordionStyle.resolve(brand, styles, PantrixDensity.Spacious)
        )
    }
}

/** Android's preset, which the tests change a field at a time. */
private val ANDROID = AccordionStyle(
    shape = ShapeRole.Medium,
    headerMinHeight = 56.dp,
    horizontalPadding = 16.dp,
    verticalPadding = 12.dp,
    contentPadding = 16.dp,
    iconGap = 12.dp,
    iconSize = IconSizeRole.ExtraLarge,
    borderWidth = 1.dp,
    sectionGap = 8.dp
)

/** How many of a style's fields are sizes: all but its shape. */
private const val DIMENSIONS = 8

/** Each field changed by itself, by its name. */
private val CHANGES: List<Pair<String, (AccordionStyle) -> AccordionStyle>> = listOf(
    "shape" to { it.with(shape = ShapeRole.Full) },
    "headerMinHeight" to { it.with(headerMinHeight = 64.dp) },
    "horizontalPadding" to { it.with(horizontalPadding = 20.dp) },
    "verticalPadding" to { it.with(verticalPadding = 14.dp) },
    "contentPadding" to { it.with(contentPadding = 22.dp) },
    "iconGap" to { it.with(iconGap = 10.dp) },
    "iconSize" to { it.with(iconSize = IconSizeSpec.Fixed(28.dp)) },
    "borderWidth" to { it.with(borderWidth = 2.dp) },
    "sectionGap" to { it.with(sectionGap = 4.dp) }
)

private fun AccordionStyle.dimensions(): List<Dp> = listOf(
    headerMinHeight,
    horizontalPadding,
    verticalPadding,
    contentPadding,
    iconGap,
    iconSize.onOwnScale,
    borderWidth,
    sectionGap
)

/** [this] with the fields given changed, and the rest as they are. */
@Suppress("LongParameterList") // One for each field of the style.
private fun AccordionStyle.with(
    shape: ShapeSpec = this.shape,
    headerMinHeight: Dp = this.headerMinHeight,
    horizontalPadding: Dp = this.horizontalPadding,
    verticalPadding: Dp = this.verticalPadding,
    contentPadding: Dp = this.contentPadding,
    iconGap: Dp = this.iconGap,
    iconSize: IconSizeSpec = this.iconSize,
    borderWidth: Dp = this.borderWidth,
    sectionGap: Dp = this.sectionGap
): AccordionStyle = AccordionStyle(
    shape = shape,
    headerMinHeight = headerMinHeight,
    horizontalPadding = horizontalPadding,
    verticalPadding = verticalPadding,
    contentPadding = contentPadding,
    iconGap = iconGap,
    iconSize = iconSize,
    borderWidth = borderWidth,
    sectionGap = sectionGap
)
