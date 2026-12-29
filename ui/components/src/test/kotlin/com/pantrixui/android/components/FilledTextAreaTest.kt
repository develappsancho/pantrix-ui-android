package com.pantrixui.android.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.withKeyDown
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.form.FormField
import com.pantrixui.android.components.elements.form.FormState
import com.pantrixui.android.components.elements.form.field
import com.pantrixui.android.components.elements.form.rememberFormState
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.components.inputs.common.TextLimit
import com.pantrixui.android.components.inputs.common.requireAreaLimits
import com.pantrixui.android.components.inputs.filledtextarea.PantrixFilledTextArea
import com.pantrixui.android.components.inputs.filledtextfield.FilledTextFieldStyle
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.iconsize.toDp
import com.pantrixui.android.testing.RecordingAnalytics
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * A filled text area is a filled text field of several lines, with its label inside the box: it starts at its least
 * lines and grows to its most, past which its text scrolls with a bar that shows how far. Enter starts a new line and
 * Ctrl or Cmd with Enter submits. Its limit is soft unless told, and a form is not submitted with a text past it.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class FilledTextAreaTest {
    @Test
    fun typing_goes_into_the_state_and_enter_starts_a_new_line() = runComposeUiTest {
        val state = TextFieldState()
        setContent { TestTheme { PantrixFilledTextArea(state = state, label = "Comment", tagKey = "comment") } }
        field("comment").performTextInput("First")
        field("comment").performKeyInput { pressKey(Key.Enter) }
        field("comment").performTextInput("Second")
        assertEquals("First\nSecond", state.text.toString())
    }

    /** The keyboard shows its key for a new line: an action the caller names would take its place on Android. */
    @Test
    fun the_keyboard_s_action_is_always_a_new_line() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixFilledTextArea(
                    state = rememberTextFieldState(),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    tagKey = "note"
                )
            }
        }
        field("note").assert(SemanticsMatcher.expectValue(SemanticsProperties.ImeAction, ImeAction.Default))
    }

    @Test
    fun the_box_starts_at_its_least_lines_and_grows_to_its_most() = runComposeUiTest {
        setContent {
            TestTheme {
                Column {
                    Area("empty", "")
                    Area("one", "One line")
                    Area("five", lines(5))
                    Area("eight", lines(8))
                    Area("twelve", lines(12))
                }
            }
        }
        assertEquals(heightOf("empty"), heightOf("one"), "a line of text in a box of three")
        assertTrue(heightOf("five") > heightOf("empty"), "five lines in a box of three to eight")
        assertTrue(heightOf("eight") > heightOf("five"), "eight lines")
        assertEquals(heightOf("eight"), heightOf("twelve"), "past the most lines the box keeps its height")
    }

    /**
     * Past its most lines the text scrolls, and a bar at the box's end shows how far: at the top at the text's start,
     * and at the bottom with the caret at its end. A text that fits shows none.
     */
    @Test
    fun a_text_past_the_most_lines_shows_how_far_it_is_scrolled() = runComposeUiTest {
        lateinit var colors: PantrixColors
        setContent {
            TestTheme {
                colors = PantrixTheme.colors
                Column(Modifier.background(PAGE)) {
                    Area("long", lines(12), label = "Note")
                    Area("short", lines(2), label = "Note")
                }
            }
        }
        val bar = colors.borderStrong
        assertClose(bar, pixelsOf("long").besideTheTop(), "beside the top of a text past its box")
        assertClose(colors.neutral.container, pixelsOf("short").besideTheTop(), "beside a text that fits")
        field("long").performTextInputSelection(TextRange(lines(12).length))
        waitForIdle()
        val scrolled = pixelsOf("long")
        assertTrue(!scrolled.besideTheTop().isCloseTo(bar), "the bar stayed at the top of a scrolled text")
        assertClose(bar, scrolled.besideTheBottom(), "beside the end of a text scrolled to its end")
    }

    /** An icon and the clear button stand at the first line, where a field of one line has them: not in the middle. */
    @Test
    fun the_icons_and_the_clear_button_stand_at_the_first_line() = runComposeUiTest {
        setContent {
            TestTheme {
                PantrixFilledTextArea(
                    state = rememberTextFieldState(lines(6)),
                    leadingIcon = { SlotIcon("lead") },
                    showClearButton = true,
                    tagKey = "note"
                )
            }
        }
        val box = field("note").getUnclippedBoundsInRoot()
        val icon = onNodeWithTag("Icon_lead", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val clear = onNodeWithTag("FilledTextAreaClear_note").getUnclippedBoundsInRoot()
        assertEquals(box.top + (ANDROID.height - ANDROID.iconSize.onOwnScale) / 2, icon.top, "the icon's top")
        val firstLineMiddle = box.top + ANDROID.height / 2
        assertEquals(firstLineMiddle, (clear.top + clear.bottom) / 2, "the clear button's middle")
    }

    /**
     * The label rests in the place of the first line while the area is empty and without the focus, where a field of
     * one line has it, and rises above the text when the area takes the focus.
     */
    @Test
    fun the_label_rests_at_the_first_line_and_rises_with_the_focus() = runComposeUiTest {
        setContent {
            TestTheme { PantrixFilledTextArea(state = rememberTextFieldState(), label = "Note", tagKey = "note") }
        }
        val box = field("note").getUnclippedBoundsInRoot()
        val resting = onNodeWithText("Note", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertNear(box.top + ANDROID.height / 2, (resting.top + resting.bottom) / 2, "the resting label's middle")
        field("note").requestFocus()
        waitForIdle()
        val risen = onNodeWithText("Note", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertNear(box.top + ANDROID.verticalPadding + LABEL_LINE / 2, (risen.top + risen.bottom) / 2, "risen")
    }

    @Test
    fun tab_moves_the_focus_on_and_types_no_tab() = runComposeUiTest {
        val state = TextFieldState("Notes")
        setContent {
            TestTheme {
                Column {
                    PantrixFilledTextArea(state = state, tagKey = "first")
                    PantrixFilledTextArea(state = rememberTextFieldState(), tagKey = "second")
                }
            }
        }
        field("first").requestFocus()
        field("first").performKeyInput { pressKey(Key.Tab) }
        field("second").assertIsFocused()
        assertEquals("Notes", state.text.toString())
    }

    /**
     * The limit is soft: the text passes it, the count says by how much in words and turns to the error's colour, and
     * the field is in error with the words for a text that is too long.
     */
    @Test
    fun a_soft_limit_takes_the_text_past_it_and_says_by_how_much() = runComposeUiTest {
        val state = TextFieldState()
        setContent { TestTheme { PantrixFilledTextArea(state = state, maxLength = 5, tagKey = "bio") } }
        field("bio").performTextInput("Ada Lovelace")
        assertEquals("Ada Lovelace", state.text.toString())
        advanceTimeBy(AFTER_THE_PAUSE_MILLIS)
        onNode(hasContentDescription("7 over the limit")).assertExists()
        field("bio").assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Too long"))
        field("bio").performTextInputSelection(TextRange(0, 12))
        field("bio").performTextInput("Ada")
        advanceTimeBy(AFTER_THE_PAUSE_MILLIS)
        onNode(hasContentDescription("Characters entered: 3 of 5")).assertExists()
        field("bio").assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Error))
    }

    /** A limit that blocks turns an edit past it down whole, as a text field's limit does. */
    @Test
    fun a_limit_that_blocks_turns_an_edit_past_it_down() = runComposeUiTest {
        val state = TextFieldState()
        setContent {
            TestTheme {
                PantrixFilledTextArea(state = state, maxLength = 5, overLimit = TextLimit.Block, tagKey = "code")
            }
        }
        field("code").performTextInput("Ada")
        field("code").performTextInput("Lovelace")
        assertEquals("Ada", state.text.toString())
        field("code").assert(SemanticsMatcher.expectValue(SemanticsProperties.MaxTextLength, 5))
    }

    /**
     * Past the limit each keystroke changes the count, so a screen reader is told it once typing pauses, and only at
     * the limit or past it: under it the count is no live region.
     */
    @Test
    fun the_count_is_told_once_typing_pauses() = runComposeUiTest {
        setContent {
            TestTheme { PantrixFilledTextArea(state = rememberTextFieldState("abc"), maxLength = 5, tagKey = "bio") }
        }
        onNode(hasContentDescription("Characters entered: 3 of 5"))
            .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.LiveRegion))
        mainClock.autoAdvance = false
        field("bio").performTextInput("defg")
        advanceTimeBy(PAUSE_MILLIS / 2)
        onNode(hasContentDescription("Characters entered: 3 of 5")).assertExists()
        advanceTimeBy(AFTER_THE_PAUSE_MILLIS)
        onNode(hasContentDescription("2 over the limit"))
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }

    @Test
    fun the_count_is_in_the_theme_s_language() = runComposeUiTest {
        setContent {
            TestTheme(locale = PantrixLocale.Turkish) {
                PantrixFilledTextArea(state = rememberTextFieldState("Merhaba dünya"), maxLength = 10, tagKey = "bio")
            }
        }
        onNode(hasContentDescription("3 karakter fazla")).assertExists()
        field("bio").assert(SemanticsMatcher.expectValue(SemanticsProperties.Error, "Çok uzun"))
    }

    /** Ctrl and Enter submit, as Cmd and Enter do, and type nothing; Enter alone starts a new line. */
    @Test
    fun ctrl_or_cmd_and_enter_submit_and_type_nothing() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val state = TextFieldState()
        var sent = 0
        setContent {
            TestTheme(analytics = analytics) {
                PantrixFilledTextArea(state = state, onSubmit = { sent++ }, tagKey = "message")
            }
        }
        field("message").performTextInput("Hello")
        field("message").performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.Enter) } }
        assertEquals(1, sent)
        field("message").performKeyInput { withKeyDown(Key.MetaLeft) { pressKey(Key.Enter) } }
        assertEquals(2, sent)
        assertEquals("Hello", state.text.toString())
        field("message").performKeyInput { pressKey(Key.Enter) }
        assertEquals("Hello\n", state.text.toString())
        assertEquals(2, sent)
        // What the user did, and never what they typed.
        assertEquals(listOf("focus", "submit", "submit"), analytics.eventsOf("FilledTextArea").map { it.action })
        val tags = analytics.eventsOf("FilledTextArea").map { it.testTag }.toSet()
        assertEquals(setOf<String?>("FilledTextArea_message"), tags)
    }

    /** With no submit, Ctrl and Enter are the field's: a new line, as Enter is. */
    @Test
    fun without_a_submit_ctrl_and_enter_are_left_to_the_field() = runComposeUiTest {
        val state = TextFieldState("Hello")
        setContent { TestTheme { PantrixFilledTextArea(state = state, tagKey = "note") } }
        field("note").requestFocus()
        field("note").performKeyInput { withKeyDown(Key.ShiftLeft) { pressKey(Key.Enter) } }
        assertTrue(state.text.endsWith("\n"), "Shift and Enter is a new line")
    }

    @Test
    fun the_clear_button_empties_the_area_and_is_reported() = runComposeUiTest {
        val analytics = RecordingAnalytics()
        val state = TextFieldState("Draft")
        setContent {
            TestTheme(analytics = analytics) {
                PantrixFilledTextArea(state = state, showClearButton = true, tagKey = "draft")
            }
        }
        onNodeWithTag("FilledTextAreaClear_draft").performClick()
        assertEquals("", state.text.toString())
        field("draft").assertIsFocused()
        assertEquals(listOf("clear", "focus"), analytics.eventsOf("FilledTextArea").map { it.action }.sorted())
    }

    /** A height given to the field is its own: the box fills it whatever its lines. */
    @Test
    fun a_height_given_to_the_field_holds_it() = runComposeUiTest {
        setContent {
            TestTheme { Area("fixed", lines(20), Modifier.height(FIXED)) }
        }
        assertEquals(FIXED, heightOf("fixed"))
    }

    @Test
    fun the_value_overload_asks_for_each_change_and_keeps_its_limit() = runComposeUiTest {
        var note by mutableStateOf("")
        var code by mutableStateOf("")
        setContent {
            TestTheme {
                Column {
                    PantrixFilledTextArea(value = note, onValueChange = { note = it }, maxLength = 3, tagKey = "note")
                    PantrixFilledTextArea(
                        value = code,
                        onValueChange = { code = it },
                        maxLength = 3,
                        overLimit = TextLimit.Block,
                        tagKey = "code"
                    )
                }
            }
        }
        field("note").performTextInput("Pantrix")
        assertEquals("Pantrix", note)
        advanceTimeBy(AFTER_THE_PAUSE_MILLIS)
        onNode(hasContentDescription("4 over the limit")).assertExists()
        field("code").performTextInput("Pan")
        field("code").performTextInput("trix")
        assertEquals("Pan", code)
    }

    /** A form is not submitted with a text past a soft limit: the field is in error, and its message says why. */
    @Test
    fun a_form_is_not_submitted_with_a_text_past_its_limit() = runComposeUiTest {
        var saved = 0
        lateinit var bio: FormField<String>
        lateinit var form: FormState
        setContent {
            TestTheme {
                form = rememberFormState()
                bio = form.field("bio", initial = "")
                Column {
                    PantrixFilledTextArea(field = bio, form = form, maxLength = 5)
                    PantrixButton(text = "Save", onClick = { saved++ }, form = form, tagKey = "save")
                }
            }
        }
        field("bio").performTextInput("Ada Lovelace")
        onNodeWithTag("Button_save").performClick()
        assertEquals(0, saved)
        assertEquals("Too long", bio.error)
        field("bio").assertIsFocused()
        field("bio").performTextInputSelection(TextRange(0, 12))
        field("bio").performTextInput("Ada")
        onNodeWithTag("Button_save").performClick()
        assertEquals(1, saved)
    }

    /**
     * An area that is not enabled holds no form: nobody can shorten its text. One that is read only does, and one that
     * is enabled again.
     */
    @Test
    fun an_area_that_is_not_enabled_keeps_its_limit_from_the_form() = runComposeUiTest {
        var enabled by mutableStateOf(true)
        var readOnly by mutableStateOf(false)
        lateinit var bio: FormField<String>
        setContent {
            TestTheme {
                bio = rememberFormState().field("bio", initial = "Ada Lovelace")
                PantrixFilledTextArea(field = bio, enabled = enabled, readOnly = readOnly, maxLength = 5)
            }
        }

        fun passes(): Boolean = bio.also { waitForIdle() }.isValid()
        assertEquals(false, passes(), "past its limit")
        assertEquals("Too long", bio.also { it.validate() }.error)
        enabled = false
        assertEquals(true, passes(), "not enabled")
        assertEquals(null, bio.error, "its error goes with its rule")
        enabled = true
        readOnly = true
        assertEquals(false, passes(), "read only")
        assertEquals(null, bio.error, "no error before the next check")
    }

    /** Ctrl and Enter submit the form the field is bound to, with the last letter typed. */
    @Test
    fun ctrl_and_enter_submit_the_bound_form() = runComposeUiTest {
        var saved = ""
        setContent {
            TestTheme {
                val form = rememberFormState()
                val bio = form.field("bio", initial = "")
                Column {
                    PantrixFilledTextArea(field = bio, form = form)
                    PantrixButton(text = "Save", onClick = { saved = bio.value }, form = form, tagKey = "save")
                }
            }
        }
        field("bio").performTextInput("Ada")
        field("bio").performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.Enter) } }
        assertEquals("Ada", saved)
    }

    /** Leaving the screen takes the area's limit from the field: a form without it is not held back by it. */
    @Test
    fun the_limit_leaves_the_field_with_the_area() = runComposeUiTest {
        var shown by mutableStateOf(true)
        lateinit var bio: FormField<String>
        setContent {
            TestTheme {
                val form = rememberFormState()
                bio = form.field("bio", initial = "Ada Lovelace")
                if (shown) PantrixFilledTextArea(field = bio, maxLength = 5)
            }
        }
        assertEquals(false, bio.isValid())
        shown = false
        waitForIdle()
        assertEquals(true, bio.isValid())
    }

    @Test
    fun lines_and_a_limit_out_of_reach_are_refused() {
        val refused = listOf(
            runCatching { requireOf(minLines = 0) },
            runCatching { requireOf(minLines = 4, maxLines = 3) },
            runCatching { requireOf(maxLength = 0) }
        )
        assertTrue(refused.all { it.isFailure }, "$refused")
    }

    private fun requireOf(
        minLines: Int = 3,
        maxLines: Int = 8,
        maxLength: Int? = null
    ) = requireAreaLimits(minLines, maxLines, maxLength)

    private fun ComposeUiTest.field(key: String): SemanticsNodeInteraction = onNodeWithTag("FilledTextArea_$key")

    private fun ComposeUiTest.heightOf(key: String): Dp = field(key).getUnclippedBoundsInRoot().height

    private fun ComposeUiTest.pixelsOf(key: String): PixelMap = field(key).captureToImage().toPixelMap()

    /** What is drawn in the room after the text, a little way down from the top of the text. */
    private fun PixelMap.besideTheTop(): Color {
        val x = width - (ANDROID.horizontalPadding / 2).value.toInt()
        val y = (ANDROID.verticalPadding + LABEL_LINE).value.toInt() + UNDER_THE_EDGE_PX
        return this[x, y]
    }

    /** What is drawn in the same room a little way up from where the text ends. */
    private fun PixelMap.besideTheBottom(): Color {
        val x = width - (ANDROID.horizontalPadding / 2).value.toInt()
        val y = this.height - ANDROID.verticalPadding.value.toInt() - UNDER_THE_EDGE_PX
        return this[x, y]
    }
}

