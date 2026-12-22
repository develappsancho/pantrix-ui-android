package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.chip.ChipStyle
import com.pantrixui.android.components.elements.chip.PantrixChip
import com.pantrixui.android.components.elements.chip.PantrixChoiceChip
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.icons.PantrixIcons
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A filter's own slots: what stands before its label in place of the tick, on and off alike, and what follows it,
 * drawn as a choice chip's slots are; the chip still one checkbox that is turned off as it is turned on.
 */
@RunWith(RobolectricTestRunner::class)
class FilterChipSlotsTest {
    /**
     * What the caller puts before the label stands where an icon would, with the icon's room on both of its sides, on
     * and off alike: no tick takes its place. What follows the label stands at that room after it, and is read with
     * it; a mark that says nothing is not read.
     */
    @Test
    fun the_slots_stand_before_the_label_on_and_off_and_after_it() = runComposeUiTest {
        var selected by mutableStateOf(false)
        setContent {
            TestTheme {
                PantrixChip(
                    label = "Custom",
                    selected = selected,
                    onSelectedChange = { selected = it },
                    leading = { Dot() },
                    trailing = { PantrixText("3.28M") },
                    tagKey = "custom"
                )
            }
        }
        val style = ChipStyle.preset
        listOf(false, true).forEach { on ->
            selected = on
            waitForIdle()
            val chip = bounds(chip("custom"))
            val label = textBounds("Custom")
            val count = textBounds("3.28M")
            assertEquals(style.iconPadding * 2 + DOT_SIZE, label.left - chip.left, "before the label, on: $on")
            assertEquals(style.iconPadding, count.left - label.right, "between the label and the count, on: $on")
            assertEquals(style.horizontalPadding, chip.right - count.right, "after the count, on: $on")
            chip("custom").assertTextEquals("Custom", "3.28M")
            val pixels = chip("custom").captureToImage().toPixelMap()
            val middle = with(density) { (style.iconPadding + DOT_SIZE / 2).roundToPx() }
            assertEquals(DOT, pixels[middle, pixels.height / 2], "the dot's colour, on: $on")
        }
        val description = SemanticsProperties.ContentDescription
        assertEquals(0, chip("custom").fetchSemanticsNode().config.getOrElse(description) { emptyList() }.size)
    }

    /** A filter with slots is one checkbox still: a press turns it on, and a press on one that is on turns it off. */
    @Test
    fun a_filter_with_slots_is_turned_off_as_it_is_turned_on() = runComposeUiTest {
        val asked = mutableListOf<Boolean>()
        var selected by mutableStateOf(false)
        setContent {
            TestTheme {
                PantrixChip(
                    label = "Custom",
                    selected = selected,
                    onSelectedChange = {
                        asked += it
                        selected = it
                    },
                    leading = { Dot() },
                    trailing = { PantrixText("3.28M") },
                    tagKey = "custom"
                )
            }
        }
        chip("custom")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
            .assertIsNotSelected()
            .performClick()
        waitForIdle()
        chip("custom").assertIsSelected().performClick()
        waitForIdle()
        chip("custom").assertIsNotSelected()
        assertEquals(listOf(true, false), asked)
        assertEquals(1, onAllNodes(hasClickAction()).fetchSemanticsNodes().size, "one target")
    }

    /**
     * Without a leading slot a filter that is on shows its tick, where an icon stands. A leading slot stands in place
     * of the chip's icon too, and is no larger than the style's icon size.
     */
    @Test
    fun without_a_leading_slot_the_tick_shows_and_a_slot_is_no_larger_than_an_icon() = runComposeUiTest {
        setContent {
            TestTheme {
                Row {
                    PantrixChip("Ticked", selected = true, onSelectedChange = {}, tagKey = "ticked")
                    PantrixChip(
                        "Large",
                        selected = true,
                        onSelectedChange = {},
                        leadingIcon = PantrixIcons.Star,
                        leading = { Box(Modifier.size(40.dp).background(DOT)) },
                        tagKey = "large"
                    )
                }
            }
        }
        val ticked = startOf("ticked", "Ticked")
        assertEquals(ticked, startOf("large", "Large"), "an icon's room")
        val box = assertNotNull(drawnAs("Chip_large").boundsOf(DOT), "the slot is drawn")
        val padding = ChipStyle.preset.iconPadding
        val icon = with(density) { (ticked - padding * 2).roundToPx() }
        assertEquals(icon to icon, box.width to box.height, "as large as an icon and no larger")
    }

