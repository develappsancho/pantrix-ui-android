package com.pantrixui.android.foundation.keyboard

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.SuspendingPointerInputModifierNode
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalFocusManager

/**
 * Clears the focus when the user taps this node where nothing under the tap takes the tap itself: a text field gives
 * its focus up, and the software keyboard goes with it.
 *
 * A screen or an app puts it on its root, under everything it shows:
 *
 * ```
 * Column(Modifier.fillMaxSize().clearFocusOnTap()) {
 *     PantrixTextArea(state = comment, label = stringResource(R.string.comment))
 *     PantrixButton(text = stringResource(R.string.send), onClick = ::send)
 * }
 * ```
 *
 * A tap on empty room, on a text or on a picture clears the focus, as a reader expects of a form: the keyboard goes
 * away without a press of the system's back key, which would also leave the screen where nothing has the focus. A
 * tap that something under it takes is left to that: a button does what it does, and a press in a text field moves
 * its caret. A drag that scrolls is no tap, and leaves the focus where it is.
 */
public fun Modifier.clearFocusOnTap(): Modifier = this then ClearFocusOnTapElement

private data object ClearFocusOnTapElement : ModifierNodeElement<ClearFocusOnTapNode>() {
    override fun create(): ClearFocusOnTapNode = ClearFocusOnTapNode()

    override fun update(node: ClearFocusOnTapNode): Unit = Unit

    override fun InspectorInfo.inspectableProperties() {
        name = "clearFocusOnTap"
    }
}

/**
 * Hears a tap that nothing under it took: the pointer is given to what is under it first, and a press that a control
 * took is not one this node sees.
 */
private class ClearFocusOnTapNode :
    DelegatingNode(),
    CompositionLocalConsumerModifierNode {
    init {
        delegate(
            SuspendingPointerInputModifierNode {
                detectTapGestures(onTap = { currentValueOf(LocalFocusManager).clearFocus() })
            }
        )
    }
}
