package com.pantrixui.android.components.data.treeview

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString

/**
 * How the rows of a [PantrixTreeView] and a [com.pantrixui.android.components.data.lazytreeview.PantrixLazyTreeView]
 * are chosen.
 */
public enum class TreeSelection {
    /** None is chosen: a press on a row opens its branch or closes it. */
    None,

    /** One row at a time: a press chooses it and lets go of the one chosen before. */
    Single,

    /**
     * Any number of rows, each by a checkbox: a branch checks everything under it, and shows a dash where only some
     * of what is under it is checked.
     */
    Checkbox
}

/**
 * One node of a [PantrixTreeView] or a [com.pantrixui.android.components.data.lazytreeview.PantrixLazyTreeView], and
 * the nodes under it.
 *
 * ```
 * TreeNode(
 *     key = "src",
 *     label = "src",
 *     icon = PantrixIcons.Folder,
 *     children = listOf(TreeNode(key = "src/main.kt", label = "main.kt", trailing = "4 KB"))
 * )
 * ```
 *
 * @property key What tells this node from every other one in the tree: what the tree's `expanded` and `selected`
 *   hold for it. It is the same in every language, so a translated screen opens and chooses the same nodes, and no
 *   two nodes of a tree have one key.
 * @property label What the row says, and the node's name for a screen reader.
 * @property children The nodes under this one, in the order they are shown. A node with none is a leaf, unless
 *   [hasChildren] says that its children are still to come.
 * @property icon Drawn before the label, or null for none: a folder, a file's kind. A screen reader passes over it.
 * @property trailing A short text at the row's end, or null for none: how many things the node holds, how large a
 *   file is. It is read with the label.
 * @property enabled Whether the node can be chosen or checked. One that cannot is written in the disabled text's
 *   colour, and its branch still opens and closes.
 * @property hasChildren Whether the node is a branch: its twisty is drawn and it opens, even while [children] is still
 *   empty, for a tree that loads a level when it is opened.
 * @property styledLabel [label] in styles of its own, or null to draw it as it is: the colours of a document's
 *   syntax, a part in bold. It is [label]'s text and nothing else, so that what a filter finds is marked over its
 *   styles; a screen reader and a filter read [label]. The chosen row and a row that cannot be chosen keep its styles
 *   but its colours, and write it in their own: the same node serves a row whether it is chosen or not. A style with a
 *   `background`, a mark of the app's own, keeps its colour there, the one that reads on its fill.
 * @property childCount How many children a branch whose children are still to come will have, where the node knows
 *   it: what a screen reader is told of the closed row, as it is told the number of the children a branch holds.
 *   Null, the default, counts [children], or what the tree's source holds under the node.
 * @property tagKey The row's automation key, the same in every language, where it is to be another than [key]: the
 *   row is `Node_<tagKey>`, inside the tag of a tree that has a key, as `TreeView_files.Node_src`.
 */
@Immutable
@Suppress("LongParameterList") // What a row shows, each by its name; a new field goes last.
public class TreeNode(
    public val key: String,
    public val label: String,
    public val children: List<TreeNode> = emptyList(),
    public val icon: ImageVector? = null,
    public val trailing: String? = null,
    public val enabled: Boolean = true,
    public val hasChildren: Boolean = children.isNotEmpty(),
    public val styledLabel: AnnotatedString? = null,
    public val childCount: Int? = null,
    public val tagKey: String? = null
) {
    init {
        require(styledLabel == null || styledLabel.text == label) {
            "A node's styledLabel is its label in styles: '${styledLabel?.text}' is not '$label'"
        }
        require(childCount == null || childCount >= 0) { "A node's childCount is never below 0: $childCount" }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is TreeNode &&
            key == other.key && label == other.label && children == other.children && icon == other.icon &&
            trailing == other.trailing && enabled == other.enabled && hasChildren == other.hasChildren &&
            styledLabel == other.styledLabel && childCount == other.childCount && tagKey == other.tagKey
    }

    override fun hashCode(): Int =
        arrayOf(key, label, children, icon, trailing, enabled, hasChildren, styledLabel, childCount, tagKey)
            .contentHashCode()

    override fun toString(): String = "TreeNode(key=$key, label=$label, children=${children.size}, " +
        "trailing=$trailing, enabled=$enabled, hasChildren=$hasChildren, styled=${styledLabel != null}, " +
        "childCount=$childCount, tagKey=$tagKey)"
}

/** Refuses nodes that share a key anywhere in the tree: its `expanded` and `selected` could not say which is meant. */
internal fun requireOneKeyEach(nodes: List<TreeNode>) {
    val seen = HashSet<String>()
    val twice = LinkedHashSet<String>()
    val todo = ArrayDeque(nodes)
    while (todo.isNotEmpty()) {
        val node = todo.removeFirst()
        if (!seen.add(node.key)) twice += node.key
        todo.addAll(node.children)
    }
    require(twice.isEmpty()) { "No two nodes of a tree have one key: $twice" }
}
