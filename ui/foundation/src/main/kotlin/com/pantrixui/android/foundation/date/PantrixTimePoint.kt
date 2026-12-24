package com.pantrixui.android.foundation.date

import androidx.compose.runtime.Immutable
import com.pantrixui.android.foundation.platform.systemUtcOffset
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * A point in time that can move with the clock: now, an amount of time from now, or a moment.
 *
 * "The last 15 minutes" is still the last 15 minutes at the next refresh, so a range a screen is filtered by keeps its
 * points in this form and [resolve]s them each time it is read. Date math, as Elasticsearch and Kibana write it, is
 * their edge: [toDateMath] writes a point as a URL or a query keeps it, `now-15m`, and [parseDateMath] reads it back.
 */
@Immutable
public sealed interface PantrixTimePoint {
    /**
     * The moment this point falls on, [now] being now, on the clock whose offset from UTC [offsetAt] tells for each
     * moment: by default the device's, as `systemUtcOffset` tells it.
     *
     * Seconds, minutes and hours are time that passes; days and longer are the calendar's, on that clock: a day back
     * from noon is noon. A point rounded to a unit is at the unit's start, or where it ends a range ([asEnd]) at its
     * last millisecond, as a range query's `gte` and `lte` read them: from `now/d` to `now/d` is the whole of today. A
     * week starts on [firstDayOfWeek], as ISO 8601 numbers the days: 1 is Monday.
     *
     * @throws IllegalArgumentException where [firstDayOfWeek] is not a day of the week, or the point falls on no day
     *   of the calendar a [PantrixDate] can be.
     */
    public fun resolve(
        now: Instant = Clock.System.now(),
        asEnd: Boolean = false,
        firstDayOfWeek: Int = MONDAY,
        offsetAt: (Instant) -> Duration = ::systemUtcOffset
    ): Instant = resolved(this, now, asEnd, firstDayOfWeek, offsetAt)

    /**
     * This point as date math: `now`, `now-15m`, `now-15m/m`, `now/d`, and a moment as ISO 8601 writes it on the clock
     * [offsetAt] tells, `2026-10-17T14:15:00+03:00`: by default the device's.
     */
    public fun toDateMath(offsetAt: (Instant) -> Duration = ::systemUtcOffset): String = written(this, offsetAt)

    /** The moment the point is read. */
    public data object Now : PantrixTimePoint

    /**
     * [amount] [unit]s from now, earlier where less than nought, and then rounded to the start of [roundTo], or to its
     * end where the point ends a range: `Relative(-15, Minutes)` is `now-15m`, and `Relative(-1, Days, roundTo = Days)`
     * is `now-1d/d`, yesterday. With an amount of nought the unit says nothing: `Relative(0, Days, Days)` is `now/d`,
     * today, and with no rounding either the point is now.
     *
     * @property amount How many units from now: less than nought before it.
     * @property unit What [amount] counts.
     * @property roundTo What the point is rounded to, or null for no rounding.
     */
    @Immutable
    public class Relative(
        public val amount: Int,
        public val unit: PantrixTimeUnit,
        public val roundTo: PantrixTimeUnit? = null
    ) : PantrixTimePoint {
        override fun equals(other: Any?): Boolean =
            other is Relative && amount == other.amount && unit == other.unit && roundTo == other.roundTo

        override fun hashCode(): Int = (amount * HASH_STEP + unit.hashCode()) * HASH_STEP + roundTo.hashCode()

        override fun toString(): String = "Relative(${written(this) { Duration.ZERO }})"
    }

    /**
     * A moment, the same wherever it is read: a reader in another time zone sees it on their own clock.
     *
     * @property moment The moment.
     */
    @Immutable
    public class Absolute(
        public val moment: Instant
    ) : PantrixTimePoint {
        override fun equals(other: Any?): Boolean = other is Absolute && moment == other.moment

        override fun hashCode(): Int = moment.hashCode()

        override fun toString(): String = "Absolute($moment)"
    }

    /** Where points are read from: date math. */
    public companion object {
        /**
         * The point the date math [text] writes, or null where it is not date math these points hold.
         *
         * - `now`, and one operation after it: `now-15m` and `now+2h`, the number left out as Kibana allows it,
         *   `now-d` for `now-1d`; then a rounding: `now-1d/d`, `now/w`, `/1d` as Elasticsearch allows it.
         * - The units `y M w d h m s`, and `H` for hours as Elasticsearch writes them. Milliseconds are not read.
         * - A moment as ISO 8601 writes one with its offset from UTC or a `Z`: `2026-10-17T14:15:00+03:00`.
         * - A moment with no offset, `2026-10-17T14:15:00`, which is one on the clock [offsetAt] tells, and a day
         *   alone, `2026-10-17`, which is its first moment there, where Kibana reads the browser's clock.
         *   Elasticsearch reads both in UTC: give `{ Duration.ZERO }` for a text it wrote.
         *
         * Date math these points do not hold, two operations, `now-1d/d+8h`, or a date before `||`, is null.
         *
         * @param offsetAt tells the clock's offset from UTC at each moment, for a text that writes none: by default the
         *   device's, as `systemUtcOffset` tells it.
         */
        public fun parseDateMath(
            text: String,
            offsetAt: (Instant) -> Duration = ::systemUtcOffset
        ): PantrixTimePoint? = parsed(text, offsetAt)
    }
}

/**
 * A range of time whose ends can move with the clock: from `now-15m` to `now` is the last 15 minutes whenever it is
 * read. It keeps no order between its ends, since a point that moves has none until it is read: [resolve] says
 * whether they are in order at a moment.
 *
 * @property start Where the range starts.
 * @property end Where it ends.
 */
@Immutable
public class PantrixTimeRange(
    public val start: PantrixTimePoint,
    public val end: PantrixTimePoint
) {
    /**
     * The moments the range runs between, [now] being now, its start rounded down and its end up, on the clock
     * [offsetAt] tells, its weeks starting on [firstDayOfWeek]; or null where its end falls before its start.
     */
    public fun resolve(
        now: Instant = Clock.System.now(),
        firstDayOfWeek: Int = MONDAY,
        offsetAt: (Instant) -> Duration = ::systemUtcOffset
    ): ClosedRange<Instant>? {
        val from = start.resolve(now, asEnd = false, firstDayOfWeek = firstDayOfWeek, offsetAt = offsetAt)
        val to = end.resolve(now, asEnd = true, firstDayOfWeek = firstDayOfWeek, offsetAt = offsetAt)
        return if (to >= from) from..to else null
    }

    /**
     * Both ends as date math: what a URL keeps, and what a range query sends as `gte` and `lte`.
     *
     * @param offsetAt tells the clock's offset from UTC at each moment, for an end written as a moment: by default the
     *   device's, as `systemUtcOffset` tells it.
     */
    public fun toDateMath(offsetAt: (Instant) -> Duration = ::systemUtcOffset): Pair<String, String> =
        start.toDateMath(offsetAt) to end.toDateMath(offsetAt)

    override fun equals(other: Any?): Boolean = other is PantrixTimeRange && start == other.start && end == other.end

    override fun hashCode(): Int = start.hashCode() * HASH_STEP + end.hashCode()

    override fun toString(): String = "PantrixTimeRange($start, $end)"
}

private const val MONDAY = 1
private const val HASH_STEP = 31
