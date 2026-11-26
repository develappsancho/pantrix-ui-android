package com.pantrixui.android.components.data.treeview

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import com.pantrixui.android.components.data.lazytreeview.PantrixLazyTreeView

/**
 * What a row of a [PantrixTreeView] or a [PantrixLazyTreeView] does besides being chosen, for the node it is given:
 * open the link a value holds, show a file in its folder. The tree draws it as an icon button at the row's end, after
 * what stands there.
 *
 * - **A press.** A finger or a pointer on the button runs [onClick] and does not choose the row.
 * - **A keyboard.** Shift+Enter on the row that has the focus runs it: the tree stays one stop for Tab, and the arrows
 *   walk its rows as before.
 * - **A screen reader.** The row offers it as one of its actions, under [label]; the button is not read apart from
 *   the row.
 *
 * ```
 * PantrixLazyTreeView(
 *     nodes = document,
 *     expanded = open,
 *     onExpandedChange = { open = it },
 *     rowAction = { node ->
 *         links[node.key]?.let { address -> TreeRowAction(PantrixIcons.ExternalLink, "Open link") { open(address) } }
 *     }
 * )
 * ```
 *
 * @property icon What the button draws.
 * @property label What the action is called: the button's name, and the action a screen reader offers on the row.
 * @property onClick What the action does.
 */
@Immutable
public class TreeRowAction(
    public val icon: ImageVector,
    public val label: String,
    public val onClick: () -> Unit
)
