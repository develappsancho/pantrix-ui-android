package com.pantrixui.android.components

import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.showcase.ShowcaseScaffoldStyle
import com.pantrixui.android.foundation.token.shape.ShapeRole
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * The showcase scaffold's style: its preset's share, widths, corners, rooms and shadow; the rooms follow the density,
 * and a style changes one field at a time.
 */
@RunWith(RobolectricTestRunner::class)
class ShowcaseScaffoldStyleTest {
    @Test
    fun the_preset_has_its_share_widths_corners_rooms_and_shadow() {
        assertEquals(preset(room = 24, gap = 24, elevation = 2), ShowcaseScaffoldStyle.preset)
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = preset(room = 24, gap = 24, elevation = 2)
        val each = listOf(
            ShowcaseScaffoldStyle(showcaseShare = 0.4f),
            ShowcaseScaffoldStyle(formMaxWidth = 400.dp),
            ShowcaseScaffoldStyle(formPadding = 12.dp),
            ShowcaseScaffoldStyle(sectionGap = 12.dp),
            ShowcaseScaffoldStyle(showcasePadding = 12.dp),
            ShowcaseScaffoldStyle(showcaseInset = 12.dp),
            ShowcaseScaffoldStyle(showcaseShape = ShapeRole.Small),
            ShowcaseScaffoldStyle(cardMaxWidth = 900.dp),
            ShowcaseScaffoldStyle(cardMaxHeight = 600.dp),
            ShowcaseScaffoldStyle(cardMargin = 12.dp),
            ShowcaseScaffoldStyle(cardShape = ShapeRole.Small),
            ShowcaseScaffoldStyle(cardElevation = 6.dp),
            ShowcaseScaffoldStyle(barPadding = 6.dp)
        )
        val merged = each.map { base.merge(it) }
        // Each takes the one field it sets, and differs from the base and from every other by it alone.
        assertEquals(each.size + 1, (merged + base).toSet().size)
        assertEquals(0.4f, merged[0].showcaseShare)
        assertEquals(base.formMaxWidth, merged[0].formMaxWidth)
        assertEquals(6.dp, merged[merged.size - 2].cardElevation)
        assertEquals(base.cardShape, merged[merged.size - 2].cardShape)
        assertEquals(6.dp, merged.last().barPadding)
        assertEquals(base, base.merge(ShowcaseScaffoldStyle()))
        assertSame(base, base.merge(null))
    }

    /** The rooms are air and follow the density; the share, the widths, the corners and the shadow stay. */
    @Test
    fun density_scales_the_rooms_alone() {
        val base = preset(room = 24, gap = 24, elevation = 2)
        assertSame(base, base.scaled(1f))
        val dense = base.scaled(0.5f)
        assertTrue(dense.formPadding < base.formPadding)
        assertTrue(dense.sectionGap < base.sectionGap)
        assertTrue(dense.showcasePadding < base.showcasePadding)
        assertTrue(dense.cardMargin < base.cardMargin)
        assertTrue(dense.barPadding < base.barPadding)
        val kept = { style: ShowcaseScaffoldStyle ->
            listOf(
                style.showcaseShare,
                style.formMaxWidth,
                style.cardMaxWidth,
                style.cardMaxHeight,
                style.cardElevation
            )
        }
        assertEquals(kept(base), kept(dense))
        assertEquals(base.showcaseShape to base.cardShape, dense.showcaseShape to dense.cardShape)
    }

    @Test
    fun the_showcase_takes_more_than_nought_and_less_than_all_of_the_room() {
        assertFailsWith<IllegalArgumentException> { ShowcaseScaffoldStyle(showcaseShare = 0f) }
        assertFailsWith<IllegalArgumentException> { ShowcaseScaffoldStyle(showcaseShare = 1f) }
        assertEquals(0.3f, ShowcaseScaffoldStyle(showcaseShare = 0.3f).showcaseShare)
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val style = preset(room = 24, gap = 24, elevation = 2)
        assertEquals(style, preset(room = 24, gap = 24, elevation = 2))
        assertEquals(style.hashCode(), preset(room = 24, gap = 24, elevation = 2).hashCode())
        assertNotEquals(style, preset(room = 24, gap = 24, elevation = 1))
        assertTrue("formMaxWidth=${440.dp}" in style.toString())
        assertTrue("cardElevation=${2.dp}" in style.toString())
    }
}

/** The preset as the style writes it out, from its rooms, its gap, its shadow and its bars' room. */
private fun preset(
    room: Int,
    gap: Int,
    elevation: Int,
    bar: Int = 12
) = ShowcaseScaffoldStyle(
    showcaseShare = 0.5f,
    formMaxWidth = 440.dp,
    formPadding = room.dp,
    sectionGap = gap.dp,
    showcasePadding = room.dp,
    showcaseInset = 0.dp,
    showcaseShape = ShapeRole.Large,
    cardMaxWidth = 1120.dp,
    cardMaxHeight = 760.dp,
    cardMargin = 32.dp,
    cardShape = ShapeRole.Large,
    cardElevation = elevation.dp,
    barPadding = bar.dp
)
