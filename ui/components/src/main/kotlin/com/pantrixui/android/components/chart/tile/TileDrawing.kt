package com.pantrixui.android.components.chart.tile

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.cartesian.crisp
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.drawOnPatch
import com.pantrixui.android.components.chart.common.drawPattern
import com.pantrixui.android.components.chart.common.inkOn
import com.pantrixui.android.components.chart.common.patternOf
import com.pantrixui.android.components.chart.export.drawWords
import kotlin.math.roundToInt

/**
 * The rectangles of a chart, each in its colour with its corners rounded, or in the shape it has of its own, the
 * blank ones faint, with the shapes that stand for no value; under them the faint stretches, the bands that lead
 * from one to another and the chart's lines; over them the arrows from one to another, in the colour the chart
 * writes in; what is written in them and about them; the lines that lie over them; and a ring inside the one that
 * is pointed at, which is the value [pointed].
 *
 * The rectangles come in by growing clearer, as much of them as [shown] says, and what is written in them is
 * written once the chart is in. Each rectangle is drawn opaque, its colour laid on the theme's surface whatever the
 * chart stands on, and what is written in it in black or in white, whichever reads better on that; the ring is
 * drawn in the same.
 */
@Suppress("LongParameterList") // What is drawn, how far it has come in, and what it is drawn with.
internal fun DrawScope.drawTiles(
    geometry: TileGeometry,
    pointed: Int,
    shown: Float,
    look: ChartLook,
    writing: ChartWriting,
    patternOf: (Int) -> ChartPattern = { ChartPattern.None }
) {
    val radius = look.style.barRadius.toPx()
    cutAt(geometry.window) {
        drawUnder(geometry, pointed, shown, look, radius)
        geometry.tiles.forEach { tile -> drawTile(tile, look.paint.ground, shown, radius, patternOf(tile.index)) }
        if (shown >= 1f) {
            geometry.arrows.forEach { drawArrow(it, look.paint.label, look) }
            geometry.tiles.forEach { tile ->
                drawLines(tile, geometry.centred, look, writing, tile.patchOf(patternOf(tile.index), radius))
            }
        }
    }
    drawWordsOf(geometry, look, writing)
    cutAt(geometry.window) {
        geometry.rules.forEach { rule ->
            if (rule.over) drawRule(rule, if (rule.axis) look.paint.axis else look.paint.crosshair, look)
        }
        geometry.of(pointed)?.let { drawRing(it, radius, look) }
    }
}

/**
 * What lies under a chart's rectangles: its faint stretches, its bands, the lines under the rectangles, the
 * rectangles of no value in the faint colour, and its shapes, as far in as [shown] says.
 */
private fun DrawScope.drawUnder(
    geometry: TileGeometry,
    pointed: Int,
    shown: Float,
    look: ChartLook,
    radius: Float
) {
    val blank = look.paint.grid.let { it.copy(alpha = it.alpha * BLANK) }
    geometry.shades.forEach { drawRect(blank, it.topLeft, it.size) }
    geometry.ribbons.forEach { drawRibbon(it, pointed, shown) }
    geometry.rules.forEach { if (!it.over) drawRule(it, look.paint.grid, look) }
    geometry.blanks.forEach { drawRoundRect(blank, it.topLeft, it.size, CornerRadius(radius)) }
    geometry.marks.forEach { drawMark(it, shown, radius) }
}

/** A line of the chart, as wide as the grid's lines and on whole pixels: none where those have no width. */
private fun DrawScope.drawRule(
    rule: TileRule,
    color: Color,
    look: ChartLook
) {
    val width = look.style.gridWidth.toPx()
    if (width <= 0f) return
    val upright = rule.from.x == rule.to.x
    val x = crisp(rule.from.x, width)
    val y = crisp(rule.from.y, width)
    val from = if (upright) rule.from.copy(x = x) else rule.from.copy(y = y)
    val to = if (upright) rule.to.copy(x = x) else rule.to.copy(y = y)
    drawLine(color, from, to, width)
}

/**
 * One rectangle with round corners, no rounder than half its shorter side, which the canvas sees to itself; or the
 * shape the rectangle has of its own, whose corners are as they are. A rectangle of which a share is drawn in full
 * colour is drawn faint, and that share of it, from where lines start, in its colour over that. Each is laid on
 * [ground] and drawn opaque, as much of it as is [shown], and cut with its [pattern] in the ground's colour.
 */
private fun DrawScope.drawTile(
    tile: Tile,
    ground: Color,
    shown: Float,
    radius: Float,
    pattern: ChartPattern
) {
    val color = tile.color.compositeOver(ground).faded(shown)
    drawTileFill(tile, ground, shown, radius, color)
    drawPattern(pattern, tile.shapeOf(radius), ground)
}

