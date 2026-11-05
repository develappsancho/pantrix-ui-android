package com.pantrixui.android.foundation.l10n

import kotlin.math.floor

/**
 * A quantity that is nought or more, rounded and cut into its digits before a language has its say: those of its
 * [whole], and those of its [fraction], which may be none.
 */
internal class WrittenDigits(
    val whole: String,
    val fraction: String
) {
    /** Whether every digit is a nought: a quantity that rounded to nothing, which is written with no sign. */
    val isNought: Boolean get() = whole.all { it == '0' } && fraction.all { it == '0' }
}

/**
 * The digits of [magnitude], which is nought or more, rounded to [fraction]`.last` digits after the mark, a half away
 * from nought, with the noughts that end them left out down to [fraction]`.first`.
 */
internal fun digitsOf(
    magnitude: Double,
    fraction: IntRange
): WrittenDigits {
    // A Double holds fifteen digits that can be trusted. A quantity that has them all before its mark has none after
    // it, and one of fewer is cut to the fifteen where its digits are written: there they come out as noughts, and
    // noughts at the end of a fraction are left out.
    val places = if (magnitude >= TRUSTED) 0 else fraction.last.coerceAtMost(POWERS.lastIndex)
    val all = wholeDigits(magnitude * POWERS[places]).padStart(places + 1, '0')
    val after = all.takeLast(places).trimEnd('0').padEnd(fraction.first, '0')
    return WrittenDigits(whole = all.dropLast(places), fraction = after)
}

/** The digits of [scaled] rounded to a whole number, a half away from nought. */
private fun wholeDigits(scaled: Double): String {
    // Of a quantity of more digits than can be trusted, the fifteen that can are written, and noughts for the rest:
    // a Double that large holds no others, and what it would give for them is not the quantity's.
    var head = scaled
    var noughts = 0
    while (head >= TRUSTED) {
        head /= TEN
        noughts++
    }
    return rounded(head).toLong().toString() + "0".repeat(noughts)
}

/**
 * [scaled] rounded to a whole number, a half away from nought.
 *
 * What is rounded is the quantity as it was written and not as a Double holds it: `1.005` is held as a little less,
 * and its hundredths come out as `100.49999999999999`. So what is still within a Double's own doubt of a half is taken
 * for the half it was written as, and `1.005` is `1.01` at two digits. The doubt grows with the quantity, and is
 * taken for no more than a hundredth: past that it is a digit of the quantity's own, and no slip of the Double's.
 */
private fun rounded(scaled: Double): Double {
    val seen = scaled + minOf(scaled * DOUBT, MOST_DOUBT)
    val below = floor(seen)
    return if (seen - below >= HALF) below + 1.0 else below
}

private const val TEN = 10.0
private const val HALF = 0.5

/** The first quantity with more digits than a Double can be trusted for. */
private const val TRUSTED = 1e15

/** How far a Double may be from the decimal it was written as, as a share of it: two steps of its last digit. */
private const val DOUBT = 4.440892098500626e-16

/** The most of it that is taken for a slip, of the digit that is being rounded to. */
private const val MOST_DOUBT = 0.01

/** Ten to each power a fraction can be asked in: every one of them a Double holds exactly. */
private val POWERS: List<Double> =
    listOf(1e0, 1e1, 1e2, 1e3, 1e4, 1e5, 1e6, 1e7, 1e8, 1e9, 1e10, 1e11, 1e12, 1e13, 1e14, 1e15)
