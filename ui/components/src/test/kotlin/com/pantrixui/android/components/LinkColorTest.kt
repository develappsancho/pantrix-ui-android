package com.pantrixui.android.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.style.TextDecoration
import com.pantrixui.android.components.elements.link.PantrixLink
import com.pantrixui.android.components.elements.text.pantrixTextLinkStyles
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A link's own colour. Set, it is the colour of the link's text and underline and of the tint under a pointer and a
 * press; left out, the link stays the theme's primary colour; and a link that cannot be followed is drawn in the
 * theme's disabled colour whatever it is given.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class LinkColorTest {
    @Test
    fun a_link_s_styles_take_its_own_colour_and_the_theme_s_where_it_has_none() = runComposeUiTest {
        lateinit var themes: TextLinkStyles
        lateinit var own: TextLinkStyles
        setContent {
            TestTheme {
                themes = pantrixTextLinkStyles()
                own = pantrixTextLinkStyles(OWN_PURPLE)
            }
        }
        assertEquals(LIGHT_THEME.primary.color, themes.style?.color)
        assertEquals(OWN_PURPLE, own.style?.color)
        assertEquals(TextDecoration.Underline, own.style?.textDecoration)
        // The tint under a pointer and a press is the link's own colour, as faint as the theme's is.
        val hovered = themes.hoveredStyle!!.background
        val pressed = themes.pressedStyle!!.background
        assertEquals(LIGHT_THEME.primary.color, hovered.copy(alpha = 1f))
        assertEquals(LIGHT_THEME.primary.color, pressed.copy(alpha = 1f))
        assertEquals(OWN_PURPLE.copy(alpha = hovered.alpha), own.hoveredStyle?.background)
        assertEquals(OWN_PURPLE.copy(alpha = pressed.alpha), own.pressedStyle?.background)
        // The focus is the theme's on every link: it is the same mark on every control.
        assertEquals(themes.focusedStyle, own.focusedStyle)
    }

    @Test
    fun a_link_that_runs_an_action_and_one_that_opens_a_page_are_both_underlined_in_their_colour() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixLink(text = "Terms", onClick = {}, color = OWN_PURPLE, tagKey = "terms")
                PantrixLink(text = "Privacy", url = "https://example.com/privacy", color = OWN_TEAL, tagKey = "privacy")
                PantrixLink(text = "Help", onClick = {}, tagKey = "help")
            }
        }
        assertEquals(listOf(OWN_PURPLE), underlinesOf("Terms"))
        assertEquals(listOf(OWN_TEAL), underlinesOf("Privacy"))
        assertEquals(listOf(LIGHT_THEME.primary.color), underlinesOf("Help"))
        val terms = drawnAs("Link_terms")
        assertTrue(terms.shows(OWN_PURPLE), "the link in its own colour")
        assertFalse(terms.shows(LIGHT_THEME.primary.color), "the link in the theme's colour")
        assertTrue(drawnAs("Link_privacy").shows(OWN_TEAL), "the link to a page in its own colour")
    }

    @Test
    fun a_link_given_another_colour_is_drawn_in_it() = runComposeUiTest {
        var color by mutableStateOf(OWN_PURPLE)
        setContent { ColorPage { PantrixLink(text = "Terms", onClick = {}, color = color, tagKey = "terms") } }
        assertEquals(listOf(OWN_PURPLE), underlinesOf("Terms"))
        color = OWN_TEAL
        waitForIdle()
        assertEquals(listOf(OWN_TEAL), underlinesOf("Terms"))
        color = Color.Unspecified
        waitForIdle()
        assertEquals(listOf(LIGHT_THEME.primary.color), underlinesOf("Terms"))
    }

    @Test
    fun a_link_that_cannot_be_followed_keeps_the_theme_s_disabled_colour() = runComposeUiTest {
        setContent {
            ColorPage { PantrixLink(text = "Soon", onClick = {}, color = OWN_PURPLE, enabled = false, tagKey = "soon") }
        }
        val style = onNodeWithText("Soon").textLayout().layoutInput.style
        assertEquals(LIGHT_THEME.textDisabled, style.color)
        assertEquals(TextDecoration.Underline, style.textDecoration)
        assertFalse(drawnAs("Link_soon").shows(OWN_PURPLE), "a disabled link in its own colour")
    }

    /** The colours the text [text] is underlined in: a link's is one. */
    private fun ComposeUiTest.underlinesOf(text: String): List<Color> = onNodeWithText(text)
        .textLayout()
        .layoutInput
        .text
        .spanStyles
        .filter { it.item.textDecoration == TextDecoration.Underline }
        .map { it.item.color }
}
