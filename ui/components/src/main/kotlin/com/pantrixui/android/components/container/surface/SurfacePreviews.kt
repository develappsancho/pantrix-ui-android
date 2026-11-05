package com.pantrixui.android.components.container.surface

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun SurfacePreview() {
    SurfaceSample(dark = false)
}

@Preview
@Composable
private fun SurfaceDarkPreview() {
    SurfaceSample(dark = true)
}

/** A tinted surface, an outlined one, a raised one, and one filled with an accent, each lending its text a colour. */
@Composable
private fun SurfaceSample(dark: Boolean) {
    PreviewFrame(dark) {
        val colors = PantrixTheme.colors
        val spacing = PantrixTheme.spacing
        PantrixSurface(modifier = Modifier.fillMaxWidth(), color = colors.primary.container) {
            PantrixText(text = "Tinted", modifier = Modifier.padding(spacing.lg))
        }
        PantrixSurface(modifier = Modifier.fillMaxWidth(), border = colors.divider, shape = PantrixTheme.shapes.lg) {
            PantrixText(text = "Outlined", modifier = Modifier.padding(spacing.lg))
        }
        PantrixSurface(modifier = Modifier.fillMaxWidth(), elevation = 6.dp) {
            PantrixText(text = "Raised", modifier = Modifier.padding(spacing.lg))
        }
        PantrixSurface(color = colors.danger.color, shape = PantrixTheme.shapes.full) {
            PantrixText(text = "Filled", modifier = Modifier.padding(horizontal = spacing.lg, vertical = spacing.sm))
        }
    }
}
