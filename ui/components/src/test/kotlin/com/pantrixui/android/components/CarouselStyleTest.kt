package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.carousel.CarouselControls
import com.pantrixui.android.components.data.carousel.CarouselIndicator
import com.pantrixui.android.components.data.carousel.CarouselPlacement
import com.pantrixui.android.components.data.carousel.CarouselStyle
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
 * A carousel's style: the room between two slides and beside the one on screen, the dots and the room around them,
 * and what is shown under the slides, of which density scales the rooms and leaves a dot, and which a brand, a theme
 * or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class CarouselStyleTest {
    /** A swipe turns the slides: the buttons are shown while a mouse or a keyboard leads, unless told otherwise. */
    @Test
    fun the_carousel_shows_its_buttons_without_touch_unless_told_otherwise() {
        assertEquals(ALL, CarouselStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        CHANGES.forEach { (name, one) ->
            val expected = one(ALL)
            assertNotEquals(ALL, expected, "$name is changed to what it was")
            assertEquals(expected, ALL.merge(one(CarouselStyle())), "$name alone")
        }
        assertEquals(ALL, ALL.merge(CarouselStyle()))
        assertSame(ALL, ALL.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = CarouselStyle()
        assertEquals(List(5) { Dp.Unspecified }, unset.dimensions())
        assertNull(unset.indicator)
        assertNull(unset.controls)
        assertNull(unset.placement)
    }

    /** The rooms are air. A dot is a mark, the same when denser. */
    @Test
    fun density_scales_the_rooms_and_leaves_a_dot() {
        assertSame(ALL, ALL.scaled(1f))
        val sized = ALL.with(peek = 24.dp)
        val scaled = sized.scaled(1.5f)
        assertEquals(listOf(12.dp, 36.dp, 8.dp, 12.dp, 18.dp), scaled.dimensions())
        val shown = listOf<Any?>(scaled.indicator, scaled.controls, scaled.placement)
        assertEquals(listOf(sized.indicator, sized.controls, sized.placement), shown)
        PantrixDensity.entries.forEach { density ->
            val resolved = CarouselStyle.resolve(density = density)
            assertEquals(ALL.scaled(density.scale), resolved, "at $density")
        }
    }

    /** A style that sets one field is still a style that sets one field after it is scaled. */
    @Test
    fun what_a_style_does_not_set_stays_unset_when_it_is_scaled() {
        assertEquals(CarouselStyle(pageSpacing = 12.dp), CarouselStyle(pageSpacing = 8.dp).scaled(1.5f))
        assertEquals(CarouselStyle(peek = 36.dp), CarouselStyle(peek = 24.dp).scaled(1.5f))
        assertEquals(CarouselStyle(indicatorSize = 8.dp), CarouselStyle(indicatorSize = 8.dp).scaled(1.5f))
        assertEquals(CarouselStyle(indicatorGap = 12.dp), CarouselStyle(indicatorGap = 8.dp).scaled(1.5f))
        assertEquals(CarouselStyle(indicatorSpacing = 18.dp), CarouselStyle(indicatorSpacing = 12.dp).scaled(1.5f))
        val shown = CarouselStyle(
            indicator = CarouselIndicator.Count,
            controls = CarouselControls.Always,
            placement = CarouselPlacement.Overlaid
        )
        assertEquals(shown, shown.scaled(1.5f))
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = ALL.with()
        assertEquals(ALL, same)
        assertEquals(ALL.hashCode(), same.hashCode())
        val others = CHANGES.map { (_, one) -> one(ALL) }
        others.forEach { other -> assertNotEquals(ALL, other) }
        assertEquals(others.size + 1, (others + ALL).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(ALL, CarouselIndicator.Dots)
        assertEquals(
            "CarouselStyle(pageSpacing=${8.dp}, peek=${24.dp}, indicatorSize=${6.dp}, indicatorGap=${10.dp}, " +
                "indicatorSpacing=${12.dp}, indicator=Count, controls=Always, placement=Overlaid)",
            CarouselStyle(
                8.dp,
                24.dp,
                6.dp,
                10.dp,
                12.dp,
                CarouselIndicator.Count,
                CarouselControls.Always,
                CarouselPlacement.Overlaid
            ).toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val each = TOKENS.mapIndexed { place, token -> token to (place + 1).dp }.toMap()
        val brand = ComponentTokenOverrides(dimensions = each)
        assertEquals(CarouselStyle(1.dp, 2.dp, 3.dp, 4.dp, 5.dp), CarouselStyle.brandOverride(brand))
        // One token is enough: the other fields stay unset, and the preset keeps them.
        TOKENS.forEachIndexed { place, token ->
            val alone = ComponentTokenOverrides(dimensions = mapOf(token to 22.dp))
            val expected = List(TOKENS.size) { if (it == place) 22.dp else Dp.Unspecified }
            assertEquals(expected, CarouselStyle.brandOverride(alone)?.dimensions(), token)
        }
        val anothers = ComponentTokenOverrides(dimensions = mapOf("card.elevation" to 4.dp))
        assertNull(CarouselStyle.brandOverride(anothers))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("carousel.peek" to 16.dp))
        val styles = pantrixStyles(
            CarouselStyle.override(CarouselStyle(indicatorGap = 6.dp, controls = CarouselControls.Always))
        )
        val branded = ALL.with(peek = 16.dp)
        assertEquals(branded, CarouselStyle.resolve(brand))
        val themed = branded.with(indicatorGap = 6.dp, controls = CarouselControls.Always)
        assertEquals(themed, CarouselStyle.resolve(brand, styles))
        assertEquals(
            themed.scaled(PantrixDensity.Spacious.scale),
            CarouselStyle.resolve(brand, styles, PantrixDensity.Spacious)
        )
    }
}

/** The preset, which the tests change a field at a time. */
private val ALL = CarouselStyle(
    pageSpacing = 8.dp,
    peek = 0.dp,
    indicatorSize = 8.dp,
    indicatorGap = 8.dp,
    indicatorSpacing = 12.dp,
    indicator = CarouselIndicator.Dots,
    controls = CarouselControls.WithoutTouch,
    placement = CarouselPlacement.Below
)

/** A brand's token for each size, in the order of [dimensions]. */
private val TOKENS = listOf(
    "carousel.pageSpacing",
    "carousel.peek",
    "carousel.indicatorSize",
    "carousel.indicatorGap",
    "carousel.indicatorSpacing"
)

/** Each field changed by itself, by its name. */
private val CHANGES: List<Pair<String, (CarouselStyle) -> CarouselStyle>> = listOf(
    "pageSpacing" to { it.with(pageSpacing = 16.dp) },
    "peek" to { it.with(peek = 24.dp) },
    "indicatorSize" to { it.with(indicatorSize = 6.dp) },
    "indicatorGap" to { it.with(indicatorGap = 10.dp) },
    "indicatorSpacing" to { it.with(indicatorSpacing = 20.dp) },
    "indicator" to { it.with(indicator = CarouselIndicator.Count) },
    "controls" to { it.with(controls = CarouselControls.Always) },
    "placement" to { it.with(placement = CarouselPlacement.Overlaid) }
)

private fun CarouselStyle.dimensions(): List<Dp> =
    listOf(pageSpacing, peek, indicatorSize, indicatorGap, indicatorSpacing)

/** [this] with the fields given changed, and the rest as they are. */
@Suppress("LongParameterList") // One for each field of the style.
private fun CarouselStyle.with(
    pageSpacing: Dp = this.pageSpacing,
    peek: Dp = this.peek,
    indicatorSize: Dp = this.indicatorSize,
    indicatorGap: Dp = this.indicatorGap,
    indicatorSpacing: Dp = this.indicatorSpacing,
    indicator: CarouselIndicator? = this.indicator,
    controls: CarouselControls? = this.controls,
    placement: CarouselPlacement? = this.placement
): CarouselStyle = CarouselStyle(
    pageSpacing = pageSpacing,
    peek = peek,
    indicatorSize = indicatorSize,
    indicatorGap = indicatorGap,
    indicatorSpacing = indicatorSpacing,
    indicator = indicator,
    controls = controls,
    placement = placement
)
