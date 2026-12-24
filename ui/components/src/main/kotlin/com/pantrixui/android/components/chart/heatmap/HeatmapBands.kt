package com.pantrixui.android.components.chart.heatmap

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.pantrixui.android.components.chart.common.ChartColorBand
import com.pantrixui.android.components.chart.common.ChartLegend
import com.pantrixui.android.components.chart.common.ChartLegendAlignment
import com.pantrixui.android.components.chart.common.ChartLegendPosition
import com.pantrixui.android.components.chart.common.ChartWriting
import com.pantrixui.android.components.chart.export.drawWords
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import kotlin.math.roundToInt

/**
 * The legend of a scale cut into bands: each band's colour and its name, one after another along the chart above it
 * and under it, wrapping where the room ends, and one under another beside it.
 */
@Composable
internal fun HeatmapBandsLegend(
    shades: HeatmapShades,
    legend: ChartLegend,
    modifier: Modifier = Modifier
) {
    val style = shades.look.style
    val tagged = modifier.pantrixTestTag(shades.look.tag?.let { "$it.Legend" })
    val entries: @Composable () -> Unit = {
        shades.scale.bands.forEach { band -> BandEntry(band, shades) }
    }
    if (legend.position == ChartLegendPosition.Start || legend.position == ChartLegendPosition.End) {
        Column(tagged, verticalArrangement = Arrangement.spacedBy(style.swatchGap)) { entries() }
    } else {
        val along = when (legend.alignment) {
            ChartLegendAlignment.Start -> Alignment.Start
            ChartLegendAlignment.Center -> Alignment.CenterHorizontally
            ChartLegendAlignment.End -> Alignment.End
        }
        FlowRow(
            modifier = tagged,
            horizontalArrangement = Arrangement.spacedBy(style.swatchGap * 2, along),
            verticalArrangement = Arrangement.spacedBy(style.swatchGap)
        ) { entries() }
    }
}

/** A band of the legend: a swatch of its colour, and its name. */
@Composable
private fun BandEntry(
    band: ChartColorBand,
    shades: HeatmapShades
) {
    val style = shades.look.style
    Row(horizontalArrangement = Arrangement.spacedBy(style.swatchGap), verticalAlignment = Alignment.CenterVertically) {
        val fill = shades.shadeOf(band.from)
        Box(
            Modifier.size(style.swatchSize).drawBehind {
                drawRoundRect(fill, cornerRadius = CornerRadius(style.barRadius.toPx()))
            }
        )
        PantrixText(
            text = band.name,
            style = PantrixTheme.typography.caption,
            color = shades.look.paint.label,
            maxLines = 1
        )
    }
}

/** How tall a picture's row of bands is: as tall as a name, and no less than a swatch. */
internal fun Density.bandsTall(
    shades: HeatmapShades,
    writing: ChartWriting
): Float = maxOf(
    shades.look.style.swatchSize.toPx(),
    shades.scale.bands.maxOfOrNull { writing.size(it.name).height.toFloat() } ?: 0f
)

/**
 * The bands as a chart's picture has them, under the chart in the middle of its width: each band's swatch and its
 * name, from where lines start.
 */
internal fun DrawScope.drawBands(
    shades: HeatmapShades,
    writing: ChartWriting,
    top: Float
) {
    val style = shades.look.style
    val gap = style.swatchGap.toPx()
    val swatch = style.swatchSize.toPx()
    val tall = bandsTall(shades, writing)
    val ordered = shades.scale.bands.let { if (layoutDirection == LayoutDirection.Rtl) it.reversed() else it }
    val laid = ordered.map { it to writing.layout(it.name) }
    val across = laid.sumOf { (_, words) -> (swatch + gap + words.size.width).toDouble() }.toFloat() +
        gap * 2 * (laid.size - 1).coerceAtLeast(0)
    val middle = top + style.legendGap.toPx() + tall / 2f
    var x = ((size.width - across) / 2f).coerceAtLeast(0f).roundToInt().toFloat()
    laid.forEach { (band, words) ->
        val fill = shades.shadeOf(band.from)
        if (fill.isSpecified) {
            drawRoundRect(
                color = fill,
                topLeft = Offset(x, middle - swatch / 2f),
                size = Size(swatch, swatch),
                cornerRadius = CornerRadius(style.barRadius.toPx())
            )
        }
        x += swatch + gap
        drawWords(words, shades.look.paint.label, Offset(x.roundToInt().toFloat(), middle - words.size.height / 2f))
        x += words.size.width + gap * 2
    }
}
