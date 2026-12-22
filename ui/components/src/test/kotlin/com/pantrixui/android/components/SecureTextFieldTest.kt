package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasContentDescription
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.inputs.securetextfield.PantrixSecureTextField
import com.pantrixui.android.components.inputs.securetextfield.forASecureField
import com.pantrixui.android.components.inputs.textfield.PantrixTextField
import com.pantrixui.android.components.inputs.textfield.TextFieldColors
import com.pantrixui.android.components.inputs.textfield.TextFieldStyle
import com.pantrixui.android.foundation.a11y.PantrixModalLayer
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * A secure text field keeps what is typed and draws dots for it. Its text cannot be copied or cut, and the platform is
 * told that it is a password. A button at the box's end shows the text and hides it again: a pointer's press on it
 * leaves the caret where it is, and a keyboard reaches it by Tab. It is the text field's box around another text
 * field, so it is drawn, sized and coloured as the text field is.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SecureTextFieldTest {
    /** A field given a handler and no named action is given Done, which the handler hears; without one, nothing. */
    @Test
    fun a_field_with_a_handler_and_no_named_action_is_given_done() = runComposeUiTest {
        var heard = 0
        setContent {
            TestTheme {
                Column {
                    PantrixSecureTextField(
                        state = rememberTextFieldState(),
                        onKeyboardAction = { heard++ },
                        tagKey = "pin"
                    )
                    PantrixSecureTextField(state = rememberTextFieldState(), tagKey = "plain")
                }
            }
        }

        fun action(key: String) =
            onNodeWithTag("SecureTextField_$key").fetchSemanticsNode().config[SemanticsProperties.ImeAction]
        assertEquals(ImeAction.Done, action("pin"))
        onNodeWithTag("SecureTextField_pin").performImeAction()
        assertEquals(1, heard, "the handler hears Done")
        assertEquals(ImeAction.Default, action("plain"), "a field without a handler")
    }

    @Test
    fun what_is_typed_is_kept_as_typed_and_drawn_as_dots() = runComposeUiTest {
        val state = TextFieldState()
        setContent {
            TestTheme {
                Column {
                    PantrixSecureTextField(state = state, label = "Password", tagKey = "password")
                    PantrixSecureTextField(
                        state = rememberTextFieldState("1234"),
                        textObfuscationCharacter = '*',
                        tagKey = "starred"
                    )
                }
            }
        }
        field("password").performTextInput("secret")
        // Where the platform shows the last character typed for a moment, the moment is over.
        advanceTimeBy(A_MOMENT_MS)
        assertEquals("secret", state.text.toString())
        assertEquals(DOT.repeat(6), drawn("password"))
        assertEquals("****", drawn("starred"))
    }

    /**
     * A screen reader does not read a password out, and a password manager offers to fill one, because the platform is
     * told what the field holds. What a text field offers once its text is selected, to copy it and to cut it, the
     * secure one does not.
     */
    @Test
    fun the_platform_is_told_the_field_holds_a_password_and_the_text_cannot_be_copied_or_cut() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixSecureTextField(state = rememberTextFieldState("secret"), tagKey = "password")
                    PantrixSecureTextField(
                        state = rememberTextFieldState("chosen"),
                        contentType = ContentType.NewPassword,
                        tagKey = "new"
                    )
                    PantrixTextField(state = rememberTextFieldState("plain"), tagKey = "plain")
                }
            }
        }
        field("password")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentType, ContentType.Password))
        // A caller's own word for what the field holds goes over Foundation's.
        field("new").assert(SemanticsMatcher.expectValue(SemanticsProperties.ContentType, ContentType.NewPassword))
        val plain = onNodeWithTag("TextField_plain")
        plain.performTextInputSelection(TextRange(0, "plain".length))
        plain
            .assert(SemanticsMatcher.keyIsDefined(SemanticsActions.CopyText))
            .assert(SemanticsMatcher.keyIsDefined(SemanticsActions.CutText))
        field("password").performTextInputSelection(TextRange(0, "secret".length))
        field("password")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsActions.CopyText))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsActions.CutText))
    }

    /**
     * Foundation's secure field hides its text where it is drawn, and gives accessibility services the text that was
     * typed, marked as a password. A platform's own password field gives them its dots, and so does this one while
     * its text is hidden: nothing that reads the tree is handed the password. What the platform fills the field in by
     * and saves stays the text.
     */
    @Test
    fun a_hidden_text_is_dots_to_what_reads_the_screen_and_the_text_to_what_fills_it_in() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixSecureTextField(state = rememberTextFieldState(), tagKey = "password")
                    PantrixSecureTextField(
                        state = rememberTextFieldState("shown"),
                        showRevealButton = false,
                        textObfuscationMode = TextObfuscationMode.Visible,
                        tagKey = "shown"
                    )
                }
            }
        }
        field("password").performTextInput("secret")
        field("password").assert(saysItsTextIs(DOT.repeat(6)))
        field("password").assert(SemanticsMatcher.expectValue(SemanticsProperties.InputText, AnnotatedString("secret")))
        // One more letter is one more dot: the dots follow the text.
        field("password").performTextInput("s")
        field("password").assert(saysItsTextIs(DOT.repeat(7)))
        // A text that is shown is on the screen for anyone to read, and is said as it is.
        reveal("password").performClick()
        field("password").assert(saysItsTextIs("secrets"))
        reveal("password").performClick()
        field("password").assert(saysItsTextIs(DOT.repeat(7)))
        field("shown").assert(saysItsTextIs("shown"))
    }

    @Test
    fun the_reveal_button_shows_the_text_and_hides_it_again() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        setContent {
            TestTheme(analytics = analytics) {
                PantrixSecureTextField(state = rememberTextFieldState("secret"), tagKey = "password")
            }
        }
        // The button's name says what a press does, so it changes with the text.
        reveal("password")
            .assertHasClickAction()
            .assert(hasContentDescription("Show password"))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
        reveal("password").performClick()
        assertEquals("secret", drawn("password"))
        reveal("password").assert(hasContentDescription("Hide password")).performClick()
        assertEquals(DOT.repeat(6), drawn("password"))
        reveal("password").assert(hasContentDescription("Show password"))
        // What was done and whether the text is shown, and never the text.
        assertEquals(listOf("toggle", "toggle"), analytics.events.map { it.action })
        assertEquals(
            listOf(mapOf("revealed" to "true"), mapOf("revealed" to "false")),
            analytics.events.map { it.props }
        )
        assertEquals(setOf("SecureTextField"), analytics.events.map { it.component }.toSet())
        assertEquals(setOf<String?>("SecureTextField_password"), analytics.events.map { it.testTag }.toSet())
    }

    /**
     * On the desktop and the web a pressed button takes the focus. This one changes only how the field's text is
     * drawn, so a press on it, with a finger or with a mouse, leaves the caret where it is: in its own field, or in
     * another.
     */
    @Test
    fun a_press_on_the_reveal_button_leaves_the_caret_where_it_is() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixSecureTextField(state = rememberTextFieldState("secret"), tagKey = "password")
                    PantrixTextField(state = rememberTextFieldState(), tagKey = "other")
                }
            }
        }
        field("password").performClick()
        field("password").assertIsFocused()
        reveal("password").performClick()
        field("password").assertIsFocused()
        assertEquals("secret", drawn("password"))
        reveal("password").performMouseInput { click() }
        field("password").assertIsFocused()
        assertEquals(DOT.repeat(6), drawn("password"))
        onNodeWithTag("TextField_other").performClick()
        reveal("password").performClick()
        onNodeWithTag("TextField_other").assertIsFocused()
    }

    /**
     * Nothing else a keyboard can do shows the text, so the button is a Tab stop of its own: after the field, past the
     * clear button, which is none. Enter presses it, and the focus stays on it for the press that hides the text
     * again.
     */
    @Test
    fun the_reveal_button_is_a_tab_stop_after_the_field_and_the_keyboard_presses_it() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                Column {
                    PantrixSecureTextField(
                        state = rememberTextFieldState("secret"),
                        showClearButton = true,
                        tagKey = "password"
                    )
                    PantrixTextField(state = rememberTextFieldState(), tagKey = "after")
                }
            }
        }
        field("password").performClick()
        field("password").performKeyInput { pressKey(Key.Tab) }
        reveal("password").assertIsFocused()
        reveal("password").performKeyInput { pressKey(Key.Enter) }
        assertEquals("secret", drawn("password"))
        reveal("password").assertIsFocused()
        reveal("password").performKeyInput { pressKey(Key.Enter) }
        assertEquals(DOT.repeat(6), drawn("password"))
        reveal("password").performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag("TextField_after").assertIsFocused()
        // And back the way it came: to the button, and then to the field.
        onNodeWithTag("TextField_after").performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        reveal("password").assertIsFocused()
        reveal("password").performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Tab) } }
        field("password").assertIsFocused()
    }

    /**
     * The keyboard's `Next` means the next field. After a secure field the next thing that can take the focus is the
     * button that shows its text: an action that stopped there would show the password at the next Enter. The action
     * goes past the button, whether it is the platform's own or the caller's handler runs it.
     */
    @Test
    fun the_keyboard_s_next_goes_past_the_button_to_the_next_field() = runComposeUiTest {
        var handled = 0
        setContent {
            TestTheme {
                Column {
                    PantrixSecureTextField(
                        state = rememberTextFieldState("secret"),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        tagKey = "current"
                    )
                    PantrixSecureTextField(
                        state = rememberTextFieldState("another"),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        onKeyboardAction = { performDefaultAction ->
                            handled++
                            performDefaultAction()
                        },
                        tagKey = "new"
                    )
                    PantrixTextField(state = rememberTextFieldState(), tagKey = "after")
                }
            }
        }
        field("current").performClick()
        field("current").performImeAction()
        field("new").assertIsFocused()
        field("new").performImeAction()
        onNodeWithTag("TextField_after").assertIsFocused()
        assertEquals(1, handled)
        assertEquals(DOT.repeat(6) to DOT.repeat(7), drawn("current") to drawn("new"))
    }

    /**
     * Whether a button can take the focus is the platform's to say: on a phone that is being touched it cannot, and
     * the keyboard's `Next` then goes from field to field. The button that shows the text is a button in this too.
     * Made to take the focus where no button does, it would be where `Next` lands.
     */
    @Test
    fun the_reveal_button_takes_the_focus_only_where_a_button_does() = runComposeUiTest {
        setContent {
            TestTheme {
                CompositionLocalProvider(LocalInputModeManager provides Touched) {
                    Column {
                        PantrixSecureTextField(state = rememberTextFieldState("secret"), tagKey = "password")
                        PantrixIconButton(
                            imageVector = PantrixIcons.Info,
                            contentDescription = "Why",
                            onClick = {},
                            tagKey = "why"
                        )
                    }
                }
            }
        }
        val button = onNodeWithTag("IconButton_why")
        button.requestFocus()
        val aButtonTakesIt = button.fetchSemanticsNode().config[SemanticsProperties.Focused]
        reveal("password").requestFocus()
        val theRevealButtonTakesIt = reveal("password").fetchSemanticsNode().config[SemanticsProperties.Focused]
        assertEquals(aButtonTakesIt, theRevealButtonTakesIt, "the button that shows the text, on a touched screen")
    }

    /** Under a modal a secure field with the focus is drawn at rest and has no caret, as every field there. */
    @Test
    fun under_a_modal_the_field_with_the_focus_is_drawn_at_rest_and_without_its_caret() = runComposeUiTest {
        lateinit var colors: PantrixColors
        var modal by mutableStateOf(false)
        setContent {
            TestTheme {
                OnThePage(onColors = { colors = it }) {
                    PantrixSecureTextField(state = rememberTextFieldState("secret"), tagKey = "password")
                    if (modal) PantrixModalLayer {}
                }
            }
        }
        val primary = colors.primary.color
        val tag = "SecureTextField_password"
        field("password").requestFocus()
        waitForIdle()
        assertTrue(drawsInside(tag, primary, inset = PAST_THE_BORDER_PX), "no caret in the field with the focus")

        modal = true
        waitForIdle()
        field("password").assertIsFocused()
        assertNull(pixelsOf("password").boundsOf(primary), "the focus's colour is drawn under a modal")
        assertFalse(drawsInside(tag, primary, inset = PAST_THE_BORDER_PX), "a caret under a modal")

        modal = false
        waitForIdle()
        assertTrue(drawsInside(tag, primary, inset = PAST_THE_BORDER_PX), "no caret once the modal has gone")
    }

    /** The keyboard's focus on the button shows as it does on any button: by the ring around it. */
    @Test
    fun the_reveal_button_shows_the_focus_ring_when_the_keyboard_reaches_it() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setKeyboardContent {
            TestTheme {
                OnThePage(onColors = { colors = it }) {
                    PantrixSecureTextField(state = rememberTextFieldState("secret"), tagKey = "password")
                }
            }
        }
        assertNull(pixelsOf("password").boundsOf(colors.focusRing), "a ring around a button without the focus")
        field("password").performClick()
        field("password").performKeyInput { pressKey(Key.Tab) }
        reveal("password").assertIsFocused()
        // The ring is around the button and inside the box: the field's own border is at rest again.
        val pixels = pixelsOf("password")
        val ring = assertNotNull(pixels.boundsOf(colors.focusRing), "no ring around the button with the focus")
        assertTrue(ring.width > BUTTON.value && ring.height > BUTTON.value, "the ring is $ring, inside the button")
        assertTrue(ring.height <= pixels.height, "the ring is $ring, taller than the box")
    }

    /**
     * A disabled field shows nothing more than it is given, and a field told to have no button never shows its text. A
     * read-only one is not disabled: what it holds can still be looked at.
     */
    @Test
    fun a_disabled_field_and_one_told_not_to_have_no_button_and_a_read_only_one_has() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixSecureTextField(state = rememberTextFieldState("kept"), enabled = false, tagKey = "disabled")
                    PantrixSecureTextField(
                        state = rememberTextFieldState("1234"),
                        showRevealButton = false,
                        tagKey = "pin"
                    )
                    PantrixSecureTextField(state = rememberTextFieldState("saved"), readOnly = true, tagKey = "saved")
                }
            }
        }
        field("disabled").assertIsNotEnabled()
        reveal("disabled").assertDoesNotExist()
        reveal("pin").assertDoesNotExist()
        assertEquals(DOT.repeat(4) to DOT.repeat(4), drawn("disabled") to drawn("pin"))
        reveal("saved").performClick()
        assertEquals("saved", drawn("saved"))
    }

    /** With the button gone there is nothing to hide the text again with, so the text does not go on being shown. */
    @Test
    fun a_text_that_was_shown_is_hidden_when_its_button_goes() = runComposeUiTest {
        var offered by mutableStateOf(true)
        setContent {
            TestTheme {
                PantrixSecureTextField(
                    state = rememberTextFieldState("secret"),
                    showRevealButton = offered,
                    tagKey = "password"
                )
            }
        }
        reveal("password").performClick()
        assertEquals("secret", drawn("password"))
        offered = false
        waitForIdle()
        reveal("password").assertDoesNotExist()
        assertEquals(DOT.repeat(6), drawn("password"))
        // The button comes back as it started: with the text hidden.
        offered = true
        waitForIdle()
        reveal("password").assert(hasContentDescription("Show password"))
        assertEquals(DOT.repeat(6), drawn("password"))
    }

    /** The last character typed is drawn for a moment only where the mode says so, and then it is a dot too. */
    @Test
    fun the_last_character_typed_shows_for_a_moment_only_where_the_mode_says_so() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixSecureTextField(
                        state = rememberTextFieldState("abc"),
                        textObfuscationMode = TextObfuscationMode.RevealLastTyped,
                        tagKey = "shown"
                    )
                    PantrixSecureTextField(
                        state = rememberTextFieldState("abc"),
                        textObfuscationMode = TextObfuscationMode.Hidden,
                        tagKey = "hidden"
                    )
                }
            }
        }
        field("hidden").performTextInput("d")
        assertEquals(DOT.repeat(4), drawn("hidden"))
        field("shown").performTextInput("d")
        assertEquals(DOT.repeat(3) + "d", drawn("shown"))
        advanceTimeBy(A_MOMENT_MS)
        assertEquals(DOT.repeat(4), drawn("shown"))
    }

    /** The limit and the count are the text field's: they count the characters, whatever is drawn for them. */
    @Test
    fun the_limit_holds_and_the_count_counts_what_is_hidden() = runComposeUiTest {
        val state = TextFieldState()
        setContent {
            TestTheme { PantrixSecureTextField(state = state, maxLength = 4, tagKey = "pin") }
        }
        field("pin").performTextInput("12")
        field("pin").performTextInput("345")
        assertEquals("12", state.text.toString())
        field("pin").performTextInput("34")
        assertEquals("1234", state.text.toString())
        field("pin").assert(SemanticsMatcher.expectValue(SemanticsProperties.MaxTextLength, 4))
        onNodeWithText("4/4", useUnmergedTree = true).assertExists()
    }

    /**
     * A field of a style lower than the touch target keeps that height with its button that shows the text: the
     * button's target reaches over and under the box and takes no room in it, so the field stands as tall as a text
     * field of the same style above it.
     */
    @Test
    fun the_reveal_button_leaves_the_box_the_height_its_style_says() = runComposeUiTest {
        val low = TextFieldStyle(height = 44.dp)
        var edge = Color.Unspecified
        setContent {
            TestTheme {
                edge = PantrixTheme.colors.border
                Column {
                    PantrixTextField(state = TextFieldState("aylin@pantrix.io"), style = low, tagKey = "email")
                    PantrixSecureTextField(state = TextFieldState("secret"), style = low, tagKey = "password")
                }
            }
        }

        // From the box's top edge to its bottom one, down the middle of the box.
        fun boxOf(tag: String): Int {
            val drawn = onNodeWithTag(tag).captureToImage().toPixelMap()
            val rows = (0 until drawn.height).filter { y -> drawn[drawn.width / 2, y].isCloseTo(edge) }
            return rows.last() - rows.first() + 1
        }
        assertEquals(with(density) { 44.dp.roundToPx() }, boxOf("TextField_email"), "the text field's box")
        assertEquals(boxOf("TextField_email"), boxOf("SecureTextField_password"), "the secure field's box")
        reveal("password").assertHeightIsEqualTo(BUTTON)
    }

    /**
     * At the box's end stand the clear button, the button that shows the text, and the caller's own icon, in that
     * order: what empties the text is next to it, and the caller's icon is at the edge, as it is in a text field.
     * Each button is a small circle in a slot at least a touch target wide.
     */
    @Test
    fun the_reveal_button_stands_between_the_clear_button_and_the_trailing_icon() = runComposeUiTest {
        val state = TextFieldState("typed")
        setContent {
            TestTheme {
                PantrixSecureTextField(
                    state = state,
                    trailingIcon = { PantrixIcon(PantrixIcons.Info, contentDescription = null, tagKey = "why") },
                    showClearButton = true,
                    tagKey = "password"
                )
            }
        }
        val slot = maxOf(SLOT, TOUCH_TARGET)
        val top = (ANDROID.height - BUTTON) / 2
        onNodeWithTag("Icon_why", useUnmergedTree = true)
            .assertLeftPositionInRootIsEqualTo(ANDROID.minWidth - ANDROID.iconPadding - ANDROID.iconSize.onOwnScale)
        reveal("password")
            .assertWidthIsEqualTo(BUTTON)
            .assertHeightIsEqualTo(BUTTON)
            .assertLeftPositionInRootIsEqualTo(ANDROID.minWidth - SLOT - slot + (slot - BUTTON) / 2)
            .assertTopPositionInRootIsEqualTo(top)
        onNodeWithTag("SecureTextFieldClear_password")
            .assertWidthIsEqualTo(BUTTON)
            .assertLeftPositionInRootIsEqualTo(ANDROID.minWidth - SLOT - slot * 2 + (slot - BUTTON) / 2)
            .assertTopPositionInRootIsEqualTo(top)
        // A press beside the eye, in the room around it, still shows the text.
        reveal("password").performTouchInput { click(BESIDE_THE_EYE) }
        assertEquals("typed", drawn("password"))
        onNodeWithTag("SecureTextFieldClear_password").performClick()
        assertEquals("", state.text.toString())
        field("password").assertIsFocused()
    }

    /**
     * The secure field is the text field's label, box and supporting text around another text field. With its text
     * shown and no button of its own, it is the same pixels as a text field that holds the same.
     */
    @Test
    fun a_field_whose_text_is_shown_is_drawn_as_the_text_field_is() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    PantrixTextField(
                        state = rememberTextFieldState("Ada Lovelace"),
                        label = "Name",
                        supportingText = "As it is on your card",
                        leadingIcon = { PantrixIcon(PantrixIcons.Person, contentDescription = null) },
                        showClearButton = true,
                        maxLength = 40,
                        tagKey = "plain"
                    )
                    PantrixSecureTextField(
                        state = rememberTextFieldState("Ada Lovelace"),
                        label = "Name",
                        supportingText = "As it is on your card",
                        leadingIcon = { PantrixIcon(PantrixIcons.Person, contentDescription = null) },
                        showClearButton = true,
                        showRevealButton = false,
                        maxLength = 40,
                        textObfuscationMode = TextObfuscationMode.Visible,
                        tagKey = "secure"
                    )
                }
            }
        }
        val plain = onNodeWithTag("TextField_plain").captureToImage().toPixelMap()
        assertSamePixels(plain, pixelsOf("secure"), "a secure field whose text is shown and a text field")
    }

    /** A product that restyles its text fields restyles its password fields with them: the two take the same. */
    @Test
    fun the_field_takes_the_text_field_s_style_and_colours() = runComposeUiTest {
        setContent {
            TestTheme {
                OnThePage {
                    PantrixSecureTextField(
                        state = rememberTextFieldState("secret"),
                        style = TextFieldStyle(height = TALL),
                        colors = OWN,
                        tagKey = "password"
                    )
                    PantrixSecureTextField(
                        state = rememberTextFieldState("secret"),
                        error = true,
                        colors = OWN,
                        tagKey = "wrong"
                    )
                }
            }
        }
        field("password").assertHeightIsEqualTo(TALL)
        pixelsOf("password").assertEdge(OWN.border, OWN.container, "a field in colours of its own")
        pixelsOf("wrong").assertEdge(OWN.error, OWN.container, "a field in error in colours of its own")
        assertEquals(OWN.text, field("password").textLayout().layoutInput.style.color)
        // The eye is an icon of the box, in the colour its icons have.
        val eye = reveal("password").captureToImage().toPixelMap()
        assertNotNull(eye.boundsOf(OWN.icon), "the eye is not in the icon's colour")
    }

    /**
     * Foundation takes a caller's keyboard options whole: one who names an action and nothing else would get the
     * keyboard of any text field under a field drawn as dots. Here what the caller leaves unset stays a password's.
     */
    @Test
    fun what_the_caller_leaves_unset_of_the_keyboard_is_a_password_s() {
        val secure = KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.Password)
        assertEquals(secure, KeyboardOptions.Default.forASecureField())
        assertEquals(
            secure.copy(imeAction = ImeAction.Done),
            KeyboardOptions(imeAction = ImeAction.Done).forASecureField()
        )
        // What the caller does say stands: a PIN's keyboard, or corrections where they are wanted.
        assertEquals(
            KeyboardOptions(autoCorrectEnabled = false, keyboardType = KeyboardType.NumberPassword),
            KeyboardOptions(keyboardType = KeyboardType.NumberPassword).forASecureField()
        )
        assertEquals(
            KeyboardOptions(autoCorrectEnabled = true, keyboardType = KeyboardType.Password),
            KeyboardOptions(autoCorrectEnabled = true).forASecureField()
        )
    }

    @Test
    fun tags_come_from_the_key_inside_their_scope_and_the_button_is_named_in_the_theme_s_language() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Turkish) {
                TestScope("Login") {
                    PantrixSecureTextField(
                        state = rememberTextFieldState("gizli"),
                        showClearButton = true,
                        tagKey = "password"
                    )
                }
            }
        }
        onNodeWithTag("Login.SecureTextField_password").assertExists()
        onNodeWithTag("Login.SecureTextFieldClear_password").assertExists().assert(hasContentDescription("Temizle"))
        val button = onNodeWithTag("Login.SecureTextFieldReveal_password")
        button.assert(hasContentDescription("Şifreyi göster")).performClick()
        button.assert(hasContentDescription("Şifreyi gizle"))
    }

    /** The eye is a picture of what the button says: a node of its own gave the button a second one on Android. */
    @Test
    fun the_reveal_button_is_one_leaf_for_a_screen_reader() = runComposeUiTest {
        setContent {
            TestTheme { PantrixSecureTextField(state = rememberTextFieldState("gizli"), tagKey = "password") }
        }
        assertTrue(reveal("password").fetchSemanticsNode().config.isClearingSemantics, "the eye is left in the tree")
        reveal("password").assertContentDescriptionEquals("Show password").performClick()
        reveal("password").assertContentDescriptionEquals("Hide password")
    }

    /** The field [key]. */
    private fun ComposeUiTest.field(key: String): SemanticsNodeInteraction = onNodeWithTag("SecureTextField_$key")

    /** The field gives [text] as its text to what reads the screen for its user. */
    private fun saysItsTextIs(text: String): SemanticsMatcher =
        SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString(text))

    /** The button that shows the text of the field [key]. */
    private fun ComposeUiTest.reveal(key: String): SemanticsNodeInteraction =
        onNodeWithTag("SecureTextFieldReveal_$key")

    /** What the field [key] draws for its text: dots, or the text itself. Its semantics hold the text either way. */
    private fun ComposeUiTest.drawn(key: String): String = field(key).textLayout().layoutInput.text.text

    /** The field [key] as it is drawn, with what is behind it. */
    private fun ComposeUiTest.pixelsOf(key: String): PixelMap = field(key).captureToImage().toPixelMap()

    /** In the middle of the top edge of a field with nothing above its box: [border] on the edge, [fill] under it. */
    private fun PixelMap.assertEdge(
        border: Color,
        fill: Color,
        what: String
    ) {
        assertClose(border, this[width / 2, 0], "the border of $what")
        assertClose(fill, this[width / 2, UNDER_THE_BORDER_PX], "the fill under the border of $what")
    }
}

