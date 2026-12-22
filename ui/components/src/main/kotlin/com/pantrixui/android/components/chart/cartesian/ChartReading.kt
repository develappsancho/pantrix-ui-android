package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import androidx.compose.ui.geometry.Offset
import com.pantrixui.android.components.chart.common.ChartPaint
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.time.ChartClock
import com.pantrixui.android.components.chart.time.TimeMark
import com.pantrixui.android.components.chart.time.TimeWords
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.platform.systemUtcOffset
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToLong
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * How a chart writes what it shows: its places, as its axis of places says or as they write themselves, and its
 * values, as its tooltip or the axis they are read by says or in the theme's language.
 *
 * A chart whose places are moments writes them as its axis of places' `time` says, by the clock that names, or in
 * the theme's language and by [utcOffset], the screen's clock.
 *
 * An axis that reads stacks standing as their shares, one of [shares], writes shares beside it where it writes
 * nothing of its own.
 *
 * @param utcOffset How far the screen's clock is ahead of UTC at a moment, where the axis names no clock of its own.
 * @property strings The theme's words.
 * @property places Every place as it is written, in the chart's order.
 */
@Immutable
@Suppress("LongParameterList") // The series, the axes, the tooltip, the stacks and the theme's words.
internal class ChartReading(
    private val model: CartesianModel,
    xAxis: ChartAxis?,
    private val yAxis: ChartAxis?,
    private val secondAxis: ChartAxis?,
    private val tooltip: ((Double) -> String)?,
    val strings: PantrixStrings,
    private val shares: Set<ChartYAxis> = emptySet(),
    utcOffset: (Instant) -> Duration = ::systemUtcOffset
) {
    /** What the chart says while it has no value to draw. */
    val noData: String get() = strings.noData

    /** What the sum of a stack is called. */
    val total: String get() = strings.total

    /** How moments are written, for a chart whose places are moments. */
    private val moments: TimeWords? = model.times?.let {
        TimeWords(ChartClock(xAxis?.time?.offset ?: utcOffset), strings, xAxis?.time?.format)
    }

    /** The finest unit the chart's places are told apart by, for a chart whose places are moments. */
    private val unit: ChartTimeUnit = moments?.unitOf(model.times.orEmpty()) ?: ChartTimeUnit.Day

    /** How each place is written where the axis says more of it than its words: none where it does not. */
    private val placeLabels: List<ChartPlaceLabel>? = xAxis?.placeLabel?.let { label -> model.places.map(label) }

    /** Each place as the tooltip's heading and a screen reader say it. */
    val places: List<String> = model.places.mapIndexed { index, place ->
        placeLabels?.get(index)?.said()
            ?: xAxis?.label?.invoke(place)
            ?: moments?.place(model.times.orEmpty()[index], unit)
            ?: model.numbers?.let { numbers -> xAxis?.format?.invoke(numbers[index]) }
            ?: written(place)
    }

    /**
     * Each place as it is written along the axis, where the places are names: in its own colour and weight, with a
     * second line, where the axis gives a place's label.
     */
    val placeNames: List<String> = placeLabels?.map { it.asName() } ?: places

    /**
     * The places as the values they stand by along the axis, and what marks a stretch of the axis: moments, or the
     * numbers of a numeric axis. Null for a chart whose places are names.
     */
    val along: PlacesAlong? = when {
        moments != null -> PlacesAlong(
            at = model.times.orEmpty().map(Long::toDouble),
            marks = { from, to, fit ->
                val marked = { marks: List<TimeMark> -> marks.map { AxisMark(it.moment.toDouble(), it.text) } }
                marked(moments.marksOf(from.roundToLong(), to.roundToLong(), unit) { fit(marked(it)) })
            },
            read = { (it as? Instant)?.toEpochMilliseconds()?.toDouble() },
            gapless = xAxis?.time?.gapless == true
        )

        model.numbers != null -> PlacesAlong(
            at = model.numbers,
            marks = { from, to, fit ->
                val given = xAxis?.values
                if (given != null) {
                    // The places the axis is told to mark, those of them the plot covers, each written as it says.
                    given.filter { it in from..to }.map { AxisMark(it, xAxis.format?.invoke(it) ?: written(it)) }
                } else {
                    val write = { scale: ValueScale, value: Double ->
                        xAxis?.format?.invoke(value) ?: scale.written(value, strings)
                    }
                    numberMarks(from, to, write, fit)
                }
            },
            read = { (it as? Number)?.toDouble()?.takeIf(Double::isFinite) }
        )

        else -> null
    }

    /** How the axis [axis] says its values are written, where it says. */
    private fun formatOf(axis: ChartYAxis): ((Double) -> String)? = when (axis) {
        ChartYAxis.First -> yAxis?.format
        ChartYAxis.Second -> secondAxis?.format
    }

    /**
     * A value that is read by [axis] as it is written in the tooltip and to a screen reader: as the tooltip says,
     * or else as its axis.
     */
    fun value(
        value: Double,
        axis: ChartYAxis = ChartYAxis.First
    ): String = tooltip?.invoke(value) ?: formatOf(axis)?.invoke(value) ?: strings.decimal(value)

    /**
     * A value as it is written beside the axis [axis]: short where the axis is of large numbers, and a share of a
     * hundred where it reads shares.
     */
    fun mark(
        scale: ValueScale,
        value: Double,
        axis: ChartYAxis = ChartYAxis.First
    ): String = formatOf(axis)?.invoke(value)
        ?: if (axis in shares) strings.signedShare(value, scale.digits) else scale.written(value, strings)

    /**
     * A value of a series that is read by [axis] as it is written at its mark: as [own] says, or else as its axis,
     * or else in the theme's language, short from ten thousand on. A [share] is written as a share of a hundred.
     */
    fun label(
        value: Double,
        axis: ChartYAxis,
        own: ((Double) -> String)?,
        share: Boolean = false
    ): String = (own ?: formatOf(axis))?.invoke(value) ?: if (share) strings.shareOf(value) else strings.plain(value)

    /**
     * The value [value] that [run] has at the place [index] as it is written in the tooltip and to a screen
     * reader: a range as its two values with a dash between them, a step of a waterfall with its sign, a candle as
     * its four values, each called by what it is, and any other as itself.
     */
    fun textOf(
        run: SeriesRun,
        index: Int,
        value: Double
    ): String {
        val axis = run.series.axis
        val from = run.bases?.getOrNull(index)
        val high = run.highs?.getOrNull(index)
        val low = run.lows?.getOrNull(index)
        return when {
            from != null && high != null && low != null -> {
                fourOf(from, high, low, value).joinToString(", ") { (name, amount) -> "$name ${value(amount, axis)}" }
            }

            from != null -> {
                value(from, axis) + BETWEEN + value(value, axis)
            }

            run.tallies?.getOrNull(index) == Tally.Step -> {
                signed(value(value, axis), value)
            }

            else -> {
                value(value, axis)
            }
        }
    }

    /** The four values of a candle, each with what it is called in the theme's language, in the order they are said. */
    private fun fourOf(
        open: Double,
        high: Double,
        low: Double,
        close: Double
    ): List<Pair<String, Double>> = listOf(
        strings.openingValue to open,
        strings.highestValue to high,
        strings.lowestValue to low,
        strings.closingValue to close
    )

    /**
     * The rows [point] has in a tooltip, and what a screen reader is told of it: itself, and for a candle a row
     * for each of its four values, called by what it is and written as the candle's axis says.
     */
    fun rowsOf(point: ChartPoint): List<ChartPoint> {
        val from = point.from
        val high = point.high
        val low = point.low
        if (from == null || high == null || low == null) return listOf(point)
        val axis = model.runs.firstOrNull { it.series.key == point.series }?.series?.axis ?: ChartYAxis.First
        return fourOf(from, high, low, point.value).map { (name, amount) ->
            point.copy(name = name, value = amount, text = value(amount, axis))
        }
    }

    /**
     * What a mark is to a screen reader: its label, and the value or the place it stands at, or the two it goes
     * between. Null for a mark with no label, which says nothing to the eye either.
     */
    fun said(mark: ChartMark): String? = mark.label?.let { label ->
        val places = when (mark) {
            is ChartReferenceLine -> listOf(mark.x)
            is ChartReferenceBand -> listOf(mark.x1, mark.x2)
        }
        val at = mark.levels.map { value(it, mark.axis) } + places.mapNotNull { place -> place?.let(::placed) }
        if (at.isEmpty()) label else "$label: " + at.joinToString(BETWEEN)
    }

    /**
     * A place a mark stands at, as it is written: a place of the chart as the chart writes it, and a moment or a
     * number that is none of its places as a place of its own would be. Null for a place the chart does not have.
     */
    private fun placed(place: Any): String? = places.getOrNull(model.indexOf(place))
        ?: (place as? Instant)?.let { moments?.place(it.toEpochMilliseconds(), unit) }
        ?: (place as? Number)?.takeIf { model.numbers != null }?.let(::written)

    /**
     * A place that no axis says how to write: a whole number in the theme's digits, any other number in the theme's
     * way with a fraction, anything else as itself. Whole by its value and not by its type: `3.0` is written as the
     * `Int` `3` is.
     */
    private fun written(place: Any): String = when {
        place is Number && place.isWhole() -> strings.number(place.toInt())
        place is Number -> strings.decimal(place.toDouble())
        else -> place.toString()
    }
}

