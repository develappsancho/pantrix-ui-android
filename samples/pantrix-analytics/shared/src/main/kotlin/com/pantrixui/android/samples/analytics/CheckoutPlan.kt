package com.pantrixui.android.samples.analytics

import com.pantrixui.android.foundation.testing.pantrixTestTagOf
import kotlin.time.Duration.Companion.seconds

/**
 * The checkout screen's tracking plan: five events the product has names for, each told by the tag of the component
 * that reports it. Everything else on the screen reaches the product as the generic event.
 *
 * The shipping method goes with its event by its segment's key, which the plan says is no personal data: `standard`
 * or `express`. The promo code's field is planned for its focus alone: what is typed in it is never in an event.
 */
val CHECKOUT_PLAN: TrackingPlan = TrackingPlan(
    listOf(
        PlannedEvent(pantrixTestTagOf("IconButton", "more", CHECKOUT), "click", "quantity_increased"),
        PlannedEvent(pantrixTestTagOf("IconButton", "less", CHECKOUT), "click", "quantity_decreased"),
        PlannedEvent(
            tag = pantrixTestTagOf("SegmentButton", "shipping", CHECKOUT),
            action = "select",
            name = "shipping_chosen",
            notPersonal = setOf("segment")
        ),
        PlannedEvent(pantrixTestTagOf("TextField", "promo", CHECKOUT), "focus", "promo_code_focused"),
        PlannedEvent(
            tag = pantrixTestTagOf("Button", "pay", CHECKOUT),
            action = "click",
            name = "checkout_pay_tapped",
            keep = setOf("variant")
        )
    )
)

/**
 * When the sample sends: in batches of five and every ten seconds, smaller and sooner than a product's, so that a few
 * presses show a send.
 */
val SAMPLE_POLICY: SendPolicy = SendPolicy(batch = 5, every = 10.seconds, capacity = 50)

/** The checkout screen's name, as its components' tags start. */
const val CHECKOUT = "Checkout"
