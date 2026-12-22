package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.Rect
import com.pantrixui.android.components.chart.common.share
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.sqrt

/**
 * Whether the names of the places of [words], the widest of them [widest] wide, are turned: where more of them have
 * room turned than flat, across the box as the part of the places in view stands in it. Flat, a name and a gap are
 * as far apart as two that are written stand at the least; turned, a line and a gap across their slant. Looked at
 * closer, names that then have room flat are written flat, and the plot is a little taller. Names alone are: moments
 * and numbers are marked at round values that have room, and one place has all the room there is.
 */
internal fun Room.turnsPlaces(
    words: PlotWords,
    widest: Float?
): Boolean {
    val count = words.places.size
    if (widest == null || count < 2) return false
    val wide = size.width / words.window.share
    val way = wide / if (words.banded) count else count - 1
    return ceil(apart / way) < ceil((widest + metrics.labelGap) / way)
}

/**
 * How wide the widest name of the places of [words] is written, where they are names that are written; null
 * otherwise.
 */
internal fun Room.widestPlace(words: PlotWords): Float? = when {
    words.placeLabels && words.along == null && words.places.isNotEmpty() -> widestOf(words.places, measure).toFloat()
    else -> null
}

/**
 * How far turned names reach down from the plot's foot, the gap under the plot not counted: as far as the widest of
 * them, [widest] wide, does, and no further than the longest a turned name is written.
 */
internal fun Room.turnedTall(widest: Float): Float = (minOf(widest, longestTurned) + line) / SQRT_TWO

/**
 * How far the names of the places reach down from the plot's foot, the gap under the plot not counted: a line, or
 * the tallest of them where a name has a second line under it; or, [turned], as far as the widest of them, [widest]
 * wide, does, each on one line.
 */
internal fun Room.placesTall(
    turned: Boolean,
    widest: Float?,
    words: PlotWords
): Float {
    val stacked = widest != null && words.places.any { (styledName(it)?.lines?.size ?: 1) > 1 }
    return when {
        // Turned, a name of two lines is written on one, and is as long as that.
        turned && widest != null -> {
            val longest = if (stacked) widestOf(words.places.map(::nameOnOneLine), measure).toFloat() else widest
            turnedTall(longest)
        }

        stacked -> {
            maxOf(line, words.places.maxOf { measure(it).height }.toFloat())
        }

        else -> {
            line
        }
    }
}

/** The longest a turned name is written: one that would reach down further than a third of the box is cut short. */
private val Room.longestTurned: Float get() = (size.height / TURNED_SHARE * SQRT_TWO - line).coerceAtLeast(line)

/**
 * The places that are written under the plot. Each has its middle under where it stands, moved in where it would
 * stand out of the box; or, [turned], it is turned back an eighth to end under where it stands, or from the right on
 * to begin there. Where the widest of them, with room after it, is wider than the way from one place to the next,
 * every second is written, or every third, and so on from the first: the same ones for every width between two such
 * steps. Turned, they need the way only to stand a line apart.
 *
 * The first place and the last are written where they are in view, and one of those between that would stand on
 * either of them is left out.
 */
internal fun Room.placeLabels(
    places: List<String>,
    xs: List<Float>,
    plot: Rect,
    turned: Boolean = false
): List<PlacedWords> {
    if (places.isEmpty()) return emptyList()
    // From one place to the next: a step of the points, or a band's width.
    val way = if (xs.size > 1) abs(xs[1] - xs[0]) else plot.width
    val needed = if (turned) apart else widestOf(places, measure) + metrics.labelGap
    val every = if (way <= 0f) places.size else ceil(needed / way).toInt().coerceIn(1, places.size)
    // Of every so many, those that are in view: the same ones are written wherever the view is moved to. The
    // places go on one way along the plot, and the first and the last in view are found by halving.
    val along: (Int) -> Float = { index -> if (rtl) -xs[index] else xs[index] }
    val from = if (rtl) -(plot.right + HALF) else plot.left - HALF
    val to = if (rtl) -(plot.left - HALF) else plot.right + HALF
    val first = firstIn(xs.size) { along(it) >= from }
    val last = firstIn(xs.size) { along(it) > to } - 1
    val start = (first + every - 1) / every * every
    val ends = setOf(0, places.lastIndex).filter { it in first..last }
    val chosen = ((start..last step every) + ends).distinct().mapNotNull { index ->
        placedAt(places[index], xs[index], plot, turned, end = index in ends)?.let { index to it }
    }
    return keptApart(chosen, ends.toSet(), turned)
}

