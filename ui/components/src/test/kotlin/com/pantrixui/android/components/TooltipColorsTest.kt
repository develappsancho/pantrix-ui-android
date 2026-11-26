package com.pantrixui.android.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.overlay.popover.PopoverSide
import com.pantrixui.android.components.overlay.tooltip.PantrixTooltip
import com.pantrixui.android.components.overlay.tooltip.TooltipColors
import com.pantrixui.android.components.overlay.tooltip.TooltipStyle
import com.pantrixui.android.components.overlay.tooltip.orTheme
import com.pantrixui.android.components.overlay.tooltip.rememberPantrixTooltipState
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.PantrixColors
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A tooltip's own colours. One that is set is what that part is drawn in, and one that is left out stays the theme's:
 * the tone opposite the theme's grounds for the fill, and the inverse text on it.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TooltipColorsTest {
    @Test
    fun a_colour_that_is_left_out_stays_the_theme_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: TooltipColors
        lateinit var changed: List<TooltipColors>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: TooltipColors? = null
                none = nothing.orTheme()
                changed = CHANGES.map { change -> change(TooltipColors()).orTheme() }
            }
        }
        val theme = TooltipColors(
            // What is drawn on the theme's grounds that is no text, and not the text's own colour.
            container = TOLD_APART.onSurface,
            content = TOLD_APART.textInverse
        )
        assertEquals(theme, none)
        assertEquals(CHANGES.map { change -> change(theme) }, changed)
    }

    /**
     * A fill that is one of the theme's role colours brings the colour the theme pairs with it for the text: the
     * inverse text would not always read there.
     */
    @Test
    fun a_fill_that_is_a_role_s_takes_the_text_paired_with_it() = runComposeUiTest {
        lateinit var onRole: TooltipColors
        lateinit var onRoleWithItsOwnText: TooltipColors
        setContent {
            TestTheme {
                onRole = TooltipColors(container = LIGHT_THEME.warning.container).orTheme()
                onRoleWithItsOwnText =
                    TooltipColors(container = LIGHT_THEME.warning.container, content = OWN_AMBER).orTheme()
            }
        }
        assertEquals(LIGHT_THEME.warning.onContainer, onRole.content)
        assertEquals(OWN_AMBER, onRoleWithItsOwnText.content)
    }

    /** On one of the theme's own grounds a text is the theme's text, and on a fill no role has it is the inverse. */
    @Test
    fun a_fill_that_is_a_ground_takes_the_theme_s_text_and_one_no_role_has_the_inverse() = runComposeUiTest {
        lateinit var onSurface: TooltipColors
        lateinit var onItsOwn: TooltipColors
        setContent {
            TestTheme(colors = TOLD_APART) {
                onSurface = TooltipColors(container = TOLD_APART.surface).orTheme()
                onItsOwn = TooltipColors(container = OWN_PURPLE).orTheme()
            }
        }
        assertEquals(TOLD_APART.textPrimary, onSurface.content)
        assertEquals(TOLD_APART.textInverse, onItsOwn.content)
    }

    @Test
    fun every_part_of_a_tooltip_is_drawn_in_its_own_colours() = runComposeUiTest {
        setContent { ColorPage { ColouredTooltip(OWN) } }
        assertEquals(OWN_AMBER, inkOf(NAME))
        val drawn = drawnAs(TOOLTIP)
        assertClose(OWN_PURPLE, drawn[drawn.width / 2, 1], "the fill at its top edge")
        assertClose(OWN_PURPLE, drawn[1, drawn.height / 2], "the fill at its start edge")
        assertFalse(drawn.shows(LIGHT_THEME.onSurface), "the theme's own fill is somewhere")
    }

    /** Left to the theme, the label is the tone opposite the page's, with the inverse text on it. */
    @Test
    fun left_to_the_theme_it_is_the_opposite_tone_with_the_inverse_text_on_it() = runComposeUiTest {
        setContent { ColorPage { ColouredTooltip(colors = null) } }
        assertEquals(LIGHT_THEME.textInverse, inkOf(NAME))
        val drawn = drawnAs(TOOLTIP)
        assertClose(LIGHT_THEME.onSurface, drawn[drawn.width / 2, 1], "the fill at its top edge")
        assertTrue(drawn.shows(LIGHT_THEME.onSurface))
    }

    /** In the dark theme the opposite tone is a light one: the label is light there, with dark text. */
    @Test
    fun in_the_dark_theme_it_is_light() = runComposeUiTest {
        lateinit var dark: TooltipColors
        setContent {
            TestTheme(dark = true) {
                val nothing: TooltipColors? = null
                dark = nothing.orTheme()
            }
        }
        assertEquals(PantrixColors.Dark.onSurface, dark.container)
        assertEquals(PantrixColors.Dark.textInverse, dark.content)
        assertTrue(dark.container.luminance() > dark.content.luminance(), "the dark theme's label is not the lighter")
    }
}

/** A tooltip that is up, below its control and with no shadow, in [colors]. */
@Composable
private fun ColouredTooltip(colors: TooltipColors?) {
    Box(Modifier.padding(start = 40.dp)) {
        PantrixTooltip(
            text = NAME,
            side = PopoverSide.Bottom,
            state = rememberPantrixTooltipState(initiallyVisible = true),
            style = TooltipStyle(elevation = 0.dp),
            colors = colors,
            tagKey = "refresh"
        ) {
            Box(Modifier.size(width = 40.dp, height = 24.dp).testTag("control"))
        }
    }
}

/** Every colour a tooltip takes, each one no theme has. */
private val OWN = TooltipColors(
    container = OWN_PURPLE,
    content = OWN_AMBER
)

/** One colour set at a time, each to a colour of the tests' own. */
private val CHANGES: List<(TooltipColors) -> TooltipColors> = listOf(
    { it.copy(container = OWN_PURPLE) },
    { it.copy(content = OWN_AMBER) }
)

private const val NAME = "Refresh"
private const val TOOLTIP = "Tooltip_refresh"
