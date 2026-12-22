package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.filterToOne
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpRect
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.elements.chip.ChipStyle
import com.pantrixui.android.components.elements.chip.PantrixChip
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.contrastRatio
import com.pantrixui.android.foundation.token.shape.ShapeSpec
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.RecordingHaptics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A chip is a small button, a filter that is on or off, or a value with a button that takes it out. It says which of
 * them it is, and whether it can be pressed. It is as tall as its style says, with a finger's room around it, and its
 * label gives way before its icon and its remove button do.
 */
@Suppress("LargeClass") // Every behaviour of the chip and the filter, as the component that draws both.
@RunWith(RobolectricTestRunner::class)
class ChipTest {
    @Test
    fun an_action_chip_is_a_button_named_by_its_label() = runComposeUiTest {
        var clicks = 0
        setContent { TestTheme { PantrixChip(label = "Share", onClick = { clicks++ }, tagKey = "share") } }
        chip("share")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertTextEquals("Share")
            .assertIsEnabled()
            .performClick()
        assertEquals(1, clicks)
    }

    @Test
    fun a_press_is_reported_by_the_chip_s_identity_and_never_by_its_label() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                TestScope("Orders") { PantrixChip(label = "Share", onClick = {}, onRemove = {}, tagKey = "share") }
            }
        }
        onNodeWithTag("Orders.Chip_share").performClick()
        onNodeWithTag("Orders.ChipRemove_share").performClick()
        // Both by the chip's own tag: the remove button is a part of the chip, and no component of its own.
        assertEquals(
            listOf("click", "remove").map { PantrixUiEvent("Chip", it, "Orders.Chip_share", "Orders", emptyMap()) },
            analytics.events
        )
    }

    /** A chip that is given another key reports by the key it has, and not by the one it was first drawn with. */
    @Test
    fun a_press_is_reported_by_the_key_the_chip_has_now() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var key by mutableStateOf("first")
        setContent { TestTheme(analytics = analytics) { PantrixChip("Share", onClick = {}, tagKey = key) } }
        key = "second"
        waitForIdle()
        chip("second").performClick()
        assertEquals(listOf<String?>("Chip_second"), analytics.events.map { it.testTag })
    }

    @Test
    fun enter_and_space_press_a_chip_that_has_the_focus() = runComposeUiTest {
        var clicks = 0
        setKeyboardContent { TestTheme { PantrixChip(label = "Share", onClick = { clicks++ }, tagKey = "share") } }
        chip("share").requestFocus()
        chip("share").assertIsFocused().performKeyInput { pressKey(Key.Enter) }
        chip("share").performKeyInput { pressKey(Key.Spacebar) }
        assertEquals(2, clicks)
    }

    /** A value with nothing to press: a recipient, a tag. One thing to hear, and nothing to stop at. */
    @Test
    fun a_chip_without_a_click_is_one_item_that_takes_no_press_and_no_focus() = runComposeUiTest {
        setContent { TestTheme { PantrixChip(label = "Kotlin", onClick = null, tagKey = "kotlin") } }
        chip("kotlin")
            .assertTextEquals("Kotlin")
            .assertHasNoClickAction()
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Role))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Focused))
            .assertIsEnabled()
    }

    @Test
    fun a_filter_is_a_checkbox_that_says_whether_it_is_on() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixChip(label = "In stock", selected = true, onSelectedChange = {}, tagKey = "on")
                    PantrixChip(label = "On sale", selected = false, onSelectedChange = {}, tagKey = "off")
                }
            }
        }
        chip("on")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
            .assertTextEquals("In stock")
            .assertIsSelected()
        chip("off")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
            .assertIsNotSelected()
    }

    @Test
    fun a_press_on_a_filter_asks_for_the_other_value_and_is_felt_and_reported() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val haptics = RecordingHaptics()
        setContent { TestTheme(analytics = analytics, haptics = haptics) { InStock() } }
        chip("in_stock").assertIsNotSelected().performClick()
        chip("in_stock").assertIsSelected().performClick()
        chip("in_stock").assertIsNotSelected()
        assertEquals(listOf(HapticType.ToggleOn, HapticType.ToggleOff), haptics.played)
        // The value asked for, and never the label.
        val asked = listOf("true", "false").map { mapOf("selected" to it) }
        assertEquals(asked.map { PantrixUiEvent("Chip", "toggle", "Chip_in_stock", null, it) }, analytics.events)
    }

    /** The chip is on when it is told it is: a press only asks. */
    @Test
    fun a_filter_changes_nothing_by_itself() = runComposeUiTest {
        val asked = mutableListOf<Boolean>()
        setContent {
            TestTheme {
                PantrixChip(label = "In stock", selected = false, onSelectedChange = { asked += it }, tagKey = "kept")
            }
        }
        chip("kept").performClick()
        chip("kept").assertIsNotSelected().performClick()
        assertEquals(listOf(true, true), asked)
    }

    @Test
    fun enter_and_space_toggle_a_filter_that_has_the_focus() = runComposeUiTest {
        setKeyboardContent { TestTheme { InStock() } }
        chip("in_stock").requestFocus()
        chip("in_stock").assertIsFocused().performKeyInput { pressKey(Key.Enter) }
        chip("in_stock").assertIsSelected().performKeyInput { pressKey(Key.Spacebar) }
        chip("in_stock").assertIsNotSelected()
    }

    @Test
    fun a_read_only_filter_takes_no_press_and_still_says_its_name_and_whether_it_is_on() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixChip(label = "On sale", selected = true, onSelectedChange = null, tagKey = "on")
                    PantrixChip(label = "In stock", selected = false, onSelectedChange = null, tagKey = "off")
                }
            }
        }
        chip("on")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Checkbox))
            .assertTextEquals("On sale")
            .assertIsSelected()
            .assertHasNoClickAction()
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Focused))
        chip("off").assertIsNotSelected().assertHasNoClickAction()
    }

    @Test
    fun a_disabled_chip_says_so_and_can_be_neither_pressed_nor_removed() = runComposeUiTest {
        var pressed = 0
        setContent {
            TestTheme {
                Column {
                    PantrixChip("Share", { pressed++ }, onRemove = { pressed++ }, enabled = false, tagKey = "action")
                    PantrixChip("In stock", selected = false, { pressed++ }, enabled = false, tagKey = "filter")
                }
            }
        }
        chip("action").assertIsNotEnabled().performClick()
        remove("action").assertIsNotEnabled().performClick()
        chip("filter").assertIsNotEnabled().assertIsNotSelected().performClick()
        assertEquals(0, pressed)
    }

    /** A chip that takes no press has no toggle and no click to say so for it, and is drawn disabled all the same. */
    @Test
    fun a_chip_that_takes_no_press_still_says_when_it_is_disabled() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixChip(label = "Kotlin", onClick = null, enabled = false, tagKey = "value")
                    PantrixChip("On sale", selected = true, onSelectedChange = null, enabled = false, tagKey = "filter")
                    PantrixChip(label = "Swift", onClick = null, tagKey = "enabled")
                }
            }
        }
        chip("value").assertIsNotEnabled()
        chip("filter").assertIsNotEnabled().assertIsSelected()
        chip("enabled").assertIsEnabled()
    }

    /** "Remove", five times over, would not say which of five chips goes. */
    @Test
    fun the_remove_button_names_what_it_removes_and_does_not_press_the_chip() = runComposeUiTest {
        var clicks = 0
        val removed = mutableListOf<String>()
        setContent {
            TestTheme {
                Column {
                    listOf("Kotlin", "Swift").forEach { name ->
                        PantrixChip(name, { clicks++ }, onRemove = { removed += name }, tagKey = name)
                    }
                }
            }
        }
        remove("kotlin")
            .assertContentDescriptionEquals("Remove Kotlin")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHasClickAction()
        remove("swift").assertContentDescriptionEquals("Remove Swift").performClick()
        assertEquals(listOf("Swift") to 0, removed to clicks)
        // The chip is still its own button, with its label for a name and nothing of the button in it.
        chip("swift").assertTextEquals("Swift").assert(SemanticsMatcher.keyNotDefined(CONTENT_DESCRIPTION))
        chip("swift").performClick()
        assertEquals(listOf("Swift") to 1, removed to clicks)
    }

    @Test
    fun the_remove_button_is_named_in_the_theme_s_language() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Turkish) {
                PantrixChip(label = "Kotlin", onClick = null, onRemove = {}, tagKey = "kotlin")
            }
        }
        remove("kotlin").assertContentDescriptionEquals("Kotlin öğesini kaldır")
    }

    /** A value has nothing to press, and its remove button is still a button. */
    @Test
    fun a_chip_that_only_shows_a_value_keeps_its_remove_button() = runComposeUiTest {
        var removed = 0
        setContent { TestTheme { PantrixChip("Kotlin", onClick = null, onRemove = { removed++ }, tagKey = "kotlin") } }
        chip("kotlin").assertTextEquals("Kotlin").assertHasNoClickAction()
        remove("kotlin").performClick()
        // A press on the label is a press on nothing.
        onNodeWithText("Kotlin", useUnmergedTree = true).performClick()
        assertEquals(1, removed)
    }

    /**
     * The cross is a picture of what the button says, and nothing a screen reader should find in it: a node under a
     * described button turns the description into a node of its own on Android, beside the cross's.
     */
    @Test
    fun the_remove_button_is_one_leaf_for_a_screen_reader() = runComposeUiTest {
        setContent { TestTheme { PantrixChip("Kotlin", onClick = {}, onRemove = {}, tagKey = "kotlin") } }
        assertTrue(remove("kotlin").fetchSemanticsNode().config.isClearingSemantics, "the cross is left in the tree")
        onAllNodes(hasContentDescription("Remove Kotlin")).assertCountEquals(1)
    }

    @Test
    fun tab_goes_from_a_chip_to_its_remove_button_and_enter_removes() = runComposeUiTest {
        var clicks = 0
        var removed = 0
        setKeyboardContent {
            TestTheme { PantrixChip("Kotlin", { clicks++ }, onRemove = { removed++ }, tagKey = "kotlin") }
        }
        chip("kotlin").requestFocus()
        chip("kotlin").assertIsFocused().performKeyInput { pressKey(Key.Tab) }
        remove("kotlin").assertIsFocused().performKeyInput { pressKey(Key.Enter) }
        assertEquals(1 to 0, removed to clicks)
    }

    /** What the caller keeps of the chip's presses is the chip's: the remove button's are its own. */
    @Test
    fun a_hoisted_source_hears_the_chip_s_presses_and_not_its_remove_button_s() = runComposeUiTest {
        val heard = mutableListOf<Interaction>()
        setContent {
            TestTheme {
                val source = remember { MutableInteractionSource() }
                LaunchedEffect(source) { source.interactions.collect { heard += it } }
                PantrixChip("Kotlin", onClick = {}, onRemove = {}, tagKey = "kotlin", interactionSource = source)
            }
        }
        remove("kotlin").performClick()
        waitForIdle()
        assertEquals(emptyList(), heard.filterIsInstance<PressInteraction.Press>())
        onNodeWithText("Kotlin", useUnmergedTree = true).performClick()
        waitForIdle()
        assertEquals(1, heard.filterIsInstance<PressInteraction.Press>().size)
    }

    @Test
    fun a_hoisted_source_hears_a_filter_s_presses() = runComposeUiTest {
        val heard = mutableListOf<Interaction>()
        setContent {
            TestTheme {
                val source = remember { MutableInteractionSource() }
                LaunchedEffect(source) { source.interactions.collect { heard += it } }
                PantrixChip("In stock", selected = false, {}, tagKey = "in_stock", interactionSource = source)
            }
        }
        chip("in_stock").performClick()
        waitForIdle()
        assertEquals(1, heard.filterIsInstance<PressInteraction.Press>().size)
    }

    /**
     * The style's own numbers: the height, the room beside the label where the chip has no icon there, and the smaller
     * room on both sides of an icon where it has one. The remove button is the chip's end: the cross with that room on
     * both of its sides, as tall as the chip.
     */
    @Test
    fun a_chip_is_as_tall_as_its_style_says_with_the_room_its_style_puts_beside_the_label() = runComposeUiTest {
        setContent {
            TestTheme {
                Row {
                    PantrixChip("Plain", onClick = {}, tagKey = "plain")
                    PantrixChip("Icon", {}, leadingIcon = STAR, tagKey = "icon")
                    PantrixChip("Value", onClick = null, onRemove = {}, tagKey = "value")
                }
            }
        }
        val style = ChipStyle.preset
        val edge = style.horizontalPadding
        val beside = style.iconPadding + style.iconSize.onOwnScale + style.iconPadding
        assertRoom(key = "plain", label = "Plain", style.height, before = edge, after = edge)
        assertRoom(key = "icon", label = "Icon", style.height, before = beside, after = edge)
        assertRoom(key = "value", label = "Value", style.height, before = edge, after = beside)
        val chip = bounds(chip("value"))
        val end = DpRect(chip.right - beside, chip.top, chip.right, chip.bottom)
        assertEquals(end, bounds(remove("value")), "the remove button")
        // The icon is as large as the style says, the smaller room in from the edge, in the middle of the height.
        val withIcon = bounds(chip("icon"))
        val left = withIcon.left + style.iconPadding
        val top = withIcon.top + (style.height - style.iconSize.onOwnScale) / 2
        val place = DpRect(left, top, left + style.iconSize.onOwnScale, top + style.iconSize.onOwnScale)
        assertEquals(place, bounds(iconOf("icon")), "the icon")
    }

    /** The chip is 32dp and a finger needs 48: it takes that room in the layout, and a press in the room reaches it. */
    @Test
    fun a_chip_keeps_the_theme_s_touch_target_around_it() = runComposeUiTest {
        var clicks = 0
        setContent {
            TestTheme {
                Box(Modifier.testTag("room")) { PantrixChip(label = "A", onClick = { clicks++ }, tagKey = "a") }
            }
        }
        val room = bounds(onNodeWithTag("room"))
        val chip = bounds(chip("a"))
        assertEquals(TOUCH_TARGET to TOUCH_TARGET, room.width to room.height)
        assertTrue(chip.width < TOUCH_TARGET && chip.height == HEIGHT, "the chip is $chip")
        // In the middle of the room it takes, and not at its top or at its start.
        assertNear(room.left + (room.width - chip.width) / 2, chip.left, "the chip's start in its room")
        assertEquals(room.top + (room.height - chip.height) / 2, chip.top)
        chip("a").performTouchInput { click(Offset(center.x, -OUTSIDE.toPx())) }
        assertEquals(1, clicks)
    }

    /**
     * A chip whose style reserves no touch target takes its own size in the layout, and a press in the target around
     * it still reaches it: two rows of such chips stand as close as they are put.
     */
    @Test
    fun a_chip_that_reserves_no_touch_target_takes_its_own_size_and_is_still_reached_around_it() =
        runComposeUiTest {
            var clicks = 0
            setContent {
                TestTheme {
                    Column(Modifier.testTag("rows")) {
                        listOf("a", "b").forEach { key ->
                            PantrixChip(
                                label = key.uppercase(),
                                onClick = { if (key == "a") clicks++ },
                                style = ChipStyle(reservesTouchTarget = false),
                                tagKey = key
                            )
                        }
                    }
                }
            }
            val chip = bounds(chip("a"))
            assertEquals(HEIGHT, chip.height)
            assertEquals(HEIGHT * 2, bounds(onNodeWithTag("rows")).height, "two chips, nothing between")
            chip("a").performTouchInput { click(Offset(center.x, -OUTSIDE.toPx())) }
            assertEquals(1, clicks)
        }

    /**
     * A finger is given the theme's touch target around a small button, wherever nothing else is hit closer: the
     * remove button's reaches past the chip's end, above it and below it, and a little way over the label's end.
     * The label itself is the chip's.
     */
    @Test
    fun a_finger_just_beside_the_remove_button_reaches_it() = runComposeUiTest {
        var clicks = 0
        var removed = 0
        setContent {
            TestTheme {
                PantrixChip("Kotlin", { clicks++ }, onRemove = { removed++ }, tagKey = "kotlin")
            }
        }
        val button = bounds(remove("kotlin")).width.value
        chip("kotlin").performTouchInput { click(Offset(width - button - OUTSIDE.toPx(), centerY)) }
        assertEquals(1 to 0, removed to clicks)
        chip("kotlin").performTouchInput { click(Offset(width - button / 2, -OUTSIDE.toPx())) }
        assertEquals(2 to 0, removed to clicks)
        // Half a touch target and more from the button's middle, the label is the chip's again.
        chip("kotlin").performTouchInput { click(Offset(width - button - PADDING.toPx(), centerY)) }
        assertEquals(2 to 1, removed to clicks)
    }

    /**
     * A mouse has no finger's room around what it hits: the button is what it is drawn as. The cross alone is 20dp,
     * and WCAG 2.2 asks 24 of a target (2.5.8). The button is the chip's whole end, so a press beside the cross
     * removes too.
     */
    @Test
    fun the_remove_button_gives_a_mouse_the_chip_s_whole_end() = runComposeUiTest {
        var clicks = 0
        var removed = 0
        setContent {
            TestTheme {
                PantrixChip("Kotlin", { clicks++ }, onRemove = { removed++ }, tagKey = "kotlin")
            }
        }
        val chip = bounds(chip("kotlin"))
        val button = bounds(remove("kotlin"))
        assertTrue(button.width >= POINTER_TARGET && button.height >= POINTER_TARGET, "the remove button is $button")
        assertEquals(chip.height, button.height)
        // Between the label and the cross, in the middle of the chip's height: the button's own start.
        val beside = Offset((button.left - chip.left).value + NEAR_THE_EDGE, chip.height.value / 2)
        chip("kotlin").performMouseInput { click(beside) }
        assertEquals(1 to 0, removed to clicks)
        // And a press on the label is still the chip's.
        onNodeWithText("Kotlin", useUnmergedTree = true).performMouseInput { click() }
        assertEquals(1 to 1, removed to clicks)
    }

    /**
     * In a row, what is measured last gets what is left: a long label took everything, and the button after it had no
     * width at all. The icon and the button keep their room, and the label ends in an ellipsis.
     */
    @Test
    fun a_long_label_gives_way_and_the_icon_and_the_remove_button_stay_whole() = runComposeUiTest {
        setContent {
            TestTheme {
                Box(Modifier.width(NARROW)) {
                    PantrixChip(LONG, onClick = {}, leadingIcon = STAR, onRemove = {}, tagKey = "long")
                }
            }
        }
        val chip = bounds(chip("long"))
        val button = bounds(remove("long"))
        val label = bounds(onNodeWithText(LONG, useUnmergedTree = true))
        assertEquals(NARROW, chip.width)
        val end = DpRect(chip.right - BESIDE, chip.top, chip.right, chip.bottom)
        assertEquals(end, button, "the remove button")
        assertEquals(chip.left + BESIDE to button.left, label.left to label.right, "where the label is")
        // One line that does not show all of its text, laid out to end in an ellipsis: the line holds the whole text,
        // and what is seen of it ends before the text does.
        val laidOut = onNodeWithText(LONG, useUnmergedTree = true).textLayout()
        assertEquals(1, laidOut.lineCount)
        val seen = laidOut.getLineEnd(0, visibleEnd = true)
        assertTrue(seen < LONG.length, "the whole label is in a chip too narrow for it")
        assertEquals(TextOverflow.Ellipsis, laidOut.layoutInput.overflow)
    }

    /** A row of filters scrolls sideways: a chip there may be as wide as it likes, and its label is whole. */
    @Test
    fun in_a_row_that_scrolls_a_chip_is_as_wide_as_its_label_needs() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.width(NARROW).horizontalScroll(rememberScrollState())) {
                    PantrixChip(LONG, onClick = {}, leadingIcon = STAR, onRemove = {}, tagKey = "long")
                }
            }
        }
        val chip = bounds(chip("long"))
        val label = bounds(onNodeWithText(LONG, useUnmergedTree = true))
        val laidOut = onNodeWithText(LONG, useUnmergedTree = true).textLayout()
        assertEquals(1 to LONG.length, laidOut.lineCount to laidOut.getLineEnd(0), "the label's line, and its end")
        assertTrue(label.width > NARROW, "the label is $label")
        assertEquals(BESIDE + label.width + BESIDE, chip.width)
        // And the remove button is after the label, in the chip.
        val button = bounds(remove("long"))
        assertTrue(button.left >= label.right && button.right <= chip.right, "the remove button is $button in $chip")
    }

    /** As a button's label is: in the middle of the room it has. The remove button stays where the chip ends. */
    @Test
    fun a_chip_made_wider_keeps_its_label_in_the_middle_and_its_remove_button_at_the_end() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixChip("Share", onClick = {}, modifier = Modifier.width(WIDE), tagKey = "action")
                    PantrixChip("Kotlin", onClick = null, Modifier.width(WIDE), onRemove = {}, tagKey = "value")
                    PantrixChip("Star", {}, Modifier.width(WIDE), leadingIcon = STAR, tagKey = "icon")
                    PantrixChip("On sale", selected = true, {}, Modifier.width(WIDE), tagKey = "filter")
                }
            }
        }
        val action = bounds(chip("action"))
        val share = bounds(onNodeWithText("Share", useUnmergedTree = true))
        assertEquals(WIDE, action.width)
        assertNear(action.left + action.width / 2, share.left + share.width / 2, "the middle of the label")

        val value = bounds(chip("value"))
        val button = bounds(remove("value"))
        val kotlin = bounds(onNodeWithText("Kotlin", useUnmergedTree = true))
        assertEquals(value.right - BESIDE to value.right, button.left to button.right, "the remove button")
        // The room before the button is the label's, with the same room to the edge as to the button.
        assertNear(kotlin.left - value.left, button.left - kotlin.right + PADDING, "the room beside the label")

        // An icon and its label are one group: the icon keeps to its label, and the two are in the middle.
        val icon = bounds(chip("icon"))
        val star = bounds(onNodeWithText("Star", useUnmergedTree = true))
        val group = BESIDE + star.width + PADDING
        assertNear(icon.left + (WIDE - group) / 2 + BESIDE, star.left, "where the label starts")
        assertNear(icon.left + (WIDE - group) / 2 + ICON_PADDING, bounds(iconOf("icon")).left, "the icon")

        // A filter is a chip like the others: its modifier is the chip's, and its tick keeps to its label.
        val filter = bounds(chip("filter"))
        val onSale = bounds(onNodeWithText("On sale", useUnmergedTree = true))
        val ticked = BESIDE + onSale.width + PADDING
        assertEquals(WIDE, filter.width)
        assertNear(filter.left + (WIDE - ticked) / 2 + BESIDE, onSale.left, "where a filter's label starts")
    }

    /**
     * A chip of a fixed height cut the top and the bottom off a label set in the large type a user asks the system
     * for. The chip grows with its label, as a badge grows with its number.
     */
    @Test
    fun a_chip_is_taller_where_its_label_is_set_larger_than_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixChip("Kotlin", onClick = {}, onRemove = {}, tagKey = "as_set")
                    CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = LARGE_TYPE)) {
                        PantrixChip("Swift", onClick = {}, onRemove = {}, tagKey = "large")
                    }
                }
            }
        }
        val asSet = bounds(onNodeWithText("Kotlin", useUnmergedTree = true))
        assertEquals(HEIGHT, bounds(chip("as_set")).height)
        assertTrue(asSet.height < HEIGHT, "the label as it is set is ${asSet.height} tall")

        val chip = bounds(chip("large"))
        val label = bounds(onNodeWithText("Swift", useUnmergedTree = true))
        assertNear(asSet.height * LARGE_TYPE, label.height, "the label's height in large type")
        assertTrue(label.height > HEIGHT, "a label in large type is ${label.height} tall")
        assertEquals(label.top to label.bottom, chip.top to chip.bottom, "the chip around its label")
        // The remove button is still the chip's end, as tall as the chip is now.
        assertEquals(chip.height, bounds(remove("large")).height)
    }

    @Test
    fun right_to_left_the_icon_is_at_the_right_and_the_remove_button_at_the_left() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column {
                        PantrixChip("Kotlin", onClick = {}, leadingIcon = STAR, tagKey = "icon")
                        PantrixChip("Swift", onClick = {}, onRemove = {}, tagKey = "value")
                    }
                }
            }
        }
        val icon = bounds(chip("icon"))
        val kotlin = bounds(onNodeWithText("Kotlin", useUnmergedTree = true))
        assertEquals(PADDING to BESIDE, kotlin.left - icon.left to icon.right - kotlin.right)
        assertEquals(icon.right - ICON_PADDING, bounds(iconOf("icon")).right, "where the icon ends")
        val value = bounds(chip("value"))
        val swift = bounds(onNodeWithText("Swift", useUnmergedTree = true))
        assertEquals(BESIDE to PADDING, swift.left - value.left to value.right - swift.right)
        assertEquals(value.left to value.left + BESIDE, bounds(remove("value")).run { left to right })
    }

    /** Words set beside a chip stand on the line its label stands on, whatever the chip reserves around itself. */
    @Test
    fun a_chip_s_baseline_is_its_label_s() = runComposeUiTest {
        setContent {
            TestTheme {
                Row {
                    PantrixText("Filters", Modifier.alignByBaseline(), style = PantrixTheme.typography.title)
                    PantrixChip("In stock", onClick = {}, modifier = Modifier.alignByBaseline(), tagKey = "in_stock")
                }
            }
        }
        val words = onNodeWithText("Filters")
        val label = onNodeWithText("In stock", useUnmergedTree = true)
        val wordsBaseline = bounds(words).top.value + words.textLayout().firstBaseline
        val labelBaseline = bounds(label).top.value + label.textLayout().firstBaseline
        val apart = abs(wordsBaseline - labelBaseline)
        assertTrue(apart <= ONE_PIXEL, "the words stand on $wordsBaseline, the label on $labelBaseline")
    }

    @Test
    fun a_call_s_own_style_changes_only_what_it_sets() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixChip("Kotlin", onClick = {}, style = ChipStyle(height = TALL), tagKey = "tall")
            }
        }
        val chip = bounds(chip("tall"))
        val label = bounds(onNodeWithText("Kotlin", useUnmergedTree = true))
        assertEquals(TALL, chip.height)
        assertEquals(PADDING to PADDING, label.left - chip.left to chip.right - label.right)
        assertNear(chip.top + (TALL - label.height) / 2, label.top, "the label's top")
    }

    /** The chip shows what is behind it, inside an edge in the colour of a control's boundary. */
    @Test
    fun a_chip_that_is_not_selected_has_an_edge_and_no_fill() = runComposeUiTest {
        setContent { OnAPage { SquareChip(label = "Kotlin", key = "plain") } }
        val pixels = pixelsOf("plain")
        val edge = MAGNIFIED.toInt()
        assertEquals(IntRect(0, 0, pixels.width, pixels.height), pixels.boundsOf(LIGHT.border), "the edge")
        assertClose(LIGHT.border, pixels[edge / 2, pixels.height / 2], "the edge at the start")
        assertClose(PAGE, pixels[edge * INSIDE, pixels.height / 2], "inside the edge")
        assertEquals(LIGHT.textPrimary, colorOfText("Kotlin"))
    }

    /** The edge is drawn inside the chip: the style's height is the chip's with its edge, and not without. */
    @Test
    fun the_edge_is_as_wide_as_the_style_says_and_inside_the_chip() = runComposeUiTest {
        setContent {
            OnAPage {
                SquareChip(label = "Kotlin", key = "thick", style = ChipStyle(borderWidth = THICK_EDGE))
            }
        }
        assertEquals(HEIGHT, bounds(chip("thick")).height)
        val pixels = pixelsOf("thick")
        val middle = pixels.height / 2
        val edge = (0 until pixels.width).takeWhile { pixels[it, middle].isCloseTo(LIGHT.border) }.size
        assertEquals((THICK_EDGE.value * MAGNIFIED).toInt(), edge)
    }

    /** Filled, with no edge, and with a tick: the fill alone would say it to those who can tell the colours apart. */
    @Test
    fun a_selected_filter_is_filled_and_shows_a_tick_before_its_label() = runComposeUiTest {
        setContent {
            OnAPage {
                Column {
                    SquareChip(label = "In stock", key = "on", selected = true)
                    SquareChip(label = "On sale", key = "off", selected = false)
                }
            }
        }
        val on = pixelsOf("on")
        val container = LIGHT.primary.container
        val content = LIGHT.primary.onContainer
        assertClose(container, on[0, on.height / 2], "the start of a selected chip, where an edge would be")
        assertClose(container, on[on.width - 1, on.height / 2], "its end")
        assertNull(on.boundsOf(LIGHT.border), "an edge around a selected chip")
        assertEquals(content, colorOfText("In stock"))
        // The tick is in the icon's place: the smaller room from the edge, and as large as the style's icon at most.
        val tick = assertNotNull(on.boundsOf(content, within = iconPlace(on)), "no tick on a selected chip")
        assertTrue(tick.width > ICON_PX / 2 && tick.height > ICON_PX / 3, "the tick is $tick")
        // A tick turns at the bottom, left of its middle, and leaves the middle of its box empty. A cross does neither.
        val box = iconPlace(on).topLeft
        assertClose(content, on[box + TICK_TURNS_AT], "where a tick turns")
        assertClose(container, on[box + IntOffset(ICON_PX / 2, ICON_PX / 2)], "the middle of the tick's box")
        // A chip that is not selected has no tick: nothing between its edge and its label, which starts nearer it.
        val off = pixelsOf("off")
        val edge = MAGNIFIED.toInt()
        val beforeTheLabel = IntRect(edge, edge, (PADDING.value * MAGNIFIED).toInt(), off.height - edge)
        assertNull(off.boundsOfAnythingBut(PAGE, within = beforeTheLabel), "a tick on a chip that is off")
        val labels = listOf("on" to "In stock", "off" to "On sale").map { (key, label) ->
            bounds(onNodeWithText(label, useUnmergedTree = true)).left - bounds(chip(key)).left
        }
        assertEquals(listOf(BESIDE, PADDING), labels)
    }

    /** The tick takes the icon's place and the label stays where it was: a chip with an icon is as wide on as off. */
    @Test
    fun a_selected_filter_shows_the_tick_in_place_of_its_icon() = runComposeUiTest {
        setContent {
            OnAPage {
                Column {
                    SquareChip(label = "Starred", key = "on", selected = true, icon = STAR)
                    SquareChip(label = "Starred", key = "off", selected = false, icon = STAR)
                }
            }
        }
        val on = pixelsOf("on")
        val off = pixelsOf("off")
        assertEquals(off.width to off.height, on.width to on.height)
        // The icon is quieter than the label, and the tick is the label's colour.
        val icon = assertNotNull(off.boundsOf(LIGHT.textSecondary, within = iconPlace(off)), "no icon on the chip")
        val tick = assertNotNull(on.boundsOf(LIGHT.primary.onContainer, within = iconPlace(on)), "no tick on the chip")
        assertTrue(icon.width > ICON_PX / 2 && tick.width > ICON_PX / 2, "the icon is $icon and the tick $tick")
        // A star reaches the top of its box and a tick does not: the two are not the same picture.
        assertTrue(tick.top > icon.top, "the tick is $tick and the icon $icon")
    }

    @Test
    fun a_disabled_chip_is_drawn_in_the_disabled_colours() = runComposeUiTest {
        setContent {
            OnAPage {
                Column {
                    SquareChip(label = "Kotlin", key = "plain", enabled = false, icon = STAR)
                    SquareChip(label = "In stock", key = "on", selected = true, enabled = false)
                }
            }
        }
        val plain = pixelsOf("plain")
        val middle = plain.height / 2
        // The theme's soft edge, as around a chip that can be pressed: the label and the icon say that this one cannot.
        assertClose(LIGHT.border, plain[1, middle], "the edge of a disabled chip")
        assertClose(PAGE, plain[MAGNIFIED.toInt() * INSIDE, middle], "inside a disabled chip")
        assertNotNull(plain.boundsOf(LIGHT.textDisabled, within = iconPlace(plain)), "no icon on a disabled chip")
        val on = pixelsOf("on")
        assertClose(LIGHT.disabledContainer, on[0, middle], "the fill of a disabled chip that is on")
        assertNotNull(on.boundsOf(LIGHT.disabledContent, within = iconPlace(on)), "no tick on a disabled chip")
        // A chip that is not selected has no fill: its label is a disabled text. A selected one's is on the disabled
        // fill, and is that fill's pair.
        assertEquals(LIGHT.textDisabled, colorOfText("Kotlin"), "the label of a disabled chip")
        assertEquals(LIGHT.disabledContent, colorOfText("In stock"), "the label of a disabled chip that is on")
    }

    /**
     * A chip that is not selected has no fill: its label is disabled text, its icon is drawn with its label, and its
     * edge is the theme's soft one, no sharper than around a chip that can be pressed. A selected one is the disabled
     * fill, and what is on it is that fill's pair. The built-in themes give the two colours one value, and
     * [TOLD_APART] tells them apart.
     */
    @Test
    fun a_disabled_chip_s_label_and_icon_follow_what_they_stand_on() = runComposeUiTest {
        setContent {
            OnAPage(colors = TOLD_APART) {
                Column {
                    SquareChip(label = "Kotlin", key = "plain", enabled = false, icon = STAR)
                    SquareChip(label = "In stock", key = "on", selected = true, enabled = false)
                }
            }
        }
        val plain = pixelsOf("plain")
        assertClose(TOLD_APART.border, plain[1, plain.height / 2], "the edge of a disabled chip")
        assertNotNull(plain.boundsOf(TOLD_APART.textDisabled, within = iconPlace(plain)), "an icon as its label is")
        assertNull(plain.boundsOf(TOLD_APART.disabledContent, within = iconPlace(plain)), "an icon as an edge is")
        val on = pixelsOf("on")
        assertClose(TOLD_APART.disabledContainer, on[0, on.height / 2], "the fill of a disabled chip that is on")
        assertNotNull(on.boundsOf(TOLD_APART.disabledContent, within = iconPlace(on)), "a tick on the disabled fill")
        assertEquals(TOLD_APART.textDisabled, colorOfText("Kotlin"))
        assertEquals(TOLD_APART.disabledContent, colorOfText("In stock"))
    }

    /**
     * The label is text, and reads at 4.5 to 1 in both themes. The edge is the theme's soft border, a quiet line around
     * a label that says what the chip is: it is held to being stronger than a divider's line, and not to the 3 to 1 of
     * a control that is nothing but its edge.
     */
    @Test
    fun the_label_reads_in_both_themes_and_the_edge_is_a_soft_line_stronger_than_a_divider() {
        listOf(PantrixColors.Light, PantrixColors.Dark).forEach { colors ->
            assertReads(colors.textPrimary, colors.surface, TEXT_CONTRAST, "the label on a surface")
            assertReads(colors.textSecondary, colors.surface, TEXT_CONTRAST, "the icon on a surface")
            assertReads(colors.primary.onContainer, colors.primary.container, TEXT_CONTRAST, "a selected chip's label")
            listOf("a surface" to colors.surface, "the background" to colors.background).forEach { (name, ground) ->
                val edge = contrastRatio(colors.border, ground)
                val line = contrastRatio(colors.divider, ground)
                assertTrue(edge > line, "the edge on $name is $edge to 1, and a divider's line $line")
            }
        }
    }

    @Test
    fun in_the_dark_theme_a_chip_takes_the_dark_set_s_colours() = runComposeUiTest {
        setContent {
            OnAPage(dark = true) {
                Column {
                    SquareChip(label = "Kotlin", key = "plain")
                    SquareChip(label = "In stock", key = "on", selected = true)
                }
            }
        }
        val dark = PantrixColors.Dark
        val plain = pixelsOf("plain")
        assertClose(dark.border, plain[1, plain.height / 2], "the edge")
        val on = pixelsOf("on")
        assertClose(dark.primary.container, on[0, on.height / 2], "the fill of a selected chip")
        val labels = listOf("Kotlin", "In stock").map { colorOfText(it) }
        assertEquals(listOf(dark.textPrimary, dark.primary.onContainer), labels)
    }

    /** The chip has Material's corners, and is no pill: a point near a corner is inside it. */
    @Test
    fun the_chip_has_material_s_corners() = runComposeUiTest {
        setContent {
            Column(Modifier.background(PAGE)) {
                TestTheme {
                    CompositionLocalProvider(LocalDensity provides Density(MAGNIFIED)) {
                        PantrixChip("In stock", selected = true, onSelectedChange = {}, tagKey = "filter")
                    }
                }
            }
        }
        val fill = LIGHT.primary.container
        val pixels = pixelsOf("filter")
        assertClose(PAGE, pixels[1, 1], "the corner")
        assertClose(fill, pixels[pixels.width / 2, 1], "the top")
        val nearTheCorner = pixels[NEAR_A_CORNER_X * MAGNIFIED.toInt(), NEAR_A_CORNER_Y * MAGNIFIED.toInt()]
        assertClose(fill, nearTheCorner, "near the corner")
    }

    /**
     * The ring of keyboard focus goes around the chip, a gap as wide as the ring away from it. The remove button's
     * goes around its cross, inside the chip, where the chip's shape does not cut it off.
     */
    @Test
    fun the_focus_ring_goes_around_the_chip_and_the_remove_button_s_around_its_cross() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                Box(Modifier.testTag("page").background(PAGE).padding(ROOM_FOR_A_RING)) {
                    PantrixChip("Kotlin", onClick = {}, onRemove = {}, tagKey = "kotlin")
                }
            }
        }

        fun ring(): IntRect? = onNodeWithTag("page").captureToImage().toPixelMap().boundsOf(LIGHT.focusRing)
        assertNull(ring(), "a ring around a chip without the focus")

        // The page starts where the root does, and a dp is a pixel: the chip's bounds are its pixels on the page.
        val chip = pixelsOf(bounds(chip("kotlin")))
        chip("kotlin").requestFocus()
        waitForIdle()
        assertEquals(chip.inflate(RING_REACH_PX), ring(), "the ring around the chip")

        chip("kotlin").performKeyInput { pressKey(Key.Tab) }
        waitForIdle()
        val cross = assertNotNull(ring(), "no ring around the remove button with the focus")
        val button = pixelsOf(bounds(remove("kotlin")))
        // A circle's outermost pixels are a part of its line each, and a shade of it: a pixel or two less is seen.
        val around = ICON_SIZE_PX + RING_REACH_PX * 2
        val seen = around - SOFT_EDGE * 2..around
        assertTrue(cross.width in seen && cross.height in seen, "the ring around the cross is $cross")
        // Around the middle of the button, to the half pixel that an outermost pixel seen on one side alone makes of
        // it, and whole: inside the chip, which cuts off what is drawn outside it.
        val across = cross.left + cross.right - button.left - button.right
        val down = cross.top + cross.bottom - button.top - button.bottom
        assertTrue(abs(across) <= SOFT_EDGE && abs(down) <= SOFT_EDGE, "the ring $cross is not around $button")
        // A round ring: half way between its top and its right side it is as far from the middle as at both of them.
        val page = onNodeWithTag("page").captureToImage().toPixelMap()
        val halfWayRound = button.center + IntOffset(RING_AT_HALF_A_QUARTER, -RING_AT_HALF_A_QUARTER)
        assertClose(LIGHT.focusRing, page[halfWayRound], "the ring half way round its first quarter")
        assertTrue(cross.top >= chip.top && cross.bottom <= chip.bottom && cross.right <= chip.right, "$cross in $chip")
    }

    /** A label in the type of labels: a button's, a tab's. */
    @Test
    fun the_label_is_set_in_the_label_type_on_one_line() = runComposeUiTest {
        lateinit var type: TextStyle
        setContent {
            TestTheme {
                type = PantrixTheme.typography.label
                PantrixChip("Kotlin", onClick = {}, tagKey = "kotlin")
            }
        }
        val input = onNodeWithText("Kotlin", useUnmergedTree = true).textLayout().layoutInput
        assertEquals(type.fontSize to type.fontWeight, input.style.fontSize to input.style.fontWeight)
        assertEquals(type.lineHeight to 1, input.style.lineHeight to input.maxLines)
    }

    /** A caller's own height comes before the style's, as it does for any component. */
    @Test
    fun a_chip_keeps_a_height_it_is_given() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixChip("Low", onClick = {}, modifier = Modifier.height(LOW), onRemove = {}, tagKey = "low")
                    PantrixChip("High", onClick = {}, modifier = Modifier.height(TALL), onRemove = {}, tagKey = "high")
                }
            }
        }
        listOf("low" to LOW, "high" to TALL).forEach { (key, height) ->
            assertEquals(height, bounds(chip(key)).height, "the height of the $key chip")
            assertEquals(height, bounds(remove(key)).height, "the height of the $key chip's remove button")
        }
    }

    /** A chip made lower than a line of its label keeps the middle of the line, and not its top alone. */
    @Test
    fun a_chip_lower_than_its_label_cuts_the_label_evenly_above_and_below() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixChip("Kotlin", onClick = {}, modifier = Modifier.height(TOO_LOW), tagKey = "low")
            }
        }
        val chip = bounds(chip("low"))
        val label = bounds(onNodeWithText("Kotlin", useUnmergedTree = true))
        assertEquals(TOO_LOW, chip.height)
        assertTrue(label.height > TOO_LOW, "the label is ${label.height} tall in a chip of $TOO_LOW")
        assertNear(chip.top - label.top, label.bottom - chip.bottom, "what is cut above and below")
    }

    /**
     * A chip squeezed to less than its icon and its remove button take has no room for its label at all. The two
     * keep to their ends, and nothing is asked to be less than nothing wide, which is a crash.
     */
    @Test
    fun a_chip_with_less_room_than_its_ends_need_keeps_its_icon_and_its_remove_button_in_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Box(Modifier.width(SQUEEZED)) {
                        PantrixChip("Kotlin", onClick = {}, leadingIcon = STAR, onRemove = {}, tagKey = "squeezed")
                    }
                    PantrixChip("Swift", {}, Modifier.width(NARROWER_THAN_ITS_END), onRemove = {}, tagKey = "least")
                }
            }
        }
        val chip = bounds(chip("squeezed"))
        assertEquals(SQUEEZED, chip.width)
        assertEquals(chip.left + ICON_PADDING, bounds(iconOf("squeezed")).left, "where the icon starts")
        assertEquals(chip.right - BESIDE to chip.right, bounds(remove("squeezed")).run { left to right })
        assertEquals(0.dp, bounds(onNodeWithText("Kotlin", useUnmergedTree = true)).width)
        // Narrower than the remove button itself, the chip is all button, with the cross in the middle of it.
        val least = bounds(chip("least"))
        assertEquals(NARROWER_THAN_ITS_END, least.width)
        assertEquals(least.left to least.right, bounds(remove("least")).run { left to right })
    }

    /** What a chip is drawn in is worked out from what it is told, and worked out again when that changes. */
    @Test
    fun the_colours_and_the_size_follow_what_the_chip_is_told() = runComposeUiTest {
        var selected by mutableStateOf(false)
        var enabled by mutableStateOf(true)
        var dark by mutableStateOf(false)
        var style by mutableStateOf(ChipStyle())
        setContent {
            OnAPage(dark = dark) {
                Column {
                    SquareChip(label = "In stock", key = "filter", selected, enabled = enabled, style = style)
                    SquareChip(label = "Share", key = "action", enabled = enabled, style = style)
                }
            }
        }

        fun fill(): Color = pixelsOf("filter").let { it[it.width / INSIDE, MAGNIFIED.toInt() * 2] }

        fun edge(): Color = pixelsOf("action").let { it[1, it.height / 2] }
        assertClose(PAGE, fill(), "the fill of a filter that is off")
        assertClose(LIGHT.border, edge(), "the edge of an action")

        selected = true
        waitForIdle()
        assertClose(LIGHT.primary.container, fill(), "the fill of a filter turned on")
        assertEquals(LIGHT.primary.onContainer, colorOfText("In stock"))

        enabled = false
        waitForIdle()
        assertClose(LIGHT.disabledContainer, fill(), "the fill of a filter turned off for good")
        assertClose(LIGHT.border, edge(), "the edge of a disabled action")
        assertEquals(LIGHT.textDisabled, colorOfText("Share"))

        // One thing at a time: a theme that changed with something else would be followed for the other's sake.
        enabled = true
        waitForIdle()
        assertClose(LIGHT.primary.container, fill(), "the fill of a filter that can be pressed again")
        dark = true
        waitForIdle()
        assertClose(PantrixColors.Dark.primary.container, fill(), "the fill in the dark theme")
        assertEquals(PantrixColors.Dark.textPrimary, colorOfText("Share"))

        style = ChipStyle(height = TALL)
        waitForIdle()
        assertEquals(TALL to TALL, bounds(chip("filter")).height to bounds(chip("action")).height)
    }

    /**
     * A press darkens the chip, inside its shape: a corner the shape cuts off stays as it was. A press on the remove
     * button darkens the button alone, inside its round, and not the chip.
     */
    @Test
    fun a_press_is_drawn_inside_the_chip_s_shape_and_the_remove_button_s_inside_its_round() = runComposeUiTest {
        setKeyboardContent {
            OnAPage { PantrixChip("Kotlin", onClick = {}, onRemove = {}, tagKey = "kotlin") }
        }
        val pixel = MAGNIFIED.toInt()
        val atRest = pixelsOf("kotlin")
        val button = (atRest.width - BESIDE.value * MAGNIFIED).toInt()
        // Between the edge and the label; in the button's round, above its cross and above the ring the focus draws
        // around the cross; and in the button's corner, outside its round.
        val beforeTheLabel = IntOffset(pixel * INSIDE, atRest.height / 2)
        val inTheRound = IntOffset(button + (atRest.width - button) / 2, pixel + pixel / 2)
        val inTheCorner = IntOffset(button + pixel, pixel * 2)
        listOf(beforeTheLabel, inTheRound, inTheCorner).forEach { assertClose(PAGE, atRest[it], "the chip at rest") }

        onNodeWithText("Kotlin", useUnmergedTree = true).performTouchInput { down(center) }
        waitForIdle()
        val pressed = pixelsOf("kotlin")
        assertFalse(pressed[beforeTheLabel].isCloseTo(PAGE), "a pressed chip is as it was")
        // A press gives the chip the focus where a test runs, and its ring goes around the corner: the pixel is between
        // the two, outside the chip's round corner and inside the ring's.
        assertClose(PAGE, pressed[OFF_THE_CORNER, OFF_THE_CORNER], "the corner of a pressed chip, outside its shape")
        onNodeWithText("Kotlin", useUnmergedTree = true).performTouchInput { up() }
        waitForIdle()

        remove("kotlin").performTouchInput { down(center) }
        waitForIdle()
        val removing = pixelsOf("kotlin")
        assertFalse(removing[inTheRound].isCloseTo(PAGE), "a pressed remove button is as it was")
        assertFalse(removing[inTheRound].isCloseTo(LIGHT.focusRing), "the ring is where the press was looked for")
        assertClose(PAGE, removing[inTheCorner], "the button's corner, outside its round")
        assertClose(PAGE, removing[beforeTheLabel], "the chip beside a pressed remove button")
        remove("kotlin").performTouchInput { up() }
    }

    /** The cross is drawn in the quieter colour an icon has, in the middle of the button, as large as an icon. */
    @Test
    fun the_remove_button_shows_a_cross_in_its_middle() = runComposeUiTest {
        setContent {
            OnAPage { SquareChip(label = "Kotlin", key = "kotlin", removable = true) }
        }
        val pixels = pixelsOf("kotlin")
        val edge = MAGNIFIED.toInt()
        val button = (pixels.width - BESIDE.value * MAGNIFIED).toInt()
        val inTheButton = IntRect(button, edge, pixels.width - edge, pixels.height - edge)
        val middle = IntOffset(button + (pixels.width - button) / 2, pixels.height / 2)
        val cross = assertNotNull(pixels.boundsOf(LIGHT.textSecondary, within = inTheButton), "no cross in the button")
        // Its two lines cross in the middle of the button, which a tick's do not.
        assertClose(LIGHT.textSecondary, pixels[middle], "the middle of the button")
        assertEquals(middle, cross.center)
        // A cross of 12 of an icon's 24 units, with a line 2 wide: seven twelfths of the icon, each way.
        val across = ICON_PX * CROSS_SHARE
        assertTrue(abs(cross.width - across) <= SOFT_EDGE * 2 && abs(cross.height - across) <= SOFT_EDGE * 2, "$cross")
    }

    /** An edge follows the chip's shape: a chip that is not selected has corners too. */
    @Test
    fun the_edge_follows_the_chip_s_shape() = runComposeUiTest {
        setContent {
            Column(Modifier.background(PAGE)) {
                TestTheme {
                    CompositionLocalProvider(LocalDensity provides Density(MAGNIFIED)) {
                        PantrixChip("In stock", onClick = {}, tagKey = "action")
                    }
                }
            }
        }
        val pixels = pixelsOf("action")
        assertClose(PAGE, pixels[1, 1], "the corner")
        assertClose(LIGHT.border, pixels[pixels.width / 2, 1], "the top edge")
        assertClose(LIGHT.border, pixels[1, pixels.height / 2], "the edge at the start")
        // And on the corner's own curve, half way round it: the middle of the edge is half its width inside.
        val radius = CORNER * MAGNIFIED
        val onTheCurve = (radius - (radius - MAGNIFIED / 2) / sqrt(2f)).toInt()
        assertClose(LIGHT.border, pixels[onTheCurve, onTheCurve], "the edge on the corner's curve")
    }

    private fun ComposeUiTest.chip(key: String): SemanticsNodeInteraction = onNodeWithTag("Chip_$key")

    private fun ComposeUiTest.remove(key: String): SemanticsNodeInteraction = onNodeWithTag("ChipRemove_$key")

    /** The leading icon of the chip [key]: the one thing in it a screen reader passes over. */
    private fun ComposeUiTest.iconOf(key: String): SemanticsNodeInteraction =
        onNodeWithTag("Chip_$key", useUnmergedTree = true).onChildren().filterToOne(hiddenFromScreenReaders)

    /** Where a node is, whether or not all of it shows. */
    private fun bounds(node: SemanticsNodeInteraction): DpRect = node.getUnclippedBoundsInRoot()

    /** The colour the label [text] is drawn in. */
    private fun ComposeUiTest.colorOfText(text: String): Color =
        onNodeWithText(text, useUnmergedTree = true).textLayout().layoutInput.style.color

    /** The colour at [at]. */
    private operator fun PixelMap.get(at: IntOffset): Color = this[at.x, at.y]

    /** The chip [key] as it is drawn, with what is behind its corners. */
    private fun ComposeUiTest.pixelsOf(key: String): PixelMap = chip(key).captureToImage().toPixelMap()

    /** [bounds] in pixels, where a dp is one. */
    private fun pixelsOf(bounds: DpRect): IntRect = bounds.run {
        IntRect(left.value.toInt(), top.value.toInt(), right.value.toInt(), bottom.value.toInt())
    }

    /**
     * The chip [key] is [height] tall, and its label has [before] to the chip's start and [after] to its end: the
     * room to the edge, or an icon's place.
     */
    private fun ComposeUiTest.assertRoom(
        key: String,
        label: String,
        height: Dp,
        before: Dp,
        after: Dp
    ) {
        val chip = bounds(chip(key))
        val text = bounds(onNodeWithText(label, useUnmergedTree = true))
        assertEquals(height, chip.height, "the height of $key")
        assertEquals(before to after, text.left - chip.left to chip.right - text.right, "the room beside $key's label")
        assertNear(chip.top + (chip.height - text.height) / 2, text.top, "the label's top in $key")
    }

    private fun assertNear(
        expected: Dp,
        actual: Dp,
        what: String
    ) {
        assertTrue(abs(expected.value - actual.value) <= ONE_PIXEL, "$what is $actual, not $expected")
    }

    /** [foreground] stands out from [fill] by [ratio] to 1 at the least, as WCAG measures it. */
    private fun assertReads(
        foreground: Color,
        fill: Color,
        ratio: Float,
        what: String
    ) {
        assertTrue(contrastRatio(foreground, fill) >= ratio, "$what is ${contrastRatio(foreground, fill)} to 1")
    }

    /**
     * A chip's label is a text Android lays out its own way: a size in sp goes through a table where fonts are scaled
     * up, and a line that is cut says whether it was given an ellipsis. A label too long ends in an ellipsis beside a
     * whole remove button, and the chip is as tall as its label at the font scales a user can set.
     */
    @Test
    @Config(qualifiers = QUALIFIERS)
    fun a_label_too_long_for_its_chip_ends_in_an_ellipsis_and_the_remove_button_stays_whole() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false) {
                Box(Modifier.width(NARROW)) {
                    PantrixChip(LONG, onClick = {}, leadingIcon = PantrixIcons.Star, onRemove = {}, tagKey = "long")
                }
            }
        }
        val chip = boundsOf("Chip_long")
        val button = boundsOf("ChipRemove_long")
        val label = onNodeWithText(LONG, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals(NARROW, chip.width)
        assertEquals(DpRect(chip.right - BESIDE, chip.top, chip.right, chip.bottom), button)
        assertEquals(chip.left + BESIDE to button.left, label.left to label.right)
        val laidOut = layoutOf(LONG)
        assertEquals(1, laidOut.lineCount)
        assertTrue(laidOut.isLineEllipsized(0), "the label is cut and does not say so")
    }

    /** Over a scale of 1.03 Android turns sp into pixels by a table, and not by one factor. */
    @Test
    @Config(qualifiers = QUALIFIERS)
    fun the_chip_is_as_tall_as_its_label_at_every_font_scale() = runComposeUiTest {
        setContent {
            PantrixTheme(darkTheme = false) {
                Column {
                    FONT_SCALES.forEachIndexed { index, scale ->
                        CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = scale)) {
                            PantrixChip("Label $index", onClick = {}, onRemove = {}, tagKey = "scaled_$index")
                        }
                    }
                }
            }
        }
        val heights = FONT_SCALES.indices.map { index ->
            val chip = boundsOf("Chip_scaled_$index")
            val label = onNodeWithText("Label $index", useUnmergedTree = true).getUnclippedBoundsInRoot()
            val scale = FONT_SCALES[index]
            assertEquals(maxOf(HEIGHT, label.height), chip.height, "the height of the chip at a font scale of $scale")
            assertTrue(
                label.top >= chip.top && label.bottom <= chip.bottom,
                "at a font scale of $scale the label is $label in the chip $chip"
            )
            assertEquals(chip.height, boundsOf("ChipRemove_scaled_$index").height, "the remove button at $scale")
            chip.height
        }
        assertEquals(HEIGHT, heights.first(), "the chip as it is set")
        assertTrue(heights.last() > HEIGHT, "the chip is as tall at every font scale: $heights")
    }

    private fun ComposeUiTest.boundsOf(tag: String): DpRect = onNodeWithTag(tag).getUnclippedBoundsInRoot()

    /** The label [text] as it was laid out. */
    private fun ComposeUiTest.layoutOf(text: String): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        onNodeWithText(text, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.single()
    }
}

