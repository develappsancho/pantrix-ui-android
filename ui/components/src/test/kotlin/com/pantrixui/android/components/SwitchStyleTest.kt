package com.pantrixui.android.components

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.switchbutton.SwitchStyle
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
import kotlin.test.assertTrue

/**
 * A switch's style: its track, its thumb's three sizes, its edge and what the thumb looks like, which density leaves
 * alone, and which a brand, a theme or a call can change one at a time.
 */
@RunWith(RobolectricTestRunner::class)
class SwitchStyleTest {
    /** Material 3's switch, whose thumb grows from off to on and further while it is held, inside an edge. */
    @Test
    fun the_switch_is_material_s() {
        assertEquals(
            SwitchStyle(
                trackWidth = 52.dp,
                trackHeight = 32.dp,
                thumbSizeOff = 16.dp,
                thumbSizeOn = 24.dp,
                thumbSizePressed = 28.dp,
                strokeWidth = 2.dp,
                thumbAlwaysLight = false,
                thumbShadow = 0.dp
            ),
            SwitchStyle.preset
        )
    }

    /** The thumb is inside its track's edge at every size it takes, with room to travel. */
    @Test
    fun the_thumb_fits_inside_the_track_s_edge_at_every_size() {
        val style = SwitchStyle.preset
        val inside = style.trackHeight - style.strokeWidth * 2
        listOf(style.thumbSizeOff, style.thumbSizeOn, style.thumbSizePressed).forEach { thumb ->
            assertTrue(thumb <= inside, "a thumb of $thumb in a track $inside high inside its edge")
        }
        assertTrue(style.trackWidth > style.trackHeight, "the thumb has nowhere to go")
    }

    @Test
    fun a_merged_style_takes_what_the_other_sets_and_keeps_the_rest() {
        val base = SwitchStyle.preset
        assertEquals(60.dp, base.merge(SwitchStyle(trackWidth = 60.dp)).trackWidth)
        assertEquals(36.dp, base.merge(SwitchStyle(trackHeight = 36.dp)).trackHeight)
        assertEquals(12.dp, base.merge(SwitchStyle(thumbSizeOff = 12.dp)).thumbSizeOff)
        assertEquals(20.dp, base.merge(SwitchStyle(thumbSizeOn = 20.dp)).thumbSizeOn)
        assertEquals(26.dp, base.merge(SwitchStyle(thumbSizePressed = 26.dp)).thumbSizePressed)
        assertEquals(1.dp, base.merge(SwitchStyle(strokeWidth = 1.dp)).strokeWidth)
        assertEquals(true, base.merge(SwitchStyle(thumbAlwaysLight = true)).thumbAlwaysLight)
        assertEquals(3.dp, base.merge(SwitchStyle(thumbShadow = 3.dp)).thumbShadow)
        // One field at a time: the rest stay the base's.
        assertEquals(
            SwitchStyle(
                trackWidth = 52.dp,
                trackHeight = 32.dp,
                thumbSizeOff = 16.dp,
                thumbSizeOn = 24.dp,
                thumbSizePressed = 28.dp,
                strokeWidth = 2.dp,
                thumbAlwaysLight = false,
                thumbShadow = 3.dp
            ),
            base.merge(SwitchStyle(thumbShadow = 3.dp))
        )
        assertEquals(base, base.merge(SwitchStyle()))
        assertSame(base, base.merge(null))
        assertEquals(Dp.Unspecified to null, SwitchStyle().trackWidth to SwitchStyle().thumbAlwaysLight)
    }

    /**
     * A track, its thumb and its edge are not air: a denser screen has the same switch, with less room around it.
     * The room around the thumb is no value of the style's, so nothing can move the thumb off the track's middle.
     */
    @Test
    fun density_leaves_the_style_alone() {
        val style = SwitchStyle.preset
        assertSame(style, style.scaled(1.5f))
        PantrixDensity.entries.forEach { density ->
            val resolved = SwitchStyle.resolve(density = density)
            assertEquals(style, resolved, "at $density")
        }
    }

