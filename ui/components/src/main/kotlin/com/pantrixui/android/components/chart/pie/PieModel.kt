package com.pantrixui.android.components.chart.pie

import androidx.compose.runtime.Immutable
import com.pantrixui.android.components.chart.common.WHOLE_TURN

/**
 * A slice as it lies in its pie.
 *
 * @property index Which of the pie's slices it is, counted from nought, those with no part of the pie among them.
 * @property start Where it begins, in degrees clockwise from twelve o'clock.
 * @property sweep How many degrees it goes on from there.
 */
@Immutable
internal data class PieArc(
    val index: Int,
    val start: Float,
    val sweep: Float
) {
    /** The turn of the slice's middle. */
    val middle: Float get() = start + sweep / 2f
}

/**
 * How much of a turn a pie's slices take, and where they begin.
 *
 * @property start Where the first slice begins, in degrees clockwise from twelve o'clock.
 * @property sweep How many degrees the slices take together: a whole turn, or half of one for a half pie.
 */
@Immutable
internal data class PieTurn(
    val start: Float = 0f,
    val sweep: Float = WHOLE_TURN
)

/**
 * A pie's slices as they are told apart: by their keys, which no two of them share.
 *
 * @property slices The slices, in the order they lie in the pie: the one that gathers the smallest last, where there
 *   is one.
 * @property members The slices the last one gathers, in the order they were given: none where no slice gathers any.
 */
@Immutable
internal class PieModel(
    val slices: List<PieSlice>,
    val members: List<PieSlice> = emptyList()
) {
    /** The slices' keys, in their order: what a pie's places are, to what keeps its values on their way. */
    val keys: List<String> = slices.map { it.key }

    private val indexes: Map<String, Int> = keys.withIndex().associate { (index, key) -> key to index }

    init {
        val twice = keys.groupingBy { it }.eachCount().filterValues { it > 1 }.keys
        require(twice.isEmpty()) { "The slices of a pie are told apart by their keys, and two have the same: $twice" }
    }

    /** Where the slice with the key [key] is among the slices, counted from nought, or -1 where there is none. */
    fun indexOf(key: Any?): Int = indexes[key] ?: -1

    /** Whether the slice at [index] is the one that gathers the smallest. */
    fun gathers(index: Int): Boolean = members.isNotEmpty() && index == slices.lastIndex

    /**
     * How much each slice counts for in the pie: its value, and nought where it has none to count or its key is
     * in [hidden].
     */
    fun amounts(hidden: Set<String>): List<Double> = slices.map { if (it.key in hidden) 0.0 else it.amount }
}

/**
 * The slices of a pie as they lie in it, from those [given]: in the order [sort] says, and where [others] says so,
 * those that are each less of the whole than its share gathered into one slice after the rest, called [othersName]
 * where [others] names it nothing. A lone small slice is no crowd and keeps its place; a slice with no value is
 * gathered into nothing, and keeps its place in the legend.
 */
internal fun pieModelOf(
    given: List<PieSlice>,
    sort: PieSort,
    others: PieOthers?,
    othersName: String
): PieModel {
    require(others == null || given.none { it.key == OTHERS }) {
        "A pie that gathers its smallest slices keeps the key \"$OTHERS\" for them: a slice of its own has it"
    }
    val whole = given.sumOf { it.amount }
    // Compared as the share is given, so that a slice of just that share is not gathered for a float's last digit.
    val small = others?.let { gathering ->
        given.filter { it.amount > 0.0 && (it.amount / whole).toFloat() < gathering.share }
    }
    val gathered = small?.takeIf { it.size > 1 }.orEmpty()
    val kept = given.filterNot { it in gathered }
    val sorted = when (sort) {
        PieSort.Given -> kept
        PieSort.Descending -> kept.sortedByDescending { it.amount }
        PieSort.Ascending -> kept.sortedBy { it.amount }
    }
    val rest = if (others == null || gathered.isEmpty()) {
        emptyList()
    } else {
        listOf(PieSlice(OTHERS, others.name ?: othersName, gathered.sumOf { it.amount }, others.color))
    }
    return PieModel(sorted + rest, gathered)
}

/**
 * What a slice counts for: its value where that is a number over nought, and nought otherwise. A share of a whole
 * is no less than nothing.
 */
internal val PieSlice.amount: Double
    get() = value?.toDouble()?.takeIf { it.isFinite() && it > 0.0 } ?: 0.0

/**
 * The slices that have a part of a pie whose slices count for [amounts]: each as much of the [turn] as it is of
 * their sum, one after the other from where the turn starts. None where the amounts come to nothing.
 */
internal fun arcsOf(
    amounts: List<Double>,
    turn: PieTurn = PieTurn()
): List<PieArc> {
    val whole = amounts.sumOf { it.coerceAtLeast(0.0) }
    var before = 0.0
    return amounts.mapIndexedNotNull { index, amount ->
        val start = turn.start + (before / whole * turn.sweep).toFloat()
        val arc = PieArc(index, start, (amount / whole * turn.sweep).toFloat())
        before += amount.coerceAtLeast(0.0)
        arc.takeIf { whole > 0.0 && amount > 0.0 }
    }
}

/** The key of the slice that gathers a pie's smallest. */
internal const val OTHERS = "others"