/** Whether this number has no part of one, and is one an `Int` holds. */
private fun Number.isWhole(): Boolean = toDouble() == toInt().toDouble()

/**
 * The values at the place [index], as they are handed to a tooltip and to a press: of every series of [stand] that
 * has one there, or of the one whose key is [series].
 */
@Suppress("LongParameterList") // The place, whose values, and what they are read from and written with.
internal fun pointsAt(
    index: Int,
    series: String?,
    model: CartesianModel,
    stand: Stand,
    reading: ChartReading,
    paint: ChartPaint,
    percent: Boolean = false
): List<ChartPoint> = stand.levels.mapNotNull { levels ->
    val run = levels.run
    val value = run.values.getOrNull(index)
    if (value == null || (series != null && run.series.key != series)) {
        null
    } else {
        // Where its mark starts is told of a range, and of a step of a waterfall, which a total is not.
        val step = run.tallies?.getOrNull(index) == Tally.Step
        val text = reading.textOf(run, index, value)
        // A value of a stack that stands as shares is told with its share, the height of its mark.
        val share = levels.to[index]?.minus(levels.from[index]).takeIf { percent && run.series.pile != null }
        ChartPoint(
            series = run.series.key,
            name = run.series.name,
            x = model.places[index],
            label = reading.places[index],
            value = value,
            text = share?.let { reading.strings.withShare(text, it) } ?: text,
            color = paint.at(levels, index),
            from = run.bases?.getOrNull(index) ?: levels.from[index].takeIf { step },
            high = run.highs?.getOrNull(index),
            low = run.lows?.getOrNull(index)
        )
    }
}

