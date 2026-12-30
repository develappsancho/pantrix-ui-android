package com.pantrixui.android.components.chart.cartesian

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.pantrixui.android.components.chart.common.Texture
import com.pantrixui.android.components.chart.common.drawPattern
import kotlin.math.ceil

/**
 * The bars of a series: at each place it has a value, from the level it starts from to the level it reaches, in the
 * colour [color] gives the place, cut with the [texture] it has there.
 *
 * A bar that [floats] stands on nothing, as the bars of a range do: both of its ends are round, and it is drawn, a
 * pixel long, where it starts and ends at the same level too.
 *
 * Where several places share a column of pixels, the bars that lie whole under others are left out: the picture is the
 * one it would be with them. Bars that are not [alike] are of more than one colour, as a waterfall's steps are.
 */
@Suppress("LongParameterList") // The bars, where they stand among a place's, and what they are drawn with.
internal fun DrawScope.drawBarSeries(
    geometry: PlotGeometry,
    levels: RunLevels,
    slots: BarSlots,
    floats: Boolean = false,
    texture: Texture = Texture.None,
    alike: Boolean = true,
    color: (index: Int) -> Color
) {
    val slot = slots.of(levels.run.series.key) ?: return
    // The bars in sight, and no others: a chart looked at closer draws what it shows.
    val bars = geometry.inSight.mapNotNull { index -> geometry.standing(levels, index, slot, slots.count, floats) }
    val seen = if (geometry.crowded) {
        val marks = bars.map { of ->
            // The corners let what is under them show, a pixel of soft edge with them: those of the end the bar is
            // round at, or of both.
            val corners = ceil(of.radius)
            ColumnMark(
                index = of.index,
                left = of.box.left,
                wide = of.box.width,
                top = of.box.top,
                foot = of.box.bottom,
                hides = color(of.index).alpha == 1f,
                roundTop = if (of.up || floats) corners else 0f,
                roundFoot = if (of.up && !floats) 0f else corners
            )
        }
        val shown = seenOf(marks, alike).toHashSet()
        bars.filter { it.index in shown }
    } else {
        bars
    }
    seen.forEach { bar ->
        val shape = barShape(bar.box, bar.up, bar.radius, bothEnds = floats)
        drawPath(shape, color(bar.index))
        drawPattern(texture.of(bar.index), shape, texture.ink)
    }
}

/**
 * A bar as it stands in the plot.
 *
 * @property index The place it is at.
 * @property box Where it is.
 * @property up Whether it goes up from where it starts.
 * @property radius How round the corners of its end are.
 */
private class StandingBar(
    val index: Int,
    val box: Rect,
    val up: Boolean,
    val radius: Float
)

/** The bar of the series [levels] at the place [index], or null where it has none there: see [drawBarSeries]. */
private fun PlotGeometry.standing(
    levels: RunLevels,
    index: Int,
    slot: Int,
    slots: Int,
    floats: Boolean
): StandingBar? {
    val to = levels.to[index]
    val from = levels.from[index]
    if (to == null || (to == from && !floats)) return null
    val up = to > from
    val bar = barOf(levels, index, slot, slots, to).noThinnerThanAPixel(up)
    // The end of a stack is round, and what is in the middle of one is not. Two round ends share a bar's length
    // between them.
    val long = if (floats) bar.height / 2f else bar.height
    val round = minOf(metrics.barRadius, bar.width / 2f, long)
    return StandingBar(index, bar, up, if (levels.outer[index]) round else 0f)
}

/** A value that is not nought shows, however small it is beside the others: a bar is a pixel long at the least. */
private fun Rect.noThinnerThanAPixel(up: Boolean): Rect = when {
    height >= 1f -> this
    up -> copy(top = bottom - 1f)
    else -> copy(bottom = top + 1f)
}

/** A bar's outline: its corners round at the end away from what it stands on, or at [bothEnds]. */
private fun barShape(
    bar: Rect,
    up: Boolean,
    radius: Float,
    bothEnds: Boolean
): Path {
    val round = CornerRadius(radius)
    val top = if (up || bothEnds) round else CornerRadius.Zero
    val foot = if (up && !bothEnds) CornerRadius.Zero else round
    return Path().apply { addRoundRect(RoundRect(bar, top, top, foot, foot)) }
}
