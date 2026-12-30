package com.pantrixui.android.components.chart.metergroup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendEntries
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartWithTools
import com.pantrixui.android.components.chart.common.DrawnSize
import com.pantrixui.android.components.chart.common.LegendEntry
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.components.chart.common.checkChartContrast
import com.pantrixui.android.components.chart.common.drawPattern
import com.pantrixui.android.components.chart.common.drawsPatterns
import com.pantrixui.android.components.chart.common.exportTools
import com.pantrixui.android.components.chart.common.orTheme
import com.pantrixui.android.components.chart.common.patternOf
import com.pantrixui.android.components.chart.common.rememberChartReport
import com.pantrixui.android.components.chart.common.rememberChartWriting
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.components.chart.export.PictureLegend
import com.pantrixui.android.foundation.l10n.PantrixStrings
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * One of the amounts a [PantrixMeterGroup] sets side by side on its bar.
 *
 * ```
 * MeterItem("photos", "Photos", 24)
 * ```
 *
 * Two are the same item where everything they were built from is the same; a whole number and the same number with
 * a fraction of nought are one value.
 *
 * @property key What tells the item from the others of its group, and stays the same while its value changes.
 *   Written as a test tag's key is, in small letters and digits.
 * @property name What the item is called, in the legend and to a screen reader.
 * @property value How much of the bar the item takes, counted in what the bar's `max` is counted in. An item whose
 *   value is no number, or is not over nought, takes none of it, and keeps its name in the legend.
 * @property color The colour the item is drawn in. Left out, it is the theme's chart colour for its place among the
 *   group's items.
 * @property pattern The texture the item is drawn with besides its colour. Left out, none, and where the group's
 *   patterns are on (`ChartStyle.patterns`), its turn by its place among the items: none for the first.
 */
