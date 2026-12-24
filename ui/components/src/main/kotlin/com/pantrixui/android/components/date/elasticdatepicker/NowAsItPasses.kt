package com.pantrixui.android.components.date.elasticdatepicker

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import com.pantrixui.android.foundation.date.PantrixTimePoint
import com.pantrixui.android.foundation.date.PantrixTimeRange
import kotlinx.coroutines.delay
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

/**
 * What [clock] says now, asked again at every [step] of it: what is written of a moment that moves, "~ 15 minutes ago",
 * stays true on a screen that is left open. Null asks no more than the picker is drawn.
 */
@Composable
internal fun nowAsItPasses(
    clock: Clock,
    step: Duration?
): Instant {
    val passed = remember(clock) { mutableStateOf<Long?>(null) }
    LaunchedEffect(clock, step) {
        while (step != null) {
            delay(clock.untilTheNext(step))
            // A clock that stands still, as a test's does, draws nothing again.
            passed.value = clock.now().epochSeconds / step.inWholeSeconds
        }
    }
    // Read here, so that the picker is drawn again as it changes; the moment itself is asked for each time it is drawn.
    passed.value
    return clock.now()
}

/** How long until this clock comes to the next whole [step], and never less than a tenth of one. */
private fun Clock.untilTheNext(step: Duration): Duration {
    val into = now().toEpochMilliseconds().mod(step.inWholeMilliseconds)
    return maxOf(step - into.milliseconds, step / TENTHS)
}

/**
 * How often a picker of [range] asks what time it is: each second while a panel that writes the moment an end falls on
 * [isOpen], each minute where an end of the range moves with the clock, and not again where nothing in it does.
 */
internal fun stepOf(
    range: PantrixTimeRange,
    isOpen: Boolean
): Duration? = when {
    isOpen -> 1.seconds
    listOf(range.start, range.end).any { it is PantrixTimePoint.Relative } -> 1.minutes
    else -> null
}

private const val TENTHS = 10
