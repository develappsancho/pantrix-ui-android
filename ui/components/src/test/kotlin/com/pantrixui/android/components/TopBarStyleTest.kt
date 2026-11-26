package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.topbar.BackButtonIcon
import com.pantrixui.android.components.container.topbar.TopBarStyle
import com.pantrixui.android.components.container.topbar.TopBarTitleAlignment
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
 * A top bar's style: its two heights and the room in it, where its title stands and which icon goes back, which
 * Android's preset sets, of which density scales the heights and the room and leaves the rest, and which a brand, a
 * theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class TopBarStyleTest {
    /** Android's bar: 54dp, the title at the start, and an arrow that goes back. */
    @Test
    fun the_preset_is_android_s_bar() {
        assertEquals(ANDROID, TopBarStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        CHANGES.forEach { (name, one) ->
            val expected = one(ANDROID)
            assertNotEquals(ANDROID, expected, "$name is changed to what it was")
            assertEquals(expected, ANDROID.merge(one(TopBarStyle())), "$name alone")
        }
        assertEquals(ANDROID, ANDROID.merge(TopBarStyle()))
        assertSame(ANDROID, ANDROID.merge(null))
    }

    @Test
    fun a_style_given_nothing_sets_nothing() {
        val unset = TopBarStyle()
        assertEquals(List(DIMENSIONS) { Dp.Unspecified }, unset.dimensions())
        assertNull(unset.titleAlignment)
        assertNull(unset.backIcon)
    }

    /** The heights and the room in the bar are air. Where the title stands and which icon goes back are not. */
    @Test
    fun density_scales_the_heights_and_the_room_and_leaves_the_rest() {
        assertSame(ANDROID, ANDROID.scaled(1f))
        val scaled = ANDROID.scaled(1.5f)
        assertEquals(listOf(81.dp, 159.dp, 12.dp, 24.dp, 12.dp), scaled.dimensions())
        assertEquals(ANDROID.titleAlignment, scaled.titleAlignment)
        assertEquals(ANDROID.backIcon, scaled.backIcon)
        val centred = ANDROID.with(titleAlignment = TopBarTitleAlignment.Center, backIcon = BackButtonIcon.Chevron)
        assertEquals(TopBarTitleAlignment.Center to BackButtonIcon.Chevron, centred.scaled(1.5f).placeAndIcon())
        PantrixDensity.entries.forEach { density ->
            val resolved = TopBarStyle.resolve(density = density)
            assertEquals(ANDROID.scaled(density.scale), resolved, "at $density")
        }
    }

    /** A style that sets one field is still a style that sets one field after it is scaled. */
    @Test
    fun what_a_style_does_not_set_stays_unset_when_it_is_scaled() {
        assertEquals(TopBarStyle(height = 90.dp), TopBarStyle(height = 60.dp).scaled(1.5f))
        assertEquals(TopBarStyle(titleGap = 9.dp), TopBarStyle(titleGap = 6.dp).scaled(1.5f))
        assertEquals(TopBarStyle(expandedHeight = 150.dp), TopBarStyle(expandedHeight = 100.dp).scaled(1.5f))
        val chevron = TopBarStyle(backIcon = BackButtonIcon.Chevron)
        assertEquals(chevron, chevron.scaled(1.5f))
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val same = ANDROID.with()
        assertEquals(ANDROID, same)
        assertEquals(ANDROID.hashCode(), same.hashCode())
        val others = CHANGES.map { (_, one) -> one(ANDROID) }
        others.forEach { other -> assertNotEquals(ANDROID, other) }
        assertEquals(others.size + 1, (others + ANDROID).map { it.hashCode() }.toSet().size, "two of them hash alike")
        assertNotEquals<Any>(ANDROID, BackButtonIcon.Arrow)
        assertEquals(
            "TopBarStyle(height=${54.dp}, expandedHeight=${106.dp}, horizontalPadding=${8.dp}, " +
                "titleInset=${16.dp}, titleGap=${8.dp}, titleAlignment=Start, backIcon=Arrow)",
            ANDROID.toString()
        )
    }

    /** A brand's tokens are sizes. Where the title stands and which icon goes back are the platform's and a theme's. */
    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            dimensions = mapOf(
                "topBar.height" to 72.dp,
                "topBar.expandedHeight" to 130.dp,
                "topBar.horizontalPadding" to 12.dp,
                "topBar.titleInset" to 24.dp,
                "topBar.titleGap" to 10.dp
            )
        )
        val branded = TopBarStyle(
            height = 72.dp,
            expandedHeight = 130.dp,
            horizontalPadding = 12.dp,
            titleInset = 24.dp,
            titleGap = 10.dp
        )
        assertEquals(branded, TopBarStyle.brandOverride(brand))
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val heightOnly = ComponentTokenOverrides(dimensions = mapOf("topBar.height" to 72.dp))
        assertEquals(TopBarStyle(height = 72.dp), TopBarStyle.brandOverride(heightOnly))
        assertNull(TopBarStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("icon.size" to 24.dp))))
    }

    @Test
    fun a_theme_s_override_goes_over_the_brand_s_and_the_density_over_both() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("topBar.height" to 72.dp))
        val styles = pantrixStyles(
            TopBarStyle.override(TopBarStyle(titleGap = 12.dp, titleAlignment = TopBarTitleAlignment.Center))
        )
        val branded = ANDROID.with(height = 72.dp)
        assertEquals(branded, TopBarStyle.resolve(brand))
        val themed = branded.with(titleGap = 12.dp, titleAlignment = TopBarTitleAlignment.Center)
        assertEquals(themed, TopBarStyle.resolve(brand, styles))
        assertEquals(
            themed.scaled(PantrixDensity.Spacious.scale),
            TopBarStyle.resolve(brand, styles, PantrixDensity.Spacious)
        )
    }
}

