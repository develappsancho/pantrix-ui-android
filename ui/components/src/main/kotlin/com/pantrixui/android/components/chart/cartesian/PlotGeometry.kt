package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.common.BAR_BAND_SHARE
import com.pantrixui.android.components.chart.common.ChartWindow
import com.pantrixui.android.components.chart.common.WHOLE
import com.pantrixui.android.components.chart.common.share
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * The measures a plot is laid out by, in pixels.
 *
 * @property labelGap Between the plot and what is written beside it and under it.
 * @property tickSpacing The least room between two marked values.
 * @property reach How far what is drawn on a point reaches past it: the room kept at an edge that has nothing
 *   written at it, so that a mark on the first point or the last is drawn whole.
 * @property barGap Between two bars that stand side by side at a place.
 * @property barMaxWidth The widest a bar is.
 * @property barRadius How round the corners of a bar's end are.
 * @property barBandShare How much of a place's band its bars take.
 * @property stackGap Between two parts of a stack of bars.
 */
@Immutable
internal data class PlotMetrics(
    val labelGap: Float,
    val tickSpacing: Float,
    val reach: Float,
    val barGap: Float = 0f,
    val barMaxWidth: Float = Float.POSITIVE_INFINITY,
    val barRadius: Float = 0f,
    val barBandShare: Float = BAR_BAND_SHARE,
    val stackGap: Float = 0f
)

/**
 * What is written around a plot.
 *
 * @property places The places as they are written, in their order.
 * @property placeLabels Whether they are written under the plot.
 * @property valueLabels Whether the marked values are written beside it.
 * @property placeTitle The title under the places, if any.
 * @property valueTitle The title along the side of the values, if any.
 * @property marks About how many values are marked, or nought for as many as have room.
 * @property banded Whether each place has a band of the plot's width, as a chart with bars gives it, and stands in
 *   the middle of its band. Otherwise the places are points, from the plot's start to its end.
 * @property secondLabels Whether the marked values of a second axis are written at the plot's far side.
 * @property secondTitle The title along that side, if any.
 * @property headroom Whether a line of writing has room over the plot: for the label of a value at its very top.
 * @property past What may be written past the end of a mark, for a plot turned on its side: the far side keeps room
 *   for the widest of it past the longest bar.
 * @property along The places as values, for a chart whose places are moments or numbers on a numeric axis: they are
 *   set out where their values are, and the axis is marked at round moments or numbers, not at the places.
 * @property window The part of the places that is in view: the whole of them, unless the chart is looked at closer.
 */
@Immutable
internal data class PlotWords(
    val places: List<String>,
    val placeLabels: Boolean = true,
    val valueLabels: Boolean = true,
    val placeTitle: String? = null,
    val valueTitle: String? = null,
    val marks: Int = 0,
    val banded: Boolean = false,
    val secondLabels: Boolean = false,
    val secondTitle: String? = null,
    val headroom: Boolean = false,
    val past: List<String> = emptyList(),
    val along: PlacesAlong? = null,
    val window: ChartWindow = WHOLE
)

/**
 * A second axis of values for a plot.
 *
 * @property scale Makes it beside the first, whose lines it shares.
 * @property write A marked value of it as it is written.
 */
internal class SecondValues(
    val scale: (first: ValueScale) -> ValueScale,
    val write: (ValueScale, Double) -> String
)

/**
 * A piece of writing and where its box begins: its left and its top. Words that are [turn]ed, by so many degrees
 * clockwise, are turned about the point at ([x], [y]): the middle of their end, where they are turned back from the
 * left, and of their start where they are turned on from the right. Words of a [color] and a [weight] of their own,
 * as what a funnel's stage lost, are written in them, where the chart that draws them reads them; the chart's label
 * colour and type write the rest.
 */
@Immutable
internal data class PlacedWords(
    val text: String,
    val x: Float,
    val y: Float,
    val turn: Float = 0f,
    val color: Color = Color.Unspecified,
    val weight: FontWeight? = null
)