/** A filter that keeps its own value, in the chip `Chip_in_stock`. */
@Composable
private fun InStock() {
    var selected by remember { mutableStateOf(false) }
    PantrixChip(label = "In stock", selected = selected, onSelectedChange = { selected = it }, tagKey = "in_stock")
}

/**
 * A page in a colour no theme has, magnified so that an icon's lines cover whole pixels: what is behind a chip is
 * known, and what a chip draws is its own.
 */
@Composable
private fun OnAPage(
    dark: Boolean = false,
    colors: PantrixColors = if (dark) PantrixColors.Dark else PantrixColors.Light,
    content: @Composable () -> Unit
) {
    TestTheme(dark = dark, colors = colors) {
        CompositionLocalProvider(LocalDensity provides Density(MAGNIFIED)) {
            Box(Modifier.background(PAGE)) { content() }
        }
    }
}

/**
 * A chip with square corners, so that every pixel inside its bounds is its own: a filter when [selected] is given, and
 * a button otherwise, with a remove button when it is [removable].
 */
@Composable
private fun SquareChip(
    label: String,
    key: String,
    selected: Boolean? = null,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    removable: Boolean = false,
    style: ChipStyle = ChipStyle()
) {
    val square = style.merge(ChipStyle(shape = ShapeSpec.Fixed(RectangleShape)))
    val onRemove: (() -> Unit)? = if (removable) ({}) else null
    if (selected == null) {
        PantrixChip(label, {}, leadingIcon = icon, onRemove = onRemove, enabled = enabled, style = square, tagKey = key)
    } else {
        PantrixChip(label, selected, {}, leadingIcon = icon, enabled = enabled, style = square, tagKey = key)
    }
}

