package com.pantrixui.android.components.elements.skeleton

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.common.PreviewRow
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun SkeletonPreview() {
    SkeletonSample(dark = false)
}

@Preview
@Composable
private fun SkeletonDarkPreview() {
    SkeletonSample(dark = true)
}

@Preview
@Composable
private fun SkeletonTextPreview() {
    SkeletonTextSample(dark = false)
}

@Preview
@Composable
private fun SkeletonTextDarkPreview() {
    SkeletonTextSample(dark = true)
}

/** Still, as it is under reduced motion: an avatar and a line beside it, and a block for a picture. */
@Composable
private fun SkeletonSample(dark: Boolean) {
    PreviewFrame(dark) {
        PreviewRow(
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixSkeleton(modifier = Modifier.size(PantrixTheme.spacing.xxl), shape = PantrixTheme.shapes.full)
            PantrixSkeleton(modifier = Modifier.weight(1f).height(PantrixTheme.spacing.md))
        }
        PantrixSkeleton(
            modifier = Modifier.fillMaxWidth().height(SKELETON_BLOCK_HEIGHT),
            shape = PantrixTheme.shapes.md
        )
    }
}

/** Still, as it is under reduced motion: a paragraph, and two thinner lines. */
@Composable
private fun SkeletonTextSample(dark: Boolean) {
    PreviewFrame(dark) {
        PantrixSkeletonText(lines = 3)
        PantrixSkeletonText(lines = 2, lineHeight = PantrixTheme.spacing.sm)
    }
}

private val SKELETON_BLOCK_HEIGHT = 96.dp
