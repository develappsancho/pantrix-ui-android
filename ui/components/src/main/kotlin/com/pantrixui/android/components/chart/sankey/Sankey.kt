package com.pantrixui.android.components.chart.sankey

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartTooltip
import com.pantrixui.android.components.chart.common.chartOf
import com.pantrixui.android.components.chart.common.drawsPatterns
import com.pantrixui.android.components.chart.common.orTheme
import com.pantrixui.android.components.chart.common.rememberChartState
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.tile.TileBox
import com.pantrixui.android.components.chart.tile.TileFrame
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * One node of a [PantrixSankeyChart]: something that what the chart follows flows out of, into, or through.
 *
 * ```
 * SankeyNode("search", "Search")
 * ```
 *
 * @property key What tells the node from the others of its chart: what a link names it by, what a selection names,
 *   and what an event reports. Written as a test tag's key is, in small letters and digits.
 * @property name What the node is called: beside it, in the tooltip and to a screen reader.
 * @property color The colour the node is drawn in, and the flows that leave it. Left out, it is the theme's chart
 *   colour for its place among the nodes.
 * @property pattern The texture the node is drawn with besides its colour. Left out, none, and where the chart's
 *   patterns are on (`ChartStyle.patterns`), its turn by its place among the nodes: none for the first.
 */