/**
 * The box a chip's leading icon is drawn in, in the pixels of a magnified Android chip: the smaller room in from its
 * start, in the middle of its height. The chip's edge is outside it.
 */
private fun iconPlace(pixels: PixelMap): IntRect {
    val left = (ICON_PADDING.value * MAGNIFIED).toInt()
    val top = (pixels.height - ICON_PX) / 2
    return IntRect(left, top, left + ICON_PX, top + ICON_PX)
}

private val CONTENT_DESCRIPTION = SemanticsProperties.ContentDescription
private val STAR = PantrixIcons.Star
private val LIGHT = PantrixColors.Light

/** A colour no theme has, behind the chips: a chip that is not selected shows it. */
private val PAGE = Color(0xFF00C853)

private val PADDING = 16.dp
private val ICON_PADDING = 8.dp
private const val ICON_SIZE_PX = 20
private val TOUCH_TARGET = 48.dp

/** What a pointer needs of a target at the least, as WCAG 2.2 has it (2.5.8). */
private val POINTER_TARGET = 24.dp

/** Just outside the visible chip, and inside its touch target. */
private val OUTSIDE = 6.dp

/** This far inside the remove button, in pixels: clear of its edge, and far from its cross. */
private const val NEAR_THE_EDGE = 3f

private const val LONG = "A label far too long for the room a narrow chip has for it"
private val NARROW = 160.dp
private val WIDE = 240.dp
private val TALL = 44.dp
private val LOW = 24.dp

