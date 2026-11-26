package com.pantrixui.android.components.data.codeeditor

import android.text.InputType
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.InterceptPlatformTextInput
import androidx.compose.ui.platform.PlatformTextInputInterceptor
import androidx.compose.ui.platform.PlatformTextInputMethodRequest
import androidx.compose.ui.platform.PlatformTextInputSession

/**
 * [content], whose text field asks the keyboard for no suggestions of words: code is not words, and a strip of them
 * over a phone's keyboard takes room from the code and offers what it does not mean.
 *
 * Compose asks for none of its own: turning the keyboard's corrections off leaves its suggestions on.
 */
@Composable
internal fun WithoutSuggestions(content: @Composable () -> Unit) {
    InterceptPlatformTextInput(interceptor = NoSuggestions, content = content)
}

/**
 * Passes each request for the keyboard on as one for text that is seen as it is typed and wants no suggestions, as a
 * terminal's asks.
 *
 * Gboard reads `TYPE_TEXT_FLAG_NO_SUGGESTIONS` alone as no suggestions while typing, and still offers them for the
 * word a press puts the caret in. With `TYPE_TEXT_VARIATION_VISIBLE_PASSWORD` it shows none, and a row of digits over
 * the letters, without its voice and emoji keys (seen on the emulator). The variation is the keyboard's alone: what an
 * autofill service is told of a field is read from its semantics, where Compose marks a password
 * (`PopulateViewStructure.android.kt`), and the editor is none.
 */
private object NoSuggestions : PlatformTextInputInterceptor {
    override suspend fun interceptStartInputMethod(
        request: PlatformTextInputMethodRequest,
        nextHandler: PlatformTextInputSession
    ): Nothing {
        val withoutSuggestions = PlatformTextInputMethodRequest { attributes: EditorInfo ->
            val connection = request.createInputConnection(attributes)
            attributes.inputType = (attributes.inputType and InputType.TYPE_MASK_VARIATION.inv()) or
                InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD or
                InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            connection
        }
        nextHandler.startInputMethod(withoutSuggestions)
    }
}
