package com.pantrixui.android.components

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.container.emptystate.EmptyStateColors
import com.pantrixui.android.components.container.emptystate.PantrixEmptyState
import com.pantrixui.android.components.container.emptystate.orTheme
import com.pantrixui.android.foundation.icons.PantrixIcons
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * An empty state's colours, in the theme whose roles are all told apart: the icon in the neutral role's pair on its
 * fill, the title in the text's colour and the description in the secondary text's, and a colour that is given used
 * while the rest stay the theme's.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class EmptyStateColorsTest {
    @Test
    fun an_empty_state_given_no_colours_is_drawn_in_the_theme_s() = runComposeUiTest {
        lateinit var theme: EmptyStateColors
        setContent { TestTheme(colors = TOLD_APART) { theme = null.orTheme() } }
        val neutral = TOLD_APART.neutral
        assertEquals(
            EmptyStateColors(
                icon = neutral.onContainer,
                iconContainer = neutral.container,
                title = TOLD_APART.textPrimary,
                description = TOLD_APART.textSecondary
            ),
            theme
        )
    }

    @Test
    fun a_colour_that_is_set_is_used_and_the_rest_stay_the_theme_s() = runComposeUiTest {
        lateinit var theme: EmptyStateColors
        lateinit var changed: List<EmptyStateColors>
        setContent {
            TestTheme(colors = TOLD_APART) {
                theme = null.orTheme()
                changed = CHANGES.map { change -> change(EmptyStateColors()).orTheme() }
            }
        }
        assertEquals(CHANGES.map { change -> change(theme) }, changed)
        assertEquals(CHANGES.size + 1, (changed + theme).toSet().size, "every change shows")
    }

    /** Each colour is drawn on its own part: the circle, the icon on it, the title and the description. */
    @Test
    fun each_colour_is_drawn_on_its_own_part() = runComposeUiTest {
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixEmptyState(
                    title = "Nothing opened yet",
                    description = "Paste a document.",
                    icon = PantrixIcons.Folder,
                    tagKey = "recent"
                )
            }
        }
        val drawn = drawnAs("EmptyState_recent")
        val neutral = TOLD_APART.neutral
        assertTrue(drawn.shows(neutral.container), "the circle")
        assertTrue(drawn.shows(neutral.onContainer), "the icon")
        assertTrue(drawn.shows(TOLD_APART.textPrimary), "the title")
        assertTrue(drawn.shows(TOLD_APART.textSecondary), "the description")
    }

    /** An empty state with no icon draws no circle. */
    @Test
    fun without_an_icon_there_is_no_circle() = runComposeUiTest {
        setContent { ColorPage(colors = TOLD_APART) { PantrixEmptyState(title = "No messages", tagKey = "bare") } }
        val drawn = drawnAs("EmptyState_bare")
        assertFalse(drawn.shows(TOLD_APART.neutral.container), "a circle")
        assertTrue(drawn.shows(TOLD_APART.textPrimary), "the title")
    }

    private companion object {
        val CHANGES: List<(EmptyStateColors) -> EmptyStateColors> = listOf(
            { it.copy(icon = OWN_AMBER) },
            { it.copy(iconContainer = OWN_PURPLE) },
            { it.copy(title = OWN_TEAL) },
            { it.copy(description = OWN_ORANGE) }
        )
    }
}