/** Lower than a line of the label type is tall. */
private val TOO_LOW = 12.dp

/** Less than an Android chip's icon and its remove button take: two times 36dp. */
private val SQUEEZED = 56.dp
private val NARROWER_THAN_ITS_END = 24.dp

/** A type three times the size it is set in: larger than any a user can ask Android for. */
private const val LARGE_TYPE = 3f

/** How many pixels a dp is on the page the colours are read from. */
private const val MAGNIFIED = 4f

/** The icon on that page, in pixels. */
private const val ICON_PX = 80

/** Where a tick turns, in its box on the page: 10 units along and 17.5 down, of 24. */
private val TICK_TURNS_AT = IntOffset(33, 58)

/** The corner of an Android chip: the medium step of the shape scale. */
private const val CORNER = 8

/** What a cross takes of its icon, each way: 12 of the 24 units, and a line 2 wide. */
private const val CROSS_SHARE = 14f / 24f

/** A pixel on the corner's diagonal 9dp from the middle of its curve: past a corner of 8dp, short of a ring at 10. */
private const val OFF_THE_CORNER = 6

/** How many edges' width inside the chip is clear of its edge. */
private const val INSIDE = 3
private val THICK_EDGE = 3.dp

/** A point 2dp in and 4dp down: inside a corner of 8dp, and outside the round end of a chip 28dp tall or more. */
private const val NEAR_A_CORNER_X = 2
private const val NEAR_A_CORNER_Y = 4

/** How far the focus ring's outer side is from what it goes around: a 2dp gap and the 2dp ring. */
private const val RING_REACH_PX = 4
private val ROOM_FOR_A_RING = 8.dp

/**
 * The ring around the cross is 13 pixels from the cross's middle, and 2 wide: the pixel 9 along and 9 up from the one
 * after the middle is all in it, near half way round a quarter.
 */
private const val RING_AT_HALF_A_QUARTER = 9

/** What a round edge loses on each side, where its outermost pixels are not in the full colour. */
private const val SOFT_EDGE = 1

private const val ONE_PIXEL = 1f
private const val TEXT_CONTRAST = 4.5f

/** Material 3's chip: its height, and what an icon takes of it with the room on both of its sides. */
private val HEIGHT = 32.dp
private val BESIDE = 36.dp

/** The font scales a user can set: as set, under the one Android scales by a table from, over it, and the largest. */
private val FONT_SCALES = listOf(1f, 1.02f, 1.3f, 2f)

/** The window of the test, and the SDK Robolectric draws natively, as the screenshot tests have them. */
private const val QUALIFIERS = "w400dp-h800dp-mdpi"
