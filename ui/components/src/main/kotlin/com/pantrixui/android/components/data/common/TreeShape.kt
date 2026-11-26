package com.pantrixui.android.components.data.common

import androidx.compose.runtime.Immutable
import com.pantrixui.android.components.common.folded
import com.pantrixui.android.components.data.treeview.TreeNode

/**
 * A row of a tree as it is shown: its node, how deep it stands, and the node it stands under, null for a root.
 */
@Immutable
internal class TreeRowAt(
    val node: TreeNode,
    val depth: Int,
    val parent: TreeNode?
)

/**
 * The tree as it is shown: which branches stand open, the rows one under another, and where a filter is found in the
 * labels. What a row, its keys and a tree's focus ask of it, whether the tree was given its nodes or a source of them.
 *
 * @property open The keys of the branches shown open.
 * @property forced The keys of the branches a filter opens because something under them holds what it looks for: shown
 *   open unless the reader closed them since.
 * @property found Where the filter is found in each label it is found in, by the node's key.
 * @property size How many rows are shown: a closed branch's children are none of them.
 * @property typedReach How many rows after the one a letter is typed on are looked through for a label that starts
 *   with it.
 */
internal interface TreeShape {
    val open: Set<String>
    val forced: Set<String>
    val found: Map<String, List<IntRange>>
    val size: Int
    val typedReach: Int get() = size

    /** The shown row at [index], from 0 under [size]. */
    fun rowAt(index: Int): TreeRowAt

    /** The place of the row of [key] among the shown rows, or -1 where it is not shown. */
    fun indexOf(key: String?): Int

    /** The key of the node the node of [key] stands under: null for a root, and for a node the tree does not know. */
    fun parentKeyOf(key: String): String?

    /** How many nodes are shown under [node] when it is open. */
    fun childCountOf(node: TreeNode): Int

    /** The first node shown under [node] when it is open, or null for none. */
    fun firstChildOf(node: TreeNode): TreeNode?

    /** The nodes in the branch [row] stands in, its own among them, in the order they stand. */
    fun besideOf(row: TreeRowAt): List<TreeNode>

    /** The key of the first shown row whose key is one of [keys], in the order the rows stand, or null. */
    fun firstShownOf(keys: Set<String>): String?

    /**
     * The row Tab comes to: the one the focus [stopped] on last while it is shown, the nearest branch over it that
     * is where it was closed away, and else the first chosen row that is shown, or the first row. Null for a tree
     * that shows nothing.
     */
    fun stopFor(
        stopped: String?,
        selected: Set<String>
    ): String? {
        var at = stopped
        while (at != null && indexOf(at) < 0) at = parentKeyOf(at)
        return at ?: firstShownOf(selected) ?: if (size > 0) rowAt(0).node.key else null
    }
}

/**
 * The tree of its nodes as it is shown, all of them known at once: which nodes are, under which, which branches stand
 * open, and where a filter is found in the labels.
 *
 * @property roots The nodes shown at the top.
 * @property rows The shown rows in the order they stand, one under another.
 * @property parents The node each node of the whole tree stands under, by its key: shown or not.
 */
@Immutable
internal class NodeTreeShape(
    val roots: List<TreeNode>,
    private val shown: Map<String, List<TreeNode>>,
    override val open: Set<String>,
    override val forced: Set<String>,
    override val found: Map<String, List<IntRange>>,
    val rows: List<TreeRowAt>,
    val parents: Map<String, TreeNode>
) : TreeShape {
    override val size: Int get() = rows.size

    /** The nodes shown under [node]: all of its children, or while a filter is given those it lets through. */
    fun childrenOf(node: TreeNode): List<TreeNode> = shown[node.key] ?: node.children

    /** Where each shown row stands among [rows], by its node's key: asked for each key a tree of many rows walks. */
    private val places: Map<String, Int> by lazy {
        HashMap<String, Int>(rows.size).apply { rows.forEachIndexed { index, row -> put(row.node.key, index) } }
    }

    override fun rowAt(index: Int): TreeRowAt = rows[index]

    override fun indexOf(key: String?): Int = key?.let { places[it] } ?: -1

    override fun parentKeyOf(key: String): String? = parents[key]?.key

    override fun childCountOf(node: TreeNode): Int = childrenOf(node).size

    override fun firstChildOf(node: TreeNode): TreeNode? = childrenOf(node).firstOrNull()

    override fun besideOf(row: TreeRowAt): List<TreeNode> = row.parent?.let { childrenOf(it) } ?: roots

    override fun firstShownOf(keys: Set<String>): String? =
        if (keys.isEmpty()) null else rows.firstOrNull { it.node.key in keys }?.node?.key
}

