package com.pantrixui.android.components

import android.text.InputType
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.codeeditor.CodeEditorState
import com.pantrixui.android.components.data.codeeditor.PantrixCodeEditor
import com.pantrixui.android.foundation.theme.PantrixTheme
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * What the code editor asks of Android's keyboard: text seen as it is typed, with no suggestions of words. Gboard
 * shows a strip of them over a field that asks only for no suggestions, and none over this one.
 */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [ROBOLECTRIC_SDK])
class CodeEditorOnAndroidTest {
    @Test
    fun the_keyboard_is_asked_for_no_suggestions() = runComposeUiTest {
        lateinit var view: View
        setContent {
            view = LocalView.current
            PantrixTheme(darkTheme = false) {
                PantrixCodeEditor(
                    state = CodeEditorState("{}"),
                    modifier = Modifier.width(300.dp).height(200.dp),
                    tagKey = "code"
                )
            }
        }
        onNodeWithTag("CodeEditor_code").requestFocus()
        waitForIdle()
        val asked = EditorInfo()
        runOnUiThread { view.onCreateInputConnection(asked) }
        val type = asked.inputType
        assertEquals(InputType.TYPE_CLASS_TEXT, type and InputType.TYPE_MASK_CLASS)
        assertEquals(InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD, type and InputType.TYPE_MASK_VARIATION)
        assertEquals(InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, type and InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS)
        assertEquals(InputType.TYPE_TEXT_FLAG_MULTI_LINE, type and InputType.TYPE_TEXT_FLAG_MULTI_LINE)
    }
}

private const val ROBOLECTRIC_SDK = 34
