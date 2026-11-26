package com.pantrixui.android.components.data.common

import androidx.compose.runtime.Immutable
import com.pantrixui.android.components.data.lazytreeview.TreeSource
import com.pantrixui.android.components.data.treeview.TreeNode

/** Where a node of a source stands: under the branch of [parent], null at the top, at [index] among its children. */
@Immutable
internal class SourcePlace(
    val parent: String?,
    val index: Int
)

/**
 * What a tree of a [TreeSource] has learnt of it while the source is the same: where the nodes it met stand, and
 * which branches it looked through for a key that is not under them. One source's: another starts it afresh.
 *
 * The places of the open branches are kept while the source is; of the other nodes, the last [MOST_KNOWN] met.
 */
internal class SourceKnowledge {
    private val branches = HashMap<String, SourcePlace>()
    private val places = HashMap<String, SourcePlace>()
    private val order = ArrayDeque<String>()
    private val notUnder = HashMap<String, HashSet<String?>>()

    /** Where the node of [key] stands, where the tree has met it. */
    fun placeOf(key: String): SourcePlace? = branches[key] ?: places[key]

    /** The node of [key] stands at [place]: kept while the source is where it is an open [branch]. */
    fun met(
        key: String,
        place: SourcePlace,
        branch: Boolean = false
    ) {
        if (branch) {
            branches[key] = place
        } else if (places.put(key, place) == null) {
            order.addLast(key)
            if (order.size > MOST_KNOWN) places.remove(order.removeFirst())
        }
    }

    /** The node of [key] is not where it was met: it is looked for again. */
    fun forget(key: String) {
        branches.remove(key)
        places.remove(key)
    }

    /** Whether the branch of [parent] was looked through for [key], and does not hold it. */
    fun lookedThrough(
        parent: String?,
        key: String
    ): Boolean = notUnder[key]?.contains(parent) == true

    /** The branch of [parent] was looked through for [key], and does not hold it. */
    fun notFoundUnder(
        parent: String?,
        key: String
    ) {
        notUnder.getOrPut(key) { HashSet() } += parent
    }

    /** The child at [index] of [parent] in [source], which is met from then on. */
    fun fetch(
        source: TreeSource,
        parent: TreeNode?,
        index: Int
    ): TreeNode = source.childAt(parent, index).also { met(it.key, SourcePlace(parent?.key, index)) }

    /**
     * Where the node of [key] stands among the [count] children of [parent] in [source], with that node, or null where
     * it is none of them: from where it was met, else by the source's [TreeSource.indexOf], once for each branch.
     */
    fun placeUnder(
        source: TreeSource,
        parent: TreeNode?,
        key: String,
        count: Int
    ): Pair<Int, TreeNode>? {
        val known = placeOf(key)
        val elsewhere = known != null && known.parent != parent?.key
        val index = when {
            elsewhere -> NOWHERE
            known != null -> known.index
            lookedThrough(parent?.key, key) -> NOWHERE
            else -> source.indexOf(parent, key)
        }
        val found = (if (index in 0 until count) source.childAt(parent, index) else null)?.takeIf { it.key == key }
        if (found != null) {
            met(key, SourcePlace(parent?.key, index), branch = true)
        } else if (!elsewhere) {
            if (known != null) forget(key)
            notFoundUnder(parent?.key, key)
        }
        return found?.let { index to it }
    }

    /** Where the node of [key] stands under one of [branches], a node and its count each, asked of [source]. */
    fun lookFor(
        source: TreeSource,
        key: String,
        branches: Sequence<Pair<TreeNode?, Int>>
    ): SourcePlace? = branches.firstNotNullOfOrNull { (node, count) ->
        val index = if (lookedThrough(node?.key, key)) NOWHERE else source.indexOf(node, key)
        val found = index in 0 until count && source.childAt(node, index).key == key
        val place = if (found) SourcePlace(node?.key, index) else null
        if (place != null) met(key, place) else notFoundUnder(node?.key, key)
        place
    }
}

/**
 * An open branch of a tree of a source, laid out: how many children it has, which of them are open and where their
 * rows stand, and how many rows it holds under its own.
 *
 * @property node The branch's node, or null for the top of the tree.
 * @property depth How deep its children stand: 0 for those at the top.
 * @property firstRow The place among all the rows of the row of its first child.
 */
private class OpenBranch(
    val node: TreeNode?,
    val depth: Int,
    val count: Int,
    val firstRow: Int
) {
    /** The index among the children of each open one, from the first. */
    var openIndex: IntArray = IntArray(0)

    /** The row of each open child, counted from [firstRow]. */
    var openRow: IntArray = IntArray(0)

    /** The open children's own branches, in the same order. */
    var opened: List<OpenBranch> = emptyList()

    /** How many rows stand under the branch's own: its children's and those under its open ones. */
    var size: Int = count

    /** The key of the branch this one stands in, or null at the top. */
    var parentKey: String? = null

    /** The place among all the rows of the row of the child at [index]. */
    fun rowOf(index: Int): Int {
        val before = countBelow(openIndex, index)
        val under = if (before == 0) 0 else openRow[before - 1] - openIndex[before - 1] + opened[before - 1].size
        return firstRow + index + under
    }
}

/**
 * The tree of [source] as it is shown, with the branches of [expanded] open: only the counts of the open branches are
 * asked for as it is laid out, and a node only as its row is asked for, so that the rows of a branch of a hundred
 * thousand children cost what the rows on the screen do.
 *
 * Where an open branch stands is what [knowledge] knows of it, from a row that showed it; else the source is asked by
 * its [TreeSource.indexOf], under each branch that is open, once for each.
 */
