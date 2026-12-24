package com.pantrixui.android.components.chart.treemap

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.common.ChartColorScale
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLegend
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
import com.pantrixui.android.components.chart.heatmap.HeatmapScaleBar
import com.pantrixui.android.components.chart.heatmap.HeatmapScalePicture
import com.pantrixui.android.components.chart.tile.TileBox
import com.pantrixui.android.components.chart.tile.TileFrame
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * One item of a [PantrixTreemap]: a tile with a value, or a group of tiles.
 *
 * ```
 * TreemapItem("docs", "Documents", 12)
 * TreemapItem(
 *     key = "design",
 *     name = "Design",
 *     children = listOf(TreemapItem("ui", "Interface", 42), TreemapItem("brand", "Brand", 18))
 * )
 * ```
 *
 * An item with no [children] is a tile, as large as its [value] is of all the values. An item with children is a
 * group: its tiles are its children, they lie together under its name, and what it counts for is what they count
 * for together; a value given to a group is not read. A child that has children of its own is one tile, which
 * counts for all of them.
 *
 * Two items are the same item where everything they were built from is the same.
 *
 * @property key What tells the item from the others, and stays the same while its value changes: what a selection
 *   names and what an event reports. Written as a test tag's key is, in small letters and digits.
 * @property name What it is called: in its tile, over its group, in the tooltip and to a screen reader.
 * @property value How much it counts for. An item whose value is no number, or is not over nought, has no tile.
 * @property color The colour it is drawn in. Left out, a tile has its group's colour, and an item the treemap was
 *   given the theme's chart colour for its place among them: the first of them for the first.
 * @property children The tiles of a group.
 * @property pattern The texture it is drawn with besides its colour. Left out, a tile has its group's, and an item the
 *   treemap was given none, or where the chart's patterns are on (`ChartStyle.patterns`), its turn by its place among
 *   them: none for the first.
 */
