package com.pantrixui.android.components.elements.selection

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.key.Key

/**
 * The one part of a control that Tab stops on, in a control that is one stop for Tab: a row of tabs, a radio group, a
 * segment button. It is [chosen] when that part can be chosen, or else the first part that can be, or [NO_PART] when
 * none can: a part that cannot be chosen takes no focus.
 */
internal fun <T> List<T>.stopFor(
    chosen: Int,
    enabled: (T) -> Boolean
): Int = if (getOrNull(chosen)?.let(enabled) == true) chosen else indexOfFirst(enabled)

/**
 * The part an arrow [key] pressed on the part at [from] chooses, or [NO_PART] for another key. Right is the next part
 * and left the previous one, the other way round right to left; down and up are the next and the previous, as they are
 * in a radio group, in both orientations.
 */
internal fun <T> List<T>.arrowTarget(
    key: Key,
    from: Int,
    ltr: Boolean,
    enabled: (T) -> Boolean
): Int = when (key) {
    Key.DirectionRight -> step(from, if (ltr) 1 else -1, enabled)
    Key.DirectionLeft -> step(from, if (ltr) -1 else 1, enabled)
    Key.DirectionDown -> step(from, 1, enabled)
    Key.DirectionUp -> step(from, -1, enabled)
    else -> NO_PART
}

/**
 * The next part that can be chosen, [delta] steps from [from] and round from the end to the start. It is [from] itself
 * when no other part can be: the arrows then stay where they are.
 */
internal fun <T> List<T>.step(
    from: Int,
    delta: Int,
    enabled: (T) -> Boolean
): Int = (1 until size).map { steps -> (from + steps * delta).mod(size) }.firstOrNull { enabled(this[it]) } ?: from

/**
 * Moves the focus to the control's one stop when the stop moves while one of its parts has the focus.
 *
 * The stop is the chosen part, and a part that is no longer the stop cannot hold the focus. So when the choice changes
 * under a focused part, by a key, a press or the app, the focus would be lost: it goes to the new stop instead. A
 * control that has no focus takes none: a choice made while the user is somewhere else leaves them there, including
 * one a key asked for earlier and the app made only later.
 */
@Composable
internal fun FocusGoesWithTheStop(
    focusRequesters: List<FocusRequester>,
    tabStop: Int,
    focused: Boolean
) {
    // [focused] is read as the composition that moves the stop sees it: the part that holds the focus loses it as soon
    // as this composition is applied, before the effect runs.
    LaunchedEffect(tabStop) {
        if (focused) focusRequesters.getOrNull(tabStop)?.requestFocus()
    }
}

/** No part: what a search for one returns when it finds none. */
internal const val NO_PART = -1
