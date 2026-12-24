package com.pantrixui.android.components.data.common

import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.keysLead
import com.pantrixui.android.foundation.a11y.focusRing
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Lets a connected keyboard scroll a view that holds nothing to take the focus: a table of plain values, the lines of
 * a code block, in more rows or more width than are in view. While the keyboard leads ([keysLead]) the rows' window is
 * a stop of its own where there is something to scroll, with the focus ring inside its edges. With the focus on it the
 * arrow keys scroll by a row and, sideways, by a step; Page Up and Page Down by a window of rows; Home and End go to
 * the first row and to the last.
 *
 * A key that has nowhere to go is left to the view, which moves the focus that way: at the last row the down arrow
 * goes on to what stands under the view. What the rows hold keeps its own keys: the window answers only while the
 * focus is on the window itself.
 *
 * Under a finger there is no such stop. TalkBack there walks what the rows hold, and a stop around them would be read
 * as all of them at once.
 *
 * @param tag the window's automation tag, or null for none.
 * @param ring what the focus ring is drawn in.
 * @param rowStep how far one press of an arrow key scrolls the rows: a row's height.
 * @param rows the list the rows scroll in, or null for a view that is as tall as its rows.
 * @param scroll how far the view is scrolled sideways.
 */
@Composable
internal fun Modifier.scrolledByKeys(
    tag: String?,
    ring: Color,
    rowStep: Dp,
    rows: LazyListState?,
    scroll: SidewaysScroll
): Modifier {
    val scope = rememberCoroutineScope()
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val rightToLeft = LocalLayoutDirection.current == LayoutDirection.Rtl
    val steps = with(LocalDensity.current) { KeySteps(down = rowStep.toPx(), along = SIDEWAYS_STEP.toPx()) }
    val scrolls by remember(rows, scroll) {
        derivedStateOf { scroll.range > 0 || rows?.canScrollForward == true || rows?.canScrollBackward == true }
    }
    val scrolled = remember(scope, rows, scroll) { Scrolled(scope, rows, scroll) }
    return if (!keysLead() || !scrolls) {
        this
    } else {
        pantrixTestTag(tag)
            .focusRing(source, RectangleShape, ring, PantrixTheme.platform.focusRingWidth, inset = true)
            .onKeyEvent { event ->
                focused && event.type == KeyEventType.KeyDown &&
                    scrolled.by(event.key, steps, rightToLeft)
            }
            .focusable(interactionSource = source)
    }
}

/**
 * How far one press of an arrow key scrolls, in pixels.
 *
 * @property down A row's height.
 * @property along A step sideways.
 */
private data class KeySteps(
    val down: Float,
    val along: Float
)

/** What the keys scroll: the rows, where the view is told a height, and what it holds side by side. */
private class Scrolled(
    private val scope: CoroutineScope,
    private val rows: LazyListState?,
    private val sideways: SidewaysScroll
) {
    private val down = rows?.let(::KeyGlide)
    private val along = KeyGlide(sideways.scrollable)

    /** Scrolls what [key] asks for, where there is that way to go, and says whether there was. */
    fun by(
        key: Key,
        steps: KeySteps,
        rightToLeft: Boolean
    ): Boolean {
        // The start is at the right where the view is read from there, and the right arrow goes back to it.
        val step = if (rightToLeft) -steps.along else steps.along
        return when (key) {
            Key.DirectionDown -> rowsBy(steps.down)
            Key.DirectionUp -> rowsBy(-steps.down)
            Key.PageDown -> rowsBy(window())
            Key.PageUp -> rowsBy(-window())
            Key.MoveEnd -> rowsTo(last = true)
            Key.MoveHome -> rowsTo(last = false)
            Key.DirectionRight -> sidewaysBy(step)
            Key.DirectionLeft -> sidewaysBy(-step)
            else -> false
        }
    }

    /** How tall the window of the rows is: what a page key scrolls by. */
    private fun window(): Float = rows?.layoutInfo?.viewportSize?.height?.toFloat() ?: 0f

    private fun rowsBy(pixels: Float): Boolean {
        val list = rows
        val can = list != null && if (pixels > 0f) list.canScrollForward else list.canScrollBackward
        if (can) down?.by(pixels, scope)
        return can
    }

    private fun rowsTo(last: Boolean): Boolean {
        val list = rows
        val can = list != null && if (last) list.canScrollForward else list.canScrollBackward
        if (list != null && can) {
            scope.launch { list.scrollToItem(if (last) list.layoutInfo.totalItemsCount - 1 else 0) }
        }
        return can
    }

    private fun sidewaysBy(pixels: Float): Boolean {
        val can = if (pixels > 0f) sideways.value < sideways.range else sideways.value > 0f
        if (can) along.by(pixels, scope)
        return can
    }
}

/** How far a view goes sideways at one press of an arrow key. */
private val SIDEWAYS_STEP = 80.dp
