package com.pantrixui.android.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.elements.checkbox.CheckboxColors
import com.pantrixui.android.components.elements.checkbox.PantrixCheckbox
import com.pantrixui.android.components.elements.checkbox.PantrixTriStateCheckbox
import com.pantrixui.android.components.elements.checkbox.orTheme
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A checkbox's own colours. One that is set is drawn on its part of the box and on no other, one that is left out
 * stays the theme's role, and a disabled box and one in error are drawn in the theme's colours whatever they are
 * given.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class CheckboxColorsTest {
    /**
     * In [TOLD_APART], where what reads on the primary role is a colour the inverse text does not have. The light
     * theme gives the two one colour, and a mark that took the inverse text's would be the same mark there.
     */
    @Test
    fun a_colour_that_is_left_out_stays_the_theme_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: CheckboxColors
        lateinit var changed: List<CheckboxColors>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: CheckboxColors? = null
                none = nothing.orTheme()
                changed = CHANGES.map { change -> change(CheckboxColors()).orTheme() }
            }
        }
        val themes = CheckboxColors(
            checked = TOLD_APART.primary.color,
            checkmark = TOLD_APART.primary.onColor,
            border = TOLD_APART.borderStrong
        )
        assertEquals(themes, none)
        assertEquals(CHANGES.map { change -> change(themes) }, changed)
        assertEquals(CHANGES.size + 1, (changed + themes).toSet().size, "every change shows")
    }

    /**
     * A fill that is one of the theme's own colours brings the colour the theme pairs with it, as a surface's does: a
     * caller that fills with a role's colour and says no more means the role's content with it.
     */
    @Test
    fun a_fill_that_is_the_theme_s_own_takes_the_mark_paired_with_it() = runComposeUiTest {
        lateinit var paired: CheckboxColors
        setContent { TestTheme { paired = CheckboxColors(checked = LIGHT_THEME.success.container).orTheme() } }
        assertEquals(LIGHT_THEME.success.onContainer, paired.checkmark)
    }

    @Test
    fun each_colour_is_drawn_on_its_own_part_of_the_box() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixCheckbox(checked = true, onCheckedChange = {}, colors = OWN, tagKey = "on")
                PantrixCheckbox(checked = false, onCheckedChange = {}, colors = OWN, tagKey = "off")
                PantrixTriStateCheckbox(ToggleableState.Indeterminate, onClick = {}, colors = OWN, tagKey = "some")
            }
        }
        listOf("on", "some").forEach { key ->
            val box = drawnAs("Checkbox_$key")
            val fill = assertNotNull(box.boundsOf(OWN.checked), "the fill of the box $key")
            assertNotNull(box.boundsOf(OWN.checkmark, within = fill), "the mark on the box $key")
            assertFalse(box.shows(LIGHT_THEME.primary.color), "the theme's fill on the box $key")
        }
        val off = drawnAs("Checkbox_off")
        assertTrue(off.shows(OWN.border), "the edge of a box that is not checked")
        assertFalse(off.shows(OWN.checked) || off.shows(LIGHT_THEME.borderStrong), "a fill, or the theme's edge")
    }

    /** A disabled box looks the same across a product, and so does one that says its value is wrong. */
    @Test
    fun a_disabled_box_and_one_in_error_keep_the_theme_s_colours() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixCheckbox(checked = true, onCheckedChange = {}, enabled = false, colors = OWN, tagKey = "off")
                PantrixCheckbox(checked = true, onCheckedChange = {}, error = true, colors = OWN, tagKey = "wrong")
            }
        }
        val disabled = drawnAs("Checkbox_off")
        assertTrue(disabled.shows(LIGHT_THEME.disabledContainer), "the theme's disabled fill")
        val wrong = drawnAs("Checkbox_wrong")
        assertTrue(wrong.shows(LIGHT_THEME.danger.color), "the danger role's fill")
        listOf(disabled, wrong).forEach { box ->
            assertFalse(box.shows(OWN.checked) || box.shows(OWN.checkmark), "the checkbox's own colours")
        }
    }

    @Test
    fun a_checkbox_bound_to_a_form_s_field_takes_its_colours_too() = runComposeUiTest {
        setContent {
            ColorPage {
                val form = rememberFormState()
                PantrixCheckbox(field = form.field("terms", initial = true), colors = OWN)
            }
        }
        assertTrue(drawnAs("Checkbox_terms").shows(OWN.checked), "the fill of the field's box")
    }

    /** The colours are a parameter like any other: a box given others is drawn in them, and then in the theme's. */
    @Test
    fun a_checkbox_given_other_colours_is_drawn_in_them() = runComposeUiTest {
        var colors by mutableStateOf<CheckboxColors?>(OWN)
        setContent {
            ColorPage { PantrixCheckbox(checked = true, onCheckedChange = {}, colors = colors, tagKey = "on") }
        }
        assertTrue(drawnAs("Checkbox_on").shows(OWN.checked), "the fill it was given first")
        colors = CheckboxColors(checked = OWN_PINK)
        waitForIdle()
        val other = drawnAs("Checkbox_on")
        assertTrue(other.shows(OWN_PINK), "the fill it was given after")
        assertFalse(other.shows(OWN.checked), "the fill it was given first")
        colors = null
        waitForIdle()
        assertTrue(drawnAs("Checkbox_on").shows(LIGHT_THEME.primary.color), "the theme's fill")
    }
}

private val OWN = CheckboxColors(checked = OWN_PURPLE, checkmark = OWN_AMBER, border = OWN_TEAL)

private val CHANGES: List<(CheckboxColors) -> CheckboxColors> = listOf(
    { it.copy(checked = OWN_PURPLE) },
    { it.copy(checkmark = OWN_AMBER) },
    { it.copy(border = OWN_TEAL) }
)
