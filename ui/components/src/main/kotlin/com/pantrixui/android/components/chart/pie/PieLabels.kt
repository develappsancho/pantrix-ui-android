package com.pantrixui.android.components.chart.pie

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartDataLabelPosition
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.drawOnPatch
import com.pantrixui.android.components.chart.common.inkOn
import com.pantrixui.android.components.chart.common.pointAbout
import com.pantrixui.android.components.chart.common.ringSlice
import com.pantrixui.android.components.chart.export.drawWords
import kotlin.math.roundToInt

/**
 * How large the words a pie writes about its slices are, as it would write them on each slice and outside it.
 *
 * @property position Where the labels are written: outside every slice, or on it, and outside one that has no room
 *   for them where it is `Auto`.
 * @property inside The words on each slice, by its place among the slices.
 * @property outside The words outside each slice: its name and what is written on it.
 */
@Immutable
internal class PieLabelSizes(
    val position: ChartDataLabelPosition,
    val inside: List<IntSize>,
    val outside: List<IntSize>
) {
    /**
     * Whether the words of [arcs] go outside the pie of [geometry] at all, where the pie keeps room for them: all
     * of them where they are written outside, and for `Auto` those that a slice has no room for.
     */
    fun anyOutside(
        geometry: PieGeometry,
        arcs: List<PieArc>
    ): Boolean = arcs.any { outside(geometry, it) }

    /**
     * Whether the words of [arc] are written outside the pie of [geometry]: all of them where the labels are, and
     * for `Auto` where the slice has no room for them.
     */
    fun outside(
        geometry: PieGeometry,
        arc: PieArc
    ): Boolean = when (position) {
        ChartDataLabelPosition.Outside -> true
        ChartDataLabelPosition.Auto -> !geometry.holds(arc, geometry.insideBox(arc, inside[arc.index]))
        else -> false
    }

    /**
     * The room a pie keeps at each of its sides, and above and under it, for what is written outside it: a lead
     * out of the rim and across to the words, and the widest of them; half the tallest and the lead.
     */
    fun room(density: Density): IntSize = with(density) {
        val lead = PIE_LEAD.toPx()
        IntSize(
            (lead * 2f + (outside.maxOfOrNull { it.width } ?: 0)).roundToInt(),
            (lead + (outside.maxOfOrNull { it.height } ?: 0) / 2f).roundToInt()
        )
    }
}

/** How large the words this pie writes about its slices are, where it writes any. */
internal fun PieParts.labelSizes(writing: ChartWriting): PieLabelSizes? = words.labels?.let { labels ->
    val indexes = model.slices.indices
    PieLabelSizes(
        position = labels.position,
        inside = indexes.map { index -> sizeOf(labelOf(index), writing) },
        outside = indexes.map { index -> sizeOf(labelOf(index, outside = true), writing) }
    )
}

/** How large [text] is as [writing] writes it: nothing where there is no text. */
private fun sizeOf(
    text: String?,
    writing: ChartWriting
): IntSize = text?.let { writing.layout(it).size } ?: IntSize.Zero

/** A box of [size] with its middle on the middle of [arc], on whole pixels: where the words on the slice stand. */
internal fun PieGeometry.insideBox(
    arc: PieArc,
    size: IntSize
): Rect {
    val middle = middleOf(arc)
    val left = (middle.x - size.width / 2f).roundToInt().toFloat()
    val top = (middle.y - size.height / 2f).roundToInt().toFloat()
    return Rect(Offset(left, top), size.toSize())
}

/**
 * The words of a slice written outside its pie.
 *
 * @property index The slice's place among the pie's slices.
 * @property box Where the words stand.
 * @property lead The line from the slice's rim to the words: out of the rim, then across to them.
 */
@Immutable
internal class OutsideLabel(
    val index: Int,
    val box: Rect,
    val lead: List<Offset>
)

/**
 * The words of [arcs] written outside the pie, each of the size [sizes] gives its slice: in a column at the side of
 * the pie its slice's middle is on, as high as a lead [lead] long out of the rim reaches and pushed down past the one
 * above it, and up again where the last would reach out of [canvas]. A line leads to each from its slice. Where a
 * column is taller than the canvas, the words of its smallest slices are left out, as many as it takes: the tooltip
 * and a screen reader still tell them.
 */
internal fun PieGeometry.outsideLabels(
    arcs: List<PieArc>,
    sizes: (Int) -> IntSize,
    canvas: IntSize,
    lead: Float
): List<OutsideLabel> {
    val (right, left) = arcs.partition { pointAbout(Offset.Zero, 1f, it.middle).x >= 0f }
    return column(right, sizes, canvas, lead, right = true) + column(left, sizes, canvas, lead, right = false)
}

/** The words of [arcs] in the column at the [right] side of the pie, or at its left: see [outsideLabels]. */
@Suppress("LongParameterList") // The slices, their words, the room, the lead, and the side.
private fun PieGeometry.column(
    arcs: List<PieArc>,
    sizes: (Int) -> IntSize,
    canvas: IntSize,
    lead: Float,
    right: Boolean
): List<OutsideLabel> {
    val kept = fitting(arcs, sizes, canvas.height)
    val bends = kept.associateWith { pointAbout(center, outer + lead, it.middle) }
    val down = kept.sortedBy { bends.getValue(it).y }
    val tops = FloatArray(down.size)
    var below = 0f
    down.forEachIndexed { place, arc ->
        val tall = sizes(arc.index).height
        tops[place] = maxOf(bends.getValue(arc).y - tall / 2f, below)
        below = tops[place] + tall
    }
    // Pushed down past the canvas, they go up again from its foot, each no lower than the one under it lets it be.
    var above = canvas.height.toFloat()
    for (place in down.indices.reversed()) {
        tops[place] = minOf(tops[place], above - sizes(down[place].index).height).coerceAtLeast(0f)
        above = tops[place]
    }
    val edge = if (right) center.x + outer + lead * 2f else center.x - outer - lead * 2f
    return down.mapIndexed { place, arc ->
        val size = sizes(arc.index)
        val left = if (right) edge else edge - size.width
        val box = Rect(Offset(left.roundToInt().toFloat(), tops[place].roundToInt().toFloat()), size.toSize())
        val rim = pointAbout(center, outer, arc.middle)
        OutsideLabel(arc.index, box, listOf(rim, bends.getValue(arc), Offset(edge, box.center.y)))
    }
}