/** A screen that is being touched, and stays so whatever is asked of it. */
private object Touched : InputModeManager {
    override val inputMode: InputMode get() = InputMode.Touch

    override fun requestInputMode(inputMode: InputMode): Boolean = false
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

/**
 * The Android preset of the text field, which the secure field is drawn in: what is expected is worked out from the
 * style's own values.
 */
private val ANDROID = TextFieldStyle.preset

/** An icon's slot, the circle of a button in one, and the room a finger needs on the platform the tests draw. */
private val SLOT = ANDROID.iconSize.onOwnScale + ANDROID.iconPadding * 2
private val BUTTON = ANDROID.iconSize.onOwnScale + ANDROID.iconPadding
private val TOUCH_TARGET = PantrixPlatform.of().minTouchTarget

/** A press in the room around the eye and outside its circle, from the circle's own corner. */
private val BESIDE_THE_EYE = Offset(-4f, -4f)

/** A box taller than any preset's. */
private val TALL = 64.dp

/** Inside the box, clear of its border and of the soft pixels beside it. */
private const val PAST_THE_BORDER_PX = 5

/** A colour for each part of a field that the tests here look at, every one unlike the theme's. */
private val OWN = TextFieldColors(
    container = Color(0xFFFFF8E1),
    border = Color(0xFF00695C),
    error = Color(0xFFE65100),
    text = Color(0xFF1B5E20),
    icon = Color(0xFF827717)
)

/** The character a hidden character is drawn as. */
private const val DOT = "•"

/** Longer than the moment the last character typed is shown for. */
private const val A_MOMENT_MS = 2_000L

/** A few pixels in from the box's top edge: past its border. */
private const val UNDER_THE_BORDER_PX = 3
