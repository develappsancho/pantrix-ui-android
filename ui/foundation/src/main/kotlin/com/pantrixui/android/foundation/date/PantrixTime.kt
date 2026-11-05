package com.pantrixui.android.foundation.date

import androidx.compose.runtime.Immutable
import com.pantrixui.android.foundation.platform.systemUtcOffset
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * A time of day: an hour by a clock of twenty-four hours, a minute and a second, with no day and no time zone.
 *
 * As [PantrixDate] is, it is three numbers, which an app turns into its own type and back in a line:
 * `PantrixTime(time.hour, time.minute, time.second)` from `java.time`'s `LocalTime` and the same from
 * `kotlinx-datetime`'s. A day and a time make a moment with [PantrixDate.at], on the device's clock;
 * docs/guide/date-time/DATE_TIME_GUIDE.md has the lines for each.
 *
 * A time is written in twenty-four hours whatever the language: [toString] is what is kept and sent. What a screen
 * shows is the language's, `PantrixStrings.time`, by twelve hours in English.
 *
 * @property hour The hour, 0 for the one after midnight to 23.
 * @property minute The minute of the hour, 0 to 59.
 * @property second The second of the minute, 0 to 59: a clock's own seconds, with no leap second.
 * @throws IllegalArgumentException where the hour, the minute or the second is not one of a clock's.
 */
@Immutable
public class PantrixTime(
    public val hour: Int,
    public val minute: Int,
    public val second: Int = 0
) : Comparable<PantrixTime> {
    init {
        require(hour in 0 until HOURS_IN_A_DAY) { "An hour is one of 0 to 23, the one after midnight first: $hour" }
        require(minute in 0 until MINUTES_IN_AN_HOUR) { "A minute is one of 0 to 59: $minute" }
        require(second in 0 until SECONDS_IN_A_MINUTE) { "A second is one of 0 to 59: $second" }
    }

    /** The seconds from midnight to this time: nought at midnight, and 86 399 at the day's last second. */
    public val secondOfDay: Int
        get() = (hour * MINUTES_IN_AN_HOUR + minute) * SECONDS_IN_A_MINUTE + second

    override fun compareTo(other: PantrixTime): Int = secondOfDay.compareTo(other.secondOfDay)

    override fun equals(other: Any?): Boolean = other is PantrixTime && secondOfDay == other.secondOfDay

    override fun hashCode(): Int = secondOfDay

    /**
     * The time as ISO 8601 writes it, the way that reads the same in every language: `14:05`, and `14:05:30` where it
     * has seconds.
     */
    override fun toString(): String {
        val minutes = "${twoDigits(hour)}:${twoDigits(minute)}"
        return if (second == 0) minutes else "$minutes:${twoDigits(second)}"
    }

    /** What times are made from: a count of seconds, a moment and a written time. */
    public companion object {
        /** The time [seconds] seconds after midnight, 0 to 86 399. */
        public fun ofSecondOfDay(seconds: Int): PantrixTime {
            require(seconds in 0 until SECONDS_IN_A_DAY.toInt()) { "A day's seconds are 0 to 86399: $seconds" }
            return PantrixTime(
                hour = seconds / SECONDS_IN_AN_HOUR,
                minute = seconds / SECONDS_IN_A_MINUTE % MINUTES_IN_AN_HOUR,
                second = seconds % SECONDS_IN_A_MINUTE
            )
        }

        /**
         * The time a clock [offset] ahead of UTC shows at [moment], to the second: by default the device's own clock,
         * as [systemUtcOffset] tells it.
         */
        public fun of(
            moment: Instant,
            offset: Duration = systemUtcOffset(moment)
        ): PantrixTime = ofSecondOfDay((moment + offset).epochSeconds.mod(SECONDS_IN_A_DAY).toInt())

        /** The time the device's clock shows now, to the second. */
        public fun now(): PantrixTime = of(Clock.System.now())

        /**
         * The time ISO 8601 writes as [text]: `14:05`, or `14:05:30` with its seconds, each part in two digits, as
         * [toString] writes it.
         *
         * @throws IllegalArgumentException where [text] is not written so, or is not a time of a clock.
         */
        public fun parse(text: String): PantrixTime {
            val parts = ISO_TIME.matchEntire(text)?.groupValues
            requireNotNull(parts) { "A time is written as ISO 8601 writes it, 14:05 or 14:05:30: \"$text\"" }
            return PantrixTime(parts[1].toInt(), parts[2].toInt(), parts[3].ifEmpty { "0" }.toInt())
        }
    }
}

private fun twoDigits(number: Int): String = number.toString().padStart(2, '0')

/** A time written as ISO 8601 writes it: an hour and a minute of two digits each, and a second where it has one. */
private val ISO_TIME = Regex("(\\d{2}):(\\d{2})(?::(\\d{2}))?")

internal const val HOURS_IN_A_DAY = 24
internal const val MINUTES_IN_AN_HOUR = 60
internal const val SECONDS_IN_A_MINUTE = 60
private const val SECONDS_IN_AN_HOUR = 3_600