/**
 * Where everything of a chart is, in the box it has under or beside its legend.
 *
 * @property plot The rectangle the series are drawn in: its foot is the axis of the places, its side the axis of
 *   the values.
 * @property xs Where each place stands along the plot. The first is at the plot's start and the last at its end,
 *   and a single place is in the middle; where the places have bands, each is in the middle of its band. In a
 *   language read from the right the first is at the right.
 * @property scale The axis of values.
 * @property valueLabels The marked values as they are written, each beside its mark.
 * @property placeLabels The places that are written, each under where it stands. Where they do not all have room,
 *   every second, or third, and so on.
 * @property placeTitle The title under the places: in a turned plot, the title of the values, which are under it.
 * @property valueTitle The title along the side of the values: the corner of the box it has once it is turned. In a
 *   turned plot, the title of the places, which are along the side.
 * @property rtl Whether the chart is laid out from the right: the places run from the right and the values are
 *   written at the right.
 * @property metrics The measures the plot was laid out by.
 * @property banded Whether each place has a band of the plot's width and stands in its middle, as in a chart with
 *   bars.
 * @property second The second axis of values, where the chart has one: the series that are read by it stand by it.
 * @property secondLabels Its marked values as they are written, at the plot's far side.
 * @property secondTitle The title along that side.
 * @property along The stretch the plot covers, for a chart whose places stand by their values.
 * @property whole The plot as wide as all its places need: the plot itself, unless a part of the places is in view,
 *   and then the places before that part and after it stand in it past the plot's sides.
 * @property overall The axis of values as all the places have it: the [scale] itself, unless the axes are made
 *   for the part of the places in view. What shows all the places, the navigator, stands by it.
 * @property overallSecond The second axis of values as all the places have it, where the chart has one.
 * @property turn How the plot is turned onto the screen, for a chart whose places go down its side: null for one
 *   whose places go along its foot. Turned, the plot and everything that is drawn in it are of the plot's own frame,
 *   and what is written around it is where it stands on the screen.
 */
