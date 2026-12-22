package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.Rules
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.inputs.filledsecuretextfield.PantrixFilledSecureTextField
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldColors
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldStyle
import com.pantrixui.android.components.inputs.filledtextfield.PantrixFilledTextField
import com.pantrixui.android.foundation.a11y.PantrixPlatform
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/**
 * A filled secure text field is the secure text field in the filled text field's box. It keeps what is typed and
 * draws dots for it, shows it by its button and hides it again, as the secure field does, and it is drawn, sized and
 * coloured as the filled field is.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FilledSecureTextFieldTest {
    @Test
    fun what_is_typed_is_drawn_as_dots_and_the_button_shows_it_and_hides_it_again() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val state = TextFieldState()
        setContent {
            TestTheme(analytics = analytics) {
                PantrixFilledSecureTextField(state = state, label = "Password", tagKey = "password")
            }
        }
        field("password").performTextInput("secret")
        advanceTimeBy(A_MOMENT_MS)
        assertEquals("secret", state.text.toString())
        assertEquals(DOT.repeat(6), drawn("password"))
        reveal("password").assert(hasContentDescription("Show password")).performClick()
        assertEquals("secret", drawn("password"))
        reveal("password").assert(hasContentDescription("Hide password")).performClick()
        assertEquals(DOT.repeat(6), drawn("password"))
        // Where the user went and what they did, and never what they typed.
        assertEquals(listOf("focus", "toggle", "toggle"), analytics.events.map { it.action })
        assertEquals(setOf("FilledSecureTextField"), analytics.events.map { it.component }.toSet())
        assertEquals(setOf<String?>("FilledSecureTextField_password"), analytics.events.map { it.testTag }.toSet())
    }

    @Test
    fun the_platform_is_told_the_field_holds_a_password_and_the_text_cannot_be_copied_or_cut() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixFilledSecureTextField(state = rememberTextFieldState("secret"), tagKey = "password")
                    PantrixFilledSecureTextField(
                        state = rememberTextFieldState("kept"),
                        enabled = false,
                        tagKey = "disabled"
                    )
                }
            }
        }
        // Told that it is a password, and given the dots for it: what reads the tree is not handed the text.
        field("password")
            .assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Password))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString(DOT.repeat(6))))
        field("password").performTextInputSelection(TextRange(0, "secret".length))
        field("password")
            .assert(SemanticsMatcher.keyNotDefined(SemanticsActions.CopyText))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsActions.CutText))
        // A disabled field shows nothing more than it is given.
        reveal("disabled").assertDoesNotExist()
        assertEquals(DOT.repeat(4), drawn("disabled"))
    }

    /**
     * The filled secure field is the filled text field's box around another text field. With its text shown and no
     * button of its own, it is the same pixels as a filled field that holds the same, and at rest and empty the two
     * are the same pixels too.
     */
    @Test
    fun a_field_whose_text_is_shown_is_drawn_as_the_filled_text_field_is() = runComposeUiTest {
        setContent {
            TestTheme {
                Page {
                    PantrixFilledTextField(
                        state = rememberTextFieldState("Ada Lovelace"),
                        label = "Name",
                        supportingText = "As it is on your card",
                        leadingIcon = { PantrixIcon(PantrixIcons.Person, contentDescription = null) },
                        showClearButton = true,
                        maxLength = 40,
                        tagKey = "plain"
                    )
                    PantrixFilledSecureTextField(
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
                    PantrixFilledTextField(state = rememberTextFieldState(), label = "Name", tagKey = "empty")
                    PantrixFilledSecureTextField(
                        state = rememberTextFieldState(),
                        label = "Name",
                        showRevealButton = false,
                        tagKey = "empty"
                    )
                }
            }
        }
        assertSamePixels(plain("plain"), pixelsOf("secure"), "a filled secure field whose text is shown")
        assertSamePixels(plain("empty"), pixelsOf("empty"), "a filled secure field at rest")
    }

    /**
     * The button is a Tab stop of its own, and a press on it with a pointer leaves the caret in the field: the box
     * keeps its outline, and the label stays on its line.
     */
    @Test
    fun the_reveal_button_is_a_tab_stop_and_a_press_on_it_leaves_the_caret_in_the_field() = runComposeUiTest {
        setKeyboardContent {
            TestTheme {
                Column {
                    PantrixFilledSecureTextField(
                        state = rememberTextFieldState("secret"),
                        label = "Password",
                        showClearButton = true,
                        tagKey = "password"
                    )
                    PantrixFilledTextField(state = rememberTextFieldState(), label = "Next", tagKey = "next")
                }
            }
        }
        field("password").performClick()
        reveal("password").performClick()
        field("password").assertIsFocused()
        assertEquals("secret", drawn("password"))
        field("password").performKeyInput { pressKey(Key.Tab) }
        reveal("password").assertIsFocused()
        reveal("password").performKeyInput { pressKey(Key.Enter) }
        assertEquals(DOT.repeat(6), drawn("password"))
        reveal("password").performKeyInput { pressKey(Key.Tab) }
        onNodeWithTag("FilledTextField_next").assertIsFocused()
    }

    /** The keyboard's `Next` means the next field: it goes past the button that shows this one's text. */
    @Test
    fun the_keyboard_s_next_goes_past_the_button_to_the_next_field() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    PantrixFilledSecureTextField(
                        state = rememberTextFieldState("secret"),
                        label = "Current password",
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        tagKey = "current"
                    )
                    PantrixFilledSecureTextField(
                        state = rememberTextFieldState(),
                        label = "New password",
                        tagKey = "new"
                    )
                }
            }
        }
        field("current").performClick()
        field("current").performImeAction()
        field("new").assertIsFocused()
    }

    /**
     * The clear button, the button that shows the text and the caller's own icon, in that order, each in a slot. They
     * are measured from the box's end: three slots and the least a text field is wide make the box a little wider
     * than its style's least.
     */
    @Test
    fun the_reveal_button_stands_between_the_clear_button_and_the_trailing_icon() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixFilledSecureTextField(
                    state = rememberTextFieldState("typed"),
                    label = "Password",
                    trailingIcon = { PantrixIcon(PantrixIcons.Info, contentDescription = null, tagKey = "why") },
                    showClearButton = true,
                    tagKey = "password"
                )
            }
        }
        val slot = maxOf(SLOT, TOUCH_TARGET)
        val top = (ANDROID.height - BUTTON) / 2
        val end = field("password").getUnclippedBoundsInRoot().right
        onNodeWithTag("Icon_why", useUnmergedTree = true)
            .assertLeftPositionInRootIsEqualTo(end - ANDROID.iconPadding - ANDROID.iconSize.onOwnScale)
        reveal("password")
            .assertWidthIsEqualTo(BUTTON)
            .assertLeftPositionInRootIsEqualTo(end - SLOT - slot + (slot - BUTTON) / 2)
            .assertTopPositionInRootIsEqualTo(top)
        onNodeWithTag("FilledSecureTextFieldClear_password")
            .assertWidthIsEqualTo(BUTTON)
            .assertLeftPositionInRootIsEqualTo(end - SLOT - slot * 2 + (slot - BUTTON) / 2)
            .assertTopPositionInRootIsEqualTo(top)
    }

    /** The two filled fields are restyled together: the secure one takes the filled field's style and its colours. */
    @Test
    fun the_field_takes_the_filled_text_field_s_style_and_colours() = runComposeUiTest {
        setContent {
            TestTheme {
                Page {
                    PantrixFilledSecureTextField(
                        state = rememberTextFieldState("secret"),
                        label = "Password",
                        style = FilledTextFieldStyle(height = TALL),
                        colors = OWN,
                        tagKey = "password"
                    )
                    PantrixFilledSecureTextField(
                        state = rememberTextFieldState("secret"),
                        error = true,
                        colors = OWN,
                        tagKey = "wrong"
                    )
                }
            }
        }
        field("password").assertHeightIsEqualTo(TALL)
        pixelsOf("password").assertEdge(OWN.container, OWN.container, "a field at rest in colours of its own")
        pixelsOf("wrong").assertEdge(OWN.error, OWN.focusedContainer, "a field in error in colours of its own")
        assertEquals(OWN.text, field("password").textLayout().layoutInput.style.color)
        val label = onNodeWithText("Password", useUnmergedTree = true).textLayout().layoutInput.style.color
        assertEquals(OWN.label, label)
        val eye = reveal("password").captureToImage().toPixelMap()
        assertNotNull(eye.boundsOf(OWN.icon), "the eye is not in the icon's colour")
        field("password").performClick()
        pixelsOf("password").assertEdge(OWN.focusedOutline, OWN.focusedContainer, "the field with the focus")
    }

    @Test
    fun a_form_s_field_takes_what_is_typed_and_shows_its_error_once_the_focus_has_left_it() = runComposeUiTest {
        lateinit var password: FormField<String>
        setKeyboardContent {
            TestTheme {
                val form = rememberFormState()
                password = form.field("password", initial = "", Rules.notBlank("Enter your password"))
                Column {
                    PantrixFilledSecureTextField(field = password, label = "Password", supportingText = "Your own")
                    PantrixFilledTextField(field = form.field("email", initial = ""), label = "Email")
                }
            }
        }
        field("password").performClick()
        // To the button that shows the text: still in the field.
        field("password").performKeyInput { pressKey(Key.Tab) }
        reveal("password").assertIsFocused()
        waitForIdle()
        assertNull(password.error)
        reveal("password").performKeyInput { pressKey(Key.Tab) }
        field("password").assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Enter your password"))
        field("password").assert(hasText("Enter your password")).assert(!hasText("Your own"))
        field("password").performTextInput("secret")
        waitForIdle()
        assertEquals("secret", password.value)
        assertNull(password.error)
        password.reset("another")
        waitForIdle()
        advanceTimeBy(A_MOMENT_MS)
        assertEquals(DOT.repeat("another".length), drawn("password"))
    }

    @Test
    fun the_keyboard_action_submits_the_form_or_sends_the_focus_to_its_first_error() = runComposeUiTest {
        var signedIn = 0
        setContent {
            TestTheme {
                val form = rememberFormState()
                Column {
                    PantrixFilledTextField(
                        field = form.field("email", initial = "", Rules.notBlank("Enter your email")),
                        label = "Email"
                    )
                    PantrixFilledSecureTextField(
                        field = form.field("password", initial = ""),
                        form = form,
                        label = "Password"
                    )
                    PantrixButton(text = "Sign in", onClick = { signedIn++ }, form = form, tagKey = "sign_in")
                }
            }
        }
        field("password").performImeAction()
        onNodeWithTag("FilledTextField_email").assertIsFocused()
        assertEquals(0, signedIn)
        onNodeWithTag("FilledTextField_email").performTextInput("ada@example.com")
        field("password").performImeAction()
        assertEquals(1, signedIn)
    }

    @Test
    fun tags_come_from_the_key_inside_their_scope_and_the_button_is_named_in_the_theme_s_language() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Arabic) {
                TestScope("Login") {
                    PantrixFilledSecureTextField(
                        state = rememberTextFieldState("سر"),
                        showClearButton = true,
                        tagKey = "password"
                    )
                }
            }
        }
        onNodeWithTag("Login.FilledSecureTextField_password").assertExists()
        onNodeWithTag("Login.FilledSecureTextFieldClear_password").assertExists()
        onNodeWithTag("Login.FilledSecureTextFieldReveal_password")
            .assertExists()
            .assert(hasContentDescription("إظهار كلمة المرور"))
    }

    /** The field [key]. */
    private fun ComposeUiTest.field(key: String): SemanticsNodeInteraction =
        onNodeWithTag("FilledSecureTextField_$key")

    /** The button that shows the text of the field [key]. */
    private fun ComposeUiTest.reveal(key: String): SemanticsNodeInteraction =
        onNodeWithTag("FilledSecureTextFieldReveal_$key")

    /** What the field [key] draws for its text: dots, or the text itself. */
    private fun ComposeUiTest.drawn(key: String): String = field(key).textLayout().layoutInput.text.text

    /** The field [key] as it is drawn, with what is behind it. */
    private fun ComposeUiTest.pixelsOf(key: String): PixelMap = field(key).captureToImage().toPixelMap()

    /** The filled text field [key], which is not a secure one, as it is drawn. */
    private fun ComposeUiTest.plain(key: String): PixelMap =
        onNodeWithTag("FilledTextField_$key").captureToImage().toPixelMap()

    /** In the middle of the box's top edge, in a field with nothing above its box: [edge] on it, [fill] under it. */
    private fun PixelMap.assertEdge(
        edge: Color,
        fill: Color,
        what: String
    ) {
        assertClose(edge, this[width / 2, 0], "the top edge of $what")
        assertClose(fill, this[width / 2, UNDER_THE_EDGE_PX], "under the top edge of $what")
    }
}

