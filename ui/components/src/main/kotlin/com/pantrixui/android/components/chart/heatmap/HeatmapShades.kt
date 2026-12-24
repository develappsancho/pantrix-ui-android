package com.pantrixui.android.components.chart.heatmap

import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.takeOrElse
import com.pantrixui.android.components.chart.common.ChartColorScale
import com.pantrixui.android.components.chart.common.ChartLook
import kotlin.math.floor

/**
 * The shades of a [ChartColorScale]: the colour a value is drawn in, in a heatmap's cell or a treemap's tile.
 *
 * @property scale The scale.
 * @property least The value the first shade stands for: the scale's own, or else the least of the chart's values.
 * @property most The value the last shade stands for: the scale's own, or else the most of them.
 * @property look The style and the colours: the colour of the most where the scale names none, and the ground.
 */
@Stable
internal class HeatmapShades(
    val scale: ChartColorScale,
    least: Double?,
    most: Double?,
    val look: ChartLook
) {
    val least: Double = scale.min ?: least ?: 0.0
    val most: Double = scale.max ?: most ?: 1.0

    private val base: Color get() = scale.color.takeOrElse { look.paint.series.first() }

    /**
     * The shade of what is [share] of the way along the scale. From the scale's `low` colour, where it names one,
     * to its colour, the two mixed in Oklab, where each step along looks as large as the next; and otherwise the
     * more of the colour the further along. Either is laid on the paint's ground, so that a cell is opaque and its
     * writing reads wherever the chart stands.
     */
    fun shade(share: Float): Color {
        val mixed = if (scale.low.isSpecified) {
            lerp(scale.low, base, share)
        } else {
            base.copy(alpha = base.alpha * (LIGHTEST + (1f - LIGHTEST) * share))
        }
        return mixed.compositeOver(look.paint.ground)
    }

    /**
     * The shade of [value]: of how far along the scale it is, nought at the scale's least and one at its most; or the
     * colour of its band where the scale has bands, laid on the paint's ground.
     */
    fun shadeOf(value: Double): Color {
        val bands = scale.bands
        if (bands.isEmpty()) return shade(shareAlong(value, least, most, scale.steps))
        val band = bands.lastOrNull { value >= it.from } ?: bands.first()
        return band.color.compositeOver(look.paint.ground)
    }
}

/**
 * How far along a scale from [least] to [most] the value [value] is, nought at the least and one at the most, and
 * no further than either. On a scale of [steps] the scale is cut into so many even ranges, and a value is as far
 * along as its range is among them: the first at nought, the last at one. A scale of one step, and a scale whose
 * two ends are one value, has everything at its most.
 */
internal fun shareAlong(
    value: Double,
    least: Double,
    most: Double,
    steps: Int
): Float {
    if (most <= least || steps == 1) return 1f
    val along = ((value - least) / (most - least)).coerceIn(0.0, 1.0)
    return if (steps > 1) (floor(along * steps).coerceAtMost(steps - 1.0) / (steps - 1)).toFloat() else along.toFloat()
}

/** How much of the scale's colour the shade of its least has, where the scale names no colour for it. */
private const val LIGHTEST = 0.12f
