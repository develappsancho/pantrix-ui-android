package com.pantrixui.android.components.elements.avatar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.common.PreviewRow
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun AvatarPreview() {
    AvatarSample(dark = false)
}

@Preview
@Composable
private fun AvatarDarkPreview() {
    AvatarSample(dark = true)
}

/** Initials in every tone, then an icon, the plain shape, and sizes from a comment's to a profile's. */
@Composable
private fun AvatarSample(dark: Boolean) {
    PreviewFrame(dark) {
        val between = Arrangement.spacedBy(PantrixTheme.spacing.sm)
        PreviewRow(horizontalArrangement = between) {
            AvatarTone.entries.forEachIndexed { index, tone ->
                PantrixAvatar(contentDescription = null, initials = INITIALS[index], tone = tone)
            }
        }
        PreviewRow(horizontalArrangement = between, verticalAlignment = Alignment.CenterVertically) {
            PantrixAvatar(contentDescription = null, icon = PantrixIcons.Person)
            PantrixAvatar(contentDescription = null)
            SIZES.forEach { size ->
                PantrixAvatar(contentDescription = null, initials = "GH", tone = AvatarTone.Primary, size = size)
            }
        }
    }
}

/** A pair of initials for each tone. */
private val INITIALS = listOf("AL", "GH", "KJ", "MR", "SO", "WY")

/** A comment's avatar, a row's and a profile's. */
private val SIZES = listOf(24.dp, 40.dp, 72.dp)
