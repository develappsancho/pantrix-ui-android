package com.pantrixui.android.components.chart.cartesian

import com.pantrixui.android.components.chart.common.LegendEntry
import com.pantrixui.android.components.chart.common.ValuesInMotion
import com.pantrixui.android.components.chart.export.ChartPicture
import com.pantrixui.android.components.chart.export.PictureLegend
import com.pantrixui.android.components.chart.export.PictureOf

/**
 * Makes the picture a chart with axes is exported as: what its plot draws as it was last laid out on the screen,
 * with the series as they are and none on its way, no place pointed at, and the legend's entries under it.
 *
 * @property scene What the plot is drawn with on the screen: where it was laid out, its lines and its writing.
 * @property entries The legend's entries, or none for a chart that has no legend.
 */
internal class ChartExporter(
    private val chart: ChartParts,
    private val scene: PlotScene,
    private val entries: List<LegendEntry>
) {
    /** The picture, made as [of] says, or null for a chart that has not been laid out yet. */
    fun picture(of: PictureOf): ChartPicture? {
        val geometry = scene.holder.geometry ?: return null
        val legend = PictureLegend(entries, chart.look, scene.writing)
        // The values as they are: a picture is of the chart, not of a moment of its coming in.
        val still = PlotScene(scene.holder, scene.lines, scene.writing, ValuesInMotion(still = true))
        return of.picture(scene.holder.box, legend) {
            drawChart(chart, still, geometry, pointed = null)
        }
    }
}
