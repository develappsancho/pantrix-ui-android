package com.pantrixui.android.foundation.date

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/**
 * The day the screen's clock shows, as a screen that stays open past midnight has it: it turns to the next day as the
 * clock does, and what reads it is drawn again. A calendar marks today by it. The clock is [LocalPantrixClock]'s: the
 * device's, unless a test or a preview gives another.
 *
 * It asks the clock again at each midnight of the clock's own time, and not in between: a clock set by hand or a
 * journey into another time zone shows the next time the screen is built, or at the next midnight.
 */
@Composable
public fun rememberToday(): PantrixDate {
    val clock = LocalPantrixClock.current
    return rememberToday(clock.clock, clock.utcOffset)
}

/**
 * [rememberToday] by [clock], at the offset [offsetAt] gives for each moment: what a test runs it with, on a clock of
 * its own.
 */
@Composable
internal fun rememberToday(
    clock: Clock,
    offsetAt: (Instant) -> Duration
): PantrixDate {
    var today by remember(clock, offsetAt) { mutableStateOf(clock.today(offsetAt)) }
    LaunchedEffect(clock, offsetAt) {
        while (true) {
            delay(clock.untilTomorrow(offsetAt))
            today = clock.today(offsetAt)
        }
    }
    return today
}

/** The day this clock shows now, at the offset [offsetAt] gives. */
private fun Clock.today(offsetAt: (Instant) -> Duration): PantrixDate = now().let { PantrixDate.of(it, offsetAt(it)) }

/**
 * How long until the next day starts on this clock, worked out at the offset [offsetAt] gives now: where clocks are
 * put forward or back, it is done at night after midnight. A second at the least, so that a wait that ends a moment
 * early is followed by another, not by none.
 */
internal fun Clock.untilTomorrow(offsetAt: (Instant) -> Duration): Duration {
    val now = now()
    val offset = offsetAt(now)
    val tomorrow = PantrixDate.of(now, offset).epochDays + 1
    val midnight = Instant.fromEpochSeconds(tomorrow * SECONDS_IN_A_DAY) - offset
    return (midnight - now).coerceAtLeast(1.seconds)
}
