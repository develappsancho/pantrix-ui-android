package com.pantrixui.android.components.chart.pie

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.LegendEntry
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.components.chart.common.patternOf
import com.pantrixui.android.foundation.l10n.PantrixStrings

/**
 * How a pie writes its values.
 *
 * @property strings The theme's language: how a number and a share of a hundred are written.
 * @property format How a value is written in the tooltip and to a screen reader, where the tooltip says.
 * @property labels What is written on the slices, where anything is.
 */
@Stable
internal class PieWords(
    val strings: PantrixStrings,
    val format: ((Double) -> String)?,
    val labels: ChartDataLabels?
)

/**
 * What a pie is drawn from, once its slices are counted and its words are known.
 *
 * @property model The slices, by their keys.
 * @property hidden The keys of the slices the legend has taken out.
 * @property look The style, the colours and the tag.
 * @property words How its values are written.
 * @property turn How much of a turn its slices take, and where they begin.
 */
@Stable
internal class PieParts(
    val model: PieModel,
    val hidden: Set<String>,
    val look: ChartLook,
    val words: PieWords,
    val turn: PieTurn = PieTurn()
) {
    /** How much each slice counts for: nought for one that is taken out, or has no value to count. */
    val amounts: List<Double> = model.amounts(hidden)

    /** The slices that have a part of the pie, as they lie in it. */
    val arcs: List<PieArc> = arcsOf(amounts, turn)

    private val whole: Double = amounts.sum()

    /** The colour of the slice at [index]: its own, or the chart colour of its place among the slices. */
    fun colorOf(index: Int): Color = look.paint.of(index, model.slices[index].color)

    /** The texture of the slice at [index]: its own, or its turn by its place where the chart draws patterns. */
    fun patternOf(index: Int): ChartPattern = patternOf(index, model.slices[index].pattern, look.patterns)

    /** How much of the whole [amount] is, written as a share of a hundred. */
    private fun shareOf(
        amount: Double,
        digits: Int
    ): String = words.strings.percent(amount / whole, fractionDigits = digits)

    /**
     * The slice at [index] as it is handed to a tooltip and to a press: its value as the pie writes it, with its
     * share of the whole after it. Null for a slice that has no part of the pie.
     */
    fun pointAt(index: Int): ChartPoint? {
        val slice = model.slices.getOrNull(index)?.takeIf { amounts[index] > 0.0 } ?: return null
        return pointOf(slice, amounts[index], colorOf(index))
    }

    /**
     * The slices the one at [index] gathers, each as a point of its own, in the order they were given: none for a
     * slice that gathers none.
     */
    fun membersOf(index: Int): List<ChartPoint> =
        if (model.gathers(index)) model.members.map { pointOf(it, it.amount, colorOf(index)) } else emptyList()

    /** [slice] as a point: its key, its name, and [amount] as the pie writes a value, with its share after it. */
    private fun pointOf(
        slice: PieSlice,
        amount: Double,
        color: Color
    ): ChartPoint {
        val value = words.format?.invoke(amount) ?: words.strings.decimal(amount)
        return ChartPoint(
            series = slice.key,
            name = slice.name,
            x = slice.key,
            label = slice.name,
            value = amount,
            text = "$value (${shareOf(amount, digits = 1)})",
            color = color
        )
    }

    /**
     * What the slice at [index] is to a screen reader: its name, its value and its share; and of one that gathers
     * the smallest, each of those after it.
     */
    fun said(index: Int): String? = pointAt(index)?.let { point ->
        (listOf(point) + membersOf(index)).joinToString(words.strings.sentenceSeparator) {
            words.strings.named(it.name, it.text)
        }
    }

    /**
     * What is written on the slice at [index], where the pie writes on its slices: the value as its labels say, or
     * its share of the whole. Written [outside] the slice, it is the slice's name and that.
     */
    fun labelOf(
        index: Int,
        outside: Boolean = false
    ): String? = words.labels?.let { labels ->
        val written = labels.format?.invoke(amounts[index]) ?: shareOf(amounts[index], digits = 0)
        if (outside) "${model.slices[index].name} $written" else written
    }

    /** The legend's entries: every slice in its colour, and faint where it is taken out. */
    fun entries(): List<LegendEntry> = model.slices.mapIndexed { index, slice ->
        val swatch = Swatch(patch = true, pattern = patternOf(index))
        LegendEntry(slice.key, slice.name, colorOf(index), swatch, shown = slice.key !in hidden)
    }
}

/** Where a pie was last laid out: what the drawing, the pointer and the keys go by. */
@Stable
internal class PieHolder {
    var geometry: PieGeometry? by mutableStateOf(null)

    /** How large the box the pie was laid out in is. */
    var box: IntSize = IntSize.Zero
}
