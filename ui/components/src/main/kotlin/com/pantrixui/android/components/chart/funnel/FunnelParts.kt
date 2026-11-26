package com.pantrixui.android.components.chart.funnel

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntSize
import com.pantrixui.android.components.chart.common.ChartDataLabels
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartPattern
import com.pantrixui.android.components.chart.common.ChartPoint
import com.pantrixui.android.components.chart.common.ChartSelection
import com.pantrixui.android.components.chart.common.Swatch
import com.pantrixui.android.components.chart.common.patternOf
import com.pantrixui.android.components.chart.tile.NONE
import com.pantrixui.android.components.chart.tile.TileGeometry
import com.pantrixui.android.components.chart.tile.TileParts
import com.pantrixui.android.components.chart.tile.TileRoom
import com.pantrixui.android.foundation.l10n.PantrixStrings

/**
 * The stages of a funnel as they are counted: each with what it counts for, the first of them what the others are
 * shares of, and the largest what the widest stage is as wide as.
 *
 * @property stages The stages, in the order they follow one another.
 */
@Immutable
internal class FunnelModel(val stages: List<FunnelStage>) {
    init {
        val twice = stages.groupingBy { it.key }.eachCount().filterValues { it > 1 }.keys
        require(twice.isEmpty()) { "Each stage of a funnel has a key of its own: $twice" }
    }

    /**
     * What each stage counts for: its value, and nought for one that is no number, has no end or is under nought.
     */
    val amounts: List<Double> = stages.map { stage ->
        stage.value.toDouble().takeIf { it.isFinite() && it > 0.0 } ?: 0.0
    }

    /** What the widest stage counts for: nought in a funnel in which none counts for anything. */
    val most: Double = amounts.maxOrNull() ?: 0.0

    /** What the first stage counts for: the whole that every stage is a share of. */
    val first: Double = amounts.firstOrNull() ?: 0.0

    private val places: Map<String, Int> = stages.withIndex().associate { (place, stage) -> stage.key to place }

    /** The stage whose key is [key], counted from nought, or -1 where there is none. */
    fun indexOf(key: Any?): Int = places[key] ?: NONE

    /**
     * How much of the first stage the stage [index] is: nought to one, and more for a stage that is larger than
     * the first. Null in a funnel whose first stage counts for nothing: there is no whole to be a share of.
     */
    fun shareOf(index: Int): Double? = amounts.getOrNull(index)?.takeIf { first > 0.0 }?.let { it / first }

    /**
     * How much of the stage before it the stage [index] is: nought to one, and more for a stage that is larger than
     * that one. Null for the first stage, which has none before it, and after a stage that counts for nothing.
     */
    fun shareOfPrevious(index: Int): Double? {
        val before = amounts.getOrNull(index - 1)?.takeIf { it > 0.0 } ?: return null
        return amounts.getOrNull(index)?.let { it / before }
    }
}

/**
 * How a funnel writes its values.
 *
 * @property strings The theme's language: how a number and a share of a hundred are written.
 * @property format How a value is written in the tooltip and to a screen reader, where the tooltip says.
 * @property labels What is written at the stages, where anything is.
 * @property rate Which shares a stage's value is written with: of the first stage, of the one before it, or both.
 */
@Stable
internal class FunnelWords(
    val strings: PantrixStrings,
    val format: ((Double) -> String)?,
    val labels: ChartDataLabels?,
    val rate: FunnelRate = FunnelRate.First
)

/**
 * What a funnel is drawn from, once its stages are counted and its words are known.
 *
 * @property model The stages and what they count for.
 * @property look The style, the colours and the tag.
 * @property words How its values are written.
 * @property drawn How its stages are drawn, and the way they follow one another.
 */
