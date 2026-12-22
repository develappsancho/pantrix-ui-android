package com.pantrixui.android.foundation.adaptive

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.runtime.Composable
import androidx.compose.runtime.NonSkippableComposable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpSize

/**
 * A box that tells its content the room it is given, as a window is told: for a component that changes with the room
 * it has and not with the window. A table that is a list where it is narrow asks its own box, since inside a narrow
 * pane of a wide window the window is still wide:
 * ```
 * BoxWithPantrixWindow(modifier) { box ->
 *     val withDate = box.widthClass >= WindowWidthClass.Expanded
 *     if (box.isNarrow) OrderList(orders) else OrderTable(orders, withDate)
 * }
 * ```
 * The box is `BoxWithConstraints` underneath, and what it tells is the most room it may take: its `maxWidth` and
 * `maxHeight`. Whatever a screen asks the window, the [content] asks the window it is given: `isNarrow`, `byWidth`,
 * `widthClass >= …`.
 *
 * - The box is classed by [breakpoints], which are those of the window in effect unless given: a product that classes
 *   its window by bounds of its own has its components classed by the same.
 * - A reader of a class of the box is composed again when that class changes, and not at every size as the content of
 *   `BoxWithConstraints` is. A reader of its `size` follows every change. The box is one object while its room
 *   changes.
 * - Inside a page that scrolls there is no end to the height a box may take: its height class is Expanded and it is
 *   never short. Ask the box about the width and the window about the height.
 * - The box is flat. A fold is the window's, and where it crosses the box is not known here: ask the window.
 * - `PantrixTheme.window` and [responsive] inside the box still ask the window. Where everything inside is to ask the
 *   box instead, a pane whose content is a screen of its own, hand the box on:
 *   `CompositionLocalProvider(LocalPantrixWindow provides box) { … }`.
 *
 * Like `BoxWithConstraints`, the box composes its content while it is measured, so it cannot be asked its intrinsic
 * size: it does not go in a row or a column that is sized by `IntrinsicSize`.
 *
 * @param modifier The box's own modifier. The room it tells is the room this leaves it.
 * @param contentAlignment Where the content is placed in the box when it is smaller than the box.
 * @param propagateMinConstraints Whether the content is to be at least as large as the least size of the box.
 * @param breakpoints The bounds the box is classed by.
 * @param content The box's content, given the room as a window.
 */
@Composable
@NonSkippableComposable
public fun BoxWithPantrixWindow(
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    propagateMinConstraints: Boolean = false,
    breakpoints: PantrixBreakpoints = LocalPantrixWindow.current.breakpoints,
    content: @Composable (box: PantrixWindow) -> Unit
) {
    // The content as its caller last composed it, written each time the caller is composed: never skipped, since a
    // caller composed again hands the same lambda with a new body. A lambda's new body is not sure to reach a scope
    // of the box's own composition by itself: a sidebar composed again while its scaffold was measured, as the room
    // changed, went on drawing the row it was first told. A state read there is.
    val latest = remember { mutableStateOf(content, neverEqualPolicy()) }
    latest.value = content
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = contentAlignment,
        propagateMinConstraints = propagateMinConstraints
    ) {
        // This block is composed again at every size. The content is not: it is given the same window each time,
        // whose classes are state derived from the room, and is composed again when what it read of it changes.
        val room = rememberUpdatedState(DpSize(maxWidth, maxHeight))
        val box = remember(breakpoints) { BoxWindow(room, breakpoints) }
        RoomContent(box, latest)
    }
}

/**
 * The content of the box, behind a call that is skipped while the box is the same. Called straight from the block
 * above, a content that read a class would be composed again at every size: the block has just written the room, and
 * a scope composed by the call of its parent is not asked whether the derived value it read has changed. Behind a
 * skipped call it is asked, and is left alone while the class stands. The [content] is read here, so that each new
 * one its caller writes composes it again.
 */
@Composable
private fun RoomContent(
    box: PantrixWindow,
    content: State<@Composable (box: PantrixWindow) -> Unit>
) {
    content.value(box)
}

/**
 * The room a box is given, read when asked. The classes are derived state, as those of the theme's window are: a room
 * that changes within a class tells their readers nothing.
 */
private class BoxWindow(
    private val room: State<DpSize>,
    override val breakpoints: PantrixBreakpoints
) : PantrixWindow {
    override val size: DpSize get() = room.value

    override val widthClass: WindowWidthClass by derivedStateOf { breakpoints.widthClassOf(room.value.width) }

    override val heightClass: WindowHeightClass by derivedStateOf { breakpoints.heightClassOf(room.value.height) }

    override val posture: WindowPosture get() = WindowPosture.Flat

    override fun toString(): String = describe()
}
