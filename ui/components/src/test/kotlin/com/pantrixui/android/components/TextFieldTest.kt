package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.insert
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.foundation.a11y.PantrixModalLayer
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor
import com.pantrixui.android.foundation.token.density.PantrixDensity
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.foundation.token.shape.ShapeRole
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * A text field is a label, a box and what is under the box in one target: a press on any of it puts the caret in the
 * box, and a screen reader hears one field with a name. Its box is as tall and as wide as its platform's style says,
 * and its border says what state it is in: under a pointer, with the focus, in error, disabled. It can be cleared by
 * a button that leaves the caret in it, holds no more than its limit, and counts its characters in a sentence of
 * their own.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Suppress("LargeClass") // Every behaviour of the text field, its slots, its count, its help and its keys.
class TextFieldTest {
    /**
     * A field of one line given a handler and no named action is given Done, which the handler hears: the default
     * action never reaches one. A field of several lines keeps what it names, nothing, and so does one without a
     * handler, which the platform's own action serves.
     */
    @Test
    fun a_field_of_one_line_with_a_handler_and_no_named_action_is_given_done() = runComposeUiTest {
        var heard = 0
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(state = rememberTextFieldState(), onKeyboardAction = { heard++ }, tagKey = "query")
                    PantrixTextField(
                        state = rememberTextFieldState(),
                        lineLimits = TextFieldLineLimits.MultiLine(),
                        onKeyboardAction = { heard++ },
                        tagKey = "notes"
                    )
                    PantrixTextField(state = rememberTextFieldState(), tagKey = "plain")
                }
            }
        }

        fun action(key: String) =
            onNodeWithTag("TextField_$key").fetchSemanticsNode().config[SemanticsProperties.ImeAction]
        assertEquals(ImeAction.Done, action("query"))
        onNodeWithTag("TextField_query").performImeAction()
        assertEquals(1, heard, "the handler hears Done")
        assertEquals(ImeAction.Default, action("notes"), "a field of several lines")
        assertEquals(ImeAction.Default, action("plain"), "a field without a handler")
    }

    @Test
    fun typing_goes_into_the_state() = runComposeUiTest {
        val state = TextFieldState()
        setContent { TestTheme { PantrixTextField(state = state, label = "Email", tagKey = "email") } }
        field("email").performTextInput("ada@example.com")
        assertEquals("ada@example.com", state.text.toString())
    }

    @Test
    fun the_label_stays_and_the_placeholder_leaves_once_there_is_text() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTextField(
                    state = rememberTextFieldState(),
                    label = "Email",
                    placeholder = "name@example.com",
                    tagKey = "email"
                )
            }
        }
        // One field for a screen reader, named by its label.
        field("email").assert(hasText("Email")).assert(hasText("name@example.com"))
        field("email").performTextInput("a")
        field("email").assert(hasText("Email")).assert(!hasText("name@example.com"))
    }

    /** The label is part of the target: it is most of what a finger aims at in a field that is still empty. */
    @Test
    fun a_press_on_the_label_puts_the_caret_in_the_box() = runComposeUiTest {
        setContent {
            TestTheme { PantrixTextField(state = rememberTextFieldState(), label = "Email", tagKey = "email") }
        }
        onNodeWithText("Email", useUnmergedTree = true).performClick()
        field("email").assertIsFocused()
    }

    @Test
    fun a_field_with_no_label_is_named_by_its_content_description() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTextField(
                    state = rememberTextFieldState(),
                    placeholder = "Search orders",
                    contentDescription = "Search orders",
                    tagKey = "search"
                )
            }
        }
        field("search").assertContentDescriptionEquals("Search orders")
        // The placeholder goes with the first letter, and the name stays.
        field("search").performTextInput("a")
        field("search").assert(!hasText("Search orders")).assertContentDescriptionEquals("Search orders")
    }

    /**
     * A search field's placeholder and its name are the same words. Said as the name, they are not said again as
     * the placeholder. A placeholder that says something else is a hint, and is read.
     */
    @Test
    fun a_placeholder_that_repeats_the_field_s_name_is_not_read_twice() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(
                        state = rememberTextFieldState(),
                        placeholder = "Search orders",
                        contentDescription = "Search orders",
                        tagKey = "search"
                    )
                    PantrixTextField(
                        state = rememberTextFieldState(),
                        placeholder = "Order number or customer",
                        contentDescription = "Search orders",
                        tagKey = "hinted"
                    )
                }
            }
        }
        field("search").assertContentDescriptionEquals("Search orders").assert(!hasText("Search orders"))
        field("hinted").assertContentDescriptionEquals("Search orders").assert(hasText("Order number or customer"))
    }

    @Test
    fun max_length_stops_typing_at_the_limit_and_turns_down_a_paste_that_does_not_fit() = runComposeUiTest {
        val code = TextFieldState()
        val pin = TextFieldState()
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(state = code, maxLength = 5, tagKey = "code")
                    PantrixTextField(state = pin, maxLength = 5, tagKey = "pin")
                }
            }
        }
        field("code").performTextInput("12345")
        field("code").performTextInput("6")
        assertEquals("12345", code.text.toString())
        // Whole, and not cut to what fits: half of what was pasted is not what the user meant.
        field("pin").performTextInput("123")
        field("pin").performTextInput("456")
        assertEquals("123", pin.text.toString())
    }

    /**
     * Text set in code can be over the limit, and the user is the one who has to bring it back under: an edit that
     * makes it shorter is taken, though what is left is still too long.
     */
    @Test
    fun a_text_over_the_limit_can_still_be_shortened() = runComposeUiTest {
        val state = TextFieldState("abcdefg")
        setContent { TestTheme { PantrixTextField(state = state, maxLength = 5, tagKey = "code") } }
        field("code").performTextInputSelection(TextRange(state.text.length))
        field("code").performKeyInput { pressKey(Key.Backspace) }
        assertEquals("abcdef", state.text.toString())
        // And nothing that makes it longer, or leaves it as long, is.
        field("code").performTextInput("x")
        assertEquals("abcdef", state.text.toString())
    }

    /** The caller's rule first: the limit is on what the rule lets through, and not on what was typed. */
    @Test
    fun the_limit_applies_to_what_the_caller_s_rule_lets_through() = runComposeUiTest {
        val state = TextFieldState()
        setContent {
            TestTheme {
                PantrixTextField(state = state, maxLength = 3, inputTransformation = NoSpaces, tagKey = "code")
            }
        }
        field("code").performTextInput("1 2 3")
        assertEquals("123", state.text.toString())
        field("code").performTextInput("4")
        assertEquals("123", state.text.toString())
    }

    @Test
    fun the_counter_is_a_sentence_of_its_own_and_speaks_up_at_the_limit() = runComposeUiTest {
        setContent {
            TestTheme { PantrixTextField(state = rememberTextFieldState("abc"), maxLength = 5, tagKey = "code") }
        }
        // Not in the field's own node, where "3/5" would be read as part of what was typed.
        field("code").assert(!hasText("3/5", substring = true))
        onNode(hasContentDescription("Characters entered: 3 of 5"))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.LiveRegion))
        field("code").performTextInput("de")
        onNode(hasContentDescription("Characters entered: 5 of 5"))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }

    @Test
    fun the_counter_is_in_the_theme_s_language_and_can_be_left_out() = runComposeUiTest {
        val state = TextFieldState("abc")
        setContent {
            TestTheme(locale = PantrixLocale.Turkish) {
                Column {
                    PantrixTextField(state = rememberTextFieldState("abc"), maxLength = 5, tagKey = "counted")
                    PantrixTextField(state = state, maxLength = 5, showCharacterCount = false, tagKey = "silent")
                }
            }
        }
        onNode(hasContentDescription("Girilen karakter sayısı: 3, en fazla 5")).assertExists()
        onNodeWithText("3/5", useUnmergedTree = true).assertExists()
        // One counter for two fields: the second has none, and its limit holds all the same.
        field("silent").performTextInput("defg")
        assertEquals("abc", state.text.toString())
    }

    /** Typing is turned down at the limit, so only text set in code can pass it. The count then says so in red. */
    @Test
    fun text_set_in_code_can_pass_the_limit_and_the_count_shows_it() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                OnThePage(onColors = { colors = it }) {
                    PantrixTextField(state = rememberTextFieldState("abc"), maxLength = 5, tagKey = "within")
                    PantrixTextField(state = rememberTextFieldState("abcdefg"), maxLength = 5, tagKey = "over")
                }
            }
        }
        assertEquals(colors.textSecondary, colorOfText("3/5"))
        assertEquals(colors.danger.color, colorOfText("7/5"))
    }

    @Test
    fun the_clear_button_comes_with_text_and_empties_the_field() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val state = TextFieldState()
        setContent {
            TestTheme(analytics = analytics) {
                PantrixTextField(state = state, showClearButton = true, tagKey = "search")
            }
        }
        clear("search").assertDoesNotExist()
        field("search").performTextInput("pantrix")
        clear("search").assertHasClickAction().assert(hasContentDescription("Clear")).performClick()
        assertEquals("", state.text.toString())
        clear("search").assertDoesNotExist()
        // Where the user went and what they did, and never what they typed.
        assertEquals(listOf("focus", "clear"), analytics.events.map { it.action })
        assertEquals(setOf("TextField"), analytics.events.map { it.component }.toSet())
        assertEquals(setOf<String?>("TextField_search"), analytics.events.map { it.testTag }.toSet())
        assertEquals(listOf(emptyMap(), emptyMap()), analytics.events.map { it.props })
    }

    /**
     * Clearing is how a new text starts. A field that was cleared and left without the caret would need a second
     * press before the first letter.
     */
    @Test
    fun clearing_leaves_the_caret_in_the_field() = runComposeUiTest {
        val state = TextFieldState("last week's query")
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(state = state, showClearButton = true, tagKey = "search")
                    PantrixTextField(state = rememberTextFieldState(), tagKey = "other")
                }
            }
        }
        // The caret is somewhere else: the field that is cleared is not always the one being typed into.
        field("other").performClick()
        field("other").assertIsFocused()
        clear("search").performClick()
        assertEquals("", state.text.toString())
        field("search").assertIsFocused()
    }

    @Test
    fun tab_skips_the_clear_button() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(state = rememberTextFieldState(), showClearButton = true, tagKey = "first")
                    PantrixTextField(state = rememberTextFieldState(), tagKey = "second")
                }
            }
        }
        field("first").performTextInput("typed")
        clear("first").assertExists()
        field("first").performKeyInput { pressKey(Key.Tab) }
        field("second").assertIsFocused()
    }

    /**
     * Foundation types a tab in a field of several lines, and a keyboard then has no way forward out of the field.
     * Tab moves the focus on, as it does from a field of one line and out of a text area in a browser.
     */
    @Test
    fun tab_moves_the_focus_on_from_a_field_of_several_lines() = runComposeUiTest {
        val notes = TextFieldState("one")
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(state = rememberTextFieldState(), tagKey = "before")
                    PantrixTextField(state = notes, lineLimits = TextFieldLineLimits.MultiLine(), tagKey = "notes")
                    PantrixTextField(state = rememberTextFieldState(), tagKey = "after")
                }
            }
        }
        field("notes").performClick()
        field("notes").performKeyInput { pressKey(Key.Tab) }
        field("after").assertIsFocused()
        assertEquals("one", notes.text.toString())
        // And back the way it came, which Foundation leaves to the focus already.
        field("after").performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        field("notes").assertIsFocused()
        field("notes").performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        field("before").assertIsFocused()
        assertEquals("one", notes.text.toString())
    }

    /**
     * The cross is small and the room around it is a finger's. It stands before the caller's own trailing icon, next
     * to the text it clears.
     */
    @Test
    fun the_clear_button_has_a_finger_s_room_and_stands_before_the_trailing_icon() = runComposeUiTest {
        val state = TextFieldState("typed")
        setContent {
            TestTheme {
                PantrixTextField(
                    state = state,
                    trailingIcon = { PantrixIcon(PantrixIcons.Person, contentDescription = null, tagKey = "who") },
                    showClearButton = true,
                    tagKey = "name"
                )
            }
        }
        // The circle is in the middle of a slot of its own, at least a touch target wide, before the caller's slot.
        val slot = maxOf(ANDROID_SLOT, ANDROID_TOUCH_TARGET)
        clear("name")
            .assertWidthIsEqualTo(ANDROID_CLEAR)
            .assertHeightIsEqualTo(ANDROID_CLEAR)
            .assertLeftPositionInRootIsEqualTo(ANDROID_WIDTH - ANDROID_SLOT - slot + (slot - ANDROID_CLEAR) / 2)
            .assertTopPositionInRootIsEqualTo((ANDROID_HEIGHT - ANDROID_CLEAR) / 2)
        onNodeWithTag("Icon_who", useUnmergedTree = true)
            .assertLeftPositionInRootIsEqualTo(ANDROID_WIDTH - ANDROID_ICON_INSET - ANDROID_ICON)
        // A press beside the circle, in the room around it, still clears.
        clear("name").performTouchInput { click(BESIDE_THE_CROSS) }
        assertEquals("", state.text.toString())
    }

    @Test
    fun an_error_announces_the_message_that_says_what_to_put_right() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(
                        state = rememberTextFieldState(),
                        supportingText = "Enter a valid email",
                        error = true,
                        tagKey = "email"
                    )
                    PantrixTextField(state = rememberTextFieldState(), error = true, tagKey = "silent")
                    PantrixTextField(state = rememberTextFieldState(), supportingText = "Optional", tagKey = "fine")
                }
            }
        }
        field("email").assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Enter a valid email"))
        // An error with no message still says that something is wrong.
        field("silent").assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Invalid input"))
        field("fine").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error)).assert(hasText("Optional"))
    }

    @Test
    fun a_disabled_field_takes_no_focus_and_a_read_only_one_does() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(state = rememberTextFieldState(), tagKey = "other")
                    PantrixTextField(
                        state = rememberTextFieldState("kept"),
                        enabled = false,
                        showClearButton = true,
                        tagKey = "disabled"
                    )
                    PantrixTextField(
                        state = rememberTextFieldState("kept"),
                        readOnly = true,
                        showClearButton = true,
                        tagKey = "read_only"
                    )
                }
            }
        }
        field("disabled").assertIsNotEnabled()
        field("read_only").assert(SemanticsMatcher.expectValue(SemanticsProperties.IsEditable, false))
        // Neither can be changed, so neither offers to be cleared.
        clear("disabled").assertDoesNotExist()
        clear("read_only").assertDoesNotExist()
        field("other").performClick()
        field("disabled").performClick()
        field("other").assertIsFocused()
        // Read-only text can still be selected and copied, which takes the focus.
        field("read_only").performClick()
        field("read_only").assertIsFocused()
    }

    @Test
    fun the_limit_and_the_autofill_type_reach_the_platform() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTextField(
                    state = rememberTextFieldState(),
                    maxLength = 64,
                    contentType = ContentType.EmailAddress,
                    tagKey = "email"
                )
            }
        }
        field("email")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.MaxTextLength, 64))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentType, ContentType.EmailAddress))
    }

    @Test
    fun the_keyboard_action_reaches_the_handler() = runComposeUiTest {
        var actions = 0
        setContent {
            TestTheme {
                PantrixTextField(
                    state = rememberTextFieldState(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    onKeyboardAction = { actions++ },
                    tagKey = "search"
                )
            }
        }
        field("search").performImeAction()
        assertEquals(1, actions)
    }

    /** What is shown can differ from what is held: a phone number's prefix is drawn and never typed. */
    @Test
    fun an_output_transformation_changes_what_is_shown_and_not_the_text() = runComposeUiTest {
        val state = TextFieldState()
        setContent {
            TestTheme {
                PantrixTextField(state = state, outputTransformation = WithPrefix, tagKey = "phone")
            }
        }
        field("phone").performTextInput("555")
        field("phone").assert(hasText("+90 555"))
        assertEquals("555", state.text.toString())
    }

    /**
     * The box is exactly as tall and as wide as its style says. The padding above and below the text leaves a line of
     * the height, so the line never makes the box a pixel taller than the number a designer reads.
     */
    @Test
    fun a_field_of_one_line_is_as_tall_and_as_wide_as_its_style_says() = runComposeUiTest {
        setContent {
            TestTheme { PantrixTextField(state = rememberTextFieldState("Ada"), tagKey = "ada") }
        }
        val style = TextFieldStyle.preset
        field("ada").assertHeightIsEqualTo(style.height).assertWidthIsEqualTo(style.minWidth)
    }

    /**
     * A density scales the box, and the box that is drawn is the one the style says: on a compact screen the field
     * keeps the touch target around a box that is shorter than it.
     */
    @Test
    fun the_box_is_as_tall_as_its_style_says_at_every_density() = runComposeUiTest {
        val heights = mutableMapOf<String, Int>()
        setContent {
            Row(Modifier.background(Color.White)) {
                PantrixDensity.entries.forEach { density ->
                    TestTheme(density = density) {
                        val key = density.name.lowercase()
                        val height = PantrixTheme.style(TextFieldStyle).height
                        heights[key] = with(LocalDensity.current) { height.roundToPx() }
                        PantrixTextField(
                            state = rememberTextFieldState("Ada"),
                            modifier = Modifier.width(NARROW),
                            tagKey = key
                        )
                    }
                }
            }
        }
        assertEquals(PantrixDensity.entries.size, heights.size)
        // Every box at once: a line taller than what the padding leaves it shows at one density.
        assertEquals(heights, heights.mapValues { (key, _) -> pixelsOf(key).box().height })
    }

    /**
     * The height is a minimum. Text set twice as large makes the box taller, with the style's room still above and
     * below it: a large font scale never cuts the text, and never leaves it against the border.
     */
    @Test
    fun a_large_font_scale_makes_the_box_taller_and_keeps_the_room_around_the_text() = runComposeUiTest {
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(density = 1f, fontScale = 2f)) {
                TestTheme { PantrixTextField(state = rememberTextFieldState("Ada"), tagKey = "name") }
            }
        }
        val line = field("name").textLayout().size.height.dp
        assertTrue(line > ANDROID_HEIGHT - ANDROID_VERTICAL_PADDING * 2, "a line $line high fits the box as it is")
        field("name").assertHeightIsEqualTo(line + ANDROID_VERTICAL_PADDING * 2)
    }

    @Test
    fun a_call_s_own_style_changes_only_what_it_sets() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTextField(
                    state = rememberTextFieldState(),
                    style = TextFieldStyle(height = 64.dp, minWidth = 200.dp),
                    tagKey = "tall"
                )
            }
        }
        field("tall").assertHeightIsEqualTo(64.dp).assertWidthIsEqualTo(200.dp)
    }

    /**
     * The box says how wide the field is. A column would be as wide as its widest child, and a long message would
     * widen the field it is the message of.
     */
    @Test
    fun a_field_fills_the_width_it_is_given_and_a_long_message_wraps_inside_the_box() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.width(WIDE)) {
                    PantrixTextField(
                        state = rememberTextFieldState(),
                        modifier = Modifier.fillMaxWidth(),
                        tagKey = "wide"
                    )
                    PantrixTextField(
                        state = rememberTextFieldState(),
                        label = LONG_LABEL,
                        supportingText = LONG_MESSAGE,
                        error = true,
                        tagKey = "narrow"
                    )
                }
            }
        }
        field("wide").assertWidthIsEqualTo(WIDE)
        field("narrow").assertWidthIsEqualTo(ANDROID_WIDTH)
        assertTrue(onNodeWithText(LONG_LABEL, useUnmergedTree = true).textLayout().lineCount > 1, "the label wraps")
        assertTrue(onNodeWithText(LONG_MESSAGE, useUnmergedTree = true).textLayout().lineCount > 1, "the message wraps")
    }

    /**
     * In a row that scrolls sideways a field is offered any width, and takes its style's least: a field that grew to
     * what it was offered would have no end.
     */
    @Test
    fun a_field_that_is_offered_any_width_takes_its_style_s_least() = runComposeUiTest {
        setContent {
            TestTheme {
                Row(Modifier.horizontalScroll(rememberScrollState())) {
                    PantrixTextField(state = rememberTextFieldState(), tagKey = "empty")
                    PantrixTextField(
                        state = rememberTextFieldState(),
                        leadingIcon = { SlotIcon("lead") },
                        showClearButton = true,
                        tagKey = "search"
                    )
                }
            }
        }
        field("empty").assertWidthIsEqualTo(ANDROID_WIDTH)
        field("search").assertWidthIsEqualTo(ANDROID_WIDTH)
    }

    /**
     * An icon sits in a slot flush with the box's edge, its own padding from that edge, and the text beside a slot
     * starts what is left of the box's padding past the slot: as far from the icon as it is from the edge of a box
     * with no icon.
     */
    @Test
    fun an_icon_stands_in_a_slot_at_the_box_s_edge_and_the_text_starts_beside_it() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(state = rememberTextFieldState(), placeholder = "Plain", tagKey = "plain")
                    PantrixTextField(
                        state = rememberTextFieldState(),
                        placeholder = "Search",
                        leadingIcon = { SlotIcon("lead") },
                        trailingIcon = { SlotIcon("trail") },
                        tagKey = "search"
                    )
                }
            }
        }
        onNodeWithText("Plain", useUnmergedTree = true).assertLeftPositionInRootIsEqualTo(ANDROID_PADDING)
        onNodeWithTag("Icon_lead", useUnmergedTree = true)
            .assertLeftPositionInRootIsEqualTo(ANDROID_ICON_INSET)
            .assertTopPositionInRootIsEqualTo(ANDROID_HEIGHT + (ANDROID_HEIGHT - ANDROID_ICON) / 2)
        onNodeWithText("Search", useUnmergedTree = true).assertLeftPositionInRootIsEqualTo(ANDROID_TEXT_BESIDE_SLOT)
        onNodeWithTag("Icon_trail", useUnmergedTree = true)
            .assertLeftPositionInRootIsEqualTo(ANDROID_WIDTH - ANDROID_ICON_INSET - ANDROID_ICON)
        // A slot takes none of the box's height: the box is as tall with icons as without.
        field("search").assertHeightIsEqualTo(ANDROID_HEIGHT)
    }

    @Test
    fun the_leading_icon_is_at_the_right_of_a_right_to_left_box() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) {
                PantrixTextField(
                    state = rememberTextFieldState(),
                    placeholder = "بحث",
                    leadingIcon = { SlotIcon("lead") },
                    tagKey = "search"
                )
            }
        }
        onNodeWithTag("Icon_lead", useUnmergedTree = true)
            .assertLeftPositionInRootIsEqualTo(ANDROID_WIDTH - ANDROID_ICON_INSET - ANDROID_ICON)
        // The text starts at the slot's other side, and runs to the left from there.
        val placeholder = onNodeWithText("بحث", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertEquals(ANDROID_WIDTH - ANDROID_TEXT_BESIDE_SLOT, placeholder.right)
    }

    /**
     * Each paragraph reads in the direction of its own first letter, and stands on the layout's side: an address
     * typed into an Arabic form reads `ada@` and is at the right, beside its label.
     */
    @Test
    fun an_address_in_an_arabic_form_reads_from_the_left_and_stands_at_the_right() = runComposeUiTest {
        setContent {
            Column {
                TestTheme(locale = PantrixLocale.Arabic) {
                    OnThePage {
                        PantrixTextField(state = rememberTextFieldState("ada@example.com"), tagKey = "address")
                    }
                }
                TestTheme {
                    OnThePage { PantrixTextField(state = rememberTextFieldState("مرحبا"), tagKey = "greeting") }
                }
            }
        }
        assertEquals(ResolvedTextDirection.Ltr, field("address").textLayout().getParagraphDirection(0))
        val address = pixelsOf("address")
        val addressInk = address.ink()
        val end = address.width - ANDROID_PADDING.px
        assertTrue(addressInk.right >= end - GLYPH_SLACK_PX, "the address ends at $addressInk, short of $end")
        assertTrue(addressInk.left > address.width / 3, "the address starts at $addressInk")
        // And Arabic typed into an English form reads from the right, at the left.
        assertEquals(ResolvedTextDirection.Rtl, field("greeting").textLayout().getParagraphDirection(0))
        val greeting = pixelsOf("greeting")
        val greetingInk = greeting.ink()
        assertTrue(greetingInk.left <= ANDROID_PADDING.px + GLYPH_SLACK_PX, "the greeting starts at $greetingInk")
        assertTrue(greetingInk.right < greeting.width * 2 / 3, "the greeting ends at $greetingInk")
    }

    /**
     * The border is what shows the focus, in the primary role's colour and thicker, whether the focus came by a press
     * or by the keyboard.
     */
    @Test
    fun the_border_shows_the_focus_however_it_came() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                OnThePage(onColors = { colors = it }) {
                    PantrixTextField(state = rememberTextFieldState(), tagKey = "pressed")
                    PantrixTextField(state = rememberTextFieldState(), tagKey = "tabbed")
                }
            }
        }
        val primary = colors.primary.color
        pixelsOf("pressed").assertEdge(colors.border, THIN, colors.surface, "a field at rest")
        field("pressed").performClick()
        pixelsOf("pressed").assertEdge(primary, THICK, colors.surface, "a field that was pressed")
        field("pressed").performKeyInput { pressKey(Key.Tab) }
        field("tabbed").assertIsFocused()
        pixelsOf("tabbed").assertEdge(primary, THICK, colors.surface, "a field Tab came to")
        // The field the focus left is thin again. Its colour is not asked: a desktop's test leaves the pointer of
        // the press over it, and a phone's does not.
        val left = pixelsOf("pressed")
        assertTrue(!left[left.width / 2, 0].isCloseTo(primary), "the border of a field the focus left is still primary")
        assertClose(colors.surface, left[left.width / 2, THIN], "under the border of a field the focus left")
    }

    /**
     * Under a modal the focus stays where it was, to be there again when the modal closes, but the modal is where
     * the user is until then. So it is drawn as a field at rest, and without its caret: the field on a state, the one
     * of a value and a callback, and a field in error, whose edge at rest is still the danger role's.
     */
    @Test
    fun under_a_modal_the_field_with_the_focus_is_drawn_at_rest_and_without_its_caret() = runComposeUiTest {
        lateinit var colors: PantrixColors
        var modal by mutableStateOf(false)
        setContent {
            TestTheme {
                OnThePage(onColors = { colors = it }) {
                    PantrixTextField(state = rememberTextFieldState("Ada"), tagKey = "state")
                    PantrixTextField(value = "Ada", onValueChange = {}, tagKey = "value")
                    PantrixTextField(state = rememberTextFieldState("Ada"), error = true, tagKey = "wrong")
                    if (modal) PantrixModalLayer {}
                }
            }
        }
        val primary = colors.primary.color
        val danger = colors.danger.color
        // The colour of each field's focus, which its caret has too, and of its edge at rest.
        val looks = listOf(Triple("state", primary, colors.border), Triple("value", primary, colors.border)) +
            Triple("wrong", danger, danger)
        looks.forEach { (key, focus, rest) ->
            val tag = "TextField_$key"
            field(key).requestFocus()
            waitForIdle()
            pixelsOf(key).assertEdge(focus, THICK, colors.surface, "the field with the focus, $key")
            assertTrue(drawsInside(tag, focus, inset = PAST_THE_BORDER_PX), "no caret in the field, $key")

            modal = true
            waitForIdle()
            field(key).assertIsFocused()
            pixelsOf(key).assertEdge(rest, THIN, colors.surface, "the field under a modal, $key")
            assertFalse(drawsInside(tag, focus, inset = PAST_THE_BORDER_PX), "a caret under a modal, $key")

            modal = false
            waitForIdle()
            pixelsOf(key).assertEdge(focus, THICK, colors.surface, "the field once the modal has gone, $key")
            assertTrue(drawsInside(tag, focus, inset = PAST_THE_BORDER_PX), "no caret once it has gone, $key")
        }
    }

    /** A pointer over the box darkens its border: Foundation's text field reports no hover, so the box does. */
    @Test
    fun a_pointer_over_the_box_darkens_its_border() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                OnThePage(onColors = { colors = it }) {
                    PantrixTextField(state = rememberTextFieldState(), tagKey = "name")
                    PantrixTextField(state = rememberTextFieldState(), enabled = false, tagKey = "disabled")
                }
            }
        }
        pixelsOf("name").assertEdge(colors.border, THIN, colors.surface, "a field at rest")
        field("name").performMouseInput { enter(center) }
        waitForIdle()
        pixelsOf("name").assertEdge(colors.borderHover, THIN, colors.surface, "a field under a pointer")
        field("name").performMouseInput { exit() }
        waitForIdle()
        pixelsOf("name").assertEdge(colors.border, THIN, colors.surface, "a field the pointer left")
        // A field that cannot be typed into does not answer a pointer.
        field("disabled").performMouseInput { enter(center) }
        waitForIdle()
        // The theme's soft edge: the fill says the field is disabled, and its edge is no sharper than another's.
        pixelsOf("disabled").assertEdge(colors.border, THIN, colors.disabledContainer, "a disabled field")
    }

    /** A source the caller hoists hears what the field's own would: the pointer, and the focus. */
    @Test
    fun a_hoisted_source_hears_the_pointer_and_the_focus() = runComposeUiTest {
        val source = MutableInteractionSource()
        val heard = mutableListOf<Interaction>()
        setContent {
            LaunchedEffect(source) { source.interactions.collect { heard += it } }
            TestTheme {
                PantrixTextField(state = rememberTextFieldState(), interactionSource = source, tagKey = "name")
            }
        }
        field("name").performMouseInput { enter(center) }
        field("name").requestFocus()
        waitForIdle()
        assertTrue(heard.any { it is HoverInteraction.Enter }, "the pointer was not heard in $heard")
        assertTrue(heard.any { it is FocusInteraction.Focus }, "the focus was not heard in $heard")
    }

    /**
     * In error, the border, the label and the message are in the danger role's colour, with the focus and without
     * it. The colour is the only thing that tells a message from help.
     */
    @Test
    fun an_error_turns_the_border_the_label_and_the_message_to_the_danger_role() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                OnThePage(onColors = { colors = it }) {
                    PantrixTextField(state = rememberTextFieldState(), error = true, tagKey = "bare")
                    PantrixTextField(
                        state = rememberTextFieldState(),
                        label = "Email",
                        supportingText = "Enter a valid email",
                        error = true,
                        tagKey = "email"
                    )
                    PantrixTextField(
                        state = rememberTextFieldState(),
                        label = "Name",
                        supportingText = "As it is on your card",
                        tagKey = "name"
                    )
                }
            }
        }
        val danger = colors.danger.color
        pixelsOf("bare").assertEdge(danger, THIN, colors.surface, "a field in error")
        field("bare").performClick()
        pixelsOf("bare").assertEdge(danger, THICK, colors.surface, "a field in error with the focus")
        assertEquals(danger, colorOfText("Email"))
        assertEquals(danger, colorOfText("Enter a valid email"))
        assertEquals(colors.textPrimary, colorOfText("Name"))
        assertEquals(colors.textSecondary, colorOfText("As it is on your card"))
    }

    @Test
    fun a_disabled_field_is_drawn_in_the_disabled_colours() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            // In `TOLD_APART`: the light theme gives the disabled content, the disabled text and an edge under a
            // pointer one colour, and the disabled fill a divider's.
            TestTheme(colors = TOLD_APART) {
                OnThePage(onColors = { colors = it }) {
                    PantrixTextField(
                        state = rememberTextFieldState("kept"),
                        enabled = false,
                        label = "Name",
                        supportingText = "Set by your organisation",
                        error = true,
                        tagKey = "name"
                    )
                    PantrixTextField(state = rememberTextFieldState(), enabled = false, tagKey = "bare")
                }
            }
        }
        // Disabled comes before the error: a field nobody can put right does not ask to be. The label and the help
        // stand outside the box and are disabled text; what was typed is on the box's disabled fill.
        assertEquals(colors.textDisabled, colorOfText("Name"))
        assertEquals(colors.textDisabled, colorOfText("Set by your organisation"))
        assertEquals(colors.disabledContent, field("name").textLayout().layoutInput.style.color)
        pixelsOf("bare").assertEdge(colors.border, THIN, colors.disabledContainer, "a disabled field")
    }

    /**
     * The label stands outside the box, on whatever the field is put on, so on a fill it takes the fill's content
     * colour. The typed text is on the box's own surface, and is the primary text colour.
     */
    @Test
    fun the_label_takes_the_colour_of_the_content_around_it() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Column(Modifier.background(colors.primary.color)) {
                    CompositionLocalProvider(LocalPantrixContentColor provides colors.primary.onColor) {
                        PantrixTextField(state = rememberTextFieldState("Ada"), label = "Name", tagKey = "name")
                    }
                }
            }
        }
        assertEquals(colors.primary.onColor, colorOfText("Name"))
        assertEquals(colors.textPrimary, field("name").textLayout().layoutInput.style.color)
    }

    /**
     * A box of several lines grows with its lines, and a style that asks for a pill is given one only for a field of
     * one line: a capsule's curve runs into the first line of several, so such a box takes the large corner.
     */
    @Test
    fun a_field_of_several_lines_grows_and_takes_a_corner_and_not_a_capsule() = runComposeUiTest {
        lateinit var colors: PantrixColors
        val pill = TextFieldStyle(shape = ShapeRole.Full)
        setContent {
            TestTheme {
                OnThePage(onColors = { colors = it }) {
                    PantrixTextField(state = rememberTextFieldState("one line"), style = pill, tagKey = "line")
                    PantrixTextField(
                        state = rememberTextFieldState("several"),
                        lineLimits = TextFieldLineLimits.MultiLine(minHeightInLines = 3),
                        style = pill,
                        tagKey = "notes"
                    )
                }
            }
        }
        field("notes").assertHeightIsAtLeast(THREE_LINES_AT_LEAST)
        // Just past a large corner along the top edge: a pill is still curving away there, and a corner has ended.
        assertClose(colors.background, pixelsOf("line")[PAST_A_LARGE_CORNER_PX, 0], "the top of a pill")
        assertClose(colors.border, pixelsOf("notes")[PAST_A_LARGE_CORNER_PX, 0], "the top of a box of several lines")
    }

    /** The cross is a picture of what the button says: a node of its own gave the button a second one on Android. */
    @Test
    fun the_clear_button_is_one_leaf_for_a_screen_reader() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixTextField(state = rememberTextFieldState("Ada"), showClearButton = true, tagKey = "name")
            }
        }
        assertTrue(clear("name").fetchSemanticsNode().config.isClearingSemantics, "the cross is left in the tree")
        clear("name").assertContentDescriptionEquals("Clear")
    }

    @Test
    fun tags_come_from_the_key_in_every_language() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) {
                TestScope("Profile") {
                    PantrixTextField(state = rememberTextFieldState("نص"), showClearButton = true, tagKey = "email")
                }
            }
        }
        onNodeWithTag("Profile.TextField_email").assertExists()
        onNodeWithTag("Profile.TextFieldClear_email").assertExists().assert(hasContentDescription("مسح"))
    }

    /**
     * In a field of several lines an icon and the clear button stand at the first line, where a field of one line has
     * them, and not in the middle of the box.
     */
    @Test
    fun the_icons_of_a_field_of_several_lines_stand_at_its_first_line() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(
                        state = rememberTextFieldState("One"),
                        leadingIcon = { SlotIcon("one") },
                        showClearButton = true,
                        tagKey = "one"
                    )
                    PantrixTextField(
                        state = rememberTextFieldState("One\nTwo\nThree\nFour"),
                        leadingIcon = { SlotIcon("four") },
                        showClearButton = true,
                        lineLimits = TextFieldLineLimits.MultiLine(),
                        tagKey = "four"
                    )
                }
            }
        }

        fun placeOf(tag: String, key: String): Dp =
            onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot().top -
                field(key).getUnclippedBoundsInRoot().top
        assertTrue(field("four").getUnclippedBoundsInRoot().height > field("one").getUnclippedBoundsInRoot().height)
        assertEquals(placeOf("Icon_one", "one"), placeOf("Icon_four", "four"), "the icon")
        assertEquals(placeOf("TextFieldClear_one", "one"), placeOf("TextFieldClear_four", "four"), "the clear button")
    }

    /** The field [key]. */
    private fun ComposeUiTest.field(key: String): SemanticsNodeInteraction = onNodeWithTag("TextField_$key")

    /** The clear button of the field [key]. */
    private fun ComposeUiTest.clear(key: String): SemanticsNodeInteraction = onNodeWithTag("TextFieldClear_$key")

    /** The field [key] as it is drawn, with what is behind it. */
    private fun ComposeUiTest.pixelsOf(key: String): PixelMap = field(key).captureToImage().toPixelMap()

    /** The colour the text [text] is drawn in. */
    private fun ComposeUiTest.colorOfText(text: String): Color =
        onNodeWithText(text, useUnmergedTree = true).textLayout().layoutInput.style.color

    /** A size in pixels, in a test where a dp is one. */
    private val Dp.px: Int get() = value.toInt()

    /**
     * Where the box is in a field with nothing above or below it: everything that is not what the field's first pixel
     * shows, which a round corner leaves to what is behind the field.
     */
    private fun PixelMap.box(): IntRect = assertNotNull(boundsOfAnythingBut(this[0, 0]), "no box is drawn")

    /**
     * Where the typed text is drawn in a field of one line with nothing above its box: what is not the box's fill,
     * in the rows around the box's middle and between the box's paddings, which leaves the round ends' border out.
     */
    private fun PixelMap.ink(): IntRect {
        val band = IntRect(
            left = ANDROID_PADDING.px,
            top = height / 2 - TEXT_BAND_PX,
            right = width - ANDROID_PADDING.px,
            bottom = height / 2 + TEXT_BAND_PX
        )
        return assertNotNull(boundsOfAnythingBut(this[width / 2, THICK], within = band), "no text is drawn")
    }

    /**
     * Down the middle of the top edge of a field with nothing above its box: a border [thickness] pixels thick in
     * [border], and [fill] under it.
     */
    private fun PixelMap.assertEdge(
        border: Color,
        thickness: Int,
        fill: Color,
        what: String
    ) {
        val x = width / 2
        (0 until thickness).forEach { y -> assertClose(border, this[x, y], "row $y of the border of $what") }
        assertClose(fill, this[x, thickness], "the fill under the border of $what")
    }
}

