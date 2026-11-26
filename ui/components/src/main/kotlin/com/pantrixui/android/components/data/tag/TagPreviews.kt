package com.pantrixui.android.components.data.tag

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFlowRow
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun TagPreview() {
    TagSample(dark = false)
}

@Preview
@Composable
private fun TagDarkPreview() {
    TagSample(dark = true)
}

/** A tag in each tone, then an icon and a dot before the words, on the pale fill, on the full colour and outlined. */
@Composable
private fun TagSample(dark: Boolean) {
    PreviewFrame(dark) {
        val between = Arrangement.spacedBy(PantrixTheme.spacing.xs)
        PreviewFlowRow(horizontalArrangement = between, verticalArrangement = between) {
            TagTone.entries.forEach { tone -> PantrixTag(text = tone.name, tone = tone) }
        }
        PreviewFlowRow(horizontalArrangement = between, verticalArrangement = between) {
            PantrixTag(text = "Verified", tone = TagTone.Success, icon = PantrixIcons.Check)
            PantrixTag(text = "Outage", tone = TagTone.Danger, variant = TagVariant.Solid, dot = true)
            PantrixTag(text = "Live", tone = TagTone.Info, variant = TagVariant.Outline, dot = true)
        }
    }
}