@Immutable
@Suppress("LongParameterList") // Everything a layout pass works out, kept together for what draws and points.
internal class PlotGeometry(
    val plot: Rect,
    val xs: List<Float>,
    val scale: ValueScale,
    val valueLabels: List<PlacedWords>,
    val placeLabels: List<PlacedWords>,
    val placeTitle: PlacedWords?,
    val valueTitle: PlacedWords?,
    val rtl: Boolean,
    val metrics: PlotMetrics,
    val banded: Boolean,
    val second: ValueScale? = null,
    val secondLabels: List<PlacedWords> = emptyList(),
    val secondTitle: PlacedWords? = null,
    val along: PlotAlong? = null,
    val whole: Rect = plot,
    val overall: ValueScale = scale,
    val overallSecond: ValueScale? = second,
    val turn: PlotTurn? = null
) {
    /** This plot with the second axis of values for its own: what a series that is read by that axis stands in. */
    private val bySecond: PlotGeometry = when (second) {
        null -> {
            this
        }

        else -> {
            PlotGeometry(
                plot = plot,
                xs = xs,
                scale = second,
                valueLabels = valueLabels,
                placeLabels = placeLabels,
                placeTitle = placeTitle,
                valueTitle = valueTitle,
                rtl = rtl,
                metrics = metrics,
                banded = banded,
                along = along,
                whole = whole,
                turn = turn
            )
        }
    }

    /**
     * This plot as what is read by [axis] stands in it: a series, or a mark at a value. Where a level is, and
     * where a bar ends, goes by the axis the values are of.
     */
    fun readBy(axis: ChartYAxis): PlotGeometry = if (axis == ChartYAxis.Second) bySecond else this

    /** How far one place is from the next, towards the right or, laid out from the right, towards the left. */
    private val stride: Float get() = if (xs.size > 1) xs[1] - xs[0] else 0f

    /**
     * How much of the plot's width a place has to itself: as far as to the next place, or all of it. Places that
     * stand by their values have as much as the nearest two of them are apart.
     */
    val band: Float get() = along?.band ?: if (xs.size > 1) abs(stride) else plot.width

    /** Whether a part of the places is in view, and not all of them: what is drawn is cut at the plot's sides then. */
    val windowed: Boolean get() = whole != plot

    /**
     * Where a line up the plot stands for each mark of the axis of places that is in view: at the places, or at
     * the marked moments or numbers.
     */
    val placeMarks: List<Float> get() = along?.marks?.filter(::inView) ?: seen.map { xs[it] }

    /**
     * The places that are in view, from the first of them to the last, counted from nought: empty where none is.
     * The places go on one way along the plot, and the two are looked for by halving.
     */
    val seen: IntRange by lazy(LazyThreadSafetyMode.NONE) {
        // How far along the plot a place stands, the way the places go on.
        val along: (Int) -> Float = { index -> if (rtl) -xs[index] else xs[index] }
        val from = if (rtl) -(plot.right + HALF) else plot.left - HALF
        val to = if (rtl) -(plot.left - HALF) else plot.right + HALF
        firstIn(xs.size) { along(it) >= from }..(firstIn(xs.size) { along(it) > to } - 1)
    }

    /**
     * The places that are in the plot, if only in part: those in view, and where the places have bands, those whose
     * band reaches past the plot's side. Empty where none is.
     */
    val inPlot: IntRange by lazy(LazyThreadSafetyMode.NONE) {
        val reach = if (banded) band / 2f else HALF
        val along: (Int) -> Float = { index -> if (rtl) -xs[index] else xs[index] }
        val from = if (rtl) -plot.right else plot.left
        val to = if (rtl) -plot.left else plot.right
        firstIn(xs.size) { along(it) + reach > from }..(firstIn(xs.size) { along(it) - reach >= to } - 1)
    }

    /**
     * The places that are drawn: those in view and two more at each side of them, so that a line that goes on past
     * the plot's side, and bends there as its next points bid it, is the line it would be with all its points.
     * All of them, in a chart that shows all its places.
     */
    val inSight: IntRange
        get() = (seen.first - BEYOND).coerceAtLeast(0)..(seen.last + BEYOND).coerceAtMost(xs.lastIndex)

    /** Whether what stands at [x] along the plot is in view: between the plot's sides, to half a pixel. */
    fun inView(x: Float): Boolean = x >= plot.left - HALF && x <= plot.right + HALF

    /** How far along all the places what stands at [x] is: nought at the first of them, one at the last. */
    fun shareAt(x: Float): Float {
        val along = if (rtl) whole.right - x else x - whole.left
        return if (whole.width <= 0f) 0f else along / whole.width
    }

    /**
     * Where the value [at] stands along the plot, for a chart whose places stand by their values, a moment or a
     * number: null for any other chart, and for a value before the plot's start or after its end.
     */
    fun xOf(at: Double): Float? = along?.shareOf(at)?.let { share ->
        val way = (share * whole.width).toFloat()
        if (rtl) whole.right - way else whole.left + way
    }

    /** Where [value] stands up the plot. */
    fun y(value: Double): Float = plot.bottom - scale.share(value) * plot.height

    /**
     * Where the level [value] is drawn as what a filled line, a bar or a band stands on: no further than the axis
     * goes, with the room it keeps past its ends.
     */
    fun yWithin(value: Double): Float = y(value.coerceIn(scale.least - scale.room, scale.most + scale.room))

    /** The level the room under a line is filled down to: nought, or the end of the axis nearest it. */
    val base: Float get() = yWithin(0.0)

    /** The marked values as lines across the plot: how far up each stands. */
    val markLevels: List<Float> get() = scale.marks.map(::y)

    /**
     * The place nearest [x], counted from nought, or -1 for a chart with no places. Places that stand by their
     * values stand any way apart, and the nearest is looked for among them all.
     */
    fun nearest(x: Float): Int = when {
        xs.isEmpty() -> -1
        along != null -> nearestAlong(x)
        stride == 0f -> 0
        else -> ((x - xs.first()) / stride).roundToInt().coerceIn(0, xs.lastIndex)
    }

    /**
     * The strip of the plot that belongs to the place at [index]: halfway to its neighbours, and the plot's height.
     * A place with no neighbour on a side has half a band there.
     */
    fun strip(index: Int): Rect {
        val half = band / 2f
        // Places at even steps are a band apart; places that stand by their values are as far apart as those are.
        val before = xs.getOrNull(index - 1)?.takeIf { along != null }?.let { abs(xs[index] - it) / 2f } ?: half
        val after = xs.getOrNull(index + 1)?.takeIf { along != null }?.let { abs(it - xs[index]) / 2f } ?: half
        return Rect(
            left = (xs[index] - if (rtl) after else before).coerceAtLeast(plot.left),
            top = plot.top,
            right = (xs[index] + if (rtl) before else after).coerceAtMost(plot.right),
            bottom = plot.bottom
        )
    }

    /** The band of the place at [index]: half a band to each side of it, and the plot's height. */
    fun bandAt(index: Int): Rect {
        val half = band / 2f
        return Rect(
            left = (xs[index] - half).coerceAtLeast(plot.left),
            top = plot.top,
            right = (xs[index] + half).coerceAtMost(plot.right),
            bottom = plot.bottom
        )
    }

    /** Where the value [value] of the place at [index] is drawn, or null where there is none. */
    fun point(
        index: Int,
        value: Double?
    ): Offset? = value?.let { Offset(xs[index], y(it)) }
}

