package com.pantrixui.android.components.chart.export

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.drawText
import com.pantrixui.android.components.chart.common.ChartDash
import com.pantrixui.android.components.chart.common.effect
import com.pantrixui.android.components.chart.common.intervals

/** The canvas that keeps what is drawn on it, where this is drawn for a file and not for a screen. */
private val DrawScope.kept: VectorCanvas? get() = drawContext.canvas as? VectorCanvas

/**
 * Draws the line of writing [laid], its box beginning at [topLeft], in [color]: as Android draws writing, or for a
 * file as the words it is, which the file writes itself.
 */
internal fun DrawScope.drawWords(
    laid: TextLayoutResult,
    color: Color,
    topLeft: Offset
) {
    val file = kept
    if (file != null) file.words(laid, color, topLeft) else drawText(laid, color, topLeft)
}

/**
 * What breaks a line [width] wide into the dashes or the dots of [dash], or null for a line that is drawn whole:
 * told to a file too, which cannot ask Android's effect what it does.
 */
internal fun DrawScope.dashed(
    dash: ChartDash,
    width: Float
): PathEffect? {
    val effect = dash.effect(width)
    val parts = dash.intervals(width)
    if (effect != null && parts != null) kept?.dashed(effect, parts)
    return effect
}

/**
 * Fills [path] with [brush] on a screen, and in a file with [ink], which says the same of the fill in a file's own
 * words: a brush's run of colours is Android's to know.
 */
internal fun DrawScope.fillPath(
    path: Path,
    brush: Brush,
    ink: Ink
) {
    val file = kept
    if (file != null) file.fill(path, ink) else drawPath(path, brush)
}

/**
 * Fills the rectangle [box], its corners rounded by [radius], with [brush] on a screen, and in a file with [ink],
 * which says the same of the fill in a file's own words.
 */
internal fun DrawScope.fillRoundRect(
    box: Rect,
    radius: CornerRadius,
    brush: Brush,
    ink: Ink
) {
    val file = kept
    if (file != null) {
        file.fill(Path().apply { addRoundRect(RoundRect(box, radius)) }, ink)
    } else {
        drawRoundRect(brush, box.topLeft, box.size, radius)
    }
}
