package com.pantrixui.android.components

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioButton
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioGroup
import com.pantrixui.android.components.elements.radiobutton.RadioColors
import com.pantrixui.android.components.elements.radiobutton.RadioOption
import com.pantrixui.android.components.elements.radiobutton.orTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A radio button's own colours, on its own and as an option of a group. One that is set is drawn on its ring and on
 * no other, one that is left out stays the theme's role, and a disabled ring and one in error are drawn in the theme's
 * colours whatever they are given.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class RadioColorsTest {
    @Test
    fun a_colour_that_is_left_out_stays_the_theme_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: RadioColors
        lateinit var changed: List<RadioColors>
        setContent {
            TestTheme {
                val nothing: RadioColors? = null
                none = nothing.orTheme()
                changed = CHANGES.map { change -> change(RadioColors()).orTheme() }
            }
        }
        val themes = RadioColors(selected = LIGHT_THEME.primary.color, unselected = LIGHT_THEME.borderStrong)
        assertEquals(themes, none)
        assertEquals(CHANGES.map { change -> change(themes) }, changed)
        assertEquals(CHANGES.size + 1, (changed + themes).toSet().size, "every change shows")
    }

    @Test
    fun the_ring_of_the_chosen_option_and_the_rings_of_the_others_are_each_in_their_own_colour() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixRadioButton(selected = true, onClick = {}, colors = OWN, tagKey = "on")
                PantrixRadioButton(selected = false, onClick = {}, colors = OWN, tagKey = "off")
            }
        }
        val on = drawnAs("RadioButton_on")
        assertTrue(on.shows(OWN.selected), "the ring and the dot of a selected radio button")
        assertFalse(on.shows(OWN.unselected) || on.shows(LIGHT_THEME.primary.color), "another colour on it")
        val off = drawnAs("RadioButton_off")
        assertTrue(off.shows(OWN.unselected), "the ring of a radio button that is not selected")
        assertFalse(off.shows(OWN.selected) || off.shows(LIGHT_THEME.borderStrong), "another colour on it")
    }

    @Test
    fun a_disabled_ring_and_one_in_error_keep_the_theme_s_colours() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixRadioButton(selected = true, onClick = {}, enabled = false, colors = OWN, tagKey = "disabled")
                PantrixRadioButton(selected = true, onClick = {}, error = true, colors = OWN, tagKey = "wrong")
            }
        }
        val disabled = drawnAs("RadioButton_disabled")
        assertTrue(disabled.shows(LIGHT_THEME.disabledContent), "the theme's disabled colour")
        val wrong = drawnAs("RadioButton_wrong")
        assertTrue(wrong.shows(LIGHT_THEME.danger.color), "the danger role's colour")
        listOf(disabled, wrong).forEach { ring -> assertFalse(ring.shows(OWN.selected), "the ring's own colour") }
    }

    @Test
    fun a_group_draws_every_option_in_its_colours_and_so_does_one_bound_to_a_field() = runComposeUiTest {
        setContent {
            ColorPage {
                // Side by side: the page is magnified, and four options under one another would not be in the window.
                PantrixRadioGroup(
                    options = PLANS,
                    selected = "pro",
                    onSelect = {},
                    orientation = ACROSS,
                    colors = OWN,
                    tagKey = "plan"
                )
                val form = rememberFormState()
                val tier = form.field<String?>("tier", initial = "pro")
                PantrixRadioGroup(field = tier, options = PLANS, orientation = ACROSS, colors = OWN)
            }
        }
        listOf("plan", "tier").forEach { group ->
            assertTrue(drawnAs("RadioGroup_$group.RadioButton_pro").shows(OWN.selected), "the chosen one of $group")
            assertTrue(drawnAs("RadioGroup_$group.RadioButton_free").shows(OWN.unselected), "another one of $group")
        }
    }

    /** The colours are a parameter like any other: a ring given others is drawn in them, and then in the theme's. */
    @Test
    fun a_radio_button_given_other_colours_is_drawn_in_them() = runComposeUiTest {
        var colors by mutableStateOf<RadioColors?>(OWN)
        setContent { ColorPage { PantrixRadioButton(selected = true, onClick = {}, colors = colors, tagKey = "on") } }
        assertTrue(drawnAs("RadioButton_on").shows(OWN.selected), "the ring it was given first")
        colors = RadioColors(selected = OWN_PINK)
        waitForIdle()
        val other = drawnAs("RadioButton_on")
        assertTrue(other.shows(OWN_PINK), "the ring it was given after")
        assertFalse(other.shows(OWN.selected), "the ring it was given first")
        colors = null
        waitForIdle()
        assertTrue(drawnAs("RadioButton_on").shows(LIGHT_THEME.primary.color), "the theme's ring")
    }
}

private val OWN = RadioColors(selected = OWN_PURPLE, unselected = OWN_TEAL)

private val CHANGES: List<(RadioColors) -> RadioColors> = listOf(
    { it.copy(selected = OWN_PURPLE) },
    { it.copy(unselected = OWN_TEAL) }
)

private val ACROSS = Orientation.Horizontal

private val PLANS = listOf(RadioOption("free", "Free", tagKey = "free"), RadioOption("pro", "Pro", tagKey = "pro"))