/** A column on a colour no part of a field has, so that what is behind a field is known. */
@Composable
private fun Page(content: @Composable () -> Unit) {
    Column(Modifier.background(PAGE)) { content() }
}

/**
 * The Android preset of the filled text field, which the filled secure field is drawn in: what is expected is worked
 * out from the style's own values.
 */
private val ANDROID = FilledTextFieldStyle.preset

/** An icon's slot, the circle of a button in one, and the room a finger needs on the platform the tests draw. */
private val SLOT = ANDROID.iconSize.onOwnScale + ANDROID.iconPadding * 2
private val BUTTON = ANDROID.iconSize.onOwnScale + ANDROID.iconPadding
private val TOUCH_TARGET = PantrixPlatform.of().minTouchTarget

/** A box taller than any preset's. */
private val TALL = 72.dp

/** A colour of the page that neither theme nor [OWN] has. */
private val PAGE = Color(0xFFFFE0B2)

/** A colour for each part of a field that the tests here look at, every one unlike the theme's. */
private val OWN = FilledTextFieldColors(
    container = Color(0xFFE8F5E9),
    focusedContainer = Color(0xFFFFF8E1),
    focusedOutline = Color(0xFF6A1B9A),
    error = Color(0xFFE65100),
    text = Color(0xFF1B5E20),
    label = Color(0xFF0D47A1),
    icon = Color(0xFF827717)
)

/** The character a hidden character is drawn as. */
private const val DOT = "•"

/** Longer than the moment the last character typed is shown for, where the platform shows it. */
private const val A_MOMENT_MS = 2_000L

/** A few pixels in from the box's top edge: past the outline, and clear of the label. */
private const val UNDER_THE_EDGE_PX = 3
