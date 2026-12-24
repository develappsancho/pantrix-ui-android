package com.pantrixui.android.foundation.token.color

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * [contentColorFor] finds what to draw on a fill by the fill's colour, and a theme may use one colour for two things:
 * the dark theme fills a disabled control with the colour of its neutral container. Whatever a fill shares its colour
 * with, what is drawn on a role's fill is the role's own content colour, which is readable there.
 *
 * The theme's own grounds have no one content colour: a text on them is `textPrimary` and an icon `onSurface`.
 */
class ContentColorForTest {
    private val schemes = mapOf("Light" to PantrixColors.Light, "Dark" to PantrixColors.Dark)

    /** Each component draws on them in its own default, so a container filled with one gives its content none. */
    @Test
    fun the_background_and_the_surface_have_no_one_content_colour() {
        schemes.forEach { (mode, colors) ->
            assertEquals(Color.Unspecified, colors.contentColorFor(colors.background), "$mode background")
            assertEquals(Color.Unspecified, colors.contentColorFor(colors.surface), "$mode surface")
        }
    }

    /**
     * A set may give a role one of its grounds' colours, as a brand whose neutral container is its surface does. The
     * ground wins: what is drawn there is drawn as on any surface.
     */
    @Test
    fun a_ground_that_shares_its_colour_with_a_role_is_still_a_ground() {
        val light = PantrixColors.Light
        val colors = light.copy(neutral = light.neutral.copy(container = light.surface))
        assertEquals(Color.Unspecified, colors.contentColorFor(colors.surface))
    }

    @Test
    fun a_role_s_fill_and_its_container_get_the_role_s_content_colour() {
        schemes.forEach { (mode, colors) ->
            colors.roles().forEachIndexed { index, role ->
                assertEquals(role.onColor, colors.contentColorFor(role.color), "$mode, role $index: its colour")
                assertEquals(
                    role.onContainer,
                    colors.contentColorFor(role.container),
                    "$mode, role $index: its container"
                )
            }
        }
    }

    /**
     * The built-in sets give the disabled content the colour of a disabled text and of an edge under a pointer, and
     * the disabled fill a divider's. In a set that gives each its own, the disabled fill still gets the disabled
     * content, and a divider's colour, which fills nothing, gets none.
     */
    @Test
    fun the_disabled_container_gets_the_disabled_content_colour() {
        val colors = PantrixColors.Light.copy(
            disabledContent = Color(0xFF7E57C2),
            textDisabled = Color(0xFF00838F),
            divider = Color(0xFFFFAB91)
        )
        assertEquals(colors.disabledContent, colors.contentColorFor(colors.disabledContainer))
        assertEquals(Color.Unspecified, colors.contentColorFor(colors.divider))
    }

    /**
     * Content too faint to read on a fill that is not disabled is the worse of the two mistakes, so a role's
     * container is never taken for the disabled one. A component that is disabled asks for `disabledContent` itself.
     */
    @Test
    fun a_fill_a_role_shares_with_the_disabled_container_reads_as_the_role_s() {
        val light = PantrixColors.Light
        val colors = light.copy(disabledContainer = light.neutral.container)
        assertEquals(colors.neutral.onContainer, colors.contentColorFor(colors.neutral.container))
    }

    /** A tooltip's ground, the set's own ink turned into a fill, is written on in the inverse ink. */
    @Test
    fun the_surface_s_ink_as_a_fill_takes_the_inverse_ink() {
        schemes.forEach { (mode, colors) ->
            assertEquals(colors.textInverse, colors.contentColorFor(colors.onSurface), mode)
        }
    }

    @Test
    fun a_colour_the_theme_fills_nothing_with_gets_none() {
        schemes.forEach { (mode, colors) ->
            assertEquals(Color.Unspecified, colors.contentColorFor(Color.Magenta), mode)
        }
    }
}
