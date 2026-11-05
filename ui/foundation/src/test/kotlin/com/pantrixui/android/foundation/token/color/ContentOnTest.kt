package com.pantrixui.android.foundation.token.color

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * [contentOn] is what a component draws on a fill it was given, where it was given nothing for that: the colour the
 * theme pairs with the fill where the fill is a role's, the primary text colour where it is one of the theme's own
 * grounds, and what the component draws otherwise where it is neither.
 */
class ContentOnTest {
    private val schemes = mapOf("Light" to PantrixColors.Light, "Dark" to PantrixColors.Dark)

    @Test
    fun a_fill_that_is_a_role_s_takes_the_colour_paired_with_it() {
        schemes.forEach { (mode, colors) ->
            val pairs = listOf(
                colors.primary.color to colors.primary.onColor,
                colors.success.container to colors.success.onContainer
            )
            pairs.forEach { (fill, content) -> assertEquals(content, colors.on(fill), "$mode, on $fill") }
        }
    }

    /**
     * What a component draws on its fill is its label, and on the theme's background or its surface a label is
     * written as any text is there. The built-in sets give `onSurface` the primary text's colour, so the two are told
     * apart here.
     */
    @Test
    fun a_fill_that_is_one_of_the_theme_s_grounds_is_written_on_in_the_primary_text_colour() {
        val colors = PantrixColors.Light.copy(onSurface = Color(0xFFEC407A), textPrimary = Color(0xFF33691E))
        assertEquals(colors.textPrimary, colors.on(colors.background), "on the background")
        assertEquals(colors.textPrimary, colors.on(colors.surface), "on the surface")
    }

    @Test
    fun a_fill_no_role_has_and_no_fill_at_all_leave_what_the_component_draws_otherwise() {
        schemes.forEach { (mode, colors) ->
            assertEquals(OTHERWISE, colors.on(OF_NO_ROLE), "$mode, a fill no role has")
            assertEquals(OTHERWISE, colors.on(Color.Unspecified), "$mode, no fill")
        }
    }

    /** A segment button's label on its pill is not the pill's pair: the pill it has anyway, given again, keeps it. */
    @Test
    fun the_fill_a_component_has_anyway_given_again_changes_nothing() {
        schemes.forEach { (mode, colors) ->
            assertEquals(OTHERWISE, colors.on(colors.surface, usual = colors.surface), mode)
            // The same fill, on a component whose usual fill is another, is a fill it was given.
            assertEquals(colors.textPrimary, colors.on(colors.surface, usual = USUAL), mode)
        }
    }

    /** The dark theme fills a disabled control with the colour of its neutral container: the role's pair wins. */
    @Test
    fun a_colour_the_theme_uses_twice_takes_its_role_s_pair() {
        val colors = PantrixColors.Dark
        assertEquals(colors.neutral.container, colors.disabledContainer, "the dark theme uses the colour twice")
        assertEquals(colors.neutral.onContainer, colors.on(colors.neutral.container))
    }

    /** What is drawn on [given] by a component whose own fill is [usual] and whose own content is [OTHERWISE]. */
    private fun PantrixColors.on(
        given: Color,
        usual: Color = USUAL
    ): Color = contentOn(given = given, usual = usual, otherwise = OTHERWISE)
}

/** Colours no theme has: a fill a component has without being given one, a fill of a caller's own, and a content. */
private val USUAL = Color(0xFF5D4037)
private val OF_NO_ROLE = Color(0xFF6A1B9A)
private val OTHERWISE = Color(0xFFC2185B)