@Immutable
public class TreemapItem(
    public val key: String,
    public val name: String,
    public val value: Number? = null,
    public val color: Color = Color.Unspecified,
    public val children: List<TreemapItem> = emptyList(),
    public val pattern: ChartPattern? = null
) {
    private val all: List<Any?> get() = listOf(key, name, value, color, children, pattern)

    override fun equals(other: Any?): Boolean = this === other || (other is TreemapItem && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "TreemapItem(key=$key, name=$name, value=$value, children=${children.size})"
}

/**
 * A treemap: a box cut into tiles, each as large as its value is of the whole. It suits a whole of many parts,
 * where a pie would have too many slices to read: the folders of a disk, a budget by its lines, a market by its
 * companies. What is large is seen at once, and the small parts still have their place.
 *
 * The chart is given its [items]. Each of them is a tile, or a group whose own items are its tiles: a group's
 * tiles lie together in a block, in the group's colour, with the group's name over them where the block has room
 * for it. The blocks are set out the largest first from where lines start, and in each block its tiles the
 * largest first, every tile as near a square as the cutting lets it be. An item that counts for nothing has no
 * tile.
 *
 * A tile has its name and its value written in it where it has room for them, in the one of black and white that
 * reads better on its colour; a tile too small for its name has neither, and the [tooltip] and a screen reader
 * still have both.
 *
 * **Shaded by value.** Given a [scale], every tile is drawn in the shade of its value along it, as a heatmap's cells
 * are, whatever colour its item or its group names: the larger a tile, the further along the scale, so that two
 * tiles of nearly one size, or of two blocks far apart, are still told apart at a glance. The blocks still lie
 * together under their groups' names, a tile keeps its group's texture, and the [legend] shows the scale with its
 * least and its most.
 *
 * **Pointing at a tile.** A pointer over a tile points at it; a finger does by a tap, and a tap on the tile it
 * points at lets go of it. With the keyboard the chart is one stop for Tab: an arrow goes to the nearest tile the
 * way it points, Home and End to the largest tile and the last, and Escape lets go. The tile is ringed, the
 * tooltip shown for it, and it is told to [state], as a selection whose `x` is the item's key. A press, Enter or
 * Space on it calls [onSelect].
 *
 * **To a screen reader** the chart is its [description], then each tile with its group, its name, its value and its
 * share of the whole, the largest block first. A chart of more than two hundred tiles is told by its description alone.
 * What the keys go to is said as they go to it.
 *
 * **Its size.** The chart is as wide as it is given room, and as tall as its modifier says or, given no height,
 * as the chart's style says.
 *
 * In a language read from the right the largest tile lies at the right.
 *
 * ```
 * PantrixTreemap(
 *     items = listOf(TreemapItem("photos", "Photos", 48), TreemapItem("video", "Video", 31)),
 *     description = "What fills the disk",
 *     tagKey = "disk"
 * )
 * ```
 *
 * @param items the tiles and the groups of tiles. Their keys tell the tiles apart, and two tiles with one key are
 *   refused.
 * @param modifier the chart's modifier. A height here is the chart's.
 * @param scale what shades the tiles by their values, as a heatmap's scale does its cells: where it names no ends,
 *   they are the least and the most of the tiles' values. `null`, each tile has its own colour or its group's.
 * @param labels what is written in the tiles: each tile's name, and under it its value, written as `format` says
 *   or short where it says nothing. `null` writes nothing in them.
 * @param legend where the scale of shades stands, where the treemap has a [scale]: without one there is nothing
 *   for it to show. `null` shows none.
 * @param tooltip what is shown for the tile that is pointed at: its group as the heading, where it lies in one,
 *   and under it its name and its value with its share of the whole. A tile has no place to share and no line
 *   through it: `shared` and `crosshair` are not read. `null` shows none.
 * @param export what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the
 *   chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such
 *   button. The scale of shades stands under the tiles in the file.
 * @param empty what the chart shows while it has no value to draw, in the place of the theme's words for it ("No
 *   data"), which a screen reader is then not told either. `null` writes the words.
 * @param state what the reader points at: the chart's own where none is given.
 * @param description what the chart shows, in a few words, for a screen reader: the first thing it says of the
 *   chart. Left out, the chart is announced by the names of the items it was given.
 * @param onSelect called with the tile that is pressed: its key is its `series` and its `x`, its name its `name`
 *   and its `label`, and its `text` its value with its share of the whole after it.
 * @param style this chart's own geometry: the fields set here, with the theme's for the rest. Two tiles are a
 *   `sliceGap` apart, and their corners as round as `barRadius` says.
 * @param colors this chart's own colours, where they are not the theme's.
 * @param tagKey the chart's automation key: the chart is `Treemap_<tagKey>`, its tiles together
 *   `Treemap_<tagKey>.Plot`, a tile `Treemap_<tagKey>.Tile_<number>`, counted from one as the tiles are laid out,
 *   the scale `Treemap_<tagKey>.Legend` and the tooltip `Treemap_<tagKey>.Tooltip`. A press on a tile is reported
 *   as a `Treemap` `select` event with the item's key. Nothing of the values is reported.
 */
@PantrixComponent(
    name = "Treemap",
    category = "chart",
    description = "A box cut into tiles, each as large as its value is of the whole, in groups with their names " +
        "over them, with a tooltip for the tile pointed at and every tile reachable by keys and by a screen reader.",
    keywords = ["tree map", "nested rectangles", "hierarchy chart", "space usage", "proportions"]
)
@PantrixExample(
    title = "What fills a disk",
    code = """
PantrixTreemap(
    items = folders.map { TreemapItem(it.id, it.name, it.megabytes) },
    description = stringResource(R.string.disk_usage),
    tagKey = "disk"
)
"""
)
@PantrixExample(
    title = "Groups with their tiles",
    code = """
PantrixTreemap(
    items = departments.map { department ->
        TreemapItem(
            key = department.id,
            name = department.name,
            children = department.teams.map { TreemapItem(it.id, it.name, it.budget) }
        )
    },
    tagKey = "budget"
)
"""
)
@PantrixExample(
    title = "Shaded by size",
    code = """
PantrixTreemap(
    items = folders.map { TreemapItem(it.id, it.name, it.megabytes) },
    scale = ChartColorScale(low = Color(0xFFFFF3B0), color = Color(0xFFB3261E)),
    tagKey = "shaded"
)
"""
)
@Composable
public fun PantrixTreemap(
    items: List<TreemapItem>,
    modifier: Modifier = Modifier,
    scale: ChartColorScale? = null,
    labels: ChartDataLabels? = ChartDataLabels(),
    legend: ChartLegend? = ChartLegend(),
    tooltip: ChartTooltip? = ChartTooltip(),
    export: ChartExport? = null,
    empty: (@Composable () -> Unit)? = null,
    state: ChartState = rememberChartState(),
    description: String? = null,
    onSelect: ((ChartPoint) -> Unit)? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null,
    tagKey: String? = null
) {
    val tag = rememberPantrixTestTag("Treemap", tagKey = tagKey)
    val resolved = PantrixTheme.style(ChartStyle, style)
    val paint = colors.orTheme()
    val patterns = resolved.drawsPatterns()
    val look = remember(resolved, paint, tag, patterns) { ChartLook(resolved, paint, tag, patterns = patterns) }
    val strings = PantrixTheme.strings
    val model = remember(items) { TreemapModel(items) }
    val words = remember(strings, tooltip?.format, labels) { TreemapWords(strings, tooltip?.format, labels) }
    val parts = remember(model, look, words, scale) { TreemapParts(model, look, words, scale) }
    val shown = legend?.takeIf { model.leaves.isNotEmpty() }
    TileBox(
        parts = parts,
        frame = TileFrame(
            legend = shown.takeIf { scale != null },
            side = parts.shades?.let { shades ->
                shown?.let { { at -> HeatmapScaleBar(shades, words::value, it, at) } }
            },
            tooltip = tooltip,
            component = "Treemap",
            part = "Tile",
            empty = empty,
            export = export,
            pictured = parts.shades?.takeIf { shown != null }?.let { shades ->
                { writing -> HeatmapScalePicture(shades, words::value, writing) }
            }
        ),
        state = state,
        description = description ?: strings.chartOf(items.map { it.name }),
        onSelect = onSelect,
        modifier = modifier
    )
}
