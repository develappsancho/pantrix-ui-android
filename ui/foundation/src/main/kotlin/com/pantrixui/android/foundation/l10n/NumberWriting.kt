package com.pantrixui.android.foundation.l10n

import kotlin.math.abs

/*
 * How a quantity is written: its rounding and its digits, worked out here and the same on every Android version. The
 * system's own number formats do not agree between versions: on how a half is rounded, on which short forms a
 * language has, on what an old Android without the language's data falls back to.
 */

/** [value] with between [fraction]`.first` and [fraction]`.last` digits after the mark, in this language's marks. */
internal fun PantrixStrings.writeDecimal(
    value: Double,
    fraction: IntRange,
    grouped: Boolean
): String {
    requireDigits(fraction)
    if (!value.isFinite()) return notFinite(value)
    val digits = digitsOf(abs(value), fraction)
    return signed(value, digits, written(digits, grouped))
}

/**
 * [value] counted in the thousands it is nearest under a thousand of, with between [places]`.first` and
 * [places]`.last` digits after the mark.
 */
internal fun PantrixStrings.writeCompact(
    value: Double,
    places: IntRange
): String {
    requireDigits(places)
    if (!value.isFinite()) return notFinite(value)
    val magnitude = abs(value)
    val templates = listOf(thousandsTemplate, millionsTemplate, billionsTemplate, trillionsTemplate)
    // The first kind of which the quantity, rounded, is under a thousand: 999,950 is a million, and not a thousand
    // thousands. The last kind takes whatever is left.
    var kind = 0
    while (kind < templates.size && digitsOf(magnitude / THOUSANDS[kind], places).whole.length > UNDER_A_THOUSAND) {
        kind++
    }
    val digits = digitsOf(magnitude / THOUSANDS[kind], places)
    val number = written(digits, grouped = true)
    val short = if (kind == 0) number else templates[kind - 1].replace(NUMBER_PLACEHOLDER, number)
    return signed(value, digits, short)
}

/**
 * [share] of a whole as a share of a hundred, with between [places]`.first` and [places]`.last` digits after the
 * mark.
 */
internal fun PantrixStrings.writePercent(
    share: Double,
    places: IntRange
): String {
    requireDigits(places)
    if (!share.isFinite()) return notFinite(share)
    val digits = digitsOf(abs(share) * HUNDRED, places)
    return signed(share, digits, percentTemplate.replace(NUMBER_PLACEHOLDER, written(digits, grouped = true)))
}

private fun requireDigits(fraction: IntRange) {
    require(fraction.first >= 0 && fraction.first <= fraction.last) {
        "A fraction has no fewer digits than none, and no more at the least than at the most: " +
            "${fraction.first} to ${fraction.last}"
    }
}

/** What is written for what is no number, or has no end: neither has digits to write. */
private fun PantrixStrings.notFinite(value: Double): String = when {
    value.isNaN() -> "NaN"
    value < 0 -> minusSign + INFINITY
    else -> INFINITY
}

/** [text] with this language's minus before it for a [value] under nought that did not round to nought. */
private fun PantrixStrings.signed(
    value: Double,
    digits: WrittenDigits,
    text: String
): String = if (value < 0 && !digits.isNought) minusSign + text else text

/** [digits] in this language's own, with its mark before the fraction and, where [grouped], between each three. */
private fun PantrixStrings.written(
    digits: WrittenDigits,
    grouped: Boolean
): String {
    val whole = if (grouped && groupSeparator.isNotEmpty()) grouped(digits.whole) else digits.whole
    val number = if (digits.fraction.isEmpty()) whole else whole + decimalSeparator + digits.fraction
    if (this.digits == WESTERN_DIGITS) return number
    return number.map { sign -> sign.digitToIntOrNull()?.let(this.digits::get) ?: sign }.joinToString("")
}

/** [whole] with this language's mark between each three of its digits, counted from the last. */
private fun PantrixStrings.grouped(whole: String): String {
    val first = whole.length % GROUP
    val groups = listOfNotNull(whole.take(first).ifEmpty { null }) + whole.drop(first).chunked(GROUP)
    return groups.joinToString(groupSeparator)
}

private const val INFINITY = "\u221E"
private const val HUNDRED = 100.0
private const val GROUP = 3

/** How many digits the whole of a quantity under a thousand has at the most. */
private const val UNDER_A_THOUSAND = 3

/** A thousand to each power a short form has a word for, from no word at all. */
private val THOUSANDS: List<Double> = listOf(1e0, 1e3, 1e6, 1e9, 1e12)
