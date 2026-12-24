package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.drawPattern
import kotlin.math.roundToInt

/**
 * A candle as it is laid out, on whole pixels.
 *
 * @property body From its opening to its close, as wide as a bar of its place, and a pixel tall at the least.
 * @property top Where its wick ends at the highest.
 * @property foot Where its wick ends at the lowest.
 * @property opens The level of its opening.
 * @property closes The level of its close.
 */
@Immutable
internal data class Candle(
    val body: Rect,
    val top: Float,
    val foot: Float,
    val opens: Float,
    val closes: Float
)

/**
 * The candle of the bar [slot] of [slots] at the place [index]: its body between the levels [open] and [close],
 * and its wick from [high] down to [low], no shorter than the body. A candle that closes where it opened has a
 * body a pixel tall: a line across.
 */
@Suppress("LongParameterList") // A place, its bar among the place's bars, and the four values of a candle.
internal fun PlotGeometry.candle(
    index: Int,
    slot: Int,
    slots: Int,
    open: Double,
    close: Double,
    high: Double?,
    low: Double?
): Candle {
    val bar = bar(index, slot, slots, open, close)
    val body = if (bar.height < 1f) bar.copy(bottom = bar.top + 1f) else bar
    return Candle(
        body = body,
        top = minOf(yWithin(high ?: close).roundToInt().toFloat(), body.top),
        foot = maxOf(yWithin(low ?: close).roundToInt().toFloat(), body.bottom),
        opens = yWithin(open).roundToInt().toFloat(),
        closes = yWithin(close).roundToInt().toFloat()
    )
}

/**
 * A series of candles: at each place that has one, its wick and over it its body, or the line and the two ticks
 * of an OHLC bar, in the colour of the way the place closed or in the candle's own. The body of a rising candle of
 * a hollow series is its outline.
 *
 * Where several places share a column of pixels, the candles that lie whole under those after them are left out: the
 * picture is the one it would be with them.
 */
@Suppress("LongParameterList") // What is drawn, where it stands, and what it is drawn with.
internal fun DrawScope.drawCandleSeries(
    geometry: PlotGeometry,
    series: CandlestickSeries<*>,
    drawn: DrawnRun,
    levels: RunLevels,
    slots: BarSlots,
    look: ChartLook
) {
    val slot = slots.of(series.key) ?: return
    val candles = geometry.inSight.mapNotNull { index ->
        levels.to[index]?.let { close ->
            val high = drawn.highs?.getOrNull(index)
            val low = drawn.lows?.getOrNull(index)
            index to geometry.candle(index, slot, slots.count, levels.from[index], close, high, low)
        }
    }
    // The line a candle's wick is, or an OHLC bar: as wide as its body where the places are this near.
    val thin = (if (series.kind == CandleKind.Candle) look.style.gridWidth else look.style.lineWidth).toPx()
    val seen = if (geometry.crowded && candles.all { (_, candle) -> candle.body.width <= thin }) {
        val marks = candles.map { (index, candle) -> candle.markAt(index, thin, look.paint.at(levels, index)) }
        val shown = seenOf(marks, alike = false).toHashSet()
        candles.filter { it.first in shown }
    } else {
        candles
    }
    seen.forEach { (index, candle) ->
        levels.to[index]?.let { close ->
            val color = look.paint.at(levels, index)
            val hollow = series.hollow && close > levels.from[index]
            val texture = (if (levels.falls(index)) fallingPattern(look) else ChartPattern.None) to look.paint.ground
            when (series.kind) {
                CandleKind.Candle -> drawCandle(candle, color, look.style.gridWidth.toPx(), hollow, texture)
                CandleKind.Ohlc -> drawOhlc(candle, color, look.style.lineWidth.toPx(), geometry.rtl)
            }
        }
    }
}

/**
 * This candle, at the place [index], as a mark of a column of pixels, its line [thin] wide in [color]. The ticks of an
 * OHLC bar reach half the line past its ends where it opened or closed there: what covers it has to reach as far, and
 * it covers no more than its line does.
 */
private fun Candle.markAt(
    index: Int,
    thin: Float,
    color: Color
): ColumnMark = ColumnMark(
    index = index,
    left = body.left,
    wide = body.width,
    top = minOf(top, minOf(opens, closes) - thin / 2f),
    foot = maxOf(foot, maxOf(opens, closes) + thin / 2f),
    hides = color.alpha == 1f,
    roundTop = thin / 2f,
    roundFoot = thin / 2f
)

/**
 * A candle: its wick, [thin] wide, and its body over it; a [hollow] one has the outline of its body, as wide as the
 * wick and a pixel at the least, with the wick outside it. A body with no room inside an outline is filled, and one
 * thinner than the wick, a candle that closed where it opened, is a line across as thick as the wick. A filled body
 * is cut with the [texture] it has, in what the chart stands on.
 */
private fun DrawScope.drawCandle(
    candle: Candle,
    color: Color,
    thin: Float,
    hollow: Boolean,
    texture: Pair<ChartPattern, Color>
) {
    val edge = maxOf(thin, 1f)
    val laid = candle.body
    val top = (laid.center.y - edge / 2f).roundToInt().toFloat()
    val body = if (laid.height < edge) laid.copy(top = top, bottom = top + edge) else laid
    val outline = hollow && body.width > edge * 2f && body.height > edge * 2f
    if (thin > 0f) {
        val x = crisp(body.center.x, thin)
        if (outline) {
            drawLine(color, Offset(x, candle.top), Offset(x, body.top), thin)
            drawLine(color, Offset(x, body.bottom), Offset(x, candle.foot), thin)
        } else {
            drawLine(color, Offset(x, candle.top), Offset(x, candle.foot), thin)
        }
    }
    if (outline) {
        // The line of the outline inside the body, half of it on each side of the line it is drawn along.
        val within = Offset(body.left + edge / 2f, body.top + edge / 2f)
        drawRect(color, within, Size(body.width - edge, body.height - edge), style = Stroke(edge))
    } else {
        drawRect(color, body.topLeft, body.size)
        drawPattern(texture.first, body, texture.second)
    }
}

/**
 * An OHLC bar: a line [width] wide from the highest to the lowest, a tick at the opening on the side lines come
 * from, and a tick at the close on the side they go to.
 */
private fun DrawScope.drawOhlc(
    candle: Candle,
    color: Color,
    width: Float,
    rtl: Boolean
) {
    if (width <= 0f) return
    val x = crisp(candle.body.center.x, width)
    val before = if (rtl) candle.body.right else candle.body.left
    val after = if (rtl) candle.body.left else candle.body.right
    val opens = crisp(candle.opens, width)
    val closes = crisp(candle.closes, width)
    drawLine(color, Offset(x, candle.top), Offset(x, candle.foot), width)
    drawLine(color, Offset(before, opens), Offset(x, opens), width)
    drawLine(color, Offset(x, closes), Offset(after, closes), width)
}