    /**
     * In [TOLD_APART]: text after the label is written in the icon's quieter colour, the theme's secondary text, beside
     * a label in its primary text; once the filter is on, both are in what the primary role's container pairs with. A
     * filter is drawn as a choice chip given the same slots is, on and off: no tick shows.
     */
    @Test
    fun the_slots_take_the_quieter_colour_and_the_chip_is_drawn_as_a_choice_is() = runComposeUiTest {
        var selected by mutableStateOf(false)
        setContent {
            ColorPage(colors = TOLD_APART) {
                PantrixChip(
                    "Custom",
                    selected,
                    onSelectedChange = {},
                    leading = { Dot() },
                    trailing = { PantrixText("3.28M") },
                    tagKey = "filter"
                )
                PantrixChoiceChip(
                    "Custom",
                    selected,
                    onSelect = {},
                    leading = { Dot() },
                    trailing = { PantrixText("3.28M") },
                    tagKey = "choice"
                )
            }
        }
        assertEquals(TOLD_APART.textPrimary, inkOf("Custom", within = "Chip_filter"))
        assertEquals(TOLD_APART.textSecondary, inkOf("3.28M", within = "Chip_filter"))
        assertSame(drawnAs("Chip_choice"), drawnAs("Chip_filter"), "off")
        selected = true
        waitForIdle()
        val on = TOLD_APART.primary.onContainer
        assertEquals(on, inkOf("Custom", within = "Chip_filter"))
        assertEquals(on, inkOf("3.28M", within = "Chip_filter"))
        assertTrue(drawnAs("Chip_filter").shows(TOLD_APART.primary.container), "the fill of a filter that is on")
        assertSame(drawnAs("Chip_choice"), drawnAs("Chip_filter"), "on")
    }

    private fun ComposeUiTest.chip(key: String): SemanticsNodeInteraction = onNodeWithTag("Chip_$key")

    /** How far the label [text] of the chip [key] starts from the chip's start. */
    private fun ComposeUiTest.startOf(
        key: String,
        text: String
    ): Dp {
        val label = onNode(hasText(text) and hasAnyAncestor(hasTestTag("Chip_$key")), useUnmergedTree = true)
        return bounds(label).left - bounds(chip(key)).left
    }

    private fun ComposeUiTest.bounds(node: SemanticsNodeInteraction): DpRect = with(density) {
        val rect = node.fetchSemanticsNode().boundsInRoot
        DpRect(rect.left.toDp(), rect.top.toDp(), rect.right.toDp(), rect.bottom.toDp())
    }

    private fun ComposeUiTest.textBounds(text: String): DpRect = bounds(onNodeWithText(text, useUnmergedTree = true))

    /** That the two images are the same, pixel for pixel. */
    private fun assertSame(
        expected: PixelMap,
        actual: PixelMap,
        what: String
    ) {
        assertEquals(expected.width to expected.height, actual.width to actual.height, "$what: the size")
        val apart = (0 until expected.width).sumOf { x ->
            (0 until expected.height).count { y -> expected[x, y] != actual[x, y] }
        }
        assertEquals(0, apart, "$what: pixels apart")
    }
}

private val DOT = Color(0xFF6200EA)

/** How wide the dot the tests put before a chip's label is. */
private val DOT_SIZE = 6.dp

/** A dot in [DOT], [DOT_SIZE] across. */
@Composable
private fun Dot() {
    Box(Modifier.size(DOT_SIZE).background(DOT, CircleShape))
}
