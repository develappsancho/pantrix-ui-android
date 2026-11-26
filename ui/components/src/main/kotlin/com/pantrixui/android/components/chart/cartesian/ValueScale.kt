package com.pantrixui.android.components.chart.cartesian

import androidx.compose.runtime.Immutable
import com.pantrixui.android.foundation.l10n.PantrixStrings
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.round

/**
 * An axis of values: where it starts, where it ends, and the round values that are marked along it.
 *
 * @property least The value at the foot of the axis.
 * @property most The value at its top.
 * @property step How far one mark is from the next: one, two or five of a power of ten, or 25 of one.
 * @property marks The values that are marked, from the lowest up.
 * @property room How much is kept free past each of its two ends, counted in its values: the axis is drawn that
 *   much longer than from its least to its most, so that what is large and stands at an end is drawn whole. None
 *   for an axis whose ends are the plot's edges.
 */
@Immutable
internal data class ValueScale(
    val least: Double,
    val most: Double,
    val step: Double,
    val marks: List<Double>,
    val room: Double = 0.0
) {
    /**
     * Where [value] stands along the axis as it is drawn: nought at the end of the room under its least, one at
     * the end of the room over its most.
     */
    fun share(value: Double): Float = ((value - least + room) / (most - least + room * 2.0)).toFloat()

    /** Whether the marks stand a step apart, as the lines that a second axis shares must. */
    val even: Boolean get() = marks.zipWithNext { one, next -> abs(next - one - step) <= step * EVEN }.all { it }

    /**
     * How many digits after the mark tell one marked value from the next: none for a step of one or more, one for a
     * tenth or a half, as many as bring the step to one; and up to two more where the step is written with them, as
     * a quarter is. A step that is no such number, a third, has no more: what it would need never ends.
     */
    val digits: Int
        get() {
            var least = 0
            var scaled = step
            while (scaled < 1.0 - SLACK && least < MOST_DIGITS) {
                scaled *= TEN
                least++
            }
            var count = least
            while (!scaled.isWhole() && count < least + MORE_DIGITS) {
                scaled *= TEN
                count++
            }
            return if (scaled.isWhole()) count else least
        }
}

/**
 * The axis for values from [extent]`.least` to [extent]`.most`, with room for [about] steps from mark to mark.
 *
 * The marks stand at round numbers, no nearer each other than [about] of them would be, and the axis starts and
 * ends at one of them, a step past the values where they do not end on one: a line that touched the very top of its
 * chart would look cut. An end the [axis] names is that end as it is named. The axis takes nought in where
 * [fromNought] says so. A chart with no values has an axis from nought to one, and a chart of one value an axis
 * around it. An axis that is given its values is marked at them.
 */
internal fun valueScale(
    extent: Extent?,
    axis: ChartAxis?,
    about: Int,
    fromNought: Boolean
): ValueScale {
    val (least, most) = endsOf(extent, axis, fromNought)
    axis?.values?.let { return markedAt(it, least, most, axis) }
    val step = roundStep((most - least) / about.coerceAtLeast(1))
    // An end that is not named goes out to the next round value, and one that is on a round value stays on it.
    // Nought is added so that an end at nought is nought, and not the nought under it that a rounding leaves.
    val foot = if (axis?.min != null) least else floor(least / step + SLACK) * step + 0.0
    val top = if (axis?.max != null) most else ceil(most / step - SLACK) * step + 0.0
    val first = ceil(foot / step - SLACK).toLong()
    val last = floor(top / step + SLACK).toLong()
    return ValueScale(foot, top, step, (first..last).map { it * step })
}

/**
 * The part [part] of this axis, from a share of the way along it as it is drawn to another: its two ends where the
 * part's are, and marks at round values between them, about [about] of them. The whole of it is this axis itself.
 */
internal fun ValueScale.windowed(
    part: ClosedFloatingPointRange<Float>,
    about: Int
): ValueScale {
    if (part.start <= 0f && part.endInclusive >= 1f) return this
    val low = least - room
    val across = most + room - low
    val from = low + across * part.start
    val to = low + across * part.endInclusive
    val step = roundStep((to - from) / about.coerceAtLeast(1))
    val first = ceil(from / step - SLACK).toLong()
    val last = floor(to / step + SLACK).toLong()
    return ValueScale(from, to, step, (first..last).map { it * step })
}

