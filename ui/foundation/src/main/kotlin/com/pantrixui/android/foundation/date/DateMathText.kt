package com.pantrixui.android.foundation.date

import kotlin.math.abs
import kotlin.time.Duration
import kotlin.time.Instant

/** [point] as date math: [PantrixTimePoint.toDateMath]. */
internal fun written(
    point: PantrixTimePoint,
    offsetAt: (Instant) -> Duration
): String = when (point) {
    PantrixTimePoint.Now -> NOW

    is PantrixTimePoint.Absolute -> isoOf(point.moment, offsetAt(point.moment))

    is PantrixTimePoint.Relative -> buildString {
        append(NOW)
        if (point.amount != 0) {
            append(if (point.amount < 0) '-' else '+')
            append(abs(point.amount.toLong()))
            append(point.unit.letter)
        }
        point.roundTo?.let { append('/').append(it.letter) }
    }
}

/**
 * [moment] as ISO 8601 writes it on a clock [offset] ahead of UTC: `2026-10-17T14:15:00+03:00`, and with the fraction
 * of a second where it has one, in groups of three digits, `14:15:00.250+03:00`, so that it is read back as it was.
 */
private fun isoOf(
    moment: Instant,
    offset: Duration
): String {
    val day = PantrixDate.of(moment, offset)
    val time = PantrixTime.of(moment, offset)
    val minutes = offset.inWholeMinutes
    val ahead = abs(minutes)
    val sign = if (minutes < 0) '-' else '+'
    return "${day}T${two(time.hour)}:${two(time.minute)}:${two(time.second)}${fractionOf(moment)}" +
        "$sign${two((ahead / MINUTES_IN_AN_HOUR).toInt())}:${two((ahead % MINUTES_IN_AN_HOUR).toInt())}"
}

/** The fraction of a second of [moment] after a point, in as few groups of three digits as hold it: none for none. */
private fun fractionOf(moment: Instant): String {
    val nanos = moment.nanosecondsOfSecond
    if (nanos == 0) return ""
    val digits = nanos.toString().padStart(NANO_DIGITS, '0')
    val groups = (digits.trimEnd('0').length + DIGITS_IN_A_GROUP - 1) / DIGITS_IN_A_GROUP
    return "." + digits.take(groups * DIGITS_IN_A_GROUP)
}

private fun two(number: Int): String = number.toString().padStart(2, '0')

/** The point date math writes as [text], or null: [PantrixTimePoint.parseDateMath]. */
internal fun parsed(text: String): PantrixTimePoint? {
    val math = DATE_MATH.matchEntire(text)
    return if (math == null) momentOf(text) else relativeOf(math.groupValues)
}

/** The point of a match of [DATE_MATH]: now, or a relative point where it moves or is rounded. */
private fun relativeOf(parts: List<String>): PantrixTimePoint? {
    val sign = parts[SIGN]
    val digits = parts[DIGITS]
    val unit = unitOf(parts[UNIT])
    val roundTo = unitOf(parts[ROUNDING])
    val count = if (digits.isEmpty()) 1 else digits.toIntOrNull()
    return when {
        unit == null && roundTo == null -> PantrixTimePoint.Now
        unit == null -> PantrixTimePoint.Relative(0, requireNotNull(roundTo), roundTo)
        count == null -> null
        else -> PantrixTimePoint.Relative(if (sign == "-") -count else count, unit, roundTo)
    }
}

private fun unitOf(letter: String): PantrixTimeUnit? = when (letter) {
    "" -> null
    "H" -> PantrixTimeUnit.Hours
    else -> PantrixTimeUnit.entries.first { it.letter == letter.single() }
}

/** The moment ISO 8601 writes as [text], with its offset from UTC, or null. */
private fun momentOf(text: String): PantrixTimePoint? = try {
    PantrixTimePoint.Absolute(Instant.parse(text))
} catch (_: IllegalArgumentException) {
    null
}

/**
 * Now, one operation and a rounding: the sign, the number, which may be left out, and the unit of the operation, and
 * the unit it is rounded to, with a 1 before it that says nothing.
 */
private val DATE_MATH = Regex("now(?:([+-])(\\d*)([yMwdhHms]))?(?:/1?([yMwdhHms]))?")

private const val NOW = "now"
private const val SIGN = 1
private const val DIGITS = 2
private const val UNIT = 3
private const val ROUNDING = 4
private const val NANO_DIGITS = 9
private const val DIGITS_IN_A_GROUP = 3