@Immutable
public class MeterItem(
    public val key: String,
    public val name: String,
    public val value: Number?,
    public val color: Color = Color.Unspecified,
    public val pattern: ChartPattern? = null
) {
    /** Everything an item is: two that agree in all of it are one item. */
    private val all: List<Any?> get() = listOf(key, name, value?.toDouble(), color, pattern)

    override fun equals(other: Any?): Boolean = this === other || (other is MeterItem && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String = "MeterItem(key=$key, name=$name, value=$value)"
}

/**
 * A meter group: several amounts of one whole, side by side on one bar. What a storage is filled with, how a budget
 * is spent: the parts are read against each other and against what is left.
 *
 * The bar is as long as [max]. Each of the [items] takes as much of it as its value, one after the other from
 * where lines start, in the theme's chart colour for its place unless it names its own; what no item takes shows
 * the bar's track. What the items come to past [max] is cut off at the bar's end.
 *
 * The [legend] writes each item's name with its value after it, beside a patch of its colour. It stands above the
 * bar or under it: a legend at the start is above, and one at the end under. Its entries are no switches here: a
 * meter group shows what it is given.
 *
 * **To a screen reader** the bar is a picture with its [description], and the legend's entries say the items. A
 * group with no legend says the items with the bar.
 *
 * In a language read from the right the first item stands at the right.
 *
 * ```
 * PantrixMeterGroup(
 *     items = listOf(
 *         MeterItem("apps", "Apps", 16),
 *         MeterItem("photos", "Photos", 24),
 *         MeterItem("system", "System", 10)
 *     ),
 *     max = 64,
 *     format = { "${it.toInt()} GB" },
 *     description = "Storage",
 *     tagKey = "storage"
 * )
 * ```
 *
 * @param items the amounts, in the order they lie on the bar. Their keys tell them apart, and two with one key are
 *   refused.
 * @param modifier the group's modifier.
 * @param max how much the whole bar is: more than nought.
 * @param format how a value is written in the legend. Left out, it is written as a number in the theme's language.
 * @param legend where the names of the items stand, above the bar or under it. `null` shows none.
 * @param export what lets the reader take the chart out of the app as a PNG, an SVG or a PDF: a button over the
 *   chart makes the file of it as it is and hands it over (see `ChartExport`). `null`, the chart has no such
 *   button. The legend stands under the bar in the file.
 * @param description what the bar measures, in a few words, for a screen reader.
 * @param style this group's own geometry: the fields set here, with the theme's for the rest.
 * @param colors this group's own colours, where they are not the theme's.
 * @param tagKey the group's automation key: the group is `MeterGroup_<tagKey>`, its bar `MeterGroup_<tagKey>.Bar`
 *   and the legend's entry of an item `MeterGroup_<tagKey>.Legend_<item's key>`.
 */
@PantrixComponent(
    name = "MeterGroup",
    category = "chart",
    description = "Several amounts of one whole, side by side on one bar, with a legend that writes each amount " +
        "beside its colour.",
    keywords = ["stacked progress", "usage bar", "storage bar", "segmented bar", "quota"]
)
@PantrixExample(
    title = "What a whole is filled with",
    code = """
PantrixMeterGroup(
    items = usage.map { MeterItem(it.id, it.name, it.gigabytes) },
    max = capacity,
    format = { "${'$'}{it.toInt()} GB" },
    description = stringResource(R.string.storage),
    tagKey = "storage"
)
"""
)
@PantrixExample(
    title = "With its legend above it",
    code = """
PantrixMeterGroup(
    items = spending.map { MeterItem(it.id, it.name, it.share) },
    legend = ChartLegend(position = ChartLegendPosition.Top, alignment = ChartLegendAlignment.Start),
    tagKey = "budget"
)
"""
)
@Composable
public fun PantrixMeterGroup(
    items: List<MeterItem>,
    modifier: Modifier = Modifier,
    max: Number = 100,
    format: ((Double) -> String)? = null,
    legend: ChartLegend? = ChartLegend(),
    export: ChartExport? = null,
    description: String? = null,
    style: ChartStyle? = null,
    colors: ChartColors? = null,
    tagKey: String? = null
) {
    val tag = rememberPantrixTestTag("MeterGroup", tagKey = tagKey)
    val resolved = PantrixTheme.style(ChartStyle, style)
    val paint = colors.orTheme()
    val patterns = resolved.drawsPatterns()
    val look = remember(resolved, paint, tag, patterns) { ChartLook(resolved, paint, tag, patterns = patterns) }
    val strings = PantrixTheme.strings
    val meter = remember(items, max, format, strings, paint, patterns) {
        Meter(items, max.toDouble(), paint::of, patterns, strings) { format?.invoke(it) ?: strings.decimal(it) }
    }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    // The legend's entries are no switches in a group.
    val names = legend?.let { ChartLegend(it.position, it.alignment, toggles = false) }
    val above = names?.position == ChartLegendPosition.Top || names?.position == ChartLegendPosition.Start
    val entries: @Composable () -> Unit = {
        // Across the bar's whole width: an alignment is where in it the entries stand.
        if (names != null) ChartLegendEntries(meter.entries, names, look, onToggle = {}, Modifier.fillMaxWidth())
    }
    val drawn = remember { DrawnSize() }
    // What the legend is written with in a file, for a group that can be taken out of the app.
    val writing = if (export != null) rememberChartWriting() else null
    val tools = exportTools(export, look, rememberChartReport(tag, component = "MeterGroup")) { of ->
        val legendOf = writing?.let { PictureLegend(if (names != null) meter.entries else emptyList(), look, it) }
        of.picture(drawn.size, legendOf) { drawMeter(meter, look, rtl) }
    }
    ChartWithTools(tools, resolved.labelGap, modifier.pantrixTestTag(tag).checkChartContrast(paint)) { laid ->
        Column(
            modifier = laid,
            verticalArrangement = Arrangement.spacedBy(resolved.legendGap)
        ) {
            if (above) entries()
            Box(
                Modifier
                    .pantrixTestTag("$tag.Bar")
                    .fillMaxWidth()
                    .height(resolved.meterHeight)
                    .onSizeChanged { drawn.size = it }
                    .semantics {
                        contentDescription = meter.said(description ?: strings.chart, withItems = names == null)
                        role = Role.Image
                    }
                    .drawBehind { drawMeter(meter, look, rtl) }
            )
            if (!above) entries()
        }
    }
}

/**
 * A part of a meter's bar.
 *
 * @property index Which of the group's items it is, counted from nought.
 * @property from Where it begins along the bar, nought to one.
 * @property to Where it ends.
 */
@Immutable
internal data class MeterPart(
    val index: Int,
    val from: Float,
    val to: Float
)

/**
 * A group's items as they lie on its bar and as they are written.
 *
 * @property items The items, as they were given.
 * @property max How much the whole bar is.
 * @property colorOf The colour of an item at a place, which names its own or none.
 * @property patterns Whether the items take textures in turn.
 * @property strings The theme's language: how what is written and said is joined.
 * @property write How a value is written.
 */
@Immutable
internal class Meter(
    val items: List<MeterItem>,
    val max: Double,
    private val colorOf: (Int, Color) -> Color,
    private val patterns: Boolean,
    private val strings: PantrixStrings,
    private val write: (Double) -> String
) {
    init {
        require(max.isFinite() && max > 0.0) { "The whole a meter group's bar is counts for more than nought: $max" }
        val twice = items.groupingBy { it.key }.eachCount().filterValues { it > 1 }.keys
        require(twice.isEmpty()) { "The items of a meter group are told apart by their keys, and two share: $twice" }
    }

    /** The parts of the bar the items take, one after the other: none for an item that counts for nothing. */
    val parts: List<MeterPart> = partsOf(items.map { it.amount }, max)

    /** The colour of the item at [index]. */
    fun colorAt(index: Int): Color = colorOf(index, items[index].color)

    /** The texture of the item at [index]: its own, or its turn where the group draws patterns. */
    fun patternAt(index: Int): ChartPattern = patternOf(index, items[index].pattern, patterns)

    /** What an item says of itself: its name, and its value after it where it has one. */
    private fun said(item: MeterItem): String =
        item.value?.toDouble()?.takeIf { it.isFinite() }?.let { strings.named(item.name, write(it)) }
            ?: item.name

    /** The legend's entries: each item's name and value beside a patch of its colour. */
    val entries: List<LegendEntry> = items.mapIndexed { index, item ->
        val swatch = Swatch(patch = true, pattern = patternAt(index))
        LegendEntry(item.key, said(item), colorAt(index), swatch, shown = true)
    }

    /** What the bar says to a screen reader: what it measures and, [withItems], each item after it. */
    fun said(
        description: String,
        withItems: Boolean
    ): String = if (withItems && items.isNotEmpty()) {
        strings.named(description, items.joinToString(strings.listSeparator) { said(it) })
    } else {
        description
    }
}

/** What an item counts for: its value where that is a number over nought, and nought otherwise. */
internal val MeterItem.amount: Double
    get() = value?.toDouble()?.takeIf { it.isFinite() && it > 0.0 } ?: 0.0

/**
 * The parts of a bar that is [max] long which [amounts] take, one after the other from its start: what they come to
 * past the bar's end is cut off there, and an amount of nothing has no part.
 */
internal fun partsOf(
    amounts: List<Double>,
    max: Double
): List<MeterPart> {
    var before = 0.0
    return amounts.mapIndexedNotNull { index, amount ->
        val from = (before / max).toFloat()
        before += amount
        MeterPart(index, from, (before / max).coerceAtMost(1.0).toFloat()).takeIf { it.to > it.from }
    }
}

/**
 * The bar: its track with round ends, and on it each part in its item's colour, cut with its texture, a gap from the
 * next. In a layout from the right the parts begin at the right.
 */
private fun DrawScope.drawMeter(
    meter: Meter,
    look: ChartLook,
    rtl: Boolean
) {
    val radius = CornerRadius(minOf(look.style.barRadius.toPx(), size.height / 2f))
    val bar = Path().apply { addRoundRect(RoundRect(0f, 0f, size.width, size.height, radius)) }
    val gap = look.style.sliceGap.toPx()
    clipPath(bar) {
        drawRect(look.paint.grid)
        meter.parts.forEachIndexed { place, part ->
            // Half a gap at each side where another part is: the first begins where the bar does, and the last
            // ends where its value does.
            val left = size.width * part.from + if (place > 0) gap / 2f else 0f
            val right = size.width * part.to - if (place < meter.parts.lastIndex) gap / 2f else 0f
            val wide = (right - left).coerceAtLeast(0f)
            val x = if (rtl) size.width - right else left
            drawRect(meter.colorAt(part.index), Offset(x, 0f), Size(wide, size.height))
            drawPattern(meter.patternAt(part.index), Rect(x, 0f, x + wide, size.height), look.paint.ground)
        }
    }
}
