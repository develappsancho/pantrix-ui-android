package com.pantrixui.android.components.elements.progresscircle

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import com.pantrixui.android.annotations.PantrixComponent
import com.pantrixui.android.annotations.PantrixExample
import com.pantrixui.android.components.chart.common.ChartColors
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartStyle
import com.pantrixui.android.components.chart.common.ChartWithTools
import com.pantrixui.android.components.chart.common.DrawnSize
import com.pantrixui.android.components.chart.common.exportTools
import com.pantrixui.android.components.chart.common.orTheme
import com.pantrixui.android.components.chart.common.rememberChartReport
import com.pantrixui.android.components.chart.export.ChartExport
import com.pantrixui.android.foundation.diagnostics.checkName
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.testing.rememberPantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme
import com.pantrixui.android.foundation.token.contentcolor.LocalPantrixContentColor

/**
 * A ring that fills as something gets done: how much of an upload has gone, how many steps of a set-up are behind,
 * how much of a quota is used. It shows a share of a whole that is known; for work whose end is not known there is
 * the spinner.
 *
 * The ring fills clockwise from twelve o'clock, [value] of [max] of the way round, over a faint ring that shows the
 * whole. A value under nought is nought, and one over [max] is the whole. What is given as [content] stands in the
 * middle of the ring: the share as a number, an icon.
 *
 * It is drawn in [color], or else the content colour of where it stands, as on a filled card, or the primary
 * colour; its track is a faint share of the same colour unless [trackColor] says otherwise. A change of the value
 * moves the ring to it, unless the system asks for reduced motion.
 *
 * **To a screen reader** it is a progress bar with [contentDescription] for its name and the share it has reached.
 * What stands in its middle is read too, as whatever it is: a number written there is better hidden from the screen
 * reader, which has the share already.
 *
 * The ring fills the same way in a language read from the right, as a clock's hand goes.
 *
 * ```
 * PantrixProgressCircle(value = 72, contentDescription = "Uploaded") {
 *     PantrixText(text = "72%", style = PantrixTheme.typography.caption)
 * }
 * ```
 *
 * @param value how much is done, between nought and [max]. What is no number counts as nought.
 * @param modifier the circle's modifier. A size here is the circle's.
 * @param max how much the whole is: more than nought.
 * @param color the colour of the ring.
 * @param trackColor the colour of the ring's track, the whole it fills.
 * @param contentDescription what is progressing, in a word or two, for a screen reader.
 * @param style this circle's own geometry: its size and how thick its ring is.
 * @param export what lets the reader take the circle out of the app as a PNG, an SVG or a PDF: a button over it
 *   makes the file of it as it is and hands it over (see `ChartExport`). `null`, it has no such button. What
 *   stands in the circle, [content], is not in the file. It comes before [content], which stays last.
 * @param tagKey the circle's automation key: the circle is `ProgressCircle_<tagKey>`.
 * @param content what stands in the middle of the ring. It has the room inside the ring.
 */
