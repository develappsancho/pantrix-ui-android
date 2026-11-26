package com.pantrixui.android.components.container.tabletop

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PREVIEW_ROOM
import com.pantrixui.android.components.common.PREVIEW_ROOM_HEIGHT
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.common.PreviewPane
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.adaptive.FoldOrientation
import com.pantrixui.android.foundation.adaptive.PantrixWindow
import com.pantrixui.android.foundation.adaptive.PantrixWindowFrame
import com.pantrixui.android.foundation.adaptive.WindowFold
import com.pantrixui.android.foundation.adaptive.WindowPosture
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun TabletopLayoutPreview() {
    TabletopLayoutSample(dark = false)
}

@Preview
@Composable
private fun TabletopLayoutDarkPreview() {
    TabletopLayoutSample(dark = true)
}

/** Content and its controls: flat, with the controls below the content, and on each side of a fold laid on a table. */
@Composable
private fun TabletopLayoutSample(dark: Boolean) {
    PreviewFrame(dark) {
        Tabletop(Modifier.fillMaxWidth().height(PREVIEW_ROOM_HEIGHT * 2))
        val density = LocalDensity.current
        val table = remember(density) { foldedAcross(density) }
        PantrixWindowFrame(table, Modifier.fillMaxWidth()) {
            Tabletop(Modifier.fillMaxWidth().height(TABLE_HEIGHT))
        }
    }
}

/** A layout, laid out by [modifier], of an outlined content and a strip of controls, each named after what it is. */
@Composable
private fun Tabletop(modifier: Modifier) {
    PantrixTabletopLayout(
        content = { PreviewPane("Content") },
        controls = {
            PantrixSurface(
                modifier = Modifier.fillMaxWidth().heightIn(min = CONTROLS_HEIGHT),
                color = PantrixTheme.colors.primary.container,
                border = PantrixTheme.colors.border
            ) {
                PantrixText(text = "Controls", modifier = Modifier.align(Alignment.Center))
            }
        },
        modifier = modifier
    )
}

/**
 * A window as wide as the preview's room and [TABLE_HEIGHT] tall, laid on a table: a hinge across its middle, reaching
 * [HINGE_REACH] above and below the middle.
 */
private fun foldedAcross(density: Density): PantrixWindow = with(density) {
    val width = PREVIEW_ROOM.toPx()
    val height = TABLE_HEIGHT.toPx()
    val reach = HINGE_REACH.toPx()
    val fold = WindowFold(
        bounds = Rect(0f, height / 2 - reach, width, height / 2 + reach),
        orientation = FoldOrientation.Horizontal,
        isHalfOpened = true,
        isSeparating = true,
        isOccluding = true
    )
    PantrixWindow(DpSize(PREVIEW_ROOM, TABLE_HEIGHT), posture = WindowPosture(listOf(fold)))
}

private val TABLE_HEIGHT = 136.dp

private val HINGE_REACH = 20.dp

private val CONTROLS_HEIGHT = 40.dp