/**
 * The axis for a second run of values beside [first], whose lines it shares: its marks stand where the first's do,
 * as many of them, so that one grid serves both. Its ends go out to round values, and from mark to mark it is a
 * round step. Where the values of both take nought in and the first has a line at nought, the second's nought is
 * at that line: what stands on nought by the one axis stands as high as what stands on it by the other.
 *
 * An axis that names an end, or is given its values, is made by itself, about as many times marked as the first, or
 * as it says: its marks are its own, round, and the grid is the first's. So is one beside an axis whose marks do not
 * stand a step apart, or that has fewer than two: there are no even lines to share.
 */
internal fun valueScaleBeside(
    first: ValueScale,
    extent: Extent?,
    axis: ChartAxis?,
    fromNought: Boolean
): ValueScale {
    val steps = first.marks.size - 1
    val own = axis?.min != null || axis?.max != null || axis?.values != null
    if (steps < 1 || own || !first.even) {
        val about = axis?.ticks?.takeIf { it > 0 } ?: maxOf(steps, 1)
        return valueScale(extent, axis, about, fromNought)
    }
    val (least, most) = endsOf(extent, axis, fromNought)
    // Where the first's marks stand along its axis: the lowest of them, and how far each is from the next.
    val lines = Lines(
        start = (first.marks.first() - first.least) / (first.most - first.least),
        apart = first.step / (first.most - first.least),
        steps = steps
    )
    return lines.noughtWith(first, least, most)
        ?: lines.roundAbout(least, most)
        ?: lines.along(valueScale(extent, axis, steps, fromNought))
}

/**
 * The lines of an axis that a second axis shares: where the lowest stands along the axis, nought at its foot and
 * one at its top, how far each is from the next, and how many steps there are from the lowest to the highest.
 */
private class Lines(
    val start: Double,
    val apart: Double,
    val steps: Int
) {
    /** An axis as long as [own], which was made by itself, marked with the values that stand at the lines. */
    fun along(own: ValueScale): ValueScale = between(own.least, own.most)

    /** The axis from [least] to [most], marked with the values that stand at the lines. */
    fun between(
        least: Double,
        most: Double
    ): ValueScale {
        val across = most - least
        return ValueScale(least, most, across * apart, List(steps + 1) { least + (start + it * apart) * across })
    }

    /**
     * The axis that holds [least] and [most] with its nought at the line where [first] has its own, a round step
     * from line to line. Null where [first] has no line at nought, where the values do not take nought in, where
     * they lie on a side of nought the first has no line on, or where there is nothing but nought.
     */
    fun noughtWith(
        first: ValueScale,
        least: Double,
        most: Double
    ): ValueScale? {
        val at = first.marks.indexOfFirst { abs(it) <= first.step * SLACK }
        val over = steps - at
        val fits = at >= 0 && least <= 0.0 && most >= 0.0 && (least == 0.0 || at > 0) && (most == 0.0 || over > 0)
        val wanted = maxOf(if (at > 0) -least / at else 0.0, if (over > 0) most / over else 0.0)
        if (!fits || wanted <= 0.0) return null
        val step = roundStep(wanted)
        val foot = -(at + start / apart) * step + 0.0
        return ValueScale(foot, foot + step / apart, step, List(steps + 1) { (it - at) * step + 0.0 })
    }

    /**
     * The shortest axis that holds [least] and [most] and has round values at the lines, a round step apart. Null
     * where none is found: an axis of one step cannot have nought between its two marks and both of them round.
     */
    fun roundAbout(
        least: Double,
        most: Double
    ): ValueScale? {
        var step = roundStep((most - least) * apart)
        repeat(MOST_STEPS_TRIED) {
            // The lowest line has the highest round value that leaves the least of the values over the axis' foot.
            val lowest = floor(least / step + start / apart + SLACK)
            val foot = (lowest - start / apart) * step + 0.0
            val top = foot + step / apart
            if (top >= most - step * SLACK) return ValueScale(foot, top, step, List(steps + 1) { (lowest + it) * step })
            step = roundStep(step * A_STEP_ON)
        }
        return null
    }
}

/**
 * The axis marked at the [values] its caller gives, in the place of round steps: those of them that lie between its
 * ends. An end that is not named goes as far as the farthest of the values it shows, [least] and [most], and of the
 * marks. Its step, by which a marked value is written, is the least way from one mark to the next.
 */
