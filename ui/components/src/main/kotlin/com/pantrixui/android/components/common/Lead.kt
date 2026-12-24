package com.pantrixui.android.components.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalInputModeManager

/**
 * What a component is worked with besides a finger: what it offers a mouse and a keyboard goes by this, since a phone
 * or a tablet may be given both.
 *
 * @property pointer Whether a mouse leads: while one was the last to point at the component.
 * @property keys Whether a keyboard leads: while a key was the last thing pressed.
 * @property watched What the component wears for [pointer] to be told of a mouse.
 */
@Immutable
internal class Lead(
    val pointer: Boolean,
    val keys: Boolean,
    val watched: Modifier
)

/** What leads the component this is called in. */
@Composable
internal fun rememberLead(): Lead {
    var mouse by remember { mutableStateOf(false) }
    val watched = remember {
        Modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull() ?: continue
                    mouse = change.type == PointerType.Mouse
                }
            }
        }
    }
    return Lead(pointer = mouse, keys = keysLead(), watched = watched)
}

/** Whether a keyboard leads: [Lead.keys], for a component that asks nothing of a mouse. */
@Composable
internal fun keysLead(): Boolean = LocalInputModeManager.current.inputMode == InputMode.Keyboard
