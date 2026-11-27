package com.pantrixui.android.demo

import android.view.KeyEvent
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.click
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import com.pantrixui.android.demo.catalog.DemoLanguage
import com.pantrixui.android.demo.catalog.LocalDemoLanguage
import com.pantrixui.android.demo.navigation.DemoComponent
import com.pantrixui.android.demo.page.ComponentExamples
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
 * The page "Sheet": each example opens a sheet, and the "Son olay" line of its card says what came of it. A sheet
 * never closes itself, so what closes one here is the example's own code, and the line is how that is seen. Every card
 * has a line of its own: what one sheet did is not written under another.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class SheetSamplesTest {
    @Test
    fun a_choice_in_the_sort_sheet_closes_it_and_says_what_was_chosen() = runComposeUiTest {
        setContent { Page() }
        assertEquals("Son olay: henüz yok", result(of = "SheetSorting"))
        onNodeWithTag("Sheet_sort_by").assertDoesNotExist()

        onNodeWithTag("Button_open_sort").performScrollTo().performClick()
        untilShown()
        onNodeWithTag("Sheet_sort_by").assertExists()
        onNodeWithTag("RadioGroup_sort.RadioButton_size").performClick()
        waitForIdle()
        onNodeWithTag("Sheet_sort_by").assertDoesNotExist()
        assertEquals("Son olay: Sıralama: Boyut", result(of = "SheetSorting"))
        onNodeWithText("Sırala: Boyut").assertExists()
    }

    @Test
    fun a_drag_down_the_scrim_and_escape_close_the_sort_sheet() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("Button_open_sort").performScrollTo().performClick()
        untilShown()
        onNodeWithText("Sırala").performTouchInput { slowDrag(Offset(0f, 200f)) }
        waitForIdle()
        onNodeWithTag("Sheet_sort_by").assertDoesNotExist()
        assertEquals("Son olay: Sıralama sheet'i kapatıldı", result(of = "SheetSorting"))

        onNodeWithTag("Button_open_sort").performClick()
        untilShown()
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        waitForIdle()
        onNodeWithTag("Sheet_sort_by").assertDoesNotExist()

        // Opened by a press, the sheet took no focus; a key goes to what has it, so an option is given it first.
        onNodeWithTag("Button_open_sort").performClick()
        untilShown()
        onNodeWithTag("RadioGroup_sort.RadioButton_name").requestFocus()
        pressAsTheWindowDoes("RadioGroup_sort.RadioButton_name", KeyEvent.KEYCODE_ESCAPE)
        waitForIdle()
        onNodeWithTag("Sheet_sort_by").assertDoesNotExist()
    }

    @Test
    fun the_form_saves_the_note_and_cannot_save_an_empty_one() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("Button_open_note").performScrollTo().performClick()
        untilShown()
        onNodeWithTag("Button_save_note").assertIsNotEnabled()

        onNodeWithTag("TextField_note").performTextInput("Pazartesi gönder")
        onNodeWithTag("Button_save_note").assertIsEnabled().performClick()
        waitForIdle()
        onNodeWithTag("Sheet_note").assertDoesNotExist()
        assertEquals("Son olay: Not: Pazartesi gönder", result(of = "SheetWithForm"))
    }

    /**
     * A sheet is still drawn while it leaves, so the form empties its field as the sheet is opened and not as the note
     * is saved: on the way out the note is as it was typed and "Kaydet" as it was, and the next sheet starts empty.
     */
    @Test
    fun the_note_stays_as_typed_while_the_sheet_leaves_and_the_next_sheet_starts_empty() = runComposeUiTest {
        setContent { Page(motion = SLOW) }
        onNodeWithTag("Button_open_note").performScrollTo().performClick()
        untilShown()
        waitForIdle()
        onNodeWithTag("TextField_note").performTextInput("Pazartesi gönder")

        mainClock.autoAdvance = false
        onNodeWithTag("Button_save_note").performClick()
        advanceTimeBy(SLOW_MILLIS / 2L)
        // Half way out: the note has been saved, and the sheet is still there with it.
        assertEquals("Son olay: Not: Pazartesi gönder", result(of = "SheetWithForm"))
        onNodeWithTag("Sheet_note").assertExists()
        assertEquals("Pazartesi gönder", onNodeWithTag("TextField_note").fetchSemanticsNode().editableText())
        onNodeWithTag("Button_save_note").assertIsEnabled()

        mainClock.autoAdvance = true
        waitForIdle()
        onNodeWithTag("Sheet_note").assertDoesNotExist()

        onNodeWithTag("Button_open_note").performClick()
        untilShown()
        waitForIdle()
        assertEquals("", onNodeWithTag("TextField_note").fetchSemanticsNode().editableText())
        onNodeWithTag("Button_save_note").assertIsNotEnabled()
    }

    /**
     * The focus stays where it was under the sheet, and is there when the sheet has closed: a press on a button takes
     * none by touch, so it is the field the user was typing in.
     */
    @Test
    fun what_had_the_focus_on_the_page_has_it_again_when_the_sheet_has_closed() = runComposeUiTest {
        setContent { Page(touch = true) }
        onNodeWithTag("TextField_page_search").performScrollTo().performClick()
        onNodeWithTag("TextField_page_search").performTextInput("rapor")
        // The window is no taller than a tablet's on its side: the button below the field is brought into it.
        onNodeWithTag("Button_open_filters").performScrollTo().performClick()
        untilShown()
        onNodeWithTag("Sheet_filters").assertExists()

        onNodeWithTag("Row_filter_1").performClick()
        waitForIdle()
        onNodeWithTag("Sheet_filters").assertDoesNotExist()
        assertEquals("Son olay: Süzgeç: Son 7 gün", result(of = "SheetOverTheKeyboard"))
        onNodeWithTag("TextField_page_search").assertIsFocused()
        assertEquals("rapor", onNodeWithTag("TextField_page_search").fetchSemanticsNode().editableText())
    }

    /** As a phone starts, by touch: the list opens with its top at the middle of the window. */
    @Test
    fun the_list_of_countries_opens_half_way_and_a_choice_closes_it() = runComposeUiTest {
        setContent { Page(touch = true) }
        onNodeWithTag("Button_open_countries").performScrollTo().performClick()
        untilShown()
        waitForIdle()
        assertEquals(window().center.y, onNodeWithText("Ülke").fetchSemanticsNode().boundsInRoot.top, HEADER)

        // A screen reader cannot drag: it opens the sheet fully with the action the sheet offers.
        val expand = SemanticsMatcher.keyIsDefined(SemanticsActions.Expand)
        onNode(expand).performSemanticsAction(SemanticsActions.Expand)
        waitForIdle()
        assertTrue(sheet("Sheet_country").top == window().top, "the sheet is at ${sheet("Sheet_country").top}")

        onNodeWithTag("Row_country_0").performClick()
        waitForIdle()
        onNodeWithTag("Sheet_country").assertDoesNotExist()
        assertEquals("Son olay: Ülke: Almanya", result(of = "SheetHalfOpenList"))
    }

    @Test
    fun the_search_fills_the_window_and_shows_the_files_that_match() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("Button_open_search").performScrollTo().performClick()
        untilShown()
        waitForIdle()
        assertEquals(window().top, sheet("Sheet_search").top)
        assertEquals(window().bottom, sheet("Sheet_search").bottom)
        // A row is tagged by its file's place in the list, whatever a search leaves of the list.
        onNodeWithTag("Row_file_1").assertTextEquals("Bütçe.xlsx")

        onNodeWithTag("TextField_query").performTextInput("pdf")
        waitForIdle()
        onNodeWithTag("Row_file_1").assertDoesNotExist()
        onNodeWithTag("Row_file_0").assertTextEquals("Rapor.pdf")
        onNodeWithTag("Row_file_4").assertTextEquals("Sözleşme.pdf").performClick()
        waitForIdle()
        assertEquals("Son olay: Açılan dosya: Sözleşme.pdf", result(of = "SheetFullScreen"))
    }

    /** The search is emptied as its sheet is opened: a sheet opened again starts with every file and no search. */
    @Test
    fun the_search_starts_empty_each_time_its_sheet_opens() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("Button_open_search").performScrollTo().performClick()
        untilShown()
        waitForIdle()
        onNodeWithTag("TextField_query").performTextInput("pdf")
        waitForIdle()
        onNodeWithTag("Row_file_1").assertDoesNotExist()
        onNodeWithTag("Row_file_0").performClick()
        waitForIdle()
        onNodeWithTag("Sheet_search").assertDoesNotExist()

        onNodeWithTag("Button_open_search").performClick()
        untilShown()
        waitForIdle()
        assertEquals("", onNodeWithTag("TextField_query").fetchSemanticsNode().editableText())
        onNodeWithTag("Row_file_1").assertTextEquals("Bütçe.xlsx")
    }

    /**
     * A file's name is written otherwise in another language, and its row's tag is not: the English page has the same
     * tags on the same rows.
     */
    @Test
    fun the_rows_of_the_search_have_the_same_tags_in_english() = runComposeUiTest {
        setContent { Page(language = DemoLanguage.English) }
        onNodeWithTag("Button_open_search").performScrollTo().performClick()
        untilShown()
        waitForIdle()
        onNodeWithTag("Row_file_1").assertTextEquals("Budget.xlsx")
        onNodeWithTag("Row_file_4").assertTextEquals("Contract.pdf").performClick()
        waitForIdle()
        assertEquals("Last event: Opened file: Contract.pdf", result(of = "SheetFullScreen"))
    }

    /** The one that cannot be dismissed stays through a drag, the scrim and Escape, and goes with an action. */
    @Test
    fun the_required_choice_stays_until_an_action_is_taken() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("Button_open_permission").performScrollTo().performClick()
        untilShown()
        onNodeWithText("Bildirimlere izin ver").performTouchInput { slowDrag(Offset(0f, 300f)) }
        onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }
        // Tuş odaktaki düğüme gider: odak verilmeden gönderilen bir Escape hiçbir sheet'i kapatmaz ve bu satır,
        // kapanmaması gereken sheet için hiçbir şey kanıtlamazdı.
        onNodeWithTag("Button_allow").requestFocus()
        pressAsTheWindowDoes("Button_allow", KeyEvent.KEYCODE_ESCAPE)
        waitForIdle()
        onNodeWithTag("Sheet_permission").assertExists()
        assertEquals("Son olay: henüz yok", result(of = "SheetRequiredChoice"))

        onNodeWithTag("Button_not_now").performClick()
        waitForIdle()
        onNodeWithTag("Sheet_permission").assertDoesNotExist()
        assertEquals("Son olay: Bildirim izni ertelendi", result(of = "SheetRequiredChoice"))
    }

    @Test
    fun the_details_open_at_the_side_and_the_close_button_closes_them() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("Button_open_details").performScrollTo().performClick()
        untilShown()
        waitForIdle()
        val sheet = sheet("Sheet_details")
        assertEquals(window().right, sheet.right)
        assertEquals(window().height, sheet.height)
        onNodeWithText("2,4 MB").assertExists()

        onNodeWithTag("SheetClose_details").performClick()
        waitForIdle()
        onNodeWithTag("Sheet_details").assertDoesNotExist()
        assertEquals("Son olay: Ayrıntı sheet'i kapatıldı", result(of = "SheetSideDetails"))
    }

    @Test
    fun the_profile_is_saved_from_the_side_sheet() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("Button_open_profile").performScrollTo().performClick()
        untilShown()
        onNodeWithTag("TextField_title").performTextInput(" ve yazar")
        onNodeWithTag("Button_save_profile").performClick()
        waitForIdle()
        onNodeWithTag("Sheet_profile").assertDoesNotExist()
        assertEquals("Son olay: Profil: Ada Yılmaz, Tasarımcı ve yazar", result(of = "SheetSideForm"))
    }

    /** A colour that is given is the sheet's, here the app's own violet. */
    @Test
    fun the_coloured_sheet_is_drawn_in_the_app_s_own_colours() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("Button_open_pro").performScrollTo().performClick()
        untilShown()
        assertEquals(PantrixPalette.Violet.shade900, inkOf("Pro'ya geç"))
    }

    /** A style of the call's own: the sheet is as wide as it says and no wider, in the middle of the bottom edge. */
    @Test
    fun the_sheet_with_a_style_of_its_own_is_as_wide_as_that_style_lets_it_be() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("Button_open_export").performScrollTo().performClick()
        untilShown()
        waitForIdle()
        val sheet = sheet("Sheet_export")
        assertEquals(with(density) { 420.dp.toPx() }, sheet.width)
        assertEquals(window().center.x, sheet.center.x)
        assertEquals(window().bottom, sheet.bottom)

        onNodeWithTag("Row_export_0").performClick()
        waitForIdle()
        onNodeWithTag("Sheet_export").assertDoesNotExist()
    }

    /** Opened from the dark part of a light page, the sheet is dark: it is called inside that part's theme. */
    @Test
    fun the_sheet_of_the_other_part_is_drawn_in_that_part_s_theme() = runComposeUiTest {
        setContent { Page() }
        onNodeWithTag("Button_open_sheet_in_part").performScrollTo().performClick()
        untilShown()
        assertEquals(PantrixColors.Dark.textPrimary, inkOf("Paylaş"))

        onNodeWithTag("Row_share_0").performClick()
        waitForIdle()
        assertEquals("Son olay: Paylaşıldı: Bağlantıyı kopyala", result(of = "SheetInTheOtherTheme"))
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

    /** The colour the text [text] is drawn in. */
    private fun ComposeUiTest.inkOf(text: String): Color {
        val results = mutableListOf<TextLayoutResult>()
        onNodeWithText(text, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.single().layoutInput.style.color
    }

    private fun SemanticsNode.editableText(): String = config[SemanticsProperties.EditableText].text

    private fun ComposeUiTest.window(): Rect = onNode(isDialog()).fetchSemanticsNode().boundsInRoot

    private fun ComposeUiTest.sheet(tag: String): Rect = onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot
}

/**
 * The page as the app shows it: light, in Turkish unless another [language] is asked for, and with motion off, so that
 * a sheet is there at once, unless a [motion] is given. By [touch], as a phone starts: nothing takes the focus as a
 * sheet opens.
 */
@Composable
private fun Page(
    touch: Boolean = false,
    language: DemoLanguage = DemoLanguage.Turkish,
    motion: PantrixMotion = PantrixMotion(reduceMotion = true)
) {
    CompositionLocalProvider(LocalDemoLanguage provides language) {
        PantrixTheme(darkTheme = false, motion = motion, locale = language.locale) {
            if (touch) {
                val inputModeManager = LocalInputModeManager.current
                SideEffect { inputModeManager.requestInputMode(InputMode.Touch) }
            }
            ComponentExamples(DemoComponent.Sheet, Modifier.verticalScroll(rememberScrollState()))
        }
    }
}

/** A drag in small steps that holds still before lifting, so that it is judged by how far it went and not how fast. */
private fun TouchInjectionScope.slowDrag(by: Offset) {
    down(center)
    repeat(DRAG_STEPS) { moveBy(by / DRAG_STEPS.toFloat(), delayMillis = 30) }
    advanceEventTime(durationMillis = 500)
    up()
}

private const val DRAG_STEPS = 20

/** A motion slow enough to look at a sheet while it leaves: every one of its durations is [SLOW_MILLIS]. */
private const val SLOW_MILLIS = 400
private val SLOW = PantrixMotion(fast = SLOW_MILLIS, normal = SLOW_MILLIS, slow = SLOW_MILLIS)

/** How many characters of its key a tag keeps: the library cuts a longer key there. */
private const val TAG_KEY_LENGTH = 32

/**
 * How far under the sheet's own top its title stands, at the most: the handle's row and the gap under it. Android's
 * strip of scrim stands over the sheet.
 */
private const val HEADER = 48f + 56f + 2f