/** A column on the page's colour, so that what is behind a field is known. It hands out the theme's colours. */
@Composable
private fun OnThePage(
    onColors: (PantrixColors) -> Unit = {},
    content: @Composable () -> Unit
) {
    onColors(PantrixTheme.colors)
    Column(Modifier.background(PantrixTheme.colors.background)) { content() }
}

/** An icon at the size the platform's slot is made for, tagged `Icon_<key>`. */
@Composable
private fun SlotIcon(key: String) {
    PantrixIcon(
        imageVector = PantrixIcons.Search,
        contentDescription = null,
        size = PantrixTheme.style(TextFieldStyle).iconSize.toDp(),
        tagKey = key
    )
}

/** A rule of a caller's own: spaces are taken out of what is typed. */
private val NoSpaces = InputTransformation {
    val typed = asCharSequence().toString()
    if (' ' in typed) replace(0, length, typed.replace(" ", ""))
}

/** A country's prefix, drawn before the number and never part of it. */
private val WithPrefix = OutputTransformation { insert(0, "+90 ") }

/**
 * The Android preset, which the tests that measure a field are drawn in. What is expected is worked out from the
 * style's own values, so these tests hold where the layout puts things for any numbers, and `TextFieldStyleTest`
 * holds the numbers.
 */
private val ANDROID = TextFieldStyle.preset
private val ANDROID_WIDTH = ANDROID.minWidth
private val ANDROID_HEIGHT = ANDROID.height
private val ANDROID_PADDING = ANDROID.horizontalPadding
private val ANDROID_VERTICAL_PADDING = ANDROID.verticalPadding
private val ANDROID_ICON = ANDROID.iconSize.onOwnScale
private val ANDROID_ICON_INSET = ANDROID.iconPadding

