package com.pantrixui.android.components.chart.time

import com.pantrixui.android.components.chart.cartesian.ChartTimeUnit
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * The clock a chart's moments are read by: how far it is ahead of UTC at a moment. Moments are kept as
 * milliseconds from the start of 1970, and what the clock shows as seconds from then on a clock that is never put
 * forward or back.
 */
internal class ChartClock(private val offset: (Instant) -> Duration) {
    /** How far the clock is ahead of UTC at [moment], in seconds. */
    private fun ahead(moment: Long): Long = offset(Instant.fromEpochMilliseconds(moment)).inWholeSeconds

    /** What the clock shows at [moment]. */
    fun shows(moment: Long): Long = moment.floorDiv(MILLISECONDS) + ahead(moment)

    /** The day and the time of day the clock shows at [moment]. */
    fun civil(moment: Long): CivilTime = civilOf(shows(moment))

    /**
     * The moment at which the clock shows [shown]. Where it shows it twice, as it does in the hour it is put back,
     * or never, in the hour it is put forward, it is a moment the clock is right about on one side of the change.
     */
    fun moment(shown: Long): Long {
        // What the clock is ahead by is asked for a moment, and the moment is what is looked for: twice settles it.
        val near = shown - ahead(shown * MILLISECONDS)
        return (shown - ahead(near * MILLISECONDS)) * MILLISECONDS
    }
}

/**
 * How far apart the marks of an axis of time are: so many of a unit.
 *
 * @property unit What the marks count in.
 * @property count How many of it lie between a mark and the next.
 */
internal data class TimeStep(
    val unit: ChartTimeUnit,
    val count: Int
) {
    /** About how long the step is, in seconds: what a step is too fine or too coarse by. */
    val seconds: Long get() = count * unit.seconds
}

/** About how long one of this unit is, in seconds: a month of thirty days, a year of three hundred and sixty-five. */
@Suppress("MagicNumber") // The days of a month and of a year, taken round: only what steps are compared by.
internal val ChartTimeUnit.seconds: Long
    get() = when (this) {
        ChartTimeUnit.Second -> 1L
        ChartTimeUnit.Minute -> SECONDS_IN_A_MINUTE.toLong()
        ChartTimeUnit.Hour -> SECONDS_IN_AN_HOUR.toLong()
        ChartTimeUnit.Day -> SECONDS_IN_A_DAY
        ChartTimeUnit.Month -> 30 * SECONDS_IN_A_DAY
        ChartTimeUnit.Year -> 365 * SECONDS_IN_A_DAY
    }

/**
 * The steps an axis of time is marked by, from the finest to the coarsest: every one divides the unit above it
 * evenly, so that marks stand at the hours of a day and at the months of a year, and a week starts on a Monday.
 */
@Suppress("MagicNumber") // The steps themselves: five seconds, a quarter of an hour, a week, a quarter of a year.
internal val TIME_STEPS: List<TimeStep> = listOf(
    ChartTimeUnit.Second to listOf(1, 5, 15, 30),
    ChartTimeUnit.Minute to listOf(1, 5, 15, 30),
    ChartTimeUnit.Hour to listOf(1, 3, 6, 12),
    ChartTimeUnit.Day to listOf(1, 2, 7, 14),
    ChartTimeUnit.Month to listOf(1, 3, 6),
    ChartTimeUnit.Year to listOf(1, 2, 5, 10, 20, 50, 100, 200, 500, 1000)
).flatMap { (unit, counts) -> counts.map { TimeStep(unit, it) } }

/**
 * The marks of [step] from the moment [from] to the moment [to], both taken in: the moments at which the clock
 * shows a round time of that step. None where there would be more than [most]: a step that fine is not tried.
 */
internal fun ChartClock.marks(
    from: Long,
    to: Long,
    step: TimeStep,
    most: Int = MOST_MARKS
): List<Long> {
    if (to < from || (to - from) / MILLISECONDS / step.seconds > most) return emptyList()
    val marks = ArrayList<Long>()
    var shown = step.atOrBefore(shows(from))
    // One turn more than the marks that are let be, and one for the round time before the first: whatever the
    // clock says of a moment, the loop ends.
    var turns = most + 2
    while (turns-- > 0 && moment(shown) <= to) {
        if (moment(shown) >= from) marks += moment(shown)
        shown = step.after(shown)
    }
    return if (marks.size > most) emptyList() else marks
}

/** The round time of this step that the clock shows at [shown] or last showed before it. */
private fun TimeStep.atOrBefore(shown: Long): Long {
    val day = shown.floorDiv(SECONDS_IN_A_DAY)
    val civil = civilOf(shown)
    return when (unit) {
        ChartTimeUnit.Second, ChartTimeUnit.Minute, ChartTimeUnit.Hour -> {
            // Every step shorter than a day divides a day evenly, and 1970 began at a midnight: counted from
            // there, every third hour is midnight, three, six.
            shown.floorDiv(seconds) * seconds
        }

        ChartTimeUnit.Day -> {
            (day - (day + DAYS_SINCE_A_MONDAY).mod(count)) * SECONDS_IN_A_DAY
        }

        ChartTimeUnit.Month -> {
            val months = civil.year * MONTHS_IN_A_YEAR + (civil.month - 1)
            CivilTime(0, (months - months.mod(count) + 1).toInt(), 1).seconds()
        }

        ChartTimeUnit.Year -> {
            CivilTime(civil.year - civil.year.mod(count), 1, 1).seconds()
        }
    }
}

/** The round time of this step after the one the clock shows at [shown]. */
private fun TimeStep.after(shown: Long): Long {
    val civil = civilOf(shown)
    return when (unit) {
        ChartTimeUnit.Second, ChartTimeUnit.Minute, ChartTimeUnit.Hour, ChartTimeUnit.Day -> shown + seconds
        ChartTimeUnit.Month -> CivilTime(civil.year, civil.month + count, 1).seconds()
        ChartTimeUnit.Year -> CivilTime(civil.year + count, 1, 1).seconds()
    }
}

/**
 * The weekends between [from] and [to], in milliseconds from the start of 1970, by this clock: each from the
 * midnight a Saturday starts at to the one the Monday after it starts at, cut to the two. A Sunday that [from] lies
 * in is the rest of its weekend.
 */
internal fun ChartClock.weekends(
    from: Long,
    to: Long
): List<Pair<Long, Long>> {
    val first = shows(from).floorDiv(SECONDS_IN_A_DAY)
    val last = shows(to).floorDiv(SECONDS_IN_A_DAY)
    return (first..last).mapNotNull { day ->
        val weekday = (day + DAYS_SINCE_A_MONDAY).mod(DAYS_IN_A_WEEK)
        val days = when {
            weekday == SATURDAY -> 2
            weekday == SUNDAY && day == first -> 1
            else -> 0
        }
        val start = maxOf(from, moment(day * SECONDS_IN_A_DAY))
        val end = minOf(to, moment((day + days) * SECONDS_IN_A_DAY))
        (start to end).takeIf { days > 0 && end > start }
    }
}

/** The milliseconds of a second. */
internal const val MILLISECONDS = 1000L

/** The first of January 1970 was a Thursday: three days after a Monday. */
private const val DAYS_SINCE_A_MONDAY = 3

/** The days of a week, and the places of its weekend's two among them, counted from a Monday as nought. */
private const val DAYS_IN_A_WEEK = 7
private const val SATURDAY = 5
private const val SUNDAY = 6

/** The most marks a step is tried with: an axis has room for far fewer. */
internal const val MOST_MARKS = 60
