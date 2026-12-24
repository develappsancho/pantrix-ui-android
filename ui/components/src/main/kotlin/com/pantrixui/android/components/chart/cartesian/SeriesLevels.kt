package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import com.pantrixui.android.components.chart.common.ChartMissing
import kotlin.math.abs

/**
 * A series as it stands in the plot: at each place the level it starts from and the level its value reaches, in
 * the values of the axis.
 *
 * @property run The series.
 * @property from Where the series starts at each place: nought, or as far as the series of its stack before it
 *   have gone on its side of nought. For a range, its own lower value; for a step of a waterfall, what the steps
 *   before it have come to.
 * @property to Where its value reaches at each place, and null where it has none.
 * @property outer Whether its value is the last of its stack on its side of nought at each place: the end of the
 *   stack's bar there is this series' own.
 */
@Immutable
internal class RunLevels(
    val run: SeriesRun,
    val from: List<Double>,
    val to: List<Double?>,
    val outer: List<Boolean>
) {
    /** Whether the series' marks start somewhere of their own in the plot: a range, the steps of a waterfall. */
    val floats: Boolean get() = run.bases != null || run.tallies != null

    /**
     * The stretches a line through the values is drawn in, in their order: counted once, and none before it is asked.
     */
    private val stretches: List<Stretch> by lazy(LazyThreadSafetyMode.NONE) {
        stretchesOf(to.mapIndexed { index, level -> index.takeIf { level != null } }, connects).map(::stretchOf)
    }

    /** Whether the line goes on over the places that have no value. */
    private val connects: Boolean get() = (run.series as? LineSeries<*>)?.missing == ChartMissing.Connect

    /** The stretch that goes through the place [index]: the last that starts there or before it. */
    fun stretchAt(index: Int): Stretch {
        val after = firstIn(stretches.size) { stretches[it].first > index }
        return stretches[(after - 1).coerceAtLeast(0)]
    }

    /** The stretch of the line that goes through [places]. */
    private fun stretchOf(places: List<Int>): Stretch {
        val furthest = places.maxBy { abs((to[it] ?: 0.0) - from[it]) }
        return Stretch(
            first = places.first(),
            furthest = to[furthest] ?: 0.0,
            standsAt = from[furthest],
            leastFoot = places.minOf { from[it] },
            mostFoot = places.maxOf { from[it] }
        )
    }
}

/**
 * A stretch of a line, over places that follow one another, as its fill goes by it.
 *
 * @property first The first of its places.
 * @property furthest The level of its point that is furthest from what it stands on.
 * @property standsAt What that point stands on.
 * @property leastFoot The lowest of what its points stand on.
 * @property mostFoot The highest of it.
 */
@Immutable
internal class Stretch(
    val first: Int,
    val furthest: Double,
    val standsAt: Double,
    val leastFoot: Double,
    val mostFoot: Double
)

/**
 * The series of a chart as they stand in its plot: the levels each starts from and reaches, and the bars of a place
 * shared out among the series that have bars.
 */
@Immutable
internal class Stand(
    val levels: List<RunLevels>,
    val slots: BarSlots
)

/**
 * How [runs] stand in the plot, each with the [values] it has, and the [bases] where its marks start where its rows
 * say: its own, unless they are on their way there.
 */
internal fun standOf(
    runs: List<SeriesRun>,
    values: List<List<Double?>> = runs.map { it.values },
    bases: List<List<Double?>?> = runs.map { it.bases },
    percent: Boolean = false
): Stand = Stand(levelsOf(runs, values, bases, percent), barSlots(runs))

/**
 * Stands [runs] in the plot, each with the [values] it has: its own, unless they are on their way there. A series
 * stands by itself on nought, and a series of a stack on those of its stack that come before it. Over nought a
 * stack goes up and under it down, each side by itself. A stack is of the series of one axis.
 *
 * A range stands on its own lower values, which are its [bases], and each step of a waterfall on what the steps
 * before it have come to. In a chart that stacks by [percent] a series of a stack stands as its shares.
 */
internal fun levelsOf(
    runs: List<SeriesRun>,
    values: List<List<Double?>> = runs.map { it.values },
    bases: List<List<Double?>?> = runs.map { it.bases },
    percent: Boolean = false
): List<RunLevels> {
    val counted = if (percent) sharesOf(runs, values) else values
    val over = HashMap<Pair<ChartYAxis, String>, DoubleArray>()
    val under = HashMap<Pair<ChartYAxis, String>, DoubleArray>()
    return runs.mapIndexed { place, run ->
        val own = counted[place]
        val stack = run.series.pile
        val floor = bases[place]
        val alone = List(own.size) { true }
        when {
            run.tallies != null -> {
                counted(run, own, run.tallies)
            }

            floor != null -> {
                RunLevels(run, List(own.size) { floor.getOrNull(it) ?: 0.0 }, own, alone)
            }

            stack == null -> {
                RunLevels(run, List(own.size) { 0.0 }, own, alone)
            }

            else -> {
                val later = runs.indices.filter { it > place && runs[it].series.pile == stack }.map { counted[it] }
                val reached = Reached(
                    over = over.getOrPut(stack) { DoubleArray(own.size) },
                    under = under.getOrPut(stack) { DoubleArray(own.size) }
                )
                stacked(run, own, reached, later)
            }
        }
    }
}