/** The fill of [tile] in [color]: see [drawTile]. */
private fun DrawScope.drawTileFill(
    tile: Tile,
    ground: Color,
    shown: Float,
    radius: Float,
    color: Color
) {
    val rect = tile.drawn
    // A shape of its own, or corners of its own: a standing bar is square where it stands, and under its mark.
    if (tile.outline.isNotEmpty() || tile.foot != null || !tile.round) {
        drawPath(tile.shapeOf(radius), color)
    } else if (tile.share >= 1f) {
        drawRoundRect(color, rect.topLeft, rect.size, CornerRadius(radius))
    } else {
        val done = rect.width * tile.share.coerceAtLeast(0f)
        val from = if (layoutDirection == LayoutDirection.Rtl) rect.right - done else rect.left
        val undone = tile.color.let { it.copy(alpha = it.alpha * UNDONE) }.compositeOver(ground).faded(shown)
        drawRoundRect(undone, rect.topLeft, rect.size, CornerRadius(radius))
        clipRect(left = from, top = rect.top, right = from + done, bottom = rect.bottom) {
            drawRoundRect(color, rect.topLeft, rect.size, CornerRadius(radius))
        }
    }
}

/**
 * What the words written in this rectangle stand on a patch inside, where it is cut with [pattern]: its shape, with
 * corners of [radius]. Where it is not, they need none.
 */
private fun Tile.patchOf(
    pattern: ChartPattern,
    radius: Float
): Path? = if (pattern == ChartPattern.None) null else shapeOf(radius)

/**
 * The ring inside the rectangle that is pointed at, in the one of black and white that reads on it. In a shape of
 * its own the ring is the shape's outline drawn twice as wide and cut to the shape, so that it lies inside it.
 */
private fun DrawScope.drawRing(
    tile: Tile,
    radius: Float,
    look: ChartLook
) {
    val width = RING.toPx()
    val inside = tile.drawn.deflate(width / 2f)
    if (tile.outline.isNotEmpty()) {
        val shape = tile.shapeOf(radius)
        clipPath(shape) { drawPath(shape, tile.inkOn(look), style = Stroke(width * 2f)) }
    } else if (inside.width > 0f && inside.height > 0f) {
        drawRoundRect(
            color = tile.inkOn(look),
            topLeft = inside.topLeft,
            size = inside.size,
            cornerRadius = CornerRadius(radius),
            style = Stroke(width)
        )
    }
}

/**
 * What is written in [tile]: its lines under each other, in the middle of what is drawn of it or at its top where
 * lines start, a pad in from its sides. Where the rectangle is cut with a texture, each line stands on a patch of its
 * colour inside [patch], its shape.
 */
private fun DrawScope.drawLines(
    tile: Tile,
    centred: Boolean,
    look: ChartLook,
    writing: ChartWriting,
    patch: Path?
) {
    val laid = tile.lines.map(writing::layout)
    if (laid.isEmpty()) return
    val pad = TILE_PAD.toPx()
    val tall = laid.sumOf { it.size.height }
    // In what is drawn of the rectangle: a bar that stands in its row has its words on it, and not on the row.
    val box = tile.drawn
    var y = if (centred) box.center.y - tall / 2f else box.top + pad
    val fill = tile.color.compositeOver(look.paint.ground)
    val ink = inkOn(fill)
    laid.forEach { line ->
        val start = if (layoutDirection == LayoutDirection.Rtl) {
            box.right - pad - line.size.width
        } else {
            box.left + pad
        }
        val x = if (centred) box.center.x - line.size.width / 2f else start
        val at = Offset(x.roundToInt().toFloat(), y.roundToInt().toFloat())
        if (patch == null) drawWords(line, ink, at) else drawOnPatch(line, at, ink, fill, patch)
        y += line.size.height
    }
}

/** Black or white, whichever reads better on this rectangle's colour as it is drawn, laid on the paint's ground. */
private fun Tile.inkOn(look: ChartLook): Color = inkOn(color.compositeOver(look.paint.ground))

/** This colour with [shown] of its own opacity: a rectangle on its way in. */
private fun Color.faded(shown: Float): Color = copy(alpha = alpha * shown)

/** The room a rectangle keeps between its sides and what is written in it. */
internal val TILE_PAD = 6.dp

/** How wide the ring inside the rectangle that is pointed at is. */
private val RING = 2.dp

/** How much of the grid's colour a rectangle that stands for no value is drawn in. */
private const val BLANK = 0.5f

/** How much of its colour the part of a rectangle that is not drawn in full has: what of a task is not done. */
internal const val UNDONE = 0.35f
