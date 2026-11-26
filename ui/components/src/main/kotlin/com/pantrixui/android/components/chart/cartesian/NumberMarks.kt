package com.pantrixui.android.components.chart.cartesian

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

/**
 * The marks of a numeric axis of places from [from] to [to], each with what [write] writes at it, given the marks'
 * scale: at the multiples of the finest round step whose marks [fit], one, two or five of a power of ten; none where
 * no step's do. A stretch of no length has one mark, at its one number.
 */
internal fun numberMarks(
    from: Double,
    to: Double,
    write: (ValueScale, Double) -> String,
    fit: (List<AxisMark>) -> Boolean
): List<AxisMark> = if (to <= from) {
    listOf(AxisMark(from, write(ValueScale(from, from, ONE, listOf(from)), from)))
} else {
    roundSteps(to - from).mapNotNull { marksAt(it, from, to, write) }.firstOrNull(fit).orEmpty()
}

/** The round steps for a stretch [length] long, from the finest that marks it no more than [MOST_MARKS] times. */
private fun roundSteps(length: Double): Sequence<Double> =
    generateSequence(TEN.pow(floor(log10(length / MOST_MARKS)))) { it * TEN }
        .takeWhile { it <= length * TEN }
        .flatMap { power -> ROUND.asSequence().map { power * it } }

/**
 * The marks at the multiples of [step] from [from] to [to], each as [write] writes it; null for a step that marks the
 * stretch not at all or more than [MOST_MARKS] times.
 */
private fun marksAt(
    step: Double,
    from: Double,
    to: Double,
    write: (ValueScale, Double) -> String
): List<AxisMark>? {
    val first = ceil(from / step - SLACK).toLong()
    val last = floor(to / step + SLACK).toLong()
    // Nought and not less than nought: a mark is never written with a sign of its own.
    val values = (first..last).map { it * step + 0.0 }.takeIf { last >= first && last - first < MOST_MARKS }
    val scale = values?.let { ValueScale(from, to, step, it) }
    return scale?.let { values.map { AxisMark(it, write(scale, it)) } }
}

/** The round steps of a power of ten, from the finest. */
private val ROUND = listOf(ONE, TWO, FIVE)

/** The most marks an axis of places is tried with. */
private const val MOST_MARKS = 200

/** What a mark may be past an end of the stretch by and still be in it: the error of a float. */
private const val SLACK = 1e-9

private const val ONE = 1.0
private const val TWO = 2.0
private const val FIVE = 5.0
private const val TEN = 10.0
