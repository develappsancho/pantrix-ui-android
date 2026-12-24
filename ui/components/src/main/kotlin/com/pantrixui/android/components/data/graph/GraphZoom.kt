package com.pantrixui.android.components.data.graph

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponentPart
import com.pantrixui.android.components.elements.button.ButtonSize
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.components.elements.iconbutton.laidOutAsItsIcon
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.TestScope
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.style.toShape

/**
 * The buttons that look at a [PantrixGraph] from further off, closer, and at all of it, with how close it is looked
 * at between them, for a screen's own toolbar: the graph's [state] is the one they share. A graph draws the same
 * row in a corner of its own unless its call turns that off.
 *
 * ```
 * val graph = rememberGraphState()
 * Row { PantrixGraphZoom(state = graph, tagKey = "document") }
 * PantrixGraph(nodes = cards, links = links, state = graph, zoomButtons = false) { node -> Card(node) }
 * ```
 *
 * A button that has nothing to do, as the one that looks closer has at the closest the state allows, is drawn faint
 * and does nothing. The percentage is written as the theme's language writes one.
 *
 * @param state the state of the graph the buttons move.
 * @param modifier the row's modifier.
 * @param tagKey the row's automation key: it is `GraphZoom_<tagKey>`, and its buttons stand in `TestScope(tagKey)`,
 *   `IconButton_zoom_out`, `IconButton_zoom_in` and `IconButton_fit`, reported as icon buttons are.
 */
@PantrixComponentPart(of = "Graph")
@Composable
public fun PantrixGraphZoom(
    state: GraphState,
    modifier: Modifier = Modifier,
    tagKey: String? = null
) {
    GraphZoomRow(state, modifier, tagKey, button = Modifier)
}

/** [PantrixGraphZoom], with [button] on each of its buttons. */
@Composable
private fun GraphZoomRow(
    state: GraphState,
    modifier: Modifier,
    tagKey: String?,
    button: Modifier
) {
    val strings = PantrixTheme.strings
    Row(
        modifier = modifier
            .pantrixTestTag(rememberPantrixTestTag(COMPONENT, tagKey))
            .semantics { isTraversalGroup = true },
        horizontalArrangement = Arrangement.spacedBy(GAP),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Scoped(tagKey) {
            PantrixIconButton(
                imageVector = PantrixIcons.ZoomOut,
                contentDescription = strings.zoomOut,
                onClick = state::zoomOut,
                modifier = button,
                size = ButtonSize.Small,
                enabled = state.canZoomOut,
                tagKey = "zoom_out"
            )
            PantrixText(
                text = strings.percent(state.zoom),
                modifier = Modifier.widthIn(min = PERCENT_WIDTH),
                style = PantrixTheme.typography.footnote,
                color = PantrixTheme.colors.textSecondary,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            PantrixIconButton(
                imageVector = PantrixIcons.ZoomIn,
                contentDescription = strings.zoomIn,
                onClick = state::zoomIn,
                modifier = button,
                size = ButtonSize.Small,
                enabled = state.canZoomIn,
                tagKey = "zoom_in"
            )
            PantrixIconButton(
                imageVector = PantrixIcons.FitScreen,
                contentDescription = strings.fitToView,
                onClick = state::fit,
                modifier = button,
                size = ButtonSize.Small,
                tagKey = "fit"
            )
        }
    }
}

/**
 * The graph's own zoom buttons, on a card of their own in its corner. They stand closer than a screen's own would, so
 * that the card covers less of the graph: what is round each still takes a finger.
 */
@Composable
internal fun CornerZoom(
    state: GraphState,
    look: GraphLook
) {
    val shape = look.style.shape.toShape()
    Box(
        modifier = Modifier
            .shadow(look.style.elevation, shape, clip = false)
            .clip(shape)
            .background(look.paint.node)
            .border(look.style.borderWidth, look.paint.border, shape)
            .padding(ZOOM_ROW_PADDING)
    ) {
        GraphZoomRow(
            state = state,
            modifier = Modifier,
            tagKey = look.tagKey,
            button = Modifier.laidOutAsItsIcon(CORNER_BUTTON)
        )
    }
}

/** [content] in `TestScope(tagKey)`, or as it is where there is no key. */
@Composable
private fun Scoped(
    tagKey: String?,
    content: @Composable () -> Unit
) {
    if (tagKey == null) content() else TestScope(tagKey, content)
}

private const val COMPONENT = "GraphZoom"

/** The room between the buttons, and the least width of the percentage, which keeps the row still as it changes. */
private val GAP = 2.dp
private val PERCENT_WIDTH = 40.dp

/** How large each of the graph's own zoom buttons is laid out, on every side. */
private val CORNER_BUTTON = 32.dp

/** The room around the graph's own zoom buttons, on their card. */
private val ZOOM_ROW_PADDING = 4.dp
