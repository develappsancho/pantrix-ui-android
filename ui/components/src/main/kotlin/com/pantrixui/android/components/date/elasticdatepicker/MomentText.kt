package com.pantrixui.android.components.date.elasticdatepicker

import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.PantrixTime
import com.pantrixui.android.foundation.l10n.PantrixStrings
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * [moment] as a day and a time on the clock [offsetAt] tells, in the words of [strings]: "Oct 17, 2026 14:15", and
 * "Oct 17, 2026 14:15:30" where it has seconds. Its fraction of a second is not written.
 */
internal fun momentText(
    moment: Instant,
    strings: PantrixStrings,
    offsetAt: (Instant) -> Duration,
    is24Hour: Boolean
): String {
    val offset = offsetAt(moment)
    val day = PantrixDate.of(moment, offset)
    val time = PantrixTime.of(moment, offset)
    val clock = strings.time(time.hour, time.minute, time.second.takeIf { it != 0 }, is24Hour)
    return "${strings.date(day.day, day.month, day.year)} $clock"
}

/**
 * The moment [text] writes, or null: as [momentText] writes one in the words of [strings], with or without its
 * seconds, by either clock, the month short or long and in any case; or as ISO 8601 writes one, with its offset from
 * UTC, or without one on the clock [offsetAt] tells, `2026-10-17T14:15` and `2026-10-17 14:15:30`.
 */
internal fun readMoment(
    text: String,
    strings: PantrixStrings,
    offsetAt: (Instant) -> Duration
): Instant? {
    val plain = text.trim().map { strings.digits.indexOf(it).takeIf { at -> at >= 0 }?.digitToChar() ?: it }
        .joinToString("")
    if (plain.isEmpty()) return null
    return iso(plain) ?: localIso(plain, offsetAt) ?: written(plain, strings, offsetAt)
}

private fun iso(text: String): Instant? = try {
    Instant.parse(text)
} catch (_: IllegalArgumentException) {
    null
}

private fun localIso(
    text: String,
    offsetAt: (Instant) -> Duration
): Instant? {
    val parts = LOCAL_ISO.matchEntire(text)?.groupValues ?: return null
    val (year, month, day) = parts.subList(1, DAY_GROUP + 1).map(String::toInt)
    return at(year, month, day, parts[HOUR_GROUP].toInt(), parts[MINUTE_GROUP].toInt(), parts[SECOND_GROUP], offsetAt)
}

/** [text] as [momentText] writes a moment: the language's day by its template, then a time. */
private fun written(
    text: String,
    strings: PantrixStrings,
    offsetAt: (Instant) -> Duration
): Instant? {
    // The whole text is matched: where a short name of a month is the start of its long name, the long one is tried.
    val months = (1..MONTHS).flatMap { listOf(strings.month(it) to it, strings.longMonth(it) to it) }
    val order = PLACEHOLDERS.filter { it in strings.dateTemplate }.sortedBy { strings.dateTemplate.indexOf(it) }
    val day = patternOf(strings.dateTemplate, months)
    val period = "(${Regex.escape(strings.am)}|${Regex.escape(strings.pm)})"
    val clock = "(?:$period\\s*)?(\\d{1,2}):(\\d{2})(?::(\\d{2}))?(?:\\s*$period)?"
    val parts = Regex("$day\\s+$clock", RegexOption.IGNORE_CASE).matchEntire(text)?.groupValues ?: return null
    val values = order.mapIndexed { index, placeholder -> placeholder to parts[index + 1] }.toMap()
    val month = months.firstOrNull { it.first.equals(values.getValue(MONTH), ignoreCase = true) }?.second
    val rest = parts.drop(order.size + 1)
    val hour = hourOf(rest, strings)
    return if (month == null || hour == null) {
        null
    } else {
        at(
            values.getValue(YEAR).toInt(),
            month,
            values.getValue(DAY).toInt(),
            hour,
            rest[CLOCK_MINUTE].toInt(),
            rest[CLOCK_SECOND],
            offsetAt
        )
    }
}

/**
 * The hour of a day a written time's [clock] says: its hour by twenty-four, or by twelve with the half of the day
 * before or after it, which takes 1 to 12 alone. Null for an hour by twelve outside them.
 */
private fun hourOf(
    clock: List<String>,
    strings: PantrixStrings
): Int? {
    val half = clock[0].ifEmpty { clock[CLOCK_PERIOD_AFTER] }.ifEmpty { null }
    val hour = clock[CLOCK_HOUR].toInt()
    return when {
        half == null -> hour
        hour !in 1..HALF_DAY -> null
        half.equals(strings.pm, ignoreCase = true) -> hour % HALF_DAY + HALF_DAY
        else -> hour % HALF_DAY
    }
}

/** [template] as a pattern: its words as they are, each of its places a group. Each piece is escaped on its own. */
private fun patternOf(
    template: String,
    months: List<Pair<String, Int>>
): String = buildString {
    var rest = template
    while (rest.isNotEmpty()) {
        val next = PLACEHOLDERS.mapNotNull { place -> rest.indexOf(place).takeIf { it >= 0 }?.let { it to place } }
            .minByOrNull { it.first }
        if (next == null) {
            append(Regex.escape(rest))
            rest = ""
        } else {
            if (next.first > 0) append(Regex.escape(rest.substring(0, next.first)))
            append(groupOf(next.second, months))
            rest = rest.substring(next.first + next.second.length)
        }
    }
}

private fun groupOf(
    placeholder: String,
    months: List<Pair<String, Int>>
): String = when (placeholder) {
    MONTH -> "(" + months.joinToString("|") { Regex.escape(it.first) } + ")"
    YEAR -> "(\\d{4})"
    else -> "(\\d{1,2})"
}

/** The moment a day and a time fall on, or null where they are not a day and a time. */
@Suppress("LongParameterList") // A day's three numbers, a time's three and the clock.
private fun at(
    year: Int,
    month: Int,
    day: Int,
    hour: Int,
    minute: Int,
    second: String,
    offsetAt: (Instant) -> Duration
): Instant? = try {
    PantrixDate(year, month, day).at(PantrixTime(hour, minute, second.ifEmpty { "0" }.toInt()), offsetAt)
} catch (_: IllegalArgumentException) {
    null
}

private val LOCAL_ISO = Regex("(\\d{4})-(\\d{2})-(\\d{2})[T ](\\d{1,2}):(\\d{2})(?::(\\d{2}))?")
private const val DAY = "{day}"
private const val MONTH = "{month}"
private const val YEAR = "{year}"
private val PLACEHOLDERS = listOf(DAY, MONTH, YEAR)
private const val MONTHS = 12
private const val HALF_DAY = 12
private const val DAY_GROUP = 3
private const val HOUR_GROUP = 4
private const val MINUTE_GROUP = 5
private const val SECOND_GROUP = 6
private const val CLOCK_HOUR = 1
private const val CLOCK_MINUTE = 2
private const val CLOCK_SECOND = 3
private const val CLOCK_PERIOD_AFTER = 4
