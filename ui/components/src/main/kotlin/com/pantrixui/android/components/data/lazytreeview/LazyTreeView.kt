package com.pantrixui.android.components.data.lazytreeview

import android.annotation.SuppressLint
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.data.common.SourceKnowledge
import com.pantrixui.android.components.data.common.SourcedTreeShape
import com.pantrixui.android.components.data.common.TreeActs
import com.pantrixui.android.components.data.common.TreeChoice
import com.pantrixui.android.components.data.common.TreeLook
import com.pantrixui.android.components.data.common.TreeRowView
import com.pantrixui.android.components.data.common.TreeScene
import com.pantrixui.android.components.data.common.TreeShape
import com.pantrixui.android.components.data.common.TreeWalk
import com.pantrixui.android.components.data.common.checkStates
import com.pantrixui.android.components.data.common.guidesBeside
import com.pantrixui.android.components.data.common.rememberTreeActs
import com.pantrixui.android.components.data.common.reveal
import com.pantrixui.android.components.data.common.treeShape
import com.pantrixui.android.components.data.treeview.TreeNode
import com.pantrixui.android.components.data.treeview.TreeRowAction
import com.pantrixui.android.components.data.treeview.TreeSelection
import com.pantrixui.android.components.data.treeview.TreeViewColors
import com.pantrixui.android.components.data.treeview.TreeViewStyle
import com.pantrixui.android.components.data.treeview.contrastPairs
import com.pantrixui.android.components.data.treeview.orTheme
import com.pantrixui.android.components.data.treeview.requireOneKeyEach
import com.pantrixui.android.components.elements.scrollbar.scrollBar
import com.pantrixui.android.components.elements.scrollbar.scrollBars
import com.pantrixui.android.foundation.diagnostics.checkContrast
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.iconsize.toDp

/**
 * A hierarchy of many rows that scrolls in a room of its own: a document's values, a project's files, an outline of
 * thousands of headings. Only the rows in view are composed: a tree of a hundred thousand open rows composes what the
 * screen shows. A tree of a few dozen rows that stands in a page that scrolls is a
 * [com.pantrixui.android.components.data.treeview.PantrixTreeView].
 *
 * It is the [com.pantrixui.android.components.data.treeview.PantrixTreeView]'s sibling, of the same rows: which
 * branches are open and which rows are chosen are the caller's state ([expanded], [selected]), a press chooses,
 * checks, or opens and closes as the [selection] has it, a branch whose children are still to come shows a spinner
 * while its key is in [loading], and a [filter] shows what holds it, marked, and the branches it stands in. A node's
 * styled label, the style's type for the labels, what [trailing] draws at each row's end and what [rowAction] does
 * there are the same as there.
 *
 * **Scrolling.** [state] holds where the rows are scrolled to: `state.scrollToKey(key)` brings a shown row into view,
 * the one a reader chose in a document's text or a search found. Opened and closed branches come and go with the
 * theme's motion, and the rows under them move up and down with it.
 *
 * **With the keyboard** it is one stop for Tab: the row the focus was on last while it is in view, and else the chosen
 * row in view or the first row in view, for the focus is not sent to a row out of sight. The arrows, Home and End, the
 * letters and `*` walk the rows as in its sibling, and the tree scrolls to the row they reach. Enter and Space press
 * the row, and Shift+Enter runs its action.
 *
 * **To a screen reader** a row is its label, what stands at its end, how many children a closed branch has and how
 * deep it stands, in the theme's words; the tree is a list that scrolls, and its rows are read in the order they
 * stand.
 *
 * **Its size.** The tree is as wide as the room it is given. It is as tall as its open rows up to the room it is given,
 * or as tall as [modifier] makes it, and its rows scroll inside that; it is given a height of its own in a column that
 * scrolls. A scroll bar stands at the end of its rows.
 *
 * ```
 * var open by rememberSaveable { mutableStateOf(setOf("$")) }
 * var chosen by rememberSaveable { mutableStateOf(emptySet<String>()) }
 * val tree = rememberTreeViewState()
 * PantrixLazyTreeView(
 *     nodes = document,
 *     expanded = open,
 *     onExpandedChange = { open = it },
 *     modifier = Modifier.fillMaxSize(),
 *     state = tree,
 *     selection = TreeSelection.Single,
 *     selected = chosen,
 *     onSelectionChange = { chosen = it },
 *     tagKey = "document"
 * )
 * ```
 *
 * @param nodes the nodes at the top of the tree, in the order they are shown. No two nodes of the tree have one key.
 * @param expanded the keys of the branches that are open.
 * @param onExpandedChange called with the keys that are to be open after a branch was opened or closed. The tree
 *   changes nothing by itself.
 * @param modifier the tree's modifier. The tree is as wide as the room it is given; its height is said above.
 * @param state where the rows are scrolled to, for a screen that reads it or brings a row into view.
 * @param selection how rows are chosen: not at all, one at a time, or by checkboxes.
 * @param selected the keys of the chosen rows, or of the checked ones.
 * @param onSelectionChange called with the keys that are to be chosen, or checked, after a press. `null` leaves the
 *   rows as [selected] has them, and a press on a row opens its branch or closes it.
 * @param loading the keys of the branches whose children are being loaded: a spinner stands in their twisty's place.
 * @param filter what the rows' labels are to hold for the rows to be shown, or nothing for all of them.
 * @param guides whether a faint line runs down from each open branch's twisty along what it holds.
 * @param trailing what each row draws at its end for its node, after the node's own trailing text, or null for
 *   nothing. It is read with the row and takes no press of its own.
 * @param rowAction what the row of a node does besides being chosen, or null for a row that does nothing more: an
 *   icon button at its end, which a press runs without choosing the row, tagged `LazyTreeView_<tagKey>.Action_<key>`.
 *   Shift+Enter on the row runs it, and a screen reader is offered it among the row's actions.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this tree's own colours, where they are not the theme's: the ones set here, with the theme's for the
 *   rest.
 * @param tagKey the tree's automation key: the tree is `LazyTreeView_<tagKey>`, a row in it
 *   `LazyTreeView_<tagKey>.Node_<key>` and its twisty `LazyTreeView_<tagKey>.Twisty_<key>`. What a press does is
 *   reported as a `LazyTreeView` event: `expand`, `collapse`, `select`, `check`, `uncheck`, and `action` for a row's
 *   action, with the node's key.
 */
