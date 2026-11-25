package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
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
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.testing.RecordingAnalytics
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * A text field of a value and a callback shows what its caller holds and asks for each change: a change the caller
 * does not take is not shown, and one the caller puts right is shown as it was put. It is drawn and measured as the
 * field on a state is, keeps the same limit, counts and clears the same way, and shows a password as dots.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class TextFieldValueTest {
    @Test
    fun typing_asks_for_the_new_text_and_shows_what_comes_back() = runComposeUiTest {
        var text by mutableStateOf("")
        val asked = mutableListOf<String>()
        setContent {
            TestTheme {
                PantrixTextField(
                    value = text,
                    onValueChange = {
                        asked += it
                        text = it
                    },
                    label = "Name",
                    placeholder = "As it is on your card",
                    tagKey = "name"
                )
            }
        }
        // One field for a screen reader, named by its label, with its placeholder while it is empty.
        field("name").assert(hasText("Name")).assert(hasText("As it is on your card"))
        field("name").performTextInput("Ada")
        assertEquals("Ada", text)
        assertEquals(listOf("Ada"), asked)
        field("name").assert(hasText("Ada")).assert(hasText("Name")).assert(!hasText("As it is on your card"))
        // And what its caller sets without being asked.
        text = "Grace"
        field("name").assert(hasText("Grace"))
        assertEquals(listOf("Ada"), asked)
    }

    /** This is how the overload filters: the callback is the rule, and what it does not take is not on the screen. */
    @Test
    fun a_change_the_caller_does_not_take_is_not_shown() = runComposeUiTest {
        var digits by mutableStateOf("")
        setContent {
            TestTheme {
                PantrixTextField(
                    value = digits,
                    onValueChange = { if (it.all(Char::isDigit)) digits = it },
                    tagKey = "code"
                )
            }
        }
        field("code").performTextInput("12")
        field("code").performTextInput("a")
        field("code").performTextInput("3")
        assertEquals("123", digits)
        field("code").assert(hasText("123"))
    }

    @Test
    fun a_change_the_caller_puts_right_is_shown_as_it_was_put() = runComposeUiTest {
        var code by mutableStateOf("")
        setContent {
            TestTheme {
                PantrixTextField(value = code, onValueChange = { code = it.uppercase() }, tagKey = "code")
            }
        }
        field("code").performTextInput("tr")
        field("code").performTextInput("42")
        assertEquals("TR42", code)
        field("code").assert(hasText("TR42"))
    }

    /** The limit is kept before the caller is asked: its callback never sees a text typed past it. */
    @Test
    fun max_length_stops_typing_at_the_limit_and_turns_down_a_paste_that_does_not_fit() = runComposeUiTest {
        var code by mutableStateOf("")
        var pin by mutableStateOf("")
        val asked = mutableListOf<String>()
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(
                        value = code,
                        onValueChange = {
                            asked += it
                            code = it
                        },
                        maxLength = 5,
                        tagKey = "code"
                    )
                    PantrixTextField(value = pin, onValueChange = { pin = it }, maxLength = 5, tagKey = "pin")
                }
            }
        }
        field("code").performTextInput("12345")
        field("code").performTextInput("6")
        assertEquals("12345", code)
        assertEquals(listOf("12345"), asked)
        // Whole, and not cut to what fits.
        field("pin").performTextInput("123")
        field("pin").performTextInput("456")
        assertEquals("123", pin)
    }

    @Test
    fun a_value_over_the_limit_is_shown_and_can_still_be_shortened() = runComposeUiTest {
        var text by mutableStateOf("abcdefg")
        setContent {
            TestTheme { PantrixTextField(value = text, onValueChange = { text = it }, maxLength = 5, tagKey = "code") }
        }
        field("code").assert(hasText("abcdefg"))
        onNode(hasContentDescription("Characters entered: 7 of 5")).assertExists()
        field("code").performTextInputSelection(TextRange(text.length))
        field("code").performKeyInput { pressKey(Key.Backspace) }
        assertEquals("abcdef", text)
        field("code").performTextInput("x")
        assertEquals("abcdef", text)
    }

    @Test
    fun the_counter_counts_the_value_and_speaks_up_at_the_limit() = runComposeUiTest {
        var text by mutableStateOf("abc")
        setContent {
            TestTheme { PantrixTextField(value = text, onValueChange = { text = it }, maxLength = 5, tagKey = "code") }
        }
        field("code").assert(!hasText("3/5", substring = true))
        onNode(hasContentDescription("Characters entered: 3 of 5"))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.LiveRegion))
        field("code").performTextInput("de")
        onNode(hasContentDescription("Characters entered: 5 of 5"))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }

    @Test
    fun the_clear_button_asks_for_an_empty_text_and_leaves_the_caret_in_the_field() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        var query by mutableStateOf("last week's query")
        var other by mutableStateOf("")
        setContent {
            TestTheme(analytics = analytics) {
                Column {
                    PantrixTextField(
                        value = query,
                        onValueChange = { query = it },
                        showClearButton = true,
                        tagKey = "search"
                    )
                    PantrixTextField(value = other, onValueChange = { other = it }, tagKey = "other")
                }
            }
        }
        // The caret is somewhere else: the field that is cleared is not always the one being typed into.
        field("other").performClick()
        clear("search").assertHasClickAction().assert(hasContentDescription("Clear")).performClick()
        assertEquals("", query)
        field("search").assertIsFocused()
        clear("search").assertDoesNotExist()
        // Where the user went and what they did, and never what was typed.
        val first = analytics.events.take(2).map { it.testTag to it.action }
        assertEquals(listOf("TextField_other" to "focus", "TextField_search" to "clear"), first)
        assertEquals(setOf<Map<String, String>>(emptyMap()), analytics.events.map { it.props }.toSet())
    }

    @Test
    fun tab_skips_the_clear_button_and_moves_on_from_a_field_of_several_lines() = runComposeUiTest {
        var first by mutableStateOf("typed")
        var notes by mutableStateOf("one")
        var last by mutableStateOf("")
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(
                        value = first,
                        onValueChange = { first = it },
                        showClearButton = true,
                        tagKey = "first"
                    )
                    PantrixTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        singleLine = false,
                        tagKey = "notes"
                    )
                    PantrixTextField(value = last, onValueChange = { last = it }, tagKey = "last")
                }
            }
        }
        field("first").performClick()
        field("first").performKeyInput { pressKey(Key.Tab) }
        field("notes").assertIsFocused()
        // Foundation types a tab here, and a keyboard then has no way forward out of the field.
        field("notes").performKeyInput { pressKey(Key.Tab) }
        field("last").assertIsFocused()
        assertEquals("one", notes)
    }

    @Test
    fun a_press_on_the_label_puts_the_caret_in_the_box() = runComposeUiTest {
        setContent {
            TestTheme { PantrixTextField(value = "", onValueChange = {}, label = "Email", tagKey = "email") }
        }
        onNodeWithText("Email", useUnmergedTree = true).performClick()
        field("email").assertIsFocused()
    }

    @Test
    fun an_error_announces_its_message_and_a_field_with_no_label_is_named() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(
                        value = "ada@",
                        onValueChange = {},
                        supportingText = "Enter a valid email",
                        error = true,
                        tagKey = "email"
                    )
                    PantrixTextField(value = "", onValueChange = {}, error = true, tagKey = "silent")
                    PantrixTextField(
                        value = "",
                        onValueChange = {},
                        placeholder = "Search orders",
                        contentDescription = "Search orders",
                        tagKey = "search"
                    )
                }
            }
        }
        field("email").assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Enter a valid email"))
        field("silent").assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Invalid input"))
        // Named once: the placeholder says what the description does, and is left to the eye.
        field("search")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentDescription, listOf("Search orders")))
            .assert(!hasText("Search orders"))
    }

    @Test
    fun a_disabled_field_takes_no_focus_and_a_read_only_one_does() = runComposeUiTest {
        var other by mutableStateOf("")
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(value = other, onValueChange = { other = it }, tagKey = "other")
                    PantrixTextField(
                        value = "kept",
                        onValueChange = {},
                        enabled = false,
                        showClearButton = true,
                        tagKey = "disabled"
                    )
                    PantrixTextField(
                        value = "kept",
                        onValueChange = {},
                        readOnly = true,
                        showClearButton = true,
                        tagKey = "read_only"
                    )
                }
            }
        }
        field("disabled").assertIsNotEnabled()
        clear("disabled").assertDoesNotExist()
        clear("read_only").assertDoesNotExist()
        field("other").performClick()
        field("disabled").performClick()
        field("other").assertIsFocused()
        field("read_only").performClick()
        field("read_only").assertIsFocused()
    }

    @Test
    fun the_keyboard_s_action_key_runs_the_action_named_for_it() = runComposeUiTest {
        var searches = 0
        var others = 0
        setContent {
            TestTheme {
                PantrixTextField(
                    value = "orders",
                    onValueChange = {},
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { searches++ }, onDone = { others++ }),
                    tagKey = "search"
                )
            }
        }
        field("search").performImeAction()
        assertEquals(1 to 0, searches to others)
    }

    /** What is shown is a dot for each character. What is held, and what the count counts, is what was typed. */
    @Test
    fun a_password_is_shown_as_dots_and_held_as_typed() = runComposeUiTest {
        var password by mutableStateOf("")
        setContent {
            TestTheme {
                PantrixTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = "Password",
                    maxLength = 12,
                    visualTransformation = PasswordVisualTransformation(),
                    contentType = ContentType.Password,
                    tagKey = "password"
                )
            }
        }
        field("password").performTextInput("secret")
        assertEquals("secret", password)
        // The text on the screen is the dots. The field is marked as a password, which is what keeps a screen reader
        // from reading out the text it was given.
        val dots = AnnotatedString(DOT.toString().repeat(password.length))
        field("password")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, dots))
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.MaxTextLength, 12))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentType, ContentType.Password))
        onNode(hasContentDescription("Characters entered: 6 of 12")).assertExists()
    }

    /**
     * One line unless told otherwise, as the field on a state is, where Foundation's own field of a value starts with
     * several. A field of several lines is at least its least lines tall.
     */
    @Test
    fun the_field_holds_one_line_unless_told_and_several_lines_grow_the_box() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixTextField(value = "one line", onValueChange = {}, tagKey = "line")
                    PantrixTextField(
                        value = "several",
                        onValueChange = {},
                        singleLine = false,
                        minLines = 3,
                        tagKey = "notes"
                    )
                }
            }
        }
        val style = TextFieldStyle.preset
        field("line").assertHeightIsEqualTo(style.height).assertWidthIsEqualTo(style.minWidth)
        field("notes").assertHeightIsAtLeast(BODY_LINE * 2 + LEAST_LINE + style.verticalPadding * 2)
    }

    /**
     * The two overloads are one component: the same label, box, icon, clear button and help around the same text are
     * the same pixels, whichever text field is underneath.
     */
    @Test
    fun the_field_is_drawn_as_the_field_on_a_state_is() = runComposeUiTest {
        setContent {
            TestTheme {
                Column(Modifier.background(PantrixTheme.colors.background)) {
                    PantrixTextField(
                        state = rememberTextFieldState("Ada Lovelace"),
                        label = "Name",
                        supportingText = "As it is on your card",
                        leadingIcon = { PantrixIcon(PantrixIcons.Person, contentDescription = null) },
                        showClearButton = true,
                        maxLength = 40,
                        tagKey = "state"
                    )
                    PantrixTextField(
                        value = "Ada Lovelace",
                        onValueChange = {},
                        label = "Name",
                        supportingText = "As it is on your card",
                        leadingIcon = { PantrixIcon(PantrixIcons.Person, contentDescription = null) },
                        showClearButton = true,
                        maxLength = 40,
                        tagKey = "value"
                    )
                }
            }
        }
        assertSamePixels(pixelsOf("state"), pixelsOf("value"), "a field of a value and one on a state")
    }

    /** The border answers a pointer and the focus as the other overload's does: the box is the same box. */
    @Test
    fun the_border_answers_a_pointer_and_the_focus() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Column(Modifier.background(colors.background)) {
                    PantrixTextField(value = "", onValueChange = {}, tagKey = "name")
                }
            }
        }
        assertClose(colors.border, borderOf("name"), "the border at rest")
        field("name").performMouseInput { enter(center) }
        waitForIdle()
        assertClose(colors.borderHover, borderOf("name"), "the border under a pointer")
        field("name").performClick()
        assertClose(colors.primary.color, borderOf("name"), "the border with the focus")
    }

    @Test
    fun tags_come_from_the_key_inside_their_scope() = runComposeUiTest {
        setContent {
            TestTheme {
                TestScope("Profile") {
                    PantrixTextField(value = "ada", onValueChange = {}, showClearButton = true, tagKey = "email")
                }
            }
        }
        onNodeWithTag("Profile.TextField_email").assertExists()
        onNodeWithTag("Profile.TextFieldClear_email").assertExists()
    }

    /** The field [key]. */
    private fun ComposeUiTest.field(key: String): SemanticsNodeInteraction = onNodeWithTag("TextField_$key")

    /** The clear button of the field [key]. */
    private fun ComposeUiTest.clear(key: String): SemanticsNodeInteraction = onNodeWithTag("TextFieldClear_$key")

    /** The field [key] as it is drawn, with what is behind it. */
    private fun ComposeUiTest.pixelsOf(key: String): PixelMap = field(key).captureToImage().toPixelMap()

    /** The colour of the box's border, in the middle of the top edge of a field with nothing above its box. */
    private fun ComposeUiTest.borderOf(key: String) = pixelsOf(key).let { it[it.width / 2, 0] }
}

/** The character a password's letters are drawn as. */
private const val DOT = '•'

/** The body's line, and the least a font makes of the last line of several. */
private val BODY_LINE = 24.dp
private val LEAST_LINE = 16.dp
