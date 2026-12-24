package com.pantrixui.android.components.chart.common

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * How a chart turns a value into a shade: the two ends of its scale, how many shades it has, and its colours. A
 * [heatmap][com.pantrixui.android.components.chart.heatmap.PantrixHeatmap] shades its cells by one, and a
 * [treemap][com.pantrixui.android.components.chart.treemap.PantrixTreemap] given one its tiles.
 *
 * ```
 * ChartColorScale(min = 0.0, max = 100.0, steps = 5)
 * ChartColorScale(low = Color(0xFFFFF3B0), color = Color(0xFFB3261E))
 * ```
 *
 * A cell is drawn in [color], the more of it the further its value is along the scale: a little of it for the
 * least, and all of it for the most. The colour lies on what the chart stands on, so that a scale reads in a light
 * theme and in a dark one. Given a [low] colour, the scale goes from it to [color] instead: the two are mixed in
 * Oklab, where each step along looks as large as the next, and the least is drawn in [low] itself. Such a scale is
 * the same in a light theme and a dark one: the two colours are the caller's to choose for both. A value under
 * [min] is drawn as the least, and one over [max] as the most.
 *
 * Two scales are the same where all six are.
 *
 * @property min The value the lightest shade stands for. Left out, it is the least of the chart's values.
 * @property max The value the full colour stands for. Left out, it is the most of them.
 * @property steps How many shades the scale has: with five, the scale is cut into five even ranges and every value
 *   of a range has that range's shade. Nought, every value has a shade of its own.
 * @property color The colour of the most. Left out, it is the first of the theme's chart colours.
 * @property low The colour of the least. Left out, the least is a little of [color] on what the chart stands on.
 * @property bands Ranges of a colour and a name each, in place of the shades: on target, watch, breach. A value has
 *   the colour of the last band whose [ChartColorBand.from] it reaches, and of the first where it reaches none, and
 *   the legend writes each band's name by its colour. Given bands, the five above say nothing. Empty for the shades.
 */
@Immutable
public class ChartColorScale(
    public val min: Double? = null,
    public val max: Double? = null,
    public val steps: Int = 0,
    public val color: Color = Color.Unspecified,
    public val low: Color = Color.Unspecified,
    public val bands: List<ChartColorBand> = emptyList()
) {
    init {
        require(steps >= 0) { "A scale has no fewer shades than none: $steps" }
        require(min == null || max == null || min < max) { "A scale goes from its least up to its most: $min to $max" }
        require(listOfNotNull(min, max).all(Double::isFinite)) { "A scale ends at a number: $min to $max" }
        require(bands.zipWithNext().all { (one, next) -> one.from < next.from }) {
            "A scale's bands go up from one to the next: ${bands.map { it.from }}"
        }
    }

    private val all: List<Any?> get() = listOf(min, max, steps, color, low, bands)

    override fun equals(other: Any?): Boolean = this === other || (other is ChartColorScale && all == other.all)

    override fun hashCode(): Int = all.hashCode()

    override fun toString(): String =
        "ChartColorScale(min=$min, max=$max, steps=$steps, color=$color, low=$low, bands=$bands)"
}

/**
 * A range of a [ChartColorScale] cut into bands: the values from [from] up to the next band's, in [color], called
 * [name] in the legend. A band's colour is the caller's to choose for the light theme and the dark one, as a
 * project's state is drawn: on target in the success role, watch in the warning role, breach in the danger role.
 *
 * ```
 * ChartColorScale(
 *     bands = listOf(
 *         ChartColorBand(from = 0.0, color = colors.success.container, name = "On target"),
 *         ChartColorBand(from = 0.95, color = colors.warning.container, name = "Watch"),
 *         ChartColorBand(from = 0.99, color = colors.danger.container, name = "Breach")
 *     )
 * )
 * ```
 *
 * @property from The least value of the band.
 * @property color What a cell of the band is filled with.
 * @property name What the legend calls the band.
 */
@Immutable
public class ChartColorBand(
    public val from: Double,
    public val color: Color,
    public val name: String
) {
    init {
        require(from.isFinite()) { "A band starts at a number: $from" }
    }

    override fun equals(other: Any?): Boolean =
        this === other || (other is ChartColorBand && from == other.from && color == other.color && name == other.name)

    override fun hashCode(): Int = listOf(from, color, name).hashCode()

    override fun toString(): String = "ChartColorBand(from=$from, color=$color, name=$name)"
}
