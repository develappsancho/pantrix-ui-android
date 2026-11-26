package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.components.chart.common.ValuesInMotion
import com.pantrixui.android.foundation.token.motion.PantrixMotion
import kotlin.time.Instant

/**
 * A chart's series set out along the places their rows name: every place any series names, once, in the order they
 * are first named, and for each series its value at each of them.
 *
 * @property places The places, as the series' `x` gave them.
 * @property runs The series, each with a value or none for every place.
 * @property times When each place is, in milliseconds from the start of 1970, for a chart whose places are
 *   moments: they stand in the order of time then. Null for places that are names.
 * @property numbers What number each place is, for a chart whose places are numbers on a numeric axis: they stand in
 *   the order of their numbers then. Null for any other chart.
 */
@Immutable
internal data class CartesianModel(
    val places: List<Any>,
    val runs: List<SeriesRun>,
    val times: List<Long>? = null,
    val numbers: List<Double>? = null
) {
    private val indexes: Map<Any, Int> = places.withIndex().associate { (index, place) -> place to index }

    /** Where [place] stands among the places, counted from nought, or -1 where no series names it. */
    fun indexOf(place: Any): Int = indexes[place] ?: -1

    /** The series that are drawn: all but those whose keys are in [hidden]. */
    fun shown(hidden: Set<String>): List<SeriesRun> = runs.filterNot { it.series.key in hidden }
}

/**
 * A series along the places of its chart.
 *
 * @property series The series.
 * @property place Where it stands among its chart's series, counted from nought, the hidden ones among them: what
 *   its colour goes by, so that a series keeps its colour while another is out of sight.
 * @property values Its value at each of the chart's places, and null where it has none. For a range, the higher of
 *   its two; for a waterfall, what a step adds and what a total comes to; for a candle, its close.
 * @property bases Where its mark starts at each place, for a series whose marks start where its rows say: the lower
 *   values of a range, the openings of candles. Null for a series that stands on nought, on its stack or on its
 *   own steps.
 * @property tallies What each place of a waterfall is: a step or a total. Null for any other series.
 * @property highs The highest each candle reached. Null for a series that is not of candles.
 * @property lows The lowest each candle reached. Null for a series that is not of candles.
 * @property colors The colour of each candle of its own, unspecified for one that takes the colour of its way. Null
 *   for a series that is not of candles, or that gives none of them a colour.
 */
@Immutable
internal data class SeriesRun(
    val series: ChartSeries,
    val place: Int,
    val values: List<Double?>,
    val bases: List<Double?>? = null,
    val tallies: List<Tally>? = null,
    val highs: List<Double?>? = null,
    val lows: List<Double?>? = null,
    val colors: List<Color>? = null
)

/** The least and the most of the values a chart draws. */
internal data class Extent(
    val least: Double,
    val most: Double
)

/** The places [named], in the order of their numbers, where every one of them is a number; null otherwise. */
private fun numbersOf(named: Collection<Any>): List<Number>? = named.filterIsInstance<Number>()
    .takeIf { it.isNotEmpty() && it.size == named.size && it.all { number -> number.toDouble().isFinite() } }
    ?.sortedBy { it.toDouble() }

/**
 * Sets [series] out along the places they name. A place is one place for every series that names it, by being
 * equal: two rows that give the same name stand at the same place, and the later of two rows of one series that do
 * is the one that counts.
 *
 * Places stand in the order they are first named. Where every one of them is a moment, a `kotlin.time.Instant`,
 * they stand in the order of time instead, whatever the order of the rows; and on a [numeric] axis, where every one
 * of them is a number, in the order of their numbers.
 */
internal fun cartesianModel(
    series: List<ChartSeries>,
    numeric: Boolean = false
): CartesianModel {
    val keys = series.map { it.key }
    val twice = keys.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
    require(twice.isEmpty()) { "The series of a chart are told apart by their keys, and two have the same: $twice" }
    val read = series.map { it.points() }
    val named = LinkedHashSet<Any>()
    read.forEach { points -> points.forEach { named += it.x } }
    val moments = named.filterIsInstance<Instant>().takeIf { it.isNotEmpty() && it.size == named.size }?.sorted()
    val numbers = if (numeric) numbersOf(named) else null
    val places: List<Any> = moments ?: numbers ?: named.toList()
    val indexes = places.withIndex().associate { (index, place) -> place to index }
    val runs = series.mapIndexed { place, one -> runOf(one, place, read[place], indexes) }
    return CartesianModel(places, runs, moments?.map { it.toEpochMilliseconds() }, numbers?.map { it.toDouble() })
}