/** How far apart along the plot two turned names stand at the least: a line and a gap, across their slant. */
private val Room.apart: Float get() = (line + metrics.labelGap) * SQRT_TWO

/**
 * The name [text] of a place that stands at [x], written under [plot]: flat with its middle under the place, moved
 * in where it would stand out of the box; or [turned], cut short where it is too long, with its end under the place,
 * or its start from the right. A turned name that would reach out of the box at the side it reaches down to is cut
 * short to stay in it where it is of an [end], the first place or the last, and moved in where not one letter of it
 * has room; any other is not written: null then.
 */
private fun Room.placedAt(
    text: String,
    x: Float,
    plot: Rect,
    turned: Boolean,
    end: Boolean
): PlacedWords? = if (turned) {
    turnedAt(text, x, plot, end)
} else {
    val width = wide(text)
    PlacedWords(text, (x - width / 2f).coerceIn(0f, farthest(width)), plot.bottom + metrics.labelGap)
}

/** The name [given] of a place that stands at [x], turned under [plot], on one line: see [placedAt]. */
private fun Room.turnedAt(
    given: String,
    x: Float,
    plot: Rect,
    end: Boolean
): PlacedWords? {
    val text = nameOnOneLine(given)
    // How far the words reach past where they are turned about, at their end, or from the right their start.
    val past = line / 2f / SQRT_TWO
    val width = size.width.toFloat()
    val inside = if (rtl) x.coerceAtLeast(past) else x.coerceAtMost(width - past)
    // The longest the words may be and stay in the box, reaching down to the side from where they are turned about.
    val room = (if (rtl) width - inside else inside) * SQRT_TWO - line / 2f
    val longest = minOf(longestTurned, room)
    // Measured once where they are written whole, as most are.
    val whole = wide(text).toFloat()
    val fitting = { most: Float -> shortenedName(text, most) { wide(it).toFloat() } }
    // Another place's name that the box alone would cut short is left out: an end's is cut short.
    val placed = when {
        whole <= longest -> text to inside
        !end && whole <= longestTurned -> null
        else -> fitting(longest)?.let { it to inside }
    } ?: moved(fitting(longestTurned).takeIf { end }, width)
    val turn = if (rtl) EIGHTH else -EIGHTH
    return placed?.let { (words, at) -> PlacedWords(words, at, plot.bottom + metrics.labelGap + past, turn) }
}

/**
 * The name [words] of an end that has not one letter's room at the side it reaches down to, with where it is turned
 * about once it is moved in as far as it reaches there: null for no name.
 */
private fun Room.moved(
    words: String?,
    width: Float
): Pair<String, Float>? = words?.let {
    val reach = (wide(it) + line / 2f) / SQRT_TWO
    it to if (rtl) width - reach else reach
}

/**
 * Of [placed], each a place and its name, those that stand on none before them, from the left, in the places' order:
 * and the [ends], the first place and the last, always, for which one before them that they would stand on gives
 * way. Two that only touch, to half a pixel, stand on neither.
 */
private fun Room.keptApart(
    placed: List<Pair<Int, PlacedWords>>,
    ends: Set<Int>,
    turned: Boolean
): List<PlacedWords> {
    fun clash(
        one: PlacedWords,
        next: PlacedWords
    ): Boolean = when {
        turned -> next.x - one.x < apart - HALF
        else -> one.x + wide(one.text) + metrics.labelGap > next.x + HALF
    }
    val kept = ArrayList<Pair<Int, PlacedWords>>()
    placed.sortedBy { it.second.x }.forEach { next ->
        if (next.first in ends) {
            while (kept.isNotEmpty() && kept.last().first !in ends && clash(kept.last().second, next.second)) {
                kept.removeAt(kept.lastIndex)
            }
        }
        if (kept.isEmpty() || !clash(kept.last().second, next.second)) kept += next
    }
    return kept.sortedBy { it.first }.map { it.second }
}

/** How far a name is turned: an eighth of a turn, in degrees. */
private const val EIGHTH = 45f

/** How much of the box's height turned names reach down at the most: a third. */
private const val TURNED_SHARE = 3f

private val SQRT_TWO = sqrt(2f)
private const val HALF = 0.5f
