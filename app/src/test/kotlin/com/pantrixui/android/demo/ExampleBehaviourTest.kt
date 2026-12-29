package com.pantrixui.android.demo

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.pantrixui.android.components.overlay.snackbar.LocalPantrixSnackbars
import com.pantrixui.android.components.overlay.snackbar.PantrixSnackbarHost
import com.pantrixui.android.components.overlay.snackbar.PantrixSnackbarState
import com.pantrixui.android.demo.samples.ButtonLoadingAndDisabled
import com.pantrixui.android.demo.samples.ButtonSubmitsAForm
import com.pantrixui.android.demo.samples.CommandPaletteConsole
import com.pantrixui.android.demo.samples.JsonViewSearchControlled
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.testing.advanceTimeBy
import com.pantrixui.android.testing.untilShown
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test

/** What an example's words say it does, for examples that were drawn right and did something else. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class ExampleBehaviourTest {
    /** The news that the work is done stays on the screen: it does not go with the work that brings it. */
    @Test
    fun the_news_that_the_work_is_saved_is_seen() = runComposeUiTest {
        example { ButtonLoadingAndDisabled() }
        onNodeWithTag("Button_save").performClick()
        advanceTimeBy(WORK + A_MOMENT)
        onNodeWithText("Kaydedildi").assertExists()
        onNodeWithTag("Button_save").assertIsEnabled()
    }

    /** The form's button loads while the work runs, and not for as long as the snackbar after it stands. */
    @Test
    fun the_form_s_button_loads_while_the_work_runs_and_no_longer() = runComposeUiTest {
        example { ButtonSubmitsAForm() }
        onNodeWithTag("TextField_name").performTextInput("Ada")
        onNodeWithTag("Button_invite").performClick()
        advanceTimeBy(WORK / 2)
        onNodeWithTag("Button_invite").assertIsNotEnabled()
        advanceTimeBy(WORK)
        onNodeWithText("Davet gönderildi").assertExists()
        onNodeWithTag("Button_invite").assertIsEnabled()
    }

    /** Once the search has ended with nothing found, the app's own words for it show, and a button that clears it. */
    @Test
    fun the_console_s_palette_says_that_nothing_matches() = runComposeUiTest {
        example { CommandPaletteConsole() }
        onNodeWithTag("Button_open_console").performClick()
        untilShown()
        onNode(hasSetTextAction()).performTextInput("zzz")
        advanceTimeBy(WORK)
        onNodeWithText("“zzz” için bir şey yok").assertExists()
        onNodeWithTag("Button_clear_search").assertExists()
    }

    /** What a search opened folds when it is emptied, and a line opened by a press meanwhile stays open. */
    @Test
    fun what_a_search_opened_folds_again_when_it_is_emptied() = runComposeUiTest {
        example { JsonViewSearchControlled() }
        line("/shortcuts/0").assertDoesNotExist()
        onNodeWithTag("TextField_settings_search").performTextInput("ctrl")
        waitForIdle()
        line("/shortcuts/0").assertExists()
        line("/notifications").performClick()
        waitForIdle()
        line("/notifications/email").assertExists()
        onNodeWithTag("TextFieldClear_settings_search").performClick()
        waitForIdle()
        line("/shortcuts/0").assertDoesNotExist()
        line("/notifications/email").assertExists()
    }

    private fun ComposeUiTest.line(path: String) = onNodeWithTag("JsonView_searched_settings.Row_$path")

    /** [content] on a page of its own, with the snackbars an example shows. */
    private fun ComposeUiTest.example(content: @Composable () -> Unit) = setContent {
        PantrixTheme {
            val snackbars = remember { PantrixSnackbarState() }
            CompositionLocalProvider(LocalPantrixSnackbars provides snackbars) {
                Box(Modifier.fillMaxSize()) {
                    Column { content() }
                    PantrixSnackbarHost(snackbars)
                }
            }
        }
    }

    private companion object {
        /** How long the examples' work takes, in milliseconds. */
        const val WORK = 2_000L

        const val A_MOMENT = 400L
    }
}
