package com.pantrixui.android.components.chart.heatmap

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendAlignment
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.export.Fade
import com.pantrixui.android.components.chart.export.PicturePart
import com.pantrixui.android.components.chart.export.drawWords
import com.pantrixui.android.components.chart.export.fillRoundRect
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.roundToInt

/**
 * A scale of colours, a heatmap's or a treemap's: a bar that goes from the shade of the least to the shade of the
 * most, with the two values written at its ends as [written] writes them. Above the chart and under it it lies along
 * the chart, the least where lines start; beside it it stands, the most at its top, and is no longer than the chart
 * leaves it between its two values. A scale of steps is so many blocks, and any other one run of colour. A scale cut
 * into bands writes each band's name by its colour instead.
 */
@Composable
internal fun HeatmapScaleBar(
    shades: HeatmapShades,
    written: (Double) -> String,
    legend: ChartLegend,
    modifier: Modifier = Modifier
) {
    if (shades.scale.bands.isNotEmpty()) {
        HeatmapBandsLegend(shades, legend, modifier)
        return
    }
    val look = shades.look
    val style = look.style
    val type = PantrixTheme.typography.caption
    val least: @Composable () -> Unit = {
        PantrixText(text = written(shades.least), style = type, color = look.paint.label, maxLines = 1)
    }
    val most: @Composable () -> Unit = {
        PantrixText(text = written(shades.most), style = type, color = look.paint.label, maxLines = 1)
    }
    val tagged = modifier.pantrixTestTag(look.tag?.let { "$it.Legend" })
    if (legend.position == ChartLegendPosition.Start || legend.position == ChartLegendPosition.End) {
        Column(
            modifier = tagged,
            verticalArrangement = Arrangement.spacedBy(style.swatchGap),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            most()
            // What is left between the two values, and no more than the bar's own length: a chart lower than the
            // bar still has both its values written.
            Box(
                Modifier
                    .weight(1f, fill = false)
                    .size(style.swatchSize, BAR_LENGTH)
                    .drawBehind { drawScale(shades, upright = true) }
            )
            least()
        }
    } else {
        val along = when (legend.alignment) {
            ChartLegendAlignment.Start -> Alignment.Start
            ChartLegendAlignment.Center -> Alignment.CenterHorizontally
            ChartLegendAlignment.End -> Alignment.End
        }
        Row(
            modifier = tagged,
            horizontalArrangement = Arrangement.spacedBy(style.swatchGap, along),
            verticalAlignment = Alignment.CenterVertically
        ) {
            least()
            Box(Modifier.size(BAR_LENGTH, style.swatchSize).drawBehind { drawScale(shades, upright = false) })
            most()
        }
    }
}

/**
 * The bar, in [box]: the scale's shades from its least to its most, along the bar from where lines start, or with
 * [upright] up it from its foot. A run of colour that mixes two colours in Oklab is drawn through a shade at every
 * eighth of the way, as the cells have it: a run from one colour straight to the other would mix them otherwise.
 */
private fun DrawScope.drawScale(
    shades: HeatmapShades,
    upright: Boolean,
    box: Rect = Rect(Offset.Zero, size)
) {
    val radius = CornerRadius(shades.look.style.barRadius.toPx())
    val steps = shades.scale.steps
    // Where the least stands: the bar's foot, or the end lines start at.
    val fromTheEnd = upright || layoutDirection == LayoutDirection.Rtl
    if (steps < 2) {
        val stops = if (shades.scale.low.isSpecified) STOPS else 1
        val run = (0..stops).map { shades.shade(it / stops.toFloat()) }.let { if (fromTheEnd) it.reversed() else it }
        val (from, to) = if (upright) {
            Offset(box.center.x, box.top) to Offset(box.center.x, box.bottom)
        } else {
            Offset(box.left, box.center.y) to Offset(box.right, box.center.y)
        }
        fillRoundRect(box, radius, Brush.linearGradient(run, from, to), Fade(from, to, run))
    } else {
        val length = if (upright) box.height else box.width
        bands(0f, length, steps, STEP_GAP.toPx(), reversed = fromTheEnd).forEachIndexed { step, (from, to) ->
            val at = if (upright) Offset(0f, from) else Offset(from, 0f)
            val block = if (upright) Size(box.width, to - from) else Size(to - from, box.height)
            drawRoundRect(shades.shade(step / (steps - 1f)), box.topLeft + at, block, radius)
        }
    }
}

/**
 * A scale of colours as a chart's picture has it, whatever side of the chart it stands at on the screen: under the
 * chart, in the middle of the picture's width, the least written, the bar, and the most, the least where lines
 * start, the values written as [written] writes them.
 */
internal class HeatmapScalePicture(
    private val shades: HeatmapShades,
    private val written: (Double) -> String,
    private val writing: ChartWriting
) : PicturePart {
    override fun height(
        wide: Float,
        density: Density
    ): Float = with(density) {
        shades.look.style.legendGap.toPx() + if (shades.scale.bands.isEmpty()) tall() else bandsTall(shades, writing)
    }

    /** How tall the scale's row is: as tall as the taller of its two values, and no less than the bar. */
    private fun Density.tall(): Float = maxOf(
        shades.look.style.swatchSize.toPx(),
        writing.size(written(shades.least)).height.toFloat(),
        writing.size(written(shades.most)).height.toFloat()
    )

    override fun DrawScope.draw(top: Float) {
        if (shades.scale.bands.isNotEmpty()) {
            drawBands(shades, writing, top)
            return
        }
        val style = shades.look.style
        val least = writing.layout(written(shades.least))
        val most = writing.layout(written(shades.most))
        val gap = style.swatchGap.toPx()
        val bar = Size(BAR_LENGTH.toPx(), style.swatchSize.toPx())
        val across = least.size.width + gap + bar.width + gap + most.size.width
        // Lines that start at the right have the least at the right.
        val (first, last) = if (layoutDirection == LayoutDirection.Rtl) most to least else least to most
        val middle = top + style.legendGap.toPx() + tall() / 2f
        var x = ((size.width - across) / 2f).coerceAtLeast(0f).roundToInt().toFloat()
        drawWords(first, shades.look.paint.label, Offset(x, middle - first.size.height / 2f))
        x += first.size.width + gap
        drawScale(shades, upright = false, Rect(Offset(x, middle - bar.height / 2f), bar))
        x += bar.width + gap
        drawWords(last, shades.look.paint.label, Offset(x.roundToInt().toFloat(), middle - last.size.height / 2f))
    }
}

/** How long the bar is. */
private val BAR_LENGTH = 120.dp

/** Between two blocks of a scale of steps. */
private val STEP_GAP = 2.dp

/** Into how many parts a run of colour mixed in Oklab is cut, each drawn straight from its first shade to its last. */
private const val STOPS = 8