/**
 * Lays a plot out in a box of [size].
 *
 * The room is given from the outside in. Under the plot go the places and their title; above it half a line of
 * writing, for the topmost value's. What is left of the height decides how many values are marked, [scale] makes the
 * axis for that many, and the widest of them as [write] writes them decides the room beside the plot. What is left
 * of the width is the plot's.
 *
 * A second axis of values has its room at the plot's far side, as the first has at its near one, and is made once
 * the first is: its marks stand on the first's lines.
 *
 * @param measure how much room a piece of writing takes, in the type the axes are written in.
 * @param scale the axis of values for about so many marks.
 * @param write a marked value as it is written.
 * @param second the second axis of values, for a chart that has one.
 * @param overall the axes of values as all the places have them, where those the plot is laid out by are made for
 *   the part of them in view: the first and the second.
 */
@Suppress("LongParameterList") // What a plot is laid out from: its box, its words, its measures and its axes.
internal fun plotGeometry(
    size: IntSize,
    words: PlotWords,
    metrics: PlotMetrics,
    rtl: Boolean,
    measure: (String) -> IntSize,
    scale: (about: Int) -> ValueScale,
    write: (ValueScale, Double) -> String,
    second: SecondValues? = null,
    overall: Pair<ValueScale, ValueScale?>? = null
): PlotGeometry {
    val room = Room(size, metrics, rtl, measure)
    val over = room.over(words)
    // Names that have no room side by side are turned, and take the room they reach down to under the plot.
    val widest = room.widestPlace(words)
    val turned = room.turnsPlaces(words, widest)
    val tall = room.placesTall(turned, widest, words)
    val height = (size.height - over - room.under(words, tall)).coerceAtLeast(0f)
    val about = if (words.marks > 0) words.marks else marksFor(height, metrics.tickSpacing)
    val values = scale(about)
    val marked = if (words.valueLabels) values.marks.map { write(values, it) } else emptyList()
    val other = second?.scale?.invoke(values)
    val writesOther = second != null && other != null && words.secondLabels
    val markedOther = if (writesOther) other.marks.map { second.write(other, it) } else null
    val (all, allSecond) = overall ?: (values to other)
    val near = room.beside(words.valueLabels, words.valueTitle, marked)
    // With no second axis the far side keeps what a mark on the last point reaches, and no more.
    val far = if (other == null) metrics.reach else room.beside(words.secondLabels, words.secondTitle, markedOther)
    val left = if (rtl) far else near
    val right = (size.width - if (rtl) near else far).coerceAtLeast(left)
    val plot = Rect(left, over, right, over + height)
    val whole = plot.stretchedFor(words.window, rtl)
    val places = room.places(words, plot, whole, turned)
    val xs = places.xs

    fun level(
        axis: ValueScale,
        mark: Int
    ): Float = plot.bottom - axis.share(axis.marks[mark]) * plot.height
    return PlotGeometry(
        plot = plot,
        xs = xs,
        scale = values,
        valueLabels = marked.mapIndexed { index, text -> room.valueLabel(text, plot, level(values, index)) },
        placeLabels = places.labels,
        placeTitle = words.placeTitle?.let { room.placeTitle(it, plot) },
        valueTitle = words.valueTitle?.let { room.valueTitle(it, plot) },
        rtl = rtl,
        metrics = metrics,
        banded = words.banded,
        second = other,
        secondLabels = markedOther.orEmpty().mapIndexed { index, text ->
            room.valueLabel(text, plot, level(checkNotNull(other), index), far = true)
        },
        secondTitle = words.secondTitle?.takeIf { other != null }?.let { room.valueTitle(it, plot, far = true) },
        along = places.along,
        whole = whole,
        overall = all,
        overallSecond = allSecond
    )
}

