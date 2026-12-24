package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.tab.PantrixTabs
import com.pantrixui.android.components.container.tab.TabItem
import com.pantrixui.android.components.elements.badge.BadgeColors
import com.pantrixui.android.components.elements.badge.BadgeTone
import com.pantrixui.android.components.elements.badge.ItemBadge
import com.pantrixui.android.components.elements.badge.PantrixBadge
import com.pantrixui.android.components.elements.badge.orToneOf
import com.pantrixui.android.foundation.token.color.PantrixColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A badge's own colours. One that is set is drawn on its part of the badge and on no other, and one that is left out
 * stays the tone's: the fill, which is the whole of a dot, and the number on it. A badge on a tab takes them too.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class BadgeColorsTest {
    @Test
    fun a_colour_that_is_left_out_stays_the_tone_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: List<BadgeColors>
        lateinit var changed: List<List<BadgeColors>>
        setContent {
            TestTheme {
                val nothing: BadgeColors? = null
                none = BadgeTone.entries.map { tone -> nothing.orToneOf(tone) }
                changed = BadgeTone.entries.map { tone ->
                    CHANGES.map { change -> change(BadgeColors()).orToneOf(tone) }
                }
            }
        }
        val tones = BadgeTone.entries.map { tone ->
            val role = roleOf(tone)
            BadgeColors(container = role.color, content = role.onColor)
        }
        assertEquals(tones, none)
        assertEquals(tones.map { tone -> CHANGES.map { change -> change(tone) } }, changed)
    }

    /**
     * A fill that is one of the theme's own colours brings the colour the theme pairs with it, as a surface's does: a
     * caller that fills with a role's colour and says no more means the role's content with it.
     */
    @Test
    fun a_fill_that_is_the_theme_s_own_takes_the_number_paired_with_it() = runComposeUiTest {
        lateinit var paired: BadgeColors
        setContent {
            TestTheme { paired = BadgeColors(container = LIGHT_THEME.info.container).orToneOf(BadgeTone.Danger) }
        }
        assertEquals(LIGHT_THEME.info.onContainer, paired.content)
    }

    @Test
    fun the_number_is_drawn_in_the_content_s_colour_on_the_fill_and_a_dot_is_all_fill() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixBadge(count = 8, colors = OWN, tagKey = "count")
                PantrixBadge(colors = OWN, contentDescription = "Online", tagKey = "dot")
            }
        }
        val count = drawnAs("Badge_count")
        val dot = drawnAs("Badge_dot")
        // Above the number, in the middle: the fill.
        assertEquals(OWN.container, count[count.width / 2, count.height / FILL_AT], "the fill")
        assertTrue(count.shows(OWN.content), "the number on it")
        assertEquals(OWN.container, dot[dot.width / 2, dot.height / 2], "the dot")
        assertFalse(dot.shows(OWN.content), "a number on a dot")
        val tone = LIGHT_THEME.danger
        listOf(count, dot).forEach { badge ->
            assertFalse(badge.shows(tone.color) || badge.shows(tone.onColor), "a part in the tone's colours")
        }
    }

    @Test
    fun a_badge_with_one_colour_of_its_own_keeps_its_tone_s_other() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixBadge(
                    count = 8,
                    tone = BadgeTone.Primary,
                    colors = BadgeColors(container = OWN_PURPLE),
                    tagKey = "fill"
                )
                PantrixBadge(
                    count = 8,
                    tone = BadgeTone.Primary,
                    colors = BadgeColors(content = OWN_AMBER),
                    tagKey = "number"
                )
            }
        }
        val tone = LIGHT_THEME.primary
        val fill = drawnAs("Badge_fill")
        val number = drawnAs("Badge_number")
        assertEquals(OWN_PURPLE, fill[fill.width / 2, fill.height / FILL_AT], "the badge's own fill")
        assertTrue(fill.shows(tone.onColor), "the tone's number on it")
        assertEquals(tone.color, number[number.width / 2, number.height / FILL_AT], "the tone's fill")
        assertTrue(number.shows(OWN_AMBER), "the badge's own number on it")
    }

    @Test
    fun a_badge_on_a_tab_takes_its_own_colours() = runComposeUiTest {
        val inbox = TabItem("Inbox", badge = ItemBadge(contentDescription = "8 unread", count = 8, colors = OWN))
        val sent = TabItem("Sent", badge = ItemBadge(contentDescription = "1 failed", count = 1))
        setContent {
            ColorPage {
                Box(Modifier.width(ROW)) { PantrixTabs(listOf(inbox), 0, onSelect = {}, tagKey = "own") }
                Box(Modifier.width(ROW)) { PantrixTabs(listOf(sent), 0, onSelect = {}, tagKey = "tone") }
            }
        }
        val tone = LIGHT_THEME.danger
        val own = drawnAs("Tabs_own")
        assertTrue(own.shows(OWN.container) && own.shows(OWN.content), "the badge's own colours")
        assertFalse(own.shows(tone.color), "the tone's fill")
        assertTrue(drawnAs("Tabs_tone").shows(tone.color), "the tone's fill on a badge without colours")
    }
}

private fun roleOf(tone: BadgeTone): PantrixColor = when (tone) {
    BadgeTone.Primary -> LIGHT_THEME.primary
    BadgeTone.Info -> LIGHT_THEME.info
    BadgeTone.Success -> LIGHT_THEME.success
    BadgeTone.Warning -> LIGHT_THEME.warning
    BadgeTone.Danger -> LIGHT_THEME.danger
    BadgeTone.Neutral -> LIGHT_THEME.neutral
}

private val OWN = BadgeColors(container = OWN_PURPLE, content = OWN_AMBER)

private val CHANGES: List<(BadgeColors) -> BadgeColors> = listOf(
    { it.copy(container = OWN_PURPLE) },
    { it.copy(content = OWN_AMBER) }
)

/** The fill is looked at an eighth of the way down the badge: inside its round end, above the number. */
private const val FILL_AT = 8
private val ROW = 160.dp
