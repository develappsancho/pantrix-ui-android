package com.pantrixui.android.testing

import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.analytics.PantrixUiEvent

/**
 * Analytics that keep what the screen's components report, in order: what a test reads to see that a press, an open or
 * a choice was told. [PantrixTestTheme] gives them to the screen as its `analytics`.
 *
 * ```
 * val analytics = RecordingAnalytics()
 * setContent { PantrixTestTheme(analytics = analytics) { CheckoutScreen() } }
 * onPantrixNode("Button", "pay").performClick()
 * assertEquals(listOf("click"), analytics.eventsOf("Button").map { it.action })
 * ```
 */
public class RecordingAnalytics : PantrixAnalytics {
    private val kept = mutableListOf<PantrixUiEvent>()

    /** Every event reported since these were made or last cleared, in order: a copy, which later events leave alone. */
    public val events: List<PantrixUiEvent>
        get() = kept.toList()

    /** The events [component] reported, in order: `eventsOf("Button")`. */
    public fun eventsOf(component: String): List<PantrixUiEvent> = kept.filter { it.component == component }

    /** Forgets every event reported so far. */
    public fun clear() {
        kept.clear()
    }

    override fun track(event: PantrixUiEvent) {
        kept += event
    }
}
