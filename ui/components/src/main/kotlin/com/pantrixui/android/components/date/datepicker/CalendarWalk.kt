package com.pantrixui.android.components.date.datepicker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.pantrixui.android.foundation.date.PantrixDate

/**
 * What a calendar keeps of its own: the month on show and whether its years are, a stretch's first day while its last
 * is being chosen, where the focus was and is sent, the day under a pointer, and what a screen reader is to be told.
 * The month, the years and the first day outlive a screen built again; the rest is of the moment.
 */
@Stable
internal class CalendarWalk(
    shown: Long,
    years: Boolean,
    first: PantrixDate?
) {
    /** The month on show, as [monthOf] counts it. */
    var shown by mutableLongStateOf(shown)

    /** Whether the years are on show, in place of the days. */
    var years by mutableStateOf(years)

    /** A stretch's first day, while its last is still to be chosen. */
    var first by mutableStateOf(first)

    /** The day the focus was last on: Tab comes back to it. */
    var focused by mutableStateOf<PantrixDate?>(null)

    /** The day a key sent the focus to: it takes the focus as soon as it is built. */
    var wanted by mutableStateOf<PantrixDate?>(null)

    /** Whether the day Tab stops on is to take the focus as soon as it is built: after a year chosen by a key. */
    var toStop by mutableStateOf(false)

    /** The day under a pointer, which the band of a stretch being chosen runs to. */
    var pointed by mutableStateOf<PantrixDate?>(null)

    /** Whether the focus is on one of the days, which the band of a stretch being chosen then runs to. */
    var inDays by mutableStateOf(false)

    /** The year a key sent the focus to. */
    var wantedYear by mutableStateOf<Int?>(null)

    /** What a screen reader was last told: a new one each time, though its words be the last one's. */
    var news by mutableStateOf<News?>(null)

    /** Turns the calendar to the month [month], and tells a screen reader [words] where that is another month. */
    fun turnTo(
        month: Long,
        words: String
    ) {
        if (month == shown) return
        shown = month
        news = News(words)
    }

    companion object {
        /** What outlives a screen built again: the month, the years and a stretch's first day. */
        val Saver = listSaver<CalendarWalk, Any?>(
            save = { listOf(it.shown, it.years, it.first?.epochDays) },
            restore = { CalendarWalk(it[0] as Long, it[1] as Boolean, (it[2] as Long?)?.let(PantrixDate::ofEpochDays)) }
        )
    }
}

/** Something to tell a screen reader. */
internal class News(
    val words: String
)

/**
 * The calendar's own state, starting on the month of the first day [choosing] holds, or of [today], within the days
 * [bounds] reaches.
 */
@Composable
internal fun rememberCalendarWalk(
    choosing: Choosing,
    bounds: DayBounds,
    today: PantrixDate
): CalendarWalk = rememberSaveable(saver = CalendarWalk.Saver) {
    CalendarWalk(bounds.clampMonth(monthOf(choosing.days.firstOrNull() ?: today)), years = false, first = null)
}