@PantrixComponent(
    name = "LazyTreeView",
    category = "data",
    description = "A hierarchy of many rows that scrolls and composes only the rows in view: a document's values, " +
        "a project's files, brought into view by key.",
    keywords = ["large tree", "lazy tree", "virtualized tree", "document outline", "json tree", "scrolling tree"]
)
@PantrixExample(
    title = "A document's values, the chosen one brought into view",
    code = """
var open by rememberSaveable { mutableStateOf(setOf("$")) }
var chosen by rememberSaveable { mutableStateOf(emptySet<String>()) }
val tree = rememberTreeViewState()
val scope = rememberCoroutineScope()
PantrixLazyTreeView(
    nodes = document,
    expanded = open,
    onExpandedChange = { open = it },
    modifier = Modifier.height(360.dp),
    state = tree,
    selection = TreeSelection.Single,
    selected = chosen,
    onSelectionChange = { chosen = it },
    tagKey = "document"
)
PantrixButton(
    text = "Go to the chosen one",
    onClick = { scope.launch { chosen.firstOrNull()?.let { tree.scrollToKey(it) } } },
    tagKey = "reveal"
)
"""
)
@PantrixExample(
    title = "Keys in the code's type, their values' kinds at the row's end",
    code = """
PantrixLazyTreeView(
    nodes = listOf(
        TreeNode(
            key = "$.name",
            label = "name: \"Ada\"",
            styledLabel = buildAnnotatedString {
                withStyle(SpanStyle(color = PantrixTheme.colors.primary.color)) { append("name") }
                append(": \"Ada\"")
            }
        )
    ),
    expanded = emptySet(),
    onExpandedChange = {},
    modifier = Modifier.height(240.dp),
    style = TreeViewStyle(labelRole = TypeRole.Code),
    trailing = { node -> PantrixTag(text = kindOf(node)) },
    tagKey = "values"
)
"""
)
@Composable
public fun PantrixLazyTreeView(
    nodes: List<TreeNode>,
    expanded: Set<String>,
    onExpandedChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    state: TreeViewState = rememberTreeViewState(),
    selection: TreeSelection = TreeSelection.None,
    selected: Set<String> = emptySet(),
    onSelectionChange: ((Set<String>) -> Unit)? = null,
    loading: Set<String> = emptySet(),
    filter: String = "",
    guides: Boolean = false,
    trailing: (@Composable RowScope.(TreeNode) -> Unit)? = null,
    rowAction: ((TreeNode) -> TreeRowAction?)? = null,
    style: TreeViewStyle? = null,
    colors: TreeViewColors? = null,
    tagKey: String? = null
) {
    @SuppressLint("RememberReturnType") // What is kept is that the keys were checked: once for each list of nodes.
    remember(nodes) { requireOneKeyEach(nodes) }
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
    val acts =
        rememberTreeActs(COMPONENT, nodes, expanded, onExpandedChange, selection, selected, onSelectionChange, tag)
    LazyTree(
        shape,
        closed,
        checks,
        acts,
        modifier,
        state,
        selection,
        selected,
        loading,
        guides,
        trailing,
        style,
        colors,
        rowAction,
        tag,
        tagKey
    )
}

