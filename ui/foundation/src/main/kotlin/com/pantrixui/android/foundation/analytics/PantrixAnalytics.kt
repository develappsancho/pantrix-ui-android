package com.pantrixui.android.foundation.analytics

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * A UI interaction, described by identity rather than content: which component it was, what happened, and on which
 * screen.
 *
 * **Text the user typed or read never goes in here.** A field reports that it took the focus or was cleared, never
 * what it holds, and a test of every component that takes text holds that. A value out of a closed set does go in: a
 * selection is reported by the key of what was selected, a page by its number. Some of [props] are the app's own keys,
 * and an app whose keys are personal data sends that data with them: `docs/guide/analytics/ANALYTICS_GUIDE.md` names
 * the components that report them.
 *
 * @property component Component name, e.g. `Button`.
 * @property action What happened, in the component's own word: `click`, `toggle`, `select`, `open`, `dismiss`,
 *   `focus`, `expand`, and others the guide lists by component.
 * @property testTag The component's automation tag, the same identity tests bind to, whatever the `TestTagPolicy`:
 *   built from its `tagKey`, or, where it has none, from the place it was called from, which changes with the code
 *   around it. Null for an event an app reports without one.
 * @property screen The enclosing `TestScope` chain, e.g. `Checkout.PaymentForm`, or null outside one.
 * @property props The event's values, of three kinds: Pantrix's own words and yes-or-no values, such as `variant`,
 *   `via` and `state`; numbers, such as `index`, `page` and `count`; and keys the app gave the component, such as
 *   `row`, `option` and `destination`.
 */
@Immutable
public data class PantrixUiEvent(
    public val component: String,
    public val action: String,
    public val testTag: String?,
    public val screen: String?,
    public val props: Map<String, String> = emptyMap()
)

/**
 * Sink for [PantrixUiEvent].
 *
 * Defaults to a no-op, so the cost of components emitting events unconditionally is one virtual
 * call into an empty body. Products wire their own SDK in through `PantrixTheme(analytics = ...)`;
 * Pantrix itself depends on no analytics vendor.
 *
 * A component built on a Pantrix control, as a field of dates on two text fields, hears that control's events
 * beside its own, and one press is counted twice. It gives the control a sink of its own with
 * [LocalPantrixAnalytics], which drops what the component reports itself and hands the rest on under the
 * component's name: `PantrixPageSize` does so with the select it is built on.
 */
@Immutable
public fun interface PantrixAnalytics {
    /**
     * Called with each [event] a component emits, as it happens, on the UI thread. A sink hands the event on and
     * returns: what takes time, sending above all, is done off this thread.
     */
    public fun track(event: PantrixUiEvent)

    /** Holds [NoOp], the sink that drops every event. */
    public companion object {
        /** The sink that drops every event: where a theme reports to unless it is given one. */
        public val NoOp: PantrixAnalytics = PantrixAnalytics { }
    }
}

/**
 * Where the components here report their events: `PantrixTheme(analytics = …)`. An app's own code reads it to report
 * its own events to the same place.
 */
public val LocalPantrixAnalytics: ProvidableCompositionLocal<PantrixAnalytics> =
    staticCompositionLocalOf { PantrixAnalytics.NoOp }
