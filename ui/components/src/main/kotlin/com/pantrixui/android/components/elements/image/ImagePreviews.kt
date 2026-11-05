package com.pantrixui.android.components.elements.image

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.BrushPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.common.PreviewRow
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun ImagePreview() {
    ImageSample(dark = false)
}

@Preview
@Composable
private fun ImageDarkPreview() {
    ImageSample(dark = true)
}

/** A vector in its own colours, tinted, and tinted at half opacity; then a brush painter cropped to its box. */
@Composable
private fun ImageSample(dark: Boolean) {
    PreviewFrame(dark) {
        val colors = PantrixTheme.colors
        PreviewRow(horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md)) {
            PantrixImage(imageVector = PantrixIcons.Star, modifier = Modifier.size(SIZE))
            PantrixImage(
                imageVector = PantrixIcons.Star,
                modifier = Modifier.size(SIZE),
                colorFilter = ColorFilter.tint(colors.primary.color)
            )
            PantrixImage(
                imageVector = PantrixIcons.Star,
                modifier = Modifier.size(SIZE),
                colorFilter = ColorFilter.tint(colors.primary.color),
                alpha = 0.5f
            )
        }
        PantrixImage(
            painter = remember(colors) {
                BrushPainter(Brush.linearGradient(listOf(colors.primary.color, colors.danger.color)))
            },
            modifier = Modifier.size(width = 120.dp, height = 72.dp),
            contentScale = ContentScale.Crop
        )
    }
}

private val SIZE = 48.dp
