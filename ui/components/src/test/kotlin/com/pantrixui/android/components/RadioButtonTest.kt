package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.pantrixui.android.components.elements.radiobutton.PantrixRadioButton
import com.pantrixui.android.components.elements.radiobutton.RadioStyle
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.platform.HapticType
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.RecordingHaptics
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.advanceTimeByFrame
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A radio button is a ring and its label in one target: a press anywhere on the row asks for it, a screen reader hears
 * one thing with a name that says whether it is selected, and the ring stands on the first line of what it is the
 * ring of. It is drawn as large as its style says, round, in colours that say what it is.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class RadioButtonTest {
    @Test
    fun a_radio_button_says_what_it_is_and_whether_it_is_selected() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.selectableGroup()) {
                    PantrixRadioButton(selected = true, onClick = {}, tagKey = "on")
                    PantrixRadioButton(selected = false, onClick = {}, tagKey = "off")
                }
            }
        }
        onNodeWithTag("RadioButton_on")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            .assertIsSelected()
        onNodeWithTag("RadioButton_off")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            .assertIsNotSelected()
    }

    @Test
    fun a_press_selects_it_and_so_does_a_press_on_its_label() = runComposeUiTest {
        setContent { TestTheme { SortOrder() } }
        // One target, named by its label: the words are most of what a finger can hit.
        onNodeWithTag("RadioButton_oldest").assertIsNotSelected().assertTextEquals("Oldest first").performClick()
        onNodeWithTag("RadioButton_oldest").assertIsSelected()
        onNodeWithTag("RadioButton_newest").assertIsNotSelected()
        onNodeWithText("Newest first", useUnmergedTree = true).performClick()
        onNodeWithTag("RadioButton_newest").assertIsSelected()
        onNodeWithTag("RadioButton_oldest").assertIsNotSelected()
    }

    /** A radio button only asks. The selected one stays selected until the app chooses another. */
    @Test
    fun a_press_asks_and_changes_nothing_by_itself() = runComposeUiTest {
        var asked = 0
        setContent {
            TestTheme {
                Column {
                    PantrixRadioButton(selected = true, onClick = { asked++ }, tagKey = "on")
                    PantrixRadioButton(selected = false, onClick = { asked++ }, tagKey = "off")
                }
            }
        }
        onNodeWithTag("RadioButton_on").performClick()
        onNodeWithTag("RadioButton_off").performClick()
        assertEquals(2, asked)
        onNodeWithTag("RadioButton_on").assertIsSelected()
        onNodeWithTag("RadioButton_off").assertIsNotSelected()
    }

    /**
     * A radio button without a callback only shows what was chosen. It is still one thing with a name: a screen reader
     * that met a ring saying "selected" and, further on, a text saying what, would have to put the two together itself.
     */
    @Test
    fun a_read_only_radio_button_takes_no_press_and_still_says_its_name_and_its_state() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val haptics = RecordingHaptics()
        setContent {
            TestTheme(analytics = analytics, haptics = haptics) {
                PantrixRadioButton(selected = true, onClick = null, label = "Pro plan", tagKey = "plan")
            }
        }
        onNodeWithTag("RadioButton_plan")
            .assertHasNoClickAction()
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Focused))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            .assertIsSelected()
            .assertTextEquals("Pro plan")
            .performClick()
        onNodeWithTag("RadioButton_plan").assertIsSelected()
        assertTrue(
            analytics.events.isEmpty() && haptics.played.isEmpty(),
            "a read-only radio reported ${analytics.events} and played ${haptics.played}"
        )
    }

    @Test
    fun a_disabled_radio_button_says_so_and_cannot_be_selected() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val haptics = RecordingHaptics()
        var asked = 0
        setContent {
            TestTheme(analytics = analytics, haptics = haptics) {
                Column {
                    PantrixRadioButton(
                        selected = false,
                        onClick = { asked++ },
                        enabled = false,
                        label = "Team plan",
                        tagKey = "team"
                    )
                    // Nothing to press, and still disabled for whoever cannot see its colours.
                    PantrixRadioButton(selected = true, onClick = null, enabled = false, tagKey = "summary")
                }
            }
        }
        onNodeWithTag("RadioButton_team").assertIsNotEnabled().assertIsNotSelected().performClick()
        onNodeWithTag("RadioButton_summary").assertIsNotEnabled().assertIsSelected()
        assertEquals(0, asked)
        assertTrue(
            analytics.events.isEmpty() && haptics.played.isEmpty(),
            "a disabled radio reported ${analytics.events} and played ${haptics.played}"
        )
    }

    /** A radio button in a card of the app's own has no words beside it, and still has to say what it chooses. */
    @Test
    fun a_radio_button_without_a_label_takes_its_name_from_the_description() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixRadioButton(
                        selected = false,
                        onClick = {},
                        contentDescription = "Pay by card",
                        tagKey = "card"
                    )
                    PantrixRadioButton(
                        selected = true,
                        onClick = null,
                        contentDescription = "Pay by transfer",
                        tagKey = "transfer"
                    )
                }
            }
        }
        onNodeWithTag("RadioButton_card").assertContentDescriptionEquals("Pay by card")
        onNodeWithTag("RadioButton_transfer").assertContentDescriptionEquals("Pay by transfer")
    }

    /** An error that can be seen and not heard is no error state for whoever listens. */
    @Test
    fun an_error_is_announced_and_without_one_nothing_is() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixRadioButton(
                        selected = false,
                        onClick = {},
                        label = "Pay by card",
                        supportingText = "Choose how to pay",
                        error = true,
                        tagKey = "card"
                    )
                    PantrixRadioButton(selected = false, onClick = {}, tagKey = "fine")
                }
            }
        }
        onNodeWithTag("RadioButton_card")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Invalid input"))
            .assertTextEquals("Pay by card", "Choose how to pay")
        onNodeWithTag("RadioButton_fine").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
    }

    @Test
    fun a_selection_is_reported_by_the_radio_button_s_identity_and_felt() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val haptics = RecordingHaptics()
        setContent {
            TestTheme(analytics = analytics, haptics = haptics) {
                TestScope("Orders") { SortOrder() }
            }
        }
        onNodeWithTag("Orders.RadioButton_oldest").performClick()
        // Its tag and its screen, and never its label.
        assertEquals(
            listOf(
                PantrixUiEvent(
                    component = "RadioButton",
                    action = "select",
                    testTag = "Orders.RadioButton_oldest",
                    screen = "Orders"
                )
            ),
            analytics.events
        )
        assertEquals(listOf(HapticType.Selection), haptics.played)
    }

    @Test
    fun space_and_enter_select_a_radio_button_that_has_the_focus() = runComposeUiTest {
        setKeyboardContent { TestTheme { SortOrder() } }
        onNodeWithTag("RadioButton_oldest").requestFocus()
        onNodeWithTag("RadioButton_oldest").assertIsFocused().performKeyInput { pressKey(Key.Spacebar) }
        onNodeWithTag("RadioButton_oldest").assertIsSelected()
        onNodeWithTag("RadioButton_newest").requestFocus()
        onNodeWithTag("RadioButton_newest").assertIsFocused().performKeyInput { pressKey(Key.Enter) }
        onNodeWithTag("RadioButton_newest").assertIsSelected()
    }

    /**
     * The ring of keyboard focus goes around the radio button's ring, a gap as wide as itself away from it, as it goes
     * around a button. Around the whole row it would be a frame around a line of text.
     */
    @Test
    fun the_focus_ring_goes_around_the_ring_and_not_around_the_row() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setKeyboardContent {
            TestTheme {
                colors = PantrixTheme.colors
                OnASurface {
                    PantrixRadioButton(
                        selected = false,
                        onClick = {},
                        label = "A label, for the row to be wider than its ring",
                        tagKey = "focused"
                    )
                }
            }
        }
        val before = pixelsOf("focused")
        val ring = assertNotNull(before.ringBounds(colors), "the radio button's ring")
        assertNull(before.boundsOf(colors.focusRing), "a ring around a radio button without the focus")
        onNodeWithTag("RadioButton_focused").requestFocus()
        waitForIdle()
        val focused = pixelsOf("focused")
        assertNotNull(focused.boundsOf(colors.focusRing), "the ring around a radio button with the focus")
        // What is drawn where the ring is has grown by the gap and the focus ring, on every side.
        assertEquals(ring.inflate(RING_REACH_PX), focused.ringBounds(colors))
    }

    /**
     * The ring is 20dp, and a finger needs 48: the radio button takes that room in the layout, and a press in the
     * room beside the ring reaches it.
     */
    @Test
    fun a_radio_button_keeps_the_platform_s_touch_target_around_its_small_ring() = runComposeUiTest {
        var asked = 0
        setContent {
            TestTheme {
                Box(Modifier.testTag("room")) {
                    PantrixRadioButton(selected = false, onClick = { asked++ }, tagKey = "small")
                }
            }
        }
        val room = onNodeWithTag("room").getBoundsInRoot()
        assertEquals(TOUCH_TARGET to TOUCH_TARGET, room.width to room.height)
        onNodeWithTag("RadioButton_small").performTouchInput { click(Offset(center.x, -OUTSIDE.toPx())) }
        assertEquals(1, asked)
    }

    /**
     * The style's size is the ring's, its line included: 20dp on Android, as Material draws it. A line drawn half
     * outside the ring would make it 22.
     */
    @Test
    fun the_ring_is_as_large_as_its_style_says_with_its_line() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                OnASurface {
                    PantrixRadioButton(selected = false, onClick = {}, tagKey = "off")
                    PantrixRadioButton(selected = true, onClick = {}, tagKey = "on")
                    PantrixRadioButton(
                        selected = false,
                        onClick = {},
                        style = RadioStyle(size = BIG_RING),
                        tagKey = "big"
                    )
                }
            }
        }
        assertEquals(RING to RING, sizeOf(pixelsOf("off").boundsOfAnythingBut(colors.surface)))
        assertEquals(RING to RING, sizeOf(pixelsOf("on").boundsOfAnythingBut(colors.surface)))
        // A style of the call's own changes the ring, and nothing else of the radio button.
        assertEquals(BIG_RING_PX to BIG_RING_PX, sizeOf(pixelsOf("big").boundsOfAnythingBut(colors.surface)))
    }

    /** A radio button is a ring, as large as the preset says. */
    @Test
    fun the_ring_is_round_and_as_large_as_the_preset_has_it() = runComposeUiTest {
        setContent {
            TestTheme { OnASurface { PantrixRadioButton(selected = true, onClick = {}, tagKey = "ring") } }
        }
        val colors = PantrixColors.Light
        val pixels = onNodeWithTag("RadioButton_ring").captureToImage().toPixelMap()
        val ring = assertNotNull(pixels.boundsOfAnythingBut(colors.surface), "the ring")
        val size = RadioStyle.preset.size.value.toInt()
        assertEquals(size to size, ring.width to ring.height, "the ring's size")
        // In the corner of its bounds a circle has nothing, and its line runs through the middle of each side.
        assertClose(colors.surface, pixels[ring.left + 1, ring.top + 1], "the corner of its bounds")
        assertClose(colors.primary.color, pixels[ring.center.x, ring.top + 1], "the top of the ring")
        assertClose(colors.primary.color, pixels[ring.center.x, ring.center.y], "the dot")
    }

    @Test
    fun the_dot_of_a_selected_ring_sits_in_its_middle_as_large_as_its_style_says() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                OnASurface {
                    BigRadio(selected = false, key = "off")
                    BigRadio(selected = true, key = "on")
                }
            }
        }
        val off = pixelsOf("off")
        val empty = assertNotNull(off.boundsOfAnythingBut(colors.surface), "the ring that is not selected")
        assertClose(colors.borderStrong, off[empty.center.x, empty.top + 1], "the line of a ring that is not selected")
        assertNull(off.boundsOfAnythingBut(colors.surface, within = empty.inside()), "a dot in a ring not selected")
        assertNull(off.boundsOf(colors.primary.color), "the primary role in a ring that is not selected")
        val on = pixelsOf("on")
        val ring = assertNotNull(on.boundsOfAnythingBut(colors.surface), "the selected ring")
        val dot = assertNotNull(on.boundsOfAnythingBut(colors.surface, within = ring.inside()), "the dot")
        assertEquals(BIG_DOT_PX to BIG_DOT_PX, dot.width to dot.height)
        assertEquals(ring.center, dot.center, "the dot's middle, against the ring's")
        assertClose(colors.primary.color, on[dot.center.x, dot.center.y], "the dot")
        assertClose(colors.primary.color, on[ring.center.x, ring.top + 1], "the line of a selected ring")
        assertClose(colors.surface, on[ring.center.x, dot.top - 2], "between the line and the dot")
    }

    /**
     * The label is set in the theme's label type unless the radio button is given another, as a name in the code's
     * type, and the ring stands on its first line in that type too. A colour in the type given is the label's while
     * the radio button is enabled.
     */
    @Test
    fun the_label_is_set_in_the_type_given_and_the_ring_stands_on_its_first_line() = runComposeUiTest {
        var enabled by mutableStateOf(true)
        lateinit var colors: PantrixColors
        lateinit var code: TextStyle
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                code = PantrixTheme.typography.headline.copy(fontWeight = FontWeight.Bold, color = colors.primary.color)
                OnASurface {
                    PantrixRadioButton(
                        selected = false,
                        onClick = {},
                        enabled = enabled,
                        label = "claude-sonnet",
                        labelStyle = code,
                        tagKey = "code"
                    )
                    PantrixRadioButton(selected = false, onClick = {}, label = "Plain", tagKey = "plain")
                }
            }
        }

        fun drawn(label: String): TextStyle =
            onNodeWithText(label, useUnmergedTree = true).textLayout().layoutInput.style
        val name = drawn("claude-sonnet")
        assertEquals(code.fontSize to FontWeight.Bold, name.fontSize to name.fontWeight)
        assertNotEquals(code.fontSize, drawn("Plain").fontSize, "a radio button given no type")
        val row = onNodeWithTag("RadioButton_code").fetchSemanticsNode().boundsInRoot
        val ring = assertNotNull(pixelsOf("code").ringBounds(colors), "the ring of a label of large type")
        val firstLineMiddle = boundsOfText("claude-sonnet").top - row.top + boundsOfText("claude-sonnet").height / 2f
        assertEquals(firstLineMiddle, (ring.top + ring.bottom) / 2f, ONE_PIXEL, "the ring against the first line")
        assertEquals(colors.primary.color, colorOfText("claude-sonnet"), "the type's own colour, while it is enabled")
        enabled = false
        waitForIdle()
        assertEquals(colors.textDisabled, colorOfText("claude-sonnet"), "a disabled radio button's label")
    }

    /**
     * The ring belongs to the label's first line, as a bullet does. In the middle of the label and its supporting
     * text, or of a label that runs on to a second line, it would be the ring of neither.
     */
    @Test
    fun the_ring_stands_on_the_first_line_of_its_label() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                OnASurface {
                    PantrixRadioButton(selected = false, onClick = {}, label = "One line", tagKey = "one")
                    PantrixRadioButton(
                        selected = false,
                        onClick = {},
                        label = "Supported",
                        supportingText = "With a line of help under it",
                        tagKey = "supported"
                    )
                    PantrixRadioButton(
                        selected = false,
                        onClick = {},
                        label = "Two lines\nof label",
                        tagKey = "two"
                    )
                }
            }
        }
        val lineHeight = boundsOfText("One line").height
        val labels = listOf("one" to "One line", "supported" to "Supported", "two" to "Two lines\nof label")
        labels.forEach { (key, label) ->
            val row = onNodeWithTag("RadioButton_$key").fetchSemanticsNode().boundsInRoot
            val ring = assertNotNull(pixelsOf(key).ringBounds(colors), "the ring of $key")
            val ringMiddle = (ring.top + ring.bottom) / 2f
            val firstLineMiddle = boundsOfText(label).top - row.top + lineHeight / 2f
            assertEquals(firstLineMiddle, ringMiddle, ONE_PIXEL, "the middle of $key's ring, against its first line's")
        }
        // The help is there, under the label: the ring is not in the middle of the two.
        assertTrue(boundsOfText("With a line of help under it").top >= boundsOfText("Supported").bottom)
    }

    @Test
    fun right_to_left_the_ring_is_at_the_right_of_its_label() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    OnASurface {
                        PantrixRadioButton(selected = false, onClick = {}, label = "Newest first", tagKey = "rtl")
                    }
                }
            }
        }
        val row = onNodeWithTag("RadioButton_rtl").fetchSemanticsNode().boundsInRoot
        val ring = assertNotNull(pixelsOf("rtl").boundsOf(colors.borderStrong))
        val labelEnd = boundsOfText("Newest first").right - row.left
        assertTrue(ring.left > labelEnd, "the ring at $ring, the label ending at $labelEnd")
    }

    /** An error turns the ring, its dot and the message to the danger role, and leaves the label as it is. */
    @Test
    fun an_error_colours_the_ring_and_the_message() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                OnASurface {
                    BigRadio(selected = false, key = "off", error = true)
                    BigRadio(selected = true, key = "on", error = true)
                    PantrixRadioButton(
                        selected = false,
                        onClick = {},
                        label = "Pay by card",
                        supportingText = "Choose how to pay",
                        error = true,
                        tagKey = "message"
                    )
                }
            }
        }
        val off = pixelsOf("off")
        assertNotNull(off.boundsOf(colors.danger.color), "the line of a ring in error")
        assertNull(off.boundsOf(colors.borderStrong), "the border colour in a ring in error")
        val on = pixelsOf("on")
        val ring = assertNotNull(on.boundsOf(colors.danger.color), "the line of a selected ring in error")
        assertClose(colors.danger.color, on[ring.center.x, ring.center.y], "the dot of a ring in error")
        assertNull(on.boundsOf(colors.primary.color), "the primary role in a ring in error")
        assertEquals(colors.danger.color, colorOfText("Choose how to pay"), "the message")
        assertEquals(colors.textPrimary, colorOfText("Pay by card"), "the label")
    }

    /**
     * A radio button stands on a ground, which gives what it holds no colour: its press is drawn in the colour of
     * what marks a surface. [TOLD_APART] tells that colour from a text's.
     */
    @Test
    fun a_press_on_a_radio_button_is_drawn_in_the_colour_of_a_surface_s_marks() = runComposeUiTest {
        setContent {
            TestTheme(colors = TOLD_APART) {
                OnASurface { PantrixRadioButton(selected = false, onClick = {}, tagKey = "plan") }
            }
        }
        val pressed = TOLD_APART.onSurface.copy(alpha = PRESS_ALPHA).compositeOver(TOLD_APART.surface)
        assertNull(pixelsOf("plan").boundsOf(pressed), "a press on a radio button at rest")
        onNodeWithTag("RadioButton_plan").performTouchInput { down(center) }
        waitForIdle()
        assertNotNull(pixelsOf("plan").boundsOf(pressed), "no press in the colour of a surface's marks")
        onNodeWithTag("RadioButton_plan").performTouchInput { up() }
    }

    @Test
    fun a_disabled_radio_button_is_drawn_and_written_in_the_disabled_colours() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            // In `TOLD_APART`: the light theme gives the disabled content, the disabled text and an edge under a
            // pointer one colour.
            TestTheme(colors = TOLD_APART) {
                colors = PantrixTheme.colors
                OnASurface {
                    BigRadio(selected = true, key = "on", enabled = false)
                    BigRadio(selected = false, key = "off", enabled = false)
                    PantrixRadioButton(
                        selected = false,
                        onClick = {},
                        enabled = false,
                        label = "Team plan",
                        supportingText = "For five people or more",
                        tagKey = "labelled"
                    )
                }
            }
        }
        val on = pixelsOf("on")
        val ring = assertNotNull(on.boundsOf(colors.disabledContent), "the line of a disabled ring")
        assertClose(colors.disabledContent, on[ring.center.x, ring.center.y], "the dot of a disabled ring")
        assertNull(on.boundsOf(colors.primary.color), "the primary role in a disabled ring")
        assertNull(on.boundsOf(colors.textDisabled), "the disabled text's colour in a disabled ring")
        assertNull(on.boundsOf(colors.borderHover), "a pointed edge's colour in a disabled ring")
        // One that is not selected is the same colour: where the dot is says the rest.
        val off = pixelsOf("off")
        assertNotNull(off.boundsOf(colors.disabledContent), "the line of a disabled ring that is not selected")
        assertNull(off.boundsOf(colors.textDisabled), "the disabled text's colour in a ring that is not selected")
        assertNull(off.boundsOf(colors.borderHover), "a pointed edge's colour in a ring that is not selected")
        // Beside the ring, on whatever the radio button is put on: the text of what cannot be used.
        assertEquals(colors.textDisabled, colorOfText("Team plan"))
        assertEquals(colors.textDisabled, colorOfText("For five people or more"))
    }

    @Test
    fun the_supporting_text_is_under_the_label_quieter_than_it_and_read_with_it() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            // In `TOLD_APART`, which tells the secondary text from the neutral role.
            TestTheme(colors = TOLD_APART) {
                colors = PantrixTheme.colors
                PantrixRadioButton(
                    selected = false,
                    onClick = {},
                    label = "Standard",
                    supportingText = "Three to five working days",
                    tagKey = "standard"
                )
            }
        }
        onNodeWithTag("RadioButton_standard").assertTextEquals("Standard", "Three to five working days")
        assertEquals(colors.textPrimary, colorOfText("Standard"))
        assertEquals(colors.textSecondary, colorOfText("Three to five working days"))
        val label = boundsOfText("Standard")
        val help = boundsOfText("Three to five working days")
        assertTrue(help.top >= label.bottom && help.left == label.left, "the help at $help, the label at $label")
    }

    /**
     * A ring that is unselected lets its dot go and turns back to the colour of an empty ring, the two together. A
     * ring that turned at once would shrink a grey dot.
     */
    @Test
    fun unselecting_shrinks_the_dot_and_turns_the_ring_with_it() = runComposeUiTest {
        mainClock.autoAdvance = false
        var selected by mutableStateOf(true)
        lateinit var colors: PantrixColors
        setContent {
            TestTheme(motion = PantrixMotion()) {
                colors = PantrixTheme.colors
                OnASurface { BigRadio(selected = selected, key = "going") }
            }
        }
        settle()
        val before = pixelsOf("going")
        val ring = assertNotNull(before.boundsOfAnythingBut(colors.surface), "the selected ring")
        val full = assertNotNull(before.boundsOfAnythingBut(colors.surface, within = ring.inside()), "the dot")
        // Unselected from outside and not by a press, whose own highlight would lie over the ring while it changes.
        selected = false
        // A frame to take the new state up, one for the change to start in, and two of the change itself: about half
        // way, since it slows towards its end.
        repeat(MIDWAY_FRAMES) { advanceTimeByFrame() }
        val midway = pixelsOf("going")
        val dot = assertNotNull(midway.boundsOfAnythingBut(colors.surface, within = ring.inside()), "no dot half way")
        assertTrue(dot.width < full.width, "half way through, the dot is $dot: as large as it was, $full")
        val line = midway[ring.center.x, ring.top + 1]
        assertFalse(line.isCloseTo(colors.borderStrong), "half way through, the ring has turned already")
        assertFalse(line.isCloseTo(colors.primary.color), "half way through, the ring has not begun to turn")
        // The dot goes in its ring's colour, whatever that is on the way.
        assertClose(line, midway[ring.center.x, ring.center.y], "the dot, against its ring")
        advanceTimeBy(CHANGE_MILLIS * 2)
        val after = pixelsOf("going")
        assertNull(after.boundsOfAnythingBut(colors.surface, within = ring.inside()), "what is left of the dot")
        assertClose(colors.borderStrong, after[ring.center.x, ring.top + 1], "the line of the ring, unselected")
    }

    @Test
    fun under_reduced_motion_the_dot_is_there_and_gone_at_once() = runComposeUiTest {
        mainClock.autoAdvance = false
        var selected by mutableStateOf(false)
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                OnASurface { BigRadio(selected = selected, key = "still") }
            }
        }
        settle()
        selected = true
        settle()
        val on = pixelsOf("still")
        val ring = assertNotNull(on.boundsOfAnythingBut(colors.surface), "the ring")
        val dot = assertNotNull(on.boundsOfAnythingBut(colors.surface, within = ring.inside()), "the dot")
        assertEquals(BIG_DOT_PX, dot.width)
        assertClose(colors.primary.color, on[ring.center.x, ring.top + 1], "the line of the selected ring")
        selected = false
        settle()
        val off = pixelsOf("still")
        assertNull(off.boundsOfAnythingBut(colors.surface, within = ring.inside()), "what is left of the dot")
        assertClose(colors.borderStrong, off[ring.center.x, ring.top + 1], "the line of the ring, unselected")
    }

    /** Lets what was just set take place: a few frames, which is less than any change lasts. */
    private fun ComposeUiTest.settle() = repeat(SETTLE_FRAMES) { advanceTimeByFrame() }

    /** The radio button [key] as it is drawn: its row, with what is behind it. */
    private fun ComposeUiTest.pixelsOf(key: String): PixelMap =
        onNodeWithTag("RadioButton_$key").captureToImage().toPixelMap()

    /** Where the text [text] is, in the root. */
    private fun ComposeUiTest.boundsOfText(text: String): Rect =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    /** The colour the text [text] is drawn in. */
    private fun ComposeUiTest.colorOfText(text: String): Color =
        onNodeWithText(text, useUnmergedTree = true).textLayout().layoutInput.style.color

    private fun sizeOf(bounds: IntRect?): Pair<Int, Int>? = bounds?.let { it.width to it.height }

    /**
     * The middle of a big ring's bounds: where its dot is, or nothing. It is a square that stays clear of the ring's
     * line in its corners too, which a square just inside the line would not.
     */
    private fun IntRect.inside(): IntRect = deflate(BIG_RING_PX / 2 - BIG_DOT_PX / 2 - 2)

    /**
     * What is drawn where the ring is, at the start of a row in a left-to-right layout: the ring, and the focus ring
     * around it when there is one. It leaves the label out, which starts beyond it.
     */
    private fun PixelMap.ringBounds(colors: PantrixColors): IntRect? =
        boundsOfAnythingBut(colors.surface, within = IntRect(0, 0, RING_COLUMN_PX, height))
}

