package com.pantrixui.android.components.chart.time

import androidx.compose.runtime.Immutable
import com.pantrixui.android.components.chart.cartesian.ChartTimeUnit
import com.pantrixui.android.foundation.l10n.PantrixStrings
import kotlin.time.Instant

/**
 * How a chart writes its moments: a mark of its axis short, by what the marks count in, and a place in full, down
 * to the finest unit its places are told apart by. As [format] says, where there is one, and in the theme's
 * language otherwise.
 */
@Immutable
internal class TimeWords(
    private val clock: ChartClock,
    private val strings: PantrixStrings,
    private val format: ((Instant, ChartTimeUnit) -> String)?
) {
    /**
     * The mark at [moment] of an axis whose marks count in [unit]: a second or a minute as the time of day, an
     * hour so too but for midnight, which is written as its day; a day as its number and its month; a month by its
     * name but for January, which is written as its year; and a year as its number.
     */
    fun mark(
        moment: Long,
        unit: ChartTimeUnit
    ): String = format?.invoke(Instant.fromEpochMilliseconds(moment), unit) ?: clock.civil(moment).let { at ->
        val midnight = at.hour == 0 && at.minute == 0
        val day = strings.dayMonth(at.day, at.month)
        when (unit) {
            ChartTimeUnit.Second -> strings.clock(at.hour, at.minute, at.second)
            ChartTimeUnit.Minute, ChartTimeUnit.Hour -> if (midnight) day else strings.clock(at.hour, at.minute)
            ChartTimeUnit.Day -> day
            ChartTimeUnit.Month -> if (at.month == 1) strings.number(at.year) else strings.month(at.month)
            ChartTimeUnit.Year -> strings.number(at.year)
        }
    }

    /**
     * The place at [moment] in full, down to [unit]: a year, a month of a year, a day, or a day and its time, with
     * the seconds where the places are told apart by them.
     */
    fun place(
        moment: Long,
        unit: ChartTimeUnit
    ): String = format?.invoke(Instant.fromEpochMilliseconds(moment), unit) ?: clock.civil(moment).let { at ->
        val date = strings.date(at.day, at.month, at.year)
        when (unit) {
            ChartTimeUnit.Second -> date + BETWEEN + strings.clock(at.hour, at.minute, at.second)
            ChartTimeUnit.Minute, ChartTimeUnit.Hour -> date + BETWEEN + strings.clock(at.hour, at.minute)
            ChartTimeUnit.Day -> date
            ChartTimeUnit.Month -> strings.monthYear(at.month, at.year)
            ChartTimeUnit.Year -> strings.number(at.year)
        }
    }

    /**
     * The finest unit the [moments] are told apart by: seconds where one of them is not at a whole minute, minutes
     * where one is not at midnight, days where one is not the first of its month, months where one is not in
     * January, and years where every one of them is the start of a year.
     */
    fun unitOf(moments: List<Long>): ChartTimeUnit {
        val shown = moments.map(clock::civil)
        return when {
            shown.any { it.second != 0 } -> ChartTimeUnit.Second
            shown.any { it.hour != 0 || it.minute != 0 } -> ChartTimeUnit.Minute
            shown.any { it.day != 1 } -> ChartTimeUnit.Day
            shown.any { it.month != 1 } -> ChartTimeUnit.Month
            else -> ChartTimeUnit.Year
        }
    }

    /**
     * The marks of the time from [from] to [to], each with what is written at it: of the finest step whose marks
     * [fit], and none where no step's do. A stretch with no time in it has one mark, at its one moment, written as
     * a place is, down to [places].
     */
    fun marksOf(
        from: Long,
        to: Long,
        places: ChartTimeUnit,
        fit: (List<TimeMark>) -> Boolean
    ): List<TimeMark> = if (to <= from) {
        listOf(TimeMark(from, place(from, places)))
    } else {
        TIME_STEPS.firstNotNullOfOrNull { step ->
            clock.marks(from, to, step).map { TimeMark(it, mark(it, step.unit)) }.takeIf { it.isNotEmpty() && fit(it) }
        }.orEmpty()
    }

    private companion object {
        /** What stands between a day and its time of day. */
        const val BETWEEN = " "
    }
}

/** A mark of an axis of time: its moment, and what is written at it. */
@Immutable
internal data class TimeMark(
    val moment: Long,
    val text: String
)