/** The series [one] at its [place] among the chart's series, along the places [indexes] counts, from its [points]. */
private fun runOf(
    one: ChartSeries,
    place: Int,
    points: List<SeriesPoint>,
    indexes: Map<Any, Int>
): SeriesRun {
    // A series that takes a missing value for nought has nought wherever it has no value.
    val none: Double? = if (one.takesNoneForNought) 0.0 else null
    val values = MutableList(indexes.size) { none }
    val bases = if (one.startsWhereItsRowsSay) MutableList<Double?>(indexes.size) { null } else null
    val highs = if (one is CandlestickSeries<*>) MutableList<Double?>(indexes.size) { null } else null
    val lows = highs?.toMutableList()
    val own = (one as? CandlestickSeries<*>)?.colorOf != null
    val colors = if (own) MutableList(indexes.size) { Color.Unspecified } else null
    val totals = HashSet<Int>()
    points.forEach { point ->
        val index = indexes.getValue(point.x)
        values[index] = point.value ?: none
        bases?.set(index, point.from)
        highs?.set(index, point.high)
        lows?.set(index, point.low)
        colors?.set(index, point.color)
        // The later of two rows that name a place is the one that counts, for what the place is too.
        if (point.total) totals += index else totals -= index
    }
    val tallies = if (one is WaterfallSeries<*>) tallied(values, totals) else null
    return SeriesRun(one, place, values, bases, tallies, highs, lows, colors)
}

/**
 * The least and the most of the levels those of [runs] that are read by [axis] reach in the plot, or null where
 * they have no value at all: of their values, for the series of a stack of what the stack comes to, for a range of
 * its lower values too, and for candles of the ends of their wicks; at the places [within], where it names some,
 * and at all of them otherwise. The values in [also] are taken in with them: what else is drawn against the axis.
 */
internal fun extentOf(
    runs: List<SeriesRun>,
    axis: ChartYAxis = ChartYAxis.First,
    also: List<Double> = emptyList(),
    percent: Boolean = false,
    within: IntRange? = null
): Extent? {
    val levels = levelsOf(runs.filter { it.series.axis == axis }, percent = percent)
    val taken = { index: Int -> within == null || index in within }
    // Where a range starts is as much a level of the plot as where it ends.
    val started = levels.filter { it.run.bases != null }.flatMap { own ->
        own.from.filterIndexed { index, _ -> own.to[index] != null && taken(index) }
    }
    val wicks = levels.flatMap { listOfNotNull(it.run.highs, it.run.lows) }
        .flatMap { ends -> ends.filterIndexed { index, _ -> taken(index) } }
        .filterNotNull()
    val reached = levels.flatMap { own -> own.to.filterIndexed { index, _ -> taken(index) } }.filterNotNull() +
        started + wicks + also
    return if (reached.isEmpty()) null else Extent(reached.min(), reached.max())
}

/** The values of [run] as they are drawn now: on their way where they are changing, and its own otherwise. */
internal fun ValuesInMotion.valuesOf(run: SeriesRun): List<Double?> = valuesOf(run.series.key, run.values)

/** Where the marks of [run] start as they are drawn now, for a run whose marks start where its rows say. */
internal fun ValuesInMotion.basesOf(run: SeriesRun): List<Double?>? =
    run.bases?.let { valuesOf(run.series.key + BASES, it) }

/** The highest each candle of [run] reaches as it is drawn now, for a run of candles. */
internal fun ValuesInMotion.highsOf(run: SeriesRun): List<Double?>? =
    run.highs?.let { valuesOf(run.series.key + HIGHS, it) }

/** The lowest each candle of [run] reaches as it is drawn now, for a run of candles. */
internal fun ValuesInMotion.lowsOf(run: SeriesRun): List<Double?>? =
    run.lows?.let { valuesOf(run.series.key + LOWS, it) }

/**
 * Takes [runs] at the places [at] for what the chart shows from now on: each series' values go from what is drawn
 * at the moment to what they are, where the places are those the chart had.
 */
internal suspend fun ValuesInMotion.moveTo(
    runs: List<SeriesRun>,
    at: List<Any>,
    motion: PantrixMotion
) {
    val others = runs.flatMap { run ->
        listOf(BASES to run.bases, HIGHS to run.highs, LOWS to run.lows).mapNotNull { (under, values) ->
            values?.let { run.series.key + under to it }
        }
    }
    moveTo(runs.associate { it.series.key to it.values } + others, at, motion)
}

/**
 * What the other values of a series are kept under while they move, after its key: the lower values of a range and
 * the openings of candles, and the two ends of the candles' wicks. No key ends in any of them.
 */
private const val BASES = "/from"
private const val HIGHS = "/high"
private const val LOWS = "/low"