/**
 * [items] in the order a stack shows them at the place [index], each known by the key of its series, [keyOf]: the
 * series of a stack together, where the first of them is given, from the one that stands highest down; a series by
 * itself where it is given. A tooltip and a screen reader read a stack so, as it is seen: what stands on top first,
 * what goes down from nought last.
 */
internal fun <T> Stand.inStackOrder(
    items: List<T>,
    index: Int,
    keyOf: (T) -> String
): List<T> {
    val byKey = levels.associateBy { it.run.series.key }
    val pileOf = { item: T -> byKey[keyOf(item)]?.run?.series?.pile }
    val piles = items.groupBy(pileOf)
    val told = HashSet<Pair<ChartYAxis, String>>()
    return items.flatMap { item ->
        val pile = pileOf(item)
        when {
            pile == null -> listOf(item)
            told.add(pile) -> piles.getValue(pile).sortedByDescending { byKey.getValue(keyOf(it)).middleAt(index) }
            else -> emptyList()
        }
    }
}

/** How high the middle of the series' mark at the place [index] stands: half-way from where it starts to its end. */
private fun RunLevels.middleAt(index: Int): Double {
    val start = from.getOrElse(index) { 0.0 }
    return (start + (to.getOrNull(index) ?: start)) / 2.0
}

/**
 * [values], with each value of a stack's series at a place as its share of what the values of the stack come to
 * there, under nought as well as over it, and nought where they come to nought; the values of the others as they are.
 */
private fun sharesOf(
    runs: List<SeriesRun>,
    values: List<List<Double?>>
): List<List<Double?>> {
    val stacked = runs.map { it.series.pile }
    val totals = HashMap<Pair<ChartYAxis, String>, DoubleArray>()
    stacked.forEachIndexed { place, pile ->
        if (pile != null) {
            val sums = totals.getOrPut(pile) { DoubleArray(values[place].size) }
            values[place].forEachIndexed { index, value -> sums[index] += abs(value ?: 0.0) }
        }
    }
    return values.mapIndexed { place, own ->
        val sums = stacked[place]?.let(totals::get)
        if (sums == null) own else own.mapIndexed { index, value -> value?.let { shareOf(it, sums[index]) } }
    }
}

/** [value] as a share of [whole]: nought of nothing. */
private fun shareOf(
    value: Double,
    whole: Double
): Double = if (whole > 0.0) value / whole else 0.0

/**
 * A waterfall, with the values [own]: a step starts where the count stands and takes it on by its value; a total
 * stands on nought and reaches what the count has come to, or its own value, from which the count then goes on.
 * What a total with no value of its own reaches is counted here from the steps as they are, so that it stays level
 * with them while they are on their way.
 */
private fun counted(
    run: SeriesRun,
    own: List<Double?>,
    tallies: List<Tally>
): RunLevels {
    val from = ArrayList<Double>(own.size)
    val to = ArrayList<Double?>(own.size)
    var count = 0.0
    own.forEachIndexed { index, value ->
        when (tallies[index]) {
            Tally.Step -> {
                from += count
                count += value ?: 0.0
                to += value?.let { count }
            }

            Tally.Reset -> {
                from += 0.0
                count = value ?: count
                to += value
            }

            Tally.Sum -> {
                from += 0.0
                to += count
            }
        }
    }
    return RunLevels(run, from, to, List(own.size) { true })
}

/** How far a stack has gone at each place: up from nought, and down from it. */
private class Reached(
    val over: DoubleArray,
    val under: DoubleArray
)

/**
 * One series of a stack, with the values [own], on what its stack has [reached] before it. The series of the stack
 * that come [later] say whether a value of this one is the stack's last on its side.
 */
private fun stacked(
    run: SeriesRun,
    own: List<Double?>,
    reached: Reached,
    later: List<List<Double?>>
): RunLevels {
    val from = ArrayList<Double>(own.size)
    val to = ArrayList<Double?>(own.size)
    own.forEachIndexed { index, value ->
        val side = if (value != null && value < 0.0) reached.under else reached.over
        from += side[index]
        if (value != null) side[index] += value
        to += value?.let { side[index] }
    }
    val outer = own.mapIndexed { index, value ->
        value == null || later.none { it.getOrNull(index).isOnTheSideOf(value) }
    }
    return RunLevels(run, from, to, outer)
}

/**
 * Whether this value takes a stack further on the side of nought that [other] is on. Nought itself takes a stack
 * nowhere.
 */
private fun Double?.isOnTheSideOf(other: Double): Boolean = this != null && this != 0.0 && (this < 0.0) == (other < 0.0)
