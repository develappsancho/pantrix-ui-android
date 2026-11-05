package com.pantrixui.android.foundation.date

/**
 * A unit time is counted in: a point's distance from now, and what it is rounded to.
 *
 * Seconds, minutes and hours are time that passes, the same length on every day. Days and longer are the calendar's,
 * on the clock the point is read by: a day back from noon is noon, on a day the clock is put forward too, and a month
 * on from the 31st of January is the last day of February.
 *
 * Each is written in date math by the letter Elasticsearch and Kibana write it with: `s`, `m`, `h`, `d`, `w`, `M` and
 * `y`.
 */
public enum class PantrixTimeUnit(
    internal val letter: Char
) {
    /** Seconds: `s`. */
    Seconds('s'),

    /** Minutes: `m`. */
    Minutes('m'),

    /** Hours: `h`. */
    Hours('h'),

    /** Days of the calendar: `d`. */
    Days('d'),

    /** Weeks of the calendar, from the day a week starts on: `w`. */
    Weeks('w'),

    /** Months of the calendar: `M`. */
    Months('M'),

    /** Years of the calendar: `y`. */
    Years('y')
}
