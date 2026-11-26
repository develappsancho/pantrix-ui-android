package com.pantrixui.android.components.data.graph

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.text.TextStyle
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * How a graph is drawn, as its call and the theme resolve it.
 *
 * @property style The graph's style, the theme's under the call's.
 * @property paint Its colours, the theme's where the call sets none.
 * @property tag The graph's automation tag.
 * @property tagKey The automation key it was given, which its cards' tags are made under.
 * @property direction Which way it goes from a node to its children.
 * @property rtl Whether it is laid out from the right.
 * @property labelType The type a link's label is written in.
 */
internal data class GraphLook(
    val style: GraphStyle,
    val paint: GraphColors,
    val tag: String?,
    val tagKey: String?,
    val direction: GraphDirection,
    val rtl: Boolean,
    val labelType: TextStyle
)

/**
 * What choosing a card and opening or closing one do: the caller's own, reported first, and the card a change came
 * from, which the graph keeps where it is on the screen while the cards move to their new places.
 *
 * @property canChoose Whether a card can be chosen: the caller listens for it.
 * @property folds Whether a card can be closed: the caller holds which are open and listens for a change.
 */
@Stable
internal class GraphActs(
    val canChoose: Boolean,
    val folds: Boolean,
    private val chosen: () -> String?,
    private val choosing: () -> ((String) -> Unit)?,
    private val open: () -> Set<String>?,
    private val opening: () -> ((Set<String>) -> Unit)?,
    val report: (action: String, values: Map<String, String>) -> Unit
) {
    /** The card the last change of what is open came from, to keep where it is on the screen. */
    var anchor: String? = null

    /** Chooses the card of [key], where it is not the chosen one already. */
    fun choose(key: String) {
        val pick = choosing() ?: return
        if (key == chosen()) return
        report(SELECT, mapOf(NODE to key))
        pick(key)
    }

    /** Closes the card of [key] where it is open, and opens it where it is closed. */
    fun toggle(key: String) {
        val open = open() ?: return
        val change = opening() ?: return
        val closing = key in open
        report(if (closing) COLLAPSE else EXPAND, mapOf(NODE to key))
        anchor = key
        change(if (closing) open - key else open + key)
    }

    /** Reports a zoom the keys asked for: [to] is `in`, `out` or `fit`. */
    fun zoomed(to: String) {
        report(ZOOM, mapOf(TO to to))
    }

    companion object {
        const val SELECT = "select"
        const val EXPAND = "expand"
        const val COLLAPSE = "collapse"
        const val ZOOM = "zoom"
        const val NODE = "node"
        const val TO = "to"
        const val ZOOMED_IN = "in"
        const val ZOOMED_OUT = "out"
        const val ZOOMED_FIT = "fit"
    }
}

/** The acts of a graph that calls itself [component], tagged [tag], with what its call holds as it is now. */
@Composable
internal fun rememberGraphActs(
    component: String,
    tag: String?,
    selectedKey: String?,
    onSelect: ((String) -> Unit)?,
    expanded: Set<String>?,
    onExpandedChange: ((Set<String>) -> Unit)?
): GraphActs {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val chosen by rememberUpdatedState(selectedKey)
    val choose by rememberUpdatedState(onSelect)
    val open by rememberUpdatedState(expanded)
    val change by rememberUpdatedState(onExpandedChange)
    val canChoose = onSelect != null
    val folds = expanded != null && onExpandedChange != null
    return remember(component, analytics, screen, tag, canChoose, folds) {
        GraphActs(
            canChoose = canChoose,
            folds = folds,
            chosen = { chosen },
            choosing = { choose },
            open = { open },
            opening = { change },
            report = { action, values -> analytics.track(PantrixUiEvent(component, action, tag, screen, values)) }
        )
    }
}
