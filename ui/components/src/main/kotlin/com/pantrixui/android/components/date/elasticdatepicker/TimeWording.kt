package com.pantrixui.android.components.date.elasticdatepicker

import androidx.compose.runtime.Immutable
import com.pantrixui.android.foundation.date.PantrixTimePoint
import com.pantrixui.android.foundation.date.PantrixTimePoint.Absolute
import com.pantrixui.android.foundation.date.PantrixTimePoint.Now
import com.pantrixui.android.foundation.date.PantrixTimePoint.Relative
import com.pantrixui.android.foundation.date.PantrixTimeRange
import com.pantrixui.android.foundation.date.PantrixTimeUnit
import com.pantrixui.android.foundation.l10n.PantrixStrings
import kotlin.math.abs
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * A range of time put into words, in the order Elastic UI's `PrettyDuration` takes:
 *
 * 1. A range that is one of [named], both ends, is called by its name: "Today".
 * 2. A range that ends now or starts now is "Last 15 minutes" or "Next 2 hours", with ", rounded to the minute" where
 *    its other end is rounded.
 * 3. Any other is its two ends, each in its own words: a moment as a day and a time on the reader's clock, now as
 *    "now", and an amount of time from now by how far it is, "~ 15 minutes ago".
 *
 * A relative end is put in the unit that reads best where [roundRelativeUnits], "~ 2 hours ago" for 90 minutes, as
 * Elastic UI does; otherwise it keeps its own unit, and says it exactly where it is not rounded: "90 minutes ago".
 */
@Immutable
internal class TimeWording(
    private val strings: PantrixStrings,
    private val now: Instant,
    private val offsetAt: (Instant) -> Duration,
    private val firstDayOfWeek: Int,
    private val roundRelativeUnits: Boolean,
    private val is24Hour: Boolean
) {
    private val words = strings.timeWords

    fun range(
        range: PantrixTimeRange,
        named: List<PantrixQuickRange>
    ): String = name(range, named) ?: words.range(end(range.start, asEnd = false), end(range.end, asEnd = true))

    /**
     * The name of [range], where it has one: its name among [named], or the last or the next amount of a unit. Null
     * for any other range, which is said by its two ends.
     */
    fun name(
        range: PantrixTimeRange,
        named: List<PantrixQuickRange>
    ): String? {
        named.firstOrNull { it.range == range }?.let { return it.label }
        val start = range.start
        val end = range.end
        return when {
            end == Now && start is Relative && start.amount < 0 -> {
                rounded(words.last(abs(start.amount), start.unit), start.roundTo)
            }

            start == Now && end is Relative && end.amount > 0 -> {
                rounded(words.next(end.amount, end.unit), end.roundTo)
            }

            else -> {
                null
            }
        }
    }

    /** One end in words, [asEnd] where it ends the range: a moment, now, or a distance from now. */
    fun end(
        point: PantrixTimePoint,
        asEnd: Boolean
    ): String = when (point) {
        Now -> words.now
        is Absolute -> moment(point.moment)
        is Relative -> relative(point, asEnd)
    }

    /** A moment as a day and a time on the reader's clock, with its seconds where it has any: "Oct 17, 2026 14:15". */
    fun moment(moment: Instant): String = momentText(moment, strings, offsetAt, is24Hour)

    private fun relative(
        point: Relative,
        asEnd: Boolean
    ): String {
        val seconds = (point.resolve(now, asEnd, firstDayOfWeek, offsetAt) - now).inWholeSeconds
        val exact = point.roundTo == null
        // No distance is now, rounded or not: "~ 0 seconds ago" says nothing more.
        return when {
            seconds == 0L -> words.now
            !roundRelativeUnits && exact -> distance(abs(point.amount), point.unit, seconds, approximate = false)
            !roundRelativeUnits -> distance(inUnit(abs(seconds), point.unit), point.unit, seconds, approximate = true)
            else -> humanized(abs(seconds)).let { (count, unit) -> distance(count, unit, seconds, approximate = true) }
        }
    }

    private fun rounded(
        phrase: String,
        roundTo: PantrixTimeUnit?
    ): String = roundTo?.let { words.roundedTo(phrase, it) } ?: phrase

    private fun distance(
        count: Int,
        unit: PantrixTimeUnit,
        seconds: Long,
        approximate: Boolean
    ): String = if (seconds <= 0) words.ago(count, unit, approximate) else words.fromNow(count, unit, approximate)
}

/**
 * The largest unit [seconds] reads well in, by moment.js's bounds, which Kibana's words of a distance use: under 45
 * seconds in seconds, under 45 minutes in minutes, under 22 hours in hours, under 26 days in days, under 11 months in
 * months, and years after. Each count is rounded to the nearest, and is one at the least.
 */
internal fun humanized(seconds: Long): Pair<Int, PantrixTimeUnit> {
    val bounds = listOf(
        PantrixTimeUnit.Minutes to SECONDS_BOUND,
        PantrixTimeUnit.Hours to MINUTES_BOUND,
        PantrixTimeUnit.Days to HOURS_BOUND,
        PantrixTimeUnit.Months to DAYS_BOUND,
        PantrixTimeUnit.Years to MONTHS_BOUND
    )
    var unit = PantrixTimeUnit.Seconds
    for ((larger, bound) in bounds) {
        if (inUnit(seconds, unit) < bound) break
        unit = larger
    }
    return inUnit(seconds, unit).coerceAtLeast(if (unit == PantrixTimeUnit.Seconds) 0 else 1) to unit
}

/** [seconds] counted in [unit], to the nearest: a month taken as 30 days and a year as 365. */
internal fun inUnit(
    seconds: Long,
    unit: PantrixTimeUnit
): Int {
    val length = lengthOf(unit)
    return ((seconds + length / 2) / length).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
}

private fun lengthOf(unit: PantrixTimeUnit): Long = when (unit) {
    PantrixTimeUnit.Seconds -> 1L
    PantrixTimeUnit.Minutes -> SECONDS_IN_A_MINUTE
    PantrixTimeUnit.Hours -> SECONDS_IN_A_MINUTE * MINUTES_IN_AN_HOUR
    PantrixTimeUnit.Days -> SECONDS_IN_A_DAY
    PantrixTimeUnit.Weeks -> SECONDS_IN_A_DAY * DAYS_IN_A_WEEK
    PantrixTimeUnit.Months -> SECONDS_IN_A_DAY * DAYS_IN_A_MONTH
    PantrixTimeUnit.Years -> SECONDS_IN_A_DAY * DAYS_IN_A_YEAR
}

/** What is typed into the box of an amount: the first digits of [text], in any script's, in this language's own. */
internal fun PantrixStrings.amountTyped(text: String): String =
    text.mapNotNull { it.digitToIntOrNull() }.take(AMOUNT_DIGITS).joinToString("", transform = ::number)

/** How many digits an amount of a unit takes. */
private const val AMOUNT_DIGITS = 4
private const val SECONDS_BOUND = 45
private const val MINUTES_BOUND = 45
private const val HOURS_BOUND = 22
private const val DAYS_BOUND = 26
private const val MONTHS_BOUND = 11
private const val SECONDS_IN_A_MINUTE = 60L
private const val MINUTES_IN_AN_HOUR = 60L
private const val SECONDS_IN_A_DAY = 86_400L
private const val DAYS_IN_A_WEEK = 7L
private const val DAYS_IN_A_MONTH = 30L
private const val DAYS_IN_A_YEAR = 365L
