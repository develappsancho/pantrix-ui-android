package com.pantrixui.android.samples.analytics

import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import kotlin.time.Duration

/** What [ProductAnalytics] did, as its log shows it: with one of the screen's events, or with what waited. */
sealed interface Outcome {
    /** [event] was not collected: the user has not said yes. */
    data class NotCollected(val event: PantrixUiEvent) : Outcome

    /** One of the screen's events became [event], which waits to be sent. */
    data class Waiting(val event: ProductEvent) : Outcome

    /** [batch] got to the product. */
    data class Sent(val batch: List<ProductEvent>) : Outcome

    /** A batch of [size] events could not be sent: they wait, and are tried again in [retryIn]. */
    data class Failed(
        val size: Int,
        val retryIn: Duration
    ) : Outcome

    /** [event], the oldest that waited, was dropped: as many waited as are kept. */
    data class Overflowed(val event: ProductEvent) : Outcome

    /** The [count] events that waited were dropped: the user said no. */
    data class Withdrawn(val count: Int) : Outcome
}