@Immutable
public class SankeyNode(
    public val key: String,
    public val name: String,
    public val color: Color = Color.Unspecified,
    public val pattern: ChartPattern? = null
) {
    /** Everything a node is: two that agree in all of it are one node. */
    private val all: List<Any?> get() = listOf(key, name, color, pattern)

    override fun equals(other: Any?): Boolean = this === other || (other is SankeyNode && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "SankeyNode(key=$key, name=$name)"
}

/**
 * One link of a [PantrixSankeyChart]: how much flows from one node to another.
 *
 * ```
 * SankeyLink(from = "search", to = "signup", value = 420)
 * ```
 *
 * @property from The key of the node it leaves.
 * @property to The key of the node it reaches: another node than the one it leaves.
 * @property value How much flows. One that is no number, has no end or is not over nought is no flow.
 * @property color The colour the flow is drawn in, fainter than a node is, and its row in a tooltip has: what sets a
 *   flow apart from the others of its node, as those who left from those who went on. Left out, it is the colour of the
 *   node the flow leaves. Of several links between the same two nodes, which are one flow, the first that has a colour
 *   gives it.
 */
@Immutable
public class SankeyLink(
    public val from: String,
    public val to: String,
    public val value: Number,
    public val color: Color = Color.Unspecified
) {
    /** Everything a link is: two that agree in all of it are one link. */
    private val all: List<Any?> get() = listOf(from, to, value.toDouble(), color)

    override fun equals(other: Any?): Boolean = this === other || (other is SankeyLink && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "SankeyLink(from=$from, to=$to, value=$value)"
}

/**
 * Which column each node of a [PantrixSankeyChart] stands in. Every node stands a column past the nodes that flow
 * into it; the four differ in where a node stands that could stand in more than one.
 */
public enum class SankeyAlign {
    /** A column past the last of the nodes that flow into it, and a node nothing flows out of in the last column. */
    Justify,

    /** A column past the last of the nodes that flow into it: a node nothing flows out of too. */
    Start,

    /** A column before the first of the nodes it flows into, and a node nothing flows into as late as it can be. */
    End,

    /**
     * A column past the last of the nodes that flow into it, and a node nothing flows into a column before the
     * first of those it flows into.
     */
    Center
}

/** The order the nodes of a column of a [PantrixSankeyChart] stand in, from the top down. */
public enum class SankeyOrder {
    /** The order that keeps their flows from crossing where that can be helped. */
    Untangled,

    /** The order the nodes are given in. */
    Given
}

/**
 * A sankey chart: what flows from where to where, and how much. Nodes stand in columns, and between them lie the
 * flows as bands, each as wide as what flows: where the visitors of a site come from and what they go on to, what
 * a budget is made of and what it is spent on, where the energy of a plant ends up.
 *
 * The chart is given its [nodes] and the [links] between them, each link by the keys of its two nodes. The columns come
 * from the links: a node nothing flows into stands in the first, every other a column past the last of the nodes that
 * flow into it, and a node nothing flows out of in the last, as [align] has it by default. In a column the nodes are
 * put in the order that keeps their flows from crossing where that can be helped, or the order they are given in where
 * [order] says so. A flow that goes past a column has room of its own among the nodes there, and passes beside them,
 * and each node stands as level with what it is tied to as its column lets it be. A node is as tall as the greater of
 * what flows into it and what flows out of it; one that no link names has no place in the chart.
 *
 * Two links between the same two nodes are one flow, of what they come to together. The links have to lead one
 * way: a link from a node to itself, links that lead back to where they started, and a link that names a node the
 * chart does not have are refused.
 *
 * **Pointing at a node.** A pointer over a node points at it; a finger does by a tap, and a tap on the node it
 * points at lets go of it. With the keyboard the chart is one stop for Tab: an arrow goes to the nearest node the
 * way it points, Home and End to the first node and the last, and Escape lets go. The node is ringed, its flows
 * are drawn stronger and the others fainter, the tooltip is shown for it, and it is told to [state], as a
 * selection whose `x` is the node's key. A press, Enter or Space on it calls [onSelect].
 *
 * **Pointing at a flow.** A pointer over a flow, off the nodes, points at the flow, and a finger does by a tap: the
 * flow is drawn stronger and the others fainter, and the tooltip names its two nodes, the way it flows, with how much
 * flows. It is told to [state] as a selection whose `series` is the key of the node it leaves and whose `x` is the
 * key of the node it reaches, and a press on it calls [onSelect]. The keys go from node to node, and leave the flows
 * to the nodes' tooltips.
 *
 * **To a screen reader** the chart is its [description], then each node with what it counts for and, after it, each of
 * its flows: where it comes from or goes to, and how much. What the keys go to is said as they go to it.
 *
 * **Its size.** The chart is as wide as it is given room, and as tall as its modifier says or, given no height,
 * as the chart's style says. In a language read from the right the first column stands at the right.
 *
 * ```
 * PantrixSankeyChart(
 *     nodes = listOf(SankeyNode("search", "Search"), SankeyNode("signup", "Sign-up"), SankeyNode("left", "Left")),
 *     links = listOf(SankeyLink("search", "signup", 420), SankeyLink("search", "left", 580)),
 *     description = "Where the visitors from search go",
 *     tagKey = "visitors"
 * )
 * ```
 *
 * @param nodes the nodes. Their keys tell them apart, and two with one key are refused.
 * @param links what flows between the nodes: each from one node to another, by their keys.
 * @param modifier the chart's modifier. A height here is the chart's.
 * @param align which column each node stands in, of those it could stand in.
 * @param order the order the nodes of a column stand in: the one that keeps the flows from crossing, or as given.
 * @param names whether each node's name is written beside it, where it has room.
 * @param tooltip what is shown for the node that is pointed at: its name and what it counts for, and under them
 *   each flow into it and out of it, with the node at its other end. Its `format` writes the values; `shared` and
 *   `crosshair` are not read. `null` shows none.
 * @param export what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the
 *   chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such
 *   button.
 * @param empty what the chart shows while it has no value to draw, in the place of the theme's words for it ("No
 *   data"), which a screen reader is then not told either. `null` writes the words.
 * @param state what the reader points at: the chart's own where none is given.
 * @param description what the chart shows, in a few words, for a screen reader: the first thing it says of the
 *   chart. Left out, the chart is announced by the names of its nodes.
 * @param onSelect called with the node that is pressed: its key is its `series` and its `x`, its name its `name`
 *   and its `label`, and its `value` what it counts for; and with the flow that is pressed: the key of the node it
 *   leaves is its `series` and of the node it reaches its `x`, its `name` the two nodes' names, and its `value` how
 *   much flows.
 * @param style this chart's own geometry: the fields set here, with the theme's for the rest. A node is
 *   `nodeWidth` wide, two nodes of a column are a `nodeGap` apart, and a node's corners are as round as `barRadius`
 *   says.
 * @param colors this chart's own colours, where they are not the theme's.
 * @param labels what each node counts for, written after its name, as `format` says or short in the theme's language
 *   where it says nothing: a `format` that divides by the whole writes each node's share of it. Where the two have no
 *   room together the name is cut short and the value kept; without [names] the value stands alone. `null` writes no
 *   value beside the nodes, and the tooltip and a screen reader have it either way.
 * @param tagKey the chart's automation key: the chart is `Sankey_<tagKey>`, its nodes and flows together
 *   `Sankey_<tagKey>.Plot`, a node `Sankey_<tagKey>.Node_<number>`, counted from one, column by column and in each
 *   from the top down, and the tooltip `Sankey_<tagKey>.Tooltip`. A press on a node is reported as a `Sankey`
 *   `select` event with the node's key, and a press on a flow with the keys of its two nodes, `from>to`. Nothing of
 *   the values is reported.
 */
@PantrixComponent(
    name = "SankeyChart",
    category = "chart",
    description = "What flows from where to where: nodes in columns and between them bands as wide as what flows, " +
        "set out from the links alone, with a tooltip for the node pointed at and every node reachable by keys and " +
        "by a screen reader.",
    keywords = ["flow diagram", "alluvial", "flows", "transfers", "budget flow"]
)
@PantrixExample(
    title = "Where visitors come from and what they go on to",
    code = """
PantrixSankeyChart(
    nodes = listOf(
        SankeyNode("search", stringResource(R.string.search)),
        SankeyNode("social", stringResource(R.string.social)),
        SankeyNode("signup", stringResource(R.string.signup)),
        SankeyNode("left", stringResource(R.string.left))
    ),
    links = listOf(
        SankeyLink("search", "signup", report.searchSignups),
        SankeyLink("search", "left", report.searchLeft),
        SankeyLink("social", "signup", report.socialSignups),
        SankeyLink("social", "left", report.socialLeft)
    ),
    description = stringResource(R.string.visitor_flows),
    tagKey = "visitors"
)
"""
)
@PantrixExample(
    title = "Nodes and links read from rows, with a node that is pressed",
    code = """
PantrixSankeyChart(
    nodes = accounts.map { SankeyNode(it.id, it.name) },
    links = transfers.map { SankeyLink(from = it.source, to = it.target, value = it.amount) },
    onSelect = { node -> openAccount(node.series) },
    tagKey = "budget"
)
"""
)
@PantrixExample(
    title = "Each node with its share of the whole, and those who left in a colour of their own",
    code = """
val strings = PantrixTheme.strings
PantrixSankeyChart(
    nodes = steps.map { SankeyNode(it.id, it.name) },
    links = moves.map { move ->
        val color = if (move.left) PantrixTheme.colors.danger.color else Color.Unspecified
        SankeyLink(from = move.source, to = move.target, value = move.visitors, color = color)
    },
    labels = ChartDataLabels(format = { strings.percent(it / visitors) }),
    tagKey = "journeys"
)
"""
)
@Composable
public fun PantrixSankeyChart(
    nodes: List<SankeyNode>,
    links: List<SankeyLink>,
    modifier: Modifier = Modifier,
    align: SankeyAlign = SankeyAlign.Justify,
    order: SankeyOrder = SankeyOrder.Untangled,
    names: Boolean = true,
    tooltip: ChartTooltip? = ChartTooltip(),
    export: ChartExport? = null,
    empty: (@Composable () -> Unit)? = null,
    state: ChartState = rememberChartState(),
    description: String? = null,
    onSelect: ((ChartPoint) -> Unit)? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null,
    labels: ChartDataLabels? = null,
    tagKey: String? = null
) {
    val tag = rememberPantrixTestTag("Sankey", tagKey = tagKey)
    val resolved = PantrixTheme.style(ChartStyle, style)
    val paint = colors.orTheme()
    val patterns = resolved.drawsPatterns()
    val look = remember(resolved, paint, tag, patterns) { ChartLook(resolved, paint, tag, patterns = patterns) }
    val strings = PantrixTheme.strings
    val model = remember(nodes, links, align, order) { SankeyModel(nodes, links, align, order) }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val words = remember(strings, tooltip?.format, names, rtl, labels) {
        SankeyWords(strings, tooltip?.format, names, rtl, labels)
    }
    val density = LocalDensity.current
    val drawn = remember(resolved, density) {
        with(density) { SankeyNodes(resolved.nodeWidth.toPx(), resolved.nodeGap.toPx()) }
    }
    val parts = remember(model, look, words, drawn) { SankeyParts(model, look, words, drawn) }
    TileBox(
        parts = parts,
        frame = TileFrame(
            legend = null,
            side = null,
            tooltip = tooltip,
            component = "Sankey",
            part = "Node",
            empty = empty,
            export = export
        ),
        state = state,
        description = description ?: strings.chartOf(nodes.map { it.name }),
        onSelect = onSelect,
        modifier = modifier
    )
}
