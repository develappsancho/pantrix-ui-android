package com.pantrixui.android.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.elements.avatar.AvatarColors
import com.pantrixui.android.components.elements.avatar.AvatarTone
import com.pantrixui.android.components.elements.avatar.PantrixAvatar
import com.pantrixui.android.components.elements.avatar.orToneOf
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.token.color.PantrixColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * An avatar's own colours. One that is set is drawn on its part of the avatar and on no other, and one that is left
 * out stays the tone's: the fill under the initials or the icon, and theirs.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class AvatarColorsTest {
    @Test
    fun a_colour_that_is_left_out_stays_the_tone_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: List<AvatarColors>
        lateinit var changed: List<List<AvatarColors>>
        setContent {
            TestTheme {
                val nothing: AvatarColors? = null
                none = AvatarTone.entries.map { tone -> nothing.orToneOf(tone) }
                changed = AvatarTone.entries.map { tone ->
                    CHANGES.map { change -> change(AvatarColors()).orToneOf(tone) }
                }
            }
        }
        val tones = AvatarTone.entries.map { tone ->
            val role = roleOf(tone)
            AvatarColors(container = role.color, content = role.onColor)
        }
        assertEquals(tones, none)
        assertEquals(tones.map { tone -> CHANGES.map { change -> change(tone) } }, changed)
    }

    /**
     * A fill that is one of the theme's own colours brings the colour the theme pairs with it, as a surface's does: a
     * caller that fills with a role's colour and says no more means the role's content with it.
     */
    @Test
    fun a_fill_that_is_the_theme_s_own_takes_the_content_paired_with_it() = runComposeUiTest {
        lateinit var paired: AvatarColors
        setContent {
            TestTheme { paired = AvatarColors(container = LIGHT_THEME.info.container).orToneOf(AvatarTone.Danger) }
        }
        assertEquals(LIGHT_THEME.info.onContainer, paired.content)
    }

    @Test
    fun the_initials_and_the_icon_are_drawn_in_the_content_s_colour_on_the_fill() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixAvatar(contentDescription = "Ada Lovelace", initials = "AL", colors = OWN, tagKey = "letters")
                PantrixAvatar(contentDescription = "A guest", icon = PantrixIcons.Star, colors = OWN, tagKey = "icon")
            }
        }
        listOf("letters", "icon").forEach { key ->
            val avatar = drawnAs("Avatar_$key")
            // Above the letters and the icon, in the middle: the fill. The corner is outside the circle.
            assertEquals(OWN.container, avatar[avatar.width / 2, avatar.height / FILL_AT], "the fill, $key")
            assertEquals(COLOR_PAGE, avatar[0, 0], "the corner, $key")
            assertTrue(avatar.shows(OWN.content), "what is drawn on the fill, $key")
            val tone = LIGHT_THEME.neutral
            assertFalse(avatar.shows(tone.color) || avatar.shows(tone.onColor), "a part in the tone's colours, $key")
        }
    }

    @Test
    fun an_avatar_with_one_colour_of_its_own_keeps_its_tone_s_other() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixAvatar(
                    contentDescription = "Ada Lovelace",
                    initials = "AL",
                    tone = AvatarTone.Primary,
                    colors = AvatarColors(container = OWN_PURPLE),
                    tagKey = "fill"
                )
                PantrixAvatar(
                    contentDescription = "Grace Hopper",
                    initials = "GH",
                    tone = AvatarTone.Primary,
                    colors = AvatarColors(content = OWN_AMBER),
                    tagKey = "letters"
                )
            }
        }
        val tone = LIGHT_THEME.primary
        val fill = drawnAs("Avatar_fill")
        val letters = drawnAs("Avatar_letters")
        assertEquals(OWN_PURPLE, fill[fill.width / 2, fill.height / FILL_AT], "the avatar's own fill")
        assertTrue(fill.shows(tone.onColor), "the tone's letters on it")
        assertEquals(tone.color, letters[letters.width / 2, letters.height / FILL_AT], "the tone's fill")
        assertTrue(letters.shows(OWN_AMBER), "the avatar's own letters on it")
    }

    /** The colours are a parameter like any other: an avatar given others is drawn in them, and then in its tone's. */
    @Test
    fun an_avatar_given_other_colours_is_drawn_in_them() = runComposeUiTest {
        var colors by mutableStateOf<AvatarColors?>(OWN)
        setContent {
            ColorPage { PantrixAvatar(contentDescription = "Ada", initials = "AL", colors = colors, tagKey = "ada") }
        }
        assertTrue(drawnAs("Avatar_ada").shows(OWN.container), "the fill it was given first")
        colors = AvatarColors(container = OWN_PINK)
        waitForIdle()
        val other = drawnAs("Avatar_ada")
        assertTrue(other.shows(OWN_PINK), "the fill it was given after")
        assertFalse(other.shows(OWN.container), "the fill it was given first")
        colors = null
        waitForIdle()
        assertTrue(drawnAs("Avatar_ada").shows(LIGHT_THEME.neutral.color), "the tone's fill")
    }
}

private fun roleOf(tone: AvatarTone): PantrixColor = when (tone) {
    AvatarTone.Primary -> LIGHT_THEME.primary
    AvatarTone.Info -> LIGHT_THEME.info
    AvatarTone.Success -> LIGHT_THEME.success
    AvatarTone.Warning -> LIGHT_THEME.warning
    AvatarTone.Danger -> LIGHT_THEME.danger
    AvatarTone.Neutral -> LIGHT_THEME.neutral
}

private val OWN = AvatarColors(container = OWN_PURPLE, content = OWN_AMBER)

private val CHANGES: List<(AvatarColors) -> AvatarColors> = listOf(
    { it.copy(container = OWN_PURPLE) },
    { it.copy(content = OWN_AMBER) }
)

/** The fill is looked at an eighth of the way down the avatar: inside the circle, above the letters and the icon. */
private const val FILL_AT = 8
