package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.common.ChartDataLabelPosition
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.common.drawOnPatch
import com.pantrixui.android.components.chart.common.drawOnPlate
import com.pantrixui.android.components.chart.common.inkOn
import com.pantrixui.android.components.chart.export.drawWords
import kotlin.math.roundToInt

/**
 * How the values of a chart's series are written at their marks.
 *
 * @property value A value of a series at a place.
 * @property total What a stack of a series comes to at a place.
 */
internal class LabelWords(
    val value: (ChartSeries, Int, Double) -> String,
    val total: (ChartSeries, Double) -> String
)

/**
 * What the labels of a chart's values are laid out in.
 *
 * @property box The chart's box: no label reaches out of it.
 * @property pad Between a label and the bar it is written at.
 * @property lift Between a label and the point of a line it is written over: clear of the point's mark.
 * @property look How the chart is drawn: a label that stands on the chart's own ground is written in its paint's
 *   `label`, and one inside a bar in what reads on the bar's colour, on a patch of that colour where the bar is cut
 *   with a texture.
 */
private class LabelRoom(
    val box: Rect,
    val pad: Float,
    val lift: Float,
    val look: ChartLook
)

/**
 * Where a label is written, in what colour, and on what: what a plate under it is of, where it has one; and, where
 * it is inside a bar that is cut with a texture, that bar, [patch], which the patch of the bar's colour under it
 * reaches no further than.
 */
private class LabelSpot(
    val room: Rect,
    val color: Color,
    val ground: Color,
    val patch: Rect? = null
)

/**
 * A label that is to be written.
 *
 * @property text Its words.
 * @property levels The series whose value it is, as it stands in the plot.
 * @property index The place the value is at.
 * @property start Whether it is written at the end its mark starts from, as the lower value of a range is, and not
 *   at the end the mark reaches.
 */
private class Label(
    val text: String,
    val levels: RunLevels,
    val index: Int,
    val start: Boolean = false
)

/**
 * The values of the series that write them, each at its mark: over a point of a line, at a bar where its labels'
 * position says; the two values of a range at its two ends. And past the end of a stack whose series ask for it,
 * what the stack comes to, before the values of its parts. [words] writes them.
 *
 * A label is written at the first of its places that has room: inside the chart's box, and on no label written
 * before it, nor on what the labels [keepOff]. A label with no such place is left out, and a chart of more places
 * than [MOST_STRIPS] writes none: that many labels are no way to read a chart.
 */
@Suppress("LongParameterList") // What is drawn, where it stands, and what it is written with and kept off.
internal fun DrawScope.drawDataLabels(
    geometry: PlotGeometry,
    runs: List<DrawnRun>,
    stand: Stand,
    look: ChartLook,
    writing: ChartWriting,
    keepOff: LabelsKeepOff,
    words: LabelWords
) {
    // Of more places than a chart has stops for, no value is written: looked at closer, of those in sight.
    val sight = geometry.inSight
    if (sight.last - sight.first >= MOST_STRIPS) return
    val pad = geometry.metrics.labelGap / 2f
    val room = LabelRoom(
        // The chart's box, in the plot's frame: turned with it, where it is.
        box = geometry.fromScreen(Rect(Offset.Zero, size)),
        pad = pad,
        lift = look.style.markerSize.toPx() / 2f + pad,
        look = look
    )
    val pen = LabelPen(this, geometry, room.box, keepOff, look.style.barRadius.toPx())
    // A stack's total first: it is what the stack comes to, and the label of its outer part gives way to it.
    totalsOf(stand).forEach { (levels, asking) ->
        val own = geometry.readBy(asking.axis)
        own.inSight.forEach { index ->
            val there = levels.filter { it.to.getOrNull(index) != null }
            if (there.isNotEmpty()) {
                val sum = there.sumOf { it.run.values[index] ?: 0.0 }
                val laid = writing.layout(words.total(asking, sum))
                pen.write(laid, own.totalSpots(there, index, sum, stand.slots, geometry.across(laid.size), room))
            }
        }
    }
    runs.forEachIndexed { place, drawn ->
        val levels = stand.levels[place]
        val own = geometry.readBy(drawn.run.series.axis)
        val labels = own.inSight.flatMap { labelsAt(levels, it, words.value) }
        labels.takeIf { drawn.run.series.labels != null }.orEmpty().forEach { label ->
            val laid = writing.layout(label.text)
            pen.write(laid, own.spotsOf(label, stand.slots, geometry.across(laid.size), room))
        }
    }
}

/**
 * What this chart may write past the end of a mark: what each stack whose series asks for it comes to, and the
 * values of each series that writes them over its points, or past its bars where they are not in a stack, the two of
 * a range among them. A chart turned on its side keeps room past its longest bar for the widest of them.
 */
