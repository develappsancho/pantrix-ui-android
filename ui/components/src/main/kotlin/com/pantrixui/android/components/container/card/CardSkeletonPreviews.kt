package com.pantrixui.android.components.container.card

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewPage
import com.pantrixui.android.components.elements.text.PantrixText
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun CardSkeletonPreview() {
    CardSkeletonSample(dark = false)
}

@Preview
@Composable
private fun CardSkeletonDarkPreview() {
    CardSkeletonSample(dark = true)
}

/** Still, as it is under reduced motion: a card, and under it the skeleton that stands in for it. */
@Composable
private fun CardSkeletonSample(dark: Boolean) {
    PreviewPage(dark) {
        PantrixCard(
            modifier = Modifier.fillMaxWidth(),
            header = { PantrixText(text = "Loaded", style = PantrixTheme.typography.title) }
        ) {
            PantrixText(text = "Two lines of text that the skeleton\nbelow stands in for.")
        }
        PantrixCardSkeleton(modifier = Modifier.fillMaxWidth(), lines = 2)
    }
}
