package com.pantrixui.android.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.data.lazytreeview.PantrixLazyTreeView
import com.pantrixui.android.components.data.lazytreeview.TreeSource
import com.pantrixui.android.components.data.lazytreeview.TreeViewState
import com.pantrixui.android.components.data.lazytreeview.rememberTreeViewState
import com.pantrixui.android.components.data.treeview.PantrixTreeView
import com.pantrixui.android.components.data.treeview.TreeNode
import com.pantrixui.android.components.data.treeview.TreeRowAction
import com.pantrixui.android.components.data.treeview.TreeSelection
import com.pantrixui.android.components.data.treeview.TreeViewColors
import com.pantrixui.android.components.data.treeview.TreeViewStyle

/**
 * One of the two trees of one kind of row, as a test calls it: the tree a page lays out whole, and the one that
 * scrolls and composes the rows in view. What both do is tested once, for each of them.
 */
internal interface TreeKind {
    /** The tree's name in its tags and its events. */
    val component: String

    /**
     * Whether the tree is given every node at once, and does what reads them all: a filter, checkboxes, and refusing
     * two nodes with one key. A tree of a source does none of them.
     */
    val readsEveryNode: Boolean get() = true

    /** The tree, given these. */
    @Composable
    @Suppress("LongParameterList") // Every parameter the two trees share.
    fun Draw(
        nodes: List<TreeNode>,
        expanded: Set<String>,
        onExpandedChange: (Set<String>) -> Unit,
        selection: TreeSelection = TreeSelection.None,
        selected: Set<String> = emptySet(),
        onSelectionChange: ((Set<String>) -> Unit)? = null,
        loading: Set<String> = emptySet(),
        filter: String = "",
        guides: Boolean = false,
        trailing: (@Composable RowScope.(TreeNode) -> Unit)? = null,
        style: TreeViewStyle? = null,
        colors: TreeViewColors? = null,
        tagKey: String? = null,
        rowAction: ((TreeNode) -> TreeRowAction?)? = null
    )
}

/** The tree a page lays out whole, [PantrixTreeView]. */
internal object ColumnTree : TreeKind {
    override val component = "TreeView"

    @Composable
    override fun Draw(
        nodes: List<TreeNode>,
        expanded: Set<String>,
        onExpandedChange: (Set<String>) -> Unit,
        selection: TreeSelection,
        selected: Set<String>,
        onSelectionChange: ((Set<String>) -> Unit)?,
        loading: Set<String>,
        filter: String,
        guides: Boolean,
        trailing: (@Composable RowScope.(TreeNode) -> Unit)?,
        style: TreeViewStyle?,
        colors: TreeViewColors?,
        tagKey: String?,
        rowAction: ((TreeNode) -> TreeRowAction?)?
    ) {
        PantrixTreeView(
            nodes = nodes,
            expanded = expanded,
            onExpandedChange = onExpandedChange,
            selection = selection,
            selected = selected,
            onSelectionChange = onSelectionChange,
            loading = loading,
            filter = filter,
            guides = guides,
            style = style,
            colors = colors,
            tagKey = tagKey,
            trailing = trailing,
            rowAction = rowAction
        )
    }
}

/**
 * The tree that scrolls, [PantrixLazyTreeView], no taller than a test's window: as tall as its rows below that, as a
 * page's tree is. [state] is the one it was given last, for a test that scrolls it.
 */
internal class LazyTree : TreeKind {
    override val component = "LazyTreeView"

    var state: TreeViewState? = null
        private set

    @Composable
    override fun Draw(
        nodes: List<TreeNode>,
        expanded: Set<String>,
        onExpandedChange: (Set<String>) -> Unit,
        selection: TreeSelection,
        selected: Set<String>,
        onSelectionChange: ((Set<String>) -> Unit)?,
        loading: Set<String>,
        filter: String,
        guides: Boolean,
        trailing: (@Composable RowScope.(TreeNode) -> Unit)?,
        style: TreeViewStyle?,
        colors: TreeViewColors?,
        tagKey: String?,
        rowAction: ((TreeNode) -> TreeRowAction?)?
    ) {
        val given = rememberTreeViewState()
        state = given
        PantrixLazyTreeView(
            nodes = nodes,
            expanded = expanded,
            onExpandedChange = onExpandedChange,
            modifier = Modifier.heightIn(max = TEST_TREE_ROOM),
            state = given,
            selection = selection,
            selected = selected,
            onSelectionChange = onSelectionChange,
            loading = loading,
            filter = filter,
            guides = guides,
            trailing = trailing,
            style = style,
            colors = colors,
            tagKey = tagKey,
            rowAction = rowAction
        )
    }
}

/**
 * The tree that scrolls given a source of the same nodes, [PantrixLazyTreeView]'s other form: what stands under a
 * node is its children, as the source gives them. It has no filter and no checkboxes, and refuses no keys.
 */
internal class SourcedTree : TreeKind {
    override val component = "LazyTreeView"
    override val readsEveryNode = false

    @Composable
    override fun Draw(
        nodes: List<TreeNode>,
        expanded: Set<String>,
        onExpandedChange: (Set<String>) -> Unit,
        selection: TreeSelection,
        selected: Set<String>,
        onSelectionChange: ((Set<String>) -> Unit)?,
        loading: Set<String>,
        filter: String,
        guides: Boolean,
        trailing: (@Composable RowScope.(TreeNode) -> Unit)?,
        style: TreeViewStyle?,
        colors: TreeViewColors?,
        tagKey: String?,
        rowAction: ((TreeNode) -> TreeRowAction?)?
    ) {
        PantrixLazyTreeView(
            source = remember(nodes) { NodesSource(nodes) },
            expanded = expanded,
            onExpandedChange = onExpandedChange,
            modifier = Modifier.heightIn(max = TEST_TREE_ROOM),
            selection = selection,
            selected = selected,
            onSelectionChange = onSelectionChange,
            loading = loading,
            guides = guides,
            trailing = trailing,
            style = style,
            colors = colors,
            rowAction = rowAction,
            tagKey = tagKey
        )
    }
}

/** A source of [nodes]: the nodes at the top, and each node's children under it. */
internal class NodesSource(private val nodes: List<TreeNode>) : TreeSource {
    override fun childCount(parent: TreeNode?): Int = (parent?.children ?: nodes).size

    override fun childAt(
        parent: TreeNode?,
        index: Int
    ): TreeNode = (parent?.children ?: nodes)[index]
}

/** The most a test's tree that scrolls is given: inside every window a test draws in. */
internal val TEST_TREE_ROOM = 480.dp
