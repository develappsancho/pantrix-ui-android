package com.pantrixui.android.material3

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.contrastRatio
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The colours, both ways: each Pantrix colour Material has a role for is that role, what it has none for is the base's,
 * Material's containers step from the ground towards the text, and the colours there and back are the colours.
 */
@RunWith(RobolectricTestRunner::class)
class MaterialColorsTest {
    private val schemes = listOf(lightColorScheme(), darkColorScheme())

    @Test
    fun the_colours_material_has_a_role_for_are_its_roles() {
        schemes.forEach { scheme ->
            val colors = scheme.toPantrixColors()
            with(scheme) {
                assertEquals(PantrixColor(primary, onPrimary, primaryContainer, onPrimaryContainer), colors.primary)
                assertEquals(PantrixColor(error, onError, errorContainer, onErrorContainer), colors.danger)
                val neutral = PantrixColor(secondary, onSecondary, secondaryContainer, onSecondaryContainer)
                assertEquals(neutral, colors.neutral)
                assertEquals(background, colors.background)
                assertEquals(surfaceContainerLow, colors.surface)
                assertEquals(onSurface, colors.onSurface)
                assertEquals(onBackground, colors.textPrimary)
                assertEquals(onSurfaceVariant, colors.textSecondary)
                assertEquals(inverseOnSurface, colors.textInverse)
                assertEquals(outline, colors.border)
                assertEquals(outline, colors.borderStrong)
                assertEquals(outlineVariant, colors.divider)
            }
        }
    }

    /** What Material has no role for is the base's, and the base is Pantrix's own, as dark as the scheme. */
    @Test
    fun what_material_has_no_role_for_is_the_base_s() {
        schemes.zip(listOf(PantrixColors.Light, PantrixColors.Dark)).forEach { (scheme, own) ->
            val colors = scheme.toPantrixColors()
            assertEquals(own.success, colors.success)
            assertEquals(own.info, colors.info)
            assertEquals(own.warning, colors.warning)
            assertEquals(own.borderHover, colors.borderHover)
            assertEquals(own.focusRing, colors.focusRing)
            assertEquals(own.disabledContainer, colors.disabledContainer)
            assertEquals(own.disabledContent, colors.disabledContent)
            assertEquals(own.textDisabled, colors.textDisabled)
            assertEquals(own.chart, colors.chart)
            assertEquals(scheme.scrim.copy(alpha = own.scrim.alpha), colors.scrim)
        }
        val green = PantrixColor(Color(0xFF1B873F), Color.White, Color(0xFFDCF5E3), Color(0xFF0B3D1C))
        val base = PantrixColors.Light.copy(success = green)
        assertEquals(green, lightColorScheme().toPantrixColors(base).success)
    }

    @Test
    fun pantrix_s_roles_are_material_s_roles() {
        listOf(PantrixColors.Light, PantrixColors.Dark).forEach { colors ->
            val scheme = colors.toColorScheme()
            with(scheme) { assertRole(colors.primary, primary, onPrimary, primaryContainer, onPrimaryContainer) }
            assertRole(
                colors.neutral,
                scheme.secondary,
                scheme.onSecondary,
                scheme.secondaryContainer,
                scheme.onSecondaryContainer
            )
            with(scheme) { assertRole(colors.info, tertiary, onTertiary, tertiaryContainer, onTertiaryContainer) }
            assertRole(colors.danger, scheme.error, scheme.onError, scheme.errorContainer, scheme.onErrorContainer)
            assertEquals(colors.background, scheme.background)
            assertEquals(colors.textPrimary, scheme.onBackground)
            assertEquals(colors.background, scheme.surface)
            assertEquals(colors.onSurface, scheme.onSurface)
            assertEquals(colors.textSecondary, scheme.onSurfaceVariant)
            assertEquals(colors.surface, scheme.surfaceContainerLow)
            assertEquals(colors.neutral.color, scheme.inverseSurface)
            assertEquals(colors.textInverse, scheme.inverseOnSurface)
            assertEquals(colors.primary.container, scheme.inversePrimary)
            assertEquals(colors.borderStrong, scheme.outline)
            assertEquals(colors.border, scheme.outlineVariant)
            assertEquals(colors.scrim.copy(alpha = 1f), scheme.scrim)
            assertEquals(colors.primary.color, scheme.surfaceTint)
        }
    }