/**
 * The place of this plot nearest [x], of places that stand by their values: they go on one way along the plot, so it
 * is the first at or past [x], or the one before it, whichever is nearer, and of two as near the earlier.
 */
private fun PlotGeometry.nearestAlong(x: Float): Int {
    val after = firstIn(xs.size) { if (rtl) xs[it] <= x else xs[it] >= x }
    val before = (after - 1).coerceAtLeast(0)
    val at = after.coerceAtMost(xs.lastIndex)
    return if (abs(xs[before] - x) <= abs(xs[at] - x)) before else at
}

/**
 * The first of [count] things, counted from nought, of which [holds] is true, where it is false of every one before
 * the first it is true of and true of every one after: [count] where it is true of none. Found by halving.
 */
internal inline fun firstIn(
    count: Int,
    holds: (Int) -> Boolean
): Int {
    var low = 0
    var high = count
    while (low < high) {
        val middle = (low + high) ushr 1
        if (holds(middle)) high = middle else low = middle + 1
    }
    return low
}

/**
 * This plot as wide as all the places need for the part [window] of them to fill it: its own sides for the whole,
 * and otherwise sides past its own, at which the first place and the last would stand. In a language read from the
 * right the first place stands at the right.
 */
internal fun Rect.stretchedFor(
    window: ChartWindow,
    rtl: Boolean
): Rect {
    if (window == WHOLE || window.share <= 0f) return this
    val wide = width / window.share
    val start = window.start * wide
    val first = if (rtl) right + start - wide else left - start
    return copy(left = first, right = first + wide)
}

/**
 * Where the places of [words] stand along [whole], which is [plot] or, where a part of the places is in view, the
 * plot as wide as all of them need; and what is written under those of them that are in view: at even steps, each
 * written under where it stands, or, where they stand by their values, where their values are, with the marks of
 * the axis.
 */
private fun Room.places(
    words: PlotWords,
    plot: Rect,
    whole: Rect,
    turned: Boolean
): LaidPlaces {
    val along = words.along
    val span = along?.let { spanOf(it.at, words.banded, if (it.gapless) emptyList() else it.also) }
    val laid = if (along != null && span != null) {
        laidAlong(along, span, whole, plot, words.banded)
    } else {
        val xs = placesAlong(whole, words.places.size, rtl, words.banded)
        LaidPlaces(xs, placeLabels(words.places, xs, plot, turned), along = null)
    }
    return if (words.placeLabels) laid else LaidPlaces(laid.xs, emptyList(), laid.along)
}

/**
 * About how many steps an axis that is [length] long is marked in where the axis does not say: as many as stand
 * [apart] from each other, and no more than eight. Three at the least where three fit two thirds as far apart: two
 * steps leave a short axis going on far over its values (to 1000 for 505), and a short axis has room for its marks
 * closer. Two at the least.
 */
internal fun marksFor(
    length: Float,
    apart: Float
): Int {
    val asApart = (length / apart).toInt()
    val closer = if (length >= apart * CLOSER * FEWEST_WHERE_THEY_FIT) FEWEST_WHERE_THEY_FIT else FEWEST
    return asApart.coerceIn(closer, MOST)
}

/**
 * The box a plot is laid out in, and what its writing is laid out by: how much room it keeps around the plot, and
 * where each piece of writing goes once the plot is known.
 */
