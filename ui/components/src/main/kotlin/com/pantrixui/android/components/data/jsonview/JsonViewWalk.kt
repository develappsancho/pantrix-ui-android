package com.pantrixui.android.components.data.jsonview

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Where the focus is in a document, and how it gets from one line to another.
 *
 * A document is one stop for Tab, as a tree is: the focus comes to the line it was on last, and the arrows walk from
 * there. That line is [stop]. Every line where a value starts can hold the focus, and only the stop takes it from
 * Tab.
 *
 * A list builds the lines on the screen and a few around them, and a line that is not built cannot take the focus: a
 * search for the next thing to focus gives up two screens on, and goes to whatever lies after the view. So a line is
 * named here, the list is brought to it where it is not on the screen, and the line takes the focus itself once it is
 * built.
 *
 * @property stop The number of the line Tab stops on, or [NO_LINE] before the focus has been on any: the first line
 *   then is.
 * @property wanted The number of the line the focus is to go to, or [NO_LINE] once that line has taken it.
 */
@Stable
internal class LineWalk(
    private val state: LazyListState,
    private val scope: CoroutineScope
) {
    var stop: Int by mutableIntStateOf(NO_LINE)
        private set

    var wanted: Int by mutableIntStateOf(NO_LINE)
        private set

    /**
     * Sends the focus to [line], which is at [index] of the lines, and makes it the stop. That is its place in the
     * list too: a document has no note over its lines.
     */
    fun goTo(
        index: Int,
        line: JsonLine
    ) {
        stop = line.number
        wanted = line.number
        if (state.layoutInfo.visibleItemsInfo.none { it.key == line.number }) scope.launch { state.scrollToItem(index) }
    }

    /** The line that was wanted has the focus. */
    fun arrived() {
        wanted = NO_LINE
    }

    /** The focus came to the line of this [number] by itself, as Tab brings it: that line is the stop from now on. */
    fun stoppedOn(number: Int) {
        stop = number
    }
}

/**
 * The number of the line Tab stops on among these lines, given the line it [stopped] on last: that line while it is
 * shown, the nearest line before it where it was folded away with what held it, and the first line where it never
 * was anywhere. [NO_LINE] where no line can hold the focus: a text that is not JSON.
 */
internal fun List<JsonLine>.stopFor(stopped: Int): Int {
    val before = lastOrNull { it.walked && it.number <= stopped }
    return (before ?: firstOrNull { it.walked })?.number ?: NO_LINE
}

/**
 * The number of the line Tab comes to among these lines. That is the [stop] while the focus is [inside] the document
 * or the stop is one of the lines the list has on its screen, whose keys are [onScreen]. A list builds the lines on
 * its screen and a line that is not built cannot take the focus: where the stop was scrolled away, Tab would pass
 * the whole document. It comes to the first line on the screen that can hold the focus then.
 */
internal fun List<JsonLine>.entryFor(
    stop: Int,
    inside: Boolean,
    onScreen: List<Any>
): Int {
    if (inside || stop in onScreen) return stop
    val first = onScreen.firstOrNull { key -> key is Int && lineOf(key)?.walked == true }
    return first as? Int ?: stop
}

/** The line of this [number] among these lines, which are in the order of their numbers; null where it is folded. */
private fun List<JsonLine>.lineOf(number: Int): JsonLine? = getOrNull(binarySearchBy(number) { it.number })

/**
 * The line a [key] pressed on the line at [index] sends the focus to, as its place among these lines, or null where
 * the key moves nothing: another key, or an arrow at the end of its way.
 *
 * Down and up are the line after and the line before; Home and End the first line and the last. On an open line the
 * right arrow goes in, to the first thing the line holds, and on any line but an open one the left arrow goes out, to
 * the line that opened what holds it. The line that closes a value is never gone to: it says nothing of its own.
 */
internal fun List<JsonLine>.walkTo(
    key: Key,
    index: Int
): Int? {
    val line = getOrNull(index) ?: return null
    val to = when (key) {
        Key.DirectionDown -> (index + 1..lastIndex).firstOrNull { this[it].walked }
        Key.DirectionUp -> (index - 1 downTo 0).firstOrNull { this[it].walked }
        Key.MoveHome -> indices.firstOrNull { this[it].walked }
        Key.MoveEnd -> indices.lastOrNull { this[it].walked }
        Key.DirectionRight -> (index + 1).takeIf { line.kind == JsonLineKind.Open }
        Key.DirectionLeft -> outOf(index).takeIf { line.kind != JsonLineKind.Open }
        else -> null
    }
    return to?.takeIf { it != index }
}

/** The line that opened what holds the line at [index]: the nearest open line before it that is one level out. */
private fun List<JsonLine>.outOf(index: Int): Int? {
    val level = this[index].level
    return (index - 1 downTo 0).firstOrNull { this[it].kind == JsonLineKind.Open && this[it].level == level - 1 }
}

/**
 * Whether a [key] pressed on [line] folds it or unfolds it: the right arrow on a folded line, and the left arrow on
 * an open one. Enter and Space press the line, as they press any button, and are not asked about here.
 */
internal fun JsonLine.isFoldedBy(key: Key): Boolean = when (key) {
    Key.DirectionRight -> kind == JsonLineKind.Folded
    Key.DirectionLeft -> kind == JsonLineKind.Open
    else -> false
}

/** Whether a [key] is the document's while one of its lines has the focus: an arrow, Home or End. */
internal fun Key.walksADocument(): Boolean = this in WALK_KEYS

private val WALK_KEYS = setOf(
    Key.DirectionDown,
    Key.DirectionUp,
    Key.DirectionRight,
    Key.DirectionLeft,
    Key.MoveHome,
    Key.MoveEnd
)

/** No line: what a walk's stop and its wanted line are while there is none. */
internal const val NO_LINE: Int = 0
