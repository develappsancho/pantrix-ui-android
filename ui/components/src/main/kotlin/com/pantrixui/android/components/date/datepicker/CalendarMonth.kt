package com.pantrixui.android.components.date.datepicker

import androidx.compose.runtime.Immutable
import androidx.compose.ui.input.key.Key
import com.pantrixui.android.foundation.date.PantrixDate
import com.pantrixui.android.foundation.date.PantrixDateRange

/** The month [date] is in, counted in months from the start of the year nought: what a calendar shows. */
internal fun monthOf(date: PantrixDate): Long = date.year * MONTHS + (date.month - 1)

/** The first day of the month [month], counted as [monthOf] counts it. */
internal fun firstDayOf(month: Long): PantrixDate =
    PantrixDate(month.floorDiv(MONTHS).toInt(), month.mod(MONTHS).toInt() + 1, 1)

/**
 * The places of the month [month]'s six weeks, each week from [firstDayOfWeek]: a day of the month, or null for a place
 * before its first day or after its last. Six weeks hold any month, from whichever day it starts on, and a calendar of
 * six rows is as tall in every month.
 */
internal fun placesOf(
    month: Long,
    firstDayOfWeek: Int
): List<PantrixDate?> {
    val first = firstDayOf(month)
    val before = (first.dayOfWeek - firstDayOfWeek).mod(DAYS_IN_A_WEEK)
    val length = PantrixDate.daysInMonth(first.year, first.month)
    return List(PLACES) { place -> (place - before).takeIf { it in 0 until length }?.let(first::plusDays) }
}

/** The days of a week in the order a calendar's columns show them, from [firstDayOfWeek], as ISO 8601 numbers them. */
internal fun weekFrom(firstDayOfWeek: Int): List<Int> =
    List(DAYS_IN_A_WEEK) { (firstDayOfWeek - 1 + it).mod(DAYS_IN_A_WEEK) + 1 }

/**
 * The days a calendar reaches and the days it lets be chosen: from [min] to [max], where they are given, and of those
 * the ones [enabled] takes. A day between them that [enabled] does not take can be walked to, and not chosen.
 */
@Immutable
internal class DayBounds(
    val min: PantrixDate?,
    val max: PantrixDate?,
    val enabled: ((PantrixDate) -> Boolean)?
) {
    init {
        require(min == null || max == null || min <= max) { "The first day a calendar takes comes first: $min, $max" }
    }

    /** Whether [date] can be walked to: whether it is between the two ends. */
    fun reaches(date: PantrixDate): Boolean = (min == null || date >= min) && (max == null || date <= max)

    /** Whether [date] can be chosen. */
    fun takes(date: PantrixDate): Boolean = reaches(date) && enabled?.invoke(date) != false

    /** [date], or the end of the calendar's days it is past. */
    fun clamp(date: PantrixDate): PantrixDate = when {
        min != null && date < min -> min
        max != null && date > max -> max
        else -> date
    }

    /** [month], or the month of the end of the calendar's days it is past. */
    fun clampMonth(month: Long): Long =
        month.coerceIn(min?.let(::monthOf) ?: Long.MIN_VALUE, max?.let(::monthOf) ?: Long.MAX_VALUE)
}

/**
 * The day a [key] pressed on the day [from] walks to, or null for a key that does not walk: a day on or back with the
 * arrows across, the other way round right to left; a week with the arrows up and down; a month with Page Up and Page
 * Down, and a year with Shift; the first and the last day of the week, which starts on [firstDayOfWeek], with Home and
 * End. A walk past the days a year can be counted in goes nowhere.
 */
internal fun dayFor(
    key: Key,
    shift: Boolean,
    from: PantrixDate,
    rtl: Boolean,
    firstDayOfWeek: Int
): PantrixDate? {
    val intoTheWeek = (from.dayOfWeek - firstDayOfWeek).mod(DAYS_IN_A_WEEK)
    return runCatching {
        when (key) {
            Key.DirectionRight -> from.plusDays(if (rtl) -1 else 1)
            Key.DirectionLeft -> from.plusDays(if (rtl) 1 else -1)
            Key.DirectionDown -> from.plusDays(DAYS_IN_A_WEEK)
            Key.DirectionUp -> from.plusDays(-DAYS_IN_A_WEEK)
            Key.PageDown -> if (shift) from.plusYears(1) else from.plusMonths(1)
            Key.PageUp -> if (shift) from.plusYears(-1) else from.plusMonths(-1)
            Key.MoveHome -> from.plusDays(-intoTheWeek)
            Key.MoveEnd -> from.plusDays(DAYS_IN_A_WEEK - 1 - intoTheWeek)
            else -> null
        }
    }.getOrElse { from.takeIf { key in WALKING_KEYS } }
}

/**
 * The day of the month [month] that Tab stops on: the one the focus was last on, or else the first chosen day, or else
 * today, where it is in the month and can be walked to; or else the month's first day that can be chosen, or the first
 * that can be walked to. Null where no day of the month can be.
 */
internal fun stopIn(
    month: Long,
    bounds: DayBounds,
    wanted: List<PantrixDate?>
): PantrixDate? {
    val first = firstDayOf(month)
    val days = List(PantrixDate.daysInMonth(first.year, first.month), first::plusDays)
    return wanted.firstOrNull { it != null && monthOf(it) == month && bounds.reaches(it) }
        ?: days.firstOrNull(bounds::takes)
        ?: days.firstOrNull(bounds::reaches)
}

