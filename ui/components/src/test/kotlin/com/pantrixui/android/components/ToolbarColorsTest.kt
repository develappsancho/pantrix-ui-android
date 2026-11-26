package com.pantrixui.android.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.container.toolbar.PantrixToolbar
import com.pantrixui.android.components.container.toolbar.ToolbarColors
import com.pantrixui.android.components.container.toolbar.ToolbarItem
import com.pantrixui.android.components.container.toolbar.orTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * What a toolbar is drawn in, in [TOLD_APART]: its line between two groups is the theme's divider unless given one of
 * its own, and a button that cannot be pressed writes its words in the theme's disabled text, a button that can in
 * its variant's.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ToolbarColorsTest {
    @Test
    fun a_colour_that_is_left_out_stays_the_theme_s() = runComposeUiTest {
        lateinit var none: ToolbarColors
        lateinit var own: ToolbarColors
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: ToolbarColors? = null
                none = nothing.orTheme()
                own = ToolbarColors(divider = OWN_TEAL).orTheme()
            }
        }
        assertEquals(ToolbarColors(divider = TOLD_APART.divider), none)
        assertEquals(ToolbarColors(divider = OWN_TEAL), own)
    }

    @Test
    fun left_to_the_theme_the_line_between_two_groups_is_the_divider() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Bar(colors = null) } }
        assertTrue(drawnAs(TAG).shows(TOLD_APART.divider), "the line in the divider's colour")
    }

    @Test
    fun given_its_own_colour_the_line_is_drawn_in_it() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Bar(colors = ToolbarColors(divider = OWN_TEAL)) } }
        val bar = drawnAs(TAG)
        assertTrue(bar.shows(OWN_TEAL), "its own line")
        assertFalse(bar.shows(TOLD_APART.divider), "the theme's line")
    }

    /** A text button that cannot be pressed writes its words in the disabled text: it has no fill to stand on. */
    @Test
    fun a_button_that_cannot_be_pressed_is_drawn_in_the_disabled_text() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Bar(colors = null, enabled = false) } }
        assertTrue(drawnAs(TAG).shows(TOLD_APART.textDisabled), "the disabled button's words")
    }

    /**
     * The button in effect is drawn in the soft button's pale fill, the primary role's container, whatever its own
     * variant, and its neighbour in none.
     */
    @Test
    fun a_selected_button_stands_on_the_soft_button_s_fill() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Bar(colors = null, selected = true) } }
        assertTrue(drawnAs("$TAG.Action_format").shows(TOLD_APART.primary.container), "the selected button's fill")
        assertFalse(drawnAs("$TAG.Action_minify").shows(TOLD_APART.primary.container), "a fill under its neighbour")
    }

    @Composable
    private fun Bar(
        colors: ToolbarColors?,
        enabled: Boolean = true,
        selected: Boolean = false
    ) {
        PantrixToolbar(
            start = listOf(
                ToolbarItem.Button("format", "Format", onClick = {}, enabled = enabled, selected = selected),
                ToolbarItem.Divider("made"),
                ToolbarItem.Button("minify", "Minify", onClick = {})
            ),
            colors = colors,
            tagKey = KEY
        )
    }

    private companion object {
        const val KEY = "t"
        const val TAG = "Toolbar_t"
    }
}
