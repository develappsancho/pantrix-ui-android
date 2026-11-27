package com.pantrixui.android.samples.analytics

import kotlin.time.Instant

/**
 * An event as the analytics product receives it: its name, what it tells and when it happened. The [TrackingPlan]
 * makes it out of one of the screen's Pantrix events, and only the plan decides what goes into it.
 *
 * @property name the product's name for it, as `checkout_pay_tapped`, or [GENERIC_EVENT] for an event the plan does
 *   not name.
 * @property properties what it tells, under the product's names for each value.
 * @property at when it happened, by the connector's clock.
 */
data class ProductEvent(
    val name: String,
    val properties: Map<String, String>,
    val at: Instant
)
