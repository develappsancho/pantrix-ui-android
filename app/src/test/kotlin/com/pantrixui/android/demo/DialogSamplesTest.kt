package com.pantrixui.android.demo

import android.view.KeyEvent
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.ComponentExamples
import com.pantrixui.android.foundation.l10n.PantrixLocale
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.PantrixPalette
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import com.pantrixui.android.testing.advanceTimeBy
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The page "Dialog": each example opens a dialog, and the "Son olay" line of its card says what came of it. A dialog
 * never closes itself, so what closes one here is the example's own code, and the line is how that is seen. Every card
 * has a line of its own: what one dialog did is not written under another.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class DialogSamplesTest {
    @Test
    fun the_delete_dialog_opens_and_its_actions_say_what_was_chosen() = runComposeUiTest {
        setContent { Page() }
        assertEquals("Son olay: henüz yok", result(of = "DialogConfirm"))
        onNodeWithTag("Dialog_delete_file").assertDoesNotExist()

        onNodeWithTag("Button_open_delete").performScrollTo().performClick()
        untilShown()
        onNodeWithTag("Dialog_delete_file").assertExists()
        onNodeWithTag("Button_confirm_delete").performClick()
        waitForIdle()
        onNodeWithTag("Dialog_delete_file").assertDoesNotExist()
        assertEquals("Son olay: Dosya silindi", result(of = "DialogConfirm"))

        onNodeWithTag("Button_open_delete").performClick()
        untilShown()
        onNodeWithTag("Button_cancel_delete").performClick()
        waitForIdle()
        assertEquals("Son olay: Silmekten vazgeçildi", result(of = "DialogConfirm"))
    }

    @Test
    fun a_press_on_the_scrim_and_escape_close_the_delete_dialog() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("Button_open_delete").performScrollTo().performClick()
        untilShown()
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        waitForIdle()
        onNodeWithTag("Dialog_delete_file").assertDoesNotExist()
        assertEquals("Son olay: Silme dialog'u kapatıldı", result(of = "DialogConfirm"))

        // Opened by a press, the dialog took no focus; a key goes to what has it, so the action is given it first.
        onNodeWithTag("Button_open_session").performScrollTo().performClick()
        untilShown()
        onNodeWithTag("Button_sign_in_again").requestFocus()
        pressAsTheWindowDoes("Button_sign_in_again", KeyEvent.KEYCODE_ESCAPE)
        waitForIdle()
        onNodeWithTag("Dialog_session").assertDoesNotExist()
        assertEquals("Son olay: Oturum dialog'u kapatıldı", result(of = "DialogWithIcon"))
    }

    /** The one that cannot be dismissed stays through the scrim and Escape, and goes with an action. */
    @Test
    fun the_required_choice_stays_until_an_action_is_taken() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("Button_open_terms").performScrollTo().performClick()
        untilShown()
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        onNodeWithTag("Button_decline_terms").requestFocus()
        pressAsTheWindowDoes("Button_decline_terms", KeyEvent.KEYCODE_ESCAPE)
        waitForIdle()
        onNodeWithTag("Dialog_terms").assertExists()
        assertEquals("Son olay: henüz yok", result(of = "DialogRequiredChoice"))

        onNodeWithTag("Button_accept_terms").performClick()
        waitForIdle()
        onNodeWithTag("Dialog_terms").assertDoesNotExist()
        assertEquals("Son olay: Koşullar kabul edildi", result(of = "DialogRequiredChoice"))
    }

    @Test
    fun the_form_saves_the_name_and_cannot_save_an_empty_one() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("Button_open_rename").performScrollTo().performClick()
        untilShown()
        onNodeWithTag("Button_confirm_rename").assertIsEnabled()

        onNodeWithTag("TextField_file_name").performTextClearance()
        onNodeWithTag("Button_confirm_rename").assertIsNotEnabled()

        onNodeWithTag("TextField_file_name").performTextInput("Bütçe")
        onNodeWithTag("Button_confirm_rename").performClick()
        waitForIdle()
        onNodeWithTag("Dialog_rename_file").assertDoesNotExist()
        assertEquals("Son olay: Yeni ad: Bütçe", result(of = "DialogWithForm"))
    }

    /**
     * A dialog is still drawn while it leaves, so the form does not empty its field as the name is saved: on the way
     * out the name is as it was typed and "Kaydet" as it was. The field is written as the dialog is opened, and the
     * next dialog starts from the file's own name again.
     */
    @Test
    fun the_name_stays_as_typed_while_the_dialog_leaves_and_the_next_dialog_starts_afresh() = runComposeUiTest {
        setContent { Page(motion = SLOW) }
        onNodeWithTag("Button_open_rename").performScrollTo().performClick()
        untilShown()
        waitForIdle()
        onNodeWithTag("TextField_file_name").performTextClearance()
        onNodeWithTag("TextField_file_name").performTextInput("Bütçe")

        mainClock.autoAdvance = false
        onNodeWithTag("Button_confirm_rename").performClick()
        advanceTimeBy(SLOW_MILLIS / 2L)
        // Half way out: the name has been saved, and the dialog is still there with it.
        assertEquals("Son olay: Yeni ad: Bütçe", result(of = "DialogWithForm"))
        onNodeWithTag("Dialog_rename_file").assertExists()
        assertEquals("Bütçe", onNodeWithTag("TextField_file_name").fetchSemanticsNode().editableText())
        onNodeWithTag("Button_confirm_rename").assertIsEnabled()

        mainClock.autoAdvance = true
        waitForIdle()
        onNodeWithTag("Dialog_rename_file").assertDoesNotExist()

        onNodeWithTag("Button_open_rename").performClick()
        untilShown()
        waitForIdle()
        assertEquals("Rapor", onNodeWithTag("TextField_file_name").fetchSemanticsNode().editableText())
    }

    /** The body is the message and the content: the two scroll together, and the title and the action stay. */
    @Test
    fun the_long_notes_scroll_between_a_title_and_an_action_that_stay() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("Button_open_notes").performScrollTo().performClick()
        untilShown()
        // The title, and not the button of the same name on the page behind it.
        val title = hasText("Sürüm notları") and SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading)
        onNode(title).assertIsDisplayed()
        onNodeWithText("Bu sürümle gelen değişiklikler.").assertIsDisplayed()
        onNodeWithTag("Button_close_notes").assertIsDisplayed()
        onNodeWithTag("Text_note_39").assertIsNotDisplayed()

        onNodeWithTag("Text_note_39").performScrollTo()
        onNodeWithTag("Text_note_39").assertIsDisplayed()
        onNodeWithText("Bu sürümle gelen değişiklikler.").assertIsNotDisplayed()
        onNode(title).assertIsDisplayed()
        onNodeWithTag("Button_close_notes").assertIsDisplayed()
    }

    /**
     * A dialog of a title, a message and actions is as wide as its widest part, between its style's two widths: the
     * short question is narrower than the long message. One with a style of its own is no wider than that style says.
     */
    @Test
    fun a_dialog_is_as_wide_as_what_it_says_up_to_the_widest_its_style_allows() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("Button_open_sign_out").performScrollTo().performClick()
        untilShown()
        waitForIdle()
        val question = widthOf("Dialog_sign_out")
        onNodeWithTag("Button_sign_out").performClick()
        waitForIdle()
        onNodeWithTag("Dialog_sign_out").assertDoesNotExist()

        onNodeWithTag("Button_open_sync_paused").performClick()
        untilShown()
        waitForIdle()
        val message = widthOf("Dialog_sync_paused")
        onNodeWithTag("Button_sync_paused_ok").performClick()
        waitForIdle()
        assertTrue(question < message, "the question is $question wide and the message $message")

        onNodeWithTag("Button_open_share_folder").performScrollTo().performClick()
        untilShown()
        waitForIdle()
        assertEquals(with(density) { 360.dp.toPx() }, widthOf("Dialog_share_folder"))
    }

    /** Hidden, or taken out of the tree while it is open: either way the dialog is gone. */
    @Test
    fun a_dialog_kept_in_the_tree_and_one_taken_out_of_it_both_close() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("Button_open_kept").performScrollTo().performClick()
        untilShown()
        onNodeWithTag("Dialog_kept").assertExists()
        onNodeWithTag("Button_close_kept").performClick()
        waitForIdle()
        onNodeWithTag("Dialog_kept").assertDoesNotExist()

        onNodeWithTag("Button_open_removed").performClick()
        untilShown()
        onNodeWithTag("Dialog_removed").assertExists()
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        waitForIdle()
        onNodeWithTag("Dialog_removed").assertDoesNotExist()
    }

    /** A colour that is given is the dialog's, here the app's own violet. */
    @Test
    fun the_coloured_dialog_is_drawn_in_the_app_s_own_colours() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("Button_open_upgrade").performScrollTo().performClick()
        untilShown()
        assertEquals(PantrixPalette.Violet.shade900, inkOf("Pro'ya geç"))
    }

    /** Opened from the dark part of a light page, the dialog is dark: it is called inside that part's theme. */
    @Test
    fun the_dialog_of_the_other_part_is_drawn_in_that_part_s_theme() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("Button_open_in_part").performScrollTo().performClick()
        untilShown()
        assertEquals(PantrixColors.Dark.textPrimary, inkOf("Değişiklikler kaydedilsin mi?"))

        onNodeWithTag("Button_save").performClick()
        waitForIdle()
        assertEquals("Son olay: Değişiklikler kaydedildi", result(of = "DialogInTheOtherTheme"))
    }

    /**
     * What the "Son olay" line of the example [of] says. The line is its card's, tagged with `log_` and the name of
     * the example's composable: a tag keeps the first [TAG_KEY_LENGTH] characters of its key, in lower case.
     */
    private fun ComposeUiTest.result(of: String): String {
        val line = "Text_" + "log_${of.lowercase()}".take(TAG_KEY_LENGTH)
        val said = onNodeWithTag(line).fetchSemanticsNode().config[SemanticsProperties.Text]
        return said.joinToString(separator = "") { it.text }
    }

    private fun ComposeUiTest.widthOf(tag: String): Float = onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot.width

    private fun SemanticsNode.editableText(): String = config[SemanticsProperties.EditableText].text

    /** The colour the text [text] is drawn in. */
    private fun ComposeUiTest.inkOf(text: String): Color {
        val results = mutableListOf<TextLayoutResult>()
        onNodeWithText(text, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.single().layoutInput.style.color
    }
}

/**
 * The page as the app shows it: light, in Turkish, and with motion off, so that a dialog is there at once, unless a
 * [motion] is given.
 */
@Composable
private fun Page(motion: PantrixMotion = PantrixMotion(reduceMotion = true)) {
    PantrixTheme(darkTheme = false, motion = motion, locale = PantrixLocale.Turkish) {
        ComponentExamples(DemoComponent.Dialog, Modifier.verticalScroll(rememberScrollState()))
    }
}

/** A motion slow enough to look at a dialog while it leaves: every one of its durations is [SLOW_MILLIS]. */
private const val SLOW_MILLIS = 400
private val SLOW = PantrixMotion(fast = SLOW_MILLIS, normal = SLOW_MILLIS, slow = SLOW_MILLIS)

/** How many characters of its key a tag keeps: the library cuts a longer key there. */
private const val TAG_KEY_LENGTH = 32
