package com.pantrixui.android.samples.analytics

import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import kotlin.time.Instant

/**
 * Which of the screen's events the analytics product hears under a name of its own, and which of their values go with
 * them: the app's tracking plan, written in one place and read by [ProductAnalytics].
 *
 * A Pantrix event the plan names, by its component's automation tag and its action, becomes the product event of the
 * plan's name, with only the values the plan keeps. Any other becomes the one [GENERIC_EVENT], which tells the
 * component, the action, the screen and the tag, and of the event's values only Pantrix's own words and numbers
 * ([PANTRIX_VALUES]).
 *
 * Two things never reach the product unless the plan says so:
 * - **A key the app gave a component**, as a table's `row` or a select's `option`: it may be personal data, and an
 *   event keeps it only where the plan says it is not ([PlannedEvent.notPersonal]).
 * - **The tag of a call site**, as `Button#1k3z9`: it changes with the code around the component, so no plan names it,
 *   and the generic event leaves it out. A component the product counts is given a `tagKey`.
 *
 * @param events the plan's events; no two are told by the same tag and action.
 */
class TrackingPlan(private val events: List<PlannedEvent>) {
    private val byTagAndAction = events.associateBy { it.tag to it.action }

    init {
        require(byTagAndAction.size == events.size) { "two planned events are told by one tag and action" }
        events.forEach { planned ->
            require(CALL_SITE !in planned.tag) { "${planned.name} is told by the tag of a call site, which changes" }
            val foreign = planned.keep - PANTRIX_VALUES
            require(foreign.isEmpty()) {
                "${planned.name} keeps $foreign as Pantrix's own values, and they are not: an app's key is kept with " +
                    "notPersonal, where the plan says it is no personal data"
            }
        }
    }

    /** The product event [event] becomes, as it happened at [at]. */
    fun productEventOf(
        event: PantrixUiEvent,
        at: Instant
    ): ProductEvent {
        val planned = event.testTag?.let { byTagAndAction[it to event.action] }
        return if (planned != null) {
            ProductEvent(planned.name, event.props.filterKeys { it in planned.keep || it in planned.notPersonal }, at)
        } else {
            ProductEvent(GENERIC_EVENT, genericPropertiesOf(event), at)
        }
    }

    /** What the generic event tells of [event]: who and what, and of its values only Pantrix's own. */
    private fun genericPropertiesOf(event: PantrixUiEvent): Map<String, String> = buildMap {
        put(COMPONENT, event.component)
        put(ACTION, event.action)
        event.screen?.let { put(SCREEN, it) }
        event.testTag?.takeUnless { CALL_SITE in it }?.let { put(TAG, it) }
        putAll(event.props.filterKeys { it in PANTRIX_VALUES })
    }

    private companion object {
        const val COMPONENT = "ui_component"
        const val ACTION = "ui_action"
        const val SCREEN = "ui_screen"
        const val TAG = "ui_tag"

        /** What a tag built from a call site has, and one built from a key never has. */
        const val CALL_SITE = "#"
    }
}

/**
 * One event of the [TrackingPlan].
 *
 * @property tag the automation tag of the component it is told by, as `pantrixTestTagOf` builds it:
 *   `Checkout.Button_pay`.
 * @property action what the component reports, as `click`.
 * @property name the product's name for the event, as `checkout_pay_tapped`.
 * @property keep Pantrix's own words and numbers the event keeps, as `variant` or `via`: each one of [PANTRIX_VALUES].
 * @property notPersonal the app's own keys the event keeps, as a segment's `segment`: keys the plan says are no
 *   personal data.
 */
class PlannedEvent(
    val tag: String,
    val action: String,
    val name: String,
    val keep: Set<String> = emptySet(),
    val notPersonal: Set<String> = emptySet()
)

/** The name every event the plan does not name goes by. */
const val GENERIC_EVENT = "ui_interaction"

/**
 * The values of Pantrix's events that are its own words and numbers, whatever the app: what a generic event keeps.
 * The app's own keys are not here, as a table's `row`, a select's `option`, a tree's `node`, a chart's `series`; nor is
 * `page`, which is a pager's number but a breadcrumb's key. docs/guide/analytics/ANALYTICS_GUIDE.md lists which
 * component reports which.
 */
val PANTRIX_VALUES: Set<String> = setOf(
    "action",
    "block",
    "cell",
    "checked",
    "collapsed",
    "copied",
    "count",
    "destructive",
    "direction",
    "duration",
    "external",
    "folded",
    "format",
    "index",
    "level",
    "lines",
    "part",
    "rejected",
    "reselected",
    "revealed",
    "rows",
    "selected",
    "shown",
    "size",
    "state",
    "to",
    "tone",
    "variant",
    "via"
)
