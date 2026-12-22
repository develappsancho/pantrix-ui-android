package com.pantrixui.android.components.elements.divider

import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * How a line is broken into dashes: [dash] of line, then [gap] of nothing, from the line's start, as a form's actions
 * or a list's rows are set apart by a dashed rule.
 *
 * ```
 * PantrixHorizontalDivider(dash = DividerDash(dash = 3.dp))
 * ```
 *
 * The dashes start at the line's start, which is its right in a language read from the right, and the last one is
 * cut where the line ends. Neither length follows the density: a dash is a mark, not air.
 *
 * @property dash How long each dash is.
 * @property gap How long the room after each dash is: as long as the dash unless told.
 */
@Immutable
public class DividerDash(
    public val dash: Dp,
    public val gap: Dp = dash
) {
    init {
        require(dash > 0.dp && gap > 0.dp) { "A dash and its gap are lengths, more than nothing: $dash and $gap" }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is DividerDash && dash == other.dash && gap == other.gap
    }

    override fun hashCode(): Int = arrayOf(dash, gap).contentHashCode()

    override fun toString(): String = "DividerDash(dash=$dash, gap=$gap)"
}

/** A line of [color] filling this element across, or down it where [down], solid or broken by [dash]. */
internal fun Modifier.lineOf(
    color: Color,
    dash: DividerDash?,
    down: Boolean = false
): Modifier = drawBehind { drawLineAcross(color, dash, down) }

/**
 * Draws a line of [color] filling this scope along its length, across it or down it where [down], solid or broken by
 * [dash] from the start of the line.
 */
internal fun DrawScope.drawLineAcross(
    color: Color,
    dash: DividerDash?,
    down: Boolean = false
) {
    if (dash == null) {
        drawRect(color)
        return
    }
    if (down) {
        val middle = size.width / 2
        drawLine(
            color = color,
            start = Offset(middle, 0f),
            end = Offset(middle, size.height),
            strokeWidth = size.width,
            pathEffect = dash.effect(this)
        )
    } else {
        drawDashesAcross(color, dash, top = 0f, stroke = size.height)
    }
}

/**
 * Draws a line of [color] across this scope, [stroke] thick from [top] down, broken by [dash] from its start: the left,
 * and the right where the layout is read from there.
 */
internal fun DrawScope.drawDashesAcross(
    color: Color,
    dash: DividerDash,
    top: Float,
    stroke: Float
) {
    val rtl = layoutDirection == LayoutDirection.Rtl
    val middle = top + stroke / 2
    drawLine(
        color = color,
        start = Offset(if (rtl) size.width else 0f, middle),
        end = Offset(if (rtl) 0f else size.width, middle),
        strokeWidth = stroke,
        pathEffect = dash.effect(this)
    )
}

/** The dashes and gaps of this pattern, in the pixels of [scope]. */
private fun DividerDash.effect(scope: DrawScope): PathEffect = with(scope) {
    PathEffect.dashPathEffect(floatArrayOf(dash.toPx(), gap.toPx()))
}