/** A slot is the icon and its padding each way, and the text beside it starts where the box's own padding would. */
private val ANDROID_SLOT = ANDROID.iconSize.onOwnScale + ANDROID.iconPadding * 2
private val ANDROID_TEXT_BESIDE_SLOT = ANDROID_SLOT + ANDROID.horizontalPadding - ANDROID.iconPadding

/** The clear button's circle, and the platform's touch target, which its slot is at least as wide as. */
private val ANDROID_CLEAR = ANDROID.iconSize.onOwnScale + ANDROID.iconPadding
private val ANDROID_TOUCH_TARGET = PantrixPlatform.of().minTouchTarget

/** Outside the clear button's circle and inside the touch target around it. */
private val BESIDE_THE_CROSS = Offset(-4f, -4f)

/** A field narrow enough for three to stand in a row, and a parent wider than a field is by itself. */
private val NARROW = 120.dp
private val WIDE = 400.dp

/** Two lines of body text, the least a font can make of a third, and the box's padding above and below them. */
private val THREE_LINES_AT_LEAST = 24.dp * 2 + 16.dp + ANDROID.verticalPadding * 2

/** Two pixels past the large step of the shape scale, 12dp, along a box's top edge. */
private const val PAST_A_LARGE_CORNER_PX = 14

/** How far a glyph's ink can stand in from where its line starts. */
private const val GLYPH_SLACK_PX = 3

/** Half the band of rows a line of text is looked for in, around the box's middle. */
private const val TEXT_BAND_PX = 10

/** The border in pixels, at rest and with the focus, in a test where a dp is a pixel. */
private const val THIN = 1
private const val THICK = 2

/** Inside the box, clear of its border and of the soft pixels beside it. */
private const val PAST_THE_BORDER_PX = 5

private const val LONG_LABEL = "The address your organisation's administrator gave you when your account was made"
private const val LONG_MESSAGE = "This is not an address we can send to: it needs a name, an at sign and a domain"
