package com.pantrixui.android.components.data.common

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import com.pantrixui.android.components.common.folded
import com.pantrixui.android.components.data.treeview.TreeNode

/**
 * What a key pressed on a row does: the row the focus goes [to], the branches it [opens], or the branch it [closes].
 */
@Immutable
internal class TreeMove(
    val to: String? = null,
    val opens: List<String> = emptyList(),
    val closes: String? = null
)

/**
 * What [key], pressed on the row of [at], does in this tree, or null where it does nothing: another key, or an arrow
 * at the end of its way. In a language read from the right, [rtl], the left and the right arrows change places.
 *
 * Down and up are the row after and the row before; Home and End the first row and the last. The arrow that points
 * away from where lines start opens a closed branch, and on an open one goes to its first child; the other closes an
 * open branch, and on any other row goes to the branch it stands in.
 */
internal fun TreeShape.moveFor(
    key: Key,
    at: String,
    rtl: Boolean
): TreeMove? {
    val index = indexOf(at)
    if (index < 0) return null
    val row = rowAt(index)
    return when (key) {
        if (rtl) Key.DirectionLeft else Key.DirectionRight -> inwardsFrom(row)
        if (rtl) Key.DirectionRight else Key.DirectionLeft -> outwardsFrom(row)
        else -> stepTo(key, index)
    }
}

/** The row [key] steps to from the one at [index]: the next, the one before, the first or the last, but its own. */
private fun TreeShape.stepTo(
    key: Key,
    index: Int
): TreeMove? {
    val to = when (key) {
        Key.DirectionDown -> index + 1
        Key.DirectionUp -> index - 1
        Key.MoveHome -> 0
        Key.MoveEnd -> size - 1
        else -> return null
    }
    return if (to != index && to in 0 until size) TreeMove(to = rowAt(to).node.key) else null
}

/** Into the branch of [row]: it opens where it is closed, and the focus goes to its first child where it is open. */
private fun TreeShape.inwardsFrom(row: TreeRowAt): TreeMove? {
    val node = row.node
    return when {
        !node.hasChildren -> null
        node.key !in open -> TreeMove(opens = listOf(node.key))
        else -> firstChildOf(node)?.let { TreeMove(to = it.key) }
    }
}

/** Out of [row]: an open branch closes, and from any other row the focus goes to the branch it stands in. */
private fun TreeShape.outwardsFrom(row: TreeRowAt): TreeMove? = when {
    row.node.hasChildren && row.node.key in open -> TreeMove(closes = row.node.key)
    else -> row.parent?.let { TreeMove(to = it.key) }
}

/**
 * What a letter [typed] on the row of [at] does: `*` opens every closed branch beside the row, in the branch it
 * stands in, and any other letter sends the focus to the next row whose label starts with it, folded as [language]
 * folds it, after the row and round from the top again. Null where it does nothing.
 */
internal fun TreeShape.typedOn(
    typed: Char,
    at: String,
    language: String
): TreeMove? {
    val index = indexOf(at)
    return when {
        index < 0 -> null
        typed == '*' -> closedBesideOf(rowAt(index))
        else -> nextStartingWith(typed, index, language)
    }
}

/** Opens every closed branch beside [row], in the branch it stands in: null where there is none. */
private fun TreeShape.closedBesideOf(row: TreeRowAt): TreeMove? {
    val beside = besideOf(row).filter { it.hasChildren && it.key !in open }
    return TreeMove(opens = beside.map { it.key }).takeIf { beside.isNotEmpty() }
}

/**
 * The row after the one at [index], round from the top, whose label starts with [typed] as [language] folds it: of the
 * shape's [TreeShape.typedReach] rows after it.
 */
private fun TreeShape.nextStartingWith(
    typed: Char,
    index: Int,
    language: String
): TreeMove? {
    val turkic = language == "tr" || language == "az"
    val letter = typed.folded(turkic)
    val next = (1..minOf(typedReach, size - 1)).asSequence()
        .map { rowAt((index + it) % size) }
        .firstOrNull { it.node.label.firstOrNull()?.folded(turkic) == letter }
    return next?.let { TreeMove(to = it.node.key) }
}

/**
 * Where the focus is in a tree, and how it gets from one row to another.
 *
 * A tree is one stop for Tab: the focus comes to the row it was on last, and the arrows walk from there. That row is
 * [stopped]. Every row can hold the focus, and only the stop takes it from Tab; a row is sent the focus by naming it
 * [wanted], and takes it itself once it is told.
 *
 * @property stopped The key of the row the focus was on last, or null before it has been on any.
 * @property wanted The key of the row the focus is to go to, or null once that row has taken it.
 * @property holding The key of the row that has the focus now, or null while none has.
 */
@Stable
internal class TreeWalk {
    var stopped: String? by mutableStateOf(null)
        private set

    var wanted: String? by mutableStateOf(null)
        private set

    var holding: String? by mutableStateOf(null)
        private set

    /** Sends the focus to the row of [key]: the row takes it, and is the stop from then on. */
    fun goTo(key: String) {
        wanted = key
    }

    /** The row that was wanted has the focus. */
    fun arrived() {
        wanted = null
    }

    /** The focus came to the row of [key] by itself, as Tab or a press brings it: that row is the stop from now on. */
    fun stoppedOn(key: String) {
        stopped = key
        holding = key
    }

    /** The focus left the row of [key]: it is still the stop, and no longer holds the focus. */
    fun leftBy(key: String) {
        if (holding == key) holding = null
    }
}
