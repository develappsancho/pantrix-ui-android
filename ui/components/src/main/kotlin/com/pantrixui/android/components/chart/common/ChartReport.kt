package com.pantrixui.android.components.chart.common

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import com.pantrixui.android.foundation.analytics.PantrixAnalytics
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * Reports what a reader does to a chart: a press on a value, and a press on a legend's entry, each by the key of
 * what was pressed and nothing of the values; and a press of a key or of a button that looks closer at the chart,
 * further off, or along it.
 *
 * @property component The name the chart is reported under.
 * @property what What a key is the key of in a report: a series of a chart with axes, a slice of a pie.
 */
@Stable
internal class ChartReport(
    private val analytics: PantrixAnalytics,
    private val tag: String?,
    private val screen: String?,
    private val component: String,
    private val what: String
) {
    fun selected(key: String) {
        analytics.track(PantrixUiEvent(component, "select", tag, screen, mapOf(what to key)))
    }

    fun toggled(
        key: String,
        shown: Boolean
    ) {
        val told = mapOf(what to key, "shown" to "$shown")
        analytics.track(PantrixUiEvent(component, "toggle", tag, screen, told))
    }

    /** The chart was taken out as a file of the kind [format], told by the file's ending. */
    fun exported(format: String) {
        analytics.track(PantrixUiEvent(component, "export", tag, screen, mapOf("format" to format)))
    }

    /** A key or a button changed the part in view: [to] says which way, one of the `ZOOMED_` words. */
    fun zoomed(to: String) {
        analytics.track(PantrixUiEvent(component, "zoom", tag, screen, mapOf("to" to to)))
    }
}

/** Closer. */
internal const val ZOOMED_IN = "in"

/** Further off. */
internal const val ZOOMED_OUT = "out"

/** All the places again. */
internal const val ZOOMED_ALL = "all"

/** Along the places, towards the first. */
internal const val ZOOMED_BACK = "back"

/** Along the places, towards the last. */
internal const val ZOOMED_ON = "on"

/** The report of the chart tagged [tag], which is reported as [component] and tells its keys as [what]. */
@Composable
internal fun rememberChartReport(
    tag: String?,
    component: String = "Chart",
    what: String = "series"
): ChartReport {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    return remember(analytics, tag, screen, component, what) { ChartReport(analytics, tag, screen, component, what) }
}