internal fun ChartParts.pastWords(): List<String> {
    val totals = totalsOf(stand).flatMap { (levels, asking) ->
        levels.first().run.values.indices.mapNotNull { index ->
            val there = levels.filter { it.to.getOrNull(index) != null }
            if (there.isEmpty()) null else totalOf(asking, there.sumOf { it.run.values[index] ?: 0.0 })
        }
    }
    val past = stand.levels.filter { levels ->
        val series = levels.run.series
        when (series.labels?.position) {
            null -> false
            ChartDataLabelPosition.Outside -> true
            ChartDataLabelPosition.Auto -> !series.hasBars || series.stack == null
            else -> !series.hasBars
        }
    }
    return totals + past.flatMap { levels ->
        levels.run.values.indices.flatMap { index -> labelsAt(levels, index, ::labelOf).map { it.text } }
    }
}

/**
 * What writes the labels of a chart's values, in [scope]: each at the first of its places that has room, inside
 * [box] and on none of the labels written before it nor on what the labels [keepOff]; upright, where the plot of
 * [geometry] is turned. A bar a label is written on a patch inside has corners of [radius].
 */
private class LabelPen(
    private val scope: DrawScope,
    private val geometry: PlotGeometry,
    private val box: Rect,
    private val keepOff: LabelsKeepOff,
    private val radius: Float
) {
    private val taken = ArrayList(keepOff.written)

    /**
     * Writes the words [laid] at the first of [spots] that has room: on a patch inside a bar that is cut with a
     * texture, and on a plate where a line crosses them there.
     */
    fun write(
        laid: TextLayoutResult,
        spots: List<LabelSpot>
    ) {
        val spot = spots.firstOrNull { spot -> spot.room.isWithin(box) && taken.none { it.overlaps(spot.room) } }
        if (spot != null) {
            taken += spot.room
            val plated = keepOff.lines.any { it.overlaps(spot.room) }
            // Upright, the words are written on the screen as it is: the bar is turned to it too.
            val patch = spot.patch?.let { geometry.turn?.toScreen(it) ?: it }
            scope.upright(geometry, spot.room) { at ->
                when {
                    patch != null -> {
                        val shape = Path().apply { addRoundRect(RoundRect(patch, CornerRadius(radius))) }
                        drawOnPatch(laid, at, spot.color, spot.ground, shape)
                    }

                    plated -> {
                        drawOnPlate(laid, at, spot.color, spot.ground)
                    }

                    else -> {
                        drawWords(laid, spot.color, at)
                    }
                }
            }
        }
    }
}

/**
 * The stacks of [stand] whose totals are written: each as the levels of its series, with the series of it that asks
 * for its total, the first that does.
 */
private fun totalsOf(stand: Stand): List<Pair<List<RunLevels>, ChartSeries>> =
    stand.levels.filter { it.run.series.pile != null }.groupBy { it.run.series.pile }.values.mapNotNull { levels ->
        levels.firstOrNull { it.run.series.labels?.total == true }?.let { levels to it.run.series }
    }

/**
 * The labels of the value the series of [levels] has at the place [index], as [write] writes a value of it there:
 * one, and for a range two, the value it reaches and the value it starts from. A step of a waterfall has its sign.
 *
 * What is written is the value itself, also while the series is on its way to it.
 */
private fun labelsAt(
    levels: RunLevels,
    index: Int,
    write: (ChartSeries, Int, Double) -> String
): List<Label> {
    val run = levels.run
    val value = run.values.getOrNull(index) ?: return emptyList()
    val text = write(run.series, index, value)
    val start = run.bases?.getOrNull(index)
    return when {
        start != null -> {
            listOf(Label(text, levels, index), Label(write(run.series, index, start), levels, index, start = true))
        }

        run.tallies?.getOrNull(index) == Tally.Step -> {
            listOf(Label(signed(text, value), levels, index))
        }

        else -> {
            listOf(Label(text, levels, index))
        }
    }
}

/**
 * The places [label] may be written at, in a box of [words], the one it is written at first where it has room:
 * over the point of a line and under it; at a bar where its labels' position says. Of the two labels of a range,
 * the one at its upper end is written over that end and the one at its lower end under it.
 */
private fun PlotGeometry.spotsOf(
    label: Label,
    slots: BarSlots,
    words: IntSize,
    room: LabelRoom
): List<LabelSpot> {
    val levels = label.levels
    val index = label.index
    val to = levels.to.getOrNull(index) ?: return emptyList()
    val from = levels.from[index]
    val series = levels.run.series
    val bar = slots.of(series.key)?.let { bar(index, it, slots.count, from, to) }
    // Whether the label is at the upper end of its mark: the end the mark reaches where it goes up, and for the
    // label of where the mark starts the other one.
    val upper = (to >= from) != label.start
    return when {
        bar == null && levels.run.bases != null -> {
            val (over, under) = aboutPoint(Offset(xs[index], y(if (label.start) from else to)), words, room)
            listOf(if (upper) over else under)
        }

        bar == null -> {
            aboutPoint(Offset(xs[index], y(to)), words, room)
        }

        else -> {
            val position = series.labels?.position ?: ChartDataLabelPosition.Auto
            val fill = room.look.paint.at(levels, index)
            val patch = bar.takeIf { levels.patternAt(index, room.look) != ChartPattern.None }
            onBar(BarEnds(bar, upper), position, series.stack != null, words, room, fill, patch)
        }
    }
}

