package com.pantrixui.android.components.data.graph

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.DpSize

/**
 * A card of a [PantrixGraph]: what the graph lays out, links and lets the reader choose. What the card shows is the
 * graph's `node` content, drawn for this node inside the frame the graph gives it.
 *
 * ```
 * // A card as tall as its head and its rows, so the graph lays it out without composing it.
 * GraphNode(key = "$.customer", label = "customer, 4 keys", size = DpSize(200.dp, 32.dp + 24.dp * 4))
 * ```
 *
 * @property key What the node is told by: its links, the chosen key and the open ones name it. No two nodes of a graph
 *   have one key.
 * @property label What a screen reader says for the card, and what its findings and its events name. What the card
 *   draws is for the eye: a screen reader hears the card as one thing, so the label says what matters in it.
 * @property size How large the card is. Given, the graph lays the card out without composing it, and composes it
 *   only while it is in view, which a graph of thousands of cards needs. [DpSize.Unspecified], the default, has the
 *   graph measure the card's content as large as it asks to be, and again where it grows or shrinks: such a card is
 *   composed while it is shown, in view or not, which suits a graph of tens of cards and not of thousands.
 * @property tagKey The card's own automation key, where its [key] is not one a test should name: the card is
 *   `Graph_<tagKey>.Node_<tagKey of the node>`.
 */
@Immutable
public class GraphNode(
    public val key: String,
    public val label: String,
    public val size: DpSize = DpSize.Unspecified,
    public val tagKey: String? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is GraphNode && key == other.key && label == other.label && size == other.size &&
            tagKey == other.tagKey
    }

    override fun hashCode(): Int = arrayOf(key, label, size, tagKey).contentHashCode()

    override fun toString(): String = "GraphNode(key=$key, label=$label, size=$size, tagKey=$tagKey)"
}

/**
 * A link of a [PantrixGraph], from one node to another: what lays the nodes out, the one it comes [from] before the
 * one it goes [to], and what is drawn between them.
 *
 * A link that closes a circle, back to a node the graph has already laid out before [from], is drawn backwards and
 * lays nothing out.
 *
 * @property from The key of the node the link comes from: the parent, in a tree.
 * @property to The key of the node the link goes to: the child, in a tree.
 * @property label What is written beside [to]'s card, over the link: a key, an index, the name of a relation. Null
 *   for none.
 */
@Immutable
public class GraphLink(
    public val from: String,
    public val to: String,
    public val label: String? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is GraphLink && from == other.from && to == other.to && label == other.label
    }

    override fun hashCode(): Int = arrayOf(from, to, label).contentHashCode()

    override fun toString(): String = "GraphLink(from=$from, to=$to, label=$label)"
}

/** Which way a [PantrixGraph] goes from a node to the nodes it links to. */
public enum class GraphDirection {
    /**
     * From the side lines start at to the side they end at: a node's children stand after it, left to right in a
     * language written so, right to left in Arabic. For a wide view, a tablet's or an unfolded phone's.
     */
    StartToEnd,

    /** From the top down: a node's children stand under it. For a narrow view, a phone's. */
    TopToBottom
}

/** What a [PantrixGraph]'s ground shows behind its cards. */
public enum class GraphGround {
    /** A grid of fine dots in the theme's divider colour, which moves and grows with the cards. The default. */
    Dots,

    /** The ground's colour alone. */
    Plain
}

/** How a [PantrixGraph] draws a link between two cards. */
public enum class GraphLinkShape {
    /** A soft curve that leaves one card and comes to the other along the way the graph goes. */
    Curve,

    /** Straight lines at right angles, their corners rounded: an organisation chart's. */
    Elbow,

    /** A straight line from one card to the other. */
    Straight
}
