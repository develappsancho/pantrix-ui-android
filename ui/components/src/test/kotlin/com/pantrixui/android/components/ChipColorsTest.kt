package com.pantrixui.android.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.elements.chip.ChipColors
import com.pantrixui.android.components.elements.chip.PantrixChip
import com.pantrixui.android.components.elements.chip.orTheme
import com.pantrixui.android.foundation.icons.PantrixIcons
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * A chip's own colours. One that is set is drawn on its part of the chip and on no other, one that is left out stays
 * the theme's role, and a disabled chip is drawn in the theme's disabled colours whatever it is given.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ChipColorsTest {
    /**
     * In [TOLD_APART], where a text's colour and the secondary text's are each a colour no other role has. The light
     * theme gives each of them another role's colour, and a chip that took that role would be the same chip there.
     */
    @Test
    fun a_colour_that_is_left_out_stays_the_theme_s_and_one_that_is_set_changes_only_itself() = runComposeUiTest {
        lateinit var none: ChipColors
        lateinit var changed: List<ChipColors>
        setContent {
            TestTheme(colors = TOLD_APART) {
                val nothing: ChipColors? = null
                none = nothing.orTheme()
                changed = CHANGES.map { change -> change(ChipColors()).orTheme() }
            }
        }
        val themes = ChipColors(
            container = Color.Transparent,
            content = TOLD_APART.textPrimary,
            icon = TOLD_APART.textSecondary,
            border = TOLD_APART.border,
            selectedContainer = TOLD_APART.primary.container,
            selectedContent = TOLD_APART.primary.onContainer,
            selectedBorder = Color.Transparent
        )
        assertEquals(themes, none)
        assertEquals(CHANGES.map { change -> change(themes) }, changed)
        assertEquals(CHANGES.size + 1, (changed + themes).toSet().size, "every change shows")
    }

    /**
     * A fill that is one of the theme's own colours brings the colour the theme pairs with it, as a surface's does: a
     * caller that fills with a role's colour and says no more means the role's content with it.
     */
    @Test
    fun a_fill_that_is_the_theme_s_own_takes_the_label_and_the_icon_paired_with_it() = runComposeUiTest {
        lateinit var paired: ChipColors
        val fills = ChipColors(container = LIGHT_THEME.warning.container, selectedContainer = LIGHT_THEME.success.color)
        setContent { TestTheme { paired = fills.orTheme() } }
        val warning = LIGHT_THEME.warning.onContainer
        assertEquals(listOf(warning, warning), listOf(paired.content, paired.icon))
        assertEquals(LIGHT_THEME.success.onColor, paired.selectedContent)
    }

    @Test
    fun a_chip_that_is_not_selected_is_drawn_in_its_own_fill_edge_label_and_icon() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixChip(
                    label = "Kotlin",
                    onClick = {},
                    leadingIcon = PantrixIcons.Star,
                    onRemove = {},
                    colors = OWN,
                    tagKey = "a"
                )
                PantrixChip("Filter", selected = false, onSelectedChange = {}, colors = OWN, tagKey = "off")
            }
        }
        listOf("a", "off").forEach { key ->
            val chip = drawnAs("Chip_$key")
            assertTrue(chip.shows(OWN.container) && chip.shows(OWN.border), "the fill and the edge of the chip $key")
            assertFalse(chip.shows(OWN.selectedContainer) || chip.shows(LIGHT_THEME.border), "another fill or edge")
        }
        assertEquals(listOf(OWN.content, OWN.content), listOf(inkOf("Kotlin"), inkOf("Filter")))
        // The icon before the label and the cross of the remove button are both the icon's colour.
        assertTrue(drawnAs("Chip_a").shows(OWN.icon), "the leading icon")
        assertTrue(drawnAs("ChipRemove_a").shows(OWN.icon), "the remove button's cross")
    }

    @Test
    fun a_filter_that_is_on_is_drawn_in_its_selected_fill_and_content() = runComposeUiTest {
        setContent {
            ColorPage { PantrixChip("In stock", selected = true, onSelectedChange = {}, colors = OWN, tagKey = "on") }
        }
        val chip = drawnAs("Chip_on")
        assertTrue(chip.shows(OWN.selectedContainer), "the fill of a filter that is on")
        // Its tick is in the colour of its label.
        assertTrue(chip.shows(OWN.selectedContent), "the tick of a filter that is on")
        assertEquals(OWN.selectedContent, inkOf("In stock"))
        assertFalse(chip.shows(OWN.container) || chip.shows(OWN.border), "the colours of a chip that is not selected")
        assertFalse(chip.shows(LIGHT_THEME.primary.container), "the theme's fill")
    }

    @Test
    fun a_disabled_chip_keeps_the_theme_s_colours() = runComposeUiTest {
        setContent {
            ColorPage {
                PantrixChip("Draft", onClick = {}, enabled = false, colors = OWN, tagKey = "plain")
                PantrixChip("Locked", true, onSelectedChange = {}, enabled = false, colors = OWN, tagKey = "on")
            }
        }
        // A chip that is not selected has no fill, and its label is a disabled text; a selected one's is on the
        // disabled fill.
        assertEquals(LIGHT_THEME.textDisabled, inkOf("Draft"))
        assertEquals(LIGHT_THEME.disabledContent, inkOf("Locked"))
        assertTrue(drawnAs("Chip_on").shows(LIGHT_THEME.disabledContainer), "the theme's disabled fill")
        listOf("plain", "on").forEach { key ->
            val chip = drawnAs("Chip_$key")
            assertFalse(chip.shows(OWN.container) || chip.shows(OWN.selectedContainer), "the chip's own fill on $key")
            assertFalse(chip.shows(OWN.border), "the chip's own edge on $key")
        }
    }

    /** The colours are a parameter like any other: a chip given others is drawn in them, and then in the theme's. */
    @Test
    fun a_chip_given_other_colours_is_drawn_in_them() = runComposeUiTest {
        var colors by mutableStateOf<ChipColors?>(OWN)
        setContent {
            ColorPage {
                PantrixChip("Kotlin", onClick = {}, colors = colors, tagKey = "plain")
                PantrixChip("In stock", selected = true, onSelectedChange = {}, colors = colors, tagKey = "on")
            }
        }
        assertTrue(drawnAs("Chip_plain").shows(OWN.border), "the edge it was given first")
        assertTrue(drawnAs("Chip_on").shows(OWN.selectedContainer), "the fill it was given first")
        colors = ChipColors(border = OWN_PINK, selectedContainer = OWN_PINK)
        waitForIdle()
        val plain = drawnAs("Chip_plain")
        val on = drawnAs("Chip_on")
        assertTrue(plain.shows(OWN_PINK) && on.shows(OWN_PINK), "the edge and the fill they were given after")
        assertFalse(plain.shows(OWN.border) || on.shows(OWN.selectedContainer), "what they were given first")
        colors = null
        waitForIdle()
        assertTrue(drawnAs("Chip_plain").shows(LIGHT_THEME.border), "the theme's edge")
        assertTrue(drawnAs("Chip_on").shows(LIGHT_THEME.primary.container), "the theme's fill")
    }
}

private val OWN = ChipColors(
    container = OWN_AMBER,
    content = OWN_PURPLE,
    icon = OWN_ORANGE,
    border = OWN_TEAL,
    selectedContainer = OWN_BROWN,
    selectedContent = OWN_PINK
)

private val CHANGES: List<(ChipColors) -> ChipColors> = listOf(
    { it.copy(container = OWN_AMBER) },
    { it.copy(content = OWN_PURPLE) },
    { it.copy(icon = OWN_ORANGE) },
    { it.copy(border = OWN_TEAL) },
    { it.copy(selectedContainer = OWN_BROWN) },
    { it.copy(selectedContent = OWN_PINK) },
    { it.copy(selectedBorder = OWN_TEAL) }
)
