package com.pantrixui.android.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.container.statusbar.PantrixStatusBar
import com.pantrixui.android.components.container.statusbar.StatusBarColors
import com.pantrixui.android.components.container.statusbar.orTheme
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * What a status bar is drawn in, in [TOLD_APART]: a colour left out stays the theme's, the background's fill, the
 * divider's line, the secondary text's words and the primary's selected button, and one that is set changes only
 * itself; a button that cannot be pressed writes its words in the disabled text.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class StatusBarColorsTest {
    @Test
    fun a_colour_that_is_left_out_stays_the_theme_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: StatusBarColors
        lateinit var changed: List<StatusBarColors>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: StatusBarColors? = null
                none = nothing.orTheme()
                changed = CHANGES.map { change -> change(StatusBarColors()).orTheme() }
            }
        }
        val theme = StatusBarColors(
            container = TOLD_APART.background,
            line = TOLD_APART.divider,
            content = TOLD_APART.textSecondary,
            selected = TOLD_APART.primary.color
        )
        assertEquals(theme, none)
        assertEquals(CHANGES.map { change -> change(theme) }, changed)
    }

    @Test
    fun left_to_the_theme_the_bar_is_the_background_the_divider_and_the_secondary_text() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Bar(colors = null) } }
        val bar = drawnAs(TAG)
        assertClose(TOLD_APART.divider, bar[bar.width / 2, 0], "the line over the bar")
        assertClose(TOLD_APART.background, bar[bar.width - 2, bar.height - 2], "the bar's fill")
        assertTrue(bar.shows(TOLD_APART.textSecondary), "its words")
        assertTrue(bar.shows(TOLD_APART.primary.color), "the selected button's words")
        assertTrue(bar.shows(TOLD_APART.textDisabled), "the disabled button's words")
    }

    @Test
    fun given_its_own_colours_the_bar_is_drawn_in_them() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { Bar(colors = OWN) } }
        val bar = drawnAs(TAG)
        assertClose(OWN_TEAL, bar[bar.width / 2, 0], "its own line")
        assertClose(OWN_AMBER, bar[bar.width - 2, bar.height - 2], "its own fill")
        assertTrue(bar.shows(OWN_PURPLE), "its own words")
        assertFalse(bar.shows(TOLD_APART.background), "the theme's fill")
    }

    @Composable
    private fun Bar(colors: StatusBarColors?) {
        PantrixStatusBar(
            start = {
                text(key = "valid", text = "Valid")
                button(key = "size", text = "742 B", onClick = {}, selected = true)
                button(key = "off", text = "Off", onClick = {}, enabled = false)
            },
            colors = colors,
            tagKey = KEY
        )
    }

    private companion object {
        const val KEY = "s"
        const val TAG = "StatusBar_s"

        /** Every colour of the bar, each one no theme has; the selected words in a colour of the theme's own. */
        val OWN = StatusBarColors(container = OWN_AMBER, line = OWN_TEAL, content = OWN_PURPLE)

        /** One colour set at a time, each to a colour of the tests' own. */
        val CHANGES: List<(StatusBarColors) -> StatusBarColors> = listOf(
            { it.copy(container = OWN_AMBER) },
            { it.copy(line = OWN_TEAL) },
            { it.copy(content = OWN_PURPLE) },
            { it.copy(selected = OWN_TEAL) }
        )
    }
}
