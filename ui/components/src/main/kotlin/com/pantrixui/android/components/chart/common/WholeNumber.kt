package com.pantrixui.android.components.chart.common

/**
 * [value] as a whole number, where it is one, of whatever kind of number: two, two and nought, two as a `Long`.
 * Null for a number with a fraction, for one too large to count with, and for what is no number at all.
 *
 * A place that is kept in a selection is read with this, and never asked whether it is an `Int`: a place given as
 * another kind of number is the same place.
 */
internal fun wholeOf(value: Any?): Int? {
    val number = value as? Number ?: return null
    return number.toInt().takeIf { it.toDouble() == number.toDouble() }
}