/**
 * Where what a stack, the series of [levels], comes to at the place [index], [sum], may be written, in a box of
 * [words]: past the end of the stack on the side of nought the sum is on, over the stack where it comes to nought or
 * more and under it where it comes to less. A stack of lines has it over its outermost point on that side, or under
 * it where it has no room there.
 */
@Suppress("LongParameterList") // The stack, where and what it comes to, and the room its total is written in.
private fun PlotGeometry.totalSpots(
    levels: List<RunLevels>,
    index: Int,
    sum: Double,
    slots: BarSlots,
    words: IntSize,
    room: LabelRoom
): List<LabelSpot> {
    // A sum of nought or more has a value of nought or more in it, which reaches as high as the stack goes; a sum
    // under nought has one under it, which reaches as low.
    val up = sum >= 0.0
    val reached = levels.mapNotNull { it.to[index] }
    val end = if (up) reached.max() else reached.min()
    val slot = levels.firstNotNullOfOrNull { slots.of(it.run.series.key) }
    return if (slot == null) {
        aboutPoint(Offset(xs[index], y(end)), words, room).let { if (up) it else it.asReversed() }
    } else {
        // Past the end alone is asked for: the stack's bar is as wide as its band's bar, and no taller than its end.
        listOf(outside(BarEnds(bar(index, slot, slots.count, end, end), up), words, room))
    }
}

/** Over [point], clear of its mark, and under it. */
private fun aboutPoint(
    point: Offset,
    words: IntSize,
    room: LabelRoom
): List<LabelSpot> = listOf(point.y - room.lift - words.height, point.y + room.lift).map { top ->
    LabelSpot(boxAt(point.x, top, words, room.box), room.look.paint.label, room.look.paint.tooltipContainer)
}

/**
 * A bar, and which of its ends is the end its value is at.
 *
 * @property bar The bar.
 * @property up Whether its value is at its upper end: a bar that goes up from where it stands.
 */
private class BarEnds(
    val bar: Rect,
    val up: Boolean
)

/** Past the end of the bar of [ends], over a bar that goes up and under one that goes down. */
private fun outside(
    ends: BarEnds,
    words: IntSize,
    room: LabelRoom
): LabelSpot {
    val bar = ends.bar
    val top = if (ends.up) bar.top - room.pad - words.height else bar.bottom + room.pad
    val paint = room.look.paint
    return LabelSpot(boxAt(bar.center.x, top, words, room.box), paint.label, paint.tooltipContainer)
}

/**
 * The places a label in a box of [words] may be written at on the bar of [ends], as [position] says, a bar of a
 * stack where [stacked] says so: past its end, and inside it at its end, in its middle or at its start, in the colour
 * that reads on [fill], on a patch of it inside the bar where the bar is cut with a texture and [patch] is the bar.
 * Inside, it is written only where the bar holds it whole, with room at its end and its start.
 */
@Suppress("LongParameterList") // The bar, the position, whether it is of a stack, and what the label is and is on.
private fun onBar(
    ends: BarEnds,
    position: ChartDataLabelPosition,
    stacked: Boolean,
    words: IntSize,
    room: LabelRoom,
    fill: Color,
    patch: Rect?
): List<LabelSpot> {
    val bar = ends.bar
    val wide = bar.width >= words.width
    val holds = wide && bar.height >= words.height + room.pad * 2f
    val inside = { top: Float -> LabelSpot(boxAt(bar.center.x, top, words, bar), inkOn(fill), fill, patch) }
    val atEnd = inside(if (ends.up) bar.top + room.pad else bar.bottom - room.pad - words.height).takeIf { holds }
    val atStart = inside(if (ends.up) bar.bottom - room.pad - words.height else bar.top + room.pad).takeIf { holds }
    val middle = inside(bar.center.y - words.height / 2f).takeIf { wide && bar.height >= words.height }
    val past = outside(ends, words, room).takeUnless { stacked }
    return when (position) {
        ChartDataLabelPosition.Auto -> if (stacked) listOfNotNull(middle) else listOfNotNull(past, atEnd)
        ChartDataLabelPosition.Outside -> listOfNotNull(past ?: atEnd)
        ChartDataLabelPosition.InsideEnd -> listOfNotNull(atEnd)
        ChartDataLabelPosition.Center -> listOfNotNull(middle)
        ChartDataLabelPosition.InsideStart -> listOfNotNull(atStart)
    }
}

/**
 * A box of [words] with its middle at [middle] and its top at [top], on whole pixels, moved along where it would
 * reach out of [within] at a side.
 */
private fun boxAt(
    middle: Float,
    top: Float,
    words: IntSize,
    within: Rect
): Rect {
    val furthest = (within.right - words.width).coerceAtLeast(within.left)
    val left = (middle - words.width / 2f).coerceIn(within.left, furthest).roundToInt().toFloat()
    val y = top.roundToInt().toFloat()
    return Rect(left, y, left + words.width, y + words.height)
}