@Stable
internal class FunnelParts(
    val model: FunnelModel,
    override val look: ChartLook,
    val words: FunnelWords,
    val drawn: FunnelDrawn = FunnelDrawn(bars = false, horizontal = false)
) : TileParts {
    override val indexes: List<Int> = model.stages.indices.toList()

    /** The texture of the stage [index]: its own, or its turn by its place where the chart draws patterns. */
    override fun patternOf(index: Int): ChartPattern = patternOf(index, model.stages[index].pattern, look.patterns)

    /**
     * The stage [index] as it is handed to a tooltip and to a press: its value as the funnel writes it, with its
     * share of the first stage after it.
     */
    override fun pointAt(index: Int): ChartPoint? {
        val stage = model.stages.getOrNull(index) ?: return null
        val text = textOf(index, words.format, said = true)
        return ChartPoint(stage.key, stage.name, stage.key, stage.name, model.amounts[index], text, colorOf(index))
    }

    /**
     * The rows of the stage [index]'s tooltip: the stage, with its value as [pointAt] writes it. With both shares,
     * the stage's row has its value alone, and each share is a row of its own under it, named by the share as it is
     * said and with no value written: the stage with the share as its value. Two shares said after the value would
     * not fit a phone's card.
     */
    override fun rowsOf(index: Int): List<ChartPoint> {
        val point = pointAt(index)
        if (point == null || words.rate != FunnelRate.Both) return listOfNotNull(point)
        val strings = words.strings
        val shares = listOfNotNull(
            model.shareOf(index)?.let { it to strings.shareOfFirst(strings.percent(it, fractionDigits = 1)) },
            model.shareOfPrevious(index)?.let { it to strings.shareOfPrevious(strings.percent(it, fractionDigits = 1)) }
        )
        val value = words.format?.invoke(point.value) ?: strings.decimal(point.value)
        return listOf(point.copy(text = value)) + shares.map { (share, said) ->
            point.copy(name = said, value = share, text = "")
        }
    }

    /** The stage's own row has its sample; a row of a share, under it, has none. */
    override fun swatchOf(
        row: ChartPoint,
        place: Int
    ): Swatch = if (place == 0) super.swatchOf(row, place) else Swatch.None

    /** A stage's name is in its row of the tooltip: the card has no heading. */
    override fun headingOf(index: Int): String? = null

    override fun said(index: Int): String? = pointAt(index)?.let { "${it.name}: ${it.text}" }

    override fun reported(index: Int): String = model.stages[index].key

    override fun selectionOf(index: Int): ChartSelection = ChartSelection(model.stages[index].key)

    override fun indexOf(selection: ChartSelection?): Int = model.indexOf(selection?.x)

    override fun lay(
        size: IntSize,
        room: TileRoom
    ): TileGeometry = layStages(size, room)
}

/** The colour of the stage [index]: its own, or the chart colour of its place among the stages. */
internal fun FunnelParts.colorOf(index: Int): Color = look.paint.of(index, model.stages[index].color)

/**
 * What the stage [index] counts for as it is written, by [write] or else in the theme's language, with the shares
 * the funnel writes after it, where it has them: of the first stage, of the one before it, or both. Where it is
 * [said], to a tooltip and a screen reader, a share of the one before it says so, and of both each says which;
 * at the stage the shares stand bare, the two apart by a dot.
 */
internal fun FunnelParts.textOf(
    index: Int,
    write: ((Double) -> String)?,
    said: Boolean = false
): String {
    val amount = model.amounts[index]
    val value = write?.invoke(amount) ?: words.strings.decimal(amount)
    val shares = sharesOf(index, said)
    return if (shares.isEmpty()) value else "$value (${shares.joinToString(if (said) SAID_APART else APART)})"
}

/** The shares of the stage [index] the funnel writes after its value, bare or, where they are [said], as they are. */
private fun FunnelParts.sharesOf(
    index: Int,
    said: Boolean
): List<String> {
    val strings = words.strings
    val ofFirst = model.shareOf(index)?.let { strings.percent(it, fractionDigits = 1) }
    val ofPrevious = model.shareOfPrevious(index)?.let { strings.percent(it, fractionDigits = 1) }
    return when (words.rate) {
        FunnelRate.First -> listOfNotNull(ofFirst)

        FunnelRate.Previous -> listOfNotNull(ofPrevious?.let { if (said) strings.shareOfPrevious(it) else it })

        FunnelRate.Both -> listOfNotNull(
            ofFirst?.let { if (said) strings.shareOfFirst(it) else it },
            ofPrevious?.let { if (said) strings.shareOfPrevious(it) else it }
        )
    }
}

/** What stands between a stage's two shares where they are written at it, and where they are said. */
private const val APART = " \u00b7 "
private const val SAID_APART = ", "