    /** Each role gives its fixed colours from its container: they stay as they are in light and dark. */
    @Test
    fun a_role_s_fixed_colours_are_its_container_s() {
        val scheme = PantrixColors.Light.toColorScheme()
        with(PantrixColors.Light) {
            assertEquals(primary.container, scheme.primaryFixed)
            assertEquals(primary.container, scheme.primaryFixedDim)
            assertEquals(primary.onContainer, scheme.onPrimaryFixed)
            assertEquals(primary.onContainer, scheme.onPrimaryFixedVariant)
            assertEquals(neutral.container, scheme.secondaryFixed)
            assertEquals(neutral.onContainer, scheme.onSecondaryFixedVariant)
            assertEquals(info.container, scheme.tertiaryFixedDim)
            assertEquals(info.onContainer, scheme.onTertiaryFixed)
        }
    }

    /**
     * Material's containers step from the ground farthest from the text towards it, each one closer than the one
     * before, and the dim and bright surfaces stand at the two ends: past the highest towards the text, and at the
     * farthest ground.
     */
    @Test
    fun the_containers_step_from_the_ground_towards_the_text() {
        listOf(PantrixColors.Light, PantrixColors.Dark).forEach { colors ->
            val scheme = colors.toColorScheme()
            val dark = colors === PantrixColors.Dark
            val steps = with(scheme) {
                listOf(surfaceContainerLow, surfaceContainer, surfaceContainerHigh, surfaceContainerHighest)
            }
            val distances = steps.map { contrastRatio(colors.textPrimary, it) }
            assertEquals(distances.sortedDescending(), distances, "towards the text, dark = $dark")
            assertEquals(distances.size, distances.toSet().size, "two containers are alike, dark = $dark")
            val lowest = contrastRatio(colors.textPrimary, scheme.surfaceContainerLowest)
            assertEquals(true, lowest >= distances.first(), "the lowest is no farther from the text, dark = $dark")
            val towards = if (dark) scheme.surfaceBright else scheme.surfaceDim
            val farthest = if (dark) scheme.surfaceDim else scheme.surfaceBright
            assertEquals(true, contrastRatio(colors.textPrimary, towards) < distances.last(), "past the highest")
            assertEquals(scheme.surfaceContainerLowest, farthest)
            assertEquals(scheme.surfaceContainerHighest, scheme.surfaceVariant)
        }
    }

    /**
     * Pantrix's colours there and back, with themselves as the base, are the same colours, but for two lines. Material
     * draws a field's edge as the mark of a control, in its outline, so the edge comes back as that mark; and it draws
     * a box's edge and a divider in one colour, the edge, so the divider comes back as the edge.
     */
    @Test
    fun pantrix_s_colours_there_and_back_are_the_same_colours() {
        listOf(PantrixColors.Light, PantrixColors.Dark).forEach { colors ->
            val back = colors.toColorScheme().toPantrixColors(base = colors)
            assertEquals(colors.copy(border = colors.borderStrong, divider = colors.border), back)
        }
    }

    /**
     * A Material scheme there and back keeps each colour Pantrix has a place for, but for the outline variant: Pantrix
     * keeps it as its divider and gives Material its box's edge in its place, and that edge is Material's outline.
     */
    @Test
    fun a_material_scheme_there_and_back_keeps_the_colours_pantrix_has_a_place_for() {
        schemes.forEach { scheme ->
            val back = scheme.toPantrixColors().toColorScheme()
            KEPT.forEach { (name, color) -> assertEquals(color(scheme), color(back), name) }
            assertEquals(scheme.outline, back.outlineVariant, "outlineVariant")
        }
    }

    private fun assertRole(
        role: PantrixColor,
        color: Color,
        onColor: Color,
        container: Color,
        onContainer: Color
    ) = assertEquals(role, PantrixColor(color, onColor, container, onContainer))

    private companion object {
        /** The Material colours a scheme keeps there and back, by name. */
        val KEPT: List<Pair<String, (ColorScheme) -> Color>> = listOf(
            "primary" to { it.primary },
            "onPrimary" to { it.onPrimary },
            "primaryContainer" to { it.primaryContainer },
            "onPrimaryContainer" to { it.onPrimaryContainer },
            "secondary" to { it.secondary },
            "onSecondary" to { it.onSecondary },
            "secondaryContainer" to { it.secondaryContainer },
            "onSecondaryContainer" to { it.onSecondaryContainer },
            "error" to { it.error },
            "onError" to { it.onError },
            "errorContainer" to { it.errorContainer },
            "onErrorContainer" to { it.onErrorContainer },
            "background" to { it.background },
            "onBackground" to { it.onBackground },
            "onSurface" to { it.onSurface },
            "onSurfaceVariant" to { it.onSurfaceVariant },
            "inverseOnSurface" to { it.inverseOnSurface },
            "surfaceContainerLow" to { it.surfaceContainerLow },
            "outline" to { it.outline }
        )
    }
}
