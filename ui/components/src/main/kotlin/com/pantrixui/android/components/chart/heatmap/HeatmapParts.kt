package com.pantrixui.android.components.chart.heatmap

import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.cartesian.ChartAxis
import com.pantrixui.android.components.chart.common.ChartColorScale
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.wholeOf
import com.pantrixui.android.components.chart.tile.NONE
import com.pantrixui.android.components.chart.tile.TileGeometry
import com.pantrixui.android.components.chart.tile.TileParts
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.foundation.l10n.PantrixStrings

/**
 * How a heatmap writes what it shows.
 *
 * @property strings The theme's language: how a number is written.
 * @property xAxis The columns: whether their names are written, and how.
 * @property yAxis The rows, in the same way.
 * @property format How a value is written in the tooltip and to a screen reader, where the tooltip says.
 * @property labels What is written in the cells, where anything is.
 */
@Stable
internal class HeatmapWords(
    val strings: PantrixStrings,
    val xAxis: ChartAxis?,
    val yAxis: ChartAxis?,
    val format: ((Double) -> String)?,
    val labels: ChartDataLabels?
) {
    /** A column or a row as it is written: by its [axis]' own way, or as it writes itself. */
    fun name(
        of: Any,
        axis: ChartAxis?
    ): String = axis?.label?.invoke(of) ?: of.toString()

    /** The column [index] of [model] as it is written. */
    fun column(
        model: HeatmapModel,
        index: Int
    ): String = name(model.columns[index], xAxis)

    /** The row [index] of [model] as it is written. */
    fun row(
        model: HeatmapModel,
        index: Int
    ): String = name(model.rows[index], yAxis)

    /** A value as the tooltip and a screen reader have it. */
    fun value(of: Double): String = format?.invoke(of) ?: strings.decimal(of)

    /** A value as it is written in its cell, short where the heatmap's labels do not say how. */
    fun label(of: Double): String? = labels?.let { it.format?.invoke(of) ?: strings.compact(of) }
}

/**
 * What a heatmap is drawn from, once its data are read and its words are known.
 *
 * @property model The data: the columns, the rows, and what fills each cell.
 * @property scale How a value becomes a shade.
 * @property look The style, the colours and the tag.
 * @property words How it writes what it shows.
 */
@Stable
internal class HeatmapParts(
    val model: HeatmapModel,
    val scale: ChartColorScale,
    override val look: ChartLook,
    val words: HeatmapWords,
    val plain: Set<Any> = emptySet()
) : TileParts {
    /** The data whose cells are shaded: those of the columns that are not plain. */
    private val shaded: List<Int> = model.filled.filterNot(::isPlain)

    /** How a value becomes a shade, between the scale's ends or the least and the most of the shaded values. */
    val shades: HeatmapShades = HeatmapShades(
        scale,
        shaded.minOfOrNull { model.values[it] },
        shaded.maxOfOrNull { model.values[it] },
        look
    )

    override val indexes: List<Int> get() = model.filled

    /** Whether the datum [index] is in one of the [plain] columns, whose cells are not shaded. */
    fun isPlain(index: Int): Boolean =
        plain.isNotEmpty() && model.cellOf(index)?.let { model.columns[it.first] in plain } == true

    /** What the cell of the datum [index] is filled with: its shade, or the chart's ground in a plain column. */
    fun colorOf(index: Int): Color = if (isPlain(index)) look.paint.ground else shades.shadeOf(model.values[index])

    override fun pointAt(index: Int): ChartPoint? = model.cellOf(index)?.let { (column, row) ->
        val value = model.values[index]
        val (across, down) = words.column(model, column) to words.row(model, row)
        ChartPoint("", down, index, across, value, words.value(value), colorOf(index))
    }

    override fun headingOf(index: Int): String? = model.cellOf(index)?.let { words.column(model, it.first) }

    override fun said(index: Int): String? = pointAt(index)?.let {
        words.strings.named(listOf(it.label, it.name).joinToString(words.strings.listSeparator), it.text)
    }

    override fun reported(index: Int): String = "${index + 1}"

    override fun selectionOf(index: Int): ChartSelection = ChartSelection(index)

    override fun indexOf(selection: ChartSelection?): Int =
        wholeOf(selection?.x)?.takeIf { model.cellOf(it) != null } ?: NONE

    override fun lay(
        size: IntSize,
        room: TileRoom
    ): TileGeometry = layCells(size, room)
}
