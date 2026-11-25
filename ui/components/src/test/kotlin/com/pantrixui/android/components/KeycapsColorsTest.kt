package com.pantrixui.android.components

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.elements.keycaps.KeycapsColors
import com.pantrixui.android.components.elements.keycaps.PantrixKeycaps
import com.pantrixui.android.components.elements.keycaps.orTheme
import com.pantrixui.android.foundation.keyboard.PantrixShortcut
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * What keycaps are drawn in, in [TOLD_APART]: a colour that is left out stays the theme's, the background's fill, the
 * border's edge and the secondary text's key, and one that is set changes only itself.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class KeycapsColorsTest {
    @Test
    fun a_colour_that_is_left_out_stays_the_theme_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: KeycapsColors
        lateinit var changed: List<KeycapsColors>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: KeycapsColors? = null
                none = nothing.orTheme()
                changed = CHANGES.map { change -> change(KeycapsColors()).orTheme() }
            }
        }
        val theme = KeycapsColors(
            container = TOLD_APART.background,
            border = TOLD_APART.border,
            content = TOLD_APART.textSecondary
        )
        assertEquals(theme, none)
        assertEquals(CHANGES.map { change -> change(theme) }, changed)
    }

    /** Left to the theme, a cap is filled in the background, edged in the border, and its key in the secondary text. */
    @Test
    fun left_to_the_theme_a_cap_is_drawn_in_the_background_the_border_and_the_secondary_text() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) { PantrixKeycaps(shortcut = SHORTCUT, tagKey = KEY) }
        }
        val caps = drawnAs(TAG)
        val middle = caps.height / 2
        assertClose(TOLD_APART.border, caps[1, middle], "the first cap's edge")
        // In the room before the key, clear of the rounded corners.
        assertClose(TOLD_APART.background, caps[2 * PIXELS, middle], "the first cap's fill")
        assertTrue(caps.shows(TOLD_APART.textSecondary), "the keys in the secondary text")
    }

    /** Given colours of its own, a cap is drawn in them and in none of the theme's. */
    @Test
    fun given_its_own_colours_a_cap_is_drawn_in_them() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) { PantrixKeycaps(shortcut = SHORTCUT, colors = OWN, tagKey = KEY) }
        }
        val caps = drawnAs(TAG)
        assertClose(OWN_TEAL, caps[1, caps.height / 2], "its own edge")
        assertClose(OWN_AMBER, caps[2 * PIXELS, caps.height / 2], "its own fill")
        assertTrue(caps.shows(OWN_PURPLE), "its own keys")
        assertTrue(!caps.shows(TOLD_APART.background), "the theme's fill")
    }

    private companion object {
        const val KEY = "k"
        const val TAG = "Keycaps_k"

        /** The page has four pixels to a dp. */
        const val PIXELS = 4

        /** A shortcut of two keys: Ctrl and K. */
        val SHORTCUT = PantrixShortcut(Key.K, ctrl = true)

        /** Every colour of the caps, each one no theme has. */
        val OWN = KeycapsColors(container = OWN_AMBER, border = OWN_TEAL, content = OWN_PURPLE)

        /** One colour set at a time, each to a colour of the tests' own. */
        val CHANGES: List<(KeycapsColors) -> KeycapsColors> = listOf(
            { it.copy(container = OWN_AMBER) },
            { it.copy(border = OWN_TEAL) },
            { it.copy(content = OWN_PURPLE) }
        )
    }
}
