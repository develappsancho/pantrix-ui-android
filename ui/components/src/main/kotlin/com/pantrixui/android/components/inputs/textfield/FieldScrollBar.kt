package com.pantrixui.android.components.inputs.textfield

import androidx.compose.foundation.ScrollState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * Draws a bar that shows how much of a scrolling text is in view and where in it the reader is, at the end of the
 * text and in the room beside it. Nothing is drawn while the whole text is in view.
 *
 * Compose's text field draws no bar of its own on Android: without one, a box of lines would give no sign that more of
 * its text is out of view.
 *
 * @param endPadding the room beside the text that the bar stands in the middle of.
 */
internal fun Modifier.scrollBar(
    state: ScrollState,
    color: Color,
    endPadding: Dp
): Modifier = drawBehind {
    val hidden = state.maxValue
    val seen = state.viewportSize
    if (hidden <= 0 || seen <= 0) return@drawBehind
    val width = SCROLL_BAR_WIDTH.toPx()
    val thumb = (size.height * seen / (seen + hidden)).coerceAtLeast(SCROLL_BAR_LEAST.toPx())
    val top = (size.height - thumb) * state.value / hidden
    val beside = (endPadding.toPx() - width) / 2
    // At the end of the line, which is the left of a box that is read from the right.
    val left = if (layoutDirection == LayoutDirection.Rtl) -beside - width else size.width + beside
    drawRoundRect(color, Offset(left, top), Size(width, thumb), CornerRadius(width / 2))
}

/**
 * The bar is thin enough to stand beside the text and not take a column from it, and is never so short that it
 * cannot be seen. It shows a place and is no room, so it keeps its size at every density, as an outline does.
 */
private val SCROLL_BAR_WIDTH: Dp = 4.dp
private val SCROLL_BAR_LEAST: Dp = 16.dp
