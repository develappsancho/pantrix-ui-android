package com.pantrixui.android.foundation.a11y

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi

/**
 * Shows [content] in a window that is in keyboard mode, as a key pressed on a keyboard plugged into the device puts
 * it: a focus ring shown only to a keyboard is drawn then. A test's window starts in touch mode, as a phone's does.
 */
@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.setKeyboardContent(content: @Composable () -> Unit) {
    setContent {
        val inputModes = LocalInputModeManager.current
        LaunchedEffect(inputModes) { inputModes.requestInputMode(InputMode.Keyboard) }
        content()
    }
    waitForIdle()
}
