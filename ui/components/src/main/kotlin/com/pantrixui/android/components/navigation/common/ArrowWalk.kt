package com.pantrixui.android.components.navigation.common

import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalFocusManager
import com.pantrixui.android.components.elements.selection.walkingShowsTheFocus

/**
 * Has the arrow keys walk what this holds: the up and the down arrow in a column ([Orientation.Vertical]), the left
 * and the right one in a row.
 *
 * An arrow takes the focus to the next destination and chooses nothing: Enter or Space presses the one that has it.
 * A walk stops at the first destination and at the last, so that holding an arrow down does not leave for the page.
 * Every destination stays a stop of Tab's, and the arrows across the walk do what they do without it.
 */
@Composable
internal fun Modifier.walkedByArrows(orientation: Orientation): Modifier {
    val focus = LocalFocusManager.current
    return walkingShowsTheFocus()
        .onKeyEvent { event ->
            val way = event.wayAlong(orientation)
            way != null && focus.moveFocus(way)
        }
        .focusProperties {
            onExit = { if (requestedFocusDirection.isAlong(orientation)) cancelFocusChange() }
        }
        .focusGroup()
}

/** Where a plain arrow going down walks to along [orientation], or null for any other key and one held with another. */
private fun KeyEvent.wayAlong(orientation: Orientation): FocusDirection? {
    val heldWithAnother = isShiftPressed || isCtrlPressed || isAltPressed || isMetaPressed
    if (type != KeyEventType.KeyDown || heldWithAnother) return null
    return when (key) {
        Key.DirectionUp -> FocusDirection.Up
        Key.DirectionDown -> FocusDirection.Down
        Key.DirectionLeft -> FocusDirection.Left
        Key.DirectionRight -> FocusDirection.Right
        else -> null
    }?.takeIf { it.isAlong(orientation) }
}

private fun FocusDirection.isAlong(orientation: Orientation): Boolean = when (orientation) {
    Orientation.Vertical -> this == FocusDirection.Up || this == FocusDirection.Down
    Orientation.Horizontal -> this == FocusDirection.Left || this == FocusDirection.Right
}
