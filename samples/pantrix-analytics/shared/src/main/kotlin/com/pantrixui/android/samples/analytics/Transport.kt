package com.pantrixui.android.samples.analytics

/**
 * What hands a batch of events to the analytics product: its SDK's call, or a request to its servers. It answers true
 * when the batch got there; false, or an exception it throws, keeps the batch to be sent again. It is called off the
 * UI thread, one batch at a time, in the order the events happened.
 *
 * An SDK that keeps its own queue is given each event as it is: `batch.forEach { Firebase.analytics.logEvent(it.name,
 * …) }`, and answers true. docs/guide/analytics/ANALYTICS_GUIDE.md shows the call of a few products.
 */
fun interface Transport {
    /** Hands [batch] to the product: true when it got there. */
    suspend fun send(batch: List<ProductEvent>): Boolean
}