internal class SourcedTreeShape(
    private val source: TreeSource,
    expanded: Set<String>,
    private val knowledge: SourceKnowledge
) : TreeShape {
    override val open: Set<String> = expanded
    override val forced: Set<String> = emptySet()
    override val found: Map<String, List<IntRange>> = emptyMap()

    private val placed = HashMap<String, OpenBranch>()
    private val top: OpenBranch = lay(node = null, depth = 0, firstRow = 0, LinkedHashSet(expanded))
    private val rows = HashMap<Int, TreeRowAt>()
    private val keyRows = HashMap<String, Int>()

    override val size: Int get() = top.size

    override val typedReach: Int get() = minOf(size, TYPED_REACH)

    override fun rowAt(index: Int): TreeRowAt = rows.getOrPut(index) {
        if (rows.size >= MOST_ROWS) rows.clear()
        find(index, top)
    }

    override fun indexOf(key: String?): Int = if (key == null) {
        NOWHERE
    } else {
        keyRows.getOrPut(key) {
            if (keyRows.size >= MOST_ROWS) keyRows.clear()
            rowOfKey(key)
        }
    }

    override fun parentKeyOf(key: String): String? = placed[key]?.parentKey ?: knowledge.placeOf(key)?.parent

    override fun childCountOf(node: TreeNode): Int = source.childCount(node).coerceAtLeast(0)

    override fun firstChildOf(node: TreeNode): TreeNode? =
        if (childCountOf(node) > 0) knowledge.fetch(source, node, 0) else null

    override fun besideOf(row: TreeRowAt): List<TreeNode> =
        List(source.childCount(row.parent).coerceAtLeast(0)) { knowledge.fetch(source, row.parent, it) }

    override fun firstShownOf(keys: Set<String>): String? =
        keys.asSequence().map { indexOf(it) }.filter { it >= 0 }.minOrNull()?.let { rowAt(it).node.key }

    /** The branch [node] opens, with those of [waiting] that stand under it opened in it, and so on down. */
    private fun lay(
        node: TreeNode?,
        depth: Int,
        firstRow: Int,
        waiting: MutableSet<String>
    ): OpenBranch {
        val branch = OpenBranch(node, depth, source.childCount(node).coerceAtLeast(0), firstRow)
        node?.let { placed[it.key] = branch }
        if (branch.count == 0 || waiting.isEmpty()) return branch
        val here = waiting.mapNotNull { key -> knowledge.placeUnder(source, node, key, branch.count) }
            .sortedBy { it.first }
        here.forEach { (_, child) -> waiting.remove(child.key) }
        val indices = IntArray(here.size)
        val starts = IntArray(here.size)
        val opened = ArrayList<OpenBranch>(here.size)
        var under = 0
        here.forEachIndexed { at, (index, child) ->
            indices[at] = index
            starts[at] = index + under
            val sub = lay(child, depth + 1, firstRow + index + under + 1, waiting)
            sub.parentKey = node?.key
            opened += sub
            under += sub.size
        }
        branch.openIndex = indices
        branch.openRow = starts
        branch.opened = opened
        branch.size = branch.count + under
        return branch
    }

    /** The row at [index] among those under [branch], found by going down the open branches it stands in. */
    private fun find(
        index: Int,
        branch: OpenBranch
    ): TreeRowAt {
        val at = index - branch.firstRow
        val last = countBelow(branch.openRow, at + 1) - 1
        val sub = branch.opened.getOrNull(last)
        val start = if (last < 0) 0 else branch.openRow[last]
        return when {
            sub == null -> {
                TreeRowAt(knowledge.fetch(source, branch.node, at), branch.depth, branch.node)
            }

            at == start -> {
                TreeRowAt(checkNotNull(sub.node), branch.depth, branch.node)
            }

            at <= start + sub.size -> {
                find(index, sub)
            }

            else -> {
                val child = branch.openIndex[last] + at - start - sub.size
                TreeRowAt(knowledge.fetch(source, branch.node, child), branch.depth, branch.node)
            }
        }
    }

    /** The row of the node of [key], or -1 where it is not shown: under a closed branch, or nowhere in the source. */
    private fun rowOfKey(key: String): Int {
        val open = placed[key]
        val branches = (sequenceOf(top) + placed.values.asSequence()).map { it.node to it.count }
        val place = if (open != null) null else knowledge.placeOf(key) ?: knowledge.lookFor(source, key, branches)
        val branch = place?.let { if (it.parent == null) top else placed[it.parent] }
        return when {
            open != null -> open.firstRow - 1
            place == null || branch == null || place.index >= branch.count -> NOWHERE
            else -> branch.rowOf(place.index)
        }
    }
}

/** How many of [sorted], which rise, are below [value]. */
private fun countBelow(
    sorted: IntArray,
    value: Int
): Int {
    var low = 0
    var high = sorted.size
    while (low < high) {
        val middle = (low + high) ushr 1
        if (sorted[middle] < value) low = middle + 1 else high = middle
    }
    return low
}

/** The index of a node that is not where it was looked for. */
private const val NOWHERE = -1

/** How many rows after the one a letter is typed on a tree of a source looks through for a label starting with it. */
internal const val TYPED_REACH = 2_000

/** How many rows, and how many keys' rows, a tree of a source keeps found at once. */
private const val MOST_ROWS = 512

/** How many nodes besides its open branches a tree of a source keeps the places of. */
private const val MOST_KNOWN = 4_096
