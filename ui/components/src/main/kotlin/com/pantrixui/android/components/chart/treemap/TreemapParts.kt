package com.pantrixui.android.components.chart.treemap

import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.common.ChartColorScale
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.patternOf
import com.pantrixui.android.components.chart.heatmap.HeatmapShades
import com.pantrixui.android.components.chart.tile.TileGeometry
import com.pantrixui.android.components.chart.tile.TileParts
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.foundation.l10n.PantrixStrings

/**
 * How a treemap writes its values.
 *
 * @property strings The theme's language: how a number and a share of a hundred are written.
 * @property format How a value is written in the tooltip and to a screen reader, where the tooltip says.
 * @property labels What is written in the tiles, where anything is.
 */
@Stable
internal class TreemapWords(
    val strings: PantrixStrings,
    val format: ((Double) -> String)?,
    val labels: ChartDataLabels?
) {
    /** A value as the tooltip, a screen reader and the scale have it. */
    fun value(of: Double): String = format?.invoke(of) ?: strings.decimal(of)
}

/**
 * What a treemap is drawn from, once its items are counted and its words are known.
 *
 * @property model The blocks and their tiles.
 * @property look The style, the colours and the tag.
 * @property words How its values are written.
 * @param scale What shades the tiles by their values, where anything does.
 */
@Stable
internal class TreemapParts(
    val model: TreemapModel,
    override val look: ChartLook,
    val words: TreemapWords,
    scale: ChartColorScale?
) : TileParts {
    override val indexes: List<Int> = model.leaves.indices.toList()

    /** How a tile's value becomes its shade, between the scale's ends or the least and the most of the tiles. */
    val shades: HeatmapShades? = scale?.let {
        val values = model.leaves.map(TreemapLeaf::value)
        HeatmapShades(it, values.minOrNull(), values.maxOrNull(), look)
    }

    /**
     * The colour of the tile [index]: the shade of its value, where the treemap has a scale; or else its own, or its
     * block's, which is the block's own or the chart colour of the block's place among the items it was given.
     */
    fun colorOf(index: Int): Color {
        val leaf = model.leaves[index]
        val group = model.groups[leaf.group]
        return shades?.shadeOf(leaf.value) ?: leaf.color.takeOrElse { look.paint.of(group.place, group.color) }
    }

    /** The texture of the tile [index]: its own, or its block's, which is the block's own or its turn by its place. */
    override fun patternOf(index: Int): ChartPattern {
        val leaf = model.leaves[index]
        val group = model.groups[leaf.group]
        return patternOf(group.place, leaf.pattern ?: group.pattern, look.patterns)
    }

    /**
     * The tile [index] as it is handed to a tooltip and to a press: its value as the treemap writes it, with its
     * share of the whole after it.
     */
    override fun pointAt(index: Int): ChartPoint? {
        val leaf = model.leaves.getOrNull(index) ?: return null
        val value = words.value(leaf.value)
        val share = words.strings.percent(leaf.value / model.total, fractionDigits = 1)
        return ChartPoint(leaf.key, leaf.name, leaf.key, leaf.name, leaf.value, "$value ($share)", colorOf(index))
    }

    /** The name of the group the tile [index] lies in, where it lies in one. */
    override fun headingOf(index: Int): String? =
        model.leaves.getOrNull(index)?.let { model.groups[it.group] }?.takeIf { it.headed }?.name

    override fun said(index: Int): String? = pointAt(index)?.let { point ->
        val whose = listOfNotNull(headingOf(index), point.name).joinToString(words.strings.listSeparator)
        words.strings.named(whose, point.text)
    }

    override fun reported(index: Int): String = model.leaves[index].key

    override fun selectionOf(index: Int): ChartSelection = ChartSelection(model.leaves[index].key)

    override fun indexOf(selection: ChartSelection?): Int = model.indexOf(selection?.x)

    override fun lay(
        size: IntSize,
        room: TileRoom
    ): TileGeometry = layTiles(size, room)
}
