package com.pantrixui.android.components.elements.selection

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.KeyInputModifierNode
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalInputModeManager

/**
 * Has a key that walks a control by itself, an arrow, Home, End, a page key or a letter or a digit typed to go to
 * what starts with it, bring the keyboard into use before the control hears it, so that the focus ring is seen where
 * the key takes the focus.
 *
 * A press takes the ring away, as it should, and Compose brings the keyboard back for the keys it moves the focus by
 * itself, Tab among them. It hears nothing of a key that a control takes: after a press the arrows would walk a tree
 * or a calendar with nothing to show where they are. This goes on what holds the focus, or around it.
 */
internal fun Modifier.walkingShowsTheFocus(): Modifier = this then WalkingShowsTheFocusElement

private data object WalkingShowsTheFocusElement : ModifierNodeElement<WalkingShowsTheFocusNode>() {
    override fun create(): WalkingShowsTheFocusNode = WalkingShowsTheFocusNode()

    override fun update(node: WalkingShowsTheFocusNode) = Unit

    override fun InspectorInfo.inspectableProperties() {
        name = "walkingShowsTheFocus"
    }
}

private class WalkingShowsTheFocusNode :
    Modifier.Node(),
    KeyInputModifierNode,
    CompositionLocalConsumerModifierNode {
    override fun onPreKeyEvent(event: KeyEvent): Boolean {
        val input = currentValueOf(LocalInputModeManager)
        if (event.walks() && input.inputMode != InputMode.Keyboard) input.requestInputMode(InputMode.Keyboard)
        return false
    }

    override fun onKeyEvent(event: KeyEvent): Boolean = false

    /** Whether this is a key going down that may walk a control: with another held it is a shortcut of the app's. */
    private fun KeyEvent.walks(): Boolean {
        val shortcut = isCtrlPressed || isMetaPressed || isAltPressed
        return type == KeyEventType.KeyDown && !shortcut &&
            (key in WALKING || utf16CodePoint.toChar().isLetterOrDigit())
    }
}

private val WALKING = setOf(
    Key.DirectionUp,
    Key.DirectionDown,
    Key.DirectionLeft,
    Key.DirectionRight,
    Key.MoveHome,
    Key.MoveEnd,
    Key.PageUp,
    Key.PageDown
)
