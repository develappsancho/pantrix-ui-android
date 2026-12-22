package com.pantrixui.android.components.data.common

import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.components.data.treeview.TreeNode
import com.pantrixui.android.components.data.treeview.TreeRowAction
import com.pantrixui.android.components.data.treeview.TreeSelection
import com.pantrixui.android.components.data.treeview.TreeViewPaint
import com.pantrixui.android.components.data.treeview.TreeViewStyle
import com.pantrixui.android.foundation.analytics.PantrixUiEvent
import com.pantrixui.android.foundation.primitives.thenIf
import com.pantrixui.android.foundation.testing.LocalTestScope
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * How a tree chooses: the way, what is chosen or checked, and how each node's checkbox shows.
 *
 * @property checks How each node's checkbox shows, by its key, where the tree has checkboxes.
 */
@Immutable
internal class TreeChoice(
    val selection: TreeSelection,
    val selected: Set<String>,
    val checks: Map<String, ToggleableState>
)

/**
 * Everything a row of a tree is drawn and pressed by: the tree as it is shown, how it looks, how it chooses, what is
 * loading, where the focus is, and what a press asks of the caller.
 *
 * @property closed What the reader closed of what the filter opened.
 * @property stopFor Says which row Tab comes to, as the focus asks: what a tree that scrolls has in view decides it.
 */
@Stable
internal class TreeScene(
    val shape: TreeShape,
    val look: TreeLook,
    val choice: TreeChoice,
    val loading: Set<String>,
    val walk: TreeWalk,
    val acts: TreeActs,
    val closed: MutableSet<String>,
    private val stopFor: () -> String? = { shape.stopFor(walk.stopped, choice.selected) }
) {
    val selection: TreeSelection get() = choice.selection
    val selected: Set<String> get() = choice.selected
    val checks: Map<String, ToggleableState> get() = choice.checks
    val language: String get() = look.language

    /** The key of the row Tab comes to, read when the focus asks for it. */
    val stop: String? get() = stopFor()

    /** Whether a press on a row chooses it or checks it, and the twisty is the press that opens it. */
    val chooses: Boolean get() = selection != TreeSelection.None && acts.canChoose

    /**
     * Opens the branches of [keys], or closes them where not [open], and reports each that changes. A branch that a
     * filter opened closes for the reader alone while the filter is the same, and opens again by being let go of; the
     * caller is asked for the rest.
     */
    fun setOpen(
        keys: List<String>,
        open: Boolean
    ) {
        val changing = keys.filter { (it in shape.open) != open }
        changing.forEach { acts.report(if (open) "expand" else "collapse", it) }
        val expanded = acts.expanded()
        if (open) {
            closed.removeAll(changing.toSet())
            val more = changing.filter { it !in shape.forced && it !in expanded }
            if (more.isNotEmpty()) acts.change(expanded + more)
        } else {
            closed.addAll(changing.filter { it in shape.forced })
            val less = changing.filter { it in expanded }
            if (less.isNotEmpty()) acts.change(expanded - less.toSet())
        }
    }

    /** Opens the branch of [node] where it is closed, and closes it where it is open. */
    fun toggle(node: TreeNode) {
        setOpen(listOf(node.key), open = node.key !in shape.open)
    }
}

/**
 * What every row of a tree is drawn with.
 *
 * @property rtl Whether the tree is laid out from the right: its twisty then points left while closed.
 * @property language The theme's language, which a filter and a typed letter are folded in.
 * @property trailing What the caller draws at each row's end, after the node's own trailing text, or null for nothing.
 * @property rowAction What the row of a node does besides being chosen, drawn after all that, or null for nothing.
 */
@Stable
@Suppress("LongParameterList") // What every row of a tree looks like and holds, set once for all of them.
internal class TreeLook(
    val style: TreeViewStyle,
    val paint: TreeViewPaint,
    val tag: String?,
    val tagKey: String?,
    val guides: Boolean,
    val rtl: Boolean,
    val language: String,
    val trailing: (@Composable RowScope.(TreeNode) -> Unit)? = null,
    val rowAction: ((TreeNode) -> TreeRowAction?)? = null,
    val iconSize: Dp = Dp.Unspecified
)