/**
 * A [PantrixLazyTreeView] that takes its nodes from [source] as it shows them, for a tree too large to be given as a
 * list: a document of a hundred thousand values, a disk's folders. Only the counts of the open branches are asked for
 * as the tree lays itself out, and a node only as its row is about to be shown, so that the rows scrolled past are
 * never made, and a branch of a hundred thousand children costs what the rows on the screen do.
 *
 * It does what the tree of [TreeNode]s does, save what would read every node: it has no filter, and it chooses its rows
 * one at a time or not at all, for a checkbox says what stands under a branch. A letter typed on a row looks for a
 * label that starts with it among the next two thousand rows. Where a branch opened in [expanded] stands, and a row
 * [TreeViewState.scrollToKey] brings into view, is known from a row that showed it; else the source is asked by its
 * [TreeSource.indexOf].
 *
 * ```
 * val values = remember(document) { ValuesSource(document) }
 * var open by rememberSaveable { mutableStateOf(setOf("$")) }
 * PantrixLazyTreeView(
 *     source = values,
 *     expanded = open,
 *     onExpandedChange = { open = it },
 *     modifier = Modifier.fillMaxSize(),
 *     tagKey = "document"
 * )
 * ```
 *
 * @param source what the tree takes its nodes from. Another source, one not equal to this one, is a tree laid out
 *   afresh: what changes in the nodes is given as another source.
 * @param expanded the keys of the branches that are open.
 * @param onExpandedChange called with the keys that are to be open after a branch was opened or closed. The tree
 *   changes nothing by itself.
 * @param modifier the tree's modifier. The tree is as wide as the room it is given; it is as tall as its open rows up
 *   to the room it is given, or as tall as this makes it.
 * @param state where the rows are scrolled to, for a screen that reads it or brings a row into view.
 * @param selection how rows are chosen: not at all, or one at a time. [TreeSelection.Checkbox] is refused.
 * @param selected the keys of the chosen rows.
 * @param onSelectionChange called with the keys that are to be chosen after a press. `null` leaves the rows as
 *   [selected] has them, and a press on a row opens its branch or closes it.
 * @param loading the keys of the branches whose children are being loaded: a spinner stands in their twisty's place.
 * @param guides whether a faint line runs down from each open branch's twisty along what it holds.
 * @param trailing what each row draws at its end for its node, after the node's own trailing text, or null for
 *   nothing. It is read with the row and takes no press of its own.
 * @param rowAction what the row of a node does besides being chosen, or null for a row that does nothing more: an
 *   icon button at its end, as in the tree of nodes.
 * @param style this call's own style: over every enclosing one and under the density. Only the fields it sets
 *   change.
 * @param colors this tree's own colours, where they are not the theme's: the ones set here, with the theme's for the
 *   rest.
 * @param tagKey the tree's automation key: the tree is `LazyTreeView_<tagKey>`, a row in it
 *   `LazyTreeView_<tagKey>.Node_<key>` and its twisty `LazyTreeView_<tagKey>.Twisty_<key>`. What a press does is
 *   reported as a `LazyTreeView` event, as in the tree of nodes.
 */
@Composable
public fun PantrixLazyTreeView(
    source: TreeSource,
    expanded: Set<String>,
    onExpandedChange: (Set<String>) -> Unit,
    modifier: Modifier = Modifier,
    state: TreeViewState = rememberTreeViewState(),
    selection: TreeSelection = TreeSelection.None,
    selected: Set<String> = emptySet(),
    onSelectionChange: ((Set<String>) -> Unit)? = null,
    loading: Set<String> = emptySet(),
    guides: Boolean = false,
    trailing: (@Composable RowScope.(TreeNode) -> Unit)? = null,
    rowAction: ((TreeNode) -> TreeRowAction?)? = null,
    style: TreeViewStyle? = null,
    colors: TreeViewColors? = null,
    tagKey: String? = null
) {
    require(selection != TreeSelection.Checkbox) {
        "A tree of a source chooses its rows one at a time or not at all: a checkbox says what stands under a branch"
    }
    val tag = rememberPantrixTestTag(COMPONENT, tagKey = tagKey)
    val knowledge = remember(source) { SourceKnowledge() }
    val shape = remember(source, expanded) { SourcedTreeShape(source, expanded, knowledge) }
    // A source opens nothing by a filter, so the reader closes nothing of what one opened.
    val closed = remember { mutableStateSetOf<String>() }
    val acts =
        rememberTreeActs(
            COMPONENT,
            emptyList(),
            expanded,
            onExpandedChange,
            selection,
            selected,
            onSelectionChange,
            tag
        )
    LazyTree(
        shape,
        closed,
        emptyMap(),
        acts,
        modifier,
        state,
        selection,
        selected,
        loading,
        guides,
        trailing,
        style,
        colors,
        rowAction,
        tag,
        tagKey
    )
}

