package com.pantrixui.android.components.chart.radar

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.pantrixui.android.components.chart.cartesian.DrawnRun
import com.pantrixui.android.components.chart.cartesian.LineSeries
import com.pantrixui.android.components.chart.cartesian.Pointed
import com.pantrixui.android.components.chart.cartesian.dashIn
import com.pantrixui.android.components.chart.cartesian.markerIn
import com.pantrixui.android.components.chart.cartesian.patternIn
import com.pantrixui.android.components.chart.common.ChartFill
import com.pantrixui.android.components.chart.common.ChartMarker
import com.pantrixui.android.components.chart.common.HATCH
import com.pantrixui.android.components.chart.common.drawMarker
import com.pantrixui.android.components.chart.common.drawPattern
import com.pantrixui.android.components.chart.common.pointAbout
import com.pantrixui.android.components.chart.export.dashed
import com.pantrixui.android.components.chart.radial.RadialDrawn

/**
 * The series of a radar chart: for each a web through its values on the spokes, filled with as much of its colour
 * as [fills] says by its key and hatched with its texture where the series is filled, with a mark on each value.
 * Every fill lies under every outline, so that a web which lies over another dulls nothing of the other's line and
 * marks. Over them the spoke of the place that is pointed at, and on each value that is pointed at there a larger
 * mark with a soft ring about it.
 *
 * A chart that has not begun to come in draws none of this: its webs are points in the plot's middle, and the
 * round ends of a line with no length would show there as a dot.
 */
internal fun DrawScope.drawRadar(
    drawn: RadialDrawn,
    fills: Map<String, Float>
) {
    if (drawn.shown <= 0f) return
    val webs = drawn.runs.mapNotNull { run -> (run.run.series as? LineSeries<*>)?.let { drawn.webOf(run, it) } }
    webs.filter { it.series.fill != ChartFill.None }.forEach { web ->
        drawPath(web.outline, web.run.color.copy(alpha = web.run.color.alpha * fills.getValue(web.series.key)))
        drawPattern(web.run.run.patternIn(drawn.look), web.outline, web.run.color.copy(alpha = HATCH))
    }
    webs.forEach { drawOutline(it, drawn) }
    drawn.pointed?.let { drawPointedSpoke(drawn, it) }
}

/**
 * The web of a series as it is drawn at a moment.
 *
 * @property run The series' values, and its colour.
 * @property series The series as a line: how it is filled, marked and dashed.
 * @property corners Where its values stand, in their places' order.
 * @property outline The line through them, closed where they make a shape.
 */
private class Web(
    val run: DrawnRun,
    val series: LineSeries<*>,
    val corners: List<Offset>,
    val outline: Path
)

/** The web of [run], or null where it has no value to stand on a spoke. */
private fun RadialDrawn.webOf(
    run: DrawnRun,
    series: LineSeries<*>
): Web? {
    val corners = cornersOf(run).map { it.second }
    if (corners.isEmpty()) return null
    val outline = Path().apply {
        corners.forEachIndexed { place, at -> if (place == 0) moveTo(at.x, at.y) else lineTo(at.x, at.y) }
        if (corners.size >= A_SHAPE) close()
    }
    return Web(run, series, corners, outline)
}

/**
 * The outline of [web], and the marks on its corners. The marks grow as the chart comes in, with the web they stand
 * on: a web that is still a point in the plot's middle has none.
 */
private fun DrawScope.drawOutline(
    web: Web,
    drawn: RadialDrawn
) {
    val width = drawn.look.style.lineWidth.toPx()
    val effect = dashed(web.run.run.dashIn(drawn.look), width)
    val line = Stroke(width, cap = StrokeCap.Round, join = StrokeJoin.Round, pathEffect = effect)
    drawPath(web.outline, web.run.color, style = line)
    // A value that stands alone is always marked: a web through one corner has nothing to show.
    val marker = web.run.run.markerIn(drawn.look)
    val marked = marker != ChartMarker.None || web.corners.size == 1
    val mark = drawn.look.style.markerSize.toPx() * drawn.shown
    if (marked) web.corners.forEach { at -> drawMarker(marker, at, mark, web.run.color) }
}

/**
 * The spoke of the place that is [pointed] at, from the plot's middle to its rim, and on each value that is
 * pointed at there a larger mark with a soft ring of its series' colour about it. The marks grow with the webs as
 * the chart comes in.
 */
private fun DrawScope.drawPointedSpoke(
    drawn: RadialDrawn,
    pointed: Pointed
) {
    val geometry = drawn.geometry
    val width = drawn.look.style.gridWidth.toPx()
    if (pointed.crosshair && width > 0f) {
        val turn = geometry.turn(pointed.index)
        val rim = pointAbout(geometry.center, geometry.outer, turn)
        drawLine(drawn.look.paint.crosshair, pointAbout(geometry.center, geometry.inner, turn), rim, width)
    }
    val mark = drawn.look.style.selectedMarkerSize.toPx() * drawn.shown
    drawn.runs.filter { pointed.series == null || it.run.series.key == pointed.series }.forEach { run ->
        val at = drawn.cornersOf(run).firstOrNull { it.first == pointed.index }?.second
        val marker = (run.run.series as? LineSeries<*>)?.marker ?: ChartMarker.Circle
        if (at != null) {
            drawCircle(run.color.copy(alpha = run.color.alpha * RING), radius = mark, center = at)
            drawMarker(marker, at, mark, run.color)
        }
    }
}

/** The corners of the web of [run]: each place it has a value at, with where that value is drawn now. */
private fun RadialDrawn.cornersOf(run: DrawnRun): List<Pair<Int, Offset>> =
    run.values.mapIndexedNotNull { index, value ->
        value?.let { index to pointAbout(geometry.center, far(it), geometry.turn(index)) }
    }

/** How many corners a web has at the least to close on itself: with two it is a line. */
private const val A_SHAPE = 3

/** How much of it the ring about a value that is pointed at has. */
private const val RING = 0.24f
