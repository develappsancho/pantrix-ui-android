package com.pantrixui.android.components.data.common

import androidx.compose.ui.state.ToggleableState
import com.pantrixui.android.components.data.treeview.TreeNode

/**
 * Every node of [nodes] that is checked, given the keys [given]: each node in it, everything under a node in it, and
 * each branch all of whose children are checked. That is what a tree of checkboxes gives back when one changes, so
 * that whether a node is checked is whether its key is there.
 */
internal fun checkedIn(
    nodes: List<TreeNode>,
    given: Set<String>
): Set<String> {
    val checked = HashSet<String>()

    fun visit(
        node: TreeNode,
        over: Boolean
    ): Boolean {
        val self = over || node.key in given
        // Every child is visited, so that each one under a checked node is counted as checked too.
        val below = node.children.map { visit(it, self) }
        val isChecked = self || (below.isNotEmpty() && below.all { it })
        if (isChecked) checked += node.key
        return isChecked
    }
    nodes.forEach { visit(it, over = false) }
    return checked
}

/**
 * How each node of [nodes] shows its checkbox, given the keys [given], by its key: checked as [checkedIn] says, a dash
 * where something under it is checked and it is not, and empty where nothing is.
 */
internal fun checkStates(
    nodes: List<TreeNode>,
    given: Set<String>
): Map<String, ToggleableState> {
    val checked = checkedIn(nodes, given)
    val states = HashMap<String, ToggleableState>()

    fun visit(node: TreeNode): Boolean {
        val below = node.children.map { visit(it) }.any { it }
        val isChecked = node.key in checked
        states[node.key] = when {
            isChecked -> ToggleableState.On
            below -> ToggleableState.Indeterminate
            else -> ToggleableState.Off
        }
        return isChecked || below
    }
    nodes.forEach { visit(it) }
    return states
}

/**
 * The keys checked in [nodes] after [node]'s checkbox was pressed, where [given] were. Everything under it that can be
 * checked is checked, or where all of that already is, nothing under it is: a node that cannot be checked, and what
 * stands under it, keep as they are. What stands over it follows: a branch is checked where all its children are.
 */
internal fun checkToggled(
    node: TreeNode,
    nodes: List<TreeNode>,
    given: Set<String>
): Set<String> {
    val checked = checkedIn(nodes, given)
    val mine = ArrayList<TreeNode>()
    val todo = ArrayDeque(listOf(node))
    while (todo.isNotEmpty()) {
        val next = todo.removeFirst()
        if (next.enabled) {
            mine += next
            todo.addAll(next.children)
        }
    }
    // The ends of what is under it decide: a branch may wait on a child that cannot be checked.
    val ends = mine.filter { it.children.isEmpty() }.map { it.key }
    return if (ends.any { it !in checked }) {
        checkedIn(nodes, checked + ends)
    } else {
        val parents = HashMap<String, TreeNode>()
        nodes.forEach { parents.under(it) }
        val over = generateSequence(parents[node.key]) { parents[it.key] }.map { it.key }
        checkedIn(nodes, checked - mine.map { it.key }.toSet() - over.toSet())
    }
}

/** Puts each node under [node] into this map of the node each stands under, and so on down. */
private fun HashMap<String, TreeNode>.under(node: TreeNode) {
    node.children.forEach { child ->
        put(child.key, node)
        under(child)
    }
}