/**
 * Those of [arcs] whose words, of the sizes [sizes] gives, stand one under another in [height]: the largest slices
 * first, and each smaller one that still has room.
 */
private fun fitting(
    arcs: List<PieArc>,
    sizes: (Int) -> IntSize,
    height: Int
): List<PieArc> {
    var left = height
    val kept = arcs.sortedByDescending { it.sweep }.filter { arc ->
        val tall = sizes(arc.index).height
        (tall <= left).also { fits -> if (fits) left -= tall }
    }
    return arcs.filter { it in kept }
}

/**
 * What is written about the slices of [arcs], as [sizes] says where: on each slice that has room for its words,
 * about its middle, in black or white, whichever reads on the slice's colour, on a patch of that colour where the
 * slice is cut with a texture; and outside the pie, where the pie kept room for it, each slice's name and its words,
 * with a line in the slice's colour leading to them.
 *
 * While the pie's values change, the words outside it go with the slices: from where [gliding] last had them to where
 * they will stand, [share] of the way there. The line of the slice that is [pulled] out of the pie starts at the rim it
 * has there.
 */
@Suppress("LongParameterList") // Where the slices are, what is written about them, and in what.
internal fun DrawScope.drawPieLabels(
    geometry: PieGeometry,
    arcs: List<PieArc>,
    sizes: PieLabelSizes,
    pie: PieParts,
    writing: ChartWriting,
    gliding: GlidingLabels,
    share: Float?,
    pulled: Int
) {
    // Outside or on its slice by the slice as it will be: words on their way do not hop over the rim.
    val out = pie.arcs.filter { geometry.room != IntSize.Zero && sizes.outside(geometry, it) }
    val outside = out.map { it.index }.toSet()
    arcs.filter { it.index !in outside }.forEach { arc ->
        val text = pie.labelOf(arc.index) ?: return@forEach
        val words = writing.layout(text)
        val box = geometry.insideBox(arc, words.size)
        if (!geometry.holds(arc, box)) return@forEach
        val fill = pie.colorOf(arc.index)
        if (pie.patternOf(arc.index) == ChartPattern.None) {
            drawWords(words, inkOn(fill), box.topLeft)
        } else {
            val slice = with(geometry) { ringSlice(center, inner, outer, arc.start, arc.sweep, gap) }
            drawOnPatch(words, box.topLeft, inkOn(fill), fill, slice)
        }
    }
    val canvas = IntSize(size.width.roundToInt(), size.height.roundToInt())
    val lead = PIE_LEAD.toPx()
    val labels = geometry.outsideLabels(out, { sizes.outside[it] }, canvas, lead)
    val places = gliding.at(labels, share)
    labels.forEach { label ->
        val text = pie.labelOf(label.index, outside = true) ?: return@forEach
        val at = places.getValue(label.index)
        val arc = arcs.firstOrNull { it.index == label.index } ?: out.first { it.index == label.index }
        val points = geometry.leadTo(label, at, arc, lead, pulled = label.index == pulled)
        drawLead(points, pie.colorOf(label.index), pie.look)
        drawWords(writing.layout(text), pie.look.paint.label, at)
    }
}

/**
 * The line from the slice [arc] to its words [label] while they start [at] a place on their way: out of the slice's
 * rim, where it stands out of the pie if it is [pulled], a lead [lead] long, and on to halfway up the words, at their
 * side that faces the pie. That is their other side while they are still across the pie from where they will stand.
 */
internal fun PieGeometry.leadTo(
    label: OutsideLabel,
    at: Offset,
    arc: PieArc,
    lead: Float,
    pulled: Boolean
): List<Offset> {
    // No further than the line's first leg reaches: a slice that stands out past it covers the whole of that leg.
    val rim = outer + if (pulled) minOf(reach, lead) else 0f
    val end = label.lead.last() - label.box.topLeft
    val wide = label.box.width
    val across = (at.x + wide / 2f >= center.x) != (label.box.center.x >= center.x)
    val side = if (across) Offset(wide - end.x, end.y) else end
    return listOf(pointAbout(center, rim, arc.middle), pointAbout(center, outer + lead, arc.middle), at + side)
}

/** The line that leads from a slice to its words outside the pie, through [points], in [color]. */
private fun DrawScope.drawLead(
    points: List<Offset>,
    color: Color,
    look: ChartLook
) {
    val path = Path().apply {
        points.forEachIndexed { place, point -> if (place == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y) }
    }
    drawPath(path, color, style = Stroke(look.style.gridWidth.toPx().coerceAtLeast(1f)))
}

/** This size as one of floats. */
private fun IntSize.toSize(): Size = Size(width.toFloat(), height.toFloat())

/** How long each of the two legs of the line from a slice to its words outside the pie is. */
internal val PIE_LEAD = 8.dp