/** What a step of a waterfall is written as: [text], with a plus before it where [value] adds. */
internal fun signed(
    text: String,
    value: Double
): String = if (value > 0.0) "+$text" else text

/**
 * What a pointer at [at] points at: the place nearest it, and, where the series are told apart, the series whose
 * value there is nearest it. Null for a chart with no places.
 */
internal fun selectionAt(
    at: Offset,
    geometry: PlotGeometry,
    places: List<Any>,
    stand: Stand,
    shared: Boolean
): ChartSelection? {
    val index = geometry.nearest(at.x)
    if (index < 0) return null
    val nearest = if (shared) null else nearestSeries(index, at, geometry, stand)
    return ChartSelection(places[index], nearest)
}

/**
 * The key of the series whose value at the place [index] is drawn nearest [at]. A line is as far as its point is
 * above or under the pointer, less what the mark on a pointed value covers; a band is as far as the nearer of its
 * two lines, and a bar as far as its nearest edge, and neither is any way at all from a pointer that is on it. Of
 * two that are as near, it is the one drawn later, which is on top: the bars behind the others are drawn first.
 */
internal fun nearestSeries(
    index: Int,
    at: Offset,
    geometry: PlotGeometry,
    stand: Stand
): String? = stand.levels.sortedBy { !it.run.series.standsBehind }.asReversed()
    .mapNotNull { levels ->
        val to = levels.to.getOrNull(index)
        to?.let { levels.run.series.key to geometry.wayTo(at, levels, index, it, stand.slots) }
    }
    .minByOrNull { it.second }
    ?.first

/** How far the pointer at [at] is from what is drawn for the value that reaches [to] at the place [index]. */
private fun PlotGeometry.wayTo(
    at: Offset,
    levels: RunLevels,
    index: Int,
    to: Double,
    slots: BarSlots
): Float {
    val slot = slots.of(levels.run.series.key)
    // Where the value is drawn goes by the axis its series is read by.
    val own = readBy(levels.run.series.axis)
    return if (slot == null) {
        // A line starts where it ends: the two are one point, and the way to it is how far it is above or under.
        val reached = own.y(to)
        val started = if (levels.run.bases != null) own.y(levels.from[index]) else reached
        val outside = maxOf(min(reached, started) - at.y, at.y - max(reached, started), 0f)
        (outside - metrics.reach / 2f).coerceAtLeast(0f)
    } else {
        val bar = own.bar(index, slot, slots.count, levels.from[index], to)
        val aside = maxOf(bar.left - at.x, at.x - bar.right, 0f)
        val above = maxOf(bar.top - at.y, at.y - bar.bottom, 0f)
        hypot(aside, above)
    }
}

/** What stands between the two ends of a band as they are said: a dash, with room about it. */
private const val BETWEEN = " \u2013 "

/** What a place is to a screen reader: its name, and each value there with the name of its series. */
internal fun spoken(
    label: String,
    points: List<ChartPoint>
): String = when (points.size) {
    0 -> label
    1 -> "$label: ${points.single().text}"
    else -> "$label: " + points.joinToString(", ") { "${it.name} ${it.text}" }
}