/** What the two forms of [PantrixLazyTreeView] share: the tree of [shape], drawn, scrolled and walked by its keys. */
@Composable
@Suppress("LongParameterList") // The public forms' parameters, passed on as they are.
private fun LazyTree(
    shape: TreeShape,
    closed: MutableSet<String>,
    checks: Map<String, ToggleableState>,
    acts: TreeActs,
    modifier: Modifier,
    state: TreeViewState,
    selection: TreeSelection,
    selected: Set<String>,
    loading: Set<String>,
    guides: Boolean,
    trailing: (@Composable RowScope.(TreeNode) -> Unit)?,
    style: TreeViewStyle?,
    colors: TreeViewColors?,
    rowAction: ((TreeNode) -> TreeRowAction?)?,
    tag: String?,
    tagKey: String?
) {
    val resolved = PantrixTheme.style(TreeViewStyle, style)
    val paint = colors.orTheme()
    val language = PantrixTheme.locale.language
    SideEffect { state.shows(shape) }
    val walk = remember { TreeWalk() }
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
    val list = state.listState
    val tree = TreeScene(shape, look, TreeChoice(selection, selected, checks), loading, walk, acts, closed) {
        stopInView(shape, walk, selected, list)
    }
    // A row the keys sent the focus to is brought into view first: it takes the focus as it is composed.
    val wanted = walk.wanted
    LaunchedEffect(wanted, shape) {
        val index = shape.indexOf(wanted)
        if (index >= 0) list.reveal(index)
    }
    TreeRows(tree, list, modifier.checkContrast(COMPONENT) { paint.contrastPairs() }, tag)
}

/**
 * The rows of [tree] in a list that scrolls by [list], and its scroll bar: each row as it is shown, the guides of the
 * branches it stands in beside it, coming and going with the theme's motion.
 */
@Composable
private fun TreeRows(
    tree: TreeScene,
    list: LazyListState,
    modifier: Modifier,
    tag: String?
) {
    val look = tree.look
    val bar = remember(list) { list.scrollBar() }
    val motion = PantrixTheme.motion
    val millis = motion.duration(motion.normal)
    val easing = motion.standardEasing.curve
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(look.paint.container)
            .scrollBars(down = bar, across = null, color = look.paint.quiet, topRoom = 0.dp),
        // The height the caller gives the tree is its list's: without one it is as tall as its rows.
        propagateMinConstraints = true
    ) {
        LazyColumn(
            state = list,
            modifier = Modifier
                .fillMaxWidth()
                .pantrixTestTag(tag)
                // One thing to walk through: a screen reader reads the rows in the order they stand.
                .semantics { isTraversalGroup = true }
        ) {
            val shape = tree.shape
            items(count = shape.size, key = { shape.rowAt(it).node.key }, contentType = { ROW }) { index ->
                val row = shape.rowAt(index)
                TreeRowView(
                    node = row.node,
                    depth = row.depth,
                    tree = tree,
                    modifier = Modifier
                        .animateItem(
                            fadeInSpec = moving(millis) { tween(it, easing = easing) },
                            placementSpec = moving(millis) { tween(it, easing = easing) },
                            fadeOutSpec = moving(millis) { tween(it, easing = easing) }
                        )
                        .guidesBeside(row.depth, look)
                )
            }
        }
    }
}

/**
 * The row Tab comes to in a tree that scrolls: the one [TreeShape.stopFor] names while it is in view or holds the
 * focus, and else the chosen row in view, or the first row in view. Null for a tree that shows nothing.
 */
private fun stopInView(
    shape: TreeShape,
    walk: TreeWalk,
    selected: Set<String>,
    list: LazyListState
): String? {
    val stop = shape.stopFor(walk.stopped, selected)
    val inView = list.layoutInfo.visibleItemsInfo.mapNotNull { it.key as? String }
    // The row that holds the focus keeps it, wherever it is scrolled to.
    val stays = stop == walk.holding || stop in inView
    return if (stop == null || stays || inView.isEmpty()) {
        stop
    } else {
        inView.firstOrNull { it in selected } ?: inView.first()
    }
}

/** A motion of [millis] made by [spec], or none where the theme's motion takes no time. */
private fun <T> moving(
    millis: Int,
    spec: (Int) -> FiniteAnimationSpec<T>
): FiniteAnimationSpec<T>? = if (millis > 0) spec(millis) else null

/** What the tree is called in its tags, its events and its findings. */
private const val COMPONENT = "LazyTreeView"

/** The one kind of item the tree's list holds: a row, whatever its depth. */
private const val ROW = "row"
