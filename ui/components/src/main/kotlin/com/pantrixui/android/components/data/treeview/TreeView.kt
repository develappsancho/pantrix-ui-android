package com.pantrixui.android.components.data.treeview

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.data.common.NodeTreeShape
import com.pantrixui.android.components.data.common.TreeChoice
import com.pantrixui.android.components.data.common.TreeLook
import com.pantrixui.android.components.data.common.TreeRowView
import com.pantrixui.android.components.data.common.TreeScene
import com.pantrixui.android.components.data.common.TreeWalk
import com.pantrixui.android.components.data.common.checkStates
import com.pantrixui.android.components.data.common.guideUnder
import com.pantrixui.android.components.data.common.rememberTreeActs
import com.pantrixui.android.components.data.common.treeShape
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp

/**
 * A hierarchy whose branches open and close: folders and files, categories, a document's headings.
 *
 * Which branches are open is the caller's state, as an accordion's sections are: give [expanded] and act on
 * [onExpandedChange]. So is which rows are chosen: give [selected] and act on [onSelectionChange]. That is what lets a
 * screen open the branch a link points at, keep the tree as it was left across a rotation, or close it all from a
 * button of its own.
 *
 * **Choosing.** With [TreeSelection.None] a press on a row opens its branch or closes it. With [TreeSelection.Single]
 * a press chooses the row, and with [TreeSelection.Checkbox] it checks the row's checkbox; the twisty at the row's
 * start is then a press of its own that opens and closes the branch. A branch's checkbox checks everything under it
 * that can be checked, or where all of that is checked, clears it; a branch whose children are not all checked shows
 * a dash, and one all of whose children are is checked itself. What [onSelectionChange] is given in that mode is
 * every node that is checked, branches and all. A node that is not `enabled` cannot be chosen or checked, and its
 * branch still opens and closes.
 *
 * **Loading a level at a time.** A node whose `hasChildren` is true and whose `children` are still empty has a
 * twisty, and opening it is what tells the caller to load them. While its key is in [loading], a spinner stands in its
 * twisty's place.
 *
 * **Filtering.** While [filter] holds more than spaces, the tree shows the nodes whose labels hold it, in the theme's
 * language, with the letters that hold it marked, and the branches they stand in, which open while the filter is
 * given: the reader may close one again. Under a node that holds it the tree shows everything, as its own branches
 * are open. A tree in which nothing holds it shows no row; what to say then is the caller's.
 *
 * **With the keyboard** the tree is one stop for Tab, the row the focus was on last, or else the chosen one or the
 * first. The arrows down and up go from row to row, Home and End to the first and the last; the arrow that points
 * away from where lines start opens a branch, and on an open one goes to its first child, and the other closes an
 * open branch, and on any other row goes to the branch it stands in. A letter goes to the next row whose label starts
 * with it, and `*` opens every branch beside the row. Enter and Space press the row, and Shift+Enter runs its action.
 *
 * **To a screen reader** a row is its label, what stands at its end, how many children a closed branch has and how
 * deep the row stands, all in the theme's words. It is offered what pressing it does, to choose it, to check it, or to
 * open or close it, and a branch says whether it is open by that action. The rows are read in the order they stand,
 * whatever their depth does to their bounds.
 *
 * **What a row holds.** A node's [TreeNode.styledLabel] draws its label in styles of its own, the colours of a
 * document's syntax, and the style's [TreeViewStyle.labelRole] sets the labels in another type, the code's. What
 * [trailing] draws stands at each row's end, after the node's own trailing text: a badge, a mark of a value's kind.
 * It is read with the row, which is one thing to a screen reader, and takes no press of its own. What a row does
 * besides being chosen, the link it holds opened, is its [rowAction]: an icon button after all that, which a press
 * runs without choosing the row, Shift+Enter on the row runs from the keyboard, and a screen reader is offered among
 * the row's actions.
 *
 * **Its size.** The tree is as wide as the room it is given and as tall as its open rows, and does not scroll: it
 * stands in a page that does. Every open row is composed, so a tree of many thousands of open rows is a
 * [com.pantrixui.android.components.data.lazytreeview.PantrixLazyTreeView], which composes the rows in view. A
 * branch's children come and go with the theme's motion.
 *
 * ```
 * var open by remember { mutableStateOf(setOf("src")) }
 * var chosen by remember { mutableStateOf(emptySet<String>()) }
 * PantrixTreeView(
 *     nodes = files,
 *     expanded = open,
 *     onExpandedChange = { open = it },
 *     selection = TreeSelection.Single,
 *     selected = chosen,
 *     onSelectionChange = { chosen = it },
 *     tagKey = "files"
 * )
 * ```
 *
 * @param nodes the nodes at the top of the tree, in the order they are shown. No two nodes of the tree have one key.
 * @param expanded the keys of the branches that are open.
 * @param onExpandedChange called with the keys that are to be open after a branch was opened or closed. The tree
 *   changes nothing by itself.
 * @param modifier the tree's modifier. The tree is as wide as the room it is given and as tall as its open rows.
 * @param selection how rows are chosen: not at all, one at a time, or by checkboxes.
 * @param selected the keys of the chosen rows, or of the checked ones.
 * @param onSelectionChange called with the keys that are to be chosen, or checked, after a press. `null` leaves the
 *   rows as [selected] has them, and a press on a row opens its branch or closes it.
 * @param loading the keys of the branches whose children are being loaded: a spinner stands in their twisty's place.
 * @param filter what the rows' labels are to hold for the rows to be shown, or nothing for all of them.
 * @param guides whether a faint line runs down from each open branch's twisty along what it holds.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this tree's own colours, where they are not the theme's: the ones set here, with the theme's for the
 *   rest.
 * @param trailing what each row draws at its end for its node, after the node's own trailing text, or null for
 *   nothing.
 * @param rowAction what the row of a node does besides being chosen, or null for a row that does nothing more: an
 *   icon button at its end, tagged `TreeView_<tagKey>.Action_<key>`.
 * @param tagKey the tree's automation key: the tree is `TreeView_<tagKey>`, a row in it `TreeView_<tagKey>.Node_<key>`
 *   and its twisty `TreeView_<tagKey>.Twisty_<key>`. What a press does is reported as a `TreeView` event: `expand`,
 *   `collapse`, `select`, `check`, `uncheck`, and `action` for a row's action, with the node's key.
 */