internal class Room(
    val size: IntSize,
    val metrics: PlotMetrics,
    val rtl: Boolean,
    val measure: (String) -> IntSize
) {
    /** How wide [text] is written. */
    fun wide(text: String): Int = measure(text).width

    /** How tall a line of the axes' writing is. */
    val line: Float = measure(A_DIGIT).height.toFloat()

    /** The furthest right a piece of writing [width] wide can begin and still end inside the box. */
    fun farthest(width: Int): Float = (size.width - width).toFloat().coerceAtLeast(0f)

    /**
     * The room over the plot: half a line for the topmost value's writing, or what a mark reaches, or a whole line
     * and a gap where the values are written at their marks, for the label of a value at the plot's very top.
     */
    fun over(words: PlotWords): Float = maxOf(
        metrics.reach,
        if (words.valueLabels || words.secondLabels) line / 2f else 0f,
        if (words.headroom) line + metrics.labelGap else 0f
    )

    /** The room under the plot: the places, written [places] tall, and their title. */
    fun under(
        words: PlotWords,
        places: Float = line
    ): Float {
        val title = if (words.placeTitle != null) metrics.labelGap + line else 0f
        return (if (words.placeLabels) metrics.labelGap + places else metrics.reach) + title
    }

    /**
     * The room beside the plot for an axis of values: the widest of its [marked] values as they are written, where
     * it writes its [labels], and its [title].
     */
    fun beside(
        labels: Boolean,
        title: String?,
        marked: List<String>?
    ): Float {
        val widest = marked?.maxOfOrNull { measure(it).width } ?: 0
        return (if (labels) widest + metrics.labelGap else metrics.reach) +
            (if (title != null) line + metrics.labelGap else 0f)
    }

    /**
     * A marked value beside the plot, its middle at [level], moved in where it would stand out of the box: at the
     * side the values are written at, or for a second axis at the [far] one.
     */
    fun valueLabel(
        text: String,
        plot: Rect,
        level: Float,
        far: Boolean = false
    ): PlacedWords = PlacedWords(
        text = text,
        x = if (rtl != far) plot.right + metrics.labelGap else plot.left - metrics.labelGap - measure(text).width,
        y = (level - line / 2f).coerceIn(0f, (size.height - line).coerceAtLeast(0f))
    )

    /** The title under the places: in the middle of the plot, at the foot of the box. */
    fun placeTitle(
        title: String,
        plot: Rect
    ): PlacedWords {
        val width = measure(title).width
        return PlacedWords(title, (plot.center.x - width / 2f).coerceIn(0f, farthest(width)), size.height - line)
    }

    /**
     * The title along the side of the values, or for a second axis along the [far] side. Turned to read along the
     * side, its box is as wide as a line is tall, and as tall as the title is long.
     */
    fun valueTitle(
        title: String,
        plot: Rect,
        far: Boolean = false
    ): PlacedWords {
        val length = measure(title).width
        val x = if (rtl != far) size.width - line else 0f
        return PlacedWords(title, x, (plot.center.y - length / 2f).coerceAtLeast(0f))
    }

    /**
     * The marks of an axis of moments or numbers as they are written under the plot, each a place along it and what
     * it says: its middle under where it stands, moved in where it would stand out of the box, and left out where it
     * would then stand on the one before it. From the box's left to its right.
     */
    fun markLabels(
        marks: List<Pair<Float, String>>,
        plot: Rect
    ): List<PlacedWords> {
        val written = ArrayList<PlacedWords>()
        var free = Float.NEGATIVE_INFINITY
        marks.sortedBy { it.first }.forEach { (at, text) ->
            val width = wide(text)
            val x = (at - width / 2f).coerceIn(0f, farthest(width))
            if (x >= free) {
                written += PlacedWords(text, x, plot.bottom + metrics.labelGap)
                free = x + width + metrics.labelGap
            }
        }
        return written
    }
}

/**
 * The stretch of an axis a plot covers for places that stand at [at], which are in the order of their values: from
 * the first to the last, and where the places have bands half a band more at each end, a band being as long as the
 * nearest two places are apart; and as far as the values [also] are, where they are further. Null for no places.
 */
internal fun spanOf(
    at: List<Double>,
    banded: Boolean,
    also: List<Double> = emptyList()
): SpanAlong? {
    if (at.isEmpty()) return null
    val gap = at.zipWithNext { one, next -> next - one }.filter { it > 0.0 }.minOrNull() ?: 0.0
    val pad = if (banded) gap / 2.0 else 0.0
    val from = minOf(at.first() - pad, also.minOrNull() ?: Double.POSITIVE_INFINITY)
    val to = maxOf(at.last() + pad, also.maxOrNull() ?: Double.NEGATIVE_INFINITY)
    return SpanAlong(from, to, gap)
}

