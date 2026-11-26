package com.pantrixui.android.components.data.carousel

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewBox
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.container.surface.PantrixSurface
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun CarouselPreview() {
    CarouselSample(dark = false)
}

@Preview
@Composable
private fun CarouselDarkPreview() {
    CarouselSample(dark = true)
}

/**
 * Four slides, the second on screen, with a dot for each; then cards whose neighbours show at the sides, counted,
 * with the buttons.
 */
@Composable
private fun CarouselSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixCarousel(pageCount = 4, currentPage = 1, onPageChange = {}) { index -> Slide(index) }
        PantrixCarousel(
            pageCount = 4,
            currentPage = 0,
            onPageChange = {},
            style = CarouselStyle(peek = 24.dp, indicator = CarouselIndicator.Count, controls = CarouselControls.Always)
        ) { index -> Slide(index) }
    }
}

/** A slide: a card of one of the theme's soft fills, with its number in it. */
@Composable
private fun Slide(index: Int) {
    val colors = PantrixTheme.colors
    val role = listOf(colors.info, colors.success, colors.warning, colors.danger)[index % 4]
    PantrixSurface(modifier = Modifier.fillMaxWidth(), color = role.container, contentColor = role.onContainer) {
        PreviewBox(modifier = Modifier.fillMaxWidth().height(SLIDE_HEIGHT), contentAlignment = Alignment.Center) {
            PantrixText(text = "Slide ${index + 1}")
        }
    }
}

private val SLIDE_HEIGHT = 56.dp
