package com.pantrixui.android.material3

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.contrastRatio
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Material's baseline schemes as Pantrix's colours, held to the rules Pantrix holds its own colours to (WCAG 2.2: text
 * at 4.5:1, a control's mark and the focus ring at 3:1, and the lines growing stronger from a divider to that mark).
 * What fails is what an app that keeps Material's baseline gets in Pantrix's components;
 * docs/guide/material3/MATERIAL3_GUIDE.md lists it.
 */
@RunWith(RobolectricTestRunner::class)
class MaterialContrastTest {
    @Test
    fun material_s_baseline_meets_pantrix_s_rules_but_for_what_the_guide_lists() {
        val failures = listOf("Light" to lightColorScheme(), "Dark" to darkColorScheme()).flatMap { (mode, scheme) ->
            failuresOf(mode, scheme.toPantrixColors())
        }
        assertEquals(EXPECTED, failures)
    }

    /** What [colors] fail of Pantrix's rules, each named with the mode. */
    private fun failuresOf(
        mode: String,
        colors: PantrixColors
    ): List<String> = buildList {
        val grounds = listOf("background" to colors.background, "surface" to colors.surface)
        colors.named().forEach { (name, role) ->
            check("$mode $name.onColor on $name.color", role.onColor, role.color, TEXT)
            check("$mode $name.onContainer on $name.container", role.onContainer, role.container, TEXT)
            grounds.forEach { (ground, color) -> check("$mode $name.color on $ground", role.color, color, TEXT) }
        }
        grounds.forEach { (ground, color) ->
            check("$mode onSurface on $ground", colors.onSurface, color, TEXT)
            check("$mode textPrimary on $ground", colors.textPrimary, color, TEXT)
            check("$mode textSecondary on $ground", colors.textSecondary, color, TEXT)
            check("$mode borderStrong on $ground", colors.borderStrong, color, NON_TEXT)
            check("$mode focusRing on $ground", colors.focusRing, color, NON_TEXT)
            val lines = listOf(colors.divider, colors.border, colors.borderHover, colors.borderStrong)
            val strengths = lines.map { line -> contrastRatio(line, color) }
            if (strengths.zipWithNext().any { (weaker, stronger) -> weaker >= stronger }) {
                add("$mode lines on $ground: divider < border < borderHover < borderStrong")
            }
        }
    }

    private fun MutableList<String>.check(
        name: String,
        foreground: Color,
        background: Color,
        minimum: Double
    ) {
        if (contrastRatio(foreground, background) < minimum) add(name)
    }

    /** The roles Material has its own colours for: the other three are Pantrix's, which meet the rules. */
    private fun PantrixColors.named(): List<Pair<String, PantrixColor>> =
        listOf("primary" to primary, "danger" to danger, "neutral" to neutral)

    private companion object {
        const val TEXT = 4.5
        const val NON_TEXT = 3.0

        /**
         * What Material's baseline fails of Pantrix's rules: only the order of the lines. Material draws a field's edge
         * and a control's mark in one colour, its outline, so the box's edge is as strong as the mark.
         */
        val EXPECTED: List<String> = listOf("Light", "Dark").flatMap { mode ->
            listOf("background", "surface").map { ground ->
                "$mode lines on $ground: divider < border < borderHover < borderStrong"
            }
        }
    }
}
