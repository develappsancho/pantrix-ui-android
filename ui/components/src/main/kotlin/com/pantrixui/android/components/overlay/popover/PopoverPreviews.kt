package com.pantrixui.android.components.overlay.popover

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewColumn
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.elements.button.ButtonVariant
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.components.elements.link.PantrixLink
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun PopoverPreview() {
    PopoverSample(dark = false)
}

@Preview
@Composable
private fun PopoverDarkPreview() {
    PopoverSample(dark = true)
}

/**
 * A popover as it is drawn under the control it belongs to, the style's gap from it: a title, a text and a link. A
 * popover opens in a layer of its own, which a preview does not draw: here its surface is drawn in its place.
 */
@Composable
private fun PopoverSample(dark: Boolean) {
    PreviewPage(dark) {
        val style = PantrixTheme.style(PopoverStyle)
        PreviewColumn(verticalArrangement = Arrangement.spacedBy(style.gap)) {
            PantrixButton(text = "Details", onClick = {}, variant = ButtonVariant.Outline)
            PopoverSurface(title = "Delivery", style = style, colors = (null as PopoverColors?).orTheme()) {
                PantrixText(text = "Arrives on Tuesday between 9 and 12.")
                PantrixLink(text = "Track the parcel", onClick = {})
            }
        }
    }
}
