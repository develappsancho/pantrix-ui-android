package com.pantrixui.android.components.data.lazytreeview

import com.pantrixui.android.components.data.treeview.TreeNode

/**
 * Where a [PantrixLazyTreeView] takes its nodes from as it shows them, for a tree too large to be given as a list: a
 * document of a hundred thousand values, a disk's folders. The tree asks how many nodes stand under each open branch,
 * and for a node only as its row is about to be shown, so that the rows scrolled past are never made.
 *
 * ```
 * class ValuesSource(private val document: Value) : TreeSource {
 *     override fun childCount(parent: TreeNode?): Int = valueOf(parent).children.size
 *
 *     override fun childAt(parent: TreeNode?, index: Int): TreeNode = nodeOf(valueOf(parent).children[index])
 * }
 * ```
 *
 * A source says the same of a node every time it is asked. What changes, a document edited, a level loaded, is given
 * to the tree as another source, one not equal to this one: `remember(document) { ValuesSource(document) }`. Its nodes'
 * keys are what they are in a tree of nodes, the same in every language and no two alike, and the tree does not walk
 * the whole source to check them. A node's own [TreeNode.children] are not read: what stands under it is the source's,
 * and its [TreeNode.hasChildren] says that it is a branch.
 */
public interface TreeSource {
    /**
     * How many nodes stand under [parent], or at the top where [parent] is null. It is asked of each open branch as
     * the tree lays itself out, and of a closed one for what a screen reader is told of it.
     */
    public fun childCount(parent: TreeNode?): Int

    /**
     * The node at [index] of those under [parent], or at the top where [parent] is null, counted from 0 and under
     * [childCount].
     */
    public fun childAt(
        parent: TreeNode?,
        index: Int
    ): TreeNode

    /**
     * Where the node of [key] stands among those under [parent], or at the top where [parent] is null: its index, or
     * -1 where it is none of them. The tree asks it of a key it has not shown yet, a branch opened in `expanded` or a
     * row brought into view by [TreeViewState.scrollToKey], to find where it stands. By default it walks the nodes
     * under [parent] by [childAt]; a source of many nodes answers it from the key, as a key `$[2048]` says its index.
     */
    public fun indexOf(
        parent: TreeNode?,
        key: String
    ): Int {
        for (index in 0 until childCount(parent)) {
            if (childAt(parent, index).key == key) return index
        }
        return -1
    }
}
