package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.chip.ChipColors
import com.pantrixui.android.components.elements.chip.ChipStyle
import com.pantrixui.android.components.elements.chip.PantrixChoiceChip
import com.pantrixui.android.components.elements.chip.countText
import com.pantrixui.android.components.elements.chip.labelText
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.foundation.token.typography.TypeRole
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.RecordingHaptics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A choice: one chip of a row in which one is chosen, heard as a radio button, chosen once and not again, with a mark
 * or an icon before its label and a count after it in its slots, and outlined where its colours give the chosen one
 * an edge.
 */
@RunWith(RobolectricTestRunner::class)
class ChoiceChipTest {
    @Test
    fun a_choice_is_a_radio_button_that_says_whether_it_is_chosen() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.selectableGroup()) {
                    PantrixChoiceChip(label = "7 days", selected = true, onSelect = {}, tagKey = "week")
                    PantrixChoiceChip(label = "30 days", selected = false, onSelect = {}, tagKey = "month")
                }
            }
        }
        chip("week")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            .assertTextEquals("7 days")
            .assertIsSelected()
        chip("month")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            .assertIsNotSelected()
    }

    /** The style sets the label's role and weight, and the count's role at the label's weight. */
    @Test
    fun the_label_and_the_count_take_the_type_the_style_gives() = runComposeUiTest {
        var label: TextStyle? = null
        var count: TextStyle? = null
        var theme: PantrixTypography? = null
        setContent {
            TestTheme {
                val style = ChipStyle(
                    labelRole = TypeRole.Footnote,
                    labelWeight = FontWeight.SemiBold,
                    countRole = TypeRole.Caption
                )
                label = style.labelText()
                count = style.countText()
                theme = PantrixTheme.typography
            }
        }
        assertEquals(theme!!.footnote.copy(fontWeight = FontWeight.SemiBold), label)
        assertEquals(theme.caption.copy(fontWeight = FontWeight.SemiBold), count)
    }

    /** A style that gives no type sets the label and the count in the theme's label. */
    @Test
    fun a_style_that_gives_no_type_sets_both_in_the_theme_s_label() = runComposeUiTest {
        var label: TextStyle? = null
        var count: TextStyle? = null
        var theme: PantrixTypography? = null
        setContent {
            TestTheme {
                label = ChipStyle().labelText()
                count = ChipStyle().countText()
                theme = PantrixTheme.typography
            }
        }
        assertEquals(theme!!.label, label)
        assertEquals(theme.label, count)
    }

    /** A press on another chip chooses it, felt as a radio button's and reported; one on the chosen does nothing. */
    @Test
    fun a_press_chooses_another_chip_once_and_the_chosen_one_stays() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val haptics = RecordingHaptics()
        setContent { TestTheme(analytics = analytics, haptics = haptics) { Days() } }
        chip("days_7").assertIsSelected().performClick()
        chip("days_30").performClick()
        chip("days_30").assertIsSelected().performClick()
        chip("days_7").assertIsNotSelected()
        assertEquals(listOf(HapticType.Selection), haptics.played)
        assertEquals(listOf(PantrixUiEvent("Chip", "select", "Chip_days_30", null, emptyMap())), analytics.events)
    }

    @Test
    fun a_read_only_choice_takes_no_press_and_still_says_whether_it_is_chosen() = runComposeUiTest {
        setContent {
            TestTheme { PantrixChoiceChip(label = "7 days", selected = true, onSelect = null, tagKey = "kept") }
        }
        chip("kept")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            .assertIsSelected()
            .assertHasNoClickAction()
    }

    /** No tick: a chosen choice is marked by its fill, and its icon stays where a filter would draw its tick. */
    @Test
    fun a_chosen_choice_keeps_its_icon_and_draws_no_tick() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixChoiceChip(
                    label = "Android",
                    selected = true,
                    onSelect = {},
                    leadingIcon = PantrixIcons.Star,
                    tagKey = "a"
                )
            }
        }
        val description = SemanticsProperties.ContentDescription
        assertEquals(0, onNodeWithTag("Chip_a").fetchSemanticsNode().config.getOrElse(description) { emptyList() }.size)
        chip("a").assertTextEquals("Android")
    }

    /**
     * What the leading slot holds stands where an icon would, with the icon's room on both of its sides, and what the
     * trailing slot holds follows the label at that room, read with it; the dot says nothing.
     */
    @Test
    fun a_dot_stands_before_the_label_and_a_count_after_it() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixChoiceChip(
                    "Android",
                    selected = false,
                    onSelect = {},
                    leading = { Box(Modifier.size(DOT_SIZE).background(DOT, CircleShape)) },
                    trailing = { PantrixText("12") },
                    tagKey = "dot"
                )
            }
        }
        val style = ChipStyle.preset
        val chip = bounds(chip("dot"))
        val label = textBounds("Android")
        val count = textBounds("12")
        assertEquals(style.iconPadding * 2 + DOT_SIZE, label.left - chip.left, "before the label")
        assertEquals(style.iconPadding, count.left - label.right, "between the label and the count")
        assertEquals(style.horizontalPadding, chip.right - count.right, "after the count")
        chip("dot").assertTextEquals("Android", "12")
        val pixels = chip("dot").captureToImage().toPixelMap()
        val middle = with(density) { (style.iconPadding + DOT_SIZE / 2).roundToPx() }
        assertEquals(DOT, pixels[middle, pixels.height / 2], "the dot's colour")
    }

    /** A chosen chip given an edge in its colours draws it all the way round, over its fill. */
    @Test
    fun a_chosen_chip_draws_the_edge_its_colours_give_it() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixChoiceChip(
                    label = "7 days",
                    selected = true,
                    onSelect = {},
                    style = ChipStyle(shape = ShapeSpec.Fixed(RectangleShape)),
                    colors = ChipColors(selectedContainer = FILL, selectedContent = Color.Black, selectedBorder = EDGE),
                    tagKey = "edged"
                )
            }
        }
        val pixels = chip("edged").captureToImage().toPixelMap()
        assertEquals(EDGE, pixels[0, pixels.height / 2], "the edge at the start")
        assertEquals(EDGE, pixels[pixels.width / 2, 0], "the edge at the top")
        assertEquals(FILL, pixels[2, 2], "the fill inside")
    }

    private fun ComposeUiTest.chip(key: String): SemanticsNodeInteraction = onNodeWithTag("Chip_$key")

    private fun ComposeUiTest.bounds(node: SemanticsNodeInteraction): DpRect = with(density) {
        val rect = node.fetchSemanticsNode().boundsInRoot
        DpRect(rect.left.toDp(), rect.top.toDp(), rect.right.toDp(), rect.bottom.toDp())
    }

    private fun ComposeUiTest.textBounds(text: String): DpRect = bounds(onNodeWithText(text, useUnmergedTree = true))
}

/** A row of three ranges, one chosen, each `Chip_days_<n>`, which keeps what it is told. */
@Composable
private fun Days() {
    var chosen by remember { mutableStateOf(7) }
    Row(Modifier.selectableGroup()) {
        listOf(7, 30, 90).forEach { days ->
            PantrixChoiceChip(
                label = "$days days",
                selected = chosen == days,
                onSelect = { chosen = days },
                tagKey = "days_$days"
            )
        }
    }
}

private val DOT = Color(0xFF00C853)
private val DOT_SIZE = 6.dp
private val FILL = Color(0xFFFFEB3B)
private val EDGE = Color(0xFF6200EA)
