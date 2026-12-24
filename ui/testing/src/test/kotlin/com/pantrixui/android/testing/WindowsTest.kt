package com.pantrixui.android.testing

import android.view.KeyEvent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.test.Test
import kotlin.test.assertEquals

/** What a popup's window is told by Android, and a test on Robolectric has to tell it: a press beside it, and a key. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class WindowsTest {
    private var asked by mutableIntStateOf(0)
    private var pressed by mutableIntStateOf(0)

    @Test
    fun a_press_beside_a_popup_asks_it_to_close_and_presses_nothing() = runComposeUiTest {
        setContent { Screen() }
        waitForIdle()
        pressOutsideThePopup()
        assertEquals(1 to 0, asked to pressed)
    }

    @Test
    fun a_press_a_popup_lets_through_is_heard_by_both() = runComposeUiTest {
        setContent { Screen() }
        waitForIdle()
        pressBesideThePopup(BESIDE)
        assertEquals(1 to 1, asked to pressed)
    }

    /** Escape pressed in a popup's window is the window's back, which asks the popup to close. */
    @Test
    fun a_key_goes_by_the_window_it_is_pressed_in() = runComposeUiTest {
        setContent { Screen() }
        waitForIdle()
        pressAsTheWindowDoes(tag = POPUP, keyCode = KeyEvent.KEYCODE_ESCAPE)
        assertEquals(1, asked)
    }

    @Test
    fun the_screen_leaves_touch_mode_as_a_whole() = runComposeUiTest {
        lateinit var page: InputModeManager
        lateinit var popup: InputModeManager
        setContent {
            page = LocalInputModeManager.current
            Popup(properties = PopupProperties(focusable = true)) {
                popup = LocalInputModeManager.current
                Box(Modifier.testTag(POPUP).size(40.dp))
            }
        }
        waitForIdle()
        leaveTouchModeAsAKeyDoes()
        assertEquals(InputMode.Keyboard to InputMode.Keyboard, page.inputMode to popup.inputMode)
    }

    /** Something to press, and beside it a popup that counts how often it is asked to close. */
    @Composable
    private fun Screen() {
        Column {
            Box(Modifier.testTag(BESIDE).size(80.dp).clickable { pressed++ })
            Popup(onDismissRequest = { asked++ }, properties = PopupProperties(focusable = true)) {
                Box(Modifier.testTag(POPUP).size(40.dp))
            }
        }
    }

    private companion object {
        const val BESIDE = "beside"
        const val POPUP = "popup"
    }
}
