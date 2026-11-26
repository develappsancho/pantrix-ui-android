package com.pantrixui.android.components.chart.gauge

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.HATCH
import com.pantrixui.android.components.chart.common.drawPattern
import com.pantrixui.android.components.chart.common.patternOf
import com.pantrixui.android.components.chart.common.pointAbout
import com.pantrixui.android.components.chart.common.ringSlice
import com.pantrixui.android.components.chart.export.drawWords
import kotlin.math.roundToInt

/**
 * The stretch of a gauge's arc from [from] to [to] of the way along its scale, in [color], with the [texture] it has:
 * its pattern, in the colour it is drawn in.
 */
@Suppress("LongParameterList") // The stretch, where it is, and what it is drawn with.
internal fun DrawScope.drawGaugeArc(
    geometry: GaugeGeometry,
    from: Float,
    to: Float,
    color: Color,
    gap: Float = 0f,
    texture: Pair<ChartPattern, Color>? = null
) {
    val sweep = geometry.sweepOf(from, to)
    val arc = ringSlice(geometry.center, geometry.inner, geometry.outer, geometry.turnOf(from), sweep, gap)
    drawPath(arc, color)
    if (texture != null) drawPattern(texture.first, arc, texture.second)
}

/**
 * A gauge's needle: a hand from the middle the arc turns about to just short of the arc, at the turn of a value
 * [share] of the way along the scale, on a hub.
 */
internal fun DrawScope.drawNeedle(
    geometry: GaugeGeometry,
    share: Float,
    color: Color
) {
    val width = geometry.outer - geometry.inner
    val turn = geometry.turnOf(share)
    val tip = pointAbout(geometry.center, (geometry.inner - width * SHORT_OF_THE_ARC).coerceAtLeast(0f), turn)
    val hand = Path().apply {
        moveTo(tip.x, tip.y)
        listOf(-QUARTER, QUARTER).forEach { side ->
            pointAbout(geometry.center, width * HALF_THE_HAND, turn + side).let { lineTo(it.x, it.y) }
        }
        close()
    }
    drawPath(hand, color)
    drawCircle(color, radius = width * HUB, center = geometry.center)
}

/**
 * What a gauge's scale begins and ends at, written under the arc's two ends in [color], [gap] under them: each
 * with its middle under the middle of the arc's width, and inside the box.
 */
internal fun DrawScope.drawGaugeEnds(
    geometry: GaugeGeometry,
    writing: ChartWriting,
    ends: Pair<String, String>,
    color: Color,
    gap: Float
) {
    listOf(ends.first to false, ends.second to true).forEach { (text, last) ->
        val words = writing.layout(text)
        val furthest = (size.width - words.size.width).coerceAtLeast(0f)
        val x = (geometry.end(last).x - words.size.width / 2f).coerceIn(0f, furthest)
        drawWords(words, color, Offset(x.roundToInt().toFloat(), (geometry.foot + gap).roundToInt().toFloat()))
    }
}

/** A quarter of a turn, in degrees: the two corners of the hand's foot are that far from where it points. */
private const val QUARTER = 90f

/** The hand's parts, as shares of the arc's width: half its foot, its hub, and what its tip stays short of the arc. */
private const val HALF_THE_HAND = 0.2f
private const val HUB = 0.4f
private const val SHORT_OF_THE_ARC = 0.25f

/**
 * A gauge as it stands with its reading [shown] of the way along its scale: the scale's arc, the segments along it,
 * the arc filled up to the reading, the hand, and the scale's two ends written under the arc's.
 *
 * A gauge with segments draws its filled arc in the colour of the segment the reading has reached, over the
 * segments in a faint shade of theirs; with a needle too it draws the segments in full and no filled arc, for the
 * hand to be read against.
 */
internal fun DrawScope.drawGauge(
    geometry: GaugeGeometry,
    scene: GaugeScene,
    shown: Float
) {
    val reading = scene.reading
    val paint = scene.look.paint
    val bands = reading.dial.bands
    val colorOf = { index: Int -> paint.of(index, reading.dial.segments[index].color) }
    val textureOf = { index: Int -> patternOf(index, reading.dial.segments[index].pattern, scene.look.patterns) }
    val handAlone = scene.needle && bands.isNotEmpty()
    // What no segment covers is the plain scale.
    drawGaugeArc(geometry, bands.lastOrNull()?.to ?: 0f, 1f, paint.grid)
    bands.forEach { band ->
        val full = colorOf(band.index)
        val color = if (handAlone) full else full.copy(alpha = full.alpha * FAINT)
        // A faint segment is hatched in its colour: grooves of what the gauge stands on would not show on it.
        val ink = if (handAlone) paint.ground else full.copy(alpha = full.alpha * HATCH)
        val gap = scene.look.style.sliceGap.toPx()
        drawGaugeArc(geometry, band.from, band.to, color, gap, textureOf(band.index) to ink)
    }
    if (reading.value != null) {
        if (!handAlone) {
            val reached = bands.at(shown)
            val color = reached?.let { colorOf(it.index) } ?: paint.of(0, Color.Unspecified)
            drawGaugeArc(geometry, 0f, shown, color, texture = reached?.let { textureOf(it.index) to paint.ground })
        }
        if (scene.needle) drawNeedle(geometry, shown, paint.label)
    }
    drawGaugeEnds(geometry, scene.writing, reading.ends, paint.label, scene.gap)
}

/** How much of its colour a segment is drawn in under the filled arc. */
private const val FAINT = 0.25f
