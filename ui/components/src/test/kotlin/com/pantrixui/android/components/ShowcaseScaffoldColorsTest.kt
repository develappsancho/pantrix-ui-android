package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.container.showcase.PantrixShowcaseScaffold
import com.pantrixui.android.components.container.showcase.ShowcaseScaffoldColors
import com.pantrixui.android.components.container.showcase.ShowcaseScrim
import com.pantrixui.android.components.container.showcase.orTheme
import com.pantrixui.android.foundation.adaptive.PantrixBreakpoints
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The scaffold's colours in [APART]: [TOLD_APART] with the primary colour's `onColor` told from the surface, which the
 * themes give one white, so that the showcase's content and the form's side cannot stand in for each other.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ShowcaseScaffoldColorsTest {
    @Test
    fun a_scaffold_given_no_colours_is_drawn_in_the_theme_s() = runComposeUiTest {
        lateinit var none: ShowcaseScaffoldColors
        lateinit var empty: ShowcaseScaffoldColors
        setContent {
            TestTheme(colors = APART) {
                val nothing: ShowcaseScaffoldColors? = null
                none = nothing.orTheme()
                empty = ShowcaseScaffoldColors().orTheme()
            }
        }
        assertEquals(THEME, none)
        assertEquals(THEME, empty)
        assertEquals(5, setOf(THEME.showcase, THEME.showcaseContent, THEME.form, THEME.backdrop, THEME.scrim).size)
    }

    @Test
    fun a_colour_that_is_set_is_used_and_a_showcase_s_fill_brings_its_pair_where_the_theme_has_one() =
        runComposeUiTest {
            lateinit var painted: List<ShowcaseScaffoldColors>
            setContent { TestTheme(colors = APART) { painted = GIVEN.map { it.orTheme() } } }
            val theme = APART
            val expected = listOf(
                // A fill no role has is given the content of the primary colour, the showcase's own.
                THEME.copy(showcase = OWN_PURPLE),
                THEME.copy(showcase = theme.success.color, showcaseContent = theme.success.onColor),
                THEME.copy(showcase = theme.neutral.container, showcaseContent = theme.neutral.onContainer),
                THEME.copy(showcase = theme.surface, showcaseContent = theme.textPrimary),
                THEME.copy(showcase = OWN_PURPLE, showcaseContent = OWN_AMBER),
                THEME.copy(form = OWN_TEAL),
                THEME.copy(backdrop = OWN_ORANGE),
                THEME.copy(scrim = OWN_BROWN)
            )
            assertEquals(expected, painted)
        }

    @Test
    fun the_showcase_is_its_fill_what_it_holds_is_its_content_colour_and_the_form_is_on_the_surface() =
        runComposeUiTest {
            setContent { Screen() }
            val drawn = drawnAs(SCREEN)
            assertTrue(drawn[drawn.width / 4, drawn.height * 3 / 4].isCloseTo(APART.primary.color), "the showcase")
            assertTrue(drawn[drawn.width * 3 / 4, drawn.height * 3 / 4].isCloseTo(APART.surface), "the form's side")
            val ink = drawnAs(INK)
            assertTrue(ink[ink.width / 2, ink.height / 2].isCloseTo(APART.primary.onColor), "what the showcase holds")
        }

    @Test
    fun a_scrim_shades_the_whole_background_or_deepens_towards_its_foot() = runComposeUiTest {
        var scrim by mutableStateOf(ShowcaseScrim.Full)
        setContent { Screen(scrim = scrim) }
        val shaded = APART.scrim.compositeOver(APART.primary.color)
        val full = drawnAs(SCREEN)
        assertTrue(full[full.width / 4, full.height / 8].isCloseTo(shaded), "the top, shaded")
        assertTrue(full[full.width / 4, full.height - 2].isCloseTo(shaded), "the foot, shaded")
        scrim = ShowcaseScrim.Bottom
        waitForIdle()
        val bottom = drawnAs(SCREEN)
        assertTrue(bottom[bottom.width / 4, bottom.height / 8].isCloseTo(APART.primary.color), "the top, as it is")
        assertTrue(bottom[bottom.width / 4, bottom.height - 2].isCloseTo(shaded), "the foot, shaded")
    }

    /** Where the showcase is not shown, the line between a bar and the form is the theme's divider; beside it, none. */
    @Test
    fun the_line_between_a_bar_and_the_form_is_the_theme_s_divider_and_only_where_the_showcase_is_not_shown() =
        runComposeUiTest {
            var width by mutableStateOf(360.dp)
            setContent {
                TestTheme(colors = APART) {
                    Box(Modifier.requiredSize(width, 400.dp)) {
                        PantrixShowcaseScaffold(
                            showcase = { Box(Modifier.size(1.dp)) },
                            topBar = { Box(Modifier.size(20.dp)) },
                            windowInsets = WindowInsets(0),
                            tagKey = "screen"
                        ) { Box(Modifier.size(1.dp)) }
                    }
                }
            }
            assertTrue(drawnAs(TOP_BAR).shows(APART.divider), "a line under the bar of a narrow room")
            width = 900.dp
            waitForIdle()
            assertTrue(!drawnAs(TOP_BAR).shows(APART.divider), "none beside the showcase")
        }

    @Test
    fun a_card_stands_on_the_backdrop() = runComposeUiTest {
        setContent {
            TestTheme(colors = APART) {
                // A room the window's own bounds class as Large, small enough to be drawn whole.
                PantrixWindowFrame(LARGE_ROOM, Modifier.requiredSize(ROOM).testTag(SCREEN)) {
                    PantrixShowcaseScaffold(
                        showcase = { Box(Modifier.size(1.dp)) },
                        windowInsets = WindowInsets(0)
                    ) { Box(Modifier.size(1.dp)) }
                }
            }
        }
        val drawn = drawnAs(SCREEN)
        assertTrue(drawn[2, 2].isCloseTo(APART.background), "the backdrop, at the corner")
        assertTrue(drawn[drawn.width / 4, drawn.height / 2].isCloseTo(APART.primary.color), "the showcase, in the card")
    }
}