/**
 * The years a calendar offers to choose from: from the first day it takes to its last, or a hundred years either side
 * of [today] where it has no end that way, and [shown] among them whatever the ends.
 */
internal fun yearsOf(
    bounds: DayBounds,
    today: PantrixDate,
    shown: Int
): IntRange {
    val first = bounds.min?.year?.toLong() ?: (today.year.toLong() - YEARS_AROUND)
    val last = bounds.max?.year?.toLong() ?: (today.year.toLong() + YEARS_AROUND)
    val from = minOf(first, shown.toLong()).coerceAtLeast(Int.MIN_VALUE.toLong()).toInt()
    val to = maxOf(last, shown.toLong()).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
    return from..to
}

/**
 * What a press on [day] does to a stretch whose first day is [first], or that has none yet: before it, or with none,
 * the day is the first; on it or after it, the stretch ends there and is chosen.
 *
 * @return the first day of the stretch still being chosen, or the stretch that was.
 */
internal fun pressedInStretch(
    first: PantrixDate?,
    day: PantrixDate
): StretchPress = if (first == null || day < first) {
    StretchPress(first = day, chosen = null)
} else {
    StretchPress(first = null, chosen = PantrixDateRange(first, day))
}

/** What a press made of a stretch: its first day, while its last is still to be chosen, or the stretch chosen. */
internal class StretchPress(
    val first: PantrixDate?,
    val chosen: PantrixDateRange?
)

/**
 * How a day is drawn and said, from what is chosen: whether it is a chosen day, whether a band runs under it and on
 * which sides, and the words a screen reader says of its place in a stretch.
 *
 * @property chosen Whether it is drawn in the chosen day's round mark: the day chosen, a stretch's first or last.
 * @property banded Whether a band runs under it: a day of a stretch of more than one day.
 * @property before Whether the band runs on from it towards the day before, in the same row.
 * @property after Whether it runs on towards the day after.
 * @property preview Whether the band is the lighter one to the day under a pointer.
 * @property places What a screen reader says of its place in a stretch: its first, in it, its last.
 */
@Immutable
internal class DayMarks(
    val chosen: Boolean,
    val banded: Boolean,
    val before: Boolean,
    val after: Boolean,
    val preview: Boolean,
    val places: List<StretchPlace>
)

/** A day's place in a stretch of days, as a screen reader is told it. */
internal enum class StretchPlace { Start, Within, End }

/**
 * What is chosen, as a calendar draws it: the days in the chosen day's mark, the stretch a band runs under, and
 * whether that band is the lighter one to the day under a pointer.
 *
 * @property ends The days in the chosen day's mark.
 * @property band The stretch the band runs under, its two ends among [ends], or null.
 * @property preview Whether the band is the lighter one, to the day under a pointer, of a stretch not yet chosen.
 * @property stretch Whether the calendar chooses a stretch: its days are told their place in it.
 */
@Immutable
internal class Chosen(
    val ends: Set<PantrixDate>,
    val band: PantrixDateRange?,
    val preview: Boolean,
    val stretch: Boolean
) {
    /** How [day], in the column [column] of a week, is drawn and said. */
    fun marksOf(
        day: PantrixDate,
        column: Int
    ): DayMarks {
        val banded = band != null && band.start != band.end && day in band
        val lastOfMonth = PantrixDate.daysInMonth(day.year, day.month)
        return DayMarks(
            chosen = day in ends,
            banded = banded,
            before = banded && day != band.start && column > 0 && day.day > 1,
            after = banded && day != band.end && column < DAYS_IN_A_WEEK - 1 && day.day < lastOfMonth,
            preview = banded && preview,
            places = if (stretch) placesIn(day) else emptyList()
        )
    }

    private fun placesIn(day: PantrixDate): List<StretchPlace> {
        val first = band?.start ?: ends.singleOrNull()
        val last = band?.end?.takeIf { !preview }
        return listOfNotNull(
            StretchPlace.Start.takeIf { day == first },
            StretchPlace.Within.takeIf { band != null && !preview && day > band.start && day < band.end },
            StretchPlace.End.takeIf { day == last }
        )
    }

    companion object {
        /** One day chosen, or none. */
        fun day(selected: PantrixDate?): Chosen =
            Chosen(setOfNotNull(selected), band = null, preview = false, stretch = false)

        /**
         * A stretch: [selected], while no other is being chosen; or its first day [first], and the band to [pointed]
         * where that is on or after it.
         */
        fun stretch(
            selected: PantrixDateRange?,
            first: PantrixDate?,
            pointed: PantrixDate?
        ): Chosen = when {
            first != null -> Chosen(
                ends = setOf(first),
                band = pointed?.takeIf { it > first }?.let { PantrixDateRange(first, it) },
                preview = true,
                stretch = true
            )

            selected != null -> Chosen(setOf(selected.start, selected.end), selected, preview = false, stretch = true)

            else -> Chosen(emptySet(), band = null, preview = false, stretch = true)
        }
    }
}

internal const val DAYS_IN_A_WEEK = 7

/** The places of six weeks: as many as a month takes, whichever day it starts on. */
internal const val PLACES = 42

/** How many years either side of today a calendar offers where it has no end that way. */
internal const val YEARS_AROUND = 100

private const val MONTHS = 12L

/** The keys that walk, which stay on their day where the walk would go past the years that can be counted. */
private val WALKING_KEYS = setOf(
    Key.DirectionRight,
    Key.DirectionLeft,
    Key.DirectionDown,
    Key.DirectionUp,
    Key.PageDown,
    Key.PageUp,
    Key.MoveHome,
    Key.MoveEnd
)
