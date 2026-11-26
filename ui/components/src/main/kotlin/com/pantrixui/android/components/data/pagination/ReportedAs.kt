package com.pantrixui.android.components.data.pagination

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import com.pantrixui.android.foundation.analytics.LocalPantrixAnalytics
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Draws [control] with what it reports taken as [component]'s own.
 *
 * A component that is built on another control is one thing to whoever uses it, and one press on it is one event.
 * The control inside reports as it does anywhere, under its own name and tag: heard beside what the component
 * reports, one choice is counted twice, once as a select's and once as a page size's. Here the control's reports
 * reach the app as [component]'s, with [tag] for a tag, and its report of [itself], the action the component
 * reports, is dropped: the component says that one, with what it knows of it.
 *
 * @param component the name the reports carry: the component's, as `PageSize`.
 * @param tag the component's own tag, which the reports carry in place of the control's.
 * @param itself the action the component reports by itself, as `select`.
 * @param control the control the component is built on.
 */
@Composable
internal fun ReportedAs(
    component: String,
    tag: String?,
    itself: String,
    control: @Composable () -> Unit
) {
    val analytics = PantrixTheme.analytics
    val taken = remember(analytics, component, tag, itself) {
        PantrixAnalytics { event ->
            if (event.action != itself) analytics.track(event.copy(component = component, testTag = tag))
        }
    }
    CompositionLocalProvider(LocalPantrixAnalytics provides taken, content = control)
}
