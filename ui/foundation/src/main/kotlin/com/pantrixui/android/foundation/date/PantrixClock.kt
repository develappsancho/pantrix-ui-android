package com.pantrixui.android.foundation.date

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import com.pantrixui.android.foundation.platform.systemUtcOffset
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * Where a screen reads the time: the moment it is now, and how far the clock it is shown by is ahead of UTC at a
 * moment. [rememberToday] reads the day from it, the time field the hour its picker opens at, the elastic date
 * picker its ranges and a chart its moments. [System] is the device's; a test or a preview gives one of its own
 * through [LocalPantrixClock], to see a screen on a day and at an hour it chooses.
 *
 * @property clock what the moment is now.
 * @property utcOffset how far the clock is ahead of UTC at a moment: three hours in Istanbul, less than nought west of
 *   Greenwich, and summer time where it is kept.
 */
@Immutable
public class PantrixClock(
    public val clock: Clock,
    public val utcOffset: (Instant) -> Duration
) {
    /** The day this clock shows now. */
    public fun today(): PantrixDate = clock.now().let { now -> PantrixDate.of(now, utcOffset(now)) }

    /** The time this clock shows now, to the second. */
    public fun time(): PantrixTime = clock.now().let { now -> PantrixTime.of(now, utcOffset(now)) }

    override fun equals(other: Any?): Boolean =
        this === other || (other is PantrixClock && clock == other.clock && utcOffset == other.utcOffset)

    override fun hashCode(): Int = 31 * clock.hashCode() + utcOffset.hashCode()

    override fun toString(): String = "PantrixClock(clock=$clock)"

    /** Holds [System]. */
    public companion object {
        /** The device's clock, in the device's time zone. */
        public val System: PantrixClock = PantrixClock(Clock.System, ::systemUtcOffset)
    }
}

/** The clock the screen is read by: [PantrixClock.System] unless a test or a preview gives another. */
public val LocalPantrixClock: ProvidableCompositionLocal<PantrixClock> =
    staticCompositionLocalOf { PantrixClock.System }
