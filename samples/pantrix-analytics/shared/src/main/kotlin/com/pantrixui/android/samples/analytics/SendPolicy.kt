package com.pantrixui.android.samples.analytics

import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/**
 * When [ProductAnalytics] sends, how many events it keeps while it cannot, and how long it waits after a failure.
 *
 * @property batch how many events go in one send, and how many wait before they are sent without the timer.
 * @property every the longest an event waits before it is sent with what waits beside it.
 * @property capacity how many events are kept while they cannot be sent; past it the oldest is dropped, and counted.
 * @property firstRetry how long the first try again waits after a send that failed; each failure after it doubles it.
 * @property longestRetry the longest a try again waits.
 */
data class SendPolicy(
    val batch: Int = 20,
    val every: Duration = 30.seconds,
    val capacity: Int = 500,
    val firstRetry: Duration = 1.seconds,
    val longestRetry: Duration = 5.minutes
) {
    init {
        require(batch > 0) { "a batch holds at least one event: $batch" }
        require(capacity >= batch) { "the queue holds at least a batch: $capacity < $batch" }
        require(every.isPositive() && firstRetry.isPositive()) { "the timer and the first try again wait at all" }
        require(longestRetry >= firstRetry) { "the longest try again is no shorter than the first" }
    }

    /**
     * How long the try again after [failures] failed sends waits: [firstRetry], doubled for each failure after the
     * first, and [longestRetry] at most.
     */
    fun retryAfter(failures: Int): Duration {
        var wait = firstRetry
        repeat(failures - 1) { wait = (wait * 2).coerceAtMost(longestRetry) }
        return wait.coerceAtMost(longestRetry)
    }
}