/**
 * Where a tree that lays its rows out a branch at a time draws its guides: a faint line down from the twisty of the
 * branch at [depth], along what it holds, at the side lines start at.
 */
internal fun Modifier.guideUnder(
    depth: Int,
    look: TreeLook
): Modifier = thenIf(look.guides) { drawBehind { guideAt(depth, look) } }

/**
 * Where a tree that lays its rows out one by one draws its guides: on the row at [depth], the line of every branch it
 * stands in, which run on through the rows under it as one line.
 */
internal fun Modifier.guidesBeside(
    depth: Int,
    look: TreeLook
): Modifier = thenIf(look.guides && depth > 0) { drawBehind { repeat(depth) { guideAt(it, look) } } }

/** The guide of the branch at [depth], down all this height, under the middle of its twisty. */
private fun DrawScope.guideAt(
    depth: Int,
    look: TreeLook
) {
    val style = look.style
    val width = style.guideWidth.toPx()
    if (width > 0f) {
        val x = (style.horizontalPadding + style.indent * depth + look.iconSize / 2).toPx()
        val at = if (layoutDirection == LayoutDirection.Rtl) size.width - x else x
        drawLine(look.paint.guide, Offset(at, 0f), Offset(at, size.height), width)
    }
}

/**
 * What a press on a tree asks of its caller: which branches are to be open, and which rows chosen or checked.
 *
 * @property canChoose Whether the caller takes a choice at all.
 * @property report Tells the theme's analytics what was done to the node of a key.
 * @property expanded The keys of the branches the caller has open now.
 * @property change Asks the caller to have these branches open.
 * @property choose Chooses a row, or checks it or clears it, and reports it.
 */
@Stable
internal class TreeActs(
    val canChoose: Boolean,
    val report: (action: String, key: String) -> Unit,
    val expanded: () -> Set<String>,
    val change: (Set<String>) -> Unit,
    val choose: (TreeNode) -> Unit
)

/**
 * The acts of a tree reported as [component]'s. They read what is open and chosen now and call what the caller asks
 * for now: a row is not built again when either changes.
 */
@Composable
@Suppress("LongParameterList") // What the caller gave of the tree's state and its callbacks, the tree's name and tag.
internal fun rememberTreeActs(
    component: String,
    nodes: List<TreeNode>,
    expanded: Set<String>,
    onExpandedChange: (Set<String>) -> Unit,
    selection: TreeSelection,
    selected: Set<String>,
    onSelectionChange: ((Set<String>) -> Unit)?,
    tag: String?
): TreeActs {
    val analytics = PantrixTheme.analytics
    val screen = LocalTestScope.current
    val all by rememberUpdatedState(nodes)
    val open by rememberUpdatedState(expanded)
    val change by rememberUpdatedState(onExpandedChange)
    val mode by rememberUpdatedState(selection)
    val chosen by rememberUpdatedState(selected)
    val choose by rememberUpdatedState(onSelectionChange)

    val canChoose = onSelectionChange != null
    return remember(component, analytics, screen, tag, canChoose) {
        val told: (String, String) -> Unit = { action, key ->
            analytics.track(PantrixUiEvent(component, action, tag, screen, mapOf("node" to key)))
        }
        TreeActs(
            canChoose = canChoose,
            report = told,
            expanded = { open },
            change = { change(it) },
            choose = { node ->
                val pick = choose
                if (pick != null && mode == TreeSelection.Checkbox) {
                    told(if (node.key in checkedIn(all, chosen)) "uncheck" else "check", node.key)
                    pick(checkToggled(node, all, chosen))
                } else if (pick != null && node.key !in chosen) {
                    told("select", node.key)
                    pick(setOf(node.key))
                }
            }
        )
    }
}
