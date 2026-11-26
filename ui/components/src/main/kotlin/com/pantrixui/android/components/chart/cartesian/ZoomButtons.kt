package com.pantrixui.android.components.chart.cartesian

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.disabled
import com.pantrixui.android.components.chart.common.ChartLook
import com.pantrixui.android.components.chart.common.ChartReport
import com.pantrixui.android.components.chart.common.ChartState
import com.pantrixui.android.components.chart.common.ChartZoom
import com.pantrixui.android.components.chart.common.TOOL_GAP
import com.pantrixui.android.components.chart.common.ToolButton
import com.pantrixui.android.components.chart.common.ZOOMED_ALL
import com.pantrixui.android.components.chart.common.ZOOMED_BACK
import com.pantrixui.android.components.chart.common.ZOOMED_IN
import com.pantrixui.android.components.chart.common.ZOOMED_ON
import com.pantrixui.android.components.chart.common.ZOOMED_OUT
import com.pantrixui.android.components.chart.common.ZOOM_STEP
import com.pantrixui.android.components.chart.common.share
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.testing.pantrixTestTag
import com.pantrixui.android.foundation.theme.PantrixTheme

/**
 * The buttons that look closer at a chart and move along it, for whoever has no wheel and no two fingers, or would
 * rather not drag: back and on along the places, a quarter of what is in view a press; further off and closer, by
 * a half, about the middle of what is in view; and all the places again. Where the places go down the chart's side,
 * [turned], back is up and on is down.
 *
 * A button that has nothing to do, as the one that looks further off has while all the places are in view, is
 * drawn faint, says to a screen reader that it is disabled, and does nothing when it is pressed. It stays where
 * the keys find it: a button that went away under the keys would take the focus with it.
 */
@Composable
internal fun ZoomButtons(
    zoom: ChartZoom,
    state: ChartState,
    report: ChartReport,
    look: ChartLook,
    turned: Boolean,
    modifier: Modifier = Modifier,
    zoomBy: (Float) -> Unit = { state.zoomBy(zoom, it) }
) {
    val strings = PantrixTheme.strings
    val part = state.window
    val closer = part.share > zoom.least + CLOSE_ENOUGH
    Row(
        modifier = modifier.pantrixTestTag(look.tag?.let { "$it.Zoom" }),
        horizontalArrangement = Arrangement.spacedBy(TOOL_GAP)
    ) {
        // Down the side, a chevron down that is turned half round for up: an arrow that does not turn round in a
        // language read from the right.
        val back = if (turned) PantrixIcons.ChevronDown else PantrixIcons.ChevronBack
        val on = if (turned) PantrixIcons.ChevronDown else PantrixIcons.ChevronForward
        val up = if (turned) HALF_TURN else 0f
        ZoomButton(Press(back, strings.scrollBack, ZOOMED_BACK, part.start > 0f, up), report, look) {
            state.moveBy(-1f)
        }
        ZoomButton(Press(on, strings.scrollForward, ZOOMED_ON, part.endInclusive < 1f), report, look) {
            state.moveBy(1f)
        }
        ZoomButton(Press(PantrixIcons.ZoomOut, strings.zoomOut, ZOOMED_OUT, state.zoomed), report, look) {
            zoomBy(1f / ZOOM_STEP)
        }
        ZoomButton(Press(PantrixIcons.ZoomIn, strings.zoomIn, ZOOMED_IN, closer), report, look) {
            zoomBy(ZOOM_STEP)
        }
        ZoomButton(Press(PantrixIcons.Refresh, strings.resetZoom, ZOOMED_ALL, state.zoomed), report, look) {
            state.resetZoom()
        }
    }
}

/**
 * What a button of the row is: its picture, what it is called, the word its press is reported by, which is its
 * tag's key too, whether it has anything to do, and how far its picture is turned, in degrees.
 */
private class Press(
    val icon: ImageVector,
    val name: String,
    val to: String,
    val enabled: Boolean,
    val turn: Float = 0f
)

@Composable
private fun ZoomButton(
    press: Press,
    report: ChartReport,
    look: ChartLook,
    onPress: () -> Unit
) {
    val tag = look.tag?.let { "$it.Zoom_${press.to}" }
    ToolButton(press.icon, press.name, look, tag, press.enabled, press.turn) {
        onPress()
        report.zoomed(press.to)
    }
}

/** Half a turn, in degrees: what turns a chevron down to point up. */
private const val HALF_TURN = 180f

/** A part this much wider than the narrowest a chart shows can still be looked at closer. */
private const val CLOSE_ENOUGH = 1e-4f
