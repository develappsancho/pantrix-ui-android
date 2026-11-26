package com.pantrixui.android.components.overlay.tooltip

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Whether a [PantrixTooltip] is up, and the handle that brings it up and puts it away.
 *
 * A tooltip brings itself up when a pointer rests on what it names, when that takes the keyboard's focus and when a
 * press is held on it, and it goes as the pointer or the focus leaves, on a press and on Escape. Every one of those
 * throws this one switch, so [visible] is the whole truth about the tooltip.
 *
 * A screen that shows one of its own accord, a hint on the first run or a name beside a control it has just changed,
 * holds the state itself and calls [show] and [dismiss]:
 *
 * ```
 * val hint = rememberPantrixTooltipState()
 * LaunchedEffect(firstRun) { if (firstRun) hint.show() }
 * PantrixTooltip(text = stringResource(R.string.refresh), state = hint, tagKey = "refresh") {
 *     PantrixIconButton(imageVector = PantrixIcons.Refresh, contentDescription = …, onClick = onRefresh)
 * }
 * ```
 *
 * Hold it with [rememberPantrixTooltipState].
 */
@Stable
public class PantrixTooltipState internal constructor(visible: Boolean) {
    /**
     * Whether the tooltip is up. A tooltip that is turned off, or whose control is under a dialog or another modal
     * layer, is put away, and this is false then.
     */
    public var visible: Boolean by mutableStateOf(visible)
        private set

    /** Brings the tooltip up. Showing one that is up changes nothing. */
    public fun show() {
        visible = true
    }

    /** Puts the tooltip away. Dismissing one that is away changes nothing. */
    public fun dismiss() {
        visible = false
    }

    /** Puts the tooltip away where it is up, and brings it up where it is not. */
    public fun toggle() {
        visible = !visible
    }
}

/**
 * Remembers a [PantrixTooltipState]. Give it to [PantrixTooltip] to show and hide that tooltip from the screen around
 * it.
 *
 * @param initiallyVisible whether the tooltip is up the first time it is composed.
 */
@Composable
public fun rememberPantrixTooltipState(initiallyVisible: Boolean = false): PantrixTooltipState =
    remember { PantrixTooltipState(initiallyVisible) }