/**
 * Lays a plot out by the values its places stand at: the places of [places] where their values are along [span],
 * from the start of [whole] to its end, or from its right in a language read from there, or at even steps where they
 * are gapless; and, for the stretch that is in view, which is what of it lies in [plot], the marks of the finest step
 * that have room, each with its middle under where it stands. Marks have room where the widest of them, and a gap,
 * is no wider than the way between the nearest two. A mark of gapless places stands at the first place at it or
 * after it, and of two at one place the later is written there. [banded] places have half a band past each end.
 */
internal fun Room.laidAlong(
    places: PlacesAlong,
    span: SpanAlong,
    whole: Rect,
    plot: Rect,
    banded: Boolean
): LaidPlaces {
    val way = AlongWay(span, places.at.takeIf { places.gapless }, whole, rtl, banded, places.read)
    // The values at the plot's two sides: all of the stretch, unless a part of the places is in view.
    val sides = listOf(plot.left, plot.right).map(way::valueAt)
    val marks = way.placed(places.marks(sides.min(), sides.max()) { way.fit(it, plot, this) })
    return LaidPlaces(
        xs = way.xs(places.at),
        labels = markLabels(marks.map { (at, mark) -> at to mark.text }, plot),
        along = way.laid(places.at.size, marks.map { it.first })
    )
}

/**
 * Where [count] places stand along [plot]: from its start to its end, and a single one in its middle; or, [banded],
 * each in the middle of an equal share of the plot's width.
 */
internal fun placesAlong(
    plot: Rect,
    count: Int,
    rtl: Boolean,
    banded: Boolean
): List<Float> = Places(count) { index ->
    val along = when {
        banded -> (index + HALF) / count
        count == 1 -> HALF
        else -> index.toFloat() / (count - 1)
    }
    if (rtl) plot.right - along * plot.width else plot.left + along * plot.width
}

/**
 * Where [size] places stand along a plot, each worked out by [at] when it is asked for: a chart of a hundred
 * thousand places keeps no list of where they stand, of which it draws the few that are in sight.
 */
internal class Places(
    override val size: Int,
    private val at: (Int) -> Float
) : AbstractList<Float>() {
    override fun get(index: Int): Float {
        if (index !in 0 until size) throw IndexOutOfBoundsException("Place $index of $size")
        return at(index)
    }
}

/**
 * How wide the widest of [names] is written, as [measure] measures them. Of a few, each is measured. Of more than
 * [MANY], the longest by their letters are, [SAMPLE] different ones of them, and as many of those a letter
 * shorter: a chart of a hundred thousand places does not lay out a hundred thousand names to learn how far apart to
 * write a dozen. A name of few and wide letters among many of more and narrower ones can be missed, and is then
 * written over its neighbour.
 */
internal fun widestOf(
    names: List<String>,
    measure: (String) -> IntSize
): Int {
    if (names.size <= MANY) return names.maxOf { measure(it).width }
    val longest = names.maxOf { it.length }
    return listOf(longest, longest - 1).maxOf { letters ->
        val some = names.asSequence().filter { it.length == letters }.distinct().take(SAMPLE)
        some.maxOfOrNull { measure(it).width } ?: 0
    }
}

/** How many names are all measured to find the widest, and how many of the longest are measured of more. */
private const val MANY = 256
private const val SAMPLE = 16

/** How many places past each side of what is in view are drawn. */
private const val BEYOND = 2

/** What a line of the axes' writing is as tall as. */
private const val A_DIGIT = "0"
private const val HALF = 0.5f

/**
 * The fewest and the most steps an axis is marked in where it does not say how many; the fewest it is marked in
 * where they fit, and how much closer than the axis asks its marks may stand for them.
 */
private const val FEWEST = 2
private const val MOST = 8
private const val FEWEST_WHERE_THEY_FIT = 3
private const val CLOSER = 2f / 3f