/** Two radio buttons that keep their own choice, in the rows `RadioButton_newest` and `RadioButton_oldest`. */
@Composable
private fun SortOrder() {
    var oldestFirst by remember { mutableStateOf(false) }
    Row(Modifier.selectableGroup()) {
        PantrixRadioButton(
            selected = !oldestFirst,
            onClick = { oldestFirst = false },
            label = "Newest first",
            tagKey = "newest"
        )
        PantrixRadioButton(
            selected = oldestFirst,
            onClick = { oldestFirst = true },
            label = "Oldest first",
            tagKey = "oldest"
        )
    }
}

/** A ring large and thick enough for its line and its dot to cover whole pixels, in the row `RadioButton_[key]`. */
@Composable
private fun BigRadio(
    selected: Boolean,
    key: String,
    enabled: Boolean = true,
    error: Boolean = false
) {
    PantrixRadioButton(
        selected = selected,
        onClick = {},
        enabled = enabled,
        error = error,
        style = RadioStyle(size = BIG_RING, dotSize = BIG_DOT, strokeWidth = BIG_STROKE),
        tagKey = key
    )
}

/** A column on the surface colour, so that what is behind a radio button is known. */
@Composable
private fun OnASurface(content: @Composable () -> Unit) {
    Column(Modifier.background(PantrixTheme.colors.surface)) { content() }
}

/** How much of its colour a press lays over what is pressed. */
private const val PRESS_ALPHA = 0.1f

/** The preset: Material 3's radio button, and its touch target. */
private const val RING = 20
private val TOUCH_TARGET = 48.dp

private val BIG_RING = 40.dp
private val BIG_DOT = 16.dp
private val BIG_STROKE = 4.dp
private const val BIG_RING_PX = 40
private const val BIG_DOT_PX = 16

/** As far as a ring and the focus ring around it reach from the start of a row: 4dp, the 20dp ring, and 4dp. */
private const val RING_COLUMN_PX = 28

/** How far the focus ring's outer side is from the radio button's ring: a 2dp gap and the 2dp ring. */
private const val RING_REACH_PX = 4

/** Just outside the visible radio button, and inside its touch target. */
private val OUTSIDE = 6.dp

/** The theme's fast duration, which the dot and the ring's colour take. */
private const val CHANGE_MILLIS = 100L
private const val MIDWAY_FRAMES = 4
private const val SETTLE_FRAMES = 3
private const val ONE_PIXEL = 1f