/**
 * The tree of [nodes] as it is shown, with the branches of [expanded] open. While [filter] holds more than spaces, the
 * tree shows the nodes whose labels hold it, in the theme's [language], what stands over them, which is open while
 * the filter is given unless the reader [closed] it since, and all that stands under a node that holds it, as its own
 * branches are open.
 */
internal fun treeShape(
    nodes: List<TreeNode>,
    expanded: Set<String>,
    filter: String,
    closed: Set<String>,
    language: String
): NodeTreeShape {
    val parents = HashMap<String, TreeNode>()
    nodes.forEach { parents.putUnder(it) }
    val query = filter.trim().folded(language)
    val found = if (query.isEmpty()) emptyMap() else foundIn(nodes, query, language)
    val shown = HashMap<String, List<TreeNode>>()
    val forced = HashSet<String>()
    val roots = if (query.isEmpty()) nodes else letThrough(nodes, found, shown, forced)
    val open = expanded + forced - closed
    val rows = ArrayList<TreeRowAt>()

    fun lay(
        node: TreeNode,
        depth: Int,
        parent: TreeNode?
    ) {
        rows += TreeRowAt(node, depth, parent)
        if (node.key in open) (shown[node.key] ?: node.children).forEach { lay(it, depth + 1, node) }
    }
    roots.forEach { lay(it, depth = 0, parent = null) }
    return NodeTreeShape(roots, shown, open, forced, found, rows, parents)
}

/** Puts each node under [node] into this map of the node each stands under, and so on down. */
private fun HashMap<String, TreeNode>.putUnder(node: TreeNode) {
    node.children.forEach { child ->
        put(child.key, node)
        putUnder(child)
    }
}

/** Where [query], folded as [language] folds it, is found in the label of each node of [nodes] and under them. */
private fun foundIn(
    nodes: List<TreeNode>,
    query: String,
    language: String
): Map<String, List<IntRange>> {
    val found = HashMap<String, List<IntRange>>()
    val todo = ArrayDeque(nodes)
    while (todo.isNotEmpty()) {
        val node = todo.removeFirst()
        val label = node.label.folded(language)
        val places = generateSequence(label.indexOf(query).takeIf { it >= 0 }) { from ->
            label.indexOf(query, from + query.length).takeIf { it >= 0 }
        }.map { it until it + query.length }.toList()
        if (places.isNotEmpty()) found[node.key] = places
        todo.addAll(node.children)
    }
    return found
}

/**
 * Of [nodes], those a filter lets through: the ones [found] holds and the ones over them. Under a node it lets
 * through, [shown] gets the children it lets through, or all of them under a node found itself and under such a one;
 * a node with something found under it is [forced] open. Gives back the roots it lets through.
 */
private fun letThrough(
    nodes: List<TreeNode>,
    found: Map<String, List<IntRange>>,
    shown: HashMap<String, List<TreeNode>>,
    forced: HashSet<String>
): List<TreeNode> {
    val holds = HashMap<String, Boolean>()

    fun holds(node: TreeNode): Boolean = holds.getOrPut(node.key) {
        // Every child is asked, so that each one's answer is kept for the walk down.
        val below = node.children.map { holds(it) }.any { it }
        if (below) forced += node.key
        below || node.key in found
    }

    fun walk(
        node: TreeNode,
        under: Boolean
    ) {
        val all = under || node.key in found
        val kept = if (all) node.children else node.children.filter { holds(it) }
        shown[node.key] = kept
        kept.forEach { walk(it, all) }
    }
    val roots = nodes.filter { holds(it) }
    roots.forEach { walk(it, under = false) }
    return roots
}