/** A screen as wide as Expanded: the showcase on its left half, holding a square in its content colour. */
@Composable
private fun Screen(scrim: ShowcaseScrim = ShowcaseScrim.None) {
    TestTheme(colors = APART) {
        Box(Modifier.requiredSize(900.dp, 400.dp).testTag(SCREEN)) {
            PantrixShowcaseScaffold(
                showcase = { Box(Modifier.size(20.dp).background(LocalPantrixContentColor.current).testTag(INK)) },
                showcaseBackground = { Box(Modifier.fillMaxSize()) },
                scrim = scrim,
                windowInsets = WindowInsets(0)
            ) { Box(Modifier.size(1.dp)) }
        }
    }
}

/** [TOLD_APART], its primary colour's `onColor` told from the surface. */
private val APART = TOLD_APART.copy(primary = TOLD_APART.primary.copy(onColor = Color(0xFFF0F4C3)))

private val THEME = ShowcaseScaffoldColors(
    showcase = APART.primary.color,
    showcaseContent = APART.primary.onColor,
    form = APART.surface,
    backdrop = APART.background,
    scrim = APART.scrim
)

private val GIVEN = listOf(
    ShowcaseScaffoldColors(showcase = OWN_PURPLE),
    ShowcaseScaffoldColors(showcase = APART.success.color),
    ShowcaseScaffoldColors(showcase = APART.neutral.container),
    ShowcaseScaffoldColors(showcase = APART.surface),
    ShowcaseScaffoldColors(showcase = OWN_PURPLE, showcaseContent = OWN_AMBER),
    ShowcaseScaffoldColors(form = OWN_TEAL),
    ShowcaseScaffoldColors(backdrop = OWN_ORANGE),
    ShowcaseScaffoldColors(scrim = OWN_BROWN)
)

private const val SCREEN = "screen"
private const val TOP_BAR = "ShowcaseScaffold_screen.Bar_top"
private const val INK = "ink"

private val ROOM = DpSize(600.dp, 400.dp)

/** A window as large as [ROOM] whose bounds make it Large: a card is drawn in it. */
private val LARGE_ROOM = PantrixWindow(
    size = ROOM,
    breakpoints = PantrixBreakpoints(medium = 200.dp, expanded = 300.dp, large = 400.dp, extraLarge = 800.dp)
)