@PantrixComponent(
    name = "ProgressCircle",
    category = "elements",
    description = "A ring that fills clockwise as a known amount of work gets done, with room in its middle for " +
        "the share or an icon, read by a screen reader as a progress bar.",
    keywords = ["circular progress", "progress ring", "determinate progress", "completion", "percent"]
)
@PantrixExample(
    title = "A share of a whole",
    code = """
PantrixProgressCircle(value = upload.sent, max = upload.size, contentDescription = stringResource(R.string.uploading))
"""
)
@PantrixExample(
    title = "With the share written in its middle",
    code = """
PantrixProgressCircle(
    value = done,
    max = steps,
    contentDescription = stringResource(R.string.setup),
    style = ProgressCircleStyle(size = 72.dp, strokeWidth = 8.dp),
    tagKey = "setup"
) {
    PantrixText(text = "${'$'}done/${'$'}steps", modifier = Modifier.clearAndSetSemantics { })
}
"""
)
@Composable
public fun PantrixProgressCircle(
    value: Number,
    modifier: Modifier = Modifier,
    max: Number = 100,
    color: Color = Color.Unspecified,
    trackColor: Color = Color.Unspecified,
    contentDescription: String? = null,
    style: ProgressCircleStyle? = null,
    export: ChartExport? = null,
    tagKey: String? = null,
    content: (@Composable () -> Unit)? = null
) {
    val whole = max.toDouble()
    require(whole.isFinite() && whole > 0.0) { "The whole a progress circle fills is more than nought: $max" }
    val share = progressOf(value.toDouble(), whole)
    val tag = rememberPantrixTestTag("ProgressCircle", tagKey = tagKey)
    val resolved = PantrixTheme.style(ProgressCircleStyle, style)
    val ring = color.takeOrElse { LocalPantrixContentColor.current.takeOrElse { PantrixTheme.colors.primary.color } }
    val track = trackColor.takeOrElse { ring.copy(alpha = ring.alpha * TRACK) }
    val motion = PantrixTheme.motion
    val shown by animateFloatAsState(
        targetValue = share,
        animationSpec = tween(motion.duration(motion.normal), easing = motion.standardEasing.curve),
        label = "PantrixProgressCircle"
    )
    val drawn = remember { DrawnSize() }
    val look = ChartLook(PantrixTheme.style(ChartStyle), (null as ChartColors?).orTheme(), tag)
    val report = rememberChartReport(tag, component = "ProgressCircle")
    val tools = exportTools(export, look, report) { of ->
        of.picture(drawn.size, null) { drawProgressRing(share, resolved.strokeWidth.toPx(), ring, track) }
    }
    val circle = modifier
        .pantrixTestTag(tag)
        .checkName("ProgressCircle", contentDescription)
        .semantics {
            progressBarRangeInfo = ProgressBarRangeInfo(share, 0f..1f)
            if (contentDescription != null) this.contentDescription = contentDescription
        }
    ChartWithTools(tools, PantrixTheme.style(ChartStyle).labelGap, circle) { laid ->
        Box(
            modifier = laid
                .size(resolved.size)
                .onSizeChanged { drawn.size = it }
                .drawBehind { drawProgressRing(shown, resolved.strokeWidth.toPx(), ring, track) }
                .padding(resolved.strokeWidth),
            contentAlignment = Alignment.Center
        ) {
            content?.invoke()
        }
    }
}

/** How much of [whole] is done at [value], nought to one: what is no number counts as nought. */
internal fun progressOf(
    value: Double,
    whole: Double
): Float = if (value.isNaN()) 0f else (value / whole).coerceIn(0.0, 1.0).toFloat()

/**
 * A ring [stroke] thick, and no thicker than a quarter of its circle, filled clockwise from twelve o'clock [share]
 * of the way round in [color] over its [track]. The filled part has round ends, and none where nothing is filled.
 */
private fun DrawScope.drawProgressRing(
    share: Float,
    stroke: Float,
    color: Color,
    track: Color
) {
    val across = size.minDimension
    val thick = minOf(stroke, across / THINNEST_HOLE)
    val topLeft = Offset((size.width - across + thick) / 2f, (size.height - across + thick) / 2f)
    val box = Size(across - thick, across - thick)
    drawArc(track, 0f, WHOLE_TURN, useCenter = false, topLeft = topLeft, size = box, style = Stroke(thick))
    if (share > 0f) {
        val round = Stroke(thick, cap = StrokeCap.Round)
        val sweep = WHOLE_TURN * share
        drawArc(color, TWELVE_O_CLOCK, sweep, useCenter = false, topLeft = topLeft, size = box, style = round)
    }
}

/** How much of the ring's colour its track is drawn in. */
private const val TRACK = 0.2f

/** A whole turn, and where the canvas has twelve o'clock, in degrees. */
private const val WHOLE_TURN = 360f
private const val TWELVE_O_CLOCK = -90f

/** A ring is no thicker than its circle is wide over this: half of the circle's width is left for its hole. */
private const val THINNEST_HOLE = 4f
