package com.pantrixui.android.foundation.token.color

import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The default colours are readable, by WCAG 2.2, in light and dark alike: text and icons at 4.5:1 against what they sit
 * on (1.4.3), and the mark of a control and the focus ring at 3:1 against it (1.4.11).
 *
 * The edge of a box that holds a label or a text, a field's or a chip's, is soft by design and held to no ratio: what
 * it is held to is its place among the lines.
 *
 * Each pair is named, so a failure says which colour to move and by how much.
 */
class PantrixColorsContrastTest {
    private val schemes = mapOf("Light" to PantrixColors.Light, "Dark" to PantrixColors.Dark)

    @Test
    fun every_role_s_content_is_readable_on_its_fill_and_on_its_container() {
        val failures = schemes.flatMap { (mode, colors) ->
            colors.namedRoles().flatMap { (name, role) ->
                listOfNotNull(
                    check("$mode $name.onColor on $name.color", role.onColor, role.color, TEXT),
                    check("$mode $name.onContainer on $name.container", role.onContainer, role.container, TEXT)
                )
            }
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    /**
     * A role's full colour is written straight on the page too, as an outlined tag's words and edge are: it reads on
     * the background and on a surface, in both modes. The colour a role writes on its pale fill does not have to, and
     * in the dark mode is too pale to tell one role from another.
     */
    @Test
    fun every_role_s_colour_is_readable_on_the_background_and_on_a_surface() {
        val failures = schemes.flatMap { (mode, colors) ->
            colors.namedRoles().flatMap { (name, role) ->
                listOfNotNull(
                    check("$mode $name.color on background", role.color, colors.background, TEXT),
                    check("$mode $name.color on surface", role.color, colors.surface, TEXT)
                )
            }
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    @Test
    fun text_is_readable_on_the_background_and_on_a_surface() {
        val failures = schemes.flatMap { (mode, colors) ->
            listOfNotNull(
                // What marks the grounds, an icon, is one colour on both of them.
                check("$mode onSurface on background", colors.onSurface, colors.background, TEXT),
                check("$mode onSurface on surface", colors.onSurface, colors.surface, TEXT),
                check("$mode textPrimary on background", colors.textPrimary, colors.background, TEXT),
                check("$mode textPrimary on surface", colors.textPrimary, colors.surface, TEXT),
                check("$mode textSecondary on background", colors.textSecondary, colors.background, TEXT),
                check("$mode textSecondary on surface", colors.textSecondary, colors.surface, TEXT)
            )
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    /**
     * A checkbox's box, a radio button's ring and a switch that is off are nothing but their mark, so the mark has to
     * be seen before the control is chosen; and so has the ring around what has the focus.
     */
    @Test
    fun the_mark_of_a_control_and_the_focus_ring_stand_out_from_what_they_sit_on() {
        val failures = schemes.flatMap { (mode, colors) ->
            listOfNotNull(
                check("$mode borderStrong on background", colors.borderStrong, colors.background, NON_TEXT),
                check("$mode borderStrong on surface", colors.borderStrong, colors.surface, NON_TEXT),
                check("$mode focusRing on background", colors.focusRing, colors.background, NON_TEXT),
                check("$mode focusRing on surface", colors.focusRing, colors.surface, NON_TEXT)
            )
        }
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    /**
     * A divider is the faintest line, a box's edge is stronger, that edge under a pointer a notch stronger again, and
     * the mark of a control the strongest: on the background and on a surface, in both themes. A soft edge that came
     * out fainter than a divider, or a hovered one no stronger than the edge at rest, would say nothing.
     */
    @Test
    fun the_lines_grow_stronger_from_a_divider_to_the_mark_of_a_control() {
        schemes.forEach { (mode, colors) ->
            listOf("background" to colors.background, "surface" to colors.surface).forEach { (name, ground) ->
                val lines = listOf(colors.divider, colors.border, colors.borderHover, colors.borderStrong)
                val strengths = lines.map { line -> contrastRatio(line, ground) }
                assertEquals(strengths.sorted(), strengths, "$mode, on the $name, from the divider up")
                assertEquals(strengths.size, strengths.toSet().size, "$mode, on the $name: two lines are as strong")
            }
        }
    }

    @Test
    fun the_roles_are_listed_in_the_order_they_are_declared() {
        schemes.forEach { (mode, colors) ->
            assertEquals(colors.namedRoles().map { it.second }, colors.roles(), "$mode roles() is out of order")
        }
    }

    /** Every role by name, in the order `PantrixColors` declares them. */
    private fun PantrixColors.namedRoles(): List<Pair<String, PantrixColor>> =
        listOf(
            "primary" to primary,
            "success" to success,
            "info" to info,
            "warning" to warning,
            "danger" to danger,
            "neutral" to neutral
        )

    /** Null when [foreground] on [background] reaches [minimum], otherwise what failed and by how much. */
    private fun check(
        name: String,
        foreground: Color,
        background: Color,
        minimum: Double
    ): String? {
        val ratio = contrastRatio(foreground, background)
        return if (ratio >= minimum) null else "$name: ${(ratio * 100).roundToInt() / 100.0}, needs $minimum"
    }

    private companion object {
        const val TEXT = 4.5
        const val NON_TEXT = 3.0
    }
}