/** A filled text area as wide as [WIDTH], with [text] in it, tagged `FilledTextArea_<key>`. */
@Composable
private fun Area(
    key: String,
    text: String,
    modifier: Modifier = Modifier,
    label: String? = null
) {
    PantrixFilledTextArea(
        state = rememberTextFieldState(text),
        modifier = modifier.width(WIDTH),
        label = label,
        tagKey = key
    )
}

/** An icon at the size a slot is made for, tagged `Icon_<key>`. */
@Composable
private fun SlotIcon(key: String) {
    PantrixIcon(
        imageVector = PantrixIcons.Search,
        contentDescription = null,
        size = PantrixTheme.style(FilledTextFieldStyle).iconSize.toDp(),
        tagKey = key
    )
}

/** [actual] within [SLACK] of [expected]: what halving an odd height leaves. */
private fun assertNear(
    expected: Dp,
    actual: Dp,
    what: String
) {
    assertTrue((actual - expected).value in -SLACK.value..SLACK.value, "$what: $actual, and not $expected")
}

/** [count] short lines, one under another. */
private fun lines(count: Int): String = (1..count).joinToString("\n") { "Line $it" }

/** The Android preset, which the tests that measure an area are drawn in. */
private val ANDROID = FilledTextFieldStyle.preset

/** A colour of the page that neither theme has, so that a pixel that shows it is one nothing was drawn on. */
private val PAGE = Color(0xFFFFE0B2)

/** The footnote's line, which the label stands on above the text. */
private val LABEL_LINE = 16.dp
private val SLACK = 1.dp
private val WIDTH = 280.dp
private val FIXED = 200.dp

/** A few pixels in from the edge of the text's room: clear of the border. */
private const val UNDER_THE_EDGE_PX = 3

/**
 * How long typing pauses before the count is told, and a little longer: the pause starts at the frame that shows the
 * keystroke, after the keystroke itself.
 */
private const val PAUSE_MILLIS = 1_000L
private const val AFTER_THE_PAUSE_MILLIS = PAUSE_MILLIS + 100L