/** Android's preset, which the tests change a field at a time. */
private val ANDROID = TopBarStyle(
    height = 54.dp,
    expandedHeight = 106.dp,
    horizontalPadding = 8.dp,
    titleInset = 16.dp,
    titleGap = 8.dp,
    titleAlignment = TopBarTitleAlignment.Start,
    backIcon = BackButtonIcon.Arrow
)

/** How many of a style's fields are sizes. */
private const val DIMENSIONS = 5

/** Each field changed by itself, by its name. */
private val CHANGES: List<Pair<String, (TopBarStyle) -> TopBarStyle>> = listOf(
    "height" to { it.with(height = 70.dp) },
    "expandedHeight" to { it.with(expandedHeight = 120.dp) },
    "horizontalPadding" to { it.with(horizontalPadding = 12.dp) },
    "titleInset" to { it.with(titleInset = 20.dp) },
    "titleGap" to { it.with(titleGap = 10.dp) },
    "titleAlignment" to { it.with(titleAlignment = TopBarTitleAlignment.Center) },
    "backIcon" to { it.with(backIcon = BackButtonIcon.Chevron) }
)

private fun TopBarStyle.dimensions(): List<Dp> =
    listOf(height, expandedHeight, horizontalPadding, titleInset, titleGap)

private fun TopBarStyle.placeAndIcon(): Pair<TopBarTitleAlignment?, BackButtonIcon?> = titleAlignment to backIcon

/** [this] with the fields given changed, and the rest as they are. */
private fun TopBarStyle.with(
    height: Dp = this.height,
    expandedHeight: Dp = this.expandedHeight,
    horizontalPadding: Dp = this.horizontalPadding,
    titleInset: Dp = this.titleInset,
    titleGap: Dp = this.titleGap,
    titleAlignment: TopBarTitleAlignment? = this.titleAlignment,
    backIcon: BackButtonIcon? = this.backIcon
): TopBarStyle = TopBarStyle(
    height = height,
    expandedHeight = expandedHeight,
    horizontalPadding = horizontalPadding,
    titleInset = titleInset,
    titleGap = titleGap,
    titleAlignment = titleAlignment,
    backIcon = backIcon
)
