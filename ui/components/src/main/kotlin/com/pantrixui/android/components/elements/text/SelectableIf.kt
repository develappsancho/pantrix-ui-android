package com.pantrixui.android.components.elements.text

import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.onFocusEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.util.fastAny

/**
 * [content], with the texts in it selectable where [selectable]: by a finger held on them or a pointer drawn over
 * them, and copied by the system's own means.
 *
 * A selection keeps the focus on what holds the selected texts, so that the keys that copy reach it. That makes what
 * holds them a stop for Tab, and one that shows nothing: a reader who goes through a screen by the keyboard would
 * come, once for every selectable text, to a place where nothing is ringed. Here it takes the focus only from a
 * pointer that is down on it, which is how a selection starts, and keeps it until the focus goes elsewhere: Tab
 * passes it over, and comes to whatever inside it can hold the focus.
 */
@Composable
internal fun SelectableIf(
    selectable: Boolean,
    content: @Composable () -> Unit
) {
    if (selectable) {
        val hold = remember { SelectionHold() }
        SelectionContainer(
            modifier = Modifier
                .pointerInput(hold) {
                    awaitPointerEventScope {
                        while (true) {
                            hold.pressed = awaitPointerEvent(PointerEventPass.Initial).changes.fastAny { it.pressed }
                        }
                    }
                }
                .onFocusEvent { hold.focused = it.isFocused }
                .focusProperties { canFocus = hold.pressed || hold.focused },
            content = content
        )
    } else {
        content()
    }
}

/**
 * When what holds the selectable texts takes the focus.
 *
 * @property pressed Whether a pointer is down on it.
 * @property focused Whether it has the focus itself, and nothing inside it.
 */
private class SelectionHold {
    var pressed = false
    var focused = false
}
