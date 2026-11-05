package com.pantrixui.android.components.elements.badge

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.pantrixui.android.components.common.PreviewFrame
import com.pantrixui.android.components.common.PreviewRow
import com.pantrixui.android.components.elements.avatar.PantrixAvatar
import com.pantrixui.android.components.elements.icon.PantrixIcon
import com.pantrixui.android.foundation.icons.PantrixIcons
import com.pantrixui.android.foundation.theme.PantrixTheme

@Preview
@Composable
private fun BadgePreview() {
    BadgeSample(dark = false)
}

@Preview
@Composable
private fun BadgeDarkPreview() {
    BadgeSample(dark = true)
}

@Preview
@Composable
private fun BadgedBoxPreview() {
    BadgedBoxSample(dark = false)
}

@Preview
@Composable
private fun BadgedBoxDarkPreview() {
    BadgedBoxSample(dark = true)
}

/** A dot and counts up to past the most that is written out, then a count in every tone. */
@Composable
private fun BadgeSample(dark: Boolean) {
    PreviewFrame(dark) {
        val between = Arrangement.spacedBy(PantrixTheme.spacing.sm)
        PreviewRow(horizontalArrangement = between, verticalAlignment = Alignment.CenterVertically) {
            PantrixBadge()
            COUNTS.forEach { count -> PantrixBadge(count = count) }
        }
        PreviewRow(horizontalArrangement = between, verticalAlignment = Alignment.CenterVertically) {
            BadgeTone.entries.forEach { tone -> PantrixBadge(count = COUNT, tone = tone) }
        }
    }
}

/** A dot and a count on the corner of an icon, and a count on the circle of a round avatar. */
@Composable
private fun BadgedBoxSample(dark: Boolean) {
    PreviewFrame(dark) {
        PreviewRow(
            modifier = Modifier.padding(top = PantrixTheme.spacing.sm),
            horizontalArrangement = Arrangement.spacedBy(PantrixTheme.spacing.xl)
        ) {
            PantrixBadgedBox(badge = { PantrixBadge() }) {
                PantrixIcon(imageVector = PantrixIcons.Inbox, contentDescription = null)
            }
            PantrixBadgedBox(badge = { PantrixBadge(count = COUNT) }) {
                PantrixIcon(imageVector = PantrixIcons.Inbox, contentDescription = null)
            }
            PantrixBadgedBox(badge = { PantrixBadge(count = COUNT) }, overlap = BadgeOverlap.Circular) {
                PantrixAvatar(contentDescription = null, initials = "AL")
            }
        }
    }
}

/** A count of one digit. */
private const val COUNT = 3

/** Counts of one digit, of two, and one past the most a badge writes out. */
private val COUNTS = listOf(1, 12, 100)
