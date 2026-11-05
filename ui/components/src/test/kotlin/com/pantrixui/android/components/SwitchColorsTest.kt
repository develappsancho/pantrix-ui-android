package com.pantrixui.android.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.android.components.elements.switchbutton.SwitchColors
import com.pantrixui.android.components.elements.switchbutton.orTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A switch's own colours. One that is set is drawn on its part of the switch and on no other, one that is left out
 * stays the theme's role, and a disabled switch is drawn in the theme's disabled colours whatever it is given.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SwitchColorsTest {
    /**
     * In [TOLD_APART], where what reads on the primary role is a colour the inverse text does not have. The light
     * theme gives the two one colour, and a thumb that took the inverse text's would be the same thumb there.
     */
    @Test
    fun a_colour_that_is_left_out_stays_the_theme_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: SwitchColors
        lateinit var changed: List<SwitchColors>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: SwitchColors? = null
                none = nothing.orTheme(thumbAlwaysLight = false)
                changed = CHANGES.map { change -> change(SwitchColors()).orTheme(thumbAlwaysLight = false) }
            }
        }
        val themes = SwitchColors(
            checkedTrack = TOLD_APART.primary.color,
            checkedThumb = TOLD_APART.primary.onColor,
            uncheckedTrack = TOLD_APART.borderStrong.copy(alpha = OFF_TINT),
            uncheckedThumb = TOLD_APART.borderStrong,
            border = TOLD_APART.borderStrong
        )
        assertEquals(themes, none)
        assertEquals(CHANGES.map { change -> change(themes) }, changed)
        assertEquals(CHANGES.size + 1, (changed + themes).toSet().size, "every change shows")
    }

    /** A style that keeps the thumb light keeps it white at both ends: a colour given for it still goes over that. */
    @Test
    fun a_style_that_keeps_the_thumb_light_gives_a_white_thumb_where_none_is_set() = runComposeUiTest {
        lateinit var none: SwitchColors
        lateinit var own: SwitchColors
        setContent {
            TestTheme {
                val nothing: SwitchColors? = null
                none = nothing.orTheme(thumbAlwaysLight = true)
                own = OWN.orTheme(thumbAlwaysLight = true)
            }
        }
        assertEquals(Color.White to Color.White, none.checkedThumb to none.uncheckedThumb)
        assertEquals(OWN, own)
    }

    /**
     * A track that is one of the theme's own colours brings the thumb the theme pairs with it. Where the style keeps
     * the thumb light, it stays white on any track.
     */
    @Test
    fun a_track_that_is_the_theme_s_own_takes_the_thumb_paired_with_it() = runComposeUiTest {
        lateinit var paired: SwitchColors
        lateinit var light: SwitchColors
        val success = LIGHT_THEME.success
        val neutral = LIGHT_THEME.neutral
        val tracks = SwitchColors(checkedTrack = success.container, uncheckedTrack = neutral.color)
        setContent {
            TestTheme {
                paired = tracks.orTheme(thumbAlwaysLight = false)
                light = tracks.orTheme(thumbAlwaysLight = true)
            }
        }
        assertEquals(success.onContainer to neutral.onColor, paired.checkedThumb to paired.uncheckedThumb)
        assertEquals(Color.White to Color.White, light.checkedThumb to light.uncheckedThumb)
    }

    @Test
    fun each_colour_is_drawn_on_its_own_part_of_the_switch() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixSwitchButton(checked = true, onCheckedChange = {}, colors = OWN, tagKey = "on")
                PantrixSwitchButton(checked = false, onCheckedChange = {}, colors = OWN, tagKey = "off")
            }
        }
        val on = drawnAs("SwitchButton_on")
        assertTrue(on.shows(OWN.checkedTrack) && on.shows(OWN.checkedThumb), "the track and the thumb of one on")
        assertFalse(on.shows(OWN.uncheckedTrack) || on.shows(OWN.uncheckedThumb), "the colours of one that is off")
        assertFalse(on.shows(LIGHT_THEME.primary.color), "the theme's track")
        val off = drawnAs("SwitchButton_off")
        assertTrue(off.shows(OWN.uncheckedTrack) && off.shows(OWN.uncheckedThumb), "the track and the thumb of one off")
        assertTrue(off.shows(OWN.border), "the edge of a track that is off")
        assertFalse(off.shows(OWN.checkedTrack) || off.shows(OWN.checkedThumb), "the colours of one that is on")
    }

    @Test
    fun a_disabled_switch_keeps_the_theme_s_colours() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixSwitchButton(checked = true, onCheckedChange = {}, enabled = false, colors = OWN, tagKey = "on")
            }
        }
        val disabled = drawnAs("SwitchButton_on")
        assertTrue(disabled.shows(LIGHT_THEME.disabledContainer), "the theme's disabled track")
        assertFalse(disabled.shows(OWN.checkedTrack) || disabled.shows(OWN.checkedThumb), "the switch's own colours")
    }

    @Test
    fun a_switch_bound_to_a_form_s_field_takes_its_colours_too() = runComposeUiTest {
        setContent {
            ColorPage {
                val form = rememberFormState()
                PantrixSwitchButton(field = form.field("marketing", initial = true), colors = OWN)
            }
        }
        assertTrue(drawnAs("SwitchButton_marketing").shows(OWN.checkedTrack), "the track of the field's switch")
    }

    /** The colours are a parameter like any other: a switch given others is drawn in them, and then in the theme's. */
    @Test
    fun a_switch_given_other_colours_is_drawn_in_them() = runComposeUiTest {
        var colors by mutableStateOf<SwitchColors?>(OWN)
        setContent {
            ColorPage { PantrixSwitchButton(checked = true, onCheckedChange = {}, colors = colors, tagKey = "on") }
        }
        assertTrue(drawnAs("SwitchButton_on").shows(OWN.checkedTrack), "the track it was given first")
        colors = SwitchColors(checkedTrack = OWN_PINK)
        waitForIdle()
        val other = drawnAs("SwitchButton_on")
        assertTrue(other.shows(OWN_PINK), "the track it was given after")
        assertFalse(other.shows(OWN.checkedTrack), "the track it was given first")
        colors = null
        waitForIdle()
        assertTrue(drawnAs("SwitchButton_on").shows(LIGHT_THEME.primary.color), "the theme's track")
    }
}

private val OWN = SwitchColors(
    checkedTrack = OWN_PURPLE,
    checkedThumb = OWN_AMBER,
    uncheckedTrack = OWN_TEAL,
    uncheckedThumb = OWN_ORANGE,
    border = OWN_BROWN
)

private val CHANGES: List<(SwitchColors) -> SwitchColors> = listOf(
    { it.copy(checkedTrack = OWN_PURPLE) },
    { it.copy(checkedThumb = OWN_AMBER) },
    { it.copy(uncheckedTrack = OWN_TEAL) },
    { it.copy(uncheckedThumb = OWN_ORANGE) },
    { it.copy(border = OWN_BROWN) }
)

/** How much of the border colour a track that is off is filled with. */
private const val OFF_TINT = 0.18f
