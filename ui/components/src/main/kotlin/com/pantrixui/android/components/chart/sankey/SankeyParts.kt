package com.pantrixui.android.components.chart.sankey

import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.patternOf
import com.pantrixui.android.components.chart.tile.NONE
import com.pantrixui.android.components.chart.tile.TileGeometry
import com.pantrixui.android.components.chart.tile.TileParts
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.foundation.l10n.PantrixStrings

/**
 * How a sankey writes its values.
 *
 * @property strings The theme's language: how a number is written, and what a flow into a node and out of one is
 *   called.
 * @property format How a value is written in the tooltip and to a screen reader, where the tooltip says.
 * @property names Whether the nodes' names are written beside them.
 * @property rtl Whether the chart is read from the right: a flow's name then has its arrow point to the left, the
 *   way the chart's columns go, from the node it leaves, written first and so at the right, to the one it reaches.
 * @property labels How what a node counts for is written after its name, or null where it is not.
 */
@Stable
internal class SankeyWords(
    val strings: PantrixStrings,
    val format: ((Double) -> String)?,
    val names: Boolean,
    val rtl: Boolean,
    val labels: ChartDataLabels? = null
) {
    /** [amount] as the sankey writes it: as the tooltip says, or else in the theme's language. */
    fun written(amount: Double): String = format?.invoke(amount) ?: strings.decimal(amount)

    /**
     * [amount] as it stands beside a node: as the labels write it, or short in the theme's language where they do not
     * say. Null where no value stands there, and where the labels write nothing for this one.
     */
    fun beside(amount: Double): String? {
        val asked = labels ?: return null
        return (asked.format?.invoke(amount) ?: strings.compact(amount)).ifEmpty { null }
    }
}

/**
 * What a sankey is drawn from, once its flows are counted and its words are known.
 *
 * @property model The nodes, their flows and their columns.
 * @property look The style, the colours and the tag.
 * @property words How its values are written.
 * @property nodes How wide a node is and how far apart two of a column are, in pixels.
 */
@Stable
internal class SankeyParts(
    val model: SankeyModel,
    override val look: ChartLook,
    val words: SankeyWords,
    val nodes: SankeyNodes
) : TileParts {
    /** The nodes that have a place in the chart: column by column, and in each from the top down. */
    override val indexes: List<Int> = model.columns.flatten()

    /** The colour of the node [node]: its own, or the chart colour of its place among the nodes. */
    fun colorOf(node: Int): Color = look.paint.of(node, model.nodes[node].color)

    /**
     * The value [index] as it is handed to a tooltip and to a press. A node: what it counts for, as the sankey writes
     * it. A flow, counted after the nodes: the node it leaves is its `series`, the node it reaches its `x`, and it is
     * called by the two, the way it flows; it is in its own colour, or that of the node it leaves.
     */
    override fun pointAt(index: Int): ChartPoint? {
        val flow = flowAt(index) ?: return nodeAt(index)
        val from = model.nodes[flow.from]
        val to = model.nodes[flow.to]
        val name = "${from.name} ${if (words.rtl) BACK else ON} ${to.name}"
        return ChartPoint(from.key, name, to.key, name, flow.amount, words.written(flow.amount), colorOf(flow))
    }

    /**
     * The rows of the tooltip of the node [index]: the node with what it counts for, then each flow into it, named
     * by the node it comes from, and each flow out of it, named by the node it goes to. A flow's row is in the
     * flow's own colour, or in that of the node at its other end where it has none. A flow's tooltip has its own row
     * alone: no flow comes into a flow.
     */
    override fun rowsOf(index: Int): List<ChartPoint> {
        val node = pointAt(index) ?: return emptyList()
        val into = model.flows.filter { it.to == index }.map { flowOf(it, it.from, words.strings::flowFrom) }
        val out = model.flows.filter { it.from == index }.map { flowOf(it, it.to, words.strings::flowTo) }
        return listOf(node) + into + out
    }

    /** A node's name is in the first row of its tooltip: the card has no heading. */
    override fun headingOf(index: Int): String? = null

    /** A node to a screen reader: its name and what it counts for, then each of its flows with where it leads. */
    override fun said(index: Int): String? = rowsOf(index).takeIf { it.isNotEmpty() }?.let { rows ->
        rows.joinToString(words.strings.sentenceSeparator) { words.strings.named(it.name, it.text) }
    }

    /** A node by its key, and a flow by the keys of the node it leaves and the node it reaches. */
    override fun reported(index: Int): String =
        flowAt(index)?.let { "${model.nodes[it.from].key}$REPORTED${model.nodes[it.to].key}" } ?: model.nodes[index].key

    /** A node by its key as the selection's `x`; a flow by the node it reaches as `x` and the one it leaves. */
    override fun selectionOf(index: Int): ChartSelection = flowAt(index)?.let {
        ChartSelection(model.nodes[it.to].key, series = model.nodes[it.from].key)
    } ?: ChartSelection(model.nodes[index].key)

    override fun indexOf(selection: ChartSelection?): Int {
        val from = selection?.series ?: return model.indexOf(selection?.x)
        val place = model.flows.indexOfFirst { flow ->
            model.nodes[flow.from].key == from && model.nodes[flow.to].key == selection.x
        }
        return if (place < 0) NONE else model.nodes.size + place
    }

    /** The texture of the value [index]'s fill: of a flow, the node it leaves. */
    override fun patternOf(index: Int): ChartPattern {
        val node = flowAt(index)?.from ?: index
        return patternOf(node, model.nodes[node].pattern, look.patterns)
    }

    override fun lay(
        size: IntSize,
        room: TileRoom
    ): TileGeometry = layNodes(size, room)
}

/** The colour [flow] is drawn in: its own, or that of the node it leaves. */
internal fun SankeyParts.colorOf(flow: Flow): Color = flow.color.takeOrElse { colorOf(flow.from) }

/** The flow that is the value [index], counted after the nodes, or null where it is a node or nothing. */
private fun SankeyParts.flowAt(index: Int): Flow? =
    if (index < model.nodes.size) null else model.flows.getOrNull(index - model.nodes.size)

/** The node [index] as a point: what it counts for, as the sankey writes it. Null for one that counts for nothing. */
private fun SankeyParts.nodeAt(index: Int): ChartPoint? {
    val node = model.nodes.getOrNull(index)?.takeIf { model.totals[index] > 0.0 } ?: return null
    val total = model.totals[index]
    return ChartPoint(node.key, node.name, node.key, node.name, total, words.written(total), colorOf(index))
}

/** A flow as a row of a tooltip: called by [name] after the node at its [other] end, with what flows. */
private fun SankeyParts.flowOf(
    flow: Flow,
    other: Int,
    name: (String) -> String
): ChartPoint {
    val end = model.nodes[other]
    val text = words.written(flow.amount)
    val color = flow.color.takeOrElse { colorOf(other) }
    return ChartPoint(end.key, name(end.name), end.key, end.name, flow.amount, text, color)
}

/**
 * How a sankey's nodes are drawn, in pixels.
 *
 * @property width How wide a node is.
 * @property gap Between two nodes of a column.
 */
internal class SankeyNodes(
    val width: Float,
    val gap: Float
)

/** The way a flow goes, between the names of its two nodes: to the right, and to the left where it is read so. */
private const val ON = "\u2192"
private const val BACK = "\u2190"

/** What stands between the keys of a flow's two nodes where a press on it is reported. */
private const val REPORTED = ">"