@PantrixComponent(
    name = "TreeView",
    category = "data",
    description = "A hierarchy whose branches open and close: rows chosen one at a time or by checkboxes, " +
        "branches loaded when they open, a filter that keeps what holds it.",
    keywords = ["file tree", "hierarchy", "nested list", "folder tree", "outline", "expandable list"]
)
@PantrixExample(
    title = "Folders and files, one chosen",
    code = """
var open by remember { mutableStateOf(setOf("src")) }
var chosen by remember { mutableStateOf(emptySet<String>()) }
PantrixTreeView(
    nodes = listOf(
        TreeNode(
            key = "src",
            label = "src",
            icon = PantrixIcons.Folder,
            children = listOf(TreeNode(key = "src/App.kt", label = "App.kt", trailing = "4 KB"))
        )
    ),
    expanded = open,
    onExpandedChange = { open = it },
    selection = TreeSelection.Single,
    selected = chosen,
    onSelectionChange = { chosen = it },
    tagKey = "files"
)
"""
)
@PantrixExample(
    title = "Checkboxes, and a filter",
    code = """
PantrixTreeView(
    nodes = permissions,
    expanded = open,
    onExpandedChange = { open = it },
    selection = TreeSelection.Checkbox,
    selected = granted,
    onSelectionChange = { granted = it },
    filter = query,
    guides = true,
    tagKey = "permissions"
)
"""
)
@Composable
public fun PantrixTreeView(
    nodes: List<TreeNode>,
    expanded: Set<String>,
    onExpandedChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    selection: TreeSelection = TreeSelection.None,
    selected: Set<String> = emptySet(),
    onSelectionChange: ((Set<String>) -> Unit)? = null,
    loading: Set<String> = emptySet(),
    filter: String = "",
    guides: Boolean = false,
    style: TreeViewStyle? = null,
    colors: TreeViewColors? = null,
    trailing: (@Composable RowScope.(TreeNode) -> Unit)? = null,
    rowAction: ((TreeNode) -> TreeRowAction?)? = null,
    tagKey: String? = null
) {
    @SuppressLint("RememberReturnType") // What is kept is that the keys were checked: once for each list of nodes.
    remember(nodes) { requireOneKeyEach(nodes) }
    val resolved = PantrixTheme.style(TreeViewStyle, style)
    val paint = colors.orTheme()
    val tag = rememberPantrixTestTag(COMPONENT, tagKey = tagKey)
    val language = PantrixTheme.locale.language
    // What the reader closed of what a filter opened, kept while the filter is the same.
    val closed = remember(filter) { mutableStateSetOf<String>() }
    val shut = closed.toSet()
    val shape = remember(nodes, expanded, filter, shut, language) { treeShape(nodes, expanded, filter, shut, language) }
    val checks = if (selection == TreeSelection.Checkbox) {
        remember(nodes, selected) { checkStates(nodes, selected) }
    } else {
        emptyMap()
    }
    val walk = remember { TreeWalk() }
    val acts =
        rememberTreeActs(COMPONENT, nodes, expanded, onExpandedChange, selection, selected, onSelectionChange, tag)
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val look = TreeLook(
        resolved,
        paint,
        tag,
        tagKey,
        guides,
        rtl,
        language,
        trailing,
        rowAction,
        resolved.iconSize.toDp()
    )
    val tree = TreeScene(shape, look, TreeChoice(selection, selected, checks), loading, walk, acts, closed)
    Column(
        modifier = modifier
            .pantrixTestTag(tag)
            .checkContrast(COMPONENT) { paint.contrastPairs() }
            .fillMaxWidth()
            .background(paint.container)
            // One thing to walk through: a screen reader reads the rows in the order they stand, whatever their depth
            // does to their bounds.
            .semantics { isTraversalGroup = true }
    ) {
        Branch(shape.roots, depth = 0, tree, shape)
    }
}

/**
 * The nodes of [nodes] one under another, at [depth], each with its open branch's children under it as [shape] shows
 * them.
 */
@Composable
private fun Branch(
    nodes: List<TreeNode>,
    depth: Int,
    tree: TreeScene,
    shape: NodeTreeShape
) {
    val motion = PantrixTheme.motion
    val millis = motion.duration(motion.normal)
    val easing = motion.standardEasing.curve
    nodes.forEach { node ->
        // By its key and not by its place: a row keeps how far its twisty has turned where the list changes.
        key(node.key) {
            TreeRowView(node, depth, tree)
            if (node.hasChildren) {
                AnimatedVisibility(
                    visible = node.key in tree.shape.open,
                    enter = expandVertically(tween(millis, easing = easing)) + fadeIn(tween(millis, easing = easing)),
                    exit = shrinkVertically(tween(millis, easing = easing)) + fadeOut(tween(millis, easing = easing))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().guideUnder(depth, tree.look)) {
                        Branch(shape.childrenOf(node), depth + 1, tree, shape)
                    }
                }
            }
        }
    }
}

/** What the tree is called in its tags, its events and its findings. */
private const val COMPONENT = "TreeView"