    @Test
    fun styles_with_the_same_values_are_equal_and_name_their_fields() {
        val style = LIGHT_THUMB
        val same = SwitchStyle().merge(style)
        assertEquals(style, same)
        assertEquals(style.hashCode(), same.hashCode())
        listOf(
            SwitchStyle(trackWidth = 60.dp),
            SwitchStyle(trackHeight = 36.dp),
            SwitchStyle(thumbSizeOff = 12.dp),
            SwitchStyle(thumbSizeOn = 20.dp),
            SwitchStyle(thumbSizePressed = 26.dp),
            SwitchStyle(strokeWidth = 1.dp),
            SwitchStyle(thumbAlwaysLight = false),
            SwitchStyle(thumbShadow = 3.dp)
        ).forEach { change -> assertNotEquals(style, style.merge(change), "after $change") }
        assertNotEquals<Any>(style, 51.dp)
        assertEquals(
            "SwitchStyle(trackWidth=${51.dp}, trackHeight=${31.dp}, thumbSizeOff=${27.dp}, thumbSizeOn=${27.dp}, " +
                "thumbSizePressed=${27.dp}, strokeWidth=${0.dp}, thumbAlwaysLight=true, thumbShadow=${2.dp})",
            style.toString()
        )
    }

    @Test
    fun a_brand_s_tokens_become_a_style_and_without_any_there_is_none() {
        val brand = ComponentTokenOverrides(
            dimensions = mapOf(
                "switch.trackWidth" to 48.dp,
                "switch.trackHeight" to 28.dp,
                "switch.thumbSizeOff" to 20.dp,
                "switch.thumbSizeOn" to 20.dp,
                "switch.thumbSizePressed" to 22.dp,
                "switch.strokeWidth" to 1.dp,
                "switch.thumbShadow" to 1.dp
            )
        )
        assertEquals(
            SwitchStyle(
                trackWidth = 48.dp,
                trackHeight = 28.dp,
                thumbSizeOff = 20.dp,
                thumbSizeOn = 20.dp,
                thumbSizePressed = 22.dp,
                strokeWidth = 1.dp,
                thumbShadow = 1.dp
            ),
            SwitchStyle.brandOverride(brand)
        )
        // One token is enough: the other fields stay unset, and the preset keeps them.
        val edgeOnly = ComponentTokenOverrides(dimensions = mapOf("switch.strokeWidth" to 2.dp))
        assertEquals(SwitchStyle(strokeWidth = 2.dp), SwitchStyle.brandOverride(edgeOnly))
        assertNull(SwitchStyle.brandOverride(ComponentTokenOverrides(dimensions = mapOf("radio.size" to 24.dp))))
    }

    /** A brand that wants a thinner edge gets it, and a theme can take the edge off again. */
    @Test
    fun a_theme_s_override_goes_over_the_brand_s() {
        val brand = ComponentTokenOverrides(dimensions = mapOf("switch.strokeWidth" to 1.dp))
        val styles = pantrixStyles(SwitchStyle.override(SwitchStyle(thumbShadow = 1.dp, strokeWidth = 0.dp)))
        val preset = SwitchStyle.preset
        assertEquals(preset.merge(SwitchStyle(strokeWidth = 1.dp)), SwitchStyle.resolve(brand))
        assertEquals(
            preset.merge(SwitchStyle(strokeWidth = 0.dp, thumbShadow = 1.dp)),
            SwitchStyle.resolve(brand, styles)
        )
    }
}

/** A switch whose thumb is always white, with a shadow and no edge: every field set, and none of them the preset's. */
private val LIGHT_THUMB = SwitchStyle(
    trackWidth = 51.dp,
    trackHeight = 31.dp,
    thumbSizeOff = 27.dp,
    thumbSizeOn = 27.dp,
    thumbSizePressed = 27.dp,
    strokeWidth = 0.dp,
    thumbAlwaysLight = true,
    thumbShadow = 2.dp
)
