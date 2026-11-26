package com.pantrixui.android.components.overlay.tooltip

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewColumn
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun TooltipPreview() {
    TooltipSample(dark = false)
}

@Preview
@Composable
private fun TooltipDarkPreview() {
    TooltipSample(dark = true)
}

/**
 * A tooltip as it is drawn over the control it names, the style's gap from it. A tooltip opens in a layer of its own,
 * which a preview does not draw: here its label is drawn in its place.
 */
@Composable
private fun TooltipSample(dark: Boolean) {
    PreviewPage(dark) {
        val style = PantrixTheme.style(TooltipStyle)
        PreviewColumn(verticalArrangement = Arrangement.spacedBy(style.gap)) {
            TooltipLabel(text = "Refresh", style = style, colors = (null as TooltipColors?).orTheme())
            PantrixIconButton(imageVector = PantrixIcons.Refresh, contentDescription = "Refresh", onClick = {})
        }
    }
}