private fun markedAt(
    values: List<Double>,
    least: Double,
    most: Double,
    axis: ChartAxis
): ValueScale {
    val sorted = values.distinct().sorted()
    val foot = axis.min ?: minOf(least, sorted.first())
    val top = axis.max ?: maxOf(most, sorted.last())
    val marks = sorted.filter { it >= foot && it <= top }
    val step = marks.zipWithNext { one, next -> next - one }.minOrNull() ?: (top - foot)
    return ValueScale(foot, top, step, marks)
}

/**
 * The least and the most an axis has to show, before they go out to round values: those of the values in [extent],
 * with nought taken in where [fromNought] says so, and an end the [axis] names in the place of the values' own.
 */
private fun endsOf(
    extent: Extent?,
    axis: ChartAxis?,
    fromNought: Boolean
): Pair<Double, Double> {
    var least = extent?.least ?: 0.0
    var most = extent?.most ?: 1.0
    if (fromNought) {
        least = minOf(least, 0.0)
        most = maxOf(most, 0.0)
    }
    least = axis?.min ?: least
    most = axis?.max ?: most
    if (least >= most) {
        // One value, or an end that was named on the far side of every value: room is made around what there is.
        val room = maxOf(abs(least) * AROUND_ONE, if (least == 0.0) 1.0 else 0.0)
        if (axis?.max == null) most = least + room
        if (axis?.min == null && axis?.max != null) least = most - room
        if (axis?.min == null && axis?.max == null && least != 0.0) least -= room
    }
    return least to most
}

/**
 * The smallest round number that is no less than [raw]: one, two or five of a power of ten, or two and a half of one
 * where that is a whole number (25, 250, and on), so that an axis goes to 750 and not to 1000 for 505 in three steps.
 * Never 2.5 or 0.25: those would write halves on an axis of whole values. No less, so that the marks are no nearer
 * each other than they were asked to be.
 */
private fun roundStep(raw: Double): Double {
    val power = TEN.pow(floor(log10(raw)))
    val over = raw / power
    return power * when {
        over <= 1.0 + SLACK -> 1.0
        over <= TWO + SLACK -> TWO
        over <= TWO_AND_A_HALF + SLACK && power >= TEN - SLACK -> TWO_AND_A_HALF
        over <= FIVE + SLACK -> FIVE
        else -> TEN
    }
}

/**
 * A marked value as it is written beside the axis where the axis has no format of its own: short from ten thousand
 * on, where every digit would take the chart's room, and in full under it, with the digits that tell it from the
 * next mark and no more. An axis of large values whose marks stand so near each other that the short form could not
 * tell them apart, from a million to a million and four hundred, is written in full as well.
 */
internal fun ValueScale.written(
    value: Double,
    strings: PantrixStrings
): String {
    val largest = maxOf(abs(least), abs(most))
    // Counted in the thousands the largest mark is written in, a step may need a digit or two after the mark.
    var unit = 1.0
    while (largest / unit >= THOUSAND && unit < LARGEST_UNIT) unit *= THOUSAND
    val short = copy(step = step / unit).digits
    return if (largest < SHORT_FROM || short > MOST_SHORT_DIGITS) {
        strings.decimal(value, fractionDigits = digits)
    } else {
        strings.compact(value, fractionDigits = short)
    }
}

private const val TEN = 10.0
private const val FIVE = 5.0
private const val TWO = 2.0
private const val TWO_AND_A_HALF = 2.5

/** What a quotient may miss a whole number by and still be that number: a Double's slip, far under a step. */
private const val SLACK = 1e-9
private const val MOST_DIGITS = 12

/** Whether this number is a whole one, to what a Double's sums leave. */
private fun Double.isWhole(): Boolean = abs(this - round(this)) <= SLACK * maxOf(1.0, abs(this))

/** How many more digits than bring a step to one it is written with at the most: a quarter's two. */
private const val MORE_DIGITS = 2

/** How far, as a share of a step, two marks may be from a step apart and still stand evenly. */
private const val EVEN = 1e-6

/** How many round steps are tried for a second axis, each the next after the one before: four powers of ten. */
private const val MOST_STEPS_TRIED = 12

/** Past a round step and short of the next: what `roundStep` takes on to the next. */
private const val A_STEP_ON = 1.5

/** The room made around a chart's only value, as a share of the value. */
private const val AROUND_ONE = 0.1

/** From here on a value beside an axis is written short. */
private const val SHORT_FROM = 10_000.0
private const val THOUSAND = 1000.0
private const val LARGEST_UNIT = 1e12

/** The most digits after its mark a value written short has: with more, it is no shorter than the value in full. */
private const val MOST_SHORT_DIGITS = 3
